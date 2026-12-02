package com.mojang.blaze3d.audio;

import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.nio.IntBuffer;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalLong;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALC11;
import org.lwjgl.openal.ALCCapabilities;
import org.lwjgl.openal.ALCapabilities;
import org.lwjgl.openal.ALUtil;
import org.lwjgl.openal.SOFTHRTF;
import org.lwjgl.system.MemoryStack;
import org.slf4j.Logger;
import sg.OpenAlEqualizer;
import com.mojang.blaze3d.audio.Listener;

@OnlyIn(Dist.CLIENT)
public class Library {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int NO_DEVICE = 0;
   private static final int DEFAULT_CHANNEL_COUNT = 30;
   private long currentDevice;
   private long context;
   private boolean supportsDisconnections;
   @Nullable
   private String defaultDeviceName;
   private static final Library.ChannelPool EMPTY = new Library.ChannelPool() {
      @Override
      public boolean release(Channel arg0_mb12b10d928574dad) {
         return false;
      }

      @Override
      public int getUsedCount() {
         return 0;
      }

      @Nullable
      @Override
      public Channel acquire() {
         return null;
      }

      @Override
      public void cleanup() {
      }

      @Override
      public int getMaxCount() {
         return 0;
      }
   };
   private Library.ChannelPool staticChannels = EMPTY;
   private Library.ChannelPool streamingChannels = EMPTY;
   private final com.mojang.blaze3d.audio.Listener listener = new com.mojang.blaze3d.audio.Listener();

   public String getCurrentDeviceName() {
      String local1_1_mf022d96f62a25516 = ALC10.alcGetString(this.currentDevice, 4115);
      if (local1_1_mf022d96f62a25516 == null) {
         local1_1_mf022d96f62a25516 = ALC10.alcGetString(this.currentDevice, 4101);
      }

      if (local1_1_mf022d96f62a25516 == null) {
         local1_1_mf022d96f62a25516 = "Unknown";
      }

      return local1_1_mf022d96f62a25516;
   }

   public void releaseChannel(Channel arg0_m1113de83200bb84c) {
      if (!this.staticChannels.release(arg0_m1113de83200bb84c) && !this.streamingChannels.release(arg0_m1113de83200bb84c)) {
         throw new IllegalStateException("Tried to release unknown channel");
      }
   }

   public List<String> getAvailableSoundDevices() {
      List<String> local1_1_m9a6754a44c854b25 = ALUtil.getStringList(0L, 4115);
      return local1_1_m9a6754a44c854b25 == null ? Collections.emptyList() : local1_1_m9a6754a44c854b25;
   }

   @Nullable
   public static String getDefaultDeviceName() {
      if (!ALC10.alcIsExtensionPresent(0L, "ALC_ENUMERATE_ALL_EXT")) {
         return null;
      }

      ALUtil.getStringList(0L, 4115);
      return ALC10.alcGetString(0L, 4114);
   }

   public Library() {
      this.defaultDeviceName = getDefaultDeviceName();
   }

   public boolean isCurrentDeviceDisconnected() {
      return this.supportsDisconnections && ALC11.alcGetInteger(this.currentDevice, 787) == 0;
   }

   public void init(@Nullable String arg0_m8d87592bc1b29a93, boolean arg1_m8d87592bc1b29a93) {
      this.currentDevice = openDeviceOrFallback(arg0_m8d87592bc1b29a93);
      this.supportsDisconnections = false;
      ALCCapabilities local3_1_m8d87592bc1b29a93 = ALC.createCapabilities(this.currentDevice);
      if (OpenAlUtil.checkALCError(this.currentDevice, "Get capabilities")) {
         throw new IllegalStateException("Failed to get OpenAL capabilities");
      }

      if (!local3_1_m8d87592bc1b29a93.OpenALC11) {
         throw new IllegalStateException("OpenAL 1.1 not supported");
      }

      this.setHrtf(local3_1_m8d87592bc1b29a93.ALC_SOFT_HRTF && arg1_m8d87592bc1b29a93);

      try (MemoryStack local4_6_m8d87592bc1b29a93 = MemoryStack.stackPush()) {
         IntBuffer local5_7_m8d87592bc1b29a93 = local4_6_m8d87592bc1b29a93.callocInt(3).put(6554).put(1).put(0).flip();
         this.context = ALC10.alcCreateContext(this.currentDevice, local5_7_m8d87592bc1b29a93);
      }

      if (OpenAlUtil.checkALCError(this.currentDevice, "Create context")) {
         throw new IllegalStateException("Unable to create OpenAL context");
      }

      ALC10.alcMakeContextCurrent(this.context);
      int local4_16_m8d87592bc1b29a93 = this.getChannelCount();
      int local5_17_m8d87592bc1b29a93 = Mth.clamp((int)Mth.sqrt(local4_16_m8d87592bc1b29a93), 2, 8);
      int local6_18_m8d87592bc1b29a93 = Mth.clamp(local4_16_m8d87592bc1b29a93 - local5_17_m8d87592bc1b29a93, 8, 255);
      this.staticChannels = new Library.CountingChannelPool(local6_18_m8d87592bc1b29a93);
      this.streamingChannels = new Library.CountingChannelPool(local5_17_m8d87592bc1b29a93);
      ALCapabilities local7_19_m8d87592bc1b29a93 = AL.createCapabilities(local3_1_m8d87592bc1b29a93);
      OpenAlUtil.checkALError("Initialization");
      if (!local7_19_m8d87592bc1b29a93.AL_EXT_source_distance_model) {
         throw new IllegalStateException("AL_EXT_source_distance_model is not supported");
      }

      AL10.alEnable(512);
      if (!local7_19_m8d87592bc1b29a93.AL_EXT_LINEAR_DISTANCE) {
         throw new IllegalStateException("AL_EXT_LINEAR_DISTANCE is not supported");
      }

      OpenAlUtil.checkALError("Enable per-source distance models");
      LOGGER.info("OpenAL initialized on device {}", this.getCurrentDeviceName());
      this.supportsDisconnections = ALC10.alcIsExtensionPresent(this.currentDevice, "ALC_EXT_disconnect");
   }

   public synchronized boolean hasDefaultDeviceChanged() {
      String local1_1_m3ad9712b7b5c6189 = getDefaultDeviceName();
      if (Objects.equals(this.defaultDeviceName, local1_1_m3ad9712b7b5c6189)) {
         return false;
      }

      this.defaultDeviceName = local1_1_m3ad9712b7b5c6189;
      return true;
   }

   private static OptionalLong tryOpenDevice(@Nullable String arg0_m7134018d2ec0ed67) {
      long local1_1_m7134018d2ec0ed67 = ALC10.alcOpenDevice(arg0_m7134018d2ec0ed67);
      return local1_1_m7134018d2ec0ed67 != 0L && !OpenAlUtil.checkALCError(local1_1_m7134018d2ec0ed67, "Open device")
         ? OptionalLong.of(local1_1_m7134018d2ec0ed67)
         : OptionalLong.empty();
   }

   private void setHrtf(boolean arg0_mada76fda62d7bfca) {
      int local2_1_mada76fda62d7bfca = ALC10.alcGetInteger(this.currentDevice, 6548);
      if (local2_1_mada76fda62d7bfca > 0) {
         try (MemoryStack local3_2_mada76fda62d7bfca = MemoryStack.stackPush()) {
            IntBuffer local4_5_mada76fda62d7bfca = local3_2_mada76fda62d7bfca.callocInt(10)
               .put(6546)
               .put(arg0_mada76fda62d7bfca ? 1 : 0)
               .put(6550)
               .put(0)
               .put(0)
               .flip();
            if (!SOFTHRTF.alcResetDeviceSOFT(this.currentDevice, local4_5_mada76fda62d7bfca)) {
               LOGGER.warn("Failed to reset device: {}", ALC10.alcGetString(this.currentDevice, ALC10.alcGetError(this.currentDevice)));
            }
         }
      }
   }

   private static long openDeviceOrFallback(@Nullable String arg0_m1d4a98fc0f25b267) {
      OptionalLong local1_1_m1d4a98fc0f25b267 = OptionalLong.empty();
      if (arg0_m1d4a98fc0f25b267 != null) {
         local1_1_m1d4a98fc0f25b267 = tryOpenDevice(arg0_m1d4a98fc0f25b267);
      }

      if (local1_1_m1d4a98fc0f25b267.isEmpty()) {
         local1_1_m1d4a98fc0f25b267 = tryOpenDevice(getDefaultDeviceName());
      }

      if (local1_1_m1d4a98fc0f25b267.isEmpty()) {
         local1_1_m1d4a98fc0f25b267 = tryOpenDevice(null);
      }

      if (local1_1_m1d4a98fc0f25b267.isEmpty()) {
         throw new IllegalStateException("Failed to open OpenAL device");
      } else {
         return local1_1_m1d4a98fc0f25b267.getAsLong();
      }
   }

   private int getChannelCount() {
      try (MemoryStack local1_1_m264282c97cebfef7 = MemoryStack.stackPush()) {
         int local2_2_m264282c97cebfef7 = ALC10.alcGetInteger(this.currentDevice, 4098);
         if (OpenAlUtil.checkALCError(this.currentDevice, "Get attributes size")) {
            throw new IllegalStateException("Failed to get OpenAL attributes");
         }

         IntBuffer local3_4_m264282c97cebfef7 = local1_1_m264282c97cebfef7.mallocInt(local2_2_m264282c97cebfef7);
         ALC10.alcGetIntegerv(this.currentDevice, 4099, local3_4_m264282c97cebfef7);
         if (OpenAlUtil.checkALCError(this.currentDevice, "Get attributes")) {
            throw new IllegalStateException("Failed to get OpenAL attributes");
         }

         int local4_6_m264282c97cebfef7 = 0;

         while (local4_6_m264282c97cebfef7 < local2_2_m264282c97cebfef7) {
            int local5_7_m264282c97cebfef7 = local3_4_m264282c97cebfef7.get(local4_6_m264282c97cebfef7++);
            if (local5_7_m264282c97cebfef7 == 0) {
               break;
            }

            int local6_9_m264282c97cebfef7 = local3_4_m264282c97cebfef7.get(local4_6_m264282c97cebfef7++);
            if (local5_7_m264282c97cebfef7 == 4112) {
               return local6_9_m264282c97cebfef7;
            }
         }
      }

      return 30;
   }

   public com.mojang.blaze3d.audio.Listener getListener() {
      return this.listener;
   }

   @Nullable
   public Channel acquireChannel(Library.Pool arg0_m25f72fe0cac33bfa) {
      return (arg0_m25f72fe0cac33bfa == Library.Pool.STREAMING ? this.streamingChannels : this.staticChannels).acquire();
   }

   public void cleanup() {
      sg.OpenAlEqualizer.cleanup();
      this.staticChannels.cleanup();
      this.streamingChannels.cleanup();
      ALC10.alcDestroyContext(this.context);
      if (this.currentDevice != 0L) {
         ALC10.alcCloseDevice(this.currentDevice);
      }
   }

   public String getDebugString() {
      return String.format(
         Locale.ROOT,
         "Sounds: %d/%d + %d/%d",
         this.staticChannels.getUsedCount(),
         this.staticChannels.getMaxCount(),
         this.streamingChannels.getUsedCount(),
         this.streamingChannels.getMaxCount()
      );
   }

   @OnlyIn(Dist.CLIENT)
   interface ChannelPool {
      boolean release(Channel var1);

      int getUsedCount();

      @Nullable
      Channel acquire();

      int getMaxCount();

      void cleanup();
   }

   @OnlyIn(Dist.CLIENT)
   static class CountingChannelPool implements Library.ChannelPool {
      private final int limit;
      private final Set<Channel> activeChannels = Sets.newIdentityHashSet();

      @Override
      public int getMaxCount() {
         return this.limit;
      }

      @Override
      public boolean release(Channel arg0_mbbd2482995ca613a) {
         if (!this.activeChannels.remove(arg0_mbbd2482995ca613a)) {
            return false;
         }

         arg0_mbbd2482995ca613a.destroy();
         return true;
      }

      @Override
      public int getUsedCount() {
         return this.activeChannels.size();
      }

      public CountingChannelPool(int arg0_m374f5b7b0de6a8c5) {
         this.limit = arg0_m374f5b7b0de6a8c5;
      }

      @Override
      public void cleanup() {
         this.activeChannels.forEach(Channel::destroy);
         this.activeChannels.clear();
      }

      @Nullable
      @Override
      public Channel acquire() {
         if (this.activeChannels.size() >= this.limit) {
            if (SharedConstants.IS_RUNNING_IN_IDE) {
               Library.LOGGER.warn("Maximum sound pool size {} reached", this.limit);
            }

            return null;
         } else {
            Channel local1_3_m2cac15e3874f25c3 = Channel.create();
            if (local1_3_m2cac15e3874f25c3 != null) {
               this.activeChannels.add(local1_3_m2cac15e3874f25c3);
            }

            return local1_3_m2cac15e3874f25c3;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Pool {
      STATIC,
      STREAMING;
   }
}

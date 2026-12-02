package com.mojang.blaze3d.audio;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.openal.AL10;
import org.slf4j.Logger;
import sg.OpenAlEqualizer;

@OnlyIn(Dist.CLIENT)
public class Channel {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int QUEUED_BUFFER_COUNT = 4;
   public static final int BUFFER_DURATION_SECONDS = 1;
   private final int source;
   private final AtomicBoolean initialized = new AtomicBoolean(true);
   private int streamingBufferSize = 16384;
   @Nullable
   private AudioStream stream;

   public void stop() {
      if (this.initialized.get()) {
         AL10.alSourceStop(this.source);
         OpenAlUtil.checkALError("Stop");
      }
   }

   public void setRelative(boolean arg0_mb6ac06c4ac1b9a90) {
      AL10.alSourcei(this.source, 514, arg0_mb6ac06c4ac1b9a90 ? 1 : 0);
   }

   private static int calculateBufferSize(AudioFormat arg0_m4d1e03f63a7e8ce1, int arg1_m4d1e03f63a7e8ce1) {
      return (int)(
         arg1_m4d1e03f63a7e8ce1 * arg0_m4d1e03f63a7e8ce1.getSampleSizeInBits()
            / 8.0F
            * arg0_m4d1e03f63a7e8ce1.getChannels()
            * arg0_m4d1e03f63a7e8ce1.getSampleRate()
      );
   }

   private int getState() {
      return !this.initialized.get() ? 4116 : AL10.alGetSourcei(this.source, 4112);
   }

   public void play() {
      AL10.alSourcePlay(this.source);
   }

   public void pause() {
      if (this.getState() == 4114) {
         AL10.alSourcePause(this.source);
      }
   }

   public void linearAttenuation(float arg0_m9141b6f50d464969) {
      AL10.alSourcei(this.source, 53248, 53251);
      AL10.alSourcef(this.source, 4131, arg0_m9141b6f50d464969);
      AL10.alSourcef(this.source, 4129, 1.0F);
      AL10.alSourcef(this.source, 4128, 0.0F);
   }

   public void setSelfPosition(Vec3 arg0_mb369397b99ab956c) {
      AL10.alSourcefv(this.source, 4100, new float[]{(float)arg0_mb369397b99ab956c.x, (float)arg0_mb369397b99ab956c.y, (float)arg0_mb369397b99ab956c.z});
   }

   public void setLooping(boolean arg0_mde9548b028388db1) {
      AL10.alSourcei(this.source, 4103, arg0_mde9548b028388db1 ? 1 : 0);
   }

   public void updateStream() {
      if (this.stream != null) {
         int local1_1_m30e1745e6c483c00 = this.removeProcessedBuffers();
         this.pumpBuffers(local1_1_m30e1745e6c483c00);
      }
   }

   public boolean stopped() {
      return this.getState() == 4116;
   }

   private Channel(int arg0_m035795893b3ca552) {
      this.source = arg0_m035795893b3ca552;
      sg.OpenAlEqualizer.registerSource(arg0_m035795893b3ca552);
   }

   public void unpause() {
      if (this.getState() == 4115) {
         AL10.alSourcePlay(this.source);
      }
   }

   private void pumpBuffers(int arg0_meba0205669692368) {
      if (this.stream != null) {
         try {
            for (int local2_2_meba0205669692368 = 0; local2_2_meba0205669692368 < arg0_meba0205669692368; local2_2_meba0205669692368++) {
               ByteBuffer local3_3_meba0205669692368 = this.stream.read(this.streamingBufferSize);
               if (local3_3_meba0205669692368 != null) {
                  new SoundBuffer(local3_3_meba0205669692368, this.stream.getFormat())
                     .releaseAlBuffer()
                     .ifPresent(arg0_mc7a350deee6d57bf -> AL10.alSourceQueueBuffers(this.source, new int[]{arg0_mc7a350deee6d57bf}));
               }
            }
         } catch (IOException local2_7_meba0205669692368) {
            LOGGER.error("Failed to read from audio stream", local2_7_meba0205669692368);
         }
      }
   }

   public void destroy() {
      if (this.initialized.compareAndSet(true, false)) {
         AL10.alSourceStop(this.source);
         OpenAlUtil.checkALError("Stop");
         if (this.stream != null) {
            try {
               this.stream.close();
            } catch (IOException local1_4_m42aa2c3d2ac9c5fe) {
               LOGGER.error("Failed to close audio stream", local1_4_m42aa2c3d2ac9c5fe);
            }

            this.removeProcessedBuffers();
            this.stream = null;
         }

         sg.OpenAlEqualizer.unregisterSource(this.source);
         AL10.alDeleteSources(new int[]{this.source});
         OpenAlUtil.checkALError("Cleanup");
      }
   }

   public boolean playing() {
      return this.getState() == 4114;
   }

   public void attachBufferStream(AudioStream arg0_m5de73610d30a4fad) {
      this.stream = arg0_m5de73610d30a4fad;
      AudioFormat local2_1_m5de73610d30a4fad = arg0_m5de73610d30a4fad.getFormat();
      this.streamingBufferSize = calculateBufferSize(local2_1_m5de73610d30a4fad, 1);
      this.pumpBuffers(4);
   }

   private int removeProcessedBuffers() {
      int local1_1_m68acce904b1aabbb = AL10.alGetSourcei(this.source, 4118);
      if (local1_1_m68acce904b1aabbb > 0) {
         int[] local2_2_m68acce904b1aabbb = new int[local1_1_m68acce904b1aabbb];
         AL10.alSourceUnqueueBuffers(this.source, local2_2_m68acce904b1aabbb);
         OpenAlUtil.checkALError("Unqueue buffers");
         AL10.alDeleteBuffers(local2_2_m68acce904b1aabbb);
         OpenAlUtil.checkALError("Remove processed buffers");
      }

      return local1_1_m68acce904b1aabbb;
   }

   public void setPitch(float arg0_m1a21bee8558600eb) {
      AL10.alSourcef(this.source, 4099, arg0_m1a21bee8558600eb);
   }

   @Nullable
   static Channel create() {
      int[] local0_0_me48cd5c2bef74c2e = new int[1];
      AL10.alGenSources(local0_0_me48cd5c2bef74c2e);
      return OpenAlUtil.checkALError("Allocate new source") ? null : new Channel(local0_0_me48cd5c2bef74c2e[0]);
   }

   public void disableAttenuation() {
      AL10.alSourcei(this.source, 53248, 0);
   }

   public void setVolume(float arg0_m7b48b2b177d0d586) {
      AL10.alSourcef(this.source, 4106, arg0_m7b48b2b177d0d586);
   }

   public void attachStaticBuffer(SoundBuffer arg0_m38db70f736a226f3) {
      arg0_m38db70f736a226f3.getAlBuffer().ifPresent(arg0_m8d250a8d8ebd7077 -> AL10.alSourcei(this.source, 4105, arg0_m8d250a8d8ebd7077));
   }
}

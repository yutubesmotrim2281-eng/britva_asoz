package net.minecraft.client.sounds;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.audio.Channel;
import com.mojang.blaze3d.audio.Library;
import com.mojang.blaze3d.audio.ListenerTransform;
import com.mojang.logging.LogUtils;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import com.mojang.blaze3d.audio.Listener;

@OnlyIn(Dist.CLIENT)
public class SoundEngine {
   private static final Marker MARKER = MarkerFactory.getMarker("SOUNDS");
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float PITCH_MIN = 0.5F;
   private static final float PITCH_MAX = 2.0F;
   private static final float VOLUME_MIN = 0.0F;
   private static final float VOLUME_MAX = 1.0F;
   private static final int MIN_SOURCE_LIFETIME = 20;
   private static final Set<ResourceLocation> ONLY_WARN_ONCE = Sets.newHashSet();
   private static final long DEFAULT_DEVICE_CHECK_INTERVAL_MS = 1000L;
   public static final String MISSING_SOUND = "FOR THE DEBUG!";
   public static final String OPEN_AL_SOFT_PREFIX = "OpenAL Soft on ";
   public static final int OPEN_AL_SOFT_PREFIX_LENGTH = "OpenAL Soft on ".length();
   private final SoundManager soundManager;
   private final Options options;
   private boolean loaded;
   private final Library library = new Library();
   private final com.mojang.blaze3d.audio.Listener listener = this.library.getListener();
   private final SoundBufferLibrary soundBuffers;
   private final SoundEngineExecutor executor = new SoundEngineExecutor();
   private final ChannelAccess channelAccess = new ChannelAccess(this.library, this.executor);
   private int tickCount;
   private long lastDeviceCheckTime;
   private final AtomicReference<SoundEngine.DeviceCheckState> devicePoolState = new AtomicReference<>(SoundEngine.DeviceCheckState.NO_CHANGE);
   private final Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel = Maps.newHashMap();
   private final Multimap<SoundSource, SoundInstance> instanceBySource = HashMultimap.create();
   private final List<TickableSoundInstance> tickingSounds = Lists.newArrayList();
   private final Map<SoundInstance, Integer> queuedSounds = Maps.newHashMap();
   private final Map<SoundInstance, Integer> soundDeleteTime = Maps.newHashMap();
   private final List<SoundEventListener> listeners = Lists.newArrayList();
   private final List<TickableSoundInstance> queuedTickableSounds = Lists.newArrayList();
   private final List<Sound> preloadQueue = Lists.newArrayList();

   private float calculateVolume(float arg0_ma29a4a04c292e1f2, SoundSource arg1_ma29a4a04c292e1f2) {
      return Mth.clamp(arg0_ma29a4a04c292e1f2 * this.getVolume(arg1_ma29a4a04c292e1f2), 0.0F, 1.0F);
   }

   private static boolean shouldLoopAutomatically(SoundInstance arg0_m35fa0ff00319dc92) {
      return arg0_m35fa0ff00319dc92.isLooping() && !requiresManualLooping(arg0_m35fa0ff00319dc92);
   }

   public void stopAll() {
      if (this.loaded) {
         this.executor.flush();
         this.instanceToChannel.values().forEach(arg0_mf33c647f7cc0cf3c -> arg0_mf33c647f7cc0cf3c.execute(Channel::stop));
         this.instanceToChannel.clear();
         this.channelAccess.clear();
         this.queuedSounds.clear();
         this.tickingSounds.clear();
         this.instanceBySource.clear();
         this.soundDeleteTime.clear();
         this.queuedTickableSounds.clear();
      }
   }

   private float calculateVolume(SoundInstance arg0_m0b4386bdc862e496) {
      return this.calculateVolume(arg0_m0b4386bdc862e496.getVolume(), arg0_m0b4386bdc862e496.getSource());
   }

   public String getDebugString() {
      return this.library.getDebugString();
   }

   public void destroy() {
      if (this.loaded) {
         this.stopAll();
         this.soundBuffers.clear();
         this.library.cleanup();
         this.loaded = false;
      }
   }

   public boolean isActive(SoundInstance arg0_me0826012a3a2b69b) {
      if (!this.loaded) {
         return false;
      } else {
         return this.soundDeleteTime.containsKey(arg0_me0826012a3a2b69b) && this.soundDeleteTime.get(arg0_me0826012a3a2b69b) <= this.tickCount
            ? true
            : this.instanceToChannel.containsKey(arg0_me0826012a3a2b69b);
      }
   }

   public void emergencyShutdown() {
      if (this.loaded) {
         this.library.cleanup();
      }
   }

   public void updateCategoryVolume(SoundSource arg0_md14fe42910dcabdb, float arg1_md14fe42910dcabdb) {
      if (this.loaded) {
         if (arg0_md14fe42910dcabdb == SoundSource.MASTER) {
            this.listener.setGain(arg1_md14fe42910dcabdb);
         } else {
            this.instanceToChannel.forEach((arg0_m3f933bf96d577e09, arg1_m3f933bf96d577e09) -> {
               float local3_1_m3f933bf96d577e09 = this.calculateVolume(arg0_m3f933bf96d577e09);
               arg1_m3f933bf96d577e09.execute(arg1_m42cc6769d13d85c5 -> {
                  if (local3_1_m3f933bf96d577e09 <= 0.0F) {
                     arg1_m42cc6769d13d85c5.stop();
                  } else {
                     arg1_m42cc6769d13d85c5.setVolume(local3_1_m3f933bf96d577e09);
                  }
               });
            });
         }
      }
   }

   public void play(SoundInstance arg0_m562f79198ad3b6e1) {
      if (this.loaded && arg0_m562f79198ad3b6e1.canPlaySound()) {
         WeighedSoundEvents local2_1_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.resolve(this.soundManager);
         ResourceLocation local3_2_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.getLocation();
         if (local2_1_m562f79198ad3b6e1 == null) {
            if (ONLY_WARN_ONCE.add(local3_2_m562f79198ad3b6e1)) {
               LOGGER.warn(MARKER, "Unable to play unknown soundEvent: {}", local3_2_m562f79198ad3b6e1);
            }
         } else {
            Sound local4_4_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.getSound();
            if (local4_4_m562f79198ad3b6e1 != SoundManager.INTENTIONALLY_EMPTY_SOUND) {
               if (local4_4_m562f79198ad3b6e1 == SoundManager.EMPTY_SOUND) {
                  if (ONLY_WARN_ONCE.add(local3_2_m562f79198ad3b6e1)) {
                     LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", local3_2_m562f79198ad3b6e1);
                  }
               } else {
                  float local5_6_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.getVolume();
                  float local6_7_m562f79198ad3b6e1 = Math.max(local5_6_m562f79198ad3b6e1, 1.0F) * local4_4_m562f79198ad3b6e1.getAttenuationDistance();
                  SoundSource local7_8_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.getSource();
                  float local8_9_m562f79198ad3b6e1 = this.calculateVolume(local5_6_m562f79198ad3b6e1, local7_8_m562f79198ad3b6e1);
                  float local9_10_m562f79198ad3b6e1 = this.calculatePitch(arg0_m562f79198ad3b6e1);
                  SoundInstance.Attenuation local10_11_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.getAttenuation();
                  boolean local11_12_m562f79198ad3b6e1 = arg0_m562f79198ad3b6e1.isRelative();
                  if (local8_9_m562f79198ad3b6e1 == 0.0F && !arg0_m562f79198ad3b6e1.canStartSilent()) {
                     LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", local4_4_m562f79198ad3b6e1.getLocation());
                  } else {
                     Vec3 local12_14_m562f79198ad3b6e1 = new Vec3(arg0_m562f79198ad3b6e1.getX(), arg0_m562f79198ad3b6e1.getY(), arg0_m562f79198ad3b6e1.getZ());
                     if (!this.listeners.isEmpty()) {
                        float local13_17_m562f79198ad3b6e1 = !local11_12_m562f79198ad3b6e1 && local10_11_m562f79198ad3b6e1 != SoundInstance.Attenuation.NONE
                           ? local6_7_m562f79198ad3b6e1
                           : Float.POSITIVE_INFINITY;

                        for (SoundEventListener local15_19_m562f79198ad3b6e1 : this.listeners) {
                           local15_19_m562f79198ad3b6e1.onPlaySound(arg0_m562f79198ad3b6e1, local2_1_m562f79198ad3b6e1, local13_17_m562f79198ad3b6e1);
                        }
                     }

                     if (this.listener.getGain() <= 0.0F) {
                        LOGGER.debug(MARKER, "Skipped playing soundEvent: {}, master volume was zero", local3_2_m562f79198ad3b6e1);
                     } else {
                        boolean local13_23_m562f79198ad3b6e1 = shouldLoopAutomatically(arg0_m562f79198ad3b6e1);
                        boolean local14_24_m562f79198ad3b6e1 = local4_4_m562f79198ad3b6e1.shouldStream();
                        CompletableFuture<ChannelAccess.ChannelHandle> local15_27_m562f79198ad3b6e1 = this.channelAccess
                           .createHandle(local4_4_m562f79198ad3b6e1.shouldStream() ? Library.Pool.STREAMING : Library.Pool.STATIC);
                        ChannelAccess.ChannelHandle local16_28_m562f79198ad3b6e1 = local15_27_m562f79198ad3b6e1.join();
                        if (local16_28_m562f79198ad3b6e1 == null) {
                           if (SharedConstants.IS_RUNNING_IN_IDE) {
                              LOGGER.warn("Failed to create new sound handle");
                           }
                        } else {
                           LOGGER.debug(MARKER, "Playing sound {} for event {}", local4_4_m562f79198ad3b6e1.getLocation(), local3_2_m562f79198ad3b6e1);
                           this.soundDeleteTime.put(arg0_m562f79198ad3b6e1, this.tickCount + 20);
                           this.instanceToChannel.put(arg0_m562f79198ad3b6e1, local16_28_m562f79198ad3b6e1);
                           this.instanceBySource.put(local7_8_m562f79198ad3b6e1, arg0_m562f79198ad3b6e1);
                           local16_28_m562f79198ad3b6e1.execute(arg8_m2fb4aadd4f0e2894 -> {
                              arg8_m2fb4aadd4f0e2894.setPitch(local9_10_m562f79198ad3b6e1);
                              arg8_m2fb4aadd4f0e2894.setVolume(local8_9_m562f79198ad3b6e1);
                              if (local10_11_m562f79198ad3b6e1 == SoundInstance.Attenuation.LINEAR) {
                                 arg8_m2fb4aadd4f0e2894.linearAttenuation(local6_7_m562f79198ad3b6e1);
                              } else {
                                 arg8_m2fb4aadd4f0e2894.disableAttenuation();
                              }

                              arg8_m2fb4aadd4f0e2894.setLooping(local13_23_m562f79198ad3b6e1 && !local14_24_m562f79198ad3b6e1);
                              arg8_m2fb4aadd4f0e2894.setSelfPosition(local12_14_m562f79198ad3b6e1);
                              arg8_m2fb4aadd4f0e2894.setRelative(local11_12_m562f79198ad3b6e1);
                           });
                           if (!local14_24_m562f79198ad3b6e1) {
                              this.soundBuffers
                                 .getCompleteBuffer(local4_4_m562f79198ad3b6e1.getPath())
                                 .thenAccept(arg1_m165bedb362685171 -> local16_28_m562f79198ad3b6e1.execute(arg1_mfed892cc23dd3faa -> {
                                    arg1_mfed892cc23dd3faa.attachStaticBuffer(arg1_m165bedb362685171);
                                    arg1_mfed892cc23dd3faa.play();
                                 }));
                           } else {
                              this.soundBuffers
                                 .getStream(local4_4_m562f79198ad3b6e1.getPath(), local13_23_m562f79198ad3b6e1)
                                 .thenAccept(arg1_mc2ba3eb817996ea1 -> local16_28_m562f79198ad3b6e1.execute(arg1_mc3559f804737c18d -> {
                                    arg1_mc3559f804737c18d.attachBufferStream(arg1_mc2ba3eb817996ea1);
                                    arg1_mc3559f804737c18d.play();
                                 }));
                           }

                           if (arg0_m562f79198ad3b6e1 instanceof TickableSoundInstance) {
                              this.tickingSounds.add((TickableSoundInstance)arg0_m562f79198ad3b6e1);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean requiresManualLooping(SoundInstance arg0_macc7ea4eb56f75eb) {
      return arg0_macc7ea4eb56f75eb.getDelay() > 0;
   }

   public SoundEngine(SoundManager arg0_m8cb34f78ac885b58, Options arg1_m8cb34f78ac885b58, ResourceProvider arg2_m8cb34f78ac885b58) {
      this.soundManager = arg0_m8cb34f78ac885b58;
      this.options = arg1_m8cb34f78ac885b58;
      this.soundBuffers = new SoundBufferLibrary(arg2_m8cb34f78ac885b58);
   }

   private float getVolume(@Nullable SoundSource arg0_m8ad3e838c53c30eb) {
      return arg0_m8ad3e838c53c30eb != null && arg0_m8ad3e838c53c30eb != SoundSource.MASTER ? this.options.getSoundSourceVolume(arg0_m8ad3e838c53c30eb) : 1.0F;
   }

   public void pause() {
      if (this.loaded) {
         this.channelAccess.executeOnChannels(arg0_m5bb8e5b07ba4cf5d -> arg0_m5bb8e5b07ba4cf5d.forEach(Channel::pause));
      }
   }

   public void updateSource(Camera arg0_m1ba70841b1fb50ec) {
      if (this.loaded && arg0_m1ba70841b1fb50ec.isInitialized()) {
         ListenerTransform local2_1_m1ba70841b1fb50ec = new ListenerTransform(
            arg0_m1ba70841b1fb50ec.getPosition(), new Vec3(arg0_m1ba70841b1fb50ec.getLookVector()), new Vec3(arg0_m1ba70841b1fb50ec.getUpVector())
         );
         this.executor.execute(() -> this.listener.setTransform(local2_1_m1ba70841b1fb50ec));
      }
   }

   public void resume() {
      if (this.loaded) {
         this.channelAccess.executeOnChannels(arg0_m1b86d089989322d4 -> arg0_m1b86d089989322d4.forEach(Channel::unpause));
      }
   }

   public void reload() {
      ONLY_WARN_ONCE.clear();

      for (SoundEvent local2_2_ma283fc44b7473424 : BuiltInRegistries.SOUND_EVENT) {
         if (local2_2_ma283fc44b7473424 != SoundEvents.EMPTY) {
            ResourceLocation local3_3_ma283fc44b7473424 = local2_2_ma283fc44b7473424.location();
            if (this.soundManager.getSoundEvent(local3_3_ma283fc44b7473424) == null) {
               LOGGER.warn("Missing sound for event: {}", BuiltInRegistries.SOUND_EVENT.getKey(local2_2_ma283fc44b7473424));
               ONLY_WARN_ONCE.add(local3_3_ma283fc44b7473424);
            }
         }
      }

      this.destroy();
      this.loadLibrary();
   }

   public void addEventListener(SoundEventListener arg0_m53486a5076771ca5) {
      this.listeners.add(arg0_m53486a5076771ca5);
   }

   private boolean shouldChangeDevice() {
      if (this.library.isCurrentDeviceDisconnected()) {
         LOGGER.info("Audio device was lost!");
         return true;
      }

      long local1_2_me5744ca802d2e1d2 = Util.getMillis();
      boolean local3_5_me5744ca802d2e1d2 = local1_2_me5744ca802d2e1d2 - this.lastDeviceCheckTime >= 1000L;
      if (local3_5_me5744ca802d2e1d2) {
         this.lastDeviceCheckTime = local1_2_me5744ca802d2e1d2;
         if (this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.NO_CHANGE, SoundEngine.DeviceCheckState.ONGOING)) {
            String local4_6_me5744ca802d2e1d2 = this.options.soundDevice().get();
            Util.ioPool()
               .execute(
                  () -> {
                     if ("".equals(local4_6_me5744ca802d2e1d2)) {
                        if (this.library.hasDefaultDeviceChanged()) {
                           LOGGER.info("System default audio device has changed!");
                           this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.ONGOING, SoundEngine.DeviceCheckState.CHANGE_DETECTED);
                        }
                     } else if (!this.library.getCurrentDeviceName().equals(local4_6_me5744ca802d2e1d2)
                        && this.library.getAvailableSoundDevices().contains(local4_6_me5744ca802d2e1d2)) {
                        LOGGER.info("Preferred audio device has become available!");
                        this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.ONGOING, SoundEngine.DeviceCheckState.CHANGE_DETECTED);
                     }

                     this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.ONGOING, SoundEngine.DeviceCheckState.NO_CHANGE);
                  }
               );
         }
      }

      return this.devicePoolState.compareAndSet(SoundEngine.DeviceCheckState.CHANGE_DETECTED, SoundEngine.DeviceCheckState.NO_CHANGE);
   }

   private static boolean shouldLoopManually(SoundInstance arg0_mf8e147ee77d24d26) {
      return arg0_mf8e147ee77d24d26.isLooping() && requiresManualLooping(arg0_mf8e147ee77d24d26);
   }

   public void playDelayed(SoundInstance arg0_m17ac71e321e12221, int arg1_m17ac71e321e12221) {
      this.queuedSounds.put(arg0_m17ac71e321e12221, this.tickCount + arg1_m17ac71e321e12221);
   }

   public ListenerTransform getListenerTransform() {
      return this.listener.getTransform();
   }

   public void tick(boolean arg0_meb8867e423663ff9) {
      if (this.shouldChangeDevice()) {
         this.reload();
      }

      if (!arg0_meb8867e423663ff9) {
         this.tickNonPaused();
      }

      this.channelAccess.scheduleTick();
   }

   public void stop(SoundInstance arg0_mc729333619249c86) {
      if (this.loaded) {
         ChannelAccess.ChannelHandle local2_1_mc729333619249c86 = this.instanceToChannel.get(arg0_mc729333619249c86);
         if (local2_1_mc729333619249c86 != null) {
            local2_1_mc729333619249c86.execute(Channel::stop);
         }
      }
   }

   private synchronized void loadLibrary() {
      if (!this.loaded) {
         try {
            String local1_2_md14445946a14c7a0 = this.options.soundDevice().get();
            this.library.init("".equals(local1_2_md14445946a14c7a0) ? null : local1_2_md14445946a14c7a0, this.options.directionalAudio().get());
            this.listener.reset();
            this.listener.setGain(this.options.getSoundSourceVolume(SoundSource.MASTER));
            this.soundBuffers.preload(this.preloadQueue).thenRun(this.preloadQueue::clear);
            this.loaded = true;
            LOGGER.info(MARKER, "Sound engine started");
         } catch (RuntimeException local1_7_md14445946a14c7a0) {
            LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", local1_7_md14445946a14c7a0);
         }
      }
   }

   public void stop(@Nullable ResourceLocation arg0_m975e84e453cae0c4, @Nullable SoundSource arg1_m975e84e453cae0c4) {
      if (arg1_m975e84e453cae0c4 != null) {
         for (SoundInstance local4_2_m975e84e453cae0c4 : this.instanceBySource.get(arg1_m975e84e453cae0c4)) {
            if (arg0_m975e84e453cae0c4 == null || local4_2_m975e84e453cae0c4.getLocation().equals(arg0_m975e84e453cae0c4)) {
               this.stop(local4_2_m975e84e453cae0c4);
            }
         }
      } else if (arg0_m975e84e453cae0c4 == null) {
         this.stopAll();
      } else {
         for (SoundInstance local4_9_m975e84e453cae0c4 : this.instanceToChannel.keySet()) {
            if (local4_9_m975e84e453cae0c4.getLocation().equals(arg0_m975e84e453cae0c4)) {
               this.stop(local4_9_m975e84e453cae0c4);
            }
         }
      }
   }

   public void setVolume(SoundInstance arg0_m2c7fbdae95aca738, float arg1_m2c7fbdae95aca738) {
      if (this.loaded) {
         ChannelAccess.ChannelHandle local3_1_m2c7fbdae95aca738 = this.instanceToChannel.get(arg0_m2c7fbdae95aca738);
         if (local3_1_m2c7fbdae95aca738 != null) {
            local3_1_m2c7fbdae95aca738.execute(
               arg2_mbd8d91851c9836bd -> arg2_mbd8d91851c9836bd.setVolume(arg1_m2c7fbdae95aca738 * this.calculateVolume(arg0_m2c7fbdae95aca738))
            );
         }
      }
   }

   public void queueTickingSound(TickableSoundInstance arg0_m606577818cfa5136) {
      this.queuedTickableSounds.add(arg0_m606577818cfa5136);
   }

   public void removeEventListener(SoundEventListener arg0_m9f3529d2b2169c68) {
      this.listeners.remove(arg0_m9f3529d2b2169c68);
   }

   public void requestPreload(Sound arg0_m449082709fa343c8) {
      this.preloadQueue.add(arg0_m449082709fa343c8);
   }

   public List<String> getAvailableSoundDevices() {
      return this.library.getAvailableSoundDevices();
   }

   private void tickNonPaused() {
      this.tickCount++;
      this.queuedTickableSounds.stream().filter(SoundInstance::canPlaySound).forEach(this::play);
      this.queuedTickableSounds.clear();

      for (TickableSoundInstance local2_2_m56dc26cfbe06591f : this.tickingSounds) {
         if (!local2_2_m56dc26cfbe06591f.canPlaySound()) {
            this.stop(local2_2_m56dc26cfbe06591f);
         }

         local2_2_m56dc26cfbe06591f.tick();
         if (local2_2_m56dc26cfbe06591f.isStopped()) {
            this.stop(local2_2_m56dc26cfbe06591f);
         } else {
            float local3_5_m56dc26cfbe06591f = this.calculateVolume(local2_2_m56dc26cfbe06591f);
            float local4_6_m56dc26cfbe06591f = this.calculatePitch(local2_2_m56dc26cfbe06591f);
            Vec3 local5_7_m56dc26cfbe06591f = new Vec3(local2_2_m56dc26cfbe06591f.getX(), local2_2_m56dc26cfbe06591f.getY(), local2_2_m56dc26cfbe06591f.getZ());
            ChannelAccess.ChannelHandle local6_8_m56dc26cfbe06591f = this.instanceToChannel.get(local2_2_m56dc26cfbe06591f);
            if (local6_8_m56dc26cfbe06591f != null) {
               local6_8_m56dc26cfbe06591f.execute(arg3_m804559b2ed25b43f -> {
                  arg3_m804559b2ed25b43f.setVolume(local3_5_m56dc26cfbe06591f);
                  arg3_m804559b2ed25b43f.setPitch(local4_6_m56dc26cfbe06591f);
                  arg3_m804559b2ed25b43f.setSelfPosition(local5_7_m56dc26cfbe06591f);
               });
            }
         }
      }

      Iterator<Entry<SoundInstance, ChannelAccess.ChannelHandle>> local1_11_m56dc26cfbe06591f = this.instanceToChannel.entrySet().iterator();

      while (local1_11_m56dc26cfbe06591f.hasNext()) {
         Entry<SoundInstance, ChannelAccess.ChannelHandle> local2_12_m56dc26cfbe06591f = local1_11_m56dc26cfbe06591f.next();
         ChannelAccess.ChannelHandle local3_13_m56dc26cfbe06591f = local2_12_m56dc26cfbe06591f.getValue();
         SoundInstance local4_14_m56dc26cfbe06591f = local2_12_m56dc26cfbe06591f.getKey();
         float local5_15_m56dc26cfbe06591f = this.options.getSoundSourceVolume(local4_14_m56dc26cfbe06591f.getSource());
         if (local5_15_m56dc26cfbe06591f <= 0.0F) {
            local3_13_m56dc26cfbe06591f.execute(Channel::stop);
            local1_11_m56dc26cfbe06591f.remove();
         } else if (local3_13_m56dc26cfbe06591f.isStopped()) {
            int local6_17_m56dc26cfbe06591f = this.soundDeleteTime.get(local4_14_m56dc26cfbe06591f);
            if (local6_17_m56dc26cfbe06591f <= this.tickCount) {
               if (shouldLoopManually(local4_14_m56dc26cfbe06591f)) {
                  this.queuedSounds.put(local4_14_m56dc26cfbe06591f, this.tickCount + local4_14_m56dc26cfbe06591f.getDelay());
               }

               local1_11_m56dc26cfbe06591f.remove();
               LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", local3_13_m56dc26cfbe06591f);
               this.soundDeleteTime.remove(local4_14_m56dc26cfbe06591f);

               try {
                  this.instanceBySource.remove(local4_14_m56dc26cfbe06591f.getSource(), local4_14_m56dc26cfbe06591f);
               } catch (RuntimeException var8) {
               }

               if (local4_14_m56dc26cfbe06591f instanceof TickableSoundInstance) {
                  this.tickingSounds.remove(local4_14_m56dc26cfbe06591f);
               }
            }
         }
      }

      Iterator<Entry<SoundInstance, Integer>> local2_25_m56dc26cfbe06591f = this.queuedSounds.entrySet().iterator();

      while (local2_25_m56dc26cfbe06591f.hasNext()) {
         Entry<SoundInstance, Integer> local3_26_m56dc26cfbe06591f = local2_25_m56dc26cfbe06591f.next();
         if (this.tickCount >= local3_26_m56dc26cfbe06591f.getValue()) {
            SoundInstance local4_27_m56dc26cfbe06591f = local3_26_m56dc26cfbe06591f.getKey();
            if (local4_27_m56dc26cfbe06591f instanceof TickableSoundInstance) {
               ((TickableSoundInstance)local4_27_m56dc26cfbe06591f).tick();
            }

            this.play(local4_27_m56dc26cfbe06591f);
            local2_25_m56dc26cfbe06591f.remove();
         }
      }
   }

   private float calculatePitch(SoundInstance arg0_m4583bc9c7cd43b67) {
      return Mth.clamp(arg0_m4583bc9c7cd43b67.getPitch(), 0.5F, 2.0F);
   }

   @OnlyIn(Dist.CLIENT)
   enum DeviceCheckState {
      ONGOING,
      CHANGE_DETECTED,
      NO_CHANGE;
   }
}

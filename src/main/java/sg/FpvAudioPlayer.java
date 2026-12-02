package sg;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.world.phys.Vec3;

public final class FpvAudioPlayer {
   private static final Map<String, sg.FpvAudioPlayer.Pcm> pcmCache = new HashMap<>();
   private static final double DEFAULT_AUDIBLE_DISTANCE = 48.0;
   private static final List<sg.FpvAudioPlayer.Delayed> delayedSounds = new ArrayList<>();
   private static final double MAX_AUDIBLE_DISTANCE = 48.0;
   private static final double ATTENUATION_DISTANCE = 48.0;
   private static final float MIN_GAIN_VOLUME = 1.0E-4F;
   private static final double DECIBEL_AMPLITUDE_FACTOR = 20.0;
   private static final float MIN_PITCH = 0.1F;

   private static void setClipVolume(Clip clip, float volume) {
      try {
         FloatControl gainControl = (FloatControl)clip.getControl(Type.MASTER_GAIN);
         float clampedVolume = Math.max(MIN_GAIN_VOLUME, Math.min(1.0F, volume));
         float decibels = (float)(DECIBEL_AMPLITUDE_FACTOR * Math.log10(clampedVolume));
         gainControl.setValue(
            Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), decibels))
         );
      } catch (IllegalArgumentException gainControlUnavailable) {
      }
   }

   public static void playPositional(String name, Vec3 position, float volume, float pitch) {
      playGlobal(name, volume * distanceAttenuation(position), pitch);
   }

   public static void playGlobal(String name, float volume, float pitch) {
      Clip clip = openClip(name);
      if (clip != null) {
         setClipVolume(clip, volume);
         setClipPitch(clip, pitch);
         clip.addLineListener(event -> {
            if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
               clip.close();
            }
         });
         clip.start();
      }
   }

   private FpvAudioPlayer() {
   }

   private static sg.FpvAudioPlayer.Pcm loadPcm(String name) {
      sg.FpvAudioPlayer.Pcm cachedPcm = pcmCache.get(name);
      if (cachedPcm != null) {
         return cachedPcm;
      }

      String resourcePath = "/assets/britva/fpv/sound/" + name + ".ogg";

      try (InputStream input = sg.FpvAudioPlayer.class.getResourceAsStream(resourcePath)) {
         if (input == null) {
            System.err.println("[fpv] звук не найден: " + resourcePath);
            pcmCache.put(name, null);
            return null;
         } else {
            JOrbisAudioStream audioStream = new JOrbisAudioStream(new BufferedInputStream(input));
            AudioFormat format = audioStream.getFormat();
            ByteBuffer decodedBytes = audioStream.readAll();
            byte[] pcmBytes = new byte[decodedBytes.remaining()];
            decodedBytes.get(pcmBytes);
            audioStream.close();
            sg.FpvAudioPlayer.Pcm pcm = new sg.FpvAudioPlayer.Pcm(pcmBytes, format);
            pcmCache.put(name, pcm);
            return pcm;
         }
      } catch (Exception decodeFailure) {
         System.err.println("[fpv] не смог прочитать звук " + resourcePath + ": " + decodeFailure);
         pcmCache.put(name, null);
         return null;
      }
   }

   public static void enqueue(
      String name, Vec3 position, float volume, float pitch, int delayTicks
   ) {
      delayedSounds.add(
         new sg.FpvAudioPlayer.Delayed(name, position, volume, pitch, delayTicks)
      );
   }

   public static void tickQueue() {
      for (int index = delayedSounds.size() - 1; index >= 0; index--) {
         sg.FpvAudioPlayer.Delayed delayed = delayedSounds.get(index);
         if (delayed.ticks() <= 0) {
            delayedSounds.remove(index);
            if (delayed.pos() == null) {
               playGlobal(delayed.name(), delayed.volume(), delayed.pitch());
            } else {
               playPositional(
                  delayed.name(), delayed.pos(), delayed.volume(), delayed.pitch()
               );
            }
         } else {
            delayedSounds.set(
               index,
               new sg.FpvAudioPlayer.Delayed(
                  delayed.name(),
                  delayed.pos(),
                  delayed.volume(),
                  delayed.pitch(),
                  delayed.ticks() - 1
               )
            );
         }
      }
   }

   private static Clip openClip(String name) {
      sg.FpvAudioPlayer.Pcm pcm = loadPcm(name);
      if (pcm == null) {
         return null;
      }

      try {
         Clip clip = AudioSystem.getClip();
         clip.open(pcm.format(), pcm.data(), 0, pcm.data().length);
         return clip;
      } catch (Exception clipOpenFailure) {
         return null;
      }
   }

   public static sg.FpvAudioPlayer.Loop startLoop(String name) {
      Clip clip = openClip(name);
      if (clip == null) {
         return new sg.FpvAudioPlayer.Loop(null);
      }

      clip.loop(-1);
      return new sg.FpvAudioPlayer.Loop(clip);
   }

   public static void clearQueue() {
      delayedSounds.clear();
   }

   private static float distanceAttenuation(Vec3 position) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.gameRenderer == null) {
         return 1.0F;
      } else {
         Vec3 cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
         double distance = cameraPosition.distanceTo(position);
         if (distance <= 1.0) {
            return 1.0F;
         } else {
            return distance >= MAX_AUDIBLE_DISTANCE ? 0.0F : (float)(1.0 - distance / ATTENUATION_DISTANCE);
         }
      }
   }

   private static void setClipPitch(Clip clip, float pitch) {
      if (pitch != 1.0F) {
         try {
            FloatControl sampleRateControl = (FloatControl)clip.getControl(Type.SAMPLE_RATE);
            float sampleRate = clip.getFormat().getSampleRate() * Math.max(MIN_PITCH, pitch);
            sampleRateControl.setValue(
               Math.max(sampleRateControl.getMinimum(), Math.min(sampleRateControl.getMaximum(), sampleRate))
            );
         } catch (IllegalArgumentException pitchControlUnavailable) {
         }
      }
   }

   private record Delayed(String name, Vec3 pos, float volume, float pitch, int ticks) {
   }

   public static final class Loop {
      private final Clip clip;
      private float baseSampleRate;
      private static final float UNKNOWN_SAMPLE_RATE = -1.0F;
      private static final float MIN_PITCH = 0.1F;

      public void setPitch(float pitch) {
         if (this.clip != null && !(this.baseSampleRate <= 0.0F)) {
            try {
               FloatControl sampleRateControl = (FloatControl)this.clip.getControl(Type.SAMPLE_RATE);
               float sampleRate = this.baseSampleRate * Math.max(MIN_PITCH, pitch);
               sampleRateControl.setValue(
                  Math.max(sampleRateControl.getMinimum(), Math.min(sampleRateControl.getMaximum(), sampleRate))
               );
            } catch (IllegalArgumentException loopPitchControlUnavailable) {
            }
         }
      }

      public void stop() {
         if (this.clip != null) {
            if (this.clip.isRunning()) {
               this.clip.stop();
            }

            this.clip.flush();
            this.clip.close();
         }
      }

      public void setVolume(float volume) {
         if (this.clip != null) {
            sg.FpvAudioPlayer.setClipVolume(this.clip, volume);
         }
      }

      private Loop(Clip clip) {
         this.baseSampleRate = UNKNOWN_SAMPLE_RATE;
         this.clip = clip;
         if (clip != null) {
            this.baseSampleRate = clip.getFormat().getSampleRate();
         }
      }
   }

   private record Pcm(byte[] data, AudioFormat format) {
   }
}

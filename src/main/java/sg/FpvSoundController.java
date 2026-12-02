package sg;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class FpvSoundController {
   private static final String MOTOR_SOUND_NAME = "motor_loop";
   private static final String WIND_SOUND_NAME = "wind_loop";
   private static final String STATIC_SOUND_NAME = "static_loop";
   private static final String LAUNCH_SOUND_NAME = "launch";
   private static final String ARM_SOUND_NAME = "beep_arm";
   private static final String DISARM_SOUND_NAME = "beep_disarm";
   private static final String WARNING_SOUND_NAME = "beep_warn";
   private static final String EXPLOSION_SOUND_NAME = "explosion";
   private static final String FAR_EXPLOSION_SOUND_NAME = "explosion_far";
   private static final String DEBRIS_SOUND_NAME = "debris";
   private static final String CRACKLE_SOUND_NAME = "crackle_loop";
   private static final String FIZZLE_SOUND_NAME = "fizzle";
   private static final String RECALL_SOUND_NAME = "recall";
   private static sg.FpvAudioPlayer.Loop motorLoop;
   private static sg.FpvAudioPlayer.Loop windLoop;
   private static sg.FpvAudioPlayer.Loop staticLoop;
   private static float motorVolume;
   private static float windVolume;
   private static float staticVolume;
   private static boolean fadingOut;
   private static final double DEFAULT_REMOTE_AUDIBLE_DISTANCE = 40.0;
   private static final String LAUNCH_SOUND = "launch";
   private static final float LAUNCH_VOLUME = 0.9F;
   private static final String MOTOR_LOOP_SOUND = "motor_loop";
   private static final String WIND_LOOP_SOUND = "wind_loop";
   private static final String STATIC_LOOP_SOUND = "static_loop";
   private static final float INITIAL_LOOP_VOLUME = 0.001F;
   private static final float MOTOR_FADE_DECREMENT = 0.12F;
   private static final float WIND_FADE_DECREMENT = 0.12F;
   private static final float STATIC_FADE_DECREMENT = 0.12F;
   private static final float MOTOR_FADE_STOP_VOLUME = 0.01F;
   private static final float WIND_FADE_STOP_VOLUME = 0.01F;
   private static final float STATIC_FADE_STOP_VOLUME = 0.01F;
   private static final float MOTOR_IDLE_FADE_DECREMENT = 0.15F;
   private static final float WIND_IDLE_FADE_DECREMENT = 0.15F;
   private static final float STATIC_IDLE_FADE_DECREMENT = 0.15F;
   private static final float MOTOR_IDLE_STOP_VOLUME = 0.01F;
   private static final float WIND_IDLE_STOP_VOLUME = 0.01F;
   private static final float STATIC_IDLE_STOP_VOLUME = 0.01F;
   private static final float MOTOR_BASE_VOLUME = 0.3F;
   private static final float MOTOR_THROTTLE_VOLUME = 0.45F;
   private static final float MOTOR_BOOST_VOLUME = 0.1F;
   private static final float MOTOR_BASE_PITCH = 0.78F;
   private static final float MOTOR_THROTTLE_PITCH = 0.85F;
   private static final float MOTOR_BOOST_PITCH = 0.28F;
   private static final double MOTOR_SPEED_PITCH_FACTOR = 0.12;
   private static final double MOTOR_MAX_SPEED_PITCH = 0.25;
   private static final double WIND_SPEED_NORMALIZATION = 1.6;
   private static final double WIND_BOOST_SPEED_NORMALIZATION = 1.7;
   private static final float WIND_BASE_VOLUME = 0.85F;
   private static final float WIND_BOOST_VOLUME = 0.25F;
   private static final float WIND_MIN_VOLUME = 0.001F;
   private static final float WIND_BASE_PITCH = 0.85F;
   private static final float WIND_SPEED_PITCH = 0.5F;
   private static final float WIND_BOOST_PITCH = 0.1F;
   private static final float STATIC_SIGNAL_LOSS_VOLUME = 0.7F;
   private static final float STATIC_MIN_VOLUME = 0.001F;
   private static final double REMOTE_AUDIBLE_DISTANCE = 40.0;
   private static final float REMOTE_MOTOR_VOLUME = 0.55F;
   private static final float REMOTE_WIND_VOLUME = 0.001F;
   private static final float REMOTE_STATIC_VOLUME = 0.001F;
   private static final String ARM_SOUND = "beep_arm";
   private static final String DISARM_SOUND = "beep_disarm";
   private static final float ARM_CHANGE_VOLUME = 0.7F;
   private static final String WARNING_SOUND = "beep_warn";
   private static final float WARNING_VOLUME = 0.6F;
   private static final String RECALL_SOUND = "recall";
   private static final float RECALL_VOLUME = 0.6F;
   private static final String EXPLOSION_SOUND = "explosion";
   private static final float EXPLOSION_VOLUME = 3.2F;
   private static final float EXPLOSION_PITCH = 0.95F;
   private static final String DEBRIS_SOUND = "debris";
   private static final float DEBRIS_VOLUME = 1.4F;
   private static final String FAR_EXPLOSION_SOUND = "explosion_far";
   private static final float FAR_EXPLOSION_PITCH = 0.85F;
   private static final String CRACKLE_SOUND = "crackle_loop";
   private static final String FIZZLE_SOUND = "fizzle";
   private static final float FIZZLE_VOLUME = 1.2F;
   private static final double PITCH_JITTER_RANGE = 0.08;
   private static final double PITCH_JITTER_OFFSET = 0.04;

   private static float scaledVolume(float volume) {
      return (float)(volume * sg.FpvDroneSettings.get().soundVolumeMultiplier);
   }

   private static void applyLoopVolumes() {
      if (motorLoop != null) {
         motorLoop.setVolume(motorVolume);
      }

      if (windLoop != null) {
         windLoop.setVolume(windVolume);
      }

      if (staticLoop != null) {
         staticLoop.setVolume(staticVolume);
      }
   }

   public static void requestFadeOut() {
      fadingOut = true;
   }

   public static void playFizzle(Vec3 position) {
      sg.FpvAudioPlayer.playPositional(FIZZLE_SOUND, position, scaledVolume(FIZZLE_VOLUME), 1.0F);
   }

   private static float pitchJitter() {
      return (float)(Math.random() * PITCH_JITTER_RANGE - PITCH_JITTER_OFFSET);
   }

   public static void updateRemoteSound(Vec3 position) {
      sg.FpvAudioPlayer.tickQueue();
      if (motorLoop != null) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.gameRenderer != null) {
            double cameraDistance = minecraft.gameRenderer.getMainCamera().getPosition().distanceTo(position);
            float attenuation = (float)sg.AnimationMath.clamp(1.0 - cameraDistance / REMOTE_AUDIBLE_DISTANCE, 0.0, 1.0);
            motorVolume = scaledVolume(REMOTE_MOTOR_VOLUME * attenuation * attenuation);
            windVolume = REMOTE_WIND_VOLUME;
            staticVolume = REMOTE_STATIC_VOLUME;
            applyLoopVolumes();
         }
      }
   }

   private FpvSoundController() {
   }

   public static void playExplosion(Vec3 position) {
      sg.FpvAudioPlayer.playPositional(EXPLOSION_SOUND, position, scaledVolume(EXPLOSION_VOLUME), EXPLOSION_PITCH + pitchJitter());
      sg.FpvAudioPlayer.enqueue(DEBRIS_SOUND, position, scaledVolume(DEBRIS_VOLUME), 1.0F + pitchJitter(), 7);
   }

   public static void start() {
      stop();
      sg.FpvAudioPlayer.playGlobal(LAUNCH_SOUND, scaledVolume(LAUNCH_VOLUME), 1.0F);
      motorLoop = sg.FpvAudioPlayer.startLoop(MOTOR_LOOP_SOUND);
      windLoop = sg.FpvAudioPlayer.startLoop(WIND_LOOP_SOUND);
      staticLoop = sg.FpvAudioPlayer.startLoop(STATIC_LOOP_SOUND);
      motorVolume = windVolume = staticVolume = INITIAL_LOOP_VOLUME;
      fadingOut = false;
      applyLoopVolumes();
   }

   public static void playRecall() {
      sg.FpvAudioPlayer.playGlobal(RECALL_SOUND, scaledVolume(RECALL_VOLUME), 1.0F);
   }

   public static void playCrackle(Vec3 position) {
      sg.FpvAudioPlayer.playPositional(CRACKLE_SOUND, position, scaledVolume(1.0F), 1.0F);
   }

   public static void update(sg.FpvDroneState drone) {
      if (motorLoop != null) {
         if (fadingOut) {
            motorVolume = Math.max(0.0F, motorVolume - MOTOR_FADE_DECREMENT);
            windVolume = Math.max(0.0F, windVolume - WIND_FADE_DECREMENT);
            staticVolume = Math.max(0.0F, staticVolume - STATIC_FADE_DECREMENT);
            if (motorVolume <= MOTOR_FADE_STOP_VOLUME && windVolume <= WIND_FADE_STOP_VOLUME && staticVolume <= STATIC_FADE_STOP_VOLUME) {
               stop();
            } else {
               applyLoopVolumes();
            }
         } else if (drone.phase != sg.FpvDroneState.Phase.OFF
            && drone.phase != sg.FpvDroneState.Phase.EXPLODING
            && drone.phase != sg.FpvDroneState.Phase.RETURNING) {
            float throttle = drone.throttle;
            motorVolume = scaledVolume(MOTOR_BASE_VOLUME + MOTOR_THROTTLE_VOLUME * throttle + drone.boost * MOTOR_BOOST_VOLUME);
            motorLoop.setPitch(
               MOTOR_BASE_PITCH + throttle * MOTOR_THROTTLE_PITCH + drone.boost * MOTOR_BOOST_PITCH + (float)sg.AnimationMath.clamp(drone.speed() * MOTOR_SPEED_PITCH_FACTOR, 0.0, MOTOR_MAX_SPEED_PITCH)
            );
            float windSpeedRatio = (float)sg.AnimationMath.clamp(drone.speed() / (WIND_SPEED_NORMALIZATION + WIND_BOOST_SPEED_NORMALIZATION * drone.boost), 0.0, 1.0);
            windVolume = scaledVolume(windSpeedRatio * windSpeedRatio * (WIND_BASE_VOLUME + drone.boost * WIND_BOOST_VOLUME)) + WIND_MIN_VOLUME;
            windLoop.setPitch(WIND_BASE_PITCH + windSpeedRatio * WIND_SPEED_PITCH + drone.boost * WIND_BOOST_PITCH);
            float signalLoss = 1.0F - drone.signalStrength;
            staticVolume = scaledVolume(signalLoss * signalLoss * STATIC_SIGNAL_LOSS_VOLUME) + STATIC_MIN_VOLUME;
            applyLoopVolumes();
         } else {
            motorVolume = Math.max(0.0F, motorVolume - MOTOR_IDLE_FADE_DECREMENT);
            windVolume = Math.max(0.0F, windVolume - WIND_IDLE_FADE_DECREMENT);
            staticVolume = Math.max(0.0F, staticVolume - STATIC_IDLE_FADE_DECREMENT);
            if (motorVolume <= MOTOR_IDLE_STOP_VOLUME && windVolume <= WIND_IDLE_STOP_VOLUME && staticVolume <= STATIC_IDLE_STOP_VOLUME) {
               stop();
            } else {
               applyLoopVolumes();
            }
         }
      }
   }

   public static void playWarning() {
      sg.FpvAudioPlayer.playGlobal(WARNING_SOUND, scaledVolume(WARNING_VOLUME), 1.0F);
   }

   public static void playFailsafeWarning() {
      playWarning();
   }

   public static void queueFarExplosion(Vec3 position) {
      sg.FpvAudioPlayer.enqueue(FAR_EXPLOSION_SOUND, null, scaledVolume(1.0F), FAR_EXPLOSION_PITCH, 12);
   }

   public static void stop() {
      if (motorLoop != null) {
         motorLoop.stop();
      }

      if (windLoop != null) {
         windLoop.stop();
      }

      if (staticLoop != null) {
         staticLoop.stop();
      }

      staticLoop = null;
      windLoop = null;
      motorLoop = null;
      fadingOut = false;
      sg.FpvAudioPlayer.clearQueue();
   }

   public static void playArmChange(boolean armed) {
      sg.FpvAudioPlayer.playGlobal(armed ? ARM_SOUND : DISARM_SOUND, scaledVolume(ARM_CHANGE_VOLUME), 1.0F);
   }
}

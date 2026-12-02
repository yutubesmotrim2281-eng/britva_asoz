package britva.client.util.rotation;

import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.util.movement.WrappedMovementCorrection;
import net.minecraft.util.Mth;
import sg.AuraCombatHelpers;
import sg.RotationState;
import sg.RandomFloatRange;

public final class RotationController implements MinecraftAccess {
   private RotationController.State state = RotationController.State.IDLE;
   private float maxRotationStep;
   private int mode;
   private int aimDurationTicks;
   private int elapsedTicks;
   private int pausedTicks;
   private int priority;
   private boolean accumulatedSnapping;
   private final RotationStepAccumulator yawAccumulator = new RotationStepAccumulator();
   private final RotationStepAccumulator pitchAccumulator = new RotationStepAccumulator();
   private boolean backgroundUpdates;
   private Object backgroundPlayer;
   private boolean cameraFollowing;
   private static final float JITTER_YAW_PRIMARY_FREQUENCY = 0.8F;
   private static final double JITTER_YAW_PRIMARY_AMPLITUDE = 11.0;
   private static final double JITTER_YAW_SECOND_FREQUENCY = 0.04000001502137623;
   private static final double JITTER_YAW_SECOND_PHASE = 17.200010267039897;
   private static final double JITTER_YAW_SECOND_AMPLITUDE = 1.5;
   private static final double JITTER_YAW_THIRD_FREQUENCY = 0.10999997113093289;
   private static final double JITTER_YAW_THIRD_PHASE = 5.8000000238651515;
   private static final double JITTER_YAW_THIRD_AMPLITUDE = 3.0;
   private static final double JITTER_YAW_FOURTH_FREQUENCY = 0.07000004685868849;
   private static final double JITTER_YAW_FOURTH_PHASE = 12.300000009313816;
   private static final double JITTER_YAW_DIVISOR = 6.0;
   private static final double JITTER_PITCH_PRIMARY_FREQUENCY = 0.09999998815548458;
   private static final double JITTER_PITCH_SECOND_FREQUENCY = 0.029999993539464892;
   private static final double JITTER_PITCH_SECOND_PHASE = 54.10000012300467;
   private static final double JITTER_PITCH_SECOND_AMPLITUDE = 0.5;
   private static final double JITTER_PITCH_DIVISOR = 4.0;
   private static final float MIN_YAW_JITTER = -0.15F;
   private static final float MAX_YAW_JITTER = 0.15F;
   private static final float MIN_PITCH_JITTER = -0.15F;
   private static final float MAX_PITCH_JITTER = 0.15F;
   private static final float MODE_JITTER_PRIMARY_FREQUENCY = 0.31F;
   private static final double MODE_JITTER_PRIMARY_AMPLITUDE = 0.5;
   private static final float MODE_JITTER_SECOND_FREQUENCY = 0.73F;
   private static final float MODE_JITTER_SECOND_PHASE = 1.1F;
   private static final double MODE_JITTER_SECOND_AMPLITUDE = 0.3000000002422922;
   private static final float MODE_JITTER_THIRD_FREQUENCY = 1.7F;
   private static final float MODE_JITTER_THIRD_PHASE = 2.6F;
   private static final double MODE_JITTER_THIRD_AMPLITUDE = 0.19999998556632664;
   private static final double MODE_JITTER_SCALE = 12.0;
   private static final float MODE_JITTER_DIVISOR = 4.0F;
   private static final float MODE_ONE_MIN_YAW_FACTOR = 0.1F;
   private static final float MODE_ONE_MAX_YAW_FACTOR = 0.45F;
   private static final float MODE_ONE_MIN_PITCH_FACTOR = 0.1F;
   private static final float MODE_ONE_MAX_PITCH_FACTOR = 0.45F;
   private static final float MODE_ONE_MIN_PITCH = -90.0F;
   private static final float MODE_ONE_MAX_PITCH = 90.0F;
   private static final float MODE_SEVEN_EARLY_MIN_PITCH = -90.0F;
   private static final float MODE_SEVEN_EARLY_MAX_PITCH = 90.0F;
   private static final float MODE_SEVEN_MIN_YAW_FACTOR = 0.2F;
   private static final float MODE_SEVEN_MAX_YAW_FACTOR = 0.35F;
   private static final float MODE_SEVEN_MIN_PITCH_FACTOR = 0.2F;
   private static final float MODE_SEVEN_MAX_PITCH_FACTOR = 0.35F;
   private static final float MODE_SEVEN_MIN_PITCH = -90.0F;
   private static final float MODE_SEVEN_MAX_PITCH = 90.0F;
   private static final double SENSITIVITY_SCALE = 0.6000000498956214;
   private static final double SENSITIVITY_OFFSET = 0.19999998556632664;
   private static final double SENSITIVITY_CUBIC_SCALE = 8.0;
   private static final double SENSITIVITY_STEP_SCALE = 0.15000007F;
   private static final double SNAP_SENSITIVITY_SCALE = 0.6000000498956214;
   private static final double SNAP_SENSITIVITY_OFFSET = 0.19999998556632664;
   private static final double SNAP_SENSITIVITY_CUBIC_SCALE = 8.0;
   private static final double SNAP_QUOTIENT_STEP_SCALE = 0.15000007F;
   private static final double SNAP_RESULT_STEP_SCALE = 0.15000007F;
   private static final float ACCUMULATED_MIN_PITCH = -90.0F;
   private static final float ACCUMULATED_MAX_PITCH = 90.0F;
   private static final float SNAPPED_MIN_PITCH = -90.0F;
   private static final float SNAPPED_MAX_PITCH = 90.0F;

   public RotationController.State getState() {
      return this.state;
   }

   public void pauseRotation(int pausedTicks) {
      this.pausedTicks = Math.max(pausedTicks, 0);
   }

   public void requestAim(Rotation targetRotation, float stepLimit, int mode, int priority) {
      this.requestAim(targetRotation, stepLimit, stepLimit, mode, priority);
   }

   public static float snapToSensitivity(float previousAngle, float targetAngle) {
      double scaledSensitivity = mc.options.sensitivity().get() * SNAP_SENSITIVITY_SCALE + SNAP_SENSITIVITY_OFFSET;
      double cubedSensitivity = scaledSensitivity * scaledSensitivity * scaledSensitivity * SNAP_SENSITIVITY_CUBIC_SCALE;
      return (float)(
         previousAngle
            + Math.ceil((targetAngle - previousAngle) / cubedSensitivity / SNAP_QUOTIENT_STEP_SCALE) * cubedSensitivity * SNAP_RESULT_STEP_SCALE
      );
   }

   public void reset() {
      this.backgroundUpdates = false;
      this.backgroundPlayer = null;
      PlayerRotationInterpolator.reset();
      this.yawAccumulator.reset();
      this.pitchAccumulator.reset();
      if (!isSecondarySession() && this.state != RotationController.State.IDLE && mc.player != null) {
         RotationHandler.applyPlayerRotation(sg.RotationState.getCameraRotation());
      }

      CameraRotationHandler.removeOwner(this);
      this.state = RotationController.State.IDLE;
      this.elapsedTicks = 0;
      this.priority = 0;
   }

   public void setCameraFollowing(boolean cameraFollowing) {
      this.cameraFollowing = cameraFollowing;
   }

   public void requestAim(
      Rotation targetRotation, float aimStepLimit, float returnStepLimit, int mode, int priority
   ) {
      if (mc.player != null) {
         if (priority >= this.priority) {
            this.backgroundUpdates = false;
            this.backgroundPlayer = null;
            if (this.cameraFollowing && this.state != RotationController.State.IDLE) {
               targetRotation = getPerturbedCameraRotation();
            }

            if (this.state == RotationController.State.IDLE && !isSecondarySession()) {
               CameraRotationHandler.acquireOwner(this, mc.player.getYRot(), mc.player.getXRot());
            }

            this.maxRotationStep = returnStepLimit;
            this.mode = mode;
            this.aimDurationTicks = modeDurationTicks(mode);
            this.priority = priority;
            this.state = RotationController.State.AIM;
            this.elapsedTicks = 0;
            this.applyRotation(targetRotation, aimStepLimit, true);
         }
      }
   }

   private static float getCurrentPitch() {
      return PlayerRotationInterpolator.getTargetPitch();
   }

   public void setAccumulatedSnapping(boolean accumulatedSnapping) {
      if (this.accumulatedSnapping != accumulatedSnapping) {
         this.yawAccumulator.reset();
         this.pitchAccumulator.reset();
      }

      this.accumulatedSnapping = accumulatedSnapping;
   }

   public boolean isActive() {
      return this.state != RotationController.State.IDLE;
   }

   private static Rotation getPerturbedCameraRotation() {
      return addMicroJitter(new Rotation(CameraRotationHandler.getYaw(), CameraRotationHandler.getPitch()));
   }

   private static float getCurrentYaw() {
      return PlayerRotationInterpolator.getTargetYaw();
   }

   public void stopBackgroundUpdates() {
      this.backgroundUpdates = false;
      this.backgroundPlayer = null;
   }

   public static Rotation addMicroJitter(Rotation rotation) {
      float animationTime = mc.player.tickCount + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      float yawJitter = (float)(
         (
               Math.sin(animationTime * JITTER_YAW_PRIMARY_FREQUENCY) * JITTER_YAW_PRIMARY_AMPLITUDE
                  + Math.sin(animationTime * JITTER_YAW_SECOND_FREQUENCY + JITTER_YAW_SECOND_PHASE) * JITTER_YAW_SECOND_AMPLITUDE
                  + Math.sin(animationTime * JITTER_YAW_THIRD_FREQUENCY + JITTER_YAW_THIRD_PHASE) * JITTER_YAW_THIRD_AMPLITUDE
                  + Math.sin(animationTime * JITTER_YAW_FOURTH_FREQUENCY + JITTER_YAW_FOURTH_PHASE)
            )
            / JITTER_YAW_DIVISOR
      );
      float pitchJitter = (float)((Math.sin(animationTime * JITTER_PITCH_PRIMARY_FREQUENCY) + Math.sin(animationTime * JITTER_PITCH_SECOND_FREQUENCY + JITTER_PITCH_SECOND_PHASE) * JITTER_PITCH_SECOND_AMPLITUDE) / JITTER_PITCH_DIVISOR);
      return new Rotation(
         rotation.getYaw() + Mth.clamp(yawJitter, MIN_YAW_JITTER, MAX_YAW_JITTER),
         rotation.getPitch() + Mth.clamp(pitchJitter, MIN_PITCH_JITTER, MAX_PITCH_JITTER)
      );
   }

   public void tick() {
      if (mc.player != null) {
         PlayerRotationInterpolator.flush();
         this.elapsedTicks++;
         if (this.isWithinAimDuration() && !isSecondarySession()) {
            this.applyRotation(
               this.cameraFollowing ? getPerturbedCameraRotation() : this.getModeRotation(this.mode, this.elapsedTicks), this.maxRotationStep, false
            );
         }

         if (this.state == RotationController.State.AIM && this.elapsedTicks > this.aimDurationTicks) {
            if (isSecondarySession()) {
               CameraRotationHandler.removeOwner(this);
               this.state = RotationController.State.IDLE;
               this.priority = 0;
               return;
            }

            this.state = RotationController.State.RESET;
         }

         if (this.state == RotationController.State.RESET && this.applyRotation(sg.RotationState.getCameraRotation(), this.maxRotationStep, true)) {
            PlayerRotationInterpolator.flush();
            RotationHandler.applyPlayerRotation(sg.RotationState.getCameraRotation());
            CameraRotationHandler.removeOwner(this);
            this.state = RotationController.State.IDLE;
            this.priority = 0;
         }
      }
   }

   private boolean applyRotation(Rotation targetRotation, float maxStep, boolean resetElapsedTicks) {
      float currentYaw = getCurrentYaw();
      float currentPitch = getCurrentPitch();
      float yawError = Mth.wrapDegrees(targetRotation.getYaw() - currentYaw);
      float pitchError = targetRotation.getPitch() - currentPitch;
      float totalAngularError = Math.abs(yawError) + Math.abs(pitchError);
      float yawStepLimit = totalAngularError == 0.0F
         ? 0.0F
         : Math.abs(yawError / totalAngularError) * maxStep;
      float pitchStepLimit = totalAngularError == 0.0F
         ? 0.0F
         : Math.abs(pitchError / totalAngularError) * maxStep;
      float nextYaw = currentYaw
         + Mth.clamp(yawError, -yawStepLimit, yawStepLimit);
      float nextPitch = currentPitch
         + Mth.clamp(pitchError, -pitchStepLimit, pitchStepLimit);
      if (this.accumulatedSnapping) {
         double sensitivityStep = getSensitivityStep();
         nextYaw = currentYaw
            + this.yawAccumulator.quantize(Mth.wrapDegrees(nextYaw - currentYaw), sensitivityStep);
         nextPitch = Mth.clamp(
            currentPitch
               + this.pitchAccumulator.quantize(nextPitch - currentPitch, sensitivityStep),
            ACCUMULATED_MIN_PITCH,
            ACCUMULATED_MAX_PITCH
         );
      } else {
         nextYaw = snapToSensitivity(currentYaw, nextYaw);
         nextPitch = Mth.clamp(snapToSensitivity(currentPitch, nextPitch), SNAPPED_MIN_PITCH, SNAPPED_MAX_PITCH);
      }

      if (this.pausedTicks > 0) {
         nextYaw = currentYaw;
         nextPitch = currentPitch;
         this.pausedTicks--;
      }

      if (!isSecondarySession() && !this.cameraFollowing) {
         PlayerRotationInterpolator.setTarget(nextYaw, nextPitch);
      } else {
         mc.player.setYRot(nextYaw);
         mc.player.setXRot(nextPitch);
         mc.player.setYHeadRot(nextYaw);
      }

      Rotation nextRotation = new Rotation(nextYaw, nextPitch);
      if (resetElapsedTicks) {
         this.elapsedTicks = 0;
      }

      return nextRotation.angularDistance(targetRotation) < maxStep;
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      if (this.backgroundUpdates && !isSecondarySession() && mc.player != null && mc.player == this.backgroundPlayer) {
         WrappedMovementCorrection.correct(event, CameraRotationHandler.getYaw());
      }
   }

   private static int modeDurationTicks(int mode) {
      return switch (mode) {
         case 0 -> 1;
         case 1 -> 9;
         case 7 -> 30;
         default -> 10;
      };
   }

   @Subscribe
   public void onTick(PlayerUpdateEvent.PrePlayerTickEvent event) {
      if (this.backgroundUpdates) {
         if (!isSecondarySession()) {
            if (mc.player != null && mc.player == this.backgroundPlayer) {
               this.tick();
               if (this.state == RotationController.State.IDLE) {
                  this.backgroundUpdates = false;
                  this.backgroundPlayer = null;
               }
            } else {
               this.reset();
            }
         }
      }
   }

   private Rotation getModeRotation(int mode, int elapsedTicks) {
      float cameraYaw = CameraRotationHandler.getYaw();
      float cameraPitch = CameraRotationHandler.getPitch();
      float animationTime = mc.player.tickCount + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
      float jitter = (float)(
            (
                  Math.sin(animationTime * MODE_JITTER_PRIMARY_FREQUENCY) * MODE_JITTER_PRIMARY_AMPLITUDE
                     + Math.sin(animationTime * MODE_JITTER_SECOND_FREQUENCY + MODE_JITTER_SECOND_PHASE) * MODE_JITTER_SECOND_AMPLITUDE
                     + Math.sin(animationTime * MODE_JITTER_THIRD_FREQUENCY + MODE_JITTER_THIRD_PHASE) * MODE_JITTER_THIRD_AMPLITUDE
               )
               * MODE_JITTER_SCALE
         )
         / MODE_JITTER_DIVISOR;
      switch (mode) {
         case 1:
            float modeOneYaw = sg.AuraCombatHelpers.interpolateAngle(getCurrentYaw(), cameraYaw, sg.RandomFloatRange.between(MODE_ONE_MIN_YAW_FACTOR, MODE_ONE_MAX_YAW_FACTOR));
            float modeOnePitch = sg.AuraCombatHelpers.interpolateAngle(getCurrentPitch(), cameraPitch, sg.RandomFloatRange.between(MODE_ONE_MIN_PITCH_FACTOR, MODE_ONE_MAX_PITCH_FACTOR));
            return new Rotation(
               modeOneYaw + jitter, Mth.clamp(modeOnePitch + jitter, MODE_ONE_MIN_PITCH, MODE_ONE_MAX_PITCH)
            );
         case 7:
            if (elapsedTicks <= 20) {
               return new Rotation(getCurrentYaw() + jitter, Mth.clamp(getCurrentPitch() + jitter, MODE_SEVEN_EARLY_MIN_PITCH, MODE_SEVEN_EARLY_MAX_PITCH));
            }

            float modeSevenYaw = sg.AuraCombatHelpers.interpolateAngle(getCurrentYaw(), cameraYaw, sg.RandomFloatRange.between(MODE_SEVEN_MIN_YAW_FACTOR, MODE_SEVEN_MAX_YAW_FACTOR));
            float modeSevenPitch = sg.AuraCombatHelpers.interpolateAngle(getCurrentPitch(), cameraPitch, sg.RandomFloatRange.between(MODE_SEVEN_MIN_PITCH_FACTOR, MODE_SEVEN_MAX_PITCH_FACTOR));
            return new Rotation(
               modeSevenYaw + jitter, Mth.clamp(modeSevenPitch + jitter, MODE_SEVEN_MIN_PITCH, MODE_SEVEN_MAX_PITCH)
            );
         default:
            return new Rotation(cameraYaw + jitter, cameraPitch + jitter);
      }
   }

   public void continueInBackground() {
      if (!isSecondarySession() && mc.player != null && this.state != RotationController.State.IDLE) {
         this.backgroundUpdates = true;
         this.backgroundPlayer = mc.player;
      } else {
         this.reset();
      }
   }

   private static boolean isSecondarySession() {
      try {
         return BotSessionManager.getInstance().isContextSwapped();
      } catch (Throwable sessionCheckFailure) {
         return false;
      }
   }

   public static double getSensitivityStep() {
      double scaledSensitivity = mc.options.sensitivity().get() * SENSITIVITY_SCALE + SENSITIVITY_OFFSET;
      return scaledSensitivity * scaledSensitivity * scaledSensitivity * SENSITIVITY_CUBIC_SCALE * SENSITIVITY_STEP_SCALE;
   }

   public boolean isWithinAimDuration() {
      return this.elapsedTicks >= 2 && this.elapsedTicks <= this.aimDurationTicks && this.state != RotationController.State.IDLE;
   }

   public enum State {
      AIM,
      RESET,
      IDLE;
   }
}

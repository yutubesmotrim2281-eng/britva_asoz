package britva.client.util.rotation;

import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.util.input.MouseSensitivityUtils;
import britva.client.util.movement.MovementDirectionUtils;
import java.util.Map;
import java.util.WeakHashMap;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class SteppedRotationHandler extends RotationHandler {
   private static final Map<Object, SteppedRotationHandler.Snap> sessionSnapshots = new WeakHashMap<>();
   private Object sessionKey;
   private SteppedRotationHandler.RotationTask rotationTask = SteppedRotationHandler.RotationTask.IDLE;
   private float aimYawStepLimit;
   private float aimPitchStepLimit;
   private float returnYawStepLimit;
   private float returnPitchStepLimit;
   private int priority;
   private int resetAfterTicks;
   private int ticksSinceAim;
   private Rotation targetRotation;
   private boolean controlCamera;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;

   private static boolean isBotSession() {
      return BotSessionManager.getInstance().isContextSwapped();
   }

   public void reset() {
      this.setRotationTask(SteppedRotationHandler.RotationTask.IDLE);
      this.setPriority(0);
      if (!isBotSession()) {
         CameraRotationHandler.removeOwner(this);
      }
   }

   @Generated
   public SteppedRotationHandler setPriority(int priority) {
      this.priority = priority;
      return this;
   }

   @Generated
   public SteppedRotationHandler setReturnYawStepLimit(float returnYawStepLimit) {
      this.returnYawStepLimit = returnYawStepLimit;
      return this;
   }

   @Generated
   public SteppedRotationHandler setTicksSinceAim(int ticksSinceAim) {
      this.ticksSinceAim = ticksSinceAim;
      return this;
   }

   @Generated
   public SteppedRotationHandler setTargetRotation(Rotation targetRotation) {
      this.targetRotation = targetRotation;
      return this;
   }

   private void returnToCamera() {
      Rotation cameraRotation = isBotSession() && mc.player != null
         ? new Rotation(mc.player)
         : new Rotation(CameraRotationHandler.getYaw(), CameraRotationHandler.getPitch());
      if (this.stepTowardRotation(cameraRotation, this.getReturnYawStepLimit(), this.getReturnPitchStepLimit())) {
         applyPlayerRotation(cameraRotation);
         this.reset();
      }
   }

   @Generated
   public SteppedRotationHandler setReturnPitchStepLimit(float returnPitchStepLimit) {
      this.returnPitchStepLimit = returnPitchStepLimit;
      return this;
   }

   @Generated
   public SteppedRotationHandler setResetAfterTicks(int resetAfterTicks) {
      this.resetAfterTicks = resetAfterTicks;
      return this;
   }

   @Generated
   public SteppedRotationHandler setControlCamera(boolean controlCamera) {
      this.controlCamera = controlCamera;
      return this;
   }

   @Generated
   public float getAimPitchStepLimit() {
      return this.aimPitchStepLimit;
   }

   @Generated
   public SteppedRotationHandler setRotationTask(SteppedRotationHandler.RotationTask rotationTask) {
      this.rotationTask = rotationTask;
      return this;
   }

   public static void aim(
      Rotation targetRotation,
      float aimYawStepLimit,
      float aimPitchStepLimit,
      float returnYawStepLimit,
      float returnPitchStepLimit,
      int resetAfterTicks,
      int priority,
      boolean suppressCameraControl
   ) {
      SteppedRotationHandler handler = getInstance();
      handler.syncSessionState();
      if (handler.getPriority() <= priority) {
         handler.setControlCamera(!suppressCameraControl);
         if (handler.getRotationTask().equals(SteppedRotationHandler.RotationTask.IDLE)
            && !suppressCameraControl
            && !isBotSession()) {
            CameraRotationHandler.addOwner(handler);
         }

         handler.setAimYawStepLimit(aimYawStepLimit);
         handler.setAimPitchStepLimit(aimPitchStepLimit);
         handler.setReturnYawStepLimit(returnYawStepLimit);
         handler.setReturnPitchStepLimit(returnPitchStepLimit);
         handler.setResetAfterTicks(resetAfterTicks);
         handler.setPriority(priority);
         handler.setRotationTask(SteppedRotationHandler.RotationTask.AIM);
         handler.setTargetRotation(targetRotation);
         handler.stepTowardRotation(targetRotation, aimYawStepLimit, aimPitchStepLimit);
      }
   }

   private void syncSessionState() {
      if (Minecraft.getInstance().isSameThread()) {
         Object currentSessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         if (currentSessionKey != this.sessionKey) {
            if (this.sessionKey != null) {
               SteppedRotationHandler.Snap previousSnapshot = sessionSnapshots.computeIfAbsent(this.sessionKey, sessionKey -> new SteppedRotationHandler.Snap());
               previousSnapshot.rotationTask = this.rotationTask;
               previousSnapshot.aimYawStepLimit = this.aimYawStepLimit;
               previousSnapshot.aimPitchStepLimit = this.aimPitchStepLimit;
               previousSnapshot.returnYawStepLimit = this.returnYawStepLimit;
               previousSnapshot.returnPitchStepLimit = this.returnPitchStepLimit;
               previousSnapshot.priority = this.priority;
               previousSnapshot.resetAfterTicks = this.resetAfterTicks;
               previousSnapshot.ticksSinceAim = this.ticksSinceAim;
               previousSnapshot.targetRotation = this.targetRotation;
               previousSnapshot.controlCamera = this.controlCamera;
            }

            SteppedRotationHandler.Snap currentSnapshot = sessionSnapshots.computeIfAbsent(
               currentSessionKey, sessionKey -> new SteppedRotationHandler.Snap()
            );
            this.rotationTask = currentSnapshot.rotationTask;
            this.aimYawStepLimit = currentSnapshot.aimYawStepLimit;
            this.aimPitchStepLimit = currentSnapshot.aimPitchStepLimit;
            this.returnYawStepLimit = currentSnapshot.returnYawStepLimit;
            this.returnPitchStepLimit = currentSnapshot.returnPitchStepLimit;
            this.priority = currentSnapshot.priority;
            this.resetAfterTicks = currentSnapshot.resetAfterTicks;
            this.ticksSinceAim = currentSnapshot.ticksSinceAim;
            this.targetRotation = currentSnapshot.targetRotation;
            this.controlCamera = currentSnapshot.controlCamera;
            this.sessionKey = currentSessionKey;
         }
      }
   }

   @Generated
   public float getReturnYawStepLimit() {
      return this.returnYawStepLimit;
   }

   @Generated
   public SteppedRotationHandler setSessionKey(Object sessionKey) {
      this.sessionKey = sessionKey;
      return this;
   }

   @Generated
   public float getReturnPitchStepLimit() {
      return this.returnPitchStepLimit;
   }

   @Generated
   public Rotation getTargetRotation() {
      return this.targetRotation;
   }

   private void updateCameraControl() {
      if (!isBotSession()) {
         if (this.controlCamera && !this.rotationTask.equals(SteppedRotationHandler.RotationTask.IDLE)) {
            CameraRotationHandler.addOwner(this);
         } else {
            CameraRotationHandler.removeOwner(this);
         }
      }
   }

   @Generated
   public Object getSessionKey() {
      return this.sessionKey;
   }

   private boolean stepTowardRotation(Rotation targetRotation, float yawStepLimit, float pitchStepLimit) {
      if (mc.player == null) {
         return false;
      }

      Rotation currentRotation = new Rotation(mc.player);
      float yawError = Mth.wrapDegrees(targetRotation.getYaw() - currentRotation.getYaw());
      float pitchError = targetRotation.getPitch() - currentRotation.getPitch();
      float yawStep = Math.min(Math.abs(yawError), yawStepLimit);
      float pitchStep = Math.min(Math.abs(pitchError), pitchStepLimit);
      float nextYaw = mc.player.getYRot()
         + MouseSensitivityUtils.quantizeRotation(Mth.clamp(yawError, -yawStep, yawStep));
      mc.player.setYRot(nextYaw);
      float nextPitch = Mth.clamp(
         mc.player.getXRot()
            + MouseSensitivityUtils.quantizeRotation(Mth.clamp(pitchError, -pitchStep, pitchStep)),
         MIN_PITCH,
         MAX_PITCH
      );
      mc.player.setXRot(nextPitch);
      this.setTicksSinceAim(0);
      return new Rotation(mc.player).angularDistance(targetRotation) < 1.0F;
   }

   @Generated
   public SteppedRotationHandler setAimPitchStepLimit(float aimPitchStepLimit) {
      this.aimPitchStepLimit = aimPitchStepLimit;
      return this;
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      this.syncSessionState();
      if (this.isRotating()) {
         MovementDirectionUtils.correct(
            event, Mth.wrapDegrees(isBotSession() && mc.player != null ? mc.player.getYRot() : mc.gameRenderer.getMainCamera().getYRot())
         );
      }
   }

   @Generated
   public boolean isControlCamera() {
      return this.controlCamera;
   }

   @Generated
   public int getTicksSinceAim() {
      return this.ticksSinceAim;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.syncSessionState();
      if (this.getRotationTask().equals(SteppedRotationHandler.RotationTask.AIM) && this.getTicksSinceAim() > this.getResetAfterTicks()) {
         this.setRotationTask(SteppedRotationHandler.RotationTask.RESET);
      }

      if (this.getRotationTask().equals(SteppedRotationHandler.RotationTask.RESET)) {
         this.returnToCamera();
      }

      this.ticksSinceAim++;
      this.updateCameraControl();
   }

   @Generated
   public int getResetAfterTicks() {
      return this.resetAfterTicks;
   }

   public boolean isRotating() {
      this.syncSessionState();
      return !this.rotationTask.equals(SteppedRotationHandler.RotationTask.IDLE);
   }

   @Generated
   public SteppedRotationHandler setAimYawStepLimit(float aimYawStepLimit) {
      this.aimYawStepLimit = aimYawStepLimit;
      return this;
   }

   @Generated
   public float getAimYawStepLimit() {
      return this.aimYawStepLimit;
   }

   @Generated
   public SteppedRotationHandler.RotationTask getRotationTask() {
      return this.rotationTask;
   }

   public static void aim(
      Rotation targetRotation, float aimStepLimit, float returnStepLimit, int resetAfterTicks, int priority
   ) {
      aim(
         targetRotation,
         aimStepLimit,
         aimStepLimit,
         returnStepLimit,
         returnStepLimit,
         resetAfterTicks,
         priority,
         false
      );
   }

   public static SteppedRotationHandler getInstance() {
      return SmoothRotationHandler.getHandler(SteppedRotationHandler.class);
   }

   @Generated
   public int getPriority() {
      return this.priority;
   }

   public enum RotationTask {
      AIM,
      RESET,
      IDLE;
   }

   private static final class Snap {
      SteppedRotationHandler.RotationTask rotationTask = SteppedRotationHandler.RotationTask.IDLE;
      float aimYawStepLimit;
      float aimPitchStepLimit;
      float returnYawStepLimit;
      float returnPitchStepLimit;
      int priority;
      int resetAfterTicks;
      int ticksSinceAim;
      Rotation targetRotation;
      boolean controlCamera;
   }
}

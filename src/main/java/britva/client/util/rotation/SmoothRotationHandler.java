package britva.client.util.rotation;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.utils.IInputOverrideHandler;
import baritone.api.utils.input.Input;
import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.MovementInputEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.util.input.MouseSensitivityUtils;
import britva.client.util.movement.MovementDirectionUtils;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class SmoothRotationHandler extends RotationHandler {
   private static final ConcurrentMap<Class<? extends RotationHandler>, RotationHandler> handlersByClass = new ConcurrentHashMap<>();
   private static final Map<Object, SmoothRotationHandler.Snap> sessionSnapshots = new WeakHashMap<>();
   private Object sessionKey;
   private SmoothRotationHandler.RotationTask rotationTask = SmoothRotationHandler.RotationTask.IDLE;
   private float aimYawDivisor;
   private float aimPitchDivisor;
   private float returnYawDivisor;
   private float returnPitchDivisor;
   private int priority;
   private int resetAfterTicks;
   private int ticksSinceAim;
   private Rotation targetRotation;
   private boolean controlCamera;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.syncSessionState();
      if (this.getRotationTask().equals(SmoothRotationHandler.RotationTask.AIM) && this.getTicksSinceAim() > this.getResetAfterTicks()) {
         this.setRotationTask(SmoothRotationHandler.RotationTask.RESET);
      }

      if (this.getRotationTask().equals(SmoothRotationHandler.RotationTask.RESET)) {
         this.returnToCamera();
      }

      this.ticksSinceAim++;
      this.updateCameraControl();
   }

   @Generated
   public SmoothRotationHandler setReturnYawDivisor(float returnYawDivisor) {
      this.returnYawDivisor = returnYawDivisor;
      return this;
   }

   @Generated
   public SmoothRotationHandler.RotationTask getRotationTask() {
      return this.rotationTask;
   }

   public void reset() {
      this.syncSessionState();
      this.setRotationTask(SmoothRotationHandler.RotationTask.IDLE);
      this.setPriority(0);
      if (!isBotSession()) {
         CameraRotationHandler.removeOwner(this);
      }
   }

   private float smoothAngle(float currentAngle, double targetAngle, float divisor) {
      float wrappedError = (float)Mth.wrapDegrees(targetAngle - currentAngle);
      float stepMagnitude = Math.abs(wrappedError / divisor);
      float signedStep = stepMagnitude * Math.signum(Math.signum(wrappedError));
      if (Math.abs(signedStep) > Math.abs(wrappedError)) {
         signedStep = wrappedError;
      }

      return currentAngle + MouseSensitivityUtils.quantizeRotation(signedStep);
   }

   public boolean isRotating() {
      return !this.rotationTask.equals(SmoothRotationHandler.RotationTask.IDLE);
   }

   @Generated
   public SmoothRotationHandler setSessionKey(Object sessionKey) {
      this.sessionKey = sessionKey;
      return this;
   }

   public void resetAndReleaseCamera() {
      this.reset();
      if (!isBotSession()) {
         CameraRotationHandler.removeOwner(this);
      }
   }

   @Subscribe
   public void onMovementInput(MovementInputEvent event) {
      this.syncSessionState();
      if (this.isRotating()) {
         float cameraYaw = (!isBotSession() || mc.player == null) && !this.isBaritoneMoving()
            ? mc.gameRenderer.getMainCamera().getYRot()
            : (mc.player == null ? 0.0F : mc.player.getYRot());
         MovementDirectionUtils.correct(event, Mth.wrapDegrees(cameraYaw));
      }
   }

   @Generated
   public int getTicksSinceAim() {
      return this.ticksSinceAim;
   }

   private void updateCameraControl() {
      if (!isBotSession()) {
         if (this.controlCamera && !this.rotationTask.equals(SmoothRotationHandler.RotationTask.IDLE)) {
            CameraRotationHandler.addOwner(this);
         } else {
            CameraRotationHandler.removeOwner(this);
         }
      }
   }

   private void syncSessionState() {
      if (Minecraft.getInstance().isSameThread()) {
         Object currentSessionKey = BotSessionManager.getInstance().getCurrentOwnerKey();
         if (currentSessionKey != this.sessionKey) {
            if (this.sessionKey != null) {
               SmoothRotationHandler.Snap previousSnapshot = sessionSnapshots.computeIfAbsent(this.sessionKey, sessionKey -> new SmoothRotationHandler.Snap());
               previousSnapshot.rotationTask = this.rotationTask;
               previousSnapshot.aimYawDivisor = this.aimYawDivisor;
               previousSnapshot.aimPitchDivisor = this.aimPitchDivisor;
               previousSnapshot.returnYawDivisor = this.returnYawDivisor;
               previousSnapshot.returnPitchDivisor = this.returnPitchDivisor;
               previousSnapshot.priority = this.priority;
               previousSnapshot.resetAfterTicks = this.resetAfterTicks;
               previousSnapshot.ticksSinceAim = this.ticksSinceAim;
               previousSnapshot.targetRotation = this.targetRotation;
               previousSnapshot.controlCamera = this.controlCamera;
            }

            SmoothRotationHandler.Snap currentSnapshot = sessionSnapshots.computeIfAbsent(
               currentSessionKey, sessionKey -> new SmoothRotationHandler.Snap()
            );
            this.rotationTask = currentSnapshot.rotationTask;
            this.aimYawDivisor = currentSnapshot.aimYawDivisor;
            this.aimPitchDivisor = currentSnapshot.aimPitchDivisor;
            this.returnYawDivisor = currentSnapshot.returnYawDivisor;
            this.returnPitchDivisor = currentSnapshot.returnPitchDivisor;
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
   public SmoothRotationHandler setTargetRotation(Rotation targetRotation) {
      this.targetRotation = targetRotation;
      return this;
   }

   @Generated
   public SmoothRotationHandler setPriority(int priority) {
      this.priority = priority;
      return this;
   }

   @Generated
   public SmoothRotationHandler setResetAfterTicks(int resetAfterTicks) {
      this.resetAfterTicks = resetAfterTicks;
      return this;
   }

   private boolean stepTowardRotation(Rotation targetRotation, float yawDivisor, float pitchDivisor) {
      if (mc.player == null) {
         return false;
      }

      mc.player.setYRot(this.smoothAngle(mc.player.getYRot(), targetRotation.getYaw(), yawDivisor));
      mc.player.setXRot(Mth.clamp(this.smoothAngle(mc.player.getXRot(), targetRotation.getPitch(), pitchDivisor), MIN_PITCH, MAX_PITCH));
      return new Rotation(mc.player).angularDistance(targetRotation) < 1.0F;
   }

   public boolean applyAimRotation() {
      this.syncSessionState();
      if (this.getRotationTask().equals(SmoothRotationHandler.RotationTask.AIM) && this.targetRotation != null) {
         this.stepTowardRotation(this.targetRotation, this.getAimYawDivisor(), this.getAimPitchDivisor());
         return true;
      } else {
         return false;
      }
   }

   @Generated
   public float getReturnPitchDivisor() {
      return this.returnPitchDivisor;
   }

   @Generated
   public boolean isControlCamera() {
      return this.controlCamera;
   }

   @Generated
   public Rotation getTargetRotation() {
      return this.targetRotation;
   }

   public static void aim(
      Rotation targetRotation,
      float aimYawDivisor,
      float aimPitchDivisor,
      float returnYawDivisor,
      float returnPitchDivisor,
      int resetAfterTicks,
      int priority,
      boolean suppressCameraControl,
      boolean deferImmediateStep
   ) {
      SmoothRotationHandler handler = getInstance();
      handler.syncSessionState();
      if (handler.getPriority() <= priority) {
         handler.setControlCamera(!suppressCameraControl);
         if (handler.getRotationTask().equals(SmoothRotationHandler.RotationTask.IDLE) && !suppressCameraControl && !isBotSession()) {
            CameraRotationHandler.addOwner(handler);
         }

         handler.setAimYawDivisor(aimYawDivisor);
         handler.setAimPitchDivisor(aimPitchDivisor);
         handler.setReturnYawDivisor(returnYawDivisor);
         handler.setReturnPitchDivisor(returnPitchDivisor);
         handler.setResetAfterTicks(resetAfterTicks);
         handler.setPriority(priority);
         handler.setRotationTask(SmoothRotationHandler.RotationTask.AIM);
         handler.setTargetRotation(targetRotation);
         handler.setTicksSinceAim(0);
         if (!deferImmediateStep) {
            handler.stepTowardRotation(targetRotation, aimYawDivisor, aimPitchDivisor);
         }
      }
   }

   @Generated
   public float getAimPitchDivisor() {
      return this.aimPitchDivisor;
   }

   public static <T extends RotationHandler> T getHandler(Class<T> handlerClass) {
      return handlerClass.cast(
         handlersByClass.computeIfAbsent(
            handlerClass,
            cachedHandlerClass -> BritvaClient.getInstance().getRotationHandlers().findHandler((Class<? extends RotationHandler>)cachedHandlerClass)
         )
      );
   }

   public static SmoothRotationHandler getInstance() {
      return getHandler(SmoothRotationHandler.class);
   }

   @Generated
   public float getAimYawDivisor() {
      return this.aimYawDivisor;
   }

   @Generated
   public Object getSessionKey() {
      return this.sessionKey;
   }

   @Generated
   public float getReturnYawDivisor() {
      return this.returnYawDivisor;
   }

   @Generated
   public int getPriority() {
      return this.priority;
   }

   private void returnToCamera() {
      Rotation cameraRotation = isBotSession() && mc.player != null
         ? new Rotation(mc.player)
         : new Rotation(CameraRotationHandler.getYaw(), CameraRotationHandler.getPitch());
      if (this.stepTowardRotation(cameraRotation, this.getReturnYawDivisor(), this.getReturnPitchDivisor())) {
         applyPlayerRotation(cameraRotation);
         this.reset();
      }
   }

   @Generated
   public SmoothRotationHandler setRotationTask(SmoothRotationHandler.RotationTask rotationTask) {
      this.rotationTask = rotationTask;
      return this;
   }

   @Generated
   public SmoothRotationHandler setAimPitchDivisor(float aimPitchDivisor) {
      this.aimPitchDivisor = aimPitchDivisor;
      return this;
   }

   @Generated
   public SmoothRotationHandler setTicksSinceAim(int ticksSinceAim) {
      this.ticksSinceAim = ticksSinceAim;
      return this;
   }

   @Generated
   public SmoothRotationHandler setReturnPitchDivisor(float returnPitchDivisor) {
      this.returnPitchDivisor = returnPitchDivisor;
      return this;
   }

   public static void aim(
      Rotation targetRotation,
      float aimYawDivisor,
      float aimPitchDivisor,
      float returnYawDivisor,
      float returnPitchDivisor,
      int resetAfterTicks,
      int priority,
      boolean suppressCameraControl
   ) {
      aim(
         targetRotation,
         aimYawDivisor,
         aimPitchDivisor,
         returnYawDivisor,
         returnPitchDivisor,
         resetAfterTicks,
         priority,
         suppressCameraControl,
         false
      );
   }

   private boolean isBaritoneMoving() {
      try {
         if (mc.player == null) {
            return false;
         }

         IBaritone baritone = BaritoneAPI.getProvider().getBaritoneForPlayer(mc.player);
         if (baritone == null) {
            return false;
         }

         IInputOverrideHandler inputOverride = baritone.getInputOverrideHandler();
         return inputOverride.isInputForcedDown(Input.MOVE_FORWARD)
            || inputOverride.isInputForcedDown(Input.MOVE_BACK)
            || inputOverride.isInputForcedDown(Input.MOVE_LEFT)
            || inputOverride.isInputForcedDown(Input.MOVE_RIGHT);
      } catch (Throwable baritoneLookupFailure) {
         return false;
      }
   }

   @Generated
   public int getResetAfterTicks() {
      return this.resetAfterTicks;
   }

   private static boolean isBotSession() {
      return BotSessionManager.getInstance().isContextSwapped();
   }

   @Generated
   public SmoothRotationHandler setControlCamera(boolean controlCamera) {
      this.controlCamera = controlCamera;
      return this;
   }

   public static void aim(
      Rotation targetRotation, float aimDivisor, float returnDivisor, int resetAfterTicks, int priority
   ) {
      aim(
         targetRotation,
         aimDivisor,
         aimDivisor,
         returnDivisor,
         returnDivisor,
         resetAfterTicks,
         priority,
         false
      );
   }

   @Generated
   public SmoothRotationHandler setAimYawDivisor(float aimYawDivisor) {
      this.aimYawDivisor = aimYawDivisor;
      return this;
   }

   public enum RotationTask {
      AIM,
      RESET,
      IDLE;
   }

   private static final class Snap {
      SmoothRotationHandler.RotationTask rotationTask = SmoothRotationHandler.RotationTask.IDLE;
      float aimYawDivisor;
      float aimPitchDivisor;
      float returnYawDivisor;
      float returnPitchDivisor;
      int priority;
      int resetAfterTicks;
      int ticksSinceAim;
      Rotation targetRotation;
      boolean controlCamera;
   }
}

package sg;

import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.util.rotation.CameraRotationHandler;
import britva.client.util.rotation.Rotation;
import britva.client.util.rotation.RotationHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class CameraRotationTaskController {
   private static sg.CameraRotationTaskController.RotationTask taskState = sg.CameraRotationTaskController.RotationTask.IDLE;
   public static Minecraft mc = Minecraft.getInstance();
   private static float rotationStep;
   private static int priority;
   private static int resetDelayTicks;
   private static int elapsedTicks;
   private static Object taskOwner;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;

   private static boolean stepTowards(Rotation targetRotation, float step) {
      Rotation currentRotation = new Rotation(mc.player);
      float yawDelta = Mth.wrapDegrees(targetRotation.getYaw() - currentRotation.getYaw());
      float pitchDelta = targetRotation.getPitch() - currentRotation.getPitch();
      float totalDelta = Math.abs(yawDelta) + Math.abs(pitchDelta);
      float yawStep = totalDelta == 0.0F
         ? 0.0F
         : Math.abs(yawDelta / totalDelta) * step;
      float pitchStep = totalDelta == 0.0F
         ? 0.0F
         : Math.abs(pitchDelta / totalDelta) * step;
      float nextYaw = mc.player.getYRot()
         + sg.MouseRotationQuantizer.quantizeDelta(Mth.clamp(yawDelta, -yawStep, yawStep));
      mc.player.setYRot(nextYaw);
      float nextPitch = Mth.clamp(
         mc.player.getXRot() + sg.MouseRotationQuantizer.quantizeDelta(Mth.clamp(pitchDelta, -pitchStep, pitchStep)), MIN_PITCH, MAX_PITCH
      );
      mc.player.setXRot(nextPitch);
      Rotation appliedRotation = new Rotation(mc.player);
      elapsedTicks = 0;
      return appliedRotation.angularDistance(targetRotation) < rotationStep;
   }

   public static void aim(Rotation targetRotation, float step, int resetDelayTicks, int priority) {
      aim(targetRotation, step, resetDelayTicks, priority, null);
   }

   public static void aim(
      Rotation targetRotation, float step, int requestedResetDelayTicks, int requestedPriority, Object owner
   ) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         if (mc.player != null) {
            if (priority <= requestedPriority) {
               if (taskState == sg.CameraRotationTaskController.RotationTask.IDLE) {
                  CameraRotationHandler.addOwner(sg.CameraRotationTaskController.class);
               }

               rotationStep = step;
               resetDelayTicks = requestedResetDelayTicks;
               priority = requestedPriority;
               taskOwner = owner;
               taskState = sg.CameraRotationTaskController.RotationTask.AIM;
               stepTowards(targetRotation, step);
            }
         }
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         if (mc.player != null) {
            elapsedTicks++;
            if (taskState == sg.CameraRotationTaskController.RotationTask.AIM && elapsedTicks > resetDelayTicks) {
               taskState = sg.CameraRotationTaskController.RotationTask.RESET;
            }

            if (taskState == sg.CameraRotationTaskController.RotationTask.RESET) {
               Rotation cameraRotation = sg.RotationState.getCameraRotation();
               if (stepTowards(cameraRotation, rotationStep)) {
                  RotationHandler.applyPlayerRotation(cameraRotation);
                  taskState = sg.CameraRotationTaskController.RotationTask.IDLE;
                  priority = 0;
                  taskOwner = null;
                  CameraRotationHandler.removeOwner(sg.CameraRotationTaskController.class);
               }
            }
         }
      }
   }

   public static void cancelOwnedTask(Object owner) {
      if (owner != null && taskOwner == owner) {
         taskState = sg.CameraRotationTaskController.RotationTask.IDLE;
         priority = 0;
         elapsedTicks = 0;
         taskOwner = null;
         CameraRotationHandler.removeOwner(sg.CameraRotationTaskController.class);
      }
   }

   private enum RotationTask {
      AIM,
      RESET,
      IDLE;
   }
}

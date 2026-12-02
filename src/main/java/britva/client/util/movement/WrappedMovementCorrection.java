package britva.client.util.movement;

import britva.client.api.MinecraftAccess;
import britva.client.event.impl.MovementInputEvent;
import net.minecraft.util.Mth;

public final class WrappedMovementCorrection implements MinecraftAccess {
   private static final float INITIAL_BEST_ERROR = Float.MAX_VALUE;
   private static final float MIN_FORWARD_INPUT = -1.0F;
   private static final float MIN_LEFT_INPUT = -1.0F;
   private static final float BACKWARD_YAW_OFFSET = 180.0F;
   private static final float LEFT_BACKWARD_TURN_SCALE = -0.5F;
   private static final float LEFT_FORWARD_TURN_SCALE = 0.5F;
   private static final float LEFT_TURN_DEGREES = -90.0F;
   private static final float RIGHT_BACKWARD_TURN_SCALE = -0.5F;
   private static final float RIGHT_FORWARD_TURN_SCALE = 0.5F;
   private static final float RIGHT_TURN_DEGREES = 90.0F;

   private WrappedMovementCorrection() {
   }

   private static double directionRadians(float yaw, double forward, double left) {
      float forwardYaw = forward < 0.0 ? yaw + BACKWARD_YAW_OFFSET : yaw;
      float sideYawOffset;
      if (left > 0.0) {
         float leftTurnScale = forward < 0.0 ? LEFT_BACKWARD_TURN_SCALE : (forward > 0.0 ? LEFT_FORWARD_TURN_SCALE : 1.0F);
         sideYawOffset = LEFT_TURN_DEGREES * leftTurnScale;
      } else if (left < 0.0) {
         float rightTurnScale = forward < 0.0 ? RIGHT_BACKWARD_TURN_SCALE : (forward > 0.0 ? RIGHT_FORWARD_TURN_SCALE : 1.0F);
         sideYawOffset = RIGHT_TURN_DEGREES * rightTurnScale;
      } else {
         sideYawOffset = 0.0F;
      }

      return Math.toRadians(forwardYaw + sideYawOffset);
   }

   private static void setMovement(MovementInputEvent event, float forward, float left) {
      event.setForwardImpulse(forward);
      event.setLeftImpulse(left);
   }

   public static void correct(MovementInputEvent event, float targetYaw) {
      if (mc.player != null) {
         float forward = event.getForwardImpulse();
         float left = event.getLeftImpulse();
         if (forward != 0.0F || left != 0.0F) {
            double desiredDirection = Mth.wrapDegrees(
               Math.toDegrees(directionRadians(targetYaw, forward, left))
            );
            float bestForward = 0.0F;
            float bestLeft = 0.0F;
            float bestError = INITIAL_BEST_ERROR;

            for (float candidateForward = MIN_FORWARD_INPUT; candidateForward <= 1.0F; candidateForward++) {
               for (float candidateLeft = MIN_LEFT_INPUT; candidateLeft <= 1.0F; candidateLeft++) {
                  if (candidateForward != 0.0F || candidateLeft != 0.0F) {
                     double candidateDirection = Mth.wrapDegrees(
                        Math.toDegrees(directionRadians(mc.player.getYRot(), candidateForward, candidateLeft))
                     );
                     float error = Math.abs(Mth.wrapDegrees((float)(desiredDirection - candidateDirection)));
                     if (error < bestError) {
                        bestError = error;
                        bestForward = candidateForward;
                        bestLeft = candidateLeft;
                     }
                  }
               }
            }

            setMovement(event, bestForward, bestLeft);
         }
      }
   }

   public static void stop(MovementInputEvent event) {
      setMovement(event, 0.0F, 0.0F);
   }
}

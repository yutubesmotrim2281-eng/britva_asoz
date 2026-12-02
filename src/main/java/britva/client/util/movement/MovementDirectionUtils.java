package britva.client.util.movement;

import britva.client.api.MinecraftAccess;
import britva.client.event.impl.MovementInputEvent;
import net.minecraft.util.Mth;

public class MovementDirectionUtils implements MinecraftAccess {
   private static final float DOUBLE_INPUT_BACKWARD_YAW_OFFSET = 180.0F;
   private static final float DOUBLE_INPUT_BACKWARD_TURN_SCALE = -0.5F;
   private static final float DOUBLE_INPUT_FORWARD_TURN_SCALE = 0.5F;
   private static final float DOUBLE_INPUT_LEFT_TURN_DEGREES = 90.0F;
   private static final float DOUBLE_INPUT_RIGHT_TURN_DEGREES = 90.0F;
   private static final float FLOAT_INPUT_BACKWARD_YAW_OFFSET = 180.0F;
   private static final float FLOAT_INPUT_BACKWARD_TURN_SCALE = -0.5F;
   private static final float FLOAT_INPUT_FORWARD_TURN_SCALE = 0.5F;
   private static final float FLOAT_INPUT_LEFT_TURN_DEGREES = 90.0F;
   private static final float FLOAT_INPUT_RIGHT_TURN_DEGREES = 90.0F;
   private static final float INITIAL_BEST_ERROR = Float.MAX_VALUE;
   private static final float MIN_FORWARD_INPUT = -1.0F;
   private static final float MIN_LEFT_INPUT = -1.0F;

   public static double directionRadians(float yaw, double forward, double left) {
      if (forward < 0.0) {
         yaw += DOUBLE_INPUT_BACKWARD_YAW_OFFSET;
      }

      float turnScale = 1.0F;
      if (forward < 0.0) {
         turnScale = DOUBLE_INPUT_BACKWARD_TURN_SCALE;
      } else if (forward > 0.0) {
         turnScale = DOUBLE_INPUT_FORWARD_TURN_SCALE;
      }

      if (left > 0.0) {
         yaw -= DOUBLE_INPUT_LEFT_TURN_DEGREES * turnScale;
      }

      if (left < 0.0) {
         yaw += DOUBLE_INPUT_RIGHT_TURN_DEGREES * turnScale;
      }

      return Math.toRadians(yaw);
   }

   public static void correct(MovementInputEvent event, float targetYaw) {
      float forward = event.getForwardImpulse();
      float left = event.getLeftImpulse();
      double desiredDirection = Mth.wrapDegrees(
         Math.toDegrees(
            directionRadians(mc.player.isFallFlying() ? mc.player.getYRot() : targetYaw, forward, left)
         )
      );
      if (forward != 0.0F || left != 0.0F) {
         float bestForward = 0.0F;
         float bestLeft = 0.0F;
         float bestError = INITIAL_BEST_ERROR;

         for (float candidateForward = MIN_FORWARD_INPUT; candidateForward <= 1.0F; candidateForward++) {
            for (float candidateLeft = MIN_LEFT_INPUT; candidateLeft <= 1.0F; candidateLeft++) {
               if (candidateLeft != 0.0F || candidateForward != 0.0F) {
                  double candidateDirection = Mth.wrapDegrees(
                     Math.toDegrees(directionRadians(mc.player.getYRot(), candidateForward, candidateLeft))
                  );
                  double error = Math.abs(desiredDirection - candidateDirection);
                  if (error < bestError) {
                     bestError = (float)error;
                     bestForward = candidateForward;
                     bestLeft = candidateLeft;
                  }
               }
            }
         }

         event.setForwardImpulse(bestForward);
         event.setLeftImpulse(bestLeft);
      }
   }

   public static boolean isMoving() {
      return mc.player.input.forwardImpulse != 0.0F || mc.player.input.leftImpulse != 0.0F;
   }

   public static double directionRadians(float yaw, float forward, float left) {
      if (forward < 0.0F) {
         yaw += FLOAT_INPUT_BACKWARD_YAW_OFFSET;
      }

      float turnScale = 1.0F;
      if (forward < 0.0F) {
         turnScale = FLOAT_INPUT_BACKWARD_TURN_SCALE;
      }

      if (forward > 0.0F) {
         turnScale = FLOAT_INPUT_FORWARD_TURN_SCALE;
      }

      if (left > 0.0F) {
         yaw -= FLOAT_INPUT_LEFT_TURN_DEGREES * turnScale;
      }

      if (left < 0.0F) {
         yaw += FLOAT_INPUT_RIGHT_TURN_DEGREES * turnScale;
      }

      return Math.toRadians(yaw);
   }
}

package britva.client.util.rotation;

import britva.client.api.MinecraftAccess;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

public final class PlayerRotationInterpolator implements MinecraftAccess {
   private static boolean active;
   private static LocalPlayer player;
   private static float startYaw;
   private static float startPitch;
   private static float targetYaw;
   private static float targetPitch;
   private static final float TARGET_MIN_PITCH = -90.0F;
   private static final float TARGET_MAX_PITCH = 90.0F;
   private static final float FLUSH_MIN_PITCH = -90.0F;
   private static final float FLUSH_MAX_PITCH = 90.0F;
   private static final float UPDATE_MIN_PITCH = -90.0F;
   private static final float UPDATE_MAX_PITCH = 90.0F;
   private static final double MIN_QUANTIZATION_STEP = 1.0E-6;

   private PlayerRotationInterpolator() {
   }

   public static void reset() {
      active = false;
      player = null;
   }

   public static void flush() {
      if (active) {
         LocalPlayer currentPlayer = mc.player;
         if (currentPlayer != null && currentPlayer == player) {
            currentPlayer.setYRot(targetYaw);
            currentPlayer.setXRot(Mth.clamp(targetPitch, FLUSH_MIN_PITCH, FLUSH_MAX_PITCH));
            currentPlayer.setYHeadRot(targetYaw);
            active = false;
            player = null;
         }
      }
   }

   public static void setTarget(float yaw, float pitch) {
      LocalPlayer currentPlayer = mc.player;
      if (currentPlayer != null) {
         flush();
         player = currentPlayer;
         startYaw = currentPlayer.getYRot();
         startPitch = currentPlayer.getXRot();
         targetYaw = yaw;
         targetPitch = Mth.clamp(pitch, TARGET_MIN_PITCH, TARGET_MAX_PITCH);
         active = true;
      }
   }

   public static void update() {
      if (active) {
         LocalPlayer currentPlayer = mc.player;
         if (currentPlayer == null) {
            reset();
         } else if (currentPlayer == player) {
            float partialTick = Mth.clamp(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true), 0.0F, 1.0F);
            interpolate(currentPlayer, partialTick);
         }
      }
   }

   private static float quantize(float delta, double step) {
      return step <= MIN_QUANTIZATION_STEP
         ? delta
         : (float)(Math.round(delta / step) * step);
   }

   public static float getTargetPitch() {
      return isActive() ? targetPitch : (mc.player == null ? 0.0F : mc.player.getXRot());
   }

   private static void interpolate(LocalPlayer player, float partialTick) {
      float yawDelta = Mth.wrapDegrees(targetYaw - startYaw);
      float pitchDelta = targetPitch - startPitch;
      float remainingYawDelta = yawDelta * partialTick - Mth.wrapDegrees(player.getYRot() - startYaw);
      float remainingPitchDelta = pitchDelta * partialTick - (player.getXRot() - startPitch);
      double sensitivityStep = RotationController.getSensitivityStep();
      float yawStep = quantize(remainingYawDelta, sensitivityStep);
      float pitchStep = quantize(remainingPitchDelta, sensitivityStep);
      if (yawStep != 0.0F) {
         float yaw = player.getYRot() + yawStep;
         player.setYRot(yaw);
         player.setYHeadRot(yaw);
      }

      if (pitchStep != 0.0F) {
         player.setXRot(Mth.clamp(player.getXRot() + pitchStep, UPDATE_MIN_PITCH, UPDATE_MAX_PITCH));
      }

      if (partialTick >= 1.0F) {
         flush();
      }
   }

   public static float getTargetYaw() {
      return isActive() ? targetYaw : (mc.player == null ? 0.0F : mc.player.getYRot());
   }

   public static boolean isActive() {
      return active && mc.player != null && mc.player == player;
   }
}

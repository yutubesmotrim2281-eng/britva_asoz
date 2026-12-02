package britva.client.util.rotation;

import britva.client.api.MinecraftAccess;
import net.minecraft.util.Mth;

public abstract class RotationHandler implements MinecraftAccess {
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;

   public static void applyPlayerRotation(Rotation rotation) {
      if (mc.player != null) {
         mc.player.setYRot(rotation.getYaw());
         mc.player.setXRot(Mth.clamp(rotation.getPitch(), MIN_PITCH, MAX_PITCH));
         mc.player.yRotO = mc.player.getYRot();
         mc.player.xRotO = mc.player.getXRot();
      }
   }
}

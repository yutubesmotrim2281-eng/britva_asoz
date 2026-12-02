package sg;

import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import britva.client.bot.BotSessionManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class SessionBlockRaycast {
   private static final Minecraft minecraft = Minecraft.getInstance();

   public static BlockPos getBlockPos(double reach, boolean useCameraRotation) {
      BlockHitResult hit = raycast(reach, useCameraRotation);
      return hit == null ? null : hit.getBlockPos();
   }

   public static Rotation getRotation(boolean useCameraRotation) {
      if (minecraft.player == null) {
         return null;
      }

      if (useCameraRotation) {
         return new Rotation(minecraft.player.getYRot(), minecraft.player.getXRot());
      }

      Rotation sessionRotation = BotSessionManager.getEffectivePlayerRotation((Player)minecraft.player);
      return sessionRotation != null ? sessionRotation : new Rotation(minecraft.player.getYRot(), minecraft.player.getXRot());
   }

   public static BlockHitResult raycast(double reach, boolean useCameraRotation) {
      if (minecraft.player != null && minecraft.level != null) {
         Rotation rotation = getRotation(useCameraRotation);
         if (rotation == null) {
            return null;
         }

         try {
            HitResult hit = RayTraceUtils.rayTraceTowards(minecraft.player, rotation, reach, false);
            return hit instanceof BlockHitResult blockHit
                  && hit.getType() == HitResult.Type.BLOCK
               ? blockHit
               : null;
         } catch (Throwable raycastFailure) {
            return null;
         }
      } else {
         return null;
      }
   }

   private SessionBlockRaycast() {
   }
}

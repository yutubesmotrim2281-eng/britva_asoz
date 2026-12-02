package baritone.api.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class RayTraceUtils {
   private RayTraceUtils() {
   }

   public static HitResult rayTraceTowards(
      Entity arg0_me873829010f24e47, Rotation arg1_me873829010f24e47, double arg2_me873829010f24e47, boolean arg3_me873829010f24e47
   ) {
      Vec3 local5_1_me873829010f24e47;
      if (arg3_me873829010f24e47) {
         local5_1_me873829010f24e47 = inferSneakingEyePosition(arg0_me873829010f24e47);
      } else {
         local5_1_me873829010f24e47 = arg0_me873829010f24e47.getEyePosition(1.0F);
      }

      Vec3 local6_4_me873829010f24e47 = RotationUtils.calcLookDirectionFromRotation(arg1_me873829010f24e47);
      Vec3 local7_5_me873829010f24e47 = local5_1_me873829010f24e47.add(
         local6_4_me873829010f24e47.x * arg2_me873829010f24e47,
         local6_4_me873829010f24e47.y * arg2_me873829010f24e47,
         local6_4_me873829010f24e47.z * arg2_me873829010f24e47
      );
      return arg0_me873829010f24e47.level()
         .clip(
            new ClipContext(local5_1_me873829010f24e47, local7_5_me873829010f24e47, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, arg0_me873829010f24e47)
         );
   }

   public static Vec3 inferSneakingEyePosition(Entity arg0_m006244cda8b48f13) {
      return new Vec3(
         arg0_m006244cda8b48f13.getX(), arg0_m006244cda8b48f13.getY() + arg0_m006244cda8b48f13.getEyeHeight(Pose.CROUCHING), arg0_m006244cda8b48f13.getZ()
      );
   }

   public static HitResult rayTraceTowards(Entity arg0_m3e526578deab4b77, Rotation arg1_m3e526578deab4b77, double arg2_m3e526578deab4b77) {
      return rayTraceTowards(arg0_m3e526578deab4b77, arg1_m3e526578deab4b77, arg2_m3e526578deab4b77, false);
   }
}

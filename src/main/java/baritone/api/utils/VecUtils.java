package baritone.api.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class VecUtils {
   public static Vec3 calculateBlockCenter(Level arg0_m3fc802219a837166, BlockPos arg1_m3fc802219a837166) {
      BlockState local2_1_m3fc802219a837166 = arg0_m3fc802219a837166.getBlockState(arg1_m3fc802219a837166);
      VoxelShape local3_2_m3fc802219a837166 = local2_1_m3fc802219a837166.getCollisionShape(arg0_m3fc802219a837166, arg1_m3fc802219a837166);
      if (local3_2_m3fc802219a837166.isEmpty()) {
         return getBlockPosCenter(arg1_m3fc802219a837166);
      }

      double local4_4_m3fc802219a837166 = (local3_2_m3fc802219a837166.min(Direction.Axis.X) + local3_2_m3fc802219a837166.max(Direction.Axis.X)) / 2.0;
      double local6_5_m3fc802219a837166 = (local3_2_m3fc802219a837166.min(Direction.Axis.Y) + local3_2_m3fc802219a837166.max(Direction.Axis.Y)) / 2.0;
      double local8_6_m3fc802219a837166 = (local3_2_m3fc802219a837166.min(Direction.Axis.Z) + local3_2_m3fc802219a837166.max(Direction.Axis.Z)) / 2.0;
      if (!Double.isNaN(local4_4_m3fc802219a837166) && !Double.isNaN(local6_5_m3fc802219a837166) && !Double.isNaN(local8_6_m3fc802219a837166)) {
         if (local2_1_m3fc802219a837166.getBlock() instanceof BaseFireBlock) {
            local6_5_m3fc802219a837166 = 0.0;
         }

         return new Vec3(
            arg1_m3fc802219a837166.getX() + local4_4_m3fc802219a837166,
            arg1_m3fc802219a837166.getY() + local6_5_m3fc802219a837166,
            arg1_m3fc802219a837166.getZ() + local8_6_m3fc802219a837166
         );
      } else {
         throw new IllegalStateException(local2_1_m3fc802219a837166 + " " + arg1_m3fc802219a837166 + " " + local3_2_m3fc802219a837166);
      }
   }

   private VecUtils() {
   }

   public static Vec3 getBlockPosCenter(BlockPos arg0_me3faf90a254f4031) {
      return new Vec3(arg0_me3faf90a254f4031.getX() + 0.5, arg0_me3faf90a254f4031.getY() + 0.5, arg0_me3faf90a254f4031.getZ() + 0.5);
   }

   public static double distanceToCenter(
      BlockPos arg0_m1910e67d01ec7106, double arg1_m1910e67d01ec7106, double arg2_m1910e67d01ec7106, double arg3_m1910e67d01ec7106
   ) {
      double local7_1_m1910e67d01ec7106 = arg0_m1910e67d01ec7106.getX() + 0.5 - arg1_m1910e67d01ec7106;
      double local9_2_m1910e67d01ec7106 = arg0_m1910e67d01ec7106.getY() + 0.5 - arg2_m1910e67d01ec7106;
      double local11_3_m1910e67d01ec7106 = arg0_m1910e67d01ec7106.getZ() + 0.5 - arg3_m1910e67d01ec7106;
      return Math.sqrt(
         local7_1_m1910e67d01ec7106 * local7_1_m1910e67d01ec7106
            + local9_2_m1910e67d01ec7106 * local9_2_m1910e67d01ec7106
            + local11_3_m1910e67d01ec7106 * local11_3_m1910e67d01ec7106
      );
   }

   public static double entityDistanceToCenter(Entity arg0_m4722111c2e6e9b49, BlockPos arg1_m4722111c2e6e9b49) {
      return distanceToCenter(
         arg1_m4722111c2e6e9b49, arg0_m4722111c2e6e9b49.position().x, arg0_m4722111c2e6e9b49.position().y, arg0_m4722111c2e6e9b49.position().z
      );
   }

   public static double entityFlatDistanceToCenter(Entity arg0_m77c0646b77f1ba11, BlockPos arg1_m77c0646b77f1ba11) {
      return distanceToCenter(
         arg1_m77c0646b77f1ba11, arg0_m77c0646b77f1ba11.position().x, arg1_m77c0646b77f1ba11.getY() + 0.5, arg0_m77c0646b77f1ba11.position().z
      );
   }
}

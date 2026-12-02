package net.minecraft.world.entity.vehicle;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DismountHelper {
   public static int[][] offsetsForDirection(Direction arg0_mb7797954ca7afbf7) {
      Direction local1_1_mb7797954ca7afbf7 = arg0_mb7797954ca7afbf7.getClockWise();
      Direction local2_2_mb7797954ca7afbf7 = local1_1_mb7797954ca7afbf7.getOpposite();
      Direction local3_3_mb7797954ca7afbf7 = arg0_mb7797954ca7afbf7.getOpposite();
      return new int[][]{
         {local1_1_mb7797954ca7afbf7.getStepX(), local1_1_mb7797954ca7afbf7.getStepZ()},
         {local2_2_mb7797954ca7afbf7.getStepX(), local2_2_mb7797954ca7afbf7.getStepZ()},
         {
               local3_3_mb7797954ca7afbf7.getStepX() + local1_1_mb7797954ca7afbf7.getStepX(),
               local3_3_mb7797954ca7afbf7.getStepZ() + local1_1_mb7797954ca7afbf7.getStepZ()
         },
         {
               local3_3_mb7797954ca7afbf7.getStepX() + local2_2_mb7797954ca7afbf7.getStepX(),
               local3_3_mb7797954ca7afbf7.getStepZ() + local2_2_mb7797954ca7afbf7.getStepZ()
         },
         {arg0_mb7797954ca7afbf7.getStepX() + local1_1_mb7797954ca7afbf7.getStepX(), arg0_mb7797954ca7afbf7.getStepZ() + local1_1_mb7797954ca7afbf7.getStepZ()},
         {arg0_mb7797954ca7afbf7.getStepX() + local2_2_mb7797954ca7afbf7.getStepX(), arg0_mb7797954ca7afbf7.getStepZ() + local2_2_mb7797954ca7afbf7.getStepZ()},
         {local3_3_mb7797954ca7afbf7.getStepX(), local3_3_mb7797954ca7afbf7.getStepZ()},
         {arg0_mb7797954ca7afbf7.getStepX(), arg0_mb7797954ca7afbf7.getStepZ()}
      };
   }

   public static boolean isBlockFloorValid(double arg0_mf9c22c9ccceb05f9) {
      return !Double.isInfinite(arg0_mf9c22c9ccceb05f9) && arg0_mf9c22c9ccceb05f9 < 1.0;
   }

   public static boolean canDismountTo(
      CollisionGetter arg0_ma298002755f1890b, Vec3 arg1_ma298002755f1890b, LivingEntity arg2_ma298002755f1890b, Pose arg3_ma298002755f1890b
   ) {
      return canDismountTo(
         arg0_ma298002755f1890b, arg2_ma298002755f1890b, arg2_ma298002755f1890b.getLocalBoundsForPose(arg3_ma298002755f1890b).move(arg1_ma298002755f1890b)
      );
   }

   public static boolean canDismountTo(CollisionGetter arg0_m8dd366e9a55ffe14, LivingEntity arg1_m8dd366e9a55ffe14, AABB arg2_m8dd366e9a55ffe14) {
      for (VoxelShape local4_2_m8dd366e9a55ffe14 : arg0_m8dd366e9a55ffe14.getBlockCollisions(arg1_m8dd366e9a55ffe14, arg2_m8dd366e9a55ffe14)) {
         if (!local4_2_m8dd366e9a55ffe14.isEmpty()) {
            return false;
         }
      }

      return arg0_m8dd366e9a55ffe14.getWorldBorder().isWithinBounds(arg2_m8dd366e9a55ffe14);
   }

   public static VoxelShape nonClimbableShape(BlockGetter arg0_m555068b1575951f2, BlockPos arg1_m555068b1575951f2) {
      BlockState local2_1_m555068b1575951f2 = arg0_m555068b1575951f2.getBlockState(arg1_m555068b1575951f2);
      return local2_1_m555068b1575951f2.is(BlockTags.CLIMBABLE)
            || local2_1_m555068b1575951f2.getBlock() instanceof TrapDoorBlock && local2_1_m555068b1575951f2.getValue(TrapDoorBlock.OPEN)
         ? Shapes.empty()
         : local2_1_m555068b1575951f2.getCollisionShape(arg0_m555068b1575951f2, arg1_m555068b1575951f2);
   }

   public static double findCeilingFrom(BlockPos arg0_m94552a2daf1415e5, int arg1_m94552a2daf1415e5, Function<BlockPos, VoxelShape> arg2_m94552a2daf1415e5) {
      BlockPos.MutableBlockPos local3_1_m94552a2daf1415e5 = arg0_m94552a2daf1415e5.mutable();
      int local4_2_m94552a2daf1415e5 = 0;

      while (local4_2_m94552a2daf1415e5 < arg1_m94552a2daf1415e5) {
         VoxelShape local5_3_m94552a2daf1415e5 = arg2_m94552a2daf1415e5.apply(local3_1_m94552a2daf1415e5);
         if (!local5_3_m94552a2daf1415e5.isEmpty()) {
            return arg0_m94552a2daf1415e5.getY() + local4_2_m94552a2daf1415e5 + local5_3_m94552a2daf1415e5.min(Direction.Axis.Y);
         }

         local4_2_m94552a2daf1415e5++;
         local3_1_m94552a2daf1415e5.move(Direction.UP);
      }

      return Double.POSITIVE_INFINITY;
   }

   @Nullable
   public static Vec3 findSafeDismountLocation(
      EntityType<?> arg0_m1d7c7b59f81c0409, CollisionGetter arg1_m1d7c7b59f81c0409, BlockPos arg2_m1d7c7b59f81c0409, boolean arg3_m1d7c7b59f81c0409
   ) {
      if (arg3_m1d7c7b59f81c0409 && arg0_m1d7c7b59f81c0409.isBlockDangerous(arg1_m1d7c7b59f81c0409.getBlockState(arg2_m1d7c7b59f81c0409))) {
         return null;
      }

      double local4_2_m1d7c7b59f81c0409 = arg1_m1d7c7b59f81c0409.getBlockFloorHeight(
         nonClimbableShape(arg1_m1d7c7b59f81c0409, arg2_m1d7c7b59f81c0409), () -> nonClimbableShape(arg1_m1d7c7b59f81c0409, arg2_m1d7c7b59f81c0409.below())
      );
      if (!isBlockFloorValid(local4_2_m1d7c7b59f81c0409)) {
         return null;
      }

      if (arg3_m1d7c7b59f81c0409
         && local4_2_m1d7c7b59f81c0409 <= 0.0
         && arg0_m1d7c7b59f81c0409.isBlockDangerous(arg1_m1d7c7b59f81c0409.getBlockState(arg2_m1d7c7b59f81c0409.below()))) {
         return null;
      }

      Vec3 local6_5_m1d7c7b59f81c0409 = Vec3.upFromBottomCenterOf(arg2_m1d7c7b59f81c0409, local4_2_m1d7c7b59f81c0409);
      AABB local7_6_m1d7c7b59f81c0409 = arg0_m1d7c7b59f81c0409.getDimensions().makeBoundingBox(local6_5_m1d7c7b59f81c0409);

      for (VoxelShape local9_8_m1d7c7b59f81c0409 : arg1_m1d7c7b59f81c0409.getBlockCollisions(null, local7_6_m1d7c7b59f81c0409)) {
         if (!local9_8_m1d7c7b59f81c0409.isEmpty()) {
            return null;
         }
      }

      if (arg0_m1d7c7b59f81c0409 != EntityType.PLAYER
         || !arg1_m1d7c7b59f81c0409.getBlockState(arg2_m1d7c7b59f81c0409).is(BlockTags.INVALID_SPAWN_INSIDE)
            && !arg1_m1d7c7b59f81c0409.getBlockState(arg2_m1d7c7b59f81c0409.above()).is(BlockTags.INVALID_SPAWN_INSIDE)) {
         return !arg1_m1d7c7b59f81c0409.getWorldBorder().isWithinBounds(local7_6_m1d7c7b59f81c0409) ? null : local6_5_m1d7c7b59f81c0409;
      } else {
         return null;
      }
   }
}

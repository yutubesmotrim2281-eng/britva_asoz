package net.minecraft.world.level;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface BlockGetter extends LevelHeightAccessor {
   int MAX_BLOCK_ITERATIONS_ALONG_TRAVEL = 16;

   @Nullable
   BlockEntity getBlockEntity(BlockPos var1);

   FluidState getFluidState(BlockPos var1);

   static Iterable<BlockPos> boxTraverseBlocks(Vec3 arg0_m60babb40bb508e47, Vec3 arg1_m60babb40bb508e47, AABB arg2_m60babb40bb508e47) {
      Vec3 local3_1_m60babb40bb508e47 = arg1_m60babb40bb508e47.subtract(arg0_m60babb40bb508e47);
      Iterable<BlockPos> local4_2_m60babb40bb508e47 = BlockPos.betweenClosed(arg2_m60babb40bb508e47);
      if (local3_1_m60babb40bb508e47.lengthSqr() < Mth.square(0.99999F)) {
         return local4_2_m60babb40bb508e47;
      }

      Set<BlockPos> local5_4_m60babb40bb508e47 = new ObjectLinkedOpenHashSet<>();
      Vec3 local6_5_m60babb40bb508e47 = arg2_m60babb40bb508e47.getMinPosition();
      Vec3 local7_6_m60babb40bb508e47 = local6_5_m60babb40bb508e47.subtract(local3_1_m60babb40bb508e47);
      addCollisionsAlongTravel(local5_4_m60babb40bb508e47, local7_6_m60babb40bb508e47, local6_5_m60babb40bb508e47, arg2_m60babb40bb508e47);

      for (BlockPos local9_8_m60babb40bb508e47 : local4_2_m60babb40bb508e47) {
         local5_4_m60babb40bb508e47.add(local9_8_m60babb40bb508e47.immutable());
      }

      return local5_4_m60babb40bb508e47;
   }

   static <T, C> T traverseBlocks(
      Vec3 arg0_mc1bb6d9ee8a3d07c,
      Vec3 arg1_mc1bb6d9ee8a3d07c,
      C arg2_mc1bb6d9ee8a3d07c,
      BiFunction<C, BlockPos, T> arg3_mc1bb6d9ee8a3d07c,
      Function<C, T> arg4_mc1bb6d9ee8a3d07c
   ) {
      if (arg0_mc1bb6d9ee8a3d07c.equals(arg1_mc1bb6d9ee8a3d07c)) {
         return arg4_mc1bb6d9ee8a3d07c.apply(arg2_mc1bb6d9ee8a3d07c);
      }

      double local5_2_mc1bb6d9ee8a3d07c = Mth.lerp(-1.0E-7, arg1_mc1bb6d9ee8a3d07c.x, arg0_mc1bb6d9ee8a3d07c.x);
      double local7_3_mc1bb6d9ee8a3d07c = Mth.lerp(-1.0E-7, arg1_mc1bb6d9ee8a3d07c.y, arg0_mc1bb6d9ee8a3d07c.y);
      double local9_4_mc1bb6d9ee8a3d07c = Mth.lerp(-1.0E-7, arg1_mc1bb6d9ee8a3d07c.z, arg0_mc1bb6d9ee8a3d07c.z);
      double local11_5_mc1bb6d9ee8a3d07c = Mth.lerp(-1.0E-7, arg0_mc1bb6d9ee8a3d07c.x, arg1_mc1bb6d9ee8a3d07c.x);
      double local13_6_mc1bb6d9ee8a3d07c = Mth.lerp(-1.0E-7, arg0_mc1bb6d9ee8a3d07c.y, arg1_mc1bb6d9ee8a3d07c.y);
      double local15_7_mc1bb6d9ee8a3d07c = Mth.lerp(-1.0E-7, arg0_mc1bb6d9ee8a3d07c.z, arg1_mc1bb6d9ee8a3d07c.z);
      int local17_8_mc1bb6d9ee8a3d07c = Mth.floor(local11_5_mc1bb6d9ee8a3d07c);
      int local18_9_mc1bb6d9ee8a3d07c = Mth.floor(local13_6_mc1bb6d9ee8a3d07c);
      int local19_10_mc1bb6d9ee8a3d07c = Mth.floor(local15_7_mc1bb6d9ee8a3d07c);
      BlockPos.MutableBlockPos local20_11_mc1bb6d9ee8a3d07c = new BlockPos.MutableBlockPos(
         local17_8_mc1bb6d9ee8a3d07c, local18_9_mc1bb6d9ee8a3d07c, local19_10_mc1bb6d9ee8a3d07c
      );
      T local21_12_mc1bb6d9ee8a3d07c = arg3_mc1bb6d9ee8a3d07c.apply(arg2_mc1bb6d9ee8a3d07c, local20_11_mc1bb6d9ee8a3d07c);
      if (local21_12_mc1bb6d9ee8a3d07c != null) {
         return local21_12_mc1bb6d9ee8a3d07c;
      }

      double local22_14_mc1bb6d9ee8a3d07c = local5_2_mc1bb6d9ee8a3d07c - local11_5_mc1bb6d9ee8a3d07c;
      double local24_15_mc1bb6d9ee8a3d07c = local7_3_mc1bb6d9ee8a3d07c - local13_6_mc1bb6d9ee8a3d07c;
      double local26_16_mc1bb6d9ee8a3d07c = local9_4_mc1bb6d9ee8a3d07c - local15_7_mc1bb6d9ee8a3d07c;
      int local28_17_mc1bb6d9ee8a3d07c = Mth.sign(local22_14_mc1bb6d9ee8a3d07c);
      int local29_18_mc1bb6d9ee8a3d07c = Mth.sign(local24_15_mc1bb6d9ee8a3d07c);
      int local30_19_mc1bb6d9ee8a3d07c = Mth.sign(local26_16_mc1bb6d9ee8a3d07c);
      double local31_22_mc1bb6d9ee8a3d07c = local28_17_mc1bb6d9ee8a3d07c == 0 ? Double.MAX_VALUE : local28_17_mc1bb6d9ee8a3d07c / local22_14_mc1bb6d9ee8a3d07c;
      double local33_25_mc1bb6d9ee8a3d07c = local29_18_mc1bb6d9ee8a3d07c == 0 ? Double.MAX_VALUE : local29_18_mc1bb6d9ee8a3d07c / local24_15_mc1bb6d9ee8a3d07c;
      double local35_28_mc1bb6d9ee8a3d07c = local30_19_mc1bb6d9ee8a3d07c == 0 ? Double.MAX_VALUE : local30_19_mc1bb6d9ee8a3d07c / local26_16_mc1bb6d9ee8a3d07c;
      double local37_31_mc1bb6d9ee8a3d07c = local31_22_mc1bb6d9ee8a3d07c
         * (local28_17_mc1bb6d9ee8a3d07c > 0 ? 1.0 - Mth.frac(local11_5_mc1bb6d9ee8a3d07c) : Mth.frac(local11_5_mc1bb6d9ee8a3d07c));
      double local39_34_mc1bb6d9ee8a3d07c = local33_25_mc1bb6d9ee8a3d07c
         * (local29_18_mc1bb6d9ee8a3d07c > 0 ? 1.0 - Mth.frac(local13_6_mc1bb6d9ee8a3d07c) : Mth.frac(local13_6_mc1bb6d9ee8a3d07c));
      double local41_37_mc1bb6d9ee8a3d07c = local35_28_mc1bb6d9ee8a3d07c
         * (local30_19_mc1bb6d9ee8a3d07c > 0 ? 1.0 - Mth.frac(local15_7_mc1bb6d9ee8a3d07c) : Mth.frac(local15_7_mc1bb6d9ee8a3d07c));

      while (local37_31_mc1bb6d9ee8a3d07c <= 1.0 || local39_34_mc1bb6d9ee8a3d07c <= 1.0 || local41_37_mc1bb6d9ee8a3d07c <= 1.0) {
         if (local37_31_mc1bb6d9ee8a3d07c < local39_34_mc1bb6d9ee8a3d07c) {
            if (local37_31_mc1bb6d9ee8a3d07c < local41_37_mc1bb6d9ee8a3d07c) {
               local17_8_mc1bb6d9ee8a3d07c += local28_17_mc1bb6d9ee8a3d07c;
               local37_31_mc1bb6d9ee8a3d07c += local31_22_mc1bb6d9ee8a3d07c;
            } else {
               local19_10_mc1bb6d9ee8a3d07c += local30_19_mc1bb6d9ee8a3d07c;
               local41_37_mc1bb6d9ee8a3d07c += local35_28_mc1bb6d9ee8a3d07c;
            }
         } else if (local39_34_mc1bb6d9ee8a3d07c < local41_37_mc1bb6d9ee8a3d07c) {
            local18_9_mc1bb6d9ee8a3d07c += local29_18_mc1bb6d9ee8a3d07c;
            local39_34_mc1bb6d9ee8a3d07c += local33_25_mc1bb6d9ee8a3d07c;
         } else {
            local19_10_mc1bb6d9ee8a3d07c += local30_19_mc1bb6d9ee8a3d07c;
            local41_37_mc1bb6d9ee8a3d07c += local35_28_mc1bb6d9ee8a3d07c;
         }

         T local43_43_mc1bb6d9ee8a3d07c = arg3_mc1bb6d9ee8a3d07c.apply(
            arg2_mc1bb6d9ee8a3d07c, local20_11_mc1bb6d9ee8a3d07c.set(local17_8_mc1bb6d9ee8a3d07c, local18_9_mc1bb6d9ee8a3d07c, local19_10_mc1bb6d9ee8a3d07c)
         );
         if (local43_43_mc1bb6d9ee8a3d07c != null) {
            return local43_43_mc1bb6d9ee8a3d07c;
         }
      }

      return arg4_mc1bb6d9ee8a3d07c.apply(arg2_mc1bb6d9ee8a3d07c);
   }

   default double getBlockFloorHeight(BlockPos arg0_m661fd465ce0aacf7) {
      return this.getBlockFloorHeight(this.getBlockState(arg0_m661fd465ce0aacf7).getCollisionShape(this, arg0_m661fd465ce0aacf7), () -> {
         BlockPos local2_1_m0833fa9afee20033 = arg0_m661fd465ce0aacf7.below();
         return this.getBlockState(local2_1_m0833fa9afee20033).getCollisionShape(this, local2_1_m0833fa9afee20033);
      });
   }

   default double getBlockFloorHeight(VoxelShape arg0_m4170568f616b476b, Supplier<VoxelShape> arg1_m4170568f616b476b) {
      if (!arg0_m4170568f616b476b.isEmpty()) {
         return arg0_m4170568f616b476b.max(Direction.Axis.Y);
      }

      double local3_2_m4170568f616b476b = arg1_m4170568f616b476b.get().max(Direction.Axis.Y);
      return local3_2_m4170568f616b476b >= 1.0 ? local3_2_m4170568f616b476b - 1.0 : Double.NEGATIVE_INFINITY;
   }

   BlockState getBlockState(BlockPos var1);

   @Nullable
   default BlockHitResult clipWithInteractionOverride(
      Vec3 arg0_mcc6fa6c27d593c6e,
      Vec3 arg1_mcc6fa6c27d593c6e,
      BlockPos arg2_mcc6fa6c27d593c6e,
      VoxelShape arg3_mcc6fa6c27d593c6e,
      BlockState arg4_mcc6fa6c27d593c6e
   ) {
      BlockHitResult local6_1_mcc6fa6c27d593c6e = arg3_mcc6fa6c27d593c6e.clip(arg0_mcc6fa6c27d593c6e, arg1_mcc6fa6c27d593c6e, arg2_mcc6fa6c27d593c6e);
      if (local6_1_mcc6fa6c27d593c6e != null) {
         BlockHitResult local7_2_mcc6fa6c27d593c6e = arg4_mcc6fa6c27d593c6e.getInteractionShape(this, arg2_mcc6fa6c27d593c6e)
            .clip(arg0_mcc6fa6c27d593c6e, arg1_mcc6fa6c27d593c6e, arg2_mcc6fa6c27d593c6e);
         if (local7_2_mcc6fa6c27d593c6e != null
            && local7_2_mcc6fa6c27d593c6e.getLocation().subtract(arg0_mcc6fa6c27d593c6e).lengthSqr()
               < local6_1_mcc6fa6c27d593c6e.getLocation().subtract(arg0_mcc6fa6c27d593c6e).lengthSqr()) {
            return local6_1_mcc6fa6c27d593c6e.withDirection(local7_2_mcc6fa6c27d593c6e.getDirection());
         }
      }

      return local6_1_mcc6fa6c27d593c6e;
   }

   default BlockHitResult isBlockInLine(ClipBlockStateContext arg0_m16bdfd1ee9944bfb) {
      return traverseBlocks(
         arg0_m16bdfd1ee9944bfb.getFrom(),
         arg0_m16bdfd1ee9944bfb.getTo(),
         arg0_m16bdfd1ee9944bfb,
         (arg0_m99b17fdaafecfcc7, arg1_m99b17fdaafecfcc7) -> {
            BlockState local3_1_m99b17fdaafecfcc7 = this.getBlockState(arg1_m99b17fdaafecfcc7);
            Vec3 local4_2_m99b17fdaafecfcc7 = arg0_m99b17fdaafecfcc7.getFrom().subtract(arg0_m99b17fdaafecfcc7.getTo());
            return arg0_m99b17fdaafecfcc7.isTargetBlock().test(local3_1_m99b17fdaafecfcc7)
               ? new BlockHitResult(
                  arg0_m99b17fdaafecfcc7.getTo(),
                  Direction.getApproximateNearest(local4_2_m99b17fdaafecfcc7.x, local4_2_m99b17fdaafecfcc7.y, local4_2_m99b17fdaafecfcc7.z),
                  BlockPos.containing(arg0_m99b17fdaafecfcc7.getTo()),
                  false
               )
               : null;
         },
         arg0_mcd0275494f693c68 -> {
            Vec3 local1_1_mcd0275494f693c68 = arg0_mcd0275494f693c68.getFrom().subtract(arg0_mcd0275494f693c68.getTo());
            return BlockHitResult.miss(
               arg0_mcd0275494f693c68.getTo(),
               Direction.getApproximateNearest(local1_1_mcd0275494f693c68.x, local1_1_mcd0275494f693c68.y, local1_1_mcd0275494f693c68.z),
               BlockPos.containing(arg0_mcd0275494f693c68.getTo())
            );
         }
      );
   }

   default int getLightEmission(BlockPos arg0_mf8fb5d414fe22f16) {
      return this.getBlockState(arg0_mf8fb5d414fe22f16).getLightEmission();
   }

   default BlockHitResult clip(ClipContext arg0_m70aa8e98a93f772f) {
      return traverseBlocks(
         arg0_m70aa8e98a93f772f.getFrom(),
         arg0_m70aa8e98a93f772f.getTo(),
         arg0_m70aa8e98a93f772f,
         (arg0_m1662d792aa785131, arg1_m1662d792aa785131) -> {
            BlockState local3_1_m1662d792aa785131 = this.getBlockState(arg1_m1662d792aa785131);
            FluidState local4_2_m1662d792aa785131 = this.getFluidState(arg1_m1662d792aa785131);
            Vec3 local5_3_m1662d792aa785131 = arg0_m1662d792aa785131.getFrom();
            Vec3 local6_4_m1662d792aa785131 = arg0_m1662d792aa785131.getTo();
            VoxelShape local7_5_m1662d792aa785131 = arg0_m1662d792aa785131.getBlockShape(local3_1_m1662d792aa785131, this, arg1_m1662d792aa785131);
            BlockHitResult local8_6_m1662d792aa785131 = this.clipWithInteractionOverride(
               local5_3_m1662d792aa785131, local6_4_m1662d792aa785131, arg1_m1662d792aa785131, local7_5_m1662d792aa785131, local3_1_m1662d792aa785131
            );
            VoxelShape local9_7_m1662d792aa785131 = arg0_m1662d792aa785131.getFluidShape(local4_2_m1662d792aa785131, this, arg1_m1662d792aa785131);
            BlockHitResult local10_8_m1662d792aa785131 = local9_7_m1662d792aa785131.clip(
               local5_3_m1662d792aa785131, local6_4_m1662d792aa785131, arg1_m1662d792aa785131
            );
            double local11_11_m1662d792aa785131 = local8_6_m1662d792aa785131 == null
               ? Double.MAX_VALUE
               : arg0_m1662d792aa785131.getFrom().distanceToSqr(local8_6_m1662d792aa785131.getLocation());
            double local13_14_m1662d792aa785131 = local10_8_m1662d792aa785131 == null
               ? Double.MAX_VALUE
               : arg0_m1662d792aa785131.getFrom().distanceToSqr(local10_8_m1662d792aa785131.getLocation());
            return local11_11_m1662d792aa785131 <= local13_14_m1662d792aa785131 ? local8_6_m1662d792aa785131 : local10_8_m1662d792aa785131;
         },
         arg0_m0cd57a7bb1c2db2d -> {
            Vec3 local1_1_m0cd57a7bb1c2db2d = arg0_m0cd57a7bb1c2db2d.getFrom().subtract(arg0_m0cd57a7bb1c2db2d.getTo());
            return BlockHitResult.miss(
               arg0_m0cd57a7bb1c2db2d.getTo(),
               Direction.getApproximateNearest(local1_1_m0cd57a7bb1c2db2d.x, local1_1_m0cd57a7bb1c2db2d.y, local1_1_m0cd57a7bb1c2db2d.z),
               BlockPos.containing(arg0_m0cd57a7bb1c2db2d.getTo())
            );
         }
      );
   }

   default <T extends BlockEntity> Optional<T> getBlockEntity(BlockPos arg0_m70df4070574eb12d, BlockEntityType<T> arg1_m70df4070574eb12d) {
      BlockEntity local3_1_m70df4070574eb12d = this.getBlockEntity(arg0_m70df4070574eb12d);
      return local3_1_m70df4070574eb12d != null && local3_1_m70df4070574eb12d.getType() == arg1_m70df4070574eb12d
         ? Optional.of((T)local3_1_m70df4070574eb12d)
         : Optional.empty();
   }

   default Stream<BlockState> getBlockStates(AABB arg0_m4e69998763fa4ac3) {
      return BlockPos.betweenClosedStream(arg0_m4e69998763fa4ac3).map(this::getBlockState);
   }

   private static void addCollisionsAlongTravel(
      Set<BlockPos> arg0_m99bbe7898a1bec95, Vec3 arg1_m99bbe7898a1bec95, Vec3 arg2_m99bbe7898a1bec95, AABB arg3_m99bbe7898a1bec95
   ) {
      Vec3 local4_1_m99bbe7898a1bec95 = arg2_m99bbe7898a1bec95.subtract(arg1_m99bbe7898a1bec95);
      int local5_2_m99bbe7898a1bec95 = Mth.floor(arg1_m99bbe7898a1bec95.x);
      int local6_3_m99bbe7898a1bec95 = Mth.floor(arg1_m99bbe7898a1bec95.y);
      int local7_4_m99bbe7898a1bec95 = Mth.floor(arg1_m99bbe7898a1bec95.z);
      int local8_5_m99bbe7898a1bec95 = Mth.sign(local4_1_m99bbe7898a1bec95.x);
      int local9_6_m99bbe7898a1bec95 = Mth.sign(local4_1_m99bbe7898a1bec95.y);
      int local10_7_m99bbe7898a1bec95 = Mth.sign(local4_1_m99bbe7898a1bec95.z);
      double local11_10_m99bbe7898a1bec95 = local8_5_m99bbe7898a1bec95 == 0 ? Double.MAX_VALUE : local8_5_m99bbe7898a1bec95 / local4_1_m99bbe7898a1bec95.x;
      double local13_13_m99bbe7898a1bec95 = local9_6_m99bbe7898a1bec95 == 0 ? Double.MAX_VALUE : local9_6_m99bbe7898a1bec95 / local4_1_m99bbe7898a1bec95.y;
      double local15_16_m99bbe7898a1bec95 = local10_7_m99bbe7898a1bec95 == 0 ? Double.MAX_VALUE : local10_7_m99bbe7898a1bec95 / local4_1_m99bbe7898a1bec95.z;
      double local17_19_m99bbe7898a1bec95 = local11_10_m99bbe7898a1bec95
         * (local8_5_m99bbe7898a1bec95 > 0 ? 1.0 - Mth.frac(arg1_m99bbe7898a1bec95.x) : Mth.frac(arg1_m99bbe7898a1bec95.x));
      double local19_22_m99bbe7898a1bec95 = local13_13_m99bbe7898a1bec95
         * (local9_6_m99bbe7898a1bec95 > 0 ? 1.0 - Mth.frac(arg1_m99bbe7898a1bec95.y) : Mth.frac(arg1_m99bbe7898a1bec95.y));
      double local21_25_m99bbe7898a1bec95 = local15_16_m99bbe7898a1bec95
         * (local10_7_m99bbe7898a1bec95 > 0 ? 1.0 - Mth.frac(arg1_m99bbe7898a1bec95.z) : Mth.frac(arg1_m99bbe7898a1bec95.z));
      int local23_26_m99bbe7898a1bec95 = 0;

      while (local17_19_m99bbe7898a1bec95 <= 1.0 || local19_22_m99bbe7898a1bec95 <= 1.0 || local21_25_m99bbe7898a1bec95 <= 1.0) {
         if (local17_19_m99bbe7898a1bec95 < local19_22_m99bbe7898a1bec95) {
            if (local17_19_m99bbe7898a1bec95 < local21_25_m99bbe7898a1bec95) {
               local5_2_m99bbe7898a1bec95 += local8_5_m99bbe7898a1bec95;
               local17_19_m99bbe7898a1bec95 += local11_10_m99bbe7898a1bec95;
            } else {
               local7_4_m99bbe7898a1bec95 += local10_7_m99bbe7898a1bec95;
               local21_25_m99bbe7898a1bec95 += local15_16_m99bbe7898a1bec95;
            }
         } else if (local19_22_m99bbe7898a1bec95 < local21_25_m99bbe7898a1bec95) {
            local6_3_m99bbe7898a1bec95 += local9_6_m99bbe7898a1bec95;
            local19_22_m99bbe7898a1bec95 += local13_13_m99bbe7898a1bec95;
         } else {
            local7_4_m99bbe7898a1bec95 += local10_7_m99bbe7898a1bec95;
            local21_25_m99bbe7898a1bec95 += local15_16_m99bbe7898a1bec95;
         }

         if (local23_26_m99bbe7898a1bec95++ > 16) {
            break;
         }

         Optional<Vec3> local24_33_m99bbe7898a1bec95 = AABB.clip(
            local5_2_m99bbe7898a1bec95,
            local6_3_m99bbe7898a1bec95,
            local7_4_m99bbe7898a1bec95,
            local5_2_m99bbe7898a1bec95 + 1,
            local6_3_m99bbe7898a1bec95 + 1,
            local7_4_m99bbe7898a1bec95 + 1,
            arg1_m99bbe7898a1bec95,
            arg2_m99bbe7898a1bec95
         );
         if (!local24_33_m99bbe7898a1bec95.isEmpty()) {
            Vec3 local25_34_m99bbe7898a1bec95 = local24_33_m99bbe7898a1bec95.get();
            double local26_35_m99bbe7898a1bec95 = Mth.clamp(
               local25_34_m99bbe7898a1bec95.x, local5_2_m99bbe7898a1bec95 + 1.0E-5F, local5_2_m99bbe7898a1bec95 + 1.0 - 1.0E-5F
            );
            double local28_36_m99bbe7898a1bec95 = Mth.clamp(
               local25_34_m99bbe7898a1bec95.y, local6_3_m99bbe7898a1bec95 + 1.0E-5F, local6_3_m99bbe7898a1bec95 + 1.0 - 1.0E-5F
            );
            double local30_37_m99bbe7898a1bec95 = Mth.clamp(
               local25_34_m99bbe7898a1bec95.z, local7_4_m99bbe7898a1bec95 + 1.0E-5F, local7_4_m99bbe7898a1bec95 + 1.0 - 1.0E-5F
            );
            int local32_38_m99bbe7898a1bec95 = Mth.floor(local26_35_m99bbe7898a1bec95 + arg3_m99bbe7898a1bec95.getXsize());
            int local33_39_m99bbe7898a1bec95 = Mth.floor(local28_36_m99bbe7898a1bec95 + arg3_m99bbe7898a1bec95.getYsize());
            int local34_40_m99bbe7898a1bec95 = Mth.floor(local30_37_m99bbe7898a1bec95 + arg3_m99bbe7898a1bec95.getZsize());

            for (int local35_41_m99bbe7898a1bec95 = local5_2_m99bbe7898a1bec95;
               local35_41_m99bbe7898a1bec95 <= local32_38_m99bbe7898a1bec95;
               local35_41_m99bbe7898a1bec95++
            ) {
               for (int local36_42_m99bbe7898a1bec95 = local6_3_m99bbe7898a1bec95;
                  local36_42_m99bbe7898a1bec95 <= local33_39_m99bbe7898a1bec95;
                  local36_42_m99bbe7898a1bec95++
               ) {
                  for (int local37_43_m99bbe7898a1bec95 = local7_4_m99bbe7898a1bec95;
                     local37_43_m99bbe7898a1bec95 <= local34_40_m99bbe7898a1bec95;
                     local37_43_m99bbe7898a1bec95++
                  ) {
                     arg0_m99bbe7898a1bec95.add(new BlockPos(local35_41_m99bbe7898a1bec95, local36_42_m99bbe7898a1bec95, local37_43_m99bbe7898a1bec95));
                  }
               }
            }
         }
      }
   }
}

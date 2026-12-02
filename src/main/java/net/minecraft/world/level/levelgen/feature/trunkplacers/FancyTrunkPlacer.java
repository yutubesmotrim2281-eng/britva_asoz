package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class FancyTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<FancyTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m75aa58f061a80e2a -> trunkPlacerParts(arg0_m75aa58f061a80e2a).apply(arg0_m75aa58f061a80e2a, FancyTrunkPlacer::new)
   );
   private static final double TRUNK_HEIGHT_SCALE = 0.618;
   private static final double CLUSTER_DENSITY_MAGIC = 1.382;
   private static final double BRANCH_SLOPE = 0.381;
   private static final double BRANCH_LENGTH_MAGIC = 0.328;

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_mda92ba72011a5811,
      BiConsumer<BlockPos, BlockState> arg1_mda92ba72011a5811,
      RandomSource arg2_mda92ba72011a5811,
      int arg3_mda92ba72011a5811,
      BlockPos arg4_mda92ba72011a5811,
      TreeConfiguration arg5_mda92ba72011a5811
   ) {
      int local7_1_mda92ba72011a5811 = 5;
      int local8_2_mda92ba72011a5811 = arg3_mda92ba72011a5811 + 2;
      int local9_3_mda92ba72011a5811 = Mth.floor(local8_2_mda92ba72011a5811 * 0.618);
      setDirtAt(arg0_mda92ba72011a5811, arg1_mda92ba72011a5811, arg2_mda92ba72011a5811, arg4_mda92ba72011a5811.below(), arg5_mda92ba72011a5811);
      double local10_4_mda92ba72011a5811 = 1.0;
      int local12_5_mda92ba72011a5811 = Math.min(1, Mth.floor(1.382 + Math.pow(1.0 * local8_2_mda92ba72011a5811 / 13.0, 2.0)));
      int local13_6_mda92ba72011a5811 = arg4_mda92ba72011a5811.getY() + local9_3_mda92ba72011a5811;
      int local14_7_mda92ba72011a5811 = local8_2_mda92ba72011a5811 - 5;
      List<FancyTrunkPlacer.FoliageCoords> local15_8_mda92ba72011a5811 = Lists.newArrayList();
      local15_8_mda92ba72011a5811.add(
         new FancyTrunkPlacer.FoliageCoords(arg4_mda92ba72011a5811.above(local14_7_mda92ba72011a5811), local13_6_mda92ba72011a5811)
      );

      for (; local14_7_mda92ba72011a5811 >= 0; local14_7_mda92ba72011a5811--) {
         float local16_10_mda92ba72011a5811 = treeShape(local8_2_mda92ba72011a5811, local14_7_mda92ba72011a5811);
         if (!(local16_10_mda92ba72011a5811 < 0.0F)) {
            for (int local17_11_mda92ba72011a5811 = 0; local17_11_mda92ba72011a5811 < local12_5_mda92ba72011a5811; local17_11_mda92ba72011a5811++) {
               double local18_12_mda92ba72011a5811 = 1.0;
               double local20_13_mda92ba72011a5811 = 1.0 * local16_10_mda92ba72011a5811 * (arg2_mda92ba72011a5811.nextFloat() + 0.328);
               double local22_14_mda92ba72011a5811 = arg2_mda92ba72011a5811.nextFloat() * 2.0F * Math.PI;
               double local24_15_mda92ba72011a5811 = local20_13_mda92ba72011a5811 * Math.sin(local22_14_mda92ba72011a5811) + 0.5;
               double local26_16_mda92ba72011a5811 = local20_13_mda92ba72011a5811 * Math.cos(local22_14_mda92ba72011a5811) + 0.5;
               BlockPos local28_17_mda92ba72011a5811 = arg4_mda92ba72011a5811.offset(
                  Mth.floor(local24_15_mda92ba72011a5811), local14_7_mda92ba72011a5811 - 1, Mth.floor(local26_16_mda92ba72011a5811)
               );
               BlockPos local29_18_mda92ba72011a5811 = local28_17_mda92ba72011a5811.above(5);
               if (this.makeLimb(
                  arg0_mda92ba72011a5811,
                  arg1_mda92ba72011a5811,
                  arg2_mda92ba72011a5811,
                  local28_17_mda92ba72011a5811,
                  local29_18_mda92ba72011a5811,
                  false,
                  arg5_mda92ba72011a5811
               )) {
                  int local30_19_mda92ba72011a5811 = arg4_mda92ba72011a5811.getX() - local28_17_mda92ba72011a5811.getX();
                  int local31_20_mda92ba72011a5811 = arg4_mda92ba72011a5811.getZ() - local28_17_mda92ba72011a5811.getZ();
                  double local32_21_mda92ba72011a5811 = local28_17_mda92ba72011a5811.getY()
                     - Math.sqrt(local30_19_mda92ba72011a5811 * local30_19_mda92ba72011a5811 + local31_20_mda92ba72011a5811 * local31_20_mda92ba72011a5811)
                        * 0.381;
                  int local34_24_mda92ba72011a5811 = local32_21_mda92ba72011a5811 > local13_6_mda92ba72011a5811
                     ? local13_6_mda92ba72011a5811
                     : (int)local32_21_mda92ba72011a5811;
                  BlockPos local35_25_mda92ba72011a5811 = new BlockPos(
                     arg4_mda92ba72011a5811.getX(), local34_24_mda92ba72011a5811, arg4_mda92ba72011a5811.getZ()
                  );
                  if (this.makeLimb(
                     arg0_mda92ba72011a5811,
                     arg1_mda92ba72011a5811,
                     arg2_mda92ba72011a5811,
                     local35_25_mda92ba72011a5811,
                     local28_17_mda92ba72011a5811,
                     false,
                     arg5_mda92ba72011a5811
                  )) {
                     local15_8_mda92ba72011a5811.add(new FancyTrunkPlacer.FoliageCoords(local28_17_mda92ba72011a5811, local35_25_mda92ba72011a5811.getY()));
                  }
               }
            }
         }
      }

      this.makeLimb(
         arg0_mda92ba72011a5811,
         arg1_mda92ba72011a5811,
         arg2_mda92ba72011a5811,
         arg4_mda92ba72011a5811,
         arg4_mda92ba72011a5811.above(local9_3_mda92ba72011a5811),
         true,
         arg5_mda92ba72011a5811
      );
      this.makeBranches(
         arg0_mda92ba72011a5811,
         arg1_mda92ba72011a5811,
         arg2_mda92ba72011a5811,
         local8_2_mda92ba72011a5811,
         arg4_mda92ba72011a5811,
         local15_8_mda92ba72011a5811,
         arg5_mda92ba72011a5811
      );
      List<FoliagePlacer.FoliageAttachment> local16_29_mda92ba72011a5811 = Lists.newArrayList();

      for (FancyTrunkPlacer.FoliageCoords local18_31_mda92ba72011a5811 : local15_8_mda92ba72011a5811) {
         if (this.trimBranches(local8_2_mda92ba72011a5811, local18_31_mda92ba72011a5811.getBranchBase() - arg4_mda92ba72011a5811.getY())) {
            local16_29_mda92ba72011a5811.add(local18_31_mda92ba72011a5811.attachment);
         }
      }

      return local16_29_mda92ba72011a5811;
   }

   private void makeBranches(
      LevelSimulatedReader arg0_m2e0448f374c503e0,
      BiConsumer<BlockPos, BlockState> arg1_m2e0448f374c503e0,
      RandomSource arg2_m2e0448f374c503e0,
      int arg3_m2e0448f374c503e0,
      BlockPos arg4_m2e0448f374c503e0,
      List<FancyTrunkPlacer.FoliageCoords> arg5_m2e0448f374c503e0,
      TreeConfiguration arg6_m2e0448f374c503e0
   ) {
      for (FancyTrunkPlacer.FoliageCoords local9_2_m2e0448f374c503e0 : arg5_m2e0448f374c503e0) {
         int local10_3_m2e0448f374c503e0 = local9_2_m2e0448f374c503e0.getBranchBase();
         BlockPos local11_4_m2e0448f374c503e0 = new BlockPos(arg4_m2e0448f374c503e0.getX(), local10_3_m2e0448f374c503e0, arg4_m2e0448f374c503e0.getZ());
         if (!local11_4_m2e0448f374c503e0.equals(local9_2_m2e0448f374c503e0.attachment.pos())
            && this.trimBranches(arg3_m2e0448f374c503e0, local10_3_m2e0448f374c503e0 - arg4_m2e0448f374c503e0.getY())) {
            this.makeLimb(
               arg0_m2e0448f374c503e0,
               arg1_m2e0448f374c503e0,
               arg2_m2e0448f374c503e0,
               local11_4_m2e0448f374c503e0,
               local9_2_m2e0448f374c503e0.attachment.pos(),
               true,
               arg6_m2e0448f374c503e0
            );
         }
      }
   }

   private boolean makeLimb(
      LevelSimulatedReader arg0_m9feed6288f35866e,
      BiConsumer<BlockPos, BlockState> arg1_m9feed6288f35866e,
      RandomSource arg2_m9feed6288f35866e,
      BlockPos arg3_m9feed6288f35866e,
      BlockPos arg4_m9feed6288f35866e,
      boolean arg5_m9feed6288f35866e,
      TreeConfiguration arg6_m9feed6288f35866e
   ) {
      if (!arg5_m9feed6288f35866e && Objects.equals(arg3_m9feed6288f35866e, arg4_m9feed6288f35866e)) {
         return true;
      }

      BlockPos local8_2_m9feed6288f35866e = arg4_m9feed6288f35866e.offset(
         -arg3_m9feed6288f35866e.getX(), -arg3_m9feed6288f35866e.getY(), -arg3_m9feed6288f35866e.getZ()
      );
      int local9_3_m9feed6288f35866e = this.getSteps(local8_2_m9feed6288f35866e);
      float local10_4_m9feed6288f35866e = (float)local8_2_m9feed6288f35866e.getX() / local9_3_m9feed6288f35866e;
      float local11_5_m9feed6288f35866e = (float)local8_2_m9feed6288f35866e.getY() / local9_3_m9feed6288f35866e;
      float local12_6_m9feed6288f35866e = (float)local8_2_m9feed6288f35866e.getZ() / local9_3_m9feed6288f35866e;

      for (int local13_7_m9feed6288f35866e = 0; local13_7_m9feed6288f35866e <= local9_3_m9feed6288f35866e; local13_7_m9feed6288f35866e++) {
         BlockPos local14_8_m9feed6288f35866e = arg3_m9feed6288f35866e.offset(
            Mth.floor(0.5F + local13_7_m9feed6288f35866e * local10_4_m9feed6288f35866e),
            Mth.floor(0.5F + local13_7_m9feed6288f35866e * local11_5_m9feed6288f35866e),
            Mth.floor(0.5F + local13_7_m9feed6288f35866e * local12_6_m9feed6288f35866e)
         );
         if (arg5_m9feed6288f35866e) {
            this.placeLog(
               arg0_m9feed6288f35866e,
               arg1_m9feed6288f35866e,
               arg2_m9feed6288f35866e,
               local14_8_m9feed6288f35866e,
               arg6_m9feed6288f35866e,
               arg2_m42ed507b07ef1cb5 -> arg2_m42ed507b07ef1cb5.trySetValue(
                  RotatedPillarBlock.AXIS, this.getLogAxis(arg3_m9feed6288f35866e, local14_8_m9feed6288f35866e)
               )
            );
         } else if (!this.isFree(arg0_m9feed6288f35866e, local14_8_m9feed6288f35866e)) {
            return false;
         }
      }

      return true;
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.FANCY_TRUNK_PLACER;
   }

   private Direction.Axis getLogAxis(BlockPos arg0_mb501aec7dec1ab58, BlockPos arg1_mb501aec7dec1ab58) {
      Direction.Axis local3_1_mb501aec7dec1ab58 = Direction.Axis.Y;
      int local4_2_mb501aec7dec1ab58 = Math.abs(arg1_mb501aec7dec1ab58.getX() - arg0_mb501aec7dec1ab58.getX());
      int local5_3_mb501aec7dec1ab58 = Math.abs(arg1_mb501aec7dec1ab58.getZ() - arg0_mb501aec7dec1ab58.getZ());
      int local6_4_mb501aec7dec1ab58 = Math.max(local4_2_mb501aec7dec1ab58, local5_3_mb501aec7dec1ab58);
      if (local6_4_mb501aec7dec1ab58 > 0) {
         if (local4_2_mb501aec7dec1ab58 == local6_4_mb501aec7dec1ab58) {
            local3_1_mb501aec7dec1ab58 = Direction.Axis.X;
         } else {
            local3_1_mb501aec7dec1ab58 = Direction.Axis.Z;
         }
      }

      return local3_1_mb501aec7dec1ab58;
   }

   public FancyTrunkPlacer(int arg0_m6b0f257eb69c7567, int arg1_m6b0f257eb69c7567, int arg2_m6b0f257eb69c7567) {
      super(arg0_m6b0f257eb69c7567, arg1_m6b0f257eb69c7567, arg2_m6b0f257eb69c7567);
   }

   private boolean trimBranches(int arg0_meb7053cfb9a32544, int arg1_meb7053cfb9a32544) {
      return arg1_meb7053cfb9a32544 >= arg0_meb7053cfb9a32544 * 0.2;
   }

   private int getSteps(BlockPos arg0_m5655fa313b39f8a8) {
      int local2_1_m5655fa313b39f8a8 = Mth.abs(arg0_m5655fa313b39f8a8.getX());
      int local3_2_m5655fa313b39f8a8 = Mth.abs(arg0_m5655fa313b39f8a8.getY());
      int local4_3_m5655fa313b39f8a8 = Mth.abs(arg0_m5655fa313b39f8a8.getZ());
      return Math.max(local2_1_m5655fa313b39f8a8, Math.max(local3_2_m5655fa313b39f8a8, local4_3_m5655fa313b39f8a8));
   }

   private static float treeShape(int arg0_mbef5f344a28c929d, int arg1_mbef5f344a28c929d) {
      if (arg1_mbef5f344a28c929d < arg0_mbef5f344a28c929d * 0.3F) {
         return -1.0F;
      }

      float local2_2_mbef5f344a28c929d = arg0_mbef5f344a28c929d / 2.0F;
      float local3_3_mbef5f344a28c929d = local2_2_mbef5f344a28c929d - arg1_mbef5f344a28c929d;
      float local4_4_mbef5f344a28c929d = Mth.sqrt(
         local2_2_mbef5f344a28c929d * local2_2_mbef5f344a28c929d - local3_3_mbef5f344a28c929d * local3_3_mbef5f344a28c929d
      );
      if (local3_3_mbef5f344a28c929d == 0.0F) {
         local4_4_mbef5f344a28c929d = local2_2_mbef5f344a28c929d;
      } else if (Math.abs(local3_3_mbef5f344a28c929d) >= local2_2_mbef5f344a28c929d) {
         return 0.0F;
      }

      return local4_4_mbef5f344a28c929d * 0.5F;
   }

   static class FoliageCoords {
      final FoliagePlacer.FoliageAttachment attachment;
      private final int branchBase;

      public FoliageCoords(BlockPos arg0_m9a2449b06dbe3032, int arg1_m9a2449b06dbe3032) {
         this.attachment = new FoliagePlacer.FoliageAttachment(arg0_m9a2449b06dbe3032, 0, false);
         this.branchBase = arg1_m9a2449b06dbe3032;
      }

      public int getBranchBase() {
         return this.branchBase;
      }
   }
}

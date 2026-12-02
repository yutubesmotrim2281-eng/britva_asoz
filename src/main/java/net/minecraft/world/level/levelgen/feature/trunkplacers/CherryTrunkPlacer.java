package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class CherryTrunkPlacer extends TrunkPlacer {
   private static final Codec<UniformInt> BRANCH_START_CODEC = UniformInt.CODEC
      .codec()
      .validate(
         arg0_mc8c710665f69da9d -> arg0_mc8c710665f69da9d.getMaxValue() - arg0_mc8c710665f69da9d.getMinValue() < 1
            ? DataResult.error(() -> "Need at least 2 blocks variation for the branch starts to fit both branches")
            : DataResult.success(arg0_mc8c710665f69da9d)
      );
   public static final MapCodec<CherryTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m6f8e3c9cda0bb542 -> trunkPlacerParts(arg0_m6f8e3c9cda0bb542)
         .and(
            arg0_m6f8e3c9cda0bb542.group(
               IntProvider.codec(1, 3).fieldOf("branch_count").forGetter(arg0_m5aeffdca4e6d8d33 -> arg0_m5aeffdca4e6d8d33.branchCount),
               IntProvider.codec(2, 16).fieldOf("branch_horizontal_length").forGetter(arg0_m3859768cc1df2560 -> arg0_m3859768cc1df2560.branchHorizontalLength),
               IntProvider.validateCodec(-16, 0, BRANCH_START_CODEC)
                  .fieldOf("branch_start_offset_from_top")
                  .forGetter(arg0_mcf6432184b310e32 -> arg0_mcf6432184b310e32.branchStartOffsetFromTop),
               IntProvider.codec(-16, 16)
                  .fieldOf("branch_end_offset_from_top")
                  .forGetter(arg0_m6e90c9ff34a0e61d -> arg0_m6e90c9ff34a0e61d.branchEndOffsetFromTop)
            )
         )
         .apply(arg0_m6f8e3c9cda0bb542, CherryTrunkPlacer::new)
   );
   private final IntProvider branchCount;
   private final IntProvider branchHorizontalLength;
   private final UniformInt branchStartOffsetFromTop;
   private final UniformInt secondBranchStartOffsetFromTop;
   private final IntProvider branchEndOffsetFromTop;

   private FoliagePlacer.FoliageAttachment generateBranch(
      LevelSimulatedReader arg0_m5477c2e200e169e0,
      BiConsumer<BlockPos, BlockState> arg1_m5477c2e200e169e0,
      RandomSource arg2_m5477c2e200e169e0,
      int arg3_m5477c2e200e169e0,
      BlockPos arg4_m5477c2e200e169e0,
      TreeConfiguration arg5_m5477c2e200e169e0,
      Function<BlockState, BlockState> arg6_m5477c2e200e169e0,
      Direction arg7_m5477c2e200e169e0,
      int arg8_m5477c2e200e169e0,
      boolean arg9_m5477c2e200e169e0,
      BlockPos.MutableBlockPos arg10_m5477c2e200e169e0
   ) {
      arg10_m5477c2e200e169e0.set(arg4_m5477c2e200e169e0).move(Direction.UP, arg8_m5477c2e200e169e0);
      int local12_1_m5477c2e200e169e0 = arg3_m5477c2e200e169e0 - 1 + this.branchEndOffsetFromTop.sample(arg2_m5477c2e200e169e0);
      boolean local13_5_m5477c2e200e169e0 = arg9_m5477c2e200e169e0 || local12_1_m5477c2e200e169e0 < arg8_m5477c2e200e169e0;
      int local14_8_m5477c2e200e169e0 = this.branchHorizontalLength.sample(arg2_m5477c2e200e169e0) + (local13_5_m5477c2e200e169e0 ? 1 : 0);
      BlockPos local15_9_m5477c2e200e169e0 = arg4_m5477c2e200e169e0.relative(arg7_m5477c2e200e169e0, local14_8_m5477c2e200e169e0)
         .above(local12_1_m5477c2e200e169e0);
      int local16_12_m5477c2e200e169e0 = local13_5_m5477c2e200e169e0 ? 2 : 1;

      for (int local17_13_m5477c2e200e169e0 = 0; local17_13_m5477c2e200e169e0 < local16_12_m5477c2e200e169e0; local17_13_m5477c2e200e169e0++) {
         this.placeLog(
            arg0_m5477c2e200e169e0,
            arg1_m5477c2e200e169e0,
            arg2_m5477c2e200e169e0,
            arg10_m5477c2e200e169e0.move(arg7_m5477c2e200e169e0),
            arg5_m5477c2e200e169e0,
            arg6_m5477c2e200e169e0
         );
      }

      Direction local17_17_m5477c2e200e169e0 = local15_9_m5477c2e200e169e0.getY() > arg10_m5477c2e200e169e0.getY() ? Direction.UP : Direction.DOWN;

      while (true) {
         int local18_18_m5477c2e200e169e0 = arg10_m5477c2e200e169e0.distManhattan(local15_9_m5477c2e200e169e0);
         if (local18_18_m5477c2e200e169e0 == 0) {
            return new FoliagePlacer.FoliageAttachment(local15_9_m5477c2e200e169e0.above(), 0, false);
         }

         float local19_20_m5477c2e200e169e0 = (float)Math.abs(local15_9_m5477c2e200e169e0.getY() - arg10_m5477c2e200e169e0.getY())
            / local18_18_m5477c2e200e169e0;
         boolean local20_23_m5477c2e200e169e0 = arg2_m5477c2e200e169e0.nextFloat() < local19_20_m5477c2e200e169e0;
         arg10_m5477c2e200e169e0.move(local20_23_m5477c2e200e169e0 ? local17_17_m5477c2e200e169e0 : arg7_m5477c2e200e169e0);
         this.placeLog(
            arg0_m5477c2e200e169e0,
            arg1_m5477c2e200e169e0,
            arg2_m5477c2e200e169e0,
            arg10_m5477c2e200e169e0,
            arg5_m5477c2e200e169e0,
            local20_23_m5477c2e200e169e0 ? Function.identity() : arg6_m5477c2e200e169e0
         );
      }
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_m2ab50404a19c3fc5,
      BiConsumer<BlockPos, BlockState> arg1_m2ab50404a19c3fc5,
      RandomSource arg2_m2ab50404a19c3fc5,
      int arg3_m2ab50404a19c3fc5,
      BlockPos arg4_m2ab50404a19c3fc5,
      TreeConfiguration arg5_m2ab50404a19c3fc5
   ) {
      setDirtAt(arg0_m2ab50404a19c3fc5, arg1_m2ab50404a19c3fc5, arg2_m2ab50404a19c3fc5, arg4_m2ab50404a19c3fc5.below(), arg5_m2ab50404a19c3fc5);
      int local7_1_m2ab50404a19c3fc5 = Math.max(0, arg3_m2ab50404a19c3fc5 - 1 + this.branchStartOffsetFromTop.sample(arg2_m2ab50404a19c3fc5));
      int local8_2_m2ab50404a19c3fc5 = Math.max(0, arg3_m2ab50404a19c3fc5 - 1 + this.secondBranchStartOffsetFromTop.sample(arg2_m2ab50404a19c3fc5));
      if (local8_2_m2ab50404a19c3fc5 >= local7_1_m2ab50404a19c3fc5) {
         local8_2_m2ab50404a19c3fc5++;
      }

      int local9_4_m2ab50404a19c3fc5 = this.branchCount.sample(arg2_m2ab50404a19c3fc5);
      boolean local10_7_m2ab50404a19c3fc5 = local9_4_m2ab50404a19c3fc5 == 3;
      boolean local11_10_m2ab50404a19c3fc5 = local9_4_m2ab50404a19c3fc5 >= 2;
      int local12_11_m2ab50404a19c3fc5;
      if (local10_7_m2ab50404a19c3fc5) {
         local12_11_m2ab50404a19c3fc5 = arg3_m2ab50404a19c3fc5;
      } else if (local11_10_m2ab50404a19c3fc5) {
         local12_11_m2ab50404a19c3fc5 = Math.max(local7_1_m2ab50404a19c3fc5, local8_2_m2ab50404a19c3fc5) + 1;
      } else {
         local12_11_m2ab50404a19c3fc5 = local7_1_m2ab50404a19c3fc5 + 1;
      }

      for (int local13_16_m2ab50404a19c3fc5 = 0; local13_16_m2ab50404a19c3fc5 < local12_11_m2ab50404a19c3fc5; local13_16_m2ab50404a19c3fc5++) {
         this.placeLog(
            arg0_m2ab50404a19c3fc5,
            arg1_m2ab50404a19c3fc5,
            arg2_m2ab50404a19c3fc5,
            arg4_m2ab50404a19c3fc5.above(local13_16_m2ab50404a19c3fc5),
            arg5_m2ab50404a19c3fc5
         );
      }

      List<FoliagePlacer.FoliageAttachment> local13_18_m2ab50404a19c3fc5 = new ArrayList<>();
      if (local10_7_m2ab50404a19c3fc5) {
         local13_18_m2ab50404a19c3fc5.add(new FoliagePlacer.FoliageAttachment(arg4_m2ab50404a19c3fc5.above(local12_11_m2ab50404a19c3fc5), 0, false));
      }

      BlockPos.MutableBlockPos local14_20_m2ab50404a19c3fc5 = new BlockPos.MutableBlockPos();
      Direction local15_21_m2ab50404a19c3fc5 = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_m2ab50404a19c3fc5);
      Function<BlockState, BlockState> local16_22_m2ab50404a19c3fc5 = arg1_m37502129e780bf2c -> arg1_m37502129e780bf2c.trySetValue(
         RotatedPillarBlock.AXIS, local15_21_m2ab50404a19c3fc5.getAxis()
      );
      local13_18_m2ab50404a19c3fc5.add(
         this.generateBranch(
            arg0_m2ab50404a19c3fc5,
            arg1_m2ab50404a19c3fc5,
            arg2_m2ab50404a19c3fc5,
            arg3_m2ab50404a19c3fc5,
            arg4_m2ab50404a19c3fc5,
            arg5_m2ab50404a19c3fc5,
            local16_22_m2ab50404a19c3fc5,
            local15_21_m2ab50404a19c3fc5,
            local7_1_m2ab50404a19c3fc5,
            local7_1_m2ab50404a19c3fc5 < local12_11_m2ab50404a19c3fc5 - 1,
            local14_20_m2ab50404a19c3fc5
         )
      );
      if (local11_10_m2ab50404a19c3fc5) {
         local13_18_m2ab50404a19c3fc5.add(
            this.generateBranch(
               arg0_m2ab50404a19c3fc5,
               arg1_m2ab50404a19c3fc5,
               arg2_m2ab50404a19c3fc5,
               arg3_m2ab50404a19c3fc5,
               arg4_m2ab50404a19c3fc5,
               arg5_m2ab50404a19c3fc5,
               local16_22_m2ab50404a19c3fc5,
               local15_21_m2ab50404a19c3fc5.getOpposite(),
               local8_2_m2ab50404a19c3fc5,
               local8_2_m2ab50404a19c3fc5 < local12_11_m2ab50404a19c3fc5 - 1,
               local14_20_m2ab50404a19c3fc5
            )
         );
      }

      return local13_18_m2ab50404a19c3fc5;
   }

   public CherryTrunkPlacer(
      int arg0_m126fc5fa7567c396,
      int arg1_m126fc5fa7567c396,
      int arg2_m126fc5fa7567c396,
      IntProvider arg3_m126fc5fa7567c396,
      IntProvider arg4_m126fc5fa7567c396,
      UniformInt arg5_m126fc5fa7567c396,
      IntProvider arg6_m126fc5fa7567c396
   ) {
      super(arg0_m126fc5fa7567c396, arg1_m126fc5fa7567c396, arg2_m126fc5fa7567c396);
      this.branchCount = arg3_m126fc5fa7567c396;
      this.branchHorizontalLength = arg4_m126fc5fa7567c396;
      this.branchStartOffsetFromTop = arg5_m126fc5fa7567c396;
      this.secondBranchStartOffsetFromTop = UniformInt.of(arg5_m126fc5fa7567c396.getMinValue(), arg5_m126fc5fa7567c396.getMaxValue() - 1);
      this.branchEndOffsetFromTop = arg6_m126fc5fa7567c396;
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.CHERRY_TRUNK_PLACER;
   }
}

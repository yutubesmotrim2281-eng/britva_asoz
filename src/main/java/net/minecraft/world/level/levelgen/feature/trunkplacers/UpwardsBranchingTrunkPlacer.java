package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class UpwardsBranchingTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<UpwardsBranchingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7f13bb8374b4bf49 -> trunkPlacerParts(arg0_m7f13bb8374b4bf49)
         .and(
            arg0_m7f13bb8374b4bf49.group(
               IntProvider.POSITIVE_CODEC.fieldOf("extra_branch_steps").forGetter(arg0_mf05fe5769a4321dc -> arg0_mf05fe5769a4321dc.extraBranchSteps),
               Codec.floatRange(0.0F, 1.0F)
                  .fieldOf("place_branch_per_log_probability")
                  .forGetter(arg0_m77293acc7d206cea -> arg0_m77293acc7d206cea.placeBranchPerLogProbability),
               IntProvider.NON_NEGATIVE_CODEC.fieldOf("extra_branch_length").forGetter(arg0_m4069fee7b0761e2d -> arg0_m4069fee7b0761e2d.extraBranchLength),
               RegistryCodecs.homogeneousList(Registries.BLOCK)
                  .fieldOf("can_grow_through")
                  .forGetter(arg0_m1835e537ffd2b4b0 -> arg0_m1835e537ffd2b4b0.canGrowThrough)
            )
         )
         .apply(arg0_m7f13bb8374b4bf49, UpwardsBranchingTrunkPlacer::new)
   );
   private final IntProvider extraBranchSteps;
   private final float placeBranchPerLogProbability;
   private final IntProvider extraBranchLength;
   private final HolderSet<Block> canGrowThrough;

   private void placeBranch(
      LevelSimulatedReader arg0_m8e206a87c51cbec1,
      BiConsumer<BlockPos, BlockState> arg1_m8e206a87c51cbec1,
      RandomSource arg2_m8e206a87c51cbec1,
      int arg3_m8e206a87c51cbec1,
      TreeConfiguration arg4_m8e206a87c51cbec1,
      List<FoliagePlacer.FoliageAttachment> arg5_m8e206a87c51cbec1,
      BlockPos.MutableBlockPos arg6_m8e206a87c51cbec1,
      int arg7_m8e206a87c51cbec1,
      Direction arg8_m8e206a87c51cbec1,
      int arg9_m8e206a87c51cbec1,
      int arg10_m8e206a87c51cbec1
   ) {
      int local12_1_m8e206a87c51cbec1 = arg7_m8e206a87c51cbec1 + arg9_m8e206a87c51cbec1;
      int local13_2_m8e206a87c51cbec1 = arg6_m8e206a87c51cbec1.getX();
      int local14_3_m8e206a87c51cbec1 = arg6_m8e206a87c51cbec1.getZ();
      int local15_4_m8e206a87c51cbec1 = arg9_m8e206a87c51cbec1;

      while (local15_4_m8e206a87c51cbec1 < arg3_m8e206a87c51cbec1 && arg10_m8e206a87c51cbec1 > 0) {
         if (local15_4_m8e206a87c51cbec1 >= 1) {
            int local16_5_m8e206a87c51cbec1 = arg7_m8e206a87c51cbec1 + local15_4_m8e206a87c51cbec1;
            local13_2_m8e206a87c51cbec1 += arg8_m8e206a87c51cbec1.getStepX();
            local14_3_m8e206a87c51cbec1 += arg8_m8e206a87c51cbec1.getStepZ();
            local12_1_m8e206a87c51cbec1 = local16_5_m8e206a87c51cbec1;
            if (this.placeLog(
               arg0_m8e206a87c51cbec1,
               arg1_m8e206a87c51cbec1,
               arg2_m8e206a87c51cbec1,
               arg6_m8e206a87c51cbec1.set(local13_2_m8e206a87c51cbec1, local16_5_m8e206a87c51cbec1, local14_3_m8e206a87c51cbec1),
               arg4_m8e206a87c51cbec1
            )) {
               local12_1_m8e206a87c51cbec1 = local16_5_m8e206a87c51cbec1 + 1;
            }

            arg5_m8e206a87c51cbec1.add(new FoliagePlacer.FoliageAttachment(arg6_m8e206a87c51cbec1.immutable(), 0, false));
         }

         local15_4_m8e206a87c51cbec1++;
         arg10_m8e206a87c51cbec1--;
      }

      if (local12_1_m8e206a87c51cbec1 - arg7_m8e206a87c51cbec1 > 1) {
         BlockPos local16_9_m8e206a87c51cbec1 = new BlockPos(local13_2_m8e206a87c51cbec1, local12_1_m8e206a87c51cbec1, local14_3_m8e206a87c51cbec1);
         arg5_m8e206a87c51cbec1.add(new FoliagePlacer.FoliageAttachment(local16_9_m8e206a87c51cbec1, 0, false));
         arg5_m8e206a87c51cbec1.add(new FoliagePlacer.FoliageAttachment(local16_9_m8e206a87c51cbec1.below(2), 0, false));
      }
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.UPWARDS_BRANCHING_TRUNK_PLACER;
   }

   @Override
   protected boolean validTreePos(LevelSimulatedReader arg0_mf1f681192cf737d7, BlockPos arg1_mf1f681192cf737d7) {
      return super.validTreePos(arg0_mf1f681192cf737d7, arg1_mf1f681192cf737d7)
         || arg0_mf1f681192cf737d7.isStateAtPosition(arg1_mf1f681192cf737d7, arg0_madf908d1ae9c8c1e -> arg0_madf908d1ae9c8c1e.is(this.canGrowThrough));
   }

   public UpwardsBranchingTrunkPlacer(
      int arg0_m95cbce41271f1f6d,
      int arg1_m95cbce41271f1f6d,
      int arg2_m95cbce41271f1f6d,
      IntProvider arg3_m95cbce41271f1f6d,
      float arg4_m95cbce41271f1f6d,
      IntProvider arg5_m95cbce41271f1f6d,
      HolderSet<Block> arg6_m95cbce41271f1f6d
   ) {
      super(arg0_m95cbce41271f1f6d, arg1_m95cbce41271f1f6d, arg2_m95cbce41271f1f6d);
      this.extraBranchSteps = arg3_m95cbce41271f1f6d;
      this.placeBranchPerLogProbability = arg4_m95cbce41271f1f6d;
      this.extraBranchLength = arg5_m95cbce41271f1f6d;
      this.canGrowThrough = arg6_m95cbce41271f1f6d;
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_mac53f512d56a1584,
      BiConsumer<BlockPos, BlockState> arg1_mac53f512d56a1584,
      RandomSource arg2_mac53f512d56a1584,
      int arg3_mac53f512d56a1584,
      BlockPos arg4_mac53f512d56a1584,
      TreeConfiguration arg5_mac53f512d56a1584
   ) {
      List<FoliagePlacer.FoliageAttachment> local7_1_mac53f512d56a1584 = Lists.newArrayList();
      BlockPos.MutableBlockPos local8_2_mac53f512d56a1584 = new BlockPos.MutableBlockPos();

      for (int local9_3_mac53f512d56a1584 = 0; local9_3_mac53f512d56a1584 < arg3_mac53f512d56a1584; local9_3_mac53f512d56a1584++) {
         int local10_4_mac53f512d56a1584 = arg4_mac53f512d56a1584.getY() + local9_3_mac53f512d56a1584;
         if (this.placeLog(
               arg0_mac53f512d56a1584,
               arg1_mac53f512d56a1584,
               arg2_mac53f512d56a1584,
               local8_2_mac53f512d56a1584.set(arg4_mac53f512d56a1584.getX(), local10_4_mac53f512d56a1584, arg4_mac53f512d56a1584.getZ()),
               arg5_mac53f512d56a1584
            )
            && local9_3_mac53f512d56a1584 < arg3_mac53f512d56a1584 - 1
            && arg2_mac53f512d56a1584.nextFloat() < this.placeBranchPerLogProbability) {
            Direction local11_5_mac53f512d56a1584 = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_mac53f512d56a1584);
            int local12_6_mac53f512d56a1584 = this.extraBranchLength.sample(arg2_mac53f512d56a1584);
            int local13_7_mac53f512d56a1584 = Math.max(0, local12_6_mac53f512d56a1584 - this.extraBranchLength.sample(arg2_mac53f512d56a1584) - 1);
            int local14_8_mac53f512d56a1584 = this.extraBranchSteps.sample(arg2_mac53f512d56a1584);
            this.placeBranch(
               arg0_mac53f512d56a1584,
               arg1_mac53f512d56a1584,
               arg2_mac53f512d56a1584,
               arg3_mac53f512d56a1584,
               arg5_mac53f512d56a1584,
               local7_1_mac53f512d56a1584,
               local8_2_mac53f512d56a1584,
               local10_4_mac53f512d56a1584,
               local11_5_mac53f512d56a1584,
               local13_7_mac53f512d56a1584,
               local14_8_mac53f512d56a1584
            );
         }

         if (local9_3_mac53f512d56a1584 == arg3_mac53f512d56a1584 - 1) {
            local7_1_mac53f512d56a1584.add(
               new FoliagePlacer.FoliageAttachment(
                  local8_2_mac53f512d56a1584.set(arg4_mac53f512d56a1584.getX(), local10_4_mac53f512d56a1584 + 1, arg4_mac53f512d56a1584.getZ()), 0, false
               )
            );
         }
      }

      return local7_1_mac53f512d56a1584;
   }
}

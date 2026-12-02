package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.DeltaFeatureConfiguration;

public class DeltaFeature extends Feature<DeltaFeatureConfiguration> {
   private static final ImmutableList<Block> CANNOT_REPLACE = ImmutableList.of(
      Blocks.BEDROCK, Blocks.NETHER_BRICKS, Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_WART, Blocks.CHEST, Blocks.SPAWNER
   );
   private static final Direction[] DIRECTIONS = Direction.values();
   private static final double RIM_SPAWN_CHANCE = 0.9;

   private static boolean isClear(LevelAccessor arg0_m5cd100788d473cff, BlockPos arg1_m5cd100788d473cff, DeltaFeatureConfiguration arg2_m5cd100788d473cff) {
      BlockState local3_1_m5cd100788d473cff = arg0_m5cd100788d473cff.getBlockState(arg1_m5cd100788d473cff);
      if (local3_1_m5cd100788d473cff.is(arg2_m5cd100788d473cff.contents().getBlock())) {
         return false;
      }

      if (CANNOT_REPLACE.contains(local3_1_m5cd100788d473cff.getBlock())) {
         return false;
      }

      for (Direction local7_5_m5cd100788d473cff : DIRECTIONS) {
         boolean local8_6_m5cd100788d473cff = arg0_m5cd100788d473cff.getBlockState(arg1_m5cd100788d473cff.relative(local7_5_m5cd100788d473cff)).isAir();
         if (local8_6_m5cd100788d473cff && local7_5_m5cd100788d473cff != Direction.UP
            || !local8_6_m5cd100788d473cff && local7_5_m5cd100788d473cff == Direction.UP) {
            return false;
         }
      }

      return true;
   }

   @Override
   public boolean place(FeaturePlaceContext<DeltaFeatureConfiguration> arg0_mcdd97883378c3f4b) {
      boolean local2_1_mcdd97883378c3f4b = false;
      RandomSource local3_2_mcdd97883378c3f4b = arg0_mcdd97883378c3f4b.random();
      WorldGenLevel local4_3_mcdd97883378c3f4b = arg0_mcdd97883378c3f4b.level();
      DeltaFeatureConfiguration local5_4_mcdd97883378c3f4b = arg0_mcdd97883378c3f4b.config();
      BlockPos local6_5_mcdd97883378c3f4b = arg0_mcdd97883378c3f4b.origin();
      boolean local7_8_mcdd97883378c3f4b = local3_2_mcdd97883378c3f4b.nextDouble() < 0.9;
      int local8_11_mcdd97883378c3f4b = local7_8_mcdd97883378c3f4b ? local5_4_mcdd97883378c3f4b.rimSize().sample(local3_2_mcdd97883378c3f4b) : 0;
      int local9_14_mcdd97883378c3f4b = local7_8_mcdd97883378c3f4b ? local5_4_mcdd97883378c3f4b.rimSize().sample(local3_2_mcdd97883378c3f4b) : 0;
      boolean local10_17_mcdd97883378c3f4b = local7_8_mcdd97883378c3f4b && local8_11_mcdd97883378c3f4b != 0 && local9_14_mcdd97883378c3f4b != 0;
      int local11_18_mcdd97883378c3f4b = local5_4_mcdd97883378c3f4b.size().sample(local3_2_mcdd97883378c3f4b);
      int local12_19_mcdd97883378c3f4b = local5_4_mcdd97883378c3f4b.size().sample(local3_2_mcdd97883378c3f4b);
      int local13_20_mcdd97883378c3f4b = Math.max(local11_18_mcdd97883378c3f4b, local12_19_mcdd97883378c3f4b);

      for (BlockPos local15_22_mcdd97883378c3f4b : BlockPos.withinManhattan(
         local6_5_mcdd97883378c3f4b, local11_18_mcdd97883378c3f4b, 0, local12_19_mcdd97883378c3f4b
      )) {
         if (local15_22_mcdd97883378c3f4b.distManhattan(local6_5_mcdd97883378c3f4b) > local13_20_mcdd97883378c3f4b) {
            break;
         }

         if (isClear(local4_3_mcdd97883378c3f4b, local15_22_mcdd97883378c3f4b, local5_4_mcdd97883378c3f4b)) {
            if (local10_17_mcdd97883378c3f4b) {
               local2_1_mcdd97883378c3f4b = true;
               this.setBlock(local4_3_mcdd97883378c3f4b, local15_22_mcdd97883378c3f4b, local5_4_mcdd97883378c3f4b.rim());
            }

            BlockPos local16_25_mcdd97883378c3f4b = local15_22_mcdd97883378c3f4b.offset(local8_11_mcdd97883378c3f4b, 0, local9_14_mcdd97883378c3f4b);
            if (isClear(local4_3_mcdd97883378c3f4b, local16_25_mcdd97883378c3f4b, local5_4_mcdd97883378c3f4b)) {
               local2_1_mcdd97883378c3f4b = true;
               this.setBlock(local4_3_mcdd97883378c3f4b, local16_25_mcdd97883378c3f4b, local5_4_mcdd97883378c3f4b.contents());
            }
         }
      }

      return local2_1_mcdd97883378c3f4b;
   }

   public DeltaFeature(Codec<DeltaFeatureConfiguration> arg0_m097d8c86bf78eb24) {
      super(arg0_m097d8c86bf78eb24);
   }
}

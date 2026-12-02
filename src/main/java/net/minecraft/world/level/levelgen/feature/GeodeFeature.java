package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;

public class GeodeFeature extends Feature<GeodeConfiguration> {
   private static final Direction[] DIRECTIONS = Direction.values();

   public GeodeFeature(Codec<GeodeConfiguration> arg0_m2c748263a7ae4d7f) {
      super(arg0_m2c748263a7ae4d7f);
   }

   @Override
   public boolean place(FeaturePlaceContext<GeodeConfiguration> arg0_m68114dc90b51e9ad) {
      GeodeConfiguration local2_1_m68114dc90b51e9ad = arg0_m68114dc90b51e9ad.config();
      RandomSource local3_2_m68114dc90b51e9ad = arg0_m68114dc90b51e9ad.random();
      BlockPos local4_3_m68114dc90b51e9ad = arg0_m68114dc90b51e9ad.origin();
      WorldGenLevel local5_4_m68114dc90b51e9ad = arg0_m68114dc90b51e9ad.level();
      int local6_5_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.minGenOffset;
      int local7_6_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.maxGenOffset;
      List<Pair<BlockPos, Integer>> local8_7_m68114dc90b51e9ad = Lists.newLinkedList();
      int local9_8_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.distributionPoints.sample(local3_2_m68114dc90b51e9ad);
      WorldgenRandom local10_9_m68114dc90b51e9ad = new WorldgenRandom(new LegacyRandomSource(local5_4_m68114dc90b51e9ad.getSeed()));
      NormalNoise local11_10_m68114dc90b51e9ad = NormalNoise.create(local10_9_m68114dc90b51e9ad, -4, 1.0);
      List<BlockPos> local12_11_m68114dc90b51e9ad = Lists.newLinkedList();
      double local13_12_m68114dc90b51e9ad = (double)local9_8_m68114dc90b51e9ad / local2_1_m68114dc90b51e9ad.outerWallDistance.getMaxValue();
      GeodeLayerSettings local15_13_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.geodeLayerSettings;
      GeodeBlockSettings local16_14_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.geodeBlockSettings;
      GeodeCrackSettings local17_15_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.geodeCrackSettings;
      double local18_16_m68114dc90b51e9ad = 1.0 / Math.sqrt(local15_13_m68114dc90b51e9ad.filling);
      double local20_17_m68114dc90b51e9ad = 1.0 / Math.sqrt(local15_13_m68114dc90b51e9ad.innerLayer + local13_12_m68114dc90b51e9ad);
      double local22_18_m68114dc90b51e9ad = 1.0 / Math.sqrt(local15_13_m68114dc90b51e9ad.middleLayer + local13_12_m68114dc90b51e9ad);
      double local24_19_m68114dc90b51e9ad = 1.0 / Math.sqrt(local15_13_m68114dc90b51e9ad.outerLayer + local13_12_m68114dc90b51e9ad);
      double local26_22_m68114dc90b51e9ad = 1.0
         / Math.sqrt(
            local17_15_m68114dc90b51e9ad.baseCrackSize
               + local3_2_m68114dc90b51e9ad.nextDouble() / 2.0
               + (local9_8_m68114dc90b51e9ad > 3 ? local13_12_m68114dc90b51e9ad : 0.0)
         );
      boolean local28_25_m68114dc90b51e9ad = local3_2_m68114dc90b51e9ad.nextFloat() < local17_15_m68114dc90b51e9ad.generateCrackChance;
      int local29_26_m68114dc90b51e9ad = 0;

      for (int local30_27_m68114dc90b51e9ad = 0; local30_27_m68114dc90b51e9ad < local9_8_m68114dc90b51e9ad; local30_27_m68114dc90b51e9ad++) {
         int local31_28_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.outerWallDistance.sample(local3_2_m68114dc90b51e9ad);
         int local32_29_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.outerWallDistance.sample(local3_2_m68114dc90b51e9ad);
         int local33_30_m68114dc90b51e9ad = local2_1_m68114dc90b51e9ad.outerWallDistance.sample(local3_2_m68114dc90b51e9ad);
         BlockPos local34_31_m68114dc90b51e9ad = local4_3_m68114dc90b51e9ad.offset(
            local31_28_m68114dc90b51e9ad, local32_29_m68114dc90b51e9ad, local33_30_m68114dc90b51e9ad
         );
         BlockState local35_32_m68114dc90b51e9ad = local5_4_m68114dc90b51e9ad.getBlockState(local34_31_m68114dc90b51e9ad);
         if (local35_32_m68114dc90b51e9ad.isAir() || local35_32_m68114dc90b51e9ad.is(local16_14_m68114dc90b51e9ad.invalidBlocks)) {
            if (++local29_26_m68114dc90b51e9ad > local2_1_m68114dc90b51e9ad.invalidBlocksThreshold) {
               return false;
            }
         }

         local8_7_m68114dc90b51e9ad.add(Pair.of(local34_31_m68114dc90b51e9ad, local2_1_m68114dc90b51e9ad.pointOffset.sample(local3_2_m68114dc90b51e9ad)));
      }

      if (local28_25_m68114dc90b51e9ad) {
         int local30_37_m68114dc90b51e9ad = local3_2_m68114dc90b51e9ad.nextInt(4);
         int local31_38_m68114dc90b51e9ad = local9_8_m68114dc90b51e9ad * 2 + 1;
         if (local30_37_m68114dc90b51e9ad == 0) {
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(local31_38_m68114dc90b51e9ad, 7, 0));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(local31_38_m68114dc90b51e9ad, 5, 0));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(local31_38_m68114dc90b51e9ad, 1, 0));
         } else if (local30_37_m68114dc90b51e9ad == 1) {
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(0, 7, local31_38_m68114dc90b51e9ad));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(0, 5, local31_38_m68114dc90b51e9ad));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(0, 1, local31_38_m68114dc90b51e9ad));
         } else if (local30_37_m68114dc90b51e9ad == 2) {
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(local31_38_m68114dc90b51e9ad, 7, local31_38_m68114dc90b51e9ad));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(local31_38_m68114dc90b51e9ad, 5, local31_38_m68114dc90b51e9ad));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(local31_38_m68114dc90b51e9ad, 1, local31_38_m68114dc90b51e9ad));
         } else {
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(0, 7, 0));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(0, 5, 0));
            local12_11_m68114dc90b51e9ad.add(local4_3_m68114dc90b51e9ad.offset(0, 1, 0));
         }
      }

      List<BlockPos> local30_43_m68114dc90b51e9ad = Lists.newArrayList();
      Predicate<BlockState> local31_44_m68114dc90b51e9ad = isReplaceable(local2_1_m68114dc90b51e9ad.geodeBlockSettings.cannotReplace);

      for (BlockPos local33_46_m68114dc90b51e9ad : BlockPos.betweenClosed(
         local4_3_m68114dc90b51e9ad.offset(local6_5_m68114dc90b51e9ad, local6_5_m68114dc90b51e9ad, local6_5_m68114dc90b51e9ad),
         local4_3_m68114dc90b51e9ad.offset(local7_6_m68114dc90b51e9ad, local7_6_m68114dc90b51e9ad, local7_6_m68114dc90b51e9ad)
      )) {
         double local34_47_m68114dc90b51e9ad = local11_10_m68114dc90b51e9ad.getValue(
               local33_46_m68114dc90b51e9ad.getX(), local33_46_m68114dc90b51e9ad.getY(), local33_46_m68114dc90b51e9ad.getZ()
            )
            * local2_1_m68114dc90b51e9ad.noiseMultiplier;
         double local36_48_m68114dc90b51e9ad = 0.0;
         double local38_49_m68114dc90b51e9ad = 0.0;

         for (Pair<BlockPos, Integer> local41_51_m68114dc90b51e9ad : local8_7_m68114dc90b51e9ad) {
            local36_48_m68114dc90b51e9ad += Mth.invSqrt(
                  local33_46_m68114dc90b51e9ad.distSqr(local41_51_m68114dc90b51e9ad.getFirst()) + local41_51_m68114dc90b51e9ad.getSecond().intValue()
               )
               + local34_47_m68114dc90b51e9ad;
         }

         for (BlockPos local41_55_m68114dc90b51e9ad : local12_11_m68114dc90b51e9ad) {
            local38_49_m68114dc90b51e9ad += Mth.invSqrt(
                  local33_46_m68114dc90b51e9ad.distSqr(local41_55_m68114dc90b51e9ad) + local17_15_m68114dc90b51e9ad.crackPointOffset
               )
               + local34_47_m68114dc90b51e9ad;
         }

         if (!(local36_48_m68114dc90b51e9ad < local24_19_m68114dc90b51e9ad)) {
            if (local28_25_m68114dc90b51e9ad
               && local38_49_m68114dc90b51e9ad >= local26_22_m68114dc90b51e9ad
               && local36_48_m68114dc90b51e9ad < local18_16_m68114dc90b51e9ad) {
               this.safeSetBlock(local5_4_m68114dc90b51e9ad, local33_46_m68114dc90b51e9ad, Blocks.AIR.defaultBlockState(), local31_44_m68114dc90b51e9ad);

               for (Direction local43_59_m68114dc90b51e9ad : DIRECTIONS) {
                  BlockPos local44_60_m68114dc90b51e9ad = local33_46_m68114dc90b51e9ad.relative(local43_59_m68114dc90b51e9ad);
                  FluidState local45_61_m68114dc90b51e9ad = local5_4_m68114dc90b51e9ad.getFluidState(local44_60_m68114dc90b51e9ad);
                  if (!local45_61_m68114dc90b51e9ad.isEmpty()) {
                     local5_4_m68114dc90b51e9ad.scheduleTick(local44_60_m68114dc90b51e9ad, local45_61_m68114dc90b51e9ad.getType(), 0);
                  }
               }
            } else if (local36_48_m68114dc90b51e9ad >= local18_16_m68114dc90b51e9ad) {
               this.safeSetBlock(
                  local5_4_m68114dc90b51e9ad,
                  local33_46_m68114dc90b51e9ad,
                  local16_14_m68114dc90b51e9ad.fillingProvider.getState(local3_2_m68114dc90b51e9ad, local33_46_m68114dc90b51e9ad),
                  local31_44_m68114dc90b51e9ad
               );
            } else if (local36_48_m68114dc90b51e9ad >= local20_17_m68114dc90b51e9ad) {
               boolean local40_68_m68114dc90b51e9ad = local3_2_m68114dc90b51e9ad.nextFloat() < local2_1_m68114dc90b51e9ad.useAlternateLayer0Chance;
               if (local40_68_m68114dc90b51e9ad) {
                  this.safeSetBlock(
                     local5_4_m68114dc90b51e9ad,
                     local33_46_m68114dc90b51e9ad,
                     local16_14_m68114dc90b51e9ad.alternateInnerLayerProvider.getState(local3_2_m68114dc90b51e9ad, local33_46_m68114dc90b51e9ad),
                     local31_44_m68114dc90b51e9ad
                  );
               } else {
                  this.safeSetBlock(
                     local5_4_m68114dc90b51e9ad,
                     local33_46_m68114dc90b51e9ad,
                     local16_14_m68114dc90b51e9ad.innerLayerProvider.getState(local3_2_m68114dc90b51e9ad, local33_46_m68114dc90b51e9ad),
                     local31_44_m68114dc90b51e9ad
                  );
               }

               if ((!local2_1_m68114dc90b51e9ad.placementsRequireLayer0Alternate || local40_68_m68114dc90b51e9ad)
                  && local3_2_m68114dc90b51e9ad.nextFloat() < local2_1_m68114dc90b51e9ad.usePotentialPlacementsChance) {
                  local30_43_m68114dc90b51e9ad.add(local33_46_m68114dc90b51e9ad.immutable());
               }
            } else if (local36_48_m68114dc90b51e9ad >= local22_18_m68114dc90b51e9ad) {
               this.safeSetBlock(
                  local5_4_m68114dc90b51e9ad,
                  local33_46_m68114dc90b51e9ad,
                  local16_14_m68114dc90b51e9ad.middleLayerProvider.getState(local3_2_m68114dc90b51e9ad, local33_46_m68114dc90b51e9ad),
                  local31_44_m68114dc90b51e9ad
               );
            } else if (local36_48_m68114dc90b51e9ad >= local24_19_m68114dc90b51e9ad) {
               this.safeSetBlock(
                  local5_4_m68114dc90b51e9ad,
                  local33_46_m68114dc90b51e9ad,
                  local16_14_m68114dc90b51e9ad.outerLayerProvider.getState(local3_2_m68114dc90b51e9ad, local33_46_m68114dc90b51e9ad),
                  local31_44_m68114dc90b51e9ad
               );
            }
         }
      }

      List<BlockState> local32_77_m68114dc90b51e9ad = local16_14_m68114dc90b51e9ad.innerPlacements;

      for (BlockPos local34_79_m68114dc90b51e9ad : local30_43_m68114dc90b51e9ad) {
         BlockState local35_80_m68114dc90b51e9ad = Util.getRandom(local32_77_m68114dc90b51e9ad, local3_2_m68114dc90b51e9ad);

         for (Direction local39_82_m68114dc90b51e9ad : DIRECTIONS) {
            if (local35_80_m68114dc90b51e9ad.hasProperty(BlockStateProperties.FACING)) {
               local35_80_m68114dc90b51e9ad = local35_80_m68114dc90b51e9ad.setValue(BlockStateProperties.FACING, local39_82_m68114dc90b51e9ad);
            }

            BlockPos local40_84_m68114dc90b51e9ad = local34_79_m68114dc90b51e9ad.relative(local39_82_m68114dc90b51e9ad);
            BlockState local41_85_m68114dc90b51e9ad = local5_4_m68114dc90b51e9ad.getBlockState(local40_84_m68114dc90b51e9ad);
            if (local35_80_m68114dc90b51e9ad.hasProperty(BlockStateProperties.WATERLOGGED)) {
               local35_80_m68114dc90b51e9ad = local35_80_m68114dc90b51e9ad.setValue(
                  BlockStateProperties.WATERLOGGED, local41_85_m68114dc90b51e9ad.getFluidState().isSource()
               );
            }

            if (BuddingAmethystBlock.canClusterGrowAtState(local41_85_m68114dc90b51e9ad)) {
               this.safeSetBlock(local5_4_m68114dc90b51e9ad, local40_84_m68114dc90b51e9ad, local35_80_m68114dc90b51e9ad, local31_44_m68114dc90b51e9ad);
               break;
            }
         }
      }

      return true;
   }
}

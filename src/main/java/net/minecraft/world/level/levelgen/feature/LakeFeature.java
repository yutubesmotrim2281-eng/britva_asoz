package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

@Deprecated
public class LakeFeature extends Feature<LakeFeature.Configuration> {
   private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();

   @Override
   public boolean place(FeaturePlaceContext<LakeFeature.Configuration> arg0_mb577ce7abdcc888d) {
      BlockPos local2_1_mb577ce7abdcc888d = arg0_mb577ce7abdcc888d.origin();
      WorldGenLevel local3_2_mb577ce7abdcc888d = arg0_mb577ce7abdcc888d.level();
      RandomSource local4_3_mb577ce7abdcc888d = arg0_mb577ce7abdcc888d.random();
      LakeFeature.Configuration local5_4_mb577ce7abdcc888d = arg0_mb577ce7abdcc888d.config();
      if (local2_1_mb577ce7abdcc888d.getY() <= local3_2_mb577ce7abdcc888d.getMinY() + 4) {
         return false;
      }

      local2_1_mb577ce7abdcc888d = local2_1_mb577ce7abdcc888d.below(4);
      boolean[] local6_6_mb577ce7abdcc888d = new boolean[2048];
      int local7_7_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextInt(4) + 4;

      for (int local8_8_mb577ce7abdcc888d = 0; local8_8_mb577ce7abdcc888d < local7_7_mb577ce7abdcc888d; local8_8_mb577ce7abdcc888d++) {
         double local9_9_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextDouble() * 6.0 + 3.0;
         double local11_10_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextDouble() * 4.0 + 2.0;
         double local13_11_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextDouble() * 6.0 + 3.0;
         double local15_12_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextDouble() * (16.0 - local9_9_mb577ce7abdcc888d - 2.0)
            + 1.0
            + local9_9_mb577ce7abdcc888d / 2.0;
         double local17_13_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextDouble() * (8.0 - local11_10_mb577ce7abdcc888d - 4.0)
            + 2.0
            + local11_10_mb577ce7abdcc888d / 2.0;
         double local19_14_mb577ce7abdcc888d = local4_3_mb577ce7abdcc888d.nextDouble() * (16.0 - local13_11_mb577ce7abdcc888d - 2.0)
            + 1.0
            + local13_11_mb577ce7abdcc888d / 2.0;

         for (int local21_15_mb577ce7abdcc888d = 1; local21_15_mb577ce7abdcc888d < 15; local21_15_mb577ce7abdcc888d++) {
            for (int local22_16_mb577ce7abdcc888d = 1; local22_16_mb577ce7abdcc888d < 15; local22_16_mb577ce7abdcc888d++) {
               for (int local23_17_mb577ce7abdcc888d = 1; local23_17_mb577ce7abdcc888d < 7; local23_17_mb577ce7abdcc888d++) {
                  double local24_18_mb577ce7abdcc888d = (local21_15_mb577ce7abdcc888d - local15_12_mb577ce7abdcc888d) / (local9_9_mb577ce7abdcc888d / 2.0);
                  double local26_19_mb577ce7abdcc888d = (local23_17_mb577ce7abdcc888d - local17_13_mb577ce7abdcc888d) / (local11_10_mb577ce7abdcc888d / 2.0);
                  double local28_20_mb577ce7abdcc888d = (local22_16_mb577ce7abdcc888d - local19_14_mb577ce7abdcc888d) / (local13_11_mb577ce7abdcc888d / 2.0);
                  double local30_21_mb577ce7abdcc888d = local24_18_mb577ce7abdcc888d * local24_18_mb577ce7abdcc888d
                     + local26_19_mb577ce7abdcc888d * local26_19_mb577ce7abdcc888d
                     + local28_20_mb577ce7abdcc888d * local28_20_mb577ce7abdcc888d;
                  if (local30_21_mb577ce7abdcc888d < 1.0) {
                     local6_6_mb577ce7abdcc888d[(local21_15_mb577ce7abdcc888d * 16 + local22_16_mb577ce7abdcc888d) * 8 + local23_17_mb577ce7abdcc888d] = true;
                  }
               }
            }
         }
      }

      BlockState local8_27_mb577ce7abdcc888d = local5_4_mb577ce7abdcc888d.fluid().getState(local4_3_mb577ce7abdcc888d, local2_1_mb577ce7abdcc888d);

      for (int local9_28_mb577ce7abdcc888d = 0; local9_28_mb577ce7abdcc888d < 16; local9_28_mb577ce7abdcc888d++) {
         for (int local10_29_mb577ce7abdcc888d = 0; local10_29_mb577ce7abdcc888d < 16; local10_29_mb577ce7abdcc888d++) {
            for (int local11_30_mb577ce7abdcc888d = 0; local11_30_mb577ce7abdcc888d < 8; local11_30_mb577ce7abdcc888d++) {
               boolean local12_39_mb577ce7abdcc888d = !local6_6_mb577ce7abdcc888d[(local9_28_mb577ce7abdcc888d * 16 + local10_29_mb577ce7abdcc888d) * 8
                     + local11_30_mb577ce7abdcc888d]
                  && (
                     local9_28_mb577ce7abdcc888d < 15
                           && local6_6_mb577ce7abdcc888d[((local9_28_mb577ce7abdcc888d + 1) * 16 + local10_29_mb577ce7abdcc888d) * 8
                              + local11_30_mb577ce7abdcc888d]
                        || local9_28_mb577ce7abdcc888d > 0
                           && local6_6_mb577ce7abdcc888d[((local9_28_mb577ce7abdcc888d - 1) * 16 + local10_29_mb577ce7abdcc888d) * 8
                              + local11_30_mb577ce7abdcc888d]
                        || local10_29_mb577ce7abdcc888d < 15
                           && local6_6_mb577ce7abdcc888d[(local9_28_mb577ce7abdcc888d * 16 + local10_29_mb577ce7abdcc888d + 1) * 8
                              + local11_30_mb577ce7abdcc888d]
                        || local10_29_mb577ce7abdcc888d > 0
                           && local6_6_mb577ce7abdcc888d[(local9_28_mb577ce7abdcc888d * 16 + (local10_29_mb577ce7abdcc888d - 1)) * 8
                              + local11_30_mb577ce7abdcc888d]
                        || local11_30_mb577ce7abdcc888d < 7
                           && local6_6_mb577ce7abdcc888d[(local9_28_mb577ce7abdcc888d * 16 + local10_29_mb577ce7abdcc888d) * 8
                              + local11_30_mb577ce7abdcc888d
                              + 1]
                        || local11_30_mb577ce7abdcc888d > 0
                           && local6_6_mb577ce7abdcc888d[(local9_28_mb577ce7abdcc888d * 16 + local10_29_mb577ce7abdcc888d) * 8
                              + (local11_30_mb577ce7abdcc888d - 1)]
                  );
               if (local12_39_mb577ce7abdcc888d) {
                  BlockState local13_40_mb577ce7abdcc888d = local3_2_mb577ce7abdcc888d.getBlockState(
                     local2_1_mb577ce7abdcc888d.offset(local9_28_mb577ce7abdcc888d, local11_30_mb577ce7abdcc888d, local10_29_mb577ce7abdcc888d)
                  );
                  if (local11_30_mb577ce7abdcc888d >= 4 && local13_40_mb577ce7abdcc888d.liquid()) {
                     return false;
                  }

                  if (local11_30_mb577ce7abdcc888d < 4
                     && !local13_40_mb577ce7abdcc888d.isSolid()
                     && local3_2_mb577ce7abdcc888d.getBlockState(
                           local2_1_mb577ce7abdcc888d.offset(local9_28_mb577ce7abdcc888d, local11_30_mb577ce7abdcc888d, local10_29_mb577ce7abdcc888d)
                        )
                        != local8_27_mb577ce7abdcc888d) {
                     return false;
                  }
               }
            }
         }
      }

      for (int local9_46_mb577ce7abdcc888d = 0; local9_46_mb577ce7abdcc888d < 16; local9_46_mb577ce7abdcc888d++) {
         for (int local10_47_mb577ce7abdcc888d = 0; local10_47_mb577ce7abdcc888d < 16; local10_47_mb577ce7abdcc888d++) {
            for (int local11_48_mb577ce7abdcc888d = 0; local11_48_mb577ce7abdcc888d < 8; local11_48_mb577ce7abdcc888d++) {
               if (local6_6_mb577ce7abdcc888d[(local9_46_mb577ce7abdcc888d * 16 + local10_47_mb577ce7abdcc888d) * 8 + local11_48_mb577ce7abdcc888d]) {
                  BlockPos local12_49_mb577ce7abdcc888d = local2_1_mb577ce7abdcc888d.offset(
                     local9_46_mb577ce7abdcc888d, local11_48_mb577ce7abdcc888d, local10_47_mb577ce7abdcc888d
                  );
                  if (this.canReplaceBlock(local3_2_mb577ce7abdcc888d.getBlockState(local12_49_mb577ce7abdcc888d))) {
                     boolean local13_52_mb577ce7abdcc888d = local11_48_mb577ce7abdcc888d >= 4;
                     local3_2_mb577ce7abdcc888d.setBlock(local12_49_mb577ce7abdcc888d, local13_52_mb577ce7abdcc888d ? AIR : local8_27_mb577ce7abdcc888d, 2);
                     if (local13_52_mb577ce7abdcc888d) {
                        local3_2_mb577ce7abdcc888d.scheduleTick(local12_49_mb577ce7abdcc888d, AIR.getBlock(), 0);
                        this.markAboveForPostProcessing(local3_2_mb577ce7abdcc888d, local12_49_mb577ce7abdcc888d);
                     }
                  }
               }
            }
         }
      }

      BlockState local9_59_mb577ce7abdcc888d = local5_4_mb577ce7abdcc888d.barrier().getState(local4_3_mb577ce7abdcc888d, local2_1_mb577ce7abdcc888d);
      if (!local9_59_mb577ce7abdcc888d.isAir()) {
         for (int local10_60_mb577ce7abdcc888d = 0; local10_60_mb577ce7abdcc888d < 16; local10_60_mb577ce7abdcc888d++) {
            for (int local11_61_mb577ce7abdcc888d = 0; local11_61_mb577ce7abdcc888d < 16; local11_61_mb577ce7abdcc888d++) {
               for (int local12_62_mb577ce7abdcc888d = 0; local12_62_mb577ce7abdcc888d < 8; local12_62_mb577ce7abdcc888d++) {
                  boolean local13_71_mb577ce7abdcc888d = !local6_6_mb577ce7abdcc888d[(local10_60_mb577ce7abdcc888d * 16 + local11_61_mb577ce7abdcc888d) * 8
                        + local12_62_mb577ce7abdcc888d]
                     && (
                        local10_60_mb577ce7abdcc888d < 15
                              && local6_6_mb577ce7abdcc888d[((local10_60_mb577ce7abdcc888d + 1) * 16 + local11_61_mb577ce7abdcc888d) * 8
                                 + local12_62_mb577ce7abdcc888d]
                           || local10_60_mb577ce7abdcc888d > 0
                              && local6_6_mb577ce7abdcc888d[((local10_60_mb577ce7abdcc888d - 1) * 16 + local11_61_mb577ce7abdcc888d) * 8
                                 + local12_62_mb577ce7abdcc888d]
                           || local11_61_mb577ce7abdcc888d < 15
                              && local6_6_mb577ce7abdcc888d[(local10_60_mb577ce7abdcc888d * 16 + local11_61_mb577ce7abdcc888d + 1) * 8
                                 + local12_62_mb577ce7abdcc888d]
                           || local11_61_mb577ce7abdcc888d > 0
                              && local6_6_mb577ce7abdcc888d[(local10_60_mb577ce7abdcc888d * 16 + (local11_61_mb577ce7abdcc888d - 1)) * 8
                                 + local12_62_mb577ce7abdcc888d]
                           || local12_62_mb577ce7abdcc888d < 7
                              && local6_6_mb577ce7abdcc888d[(local10_60_mb577ce7abdcc888d * 16 + local11_61_mb577ce7abdcc888d) * 8
                                 + local12_62_mb577ce7abdcc888d
                                 + 1]
                           || local12_62_mb577ce7abdcc888d > 0
                              && local6_6_mb577ce7abdcc888d[(local10_60_mb577ce7abdcc888d * 16 + local11_61_mb577ce7abdcc888d) * 8
                                 + (local12_62_mb577ce7abdcc888d - 1)]
                     );
                  if (local13_71_mb577ce7abdcc888d && (local12_62_mb577ce7abdcc888d < 4 || local4_3_mb577ce7abdcc888d.nextInt(2) != 0)) {
                     BlockState local14_73_mb577ce7abdcc888d = local3_2_mb577ce7abdcc888d.getBlockState(
                        local2_1_mb577ce7abdcc888d.offset(local10_60_mb577ce7abdcc888d, local12_62_mb577ce7abdcc888d, local11_61_mb577ce7abdcc888d)
                     );
                     if (local14_73_mb577ce7abdcc888d.isSolid() && !local14_73_mb577ce7abdcc888d.is(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE)) {
                        BlockPos local15_74_mb577ce7abdcc888d = local2_1_mb577ce7abdcc888d.offset(
                           local10_60_mb577ce7abdcc888d, local12_62_mb577ce7abdcc888d, local11_61_mb577ce7abdcc888d
                        );
                        local3_2_mb577ce7abdcc888d.setBlock(local15_74_mb577ce7abdcc888d, local9_59_mb577ce7abdcc888d, 2);
                        this.markAboveForPostProcessing(local3_2_mb577ce7abdcc888d, local15_74_mb577ce7abdcc888d);
                     }
                  }
               }
            }
         }
      }

      if (local8_27_mb577ce7abdcc888d.getFluidState().is(FluidTags.WATER)) {
         for (int local10_79_mb577ce7abdcc888d = 0; local10_79_mb577ce7abdcc888d < 16; local10_79_mb577ce7abdcc888d++) {
            for (int local11_80_mb577ce7abdcc888d = 0; local11_80_mb577ce7abdcc888d < 16; local11_80_mb577ce7abdcc888d++) {
               int local12_81_mb577ce7abdcc888d = 4;
               BlockPos local13_82_mb577ce7abdcc888d = local2_1_mb577ce7abdcc888d.offset(local10_79_mb577ce7abdcc888d, 4, local11_80_mb577ce7abdcc888d);
               if (local3_2_mb577ce7abdcc888d.getBiome(local13_82_mb577ce7abdcc888d)
                     .value()
                     .shouldFreeze(local3_2_mb577ce7abdcc888d, local13_82_mb577ce7abdcc888d, false)
                  && this.canReplaceBlock(local3_2_mb577ce7abdcc888d.getBlockState(local13_82_mb577ce7abdcc888d))) {
                  local3_2_mb577ce7abdcc888d.setBlock(local13_82_mb577ce7abdcc888d, Blocks.ICE.defaultBlockState(), 2);
               }
            }
         }
      }

      return true;
   }

   private boolean canReplaceBlock(BlockState arg0_mc8de09f903b2b804) {
      return !arg0_mc8de09f903b2b804.is(BlockTags.FEATURES_CANNOT_REPLACE);
   }

   public LakeFeature(Codec<LakeFeature.Configuration> arg0_mb16c148c9860c009) {
      super(arg0_mb16c148c9860c009);
   }

   public record Configuration(BlockStateProvider fluid, BlockStateProvider barrier) implements FeatureConfiguration {
      public static final Codec<LakeFeature.Configuration> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               BlockStateProvider.CODEC.fieldOf("fluid").forGetter(LakeFeature.Configuration::fluid),
               BlockStateProvider.CODEC.fieldOf("barrier").forGetter(LakeFeature.Configuration::barrier)
            )
            .apply(var0, LakeFeature.Configuration::new)
      );
   }
}

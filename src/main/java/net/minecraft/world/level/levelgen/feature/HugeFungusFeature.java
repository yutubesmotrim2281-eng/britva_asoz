package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class HugeFungusFeature extends Feature<HugeFungusConfiguration> {
   private static final float HUGE_PROBABILITY = 0.06F;

   public HugeFungusFeature(Codec<HugeFungusConfiguration> arg0_m79a16d08c19f89df) {
      super(arg0_m79a16d08c19f89df);
   }

   private void placeHatBlock(
      LevelAccessor arg0_mec841f2466d7c55e,
      RandomSource arg1_mec841f2466d7c55e,
      HugeFungusConfiguration arg2_mec841f2466d7c55e,
      BlockPos.MutableBlockPos arg3_mec841f2466d7c55e,
      float arg4_mec841f2466d7c55e,
      float arg5_mec841f2466d7c55e,
      float arg6_mec841f2466d7c55e
   ) {
      if (arg1_mec841f2466d7c55e.nextFloat() < arg4_mec841f2466d7c55e) {
         this.setBlock(arg0_mec841f2466d7c55e, arg3_mec841f2466d7c55e, arg2_mec841f2466d7c55e.decorState);
      } else if (arg1_mec841f2466d7c55e.nextFloat() < arg5_mec841f2466d7c55e) {
         this.setBlock(arg0_mec841f2466d7c55e, arg3_mec841f2466d7c55e, arg2_mec841f2466d7c55e.hatState);
         if (arg1_mec841f2466d7c55e.nextFloat() < arg6_mec841f2466d7c55e) {
            tryPlaceWeepingVines(arg3_mec841f2466d7c55e, arg0_mec841f2466d7c55e, arg1_mec841f2466d7c55e);
         }
      }
   }

   private static boolean isReplaceable(
      WorldGenLevel arg0_mc3ec835b8d7dde1d, BlockPos arg1_mc3ec835b8d7dde1d, HugeFungusConfiguration arg2_mc3ec835b8d7dde1d, boolean arg3_mc3ec835b8d7dde1d
   ) {
      if (arg0_mc3ec835b8d7dde1d.isStateAtPosition(arg1_mc3ec835b8d7dde1d, BlockBehaviour.BlockStateBase::canBeReplaced)) {
         return true;
      } else {
         return arg3_mc3ec835b8d7dde1d ? arg2_mc3ec835b8d7dde1d.replaceableBlocks.test(arg0_mc3ec835b8d7dde1d, arg1_mc3ec835b8d7dde1d) : false;
      }
   }

   private static void tryPlaceWeepingVines(BlockPos arg0_m505d2ec94d4c1770, LevelAccessor arg1_m505d2ec94d4c1770, RandomSource arg2_m505d2ec94d4c1770) {
      BlockPos.MutableBlockPos local3_1_m505d2ec94d4c1770 = arg0_m505d2ec94d4c1770.mutable().move(Direction.DOWN);
      if (arg1_m505d2ec94d4c1770.isEmptyBlock(local3_1_m505d2ec94d4c1770)) {
         int local4_2_m505d2ec94d4c1770 = Mth.nextInt(arg2_m505d2ec94d4c1770, 1, 5);
         if (arg2_m505d2ec94d4c1770.nextInt(7) == 0) {
            local4_2_m505d2ec94d4c1770 *= 2;
         }

         int local5_4_m505d2ec94d4c1770 = 23;
         int local6_5_m505d2ec94d4c1770 = 25;
         WeepingVinesFeature.placeWeepingVinesColumn(
            arg1_m505d2ec94d4c1770, arg2_m505d2ec94d4c1770, local3_1_m505d2ec94d4c1770, local4_2_m505d2ec94d4c1770, 23, 25
         );
      }
   }

   private void placeHat(
      WorldGenLevel arg0_m22d81f6f59a5688a,
      RandomSource arg1_m22d81f6f59a5688a,
      HugeFungusConfiguration arg2_m22d81f6f59a5688a,
      BlockPos arg3_m22d81f6f59a5688a,
      int arg4_m22d81f6f59a5688a,
      boolean arg5_m22d81f6f59a5688a
   ) {
      BlockPos.MutableBlockPos local7_1_m22d81f6f59a5688a = new BlockPos.MutableBlockPos();
      boolean local8_2_m22d81f6f59a5688a = arg2_m22d81f6f59a5688a.hatState.is(Blocks.NETHER_WART_BLOCK);
      int local9_3_m22d81f6f59a5688a = Math.min(arg1_m22d81f6f59a5688a.nextInt(1 + arg4_m22d81f6f59a5688a / 3) + 5, arg4_m22d81f6f59a5688a);
      int local10_4_m22d81f6f59a5688a = arg4_m22d81f6f59a5688a - local9_3_m22d81f6f59a5688a;

      for (int local11_5_m22d81f6f59a5688a = local10_4_m22d81f6f59a5688a; local11_5_m22d81f6f59a5688a <= arg4_m22d81f6f59a5688a; local11_5_m22d81f6f59a5688a++) {
         int local12_8_m22d81f6f59a5688a = local11_5_m22d81f6f59a5688a < arg4_m22d81f6f59a5688a - arg1_m22d81f6f59a5688a.nextInt(3) ? 2 : 1;
         if (local9_3_m22d81f6f59a5688a > 8 && local11_5_m22d81f6f59a5688a < local10_4_m22d81f6f59a5688a + 4) {
            local12_8_m22d81f6f59a5688a = 3;
         }

         if (arg5_m22d81f6f59a5688a) {
            local12_8_m22d81f6f59a5688a++;
         }

         for (int local13_11_m22d81f6f59a5688a = -local12_8_m22d81f6f59a5688a;
            local13_11_m22d81f6f59a5688a <= local12_8_m22d81f6f59a5688a;
            local13_11_m22d81f6f59a5688a++
         ) {
            for (int local14_12_m22d81f6f59a5688a = -local12_8_m22d81f6f59a5688a;
               local14_12_m22d81f6f59a5688a <= local12_8_m22d81f6f59a5688a;
               local14_12_m22d81f6f59a5688a++
            ) {
               boolean local15_16_m22d81f6f59a5688a = local13_11_m22d81f6f59a5688a == -local12_8_m22d81f6f59a5688a
                  || local13_11_m22d81f6f59a5688a == local12_8_m22d81f6f59a5688a;
               boolean local16_20_m22d81f6f59a5688a = local14_12_m22d81f6f59a5688a == -local12_8_m22d81f6f59a5688a
                  || local14_12_m22d81f6f59a5688a == local12_8_m22d81f6f59a5688a;
               boolean local17_23_m22d81f6f59a5688a = !local15_16_m22d81f6f59a5688a
                  && !local16_20_m22d81f6f59a5688a
                  && local11_5_m22d81f6f59a5688a != arg4_m22d81f6f59a5688a;
               boolean local18_26_m22d81f6f59a5688a = local15_16_m22d81f6f59a5688a && local16_20_m22d81f6f59a5688a;
               boolean local19_29_m22d81f6f59a5688a = local11_5_m22d81f6f59a5688a < local10_4_m22d81f6f59a5688a + 3;
               local7_1_m22d81f6f59a5688a.setWithOffset(
                  arg3_m22d81f6f59a5688a, local13_11_m22d81f6f59a5688a, local11_5_m22d81f6f59a5688a, local14_12_m22d81f6f59a5688a
               );
               if (isReplaceable(arg0_m22d81f6f59a5688a, local7_1_m22d81f6f59a5688a, arg2_m22d81f6f59a5688a, false)) {
                  if (arg2_m22d81f6f59a5688a.planted && !arg0_m22d81f6f59a5688a.getBlockState(local7_1_m22d81f6f59a5688a.below()).isAir()) {
                     arg0_m22d81f6f59a5688a.destroyBlock(local7_1_m22d81f6f59a5688a, true);
                  }

                  if (local19_29_m22d81f6f59a5688a) {
                     if (!local17_23_m22d81f6f59a5688a) {
                        this.placeHatDropBlock(
                           arg0_m22d81f6f59a5688a,
                           arg1_m22d81f6f59a5688a,
                           local7_1_m22d81f6f59a5688a,
                           arg2_m22d81f6f59a5688a.hatState,
                           local8_2_m22d81f6f59a5688a
                        );
                     }
                  } else if (local17_23_m22d81f6f59a5688a) {
                     this.placeHatBlock(
                        arg0_m22d81f6f59a5688a,
                        arg1_m22d81f6f59a5688a,
                        arg2_m22d81f6f59a5688a,
                        local7_1_m22d81f6f59a5688a,
                        0.1F,
                        0.2F,
                        local8_2_m22d81f6f59a5688a ? 0.1F : 0.0F
                     );
                  } else if (local18_26_m22d81f6f59a5688a) {
                     this.placeHatBlock(
                        arg0_m22d81f6f59a5688a,
                        arg1_m22d81f6f59a5688a,
                        arg2_m22d81f6f59a5688a,
                        local7_1_m22d81f6f59a5688a,
                        0.01F,
                        0.7F,
                        local8_2_m22d81f6f59a5688a ? 0.083F : 0.0F
                     );
                  } else {
                     this.placeHatBlock(
                        arg0_m22d81f6f59a5688a,
                        arg1_m22d81f6f59a5688a,
                        arg2_m22d81f6f59a5688a,
                        local7_1_m22d81f6f59a5688a,
                        5.0E-4F,
                        0.98F,
                        local8_2_m22d81f6f59a5688a ? 0.07F : 0.0F
                     );
                  }
               }
            }
         }
      }
   }

   private void placeStem(
      WorldGenLevel arg0_mb40bf247a5c276b3,
      RandomSource arg1_mb40bf247a5c276b3,
      HugeFungusConfiguration arg2_mb40bf247a5c276b3,
      BlockPos arg3_mb40bf247a5c276b3,
      int arg4_mb40bf247a5c276b3,
      boolean arg5_mb40bf247a5c276b3
   ) {
      BlockPos.MutableBlockPos local7_1_mb40bf247a5c276b3 = new BlockPos.MutableBlockPos();
      BlockState local8_2_mb40bf247a5c276b3 = arg2_mb40bf247a5c276b3.stemState;
      int local9_5_mb40bf247a5c276b3 = arg5_mb40bf247a5c276b3 ? 1 : 0;

      for (int local10_6_mb40bf247a5c276b3 = -local9_5_mb40bf247a5c276b3;
         local10_6_mb40bf247a5c276b3 <= local9_5_mb40bf247a5c276b3;
         local10_6_mb40bf247a5c276b3++
      ) {
         for (int local11_7_mb40bf247a5c276b3 = -local9_5_mb40bf247a5c276b3;
            local11_7_mb40bf247a5c276b3 <= local9_5_mb40bf247a5c276b3;
            local11_7_mb40bf247a5c276b3++
         ) {
            boolean local12_10_mb40bf247a5c276b3 = arg5_mb40bf247a5c276b3
               && Mth.abs(local10_6_mb40bf247a5c276b3) == local9_5_mb40bf247a5c276b3
               && Mth.abs(local11_7_mb40bf247a5c276b3) == local9_5_mb40bf247a5c276b3;

            for (int local13_11_mb40bf247a5c276b3 = 0; local13_11_mb40bf247a5c276b3 < arg4_mb40bf247a5c276b3; local13_11_mb40bf247a5c276b3++) {
               local7_1_mb40bf247a5c276b3.setWithOffset(
                  arg3_mb40bf247a5c276b3, local10_6_mb40bf247a5c276b3, local13_11_mb40bf247a5c276b3, local11_7_mb40bf247a5c276b3
               );
               if (isReplaceable(arg0_mb40bf247a5c276b3, local7_1_mb40bf247a5c276b3, arg2_mb40bf247a5c276b3, true)) {
                  if (arg2_mb40bf247a5c276b3.planted) {
                     if (!arg0_mb40bf247a5c276b3.getBlockState(local7_1_mb40bf247a5c276b3.below()).isAir()) {
                        arg0_mb40bf247a5c276b3.destroyBlock(local7_1_mb40bf247a5c276b3, true);
                     }

                     arg0_mb40bf247a5c276b3.setBlock(local7_1_mb40bf247a5c276b3, local8_2_mb40bf247a5c276b3, 3);
                  } else if (local12_10_mb40bf247a5c276b3) {
                     if (arg1_mb40bf247a5c276b3.nextFloat() < 0.1F) {
                        this.setBlock(arg0_mb40bf247a5c276b3, local7_1_mb40bf247a5c276b3, local8_2_mb40bf247a5c276b3);
                     }
                  } else {
                     this.setBlock(arg0_mb40bf247a5c276b3, local7_1_mb40bf247a5c276b3, local8_2_mb40bf247a5c276b3);
                  }
               }
            }
         }
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<HugeFungusConfiguration> arg0_mfb8a21ff38313503) {
      WorldGenLevel local2_1_mfb8a21ff38313503 = arg0_mfb8a21ff38313503.level();
      BlockPos local3_2_mfb8a21ff38313503 = arg0_mfb8a21ff38313503.origin();
      RandomSource local4_3_mfb8a21ff38313503 = arg0_mfb8a21ff38313503.random();
      ChunkGenerator local5_4_mfb8a21ff38313503 = arg0_mfb8a21ff38313503.chunkGenerator();
      HugeFungusConfiguration local6_5_mfb8a21ff38313503 = arg0_mfb8a21ff38313503.config();
      Block local7_6_mfb8a21ff38313503 = local6_5_mfb8a21ff38313503.validBaseState.getBlock();
      BlockPos local8_7_mfb8a21ff38313503 = null;
      BlockState local9_8_mfb8a21ff38313503 = local2_1_mfb8a21ff38313503.getBlockState(local3_2_mfb8a21ff38313503.below());
      if (local9_8_mfb8a21ff38313503.is(local7_6_mfb8a21ff38313503)) {
         local8_7_mfb8a21ff38313503 = local3_2_mfb8a21ff38313503;
      }

      if (local8_7_mfb8a21ff38313503 == null) {
         return false;
      }

      int local10_11_mfb8a21ff38313503 = Mth.nextInt(local4_3_mfb8a21ff38313503, 4, 13);
      if (local4_3_mfb8a21ff38313503.nextInt(12) == 0) {
         local10_11_mfb8a21ff38313503 *= 2;
      }

      if (!local6_5_mfb8a21ff38313503.planted) {
         int local11_13_mfb8a21ff38313503 = local5_4_mfb8a21ff38313503.getGenDepth();
         if (local8_7_mfb8a21ff38313503.getY() + local10_11_mfb8a21ff38313503 + 1 >= local11_13_mfb8a21ff38313503) {
            return false;
         }
      }

      boolean local11_17_mfb8a21ff38313503 = !local6_5_mfb8a21ff38313503.planted && local4_3_mfb8a21ff38313503.nextFloat() < 0.06F;
      local2_1_mfb8a21ff38313503.setBlock(local3_2_mfb8a21ff38313503, Blocks.AIR.defaultBlockState(), 4);
      this.placeStem(
         local2_1_mfb8a21ff38313503,
         local4_3_mfb8a21ff38313503,
         local6_5_mfb8a21ff38313503,
         local8_7_mfb8a21ff38313503,
         local10_11_mfb8a21ff38313503,
         local11_17_mfb8a21ff38313503
      );
      this.placeHat(
         local2_1_mfb8a21ff38313503,
         local4_3_mfb8a21ff38313503,
         local6_5_mfb8a21ff38313503,
         local8_7_mfb8a21ff38313503,
         local10_11_mfb8a21ff38313503,
         local11_17_mfb8a21ff38313503
      );
      return true;
   }

   private void placeHatDropBlock(
      LevelAccessor arg0_mb916814ac439236f,
      RandomSource arg1_mb916814ac439236f,
      BlockPos arg2_mb916814ac439236f,
      BlockState arg3_mb916814ac439236f,
      boolean arg4_mb916814ac439236f
   ) {
      if (arg0_mb916814ac439236f.getBlockState(arg2_mb916814ac439236f.below()).is(arg3_mb916814ac439236f.getBlock())) {
         this.setBlock(arg0_mb916814ac439236f, arg2_mb916814ac439236f, arg3_mb916814ac439236f);
      } else if (arg1_mb916814ac439236f.nextFloat() < 0.15) {
         this.setBlock(arg0_mb916814ac439236f, arg2_mb916814ac439236f, arg3_mb916814ac439236f);
         if (arg4_mb916814ac439236f && arg1_mb916814ac439236f.nextInt(11) == 0) {
            tryPlaceWeepingVines(arg2_mb916814ac439236f, arg0_mb916814ac439236f, arg1_mb916814ac439236f);
         }
      }
   }
}

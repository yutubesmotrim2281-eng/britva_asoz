package net.minecraft.world.level.levelgen.feature;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.ColumnFeatureConfiguration;

public class BasaltColumnsFeature extends Feature<ColumnFeatureConfiguration> {
   private static final ImmutableList<Block> CANNOT_PLACE_ON = ImmutableList.of(
      Blocks.LAVA,
      Blocks.BEDROCK,
      Blocks.MAGMA_BLOCK,
      Blocks.SOUL_SAND,
      Blocks.NETHER_BRICKS,
      Blocks.NETHER_BRICK_FENCE,
      Blocks.NETHER_BRICK_STAIRS,
      Blocks.NETHER_WART,
      Blocks.CHEST,
      Blocks.SPAWNER
   );
   private static final int CLUSTERED_REACH = 5;
   private static final int CLUSTERED_SIZE = 50;
   private static final int UNCLUSTERED_REACH = 8;
   private static final int UNCLUSTERED_SIZE = 15;

   private static boolean canPlaceAt(LevelAccessor arg0_mce41df38225f26a2, int arg1_mce41df38225f26a2, BlockPos.MutableBlockPos arg2_mce41df38225f26a2) {
      if (!isAirOrLavaOcean(arg0_mce41df38225f26a2, arg1_mce41df38225f26a2, arg2_mce41df38225f26a2)) {
         return false;
      }

      BlockState local3_2_mce41df38225f26a2 = arg0_mce41df38225f26a2.getBlockState(arg2_mce41df38225f26a2.move(Direction.DOWN));
      arg2_mce41df38225f26a2.move(Direction.UP);
      return !local3_2_mce41df38225f26a2.isAir() && !CANNOT_PLACE_ON.contains(local3_2_mce41df38225f26a2.getBlock());
   }

   public BasaltColumnsFeature(Codec<ColumnFeatureConfiguration> arg0_mfdcf13c67a540fc8) {
      super(arg0_mfdcf13c67a540fc8);
   }

   private boolean placeColumn(
      LevelAccessor arg0_m9ef2d3581d4d2271, int arg1_m9ef2d3581d4d2271, BlockPos arg2_m9ef2d3581d4d2271, int arg3_m9ef2d3581d4d2271, int arg4_m9ef2d3581d4d2271
   ) {
      boolean local6_1_m9ef2d3581d4d2271 = false;

      for (BlockPos local8_3_m9ef2d3581d4d2271 : BlockPos.betweenClosed(
         arg2_m9ef2d3581d4d2271.getX() - arg4_m9ef2d3581d4d2271,
         arg2_m9ef2d3581d4d2271.getY(),
         arg2_m9ef2d3581d4d2271.getZ() - arg4_m9ef2d3581d4d2271,
         arg2_m9ef2d3581d4d2271.getX() + arg4_m9ef2d3581d4d2271,
         arg2_m9ef2d3581d4d2271.getY(),
         arg2_m9ef2d3581d4d2271.getZ() + arg4_m9ef2d3581d4d2271
      )) {
         int local9_4_m9ef2d3581d4d2271 = local8_3_m9ef2d3581d4d2271.distManhattan(arg2_m9ef2d3581d4d2271);
         BlockPos local10_7_m9ef2d3581d4d2271 = isAirOrLavaOcean(arg0_m9ef2d3581d4d2271, arg1_m9ef2d3581d4d2271, local8_3_m9ef2d3581d4d2271)
            ? findSurface(arg0_m9ef2d3581d4d2271, arg1_m9ef2d3581d4d2271, local8_3_m9ef2d3581d4d2271.mutable(), local9_4_m9ef2d3581d4d2271)
            : findAir(arg0_m9ef2d3581d4d2271, local8_3_m9ef2d3581d4d2271.mutable(), local9_4_m9ef2d3581d4d2271);
         if (local10_7_m9ef2d3581d4d2271 != null) {
            int local11_8_m9ef2d3581d4d2271 = arg3_m9ef2d3581d4d2271 - local9_4_m9ef2d3581d4d2271 / 2;
            BlockPos.MutableBlockPos local12_9_m9ef2d3581d4d2271 = local10_7_m9ef2d3581d4d2271.mutable();

            while (local11_8_m9ef2d3581d4d2271 >= 0) {
               if (isAirOrLavaOcean(arg0_m9ef2d3581d4d2271, arg1_m9ef2d3581d4d2271, local12_9_m9ef2d3581d4d2271)) {
                  this.setBlock(arg0_m9ef2d3581d4d2271, local12_9_m9ef2d3581d4d2271, Blocks.BASALT.defaultBlockState());
                  local12_9_m9ef2d3581d4d2271.move(Direction.UP);
                  local6_1_m9ef2d3581d4d2271 = true;
               } else {
                  if (!arg0_m9ef2d3581d4d2271.getBlockState(local12_9_m9ef2d3581d4d2271).is(Blocks.BASALT)) {
                     break;
                  }

                  local12_9_m9ef2d3581d4d2271.move(Direction.UP);
               }

               local11_8_m9ef2d3581d4d2271--;
            }
         }
      }

      return local6_1_m9ef2d3581d4d2271;
   }

   @Nullable
   private static BlockPos findSurface(
      LevelAccessor arg0_m60f7739b80d47f05, int arg1_m60f7739b80d47f05, BlockPos.MutableBlockPos arg2_m60f7739b80d47f05, int arg3_m60f7739b80d47f05
   ) {
      while (arg2_m60f7739b80d47f05.getY() > arg0_m60f7739b80d47f05.getMinY() + 1 && arg3_m60f7739b80d47f05 > 0) {
         arg3_m60f7739b80d47f05--;
         if (canPlaceAt(arg0_m60f7739b80d47f05, arg1_m60f7739b80d47f05, arg2_m60f7739b80d47f05)) {
            return arg2_m60f7739b80d47f05;
         }

         arg2_m60f7739b80d47f05.move(Direction.DOWN);
      }

      return null;
   }

   private static boolean isAirOrLavaOcean(LevelAccessor arg0_m61698112f8442ae2, int arg1_m61698112f8442ae2, BlockPos arg2_m61698112f8442ae2) {
      BlockState local3_1_m61698112f8442ae2 = arg0_m61698112f8442ae2.getBlockState(arg2_m61698112f8442ae2);
      return local3_1_m61698112f8442ae2.isAir() || local3_1_m61698112f8442ae2.is(Blocks.LAVA) && arg2_m61698112f8442ae2.getY() <= arg1_m61698112f8442ae2;
   }

   @Override
   public boolean place(FeaturePlaceContext<ColumnFeatureConfiguration> arg0_m89e18319bac92e35) {
      int local2_1_m89e18319bac92e35 = arg0_m89e18319bac92e35.chunkGenerator().getSeaLevel();
      BlockPos local3_2_m89e18319bac92e35 = arg0_m89e18319bac92e35.origin();
      WorldGenLevel local4_3_m89e18319bac92e35 = arg0_m89e18319bac92e35.level();
      RandomSource local5_4_m89e18319bac92e35 = arg0_m89e18319bac92e35.random();
      ColumnFeatureConfiguration local6_5_m89e18319bac92e35 = arg0_m89e18319bac92e35.config();
      if (!canPlaceAt(local4_3_m89e18319bac92e35, local2_1_m89e18319bac92e35, local3_2_m89e18319bac92e35.mutable())) {
         return false;
      }

      int local7_7_m89e18319bac92e35 = local6_5_m89e18319bac92e35.height().sample(local5_4_m89e18319bac92e35);
      boolean local8_10_m89e18319bac92e35 = local5_4_m89e18319bac92e35.nextFloat() < 0.9F;
      int local9_13_m89e18319bac92e35 = Math.min(local7_7_m89e18319bac92e35, local8_10_m89e18319bac92e35 ? 5 : 8);
      int local10_16_m89e18319bac92e35 = local8_10_m89e18319bac92e35 ? 50 : 15;
      boolean local11_17_m89e18319bac92e35 = false;

      for (BlockPos local13_19_m89e18319bac92e35 : BlockPos.randomBetweenClosed(
         local5_4_m89e18319bac92e35,
         local10_16_m89e18319bac92e35,
         local3_2_m89e18319bac92e35.getX() - local9_13_m89e18319bac92e35,
         local3_2_m89e18319bac92e35.getY(),
         local3_2_m89e18319bac92e35.getZ() - local9_13_m89e18319bac92e35,
         local3_2_m89e18319bac92e35.getX() + local9_13_m89e18319bac92e35,
         local3_2_m89e18319bac92e35.getY(),
         local3_2_m89e18319bac92e35.getZ() + local9_13_m89e18319bac92e35
      )) {
         int local14_20_m89e18319bac92e35 = local7_7_m89e18319bac92e35 - local13_19_m89e18319bac92e35.distManhattan(local3_2_m89e18319bac92e35);
         if (local14_20_m89e18319bac92e35 >= 0) {
            local11_17_m89e18319bac92e35 |= this.placeColumn(
               local4_3_m89e18319bac92e35,
               local2_1_m89e18319bac92e35,
               local13_19_m89e18319bac92e35,
               local14_20_m89e18319bac92e35,
               local6_5_m89e18319bac92e35.reach().sample(local5_4_m89e18319bac92e35)
            );
         }
      }

      return local11_17_m89e18319bac92e35;
   }

   @Nullable
   private static BlockPos findAir(LevelAccessor arg0_mc0aa065908668a39, BlockPos.MutableBlockPos arg1_mc0aa065908668a39, int arg2_mc0aa065908668a39) {
      while (arg1_mc0aa065908668a39.getY() <= arg0_mc0aa065908668a39.getMaxY() && arg2_mc0aa065908668a39 > 0) {
         arg2_mc0aa065908668a39--;
         BlockState local3_1_mc0aa065908668a39 = arg0_mc0aa065908668a39.getBlockState(arg1_mc0aa065908668a39);
         if (CANNOT_PLACE_ON.contains(local3_1_mc0aa065908668a39.getBlock())) {
            return null;
         }

         if (local3_1_mc0aa065908668a39.isAir()) {
            return arg1_mc0aa065908668a39;
         }

         arg1_mc0aa065908668a39.move(Direction.UP);
      }

      return null;
   }
}

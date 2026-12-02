package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class DesertWellFeature extends Feature<NoneFeatureConfiguration> {
   private static final BlockStatePredicate IS_SAND = BlockStatePredicate.forBlock(Blocks.SAND);
   private final BlockState sand = Blocks.SAND.defaultBlockState();
   private final BlockState sandSlab = Blocks.SANDSTONE_SLAB.defaultBlockState();
   private final BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();
   private final BlockState water = Blocks.WATER.defaultBlockState();

   private static void placeSusSand(WorldGenLevel arg0_m0002a733543b1f3f, BlockPos arg1_m0002a733543b1f3f) {
      arg0_m0002a733543b1f3f.setBlock(arg1_m0002a733543b1f3f, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 3);
      arg0_m0002a733543b1f3f.getBlockEntity(arg1_m0002a733543b1f3f, BlockEntityType.BRUSHABLE_BLOCK)
         .ifPresent(arg1_m1ea3e408caef1134 -> arg1_m1ea3e408caef1134.setLootTable(BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY, arg1_m0002a733543b1f3f.asLong()));
   }

   public DesertWellFeature(Codec<NoneFeatureConfiguration> arg0_m54e1381ee49fdde1) {
      super(arg0_m54e1381ee49fdde1);
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_mba0615d1f9688945) {
      WorldGenLevel local2_1_mba0615d1f9688945 = arg0_mba0615d1f9688945.level();
      BlockPos local3_2_mba0615d1f9688945 = arg0_mba0615d1f9688945.origin();
      local3_2_mba0615d1f9688945 = local3_2_mba0615d1f9688945.above();

      while (
         local2_1_mba0615d1f9688945.isEmptyBlock(local3_2_mba0615d1f9688945) && local3_2_mba0615d1f9688945.getY() > local2_1_mba0615d1f9688945.getMinY() + 2
      ) {
         local3_2_mba0615d1f9688945 = local3_2_mba0615d1f9688945.below();
      }

      if (!IS_SAND.test(local2_1_mba0615d1f9688945.getBlockState(local3_2_mba0615d1f9688945))) {
         return false;
      }

      for (int local4_6_mba0615d1f9688945 = -2; local4_6_mba0615d1f9688945 <= 2; local4_6_mba0615d1f9688945++) {
         for (int local5_7_mba0615d1f9688945 = -2; local5_7_mba0615d1f9688945 <= 2; local5_7_mba0615d1f9688945++) {
            if (local2_1_mba0615d1f9688945.isEmptyBlock(local3_2_mba0615d1f9688945.offset(local4_6_mba0615d1f9688945, -1, local5_7_mba0615d1f9688945))
               && local2_1_mba0615d1f9688945.isEmptyBlock(local3_2_mba0615d1f9688945.offset(local4_6_mba0615d1f9688945, -2, local5_7_mba0615d1f9688945))) {
               return false;
            }
         }
      }

      for (int local4_11_mba0615d1f9688945 = -2; local4_11_mba0615d1f9688945 <= 0; local4_11_mba0615d1f9688945++) {
         for (int local5_12_mba0615d1f9688945 = -2; local5_12_mba0615d1f9688945 <= 2; local5_12_mba0615d1f9688945++) {
            for (int local6_13_mba0615d1f9688945 = -2; local6_13_mba0615d1f9688945 <= 2; local6_13_mba0615d1f9688945++) {
               local2_1_mba0615d1f9688945.setBlock(
                  local3_2_mba0615d1f9688945.offset(local5_12_mba0615d1f9688945, local4_11_mba0615d1f9688945, local6_13_mba0615d1f9688945), this.sandstone, 2
               );
            }
         }
      }

      local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945, this.water, 2);

      for (Direction local5_18_mba0615d1f9688945 : Direction.Plane.HORIZONTAL) {
         local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.relative(local5_18_mba0615d1f9688945), this.water, 2);
      }

      BlockPos local4_21_mba0615d1f9688945 = local3_2_mba0615d1f9688945.below();
      local2_1_mba0615d1f9688945.setBlock(local4_21_mba0615d1f9688945, this.sand, 2);

      for (Direction local6_23_mba0615d1f9688945 : Direction.Plane.HORIZONTAL) {
         local2_1_mba0615d1f9688945.setBlock(local4_21_mba0615d1f9688945.relative(local6_23_mba0615d1f9688945), this.sand, 2);
      }

      for (int local5_26_mba0615d1f9688945 = -2; local5_26_mba0615d1f9688945 <= 2; local5_26_mba0615d1f9688945++) {
         for (int local6_27_mba0615d1f9688945 = -2; local6_27_mba0615d1f9688945 <= 2; local6_27_mba0615d1f9688945++) {
            if (local5_26_mba0615d1f9688945 == -2 || local5_26_mba0615d1f9688945 == 2 || local6_27_mba0615d1f9688945 == -2 || local6_27_mba0615d1f9688945 == 2) {
               local2_1_mba0615d1f9688945.setBlock(
                  local3_2_mba0615d1f9688945.offset(local5_26_mba0615d1f9688945, 1, local6_27_mba0615d1f9688945), this.sandstone, 2
               );
            }
         }
      }

      local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(2, 1, 0), this.sandSlab, 2);
      local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(-2, 1, 0), this.sandSlab, 2);
      local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(0, 1, 2), this.sandSlab, 2);
      local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(0, 1, -2), this.sandSlab, 2);

      for (int local5_32_mba0615d1f9688945 = -1; local5_32_mba0615d1f9688945 <= 1; local5_32_mba0615d1f9688945++) {
         for (int local6_33_mba0615d1f9688945 = -1; local6_33_mba0615d1f9688945 <= 1; local6_33_mba0615d1f9688945++) {
            if (local5_32_mba0615d1f9688945 == 0 && local6_33_mba0615d1f9688945 == 0) {
               local2_1_mba0615d1f9688945.setBlock(
                  local3_2_mba0615d1f9688945.offset(local5_32_mba0615d1f9688945, 4, local6_33_mba0615d1f9688945), this.sandstone, 2
               );
            } else {
               local2_1_mba0615d1f9688945.setBlock(
                  local3_2_mba0615d1f9688945.offset(local5_32_mba0615d1f9688945, 4, local6_33_mba0615d1f9688945), this.sandSlab, 2
               );
            }
         }
      }

      for (int local5_38_mba0615d1f9688945 = 1; local5_38_mba0615d1f9688945 <= 3; local5_38_mba0615d1f9688945++) {
         local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(-1, local5_38_mba0615d1f9688945, -1), this.sandstone, 2);
         local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(-1, local5_38_mba0615d1f9688945, 1), this.sandstone, 2);
         local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(1, local5_38_mba0615d1f9688945, -1), this.sandstone, 2);
         local2_1_mba0615d1f9688945.setBlock(local3_2_mba0615d1f9688945.offset(1, local5_38_mba0615d1f9688945, 1), this.sandstone, 2);
      }

      List<BlockPos> local5_40_mba0615d1f9688945 = List.of(
         local3_2_mba0615d1f9688945,
         local3_2_mba0615d1f9688945.east(),
         local3_2_mba0615d1f9688945.south(),
         local3_2_mba0615d1f9688945.west(),
         local3_2_mba0615d1f9688945.north()
      );
      RandomSource local6_41_mba0615d1f9688945 = arg0_mba0615d1f9688945.random();
      placeSusSand(local2_1_mba0615d1f9688945, Util.getRandom(local5_40_mba0615d1f9688945, local6_41_mba0615d1f9688945).below(1));
      placeSusSand(local2_1_mba0615d1f9688945, Util.getRandom(local5_40_mba0615d1f9688945, local6_41_mba0615d1f9688945).below(2));
      return true;
   }
}

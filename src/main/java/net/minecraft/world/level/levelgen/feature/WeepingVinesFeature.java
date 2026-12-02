package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class WeepingVinesFeature extends Feature<NoneFeatureConfiguration> {
   private static final Direction[] DIRECTIONS = Direction.values();

   public WeepingVinesFeature(Codec<NoneFeatureConfiguration> arg0_m7c614f4a54db66d8) {
      super(arg0_m7c614f4a54db66d8);
   }

   private void placeRoofNetherWart(LevelAccessor arg0_m19192498832d81b6, RandomSource arg1_m19192498832d81b6, BlockPos arg2_m19192498832d81b6) {
      arg0_m19192498832d81b6.setBlock(arg2_m19192498832d81b6, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2);
      BlockPos.MutableBlockPos local4_1_m19192498832d81b6 = new BlockPos.MutableBlockPos();
      BlockPos.MutableBlockPos local5_2_m19192498832d81b6 = new BlockPos.MutableBlockPos();

      for (int local6_3_m19192498832d81b6 = 0; local6_3_m19192498832d81b6 < 200; local6_3_m19192498832d81b6++) {
         local4_1_m19192498832d81b6.setWithOffset(
            arg2_m19192498832d81b6,
            arg1_m19192498832d81b6.nextInt(6) - arg1_m19192498832d81b6.nextInt(6),
            arg1_m19192498832d81b6.nextInt(2) - arg1_m19192498832d81b6.nextInt(5),
            arg1_m19192498832d81b6.nextInt(6) - arg1_m19192498832d81b6.nextInt(6)
         );
         if (arg0_m19192498832d81b6.isEmptyBlock(local4_1_m19192498832d81b6)) {
            int local7_4_m19192498832d81b6 = 0;

            for (Direction local11_6_m19192498832d81b6 : DIRECTIONS) {
               BlockState local12_7_m19192498832d81b6 = arg0_m19192498832d81b6.getBlockState(
                  local5_2_m19192498832d81b6.setWithOffset(local4_1_m19192498832d81b6, local11_6_m19192498832d81b6)
               );
               if (local12_7_m19192498832d81b6.is(Blocks.NETHERRACK) || local12_7_m19192498832d81b6.is(Blocks.NETHER_WART_BLOCK)) {
                  local7_4_m19192498832d81b6++;
               }

               if (local7_4_m19192498832d81b6 > 1) {
                  break;
               }
            }

            if (local7_4_m19192498832d81b6 == 1) {
               arg0_m19192498832d81b6.setBlock(local4_1_m19192498832d81b6, Blocks.NETHER_WART_BLOCK.defaultBlockState(), 2);
            }
         }
      }
   }

   private void placeRoofWeepingVines(LevelAccessor arg0_m332d081e377df0e1, RandomSource arg1_m332d081e377df0e1, BlockPos arg2_m332d081e377df0e1) {
      BlockPos.MutableBlockPos local4_1_m332d081e377df0e1 = new BlockPos.MutableBlockPos();

      for (int local5_2_m332d081e377df0e1 = 0; local5_2_m332d081e377df0e1 < 100; local5_2_m332d081e377df0e1++) {
         local4_1_m332d081e377df0e1.setWithOffset(
            arg2_m332d081e377df0e1,
            arg1_m332d081e377df0e1.nextInt(8) - arg1_m332d081e377df0e1.nextInt(8),
            arg1_m332d081e377df0e1.nextInt(2) - arg1_m332d081e377df0e1.nextInt(7),
            arg1_m332d081e377df0e1.nextInt(8) - arg1_m332d081e377df0e1.nextInt(8)
         );
         if (arg0_m332d081e377df0e1.isEmptyBlock(local4_1_m332d081e377df0e1)) {
            BlockState local6_3_m332d081e377df0e1 = arg0_m332d081e377df0e1.getBlockState(local4_1_m332d081e377df0e1.above());
            if (local6_3_m332d081e377df0e1.is(Blocks.NETHERRACK) || local6_3_m332d081e377df0e1.is(Blocks.NETHER_WART_BLOCK)) {
               int local7_5_m332d081e377df0e1 = Mth.nextInt(arg1_m332d081e377df0e1, 1, 8);
               if (arg1_m332d081e377df0e1.nextInt(6) == 0) {
                  local7_5_m332d081e377df0e1 *= 2;
               }

               if (arg1_m332d081e377df0e1.nextInt(5) == 0) {
                  local7_5_m332d081e377df0e1 = 1;
               }

               int local8_8_m332d081e377df0e1 = 17;
               int local9_9_m332d081e377df0e1 = 25;
               placeWeepingVinesColumn(arg0_m332d081e377df0e1, arg1_m332d081e377df0e1, local4_1_m332d081e377df0e1, local7_5_m332d081e377df0e1, 17, 25);
            }
         }
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> arg0_ma814c56bc7ef351e) {
      WorldGenLevel local2_1_ma814c56bc7ef351e = arg0_ma814c56bc7ef351e.level();
      BlockPos local3_2_ma814c56bc7ef351e = arg0_ma814c56bc7ef351e.origin();
      RandomSource local4_3_ma814c56bc7ef351e = arg0_ma814c56bc7ef351e.random();
      if (!local2_1_ma814c56bc7ef351e.isEmptyBlock(local3_2_ma814c56bc7ef351e)) {
         return false;
      }

      BlockState local5_5_ma814c56bc7ef351e = local2_1_ma814c56bc7ef351e.getBlockState(local3_2_ma814c56bc7ef351e.above());
      if (!local5_5_ma814c56bc7ef351e.is(Blocks.NETHERRACK) && !local5_5_ma814c56bc7ef351e.is(Blocks.NETHER_WART_BLOCK)) {
         return false;
      }

      this.placeRoofNetherWart(local2_1_ma814c56bc7ef351e, local4_3_ma814c56bc7ef351e, local3_2_ma814c56bc7ef351e);
      this.placeRoofWeepingVines(local2_1_ma814c56bc7ef351e, local4_3_ma814c56bc7ef351e, local3_2_ma814c56bc7ef351e);
      return true;
   }

   public static void placeWeepingVinesColumn(
      LevelAccessor arg0_md59278fb2950111c,
      RandomSource arg1_md59278fb2950111c,
      BlockPos.MutableBlockPos arg2_md59278fb2950111c,
      int arg3_md59278fb2950111c,
      int arg4_md59278fb2950111c,
      int arg5_md59278fb2950111c
   ) {
      for (int local6_1_md59278fb2950111c = 0; local6_1_md59278fb2950111c <= arg3_md59278fb2950111c; local6_1_md59278fb2950111c++) {
         if (arg0_md59278fb2950111c.isEmptyBlock(arg2_md59278fb2950111c)) {
            if (local6_1_md59278fb2950111c == arg3_md59278fb2950111c || !arg0_md59278fb2950111c.isEmptyBlock(arg2_md59278fb2950111c.below())) {
               arg0_md59278fb2950111c.setBlock(
                  arg2_md59278fb2950111c,
                  Blocks.WEEPING_VINES
                     .defaultBlockState()
                     .setValue(GrowingPlantHeadBlock.AGE, Mth.nextInt(arg1_md59278fb2950111c, arg4_md59278fb2950111c, arg5_md59278fb2950111c)),
                  2
               );
               break;
            }

            arg0_md59278fb2950111c.setBlock(arg2_md59278fb2950111c, Blocks.WEEPING_VINES_PLANT.defaultBlockState(), 2);
         }

         arg2_md59278fb2950111c.move(Direction.DOWN);
      }
   }
}

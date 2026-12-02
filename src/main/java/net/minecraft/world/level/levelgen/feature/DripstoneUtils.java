package net.minecraft.world.level.levelgen.feature;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;

public class DripstoneUtils {
   public static boolean isDripstoneBase(BlockState arg0_m1e06367ffef00f12) {
      return arg0_m1e06367ffef00f12.is(Blocks.DRIPSTONE_BLOCK) || arg0_m1e06367ffef00f12.is(BlockTags.DRIPSTONE_REPLACEABLE);
   }

   private static BlockState createPointedDripstone(Direction arg0_mc613743a88727560, DripstoneThickness arg1_mc613743a88727560) {
      return Blocks.POINTED_DRIPSTONE
         .defaultBlockState()
         .setValue(PointedDripstoneBlock.TIP_DIRECTION, arg0_mc613743a88727560)
         .setValue(PointedDripstoneBlock.THICKNESS, arg1_mc613743a88727560);
   }

   protected static boolean isCircleMostlyEmbeddedInStone(WorldGenLevel arg0_m96f55eb0cccae666, BlockPos arg1_m96f55eb0cccae666, int arg2_m96f55eb0cccae666) {
      if (isEmptyOrWaterOrLava(arg0_m96f55eb0cccae666, arg1_m96f55eb0cccae666)) {
         return false;
      }

      float local3_2_m96f55eb0cccae666 = 6.0F;
      float local4_3_m96f55eb0cccae666 = 6.0F / arg2_m96f55eb0cccae666;

      for (float local5_4_m96f55eb0cccae666 = 0.0F;
         local5_4_m96f55eb0cccae666 < (float) (Math.PI * 2);
         local5_4_m96f55eb0cccae666 += local4_3_m96f55eb0cccae666
      ) {
         int local6_5_m96f55eb0cccae666 = (int)(Mth.cos(local5_4_m96f55eb0cccae666) * arg2_m96f55eb0cccae666);
         int local7_6_m96f55eb0cccae666 = (int)(Mth.sin(local5_4_m96f55eb0cccae666) * arg2_m96f55eb0cccae666);
         if (isEmptyOrWaterOrLava(arg0_m96f55eb0cccae666, arg1_m96f55eb0cccae666.offset(local6_5_m96f55eb0cccae666, 0, local7_6_m96f55eb0cccae666))) {
            return false;
         }
      }

      return true;
   }

   protected static void growPointedDripstone(
      LevelAccessor arg0_m1b3c921dcb0a7489,
      BlockPos arg1_m1b3c921dcb0a7489,
      Direction arg2_m1b3c921dcb0a7489,
      int arg3_m1b3c921dcb0a7489,
      boolean arg4_m1b3c921dcb0a7489
   ) {
      if (isDripstoneBase(arg0_m1b3c921dcb0a7489.getBlockState(arg1_m1b3c921dcb0a7489.relative(arg2_m1b3c921dcb0a7489.getOpposite())))) {
         BlockPos.MutableBlockPos local5_1_m1b3c921dcb0a7489 = arg1_m1b3c921dcb0a7489.mutable();
         buildBaseToTipColumn(
            arg2_m1b3c921dcb0a7489,
            arg3_m1b3c921dcb0a7489,
            arg4_m1b3c921dcb0a7489,
            arg3_mc9bfdc04b76bdcd7 -> {
               if (arg3_mc9bfdc04b76bdcd7.is(Blocks.POINTED_DRIPSTONE)) {
                  arg3_mc9bfdc04b76bdcd7 = arg3_mc9bfdc04b76bdcd7.setValue(
                     PointedDripstoneBlock.WATERLOGGED, arg0_m1b3c921dcb0a7489.isWaterAt(local5_1_m1b3c921dcb0a7489)
                  );
               }

               arg0_m1b3c921dcb0a7489.setBlock(local5_1_m1b3c921dcb0a7489, arg3_mc9bfdc04b76bdcd7, 2);
               local5_1_m1b3c921dcb0a7489.move(arg2_m1b3c921dcb0a7489);
            }
         );
      }
   }

   public static boolean isEmptyOrWater(BlockState arg0_mbefc2e393e046dfa) {
      return arg0_mbefc2e393e046dfa.isAir() || arg0_mbefc2e393e046dfa.is(Blocks.WATER);
   }

   protected static boolean isEmptyOrWaterOrLava(LevelAccessor arg0_m24e43c68ea8fc966, BlockPos arg1_m24e43c68ea8fc966) {
      return arg0_m24e43c68ea8fc966.isStateAtPosition(arg1_m24e43c68ea8fc966, DripstoneUtils::isEmptyOrWaterOrLava);
   }

   public static boolean isEmptyOrWaterOrLava(BlockState arg0_m1cd051a966171add) {
      return arg0_m1cd051a966171add.isAir() || arg0_m1cd051a966171add.is(Blocks.WATER) || arg0_m1cd051a966171add.is(Blocks.LAVA);
   }

   protected static boolean placeDripstoneBlockIfPossible(LevelAccessor arg0_m0bfcd02982feccd6, BlockPos arg1_m0bfcd02982feccd6) {
      BlockState local2_1_m0bfcd02982feccd6 = arg0_m0bfcd02982feccd6.getBlockState(arg1_m0bfcd02982feccd6);
      if (local2_1_m0bfcd02982feccd6.is(BlockTags.DRIPSTONE_REPLACEABLE)) {
         arg0_m0bfcd02982feccd6.setBlock(arg1_m0bfcd02982feccd6, Blocks.DRIPSTONE_BLOCK.defaultBlockState(), 2);
         return true;
      } else {
         return false;
      }
   }

   protected static double getDripstoneHeight(
      double arg0_md4b5a543742041d3, double arg1_md4b5a543742041d3, double arg2_md4b5a543742041d3, double arg3_md4b5a543742041d3
   ) {
      if (arg0_md4b5a543742041d3 < arg3_md4b5a543742041d3) {
         arg0_md4b5a543742041d3 = arg3_md4b5a543742041d3;
      }

      double local8_2_md4b5a543742041d3 = 0.384;
      double local10_3_md4b5a543742041d3 = arg0_md4b5a543742041d3 / arg1_md4b5a543742041d3 * 0.384;
      double local12_4_md4b5a543742041d3 = 0.75 * Math.pow(local10_3_md4b5a543742041d3, 1.3333333333333333);
      double local14_5_md4b5a543742041d3 = Math.pow(local10_3_md4b5a543742041d3, 0.6666666666666666);
      double local16_6_md4b5a543742041d3 = 0.3333333333333333 * Math.log(local10_3_md4b5a543742041d3);
      double local18_7_md4b5a543742041d3 = arg2_md4b5a543742041d3 * (local12_4_md4b5a543742041d3 - local14_5_md4b5a543742041d3 - local16_6_md4b5a543742041d3);
      local18_7_md4b5a543742041d3 = Math.max(local18_7_md4b5a543742041d3, 0.0);
      return local18_7_md4b5a543742041d3 / 0.384 * arg1_md4b5a543742041d3;
   }

   public static boolean isDripstoneBaseOrLava(BlockState arg0_ma167d04bfd0ead76) {
      return isDripstoneBase(arg0_ma167d04bfd0ead76) || arg0_ma167d04bfd0ead76.is(Blocks.LAVA);
   }

   protected static void buildBaseToTipColumn(
      Direction arg0_mef2ba2e26a306659, int arg1_mef2ba2e26a306659, boolean arg2_mef2ba2e26a306659, Consumer<BlockState> arg3_mef2ba2e26a306659
   ) {
      if (arg1_mef2ba2e26a306659 >= 3) {
         arg3_mef2ba2e26a306659.accept(createPointedDripstone(arg0_mef2ba2e26a306659, DripstoneThickness.BASE));

         for (int local4_1_mef2ba2e26a306659 = 0; local4_1_mef2ba2e26a306659 < arg1_mef2ba2e26a306659 - 3; local4_1_mef2ba2e26a306659++) {
            arg3_mef2ba2e26a306659.accept(createPointedDripstone(arg0_mef2ba2e26a306659, DripstoneThickness.MIDDLE));
         }
      }

      if (arg1_mef2ba2e26a306659 >= 2) {
         arg3_mef2ba2e26a306659.accept(createPointedDripstone(arg0_mef2ba2e26a306659, DripstoneThickness.FRUSTUM));
      }

      if (arg1_mef2ba2e26a306659 >= 1) {
         arg3_mef2ba2e26a306659.accept(
            createPointedDripstone(arg0_mef2ba2e26a306659, arg2_mef2ba2e26a306659 ? DripstoneThickness.TIP_MERGE : DripstoneThickness.TIP)
         );
      }
   }

   protected static boolean isEmptyOrWater(LevelAccessor arg0_m5b1b703c9d510bf6, BlockPos arg1_m5b1b703c9d510bf6) {
      return arg0_m5b1b703c9d510bf6.isStateAtPosition(arg1_m5b1b703c9d510bf6, DripstoneUtils::isEmptyOrWater);
   }

   public static boolean isNeitherEmptyNorWater(BlockState arg0_m3d97fbf40bf6c754) {
      return !arg0_m3d97fbf40bf6c754.isAir() && !arg0_m3d97fbf40bf6c754.is(Blocks.WATER);
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;

public class SculkBlock extends DropExperienceBlock implements SculkBehaviour {
   public static final MapCodec<SculkBlock> CODEC = simpleCodec(SculkBlock::new);

   private static boolean canPlaceGrowth(LevelAccessor arg0_m9753f0ba6c156a15, BlockPos arg1_m9753f0ba6c156a15) {
      BlockState local2_1_m9753f0ba6c156a15 = arg0_m9753f0ba6c156a15.getBlockState(arg1_m9753f0ba6c156a15.above());
      if (local2_1_m9753f0ba6c156a15.isAir() || local2_1_m9753f0ba6c156a15.is(Blocks.WATER) && local2_1_m9753f0ba6c156a15.getFluidState().is(Fluids.WATER)) {
         int local3_3_m9753f0ba6c156a15 = 0;

         for (BlockPos local5_5_m9753f0ba6c156a15 : BlockPos.betweenClosed(arg1_m9753f0ba6c156a15.offset(-4, 0, -4), arg1_m9753f0ba6c156a15.offset(4, 2, 4))) {
            BlockState local6_6_m9753f0ba6c156a15 = arg0_m9753f0ba6c156a15.getBlockState(local5_5_m9753f0ba6c156a15);
            if (local6_6_m9753f0ba6c156a15.is(Blocks.SCULK_SENSOR) || local6_6_m9753f0ba6c156a15.is(Blocks.SCULK_SHRIEKER)) {
               local3_3_m9753f0ba6c156a15++;
            }

            if (local3_3_m9753f0ba6c156a15 > 2) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public SculkBlock(BlockBehaviour.Properties arg0_m04ffff0c73184d55) {
      super(ConstantInt.of(1), arg0_m04ffff0c73184d55);
   }

   private static int getDecayPenalty(
      SculkSpreader arg0_m1cd12a1c3932635e, BlockPos arg1_m1cd12a1c3932635e, BlockPos arg2_m1cd12a1c3932635e, int arg3_m1cd12a1c3932635e
   ) {
      int local4_1_m1cd12a1c3932635e = arg0_m1cd12a1c3932635e.noGrowthRadius();
      float local5_2_m1cd12a1c3932635e = Mth.square((float)Math.sqrt(arg1_m1cd12a1c3932635e.distSqr(arg2_m1cd12a1c3932635e)) - local4_1_m1cd12a1c3932635e);
      int local6_3_m1cd12a1c3932635e = Mth.square(24 - local4_1_m1cd12a1c3932635e);
      float local7_4_m1cd12a1c3932635e = Math.min(1.0F, local5_2_m1cd12a1c3932635e / local6_3_m1cd12a1c3932635e);
      return Math.max(1, (int)(arg3_m1cd12a1c3932635e * local7_4_m1cd12a1c3932635e * 0.5F));
   }

   @Override
   public int attemptUseCharge(
      SculkSpreader.ChargeCursor arg0_m389c3e03dad7da87,
      LevelAccessor arg1_m389c3e03dad7da87,
      BlockPos arg2_m389c3e03dad7da87,
      RandomSource arg3_m389c3e03dad7da87,
      SculkSpreader arg4_m389c3e03dad7da87,
      boolean arg5_m389c3e03dad7da87
   ) {
      int local7_1_m389c3e03dad7da87 = arg0_m389c3e03dad7da87.getCharge();
      if (local7_1_m389c3e03dad7da87 != 0 && arg3_m389c3e03dad7da87.nextInt(arg4_m389c3e03dad7da87.chargeDecayRate()) == 0) {
         BlockPos local8_2_m389c3e03dad7da87 = arg0_m389c3e03dad7da87.getPos();
         boolean local9_3_m389c3e03dad7da87 = local8_2_m389c3e03dad7da87.closerThan(arg2_m389c3e03dad7da87, arg4_m389c3e03dad7da87.noGrowthRadius());
         if (!local9_3_m389c3e03dad7da87 && canPlaceGrowth(arg1_m389c3e03dad7da87, local8_2_m389c3e03dad7da87)) {
            int local10_4_m389c3e03dad7da87 = arg4_m389c3e03dad7da87.growthSpawnCost();
            if (arg3_m389c3e03dad7da87.nextInt(local10_4_m389c3e03dad7da87) < local7_1_m389c3e03dad7da87) {
               BlockPos local11_5_m389c3e03dad7da87 = local8_2_m389c3e03dad7da87.above();
               BlockState local12_6_m389c3e03dad7da87 = this.getRandomGrowthState(
                  arg1_m389c3e03dad7da87, local11_5_m389c3e03dad7da87, arg3_m389c3e03dad7da87, arg4_m389c3e03dad7da87.isWorldGeneration()
               );
               arg1_m389c3e03dad7da87.setBlock(local11_5_m389c3e03dad7da87, local12_6_m389c3e03dad7da87, 3);
               arg1_m389c3e03dad7da87.playSound(
                  null, local8_2_m389c3e03dad7da87, local12_6_m389c3e03dad7da87.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F
               );
            }

            return Math.max(0, local7_1_m389c3e03dad7da87 - local10_4_m389c3e03dad7da87);
         } else {
            return arg3_m389c3e03dad7da87.nextInt(arg4_m389c3e03dad7da87.additionalDecayRate()) != 0
               ? local7_1_m389c3e03dad7da87
               : local7_1_m389c3e03dad7da87
                  - (
                     local9_3_m389c3e03dad7da87
                        ? 1
                        : getDecayPenalty(arg4_m389c3e03dad7da87, local8_2_m389c3e03dad7da87, arg2_m389c3e03dad7da87, local7_1_m389c3e03dad7da87)
                  );
         }
      } else {
         return local7_1_m389c3e03dad7da87;
      }
   }

   private BlockState getRandomGrowthState(
      LevelAccessor arg0_m691db47dc74d9938, BlockPos arg1_m691db47dc74d9938, RandomSource arg2_m691db47dc74d9938, boolean arg3_m691db47dc74d9938
   ) {
      BlockState local5_1_m691db47dc74d9938;
      if (arg2_m691db47dc74d9938.nextInt(11) == 0) {
         local5_1_m691db47dc74d9938 = Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, arg3_m691db47dc74d9938);
      } else {
         local5_1_m691db47dc74d9938 = Blocks.SCULK_SENSOR.defaultBlockState();
      }

      return local5_1_m691db47dc74d9938.hasProperty(BlockStateProperties.WATERLOGGED)
            && !arg0_m691db47dc74d9938.getFluidState(arg1_m691db47dc74d9938).isEmpty()
         ? local5_1_m691db47dc74d9938.setValue(BlockStateProperties.WATERLOGGED, true)
         : local5_1_m691db47dc74d9938;
   }

   @Override
   public boolean canChangeBlockStateOnSpread() {
      return false;
   }

   @Override
   public MapCodec<SculkBlock> codec() {
      return CODEC;
   }
}

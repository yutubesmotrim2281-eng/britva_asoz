package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SculkBehaviour;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.SculkPatchConfiguration;

public class SculkPatchFeature extends Feature<SculkPatchConfiguration> {
   private boolean canSpreadFrom(LevelAccessor arg0_m1cb23bcff9ea9870, BlockPos arg1_m1cb23bcff9ea9870) {
      BlockState local3_1_m1cb23bcff9ea9870 = arg0_m1cb23bcff9ea9870.getBlockState(arg1_m1cb23bcff9ea9870);
      if (local3_1_m1cb23bcff9ea9870.getBlock() instanceof SculkBehaviour) {
         return true;
      } else {
         return local3_1_m1cb23bcff9ea9870.isAir() || local3_1_m1cb23bcff9ea9870.is(Blocks.WATER) && local3_1_m1cb23bcff9ea9870.getFluidState().isSource()
            ? Direction.stream()
               .map(arg1_m1cb23bcff9ea9870::relative)
               .anyMatch(
                  arg1_m6917ce447d21eaa0 -> arg0_m1cb23bcff9ea9870.getBlockState(arg1_m6917ce447d21eaa0)
                     .isCollisionShapeFullBlock(arg0_m1cb23bcff9ea9870, arg1_m6917ce447d21eaa0)
               )
            : false;
      }
   }

   public SculkPatchFeature(Codec<SculkPatchConfiguration> arg0_ma44b3aebfab7824a) {
      super(arg0_ma44b3aebfab7824a);
   }

   @Override
   public boolean place(FeaturePlaceContext<SculkPatchConfiguration> arg0_mbc88e7d03bf99ebf) {
      WorldGenLevel local2_1_mbc88e7d03bf99ebf = arg0_mbc88e7d03bf99ebf.level();
      BlockPos local3_2_mbc88e7d03bf99ebf = arg0_mbc88e7d03bf99ebf.origin();
      if (!this.canSpreadFrom(local2_1_mbc88e7d03bf99ebf, local3_2_mbc88e7d03bf99ebf)) {
         return false;
      }

      SculkPatchConfiguration local4_4_mbc88e7d03bf99ebf = arg0_mbc88e7d03bf99ebf.config();
      RandomSource local5_5_mbc88e7d03bf99ebf = arg0_mbc88e7d03bf99ebf.random();
      SculkSpreader local6_6_mbc88e7d03bf99ebf = SculkSpreader.createWorldGenSpreader();
      int local7_7_mbc88e7d03bf99ebf = local4_4_mbc88e7d03bf99ebf.spreadRounds() + local4_4_mbc88e7d03bf99ebf.growthRounds();

      for (int local8_8_mbc88e7d03bf99ebf = 0; local8_8_mbc88e7d03bf99ebf < local7_7_mbc88e7d03bf99ebf; local8_8_mbc88e7d03bf99ebf++) {
         for (int local9_9_mbc88e7d03bf99ebf = 0; local9_9_mbc88e7d03bf99ebf < local4_4_mbc88e7d03bf99ebf.chargeCount(); local9_9_mbc88e7d03bf99ebf++) {
            local6_6_mbc88e7d03bf99ebf.addCursors(local3_2_mbc88e7d03bf99ebf, local4_4_mbc88e7d03bf99ebf.amountPerCharge());
         }

         boolean local9_13_mbc88e7d03bf99ebf = local8_8_mbc88e7d03bf99ebf < local4_4_mbc88e7d03bf99ebf.spreadRounds();

         for (int local10_14_mbc88e7d03bf99ebf = 0; local10_14_mbc88e7d03bf99ebf < local4_4_mbc88e7d03bf99ebf.spreadAttempts(); local10_14_mbc88e7d03bf99ebf++) {
            local6_6_mbc88e7d03bf99ebf.updateCursors(
               local2_1_mbc88e7d03bf99ebf, local3_2_mbc88e7d03bf99ebf, local5_5_mbc88e7d03bf99ebf, local9_13_mbc88e7d03bf99ebf
            );
         }

         local6_6_mbc88e7d03bf99ebf.clear();
      }

      BlockPos local8_18_mbc88e7d03bf99ebf = local3_2_mbc88e7d03bf99ebf.below();
      if (local5_5_mbc88e7d03bf99ebf.nextFloat() <= local4_4_mbc88e7d03bf99ebf.catalystChance()
         && local2_1_mbc88e7d03bf99ebf.getBlockState(local8_18_mbc88e7d03bf99ebf)
            .isCollisionShapeFullBlock(local2_1_mbc88e7d03bf99ebf, local8_18_mbc88e7d03bf99ebf)) {
         local2_1_mbc88e7d03bf99ebf.setBlock(local3_2_mbc88e7d03bf99ebf, Blocks.SCULK_CATALYST.defaultBlockState(), 3);
      }

      int local9_20_mbc88e7d03bf99ebf = local4_4_mbc88e7d03bf99ebf.extraRareGrowths().sample(local5_5_mbc88e7d03bf99ebf);

      for (int local10_21_mbc88e7d03bf99ebf = 0; local10_21_mbc88e7d03bf99ebf < local9_20_mbc88e7d03bf99ebf; local10_21_mbc88e7d03bf99ebf++) {
         BlockPos local11_22_mbc88e7d03bf99ebf = local3_2_mbc88e7d03bf99ebf.offset(
            local5_5_mbc88e7d03bf99ebf.nextInt(5) - 2, 0, local5_5_mbc88e7d03bf99ebf.nextInt(5) - 2
         );
         if (local2_1_mbc88e7d03bf99ebf.getBlockState(local11_22_mbc88e7d03bf99ebf).isAir()
            && local2_1_mbc88e7d03bf99ebf.getBlockState(local11_22_mbc88e7d03bf99ebf.below())
               .isFaceSturdy(local2_1_mbc88e7d03bf99ebf, local11_22_mbc88e7d03bf99ebf.below(), Direction.UP)) {
            local2_1_mbc88e7d03bf99ebf.setBlock(
               local11_22_mbc88e7d03bf99ebf, Blocks.SCULK_SHRIEKER.defaultBlockState().setValue(SculkShriekerBlock.CAN_SUMMON, true), 3
            );
         }
      }

      return true;
   }
}

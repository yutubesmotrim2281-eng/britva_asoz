package net.minecraft.world.level.redstone;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;

public abstract class RedstoneWireEvaluator {
   protected final RedStoneWireBlock wireBlock;

   protected RedstoneWireEvaluator(RedStoneWireBlock arg0_ma91ca99b0c4b7195) {
      this.wireBlock = arg0_ma91ca99b0c4b7195;
   }

   protected int getIncomingWireSignal(Level arg0_m5e18d9591bc898d1, BlockPos arg1_m5e18d9591bc898d1) {
      int local3_1_m5e18d9591bc898d1 = 0;

      for (Direction local5_3_m5e18d9591bc898d1 : Direction.Plane.HORIZONTAL) {
         BlockPos local6_4_m5e18d9591bc898d1 = arg1_m5e18d9591bc898d1.relative(local5_3_m5e18d9591bc898d1);
         BlockState local7_5_m5e18d9591bc898d1 = arg0_m5e18d9591bc898d1.getBlockState(local6_4_m5e18d9591bc898d1);
         local3_1_m5e18d9591bc898d1 = Math.max(local3_1_m5e18d9591bc898d1, this.getWireSignal(local6_4_m5e18d9591bc898d1, local7_5_m5e18d9591bc898d1));
         BlockPos local8_6_m5e18d9591bc898d1 = arg1_m5e18d9591bc898d1.above();
         if (local7_5_m5e18d9591bc898d1.isRedstoneConductor(arg0_m5e18d9591bc898d1, local6_4_m5e18d9591bc898d1)
            && !arg0_m5e18d9591bc898d1.getBlockState(local8_6_m5e18d9591bc898d1).isRedstoneConductor(arg0_m5e18d9591bc898d1, local8_6_m5e18d9591bc898d1)) {
            BlockPos local9_7_m5e18d9591bc898d1 = local6_4_m5e18d9591bc898d1.above();
            local3_1_m5e18d9591bc898d1 = Math.max(
               local3_1_m5e18d9591bc898d1, this.getWireSignal(local9_7_m5e18d9591bc898d1, arg0_m5e18d9591bc898d1.getBlockState(local9_7_m5e18d9591bc898d1))
            );
         } else if (!local7_5_m5e18d9591bc898d1.isRedstoneConductor(arg0_m5e18d9591bc898d1, local6_4_m5e18d9591bc898d1)) {
            BlockPos local9_10_m5e18d9591bc898d1 = local6_4_m5e18d9591bc898d1.below();
            local3_1_m5e18d9591bc898d1 = Math.max(
               local3_1_m5e18d9591bc898d1, this.getWireSignal(local9_10_m5e18d9591bc898d1, arg0_m5e18d9591bc898d1.getBlockState(local9_10_m5e18d9591bc898d1))
            );
         }
      }

      return Math.max(0, local3_1_m5e18d9591bc898d1 - 1);
   }

   protected int getBlockSignal(Level arg0_mcacae32c58a65490, BlockPos arg1_mcacae32c58a65490) {
      return this.wireBlock.getBlockSignal(arg0_mcacae32c58a65490, arg1_mcacae32c58a65490);
   }

   public abstract void updatePowerStrength(Level var1, BlockPos var2, BlockState var3, @Nullable Orientation var4, boolean var5);

   protected int getWireSignal(BlockPos arg0_m9dad803b698c3b2a, BlockState arg1_m9dad803b698c3b2a) {
      return arg1_m9dad803b698c3b2a.is(this.wireBlock) ? arg1_m9dad803b698c3b2a.getValue(RedStoneWireBlock.POWER) : 0;
   }
}

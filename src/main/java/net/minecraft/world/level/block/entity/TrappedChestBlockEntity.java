package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrappedChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;

public class TrappedChestBlockEntity extends ChestBlockEntity {
   @Override
   protected void signalOpenCount(
      Level arg0_md3c04dc38780eb00, BlockPos arg1_md3c04dc38780eb00, BlockState arg2_md3c04dc38780eb00, int arg3_md3c04dc38780eb00, int arg4_md3c04dc38780eb00
   ) {
      super.signalOpenCount(arg0_md3c04dc38780eb00, arg1_md3c04dc38780eb00, arg2_md3c04dc38780eb00, arg3_md3c04dc38780eb00, arg4_md3c04dc38780eb00);
      if (arg3_md3c04dc38780eb00 != arg4_md3c04dc38780eb00) {
         Orientation local6_1_md3c04dc38780eb00 = ExperimentalRedstoneUtils.initialOrientation(
            arg0_md3c04dc38780eb00, arg2_md3c04dc38780eb00.getValue(TrappedChestBlock.FACING).getOpposite(), Direction.UP
         );
         Block local7_2_md3c04dc38780eb00 = arg2_md3c04dc38780eb00.getBlock();
         arg0_md3c04dc38780eb00.updateNeighborsAt(arg1_md3c04dc38780eb00, local7_2_md3c04dc38780eb00, local6_1_md3c04dc38780eb00);
         arg0_md3c04dc38780eb00.updateNeighborsAt(arg1_md3c04dc38780eb00.below(), local7_2_md3c04dc38780eb00, local6_1_md3c04dc38780eb00);
      }
   }

   public TrappedChestBlockEntity(BlockPos arg0_mdbf1570c23fa4115, BlockState arg1_mdbf1570c23fa4115) {
      super(BlockEntityType.TRAPPED_CHEST, arg0_mdbf1570c23fa4115, arg1_mdbf1570c23fa4115);
   }
}

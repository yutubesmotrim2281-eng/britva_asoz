package baritone.utils;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public final class BlockStateInterfaceAccessWrapper implements BlockGetter {
   private final BlockStateInterface bsi;

   @Override
   public FluidState getFluidState(BlockPos arg0_m9303009ede90bd43) {
      return this.getBlockState(arg0_m9303009ede90bd43).getFluidState();
   }

   @Override
   public int getMinY() {
      return this.bsi.world.getMinY();
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_m228f4f00484bb599) {
      return null;
   }

   @Override
   public int getHeight() {
      return this.bsi.world.getHeight();
   }

   BlockStateInterfaceAccessWrapper(BlockStateInterface arg0_mae64a623e1dd93ad) {
      this.bsi = arg0_mae64a623e1dd93ad;
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_m0a2e8454a0dff4b6) {
      return this.bsi.get0(arg0_m0a2e8454a0dff4b6.getX(), arg0_m0a2e8454a0dff4b6.getY(), arg0_m0a2e8454a0dff4b6.getZ());
   }
}

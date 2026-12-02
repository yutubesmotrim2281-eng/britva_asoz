package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public class ComparatorBlockEntity extends BlockEntity {
   private int output;

   @Override
   protected void saveAdditional(CompoundTag arg0_mf8c07d11b3b6658c, HolderLookup.Provider arg1_mf8c07d11b3b6658c) {
      super.saveAdditional(arg0_mf8c07d11b3b6658c, arg1_mf8c07d11b3b6658c);
      arg0_mf8c07d11b3b6658c.putInt("OutputSignal", this.output);
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_mdabacb6a063e7cfd, HolderLookup.Provider arg1_mdabacb6a063e7cfd) {
      super.loadAdditional(arg0_mdabacb6a063e7cfd, arg1_mdabacb6a063e7cfd);
      this.output = arg0_mdabacb6a063e7cfd.getInt("OutputSignal");
   }

   public ComparatorBlockEntity(BlockPos arg0_md1b0ba29e3c379f8, BlockState arg1_md1b0ba29e3c379f8) {
      super(BlockEntityType.COMPARATOR, arg0_md1b0ba29e3c379f8, arg1_md1b0ba29e3c379f8);
   }

   public int getOutputSignal() {
      return this.output;
   }

   public void setOutputSignal(int arg0_mb5b9f52edb4d2fa5) {
      this.output = arg0_mb5b9f52edb4d2fa5;
   }
}

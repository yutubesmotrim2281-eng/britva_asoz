package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;

public class BlastFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.blast_furnace");
   }

   @Override
   protected int getBurnDuration(FuelValues arg0_me3e67ce478c52937, ItemStack arg1_me3e67ce478c52937) {
      return super.getBurnDuration(arg0_me3e67ce478c52937, arg1_me3e67ce478c52937) / 2;
   }

   public BlastFurnaceBlockEntity(BlockPos arg0_md1217cd01e3b62a8, BlockState arg1_md1217cd01e3b62a8) {
      super(BlockEntityType.BLAST_FURNACE, arg0_md1217cd01e3b62a8, arg1_md1217cd01e3b62a8, RecipeType.BLASTING);
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_mda3ca1eb9c6005de, Inventory arg1_mda3ca1eb9c6005de) {
      return new net.minecraft.world.inventory.BlastFurnaceMenu(arg0_mda3ca1eb9c6005de, arg1_mda3ca1eb9c6005de, this, this.dataAccess);
   }
}

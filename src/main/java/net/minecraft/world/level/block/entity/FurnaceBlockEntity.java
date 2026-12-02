package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.FurnaceMenu;

public class FurnaceBlockEntity extends AbstractFurnaceBlockEntity {
   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.furnace");
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_ma95451fcf6b354d4, Inventory arg1_ma95451fcf6b354d4) {
      return new net.minecraft.world.inventory.FurnaceMenu(arg0_ma95451fcf6b354d4, arg1_ma95451fcf6b354d4, this, this.dataAccess);
   }

   public FurnaceBlockEntity(BlockPos arg0_mfebaefafb436d813, BlockState arg1_mfebaefafb436d813) {
      super(BlockEntityType.FURNACE, arg0_mfebaefafb436d813, arg1_mfebaefafb436d813, RecipeType.SMELTING);
   }
}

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

public class SmokerBlockEntity extends AbstractFurnaceBlockEntity {
   @Override
   protected int getBurnDuration(FuelValues arg0_m5170b9aa0c073978, ItemStack arg1_m5170b9aa0c073978) {
      return super.getBurnDuration(arg0_m5170b9aa0c073978, arg1_m5170b9aa0c073978) / 2;
   }

   public SmokerBlockEntity(BlockPos arg0_m24df212a1b3ee379, BlockState arg1_m24df212a1b3ee379) {
      super(BlockEntityType.SMOKER, arg0_m24df212a1b3ee379, arg1_m24df212a1b3ee379, RecipeType.SMOKING);
   }

   @Override
   protected AbstractContainerMenu createMenu(int arg0_m72e3998c0a9fe395, Inventory arg1_m72e3998c0a9fe395) {
      return new net.minecraft.world.inventory.SmokerMenu(arg0_m72e3998c0a9fe395, arg1_m72e3998c0a9fe395, this, this.dataAccess);
   }

   @Override
   protected Component getDefaultName() {
      return Component.translatable("container.smoker");
   }
}

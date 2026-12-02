package net.minecraft.world;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuConstructor;

public final class SimpleMenuProvider implements MenuProvider {
   private final Component title;
   private final MenuConstructor menuConstructor;

   @Override
   public Component getDisplayName() {
      return this.title;
   }

   @Override
   public AbstractContainerMenu createMenu(int arg0_m4f7c92cc40a39340, Inventory arg1_m4f7c92cc40a39340, Player arg2_m4f7c92cc40a39340) {
      return this.menuConstructor.createMenu(arg0_m4f7c92cc40a39340, arg1_m4f7c92cc40a39340, arg2_m4f7c92cc40a39340);
   }

   public SimpleMenuProvider(MenuConstructor arg0_ma63b32bb6f61c286, Component arg1_ma63b32bb6f61c286) {
      this.menuConstructor = arg0_ma63b32bb6f61c286;
      this.title = arg1_ma63b32bb6f61c286;
   }
}

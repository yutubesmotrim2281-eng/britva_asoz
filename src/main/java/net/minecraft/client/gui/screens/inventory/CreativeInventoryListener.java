package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreativeInventoryListener implements ContainerListener {
   private final Minecraft minecraft;

   @Override
   public void slotChanged(AbstractContainerMenu arg0_m19da69609e7b4134, int arg1_m19da69609e7b4134, ItemStack arg2_m19da69609e7b4134) {
      this.minecraft.gameMode.handleCreativeModeItemAdd(arg2_m19da69609e7b4134, arg1_m19da69609e7b4134);
   }

   public CreativeInventoryListener(Minecraft arg0_m5c5e0fb81a97544b) {
      this.minecraft = arg0_m5c5e0fb81a97544b;
   }

   @Override
   public void dataChanged(AbstractContainerMenu arg0_m30f2ca16321d1cd2, int arg1_m30f2ca16321d1cd2, int arg2_m30f2ca16321d1cd2) {
   }
}

package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;

@OnlyIn(Dist.CLIENT)
public class BundleMouseActions implements ItemSlotMouseAction {
   private final Minecraft minecraft;
   private final ScrollWheelHandler scrollWheelHandler;

   private void toggleSelectedBundleItem(ItemStack arg0_me9e7f5d794619267, int arg1_me9e7f5d794619267, int arg2_me9e7f5d794619267) {
      if (this.minecraft.getConnection() != null && arg2_me9e7f5d794619267 < BundleItem.getNumberOfItemsToShow(arg0_me9e7f5d794619267)) {
         ClientPacketListener local4_1_me9e7f5d794619267 = this.minecraft.getConnection();
         BundleItem.toggleSelectedItem(arg0_me9e7f5d794619267, arg2_me9e7f5d794619267);
         local4_1_me9e7f5d794619267.send(new ServerboundSelectBundleItemPacket(arg1_me9e7f5d794619267, arg2_me9e7f5d794619267));
      }
   }

   @Override
   public void onSlotClicked(Slot arg0_m5c94902e57bd0359, ClickType arg1_m5c94902e57bd0359) {
      if (arg1_m5c94902e57bd0359 == ClickType.QUICK_MOVE || arg1_m5c94902e57bd0359 == ClickType.SWAP) {
         this.unselectedBundleItem(arg0_m5c94902e57bd0359.getItem(), arg0_m5c94902e57bd0359.index);
      }
   }

   @Override
   public boolean onMouseScrolled(double arg0_m8d8d140391775cc8, double arg1_m8d8d140391775cc8, int arg2_m8d8d140391775cc8, ItemStack arg3_m8d8d140391775cc8) {
      int local7_1_m8d8d140391775cc8 = BundleItem.getNumberOfItemsToShow(arg3_m8d8d140391775cc8);
      if (local7_1_m8d8d140391775cc8 == 0) {
         return false;
      }

      Vector2i local8_3_m8d8d140391775cc8 = this.scrollWheelHandler.onMouseScroll(arg0_m8d8d140391775cc8, arg1_m8d8d140391775cc8);
      int local9_6_m8d8d140391775cc8 = local8_3_m8d8d140391775cc8.y == 0 ? -local8_3_m8d8d140391775cc8.x : local8_3_m8d8d140391775cc8.y;
      if (local9_6_m8d8d140391775cc8 != 0) {
         int local10_7_m8d8d140391775cc8 = BundleItem.getSelectedItem(arg3_m8d8d140391775cc8);
         int local11_8_m8d8d140391775cc8 = ScrollWheelHandler.getNextScrollWheelSelection(
            local9_6_m8d8d140391775cc8, local10_7_m8d8d140391775cc8, local7_1_m8d8d140391775cc8
         );
         if (local10_7_m8d8d140391775cc8 != local11_8_m8d8d140391775cc8) {
            this.toggleSelectedBundleItem(arg3_m8d8d140391775cc8, arg2_m8d8d140391775cc8, local11_8_m8d8d140391775cc8);
         }
      }

      return true;
   }

   @Override
   public void onStopHovering(Slot arg0_me041599570c39153) {
      this.unselectedBundleItem(arg0_me041599570c39153.getItem(), arg0_me041599570c39153.index);
   }

   public void unselectedBundleItem(ItemStack arg0_m8e2862ab665a4bc0, int arg1_m8e2862ab665a4bc0) {
      this.toggleSelectedBundleItem(arg0_m8e2862ab665a4bc0, arg1_m8e2862ab665a4bc0, -1);
   }

   public BundleMouseActions(Minecraft arg0_mc0687276f98a4669) {
      this.minecraft = arg0_mc0687276f98a4669;
      this.scrollWheelHandler = new ScrollWheelHandler();
   }

   @Override
   public boolean matches(Slot arg0_m7dfbf57e9c4dbb88) {
      return arg0_m7dfbf57e9c4dbb88.getItem().is(ItemTags.BUNDLES);
   }
}

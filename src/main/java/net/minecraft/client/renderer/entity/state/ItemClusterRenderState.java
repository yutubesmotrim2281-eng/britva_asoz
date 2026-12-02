package net.minecraft.client.renderer.entity.state;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ItemClusterRenderState extends EntityRenderState {
   public final ItemStackRenderState item = new ItemStackRenderState();
   public int count;
   public int seed;

   public void extractItemGroupRenderState(Entity arg0_mbccb2cbc27067d14, ItemStack arg1_mbccb2cbc27067d14, ItemModelResolver arg2_mbccb2cbc27067d14) {
      arg2_mbccb2cbc27067d14.updateForNonLiving(this.item, arg1_mbccb2cbc27067d14, ItemDisplayContext.GROUND, arg0_mbccb2cbc27067d14);
      this.count = getRenderedAmount(arg1_mbccb2cbc27067d14.getCount());
      this.seed = getSeedForItemStack(arg1_mbccb2cbc27067d14);
   }

   public static int getRenderedAmount(int arg0_m0497f016bf82bc11) {
      if (arg0_m0497f016bf82bc11 <= 1) {
         return 1;
      } else if (arg0_m0497f016bf82bc11 <= 16) {
         return 2;
      } else if (arg0_m0497f016bf82bc11 <= 32) {
         return 3;
      } else {
         return arg0_m0497f016bf82bc11 <= 48 ? 4 : 5;
      }
   }

   public static int getSeedForItemStack(ItemStack arg0_m131a6337a15f4ae3) {
      return arg0_m131a6337a15f4ae3.isEmpty() ? 187 : Item.getId(arg0_m131a6337a15f4ae3.getItem()) + arg0_m131a6337a15f4ae3.getDamageValue();
   }
}

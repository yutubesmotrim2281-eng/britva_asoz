package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class HorseInventoryScreen extends AbstractContainerScreen<HorseInventoryMenu> {
   private static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");
   private static final ResourceLocation CHEST_SLOTS_SPRITE = ResourceLocation.withDefaultNamespace("container/horse/chest_slots");
   private static final ResourceLocation HORSE_INVENTORY_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/horse.png");
   private final AbstractHorse horse;
   private final int inventoryColumns;
   private float xMouse;
   private float yMouse;

   @Override
   protected void renderBg(GuiGraphics arg0_m4edcbe3e7863efa6, float arg1_m4edcbe3e7863efa6, int arg2_m4edcbe3e7863efa6, int arg3_m4edcbe3e7863efa6) {
      int local5_1_m4edcbe3e7863efa6 = (this.width - this.imageWidth) / 2;
      int local6_2_m4edcbe3e7863efa6 = (this.height - this.imageHeight) / 2;
      arg0_m4edcbe3e7863efa6.blit(
         RenderType::guiTextured,
         HORSE_INVENTORY_LOCATION,
         local5_1_m4edcbe3e7863efa6,
         local6_2_m4edcbe3e7863efa6,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
      if (this.inventoryColumns > 0) {
         arg0_m4edcbe3e7863efa6.blitSprite(
            RenderType::guiTextured,
            CHEST_SLOTS_SPRITE,
            90,
            54,
            0,
            0,
            local5_1_m4edcbe3e7863efa6 + 79,
            local6_2_m4edcbe3e7863efa6 + 17,
            this.inventoryColumns * 18,
            54
         );
      }

      if (this.horse.isSaddleable()) {
         this.drawSlot(arg0_m4edcbe3e7863efa6, local5_1_m4edcbe3e7863efa6 + 7, local6_2_m4edcbe3e7863efa6 + 35 - 18);
      }

      if (this.horse.canUseSlot(EquipmentSlot.BODY)) {
         this.drawSlot(arg0_m4edcbe3e7863efa6, local5_1_m4edcbe3e7863efa6 + 7, local6_2_m4edcbe3e7863efa6 + 35);
      }

      InventoryScreen.renderEntityInInventoryFollowsMouse(
         arg0_m4edcbe3e7863efa6,
         local5_1_m4edcbe3e7863efa6 + 26,
         local6_2_m4edcbe3e7863efa6 + 18,
         local5_1_m4edcbe3e7863efa6 + 78,
         local6_2_m4edcbe3e7863efa6 + 70,
         17,
         0.25F,
         this.xMouse,
         this.yMouse,
         this.horse
      );
   }

   @Override
   public void render(GuiGraphics arg0_me993abaa493c8a3c, int arg1_me993abaa493c8a3c, int arg2_me993abaa493c8a3c, float arg3_me993abaa493c8a3c) {
      this.xMouse = arg1_me993abaa493c8a3c;
      this.yMouse = arg2_me993abaa493c8a3c;
      super.render(arg0_me993abaa493c8a3c, arg1_me993abaa493c8a3c, arg2_me993abaa493c8a3c, arg3_me993abaa493c8a3c);
      this.renderTooltip(arg0_me993abaa493c8a3c, arg1_me993abaa493c8a3c, arg2_me993abaa493c8a3c);
   }

   public HorseInventoryScreen(
      HorseInventoryMenu arg0_mf592bef8e1d2653d, Inventory arg1_mf592bef8e1d2653d, AbstractHorse arg2_mf592bef8e1d2653d, int arg3_mf592bef8e1d2653d
   ) {
      super(arg0_mf592bef8e1d2653d, arg1_mf592bef8e1d2653d, arg2_mf592bef8e1d2653d.getDisplayName());
      this.horse = arg2_mf592bef8e1d2653d;
      this.inventoryColumns = arg3_mf592bef8e1d2653d;
   }

   private void drawSlot(GuiGraphics arg0_mc29a17b678c667a7, int arg1_mc29a17b678c667a7, int arg2_mc29a17b678c667a7) {
      arg0_mc29a17b678c667a7.blitSprite(RenderType::guiTextured, SLOT_SPRITE, arg1_mc29a17b678c667a7, arg2_mc29a17b678c667a7, 18, 18);
   }
}

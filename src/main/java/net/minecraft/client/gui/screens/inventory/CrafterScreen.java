package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.world.inventory.CrafterSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CrafterScreen extends AbstractContainerScreen<CrafterMenu> {
   private static final ResourceLocation DISABLED_SLOT_LOCATION_SPRITE = ResourceLocation.withDefaultNamespace("container/crafter/disabled_slot");
   private static final ResourceLocation POWERED_REDSTONE_LOCATION_SPRITE = ResourceLocation.withDefaultNamespace("container/crafter/powered_redstone");
   private static final ResourceLocation UNPOWERED_REDSTONE_LOCATION_SPRITE = ResourceLocation.withDefaultNamespace("container/crafter/unpowered_redstone");
   private static final ResourceLocation CONTAINER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/crafter.png");
   private static final Component DISABLED_SLOT_TOOLTIP = Component.translatable("gui.togglable_slot");
   private final Player player;

   @Override
   public void renderSlot(GuiGraphics arg0_mdef578af469cfc40, Slot arg1_mdef578af469cfc40) {
      if (arg1_mdef578af469cfc40 instanceof CrafterSlot local3_1_mdef578af469cfc40 && this.menu.isSlotDisabled(arg1_mdef578af469cfc40.index)) {
         this.renderDisabledSlot(arg0_mdef578af469cfc40, local3_1_mdef578af469cfc40);
      } else {
         super.renderSlot(arg0_mdef578af469cfc40, arg1_mdef578af469cfc40);
      }
   }

   @Override
   protected void renderBg(GuiGraphics arg0_mb59ea63884e98cdd, float arg1_mb59ea63884e98cdd, int arg2_mb59ea63884e98cdd, int arg3_mb59ea63884e98cdd) {
      int local5_1_mb59ea63884e98cdd = (this.width - this.imageWidth) / 2;
      int local6_2_mb59ea63884e98cdd = (this.height - this.imageHeight) / 2;
      arg0_mb59ea63884e98cdd.blit(
         RenderType::guiTextured,
         CONTAINER_LOCATION,
         local5_1_mb59ea63884e98cdd,
         local6_2_mb59ea63884e98cdd,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
   }

   public CrafterScreen(CrafterMenu arg0_m1dd911e019479cd2, Inventory arg1_m1dd911e019479cd2, Component arg2_m1dd911e019479cd2) {
      super(arg0_m1dd911e019479cd2, arg1_m1dd911e019479cd2, arg2_m1dd911e019479cd2);
      this.player = arg1_m1dd911e019479cd2.player;
   }

   private void updateSlotState(int arg0_m3792d5869c01a9f1, boolean arg1_m3792d5869c01a9f1) {
      this.menu.setSlotState(arg0_m3792d5869c01a9f1, arg1_m3792d5869c01a9f1);
      super.handleSlotStateChanged(arg0_m3792d5869c01a9f1, this.menu.containerId, arg1_m3792d5869c01a9f1);
      float local3_3_m3792d5869c01a9f1 = arg1_m3792d5869c01a9f1 ? 1.0F : 0.75F;
      this.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, local3_3_m3792d5869c01a9f1);
   }

   private void disableSlot(int arg0_m442d9df60135a60a) {
      this.updateSlotState(arg0_m442d9df60135a60a, false);
   }

   @Override
   protected void slotClicked(Slot arg0_maa0f383b388320aa, int arg1_maa0f383b388320aa, int arg2_maa0f383b388320aa, ClickType arg3_maa0f383b388320aa) {
      if (arg0_maa0f383b388320aa instanceof CrafterSlot && !arg0_maa0f383b388320aa.hasItem() && !this.player.isSpectator()) {
         switch (arg3_maa0f383b388320aa) {
            case PICKUP:
               if (this.menu.isSlotDisabled(arg1_maa0f383b388320aa)) {
                  this.enableSlot(arg1_maa0f383b388320aa);
               } else if (this.menu.getCarried().isEmpty()) {
                  this.disableSlot(arg1_maa0f383b388320aa);
               }
               break;
            case SWAP:
               ItemStack local5_4_maa0f383b388320aa = this.player.getInventory().getItem(arg2_maa0f383b388320aa);
               if (this.menu.isSlotDisabled(arg1_maa0f383b388320aa) && !local5_4_maa0f383b388320aa.isEmpty()) {
                  this.enableSlot(arg1_maa0f383b388320aa);
               }
         }
      }

      super.slotClicked(arg0_maa0f383b388320aa, arg1_maa0f383b388320aa, arg2_maa0f383b388320aa, arg3_maa0f383b388320aa);
   }

   private void renderDisabledSlot(GuiGraphics arg0_m34d10ae6643266a4, CrafterSlot arg1_m34d10ae6643266a4) {
      arg0_m34d10ae6643266a4.blitSprite(
         RenderType::guiTextured, DISABLED_SLOT_LOCATION_SPRITE, arg1_m34d10ae6643266a4.x - 1, arg1_m34d10ae6643266a4.y - 1, 18, 18
      );
   }

   @Override
   public void render(GuiGraphics arg0_me6688f643e6cce2f, int arg1_me6688f643e6cce2f, int arg2_me6688f643e6cce2f, float arg3_me6688f643e6cce2f) {
      super.render(arg0_me6688f643e6cce2f, arg1_me6688f643e6cce2f, arg2_me6688f643e6cce2f, arg3_me6688f643e6cce2f);
      this.renderRedstone(arg0_me6688f643e6cce2f);
      this.renderTooltip(arg0_me6688f643e6cce2f, arg1_me6688f643e6cce2f, arg2_me6688f643e6cce2f);
      if (this.hoveredSlot instanceof CrafterSlot
         && !this.menu.isSlotDisabled(this.hoveredSlot.index)
         && this.menu.getCarried().isEmpty()
         && !this.hoveredSlot.hasItem()
         && !this.player.isSpectator()) {
         arg0_me6688f643e6cce2f.renderTooltip(this.font, DISABLED_SLOT_TOOLTIP, arg1_me6688f643e6cce2f, arg2_me6688f643e6cce2f);
      }
   }

   private void renderRedstone(GuiGraphics arg0_m797aaacd01dbf9cc) {
      int local2_1_m797aaacd01dbf9cc = this.width / 2 + 9;
      int local3_2_m797aaacd01dbf9cc = this.height / 2 - 48;
      ResourceLocation local4_3_m797aaacd01dbf9cc;
      if (this.menu.isPowered()) {
         local4_3_m797aaacd01dbf9cc = POWERED_REDSTONE_LOCATION_SPRITE;
      } else {
         local4_3_m797aaacd01dbf9cc = UNPOWERED_REDSTONE_LOCATION_SPRITE;
      }

      arg0_m797aaacd01dbf9cc.blitSprite(RenderType::guiTextured, local4_3_m797aaacd01dbf9cc, local2_1_m797aaacd01dbf9cc, local3_2_m797aaacd01dbf9cc, 16, 16);
   }

   @Override
   protected void init() {
      super.init();
      this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
   }

   private void enableSlot(int arg0_m50cf170a3c3cdfd2) {
      this.updateSlotState(arg0_m50cf170a3c3cdfd2, true);
   }
}

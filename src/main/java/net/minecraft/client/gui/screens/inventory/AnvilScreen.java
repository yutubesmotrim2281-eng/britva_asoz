package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnvilScreen extends ItemCombinerScreen<AnvilMenu> {
   private static final ResourceLocation TEXT_FIELD_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/text_field");
   private static final ResourceLocation TEXT_FIELD_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/text_field_disabled");
   private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/anvil/error");
   private static final ResourceLocation ANVIL_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/anvil.png");
   private static final Component TOO_EXPENSIVE_TEXT = Component.translatable("container.repair.expensive");
   private EditBox name;
   private final Player player;

   @Override
   protected void renderErrorIcon(GuiGraphics arg0_m148ec6efa1df0d01, int arg1_m148ec6efa1df0d01, int arg2_m148ec6efa1df0d01) {
      if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(this.menu.getResultSlot()).hasItem()) {
         arg0_m148ec6efa1df0d01.blitSprite(RenderType::guiTextured, ERROR_SPRITE, arg1_m148ec6efa1df0d01 + 99, arg2_m148ec6efa1df0d01 + 45, 28, 21);
      }
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.name);
   }

   public AnvilScreen(AnvilMenu arg0_m92fc05c563acb28f, Inventory arg1_m92fc05c563acb28f, Component arg2_m92fc05c563acb28f) {
      super(arg0_m92fc05c563acb28f, arg1_m92fc05c563acb28f, arg2_m92fc05c563acb28f, ANVIL_LOCATION);
      this.player = arg1_m92fc05c563acb28f.player;
      this.titleLabelX = 60;
   }

   @Override
   public boolean keyPressed(int arg0_m29414e6e49ac5741, int arg1_m29414e6e49ac5741, int arg2_m29414e6e49ac5741) {
      if (arg0_m29414e6e49ac5741 == 256) {
         this.minecraft.player.closeContainer();
      }

      return !this.name.keyPressed(arg0_m29414e6e49ac5741, arg1_m29414e6e49ac5741, arg2_m29414e6e49ac5741) && !this.name.canConsumeInput()
         ? super.keyPressed(arg0_m29414e6e49ac5741, arg1_m29414e6e49ac5741, arg2_m29414e6e49ac5741)
         : true;
   }

   @Override
   protected void renderLabels(GuiGraphics arg0_mf086e8f5900679cc, int arg1_mf086e8f5900679cc, int arg2_mf086e8f5900679cc) {
      super.renderLabels(arg0_mf086e8f5900679cc, arg1_mf086e8f5900679cc, arg2_mf086e8f5900679cc);
      int local4_1_mf086e8f5900679cc = this.menu.getCost();
      if (local4_1_mf086e8f5900679cc > 0) {
         int local5_2_mf086e8f5900679cc = 8453920;
         Component local6_3_mf086e8f5900679cc;
         if (local4_1_mf086e8f5900679cc >= 40 && !this.minecraft.player.getAbilities().instabuild) {
            local6_3_mf086e8f5900679cc = TOO_EXPENSIVE_TEXT;
            local5_2_mf086e8f5900679cc = 16736352;
         } else if (!this.menu.getSlot(2).hasItem()) {
            local6_3_mf086e8f5900679cc = null;
         } else {
            local6_3_mf086e8f5900679cc = Component.translatable("container.repair.cost", local4_1_mf086e8f5900679cc);
            if (!this.menu.getSlot(2).mayPickup(this.player)) {
               local5_2_mf086e8f5900679cc = 16736352;
            }
         }

         if (local6_3_mf086e8f5900679cc != null) {
            int local7_9_mf086e8f5900679cc = this.imageWidth - 8 - this.font.width(local6_3_mf086e8f5900679cc) - 2;
            int local8_10_mf086e8f5900679cc = 69;
            arg0_mf086e8f5900679cc.fill(local7_9_mf086e8f5900679cc - 2, 67, this.imageWidth - 8, 79, 1325400064);
            arg0_mf086e8f5900679cc.drawString(this.font, local6_3_mf086e8f5900679cc, local7_9_mf086e8f5900679cc, 69, local5_2_mf086e8f5900679cc);
         }
      }
   }

   @Override
   public void resize(Minecraft arg0_mc551d87f7e321702, int arg1_mc551d87f7e321702, int arg2_mc551d87f7e321702) {
      String local4_1_mc551d87f7e321702 = this.name.getValue();
      this.init(arg0_mc551d87f7e321702, arg1_mc551d87f7e321702, arg2_mc551d87f7e321702);
      this.name.setValue(local4_1_mc551d87f7e321702);
   }

   private void onNameChanged(String arg0_m54cd3391790a921d) {
      Slot local2_1_m54cd3391790a921d = this.menu.getSlot(0);
      if (local2_1_m54cd3391790a921d.hasItem()) {
         String local3_2_m54cd3391790a921d = arg0_m54cd3391790a921d;
         if (!local2_1_m54cd3391790a921d.getItem().has(DataComponents.CUSTOM_NAME)
            && arg0_m54cd3391790a921d.equals(local2_1_m54cd3391790a921d.getItem().getHoverName().getString())) {
            local3_2_m54cd3391790a921d = "";
         }

         if (this.menu.setItemName(local3_2_m54cd3391790a921d)) {
            this.minecraft.player.connection.send(new ServerboundRenameItemPacket(local3_2_m54cd3391790a921d));
         }
      }
   }

   @Override
   public void slotChanged(AbstractContainerMenu arg0_m253010b37fe48f05, int arg1_m253010b37fe48f05, ItemStack arg2_m253010b37fe48f05) {
      if (arg1_m253010b37fe48f05 == 0) {
         this.name.setValue(arg2_m253010b37fe48f05.isEmpty() ? "" : arg2_m253010b37fe48f05.getHoverName().getString());
         this.name.setEditable(!arg2_m253010b37fe48f05.isEmpty());
         this.setFocused(this.name);
      }
   }

   @Override
   protected void subInit() {
      int local1_1_maf135c170da61274 = (this.width - this.imageWidth) / 2;
      int local2_2_maf135c170da61274 = (this.height - this.imageHeight) / 2;
      this.name = new EditBox(this.font, local1_1_maf135c170da61274 + 62, local2_2_maf135c170da61274 + 24, 103, 12, Component.translatable("container.repair"));
      this.name.setCanLoseFocus(false);
      this.name.setTextColor(-1);
      this.name.setTextColorUneditable(-1);
      this.name.setBordered(false);
      this.name.setMaxLength(50);
      this.name.setResponder(this::onNameChanged);
      this.name.setValue("");
      this.addWidget(this.name);
      this.name.setEditable(this.menu.getSlot(0).hasItem());
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m90cc0635c1855a87, float arg1_m90cc0635c1855a87, int arg2_m90cc0635c1855a87, int arg3_m90cc0635c1855a87) {
      super.renderBg(arg0_m90cc0635c1855a87, arg1_m90cc0635c1855a87, arg2_m90cc0635c1855a87, arg3_m90cc0635c1855a87);
      arg0_m90cc0635c1855a87.blitSprite(
         RenderType::guiTextured, this.menu.getSlot(0).hasItem() ? TEXT_FIELD_SPRITE : TEXT_FIELD_DISABLED_SPRITE, this.leftPos + 59, this.topPos + 20, 110, 16
      );
   }

   @Override
   public void renderFg(GuiGraphics arg0_m177a78dfc23ee788, int arg1_m177a78dfc23ee788, int arg2_m177a78dfc23ee788, float arg3_m177a78dfc23ee788) {
      this.name.render(arg0_m177a78dfc23ee788, arg1_m177a78dfc23ee788, arg2_m177a78dfc23ee788, arg3_m177a78dfc23ee788);
   }
}

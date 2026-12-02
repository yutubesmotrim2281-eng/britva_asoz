package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BeaconScreen extends AbstractContainerScreen<BeaconMenu> {
   private static final ResourceLocation BEACON_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/beacon.png");
   static final ResourceLocation BUTTON_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_disabled");
   static final ResourceLocation BUTTON_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
   static final ResourceLocation BUTTON_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
   static final ResourceLocation BUTTON_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/button");
   static final ResourceLocation CONFIRM_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/confirm");
   static final ResourceLocation CANCEL_SPRITE = ResourceLocation.withDefaultNamespace("container/beacon/cancel");
   private static final Component PRIMARY_EFFECT_LABEL = Component.translatable("block.minecraft.beacon.primary");
   private static final Component SECONDARY_EFFECT_LABEL = Component.translatable("block.minecraft.beacon.secondary");
   private final List<BeaconScreen.BeaconButton> beaconButtons = Lists.newArrayList();
   @Nullable
   Holder<MobEffect> primary;
   @Nullable
   Holder<MobEffect> secondary;

   void updateButtons() {
      int local1_1_m6c3f7b4eef155de4 = this.menu.getLevels();
      this.beaconButtons.forEach(arg1_m26c90daf81c0bd96 -> arg1_m26c90daf81c0bd96.updateStatus(local1_1_m6c3f7b4eef155de4));
   }

   public BeaconScreen(final BeaconMenu arg0_medbaf74faeaf5535, Inventory arg1_medbaf74faeaf5535, Component arg2_medbaf74faeaf5535) {
      super(arg0_medbaf74faeaf5535, arg1_medbaf74faeaf5535, arg2_medbaf74faeaf5535);
      this.imageWidth = 230;
      this.imageHeight = 219;
      arg0_medbaf74faeaf5535.addSlotListener(new ContainerListener() {
         @Override
         public void dataChanged(AbstractContainerMenu arg0_m59d85392b1909589, int arg1_m59d85392b1909589, int arg2_m59d85392b1909589) {
            BeaconScreen.this.primary = arg0_medbaf74faeaf5535.getPrimaryEffect();
            BeaconScreen.this.secondary = arg0_medbaf74faeaf5535.getSecondaryEffect();
         }

         @Override
         public void slotChanged(AbstractContainerMenu arg0_m07d0e9b9b9b90d9c, int arg1_m07d0e9b9b9b90d9c, ItemStack arg2_m07d0e9b9b9b90d9c) {
         }
      });
   }

   @Override
   protected void init() {
      super.init();
      this.beaconButtons.clear();
      this.addBeaconButton(new BeaconScreen.BeaconConfirmButton(this.leftPos + 164, this.topPos + 107));
      this.addBeaconButton(new BeaconScreen.BeaconCancelButton(this.leftPos + 190, this.topPos + 107));

      for (int local1_1_m28c70f4753109a40 = 0; local1_1_m28c70f4753109a40 <= 2; local1_1_m28c70f4753109a40++) {
         int local2_2_m28c70f4753109a40 = BeaconBlockEntity.BEACON_EFFECTS.get(local1_1_m28c70f4753109a40).size();
         int local3_3_m28c70f4753109a40 = local2_2_m28c70f4753109a40 * 22 + (local2_2_m28c70f4753109a40 - 1) * 2;

         for (int local4_4_m28c70f4753109a40 = 0; local4_4_m28c70f4753109a40 < local2_2_m28c70f4753109a40; local4_4_m28c70f4753109a40++) {
            Holder<MobEffect> local5_5_m28c70f4753109a40 = BeaconBlockEntity.BEACON_EFFECTS.get(local1_1_m28c70f4753109a40).get(local4_4_m28c70f4753109a40);
            BeaconScreen.BeaconPowerButton local6_6_m28c70f4753109a40 = new BeaconScreen.BeaconPowerButton(
               this.leftPos + 76 + local4_4_m28c70f4753109a40 * 24 - local3_3_m28c70f4753109a40 / 2,
               this.topPos + 22 + local1_1_m28c70f4753109a40 * 25,
               local5_5_m28c70f4753109a40,
               true,
               local1_1_m28c70f4753109a40
            );
            local6_6_m28c70f4753109a40.active = false;
            this.addBeaconButton(local6_6_m28c70f4753109a40);
         }
      }

      int local1_10_m28c70f4753109a40 = 3;
      int local2_11_m28c70f4753109a40 = BeaconBlockEntity.BEACON_EFFECTS.get(3).size() + 1;
      int local3_12_m28c70f4753109a40 = local2_11_m28c70f4753109a40 * 22 + (local2_11_m28c70f4753109a40 - 1) * 2;

      for (int local4_13_m28c70f4753109a40 = 0; local4_13_m28c70f4753109a40 < local2_11_m28c70f4753109a40 - 1; local4_13_m28c70f4753109a40++) {
         Holder<MobEffect> local5_14_m28c70f4753109a40 = BeaconBlockEntity.BEACON_EFFECTS.get(3).get(local4_13_m28c70f4753109a40);
         BeaconScreen.BeaconPowerButton local6_15_m28c70f4753109a40 = new BeaconScreen.BeaconPowerButton(
            this.leftPos + 167 + local4_13_m28c70f4753109a40 * 24 - local3_12_m28c70f4753109a40 / 2, this.topPos + 47, local5_14_m28c70f4753109a40, false, 3
         );
         local6_15_m28c70f4753109a40.active = false;
         this.addBeaconButton(local6_15_m28c70f4753109a40);
      }

      Holder<MobEffect> local4_18_m28c70f4753109a40 = BeaconBlockEntity.BEACON_EFFECTS.get(0).get(0);
      BeaconScreen.BeaconPowerButton local5_19_m28c70f4753109a40 = new BeaconScreen.BeaconUpgradePowerButton(
         this.leftPos + 167 + (local2_11_m28c70f4753109a40 - 1) * 24 - local3_12_m28c70f4753109a40 / 2, this.topPos + 47, local4_18_m28c70f4753109a40
      );
      local5_19_m28c70f4753109a40.visible = false;
      this.addBeaconButton(local5_19_m28c70f4753109a40);
   }

   @Override
   public void containerTick() {
      super.containerTick();
      this.updateButtons();
   }

   @Override
   protected void renderLabels(GuiGraphics arg0_m7f3d3fec723e2716, int arg1_m7f3d3fec723e2716, int arg2_m7f3d3fec723e2716) {
      arg0_m7f3d3fec723e2716.drawCenteredString(this.font, PRIMARY_EFFECT_LABEL, 62, 10, 14737632);
      arg0_m7f3d3fec723e2716.drawCenteredString(this.font, SECONDARY_EFFECT_LABEL, 169, 10, 14737632);
   }

   private <T extends AbstractWidget & BeaconScreen.BeaconButton> void addBeaconButton(T arg0_m3c7a4b0845dc7265) {
      this.addRenderableWidget(arg0_m3c7a4b0845dc7265);
      this.beaconButtons.add(arg0_m3c7a4b0845dc7265);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_me9421915779e9a97, float arg1_me9421915779e9a97, int arg2_me9421915779e9a97, int arg3_me9421915779e9a97) {
      int local5_1_me9421915779e9a97 = (this.width - this.imageWidth) / 2;
      int local6_2_me9421915779e9a97 = (this.height - this.imageHeight) / 2;
      arg0_me9421915779e9a97.blit(
         RenderType::guiTextured,
         BEACON_LOCATION,
         local5_1_me9421915779e9a97,
         local6_2_me9421915779e9a97,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         256,
         256
      );
      arg0_me9421915779e9a97.pose().pushPose();
      arg0_me9421915779e9a97.pose().translate(0.0F, 0.0F, 100.0F);
      arg0_me9421915779e9a97.renderItem(new ItemStack(Items.NETHERITE_INGOT), local5_1_me9421915779e9a97 + 20, local6_2_me9421915779e9a97 + 109);
      arg0_me9421915779e9a97.renderItem(new ItemStack(Items.EMERALD), local5_1_me9421915779e9a97 + 41, local6_2_me9421915779e9a97 + 109);
      arg0_me9421915779e9a97.renderItem(new ItemStack(Items.DIAMOND), local5_1_me9421915779e9a97 + 41 + 22, local6_2_me9421915779e9a97 + 109);
      arg0_me9421915779e9a97.renderItem(new ItemStack(Items.GOLD_INGOT), local5_1_me9421915779e9a97 + 42 + 44, local6_2_me9421915779e9a97 + 109);
      arg0_me9421915779e9a97.renderItem(new ItemStack(Items.IRON_INGOT), local5_1_me9421915779e9a97 + 42 + 66, local6_2_me9421915779e9a97 + 109);
      arg0_me9421915779e9a97.pose().popPose();
   }

   @Override
   public void render(GuiGraphics arg0_ma372875c566441e8, int arg1_ma372875c566441e8, int arg2_ma372875c566441e8, float arg3_ma372875c566441e8) {
      super.render(arg0_ma372875c566441e8, arg1_ma372875c566441e8, arg2_ma372875c566441e8, arg3_ma372875c566441e8);
      this.renderTooltip(arg0_ma372875c566441e8, arg1_ma372875c566441e8, arg2_ma372875c566441e8);
   }

   @OnlyIn(Dist.CLIENT)
   interface BeaconButton {
      void updateStatus(int var1);
   }

   @OnlyIn(Dist.CLIENT)
   class BeaconCancelButton extends BeaconScreen.BeaconSpriteScreenButton {
      @Override
      public void updateStatus(int arg0_md28e50ac4f289b80) {
      }

      @Override
      public void onPress() {
         BeaconScreen.this.minecraft.player.closeContainer();
      }

      public BeaconCancelButton(int arg1_m8759dd207cee7104, int arg2_m8759dd207cee7104) {
         super(arg1_m8759dd207cee7104, arg2_m8759dd207cee7104, BeaconScreen.CANCEL_SPRITE, CommonComponents.GUI_CANCEL);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class BeaconConfirmButton extends BeaconScreen.BeaconSpriteScreenButton {
      @Override
      public void onPress() {
         BeaconScreen.this.minecraft
            .getConnection()
            .send(new ServerboundSetBeaconPacket(Optional.ofNullable(BeaconScreen.this.primary), Optional.ofNullable(BeaconScreen.this.secondary)));
         BeaconScreen.this.minecraft.player.closeContainer();
      }

      @Override
      public void updateStatus(int arg0_ma8b61260e011e81b) {
         this.active = BeaconScreen.this.menu.hasPayment() && BeaconScreen.this.primary != null;
      }

      public BeaconConfirmButton(int arg1_m00ffee45a8169439, int arg2_m00ffee45a8169439) {
         super(arg1_m00ffee45a8169439, arg2_m00ffee45a8169439, BeaconScreen.CONFIRM_SPRITE, CommonComponents.GUI_DONE);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class BeaconPowerButton extends BeaconScreen.BeaconScreenButton {
      private final boolean isPrimary;
      protected final int tier;
      private Holder<MobEffect> effect;
      private TextureAtlasSprite sprite;

      protected MutableComponent createEffectDescription(Holder<MobEffect> arg0_m2de1bbca5faa4662) {
         return Component.translatable(arg0_m2de1bbca5faa4662.value().getDescriptionId());
      }

      @Override
      public void updateStatus(int arg0_m6f461dbe1175b87c) {
         this.active = this.tier < arg0_m6f461dbe1175b87c;
         this.setSelected(this.effect.equals(this.isPrimary ? BeaconScreen.this.primary : BeaconScreen.this.secondary));
      }

      @Override
      protected void renderIcon(GuiGraphics arg0_mc91b3818c9ac9731) {
         arg0_mc91b3818c9ac9731.blitSprite(RenderType::guiTextured, this.sprite, this.getX() + 2, this.getY() + 2, 18, 18);
      }

      @Override
      protected MutableComponent createNarrationMessage() {
         return this.createEffectDescription(this.effect);
      }

      public BeaconPowerButton(
         int arg1_meb3e3693bdb51b60,
         int arg2_meb3e3693bdb51b60,
         Holder<MobEffect> arg3_meb3e3693bdb51b60,
         boolean arg4_meb3e3693bdb51b60,
         int arg5_meb3e3693bdb51b60
      ) {
         super(arg1_meb3e3693bdb51b60, arg2_meb3e3693bdb51b60);
         this.isPrimary = arg4_meb3e3693bdb51b60;
         this.tier = arg5_meb3e3693bdb51b60;
         this.setEffect(arg3_meb3e3693bdb51b60);
      }

      protected void setEffect(Holder<MobEffect> arg0_mce059f3f0fc65572) {
         this.effect = arg0_mce059f3f0fc65572;
         this.sprite = Minecraft.getInstance().getMobEffectTextures().get(arg0_mce059f3f0fc65572);
         this.setTooltip(Tooltip.create(this.createEffectDescription(arg0_mce059f3f0fc65572), null));
      }

      @Override
      public void onPress() {
         if (!this.isSelected()) {
            if (this.isPrimary) {
               BeaconScreen.this.primary = this.effect;
            } else {
               BeaconScreen.this.secondary = this.effect;
            }

            BeaconScreen.this.updateButtons();
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   abstract static class BeaconScreenButton extends AbstractButton implements BeaconScreen.BeaconButton {
      private boolean selected;

      public void setSelected(boolean arg0_m0adfaa9680963380) {
         this.selected = arg0_m0adfaa9680963380;
      }

      @Override
      public void updateWidgetNarration(NarrationElementOutput arg0_md869902a0b130a4d) {
         this.defaultButtonNarrationText(arg0_md869902a0b130a4d);
      }

      protected abstract void renderIcon(GuiGraphics var1);

      protected BeaconScreenButton(int arg0_m529d560e00475908, int arg1_m529d560e00475908, Component arg2_m529d560e00475908) {
         super(arg0_m529d560e00475908, arg1_m529d560e00475908, 22, 22, arg2_m529d560e00475908);
      }

      public boolean isSelected() {
         return this.selected;
      }

      protected BeaconScreenButton(int arg0_m5c5929ef21c51c06, int arg1_m5c5929ef21c51c06) {
         super(arg0_m5c5929ef21c51c06, arg1_m5c5929ef21c51c06, 22, 22, CommonComponents.EMPTY);
      }

      @Override
      public void renderWidget(GuiGraphics arg0_m9f1c59cd7b869513, int arg1_m9f1c59cd7b869513, int arg2_m9f1c59cd7b869513, float arg3_m9f1c59cd7b869513) {
         ResourceLocation local5_1_m9f1c59cd7b869513;
         if (!this.active) {
            local5_1_m9f1c59cd7b869513 = BeaconScreen.BUTTON_DISABLED_SPRITE;
         } else if (this.selected) {
            local5_1_m9f1c59cd7b869513 = BeaconScreen.BUTTON_SELECTED_SPRITE;
         } else if (this.isHoveredOrFocused()) {
            local5_1_m9f1c59cd7b869513 = BeaconScreen.BUTTON_HIGHLIGHTED_SPRITE;
         } else {
            local5_1_m9f1c59cd7b869513 = BeaconScreen.BUTTON_SPRITE;
         }

         arg0_m9f1c59cd7b869513.blitSprite(RenderType::guiTextured, local5_1_m9f1c59cd7b869513, this.getX(), this.getY(), this.width, this.height);
         this.renderIcon(arg0_m9f1c59cd7b869513);
      }
   }

   @OnlyIn(Dist.CLIENT)
   abstract static class BeaconSpriteScreenButton extends BeaconScreen.BeaconScreenButton {
      private final ResourceLocation sprite;

      protected BeaconSpriteScreenButton(
         int arg0_m57e06b591565d829, int arg1_m57e06b591565d829, ResourceLocation arg2_m57e06b591565d829, Component arg3_m57e06b591565d829
      ) {
         super(arg0_m57e06b591565d829, arg1_m57e06b591565d829, arg3_m57e06b591565d829);
         this.sprite = arg2_m57e06b591565d829;
      }

      @Override
      protected void renderIcon(GuiGraphics arg0_m97ec271569d533b6) {
         arg0_m97ec271569d533b6.blitSprite(RenderType::guiTextured, this.sprite, this.getX() + 2, this.getY() + 2, 18, 18);
      }
   }

   @OnlyIn(Dist.CLIENT)
   class BeaconUpgradePowerButton extends BeaconScreen.BeaconPowerButton {
      public BeaconUpgradePowerButton(int arg1_mb88f775a619326f8, int arg2_mb88f775a619326f8, Holder<MobEffect> arg3_mb88f775a619326f8) {
         super(arg1_mb88f775a619326f8, arg2_mb88f775a619326f8, arg3_mb88f775a619326f8, false, 3);
      }

      @Override
      public void updateStatus(int arg0_mf2b0053b6bc34a5e) {
         if (BeaconScreen.this.primary != null) {
            this.visible = true;
            this.setEffect(BeaconScreen.this.primary);
            super.updateStatus(arg0_mf2b0053b6bc34a5e);
         } else {
            this.visible = false;
         }
      }

      @Override
      protected MutableComponent createEffectDescription(Holder<MobEffect> arg0_ma7e697987e8990bd) {
         return Component.translatable(arg0_ma7e697987e8990bd.value().getDescriptionId()).append(" II");
      }
   }
}

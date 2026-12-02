package net.minecraft.client.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class LockIconButton extends Button {
   private boolean locked;

   @Override
   public void renderWidget(GuiGraphics arg0_m5e3835c62a4c6401, int arg1_m5e3835c62a4c6401, int arg2_m5e3835c62a4c6401, float arg3_m5e3835c62a4c6401) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         float local5_1_m5e3835c62a4c6401 = sg.VanillaUiSkinRenderer.updateHover(this, sg.VanillaUiSkinRenderer.isHoverHighlighted(this));
         sg.VanillaUiSkinRenderer.drawControlPanel(this.getX(), this.getY(), this.width, this.height, this.active ? 1.0F : 0.55F, local5_1_m5e3835c62a4c6401);
         sg.VanillaUiSkinRenderer.drawLockIcon(this.getX(), this.getY(), this.width, this.height, this.locked, this.active);
      } else {
         LockIconButton.Icon local5_7_m5e3835c62a4c6401;
         if (!this.active) {
            local5_7_m5e3835c62a4c6401 = this.locked ? LockIconButton.Icon.LOCKED_DISABLED : LockIconButton.Icon.UNLOCKED_DISABLED;
         } else if (this.isHoveredOrFocused()) {
            local5_7_m5e3835c62a4c6401 = this.locked ? LockIconButton.Icon.LOCKED_HOVER : LockIconButton.Icon.UNLOCKED_HOVER;
         } else {
            local5_7_m5e3835c62a4c6401 = this.locked ? LockIconButton.Icon.LOCKED : LockIconButton.Icon.UNLOCKED;
         }

         arg0_m5e3835c62a4c6401.blitSprite(RenderType::guiTextured, local5_7_m5e3835c62a4c6401.sprite, this.getX(), this.getY(), this.width, this.height);
      }
   }

   public void setLocked(boolean arg0_mc26db7782bd0b73a) {
      this.locked = arg0_mc26db7782bd0b73a;
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      return CommonComponents.joinForNarration(
         super.createNarrationMessage(),
         this.isLocked()
            ? Component.translatable("narrator.button.difficulty_lock.locked")
            : Component.translatable("narrator.button.difficulty_lock.unlocked")
      );
   }

   public boolean isLocked() {
      return this.locked;
   }

   public LockIconButton(int arg0_ma0362501a39f904d, int arg1_ma0362501a39f904d, Button.OnPress arg2_ma0362501a39f904d) {
      super(
         arg0_ma0362501a39f904d,
         arg1_ma0362501a39f904d,
         20,
         20,
         Component.translatable("narrator.button.difficulty_lock"),
         arg2_ma0362501a39f904d,
         DEFAULT_NARRATION
      );
   }

   @OnlyIn(Dist.CLIENT)
   enum Icon {
      LOCKED(ResourceLocation.withDefaultNamespace("widget/locked_button")),
      LOCKED_HOVER(ResourceLocation.withDefaultNamespace("widget/locked_button_highlighted")),
      LOCKED_DISABLED(ResourceLocation.withDefaultNamespace("widget/locked_button_disabled")),
      UNLOCKED(ResourceLocation.withDefaultNamespace("widget/unlocked_button")),
      UNLOCKED_HOVER(ResourceLocation.withDefaultNamespace("widget/unlocked_button_highlighted")),
      UNLOCKED_DISABLED(ResourceLocation.withDefaultNamespace("widget/unlocked_button_disabled"));

      final ResourceLocation sprite;

      Icon(ResourceLocation var3) {
         this.sprite = var3;
      }
   }
}

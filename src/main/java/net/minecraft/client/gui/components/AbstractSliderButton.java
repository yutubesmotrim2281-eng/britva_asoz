package net.minecraft.client.gui.components;

import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.UiStyleMath;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractSliderButton extends AbstractWidget {
   private static final ResourceLocation SLIDER_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider");
   private static final ResourceLocation HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider_highlighted");
   private static final ResourceLocation SLIDER_HANDLE_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider_handle");
   private static final ResourceLocation SLIDER_HANDLE_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/slider_handle_highlighted");
   protected static final int TEXT_MARGIN = 2;
   private static final int HANDLE_WIDTH = 8;
   private static final int HANDLE_HALF_WIDTH = 4;
   public double value;
   private boolean canChangeValue;

   @Override
   public void onClick(double arg0_m561a1b1f51cdce5f, double arg1_m561a1b1f51cdce5f) {
      this.setValueFromMouse(arg0_m561a1b1f51cdce5f);
   }

   private ResourceLocation getSprite() {
      return this.isActive() && this.isFocused() && !this.canChangeValue ? HIGHLIGHTED_SPRITE : SLIDER_SPRITE;
   }

   @Override
   protected void onDrag(double arg0_m6eb779c89f0b6597, double arg1_m6eb779c89f0b6597, double arg2_m6eb779c89f0b6597, double arg3_m6eb779c89f0b6597) {
      this.setValueFromMouse(arg0_m6eb779c89f0b6597);
      super.onDrag(arg0_m6eb779c89f0b6597, arg1_m6eb779c89f0b6597, arg2_m6eb779c89f0b6597, arg3_m6eb779c89f0b6597);
   }

   private void setValueFromMouse(double arg0_ma61cd1fd102efe4e) {
      if (this.britvaRow != 0) {
         double local3_1_ma61cd1fd102efe4e = sg.VanillaUiSkinRenderer.rowPadding();
         this.setValue((arg0_ma61cd1fd102efe4e - (this.getX() + local3_1_ma61cd1fd102efe4e)) / (this.width - local3_1_ma61cd1fd102efe4e * 2.0));
      } else {
         this.setValue((arg0_ma61cd1fd102efe4e - (this.getX() + 4)) / (this.width - 8));
      }
   }

   @Override
   public void onRelease(double arg0_m1e9fa6c207a2dad4, double arg1_m1e9fa6c207a2dad4) {
      super.playDownSound(Minecraft.getInstance().getSoundManager());
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m3ce8495c7d8dfc97, int arg1_m3ce8495c7d8dfc97, int arg2_m3ce8495c7d8dfc97, float arg3_m3ce8495c7d8dfc97) {
      Minecraft local5_1_m3ce8495c7d8dfc97 = Minecraft.getInstance();
      if (sg.VanillaUiSkinRenderer.isActive() && this.britvaRow != 0) {
         sg.VanillaUiSkinRenderer.drawSliderRow(this, this.value, this.getMessage());
      } else if (sg.VanillaUiSkinRenderer.isActive()) {
         float local6_3_m3ce8495c7d8dfc97 = sg.VanillaUiSkinRenderer.updateHover(this, sg.VanillaUiSkinRenderer.isHoverHighlighted(this));
         sg.VanillaUiSkinRenderer.drawSliderTrack(
            this.getX(), this.getY(), this.width, this.height, (float)this.value, this.alpha * (this.active ? 1.0F : 0.55F), local6_3_m3ce8495c7d8dfc97
         );
         String local7_6_m3ce8495c7d8dfc97 = this.getMessage().getString();
         int local8_7_m3ce8495c7d8dfc97 = local7_6_m3ce8495c7d8dfc97.lastIndexOf(": ");
         int local9_8_m3ce8495c7d8dfc97 = sg.VanillaUiSkinRenderer.widgetTextColor(this, this.alpha);
         if (local8_7_m3ce8495c7d8dfc97 > 0 && this.width >= 90) {
            sg.VanillaUiSkinRenderer.drawLabelValue(
               Component.literal(local7_6_m3ce8495c7d8dfc97.substring(0, local8_7_m3ce8495c7d8dfc97)),
               Component.literal(local7_6_m3ce8495c7d8dfc97.substring(local8_7_m3ce8495c7d8dfc97 + 2)),
               this.getX(),
               this.getY(),
               this.width,
               this.height,
               sg.UiStyleMath.scaleAlpha(-3551014, this.alpha),
               local9_8_m3ce8495c7d8dfc97
            );
         } else {
            sg.VanillaUiSkinRenderer.drawComponentInBounds(this.getMessage(), this.getX() + 4.0F, this.getY(), this.width - 8.0F, this.height, local9_8_m3ce8495c7d8dfc97, 0);
         }
      } else {
         arg0_m3ce8495c7d8dfc97.blitSprite(
            RenderType::guiTextured, this.getSprite(), this.getX(), this.getY(), this.getWidth(), this.getHeight(), ARGB.white(this.alpha)
         );
         arg0_m3ce8495c7d8dfc97.blitSprite(
            RenderType::guiTextured,
            this.getHandleSprite(),
            this.getX() + (int)(this.value * (this.width - 8)),
            this.getY(),
            8,
            this.getHeight(),
            ARGB.white(this.alpha)
         );
         int local6_14_m3ce8495c7d8dfc97 = this.active ? 16777215 : 10526880;
         this.renderScrollingString(
            arg0_m3ce8495c7d8dfc97, local5_1_m3ce8495c7d8dfc97.font, 2, local6_14_m3ce8495c7d8dfc97 | Mth.ceil(this.alpha * 255.0F) << 24
         );
      }
   }

   private ResourceLocation getHandleSprite() {
      return this.isActive() && (this.isHovered || this.canChangeValue) ? SLIDER_HANDLE_HIGHLIGHTED_SPRITE : SLIDER_HANDLE_SPRITE;
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_m28e589f2b55ccfd2) {
      arg0_m28e589f2b55ccfd2.add(NarratedElementType.TITLE, this.createNarrationMessage());
      if (this.active) {
         if (this.isFocused()) {
            arg0_m28e589f2b55ccfd2.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.focused"));
         } else {
            arg0_m28e589f2b55ccfd2.add(NarratedElementType.USAGE, Component.translatable("narration.slider.usage.hovered"));
         }
      }
   }

   public abstract void updateMessage();

   private void setValue(double arg0_mafcc3f591c3ac3d4) {
      double local3_1_mafcc3f591c3ac3d4 = this.value;
      this.value = Mth.clamp(arg0_mafcc3f591c3ac3d4, 0.0, 1.0);
      if (local3_1_mafcc3f591c3ac3d4 != this.value) {
         this.applyValue();
      }

      this.updateMessage();
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      return Component.translatable("gui.narrate.slider", this.getMessage());
   }

   @Override
   public boolean keyPressed(int arg0_m4079a0b61bf741e6, int arg1_m4079a0b61bf741e6, int arg2_m4079a0b61bf741e6) {
      if (CommonInputs.selected(arg0_m4079a0b61bf741e6)) {
         this.canChangeValue = !this.canChangeValue;
         return true;
      }

      if (this.canChangeValue) {
         boolean local4_6_m4079a0b61bf741e6 = arg0_m4079a0b61bf741e6 == 263;
         if (local4_6_m4079a0b61bf741e6 || arg0_m4079a0b61bf741e6 == 262) {
            float local5_10_m4079a0b61bf741e6 = local4_6_m4079a0b61bf741e6 ? -1.0F : 1.0F;
            this.setValue(this.value + local5_10_m4079a0b61bf741e6 / (this.width - 8));
            return true;
         }
      }

      return false;
   }

   protected abstract void applyValue();

   @Override
   public void playDownSound(SoundManager arg0_m5c8f0f1426c1f455) {
   }

   @Override
   public void setFocused(boolean arg0_m57649e0d3ec9b98e) {
      super.setFocused(arg0_m57649e0d3ec9b98e);
      if (!arg0_m57649e0d3ec9b98e) {
         this.canChangeValue = false;
      } else {
         InputType local2_2_m57649e0d3ec9b98e = Minecraft.getInstance().getLastInputType();
         if (local2_2_m57649e0d3ec9b98e == InputType.MOUSE || local2_2_m57649e0d3ec9b98e == InputType.KEYBOARD_TAB) {
            this.canChangeValue = true;
         }
      }
   }

   public AbstractSliderButton(
      int arg0_mcb19ca8958fe7aba,
      int arg1_mcb19ca8958fe7aba,
      int arg2_mcb19ca8958fe7aba,
      int arg3_mcb19ca8958fe7aba,
      Component arg4_mcb19ca8958fe7aba,
      double arg5_mcb19ca8958fe7aba
   ) {
      super(arg0_mcb19ca8958fe7aba, arg1_mcb19ca8958fe7aba, arg2_mcb19ca8958fe7aba, arg3_mcb19ca8958fe7aba, arg4_mcb19ca8958fe7aba);
      this.value = arg5_mcb19ca8958fe7aba;
   }
}

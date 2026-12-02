package net.minecraft.client.gui.components;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class Checkbox extends AbstractButton {
   private static final ResourceLocation CHECKBOX_SELECTED_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox_selected_highlighted");
   private static final ResourceLocation CHECKBOX_SELECTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox_selected");
   private static final ResourceLocation CHECKBOX_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox_highlighted");
   private static final ResourceLocation CHECKBOX_SPRITE = ResourceLocation.withDefaultNamespace("widget/checkbox");
   private static final int TEXT_COLOR = 14737632;
   private static final int SPACING = 4;
   private static final int BOX_PADDING = 8;
   private boolean selected;
   private final Checkbox.OnValueChange onValueChange;
   private final MultiLineTextWidget textWidget;

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_mb0eeae7bd6df779f) {
      arg0_mb0eeae7bd6df779f.add(NarratedElementType.TITLE, this.createNarrationMessage());
      if (this.active) {
         if (this.isFocused()) {
            arg0_mb0eeae7bd6df779f.add(NarratedElementType.USAGE, Component.translatable("narration.checkbox.usage.focused"));
         } else {
            arg0_mb0eeae7bd6df779f.add(NarratedElementType.USAGE, Component.translatable("narration.checkbox.usage.hovered"));
         }
      }
   }

   Checkbox(
      int arg0_m5841db9a54b2f9a1,
      int arg1_m5841db9a54b2f9a1,
      int arg2_m5841db9a54b2f9a1,
      Component arg3_m5841db9a54b2f9a1,
      Font arg4_m5841db9a54b2f9a1,
      boolean arg5_m5841db9a54b2f9a1,
      Checkbox.OnValueChange arg6_m5841db9a54b2f9a1
   ) {
      super(arg0_m5841db9a54b2f9a1, arg1_m5841db9a54b2f9a1, 0, 0, arg3_m5841db9a54b2f9a1);
      this.width = this.getAdjustedWidth(arg2_m5841db9a54b2f9a1, arg3_m5841db9a54b2f9a1, arg4_m5841db9a54b2f9a1);
      this.textWidget = new MultiLineTextWidget(arg3_m5841db9a54b2f9a1, arg4_m5841db9a54b2f9a1).setMaxWidth(this.width).setColor(14737632);
      this.height = this.getAdjustedHeight(arg4_m5841db9a54b2f9a1);
      this.selected = arg5_m5841db9a54b2f9a1;
      this.onValueChange = arg6_m5841db9a54b2f9a1;
   }

   static int getDefaultWidth(Component arg0_m7d4a29701ae95169, Font arg1_m7d4a29701ae95169) {
      return getBoxSize(arg1_m7d4a29701ae95169) + 4 + arg1_m7d4a29701ae95169.width(arg0_m7d4a29701ae95169);
   }

   private int getAdjustedHeight(Font arg0_mea387c9dfce8e37c) {
      return Math.max(getBoxSize(arg0_mea387c9dfce8e37c), this.textWidget.getHeight());
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m8002d6c097d7376d, int arg1_m8002d6c097d7376d, int arg2_m8002d6c097d7376d, float arg3_m8002d6c097d7376d) {
      Minecraft local5_1_m8002d6c097d7376d = Minecraft.getInstance();
      Font local6_2_m8002d6c097d7376d = local5_1_m8002d6c097d7376d.font;
      if (sg.VanillaUiSkinRenderer.isActive()) {
         int local7_3_m8002d6c097d7376d = getBoxSize(local6_2_m8002d6c097d7376d);
         float local8_4_m8002d6c097d7376d = sg.VanillaUiSkinRenderer.updateHover(this, sg.VanillaUiSkinRenderer.isHoverHighlighted(this));
         float local9_5_m8002d6c097d7376d = local7_3_m8002d6c097d7376d - 4.0F;
         sg.VanillaUiSkinRenderer.drawRadioIcon(
            this.getX() + 2.0F,
            this.getY() + 2.0F,
            local9_5_m8002d6c097d7376d,
            this.selected,
            this.alpha * (this.active ? 1.0F : 0.55F),
            local8_4_m8002d6c097d7376d
         );
         this.textWidget
            .setPosition(this.getX() + local7_3_m8002d6c097d7376d + 4, this.getY() + local7_3_m8002d6c097d7376d / 2 - this.textWidget.getHeight() / 2);
         this.textWidget.renderWidget(arg0_m8002d6c097d7376d, arg1_m8002d6c097d7376d, arg2_m8002d6c097d7376d, arg3_m8002d6c097d7376d);
      } else {
         ResourceLocation local7_11_m8002d6c097d7376d;
         if (this.selected) {
            local7_11_m8002d6c097d7376d = this.isFocused() ? CHECKBOX_SELECTED_HIGHLIGHTED_SPRITE : CHECKBOX_SELECTED_SPRITE;
         } else {
            local7_11_m8002d6c097d7376d = this.isFocused() ? CHECKBOX_HIGHLIGHTED_SPRITE : CHECKBOX_SPRITE;
         }

         int local8_16_m8002d6c097d7376d = getBoxSize(local6_2_m8002d6c097d7376d);
         arg0_m8002d6c097d7376d.blitSprite(
            RenderType::guiTextured,
            local7_11_m8002d6c097d7376d,
            this.getX(),
            this.getY(),
            local8_16_m8002d6c097d7376d,
            local8_16_m8002d6c097d7376d,
            ARGB.white(this.alpha)
         );
         int local9_17_m8002d6c097d7376d = this.getX() + local8_16_m8002d6c097d7376d + 4;
         int local10_18_m8002d6c097d7376d = this.getY() + local8_16_m8002d6c097d7376d / 2 - this.textWidget.getHeight() / 2;
         this.textWidget.setPosition(local9_17_m8002d6c097d7376d, local10_18_m8002d6c097d7376d);
         this.textWidget.renderWidget(arg0_m8002d6c097d7376d, arg1_m8002d6c097d7376d, arg2_m8002d6c097d7376d, arg3_m8002d6c097d7376d);
      }
   }

   public static Checkbox.Builder builder(Component arg0_m2ec49d0a9c738f4d, Font arg1_m2ec49d0a9c738f4d) {
      return new Checkbox.Builder(arg0_m2ec49d0a9c738f4d, arg1_m2ec49d0a9c738f4d);
   }

   public static int getBoxSize(Font arg0_md25aa44737d38056) {
      return 17;
   }

   public boolean selected() {
      return this.selected;
   }

   private int getAdjustedWidth(int arg0_m147d128bedd201f3, Component arg1_m147d128bedd201f3, Font arg2_m147d128bedd201f3) {
      return Math.min(getDefaultWidth(arg1_m147d128bedd201f3, arg2_m147d128bedd201f3), arg0_m147d128bedd201f3);
   }

   @Override
   public void onPress() {
      this.selected = !this.selected;
      this.onValueChange.onValueChange(this, this.selected);
   }

   @OnlyIn(Dist.CLIENT)
   public static class Builder {
      private final Component message;
      private final Font font;
      private int maxWidth;
      private int x = 0;
      private int y = 0;
      private Checkbox.OnValueChange onValueChange = Checkbox.OnValueChange.NOP;
      private boolean selected = false;
      @Nullable
      private OptionInstance<Boolean> option = null;
      @Nullable
      private Tooltip tooltip = null;

      Builder(Component arg0_mf51aae92ece703bb, Font arg1_mf51aae92ece703bb) {
         this.message = arg0_mf51aae92ece703bb;
         this.font = arg1_mf51aae92ece703bb;
         this.maxWidth = Checkbox.getDefaultWidth(arg0_mf51aae92ece703bb, arg1_mf51aae92ece703bb);
      }

      public Checkbox.Builder selected(OptionInstance<Boolean> arg0_m438d9d8b0ae69967) {
         this.option = arg0_m438d9d8b0ae69967;
         this.selected = arg0_m438d9d8b0ae69967.get();
         return this;
      }

      public Checkbox.Builder selected(boolean arg0_m48a6246fc9178a12) {
         this.selected = arg0_m48a6246fc9178a12;
         this.option = null;
         return this;
      }

      public Checkbox.Builder maxWidth(int arg0_m93e989a5403fe7b2) {
         this.maxWidth = arg0_m93e989a5403fe7b2;
         return this;
      }

      public Checkbox build() {
         Checkbox.OnValueChange local1_3_m79518ba210e65427 = this.option == null ? this.onValueChange : (arg0_m55e3e7147630e5a1, arg1_m55e3e7147630e5a1) -> {
            this.option.set(arg1_m55e3e7147630e5a1);
            this.onValueChange.onValueChange(arg0_m55e3e7147630e5a1, arg1_m55e3e7147630e5a1);
         };
         Checkbox local2_4_m79518ba210e65427 = new Checkbox(this.x, this.y, this.maxWidth, this.message, this.font, this.selected, local1_3_m79518ba210e65427);
         local2_4_m79518ba210e65427.setTooltip(this.tooltip);
         return local2_4_m79518ba210e65427;
      }

      public Checkbox.Builder tooltip(Tooltip arg0_m25b8f9c5605022a1) {
         this.tooltip = arg0_m25b8f9c5605022a1;
         return this;
      }

      public Checkbox.Builder pos(int arg0_m0779043903f18d13, int arg1_m0779043903f18d13) {
         this.x = arg0_m0779043903f18d13;
         this.y = arg1_m0779043903f18d13;
         return this;
      }

      public Checkbox.Builder onValueChange(Checkbox.OnValueChange arg0_m5133494b7a523471) {
         this.onValueChange = arg0_m5133494b7a523471;
         return this;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface OnValueChange {
      Checkbox.OnValueChange NOP = (arg0_m231207986e0faab9, arg1_m231207986e0faab9) -> {};

      void onValueChange(Checkbox var1, boolean var2);
   }
}

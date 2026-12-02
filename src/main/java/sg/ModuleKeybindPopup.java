package sg;

import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import britva.client.util.input.KeyNames;
import net.minecraft.client.gui.GuiGraphics;

public final class ModuleKeybindPopup extends sg.ClickGuiPanel {
   private final Animation visibilityAnimation;
   private final Animation boundAnimation;
   private final Animation toggleAnimation;
   private final Animation holdAnimation;
   private final sg.UiOpacityLayer revealTransform;
   private Module module;
   private float x;
   private float y;
   private float transformCenterX;
   private float transformCenterY;
   private float transformScale;
   private int previousKeybind;
   private boolean previousHoldMode;
   private boolean listening;
   private boolean closing;
   private static final long VISIBILITY_DURATION = 180L;
   private static final long BOUND_DURATION = 140L;
   private static final long TOGGLE_DURATION = 160L;
   private static final long HOLD_DURATION = 160L;
   private static final float ANCHOR_OFFSET_X = 8.0F;
   private static final float ANCHOR_OFFSET_Y = 8.0F;
   private static final float CLOSE_ALPHA_THRESHOLD = 0.01F;
   private static final float VISIBLE_ALPHA_THRESHOLD = 0.01F;
   private static final float POPUP_WIDTH = 110.0F;
   private static final float POPUP_HEIGHT = 50.0F;
   private static final float OPEN_SCALE_DELTA = 0.11F;
   private static final float BLUR_RADIUS = 8.0F;
   private static final float BACKGROUND_RADIUS = 8.0F;
   private static final float OUTLINE_RADIUS = 8.0F;
   private static final float OUTLINE_THICKNESS = 0.5F;
   private static final float KEYBIND_OFFSET_X = 8.0F;
   private static final float KEYBIND_OFFSET_Y = 9.0F;
   private static final float KEYBIND_WIDTH_PADDING = 16.0F;
   private static final float KEYBIND_HEIGHT = 10.0F;
   private static final float TOGGLE_OFFSET_X = 8.0F;
   private static final float TOGGLE_BOTTOM_OFFSET = 25.0F;
   private static final float TOGGLE_WIDTH_PADDING = 20.0F;
   private static final float TOGGLE_HEIGHT = 17.0F;
   private static final float HOLD_OFFSET_X = 12.0F;
   private static final float HOLD_OFFSET_WIDTH_PADDING = 20.0F;
   private static final float HOLD_BOTTOM_OFFSET = 25.0F;
   private static final float HOLD_WIDTH_PADDING = 20.0F;
   private static final float HOLD_HEIGHT = 17.0F;
   private static final float CLICK_POPUP_WIDTH = 110.0F;
   private static final float CLICK_POPUP_HEIGHT = 50.0F;
   private static final float CLICK_OPEN_SCALE_DELTA = 0.11F;
   private static final float CLICK_MODE_BOTTOM_OFFSET = 25.0F;
   private static final float CLICK_MODE_WIDTH_PADDING = 20.0F;
   private static final float CLICK_KEYBIND_OFFSET_X = 8.0F;
   private static final float CLICK_KEYBIND_OFFSET_Y = 9.0F;
   private static final float CLICK_KEYBIND_WIDTH_PADDING = 16.0F;
   private static final float CLICK_KEYBIND_HEIGHT = 10.0F;
   private static final float CLICK_TOGGLE_OFFSET_X = 8.0F;
   private static final float CLICK_TOGGLE_HEIGHT = 17.0F;
   private static final float CLICK_HOLD_OFFSET_X = 12.0F;
   private static final float CLICK_HOLD_HEIGHT = 17.0F;
   private static final String LISTENING_LABEL = "...";
   private static final float KEYBIND_FONT_SIZE = 6.0F;
   private static final float KEYBIND_BADGE_PADDING = 6.0F;
   private static final float KEYBIND_SECOND_COLOR_ALPHA_PERCENT = 72.0F;
   private static final String KEYBIND_LABEL = "Keybind";
   private static final float KEYBIND_BADGE_RADIUS = 4.0F;
   private static final float KEYBIND_BADGE_OUTLINE_RADIUS = 4.0F;
   private static final float KEYBIND_BADGE_OUTLINE_THICKNESS = 0.5F;
   private static final float MODE_SECOND_COLOR_ALPHA_PERCENT = 72.0F;
   private static final String HOLD_LABEL = "Hold";
   private static final String TOGGLE_LABEL = "Toggle";
   private static final float MODE_FONT_SIZE = 6.0F;
   private static final float INACTIVE_MODE_SCALE = 0.95F;
   private static final float MODE_SCALE_DELTA = 0.05F;
   private static final float MODE_RADIUS = 4.0F;
   private static final float MODE_OUTLINE_RADIUS = 4.0F;
   private static final float MODE_OUTLINE_THICKNESS = 0.5F;
   private static final String UNBOUND_LABEL = "n/a";

   public void openFor(
      Module module, float rowX, float rowY, float rowWidth, float rowHeight
   ) {
      if (module != null) {
         this.module = module;
         this.x = rowX + rowWidth - ANCHOR_OFFSET_X;
         this.y = rowY + rowHeight - ANCHOR_OFFSET_Y;
         this.previousKeybind = module.getKeybind();
         this.previousHoldMode = module.isHoldKeybind();
         this.listening = this.closing = false;
         this.boundAnimation.snapTo(module.getKeybind() == -1 ? 0.0F : 1.0F);
         this.toggleAnimation.snapTo(module.isHoldKeybind() ? 0.0F : 1.0F);
         this.holdAnimation.snapTo(module.isHoldKeybind() ? 1.0F : 0.0F);
         this.visibilityAnimation.snapTo(0.0F);
      }
   }

   public boolean keyPressed(int key) {
      if (this.module == null || this.closing || !this.listening) {
         return false;
      }

      if (key == 256) {
         this.closeAnimated(true);
         return true;
      }

      if (key != 259 && key != 261) {
         this.setKeybind(key);
      } else {
         this.setKeybind(-1);
      }

      return true;
   }

   public void closeAnimated(boolean restorePrevious) {
      if (this.module != null && restorePrevious && this.listening) {
         this.module.setKeybind(this.previousKeybind);
         this.module.setHoldKeybind(this.previousHoldMode);
      }

      if (this.module != null) {
         this.closing = true;
         this.listening = false;
      }
   }

   public boolean isOpen() {
      return this.module != null;
   }

   public void closeImmediately(boolean restorePrevious) {
      if (this.module != null && restorePrevious && this.listening) {
         this.module.setKeybind(this.previousKeybind);
         this.module.setHoldKeybind(this.previousHoldMode);
      }

      this.module = null;
      this.closing = false;
      this.listening = false;
      this.visibilityAnimation.snapTo(0.0F);
      this.revealTransform.release();
   }

   public ModuleKeybindPopup(sg.ClickGuiLayout layout) {
      super(layout);
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, VISIBILITY_DURATION);
      this.boundAnimation = new Animation(Easing.SINE_IN_OUT, BOUND_DURATION);
      this.toggleAnimation = new Animation(Easing.SINE_IN_OUT, TOGGLE_DURATION);
      this.holdAnimation = new Animation(Easing.SINE_IN_OUT, HOLD_DURATION);
      this.revealTransform = new sg.UiOpacityLayer();
      this.transformScale = 1.0F;
   }

   public sg.ModuleKeybindPopup withTransform(float centerX, float centerY, float scale) {
      this.transformCenterX = centerX;
      this.transformCenterY = centerY;
      this.transformScale = scale;
      return this;
   }

   private void setKeybind(int keybind) {
      this.module.setKeybind(keybind);
      this.listening = false;
   }

   @Override
   public void render(
      GuiGraphics graphics,
      sg.ClickGuiLayout.Box box,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      this.visibilityAnimation.animateTo(!this.closing && this.module != null ? 1.0F : 0.0F);
      if (this.closing && this.visibilityAnimation.getValue() <= CLOSE_ALPHA_THRESHOLD) {
         this.module = null;
         this.closing = false;
         this.revealTransform.release();
      } else if (!(this.visibilityAnimation.getValue() <= VISIBLE_ALPHA_THRESHOLD) && this.module != null) {
         float scale = super.layout.getScale();
         float popupWidth = POPUP_WIDTH * scale;
         float popupHeight = POPUP_HEIGHT * scale;
         float visibility = this.visibilityAnimation.getValue();
         float popupAlpha = alpha * visibility;
         if (this.revealTransform.begin(popupAlpha)) {
            GuiTransform.pushScale(this.transformCenterX, this.transformCenterY, this.transformScale);
            GuiTransform.pushScale(
               this.x + popupWidth / 2.0F, this.y + popupHeight / 2.0F, 1.0F + (1.0F - visibility) * OPEN_SCALE_DELTA
            );

            try {
               super.layout.getTheme().drawMaterialPanel(this.x, this.y, popupWidth, popupHeight, BLUR_RADIUS * scale, 1.0F);
               sg.ShaderGuiDrawing.Rounded.draw(
                  this.x, this.y, popupWidth, popupHeight, BACKGROUND_RADIUS * scale, super.layout.panelFill(255)
               );
               sg.ShaderGuiDrawing.RoundedOutline.draw(
                  this.x, this.y, popupWidth, popupHeight, OUTLINE_RADIUS * scale, super.layout.panelOutline(255), OUTLINE_THICKNESS
               );
               this.renderKeybind(
                  this.x + KEYBIND_OFFSET_X * scale,
                  this.y + KEYBIND_OFFSET_Y * scale,
                  popupWidth - KEYBIND_WIDTH_PADDING * scale,
                  KEYBIND_HEIGHT * scale,
                  255
               );
               this.renderBindMode(
                  this.x + TOGGLE_OFFSET_X * scale,
                  this.y + popupHeight - TOGGLE_BOTTOM_OFFSET * scale,
                  (popupWidth - TOGGLE_WIDTH_PADDING * scale) / 2.0F,
                  TOGGLE_HEIGHT * scale,
                  false,
                  255
               );
               this.renderBindMode(
                  this.x + HOLD_OFFSET_X * scale + (popupWidth - HOLD_OFFSET_WIDTH_PADDING * scale) / 2.0F,
                  this.y + popupHeight - HOLD_BOTTOM_OFFSET * scale,
                  (popupWidth - HOLD_WIDTH_PADDING * scale) / 2.0F,
                  HOLD_HEIGHT * scale,
                  true,
                  255
               );
            } finally {
               GuiTransform.pop();
               GuiTransform.pop();
               this.revealTransform.end();
            }
         }
      }
   }

   @Override
   public boolean mouseClicked(sg.ClickGuiLayout.Box box, float mouseX, float mouseY, int button) {
      if (this.module != null && !this.closing) {
         float scale = super.layout.getScale();
         float popupWidth = CLICK_POPUP_WIDTH * scale;
         float popupHeight = CLICK_POPUP_HEIGHT * scale;
         float visibility = this.visibilityAnimation.getValue();
         float popupScale = 1.0F + (1.0F - visibility) * CLICK_OPEN_SCALE_DELTA;
         float popupMouseX = this.x
            + popupWidth / 2.0F
            + (mouseX - this.x - popupWidth / 2.0F) / popupScale;
         float popupMouseY = this.y
            + popupHeight / 2.0F
            + (mouseY - this.y - popupHeight / 2.0F) / popupScale;
         boolean insidePopup = super.layout
            .contains(popupMouseX, popupMouseY, this.x, this.y, popupWidth, popupHeight);
         if (this.listening) {
            if (button == 1) {
               return true;
            }

            this.setKeybind(-100 + button);
            return true;
         } else if (!insidePopup) {
            this.closeAnimated(false);
            return true;
         } else {
            float modeY = this.y + popupHeight - CLICK_MODE_BOTTOM_OFFSET * scale;
            float modeWidth = (popupWidth - CLICK_MODE_WIDTH_PADDING * scale) / 2.0F;
            if (super.layout
               .contains(
                  popupMouseX,
                  popupMouseY,
                  this.x + CLICK_KEYBIND_OFFSET_X * scale,
                  this.y + CLICK_KEYBIND_OFFSET_Y * scale,
                  popupWidth - CLICK_KEYBIND_WIDTH_PADDING * scale,
                  CLICK_KEYBIND_HEIGHT * scale
               )) {
               this.listening = true;
               return true;
            } else if (super.layout
               .contains(
                  popupMouseX,
                  popupMouseY,
                  this.x + CLICK_TOGGLE_OFFSET_X * scale,
                  modeY,
                  modeWidth,
                  CLICK_TOGGLE_HEIGHT * scale
               )) {
               this.module.setHoldKeybind(false);
               return true;
            } else if (super.layout
               .contains(
                  popupMouseX,
                  popupMouseY,
                  this.x + CLICK_HOLD_OFFSET_X * scale + modeWidth,
                  modeY,
                  modeWidth,
                  CLICK_HOLD_HEIGHT * scale
               )) {
               this.module.setHoldKeybind(true);
               return true;
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private void renderKeybind(
      float x, float y, float width, float height, int alpha
   ) {
      this.boundAnimation.animateTo(!this.listening && this.module.getKeybind() == -1 ? 0.0F : 1.0F);
      String keyLabel = this.listening ? LISTENING_LABEL : this.getKeybindLabel();
      float scale = super.layout.getScale();
      float fontSize = super.layout.scaled(KEYBIND_FONT_SIZE);
      float badgeWidth = Fonts.SIM.get(fontSize).stringWidth(keyLabel)
         + KEYBIND_BADGE_PADDING * scale;
      float badgeX = x + width - badgeWidth;
      int boundColor = super.layout.getTheme().blendPercentageAlpha(ColorUtils.rgb(255, 255, 255), ColorUtils.rgb(255, 255, 255), KEYBIND_SECOND_COLOR_ALPHA_PERCENT, alpha);
      int fillColor = super.layout
         .getTheme()
         .blendColorsPremultiplied(
            super.layout.getTheme().blendPercentageAlpha(ColorUtils.rgb(23, 23, 23), ColorUtils.rgb(255, 255, 255), 2.0F, alpha),
            boundColor,
            this.boundAnimation.getValue()
         );
      int outlineColor = super.layout
         .getTheme()
         .blendColorsPremultiplied(
            super.layout.getTheme().blendPercentageAlpha(ColorUtils.rgb(28, 28, 28), ColorUtils.rgb(255, 255, 255), 2.0F, alpha),
            boundColor,
            this.boundAnimation.getValue()
         );
      int textColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, alpha), ColorUtils.argb(12, 12, 12, alpha), this.boundAnimation.getValue()
      );
      Fonts.SIM
         .get(fontSize)
         .drawStringVerticallyCentered(KEYBIND_LABEL, x, y + height / 2.0F, ColorUtils.argb(255, 255, 255, alpha));
      sg.ShaderGuiDrawing.Rounded.draw(
         badgeX,
         y,
         badgeWidth,
         height,
         KEYBIND_BADGE_RADIUS * scale,
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         badgeX,
         y,
         badgeWidth,
         height,
         KEYBIND_BADGE_OUTLINE_RADIUS * scale,
         outlineColor,
         KEYBIND_BADGE_OUTLINE_THICKNESS
      );
      Fonts.SIM
         .get(fontSize)
         .drawStringVerticallyCentered(
            keyLabel,
            badgeX
               + badgeWidth / 2.0F
               - Fonts.SIM.get(fontSize).stringWidth(keyLabel) / 2.0F,
            y + height / 2.0F,
            textColor
         );
   }

   private void renderBindMode(
      float x,
      float y,
      float width,
      float height,
      boolean holdMode,
      int alpha
   ) {
      Animation modeAnimation = holdMode ? this.holdAnimation : this.toggleAnimation;
      modeAnimation.animateTo(this.module.isHoldKeybind() == holdMode ? 1.0F : 0.0F);
      float selectionProgress = modeAnimation.getValue();
      int selectedColor = super.layout.getTheme().blendPercentageAlpha(ColorUtils.rgb(255, 255, 255), ColorUtils.rgb(255, 255, 255), MODE_SECOND_COLOR_ALPHA_PERCENT, alpha);
      int fillColor = super.layout
         .getTheme()
         .blendColorsPremultiplied(
            super.layout.getTheme().blendPercentageAlpha(ColorUtils.rgb(23, 23, 23), ColorUtils.rgb(255, 255, 255), 2.0F, alpha),
            selectedColor,
            selectionProgress
         );
      int outlineColor = super.layout
         .getTheme()
         .blendColorsPremultiplied(
            super.layout.getTheme().blendPercentageAlpha(ColorUtils.rgb(28, 28, 28), ColorUtils.rgb(255, 255, 255), 2.0F, alpha),
            selectedColor,
            selectionProgress
         );
      int textColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, alpha), ColorUtils.argb(12, 12, 12, alpha), selectionProgress
      );
      String modeLabel = holdMode ? HOLD_LABEL : TOGGLE_LABEL;
      float scale = super.layout.getScale();
      float fontSize = super.layout.scaled(MODE_FONT_SIZE);
      GuiTransform.pushScale(
         x + width / 2.0F, y + height / 2.0F, INACTIVE_MODE_SCALE + selectionProgress * MODE_SCALE_DELTA
      );

      try {
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            MODE_RADIUS * scale,
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            x,
            y,
            width,
            height,
            MODE_OUTLINE_RADIUS * scale,
            outlineColor,
            MODE_OUTLINE_THICKNESS
         );
         Fonts.SIM
            .get(fontSize)
            .drawStringVerticallyCentered(
               modeLabel,
               x
                  + width / 2.0F
                  - Fonts.SIM.get(fontSize).stringWidth(modeLabel) / 2.0F,
               y + height / 2.0F,
               textColor
            );
      } finally {
         GuiTransform.pop();
      }
   }

   private String getKeybindLabel() {
      if (this.module.getKeybind() == -1) {
         return UNBOUND_LABEL;
      }

      String keyName = KeyNames.getInstance().getDisplayName(this.module.getKeybind());
      return keyName != null && !keyName.isEmpty() ? keyName : "KEY_" + this.module.getKeybind();
   }
}

package britva.client.ui.setting;

import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import britva.client.setting.KeybindSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import net.minecraft.world.item.ItemStack;
import sg.ShaderGuiDrawing;

public final class KeybindSettingComponent extends SettingComponent<KeybindSetting> {
   private final Animation boundAnimation;
   private final Animation labelAnimation;
   private final Animation rejectionAnimation;
   private String displayedLabel;
   private String pendingLabel;
   private long rejectionStartedMillis;
   private boolean labelTransition;
   private float iconX;
   private float iconY;
   private float iconSize;
   private float iconAlpha;
   private boolean drawIconOverlay;
   private static final float INITIAL_FONT_SIZE = 6.0F;
   private static final float INITIAL_MIN_HEIGHT = 10.0F;
   private static final float LAYOUT_FONT_SIZE = 6.0F;
   private static final float LAYOUT_MIN_HEIGHT = 10.0F;
   private static final float RENDER_FONT_SIZE = 6.0F;
   private static final float BUTTON_HORIZONTAL_PADDING = 3.0F;
   private static final float BUTTON_HEIGHT = 10.0F;
   private static final long REJECTION_HOLD_MILLIS = 280L;
   private static final float RENDER_ALPHA_SCALE = 255.0F;
   private static final float ICON_LABEL_GAP = 3.0F;
   private static final float BUTTON_CORNER_RADIUS = 3.0F;
   private static final float BUTTON_OUTLINE_RADIUS = 3.0F;
   private static final float BUTTON_OUTLINE_THICKNESS = 0.5F;
   private static final float ICON_ALPHA_SCALE = 255.0F;
   private static final float ICON_Y_OFFSET = 2.5F;
   private static final float ICON_EXTRA_SIZE = 3.0F;
   private static final float CLICK_HORIZONTAL_PADDING = 3.0F;
   private static final float CLICK_BUTTON_HEIGHT = 10.0F;
   private static final float CLICK_FONT_SIZE = 6.0F;
   private static final String CAPTURE_LABEL = "...";
   private static final float LABEL_SWAP_THRESHOLD = 0.02F;
   private static final String LISTENING_LABEL = "...";
   private static final String UNBOUND_LABEL = "n/a";

   @Override
   public void renderOverlay(float alpha) {
      if (this.drawIconOverlay && this.graphics != null) {
         ItemStack icon = this.setting.getIcon();
         if (icon != null && !icon.isEmpty()) {
            int alphaByte = Math.round(ICON_ALPHA_SCALE * this.iconAlpha * alpha);
            if (alphaByte > 2) {
               sg.ShaderGuiDrawing.ItemTexture.draw(
                  this.graphics, icon, this.iconX, this.iconY - ICON_Y_OFFSET, this.iconSize + ICON_EXTRA_SIZE, ColorUtils.argb(255, 255, 255, alphaByte)
               );
            }
         }
      }
   }

   @Override
   public void clearInteraction() {
      if (this.setting.isListening()) {
         this.setting.setListening(false);
         this.transitionToLabel(this.currentLabel());
      }
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (!this.setting.isListening()) {
         return false;
      } else if (keyCode == 256) {
         this.clearInteraction();
         return true;
      } else if (keyCode != 259 && keyCode != 261) {
         this.setting.setKey(keyCode);
         this.clearInteraction();
         return true;
      } else {
         this.setting.setKey(-1);
         this.rejectionAnimation.snapTo(1.0F);
         this.rejectionStartedMillis = System.currentTimeMillis();
         this.clearInteraction();
         return true;
      }
   }

   private void updateLabelTransition() {
      String label = this.currentLabel();
      if (!label.equals(this.displayedLabel) && !this.labelTransition) {
         this.transitionToLabel(label);
      }

      this.labelAnimation.animateTo(this.labelTransition ? 0.0F : 1.0F);
      if (this.labelTransition && !(this.labelAnimation.getValue() > LABEL_SWAP_THRESHOLD)) {
         this.displayedLabel = this.pendingLabel;
         this.labelTransition = false;
      }
   }

   private void captureMouseButton(int button) {
      int keyCode = -100 + button;
      if (!this.setting.isAllowedKey(keyCode)) {
         this.rejectionAnimation.snapTo(1.0F);
         this.rejectionStartedMillis = System.currentTimeMillis();
      } else {
         this.setting.setKey(keyCode);
         this.clearInteraction();
      }
   }

   private String currentLabel() {
      if (this.setting.isListening()) {
         return LISTENING_LABEL;
      } else {
         return !this.setting.isBound() ? UNBOUND_LABEL : this.setting.getKeyName();
      }
   }

   @Override
   public void updateLayout(float width) {
      float fontSize = this.scaleValue(LAYOUT_FONT_SIZE);
      float minHeight = this.scaleValue(LAYOUT_MIN_HEIGHT);
      this.height = Math.max(Fonts.SIM.get(fontSize).fontSize(), minHeight);
   }

   @Override
   public boolean mouseClicked(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      int button
   ) {
      float horizontalPadding = this.scaleValue(CLICK_HORIZONTAL_PADDING);
      float buttonHeight = this.scaleValue(CLICK_BUTTON_HEIGHT);
      float buttonWidth = Fonts.SIM.get(this.scaleValue(CLICK_FONT_SIZE)).stringWidth(this.displayedLabel) + horizontalPadding * 2.0F;
      float buttonX = x + width - buttonWidth;
      float buttonY = y + this.height / 2.0F - buttonHeight / 2.0F;
      if (this.setting.isListening()) {
         if (!this.contains(
            mouseX,
            mouseY,
            buttonX,
            buttonY,
            buttonWidth,
            buttonHeight
         )) {
            return false;
         }

         this.captureMouseButton(button);
         return true;
      } else {
         if (button != 0) {
            return false;
         }

         if (!this.contains(
            mouseX,
            mouseY,
            buttonX,
            buttonY,
            buttonWidth,
            buttonHeight
         )) {
            return false;
         }

         this.setting.setListening(true);
         this.transitionToLabel(CAPTURE_LABEL);
         return true;
      }
   }

   @Override
   public void render(
      float x,
      float y,
      float width,
      float mouseX,
      float mouseY,
      float alpha
   ) {
      float fontSize = this.scaleValue(RENDER_FONT_SIZE);
      float horizontalPadding = this.scaleValue(BUTTON_HORIZONTAL_PADDING);
      float buttonHeight = this.scaleValue(BUTTON_HEIGHT);
      this.updateLabelTransition();
      this.boundAnimation.animateTo(this.setting.isBound() ? 1.0F : 0.0F);
      long rejectionHoldMillis = REJECTION_HOLD_MILLIS;
      this.rejectionAnimation.animateTo(System.currentTimeMillis() - this.rejectionStartedMillis < rejectionHoldMillis ? 1.0F : 0.0F);
      int alphaByte = Math.round(RENDER_ALPHA_SCALE * alpha);
      int fillColor = this.theme
         .blendColorsPremultiplied(this.theme.controlSurface(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), this.boundAnimation.getValue());
      int outlineColor = this.theme
         .blendColorsPremultiplied(this.theme.hoverSurface(alphaByte), ColorUtils.argb(255, 255, 255, alphaByte), this.boundAnimation.getValue());
      int labelColor = ColorUtils.lerp(
         ColorUtils.argb(163, 163, 163, Math.round(alphaByte * this.labelAnimation.getValue())),
         ColorUtils.argb(12, 12, 12, Math.round(alphaByte * this.labelAnimation.getValue())),
         this.boundAnimation.getValue()
      );
      fillColor = ColorUtils.lerp(
         fillColor, ColorUtils.argb(130, 35, 35, alphaByte), this.rejectionAnimation.getValue()
      );
      outlineColor = ColorUtils.lerp(
         outlineColor, ColorUtils.argb(170, 55, 55, alphaByte), this.rejectionAnimation.getValue()
      );
      float labelWidth = Fonts.SIM.get(fontSize).stringWidth(this.displayedLabel);
      float buttonWidth = labelWidth + horizontalPadding * 2.0F;
      float buttonX = x + width - buttonWidth;
      float buttonY = y + this.height / 2.0F - buttonHeight / 2.0F;
      String settingName = this.setting.getName();
      Fonts.SIM
         .get(fontSize)
         .drawStringVerticallyCentered(
            settingName,
            x - Fonts.SIM.get(fontSize).firstGlyphOffsetX(settingName),
            y + this.height / 2.0F,
            ColorUtils.argb(255, 255, 255, alphaByte)
         );
      ItemStack icon = this.setting.getIcon();
      this.drawIconOverlay = this.graphics != null && icon != null && !icon.isEmpty() && alphaByte > 2;
      if (this.drawIconOverlay) {
         float settingNameWidth = Fonts.SIM.get(fontSize).stringWidth(settingName);
         this.iconSize = Fonts.SIM.get(fontSize).fontSize() + this.scaleValue(2.0F);
         this.iconX = x + settingNameWidth + this.scaleValue(ICON_LABEL_GAP);
         this.iconY = y + this.height / 2.0F - this.iconSize / 2.0F;
         this.iconAlpha = alpha;
      }

      sg.ShaderGuiDrawing.Rounded.draw(
         buttonX,
         buttonY,
         buttonWidth,
         buttonHeight,
         this.scaleValue(BUTTON_CORNER_RADIUS),
         fillColor
      );
      sg.ShaderGuiDrawing.RoundedOutline.draw(
         buttonX,
         buttonY,
         buttonWidth,
         buttonHeight,
         this.scaleValue(BUTTON_OUTLINE_RADIUS),
         outlineColor,
         this.scaleValue(BUTTON_OUTLINE_THICKNESS)
      );
      Fonts.SIM
         .get(fontSize)
         .drawString(
            this.displayedLabel,
            buttonX
               + buttonWidth / 2.0F
               - (Fonts.SIM.get(fontSize).firstGlyphOffsetX(this.displayedLabel) + Fonts.SIM.get(fontSize).visualRightEdge(this.displayedLabel)) / 2.0F,
            buttonY + buttonHeight / 2.0F - Fonts.SIM.get(fontSize).fontSize() / 2.0F,
            labelColor
         );
   }

   @Override
   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (!this.setting.isListening()) {
         return false;
      }

      this.captureMouseButton(button);
      return true;
   }

   public KeybindSettingComponent(KeybindSetting setting) {
      super(setting, 0.0F);
      float fontSize = INITIAL_FONT_SIZE;
      float minHeight = INITIAL_MIN_HEIGHT;
      float initialHeight = Math.max(Fonts.SIM.get(fontSize).fontSize(), minHeight);
      int boundDurationMillis = 180;
      int labelDurationMillis = 120;
      int rejectionDurationMillis = 650;
      this.height = initialHeight;
      this.boundAnimation = new Animation(Easing.SINE_IN_OUT, boundDurationMillis);
      this.labelAnimation = new Animation(Easing.SINE_IN_OUT, labelDurationMillis);
      this.rejectionAnimation = new Animation(Easing.SINE_IN_OUT, rejectionDurationMillis);
      this.displayedLabel = this.currentLabel();
      this.labelAnimation.snapTo(1.0F);
      this.boundAnimation.snapTo(setting.isBound() ? 1.0F : 0.0F);
   }

   @Override
   public void onHidden() {
      this.setting.setListening(false);
      this.displayedLabel = this.currentLabel();
      this.pendingLabel = null;
      this.labelTransition = false;
      this.labelAnimation.snapTo(1.0F);
   }

   private void transitionToLabel(String label) {
      if (label.equals(this.displayedLabel)) {
         this.pendingLabel = null;
         this.labelTransition = false;
         this.labelAnimation.snapTo(1.0F);
      } else if (!this.labelTransition || !label.equals(this.pendingLabel)) {
         this.pendingLabel = label;
         this.labelTransition = true;
      }
   }
}

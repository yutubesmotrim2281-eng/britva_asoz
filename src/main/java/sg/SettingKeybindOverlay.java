package sg;

import britva.client.render.ColorUtils;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.util.HashMap;
import java.util.Map;

public final class SettingKeybindOverlay {
   private sg.BindableOption<?> tooltipOption;
   private sg.BindableOption<?> hoveredOption;
   private sg.BindableOption<?> pendingTooltipOption;
   private float tooltipX;
   private float tooltipY;
   private float tooltipWidth;
   private float tooltipHeight;
   private float pendingX;
   private float pendingY;
   private float pendingWidth;
   private float pendingHeight;
   private long hoverStartedMillis;
   private long pendingHoverStartedMillis;
   private boolean tooltipVisible;
   private sg.BindableOption<?> bindingOption;
   private sg.SettingKeybindOverlay.Mode phase = sg.SettingKeybindOverlay.Mode.IDLE;
   private boolean removedBind;
   private long doneAtMillis;
   private final Animation tooltipAnimation;
   private final Animation promptAnimation;
   private final Animation doneAnimation;
   private final Animation promptTextAnimation;
   private final Map<sg.BindableOption<?>, Animation> bindLabelAnimations;
   private ThemeRenderer theme;
   private static final long TOOLTIP_DURATION_MS = 160L;
   private static final long PROMPT_DURATION_MS = 200L;
   private static final long DONE_DURATION_MS = 180L;
   private static final long PROMPT_TEXT_DURATION_MS = 200L;
   private static final float TOOLTIP_CLEAR_THRESHOLD = 0.01F;
   private static final float TOOLTIP_SWITCH_THRESHOLD = 0.01F;
   private static final float TOOLTIP_PROMOTE_THRESHOLD = 0.01F;
   private static final long TOOLTIP_DELAY_MS = 1200L;
   private static final float TOOLTIP_VISIBLE_THRESHOLD = 0.01F;
   private static final String REMOVE_KEY_LABEL = "DELETE";
   private static final String ADD_KEY_LABEL = "MOUSE WHEEL";
   private static final String REMOVE_HINT = "to remove bind";
   private static final String ADD_HINT = "to bind this setting";
   private static final float TOOLTIP_FONT_SIZE = 6.0F;
   private static final float KEY_HORIZONTAL_PADDING = 4.0F;
   private static final float TOOLTIP_LEFT_PADDING = 4.0F;
   private static final float TOOLTIP_KEY_GAP = 4.0F;
   private static final float TOOLTIP_HEIGHT = 18.0F;
   private static final float TOOLTIP_TOP_GAP = 3.0F;
   private static final float TOOLTIP_BOTTOM_GAP = 3.0F;
   private static final float TOOLTIP_ALPHA_SCALE = 255.0F;
   private static final float THEME_TOOLTIP_RADIUS = 5.0F;
   private static final float THEME_BASE_ALPHA = 255.0F;
   private static final float THEME_ANIMATION_ALPHA_REDUCTION = 55.0F;
   private static final float TOOLTIP_BACKGROUND_RADIUS = 5.0F;
   private static final float TOOLTIP_OUTLINE_RADIUS = 5.0F;
   private static final float KEY_BACKGROUND_RADIUS = 4.0F;
   private static final long DONE_HOLD_MS = 650L;
   private static final float PROMPT_BACKGROUND_ALPHA = 150.0F;
   private static final float THEME_PROMPT_RADIUS = 10.0F;
   private static final float PROMPT_ALPHA_NORMALIZATION = 255.0F;
   private static final float FALLBACK_PROMPT_RADIUS = 10.0F;
   private static final float PROMPT_FONT_SIZE = 7.0F;
   private static final String WAITING_TEXT = "Press any key...";
   private static final String DONE_TEXT = "Done!";
   private static final float PROMPT_TEXT_ALPHA_SCALE = 255.0F;
   private static final float BIND_LABEL_THRESHOLD = 0.01F;
   private static final float MIN_BIND_LABEL_FONT_SIZE = 4.0F;
   private static final float BIND_LABEL_GAP = 3.0F;
   private static final long BIND_LABEL_DURATION_MS = 180L;

   private void finishBinding(boolean removedBind) {
      if (this.bindingOption == null) {
         this.bindingOption = this.tooltipOption;
      }

      this.removedBind = removedBind;
      this.phase = sg.SettingKeybindOverlay.Mode.DONE;
      this.doneAtMillis = 0L;
      this.promptTextAnimation.snapTo(1.0F);
      if (removedBind) {
         this.promptAnimation.snapTo(0.0F);
         this.doneAnimation.snapTo(1.0F);
      } else {
         this.doneAnimation.snapTo(0.0F);
      }
   }

   private void promotePendingTooltip() {
      if (this.pendingTooltipOption != null) {
         this.tooltipOption = this.pendingTooltipOption;
         this.tooltipX = this.pendingX;
         this.tooltipY = this.pendingY;
         this.tooltipWidth = this.pendingWidth;
         this.tooltipHeight = this.pendingHeight;
         this.hoverStartedMillis = this.pendingHoverStartedMillis;
         this.tooltipVisible = false;
         this.pendingTooltipOption = null;
      }
   }

   private void clearTooltip() {
      this.tooltipOption = null;
      this.tooltipVisible = false;
      this.pendingTooltipOption = null;
   }

   public void updateTooltip() {
      if (this.phase != sg.SettingKeybindOverlay.Mode.IDLE) {
         this.clearTooltip();
         this.tooltipAnimation.animateTo(0.0F);
      } else {
         long nowMillis = System.currentTimeMillis();
         if (this.hoveredOption == null) {
            this.pendingTooltipOption = null;
            this.tooltipVisible = false;
            this.tooltipAnimation.animateTo(0.0F);
            if (this.tooltipAnimation.getValue() <= TOOLTIP_CLEAR_THRESHOLD) {
               this.tooltipOption = null;
            }
         } else {
            if (this.tooltipOption == this.hoveredOption) {
               this.pendingTooltipOption = null;
            } else {
               if (this.tooltipAnimation.getValue() > TOOLTIP_SWITCH_THRESHOLD) {
                  if (this.pendingTooltipOption != this.hoveredOption) {
                     this.pendingTooltipOption = this.hoveredOption;
                     this.pendingHoverStartedMillis = nowMillis;
                  }

                  this.tooltipVisible = false;
                  this.tooltipAnimation.animateTo(0.0F);
                  if (this.tooltipAnimation.getValue() <= TOOLTIP_PROMOTE_THRESHOLD) {
                     this.promotePendingTooltip();
                  }

                  return;
               }

               this.pendingTooltipOption = this.hoveredOption;
               this.pendingHoverStartedMillis = nowMillis;
               this.promotePendingTooltip();
            }

            if (!this.tooltipVisible && nowMillis - this.hoverStartedMillis >= TOOLTIP_DELAY_MS) {
               this.tooltipVisible = true;
            }

            this.tooltipAnimation.animateTo(this.tooltipVisible ? 1.0F : 0.0F);
         }
      }
   }

   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (this.phase != sg.SettingKeybindOverlay.Mode.IDLE) {
         return true;
      } else if (button == 2
         && this.tooltipVisible
         && this.tooltipOption != null
         && !this.tooltipOption.hasBind()
         && this.contains(mouseX, mouseY, this.tooltipX, this.tooltipY, this.tooltipWidth, this.tooltipHeight)) {
         this.beginBinding(this.tooltipOption);
         return true;
      } else {
         return false;
      }
   }

   private void beginBinding(sg.BindableOption<?> option) {
      this.bindingOption = option;
      this.phase = sg.SettingKeybindOverlay.Mode.SHOWING;
      this.removedBind = false;
      this.doneAtMillis = 0L;
      this.promptAnimation.snapTo(0.0F);
      this.doneAnimation.snapTo(0.0F);
      this.promptTextAnimation.snapTo(1.0F);
   }

   public SettingKeybindOverlay() {
      this.tooltipAnimation = new Animation(Easing.SINE_IN_OUT, TOOLTIP_DURATION_MS);
      this.promptAnimation = new Animation(Easing.SINE_IN_OUT, PROMPT_DURATION_MS);
      this.doneAnimation = new Animation(Easing.SINE_IN_OUT, DONE_DURATION_MS);
      this.promptTextAnimation = new Animation(Easing.SINE_IN_OUT, PROMPT_TEXT_DURATION_MS);
      this.bindLabelAnimations = new HashMap<>();
   }

   public boolean isCapturingInput() {
      return this.phase != sg.SettingKeybindOverlay.Mode.IDLE;
   }

   public void renderBindLabel(
      sg.BindableOption<?> option,
      Fonts fonts,
      float fontSize,
      String label,
      float x,
      float y,
      int alpha
   ) {
      Animation labelAnimation = this.bindLabelAnimations.computeIfAbsent(option, optionKey -> new Animation(Easing.SINE_IN_OUT, BIND_LABEL_DURATION_MS));
      labelAnimation.animateTo(option.hasBind() ? 1.0F : 0.0F);
      float labelProgress = labelAnimation.getValue();
      if (!(labelProgress <= BIND_LABEL_THRESHOLD)) {
         String bindName = option.getShortBindName();
         if (bindName != null && !bindName.isEmpty()) {
            FontRenderer labelFont = fonts.get(fontSize);
            float labelWidth = labelFont.stringWidth(label);
            FontRenderer bindFont = fonts.get(Math.max(MIN_BIND_LABEL_FONT_SIZE, fontSize - 1.0F));
            float bindX = x + labelWidth + BIND_LABEL_GAP;
            float bindY = y + (labelFont.fontSize() - bindFont.fontSize()) / 2.0F;
            int bindAlpha = Math.round(alpha * labelProgress);
            bindFont.drawString(
               bindName,
               bindX,
               bindY,
               ColorUtils.argb(255, 255, 255, bindAlpha)
            );
         }
      }
   }

   public void setTheme(ThemeRenderer theme) {
      this.theme = theme;
   }

   public void reset() {
      this.tooltipOption = null;
      this.hoveredOption = null;
      this.pendingTooltipOption = null;
      this.tooltipVisible = false;
      this.hoverStartedMillis = 0L;
      this.pendingHoverStartedMillis = 0L;
      this.bindingOption = null;
      this.phase = sg.SettingKeybindOverlay.Mode.IDLE;
      this.removedBind = false;
      this.doneAtMillis = 0L;
      this.tooltipAnimation.snapTo(0.0F);
      this.promptAnimation.snapTo(0.0F);
      this.doneAnimation.snapTo(0.0F);
      this.promptTextAnimation.snapTo(1.0F);
      this.bindLabelAnimations.clear();
   }

   public void renderPrompt(
      float x, float y, float width, float height, float alpha
   ) {
      if (this.phase != sg.SettingKeybindOverlay.Mode.IDLE) {
         long nowMillis = System.currentTimeMillis();
         boolean hideAfterHold = false;
         if (this.phase == sg.SettingKeybindOverlay.Mode.SHOWING && this.promptAnimation.isFinished()) {
            this.phase = sg.SettingKeybindOverlay.Mode.WAITING;
         }

         if (this.phase == sg.SettingKeybindOverlay.Mode.DONE) {
            boolean completionAnimationFinished;
            if (this.removedBind) {
               completionAnimationFinished = this.promptAnimation.isFinished();
            } else {
               this.doneAnimation.animateTo(1.0F);
               completionAnimationFinished = this.doneAnimation.isFinished();
            }

            if (completionAnimationFinished) {
               if (this.doneAtMillis == 0L) {
                  this.doneAtMillis = nowMillis;
               }

               if (nowMillis - this.doneAtMillis >= DONE_HOLD_MS) {
                  hideAfterHold = true;
               }
            } else {
               this.doneAtMillis = 0L;
            }
         }

         if (hideAfterHold) {
            this.phase = sg.SettingKeybindOverlay.Mode.HIDING;
         }

         float promptTarget = this.phase == sg.SettingKeybindOverlay.Mode.HIDING ? 0.0F : 1.0F;
         this.promptAnimation.animateTo(promptTarget);
         float promptProgress = this.promptAnimation.getValue();
         this.promptTextAnimation.animateTo(this.phase == sg.SettingKeybindOverlay.Mode.HIDING ? 0.0F : 1.0F);
         float textProgress = this.promptTextAnimation.getValue();
         if (this.phase == sg.SettingKeybindOverlay.Mode.HIDING && this.promptAnimation.isFinished()) {
            this.phase = sg.SettingKeybindOverlay.Mode.IDLE;
            this.bindingOption = null;
            this.removedBind = false;
            this.doneAtMillis = 0L;
         } else {
            int backgroundAlpha = Math.round(PROMPT_BACKGROUND_ALPHA * promptProgress * alpha);
            if (this.theme != null) {
               this.theme
                  .drawPanel(x, y, width, height, THEME_PROMPT_RADIUS, backgroundAlpha / PROMPT_ALPHA_NORMALIZATION);
            } else {
               sg.ShaderGuiDrawing.Rounded.draw(
                  x,
                  y,
                  width,
                  height,
                  FALLBACK_PROMPT_RADIUS,
                  ColorUtils.argb(12, 12, 12, backgroundAlpha)
               );
            }

            FontRenderer font = Fonts.SUS_MEDIUM.get(PROMPT_FONT_SIZE);
            String waitingText = WAITING_TEXT;
            String doneText = DONE_TEXT;
            float textY = y + height / 2.0F - font.fontSize() / 2.0F;
            int textAlpha = Math.round(promptProgress * alpha * PROMPT_TEXT_ALPHA_SCALE * textProgress);
            if (this.removedBind) {
               font.drawString(
                  doneText,
                  x + width / 2.0F - font.stringWidth(doneText) / 2.0F,
                  textY,
                  ColorUtils.argb(255, 255, 255, textAlpha)
               );
            } else {
               float doneProgress = this.doneAnimation.getValue();
               float waitingWeight = this.phase != sg.SettingKeybindOverlay.Mode.DONE && this.phase != sg.SettingKeybindOverlay.Mode.HIDING
                  ? 1.0F
                  : 1.0F - doneProgress;
               float doneWeight = this.phase != sg.SettingKeybindOverlay.Mode.DONE && this.phase != sg.SettingKeybindOverlay.Mode.HIDING
                  ? 0.0F
                  : doneProgress;
               int waitingAlpha = Math.round(textAlpha * waitingWeight);
               int doneAlpha = Math.round(textAlpha * doneWeight);
               if (waitingAlpha > 0) {
                  font.drawString(
                     waitingText,
                     x
                        + width / 2.0F
                        - font.stringWidth(waitingText) / 2.0F,
                     textY,
                     ColorUtils.argb(255, 255, 255, waitingAlpha)
                  );
               }

               if (doneAlpha > 0) {
                  font.drawString(
                     doneText,
                     x
                        + width / 2.0F
                        - font.stringWidth(doneText) / 2.0F,
                     textY,
                     ColorUtils.argb(255, 255, 255, doneAlpha)
                  );
               }
            }
         }
      }
   }

   public void trackLabelHover(
      sg.BindableOption<?> option,
      float x,
      float y,
      float width,
      float height,
      float mouseX,
      float mouseY
   ) {
      if (this.phase == sg.SettingKeybindOverlay.Mode.IDLE) {
         if (this.contains(
            mouseX, mouseY, x, y, width, height
         )) {
            this.hoveredOption = option;
            this.pendingX = x;
            this.pendingY = y;
            this.pendingWidth = width;
            this.pendingHeight = height;
         }
      }
   }

   public void beginFrame() {
      this.hoveredOption = null;
   }

   public void renderTooltip(float alpha) {
      float tooltipProgress = this.tooltipAnimation.getValue();
      if (!(tooltipProgress <= TOOLTIP_VISIBLE_THRESHOLD) && this.tooltipOption != null) {
         String keyLabel = this.tooltipOption.hasBind() ? REMOVE_KEY_LABEL : ADD_KEY_LABEL;
         String hintText = this.tooltipOption.hasBind() ? REMOVE_HINT : ADD_HINT;
         FontRenderer font = Fonts.SUS_MEDIUM.get(TOOLTIP_FONT_SIZE);
         float fontHeight = font.fontSize();
         float keyPaddingX = KEY_HORIZONTAL_PADDING;
         float keyPaddingY = 2.0F;
         float keyWidth = font.stringWidth(keyLabel) + keyPaddingX * 2.0F;
         float keyHeight = fontHeight + keyPaddingY * 2.0F;
         float leftPadding = TOOLTIP_LEFT_PADDING;
         float keyGap = TOOLTIP_KEY_GAP;
         float hintWidth = font.stringWidth(hintText);
         float tooltipWidth = leftPadding
            + keyWidth
            + keyGap
            + hintWidth
            + leftPadding;
         float tooltipHeight = TOOLTIP_HEIGHT;
         float tooltipX = this.tooltipX + this.tooltipWidth / 2.0F - tooltipWidth / 2.0F;
         float tooltipY = this.tooltipY - tooltipHeight - TOOLTIP_TOP_GAP;
         if (tooltipY < 2.0F) {
            tooltipY = this.tooltipY + this.tooltipHeight + TOOLTIP_BOTTOM_GAP;
         }

         int tooltipAlpha = Math.round(tooltipProgress * alpha * TOOLTIP_ALPHA_SCALE);
         if (this.theme == null) {
            ColorUtils.argb(18, 18, 18, tooltipAlpha);
         } else {
            this.theme.baseSurface(tooltipAlpha);
         }

         int outlineColor = this.theme == null
            ? ColorUtils.argb(22, 22, 22, tooltipAlpha)
            : this.theme.panelOutline(tooltipAlpha);
         int keyFillColor;
         int keyTextColor;
         if (this.tooltipOption.hasBind()) {
            keyFillColor = ColorUtils.argb(60, 24, 24, tooltipAlpha);
            keyTextColor = ColorUtils.argb(255, 160, 160, tooltipAlpha);
         } else {
            keyFillColor = ColorUtils.argb(44, 44, 64, tooltipAlpha);
            keyTextColor = ColorUtils.argb(220, 220, 220, tooltipAlpha);
         }

         if (this.theme != null) {
            this.theme
               .drawMaterialPanel(
                  tooltipX,
                  tooltipY,
                  tooltipWidth,
                  tooltipHeight,
                  THEME_TOOLTIP_RADIUS,
                  tooltipProgress * alpha
               );
         }

         if (this.theme != null) {
            int themeBackgroundColor = ColorUtils.argb(25, 25, 25, Math.round((THEME_BASE_ALPHA - THEME_ANIMATION_ALPHA_REDUCTION * this.theme.materialStyleTransition().getValue()) * alpha));
            sg.ShaderGuiDrawing.Rounded.draw(
               tooltipX,
               tooltipY,
               tooltipWidth,
               tooltipHeight,
               TOOLTIP_BACKGROUND_RADIUS,
               themeBackgroundColor
            );
            sg.ShaderGuiDrawing.RoundedOutline.draw(
               tooltipX,
               tooltipY,
               tooltipWidth,
               tooltipHeight,
               TOOLTIP_OUTLINE_RADIUS,
               outlineColor,
               1.0F
            );
         }

         float keyX = tooltipX + leftPadding;
         float keyY = tooltipY + tooltipHeight / 2.0F - keyHeight / 2.0F;
         sg.ShaderGuiDrawing.Rounded.draw(
            keyX,
            keyY,
            keyWidth,
            keyHeight,
            KEY_BACKGROUND_RADIUS,
            keyFillColor
         );
         font.drawString(
            keyLabel,
            keyX + keyPaddingX,
            keyY + keyPaddingY,
            keyTextColor
         );
         font.drawString(
            hintText,
            keyX + keyWidth + keyGap,
            tooltipY + tooltipHeight / 2.0F - fontHeight / 2.0F,
            ColorUtils.argb(255, 255, 255, tooltipAlpha)
         );
      }
   }

   public boolean keyPressed(int key) {
      if (this.phase == sg.SettingKeybindOverlay.Mode.WAITING && this.bindingOption != null) {
         if (key == 256) {
            this.bindingOption.clearBind();
         } else {
            this.bindingOption.setBind(key);
         }

         this.finishBinding(false);
         return true;
      } else if (this.phase == sg.SettingKeybindOverlay.Mode.IDLE
         && this.tooltipVisible
         && this.tooltipOption != null
         && this.tooltipOption.hasBind()
         && key == 261) {
         this.tooltipOption.clearBind();
         this.finishBinding(true);
         return true;
      } else {
         return false;
      }
   }

   private boolean contains(
      float mouseX,
      float mouseY,
      float x,
      float y,
      float width,
      float height
   ) {
      return mouseX >= x
         && mouseX <= x + width
         && mouseY >= y
         && mouseY <= y + height;
   }

   private enum Mode {
      IDLE,
      SHOWING,
      WAITING,
      DONE,
      HIDING;
   }
}

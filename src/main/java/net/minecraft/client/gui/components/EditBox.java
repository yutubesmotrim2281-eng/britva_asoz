package net.minecraft.client.gui.components;

import britva.client.module.impl.utils.BetterMinecraft;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.hogoshi.util.Easings;
import sg.UiStyleMath;
import sg.CornerRadii;
import sg.UiRenderer;
import sg.VanillaUiSkinRenderer;

@OnlyIn(Dist.CLIENT)
public class EditBox extends AbstractWidget {
   private static final WidgetSprites SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("widget/text_field"), ResourceLocation.withDefaultNamespace("widget/text_field_highlighted")
   );
   public static final int BACKWARDS = -1;
   public static final int FORWARDS = 1;
   private static final int CURSOR_INSERT_WIDTH = 1;
   private static final int CURSOR_INSERT_COLOR = -3092272;
   private static final String CURSOR_APPEND_CHARACTER = "_";
   public static final int DEFAULT_TEXT_COLOR = 14737632;
   private static final int CURSOR_BLINK_INTERVAL_MS = 300;
   private final Font font;
   private String value = "";
   private int maxLength = 32;
   private boolean bordered = true;
   private boolean canLoseFocus = true;
   private boolean isEditable = true;
   private int displayPos;
   private int cursorPos;
   private int highlightPos;
   private int textColor = 14737632;
   private int textColorUneditable = 7368816;
   @Nullable
   private String suggestion;
   @Nullable
   private Consumer<String> responder;
   private Predicate<String> filter = Objects::nonNull;
   private BiFunction<String, Integer, FormattedCharSequence> formatter = (arg0_m78ea168ec298cff5, arg1_m78ea168ec298cff5) -> FormattedCharSequence.forward(
      arg0_m78ea168ec298cff5, Style.EMPTY
   );
   @Nullable
   private Component hint;
   private long focusedTime = Util.getMillis();
   private String britvaLastValue = "";
   private final HashMap<Integer, Long> britvaSpawn = new HashMap<>();
   private static final long BRITVA_ANIM_DURATION = 220L;

   public void setVisible(boolean arg0_m1aaa45e843ec30b5) {
      this.visible = arg0_m1aaa45e843ec30b5;
   }

   @Override
   public boolean keyPressed(int arg0_m8f2720d2521b283b, int arg1_m8f2720d2521b283b, int arg2_m8f2720d2521b283b) {
      if (this.isActive() && this.isFocused()) {
         switch (arg0_m8f2720d2521b283b) {
            case 259:
               if (this.isEditable) {
                  this.deleteText(-1);
               }

               return true;
            case 260:
            case 264:
            case 265:
            case 266:
            case 267:
            default:
               if (Screen.isSelectAll(arg0_m8f2720d2521b283b)) {
                  this.moveCursorToEnd(false);
                  this.setHighlightPos(0);
                  return true;
               } else if (Screen.isCopy(arg0_m8f2720d2521b283b)) {
                  Minecraft.getInstance().keyboardHandler.setClipboard(this.getHighlighted());
                  return true;
               } else if (Screen.isPaste(arg0_m8f2720d2521b283b)) {
                  if (this.isEditable()) {
                     this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
                  }

                  return true;
               } else {
                  if (Screen.isCut(arg0_m8f2720d2521b283b)) {
                     Minecraft.getInstance().keyboardHandler.setClipboard(this.getHighlighted());
                     if (this.isEditable()) {
                        this.insertText("");
                     }

                     return true;
                  }

                  return false;
               }
            case 261:
               if (this.isEditable) {
                  this.deleteText(1);
               }

               return true;
            case 262:
               if (Screen.hasControlDown()) {
                  this.moveCursorTo(this.getWordPosition(1), Screen.hasShiftDown());
               } else {
                  this.moveCursor(1, Screen.hasShiftDown());
               }

               return true;
            case 263:
               if (Screen.hasControlDown()) {
                  this.moveCursorTo(this.getWordPosition(-1), Screen.hasShiftDown());
               } else {
                  this.moveCursor(-1, Screen.hasShiftDown());
               }

               return true;
            case 268:
               this.moveCursorToStart(Screen.hasShiftDown());
               return true;
            case 269:
               this.moveCursorToEnd(Screen.hasShiftDown());
               return true;
         }
      } else {
         return false;
      }
   }

   @Override
   protected MutableComponent createNarrationMessage() {
      Component local1_1_maa81c169b974129e = this.getMessage();
      return Component.translatable("gui.narrate.editBox", local1_1_maa81c169b974129e, this.value);
   }

   private int britvaDrawAnimated(
      GuiGraphics arg0_m7f39cbda92211af0,
      String arg1_m7f39cbda92211af0,
      int arg2_m7f39cbda92211af0,
      int arg3_m7f39cbda92211af0,
      int arg4_m7f39cbda92211af0,
      int arg5_m7f39cbda92211af0
   ) {
      int local7_1_m7f39cbda92211af0 = arg3_m7f39cbda92211af0;
      int local8_2_m7f39cbda92211af0 = arg5_m7f39cbda92211af0 >>> 24 & 0xFF;
      if (local8_2_m7f39cbda92211af0 == 0) {
         local8_2_m7f39cbda92211af0 = 255;
      }

      int local9_4_m7f39cbda92211af0 = arg5_m7f39cbda92211af0 & 16777215;

      for (int local10_5_m7f39cbda92211af0 = 0; local10_5_m7f39cbda92211af0 < arg1_m7f39cbda92211af0.length(); local10_5_m7f39cbda92211af0++) {
         String local11_6_m7f39cbda92211af0 = String.valueOf(arg1_m7f39cbda92211af0.charAt(local10_5_m7f39cbda92211af0));
         int local12_7_m7f39cbda92211af0 = this.font.width(local11_6_m7f39cbda92211af0);
         float local13_8_m7f39cbda92211af0 = this.britvaProgress(arg2_m7f39cbda92211af0 + local10_5_m7f39cbda92211af0);
         int local14_9_m7f39cbda92211af0 = (int)(local8_2_m7f39cbda92211af0 * local13_8_m7f39cbda92211af0) << 24 | local9_4_m7f39cbda92211af0;
         float local15_10_m7f39cbda92211af0 = 0.2F + 0.8F * local13_8_m7f39cbda92211af0;
         float local16_11_m7f39cbda92211af0 = arg4_m7f39cbda92211af0 + 9.0F / 2.0F;
         arg0_m7f39cbda92211af0.pose().pushPose();
         arg0_m7f39cbda92211af0.pose().translate(local7_1_m7f39cbda92211af0, local16_11_m7f39cbda92211af0, 0.0F);
         arg0_m7f39cbda92211af0.pose().scale(local15_10_m7f39cbda92211af0, local15_10_m7f39cbda92211af0, 1.0F);
         arg0_m7f39cbda92211af0.pose().translate(-local7_1_m7f39cbda92211af0, -local16_11_m7f39cbda92211af0, 0.0F);
         arg0_m7f39cbda92211af0.drawString(
            this.font, local11_6_m7f39cbda92211af0, local7_1_m7f39cbda92211af0, arg4_m7f39cbda92211af0, local14_9_m7f39cbda92211af0
         );
         arg0_m7f39cbda92211af0.pose().popPose();
         local7_1_m7f39cbda92211af0 += local12_7_m7f39cbda92211af0;
      }

      return local7_1_m7f39cbda92211af0;
   }

   public void setHighlightPos(int arg0_m95c7c3504fef1b57) {
      this.highlightPos = Mth.clamp(arg0_m95c7c3504fef1b57, 0, this.value.length());
      this.scrollTo(this.highlightPos);
   }

   public void setCursorPosition(int arg0_mc13d1e74f1a04134) {
      this.cursorPos = Mth.clamp(arg0_mc13d1e74f1a04134, 0, this.value.length());
      this.scrollTo(this.cursorPos);
   }

   public void deleteWords(int arg0_m59f69e550af86e9d) {
      if (!this.value.isEmpty()) {
         if (this.highlightPos != this.cursorPos) {
            this.insertText("");
         } else {
            this.deleteCharsToPos(this.getWordPosition(arg0_m59f69e550af86e9d));
         }
      }
   }

   private float britvaProgress(int arg0_m32e45634c09631e8) {
      Long local2_1_m32e45634c09631e8 = this.britvaSpawn.get(arg0_m32e45634c09631e8);
      if (local2_1_m32e45634c09631e8 == null) {
         return 1.0F;
      }

      long local3_3_m32e45634c09631e8 = System.currentTimeMillis();
      float local5_4_m32e45634c09631e8 = Mth.clamp((float)(local3_3_m32e45634c09631e8 - local2_1_m32e45634c09631e8) / 220.0F, 0.0F, 1.0F);
      return (float)Easings.EXPO_OUT.ease(local5_4_m32e45634c09631e8);
   }

   private void deleteText(int arg0_maf1af48b745dd0e7) {
      if (Screen.hasControlDown()) {
         this.deleteWords(arg0_maf1af48b745dd0e7);
      } else {
         this.deleteChars(arg0_maf1af48b745dd0e7);
      }
   }

   public void setCanLoseFocus(boolean arg0_m5a9f7c2b2a6e4f65) {
      this.canLoseFocus = arg0_m5a9f7c2b2a6e4f65;
   }

   public void insertText(String arg0_m8ec91ef49483330e) {
      int local2_1_m8ec91ef49483330e = Math.min(this.cursorPos, this.highlightPos);
      int local3_2_m8ec91ef49483330e = Math.max(this.cursorPos, this.highlightPos);
      int local4_3_m8ec91ef49483330e = this.maxLength - this.value.length() - (local2_1_m8ec91ef49483330e - local3_2_m8ec91ef49483330e);
      if (local4_3_m8ec91ef49483330e > 0) {
         String local5_4_m8ec91ef49483330e = StringUtil.filterText(arg0_m8ec91ef49483330e);
         int local6_5_m8ec91ef49483330e = local5_4_m8ec91ef49483330e.length();
         if (local4_3_m8ec91ef49483330e < local6_5_m8ec91ef49483330e) {
            if (Character.isHighSurrogate(local5_4_m8ec91ef49483330e.charAt(local4_3_m8ec91ef49483330e - 1))) {
               local4_3_m8ec91ef49483330e--;
            }

            local5_4_m8ec91ef49483330e = local5_4_m8ec91ef49483330e.substring(0, local4_3_m8ec91ef49483330e);
            local6_5_m8ec91ef49483330e = local4_3_m8ec91ef49483330e;
         }

         String local7_8_m8ec91ef49483330e = new StringBuilder(this.value)
            .replace(local2_1_m8ec91ef49483330e, local3_2_m8ec91ef49483330e, local5_4_m8ec91ef49483330e)
            .toString();
         if (this.filter.test(local7_8_m8ec91ef49483330e)) {
            this.value = local7_8_m8ec91ef49483330e;
            this.setCursorPosition(local2_1_m8ec91ef49483330e + local6_5_m8ec91ef49483330e);
            this.setHighlightPos(this.cursorPos);
            this.onValueChange(this.value);
         }
      }
   }

   public boolean isBordered() {
      return this.bordered;
   }

   private void scrollTo(int arg0_mde8bf8cf16510eda) {
      if (this.font != null) {
         this.displayPos = Math.min(this.displayPos, this.value.length());
         int local2_1_mde8bf8cf16510eda = this.getInnerWidth();
         String local3_2_mde8bf8cf16510eda = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), local2_1_mde8bf8cf16510eda);
         int local4_3_mde8bf8cf16510eda = local3_2_mde8bf8cf16510eda.length() + this.displayPos;
         if (arg0_mde8bf8cf16510eda == this.displayPos) {
            this.displayPos = this.displayPos - this.font.plainSubstrByWidth(this.value, local2_1_mde8bf8cf16510eda, true).length();
         }

         if (arg0_mde8bf8cf16510eda > local4_3_mde8bf8cf16510eda) {
            this.displayPos += arg0_mde8bf8cf16510eda - local4_3_mde8bf8cf16510eda;
         } else if (arg0_mde8bf8cf16510eda <= this.displayPos) {
            this.displayPos = this.displayPos - (this.displayPos - arg0_mde8bf8cf16510eda);
         }

         this.displayPos = Mth.clamp(this.displayPos, 0, this.value.length());
      }
   }

   public int getHighlightPos() {
      return this.highlightPos;
   }

   public void deleteChars(int arg0_md58108e1d8f26dc0) {
      this.deleteCharsToPos(this.getCursorPos(arg0_md58108e1d8f26dc0));
   }

   public void setMaxLength(int arg0_m29ad059340a94b9d) {
      this.maxLength = arg0_m29ad059340a94b9d;
      if (this.value.length() > arg0_m29ad059340a94b9d) {
         this.value = this.value.substring(0, arg0_m29ad059340a94b9d);
         this.onValueChange(this.value);
      }
   }

   private int getWordPosition(int arg0_m34f53671b2b2c96a, int arg1_m34f53671b2b2c96a, boolean arg2_m34f53671b2b2c96a) {
      int local4_1_m34f53671b2b2c96a = arg1_m34f53671b2b2c96a;
      boolean local5_4_m34f53671b2b2c96a = arg0_m34f53671b2b2c96a < 0;
      int local6_5_m34f53671b2b2c96a = Math.abs(arg0_m34f53671b2b2c96a);

      for (int local7_6_m34f53671b2b2c96a = 0; local7_6_m34f53671b2b2c96a < local6_5_m34f53671b2b2c96a; local7_6_m34f53671b2b2c96a++) {
         if (!local5_4_m34f53671b2b2c96a) {
            int local8_7_m34f53671b2b2c96a = this.value.length();
            local4_1_m34f53671b2b2c96a = this.value.indexOf(32, local4_1_m34f53671b2b2c96a);
            if (local4_1_m34f53671b2b2c96a == -1) {
               local4_1_m34f53671b2b2c96a = local8_7_m34f53671b2b2c96a;
            } else {
               while (arg2_m34f53671b2b2c96a && local4_1_m34f53671b2b2c96a < local8_7_m34f53671b2b2c96a && this.value.charAt(local4_1_m34f53671b2b2c96a) == ' ') {
                  local4_1_m34f53671b2b2c96a++;
               }
            }
         } else {
            while (arg2_m34f53671b2b2c96a && local4_1_m34f53671b2b2c96a > 0 && this.value.charAt(local4_1_m34f53671b2b2c96a - 1) == ' ') {
               local4_1_m34f53671b2b2c96a--;
            }

            while (local4_1_m34f53671b2b2c96a > 0 && this.value.charAt(local4_1_m34f53671b2b2c96a - 1) != ' ') {
               local4_1_m34f53671b2b2c96a--;
            }
         }
      }

      return local4_1_m34f53671b2b2c96a;
   }

   public boolean canConsumeInput() {
      return this.isActive() && this.isFocused() && this.isEditable();
   }

   public void setHint(Component arg0_m6e433b5a4555ca56) {
      this.hint = arg0_m6e433b5a4555ca56;
   }

   private int getWordPosition(int arg0_m5096e56a1c60cce0, int arg1_m5096e56a1c60cce0) {
      return this.getWordPosition(arg0_m5096e56a1c60cce0, arg1_m5096e56a1c60cce0, true);
   }

   public String getValue() {
      return this.value;
   }

   public void setTextColor(int arg0_me07ac356fee1f4cc) {
      this.textColor = arg0_me07ac356fee1f4cc;
   }

   private void renderHighlight(
      GuiGraphics arg0_m7a25669f52b54f33, int arg1_m7a25669f52b54f33, int arg2_m7a25669f52b54f33, int arg3_m7a25669f52b54f33, int arg4_m7a25669f52b54f33
   ) {
      if (arg1_m7a25669f52b54f33 < arg3_m7a25669f52b54f33) {
         int local6_1_m7a25669f52b54f33 = arg1_m7a25669f52b54f33;
         arg1_m7a25669f52b54f33 = arg3_m7a25669f52b54f33;
         arg3_m7a25669f52b54f33 = local6_1_m7a25669f52b54f33;
      }

      if (arg2_m7a25669f52b54f33 < arg4_m7a25669f52b54f33) {
         int local6_3_m7a25669f52b54f33 = arg2_m7a25669f52b54f33;
         arg2_m7a25669f52b54f33 = arg4_m7a25669f52b54f33;
         arg4_m7a25669f52b54f33 = local6_3_m7a25669f52b54f33;
      }

      if (arg3_m7a25669f52b54f33 > this.getX() + this.width) {
         arg3_m7a25669f52b54f33 = this.getX() + this.width;
      }

      if (arg1_m7a25669f52b54f33 > this.getX() + this.width) {
         arg1_m7a25669f52b54f33 = this.getX() + this.width;
      }

      arg0_m7a25669f52b54f33.fill(
         RenderType.guiTextHighlight(), arg1_m7a25669f52b54f33, arg2_m7a25669f52b54f33, arg3_m7a25669f52b54f33, arg4_m7a25669f52b54f33, -16776961
      );
   }

   public void moveCursorToEnd(boolean arg0_mb31b94c1c383536e) {
      this.moveCursorTo(this.value.length(), arg0_mb31b94c1c383536e);
   }

   public int getScreenX(int arg0_mab36ca5cdf7e2f38) {
      return arg0_mab36ca5cdf7e2f38 > this.value.length() ? this.getX() : this.getX() + this.font.width(this.value.substring(0, arg0_mab36ca5cdf7e2f38));
   }

   private int getMaxLength() {
      return this.maxLength;
   }

   public void setResponder(Consumer<String> arg0_m0a1e89d799315a87) {
      this.responder = arg0_m0a1e89d799315a87;
   }

   public void setBordered(boolean arg0_m4aa40ff2be339ad5) {
      this.bordered = arg0_m4aa40ff2be339ad5;
   }

   public void setFormatter(BiFunction<String, Integer, FormattedCharSequence> arg0_mb637fcbe715d4ec2) {
      this.formatter = arg0_mb637fcbe715d4ec2;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public EditBox(Font arg0_me710aa2299520178, int arg1_me710aa2299520178, int arg2_me710aa2299520178, Component arg3_me710aa2299520178) {
      this(arg0_me710aa2299520178, 0, 0, arg1_me710aa2299520178, arg2_me710aa2299520178, arg3_me710aa2299520178);
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m26f88e8bef360a02, int arg1_m26f88e8bef360a02, int arg2_m26f88e8bef360a02, float arg3_m26f88e8bef360a02) {
      if (this.isVisible()) {
         if (sg.VanillaUiSkinRenderer.isActive()) {
            this.britvaRender();
            return;
         }

         if (this.isBordered()) {
            ResourceLocation local5_2_m26f88e8bef360a02 = SPRITES.get(this.isActive(), this.isFocused());
            arg0_m26f88e8bef360a02.blitSprite(RenderType::guiTextured, local5_2_m26f88e8bef360a02, this.getX(), this.getY(), this.getWidth(), this.getHeight());
         }

         int local6_7_m26f88e8bef360a02;
         String local7_8_m26f88e8bef360a02;
         boolean local8_11_m26f88e8bef360a02;
         boolean local9_14_m26f88e8bef360a02;
         int local10_17_m26f88e8bef360a02;
         int local11_20_m26f88e8bef360a02;
         int local12_21_m26f88e8bef360a02;
         int local13_22_m26f88e8bef360a02;
         int local5_6_m26f88e8bef360a02;
         boolean var20;
         label113: {
            local5_6_m26f88e8bef360a02 = this.isEditable ? this.textColor : this.textColorUneditable;
            local6_7_m26f88e8bef360a02 = this.cursorPos - this.displayPos;
            local7_8_m26f88e8bef360a02 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
            local8_11_m26f88e8bef360a02 = local6_7_m26f88e8bef360a02 >= 0 && local6_7_m26f88e8bef360a02 <= local7_8_m26f88e8bef360a02.length();
            local9_14_m26f88e8bef360a02 = this.isFocused() && (Util.getMillis() - this.focusedTime) / 300L % 2L == 0L && local8_11_m26f88e8bef360a02;
            local10_17_m26f88e8bef360a02 = this.bordered ? this.getX() + 4 : this.getX();
            local11_20_m26f88e8bef360a02 = this.bordered ? this.getY() + (this.height - 8) / 2 : this.getY();
            local12_21_m26f88e8bef360a02 = local10_17_m26f88e8bef360a02;
            local13_22_m26f88e8bef360a02 = Mth.clamp(this.highlightPos - this.displayPos, 0, local7_8_m26f88e8bef360a02.length());
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("EditBox")) {
                  var20 = true;
                  break label113;
               }
            }

            var20 = false;
         }

         boolean local14_25_m26f88e8bef360a02 = var20;
         if (local14_25_m26f88e8bef360a02) {
            this.britvaUpdateAnim();
         } else {
            this.britvaLastValue = this.value;
            this.britvaSpawn.clear();
         }

         if (!local7_8_m26f88e8bef360a02.isEmpty()) {
            String local15_30_m26f88e8bef360a02 = local8_11_m26f88e8bef360a02
               ? local7_8_m26f88e8bef360a02.substring(0, local6_7_m26f88e8bef360a02)
               : local7_8_m26f88e8bef360a02;
            if (local14_25_m26f88e8bef360a02) {
               local12_21_m26f88e8bef360a02 = this.britvaDrawAnimated(
                  arg0_m26f88e8bef360a02,
                  local15_30_m26f88e8bef360a02,
                  this.displayPos,
                  local10_17_m26f88e8bef360a02,
                  local11_20_m26f88e8bef360a02,
                  local5_6_m26f88e8bef360a02
               );
            } else {
               local12_21_m26f88e8bef360a02 = arg0_m26f88e8bef360a02.drawString(
                  this.font,
                  this.formatter.apply(local15_30_m26f88e8bef360a02, this.displayPos),
                  local10_17_m26f88e8bef360a02,
                  local11_20_m26f88e8bef360a02,
                  local5_6_m26f88e8bef360a02
               );
            }
         }

         boolean local15_36_m26f88e8bef360a02 = this.cursorPos < this.value.length() || this.value.length() >= this.getMaxLength();
         int local16_37_m26f88e8bef360a02 = local12_21_m26f88e8bef360a02;
         if (!local8_11_m26f88e8bef360a02) {
            local16_37_m26f88e8bef360a02 = local6_7_m26f88e8bef360a02 > 0 ? local10_17_m26f88e8bef360a02 + this.width : local10_17_m26f88e8bef360a02;
         } else if (local15_36_m26f88e8bef360a02) {
            local16_37_m26f88e8bef360a02 = local12_21_m26f88e8bef360a02 - 1;
            local12_21_m26f88e8bef360a02--;
         }

         if (!local7_8_m26f88e8bef360a02.isEmpty() && local8_11_m26f88e8bef360a02 && local6_7_m26f88e8bef360a02 < local7_8_m26f88e8bef360a02.length()) {
            if (local14_25_m26f88e8bef360a02) {
               this.britvaDrawAnimated(
                  arg0_m26f88e8bef360a02,
                  local7_8_m26f88e8bef360a02.substring(local6_7_m26f88e8bef360a02),
                  this.displayPos + local6_7_m26f88e8bef360a02,
                  local12_21_m26f88e8bef360a02,
                  local11_20_m26f88e8bef360a02,
                  local5_6_m26f88e8bef360a02
               );
            } else {
               arg0_m26f88e8bef360a02.drawString(
                  this.font,
                  this.formatter.apply(local7_8_m26f88e8bef360a02.substring(local6_7_m26f88e8bef360a02), this.cursorPos),
                  local12_21_m26f88e8bef360a02,
                  local11_20_m26f88e8bef360a02,
                  local5_6_m26f88e8bef360a02
               );
            }
         }

         if (this.hint != null && local7_8_m26f88e8bef360a02.isEmpty() && !this.isFocused()) {
            arg0_m26f88e8bef360a02.drawString(this.font, this.hint, local12_21_m26f88e8bef360a02, local11_20_m26f88e8bef360a02, local5_6_m26f88e8bef360a02);
         }

         if (!local15_36_m26f88e8bef360a02 && this.suggestion != null) {
            arg0_m26f88e8bef360a02.drawString(this.font, this.suggestion, local16_37_m26f88e8bef360a02 - 1, local11_20_m26f88e8bef360a02, -8355712);
         }

         if (local9_14_m26f88e8bef360a02) {
            if (local15_36_m26f88e8bef360a02) {
               arg0_m26f88e8bef360a02.fill(
                  RenderType.guiOverlay(),
                  local16_37_m26f88e8bef360a02,
                  local11_20_m26f88e8bef360a02 - 1,
                  local16_37_m26f88e8bef360a02 + 1,
                  local11_20_m26f88e8bef360a02 + 1 + 9,
                  -3092272
               );
            } else {
               arg0_m26f88e8bef360a02.drawString(this.font, "_", local16_37_m26f88e8bef360a02, local11_20_m26f88e8bef360a02, local5_6_m26f88e8bef360a02);
            }
         }

         if (local13_22_m26f88e8bef360a02 != local6_7_m26f88e8bef360a02) {
            int local17_48_m26f88e8bef360a02 = local10_17_m26f88e8bef360a02
               + this.font.width(local7_8_m26f88e8bef360a02.substring(0, local13_22_m26f88e8bef360a02));
            this.renderHighlight(
               arg0_m26f88e8bef360a02,
               local16_37_m26f88e8bef360a02,
               local11_20_m26f88e8bef360a02 - 1,
               local17_48_m26f88e8bef360a02 - 1,
               local11_20_m26f88e8bef360a02 + 1 + 9
            );
         }
      }
   }

   @Override
   public void playDownSound(SoundManager arg0_m63c72e43c6df84a7) {
   }

   public String getHighlighted() {
      int local1_1_m83a4612dab3cf3ec = Math.min(this.cursorPos, this.highlightPos);
      int local2_2_m83a4612dab3cf3ec = Math.max(this.cursorPos, this.highlightPos);
      return this.value.substring(local1_1_m83a4612dab3cf3ec, local2_2_m83a4612dab3cf3ec);
   }

   public void moveCursorTo(int arg0_mcb3b759aa7d77c53, boolean arg1_mcb3b759aa7d77c53) {
      this.setCursorPosition(arg0_mcb3b759aa7d77c53);
      if (!arg1_mcb3b759aa7d77c53) {
         this.setHighlightPos(this.cursorPos);
      }

      this.onValueChange(this.value);
   }

   public int getInnerWidth() {
      return this.isBordered() ? this.width - 8 : this.width;
   }

   @Override
   public void setFocused(boolean arg0_m87698c6e64bceccc) {
      if (this.canLoseFocus || arg0_m87698c6e64bceccc) {
         super.setFocused(arg0_m87698c6e64bceccc);
         if (arg0_m87698c6e64bceccc) {
            this.focusedTime = Util.getMillis();
         }
      }
   }

   public EditBox(
      Font arg0_m83899aa83ff4d6a6,
      int arg1_m83899aa83ff4d6a6,
      int arg2_m83899aa83ff4d6a6,
      int arg3_m83899aa83ff4d6a6,
      int arg4_m83899aa83ff4d6a6,
      Component arg5_m83899aa83ff4d6a6
   ) {
      this(arg0_m83899aa83ff4d6a6, arg1_m83899aa83ff4d6a6, arg2_m83899aa83ff4d6a6, arg3_m83899aa83ff4d6a6, arg4_m83899aa83ff4d6a6, null, arg5_m83899aa83ff4d6a6);
   }

   public void deleteCharsToPos(int arg0_m491af4167a3f532f) {
      if (!this.value.isEmpty()) {
         if (this.highlightPos != this.cursorPos) {
            this.insertText("");
         } else {
            int local2_2_m491af4167a3f532f = Math.min(arg0_m491af4167a3f532f, this.cursorPos);
            int local3_3_m491af4167a3f532f = Math.max(arg0_m491af4167a3f532f, this.cursorPos);
            if (local2_2_m491af4167a3f532f != local3_3_m491af4167a3f532f) {
               String local4_4_m491af4167a3f532f = new StringBuilder(this.value).delete(local2_2_m491af4167a3f532f, local3_3_m491af4167a3f532f).toString();
               if (this.filter.test(local4_4_m491af4167a3f532f)) {
                  this.value = local4_4_m491af4167a3f532f;
                  this.moveCursorTo(local2_2_m491af4167a3f532f, false);
               }
            }
         }
      }
   }

   public void setValue(String arg0_m57b1413221d02709) {
      if (this.filter.test(arg0_m57b1413221d02709)) {
         if (arg0_m57b1413221d02709.length() > this.maxLength) {
            this.value = arg0_m57b1413221d02709.substring(0, this.maxLength);
         } else {
            this.value = arg0_m57b1413221d02709;
         }

         this.moveCursorToEnd(false);
         this.setHighlightPos(this.cursorPos);
         this.onValueChange(arg0_m57b1413221d02709);
      }
   }

   private void britvaRender() {
      float local1_1_m934e3e1dcca80932 = sg.VanillaUiSkinRenderer.updateHover(this, this.isFocused());
      if (this.bordered) {
         sg.UiRenderer.drawPanel(
            this.getX(),
            this.getY(),
            this.width,
            this.height,
            sg.CornerRadii.all(sg.VanillaUiSkinRenderer.controlRadius(this.height)),
            this.active ? 1.0F : 0.55F,
            0.12F * (1.0F - local1_1_m934e3e1dcca80932 * 0.4F),
            sg.UiStyleMath.lerpColor(318767103, sg.UiStyleMath.scaleAlpha(-8210689, 0.7F), local1_1_m934e3e1dcca80932)
         );
      }

      int local2_7_m934e3e1dcca80932 = this.isEditable ? -788742 : -6116424;
      int local3_8_m934e3e1dcca80932 = this.cursorPos - this.displayPos;
      String local4_9_m934e3e1dcca80932 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
      boolean local5_12_m934e3e1dcca80932 = local3_8_m934e3e1dcca80932 >= 0 && local3_8_m934e3e1dcca80932 <= local4_9_m934e3e1dcca80932.length();
      float local6_15_m934e3e1dcca80932 = this.bordered ? this.getX() + 6.0F : this.getX();
      float local7_18_m934e3e1dcca80932 = this.bordered ? this.getY() + (this.height - 8) / 2.0F : this.getY();
      float local8_19_m934e3e1dcca80932 = local6_15_m934e3e1dcca80932;
      if (!local4_9_m934e3e1dcca80932.isEmpty()) {
         local8_19_m934e3e1dcca80932 += sg.VanillaUiSkinRenderer.drawFormattedText(
            this.formatter.apply(local4_9_m934e3e1dcca80932, this.displayPos),
            local6_15_m934e3e1dcca80932,
            local7_18_m934e3e1dcca80932,
            local2_7_m934e3e1dcca80932
         );
      }

      if (this.hint != null && local4_9_m934e3e1dcca80932.isEmpty() && !this.isFocused()) {
         sg.VanillaUiSkinRenderer.drawFormattedText(this.hint.getVisualOrderText(), local6_15_m934e3e1dcca80932, local7_18_m934e3e1dcca80932, -6116424);
      }

      boolean local9_24_m934e3e1dcca80932 = this.cursorPos >= this.value.length() && this.value.length() < this.getMaxLength();
      if (local9_24_m934e3e1dcca80932 && this.suggestion != null) {
         sg.VanillaUiSkinRenderer.drawFormattedText(FormattedCharSequence.forward(this.suggestion, Style.EMPTY), local8_19_m934e3e1dcca80932, local7_18_m934e3e1dcca80932, -8551023);
      }

      float local10_29_m934e3e1dcca80932 = local5_12_m934e3e1dcca80932
         ? local6_15_m934e3e1dcca80932 + sg.VanillaUiSkinRenderer.textWidth(local4_9_m934e3e1dcca80932.substring(0, local3_8_m934e3e1dcca80932))
         : (local3_8_m934e3e1dcca80932 > 0 ? local6_15_m934e3e1dcca80932 + this.getInnerWidth() : local6_15_m934e3e1dcca80932);
      int local11_30_m934e3e1dcca80932 = Mth.clamp(this.highlightPos - this.displayPos, 0, local4_9_m934e3e1dcca80932.length());
      if (local11_30_m934e3e1dcca80932 != local3_8_m934e3e1dcca80932 && local5_12_m934e3e1dcca80932) {
         float local12_31_m934e3e1dcca80932 = local6_15_m934e3e1dcca80932
            + sg.VanillaUiSkinRenderer.textWidth(local4_9_m934e3e1dcca80932.substring(0, Math.min(local11_30_m934e3e1dcca80932, local3_8_m934e3e1dcca80932)));
         float local13_32_m934e3e1dcca80932 = local6_15_m934e3e1dcca80932
            + sg.VanillaUiSkinRenderer.textWidth(local4_9_m934e3e1dcca80932.substring(0, Math.max(local11_30_m934e3e1dcca80932, local3_8_m934e3e1dcca80932)));
         sg.UiRenderer.drawRoundedRect(
            local12_31_m934e3e1dcca80932,
            local7_18_m934e3e1dcca80932 - 1.5F,
            local13_32_m934e3e1dcca80932 - local12_31_m934e3e1dcca80932,
            11.0F,
            sg.CornerRadii.all(2.0F),
            1719842559
         );
      }

      if (this.isFocused() && local5_12_m934e3e1dcca80932 && (Util.getMillis() - this.focusedTime) / 500L % 2L == 0L) {
         sg.UiRenderer.drawRoundedRect(
            local10_29_m934e3e1dcca80932, local7_18_m934e3e1dcca80932 - 1.5F, 1.0F, 11.0F, sg.CornerRadii.all(0.5F), -8210689
         );
      }
   }

   @Override
   public boolean charTyped(char arg0_m1724ba2f5a64f16b, int arg1_m1724ba2f5a64f16b) {
      if (!this.canConsumeInput()) {
         return false;
      }

      if (StringUtil.isAllowedChatCharacter(arg0_m1724ba2f5a64f16b)) {
         if (this.isEditable) {
            this.insertText(Character.toString(arg0_m1724ba2f5a64f16b));
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean isEditable() {
      return this.isEditable;
   }

   private void onValueChange(String arg0_m8d32f92d9c0842d2) {
      if (this.responder != null) {
         this.responder.accept(arg0_m8d32f92d9c0842d2);
      }
   }

   public void setEditable(boolean arg0_m6e5d83815126cfb5) {
      this.isEditable = arg0_m6e5d83815126cfb5;
   }

   public int getCursorPosition() {
      return this.cursorPos;
   }

   public void moveCursor(int arg0_m88d15976ce36ef01, boolean arg1_m88d15976ce36ef01) {
      this.moveCursorTo(this.getCursorPos(arg0_m88d15976ce36ef01), arg1_m88d15976ce36ef01);
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_m0ae3437d86ee7886) {
      arg0_m0ae3437d86ee7886.add(NarratedElementType.TITLE, this.createNarrationMessage());
   }

   public int getWordPosition(int arg0_mcd9308ae902f0db5) {
      return this.getWordPosition(arg0_mcd9308ae902f0db5, this.getCursorPosition());
   }

   public void setTextColorUneditable(int arg0_m3a38799da580bb99) {
      this.textColorUneditable = arg0_m3a38799da580bb99;
   }

   public EditBox(
      Font arg0_m7e1d6d417b552b79,
      int arg1_m7e1d6d417b552b79,
      int arg2_m7e1d6d417b552b79,
      int arg3_m7e1d6d417b552b79,
      int arg4_m7e1d6d417b552b79,
      @Nullable EditBox arg5_m7e1d6d417b552b79,
      Component arg6_m7e1d6d417b552b79
   ) {
      super(arg1_m7e1d6d417b552b79, arg2_m7e1d6d417b552b79, arg3_m7e1d6d417b552b79, arg4_m7e1d6d417b552b79, arg6_m7e1d6d417b552b79);
      this.font = arg0_m7e1d6d417b552b79;
      if (arg5_m7e1d6d417b552b79 != null) {
         this.setValue(arg5_m7e1d6d417b552b79.getValue());
      }
   }

   private int getCursorPos(int arg0_m919a88192a564902) {
      return Util.offsetByCodepoints(this.value, this.cursorPos, arg0_m919a88192a564902);
   }

   public void moveCursorToStart(boolean arg0_m1950b9ba5297dc30) {
      this.moveCursorTo(0, arg0_m1950b9ba5297dc30);
   }

   public void setFilter(Predicate<String> arg0_m5574e1264cb034a9) {
      this.filter = arg0_m5574e1264cb034a9;
   }

   public void setSuggestion(@Nullable String arg0_m2f29b615e4739063) {
      this.suggestion = arg0_m2f29b615e4739063;
   }

   @Override
   public void onClick(double arg0_macba9f1ebc5f7ac6, double arg1_macba9f1ebc5f7ac6) {
      if (sg.VanillaUiSkinRenderer.isActive()) {
         float local5_3_macba9f1ebc5f7ac6 = (float)arg0_macba9f1ebc5f7ac6 - this.getX() - (this.bordered ? 6.0F : 0.0F);
         String local6_4_macba9f1ebc5f7ac6 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
         this.moveCursorTo(sg.VanillaUiSkinRenderer.characterIndexAt(local6_4_macba9f1ebc5f7ac6, local5_3_macba9f1ebc5f7ac6) + this.displayPos, Screen.hasShiftDown());
      } else {
         int local5_6_macba9f1ebc5f7ac6 = Mth.floor(arg0_macba9f1ebc5f7ac6) - this.getX();
         if (this.bordered) {
            local5_6_macba9f1ebc5f7ac6 -= 4;
         }

         String local6_8_macba9f1ebc5f7ac6 = this.font.plainSubstrByWidth(this.value.substring(this.displayPos), this.getInnerWidth());
         this.moveCursorTo(
            this.font.plainSubstrByWidth(local6_8_macba9f1ebc5f7ac6, local5_6_macba9f1ebc5f7ac6).length() + this.displayPos, Screen.hasShiftDown()
         );
      }
   }

   private void britvaUpdateAnim() {
      String local1_1_me1e1afc966df6253 = this.value;
      if (!local1_1_me1e1afc966df6253.equals(this.britvaLastValue)) {
         int local2_3_me1e1afc966df6253 = this.britvaLastValue.length();
         int local3_4_me1e1afc966df6253 = local1_1_me1e1afc966df6253.length();
         int local4_5_me1e1afc966df6253 = 0;
         int local5_6_me1e1afc966df6253 = Math.min(local2_3_me1e1afc966df6253, local3_4_me1e1afc966df6253);

         while (
            local4_5_me1e1afc966df6253 < local5_6_me1e1afc966df6253
               && this.britvaLastValue.charAt(local4_5_me1e1afc966df6253) == local1_1_me1e1afc966df6253.charAt(local4_5_me1e1afc966df6253)
         ) {
            local4_5_me1e1afc966df6253++;
         }

         if (local3_4_me1e1afc966df6253 > local2_3_me1e1afc966df6253 && local4_5_me1e1afc966df6253 >= local2_3_me1e1afc966df6253) {
            long local6_8_me1e1afc966df6253 = System.currentTimeMillis();

            for (int local8_9_me1e1afc966df6253 = local2_3_me1e1afc966df6253;
               local8_9_me1e1afc966df6253 < local3_4_me1e1afc966df6253;
               local8_9_me1e1afc966df6253++
            ) {
               this.britvaSpawn.put(local8_9_me1e1afc966df6253, local6_8_me1e1afc966df6253);
            }
         } else {
            this.britvaSpawn.keySet().removeIf(arg1_m8df780a4a67bfaca -> arg1_m8df780a4a67bfaca >= local3_4_me1e1afc966df6253);
         }

         this.britvaLastValue = local1_1_me1e1afc966df6253;
      }
   }
}

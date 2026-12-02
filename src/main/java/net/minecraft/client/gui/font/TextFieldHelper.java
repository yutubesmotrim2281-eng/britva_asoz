package net.minecraft.client.gui.font;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextFieldHelper {
   private final Supplier<String> getMessageFn;
   private final Consumer<String> setMessageFn;
   private final Supplier<String> getClipboardFn;
   private final Consumer<String> setClipboardFn;
   private final Predicate<String> stringValidator;
   private int cursorPos;
   private int selectionPos;

   public boolean charTyped(char arg0_m86fed3f2c70d3267) {
      if (StringUtil.isAllowedChatCharacter(arg0_m86fed3f2c70d3267)) {
         this.insertText(this.getMessageFn.get(), Character.toString(arg0_m86fed3f2c70d3267));
      }

      return true;
   }

   public static Supplier<String> createClipboardGetter(Minecraft arg0_m5573e78fc36dbcfd) {
      return () -> getClipboardContents(arg0_m5573e78fc36dbcfd);
   }

   public void setCursorToStart() {
      this.setCursorToStart(false);
   }

   public void setCursorToStart(boolean arg0_m96b51b8e07054632) {
      this.cursorPos = 0;
      this.resetSelectionIfNeeded(arg0_m96b51b8e07054632);
   }

   public void setCursorPos(int arg0_ma21c42319815c652) {
      this.setCursorPos(arg0_ma21c42319815c652, true);
   }

   public boolean keyPressed(int arg0_m5d8e028161df8b00) {
      if (Screen.isSelectAll(arg0_m5d8e028161df8b00)) {
         this.selectAll();
         return true;
      }

      if (Screen.isCopy(arg0_m5d8e028161df8b00)) {
         this.copy();
         return true;
      }

      if (Screen.isPaste(arg0_m5d8e028161df8b00)) {
         this.paste();
         return true;
      }

      if (Screen.isCut(arg0_m5d8e028161df8b00)) {
         this.cut();
         return true;
      }

      TextFieldHelper.CursorStep local2_7_m5d8e028161df8b00 = Screen.hasControlDown() ? TextFieldHelper.CursorStep.WORD : TextFieldHelper.CursorStep.CHARACTER;
      if (arg0_m5d8e028161df8b00 == 259) {
         this.removeFromCursor(-1, local2_7_m5d8e028161df8b00);
         return true;
      }

      if (arg0_m5d8e028161df8b00 == 261) {
         this.removeFromCursor(1, local2_7_m5d8e028161df8b00);
      } else {
         if (arg0_m5d8e028161df8b00 == 263) {
            this.moveBy(-1, Screen.hasShiftDown(), local2_7_m5d8e028161df8b00);
            return true;
         }

         if (arg0_m5d8e028161df8b00 == 262) {
            this.moveBy(1, Screen.hasShiftDown(), local2_7_m5d8e028161df8b00);
            return true;
         }

         if (arg0_m5d8e028161df8b00 == 268) {
            this.setCursorToStart(Screen.hasShiftDown());
            return true;
         }

         if (arg0_m5d8e028161df8b00 == 269) {
            this.setCursorToEnd(Screen.hasShiftDown());
            return true;
         }
      }

      return false;
   }

   public void setSelectionPos(int arg0_m941148181c3aef7a) {
      this.selectionPos = this.clampToMsgLength(arg0_m941148181c3aef7a);
   }

   public static String getClipboardContents(Minecraft arg0_meb18e0412a3271a6) {
      return ChatFormatting.stripFormatting(arg0_meb18e0412a3271a6.keyboardHandler.getClipboard().replaceAll("\\r", ""));
   }

   public static Consumer<String> createClipboardSetter(Minecraft arg0_m33bd15244cccc776) {
      return arg1_mc878fcad9f019e90 -> setClipboardContents(arg0_m33bd15244cccc776, arg1_mc878fcad9f019e90);
   }

   private void insertText(String arg0_m0b6a3b3dd4e0eb79, String arg1_m0b6a3b3dd4e0eb79) {
      if (this.selectionPos != this.cursorPos) {
         arg0_m0b6a3b3dd4e0eb79 = this.deleteSelection(arg0_m0b6a3b3dd4e0eb79);
      }

      this.cursorPos = Mth.clamp(this.cursorPos, 0, arg0_m0b6a3b3dd4e0eb79.length());
      String local3_2_m0b6a3b3dd4e0eb79 = new StringBuilder(arg0_m0b6a3b3dd4e0eb79).insert(this.cursorPos, arg1_m0b6a3b3dd4e0eb79).toString();
      if (this.stringValidator.test(local3_2_m0b6a3b3dd4e0eb79)) {
         this.setMessageFn.accept(local3_2_m0b6a3b3dd4e0eb79);
         this.selectionPos = this.cursorPos = Math.min(local3_2_m0b6a3b3dd4e0eb79.length(), this.cursorPos + arg1_m0b6a3b3dd4e0eb79.length());
      }
   }

   public void moveByChars(int arg0_m079148c551f031f2, boolean arg1_m079148c551f031f2) {
      this.cursorPos = Util.offsetByCodepoints(this.getMessageFn.get(), this.cursorPos, arg0_m079148c551f031f2);
      this.resetSelectionIfNeeded(arg1_m079148c551f031f2);
   }

   public void moveByWords(int arg0_ma5455ee8d44ad904, boolean arg1_ma5455ee8d44ad904) {
      this.cursorPos = StringSplitter.getWordPosition(this.getMessageFn.get(), arg0_ma5455ee8d44ad904, this.cursorPos, true);
      this.resetSelectionIfNeeded(arg1_ma5455ee8d44ad904);
   }

   public void moveByWords(int arg0_mc68b8d6eecfdfaea) {
      this.moveByWords(arg0_mc68b8d6eecfdfaea, false);
   }

   public static void setClipboardContents(Minecraft arg0_m13b195332d2a4fb8, String arg1_m13b195332d2a4fb8) {
      arg0_m13b195332d2a4fb8.keyboardHandler.setClipboard(arg1_m13b195332d2a4fb8);
   }

   public int getSelectionPos() {
      return this.selectionPos;
   }

   public boolean isSelecting() {
      return this.cursorPos != this.selectionPos;
   }

   public void setSelectionRange(int arg0_mbd101be6a417a3e8, int arg1_mbd101be6a417a3e8) {
      int local3_1_mbd101be6a417a3e8 = this.getMessageFn.get().length();
      this.cursorPos = Mth.clamp(arg0_mbd101be6a417a3e8, 0, local3_1_mbd101be6a417a3e8);
      this.selectionPos = Mth.clamp(arg1_mbd101be6a417a3e8, 0, local3_1_mbd101be6a417a3e8);
   }

   public void copy() {
      this.setClipboardFn.accept(this.getSelected(this.getMessageFn.get()));
   }

   public void removeFromCursor(int arg0_mae5a06f0d06c074b, TextFieldHelper.CursorStep arg1_mae5a06f0d06c074b) {
      switch (arg1_mae5a06f0d06c074b) {
         case CHARACTER:
            this.removeCharsFromCursor(arg0_mae5a06f0d06c074b);
            break;
         case WORD:
            this.removeWordsFromCursor(arg0_mae5a06f0d06c074b);
      }
   }

   public void paste() {
      this.insertText(this.getMessageFn.get(), this.getClipboardFn.get());
      this.selectionPos = this.cursorPos;
   }

   private int clampToMsgLength(int arg0_mf71cd5f32c5c64fd) {
      return Mth.clamp(arg0_mf71cd5f32c5c64fd, 0, this.getMessageFn.get().length());
   }

   public void insertText(String arg0_m61dd04e5ca318c9e) {
      this.insertText(this.getMessageFn.get(), arg0_m61dd04e5ca318c9e);
   }

   public int getCursorPos() {
      return this.cursorPos;
   }

   public void removeCharsFromCursor(int arg0_mdd8a436341429774) {
      String local2_1_mdd8a436341429774 = this.getMessageFn.get();
      if (!local2_1_mdd8a436341429774.isEmpty()) {
         String local3_2_mdd8a436341429774;
         if (this.selectionPos != this.cursorPos) {
            local3_2_mdd8a436341429774 = this.deleteSelection(local2_1_mdd8a436341429774);
         } else {
            int local4_4_mdd8a436341429774 = Util.offsetByCodepoints(local2_1_mdd8a436341429774, this.cursorPos, arg0_mdd8a436341429774);
            int local5_5_mdd8a436341429774 = Math.min(local4_4_mdd8a436341429774, this.cursorPos);
            int local6_6_mdd8a436341429774 = Math.max(local4_4_mdd8a436341429774, this.cursorPos);
            local3_2_mdd8a436341429774 = new StringBuilder(local2_1_mdd8a436341429774)
               .delete(local5_5_mdd8a436341429774, local6_6_mdd8a436341429774)
               .toString();
            if (arg0_mdd8a436341429774 < 0) {
               this.selectionPos = this.cursorPos = local5_5_mdd8a436341429774;
            }
         }

         this.setMessageFn.accept(local3_2_mdd8a436341429774);
      }
   }

   public void moveByChars(int arg0_m15fc7928fbd82c68) {
      this.moveByChars(arg0_m15fc7928fbd82c68, false);
   }

   public void setCursorToEnd() {
      this.setCursorToEnd(false);
   }

   private void resetSelectionIfNeeded(boolean arg0_ma8e5178381d9b161) {
      if (!arg0_ma8e5178381d9b161) {
         this.selectionPos = this.cursorPos;
      }
   }

   public void removeWordsFromCursor(int arg0_m608e4143c1f91fa3) {
      int local2_1_m608e4143c1f91fa3 = StringSplitter.getWordPosition(this.getMessageFn.get(), arg0_m608e4143c1f91fa3, this.cursorPos, true);
      this.removeCharsFromCursor(local2_1_m608e4143c1f91fa3 - this.cursorPos);
   }

   private String deleteSelection(String arg0_m77140b002640fd24) {
      if (this.selectionPos == this.cursorPos) {
         return arg0_m77140b002640fd24;
      }

      int local2_2_m77140b002640fd24 = Math.min(this.cursorPos, this.selectionPos);
      int local3_3_m77140b002640fd24 = Math.max(this.cursorPos, this.selectionPos);
      String local4_4_m77140b002640fd24 = arg0_m77140b002640fd24.substring(0, local2_2_m77140b002640fd24)
         + arg0_m77140b002640fd24.substring(local3_3_m77140b002640fd24);
      this.selectionPos = this.cursorPos = local2_2_m77140b002640fd24;
      return local4_4_m77140b002640fd24;
   }

   public void selectAll() {
      this.selectionPos = 0;
      this.cursorPos = this.getMessageFn.get().length();
   }

   public TextFieldHelper(
      Supplier<String> arg0_m9f6f533540fd9764,
      Consumer<String> arg1_m9f6f533540fd9764,
      Supplier<String> arg2_m9f6f533540fd9764,
      Consumer<String> arg3_m9f6f533540fd9764,
      Predicate<String> arg4_m9f6f533540fd9764
   ) {
      this.getMessageFn = arg0_m9f6f533540fd9764;
      this.setMessageFn = arg1_m9f6f533540fd9764;
      this.getClipboardFn = arg2_m9f6f533540fd9764;
      this.setClipboardFn = arg3_m9f6f533540fd9764;
      this.stringValidator = arg4_m9f6f533540fd9764;
      this.setCursorToEnd();
   }

   public void setCursorToEnd(boolean arg0_m2cf5d968abc55bbd) {
      this.cursorPos = this.getMessageFn.get().length();
      this.resetSelectionIfNeeded(arg0_m2cf5d968abc55bbd);
   }

   public void setCursorPos(int arg0_mfcb07f1727712d18, boolean arg1_mfcb07f1727712d18) {
      this.cursorPos = this.clampToMsgLength(arg0_mfcb07f1727712d18);
      this.resetSelectionIfNeeded(arg1_mfcb07f1727712d18);
   }

   private String getSelected(String arg0_m13480dac7a6386a1) {
      int local2_1_m13480dac7a6386a1 = Math.min(this.cursorPos, this.selectionPos);
      int local3_2_m13480dac7a6386a1 = Math.max(this.cursorPos, this.selectionPos);
      return arg0_m13480dac7a6386a1.substring(local2_1_m13480dac7a6386a1, local3_2_m13480dac7a6386a1);
   }

   public void cut() {
      String local1_1_mf9392eff0c812c88 = this.getMessageFn.get();
      this.setClipboardFn.accept(this.getSelected(local1_1_mf9392eff0c812c88));
      this.setMessageFn.accept(this.deleteSelection(local1_1_mf9392eff0c812c88));
   }

   public void moveBy(int arg0_m9c6b0ab12a60c68e, boolean arg1_m9c6b0ab12a60c68e, TextFieldHelper.CursorStep arg2_m9c6b0ab12a60c68e) {
      switch (arg2_m9c6b0ab12a60c68e) {
         case CHARACTER:
            this.moveByChars(arg0_m9c6b0ab12a60c68e, arg1_m9c6b0ab12a60c68e);
            break;
         case WORD:
            this.moveByWords(arg0_m9c6b0ab12a60c68e, arg1_m9c6b0ab12a60c68e);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum CursorStep {
      CHARACTER,
      WORD;
   }
}

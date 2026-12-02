package net.minecraft.client.gui.components;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MultilineTextField {
   public static final int NO_CHARACTER_LIMIT = Integer.MAX_VALUE;
   private static final int LINE_SEEK_PIXEL_BIAS = 2;
   private final Font font;
   private final List<MultilineTextField.StringView> displayLines = Lists.newArrayList();
   private String value;
   private int cursor;
   private int selectCursor;
   private boolean selecting;
   private int characterLimit = Integer.MAX_VALUE;
   private final int width;
   private Consumer<String> valueListener = arg0_m43cf07e80add0ebc -> {};
   private Runnable cursorListener = () -> {};

   public int getLineAtCursor() {
      for (int local1_1_m2ff29d3a90aa3135 = 0; local1_1_m2ff29d3a90aa3135 < this.displayLines.size(); local1_1_m2ff29d3a90aa3135++) {
         MultilineTextField.StringView local2_2_m2ff29d3a90aa3135 = this.displayLines.get(local1_1_m2ff29d3a90aa3135);
         if (this.cursor >= local2_2_m2ff29d3a90aa3135.beginIndex && this.cursor <= local2_2_m2ff29d3a90aa3135.endIndex) {
            return local1_1_m2ff29d3a90aa3135;
         }
      }

      return -1;
   }

   public void deleteText(int arg0_ma542754809b34065) {
      if (!this.hasSelection()) {
         this.selectCursor = Mth.clamp(this.cursor + arg0_ma542754809b34065, 0, this.value.length());
      }

      this.insertText("");
   }

   public boolean hasCharacterLimit() {
      return this.characterLimit != Integer.MAX_VALUE;
   }

   @VisibleForTesting
   public MultilineTextField.StringView getPreviousWord() {
      if (this.value.isEmpty()) {
         return MultilineTextField.StringView.EMPTY;
      }

      int local1_2_m422f417667b5ed1e = Mth.clamp(this.cursor, 0, this.value.length() - 1);

      while (local1_2_m422f417667b5ed1e > 0 && Character.isWhitespace(this.value.charAt(local1_2_m422f417667b5ed1e - 1))) {
         local1_2_m422f417667b5ed1e--;
      }

      while (local1_2_m422f417667b5ed1e > 0 && !Character.isWhitespace(this.value.charAt(local1_2_m422f417667b5ed1e - 1))) {
         local1_2_m422f417667b5ed1e--;
      }

      return new MultilineTextField.StringView(local1_2_m422f417667b5ed1e, this.getWordEndPosition(local1_2_m422f417667b5ed1e));
   }

   public void setValueListener(Consumer<String> arg0_m25ee80ae0c68d55a) {
      this.valueListener = arg0_m25ee80ae0c68d55a;
   }

   public int characterLimit() {
      return this.characterLimit;
   }

   public void seekCursorLine(int arg0_ma128c28d2559efc3) {
      if (arg0_ma128c28d2559efc3 != 0) {
         int local2_1_ma128c28d2559efc3 = this.font.width(this.value.substring(this.getCursorLineView().beginIndex, this.cursor)) + 2;
         MultilineTextField.StringView local3_2_ma128c28d2559efc3 = this.getCursorLineView(arg0_ma128c28d2559efc3);
         int local4_3_ma128c28d2559efc3 = this.font
            .plainSubstrByWidth(this.value.substring(local3_2_ma128c28d2559efc3.beginIndex, local3_2_ma128c28d2559efc3.endIndex), local2_1_ma128c28d2559efc3)
            .length();
         this.seekCursor(Whence.ABSOLUTE, local3_2_ma128c28d2559efc3.beginIndex + local4_3_ma128c28d2559efc3);
      }
   }

   public MultilineTextField(Font arg0_m436a2d646951b2c4, int arg1_m436a2d646951b2c4) {
      this.font = arg0_m436a2d646951b2c4;
      this.width = arg1_m436a2d646951b2c4;
      this.setValue("");
   }

   private String truncateFullText(String arg0_m3111d3320eded7cc) {
      return this.hasCharacterLimit() ? StringUtil.truncateStringIfNecessary(arg0_m3111d3320eded7cc, this.characterLimit, false) : arg0_m3111d3320eded7cc;
   }

   private MultilineTextField.StringView getCursorLineView(int arg0_mf1903448840a2d9b) {
      int local2_1_mf1903448840a2d9b = this.getLineAtCursor();
      if (local2_1_mf1903448840a2d9b < 0) {
         throw new IllegalStateException("Cursor is not within text (cursor = " + this.cursor + ", length = " + this.value.length() + ")");
      } else {
         return this.displayLines.get(Mth.clamp(local2_1_mf1903448840a2d9b + arg0_mf1903448840a2d9b, 0, this.displayLines.size() - 1));
      }
   }

   public MultilineTextField.StringView getSelected() {
      return new MultilineTextField.StringView(Math.min(this.selectCursor, this.cursor), Math.max(this.selectCursor, this.cursor));
   }

   public void setSelecting(boolean arg0_m5bc918f46bda564e) {
      this.selecting = arg0_m5bc918f46bda564e;
   }

   public MultilineTextField.StringView getLineView(int arg0_m7b526accd29be817) {
      return this.displayLines.get(Mth.clamp(arg0_m7b526accd29be817, 0, this.displayLines.size() - 1));
   }

   public void seekCursorToPoint(double arg0_mb053c35dec51d4d5, double arg1_mb053c35dec51d4d5) {
      int local5_1_mb053c35dec51d4d5 = Mth.floor(arg0_mb053c35dec51d4d5);
      int local6_2_mb053c35dec51d4d5 = Mth.floor(arg1_mb053c35dec51d4d5 / 9.0);
      MultilineTextField.StringView local7_3_mb053c35dec51d4d5 = this.displayLines.get(Mth.clamp(local6_2_mb053c35dec51d4d5, 0, this.displayLines.size() - 1));
      int local8_4_mb053c35dec51d4d5 = this.font
         .plainSubstrByWidth(this.value.substring(local7_3_mb053c35dec51d4d5.beginIndex, local7_3_mb053c35dec51d4d5.endIndex), local5_1_mb053c35dec51d4d5)
         .length();
      this.seekCursor(Whence.ABSOLUTE, local7_3_mb053c35dec51d4d5.beginIndex + local8_4_mb053c35dec51d4d5);
   }

   @VisibleForTesting
   public String getSelectedText() {
      MultilineTextField.StringView local1_1_m63b51bbcc92baff9 = this.getSelected();
      return this.value.substring(local1_1_m63b51bbcc92baff9.beginIndex, local1_1_m63b51bbcc92baff9.endIndex);
   }

   public void setCursorListener(Runnable arg0_m9249064d057ec4cd) {
      this.cursorListener = arg0_m9249064d057ec4cd;
   }

   private void onValueChange() {
      this.reflowDisplayLines();
      this.valueListener.accept(this.value);
      this.cursorListener.run();
   }

   public Iterable<MultilineTextField.StringView> iterateLines() {
      return this.displayLines;
   }

   public void seekCursor(Whence arg0_m636b1799a050b35d, int arg1_m636b1799a050b35d) {
      switch (arg0_m636b1799a050b35d) {
         case ABSOLUTE:
            this.cursor = arg1_m636b1799a050b35d;
            break;
         case RELATIVE:
            this.cursor += arg1_m636b1799a050b35d;
            break;
         case END:
            this.cursor = this.value.length() + arg1_m636b1799a050b35d;
      }

      this.cursor = Mth.clamp(this.cursor, 0, this.value.length());
      this.cursorListener.run();
      if (!this.selecting) {
         this.selectCursor = this.cursor;
      }
   }

   public void setValue(String arg0_m1656044eb08bc813) {
      this.value = this.truncateFullText(arg0_m1656044eb08bc813);
      this.cursor = this.value.length();
      this.selectCursor = this.cursor;
      this.onValueChange();
   }

   public int getLineCount() {
      return this.displayLines.size();
   }

   public void insertText(String arg0_mf0506e5813de894a) {
      if (!arg0_mf0506e5813de894a.isEmpty() || this.hasSelection()) {
         String local2_2_mf0506e5813de894a = this.truncateInsertionText(StringUtil.filterText(arg0_mf0506e5813de894a, true));
         MultilineTextField.StringView local3_3_mf0506e5813de894a = this.getSelected();
         this.value = new StringBuilder(this.value)
            .replace(local3_3_mf0506e5813de894a.beginIndex, local3_3_mf0506e5813de894a.endIndex, local2_2_mf0506e5813de894a)
            .toString();
         this.cursor = local3_3_mf0506e5813de894a.beginIndex + local2_2_mf0506e5813de894a.length();
         this.selectCursor = this.cursor;
         this.onValueChange();
      }
   }

   public boolean keyPressed(int arg0_m6f8041e1fb816336) {
      this.selecting = Screen.hasShiftDown();
      if (Screen.isSelectAll(arg0_m6f8041e1fb816336)) {
         this.cursor = this.value.length();
         this.selectCursor = 0;
         return true;
      }

      if (Screen.isCopy(arg0_m6f8041e1fb816336)) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         return true;
      }

      if (Screen.isPaste(arg0_m6f8041e1fb816336)) {
         this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
         return true;
      }

      if (Screen.isCut(arg0_m6f8041e1fb816336)) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getSelectedText());
         this.insertText("");
         return true;
      }

      switch (arg0_m6f8041e1fb816336) {
         case 257:
         case 335:
            this.insertText("\n");
            return true;
         case 259:
            if (Screen.hasControlDown()) {
               MultilineTextField.StringView local2_7_m6f8041e1fb816336 = this.getPreviousWord();
               this.deleteText(local2_7_m6f8041e1fb816336.beginIndex - this.cursor);
            } else {
               this.deleteText(-1);
            }

            return true;
         case 261:
            if (Screen.hasControlDown()) {
               MultilineTextField.StringView local2_12_m6f8041e1fb816336 = this.getNextWord();
               this.deleteText(local2_12_m6f8041e1fb816336.beginIndex - this.cursor);
            } else {
               this.deleteText(1);
            }

            return true;
         case 262:
            if (Screen.hasControlDown()) {
               MultilineTextField.StringView local2_17_m6f8041e1fb816336 = this.getNextWord();
               this.seekCursor(Whence.ABSOLUTE, local2_17_m6f8041e1fb816336.beginIndex);
            } else {
               this.seekCursor(Whence.RELATIVE, 1);
            }

            return true;
         case 263:
            if (Screen.hasControlDown()) {
               MultilineTextField.StringView local2_22_m6f8041e1fb816336 = this.getPreviousWord();
               this.seekCursor(Whence.ABSOLUTE, local2_22_m6f8041e1fb816336.beginIndex);
            } else {
               this.seekCursor(Whence.RELATIVE, -1);
            }

            return true;
         case 264:
            if (!Screen.hasControlDown()) {
               this.seekCursorLine(1);
            }

            return true;
         case 265:
            if (!Screen.hasControlDown()) {
               this.seekCursorLine(-1);
            }

            return true;
         case 266:
            this.seekCursor(Whence.ABSOLUTE, 0);
            return true;
         case 267:
            this.seekCursor(Whence.END, 0);
            return true;
         case 268:
            if (Screen.hasControlDown()) {
               this.seekCursor(Whence.ABSOLUTE, 0);
            } else {
               this.seekCursor(Whence.ABSOLUTE, this.getCursorLineView().beginIndex);
            }

            return true;
         case 269:
            if (Screen.hasControlDown()) {
               this.seekCursor(Whence.END, 0);
            } else {
               this.seekCursor(Whence.ABSOLUTE, this.getCursorLineView().endIndex);
            }

            return true;
         default:
            return false;
      }
   }

   public int cursor() {
      return this.cursor;
   }

   private int getWordEndPosition(int arg0_mcaf100ec47338e2e) {
      int local2_1_mcaf100ec47338e2e = arg0_mcaf100ec47338e2e;

      while (local2_1_mcaf100ec47338e2e < this.value.length() && !Character.isWhitespace(this.value.charAt(local2_1_mcaf100ec47338e2e))) {
         local2_1_mcaf100ec47338e2e++;
      }

      return local2_1_mcaf100ec47338e2e;
   }

   public String value() {
      return this.value;
   }

   @VisibleForTesting
   public MultilineTextField.StringView getNextWord() {
      if (this.value.isEmpty()) {
         return MultilineTextField.StringView.EMPTY;
      }

      int local1_2_md5eb9d1f8d501412 = Mth.clamp(this.cursor, 0, this.value.length() - 1);

      while (local1_2_md5eb9d1f8d501412 < this.value.length() && !Character.isWhitespace(this.value.charAt(local1_2_md5eb9d1f8d501412))) {
         local1_2_md5eb9d1f8d501412++;
      }

      while (local1_2_md5eb9d1f8d501412 < this.value.length() && Character.isWhitespace(this.value.charAt(local1_2_md5eb9d1f8d501412))) {
         local1_2_md5eb9d1f8d501412++;
      }

      return new MultilineTextField.StringView(local1_2_md5eb9d1f8d501412, this.getWordEndPosition(local1_2_md5eb9d1f8d501412));
   }

   private MultilineTextField.StringView getCursorLineView() {
      return this.getCursorLineView(0);
   }

   private void reflowDisplayLines() {
      this.displayLines.clear();
      if (this.value.isEmpty()) {
         this.displayLines.add(MultilineTextField.StringView.EMPTY);
      } else {
         this.font
            .getSplitter()
            .splitLines(
               this.value,
               this.width,
               Style.EMPTY,
               false,
               (arg0_mfa920384fccfdd04, arg1_mfa920384fccfdd04, arg2_mfa920384fccfdd04) -> this.displayLines
                  .add(new MultilineTextField.StringView(arg1_mfa920384fccfdd04, arg2_mfa920384fccfdd04))
            );
         if (this.value.charAt(this.value.length() - 1) == '\n') {
            this.displayLines.add(new MultilineTextField.StringView(this.value.length(), this.value.length()));
         }
      }
   }

   private String truncateInsertionText(String arg0_me43db01fe1ab3c53) {
      if (this.hasCharacterLimit()) {
         int local2_1_me43db01fe1ab3c53 = this.characterLimit - this.value.length();
         return StringUtil.truncateStringIfNecessary(arg0_me43db01fe1ab3c53, local2_1_me43db01fe1ab3c53, false);
      } else {
         return arg0_me43db01fe1ab3c53;
      }
   }

   public void setCharacterLimit(int arg0_mcc6e564518390dcf) {
      if (arg0_mcc6e564518390dcf < 0) {
         throw new IllegalArgumentException("Character limit cannot be negative");
      }

      this.characterLimit = arg0_mcc6e564518390dcf;
   }

   public boolean hasSelection() {
      return this.selectCursor != this.cursor;
   }

   @OnlyIn(Dist.CLIENT)
   protected record StringView(int beginIndex, int endIndex) {
      static final MultilineTextField.StringView EMPTY = new MultilineTextField.StringView(0, 0);
   }
}

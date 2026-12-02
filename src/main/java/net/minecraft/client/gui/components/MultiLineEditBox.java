package net.minecraft.client.gui.components;

import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MultiLineEditBox extends AbstractTextAreaWidget {
   private static final int CURSOR_INSERT_WIDTH = 1;
   private static final int CURSOR_INSERT_COLOR = -3092272;
   private static final String CURSOR_APPEND_CHARACTER = "_";
   private static final int TEXT_COLOR = -2039584;
   private static final int PLACEHOLDER_TEXT_COLOR = -857677600;
   private static final int CURSOR_BLINK_INTERVAL_MS = 300;
   private final Font font;
   private final Component placeholder;
   private final MultilineTextField textField;
   private long focusedTime = Util.getMillis();

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_md3722f1421d394e7) {
      arg0_md3722f1421d394e7.add(NarratedElementType.TITLE, Component.translatable("gui.narrate.editBox", this.getMessage(), this.getValue()));
   }

   public String getValue() {
      return this.textField.value();
   }

   @Override
   protected void renderContents(GuiGraphics arg0_m53f35ff18ff15815, int arg1_m53f35ff18ff15815, int arg2_m53f35ff18ff15815, float arg3_m53f35ff18ff15815) {
      String local5_1_m53f35ff18ff15815 = this.textField.value();
      if (local5_1_m53f35ff18ff15815.isEmpty() && !this.isFocused()) {
         arg0_m53f35ff18ff15815.drawWordWrap(
            this.font, this.placeholder, this.getInnerLeft(), this.getInnerTop(), this.width - this.totalInnerPadding(), -857677600
         );
      } else {
         int local6_3_m53f35ff18ff15815 = this.textField.cursor();
         boolean local7_6_m53f35ff18ff15815 = this.isFocused() && (Util.getMillis() - this.focusedTime) / 300L % 2L == 0L;
         boolean local8_9_m53f35ff18ff15815 = local6_3_m53f35ff18ff15815 < local5_1_m53f35ff18ff15815.length();
         int local9_10_m53f35ff18ff15815 = 0;
         int local10_11_m53f35ff18ff15815 = 0;
         int local11_12_m53f35ff18ff15815 = this.getInnerTop();

         for (MultilineTextField.StringView local13_14_m53f35ff18ff15815 : this.textField.iterateLines()) {
            boolean local14_15_m53f35ff18ff15815 = this.withinContentAreaTopBottom(local11_12_m53f35ff18ff15815, local11_12_m53f35ff18ff15815 + 9);
            if (local7_6_m53f35ff18ff15815
               && local8_9_m53f35ff18ff15815
               && local6_3_m53f35ff18ff15815 >= local13_14_m53f35ff18ff15815.beginIndex()
               && local6_3_m53f35ff18ff15815 <= local13_14_m53f35ff18ff15815.endIndex()) {
               if (local14_15_m53f35ff18ff15815) {
                  local9_10_m53f35ff18ff15815 = arg0_m53f35ff18ff15815.drawString(
                        this.font,
                        local5_1_m53f35ff18ff15815.substring(local13_14_m53f35ff18ff15815.beginIndex(), local6_3_m53f35ff18ff15815),
                        this.getInnerLeft(),
                        local11_12_m53f35ff18ff15815,
                        -2039584
                     )
                     - 1;
                  arg0_m53f35ff18ff15815.fill(
                     local9_10_m53f35ff18ff15815,
                     local11_12_m53f35ff18ff15815 - 1,
                     local9_10_m53f35ff18ff15815 + 1,
                     local11_12_m53f35ff18ff15815 + 1 + 9,
                     -3092272
                  );
                  arg0_m53f35ff18ff15815.drawString(
                     this.font,
                     local5_1_m53f35ff18ff15815.substring(local6_3_m53f35ff18ff15815, local13_14_m53f35ff18ff15815.endIndex()),
                     local9_10_m53f35ff18ff15815,
                     local11_12_m53f35ff18ff15815,
                     -2039584
                  );
               }
            } else {
               if (local14_15_m53f35ff18ff15815) {
                  local9_10_m53f35ff18ff15815 = arg0_m53f35ff18ff15815.drawString(
                        this.font,
                        local5_1_m53f35ff18ff15815.substring(local13_14_m53f35ff18ff15815.beginIndex(), local13_14_m53f35ff18ff15815.endIndex()),
                        this.getInnerLeft(),
                        local11_12_m53f35ff18ff15815,
                        -2039584
                     )
                     - 1;
               }

               local10_11_m53f35ff18ff15815 = local11_12_m53f35ff18ff15815;
            }

            local11_12_m53f35ff18ff15815 += 9;
         }

         if (local7_6_m53f35ff18ff15815
            && !local8_9_m53f35ff18ff15815
            && this.withinContentAreaTopBottom(local10_11_m53f35ff18ff15815, local10_11_m53f35ff18ff15815 + 9)) {
            arg0_m53f35ff18ff15815.drawString(this.font, "_", local9_10_m53f35ff18ff15815, local10_11_m53f35ff18ff15815, -3092272);
         }

         if (this.textField.hasSelection()) {
            MultilineTextField.StringView local12_22_m53f35ff18ff15815 = this.textField.getSelected();
            int local13_23_m53f35ff18ff15815 = this.getInnerLeft();
            local11_12_m53f35ff18ff15815 = this.getInnerTop();

            for (MultilineTextField.StringView local15_25_m53f35ff18ff15815 : this.textField.iterateLines()) {
               if (local12_22_m53f35ff18ff15815.beginIndex() > local15_25_m53f35ff18ff15815.endIndex()) {
                  local11_12_m53f35ff18ff15815 += 9;
               } else {
                  if (local15_25_m53f35ff18ff15815.beginIndex() > local12_22_m53f35ff18ff15815.endIndex()) {
                     break;
                  }

                  if (this.withinContentAreaTopBottom(local11_12_m53f35ff18ff15815, local11_12_m53f35ff18ff15815 + 9)) {
                     int local16_28_m53f35ff18ff15815 = this.font
                        .width(
                           local5_1_m53f35ff18ff15815.substring(
                              local15_25_m53f35ff18ff15815.beginIndex(),
                              Math.max(local12_22_m53f35ff18ff15815.beginIndex(), local15_25_m53f35ff18ff15815.beginIndex())
                           )
                        );
                     int local17_29_m53f35ff18ff15815;
                     if (local12_22_m53f35ff18ff15815.endIndex() > local15_25_m53f35ff18ff15815.endIndex()) {
                        local17_29_m53f35ff18ff15815 = this.width - this.innerPadding();
                     } else {
                        local17_29_m53f35ff18ff15815 = this.font
                           .width(local5_1_m53f35ff18ff15815.substring(local15_25_m53f35ff18ff15815.beginIndex(), local12_22_m53f35ff18ff15815.endIndex()));
                     }

                     this.renderHighlight(
                        arg0_m53f35ff18ff15815,
                        local13_23_m53f35ff18ff15815 + local16_28_m53f35ff18ff15815,
                        local11_12_m53f35ff18ff15815,
                        local13_23_m53f35ff18ff15815 + local17_29_m53f35ff18ff15815,
                        local11_12_m53f35ff18ff15815 + 9
                     );
                  }

                  local11_12_m53f35ff18ff15815 += 9;
               }
            }
         }
      }
   }

   @Override
   public void onClick(double arg0_m6de8df0a3b25a5c4, double arg1_m6de8df0a3b25a5c4) {
      this.textField.setSelecting(Screen.hasShiftDown());
      this.seekCursorScreen(arg0_m6de8df0a3b25a5c4, arg1_m6de8df0a3b25a5c4);
   }

   private void renderHighlight(
      GuiGraphics arg0_m8ae42c9f4aa3b98e, int arg1_m8ae42c9f4aa3b98e, int arg2_m8ae42c9f4aa3b98e, int arg3_m8ae42c9f4aa3b98e, int arg4_m8ae42c9f4aa3b98e
   ) {
      arg0_m8ae42c9f4aa3b98e.fill(
         RenderType.guiTextHighlight(), arg1_m8ae42c9f4aa3b98e, arg2_m8ae42c9f4aa3b98e, arg3_m8ae42c9f4aa3b98e, arg4_m8ae42c9f4aa3b98e, -16776961
      );
   }

   @Override
   protected void onDrag(double arg0_m2c072877feffbc52, double arg1_m2c072877feffbc52, double arg2_m2c072877feffbc52, double arg3_m2c072877feffbc52) {
      this.textField.setSelecting(true);
      this.seekCursorScreen(arg0_m2c072877feffbc52, arg1_m2c072877feffbc52);
      this.textField.setSelecting(Screen.hasShiftDown());
   }

   @Override
   public boolean charTyped(char arg0_mbc8963c4b5e5dbf1, int arg1_mbc8963c4b5e5dbf1) {
      if (this.visible && this.isFocused() && StringUtil.isAllowedChatCharacter(arg0_mbc8963c4b5e5dbf1)) {
         this.textField.insertText(Character.toString(arg0_mbc8963c4b5e5dbf1));
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected double scrollRate() {
      return 4.5;
   }

   private void seekCursorScreen(double arg0_m49a43ea94d137997, double arg1_m49a43ea94d137997) {
      double local5_1_m49a43ea94d137997 = arg0_m49a43ea94d137997 - this.getX() - this.innerPadding();
      double local7_2_m49a43ea94d137997 = arg1_m49a43ea94d137997 - this.getY() - this.innerPadding() + this.scrollAmount();
      this.textField.seekCursorToPoint(local5_1_m49a43ea94d137997, local7_2_m49a43ea94d137997);
   }

   public void setValueListener(Consumer<String> arg0_m0e33a10509853e1f) {
      this.textField.setValueListener(arg0_m0e33a10509853e1f);
   }

   @Override
   public int getInnerHeight() {
      return 9 * this.textField.getLineCount();
   }

   private void scrollToCursor() {
      double local1_1_m9639911d584c5af4 = this.scrollAmount();
      MultilineTextField.StringView local3_2_m9639911d584c5af4 = this.textField.getLineView((int)(local1_1_m9639911d584c5af4 / 9.0));
      if (this.textField.cursor() <= local3_2_m9639911d584c5af4.beginIndex()) {
         local1_1_m9639911d584c5af4 = this.textField.getLineAtCursor() * 9;
      } else {
         MultilineTextField.StringView local4_4_m9639911d584c5af4 = this.textField.getLineView((int)((local1_1_m9639911d584c5af4 + this.height) / 9.0) - 1);
         if (this.textField.cursor() > local4_4_m9639911d584c5af4.endIndex()) {
            local1_1_m9639911d584c5af4 = this.textField.getLineAtCursor() * 9 - this.height + 9 + this.totalInnerPadding();
         }
      }

      this.setScrollAmount(local1_1_m9639911d584c5af4);
   }

   @Override
   public void setFocused(boolean arg0_m83af82830504192d) {
      super.setFocused(arg0_m83af82830504192d);
      if (arg0_m83af82830504192d) {
         this.focusedTime = Util.getMillis();
      }
   }

   public MultiLineEditBox(
      Font arg0_m571929776622fe23,
      int arg1_m571929776622fe23,
      int arg2_m571929776622fe23,
      int arg3_m571929776622fe23,
      int arg4_m571929776622fe23,
      Component arg5_m571929776622fe23,
      Component arg6_m571929776622fe23
   ) {
      super(arg1_m571929776622fe23, arg2_m571929776622fe23, arg3_m571929776622fe23, arg4_m571929776622fe23, arg6_m571929776622fe23);
      this.font = arg0_m571929776622fe23;
      this.placeholder = arg5_m571929776622fe23;
      this.textField = new MultilineTextField(arg0_m571929776622fe23, arg3_m571929776622fe23 - this.totalInnerPadding());
      this.textField.setCursorListener(this::scrollToCursor);
   }

   @Override
   public boolean keyPressed(int arg0_m4470d8673daf81e9, int arg1_m4470d8673daf81e9, int arg2_m4470d8673daf81e9) {
      return this.textField.keyPressed(arg0_m4470d8673daf81e9);
   }

   @Override
   protected void renderDecorations(GuiGraphics arg0_mb4d37e31696a9885) {
      super.renderDecorations(arg0_mb4d37e31696a9885);
      if (this.textField.hasCharacterLimit()) {
         int local2_1_mb4d37e31696a9885 = this.textField.characterLimit();
         Component local3_2_mb4d37e31696a9885 = Component.translatable(
            "gui.multiLineEditBox.character_limit", this.textField.value().length(), local2_1_mb4d37e31696a9885
         );
         arg0_mb4d37e31696a9885.drawString(
            this.font,
            local3_2_mb4d37e31696a9885,
            this.getX() + this.width - this.font.width(local3_2_mb4d37e31696a9885),
            this.getY() + this.height + 4,
            10526880
         );
      }
   }

   public void setCharacterLimit(int arg0_m74a3ae0eb62ab5b4) {
      this.textField.setCharacterLimit(arg0_m74a3ae0eb62ab5b4);
   }

   public void setValue(String arg0_m728f413d870a9ab0) {
      this.textField.setValue(arg0_m728f413d870a9ab0);
   }
}

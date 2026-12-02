package net.minecraft.client.gui.screens.packs;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TransferableSelectionList extends ObjectSelectionList<TransferableSelectionList.PackEntry> {
   static final ResourceLocation SELECT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/select_highlighted");
   static final ResourceLocation SELECT_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/select");
   static final ResourceLocation UNSELECT_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/unselect_highlighted");
   static final ResourceLocation UNSELECT_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/unselect");
   static final ResourceLocation MOVE_UP_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_up_highlighted");
   static final ResourceLocation MOVE_UP_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_up");
   static final ResourceLocation MOVE_DOWN_HIGHLIGHTED_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_down_highlighted");
   static final ResourceLocation MOVE_DOWN_SPRITE = ResourceLocation.withDefaultNamespace("transferable_list/move_down");
   static final Component INCOMPATIBLE_TITLE = Component.translatable("pack.incompatible");
   static final Component INCOMPATIBLE_CONFIRM_TITLE = Component.translatable("pack.incompatible.confirm.title");
   private final Component title;
   final PackSelectionScreen screen;

   @Override
   public boolean keyPressed(int arg0_mdd351134a1f486d5, int arg1_mdd351134a1f486d5, int arg2_mdd351134a1f486d5) {
      if (this.getSelected() != null) {
         switch (arg0_mdd351134a1f486d5) {
            case 32:
            case 257:
               this.getSelected().keyboardSelection();
               return true;
            default:
               if (Screen.hasShiftDown()) {
                  switch (arg0_mdd351134a1f486d5) {
                     case 264:
                        this.getSelected().keyboardMoveDown();
                        return true;
                     case 265:
                        this.getSelected().keyboardMoveUp();
                        return true;
                  }
               }
         }
      }

      return super.keyPressed(arg0_mdd351134a1f486d5, arg1_mdd351134a1f486d5, arg2_mdd351134a1f486d5);
   }

   public TransferableSelectionList(
      Minecraft arg0_m0210a9ee78e680b3,
      PackSelectionScreen arg1_m0210a9ee78e680b3,
      int arg2_m0210a9ee78e680b3,
      int arg3_m0210a9ee78e680b3,
      Component arg4_m0210a9ee78e680b3
   ) {
      super(arg0_m0210a9ee78e680b3, arg2_m0210a9ee78e680b3, arg3_m0210a9ee78e680b3, 33, 36, 13);
      this.screen = arg1_m0210a9ee78e680b3;
      this.title = arg4_m0210a9ee78e680b3;
      this.centerListVertically = false;
   }

   @Override
   protected void renderHeader(GuiGraphics arg0_m276294df7758b25f, int arg1_m276294df7758b25f, int arg2_m276294df7758b25f) {
      Component local4_1_m276294df7758b25f = Component.empty().append(this.title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
      arg0_m276294df7758b25f.drawString(
         this.minecraft.font,
         local4_1_m276294df7758b25f,
         arg1_m276294df7758b25f + this.width / 2 - this.minecraft.font.width(local4_1_m276294df7758b25f) / 2,
         Math.min(this.getY() + 3, arg2_m276294df7758b25f),
         -1
      );
   }

   @Override
   public int getRowWidth() {
      return this.width;
   }

   @Override
   protected void renderSelection(
      GuiGraphics arg0_m3b4d6c47af8859ac,
      int arg1_m3b4d6c47af8859ac,
      int arg2_m3b4d6c47af8859ac,
      int arg3_m3b4d6c47af8859ac,
      int arg4_m3b4d6c47af8859ac,
      int arg5_m3b4d6c47af8859ac
   ) {
      if (this.scrollbarVisible()) {
         int local7_1_m3b4d6c47af8859ac = 2;
         int local8_2_m3b4d6c47af8859ac = this.getRowLeft() - 2;
         int local9_3_m3b4d6c47af8859ac = this.getRight() - 6 - 1;
         int local10_4_m3b4d6c47af8859ac = arg1_m3b4d6c47af8859ac - 2;
         int local11_5_m3b4d6c47af8859ac = arg1_m3b4d6c47af8859ac + arg3_m3b4d6c47af8859ac + 2;
         arg0_m3b4d6c47af8859ac.fill(
            local8_2_m3b4d6c47af8859ac, local10_4_m3b4d6c47af8859ac, local9_3_m3b4d6c47af8859ac, local11_5_m3b4d6c47af8859ac, arg4_m3b4d6c47af8859ac
         );
         arg0_m3b4d6c47af8859ac.fill(
            local8_2_m3b4d6c47af8859ac + 1,
            local10_4_m3b4d6c47af8859ac + 1,
            local9_3_m3b4d6c47af8859ac - 1,
            local11_5_m3b4d6c47af8859ac - 1,
            arg5_m3b4d6c47af8859ac
         );
      } else {
         super.renderSelection(
            arg0_m3b4d6c47af8859ac, arg1_m3b4d6c47af8859ac, arg2_m3b4d6c47af8859ac, arg3_m3b4d6c47af8859ac, arg4_m3b4d6c47af8859ac, arg5_m3b4d6c47af8859ac
         );
      }
   }

   @Override
   protected int scrollBarX() {
      return this.getRight() - 6;
   }

   @OnlyIn(Dist.CLIENT)
   public static class PackEntry extends ObjectSelectionList.Entry<TransferableSelectionList.PackEntry> {
      private static final int MAX_DESCRIPTION_WIDTH_PIXELS = 157;
      private static final int MAX_NAME_WIDTH_PIXELS = 157;
      private static final String TOO_LONG_NAME_SUFFIX = "...";
      private final TransferableSelectionList parent;
      protected final Minecraft minecraft;
      private final PackSelectionModel.Entry pack;
      private final FormattedCharSequence nameDisplayCache;
      private final MultiLineLabel descriptionDisplayCache;
      private final FormattedCharSequence incompatibleNameDisplayCache;
      private final MultiLineLabel incompatibleDescriptionDisplayCache;

      private boolean showHoverOverlay() {
         return !this.pack.isFixedPosition() || !this.pack.isRequired();
      }

      private static FormattedCharSequence cacheName(Minecraft arg0_me3a350ace0fd5894, Component arg1_me3a350ace0fd5894) {
         int local2_1_me3a350ace0fd5894 = arg0_me3a350ace0fd5894.font.width(arg1_me3a350ace0fd5894);
         if (local2_1_me3a350ace0fd5894 > 157) {
            FormattedText local3_2_me3a350ace0fd5894 = FormattedText.composite(
               arg0_me3a350ace0fd5894.font.substrByWidth(arg1_me3a350ace0fd5894, 157 - arg0_me3a350ace0fd5894.font.width("...")), FormattedText.of("...")
            );
            return Language.getInstance().getVisualOrder(local3_2_me3a350ace0fd5894);
         } else {
            return arg1_me3a350ace0fd5894.getVisualOrderText();
         }
      }

      public String getPackId() {
         return this.pack.getId();
      }

      public void keyboardSelection() {
         if (this.pack.canSelect() && this.handlePackSelection()) {
            this.parent.screen.updateFocus(this.parent);
         } else if (this.pack.canUnselect()) {
            this.pack.unselect();
            this.parent.screen.updateFocus(this.parent);
         }
      }

      public PackEntry(Minecraft arg0_m6b13f71f96200cb5, TransferableSelectionList arg1_m6b13f71f96200cb5, PackSelectionModel.Entry arg2_m6b13f71f96200cb5) {
         this.minecraft = arg0_m6b13f71f96200cb5;
         this.pack = arg2_m6b13f71f96200cb5;
         this.parent = arg1_m6b13f71f96200cb5;
         this.nameDisplayCache = cacheName(arg0_m6b13f71f96200cb5, arg2_m6b13f71f96200cb5.getTitle());
         this.descriptionDisplayCache = cacheDescription(arg0_m6b13f71f96200cb5, arg2_m6b13f71f96200cb5.getExtendedDescription());
         this.incompatibleNameDisplayCache = cacheName(arg0_m6b13f71f96200cb5, TransferableSelectionList.INCOMPATIBLE_TITLE);
         this.incompatibleDescriptionDisplayCache = cacheDescription(arg0_m6b13f71f96200cb5, arg2_m6b13f71f96200cb5.getCompatibility().getDescription());
      }

      @Override
      public boolean mouseClicked(double arg0_m63fd5289c800f718, double arg1_m63fd5289c800f718, int arg2_m63fd5289c800f718) {
         double local6_1_m63fd5289c800f718 = arg0_m63fd5289c800f718 - this.parent.getRowLeft();
         double local8_2_m63fd5289c800f718 = arg1_m63fd5289c800f718 - this.parent.getRowTop(this.parent.children().indexOf(this));
         if (this.showHoverOverlay() && local6_1_m63fd5289c800f718 <= 32.0) {
            this.parent.screen.clearSelected();
            if (this.pack.canSelect()) {
               this.handlePackSelection();
               return true;
            }

            if (local6_1_m63fd5289c800f718 < 16.0 && this.pack.canUnselect()) {
               this.pack.unselect();
               return true;
            }

            if (local6_1_m63fd5289c800f718 > 16.0 && local8_2_m63fd5289c800f718 < 16.0 && this.pack.canMoveUp()) {
               this.pack.moveUp();
               return true;
            }

            if (local6_1_m63fd5289c800f718 > 16.0 && local8_2_m63fd5289c800f718 > 16.0 && this.pack.canMoveDown()) {
               this.pack.moveDown();
               return true;
            }
         }

         return super.mouseClicked(arg0_m63fd5289c800f718, arg1_m63fd5289c800f718, arg2_m63fd5289c800f718);
      }

      @Override
      public Component getNarration() {
         return Component.translatable("narrator.select", this.pack.getTitle());
      }

      private boolean handlePackSelection() {
         if (this.pack.getCompatibility().isCompatible()) {
            this.pack.select();
            return true;
         } else {
            Component local1_2_m242e2d1951815a23 = this.pack.getCompatibility().getConfirmation();
            this.minecraft.setScreen(new ConfirmScreen(arg0_md4a60aa5afcb9654 -> {
               this.minecraft.setScreen(this.parent.screen);
               if (arg0_md4a60aa5afcb9654) {
                  this.pack.select();
               }
            }, TransferableSelectionList.INCOMPATIBLE_CONFIRM_TITLE, local1_2_m242e2d1951815a23));
            return false;
         }
      }

      void keyboardMoveDown() {
         if (this.pack.canMoveDown()) {
            this.pack.moveDown();
         }
      }

      private static MultiLineLabel cacheDescription(Minecraft arg0_m687d24e0aa709f7f, Component arg1_m687d24e0aa709f7f) {
         return MultiLineLabel.create(arg0_m687d24e0aa709f7f.font, 157, 2, arg1_m687d24e0aa709f7f);
      }

      void keyboardMoveUp() {
         if (this.pack.canMoveUp()) {
            this.pack.moveUp();
         }
      }

      @Override
      public void render(
         GuiGraphics arg0_m337ec013f31f13c1,
         int arg1_m337ec013f31f13c1,
         int arg2_m337ec013f31f13c1,
         int arg3_m337ec013f31f13c1,
         int arg4_m337ec013f31f13c1,
         int arg5_m337ec013f31f13c1,
         int arg6_m337ec013f31f13c1,
         int arg7_m337ec013f31f13c1,
         boolean arg8_m337ec013f31f13c1,
         float arg9_m337ec013f31f13c1
      ) {
         PackCompatibility local11_1_m337ec013f31f13c1 = this.pack.getCompatibility();
         if (!local11_1_m337ec013f31f13c1.isCompatible()) {
            int local12_4_m337ec013f31f13c1 = arg3_m337ec013f31f13c1 + arg4_m337ec013f31f13c1 - 3 - (this.parent.scrollbarVisible() ? 7 : 0);
            arg0_m337ec013f31f13c1.fill(
               arg3_m337ec013f31f13c1 - 1,
               arg2_m337ec013f31f13c1 - 1,
               local12_4_m337ec013f31f13c1,
               arg2_m337ec013f31f13c1 + arg5_m337ec013f31f13c1 + 1,
               -8978432
            );
         }

         arg0_m337ec013f31f13c1.blit(
            RenderType::guiTextured, this.pack.getIconTexture(), arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 0.0F, 0.0F, 32, 32, 32, 32
         );
         FormattedCharSequence local12_6_m337ec013f31f13c1 = this.nameDisplayCache;
         MultiLineLabel local13_7_m337ec013f31f13c1 = this.descriptionDisplayCache;
         if (this.showHoverOverlay()
            && (this.minecraft.options.touchscreen().get() || arg8_m337ec013f31f13c1 || this.parent.getSelected() == this && this.parent.isFocused())) {
            arg0_m337ec013f31f13c1.fill(arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, arg3_m337ec013f31f13c1 + 32, arg2_m337ec013f31f13c1 + 32, -1601138544);
            int local14_9_m337ec013f31f13c1 = arg6_m337ec013f31f13c1 - arg3_m337ec013f31f13c1;
            int local15_10_m337ec013f31f13c1 = arg7_m337ec013f31f13c1 - arg2_m337ec013f31f13c1;
            if (!this.pack.getCompatibility().isCompatible()) {
               local12_6_m337ec013f31f13c1 = this.incompatibleNameDisplayCache;
               local13_7_m337ec013f31f13c1 = this.incompatibleDescriptionDisplayCache;
            }

            if (this.pack.canSelect()) {
               if (local14_9_m337ec013f31f13c1 < 32) {
                  arg0_m337ec013f31f13c1.blitSprite(
                     RenderType::guiTextured, TransferableSelectionList.SELECT_HIGHLIGHTED_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                  );
               } else {
                  arg0_m337ec013f31f13c1.blitSprite(
                     RenderType::guiTextured, TransferableSelectionList.SELECT_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                  );
               }
            } else {
               if (this.pack.canUnselect()) {
                  if (local14_9_m337ec013f31f13c1 < 16) {
                     arg0_m337ec013f31f13c1.blitSprite(
                        RenderType::guiTextured, TransferableSelectionList.UNSELECT_HIGHLIGHTED_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                     );
                  } else {
                     arg0_m337ec013f31f13c1.blitSprite(
                        RenderType::guiTextured, TransferableSelectionList.UNSELECT_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                     );
                  }
               }

               if (this.pack.canMoveUp()) {
                  if (local14_9_m337ec013f31f13c1 < 32 && local14_9_m337ec013f31f13c1 > 16 && local15_10_m337ec013f31f13c1 < 16) {
                     arg0_m337ec013f31f13c1.blitSprite(
                        RenderType::guiTextured, TransferableSelectionList.MOVE_UP_HIGHLIGHTED_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                     );
                  } else {
                     arg0_m337ec013f31f13c1.blitSprite(
                        RenderType::guiTextured, TransferableSelectionList.MOVE_UP_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                     );
                  }
               }

               if (this.pack.canMoveDown()) {
                  if (local14_9_m337ec013f31f13c1 < 32 && local14_9_m337ec013f31f13c1 > 16 && local15_10_m337ec013f31f13c1 > 16) {
                     arg0_m337ec013f31f13c1.blitSprite(
                        RenderType::guiTextured, TransferableSelectionList.MOVE_DOWN_HIGHLIGHTED_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                     );
                  } else {
                     arg0_m337ec013f31f13c1.blitSprite(
                        RenderType::guiTextured, TransferableSelectionList.MOVE_DOWN_SPRITE, arg3_m337ec013f31f13c1, arg2_m337ec013f31f13c1, 32, 32
                     );
                  }
               }
            }
         }

         arg0_m337ec013f31f13c1.drawString(
            this.minecraft.font, local12_6_m337ec013f31f13c1, arg3_m337ec013f31f13c1 + 32 + 2, arg2_m337ec013f31f13c1 + 1, 16777215
         );
         local13_7_m337ec013f31f13c1.renderLeftAligned(arg0_m337ec013f31f13c1, arg3_m337ec013f31f13c1 + 32 + 2, arg2_m337ec013f31f13c1 + 12, 10, -8355712);
      }
   }
}

package net.minecraft.client.gui.screens.inventory.tooltip;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.math.Fraction;

@OnlyIn(Dist.CLIENT)
public class ClientBundleTooltip implements ClientTooltipComponent {
   private static final ResourceLocation PROGRESSBAR_BORDER_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/bundle_progressbar_border");
   private static final ResourceLocation PROGRESSBAR_FILL_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/bundle_progressbar_fill");
   private static final ResourceLocation PROGRESSBAR_FULL_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/bundle_progressbar_full");
   private static final ResourceLocation SLOT_HIGHLIGHT_BACK_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/slot_highlight_back");
   private static final ResourceLocation SLOT_HIGHLIGHT_FRONT_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/slot_highlight_front");
   private static final ResourceLocation SLOT_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("container/bundle/slot_background");
   private static final int SLOT_MARGIN = 4;
   private static final int SLOT_SIZE = 24;
   private static final int GRID_WIDTH = 96;
   private static final int PROGRESSBAR_HEIGHT = 13;
   private static final int PROGRESSBAR_WIDTH = 96;
   private static final int PROGRESSBAR_BORDER = 1;
   private static final int PROGRESSBAR_FILL_MAX = 94;
   private static final int PROGRESSBAR_MARGIN_Y = 4;
   private static final Component BUNDLE_FULL_TEXT = Component.translatable("item.minecraft.bundle.full");
   private static final Component BUNDLE_EMPTY_TEXT = Component.translatable("item.minecraft.bundle.empty");
   private static final Component BUNDLE_EMPTY_DESCRIPTION = Component.translatable("item.minecraft.bundle.empty.description");
   private final BundleContents contents;

   private int gridSizeY() {
      return Mth.positiveCeilDiv(this.slotCount(), 4);
   }

   private int getProgressBarFill() {
      return Mth.clamp(Mth.mulAndTruncate(this.contents.weight(), 94), 0, 94);
   }

   private void renderEmptyBundleTooltip(
      Font arg0_m1e8b53e4aea0a9c0,
      int arg1_m1e8b53e4aea0a9c0,
      int arg2_m1e8b53e4aea0a9c0,
      int arg3_m1e8b53e4aea0a9c0,
      int arg4_m1e8b53e4aea0a9c0,
      GuiGraphics arg5_m1e8b53e4aea0a9c0
   ) {
      drawEmptyBundleDescriptionText(
         arg1_m1e8b53e4aea0a9c0 + this.getContentXOffset(arg3_m1e8b53e4aea0a9c0), arg2_m1e8b53e4aea0a9c0, arg0_m1e8b53e4aea0a9c0, arg5_m1e8b53e4aea0a9c0
      );
      this.drawProgressbar(
         arg1_m1e8b53e4aea0a9c0 + this.getContentXOffset(arg3_m1e8b53e4aea0a9c0),
         arg2_m1e8b53e4aea0a9c0 + getEmptyBundleDescriptionTextHeight(arg0_m1e8b53e4aea0a9c0) + 4,
         arg0_m1e8b53e4aea0a9c0,
         arg5_m1e8b53e4aea0a9c0
      );
   }

   @Override
   public int getHeight(Font arg0_m50b54caa329d4b1f) {
      return this.contents.isEmpty() ? getEmptyBundleBackgroundHeight(arg0_m50b54caa329d4b1f) : this.backgroundHeight();
   }

   @Override
   public void renderImage(
      Font arg0_m98e59ec43c2e68e1,
      int arg1_m98e59ec43c2e68e1,
      int arg2_m98e59ec43c2e68e1,
      int arg3_m98e59ec43c2e68e1,
      int arg4_m98e59ec43c2e68e1,
      GuiGraphics arg5_m98e59ec43c2e68e1
   ) {
      if (this.contents.isEmpty()) {
         this.renderEmptyBundleTooltip(
            arg0_m98e59ec43c2e68e1, arg1_m98e59ec43c2e68e1, arg2_m98e59ec43c2e68e1, arg3_m98e59ec43c2e68e1, arg4_m98e59ec43c2e68e1, arg5_m98e59ec43c2e68e1
         );
      } else {
         this.renderBundleWithItemsTooltip(
            arg0_m98e59ec43c2e68e1, arg1_m98e59ec43c2e68e1, arg2_m98e59ec43c2e68e1, arg3_m98e59ec43c2e68e1, arg4_m98e59ec43c2e68e1, arg5_m98e59ec43c2e68e1
         );
      }
   }

   private static boolean shouldRenderItemSlot(List<ItemStack> arg0_mfc0b52177b814ba5, int arg1_mfc0b52177b814ba5) {
      return arg0_mfc0b52177b814ba5.size() >= arg1_mfc0b52177b814ba5;
   }

   private static void renderCount(
      int arg0_ma29dbe6a04b4d9bb, int arg1_ma29dbe6a04b4d9bb, int arg2_ma29dbe6a04b4d9bb, Font arg3_ma29dbe6a04b4d9bb, GuiGraphics arg4_ma29dbe6a04b4d9bb
   ) {
      arg4_ma29dbe6a04b4d9bb.drawCenteredString(
         arg3_ma29dbe6a04b4d9bb, "+" + arg2_ma29dbe6a04b4d9bb, arg0_ma29dbe6a04b4d9bb + 12, arg1_ma29dbe6a04b4d9bb + 10, 16777215
      );
   }

   private void renderSlot(
      int arg0_mab1cd0e5f8127177,
      int arg1_mab1cd0e5f8127177,
      int arg2_mab1cd0e5f8127177,
      List<ItemStack> arg3_mab1cd0e5f8127177,
      int arg4_mab1cd0e5f8127177,
      Font arg5_mab1cd0e5f8127177,
      GuiGraphics arg6_mab1cd0e5f8127177
   ) {
      int local8_1_mab1cd0e5f8127177 = arg3_mab1cd0e5f8127177.size() - arg0_mab1cd0e5f8127177;
      boolean local9_4_mab1cd0e5f8127177 = local8_1_mab1cd0e5f8127177 == this.contents.getSelectedItem();
      ItemStack local10_5_mab1cd0e5f8127177 = arg3_mab1cd0e5f8127177.get(local8_1_mab1cd0e5f8127177);
      if (local9_4_mab1cd0e5f8127177) {
         arg6_mab1cd0e5f8127177.blitSprite(RenderType::guiTextured, SLOT_HIGHLIGHT_BACK_SPRITE, arg1_mab1cd0e5f8127177, arg2_mab1cd0e5f8127177, 24, 24);
      } else {
         arg6_mab1cd0e5f8127177.blitSprite(RenderType::guiTextured, SLOT_BACKGROUND_SPRITE, arg1_mab1cd0e5f8127177, arg2_mab1cd0e5f8127177, 24, 24);
      }

      arg6_mab1cd0e5f8127177.renderItem(local10_5_mab1cd0e5f8127177, arg1_mab1cd0e5f8127177 + 4, arg2_mab1cd0e5f8127177 + 4, arg4_mab1cd0e5f8127177);
      arg6_mab1cd0e5f8127177.renderItemDecorations(arg5_mab1cd0e5f8127177, local10_5_mab1cd0e5f8127177, arg1_mab1cd0e5f8127177 + 4, arg2_mab1cd0e5f8127177 + 4);
      if (local9_4_mab1cd0e5f8127177) {
         arg6_mab1cd0e5f8127177.blitSprite(RenderType::guiTexturedOverlay, SLOT_HIGHLIGHT_FRONT_SPRITE, arg1_mab1cd0e5f8127177, arg2_mab1cd0e5f8127177, 24, 24);
      }
   }

   private List<ItemStack> getShownItems(int arg0_me9bf2981a080aa67) {
      int local2_1_me9bf2981a080aa67 = Math.min(this.contents.size(), arg0_me9bf2981a080aa67);
      return this.contents.itemCopyStream().toList().subList(0, local2_1_me9bf2981a080aa67);
   }

   private static boolean shouldRenderSurplusText(boolean arg0_m12869ca69216af91, int arg1_m12869ca69216af91, int arg2_m12869ca69216af91) {
      return arg0_m12869ca69216af91 && arg1_m12869ca69216af91 * arg2_m12869ca69216af91 == 1;
   }

   private static void drawEmptyBundleDescriptionText(
      int arg0_mbce72398eb6e41be, int arg1_mbce72398eb6e41be, Font arg2_mbce72398eb6e41be, GuiGraphics arg3_mbce72398eb6e41be
   ) {
      arg3_mbce72398eb6e41be.drawWordWrap(arg2_mbce72398eb6e41be, BUNDLE_EMPTY_DESCRIPTION, arg0_mbce72398eb6e41be, arg1_mbce72398eb6e41be, 96, 11184810);
   }

   private void drawSelectedItemTooltip(
      Font arg0_m948daf7488d57c65, GuiGraphics arg1_m948daf7488d57c65, int arg2_m948daf7488d57c65, int arg3_m948daf7488d57c65, int arg4_m948daf7488d57c65
   ) {
      if (this.contents.hasSelectedItem()) {
         ItemStack local6_1_m948daf7488d57c65 = this.contents.getItemUnsafe(this.contents.getSelectedItem());
         Component local7_2_m948daf7488d57c65 = local6_1_m948daf7488d57c65.getStyledHoverName();
         int local8_3_m948daf7488d57c65 = arg0_m948daf7488d57c65.width(local7_2_m948daf7488d57c65.getVisualOrderText());
         int local9_4_m948daf7488d57c65 = arg2_m948daf7488d57c65 + arg4_m948daf7488d57c65 / 2 - 12;
         arg1_m948daf7488d57c65.renderTooltip(
            arg0_m948daf7488d57c65,
            local7_2_m948daf7488d57c65,
            local9_4_m948daf7488d57c65 - local8_3_m948daf7488d57c65 / 2,
            arg3_m948daf7488d57c65 - 15,
            local6_1_m948daf7488d57c65.get(DataComponents.TOOLTIP_STYLE)
         );
      }
   }

   @Nullable
   private Component getProgressBarFillText() {
      if (this.contents.isEmpty()) {
         return BUNDLE_EMPTY_TEXT;
      } else {
         return this.contents.weight().compareTo(Fraction.ONE) >= 0 ? BUNDLE_FULL_TEXT : null;
      }
   }

   private void renderBundleWithItemsTooltip(
      Font arg0_m938c1fd364c4d0de,
      int arg1_m938c1fd364c4d0de,
      int arg2_m938c1fd364c4d0de,
      int arg3_m938c1fd364c4d0de,
      int arg4_m938c1fd364c4d0de,
      GuiGraphics arg5_m938c1fd364c4d0de
   ) {
      boolean local7_3_m938c1fd364c4d0de = this.contents.size() > 12;
      List<ItemStack> local8_4_m938c1fd364c4d0de = this.getShownItems(this.contents.getNumberOfItemsToShow());
      int local9_5_m938c1fd364c4d0de = arg1_m938c1fd364c4d0de + this.getContentXOffset(arg3_m938c1fd364c4d0de) + 96;
      int local10_6_m938c1fd364c4d0de = arg2_m938c1fd364c4d0de + this.gridSizeY() * 24;
      int local11_7_m938c1fd364c4d0de = 1;

      for (int local12_8_m938c1fd364c4d0de = 1; local12_8_m938c1fd364c4d0de <= this.gridSizeY(); local12_8_m938c1fd364c4d0de++) {
         for (int local13_9_m938c1fd364c4d0de = 1; local13_9_m938c1fd364c4d0de <= 4; local13_9_m938c1fd364c4d0de++) {
            int local14_10_m938c1fd364c4d0de = local9_5_m938c1fd364c4d0de - local13_9_m938c1fd364c4d0de * 24;
            int local15_11_m938c1fd364c4d0de = local10_6_m938c1fd364c4d0de - local12_8_m938c1fd364c4d0de * 24;
            if (shouldRenderSurplusText(local7_3_m938c1fd364c4d0de, local13_9_m938c1fd364c4d0de, local12_8_m938c1fd364c4d0de)) {
               renderCount(
                  local14_10_m938c1fd364c4d0de,
                  local15_11_m938c1fd364c4d0de,
                  this.getAmountOfHiddenItems(local8_4_m938c1fd364c4d0de),
                  arg0_m938c1fd364c4d0de,
                  arg5_m938c1fd364c4d0de
               );
            } else if (shouldRenderItemSlot(local8_4_m938c1fd364c4d0de, local11_7_m938c1fd364c4d0de)) {
               this.renderSlot(
                  local11_7_m938c1fd364c4d0de,
                  local14_10_m938c1fd364c4d0de,
                  local15_11_m938c1fd364c4d0de,
                  local8_4_m938c1fd364c4d0de,
                  local11_7_m938c1fd364c4d0de,
                  arg0_m938c1fd364c4d0de,
                  arg5_m938c1fd364c4d0de
               );
               local11_7_m938c1fd364c4d0de++;
            }
         }
      }

      this.drawSelectedItemTooltip(arg0_m938c1fd364c4d0de, arg5_m938c1fd364c4d0de, arg1_m938c1fd364c4d0de, arg2_m938c1fd364c4d0de, arg3_m938c1fd364c4d0de);
      this.drawProgressbar(
         arg1_m938c1fd364c4d0de + this.getContentXOffset(arg3_m938c1fd364c4d0de),
         arg2_m938c1fd364c4d0de + this.itemGridHeight() + 4,
         arg0_m938c1fd364c4d0de,
         arg5_m938c1fd364c4d0de
      );
   }

   private int getContentXOffset(int arg0_m4dbd839a1b7649a1) {
      return (arg0_m4dbd839a1b7649a1 - 96) / 2;
   }

   private void drawProgressbar(int arg0_m7a0f6cd2bf833136, int arg1_m7a0f6cd2bf833136, Font arg2_m7a0f6cd2bf833136, GuiGraphics arg3_m7a0f6cd2bf833136) {
      arg3_m7a0f6cd2bf833136.blitSprite(
         RenderType::guiTextured, this.getProgressBarTexture(), arg0_m7a0f6cd2bf833136 + 1, arg1_m7a0f6cd2bf833136, this.getProgressBarFill(), 13
      );
      arg3_m7a0f6cd2bf833136.blitSprite(RenderType::guiTextured, PROGRESSBAR_BORDER_SPRITE, arg0_m7a0f6cd2bf833136, arg1_m7a0f6cd2bf833136, 96, 13);
      Component local5_1_m7a0f6cd2bf833136 = this.getProgressBarFillText();
      if (local5_1_m7a0f6cd2bf833136 != null) {
         arg3_m7a0f6cd2bf833136.drawCenteredString(
            arg2_m7a0f6cd2bf833136, local5_1_m7a0f6cd2bf833136, arg0_m7a0f6cd2bf833136 + 48, arg1_m7a0f6cd2bf833136 + 3, 16777215
         );
      }
   }

   private ResourceLocation getProgressBarTexture() {
      return this.contents.weight().compareTo(Fraction.ONE) >= 0 ? PROGRESSBAR_FULL_SPRITE : PROGRESSBAR_FILL_SPRITE;
   }

   private int getAmountOfHiddenItems(List<ItemStack> arg0_m7714cb88334717fa) {
      return this.contents.itemCopyStream().skip(arg0_m7714cb88334717fa.size()).mapToInt(ItemStack::getCount).sum();
   }

   public ClientBundleTooltip(BundleContents arg0_m39f596df55d09c08) {
      this.contents = arg0_m39f596df55d09c08;
   }

   private int itemGridHeight() {
      return this.gridSizeY() * 24;
   }

   @Override
   public boolean showTooltipWithItemInHand() {
      return true;
   }

   private static int getEmptyBundleDescriptionTextHeight(Font arg0_mb501b47d73fef14b) {
      return arg0_mb501b47d73fef14b.split(BUNDLE_EMPTY_DESCRIPTION, 96).size() * 9;
   }

   private static int getEmptyBundleBackgroundHeight(Font arg0_mac13ec88dc0727b3) {
      return getEmptyBundleDescriptionTextHeight(arg0_mac13ec88dc0727b3) + 13 + 8;
   }

   private int slotCount() {
      return Math.min(12, this.contents.size());
   }

   @Override
   public int getWidth(Font arg0_ma8c3751992eda7d5) {
      return 96;
   }

   private int backgroundHeight() {
      return this.itemGridHeight() + 13 + 8;
   }
}

package net.minecraft.client.gui.screens.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MerchantScreen extends AbstractContainerScreen<MerchantMenu> {
   private static final ResourceLocation OUT_OF_STOCK_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/out_of_stock");
   private static final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace(
      "container/villager/experience_bar_background"
   );
   private static final ResourceLocation EXPERIENCE_BAR_CURRENT_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/experience_bar_current");
   private static final ResourceLocation EXPERIENCE_BAR_RESULT_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/experience_bar_result");
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/scroller_disabled");
   private static final ResourceLocation TRADE_ARROW_OUT_OF_STOCK_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/trade_arrow_out_of_stock");
   private static final ResourceLocation TRADE_ARROW_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/trade_arrow");
   private static final ResourceLocation DISCOUNT_STRIKETHRUOGH_SPRITE = ResourceLocation.withDefaultNamespace("container/villager/discount_strikethrough");
   private static final ResourceLocation VILLAGER_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/villager.png");
   private static final int TEXTURE_WIDTH = 512;
   private static final int TEXTURE_HEIGHT = 256;
   private static final int MERCHANT_MENU_PART_X = 99;
   private static final int PROGRESS_BAR_X = 136;
   private static final int PROGRESS_BAR_Y = 16;
   private static final int SELL_ITEM_1_X = 5;
   private static final int SELL_ITEM_2_X = 35;
   private static final int BUY_ITEM_X = 68;
   private static final int LABEL_Y = 6;
   private static final int NUMBER_OF_OFFER_BUTTONS = 7;
   private static final int TRADE_BUTTON_X = 5;
   private static final int TRADE_BUTTON_HEIGHT = 20;
   private static final int TRADE_BUTTON_WIDTH = 88;
   private static final int SCROLLER_HEIGHT = 27;
   private static final int SCROLLER_WIDTH = 6;
   private static final int SCROLL_BAR_HEIGHT = 139;
   private static final int SCROLL_BAR_TOP_POS_Y = 18;
   private static final int SCROLL_BAR_START_X = 94;
   private static final Component TRADES_LABEL = Component.translatable("merchant.trades");
   private static final Component DEPRECATED_TOOLTIP = Component.translatable("merchant.deprecated");
   private int shopItem;
   private final MerchantScreen.TradeOfferButton[] tradeOfferButtons = new MerchantScreen.TradeOfferButton[7];
   int scrollOff;
   private boolean isDragging;

   @Override
   public boolean mouseDragged(
      double arg0_m58c19d6c4dca1b50, double arg1_m58c19d6c4dca1b50, int arg2_m58c19d6c4dca1b50, double arg3_m58c19d6c4dca1b50, double arg4_m58c19d6c4dca1b50
   ) {
      int local10_1_m58c19d6c4dca1b50 = this.menu.getOffers().size();
      if (this.isDragging) {
         int local11_2_m58c19d6c4dca1b50 = this.topPos + 18;
         int local12_3_m58c19d6c4dca1b50 = local11_2_m58c19d6c4dca1b50 + 139;
         int local13_4_m58c19d6c4dca1b50 = local10_1_m58c19d6c4dca1b50 - 7;
         float local14_5_m58c19d6c4dca1b50 = ((float)arg1_m58c19d6c4dca1b50 - local11_2_m58c19d6c4dca1b50 - 13.5F)
            / (local12_3_m58c19d6c4dca1b50 - local11_2_m58c19d6c4dca1b50 - 27.0F);
         local14_5_m58c19d6c4dca1b50 = local14_5_m58c19d6c4dca1b50 * local13_4_m58c19d6c4dca1b50 + 0.5F;
         this.scrollOff = Mth.clamp((int)local14_5_m58c19d6c4dca1b50, 0, local13_4_m58c19d6c4dca1b50);
         return true;
      } else {
         return super.mouseDragged(arg0_m58c19d6c4dca1b50, arg1_m58c19d6c4dca1b50, arg2_m58c19d6c4dca1b50, arg3_m58c19d6c4dca1b50, arg4_m58c19d6c4dca1b50);
      }
   }

   private void renderButtonArrows(
      GuiGraphics arg0_m651d490816f962a3, MerchantOffer arg1_m651d490816f962a3, int arg2_m651d490816f962a3, int arg3_m651d490816f962a3
   ) {
      if (arg1_m651d490816f962a3.isOutOfStock()) {
         arg0_m651d490816f962a3.blitSprite(
            RenderType::guiTextured, TRADE_ARROW_OUT_OF_STOCK_SPRITE, arg2_m651d490816f962a3 + 5 + 35 + 20, arg3_m651d490816f962a3 + 3, 10, 9
         );
      } else {
         arg0_m651d490816f962a3.blitSprite(RenderType::guiTextured, TRADE_ARROW_SPRITE, arg2_m651d490816f962a3 + 5 + 35 + 20, arg3_m651d490816f962a3 + 3, 10, 9);
      }
   }

   @Override
   public void render(GuiGraphics arg0_mce73fe00caf79a33, int arg1_mce73fe00caf79a33, int arg2_mce73fe00caf79a33, float arg3_mce73fe00caf79a33) {
      super.render(arg0_mce73fe00caf79a33, arg1_mce73fe00caf79a33, arg2_mce73fe00caf79a33, arg3_mce73fe00caf79a33);
      MerchantOffers local5_1_mce73fe00caf79a33 = this.menu.getOffers();
      if (!local5_1_mce73fe00caf79a33.isEmpty()) {
         int local6_2_mce73fe00caf79a33 = (this.width - this.imageWidth) / 2;
         int local7_3_mce73fe00caf79a33 = (this.height - this.imageHeight) / 2;
         int local8_4_mce73fe00caf79a33 = local7_3_mce73fe00caf79a33 + 16 + 1;
         int local9_5_mce73fe00caf79a33 = local6_2_mce73fe00caf79a33 + 5 + 5;
         this.renderScroller(arg0_mce73fe00caf79a33, local6_2_mce73fe00caf79a33, local7_3_mce73fe00caf79a33, local5_1_mce73fe00caf79a33);
         int local10_6_mce73fe00caf79a33 = 0;

         for (MerchantOffer local12_8_mce73fe00caf79a33 : local5_1_mce73fe00caf79a33) {
            if (!this.canScroll(local5_1_mce73fe00caf79a33.size())
               || local10_6_mce73fe00caf79a33 >= this.scrollOff && local10_6_mce73fe00caf79a33 < 7 + this.scrollOff) {
               ItemStack local13_10_mce73fe00caf79a33 = local12_8_mce73fe00caf79a33.getBaseCostA();
               ItemStack local14_11_mce73fe00caf79a33 = local12_8_mce73fe00caf79a33.getCostA();
               ItemStack local15_12_mce73fe00caf79a33 = local12_8_mce73fe00caf79a33.getCostB();
               ItemStack local16_13_mce73fe00caf79a33 = local12_8_mce73fe00caf79a33.getResult();
               arg0_mce73fe00caf79a33.pose().pushPose();
               arg0_mce73fe00caf79a33.pose().translate(0.0F, 0.0F, 100.0F);
               int local17_14_mce73fe00caf79a33 = local8_4_mce73fe00caf79a33 + 2;
               this.renderAndDecorateCostA(
                  arg0_mce73fe00caf79a33, local14_11_mce73fe00caf79a33, local13_10_mce73fe00caf79a33, local9_5_mce73fe00caf79a33, local17_14_mce73fe00caf79a33
               );
               if (!local15_12_mce73fe00caf79a33.isEmpty()) {
                  arg0_mce73fe00caf79a33.renderFakeItem(local15_12_mce73fe00caf79a33, local6_2_mce73fe00caf79a33 + 5 + 35, local17_14_mce73fe00caf79a33);
                  arg0_mce73fe00caf79a33.renderItemDecorations(
                     this.font, local15_12_mce73fe00caf79a33, local6_2_mce73fe00caf79a33 + 5 + 35, local17_14_mce73fe00caf79a33
                  );
               }

               this.renderButtonArrows(arg0_mce73fe00caf79a33, local12_8_mce73fe00caf79a33, local6_2_mce73fe00caf79a33, local17_14_mce73fe00caf79a33);
               arg0_mce73fe00caf79a33.renderFakeItem(local16_13_mce73fe00caf79a33, local6_2_mce73fe00caf79a33 + 5 + 68, local17_14_mce73fe00caf79a33);
               arg0_mce73fe00caf79a33.renderItemDecorations(
                  this.font, local16_13_mce73fe00caf79a33, local6_2_mce73fe00caf79a33 + 5 + 68, local17_14_mce73fe00caf79a33
               );
               arg0_mce73fe00caf79a33.pose().popPose();
               local8_4_mce73fe00caf79a33 += 20;
               local10_6_mce73fe00caf79a33++;
            } else {
               local10_6_mce73fe00caf79a33++;
            }
         }

         int local11_20_mce73fe00caf79a33 = this.shopItem;
         MerchantOffer local12_21_mce73fe00caf79a33 = local5_1_mce73fe00caf79a33.get(local11_20_mce73fe00caf79a33);
         if (this.menu.showProgressBar()) {
            this.renderProgressBar(arg0_mce73fe00caf79a33, local6_2_mce73fe00caf79a33, local7_3_mce73fe00caf79a33, local12_21_mce73fe00caf79a33);
         }

         if (local12_21_mce73fe00caf79a33.isOutOfStock()
            && this.isHovering(186, 35, 22, 21, arg1_mce73fe00caf79a33, arg2_mce73fe00caf79a33)
            && this.menu.canRestock()) {
            arg0_mce73fe00caf79a33.renderTooltip(this.font, DEPRECATED_TOOLTIP, arg1_mce73fe00caf79a33, arg2_mce73fe00caf79a33);
         }

         for (MerchantScreen.TradeOfferButton local16_25_mce73fe00caf79a33 : this.tradeOfferButtons) {
            if (local16_25_mce73fe00caf79a33.isHoveredOrFocused()) {
               local16_25_mce73fe00caf79a33.renderToolTip(arg0_mce73fe00caf79a33, arg1_mce73fe00caf79a33, arg2_mce73fe00caf79a33);
            }

            local16_25_mce73fe00caf79a33.visible = local16_25_mce73fe00caf79a33.index < this.menu.getOffers().size();
         }
      }

      this.renderTooltip(arg0_mce73fe00caf79a33, arg1_mce73fe00caf79a33, arg2_mce73fe00caf79a33);
   }

   private void postButtonClick() {
      this.menu.setSelectionHint(this.shopItem);
      this.menu.tryMoveItems(this.shopItem);
      this.minecraft.getConnection().send(new ServerboundSelectTradePacket(this.shopItem));
   }

   private void renderProgressBar(
      GuiGraphics arg0_md0ef9ca7834067ab, int arg1_md0ef9ca7834067ab, int arg2_md0ef9ca7834067ab, MerchantOffer arg3_md0ef9ca7834067ab
   ) {
      int local5_1_md0ef9ca7834067ab = this.menu.getTraderLevel();
      int local6_2_md0ef9ca7834067ab = this.menu.getTraderXp();
      if (local5_1_md0ef9ca7834067ab < 5) {
         arg0_md0ef9ca7834067ab.blitSprite(
            RenderType::guiTextured, EXPERIENCE_BAR_BACKGROUND_SPRITE, arg1_md0ef9ca7834067ab + 136, arg2_md0ef9ca7834067ab + 16, 102, 5
         );
         int local7_3_md0ef9ca7834067ab = VillagerData.getMinXpPerLevel(local5_1_md0ef9ca7834067ab);
         if (local6_2_md0ef9ca7834067ab >= local7_3_md0ef9ca7834067ab && VillagerData.canLevelUp(local5_1_md0ef9ca7834067ab)) {
            int local8_4_md0ef9ca7834067ab = 102;
            float local9_5_md0ef9ca7834067ab = 102.0F / (VillagerData.getMaxXpPerLevel(local5_1_md0ef9ca7834067ab) - local7_3_md0ef9ca7834067ab);
            int local10_6_md0ef9ca7834067ab = Math.min(Mth.floor(local9_5_md0ef9ca7834067ab * (local6_2_md0ef9ca7834067ab - local7_3_md0ef9ca7834067ab)), 102);
            arg0_md0ef9ca7834067ab.blitSprite(
               RenderType::guiTextured,
               EXPERIENCE_BAR_CURRENT_SPRITE,
               102,
               5,
               0,
               0,
               arg1_md0ef9ca7834067ab + 136,
               arg2_md0ef9ca7834067ab + 16,
               local10_6_md0ef9ca7834067ab,
               5
            );
            int local11_7_md0ef9ca7834067ab = this.menu.getFutureTraderXp();
            if (local11_7_md0ef9ca7834067ab > 0) {
               int local12_8_md0ef9ca7834067ab = Math.min(
                  Mth.floor(local11_7_md0ef9ca7834067ab * local9_5_md0ef9ca7834067ab), 102 - local10_6_md0ef9ca7834067ab
               );
               arg0_md0ef9ca7834067ab.blitSprite(
                  RenderType::guiTextured,
                  EXPERIENCE_BAR_RESULT_SPRITE,
                  102,
                  5,
                  local10_6_md0ef9ca7834067ab,
                  0,
                  arg1_md0ef9ca7834067ab + 136 + local10_6_md0ef9ca7834067ab,
                  arg2_md0ef9ca7834067ab + 16,
                  local12_8_md0ef9ca7834067ab,
                  5
               );
            }
         }
      }
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m8b1a45fd5183228a, float arg1_m8b1a45fd5183228a, int arg2_m8b1a45fd5183228a, int arg3_m8b1a45fd5183228a) {
      int local5_1_m8b1a45fd5183228a = (this.width - this.imageWidth) / 2;
      int local6_2_m8b1a45fd5183228a = (this.height - this.imageHeight) / 2;
      arg0_m8b1a45fd5183228a.blit(
         RenderType::guiTextured,
         VILLAGER_LOCATION,
         local5_1_m8b1a45fd5183228a,
         local6_2_m8b1a45fd5183228a,
         0.0F,
         0.0F,
         this.imageWidth,
         this.imageHeight,
         512,
         256
      );
      MerchantOffers local7_3_m8b1a45fd5183228a = this.menu.getOffers();
      if (!local7_3_m8b1a45fd5183228a.isEmpty()) {
         int local8_4_m8b1a45fd5183228a = this.shopItem;
         if (local8_4_m8b1a45fd5183228a < 0 || local8_4_m8b1a45fd5183228a >= local7_3_m8b1a45fd5183228a.size()) {
            return;
         }

         MerchantOffer local9_7_m8b1a45fd5183228a = local7_3_m8b1a45fd5183228a.get(local8_4_m8b1a45fd5183228a);
         if (local9_7_m8b1a45fd5183228a.isOutOfStock()) {
            arg0_m8b1a45fd5183228a.blitSprite(RenderType::guiTextured, OUT_OF_STOCK_SPRITE, this.leftPos + 83 + 99, this.topPos + 35, 28, 21);
         }
      }
   }

   private void renderAndDecorateCostA(
      GuiGraphics arg0_m0366cd7ff5e42d90,
      ItemStack arg1_m0366cd7ff5e42d90,
      ItemStack arg2_m0366cd7ff5e42d90,
      int arg3_m0366cd7ff5e42d90,
      int arg4_m0366cd7ff5e42d90
   ) {
      arg0_m0366cd7ff5e42d90.renderFakeItem(arg1_m0366cd7ff5e42d90, arg3_m0366cd7ff5e42d90, arg4_m0366cd7ff5e42d90);
      if (arg2_m0366cd7ff5e42d90.getCount() == arg1_m0366cd7ff5e42d90.getCount()) {
         arg0_m0366cd7ff5e42d90.renderItemDecorations(this.font, arg1_m0366cd7ff5e42d90, arg3_m0366cd7ff5e42d90, arg4_m0366cd7ff5e42d90);
      } else {
         arg0_m0366cd7ff5e42d90.renderItemDecorations(
            this.font, arg2_m0366cd7ff5e42d90, arg3_m0366cd7ff5e42d90, arg4_m0366cd7ff5e42d90, arg2_m0366cd7ff5e42d90.getCount() == 1 ? "1" : null
         );
         arg0_m0366cd7ff5e42d90.renderItemDecorations(
            this.font, arg1_m0366cd7ff5e42d90, arg3_m0366cd7ff5e42d90 + 14, arg4_m0366cd7ff5e42d90, arg1_m0366cd7ff5e42d90.getCount() == 1 ? "1" : null
         );
         arg0_m0366cd7ff5e42d90.pose().pushPose();
         arg0_m0366cd7ff5e42d90.pose().translate(0.0F, 0.0F, 300.0F);
         arg0_m0366cd7ff5e42d90.blitSprite(
            RenderType::guiTextured, DISCOUNT_STRIKETHRUOGH_SPRITE, arg3_m0366cd7ff5e42d90 + 7, arg4_m0366cd7ff5e42d90 + 12, 9, 2
         );
         arg0_m0366cd7ff5e42d90.pose().popPose();
      }
   }

   @Override
   public boolean mouseClicked(double arg0_md296007f81c31c06, double arg1_md296007f81c31c06, int arg2_md296007f81c31c06) {
      this.isDragging = false;
      int local6_1_md296007f81c31c06 = (this.width - this.imageWidth) / 2;
      int local7_2_md296007f81c31c06 = (this.height - this.imageHeight) / 2;
      if (this.canScroll(this.menu.getOffers().size())
         && arg0_md296007f81c31c06 > local6_1_md296007f81c31c06 + 94
         && arg0_md296007f81c31c06 < local6_1_md296007f81c31c06 + 94 + 6
         && arg1_md296007f81c31c06 > local7_2_md296007f81c31c06 + 18
         && arg1_md296007f81c31c06 <= local7_2_md296007f81c31c06 + 18 + 139 + 1) {
         this.isDragging = true;
      }

      return super.mouseClicked(arg0_md296007f81c31c06, arg1_md296007f81c31c06, arg2_md296007f81c31c06);
   }

   @Override
   protected void init() {
      super.init();
      int local1_1_m1a159e14bccb75d3 = (this.width - this.imageWidth) / 2;
      int local2_2_m1a159e14bccb75d3 = (this.height - this.imageHeight) / 2;
      int local3_3_m1a159e14bccb75d3 = local2_2_m1a159e14bccb75d3 + 16 + 2;

      for (int local4_4_m1a159e14bccb75d3 = 0; local4_4_m1a159e14bccb75d3 < 7; local4_4_m1a159e14bccb75d3++) {
         this.tradeOfferButtons[local4_4_m1a159e14bccb75d3] = this.addRenderableWidget(
            new MerchantScreen.TradeOfferButton(
               local1_1_m1a159e14bccb75d3 + 5, local3_3_m1a159e14bccb75d3, local4_4_m1a159e14bccb75d3, arg0_mb3ec0cf7111b0fcc -> {
                  if (arg0_mb3ec0cf7111b0fcc instanceof MerchantScreen.TradeOfferButton) {
                     this.shopItem = ((MerchantScreen.TradeOfferButton)arg0_mb3ec0cf7111b0fcc).getIndex() + this.scrollOff;
                     this.postButtonClick();
                  }
               }
            )
         );
         local3_3_m1a159e14bccb75d3 += 20;
      }
   }

   public MerchantScreen(MerchantMenu arg0_mbc4c298711b062cb, Inventory arg1_mbc4c298711b062cb, Component arg2_mbc4c298711b062cb) {
      super(arg0_mbc4c298711b062cb, arg1_mbc4c298711b062cb, arg2_mbc4c298711b062cb);
      this.imageWidth = 276;
      this.inventoryLabelX = 107;
   }

   private void renderScroller(
      GuiGraphics arg0_m24f19d7f2f51f5f1, int arg1_m24f19d7f2f51f5f1, int arg2_m24f19d7f2f51f5f1, MerchantOffers arg3_m24f19d7f2f51f5f1
   ) {
      int local5_1_m24f19d7f2f51f5f1 = arg3_m24f19d7f2f51f5f1.size() + 1 - 7;
      if (local5_1_m24f19d7f2f51f5f1 > 1) {
         int local6_2_m24f19d7f2f51f5f1 = 139 - (27 + (local5_1_m24f19d7f2f51f5f1 - 1) * 139 / local5_1_m24f19d7f2f51f5f1);
         int local7_3_m24f19d7f2f51f5f1 = 1 + local6_2_m24f19d7f2f51f5f1 / local5_1_m24f19d7f2f51f5f1 + 139 / local5_1_m24f19d7f2f51f5f1;
         int local8_4_m24f19d7f2f51f5f1 = 113;
         int local9_5_m24f19d7f2f51f5f1 = Math.min(113, this.scrollOff * local7_3_m24f19d7f2f51f5f1);
         if (this.scrollOff == local5_1_m24f19d7f2f51f5f1 - 1) {
            local9_5_m24f19d7f2f51f5f1 = 113;
         }

         arg0_m24f19d7f2f51f5f1.blitSprite(
            RenderType::guiTextured, SCROLLER_SPRITE, arg1_m24f19d7f2f51f5f1 + 94, arg2_m24f19d7f2f51f5f1 + 18 + local9_5_m24f19d7f2f51f5f1, 6, 27
         );
      } else {
         arg0_m24f19d7f2f51f5f1.blitSprite(RenderType::guiTextured, SCROLLER_DISABLED_SPRITE, arg1_m24f19d7f2f51f5f1 + 94, arg2_m24f19d7f2f51f5f1 + 18, 6, 27);
      }
   }

   @Override
   protected void renderLabels(GuiGraphics arg0_me5e3f2f16e4c4e88, int arg1_me5e3f2f16e4c4e88, int arg2_me5e3f2f16e4c4e88) {
      int local4_1_me5e3f2f16e4c4e88 = this.menu.getTraderLevel();
      if (local4_1_me5e3f2f16e4c4e88 > 0 && local4_1_me5e3f2f16e4c4e88 <= 5 && this.menu.showProgressBar()) {
         Component local5_2_me5e3f2f16e4c4e88 = Component.translatable(
            "merchant.title", this.title, Component.translatable("merchant.level." + local4_1_me5e3f2f16e4c4e88)
         );
         int local6_3_me5e3f2f16e4c4e88 = this.font.width(local5_2_me5e3f2f16e4c4e88);
         int local7_4_me5e3f2f16e4c4e88 = 49 + this.imageWidth / 2 - local6_3_me5e3f2f16e4c4e88 / 2;
         arg0_me5e3f2f16e4c4e88.drawString(this.font, local5_2_me5e3f2f16e4c4e88, local7_4_me5e3f2f16e4c4e88, 6, 4210752, false);
      } else {
         arg0_me5e3f2f16e4c4e88.drawString(this.font, this.title, 49 + this.imageWidth / 2 - this.font.width(this.title) / 2, 6, 4210752, false);
      }

      arg0_me5e3f2f16e4c4e88.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
      int local5_8_me5e3f2f16e4c4e88 = this.font.width(TRADES_LABEL);
      arg0_me5e3f2f16e4c4e88.drawString(this.font, TRADES_LABEL, 5 - local5_8_me5e3f2f16e4c4e88 / 2 + 48, 6, 4210752, false);
   }

   @Override
   public boolean mouseScrolled(double arg0_m676fbf08b2291508, double arg1_m676fbf08b2291508, double arg2_m676fbf08b2291508, double arg3_m676fbf08b2291508) {
      if (super.mouseScrolled(arg0_m676fbf08b2291508, arg1_m676fbf08b2291508, arg2_m676fbf08b2291508, arg3_m676fbf08b2291508)) {
         return true;
      }

      int local9_2_m676fbf08b2291508 = this.menu.getOffers().size();
      if (this.canScroll(local9_2_m676fbf08b2291508)) {
         int local10_3_m676fbf08b2291508 = local9_2_m676fbf08b2291508 - 7;
         this.scrollOff = Mth.clamp((int)(this.scrollOff - arg3_m676fbf08b2291508), 0, local10_3_m676fbf08b2291508);
      }

      return true;
   }

   private boolean canScroll(int arg0_m817d839c11572a13) {
      return arg0_m817d839c11572a13 > 7;
   }

   @OnlyIn(Dist.CLIENT)
   class TradeOfferButton extends Button {
      final int index;

      public TradeOfferButton(int arg1_m44957856246ca788, int arg2_m44957856246ca788, int arg3_m44957856246ca788, Button.OnPress arg4_m44957856246ca788) {
         super(arg1_m44957856246ca788, arg2_m44957856246ca788, 88, 20, CommonComponents.EMPTY, arg4_m44957856246ca788, DEFAULT_NARRATION);
         this.index = arg3_m44957856246ca788;
         this.visible = false;
      }

      public void renderToolTip(GuiGraphics arg0_m7bc892369b612628, int arg1_m7bc892369b612628, int arg2_m7bc892369b612628) {
         if (this.isHovered && MerchantScreen.this.menu.getOffers().size() > this.index + MerchantScreen.this.scrollOff) {
            if (arg1_m7bc892369b612628 < this.getX() + 20) {
               ItemStack local4_1_m7bc892369b612628 = MerchantScreen.this.menu.getOffers().get(this.index + MerchantScreen.this.scrollOff).getCostA();
               arg0_m7bc892369b612628.renderTooltip(MerchantScreen.this.font, local4_1_m7bc892369b612628, arg1_m7bc892369b612628, arg2_m7bc892369b612628);
            } else if (arg1_m7bc892369b612628 < this.getX() + 50 && arg1_m7bc892369b612628 > this.getX() + 30) {
               ItemStack local4_4_m7bc892369b612628 = MerchantScreen.this.menu.getOffers().get(this.index + MerchantScreen.this.scrollOff).getCostB();
               if (!local4_4_m7bc892369b612628.isEmpty()) {
                  arg0_m7bc892369b612628.renderTooltip(MerchantScreen.this.font, local4_4_m7bc892369b612628, arg1_m7bc892369b612628, arg2_m7bc892369b612628);
               }
            } else if (arg1_m7bc892369b612628 > this.getX() + 65) {
               ItemStack local4_7_m7bc892369b612628 = MerchantScreen.this.menu.getOffers().get(this.index + MerchantScreen.this.scrollOff).getResult();
               arg0_m7bc892369b612628.renderTooltip(MerchantScreen.this.font, local4_7_m7bc892369b612628, arg1_m7bc892369b612628, arg2_m7bc892369b612628);
            }
         }
      }

      public int getIndex() {
         return this.index;
      }
   }
}

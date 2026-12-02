package net.minecraft.client.gui.screens.inventory;

import britva.client.BritvaClient;
import britva.client.bot.BotSessionManager;
import britva.client.event.impl.SlotTooltipEvent;
import britva.client.module.impl.player.AucHelper;
import britva.client.module.impl.player.AutoBuy;
import britva.client.module.impl.render.PotionHighlight;
import britva.client.module.impl.utils.BetterMinecraft;
import britva.client.module.impl.utils.ItemScroller;
import britva.client.screen.autobuy.AutoBuyGui;
import britva.client.util.time.Stopwatch;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.ItemSlotMouseAction;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.glfw.GLFW;
import sg.DurationAnimation;
import sg.ContainerItemSearch;
import sg.SessionResourcePackState;
import sg.AutoBuyItemEditor;
import sg.AuctionItemNames;
import sg.DurationEasings;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractContainerScreen<T extends AbstractContainerMenu> extends Screen implements MenuAccess<T> {
   public static final ResourceLocation INVENTORY_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/inventory.png");
   private static final ResourceLocation SLOT_HIGHLIGHT_BACK_SPRITE = ResourceLocation.withDefaultNamespace("container/slot_highlight_back");
   private static final ResourceLocation SLOT_HIGHLIGHT_FRONT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot_highlight_front");
   protected static final int BACKGROUND_TEXTURE_WIDTH = 256;
   protected static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   private static final float SNAPBACK_SPEED = 100.0F;
   private static final int QUICKDROP_DELAY = 500;
   public static final int SLOT_ITEM_BLIT_OFFSET = 100;
   private static final int HOVER_ITEM_BLIT_OFFSET = 200;
   protected int imageWidth = 176;
   protected int imageHeight = 166;
   protected int titleLabelX;
   protected int titleLabelY;
   protected int inventoryLabelX;
   protected int inventoryLabelY;
   private final List<ItemSlotMouseAction> itemSlotMouseActions;
   protected final T menu;
   protected final Component playerInventoryTitle;
   @Nullable
   protected Slot hoveredSlot;
   @Nullable
   private Slot clickedSlot;
   @Nullable
   private Slot snapbackEnd;
   @Nullable
   private Slot quickdropSlot;
   @Nullable
   private Slot lastClickSlot;
   protected int leftPos;
   protected int topPos;
   public boolean isSplittingStack;
   private ItemStack draggingItem = ItemStack.EMPTY;
   private int snapbackStartX;
   private int snapbackStartY;
   private long snapbackTime;
   private ItemStack snapbackItem = ItemStack.EMPTY;
   private long quickdropTime;
   protected final Set<Slot> quickCraftSlots = Sets.newHashSet();
   protected boolean isQuickCrafting;
   private int quickCraftingType;
   private int quickCraftingButton;
   private boolean skipNextRelease;
   private int quickCraftingRemainder;
   private long lastClickTime;
   private int lastClickButton;
   private boolean doubleclick;
   private ItemStack lastQuickMoved = ItemStack.EMPTY;
   String autoBuyText = "AutoBuy: " + (BotSessionManager.getInstance().isModuleActiveForControlledSession(AutoBuy.INSTANCE.get()) ? ChatFormatting.GREEN + "активен" : ChatFormatting.RED + "нeактивен");
   int btnOffset = 15;
   Button buttonautoresell;
   String auchelp = "AutoResell: " + (BritvaClient.autoResellEnabled ? ChatFormatting.GREEN + "активен" : ChatFormatting.RED + "нeактивен");
   Button button;
   boolean obyava = false;
   public sg.AutoBuyItemEditor inlinePriceEditor;
   private boolean britvaEggChecked;
   private String britvaEggResolved;
   boolean krecker = false;
   boolean kreckere = false;
   public sg.ContainerItemSearch britvaSearch;
   private static long britvaTargetPrice = 0L;
   private static double britvaDisplayedPrice = 0.0;
   private static long britvaLastCalc = 0L;
   private static long britvaLastFrame = System.currentTimeMillis();
   private static boolean britvaInitialized = false;
   private final Stopwatch itemScrollerTimer = new Stopwatch();
   Stopwatch timerfour = new Stopwatch();
   int rank = 0;
   Random random = new Random();
   public sg.DurationAnimation openAnim = new sg.DurationAnimation().setDuration(Duration.ofMillis(100L)).setEasing(sg.DurationEasings.CUBIC_OUT);
   private boolean closing = false;

   public static int rgba(int arg0_md4aa4d7f4473b9d5, int arg1_md4aa4d7f4473b9d5, int arg2_md4aa4d7f4473b9d5, int arg3_md4aa4d7f4473b9d5) {
      return arg3_md4aa4d7f4473b9d5 << 24 | arg0_md4aa4d7f4473b9d5 << 16 | arg1_md4aa4d7f4473b9d5 << 8 | arg2_md4aa4d7f4473b9d5;
   }

   @Override
   public boolean mouseScrolled(double arg0_mb8d0d3b087c00e89, double arg1_mb8d0d3b087c00e89, double arg2_mb8d0d3b087c00e89, double arg3_mb8d0d3b087c00e89) {
      if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
         for (ItemSlotMouseAction local10_2_mb8d0d3b087c00e89 : this.itemSlotMouseActions) {
            if (local10_2_mb8d0d3b087c00e89.matches(this.hoveredSlot)
               && local10_2_mb8d0d3b087c00e89.onMouseScrolled(
                  arg2_mb8d0d3b087c00e89, arg3_mb8d0d3b087c00e89, this.hoveredSlot.index, this.hoveredSlot.getItem()
               )) {
               return true;
            }
         }
      }

      return false;
   }

   protected void renderSlot(GuiGraphics arg0_m56373a011002060d, Slot arg1_m56373a011002060d) {
      int local3_1_m56373a011002060d = arg1_m56373a011002060d.x;
      int local4_2_m56373a011002060d = arg1_m56373a011002060d.y;
      ItemStack local5_3_m56373a011002060d = arg1_m56373a011002060d.getItem();
      boolean local6_4_m56373a011002060d = false;
      boolean local7_7_m56373a011002060d = arg1_m56373a011002060d == this.clickedSlot && !this.draggingItem.isEmpty() && !this.isSplittingStack;
      ItemStack local8_8_m56373a011002060d = this.menu.getCarried();
      String local9_9_m56373a011002060d = null;
      if (arg1_m56373a011002060d == this.clickedSlot && !this.draggingItem.isEmpty() && this.isSplittingStack && !local5_3_m56373a011002060d.isEmpty()) {
         local5_3_m56373a011002060d = local5_3_m56373a011002060d.copyWithCount(local5_3_m56373a011002060d.getCount() / 2);
      } else if (this.isQuickCrafting && this.quickCraftSlots.contains(arg1_m56373a011002060d) && !local8_8_m56373a011002060d.isEmpty()) {
         if (this.quickCraftSlots.size() == 1) {
            return;
         }

         if (AbstractContainerMenu.canItemQuickReplace(arg1_m56373a011002060d, local8_8_m56373a011002060d, true) && this.menu.canDragTo(arg1_m56373a011002060d)
            )
          {
            local6_4_m56373a011002060d = true;
            int local10_12_m56373a011002060d = Math.min(
               local8_8_m56373a011002060d.getMaxStackSize(), arg1_m56373a011002060d.getMaxStackSize(local8_8_m56373a011002060d)
            );
            int local11_15_m56373a011002060d = arg1_m56373a011002060d.getItem().isEmpty() ? 0 : arg1_m56373a011002060d.getItem().getCount();
            int local12_16_m56373a011002060d = AbstractContainerMenu.getQuickCraftPlaceCount(
                  this.quickCraftSlots, this.quickCraftingType, local8_8_m56373a011002060d
               )
               + local11_15_m56373a011002060d;
            if (local12_16_m56373a011002060d > local10_12_m56373a011002060d) {
               local12_16_m56373a011002060d = local10_12_m56373a011002060d;
               local9_9_m56373a011002060d = ChatFormatting.YELLOW.toString() + local10_12_m56373a011002060d;
            }

            local5_3_m56373a011002060d = local8_8_m56373a011002060d.copyWithCount(local12_16_m56373a011002060d);
         } else {
            this.quickCraftSlots.remove(arg1_m56373a011002060d);
            this.recalculateQuickCraftRemaining();
         }
      }

      arg0_m56373a011002060d.pose().pushPose();
      arg0_m56373a011002060d.pose().translate(0.0F, 0.0F, 100.0F);
      if (local5_3_m56373a011002060d.isEmpty() && arg1_m56373a011002060d.isActive()) {
         ResourceLocation local10_21_m56373a011002060d = arg1_m56373a011002060d.getNoItemIcon();
         if (local10_21_m56373a011002060d != null) {
            arg0_m56373a011002060d.blitSprite(
               RenderType::guiTextured, local10_21_m56373a011002060d, local3_1_m56373a011002060d, local4_2_m56373a011002060d, 16, 16
            );
            local7_7_m56373a011002060d = true;
         }
      }

      if (!local7_7_m56373a011002060d) {
         if (local6_4_m56373a011002060d) {
            arg0_m56373a011002060d.fill(
               local3_1_m56373a011002060d, local4_2_m56373a011002060d, local3_1_m56373a011002060d + 16, local4_2_m56373a011002060d + 16, -2130706433
            );
         }

         if (this.britvaSearch != null && this.britvaSearch.matches(local5_3_m56373a011002060d)) {
            arg0_m56373a011002060d.fill(
               local3_1_m56373a011002060d,
               local4_2_m56373a011002060d,
               local3_1_m56373a011002060d + 16,
               local4_2_m56373a011002060d + 16,
               this.britvaSearch.getHighlightColor()
            );
         }

         if (AucHelper.INSTANCE.get().isActiveForPrimarySession()) {
            if (AucHelper.INSTANCE.get().getCheapestLotX() != 5000.0F) {
               int local10_25_m56373a011002060d = (int)AucHelper.INSTANCE.get().getCheapestLotX();
               int local11_26_m56373a011002060d = (int)AucHelper.INSTANCE.get().getCheapestLotY();
               if (local3_1_m56373a011002060d == local10_25_m56373a011002060d && local4_2_m56373a011002060d == local11_26_m56373a011002060d) {
                  arg0_m56373a011002060d.fill(
                     local3_1_m56373a011002060d,
                     local4_2_m56373a011002060d,
                     local3_1_m56373a011002060d + 16,
                     local4_2_m56373a011002060d + 16,
                     rgba(0, 255, 0, 250)
                  );
               }
            }

            if (AucHelper.INSTANCE.get().getCheapestUnitX() != 5000.0F) {
               int local10_28_m56373a011002060d = (int)AucHelper.INSTANCE.get().getCheapestUnitX();
               int local11_29_m56373a011002060d = (int)AucHelper.INSTANCE.get().getCheapestUnitY();
               if (local3_1_m56373a011002060d == local10_28_m56373a011002060d && local4_2_m56373a011002060d == local11_29_m56373a011002060d) {
                  arg0_m56373a011002060d.fill(
                     local3_1_m56373a011002060d,
                     local4_2_m56373a011002060d,
                     local3_1_m56373a011002060d + 16,
                     local4_2_m56373a011002060d + 16,
                     rgba(0, 0, 255, 250)
                  );
               }
            }
         }

         int local10_31_m56373a011002060d = arg1_m56373a011002060d.x + arg1_m56373a011002060d.y * this.imageWidth;
         if (arg1_m56373a011002060d.isFake()) {
            arg0_m56373a011002060d.renderFakeItem(
               local5_3_m56373a011002060d, local3_1_m56373a011002060d, local4_2_m56373a011002060d, local10_31_m56373a011002060d
            );
         } else {
            arg0_m56373a011002060d.renderItem(local5_3_m56373a011002060d, local3_1_m56373a011002060d, local4_2_m56373a011002060d, local10_31_m56373a011002060d);
         }

         arg0_m56373a011002060d.renderItemDecorations(
            this.font, local5_3_m56373a011002060d, local3_1_m56373a011002060d, local4_2_m56373a011002060d, local9_9_m56373a011002060d
         );
      }

      arg0_m56373a011002060d.pose().popPose();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m8bbdc8ace2a312da, int arg1_m8bbdc8ace2a312da, int arg2_m8bbdc8ace2a312da, float arg3_m8bbdc8ace2a312da) {
      this.renderTransparentBackground(arg0_m8bbdc8ace2a312da);
      this.renderBg(arg0_m8bbdc8ace2a312da, arg3_m8bbdc8ace2a312da, arg1_m8bbdc8ace2a312da, arg2_m8bbdc8ace2a312da);
   }

   public AbstractContainerScreen(T arg0_mefa43c0def5fe052, Inventory arg1_mefa43c0def5fe052, Component arg2_mefa43c0def5fe052) {
      super(arg2_mefa43c0def5fe052);
      this.menu = arg0_mefa43c0def5fe052;
      this.playerInventoryTitle = arg1_mefa43c0def5fe052.getDisplayName();
      this.skipNextRelease = true;
      this.titleLabelX = 8;
      this.titleLabelY = 6;
      this.inventoryLabelX = 8;
      this.inventoryLabelY = this.imageHeight - 94;
      this.itemSlotMouseActions = new ArrayList<>();
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   private boolean isHovering(Slot arg0_m4bd7fc9d5748060d, double arg1_m4bd7fc9d5748060d, double arg2_m4bd7fc9d5748060d) {
      return this.isHovering(arg0_m4bd7fc9d5748060d.x, arg0_m4bd7fc9d5748060d.y, 16, 16, arg1_m4bd7fc9d5748060d, arg2_m4bd7fc9d5748060d);
   }

   @Override
   public boolean mouseReleased(double arg0_mef1aea5e23b8fb12, double arg1_mef1aea5e23b8fb12, int arg2_mef1aea5e23b8fb12) {
      if (this.inlinePriceEditor != null && this.inlinePriceEditor.mouseReleased(arg0_mef1aea5e23b8fb12, arg1_mef1aea5e23b8fb12, arg2_mef1aea5e23b8fb12)) {
         return true;
      }

      Slot local6_2_mef1aea5e23b8fb12 = this.getHoveredSlot(arg0_mef1aea5e23b8fb12, arg1_mef1aea5e23b8fb12);
      int local7_3_mef1aea5e23b8fb12 = this.leftPos;
      int local8_4_mef1aea5e23b8fb12 = this.topPos;
      boolean local9_5_mef1aea5e23b8fb12 = this.hasClickedOutside(
         arg0_mef1aea5e23b8fb12, arg1_mef1aea5e23b8fb12, local7_3_mef1aea5e23b8fb12, local8_4_mef1aea5e23b8fb12, arg2_mef1aea5e23b8fb12
      );
      int local10_6_mef1aea5e23b8fb12 = -1;
      if (local6_2_mef1aea5e23b8fb12 != null) {
         local10_6_mef1aea5e23b8fb12 = local6_2_mef1aea5e23b8fb12.index;
      }

      if (local9_5_mef1aea5e23b8fb12) {
         local10_6_mef1aea5e23b8fb12 = -999;
      }

      if (this.doubleclick
         && local6_2_mef1aea5e23b8fb12 != null
         && arg2_mef1aea5e23b8fb12 == 0
         && this.menu.canTakeItemForPickAll(ItemStack.EMPTY, local6_2_mef1aea5e23b8fb12)) {
         if (hasShiftDown()) {
            if (!this.lastQuickMoved.isEmpty()) {
               for (Slot local12_10_mef1aea5e23b8fb12 : this.menu.slots) {
                  if (local12_10_mef1aea5e23b8fb12 != null
                     && local12_10_mef1aea5e23b8fb12.mayPickup(this.minecraft.player)
                     && local12_10_mef1aea5e23b8fb12.hasItem()
                     && local12_10_mef1aea5e23b8fb12.container == local6_2_mef1aea5e23b8fb12.container
                     && AbstractContainerMenu.canItemQuickReplace(local12_10_mef1aea5e23b8fb12, this.lastQuickMoved, true)) {
                     this.slotClicked(local12_10_mef1aea5e23b8fb12, local12_10_mef1aea5e23b8fb12.index, arg2_mef1aea5e23b8fb12, ClickType.QUICK_MOVE);
                  }
               }
            }
         } else {
            this.slotClicked(local6_2_mef1aea5e23b8fb12, local10_6_mef1aea5e23b8fb12, arg2_mef1aea5e23b8fb12, ClickType.PICKUP_ALL);
         }

         this.doubleclick = false;
         this.lastClickTime = 0L;
      } else {
         if (this.isQuickCrafting && this.quickCraftingButton != arg2_mef1aea5e23b8fb12) {
            this.isQuickCrafting = false;
            this.quickCraftSlots.clear();
            this.skipNextRelease = true;
            return true;
         }

         if (this.skipNextRelease) {
            this.skipNextRelease = false;
            return true;
         }

         if (this.clickedSlot != null && this.minecraft.options.touchscreen().get()) {
            if (arg2_mef1aea5e23b8fb12 == 0 || arg2_mef1aea5e23b8fb12 == 1) {
               if (this.draggingItem.isEmpty() && local6_2_mef1aea5e23b8fb12 != this.clickedSlot) {
                  this.draggingItem = this.clickedSlot.getItem();
               }

               boolean local11_20_mef1aea5e23b8fb12 = AbstractContainerMenu.canItemQuickReplace(local6_2_mef1aea5e23b8fb12, this.draggingItem, false);
               if (local10_6_mef1aea5e23b8fb12 != -1 && !this.draggingItem.isEmpty() && local11_20_mef1aea5e23b8fb12) {
                  this.slotClicked(this.clickedSlot, this.clickedSlot.index, arg2_mef1aea5e23b8fb12, ClickType.PICKUP);
                  this.slotClicked(local6_2_mef1aea5e23b8fb12, local10_6_mef1aea5e23b8fb12, 0, ClickType.PICKUP);
                  if (this.menu.getCarried().isEmpty()) {
                     this.snapbackItem = ItemStack.EMPTY;
                  } else {
                     this.slotClicked(this.clickedSlot, this.clickedSlot.index, arg2_mef1aea5e23b8fb12, ClickType.PICKUP);
                     this.snapbackStartX = Mth.floor(arg0_mef1aea5e23b8fb12 - local7_3_mef1aea5e23b8fb12);
                     this.snapbackStartY = Mth.floor(arg1_mef1aea5e23b8fb12 - local8_4_mef1aea5e23b8fb12);
                     this.snapbackEnd = this.clickedSlot;
                     this.snapbackItem = this.draggingItem;
                     this.snapbackTime = Util.getMillis();
                  }
               } else if (!this.draggingItem.isEmpty()) {
                  this.snapbackStartX = Mth.floor(arg0_mef1aea5e23b8fb12 - local7_3_mef1aea5e23b8fb12);
                  this.snapbackStartY = Mth.floor(arg1_mef1aea5e23b8fb12 - local8_4_mef1aea5e23b8fb12);
                  this.snapbackEnd = this.clickedSlot;
                  this.snapbackItem = this.draggingItem;
                  this.snapbackTime = Util.getMillis();
               }

               this.clearDraggingState();
            }
         } else if (this.isQuickCrafting && !this.quickCraftSlots.isEmpty()) {
            this.slotClicked(null, -999, AbstractContainerMenu.getQuickcraftMask(0, this.quickCraftingType), ClickType.QUICK_CRAFT);

            for (Slot local12_27_mef1aea5e23b8fb12 : this.quickCraftSlots) {
               this.slotClicked(
                  local12_27_mef1aea5e23b8fb12,
                  local12_27_mef1aea5e23b8fb12.index,
                  AbstractContainerMenu.getQuickcraftMask(1, this.quickCraftingType),
                  ClickType.QUICK_CRAFT
               );
            }

            this.slotClicked(null, -999, AbstractContainerMenu.getQuickcraftMask(2, this.quickCraftingType), ClickType.QUICK_CRAFT);
         } else if (!this.menu.getCarried().isEmpty()) {
            if (this.minecraft.options.keyPickItem.matchesMouse(arg2_mef1aea5e23b8fb12)) {
               this.slotClicked(local6_2_mef1aea5e23b8fb12, local10_6_mef1aea5e23b8fb12, arg2_mef1aea5e23b8fb12, ClickType.CLONE);
            } else {
               boolean local11_35_mef1aea5e23b8fb12 = local10_6_mef1aea5e23b8fb12 != -999
                  && (
                     InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 340)
                        || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 344)
                  );
               if (local11_35_mef1aea5e23b8fb12) {
                  this.lastQuickMoved = local6_2_mef1aea5e23b8fb12 != null && local6_2_mef1aea5e23b8fb12.hasItem()
                     ? local6_2_mef1aea5e23b8fb12.getItem().copy()
                     : ItemStack.EMPTY;
               }

               this.slotClicked(
                  local6_2_mef1aea5e23b8fb12,
                  local10_6_mef1aea5e23b8fb12,
                  arg2_mef1aea5e23b8fb12,
                  local11_35_mef1aea5e23b8fb12 ? ClickType.QUICK_MOVE : ClickType.PICKUP
               );
            }
         }
      }

      if (this.menu.getCarried().isEmpty()) {
         this.lastClickTime = 0L;
      }

      this.isQuickCrafting = false;
      return true;
   }

   protected void renderLabels(GuiGraphics arg0_m7a1f8a4e9e74c7cc, int arg1_m7a1f8a4e9e74c7cc, int arg2_m7a1f8a4e9e74c7cc) {
      arg0_m7a1f8a4e9e74c7cc.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 4210752, false);
      arg0_m7a1f8a4e9e74c7cc.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 4210752, false);
   }

   @Nullable
   private Slot getHoveredSlot(double arg0_mef89ab3060896cf6, double arg1_mef89ab3060896cf6) {
      for (Slot local6_2_mef89ab3060896cf6 : this.menu.slots) {
         if (local6_2_mef89ab3060896cf6.isActive() && this.isHovering(local6_2_mef89ab3060896cf6, arg0_mef89ab3060896cf6, arg1_mef89ab3060896cf6)) {
            return local6_2_mef89ab3060896cf6;
         }
      }

      return null;
   }

   private String britvaFormat(long arg0_m888ee8658a549554) {
      if (arg0_m888ee8658a549554 < 10000000L) {
         return String.format("%,d", arg0_m888ee8658a549554);
      }

      long local3_2_m888ee8658a549554 = arg0_m888ee8658a549554 / 1000000L;
      long local5_3_m888ee8658a549554 = arg0_m888ee8658a549554 % 1000000L;
      long local7_4_m888ee8658a549554 = local5_3_m888ee8658a549554 / 1000L;
      return local7_4_m888ee8658a549554 > 0L ? local3_2_m888ee8658a549554 + "кк " + local7_4_m888ee8658a549554 + "к" : local3_2_m888ee8658a549554 + "кк";
   }

   @Override
   public final void tick() {
      super.tick();
      if (this.inlinePriceEditor != null) {
         this.inlinePriceEditor.tick();
      }

      if (BritvaClient.autoResellEnabled
         && Minecraft.getInstance().screen.getTitle().getString().contains("Хранилище")
         && !this.title.getString().contains("Клан")
         && Minecraft.getInstance().player.containerMenu instanceof ChestMenu local1_2_md106373208cfabb3
         && this.timerfour.hasElapsed(61000 + this.rank, true)) {
         this.rank = this.random.nextInt(2000) + 1;
         if (local1_2_md106373208cfabb3.getSlot(52).getItem().getItem() == Items.PAPER
            || local1_2_md106373208cfabb3.getSlot(52).getItem().getItem() == Items.CLOCK) {
            Minecraft local2_4_md106373208cfabb3 = Minecraft.getInstance();
            local2_4_md106373208cfabb3.gameMode
               .handleInventoryMouseClick(local1_2_md106373208cfabb3.containerId, 52, 0, ClickType.QUICK_MOVE, local2_4_md106373208cfabb3.player);
         }
      }

      Slot local1_6_md106373208cfabb3 = this.hoveredSlot;
      if (local1_6_md106373208cfabb3 != null
         && ItemScroller.INSTANCE.get().isActiveForPrimarySession()
         && local1_6_md106373208cfabb3 != null
         && GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().getWindow(), 0) == 1
         && hasShiftDown()) {
         Stopwatch var10000 = this.itemScrollerTimer;
         ItemScroller var10001 = ItemScroller.INSTANCE.get();
         if (var10000.hasElapsedAtLeast(ItemScroller.delayMillis.getValue().longValue()) && local1_6_md106373208cfabb3.hasItem()) {
            ItemScroller var6 = ItemScroller.INSTANCE.get();
            int local2_9_md106373208cfabb3 = ItemScroller.mouseButton.isSelected("ПКМ") ? 1 : 0;
            this.slotClicked(local1_6_md106373208cfabb3, local1_6_md106373208cfabb3.index, local2_9_md106373208cfabb3, ClickType.QUICK_MOVE);
            this.itemScrollerTimer.reset();
         }
      }

      if (this.minecraft.player.isAlive() && !this.minecraft.player.isRemoved()) {
         this.containerTick();
      } else {
         this.minecraft.player.closeContainer();
      }
   }

   @Override
   public boolean charTyped(char arg0_m583c292517ce84c4, int arg1_m583c292517ce84c4) {
      if (this.britvaSearch != null && this.britvaSearch.charTyped(arg0_m583c292517ce84c4, arg1_m583c292517ce84c4)) {
         return true;
      } else {
         return this.inlinePriceEditor != null && this.inlinePriceEditor.isVisible() && this.inlinePriceEditor.charTyped(arg0_m583c292517ce84c4, arg1_m583c292517ce84c4)
            ? true
            : super.charTyped(arg0_m583c292517ce84c4, arg1_m583c292517ce84c4);
      }
   }

   private void britvaSyncAutoBuyButton() {
      if (this.button != null) {
         String local1_4_mca8268cd81951a47 = "AutoBuy: "
            + (BotSessionManager.getInstance().isModuleActiveForControlledSession(AutoBuy.INSTANCE.get()) ? ChatFormatting.GREEN + "активен" : ChatFormatting.RED + "нeактивен");
         if (!this.button.getMessage().getString().equals(local1_4_mca8268cd81951a47)) {
            this.button.setMessage(Component.literal(local1_4_mca8268cd81951a47));
            this.button.x = this.width / 2 - (this.btnOffset + this.font.width(local1_4_mca8268cd81951a47) + this.btnOffset) / 2;
            this.button.setWidth(this.btnOffset + this.font.width(local1_4_mca8268cd81951a47) + this.btnOffset);
         }
      }
   }

   protected boolean hasClickedOutside(
      double arg0_m8d3d213726121d98, double arg1_m8d3d213726121d98, int arg2_m8d3d213726121d98, int arg3_m8d3d213726121d98, int arg4_m8d3d213726121d98
   ) {
      return arg0_m8d3d213726121d98 < arg2_m8d3d213726121d98
         || arg1_m8d3d213726121d98 < arg3_m8d3d213726121d98
         || arg0_m8d3d213726121d98 >= arg2_m8d3d213726121d98 + this.imageWidth
         || arg1_m8d3d213726121d98 >= arg3_m8d3d213726121d98 + this.imageHeight;
   }

   @Override
   public void removed() {
      if (this.minecraft.player != null) {
         this.menu.removed(this.minecraft.player);
      }
   }

   private void renderFloatingItem(
      GuiGraphics arg0_maecf9d579a803cb9,
      ItemStack arg1_maecf9d579a803cb9,
      int arg2_maecf9d579a803cb9,
      int arg3_maecf9d579a803cb9,
      @Nullable String arg4_maecf9d579a803cb9
   ) {
      arg0_maecf9d579a803cb9.pose().pushPose();
      arg0_maecf9d579a803cb9.pose().translate(0.0F, 0.0F, 232.0F);
      arg0_maecf9d579a803cb9.renderItem(arg1_maecf9d579a803cb9, arg2_maecf9d579a803cb9, arg3_maecf9d579a803cb9);
      arg0_maecf9d579a803cb9.renderItemDecorations(
         this.font, arg1_maecf9d579a803cb9, arg2_maecf9d579a803cb9, arg3_maecf9d579a803cb9 - (this.draggingItem.isEmpty() ? 0 : 8), arg4_maecf9d579a803cb9
      );
      arg0_maecf9d579a803cb9.pose().popPose();
   }

   protected void addItemSlotMouseAction(ItemSlotMouseAction arg0_m0fc0d22d2521407c) {
      this.itemSlotMouseActions.add(arg0_m0fc0d22d2521407c);
   }

   protected void handleSlotStateChanged(int arg0_m6c72064b266b742f, int arg1_m6c72064b266b742f, boolean arg2_m6c72064b266b742f) {
      this.minecraft.gameMode.handleSlotStateChanged(arg0_m6c72064b266b742f, arg1_m6c72064b266b742f, arg2_m6c72064b266b742f);
   }

   protected void containerTick() {
   }

   protected boolean isHovering(
      int arg0_mfa0e2a3b7c56ef2c,
      int arg1_mfa0e2a3b7c56ef2c,
      int arg2_mfa0e2a3b7c56ef2c,
      int arg3_mfa0e2a3b7c56ef2c,
      double arg4_mfa0e2a3b7c56ef2c,
      double arg5_mfa0e2a3b7c56ef2c
   ) {
      int local9_1_mfa0e2a3b7c56ef2c = this.leftPos;
      int local10_2_mfa0e2a3b7c56ef2c = this.topPos;
      arg4_mfa0e2a3b7c56ef2c -= local9_1_mfa0e2a3b7c56ef2c;
      arg5_mfa0e2a3b7c56ef2c -= local10_2_mfa0e2a3b7c56ef2c;
      return arg4_mfa0e2a3b7c56ef2c >= arg0_mfa0e2a3b7c56ef2c - 1
         && arg4_mfa0e2a3b7c56ef2c < arg0_mfa0e2a3b7c56ef2c + arg2_mfa0e2a3b7c56ef2c + 1
         && arg5_mfa0e2a3b7c56ef2c >= arg1_mfa0e2a3b7c56ef2c - 1
         && arg5_mfa0e2a3b7c56ef2c < arg1_mfa0e2a3b7c56ef2c + arg3_mfa0e2a3b7c56ef2c + 1;
   }

   protected List<Component> getTooltipFromContainerItem(ItemStack arg0_m659a2c556f5e4a52) {
      return getTooltipFromItem(this.minecraft, arg0_m659a2c556f5e4a52);
   }

   private void renderSlotHighlightBack(GuiGraphics arg0_m86371b6e5d9bb576) {
      if (this.hoveredSlot != null && this.hoveredSlot.isHighlightable()) {
         arg0_m86371b6e5d9bb576.blitSprite(RenderType::guiTextured, SLOT_HIGHLIGHT_BACK_SPRITE, this.hoveredSlot.x - 4, this.hoveredSlot.y - 4, 24, 24);
      }
   }

   protected void renderTooltip(GuiGraphics arg0_m120250b82e13ae8f, int arg1_m120250b82e13ae8f, int arg2_m120250b82e13ae8f) {
      if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
         ItemStack local4_1_m120250b82e13ae8f = this.hoveredSlot.getItem();
         SlotTooltipEvent local5_2_m120250b82e13ae8f = new SlotTooltipEvent(
            arg0_m120250b82e13ae8f, arg1_m120250b82e13ae8f, arg2_m120250b82e13ae8f, this.hoveredSlot, this
         );
         BritvaClient.getInstance().getEventBus().post(local5_2_m120250b82e13ae8f);
         if (this.menu.getCarried().isEmpty() || this.showTooltipWithItemInHand(local4_1_m120250b82e13ae8f)) {
            arg0_m120250b82e13ae8f.renderTooltip(
               this.font,
               this.getTooltipFromContainerItem(local4_1_m120250b82e13ae8f),
               local4_1_m120250b82e13ae8f.getTooltipImage(),
               arg1_m120250b82e13ae8f,
               arg2_m120250b82e13ae8f,
               local4_1_m120250b82e13ae8f.get(DataComponents.TOOLTIP_STYLE)
            );
         }
      }
   }

   protected boolean checkHotbarKeyPressed(int arg0_mb08f1a5b5e917a7f, int arg1_mb08f1a5b5e917a7f) {
      if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null) {
         if (this.minecraft.options.keySwapOffhand.matches(arg0_mb08f1a5b5e917a7f, arg1_mb08f1a5b5e917a7f)) {
            this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 40, ClickType.SWAP);
            return true;
         }

         for (int local3_2_mb08f1a5b5e917a7f = 0; local3_2_mb08f1a5b5e917a7f < 9; local3_2_mb08f1a5b5e917a7f++) {
            if (this.minecraft.options.keyHotbarSlots[local3_2_mb08f1a5b5e917a7f].matches(arg0_mb08f1a5b5e917a7f, arg1_mb08f1a5b5e917a7f)) {
               this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, local3_2_mb08f1a5b5e917a7f, ClickType.SWAP);
               return true;
            }
         }
      }

      return false;
   }

   private long britvaExtractPrice(String arg0_m4eab97d4ee778666) {
      if (arg0_m4eab97d4ee778666 == null) {
         return Long.MAX_VALUE;
      }

      Pattern local2_2_m4eab97d4ee778666 = Pattern.compile("literal\\{\\s*➥\\s*Нажмите\\s*\\}.*?literal\\{\\s*забрать\\s*\\}", 32);
      Matcher local3_3_m4eab97d4ee778666 = local2_2_m4eab97d4ee778666.matcher(arg0_m4eab97d4ee778666);
      if (!local3_3_m4eab97d4ee778666.find()) {
         return Long.MAX_VALUE;
      }

      String local4_5_m4eab97d4ee778666 = arg0_m4eab97d4ee778666.substring(local3_3_m4eab97d4ee778666.end());
      Pattern local5_6_m4eab97d4ee778666 = Pattern.compile(
         "Цен[аa]:\\s*\\}\\[style=\\{color=#FFFFE6[^\\]]*?siblings=\\[literal\\{\\s*\\$?\\s*([\\d,]+)\\s*\\}\\[style=\\{color=#00FF00", 32
      );
      Matcher local6_7_m4eab97d4ee778666 = local5_6_m4eab97d4ee778666.matcher(local4_5_m4eab97d4ee778666);
      long local7_8_m4eab97d4ee778666 = Long.MAX_VALUE;

      while (local6_7_m4eab97d4ee778666.find()) {
         String local9_9_m4eab97d4ee778666 = local6_7_m4eab97d4ee778666.group(1).replace(",", "");
         if (local9_9_m4eab97d4ee778666.isEmpty()) {
            return Long.MAX_VALUE;
         }

         try {
            local7_8_m4eab97d4ee778666 = Long.parseLong(local9_9_m4eab97d4ee778666);
         } catch (NumberFormatException local10_13_m4eab97d4ee778666) {
            return Long.MAX_VALUE;
         }
      }

      return local7_8_m4eab97d4ee778666;
   }

   @Override
   protected void init() {
      this.leftPos = (this.width - this.imageWidth) / 2;
      this.topPos = (this.height - this.imageHeight) / 2;
      this.itemSlotMouseActions.clear();
      this.addItemSlotMouseAction(new BundleMouseActions(this.minecraft));
      if (!this.obyava) {
         boolean local1_1_md3551d43c71eeb8f = sg.SessionResourcePackState.isAccepted();
         int local2_4_md3551d43c71eeb8f = AucHelper.INSTANCE.get().storageLotPrices.getValue() ? 65 : 55;
         int local3_7_md3551d43c71eeb8f = AucHelper.INSTANCE.get().storageLotPrices.getValue() ? 35 : 25;
         this.button = Button.builder(Component.literal(this.autoBuyText), arg0_mdbef5a7d479648ae -> {})
            .bounds(
               this.width / 2 - (this.btnOffset + this.font.width(this.autoBuyText) + this.btnOffset) / 2,
               this.topPos - (local1_1_md3551d43c71eeb8f ? 55 : 25),
               this.btnOffset + this.font.width(this.autoBuyText) + this.btnOffset,
               20
            )
            .build();
         this.buttonautoresell = Button.builder(Component.literal(this.auchelp), arg0_me8c13112cf12ae6a -> {})
            .bounds(
               this.width / 2 - (this.btnOffset + this.font.width(this.auchelp) + this.btnOffset) / 2,
               this.topPos - (local1_1_md3551d43c71eeb8f ? local2_4_md3551d43c71eeb8f : local3_7_md3551d43c71eeb8f),
               this.btnOffset + this.font.width(this.auchelp) + this.btnOffset,
               20
            )
            .build();
         this.obyava = true;
      }

      this.inlinePriceEditor = new sg.AutoBuyItemEditor(this.leftPos, this.topPos);
      this.britvaSearch = sg.ContainerItemSearch.supportsContainer(this.title, this.menu) ? new sg.ContainerItemSearch(this, this.font, this.leftPos, this.topPos, this.imageWidth) : null;
      britvaLastCalc = 0L;
      britvaLastFrame = System.currentTimeMillis();
      String local1_15_md3551d43c71eeb8f = AutoBuyGui.getSelectedSearchItem();
      if (local1_15_md3551d43c71eeb8f != null && sg.AuctionItemNames.containsItem(local1_15_md3551d43c71eeb8f)) {
         this.showPriceEditor(local1_15_md3551d43c71eeb8f);
      } else {
         String local2_17_md3551d43c71eeb8f = this.getTitle().getString();
         String local3_18_md3551d43c71eeb8f = sg.AuctionItemNames.parseContainerTitle(local2_17_md3551d43c71eeb8f);
         if (local3_18_md3551d43c71eeb8f.equals("Зачарованное золотое ябл")) {
            local3_18_md3551d43c71eeb8f = "Зачарованное золотое яб";
         }

         if (sg.AuctionItemNames.containsItem(local3_18_md3551d43c71eeb8f)) {
            String local4_20_md3551d43c71eeb8f = sg.AuctionItemNames.canonicalize(local3_18_md3551d43c71eeb8f);
            this.showPriceEditor(local4_20_md3551d43c71eeb8f);
         }
      }

      if (this.britvaEggResolved != null) {
         this.showPriceEditor(this.britvaEggResolved);
         this.britvaEggChecked = true;
      } else {
         this.britvaEggChecked = false;
      }

      boolean var9;
      label74: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")
               && !this.title.getString().contains("Аукцион")
               && !this.title.getString().contains("Категории")
               && !this.title.getString().contains("Незер")
               && !this.title.getString().contains("Хранилище")
               && !this.title.getString().contains("0a1B1C2z2F")
               && !this.title.getString().contains("Выбор категории")
               && !this.title.getString().contains("Категория:")
               && !(this.menu instanceof MerchantMenu)) {
               var9 = true;
               break label74;
            }
         }

         var9 = false;
      }

      boolean local2_26_md3551d43c71eeb8f = var9;
      if (local2_26_md3551d43c71eeb8f && !this.closing) {
         this.openAnim.reset(0.0).animate(1.0, Duration.ofMillis(100L), sg.DurationEasings.CUBIC_OUT);
      }
   }

   @Override
   public T getMenu() {
      return this.menu;
   }

   @Override
   public void onClose() {
      boolean var2;
      label38: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")
               && !this.title.getString().contains("Аукцион")
               && !this.title.getString().contains("Категории")
               && !this.title.getString().contains("Незер")
               && !this.title.getString().contains("Хранилище")
               && !this.title.getString().contains("0a1B1C2z2F")
               && !this.title.getString().contains("Выбор категории")
               && !this.title.getString().contains("Категория:")
               && !(this.menu instanceof MerchantMenu)) {
               var2 = true;
               break label38;
            }
         }

         var2 = false;
      }

      boolean local1_3_mbd55506baa991213 = var2;
      if (local1_3_mbd55506baa991213 && !this.closing) {
         this.closing = true;
         this.openAnim.animate(0.0, Duration.ofMillis(100L), sg.DurationEasings.CUBIC_IN);
      } else {
         this.minecraft.player.closeContainer();
         if (this.hoveredSlot != null) {
            this.onStopHovering(this.hoveredSlot);
         }

         super.onClose();
      }
   }

   void onMouseClickAction(@Nullable Slot arg0_mff2762dd17f3054d, ClickType arg1_mff2762dd17f3054d) {
      if (arg0_mff2762dd17f3054d != null && arg0_mff2762dd17f3054d.hasItem()) {
         for (ItemSlotMouseAction local4_2_mff2762dd17f3054d : this.itemSlotMouseActions) {
            if (local4_2_mff2762dd17f3054d.matches(arg0_mff2762dd17f3054d)) {
               local4_2_mff2762dd17f3054d.onSlotClicked(arg0_mff2762dd17f3054d, arg1_mff2762dd17f3054d);
            }
         }
      }
   }

   private boolean showTooltipWithItemInHand(ItemStack arg0_mac0680d9b4132c62) {
      return arg0_mac0680d9b4132c62.getTooltipImage().map(ClientTooltipComponent::create).map(ClientTooltipComponent::showTooltipWithItemInHand).orElse(false);
   }

   private long britvaCalcLotsPrice() {
      long local1_1_m3b0bfdc4d6e304cc = 0L;
      boolean local3_2_m3b0bfdc4d6e304cc = sg.SessionResourcePackState.isAccepted();

      for (int local4_3_m3b0bfdc4d6e304cc = 0;
         local4_3_m3b0bfdc4d6e304cc < this.menu.slots.size() && local4_3_m3b0bfdc4d6e304cc < (local3_2_m3b0bfdc4d6e304cc ? 44 : 46);
         local4_3_m3b0bfdc4d6e304cc++
      ) {
         Slot local5_6_m3b0bfdc4d6e304cc = this.menu.slots.get(local4_3_m3b0bfdc4d6e304cc);
         if (local5_6_m3b0bfdc4d6e304cc.container != this.minecraft.player.getInventory()) {
            ItemStack local6_8_m3b0bfdc4d6e304cc = local5_6_m3b0bfdc4d6e304cc.getItem();
            if (!local6_8_m3b0bfdc4d6e304cc.isEmpty() && local6_8_m3b0bfdc4d6e304cc.getItem() != Items.GRAY_DYE) {
               local1_1_m3b0bfdc4d6e304cc += this.britvaExtractPrice(local6_8_m3b0bfdc4d6e304cc.getComponents().toString());
            }
         }
      }

      return local1_1_m3b0bfdc4d6e304cc;
   }

   private void recalculateQuickCraftRemaining() {
      ItemStack local1_1_m1c8e9c062d69e231 = this.menu.getCarried();
      if (!local1_1_m1c8e9c062d69e231.isEmpty() && this.isQuickCrafting) {
         if (this.quickCraftingType == 2) {
            this.quickCraftingRemainder = local1_1_m1c8e9c062d69e231.getMaxStackSize();
         } else {
            this.quickCraftingRemainder = local1_1_m1c8e9c062d69e231.getCount();

            for (Slot local3_4_m1c8e9c062d69e231 : this.quickCraftSlots) {
               ItemStack local4_5_m1c8e9c062d69e231 = local3_4_m1c8e9c062d69e231.getItem();
               int local5_8_m1c8e9c062d69e231 = local4_5_m1c8e9c062d69e231.isEmpty() ? 0 : local4_5_m1c8e9c062d69e231.getCount();
               int local6_9_m1c8e9c062d69e231 = Math.min(
                  local1_1_m1c8e9c062d69e231.getMaxStackSize(), local3_4_m1c8e9c062d69e231.getMaxStackSize(local1_1_m1c8e9c062d69e231)
               );
               int local7_10_m1c8e9c062d69e231 = Math.min(
                  AbstractContainerMenu.getQuickCraftPlaceCount(this.quickCraftSlots, this.quickCraftingType, local1_1_m1c8e9c062d69e231)
                     + local5_8_m1c8e9c062d69e231,
                  local6_9_m1c8e9c062d69e231
               );
               this.quickCraftingRemainder -= local7_10_m1c8e9c062d69e231 - local5_8_m1c8e9c062d69e231;
            }
         }
      }
   }

   public void clearDraggingState() {
      this.draggingItem = ItemStack.EMPTY;
      this.clickedSlot = null;
   }

   private void showPriceEditor(String arg0_md22a1f1bbab2fd73) {
      if (this.inlinePriceEditor != null) {
         this.inlinePriceEditor.setItemName(arg0_md22a1f1bbab2fd73);
         this.inlinePriceEditor.setVisible(true);
      }
   }

   protected void renderSlots(GuiGraphics arg0_md278605d59b0d167) {
      for (Slot local3_2_md278605d59b0d167 : this.menu.slots) {
         if (local3_2_md278605d59b0d167.isActive()) {
            PotionHighlight.renderHighlight(arg0_md278605d59b0d167, local3_2_md278605d59b0d167.x, local3_2_md278605d59b0d167.y, local3_2_md278605d59b0d167.getItem(), false);
            this.renderSlot(arg0_md278605d59b0d167, local3_2_md278605d59b0d167);
         }
      }
   }

   protected abstract void renderBg(GuiGraphics var1, float var2, int var3, int var4);

   @Override
   public void render(GuiGraphics arg0_m7091e82c3731650d, int arg1_m7091e82c3731650d, int arg2_m7091e82c3731650d, float arg3_m7091e82c3731650d) {
      if (!AutoBuy.isCurrentContainerSuppressed()) {
         if (this.minecraft != null && this.minecraft.mouseHandler.isMouseGrabbed()) {
            this.minecraft.mouseHandler.releaseMouse();
         }

         boolean local5_3_m7091e82c3731650d;
         boolean var41;
         label175: {
            this.britvaSyncAutoBuyButton();
            local5_3_m7091e82c3731650d = AucHelper.INSTANCE.get().storageLotPrices.getValue();
            if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
               BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
               if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")
                  && !this.title.getString().contains("Аукцион")
                  && !this.title.getString().contains("Категории")
                  && !this.title.getString().contains("Незер")
                  && !this.title.getString().contains("Хранилище")
                  && !this.title.getString().contains("0a1B1C2z2F")
                  && !this.title.getString().contains("Выбор категории")
                  && !this.title.getString().contains("Категория:")
                  && !(this.menu instanceof MerchantMenu)) {
                  var41 = true;
                  break label175;
               }
            }

            var41 = false;
         }

         boolean local6_6_m7091e82c3731650d = var41;
         float local7_7_m7091e82c3731650d = 1.0F;
         if (local6_6_m7091e82c3731650d) {
            this.openAnim.update();
            local7_7_m7091e82c3731650d = 0.6F + this.openAnim.floatValue() * 0.4F;
            if (this.closing && this.openAnim.floatValue() <= 0.31F) {
               this.closing = false;
               this.minecraft.player.closeContainer();
               super.onClose();
               return;
            }
         }

         if (!this.kreckere && this.title.getString().contains("Хранилище") && !this.title.getString().contains("Клан")) {
            this.kreckere = true;
            this.addRenderableWidget(this.buttonautoresell);
         }

         if (!this.krecker
            && (
               this.title.getString().contains("Аукцион")
                  || this.title.getString().contains("Категория")
                  || this.title.getString().contains("Поиск")
                  || this.title.getString().startsWith("☃") && this.title.getString().contains("П:")
            )) {
            this.krecker = true;
            this.addRenderableWidget(this.button);
         }

         this.britvaFixEggEditor();
         if (this.inlinePriceEditor != null) {
            this.inlinePriceEditor.render(arg0_m7091e82c3731650d, arg1_m7091e82c3731650d, arg2_m7091e82c3731650d, arg3_m7091e82c3731650d);
         }

         if (this.britvaSearch != null) {
            this.britvaSearch.render(arg0_m7091e82c3731650d, arg1_m7091e82c3731650d, arg2_m7091e82c3731650d, arg3_m7091e82c3731650d);
         }

         int local8_14_m7091e82c3731650d = this.leftPos;
         int local9_15_m7091e82c3731650d = this.topPos;
         if (local6_6_m7091e82c3731650d) {
            float local10_16_m7091e82c3731650d = this.width / 2.0F;
            float local11_17_m7091e82c3731650d = this.height / 2.0F;
            arg0_m7091e82c3731650d.pose().pushPose();
            arg0_m7091e82c3731650d.pose().translate(local10_16_m7091e82c3731650d, local11_17_m7091e82c3731650d, 0.0F);
            arg0_m7091e82c3731650d.pose().scale(local7_7_m7091e82c3731650d, local7_7_m7091e82c3731650d, 1.0F);
            arg0_m7091e82c3731650d.pose().translate(-local10_16_m7091e82c3731650d, -local11_17_m7091e82c3731650d, 0.0F);
         }

         super.render(arg0_m7091e82c3731650d, arg1_m7091e82c3731650d, arg2_m7091e82c3731650d, arg3_m7091e82c3731650d);
         if (!this.title.getString().toLowerCase().contains("хранилище") && !this.title.getString().contains("Клан")) {
            BritvaClient.autoResellEnabled = false;
         }

         if (BritvaClient.autoResellEnabled) {
            String local10_20_m7091e82c3731650d = "Время до реселла: ";
            String local11_21_m7091e82c3731650d = (this.timerfour.elapsedMillis() - (61000 + this.rank)) / 1000L + " сек.";
            int local12_22_m7091e82c3731650d = this.font.width(local10_20_m7091e82c3731650d) + this.font.width(local11_21_m7091e82c3731650d.replace("-", ""));
            int local13_23_m7091e82c3731650d = this.leftPos + (this.imageWidth - local12_22_m7091e82c3731650d) / 2;
            boolean local14_24_m7091e82c3731650d = sg.SessionResourcePackState.isAccepted();
            int local15_25_m7091e82c3731650d = this.topPos - 12;
            int local16_28_m7091e82c3731650d = arg0_m7091e82c3731650d.drawString(
               this.font,
               local10_20_m7091e82c3731650d,
               local13_23_m7091e82c3731650d,
               local14_24_m7091e82c3731650d ? local15_25_m7091e82c3731650d - 31 : local15_25_m7091e82c3731650d,
               16777215
            );
            arg0_m7091e82c3731650d.drawString(
               this.font,
               local11_21_m7091e82c3731650d.replace("-", ""),
               local16_28_m7091e82c3731650d,
               local14_24_m7091e82c3731650d ? local15_25_m7091e82c3731650d - 31 : local15_25_m7091e82c3731650d,
               -16711936
            );
         } else if (local5_3_m7091e82c3731650d && this.title.getString().contains("Хранилище") && !this.title.getString().contains("Клан")) {
            long local10_33_m7091e82c3731650d = System.currentTimeMillis();
            if (local10_33_m7091e82c3731650d - britvaLastCalc >= 1000L) {
               long local12_34_m7091e82c3731650d = this.britvaCalcLotsPrice();
               britvaTargetPrice = local12_34_m7091e82c3731650d;
               britvaLastCalc = local10_33_m7091e82c3731650d;
               if (!britvaInitialized) {
                  britvaDisplayedPrice = britvaTargetPrice;
                  britvaInitialized = true;
               }
            }

            float local12_36_m7091e82c3731650d = (float)(local10_33_m7091e82c3731650d - britvaLastFrame) / 1000.0F;
            britvaLastFrame = local10_33_m7091e82c3731650d;
            double local13_37_m7091e82c3731650d = britvaTargetPrice - britvaDisplayedPrice;
            if (Math.abs(local13_37_m7091e82c3731650d) < 1.0) {
               britvaDisplayedPrice = britvaTargetPrice;
            } else {
               britvaDisplayedPrice = britvaDisplayedPrice + local13_37_m7091e82c3731650d * Math.min(1.0F, local12_36_m7091e82c3731650d * 18.0F);
            }

            long local15_40_m7091e82c3731650d = Math.round(britvaDisplayedPrice);
            String local17_41_m7091e82c3731650d = "Цена всех лотов: ";
            String local18_42_m7091e82c3731650d = this.britvaFormat(local15_40_m7091e82c3731650d);
            int local19_43_m7091e82c3731650d = this.font.width(local17_41_m7091e82c3731650d) + this.font.width(local18_42_m7091e82c3731650d);
            int local20_44_m7091e82c3731650d = this.leftPos + (this.imageWidth - local19_43_m7091e82c3731650d) / 2;
            boolean local21_45_m7091e82c3731650d = sg.SessionResourcePackState.isAccepted();
            int local22_46_m7091e82c3731650d = this.topPos - 12;
            int local23_49_m7091e82c3731650d = arg0_m7091e82c3731650d.drawString(
               this.font,
               local17_41_m7091e82c3731650d,
               local20_44_m7091e82c3731650d,
               local21_45_m7091e82c3731650d ? local22_46_m7091e82c3731650d - 31 : local22_46_m7091e82c3731650d,
               16777215
            );
            arg0_m7091e82c3731650d.drawString(
               this.font,
               local18_42_m7091e82c3731650d,
               local23_49_m7091e82c3731650d,
               local21_45_m7091e82c3731650d ? local22_46_m7091e82c3731650d - 31 : local22_46_m7091e82c3731650d,
               -16711936
            );
         }

         arg0_m7091e82c3731650d.pose().pushPose();
         arg0_m7091e82c3731650d.pose().translate(local8_14_m7091e82c3731650d, local9_15_m7091e82c3731650d, 0.0F);
         Slot local10_53_m7091e82c3731650d = this.hoveredSlot;
         this.hoveredSlot = this.getHoveredSlot(arg1_m7091e82c3731650d, arg2_m7091e82c3731650d);
         this.renderSlotHighlightBack(arg0_m7091e82c3731650d);
         this.renderSlots(arg0_m7091e82c3731650d);
         this.renderSlotHighlightFront(arg0_m7091e82c3731650d);
         if (local10_53_m7091e82c3731650d != null && local10_53_m7091e82c3731650d != this.hoveredSlot) {
            this.onStopHovering(local10_53_m7091e82c3731650d);
         }

         this.renderLabels(arg0_m7091e82c3731650d, arg1_m7091e82c3731650d, arg2_m7091e82c3731650d);
         ItemStack local11_57_m7091e82c3731650d = this.draggingItem.isEmpty() ? this.menu.getCarried() : this.draggingItem;
         if (!local11_57_m7091e82c3731650d.isEmpty()) {
            int local12_58_m7091e82c3731650d = 8;
            int local13_61_m7091e82c3731650d = this.draggingItem.isEmpty() ? 8 : 16;
            String local14_62_m7091e82c3731650d = null;
            if (!this.draggingItem.isEmpty() && this.isSplittingStack) {
               local11_57_m7091e82c3731650d = local11_57_m7091e82c3731650d.copyWithCount(Mth.ceil(local11_57_m7091e82c3731650d.getCount() / 2.0F));
            } else if (this.isQuickCrafting && this.quickCraftSlots.size() > 1) {
               local11_57_m7091e82c3731650d = local11_57_m7091e82c3731650d.copyWithCount(this.quickCraftingRemainder);
               if (local11_57_m7091e82c3731650d.isEmpty()) {
                  local14_62_m7091e82c3731650d = ChatFormatting.YELLOW + "0";
               }
            }

            this.renderFloatingItem(
               arg0_m7091e82c3731650d,
               local11_57_m7091e82c3731650d,
               arg1_m7091e82c3731650d - local8_14_m7091e82c3731650d - 8,
               arg2_m7091e82c3731650d - local9_15_m7091e82c3731650d - local13_61_m7091e82c3731650d,
               local14_62_m7091e82c3731650d
            );
         }

         if (!this.snapbackItem.isEmpty()) {
            float local12_66_m7091e82c3731650d = (float)(Util.getMillis() - this.snapbackTime) / 100.0F;
            if (local12_66_m7091e82c3731650d >= 1.0F) {
               local12_66_m7091e82c3731650d = 1.0F;
               this.snapbackItem = ItemStack.EMPTY;
            }

            int local13_68_m7091e82c3731650d = this.snapbackEnd.x - this.snapbackStartX;
            int local14_69_m7091e82c3731650d = this.snapbackEnd.y - this.snapbackStartY;
            int local15_70_m7091e82c3731650d = this.snapbackStartX + (int)(local13_68_m7091e82c3731650d * local12_66_m7091e82c3731650d);
            int local16_71_m7091e82c3731650d = this.snapbackStartY + (int)(local14_69_m7091e82c3731650d * local12_66_m7091e82c3731650d);
            this.renderFloatingItem(arg0_m7091e82c3731650d, this.snapbackItem, local15_70_m7091e82c3731650d, local16_71_m7091e82c3731650d, null);
         }

         arg0_m7091e82c3731650d.pose().popPose();
         if (local6_6_m7091e82c3731650d) {
            arg0_m7091e82c3731650d.pose().popPose();
         }
      }
   }

   @Override
   public boolean keyPressed(int arg0_m4bffdf2fdf4c4193, int arg1_m4bffdf2fdf4c4193, int arg2_m4bffdf2fdf4c4193) {
      if (this.britvaSearch != null && this.britvaSearch.isFocused()) {
         return this.britvaSearch.keyPressed(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193, arg2_m4bffdf2fdf4c4193) ? true : true;
      }

      if (this.inlinePriceEditor != null && this.inlinePriceEditor.isVisible()) {
         if (this.inlinePriceEditor.keyPressed(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193, arg2_m4bffdf2fdf4c4193)) {
            return true;
         }

         if (arg0_m4bffdf2fdf4c4193 != 256 && arg0_m4bffdf2fdf4c4193 != 69) {
            return false;
         }

         this.minecraft.player.closeContainer();
         return true;
      } else {
         if (super.keyPressed(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193, arg2_m4bffdf2fdf4c4193)) {
            return true;
         }

         if (this.minecraft.options.keyInventory.matches(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193)) {
            this.onClose();
            return true;
         }

         this.checkHotbarKeyPressed(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193);
         if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
            if (this.minecraft.options.keyPickItem.matches(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193)) {
               this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 0, ClickType.CLONE);
            } else if (this.minecraft.options.keyDrop.matches(arg0_m4bffdf2fdf4c4193, arg1_m4bffdf2fdf4c4193)) {
               if (ItemScroller.INSTANCE.get().isActiveForPrimarySession() && hasShiftDown() && hasControlDown()) {
                  ItemStack local4_10_m4bffdf2fdf4c4193 = this.hoveredSlot.getItem();
                  List<Integer> local5_11_m4bffdf2fdf4c4193 = Lists.newArrayList();

                  for (int local6_12_m4bffdf2fdf4c4193 = 0; local6_12_m4bffdf2fdf4c4193 < this.menu.slots.size(); local6_12_m4bffdf2fdf4c4193++) {
                     ItemStack local7_13_m4bffdf2fdf4c4193 = this.menu.getSlot(local6_12_m4bffdf2fdf4c4193).getItem();
                     if (local7_13_m4bffdf2fdf4c4193.getItem().equals(local4_10_m4bffdf2fdf4c4193.getItem())) {
                        local5_11_m4bffdf2fdf4c4193.add(local6_12_m4bffdf2fdf4c4193);
                     }
                  }

                  local5_11_m4bffdf2fdf4c4193.forEach(
                     arg0_m32774aa4a43de42e -> this.minecraft
                        .gameMode
                        .handleInventoryMouseClick(this.menu.containerId, arg0_m32774aa4a43de42e, 1, ClickType.THROW, this.minecraft.player)
                  );
                  return true;
               }

               this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, hasControlDown() ? 1 : 0, ClickType.THROW);
            }
         }

         return true;
      }
   }

   @Override
   public boolean mouseClicked(double arg0_ma31d56f59bfe810f, double arg1_ma31d56f59bfe810f, int arg2_ma31d56f59bfe810f) {
      if (this.britvaSearch != null && this.britvaSearch.mouseClicked(arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f)) {
         return true;
      }

      if (this.inlinePriceEditor != null && this.inlinePriceEditor.mouseClicked(arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f)) {
         return true;
      }

      if (this.kreckere
         && this.buttonautoresell != null
         && this.buttonautoresell.mouseClicked(arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f)) {
         BritvaClient.autoResellEnabled = !BritvaClient.autoResellEnabled;
         String local6_7_ma31d56f59bfe810f = "AutoResell: " + (BritvaClient.autoResellEnabled ? ChatFormatting.GREEN + "активен" : ChatFormatting.RED + "нeактивен");
         this.buttonautoresell.setMessage(Component.literal(local6_7_ma31d56f59bfe810f));
         this.buttonautoresell.x = this.width / 2 - (this.btnOffset + this.font.width(local6_7_ma31d56f59bfe810f) + this.btnOffset) / 2;
         this.buttonautoresell.setWidth(this.btnOffset + this.font.width(local6_7_ma31d56f59bfe810f) + this.btnOffset);
      }

      if (this.krecker && this.button != null && this.button.mouseClicked(arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f)) {
         BotSessionManager.getInstance().toggleControlledSessionModule(AutoBuy.INSTANCE.get());
         AutoBuy.INSTANCE.get().resetAuctionState();
         String local6_11_ma31d56f59bfe810f = "AutoBuy: "
            + (BotSessionManager.getInstance().isModuleActiveForControlledSession(AutoBuy.INSTANCE.get()) ? ChatFormatting.GREEN + "активен" : ChatFormatting.RED + "нeактивен");
         this.button.setMessage(Component.literal(local6_11_ma31d56f59bfe810f));
         this.button.x = this.width / 2 - (this.btnOffset + this.font.width(local6_11_ma31d56f59bfe810f) + this.btnOffset) / 2;
         this.button.setWidth(this.btnOffset + this.font.width(local6_11_ma31d56f59bfe810f) + this.btnOffset);
      }

      if (super.mouseClicked(arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f)) {
         return true;
      }

      boolean local6_16_ma31d56f59bfe810f = this.minecraft.options.keyPickItem.matchesMouse(arg2_ma31d56f59bfe810f)
         && this.minecraft.gameMode.hasInfiniteItems();
      Slot local7_17_ma31d56f59bfe810f = this.getHoveredSlot(arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f);
      long local8_18_ma31d56f59bfe810f = Util.getMillis();
      this.doubleclick = this.lastClickSlot == local7_17_ma31d56f59bfe810f
         && local8_18_ma31d56f59bfe810f - this.lastClickTime < 250L
         && this.lastClickButton == arg2_ma31d56f59bfe810f;
      this.skipNextRelease = false;
      if (arg2_ma31d56f59bfe810f != 0 && arg2_ma31d56f59bfe810f != 1 && !local6_16_ma31d56f59bfe810f) {
         this.checkHotbarMouseClicked(arg2_ma31d56f59bfe810f);
      } else {
         int local10_22_ma31d56f59bfe810f = this.leftPos;
         int local11_23_ma31d56f59bfe810f = this.topPos;
         boolean local12_24_ma31d56f59bfe810f = this.hasClickedOutside(
            arg0_ma31d56f59bfe810f, arg1_ma31d56f59bfe810f, local10_22_ma31d56f59bfe810f, local11_23_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f
         );
         int local13_25_ma31d56f59bfe810f = -1;
         if (local7_17_ma31d56f59bfe810f != null) {
            local13_25_ma31d56f59bfe810f = local7_17_ma31d56f59bfe810f.index;
         }

         if (local12_24_ma31d56f59bfe810f) {
            local13_25_ma31d56f59bfe810f = -999;
         }

         if (this.minecraft.options.touchscreen().get() && local12_24_ma31d56f59bfe810f && this.menu.getCarried().isEmpty()) {
            this.onClose();
            return true;
         }

         if (local13_25_ma31d56f59bfe810f != -1) {
            if (this.minecraft.options.touchscreen().get()) {
               if (local7_17_ma31d56f59bfe810f != null && local7_17_ma31d56f59bfe810f.hasItem()) {
                  this.clickedSlot = local7_17_ma31d56f59bfe810f;
                  this.draggingItem = ItemStack.EMPTY;
                  this.isSplittingStack = arg2_ma31d56f59bfe810f == 1;
               } else {
                  this.clickedSlot = null;
               }
            } else if (!this.isQuickCrafting) {
               if (this.menu.getCarried().isEmpty()) {
                  if (local6_16_ma31d56f59bfe810f) {
                     this.slotClicked(local7_17_ma31d56f59bfe810f, local13_25_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f, ClickType.CLONE);
                  } else {
                     boolean local14_37_ma31d56f59bfe810f = local13_25_ma31d56f59bfe810f != -999
                        && (
                           InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 340)
                              || InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 344)
                        );
                     ClickType local15_38_ma31d56f59bfe810f = ClickType.PICKUP;
                     if (local14_37_ma31d56f59bfe810f) {
                        this.lastQuickMoved = local7_17_ma31d56f59bfe810f != null && local7_17_ma31d56f59bfe810f.hasItem()
                           ? local7_17_ma31d56f59bfe810f.getItem().copy()
                           : ItemStack.EMPTY;
                        local15_38_ma31d56f59bfe810f = ClickType.QUICK_MOVE;
                     } else if (local13_25_ma31d56f59bfe810f == -999) {
                        local15_38_ma31d56f59bfe810f = ClickType.THROW;
                     }

                     this.slotClicked(local7_17_ma31d56f59bfe810f, local13_25_ma31d56f59bfe810f, arg2_ma31d56f59bfe810f, local15_38_ma31d56f59bfe810f);
                  }

                  this.skipNextRelease = true;
               } else {
                  this.isQuickCrafting = true;
                  this.quickCraftingButton = arg2_ma31d56f59bfe810f;
                  this.quickCraftSlots.clear();
                  if (arg2_ma31d56f59bfe810f == 0) {
                     this.quickCraftingType = 0;
                  } else if (arg2_ma31d56f59bfe810f == 1) {
                     this.quickCraftingType = 1;
                  } else if (local6_16_ma31d56f59bfe810f) {
                     this.quickCraftingType = 2;
                  }
               }
            }
         }
      }

      this.lastClickSlot = local7_17_ma31d56f59bfe810f;
      this.lastClickTime = local8_18_ma31d56f59bfe810f;
      this.lastClickButton = arg2_ma31d56f59bfe810f;
      return true;
   }

   private void onStopHovering(Slot arg0_me965b63e5a3da7c0) {
      if (arg0_me965b63e5a3da7c0.hasItem()) {
         for (ItemSlotMouseAction local3_2_me965b63e5a3da7c0 : this.itemSlotMouseActions) {
            if (local3_2_me965b63e5a3da7c0.matches(arg0_me965b63e5a3da7c0)) {
               local3_2_me965b63e5a3da7c0.onStopHovering(arg0_me965b63e5a3da7c0);
            }
         }
      }
   }

   private void checkHotbarMouseClicked(int arg0_m0c53b53b78700af3) {
      if (this.hoveredSlot != null && this.menu.getCarried().isEmpty()) {
         if (this.minecraft.options.keySwapOffhand.matchesMouse(arg0_m0c53b53b78700af3)) {
            this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, 40, ClickType.SWAP);
            return;
         }

         for (int local2_2_m0c53b53b78700af3 = 0; local2_2_m0c53b53b78700af3 < 9; local2_2_m0c53b53b78700af3++) {
            if (this.minecraft.options.keyHotbarSlots[local2_2_m0c53b53b78700af3].matchesMouse(arg0_m0c53b53b78700af3)) {
               this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, local2_2_m0c53b53b78700af3, ClickType.SWAP);
            }
         }
      }
   }

   private void renderSlotHighlightFront(GuiGraphics arg0_m7d577b2e4f4d13e3) {
      if (this.hoveredSlot != null && this.hoveredSlot.isHighlightable()) {
         arg0_m7d577b2e4f4d13e3.blitSprite(RenderType::guiTexturedOverlay, SLOT_HIGHLIGHT_FRONT_SPRITE, this.hoveredSlot.x - 4, this.hoveredSlot.y - 4, 24, 24);
      }
   }

   @Override
   public boolean mouseDragged(
      double arg0_mf90f8f8dc2c63bde, double arg1_mf90f8f8dc2c63bde, int arg2_mf90f8f8dc2c63bde, double arg3_mf90f8f8dc2c63bde, double arg4_mf90f8f8dc2c63bde
   ) {
      if (this.inlinePriceEditor != null
         && this.inlinePriceEditor.mouseDragged(arg0_mf90f8f8dc2c63bde, arg1_mf90f8f8dc2c63bde, arg2_mf90f8f8dc2c63bde, arg3_mf90f8f8dc2c63bde, arg4_mf90f8f8dc2c63bde)) {
         return true;
      }

      Slot local10_2_mf90f8f8dc2c63bde = this.getHoveredSlot(arg0_mf90f8f8dc2c63bde, arg1_mf90f8f8dc2c63bde);
      ItemStack local11_3_mf90f8f8dc2c63bde = this.menu.getCarried();
      if (this.clickedSlot != null && this.minecraft.options.touchscreen().get()) {
         if (arg2_mf90f8f8dc2c63bde == 0 || arg2_mf90f8f8dc2c63bde == 1) {
            if (this.draggingItem.isEmpty()) {
               if (local10_2_mf90f8f8dc2c63bde != this.clickedSlot && !this.clickedSlot.getItem().isEmpty()) {
                  this.draggingItem = this.clickedSlot.getItem().copy();
               }
            } else if (this.draggingItem.getCount() > 1
               && local10_2_mf90f8f8dc2c63bde != null
               && AbstractContainerMenu.canItemQuickReplace(local10_2_mf90f8f8dc2c63bde, this.draggingItem, false)) {
               long local12_6_mf90f8f8dc2c63bde = Util.getMillis();
               if (this.quickdropSlot == local10_2_mf90f8f8dc2c63bde) {
                  if (local12_6_mf90f8f8dc2c63bde - this.quickdropTime > 500L) {
                     this.slotClicked(this.clickedSlot, this.clickedSlot.index, 0, ClickType.PICKUP);
                     this.slotClicked(local10_2_mf90f8f8dc2c63bde, local10_2_mf90f8f8dc2c63bde.index, 1, ClickType.PICKUP);
                     this.slotClicked(this.clickedSlot, this.clickedSlot.index, 0, ClickType.PICKUP);
                     this.quickdropTime = local12_6_mf90f8f8dc2c63bde + 750L;
                     this.draggingItem.shrink(1);
                  }
               } else {
                  this.quickdropSlot = local10_2_mf90f8f8dc2c63bde;
                  this.quickdropTime = local12_6_mf90f8f8dc2c63bde;
               }
            }
         }
      } else if (this.isQuickCrafting
         && local10_2_mf90f8f8dc2c63bde != null
         && !local11_3_mf90f8f8dc2c63bde.isEmpty()
         && (local11_3_mf90f8f8dc2c63bde.getCount() > this.quickCraftSlots.size() || this.quickCraftingType == 2)
         && AbstractContainerMenu.canItemQuickReplace(local10_2_mf90f8f8dc2c63bde, local11_3_mf90f8f8dc2c63bde, true)
         && local10_2_mf90f8f8dc2c63bde.mayPlace(local11_3_mf90f8f8dc2c63bde)
         && this.menu.canDragTo(local10_2_mf90f8f8dc2c63bde)) {
         this.quickCraftSlots.add(local10_2_mf90f8f8dc2c63bde);
         this.recalculateQuickCraftRemaining();
      }

      return true;
   }

   protected void slotClicked(Slot arg0_m7a5088c1c68db3c7, int arg1_m7a5088c1c68db3c7, int arg2_m7a5088c1c68db3c7, ClickType arg3_m7a5088c1c68db3c7) {
      if (arg0_m7a5088c1c68db3c7 != null) {
         arg1_m7a5088c1c68db3c7 = arg0_m7a5088c1c68db3c7.index;
      }

      this.onMouseClickAction(arg0_m7a5088c1c68db3c7, arg3_m7a5088c1c68db3c7);
      this.minecraft
         .gameMode
         .handleInventoryMouseClick(this.menu.containerId, arg1_m7a5088c1c68db3c7, arg2_m7a5088c1c68db3c7, arg3_m7a5088c1c68db3c7, this.minecraft.player);
   }

   private void britvaFixEggEditor() {
      if (!this.britvaEggChecked && this.inlinePriceEditor != null && this.inlinePriceEditor.isVisible()) {
         String local1_3_mb2ec2ea63511b062 = this.inlinePriceEditor.getItemName();
         if ("Яйцо призыва крестьянина".equals(local1_3_mb2ec2ea63511b062) || "Яйцо призыва зомби-крестьянина".equals(local1_3_mb2ec2ea63511b062)) {
            if (this.menu instanceof ChestMenu local2_5_mb2ec2ea63511b062) {
               String local3_8_mb2ec2ea63511b062 = sg.AuctionItemNames.detectSpawnEggItem(local2_5_mb2ec2ea63511b062.getContainer());
               if (local3_8_mb2ec2ea63511b062 != null) {
                  if (!this.inlinePriceEditor.hasFocusedInput()) {
                     this.britvaEggChecked = true;
                     this.britvaEggResolved = local3_8_mb2ec2ea63511b062;
                     if (!local3_8_mb2ec2ea63511b062.equals(local1_3_mb2ec2ea63511b062)) {
                        this.showPriceEditor(local3_8_mb2ec2ea63511b062);
                     }
                  }
               }
            }
         }
      }
   }
}

package net.minecraft.client.gui.screens.inventory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.SessionSearchTrees;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CreativeModeInventoryScreen extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
   private static final ResourceLocation SCROLLER_SPRITE = ResourceLocation.withDefaultNamespace("container/creative_inventory/scroller");
   private static final ResourceLocation SCROLLER_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("container/creative_inventory/scroller_disabled");
   private static final ResourceLocation[] UNSELECTED_TOP_TABS = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_1"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_2"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_3"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_4"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_5"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_6"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_unselected_7")
   };
   private static final ResourceLocation[] SELECTED_TOP_TABS = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_1"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_2"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_3"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_4"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_5"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_6"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_top_selected_7")
   };
   private static final ResourceLocation[] UNSELECTED_BOTTOM_TABS = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_1"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_2"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_3"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_4"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_5"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_6"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_unselected_7")
   };
   private static final ResourceLocation[] SELECTED_BOTTOM_TABS = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_1"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_2"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_3"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_4"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_5"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_6"),
      ResourceLocation.withDefaultNamespace("container/creative_inventory/tab_bottom_selected_7")
   };
   private static final int NUM_ROWS = 5;
   private static final int NUM_COLS = 9;
   private static final int TAB_WIDTH = 26;
   private static final int TAB_HEIGHT = 32;
   private static final int SCROLLER_WIDTH = 12;
   private static final int SCROLLER_HEIGHT = 15;
   static final SimpleContainer CONTAINER = new SimpleContainer(45);
   private static final Component TRASH_SLOT_TOOLTIP = Component.translatable("inventory.binSlot");
   private static final int TEXT_COLOR = 16777215;
   private static CreativeModeTab selectedTab = CreativeModeTabs.getDefaultTab();
   private float scrollOffs;
   private boolean scrolling;
   private EditBox searchBox;
   @Nullable
   private List<Slot> originalSlots;
   @Nullable
   private Slot destroyItemSlot;
   private CreativeInventoryListener listener;
   private boolean ignoreTextInput;
   private boolean hasClickedOutside;
   private final Set<TagKey<Item>> visibleTags = new HashSet<>();
   private final boolean displayOperatorCreativeTab;
   private final EffectsInInventory effects;

   private void selectTab(CreativeModeTab arg0_m2e50402ad49db891) {
      CreativeModeTab local2_1_m2e50402ad49db891 = selectedTab;
      selectedTab = arg0_m2e50402ad49db891;
      this.quickCraftSlots.clear();
      this.menu.items.clear();
      this.clearDraggingState();
      if (selectedTab.getType() == CreativeModeTab.Type.HOTBAR) {
         HotbarManager local3_2_m2e50402ad49db891 = this.minecraft.getHotbarManager();

         for (int local4_3_m2e50402ad49db891 = 0; local4_3_m2e50402ad49db891 < 9; local4_3_m2e50402ad49db891++) {
            Hotbar local5_4_m2e50402ad49db891 = local3_2_m2e50402ad49db891.get(local4_3_m2e50402ad49db891);
            if (local5_4_m2e50402ad49db891.isEmpty()) {
               for (int local6_5_m2e50402ad49db891 = 0; local6_5_m2e50402ad49db891 < 9; local6_5_m2e50402ad49db891++) {
                  if (local6_5_m2e50402ad49db891 == local4_3_m2e50402ad49db891) {
                     ItemStack local7_6_m2e50402ad49db891 = new ItemStack(Items.PAPER);
                     local7_6_m2e50402ad49db891.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
                     Component local8_7_m2e50402ad49db891 = this.minecraft.options.keyHotbarSlots[local4_3_m2e50402ad49db891].getTranslatedKeyMessage();
                     Component local9_8_m2e50402ad49db891 = this.minecraft.options.keySaveHotbarActivator.getTranslatedKeyMessage();
                     local7_6_m2e50402ad49db891.set(
                        DataComponents.ITEM_NAME, Component.translatable("inventory.hotbarInfo", local9_8_m2e50402ad49db891, local8_7_m2e50402ad49db891)
                     );
                     this.menu.items.add(local7_6_m2e50402ad49db891);
                  } else {
                     this.menu.items.add(ItemStack.EMPTY);
                  }
               }
            } else {
               this.menu.items.addAll(local5_4_m2e50402ad49db891.load(this.minecraft.level.registryAccess()));
            }
         }
      } else if (selectedTab.getType() == CreativeModeTab.Type.CATEGORY) {
         this.menu.items.addAll(selectedTab.getDisplayItems());
      }

      if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
         AbstractContainerMenu local3_18_m2e50402ad49db891 = this.minecraft.player.inventoryMenu;
         if (this.originalSlots == null) {
            this.originalSlots = ImmutableList.copyOf(this.menu.slots);
         }

         this.menu.slots.clear();

         for (int local4_20_m2e50402ad49db891 = 0; local4_20_m2e50402ad49db891 < local3_18_m2e50402ad49db891.slots.size(); local4_20_m2e50402ad49db891++) {
            int local5_24_m2e50402ad49db891;
            int local6_25_m2e50402ad49db891;
            if (local4_20_m2e50402ad49db891 >= 5 && local4_20_m2e50402ad49db891 < 9) {
               int local7_21_m2e50402ad49db891 = local4_20_m2e50402ad49db891 - 5;
               int local8_22_m2e50402ad49db891 = local7_21_m2e50402ad49db891 / 2;
               int local9_23_m2e50402ad49db891 = local7_21_m2e50402ad49db891 % 2;
               local5_24_m2e50402ad49db891 = 54 + local8_22_m2e50402ad49db891 * 54;
               local6_25_m2e50402ad49db891 = 6 + local9_23_m2e50402ad49db891 * 27;
            } else if (local4_20_m2e50402ad49db891 >= 0 && local4_20_m2e50402ad49db891 < 5) {
               local5_24_m2e50402ad49db891 = -2000;
               local6_25_m2e50402ad49db891 = -2000;
            } else if (local4_20_m2e50402ad49db891 == 45) {
               local5_24_m2e50402ad49db891 = 35;
               local6_25_m2e50402ad49db891 = 20;
            } else {
               int local7_33_m2e50402ad49db891 = local4_20_m2e50402ad49db891 - 9;
               int local8_34_m2e50402ad49db891 = local7_33_m2e50402ad49db891 % 9;
               int local9_35_m2e50402ad49db891 = local7_33_m2e50402ad49db891 / 9;
               local5_24_m2e50402ad49db891 = 9 + local8_34_m2e50402ad49db891 * 18;
               if (local4_20_m2e50402ad49db891 >= 36) {
                  local6_25_m2e50402ad49db891 = 112;
               } else {
                  local6_25_m2e50402ad49db891 = 54 + local9_35_m2e50402ad49db891 * 18;
               }
            }

            Slot local7_40_m2e50402ad49db891 = new CreativeModeInventoryScreen.SlotWrapper(
               local3_18_m2e50402ad49db891.slots.get(local4_20_m2e50402ad49db891),
               local4_20_m2e50402ad49db891,
               local5_24_m2e50402ad49db891,
               local6_25_m2e50402ad49db891
            );
            this.menu.slots.add(local7_40_m2e50402ad49db891);
         }

         this.destroyItemSlot = new Slot(CONTAINER, 0, 173, 112);
         this.menu.slots.add(this.destroyItemSlot);
      } else if (local2_1_m2e50402ad49db891.getType() == CreativeModeTab.Type.INVENTORY) {
         this.menu.slots.clear();
         this.menu.slots.addAll(this.originalSlots);
         this.originalSlots = null;
      }

      if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
         this.searchBox.setVisible(true);
         this.searchBox.setCanLoseFocus(false);
         this.searchBox.setFocused(true);
         if (local2_1_m2e50402ad49db891 != arg0_m2e50402ad49db891) {
            this.searchBox.setValue("");
         }

         this.refreshSearchResults();
      } else {
         this.searchBox.setVisible(false);
         this.searchBox.setCanLoseFocus(true);
         this.searchBox.setFocused(false);
         this.searchBox.setValue("");
      }

      this.scrollOffs = 0.0F;
      this.menu.scrollTo(0.0F);
   }

   @Override
   public boolean keyPressed(int arg0_m50cdf5a55a12f002, int arg1_m50cdf5a55a12f002, int arg2_m50cdf5a55a12f002) {
      this.ignoreTextInput = false;
      if (selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
         if (this.minecraft.options.keyChat.matches(arg0_m50cdf5a55a12f002, arg1_m50cdf5a55a12f002)) {
            this.ignoreTextInput = true;
            this.selectTab(CreativeModeTabs.searchTab());
            return true;
         } else {
            return super.keyPressed(arg0_m50cdf5a55a12f002, arg1_m50cdf5a55a12f002, arg2_m50cdf5a55a12f002);
         }
      } else {
         boolean local4_6_m50cdf5a55a12f002 = !this.isCreativeSlot(this.hoveredSlot) || this.hoveredSlot.hasItem();
         boolean local5_7_m50cdf5a55a12f002 = InputConstants.getKey(arg0_m50cdf5a55a12f002, arg1_m50cdf5a55a12f002).getNumericKeyValue().isPresent();
         if (local4_6_m50cdf5a55a12f002 && local5_7_m50cdf5a55a12f002 && this.checkHotbarKeyPressed(arg0_m50cdf5a55a12f002, arg1_m50cdf5a55a12f002)) {
            this.ignoreTextInput = true;
            return true;
         }

         String local6_9_m50cdf5a55a12f002 = this.searchBox.getValue();
         if (this.searchBox.keyPressed(arg0_m50cdf5a55a12f002, arg1_m50cdf5a55a12f002, arg2_m50cdf5a55a12f002)) {
            if (!Objects.equals(local6_9_m50cdf5a55a12f002, this.searchBox.getValue())) {
               this.refreshSearchResults();
            }

            return true;
         } else {
            return this.searchBox.isFocused() && this.searchBox.isVisible() && arg0_m50cdf5a55a12f002 != 256
               ? true
               : super.keyPressed(arg0_m50cdf5a55a12f002, arg1_m50cdf5a55a12f002, arg2_m50cdf5a55a12f002);
         }
      }
   }

   private void refreshSearchResults() {
      this.menu.items.clear();
      this.visibleTags.clear();
      String local1_1_mb3e89c3c087d83e2 = this.searchBox.getValue();
      if (local1_1_mb3e89c3c087d83e2.isEmpty()) {
         this.menu.items.addAll(selectedTab.getDisplayItems());
      } else {
         ClientPacketListener local2_3_mb3e89c3c087d83e2 = this.minecraft.getConnection();
         if (local2_3_mb3e89c3c087d83e2 != null) {
            SessionSearchTrees local3_4_mb3e89c3c087d83e2 = local2_3_mb3e89c3c087d83e2.searchTrees();
            SearchTree<ItemStack> local4_5_mb3e89c3c087d83e2;
            if (local1_1_mb3e89c3c087d83e2.startsWith("#")) {
               local1_1_mb3e89c3c087d83e2 = local1_1_mb3e89c3c087d83e2.substring(1);
               local4_5_mb3e89c3c087d83e2 = local3_4_mb3e89c3c087d83e2.creativeTagSearch();
               this.updateVisibleTags(local1_1_mb3e89c3c087d83e2);
            } else {
               local4_5_mb3e89c3c087d83e2 = local3_4_mb3e89c3c087d83e2.creativeNameSearch();
            }

            this.menu.items.addAll(local4_5_mb3e89c3c087d83e2.search(local1_1_mb3e89c3c087d83e2.toLowerCase(Locale.ROOT)));
         }
      }

      this.scrollOffs = 0.0F;
      this.menu.scrollTo(0.0F);
   }

   private int getTabX(CreativeModeTab arg0_ma97b05c370cfade1) {
      int local2_1_ma97b05c370cfade1 = arg0_ma97b05c370cfade1.column();
      int local3_2_ma97b05c370cfade1 = 27;
      int local4_3_ma97b05c370cfade1 = 27 * local2_1_ma97b05c370cfade1;
      if (arg0_ma97b05c370cfade1.isAlignedRight()) {
         local4_3_ma97b05c370cfade1 = this.imageWidth - 27 * (7 - local2_1_ma97b05c370cfade1) + 1;
      }

      return local4_3_ma97b05c370cfade1;
   }

   @Override
   public boolean mouseScrolled(double arg0_mc94de911469a244f, double arg1_mc94de911469a244f, double arg2_mc94de911469a244f, double arg3_mc94de911469a244f) {
      if (super.mouseScrolled(arg0_mc94de911469a244f, arg1_mc94de911469a244f, arg2_mc94de911469a244f, arg3_mc94de911469a244f)) {
         return true;
      }

      if (!this.canScroll()) {
         return false;
      }

      this.scrollOffs = this.menu.subtractInputFromScroll(this.scrollOffs, arg3_mc94de911469a244f);
      this.menu.scrollTo(this.scrollOffs);
      return true;
   }

   @Override
   public boolean mouseReleased(double arg0_ma5879974984cce13, double arg1_ma5879974984cce13, int arg2_ma5879974984cce13) {
      if (arg2_ma5879974984cce13 == 0) {
         double local6_1_ma5879974984cce13 = arg0_ma5879974984cce13 - this.leftPos;
         double local8_2_ma5879974984cce13 = arg1_ma5879974984cce13 - this.topPos;
         this.scrolling = false;

         for (CreativeModeTab local11_4_ma5879974984cce13 : CreativeModeTabs.tabs()) {
            if (this.checkTabClicked(local11_4_ma5879974984cce13, local6_1_ma5879974984cce13, local8_2_ma5879974984cce13)) {
               this.selectTab(local11_4_ma5879974984cce13);
               return true;
            }
         }
      }

      return super.mouseReleased(arg0_ma5879974984cce13, arg1_ma5879974984cce13, arg2_ma5879974984cce13);
   }

   public static void handleHotbarLoadOrSave(
      Minecraft arg0_m068ac05607251514, int arg1_m068ac05607251514, boolean arg2_m068ac05607251514, boolean arg3_m068ac05607251514
   ) {
      LocalPlayer local4_1_m068ac05607251514 = arg0_m068ac05607251514.player;
      RegistryAccess local5_2_m068ac05607251514 = local4_1_m068ac05607251514.level().registryAccess();
      HotbarManager local6_3_m068ac05607251514 = arg0_m068ac05607251514.getHotbarManager();
      Hotbar local7_4_m068ac05607251514 = local6_3_m068ac05607251514.get(arg1_m068ac05607251514);
      if (arg2_m068ac05607251514) {
         List<ItemStack> local8_5_m068ac05607251514 = local7_4_m068ac05607251514.load(local5_2_m068ac05607251514);

         for (int local9_6_m068ac05607251514 = 0; local9_6_m068ac05607251514 < Inventory.getSelectionSize(); local9_6_m068ac05607251514++) {
            ItemStack local10_7_m068ac05607251514 = local8_5_m068ac05607251514.get(local9_6_m068ac05607251514);
            local4_1_m068ac05607251514.getInventory().setItem(local9_6_m068ac05607251514, local10_7_m068ac05607251514);
            arg0_m068ac05607251514.gameMode.handleCreativeModeItemAdd(local10_7_m068ac05607251514, 36 + local9_6_m068ac05607251514);
         }

         local4_1_m068ac05607251514.inventoryMenu.broadcastChanges();
      } else if (arg3_m068ac05607251514) {
         local7_4_m068ac05607251514.storeFrom(local4_1_m068ac05607251514.getInventory(), local5_2_m068ac05607251514);
         Component local8_12_m068ac05607251514 = arg0_m068ac05607251514.options.keyHotbarSlots[arg1_m068ac05607251514].getTranslatedKeyMessage();
         Component local9_13_m068ac05607251514 = arg0_m068ac05607251514.options.keyLoadHotbarActivator.getTranslatedKeyMessage();
         Component local10_14_m068ac05607251514 = Component.translatable("inventory.hotbarSaved", local9_13_m068ac05607251514, local8_12_m068ac05607251514);
         arg0_m068ac05607251514.gui.setOverlayMessage(local10_14_m068ac05607251514, false);
         arg0_m068ac05607251514.getNarrator().sayNow(local10_14_m068ac05607251514);
         local6_3_m068ac05607251514.save();
      }
   }

   @Override
   protected void init() {
      if (this.minecraft.gameMode.hasInfiniteItems()) {
         super.init();
         this.searchBox = new EditBox(this.font, this.leftPos + 82, this.topPos + 6, 80, 9, Component.translatable("itemGroup.search"));
         this.searchBox.setMaxLength(50);
         this.searchBox.setBordered(false);
         this.searchBox.setVisible(false);
         this.searchBox.setTextColor(16777215);
         this.addWidget(this.searchBox);
         CreativeModeTab local1_1_m6d335d6344539df4 = selectedTab;
         selectedTab = CreativeModeTabs.getDefaultTab();
         this.selectTab(local1_1_m6d335d6344539df4);
         this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
         this.listener = new CreativeInventoryListener(this.minecraft);
         this.minecraft.player.inventoryMenu.addSlotListener(this.listener);
         if (!selectedTab.shouldDisplay()) {
            this.selectTab(CreativeModeTabs.getDefaultTab());
         }
      } else {
         this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
      }
   }

   @Override
   public boolean keyReleased(int arg0_m4fedd06d57c9c684, int arg1_m4fedd06d57c9c684, int arg2_m4fedd06d57c9c684) {
      this.ignoreTextInput = false;
      return super.keyReleased(arg0_m4fedd06d57c9c684, arg1_m4fedd06d57c9c684, arg2_m4fedd06d57c9c684);
   }

   @Override
   protected void renderBg(GuiGraphics arg0_m20a125fac6426417, float arg1_m20a125fac6426417, int arg2_m20a125fac6426417, int arg3_m20a125fac6426417) {
      for (CreativeModeTab local6_2_m20a125fac6426417 : CreativeModeTabs.tabs()) {
         if (local6_2_m20a125fac6426417 != selectedTab) {
            this.renderTabButton(arg0_m20a125fac6426417, local6_2_m20a125fac6426417);
         }
      }

      arg0_m20a125fac6426417.blit(
         RenderType::guiTextured, selectedTab.getBackgroundTexture(), this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256
      );
      this.searchBox.render(arg0_m20a125fac6426417, arg2_m20a125fac6426417, arg3_m20a125fac6426417, arg1_m20a125fac6426417);
      int local5_5_m20a125fac6426417 = this.leftPos + 175;
      int local6_6_m20a125fac6426417 = this.topPos + 18;
      int local7_7_m20a125fac6426417 = local6_6_m20a125fac6426417 + 112;
      if (selectedTab.canScroll()) {
         ResourceLocation local8_10_m20a125fac6426417 = this.canScroll() ? SCROLLER_SPRITE : SCROLLER_DISABLED_SPRITE;
         arg0_m20a125fac6426417.blitSprite(
            RenderType::guiTextured,
            local8_10_m20a125fac6426417,
            local5_5_m20a125fac6426417,
            local6_6_m20a125fac6426417 + (int)((local7_7_m20a125fac6426417 - local6_6_m20a125fac6426417 - 17) * this.scrollOffs),
            12,
            15
         );
      }

      this.renderTabButton(arg0_m20a125fac6426417, selectedTab);
      if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
         InventoryScreen.renderEntityInInventoryFollowsMouse(
            arg0_m20a125fac6426417,
            this.leftPos + 73,
            this.topPos + 6,
            this.leftPos + 105,
            this.topPos + 49,
            20,
            0.0625F,
            arg2_m20a125fac6426417,
            arg3_m20a125fac6426417,
            this.minecraft.player
         );
      }
   }

   public boolean isInventoryOpen() {
      return selectedTab.getType() == CreativeModeTab.Type.INVENTORY;
   }

   @Override
   public void render(GuiGraphics arg0_ma207c9c044c0c165, int arg1_ma207c9c044c0c165, int arg2_ma207c9c044c0c165, float arg3_ma207c9c044c0c165) {
      super.render(arg0_ma207c9c044c0c165, arg1_ma207c9c044c0c165, arg2_ma207c9c044c0c165, arg3_ma207c9c044c0c165);
      this.effects.render(arg0_ma207c9c044c0c165, arg1_ma207c9c044c0c165, arg2_ma207c9c044c0c165, arg3_ma207c9c044c0c165);

      for (CreativeModeTab local6_2_ma207c9c044c0c165 : CreativeModeTabs.tabs()) {
         if (this.checkTabHovering(arg0_ma207c9c044c0c165, local6_2_ma207c9c044c0c165, arg1_ma207c9c044c0c165, arg2_ma207c9c044c0c165)) {
            break;
         }
      }

      if (this.destroyItemSlot != null
         && selectedTab.getType() == CreativeModeTab.Type.INVENTORY
         && this.isHovering(this.destroyItemSlot.x, this.destroyItemSlot.y, 16, 16, arg1_ma207c9c044c0c165, arg2_ma207c9c044c0c165)) {
         arg0_ma207c9c044c0c165.renderTooltip(this.font, TRASH_SLOT_TOOLTIP, arg1_ma207c9c044c0c165, arg2_ma207c9c044c0c165);
      }

      this.renderTooltip(arg0_ma207c9c044c0c165, arg1_ma207c9c044c0c165, arg2_ma207c9c044c0c165);
   }

   private void tryRefreshInvalidatedTabs(FeatureFlagSet arg0_mbac89106351cffd5, boolean arg1_mbac89106351cffd5, HolderLookup.Provider arg2_mbac89106351cffd5) {
      ClientPacketListener local4_1_mbac89106351cffd5 = this.minecraft.getConnection();
      if (this.tryRebuildTabContents(
         local4_1_mbac89106351cffd5 != null ? local4_1_mbac89106351cffd5.searchTrees() : null,
         arg0_mbac89106351cffd5,
         arg1_mbac89106351cffd5,
         arg2_mbac89106351cffd5
      )) {
         for (CreativeModeTab local6_5_mbac89106351cffd5 : CreativeModeTabs.allTabs()) {
            Collection<ItemStack> local7_6_mbac89106351cffd5 = local6_5_mbac89106351cffd5.getDisplayItems();
            if (local6_5_mbac89106351cffd5 == selectedTab) {
               if (local6_5_mbac89106351cffd5.getType() == CreativeModeTab.Type.CATEGORY && local7_6_mbac89106351cffd5.isEmpty()) {
                  this.selectTab(CreativeModeTabs.getDefaultTab());
               } else {
                  this.refreshCurrentTabContents(local7_6_mbac89106351cffd5);
               }
            }
         }
      }
   }

   @Override
   protected boolean hasClickedOutside(
      double arg0_m116b12b102ee49db, double arg1_m116b12b102ee49db, int arg2_m116b12b102ee49db, int arg3_m116b12b102ee49db, int arg4_m116b12b102ee49db
   ) {
      boolean local8_4_m116b12b102ee49db = arg0_m116b12b102ee49db < arg2_m116b12b102ee49db
         || arg1_m116b12b102ee49db < arg3_m116b12b102ee49db
         || arg0_m116b12b102ee49db >= arg2_m116b12b102ee49db + this.imageWidth
         || arg1_m116b12b102ee49db >= arg3_m116b12b102ee49db + this.imageHeight;
      this.hasClickedOutside = local8_4_m116b12b102ee49db && !this.checkTabClicked(selectedTab, arg0_m116b12b102ee49db, arg1_m116b12b102ee49db);
      return this.hasClickedOutside;
   }

   @Override
   public boolean mouseClicked(double arg0_mf381de1581a1bd28, double arg1_mf381de1581a1bd28, int arg2_mf381de1581a1bd28) {
      if (arg2_mf381de1581a1bd28 == 0) {
         double local6_1_mf381de1581a1bd28 = arg0_mf381de1581a1bd28 - this.leftPos;
         double local8_2_mf381de1581a1bd28 = arg1_mf381de1581a1bd28 - this.topPos;

         for (CreativeModeTab local11_4_mf381de1581a1bd28 : CreativeModeTabs.tabs()) {
            if (this.checkTabClicked(local11_4_mf381de1581a1bd28, local6_1_mf381de1581a1bd28, local8_2_mf381de1581a1bd28)) {
               return true;
            }
         }

         if (selectedTab.getType() != CreativeModeTab.Type.INVENTORY && this.insideScrollbar(arg0_mf381de1581a1bd28, arg1_mf381de1581a1bd28)) {
            this.scrolling = this.canScroll();
            return true;
         }
      }

      return super.mouseClicked(arg0_mf381de1581a1bd28, arg1_mf381de1581a1bd28, arg2_mf381de1581a1bd28);
   }

   @Override
   public boolean mouseDragged(
      double arg0_m04451212431ac129, double arg1_m04451212431ac129, int arg2_m04451212431ac129, double arg3_m04451212431ac129, double arg4_m04451212431ac129
   ) {
      if (this.scrolling) {
         int local10_1_m04451212431ac129 = this.topPos + 18;
         int local11_2_m04451212431ac129 = local10_1_m04451212431ac129 + 112;
         this.scrollOffs = ((float)arg1_m04451212431ac129 - local10_1_m04451212431ac129 - 7.5F)
            / (local11_2_m04451212431ac129 - local10_1_m04451212431ac129 - 15.0F);
         this.scrollOffs = Mth.clamp(this.scrollOffs, 0.0F, 1.0F);
         this.menu.scrollTo(this.scrollOffs);
         return true;
      } else {
         return super.mouseDragged(arg0_m04451212431ac129, arg1_m04451212431ac129, arg2_m04451212431ac129, arg3_m04451212431ac129, arg4_m04451212431ac129);
      }
   }

   private boolean hasPermissions(Player arg0_ma2db628e43959904) {
      return arg0_ma2db628e43959904.canUseGameMasterBlocks() && this.displayOperatorCreativeTab;
   }

   @Override
   public boolean showsActiveEffects() {
      return this.effects.canSeeEffects();
   }

   private boolean isCreativeSlot(@Nullable Slot arg0_m2356025ce8e4c9ff) {
      return arg0_m2356025ce8e4c9ff != null && arg0_m2356025ce8e4c9ff.container == CONTAINER;
   }

   protected boolean checkTabHovering(
      GuiGraphics arg0_m8788464f662bc158, CreativeModeTab arg1_m8788464f662bc158, int arg2_m8788464f662bc158, int arg3_m8788464f662bc158
   ) {
      int local5_1_m8788464f662bc158 = this.getTabX(arg1_m8788464f662bc158);
      int local6_2_m8788464f662bc158 = this.getTabY(arg1_m8788464f662bc158);
      if (this.isHovering(local5_1_m8788464f662bc158 + 3, local6_2_m8788464f662bc158 + 3, 21, 27, arg2_m8788464f662bc158, arg3_m8788464f662bc158)) {
         arg0_m8788464f662bc158.renderTooltip(this.font, arg1_m8788464f662bc158.getDisplayName(), arg2_m8788464f662bc158, arg3_m8788464f662bc158);
         return true;
      } else {
         return false;
      }
   }

   protected boolean checkTabClicked(CreativeModeTab arg0_m508faad19ec5481b, double arg1_m508faad19ec5481b, double arg2_m508faad19ec5481b) {
      int local6_1_m508faad19ec5481b = this.getTabX(arg0_m508faad19ec5481b);
      int local7_2_m508faad19ec5481b = this.getTabY(arg0_m508faad19ec5481b);
      return arg1_m508faad19ec5481b >= local6_1_m508faad19ec5481b
         && arg1_m508faad19ec5481b <= local6_1_m508faad19ec5481b + 26
         && arg2_m508faad19ec5481b >= local7_2_m508faad19ec5481b
         && arg2_m508faad19ec5481b <= local7_2_m508faad19ec5481b + 32;
   }

   private int getTabY(CreativeModeTab arg0_m677caa2868dd5e45) {
      int local2_1_m677caa2868dd5e45 = 0;
      if (arg0_m677caa2868dd5e45.row() == CreativeModeTab.Row.TOP) {
         local2_1_m677caa2868dd5e45 -= 32;
      } else {
         local2_1_m677caa2868dd5e45 += this.imageHeight;
      }

      return local2_1_m677caa2868dd5e45;
   }

   private void refreshCurrentTabContents(Collection<ItemStack> arg0_m1d056991b9add2f3) {
      int local2_1_m1d056991b9add2f3 = this.menu.getRowIndexForScroll(this.scrollOffs);
      this.menu.items.clear();
      if (selectedTab.getType() == CreativeModeTab.Type.SEARCH) {
         this.refreshSearchResults();
      } else {
         this.menu.items.addAll(arg0_m1d056991b9add2f3);
      }

      this.scrollOffs = this.menu.getScrollForRowIndex(local2_1_m1d056991b9add2f3);
      this.menu.scrollTo(this.scrollOffs);
   }

   @Override
   public List<Component> getTooltipFromContainerItem(ItemStack arg0_m85b4f2145cf4a258) {
      boolean local2_3_m85b4f2145cf4a258 = this.hoveredSlot != null && this.hoveredSlot instanceof CreativeModeInventoryScreen.CustomCreativeSlot;
      boolean local3_6_m85b4f2145cf4a258 = selectedTab.getType() == CreativeModeTab.Type.CATEGORY;
      boolean local4_9_m85b4f2145cf4a258 = selectedTab.getType() == CreativeModeTab.Type.SEARCH;
      TooltipFlag.Default local5_12_m85b4f2145cf4a258 = this.minecraft.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
      TooltipFlag local6_15_m85b4f2145cf4a258 = local2_3_m85b4f2145cf4a258 ? local5_12_m85b4f2145cf4a258.asCreative() : local5_12_m85b4f2145cf4a258;
      List<Component> local7_16_m85b4f2145cf4a258 = arg0_m85b4f2145cf4a258.getTooltipLines(
         Item.TooltipContext.of(this.minecraft.level), this.minecraft.player, local6_15_m85b4f2145cf4a258
      );
      if (local3_6_m85b4f2145cf4a258 && local2_3_m85b4f2145cf4a258) {
         return local7_16_m85b4f2145cf4a258;
      }

      List<Component> local8_18_m85b4f2145cf4a258 = Lists.newArrayList(local7_16_m85b4f2145cf4a258);
      if (local4_9_m85b4f2145cf4a258 && local2_3_m85b4f2145cf4a258) {
         this.visibleTags.forEach(arg2_m45862ead338d0c85 -> {
            if (arg0_m85b4f2145cf4a258.is((TagKey<Item>)arg2_m45862ead338d0c85)) {
               local8_18_m85b4f2145cf4a258.add(1, Component.literal("#" + arg2_m45862ead338d0c85.location()).withStyle(ChatFormatting.DARK_PURPLE));
            }
         });
      }

      int local9_20_m85b4f2145cf4a258 = 1;

      for (CreativeModeTab local11_22_m85b4f2145cf4a258 : CreativeModeTabs.tabs()) {
         if (local11_22_m85b4f2145cf4a258.getType() != CreativeModeTab.Type.SEARCH && local11_22_m85b4f2145cf4a258.contains(arg0_m85b4f2145cf4a258)) {
            local8_18_m85b4f2145cf4a258.add(local9_20_m85b4f2145cf4a258++, local11_22_m85b4f2145cf4a258.getDisplayName().copy().withStyle(ChatFormatting.BLUE));
         }
      }

      return local8_18_m85b4f2145cf4a258;
   }

   private void updateVisibleTags(String arg0_m9df2e77708001591) {
      int local2_1_m9df2e77708001591 = arg0_m9df2e77708001591.indexOf(58);
      Predicate<ResourceLocation> local3_2_m9df2e77708001591;
      if (local2_1_m9df2e77708001591 == -1) {
         local3_2_m9df2e77708001591 = arg1_m6513c213554f367f -> arg1_m6513c213554f367f.getPath().contains(arg0_m9df2e77708001591);
      } else {
         String local4_4_m9df2e77708001591 = arg0_m9df2e77708001591.substring(0, local2_1_m9df2e77708001591).trim();
         String local5_5_m9df2e77708001591 = arg0_m9df2e77708001591.substring(local2_1_m9df2e77708001591 + 1).trim();
         local3_2_m9df2e77708001591 = arg2_m22b6817dfce697af -> arg2_m22b6817dfce697af.getNamespace().contains(local4_4_m9df2e77708001591)
            && arg2_m22b6817dfce697af.getPath().contains(local5_5_m9df2e77708001591);
      }

      BuiltInRegistries.ITEM
         .getTags()
         .map(HolderSet.Named::key)
         .filter(arg1_mb3b5994952c24659 -> local3_2_m9df2e77708001591.test(arg1_mb3b5994952c24659.location()))
         .forEach(this.visibleTags::add);
   }

   protected void renderTabButton(GuiGraphics arg0_m082917b9029aa8b4, CreativeModeTab arg1_m082917b9029aa8b4) {
      boolean local3_3_m082917b9029aa8b4 = arg1_m082917b9029aa8b4 == selectedTab;
      boolean local4_6_m082917b9029aa8b4 = arg1_m082917b9029aa8b4.row() == CreativeModeTab.Row.TOP;
      int local5_7_m082917b9029aa8b4 = arg1_m082917b9029aa8b4.column();
      int local6_8_m082917b9029aa8b4 = this.leftPos + this.getTabX(arg1_m082917b9029aa8b4);
      int local7_11_m082917b9029aa8b4 = this.topPos - (local4_6_m082917b9029aa8b4 ? 28 : -(this.imageHeight - 4));
      ResourceLocation[] local8_14_m082917b9029aa8b4;
      if (local4_6_m082917b9029aa8b4) {
         local8_14_m082917b9029aa8b4 = local3_3_m082917b9029aa8b4 ? SELECTED_TOP_TABS : UNSELECTED_TOP_TABS;
      } else {
         local8_14_m082917b9029aa8b4 = local3_3_m082917b9029aa8b4 ? SELECTED_BOTTOM_TABS : UNSELECTED_BOTTOM_TABS;
      }

      arg0_m082917b9029aa8b4.blitSprite(
         RenderType::guiTextured,
         local8_14_m082917b9029aa8b4[Mth.clamp(local5_7_m082917b9029aa8b4, 0, local8_14_m082917b9029aa8b4.length)],
         local6_8_m082917b9029aa8b4,
         local7_11_m082917b9029aa8b4,
         26,
         32
      );
      arg0_m082917b9029aa8b4.pose().pushPose();
      arg0_m082917b9029aa8b4.pose().translate(0.0F, 0.0F, 100.0F);
      local6_8_m082917b9029aa8b4 += 5;
      local7_11_m082917b9029aa8b4 += 8 + (local4_6_m082917b9029aa8b4 ? 1 : -1);
      ItemStack local9_21_m082917b9029aa8b4 = arg1_m082917b9029aa8b4.getIconItem();
      arg0_m082917b9029aa8b4.renderItem(local9_21_m082917b9029aa8b4, local6_8_m082917b9029aa8b4, local7_11_m082917b9029aa8b4);
      arg0_m082917b9029aa8b4.renderItemDecorations(this.font, local9_21_m082917b9029aa8b4, local6_8_m082917b9029aa8b4, local7_11_m082917b9029aa8b4);
      arg0_m082917b9029aa8b4.pose().popPose();
   }

   @Override
   public void containerTick() {
      super.containerTick();
      if (this.minecraft != null) {
         if (this.minecraft.player != null) {
            this.tryRefreshInvalidatedTabs(
               this.minecraft.player.connection.enabledFeatures(), this.hasPermissions(this.minecraft.player), this.minecraft.player.level().registryAccess()
            );
         }

         if (!this.minecraft.gameMode.hasInfiniteItems()) {
            this.minecraft.setScreen(new InventoryScreen(this.minecraft.player));
         }
      }
   }

   @Override
   public void removed() {
      super.removed();
      if (this.minecraft.player != null && this.minecraft.player.getInventory() != null) {
         this.minecraft.player.inventoryMenu.removeSlotListener(this.listener);
      }
   }

   @Override
   public boolean charTyped(char arg0_m03a28ad0225bfb6b, int arg1_m03a28ad0225bfb6b) {
      if (this.ignoreTextInput) {
         return false;
      }

      if (selectedTab.getType() != CreativeModeTab.Type.SEARCH) {
         return false;
      }

      String local3_3_m03a28ad0225bfb6b = this.searchBox.getValue();
      if (this.searchBox.charTyped(arg0_m03a28ad0225bfb6b, arg1_m03a28ad0225bfb6b)) {
         if (!Objects.equals(local3_3_m03a28ad0225bfb6b, this.searchBox.getValue())) {
            this.refreshSearchResults();
         }

         return true;
      } else {
         return false;
      }
   }

   public CreativeModeInventoryScreen(LocalPlayer arg0_mc63e4e8c4b5fb6a4, FeatureFlagSet arg1_mc63e4e8c4b5fb6a4, boolean arg2_mc63e4e8c4b5fb6a4) {
      super(new CreativeModeInventoryScreen.ItemPickerMenu(arg0_mc63e4e8c4b5fb6a4), arg0_mc63e4e8c4b5fb6a4.getInventory(), CommonComponents.EMPTY);
      arg0_mc63e4e8c4b5fb6a4.containerMenu = this.menu;
      this.imageHeight = 136;
      this.imageWidth = 195;
      this.displayOperatorCreativeTab = arg2_mc63e4e8c4b5fb6a4;
      this.tryRebuildTabContents(
         arg0_mc63e4e8c4b5fb6a4.connection.searchTrees(),
         arg1_mc63e4e8c4b5fb6a4,
         this.hasPermissions(arg0_mc63e4e8c4b5fb6a4),
         arg0_mc63e4e8c4b5fb6a4.level().registryAccess()
      );
      this.effects = new EffectsInInventory(this);
   }

   protected boolean insideScrollbar(double arg0_mc459903e938b3981, double arg1_mc459903e938b3981) {
      int local5_1_mc459903e938b3981 = this.leftPos;
      int local6_2_mc459903e938b3981 = this.topPos;
      int local7_3_mc459903e938b3981 = local5_1_mc459903e938b3981 + 175;
      int local8_4_mc459903e938b3981 = local6_2_mc459903e938b3981 + 18;
      int local9_5_mc459903e938b3981 = local7_3_mc459903e938b3981 + 14;
      int local10_6_mc459903e938b3981 = local8_4_mc459903e938b3981 + 112;
      return arg0_mc459903e938b3981 >= local7_3_mc459903e938b3981
         && arg1_mc459903e938b3981 >= local8_4_mc459903e938b3981
         && arg0_mc459903e938b3981 < local9_5_mc459903e938b3981
         && arg1_mc459903e938b3981 < local10_6_mc459903e938b3981;
   }

   @Override
   public void resize(Minecraft arg0_m1c3de6c96f20b1d7, int arg1_m1c3de6c96f20b1d7, int arg2_m1c3de6c96f20b1d7) {
      int local4_1_m1c3de6c96f20b1d7 = this.menu.getRowIndexForScroll(this.scrollOffs);
      String local5_2_m1c3de6c96f20b1d7 = this.searchBox.getValue();
      this.init(arg0_m1c3de6c96f20b1d7, arg1_m1c3de6c96f20b1d7, arg2_m1c3de6c96f20b1d7);
      this.searchBox.setValue(local5_2_m1c3de6c96f20b1d7);
      if (!this.searchBox.getValue().isEmpty()) {
         this.refreshSearchResults();
      }

      this.scrollOffs = this.menu.getScrollForRowIndex(local4_1_m1c3de6c96f20b1d7);
      this.menu.scrollTo(this.scrollOffs);
   }

   @Override
   protected void renderLabels(GuiGraphics arg0_m0aab2afc7ab94708, int arg1_m0aab2afc7ab94708, int arg2_m0aab2afc7ab94708) {
      if (selectedTab.showTitle()) {
         arg0_m0aab2afc7ab94708.drawString(this.font, selectedTab.getDisplayName(), 8, 6, 4210752, false);
      }
   }

   private boolean canScroll() {
      return selectedTab.canScroll() && this.menu.canScroll();
   }

   @Override
   protected void slotClicked(@Nullable Slot arg0_m1e2645323d2b3234, int arg1_m1e2645323d2b3234, int arg2_m1e2645323d2b3234, ClickType arg3_m1e2645323d2b3234) {
      if (this.isCreativeSlot(arg0_m1e2645323d2b3234)) {
         this.searchBox.moveCursorToEnd(false);
         this.searchBox.setHighlightPos(0);
      }

      boolean local5_4_m1e2645323d2b3234 = arg3_m1e2645323d2b3234 == ClickType.QUICK_MOVE;
      arg3_m1e2645323d2b3234 = arg1_m1e2645323d2b3234 == -999 && arg3_m1e2645323d2b3234 == ClickType.PICKUP ? ClickType.THROW : arg3_m1e2645323d2b3234;
      if (arg3_m1e2645323d2b3234 != ClickType.THROW || this.minecraft.player.canDropItems()) {
         this.onMouseClickAction(arg0_m1e2645323d2b3234, arg3_m1e2645323d2b3234);
         if (arg0_m1e2645323d2b3234 == null && selectedTab.getType() != CreativeModeTab.Type.INVENTORY && arg3_m1e2645323d2b3234 != ClickType.QUICK_CRAFT) {
            if (!this.menu.getCarried().isEmpty() && this.hasClickedOutside) {
               if (!this.minecraft.player.canDropItems()) {
                  return;
               }

               if (arg2_m1e2645323d2b3234 == 0) {
                  this.minecraft.player.drop(this.menu.getCarried(), true);
                  this.minecraft.gameMode.handleCreativeModeItemDrop(this.menu.getCarried());
                  this.menu.setCarried(ItemStack.EMPTY);
               }

               if (arg2_m1e2645323d2b3234 == 1) {
                  ItemStack local6_10_m1e2645323d2b3234 = this.menu.getCarried().split(1);
                  this.minecraft.player.drop(local6_10_m1e2645323d2b3234, true);
                  this.minecraft.gameMode.handleCreativeModeItemDrop(local6_10_m1e2645323d2b3234);
               }
            }
         } else {
            if (arg0_m1e2645323d2b3234 != null && !arg0_m1e2645323d2b3234.mayPickup(this.minecraft.player)) {
               return;
            }

            if (arg0_m1e2645323d2b3234 == this.destroyItemSlot && local5_4_m1e2645323d2b3234) {
               for (int local6_14_m1e2645323d2b3234 = 0;
                  local6_14_m1e2645323d2b3234 < this.minecraft.player.inventoryMenu.getItems().size();
                  local6_14_m1e2645323d2b3234++
               ) {
                  this.minecraft.player.inventoryMenu.getSlot(local6_14_m1e2645323d2b3234).set(ItemStack.EMPTY);
                  this.minecraft.gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, local6_14_m1e2645323d2b3234);
               }
            } else if (selectedTab.getType() == CreativeModeTab.Type.INVENTORY) {
               if (arg0_m1e2645323d2b3234 == this.destroyItemSlot) {
                  this.menu.setCarried(ItemStack.EMPTY);
               } else if (arg3_m1e2645323d2b3234 == ClickType.THROW && arg0_m1e2645323d2b3234 != null && arg0_m1e2645323d2b3234.hasItem()) {
                  ItemStack local6_20_m1e2645323d2b3234 = arg0_m1e2645323d2b3234.remove(
                     arg2_m1e2645323d2b3234 == 0 ? 1 : arg0_m1e2645323d2b3234.getItem().getMaxStackSize()
                  );
                  ItemStack local7_21_m1e2645323d2b3234 = arg0_m1e2645323d2b3234.getItem();
                  this.minecraft.player.drop(local6_20_m1e2645323d2b3234, true);
                  this.minecraft.gameMode.handleCreativeModeItemDrop(local6_20_m1e2645323d2b3234);
                  this.minecraft
                     .gameMode
                     .handleCreativeModeItemAdd(local7_21_m1e2645323d2b3234, ((CreativeModeInventoryScreen.SlotWrapper)arg0_m1e2645323d2b3234).target.index);
               } else if (arg3_m1e2645323d2b3234 == ClickType.THROW && arg1_m1e2645323d2b3234 == -999 && !this.menu.getCarried().isEmpty()) {
                  this.minecraft.player.drop(this.menu.getCarried(), true);
                  this.minecraft.gameMode.handleCreativeModeItemDrop(this.menu.getCarried());
                  this.menu.setCarried(ItemStack.EMPTY);
               } else {
                  this.minecraft
                     .player
                     .inventoryMenu
                     .clicked(
                        arg0_m1e2645323d2b3234 == null
                           ? arg1_m1e2645323d2b3234
                           : ((CreativeModeInventoryScreen.SlotWrapper)arg0_m1e2645323d2b3234).target.index,
                        arg2_m1e2645323d2b3234,
                        arg3_m1e2645323d2b3234,
                        this.minecraft.player
                     );
                  this.minecraft.player.inventoryMenu.broadcastChanges();
               }
            } else if (arg3_m1e2645323d2b3234 != ClickType.QUICK_CRAFT && arg0_m1e2645323d2b3234.container == CONTAINER) {
               ItemStack local6_28_m1e2645323d2b3234 = this.menu.getCarried();
               ItemStack local7_29_m1e2645323d2b3234 = arg0_m1e2645323d2b3234.getItem();
               if (arg3_m1e2645323d2b3234 == ClickType.SWAP) {
                  if (!local7_29_m1e2645323d2b3234.isEmpty()) {
                     this.minecraft
                        .player
                        .getInventory()
                        .setItem(arg2_m1e2645323d2b3234, local7_29_m1e2645323d2b3234.copyWithCount(local7_29_m1e2645323d2b3234.getMaxStackSize()));
                     this.minecraft.player.inventoryMenu.broadcastChanges();
                  }

                  return;
               }

               if (arg3_m1e2645323d2b3234 == ClickType.CLONE) {
                  if (this.menu.getCarried().isEmpty() && arg0_m1e2645323d2b3234.hasItem()) {
                     ItemStack local8_32_m1e2645323d2b3234 = arg0_m1e2645323d2b3234.getItem();
                     this.menu.setCarried(local8_32_m1e2645323d2b3234.copyWithCount(local8_32_m1e2645323d2b3234.getMaxStackSize()));
                  }

                  return;
               }

               if (arg3_m1e2645323d2b3234 == ClickType.THROW) {
                  if (!local7_29_m1e2645323d2b3234.isEmpty()) {
                     ItemStack local8_37_m1e2645323d2b3234 = local7_29_m1e2645323d2b3234.copyWithCount(
                        arg2_m1e2645323d2b3234 == 0 ? 1 : local7_29_m1e2645323d2b3234.getMaxStackSize()
                     );
                     this.minecraft.player.drop(local8_37_m1e2645323d2b3234, true);
                     this.minecraft.gameMode.handleCreativeModeItemDrop(local8_37_m1e2645323d2b3234);
                  }

                  return;
               }

               if (!local6_28_m1e2645323d2b3234.isEmpty()
                  && !local7_29_m1e2645323d2b3234.isEmpty()
                  && ItemStack.isSameItemSameComponents(local6_28_m1e2645323d2b3234, local7_29_m1e2645323d2b3234)) {
                  if (arg2_m1e2645323d2b3234 == 0) {
                     if (local5_4_m1e2645323d2b3234) {
                        local6_28_m1e2645323d2b3234.setCount(local6_28_m1e2645323d2b3234.getMaxStackSize());
                     } else if (local6_28_m1e2645323d2b3234.getCount() < local6_28_m1e2645323d2b3234.getMaxStackSize()) {
                        local6_28_m1e2645323d2b3234.grow(1);
                     }
                  } else {
                     local6_28_m1e2645323d2b3234.shrink(1);
                  }
               } else if (!local7_29_m1e2645323d2b3234.isEmpty() && local6_28_m1e2645323d2b3234.isEmpty()) {
                  int local8_45_m1e2645323d2b3234 = local5_4_m1e2645323d2b3234
                     ? local7_29_m1e2645323d2b3234.getMaxStackSize()
                     : local7_29_m1e2645323d2b3234.getCount();
                  this.menu.setCarried(local7_29_m1e2645323d2b3234.copyWithCount(local8_45_m1e2645323d2b3234));
               } else if (arg2_m1e2645323d2b3234 == 0) {
                  this.menu.setCarried(ItemStack.EMPTY);
               } else if (!this.menu.getCarried().isEmpty()) {
                  this.menu.getCarried().shrink(1);
               }
            } else if (this.menu != null) {
               ItemStack local6_53_m1e2645323d2b3234 = arg0_m1e2645323d2b3234 == null
                  ? ItemStack.EMPTY
                  : this.menu.getSlot(arg0_m1e2645323d2b3234.index).getItem();
               this.menu
                  .clicked(
                     arg0_m1e2645323d2b3234 == null ? arg1_m1e2645323d2b3234 : arg0_m1e2645323d2b3234.index,
                     arg2_m1e2645323d2b3234,
                     arg3_m1e2645323d2b3234,
                     this.minecraft.player
                  );
               if (AbstractContainerMenu.getQuickcraftHeader(arg2_m1e2645323d2b3234) == 2) {
                  for (int local7_56_m1e2645323d2b3234 = 0; local7_56_m1e2645323d2b3234 < 9; local7_56_m1e2645323d2b3234++) {
                     this.minecraft
                        .gameMode
                        .handleCreativeModeItemAdd(this.menu.getSlot(45 + local7_56_m1e2645323d2b3234).getItem(), 36 + local7_56_m1e2645323d2b3234);
                  }
               } else if (arg0_m1e2645323d2b3234 != null
                  && Inventory.isHotbarSlot(arg0_m1e2645323d2b3234.getContainerSlot())
                  && selectedTab.getType() != CreativeModeTab.Type.INVENTORY) {
                  if (arg3_m1e2645323d2b3234 == ClickType.THROW && !local6_53_m1e2645323d2b3234.isEmpty() && !this.menu.getCarried().isEmpty()) {
                     int local7_61_m1e2645323d2b3234 = arg2_m1e2645323d2b3234 == 0 ? 1 : local6_53_m1e2645323d2b3234.getCount();
                     ItemStack local8_62_m1e2645323d2b3234 = local6_53_m1e2645323d2b3234.copyWithCount(local7_61_m1e2645323d2b3234);
                     local6_53_m1e2645323d2b3234.shrink(local7_61_m1e2645323d2b3234);
                     this.minecraft.player.drop(local8_62_m1e2645323d2b3234, true);
                     this.minecraft.gameMode.handleCreativeModeItemDrop(local8_62_m1e2645323d2b3234);
                  }

                  this.minecraft.player.inventoryMenu.broadcastChanges();
               }
            }
         }
      }
   }

   private boolean tryRebuildTabContents(
      @Nullable SessionSearchTrees arg0_mddd08b412b3ddda9,
      FeatureFlagSet arg1_mddd08b412b3ddda9,
      boolean arg2_mddd08b412b3ddda9,
      HolderLookup.Provider arg3_mddd08b412b3ddda9
   ) {
      if (!CreativeModeTabs.tryRebuildTabContents(arg1_mddd08b412b3ddda9, arg2_mddd08b412b3ddda9, arg3_mddd08b412b3ddda9)) {
         return false;
      }

      if (arg0_mddd08b412b3ddda9 != null) {
         List<ItemStack> local5_2_mddd08b412b3ddda9 = List.copyOf(CreativeModeTabs.searchTab().getDisplayItems());
         arg0_mddd08b412b3ddda9.updateCreativeTooltips(arg3_mddd08b412b3ddda9, local5_2_mddd08b412b3ddda9);
         arg0_mddd08b412b3ddda9.updateCreativeTags(local5_2_mddd08b412b3ddda9);
      }

      return true;
   }

   @OnlyIn(Dist.CLIENT)
   static class CustomCreativeSlot extends Slot {
      public CustomCreativeSlot(Container arg0_mb8825d27b509cef5, int arg1_mb8825d27b509cef5, int arg2_mb8825d27b509cef5, int arg3_mb8825d27b509cef5) {
         super(arg0_mb8825d27b509cef5, arg1_mb8825d27b509cef5, arg2_mb8825d27b509cef5, arg3_mb8825d27b509cef5);
      }

      @Override
      public boolean mayPickup(Player arg0_mef11cbde8f753cb4) {
         ItemStack local2_1_mef11cbde8f753cb4 = this.getItem();
         return super.mayPickup(arg0_mef11cbde8f753cb4) && !local2_1_mef11cbde8f753cb4.isEmpty()
            ? local2_1_mef11cbde8f753cb4.isItemEnabled(arg0_mef11cbde8f753cb4.level().enabledFeatures())
               && !local2_1_mef11cbde8f753cb4.has(DataComponents.CREATIVE_SLOT_LOCK)
            : local2_1_mef11cbde8f753cb4.isEmpty();
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static class ItemPickerMenu extends AbstractContainerMenu {
      public final NonNullList<ItemStack> items = NonNullList.create();
      private final AbstractContainerMenu inventoryMenu;

      public ItemPickerMenu(Player arg0_m90996eb5a7177eeb) {
         super(null, 0);
         this.inventoryMenu = arg0_m90996eb5a7177eeb.inventoryMenu;
         Inventory local2_1_m90996eb5a7177eeb = arg0_m90996eb5a7177eeb.getInventory();

         for (int local3_2_m90996eb5a7177eeb = 0; local3_2_m90996eb5a7177eeb < 5; local3_2_m90996eb5a7177eeb++) {
            for (int local4_3_m90996eb5a7177eeb = 0; local4_3_m90996eb5a7177eeb < 9; local4_3_m90996eb5a7177eeb++) {
               this.addSlot(
                  new CreativeModeInventoryScreen.CustomCreativeSlot(
                     CreativeModeInventoryScreen.CONTAINER,
                     local3_2_m90996eb5a7177eeb * 9 + local4_3_m90996eb5a7177eeb,
                     9 + local4_3_m90996eb5a7177eeb * 18,
                     18 + local3_2_m90996eb5a7177eeb * 18
                  )
               );
            }
         }

         this.addInventoryHotbarSlots(local2_1_m90996eb5a7177eeb, 9, 112);
         this.scrollTo(0.0F);
      }

      protected int calculateRowCount() {
         return Mth.positiveCeilDiv(this.items.size(), 9) - 5;
      }

      protected float subtractInputFromScroll(float arg0_m0dcb9e978b552524, double arg1_m0dcb9e978b552524) {
         return Mth.clamp(arg0_m0dcb9e978b552524 - (float)(arg1_m0dcb9e978b552524 / this.calculateRowCount()), 0.0F, 1.0F);
      }

      public void scrollTo(float arg0_mf847ed911afeaca4) {
         int local2_1_mf847ed911afeaca4 = this.getRowIndexForScroll(arg0_mf847ed911afeaca4);

         for (int local3_2_mf847ed911afeaca4 = 0; local3_2_mf847ed911afeaca4 < 5; local3_2_mf847ed911afeaca4++) {
            for (int local4_3_mf847ed911afeaca4 = 0; local4_3_mf847ed911afeaca4 < 9; local4_3_mf847ed911afeaca4++) {
               int local5_4_mf847ed911afeaca4 = local4_3_mf847ed911afeaca4 + (local3_2_mf847ed911afeaca4 + local2_1_mf847ed911afeaca4) * 9;
               if (local5_4_mf847ed911afeaca4 >= 0 && local5_4_mf847ed911afeaca4 < this.items.size()) {
                  CreativeModeInventoryScreen.CONTAINER
                     .setItem(local4_3_mf847ed911afeaca4 + local3_2_mf847ed911afeaca4 * 9, this.items.get(local5_4_mf847ed911afeaca4));
               } else {
                  CreativeModeInventoryScreen.CONTAINER.setItem(local4_3_mf847ed911afeaca4 + local3_2_mf847ed911afeaca4 * 9, ItemStack.EMPTY);
               }
            }
         }
      }

      protected int getRowIndexForScroll(float arg0_m658dce5d93c0b0b2) {
         return Math.max((int)(arg0_m658dce5d93c0b0b2 * this.calculateRowCount() + 0.5), 0);
      }

      @Override
      public boolean canTakeItemForPickAll(ItemStack arg0_mb3ade9f8b3fb2ba1, Slot arg1_mb3ade9f8b3fb2ba1) {
         return arg1_mb3ade9f8b3fb2ba1.container != CreativeModeInventoryScreen.CONTAINER;
      }

      @Override
      public boolean canDragTo(Slot arg0_mb6318dd1d95740bb) {
         return arg0_mb6318dd1d95740bb.container != CreativeModeInventoryScreen.CONTAINER;
      }

      @Override
      public void setCarried(ItemStack arg0_m3fe29ccd7c0a50c9) {
         this.inventoryMenu.setCarried(arg0_m3fe29ccd7c0a50c9);
      }

      protected float getScrollForRowIndex(int arg0_md4b8a0b7ca4b8b6e) {
         return Mth.clamp((float)arg0_md4b8a0b7ca4b8b6e / this.calculateRowCount(), 0.0F, 1.0F);
      }

      @Override
      public ItemStack quickMoveStack(Player arg0_m9791fa0b517e8e0c, int arg1_m9791fa0b517e8e0c) {
         if (arg1_m9791fa0b517e8e0c >= this.slots.size() - 9 && arg1_m9791fa0b517e8e0c < this.slots.size()) {
            Slot local3_1_m9791fa0b517e8e0c = this.slots.get(arg1_m9791fa0b517e8e0c);
            if (local3_1_m9791fa0b517e8e0c != null && local3_1_m9791fa0b517e8e0c.hasItem()) {
               local3_1_m9791fa0b517e8e0c.setByPlayer(ItemStack.EMPTY);
            }
         }

         return ItemStack.EMPTY;
      }

      @Override
      public boolean stillValid(Player arg0_me05e64e6248cf249) {
         return true;
      }

      public boolean canScroll() {
         return this.items.size() > 45;
      }

      @Override
      public ItemStack getCarried() {
         return this.inventoryMenu.getCarried();
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class SlotWrapper extends Slot {
      final Slot target;

      @Nullable
      @Override
      public ResourceLocation getNoItemIcon() {
         return this.target.getNoItemIcon();
      }

      @Override
      public int getMaxStackSize(ItemStack arg0_m01b2dc4259feb21a) {
         return this.target.getMaxStackSize(arg0_m01b2dc4259feb21a);
      }

      @Override
      public ItemStack getItem() {
         return this.target.getItem();
      }

      @Override
      public void setChanged() {
         this.target.setChanged();
      }

      @Override
      public void set(ItemStack arg0_m0bd35276e963505c) {
         this.target.set(arg0_m0bd35276e963505c);
      }

      public SlotWrapper(Slot arg0_m442b4c76b7db5f6c, int arg1_m442b4c76b7db5f6c, int arg2_m442b4c76b7db5f6c, int arg3_m442b4c76b7db5f6c) {
         super(arg0_m442b4c76b7db5f6c.container, arg1_m442b4c76b7db5f6c, arg2_m442b4c76b7db5f6c, arg3_m442b4c76b7db5f6c);
         this.target = arg0_m442b4c76b7db5f6c;
      }

      @Override
      public void setByPlayer(ItemStack arg0_m494d354c70a8c53a, ItemStack arg1_m494d354c70a8c53a) {
         this.target.setByPlayer(arg0_m494d354c70a8c53a, arg1_m494d354c70a8c53a);
      }

      @Override
      public boolean mayPlace(ItemStack arg0_m393f950d9df392d5) {
         return this.target.mayPlace(arg0_m393f950d9df392d5);
      }

      @Override
      public int getMaxStackSize() {
         return this.target.getMaxStackSize();
      }

      @Override
      public boolean mayPickup(Player arg0_m079849760386c82b) {
         return this.target.mayPickup(arg0_m079849760386c82b);
      }

      @Override
      public boolean hasItem() {
         return this.target.hasItem();
      }

      @Override
      public boolean isActive() {
         return this.target.isActive();
      }

      @Override
      public ItemStack remove(int arg0_m7c86b01074d7baaa) {
         return this.target.remove(arg0_m7c86b01074d7baaa);
      }

      @Override
      public void onTake(Player arg0_md3515fb76e218ee1, ItemStack arg1_md3515fb76e218ee1) {
         this.target.onTake(arg0_md3515fb76e218ee1, arg1_md3515fb76e218ee1);
      }
   }
}

package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RecipeBookComponent<T extends RecipeBookMenu> implements NarratableEntry, Renderable, GuiEventListener {
   public static final WidgetSprites RECIPE_BUTTON_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("recipe_book/button"), ResourceLocation.withDefaultNamespace("recipe_book/button_highlighted")
   );
   protected static final ResourceLocation RECIPE_BOOK_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/recipe_book.png");
   private static final int BACKGROUND_TEXTURE_WIDTH = 256;
   private static final int BACKGROUND_TEXTURE_HEIGHT = 256;
   private static final Component SEARCH_HINT = Component.translatable("gui.recipebook.search_hint")
      .withStyle(ChatFormatting.ITALIC)
      .withStyle(ChatFormatting.GRAY);
   public static final int IMAGE_WIDTH = 147;
   public static final int IMAGE_HEIGHT = 166;
   private static final int OFFSET_X_POSITION = 86;
   private static final int BORDER_WIDTH = 8;
   private static final Component ALL_RECIPES_TOOLTIP = Component.translatable("gui.recipebook.toggleRecipes.all");
   private static final int TICKS_TO_SWAP_SLOT = 30;
   private int xOffset;
   private int width;
   private int height;
   private float time;
   @Nullable
   private RecipeDisplayId lastPlacedRecipe;
   private final GhostSlots ghostSlots;
   private final List<RecipeBookTabButton> tabButtons = Lists.newArrayList();
   @Nullable
   private RecipeBookTabButton selectedTab;
   protected StateSwitchingButton filterButton;
   protected final T menu;
   protected Minecraft minecraft;
   @Nullable
   private EditBox searchBox;
   private String lastSearch = "";
   private final List<RecipeBookComponent.TabInfo> tabInfos;
   private ClientRecipeBook book;
   private final RecipeBookPage recipeBookPage;
   @Nullable
   private RecipeDisplayId lastRecipe;
   @Nullable
   private RecipeCollection lastRecipeCollection;
   private final StackedItemContents stackedContents = new StackedItemContents();
   private int timesInventoryChanged;
   private boolean ignoreTextInput;
   private boolean visible;
   private boolean widthTooNarrow;
   @Nullable
   private ScreenRectangle magnifierIconPlacement;

   private void checkSearchStringUpdate() {
      String local1_1_m0e55378f44490e23 = this.searchBox.getValue().toLowerCase(Locale.ROOT);
      this.pirateSpeechForThePeople(local1_1_m0e55378f44490e23);
      if (!local1_1_m0e55378f44490e23.equals(this.lastSearch)) {
         this.updateCollections(false, this.isFiltering());
         this.lastSearch = local1_1_m0e55378f44490e23;
      }
   }

   @Override
   public boolean keyReleased(int arg0_me31cb97f41e87854, int arg1_me31cb97f41e87854, int arg2_me31cb97f41e87854) {
      this.ignoreTextInput = false;
      return GuiEventListener.super.keyReleased(arg0_me31cb97f41e87854, arg1_me31cb97f41e87854, arg2_me31cb97f41e87854);
   }

   @Override
   public boolean keyPressed(int arg0_m068350e313ddbae7, int arg1_m068350e313ddbae7, int arg2_m068350e313ddbae7) {
      this.ignoreTextInput = false;
      if (!this.isVisible() || this.minecraft.player.isSpectator()) {
         return false;
      } else if (arg0_m068350e313ddbae7 == 256 && !this.isOffsetNextToMainGUI()) {
         this.setVisible(false);
         return true;
      } else if (this.searchBox.keyPressed(arg0_m068350e313ddbae7, arg1_m068350e313ddbae7, arg2_m068350e313ddbae7)) {
         this.checkSearchStringUpdate();
         return true;
      } else if (this.searchBox.isFocused() && this.searchBox.isVisible() && arg0_m068350e313ddbae7 != 256) {
         return true;
      } else if (this.minecraft.options.keyChat.matches(arg0_m068350e313ddbae7, arg1_m068350e313ddbae7) && !this.searchBox.isFocused()) {
         this.ignoreTextInput = true;
         this.searchBox.setFocused(true);
         return true;
      } else if (CommonInputs.selected(arg0_m068350e313ddbae7) && this.lastRecipeCollection != null && this.lastRecipe != null) {
         AbstractWidget.playButtonClickSound(Minecraft.getInstance().getSoundManager());
         return this.tryPlaceRecipe(this.lastRecipeCollection, this.lastRecipe);
      } else {
         return false;
      }
   }

   public void init(int arg0_mcf495e0f1c17af2d, int arg1_mcf495e0f1c17af2d, Minecraft arg2_mcf495e0f1c17af2d, boolean arg3_mcf495e0f1c17af2d) {
      this.minecraft = arg2_mcf495e0f1c17af2d;
      this.width = arg0_mcf495e0f1c17af2d;
      this.height = arg1_mcf495e0f1c17af2d;
      this.widthTooNarrow = arg3_mcf495e0f1c17af2d;
      this.book = arg2_mcf495e0f1c17af2d.player.getRecipeBook();
      this.timesInventoryChanged = arg2_mcf495e0f1c17af2d.player.getInventory().getTimesChanged();
      this.visible = this.isVisibleAccordingToBookData();
      if (this.visible) {
         this.initVisuals();
      }
   }

   protected abstract void selectMatchingRecipes(RecipeCollection var1, StackedItemContents var2);

   public RecipeBookComponent(T arg0_m994ab35cab174b6a, List<RecipeBookComponent.TabInfo> arg1_m994ab35cab174b6a) {
      this.menu = arg0_m994ab35cab174b6a;
      this.tabInfos = arg1_m994ab35cab174b6a;
      SlotSelectTime local3_1_m994ab35cab174b6a = () -> Mth.floor(this.time / 30.0F);
      this.ghostSlots = new GhostSlots(local3_1_m994ab35cab174b6a);
      this.recipeBookPage = new RecipeBookPage(this, local3_1_m994ab35cab174b6a, arg0_m994ab35cab174b6a instanceof AbstractFurnaceMenu);
   }

   @Override
   public boolean isMouseOver(double arg0_m48dfa120dc47dcc5, double arg1_m48dfa120dc47dcc5) {
      return false;
   }

   public boolean isVisible() {
      return this.visible;
   }

   protected abstract boolean isCraftingSlot(Slot var1);

   private void selectMatchingRecipes() {
      for (RecipeBookComponent.TabInfo local2_2_m8da9d1260108b135 : this.tabInfos) {
         for (RecipeCollection local4_4_m8da9d1260108b135 : this.book.getCollection(local2_2_m8da9d1260108b135.category())) {
            this.selectMatchingRecipes(local4_4_m8da9d1260108b135, this.stackedContents);
         }
      }
   }

   private void pirateSpeechForThePeople(String arg0_m4498225a06712bc3) {
      if ("excitedze".equals(arg0_m4498225a06712bc3)) {
         LanguageManager local2_1_m4498225a06712bc3 = this.minecraft.getLanguageManager();
         String local3_2_m4498225a06712bc3 = "en_pt";
         LanguageInfo local4_3_m4498225a06712bc3 = local2_1_m4498225a06712bc3.getLanguage("en_pt");
         if (local4_3_m4498225a06712bc3 == null || local2_1_m4498225a06712bc3.getSelected().equals("en_pt")) {
            return;
         }

         local2_1_m4498225a06712bc3.setSelected("en_pt");
         this.minecraft.options.languageCode = "en_pt";
         this.minecraft.reloadResourcePacks();
         this.minecraft.options.save();
      }
   }

   private void updateTabs(boolean arg0_m02d48835bc85a8a0) {
      int local2_1_m02d48835bc85a8a0 = (this.width - 147) / 2 - this.xOffset - 30;
      int local3_2_m02d48835bc85a8a0 = (this.height - 166) / 2 + 3;
      int local4_3_m02d48835bc85a8a0 = 27;
      int local5_4_m02d48835bc85a8a0 = 0;

      for (RecipeBookTabButton local7_6_m02d48835bc85a8a0 : this.tabButtons) {
         ExtendedRecipeBookCategory local8_7_m02d48835bc85a8a0 = local7_6_m02d48835bc85a8a0.getCategory();
         if (local8_7_m02d48835bc85a8a0 instanceof SearchRecipeBookCategory) {
            local7_6_m02d48835bc85a8a0.visible = true;
            local7_6_m02d48835bc85a8a0.setPosition(local2_1_m02d48835bc85a8a0, local3_2_m02d48835bc85a8a0 + 27 * local5_4_m02d48835bc85a8a0++);
         } else if (local7_6_m02d48835bc85a8a0.updateVisibility(this.book)) {
            local7_6_m02d48835bc85a8a0.setPosition(local2_1_m02d48835bc85a8a0, local3_2_m02d48835bc85a8a0 + 27 * local5_4_m02d48835bc85a8a0++);
            local7_6_m02d48835bc85a8a0.startAnimation(this.book, arg0_m02d48835bc85a8a0);
         }
      }
   }

   protected abstract Component getRecipeFilterName();

   public void slotClicked(@Nullable Slot arg0_m6a63d3fbcb02b2d0) {
      if (arg0_m6a63d3fbcb02b2d0 != null && this.isCraftingSlot(arg0_m6a63d3fbcb02b2d0)) {
         this.lastPlacedRecipe = null;
         this.ghostSlots.clear();
         if (this.isVisible()) {
            this.updateStackedContents();
         }
      }
   }

   private boolean isFiltering() {
      return this.book.isFiltering(this.menu.getRecipeBookType());
   }

   public void recipesUpdated() {
      this.selectMatchingRecipes();
      this.updateTabs(this.isFiltering());
      if (this.isVisible()) {
         this.updateCollections(false, this.isFiltering());
      }
   }

   private void updateCollections(boolean arg0_m809922fe223e739f, boolean arg1_m809922fe223e739f) {
      List<RecipeCollection> local3_1_m809922fe223e739f = this.book.getCollection(this.selectedTab.getCategory());
      List<RecipeCollection> local4_2_m809922fe223e739f = Lists.newArrayList(local3_1_m809922fe223e739f);
      local4_2_m809922fe223e739f.removeIf(arg0_mcd2d5a9cd2077d18 -> !arg0_mcd2d5a9cd2077d18.hasAnySelected());
      String local5_3_m809922fe223e739f = this.searchBox.getValue();
      if (!local5_3_m809922fe223e739f.isEmpty()) {
         ClientPacketListener local6_4_m809922fe223e739f = this.minecraft.getConnection();
         if (local6_4_m809922fe223e739f != null) {
            ObjectSet<RecipeCollection> local7_5_m809922fe223e739f = new ObjectLinkedOpenHashSet<>(
               local6_4_m809922fe223e739f.searchTrees().recipes().search(local5_3_m809922fe223e739f.toLowerCase(Locale.ROOT))
            );
            local4_2_m809922fe223e739f.removeIf(arg1_m110927770e867fec -> !local7_5_m809922fe223e739f.contains(arg1_m110927770e867fec));
         }
      }

      if (arg1_m809922fe223e739f) {
         local4_2_m809922fe223e739f.removeIf(arg0_m5ac33e53163888ae -> !arg0_m5ac33e53163888ae.hasCraftable());
      }

      this.recipeBookPage.updateCollections(local4_2_m809922fe223e739f, arg0_m809922fe223e739f, arg1_m809922fe223e739f);
   }

   private boolean tryPlaceRecipe(RecipeCollection arg0_m786bfed34f7a3e5d, RecipeDisplayId arg1_m786bfed34f7a3e5d) {
      if (!arg0_m786bfed34f7a3e5d.isCraftable(arg1_m786bfed34f7a3e5d) && arg1_m786bfed34f7a3e5d.equals(this.lastPlacedRecipe)) {
         return false;
      }

      this.lastPlacedRecipe = arg1_m786bfed34f7a3e5d;
      this.ghostSlots.clear();
      this.minecraft.gameMode.handlePlaceRecipe(this.minecraft.player.containerMenu.containerId, arg1_m786bfed34f7a3e5d, Screen.hasShiftDown());
      return true;
   }

   @Override
   public NarratableEntry.NarrationPriority narrationPriority() {
      return this.visible ? NarratableEntry.NarrationPriority.HOVERED : NarratableEntry.NarrationPriority.NONE;
   }

   private void updateFilterButtonTooltip() {
      this.filterButton.setTooltip(this.filterButton.isStateTriggered() ? Tooltip.create(this.getRecipeFilterName()) : Tooltip.create(ALL_RECIPES_TOOLTIP));
   }

   public void renderGhostRecipe(GuiGraphics arg0_m64ab1ea7ca0e355d, boolean arg1_m64ab1ea7ca0e355d) {
      this.ghostSlots.render(arg0_m64ab1ea7ca0e355d, this.minecraft, arg1_m64ab1ea7ca0e355d);
   }

   private void initVisuals() {
      boolean local1_1_md7841ecdb90c5880 = this.isFiltering();
      this.xOffset = this.widthTooNarrow ? 0 : 86;
      int local2_4_md7841ecdb90c5880 = this.getXOrigin();
      int local3_5_md7841ecdb90c5880 = this.getYOrigin();
      this.stackedContents.clear();
      this.minecraft.player.getInventory().fillStackedContents(this.stackedContents);
      this.menu.fillCraftSlotsStackedContents(this.stackedContents);
      String local4_8_md7841ecdb90c5880 = this.searchBox != null ? this.searchBox.getValue() : "";
      this.searchBox = new EditBox(
         this.minecraft.font, local2_4_md7841ecdb90c5880 + 25, local3_5_md7841ecdb90c5880 + 13, 81, 14, Component.translatable("itemGroup.search")
      );
      this.searchBox.setMaxLength(50);
      this.searchBox.setVisible(true);
      this.searchBox.setTextColor(16777215);
      this.searchBox.setValue(local4_8_md7841ecdb90c5880);
      this.searchBox.setHint(SEARCH_HINT);
      this.magnifierIconPlacement = ScreenRectangle.of(
         ScreenAxis.HORIZONTAL, local2_4_md7841ecdb90c5880 + 8, this.searchBox.getY(), this.searchBox.getX() - this.getXOrigin(), this.searchBox.getHeight()
      );
      this.recipeBookPage.init(this.minecraft, local2_4_md7841ecdb90c5880, local3_5_md7841ecdb90c5880);
      this.filterButton = new StateSwitchingButton(local2_4_md7841ecdb90c5880 + 110, local3_5_md7841ecdb90c5880 + 12, 26, 16, local1_1_md7841ecdb90c5880);
      this.updateFilterButtonTooltip();
      this.initFilterButtonTextures();
      this.tabButtons.clear();

      for (RecipeBookComponent.TabInfo local6_10_md7841ecdb90c5880 : this.tabInfos) {
         this.tabButtons.add(new RecipeBookTabButton(local6_10_md7841ecdb90c5880));
      }

      if (this.selectedTab != null) {
         this.selectedTab = this.tabButtons
            .stream()
            .filter(arg0_m9bac7dfc38dca277 -> arg0_m9bac7dfc38dca277.getCategory().equals(this.selectedTab.getCategory()))
            .findFirst()
            .orElse(null);
      }

      if (this.selectedTab == null) {
         this.selectedTab = this.tabButtons.get(0);
      }

      this.selectedTab.setStateTriggered(true);
      this.selectMatchingRecipes();
      this.updateTabs(local1_1_md7841ecdb90c5880);
      this.updateCollections(false, local1_1_md7841ecdb90c5880);
   }

   @Override
   public boolean mouseClicked(double arg0_me35a3f87e632f7f6, double arg1_me35a3f87e632f7f6, int arg2_me35a3f87e632f7f6) {
      if (this.isVisible() && !this.minecraft.player.isSpectator()) {
         if (this.recipeBookPage
            .mouseClicked(arg0_me35a3f87e632f7f6, arg1_me35a3f87e632f7f6, arg2_me35a3f87e632f7f6, this.getXOrigin(), this.getYOrigin(), 147, 166)) {
            RecipeDisplayId local6_1_me35a3f87e632f7f6 = this.recipeBookPage.getLastClickedRecipe();
            RecipeCollection local7_2_me35a3f87e632f7f6 = this.recipeBookPage.getLastClickedRecipeCollection();
            if (local6_1_me35a3f87e632f7f6 != null && local7_2_me35a3f87e632f7f6 != null) {
               if (!this.tryPlaceRecipe(local7_2_me35a3f87e632f7f6, local6_1_me35a3f87e632f7f6)) {
                  return false;
               }

               this.lastRecipeCollection = local7_2_me35a3f87e632f7f6;
               this.lastRecipe = local6_1_me35a3f87e632f7f6;
               if (!this.isOffsetNextToMainGUI()) {
                  this.setVisible(false);
               }
            }

            return true;
         } else {
            if (this.searchBox != null) {
               boolean local6_8_me35a3f87e632f7f6 = this.magnifierIconPlacement != null
                  && this.magnifierIconPlacement.containsPoint(Mth.floor(arg0_me35a3f87e632f7f6), Mth.floor(arg1_me35a3f87e632f7f6));
               if (local6_8_me35a3f87e632f7f6 || this.searchBox.mouseClicked(arg0_me35a3f87e632f7f6, arg1_me35a3f87e632f7f6, arg2_me35a3f87e632f7f6)) {
                  this.searchBox.setFocused(true);
                  return true;
               }

               this.searchBox.setFocused(false);
            }

            if (this.filterButton.mouseClicked(arg0_me35a3f87e632f7f6, arg1_me35a3f87e632f7f6, arg2_me35a3f87e632f7f6)) {
               boolean local6_12_me35a3f87e632f7f6 = this.toggleFiltering();
               this.filterButton.setStateTriggered(local6_12_me35a3f87e632f7f6);
               this.updateFilterButtonTooltip();
               this.sendUpdateSettings();
               this.updateCollections(false, local6_12_me35a3f87e632f7f6);
               return true;
            }

            for (RecipeBookTabButton local7_15_me35a3f87e632f7f6 : this.tabButtons) {
               if (local7_15_me35a3f87e632f7f6.mouseClicked(arg0_me35a3f87e632f7f6, arg1_me35a3f87e632f7f6, arg2_me35a3f87e632f7f6)) {
                  if (this.selectedTab != local7_15_me35a3f87e632f7f6) {
                     if (this.selectedTab != null) {
                        this.selectedTab.setStateTriggered(false);
                     }

                     this.selectedTab = local7_15_me35a3f87e632f7f6;
                     this.selectedTab.setStateTriggered(true);
                     this.updateCollections(true, this.isFiltering());
                  }

                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   protected abstract void fillGhostRecipe(GhostSlots var1, RecipeDisplay var2, ContextMap var3);

   private int getYOrigin() {
      return (this.height - 166) / 2;
   }

   private void updateStackedContents() {
      this.stackedContents.clear();
      this.minecraft.player.getInventory().fillStackedContents(this.stackedContents);
      this.menu.fillCraftSlotsStackedContents(this.stackedContents);
      this.selectMatchingRecipes();
      this.updateCollections(false, this.isFiltering());
   }

   protected void sendUpdateSettings() {
      if (this.minecraft.getConnection() != null) {
         RecipeBookType local1_1_m8a8fcd3503868244 = this.menu.getRecipeBookType();
         boolean local2_2_m8a8fcd3503868244 = this.book.getBookSettings().isOpen(local1_1_m8a8fcd3503868244);
         boolean local3_3_m8a8fcd3503868244 = this.book.getBookSettings().isFiltering(local1_1_m8a8fcd3503868244);
         this.minecraft
            .getConnection()
            .send(new ServerboundRecipeBookChangeSettingsPacket(local1_1_m8a8fcd3503868244, local2_2_m8a8fcd3503868244, local3_3_m8a8fcd3503868244));
      }
   }

   public boolean hasClickedOutside(
      double arg0_m253a3a3672093870,
      double arg1_m253a3a3672093870,
      int arg2_m253a3a3672093870,
      int arg3_m253a3a3672093870,
      int arg4_m253a3a3672093870,
      int arg5_m253a3a3672093870,
      int arg6_m253a3a3672093870
   ) {
      if (!this.isVisible()) {
         return true;
      }

      boolean local10_5_m253a3a3672093870 = arg0_m253a3a3672093870 < arg2_m253a3a3672093870
         || arg1_m253a3a3672093870 < arg3_m253a3a3672093870
         || arg0_m253a3a3672093870 >= arg2_m253a3a3672093870 + arg4_m253a3a3672093870
         || arg1_m253a3a3672093870 >= arg3_m253a3a3672093870 + arg5_m253a3a3672093870;
      boolean local11_8_m253a3a3672093870 = arg2_m253a3a3672093870 - 147 < arg0_m253a3a3672093870
         && arg0_m253a3a3672093870 < arg2_m253a3a3672093870
         && arg3_m253a3a3672093870 < arg1_m253a3a3672093870
         && arg1_m253a3a3672093870 < arg3_m253a3a3672093870 + arg5_m253a3a3672093870;
      return local10_5_m253a3a3672093870 && !local11_8_m253a3a3672093870 && !this.selectedTab.isHoveredOrFocused();
   }

   public void tick() {
      boolean local1_1_m7bd8042f546f2823 = this.isVisibleAccordingToBookData();
      if (this.isVisible() != local1_1_m7bd8042f546f2823) {
         this.setVisible(local1_1_m7bd8042f546f2823);
      }

      if (this.isVisible() && this.timesInventoryChanged != this.minecraft.player.getInventory().getTimesChanged()) {
         this.updateStackedContents();
         this.timesInventoryChanged = this.minecraft.player.getInventory().getTimesChanged();
      }
   }

   public void renderTooltip(GuiGraphics arg0_mc448d3164fbb43da, int arg1_mc448d3164fbb43da, int arg2_mc448d3164fbb43da, @Nullable Slot arg3_mc448d3164fbb43da) {
      if (this.isVisible()) {
         this.recipeBookPage.renderTooltip(arg0_mc448d3164fbb43da, arg1_mc448d3164fbb43da, arg2_mc448d3164fbb43da);
         this.ghostSlots.renderTooltip(arg0_mc448d3164fbb43da, this.minecraft, arg1_mc448d3164fbb43da, arg2_mc448d3164fbb43da, arg3_mc448d3164fbb43da);
      }
   }

   protected abstract void initFilterButtonTextures();

   private int getXOrigin() {
      return (this.width - 147) / 2 - this.xOffset;
   }

   public void fillGhostRecipe(RecipeDisplay arg0_m0b8028626e0e6248) {
      this.ghostSlots.clear();
      ContextMap local2_1_m0b8028626e0e6248 = SlotDisplayContext.fromLevel(Objects.requireNonNull(this.minecraft.level));
      this.fillGhostRecipe(this.ghostSlots, arg0_m0b8028626e0e6248, local2_1_m0b8028626e0e6248);
   }

   @Override
   public void updateNarration(NarrationElementOutput arg0_m5a47bcf1be51a3df) {
      List<NarratableEntry> local2_1_m5a47bcf1be51a3df = Lists.newArrayList();
      this.recipeBookPage.listButtons(arg1_mc19d3bd36b3d9e47 -> {
         if (arg1_mc19d3bd36b3d9e47.isActive()) {
            local2_1_m5a47bcf1be51a3df.add(arg1_mc19d3bd36b3d9e47);
         }
      });
      local2_1_m5a47bcf1be51a3df.add(this.searchBox);
      local2_1_m5a47bcf1be51a3df.add(this.filterButton);
      local2_1_m5a47bcf1be51a3df.addAll(this.tabButtons);
      Screen.NarratableSearchResult local3_2_m5a47bcf1be51a3df = Screen.findNarratableWidget(local2_1_m5a47bcf1be51a3df, null);
      if (local3_2_m5a47bcf1be51a3df != null) {
         local3_2_m5a47bcf1be51a3df.entry.updateNarration(arg0_m5a47bcf1be51a3df.nest());
      }
   }

   private boolean isOffsetNextToMainGUI() {
      return this.xOffset == 86;
   }

   public void recipeShown(RecipeDisplayId arg0_m21df746769990352) {
      this.minecraft.player.removeRecipeHighlight(arg0_m21df746769990352);
   }

   @Override
   public boolean isFocused() {
      return false;
   }

   public void toggleVisibility() {
      this.setVisible(!this.isVisible());
   }

   private boolean toggleFiltering() {
      RecipeBookType local1_1_m4e093e3d2edd39c3 = this.menu.getRecipeBookType();
      boolean local2_4_m4e093e3d2edd39c3 = !this.book.isFiltering(local1_1_m4e093e3d2edd39c3);
      this.book.setFiltering(local1_1_m4e093e3d2edd39c3, local2_4_m4e093e3d2edd39c3);
      return local2_4_m4e093e3d2edd39c3;
   }

   public int updateScreenPosition(int arg0_m3ea1835252421de6, int arg1_m3ea1835252421de6) {
      int local3_1_m3ea1835252421de6;
      if (this.isVisible() && !this.widthTooNarrow) {
         local3_1_m3ea1835252421de6 = 177 + (arg0_m3ea1835252421de6 - arg1_m3ea1835252421de6 - 200) / 2;
      } else {
         local3_1_m3ea1835252421de6 = (arg0_m3ea1835252421de6 - arg1_m3ea1835252421de6) / 2;
      }

      return local3_1_m3ea1835252421de6;
   }

   @Override
   public void render(GuiGraphics arg0_m431e7918500732e1, int arg1_m431e7918500732e1, int arg2_m431e7918500732e1, float arg3_m431e7918500732e1) {
      if (this.isVisible()) {
         if (!Screen.hasControlDown()) {
            this.time += arg3_m431e7918500732e1;
         }

         arg0_m431e7918500732e1.pose().pushPose();
         arg0_m431e7918500732e1.pose().translate(0.0F, 0.0F, 100.0F);
         int local5_2_m431e7918500732e1 = this.getXOrigin();
         int local6_3_m431e7918500732e1 = this.getYOrigin();
         arg0_m431e7918500732e1.blit(
            RenderType::guiTextured, RECIPE_BOOK_LOCATION, local5_2_m431e7918500732e1, local6_3_m431e7918500732e1, 1.0F, 1.0F, 147, 166, 256, 256
         );
         this.searchBox.render(arg0_m431e7918500732e1, arg1_m431e7918500732e1, arg2_m431e7918500732e1, arg3_m431e7918500732e1);

         for (RecipeBookTabButton local8_5_m431e7918500732e1 : this.tabButtons) {
            local8_5_m431e7918500732e1.render(arg0_m431e7918500732e1, arg1_m431e7918500732e1, arg2_m431e7918500732e1, arg3_m431e7918500732e1);
         }

         this.filterButton.render(arg0_m431e7918500732e1, arg1_m431e7918500732e1, arg2_m431e7918500732e1, arg3_m431e7918500732e1);
         this.recipeBookPage
            .render(
               arg0_m431e7918500732e1,
               local5_2_m431e7918500732e1,
               local6_3_m431e7918500732e1,
               arg1_m431e7918500732e1,
               arg2_m431e7918500732e1,
               arg3_m431e7918500732e1
            );
         arg0_m431e7918500732e1.pose().popPose();
      }
   }

   private boolean isVisibleAccordingToBookData() {
      return this.book.isOpen(this.menu.getRecipeBookType());
   }

   @Override
   public void setFocused(boolean arg0_m29e1cb6c28c62a53) {
   }

   @Override
   public boolean charTyped(char arg0_m1c383eafcadd42df, int arg1_m1c383eafcadd42df) {
      if (this.ignoreTextInput) {
         return false;
      } else if (!this.isVisible() || this.minecraft.player.isSpectator()) {
         return false;
      } else if (this.searchBox.charTyped(arg0_m1c383eafcadd42df, arg1_m1c383eafcadd42df)) {
         this.checkSearchStringUpdate();
         return true;
      } else {
         return GuiEventListener.super.charTyped(arg0_m1c383eafcadd42df, arg1_m1c383eafcadd42df);
      }
   }

   protected void setVisible(boolean arg0_m2d7d396eb3f312e5) {
      if (arg0_m2d7d396eb3f312e5) {
         this.initVisuals();
      }

      this.visible = arg0_m2d7d396eb3f312e5;
      this.book.setOpen(this.menu.getRecipeBookType(), arg0_m2d7d396eb3f312e5);
      if (!arg0_m2d7d396eb3f312e5) {
         this.recipeBookPage.setInvisible();
      }

      this.sendUpdateSettings();
   }

   @OnlyIn(Dist.CLIENT)
   public record TabInfo(ItemStack primaryIcon, Optional<ItemStack> secondaryIcon, ExtendedRecipeBookCategory category) {
      public TabInfo(SearchRecipeBookCategory var1) {
         this(new ItemStack(Items.COMPASS), Optional.empty(), var1);
      }

      public TabInfo(Item var1, RecipeBookCategory var2) {
         this(new ItemStack(var1), Optional.empty(), var2);
      }

      public TabInfo(Item var1, Item var2, RecipeBookCategory var3) {
         this(new ItemStack(var1), Optional.of(new ItemStack(var2)), var3);
      }
   }
}

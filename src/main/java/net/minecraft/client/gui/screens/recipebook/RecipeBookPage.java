package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RecipeBookPage {
   public static final int ITEMS_PER_PAGE = 20;
   private static final WidgetSprites PAGE_FORWARD_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("recipe_book/page_forward"), ResourceLocation.withDefaultNamespace("recipe_book/page_forward_highlighted")
   );
   private static final WidgetSprites PAGE_BACKWARD_SPRITES = new WidgetSprites(
      ResourceLocation.withDefaultNamespace("recipe_book/page_backward"), ResourceLocation.withDefaultNamespace("recipe_book/page_backward_highlighted")
   );
   private final List<RecipeButton> buttons = Lists.newArrayListWithCapacity(20);
   @Nullable
   private RecipeButton hoveredButton;
   private final OverlayRecipeComponent overlay;
   private Minecraft minecraft;
   private final RecipeBookComponent<?> parent;
   private List<RecipeCollection> recipeCollections = ImmutableList.of();
   private StateSwitchingButton forwardButton;
   private StateSwitchingButton backButton;
   private int totalPages;
   private int currentPage;
   private ClientRecipeBook recipeBook;
   @Nullable
   private RecipeDisplayId lastClickedRecipe;
   @Nullable
   private RecipeCollection lastClickedRecipeCollection;
   private boolean isFiltering;

   public void setInvisible() {
      this.overlay.setVisible(false);
   }

   @Nullable
   public RecipeCollection getLastClickedRecipeCollection() {
      return this.lastClickedRecipeCollection;
   }

   public void init(Minecraft arg0_ma3fae3ea6e3a4edc, int arg1_ma3fae3ea6e3a4edc, int arg2_ma3fae3ea6e3a4edc) {
      this.minecraft = arg0_ma3fae3ea6e3a4edc;
      this.recipeBook = arg0_ma3fae3ea6e3a4edc.player.getRecipeBook();

      for (int local4_1_ma3fae3ea6e3a4edc = 0; local4_1_ma3fae3ea6e3a4edc < this.buttons.size(); local4_1_ma3fae3ea6e3a4edc++) {
         this.buttons
            .get(local4_1_ma3fae3ea6e3a4edc)
            .setPosition(
               arg1_ma3fae3ea6e3a4edc + 11 + 25 * (local4_1_ma3fae3ea6e3a4edc % 5), arg2_ma3fae3ea6e3a4edc + 31 + 25 * (local4_1_ma3fae3ea6e3a4edc / 5)
            );
      }

      this.forwardButton = new StateSwitchingButton(arg1_ma3fae3ea6e3a4edc + 93, arg2_ma3fae3ea6e3a4edc + 137, 12, 17, false);
      this.forwardButton.initTextureValues(PAGE_FORWARD_SPRITES);
      this.backButton = new StateSwitchingButton(arg1_ma3fae3ea6e3a4edc + 38, arg2_ma3fae3ea6e3a4edc + 137, 12, 17, true);
      this.backButton.initTextureValues(PAGE_BACKWARD_SPRITES);
   }

   public RecipeBookPage(RecipeBookComponent<?> arg0_mc5160735b0315593, SlotSelectTime arg1_mc5160735b0315593, boolean arg2_mc5160735b0315593) {
      this.parent = arg0_mc5160735b0315593;
      this.overlay = new OverlayRecipeComponent(arg1_mc5160735b0315593, arg2_mc5160735b0315593);

      for (int local4_1_mc5160735b0315593 = 0; local4_1_mc5160735b0315593 < 20; local4_1_mc5160735b0315593++) {
         this.buttons.add(new RecipeButton(arg1_mc5160735b0315593));
      }
   }

   public ClientRecipeBook getRecipeBook() {
      return this.recipeBook;
   }

   @Nullable
   public RecipeDisplayId getLastClickedRecipe() {
      return this.lastClickedRecipe;
   }

   public void updateCollections(List<RecipeCollection> arg0_m6cdf3672f22682fd, boolean arg1_m6cdf3672f22682fd, boolean arg2_m6cdf3672f22682fd) {
      this.recipeCollections = arg0_m6cdf3672f22682fd;
      this.isFiltering = arg2_m6cdf3672f22682fd;
      this.totalPages = (int)Math.ceil(arg0_m6cdf3672f22682fd.size() / 20.0);
      if (this.totalPages <= this.currentPage || arg1_m6cdf3672f22682fd) {
         this.currentPage = 0;
      }

      this.updateButtonsForPage();
   }

   public boolean mouseClicked(
      double arg0_m9dea409c9d701d1b,
      double arg1_m9dea409c9d701d1b,
      int arg2_m9dea409c9d701d1b,
      int arg3_m9dea409c9d701d1b,
      int arg4_m9dea409c9d701d1b,
      int arg5_m9dea409c9d701d1b,
      int arg6_m9dea409c9d701d1b
   ) {
      this.lastClickedRecipe = null;
      this.lastClickedRecipeCollection = null;
      if (this.overlay.isVisible()) {
         if (this.overlay.mouseClicked(arg0_m9dea409c9d701d1b, arg1_m9dea409c9d701d1b, arg2_m9dea409c9d701d1b)) {
            this.lastClickedRecipe = this.overlay.getLastRecipeClicked();
            this.lastClickedRecipeCollection = this.overlay.getRecipeCollection();
         } else {
            this.overlay.setVisible(false);
         }

         return true;
      } else {
         if (this.forwardButton.mouseClicked(arg0_m9dea409c9d701d1b, arg1_m9dea409c9d701d1b, arg2_m9dea409c9d701d1b)) {
            this.currentPage++;
            this.updateButtonsForPage();
            return true;
         }

         if (this.backButton.mouseClicked(arg0_m9dea409c9d701d1b, arg1_m9dea409c9d701d1b, arg2_m9dea409c9d701d1b)) {
            this.currentPage--;
            this.updateButtonsForPage();
            return true;
         }

         ContextMap local10_6_m9dea409c9d701d1b = SlotDisplayContext.fromLevel(this.minecraft.level);

         for (RecipeButton local12_8_m9dea409c9d701d1b : this.buttons) {
            if (local12_8_m9dea409c9d701d1b.mouseClicked(arg0_m9dea409c9d701d1b, arg1_m9dea409c9d701d1b, arg2_m9dea409c9d701d1b)) {
               if (arg2_m9dea409c9d701d1b == 0) {
                  this.lastClickedRecipe = local12_8_m9dea409c9d701d1b.getCurrentRecipe();
                  this.lastClickedRecipeCollection = local12_8_m9dea409c9d701d1b.getCollection();
               } else if (arg2_m9dea409c9d701d1b == 1 && !this.overlay.isVisible() && !local12_8_m9dea409c9d701d1b.isOnlyOption()) {
                  this.overlay
                     .init(
                        local12_8_m9dea409c9d701d1b.getCollection(),
                        local10_6_m9dea409c9d701d1b,
                        this.isFiltering,
                        local12_8_m9dea409c9d701d1b.getX(),
                        local12_8_m9dea409c9d701d1b.getY(),
                        arg3_m9dea409c9d701d1b + arg5_m9dea409c9d701d1b / 2,
                        arg4_m9dea409c9d701d1b + 13 + arg6_m9dea409c9d701d1b / 2,
                        local12_8_m9dea409c9d701d1b.getWidth()
                     );
               }

               return true;
            }
         }

         return false;
      }
   }

   private void updateButtonsForPage() {
      int local1_1_m32e32b722b17abfd = 20 * this.currentPage;
      ContextMap local2_2_m32e32b722b17abfd = SlotDisplayContext.fromLevel(this.minecraft.level);

      for (int local3_3_m32e32b722b17abfd = 0; local3_3_m32e32b722b17abfd < this.buttons.size(); local3_3_m32e32b722b17abfd++) {
         RecipeButton local4_4_m32e32b722b17abfd = this.buttons.get(local3_3_m32e32b722b17abfd);
         if (local1_1_m32e32b722b17abfd + local3_3_m32e32b722b17abfd < this.recipeCollections.size()) {
            RecipeCollection local5_5_m32e32b722b17abfd = this.recipeCollections.get(local1_1_m32e32b722b17abfd + local3_3_m32e32b722b17abfd);
            local4_4_m32e32b722b17abfd.init(local5_5_m32e32b722b17abfd, this.isFiltering, this, local2_2_m32e32b722b17abfd);
            local4_4_m32e32b722b17abfd.visible = true;
         } else {
            local4_4_m32e32b722b17abfd.visible = false;
         }
      }

      this.updateArrowButtons();
   }

   public void recipeShown(RecipeDisplayId arg0_mdebc001aa9908807) {
      this.parent.recipeShown(arg0_mdebc001aa9908807);
   }

   private void updateArrowButtons() {
      this.forwardButton.visible = this.totalPages > 1 && this.currentPage < this.totalPages - 1;
      this.backButton.visible = this.totalPages > 1 && this.currentPage > 0;
   }

   public void render(
      GuiGraphics arg0_m06fd2f6aff2f7801,
      int arg1_m06fd2f6aff2f7801,
      int arg2_m06fd2f6aff2f7801,
      int arg3_m06fd2f6aff2f7801,
      int arg4_m06fd2f6aff2f7801,
      float arg5_m06fd2f6aff2f7801
   ) {
      if (this.totalPages > 1) {
         Component local7_1_m06fd2f6aff2f7801 = Component.translatable("gui.recipebook.page", this.currentPage + 1, this.totalPages);
         int local8_2_m06fd2f6aff2f7801 = this.minecraft.font.width(local7_1_m06fd2f6aff2f7801);
         arg0_m06fd2f6aff2f7801.drawString(
            this.minecraft.font, local7_1_m06fd2f6aff2f7801, arg1_m06fd2f6aff2f7801 - local8_2_m06fd2f6aff2f7801 / 2 + 73, arg2_m06fd2f6aff2f7801 + 141, -1
         );
      }

      this.hoveredButton = null;

      for (RecipeButton local8_5_m06fd2f6aff2f7801 : this.buttons) {
         local8_5_m06fd2f6aff2f7801.render(arg0_m06fd2f6aff2f7801, arg3_m06fd2f6aff2f7801, arg4_m06fd2f6aff2f7801, arg5_m06fd2f6aff2f7801);
         if (local8_5_m06fd2f6aff2f7801.visible && local8_5_m06fd2f6aff2f7801.isHoveredOrFocused()) {
            this.hoveredButton = local8_5_m06fd2f6aff2f7801;
         }
      }

      this.backButton.render(arg0_m06fd2f6aff2f7801, arg3_m06fd2f6aff2f7801, arg4_m06fd2f6aff2f7801, arg5_m06fd2f6aff2f7801);
      this.forwardButton.render(arg0_m06fd2f6aff2f7801, arg3_m06fd2f6aff2f7801, arg4_m06fd2f6aff2f7801, arg5_m06fd2f6aff2f7801);
      this.overlay.render(arg0_m06fd2f6aff2f7801, arg3_m06fd2f6aff2f7801, arg4_m06fd2f6aff2f7801, arg5_m06fd2f6aff2f7801);
   }

   protected void listButtons(Consumer<AbstractWidget> arg0_m70dfdb19d4af205c) {
      arg0_m70dfdb19d4af205c.accept(this.forwardButton);
      arg0_m70dfdb19d4af205c.accept(this.backButton);
      this.buttons.forEach(arg0_m70dfdb19d4af205c);
   }

   public void renderTooltip(GuiGraphics arg0_m3f10a5c0f194d417, int arg1_m3f10a5c0f194d417, int arg2_m3f10a5c0f194d417) {
      if (this.minecraft.screen != null && this.hoveredButton != null && !this.overlay.isVisible()) {
         ItemStack local4_1_m3f10a5c0f194d417 = this.hoveredButton.getDisplayStack();
         ResourceLocation local5_2_m3f10a5c0f194d417 = local4_1_m3f10a5c0f194d417.get(DataComponents.TOOLTIP_STYLE);
         arg0_m3f10a5c0f194d417.renderComponentTooltip(
            this.minecraft.font,
            this.hoveredButton.getTooltipText(local4_1_m3f10a5c0f194d417),
            arg1_m3f10a5c0f194d417,
            arg2_m3f10a5c0f194d417,
            local5_2_m3f10a5c0f194d417
         );
      }
   }
}

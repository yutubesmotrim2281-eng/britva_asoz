package net.minecraft.client.gui.screens.recipebook;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RecipeButton extends AbstractWidget {
   private static final ResourceLocation SLOT_MANY_CRAFTABLE_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/slot_many_craftable");
   private static final ResourceLocation SLOT_CRAFTABLE_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/slot_craftable");
   private static final ResourceLocation SLOT_MANY_UNCRAFTABLE_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/slot_many_uncraftable");
   private static final ResourceLocation SLOT_UNCRAFTABLE_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/slot_uncraftable");
   private static final float ANIMATION_TIME = 15.0F;
   private static final int BACKGROUND_SIZE = 25;
   private static final Component MORE_RECIPES_TOOLTIP = Component.translatable("gui.recipebook.moreRecipes");
   private RecipeCollection collection = RecipeCollection.EMPTY;
   private List<RecipeButton.ResolvedEntry> selectedEntries = List.of();
   private boolean allRecipesHaveSameResultDisplay;
   private final SlotSelectTime slotSelectTime;
   private float animationTime;

   public RecipeCollection getCollection() {
      return this.collection;
   }

   public ItemStack getDisplayStack() {
      int local1_1_m6115ef1f79320021 = this.slotSelectTime.currentIndex();
      int local2_2_m6115ef1f79320021 = this.selectedEntries.size();
      int local3_3_m6115ef1f79320021 = local1_1_m6115ef1f79320021 / local2_2_m6115ef1f79320021;
      int local4_4_m6115ef1f79320021 = local1_1_m6115ef1f79320021 - local2_2_m6115ef1f79320021 * local3_3_m6115ef1f79320021;
      return this.selectedEntries.get(local4_4_m6115ef1f79320021).selectItem(local3_3_m6115ef1f79320021);
   }

   public boolean isOnlyOption() {
      return this.selectedEntries.size() == 1;
   }

   public RecipeButton(SlotSelectTime arg0_mc3c3450ddc5decdc) {
      super(0, 0, 25, 25, CommonComponents.EMPTY);
      this.slotSelectTime = arg0_mc3c3450ddc5decdc;
   }

   public void init(
      RecipeCollection arg0_m0b2993c5a901ccff, boolean arg1_m0b2993c5a901ccff, RecipeBookPage arg2_m0b2993c5a901ccff, ContextMap arg3_m0b2993c5a901ccff
   ) {
      this.collection = arg0_m0b2993c5a901ccff;
      List<RecipeDisplayEntry> local5_3_m0b2993c5a901ccff = arg0_m0b2993c5a901ccff.getSelectedRecipes(
         arg1_m0b2993c5a901ccff ? RecipeCollection.CraftableStatus.CRAFTABLE : RecipeCollection.CraftableStatus.ANY
      );
      this.selectedEntries = local5_3_m0b2993c5a901ccff.stream()
         .map(arg1_m41f83fe585bb7c79 -> new RecipeButton.ResolvedEntry(arg1_m41f83fe585bb7c79.id(), arg1_m41f83fe585bb7c79.resultItems(arg3_m0b2993c5a901ccff)))
         .toList();
      this.allRecipesHaveSameResultDisplay = allRecipesHaveSameResultDisplay(this.selectedEntries);
      List<RecipeDisplayId> local6_4_m0b2993c5a901ccff = local5_3_m0b2993c5a901ccff.stream()
         .map(RecipeDisplayEntry::id)
         .filter(arg2_m0b2993c5a901ccff.getRecipeBook()::willHighlight)
         .toList();
      if (!local6_4_m0b2993c5a901ccff.isEmpty()) {
         local6_4_m0b2993c5a901ccff.forEach(arg2_m0b2993c5a901ccff::recipeShown);
         this.animationTime = 15.0F;
      }
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput arg0_m39f8be4bf2739fbf) {
      arg0_m39f8be4bf2739fbf.add(NarratedElementType.TITLE, Component.translatable("narration.recipe", this.getDisplayStack().getHoverName()));
      if (this.hasMultipleRecipes()) {
         arg0_m39f8be4bf2739fbf.add(
            NarratedElementType.USAGE, Component.translatable("narration.button.usage.hovered"), Component.translatable("narration.recipe.usage.more")
         );
      } else {
         arg0_m39f8be4bf2739fbf.add(NarratedElementType.USAGE, Component.translatable("narration.button.usage.hovered"));
      }
   }

   private static boolean allRecipesHaveSameResultDisplay(List<RecipeButton.ResolvedEntry> arg0_mf5b1bd8fd038ac81) {
      Iterator<ItemStack> local1_1_mf5b1bd8fd038ac81 = arg0_mf5b1bd8fd038ac81.stream()
         .flatMap(arg0_mb2902497b3ad46d9 -> arg0_mb2902497b3ad46d9.displayItems().stream())
         .iterator();
      if (!local1_1_mf5b1bd8fd038ac81.hasNext()) {
         return true;
      }

      ItemStack local2_3_mf5b1bd8fd038ac81 = local1_1_mf5b1bd8fd038ac81.next();

      while (local1_1_mf5b1bd8fd038ac81.hasNext()) {
         ItemStack local3_4_mf5b1bd8fd038ac81 = local1_1_mf5b1bd8fd038ac81.next();
         if (!ItemStack.isSameItemSameComponents(local2_3_mf5b1bd8fd038ac81, local3_4_mf5b1bd8fd038ac81)) {
            return false;
         }
      }

      return true;
   }

   public List<Component> getTooltipText(ItemStack arg0_m05b06c458597db6d) {
      List<Component> local2_1_m05b06c458597db6d = new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), arg0_m05b06c458597db6d));
      if (this.hasMultipleRecipes()) {
         local2_1_m05b06c458597db6d.add(MORE_RECIPES_TOOLTIP);
      }

      return local2_1_m05b06c458597db6d;
   }

   @Override
   public int getWidth() {
      return 25;
   }

   private boolean hasMultipleRecipes() {
      return this.selectedEntries.size() > 1;
   }

   @Override
   protected boolean isValidClickButton(int arg0_mc1675971df5d6778) {
      return arg0_mc1675971df5d6778 == 0 || arg0_mc1675971df5d6778 == 1;
   }

   public RecipeDisplayId getCurrentRecipe() {
      int local1_1_m4cd968ecf882ea57 = this.slotSelectTime.currentIndex() % this.selectedEntries.size();
      return this.selectedEntries.get(local1_1_m4cd968ecf882ea57).id;
   }

   @Override
   public void renderWidget(GuiGraphics arg0_m426c1b3edb653a9c, int arg1_m426c1b3edb653a9c, int arg2_m426c1b3edb653a9c, float arg3_m426c1b3edb653a9c) {
      ResourceLocation local5_1_m426c1b3edb653a9c;
      if (this.collection.hasCraftable()) {
         if (this.hasMultipleRecipes()) {
            local5_1_m426c1b3edb653a9c = SLOT_MANY_CRAFTABLE_SPRITE;
         } else {
            local5_1_m426c1b3edb653a9c = SLOT_CRAFTABLE_SPRITE;
         }
      } else if (this.hasMultipleRecipes()) {
         local5_1_m426c1b3edb653a9c = SLOT_MANY_UNCRAFTABLE_SPRITE;
      } else {
         local5_1_m426c1b3edb653a9c = SLOT_UNCRAFTABLE_SPRITE;
      }

      boolean local6_10_m426c1b3edb653a9c = this.animationTime > 0.0F;
      if (local6_10_m426c1b3edb653a9c) {
         float local7_11_m426c1b3edb653a9c = 1.0F + 0.1F * (float)Math.sin(this.animationTime / 15.0F * (float) Math.PI);
         arg0_m426c1b3edb653a9c.pose().pushPose();
         arg0_m426c1b3edb653a9c.pose().translate(this.getX() + 8, this.getY() + 12, 0.0F);
         arg0_m426c1b3edb653a9c.pose().scale(local7_11_m426c1b3edb653a9c, local7_11_m426c1b3edb653a9c, 1.0F);
         arg0_m426c1b3edb653a9c.pose().translate(-(this.getX() + 8), -(this.getY() + 12), 0.0F);
         this.animationTime -= arg3_m426c1b3edb653a9c;
      }

      arg0_m426c1b3edb653a9c.blitSprite(RenderType::guiTextured, local5_1_m426c1b3edb653a9c, this.getX(), this.getY(), this.width, this.height);
      ItemStack local7_13_m426c1b3edb653a9c = this.getDisplayStack();
      int local8_14_m426c1b3edb653a9c = 4;
      if (this.hasMultipleRecipes() && this.allRecipesHaveSameResultDisplay) {
         arg0_m426c1b3edb653a9c.renderItem(
            local7_13_m426c1b3edb653a9c, this.getX() + local8_14_m426c1b3edb653a9c + 1, this.getY() + local8_14_m426c1b3edb653a9c + 1, 0, 10
         );
         local8_14_m426c1b3edb653a9c--;
      }

      arg0_m426c1b3edb653a9c.renderFakeItem(local7_13_m426c1b3edb653a9c, this.getX() + local8_14_m426c1b3edb653a9c, this.getY() + local8_14_m426c1b3edb653a9c);
      if (local6_10_m426c1b3edb653a9c) {
         arg0_m426c1b3edb653a9c.pose().popPose();
      }
   }

   @OnlyIn(Dist.CLIENT)
   record ResolvedEntry(RecipeDisplayId id, List<ItemStack> displayItems) {
      public ItemStack selectItem(int arg0_mdcb5072445418668) {
         if (this.displayItems.isEmpty()) {
            return ItemStack.EMPTY;
         }

         int local2_2_mdcb5072445418668 = arg0_mdcb5072445418668 % this.displayItems.size();
         return this.displayItems.get(local2_2_mdcb5072445418668);
      }
   }
}

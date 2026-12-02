package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

public abstract class AbstractCraftingMenu extends RecipeBookMenu {
   private final int width;
   private final int height;
   protected final CraftingContainer craftSlots;
   protected final ResultContainer resultSlots = new ResultContainer();

   public int getGridWidth() {
      return this.width;
   }

   public AbstractCraftingMenu(MenuType<?> arg0_m6f827cd8f6ae1df9, int arg1_m6f827cd8f6ae1df9, int arg2_m6f827cd8f6ae1df9, int arg3_m6f827cd8f6ae1df9) {
      super(arg0_m6f827cd8f6ae1df9, arg1_m6f827cd8f6ae1df9);
      this.width = arg2_m6f827cd8f6ae1df9;
      this.height = arg3_m6f827cd8f6ae1df9;
      this.craftSlots = new TransientCraftingContainer(this, arg2_m6f827cd8f6ae1df9, arg3_m6f827cd8f6ae1df9);
   }

   @Override
   public void fillCraftSlotsStackedContents(StackedItemContents arg0_mfe47e72e8bc87302) {
      this.craftSlots.fillStackedContents(arg0_mfe47e72e8bc87302);
   }

   protected abstract Player owner();

   protected Slot addResultSlot(Player arg0_m90ed229cc2a8da60, int arg1_m90ed229cc2a8da60, int arg2_m90ed229cc2a8da60) {
      return this.addSlot(new ResultSlot(arg0_m90ed229cc2a8da60, this.craftSlots, this.resultSlots, 0, arg1_m90ed229cc2a8da60, arg2_m90ed229cc2a8da60));
   }

   @Override
   public RecipeBookMenu.PostPlaceAction handlePlacement(
      boolean arg0_me7cb8352174cfb62,
      boolean arg1_me7cb8352174cfb62,
      RecipeHolder<?> arg2_me7cb8352174cfb62,
      ServerLevel arg3_me7cb8352174cfb62,
      Inventory arg4_me7cb8352174cfb62
   ) {
      RecipeHolder<CraftingRecipe> local6_1_me7cb8352174cfb62 = (RecipeHolder<CraftingRecipe>)arg2_me7cb8352174cfb62;
      this.beginPlacingRecipe();

      RecipeBookMenu.PostPlaceAction local7_4_me7cb8352174cfb62;
      try {
         List<Slot> local8_3_me7cb8352174cfb62 = this.getInputGridSlots();
         local7_4_me7cb8352174cfb62 = ServerPlaceRecipe.placeRecipe(
            new ServerPlaceRecipe.CraftingMenuAccess<CraftingRecipe>() {
               @Override
               public void fillCraftSlotsStackedContents(StackedItemContents var1) {
                  AbstractCraftingMenu.this.fillCraftSlotsStackedContents(var1);
               }

               @Override
               public void clearCraftingContent() {
                  AbstractCraftingMenu.this.resultSlots.clearContent();
                  AbstractCraftingMenu.this.craftSlots.clearContent();
               }

               @Override
               public boolean recipeMatches(RecipeHolder<CraftingRecipe> var1) {
                  return ((CraftingRecipe)var1.value()).matches(AbstractCraftingMenu.this.craftSlots.asCraftInput(), AbstractCraftingMenu.this.owner().level());
               }
            },
            this.width,
            this.height,
            local8_3_me7cb8352174cfb62,
            local8_3_me7cb8352174cfb62,
            arg4_me7cb8352174cfb62,
            local6_1_me7cb8352174cfb62,
            arg0_me7cb8352174cfb62,
            arg1_me7cb8352174cfb62
         );
      } finally {
         this.finishPlacingRecipe(arg3_me7cb8352174cfb62, (RecipeHolder<CraftingRecipe>)arg2_me7cb8352174cfb62);
      }

      return local7_4_me7cb8352174cfb62;
   }

   protected void beginPlacingRecipe() {
   }

   public abstract Slot getResultSlot();

   protected void addCraftingGridSlots(int arg0_m8a3a4ac97df7beeb, int arg1_m8a3a4ac97df7beeb) {
      for (int local3_1_m8a3a4ac97df7beeb = 0; local3_1_m8a3a4ac97df7beeb < this.width; local3_1_m8a3a4ac97df7beeb++) {
         for (int local4_2_m8a3a4ac97df7beeb = 0; local4_2_m8a3a4ac97df7beeb < this.height; local4_2_m8a3a4ac97df7beeb++) {
            this.addSlot(
               new Slot(
                  this.craftSlots,
                  local4_2_m8a3a4ac97df7beeb + local3_1_m8a3a4ac97df7beeb * this.width,
                  arg0_m8a3a4ac97df7beeb + local4_2_m8a3a4ac97df7beeb * 18,
                  arg1_m8a3a4ac97df7beeb + local3_1_m8a3a4ac97df7beeb * 18
               )
            );
         }
      }
   }

   protected void finishPlacingRecipe(ServerLevel arg0_m273e18308f0de3f8, RecipeHolder<CraftingRecipe> arg1_m273e18308f0de3f8) {
   }

   public abstract List<Slot> getInputGridSlots();

   public int getGridHeight() {
      return this.height;
   }
}

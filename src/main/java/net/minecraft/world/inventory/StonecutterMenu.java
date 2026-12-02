package net.minecraft.world.inventory;

import java.util.List;
import java.util.Optional;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class StonecutterMenu extends AbstractContainerMenu {
   public static final int INPUT_SLOT = 0;
   public static final int RESULT_SLOT = 1;
   private static final int INV_SLOT_START = 2;
   private static final int INV_SLOT_END = 29;
   private static final int USE_ROW_SLOT_START = 29;
   private static final int USE_ROW_SLOT_END = 38;
   private final ContainerLevelAccess access;
   final DataSlot selectedRecipeIndex = DataSlot.standalone();
   private final Level level;
   private SelectableRecipe.SingleInputSet<StonecutterRecipe> recipesForInput = SelectableRecipe.SingleInputSet.empty();
   private ItemStack input = ItemStack.EMPTY;
   long lastSoundTime;
   final Slot inputSlot;
   final Slot resultSlot;
   Runnable slotUpdateListener = () -> {};
   public final Container container = new SimpleContainer(1) {
      @Override
      public void setChanged() {
         super.setChanged();
         StonecutterMenu.this.slotsChanged(this);
         StonecutterMenu.this.slotUpdateListener.run();
      }
   };
   final ResultContainer resultContainer = new ResultContainer();

   void setupResultSlot(int arg0_mb754e527b773da4a) {
      Optional<RecipeHolder<StonecutterRecipe>> local2_2_mb754e527b773da4a;
      if (!this.recipesForInput.isEmpty() && this.isValidRecipeIndex(arg0_mb754e527b773da4a)) {
         SelectableRecipe.SingleInputEntry<StonecutterRecipe> local3_1_mb754e527b773da4a = this.recipesForInput.entries().get(arg0_mb754e527b773da4a);
         local2_2_mb754e527b773da4a = local3_1_mb754e527b773da4a.recipe().recipe();
      } else {
         local2_2_mb754e527b773da4a = Optional.empty();
      }

      local2_2_mb754e527b773da4a.ifPresentOrElse(arg0_md177cf96acdb06b3 -> {
         this.resultContainer.setRecipeUsed((RecipeHolder<?>)arg0_md177cf96acdb06b3);
         this.resultSlot.set(arg0_md177cf96acdb06b3.value().assemble(new SingleRecipeInput(this.container.getItem(0)), this.level.registryAccess()));
      }, () -> {
         this.resultSlot.set(ItemStack.EMPTY);
         this.resultContainer.setRecipeUsed(null);
      });
      this.broadcastChanges();
   }

   private void setupRecipeList(ItemStack arg0_ma6c69e892fe6e125) {
      this.selectedRecipeIndex.set(-1);
      this.resultSlot.set(ItemStack.EMPTY);
      if (!arg0_ma6c69e892fe6e125.isEmpty()) {
         this.recipesForInput = this.level.recipeAccess().stonecutterRecipes().selectByInput(arg0_ma6c69e892fe6e125);
      } else {
         this.recipesForInput = SelectableRecipe.SingleInputSet.empty();
      }
   }

   public int getSelectedRecipeIndex() {
      return this.selectedRecipeIndex.get();
   }

   @Override
   public boolean clickMenuButton(Player arg0_mf12efc8717555e4c, int arg1_mf12efc8717555e4c) {
      if (this.selectedRecipeIndex.get() == arg1_mf12efc8717555e4c) {
         return false;
      }

      if (this.isValidRecipeIndex(arg1_mf12efc8717555e4c)) {
         this.selectedRecipeIndex.set(arg1_mf12efc8717555e4c);
         this.setupResultSlot(arg1_mf12efc8717555e4c);
      }

      return true;
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_mb360b20e9dd82af0, int arg1_mb360b20e9dd82af0) {
      ItemStack local3_1_mb360b20e9dd82af0 = ItemStack.EMPTY;
      Slot local4_2_mb360b20e9dd82af0 = this.slots.get(arg1_mb360b20e9dd82af0);
      if (local4_2_mb360b20e9dd82af0 != null && local4_2_mb360b20e9dd82af0.hasItem()) {
         ItemStack local5_3_mb360b20e9dd82af0 = local4_2_mb360b20e9dd82af0.getItem();
         Item local6_4_mb360b20e9dd82af0 = local5_3_mb360b20e9dd82af0.getItem();
         local3_1_mb360b20e9dd82af0 = local5_3_mb360b20e9dd82af0.copy();
         if (arg1_mb360b20e9dd82af0 == 1) {
            local6_4_mb360b20e9dd82af0.onCraftedBy(local5_3_mb360b20e9dd82af0, arg0_mb360b20e9dd82af0.level(), arg0_mb360b20e9dd82af0);
            if (!this.moveItemStackTo(local5_3_mb360b20e9dd82af0, 2, 38, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_mb360b20e9dd82af0.onQuickCraft(local5_3_mb360b20e9dd82af0, local3_1_mb360b20e9dd82af0);
         } else if (arg1_mb360b20e9dd82af0 == 0) {
            if (!this.moveItemStackTo(local5_3_mb360b20e9dd82af0, 2, 38, false)) {
               return ItemStack.EMPTY;
            }
         } else if (this.level.recipeAccess().stonecutterRecipes().acceptsInput(local5_3_mb360b20e9dd82af0)) {
            if (!this.moveItemStackTo(local5_3_mb360b20e9dd82af0, 0, 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mb360b20e9dd82af0 >= 2 && arg1_mb360b20e9dd82af0 < 29) {
            if (!this.moveItemStackTo(local5_3_mb360b20e9dd82af0, 29, 38, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mb360b20e9dd82af0 >= 29 && arg1_mb360b20e9dd82af0 < 38 && !this.moveItemStackTo(local5_3_mb360b20e9dd82af0, 2, 29, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_mb360b20e9dd82af0.isEmpty()) {
            local4_2_mb360b20e9dd82af0.setByPlayer(ItemStack.EMPTY);
         }

         local4_2_mb360b20e9dd82af0.setChanged();
         if (local5_3_mb360b20e9dd82af0.getCount() == local3_1_mb360b20e9dd82af0.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_mb360b20e9dd82af0.onTake(arg0_mb360b20e9dd82af0, local5_3_mb360b20e9dd82af0);
         if (arg1_mb360b20e9dd82af0 == 1) {
            arg0_mb360b20e9dd82af0.drop(local5_3_mb360b20e9dd82af0, false);
         }

         this.broadcastChanges();
      }

      return local3_1_mb360b20e9dd82af0;
   }

   @Override
   public boolean stillValid(Player arg0_mfe31a4d88e5c4fa6) {
      return stillValid(this.access, arg0_mfe31a4d88e5c4fa6, Blocks.STONECUTTER);
   }

   @Override
   public void removed(Player arg0_m99e5ae0189c65a2f) {
      super.removed(arg0_m99e5ae0189c65a2f);
      this.resultContainer.removeItemNoUpdate(1);
      this.access.execute((arg1_mc61d9992db80cd59, arg2_mc61d9992db80cd59) -> this.clearContainer(arg0_m99e5ae0189c65a2f, this.container));
   }

   public int getNumberOfVisibleRecipes() {
      return this.recipesForInput.size();
   }

   public StonecutterMenu(int arg0_m9a9286aee97e4fab, Inventory arg1_m9a9286aee97e4fab) {
      this(arg0_m9a9286aee97e4fab, arg1_m9a9286aee97e4fab, ContainerLevelAccess.NULL);
   }

   public SelectableRecipe.SingleInputSet<StonecutterRecipe> getVisibleRecipes() {
      return this.recipesForInput;
   }

   @Override
   public MenuType<?> getType() {
      return MenuType.STONECUTTER;
   }

   @Override
   public boolean canTakeItemForPickAll(ItemStack arg0_m186e290a9168c6a5, Slot arg1_m186e290a9168c6a5) {
      return arg1_m186e290a9168c6a5.container != this.resultContainer && super.canTakeItemForPickAll(arg0_m186e290a9168c6a5, arg1_m186e290a9168c6a5);
   }

   public StonecutterMenu(int arg0_m4dde308a469d6b4f, Inventory arg1_m4dde308a469d6b4f, final ContainerLevelAccess arg2_m4dde308a469d6b4f) {
      super(MenuType.STONECUTTER, arg0_m4dde308a469d6b4f);
      this.access = arg2_m4dde308a469d6b4f;
      this.level = arg1_m4dde308a469d6b4f.player.level();
      this.inputSlot = this.addSlot(new Slot(this.container, 0, 20, 33));
      this.resultSlot = this.addSlot(
         new Slot(this.resultContainer, 1, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack arg0_mc9d826660c106097) {
               return false;
            }

            @Override
            public void onTake(Player arg0_m7a4b8428d2da0236, ItemStack arg1_m7a4b8428d2da0236) {
               arg1_m7a4b8428d2da0236.onCraftedBy(arg0_m7a4b8428d2da0236.level(), arg0_m7a4b8428d2da0236, arg1_m7a4b8428d2da0236.getCount());
               StonecutterMenu.this.resultContainer.awardUsedRecipes(arg0_m7a4b8428d2da0236, this.getRelevantItems());
               ItemStack local3_1_m7a4b8428d2da0236 = StonecutterMenu.this.inputSlot.remove(1);
               if (!local3_1_m7a4b8428d2da0236.isEmpty()) {
                  StonecutterMenu.this.setupResultSlot(StonecutterMenu.this.selectedRecipeIndex.get());
               }

               arg2_m4dde308a469d6b4f.execute(
                  (arg0_mc1aa4aae81a2d46a, arg1_mc1aa4aae81a2d46a) -> {
                     long local3_1_mc1aa4aae81a2d46a = arg0_mc1aa4aae81a2d46a.getGameTime();
                     if (StonecutterMenu.this.lastSoundTime != local3_1_mc1aa4aae81a2d46a) {
                        arg0_mc1aa4aae81a2d46a.playSound(
                           (Player)null, arg1_mc1aa4aae81a2d46a, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F
                        );
                        StonecutterMenu.this.lastSoundTime = local3_1_mc1aa4aae81a2d46a;
                     }
                  }
               );
               super.onTake(arg0_m7a4b8428d2da0236, arg1_m7a4b8428d2da0236);
            }

            private List<ItemStack> getRelevantItems() {
               return List.of(StonecutterMenu.this.inputSlot.getItem());
            }
         }
      );
      this.addStandardInventorySlots(arg1_m4dde308a469d6b4f, 8, 84);
      this.addDataSlot(this.selectedRecipeIndex);
   }

   @Override
   public void slotsChanged(Container arg0_mf309673292d9e920) {
      ItemStack local2_1_mf309673292d9e920 = this.inputSlot.getItem();
      if (!local2_1_mf309673292d9e920.is(this.input.getItem())) {
         this.input = local2_1_mf309673292d9e920.copy();
         this.setupRecipeList(local2_1_mf309673292d9e920);
      }
   }

   public boolean hasInputItem() {
      return this.inputSlot.hasItem() && !this.recipesForInput.isEmpty();
   }

   public void registerUpdateListener(Runnable arg0_m566f8e90294d2836) {
      this.slotUpdateListener = arg0_m566f8e90294d2836;
   }

   private boolean isValidRecipeIndex(int arg0_m62d50def7d05bf8d) {
      return arg0_m62d50def7d05bf8d >= 0 && arg0_m62d50def7d05bf8d < this.recipesForInput.size();
   }
}

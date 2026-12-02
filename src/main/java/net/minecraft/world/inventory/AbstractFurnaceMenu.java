package net.minecraft.world.inventory;

import java.util.List;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public abstract class AbstractFurnaceMenu extends RecipeBookMenu {
   public static final int INGREDIENT_SLOT = 0;
   public static final int FUEL_SLOT = 1;
   public static final int RESULT_SLOT = 2;
   public static final int SLOT_COUNT = 3;
   public static final int DATA_COUNT = 4;
   private static final int INV_SLOT_START = 3;
   private static final int INV_SLOT_END = 30;
   private static final int USE_ROW_SLOT_START = 30;
   private static final int USE_ROW_SLOT_END = 39;
   final Container container;
   private final ContainerData data;
   protected final Level level;
   private final RecipeType<? extends AbstractCookingRecipe> recipeType;
   private final RecipePropertySet acceptedInputs;
   private final RecipeBookType recipeBookType;

   @Override
   public RecipeBookType getRecipeBookType() {
      return this.recipeBookType;
   }

   protected AbstractFurnaceMenu(
      MenuType<?> arg0_mc16deb52a8ac404a,
      RecipeType<? extends AbstractCookingRecipe> arg1_mc16deb52a8ac404a,
      ResourceKey<RecipePropertySet> arg2_mc16deb52a8ac404a,
      RecipeBookType arg3_mc16deb52a8ac404a,
      int arg4_mc16deb52a8ac404a,
      Inventory arg5_mc16deb52a8ac404a,
      Container arg6_mc16deb52a8ac404a,
      ContainerData arg7_mc16deb52a8ac404a
   ) {
      super(arg0_mc16deb52a8ac404a, arg4_mc16deb52a8ac404a);
      this.recipeType = arg1_mc16deb52a8ac404a;
      this.recipeBookType = arg3_mc16deb52a8ac404a;
      checkContainerSize(arg6_mc16deb52a8ac404a, 3);
      checkContainerDataCount(arg7_mc16deb52a8ac404a, 4);
      this.container = arg6_mc16deb52a8ac404a;
      this.data = arg7_mc16deb52a8ac404a;
      this.level = arg5_mc16deb52a8ac404a.player.level();
      this.acceptedInputs = this.level.recipeAccess().propertySet(arg2_mc16deb52a8ac404a);
      this.addSlot(new Slot(arg6_mc16deb52a8ac404a, 0, 56, 17));
      this.addSlot(new FurnaceFuelSlot(this, arg6_mc16deb52a8ac404a, 1, 56, 53));
      this.addSlot(new FurnaceResultSlot(arg5_mc16deb52a8ac404a.player, arg6_mc16deb52a8ac404a, 2, 116, 35));
      this.addStandardInventorySlots(arg5_mc16deb52a8ac404a, 8, 84);
      this.addDataSlots(arg7_mc16deb52a8ac404a);
   }

   public boolean isLit() {
      return this.data.get(0) > 0;
   }

   public float getBurnProgress() {
      int local1_1_mba86fa1db83553af = this.data.get(2);
      int local2_2_mba86fa1db83553af = this.data.get(3);
      return local2_2_mba86fa1db83553af != 0 && local1_1_mba86fa1db83553af != 0
         ? Mth.clamp((float)local1_1_mba86fa1db83553af / local2_2_mba86fa1db83553af, 0.0F, 1.0F)
         : 0.0F;
   }

   @Override
   public boolean stillValid(Player arg0_m3ddc86c75427a49a) {
      return this.container.stillValid(arg0_m3ddc86c75427a49a);
   }

   @Override
   public void fillCraftSlotsStackedContents(StackedItemContents arg0_m5d7e30b18f7a72de) {
      if (this.container instanceof StackedContentsCompatible) {
         ((StackedContentsCompatible)this.container).fillStackedContents(arg0_m5d7e30b18f7a72de);
      }
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_ma504d393b4d7902a, int arg1_ma504d393b4d7902a) {
      ItemStack local3_1_ma504d393b4d7902a = ItemStack.EMPTY;
      Slot local4_2_ma504d393b4d7902a = this.slots.get(arg1_ma504d393b4d7902a);
      if (local4_2_ma504d393b4d7902a != null && local4_2_ma504d393b4d7902a.hasItem()) {
         ItemStack local5_3_ma504d393b4d7902a = local4_2_ma504d393b4d7902a.getItem();
         local3_1_ma504d393b4d7902a = local5_3_ma504d393b4d7902a.copy();
         if (arg1_ma504d393b4d7902a == 2) {
            if (!this.moveItemStackTo(local5_3_ma504d393b4d7902a, 3, 39, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_ma504d393b4d7902a.onQuickCraft(local5_3_ma504d393b4d7902a, local3_1_ma504d393b4d7902a);
         } else if (arg1_ma504d393b4d7902a != 1 && arg1_ma504d393b4d7902a != 0) {
            if (this.canSmelt(local5_3_ma504d393b4d7902a)) {
               if (!this.moveItemStackTo(local5_3_ma504d393b4d7902a, 0, 1, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (this.isFuel(local5_3_ma504d393b4d7902a)) {
               if (!this.moveItemStackTo(local5_3_ma504d393b4d7902a, 1, 2, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_ma504d393b4d7902a >= 3 && arg1_ma504d393b4d7902a < 30) {
               if (!this.moveItemStackTo(local5_3_ma504d393b4d7902a, 30, 39, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_ma504d393b4d7902a >= 30 && arg1_ma504d393b4d7902a < 39 && !this.moveItemStackTo(local5_3_ma504d393b4d7902a, 3, 30, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_ma504d393b4d7902a, 3, 39, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_ma504d393b4d7902a.isEmpty()) {
            local4_2_ma504d393b4d7902a.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_ma504d393b4d7902a.setChanged();
         }

         if (local5_3_ma504d393b4d7902a.getCount() == local3_1_ma504d393b4d7902a.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_ma504d393b4d7902a.onTake(arg0_ma504d393b4d7902a, local5_3_ma504d393b4d7902a);
      }

      return local3_1_ma504d393b4d7902a;
   }

   protected boolean canSmelt(ItemStack arg0_me357403e9a62bc9a) {
      return this.acceptedInputs.test(arg0_me357403e9a62bc9a);
   }

   protected AbstractFurnaceMenu(
      MenuType<?> arg0_madc254784d6d60fe,
      RecipeType<? extends AbstractCookingRecipe> arg1_madc254784d6d60fe,
      ResourceKey<RecipePropertySet> arg2_madc254784d6d60fe,
      RecipeBookType arg3_madc254784d6d60fe,
      int arg4_madc254784d6d60fe,
      Inventory arg5_madc254784d6d60fe
   ) {
      this(
         arg0_madc254784d6d60fe,
         arg1_madc254784d6d60fe,
         arg2_madc254784d6d60fe,
         arg3_madc254784d6d60fe,
         arg4_madc254784d6d60fe,
         arg5_madc254784d6d60fe,
         new SimpleContainer(3),
         new SimpleContainerData(4)
      );
   }

   public Slot getResultSlot() {
      return this.slots.get(2);
   }

   @Override
   public RecipeBookMenu.PostPlaceAction handlePlacement(
      boolean arg0_mfe4b5786f4f2d4cb,
      boolean arg1_mfe4b5786f4f2d4cb,
      RecipeHolder<?> arg2_mfe4b5786f4f2d4cb,
      final ServerLevel arg3_mfe4b5786f4f2d4cb,
      Inventory arg4_mfe4b5786f4f2d4cb
   ) {
      final List<Slot> local6_1_mfe4b5786f4f2d4cb = List.of(this.getSlot(0), this.getSlot(2));
      return ServerPlaceRecipe.placeRecipe(
         new ServerPlaceRecipe.CraftingMenuAccess<AbstractCookingRecipe>() {
            @Override
            public boolean recipeMatches(RecipeHolder<AbstractCookingRecipe> var1) {
               return ((AbstractCookingRecipe)var1.value())
                  .matches(new SingleRecipeInput(AbstractFurnaceMenu.this.container.getItem(0)), arg3_mfe4b5786f4f2d4cb);
            }

            @Override
            public void clearCraftingContent() {
               local6_1_mfe4b5786f4f2d4cb.forEach(var0 -> var0.set(ItemStack.EMPTY));
            }

            @Override
            public void fillCraftSlotsStackedContents(StackedItemContents var1) {
               AbstractFurnaceMenu.this.fillCraftSlotsStackedContents(var1);
            }
         },
         1,
         1,
         List.of(this.getSlot(0)),
         local6_1_mfe4b5786f4f2d4cb,
         arg4_mfe4b5786f4f2d4cb,
         (RecipeHolder<AbstractCookingRecipe>)arg2_mfe4b5786f4f2d4cb,
         arg0_mfe4b5786f4f2d4cb,
         arg1_mfe4b5786f4f2d4cb
      );
   }

   public float getLitProgress() {
      int local1_1_mff11f8bce386b970 = this.data.get(1);
      if (local1_1_mff11f8bce386b970 == 0) {
         local1_1_mff11f8bce386b970 = 200;
      }

      return Mth.clamp((float)this.data.get(0) / local1_1_mff11f8bce386b970, 0.0F, 1.0F);
   }

   protected boolean isFuel(ItemStack arg0_mffe30bfb52d12e0f) {
      return this.level.fuelValues().isFuel(arg0_mffe30bfb52d12e0f);
   }
}

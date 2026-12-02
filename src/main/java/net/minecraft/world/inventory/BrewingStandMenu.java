package net.minecraft.world.inventory;

import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;

public class BrewingStandMenu extends AbstractContainerMenu {
   static final ResourceLocation EMPTY_SLOT_FUEL = ResourceLocation.withDefaultNamespace("container/slot/brewing_fuel");
   static final ResourceLocation EMPTY_SLOT_POTION = ResourceLocation.withDefaultNamespace("container/slot/potion");
   private static final int BOTTLE_SLOT_START = 0;
   private static final int BOTTLE_SLOT_END = 2;
   private static final int INGREDIENT_SLOT = 3;
   private static final int FUEL_SLOT = 4;
   private static final int SLOT_COUNT = 5;
   private static final int DATA_COUNT = 2;
   private static final int INV_SLOT_START = 5;
   private static final int INV_SLOT_END = 32;
   private static final int USE_ROW_SLOT_START = 32;
   private static final int USE_ROW_SLOT_END = 41;
   private final Container brewingStand;
   private final ContainerData brewingStandData;
   private final Slot ingredientSlot;

   public BrewingStandMenu(int arg0_mc7053305abb61159, Inventory arg1_mc7053305abb61159) {
      this(arg0_mc7053305abb61159, arg1_mc7053305abb61159, new SimpleContainer(5), new SimpleContainerData(2));
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_m4976ae9118f18794, int arg1_m4976ae9118f18794) {
      ItemStack local3_1_m4976ae9118f18794 = ItemStack.EMPTY;
      Slot local4_2_m4976ae9118f18794 = this.slots.get(arg1_m4976ae9118f18794);
      if (local4_2_m4976ae9118f18794 != null && local4_2_m4976ae9118f18794.hasItem()) {
         ItemStack local5_3_m4976ae9118f18794 = local4_2_m4976ae9118f18794.getItem();
         local3_1_m4976ae9118f18794 = local5_3_m4976ae9118f18794.copy();
         if ((arg1_m4976ae9118f18794 < 0 || arg1_m4976ae9118f18794 > 2) && arg1_m4976ae9118f18794 != 3 && arg1_m4976ae9118f18794 != 4) {
            if (BrewingStandMenu.FuelSlot.mayPlaceItem(local3_1_m4976ae9118f18794)) {
               if (this.moveItemStackTo(local5_3_m4976ae9118f18794, 4, 5, false)
                  || this.ingredientSlot.mayPlace(local5_3_m4976ae9118f18794) && !this.moveItemStackTo(local5_3_m4976ae9118f18794, 3, 4, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (this.ingredientSlot.mayPlace(local5_3_m4976ae9118f18794)) {
               if (!this.moveItemStackTo(local5_3_m4976ae9118f18794, 3, 4, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (BrewingStandMenu.PotionSlot.mayPlaceItem(local3_1_m4976ae9118f18794)) {
               if (!this.moveItemStackTo(local5_3_m4976ae9118f18794, 0, 3, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_m4976ae9118f18794 >= 5 && arg1_m4976ae9118f18794 < 32) {
               if (!this.moveItemStackTo(local5_3_m4976ae9118f18794, 32, 41, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_m4976ae9118f18794 >= 32 && arg1_m4976ae9118f18794 < 41) {
               if (!this.moveItemStackTo(local5_3_m4976ae9118f18794, 5, 32, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(local5_3_m4976ae9118f18794, 5, 41, false)) {
               return ItemStack.EMPTY;
            }
         } else {
            if (!this.moveItemStackTo(local5_3_m4976ae9118f18794, 5, 41, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_m4976ae9118f18794.onQuickCraft(local5_3_m4976ae9118f18794, local3_1_m4976ae9118f18794);
         }

         if (local5_3_m4976ae9118f18794.isEmpty()) {
            local4_2_m4976ae9118f18794.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m4976ae9118f18794.setChanged();
         }

         if (local5_3_m4976ae9118f18794.getCount() == local3_1_m4976ae9118f18794.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m4976ae9118f18794.onTake(arg0_m4976ae9118f18794, local3_1_m4976ae9118f18794);
      }

      return local3_1_m4976ae9118f18794;
   }

   public int getBrewingTicks() {
      return this.brewingStandData.get(0);
   }

   @Override
   public boolean stillValid(Player arg0_m2f6be5180a63a699) {
      return this.brewingStand.stillValid(arg0_m2f6be5180a63a699);
   }

   public int getFuel() {
      return this.brewingStandData.get(1);
   }

   public BrewingStandMenu(int arg0_m20e942fd5c473111, Inventory arg1_m20e942fd5c473111, Container arg2_m20e942fd5c473111, ContainerData arg3_m20e942fd5c473111) {
      super(MenuType.BREWING_STAND, arg0_m20e942fd5c473111);
      checkContainerSize(arg2_m20e942fd5c473111, 5);
      checkContainerDataCount(arg3_m20e942fd5c473111, 2);
      this.brewingStand = arg2_m20e942fd5c473111;
      this.brewingStandData = arg3_m20e942fd5c473111;
      PotionBrewing local5_1_m20e942fd5c473111 = arg1_m20e942fd5c473111.player.level().potionBrewing();
      this.addSlot(new BrewingStandMenu.PotionSlot(arg2_m20e942fd5c473111, 0, 56, 51));
      this.addSlot(new BrewingStandMenu.PotionSlot(arg2_m20e942fd5c473111, 1, 79, 58));
      this.addSlot(new BrewingStandMenu.PotionSlot(arg2_m20e942fd5c473111, 2, 102, 51));
      this.ingredientSlot = this.addSlot(new BrewingStandMenu.IngredientsSlot(local5_1_m20e942fd5c473111, arg2_m20e942fd5c473111, 3, 79, 17));
      this.addSlot(new BrewingStandMenu.FuelSlot(arg2_m20e942fd5c473111, 4, 17, 17));
      this.addDataSlots(arg3_m20e942fd5c473111);
      this.addStandardInventorySlots(arg1_m20e942fd5c473111, 8, 84);
   }

   static class FuelSlot extends Slot {
      @Override
      public ResourceLocation getNoItemIcon() {
         return BrewingStandMenu.EMPTY_SLOT_FUEL;
      }

      @Override
      public boolean mayPlace(ItemStack arg0_meabc14f3deb825a9) {
         return mayPlaceItem(arg0_meabc14f3deb825a9);
      }

      public static boolean mayPlaceItem(ItemStack arg0_m1ecbf02f0983cc21) {
         return arg0_m1ecbf02f0983cc21.is(ItemTags.BREWING_FUEL);
      }

      public FuelSlot(Container arg0_m364bd8c810bacfd2, int arg1_m364bd8c810bacfd2, int arg2_m364bd8c810bacfd2, int arg3_m364bd8c810bacfd2) {
         super(arg0_m364bd8c810bacfd2, arg1_m364bd8c810bacfd2, arg2_m364bd8c810bacfd2, arg3_m364bd8c810bacfd2);
      }
   }

   static class IngredientsSlot extends Slot {
      private final PotionBrewing potionBrewing;

      @Override
      public boolean mayPlace(ItemStack arg0_m10f78ce142ca4027) {
         return this.potionBrewing.isIngredient(arg0_m10f78ce142ca4027);
      }

      public IngredientsSlot(
         PotionBrewing arg0_md584104bd54077e3,
         Container arg1_md584104bd54077e3,
         int arg2_md584104bd54077e3,
         int arg3_md584104bd54077e3,
         int arg4_md584104bd54077e3
      ) {
         super(arg1_md584104bd54077e3, arg2_md584104bd54077e3, arg3_md584104bd54077e3, arg4_md584104bd54077e3);
         this.potionBrewing = arg0_md584104bd54077e3;
      }
   }

   static class PotionSlot extends Slot {
      @Override
      public void onTake(Player arg0_m0911dfa1d5b95ba9, ItemStack arg1_m0911dfa1d5b95ba9) {
         Optional<Holder<Potion>> local3_1_m0911dfa1d5b95ba9 = arg1_m0911dfa1d5b95ba9.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
            .potion();
         if (local3_1_m0911dfa1d5b95ba9.isPresent() && arg0_m0911dfa1d5b95ba9 instanceof ServerPlayer local4_2_m0911dfa1d5b95ba9) {
            CriteriaTriggers.BREWED_POTION.trigger(local4_2_m0911dfa1d5b95ba9, local3_1_m0911dfa1d5b95ba9.get());
         }

         super.onTake(arg0_m0911dfa1d5b95ba9, arg1_m0911dfa1d5b95ba9);
      }

      @Override
      public boolean mayPlace(ItemStack arg0_m3c8c8cc9f298f350) {
         return mayPlaceItem(arg0_m3c8c8cc9f298f350);
      }

      public static boolean mayPlaceItem(ItemStack arg0_m822eaa8e82f4ee2c) {
         return arg0_m822eaa8e82f4ee2c.is(Items.POTION)
            || arg0_m822eaa8e82f4ee2c.is(Items.SPLASH_POTION)
            || arg0_m822eaa8e82f4ee2c.is(Items.LINGERING_POTION)
            || arg0_m822eaa8e82f4ee2c.is(Items.GLASS_BOTTLE);
      }

      @Override
      public ResourceLocation getNoItemIcon() {
         return BrewingStandMenu.EMPTY_SLOT_POTION;
      }

      public PotionSlot(Container arg0_m696859b923e01df1, int arg1_m696859b923e01df1, int arg2_m696859b923e01df1, int arg3_m696859b923e01df1) {
         super(arg0_m696859b923e01df1, arg1_m696859b923e01df1, arg2_m696859b923e01df1, arg3_m696859b923e01df1);
      }

      @Override
      public int getMaxStackSize() {
         return 1;
      }
   }
}

package net.minecraft.world.inventory;

import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class InventoryMenu extends AbstractCraftingMenu {
   public static final int CONTAINER_ID = 0;
   public static final int RESULT_SLOT = 0;
   private static final int CRAFTING_GRID_WIDTH = 2;
   private static final int CRAFTING_GRID_HEIGHT = 2;
   public static final int CRAFT_SLOT_START = 1;
   public static final int CRAFT_SLOT_COUNT = 4;
   public static final int CRAFT_SLOT_END = 5;
   public static final int ARMOR_SLOT_START = 5;
   public static final int ARMOR_SLOT_COUNT = 4;
   public static final int ARMOR_SLOT_END = 9;
   public static final int INV_SLOT_START = 9;
   public static final int INV_SLOT_END = 36;
   public static final int USE_ROW_SLOT_START = 36;
   public static final int USE_ROW_SLOT_END = 45;
   public static final int SHIELD_SLOT = 45;
   public static final ResourceLocation EMPTY_ARMOR_SLOT_HELMET = ResourceLocation.withDefaultNamespace("container/slot/helmet");
   public static final ResourceLocation EMPTY_ARMOR_SLOT_CHESTPLATE = ResourceLocation.withDefaultNamespace("container/slot/chestplate");
   public static final ResourceLocation EMPTY_ARMOR_SLOT_LEGGINGS = ResourceLocation.withDefaultNamespace("container/slot/leggings");
   public static final ResourceLocation EMPTY_ARMOR_SLOT_BOOTS = ResourceLocation.withDefaultNamespace("container/slot/boots");
   public static final ResourceLocation EMPTY_ARMOR_SLOT_SHIELD = ResourceLocation.withDefaultNamespace("container/slot/shield");
   private static final Map<EquipmentSlot, ResourceLocation> TEXTURE_EMPTY_SLOTS = Map.of(
      EquipmentSlot.FEET,
      EMPTY_ARMOR_SLOT_BOOTS,
      EquipmentSlot.LEGS,
      EMPTY_ARMOR_SLOT_LEGGINGS,
      EquipmentSlot.CHEST,
      EMPTY_ARMOR_SLOT_CHESTPLATE,
      EquipmentSlot.HEAD,
      EMPTY_ARMOR_SLOT_HELMET
   );
   private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public final boolean active;
   private final Player owner;

   @Override
   public ItemStack quickMoveStack(Player arg0_mc47d86beb628b989, int arg1_mc47d86beb628b989) {
      ItemStack local3_1_mc47d86beb628b989 = ItemStack.EMPTY;
      Slot local4_2_mc47d86beb628b989 = this.slots.get(arg1_mc47d86beb628b989);
      if (local4_2_mc47d86beb628b989.hasItem()) {
         ItemStack local5_3_mc47d86beb628b989 = local4_2_mc47d86beb628b989.getItem();
         local3_1_mc47d86beb628b989 = local5_3_mc47d86beb628b989.copy();
         EquipmentSlot local6_4_mc47d86beb628b989 = arg0_mc47d86beb628b989.getEquipmentSlotForItem(local3_1_mc47d86beb628b989);
         if (arg1_mc47d86beb628b989 == 0) {
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 9, 45, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_mc47d86beb628b989.onQuickCraft(local5_3_mc47d86beb628b989, local3_1_mc47d86beb628b989);
         } else if (arg1_mc47d86beb628b989 >= 1 && arg1_mc47d86beb628b989 < 5) {
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 9, 45, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mc47d86beb628b989 >= 5 && arg1_mc47d86beb628b989 < 9) {
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 9, 45, false)) {
               return ItemStack.EMPTY;
            }
         } else if (local6_4_mc47d86beb628b989.getType() == EquipmentSlot.Type.HUMANOID_ARMOR
            && !this.slots.get(8 - local6_4_mc47d86beb628b989.getIndex()).hasItem()) {
            int local7_9_mc47d86beb628b989 = 8 - local6_4_mc47d86beb628b989.getIndex();
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, local7_9_mc47d86beb628b989, local7_9_mc47d86beb628b989 + 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (local6_4_mc47d86beb628b989 == EquipmentSlot.OFFHAND && !this.slots.get(45).hasItem()) {
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 45, 46, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mc47d86beb628b989 >= 9 && arg1_mc47d86beb628b989 < 36) {
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 36, 45, false)) {
               return ItemStack.EMPTY;
            }
         } else if (arg1_mc47d86beb628b989 >= 36 && arg1_mc47d86beb628b989 < 45) {
            if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 9, 36, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_mc47d86beb628b989, 9, 45, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_mc47d86beb628b989.isEmpty()) {
            local4_2_mc47d86beb628b989.setByPlayer(ItemStack.EMPTY, local3_1_mc47d86beb628b989);
         } else {
            local4_2_mc47d86beb628b989.setChanged();
         }

         if (local5_3_mc47d86beb628b989.getCount() == local3_1_mc47d86beb628b989.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_mc47d86beb628b989.onTake(arg0_mc47d86beb628b989, local5_3_mc47d86beb628b989);
         if (arg1_mc47d86beb628b989 == 0) {
            arg0_mc47d86beb628b989.drop(local5_3_mc47d86beb628b989, false);
         }
      }

      return local3_1_mc47d86beb628b989;
   }

   public static boolean isHotbarSlot(int arg0_ma8d9faf2e4e911e3) {
      return arg0_ma8d9faf2e4e911e3 >= 36 && arg0_ma8d9faf2e4e911e3 < 45 || arg0_ma8d9faf2e4e911e3 == 45;
   }

   public CraftingContainer getCraftSlots() {
      return this.craftSlots;
   }

   @Override
   public boolean stillValid(Player arg0_m1d84c3a2178117e4) {
      return true;
   }

   @Override
   public void slotsChanged(Container arg0_maa3093c3ab4282bf) {
      if (this.owner.level() instanceof ServerLevel local2_1_maa3093c3ab4282bf) {
         CraftingMenu.slotChangedCraftingGrid(this, local2_1_maa3093c3ab4282bf, this.owner, this.craftSlots, this.resultSlots, null);
      }
   }

   @Override
   public boolean canTakeItemForPickAll(ItemStack arg0_m1bf5c663632ab2b8, Slot arg1_m1bf5c663632ab2b8) {
      return arg1_m1bf5c663632ab2b8.container != this.resultSlots && super.canTakeItemForPickAll(arg0_m1bf5c663632ab2b8, arg1_m1bf5c663632ab2b8);
   }

   public InventoryMenu(Inventory arg0_m9f003bc03a97c973, boolean arg1_m9f003bc03a97c973, final Player arg2_m9f003bc03a97c973) {
      super(null, 0, 2, 2);
      this.active = arg1_m9f003bc03a97c973;
      this.owner = arg2_m9f003bc03a97c973;
      this.addResultSlot(arg2_m9f003bc03a97c973, 154, 28);
      this.addCraftingGridSlots(98, 18);

      for (int local4_1_m9f003bc03a97c973 = 0; local4_1_m9f003bc03a97c973 < 4; local4_1_m9f003bc03a97c973++) {
         EquipmentSlot local5_2_m9f003bc03a97c973 = SLOT_IDS[local4_1_m9f003bc03a97c973];
         ResourceLocation local6_3_m9f003bc03a97c973 = TEXTURE_EMPTY_SLOTS.get(local5_2_m9f003bc03a97c973);
         this.addSlot(
            new ArmorSlot(
               arg0_m9f003bc03a97c973,
               arg2_m9f003bc03a97c973,
               local5_2_m9f003bc03a97c973,
               39 - local4_1_m9f003bc03a97c973,
               8,
               8 + local4_1_m9f003bc03a97c973 * 18,
               local6_3_m9f003bc03a97c973
            )
         );
      }

      this.addStandardInventorySlots(arg0_m9f003bc03a97c973, 8, 84);
      this.addSlot(new Slot(arg0_m9f003bc03a97c973, 40, 77, 62) {
         @Override
         public ResourceLocation getNoItemIcon() {
            return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
         }

         @Override
         public void setByPlayer(ItemStack arg0_m40037a47e3fd233e, ItemStack arg1_m40037a47e3fd233e) {
            arg2_m9f003bc03a97c973.onEquipItem(EquipmentSlot.OFFHAND, arg1_m40037a47e3fd233e, arg0_m40037a47e3fd233e);
            super.setByPlayer(arg0_m40037a47e3fd233e, arg1_m40037a47e3fd233e);
         }
      });
   }

   @Override
   public Slot getResultSlot() {
      return this.slots.get(0);
   }

   @Override
   public List<Slot> getInputGridSlots() {
      return this.slots.subList(1, 5);
   }

   @Override
   public RecipeBookType getRecipeBookType() {
      return RecipeBookType.CRAFTING;
   }

   @Override
   protected Player owner() {
      return this.owner;
   }

   @Override
   public void removed(Player arg0_mbfb7804f97619c1f) {
      super.removed(arg0_mbfb7804f97619c1f);
      this.resultSlots.clearContent();
      if (!arg0_mbfb7804f97619c1f.level().isClientSide) {
         this.clearContainer(arg0_mbfb7804f97619c1f, this.craftSlots);
      }
   }
}

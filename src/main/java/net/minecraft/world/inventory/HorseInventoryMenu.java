package net.minecraft.world.inventory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class HorseInventoryMenu extends AbstractContainerMenu {
   static final ResourceLocation SADDLE_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/saddle");
   private static final ResourceLocation LLAMA_ARMOR_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/llama_armor");
   private static final ResourceLocation ARMOR_SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot/horse_armor");
   private final Container horseContainer;
   private final Container armorContainer;
   private final AbstractHorse horse;
   private static final int SLOT_BODY_ARMOR = 1;
   private static final int SLOT_HORSE_INVENTORY_START = 2;

   public HorseInventoryMenu(
      int arg0_mc83f35e8df218602,
      Inventory arg1_mc83f35e8df218602,
      Container arg2_mc83f35e8df218602,
      final AbstractHorse arg3_mc83f35e8df218602,
      int arg4_mc83f35e8df218602
   ) {
      super(null, arg0_mc83f35e8df218602);
      this.horseContainer = arg2_mc83f35e8df218602;
      this.armorContainer = arg3_mc83f35e8df218602.getBodyArmorAccess();
      this.horse = arg3_mc83f35e8df218602;
      arg2_mc83f35e8df218602.startOpen(arg1_mc83f35e8df218602.player);
      this.addSlot(new Slot(arg2_mc83f35e8df218602, 0, 8, 18) {
         @Override
         public boolean mayPlace(ItemStack arg0_m23474f01cfed420f) {
            return arg0_m23474f01cfed420f.is(Items.SADDLE) && !this.hasItem() && arg3_mc83f35e8df218602.isSaddleable();
         }

         @Override
         public ResourceLocation getNoItemIcon() {
            return HorseInventoryMenu.SADDLE_SLOT_SPRITE;
         }

         @Override
         public boolean isActive() {
            return arg3_mc83f35e8df218602.isSaddleable();
         }
      });
      ResourceLocation local6_3_mc83f35e8df218602 = arg3_mc83f35e8df218602 instanceof Llama ? LLAMA_ARMOR_SLOT_SPRITE : ARMOR_SLOT_SPRITE;
      this.addSlot(new ArmorSlot(this.armorContainer, arg3_mc83f35e8df218602, EquipmentSlot.BODY, 0, 8, 36, local6_3_mc83f35e8df218602) {
         @Override
         public boolean mayPlace(ItemStack arg0_ma9584554c4a1a498) {
            return arg3_mc83f35e8df218602.isEquippableInSlot(arg0_ma9584554c4a1a498, EquipmentSlot.BODY);
         }

         @Override
         public boolean isActive() {
            return arg3_mc83f35e8df218602.canUseSlot(EquipmentSlot.BODY);
         }
      });
      if (arg4_mc83f35e8df218602 > 0) {
         for (int local7_4_mc83f35e8df218602 = 0; local7_4_mc83f35e8df218602 < 3; local7_4_mc83f35e8df218602++) {
            for (int local8_5_mc83f35e8df218602 = 0; local8_5_mc83f35e8df218602 < arg4_mc83f35e8df218602; local8_5_mc83f35e8df218602++) {
               this.addSlot(
                  new Slot(
                     arg2_mc83f35e8df218602,
                     1 + local8_5_mc83f35e8df218602 + local7_4_mc83f35e8df218602 * arg4_mc83f35e8df218602,
                     80 + local8_5_mc83f35e8df218602 * 18,
                     18 + local7_4_mc83f35e8df218602 * 18
                  )
               );
            }
         }
      }

      this.addStandardInventorySlots(arg1_mc83f35e8df218602, 8, 84);
   }

   @Override
   public ItemStack quickMoveStack(Player arg0_mb351d523dd9a75e3, int arg1_mb351d523dd9a75e3) {
      ItemStack local3_1_mb351d523dd9a75e3 = ItemStack.EMPTY;
      Slot local4_2_mb351d523dd9a75e3 = this.slots.get(arg1_mb351d523dd9a75e3);
      if (local4_2_mb351d523dd9a75e3 != null && local4_2_mb351d523dd9a75e3.hasItem()) {
         ItemStack local5_3_mb351d523dd9a75e3 = local4_2_mb351d523dd9a75e3.getItem();
         local3_1_mb351d523dd9a75e3 = local5_3_mb351d523dd9a75e3.copy();
         int local6_4_mb351d523dd9a75e3 = this.horseContainer.getContainerSize() + 1;
         if (arg1_mb351d523dd9a75e3 < local6_4_mb351d523dd9a75e3) {
            if (!this.moveItemStackTo(local5_3_mb351d523dd9a75e3, local6_4_mb351d523dd9a75e3, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (this.getSlot(1).mayPlace(local5_3_mb351d523dd9a75e3) && !this.getSlot(1).hasItem()) {
            if (!this.moveItemStackTo(local5_3_mb351d523dd9a75e3, 1, 2, false)) {
               return ItemStack.EMPTY;
            }
         } else if (this.getSlot(0).mayPlace(local5_3_mb351d523dd9a75e3)) {
            if (!this.moveItemStackTo(local5_3_mb351d523dd9a75e3, 0, 1, false)) {
               return ItemStack.EMPTY;
            }
         } else if (local6_4_mb351d523dd9a75e3 <= 1 || !this.moveItemStackTo(local5_3_mb351d523dd9a75e3, 2, local6_4_mb351d523dd9a75e3, false)) {
            int local7_9_mb351d523dd9a75e3 = local6_4_mb351d523dd9a75e3 + 27;
            int local8_10_mb351d523dd9a75e3 = local7_9_mb351d523dd9a75e3 + 9;
            if (arg1_mb351d523dd9a75e3 >= local7_9_mb351d523dd9a75e3 && arg1_mb351d523dd9a75e3 < local8_10_mb351d523dd9a75e3) {
               if (!this.moveItemStackTo(local5_3_mb351d523dd9a75e3, local6_4_mb351d523dd9a75e3, local7_9_mb351d523dd9a75e3, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (arg1_mb351d523dd9a75e3 >= local6_4_mb351d523dd9a75e3 && arg1_mb351d523dd9a75e3 < local7_9_mb351d523dd9a75e3) {
               if (!this.moveItemStackTo(local5_3_mb351d523dd9a75e3, local7_9_mb351d523dd9a75e3, local8_10_mb351d523dd9a75e3, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(local5_3_mb351d523dd9a75e3, local7_9_mb351d523dd9a75e3, local7_9_mb351d523dd9a75e3, false)) {
               return ItemStack.EMPTY;
            }

            return ItemStack.EMPTY;
         }

         if (local5_3_mb351d523dd9a75e3.isEmpty()) {
            local4_2_mb351d523dd9a75e3.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_mb351d523dd9a75e3.setChanged();
         }
      }

      return local3_1_mb351d523dd9a75e3;
   }

   @Override
   public void removed(Player arg0_m913fbc7ca8040119) {
      super.removed(arg0_m913fbc7ca8040119);
      this.horseContainer.stopOpen(arg0_m913fbc7ca8040119);
   }

   @Override
   public boolean stillValid(Player arg0_me38441f77a27b985) {
      return !this.horse.hasInventoryChanged(this.horseContainer)
         && this.horseContainer.stillValid(arg0_me38441f77a27b985)
         && this.armorContainer.stillValid(arg0_me38441f77a27b985)
         && this.horse.isAlive()
         && arg0_me38441f77a27b985.canInteractWithEntity(this.horse, 4.0);
   }
}

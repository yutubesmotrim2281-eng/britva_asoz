package net.minecraft.world.inventory;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class GrindstoneMenu extends AbstractContainerMenu {
   public static final int MAX_NAME_LENGTH = 35;
   public static final int INPUT_SLOT = 0;
   public static final int ADDITIONAL_SLOT = 1;
   public static final int RESULT_SLOT = 2;
   private static final int INV_SLOT_START = 3;
   private static final int INV_SLOT_END = 30;
   private static final int USE_ROW_SLOT_START = 30;
   private static final int USE_ROW_SLOT_END = 39;
   private final Container resultSlots = new ResultContainer();
   final Container repairSlots = new SimpleContainer(2) {
      @Override
      public void setChanged() {
         super.setChanged();
         GrindstoneMenu.this.slotsChanged(this);
      }
   };
   private final ContainerLevelAccess access;

   @Override
   public ItemStack quickMoveStack(Player arg0_m39da980b31b90916, int arg1_m39da980b31b90916) {
      ItemStack local3_1_m39da980b31b90916 = ItemStack.EMPTY;
      Slot local4_2_m39da980b31b90916 = this.slots.get(arg1_m39da980b31b90916);
      if (local4_2_m39da980b31b90916 != null && local4_2_m39da980b31b90916.hasItem()) {
         ItemStack local5_3_m39da980b31b90916 = local4_2_m39da980b31b90916.getItem();
         local3_1_m39da980b31b90916 = local5_3_m39da980b31b90916.copy();
         ItemStack local6_4_m39da980b31b90916 = this.repairSlots.getItem(0);
         ItemStack local7_5_m39da980b31b90916 = this.repairSlots.getItem(1);
         if (arg1_m39da980b31b90916 == 2) {
            if (!this.moveItemStackTo(local5_3_m39da980b31b90916, 3, 39, true)) {
               return ItemStack.EMPTY;
            }

            local4_2_m39da980b31b90916.onQuickCraft(local5_3_m39da980b31b90916, local3_1_m39da980b31b90916);
         } else if (arg1_m39da980b31b90916 != 0 && arg1_m39da980b31b90916 != 1) {
            if (!local6_4_m39da980b31b90916.isEmpty() && !local7_5_m39da980b31b90916.isEmpty()) {
               if (arg1_m39da980b31b90916 >= 3 && arg1_m39da980b31b90916 < 30) {
                  if (!this.moveItemStackTo(local5_3_m39da980b31b90916, 30, 39, false)) {
                     return ItemStack.EMPTY;
                  }
               } else if (arg1_m39da980b31b90916 >= 30 && arg1_m39da980b31b90916 < 39 && !this.moveItemStackTo(local5_3_m39da980b31b90916, 3, 30, false)) {
                  return ItemStack.EMPTY;
               }
            } else if (!this.moveItemStackTo(local5_3_m39da980b31b90916, 0, 2, false)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(local5_3_m39da980b31b90916, 3, 39, false)) {
            return ItemStack.EMPTY;
         }

         if (local5_3_m39da980b31b90916.isEmpty()) {
            local4_2_m39da980b31b90916.setByPlayer(ItemStack.EMPTY);
         } else {
            local4_2_m39da980b31b90916.setChanged();
         }

         if (local5_3_m39da980b31b90916.getCount() == local3_1_m39da980b31b90916.getCount()) {
            return ItemStack.EMPTY;
         }

         local4_2_m39da980b31b90916.onTake(arg0_m39da980b31b90916, local5_3_m39da980b31b90916);
      }

      return local3_1_m39da980b31b90916;
   }

   @Override
   public boolean stillValid(Player arg0_m2aa136dcc6224b4d) {
      return stillValid(this.access, arg0_m2aa136dcc6224b4d, Blocks.GRINDSTONE);
   }

   @Override
   public void removed(Player arg0_m1962c00b2e1b5294) {
      super.removed(arg0_m1962c00b2e1b5294);
      this.access.execute((arg1_mfaa82d4d4d06586f, arg2_mfaa82d4d4d06586f) -> this.clearContainer(arg0_m1962c00b2e1b5294, this.repairSlots));
   }

   private ItemStack removeNonCursesFrom(ItemStack arg0_mf4bd5e556afccfcd) {
      ItemEnchantments local2_1_mf4bd5e556afccfcd = EnchantmentHelper.updateEnchantments(
         arg0_mf4bd5e556afccfcd,
         arg0_m492650211b60b4d1 -> arg0_m492650211b60b4d1.removeIf(arg0_m6a03747b6af78043 -> !arg0_m6a03747b6af78043.is(EnchantmentTags.CURSE))
      );
      if (arg0_mf4bd5e556afccfcd.is(Items.ENCHANTED_BOOK) && local2_1_mf4bd5e556afccfcd.isEmpty()) {
         arg0_mf4bd5e556afccfcd = arg0_mf4bd5e556afccfcd.transmuteCopy(Items.BOOK);
      }

      int local3_3_mf4bd5e556afccfcd = 0;

      for (int local4_4_mf4bd5e556afccfcd = 0; local4_4_mf4bd5e556afccfcd < local2_1_mf4bd5e556afccfcd.size(); local4_4_mf4bd5e556afccfcd++) {
         local3_3_mf4bd5e556afccfcd = AnvilMenu.calculateIncreasedRepairCost(local3_3_mf4bd5e556afccfcd);
      }

      arg0_mf4bd5e556afccfcd.set(DataComponents.REPAIR_COST, local3_3_mf4bd5e556afccfcd);
      return arg0_mf4bd5e556afccfcd;
   }

   @Override
   public void slotsChanged(Container arg0_mfde72b99dd096e71) {
      super.slotsChanged(arg0_mfde72b99dd096e71);
      if (arg0_mfde72b99dd096e71 == this.repairSlots) {
         this.createResult();
      }
   }

   private void mergeEnchantsFrom(ItemStack arg0_mcad886749804c9d0, ItemStack arg1_mcad886749804c9d0) {
      EnchantmentHelper.updateEnchantments(arg0_mcad886749804c9d0, arg1_m189f7a3f4819ad41 -> {
         ItemEnchantments local2_1_m189f7a3f4819ad41 = EnchantmentHelper.getEnchantmentsForCrafting(arg1_mcad886749804c9d0);

         for (Entry<Holder<Enchantment>> local4_3_m189f7a3f4819ad41 : local2_1_m189f7a3f4819ad41.entrySet()) {
            Holder<Enchantment> local5_4_m189f7a3f4819ad41 = local4_3_m189f7a3f4819ad41.getKey();
            if (!local5_4_m189f7a3f4819ad41.is(EnchantmentTags.CURSE) || arg1_m189f7a3f4819ad41.getLevel(local5_4_m189f7a3f4819ad41) == 0) {
               arg1_m189f7a3f4819ad41.upgrade(local5_4_m189f7a3f4819ad41, local4_3_m189f7a3f4819ad41.getIntValue());
            }
         }
      });
   }

   private ItemStack mergeItems(ItemStack arg0_m25c64d2acc45f89e, ItemStack arg1_m25c64d2acc45f89e) {
      if (!arg0_m25c64d2acc45f89e.is(arg1_m25c64d2acc45f89e.getItem())) {
         return ItemStack.EMPTY;
      }

      int local3_2_m25c64d2acc45f89e = Math.max(arg0_m25c64d2acc45f89e.getMaxDamage(), arg1_m25c64d2acc45f89e.getMaxDamage());
      int local4_3_m25c64d2acc45f89e = arg0_m25c64d2acc45f89e.getMaxDamage() - arg0_m25c64d2acc45f89e.getDamageValue();
      int local5_4_m25c64d2acc45f89e = arg1_m25c64d2acc45f89e.getMaxDamage() - arg1_m25c64d2acc45f89e.getDamageValue();
      int local6_5_m25c64d2acc45f89e = local4_3_m25c64d2acc45f89e + local5_4_m25c64d2acc45f89e + local3_2_m25c64d2acc45f89e * 5 / 100;
      int local7_6_m25c64d2acc45f89e = 1;
      if (!arg0_m25c64d2acc45f89e.isDamageableItem()) {
         if (arg0_m25c64d2acc45f89e.getMaxStackSize() < 2 || !ItemStack.matches(arg0_m25c64d2acc45f89e, arg1_m25c64d2acc45f89e)) {
            return ItemStack.EMPTY;
         }

         local7_6_m25c64d2acc45f89e = 2;
      }

      ItemStack local8_10_m25c64d2acc45f89e = arg0_m25c64d2acc45f89e.copyWithCount(local7_6_m25c64d2acc45f89e);
      if (local8_10_m25c64d2acc45f89e.isDamageableItem()) {
         local8_10_m25c64d2acc45f89e.set(DataComponents.MAX_DAMAGE, local3_2_m25c64d2acc45f89e);
         local8_10_m25c64d2acc45f89e.setDamageValue(Math.max(local3_2_m25c64d2acc45f89e - local6_5_m25c64d2acc45f89e, 0));
      }

      this.mergeEnchantsFrom(local8_10_m25c64d2acc45f89e, arg1_m25c64d2acc45f89e);
      return this.removeNonCursesFrom(local8_10_m25c64d2acc45f89e);
   }

   private ItemStack computeResult(ItemStack arg0_me6a581913fb3ff07, ItemStack arg1_me6a581913fb3ff07) {
      boolean local3_4_me6a581913fb3ff07 = !arg0_me6a581913fb3ff07.isEmpty() || !arg1_me6a581913fb3ff07.isEmpty();
      if (!local3_4_me6a581913fb3ff07) {
         return ItemStack.EMPTY;
      }

      if (arg0_me6a581913fb3ff07.getCount() <= 1 && arg1_me6a581913fb3ff07.getCount() <= 1) {
         boolean local4_8_me6a581913fb3ff07 = !arg0_me6a581913fb3ff07.isEmpty() && !arg1_me6a581913fb3ff07.isEmpty();
         if (!local4_8_me6a581913fb3ff07) {
            ItemStack local5_11_me6a581913fb3ff07 = !arg0_me6a581913fb3ff07.isEmpty() ? arg0_me6a581913fb3ff07 : arg1_me6a581913fb3ff07;
            return !EnchantmentHelper.hasAnyEnchantments(local5_11_me6a581913fb3ff07)
               ? ItemStack.EMPTY
               : this.removeNonCursesFrom(local5_11_me6a581913fb3ff07.copy());
         } else {
            return this.mergeItems(arg0_me6a581913fb3ff07, arg1_me6a581913fb3ff07);
         }
      } else {
         return ItemStack.EMPTY;
      }
   }

   public GrindstoneMenu(int arg0_md865d88b8a09e8d7, Inventory arg1_md865d88b8a09e8d7, final ContainerLevelAccess arg2_md865d88b8a09e8d7) {
      super(MenuType.GRINDSTONE, arg0_md865d88b8a09e8d7);
      this.access = arg2_md865d88b8a09e8d7;
      this.addSlot(new Slot(this.repairSlots, 0, 49, 19) {
         @Override
         public boolean mayPlace(ItemStack arg0_mcc2179715289ce3e) {
            return arg0_mcc2179715289ce3e.isDamageableItem() || EnchantmentHelper.hasAnyEnchantments(arg0_mcc2179715289ce3e);
         }
      });
      this.addSlot(new Slot(this.repairSlots, 1, 49, 40) {
         @Override
         public boolean mayPlace(ItemStack arg0_m546c623e0e2293c9) {
            return arg0_m546c623e0e2293c9.isDamageableItem() || EnchantmentHelper.hasAnyEnchantments(arg0_m546c623e0e2293c9);
         }
      });
      this.addSlot(
         new Slot(this.resultSlots, 2, 129, 34) {
            @Override
            public void onTake(Player arg0_m9334f20369727ba8, ItemStack arg1_m9334f20369727ba8) {
               arg2_md865d88b8a09e8d7.execute(
                  (arg0_m4d3c69d0ffd4dcfe, arg1_m4d3c69d0ffd4dcfe) -> {
                     if (arg0_m4d3c69d0ffd4dcfe instanceof ServerLevel) {
                        ExperienceOrb.award(
                           (ServerLevel)arg0_m4d3c69d0ffd4dcfe, Vec3.atCenterOf(arg1_m4d3c69d0ffd4dcfe), this.getExperienceAmount(arg0_m4d3c69d0ffd4dcfe)
                        );
                     }

                     arg0_m4d3c69d0ffd4dcfe.levelEvent(1042, arg1_m4d3c69d0ffd4dcfe, 0);
                  }
               );
               GrindstoneMenu.this.repairSlots.setItem(0, ItemStack.EMPTY);
               GrindstoneMenu.this.repairSlots.setItem(1, ItemStack.EMPTY);
            }

            @Override
            public boolean mayPlace(ItemStack arg0_m76946116ab6977ae) {
               return false;
            }

            private int getExperienceFromItem(ItemStack arg0_m392548f380338af3) {
               int local2_1_m392548f380338af3 = 0;
               ItemEnchantments local3_2_m392548f380338af3 = EnchantmentHelper.getEnchantmentsForCrafting(arg0_m392548f380338af3);

               for (Entry<Holder<Enchantment>> local5_4_m392548f380338af3 : local3_2_m392548f380338af3.entrySet()) {
                  Holder<Enchantment> local6_5_m392548f380338af3 = local5_4_m392548f380338af3.getKey();
                  int local7_6_m392548f380338af3 = local5_4_m392548f380338af3.getIntValue();
                  if (!local6_5_m392548f380338af3.is(EnchantmentTags.CURSE)) {
                     local2_1_m392548f380338af3 += local6_5_m392548f380338af3.value().getMinCost(local7_6_m392548f380338af3);
                  }
               }

               return local2_1_m392548f380338af3;
            }

            private int getExperienceAmount(Level arg0_mc7662c342585046f) {
               int local2_1_mc7662c342585046f = 0;
               local2_1_mc7662c342585046f += this.getExperienceFromItem(GrindstoneMenu.this.repairSlots.getItem(0));
               local2_1_mc7662c342585046f += this.getExperienceFromItem(GrindstoneMenu.this.repairSlots.getItem(1));
               if (local2_1_mc7662c342585046f > 0) {
                  int local3_2_mc7662c342585046f = (int)Math.ceil(local2_1_mc7662c342585046f / 2.0);
                  return local3_2_mc7662c342585046f + arg0_mc7662c342585046f.random.nextInt(local3_2_mc7662c342585046f);
               } else {
                  return 0;
               }
            }
         }
      );
      this.addStandardInventorySlots(arg1_md865d88b8a09e8d7, 8, 84);
   }

   public GrindstoneMenu(int arg0_m024e57c63d3d8661, Inventory arg1_m024e57c63d3d8661) {
      this(arg0_m024e57c63d3d8661, arg1_m024e57c63d3d8661, ContainerLevelAccess.NULL);
   }

   private void createResult() {
      this.resultSlots.setItem(0, this.computeResult(this.repairSlots.getItem(0), this.repairSlots.getItem(1)));
      this.broadcastChanges();
   }
}

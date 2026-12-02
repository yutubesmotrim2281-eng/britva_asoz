package net.minecraft.world.inventory;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class AnvilMenu extends ItemCombinerMenu {
   public static final int INPUT_SLOT = 0;
   public static final int ADDITIONAL_SLOT = 1;
   public static final int RESULT_SLOT = 2;
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final boolean DEBUG_COST = false;
   public static final int MAX_NAME_LENGTH = 50;
   private int repairItemCountCost;
   @Nullable
   private String itemName;
   private final DataSlot cost = DataSlot.standalone();
   private boolean onlyRenaming = false;
   private static final int COST_FAIL = 0;
   private static final int COST_BASE = 1;
   private static final int COST_ADDED_BASE = 1;
   private static final int COST_REPAIR_MATERIAL = 1;
   private static final int COST_REPAIR_SACRIFICE = 2;
   private static final int COST_INCOMPATIBLE_PENALTY = 1;
   private static final int COST_RENAME = 1;
   private static final int INPUT_SLOT_X_PLACEMENT = 27;
   private static final int ADDITIONAL_SLOT_X_PLACEMENT = 76;
   private static final int RESULT_SLOT_X_PLACEMENT = 134;
   private static final int SLOT_Y_PLACEMENT = 47;

   public static int calculateIncreasedRepairCost(int arg0_me07bd9d51cee04a3) {
      return (int)Math.min(arg0_me07bd9d51cee04a3 * 2L + 1L, 2147483647L);
   }

   public AnvilMenu(int arg0_mecbdd662c6f30bcf, Inventory arg1_mecbdd662c6f30bcf, ContainerLevelAccess arg2_mecbdd662c6f30bcf) {
      super(MenuType.ANVIL, arg0_mecbdd662c6f30bcf, arg1_mecbdd662c6f30bcf, arg2_mecbdd662c6f30bcf, createInputSlotDefinitions());
      this.addDataSlot(this.cost);
   }

   @Override
   public void createResult() {
      ItemStack local1_1_mc9efb6ef72f31ca2 = this.inputSlots.getItem(0);
      this.onlyRenaming = false;
      this.cost.set(1);
      int local2_2_mc9efb6ef72f31ca2 = 0;
      long local3_3_mc9efb6ef72f31ca2 = 0L;
      int local5_4_mc9efb6ef72f31ca2 = 0;
      if (!local1_1_mc9efb6ef72f31ca2.isEmpty() && EnchantmentHelper.canStoreEnchantments(local1_1_mc9efb6ef72f31ca2)) {
         ItemStack local6_5_mc9efb6ef72f31ca2 = local1_1_mc9efb6ef72f31ca2.copy();
         ItemStack local7_6_mc9efb6ef72f31ca2 = this.inputSlots.getItem(1);
         ItemEnchantments.Mutable local8_7_mc9efb6ef72f31ca2 = new ItemEnchantments.Mutable(
            EnchantmentHelper.getEnchantmentsForCrafting(local6_5_mc9efb6ef72f31ca2)
         );
         local3_3_mc9efb6ef72f31ca2 += (long)local1_1_mc9efb6ef72f31ca2.getOrDefault(DataComponents.REPAIR_COST, 0).intValue()
            + local7_6_mc9efb6ef72f31ca2.getOrDefault(DataComponents.REPAIR_COST, 0).intValue();
         this.repairItemCountCost = 0;
         if (!local7_6_mc9efb6ef72f31ca2.isEmpty()) {
            boolean local9_8_mc9efb6ef72f31ca2 = local7_6_mc9efb6ef72f31ca2.has(DataComponents.STORED_ENCHANTMENTS);
            if (local6_5_mc9efb6ef72f31ca2.isDamageableItem() && local1_1_mc9efb6ef72f31ca2.isValidRepairItem(local7_6_mc9efb6ef72f31ca2)) {
               int local10_9_mc9efb6ef72f31ca2 = Math.min(local6_5_mc9efb6ef72f31ca2.getDamageValue(), local6_5_mc9efb6ef72f31ca2.getMaxDamage() / 4);
               if (local10_9_mc9efb6ef72f31ca2 <= 0) {
                  this.resultSlots.setItem(0, ItemStack.EMPTY);
                  this.cost.set(0);
                  return;
               }

               int local11_11_mc9efb6ef72f31ca2;
               for (local11_11_mc9efb6ef72f31ca2 = 0;
                  local10_9_mc9efb6ef72f31ca2 > 0 && local11_11_mc9efb6ef72f31ca2 < local7_6_mc9efb6ef72f31ca2.getCount();
                  local11_11_mc9efb6ef72f31ca2++
               ) {
                  int local12_12_mc9efb6ef72f31ca2 = local6_5_mc9efb6ef72f31ca2.getDamageValue() - local10_9_mc9efb6ef72f31ca2;
                  local6_5_mc9efb6ef72f31ca2.setDamageValue(local12_12_mc9efb6ef72f31ca2);
                  local2_2_mc9efb6ef72f31ca2++;
                  local10_9_mc9efb6ef72f31ca2 = Math.min(local6_5_mc9efb6ef72f31ca2.getDamageValue(), local6_5_mc9efb6ef72f31ca2.getMaxDamage() / 4);
               }

               this.repairItemCountCost = local11_11_mc9efb6ef72f31ca2;
            } else {
               if (!local9_8_mc9efb6ef72f31ca2
                  && (!local6_5_mc9efb6ef72f31ca2.is(local7_6_mc9efb6ef72f31ca2.getItem()) || !local6_5_mc9efb6ef72f31ca2.isDamageableItem())) {
                  this.resultSlots.setItem(0, ItemStack.EMPTY);
                  this.cost.set(0);
                  return;
               }

               if (local6_5_mc9efb6ef72f31ca2.isDamageableItem() && !local9_8_mc9efb6ef72f31ca2) {
                  int local10_19_mc9efb6ef72f31ca2 = local1_1_mc9efb6ef72f31ca2.getMaxDamage() - local1_1_mc9efb6ef72f31ca2.getDamageValue();
                  int local11_20_mc9efb6ef72f31ca2 = local7_6_mc9efb6ef72f31ca2.getMaxDamage() - local7_6_mc9efb6ef72f31ca2.getDamageValue();
                  int local12_21_mc9efb6ef72f31ca2 = local11_20_mc9efb6ef72f31ca2 + local6_5_mc9efb6ef72f31ca2.getMaxDamage() * 12 / 100;
                  int local13_22_mc9efb6ef72f31ca2 = local10_19_mc9efb6ef72f31ca2 + local12_21_mc9efb6ef72f31ca2;
                  int local14_23_mc9efb6ef72f31ca2 = local6_5_mc9efb6ef72f31ca2.getMaxDamage() - local13_22_mc9efb6ef72f31ca2;
                  if (local14_23_mc9efb6ef72f31ca2 < 0) {
                     local14_23_mc9efb6ef72f31ca2 = 0;
                  }

                  if (local14_23_mc9efb6ef72f31ca2 < local6_5_mc9efb6ef72f31ca2.getDamageValue()) {
                     local6_5_mc9efb6ef72f31ca2.setDamageValue(local14_23_mc9efb6ef72f31ca2);
                     local2_2_mc9efb6ef72f31ca2 += 2;
                  }
               }

               ItemEnchantments local10_26_mc9efb6ef72f31ca2 = EnchantmentHelper.getEnchantmentsForCrafting(local7_6_mc9efb6ef72f31ca2);
               boolean local11_27_mc9efb6ef72f31ca2 = false;
               boolean local12_28_mc9efb6ef72f31ca2 = false;

               for (Entry<Holder<Enchantment>> local14_30_mc9efb6ef72f31ca2 : local10_26_mc9efb6ef72f31ca2.entrySet()) {
                  Holder<Enchantment> local15_31_mc9efb6ef72f31ca2 = local14_30_mc9efb6ef72f31ca2.getKey();
                  int local16_32_mc9efb6ef72f31ca2 = local8_7_mc9efb6ef72f31ca2.getLevel(local15_31_mc9efb6ef72f31ca2);
                  int local17_33_mc9efb6ef72f31ca2 = local14_30_mc9efb6ef72f31ca2.getIntValue();
                  local17_33_mc9efb6ef72f31ca2 = local16_32_mc9efb6ef72f31ca2 == local17_33_mc9efb6ef72f31ca2
                     ? local17_33_mc9efb6ef72f31ca2 + 1
                     : Math.max(local17_33_mc9efb6ef72f31ca2, local16_32_mc9efb6ef72f31ca2);
                  Enchantment local18_36_mc9efb6ef72f31ca2 = local15_31_mc9efb6ef72f31ca2.value();
                  boolean local19_37_mc9efb6ef72f31ca2 = local18_36_mc9efb6ef72f31ca2.canEnchant(local1_1_mc9efb6ef72f31ca2);
                  if (this.player.getAbilities().instabuild || local1_1_mc9efb6ef72f31ca2.is(Items.ENCHANTED_BOOK)) {
                     local19_37_mc9efb6ef72f31ca2 = true;
                  }

                  for (Holder<Enchantment> local21_41_mc9efb6ef72f31ca2 : local8_7_mc9efb6ef72f31ca2.keySet()) {
                     if (!local21_41_mc9efb6ef72f31ca2.equals(local15_31_mc9efb6ef72f31ca2)
                        && !Enchantment.areCompatible(local15_31_mc9efb6ef72f31ca2, local21_41_mc9efb6ef72f31ca2)) {
                        local19_37_mc9efb6ef72f31ca2 = false;
                        local2_2_mc9efb6ef72f31ca2++;
                     }
                  }

                  if (!local19_37_mc9efb6ef72f31ca2) {
                     local12_28_mc9efb6ef72f31ca2 = true;
                  } else {
                     local11_27_mc9efb6ef72f31ca2 = true;
                     if (local17_33_mc9efb6ef72f31ca2 > local18_36_mc9efb6ef72f31ca2.getMaxLevel()) {
                        local17_33_mc9efb6ef72f31ca2 = local18_36_mc9efb6ef72f31ca2.getMaxLevel();
                     }

                     local8_7_mc9efb6ef72f31ca2.set(local15_31_mc9efb6ef72f31ca2, local17_33_mc9efb6ef72f31ca2);
                     int local20_46_mc9efb6ef72f31ca2 = local18_36_mc9efb6ef72f31ca2.getAnvilCost();
                     if (local9_8_mc9efb6ef72f31ca2) {
                        local20_46_mc9efb6ef72f31ca2 = Math.max(1, local20_46_mc9efb6ef72f31ca2 / 2);
                     }

                     local2_2_mc9efb6ef72f31ca2 += local20_46_mc9efb6ef72f31ca2 * local17_33_mc9efb6ef72f31ca2;
                     if (local1_1_mc9efb6ef72f31ca2.getCount() > 1) {
                        local2_2_mc9efb6ef72f31ca2 = 40;
                     }
                  }
               }

               if (local12_28_mc9efb6ef72f31ca2 && !local11_27_mc9efb6ef72f31ca2) {
                  this.resultSlots.setItem(0, ItemStack.EMPTY);
                  this.cost.set(0);
                  return;
               }
            }
         }

         if (this.itemName != null && !StringUtil.isBlank(this.itemName)) {
            if (!this.itemName.equals(local1_1_mc9efb6ef72f31ca2.getHoverName().getString())) {
               local5_4_mc9efb6ef72f31ca2 = 1;
               local2_2_mc9efb6ef72f31ca2 += local5_4_mc9efb6ef72f31ca2;
               local6_5_mc9efb6ef72f31ca2.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
            }
         } else if (local1_1_mc9efb6ef72f31ca2.has(DataComponents.CUSTOM_NAME)) {
            local5_4_mc9efb6ef72f31ca2 = 1;
            local2_2_mc9efb6ef72f31ca2 += local5_4_mc9efb6ef72f31ca2;
            local6_5_mc9efb6ef72f31ca2.remove(DataComponents.CUSTOM_NAME);
         }

         int local9_55_mc9efb6ef72f31ca2 = local2_2_mc9efb6ef72f31ca2 <= 0
            ? 0
            : (int)Mth.clamp(local3_3_mc9efb6ef72f31ca2 + local2_2_mc9efb6ef72f31ca2, 0L, 2147483647L);
         this.cost.set(local9_55_mc9efb6ef72f31ca2);
         if (local2_2_mc9efb6ef72f31ca2 <= 0) {
            local6_5_mc9efb6ef72f31ca2 = ItemStack.EMPTY;
         }

         if (local5_4_mc9efb6ef72f31ca2 == local2_2_mc9efb6ef72f31ca2 && local5_4_mc9efb6ef72f31ca2 > 0) {
            if (this.cost.get() >= 40) {
               this.cost.set(39);
            }

            this.onlyRenaming = true;
         }

         if (this.cost.get() >= 40 && !this.player.getAbilities().instabuild) {
            local6_5_mc9efb6ef72f31ca2 = ItemStack.EMPTY;
         }

         if (!local6_5_mc9efb6ef72f31ca2.isEmpty()) {
            int local10_60_mc9efb6ef72f31ca2 = local6_5_mc9efb6ef72f31ca2.getOrDefault(DataComponents.REPAIR_COST, 0);
            if (local10_60_mc9efb6ef72f31ca2 < local7_6_mc9efb6ef72f31ca2.getOrDefault(DataComponents.REPAIR_COST, 0)) {
               local10_60_mc9efb6ef72f31ca2 = local7_6_mc9efb6ef72f31ca2.getOrDefault(DataComponents.REPAIR_COST, 0);
            }

            if (local5_4_mc9efb6ef72f31ca2 != local2_2_mc9efb6ef72f31ca2 || local5_4_mc9efb6ef72f31ca2 == 0) {
               local10_60_mc9efb6ef72f31ca2 = calculateIncreasedRepairCost(local10_60_mc9efb6ef72f31ca2);
            }

            local6_5_mc9efb6ef72f31ca2.set(DataComponents.REPAIR_COST, local10_60_mc9efb6ef72f31ca2);
            EnchantmentHelper.setEnchantments(local6_5_mc9efb6ef72f31ca2, local8_7_mc9efb6ef72f31ca2.toImmutable());
         }

         this.resultSlots.setItem(0, local6_5_mc9efb6ef72f31ca2);
         this.broadcastChanges();
      } else {
         this.resultSlots.setItem(0, ItemStack.EMPTY);
         this.cost.set(0);
      }
   }

   public AnvilMenu(int arg0_mf1e3be7d1eb7f193, Inventory arg1_mf1e3be7d1eb7f193) {
      this(arg0_mf1e3be7d1eb7f193, arg1_mf1e3be7d1eb7f193, ContainerLevelAccess.NULL);
   }

   @Override
   protected boolean isValidBlock(BlockState arg0_mdbb9012ab06e9822) {
      return arg0_mdbb9012ab06e9822.is(BlockTags.ANVIL);
   }

   @Override
   protected void onTake(Player arg0_m51d02c81b53cba01, ItemStack arg1_m51d02c81b53cba01) {
      if (!arg0_m51d02c81b53cba01.getAbilities().instabuild) {
         arg0_m51d02c81b53cba01.giveExperienceLevels(-this.cost.get());
      }

      if (this.repairItemCountCost > 0) {
         ItemStack local3_2_m51d02c81b53cba01 = this.inputSlots.getItem(1);
         if (!local3_2_m51d02c81b53cba01.isEmpty() && local3_2_m51d02c81b53cba01.getCount() > this.repairItemCountCost) {
            local3_2_m51d02c81b53cba01.shrink(this.repairItemCountCost);
            this.inputSlots.setItem(1, local3_2_m51d02c81b53cba01);
         } else {
            this.inputSlots.setItem(1, ItemStack.EMPTY);
         }
      } else if (!this.onlyRenaming) {
         this.inputSlots.setItem(1, ItemStack.EMPTY);
      }

      this.cost.set(0);
      this.inputSlots.setItem(0, ItemStack.EMPTY);
      this.access
         .execute(
            (arg1_mf978035a537b6e0d, arg2_mf978035a537b6e0d) -> {
               BlockState local3_1_mf978035a537b6e0d = arg1_mf978035a537b6e0d.getBlockState(arg2_mf978035a537b6e0d);
               if (!arg0_m51d02c81b53cba01.hasInfiniteMaterials()
                  && local3_1_mf978035a537b6e0d.is(BlockTags.ANVIL)
                  && arg0_m51d02c81b53cba01.getRandom().nextFloat() < 0.12F) {
                  BlockState local4_2_mf978035a537b6e0d = AnvilBlock.damage(local3_1_mf978035a537b6e0d);
                  if (local4_2_mf978035a537b6e0d == null) {
                     arg1_mf978035a537b6e0d.removeBlock(arg2_mf978035a537b6e0d, false);
                     arg1_mf978035a537b6e0d.levelEvent(1029, arg2_mf978035a537b6e0d, 0);
                  } else {
                     arg1_mf978035a537b6e0d.setBlock(arg2_mf978035a537b6e0d, local4_2_mf978035a537b6e0d, 2);
                     arg1_mf978035a537b6e0d.levelEvent(1030, arg2_mf978035a537b6e0d, 0);
                  }
               } else {
                  arg1_mf978035a537b6e0d.levelEvent(1030, arg2_mf978035a537b6e0d, 0);
               }
            }
         );
   }

   @Override
   protected boolean mayPickup(Player arg0_mdbf37186c0e39c5b, boolean arg1_mdbf37186c0e39c5b) {
      return (arg0_mdbf37186c0e39c5b.hasInfiniteMaterials() || arg0_mdbf37186c0e39c5b.experienceLevel >= this.cost.get()) && this.cost.get() > 0;
   }

   public boolean setItemName(String arg0_m28d5915727fa25c5) {
      String local2_1_m28d5915727fa25c5 = validateName(arg0_m28d5915727fa25c5);
      if (local2_1_m28d5915727fa25c5 != null && !local2_1_m28d5915727fa25c5.equals(this.itemName)) {
         this.itemName = local2_1_m28d5915727fa25c5;
         if (this.getSlot(2).hasItem()) {
            ItemStack local3_2_m28d5915727fa25c5 = this.getSlot(2).getItem();
            if (StringUtil.isBlank(local2_1_m28d5915727fa25c5)) {
               local3_2_m28d5915727fa25c5.remove(DataComponents.CUSTOM_NAME);
            } else {
               local3_2_m28d5915727fa25c5.set(DataComponents.CUSTOM_NAME, Component.literal(local2_1_m28d5915727fa25c5));
            }
         }

         this.createResult();
         return true;
      } else {
         return false;
      }
   }

   public int getCost() {
      return this.cost.get();
   }

   @Nullable
   private static String validateName(String arg0_ma553ea0529ba0691) {
      String local1_1_ma553ea0529ba0691 = StringUtil.filterText(arg0_ma553ea0529ba0691);
      return local1_1_ma553ea0529ba0691.length() <= 50 ? local1_1_ma553ea0529ba0691 : null;
   }

   private static ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
      return ItemCombinerMenuSlotDefinition.create()
         .withSlot(0, 27, 47, arg0_mbcd7d8067f4500dd -> true)
         .withSlot(1, 76, 47, arg0_m3713c552b04dbb34 -> true)
         .withResultSlot(2, 134, 47)
         .build();
   }
}

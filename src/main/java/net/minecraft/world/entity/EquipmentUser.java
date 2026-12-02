package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

public interface EquipmentUser {
   void setItemSlot(EquipmentSlot var1, ItemStack var2);

   void setDropChance(EquipmentSlot var1, float var2);

   @Nullable
   default EquipmentSlot resolveSlot(ItemStack arg0_m9fd1e5ff4bd9579e, List<EquipmentSlot> arg1_m9fd1e5ff4bd9579e) {
      if (arg0_m9fd1e5ff4bd9579e.isEmpty()) {
         return null;
      }

      Equippable local3_2_m9fd1e5ff4bd9579e = arg0_m9fd1e5ff4bd9579e.get(DataComponents.EQUIPPABLE);
      if (local3_2_m9fd1e5ff4bd9579e != null) {
         EquipmentSlot local4_3_m9fd1e5ff4bd9579e = local3_2_m9fd1e5ff4bd9579e.slot();
         if (!arg1_m9fd1e5ff4bd9579e.contains(local4_3_m9fd1e5ff4bd9579e)) {
            return local4_3_m9fd1e5ff4bd9579e;
         }
      } else if (!arg1_m9fd1e5ff4bd9579e.contains(EquipmentSlot.MAINHAND)) {
         return EquipmentSlot.MAINHAND;
      }

      return null;
   }

   default void equip(
      ResourceKey<LootTable> arg0_m7d0ef67c23217432,
      LootParams arg1_m7d0ef67c23217432,
      long arg2_m7d0ef67c23217432,
      Map<EquipmentSlot, Float> arg3_m7d0ef67c23217432
   ) {
      LootTable local6_1_m7d0ef67c23217432 = arg1_m7d0ef67c23217432.getLevel().getServer().reloadableRegistries().getLootTable(arg0_m7d0ef67c23217432);
      if (local6_1_m7d0ef67c23217432 != LootTable.EMPTY) {
         List<ItemStack> local7_2_m7d0ef67c23217432 = local6_1_m7d0ef67c23217432.getRandomItems(arg1_m7d0ef67c23217432, arg2_m7d0ef67c23217432);
         List<EquipmentSlot> local8_3_m7d0ef67c23217432 = new ArrayList<>();

         for (ItemStack local10_5_m7d0ef67c23217432 : local7_2_m7d0ef67c23217432) {
            EquipmentSlot local11_6_m7d0ef67c23217432 = this.resolveSlot(local10_5_m7d0ef67c23217432, local8_3_m7d0ef67c23217432);
            if (local11_6_m7d0ef67c23217432 != null) {
               ItemStack local12_7_m7d0ef67c23217432 = local11_6_m7d0ef67c23217432.limit(local10_5_m7d0ef67c23217432);
               this.setItemSlot(local11_6_m7d0ef67c23217432, local12_7_m7d0ef67c23217432);
               Float local13_8_m7d0ef67c23217432 = arg3_m7d0ef67c23217432.get(local11_6_m7d0ef67c23217432);
               if (local13_8_m7d0ef67c23217432 != null) {
                  this.setDropChance(local11_6_m7d0ef67c23217432, local13_8_m7d0ef67c23217432);
               }

               local8_3_m7d0ef67c23217432.add(local11_6_m7d0ef67c23217432);
            }
         }
      }
   }

   ItemStack getItemBySlot(EquipmentSlot var1);

   default void equip(EquipmentTable arg0_ma4e420d94e01dfb0, LootParams arg1_ma4e420d94e01dfb0) {
      this.equip(arg0_ma4e420d94e01dfb0.lootTable(), arg1_ma4e420d94e01dfb0, arg0_ma4e420d94e01dfb0.slotDropChances());
   }

   default void equip(ResourceKey<LootTable> arg0_m556ac4572780d4f9, LootParams arg1_m556ac4572780d4f9, Map<EquipmentSlot, Float> arg2_m556ac4572780d4f9) {
      this.equip(arg0_m556ac4572780d4f9, arg1_m556ac4572780d4f9, 0L, arg2_m556ac4572780d4f9);
   }
}

package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;

public record SlotsPredicate(Map<SlotRange, ItemPredicate> slots) {
   public static final Codec<SlotsPredicate> CODEC = Codec.unboundedMap(SlotRanges.CODEC, ItemPredicate.CODEC).xmap(SlotsPredicate::new, SlotsPredicate::slots);

   private static boolean matchSlots(Entity arg0_mfd26d02fa7087128, ItemPredicate arg1_mfd26d02fa7087128, IntList arg2_mfd26d02fa7087128) {
      for (int local3_1_mfd26d02fa7087128 = 0; local3_1_mfd26d02fa7087128 < arg2_mfd26d02fa7087128.size(); local3_1_mfd26d02fa7087128++) {
         int local4_2_mfd26d02fa7087128 = arg2_mfd26d02fa7087128.getInt(local3_1_mfd26d02fa7087128);
         SlotAccess local5_3_mfd26d02fa7087128 = arg0_mfd26d02fa7087128.getSlot(local4_2_mfd26d02fa7087128);
         if (arg1_mfd26d02fa7087128.test(local5_3_mfd26d02fa7087128.get())) {
            return true;
         }
      }

      return false;
   }

   public boolean matches(Entity arg0_m1ac9e58165342086) {
      for (Entry<SlotRange, ItemPredicate> local3_2_m1ac9e58165342086 : this.slots.entrySet()) {
         if (!matchSlots(arg0_m1ac9e58165342086, local3_2_m1ac9e58165342086.getValue(), local3_2_m1ac9e58165342086.getKey().slots())) {
            return false;
         }
      }

      return true;
   }
}

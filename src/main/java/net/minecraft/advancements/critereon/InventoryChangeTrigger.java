package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class InventoryChangeTrigger extends SimpleCriterionTrigger<InventoryChangeTrigger.TriggerInstance> {
   @Override
   public Codec<InventoryChangeTrigger.TriggerInstance> codec() {
      return InventoryChangeTrigger.TriggerInstance.CODEC;
   }

   private void trigger(
      ServerPlayer arg0_meafc22f2731c58a2,
      Inventory arg1_meafc22f2731c58a2,
      ItemStack arg2_meafc22f2731c58a2,
      int arg3_meafc22f2731c58a2,
      int arg4_meafc22f2731c58a2,
      int arg5_meafc22f2731c58a2
   ) {
      this.trigger(
         arg0_meafc22f2731c58a2,
         arg5_mf22a92de9b5f15f2 -> arg5_mf22a92de9b5f15f2.matches(
            arg1_meafc22f2731c58a2, arg2_meafc22f2731c58a2, arg3_meafc22f2731c58a2, arg4_meafc22f2731c58a2, arg5_meafc22f2731c58a2
         )
      );
   }

   public void trigger(ServerPlayer arg0_m70f371a6d84c21b7, Inventory arg1_m70f371a6d84c21b7, ItemStack arg2_m70f371a6d84c21b7) {
      int local4_1_m70f371a6d84c21b7 = 0;
      int local5_2_m70f371a6d84c21b7 = 0;
      int local6_3_m70f371a6d84c21b7 = 0;

      for (int local7_4_m70f371a6d84c21b7 = 0; local7_4_m70f371a6d84c21b7 < arg1_m70f371a6d84c21b7.getContainerSize(); local7_4_m70f371a6d84c21b7++) {
         ItemStack local8_5_m70f371a6d84c21b7 = arg1_m70f371a6d84c21b7.getItem(local7_4_m70f371a6d84c21b7);
         if (local8_5_m70f371a6d84c21b7.isEmpty()) {
            local5_2_m70f371a6d84c21b7++;
         } else {
            local6_3_m70f371a6d84c21b7++;
            if (local8_5_m70f371a6d84c21b7.getCount() >= local8_5_m70f371a6d84c21b7.getMaxStackSize()) {
               local4_1_m70f371a6d84c21b7++;
            }
         }
      }

      this.trigger(
         arg0_m70f371a6d84c21b7,
         arg1_m70f371a6d84c21b7,
         arg2_m70f371a6d84c21b7,
         local4_1_m70f371a6d84c21b7,
         local5_2_m70f371a6d84c21b7,
         local6_3_m70f371a6d84c21b7
      );
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, InventoryChangeTrigger.TriggerInstance.Slots slots, List<ItemPredicate> items)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<InventoryChangeTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m0c232c38572e44d1 -> arg0_m0c232c38572e44d1.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(InventoryChangeTrigger.TriggerInstance::player),
               InventoryChangeTrigger.TriggerInstance.Slots.CODEC
                  .optionalFieldOf("slots", InventoryChangeTrigger.TriggerInstance.Slots.ANY)
                  .forGetter(InventoryChangeTrigger.TriggerInstance::slots),
               ItemPredicate.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(InventoryChangeTrigger.TriggerInstance::items)
            )
            .apply(arg0_m0c232c38572e44d1, InventoryChangeTrigger.TriggerInstance::new)
      );

      public static Criterion<InventoryChangeTrigger.TriggerInstance> hasItems(ItemPredicate... arg0_m10cb11c4d45c2b43) {
         return CriteriaTriggers.INVENTORY_CHANGED
            .createCriterion(
               new InventoryChangeTrigger.TriggerInstance(Optional.empty(), InventoryChangeTrigger.TriggerInstance.Slots.ANY, List.of(arg0_m10cb11c4d45c2b43))
            );
      }

      public static Criterion<InventoryChangeTrigger.TriggerInstance> hasItems(ItemPredicate.Builder... arg0_m7bdb743400393e9a) {
         return hasItems(Stream.of(arg0_m7bdb743400393e9a).map(ItemPredicate.Builder::build).toArray(ItemPredicate[]::new));
      }

      public static Criterion<InventoryChangeTrigger.TriggerInstance> hasItems(ItemLike... arg0_m66662976accb862b) {
         ItemPredicate[] local1_1_m66662976accb862b = new ItemPredicate[arg0_m66662976accb862b.length];

         for (int local2_2_m66662976accb862b = 0; local2_2_m66662976accb862b < arg0_m66662976accb862b.length; local2_2_m66662976accb862b++) {
            local1_1_m66662976accb862b[local2_2_m66662976accb862b] = new ItemPredicate(
               Optional.of(HolderSet.direct(arg0_m66662976accb862b[local2_2_m66662976accb862b].asItem().builtInRegistryHolder())),
               MinMaxBounds.Ints.ANY,
               DataComponentPredicate.EMPTY,
               Map.of()
            );
         }

         return hasItems(local1_1_m66662976accb862b);
      }

      public boolean matches(
         Inventory arg0_m50fb15ca456f4507, ItemStack arg1_m50fb15ca456f4507, int arg2_m50fb15ca456f4507, int arg3_m50fb15ca456f4507, int arg4_m50fb15ca456f4507
      ) {
         if (!this.slots.matches(arg2_m50fb15ca456f4507, arg3_m50fb15ca456f4507, arg4_m50fb15ca456f4507)) {
            return false;
         }

         if (this.items.isEmpty()) {
            return true;
         }

         if (this.items.size() != 1) {
            List<ItemPredicate> local6_3_m50fb15ca456f4507 = new ObjectArrayList<>(this.items);
            int local7_4_m50fb15ca456f4507 = arg0_m50fb15ca456f4507.getContainerSize();

            for (int local8_5_m50fb15ca456f4507 = 0; local8_5_m50fb15ca456f4507 < local7_4_m50fb15ca456f4507; local8_5_m50fb15ca456f4507++) {
               if (local6_3_m50fb15ca456f4507.isEmpty()) {
                  return true;
               }

               ItemStack local9_7_m50fb15ca456f4507 = arg0_m50fb15ca456f4507.getItem(local8_5_m50fb15ca456f4507);
               if (!local9_7_m50fb15ca456f4507.isEmpty()) {
                  local6_3_m50fb15ca456f4507.removeIf(arg1_m4e5fb52e12b16abb -> arg1_m4e5fb52e12b16abb.test(local9_7_m50fb15ca456f4507));
               }
            }

            return local6_3_m50fb15ca456f4507.isEmpty();
         } else {
            return !arg1_m50fb15ca456f4507.isEmpty() && this.items.get(0).test(arg1_m50fb15ca456f4507);
         }
      }

      public record Slots(MinMaxBounds.Ints occupied, MinMaxBounds.Ints full, MinMaxBounds.Ints empty) {
         public static final Codec<InventoryChangeTrigger.TriggerInstance.Slots> CODEC = RecordCodecBuilder.create(
            arg0_m5e9513546ef95b3d -> arg0_m5e9513546ef95b3d.group(
                  MinMaxBounds.Ints.CODEC.optionalFieldOf("occupied", MinMaxBounds.Ints.ANY).forGetter(InventoryChangeTrigger.TriggerInstance.Slots::occupied),
                  MinMaxBounds.Ints.CODEC.optionalFieldOf("full", MinMaxBounds.Ints.ANY).forGetter(InventoryChangeTrigger.TriggerInstance.Slots::full),
                  MinMaxBounds.Ints.CODEC.optionalFieldOf("empty", MinMaxBounds.Ints.ANY).forGetter(InventoryChangeTrigger.TriggerInstance.Slots::empty)
               )
               .apply(arg0_m5e9513546ef95b3d, InventoryChangeTrigger.TriggerInstance.Slots::new)
         );
         public static final InventoryChangeTrigger.TriggerInstance.Slots ANY = new InventoryChangeTrigger.TriggerInstance.Slots(
            MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY, MinMaxBounds.Ints.ANY
         );

         public boolean matches(int arg0_m7191e8da395d118a, int arg1_m7191e8da395d118a, int arg2_m7191e8da395d118a) {
            if (!this.full.matches(arg0_m7191e8da395d118a)) {
               return false;
            } else {
               return !this.empty.matches(arg1_m7191e8da395d118a) ? false : this.occupied.matches(arg2_m7191e8da395d118a);
            }
         }
      }
   }
}

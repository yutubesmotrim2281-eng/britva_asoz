package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ItemDurabilityTrigger extends SimpleCriterionTrigger<ItemDurabilityTrigger.TriggerInstance> {
   public void trigger(ServerPlayer arg0_m6bd42f2d469f60b9, ItemStack arg1_m6bd42f2d469f60b9, int arg2_m6bd42f2d469f60b9) {
      this.trigger(arg0_m6bd42f2d469f60b9, arg2_m11edcf655c85c865 -> arg2_m11edcf655c85c865.matches(arg1_m6bd42f2d469f60b9, arg2_m6bd42f2d469f60b9));
   }

   @Override
   public Codec<ItemDurabilityTrigger.TriggerInstance> codec() {
      return ItemDurabilityTrigger.TriggerInstance.CODEC;
   }

   public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> item, MinMaxBounds.Ints durability, MinMaxBounds.Ints delta)
      implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<ItemDurabilityTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m1b1c97b62d215873 -> arg0_m1b1c97b62d215873.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(ItemDurabilityTrigger.TriggerInstance::player),
               ItemPredicate.CODEC.optionalFieldOf("item").forGetter(ItemDurabilityTrigger.TriggerInstance::item),
               MinMaxBounds.Ints.CODEC.optionalFieldOf("durability", MinMaxBounds.Ints.ANY).forGetter(ItemDurabilityTrigger.TriggerInstance::durability),
               MinMaxBounds.Ints.CODEC.optionalFieldOf("delta", MinMaxBounds.Ints.ANY).forGetter(ItemDurabilityTrigger.TriggerInstance::delta)
            )
            .apply(arg0_m1b1c97b62d215873, ItemDurabilityTrigger.TriggerInstance::new)
      );

      public boolean matches(ItemStack arg0_ma9892c069eed15bd, int arg1_ma9892c069eed15bd) {
         if (this.item.isPresent() && !this.item.get().test(arg0_ma9892c069eed15bd)) {
            return false;
         } else {
            return !this.durability.matches(arg0_ma9892c069eed15bd.getMaxDamage() - arg1_ma9892c069eed15bd)
               ? false
               : this.delta.matches(arg0_ma9892c069eed15bd.getDamageValue() - arg1_ma9892c069eed15bd);
         }
      }

      public static Criterion<ItemDurabilityTrigger.TriggerInstance> changedDurability(
         Optional<ContextAwarePredicate> arg0_mf80600749f3892e1, Optional<ItemPredicate> arg1_mf80600749f3892e1, MinMaxBounds.Ints arg2_mf80600749f3892e1
      ) {
         return CriteriaTriggers.ITEM_DURABILITY_CHANGED
            .createCriterion(
               new ItemDurabilityTrigger.TriggerInstance(arg0_mf80600749f3892e1, arg1_mf80600749f3892e1, arg2_mf80600749f3892e1, MinMaxBounds.Ints.ANY)
            );
      }

      public static Criterion<ItemDurabilityTrigger.TriggerInstance> changedDurability(
         Optional<ItemPredicate> arg0_mdfb789738a3df48c, MinMaxBounds.Ints arg1_mdfb789738a3df48c
      ) {
         return changedDurability(Optional.empty(), arg0_mdfb789738a3df48c, arg1_mdfb789738a3df48c);
      }
   }
}

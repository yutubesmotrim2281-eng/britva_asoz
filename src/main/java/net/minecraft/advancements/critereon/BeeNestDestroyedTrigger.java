package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BeeNestDestroyedTrigger extends SimpleCriterionTrigger<BeeNestDestroyedTrigger.TriggerInstance> {
   @Override
   public Codec<BeeNestDestroyedTrigger.TriggerInstance> codec() {
      return BeeNestDestroyedTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer arg0_m8a3e3b9796fec3aa, BlockState arg1_m8a3e3b9796fec3aa, ItemStack arg2_m8a3e3b9796fec3aa, int arg3_m8a3e3b9796fec3aa) {
      this.trigger(
         arg0_m8a3e3b9796fec3aa,
         arg3_m9b0f854b9a22a93d -> arg3_m9b0f854b9a22a93d.matches(arg1_m8a3e3b9796fec3aa, arg2_m8a3e3b9796fec3aa, arg3_m8a3e3b9796fec3aa)
      );
   }

   public record TriggerInstance(
      Optional<ContextAwarePredicate> player, Optional<Holder<Block>> block, Optional<ItemPredicate> item, MinMaxBounds.Ints beesInside
   ) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<BeeNestDestroyedTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_mb189a95b7f88bdef -> arg0_mb189a95b7f88bdef.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(BeeNestDestroyedTrigger.TriggerInstance::player),
               BuiltInRegistries.BLOCK.holderByNameCodec().optionalFieldOf("block").forGetter(BeeNestDestroyedTrigger.TriggerInstance::block),
               ItemPredicate.CODEC.optionalFieldOf("item").forGetter(BeeNestDestroyedTrigger.TriggerInstance::item),
               MinMaxBounds.Ints.CODEC.optionalFieldOf("num_bees_inside", MinMaxBounds.Ints.ANY).forGetter(BeeNestDestroyedTrigger.TriggerInstance::beesInside)
            )
            .apply(arg0_mb189a95b7f88bdef, BeeNestDestroyedTrigger.TriggerInstance::new)
      );

      public boolean matches(BlockState arg0_m9ee4c90f86f089c7, ItemStack arg1_m9ee4c90f86f089c7, int arg2_m9ee4c90f86f089c7) {
         if (this.block.isPresent() && !arg0_m9ee4c90f86f089c7.is(this.block.get())) {
            return false;
         } else {
            return this.item.isPresent() && !this.item.get().test(arg1_m9ee4c90f86f089c7) ? false : this.beesInside.matches(arg2_m9ee4c90f86f089c7);
         }
      }

      public static Criterion<BeeNestDestroyedTrigger.TriggerInstance> destroyedBeeNest(
         Block arg0_m6725f70707e41a2e, ItemPredicate.Builder arg1_m6725f70707e41a2e, MinMaxBounds.Ints arg2_m6725f70707e41a2e
      ) {
         return CriteriaTriggers.BEE_NEST_DESTROYED
            .createCriterion(
               new BeeNestDestroyedTrigger.TriggerInstance(
                  Optional.empty(),
                  Optional.of(arg0_m6725f70707e41a2e.builtInRegistryHolder()),
                  Optional.of(arg1_m6725f70707e41a2e.build()),
                  arg2_m6725f70707e41a2e
               )
            );
      }
   }
}

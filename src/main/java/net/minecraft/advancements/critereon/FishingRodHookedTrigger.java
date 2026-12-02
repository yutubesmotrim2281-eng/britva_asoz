package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class FishingRodHookedTrigger extends SimpleCriterionTrigger<FishingRodHookedTrigger.TriggerInstance> {
   @Override
   public Codec<FishingRodHookedTrigger.TriggerInstance> codec() {
      return FishingRodHookedTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer var1, ItemStack var2, FishingHook var3, Collection<ItemStack> var4) {
      LootContext var5 = EntityPredicate.createContext(var1, var3.getHookedIn() != null ? var3.getHookedIn() : var3);
      this.trigger(var1, var3x -> var3x.matches(var2, var5, var4));
   }

   public record TriggerInstance(
      Optional<ContextAwarePredicate> player, Optional<ItemPredicate> rod, Optional<ContextAwarePredicate> entity, Optional<ItemPredicate> item
   ) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<FishingRodHookedTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_m72fe1a8a2fd8dce2 -> arg0_m72fe1a8a2fd8dce2.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(FishingRodHookedTrigger.TriggerInstance::player),
               ItemPredicate.CODEC.optionalFieldOf("rod").forGetter(FishingRodHookedTrigger.TriggerInstance::rod),
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("entity").forGetter(FishingRodHookedTrigger.TriggerInstance::entity),
               ItemPredicate.CODEC.optionalFieldOf("item").forGetter(FishingRodHookedTrigger.TriggerInstance::item)
            )
            .apply(arg0_m72fe1a8a2fd8dce2, FishingRodHookedTrigger.TriggerInstance::new)
      );

      @Override
      public void validate(CriterionValidator arg0_mfbde4617e8d6e364) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(arg0_mfbde4617e8d6e364);
         arg0_mfbde4617e8d6e364.validateEntity(this.entity, ".entity");
      }

      public static Criterion<FishingRodHookedTrigger.TriggerInstance> fishedItem(
         Optional<ItemPredicate> arg0_m13c64131a48be057, Optional<EntityPredicate> arg1_m13c64131a48be057, Optional<ItemPredicate> arg2_m13c64131a48be057
      ) {
         return CriteriaTriggers.FISHING_ROD_HOOKED
            .createCriterion(
               new FishingRodHookedTrigger.TriggerInstance(
                  Optional.empty(), arg0_m13c64131a48be057, EntityPredicate.wrap(arg1_m13c64131a48be057), arg2_m13c64131a48be057
               )
            );
      }

      public boolean matches(ItemStack arg0_m714acdae4ada2529, LootContext arg1_m714acdae4ada2529, Collection<ItemStack> arg2_m714acdae4ada2529) {
         if (this.rod.isPresent() && !this.rod.get().test(arg0_m714acdae4ada2529)) {
            return false;
         }

         if (this.entity.isPresent() && !this.entity.get().matches(arg1_m714acdae4ada2529)) {
            return false;
         }

         if (this.item.isPresent()) {
            boolean local4_3_m714acdae4ada2529 = false;
            Entity local5_4_m714acdae4ada2529 = arg1_m714acdae4ada2529.getOptionalParameter(LootContextParams.THIS_ENTITY);
            if (local5_4_m714acdae4ada2529 instanceof ItemEntity local6_5_m714acdae4ada2529 && this.item.get().test(local6_5_m714acdae4ada2529.getItem())) {
               local4_3_m714acdae4ada2529 = true;
            }

            for (ItemStack local7_8_m714acdae4ada2529 : arg2_m714acdae4ada2529) {
               if (this.item.get().test(local7_8_m714acdae4ada2529)) {
                  local4_3_m714acdae4ada2529 = true;
                  break;
               }
            }

            if (!local4_3_m714acdae4ada2529) {
               return false;
            }
         }

         return true;
      }
   }
}

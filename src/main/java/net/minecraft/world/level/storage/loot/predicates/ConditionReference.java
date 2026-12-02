package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import org.slf4j.Logger;

public record ConditionReference(ResourceKey<LootItemCondition> name) implements LootItemCondition {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final MapCodec<ConditionReference> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m84e532a8bc6f8acb -> arg0_m84e532a8bc6f8acb.group(ResourceKey.codec(Registries.PREDICATE).fieldOf("name").forGetter(ConditionReference::name))
         .apply(arg0_m84e532a8bc6f8acb, ConditionReference::new)
   );

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.REFERENCE;
   }

   public static LootItemCondition.Builder conditionReference(ResourceKey<LootItemCondition> arg0_m2bcc4c5e20ba218d) {
      return () -> new ConditionReference(arg0_m2bcc4c5e20ba218d);
   }

   public boolean test(LootContext arg0_m2a81af7cf0775cc5) {
      LootItemCondition local2_1_m2a81af7cf0775cc5 = arg0_m2a81af7cf0775cc5.getResolver().get(this.name).map(Holder.Reference::value).orElse(null);
      if (local2_1_m2a81af7cf0775cc5 == null) {
         LOGGER.warn("Tried using unknown condition table called {}", this.name.location());
         return false;
      }

      LootContext.VisitedEntry<?> local3_3_m2a81af7cf0775cc5 = LootContext.createVisitedEntry(local2_1_m2a81af7cf0775cc5);
      if (arg0_m2a81af7cf0775cc5.pushVisitedElement(local3_3_m2a81af7cf0775cc5)) {
         boolean local4_5_m2a81af7cf0775cc5;
         try {
            local4_5_m2a81af7cf0775cc5 = local2_1_m2a81af7cf0775cc5.test(arg0_m2a81af7cf0775cc5);
         } finally {
            arg0_m2a81af7cf0775cc5.popVisitedElement(local3_3_m2a81af7cf0775cc5);
         }

         return local4_5_m2a81af7cf0775cc5;
      } else {
         LOGGER.warn("Detected infinite loop in loot tables");
         return false;
      }
   }

   @Override
   public void validate(ValidationContext arg0_mfdb8d24461d86ff4) {
      if (!arg0_mfdb8d24461d86ff4.allowsReferences()) {
         arg0_mfdb8d24461d86ff4.reportProblem("Uses reference to " + this.name.location() + ", but references are not allowed");
      } else if (arg0_mfdb8d24461d86ff4.hasVisitedElement(this.name)) {
         arg0_mfdb8d24461d86ff4.reportProblem("Condition " + this.name.location() + " is recursively called");
      } else {
         LootItemCondition.super.validate(arg0_mfdb8d24461d86ff4);
         arg0_mfdb8d24461d86ff4.resolver()
            .get(this.name)
            .ifPresentOrElse(
               arg1_mdf235eca85738827 -> arg1_mdf235eca85738827.value()
                  .validate(arg0_mfdb8d24461d86ff4.enterElement(".{" + this.name.location() + "}", this.name)),
               () -> arg0_mfdb8d24461d86ff4.reportProblem("Unknown condition table called " + this.name.location())
            );
      }
   }
}

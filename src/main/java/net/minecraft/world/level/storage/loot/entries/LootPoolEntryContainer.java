package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products.P1;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class LootPoolEntryContainer implements ComposableEntryContainer {
   protected final List<LootItemCondition> conditions;
   private final Predicate<LootContext> compositeCondition;

   public abstract LootPoolEntryType getType();

   public void validate(ValidationContext arg0_m65fa7ed94cea14e8) {
      for (int local2_1_m65fa7ed94cea14e8 = 0; local2_1_m65fa7ed94cea14e8 < this.conditions.size(); local2_1_m65fa7ed94cea14e8++) {
         this.conditions.get(local2_1_m65fa7ed94cea14e8).validate(arg0_m65fa7ed94cea14e8.forChild(".condition[" + local2_1_m65fa7ed94cea14e8 + "]"));
      }
   }

   protected LootPoolEntryContainer(List<LootItemCondition> arg0_m26d6b8a552648eda) {
      this.conditions = arg0_m26d6b8a552648eda;
      this.compositeCondition = Util.allOf(arg0_m26d6b8a552648eda);
   }

   protected static <T extends LootPoolEntryContainer> P1<Mu<T>, List<LootItemCondition>> commonFields(Instance<T> arg0_m583d02cf63170adc) {
      return arg0_m583d02cf63170adc.group(
         LootItemCondition.DIRECT_CODEC
            .listOf()
            .optionalFieldOf("conditions", List.of())
            .forGetter(arg0_mdf10271854712eee -> arg0_mdf10271854712eee.conditions)
      );
   }

   protected final boolean canRun(LootContext arg0_m9d8a988dcff6cc93) {
      return this.compositeCondition.test(arg0_m9d8a988dcff6cc93);
   }

   public abstract static class Builder<T extends LootPoolEntryContainer.Builder<T>> implements ConditionUserBuilder<T> {
      private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();

      protected abstract T getThis();

      public T when(LootItemCondition.Builder var1) {
         this.conditions.add(var1.build());
         return this.getThis();
      }

      protected List<LootItemCondition> getConditions() {
         return this.conditions.build();
      }

      public final T unwrap() {
         return this.getThis();
      }

      public EntryGroup.Builder append(LootPoolEntryContainer.Builder<?> var1) {
         return new EntryGroup.Builder(this, var1);
      }

      public AlternativesEntry.Builder otherwise(LootPoolEntryContainer.Builder<?> var1) {
         return new AlternativesEntry.Builder(this, var1);
      }

      public abstract LootPoolEntryContainer build();

      public SequentialEntry.Builder then(LootPoolEntryContainer.Builder<?> var1) {
         return new SequentialEntry.Builder(this, var1);
      }
   }
}

package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class AlternativesEntry extends CompositeEntryBase {
   public static final MapCodec<AlternativesEntry> CODEC = createCodec(AlternativesEntry::new);

   public static AlternativesEntry.Builder alternatives(LootPoolEntryContainer.Builder<?>... arg0_m6f11408093633fa3) {
      return new AlternativesEntry.Builder(arg0_m6f11408093633fa3);
   }

   public static <E> AlternativesEntry.Builder alternatives(
      Collection<E> arg0_m6c7066efd73cc133, Function<E, LootPoolEntryContainer.Builder<?>> arg1_m6c7066efd73cc133
   ) {
      return new AlternativesEntry.Builder(arg0_m6c7066efd73cc133.stream().map(arg1_m6c7066efd73cc133::apply).toArray(LootPoolEntryContainer.Builder[]::new));
   }

   AlternativesEntry(List<LootPoolEntryContainer> arg0_m305be75b586ad1e0, List<LootItemCondition> arg1_m305be75b586ad1e0) {
      super(arg0_m305be75b586ad1e0, arg1_m305be75b586ad1e0);
   }

   @Override
   protected ComposableEntryContainer compose(List<? extends ComposableEntryContainer> arg0_me0d2ffca37135aec) {
      return switch (arg0_me0d2ffca37135aec.size()) {
         case 0 -> ALWAYS_FALSE;
         case 1 -> (ComposableEntryContainer)arg0_me0d2ffca37135aec.get(0);
         case 2 -> arg0_me0d2ffca37135aec.get(0).or(arg0_me0d2ffca37135aec.get(1));
         default -> (arg1_mc686bedba7f28c96, arg2_mc686bedba7f28c96) -> {
            for (ComposableEntryContainer local4_2_mc686bedba7f28c96 : arg0_me0d2ffca37135aec) {
               if (local4_2_mc686bedba7f28c96.expand(arg1_mc686bedba7f28c96, arg2_mc686bedba7f28c96)) {
                  return true;
               }
            }

            return false;
         };
      };
   }

   @Override
   public void validate(ValidationContext arg0_mfc690a5c4d9f9977) {
      super.validate(arg0_mfc690a5c4d9f9977);

      for (int local2_1_mfc690a5c4d9f9977 = 0; local2_1_mfc690a5c4d9f9977 < this.children.size() - 1; local2_1_mfc690a5c4d9f9977++) {
         if (this.children.get(local2_1_mfc690a5c4d9f9977).conditions.isEmpty()) {
            arg0_mfc690a5c4d9f9977.reportProblem("Unreachable entry!");
         }
      }
   }

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.ALTERNATIVES;
   }

   public static class Builder extends LootPoolEntryContainer.Builder<AlternativesEntry.Builder> {
      private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();

      public Builder(LootPoolEntryContainer.Builder<?>... var1) {
         for (net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder<?> var5 : var1) {
            this.entries.add(var5.build());
         }
      }

      @Override
      public LootPoolEntryContainer build() {
         return new AlternativesEntry(this.entries.build(), this.getConditions());
      }

      @Override
      public AlternativesEntry.Builder otherwise(LootPoolEntryContainer.Builder<?> var1) {
         this.entries.add(var1.build());
         return this;
      }

      protected AlternativesEntry.Builder getThis() {
         return this;
      }
   }
}

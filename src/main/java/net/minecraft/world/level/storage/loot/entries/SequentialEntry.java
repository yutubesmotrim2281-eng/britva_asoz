package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SequentialEntry extends CompositeEntryBase {
   public static final MapCodec<SequentialEntry> CODEC = createCodec(SequentialEntry::new);

   @Override
   public LootPoolEntryType getType() {
      return LootPoolEntries.SEQUENCE;
   }

   public static SequentialEntry.Builder sequential(LootPoolEntryContainer.Builder<?>... var0) {
      return new SequentialEntry.Builder(var0);
   }

   @Override
   protected ComposableEntryContainer compose(List<? extends ComposableEntryContainer> var1) {
      return switch (var1.size()) {
         case 0 -> ALWAYS_TRUE;
         case 1 -> (ComposableEntryContainer)var1.get(0);
         case 2 -> ((ComposableEntryContainer)var1.get(0)).and((ComposableEntryContainer)var1.get(1));
         default -> (var1x, var2) -> {
            for (ComposableEntryContainer var4 : var1) {
               if (!var4.expand(var1x, var2)) {
                  return false;
               }
            }

            return true;
         };
      };
   }

   SequentialEntry(List<LootPoolEntryContainer> var1, List<LootItemCondition> var2) {
      super(var1, var2);
   }

   public static class Builder extends LootPoolEntryContainer.Builder<SequentialEntry.Builder> {
      private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();

      @Override
      public SequentialEntry.Builder then(LootPoolEntryContainer.Builder<?> var1) {
         this.entries.add(var1.build());
         return this;
      }

      @Override
      public LootPoolEntryContainer build() {
         return new SequentialEntry(this.entries.build(), this.getConditions());
      }

      public Builder(LootPoolEntryContainer.Builder<?>... var1) {
         for (net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer.Builder<?> var5 : var1) {
            this.entries.add(var5.build());
         }
      }

      protected SequentialEntry.Builder getThis() {
         return this;
      }
   }
}

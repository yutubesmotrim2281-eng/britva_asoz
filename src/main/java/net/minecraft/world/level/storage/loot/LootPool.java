package net.minecraft.world.level.storage.loot;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import org.apache.commons.lang3.mutable.MutableInt;

public class LootPool {
   public static final Codec<LootPool> CODEC = RecordCodecBuilder.create(
      arg0_m9704f20cb790ced9 -> arg0_m9704f20cb790ced9.group(
            LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(arg0_m6c161c227df27807 -> arg0_m6c161c227df27807.entries),
            LootItemCondition.DIRECT_CODEC
               .listOf()
               .optionalFieldOf("conditions", List.of())
               .forGetter(arg0_me7286f697af25cf2 -> arg0_me7286f697af25cf2.conditions),
            LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(arg0_ma2dff6b3cf313c9a -> arg0_ma2dff6b3cf313c9a.functions),
            NumberProviders.CODEC.fieldOf("rolls").forGetter(arg0_m67626b1183483677 -> arg0_m67626b1183483677.rolls),
            NumberProviders.CODEC
               .fieldOf("bonus_rolls")
               .orElse(ConstantValue.exactly(0.0F))
               .forGetter(arg0_m9ca1a2ed700f0422 -> arg0_m9ca1a2ed700f0422.bonusRolls)
         )
         .apply(arg0_m9704f20cb790ced9, LootPool::new)
   );
   private final List<LootPoolEntryContainer> entries;
   private final List<LootItemCondition> conditions;
   private final Predicate<LootContext> compositeCondition;
   private final List<LootItemFunction> functions;
   private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
   private final NumberProvider rolls;
   private final NumberProvider bonusRolls;

   public void addRandomItems(Consumer<ItemStack> arg0_m2fb48fd85d9faed2, LootContext arg1_m2fb48fd85d9faed2) {
      if (this.compositeCondition.test(arg1_m2fb48fd85d9faed2)) {
         Consumer<ItemStack> local3_1_m2fb48fd85d9faed2 = LootItemFunction.decorate(this.compositeFunction, arg0_m2fb48fd85d9faed2, arg1_m2fb48fd85d9faed2);
         int local4_2_m2fb48fd85d9faed2 = this.rolls.getInt(arg1_m2fb48fd85d9faed2)
            + Mth.floor(this.bonusRolls.getFloat(arg1_m2fb48fd85d9faed2) * arg1_m2fb48fd85d9faed2.getLuck());

         for (int local5_3_m2fb48fd85d9faed2 = 0; local5_3_m2fb48fd85d9faed2 < local4_2_m2fb48fd85d9faed2; local5_3_m2fb48fd85d9faed2++) {
            this.addRandomItem(local3_1_m2fb48fd85d9faed2, arg1_m2fb48fd85d9faed2);
         }
      }
   }

   public void validate(ValidationContext arg0_m0aaa40ae0fdedfb3) {
      for (int local2_1_m0aaa40ae0fdedfb3 = 0; local2_1_m0aaa40ae0fdedfb3 < this.conditions.size(); local2_1_m0aaa40ae0fdedfb3++) {
         this.conditions.get(local2_1_m0aaa40ae0fdedfb3).validate(arg0_m0aaa40ae0fdedfb3.forChild(".condition[" + local2_1_m0aaa40ae0fdedfb3 + "]"));
      }

      for (int local2_3_m0aaa40ae0fdedfb3 = 0; local2_3_m0aaa40ae0fdedfb3 < this.functions.size(); local2_3_m0aaa40ae0fdedfb3++) {
         this.functions.get(local2_3_m0aaa40ae0fdedfb3).validate(arg0_m0aaa40ae0fdedfb3.forChild(".functions[" + local2_3_m0aaa40ae0fdedfb3 + "]"));
      }

      for (int local2_5_m0aaa40ae0fdedfb3 = 0; local2_5_m0aaa40ae0fdedfb3 < this.entries.size(); local2_5_m0aaa40ae0fdedfb3++) {
         this.entries.get(local2_5_m0aaa40ae0fdedfb3).validate(arg0_m0aaa40ae0fdedfb3.forChild(".entries[" + local2_5_m0aaa40ae0fdedfb3 + "]"));
      }

      this.rolls.validate(arg0_m0aaa40ae0fdedfb3.forChild(".rolls"));
      this.bonusRolls.validate(arg0_m0aaa40ae0fdedfb3.forChild(".bonusRolls"));
   }

   public static LootPool.Builder lootPool() {
      return new LootPool.Builder();
   }

   LootPool(
      List<LootPoolEntryContainer> arg0_m136ab7e02de66d11,
      List<LootItemCondition> arg1_m136ab7e02de66d11,
      List<LootItemFunction> arg2_m136ab7e02de66d11,
      NumberProvider arg3_m136ab7e02de66d11,
      NumberProvider arg4_m136ab7e02de66d11
   ) {
      this.entries = arg0_m136ab7e02de66d11;
      this.conditions = arg1_m136ab7e02de66d11;
      this.compositeCondition = Util.allOf(arg1_m136ab7e02de66d11);
      this.functions = arg2_m136ab7e02de66d11;
      this.compositeFunction = LootItemFunctions.compose(arg2_m136ab7e02de66d11);
      this.rolls = arg3_m136ab7e02de66d11;
      this.bonusRolls = arg4_m136ab7e02de66d11;
   }

   private void addRandomItem(Consumer<ItemStack> arg0_m7de087781d51e47f, LootContext arg1_m7de087781d51e47f) {
      RandomSource local3_1_m7de087781d51e47f = arg1_m7de087781d51e47f.getRandom();
      List<LootPoolEntry> local4_2_m7de087781d51e47f = Lists.newArrayList();
      MutableInt local5_3_m7de087781d51e47f = new MutableInt();

      for (LootPoolEntryContainer local7_5_m7de087781d51e47f : this.entries) {
         local7_5_m7de087781d51e47f.expand(arg1_m7de087781d51e47f, arg3_m4f41499a1d25e0e6 -> {
            int local4_1_m4f41499a1d25e0e6 = arg3_m4f41499a1d25e0e6.getWeight(arg1_m7de087781d51e47f.getLuck());
            if (local4_1_m4f41499a1d25e0e6 > 0) {
               local4_2_m7de087781d51e47f.add(arg3_m4f41499a1d25e0e6);
               local5_3_m7de087781d51e47f.add(local4_1_m4f41499a1d25e0e6);
            }
         });
      }

      int local6_8_m7de087781d51e47f = local4_2_m7de087781d51e47f.size();
      if (local5_3_m7de087781d51e47f.intValue() != 0 && local6_8_m7de087781d51e47f != 0) {
         if (local6_8_m7de087781d51e47f == 1) {
            local4_2_m7de087781d51e47f.get(0).createItemStack(arg0_m7de087781d51e47f, arg1_m7de087781d51e47f);
         } else {
            int local7_10_m7de087781d51e47f = local3_1_m7de087781d51e47f.nextInt(local5_3_m7de087781d51e47f.intValue());

            for (LootPoolEntry local9_12_m7de087781d51e47f : local4_2_m7de087781d51e47f) {
               local7_10_m7de087781d51e47f -= local9_12_m7de087781d51e47f.getWeight(arg1_m7de087781d51e47f.getLuck());
               if (local7_10_m7de087781d51e47f < 0) {
                  local9_12_m7de087781d51e47f.createItemStack(arg0_m7de087781d51e47f, arg1_m7de087781d51e47f);
                  return;
               }
            }
         }
      }
   }

   public static class Builder implements FunctionUserBuilder<LootPool.Builder>, ConditionUserBuilder<LootPool.Builder> {
      private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();
      private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();
      private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();
      private NumberProvider rolls = ConstantValue.exactly(1.0F);
      private NumberProvider bonusRolls = ConstantValue.exactly(0.0F);

      public LootPool build() {
         return new LootPool(this.entries.build(), this.conditions.build(), this.functions.build(), this.rolls, this.bonusRolls);
      }

      public LootPool.Builder setBonusRolls(NumberProvider var1) {
         this.bonusRolls = var1;
         return this;
      }

      public LootPool.Builder when(LootItemCondition.Builder var1) {
         this.conditions.add(var1.build());
         return this;
      }

      public LootPool.Builder setRolls(NumberProvider var1) {
         this.rolls = var1;
         return this;
      }

      public LootPool.Builder apply(LootItemFunction.Builder var1) {
         this.functions.add(var1.build());
         return this;
      }

      public LootPool.Builder unwrap() {
         return this;
      }

      public LootPool.Builder add(LootPoolEntryContainer.Builder<?> var1) {
         this.entries.add(var1.build());
         return this;
      }
   }
}

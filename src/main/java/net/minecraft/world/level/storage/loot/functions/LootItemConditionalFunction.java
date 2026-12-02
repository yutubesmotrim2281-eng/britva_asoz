package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products.P1;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class LootItemConditionalFunction implements LootItemFunction {
   protected final List<LootItemCondition> predicates;
   private final Predicate<LootContext> compositePredicates;

   protected abstract ItemStack run(ItemStack var1, LootContext var2);

   @Override
   public abstract LootItemFunctionType<? extends LootItemConditionalFunction> getType();

   protected LootItemConditionalFunction(List<LootItemCondition> arg0_me05dd26cc1533e8c) {
      this.predicates = arg0_me05dd26cc1533e8c;
      this.compositePredicates = Util.allOf(arg0_me05dd26cc1533e8c);
   }

   protected static <T extends LootItemConditionalFunction> P1<Mu<T>, List<LootItemCondition>> commonFields(Instance<T> arg0_m707121a74a6c4f97) {
      return arg0_m707121a74a6c4f97.group(
         LootItemCondition.DIRECT_CODEC
            .listOf()
            .optionalFieldOf("conditions", List.of())
            .forGetter(arg0_m12d58fa1d1f24137 -> arg0_m12d58fa1d1f24137.predicates)
      );
   }

   protected static LootItemConditionalFunction.Builder<?> simpleBuilder(Function<List<LootItemCondition>, LootItemFunction> arg0_m462abc2d7e596b3d) {
      return new LootItemConditionalFunction.DummyBuilder(arg0_m462abc2d7e596b3d);
   }

   @Override
   public void validate(ValidationContext arg0_m00789d2c1e1c734a) {
      LootItemFunction.super.validate(arg0_m00789d2c1e1c734a);

      for (int local2_1_m00789d2c1e1c734a = 0; local2_1_m00789d2c1e1c734a < this.predicates.size(); local2_1_m00789d2c1e1c734a++) {
         this.predicates.get(local2_1_m00789d2c1e1c734a).validate(arg0_m00789d2c1e1c734a.forChild(".conditions[" + local2_1_m00789d2c1e1c734a + "]"));
      }
   }

   public final ItemStack apply(ItemStack arg0_mc659f58b69b314a1, LootContext arg1_mc659f58b69b314a1) {
      return this.compositePredicates.test(arg1_mc659f58b69b314a1) ? this.run(arg0_mc659f58b69b314a1, arg1_mc659f58b69b314a1) : arg0_mc659f58b69b314a1;
   }

   public abstract static class Builder<T extends LootItemConditionalFunction.Builder<T>> implements ConditionUserBuilder<T>, LootItemFunction.Builder {
      private final ImmutableList.Builder<LootItemCondition> conditions = ImmutableList.builder();

      protected abstract T getThis();

      protected List<LootItemCondition> getConditions() {
         return this.conditions.build();
      }

      public final T unwrap() {
         return this.getThis();
      }

      public T when(LootItemCondition.Builder var1) {
         this.conditions.add(var1.build());
         return this.getThis();
      }
   }

   static final class DummyBuilder extends LootItemConditionalFunction.Builder<LootItemConditionalFunction.DummyBuilder> {
      private final Function<List<LootItemCondition>, LootItemFunction> constructor;

      public DummyBuilder(Function<List<LootItemCondition>, LootItemFunction> var1) {
         this.constructor = var1;
      }

      protected LootItemConditionalFunction.DummyBuilder getThis() {
         return this;
      }

      @Override
      public LootItemFunction build() {
         return this.constructor.apply(this.getConditions());
      }
   }
}

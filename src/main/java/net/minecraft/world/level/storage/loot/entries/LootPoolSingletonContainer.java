package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.Products.P4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class LootPoolSingletonContainer extends LootPoolEntryContainer {
   public static final int DEFAULT_WEIGHT = 1;
   public static final int DEFAULT_QUALITY = 0;
   protected final int weight;
   protected final int quality;
   protected final List<LootItemFunction> functions;
   final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
   private final LootPoolEntry entry = new LootPoolSingletonContainer.EntryBase() {
      @Override
      public void createItemStack(Consumer<ItemStack> var1, LootContext var2) {
         LootPoolSingletonContainer.this.createItemStack(LootItemFunction.decorate(LootPoolSingletonContainer.this.compositeFunction, var1, var2), var2);
      }
   };

   public static LootPoolSingletonContainer.Builder<?> simpleBuilder(LootPoolSingletonContainer.EntryConstructor arg0_m4e22babdf2878b10) {
      return new LootPoolSingletonContainer.DummyBuilder(arg0_m4e22babdf2878b10);
   }

   @Override
   public boolean expand(LootContext arg0_m295f0a17b6a04a1a, Consumer<LootPoolEntry> arg1_m295f0a17b6a04a1a) {
      if (this.canRun(arg0_m295f0a17b6a04a1a)) {
         arg1_m295f0a17b6a04a1a.accept(this.entry);
         return true;
      } else {
         return false;
      }
   }

   protected LootPoolSingletonContainer(
      int arg0_m844d480315c48c9a, int arg1_m844d480315c48c9a, List<LootItemCondition> arg2_m844d480315c48c9a, List<LootItemFunction> arg3_m844d480315c48c9a
   ) {
      super(arg2_m844d480315c48c9a);
      this.weight = arg0_m844d480315c48c9a;
      this.quality = arg1_m844d480315c48c9a;
      this.functions = arg3_m844d480315c48c9a;
      this.compositeFunction = LootItemFunctions.compose(arg3_m844d480315c48c9a);
   }

   protected abstract void createItemStack(Consumer<ItemStack> var1, LootContext var2);

   protected static <T extends LootPoolSingletonContainer> P4<Mu<T>, Integer, Integer, List<LootItemCondition>, List<LootItemFunction>> singletonFields(
      Instance<T> arg0_m6625cef02a94cb3f
   ) {
      return arg0_m6625cef02a94cb3f.group(
            Codec.INT.optionalFieldOf("weight", 1).forGetter(arg0_me9964a3ec6f35cc5 -> arg0_me9964a3ec6f35cc5.weight),
            Codec.INT.optionalFieldOf("quality", 0).forGetter(arg0_m77e194e68ab5ada1 -> arg0_m77e194e68ab5ada1.quality)
         )
         .and(commonFields(arg0_m6625cef02a94cb3f).t1())
         .and(
            LootItemFunctions.ROOT_CODEC.listOf().optionalFieldOf("functions", List.of()).forGetter(arg0_mcb40758134c790c1 -> arg0_mcb40758134c790c1.functions)
         );
   }

   @Override
   public void validate(ValidationContext arg0_m8c05857b6555ab01) {
      super.validate(arg0_m8c05857b6555ab01);

      for (int local2_1_m8c05857b6555ab01 = 0; local2_1_m8c05857b6555ab01 < this.functions.size(); local2_1_m8c05857b6555ab01++) {
         this.functions.get(local2_1_m8c05857b6555ab01).validate(arg0_m8c05857b6555ab01.forChild(".functions[" + local2_1_m8c05857b6555ab01 + "]"));
      }
   }

   public abstract static class Builder<T extends LootPoolSingletonContainer.Builder<T>>
      extends LootPoolEntryContainer.Builder<T>
      implements FunctionUserBuilder<T> {
      protected int weight = 1;
      protected int quality = 0;
      private final ImmutableList.Builder<LootItemFunction> functions = ImmutableList.builder();

      public T setQuality(int arg0_m6b5f87564f954f9d) {
         this.quality = arg0_m6b5f87564f954f9d;
         return this.getThis();
      }

      protected List<LootItemFunction> getFunctions() {
         return this.functions.build();
      }

      public T setWeight(int arg0_mba292dcad6a86021) {
         this.weight = arg0_mba292dcad6a86021;
         return this.getThis();
      }

      public T apply(LootItemFunction.Builder arg0_mcde17c471d460797) {
         this.functions.add(arg0_mcde17c471d460797.build());
         return this.getThis();
      }
   }

   static class DummyBuilder extends LootPoolSingletonContainer.Builder<LootPoolSingletonContainer.DummyBuilder> {
      private final LootPoolSingletonContainer.EntryConstructor constructor;

      protected LootPoolSingletonContainer.DummyBuilder getThis() {
         return this;
      }

      @Override
      public LootPoolEntryContainer build() {
         return this.constructor.build(this.weight, this.quality, this.getConditions(), this.getFunctions());
      }

      public DummyBuilder(LootPoolSingletonContainer.EntryConstructor var1) {
         this.constructor = var1;
      }
   }

   protected abstract class EntryBase implements LootPoolEntry {
      @Override
      public int getWeight(float arg0_m6938c2a83d32bdec) {
         return Math.max(Mth.floor(LootPoolSingletonContainer.this.weight + LootPoolSingletonContainer.this.quality * arg0_m6938c2a83d32bdec), 0);
      }
   }

   @FunctionalInterface
   protected interface EntryConstructor {
      LootPoolSingletonContainer build(int var1, int var2, List<LootItemCondition> var3, List<LootItemFunction> var4);
   }
}

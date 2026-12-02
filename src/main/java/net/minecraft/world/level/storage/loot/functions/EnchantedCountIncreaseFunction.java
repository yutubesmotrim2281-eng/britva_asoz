package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class EnchantedCountIncreaseFunction extends LootItemConditionalFunction {
   public static final int NO_LIMIT = 0;
   public static final MapCodec<EnchantedCountIncreaseFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m77642333a932f06b -> commonFields(arg0_m77642333a932f06b)
         .and(
            arg0_m77642333a932f06b.group(
               Enchantment.CODEC.fieldOf("enchantment").forGetter(arg0_m3987c3b236d6927b -> arg0_m3987c3b236d6927b.enchantment),
               NumberProviders.CODEC.fieldOf("count").forGetter(arg0_m9987bbac71a7514b -> arg0_m9987bbac71a7514b.value),
               Codec.INT.optionalFieldOf("limit", 0).forGetter(arg0_me68d80b9fcc3ac61 -> arg0_me68d80b9fcc3ac61.limit)
            )
         )
         .apply(arg0_m77642333a932f06b, EnchantedCountIncreaseFunction::new)
   );
   private final Holder<Enchantment> enchantment;
   private final NumberProvider value;
   private final int limit;

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Sets.union(ImmutableSet.of(LootContextParams.ATTACKING_ENTITY), this.value.getReferencedContextParams());
   }

   @Override
   public ItemStack run(ItemStack arg0_me0edb507f7d8d3d8, LootContext arg1_me0edb507f7d8d3d8) {
      Entity local3_1_me0edb507f7d8d3d8 = arg1_me0edb507f7d8d3d8.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
      if (local3_1_me0edb507f7d8d3d8 instanceof LivingEntity local4_2_me0edb507f7d8d3d8) {
         int local5_3_me0edb507f7d8d3d8 = EnchantmentHelper.getEnchantmentLevel(this.enchantment, local4_2_me0edb507f7d8d3d8);
         if (local5_3_me0edb507f7d8d3d8 == 0) {
            return arg0_me0edb507f7d8d3d8;
         }

         float local6_5_me0edb507f7d8d3d8 = local5_3_me0edb507f7d8d3d8 * this.value.getFloat(arg1_me0edb507f7d8d3d8);
         arg0_me0edb507f7d8d3d8.grow(Math.round(local6_5_me0edb507f7d8d3d8));
         if (this.hasLimit()) {
            arg0_me0edb507f7d8d3d8.limitSize(this.limit);
         }
      }

      return arg0_me0edb507f7d8d3d8;
   }

   @Override
   public LootItemFunctionType<EnchantedCountIncreaseFunction> getType() {
      return LootItemFunctions.ENCHANTED_COUNT_INCREASE;
   }

   EnchantedCountIncreaseFunction(
      List<LootItemCondition> arg0_m753a744567dfbd6d,
      Holder<Enchantment> arg1_m753a744567dfbd6d,
      NumberProvider arg2_m753a744567dfbd6d,
      int arg3_m753a744567dfbd6d
   ) {
      super(arg0_m753a744567dfbd6d);
      this.enchantment = arg1_m753a744567dfbd6d;
      this.value = arg2_m753a744567dfbd6d;
      this.limit = arg3_m753a744567dfbd6d;
   }

   public static EnchantedCountIncreaseFunction.Builder lootingMultiplier(HolderLookup.Provider arg0_ma42e28db00a051b7, NumberProvider arg1_ma42e28db00a051b7) {
      HolderLookup.RegistryLookup<Enchantment> local2_1_ma42e28db00a051b7 = arg0_ma42e28db00a051b7.lookupOrThrow(Registries.ENCHANTMENT);
      return new EnchantedCountIncreaseFunction.Builder(local2_1_ma42e28db00a051b7.getOrThrow(Enchantments.LOOTING), arg1_ma42e28db00a051b7);
   }

   private boolean hasLimit() {
      return this.limit > 0;
   }

   public static class Builder extends LootItemConditionalFunction.Builder<EnchantedCountIncreaseFunction.Builder> {
      private final Holder<Enchantment> enchantment;
      private final NumberProvider count;
      private int limit = 0;

      public EnchantedCountIncreaseFunction.Builder setLimit(int arg0_m0a0da3184cfc7aa3) {
         this.limit = arg0_m0a0da3184cfc7aa3;
         return this;
      }

      public Builder(Holder<Enchantment> arg0_m837f4e100c6e8943, NumberProvider arg1_m837f4e100c6e8943) {
         this.enchantment = arg0_m837f4e100c6e8943;
         this.count = arg1_m837f4e100c6e8943;
      }

      @Override
      public LootItemFunction build() {
         return new EnchantedCountIncreaseFunction(this.getConditions(), this.enchantment, this.count, this.limit);
      }

      protected EnchantedCountIncreaseFunction.Builder getThis() {
         return this;
      }
   }
}

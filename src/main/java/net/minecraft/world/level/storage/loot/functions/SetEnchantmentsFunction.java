package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetEnchantmentsFunction extends LootItemConditionalFunction {
   public static final MapCodec<SetEnchantmentsFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7dc45d1f49bc7120 -> commonFields(arg0_m7dc45d1f49bc7120)
         .and(
            arg0_m7dc45d1f49bc7120.group(
               Codec.unboundedMap(Enchantment.CODEC, NumberProviders.CODEC)
                  .optionalFieldOf("enchantments", Map.of())
                  .forGetter(arg0_m28618e5ac11d828b -> arg0_m28618e5ac11d828b.enchantments),
               Codec.BOOL.fieldOf("add").orElse(false).forGetter(arg0_m9fe236417ea52e14 -> arg0_m9fe236417ea52e14.add)
            )
         )
         .apply(arg0_m7dc45d1f49bc7120, SetEnchantmentsFunction::new)
   );
   private final Map<Holder<Enchantment>, NumberProvider> enchantments;
   private final boolean add;

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.enchantments
         .values()
         .stream()
         .flatMap(arg0_mc133f56802b7d66a -> arg0_mc133f56802b7d66a.getReferencedContextParams().stream())
         .collect(ImmutableSet.toImmutableSet());
   }

   @Override
   public ItemStack run(ItemStack arg0_m260e3b34a2742f4c, LootContext arg1_m260e3b34a2742f4c) {
      if (arg0_m260e3b34a2742f4c.is(Items.BOOK)) {
         arg0_m260e3b34a2742f4c = arg0_m260e3b34a2742f4c.transmuteCopy(Items.ENCHANTED_BOOK);
      }

      EnchantmentHelper.updateEnchantments(
         arg0_m260e3b34a2742f4c,
         arg1_mf9daa5f095ea252b -> {
            if (this.add) {
               this.enchantments
                  .forEach(
                     (arg2_m7175243070e36a10, arg3_m7175243070e36a10) -> arg1_mf9daa5f095ea252b.set(
                        (Holder<Enchantment>)arg2_m7175243070e36a10,
                        Mth.clamp(
                           arg1_mf9daa5f095ea252b.getLevel((Holder<Enchantment>)arg2_m7175243070e36a10) + arg3_m7175243070e36a10.getInt(arg1_m260e3b34a2742f4c),
                           0,
                           255
                        )
                     )
                  );
            } else {
               this.enchantments
                  .forEach(
                     (arg2_m09581811f2dab8a7, arg3_m09581811f2dab8a7) -> arg1_mf9daa5f095ea252b.set(
                        (Holder<Enchantment>)arg2_m09581811f2dab8a7, Mth.clamp(arg3_m09581811f2dab8a7.getInt(arg1_m260e3b34a2742f4c), 0, 255)
                     )
                  );
            }
         }
      );
      return arg0_m260e3b34a2742f4c;
   }

   SetEnchantmentsFunction(
      List<LootItemCondition> arg0_m44ba8864018731af, Map<Holder<Enchantment>, NumberProvider> arg1_m44ba8864018731af, boolean arg2_m44ba8864018731af
   ) {
      super(arg0_m44ba8864018731af);
      this.enchantments = Map.copyOf(arg1_m44ba8864018731af);
      this.add = arg2_m44ba8864018731af;
   }

   @Override
   public LootItemFunctionType<SetEnchantmentsFunction> getType() {
      return LootItemFunctions.SET_ENCHANTMENTS;
   }

   public static class Builder extends LootItemConditionalFunction.Builder<SetEnchantmentsFunction.Builder> {
      private final ImmutableMap.Builder<Holder<Enchantment>, NumberProvider> enchantments = ImmutableMap.builder();
      private final boolean add;

      public Builder() {
         this(false);
      }

      public Builder(boolean arg0_mce7f7e841c4610e8) {
         this.add = arg0_mce7f7e841c4610e8;
      }

      protected SetEnchantmentsFunction.Builder getThis() {
         return this;
      }

      public SetEnchantmentsFunction.Builder withEnchantment(Holder<Enchantment> arg0_mc0aa0eba5ce2e8c9, NumberProvider arg1_mc0aa0eba5ce2e8c9) {
         this.enchantments.put(arg0_mc0aa0eba5ce2e8c9, arg1_mc0aa0eba5ce2e8c9);
         return this;
      }

      @Override
      public LootItemFunction build() {
         return new SetEnchantmentsFunction(this.getConditions(), this.enchantments.build(), this.add);
      }
   }
}

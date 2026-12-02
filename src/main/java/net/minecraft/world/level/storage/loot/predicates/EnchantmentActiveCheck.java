package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record EnchantmentActiveCheck(boolean active) implements LootItemCondition {
   public static final MapCodec<EnchantmentActiveCheck> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m049f7653e389b473 -> arg0_m049f7653e389b473.group(Codec.BOOL.fieldOf("active").forGetter(EnchantmentActiveCheck::active))
         .apply(arg0_m049f7653e389b473, EnchantmentActiveCheck::new)
   );

   public boolean test(LootContext arg0_m6d3a6adadfc4a224) {
      return arg0_m6d3a6adadfc4a224.getParameter(LootContextParams.ENCHANTMENT_ACTIVE) == this.active;
   }

   public static LootItemCondition.Builder enchantmentInactiveCheck() {
      return () -> new EnchantmentActiveCheck(false);
   }

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.ENCHANTMENT_ACTIVE_CHECK;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.ENCHANTMENT_ACTIVE);
   }

   public static LootItemCondition.Builder enchantmentActiveCheck() {
      return () -> new EnchantmentActiveCheck(true);
   }
}

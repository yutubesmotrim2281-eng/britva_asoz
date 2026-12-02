package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record LootItemRandomChanceWithEnchantedBonusCondition(float unenchantedChance, LevelBasedValue enchantedChance, Holder<Enchantment> enchantment)
   implements LootItemCondition {
   public static final MapCodec<LootItemRandomChanceWithEnchantedBonusCondition> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf2f362e2e848044f -> arg0_mf2f362e2e848044f.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("unenchanted_chance").forGetter(LootItemRandomChanceWithEnchantedBonusCondition::unenchantedChance),
            LevelBasedValue.CODEC.fieldOf("enchanted_chance").forGetter(LootItemRandomChanceWithEnchantedBonusCondition::enchantedChance),
            Enchantment.CODEC.fieldOf("enchantment").forGetter(LootItemRandomChanceWithEnchantedBonusCondition::enchantment)
         )
         .apply(arg0_mf2f362e2e848044f, LootItemRandomChanceWithEnchantedBonusCondition::new)
   );

   public static LootItemCondition.Builder randomChanceAndLootingBoost(
      HolderLookup.Provider arg0_m17dd1facb9e78946, float arg1_m17dd1facb9e78946, float arg2_m17dd1facb9e78946
   ) {
      HolderLookup.RegistryLookup<Enchantment> local3_1_m17dd1facb9e78946 = arg0_m17dd1facb9e78946.lookupOrThrow(Registries.ENCHANTMENT);
      return () -> new LootItemRandomChanceWithEnchantedBonusCondition(
         arg1_m17dd1facb9e78946,
         new LevelBasedValue.Linear(arg1_m17dd1facb9e78946 + arg2_m17dd1facb9e78946, arg2_m17dd1facb9e78946),
         local3_1_m17dd1facb9e78946.getOrThrow(Enchantments.LOOTING)
      );
   }

   public boolean test(LootContext arg0_m33a2bcc9fae1d458) {
      Entity local2_1_m33a2bcc9fae1d458 = arg0_m33a2bcc9fae1d458.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
      int local3_5_m33a2bcc9fae1d458 = local2_1_m33a2bcc9fae1d458 instanceof LivingEntity local4_2_m33a2bcc9fae1d458
         ? EnchantmentHelper.getEnchantmentLevel(this.enchantment, local4_2_m33a2bcc9fae1d458)
         : 0;
      float local4_8_m33a2bcc9fae1d458 = local3_5_m33a2bcc9fae1d458 > 0 ? this.enchantedChance.calculate(local3_5_m33a2bcc9fae1d458) : this.unenchantedChance;
      return arg0_m33a2bcc9fae1d458.getRandom().nextFloat() < local4_8_m33a2bcc9fae1d458;
   }

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.RANDOM_CHANCE_WITH_ENCHANTED_BONUS;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.ATTACKING_ENTITY);
   }
}

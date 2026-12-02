package net.minecraft.world.level.storage.loot.providers.number;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record EnchantmentLevelProvider(LevelBasedValue amount) implements NumberProvider {
   public static final MapCodec<EnchantmentLevelProvider> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m24ff09c0613b54dd -> arg0_m24ff09c0613b54dd.group(LevelBasedValue.CODEC.fieldOf("amount").forGetter(EnchantmentLevelProvider::amount))
         .apply(arg0_m24ff09c0613b54dd, EnchantmentLevelProvider::new)
   );

   @Override
   public LootNumberProviderType getType() {
      return NumberProviders.ENCHANTMENT_LEVEL;
   }

   @Override
   public float getFloat(LootContext arg0_m6d3f3ed6f6653a39) {
      int local2_1_m6d3f3ed6f6653a39 = arg0_m6d3f3ed6f6653a39.getParameter(LootContextParams.ENCHANTMENT_LEVEL);
      return this.amount.calculate(local2_1_m6d3f3ed6f6653a39);
   }

   public static EnchantmentLevelProvider forEnchantmentLevel(LevelBasedValue arg0_mede3981be9a32b38) {
      return new EnchantmentLevelProvider(arg0_mede3981be9a32b38);
   }
}

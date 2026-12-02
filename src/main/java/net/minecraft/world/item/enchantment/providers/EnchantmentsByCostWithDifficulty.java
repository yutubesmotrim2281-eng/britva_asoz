package net.minecraft.world.item.enchantment.providers;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public record EnchantmentsByCostWithDifficulty(HolderSet<Enchantment> enchantments, int minCost, int maxCostSpan) implements EnchantmentProvider {
   public static final int MAX_ALLOWED_VALUE_PART = 10000;
   public static final MapCodec<EnchantmentsByCostWithDifficulty> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mbfd51be57718aad9 -> arg0_mbfd51be57718aad9.group(
            RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).fieldOf("enchantments").forGetter(EnchantmentsByCostWithDifficulty::enchantments),
            ExtraCodecs.intRange(1, 10000).fieldOf("min_cost").forGetter(EnchantmentsByCostWithDifficulty::minCost),
            ExtraCodecs.intRange(0, 10000).fieldOf("max_cost_span").forGetter(EnchantmentsByCostWithDifficulty::maxCostSpan)
         )
         .apply(arg0_mbfd51be57718aad9, EnchantmentsByCostWithDifficulty::new)
   );

   @Override
   public void enchant(
      ItemStack arg0_mf9f43b7770482cc7,
      ItemEnchantments.Mutable arg1_mf9f43b7770482cc7,
      RandomSource arg2_mf9f43b7770482cc7,
      DifficultyInstance arg3_mf9f43b7770482cc7
   ) {
      float local5_1_mf9f43b7770482cc7 = arg3_mf9f43b7770482cc7.getSpecialMultiplier();
      int local6_2_mf9f43b7770482cc7 = Mth.randomBetweenInclusive(
         arg2_mf9f43b7770482cc7, this.minCost, this.minCost + (int)(local5_1_mf9f43b7770482cc7 * this.maxCostSpan)
      );

      for (EnchantmentInstance local8_4_mf9f43b7770482cc7 : EnchantmentHelper.selectEnchantment(
         arg2_mf9f43b7770482cc7, arg0_mf9f43b7770482cc7, local6_2_mf9f43b7770482cc7, this.enchantments.stream()
      )) {
         arg1_mf9f43b7770482cc7.upgrade(local8_4_mf9f43b7770482cc7.enchantment, local8_4_mf9f43b7770482cc7.level);
      }
   }

   @Override
   public MapCodec<EnchantmentsByCostWithDifficulty> codec() {
      return CODEC;
   }
}

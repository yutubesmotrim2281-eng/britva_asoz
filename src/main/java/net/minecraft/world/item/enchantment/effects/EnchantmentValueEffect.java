package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.effects.SetValue;
import net.minecraft.world.item.enchantment.effects.AddValue;

public interface EnchantmentValueEffect {
   Codec<EnchantmentValueEffect> CODEC = BuiltInRegistries.ENCHANTMENT_VALUE_EFFECT_TYPE
      .byNameCodec()
      .dispatch(EnchantmentValueEffect::codec, Function.identity());

   float process(int var1, RandomSource var2, float var3);

   static MapCodec<? extends EnchantmentValueEffect> bootstrap(Registry<MapCodec<? extends EnchantmentValueEffect>> var0) {
      Registry.register(var0, "add", net.minecraft.world.item.enchantment.effects.AddValue.CODEC);
      Registry.register(var0, "all_of", AllOf.ValueEffects.CODEC);
      Registry.register(var0, "multiply", MultiplyValue.CODEC);
      Registry.register(var0, "remove_binomial", RemoveBinomial.CODEC);
      return Registry.register(var0, "set", net.minecraft.world.item.enchantment.effects.SetValue.CODEC);
   }

   MapCodec<? extends EnchantmentValueEffect> codec();
}

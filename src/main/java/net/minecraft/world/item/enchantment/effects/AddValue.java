package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;

public record AddValue(LevelBasedValue value) implements EnchantmentValueEffect {
   public static final MapCodec<net.minecraft.world.item.enchantment.effects.AddValue> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m535ce67703c02613 -> arg0_m535ce67703c02613.group(LevelBasedValue.CODEC.fieldOf("value").forGetter(net.minecraft.world.item.enchantment.effects.AddValue::value))
         .apply(arg0_m535ce67703c02613, net.minecraft.world.item.enchantment.effects.AddValue::new)
   );

   @Override
   public MapCodec<net.minecraft.world.item.enchantment.effects.AddValue> codec() {
      return CODEC;
   }

   @Override
   public float process(int arg0_m19abbe3a10dc9de8, RandomSource arg1_m19abbe3a10dc9de8, float arg2_m19abbe3a10dc9de8) {
      return arg2_m19abbe3a10dc9de8 + this.value.calculate(arg0_m19abbe3a10dc9de8);
   }
}

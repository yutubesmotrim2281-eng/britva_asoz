package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;

public record SetValue(LevelBasedValue value) implements EnchantmentValueEffect {
   public static final MapCodec<net.minecraft.world.item.enchantment.effects.SetValue> CODEC = RecordCodecBuilder.mapCodec(
      arg0_md71b3f0193fdb2f7 -> arg0_md71b3f0193fdb2f7.group(LevelBasedValue.CODEC.fieldOf("value").forGetter(net.minecraft.world.item.enchantment.effects.SetValue::value))
         .apply(arg0_md71b3f0193fdb2f7, net.minecraft.world.item.enchantment.effects.SetValue::new)
   );

   @Override
   public float process(int arg0_ma38c4f05f8f65286, RandomSource arg1_ma38c4f05f8f65286, float arg2_ma38c4f05f8f65286) {
      return this.value.calculate(arg0_ma38c4f05f8f65286);
   }

   @Override
   public MapCodec<net.minecraft.world.item.enchantment.effects.SetValue> codec() {
      return CODEC;
   }
}

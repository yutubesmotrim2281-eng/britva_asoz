package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.LevelBasedValue;

public record MultiplyValue(LevelBasedValue factor) implements EnchantmentValueEffect {
   public static final MapCodec<MultiplyValue> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb411b9a96b5ffa04 -> arg0_mb411b9a96b5ffa04.group(LevelBasedValue.CODEC.fieldOf("factor").forGetter(MultiplyValue::factor))
         .apply(arg0_mb411b9a96b5ffa04, MultiplyValue::new)
   );

   @Override
   public float process(int arg0_ma016badcb7edddf3, RandomSource arg1_ma016badcb7edddf3, float arg2_ma016badcb7edddf3) {
      return arg2_ma016badcb7edddf3 * this.factor.calculate(arg0_ma016badcb7edddf3);
   }

   @Override
   public MapCodec<MultiplyValue> codec() {
      return CODEC;
   }
}

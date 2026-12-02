package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;

public class ConstantFloat extends FloatProvider {
   public static final ConstantFloat ZERO = new ConstantFloat(0.0F);
   public static final MapCodec<ConstantFloat> CODEC = Codec.FLOAT.fieldOf("value").xmap(ConstantFloat::of, ConstantFloat::getValue);
   private final float value;

   @Override
   public float getMinValue() {
      return this.value;
   }

   @Override
   public FloatProviderType<?> getType() {
      return FloatProviderType.CONSTANT;
   }

   @Override
   public String toString() {
      return Float.toString(this.value);
   }

   @Override
   public float sample(RandomSource arg0_mb5b6811c1c819fa7) {
      return this.value;
   }

   public static ConstantFloat of(float arg0_mba68b071ab775e05) {
      return arg0_mba68b071ab775e05 == 0.0F ? ZERO : new ConstantFloat(arg0_mba68b071ab775e05);
   }

   public float getValue() {
      return this.value;
   }

   @Override
   public float getMaxValue() {
      return this.value;
   }

   private ConstantFloat(float arg0_m6dfc354d52f0e173) {
      this.value = arg0_m6dfc354d52f0e173;
   }
}

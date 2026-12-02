package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;

public class ConstantInt extends IntProvider {
   public static final ConstantInt ZERO = new ConstantInt(0);
   public static final MapCodec<ConstantInt> CODEC = Codec.INT.fieldOf("value").xmap(ConstantInt::of, ConstantInt::getValue);
   private final int value;

   private ConstantInt(int arg0_mfad30bfe26cfac51) {
      this.value = arg0_mfad30bfe26cfac51;
   }

   @Override
   public IntProviderType<?> getType() {
      return IntProviderType.CONSTANT;
   }

   public static ConstantInt of(int arg0_mab8c2bbe5a10a7b3) {
      return arg0_mab8c2bbe5a10a7b3 == 0 ? ZERO : new ConstantInt(arg0_mab8c2bbe5a10a7b3);
   }

   @Override
   public int sample(RandomSource arg0_m6f7b01bfdf7d5080) {
      return this.value;
   }

   @Override
   public int getMaxValue() {
      return this.value;
   }

   public int getValue() {
      return this.value;
   }

   @Override
   public int getMinValue() {
      return this.value;
   }

   @Override
   public String toString() {
      return Integer.toString(this.value);
   }
}

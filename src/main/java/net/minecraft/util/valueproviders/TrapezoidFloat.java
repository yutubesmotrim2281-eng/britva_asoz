package net.minecraft.util.valueproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;

public class TrapezoidFloat extends FloatProvider {
   public static final MapCodec<TrapezoidFloat> CODEC = RecordCodecBuilder.<TrapezoidFloat>mapCodec(
         arg0_m94ecdd78a85f2da6 -> arg0_m94ecdd78a85f2da6.group(
               Codec.FLOAT.fieldOf("min").forGetter(arg0_m578da3bb1c652d4a -> arg0_m578da3bb1c652d4a.min),
               Codec.FLOAT.fieldOf("max").forGetter(arg0_mb6ddb1190574dbe3 -> arg0_mb6ddb1190574dbe3.max),
               Codec.FLOAT.fieldOf("plateau").forGetter(arg0_m7f5bd793eff2ab7a -> arg0_m7f5bd793eff2ab7a.plateau)
            )
            .apply(arg0_m94ecdd78a85f2da6, TrapezoidFloat::new)
      )
      .validate(
         arg0_m3d59399b509e9384 -> {
            if (arg0_m3d59399b509e9384.max < arg0_m3d59399b509e9384.min) {
               return DataResult.error(() -> "Max must be larger than min: [" + arg0_m3d59399b509e9384.min + ", " + arg0_m3d59399b509e9384.max + "]");
            } else {
               return arg0_m3d59399b509e9384.plateau > arg0_m3d59399b509e9384.max - arg0_m3d59399b509e9384.min
                  ? DataResult.error(() -> "Plateau can at most be the full span: [" + arg0_m3d59399b509e9384.min + ", " + arg0_m3d59399b509e9384.max + "]")
                  : DataResult.success(arg0_m3d59399b509e9384);
            }
         }
      );
   private final float min;
   private final float max;
   private final float plateau;

   @Override
   public float sample(RandomSource arg0_m05522da3198cf22d) {
      float local2_1_m05522da3198cf22d = this.max - this.min;
      float local3_2_m05522da3198cf22d = (local2_1_m05522da3198cf22d - this.plateau) / 2.0F;
      float local4_3_m05522da3198cf22d = local2_1_m05522da3198cf22d - local3_2_m05522da3198cf22d;
      return this.min + arg0_m05522da3198cf22d.nextFloat() * local4_3_m05522da3198cf22d + arg0_m05522da3198cf22d.nextFloat() * local3_2_m05522da3198cf22d;
   }

   @Override
   public String toString() {
      return "trapezoid(" + this.plateau + ") in [" + this.min + "-" + this.max + "]";
   }

   @Override
   public float getMinValue() {
      return this.min;
   }

   @Override
   public FloatProviderType<?> getType() {
      return FloatProviderType.TRAPEZOID;
   }

   private TrapezoidFloat(float arg0_mc3cf8b8c0804c6ec, float arg1_mc3cf8b8c0804c6ec, float arg2_mc3cf8b8c0804c6ec) {
      this.min = arg0_mc3cf8b8c0804c6ec;
      this.max = arg1_mc3cf8b8c0804c6ec;
      this.plateau = arg2_mc3cf8b8c0804c6ec;
   }

   @Override
   public float getMaxValue() {
      return this.max;
   }

   public static TrapezoidFloat of(float arg0_mca7c02f8637f2b7e, float arg1_mca7c02f8637f2b7e, float arg2_mca7c02f8637f2b7e) {
      return new TrapezoidFloat(arg0_mca7c02f8637f2b7e, arg1_mca7c02f8637f2b7e, arg2_mca7c02f8637f2b7e);
   }
}

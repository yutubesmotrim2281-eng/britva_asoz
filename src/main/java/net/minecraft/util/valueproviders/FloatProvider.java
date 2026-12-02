package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.registries.BuiltInRegistries;

public abstract class FloatProvider implements SampledFloat {
   private static final Codec<Either<Float, FloatProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(
      Codec.FLOAT, BuiltInRegistries.FLOAT_PROVIDER_TYPE.byNameCodec().dispatch(FloatProvider::getType, FloatProviderType::codec)
   );
   public static final Codec<FloatProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(
      arg0_md6562c2993797c0e -> arg0_md6562c2993797c0e.map(ConstantFloat::of, arg0_me3497f24b0c6c2c0 -> (FloatProvider)arg0_me3497f24b0c6c2c0),
      arg0_md653e6b1843a02fb -> arg0_md653e6b1843a02fb.getType() == FloatProviderType.CONSTANT
         ? Either.left(((ConstantFloat)arg0_md653e6b1843a02fb).getValue())
         : Either.right(arg0_md653e6b1843a02fb)
   );

   public abstract FloatProviderType<?> getType();

   public abstract float getMinValue();

   public abstract float getMaxValue();

   public static Codec<FloatProvider> codec(float arg0_m2e6ec59882dd381e, float arg1_m2e6ec59882dd381e) {
      return CODEC.validate(
         arg2_m12662fa459526afa -> {
            if (arg2_m12662fa459526afa.getMinValue() < arg0_m2e6ec59882dd381e) {
               return DataResult.error(
                  () -> "Value provider too low: "
                     + arg0_m2e6ec59882dd381e
                     + " ["
                     + arg2_m12662fa459526afa.getMinValue()
                     + "-"
                     + arg2_m12662fa459526afa.getMaxValue()
                     + "]"
               );
            } else {
               return arg2_m12662fa459526afa.getMaxValue() > arg1_m2e6ec59882dd381e
                  ? DataResult.error(
                     () -> "Value provider too high: "
                        + arg1_m2e6ec59882dd381e
                        + " ["
                        + arg2_m12662fa459526afa.getMinValue()
                        + "-"
                        + arg2_m12662fa459526afa.getMaxValue()
                        + "]"
                  )
                  : DataResult.success(arg2_m12662fa459526afa);
            }
         }
      );
   }
}

package net.minecraft.util.valueproviders;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;

public abstract class IntProvider {
   private static final Codec<Either<Integer, IntProvider>> CONSTANT_OR_DISPATCH_CODEC = Codec.either(
      Codec.INT, BuiltInRegistries.INT_PROVIDER_TYPE.byNameCodec().dispatch(IntProvider::getType, IntProviderType::codec)
   );
   public static final Codec<IntProvider> CODEC = CONSTANT_OR_DISPATCH_CODEC.xmap(
      arg0_m93ff58a8d8d0c471 -> arg0_m93ff58a8d8d0c471.map(ConstantInt::of, arg0_m6f82d011f77f8ae2 -> (IntProvider)arg0_m6f82d011f77f8ae2),
      arg0_mc4b1530f81f3f4a5 -> arg0_mc4b1530f81f3f4a5.getType() == IntProviderType.CONSTANT
         ? Either.left(((ConstantInt)arg0_mc4b1530f81f3f4a5).getValue())
         : Either.right(arg0_mc4b1530f81f3f4a5)
   );
   public static final Codec<IntProvider> NON_NEGATIVE_CODEC = codec(0, Integer.MAX_VALUE);
   public static final Codec<IntProvider> POSITIVE_CODEC = codec(1, Integer.MAX_VALUE);

   public abstract int sample(RandomSource var1);

   public abstract IntProviderType<?> getType();

   public abstract int getMinValue();

   public static <T extends IntProvider> Codec<T> validateCodec(int arg0_m57d05b97845db7ed, int arg1_m57d05b97845db7ed, Codec<T> arg2_m57d05b97845db7ed) {
      return arg2_m57d05b97845db7ed.validate(arg2_m8f76b0728a411d98 -> validate(arg0_m57d05b97845db7ed, arg1_m57d05b97845db7ed, arg2_m8f76b0728a411d98));
   }

   private static <T extends IntProvider> DataResult<T> validate(int arg0_me407afeda284c292, int arg1_me407afeda284c292, T arg2_me407afeda284c292) {
      if (arg2_me407afeda284c292.getMinValue() < arg0_me407afeda284c292) {
         return DataResult.error(
            () -> "Value provider too low: "
               + arg0_me407afeda284c292
               + " ["
               + arg2_me407afeda284c292.getMinValue()
               + "-"
               + arg2_me407afeda284c292.getMaxValue()
               + "]"
         );
      } else {
         return arg2_me407afeda284c292.getMaxValue() > arg1_me407afeda284c292
            ? DataResult.error(
               () -> "Value provider too high: "
                  + arg1_me407afeda284c292
                  + " ["
                  + arg2_me407afeda284c292.getMinValue()
                  + "-"
                  + arg2_me407afeda284c292.getMaxValue()
                  + "]"
            )
            : DataResult.success(arg2_me407afeda284c292);
      }
   }

   public abstract int getMaxValue();

   public static Codec<IntProvider> codec(int arg0_m538d875bc588faac, int arg1_m538d875bc588faac) {
      return validateCodec(arg0_m538d875bc588faac, arg1_m538d875bc588faac, CODEC);
   }
}

package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;

public interface LevelBasedValue {
   Codec<LevelBasedValue> DISPATCH_CODEC = BuiltInRegistries.ENCHANTMENT_LEVEL_BASED_VALUE_TYPE
      .byNameCodec()
      .dispatch(LevelBasedValue::codec, arg0_m8531f762051a5765 -> arg0_m8531f762051a5765);
   Codec<LevelBasedValue> CODEC = Codec.either(LevelBasedValue.Constant.CODEC, DISPATCH_CODEC)
      .xmap(
         arg0_mdd8a85ecd9c35e08 -> arg0_mdd8a85ecd9c35e08.map(
            arg0_m656736d7650c832c -> (LevelBasedValue)arg0_m656736d7650c832c, arg0_md1006d3281cd0e4a -> (LevelBasedValue)arg0_md1006d3281cd0e4a
         ),
         arg0_m303a092ed976a052 -> arg0_m303a092ed976a052 instanceof LevelBasedValue.Constant local1_1_m303a092ed976a052
            ? Either.left(local1_1_m303a092ed976a052)
            : Either.right(arg0_m303a092ed976a052)
      );

   static LevelBasedValue.Constant constant(float arg0_m43a860f9e9fa3c55) {
      return new LevelBasedValue.Constant(arg0_m43a860f9e9fa3c55);
   }

   static LevelBasedValue.Lookup lookup(List<Float> arg0_m473dfbe6de981a27, LevelBasedValue arg1_m473dfbe6de981a27) {
      return new LevelBasedValue.Lookup(arg0_m473dfbe6de981a27, arg1_m473dfbe6de981a27);
   }

   static LevelBasedValue.Linear perLevel(float arg0_mf9dec0769c41de1e) {
      return perLevel(arg0_mf9dec0769c41de1e, arg0_mf9dec0769c41de1e);
   }

   MapCodec<? extends LevelBasedValue> codec();

   static LevelBasedValue.Linear perLevel(float arg0_mc13605929b8074f0, float arg1_mc13605929b8074f0) {
      return new LevelBasedValue.Linear(arg0_mc13605929b8074f0, arg1_mc13605929b8074f0);
   }

   float calculate(int var1);

   static MapCodec<? extends LevelBasedValue> bootstrap(Registry<MapCodec<? extends LevelBasedValue>> arg0_m35c081e3694084dd) {
      Registry.register(arg0_m35c081e3694084dd, "clamped", LevelBasedValue.Clamped.CODEC);
      Registry.register(arg0_m35c081e3694084dd, "fraction", LevelBasedValue.Fraction.CODEC);
      Registry.register(arg0_m35c081e3694084dd, "levels_squared", LevelBasedValue.LevelsSquared.CODEC);
      Registry.register(arg0_m35c081e3694084dd, "linear", LevelBasedValue.Linear.CODEC);
      return Registry.register(arg0_m35c081e3694084dd, "lookup", LevelBasedValue.Lookup.CODEC);
   }

   record Clamped(LevelBasedValue value, float min, float max) implements LevelBasedValue {
      public static final MapCodec<LevelBasedValue.Clamped> CODEC = RecordCodecBuilder.<LevelBasedValue.Clamped>mapCodec(
            arg0_m727b4e46bc7ad495 -> arg0_m727b4e46bc7ad495.group(
                  LevelBasedValue.CODEC.fieldOf("value").forGetter(LevelBasedValue.Clamped::value),
                  Codec.FLOAT.fieldOf("min").forGetter(LevelBasedValue.Clamped::min),
                  Codec.FLOAT.fieldOf("max").forGetter(LevelBasedValue.Clamped::max)
               )
               .apply(arg0_m727b4e46bc7ad495, LevelBasedValue.Clamped::new)
         )
         .validate(
            arg0_ma0e0591747e99d77 -> arg0_ma0e0591747e99d77.max <= arg0_ma0e0591747e99d77.min
               ? DataResult.error(() -> "Max must be larger than min, min: " + arg0_ma0e0591747e99d77.min + ", max: " + arg0_ma0e0591747e99d77.max)
               : DataResult.success(arg0_ma0e0591747e99d77)
         );

      @Override
      public MapCodec<LevelBasedValue.Clamped> codec() {
         return CODEC;
      }

      @Override
      public float calculate(int arg0_me00676d1d91e371f) {
         return Mth.clamp(this.value.calculate(arg0_me00676d1d91e371f), this.min, this.max);
      }
   }

   record Constant(float value) implements LevelBasedValue {
      public static final Codec<LevelBasedValue.Constant> CODEC = Codec.FLOAT.xmap(LevelBasedValue.Constant::new, LevelBasedValue.Constant::value);
      public static final MapCodec<LevelBasedValue.Constant> TYPED_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m3a97622c73eda36e -> arg0_m3a97622c73eda36e.group(Codec.FLOAT.fieldOf("value").forGetter(LevelBasedValue.Constant::value))
            .apply(arg0_m3a97622c73eda36e, LevelBasedValue.Constant::new)
      );

      @Override
      public MapCodec<LevelBasedValue.Constant> codec() {
         return TYPED_CODEC;
      }

      @Override
      public float calculate(int arg0_m387040afa888c03f) {
         return this.value;
      }
   }

   record Fraction(LevelBasedValue numerator, LevelBasedValue denominator) implements LevelBasedValue {
      public static final MapCodec<LevelBasedValue.Fraction> CODEC = RecordCodecBuilder.mapCodec(
         arg0_m2812db1cabeacb60 -> arg0_m2812db1cabeacb60.group(
               LevelBasedValue.CODEC.fieldOf("numerator").forGetter(LevelBasedValue.Fraction::numerator),
               LevelBasedValue.CODEC.fieldOf("denominator").forGetter(LevelBasedValue.Fraction::denominator)
            )
            .apply(arg0_m2812db1cabeacb60, LevelBasedValue.Fraction::new)
      );

      @Override
      public float calculate(int arg0_m915fd0de915dd9ef) {
         float local2_1_m915fd0de915dd9ef = this.denominator.calculate(arg0_m915fd0de915dd9ef);
         return local2_1_m915fd0de915dd9ef == 0.0F ? 0.0F : this.numerator.calculate(arg0_m915fd0de915dd9ef) / local2_1_m915fd0de915dd9ef;
      }

      @Override
      public MapCodec<LevelBasedValue.Fraction> codec() {
         return CODEC;
      }
   }

   record LevelsSquared(float added) implements LevelBasedValue {
      public static final MapCodec<LevelBasedValue.LevelsSquared> CODEC = RecordCodecBuilder.mapCodec(
         arg0_me0d767f02f82c064 -> arg0_me0d767f02f82c064.group(Codec.FLOAT.fieldOf("added").forGetter(LevelBasedValue.LevelsSquared::added))
            .apply(arg0_me0d767f02f82c064, LevelBasedValue.LevelsSquared::new)
      );

      @Override
      public MapCodec<LevelBasedValue.LevelsSquared> codec() {
         return CODEC;
      }

      @Override
      public float calculate(int arg0_m5217d67a1f35ae2d) {
         return Mth.square(arg0_m5217d67a1f35ae2d) + this.added;
      }
   }

   record Linear(float base, float perLevelAboveFirst) implements LevelBasedValue {
      public static final MapCodec<LevelBasedValue.Linear> CODEC = RecordCodecBuilder.mapCodec(
         arg0_m24cb48d6a9529ec9 -> arg0_m24cb48d6a9529ec9.group(
               Codec.FLOAT.fieldOf("base").forGetter(LevelBasedValue.Linear::base),
               Codec.FLOAT.fieldOf("per_level_above_first").forGetter(LevelBasedValue.Linear::perLevelAboveFirst)
            )
            .apply(arg0_m24cb48d6a9529ec9, LevelBasedValue.Linear::new)
      );

      @Override
      public float calculate(int arg0_m1113e211cae60814) {
         return this.base + this.perLevelAboveFirst * (arg0_m1113e211cae60814 - 1);
      }

      @Override
      public MapCodec<LevelBasedValue.Linear> codec() {
         return CODEC;
      }
   }

   record Lookup(List<Float> values, LevelBasedValue fallback) implements LevelBasedValue {
      public static final MapCodec<LevelBasedValue.Lookup> CODEC = RecordCodecBuilder.mapCodec(
         arg0_m2a8c4083098a9721 -> arg0_m2a8c4083098a9721.group(
               Codec.FLOAT.listOf().fieldOf("values").forGetter(LevelBasedValue.Lookup::values),
               LevelBasedValue.CODEC.fieldOf("fallback").forGetter(LevelBasedValue.Lookup::fallback)
            )
            .apply(arg0_m2a8c4083098a9721, LevelBasedValue.Lookup::new)
      );

      @Override
      public MapCodec<LevelBasedValue.Lookup> codec() {
         return CODEC;
      }

      @Override
      public float calculate(int arg0_m4a0234707cfc9087) {
         return arg0_m4a0234707cfc9087 <= this.values.size() ? this.values.get(arg0_m4a0234707cfc9087 - 1) : this.fallback.calculate(arg0_m4a0234707cfc9087);
      }
   }
}

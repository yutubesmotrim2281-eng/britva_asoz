package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class PointedDripstoneConfiguration implements FeatureConfiguration {
   public static final Codec<PointedDripstoneConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_mfaa4a0941ffb621c -> arg0_mfaa4a0941ffb621c.group(
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("chance_of_taller_dripstone")
               .orElse(0.2F)
               .forGetter(arg0_ma6785f0ad97ab7c7 -> arg0_ma6785f0ad97ab7c7.chanceOfTallerDripstone),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("chance_of_directional_spread")
               .orElse(0.7F)
               .forGetter(arg0_mb98d158e1148fd42 -> arg0_mb98d158e1148fd42.chanceOfDirectionalSpread),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("chance_of_spread_radius2")
               .orElse(0.5F)
               .forGetter(arg0_mebfe0335a2e01233 -> arg0_mebfe0335a2e01233.chanceOfSpreadRadius2),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("chance_of_spread_radius3")
               .orElse(0.5F)
               .forGetter(arg0_m062cf6c2c3ffa02b -> arg0_m062cf6c2c3ffa02b.chanceOfSpreadRadius3)
         )
         .apply(arg0_mfaa4a0941ffb621c, PointedDripstoneConfiguration::new)
   );
   public final float chanceOfTallerDripstone;
   public final float chanceOfDirectionalSpread;
   public final float chanceOfSpreadRadius2;
   public final float chanceOfSpreadRadius3;

   public PointedDripstoneConfiguration(float arg0_mc5696b56e3a9a7ad, float arg1_mc5696b56e3a9a7ad, float arg2_mc5696b56e3a9a7ad, float arg3_mc5696b56e3a9a7ad) {
      this.chanceOfTallerDripstone = arg0_mc5696b56e3a9a7ad;
      this.chanceOfDirectionalSpread = arg1_mc5696b56e3a9a7ad;
      this.chanceOfSpreadRadius2 = arg2_mc5696b56e3a9a7ad;
      this.chanceOfSpreadRadius3 = arg3_mc5696b56e3a9a7ad;
   }
}

package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;

public class GeodeConfiguration implements FeatureConfiguration {
   public static final Codec<Double> CHANCE_RANGE = Codec.doubleRange(0.0, 1.0);
   public static final Codec<GeodeConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m115e5b66e1e6018e -> arg0_m115e5b66e1e6018e.group(
            GeodeBlockSettings.CODEC.fieldOf("blocks").forGetter(arg0_mdc1d99855dd46d3c -> arg0_mdc1d99855dd46d3c.geodeBlockSettings),
            GeodeLayerSettings.CODEC.fieldOf("layers").forGetter(arg0_mcc3d56782921b322 -> arg0_mcc3d56782921b322.geodeLayerSettings),
            GeodeCrackSettings.CODEC.fieldOf("crack").forGetter(arg0_m4dd36391861b4a8b -> arg0_m4dd36391861b4a8b.geodeCrackSettings),
            CHANCE_RANGE.fieldOf("use_potential_placements_chance")
               .orElse(0.35)
               .forGetter(arg0_m85e70dac5d8c4d2b -> arg0_m85e70dac5d8c4d2b.usePotentialPlacementsChance),
            CHANCE_RANGE.fieldOf("use_alternate_layer0_chance")
               .orElse(0.0)
               .forGetter(arg0_mdb86a992d3e4f7a0 -> arg0_mdb86a992d3e4f7a0.useAlternateLayer0Chance),
            Codec.BOOL
               .fieldOf("placements_require_layer0_alternate")
               .orElse(true)
               .forGetter(arg0_mf8b92bea19fbc6c6 -> arg0_mf8b92bea19fbc6c6.placementsRequireLayer0Alternate),
            IntProvider.codec(1, 20)
               .fieldOf("outer_wall_distance")
               .orElse(UniformInt.of(4, 5))
               .forGetter(arg0_md46af1c636a8de21 -> arg0_md46af1c636a8de21.outerWallDistance),
            IntProvider.codec(1, 20)
               .fieldOf("distribution_points")
               .orElse(UniformInt.of(3, 4))
               .forGetter(arg0_m3fb2154e2b3bbcff -> arg0_m3fb2154e2b3bbcff.distributionPoints),
            IntProvider.codec(0, 10)
               .fieldOf("point_offset")
               .orElse(UniformInt.of(1, 2))
               .forGetter(arg0_m5c96409981fbf83d -> arg0_m5c96409981fbf83d.pointOffset),
            Codec.INT.fieldOf("min_gen_offset").orElse(-16).forGetter(arg0_m1420eded4f493499 -> arg0_m1420eded4f493499.minGenOffset),
            Codec.INT.fieldOf("max_gen_offset").orElse(16).forGetter(arg0_m4473635334c069be -> arg0_m4473635334c069be.maxGenOffset),
            CHANCE_RANGE.fieldOf("noise_multiplier").orElse(0.05).forGetter(arg0_m650fd14f89a3e8af -> arg0_m650fd14f89a3e8af.noiseMultiplier),
            Codec.INT.fieldOf("invalid_blocks_threshold").forGetter(arg0_m6479c0bbc8b8668a -> arg0_m6479c0bbc8b8668a.invalidBlocksThreshold)
         )
         .apply(arg0_m115e5b66e1e6018e, GeodeConfiguration::new)
   );
   public final GeodeBlockSettings geodeBlockSettings;
   public final GeodeLayerSettings geodeLayerSettings;
   public final GeodeCrackSettings geodeCrackSettings;
   public final double usePotentialPlacementsChance;
   public final double useAlternateLayer0Chance;
   public final boolean placementsRequireLayer0Alternate;
   public final IntProvider outerWallDistance;
   public final IntProvider distributionPoints;
   public final IntProvider pointOffset;
   public final int minGenOffset;
   public final int maxGenOffset;
   public final double noiseMultiplier;
   public final int invalidBlocksThreshold;

   public GeodeConfiguration(
      GeodeBlockSettings arg0_m0b21fa55c0f95bc0,
      GeodeLayerSettings arg1_m0b21fa55c0f95bc0,
      GeodeCrackSettings arg2_m0b21fa55c0f95bc0,
      double arg3_m0b21fa55c0f95bc0,
      double arg4_m0b21fa55c0f95bc0,
      boolean arg5_m0b21fa55c0f95bc0,
      IntProvider arg6_m0b21fa55c0f95bc0,
      IntProvider arg7_m0b21fa55c0f95bc0,
      IntProvider arg8_m0b21fa55c0f95bc0,
      int arg9_m0b21fa55c0f95bc0,
      int arg10_m0b21fa55c0f95bc0,
      double arg11_m0b21fa55c0f95bc0,
      int arg12_m0b21fa55c0f95bc0
   ) {
      this.geodeBlockSettings = arg0_m0b21fa55c0f95bc0;
      this.geodeLayerSettings = arg1_m0b21fa55c0f95bc0;
      this.geodeCrackSettings = arg2_m0b21fa55c0f95bc0;
      this.usePotentialPlacementsChance = arg3_m0b21fa55c0f95bc0;
      this.useAlternateLayer0Chance = arg4_m0b21fa55c0f95bc0;
      this.placementsRequireLayer0Alternate = arg5_m0b21fa55c0f95bc0;
      this.outerWallDistance = arg6_m0b21fa55c0f95bc0;
      this.distributionPoints = arg7_m0b21fa55c0f95bc0;
      this.pointOffset = arg8_m0b21fa55c0f95bc0;
      this.minGenOffset = arg9_m0b21fa55c0f95bc0;
      this.maxGenOffset = arg10_m0b21fa55c0f95bc0;
      this.noiseMultiplier = arg11_m0b21fa55c0f95bc0;
      this.invalidBlocksThreshold = arg12_m0b21fa55c0f95bc0;
   }
}

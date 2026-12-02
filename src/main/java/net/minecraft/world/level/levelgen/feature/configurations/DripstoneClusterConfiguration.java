package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;

public class DripstoneClusterConfiguration implements FeatureConfiguration {
   public static final Codec<DripstoneClusterConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m2f85b69b5430eb3f -> arg0_m2f85b69b5430eb3f.group(
            Codec.intRange(1, 512)
               .fieldOf("floor_to_ceiling_search_range")
               .forGetter(arg0_md30e27d7d4b59709 -> arg0_md30e27d7d4b59709.floorToCeilingSearchRange),
            IntProvider.codec(1, 128).fieldOf("height").forGetter(arg0_m20cb4bad38eabcd8 -> arg0_m20cb4bad38eabcd8.height),
            IntProvider.codec(1, 128).fieldOf("radius").forGetter(arg0_m07c4d5fa981d3200 -> arg0_m07c4d5fa981d3200.radius),
            Codec.intRange(0, 64)
               .fieldOf("max_stalagmite_stalactite_height_diff")
               .forGetter(arg0_m7308a15b7b9277df -> arg0_m7308a15b7b9277df.maxStalagmiteStalactiteHeightDiff),
            Codec.intRange(1, 64).fieldOf("height_deviation").forGetter(arg0_m0f0ad7518a6b2cd7 -> arg0_m0f0ad7518a6b2cd7.heightDeviation),
            IntProvider.codec(0, 128)
               .fieldOf("dripstone_block_layer_thickness")
               .forGetter(arg0_m161e6ad92e043b65 -> arg0_m161e6ad92e043b65.dripstoneBlockLayerThickness),
            FloatProvider.codec(0.0F, 2.0F).fieldOf("density").forGetter(arg0_meb861e5ec6e5f156 -> arg0_meb861e5ec6e5f156.density),
            FloatProvider.codec(0.0F, 2.0F).fieldOf("wetness").forGetter(arg0_m18d1a70c3bb8e52c -> arg0_m18d1a70c3bb8e52c.wetness),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("chance_of_dripstone_column_at_max_distance_from_center")
               .forGetter(arg0_m64b1e734a83e4fad -> arg0_m64b1e734a83e4fad.chanceOfDripstoneColumnAtMaxDistanceFromCenter),
            Codec.intRange(1, 64)
               .fieldOf("max_distance_from_edge_affecting_chance_of_dripstone_column")
               .forGetter(arg0_m6b14c185d0aad69c -> arg0_m6b14c185d0aad69c.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn),
            Codec.intRange(1, 64)
               .fieldOf("max_distance_from_center_affecting_height_bias")
               .forGetter(arg0_mc7ce51c6ac44557d -> arg0_mc7ce51c6ac44557d.maxDistanceFromCenterAffectingHeightBias)
         )
         .apply(arg0_m2f85b69b5430eb3f, DripstoneClusterConfiguration::new)
   );
   public final int floorToCeilingSearchRange;
   public final IntProvider height;
   public final IntProvider radius;
   public final int maxStalagmiteStalactiteHeightDiff;
   public final int heightDeviation;
   public final IntProvider dripstoneBlockLayerThickness;
   public final FloatProvider density;
   public final FloatProvider wetness;
   public final float chanceOfDripstoneColumnAtMaxDistanceFromCenter;
   public final int maxDistanceFromEdgeAffectingChanceOfDripstoneColumn;
   public final int maxDistanceFromCenterAffectingHeightBias;

   public DripstoneClusterConfiguration(
      int arg0_m67b1b70ec280912f,
      IntProvider arg1_m67b1b70ec280912f,
      IntProvider arg2_m67b1b70ec280912f,
      int arg3_m67b1b70ec280912f,
      int arg4_m67b1b70ec280912f,
      IntProvider arg5_m67b1b70ec280912f,
      FloatProvider arg6_m67b1b70ec280912f,
      FloatProvider arg7_m67b1b70ec280912f,
      float arg8_m67b1b70ec280912f,
      int arg9_m67b1b70ec280912f,
      int arg10_m67b1b70ec280912f
   ) {
      this.floorToCeilingSearchRange = arg0_m67b1b70ec280912f;
      this.height = arg1_m67b1b70ec280912f;
      this.radius = arg2_m67b1b70ec280912f;
      this.maxStalagmiteStalactiteHeightDiff = arg3_m67b1b70ec280912f;
      this.heightDeviation = arg4_m67b1b70ec280912f;
      this.dripstoneBlockLayerThickness = arg5_m67b1b70ec280912f;
      this.density = arg6_m67b1b70ec280912f;
      this.wetness = arg7_m67b1b70ec280912f;
      this.chanceOfDripstoneColumnAtMaxDistanceFromCenter = arg8_m67b1b70ec280912f;
      this.maxDistanceFromEdgeAffectingChanceOfDripstoneColumn = arg9_m67b1b70ec280912f;
      this.maxDistanceFromCenterAffectingHeightBias = arg10_m67b1b70ec280912f;
   }
}

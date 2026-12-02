package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class UnderwaterMagmaConfiguration implements FeatureConfiguration {
   public static final Codec<UnderwaterMagmaConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m56fa8c90ecf827e0 -> arg0_m56fa8c90ecf827e0.group(
            Codec.intRange(0, 512).fieldOf("floor_search_range").forGetter(arg0_m48c1faf6ab4a135c -> arg0_m48c1faf6ab4a135c.floorSearchRange),
            Codec.intRange(0, 64)
               .fieldOf("placement_radius_around_floor")
               .forGetter(arg0_m6392ff25f10b61f2 -> arg0_m6392ff25f10b61f2.placementRadiusAroundFloor),
            Codec.floatRange(0.0F, 1.0F)
               .fieldOf("placement_probability_per_valid_position")
               .forGetter(arg0_m681bf16fcf732e98 -> arg0_m681bf16fcf732e98.placementProbabilityPerValidPosition)
         )
         .apply(arg0_m56fa8c90ecf827e0, UnderwaterMagmaConfiguration::new)
   );
   public final int floorSearchRange;
   public final int placementRadiusAroundFloor;
   public final float placementProbabilityPerValidPosition;

   public UnderwaterMagmaConfiguration(int arg0_m3204c101cbe9a3b9, int arg1_m3204c101cbe9a3b9, float arg2_m3204c101cbe9a3b9) {
      this.floorSearchRange = arg0_m3204c101cbe9a3b9;
      this.placementRadiusAroundFloor = arg1_m3204c101cbe9a3b9;
      this.placementProbabilityPerValidPosition = arg2_m3204c101cbe9a3b9;
   }
}

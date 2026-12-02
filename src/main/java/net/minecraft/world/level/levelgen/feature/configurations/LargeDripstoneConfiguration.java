package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;

public class LargeDripstoneConfiguration implements FeatureConfiguration {
   public static final Codec<LargeDripstoneConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m099f33debd190163 -> arg0_m099f33debd190163.group(
            Codec.intRange(1, 512)
               .fieldOf("floor_to_ceiling_search_range")
               .orElse(30)
               .forGetter(arg0_me250a0b3fc5a8c7a -> arg0_me250a0b3fc5a8c7a.floorToCeilingSearchRange),
            IntProvider.codec(1, 60).fieldOf("column_radius").forGetter(arg0_m0b54785259b3f3a9 -> arg0_m0b54785259b3f3a9.columnRadius),
            FloatProvider.codec(0.0F, 20.0F).fieldOf("height_scale").forGetter(arg0_mefafd371120cb8a1 -> arg0_mefafd371120cb8a1.heightScale),
            Codec.floatRange(0.1F, 1.0F)
               .fieldOf("max_column_radius_to_cave_height_ratio")
               .forGetter(arg0_m8eaef55fd49cee72 -> arg0_m8eaef55fd49cee72.maxColumnRadiusToCaveHeightRatio),
            FloatProvider.codec(0.1F, 10.0F).fieldOf("stalactite_bluntness").forGetter(arg0_m434e84a286e4aa42 -> arg0_m434e84a286e4aa42.stalactiteBluntness),
            FloatProvider.codec(0.1F, 10.0F).fieldOf("stalagmite_bluntness").forGetter(arg0_m521af87e0e5f5281 -> arg0_m521af87e0e5f5281.stalagmiteBluntness),
            FloatProvider.codec(0.0F, 2.0F).fieldOf("wind_speed").forGetter(arg0_me919ab6ff55bec4a -> arg0_me919ab6ff55bec4a.windSpeed),
            Codec.intRange(0, 100).fieldOf("min_radius_for_wind").forGetter(arg0_m819593db9c0aadc3 -> arg0_m819593db9c0aadc3.minRadiusForWind),
            Codec.floatRange(0.0F, 5.0F).fieldOf("min_bluntness_for_wind").forGetter(arg0_m86bb89b729fd3694 -> arg0_m86bb89b729fd3694.minBluntnessForWind)
         )
         .apply(arg0_m099f33debd190163, LargeDripstoneConfiguration::new)
   );
   public final int floorToCeilingSearchRange;
   public final IntProvider columnRadius;
   public final FloatProvider heightScale;
   public final float maxColumnRadiusToCaveHeightRatio;
   public final FloatProvider stalactiteBluntness;
   public final FloatProvider stalagmiteBluntness;
   public final FloatProvider windSpeed;
   public final int minRadiusForWind;
   public final float minBluntnessForWind;

   public LargeDripstoneConfiguration(
      int arg0_me25ed4ca97bf29f1,
      IntProvider arg1_me25ed4ca97bf29f1,
      FloatProvider arg2_me25ed4ca97bf29f1,
      float arg3_me25ed4ca97bf29f1,
      FloatProvider arg4_me25ed4ca97bf29f1,
      FloatProvider arg5_me25ed4ca97bf29f1,
      FloatProvider arg6_me25ed4ca97bf29f1,
      int arg7_me25ed4ca97bf29f1,
      float arg8_me25ed4ca97bf29f1
   ) {
      this.floorToCeilingSearchRange = arg0_me25ed4ca97bf29f1;
      this.columnRadius = arg1_me25ed4ca97bf29f1;
      this.heightScale = arg2_me25ed4ca97bf29f1;
      this.maxColumnRadiusToCaveHeightRatio = arg3_me25ed4ca97bf29f1;
      this.stalactiteBluntness = arg4_me25ed4ca97bf29f1;
      this.stalagmiteBluntness = arg5_me25ed4ca97bf29f1;
      this.windSpeed = arg6_me25ed4ca97bf29f1;
      this.minRadiusForWind = arg7_me25ed4ca97bf29f1;
      this.minBluntnessForWind = arg8_me25ed4ca97bf29f1;
   }
}

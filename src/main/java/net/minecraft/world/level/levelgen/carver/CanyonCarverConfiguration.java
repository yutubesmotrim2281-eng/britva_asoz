package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class CanyonCarverConfiguration extends CarverConfiguration {
   public static final Codec<CanyonCarverConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_mc460bf0d8939a3c5 -> arg0_mc460bf0d8939a3c5.group(
            CarverConfiguration.CODEC.forGetter(arg0_m68222720e77eddb1 -> arg0_m68222720e77eddb1),
            FloatProvider.CODEC.fieldOf("vertical_rotation").forGetter(arg0_m997c10233017a7b4 -> arg0_m997c10233017a7b4.verticalRotation),
            CanyonCarverConfiguration.CanyonShapeConfiguration.CODEC.fieldOf("shape").forGetter(arg0_me7938ad1f45438e9 -> arg0_me7938ad1f45438e9.shape)
         )
         .apply(arg0_mc460bf0d8939a3c5, CanyonCarverConfiguration::new)
   );
   public final FloatProvider verticalRotation;
   public final CanyonCarverConfiguration.CanyonShapeConfiguration shape;

   public CanyonCarverConfiguration(
      float arg0_mf47e07ae0ed5b20d,
      HeightProvider arg1_mf47e07ae0ed5b20d,
      FloatProvider arg2_mf47e07ae0ed5b20d,
      VerticalAnchor arg3_mf47e07ae0ed5b20d,
      CarverDebugSettings arg4_mf47e07ae0ed5b20d,
      HolderSet<Block> arg5_mf47e07ae0ed5b20d,
      FloatProvider arg6_mf47e07ae0ed5b20d,
      CanyonCarverConfiguration.CanyonShapeConfiguration arg7_mf47e07ae0ed5b20d
   ) {
      super(arg0_mf47e07ae0ed5b20d, arg1_mf47e07ae0ed5b20d, arg2_mf47e07ae0ed5b20d, arg3_mf47e07ae0ed5b20d, arg4_mf47e07ae0ed5b20d, arg5_mf47e07ae0ed5b20d);
      this.verticalRotation = arg6_mf47e07ae0ed5b20d;
      this.shape = arg7_mf47e07ae0ed5b20d;
   }

   public CanyonCarverConfiguration(
      CarverConfiguration arg0_m027a00e62722a040,
      FloatProvider arg1_m027a00e62722a040,
      CanyonCarverConfiguration.CanyonShapeConfiguration arg2_m027a00e62722a040
   ) {
      this(
         arg0_m027a00e62722a040.probability,
         arg0_m027a00e62722a040.y,
         arg0_m027a00e62722a040.yScale,
         arg0_m027a00e62722a040.lavaLevel,
         arg0_m027a00e62722a040.debugSettings,
         arg0_m027a00e62722a040.replaceable,
         arg1_m027a00e62722a040,
         arg2_m027a00e62722a040
      );
   }

   public static class CanyonShapeConfiguration {
      public static final Codec<CanyonCarverConfiguration.CanyonShapeConfiguration> CODEC = RecordCodecBuilder.create(
         arg0_m55147c2d1797695c -> arg0_m55147c2d1797695c.group(
               FloatProvider.CODEC.fieldOf("distance_factor").forGetter(arg0_m1e720aa78a2beab2 -> arg0_m1e720aa78a2beab2.distanceFactor),
               FloatProvider.CODEC.fieldOf("thickness").forGetter(arg0_m66e74a36ce541e32 -> arg0_m66e74a36ce541e32.thickness),
               ExtraCodecs.NON_NEGATIVE_INT.fieldOf("width_smoothness").forGetter(arg0_mf2774dbf81cbeab1 -> arg0_mf2774dbf81cbeab1.widthSmoothness),
               FloatProvider.CODEC.fieldOf("horizontal_radius_factor").forGetter(arg0_me01dbc451bc76639 -> arg0_me01dbc451bc76639.horizontalRadiusFactor),
               Codec.FLOAT.fieldOf("vertical_radius_default_factor").forGetter(arg0_m5d7c860f2527ff4a -> arg0_m5d7c860f2527ff4a.verticalRadiusDefaultFactor),
               Codec.FLOAT.fieldOf("vertical_radius_center_factor").forGetter(arg0_m36d63b3b9b14290b -> arg0_m36d63b3b9b14290b.verticalRadiusCenterFactor)
            )
            .apply(arg0_m55147c2d1797695c, CanyonCarverConfiguration.CanyonShapeConfiguration::new)
      );
      public final FloatProvider distanceFactor;
      public final FloatProvider thickness;
      public final int widthSmoothness;
      public final FloatProvider horizontalRadiusFactor;
      public final float verticalRadiusDefaultFactor;
      public final float verticalRadiusCenterFactor;

      public CanyonShapeConfiguration(
         FloatProvider arg0_m6ef30711b013f9b8,
         FloatProvider arg1_m6ef30711b013f9b8,
         int arg2_m6ef30711b013f9b8,
         FloatProvider arg3_m6ef30711b013f9b8,
         float arg4_m6ef30711b013f9b8,
         float arg5_m6ef30711b013f9b8
      ) {
         this.widthSmoothness = arg2_m6ef30711b013f9b8;
         this.horizontalRadiusFactor = arg3_m6ef30711b013f9b8;
         this.verticalRadiusDefaultFactor = arg4_m6ef30711b013f9b8;
         this.verticalRadiusCenterFactor = arg5_m6ef30711b013f9b8;
         this.distanceFactor = arg0_m6ef30711b013f9b8;
         this.thickness = arg1_m6ef30711b013f9b8;
      }
   }
}

package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class GeodeLayerSettings {
   private static final Codec<Double> LAYER_RANGE = Codec.doubleRange(0.01, 50.0);
   public static final Codec<GeodeLayerSettings> CODEC = RecordCodecBuilder.create(
      arg0_m5e3a322c3e09df0d -> arg0_m5e3a322c3e09df0d.group(
            LAYER_RANGE.fieldOf("filling").orElse(1.7).forGetter(arg0_meea4e5c5bd96eea6 -> arg0_meea4e5c5bd96eea6.filling),
            LAYER_RANGE.fieldOf("inner_layer").orElse(2.2).forGetter(arg0_m9b50aeb565021760 -> arg0_m9b50aeb565021760.innerLayer),
            LAYER_RANGE.fieldOf("middle_layer").orElse(3.2).forGetter(arg0_m3e9851bac9722d2f -> arg0_m3e9851bac9722d2f.middleLayer),
            LAYER_RANGE.fieldOf("outer_layer").orElse(4.2).forGetter(arg0_m20b0d9b134520a48 -> arg0_m20b0d9b134520a48.outerLayer)
         )
         .apply(arg0_m5e3a322c3e09df0d, GeodeLayerSettings::new)
   );
   public final double filling;
   public final double innerLayer;
   public final double middleLayer;
   public final double outerLayer;

   public GeodeLayerSettings(double arg0_maae08b440cfbabb0, double arg1_maae08b440cfbabb0, double arg2_maae08b440cfbabb0, double arg3_maae08b440cfbabb0) {
      this.filling = arg0_maae08b440cfbabb0;
      this.innerLayer = arg1_maae08b440cfbabb0;
      this.middleLayer = arg2_maae08b440cfbabb0;
      this.outerLayer = arg3_maae08b440cfbabb0;
   }
}

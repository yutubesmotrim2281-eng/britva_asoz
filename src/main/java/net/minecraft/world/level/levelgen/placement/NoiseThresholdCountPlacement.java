package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

public class NoiseThresholdCountPlacement extends RepeatingPlacement {
   public static final MapCodec<NoiseThresholdCountPlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me3437381a65e42dc -> arg0_me3437381a65e42dc.group(
            Codec.DOUBLE.fieldOf("noise_level").forGetter(arg0_m35afc9f1acf10bbf -> arg0_m35afc9f1acf10bbf.noiseLevel),
            Codec.INT.fieldOf("below_noise").forGetter(arg0_m3f46e66ed8032646 -> arg0_m3f46e66ed8032646.belowNoise),
            Codec.INT.fieldOf("above_noise").forGetter(arg0_mbd1deb9b510dfc83 -> arg0_mbd1deb9b510dfc83.aboveNoise)
         )
         .apply(arg0_me3437381a65e42dc, NoiseThresholdCountPlacement::new)
   );
   private final double noiseLevel;
   private final int belowNoise;
   private final int aboveNoise;

   public static NoiseThresholdCountPlacement of(double arg0_ma2c9071bc8cbb8d3, int arg1_ma2c9071bc8cbb8d3, int arg2_ma2c9071bc8cbb8d3) {
      return new NoiseThresholdCountPlacement(arg0_ma2c9071bc8cbb8d3, arg1_ma2c9071bc8cbb8d3, arg2_ma2c9071bc8cbb8d3);
   }

   @Override
   protected int count(RandomSource arg0_m918d93f7701f859f, BlockPos arg1_m918d93f7701f859f) {
      double local3_1_m918d93f7701f859f = Biome.BIOME_INFO_NOISE.getValue(arg1_m918d93f7701f859f.getX() / 200.0, arg1_m918d93f7701f859f.getZ() / 200.0, false);
      return local3_1_m918d93f7701f859f < this.noiseLevel ? this.belowNoise : this.aboveNoise;
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.NOISE_THRESHOLD_COUNT;
   }

   private NoiseThresholdCountPlacement(double arg0_m781ac0b1b912eb54, int arg1_m781ac0b1b912eb54, int arg2_m781ac0b1b912eb54) {
      this.noiseLevel = arg0_m781ac0b1b912eb54;
      this.belowNoise = arg1_m781ac0b1b912eb54;
      this.aboveNoise = arg2_m781ac0b1b912eb54;
   }
}

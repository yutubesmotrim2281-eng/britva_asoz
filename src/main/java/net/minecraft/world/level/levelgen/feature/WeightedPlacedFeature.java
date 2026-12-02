package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class WeightedPlacedFeature {
   public static final Codec<WeightedPlacedFeature> CODEC = RecordCodecBuilder.create(
      arg0_m341da9f7fadc1252 -> arg0_m341da9f7fadc1252.group(
            PlacedFeature.CODEC.fieldOf("feature").forGetter(arg0_m622e3c9adcdb8e5d -> arg0_m622e3c9adcdb8e5d.feature),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(arg0_m278049ea4909bfa0 -> arg0_m278049ea4909bfa0.chance)
         )
         .apply(arg0_m341da9f7fadc1252, WeightedPlacedFeature::new)
   );
   public final Holder<PlacedFeature> feature;
   public final float chance;

   public boolean place(
      WorldGenLevel arg0_m549ff670af794a68, ChunkGenerator arg1_m549ff670af794a68, RandomSource arg2_m549ff670af794a68, BlockPos arg3_m549ff670af794a68
   ) {
      return this.feature.value().place(arg0_m549ff670af794a68, arg1_m549ff670af794a68, arg2_m549ff670af794a68, arg3_m549ff670af794a68);
   }

   public WeightedPlacedFeature(Holder<PlacedFeature> arg0_me4074a46ffc054bc, float arg1_me4074a46ffc054bc) {
      this.feature = arg0_me4074a46ffc054bc;
      this.chance = arg1_me4074a46ffc054bc;
   }
}

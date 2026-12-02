package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;

public class LayerConfiguration implements FeatureConfiguration {
   public static final Codec<LayerConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_m3baf633a3082f823 -> arg0_m3baf633a3082f823.group(
            Codec.intRange(0, DimensionType.Y_SIZE).fieldOf("height").forGetter(arg0_m8f594bf29663d15b -> arg0_m8f594bf29663d15b.height),
            BlockState.CODEC.fieldOf("state").forGetter(arg0_meff54c6a8b846106 -> arg0_meff54c6a8b846106.state)
         )
         .apply(arg0_m3baf633a3082f823, LayerConfiguration::new)
   );
   public final int height;
   public final BlockState state;

   public LayerConfiguration(int arg0_m03b1f88e87bea3a0, BlockState arg1_m03b1f88e87bea3a0) {
      this.height = arg0_m03b1f88e87bea3a0;
      this.state = arg1_m03b1f88e87bea3a0;
   }
}

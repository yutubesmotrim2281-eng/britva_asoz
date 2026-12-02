package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;

public class SpringConfiguration implements FeatureConfiguration {
   public static final Codec<SpringConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_me5a234bd222a3282 -> arg0_me5a234bd222a3282.group(
            FluidState.CODEC.fieldOf("state").forGetter(arg0_m370cba77bb365a50 -> arg0_m370cba77bb365a50.state),
            Codec.BOOL.fieldOf("requires_block_below").orElse(true).forGetter(arg0_m5b1c16a2eeef3409 -> arg0_m5b1c16a2eeef3409.requiresBlockBelow),
            Codec.INT.fieldOf("rock_count").orElse(4).forGetter(arg0_me5b76d03092012f2 -> arg0_me5b76d03092012f2.rockCount),
            Codec.INT.fieldOf("hole_count").orElse(1).forGetter(arg0_m1113e97ab123c0f0 -> arg0_m1113e97ab123c0f0.holeCount),
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("valid_blocks").forGetter(arg0_m8fd73467b97edf7f -> arg0_m8fd73467b97edf7f.validBlocks)
         )
         .apply(arg0_me5a234bd222a3282, SpringConfiguration::new)
   );
   public final FluidState state;
   public final boolean requiresBlockBelow;
   public final int rockCount;
   public final int holeCount;
   public final HolderSet<Block> validBlocks;

   public SpringConfiguration(
      FluidState arg0_mca9a56ab0adccf53,
      boolean arg1_mca9a56ab0adccf53,
      int arg2_mca9a56ab0adccf53,
      int arg3_mca9a56ab0adccf53,
      HolderSet<Block> arg4_mca9a56ab0adccf53
   ) {
      this.state = arg0_mca9a56ab0adccf53;
      this.requiresBlockBelow = arg1_mca9a56ab0adccf53;
      this.rockCount = arg2_mca9a56ab0adccf53;
      this.holeCount = arg3_mca9a56ab0adccf53;
      this.validBlocks = arg4_mca9a56ab0adccf53;
   }
}

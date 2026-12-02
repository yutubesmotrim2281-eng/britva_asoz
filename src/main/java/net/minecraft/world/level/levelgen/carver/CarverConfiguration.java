package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class CarverConfiguration extends ProbabilityFeatureConfiguration {
   public static final MapCodec<CarverConfiguration> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mb63075b282226afc -> arg0_mb63075b282226afc.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(arg0_mc2ba2327646d6e8f -> arg0_mc2ba2327646d6e8f.probability),
            HeightProvider.CODEC.fieldOf("y").forGetter(arg0_me2b50448e03516ac -> arg0_me2b50448e03516ac.y),
            FloatProvider.CODEC.fieldOf("yScale").forGetter(arg0_m5e702c9d684109e9 -> arg0_m5e702c9d684109e9.yScale),
            VerticalAnchor.CODEC.fieldOf("lava_level").forGetter(arg0_mdf0afcc6d0aee087 -> arg0_mdf0afcc6d0aee087.lavaLevel),
            CarverDebugSettings.CODEC
               .optionalFieldOf("debug_settings", CarverDebugSettings.DEFAULT)
               .forGetter(arg0_m61a9ff6423d5493e -> arg0_m61a9ff6423d5493e.debugSettings),
            RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replaceable").forGetter(arg0_m1ab39106ce248192 -> arg0_m1ab39106ce248192.replaceable)
         )
         .apply(arg0_mb63075b282226afc, CarverConfiguration::new)
   );
   public final HeightProvider y;
   public final FloatProvider yScale;
   public final VerticalAnchor lavaLevel;
   public final CarverDebugSettings debugSettings;
   public final HolderSet<Block> replaceable;

   public CarverConfiguration(
      float arg0_m534a76876090ef57,
      HeightProvider arg1_m534a76876090ef57,
      FloatProvider arg2_m534a76876090ef57,
      VerticalAnchor arg3_m534a76876090ef57,
      CarverDebugSettings arg4_m534a76876090ef57,
      HolderSet<Block> arg5_m534a76876090ef57
   ) {
      super(arg0_m534a76876090ef57);
      this.y = arg1_m534a76876090ef57;
      this.yScale = arg2_m534a76876090ef57;
      this.lavaLevel = arg3_m534a76876090ef57;
      this.debugSettings = arg4_m534a76876090ef57;
      this.replaceable = arg5_m534a76876090ef57;
   }
}

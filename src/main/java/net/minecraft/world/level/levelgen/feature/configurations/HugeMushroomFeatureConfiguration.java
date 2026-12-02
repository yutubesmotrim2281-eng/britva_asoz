package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class HugeMushroomFeatureConfiguration implements FeatureConfiguration {
   public static final Codec<HugeMushroomFeatureConfiguration> CODEC = RecordCodecBuilder.create(
      arg0_mf6c9bf46cadf93b8 -> arg0_mf6c9bf46cadf93b8.group(
            BlockStateProvider.CODEC.fieldOf("cap_provider").forGetter(arg0_mcd5e6eb8411abf0b -> arg0_mcd5e6eb8411abf0b.capProvider),
            BlockStateProvider.CODEC.fieldOf("stem_provider").forGetter(arg0_m577ac787ecff1567 -> arg0_m577ac787ecff1567.stemProvider),
            Codec.INT.fieldOf("foliage_radius").orElse(2).forGetter(arg0_m5b332708b178e60a -> arg0_m5b332708b178e60a.foliageRadius)
         )
         .apply(arg0_mf6c9bf46cadf93b8, HugeMushroomFeatureConfiguration::new)
   );
   public final BlockStateProvider capProvider;
   public final BlockStateProvider stemProvider;
   public final int foliageRadius;

   public HugeMushroomFeatureConfiguration(BlockStateProvider arg0_ma631e42a5621241e, BlockStateProvider arg1_ma631e42a5621241e, int arg2_ma631e42a5621241e) {
      this.capProvider = arg0_ma631e42a5621241e;
      this.stemProvider = arg1_ma631e42a5621241e;
      this.foliageRadius = arg2_ma631e42a5621241e;
   }
}

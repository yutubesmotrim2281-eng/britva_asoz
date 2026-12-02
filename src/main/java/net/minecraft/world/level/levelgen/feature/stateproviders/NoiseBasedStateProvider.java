package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.Products.P3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public abstract class NoiseBasedStateProvider extends BlockStateProvider {
   protected final long seed;
   protected final NormalNoise.NoiseParameters parameters;
   protected final float scale;
   protected final NormalNoise noise;

   protected NoiseBasedStateProvider(long arg0_m186fc67762915d3b, NormalNoise.NoiseParameters arg1_m186fc67762915d3b, float arg2_m186fc67762915d3b) {
      this.seed = arg0_m186fc67762915d3b;
      this.parameters = arg1_m186fc67762915d3b;
      this.scale = arg2_m186fc67762915d3b;
      this.noise = NormalNoise.create(new WorldgenRandom(new LegacyRandomSource(arg0_m186fc67762915d3b)), arg1_m186fc67762915d3b);
   }

   protected static <P extends NoiseBasedStateProvider> P3<Mu<P>, Long, NormalNoise.NoiseParameters, Float> noiseCodec(Instance<P> arg0_m19e44789c20b0bc6) {
      return arg0_m19e44789c20b0bc6.group(
         Codec.LONG.fieldOf("seed").forGetter(arg0_m1c1b87b1a2402ff2 -> arg0_m1c1b87b1a2402ff2.seed),
         NormalNoise.NoiseParameters.DIRECT_CODEC.fieldOf("noise").forGetter(arg0_mf352976b94b2dac7 -> arg0_mf352976b94b2dac7.parameters),
         ExtraCodecs.POSITIVE_FLOAT.fieldOf("scale").forGetter(arg0_mca48302f54d825e6 -> arg0_mca48302f54d825e6.scale)
      );
   }

   protected double getNoiseValue(BlockPos arg0_meaeb26193ded0fbe, double arg1_meaeb26193ded0fbe) {
      return this.noise
         .getValue(
            arg0_meaeb26193ded0fbe.getX() * arg1_meaeb26193ded0fbe,
            arg0_meaeb26193ded0fbe.getY() * arg1_meaeb26193ded0fbe,
            arg0_meaeb26193ded0fbe.getZ() * arg1_meaeb26193ded0fbe
         );
   }
}

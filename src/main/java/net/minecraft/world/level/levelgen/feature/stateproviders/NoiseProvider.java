package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.datafixers.Products.P4;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseProvider extends NoiseBasedStateProvider {
   public static final MapCodec<NoiseProvider> CODEC = RecordCodecBuilder.mapCodec(
      arg0_me562feb0c81f290d -> noiseProviderCodec(arg0_me562feb0c81f290d).apply(arg0_me562feb0c81f290d, NoiseProvider::new)
   );
   protected final List<BlockState> states;

   @Override
   protected BlockStateProviderType<?> type() {
      return BlockStateProviderType.NOISE_PROVIDER;
   }

   @Override
   public BlockState getState(RandomSource arg0_m62d4c436ca0365e8, BlockPos arg1_m62d4c436ca0365e8) {
      return this.getRandomState(this.states, arg1_m62d4c436ca0365e8, this.scale);
   }

   protected BlockState getRandomState(List<BlockState> arg0_m7cc6723920c26d31, double arg1_m7cc6723920c26d31) {
      double local4_1_m7cc6723920c26d31 = Mth.clamp((1.0 + arg1_m7cc6723920c26d31) / 2.0, 0.0, 0.9999);
      return arg0_m7cc6723920c26d31.get((int)(local4_1_m7cc6723920c26d31 * arg0_m7cc6723920c26d31.size()));
   }

   protected BlockState getRandomState(List<BlockState> arg0_m3a26f996625104cf, BlockPos arg1_m3a26f996625104cf, double arg2_m3a26f996625104cf) {
      double local5_1_m3a26f996625104cf = this.getNoiseValue(arg1_m3a26f996625104cf, arg2_m3a26f996625104cf);
      return this.getRandomState(arg0_m3a26f996625104cf, local5_1_m3a26f996625104cf);
   }

   protected static <P extends NoiseProvider> P4<Mu<P>, Long, NormalNoise.NoiseParameters, Float, List<BlockState>> noiseProviderCodec(
      Instance<P> arg0_m2cb8c562117a7986
   ) {
      return noiseCodec(arg0_m2cb8c562117a7986)
         .and(ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("states").forGetter(arg0_m9883215bc9fc6627 -> arg0_m9883215bc9fc6627.states));
   }

   public NoiseProvider(
      long arg0_m614f2c64655b486d, NormalNoise.NoiseParameters arg1_m614f2c64655b486d, float arg2_m614f2c64655b486d, List<BlockState> arg3_m614f2c64655b486d
   ) {
      super(arg0_m614f2c64655b486d, arg1_m614f2c64655b486d, arg2_m614f2c64655b486d);
      this.states = arg3_m614f2c64655b486d;
   }
}

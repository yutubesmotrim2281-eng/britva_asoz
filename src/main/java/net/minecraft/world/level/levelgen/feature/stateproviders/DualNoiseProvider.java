package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class DualNoiseProvider extends NoiseProvider {
   public static final MapCodec<DualNoiseProvider> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mac58ac3b847826ca -> arg0_mac58ac3b847826ca.group(
            InclusiveRange.codec(Codec.INT, 1, 64).fieldOf("variety").forGetter(arg0_m2431a6d85100bf18 -> arg0_m2431a6d85100bf18.variety),
            NormalNoise.NoiseParameters.DIRECT_CODEC.fieldOf("slow_noise").forGetter(arg0_m1e2c14618aec7593 -> arg0_m1e2c14618aec7593.slowNoiseParameters),
            ExtraCodecs.POSITIVE_FLOAT.fieldOf("slow_scale").forGetter(arg0_md09525ab70fc2a01 -> arg0_md09525ab70fc2a01.slowScale)
         )
         .and(noiseProviderCodec(arg0_mac58ac3b847826ca))
         .apply(arg0_mac58ac3b847826ca, DualNoiseProvider::new)
   );
   private final InclusiveRange<Integer> variety;
   private final NormalNoise.NoiseParameters slowNoiseParameters;
   private final float slowScale;
   private final NormalNoise slowNoise;

   public DualNoiseProvider(
      InclusiveRange<Integer> arg0_me074372c92561ef5,
      NormalNoise.NoiseParameters arg1_me074372c92561ef5,
      float arg2_me074372c92561ef5,
      long arg3_me074372c92561ef5,
      NormalNoise.NoiseParameters arg4_me074372c92561ef5,
      float arg5_me074372c92561ef5,
      List<BlockState> arg6_me074372c92561ef5
   ) {
      super(arg3_me074372c92561ef5, arg4_me074372c92561ef5, arg5_me074372c92561ef5, arg6_me074372c92561ef5);
      this.variety = arg0_me074372c92561ef5;
      this.slowNoiseParameters = arg1_me074372c92561ef5;
      this.slowScale = arg2_me074372c92561ef5;
      this.slowNoise = NormalNoise.create(new WorldgenRandom(new LegacyRandomSource(arg3_me074372c92561ef5)), arg1_me074372c92561ef5);
   }

   protected double getSlowNoiseValue(BlockPos arg0_mcea97e82eb7b8512) {
      return this.slowNoise
         .getValue(
            arg0_mcea97e82eb7b8512.getX() * this.slowScale, arg0_mcea97e82eb7b8512.getY() * this.slowScale, arg0_mcea97e82eb7b8512.getZ() * this.slowScale
         );
   }

   @Override
   protected BlockStateProviderType<?> type() {
      return BlockStateProviderType.DUAL_NOISE_PROVIDER;
   }

   @Override
   public BlockState getState(RandomSource arg0_mb9814f08972f5a51, BlockPos arg1_mb9814f08972f5a51) {
      double local3_1_mb9814f08972f5a51 = this.getSlowNoiseValue(arg1_mb9814f08972f5a51);
      int local5_2_mb9814f08972f5a51 = (int)Mth.clampedMap(
         local3_1_mb9814f08972f5a51, -1.0, 1.0, this.variety.minInclusive().intValue(), this.variety.maxInclusive() + 1
      );
      List<BlockState> local6_3_mb9814f08972f5a51 = Lists.newArrayListWithCapacity(local5_2_mb9814f08972f5a51);

      for (int local7_4_mb9814f08972f5a51 = 0; local7_4_mb9814f08972f5a51 < local5_2_mb9814f08972f5a51; local7_4_mb9814f08972f5a51++) {
         local6_3_mb9814f08972f5a51.add(
            this.getRandomState(
               this.states, this.getSlowNoiseValue(arg1_mb9814f08972f5a51.offset(local7_4_mb9814f08972f5a51 * 54545, 0, local7_4_mb9814f08972f5a51 * 34234))
            )
         );
      }

      return this.getRandomState(local6_3_mb9814f08972f5a51, arg1_mb9814f08972f5a51, this.scale);
   }
}

package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoiseThresholdProvider extends NoiseBasedStateProvider {
   public static final MapCodec<NoiseThresholdProvider> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m3508f968c4f852f6 -> noiseCodec(arg0_m3508f968c4f852f6)
         .and(
            arg0_m3508f968c4f852f6.group(
               Codec.floatRange(-1.0F, 1.0F).fieldOf("threshold").forGetter(arg0_m5de5d5b4b937ac6b -> arg0_m5de5d5b4b937ac6b.threshold),
               Codec.floatRange(0.0F, 1.0F).fieldOf("high_chance").forGetter(arg0_m1a115e44643fb2e3 -> arg0_m1a115e44643fb2e3.highChance),
               BlockState.CODEC.fieldOf("default_state").forGetter(arg0_meec32052cac641c0 -> arg0_meec32052cac641c0.defaultState),
               ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf()).fieldOf("low_states").forGetter(arg0_mebccc5ed63cb7fa4 -> arg0_mebccc5ed63cb7fa4.lowStates),
               ExtraCodecs.nonEmptyList(BlockState.CODEC.listOf())
                  .fieldOf("high_states")
                  .forGetter(arg0_m1ed9b68a0560850b -> arg0_m1ed9b68a0560850b.highStates)
            )
         )
         .apply(arg0_m3508f968c4f852f6, NoiseThresholdProvider::new)
   );
   private final float threshold;
   private final float highChance;
   private final BlockState defaultState;
   private final List<BlockState> lowStates;
   private final List<BlockState> highStates;

   @Override
   protected BlockStateProviderType<?> type() {
      return BlockStateProviderType.NOISE_THRESHOLD_PROVIDER;
   }

   public NoiseThresholdProvider(
      long arg0_mcc5eb1543a9d857d,
      NormalNoise.NoiseParameters arg1_mcc5eb1543a9d857d,
      float arg2_mcc5eb1543a9d857d,
      float arg3_mcc5eb1543a9d857d,
      float arg4_mcc5eb1543a9d857d,
      BlockState arg5_mcc5eb1543a9d857d,
      List<BlockState> arg6_mcc5eb1543a9d857d,
      List<BlockState> arg7_mcc5eb1543a9d857d
   ) {
      super(arg0_mcc5eb1543a9d857d, arg1_mcc5eb1543a9d857d, arg2_mcc5eb1543a9d857d);
      this.threshold = arg3_mcc5eb1543a9d857d;
      this.highChance = arg4_mcc5eb1543a9d857d;
      this.defaultState = arg5_mcc5eb1543a9d857d;
      this.lowStates = arg6_mcc5eb1543a9d857d;
      this.highStates = arg7_mcc5eb1543a9d857d;
   }

   @Override
   public BlockState getState(RandomSource arg0_mac22ac459685199e, BlockPos arg1_mac22ac459685199e) {
      double local3_1_mac22ac459685199e = this.getNoiseValue(arg1_mac22ac459685199e, this.scale);
      if (local3_1_mac22ac459685199e < this.threshold) {
         return Util.getRandom(this.lowStates, arg0_mac22ac459685199e);
      } else {
         return arg0_mac22ac459685199e.nextFloat() < this.highChance ? Util.getRandom(this.highStates, arg0_mac22ac459685199e) : this.defaultState;
      }
   }
}

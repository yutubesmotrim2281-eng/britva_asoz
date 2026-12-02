package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.util.VisibleForDebug;

public class MultiNoiseBiomeSource extends BiomeSource {
   private static final MapCodec<Holder<Biome>> ENTRY_CODEC = Biome.CODEC.fieldOf("biome");
   public static final MapCodec<Climate.ParameterList<Holder<Biome>>> DIRECT_CODEC = Climate.ParameterList.codec(ENTRY_CODEC).fieldOf("biomes");
   private static final MapCodec<Holder<MultiNoiseBiomeSourceParameterList>> PRESET_CODEC = MultiNoiseBiomeSourceParameterList.CODEC
      .fieldOf("preset")
      .withLifecycle(Lifecycle.stable());
   public static final MapCodec<MultiNoiseBiomeSource> CODEC = Codec.mapEither(DIRECT_CODEC, PRESET_CODEC)
      .xmap(MultiNoiseBiomeSource::new, arg0_mbb0714d05ab6b801 -> arg0_mbb0714d05ab6b801.parameters);
   private final Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters;

   @Override
   public void addDebugInfo(List<String> arg0_m32c0f08eb32a5c9c, BlockPos arg1_m32c0f08eb32a5c9c, Climate.Sampler arg2_m32c0f08eb32a5c9c) {
      int local4_1_m32c0f08eb32a5c9c = QuartPos.fromBlock(arg1_m32c0f08eb32a5c9c.getX());
      int local5_2_m32c0f08eb32a5c9c = QuartPos.fromBlock(arg1_m32c0f08eb32a5c9c.getY());
      int local6_3_m32c0f08eb32a5c9c = QuartPos.fromBlock(arg1_m32c0f08eb32a5c9c.getZ());
      Climate.TargetPoint local7_4_m32c0f08eb32a5c9c = arg2_m32c0f08eb32a5c9c.sample(
         local4_1_m32c0f08eb32a5c9c, local5_2_m32c0f08eb32a5c9c, local6_3_m32c0f08eb32a5c9c
      );
      float local8_5_m32c0f08eb32a5c9c = Climate.unquantizeCoord(local7_4_m32c0f08eb32a5c9c.continentalness());
      float local9_6_m32c0f08eb32a5c9c = Climate.unquantizeCoord(local7_4_m32c0f08eb32a5c9c.erosion());
      float local10_7_m32c0f08eb32a5c9c = Climate.unquantizeCoord(local7_4_m32c0f08eb32a5c9c.temperature());
      float local11_8_m32c0f08eb32a5c9c = Climate.unquantizeCoord(local7_4_m32c0f08eb32a5c9c.humidity());
      float local12_9_m32c0f08eb32a5c9c = Climate.unquantizeCoord(local7_4_m32c0f08eb32a5c9c.weirdness());
      double local13_10_m32c0f08eb32a5c9c = NoiseRouterData.peaksAndValleys(local12_9_m32c0f08eb32a5c9c);
      OverworldBiomeBuilder local15_11_m32c0f08eb32a5c9c = new OverworldBiomeBuilder();
      arg0_m32c0f08eb32a5c9c.add(
         "Biome builder PV: "
            + OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(local13_10_m32c0f08eb32a5c9c)
            + " C: "
            + local15_11_m32c0f08eb32a5c9c.getDebugStringForContinentalness(local8_5_m32c0f08eb32a5c9c)
            + " E: "
            + local15_11_m32c0f08eb32a5c9c.getDebugStringForErosion(local9_6_m32c0f08eb32a5c9c)
            + " T: "
            + local15_11_m32c0f08eb32a5c9c.getDebugStringForTemperature(local10_7_m32c0f08eb32a5c9c)
            + " H: "
            + local15_11_m32c0f08eb32a5c9c.getDebugStringForHumidity(local11_8_m32c0f08eb32a5c9c)
      );
   }

   @Override
   protected MapCodec<? extends BiomeSource> codec() {
      return CODEC;
   }

   private Climate.ParameterList<Holder<Biome>> parameters() {
      return this.parameters.map(arg0_m68e4c82c37345241 -> arg0_m68e4c82c37345241, arg0_m62968969976550b0 -> arg0_m62968969976550b0.value().parameters());
   }

   public static MultiNoiseBiomeSource createFromPreset(Holder<MultiNoiseBiomeSourceParameterList> arg0_m4929536efd6a97d4) {
      return new MultiNoiseBiomeSource(Either.right(arg0_m4929536efd6a97d4));
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return this.parameters().values().stream().map(Pair::getSecond);
   }

   @Override
   public Holder<Biome> getNoiseBiome(
      int arg0_mea043142fe47185a, int arg1_mea043142fe47185a, int arg2_mea043142fe47185a, Climate.Sampler arg3_mea043142fe47185a
   ) {
      return this.getNoiseBiome(arg3_mea043142fe47185a.sample(arg0_mea043142fe47185a, arg1_mea043142fe47185a, arg2_mea043142fe47185a));
   }

   @net.minecraft.util.VisibleForDebug
   public Holder<Biome> getNoiseBiome(Climate.TargetPoint arg0_me65dc1898e758de0) {
      return this.parameters().findValue(arg0_me65dc1898e758de0);
   }

   private MultiNoiseBiomeSource(Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> arg0_m03c088a36e8b8088) {
      this.parameters = arg0_m03c088a36e8b8088;
   }

   public boolean stable(ResourceKey<MultiNoiseBiomeSourceParameterList> arg0_m994833738b5e162b) {
      Optional<Holder<MultiNoiseBiomeSourceParameterList>> local2_1_m994833738b5e162b = this.parameters.right();
      return local2_1_m994833738b5e162b.isPresent() && local2_1_m994833738b5e162b.get().is(arg0_m994833738b5e162b);
   }

   public static MultiNoiseBiomeSource createFromList(Climate.ParameterList<Holder<Biome>> arg0_me6144bc71193e8c2) {
      return new MultiNoiseBiomeSource(Either.left(arg0_me6144bc71193e8c2));
   }
}

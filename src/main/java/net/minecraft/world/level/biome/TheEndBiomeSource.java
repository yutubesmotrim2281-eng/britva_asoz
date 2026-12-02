package net.minecraft.world.level.biome;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.levelgen.DensityFunction;

public class TheEndBiomeSource extends BiomeSource {
   public static final MapCodec<TheEndBiomeSource> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m2c2d3f4d20beb79f -> arg0_m2c2d3f4d20beb79f.group(
            RegistryOps.retrieveElement(Biomes.THE_END),
            RegistryOps.retrieveElement(Biomes.END_HIGHLANDS),
            RegistryOps.retrieveElement(Biomes.END_MIDLANDS),
            RegistryOps.retrieveElement(Biomes.SMALL_END_ISLANDS),
            RegistryOps.retrieveElement(Biomes.END_BARRENS)
         )
         .apply(arg0_m2c2d3f4d20beb79f, arg0_m2c2d3f4d20beb79f.stable(TheEndBiomeSource::new))
   );
   private final Holder<Biome> end;
   private final Holder<Biome> highlands;
   private final Holder<Biome> midlands;
   private final Holder<Biome> islands;
   private final Holder<Biome> barrens;

   @Override
   protected MapCodec<? extends BiomeSource> codec() {
      return CODEC;
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return Stream.of(this.end, this.highlands, this.midlands, this.islands, this.barrens);
   }

   @Override
   public Holder<Biome> getNoiseBiome(
      int arg0_m3960fce3079c4ef6, int arg1_m3960fce3079c4ef6, int arg2_m3960fce3079c4ef6, Climate.Sampler arg3_m3960fce3079c4ef6
   ) {
      int local5_1_m3960fce3079c4ef6 = QuartPos.toBlock(arg0_m3960fce3079c4ef6);
      int local6_2_m3960fce3079c4ef6 = QuartPos.toBlock(arg1_m3960fce3079c4ef6);
      int local7_3_m3960fce3079c4ef6 = QuartPos.toBlock(arg2_m3960fce3079c4ef6);
      int local8_4_m3960fce3079c4ef6 = SectionPos.blockToSectionCoord(local5_1_m3960fce3079c4ef6);
      int local9_5_m3960fce3079c4ef6 = SectionPos.blockToSectionCoord(local7_3_m3960fce3079c4ef6);
      if ((long)local8_4_m3960fce3079c4ef6 * local8_4_m3960fce3079c4ef6 + (long)local9_5_m3960fce3079c4ef6 * local9_5_m3960fce3079c4ef6 <= 4096L) {
         return this.end;
      } else {
         int local10_7_m3960fce3079c4ef6 = (SectionPos.blockToSectionCoord(local5_1_m3960fce3079c4ef6) * 2 + 1) * 8;
         int local11_8_m3960fce3079c4ef6 = (SectionPos.blockToSectionCoord(local7_3_m3960fce3079c4ef6) * 2 + 1) * 8;
         double local12_9_m3960fce3079c4ef6 = arg3_m3960fce3079c4ef6.erosion()
            .compute(new DensityFunction.SinglePointContext(local10_7_m3960fce3079c4ef6, local6_2_m3960fce3079c4ef6, local11_8_m3960fce3079c4ef6));
         if (local12_9_m3960fce3079c4ef6 > 0.25) {
            return this.highlands;
         } else if (local12_9_m3960fce3079c4ef6 >= -0.0625) {
            return this.midlands;
         } else {
            return local12_9_m3960fce3079c4ef6 < -0.21875 ? this.islands : this.barrens;
         }
      }
   }

   public static TheEndBiomeSource create(HolderGetter<Biome> arg0_m08214dd506ae431f) {
      return new TheEndBiomeSource(
         arg0_m08214dd506ae431f.getOrThrow(Biomes.THE_END),
         arg0_m08214dd506ae431f.getOrThrow(Biomes.END_HIGHLANDS),
         arg0_m08214dd506ae431f.getOrThrow(Biomes.END_MIDLANDS),
         arg0_m08214dd506ae431f.getOrThrow(Biomes.SMALL_END_ISLANDS),
         arg0_m08214dd506ae431f.getOrThrow(Biomes.END_BARRENS)
      );
   }

   private TheEndBiomeSource(
      Holder<Biome> arg0_m453f824f4ae05f2e,
      Holder<Biome> arg1_m453f824f4ae05f2e,
      Holder<Biome> arg2_m453f824f4ae05f2e,
      Holder<Biome> arg3_m453f824f4ae05f2e,
      Holder<Biome> arg4_m453f824f4ae05f2e
   ) {
      this.end = arg0_m453f824f4ae05f2e;
      this.highlands = arg1_m453f824f4ae05f2e;
      this.midlands = arg2_m453f824f4ae05f2e;
      this.islands = arg3_m453f824f4ae05f2e;
      this.barrens = arg4_m453f824f4ae05f2e;
   }
}

package net.minecraft.world.level.biome;

import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;

public class FixedBiomeSource extends BiomeSource implements BiomeManager.NoiseBiomeSource {
   public static final MapCodec<FixedBiomeSource> CODEC = Biome.CODEC
      .fieldOf("biome")
      .xmap(FixedBiomeSource::new, arg0_m048f4f12048dc462 -> arg0_m048f4f12048dc462.biome)
      .stable();
   private final Holder<Biome> biome;

   @Override
   public Set<Holder<Biome>> getBiomesWithin(
      int arg0_ma1c07736e35aca44, int arg1_ma1c07736e35aca44, int arg2_ma1c07736e35aca44, int arg3_ma1c07736e35aca44, Climate.Sampler arg4_ma1c07736e35aca44
   ) {
      return Sets.newHashSet(Set.of(this.biome));
   }

   public FixedBiomeSource(Holder<Biome> arg0_m10e95fe6c08631dc) {
      this.biome = arg0_m10e95fe6c08631dc;
   }

   @Override
   public Holder<Biome> getNoiseBiome(
      int arg0_mb2190f201196426f, int arg1_mb2190f201196426f, int arg2_mb2190f201196426f, Climate.Sampler arg3_mb2190f201196426f
   ) {
      return this.biome;
   }

   @Nullable
   @Override
   public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(
      int arg0_mb552b5bf68ad488e,
      int arg1_mb552b5bf68ad488e,
      int arg2_mb552b5bf68ad488e,
      int arg3_mb552b5bf68ad488e,
      int arg4_mb552b5bf68ad488e,
      Predicate<Holder<Biome>> arg5_mb552b5bf68ad488e,
      RandomSource arg6_mb552b5bf68ad488e,
      boolean arg7_mb552b5bf68ad488e,
      Climate.Sampler arg8_mb552b5bf68ad488e
   ) {
      if (arg5_mb552b5bf68ad488e.test(this.biome)) {
         return arg7_mb552b5bf68ad488e
            ? Pair.of(new BlockPos(arg0_mb552b5bf68ad488e, arg1_mb552b5bf68ad488e, arg2_mb552b5bf68ad488e), this.biome)
            : Pair.of(
               new BlockPos(
                  arg0_mb552b5bf68ad488e - arg3_mb552b5bf68ad488e + arg6_mb552b5bf68ad488e.nextInt(arg3_mb552b5bf68ad488e * 2 + 1),
                  arg1_mb552b5bf68ad488e,
                  arg2_mb552b5bf68ad488e - arg3_mb552b5bf68ad488e + arg6_mb552b5bf68ad488e.nextInt(arg3_mb552b5bf68ad488e * 2 + 1)
               ),
               this.biome
            );
      } else {
         return null;
      }
   }

   @Override
   protected Stream<Holder<Biome>> collectPossibleBiomes() {
      return Stream.of(this.biome);
   }

   @Override
   protected MapCodec<? extends BiomeSource> codec() {
      return CODEC;
   }

   @Nullable
   @Override
   public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(
      BlockPos arg0_m6cbe9c49128bda26,
      int arg1_m6cbe9c49128bda26,
      int arg2_m6cbe9c49128bda26,
      int arg3_m6cbe9c49128bda26,
      Predicate<Holder<Biome>> arg4_m6cbe9c49128bda26,
      Climate.Sampler arg5_m6cbe9c49128bda26,
      LevelReader arg6_m6cbe9c49128bda26
   ) {
      return arg4_m6cbe9c49128bda26.test(this.biome) ? Pair.of(arg0_m6cbe9c49128bda26, this.biome) : null;
   }

   @Override
   public Holder<Biome> getNoiseBiome(int arg0_mdc28e0c0a8b6a2b7, int arg1_mdc28e0c0a8b6a2b7, int arg2_mdc28e0c0a8b6a2b7) {
      return this.biome;
   }
}

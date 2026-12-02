package net.minecraft.world.level.biome;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;

public abstract class BiomeSource implements BiomeResolver {
   public static final Codec<BiomeSource> CODEC = BuiltInRegistries.BIOME_SOURCE.byNameCodec().dispatchStable(BiomeSource::codec, Function.identity());
   private final Supplier<Set<Holder<Biome>>> possibleBiomes = Suppliers.memoize(
      () -> this.collectPossibleBiomes().distinct().collect(ImmutableSet.toImmutableSet())
   );

   public Set<Holder<Biome>> getBiomesWithin(
      int arg0_m4e35fe1e2aad4bdb, int arg1_m4e35fe1e2aad4bdb, int arg2_m4e35fe1e2aad4bdb, int arg3_m4e35fe1e2aad4bdb, Climate.Sampler arg4_m4e35fe1e2aad4bdb
   ) {
      int local6_1_m4e35fe1e2aad4bdb = QuartPos.fromBlock(arg0_m4e35fe1e2aad4bdb - arg3_m4e35fe1e2aad4bdb);
      int local7_2_m4e35fe1e2aad4bdb = QuartPos.fromBlock(arg1_m4e35fe1e2aad4bdb - arg3_m4e35fe1e2aad4bdb);
      int local8_3_m4e35fe1e2aad4bdb = QuartPos.fromBlock(arg2_m4e35fe1e2aad4bdb - arg3_m4e35fe1e2aad4bdb);
      int local9_4_m4e35fe1e2aad4bdb = QuartPos.fromBlock(arg0_m4e35fe1e2aad4bdb + arg3_m4e35fe1e2aad4bdb);
      int local10_5_m4e35fe1e2aad4bdb = QuartPos.fromBlock(arg1_m4e35fe1e2aad4bdb + arg3_m4e35fe1e2aad4bdb);
      int local11_6_m4e35fe1e2aad4bdb = QuartPos.fromBlock(arg2_m4e35fe1e2aad4bdb + arg3_m4e35fe1e2aad4bdb);
      int local12_7_m4e35fe1e2aad4bdb = local9_4_m4e35fe1e2aad4bdb - local6_1_m4e35fe1e2aad4bdb + 1;
      int local13_8_m4e35fe1e2aad4bdb = local10_5_m4e35fe1e2aad4bdb - local7_2_m4e35fe1e2aad4bdb + 1;
      int local14_9_m4e35fe1e2aad4bdb = local11_6_m4e35fe1e2aad4bdb - local8_3_m4e35fe1e2aad4bdb + 1;
      Set<Holder<Biome>> local15_10_m4e35fe1e2aad4bdb = Sets.newHashSet();

      for (int local16_11_m4e35fe1e2aad4bdb = 0; local16_11_m4e35fe1e2aad4bdb < local14_9_m4e35fe1e2aad4bdb; local16_11_m4e35fe1e2aad4bdb++) {
         for (int local17_12_m4e35fe1e2aad4bdb = 0; local17_12_m4e35fe1e2aad4bdb < local12_7_m4e35fe1e2aad4bdb; local17_12_m4e35fe1e2aad4bdb++) {
            for (int local18_13_m4e35fe1e2aad4bdb = 0; local18_13_m4e35fe1e2aad4bdb < local13_8_m4e35fe1e2aad4bdb; local18_13_m4e35fe1e2aad4bdb++) {
               int local19_14_m4e35fe1e2aad4bdb = local6_1_m4e35fe1e2aad4bdb + local17_12_m4e35fe1e2aad4bdb;
               int local20_15_m4e35fe1e2aad4bdb = local7_2_m4e35fe1e2aad4bdb + local18_13_m4e35fe1e2aad4bdb;
               int local21_16_m4e35fe1e2aad4bdb = local8_3_m4e35fe1e2aad4bdb + local16_11_m4e35fe1e2aad4bdb;
               local15_10_m4e35fe1e2aad4bdb.add(
                  this.getNoiseBiome(local19_14_m4e35fe1e2aad4bdb, local20_15_m4e35fe1e2aad4bdb, local21_16_m4e35fe1e2aad4bdb, arg4_m4e35fe1e2aad4bdb)
               );
            }
         }
      }

      return local15_10_m4e35fe1e2aad4bdb;
   }

   @Nullable
   public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(
      int arg0_m241b417bb3a956b5,
      int arg1_m241b417bb3a956b5,
      int arg2_m241b417bb3a956b5,
      int arg3_m241b417bb3a956b5,
      Predicate<Holder<Biome>> arg4_m241b417bb3a956b5,
      RandomSource arg5_m241b417bb3a956b5,
      Climate.Sampler arg6_m241b417bb3a956b5
   ) {
      return this.findBiomeHorizontal(
         arg0_m241b417bb3a956b5,
         arg1_m241b417bb3a956b5,
         arg2_m241b417bb3a956b5,
         arg3_m241b417bb3a956b5,
         1,
         arg4_m241b417bb3a956b5,
         arg5_m241b417bb3a956b5,
         false,
         arg6_m241b417bb3a956b5
      );
   }

   @Override
   public abstract Holder<Biome> getNoiseBiome(int var1, int var2, int var3, Climate.Sampler var4);

   public void addDebugInfo(List<String> arg0_mb6c606155221aabb, BlockPos arg1_mb6c606155221aabb, Climate.Sampler arg2_mb6c606155221aabb) {
   }

   protected abstract Stream<Holder<Biome>> collectPossibleBiomes();

   public Set<Holder<Biome>> possibleBiomes() {
      return this.possibleBiomes.get();
   }

   @Nullable
   public Pair<BlockPos, Holder<Biome>> findBiomeHorizontal(
      int arg0_mdd32e72612b86fdd,
      int arg1_mdd32e72612b86fdd,
      int arg2_mdd32e72612b86fdd,
      int arg3_mdd32e72612b86fdd,
      int arg4_mdd32e72612b86fdd,
      Predicate<Holder<Biome>> arg5_mdd32e72612b86fdd,
      RandomSource arg6_mdd32e72612b86fdd,
      boolean arg7_mdd32e72612b86fdd,
      Climate.Sampler arg8_mdd32e72612b86fdd
   ) {
      int local10_1_mdd32e72612b86fdd = QuartPos.fromBlock(arg0_mdd32e72612b86fdd);
      int local11_2_mdd32e72612b86fdd = QuartPos.fromBlock(arg2_mdd32e72612b86fdd);
      int local12_3_mdd32e72612b86fdd = QuartPos.fromBlock(arg3_mdd32e72612b86fdd);
      int local13_4_mdd32e72612b86fdd = QuartPos.fromBlock(arg1_mdd32e72612b86fdd);
      Pair<BlockPos, Holder<Biome>> local14_5_mdd32e72612b86fdd = null;
      int local15_6_mdd32e72612b86fdd = 0;
      int local16_9_mdd32e72612b86fdd = arg7_mdd32e72612b86fdd ? 0 : local12_3_mdd32e72612b86fdd;
      int local17_10_mdd32e72612b86fdd = local16_9_mdd32e72612b86fdd;

      while (local17_10_mdd32e72612b86fdd <= local12_3_mdd32e72612b86fdd) {
         for (int local18_13_mdd32e72612b86fdd = SharedConstants.debugGenerateSquareTerrainWithoutNoise ? 0 : -local17_10_mdd32e72612b86fdd;
            local18_13_mdd32e72612b86fdd <= local17_10_mdd32e72612b86fdd;
            local18_13_mdd32e72612b86fdd += arg4_mdd32e72612b86fdd
         ) {
            boolean local19_16_mdd32e72612b86fdd = Math.abs(local18_13_mdd32e72612b86fdd) == local17_10_mdd32e72612b86fdd;

            for (int local20_17_mdd32e72612b86fdd = -local17_10_mdd32e72612b86fdd;
               local20_17_mdd32e72612b86fdd <= local17_10_mdd32e72612b86fdd;
               local20_17_mdd32e72612b86fdd += arg4_mdd32e72612b86fdd
            ) {
               if (arg7_mdd32e72612b86fdd) {
                  boolean local21_20_mdd32e72612b86fdd = Math.abs(local20_17_mdd32e72612b86fdd) == local17_10_mdd32e72612b86fdd;
                  if (!local21_20_mdd32e72612b86fdd && !local19_16_mdd32e72612b86fdd) {
                     continue;
                  }
               }

               int local21_22_mdd32e72612b86fdd = local10_1_mdd32e72612b86fdd + local20_17_mdd32e72612b86fdd;
               int local22_23_mdd32e72612b86fdd = local11_2_mdd32e72612b86fdd + local18_13_mdd32e72612b86fdd;
               Holder<Biome> local23_24_mdd32e72612b86fdd = this.getNoiseBiome(
                  local21_22_mdd32e72612b86fdd, local13_4_mdd32e72612b86fdd, local22_23_mdd32e72612b86fdd, arg8_mdd32e72612b86fdd
               );
               if (arg5_mdd32e72612b86fdd.test(local23_24_mdd32e72612b86fdd)) {
                  if (local14_5_mdd32e72612b86fdd == null || arg6_mdd32e72612b86fdd.nextInt(local15_6_mdd32e72612b86fdd + 1) == 0) {
                     BlockPos local24_26_mdd32e72612b86fdd = new BlockPos(
                        QuartPos.toBlock(local21_22_mdd32e72612b86fdd), arg1_mdd32e72612b86fdd, QuartPos.toBlock(local22_23_mdd32e72612b86fdd)
                     );
                     if (arg7_mdd32e72612b86fdd) {
                        return Pair.of(local24_26_mdd32e72612b86fdd, local23_24_mdd32e72612b86fdd);
                     }

                     local14_5_mdd32e72612b86fdd = Pair.of(local24_26_mdd32e72612b86fdd, local23_24_mdd32e72612b86fdd);
                  }

                  local15_6_mdd32e72612b86fdd++;
               }
            }
         }

         local17_10_mdd32e72612b86fdd += arg4_mdd32e72612b86fdd;
      }

      return local14_5_mdd32e72612b86fdd;
   }

   protected abstract MapCodec<? extends BiomeSource> codec();

   @Nullable
   public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(
      BlockPos arg0_m74e376f7e8c61961,
      int arg1_m74e376f7e8c61961,
      int arg2_m74e376f7e8c61961,
      int arg3_m74e376f7e8c61961,
      Predicate<Holder<Biome>> arg4_m74e376f7e8c61961,
      Climate.Sampler arg5_m74e376f7e8c61961,
      LevelReader arg6_m74e376f7e8c61961
   ) {
      Set<Holder<Biome>> local8_1_m74e376f7e8c61961 = this.possibleBiomes().stream().filter(arg4_m74e376f7e8c61961).collect(Collectors.toUnmodifiableSet());
      if (local8_1_m74e376f7e8c61961.isEmpty()) {
         return null;
      }

      int local9_3_m74e376f7e8c61961 = Math.floorDiv(arg1_m74e376f7e8c61961, arg2_m74e376f7e8c61961);
      int[] local10_4_m74e376f7e8c61961 = Mth.outFromOrigin(
            arg0_m74e376f7e8c61961.getY(), arg6_m74e376f7e8c61961.getMinY() + 1, arg6_m74e376f7e8c61961.getMaxY() + 1, arg3_m74e376f7e8c61961
         )
         .toArray();

      for (BlockPos.MutableBlockPos local12_6_m74e376f7e8c61961 : BlockPos.spiralAround(
         BlockPos.ZERO, local9_3_m74e376f7e8c61961, Direction.EAST, Direction.SOUTH
      )) {
         int local13_7_m74e376f7e8c61961 = arg0_m74e376f7e8c61961.getX() + local12_6_m74e376f7e8c61961.getX() * arg2_m74e376f7e8c61961;
         int local14_8_m74e376f7e8c61961 = arg0_m74e376f7e8c61961.getZ() + local12_6_m74e376f7e8c61961.getZ() * arg2_m74e376f7e8c61961;
         int local15_9_m74e376f7e8c61961 = QuartPos.fromBlock(local13_7_m74e376f7e8c61961);
         int local16_10_m74e376f7e8c61961 = QuartPos.fromBlock(local14_8_m74e376f7e8c61961);

         for (int local20_12_m74e376f7e8c61961 : local10_4_m74e376f7e8c61961) {
            int local21_13_m74e376f7e8c61961 = QuartPos.fromBlock(local20_12_m74e376f7e8c61961);
            Holder<Biome> local22_14_m74e376f7e8c61961 = this.getNoiseBiome(
               local15_9_m74e376f7e8c61961, local21_13_m74e376f7e8c61961, local16_10_m74e376f7e8c61961, arg5_m74e376f7e8c61961
            );
            if (local8_1_m74e376f7e8c61961.contains(local22_14_m74e376f7e8c61961)) {
               return Pair.of(
                  new BlockPos(local13_7_m74e376f7e8c61961, local20_12_m74e376f7e8c61961, local14_8_m74e376f7e8c61961), local22_14_m74e376f7e8c61961
               );
            }
         }
      }

      return null;
   }

   protected BiomeSource() {
   }
}

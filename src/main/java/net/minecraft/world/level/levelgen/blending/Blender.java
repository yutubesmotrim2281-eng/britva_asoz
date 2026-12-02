package net.minecraft.world.level.levelgen.blending;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.apache.commons.lang3.mutable.MutableObject;

public class Blender {
   private static final Blender EMPTY = new Blender(new Long2ObjectOpenHashMap(), new Long2ObjectOpenHashMap()) {
      @Override
      public Blender.BlendingOutput blendOffsetAndFactor(int arg0_mb16bb6973304b701, int arg1_mb16bb6973304b701) {
         return new Blender.BlendingOutput(1.0, 0.0);
      }

      @Override
      public BiomeResolver getBiomeResolver(BiomeResolver arg0_m7c86aaf00f45ca71) {
         return arg0_m7c86aaf00f45ca71;
      }

      @Override
      public double blendDensity(DensityFunction.FunctionContext arg0_mfed4e257e0a2c95c, double arg1_mfed4e257e0a2c95c) {
         return arg1_mfed4e257e0a2c95c;
      }
   };
   private static final NormalNoise SHIFT_NOISE = NormalNoise.create(new XoroshiroRandomSource(42L), NoiseData.DEFAULT_SHIFT);
   private static final int HEIGHT_BLENDING_RANGE_CELLS = QuartPos.fromSection(7) - 1;
   private static final int HEIGHT_BLENDING_RANGE_CHUNKS = QuartPos.toSection(HEIGHT_BLENDING_RANGE_CELLS + 3);
   private static final int DENSITY_BLENDING_RANGE_CELLS = 2;
   private static final int DENSITY_BLENDING_RANGE_CHUNKS = QuartPos.toSection(5);
   private static final double OLD_CHUNK_XZ_RADIUS = 8.0;
   private final Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData;
   private final Long2ObjectOpenHashMap<BlendingData> densityBlendingData;

   public static void generateBorderTicks(WorldGenRegion arg0_m8a5363bd59cfa1d0, ChunkAccess arg1_m8a5363bd59cfa1d0) {
      ChunkPos local2_1_m8a5363bd59cfa1d0 = arg1_m8a5363bd59cfa1d0.getPos();
      boolean local3_2_m8a5363bd59cfa1d0 = arg1_m8a5363bd59cfa1d0.isOldNoiseGeneration();
      BlockPos.MutableBlockPos local4_3_m8a5363bd59cfa1d0 = new BlockPos.MutableBlockPos();
      BlockPos local5_4_m8a5363bd59cfa1d0 = new BlockPos(local2_1_m8a5363bd59cfa1d0.getMinBlockX(), 0, local2_1_m8a5363bd59cfa1d0.getMinBlockZ());
      BlendingData local6_5_m8a5363bd59cfa1d0 = arg1_m8a5363bd59cfa1d0.getBlendingData();
      if (local6_5_m8a5363bd59cfa1d0 != null) {
         int local7_6_m8a5363bd59cfa1d0 = local6_5_m8a5363bd59cfa1d0.getAreaWithOldGeneration().getMinY();
         int local8_7_m8a5363bd59cfa1d0 = local6_5_m8a5363bd59cfa1d0.getAreaWithOldGeneration().getMaxY();
         if (local3_2_m8a5363bd59cfa1d0) {
            for (int local9_8_m8a5363bd59cfa1d0 = 0; local9_8_m8a5363bd59cfa1d0 < 16; local9_8_m8a5363bd59cfa1d0++) {
               for (int local10_9_m8a5363bd59cfa1d0 = 0; local10_9_m8a5363bd59cfa1d0 < 16; local10_9_m8a5363bd59cfa1d0++) {
                  generateBorderTick(
                     arg1_m8a5363bd59cfa1d0,
                     local4_3_m8a5363bd59cfa1d0.setWithOffset(
                        local5_4_m8a5363bd59cfa1d0, local9_8_m8a5363bd59cfa1d0, local7_6_m8a5363bd59cfa1d0 - 1, local10_9_m8a5363bd59cfa1d0
                     )
                  );
                  generateBorderTick(
                     arg1_m8a5363bd59cfa1d0,
                     local4_3_m8a5363bd59cfa1d0.setWithOffset(
                        local5_4_m8a5363bd59cfa1d0, local9_8_m8a5363bd59cfa1d0, local7_6_m8a5363bd59cfa1d0, local10_9_m8a5363bd59cfa1d0
                     )
                  );
                  generateBorderTick(
                     arg1_m8a5363bd59cfa1d0,
                     local4_3_m8a5363bd59cfa1d0.setWithOffset(
                        local5_4_m8a5363bd59cfa1d0, local9_8_m8a5363bd59cfa1d0, local8_7_m8a5363bd59cfa1d0, local10_9_m8a5363bd59cfa1d0
                     )
                  );
                  generateBorderTick(
                     arg1_m8a5363bd59cfa1d0,
                     local4_3_m8a5363bd59cfa1d0.setWithOffset(
                        local5_4_m8a5363bd59cfa1d0, local9_8_m8a5363bd59cfa1d0, local8_7_m8a5363bd59cfa1d0 + 1, local10_9_m8a5363bd59cfa1d0
                     )
                  );
               }
            }
         }

         for (Direction local10_13_m8a5363bd59cfa1d0 : Direction.Plane.HORIZONTAL) {
            if (arg0_m8a5363bd59cfa1d0.getChunk(
                     local2_1_m8a5363bd59cfa1d0.x + local10_13_m8a5363bd59cfa1d0.getStepX(),
                     local2_1_m8a5363bd59cfa1d0.z + local10_13_m8a5363bd59cfa1d0.getStepZ()
                  )
                  .isOldNoiseGeneration()
               != local3_2_m8a5363bd59cfa1d0) {
               int local11_16_m8a5363bd59cfa1d0 = local10_13_m8a5363bd59cfa1d0 == Direction.EAST ? 15 : 0;
               int local12_19_m8a5363bd59cfa1d0 = local10_13_m8a5363bd59cfa1d0 == Direction.WEST ? 0 : 15;
               int local13_22_m8a5363bd59cfa1d0 = local10_13_m8a5363bd59cfa1d0 == Direction.SOUTH ? 15 : 0;
               int local14_25_m8a5363bd59cfa1d0 = local10_13_m8a5363bd59cfa1d0 == Direction.NORTH ? 0 : 15;

               for (int local15_26_m8a5363bd59cfa1d0 = local11_16_m8a5363bd59cfa1d0;
                  local15_26_m8a5363bd59cfa1d0 <= local12_19_m8a5363bd59cfa1d0;
                  local15_26_m8a5363bd59cfa1d0++
               ) {
                  for (int local16_27_m8a5363bd59cfa1d0 = local13_22_m8a5363bd59cfa1d0;
                     local16_27_m8a5363bd59cfa1d0 <= local14_25_m8a5363bd59cfa1d0;
                     local16_27_m8a5363bd59cfa1d0++
                  ) {
                     int local17_28_m8a5363bd59cfa1d0 = Math.min(
                           local8_7_m8a5363bd59cfa1d0,
                           arg1_m8a5363bd59cfa1d0.getHeight(Heightmap.Types.MOTION_BLOCKING, local15_26_m8a5363bd59cfa1d0, local16_27_m8a5363bd59cfa1d0)
                        )
                        + 1;

                     for (int local18_29_m8a5363bd59cfa1d0 = local7_6_m8a5363bd59cfa1d0;
                        local18_29_m8a5363bd59cfa1d0 < local17_28_m8a5363bd59cfa1d0;
                        local18_29_m8a5363bd59cfa1d0++
                     ) {
                        generateBorderTick(
                           arg1_m8a5363bd59cfa1d0,
                           local4_3_m8a5363bd59cfa1d0.setWithOffset(
                              local5_4_m8a5363bd59cfa1d0, local15_26_m8a5363bd59cfa1d0, local18_29_m8a5363bd59cfa1d0, local16_27_m8a5363bd59cfa1d0
                           )
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public double blendDensity(DensityFunction.FunctionContext arg0_m36a09ee001f0a933, double arg1_m36a09ee001f0a933) {
      int local4_1_m36a09ee001f0a933 = QuartPos.fromBlock(arg0_m36a09ee001f0a933.blockX());
      int local5_2_m36a09ee001f0a933 = arg0_m36a09ee001f0a933.blockY() / 8;
      int local6_3_m36a09ee001f0a933 = QuartPos.fromBlock(arg0_m36a09ee001f0a933.blockZ());
      double local7_4_m36a09ee001f0a933 = this.getBlendingDataValue(
         local4_1_m36a09ee001f0a933, local5_2_m36a09ee001f0a933, local6_3_m36a09ee001f0a933, BlendingData::getDensity
      );
      if (local7_4_m36a09ee001f0a933 != Double.MAX_VALUE) {
         return local7_4_m36a09ee001f0a933;
      }

      MutableDouble local9_6_m36a09ee001f0a933 = new MutableDouble(0.0);
      MutableDouble local10_7_m36a09ee001f0a933 = new MutableDouble(0.0);
      MutableDouble local11_8_m36a09ee001f0a933 = new MutableDouble(Double.POSITIVE_INFINITY);
      this.densityBlendingData
         .forEach(
            (arg6_mc2b545c729272757, arg7_mc2b545c729272757) -> arg7_mc2b545c729272757.iterateDensities(
               QuartPos.fromSection(ChunkPos.getX(arg6_mc2b545c729272757)),
               QuartPos.fromSection(ChunkPos.getZ(arg6_mc2b545c729272757)),
               local5_2_m36a09ee001f0a933 - 1,
               local5_2_m36a09ee001f0a933 + 1,
               (arg6_m721b5364573a1a35, arg7_m721b5364573a1a35, arg8_m721b5364573a1a35, arg9_m721b5364573a1a35) -> {
                  double local11_1_m721b5364573a1a35 = Mth.length(
                     local4_1_m36a09ee001f0a933 - arg6_m721b5364573a1a35,
                     (local5_2_m36a09ee001f0a933 - arg7_m721b5364573a1a35) * 2,
                     local6_3_m36a09ee001f0a933 - arg8_m721b5364573a1a35
                  );
                  if (!(local11_1_m721b5364573a1a35 > 2.0)) {
                     if (local11_1_m721b5364573a1a35 < local11_8_m36a09ee001f0a933.doubleValue()) {
                        local11_8_m36a09ee001f0a933.setValue(local11_1_m721b5364573a1a35);
                     }

                     double local13_3_m721b5364573a1a35 = 1.0
                        / (local11_1_m721b5364573a1a35 * local11_1_m721b5364573a1a35 * local11_1_m721b5364573a1a35 * local11_1_m721b5364573a1a35);
                     local10_7_m36a09ee001f0a933.add(arg9_m721b5364573a1a35 * local13_3_m721b5364573a1a35);
                     local9_6_m36a09ee001f0a933.add(local13_3_m721b5364573a1a35);
                  }
               }
            )
         );
      if (local11_8_m36a09ee001f0a933.doubleValue() == Double.POSITIVE_INFINITY) {
         return arg1_m36a09ee001f0a933;
      }

      double local12_10_m36a09ee001f0a933 = local10_7_m36a09ee001f0a933.doubleValue() / local9_6_m36a09ee001f0a933.doubleValue();
      double local14_11_m36a09ee001f0a933 = Mth.clamp(local11_8_m36a09ee001f0a933.doubleValue() / 3.0, 0.0, 1.0);
      return Mth.lerp(local14_11_m36a09ee001f0a933, local12_10_m36a09ee001f0a933, arg1_m36a09ee001f0a933);
   }

   private static Blender.DistanceGetter makeOffsetOldChunkDistanceGetter(@Nullable Direction8 arg0_m192649eb723cb8cb, BlendingData arg1_m192649eb723cb8cb) {
      double local2_1_m192649eb723cb8cb = 0.0;
      double local4_2_m192649eb723cb8cb = 0.0;
      if (arg0_m192649eb723cb8cb != null) {
         for (Direction local7_4_m192649eb723cb8cb : arg0_m192649eb723cb8cb.getDirections()) {
            local2_1_m192649eb723cb8cb += local7_4_m192649eb723cb8cb.getStepX() * 16;
            local4_2_m192649eb723cb8cb += local7_4_m192649eb723cb8cb.getStepZ() * 16;
         }
      }

      double local6_7_m192649eb723cb8cb = local2_1_m192649eb723cb8cb;
      double local8_8_m192649eb723cb8cb = local4_2_m192649eb723cb8cb;
      double local10_9_m192649eb723cb8cb = arg1_m192649eb723cb8cb.getAreaWithOldGeneration().getHeight() / 2.0;
      double local12_10_m192649eb723cb8cb = arg1_m192649eb723cb8cb.getAreaWithOldGeneration().getMinY() + local10_9_m192649eb723cb8cb;
      return (arg4_mcd842658e075d237, arg5_mcd842658e075d237, arg6_mcd842658e075d237) -> distanceToCube(
         arg4_mcd842658e075d237 - 8.0 - local6_7_m192649eb723cb8cb,
         arg5_mcd842658e075d237 - local12_10_m192649eb723cb8cb,
         arg6_mcd842658e075d237 - 8.0 - local8_8_m192649eb723cb8cb,
         8.0,
         local10_9_m192649eb723cb8cb,
         8.0
      );
   }

   public static void addAroundOldChunksCarvingMaskFilter(WorldGenLevel arg0_m67ba2d956c743629, ProtoChunk arg1_m67ba2d956c743629) {
      ChunkPos local2_1_m67ba2d956c743629 = arg1_m67ba2d956c743629.getPos();
      Builder<Direction8, BlendingData> local3_2_m67ba2d956c743629 = ImmutableMap.builder();

      for (Direction8 local7_4_m67ba2d956c743629 : Direction8.values()) {
         int local8_5_m67ba2d956c743629 = local2_1_m67ba2d956c743629.x + local7_4_m67ba2d956c743629.getStepX();
         int local9_6_m67ba2d956c743629 = local2_1_m67ba2d956c743629.z + local7_4_m67ba2d956c743629.getStepZ();
         BlendingData local10_7_m67ba2d956c743629 = arg0_m67ba2d956c743629.getChunk(local8_5_m67ba2d956c743629, local9_6_m67ba2d956c743629).getBlendingData();
         if (local10_7_m67ba2d956c743629 != null) {
            local3_2_m67ba2d956c743629.put(local7_4_m67ba2d956c743629, local10_7_m67ba2d956c743629);
         }
      }

      ImmutableMap<Direction8, BlendingData> local4_10_m67ba2d956c743629 = local3_2_m67ba2d956c743629.build();
      if (arg1_m67ba2d956c743629.isOldNoiseGeneration() || !local4_10_m67ba2d956c743629.isEmpty()) {
         Blender.DistanceGetter local5_12_m67ba2d956c743629 = makeOldChunkDistanceGetter(arg1_m67ba2d956c743629.getBlendingData(), local4_10_m67ba2d956c743629);
         CarvingMask.Mask local6_13_m67ba2d956c743629 = (arg1_m02c152ebfda56bd0, arg2_m02c152ebfda56bd0, arg3_m02c152ebfda56bd0) -> {
            double local4_1_m02c152ebfda56bd0 = arg1_m02c152ebfda56bd0
               + 0.5
               + SHIFT_NOISE.getValue(arg1_m02c152ebfda56bd0, arg2_m02c152ebfda56bd0, arg3_m02c152ebfda56bd0) * 4.0;
            double local6_2_m02c152ebfda56bd0 = arg2_m02c152ebfda56bd0
               + 0.5
               + SHIFT_NOISE.getValue(arg2_m02c152ebfda56bd0, arg3_m02c152ebfda56bd0, arg1_m02c152ebfda56bd0) * 4.0;
            double local8_3_m02c152ebfda56bd0 = arg3_m02c152ebfda56bd0
               + 0.5
               + SHIFT_NOISE.getValue(arg3_m02c152ebfda56bd0, arg1_m02c152ebfda56bd0, arg2_m02c152ebfda56bd0) * 4.0;
            return local5_12_m67ba2d956c743629.getDistance(local4_1_m02c152ebfda56bd0, local6_2_m02c152ebfda56bd0, local8_3_m02c152ebfda56bd0) < 4.0;
         };
         arg1_m67ba2d956c743629.getOrCreateCarvingMask().setAdditionalMask(local6_13_m67ba2d956c743629);
      }
   }

   public Blender.BlendingOutput blendOffsetAndFactor(int arg0_m18431d867094da9a, int arg1_m18431d867094da9a) {
      int local3_1_m18431d867094da9a = QuartPos.fromBlock(arg0_m18431d867094da9a);
      int local4_2_m18431d867094da9a = QuartPos.fromBlock(arg1_m18431d867094da9a);
      double local5_3_m18431d867094da9a = this.getBlendingDataValue(local3_1_m18431d867094da9a, 0, local4_2_m18431d867094da9a, BlendingData::getHeight);
      if (local5_3_m18431d867094da9a != Double.MAX_VALUE) {
         return new Blender.BlendingOutput(0.0, heightToOffset(local5_3_m18431d867094da9a));
      }

      MutableDouble local7_5_m18431d867094da9a = new MutableDouble(0.0);
      MutableDouble local8_6_m18431d867094da9a = new MutableDouble(0.0);
      MutableDouble local9_7_m18431d867094da9a = new MutableDouble(Double.POSITIVE_INFINITY);
      this.heightAndBiomeBlendingData
         .forEach(
            (arg5_md1b642e28dcf9403, arg6_md1b642e28dcf9403) -> arg6_md1b642e28dcf9403.iterateHeights(
               QuartPos.fromSection(ChunkPos.getX(arg5_md1b642e28dcf9403)),
               QuartPos.fromSection(ChunkPos.getZ(arg5_md1b642e28dcf9403)),
               (arg5_mba07afb5e526f2fb, arg6_mba07afb5e526f2fb, arg7_mba07afb5e526f2fb) -> {
                  double local9_1_mba07afb5e526f2fb = Mth.length(
                     local3_1_m18431d867094da9a - arg5_mba07afb5e526f2fb, local4_2_m18431d867094da9a - arg6_mba07afb5e526f2fb
                  );
                  if (!(local9_1_mba07afb5e526f2fb > HEIGHT_BLENDING_RANGE_CELLS)) {
                     if (local9_1_mba07afb5e526f2fb < local9_7_m18431d867094da9a.doubleValue()) {
                        local9_7_m18431d867094da9a.setValue(local9_1_mba07afb5e526f2fb);
                     }

                     double local11_3_mba07afb5e526f2fb = 1.0
                        / (local9_1_mba07afb5e526f2fb * local9_1_mba07afb5e526f2fb * local9_1_mba07afb5e526f2fb * local9_1_mba07afb5e526f2fb);
                     local8_6_m18431d867094da9a.add(arg7_mba07afb5e526f2fb * local11_3_mba07afb5e526f2fb);
                     local7_5_m18431d867094da9a.add(local11_3_mba07afb5e526f2fb);
                  }
               }
            )
         );
      if (local9_7_m18431d867094da9a.doubleValue() == Double.POSITIVE_INFINITY) {
         return new Blender.BlendingOutput(1.0, 0.0);
      }

      double local10_9_m18431d867094da9a = local8_6_m18431d867094da9a.doubleValue() / local7_5_m18431d867094da9a.doubleValue();
      double local12_10_m18431d867094da9a = Mth.clamp(local9_7_m18431d867094da9a.doubleValue() / (HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
      local12_10_m18431d867094da9a = 3.0 * local12_10_m18431d867094da9a * local12_10_m18431d867094da9a
         - 2.0 * local12_10_m18431d867094da9a * local12_10_m18431d867094da9a * local12_10_m18431d867094da9a;
      return new Blender.BlendingOutput(local12_10_m18431d867094da9a, heightToOffset(local10_9_m18431d867094da9a));
   }

   private static double heightToOffset(double arg0_mc3bb81e18253888e) {
      double local2_1_mc3bb81e18253888e = 1.0;
      double local4_2_mc3bb81e18253888e = arg0_mc3bb81e18253888e + 0.5;
      double local6_3_mc3bb81e18253888e = Mth.positiveModulo(local4_2_mc3bb81e18253888e, 8.0);
      return 1.0
         * (
            32.0 * (local4_2_mc3bb81e18253888e - 128.0)
               - 3.0 * (local4_2_mc3bb81e18253888e - 120.0) * local6_3_mc3bb81e18253888e
               + 3.0 * local6_3_mc3bb81e18253888e * local6_3_mc3bb81e18253888e
         )
         / (128.0 * (32.0 - 3.0 * local6_3_mc3bb81e18253888e));
   }

   Blender(Long2ObjectOpenHashMap<BlendingData> arg0_m31890e2e7cc72efb, Long2ObjectOpenHashMap<BlendingData> arg1_m31890e2e7cc72efb) {
      this.heightAndBiomeBlendingData = arg0_m31890e2e7cc72efb;
      this.densityBlendingData = arg1_m31890e2e7cc72efb;
   }

   public static Blender empty() {
      return EMPTY;
   }

   public static Blender of(@Nullable WorldGenRegion arg0_mdebaa236daa36215) {
      if (arg0_mdebaa236daa36215 == null) {
         return EMPTY;
      }

      ChunkPos local1_2_mdebaa236daa36215 = arg0_mdebaa236daa36215.getCenter();
      if (!arg0_mdebaa236daa36215.isOldChunkAround(local1_2_mdebaa236daa36215, HEIGHT_BLENDING_RANGE_CHUNKS)) {
         return EMPTY;
      }

      Long2ObjectOpenHashMap<BlendingData> local2_4_mdebaa236daa36215 = new Long2ObjectOpenHashMap<>();
      Long2ObjectOpenHashMap<BlendingData> local3_5_mdebaa236daa36215 = new Long2ObjectOpenHashMap<>();
      int local4_6_mdebaa236daa36215 = Mth.square(HEIGHT_BLENDING_RANGE_CHUNKS + 1);

      for (int local5_7_mdebaa236daa36215 = -HEIGHT_BLENDING_RANGE_CHUNKS;
         local5_7_mdebaa236daa36215 <= HEIGHT_BLENDING_RANGE_CHUNKS;
         local5_7_mdebaa236daa36215++
      ) {
         for (int local6_8_mdebaa236daa36215 = -HEIGHT_BLENDING_RANGE_CHUNKS;
            local6_8_mdebaa236daa36215 <= HEIGHT_BLENDING_RANGE_CHUNKS;
            local6_8_mdebaa236daa36215++
         ) {
            if (local5_7_mdebaa236daa36215 * local5_7_mdebaa236daa36215 + local6_8_mdebaa236daa36215 * local6_8_mdebaa236daa36215 <= local4_6_mdebaa236daa36215
               )
             {
               int local7_9_mdebaa236daa36215 = local1_2_mdebaa236daa36215.x + local5_7_mdebaa236daa36215;
               int local8_10_mdebaa236daa36215 = local1_2_mdebaa236daa36215.z + local6_8_mdebaa236daa36215;
               BlendingData local9_11_mdebaa236daa36215 = BlendingData.getOrUpdateBlendingData(
                  arg0_mdebaa236daa36215, local7_9_mdebaa236daa36215, local8_10_mdebaa236daa36215
               );
               if (local9_11_mdebaa236daa36215 != null) {
                  local2_4_mdebaa236daa36215.put(ChunkPos.asLong(local7_9_mdebaa236daa36215, local8_10_mdebaa236daa36215), local9_11_mdebaa236daa36215);
                  if (local5_7_mdebaa236daa36215 >= -DENSITY_BLENDING_RANGE_CHUNKS
                     && local5_7_mdebaa236daa36215 <= DENSITY_BLENDING_RANGE_CHUNKS
                     && local6_8_mdebaa236daa36215 >= -DENSITY_BLENDING_RANGE_CHUNKS
                     && local6_8_mdebaa236daa36215 <= DENSITY_BLENDING_RANGE_CHUNKS) {
                     local3_5_mdebaa236daa36215.put(ChunkPos.asLong(local7_9_mdebaa236daa36215, local8_10_mdebaa236daa36215), local9_11_mdebaa236daa36215);
                  }
               }
            }
         }
      }

      return local2_4_mdebaa236daa36215.isEmpty() && local3_5_mdebaa236daa36215.isEmpty()
         ? EMPTY
         : new Blender(local2_4_mdebaa236daa36215, local3_5_mdebaa236daa36215);
   }

   private static double distanceToCube(
      double arg0_m1aab7a38fd3cc10e,
      double arg1_m1aab7a38fd3cc10e,
      double arg2_m1aab7a38fd3cc10e,
      double arg3_m1aab7a38fd3cc10e,
      double arg4_m1aab7a38fd3cc10e,
      double arg5_m1aab7a38fd3cc10e
   ) {
      double local12_1_m1aab7a38fd3cc10e = Math.abs(arg0_m1aab7a38fd3cc10e) - arg3_m1aab7a38fd3cc10e;
      double local14_2_m1aab7a38fd3cc10e = Math.abs(arg1_m1aab7a38fd3cc10e) - arg4_m1aab7a38fd3cc10e;
      double local16_3_m1aab7a38fd3cc10e = Math.abs(arg2_m1aab7a38fd3cc10e) - arg5_m1aab7a38fd3cc10e;
      return Mth.length(Math.max(0.0, local12_1_m1aab7a38fd3cc10e), Math.max(0.0, local14_2_m1aab7a38fd3cc10e), Math.max(0.0, local16_3_m1aab7a38fd3cc10e));
   }

   private double getBlendingDataValue(
      int arg0_m8c746373cd75e00f, int arg1_m8c746373cd75e00f, int arg2_m8c746373cd75e00f, Blender.CellValueGetter arg3_m8c746373cd75e00f
   ) {
      int local5_1_m8c746373cd75e00f = QuartPos.toSection(arg0_m8c746373cd75e00f);
      int local6_2_m8c746373cd75e00f = QuartPos.toSection(arg2_m8c746373cd75e00f);
      boolean local7_5_m8c746373cd75e00f = (arg0_m8c746373cd75e00f & 3) == 0;
      boolean local8_8_m8c746373cd75e00f = (arg2_m8c746373cd75e00f & 3) == 0;
      double local9_9_m8c746373cd75e00f = this.getBlendingDataValue(
         arg3_m8c746373cd75e00f, local5_1_m8c746373cd75e00f, local6_2_m8c746373cd75e00f, arg0_m8c746373cd75e00f, arg1_m8c746373cd75e00f, arg2_m8c746373cd75e00f
      );
      if (local9_9_m8c746373cd75e00f == Double.MAX_VALUE) {
         if (local7_5_m8c746373cd75e00f && local8_8_m8c746373cd75e00f) {
            local9_9_m8c746373cd75e00f = this.getBlendingDataValue(
               arg3_m8c746373cd75e00f,
               local5_1_m8c746373cd75e00f - 1,
               local6_2_m8c746373cd75e00f - 1,
               arg0_m8c746373cd75e00f,
               arg1_m8c746373cd75e00f,
               arg2_m8c746373cd75e00f
            );
         }

         if (local9_9_m8c746373cd75e00f == Double.MAX_VALUE) {
            if (local7_5_m8c746373cd75e00f) {
               local9_9_m8c746373cd75e00f = this.getBlendingDataValue(
                  arg3_m8c746373cd75e00f,
                  local5_1_m8c746373cd75e00f - 1,
                  local6_2_m8c746373cd75e00f,
                  arg0_m8c746373cd75e00f,
                  arg1_m8c746373cd75e00f,
                  arg2_m8c746373cd75e00f
               );
            }

            if (local9_9_m8c746373cd75e00f == Double.MAX_VALUE && local8_8_m8c746373cd75e00f) {
               local9_9_m8c746373cd75e00f = this.getBlendingDataValue(
                  arg3_m8c746373cd75e00f,
                  local5_1_m8c746373cd75e00f,
                  local6_2_m8c746373cd75e00f - 1,
                  arg0_m8c746373cd75e00f,
                  arg1_m8c746373cd75e00f,
                  arg2_m8c746373cd75e00f
               );
            }
         }
      }

      return local9_9_m8c746373cd75e00f;
   }

   public static Blender.DistanceGetter makeOldChunkDistanceGetter(
      @Nullable BlendingData arg0_m16ce20ba7d3fec8e, Map<Direction8, BlendingData> arg1_m16ce20ba7d3fec8e
   ) {
      List<Blender.DistanceGetter> local2_1_m16ce20ba7d3fec8e = Lists.newArrayList();
      if (arg0_m16ce20ba7d3fec8e != null) {
         local2_1_m16ce20ba7d3fec8e.add(makeOffsetOldChunkDistanceGetter(null, arg0_m16ce20ba7d3fec8e));
      }

      arg1_m16ce20ba7d3fec8e.forEach(
         (arg1_m23692999b975a9fe, arg2_m23692999b975a9fe) -> local2_1_m16ce20ba7d3fec8e.add(
            makeOffsetOldChunkDistanceGetter(arg1_m23692999b975a9fe, arg2_m23692999b975a9fe)
         )
      );
      return (arg1_ma2e5b5fde4fdcbc7, arg2_ma2e5b5fde4fdcbc7, arg3_ma2e5b5fde4fdcbc7) -> {
         double local7_1_ma2e5b5fde4fdcbc7 = Double.POSITIVE_INFINITY;

         for (Blender.DistanceGetter local10_3_ma2e5b5fde4fdcbc7 : local2_1_m16ce20ba7d3fec8e) {
            double local11_4_ma2e5b5fde4fdcbc7 = local10_3_ma2e5b5fde4fdcbc7.getDistance(arg1_ma2e5b5fde4fdcbc7, arg2_ma2e5b5fde4fdcbc7, arg3_ma2e5b5fde4fdcbc7);
            if (local11_4_ma2e5b5fde4fdcbc7 < local7_1_ma2e5b5fde4fdcbc7) {
               local7_1_ma2e5b5fde4fdcbc7 = local11_4_ma2e5b5fde4fdcbc7;
            }
         }

         return local7_1_ma2e5b5fde4fdcbc7;
      };
   }

   public BiomeResolver getBiomeResolver(BiomeResolver arg0_me67c903171d6e88b) {
      return (arg1_me0cdc15490d36b62, arg2_me0cdc15490d36b62, arg3_me0cdc15490d36b62, arg4_me0cdc15490d36b62) -> {
         Holder<Biome> local6_1_me0cdc15490d36b62 = this.blendBiome(arg1_me0cdc15490d36b62, arg2_me0cdc15490d36b62, arg3_me0cdc15490d36b62);
         return local6_1_me0cdc15490d36b62 == null
            ? arg0_me67c903171d6e88b.getNoiseBiome(arg1_me0cdc15490d36b62, arg2_me0cdc15490d36b62, arg3_me0cdc15490d36b62, arg4_me0cdc15490d36b62)
            : local6_1_me0cdc15490d36b62;
      };
   }

   private static void generateBorderTick(ChunkAccess arg0_m70933feecaa4a81a, BlockPos arg1_m70933feecaa4a81a) {
      BlockState local2_1_m70933feecaa4a81a = arg0_m70933feecaa4a81a.getBlockState(arg1_m70933feecaa4a81a);
      if (local2_1_m70933feecaa4a81a.is(BlockTags.LEAVES)) {
         arg0_m70933feecaa4a81a.markPosForPostprocessing(arg1_m70933feecaa4a81a);
      }

      FluidState local3_3_m70933feecaa4a81a = arg0_m70933feecaa4a81a.getFluidState(arg1_m70933feecaa4a81a);
      if (!local3_3_m70933feecaa4a81a.isEmpty()) {
         arg0_m70933feecaa4a81a.markPosForPostprocessing(arg1_m70933feecaa4a81a);
      }
   }

   private double getBlendingDataValue(
      Blender.CellValueGetter arg0_m1d9170ba2efd5439,
      int arg1_m1d9170ba2efd5439,
      int arg2_m1d9170ba2efd5439,
      int arg3_m1d9170ba2efd5439,
      int arg4_m1d9170ba2efd5439,
      int arg5_m1d9170ba2efd5439
   ) {
      BlendingData local7_1_m1d9170ba2efd5439 = this.heightAndBiomeBlendingData.get(ChunkPos.asLong(arg1_m1d9170ba2efd5439, arg2_m1d9170ba2efd5439));
      return local7_1_m1d9170ba2efd5439 != null
         ? arg0_m1d9170ba2efd5439.get(
            local7_1_m1d9170ba2efd5439,
            arg3_m1d9170ba2efd5439 - QuartPos.fromSection(arg1_m1d9170ba2efd5439),
            arg4_m1d9170ba2efd5439,
            arg5_m1d9170ba2efd5439 - QuartPos.fromSection(arg2_m1d9170ba2efd5439)
         )
         : Double.MAX_VALUE;
   }

   @Nullable
   private Holder<Biome> blendBiome(int arg0_m04bacd42c7a88d3f, int arg1_m04bacd42c7a88d3f, int arg2_m04bacd42c7a88d3f) {
      MutableDouble local4_1_m04bacd42c7a88d3f = new MutableDouble(Double.POSITIVE_INFINITY);
      MutableObject<Holder<Biome>> local5_2_m04bacd42c7a88d3f = new MutableObject<>();
      this.heightAndBiomeBlendingData
         .forEach(
            (arg5_mfa8f94895b2822e9, arg6_mfa8f94895b2822e9) -> arg6_mfa8f94895b2822e9.iterateBiomes(
               QuartPos.fromSection(ChunkPos.getX(arg5_mfa8f94895b2822e9)),
               arg1_m04bacd42c7a88d3f,
               QuartPos.fromSection(ChunkPos.getZ(arg5_mfa8f94895b2822e9)),
               (arg4_m33f2938f56de1cb8, arg5_m33f2938f56de1cb8, arg6_m33f2938f56de1cb8) -> {
                  double local7_1_m33f2938f56de1cb8 = Mth.length(
                     arg0_m04bacd42c7a88d3f - arg4_m33f2938f56de1cb8, arg2_m04bacd42c7a88d3f - arg5_m33f2938f56de1cb8
                  );
                  if (!(local7_1_m33f2938f56de1cb8 > HEIGHT_BLENDING_RANGE_CELLS) && local7_1_m33f2938f56de1cb8 < local4_1_m04bacd42c7a88d3f.doubleValue()) {
                     local5_2_m04bacd42c7a88d3f.setValue(arg6_m33f2938f56de1cb8);
                     local4_1_m04bacd42c7a88d3f.setValue(local7_1_m33f2938f56de1cb8);
                  }
               }
            )
         );
      if (local4_1_m04bacd42c7a88d3f.doubleValue() == Double.POSITIVE_INFINITY) {
         return null;
      }

      double local6_4_m04bacd42c7a88d3f = SHIFT_NOISE.getValue(arg0_m04bacd42c7a88d3f, 0.0, arg2_m04bacd42c7a88d3f) * 12.0;
      double local8_5_m04bacd42c7a88d3f = Mth.clamp(
         (local4_1_m04bacd42c7a88d3f.doubleValue() + local6_4_m04bacd42c7a88d3f) / (HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0
      );
      return local8_5_m04bacd42c7a88d3f > 0.5 ? null : local5_2_m04bacd42c7a88d3f.getValue();
   }

   public record BlendingOutput(double alpha, double blendingOffset) {
   }

   interface CellValueGetter {
      double get(BlendingData var1, int var2, int var3, int var4);
   }

   public interface DistanceGetter {
      double getDistance(double var1, double var3, double var5);
   }
}

package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class SurfaceSystem {
   private static final BlockState WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultBlockState();
   private static final BlockState ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
   private static final BlockState TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();
   private static final BlockState YELLOW_TERRACOTTA = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
   private static final BlockState BROWN_TERRACOTTA = Blocks.BROWN_TERRACOTTA.defaultBlockState();
   private static final BlockState RED_TERRACOTTA = Blocks.RED_TERRACOTTA.defaultBlockState();
   private static final BlockState LIGHT_GRAY_TERRACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
   private static final BlockState PACKED_ICE = Blocks.PACKED_ICE.defaultBlockState();
   private static final BlockState SNOW_BLOCK = Blocks.SNOW_BLOCK.defaultBlockState();
   private final BlockState defaultBlock;
   private final int seaLevel;
   private final BlockState[] clayBands;
   private final NormalNoise clayBandsOffsetNoise;
   private final NormalNoise badlandsPillarNoise;
   private final NormalNoise badlandsPillarRoofNoise;
   private final NormalNoise badlandsSurfaceNoise;
   private final NormalNoise icebergPillarNoise;
   private final NormalNoise icebergPillarRoofNoise;
   private final NormalNoise icebergSurfaceNoise;
   private final PositionalRandomFactory noiseRandom;
   private final NormalNoise surfaceNoise;
   private final NormalNoise surfaceSecondaryNoise;

   private boolean isStone(BlockState arg0_mb03162846ce53cf3) {
      return !arg0_mb03162846ce53cf3.isAir() && arg0_mb03162846ce53cf3.getFluidState().isEmpty();
   }

   @Deprecated
   public Optional<BlockState> topMaterial(
      SurfaceRules.RuleSource arg0_m8c25da0b2eeb16dc,
      CarvingContext arg1_m8c25da0b2eeb16dc,
      Function<BlockPos, Holder<Biome>> arg2_m8c25da0b2eeb16dc,
      ChunkAccess arg3_m8c25da0b2eeb16dc,
      NoiseChunk arg4_m8c25da0b2eeb16dc,
      BlockPos arg5_m8c25da0b2eeb16dc,
      boolean arg6_m8c25da0b2eeb16dc
   ) {
      SurfaceRules.Context local8_1_m8c25da0b2eeb16dc = new SurfaceRules.Context(
         this,
         arg1_m8c25da0b2eeb16dc.randomState(),
         arg3_m8c25da0b2eeb16dc,
         arg4_m8c25da0b2eeb16dc,
         arg2_m8c25da0b2eeb16dc,
         arg1_m8c25da0b2eeb16dc.registryAccess().lookupOrThrow(Registries.BIOME),
         arg1_m8c25da0b2eeb16dc
      );
      SurfaceRules.SurfaceRule local9_2_m8c25da0b2eeb16dc = arg0_m8c25da0b2eeb16dc.apply(local8_1_m8c25da0b2eeb16dc);
      int local10_3_m8c25da0b2eeb16dc = arg5_m8c25da0b2eeb16dc.getX();
      int local11_4_m8c25da0b2eeb16dc = arg5_m8c25da0b2eeb16dc.getY();
      int local12_5_m8c25da0b2eeb16dc = arg5_m8c25da0b2eeb16dc.getZ();
      local8_1_m8c25da0b2eeb16dc.updateXZ(local10_3_m8c25da0b2eeb16dc, local12_5_m8c25da0b2eeb16dc);
      local8_1_m8c25da0b2eeb16dc.updateY(
         1,
         1,
         arg6_m8c25da0b2eeb16dc ? local11_4_m8c25da0b2eeb16dc + 1 : Integer.MIN_VALUE,
         local10_3_m8c25da0b2eeb16dc,
         local11_4_m8c25da0b2eeb16dc,
         local12_5_m8c25da0b2eeb16dc
      );
      BlockState local13_8_m8c25da0b2eeb16dc = local9_2_m8c25da0b2eeb16dc.tryApply(
         local10_3_m8c25da0b2eeb16dc, local11_4_m8c25da0b2eeb16dc, local12_5_m8c25da0b2eeb16dc
      );
      return Optional.ofNullable(local13_8_m8c25da0b2eeb16dc);
   }

   private static void makeBands(
      RandomSource arg0_m57f04d5b491b8490, BlockState[] arg1_m57f04d5b491b8490, int arg2_m57f04d5b491b8490, BlockState arg3_m57f04d5b491b8490
   ) {
      int local4_1_m57f04d5b491b8490 = arg0_m57f04d5b491b8490.nextIntBetweenInclusive(6, 15);

      for (int local5_2_m57f04d5b491b8490 = 0; local5_2_m57f04d5b491b8490 < local4_1_m57f04d5b491b8490; local5_2_m57f04d5b491b8490++) {
         int local6_3_m57f04d5b491b8490 = arg2_m57f04d5b491b8490 + arg0_m57f04d5b491b8490.nextInt(3);
         int local7_4_m57f04d5b491b8490 = arg0_m57f04d5b491b8490.nextInt(arg1_m57f04d5b491b8490.length);

         for (int local8_5_m57f04d5b491b8490 = 0;
            local7_4_m57f04d5b491b8490 + local8_5_m57f04d5b491b8490 < arg1_m57f04d5b491b8490.length && local8_5_m57f04d5b491b8490 < local6_3_m57f04d5b491b8490;
            local8_5_m57f04d5b491b8490++
         ) {
            arg1_m57f04d5b491b8490[local7_4_m57f04d5b491b8490 + local8_5_m57f04d5b491b8490] = arg3_m57f04d5b491b8490;
         }
      }
   }

   protected BlockState getBand(int arg0_md403d1f814b7bc48, int arg1_md403d1f814b7bc48, int arg2_md403d1f814b7bc48) {
      int local4_1_md403d1f814b7bc48 = (int)Math.round(this.clayBandsOffsetNoise.getValue(arg0_md403d1f814b7bc48, 0.0, arg2_md403d1f814b7bc48) * 4.0);
      return this.clayBands[(arg1_md403d1f814b7bc48 + local4_1_md403d1f814b7bc48 + this.clayBands.length) % this.clayBands.length];
   }

   protected int getSurfaceDepth(int arg0_mb9f32eb8fd8977ff, int arg1_mb9f32eb8fd8977ff) {
      double local3_1_mb9f32eb8fd8977ff = this.surfaceNoise.getValue(arg0_mb9f32eb8fd8977ff, 0.0, arg1_mb9f32eb8fd8977ff);
      return (int)(local3_1_mb9f32eb8fd8977ff * 2.75 + 3.0 + this.noiseRandom.at(arg0_mb9f32eb8fd8977ff, 0, arg1_mb9f32eb8fd8977ff).nextDouble() * 0.25);
   }

   protected double getSurfaceSecondary(int arg0_md0335dc589aeaa53, int arg1_md0335dc589aeaa53) {
      return this.surfaceSecondaryNoise.getValue(arg0_md0335dc589aeaa53, 0.0, arg1_md0335dc589aeaa53);
   }

   public SurfaceSystem(
      RandomState arg0_m5f7a7f58205b9859, BlockState arg1_m5f7a7f58205b9859, int arg2_m5f7a7f58205b9859, PositionalRandomFactory arg3_m5f7a7f58205b9859
   ) {
      this.defaultBlock = arg1_m5f7a7f58205b9859;
      this.seaLevel = arg2_m5f7a7f58205b9859;
      this.noiseRandom = arg3_m5f7a7f58205b9859;
      this.clayBandsOffsetNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.CLAY_BANDS_OFFSET);
      this.clayBands = generateBands(arg3_m5f7a7f58205b9859.fromHashOf(ResourceLocation.withDefaultNamespace("clay_bands")));
      this.surfaceNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.SURFACE);
      this.surfaceSecondaryNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.SURFACE_SECONDARY);
      this.badlandsPillarNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.BADLANDS_PILLAR);
      this.badlandsPillarRoofNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.BADLANDS_PILLAR_ROOF);
      this.badlandsSurfaceNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.BADLANDS_SURFACE);
      this.icebergPillarNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.ICEBERG_PILLAR);
      this.icebergPillarRoofNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.ICEBERG_PILLAR_ROOF);
      this.icebergSurfaceNoise = arg0_m5f7a7f58205b9859.getOrCreateNoise(Noises.ICEBERG_SURFACE);
   }

   private static BlockState[] generateBands(RandomSource arg0_m6e901445b139f641) {
      BlockState[] local1_1_m6e901445b139f641 = new BlockState[192];
      Arrays.fill(local1_1_m6e901445b139f641, TERRACOTTA);

      for (int local2_2_m6e901445b139f641 = 0; local2_2_m6e901445b139f641 < local1_1_m6e901445b139f641.length; local2_2_m6e901445b139f641++) {
         local2_2_m6e901445b139f641 += arg0_m6e901445b139f641.nextInt(5) + 1;
         if (local2_2_m6e901445b139f641 < local1_1_m6e901445b139f641.length) {
            local1_1_m6e901445b139f641[local2_2_m6e901445b139f641] = ORANGE_TERRACOTTA;
         }
      }

      makeBands(arg0_m6e901445b139f641, local1_1_m6e901445b139f641, 1, YELLOW_TERRACOTTA);
      makeBands(arg0_m6e901445b139f641, local1_1_m6e901445b139f641, 2, BROWN_TERRACOTTA);
      makeBands(arg0_m6e901445b139f641, local1_1_m6e901445b139f641, 1, RED_TERRACOTTA);
      int local2_5_m6e901445b139f641 = arg0_m6e901445b139f641.nextIntBetweenInclusive(9, 15);
      int local3_6_m6e901445b139f641 = 0;

      for (int local4_7_m6e901445b139f641 = 0;
         local3_6_m6e901445b139f641 < local2_5_m6e901445b139f641 && local4_7_m6e901445b139f641 < local1_1_m6e901445b139f641.length;
         local4_7_m6e901445b139f641 += arg0_m6e901445b139f641.nextInt(16) + 4
      ) {
         local1_1_m6e901445b139f641[local4_7_m6e901445b139f641] = WHITE_TERRACOTTA;
         if (local4_7_m6e901445b139f641 - 1 > 0 && arg0_m6e901445b139f641.nextBoolean()) {
            local1_1_m6e901445b139f641[local4_7_m6e901445b139f641 - 1] = LIGHT_GRAY_TERRACOTTA;
         }

         if (local4_7_m6e901445b139f641 + 1 < local1_1_m6e901445b139f641.length && arg0_m6e901445b139f641.nextBoolean()) {
            local1_1_m6e901445b139f641[local4_7_m6e901445b139f641 + 1] = LIGHT_GRAY_TERRACOTTA;
         }

         local3_6_m6e901445b139f641++;
      }

      return local1_1_m6e901445b139f641;
   }

   public void buildSurface(
      RandomState arg0_me35ce86164862b76,
      BiomeManager arg1_me35ce86164862b76,
      Registry<Biome> arg2_me35ce86164862b76,
      boolean arg3_me35ce86164862b76,
      WorldGenerationContext arg4_me35ce86164862b76,
      final ChunkAccess arg5_me35ce86164862b76,
      NoiseChunk arg6_me35ce86164862b76,
      SurfaceRules.RuleSource arg7_me35ce86164862b76
   ) {
      final BlockPos.MutableBlockPos local9_1_me35ce86164862b76 = new BlockPos.MutableBlockPos();
      final ChunkPos local10_2_me35ce86164862b76 = arg5_me35ce86164862b76.getPos();
      int local11_3_me35ce86164862b76 = local10_2_me35ce86164862b76.getMinBlockX();
      int local12_4_me35ce86164862b76 = local10_2_me35ce86164862b76.getMinBlockZ();
      BlockColumn local13_5_me35ce86164862b76 = new BlockColumn() {
         @Override
         public BlockState getBlock(int arg0_m179bb7fcf099367f) {
            return arg5_me35ce86164862b76.getBlockState(local9_1_me35ce86164862b76.setY(arg0_m179bb7fcf099367f));
         }

         @Override
         public String toString() {
            return "ChunkBlockColumn " + local10_2_me35ce86164862b76;
         }

         @Override
         public void setBlock(int arg0_ma756d14d29adb661, BlockState arg1_ma756d14d29adb661) {
            LevelHeightAccessor local3_1_ma756d14d29adb661 = arg5_me35ce86164862b76.getHeightAccessorForGeneration();
            if (local3_1_ma756d14d29adb661.isInsideBuildHeight(arg0_ma756d14d29adb661)) {
               arg5_me35ce86164862b76.setBlockState(local9_1_me35ce86164862b76.setY(arg0_ma756d14d29adb661), arg1_ma756d14d29adb661, false);
               if (!arg1_ma756d14d29adb661.getFluidState().isEmpty()) {
                  arg5_me35ce86164862b76.markPosForPostprocessing(local9_1_me35ce86164862b76);
               }
            }
         }
      };
      SurfaceRules.Context local14_6_me35ce86164862b76 = new SurfaceRules.Context(
         this,
         arg0_me35ce86164862b76,
         arg5_me35ce86164862b76,
         arg6_me35ce86164862b76,
         arg1_me35ce86164862b76::getBiome,
         arg2_me35ce86164862b76,
         arg4_me35ce86164862b76
      );
      SurfaceRules.SurfaceRule local15_7_me35ce86164862b76 = arg7_me35ce86164862b76.apply(local14_6_me35ce86164862b76);
      BlockPos.MutableBlockPos local16_8_me35ce86164862b76 = new BlockPos.MutableBlockPos();

      for (int local17_9_me35ce86164862b76 = 0; local17_9_me35ce86164862b76 < 16; local17_9_me35ce86164862b76++) {
         for (int local18_10_me35ce86164862b76 = 0; local18_10_me35ce86164862b76 < 16; local18_10_me35ce86164862b76++) {
            int local19_11_me35ce86164862b76 = local11_3_me35ce86164862b76 + local17_9_me35ce86164862b76;
            int local20_12_me35ce86164862b76 = local12_4_me35ce86164862b76 + local18_10_me35ce86164862b76;
            int local21_13_me35ce86164862b76 = arg5_me35ce86164862b76.getHeight(
                  Heightmap.Types.WORLD_SURFACE_WG, local17_9_me35ce86164862b76, local18_10_me35ce86164862b76
               )
               + 1;
            local9_1_me35ce86164862b76.setX(local19_11_me35ce86164862b76).setZ(local20_12_me35ce86164862b76);
            Holder<Biome> local22_16_me35ce86164862b76 = arg1_me35ce86164862b76.getBiome(
               local16_8_me35ce86164862b76.set(
                  local19_11_me35ce86164862b76, arg3_me35ce86164862b76 ? 0 : local21_13_me35ce86164862b76, local20_12_me35ce86164862b76
               )
            );
            if (local22_16_me35ce86164862b76.is(Biomes.ERODED_BADLANDS)) {
               this.erodedBadlandsExtension(
                  local13_5_me35ce86164862b76, local19_11_me35ce86164862b76, local20_12_me35ce86164862b76, local21_13_me35ce86164862b76, arg5_me35ce86164862b76
               );
            }

            int local23_18_me35ce86164862b76 = arg5_me35ce86164862b76.getHeight(
                  Heightmap.Types.WORLD_SURFACE_WG, local17_9_me35ce86164862b76, local18_10_me35ce86164862b76
               )
               + 1;
            local14_6_me35ce86164862b76.updateXZ(local19_11_me35ce86164862b76, local20_12_me35ce86164862b76);
            int local24_19_me35ce86164862b76 = 0;
            int local25_20_me35ce86164862b76 = Integer.MIN_VALUE;
            int local26_21_me35ce86164862b76 = Integer.MAX_VALUE;
            int local27_22_me35ce86164862b76 = arg5_me35ce86164862b76.getMinY();

            for (int local28_23_me35ce86164862b76 = local23_18_me35ce86164862b76;
               local28_23_me35ce86164862b76 >= local27_22_me35ce86164862b76;
               local28_23_me35ce86164862b76--
            ) {
               BlockState local29_24_me35ce86164862b76 = local13_5_me35ce86164862b76.getBlock(local28_23_me35ce86164862b76);
               if (local29_24_me35ce86164862b76.isAir()) {
                  local24_19_me35ce86164862b76 = 0;
                  local25_20_me35ce86164862b76 = Integer.MIN_VALUE;
               } else if (!local29_24_me35ce86164862b76.getFluidState().isEmpty()) {
                  if (local25_20_me35ce86164862b76 == Integer.MIN_VALUE) {
                     local25_20_me35ce86164862b76 = local28_23_me35ce86164862b76 + 1;
                  }
               } else {
                  if (local26_21_me35ce86164862b76 >= local28_23_me35ce86164862b76) {
                     local26_21_me35ce86164862b76 = DimensionType.WAY_BELOW_MIN_Y;

                     for (int local30_27_me35ce86164862b76 = local28_23_me35ce86164862b76 - 1;
                        local30_27_me35ce86164862b76 >= local27_22_me35ce86164862b76 - 1;
                        local30_27_me35ce86164862b76--
                     ) {
                        BlockState local31_28_me35ce86164862b76 = local13_5_me35ce86164862b76.getBlock(local30_27_me35ce86164862b76);
                        if (!this.isStone(local31_28_me35ce86164862b76)) {
                           local26_21_me35ce86164862b76 = local30_27_me35ce86164862b76 + 1;
                           break;
                        }
                     }
                  }

                  local24_19_me35ce86164862b76++;
                  int local30_31_me35ce86164862b76 = local28_23_me35ce86164862b76 - local26_21_me35ce86164862b76 + 1;
                  local14_6_me35ce86164862b76.updateY(
                     local24_19_me35ce86164862b76,
                     local30_31_me35ce86164862b76,
                     local25_20_me35ce86164862b76,
                     local19_11_me35ce86164862b76,
                     local28_23_me35ce86164862b76,
                     local20_12_me35ce86164862b76
                  );
                  if (local29_24_me35ce86164862b76 == this.defaultBlock) {
                     BlockState local31_32_me35ce86164862b76 = local15_7_me35ce86164862b76.tryApply(
                        local19_11_me35ce86164862b76, local28_23_me35ce86164862b76, local20_12_me35ce86164862b76
                     );
                     if (local31_32_me35ce86164862b76 != null) {
                        local13_5_me35ce86164862b76.setBlock(local28_23_me35ce86164862b76, local31_32_me35ce86164862b76);
                     }
                  }
               }
            }

            if (local22_16_me35ce86164862b76.is(Biomes.FROZEN_OCEAN) || local22_16_me35ce86164862b76.is(Biomes.DEEP_FROZEN_OCEAN)) {
               this.frozenOceanExtension(
                  local14_6_me35ce86164862b76.getMinSurfaceLevel(),
                  local22_16_me35ce86164862b76.value(),
                  local13_5_me35ce86164862b76,
                  local16_8_me35ce86164862b76,
                  local19_11_me35ce86164862b76,
                  local20_12_me35ce86164862b76,
                  local21_13_me35ce86164862b76
               );
            }
         }
      }
   }

   private void frozenOceanExtension(
      int arg0_m34f50826417c3098,
      Biome arg1_m34f50826417c3098,
      BlockColumn arg2_m34f50826417c3098,
      BlockPos.MutableBlockPos arg3_m34f50826417c3098,
      int arg4_m34f50826417c3098,
      int arg5_m34f50826417c3098,
      int arg6_m34f50826417c3098
   ) {
      double local8_1_m34f50826417c3098 = 1.28;
      double local10_2_m34f50826417c3098 = Math.min(
         Math.abs(this.icebergSurfaceNoise.getValue(arg4_m34f50826417c3098, 0.0, arg5_m34f50826417c3098) * 8.25),
         this.icebergPillarNoise.getValue(arg4_m34f50826417c3098 * 1.28, 0.0, arg5_m34f50826417c3098 * 1.28) * 15.0
      );
      if (!(local10_2_m34f50826417c3098 <= 1.8)) {
         double local12_3_m34f50826417c3098 = 1.17;
         double local14_4_m34f50826417c3098 = 1.5;
         double local16_5_m34f50826417c3098 = Math.abs(
            this.icebergPillarRoofNoise.getValue(arg4_m34f50826417c3098 * 1.17, 0.0, arg5_m34f50826417c3098 * 1.17) * 1.5
         );
         double local18_6_m34f50826417c3098 = Math.min(
            local10_2_m34f50826417c3098 * local10_2_m34f50826417c3098 * 1.2, Math.ceil(local16_5_m34f50826417c3098 * 40.0) + 14.0
         );
         if (arg1_m34f50826417c3098.shouldMeltFrozenOceanIcebergSlightly(
            arg3_m34f50826417c3098.set(arg4_m34f50826417c3098, this.seaLevel, arg5_m34f50826417c3098), this.seaLevel
         )) {
            local18_6_m34f50826417c3098 -= 2.0;
         }

         double local20_8_m34f50826417c3098;
         if (local18_6_m34f50826417c3098 > 2.0) {
            local20_8_m34f50826417c3098 = this.seaLevel - local18_6_m34f50826417c3098 - 7.0;
            local18_6_m34f50826417c3098 += this.seaLevel;
         } else {
            local18_6_m34f50826417c3098 = 0.0;
            local20_8_m34f50826417c3098 = 0.0;
         }

         double local22_11_m34f50826417c3098 = local18_6_m34f50826417c3098;
         RandomSource local24_12_m34f50826417c3098 = this.noiseRandom.at(arg4_m34f50826417c3098, 0, arg5_m34f50826417c3098);
         int local25_13_m34f50826417c3098 = 2 + local24_12_m34f50826417c3098.nextInt(4);
         int local26_14_m34f50826417c3098 = this.seaLevel + 18 + local24_12_m34f50826417c3098.nextInt(10);
         int local27_15_m34f50826417c3098 = 0;

         for (int local28_16_m34f50826417c3098 = Math.max(arg6_m34f50826417c3098, (int)local18_6_m34f50826417c3098 + 1);
            local28_16_m34f50826417c3098 >= arg0_m34f50826417c3098;
            local28_16_m34f50826417c3098--
         ) {
            if (arg2_m34f50826417c3098.getBlock(local28_16_m34f50826417c3098).isAir()
                  && local28_16_m34f50826417c3098 < (int)local22_11_m34f50826417c3098
                  && local24_12_m34f50826417c3098.nextDouble() > 0.01
               || arg2_m34f50826417c3098.getBlock(local28_16_m34f50826417c3098).is(Blocks.WATER)
                  && local28_16_m34f50826417c3098 > (int)local20_8_m34f50826417c3098
                  && local28_16_m34f50826417c3098 < this.seaLevel
                  && local20_8_m34f50826417c3098 != 0.0
                  && local24_12_m34f50826417c3098.nextDouble() > 0.15) {
               if (local27_15_m34f50826417c3098 <= local25_13_m34f50826417c3098 && local28_16_m34f50826417c3098 > local26_14_m34f50826417c3098) {
                  arg2_m34f50826417c3098.setBlock(local28_16_m34f50826417c3098, SNOW_BLOCK);
                  local27_15_m34f50826417c3098++;
               } else {
                  arg2_m34f50826417c3098.setBlock(local28_16_m34f50826417c3098, PACKED_ICE);
               }
            }
         }
      }
   }

   private void erodedBadlandsExtension(
      BlockColumn arg0_m8894f195b7902641,
      int arg1_m8894f195b7902641,
      int arg2_m8894f195b7902641,
      int arg3_m8894f195b7902641,
      LevelHeightAccessor arg4_m8894f195b7902641
   ) {
      double local6_1_m8894f195b7902641 = 0.2;
      double local8_2_m8894f195b7902641 = Math.min(
         Math.abs(this.badlandsSurfaceNoise.getValue(arg1_m8894f195b7902641, 0.0, arg2_m8894f195b7902641) * 8.25),
         this.badlandsPillarNoise.getValue(arg1_m8894f195b7902641 * 0.2, 0.0, arg2_m8894f195b7902641 * 0.2) * 15.0
      );
      if (!(local8_2_m8894f195b7902641 <= 0.0)) {
         double local10_3_m8894f195b7902641 = 0.75;
         double local12_4_m8894f195b7902641 = 1.5;
         double local14_5_m8894f195b7902641 = Math.abs(
            this.badlandsPillarRoofNoise.getValue(arg1_m8894f195b7902641 * 0.75, 0.0, arg2_m8894f195b7902641 * 0.75) * 1.5
         );
         double local16_6_m8894f195b7902641 = 64.0
            + Math.min(local8_2_m8894f195b7902641 * local8_2_m8894f195b7902641 * 2.5, Math.ceil(local14_5_m8894f195b7902641 * 50.0) + 24.0);
         int local18_7_m8894f195b7902641 = Mth.floor(local16_6_m8894f195b7902641);
         if (arg3_m8894f195b7902641 <= local18_7_m8894f195b7902641) {
            for (int local19_8_m8894f195b7902641 = local18_7_m8894f195b7902641;
               local19_8_m8894f195b7902641 >= arg4_m8894f195b7902641.getMinY();
               local19_8_m8894f195b7902641--
            ) {
               BlockState local20_9_m8894f195b7902641 = arg0_m8894f195b7902641.getBlock(local19_8_m8894f195b7902641);
               if (local20_9_m8894f195b7902641.is(this.defaultBlock.getBlock())) {
                  break;
               }

               if (local20_9_m8894f195b7902641.is(Blocks.WATER)) {
                  return;
               }
            }

            for (int local19_13_m8894f195b7902641 = local18_7_m8894f195b7902641;
               local19_13_m8894f195b7902641 >= arg4_m8894f195b7902641.getMinY() && arg0_m8894f195b7902641.getBlock(local19_13_m8894f195b7902641).isAir();
               local19_13_m8894f195b7902641--
            ) {
               arg0_m8894f195b7902641.setBlock(local19_13_m8894f195b7902641, this.defaultBlock);
            }
         }
      }
   }

   public int getSeaLevel() {
      return this.seaLevel;
   }
}

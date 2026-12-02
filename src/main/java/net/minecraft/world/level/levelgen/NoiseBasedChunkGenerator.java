package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Suppliers;
import com.google.common.collect.Sets;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.text.DecimalFormat;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import org.apache.commons.lang3.mutable.MutableObject;

public final class NoiseBasedChunkGenerator extends ChunkGenerator {
   public static final MapCodec<NoiseBasedChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m0e1e6658bbc6044c -> arg0_m0e1e6658bbc6044c.group(
            BiomeSource.CODEC.fieldOf("biome_source").forGetter(arg0_me733fdb8f73465bd -> arg0_me733fdb8f73465bd.biomeSource),
            NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(arg0_m0247c8248555610b -> arg0_m0247c8248555610b.settings)
         )
         .apply(arg0_m0e1e6658bbc6044c, arg0_m0e1e6658bbc6044c.stable(NoiseBasedChunkGenerator::new))
   );
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private final Holder<NoiseGeneratorSettings> settings;
   private final Supplier<Aquifer.FluidPicker> globalFluidPicker;

   private static Aquifer.FluidPicker createFluidPicker(NoiseGeneratorSettings arg0_m8ba9252000a51bd0) {
      Aquifer.FluidStatus local1_1_m8ba9252000a51bd0 = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
      int local2_2_m8ba9252000a51bd0 = arg0_m8ba9252000a51bd0.seaLevel();
      Aquifer.FluidStatus local3_3_m8ba9252000a51bd0 = new Aquifer.FluidStatus(local2_2_m8ba9252000a51bd0, arg0_m8ba9252000a51bd0.defaultFluid());
      new Aquifer.FluidStatus(DimensionType.MIN_Y * 2, Blocks.AIR.defaultBlockState());
      return (arg3_m826b47fce574a7d0, arg4_m826b47fce574a7d0, arg5_m826b47fce574a7d0) -> arg4_m826b47fce574a7d0 < Math.min(-54, local2_2_m8ba9252000a51bd0)
         ? local1_1_m8ba9252000a51bd0
         : local3_3_m8ba9252000a51bd0;
   }

   @VisibleForTesting
   public void buildSurface(
      ChunkAccess arg0_m42158b332a1290fa,
      WorldGenerationContext arg1_m42158b332a1290fa,
      RandomState arg2_m42158b332a1290fa,
      StructureManager arg3_m42158b332a1290fa,
      BiomeManager arg4_m42158b332a1290fa,
      Registry<Biome> arg5_m42158b332a1290fa,
      Blender arg6_m42158b332a1290fa
   ) {
      NoiseChunk local8_1_m42158b332a1290fa = arg0_m42158b332a1290fa.getOrCreateNoiseChunk(
         arg3_m6b7f18f86a138691 -> this.createNoiseChunk(arg3_m6b7f18f86a138691, arg3_m42158b332a1290fa, arg6_m42158b332a1290fa, arg2_m42158b332a1290fa)
      );
      NoiseGeneratorSettings local9_2_m42158b332a1290fa = this.settings.value();
      arg2_m42158b332a1290fa.surfaceSystem()
         .buildSurface(
            arg2_m42158b332a1290fa,
            arg4_m42158b332a1290fa,
            arg5_m42158b332a1290fa,
            local9_2_m42158b332a1290fa.useLegacyRandomSource(),
            arg1_m42158b332a1290fa,
            arg0_m42158b332a1290fa,
            local8_1_m42158b332a1290fa,
            local9_2_m42158b332a1290fa.surfaceRule()
         );
   }

   public NoiseBasedChunkGenerator(BiomeSource arg0_m64ba06259a1d478a, Holder<NoiseGeneratorSettings> arg1_m64ba06259a1d478a) {
      super(arg0_m64ba06259a1d478a);
      this.settings = arg1_m64ba06259a1d478a;
      this.globalFluidPicker = Suppliers.memoize(() -> createFluidPicker(arg1_m64ba06259a1d478a.value()));
   }

   @Override
   public int getSeaLevel() {
      return this.settings.value().seaLevel();
   }

   @Override
   public void buildSurface(
      WorldGenRegion arg0_m447331df72ffd311, StructureManager arg1_m447331df72ffd311, RandomState arg2_m447331df72ffd311, ChunkAccess arg3_m447331df72ffd311
   ) {
      if (!SharedConstants.debugVoidTerrain(arg3_m447331df72ffd311.getPos())) {
         WorldGenerationContext local5_1_m447331df72ffd311 = new WorldGenerationContext(this, arg0_m447331df72ffd311);
         this.buildSurface(
            arg3_m447331df72ffd311,
            local5_1_m447331df72ffd311,
            arg2_m447331df72ffd311,
            arg1_m447331df72ffd311,
            arg0_m447331df72ffd311.getBiomeManager(),
            arg0_m447331df72ffd311.registryAccess().lookupOrThrow(Registries.BIOME),
            Blender.of(arg0_m447331df72ffd311)
         );
      }
   }

   public boolean stable(ResourceKey<NoiseGeneratorSettings> arg0_mfdd5dcf1c78a9e86) {
      return this.settings.is(arg0_mfdd5dcf1c78a9e86);
   }

   @Override
   public int getGenDepth() {
      return this.settings.value().noiseSettings().height();
   }

   private ChunkAccess doFill(
      Blender arg0_m2fe1f5381a1d0a48,
      StructureManager arg1_m2fe1f5381a1d0a48,
      RandomState arg2_m2fe1f5381a1d0a48,
      ChunkAccess arg3_m2fe1f5381a1d0a48,
      int arg4_m2fe1f5381a1d0a48,
      int arg5_m2fe1f5381a1d0a48
   ) {
      NoiseChunk local7_1_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getOrCreateNoiseChunk(
         arg3_mca6cb00268d16844 -> this.createNoiseChunk(arg3_mca6cb00268d16844, arg1_m2fe1f5381a1d0a48, arg0_m2fe1f5381a1d0a48, arg2_m2fe1f5381a1d0a48)
      );
      Heightmap local8_2_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
      Heightmap local9_3_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
      ChunkPos local10_4_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getPos();
      int local11_5_m2fe1f5381a1d0a48 = local10_4_m2fe1f5381a1d0a48.getMinBlockX();
      int local12_6_m2fe1f5381a1d0a48 = local10_4_m2fe1f5381a1d0a48.getMinBlockZ();
      Aquifer local13_7_m2fe1f5381a1d0a48 = local7_1_m2fe1f5381a1d0a48.aquifer();
      local7_1_m2fe1f5381a1d0a48.initializeForFirstCellX();
      BlockPos.MutableBlockPos local14_8_m2fe1f5381a1d0a48 = new BlockPos.MutableBlockPos();
      int local15_9_m2fe1f5381a1d0a48 = local7_1_m2fe1f5381a1d0a48.cellWidth();
      int local16_10_m2fe1f5381a1d0a48 = local7_1_m2fe1f5381a1d0a48.cellHeight();
      int local17_11_m2fe1f5381a1d0a48 = 16 / local15_9_m2fe1f5381a1d0a48;
      int local18_12_m2fe1f5381a1d0a48 = 16 / local15_9_m2fe1f5381a1d0a48;

      for (int local19_13_m2fe1f5381a1d0a48 = 0; local19_13_m2fe1f5381a1d0a48 < local17_11_m2fe1f5381a1d0a48; local19_13_m2fe1f5381a1d0a48++) {
         local7_1_m2fe1f5381a1d0a48.advanceCellX(local19_13_m2fe1f5381a1d0a48);

         for (int local20_14_m2fe1f5381a1d0a48 = 0; local20_14_m2fe1f5381a1d0a48 < local18_12_m2fe1f5381a1d0a48; local20_14_m2fe1f5381a1d0a48++) {
            int local21_15_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getSectionsCount() - 1;
            LevelChunkSection local22_16_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getSection(local21_15_m2fe1f5381a1d0a48);

            for (int local23_17_m2fe1f5381a1d0a48 = arg5_m2fe1f5381a1d0a48 - 1; local23_17_m2fe1f5381a1d0a48 >= 0; local23_17_m2fe1f5381a1d0a48--) {
               local7_1_m2fe1f5381a1d0a48.selectCellYZ(local23_17_m2fe1f5381a1d0a48, local20_14_m2fe1f5381a1d0a48);

               for (int local24_18_m2fe1f5381a1d0a48 = local16_10_m2fe1f5381a1d0a48 - 1; local24_18_m2fe1f5381a1d0a48 >= 0; local24_18_m2fe1f5381a1d0a48--) {
                  int local25_19_m2fe1f5381a1d0a48 = (arg4_m2fe1f5381a1d0a48 + local23_17_m2fe1f5381a1d0a48) * local16_10_m2fe1f5381a1d0a48
                     + local24_18_m2fe1f5381a1d0a48;
                  int local26_20_m2fe1f5381a1d0a48 = local25_19_m2fe1f5381a1d0a48 & 15;
                  int local27_21_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getSectionIndex(local25_19_m2fe1f5381a1d0a48);
                  if (local21_15_m2fe1f5381a1d0a48 != local27_21_m2fe1f5381a1d0a48) {
                     local21_15_m2fe1f5381a1d0a48 = local27_21_m2fe1f5381a1d0a48;
                     local22_16_m2fe1f5381a1d0a48 = arg3_m2fe1f5381a1d0a48.getSection(local27_21_m2fe1f5381a1d0a48);
                  }

                  double local28_23_m2fe1f5381a1d0a48 = (double)local24_18_m2fe1f5381a1d0a48 / local16_10_m2fe1f5381a1d0a48;
                  local7_1_m2fe1f5381a1d0a48.updateForY(local25_19_m2fe1f5381a1d0a48, local28_23_m2fe1f5381a1d0a48);

                  for (int local30_24_m2fe1f5381a1d0a48 = 0; local30_24_m2fe1f5381a1d0a48 < local15_9_m2fe1f5381a1d0a48; local30_24_m2fe1f5381a1d0a48++) {
                     int local31_25_m2fe1f5381a1d0a48 = local11_5_m2fe1f5381a1d0a48
                        + local19_13_m2fe1f5381a1d0a48 * local15_9_m2fe1f5381a1d0a48
                        + local30_24_m2fe1f5381a1d0a48;
                     int local32_26_m2fe1f5381a1d0a48 = local31_25_m2fe1f5381a1d0a48 & 15;
                     double local33_27_m2fe1f5381a1d0a48 = (double)local30_24_m2fe1f5381a1d0a48 / local15_9_m2fe1f5381a1d0a48;
                     local7_1_m2fe1f5381a1d0a48.updateForX(local31_25_m2fe1f5381a1d0a48, local33_27_m2fe1f5381a1d0a48);

                     for (int local35_28_m2fe1f5381a1d0a48 = 0; local35_28_m2fe1f5381a1d0a48 < local15_9_m2fe1f5381a1d0a48; local35_28_m2fe1f5381a1d0a48++) {
                        int local36_29_m2fe1f5381a1d0a48 = local12_6_m2fe1f5381a1d0a48
                           + local20_14_m2fe1f5381a1d0a48 * local15_9_m2fe1f5381a1d0a48
                           + local35_28_m2fe1f5381a1d0a48;
                        int local37_30_m2fe1f5381a1d0a48 = local36_29_m2fe1f5381a1d0a48 & 15;
                        double local38_31_m2fe1f5381a1d0a48 = (double)local35_28_m2fe1f5381a1d0a48 / local15_9_m2fe1f5381a1d0a48;
                        local7_1_m2fe1f5381a1d0a48.updateForZ(local36_29_m2fe1f5381a1d0a48, local38_31_m2fe1f5381a1d0a48);
                        BlockState local40_32_m2fe1f5381a1d0a48 = local7_1_m2fe1f5381a1d0a48.getInterpolatedState();
                        if (local40_32_m2fe1f5381a1d0a48 == null) {
                           local40_32_m2fe1f5381a1d0a48 = this.settings.value().defaultBlock();
                        }

                        local40_32_m2fe1f5381a1d0a48 = this.debugPreliminarySurfaceLevel(
                           local7_1_m2fe1f5381a1d0a48,
                           local31_25_m2fe1f5381a1d0a48,
                           local25_19_m2fe1f5381a1d0a48,
                           local36_29_m2fe1f5381a1d0a48,
                           local40_32_m2fe1f5381a1d0a48
                        );
                        if (local40_32_m2fe1f5381a1d0a48 != AIR && !SharedConstants.debugVoidTerrain(arg3_m2fe1f5381a1d0a48.getPos())) {
                           local22_16_m2fe1f5381a1d0a48.setBlockState(
                              local32_26_m2fe1f5381a1d0a48, local26_20_m2fe1f5381a1d0a48, local37_30_m2fe1f5381a1d0a48, local40_32_m2fe1f5381a1d0a48, false
                           );
                           local8_2_m2fe1f5381a1d0a48.update(
                              local32_26_m2fe1f5381a1d0a48, local25_19_m2fe1f5381a1d0a48, local37_30_m2fe1f5381a1d0a48, local40_32_m2fe1f5381a1d0a48
                           );
                           local9_3_m2fe1f5381a1d0a48.update(
                              local32_26_m2fe1f5381a1d0a48, local25_19_m2fe1f5381a1d0a48, local37_30_m2fe1f5381a1d0a48, local40_32_m2fe1f5381a1d0a48
                           );
                           if (local13_7_m2fe1f5381a1d0a48.shouldScheduleFluidUpdate() && !local40_32_m2fe1f5381a1d0a48.getFluidState().isEmpty()) {
                              local14_8_m2fe1f5381a1d0a48.set(local31_25_m2fe1f5381a1d0a48, local25_19_m2fe1f5381a1d0a48, local36_29_m2fe1f5381a1d0a48);
                              arg3_m2fe1f5381a1d0a48.markPosForPostprocessing(local14_8_m2fe1f5381a1d0a48);
                           }
                        }
                     }
                  }
               }
            }
         }

         local7_1_m2fe1f5381a1d0a48.swapSlices();
      }

      local7_1_m2fe1f5381a1d0a48.stopInterpolation();
      return arg3_m2fe1f5381a1d0a48;
   }

   @Override
   public void applyCarvers(
      WorldGenRegion arg0_m507208e4a3ea8ead,
      long arg1_m507208e4a3ea8ead,
      RandomState arg2_m507208e4a3ea8ead,
      BiomeManager arg3_m507208e4a3ea8ead,
      StructureManager arg4_m507208e4a3ea8ead,
      ChunkAccess arg5_m507208e4a3ea8ead
   ) {
      BiomeManager local8_1_m507208e4a3ea8ead = arg3_m507208e4a3ea8ead.withDifferentSource(
         (arg1_m1a8a6617c86129ee, arg2_m1a8a6617c86129ee, arg3_m1a8a6617c86129ee) -> this.biomeSource
            .getNoiseBiome(arg1_m1a8a6617c86129ee, arg2_m1a8a6617c86129ee, arg3_m1a8a6617c86129ee, arg2_m507208e4a3ea8ead.sampler())
      );
      WorldgenRandom local9_2_m507208e4a3ea8ead = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
      int local10_3_m507208e4a3ea8ead = 8;
      ChunkPos local11_4_m507208e4a3ea8ead = arg5_m507208e4a3ea8ead.getPos();
      NoiseChunk local12_5_m507208e4a3ea8ead = arg5_m507208e4a3ea8ead.getOrCreateNoiseChunk(
         arg3_m008da1065f62c623 -> this.createNoiseChunk(
            arg3_m008da1065f62c623, arg4_m507208e4a3ea8ead, Blender.of(arg0_m507208e4a3ea8ead), arg2_m507208e4a3ea8ead
         )
      );
      Aquifer local13_6_m507208e4a3ea8ead = local12_5_m507208e4a3ea8ead.aquifer();
      CarvingContext local14_7_m507208e4a3ea8ead = new CarvingContext(
         this,
         arg0_m507208e4a3ea8ead.registryAccess(),
         arg5_m507208e4a3ea8ead.getHeightAccessorForGeneration(),
         local12_5_m507208e4a3ea8ead,
         arg2_m507208e4a3ea8ead,
         this.settings.value().surfaceRule()
      );
      CarvingMask local15_8_m507208e4a3ea8ead = ((ProtoChunk)arg5_m507208e4a3ea8ead).getOrCreateCarvingMask();

      for (int local16_9_m507208e4a3ea8ead = -8; local16_9_m507208e4a3ea8ead <= 8; local16_9_m507208e4a3ea8ead++) {
         for (int local17_10_m507208e4a3ea8ead = -8; local17_10_m507208e4a3ea8ead <= 8; local17_10_m507208e4a3ea8ead++) {
            ChunkPos local18_11_m507208e4a3ea8ead = new ChunkPos(
               local11_4_m507208e4a3ea8ead.x + local16_9_m507208e4a3ea8ead, local11_4_m507208e4a3ea8ead.z + local17_10_m507208e4a3ea8ead
            );
            ChunkAccess local19_12_m507208e4a3ea8ead = arg0_m507208e4a3ea8ead.getChunk(local18_11_m507208e4a3ea8ead.x, local18_11_m507208e4a3ea8ead.z);
            BiomeGenerationSettings local20_13_m507208e4a3ea8ead = local19_12_m507208e4a3ea8ead.carverBiome(
               () -> this.getBiomeGenerationSettings(
                  this.biomeSource
                     .getNoiseBiome(
                        QuartPos.fromBlock(local18_11_m507208e4a3ea8ead.getMinBlockX()),
                        0,
                        QuartPos.fromBlock(local18_11_m507208e4a3ea8ead.getMinBlockZ()),
                        arg2_m507208e4a3ea8ead.sampler()
                     )
               )
            );
            Iterable<Holder<ConfiguredWorldCarver<?>>> local21_14_m507208e4a3ea8ead = local20_13_m507208e4a3ea8ead.getCarvers();
            int local22_15_m507208e4a3ea8ead = 0;

            for (Holder<ConfiguredWorldCarver<?>> local24_17_m507208e4a3ea8ead : local21_14_m507208e4a3ea8ead) {
               ConfiguredWorldCarver<?> local25_18_m507208e4a3ea8ead = local24_17_m507208e4a3ea8ead.value();
               local9_2_m507208e4a3ea8ead.setLargeFeatureSeed(
                  arg1_m507208e4a3ea8ead + local22_15_m507208e4a3ea8ead, local18_11_m507208e4a3ea8ead.x, local18_11_m507208e4a3ea8ead.z
               );
               if (local25_18_m507208e4a3ea8ead.isStartChunk(local9_2_m507208e4a3ea8ead)) {
                  local25_18_m507208e4a3ea8ead.carve(
                     local14_7_m507208e4a3ea8ead,
                     arg5_m507208e4a3ea8ead,
                     local8_1_m507208e4a3ea8ead::getBiome,
                     local9_2_m507208e4a3ea8ead,
                     local13_6_m507208e4a3ea8ead,
                     local18_11_m507208e4a3ea8ead,
                     local15_8_m507208e4a3ea8ead
                  );
               }

               local22_15_m507208e4a3ea8ead++;
            }
         }
      }
   }

   @Override
   public NoiseColumn getBaseColumn(
      int arg0_mcfde55e07c81f313, int arg1_mcfde55e07c81f313, LevelHeightAccessor arg2_mcfde55e07c81f313, RandomState arg3_mcfde55e07c81f313
   ) {
      MutableObject<NoiseColumn> local5_1_mcfde55e07c81f313 = new MutableObject<>();
      this.iterateNoiseColumn(arg2_mcfde55e07c81f313, arg3_mcfde55e07c81f313, arg0_mcfde55e07c81f313, arg1_mcfde55e07c81f313, local5_1_mcfde55e07c81f313, null);
      return local5_1_mcfde55e07c81f313.getValue();
   }

   @Override
   public void spawnOriginalMobs(WorldGenRegion arg0_mca9d087ff0d6338c) {
      if (!this.settings.value().disableMobGeneration()) {
         ChunkPos local2_1_mca9d087ff0d6338c = arg0_mca9d087ff0d6338c.getCenter();
         Holder<Biome> local3_2_mca9d087ff0d6338c = arg0_mca9d087ff0d6338c.getBiome(
            local2_1_mca9d087ff0d6338c.getWorldPosition().atY(arg0_mca9d087ff0d6338c.getMaxY())
         );
         WorldgenRandom local4_3_mca9d087ff0d6338c = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
         local4_3_mca9d087ff0d6338c.setDecorationSeed(
            arg0_mca9d087ff0d6338c.getSeed(), local2_1_mca9d087ff0d6338c.getMinBlockX(), local2_1_mca9d087ff0d6338c.getMinBlockZ()
         );
         NaturalSpawner.spawnMobsForChunkGeneration(arg0_mca9d087ff0d6338c, local3_2_mca9d087ff0d6338c, local2_1_mca9d087ff0d6338c, local4_3_mca9d087ff0d6338c);
      }
   }

   @Override
   protected MapCodec<? extends ChunkGenerator> codec() {
      return CODEC;
   }

   @Override
   public int getMinY() {
      return this.settings.value().noiseSettings().minY();
   }

   private OptionalInt iterateNoiseColumn(
      LevelHeightAccessor arg0_madf4fd300720ee7f,
      RandomState arg1_madf4fd300720ee7f,
      int arg2_madf4fd300720ee7f,
      int arg3_madf4fd300720ee7f,
      @Nullable MutableObject<NoiseColumn> arg4_madf4fd300720ee7f,
      @Nullable Predicate<BlockState> arg5_madf4fd300720ee7f
   ) {
      NoiseSettings local7_1_madf4fd300720ee7f = this.settings.value().noiseSettings().clampToHeightAccessor(arg0_madf4fd300720ee7f);
      int local8_2_madf4fd300720ee7f = local7_1_madf4fd300720ee7f.getCellHeight();
      int local9_3_madf4fd300720ee7f = local7_1_madf4fd300720ee7f.minY();
      int local10_4_madf4fd300720ee7f = Mth.floorDiv(local9_3_madf4fd300720ee7f, local8_2_madf4fd300720ee7f);
      int local11_5_madf4fd300720ee7f = Mth.floorDiv(local7_1_madf4fd300720ee7f.height(), local8_2_madf4fd300720ee7f);
      if (local11_5_madf4fd300720ee7f <= 0) {
         return OptionalInt.empty();
      }

      BlockState[] local12_7_madf4fd300720ee7f;
      if (arg4_madf4fd300720ee7f == null) {
         local12_7_madf4fd300720ee7f = null;
      } else {
         local12_7_madf4fd300720ee7f = new BlockState[local7_1_madf4fd300720ee7f.height()];
         arg4_madf4fd300720ee7f.setValue(new NoiseColumn(local9_3_madf4fd300720ee7f, local12_7_madf4fd300720ee7f));
      }

      int local13_11_madf4fd300720ee7f = local7_1_madf4fd300720ee7f.getCellWidth();
      int local14_12_madf4fd300720ee7f = Math.floorDiv(arg2_madf4fd300720ee7f, local13_11_madf4fd300720ee7f);
      int local15_13_madf4fd300720ee7f = Math.floorDiv(arg3_madf4fd300720ee7f, local13_11_madf4fd300720ee7f);
      int local16_14_madf4fd300720ee7f = Math.floorMod(arg2_madf4fd300720ee7f, local13_11_madf4fd300720ee7f);
      int local17_15_madf4fd300720ee7f = Math.floorMod(arg3_madf4fd300720ee7f, local13_11_madf4fd300720ee7f);
      int local18_16_madf4fd300720ee7f = local14_12_madf4fd300720ee7f * local13_11_madf4fd300720ee7f;
      int local19_17_madf4fd300720ee7f = local15_13_madf4fd300720ee7f * local13_11_madf4fd300720ee7f;
      double local20_18_madf4fd300720ee7f = (double)local16_14_madf4fd300720ee7f / local13_11_madf4fd300720ee7f;
      double local22_19_madf4fd300720ee7f = (double)local17_15_madf4fd300720ee7f / local13_11_madf4fd300720ee7f;
      NoiseChunk local24_20_madf4fd300720ee7f = new NoiseChunk(
         1,
         arg1_madf4fd300720ee7f,
         local18_16_madf4fd300720ee7f,
         local19_17_madf4fd300720ee7f,
         local7_1_madf4fd300720ee7f,
         DensityFunctions.BeardifierMarker.INSTANCE,
         this.settings.value(),
         this.globalFluidPicker.get(),
         Blender.empty()
      );
      local24_20_madf4fd300720ee7f.initializeForFirstCellX();
      local24_20_madf4fd300720ee7f.advanceCellX(0);

      for (int local25_21_madf4fd300720ee7f = local11_5_madf4fd300720ee7f - 1; local25_21_madf4fd300720ee7f >= 0; local25_21_madf4fd300720ee7f--) {
         local24_20_madf4fd300720ee7f.selectCellYZ(local25_21_madf4fd300720ee7f, 0);

         for (int local26_22_madf4fd300720ee7f = local8_2_madf4fd300720ee7f - 1; local26_22_madf4fd300720ee7f >= 0; local26_22_madf4fd300720ee7f--) {
            int local27_23_madf4fd300720ee7f = (local10_4_madf4fd300720ee7f + local25_21_madf4fd300720ee7f) * local8_2_madf4fd300720ee7f
               + local26_22_madf4fd300720ee7f;
            double local28_24_madf4fd300720ee7f = (double)local26_22_madf4fd300720ee7f / local8_2_madf4fd300720ee7f;
            local24_20_madf4fd300720ee7f.updateForY(local27_23_madf4fd300720ee7f, local28_24_madf4fd300720ee7f);
            local24_20_madf4fd300720ee7f.updateForX(arg2_madf4fd300720ee7f, local20_18_madf4fd300720ee7f);
            local24_20_madf4fd300720ee7f.updateForZ(arg3_madf4fd300720ee7f, local22_19_madf4fd300720ee7f);
            BlockState local30_25_madf4fd300720ee7f = local24_20_madf4fd300720ee7f.getInterpolatedState();
            BlockState local31_28_madf4fd300720ee7f = local30_25_madf4fd300720ee7f == null
               ? this.settings.value().defaultBlock()
               : local30_25_madf4fd300720ee7f;
            if (local12_7_madf4fd300720ee7f != null) {
               int local32_29_madf4fd300720ee7f = local25_21_madf4fd300720ee7f * local8_2_madf4fd300720ee7f + local26_22_madf4fd300720ee7f;
               local12_7_madf4fd300720ee7f[local32_29_madf4fd300720ee7f] = local31_28_madf4fd300720ee7f;
            }

            if (arg5_madf4fd300720ee7f != null && arg5_madf4fd300720ee7f.test(local31_28_madf4fd300720ee7f)) {
               local24_20_madf4fd300720ee7f.stopInterpolation();
               return OptionalInt.of(local27_23_madf4fd300720ee7f + 1);
            }
         }
      }

      local24_20_madf4fd300720ee7f.stopInterpolation();
      return OptionalInt.empty();
   }

   @Override
   public CompletableFuture<ChunkAccess> fillFromNoise(
      Blender arg0_m216b5f1f46f8a590, RandomState arg1_m216b5f1f46f8a590, StructureManager arg2_m216b5f1f46f8a590, ChunkAccess arg3_m216b5f1f46f8a590
   ) {
      NoiseSettings local5_1_m216b5f1f46f8a590 = this.settings
         .value()
         .noiseSettings()
         .clampToHeightAccessor(arg3_m216b5f1f46f8a590.getHeightAccessorForGeneration());
      int local6_2_m216b5f1f46f8a590 = local5_1_m216b5f1f46f8a590.minY();
      int local7_3_m216b5f1f46f8a590 = Mth.floorDiv(local6_2_m216b5f1f46f8a590, local5_1_m216b5f1f46f8a590.getCellHeight());
      int local8_4_m216b5f1f46f8a590 = Mth.floorDiv(local5_1_m216b5f1f46f8a590.height(), local5_1_m216b5f1f46f8a590.getCellHeight());
      return local8_4_m216b5f1f46f8a590 <= 0
         ? CompletableFuture.completedFuture(arg3_m216b5f1f46f8a590)
         : CompletableFuture.supplyAsync(
            () -> {
               int local9_1_ma6bdfc5bc121613d = arg3_m216b5f1f46f8a590.getSectionIndex(
                  local8_4_m216b5f1f46f8a590 * local5_1_m216b5f1f46f8a590.getCellHeight() - 1 + local6_2_m216b5f1f46f8a590
               );
               int local10_2_ma6bdfc5bc121613d = arg3_m216b5f1f46f8a590.getSectionIndex(local6_2_m216b5f1f46f8a590);
               Set<LevelChunkSection> local11_3_ma6bdfc5bc121613d = Sets.newHashSet();

               for (int local12_4_ma6bdfc5bc121613d = local9_1_ma6bdfc5bc121613d;
                  local12_4_ma6bdfc5bc121613d >= local10_2_ma6bdfc5bc121613d;
                  local12_4_ma6bdfc5bc121613d--
               ) {
                  LevelChunkSection local13_5_ma6bdfc5bc121613d = arg3_m216b5f1f46f8a590.getSection(local12_4_ma6bdfc5bc121613d);
                  local13_5_ma6bdfc5bc121613d.acquire();
                  local11_3_ma6bdfc5bc121613d.add(local13_5_ma6bdfc5bc121613d);
               }

               ChunkAccess local12_8_ma6bdfc5bc121613d;
               try {
                  local12_8_ma6bdfc5bc121613d = this.doFill(
                     arg0_m216b5f1f46f8a590,
                     arg2_m216b5f1f46f8a590,
                     arg1_m216b5f1f46f8a590,
                     arg3_m216b5f1f46f8a590,
                     local7_3_m216b5f1f46f8a590,
                     local8_4_m216b5f1f46f8a590
                  );
               } finally {
                  for (LevelChunkSection local17_16_ma6bdfc5bc121613d : local11_3_ma6bdfc5bc121613d) {
                     local17_16_ma6bdfc5bc121613d.release();
                  }
               }

               return local12_8_ma6bdfc5bc121613d;
            },
            Util.backgroundExecutor().forName("wgen_fill_noise")
         );
   }

   @Override
   public int getBaseHeight(
      int arg0_m69204ad8f93bf1dc,
      int arg1_m69204ad8f93bf1dc,
      Heightmap.Types arg2_m69204ad8f93bf1dc,
      LevelHeightAccessor arg3_m69204ad8f93bf1dc,
      RandomState arg4_m69204ad8f93bf1dc
   ) {
      return this.iterateNoiseColumn(
            arg3_m69204ad8f93bf1dc, arg4_m69204ad8f93bf1dc, arg0_m69204ad8f93bf1dc, arg1_m69204ad8f93bf1dc, null, arg2_m69204ad8f93bf1dc.isOpaque()
         )
         .orElse(arg3_m69204ad8f93bf1dc.getMinY());
   }

   @Override
   public void addDebugScreenInfo(List<String> arg0_me7be483e4ae6a72a, RandomState arg1_me7be483e4ae6a72a, BlockPos arg2_me7be483e4ae6a72a) {
      DecimalFormat local4_1_me7be483e4ae6a72a = new DecimalFormat("0.000");
      NoiseRouter local5_2_me7be483e4ae6a72a = arg1_me7be483e4ae6a72a.router();
      DensityFunction.SinglePointContext local6_3_me7be483e4ae6a72a = new DensityFunction.SinglePointContext(
         arg2_me7be483e4ae6a72a.getX(), arg2_me7be483e4ae6a72a.getY(), arg2_me7be483e4ae6a72a.getZ()
      );
      double local7_4_me7be483e4ae6a72a = local5_2_me7be483e4ae6a72a.ridges().compute(local6_3_me7be483e4ae6a72a);
      arg0_me7be483e4ae6a72a.add(
         "NoiseRouter T: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.temperature().compute(local6_3_me7be483e4ae6a72a))
            + " V: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.vegetation().compute(local6_3_me7be483e4ae6a72a))
            + " C: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.continents().compute(local6_3_me7be483e4ae6a72a))
            + " E: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.erosion().compute(local6_3_me7be483e4ae6a72a))
            + " D: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.depth().compute(local6_3_me7be483e4ae6a72a))
            + " W: "
            + local4_1_me7be483e4ae6a72a.format(local7_4_me7be483e4ae6a72a)
            + " PV: "
            + local4_1_me7be483e4ae6a72a.format(NoiseRouterData.peaksAndValleys((float)local7_4_me7be483e4ae6a72a))
            + " AS: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.initialDensityWithoutJaggedness().compute(local6_3_me7be483e4ae6a72a))
            + " N: "
            + local4_1_me7be483e4ae6a72a.format(local5_2_me7be483e4ae6a72a.finalDensity().compute(local6_3_me7be483e4ae6a72a))
      );
   }

   public Holder<NoiseGeneratorSettings> generatorSettings() {
      return this.settings;
   }

   @Override
   public CompletableFuture<ChunkAccess> createBiomes(
      RandomState arg0_m2b8a72609d1940d9, Blender arg1_m2b8a72609d1940d9, StructureManager arg2_m2b8a72609d1940d9, ChunkAccess arg3_m2b8a72609d1940d9
   ) {
      return CompletableFuture.supplyAsync(() -> {
         this.doCreateBiomes(arg1_m2b8a72609d1940d9, arg0_m2b8a72609d1940d9, arg2_m2b8a72609d1940d9, arg3_m2b8a72609d1940d9);
         return arg3_m2b8a72609d1940d9;
      }, Util.backgroundExecutor().forName("init_biomes"));
   }

   private NoiseChunk createNoiseChunk(
      ChunkAccess arg0_m1c028391e46769fb, StructureManager arg1_m1c028391e46769fb, Blender arg2_m1c028391e46769fb, RandomState arg3_m1c028391e46769fb
   ) {
      return NoiseChunk.forChunk(
         arg0_m1c028391e46769fb,
         arg3_m1c028391e46769fb,
         Beardifier.forStructuresInChunk(arg1_m1c028391e46769fb, arg0_m1c028391e46769fb.getPos()),
         this.settings.value(),
         this.globalFluidPicker.get(),
         arg2_m1c028391e46769fb
      );
   }

   private BlockState debugPreliminarySurfaceLevel(
      NoiseChunk arg0_mfbb641b90341760b, int arg1_mfbb641b90341760b, int arg2_mfbb641b90341760b, int arg3_mfbb641b90341760b, BlockState arg4_mfbb641b90341760b
   ) {
      return arg4_mfbb641b90341760b;
   }

   private void doCreateBiomes(
      Blender arg0_m9f657cbf4bcbf052, RandomState arg1_m9f657cbf4bcbf052, StructureManager arg2_m9f657cbf4bcbf052, ChunkAccess arg3_m9f657cbf4bcbf052
   ) {
      NoiseChunk local5_1_m9f657cbf4bcbf052 = arg3_m9f657cbf4bcbf052.getOrCreateNoiseChunk(
         arg3_mf779e2ecd4c0f52c -> this.createNoiseChunk(arg3_mf779e2ecd4c0f52c, arg2_m9f657cbf4bcbf052, arg0_m9f657cbf4bcbf052, arg1_m9f657cbf4bcbf052)
      );
      BiomeResolver local6_2_m9f657cbf4bcbf052 = BelowZeroRetrogen.getBiomeResolver(
         arg0_m9f657cbf4bcbf052.getBiomeResolver(this.biomeSource), arg3_m9f657cbf4bcbf052
      );
      arg3_m9f657cbf4bcbf052.fillBiomesFromNoise(
         local6_2_m9f657cbf4bcbf052, local5_1_m9f657cbf4bcbf052.cachedClimateSampler(arg1_m9f657cbf4bcbf052.router(), this.settings.value().spawnTarget())
      );
   }
}

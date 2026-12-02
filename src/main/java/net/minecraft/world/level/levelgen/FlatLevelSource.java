package net.minecraft.world.level.levelgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.StructureSet;

public class FlatLevelSource extends ChunkGenerator {
   public static final MapCodec<FlatLevelSource> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m5c838cc69f0937a8 -> arg0_m5c838cc69f0937a8.group(FlatLevelGeneratorSettings.CODEC.fieldOf("settings").forGetter(FlatLevelSource::settings))
         .apply(arg0_m5c838cc69f0937a8, arg0_m5c838cc69f0937a8.stable(FlatLevelSource::new))
   );
   private final FlatLevelGeneratorSettings settings;

   @Override
   public int getSeaLevel() {
      return -63;
   }

   @Override
   public void spawnOriginalMobs(WorldGenRegion arg0_m5964254b3788e6ba) {
   }

   public FlatLevelSource(FlatLevelGeneratorSettings arg0_m17a47a5950e11a31) {
      super(new FixedBiomeSource(arg0_m17a47a5950e11a31.getBiome()), Util.memoize(arg0_m17a47a5950e11a31::adjustGenerationSettings));
      this.settings = arg0_m17a47a5950e11a31;
   }

   @Override
   public ChunkGeneratorStructureState createState(
      HolderLookup<StructureSet> arg0_m2c3941f0b8193eda, RandomState arg1_m2c3941f0b8193eda, long arg2_m2c3941f0b8193eda
   ) {
      Stream<Holder<StructureSet>> local5_1_m2c3941f0b8193eda = this.settings
         .structureOverrides()
         .map(HolderSet::stream)
         .orElseGet(() -> arg0_m2c3941f0b8193eda.listElements().map(arg0_m08fcd7cb5011bfef -> (Holder<StructureSet>)arg0_m08fcd7cb5011bfef));
      return ChunkGeneratorStructureState.createForFlat(arg1_m2c3941f0b8193eda, arg2_m2c3941f0b8193eda, this.biomeSource, local5_1_m2c3941f0b8193eda);
   }

   public FlatLevelGeneratorSettings settings() {
      return this.settings;
   }

   @Override
   public void applyCarvers(
      WorldGenRegion arg0_m46d551c2de6801ed,
      long arg1_m46d551c2de6801ed,
      RandomState arg2_m46d551c2de6801ed,
      BiomeManager arg3_m46d551c2de6801ed,
      StructureManager arg4_m46d551c2de6801ed,
      ChunkAccess arg5_m46d551c2de6801ed
   ) {
   }

   @Override
   public int getSpawnHeight(LevelHeightAccessor arg0_ma810484eb6fb1d1a) {
      return arg0_ma810484eb6fb1d1a.getMinY() + Math.min(arg0_ma810484eb6fb1d1a.getHeight(), this.settings.getLayers().size());
   }

   @Override
   public CompletableFuture<ChunkAccess> fillFromNoise(
      Blender arg0_m50d5110bdd11cb63, RandomState arg1_m50d5110bdd11cb63, StructureManager arg2_m50d5110bdd11cb63, ChunkAccess arg3_m50d5110bdd11cb63
   ) {
      List<BlockState> local5_1_m50d5110bdd11cb63 = this.settings.getLayers();
      BlockPos.MutableBlockPos local6_2_m50d5110bdd11cb63 = new BlockPos.MutableBlockPos();
      Heightmap local7_3_m50d5110bdd11cb63 = arg3_m50d5110bdd11cb63.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
      Heightmap local8_4_m50d5110bdd11cb63 = arg3_m50d5110bdd11cb63.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

      for (int local9_5_m50d5110bdd11cb63 = 0;
         local9_5_m50d5110bdd11cb63 < Math.min(arg3_m50d5110bdd11cb63.getHeight(), local5_1_m50d5110bdd11cb63.size());
         local9_5_m50d5110bdd11cb63++
      ) {
         BlockState local10_6_m50d5110bdd11cb63 = local5_1_m50d5110bdd11cb63.get(local9_5_m50d5110bdd11cb63);
         if (local10_6_m50d5110bdd11cb63 != null) {
            int local11_7_m50d5110bdd11cb63 = arg3_m50d5110bdd11cb63.getMinY() + local9_5_m50d5110bdd11cb63;

            for (int local12_8_m50d5110bdd11cb63 = 0; local12_8_m50d5110bdd11cb63 < 16; local12_8_m50d5110bdd11cb63++) {
               for (int local13_9_m50d5110bdd11cb63 = 0; local13_9_m50d5110bdd11cb63 < 16; local13_9_m50d5110bdd11cb63++) {
                  arg3_m50d5110bdd11cb63.setBlockState(
                     local6_2_m50d5110bdd11cb63.set(local12_8_m50d5110bdd11cb63, local11_7_m50d5110bdd11cb63, local13_9_m50d5110bdd11cb63),
                     local10_6_m50d5110bdd11cb63,
                     false
                  );
                  local7_3_m50d5110bdd11cb63.update(
                     local12_8_m50d5110bdd11cb63, local11_7_m50d5110bdd11cb63, local13_9_m50d5110bdd11cb63, local10_6_m50d5110bdd11cb63
                  );
                  local8_4_m50d5110bdd11cb63.update(
                     local12_8_m50d5110bdd11cb63, local11_7_m50d5110bdd11cb63, local13_9_m50d5110bdd11cb63, local10_6_m50d5110bdd11cb63
                  );
               }
            }
         }
      }

      return CompletableFuture.completedFuture(arg3_m50d5110bdd11cb63);
   }

   @Override
   public int getGenDepth() {
      return 384;
   }

   @Override
   protected MapCodec<? extends ChunkGenerator> codec() {
      return CODEC;
   }

   @Override
   public NoiseColumn getBaseColumn(
      int arg0_m1bb16b6e82547205, int arg1_m1bb16b6e82547205, LevelHeightAccessor arg2_m1bb16b6e82547205, RandomState arg3_m1bb16b6e82547205
   ) {
      return new NoiseColumn(
         arg2_m1bb16b6e82547205.getMinY(),
         this.settings
            .getLayers()
            .stream()
            .limit(arg2_m1bb16b6e82547205.getHeight())
            .map(arg0_m3d860998a5f99e98 -> arg0_m3d860998a5f99e98 == null ? Blocks.AIR.defaultBlockState() : arg0_m3d860998a5f99e98)
            .toArray(BlockState[]::new)
      );
   }

   @Override
   public int getBaseHeight(
      int arg0_m22a3fa8c15d5a4ed,
      int arg1_m22a3fa8c15d5a4ed,
      Heightmap.Types arg2_m22a3fa8c15d5a4ed,
      LevelHeightAccessor arg3_m22a3fa8c15d5a4ed,
      RandomState arg4_m22a3fa8c15d5a4ed
   ) {
      List<BlockState> local6_1_m22a3fa8c15d5a4ed = this.settings.getLayers();

      for (int local7_2_m22a3fa8c15d5a4ed = Math.min(local6_1_m22a3fa8c15d5a4ed.size() - 1, arg3_m22a3fa8c15d5a4ed.getMaxY());
         local7_2_m22a3fa8c15d5a4ed >= 0;
         local7_2_m22a3fa8c15d5a4ed--
      ) {
         BlockState local8_3_m22a3fa8c15d5a4ed = local6_1_m22a3fa8c15d5a4ed.get(local7_2_m22a3fa8c15d5a4ed);
         if (local8_3_m22a3fa8c15d5a4ed != null && arg2_m22a3fa8c15d5a4ed.isOpaque().test(local8_3_m22a3fa8c15d5a4ed)) {
            return arg3_m22a3fa8c15d5a4ed.getMinY() + local7_2_m22a3fa8c15d5a4ed + 1;
         }
      }

      return arg3_m22a3fa8c15d5a4ed.getMinY();
   }

   @Override
   public void buildSurface(
      WorldGenRegion arg0_mefa5ff682e96b9c3, StructureManager arg1_mefa5ff682e96b9c3, RandomState arg2_mefa5ff682e96b9c3, ChunkAccess arg3_mefa5ff682e96b9c3
   ) {
   }

   @Override
   public void addDebugScreenInfo(List<String> arg0_me758d8bd80fa85ce, RandomState arg1_me758d8bd80fa85ce, BlockPos arg2_me758d8bd80fa85ce) {
   }

   @Override
   public int getMinY() {
      return 0;
   }
}

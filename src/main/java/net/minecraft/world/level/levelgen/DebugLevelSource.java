package net.minecraft.world.level.levelgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.blending.Blender;

public class DebugLevelSource extends ChunkGenerator {
   public static final MapCodec<DebugLevelSource> CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma678ccf5499bfcc4 -> arg0_ma678ccf5499bfcc4.group(RegistryOps.retrieveElement(Biomes.PLAINS))
         .apply(arg0_ma678ccf5499bfcc4, arg0_ma678ccf5499bfcc4.stable(DebugLevelSource::new))
   );
   private static final int BLOCK_MARGIN = 2;
   private static final List<BlockState> ALL_BLOCKS = StreamSupport.stream(BuiltInRegistries.BLOCK.spliterator(), false)
      .flatMap(arg0_ma2aa5cbddd7512ef -> arg0_ma2aa5cbddd7512ef.getStateDefinition().getPossibleStates().stream())
      .collect(Collectors.toList());
   private static final int GRID_WIDTH = Mth.ceil(Mth.sqrt(ALL_BLOCKS.size()));
   private static final int GRID_HEIGHT = Mth.ceil((float)ALL_BLOCKS.size() / GRID_WIDTH);
   protected static final BlockState AIR = Blocks.AIR.defaultBlockState();
   protected static final BlockState BARRIER = Blocks.BARRIER.defaultBlockState();
   public static final int HEIGHT = 70;
   public static final int BARRIER_HEIGHT = 60;

   @Override
   public int getSeaLevel() {
      return 63;
   }

   @Override
   public void spawnOriginalMobs(WorldGenRegion arg0_m3412cace8f8a03cf) {
   }

   @Override
   public void applyBiomeDecoration(WorldGenLevel arg0_m4b12cf36fba24159, ChunkAccess arg1_m4b12cf36fba24159, StructureManager arg2_m4b12cf36fba24159) {
      BlockPos.MutableBlockPos local4_1_m4b12cf36fba24159 = new BlockPos.MutableBlockPos();
      ChunkPos local5_2_m4b12cf36fba24159 = arg1_m4b12cf36fba24159.getPos();
      int local6_3_m4b12cf36fba24159 = local5_2_m4b12cf36fba24159.x;
      int local7_4_m4b12cf36fba24159 = local5_2_m4b12cf36fba24159.z;

      for (int local8_5_m4b12cf36fba24159 = 0; local8_5_m4b12cf36fba24159 < 16; local8_5_m4b12cf36fba24159++) {
         for (int local9_6_m4b12cf36fba24159 = 0; local9_6_m4b12cf36fba24159 < 16; local9_6_m4b12cf36fba24159++) {
            int local10_7_m4b12cf36fba24159 = SectionPos.sectionToBlockCoord(local6_3_m4b12cf36fba24159, local8_5_m4b12cf36fba24159);
            int local11_8_m4b12cf36fba24159 = SectionPos.sectionToBlockCoord(local7_4_m4b12cf36fba24159, local9_6_m4b12cf36fba24159);
            arg0_m4b12cf36fba24159.setBlock(local4_1_m4b12cf36fba24159.set(local10_7_m4b12cf36fba24159, 60, local11_8_m4b12cf36fba24159), BARRIER, 2);
            BlockState local12_9_m4b12cf36fba24159 = getBlockStateFor(local10_7_m4b12cf36fba24159, local11_8_m4b12cf36fba24159);
            arg0_m4b12cf36fba24159.setBlock(
               local4_1_m4b12cf36fba24159.set(local10_7_m4b12cf36fba24159, 70, local11_8_m4b12cf36fba24159), local12_9_m4b12cf36fba24159, 2
            );
         }
      }
   }

   public DebugLevelSource(Holder.Reference<Biome> arg0_mb52a572fe445728d) {
      super(new FixedBiomeSource(arg0_mb52a572fe445728d));
   }

   public static BlockState getBlockStateFor(int arg0_me2dd7e8308b37d39, int arg1_me2dd7e8308b37d39) {
      BlockState local2_1_me2dd7e8308b37d39 = AIR;
      if (arg0_me2dd7e8308b37d39 > 0 && arg1_me2dd7e8308b37d39 > 0 && arg0_me2dd7e8308b37d39 % 2 != 0 && arg1_me2dd7e8308b37d39 % 2 != 0) {
         arg0_me2dd7e8308b37d39 /= 2;
         arg1_me2dd7e8308b37d39 /= 2;
         if (arg0_me2dd7e8308b37d39 <= GRID_WIDTH && arg1_me2dd7e8308b37d39 <= GRID_HEIGHT) {
            int local3_2_me2dd7e8308b37d39 = Mth.abs(arg0_me2dd7e8308b37d39 * GRID_WIDTH + arg1_me2dd7e8308b37d39);
            if (local3_2_me2dd7e8308b37d39 < ALL_BLOCKS.size()) {
               local2_1_me2dd7e8308b37d39 = ALL_BLOCKS.get(local3_2_me2dd7e8308b37d39);
            }
         }
      }

      return local2_1_me2dd7e8308b37d39;
   }

   @Override
   protected MapCodec<? extends ChunkGenerator> codec() {
      return CODEC;
   }

   @Override
   public int getMinY() {
      return 0;
   }

   @Override
   public void buildSurface(
      WorldGenRegion arg0_m4d1151c2249e2d5b, StructureManager arg1_m4d1151c2249e2d5b, RandomState arg2_m4d1151c2249e2d5b, ChunkAccess arg3_m4d1151c2249e2d5b
   ) {
   }

   @Override
   public NoiseColumn getBaseColumn(
      int arg0_m5e3bc2964d21ec0c, int arg1_m5e3bc2964d21ec0c, LevelHeightAccessor arg2_m5e3bc2964d21ec0c, RandomState arg3_m5e3bc2964d21ec0c
   ) {
      return new NoiseColumn(0, new BlockState[0]);
   }

   @Override
   public CompletableFuture<ChunkAccess> fillFromNoise(
      Blender arg0_ma0dbdc70609632fd, RandomState arg1_ma0dbdc70609632fd, StructureManager arg2_ma0dbdc70609632fd, ChunkAccess arg3_ma0dbdc70609632fd
   ) {
      return CompletableFuture.completedFuture(arg3_ma0dbdc70609632fd);
   }

   @Override
   public int getBaseHeight(
      int arg0_m281054e436dcd851,
      int arg1_m281054e436dcd851,
      Heightmap.Types arg2_m281054e436dcd851,
      LevelHeightAccessor arg3_m281054e436dcd851,
      RandomState arg4_m281054e436dcd851
   ) {
      return 0;
   }

   @Override
   public int getGenDepth() {
      return 384;
   }

   @Override
   public void addDebugScreenInfo(List<String> arg0_m6c719ae9d5e4abd9, RandomState arg1_m6c719ae9d5e4abd9, BlockPos arg2_m6c719ae9d5e4abd9) {
   }

   @Override
   public void applyCarvers(
      WorldGenRegion arg0_m4b47d0284b74ad7a,
      long arg1_m4b47d0284b74ad7a,
      RandomState arg2_m4b47d0284b74ad7a,
      BiomeManager arg3_m4b47d0284b74ad7a,
      StructureManager arg4_m4b47d0284b74ad7a,
      ChunkAccess arg5_m4b47d0284b74ad7a
   ) {
   }
}

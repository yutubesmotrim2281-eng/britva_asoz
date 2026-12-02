package net.minecraft.world.level;

import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public interface LevelReader extends BlockAndTintGetter, CollisionGetter, SignalGetter, BiomeManager.NoiseBiomeSource {
   @Deprecated
   boolean hasChunk(int var1, int var2);

   default float getPathfindingCostFromLightLevels(BlockPos arg0_m2f199f7a9f5057e0) {
      return this.getLightLevelDependentMagicValue(arg0_m2f199f7a9f5057e0) - 0.5F;
   }

   @Deprecated
   default boolean hasChunkAt(BlockPos arg0_m8fa98c1a803ae413) {
      return this.hasChunkAt(arg0_m8fa98c1a803ae413.getX(), arg0_m8fa98c1a803ae413.getZ());
   }

   int getSkyDarken();

   default int getMaxLocalRawBrightness(BlockPos arg0_m05d98f911b1fbb8d, int arg1_m05d98f911b1fbb8d) {
      return arg0_m05d98f911b1fbb8d.getX() >= -30000000
            && arg0_m05d98f911b1fbb8d.getZ() >= -30000000
            && arg0_m05d98f911b1fbb8d.getX() < 30000000
            && arg0_m05d98f911b1fbb8d.getZ() < 30000000
         ? this.getRawBrightness(arg0_m05d98f911b1fbb8d, arg1_m05d98f911b1fbb8d)
         : 15;
   }

   @Override
   default int getBlockTint(BlockPos arg0_maf991599488755eb, ColorResolver arg1_maf991599488755eb) {
      return arg1_maf991599488755eb.getColor(this.getBiome(arg0_maf991599488755eb).value(), arg0_maf991599488755eb.getX(), arg0_maf991599488755eb.getZ());
   }

   boolean isClientSide();

   @Override
   default Holder<Biome> getNoiseBiome(int arg0_m28a513293c6447bf, int arg1_m28a513293c6447bf, int arg2_m28a513293c6447bf) {
      ChunkAccess local4_1_m28a513293c6447bf = this.getChunk(
         QuartPos.toSection(arg0_m28a513293c6447bf), QuartPos.toSection(arg2_m28a513293c6447bf), ChunkStatus.BIOMES, false
      );
      return local4_1_m28a513293c6447bf != null
         ? local4_1_m28a513293c6447bf.getNoiseBiome(arg0_m28a513293c6447bf, arg1_m28a513293c6447bf, arg2_m28a513293c6447bf)
         : this.getUncachedNoiseBiome(arg0_m28a513293c6447bf, arg1_m28a513293c6447bf, arg2_m28a513293c6447bf);
   }

   @Deprecated
   default boolean hasChunksAt(int arg0_mf11e2b4c0bbdb7cc, int arg1_mf11e2b4c0bbdb7cc, int arg2_mf11e2b4c0bbdb7cc, int arg3_mf11e2b4c0bbdb7cc) {
      int local5_1_mf11e2b4c0bbdb7cc = SectionPos.blockToSectionCoord(arg0_mf11e2b4c0bbdb7cc);
      int local6_2_mf11e2b4c0bbdb7cc = SectionPos.blockToSectionCoord(arg2_mf11e2b4c0bbdb7cc);
      int local7_3_mf11e2b4c0bbdb7cc = SectionPos.blockToSectionCoord(arg1_mf11e2b4c0bbdb7cc);
      int local8_4_mf11e2b4c0bbdb7cc = SectionPos.blockToSectionCoord(arg3_mf11e2b4c0bbdb7cc);

      for (int local9_5_mf11e2b4c0bbdb7cc = local5_1_mf11e2b4c0bbdb7cc; local9_5_mf11e2b4c0bbdb7cc <= local6_2_mf11e2b4c0bbdb7cc; local9_5_mf11e2b4c0bbdb7cc++) {
         for (int local10_6_mf11e2b4c0bbdb7cc = local7_3_mf11e2b4c0bbdb7cc;
            local10_6_mf11e2b4c0bbdb7cc <= local8_4_mf11e2b4c0bbdb7cc;
            local10_6_mf11e2b4c0bbdb7cc++
         ) {
            if (!this.hasChunk(local9_5_mf11e2b4c0bbdb7cc, local10_6_mf11e2b4c0bbdb7cc)) {
               return false;
            }
         }
      }

      return true;
   }

   @Nullable
   ChunkAccess getChunk(int var1, int var2, ChunkStatus var3, boolean var4);

   default BlockPos getHeightmapPos(Heightmap.Types arg0_md00d17f1239b2b7a, BlockPos arg1_md00d17f1239b2b7a) {
      return new BlockPos(
         arg1_md00d17f1239b2b7a.getX(),
         this.getHeight(arg0_md00d17f1239b2b7a, arg1_md00d17f1239b2b7a.getX(), arg1_md00d17f1239b2b7a.getZ()),
         arg1_md00d17f1239b2b7a.getZ()
      );
   }

   int getSeaLevel();

   @Deprecated
   default boolean hasChunksAt(
      int arg0_m8893b714dca3ea7a,
      int arg1_m8893b714dca3ea7a,
      int arg2_m8893b714dca3ea7a,
      int arg3_m8893b714dca3ea7a,
      int arg4_m8893b714dca3ea7a,
      int arg5_m8893b714dca3ea7a
   ) {
      return arg4_m8893b714dca3ea7a >= this.getMinY() && arg1_m8893b714dca3ea7a <= this.getMaxY()
         ? this.hasChunksAt(arg0_m8893b714dca3ea7a, arg2_m8893b714dca3ea7a, arg3_m8893b714dca3ea7a, arg5_m8893b714dca3ea7a)
         : false;
   }

   FeatureFlagSet enabledFeatures();

   DimensionType dimensionType();

   default boolean containsAnyLiquid(AABB arg0_m6cb809c3fe10e3b9) {
      int local2_1_m6cb809c3fe10e3b9 = Mth.floor(arg0_m6cb809c3fe10e3b9.minX);
      int local3_2_m6cb809c3fe10e3b9 = Mth.ceil(arg0_m6cb809c3fe10e3b9.maxX);
      int local4_3_m6cb809c3fe10e3b9 = Mth.floor(arg0_m6cb809c3fe10e3b9.minY);
      int local5_4_m6cb809c3fe10e3b9 = Mth.ceil(arg0_m6cb809c3fe10e3b9.maxY);
      int local6_5_m6cb809c3fe10e3b9 = Mth.floor(arg0_m6cb809c3fe10e3b9.minZ);
      int local7_6_m6cb809c3fe10e3b9 = Mth.ceil(arg0_m6cb809c3fe10e3b9.maxZ);
      BlockPos.MutableBlockPos local8_7_m6cb809c3fe10e3b9 = new BlockPos.MutableBlockPos();

      for (int local9_8_m6cb809c3fe10e3b9 = local2_1_m6cb809c3fe10e3b9; local9_8_m6cb809c3fe10e3b9 < local3_2_m6cb809c3fe10e3b9; local9_8_m6cb809c3fe10e3b9++) {
         for (int local10_9_m6cb809c3fe10e3b9 = local4_3_m6cb809c3fe10e3b9;
            local10_9_m6cb809c3fe10e3b9 < local5_4_m6cb809c3fe10e3b9;
            local10_9_m6cb809c3fe10e3b9++
         ) {
            for (int local11_10_m6cb809c3fe10e3b9 = local6_5_m6cb809c3fe10e3b9;
               local11_10_m6cb809c3fe10e3b9 < local7_6_m6cb809c3fe10e3b9;
               local11_10_m6cb809c3fe10e3b9++
            ) {
               BlockState local12_11_m6cb809c3fe10e3b9 = this.getBlockState(
                  local8_7_m6cb809c3fe10e3b9.set(local9_8_m6cb809c3fe10e3b9, local10_9_m6cb809c3fe10e3b9, local11_10_m6cb809c3fe10e3b9)
               );
               if (!local12_11_m6cb809c3fe10e3b9.getFluidState().isEmpty()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Deprecated
   default boolean hasChunkAt(int arg0_m6c6e4e18a849d664, int arg1_m6c6e4e18a849d664) {
      return this.hasChunk(SectionPos.blockToSectionCoord(arg0_m6c6e4e18a849d664), SectionPos.blockToSectionCoord(arg1_m6c6e4e18a849d664));
   }

   default boolean isWaterAt(BlockPos arg0_m9bf197a8f78ef251) {
      return this.getFluidState(arg0_m9bf197a8f78ef251).is(FluidTags.WATER);
   }

   @Override
   default int getHeight() {
      return this.dimensionType().height();
   }

   @Deprecated
   default float getLightLevelDependentMagicValue(BlockPos arg0_m82728b02eb1831c3) {
      float local2_1_m82728b02eb1831c3 = this.getMaxLocalRawBrightness(arg0_m82728b02eb1831c3) / 15.0F;
      float local3_2_m82728b02eb1831c3 = local2_1_m82728b02eb1831c3 / (4.0F - 3.0F * local2_1_m82728b02eb1831c3);
      return Mth.lerp(this.dimensionType().ambientLight(), local3_2_m82728b02eb1831c3, 1.0F);
   }

   default boolean canSeeSkyFromBelowWater(BlockPos arg0_med539430c1f61b72) {
      if (arg0_med539430c1f61b72.getY() >= this.getSeaLevel()) {
         return this.canSeeSky(arg0_med539430c1f61b72);
      }

      BlockPos local2_2_med539430c1f61b72 = new BlockPos(arg0_med539430c1f61b72.getX(), this.getSeaLevel(), arg0_med539430c1f61b72.getZ());
      if (!this.canSeeSky(local2_2_med539430c1f61b72)) {
         return false;
      }

      for (BlockPos local3_4_med539430c1f61b72 = local2_2_med539430c1f61b72.below();
         local3_4_med539430c1f61b72.getY() > arg0_med539430c1f61b72.getY();
         local3_4_med539430c1f61b72 = local3_4_med539430c1f61b72.below()
      ) {
         BlockState local4_5_med539430c1f61b72 = this.getBlockState(local3_4_med539430c1f61b72);
         if (local4_5_med539430c1f61b72.getLightBlock() > 0 && !local4_5_med539430c1f61b72.liquid()) {
            return false;
         }
      }

      return true;
   }

   default ChunkAccess getChunk(int arg0_m667b67adbfa32334, int arg1_m667b67adbfa32334, ChunkStatus arg2_m667b67adbfa32334) {
      return this.getChunk(arg0_m667b67adbfa32334, arg1_m667b67adbfa32334, arg2_m667b67adbfa32334, true);
   }

   @Nullable
   @Override
   default BlockGetter getChunkForCollisions(int arg0_m15d8c07d502de5c6, int arg1_m15d8c07d502de5c6) {
      return this.getChunk(arg0_m15d8c07d502de5c6, arg1_m15d8c07d502de5c6, ChunkStatus.EMPTY, false);
   }

   default boolean isEmptyBlock(BlockPos arg0_md1371f9ecf5915fb) {
      return this.getBlockState(arg0_md1371f9ecf5915fb).isAir();
   }

   @Deprecated
   default boolean hasChunksAt(BlockPos arg0_m3504634d3e910b2e, BlockPos arg1_m3504634d3e910b2e) {
      return this.hasChunksAt(
         arg0_m3504634d3e910b2e.getX(),
         arg0_m3504634d3e910b2e.getY(),
         arg0_m3504634d3e910b2e.getZ(),
         arg1_m3504634d3e910b2e.getX(),
         arg1_m3504634d3e910b2e.getY(),
         arg1_m3504634d3e910b2e.getZ()
      );
   }

   RegistryAccess registryAccess();

   default Stream<BlockState> getBlockStatesIfLoaded(AABB arg0_m2c70f68672d6400e) {
      int local2_1_m2c70f68672d6400e = Mth.floor(arg0_m2c70f68672d6400e.minX);
      int local3_2_m2c70f68672d6400e = Mth.floor(arg0_m2c70f68672d6400e.maxX);
      int local4_3_m2c70f68672d6400e = Mth.floor(arg0_m2c70f68672d6400e.minY);
      int local5_4_m2c70f68672d6400e = Mth.floor(arg0_m2c70f68672d6400e.maxY);
      int local6_5_m2c70f68672d6400e = Mth.floor(arg0_m2c70f68672d6400e.minZ);
      int local7_6_m2c70f68672d6400e = Mth.floor(arg0_m2c70f68672d6400e.maxZ);
      return this.hasChunksAt(
            local2_1_m2c70f68672d6400e,
            local4_3_m2c70f68672d6400e,
            local6_5_m2c70f68672d6400e,
            local3_2_m2c70f68672d6400e,
            local5_4_m2c70f68672d6400e,
            local7_6_m2c70f68672d6400e
         )
         ? this.getBlockStates(arg0_m2c70f68672d6400e)
         : Stream.empty();
   }

   @Override
   default int getMinY() {
      return this.dimensionType().minY();
   }

   Holder<Biome> getUncachedNoiseBiome(int var1, int var2, int var3);

   default ChunkAccess getChunk(int arg0_m0b4d6bc4da45c8f7, int arg1_m0b4d6bc4da45c8f7) {
      return this.getChunk(arg0_m0b4d6bc4da45c8f7, arg1_m0b4d6bc4da45c8f7, ChunkStatus.FULL, true);
   }

   default int getMaxLocalRawBrightness(BlockPos arg0_m16c6fe0aafd7d9c5) {
      return this.getMaxLocalRawBrightness(arg0_m16c6fe0aafd7d9c5, this.getSkyDarken());
   }

   default <T> HolderLookup<T> holderLookup(ResourceKey<? extends Registry<? extends T>> arg0_me8ed4036c3866ff9) {
      Registry<T> local2_1_me8ed4036c3866ff9 = this.registryAccess().lookupOrThrow(arg0_me8ed4036c3866ff9);
      return local2_1_me8ed4036c3866ff9.filterFeatures(this.enabledFeatures());
   }

   default ChunkAccess getChunk(BlockPos arg0_m4bf4ce541d2c38e0) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_m4bf4ce541d2c38e0.getX()), SectionPos.blockToSectionCoord(arg0_m4bf4ce541d2c38e0.getZ()));
   }

   int getHeight(Heightmap.Types var1, int var2, int var3);

   BiomeManager getBiomeManager();

   default Holder<Biome> getBiome(BlockPos arg0_mdb9b643b1d99906b) {
      return this.getBiomeManager().getBiome(arg0_mdb9b643b1d99906b);
   }
}

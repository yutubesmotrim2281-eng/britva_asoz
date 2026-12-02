package net.minecraft.world.level.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.TickContainerAccess;

public class ImposterProtoChunk extends ProtoChunk {
   private final LevelChunk wrapped;
   private final boolean allowWrites;

   private Heightmap.Types fixType(Heightmap.Types arg0_mc3615f3fcfe56179) {
      if (arg0_mc3615f3fcfe56179 == Heightmap.Types.WORLD_SURFACE_WG) {
         return Heightmap.Types.WORLD_SURFACE;
      } else {
         return arg0_mc3615f3fcfe56179 == Heightmap.Types.OCEAN_FLOOR_WG ? Heightmap.Types.OCEAN_FLOOR : arg0_mc3615f3fcfe56179;
      }
   }

   @Override
   public Map<Structure, StructureStart> getAllStarts() {
      return this.wrapped.getAllStarts();
   }

   @Override
   public boolean isUnsaved() {
      return false;
   }

   @Override
   public void markUnsaved() {
      this.wrapped.markUnsaved();
   }

   @Override
   public void addEntity(Entity arg0_mc2a8054633fc6c86) {
      if (this.allowWrites) {
         this.wrapped.addEntity(arg0_mc2a8054633fc6c86);
      }
   }

   public ImposterProtoChunk(LevelChunk arg0_ma87c342b4a31e721, boolean arg1_ma87c342b4a31e721) {
      super(
         arg0_ma87c342b4a31e721.getPos(),
         UpgradeData.EMPTY,
         arg0_ma87c342b4a31e721.levelHeightAccessor,
         arg0_ma87c342b4a31e721.getLevel().registryAccess().lookupOrThrow(Registries.BIOME),
         arg0_ma87c342b4a31e721.getBlendingData()
      );
      this.wrapped = arg0_ma87c342b4a31e721;
      this.allowWrites = arg1_ma87c342b4a31e721;
   }

   @Override
   public ChunkStatus getPersistedStatus() {
      return this.wrapped.getPersistedStatus();
   }

   @Override
   public void addReferenceForStructure(Structure arg0_m58b1f13aada805e9, long arg1_m58b1f13aada805e9) {
   }

   @Override
   public void setBlockEntity(BlockEntity arg0_med771dce3d6b33a4) {
      if (this.allowWrites) {
         this.wrapped.setBlockEntity(arg0_med771dce3d6b33a4);
      }
   }

   @Override
   public void setLightCorrect(boolean arg0_m27857574f9802da7) {
      this.wrapped.setLightCorrect(arg0_m27857574f9802da7);
   }

   @Override
   public void setHeightmap(Heightmap.Types arg0_mb9b03bfbffafa987, long[] arg1_mb9b03bfbffafa987) {
   }

   @Override
   public Map<Structure, LongSet> getAllReferences() {
      return this.wrapped.getAllReferences();
   }

   @Nullable
   @Override
   public BlockState setBlockState(BlockPos arg0_m449e3c529fdffc97, BlockState arg1_m449e3c529fdffc97, boolean arg2_m449e3c529fdffc97) {
      return this.allowWrites ? this.wrapped.setBlockState(arg0_m449e3c529fdffc97, arg1_m449e3c529fdffc97, arg2_m449e3c529fdffc97) : null;
   }

   @Override
   public void fillBiomesFromNoise(BiomeResolver arg0_m1a75df32a7f98980, Climate.Sampler arg1_m1a75df32a7f98980) {
      if (this.allowWrites) {
         this.wrapped.fillBiomesFromNoise(arg0_m1a75df32a7f98980, arg1_m1a75df32a7f98980);
      }
   }

   @Override
   public Heightmap getOrCreateHeightmapUnprimed(Heightmap.Types arg0_m9232169479d7795a) {
      return this.wrapped.getOrCreateHeightmapUnprimed(arg0_m9232169479d7795a);
   }

   @Override
   public CarvingMask getCarvingMask() {
      if (this.allowWrites) {
         return super.getCarvingMask();
      } else {
         throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
      }
   }

   @Override
   public boolean tryMarkSaved() {
      return false;
   }

   @Override
   public LongSet getReferencesForStructure(Structure arg0_ma786efe7275ef2c3) {
      return this.wrapped.getReferencesForStructure(arg0_ma786efe7275ef2c3);
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_m7af7b3d22882d126) {
      return this.wrapped.getBlockEntity(arg0_m7af7b3d22882d126);
   }

   @Nullable
   @Override
   public BlendingData getBlendingData() {
      return this.wrapped.getBlendingData();
   }

   @Override
   public void findBlocks(Predicate<BlockState> arg0_m4c89907372c55f39, BiConsumer<BlockPos, BlockState> arg1_m4c89907372c55f39) {
      this.wrapped.findBlocks(arg0_m4c89907372c55f39, arg1_m4c89907372c55f39);
   }

   @Override
   public void setPersistedStatus(ChunkStatus arg0_m0d635f47d6bc3166) {
      if (this.allowWrites) {
         super.setPersistedStatus(arg0_m0d635f47d6bc3166);
      }
   }

   @Override
   public void markPosForPostprocessing(BlockPos arg0_md353e6cf494b7e17) {
   }

   @Override
   public boolean isLightCorrect() {
      return this.wrapped.isLightCorrect();
   }

   @Override
   public void setBlockEntityNbt(CompoundTag arg0_m5575a655aa4c8529) {
   }

   @Override
   public TickContainerAccess<Fluid> getFluidTicks() {
      return this.allowWrites ? this.wrapped.getFluidTicks() : BlackholeTickAccess.emptyContainer();
   }

   @Nullable
   @Override
   public StructureStart getStartForStructure(Structure arg0_m2d440abb40dd414c) {
      return this.wrapped.getStartForStructure(arg0_m2d440abb40dd414c);
   }

   @Nullable
   @Override
   public CompoundTag getBlockEntityNbt(BlockPos arg0_ma36e97e217dba91a) {
      return this.wrapped.getBlockEntityNbt(arg0_ma36e97e217dba91a);
   }

   @Override
   public TickContainerAccess<Block> getBlockTicks() {
      return this.allowWrites ? this.wrapped.getBlockTicks() : BlackholeTickAccess.emptyContainer();
   }

   @Override
   public ChunkPos getPos() {
      return this.wrapped.getPos();
   }

   @Override
   public void removeBlockEntity(BlockPos arg0_m8d88a967da76413d) {
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_m43afb4804ea83ee3) {
      return this.wrapped.getBlockState(arg0_m43afb4804ea83ee3);
   }

   @Override
   public int getHeight(Heightmap.Types arg0_m147df71bca8fe711, int arg1_m147df71bca8fe711, int arg2_m147df71bca8fe711) {
      return this.wrapped.getHeight(this.fixType(arg0_m147df71bca8fe711), arg1_m147df71bca8fe711, arg2_m147df71bca8fe711);
   }

   @Override
   public void initializeLightSources() {
      this.wrapped.initializeLightSources();
   }

   @Override
   public void setAllReferences(Map<Structure, LongSet> arg0_m95a9cb217f48a127) {
   }

   @Nullable
   @Override
   public CompoundTag getBlockEntityNbtForSaving(BlockPos arg0_m4255589b302d9b84, HolderLookup.Provider arg1_m4255589b302d9b84) {
      return this.wrapped.getBlockEntityNbtForSaving(arg0_m4255589b302d9b84, arg1_m4255589b302d9b84);
   }

   @Override
   public ChunkSkyLightSources getSkyLightSources() {
      return this.wrapped.getSkyLightSources();
   }

   @Override
   public void setAllStarts(Map<Structure, StructureStart> arg0_ma0b0fa7cc550b300) {
   }

   @Override
   public void setStartForStructure(Structure arg0_mdc2fde4adee45b2a, StructureStart arg1_mdc2fde4adee45b2a) {
   }

   @Override
   public LevelChunkSection[] getSections() {
      return this.wrapped.getSections();
   }

   public LevelChunk getWrapped() {
      return this.wrapped;
   }

   @Override
   public boolean canBeSerialized() {
      return false;
   }

   @Override
   public CarvingMask getOrCreateCarvingMask() {
      if (this.allowWrites) {
         return super.getOrCreateCarvingMask();
      } else {
         throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("Meaningless in this context"));
      }
   }

   @Override
   public LevelChunkSection getSection(int arg0_m3513ff502978ed82) {
      return this.allowWrites ? this.wrapped.getSection(arg0_m3513ff502978ed82) : super.getSection(arg0_m3513ff502978ed82);
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m1752f934c54e0535) {
      return this.wrapped.getFluidState(arg0_m1752f934c54e0535);
   }

   @Override
   public ChunkAccess.PackedTicks getTicksForSerialization(long arg0_m6867d529440a3c81) {
      return this.wrapped.getTicksForSerialization(arg0_m6867d529440a3c81);
   }

   @Override
   public Holder<Biome> getNoiseBiome(int arg0_m58aa83b15807b1e0, int arg1_m58aa83b15807b1e0, int arg2_m58aa83b15807b1e0) {
      return this.wrapped.getNoiseBiome(arg0_m58aa83b15807b1e0, arg1_m58aa83b15807b1e0, arg2_m58aa83b15807b1e0);
   }
}

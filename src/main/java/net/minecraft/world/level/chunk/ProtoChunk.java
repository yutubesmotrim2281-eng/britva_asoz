package net.minecraft.world.level.chunk;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.shorts.ShortList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.BelowZeroRetrogen;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ProtoChunkTicks;
import net.minecraft.world.ticks.TickContainerAccess;

public class ProtoChunk extends ChunkAccess {
   @Nullable
   private volatile LevelLightEngine lightEngine;
   private volatile ChunkStatus status = ChunkStatus.EMPTY;
   private final List<CompoundTag> entities = Lists.newArrayList();
   @Nullable
   private CarvingMask carvingMask;
   @Nullable
   private BelowZeroRetrogen belowZeroRetrogen;
   private final ProtoChunkTicks<Block> blockTicks;
   private final ProtoChunkTicks<Fluid> fluidTicks;

   @Override
   public void setStartForStructure(Structure arg0_mca7131800a0536f8, StructureStart arg1_mca7131800a0536f8) {
      BelowZeroRetrogen local3_1_mca7131800a0536f8 = this.getBelowZeroRetrogen();
      if (local3_1_mca7131800a0536f8 != null && arg1_mca7131800a0536f8.isValid()) {
         BoundingBox local4_2_mca7131800a0536f8 = arg1_mca7131800a0536f8.getBoundingBox();
         LevelHeightAccessor local5_3_mca7131800a0536f8 = this.getHeightAccessorForGeneration();
         if (local4_2_mca7131800a0536f8.minY() < local5_3_mca7131800a0536f8.getMinY()
            || local4_2_mca7131800a0536f8.maxY() > local5_3_mca7131800a0536f8.getMaxY()) {
            return;
         }
      }

      super.setStartForStructure(arg0_mca7131800a0536f8, arg1_mca7131800a0536f8);
   }

   @Nullable
   public CarvingMask getCarvingMask() {
      return this.carvingMask;
   }

   private static <T> LevelChunkTicks<T> unpackTicks(ProtoChunkTicks<T> arg0_mf160181083c9a1d5) {
      return new LevelChunkTicks<>(arg0_mf160181083c9a1d5.scheduledTicks());
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_mea60601abe73027f) {
      int local2_1_mea60601abe73027f = arg0_mea60601abe73027f.getY();
      if (this.isOutsideBuildHeight(local2_1_mea60601abe73027f)) {
         return Blocks.VOID_AIR.defaultBlockState();
      }

      LevelChunkSection local3_3_mea60601abe73027f = this.getSection(this.getSectionIndex(local2_1_mea60601abe73027f));
      return local3_3_mea60601abe73027f.hasOnlyAir()
         ? Blocks.AIR.defaultBlockState()
         : local3_3_mea60601abe73027f.getBlockState(arg0_mea60601abe73027f.getX() & 15, local2_1_mea60601abe73027f & 15, arg0_mea60601abe73027f.getZ() & 15);
   }

   public void setCarvingMask(CarvingMask arg0_m4aa390b977a53263) {
      this.carvingMask = arg0_m4aa390b977a53263;
   }

   public LevelChunkTicks<Block> unpackBlockTicks() {
      return unpackTicks(this.blockTicks);
   }

   @Nullable
   @Override
   public BelowZeroRetrogen getBelowZeroRetrogen() {
      return this.belowZeroRetrogen;
   }

   public Map<BlockPos, BlockEntity> getBlockEntities() {
      return this.blockEntities;
   }

   @Override
   public void removeBlockEntity(BlockPos arg0_mc5314ab59463b952) {
      this.blockEntities.remove(arg0_mc5314ab59463b952);
      this.pendingBlockEntities.remove(arg0_mc5314ab59463b952);
   }

   public LevelChunkTicks<Fluid> unpackFluidTicks() {
      return unpackTicks(this.fluidTicks);
   }

   @Override
   public Holder<Biome> getNoiseBiome(int arg0_m0f62c0081f814032, int arg1_m0f62c0081f814032, int arg2_m0f62c0081f814032) {
      if (this.getHighestGeneratedStatus().isOrAfter(ChunkStatus.BIOMES)) {
         return super.getNoiseBiome(arg0_m0f62c0081f814032, arg1_m0f62c0081f814032, arg2_m0f62c0081f814032);
      } else {
         throw new IllegalStateException("Asking for biomes before we have biomes");
      }
   }

   @Override
   public void addPackedPostProcess(ShortList arg0_m6db74d7f91936bf8, int arg1_m6db74d7f91936bf8) {
      ChunkAccess.getOrCreateOffsetList(this.postProcessing, arg1_m6db74d7f91936bf8).addAll(arg0_m6db74d7f91936bf8);
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_me388c150e2f0dc23) {
      return this.blockEntities.get(arg0_me388c150e2f0dc23);
   }

   public ProtoChunk(
      ChunkPos arg0_m663a25858a58c40c,
      UpgradeData arg1_m663a25858a58c40c,
      LevelHeightAccessor arg2_m663a25858a58c40c,
      Registry<Biome> arg3_m663a25858a58c40c,
      @Nullable BlendingData arg4_m663a25858a58c40c
   ) {
      this(
         arg0_m663a25858a58c40c,
         arg1_m663a25858a58c40c,
         null,
         new ProtoChunkTicks<>(),
         new ProtoChunkTicks<>(),
         arg2_m663a25858a58c40c,
         arg3_m663a25858a58c40c,
         arg4_m663a25858a58c40c
      );
   }

   @Override
   public LevelHeightAccessor getHeightAccessorForGeneration() {
      return this.isUpgrading() ? BelowZeroRetrogen.UPGRADE_HEIGHT_ACCESSOR : this;
   }

   @Nullable
   @Override
   public BlockState setBlockState(BlockPos arg0_mc909f6bdd17e8273, BlockState arg1_mc909f6bdd17e8273, boolean arg2_mc909f6bdd17e8273) {
      int local4_1_mc909f6bdd17e8273 = arg0_mc909f6bdd17e8273.getX();
      int local5_2_mc909f6bdd17e8273 = arg0_mc909f6bdd17e8273.getY();
      int local6_3_mc909f6bdd17e8273 = arg0_mc909f6bdd17e8273.getZ();
      if (this.isOutsideBuildHeight(local5_2_mc909f6bdd17e8273)) {
         return Blocks.VOID_AIR.defaultBlockState();
      }

      int local7_5_mc909f6bdd17e8273 = this.getSectionIndex(local5_2_mc909f6bdd17e8273);
      LevelChunkSection local8_6_mc909f6bdd17e8273 = this.getSection(local7_5_mc909f6bdd17e8273);
      boolean local9_7_mc909f6bdd17e8273 = local8_6_mc909f6bdd17e8273.hasOnlyAir();
      if (local9_7_mc909f6bdd17e8273 && arg1_mc909f6bdd17e8273.is(Blocks.AIR)) {
         return arg1_mc909f6bdd17e8273;
      }

      int local10_9_mc909f6bdd17e8273 = SectionPos.sectionRelative(local4_1_mc909f6bdd17e8273);
      int local11_10_mc909f6bdd17e8273 = SectionPos.sectionRelative(local5_2_mc909f6bdd17e8273);
      int local12_11_mc909f6bdd17e8273 = SectionPos.sectionRelative(local6_3_mc909f6bdd17e8273);
      BlockState local13_12_mc909f6bdd17e8273 = local8_6_mc909f6bdd17e8273.setBlockState(
         local10_9_mc909f6bdd17e8273, local11_10_mc909f6bdd17e8273, local12_11_mc909f6bdd17e8273, arg1_mc909f6bdd17e8273
      );
      if (this.status.isOrAfter(ChunkStatus.INITIALIZE_LIGHT)) {
         boolean local14_13_mc909f6bdd17e8273 = local8_6_mc909f6bdd17e8273.hasOnlyAir();
         if (local14_13_mc909f6bdd17e8273 != local9_7_mc909f6bdd17e8273) {
            this.lightEngine.updateSectionStatus(arg0_mc909f6bdd17e8273, local14_13_mc909f6bdd17e8273);
         }

         if (LightEngine.hasDifferentLightProperties(local13_12_mc909f6bdd17e8273, arg1_mc909f6bdd17e8273)) {
            this.skyLightSources.update(this, local10_9_mc909f6bdd17e8273, local5_2_mc909f6bdd17e8273, local12_11_mc909f6bdd17e8273);
            this.lightEngine.checkBlock(arg0_mc909f6bdd17e8273);
         }
      }

      EnumSet<Heightmap.Types> local14_16_mc909f6bdd17e8273 = this.getPersistedStatus().heightmapsAfter();
      EnumSet<Heightmap.Types> local15_17_mc909f6bdd17e8273 = null;

      for (Heightmap.Types local17_19_mc909f6bdd17e8273 : local14_16_mc909f6bdd17e8273) {
         Heightmap local18_20_mc909f6bdd17e8273 = this.heightmaps.get(local17_19_mc909f6bdd17e8273);
         if (local18_20_mc909f6bdd17e8273 == null) {
            if (local15_17_mc909f6bdd17e8273 == null) {
               local15_17_mc909f6bdd17e8273 = EnumSet.noneOf(Heightmap.Types.class);
            }

            local15_17_mc909f6bdd17e8273.add(local17_19_mc909f6bdd17e8273);
         }
      }

      if (local15_17_mc909f6bdd17e8273 != null) {
         Heightmap.primeHeightmaps(this, local15_17_mc909f6bdd17e8273);
      }

      for (Heightmap.Types local17_26_mc909f6bdd17e8273 : local14_16_mc909f6bdd17e8273) {
         this.heightmaps
            .get(local17_26_mc909f6bdd17e8273)
            .update(local10_9_mc909f6bdd17e8273, local5_2_mc909f6bdd17e8273, local12_11_mc909f6bdd17e8273, arg1_mc909f6bdd17e8273);
      }

      return local13_12_mc909f6bdd17e8273;
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m034e4af09b3546a6) {
      int local2_1_m034e4af09b3546a6 = arg0_m034e4af09b3546a6.getY();
      if (this.isOutsideBuildHeight(local2_1_m034e4af09b3546a6)) {
         return Fluids.EMPTY.defaultFluidState();
      }

      LevelChunkSection local3_3_m034e4af09b3546a6 = this.getSection(this.getSectionIndex(local2_1_m034e4af09b3546a6));
      return local3_3_m034e4af09b3546a6.hasOnlyAir()
         ? Fluids.EMPTY.defaultFluidState()
         : local3_3_m034e4af09b3546a6.getFluidState(arg0_m034e4af09b3546a6.getX() & 15, local2_1_m034e4af09b3546a6 & 15, arg0_m034e4af09b3546a6.getZ() & 15);
   }

   public void setBelowZeroRetrogen(@Nullable BelowZeroRetrogen arg0_meba281c28c47c167) {
      this.belowZeroRetrogen = arg0_meba281c28c47c167;
   }

   @Override
   public TickContainerAccess<Fluid> getFluidTicks() {
      return this.fluidTicks;
   }

   @Override
   public ChunkAccess.PackedTicks getTicksForSerialization(long arg0_me5a02c26e68dcc83) {
      return new ChunkAccess.PackedTicks(this.blockTicks.pack(arg0_me5a02c26e68dcc83), this.fluidTicks.pack(arg0_me5a02c26e68dcc83));
   }

   public CarvingMask getOrCreateCarvingMask() {
      if (this.carvingMask == null) {
         this.carvingMask = new CarvingMask(this.getHeight(), this.getMinY());
      }

      return this.carvingMask;
   }

   public ProtoChunk(
      ChunkPos arg0_m9db8c670f440dd8e,
      UpgradeData arg1_m9db8c670f440dd8e,
      @Nullable LevelChunkSection[] arg2_m9db8c670f440dd8e,
      ProtoChunkTicks<Block> arg3_m9db8c670f440dd8e,
      ProtoChunkTicks<Fluid> arg4_m9db8c670f440dd8e,
      LevelHeightAccessor arg5_m9db8c670f440dd8e,
      Registry<Biome> arg6_m9db8c670f440dd8e,
      @Nullable BlendingData arg7_m9db8c670f440dd8e
   ) {
      super(arg0_m9db8c670f440dd8e, arg1_m9db8c670f440dd8e, arg5_m9db8c670f440dd8e, arg6_m9db8c670f440dd8e, 0L, arg2_m9db8c670f440dd8e, arg7_m9db8c670f440dd8e);
      this.blockTicks = arg3_m9db8c670f440dd8e;
      this.fluidTicks = arg4_m9db8c670f440dd8e;
   }

   public void setLightEngine(LevelLightEngine arg0_m8413d4d0e9927512) {
      this.lightEngine = arg0_m8413d4d0e9927512;
   }

   public static short packOffsetCoordinates(BlockPos arg0_ma3ff2579417774fc) {
      int local1_1_ma3ff2579417774fc = arg0_ma3ff2579417774fc.getX();
      int local2_2_ma3ff2579417774fc = arg0_ma3ff2579417774fc.getY();
      int local3_3_ma3ff2579417774fc = arg0_ma3ff2579417774fc.getZ();
      int local4_4_ma3ff2579417774fc = local1_1_ma3ff2579417774fc & 15;
      int local5_5_ma3ff2579417774fc = local2_2_ma3ff2579417774fc & 15;
      int local6_6_ma3ff2579417774fc = local3_3_ma3ff2579417774fc & 15;
      return (short)(local4_4_ma3ff2579417774fc | local5_5_ma3ff2579417774fc << 4 | local6_6_ma3ff2579417774fc << 8);
   }

   @Override
   public void addEntity(Entity arg0_mbde75c77e69f73d6) {
      if (!arg0_mbde75c77e69f73d6.isPassenger()) {
         CompoundTag local2_1_mbde75c77e69f73d6 = new CompoundTag();
         arg0_mbde75c77e69f73d6.save(local2_1_mbde75c77e69f73d6);
         this.addEntity(local2_1_mbde75c77e69f73d6);
      }
   }

   public List<CompoundTag> getEntities() {
      return this.entities;
   }

   @Override
   public ChunkStatus getPersistedStatus() {
      return this.status;
   }

   public Map<BlockPos, CompoundTag> getBlockEntityNbts() {
      return Collections.unmodifiableMap(this.pendingBlockEntities);
   }

   @Override
   public void markPosForPostprocessing(BlockPos arg0_mfa8c97e8f02b8de6) {
      if (!this.isOutsideBuildHeight(arg0_mfa8c97e8f02b8de6)) {
         ChunkAccess.getOrCreateOffsetList(this.postProcessing, this.getSectionIndex(arg0_mfa8c97e8f02b8de6.getY()))
            .add(packOffsetCoordinates(arg0_mfa8c97e8f02b8de6));
      }
   }

   @Override
   public void setBlockEntity(BlockEntity arg0_mae68cbc2005904e3) {
      this.pendingBlockEntities.remove(arg0_mae68cbc2005904e3.getBlockPos());
      this.blockEntities.put(arg0_mae68cbc2005904e3.getBlockPos(), arg0_mae68cbc2005904e3);
   }

   @Override
   public TickContainerAccess<Block> getBlockTicks() {
      return this.blockTicks;
   }

   public static BlockPos unpackOffsetCoordinates(short arg0_mf0ee7339316d20ba, int arg1_mf0ee7339316d20ba, ChunkPos arg2_mf0ee7339316d20ba) {
      int local3_1_mf0ee7339316d20ba = SectionPos.sectionToBlockCoord(arg2_mf0ee7339316d20ba.x, arg0_mf0ee7339316d20ba & 15);
      int local4_2_mf0ee7339316d20ba = SectionPos.sectionToBlockCoord(arg1_mf0ee7339316d20ba, arg0_mf0ee7339316d20ba >>> 4 & 15);
      int local5_3_mf0ee7339316d20ba = SectionPos.sectionToBlockCoord(arg2_mf0ee7339316d20ba.z, arg0_mf0ee7339316d20ba >>> 8 & 15);
      return new BlockPos(local3_1_mf0ee7339316d20ba, local4_2_mf0ee7339316d20ba, local5_3_mf0ee7339316d20ba);
   }

   public void setPersistedStatus(ChunkStatus arg0_mf69e6a5a37a1cf5f) {
      this.status = arg0_mf69e6a5a37a1cf5f;
      if (this.belowZeroRetrogen != null && arg0_mf69e6a5a37a1cf5f.isOrAfter(this.belowZeroRetrogen.targetStatus())) {
         this.setBelowZeroRetrogen(null);
      }

      this.markUnsaved();
   }

   @Nullable
   @Override
   public CompoundTag getBlockEntityNbtForSaving(BlockPos arg0_m5a9425bf02e14e4c, HolderLookup.Provider arg1_m5a9425bf02e14e4c) {
      BlockEntity local3_1_m5a9425bf02e14e4c = this.getBlockEntity(arg0_m5a9425bf02e14e4c);
      return local3_1_m5a9425bf02e14e4c != null
         ? local3_1_m5a9425bf02e14e4c.saveWithFullMetadata(arg1_m5a9425bf02e14e4c)
         : this.pendingBlockEntities.get(arg0_m5a9425bf02e14e4c);
   }

   public void addEntity(CompoundTag arg0_mae20a5849a82ddfb) {
      this.entities.add(arg0_mae20a5849a82ddfb);
   }
}

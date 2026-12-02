package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.WorldGenTickAccess;
import org.slf4j.Logger;

public class WorldGenRegion implements WorldGenLevel {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final StaticCache2D<GenerationChunkHolder> cache;
   private final ChunkAccess center;
   private final ServerLevel level;
   private final long seed;
   private final LevelData levelData;
   private final RandomSource random;
   private final DimensionType dimensionType;
   private final WorldGenTickAccess<Block> blockTicks = new WorldGenTickAccess<>(
      arg0_m498355a36ae1cfb1 -> this.getChunk(arg0_m498355a36ae1cfb1).getBlockTicks()
   );
   private final WorldGenTickAccess<Fluid> fluidTicks = new WorldGenTickAccess<>(
      arg0_m418bd1ea75a0a668 -> this.getChunk(arg0_m418bd1ea75a0a668).getFluidTicks()
   );
   private final BiomeManager biomeManager;
   private final ChunkStep generatingStep;
   @Nullable
   private Supplier<String> currentlyGenerating;
   private final AtomicLong subTickCount = new AtomicLong();
   private static final ResourceLocation WORLDGEN_REGION_RANDOM = ResourceLocation.withDefaultNamespace("worldgen_region_random");

   @Override
   public boolean addFreshEntity(Entity arg0_m44ed5f80a24632d8) {
      int local2_1_m44ed5f80a24632d8 = SectionPos.blockToSectionCoord(arg0_m44ed5f80a24632d8.getBlockX());
      int local3_2_m44ed5f80a24632d8 = SectionPos.blockToSectionCoord(arg0_m44ed5f80a24632d8.getBlockZ());
      this.getChunk(local2_1_m44ed5f80a24632d8, local3_2_m44ed5f80a24632d8).addEntity(arg0_m44ed5f80a24632d8);
      return true;
   }

   @Override
   public int getHeight(Heightmap.Types arg0_me75f16a48c39e827, int arg1_me75f16a48c39e827, int arg2_me75f16a48c39e827) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg1_me75f16a48c39e827), SectionPos.blockToSectionCoord(arg2_me75f16a48c39e827))
            .getHeight(arg0_me75f16a48c39e827, arg1_me75f16a48c39e827 & 15, arg2_me75f16a48c39e827 & 15)
         + 1;
   }

   @Override
   public boolean setBlock(BlockPos arg0_m7d87f1c2f789b21e, BlockState arg1_m7d87f1c2f789b21e, int arg2_m7d87f1c2f789b21e, int arg3_m7d87f1c2f789b21e) {
      if (!this.ensureCanWrite(arg0_m7d87f1c2f789b21e)) {
         return false;
      }

      ChunkAccess local5_2_m7d87f1c2f789b21e = this.getChunk(arg0_m7d87f1c2f789b21e);
      BlockState local6_3_m7d87f1c2f789b21e = local5_2_m7d87f1c2f789b21e.setBlockState(arg0_m7d87f1c2f789b21e, arg1_m7d87f1c2f789b21e, false);
      if (local6_3_m7d87f1c2f789b21e != null) {
         this.level.onBlockStateChange(arg0_m7d87f1c2f789b21e, local6_3_m7d87f1c2f789b21e, arg1_m7d87f1c2f789b21e);
      }

      if (arg1_m7d87f1c2f789b21e.hasBlockEntity()) {
         if (local5_2_m7d87f1c2f789b21e.getPersistedStatus().getChunkType() == ChunkType.LEVELCHUNK) {
            BlockEntity local7_5_m7d87f1c2f789b21e = ((EntityBlock)arg1_m7d87f1c2f789b21e.getBlock())
               .newBlockEntity(arg0_m7d87f1c2f789b21e, arg1_m7d87f1c2f789b21e);
            if (local7_5_m7d87f1c2f789b21e != null) {
               local5_2_m7d87f1c2f789b21e.setBlockEntity(local7_5_m7d87f1c2f789b21e);
            } else {
               local5_2_m7d87f1c2f789b21e.removeBlockEntity(arg0_m7d87f1c2f789b21e);
            }
         } else {
            CompoundTag local7_9_m7d87f1c2f789b21e = new CompoundTag();
            local7_9_m7d87f1c2f789b21e.putInt("x", arg0_m7d87f1c2f789b21e.getX());
            local7_9_m7d87f1c2f789b21e.putInt("y", arg0_m7d87f1c2f789b21e.getY());
            local7_9_m7d87f1c2f789b21e.putInt("z", arg0_m7d87f1c2f789b21e.getZ());
            local7_9_m7d87f1c2f789b21e.putString("id", "DUMMY");
            local5_2_m7d87f1c2f789b21e.setBlockEntityNbt(local7_9_m7d87f1c2f789b21e);
         }
      } else if (local6_3_m7d87f1c2f789b21e != null && local6_3_m7d87f1c2f789b21e.hasBlockEntity()) {
         local5_2_m7d87f1c2f789b21e.removeBlockEntity(arg0_m7d87f1c2f789b21e);
      }

      if (arg1_m7d87f1c2f789b21e.hasPostProcess(this, arg0_m7d87f1c2f789b21e)) {
         this.markPosForPostprocessing(arg0_m7d87f1c2f789b21e);
      }

      return true;
   }

   @Override
   public WorldBorder getWorldBorder() {
      return this.level.getWorldBorder();
   }

   @Override
   public ChunkAccess getChunk(int arg0_mc192cb44ac117275, int arg1_mc192cb44ac117275) {
      return this.getChunk(arg0_mc192cb44ac117275, arg1_mc192cb44ac117275, ChunkStatus.EMPTY);
   }

   @Override
   public long nextSubTickCount() {
      return this.subTickCount.getAndIncrement();
   }

   @Override
   public void levelEvent(@Nullable Player arg0_me32ec7f07e59856b, int arg1_me32ec7f07e59856b, BlockPos arg2_me32ec7f07e59856b, int arg3_me32ec7f07e59856b) {
   }

   @Override
   public DimensionType dimensionType() {
      return this.dimensionType;
   }

   @Override
   public DifficultyInstance getCurrentDifficultyAt(BlockPos arg0_m0df026f4d213ac12) {
      if (!this.hasChunk(SectionPos.blockToSectionCoord(arg0_m0df026f4d213ac12.getX()), SectionPos.blockToSectionCoord(arg0_m0df026f4d213ac12.getZ()))) {
         throw new RuntimeException("We are asking a region for a chunk out of bound");
      } else {
         return new DifficultyInstance(this.level.getDifficulty(), this.level.getDayTime(), 0L, this.level.getMoonBrightness());
      }
   }

   @Override
   public LevelTickAccess<Block> getBlockTicks() {
      return this.blockTicks;
   }

   @Override
   public LevelData getLevelData() {
      return this.levelData;
   }

   @Override
   public void setCurrentlyGenerating(@Nullable Supplier<String> arg0_mef82d3113abf3b16) {
      this.currentlyGenerating = arg0_mef82d3113abf3b16;
   }

   public ChunkPos getCenter() {
      return this.center.getPos();
   }

   @Override
   public int getSkyDarken() {
      return 0;
   }

   @Nullable
   @Override
   public Player getNearestPlayer(
      double arg0_m7b4d2987fe2c9613,
      double arg1_m7b4d2987fe2c9613,
      double arg2_m7b4d2987fe2c9613,
      double arg3_m7b4d2987fe2c9613,
      Predicate<Entity> arg4_m7b4d2987fe2c9613
   ) {
      return null;
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_mca7e7d61ddd2d1ae) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_mca7e7d61ddd2d1ae.getX()), SectionPos.blockToSectionCoord(arg0_mca7e7d61ddd2d1ae.getZ()))
         .getBlockState(arg0_mca7e7d61ddd2d1ae);
   }

   @Override
   public int getHeight() {
      return this.level.getHeight();
   }

   @Override
   public BiomeManager getBiomeManager() {
      return this.biomeManager;
   }

   @Override
   public int getMinY() {
      return this.level.getMinY();
   }

   @Override
   public boolean isClientSide() {
      return false;
   }

   @Override
   public ChunkSource getChunkSource() {
      return this.level.getChunkSource();
   }

   @Override
   public long getSeed() {
      return this.seed;
   }

   @Override
   public boolean destroyBlock(
      BlockPos arg0_mce72511b10d40257, boolean arg1_mce72511b10d40257, @Nullable Entity arg2_mce72511b10d40257, int arg3_mce72511b10d40257
   ) {
      BlockState local5_1_mce72511b10d40257 = this.getBlockState(arg0_mce72511b10d40257);
      if (local5_1_mce72511b10d40257.isAir()) {
         return false;
      }

      if (arg1_mce72511b10d40257) {
         BlockEntity local6_5_mce72511b10d40257 = local5_1_mce72511b10d40257.hasBlockEntity() ? this.getBlockEntity(arg0_mce72511b10d40257) : null;
         Block.dropResources(
            local5_1_mce72511b10d40257, this.level, arg0_mce72511b10d40257, local6_5_mce72511b10d40257, arg2_mce72511b10d40257, ItemStack.EMPTY
         );
      }

      return this.setBlock(arg0_mce72511b10d40257, Blocks.AIR.defaultBlockState(), 3, arg3_mce72511b10d40257);
   }

   @Override
   public boolean ensureCanWrite(BlockPos arg0_mbd00c67869527688) {
      int local2_1_mbd00c67869527688 = SectionPos.blockToSectionCoord(arg0_mbd00c67869527688.getX());
      int local3_2_mbd00c67869527688 = SectionPos.blockToSectionCoord(arg0_mbd00c67869527688.getZ());
      ChunkPos local4_3_mbd00c67869527688 = this.getCenter();
      int local5_4_mbd00c67869527688 = Math.abs(local4_3_mbd00c67869527688.x - local2_1_mbd00c67869527688);
      int local6_5_mbd00c67869527688 = Math.abs(local4_3_mbd00c67869527688.z - local3_2_mbd00c67869527688);
      if (local5_4_mbd00c67869527688 <= this.generatingStep.blockStateWriteRadius()
         && local6_5_mbd00c67869527688 <= this.generatingStep.blockStateWriteRadius()) {
         if (this.center.isUpgrading()) {
            LevelHeightAccessor local7_6_mbd00c67869527688 = this.center.getHeightAccessorForGeneration();
            if (local7_6_mbd00c67869527688.isOutsideBuildHeight(arg0_mbd00c67869527688.getY())) {
               return false;
            }
         }

         return true;
      } else {
         Util.logAndPauseIfInIde(
            "Detected setBlock in a far chunk ["
               + local2_1_mbd00c67869527688
               + ", "
               + local3_2_mbd00c67869527688
               + "], pos: "
               + arg0_mbd00c67869527688
               + ", status: "
               + this.generatingStep.targetStatus()
               + (this.currentlyGenerating == null ? "" : ", currently generating: " + this.currentlyGenerating.get())
         );
         return false;
      }
   }

   @Override
   public float getShade(Direction arg0_m9311d5271c7f15f0, boolean arg1_m9311d5271c7f15f0) {
      return 1.0F;
   }

   @Nullable
   @Override
   public MinecraftServer getServer() {
      return this.level.getServer();
   }

   @Override
   public boolean hasChunk(int arg0_mbabd1171ee0dd3e9, int arg1_mbabd1171ee0dd3e9) {
      int local3_1_mbabd1171ee0dd3e9 = this.center.getPos().getChessboardDistance(arg0_mbabd1171ee0dd3e9, arg1_mbabd1171ee0dd3e9);
      return local3_1_mbabd1171ee0dd3e9 < this.generatingStep.directDependencies().size();
   }

   @Override
   public LevelTickAccess<Fluid> getFluidTicks() {
      return this.fluidTicks;
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_mc2b461cca09b3bc8) {
      ChunkAccess local2_1_mc2b461cca09b3bc8 = this.getChunk(arg0_mc2b461cca09b3bc8);
      BlockEntity local3_2_mc2b461cca09b3bc8 = local2_1_mc2b461cca09b3bc8.getBlockEntity(arg0_mc2b461cca09b3bc8);
      if (local3_2_mc2b461cca09b3bc8 != null) {
         return local3_2_mc2b461cca09b3bc8;
      }

      CompoundTag local4_4_mc2b461cca09b3bc8 = local2_1_mc2b461cca09b3bc8.getBlockEntityNbt(arg0_mc2b461cca09b3bc8);
      BlockState local5_5_mc2b461cca09b3bc8 = local2_1_mc2b461cca09b3bc8.getBlockState(arg0_mc2b461cca09b3bc8);
      if (local4_4_mc2b461cca09b3bc8 != null) {
         if ("DUMMY".equals(local4_4_mc2b461cca09b3bc8.getString("id"))) {
            if (!local5_5_mc2b461cca09b3bc8.hasBlockEntity()) {
               return null;
            }

            local3_2_mc2b461cca09b3bc8 = ((EntityBlock)local5_5_mc2b461cca09b3bc8.getBlock())
               .newBlockEntity(arg0_mc2b461cca09b3bc8, local5_5_mc2b461cca09b3bc8);
         } else {
            local3_2_mc2b461cca09b3bc8 = BlockEntity.loadStatic(
               arg0_mc2b461cca09b3bc8, local5_5_mc2b461cca09b3bc8, local4_4_mc2b461cca09b3bc8, this.level.registryAccess()
            );
         }

         if (local3_2_mc2b461cca09b3bc8 != null) {
            local2_1_mc2b461cca09b3bc8.setBlockEntity(local3_2_mc2b461cca09b3bc8);
            return local3_2_mc2b461cca09b3bc8;
         }
      }

      if (local5_5_mc2b461cca09b3bc8.hasBlockEntity()) {
         LOGGER.warn("Tried to access a block entity before it was created. {}", arg0_mc2b461cca09b3bc8);
      }

      return null;
   }

   @Override
   public boolean removeBlock(BlockPos arg0_m9c21e581610683fe, boolean arg1_m9c21e581610683fe) {
      return this.setBlock(arg0_m9c21e581610683fe, Blocks.AIR.defaultBlockState(), 3);
   }

   @Deprecated
   @Override
   public ServerLevel getLevel() {
      return this.level;
   }

   public boolean isOldChunkAround(ChunkPos arg0_m82f56255ff4700df, int arg1_m82f56255ff4700df) {
      return this.level.getChunkSource().chunkMap.isOldChunkAround(arg0_m82f56255ff4700df, arg1_m82f56255ff4700df);
   }

   @Override
   public List<Player> players() {
      return Collections.emptyList();
   }

   @Override
   public RegistryAccess registryAccess() {
      return this.level.registryAccess();
   }

   @Override
   public boolean isStateAtPosition(BlockPos arg0_md9adc47e28d830b7, Predicate<BlockState> arg1_md9adc47e28d830b7) {
      return arg1_md9adc47e28d830b7.test(this.getBlockState(arg0_md9adc47e28d830b7));
   }

   @Override
   public Holder<Biome> getUncachedNoiseBiome(int arg0_mc699ba34947a8ebd, int arg1_mc699ba34947a8ebd, int arg2_mc699ba34947a8ebd) {
      return this.level.getUncachedNoiseBiome(arg0_mc699ba34947a8ebd, arg1_mc699ba34947a8ebd, arg2_mc699ba34947a8ebd);
   }

   @Override
   public void addParticle(
      ParticleOptions arg0_ma8300a2d8a36bd88,
      double arg1_ma8300a2d8a36bd88,
      double arg2_ma8300a2d8a36bd88,
      double arg3_ma8300a2d8a36bd88,
      double arg4_ma8300a2d8a36bd88,
      double arg5_ma8300a2d8a36bd88,
      double arg6_ma8300a2d8a36bd88
   ) {
   }

   private void markPosForPostprocessing(BlockPos arg0_m360bf3c0cb4c4c48) {
      this.getChunk(arg0_m360bf3c0cb4c4c48).markPosForPostprocessing(arg0_m360bf3c0cb4c4c48);
   }

   @Override
   public boolean isFluidAtPosition(BlockPos arg0_m530844c2c7e16957, Predicate<FluidState> arg1_m530844c2c7e16957) {
      return arg1_m530844c2c7e16957.test(this.getFluidState(arg0_m530844c2c7e16957));
   }

   @Override
   public LevelLightEngine getLightEngine() {
      return this.level.getLightEngine();
   }

   @Override
   public void playSound(
      @Nullable Player arg0_mb096cf8bc2d15bc0,
      BlockPos arg1_mb096cf8bc2d15bc0,
      SoundEvent arg2_mb096cf8bc2d15bc0,
      SoundSource arg3_mb096cf8bc2d15bc0,
      float arg4_mb096cf8bc2d15bc0,
      float arg5_mb096cf8bc2d15bc0
   ) {
   }

   @Override
   public RandomSource getRandom() {
      return this.random;
   }

   @Override
   public void gameEvent(Holder<GameEvent> arg0_m8bfb2a0d4daf4b42, Vec3 arg1_m8bfb2a0d4daf4b42, GameEvent.Context arg2_m8bfb2a0d4daf4b42) {
   }

   @Nullable
   @Override
   public ChunkAccess getChunk(int arg0_m024c06c6bf8b3280, int arg1_m024c06c6bf8b3280, ChunkStatus arg2_m024c06c6bf8b3280, boolean arg3_m024c06c6bf8b3280) {
      int local5_1_m024c06c6bf8b3280 = this.center.getPos().getChessboardDistance(arg0_m024c06c6bf8b3280, arg1_m024c06c6bf8b3280);
      ChunkStatus local6_4_m024c06c6bf8b3280 = local5_1_m024c06c6bf8b3280 >= this.generatingStep.directDependencies().size()
         ? null
         : this.generatingStep.directDependencies().get(local5_1_m024c06c6bf8b3280);
      GenerationChunkHolder local7_5_m024c06c6bf8b3280;
      if (local6_4_m024c06c6bf8b3280 != null) {
         local7_5_m024c06c6bf8b3280 = this.cache.get(arg0_m024c06c6bf8b3280, arg1_m024c06c6bf8b3280);
         if (arg2_m024c06c6bf8b3280.isOrBefore(local6_4_m024c06c6bf8b3280)) {
            ChunkAccess local8_6_m024c06c6bf8b3280 = local7_5_m024c06c6bf8b3280.getChunkIfPresentUnchecked(local6_4_m024c06c6bf8b3280);
            if (local8_6_m024c06c6bf8b3280 != null) {
               return local8_6_m024c06c6bf8b3280;
            }
         }
      } else {
         local7_5_m024c06c6bf8b3280 = null;
      }

      CrashReport local8_10_m024c06c6bf8b3280 = CrashReport.forThrowable(
         new IllegalStateException("Requested chunk unavailable during world generation"), "Exception generating new chunk"
      );
      CrashReportCategory local9_11_m024c06c6bf8b3280 = local8_10_m024c06c6bf8b3280.addCategory("Chunk request details");
      local9_11_m024c06c6bf8b3280.setDetail("Requested chunk", String.format(Locale.ROOT, "%d, %d", arg0_m024c06c6bf8b3280, arg1_m024c06c6bf8b3280));
      local9_11_m024c06c6bf8b3280.setDetail("Generating status", () -> this.generatingStep.targetStatus().getName());
      local9_11_m024c06c6bf8b3280.setDetail("Requested status", arg2_m024c06c6bf8b3280::getName);
      local9_11_m024c06c6bf8b3280.setDetail(
         "Actual status", () -> local7_5_m024c06c6bf8b3280 == null ? "[out of cache bounds]" : local7_5_m024c06c6bf8b3280.getPersistedStatus().getName()
      );
      local9_11_m024c06c6bf8b3280.setDetail("Maximum allowed status", () -> local6_4_m024c06c6bf8b3280 == null ? "null" : local6_4_m024c06c6bf8b3280.getName());
      local9_11_m024c06c6bf8b3280.setDetail("Dependencies", this.generatingStep.directDependencies()::toString);
      local9_11_m024c06c6bf8b3280.setDetail("Requested distance", local5_1_m024c06c6bf8b3280);
      local9_11_m024c06c6bf8b3280.setDetail("Generating chunk", this.center.getPos()::toString);
      throw new ReportedException(local8_10_m024c06c6bf8b3280);
   }

   @Override
   public <T extends Entity> List<T> getEntities(
      EntityTypeTest<Entity, T> arg0_m7e0ce6ea9a550a8e, AABB arg1_m7e0ce6ea9a550a8e, Predicate<? super T> arg2_m7e0ce6ea9a550a8e
   ) {
      return Collections.emptyList();
   }

   public WorldGenRegion(
      ServerLevel arg0_m84b4748dd26886f2,
      StaticCache2D<GenerationChunkHolder> arg1_m84b4748dd26886f2,
      ChunkStep arg2_m84b4748dd26886f2,
      ChunkAccess arg3_m84b4748dd26886f2
   ) {
      this.generatingStep = arg2_m84b4748dd26886f2;
      this.cache = arg1_m84b4748dd26886f2;
      this.center = arg3_m84b4748dd26886f2;
      this.level = arg0_m84b4748dd26886f2;
      this.seed = arg0_m84b4748dd26886f2.getSeed();
      this.levelData = arg0_m84b4748dd26886f2.getLevelData();
      this.random = arg0_m84b4748dd26886f2.getChunkSource()
         .randomState()
         .getOrCreateRandomFactory(WORLDGEN_REGION_RANDOM)
         .at(this.center.getPos().getWorldPosition());
      this.dimensionType = arg0_m84b4748dd26886f2.dimensionType();
      this.biomeManager = new BiomeManager(this, BiomeManager.obfuscateSeed(this.seed));
   }

   @Override
   public List<Entity> getEntities(
      @Nullable Entity arg0_m9d46ebf0ab7ccd52, AABB arg1_m9d46ebf0ab7ccd52, @Nullable Predicate<? super Entity> arg2_m9d46ebf0ab7ccd52
   ) {
      return Collections.emptyList();
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m28af7855405dd21f) {
      return this.getChunk(arg0_m28af7855405dd21f).getFluidState(arg0_m28af7855405dd21f);
   }

   @Override
   public int getSeaLevel() {
      return this.level.getSeaLevel();
   }

   @Override
   public FeatureFlagSet enabledFeatures() {
      return this.level.enabledFeatures();
   }
}

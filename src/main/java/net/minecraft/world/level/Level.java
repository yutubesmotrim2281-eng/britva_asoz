package net.minecraft.world.level;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;

public abstract class Level implements AutoCloseable, LevelAccessor {
   public static final Codec<ResourceKey<Level>> RESOURCE_KEY_CODEC = ResourceKey.codec(Registries.DIMENSION);
   public static final ResourceKey<Level> OVERWORLD = ResourceKey.create(Registries.DIMENSION, ResourceLocation.withDefaultNamespace("overworld"));
   public static final ResourceKey<Level> NETHER = ResourceKey.create(Registries.DIMENSION, ResourceLocation.withDefaultNamespace("the_nether"));
   public static final ResourceKey<Level> END = ResourceKey.create(Registries.DIMENSION, ResourceLocation.withDefaultNamespace("the_end"));
   public static final int MAX_LEVEL_SIZE = 30000000;
   public static final int LONG_PARTICLE_CLIP_RANGE = 512;
   public static final int SHORT_PARTICLE_CLIP_RANGE = 32;
   public static final int MAX_BRIGHTNESS = 15;
   public static final int TICKS_PER_DAY = 24000;
   public static final int MAX_ENTITY_SPAWN_Y = 20000000;
   public static final int MIN_ENTITY_SPAWN_Y = -20000000;
   protected final List<TickingBlockEntity> blockEntityTickers = Lists.newArrayList();
   protected final NeighborUpdater neighborUpdater;
   private final List<TickingBlockEntity> pendingBlockEntityTickers = Lists.newArrayList();
   private boolean tickingBlockEntities;
   private final Thread thread;
   private final boolean isDebug;
   private int skyDarken;
   protected int randValue = RandomSource.create().nextInt();
   protected final int addend = 1013904223;
   protected float oRainLevel;
   protected float rainLevel;
   protected float oThunderLevel;
   protected float thunderLevel;
   public final RandomSource random = RandomSource.create();
   @Deprecated
   private final RandomSource threadSafeRandom = RandomSource.createThreadSafe();
   private final Holder<DimensionType> dimensionTypeRegistration;
   protected final WritableLevelData levelData;
   public final boolean isClientSide;
   private final WorldBorder worldBorder;
   private final BiomeManager biomeManager;
   private final ResourceKey<Level> dimension;
   private final RegistryAccess registryAccess;
   private final DamageSources damageSources;
   private long subTickCount;

   public LevelChunk getChunkAt(BlockPos arg0_m0aa3e9f7a7d0fca2) {
      return this.getChunk(SectionPos.blockToSectionCoord(arg0_m0aa3e9f7a7d0fca2.getX()), SectionPos.blockToSectionCoord(arg0_m0aa3e9f7a7d0fca2.getZ()));
   }

   @Nullable
   public abstract MapItemSavedData getMapData(MapId var1);

   public <T extends Entity> void guardEntityTick(Consumer<T> arg0_m1399f8c62a3332f0, T arg1_m1399f8c62a3332f0) {
      try {
         arg0_m1399f8c62a3332f0.accept(arg1_m1399f8c62a3332f0);
      } catch (Throwable local3_3_m1399f8c62a3332f0) {
         CrashReport local4_4_m1399f8c62a3332f0 = CrashReport.forThrowable(local3_3_m1399f8c62a3332f0, "Ticking entity");
         CrashReportCategory local5_5_m1399f8c62a3332f0 = local4_4_m1399f8c62a3332f0.addCategory("Entity being ticked");
         arg1_m1399f8c62a3332f0.fillCrashReportCategory(local5_5_m1399f8c62a3332f0);
         throw new ReportedException(local4_4_m1399f8c62a3332f0);
      }
   }

   public long getDayTime() {
      return this.levelData.getDayTime();
   }

   public void updateNeighborsAt(BlockPos arg0_m719338c512ed72b2, Block arg1_m719338c512ed72b2, @Nullable Orientation arg2_m719338c512ed72b2) {
   }

   public <T extends Entity> void getEntities(
      EntityTypeTest<Entity, T> arg0_m7afe5091a8d732ff,
      AABB arg1_m7afe5091a8d732ff,
      Predicate<? super T> arg2_m7afe5091a8d732ff,
      List<? super T> arg3_m7afe5091a8d732ff
   ) {
      this.getEntities(arg0_m7afe5091a8d732ff, arg1_m7afe5091a8d732ff, arg2_m7afe5091a8d732ff, arg3_m7afe5091a8d732ff, Integer.MAX_VALUE);
   }

   public abstract void setMapData(MapId var1, MapItemSavedData var2);

   @Override
   public boolean removeBlock(BlockPos arg0_m6f49c784fcc3dfd0, boolean arg1_m6f49c784fcc3dfd0) {
      FluidState local3_1_m6f49c784fcc3dfd0 = this.getFluidState(arg0_m6f49c784fcc3dfd0);
      return this.setBlock(arg0_m6f49c784fcc3dfd0, local3_1_m6f49c784fcc3dfd0.createLegacyBlock(), 3 | (arg1_m6f49c784fcc3dfd0 ? 64 : 0));
   }

   public void playSeededSound(
      @Nullable Player arg0_m04145712564340f4,
      double arg1_m04145712564340f4,
      double arg2_m04145712564340f4,
      double arg3_m04145712564340f4,
      SoundEvent arg4_m04145712564340f4,
      SoundSource arg5_m04145712564340f4,
      float arg6_m04145712564340f4,
      float arg7_m04145712564340f4,
      long arg8_m04145712564340f4
   ) {
      this.playSeededSound(
         arg0_m04145712564340f4,
         arg1_m04145712564340f4,
         arg2_m04145712564340f4,
         arg3_m04145712564340f4,
         BuiltInRegistries.SOUND_EVENT.wrapAsHolder(arg4_m04145712564340f4),
         arg5_m04145712564340f4,
         arg6_m04145712564340f4,
         arg7_m04145712564340f4,
         arg8_m04145712564340f4
      );
   }

   public void setBlocksDirty(BlockPos arg0_mdde29137669a1400, BlockState arg1_mdde29137669a1400, BlockState arg2_mdde29137669a1400) {
   }

   public void explode(
      @Nullable Entity arg0_m36c7f797f957a98e,
      double arg1_m36c7f797f957a98e,
      double arg2_m36c7f797f957a98e,
      double arg3_m36c7f797f957a98e,
      float arg4_m36c7f797f957a98e,
      Level.ExplosionInteraction arg5_m36c7f797f957a98e
   ) {
      this.explode(
         arg0_m36c7f797f957a98e,
         Explosion.getDefaultDamageSource(this, arg0_m36c7f797f957a98e),
         null,
         arg1_m36c7f797f957a98e,
         arg2_m36c7f797f957a98e,
         arg3_m36c7f797f957a98e,
         arg4_m36c7f797f957a98e,
         false,
         arg5_m36c7f797f957a98e,
         ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER,
         SoundEvents.GENERIC_EXPLODE
      );
   }

   public float getRainLevel(float arg0_md00101445b7f8c21) {
      return Mth.lerp(arg0_md00101445b7f8c21, this.oRainLevel, this.rainLevel);
   }

   public void playLocalSound(
      BlockPos arg0_m9b93e82f69ab5f31,
      SoundEvent arg1_m9b93e82f69ab5f31,
      SoundSource arg2_m9b93e82f69ab5f31,
      float arg3_m9b93e82f69ab5f31,
      float arg4_m9b93e82f69ab5f31,
      boolean arg5_m9b93e82f69ab5f31
   ) {
      this.playLocalSound(
         arg0_m9b93e82f69ab5f31.getX() + 0.5,
         arg0_m9b93e82f69ab5f31.getY() + 0.5,
         arg0_m9b93e82f69ab5f31.getZ() + 0.5,
         arg1_m9b93e82f69ab5f31,
         arg2_m9b93e82f69ab5f31,
         arg3_m9b93e82f69ab5f31,
         arg4_m9b93e82f69ab5f31,
         arg5_m9b93e82f69ab5f31
      );
   }

   protected void prepareWeather() {
      if (this.levelData.isRaining()) {
         this.rainLevel = 1.0F;
         if (this.levelData.isThundering()) {
            this.thunderLevel = 1.0F;
         }
      }
   }

   protected abstract LevelEntityGetter<Entity> getEntities();

   @Nullable
   public abstract Entity getEntity(int var1);

   public void playSound(
      @Nullable Player arg0_med95c60274e73ed2,
      double arg1_med95c60274e73ed2,
      double arg2_med95c60274e73ed2,
      double arg3_med95c60274e73ed2,
      Holder<SoundEvent> arg4_med95c60274e73ed2,
      SoundSource arg5_med95c60274e73ed2,
      float arg6_med95c60274e73ed2,
      float arg7_med95c60274e73ed2
   ) {
      this.playSeededSound(
         arg0_med95c60274e73ed2,
         arg1_med95c60274e73ed2,
         arg2_med95c60274e73ed2,
         arg3_med95c60274e73ed2,
         arg4_med95c60274e73ed2,
         arg5_med95c60274e73ed2,
         arg6_med95c60274e73ed2,
         arg7_med95c60274e73ed2,
         this.threadSafeRandom.nextLong()
      );
   }

   public float getSharedSpawnAngle() {
      return this.levelData.getSpawnAngle();
   }

   public abstract TickRateManager tickRateManager();

   public void updateNeighborsAt(BlockPos arg0_m7eb99ed51530bdc8, Block arg1_m7eb99ed51530bdc8) {
   }

   public void setThunderLevel(float arg0_m9f167a6507a36f9b) {
      float local2_1_m9f167a6507a36f9b = Mth.clamp(arg0_m9f167a6507a36f9b, 0.0F, 1.0F);
      this.oThunderLevel = local2_1_m9f167a6507a36f9b;
      this.thunderLevel = local2_1_m9f167a6507a36f9b;
   }

   public BlockPos getBlockRandomPos(int arg0_mfe6b0da6897c507e, int arg1_mfe6b0da6897c507e, int arg2_mfe6b0da6897c507e, int arg3_mfe6b0da6897c507e) {
      this.randValue = this.randValue * 3 + 1013904223;
      int local5_1_mfe6b0da6897c507e = this.randValue >> 2;
      return new BlockPos(
         arg0_mfe6b0da6897c507e + (local5_1_mfe6b0da6897c507e & 15),
         arg1_mfe6b0da6897c507e + (local5_1_mfe6b0da6897c507e >> 16 & arg3_mfe6b0da6897c507e),
         arg2_mfe6b0da6897c507e + (local5_1_mfe6b0da6897c507e >> 8 & 15)
      );
   }

   @Override
   public DimensionType dimensionType() {
      return this.dimensionTypeRegistration.value();
   }

   public float getThunderLevel(float arg0_m50210ef36bb1e41c) {
      return Mth.lerp(arg0_m50210ef36bb1e41c, this.oThunderLevel, this.thunderLevel) * this.getRainLevel(arg0_m50210ef36bb1e41c);
   }

   public abstract void explode(
      @Nullable Entity var1,
      @Nullable DamageSource var2,
      @Nullable ExplosionDamageCalculator var3,
      double var4,
      double var6,
      double var8,
      float var10,
      boolean var11,
      Level.ExplosionInteraction var12,
      ParticleOptions var13,
      ParticleOptions var14,
      Holder<SoundEvent> var15
   );

   private boolean canHaveWeather() {
      return this.dimensionType().hasSkyLight() && !this.dimensionType().hasCeiling();
   }

   public CrashReportCategory fillReportDetails(CrashReport arg0_me6c3715b9e763f9c) {
      CrashReportCategory local2_1_me6c3715b9e763f9c = arg0_me6c3715b9e763f9c.addCategory("Affected level", 1);
      local2_1_me6c3715b9e763f9c.setDetail("All players", () -> this.players().size() + " total; " + this.players());
      local2_1_me6c3715b9e763f9c.setDetail("Chunk stats", this.getChunkSource()::gatherStats);
      local2_1_me6c3715b9e763f9c.setDetail("Level dimension", () -> this.dimension().location().toString());

      try {
         this.levelData.fillCrashReportCategory(local2_1_me6c3715b9e763f9c, this);
      } catch (Throwable local3_5_me6c3715b9e763f9c) {
         local2_1_me6c3715b9e763f9c.setDetailError("Level Data Unobtainable", local3_5_me6c3715b9e763f9c);
      }

      return local2_1_me6c3715b9e763f9c;
   }

   protected void tickBlockEntities() {
      ProfilerFiller local1_1_mbcbe31e10f925957 = Profiler.get();
      local1_1_mbcbe31e10f925957.push("blockEntities");
      this.tickingBlockEntities = true;
      if (!this.pendingBlockEntityTickers.isEmpty()) {
         this.blockEntityTickers.addAll(this.pendingBlockEntityTickers);
         this.pendingBlockEntityTickers.clear();
      }

      Iterator<TickingBlockEntity> local2_3_mbcbe31e10f925957 = this.blockEntityTickers.iterator();
      boolean local3_4_mbcbe31e10f925957 = this.tickRateManager().runsNormally();

      while (local2_3_mbcbe31e10f925957.hasNext()) {
         TickingBlockEntity local4_5_mbcbe31e10f925957 = local2_3_mbcbe31e10f925957.next();
         if (local4_5_mbcbe31e10f925957.isRemoved()) {
            local2_3_mbcbe31e10f925957.remove();
         } else if (local3_4_mbcbe31e10f925957 && this.shouldTickBlocksAt(local4_5_mbcbe31e10f925957.getPos())) {
            local4_5_mbcbe31e10f925957.tick();
         }
      }

      this.tickingBlockEntities = false;
      local1_1_mbcbe31e10f925957.pop();
   }

   @Nullable
   @Override
   public MinecraftServer getServer() {
      return null;
   }

   public void globalLevelEvent(int arg0_mc038c7e932e3365c, BlockPos arg1_mc038c7e932e3365c, int arg2_mc038c7e932e3365c) {
   }

   public void addDestroyBlockEffect(BlockPos arg0_mb3582455bed5ff83, BlockState arg1_mb3582455bed5ff83) {
   }

   public abstract PotionBrewing potionBrewing();

   @Override
   public void neighborShapeChanged(
      Direction arg0_mf442dcb22c87b3e0,
      BlockPos arg1_mf442dcb22c87b3e0,
      BlockPos arg2_mf442dcb22c87b3e0,
      BlockState arg3_mf442dcb22c87b3e0,
      int arg4_mf442dcb22c87b3e0,
      int arg5_mf442dcb22c87b3e0
   ) {
      this.neighborUpdater
         .shapeUpdate(
            arg0_mf442dcb22c87b3e0, arg3_mf442dcb22c87b3e0, arg1_mf442dcb22c87b3e0, arg2_mf442dcb22c87b3e0, arg4_mf442dcb22c87b3e0, arg5_mf442dcb22c87b3e0
         );
   }

   @Nullable
   @Override
   public ChunkAccess getChunk(int arg0_m26ece94a44c8f7db, int arg1_m26ece94a44c8f7db, ChunkStatus arg2_m26ece94a44c8f7db, boolean arg3_m26ece94a44c8f7db) {
      ChunkAccess local5_1_m26ece94a44c8f7db = this.getChunkSource()
         .getChunk(arg0_m26ece94a44c8f7db, arg1_m26ece94a44c8f7db, arg2_m26ece94a44c8f7db, arg3_m26ece94a44c8f7db);
      if (local5_1_m26ece94a44c8f7db == null && arg3_m26ece94a44c8f7db) {
         throw new IllegalStateException("Should always be able to create a chunk!");
      } else {
         return local5_1_m26ece94a44c8f7db;
      }
   }

   public Holder<DimensionType> dimensionTypeRegistration() {
      return this.dimensionTypeRegistration;
   }

   public abstract void playSeededSound(
      @Nullable Player var1, double var2, double var4, double var6, Holder<SoundEvent> var8, SoundSource var9, float var10, float var11, long var12
   );

   public void neighborChanged(
      BlockState arg0_m5e13d2fae5d67e82,
      BlockPos arg1_m5e13d2fae5d67e82,
      Block arg2_m5e13d2fae5d67e82,
      @Nullable Orientation arg3_m5e13d2fae5d67e82,
      boolean arg4_m5e13d2fae5d67e82
   ) {
   }

   @Override
   public boolean isFluidAtPosition(BlockPos arg0_m8360c71b6d448cc3, Predicate<FluidState> arg1_m8360c71b6d448cc3) {
      return arg1_m8360c71b6d448cc3.test(this.getFluidState(arg0_m8360c71b6d448cc3));
   }

   public boolean noSave() {
      return false;
   }

   public void removeBlockEntity(BlockPos arg0_ma2a34d802e55ced9) {
      if (!this.isOutsideBuildHeight(arg0_ma2a34d802e55ced9)) {
         this.getChunkAt(arg0_ma2a34d802e55ced9).removeBlockEntity(arg0_ma2a34d802e55ced9);
      }
   }

   public void explode(
      @Nullable Entity arg0_m66ef551cacabb0dc,
      double arg1_m66ef551cacabb0dc,
      double arg2_m66ef551cacabb0dc,
      double arg3_m66ef551cacabb0dc,
      float arg4_m66ef551cacabb0dc,
      boolean arg5_m66ef551cacabb0dc,
      Level.ExplosionInteraction arg6_m66ef551cacabb0dc
   ) {
      this.explode(
         arg0_m66ef551cacabb0dc,
         Explosion.getDefaultDamageSource(this, arg0_m66ef551cacabb0dc),
         null,
         arg1_m66ef551cacabb0dc,
         arg2_m66ef551cacabb0dc,
         arg3_m66ef551cacabb0dc,
         arg4_m66ef551cacabb0dc,
         arg5_m66ef551cacabb0dc,
         arg6_m66ef551cacabb0dc,
         ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER,
         SoundEvents.GENERIC_EXPLODE
      );
   }

   public void playLocalSound(
      double arg0_m9f6f40f6e91d74a1,
      double arg1_m9f6f40f6e91d74a1,
      double arg2_m9f6f40f6e91d74a1,
      SoundEvent arg3_m9f6f40f6e91d74a1,
      SoundSource arg4_m9f6f40f6e91d74a1,
      float arg5_m9f6f40f6e91d74a1,
      float arg6_m9f6f40f6e91d74a1,
      boolean arg7_m9f6f40f6e91d74a1
   ) {
   }

   public void setSkyFlashTime(int arg0_m01f85ff1123c65d2) {
   }

   @Override
   public int getSkyDarken() {
      return this.skyDarken;
   }

   @Override
   public LevelData getLevelData() {
      return this.levelData;
   }

   public void onBlockStateChange(BlockPos arg0_me7ff9bdf5bd50cb9, BlockState arg1_me7ff9bdf5bd50cb9, BlockState arg2_me7ff9bdf5bd50cb9) {
   }

   public boolean shouldTickDeath(Entity arg0_mbe3ca6a7c7a48b3d) {
      return true;
   }

   public void blockEntityChanged(BlockPos arg0_m9fde37f5240aa36a) {
      if (this.hasChunkAt(arg0_m9fde37f5240aa36a)) {
         this.getChunkAt(arg0_m9fde37f5240aa36a).markUnsaved();
      }
   }

   public boolean isThundering() {
      return this.canHaveWeather() && this.getThunderLevel(1.0F) > 0.9;
   }

   public static boolean isInSpawnableBounds(BlockPos arg0_m551fda12fd9d0ae0) {
      return !isOutsideSpawnableHeight(arg0_m551fda12fd9d0ae0.getY()) && isInWorldBoundsHorizontal(arg0_m551fda12fd9d0ae0);
   }

   private static boolean isOutsideSpawnableHeight(int arg0_m4130a066963f09c0) {
      return arg0_m4130a066963f09c0 < -20000000 || arg0_m4130a066963f09c0 >= 20000000;
   }

   public <T extends Entity> void getEntities(
      EntityTypeTest<Entity, T> arg0_ma53eabd0094eb199,
      AABB arg1_ma53eabd0094eb199,
      Predicate<? super T> arg2_ma53eabd0094eb199,
      List<? super T> arg3_ma53eabd0094eb199,
      int arg4_ma53eabd0094eb199
   ) {
      Profiler.get().incrementCounter("getEntities");
      this.getEntities().get(arg0_ma53eabd0094eb199, arg1_ma53eabd0094eb199, arg4_m4261ff5e832b6807 -> {
         if (arg2_ma53eabd0094eb199.test(arg4_m4261ff5e832b6807)) {
            arg3_ma53eabd0094eb199.add(arg4_m4261ff5e832b6807);
            if (arg3_ma53eabd0094eb199.size() >= arg4_ma53eabd0094eb199) {
               return AbortableIterationConsumer.Continuation.ABORT;
            }
         }

         if (arg4_m4261ff5e832b6807 instanceof EnderDragon local5_2_m4261ff5e832b6807) {
            for (EnderDragonPart local9_4_m4261ff5e832b6807 : local5_2_m4261ff5e832b6807.getSubEntities()) {
               T local10_5_m4261ff5e832b6807 = arg0_ma53eabd0094eb199.tryCast(local9_4_m4261ff5e832b6807);
               if (local10_5_m4261ff5e832b6807 != null && arg2_ma53eabd0094eb199.test(local10_5_m4261ff5e832b6807)) {
                  arg3_ma53eabd0094eb199.add(local10_5_m4261ff5e832b6807);
                  if (arg3_ma53eabd0094eb199.size() >= arg4_ma53eabd0094eb199) {
                     return AbortableIterationConsumer.Continuation.ABORT;
                  }
               }
            }
         }

         return AbortableIterationConsumer.Continuation.CONTINUE;
      });
   }

   public void playSound(
      @Nullable Entity arg0_m65417cc7e250173c,
      BlockPos arg1_m65417cc7e250173c,
      SoundEvent arg2_m65417cc7e250173c,
      SoundSource arg3_m65417cc7e250173c,
      float arg4_m65417cc7e250173c,
      float arg5_m65417cc7e250173c
   ) {
      this.playSound(
         arg0_m65417cc7e250173c instanceof Player local7_1_m65417cc7e250173c ? local7_1_m65417cc7e250173c : null,
         arg1_m65417cc7e250173c,
         arg2_m65417cc7e250173c,
         arg3_m65417cc7e250173c,
         arg4_m65417cc7e250173c,
         arg5_m65417cc7e250173c
      );
   }

   public boolean loadedAndEntityCanStandOnFace(BlockPos arg0_m4fcec591800106fb, Entity arg1_m4fcec591800106fb, Direction arg2_m4fcec591800106fb) {
      if (this.isOutsideBuildHeight(arg0_m4fcec591800106fb)) {
         return false;
      }

      ChunkAccess local4_2_m4fcec591800106fb = this.getChunk(
         SectionPos.blockToSectionCoord(arg0_m4fcec591800106fb.getX()), SectionPos.blockToSectionCoord(arg0_m4fcec591800106fb.getZ()), ChunkStatus.FULL, false
      );
      return local4_2_m4fcec591800106fb == null
         ? false
         : local4_2_m4fcec591800106fb.getBlockState(arg0_m4fcec591800106fb)
            .entityCanStandOnFace(this, arg0_m4fcec591800106fb, arg1_m4fcec591800106fb, arg2_m4fcec591800106fb);
   }

   public boolean isNight() {
      return !this.dimensionType().hasFixedTime() && !this.isDay();
   }

   @Override
   public boolean destroyBlock(
      BlockPos arg0_m9851f937678617f4, boolean arg1_m9851f937678617f4, @Nullable Entity arg2_m9851f937678617f4, int arg3_m9851f937678617f4
   ) {
      BlockState local5_1_m9851f937678617f4 = this.getBlockState(arg0_m9851f937678617f4);
      if (local5_1_m9851f937678617f4.isAir()) {
         return false;
      }

      FluidState local6_3_m9851f937678617f4 = this.getFluidState(arg0_m9851f937678617f4);
      if (!(local5_1_m9851f937678617f4.getBlock() instanceof BaseFireBlock)) {
         this.levelEvent(2001, arg0_m9851f937678617f4, Block.getId(local5_1_m9851f937678617f4));
      }

      if (arg1_m9851f937678617f4) {
         BlockEntity local7_7_m9851f937678617f4 = local5_1_m9851f937678617f4.hasBlockEntity() ? this.getBlockEntity(arg0_m9851f937678617f4) : null;
         Block.dropResources(local5_1_m9851f937678617f4, this, arg0_m9851f937678617f4, local7_7_m9851f937678617f4, arg2_m9851f937678617f4, ItemStack.EMPTY);
      }

      boolean local7_9_m9851f937678617f4 = this.setBlock(arg0_m9851f937678617f4, local6_3_m9851f937678617f4.createLegacyBlock(), 3, arg3_m9851f937678617f4);
      if (local7_9_m9851f937678617f4) {
         this.gameEvent(GameEvent.BLOCK_DESTROY, arg0_m9851f937678617f4, GameEvent.Context.of(arg2_m9851f937678617f4, local5_1_m9851f937678617f4));
      }

      return local7_9_m9851f937678617f4;
   }

   public void blockEvent(BlockPos arg0_mbb533a3e2dad9867, Block arg1_mbb533a3e2dad9867, int arg2_mbb533a3e2dad9867, int arg3_mbb533a3e2dad9867) {
      this.getBlockState(arg0_mbb533a3e2dad9867).triggerEvent(this, arg0_mbb533a3e2dad9867, arg2_mbb533a3e2dad9867, arg3_mbb533a3e2dad9867);
   }

   @Override
   public boolean setBlock(BlockPos arg0_me6c2f10eeef12d27, BlockState arg1_me6c2f10eeef12d27, int arg2_me6c2f10eeef12d27, int arg3_me6c2f10eeef12d27) {
      if (this.isOutsideBuildHeight(arg0_me6c2f10eeef12d27)) {
         return false;
      }

      if (!this.isClientSide && this.isDebug()) {
         return false;
      }

      LevelChunk local5_3_me6c2f10eeef12d27 = this.getChunkAt(arg0_me6c2f10eeef12d27);
      Block local6_4_me6c2f10eeef12d27 = arg1_me6c2f10eeef12d27.getBlock();
      BlockState local7_7_me6c2f10eeef12d27 = local5_3_me6c2f10eeef12d27.setBlockState(
         arg0_me6c2f10eeef12d27, arg1_me6c2f10eeef12d27, (arg2_me6c2f10eeef12d27 & 64) != 0
      );
      if (local7_7_me6c2f10eeef12d27 == null) {
         return false;
      }

      BlockState local8_9_me6c2f10eeef12d27 = this.getBlockState(arg0_me6c2f10eeef12d27);
      if (local8_9_me6c2f10eeef12d27 == arg1_me6c2f10eeef12d27) {
         if (local7_7_me6c2f10eeef12d27 != local8_9_me6c2f10eeef12d27) {
            this.setBlocksDirty(arg0_me6c2f10eeef12d27, local7_7_me6c2f10eeef12d27, local8_9_me6c2f10eeef12d27);
         }

         if ((arg2_me6c2f10eeef12d27 & 2) != 0
            && (!this.isClientSide || (arg2_me6c2f10eeef12d27 & 4) == 0)
            && (
               this.isClientSide
                  || local5_3_me6c2f10eeef12d27.getFullStatus() != null && local5_3_me6c2f10eeef12d27.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING)
            )) {
            this.sendBlockUpdated(arg0_me6c2f10eeef12d27, local7_7_me6c2f10eeef12d27, arg1_me6c2f10eeef12d27, arg2_me6c2f10eeef12d27);
         }

         if ((arg2_me6c2f10eeef12d27 & 1) != 0) {
            this.blockUpdated(arg0_me6c2f10eeef12d27, local7_7_me6c2f10eeef12d27.getBlock());
            if (!this.isClientSide && arg1_me6c2f10eeef12d27.hasAnalogOutputSignal()) {
               this.updateNeighbourForOutputSignal(arg0_me6c2f10eeef12d27, local6_4_me6c2f10eeef12d27);
            }
         }

         if ((arg2_me6c2f10eeef12d27 & 16) == 0 && arg3_me6c2f10eeef12d27 > 0) {
            int local9_15_me6c2f10eeef12d27 = arg2_me6c2f10eeef12d27 & -34;
            local7_7_me6c2f10eeef12d27.updateIndirectNeighbourShapes(this, arg0_me6c2f10eeef12d27, local9_15_me6c2f10eeef12d27, arg3_me6c2f10eeef12d27 - 1);
            arg1_me6c2f10eeef12d27.updateNeighbourShapes(this, arg0_me6c2f10eeef12d27, local9_15_me6c2f10eeef12d27, arg3_me6c2f10eeef12d27 - 1);
            arg1_me6c2f10eeef12d27.updateIndirectNeighbourShapes(this, arg0_me6c2f10eeef12d27, local9_15_me6c2f10eeef12d27, arg3_me6c2f10eeef12d27 - 1);
         }

         this.onBlockStateChange(arg0_me6c2f10eeef12d27, local7_7_me6c2f10eeef12d27, local8_9_me6c2f10eeef12d27);
      }

      return true;
   }

   public abstract void playSeededSound(@Nullable Player var1, Entity var2, Holder<SoundEvent> var3, SoundSource var4, float var5, float var6, long var7);

   public boolean isLoaded(BlockPos arg0_m883841e2084d4039) {
      return this.isOutsideBuildHeight(arg0_m883841e2084d4039)
         ? false
         : this.getChunkSource()
            .hasChunk(SectionPos.blockToSectionCoord(arg0_m883841e2084d4039.getX()), SectionPos.blockToSectionCoord(arg0_m883841e2084d4039.getZ()));
   }

   public void explode(
      @Nullable Entity arg0_mf2354955155d8d6c,
      @Nullable DamageSource arg1_mf2354955155d8d6c,
      @Nullable ExplosionDamageCalculator arg2_mf2354955155d8d6c,
      Vec3 arg3_mf2354955155d8d6c,
      float arg4_mf2354955155d8d6c,
      boolean arg5_mf2354955155d8d6c,
      Level.ExplosionInteraction arg6_mf2354955155d8d6c
   ) {
      this.explode(
         arg0_mf2354955155d8d6c,
         arg1_mf2354955155d8d6c,
         arg2_mf2354955155d8d6c,
         arg3_mf2354955155d8d6c.x(),
         arg3_mf2354955155d8d6c.y(),
         arg3_mf2354955155d8d6c.z(),
         arg4_mf2354955155d8d6c,
         arg5_mf2354955155d8d6c,
         arg6_mf2354955155d8d6c,
         ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER,
         SoundEvents.GENERIC_EXPLODE
      );
   }

   public void updateNeighborsAtExceptFromFacing(
      BlockPos arg0_m9333c45588596fa2, Block arg1_m9333c45588596fa2, Direction arg2_m9333c45588596fa2, @Nullable Orientation arg3_m9333c45588596fa2
   ) {
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m7f33d61e4863150c) {
      if (this.isOutsideBuildHeight(arg0_m7f33d61e4863150c)) {
         return Fluids.EMPTY.defaultFluidState();
      }

      LevelChunk local2_2_m7f33d61e4863150c = this.getChunkAt(arg0_m7f33d61e4863150c);
      return local2_2_m7f33d61e4863150c.getFluidState(arg0_m7f33d61e4863150c);
   }

   public void neighborChanged(BlockPos arg0_m6244b920ddcaf115, Block arg1_m6244b920ddcaf115, @Nullable Orientation arg2_m6244b920ddcaf115) {
   }

   public boolean mayInteract(Player arg0_macf2b38bdbc76ff0, BlockPos arg1_macf2b38bdbc76ff0) {
      return true;
   }

   @Override
   public boolean isClientSide() {
      return this.isClientSide;
   }

   public void disconnect() {
   }

   public abstract Collection<EnderDragonPart> dragonParts();

   @Override
   public RandomSource getRandom() {
      return this.random;
   }

   @Override
   public boolean isStateAtPosition(BlockPos arg0_mc6232c397b4f90d3, Predicate<BlockState> arg1_mc6232c397b4f90d3) {
      return arg1_mc6232c397b4f90d3.test(this.getBlockState(arg0_mc6232c397b4f90d3));
   }

   public boolean isInWorldBounds(BlockPos arg0_m370b811ee678461f) {
      return !this.isOutsideBuildHeight(arg0_m370b811ee678461f) && isInWorldBoundsHorizontal(arg0_m370b811ee678461f);
   }

   public boolean isRaining() {
      return this.canHaveWeather() && this.getRainLevel(1.0F) > 0.2;
   }

   public void addAlwaysVisibleParticle(
      ParticleOptions arg0_mef016d790245eb45,
      double arg1_mef016d790245eb45,
      double arg2_mef016d790245eb45,
      double arg3_mef016d790245eb45,
      double arg4_mef016d790245eb45,
      double arg5_mef016d790245eb45,
      double arg6_mef016d790245eb45
   ) {
   }

   public boolean shouldTickBlocksAt(long arg0_m61b61cb596074736) {
      return true;
   }

   @Override
   public List<Entity> getEntities(@Nullable Entity arg0_mb4672d7a3792e7e3, AABB arg1_mb4672d7a3792e7e3, Predicate<? super Entity> arg2_mb4672d7a3792e7e3) {
      Profiler.get().incrementCounter("getEntities");
      List<Entity> local4_1_mb4672d7a3792e7e3 = Lists.newArrayList();
      this.getEntities().get(arg1_mb4672d7a3792e7e3, arg3_m5f0655e6e2a0226f -> {
         if (arg3_m5f0655e6e2a0226f != arg0_mb4672d7a3792e7e3 && arg2_mb4672d7a3792e7e3.test(arg3_m5f0655e6e2a0226f)) {
            local4_1_mb4672d7a3792e7e3.add(arg3_m5f0655e6e2a0226f);
         }
      });

      for (EnderDragonPart local6_3_mb4672d7a3792e7e3 : this.dragonParts()) {
         if (local6_3_mb4672d7a3792e7e3 != arg0_mb4672d7a3792e7e3
            && local6_3_mb4672d7a3792e7e3.parentMob != arg0_mb4672d7a3792e7e3
            && arg2_mb4672d7a3792e7e3.test(local6_3_mb4672d7a3792e7e3)
            && arg1_mb4672d7a3792e7e3.intersects(local6_3_mb4672d7a3792e7e3.getBoundingBox())) {
            local4_1_mb4672d7a3792e7e3.add(local6_3_mb4672d7a3792e7e3);
         }
      }

      return local4_1_mb4672d7a3792e7e3;
   }

   @Override
   public LevelLightEngine getLightEngine() {
      return this.getChunkSource().getLightEngine();
   }

   @Override
   public int getHeight(Heightmap.Types arg0_m1f0aaf3f7f977e95, int arg1_m1f0aaf3f7f977e95, int arg2_m1f0aaf3f7f977e95) {
      int local4_1_m1f0aaf3f7f977e95;
      if (arg1_m1f0aaf3f7f977e95 >= -30000000 && arg2_m1f0aaf3f7f977e95 >= -30000000 && arg1_m1f0aaf3f7f977e95 < 30000000 && arg2_m1f0aaf3f7f977e95 < 30000000) {
         if (this.hasChunk(SectionPos.blockToSectionCoord(arg1_m1f0aaf3f7f977e95), SectionPos.blockToSectionCoord(arg2_m1f0aaf3f7f977e95))) {
            local4_1_m1f0aaf3f7f977e95 = this.getChunk(
                     SectionPos.blockToSectionCoord(arg1_m1f0aaf3f7f977e95), SectionPos.blockToSectionCoord(arg2_m1f0aaf3f7f977e95)
                  )
                  .getHeight(arg0_m1f0aaf3f7f977e95, arg1_m1f0aaf3f7f977e95 & 15, arg2_m1f0aaf3f7f977e95 & 15)
               + 1;
         } else {
            local4_1_m1f0aaf3f7f977e95 = this.getMinY();
         }
      } else {
         local4_1_m1f0aaf3f7f977e95 = this.getSeaLevel() + 1;
      }

      return local4_1_m1f0aaf3f7f977e95;
   }

   public ResourceKey<Level> dimension() {
      return this.dimension;
   }

   @Override
   public <T extends Entity> List<T> getEntities(
      EntityTypeTest<Entity, T> arg0_m2314fb4c54b0f2ea, AABB arg1_m2314fb4c54b0f2ea, Predicate<? super T> arg2_m2314fb4c54b0f2ea
   ) {
      List<T> local4_1_m2314fb4c54b0f2ea = Lists.newArrayList();
      this.getEntities(arg0_m2314fb4c54b0f2ea, arg1_m2314fb4c54b0f2ea, arg2_m2314fb4c54b0f2ea, local4_1_m2314fb4c54b0f2ea);
      return local4_1_m2314fb4c54b0f2ea;
   }

   @Override
   public void addParticle(
      ParticleOptions arg0_mfdc8c3688e0783f3,
      double arg1_mfdc8c3688e0783f3,
      double arg2_mfdc8c3688e0783f3,
      double arg3_mfdc8c3688e0783f3,
      double arg4_mfdc8c3688e0783f3,
      double arg5_mfdc8c3688e0783f3,
      double arg6_mfdc8c3688e0783f3
   ) {
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_m0a21e564bc8a1616) {
      if (this.isOutsideBuildHeight(arg0_m0a21e564bc8a1616)) {
         return null;
      } else {
         return !this.isClientSide && Thread.currentThread() != this.thread
            ? null
            : this.getChunkAt(arg0_m0a21e564bc8a1616).getBlockEntity(arg0_m0a21e564bc8a1616, LevelChunk.EntityCreationType.IMMEDIATE);
      }
   }

   public float getSunAngle(float arg0_mf3129e99019b526a) {
      float local2_1_mf3129e99019b526a = this.getTimeOfDay(arg0_mf3129e99019b526a);
      return local2_1_mf3129e99019b526a * (float) (Math.PI * 2);
   }

   public void broadcastDamageEvent(Entity arg0_mb7a2da3a46ffd264, DamageSource arg1_mb7a2da3a46ffd264) {
   }

   @Override
   public void playSound(
      @Nullable Player arg0_mffee799685b7370b,
      BlockPos arg1_mffee799685b7370b,
      SoundEvent arg2_mffee799685b7370b,
      SoundSource arg3_mffee799685b7370b,
      float arg4_mffee799685b7370b,
      float arg5_mffee799685b7370b
   ) {
      this.playSound(
         arg0_mffee799685b7370b,
         arg1_mffee799685b7370b.getX() + 0.5,
         arg1_mffee799685b7370b.getY() + 0.5,
         arg1_mffee799685b7370b.getZ() + 0.5,
         arg2_mffee799685b7370b,
         arg3_mffee799685b7370b,
         arg4_mffee799685b7370b,
         arg5_mffee799685b7370b
      );
   }

   public long getGameTime() {
      return this.levelData.getGameTime();
   }

   public abstract MapId getFreeMapId();

   @Override
   public long nextSubTickCount() {
      return this.subTickCount++;
   }

   public abstract void sendBlockUpdated(BlockPos var1, BlockState var2, BlockState var3, int var4);

   public void setRainLevel(float arg0_m8ad5298114653b05) {
      float local2_1_m8ad5298114653b05 = Mth.clamp(arg0_m8ad5298114653b05, 0.0F, 1.0F);
      this.oRainLevel = local2_1_m8ad5298114653b05;
      this.rainLevel = local2_1_m8ad5298114653b05;
   }

   public void broadcastEntityEvent(Entity arg0_m7bc1c840f52dc798, byte arg1_m7bc1c840f52dc798) {
   }

   public boolean loadedAndEntityCanStandOn(BlockPos arg0_m8466cc124ccffd2b, Entity arg1_m8466cc124ccffd2b) {
      return this.loadedAndEntityCanStandOnFace(arg0_m8466cc124ccffd2b, arg1_m8466cc124ccffd2b, Direction.UP);
   }

   public void addParticle(
      ParticleOptions arg0_m1c095e9c342d3966,
      boolean arg1_m1c095e9c342d3966,
      boolean arg2_m1c095e9c342d3966,
      double arg3_m1c095e9c342d3966,
      double arg4_m1c095e9c342d3966,
      double arg5_m1c095e9c342d3966,
      double arg6_m1c095e9c342d3966,
      double arg7_m1c095e9c342d3966,
      double arg8_m1c095e9c342d3966
   ) {
   }

   public abstract String gatherChunkSourceStats();

   @Override
   public BiomeManager getBiomeManager() {
      return this.biomeManager;
   }

   @Override
   public boolean setBlock(BlockPos arg0_m91c3eecf1331ffbc, BlockState arg1_m91c3eecf1331ffbc, int arg2_m91c3eecf1331ffbc) {
      return this.setBlock(arg0_m91c3eecf1331ffbc, arg1_m91c3eecf1331ffbc, arg2_m91c3eecf1331ffbc, 512);
   }

   public abstract void destroyBlockProgress(int var1, BlockPos var2, int var3);

   public void setBlockEntity(BlockEntity arg0_m9a0bec20bc2361c3) {
      BlockPos local2_1_m9a0bec20bc2361c3 = arg0_m9a0bec20bc2361c3.getBlockPos();
      if (!this.isOutsideBuildHeight(local2_1_m9a0bec20bc2361c3)) {
         this.getChunkAt(local2_1_m9a0bec20bc2361c3).addAndRegisterBlockEntity(arg0_m9a0bec20bc2361c3);
      }
   }

   public void playSound(
      @Nullable Player arg0_m473165c8329258c4,
      double arg1_m473165c8329258c4,
      double arg2_m473165c8329258c4,
      double arg3_m473165c8329258c4,
      SoundEvent arg4_m473165c8329258c4,
      SoundSource arg5_m473165c8329258c4,
      float arg6_m473165c8329258c4,
      float arg7_m473165c8329258c4
   ) {
      this.playSeededSound(
         arg0_m473165c8329258c4,
         arg1_m473165c8329258c4,
         arg2_m473165c8329258c4,
         arg3_m473165c8329258c4,
         arg4_m473165c8329258c4,
         arg5_m473165c8329258c4,
         arg6_m473165c8329258c4,
         arg7_m473165c8329258c4,
         this.threadSafeRandom.nextLong()
      );
   }

   public boolean isDay() {
      return !this.dimensionType().hasFixedTime() && this.skyDarken < 4;
   }

   @Override
   public void close() throws IOException {
      this.getChunkSource().close();
   }

   public void addBlockEntityTicker(TickingBlockEntity arg0_m209502843a68012d) {
      (this.tickingBlockEntities ? this.pendingBlockEntityTickers : this.blockEntityTickers).add(arg0_m209502843a68012d);
   }

   protected Level(
      WritableLevelData arg0_mf7fb0ec2fe60d12d,
      ResourceKey<Level> arg1_mf7fb0ec2fe60d12d,
      RegistryAccess arg2_mf7fb0ec2fe60d12d,
      Holder<DimensionType> arg3_mf7fb0ec2fe60d12d,
      boolean arg4_mf7fb0ec2fe60d12d,
      boolean arg5_mf7fb0ec2fe60d12d,
      long arg6_mf7fb0ec2fe60d12d,
      int arg7_mf7fb0ec2fe60d12d
   ) {
      this.levelData = arg0_mf7fb0ec2fe60d12d;
      this.dimensionTypeRegistration = arg3_mf7fb0ec2fe60d12d;
      final DimensionType local10_1_mf7fb0ec2fe60d12d = arg3_mf7fb0ec2fe60d12d.value();
      this.dimension = arg1_mf7fb0ec2fe60d12d;
      this.isClientSide = arg4_mf7fb0ec2fe60d12d;
      if (local10_1_mf7fb0ec2fe60d12d.coordinateScale() != 1.0) {
         this.worldBorder = new WorldBorder() {
            @Override
            public double getCenterZ() {
               return super.getCenterZ() / local10_1_mf7fb0ec2fe60d12d.coordinateScale();
            }

            @Override
            public double getCenterX() {
               return super.getCenterX() / local10_1_mf7fb0ec2fe60d12d.coordinateScale();
            }
         };
      } else {
         this.worldBorder = new WorldBorder();
      }

      this.thread = Thread.currentThread();
      this.biomeManager = new BiomeManager(this, arg6_mf7fb0ec2fe60d12d);
      this.isDebug = arg5_mf7fb0ec2fe60d12d;
      this.neighborUpdater = new CollectingNeighborUpdater(this, arg7_mf7fb0ec2fe60d12d);
      this.registryAccess = arg2_mf7fb0ec2fe60d12d;
      this.damageSources = new DamageSources(arg2_mf7fb0ec2fe60d12d);
   }

   public DamageSources damageSources() {
      return this.damageSources;
   }

   private static boolean isInWorldBoundsHorizontal(BlockPos arg0_m521903f53496cd8d) {
      return arg0_m521903f53496cd8d.getX() >= -30000000
         && arg0_m521903f53496cd8d.getZ() >= -30000000
         && arg0_m521903f53496cd8d.getX() < 30000000
         && arg0_m521903f53496cd8d.getZ() < 30000000;
   }

   public void explode(
      @Nullable Entity arg0_m02e3829169bda62b,
      @Nullable DamageSource arg1_m02e3829169bda62b,
      @Nullable ExplosionDamageCalculator arg2_m02e3829169bda62b,
      double arg3_m02e3829169bda62b,
      double arg4_m02e3829169bda62b,
      double arg5_m02e3829169bda62b,
      float arg6_m02e3829169bda62b,
      boolean arg7_m02e3829169bda62b,
      Level.ExplosionInteraction arg8_m02e3829169bda62b
   ) {
      this.explode(
         arg0_m02e3829169bda62b,
         arg1_m02e3829169bda62b,
         arg2_m02e3829169bda62b,
         arg3_m02e3829169bda62b,
         arg4_m02e3829169bda62b,
         arg5_m02e3829169bda62b,
         arg6_m02e3829169bda62b,
         arg7_m02e3829169bda62b,
         arg8_m02e3829169bda62b,
         ParticleTypes.EXPLOSION,
         ParticleTypes.EXPLOSION_EMITTER,
         SoundEvents.GENERIC_EXPLODE
      );
   }

   public boolean isRainingAt(BlockPos arg0_m4cc183146d3665f9) {
      if (!this.isRaining()) {
         return false;
      }

      if (!this.canSeeSky(arg0_m4cc183146d3665f9)) {
         return false;
      }

      if (this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, arg0_m4cc183146d3665f9).getY() > arg0_m4cc183146d3665f9.getY()) {
         return false;
      }

      Biome local2_4_m4cc183146d3665f9 = this.getBiome(arg0_m4cc183146d3665f9).value();
      return local2_4_m4cc183146d3665f9.getPrecipitationAt(arg0_m4cc183146d3665f9, this.getSeaLevel()) == Biome.Precipitation.RAIN;
   }

   @Override
   public DifficultyInstance getCurrentDifficultyAt(BlockPos arg0_m9d8ca256f56ba956) {
      long local2_1_m9d8ca256f56ba956 = 0L;
      float local4_2_m9d8ca256f56ba956 = 0.0F;
      if (this.hasChunkAt(arg0_m9d8ca256f56ba956)) {
         local4_2_m9d8ca256f56ba956 = this.getMoonBrightness();
         local2_1_m9d8ca256f56ba956 = this.getChunkAt(arg0_m9d8ca256f56ba956).getInhabitedTime();
      }

      return new DifficultyInstance(this.getDifficulty(), this.getDayTime(), local2_1_m9d8ca256f56ba956, local4_2_m9d8ca256f56ba956);
   }

   public abstract FuelValues fuelValues();

   public void createFireworks(
      double arg0_m9b37ad0a1ef9e53e,
      double arg1_m9b37ad0a1ef9e53e,
      double arg2_m9b37ad0a1ef9e53e,
      double arg3_m9b37ad0a1ef9e53e,
      double arg4_m9b37ad0a1ef9e53e,
      double arg5_m9b37ad0a1ef9e53e,
      List<FireworkExplosion> arg6_m9b37ad0a1ef9e53e
   ) {
   }

   @Nullable
   @Override
   public BlockGetter getChunkForCollisions(int arg0_m61fb08328437996d, int arg1_m61fb08328437996d) {
      return this.getChunk(arg0_m61fb08328437996d, arg1_m61fb08328437996d, ChunkStatus.FULL, false);
   }

   public void sendPacketToServer(Packet<?> arg0_mcb1b7daec75432cd) {
      throw new UnsupportedOperationException("Can't send packets to server unless you're on the client.");
   }

   public void playSound(
      @Nullable Player arg0_m15eb0efb1c4277f3,
      Entity arg1_m15eb0efb1c4277f3,
      SoundEvent arg2_m15eb0efb1c4277f3,
      SoundSource arg3_m15eb0efb1c4277f3,
      float arg4_m15eb0efb1c4277f3,
      float arg5_m15eb0efb1c4277f3
   ) {
      this.playSeededSound(
         arg0_m15eb0efb1c4277f3,
         arg1_m15eb0efb1c4277f3,
         BuiltInRegistries.SOUND_EVENT.wrapAsHolder(arg2_m15eb0efb1c4277f3),
         arg3_m15eb0efb1c4277f3,
         arg4_m15eb0efb1c4277f3,
         arg5_m15eb0efb1c4277f3,
         this.threadSafeRandom.nextLong()
      );
   }

   public abstract Scoreboard getScoreboard();

   public void playLocalSound(
      Entity arg0_m30a2434044c0be6b,
      SoundEvent arg1_m30a2434044c0be6b,
      SoundSource arg2_m30a2434044c0be6b,
      float arg3_m30a2434044c0be6b,
      float arg4_m30a2434044c0be6b
   ) {
   }

   public final boolean isDebug() {
      return this.isDebug;
   }

   @Override
   public RegistryAccess registryAccess() {
      return this.registryAccess;
   }

   public boolean setBlockAndUpdate(BlockPos arg0_m68bd45e70458065f, BlockState arg1_m68bd45e70458065f) {
      return this.setBlock(arg0_m68bd45e70458065f, arg1_m68bd45e70458065f, 3);
   }

   public void updateNeighbourForOutputSignal(BlockPos arg0_m225a027e7af2d90d, Block arg1_m225a027e7af2d90d) {
      for (Direction local4_2_m225a027e7af2d90d : Direction.Plane.HORIZONTAL) {
         BlockPos local5_3_m225a027e7af2d90d = arg0_m225a027e7af2d90d.relative(local4_2_m225a027e7af2d90d);
         if (this.hasChunkAt(local5_3_m225a027e7af2d90d)) {
            BlockState local6_4_m225a027e7af2d90d = this.getBlockState(local5_3_m225a027e7af2d90d);
            if (local6_4_m225a027e7af2d90d.is(Blocks.COMPARATOR)) {
               this.neighborChanged(local6_4_m225a027e7af2d90d, local5_3_m225a027e7af2d90d, arg1_m225a027e7af2d90d, null, false);
            } else if (local6_4_m225a027e7af2d90d.isRedstoneConductor(this, local5_3_m225a027e7af2d90d)) {
               local5_3_m225a027e7af2d90d = local5_3_m225a027e7af2d90d.relative(local4_2_m225a027e7af2d90d);
               local6_4_m225a027e7af2d90d = this.getBlockState(local5_3_m225a027e7af2d90d);
               if (local6_4_m225a027e7af2d90d.is(Blocks.COMPARATOR)) {
                  this.neighborChanged(local6_4_m225a027e7af2d90d, local5_3_m225a027e7af2d90d, arg1_m225a027e7af2d90d, null, false);
               }
            }
         }
      }
   }

   public boolean shouldTickBlocksAt(BlockPos arg0_m5cebedd6dc14ca2e) {
      return this.shouldTickBlocksAt(ChunkPos.asLong(arg0_m5cebedd6dc14ca2e));
   }

   public void setSpawnSettings(boolean arg0_m4604065521e67780) {
      this.getChunkSource().setSpawnSettings(arg0_m4604065521e67780);
   }

   public void addAlwaysVisibleParticle(
      ParticleOptions arg0_mc6a54897ed0d9508,
      boolean arg1_mc6a54897ed0d9508,
      double arg2_mc6a54897ed0d9508,
      double arg3_mc6a54897ed0d9508,
      double arg4_mc6a54897ed0d9508,
      double arg5_mc6a54897ed0d9508,
      double arg6_mc6a54897ed0d9508,
      double arg7_mc6a54897ed0d9508
   ) {
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_m16d307d620053cdb) {
      if (this.isOutsideBuildHeight(arg0_m16d307d620053cdb)) {
         return Blocks.VOID_AIR.defaultBlockState();
      }

      LevelChunk local2_2_m16d307d620053cdb = this.getChunk(
         SectionPos.blockToSectionCoord(arg0_m16d307d620053cdb.getX()), SectionPos.blockToSectionCoord(arg0_m16d307d620053cdb.getZ())
      );
      return local2_2_m16d307d620053cdb.getBlockState(arg0_m16d307d620053cdb);
   }

   public BlockPos getSharedSpawnPos() {
      BlockPos local1_1_ma36c8dcfdc9036a4 = this.levelData.getSpawnPos();
      if (!this.getWorldBorder().isWithinBounds(local1_1_ma36c8dcfdc9036a4)) {
         local1_1_ma36c8dcfdc9036a4 = this.getHeightmapPos(
            Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ())
         );
      }

      return local1_1_ma36c8dcfdc9036a4;
   }

   public LevelChunk getChunk(int arg0_mcbeba210e9fbb28a, int arg1_mcbeba210e9fbb28a) {
      return (LevelChunk)this.getChunk(arg0_mcbeba210e9fbb28a, arg1_mcbeba210e9fbb28a, ChunkStatus.FULL);
   }

   public abstract RecipeAccess recipeAccess();

   public void playSound(
      @Nullable Player arg0_mfdaa8d4b6bde0b4f,
      double arg1_mfdaa8d4b6bde0b4f,
      double arg2_mfdaa8d4b6bde0b4f,
      double arg3_mfdaa8d4b6bde0b4f,
      SoundEvent arg4_mfdaa8d4b6bde0b4f,
      SoundSource arg5_mfdaa8d4b6bde0b4f
   ) {
      this.playSound(
         arg0_mfdaa8d4b6bde0b4f,
         arg1_mfdaa8d4b6bde0b4f,
         arg2_mfdaa8d4b6bde0b4f,
         arg3_mfdaa8d4b6bde0b4f,
         arg4_mfdaa8d4b6bde0b4f,
         arg5_mfdaa8d4b6bde0b4f,
         1.0F,
         1.0F
      );
   }

   public void updateSkyBrightness() {
      double local1_1_m96d576dc998ee05c = 1.0 - this.getRainLevel(1.0F) * 5.0F / 16.0;
      double local3_2_m96d576dc998ee05c = 1.0 - this.getThunderLevel(1.0F) * 5.0F / 16.0;
      double local5_3_m96d576dc998ee05c = 0.5 + 2.0 * Mth.clamp(Mth.cos(this.getTimeOfDay(1.0F) * (float) (Math.PI * 2)), -0.25, 0.25);
      this.skyDarken = (int)((1.0 - local5_3_m96d576dc998ee05c * local1_1_m96d576dc998ee05c * local3_2_m96d576dc998ee05c) * 11.0);
   }

   @Override
   public WorldBorder getWorldBorder() {
      return this.worldBorder;
   }

   public enum ExplosionInteraction implements StringRepresentable {
      NONE("none"),
      BLOCK("block"),
      MOB("mob"),
      TNT("tnt"),
      TRIGGER("trigger");

      public static final Codec<Level.ExplosionInteraction> CODEC = StringRepresentable.fromEnum(Level.ExplosionInteraction::values);
      private final String id;

      ExplosionInteraction(String var3) {
         this.id = var3;
      }

      @Override
      public String getSerializedName() {
         return this.id;
      }
   }
}

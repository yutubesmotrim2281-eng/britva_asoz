package net.minecraft.server.level;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportType;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetDefaultSpawnPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.players.SleepStatus;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.CsvOutput;
import net.minecraft.util.Mth;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.entity.EntityPersistentStorage;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelCallback;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventDispatcher;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathTypeCache;
import net.minecraft.world.level.portal.PortalForcer;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapIndex;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.ticks.LevelTicks;
import org.slf4j.Logger;

public class ServerLevel extends Level implements ServerEntityGetter, WorldGenLevel {
   public static final BlockPos END_SPAWN_POINT = new BlockPos(100, 50, 0);
   public static final IntProvider RAIN_DELAY = UniformInt.of(12000, 180000);
   public static final IntProvider RAIN_DURATION = UniformInt.of(12000, 24000);
   private static final IntProvider THUNDER_DELAY = UniformInt.of(12000, 180000);
   public static final IntProvider THUNDER_DURATION = UniformInt.of(3600, 15600);
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int EMPTY_TIME_NO_TICK = 300;
   private static final int MAX_SCHEDULED_TICKS_PER_TICK = 65536;
   final List<ServerPlayer> players = Lists.newArrayList();
   private final ServerChunkCache chunkSource;
   private final MinecraftServer server;
   private final ServerLevelData serverLevelData;
   private int lastSpawnChunkRadius;
   final EntityTickList entityTickList = new EntityTickList();
   private final PersistentEntitySectionManager<Entity> entityManager;
   private final GameEventDispatcher gameEventDispatcher;
   public boolean noSave;
   private final SleepStatus sleepStatus;
   private int emptyTime;
   private final PortalForcer portalForcer;
   private final LevelTicks<Block> blockTicks = new LevelTicks<>(this::isPositionTickingWithEntitiesLoaded);
   private final LevelTicks<Fluid> fluidTicks = new LevelTicks<>(this::isPositionTickingWithEntitiesLoaded);
   private final PathTypeCache pathTypesByPosCache = new PathTypeCache();
   final Set<Mob> navigatingMobs = new ObjectOpenHashSet<>();
   volatile boolean isUpdatingNavigations;
   protected final Raids raids;
   private final ObjectLinkedOpenHashSet<BlockEventData> blockEvents = new ObjectLinkedOpenHashSet<>();
   private final List<BlockEventData> blockEventsToReschedule = new ArrayList<>(64);
   private boolean handlingTick;
   private final List<CustomSpawner> customSpawners;
   @Nullable
   private EndDragonFight dragonFight;
   final Int2ObjectMap<EnderDragonPart> dragonParts = new Int2ObjectOpenHashMap<>();
   private final StructureManager structureManager;
   private final StructureCheck structureCheck;
   private final boolean tickTime;
   private final RandomSequences randomSequences;

   public void tickChunk(LevelChunk arg0_maed62eb7bcb990a1, int arg1_maed62eb7bcb990a1) {
      ChunkPos local3_1_maed62eb7bcb990a1 = arg0_maed62eb7bcb990a1.getPos();
      boolean local4_2_maed62eb7bcb990a1 = this.isRaining();
      int local5_3_maed62eb7bcb990a1 = local3_1_maed62eb7bcb990a1.getMinBlockX();
      int local6_4_maed62eb7bcb990a1 = local3_1_maed62eb7bcb990a1.getMinBlockZ();
      ProfilerFiller local7_5_maed62eb7bcb990a1 = Profiler.get();
      local7_5_maed62eb7bcb990a1.push("thunder");
      if (local4_2_maed62eb7bcb990a1 && this.isThundering() && this.random.nextInt(100000) == 0) {
         BlockPos local8_6_maed62eb7bcb990a1 = this.findLightningTargetAround(
            this.getBlockRandomPos(local5_3_maed62eb7bcb990a1, 0, local6_4_maed62eb7bcb990a1, 15)
         );
         if (this.isRainingAt(local8_6_maed62eb7bcb990a1)) {
            DifficultyInstance local9_7_maed62eb7bcb990a1 = this.getCurrentDifficultyAt(local8_6_maed62eb7bcb990a1);
            boolean local10_10_maed62eb7bcb990a1 = this.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
               && this.random.nextDouble() < local9_7_maed62eb7bcb990a1.getEffectiveDifficulty() * 0.01
               && !this.getBlockState(local8_6_maed62eb7bcb990a1.below()).is(Blocks.LIGHTNING_ROD);
            if (local10_10_maed62eb7bcb990a1) {
               SkeletonHorse local11_11_maed62eb7bcb990a1 = EntityType.SKELETON_HORSE.create(this, EntitySpawnReason.EVENT);
               if (local11_11_maed62eb7bcb990a1 != null) {
                  local11_11_maed62eb7bcb990a1.setTrap(true);
                  local11_11_maed62eb7bcb990a1.setAge(0);
                  local11_11_maed62eb7bcb990a1.setPos(local8_6_maed62eb7bcb990a1.getX(), local8_6_maed62eb7bcb990a1.getY(), local8_6_maed62eb7bcb990a1.getZ());
                  this.addFreshEntity(local11_11_maed62eb7bcb990a1);
               }
            }

            LightningBolt local11_13_maed62eb7bcb990a1 = EntityType.LIGHTNING_BOLT.create(this, EntitySpawnReason.EVENT);
            if (local11_13_maed62eb7bcb990a1 != null) {
               local11_13_maed62eb7bcb990a1.moveTo(Vec3.atBottomCenterOf(local8_6_maed62eb7bcb990a1));
               local11_13_maed62eb7bcb990a1.setVisualOnly(local10_10_maed62eb7bcb990a1);
               this.addFreshEntity(local11_13_maed62eb7bcb990a1);
            }
         }
      }

      local7_5_maed62eb7bcb990a1.popPush("iceandsnow");

      for (int local8_15_maed62eb7bcb990a1 = 0; local8_15_maed62eb7bcb990a1 < arg1_maed62eb7bcb990a1; local8_15_maed62eb7bcb990a1++) {
         if (this.random.nextInt(48) == 0) {
            this.tickPrecipitation(this.getBlockRandomPos(local5_3_maed62eb7bcb990a1, 0, local6_4_maed62eb7bcb990a1, 15));
         }
      }

      local7_5_maed62eb7bcb990a1.popPush("tickBlocks");
      if (arg1_maed62eb7bcb990a1 > 0) {
         LevelChunkSection[] local8_18_maed62eb7bcb990a1 = arg0_maed62eb7bcb990a1.getSections();

         for (int local9_19_maed62eb7bcb990a1 = 0; local9_19_maed62eb7bcb990a1 < local8_18_maed62eb7bcb990a1.length; local9_19_maed62eb7bcb990a1++) {
            LevelChunkSection local10_20_maed62eb7bcb990a1 = local8_18_maed62eb7bcb990a1[local9_19_maed62eb7bcb990a1];
            if (local10_20_maed62eb7bcb990a1.isRandomlyTicking()) {
               int local11_21_maed62eb7bcb990a1 = arg0_maed62eb7bcb990a1.getSectionYFromSectionIndex(local9_19_maed62eb7bcb990a1);
               int local12_22_maed62eb7bcb990a1 = SectionPos.sectionToBlockCoord(local11_21_maed62eb7bcb990a1);

               for (int local13_23_maed62eb7bcb990a1 = 0; local13_23_maed62eb7bcb990a1 < arg1_maed62eb7bcb990a1; local13_23_maed62eb7bcb990a1++) {
                  BlockPos local14_24_maed62eb7bcb990a1 = this.getBlockRandomPos(
                     local5_3_maed62eb7bcb990a1, local12_22_maed62eb7bcb990a1, local6_4_maed62eb7bcb990a1, 15
                  );
                  local7_5_maed62eb7bcb990a1.push("randomTick");
                  BlockState local15_25_maed62eb7bcb990a1 = local10_20_maed62eb7bcb990a1.getBlockState(
                     local14_24_maed62eb7bcb990a1.getX() - local5_3_maed62eb7bcb990a1,
                     local14_24_maed62eb7bcb990a1.getY() - local12_22_maed62eb7bcb990a1,
                     local14_24_maed62eb7bcb990a1.getZ() - local6_4_maed62eb7bcb990a1
                  );
                  if (local15_25_maed62eb7bcb990a1.isRandomlyTicking()) {
                     local15_25_maed62eb7bcb990a1.randomTick(this, local14_24_maed62eb7bcb990a1, this.random);
                  }

                  FluidState local16_27_maed62eb7bcb990a1 = local15_25_maed62eb7bcb990a1.getFluidState();
                  if (local16_27_maed62eb7bcb990a1.isRandomlyTicking()) {
                     local16_27_maed62eb7bcb990a1.randomTick(this, local14_24_maed62eb7bcb990a1, this.random);
                  }

                  local7_5_maed62eb7bcb990a1.pop();
               }
            }
         }
      }

      local7_5_maed62eb7bcb990a1.pop();
   }

   public int sectionsToVillage(SectionPos arg0_mef4d93bd20f4e387) {
      return this.getPoiManager().sectionsToVillage(arg0_mef4d93bd20f4e387);
   }

   private void tickBlock(BlockPos arg0_m623d4486ee9d8995, Block arg1_m623d4486ee9d8995) {
      BlockState local3_1_m623d4486ee9d8995 = this.getBlockState(arg0_m623d4486ee9d8995);
      if (local3_1_m623d4486ee9d8995.is(arg1_m623d4486ee9d8995)) {
         local3_1_m623d4486ee9d8995.tick(this, arg0_m623d4486ee9d8995, this.random);
      }
   }

   @Nullable
   @Deprecated
   public Entity getEntityOrPart(int arg0_m95157606f8dedbad) {
      Entity local2_1_m95157606f8dedbad = this.getEntities().get(arg0_m95157606f8dedbad);
      return local2_1_m95157606f8dedbad != null ? local2_1_m95157606f8dedbad : this.dragonParts.get(arg0_m95157606f8dedbad);
   }

   public void resetEmptyTime() {
      this.emptyTime = 0;
   }

   @Override
   public ServerLevel getLevel() {
      return this;
   }

   public StructureManager structureManager() {
      return this.structureManager;
   }

   @Nullable
   public ServerPlayer getRandomPlayer() {
      List<ServerPlayer> local1_1_mb1a526e53b5c0714 = this.getPlayers(LivingEntity::isAlive);
      return local1_1_mb1a526e53b5c0714.isEmpty() ? null : local1_1_mb1a526e53b5c0714.get(this.random.nextInt(local1_1_mb1a526e53b5c0714.size()));
   }

   public void onReputationEvent(ReputationEventType arg0_mdf02834b0698146a, Entity arg1_mdf02834b0698146a, ReputationEventHandler arg2_mdf02834b0698146a) {
      arg2_mdf02834b0698146a.onReputationEventFrom(arg0_mdf02834b0698146a, arg1_mdf02834b0698146a);
   }

   private boolean isPositionTickingWithEntitiesLoaded(long arg0_m3d459f6d685a91e0) {
      return this.areEntitiesLoaded(arg0_m3d459f6d685a91e0) && this.chunkSource.isPositionTicking(arg0_m3d459f6d685a91e0);
   }

   public DimensionDataStorage getDataStorage() {
      return this.getChunkSource().getDataStorage();
   }

   @Override
   public void broadcastEntityEvent(Entity arg0_ma6dabab58abaa94f, byte arg1_ma6dabab58abaa94f) {
      this.getChunkSource().broadcastAndSend(arg0_ma6dabab58abaa94f, new ClientboundEntityEventPacket(arg0_ma6dabab58abaa94f, arg1_ma6dabab58abaa94f));
   }

   @Nullable
   public Entity getEntity(UUID arg0_mda4b35058562904b) {
      return this.getEntities().get(arg0_mda4b35058562904b);
   }

   public LevelTicks<Block> getBlockTicks() {
      return this.blockTicks;
   }

   public <T extends Entity> void getEntities(
      EntityTypeTest<Entity, T> arg0_m845b090bf58d5608, Predicate<? super T> arg1_m845b090bf58d5608, List<? super T> arg2_m845b090bf58d5608
   ) {
      this.getEntities(arg0_m845b090bf58d5608, arg1_m845b090bf58d5608, arg2_m845b090bf58d5608, Integer.MAX_VALUE);
   }

   @Override
   public boolean noSave() {
      return this.noSave;
   }

   public boolean isNaturalSpawningAllowed(BlockPos arg0_m099019eecd15c578) {
      return this.entityManager.canPositionTick(arg0_m099019eecd15c578);
   }

   public boolean isNaturalSpawningAllowed(ChunkPos arg0_mbfdef9081a4750cf) {
      return this.entityManager.canPositionTick(arg0_mbfdef9081a4750cf);
   }

   @Nullable
   @Override
   public Entity getEntity(int arg0_m75530bf842866f40) {
      return this.getEntities().get(arg0_m75530bf842866f40);
   }

   private void tickPassenger(Entity arg0_mb65874369edd1c15, Entity arg1_mb65874369edd1c15) {
      if (!arg1_mb65874369edd1c15.isRemoved() && arg1_mb65874369edd1c15.getVehicle() == arg0_mb65874369edd1c15) {
         if (arg1_mb65874369edd1c15 instanceof Player || this.entityTickList.contains(arg1_mb65874369edd1c15)) {
            arg1_mb65874369edd1c15.setOldPosAndRot();
            arg1_mb65874369edd1c15.tickCount++;
            ProfilerFiller local3_4_mb65874369edd1c15 = Profiler.get();
            local3_4_mb65874369edd1c15.push(() -> BuiltInRegistries.ENTITY_TYPE.getKey(arg1_mb65874369edd1c15.getType()).toString());
            local3_4_mb65874369edd1c15.incrementCounter("tickPassenger");
            arg1_mb65874369edd1c15.rideTick();
            local3_4_mb65874369edd1c15.pop();

            for (Entity local5_6_mb65874369edd1c15 : arg1_mb65874369edd1c15.getPassengers()) {
               this.tickPassenger(arg1_mb65874369edd1c15, local5_6_mb65874369edd1c15);
            }
         }
      } else {
         arg1_mb65874369edd1c15.stopRiding();
      }
   }

   private void tickFluid(BlockPos arg0_m57fd68716a9788b4, Fluid arg1_m57fd68716a9788b4) {
      BlockState local3_1_m57fd68716a9788b4 = this.getBlockState(arg0_m57fd68716a9788b4);
      FluidState local4_2_m57fd68716a9788b4 = local3_1_m57fd68716a9788b4.getFluidState();
      if (local4_2_m57fd68716a9788b4.is(arg1_m57fd68716a9788b4)) {
         local4_2_m57fd68716a9788b4.tick(this, arg0_m57fd68716a9788b4, local3_1_m57fd68716a9788b4);
      }
   }

   private void addPlayer(ServerPlayer arg0_mebe72be9f5f2c224) {
      Entity local2_1_mebe72be9f5f2c224 = this.getEntities().get(arg0_mebe72be9f5f2c224.getUUID());
      if (local2_1_mebe72be9f5f2c224 != null) {
         LOGGER.warn("Force-added player with duplicate UUID {}", arg0_mebe72be9f5f2c224.getUUID());
         local2_1_mebe72be9f5f2c224.unRide();
         this.removePlayerImmediately((ServerPlayer)local2_1_mebe72be9f5f2c224, Entity.RemovalReason.DISCARDED);
      }

      this.entityManager.addNewEntity(arg0_mebe72be9f5f2c224);
   }

   @Override
   public void broadcastDamageEvent(Entity arg0_m98d8edef6a6cfcbb, DamageSource arg1_m98d8edef6a6cfcbb) {
      this.getChunkSource().broadcastAndSend(arg0_m98d8edef6a6cfcbb, new ClientboundDamageEventPacket(arg0_m98d8edef6a6cfcbb, arg1_m98d8edef6a6cfcbb));
   }

   public RandomSequences getRandomSequences() {
      return this.randomSequences;
   }

   @Nonnull
   @Override
   public MinecraftServer getServer() {
      return this.server;
   }

   @Override
   public void gameEvent(Holder<GameEvent> arg0_maa46b36aed426424, Vec3 arg1_maa46b36aed426424, GameEvent.Context arg2_maa46b36aed426424) {
      this.gameEventDispatcher.post(arg0_maa46b36aed426424, arg1_maa46b36aed426424, arg2_maa46b36aed426424);
   }

   public void addLegacyChunkEntities(Stream<Entity> arg0_mf449d05940484ab1) {
      this.entityManager.addLegacyChunkEntities(arg0_mf449d05940484ab1);
   }

   public int getLogicalHeight() {
      return this.dimensionType().logicalHeight();
   }

   @Override
   public void onBlockStateChange(BlockPos arg0_mdd76a9a2841d2ab1, BlockState arg1_mdd76a9a2841d2ab1, BlockState arg2_mdd76a9a2841d2ab1) {
      Optional<Holder<PoiType>> local4_1_mdd76a9a2841d2ab1 = PoiTypes.forState(arg1_mdd76a9a2841d2ab1);
      Optional<Holder<PoiType>> local5_2_mdd76a9a2841d2ab1 = PoiTypes.forState(arg2_mdd76a9a2841d2ab1);
      if (!Objects.equals(local4_1_mdd76a9a2841d2ab1, local5_2_mdd76a9a2841d2ab1)) {
         BlockPos local6_3_mdd76a9a2841d2ab1 = arg0_mdd76a9a2841d2ab1.immutable();
         local4_1_mdd76a9a2841d2ab1.ifPresent(arg1_m597b165a3a7775a2 -> this.getServer().execute(() -> {
            this.getPoiManager().remove(local6_3_mdd76a9a2841d2ab1);
            DebugPackets.sendPoiRemovedPacket(this, local6_3_mdd76a9a2841d2ab1);
         }));
         local5_2_mdd76a9a2841d2ab1.ifPresent(arg1_mfc2f1587646a0038 -> this.getServer().execute(() -> {
            this.getPoiManager().add(local6_3_mdd76a9a2841d2ab1, (Holder<PoiType>)arg1_mfc2f1587646a0038);
            DebugPackets.sendPoiAddedPacket(this, local6_3_mdd76a9a2841d2ab1);
         }));
      }
   }

   public List<ServerPlayer> getPlayers(Predicate<? super ServerPlayer> arg0_me538af0b02670a67, int arg1_me538af0b02670a67) {
      List<ServerPlayer> local3_1_me538af0b02670a67 = Lists.newArrayList();

      for (ServerPlayer local5_3_me538af0b02670a67 : this.players) {
         if (arg0_me538af0b02670a67.test(local5_3_me538af0b02670a67)) {
            local3_1_me538af0b02670a67.add(local5_3_me538af0b02670a67);
            if (local3_1_me538af0b02670a67.size() >= arg1_me538af0b02670a67) {
               return local3_1_me538af0b02670a67;
            }
         }
      }

      return local3_1_me538af0b02670a67;
   }

   public boolean setChunkForced(int arg0_mf8947d4a2d2637e0, int arg1_mf8947d4a2d2637e0, boolean arg2_mf8947d4a2d2637e0) {
      ForcedChunksSavedData local4_1_mf8947d4a2d2637e0 = this.getDataStorage().computeIfAbsent(ForcedChunksSavedData.factory(), "chunks");
      ChunkPos local5_2_mf8947d4a2d2637e0 = new ChunkPos(arg0_mf8947d4a2d2637e0, arg1_mf8947d4a2d2637e0);
      long local6_3_mf8947d4a2d2637e0 = local5_2_mf8947d4a2d2637e0.toLong();
      boolean local8_4_mf8947d4a2d2637e0;
      if (arg2_mf8947d4a2d2637e0) {
         local8_4_mf8947d4a2d2637e0 = local4_1_mf8947d4a2d2637e0.getChunks().add(local6_3_mf8947d4a2d2637e0);
         if (local8_4_mf8947d4a2d2637e0) {
            this.getChunk(arg0_mf8947d4a2d2637e0, arg1_mf8947d4a2d2637e0);
         }
      } else {
         local8_4_mf8947d4a2d2637e0 = local4_1_mf8947d4a2d2637e0.getChunks().remove(local6_3_mf8947d4a2d2637e0);
      }

      local4_1_mf8947d4a2d2637e0.setDirty(local8_4_mf8947d4a2d2637e0);
      if (local8_4_mf8947d4a2d2637e0) {
         this.getChunkSource().updateChunkForced(local5_2_mf8947d4a2d2637e0, arg2_mf8947d4a2d2637e0);
      }

      return local8_4_mf8947d4a2d2637e0;
   }

   public void addDuringTeleport(Entity arg0_mdac687b551f39476) {
      if (arg0_mdac687b551f39476 instanceof ServerPlayer local2_1_mdac687b551f39476) {
         this.addPlayer(local2_1_mdac687b551f39476);
      } else {
         this.addEntity(arg0_mdac687b551f39476);
      }
   }

   @Override
   public void globalLevelEvent(int arg0_m15c9d2a13cf150f8, BlockPos arg1_m15c9d2a13cf150f8, int arg2_m15c9d2a13cf150f8) {
      if (this.getGameRules().getBoolean(GameRules.RULE_GLOBAL_SOUND_EVENTS)) {
         this.server
            .getPlayerList()
            .getPlayers()
            .forEach(
               arg3_m0d412c4a5f9cb897 -> {
                  Vec3 local5_2_m0d412c4a5f9cb897;
                  if (arg3_m0d412c4a5f9cb897.level() == this) {
                     Vec3 local6_1_m0d412c4a5f9cb897 = Vec3.atCenterOf(arg1_m15c9d2a13cf150f8);
                     if (arg3_m0d412c4a5f9cb897.distanceToSqr(local6_1_m0d412c4a5f9cb897) < Mth.square(32)) {
                        local5_2_m0d412c4a5f9cb897 = local6_1_m0d412c4a5f9cb897;
                     } else {
                        Vec3 local7_4_m0d412c4a5f9cb897 = local6_1_m0d412c4a5f9cb897.subtract(arg3_m0d412c4a5f9cb897.position()).normalize();
                        local5_2_m0d412c4a5f9cb897 = arg3_m0d412c4a5f9cb897.position().add(local7_4_m0d412c4a5f9cb897.scale(32.0));
                     }
                  } else {
                     local5_2_m0d412c4a5f9cb897 = arg3_m0d412c4a5f9cb897.position();
                  }

                  arg3_m0d412c4a5f9cb897.connection
                     .send(
                        new ClientboundLevelEventPacket(arg0_m15c9d2a13cf150f8, BlockPos.containing(local5_2_m0d412c4a5f9cb897), arg2_m15c9d2a13cf150f8, true)
                     );
               }
            );
      } else {
         this.levelEvent(null, arg0_m15c9d2a13cf150f8, arg1_m15c9d2a13cf150f8, arg2_m15c9d2a13cf150f8);
      }
   }

   public void onStructureStartsAvailable(ChunkAccess arg0_md8bd7eb0014d799d) {
      this.server.execute(() -> this.structureCheck.onStructureLoad(arg0_md8bd7eb0014d799d.getPos(), arg0_md8bd7eb0014d799d.getAllStarts()));
   }

   @Nullable
   public EndDragonFight getDragonFight() {
      return this.dragonFight;
   }

   @Override
   public float getShade(Direction arg0_mfd3912e9f8615da3, boolean arg1_mfd3912e9f8615da3) {
      return 1.0F;
   }

   @Override
   public boolean shouldTickBlocksAt(long arg0_m1e4a527bfb3f7108) {
      return this.chunkSource.chunkMap.getDistanceManager().inBlockTickingRange(arg0_m1e4a527bfb3f7108);
   }

   @Override
   public int getSeaLevel() {
      return this.chunkSource.getGenerator().getSeaLevel();
   }

   private void saveLevelData(boolean arg0_m085f38832fd15e47) {
      if (this.dragonFight != null) {
         this.server.getWorldData().setEndDragonFightData(this.dragonFight.saveData());
      }

      DimensionDataStorage local2_2_m085f38832fd15e47 = this.getChunkSource().getDataStorage();
      if (arg0_m085f38832fd15e47) {
         local2_2_m085f38832fd15e47.saveAndJoin();
      } else {
         local2_2_m085f38832fd15e47.scheduleSave();
      }
   }

   public <T extends Entity> List<? extends T> getEntities(EntityTypeTest<Entity, T> arg0_m02145d5349740d0c, Predicate<? super T> arg1_m02145d5349740d0c) {
      List<T> local3_1_m02145d5349740d0c = Lists.newArrayList();
      this.getEntities(arg0_m02145d5349740d0c, arg1_m02145d5349740d0c, local3_1_m02145d5349740d0c);
      return local3_1_m02145d5349740d0c;
   }

   public void addRespawnedPlayer(ServerPlayer arg0_me8d8a52e388ff3e4) {
      this.addPlayer(arg0_me8d8a52e388ff3e4);
   }

   public void unload(LevelChunk arg0_m7bec933269e5ef1b) {
      arg0_m7bec933269e5ef1b.clearAllBlockEntities();
      arg0_m7bec933269e5ef1b.unregisterTickContainerFromLevel(this);
   }

   public ServerChunkCache getChunkSource() {
      return this.chunkSource;
   }

   @Override
   public boolean mayInteract(Player arg0_m41b7d77f2ec8fe8f, BlockPos arg1_m41b7d77f2ec8fe8f) {
      return !this.server.isUnderSpawnProtection(this, arg1_m41b7d77f2ec8fe8f, arg0_m41b7d77f2ec8fe8f)
         && this.getWorldBorder().isWithinBounds(arg1_m41b7d77f2ec8fe8f);
   }

   @VisibleForTesting
   public void clearBlockEvents(BoundingBox arg0_mc6d5f109e60ec6df) {
      this.blockEvents.removeIf(arg1_m978afd9ba8e6caea -> arg0_mc6d5f109e60ec6df.isInside(arg1_m978afd9ba8e6caea.pos()));
   }

   @VisibleForTesting
   public void tickPrecipitation(BlockPos arg0_m00ff0ad8858d0215) {
      BlockPos local2_1_m00ff0ad8858d0215 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, arg0_m00ff0ad8858d0215);
      BlockPos local3_2_m00ff0ad8858d0215 = local2_1_m00ff0ad8858d0215.below();
      Biome local4_3_m00ff0ad8858d0215 = this.getBiome(local2_1_m00ff0ad8858d0215).value();
      if (local4_3_m00ff0ad8858d0215.shouldFreeze(this, local3_2_m00ff0ad8858d0215)) {
         this.setBlockAndUpdate(local3_2_m00ff0ad8858d0215, Blocks.ICE.defaultBlockState());
      }

      if (this.isRaining()) {
         int local5_5_m00ff0ad8858d0215 = this.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT);
         if (local5_5_m00ff0ad8858d0215 > 0 && local4_3_m00ff0ad8858d0215.shouldSnow(this, local2_1_m00ff0ad8858d0215)) {
            BlockState local6_6_m00ff0ad8858d0215 = this.getBlockState(local2_1_m00ff0ad8858d0215);
            if (local6_6_m00ff0ad8858d0215.is(Blocks.SNOW)) {
               int local7_7_m00ff0ad8858d0215 = local6_6_m00ff0ad8858d0215.getValue(SnowLayerBlock.LAYERS);
               if (local7_7_m00ff0ad8858d0215 < Math.min(local5_5_m00ff0ad8858d0215, 8)) {
                  BlockState local8_8_m00ff0ad8858d0215 = local6_6_m00ff0ad8858d0215.setValue(SnowLayerBlock.LAYERS, local7_7_m00ff0ad8858d0215 + 1);
                  Block.pushEntitiesUp(local6_6_m00ff0ad8858d0215, local8_8_m00ff0ad8858d0215, this, local2_1_m00ff0ad8858d0215);
                  this.setBlockAndUpdate(local2_1_m00ff0ad8858d0215, local8_8_m00ff0ad8858d0215);
               }
            } else {
               this.setBlockAndUpdate(local2_1_m00ff0ad8858d0215, Blocks.SNOW.defaultBlockState());
            }
         }

         Biome.Precipitation local6_12_m00ff0ad8858d0215 = local4_3_m00ff0ad8858d0215.getPrecipitationAt(local3_2_m00ff0ad8858d0215, this.getSeaLevel());
         if (local6_12_m00ff0ad8858d0215 != Biome.Precipitation.NONE) {
            BlockState local7_13_m00ff0ad8858d0215 = this.getBlockState(local3_2_m00ff0ad8858d0215);
            local7_13_m00ff0ad8858d0215.getBlock()
               .handlePrecipitation(local7_13_m00ff0ad8858d0215, this, local3_2_m00ff0ad8858d0215, local6_12_m00ff0ad8858d0215);
         }
      }
   }

   public boolean areEntitiesLoaded(long arg0_m37ccc8efb548f38e) {
      return this.entityManager.areEntitiesLoaded(arg0_m37ccc8efb548f38e);
   }

   @Override
   public void neighborChanged(BlockPos arg0_meb00c78ebf34c2c5, Block arg1_meb00c78ebf34c2c5, @Nullable Orientation arg2_meb00c78ebf34c2c5) {
      this.neighborUpdater.neighborChanged(arg0_meb00c78ebf34c2c5, arg1_meb00c78ebf34c2c5, arg2_meb00c78ebf34c2c5);
   }

   @Override
   public void updateNeighborsAt(BlockPos arg0_m99e24d1650431806, Block arg1_m99e24d1650431806) {
      this.updateNeighborsAt(arg0_m99e24d1650431806, arg1_m99e24d1650431806, ExperimentalRedstoneUtils.initialOrientation(this, null, null));
   }

   public LevelTicks<Fluid> getFluidTicks() {
      return this.fluidTicks;
   }

   public StructureTemplateManager getStructureManager() {
      return this.server.getStructureManager();
   }

   @Override
   public FeatureFlagSet enabledFeatures() {
      return this.server.getWorldData().enabledFeatures();
   }

   @Override
   public void sendBlockUpdated(
      BlockPos arg0_mef3bedb700f89cb0, BlockState arg1_mef3bedb700f89cb0, BlockState arg2_mef3bedb700f89cb0, int arg3_mef3bedb700f89cb0
   ) {
      if (this.isUpdatingNavigations) {
         String local5_1_mef3bedb700f89cb0 = "recursive call to sendBlockUpdated";
         Util.logAndPauseIfInIde("recursive call to sendBlockUpdated", new IllegalStateException("recursive call to sendBlockUpdated"));
      }

      this.getChunkSource().blockChanged(arg0_mef3bedb700f89cb0);
      this.pathTypesByPosCache.invalidate(arg0_mef3bedb700f89cb0);
      VoxelShape local5_3_mef3bedb700f89cb0 = arg1_mef3bedb700f89cb0.getCollisionShape(this, arg0_mef3bedb700f89cb0);
      VoxelShape local6_4_mef3bedb700f89cb0 = arg2_mef3bedb700f89cb0.getCollisionShape(this, arg0_mef3bedb700f89cb0);
      if (Shapes.joinIsNotEmpty(local5_3_mef3bedb700f89cb0, local6_4_mef3bedb700f89cb0, BooleanOp.NOT_SAME)) {
         List<PathNavigation> local7_5_mef3bedb700f89cb0 = new ObjectArrayList<>();

         for (Mob local9_7_mef3bedb700f89cb0 : this.navigatingMobs) {
            PathNavigation local10_8_mef3bedb700f89cb0 = local9_7_mef3bedb700f89cb0.getNavigation();
            if (local10_8_mef3bedb700f89cb0.shouldRecomputePath(arg0_mef3bedb700f89cb0)) {
               local7_5_mef3bedb700f89cb0.add(local10_8_mef3bedb700f89cb0);
            }
         }

         try {
            this.isUpdatingNavigations = true;

            for (PathNavigation local9_12_mef3bedb700f89cb0 : local7_5_mef3bedb700f89cb0) {
               local9_12_mef3bedb700f89cb0.recomputePath();
            }
         } finally {
            this.isUpdatingNavigations = false;
         }
      }
   }

   public Raids getRaids() {
      return this.raids;
   }

   public <T extends ParticleOptions> boolean sendParticles(
      ServerPlayer arg0_m27ef2c8851186984,
      T arg1_m27ef2c8851186984,
      boolean arg2_m27ef2c8851186984,
      boolean arg3_m27ef2c8851186984,
      double arg4_m27ef2c8851186984,
      double arg5_m27ef2c8851186984,
      double arg6_m27ef2c8851186984,
      int arg7_m27ef2c8851186984,
      double arg8_m27ef2c8851186984,
      double arg9_m27ef2c8851186984,
      double arg10_m27ef2c8851186984,
      double arg11_m27ef2c8851186984
   ) {
      Packet<?> local20_1_m27ef2c8851186984 = new ClientboundLevelParticlesPacket(
         arg1_m27ef2c8851186984,
         arg2_m27ef2c8851186984,
         arg3_m27ef2c8851186984,
         arg4_m27ef2c8851186984,
         arg5_m27ef2c8851186984,
         arg6_m27ef2c8851186984,
         (float)arg8_m27ef2c8851186984,
         (float)arg9_m27ef2c8851186984,
         (float)arg10_m27ef2c8851186984,
         (float)arg11_m27ef2c8851186984,
         arg7_m27ef2c8851186984
      );
      return this.sendParticles(
         arg0_m27ef2c8851186984, arg2_m27ef2c8851186984, arg4_m27ef2c8851186984, arg5_m27ef2c8851186984, arg6_m27ef2c8851186984, local20_1_m27ef2c8851186984
      );
   }

   private boolean sendParticles(
      ServerPlayer arg0_ma3507f6b6313d17e,
      boolean arg1_ma3507f6b6313d17e,
      double arg2_ma3507f6b6313d17e,
      double arg3_ma3507f6b6313d17e,
      double arg4_ma3507f6b6313d17e,
      Packet<?> arg5_ma3507f6b6313d17e
   ) {
      if (arg0_ma3507f6b6313d17e.level() != this) {
         return false;
      } else {
         BlockPos local10_2_ma3507f6b6313d17e = arg0_ma3507f6b6313d17e.blockPosition();
         if (local10_2_ma3507f6b6313d17e.closerToCenterThan(
            new Vec3(arg2_ma3507f6b6313d17e, arg3_ma3507f6b6313d17e, arg4_ma3507f6b6313d17e), arg1_ma3507f6b6313d17e ? 512.0 : 32.0
         )) {
            arg0_ma3507f6b6313d17e.connection.send(arg5_ma3507f6b6313d17e);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean tryAddFreshEntityWithPassengers(Entity arg0_mfb6151c37875b10a) {
      if (arg0_mfb6151c37875b10a.getSelfAndPassengers().map(Entity::getUUID).anyMatch(this.entityManager::isLoaded)) {
         return false;
      }

      this.addFreshEntityWithPassengers(arg0_mfb6151c37875b10a);
      return true;
   }

   public boolean isVillage(BlockPos arg0_m9cab24779769b71c) {
      return this.isCloseToVillage(arg0_m9cab24779769b71c, 1);
   }

   @Nullable
   public Raid getRaidAt(BlockPos arg0_m0ba5e2da6b637d56) {
      return this.raids.getNearbyRaid(arg0_m0ba5e2da6b637d56, 9216);
   }

   public void setDayTime(long arg0_m1a1a917f6ea2365f) {
      this.serverLevelData.setDayTime(arg0_m1a1a917f6ea2365f);
   }

   public void tickCustomSpawners(boolean arg0_m6ed3c1af4aa3b391, boolean arg1_m6ed3c1af4aa3b391) {
      for (CustomSpawner local4_2_m6ed3c1af4aa3b391 : this.customSpawners) {
         local4_2_m6ed3c1af4aa3b391.tick(this, arg0_m6ed3c1af4aa3b391, arg1_m6ed3c1af4aa3b391);
      }
   }

   public boolean isVillage(SectionPos arg0_mddaa18af65a07a79) {
      return this.isVillage(arg0_mddaa18af65a07a79.center());
   }

   @Nullable
   public BlockPos findNearestMapStructure(
      TagKey<Structure> arg0_m56cea042e20c740d, BlockPos arg1_m56cea042e20c740d, int arg2_m56cea042e20c740d, boolean arg3_m56cea042e20c740d
   ) {
      if (!this.server.getWorldData().worldGenOptions().generateStructures()) {
         return null;
      }

      Optional<HolderSet.Named<Structure>> local5_2_m56cea042e20c740d = this.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(arg0_m56cea042e20c740d);
      if (local5_2_m56cea042e20c740d.isEmpty()) {
         return null;
      }

      Pair<BlockPos, Holder<Structure>> local6_4_m56cea042e20c740d = this.getChunkSource()
         .getGenerator()
         .findNearestMapStructure(this, local5_2_m56cea042e20c740d.get(), arg1_m56cea042e20c740d, arg2_m56cea042e20c740d, arg3_m56cea042e20c740d);
      return local6_4_m56cea042e20c740d != null ? local6_4_m56cea042e20c740d.getFirst() : null;
   }

   private void runBlockEvents() {
      this.blockEventsToReschedule.clear();

      while (!this.blockEvents.isEmpty()) {
         BlockEventData local1_2_mcd8f0393329d822a = this.blockEvents.removeFirst();
         if (this.shouldTickBlocksAt(local1_2_mcd8f0393329d822a.pos())) {
            if (this.doBlockEvent(local1_2_mcd8f0393329d822a)) {
               this.server
                  .getPlayerList()
                  .broadcast(
                     null,
                     local1_2_mcd8f0393329d822a.pos().getX(),
                     local1_2_mcd8f0393329d822a.pos().getY(),
                     local1_2_mcd8f0393329d822a.pos().getZ(),
                     64.0,
                     this.dimension(),
                     new ClientboundBlockEventPacket(
                        local1_2_mcd8f0393329d822a.pos(),
                        local1_2_mcd8f0393329d822a.block(),
                        local1_2_mcd8f0393329d822a.paramA(),
                        local1_2_mcd8f0393329d822a.paramB()
                     )
                  );
            }
         } else {
            this.blockEventsToReschedule.add(local1_2_mcd8f0393329d822a);
         }
      }

      this.blockEvents.addAll(this.blockEventsToReschedule);
   }

   public boolean isCloseToVillage(BlockPos arg0_m031f21a8863400ab, int arg1_m031f21a8863400ab) {
      return arg1_m031f21a8863400ab > 6 ? false : this.sectionsToVillage(SectionPos.of(arg0_m031f21a8863400ab)) <= arg1_m031f21a8863400ab;
   }

   @Override
   public TickRateManager tickRateManager() {
      return this.server.tickRateManager();
   }

   public PortalForcer getPortalForcer() {
      return this.portalForcer;
   }

   @Override
   public void playSeededSound(
      @Nullable Player arg0_meb7ccb108116f64f,
      Entity arg1_meb7ccb108116f64f,
      Holder<SoundEvent> arg2_meb7ccb108116f64f,
      SoundSource arg3_meb7ccb108116f64f,
      float arg4_meb7ccb108116f64f,
      float arg5_meb7ccb108116f64f,
      long arg6_meb7ccb108116f64f
   ) {
      this.server
         .getPlayerList()
         .broadcast(
            arg0_meb7ccb108116f64f,
            arg1_meb7ccb108116f64f.getX(),
            arg1_meb7ccb108116f64f.getY(),
            arg1_meb7ccb108116f64f.getZ(),
            arg2_meb7ccb108116f64f.value().getRange(arg4_meb7ccb108116f64f),
            this.dimension(),
            new ClientboundSoundEntityPacket(
               arg2_meb7ccb108116f64f, arg3_meb7ccb108116f64f, arg1_meb7ccb108116f64f, arg4_meb7ccb108116f64f, arg5_meb7ccb108116f64f, arg6_meb7ccb108116f64f
            )
         );
   }

   public void setDefaultSpawnPos(BlockPos arg0_m4e275f0adee62df9, float arg1_m4e275f0adee62df9) {
      BlockPos local3_1_m4e275f0adee62df9 = this.levelData.getSpawnPos();
      float local4_2_m4e275f0adee62df9 = this.levelData.getSpawnAngle();
      if (!local3_1_m4e275f0adee62df9.equals(arg0_m4e275f0adee62df9) || local4_2_m4e275f0adee62df9 != arg1_m4e275f0adee62df9) {
         this.levelData.setSpawn(arg0_m4e275f0adee62df9, arg1_m4e275f0adee62df9);
         this.getServer().getPlayerList().broadcastAll(new ClientboundSetDefaultSpawnPositionPacket(arg0_m4e275f0adee62df9, arg1_m4e275f0adee62df9));
      }

      if (this.lastSpawnChunkRadius > 1) {
         this.getChunkSource().removeRegionTicket(TicketType.START, new ChunkPos(local3_1_m4e275f0adee62df9), this.lastSpawnChunkRadius, Unit.INSTANCE);
      }

      int local5_6_m4e275f0adee62df9 = this.getGameRules().getInt(GameRules.RULE_SPAWN_CHUNK_RADIUS) + 1;
      if (local5_6_m4e275f0adee62df9 > 1) {
         this.getChunkSource().addRegionTicket(TicketType.START, new ChunkPos(arg0_m4e275f0adee62df9), local5_6_m4e275f0adee62df9, Unit.INSTANCE);
      }

      this.lastSpawnChunkRadius = local5_6_m4e275f0adee62df9;
   }

   private void advanceWeatherCycle() {
      boolean local1_1_me64d0f4dbf804643 = this.isRaining();
      if (this.dimensionType().hasSkyLight()) {
         if (this.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
            int local2_2_me64d0f4dbf804643 = this.serverLevelData.getClearWeatherTime();
            int local3_3_me64d0f4dbf804643 = this.serverLevelData.getThunderTime();
            int local4_4_me64d0f4dbf804643 = this.serverLevelData.getRainTime();
            boolean local5_5_me64d0f4dbf804643 = this.levelData.isThundering();
            boolean local6_6_me64d0f4dbf804643 = this.levelData.isRaining();
            if (local2_2_me64d0f4dbf804643 > 0) {
               local2_2_me64d0f4dbf804643--;
               local3_3_me64d0f4dbf804643 = local5_5_me64d0f4dbf804643 ? 0 : 1;
               local4_4_me64d0f4dbf804643 = local6_6_me64d0f4dbf804643 ? 0 : 1;
               local5_5_me64d0f4dbf804643 = false;
               local6_6_me64d0f4dbf804643 = false;
            } else {
               if (local3_3_me64d0f4dbf804643 > 0) {
                  if (--local3_3_me64d0f4dbf804643 == 0) {
                     local5_5_me64d0f4dbf804643 = !local5_5_me64d0f4dbf804643;
                  }
               } else if (local5_5_me64d0f4dbf804643) {
                  local3_3_me64d0f4dbf804643 = THUNDER_DURATION.sample(this.random);
               } else {
                  local3_3_me64d0f4dbf804643 = THUNDER_DELAY.sample(this.random);
               }

               if (local4_4_me64d0f4dbf804643 > 0) {
                  if (--local4_4_me64d0f4dbf804643 == 0) {
                     local6_6_me64d0f4dbf804643 = !local6_6_me64d0f4dbf804643;
                  }
               } else if (local6_6_me64d0f4dbf804643) {
                  local4_4_me64d0f4dbf804643 = RAIN_DURATION.sample(this.random);
               } else {
                  local4_4_me64d0f4dbf804643 = RAIN_DELAY.sample(this.random);
               }
            }

            this.serverLevelData.setThunderTime(local3_3_me64d0f4dbf804643);
            this.serverLevelData.setRainTime(local4_4_me64d0f4dbf804643);
            this.serverLevelData.setClearWeatherTime(local2_2_me64d0f4dbf804643);
            this.serverLevelData.setThundering(local5_5_me64d0f4dbf804643);
            this.serverLevelData.setRaining(local6_6_me64d0f4dbf804643);
         }

         this.oThunderLevel = this.thunderLevel;
         if (this.levelData.isThundering()) {
            this.thunderLevel += 0.01F;
         } else {
            this.thunderLevel -= 0.01F;
         }

         this.thunderLevel = Mth.clamp(this.thunderLevel, 0.0F, 1.0F);
         this.oRainLevel = this.rainLevel;
         if (this.levelData.isRaining()) {
            this.rainLevel += 0.01F;
         } else {
            this.rainLevel -= 0.01F;
         }

         this.rainLevel = Mth.clamp(this.rainLevel, 0.0F, 1.0F);
      }

      if (this.oRainLevel != this.rainLevel) {
         this.server
            .getPlayerList()
            .broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel), this.dimension());
      }

      if (this.oThunderLevel != this.thunderLevel) {
         this.server
            .getPlayerList()
            .broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel), this.dimension());
      }

      if (local1_1_me64d0f4dbf804643 != this.isRaining()) {
         if (local1_1_me64d0f4dbf804643) {
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0F));
         } else {
            this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
         }

         this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.rainLevel));
         this.server.getPlayerList().broadcastAll(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, this.thunderLevel));
      }
   }

   @Override
   public void updateNeighborsAtExceptFromFacing(
      BlockPos arg0_mb0d7472a180ef937, Block arg1_mb0d7472a180ef937, Direction arg2_mb0d7472a180ef937, @Nullable Orientation arg3_mb0d7472a180ef937
   ) {
      this.neighborUpdater.updateNeighborsAtExceptFromFacing(arg0_mb0d7472a180ef937, arg1_mb0d7472a180ef937, arg2_mb0d7472a180ef937, arg3_mb0d7472a180ef937);
   }

   protected void tickTime() {
      if (this.tickTime) {
         long local1_1_ma99d1aaa38feec15 = this.levelData.getGameTime() + 1L;
         this.serverLevelData.setGameTime(local1_1_ma99d1aaa38feec15);
         Profiler.get().push("scheduledFunctions");
         this.serverLevelData.getScheduledEvents().tick(this.server, local1_1_ma99d1aaa38feec15);
         Profiler.get().pop();
         if (this.serverLevelData.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            this.setDayTime(this.levelData.getDayTime() + 1L);
         }
      }
   }

   public RandomSource getRandomSequence(ResourceLocation arg0_ma036de2763279f9f) {
      return this.randomSequences.get(arg0_ma036de2763279f9f);
   }

   public boolean isRaided(BlockPos arg0_m0922361baa637d37) {
      return this.getRaidAt(arg0_m0922361baa637d37) != null;
   }

   @Override
   public void destroyBlockProgress(int arg0_m49337b4719913aef, BlockPos arg1_m49337b4719913aef, int arg2_m49337b4719913aef) {
      for (ServerPlayer local5_2_m49337b4719913aef : this.server.getPlayerList().getPlayers()) {
         if (local5_2_m49337b4719913aef != null && local5_2_m49337b4719913aef.level() == this && local5_2_m49337b4719913aef.getId() != arg0_m49337b4719913aef) {
            double local6_3_m49337b4719913aef = arg1_m49337b4719913aef.getX() - local5_2_m49337b4719913aef.getX();
            double local8_4_m49337b4719913aef = arg1_m49337b4719913aef.getY() - local5_2_m49337b4719913aef.getY();
            double local10_5_m49337b4719913aef = arg1_m49337b4719913aef.getZ() - local5_2_m49337b4719913aef.getZ();
            if (local6_3_m49337b4719913aef * local6_3_m49337b4719913aef
                  + local8_4_m49337b4719913aef * local8_4_m49337b4719913aef
                  + local10_5_m49337b4719913aef * local10_5_m49337b4719913aef
               < 1024.0) {
               local5_2_m49337b4719913aef.connection
                  .send(new ClientboundBlockDestructionPacket(arg0_m49337b4719913aef, arg1_m49337b4719913aef, arg2_m49337b4719913aef));
            }
         }
      }
   }

   public boolean isFlat() {
      return this.server.getWorldData().isFlatWorld();
   }

   @Override
   public String gatherChunkSourceStats() {
      return "Chunks[S] W: " + this.chunkSource.gatherStats() + " E: " + this.entityManager.gatherStats();
   }

   public void tick(BooleanSupplier arg0_m178e96c12443b1f1) {
      ProfilerFiller local2_1_m178e96c12443b1f1 = Profiler.get();
      this.handlingTick = true;
      TickRateManager local3_2_m178e96c12443b1f1 = this.tickRateManager();
      boolean local4_3_m178e96c12443b1f1 = local3_2_m178e96c12443b1f1.runsNormally();
      if (local4_3_m178e96c12443b1f1) {
         local2_1_m178e96c12443b1f1.push("world border");
         this.getWorldBorder().tick();
         local2_1_m178e96c12443b1f1.popPush("weather");
         this.advanceWeatherCycle();
         local2_1_m178e96c12443b1f1.pop();
      }

      int local5_5_m178e96c12443b1f1 = this.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
      if (this.sleepStatus.areEnoughSleeping(local5_5_m178e96c12443b1f1) && this.sleepStatus.areEnoughDeepSleeping(local5_5_m178e96c12443b1f1, this.players)) {
         if (this.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
            long local6_6_m178e96c12443b1f1 = this.levelData.getDayTime() + 24000L;
            this.setDayTime(local6_6_m178e96c12443b1f1 - local6_6_m178e96c12443b1f1 % 24000L);
         }

         this.wakeUpAllPlayers();
         if (this.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE) && this.isRaining()) {
            this.resetWeatherCycle();
         }
      }

      this.updateSkyBrightness();
      if (local4_3_m178e96c12443b1f1) {
         this.tickTime();
      }

      local2_1_m178e96c12443b1f1.push("tickPending");
      if (!this.isDebug() && local4_3_m178e96c12443b1f1) {
         long local6_10_m178e96c12443b1f1 = this.getGameTime();
         local2_1_m178e96c12443b1f1.push("blockTicks");
         this.blockTicks.tick(local6_10_m178e96c12443b1f1, 65536, this::tickBlock);
         local2_1_m178e96c12443b1f1.popPush("fluidTicks");
         this.fluidTicks.tick(local6_10_m178e96c12443b1f1, 65536, this::tickFluid);
         local2_1_m178e96c12443b1f1.pop();
      }

      local2_1_m178e96c12443b1f1.popPush("raid");
      if (local4_3_m178e96c12443b1f1) {
         this.raids.tick();
      }

      local2_1_m178e96c12443b1f1.popPush("chunkSource");
      this.getChunkSource().tick(arg0_m178e96c12443b1f1, true);
      local2_1_m178e96c12443b1f1.popPush("blockEvents");
      if (local4_3_m178e96c12443b1f1) {
         this.runBlockEvents();
      }

      this.handlingTick = false;
      local2_1_m178e96c12443b1f1.pop();
      boolean local6_17_m178e96c12443b1f1 = !this.players.isEmpty() || !this.getForcedChunks().isEmpty();
      if (local6_17_m178e96c12443b1f1) {
         this.resetEmptyTime();
      }

      if (local6_17_m178e96c12443b1f1 || this.emptyTime++ < 300) {
         local2_1_m178e96c12443b1f1.push("entities");
         if (this.dragonFight != null && local4_3_m178e96c12443b1f1) {
            local2_1_m178e96c12443b1f1.push("dragonFight");
            this.dragonFight.tick();
            local2_1_m178e96c12443b1f1.pop();
         }

         this.entityTickList
            .forEach(
               arg2_mde032d50f987f23a -> {
                  if (!arg2_mde032d50f987f23a.isRemoved() && !local3_2_m178e96c12443b1f1.isEntityFrozen(arg2_mde032d50f987f23a)) {
                     local2_1_m178e96c12443b1f1.push("checkDespawn");
                     arg2_mde032d50f987f23a.checkDespawn();
                     local2_1_m178e96c12443b1f1.pop();
                     if (arg2_mde032d50f987f23a instanceof ServerPlayer
                        || this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(arg2_mde032d50f987f23a.chunkPosition().toLong())) {
                        Entity local4_2_mde032d50f987f23a = arg2_mde032d50f987f23a.getVehicle();
                        if (local4_2_mde032d50f987f23a != null) {
                           if (!local4_2_mde032d50f987f23a.isRemoved() && local4_2_mde032d50f987f23a.hasPassenger(arg2_mde032d50f987f23a)) {
                              return;
                           }

                           arg2_mde032d50f987f23a.stopRiding();
                        }

                        local2_1_m178e96c12443b1f1.push("tick");
                        this.guardEntityTick(this::tickNonPassenger, arg2_mde032d50f987f23a);
                        local2_1_m178e96c12443b1f1.pop();
                     }
                  }
               }
            );
         local2_1_m178e96c12443b1f1.pop();
         this.tickBlockEntities();
      }

      local2_1_m178e96c12443b1f1.push("entityManagement");
      this.entityManager.tick();
      local2_1_m178e96c12443b1f1.pop();
   }

   @Override
   public FuelValues fuelValues() {
      return this.server.fuelValues();
   }

   @Override
   public void blockEvent(BlockPos arg0_mfeef175ac918c0ce, Block arg1_mfeef175ac918c0ce, int arg2_mfeef175ac918c0ce, int arg3_mfeef175ac918c0ce) {
      this.blockEvents.add(new BlockEventData(arg0_mfeef175ac918c0ce, arg1_mfeef175ac918c0ce, arg2_mfeef175ac918c0ce, arg3_mfeef175ac918c0ce));
   }

   @Override
   public void setMapData(MapId arg0_m8e2e5fbbaaefe3d7, MapItemSavedData arg1_m8e2e5fbbaaefe3d7) {
      this.getServer().overworld().getDataStorage().set(arg0_m8e2e5fbbaaefe3d7.key(), arg1_m8e2e5fbbaaefe3d7);
   }

   public RecipeManager recipeAccess() {
      return this.server.getRecipeManager();
   }

   private static void dumpEntities(Writer arg0_mc582627590dd82cc, Iterable<Entity> arg1_mc582627590dd82cc) throws IOException {
      CsvOutput local2_1_mc582627590dd82cc = CsvOutput.builder()
         .addColumn("x")
         .addColumn("y")
         .addColumn("z")
         .addColumn("uuid")
         .addColumn("type")
         .addColumn("alive")
         .addColumn("display_name")
         .addColumn("custom_name")
         .build(arg0_mc582627590dd82cc);

      for (Entity local4_3_mc582627590dd82cc : arg1_mc582627590dd82cc) {
         Component local5_4_mc582627590dd82cc = local4_3_mc582627590dd82cc.getCustomName();
         Component local6_5_mc582627590dd82cc = local4_3_mc582627590dd82cc.getDisplayName();
         local2_1_mc582627590dd82cc.writeRow(
            local4_3_mc582627590dd82cc.getX(),
            local4_3_mc582627590dd82cc.getY(),
            local4_3_mc582627590dd82cc.getZ(),
            local4_3_mc582627590dd82cc.getUUID(),
            BuiltInRegistries.ENTITY_TYPE.getKey(local4_3_mc582627590dd82cc.getType()),
            local4_3_mc582627590dd82cc.isAlive(),
            local6_5_mc582627590dd82cc.getString(),
            local5_4_mc582627590dd82cc != null ? local5_4_mc582627590dd82cc.getString() : null
         );
      }
   }

   public boolean isPositionEntityTicking(BlockPos arg0_m1ee6bf2e1838d7de) {
      return this.entityManager.canPositionTick(arg0_m1ee6bf2e1838d7de)
         && this.chunkSource.chunkMap.getDistanceManager().inEntityTickingRange(ChunkPos.asLong(arg0_m1ee6bf2e1838d7de));
   }

   @Override
   public void close() throws IOException {
      super.close();
      this.entityManager.close();
   }

   private Explosion.BlockInteraction getDestroyType(GameRules.Key<GameRules.BooleanValue> arg0_m404ff0e827e26591) {
      return this.getGameRules().getBoolean(arg0_m404ff0e827e26591) ? Explosion.BlockInteraction.DESTROY_WITH_DECAY : Explosion.BlockInteraction.DESTROY;
   }

   @Override
   public String toString() {
      return "ServerLevel[" + this.serverLevelData.getLevelName() + "]";
   }

   protected BlockPos findLightningTargetAround(BlockPos arg0_mf512bf345c75be02) {
      BlockPos local2_1_mf512bf345c75be02 = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, arg0_mf512bf345c75be02);
      Optional<BlockPos> local3_2_mf512bf345c75be02 = this.findLightningRod(local2_1_mf512bf345c75be02);
      if (local3_2_mf512bf345c75be02.isPresent()) {
         return local3_2_mf512bf345c75be02.get();
      }

      AABB local4_4_mf512bf345c75be02 = AABB.encapsulatingFullBlocks(local2_1_mf512bf345c75be02, local2_1_mf512bf345c75be02.atY(this.getMaxY() + 1))
         .inflate(3.0);
      List<LivingEntity> local5_5_mf512bf345c75be02 = this.getEntitiesOfClass(
         LivingEntity.class,
         local4_4_mf512bf345c75be02,
         arg0_mbee46550dbbe41af -> arg0_mbee46550dbbe41af != null && arg0_mbee46550dbbe41af.isAlive() && this.canSeeSky(arg0_mbee46550dbbe41af.blockPosition())
      );
      if (!local5_5_mf512bf345c75be02.isEmpty()) {
         return local5_5_mf512bf345c75be02.get(this.random.nextInt(local5_5_mf512bf345c75be02.size())).blockPosition();
      }

      if (local2_1_mf512bf345c75be02.getY() == this.getMinY() - 1) {
         local2_1_mf512bf345c75be02 = local2_1_mf512bf345c75be02.above(2);
      }

      return local2_1_mf512bf345c75be02;
   }

   public LongSet getForcedChunks() {
      ForcedChunksSavedData local1_1_m7767e1ad97240b46 = this.getDataStorage().get(ForcedChunksSavedData.factory(), "chunks");
      return local1_1_m7767e1ad97240b46 != null ? LongSets.unmodifiable(local1_1_m7767e1ad97240b46.getChunks()) : LongSets.EMPTY_SET;
   }

   private boolean addEntity(Entity arg0_m0823449d17b02fbf) {
      if (arg0_m0823449d17b02fbf.isRemoved()) {
         LOGGER.warn("Tried to add entity {} but it was marked as removed already", EntityType.getKey(arg0_m0823449d17b02fbf.getType()));
         return false;
      } else {
         return this.entityManager.addNewEntity(arg0_m0823449d17b02fbf);
      }
   }

   public void setWeatherParameters(int arg0_m23d09c7b6cae2143, int arg1_m23d09c7b6cae2143, boolean arg2_m23d09c7b6cae2143, boolean arg3_m23d09c7b6cae2143) {
      this.serverLevelData.setClearWeatherTime(arg0_m23d09c7b6cae2143);
      this.serverLevelData.setRainTime(arg1_m23d09c7b6cae2143);
      this.serverLevelData.setThunderTime(arg1_m23d09c7b6cae2143);
      this.serverLevelData.setRaining(arg2_m23d09c7b6cae2143);
      this.serverLevelData.setThundering(arg3_m23d09c7b6cae2143);
   }

   public <T extends Entity> void getEntities(
      EntityTypeTest<Entity, T> arg0_mcef63e7193eda798,
      Predicate<? super T> arg1_mcef63e7193eda798,
      List<? super T> arg2_mcef63e7193eda798,
      int arg3_mcef63e7193eda798
   ) {
      this.getEntities().get(arg0_mcef63e7193eda798, arg3_m68823beac537ef59 -> {
         if (arg1_mcef63e7193eda798.test(arg3_m68823beac537ef59)) {
            arg2_mcef63e7193eda798.add(arg3_m68823beac537ef59);
            if (arg2_mcef63e7193eda798.size() >= arg3_mcef63e7193eda798) {
               return AbortableIterationConsumer.Continuation.ABORT;
            }
         }

         return AbortableIterationConsumer.Continuation.CONTINUE;
      });
   }

   public PoiManager getPoiManager() {
      return this.getChunkSource().getPoiManager();
   }

   public boolean addWithUUID(Entity arg0_m1fe9c76cda12599c) {
      return this.addEntity(arg0_m1fe9c76cda12599c);
   }

   public <T extends ParticleOptions> int sendParticles(
      T arg0_m3fc86a5895e9fbaa,
      boolean arg1_m3fc86a5895e9fbaa,
      boolean arg2_m3fc86a5895e9fbaa,
      double arg3_m3fc86a5895e9fbaa,
      double arg4_m3fc86a5895e9fbaa,
      double arg5_m3fc86a5895e9fbaa,
      int arg6_m3fc86a5895e9fbaa,
      double arg7_m3fc86a5895e9fbaa,
      double arg8_m3fc86a5895e9fbaa,
      double arg9_m3fc86a5895e9fbaa,
      double arg10_m3fc86a5895e9fbaa
   ) {
      ClientboundLevelParticlesPacket local19_1_m3fc86a5895e9fbaa = new ClientboundLevelParticlesPacket(
         arg0_m3fc86a5895e9fbaa,
         arg1_m3fc86a5895e9fbaa,
         arg2_m3fc86a5895e9fbaa,
         arg3_m3fc86a5895e9fbaa,
         arg4_m3fc86a5895e9fbaa,
         arg5_m3fc86a5895e9fbaa,
         (float)arg7_m3fc86a5895e9fbaa,
         (float)arg8_m3fc86a5895e9fbaa,
         (float)arg9_m3fc86a5895e9fbaa,
         (float)arg10_m3fc86a5895e9fbaa,
         arg6_m3fc86a5895e9fbaa
      );
      int local20_2_m3fc86a5895e9fbaa = 0;

      for (int local21_3_m3fc86a5895e9fbaa = 0; local21_3_m3fc86a5895e9fbaa < this.players.size(); local21_3_m3fc86a5895e9fbaa++) {
         ServerPlayer local22_4_m3fc86a5895e9fbaa = this.players.get(local21_3_m3fc86a5895e9fbaa);
         if (this.sendParticles(
            local22_4_m3fc86a5895e9fbaa,
            arg1_m3fc86a5895e9fbaa,
            arg3_m3fc86a5895e9fbaa,
            arg4_m3fc86a5895e9fbaa,
            arg5_m3fc86a5895e9fbaa,
            local19_1_m3fc86a5895e9fbaa
         )) {
            local20_2_m3fc86a5895e9fbaa++;
         }
      }

      return local20_2_m3fc86a5895e9fbaa;
   }

   @Override
   public Holder<Biome> getUncachedNoiseBiome(int arg0_m52a04b49506c7bd9, int arg1_m52a04b49506c7bd9, int arg2_m52a04b49506c7bd9) {
      return this.getChunkSource()
         .getGenerator()
         .getBiomeSource()
         .getNoiseBiome(arg0_m52a04b49506c7bd9, arg1_m52a04b49506c7bd9, arg2_m52a04b49506c7bd9, this.getChunkSource().randomState().sampler());
   }

   public void saveDebugReport(Path arg0_mb758926ec1a8fd91) throws IOException {
      ChunkMap local2_1_mb758926ec1a8fd91 = this.getChunkSource().chunkMap;

      try (Writer local3_2_mb758926ec1a8fd91 = Files.newBufferedWriter(arg0_mb758926ec1a8fd91.resolve("stats.txt"))) {
         local3_2_mb758926ec1a8fd91.write(
            String.format(Locale.ROOT, "spawning_chunks: %d\n", local2_1_mb758926ec1a8fd91.getDistanceManager().getNaturalSpawnChunkCount())
         );
         NaturalSpawner.SpawnState local4_3_mb758926ec1a8fd91 = this.getChunkSource().getLastSpawnState();
         if (local4_3_mb758926ec1a8fd91 != null) {
            for (Entry<MobCategory> local6_5_mb758926ec1a8fd91 : local4_3_mb758926ec1a8fd91.getMobCategoryCounts().object2IntEntrySet()) {
               local3_2_mb758926ec1a8fd91.write(
                  String.format(Locale.ROOT, "spawn_count.%s: %d\n", local6_5_mb758926ec1a8fd91.getKey().getName(), local6_5_mb758926ec1a8fd91.getIntValue())
               );
            }
         }

         local3_2_mb758926ec1a8fd91.write(String.format(Locale.ROOT, "entities: %s\n", this.entityManager.gatherStats()));
         local3_2_mb758926ec1a8fd91.write(String.format(Locale.ROOT, "block_entity_tickers: %d\n", this.blockEntityTickers.size()));
         local3_2_mb758926ec1a8fd91.write(String.format(Locale.ROOT, "block_ticks: %d\n", this.getBlockTicks().count()));
         local3_2_mb758926ec1a8fd91.write(String.format(Locale.ROOT, "fluid_ticks: %d\n", this.getFluidTicks().count()));
         local3_2_mb758926ec1a8fd91.write("distance_manager: " + local2_1_mb758926ec1a8fd91.getDistanceManager().getDebugStatus() + "\n");
         local3_2_mb758926ec1a8fd91.write(String.format(Locale.ROOT, "pending_tasks: %d\n", this.getChunkSource().getPendingTasksCount()));
      }

      CrashReport local3_15_mb758926ec1a8fd91 = new CrashReport("Level dump", new Exception("dummy"));
      this.fillReportDetails(local3_15_mb758926ec1a8fd91);

      try (Writer local4_16_mb758926ec1a8fd91 = Files.newBufferedWriter(arg0_mb758926ec1a8fd91.resolve("example_crash.txt"))) {
         local4_16_mb758926ec1a8fd91.write(local3_15_mb758926ec1a8fd91.getFriendlyReport(ReportType.TEST));
      }

      Path local4_24_mb758926ec1a8fd91 = arg0_mb758926ec1a8fd91.resolve("chunks.csv");

      try (Writer local5_25_mb758926ec1a8fd91 = Files.newBufferedWriter(local4_24_mb758926ec1a8fd91)) {
         local2_1_mb758926ec1a8fd91.dumpChunks(local5_25_mb758926ec1a8fd91);
      }

      Path local5_33_mb758926ec1a8fd91 = arg0_mb758926ec1a8fd91.resolve("entity_chunks.csv");

      try (Writer local6_34_mb758926ec1a8fd91 = Files.newBufferedWriter(local5_33_mb758926ec1a8fd91)) {
         this.entityManager.dumpSections(local6_34_mb758926ec1a8fd91);
      }

      Path local6_42_mb758926ec1a8fd91 = arg0_mb758926ec1a8fd91.resolve("entities.csv");

      try (Writer local7_43_mb758926ec1a8fd91 = Files.newBufferedWriter(local6_42_mb758926ec1a8fd91)) {
         dumpEntities(local7_43_mb758926ec1a8fd91, this.getEntities().getAll());
      }

      Path local7_51_mb758926ec1a8fd91 = arg0_mb758926ec1a8fd91.resolve("block_entities.csv");

      try (Writer local8_52_mb758926ec1a8fd91 = Files.newBufferedWriter(local7_51_mb758926ec1a8fd91)) {
         this.dumpBlockEntityTickers(local8_52_mb758926ec1a8fd91);
      }
   }

   public ServerLevel(
      MinecraftServer arg0_m9e8b8b57b556ffca,
      Executor arg1_m9e8b8b57b556ffca,
      LevelStorageSource.LevelStorageAccess arg2_m9e8b8b57b556ffca,
      ServerLevelData arg3_m9e8b8b57b556ffca,
      ResourceKey<Level> arg4_m9e8b8b57b556ffca,
      LevelStem arg5_m9e8b8b57b556ffca,
      ChunkProgressListener arg6_m9e8b8b57b556ffca,
      boolean arg7_m9e8b8b57b556ffca,
      long arg8_m9e8b8b57b556ffca,
      List<CustomSpawner> arg9_m9e8b8b57b556ffca,
      boolean arg10_m9e8b8b57b556ffca,
      @Nullable RandomSequences arg11_m9e8b8b57b556ffca
   ) {
      super(
         arg3_m9e8b8b57b556ffca,
         arg4_m9e8b8b57b556ffca,
         arg0_m9e8b8b57b556ffca.registryAccess(),
         arg5_m9e8b8b57b556ffca.type(),
         false,
         arg7_m9e8b8b57b556ffca,
         arg8_m9e8b8b57b556ffca,
         arg0_m9e8b8b57b556ffca.getMaxChainedNeighborUpdates()
      );
      this.tickTime = arg10_m9e8b8b57b556ffca;
      this.server = arg0_m9e8b8b57b556ffca;
      this.customSpawners = arg9_m9e8b8b57b556ffca;
      this.serverLevelData = arg3_m9e8b8b57b556ffca;
      ChunkGenerator local14_1_m9e8b8b57b556ffca = arg5_m9e8b8b57b556ffca.generator();
      boolean local15_2_m9e8b8b57b556ffca = arg0_m9e8b8b57b556ffca.forceSynchronousWrites();
      DataFixer local16_3_m9e8b8b57b556ffca = arg0_m9e8b8b57b556ffca.getFixerUpper();
      EntityPersistentStorage<Entity> local17_4_m9e8b8b57b556ffca = new EntityStorage(
         new SimpleRegionStorage(
            new RegionStorageInfo(arg2_m9e8b8b57b556ffca.getLevelId(), arg4_m9e8b8b57b556ffca, "entities"),
            arg2_m9e8b8b57b556ffca.getDimensionPath(arg4_m9e8b8b57b556ffca).resolve("entities"),
            local16_3_m9e8b8b57b556ffca,
            local15_2_m9e8b8b57b556ffca,
            DataFixTypes.ENTITY_CHUNK
         ),
         this,
         arg0_m9e8b8b57b556ffca
      );
      this.entityManager = new PersistentEntitySectionManager<>(Entity.class, new ServerLevel.EntityCallbacks(), local17_4_m9e8b8b57b556ffca);
      this.chunkSource = new ServerChunkCache(
         this,
         arg2_m9e8b8b57b556ffca,
         local16_3_m9e8b8b57b556ffca,
         arg0_m9e8b8b57b556ffca.getStructureManager(),
         arg1_m9e8b8b57b556ffca,
         local14_1_m9e8b8b57b556ffca,
         arg0_m9e8b8b57b556ffca.getPlayerList().getViewDistance(),
         arg0_m9e8b8b57b556ffca.getPlayerList().getSimulationDistance(),
         local15_2_m9e8b8b57b556ffca,
         arg6_m9e8b8b57b556ffca,
         this.entityManager::updateChunkStatus,
         () -> arg0_m9e8b8b57b556ffca.overworld().getDataStorage()
      );
      this.chunkSource.getGeneratorState().ensureStructuresGenerated();
      this.portalForcer = new PortalForcer(this);
      this.updateSkyBrightness();
      this.prepareWeather();
      this.getWorldBorder().setAbsoluteMaxSize(arg0_m9e8b8b57b556ffca.getAbsoluteMaxWorldSize());
      this.raids = this.getDataStorage().computeIfAbsent(Raids.factory(this), Raids.getFileId(this.dimensionTypeRegistration()));
      if (!arg0_m9e8b8b57b556ffca.isSingleplayer()) {
         arg3_m9e8b8b57b556ffca.setGameType(arg0_m9e8b8b57b556ffca.getDefaultGameType());
      }

      long local18_6_m9e8b8b57b556ffca = arg0_m9e8b8b57b556ffca.getWorldData().worldGenOptions().seed();
      this.structureCheck = new StructureCheck(
         this.chunkSource.chunkScanner(),
         this.registryAccess(),
         arg0_m9e8b8b57b556ffca.getStructureManager(),
         arg4_m9e8b8b57b556ffca,
         local14_1_m9e8b8b57b556ffca,
         this.chunkSource.randomState(),
         this,
         local14_1_m9e8b8b57b556ffca.getBiomeSource(),
         local18_6_m9e8b8b57b556ffca,
         local16_3_m9e8b8b57b556ffca
      );
      this.structureManager = new StructureManager(this, arg0_m9e8b8b57b556ffca.getWorldData().worldGenOptions(), this.structureCheck);
      if (this.dimension() == Level.END && this.dimensionTypeRegistration().is(BuiltinDimensionTypes.END)) {
         this.dragonFight = new EndDragonFight(this, local18_6_m9e8b8b57b556ffca, arg0_m9e8b8b57b556ffca.getWorldData().endDragonFightData());
      } else {
         this.dragonFight = null;
      }

      this.sleepStatus = new SleepStatus();
      this.gameEventDispatcher = new GameEventDispatcher(this);
      this.randomSequences = Objects.requireNonNullElseGet(
         arg11_m9e8b8b57b556ffca, () -> this.getDataStorage().computeIfAbsent(RandomSequences.factory(local18_6_m9e8b8b57b556ffca), "random_sequences")
      );
   }

   public void addWorldGenChunkEntities(Stream<Entity> arg0_m08135592f1e0464c) {
      this.entityManager.addWorldGenChunkEntities(arg0_m08135592f1e0464c);
   }

   @Override
   public CrashReportCategory fillReportDetails(CrashReport arg0_mcdee7df7dc6e0edb) {
      CrashReportCategory local2_1_mcdee7df7dc6e0edb = super.fillReportDetails(arg0_mcdee7df7dc6e0edb);
      local2_1_mcdee7df7dc6e0edb.setDetail("Loaded entity count", () -> String.valueOf(this.entityManager.count()));
      return local2_1_mcdee7df7dc6e0edb;
   }

   public GameRules getGameRules() {
      return this.serverLevelData.getGameRules();
   }

   private void dumpBlockEntityTickers(Writer arg0_md05fe915c46fdf2e) throws IOException {
      CsvOutput local2_1_md05fe915c46fdf2e = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("type").build(arg0_md05fe915c46fdf2e);

      for (TickingBlockEntity local4_3_md05fe915c46fdf2e : this.blockEntityTickers) {
         BlockPos local5_4_md05fe915c46fdf2e = local4_3_md05fe915c46fdf2e.getPos();
         local2_1_md05fe915c46fdf2e.writeRow(
            local5_4_md05fe915c46fdf2e.getX(), local5_4_md05fe915c46fdf2e.getY(), local5_4_md05fe915c46fdf2e.getZ(), local4_3_md05fe915c46fdf2e.getType()
         );
      }
   }

   @VisibleForTesting
   public void resetWeatherCycle() {
      this.serverLevelData.setRainTime(0);
      this.serverLevelData.setRaining(false);
      this.serverLevelData.setThunderTime(0);
      this.serverLevelData.setThundering(false);
   }

   @Override
   public void neighborChanged(
      BlockState arg0_meff6c39d83147237,
      BlockPos arg1_meff6c39d83147237,
      Block arg2_meff6c39d83147237,
      @Nullable Orientation arg3_meff6c39d83147237,
      boolean arg4_meff6c39d83147237
   ) {
      this.neighborUpdater
         .neighborChanged(arg0_meff6c39d83147237, arg1_meff6c39d83147237, arg2_meff6c39d83147237, arg3_meff6c39d83147237, arg4_meff6c39d83147237);
   }

   public ServerScoreboard getScoreboard() {
      return this.server.getScoreboard();
   }

   @Override
   public void blockUpdated(BlockPos arg0_m7d88b04b0338d9ef, Block arg1_m7d88b04b0338d9ef) {
      if (!this.isDebug()) {
         this.updateNeighborsAt(arg0_m7d88b04b0338d9ef, arg1_m7d88b04b0338d9ef);
      }
   }

   @Override
   public List<ServerPlayer> players() {
      return this.players;
   }

   @Override
   public PotionBrewing potionBrewing() {
      return this.server.potionBrewing();
   }

   public List<ServerPlayer> getPlayers(Predicate<? super ServerPlayer> arg0_m2e9624fd503a8f97) {
      return this.getPlayers(arg0_m2e9624fd503a8f97, Integer.MAX_VALUE);
   }

   @Nullable
   public Pair<BlockPos, Holder<Biome>> findClosestBiome3d(
      Predicate<Holder<Biome>> arg0_mf69fc65a1e8d75b3,
      BlockPos arg1_mf69fc65a1e8d75b3,
      int arg2_mf69fc65a1e8d75b3,
      int arg3_mf69fc65a1e8d75b3,
      int arg4_mf69fc65a1e8d75b3
   ) {
      return this.getChunkSource()
         .getGenerator()
         .getBiomeSource()
         .findClosestBiome3d(
            arg1_mf69fc65a1e8d75b3,
            arg2_mf69fc65a1e8d75b3,
            arg3_mf69fc65a1e8d75b3,
            arg4_mf69fc65a1e8d75b3,
            arg0_mf69fc65a1e8d75b3,
            this.getChunkSource().randomState().sampler(),
            this
         );
   }

   @Override
   public void levelEvent(@Nullable Player arg0_m640a3e1400a72bb1, int arg1_m640a3e1400a72bb1, BlockPos arg2_m640a3e1400a72bb1, int arg3_m640a3e1400a72bb1) {
      this.server
         .getPlayerList()
         .broadcast(
            arg0_m640a3e1400a72bb1,
            arg2_m640a3e1400a72bb1.getX(),
            arg2_m640a3e1400a72bb1.getY(),
            arg2_m640a3e1400a72bb1.getZ(),
            64.0,
            this.dimension(),
            new ClientboundLevelEventPacket(arg1_m640a3e1400a72bb1, arg2_m640a3e1400a72bb1, arg3_m640a3e1400a72bb1, false)
         );
   }

   public PathTypeCache getPathTypeCache() {
      return this.pathTypesByPosCache;
   }

   public List<? extends EnderDragon> getDragons() {
      return this.getEntities(EntityType.ENDER_DRAGON, LivingEntity::isAlive);
   }

   public void updateSleepingPlayerList() {
      if (!this.players.isEmpty() && this.sleepStatus.update(this.players)) {
         this.announceSleepStatus();
      }
   }

   private boolean doBlockEvent(BlockEventData arg0_m9910a610d1a77238) {
      BlockState local2_1_m9910a610d1a77238 = this.getBlockState(arg0_m9910a610d1a77238.pos());
      return local2_1_m9910a610d1a77238.is(arg0_m9910a610d1a77238.block())
         ? local2_1_m9910a610d1a77238.triggerEvent(this, arg0_m9910a610d1a77238.pos(), arg0_m9910a610d1a77238.paramA(), arg0_m9910a610d1a77238.paramB())
         : false;
   }

   @Override
   public void updateNeighborsAt(BlockPos arg0_m35ab937b5844fe7a, Block arg1_m35ab937b5844fe7a, @Nullable Orientation arg2_m35ab937b5844fe7a) {
      this.neighborUpdater.updateNeighborsAtExceptFromFacing(arg0_m35ab937b5844fe7a, arg1_m35ab937b5844fe7a, null, arg2_m35ab937b5844fe7a);
   }

   @Override
   public void playSeededSound(
      @Nullable Player arg0_me4cdd0d1d7f042ba,
      double arg1_me4cdd0d1d7f042ba,
      double arg2_me4cdd0d1d7f042ba,
      double arg3_me4cdd0d1d7f042ba,
      Holder<SoundEvent> arg4_me4cdd0d1d7f042ba,
      SoundSource arg5_me4cdd0d1d7f042ba,
      float arg6_me4cdd0d1d7f042ba,
      float arg7_me4cdd0d1d7f042ba,
      long arg8_me4cdd0d1d7f042ba
   ) {
      this.server
         .getPlayerList()
         .broadcast(
            arg0_me4cdd0d1d7f042ba,
            arg1_me4cdd0d1d7f042ba,
            arg2_me4cdd0d1d7f042ba,
            arg3_me4cdd0d1d7f042ba,
            arg4_me4cdd0d1d7f042ba.value().getRange(arg6_me4cdd0d1d7f042ba),
            this.dimension(),
            new ClientboundSoundPacket(
               arg4_me4cdd0d1d7f042ba,
               arg5_me4cdd0d1d7f042ba,
               arg1_me4cdd0d1d7f042ba,
               arg2_me4cdd0d1d7f042ba,
               arg3_me4cdd0d1d7f042ba,
               arg6_me4cdd0d1d7f042ba,
               arg7_me4cdd0d1d7f042ba,
               arg8_me4cdd0d1d7f042ba
            )
         );
   }

   public Iterable<Entity> getAllEntities() {
      return this.getEntities().getAll();
   }

   public void addNewPlayer(ServerPlayer arg0_mee9e68e72f7cff9d) {
      this.addPlayer(arg0_mee9e68e72f7cff9d);
   }

   @VisibleForTesting
   public String getWatchdogStats() {
      return String.format(
         Locale.ROOT,
         "players: %s, entities: %s [%s], block_entities: %d [%s], block_ticks: %d, fluid_ticks: %d, chunk_source: %s",
         this.players.size(),
         this.entityManager.gatherStats(),
         getTypeCount(
            this.entityManager.getEntityGetter().getAll(),
            arg0_m7d8bfddff3ac5002 -> BuiltInRegistries.ENTITY_TYPE.getKey(arg0_m7d8bfddff3ac5002.getType()).toString()
         ),
         this.blockEntityTickers.size(),
         getTypeCount(this.blockEntityTickers, TickingBlockEntity::getType),
         this.getBlockTicks().count(),
         this.getFluidTicks().count(),
         this.gatherChunkSourceStats()
      );
   }

   @Nullable
   @Override
   public MapItemSavedData getMapData(MapId arg0_m0544b9c90f3a99d9) {
      return this.getServer().overworld().getDataStorage().get(MapItemSavedData.factory(), arg0_m0544b9c90f3a99d9.key());
   }

   public void removePlayerImmediately(ServerPlayer arg0_m365cd6b1edb392c9, Entity.RemovalReason arg1_m365cd6b1edb392c9) {
      arg0_m365cd6b1edb392c9.remove(arg1_m365cd6b1edb392c9);
   }

   public <T extends ParticleOptions> int sendParticles(
      T arg0_m5982494a8c999cbb,
      double arg1_m5982494a8c999cbb,
      double arg2_m5982494a8c999cbb,
      double arg3_m5982494a8c999cbb,
      int arg4_m5982494a8c999cbb,
      double arg5_m5982494a8c999cbb,
      double arg6_m5982494a8c999cbb,
      double arg7_m5982494a8c999cbb,
      double arg8_m5982494a8c999cbb
   ) {
      return this.sendParticles(
         arg0_m5982494a8c999cbb,
         false,
         false,
         arg1_m5982494a8c999cbb,
         arg2_m5982494a8c999cbb,
         arg3_m5982494a8c999cbb,
         arg4_m5982494a8c999cbb,
         arg5_m5982494a8c999cbb,
         arg6_m5982494a8c999cbb,
         arg7_m5982494a8c999cbb,
         arg8_m5982494a8c999cbb
      );
   }

   @Override
   public boolean addFreshEntity(Entity arg0_mb4fabb47ad4dd4ae) {
      return this.addEntity(arg0_mb4fabb47ad4dd4ae);
   }

   public boolean canSleepThroughNights() {
      return this.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE) <= 100;
   }

   public void tickNonPassenger(Entity arg0_m357a28393d6cf38c) {
      arg0_m357a28393d6cf38c.setOldPosAndRot();
      ProfilerFiller local2_1_m357a28393d6cf38c = Profiler.get();
      arg0_m357a28393d6cf38c.tickCount++;
      local2_1_m357a28393d6cf38c.push(() -> BuiltInRegistries.ENTITY_TYPE.getKey(arg0_m357a28393d6cf38c.getType()).toString());
      local2_1_m357a28393d6cf38c.incrementCounter("tickNonPassenger");
      arg0_m357a28393d6cf38c.tick();
      local2_1_m357a28393d6cf38c.pop();

      for (Entity local4_3_m357a28393d6cf38c : arg0_m357a28393d6cf38c.getPassengers()) {
         this.tickPassenger(arg0_m357a28393d6cf38c, local4_3_m357a28393d6cf38c);
      }
   }

   private void wakeUpAllPlayers() {
      this.sleepStatus.removeAllSleepers();
      this.players
         .stream()
         .filter(LivingEntity::isSleeping)
         .collect(Collectors.toList())
         .forEach(arg0_mf6fe793d745f15a2 -> arg0_mf6fe793d745f15a2.stopSleepInBed(false, false));
   }

   @Override
   public Collection<EnderDragonPart> dragonParts() {
      return this.dragonParts.values();
   }

   private Optional<BlockPos> findLightningRod(BlockPos arg0_m6d391278c37e3c8c) {
      Optional<BlockPos> local2_1_m6d391278c37e3c8c = this.getPoiManager()
         .findClosest(
            arg0_m555f4b2b62f2c37c -> arg0_m555f4b2b62f2c37c.is(PoiTypes.LIGHTNING_ROD),
            arg0_mdb8e5104b35fa49b -> arg0_mdb8e5104b35fa49b.getY()
               == this.getHeight(Heightmap.Types.WORLD_SURFACE, arg0_mdb8e5104b35fa49b.getX(), arg0_mdb8e5104b35fa49b.getZ()) - 1,
            arg0_m6d391278c37e3c8c,
            128,
            PoiManager.Occupancy.ANY
         );
      return local2_1_m6d391278c37e3c8c.map(arg0_mf93ff85f356a092d -> arg0_mf93ff85f356a092d.above(1));
   }

   private void announceSleepStatus() {
      if (this.canSleepThroughNights() && (!this.getServer().isSingleplayer() || this.getServer().isPublished())) {
         int local1_2_mabe259263d8f5679 = this.getGameRules().getInt(GameRules.RULE_PLAYERS_SLEEPING_PERCENTAGE);
         Component local2_3_mabe259263d8f5679;
         if (this.sleepStatus.areEnoughSleeping(local1_2_mabe259263d8f5679)) {
            local2_3_mabe259263d8f5679 = Component.translatable("sleep.skipping_night");
         } else {
            local2_3_mabe259263d8f5679 = Component.translatable(
               "sleep.players_sleeping", this.sleepStatus.amountSleeping(), this.sleepStatus.sleepersNeeded(local1_2_mabe259263d8f5679)
            );
         }

         for (ServerPlayer local4_7_mabe259263d8f5679 : this.players) {
            local4_7_mabe259263d8f5679.displayClientMessage(local2_3_mabe259263d8f5679, true);
         }
      }
   }

   public void startTickingChunk(LevelChunk arg0_mdd003421711dc708) {
      arg0_mdd003421711dc708.unpackTicks(this.getLevelData().getGameTime());
   }

   public boolean isHandlingTick() {
      return this.handlingTick;
   }

   @Deprecated
   @VisibleForTesting
   public void setDragonFight(@Nullable EndDragonFight arg0_m2603d3c304270a50) {
      this.dragonFight = arg0_m2603d3c304270a50;
   }

   @Override
   public void explode(
      @Nullable Entity arg0_mbe1cccb7216cc21a,
      @Nullable DamageSource arg1_mbe1cccb7216cc21a,
      @Nullable ExplosionDamageCalculator arg2_mbe1cccb7216cc21a,
      double arg3_mbe1cccb7216cc21a,
      double arg4_mbe1cccb7216cc21a,
      double arg5_mbe1cccb7216cc21a,
      float arg6_mbe1cccb7216cc21a,
      boolean arg7_mbe1cccb7216cc21a,
      Level.ExplosionInteraction arg8_mbe1cccb7216cc21a,
      ParticleOptions arg9_mbe1cccb7216cc21a,
      ParticleOptions arg10_mbe1cccb7216cc21a,
      Holder<SoundEvent> arg11_mbe1cccb7216cc21a
   ) {
      Explosion.BlockInteraction local16_9_mbe1cccb7216cc21a = switch (arg8_mbe1cccb7216cc21a) {
         case NONE -> Explosion.BlockInteraction.KEEP;
         case BLOCK -> this.getDestroyType(GameRules.RULE_BLOCK_EXPLOSION_DROP_DECAY);
         case MOB -> this.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
            ? this.getDestroyType(GameRules.RULE_MOB_EXPLOSION_DROP_DECAY)
            : Explosion.BlockInteraction.KEEP;
         case TNT -> this.getDestroyType(GameRules.RULE_TNT_EXPLOSION_DROP_DECAY);
         case TRIGGER -> Explosion.BlockInteraction.TRIGGER_BLOCK;
      };
      Vec3 local17_10_mbe1cccb7216cc21a = new Vec3(arg3_mbe1cccb7216cc21a, arg4_mbe1cccb7216cc21a, arg5_mbe1cccb7216cc21a);
      ServerExplosion local18_11_mbe1cccb7216cc21a = new ServerExplosion(
         this,
         arg0_mbe1cccb7216cc21a,
         arg1_mbe1cccb7216cc21a,
         arg2_mbe1cccb7216cc21a,
         local17_10_mbe1cccb7216cc21a,
         arg6_mbe1cccb7216cc21a,
         arg7_mbe1cccb7216cc21a,
         local16_9_mbe1cccb7216cc21a
      );
      local18_11_mbe1cccb7216cc21a.explode();
      ParticleOptions local19_14_mbe1cccb7216cc21a = local18_11_mbe1cccb7216cc21a.isSmall() ? arg9_mbe1cccb7216cc21a : arg10_mbe1cccb7216cc21a;

      for (ServerPlayer local21_16_mbe1cccb7216cc21a : this.players) {
         if (local21_16_mbe1cccb7216cc21a.distanceToSqr(local17_10_mbe1cccb7216cc21a) < 4096.0) {
            Optional<Vec3> local22_17_mbe1cccb7216cc21a = Optional.ofNullable(local18_11_mbe1cccb7216cc21a.getHitPlayers().get(local21_16_mbe1cccb7216cc21a));
            local21_16_mbe1cccb7216cc21a.connection
               .send(
                  new ClientboundExplodePacket(
                     local17_10_mbe1cccb7216cc21a, local22_17_mbe1cccb7216cc21a, local19_14_mbe1cccb7216cc21a, arg11_mbe1cccb7216cc21a
                  )
               );
         }
      }
   }

   @Override
   public MapId getFreeMapId() {
      return this.getServer().overworld().getDataStorage().computeIfAbsent(MapIndex.factory(), "idcounts").getFreeAuxValueForMap();
   }

   private static <T> String getTypeCount(Iterable<T> arg0_m9b25aece787fb3ee, Function<T, String> arg1_m9b25aece787fb3ee) {
      try {
         Object2IntOpenHashMap<String> local2_1_m9b25aece787fb3ee = new Object2IntOpenHashMap<>();

         for (T local4_3_m9b25aece787fb3ee : arg0_m9b25aece787fb3ee) {
            String local5_4_m9b25aece787fb3ee = arg1_m9b25aece787fb3ee.apply(local4_3_m9b25aece787fb3ee);
            local2_1_m9b25aece787fb3ee.addTo(local5_4_m9b25aece787fb3ee, 1);
         }

         return local2_1_m9b25aece787fb3ee.object2IntEntrySet()
            .stream()
            .sorted(Comparator.<Entry<String>, Integer>comparing(Entry::getIntValue).reversed())
            .limit(5L)
            .map(arg0_md3b20f408e46dec9 -> arg0_md3b20f408e46dec9.getKey() + ":" + arg0_md3b20f408e46dec9.getIntValue())
            .collect(Collectors.joining(","));
      } catch (Exception local2_9_m9b25aece787fb3ee) {
         return "";
      }
   }

   public void save(@Nullable ProgressListener arg0_mdb9de5bf6adb630d, boolean arg1_mdb9de5bf6adb630d, boolean arg2_mdb9de5bf6adb630d) {
      ServerChunkCache local4_1_mdb9de5bf6adb630d = this.getChunkSource();
      if (!arg2_mdb9de5bf6adb630d) {
         if (arg0_mdb9de5bf6adb630d != null) {
            arg0_mdb9de5bf6adb630d.progressStartNoAbort(Component.translatable("menu.savingLevel"));
         }

         this.saveLevelData(arg1_mdb9de5bf6adb630d);
         if (arg0_mdb9de5bf6adb630d != null) {
            arg0_mdb9de5bf6adb630d.progressStage(Component.translatable("menu.savingChunks"));
         }

         local4_1_mdb9de5bf6adb630d.save(arg1_mdb9de5bf6adb630d);
         if (arg1_mdb9de5bf6adb630d) {
            this.entityManager.saveAll();
         } else {
            this.entityManager.autoSave();
         }
      }
   }

   @Override
   public long getSeed() {
      return this.server.getWorldData().worldGenOptions().seed();
   }

   @Override
   protected LevelEntityGetter<Entity> getEntities() {
      return this.entityManager.getEntityGetter();
   }

   final class EntityCallbacks implements LevelCallback<Entity> {
      public void onTrackingEnd(Entity var1) {
         ServerLevel.this.getChunkSource().removeEntity(var1);
         if (var1 instanceof ServerPlayer var2) {
            ServerLevel.this.players.remove(var2);
            ServerLevel.this.updateSleepingPlayerList();
         }

         if (var1 instanceof Mob var7) {
            if (ServerLevel.this.isUpdatingNavigations) {
               String var3 = "onTrackingStart called during navigation iteration";
               Util.logAndPauseIfInIde(
                  "onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration")
               );
            }

            ServerLevel.this.navigatingMobs.remove(var7);
         }

         if (var1 instanceof EnderDragon var8) {
            for (EnderDragonPart var6 : var8.getSubEntities()) {
               ServerLevel.this.dragonParts.remove(var6.getId());
            }
         }

         var1.updateDynamicGameEventListener(DynamicGameEventListener::remove);
      }

      public void onSectionChange(Entity var1) {
         var1.updateDynamicGameEventListener(DynamicGameEventListener::move);
      }

      public void onTickingStart(Entity var1) {
         ServerLevel.this.entityTickList.add(var1);
      }

      public void onCreated(Entity var1) {
      }

      public void onDestroyed(Entity var1) {
         ServerLevel.this.getScoreboard().entityRemoved(var1);
      }

      public void onTickingEnd(Entity var1) {
         ServerLevel.this.entityTickList.remove(var1);
      }

      public void onTrackingStart(Entity var1) {
         ServerLevel.this.getChunkSource().addEntity(var1);
         if (var1 instanceof ServerPlayer var2) {
            ServerLevel.this.players.add(var2);
            ServerLevel.this.updateSleepingPlayerList();
         }

         if (var1 instanceof Mob var7) {
            if (ServerLevel.this.isUpdatingNavigations) {
               String var3 = "onTrackingStart called during navigation iteration";
               Util.logAndPauseIfInIde(
                  "onTrackingStart called during navigation iteration", new IllegalStateException("onTrackingStart called during navigation iteration")
               );
            }

            ServerLevel.this.navigatingMobs.add(var7);
         }

         if (var1 instanceof EnderDragon var8) {
            for (EnderDragonPart var6 : var8.getSubEntities()) {
               ServerLevel.this.dragonParts.put(var6.getId(), var6);
            }
         }

         var1.updateDynamicGameEventListener(DynamicGameEventListener::add);
      }
   }
}

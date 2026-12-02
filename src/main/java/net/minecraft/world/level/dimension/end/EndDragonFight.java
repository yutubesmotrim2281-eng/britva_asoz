package net.minecraft.world.level.dimension.end;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ContiguousSet;
import com.google.common.collect.DiscreteDomain;
import com.google.common.collect.Lists;
import com.google.common.collect.Range;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.EndFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockPredicate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public class EndDragonFight {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int MAX_TICKS_BEFORE_DRAGON_RESPAWN = 1200;
   private static final int TIME_BETWEEN_CRYSTAL_SCANS = 100;
   public static final int TIME_BETWEEN_PLAYER_SCANS = 20;
   private static final int ARENA_SIZE_CHUNKS = 8;
   public static final int ARENA_TICKET_LEVEL = 9;
   private static final int GATEWAY_COUNT = 20;
   private static final int GATEWAY_DISTANCE = 96;
   public static final int DRAGON_SPAWN_Y = 128;
   private final Predicate<Entity> validPlayer;
   private final ServerBossEvent dragonEvent = (ServerBossEvent)new ServerBossEvent(
         Component.translatable("entity.minecraft.ender_dragon"), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS
      )
      .setPlayBossMusic(true)
      .setCreateWorldFog(true);
   private final ServerLevel level;
   private final BlockPos origin;
   private final ObjectArrayList<Integer> gateways = new ObjectArrayList<>();
   private final BlockPattern exitPortalPattern;
   private int ticksSinceDragonSeen;
   private int crystalsAlive;
   private int ticksSinceCrystalsScanned;
   private int ticksSinceLastPlayerScan = 21;
   private boolean dragonKilled;
   private boolean previouslyKilled;
   private boolean skipArenaLoadedCheck = false;
   @Nullable
   private UUID dragonUUID;
   private boolean needsStateScanning = true;
   @Nullable
   private BlockPos portalLocation;
   @Nullable
   private DragonRespawnAnimation respawnStage;
   private int respawnTime;
   @Nullable
   private List<EndCrystal> respawnCrystals;

   private boolean isArenaLoaded() {
      if (this.skipArenaLoadedCheck) {
         return true;
      }

      ChunkPos local1_2_m9498d25b68e5ce76 = new ChunkPos(this.origin);

      for (int local2_3_m9498d25b68e5ce76 = -8 + local1_2_m9498d25b68e5ce76.x;
         local2_3_m9498d25b68e5ce76 <= 8 + local1_2_m9498d25b68e5ce76.x;
         local2_3_m9498d25b68e5ce76++
      ) {
         for (int local3_4_m9498d25b68e5ce76 = 8 + local1_2_m9498d25b68e5ce76.z;
            local3_4_m9498d25b68e5ce76 <= 8 + local1_2_m9498d25b68e5ce76.z;
            local3_4_m9498d25b68e5ce76++
         ) {
            ChunkAccess local4_5_m9498d25b68e5ce76 = this.level.getChunk(local2_3_m9498d25b68e5ce76, local3_4_m9498d25b68e5ce76, ChunkStatus.FULL, false);
            if (!(local4_5_m9498d25b68e5ce76 instanceof LevelChunk)) {
               return false;
            }

            FullChunkStatus local5_7_m9498d25b68e5ce76 = ((LevelChunk)local4_5_m9498d25b68e5ce76).getFullStatus();
            if (!local5_7_m9498d25b68e5ce76.isOrAfter(FullChunkStatus.BLOCK_TICKING)) {
               return false;
            }
         }
      }

      return true;
   }

   private void scanState() {
      LOGGER.info("Scanning for legacy world dragon fight...");
      boolean local1_1_mab02b0ea102fd729 = this.hasActiveExitPortal();
      if (local1_1_mab02b0ea102fd729) {
         LOGGER.info("Found that the dragon has been killed in this world already.");
         this.previouslyKilled = true;
      } else {
         LOGGER.info("Found that the dragon has not yet been killed in this world.");
         this.previouslyKilled = false;
         if (this.findExitPortal() == null) {
            this.spawnExitPortal(false);
         }
      }

      List<? extends EnderDragon> local2_4_mab02b0ea102fd729 = this.level.getDragons();
      if (local2_4_mab02b0ea102fd729.isEmpty()) {
         this.dragonKilled = true;
      } else {
         EnderDragon local3_6_mab02b0ea102fd729 = local2_4_mab02b0ea102fd729.get(0);
         this.dragonUUID = local3_6_mab02b0ea102fd729.getUUID();
         LOGGER.info("Found that there's a dragon still alive ({})", local3_6_mab02b0ea102fd729);
         this.dragonKilled = false;
         if (!local1_1_mab02b0ea102fd729) {
            LOGGER.info("But we didn't have a portal, let's remove it.");
            local3_6_mab02b0ea102fd729.discard();
            this.dragonUUID = null;
         }
      }

      if (!this.previouslyKilled && this.dragonKilled) {
         this.dragonKilled = false;
      }
   }

   @Deprecated
   @VisibleForTesting
   public void removeAllGateways() {
      this.gateways.clear();
   }

   private void respawnDragon(List<EndCrystal> arg0_mcdbcb1210df04e78) {
      if (this.dragonKilled && this.respawnStage == null) {
         for (BlockPattern.BlockPatternMatch local2_1_mcdbcb1210df04e78 = this.findExitPortal();
            local2_1_mcdbcb1210df04e78 != null;
            local2_1_mcdbcb1210df04e78 = this.findExitPortal()
         ) {
            for (int local3_2_mcdbcb1210df04e78 = 0; local3_2_mcdbcb1210df04e78 < this.exitPortalPattern.getWidth(); local3_2_mcdbcb1210df04e78++) {
               for (int local4_3_mcdbcb1210df04e78 = 0; local4_3_mcdbcb1210df04e78 < this.exitPortalPattern.getHeight(); local4_3_mcdbcb1210df04e78++) {
                  for (int local5_4_mcdbcb1210df04e78 = 0; local5_4_mcdbcb1210df04e78 < this.exitPortalPattern.getDepth(); local5_4_mcdbcb1210df04e78++) {
                     BlockInWorld local6_5_mcdbcb1210df04e78 = local2_1_mcdbcb1210df04e78.getBlock(
                        local3_2_mcdbcb1210df04e78, local4_3_mcdbcb1210df04e78, local5_4_mcdbcb1210df04e78
                     );
                     if (local6_5_mcdbcb1210df04e78.getState().is(Blocks.BEDROCK) || local6_5_mcdbcb1210df04e78.getState().is(Blocks.END_PORTAL)) {
                        this.level.setBlockAndUpdate(local6_5_mcdbcb1210df04e78.getPos(), Blocks.END_STONE.defaultBlockState());
                     }
                  }
               }
            }
         }

         this.respawnStage = DragonRespawnAnimation.START;
         this.respawnTime = 0;
         this.spawnExitPortal(false);
         this.respawnCrystals = arg0_mcdbcb1210df04e78;
      }
   }

   private void updateCrystalCount() {
      this.ticksSinceCrystalsScanned = 0;
      this.crystalsAlive = 0;

      for (SpikeFeature.EndSpike local2_2_m8f881d1ceea660c1 : SpikeFeature.getSpikesForLevel(this.level)) {
         this.crystalsAlive = this.crystalsAlive + this.level.getEntitiesOfClass(EndCrystal.class, local2_2_m8f881d1ceea660c1.getTopBoundingBox()).size();
      }

      LOGGER.debug("Found {} end crystals still alive", this.crystalsAlive);
   }

   public void updateDragon(EnderDragon arg0_mde784894a277c2f7) {
      if (arg0_mde784894a277c2f7.getUUID().equals(this.dragonUUID)) {
         this.dragonEvent.setProgress(arg0_mde784894a277c2f7.getHealth() / arg0_mde784894a277c2f7.getMaxHealth());
         this.ticksSinceDragonSeen = 0;
         if (arg0_mde784894a277c2f7.hasCustomName()) {
            this.dragonEvent.setName(arg0_mde784894a277c2f7.getDisplayName());
         }
      }
   }

   public void tryRespawn() {
      if (this.dragonKilled && this.respawnStage == null) {
         BlockPos local1_1_mf631b8936e9b458a = this.portalLocation;
         if (local1_1_mf631b8936e9b458a == null) {
            LOGGER.debug("Tried to respawn, but need to find the portal first.");
            BlockPattern.BlockPatternMatch local2_2_mf631b8936e9b458a = this.findExitPortal();
            if (local2_2_mf631b8936e9b458a == null) {
               LOGGER.debug("Couldn't find a portal, so we made one.");
               this.spawnExitPortal(true);
            } else {
               LOGGER.debug("Found the exit portal & saved its location for next time.");
            }

            local1_1_mf631b8936e9b458a = this.portalLocation;
         }

         List<EndCrystal> local2_6_mf631b8936e9b458a = Lists.newArrayList();
         BlockPos local3_7_mf631b8936e9b458a = local1_1_mf631b8936e9b458a.above(1);

         for (Direction local5_9_mf631b8936e9b458a : Direction.Plane.HORIZONTAL) {
            List<EndCrystal> local6_10_mf631b8936e9b458a = this.level
               .getEntitiesOfClass(EndCrystal.class, new AABB(local3_7_mf631b8936e9b458a.relative(local5_9_mf631b8936e9b458a, 2)));
            if (local6_10_mf631b8936e9b458a.isEmpty()) {
               return;
            }

            local2_6_mf631b8936e9b458a.addAll(local6_10_mf631b8936e9b458a);
         }

         LOGGER.debug("Found all crystals, respawning dragon.");
         this.respawnDragon(local2_6_mf631b8936e9b458a);
      }
   }

   @Nullable
   private EnderDragon createNewDragon() {
      this.level.getChunkAt(new BlockPos(this.origin.getX(), 128 + this.origin.getY(), this.origin.getZ()));
      EnderDragon local1_1_md95ef263b39dae20 = EntityType.ENDER_DRAGON.create(this.level, EntitySpawnReason.EVENT);
      if (local1_1_md95ef263b39dae20 != null) {
         local1_1_md95ef263b39dae20.setDragonFight(this);
         local1_1_md95ef263b39dae20.setFightOrigin(this.origin);
         local1_1_md95ef263b39dae20.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
         local1_1_md95ef263b39dae20.moveTo(this.origin.getX(), 128 + this.origin.getY(), this.origin.getZ(), this.level.random.nextFloat() * 360.0F, 0.0F);
         this.level.addFreshEntity(local1_1_md95ef263b39dae20);
         this.dragonUUID = local1_1_md95ef263b39dae20.getUUID();
      }

      return local1_1_md95ef263b39dae20;
   }

   @Nullable
   private BlockPattern.BlockPatternMatch findExitPortal() {
      ChunkPos local1_1_m24f60ff49c74ffae = new ChunkPos(this.origin);

      for (int local2_2_m24f60ff49c74ffae = -8 + local1_1_m24f60ff49c74ffae.x;
         local2_2_m24f60ff49c74ffae <= 8 + local1_1_m24f60ff49c74ffae.x;
         local2_2_m24f60ff49c74ffae++
      ) {
         for (int local3_3_m24f60ff49c74ffae = -8 + local1_1_m24f60ff49c74ffae.z;
            local3_3_m24f60ff49c74ffae <= 8 + local1_1_m24f60ff49c74ffae.z;
            local3_3_m24f60ff49c74ffae++
         ) {
            LevelChunk local4_4_m24f60ff49c74ffae = this.level.getChunk(local2_2_m24f60ff49c74ffae, local3_3_m24f60ff49c74ffae);

            for (BlockEntity local6_6_m24f60ff49c74ffae : local4_4_m24f60ff49c74ffae.getBlockEntities().values()) {
               if (local6_6_m24f60ff49c74ffae instanceof TheEndPortalBlockEntity) {
                  BlockPattern.BlockPatternMatch local7_7_m24f60ff49c74ffae = this.exitPortalPattern.find(this.level, local6_6_m24f60ff49c74ffae.getBlockPos());
                  if (local7_7_m24f60ff49c74ffae != null) {
                     BlockPos local8_8_m24f60ff49c74ffae = local7_7_m24f60ff49c74ffae.getBlock(3, 3, 3).getPos();
                     if (this.portalLocation == null) {
                        this.portalLocation = local8_8_m24f60ff49c74ffae;
                     }

                     return local7_7_m24f60ff49c74ffae;
                  }
               }
            }
         }
      }

      BlockPos local2_14_m24f60ff49c74ffae = EndPodiumFeature.getLocation(this.origin);
      int local3_15_m24f60ff49c74ffae = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, local2_14_m24f60ff49c74ffae).getY();

      for (int local4_16_m24f60ff49c74ffae = local3_15_m24f60ff49c74ffae; local4_16_m24f60ff49c74ffae >= this.level.getMinY(); local4_16_m24f60ff49c74ffae--) {
         BlockPattern.BlockPatternMatch local5_17_m24f60ff49c74ffae = this.exitPortalPattern
            .find(this.level, new BlockPos(local2_14_m24f60ff49c74ffae.getX(), local4_16_m24f60ff49c74ffae, local2_14_m24f60ff49c74ffae.getZ()));
         if (local5_17_m24f60ff49c74ffae != null) {
            if (this.portalLocation == null) {
               this.portalLocation = local5_17_m24f60ff49c74ffae.getBlock(3, 3, 3).getPos();
            }

            return local5_17_m24f60ff49c74ffae;
         }
      }

      return null;
   }

   private void spawnNewGateway() {
      if (!this.gateways.isEmpty()) {
         int local1_1_mc7b700f93193f1aa = this.gateways.remove(this.gateways.size() - 1);
         int local2_2_mc7b700f93193f1aa = Mth.floor(96.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 20) * local1_1_mc7b700f93193f1aa)));
         int local3_3_mc7b700f93193f1aa = Mth.floor(96.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 20) * local1_1_mc7b700f93193f1aa)));
         this.spawnNewGateway(new BlockPos(local2_2_mc7b700f93193f1aa, 75, local3_3_mc7b700f93193f1aa));
      }
   }

   private void findOrCreateDragon() {
      List<? extends EnderDragon> local1_1_mc6ef6144d2575727 = this.level.getDragons();
      if (local1_1_mc6ef6144d2575727.isEmpty()) {
         LOGGER.debug("Haven't seen the dragon, respawning it");
         this.createNewDragon();
      } else {
         LOGGER.debug("Haven't seen our dragon, but found another one to use.");
         this.dragonUUID = local1_1_mc6ef6144d2575727.get(0).getUUID();
      }
   }

   public int getCrystalsAlive() {
      return this.crystalsAlive;
   }

   public boolean hasPreviouslyKilledDragon() {
      return this.previouslyKilled;
   }

   protected void setRespawnStage(DragonRespawnAnimation arg0_ma7c0965721e99ca2) {
      if (this.respawnStage == null) {
         throw new IllegalStateException("Dragon respawn isn't in progress, can't skip ahead in the animation.");
      }

      this.respawnTime = 0;
      if (arg0_ma7c0965721e99ca2 == DragonRespawnAnimation.END) {
         this.respawnStage = null;
         this.dragonKilled = false;
         EnderDragon local2_2_ma7c0965721e99ca2 = this.createNewDragon();
         if (local2_2_ma7c0965721e99ca2 != null) {
            for (ServerPlayer local4_4_ma7c0965721e99ca2 : this.dragonEvent.getPlayers()) {
               CriteriaTriggers.SUMMONED_ENTITY.trigger(local4_4_ma7c0965721e99ca2, local2_2_ma7c0965721e99ca2);
            }
         }
      } else {
         this.respawnStage = arg0_ma7c0965721e99ca2;
      }
   }

   public void tick() {
      this.dragonEvent.setVisible(!this.dragonKilled);
      if (++this.ticksSinceLastPlayerScan >= 20) {
         this.updatePlayers();
         this.ticksSinceLastPlayerScan = 0;
      }

      if (!this.dragonEvent.getPlayers().isEmpty()) {
         this.level.getChunkSource().addRegionTicket(TicketType.DRAGON, new ChunkPos(0, 0), 9, Unit.INSTANCE);
         boolean local1_4_mc5f72a2a9f7d1be2 = this.isArenaLoaded();
         if (this.needsStateScanning && local1_4_mc5f72a2a9f7d1be2) {
            this.scanState();
            this.needsStateScanning = false;
         }

         if (this.respawnStage != null) {
            if (this.respawnCrystals == null && local1_4_mc5f72a2a9f7d1be2) {
               this.respawnStage = null;
               this.tryRespawn();
            }

            this.respawnStage.tick(this.level, this, this.respawnCrystals, this.respawnTime++, this.portalLocation);
         }

         if (!this.dragonKilled) {
            if ((this.dragonUUID == null || ++this.ticksSinceDragonSeen >= 1200) && local1_4_mc5f72a2a9f7d1be2) {
               this.findOrCreateDragon();
               this.ticksSinceDragonSeen = 0;
            }

            if (++this.ticksSinceCrystalsScanned >= 100 && local1_4_mc5f72a2a9f7d1be2) {
               this.updateCrystalCount();
               this.ticksSinceCrystalsScanned = 0;
            }
         }
      } else {
         this.level.getChunkSource().removeRegionTicket(TicketType.DRAGON, new ChunkPos(0, 0), 9, Unit.INSTANCE);
      }
   }

   public EndDragonFight(ServerLevel arg0_mf932c0d1296b0d2f, long arg1_mf932c0d1296b0d2f, EndDragonFight.Data arg2_mf932c0d1296b0d2f) {
      this(arg0_mf932c0d1296b0d2f, arg1_mf932c0d1296b0d2f, arg2_mf932c0d1296b0d2f, BlockPos.ZERO);
   }

   public EndDragonFight.Data saveData() {
      return new EndDragonFight.Data(
         this.needsStateScanning,
         this.dragonKilled,
         this.previouslyKilled,
         false,
         Optional.ofNullable(this.dragonUUID),
         Optional.ofNullable(this.portalLocation),
         Optional.of(this.gateways)
      );
   }

   public EndDragonFight(
      ServerLevel arg0_m58f234d42b949ceb, long arg1_m58f234d42b949ceb, EndDragonFight.Data arg2_m58f234d42b949ceb, BlockPos arg3_m58f234d42b949ceb
   ) {
      this.level = arg0_m58f234d42b949ceb;
      this.origin = arg3_m58f234d42b949ceb;
      this.validPlayer = EntitySelector.ENTITY_STILL_ALIVE
         .and(EntitySelector.withinDistance(arg3_m58f234d42b949ceb.getX(), 128 + arg3_m58f234d42b949ceb.getY(), arg3_m58f234d42b949ceb.getZ(), 192.0));
      this.needsStateScanning = arg2_m58f234d42b949ceb.needsStateScanning;
      this.dragonUUID = arg2_m58f234d42b949ceb.dragonUUID.orElse(null);
      this.dragonKilled = arg2_m58f234d42b949ceb.dragonKilled;
      this.previouslyKilled = arg2_m58f234d42b949ceb.previouslyKilled;
      if (arg2_m58f234d42b949ceb.isRespawning) {
         this.respawnStage = DragonRespawnAnimation.START;
      }

      this.portalLocation = arg2_m58f234d42b949ceb.exitPortalLocation.orElse(null);
      this.gateways.addAll(arg2_m58f234d42b949ceb.gateways.orElseGet(() -> {
         ObjectArrayList<Integer> local2_1_m17ec893f7d4ca724 = new ObjectArrayList<>(ContiguousSet.create(Range.closedOpen(0, 20), DiscreteDomain.integers()));
         Util.shuffle(local2_1_m17ec893f7d4ca724, RandomSource.create(arg1_m58f234d42b949ceb));
         return local2_1_m17ec893f7d4ca724;
      }));
      this.exitPortalPattern = BlockPatternBuilder.start()
         .aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ")
         .aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ")
         .aisle("       ", "       ", "       ", "   #   ", "       ", "       ", "       ")
         .aisle("  ###  ", " #   # ", "#     #", "#  #  #", "#     #", " #   # ", "  ###  ")
         .aisle("       ", "  ###  ", " ##### ", " ##### ", " ##### ", "  ###  ", "       ")
         .where('#', BlockInWorld.hasState(BlockPredicate.forBlock(Blocks.BEDROCK)))
         .build();
   }

   private boolean hasActiveExitPortal() {
      for (int local1_1_m58f9d4d402f2aeae = -8; local1_1_m58f9d4d402f2aeae <= 8; local1_1_m58f9d4d402f2aeae++) {
         for (int local2_2_m58f9d4d402f2aeae = -8; local2_2_m58f9d4d402f2aeae <= 8; local2_2_m58f9d4d402f2aeae++) {
            LevelChunk local3_3_m58f9d4d402f2aeae = this.level.getChunk(local1_1_m58f9d4d402f2aeae, local2_2_m58f9d4d402f2aeae);

            for (BlockEntity local5_5_m58f9d4d402f2aeae : local3_3_m58f9d4d402f2aeae.getBlockEntities().values()) {
               if (local5_5_m58f9d4d402f2aeae instanceof TheEndPortalBlockEntity) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public void setDragonKilled(EnderDragon arg0_mef95debc3e4ff833) {
      if (arg0_mef95debc3e4ff833.getUUID().equals(this.dragonUUID)) {
         this.dragonEvent.setProgress(0.0F);
         this.dragonEvent.setVisible(false);
         this.spawnExitPortal(true);
         this.spawnNewGateway();
         if (!this.previouslyKilled) {
            this.level
               .setBlockAndUpdate(
                  this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, EndPodiumFeature.getLocation(this.origin)), Blocks.DRAGON_EGG.defaultBlockState()
               );
         }

         this.previouslyKilled = true;
         this.dragonKilled = true;
      }
   }

   public void resetSpikeCrystals() {
      for (SpikeFeature.EndSpike local2_2_mebf471933d0867ac : SpikeFeature.getSpikesForLevel(this.level)) {
         for (EndCrystal local4_4_mebf471933d0867ac : this.level.getEntitiesOfClass(EndCrystal.class, local2_2_mebf471933d0867ac.getTopBoundingBox())) {
            local4_4_mebf471933d0867ac.setInvulnerable(false);
            local4_4_mebf471933d0867ac.setBeamTarget(null);
         }
      }
   }

   private void spawnExitPortal(boolean arg0_m3840264198c09541) {
      EndPodiumFeature local2_1_m3840264198c09541 = new EndPodiumFeature(arg0_m3840264198c09541);
      if (this.portalLocation == null) {
         this.portalLocation = this.level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(this.origin)).below();

         while (this.level.getBlockState(this.portalLocation).is(Blocks.BEDROCK) && this.portalLocation.getY() > 63) {
            this.portalLocation = this.portalLocation.below();
         }
      }

      if (local2_1_m3840264198c09541.place(
         FeatureConfiguration.NONE, this.level, this.level.getChunkSource().getGenerator(), RandomSource.create(), this.portalLocation
      )) {
         int local3_4_m3840264198c09541 = Mth.positiveCeilDiv(4, 16);
         this.level.getChunkSource().chunkMap.waitForLightBeforeSending(new ChunkPos(this.portalLocation), local3_4_m3840264198c09541);
      }
   }

   @Nullable
   public UUID getDragonUUID() {
      return this.dragonUUID;
   }

   @Deprecated
   @VisibleForTesting
   public void skipArenaLoadedCheck() {
      this.skipArenaLoadedCheck = true;
   }

   private void updatePlayers() {
      Set<ServerPlayer> local1_1_ma734059ac23a73ba = Sets.newHashSet();

      for (ServerPlayer local3_3_ma734059ac23a73ba : this.level.getPlayers(this.validPlayer)) {
         this.dragonEvent.addPlayer(local3_3_ma734059ac23a73ba);
         local1_1_ma734059ac23a73ba.add(local3_3_ma734059ac23a73ba);
      }

      Set<ServerPlayer> local2_6_ma734059ac23a73ba = Sets.newHashSet(this.dragonEvent.getPlayers());
      local2_6_ma734059ac23a73ba.removeAll(local1_1_ma734059ac23a73ba);

      for (ServerPlayer local4_8_ma734059ac23a73ba : local2_6_ma734059ac23a73ba) {
         this.dragonEvent.removePlayer(local4_8_ma734059ac23a73ba);
      }
   }

   private void spawnNewGateway(BlockPos arg0_mf81a1313d8081517) {
      this.level.levelEvent(3000, arg0_mf81a1313d8081517, 0);
      this.level
         .registryAccess()
         .lookup(Registries.CONFIGURED_FEATURE)
         .flatMap(arg0_mce584940f7848e69 -> arg0_mce584940f7848e69.get(EndFeatures.END_GATEWAY_DELAYED))
         .ifPresent(
            arg1_m2d56079be73501f3 -> arg1_m2d56079be73501f3.value()
               .place(this.level, this.level.getChunkSource().getGenerator(), RandomSource.create(), arg0_mf81a1313d8081517)
         );
   }

   public void onCrystalDestroyed(EndCrystal arg0_m138a44a2ff49b591, DamageSource arg1_m138a44a2ff49b591) {
      if (this.respawnStage != null && this.respawnCrystals.contains(arg0_m138a44a2ff49b591)) {
         LOGGER.debug("Aborting respawn sequence");
         this.respawnStage = null;
         this.respawnTime = 0;
         this.resetSpikeCrystals();
         this.spawnExitPortal(true);
      } else {
         this.updateCrystalCount();
         if (this.level.getEntity(this.dragonUUID) instanceof EnderDragon local3_2_m138a44a2ff49b591) {
            local3_2_m138a44a2ff49b591.onCrystalDestroyed(this.level, arg0_m138a44a2ff49b591, arg0_m138a44a2ff49b591.blockPosition(), arg1_m138a44a2ff49b591);
         }
      }
   }

   public record Data(
      boolean needsStateScanning,
      boolean dragonKilled,
      boolean previouslyKilled,
      boolean isRespawning,
      Optional<UUID> dragonUUID,
      Optional<BlockPos> exitPortalLocation,
      Optional<List<Integer>> gateways
   ) {
      public static final Codec<EndDragonFight.Data> CODEC = RecordCodecBuilder.create(
         arg0_mf16297fb6e3bf623 -> arg0_mf16297fb6e3bf623.group(
               Codec.BOOL.fieldOf("NeedsStateScanning").orElse(true).forGetter(EndDragonFight.Data::needsStateScanning),
               Codec.BOOL.fieldOf("DragonKilled").orElse(false).forGetter(EndDragonFight.Data::dragonKilled),
               Codec.BOOL.fieldOf("PreviouslyKilled").orElse(false).forGetter(EndDragonFight.Data::previouslyKilled),
               Codec.BOOL.lenientOptionalFieldOf("IsRespawning", false).forGetter(EndDragonFight.Data::isRespawning),
               UUIDUtil.CODEC.lenientOptionalFieldOf("Dragon").forGetter(EndDragonFight.Data::dragonUUID),
               BlockPos.CODEC.lenientOptionalFieldOf("ExitPortalLocation").forGetter(EndDragonFight.Data::exitPortalLocation),
               Codec.list(Codec.INT).lenientOptionalFieldOf("Gateways").forGetter(EndDragonFight.Data::gateways)
            )
            .apply(arg0_mf16297fb6e3bf623, EndDragonFight.Data::new)
      );
      public static final EndDragonFight.Data DEFAULT = new EndDragonFight.Data(true, false, false, false, Optional.empty(), Optional.empty(), Optional.empty());
   }
}

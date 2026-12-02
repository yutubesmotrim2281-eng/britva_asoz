package net.minecraft.world.entity.raid;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class Raid {
   public static final SpawnPlacementType RAVAGER_SPAWN_PLACEMENT_TYPE = SpawnPlacements.getPlacementType(EntityType.RAVAGER);
   private static final int ALLOW_SPAWNING_WITHIN_VILLAGE_SECONDS_THRESHOLD = 7;
   private static final int SECTION_RADIUS_FOR_FINDING_NEW_VILLAGE_CENTER = 2;
   private static final int VILLAGE_SEARCH_RADIUS = 32;
   private static final int RAID_TIMEOUT_TICKS = 48000;
   private static final int NUM_SPAWN_ATTEMPTS = 5;
   private static final Component OMINOUS_BANNER_PATTERN_NAME = Component.translatable("block.minecraft.ominous_banner");
   private static final String RAIDERS_REMAINING = "event.minecraft.raid.raiders_remaining";
   public static final int VILLAGE_RADIUS_BUFFER = 16;
   private static final int POST_RAID_TICK_LIMIT = 40;
   private static final int DEFAULT_PRE_RAID_TICKS = 300;
   public static final int MAX_NO_ACTION_TIME = 2400;
   public static final int MAX_CELEBRATION_TICKS = 600;
   private static final int OUTSIDE_RAID_BOUNDS_TIMEOUT = 30;
   public static final int TICKS_PER_DAY = 24000;
   public static final int DEFAULT_MAX_RAID_OMEN_LEVEL = 5;
   private static final int LOW_MOB_THRESHOLD = 2;
   private static final Component RAID_NAME_COMPONENT = Component.translatable("event.minecraft.raid");
   private static final Component RAID_BAR_VICTORY_COMPONENT = Component.translatable("event.minecraft.raid.victory.full");
   private static final Component RAID_BAR_DEFEAT_COMPONENT = Component.translatable("event.minecraft.raid.defeat.full");
   private static final int HERO_OF_THE_VILLAGE_DURATION = 48000;
   private static final int VALID_RAID_RADIUS = 96;
   public static final int VALID_RAID_RADIUS_SQR = 9216;
   public static final int RAID_REMOVAL_THRESHOLD_SQR = 12544;
   private final Map<Integer, Raider> groupToLeaderMap = Maps.newHashMap();
   private final Map<Integer, Set<Raider>> groupRaiderMap = Maps.newHashMap();
   private final Set<UUID> heroesOfTheVillage = Sets.newHashSet();
   private long ticksActive;
   private BlockPos center;
   private final ServerLevel level;
   private boolean started;
   private final int id;
   private float totalHealth;
   private int raidOmenLevel;
   private boolean active;
   private int groupsSpawned;
   private final ServerBossEvent raidEvent = new ServerBossEvent(RAID_NAME_COMPONENT, BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
   private int postRaidTicks;
   private int raidCooldownTicks;
   private final RandomSource random = RandomSource.create();
   private final int numGroups;
   private Raid.RaidStatus status;
   private int celebrationTicks;
   private Optional<BlockPos> waveSpawnPos = Optional.empty();

   public Raid(ServerLevel arg0_m288bb5e62058f926, CompoundTag arg1_m288bb5e62058f926) {
      this.level = arg0_m288bb5e62058f926;
      this.id = arg1_m288bb5e62058f926.getInt("Id");
      this.started = arg1_m288bb5e62058f926.getBoolean("Started");
      this.active = arg1_m288bb5e62058f926.getBoolean("Active");
      this.ticksActive = arg1_m288bb5e62058f926.getLong("TicksActive");
      this.raidOmenLevel = arg1_m288bb5e62058f926.getInt("BadOmenLevel");
      this.groupsSpawned = arg1_m288bb5e62058f926.getInt("GroupsSpawned");
      this.raidCooldownTicks = arg1_m288bb5e62058f926.getInt("PreRaidTicks");
      this.postRaidTicks = arg1_m288bb5e62058f926.getInt("PostRaidTicks");
      this.totalHealth = arg1_m288bb5e62058f926.getFloat("TotalHealth");
      this.center = new BlockPos(arg1_m288bb5e62058f926.getInt("CX"), arg1_m288bb5e62058f926.getInt("CY"), arg1_m288bb5e62058f926.getInt("CZ"));
      this.numGroups = arg1_m288bb5e62058f926.getInt("NumGroups");
      this.status = Raid.RaidStatus.getByName(arg1_m288bb5e62058f926.getString("Status"));
      this.heroesOfTheVillage.clear();
      if (arg1_m288bb5e62058f926.contains("HeroesOfTheVillage", 9)) {
         for (Tag local4_2_m288bb5e62058f926 : arg1_m288bb5e62058f926.getList("HeroesOfTheVillage", 11)) {
            this.heroesOfTheVillage.add(NbtUtils.loadUUID(local4_2_m288bb5e62058f926));
         }
      }
   }

   private void updateRaiders() {
      Iterator<Set<Raider>> local1_1_me171d5d18d38b7f8 = this.groupRaiderMap.values().iterator();
      Set<Raider> local2_2_me171d5d18d38b7f8 = Sets.newHashSet();

      while (local1_1_me171d5d18d38b7f8.hasNext()) {
         Set<Raider> local3_3_me171d5d18d38b7f8 = local1_1_me171d5d18d38b7f8.next();

         for (Raider local5_5_me171d5d18d38b7f8 : local3_3_me171d5d18d38b7f8) {
            BlockPos local6_6_me171d5d18d38b7f8 = local5_5_me171d5d18d38b7f8.blockPosition();
            if (local5_5_me171d5d18d38b7f8.isRemoved()
               || local5_5_me171d5d18d38b7f8.level().dimension() != this.level.dimension()
               || this.center.distSqr(local6_6_me171d5d18d38b7f8) >= 12544.0) {
               local2_2_me171d5d18d38b7f8.add(local5_5_me171d5d18d38b7f8);
            } else if (local5_5_me171d5d18d38b7f8.tickCount > 600) {
               if (this.level.getEntity(local5_5_me171d5d18d38b7f8.getUUID()) == null) {
                  local2_2_me171d5d18d38b7f8.add(local5_5_me171d5d18d38b7f8);
               }

               if (!this.level.isVillage(local6_6_me171d5d18d38b7f8) && local5_5_me171d5d18d38b7f8.getNoActionTime() > 2400) {
                  local5_5_me171d5d18d38b7f8.setTicksOutsideRaid(local5_5_me171d5d18d38b7f8.getTicksOutsideRaid() + 1);
               }

               if (local5_5_me171d5d18d38b7f8.getTicksOutsideRaid() >= 30) {
                  local2_2_me171d5d18d38b7f8.add(local5_5_me171d5d18d38b7f8);
               }
            }
         }
      }

      for (Raider local4_15_me171d5d18d38b7f8 : local2_2_me171d5d18d38b7f8) {
         this.removeFromRaid(local4_15_me171d5d18d38b7f8, true);
         if (local4_15_me171d5d18d38b7f8.isPatrolLeader()) {
            this.removeLeader(local4_15_me171d5d18d38b7f8.getWave());
         }
      }
   }

   private void setCenter(BlockPos arg0_ma2f2bf6935d3cabd) {
      this.center = arg0_ma2f2bf6935d3cabd;
   }

   public float getHealthOfLivingRaiders() {
      float local1_1_m870704614f27c8e1 = 0.0F;

      for (Set<Raider> local3_3_m870704614f27c8e1 : this.groupRaiderMap.values()) {
         for (Raider local5_5_m870704614f27c8e1 : local3_3_m870704614f27c8e1) {
            local1_1_m870704614f27c8e1 += local5_5_m870704614f27c8e1.getHealth();
         }
      }

      return local1_1_m870704614f27c8e1;
   }

   private int getPotentialBonusSpawns(
      Raid.RaiderType arg0_mc7000b7d5f9f2093,
      RandomSource arg1_mc7000b7d5f9f2093,
      int arg2_mc7000b7d5f9f2093,
      DifficultyInstance arg3_mc7000b7d5f9f2093,
      boolean arg4_mc7000b7d5f9f2093
   ) {
      Difficulty local6_1_mc7000b7d5f9f2093 = arg3_mc7000b7d5f9f2093.getDifficulty();
      boolean local7_4_mc7000b7d5f9f2093 = local6_1_mc7000b7d5f9f2093 == Difficulty.EASY;
      boolean local8_7_mc7000b7d5f9f2093 = local6_1_mc7000b7d5f9f2093 == Difficulty.NORMAL;
      int local9_9_mc7000b7d5f9f2093;
      switch (arg0_mc7000b7d5f9f2093) {
         case VINDICATOR:
         case PILLAGER:
            if (local7_4_mc7000b7d5f9f2093) {
               local9_9_mc7000b7d5f9f2093 = arg1_mc7000b7d5f9f2093.nextInt(2);
            } else if (local8_7_mc7000b7d5f9f2093) {
               local9_9_mc7000b7d5f9f2093 = 1;
            } else {
               local9_9_mc7000b7d5f9f2093 = 2;
            }
            break;
         case EVOKER:
         default:
            return 0;
         case WITCH:
            if (local7_4_mc7000b7d5f9f2093 || arg2_mc7000b7d5f9f2093 <= 2 || arg2_mc7000b7d5f9f2093 == 4) {
               return 0;
            }

            local9_9_mc7000b7d5f9f2093 = 1;
            break;
         case RAVAGER:
            local9_9_mc7000b7d5f9f2093 = !local7_4_mc7000b7d5f9f2093 && arg4_mc7000b7d5f9f2093 ? 1 : 0;
      }

      return local9_9_mc7000b7d5f9f2093 > 0 ? arg1_mc7000b7d5f9f2093.nextInt(local9_9_mc7000b7d5f9f2093 + 1) : 0;
   }

   public float getEnchantOdds() {
      int local1_1_m95609dbba94c51a0 = this.getRaidOmenLevel();
      if (local1_1_m95609dbba94c51a0 == 2) {
         return 0.1F;
      } else if (local1_1_m95609dbba94c51a0 == 3) {
         return 0.25F;
      } else if (local1_1_m95609dbba94c51a0 == 4) {
         return 0.5F;
      } else {
         return local1_1_m95609dbba94c51a0 == 5 ? 0.75F : 0.0F;
      }
   }

   private boolean addWaveMob(int arg0_m08915210fe2a9c19, Raider arg1_m08915210fe2a9c19) {
      return this.addWaveMob(arg0_m08915210fe2a9c19, arg1_m08915210fe2a9c19, true);
   }

   private void setDirty() {
      this.level.getRaids().setDirty();
   }

   public int getMaxRaidOmenLevel() {
      return 5;
   }

   public void removeLeader(int arg0_mc99f2150087ae70d) {
      this.groupToLeaderMap.remove(arg0_mc99f2150087ae70d);
   }

   public BlockPos getCenter() {
      return this.center;
   }

   private boolean isFinalWave() {
      return this.getGroupsSpawned() == this.numGroups;
   }

   private void updatePlayers() {
      Set<ServerPlayer> local1_1_mb4ac528315a5e1a5 = Sets.newHashSet(this.raidEvent.getPlayers());
      List<ServerPlayer> local2_2_mb4ac528315a5e1a5 = this.level.getPlayers(this.validPlayer());

      for (ServerPlayer local4_4_mb4ac528315a5e1a5 : local2_2_mb4ac528315a5e1a5) {
         if (!local1_1_mb4ac528315a5e1a5.contains(local4_4_mb4ac528315a5e1a5)) {
            this.raidEvent.addPlayer(local4_4_mb4ac528315a5e1a5);
         }
      }

      for (ServerPlayer local4_8_mb4ac528315a5e1a5 : local1_1_mb4ac528315a5e1a5) {
         if (!local2_2_mb4ac528315a5e1a5.contains(local4_8_mb4ac528315a5e1a5)) {
            this.raidEvent.removePlayer(local4_8_mb4ac528315a5e1a5);
         }
      }
   }

   private Predicate<ServerPlayer> validPlayer() {
      return arg0_me73059a897f21596 -> {
         BlockPos local2_1_me73059a897f21596 = arg0_me73059a897f21596.blockPosition();
         return arg0_me73059a897f21596.isAlive() && this.level.getRaidAt(local2_1_me73059a897f21596) == this;
      };
   }

   public void stop() {
      this.active = false;
      this.raidEvent.removeAllPlayers();
      this.status = Raid.RaidStatus.STOPPED;
   }

   public boolean isVictory() {
      return this.status == Raid.RaidStatus.VICTORY;
   }

   public Raid(int arg0_m3e9e949e97c7ca2a, ServerLevel arg1_m3e9e949e97c7ca2a, BlockPos arg2_m3e9e949e97c7ca2a) {
      this.id = arg0_m3e9e949e97c7ca2a;
      this.level = arg1_m3e9e949e97c7ca2a;
      this.active = true;
      this.raidCooldownTicks = 300;
      this.raidEvent.setProgress(0.0F);
      this.center = arg2_m3e9e949e97c7ca2a;
      this.numGroups = this.getNumGroups(arg1_m3e9e949e97c7ca2a.getDifficulty());
      this.status = Raid.RaidStatus.ONGOING;
   }

   public void updateBossbar() {
      this.raidEvent.setProgress(Mth.clamp(this.getHealthOfLivingRaiders() / this.totalHealth, 0.0F, 1.0F));
   }

   private boolean hasSpawnedBonusWave() {
      return this.getGroupsSpawned() > this.numGroups;
   }

   public boolean addWaveMob(int arg0_m93094682966b46b3, Raider arg1_m93094682966b46b3, boolean arg2_m93094682966b46b3) {
      this.groupRaiderMap.computeIfAbsent(arg0_m93094682966b46b3, arg0_m37b73e39b835bd9c -> Sets.newHashSet());
      Set<Raider> local4_1_m93094682966b46b3 = this.groupRaiderMap.get(arg0_m93094682966b46b3);
      Raider local5_2_m93094682966b46b3 = null;

      for (Raider local7_4_m93094682966b46b3 : local4_1_m93094682966b46b3) {
         if (local7_4_m93094682966b46b3.getUUID().equals(arg1_m93094682966b46b3.getUUID())) {
            local5_2_m93094682966b46b3 = local7_4_m93094682966b46b3;
            break;
         }
      }

      if (local5_2_m93094682966b46b3 != null) {
         local4_1_m93094682966b46b3.remove(local5_2_m93094682966b46b3);
         local4_1_m93094682966b46b3.add(arg1_m93094682966b46b3);
      }

      local4_1_m93094682966b46b3.add(arg1_m93094682966b46b3);
      if (arg2_m93094682966b46b3) {
         this.totalHealth = this.totalHealth + arg1_m93094682966b46b3.getHealth();
      }

      this.updateBossbar();
      this.setDirty();
      return true;
   }

   public void setLeader(int arg0_ma97f279679bd729e, Raider arg1_ma97f279679bd729e) {
      this.groupToLeaderMap.put(arg0_ma97f279679bd729e, arg1_ma97f279679bd729e);
      arg1_ma97f279679bd729e.setItemSlot(
         EquipmentSlot.HEAD, getOminousBannerInstance(arg1_ma97f279679bd729e.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN))
      );
      arg1_ma97f279679bd729e.setDropChance(EquipmentSlot.HEAD, 2.0F);
   }

   private void playSound(BlockPos arg0_m65de326665c2cf43) {
      float local2_1_m65de326665c2cf43 = 13.0F;
      int local3_2_m65de326665c2cf43 = 64;
      Collection<ServerPlayer> local4_3_m65de326665c2cf43 = this.raidEvent.getPlayers();
      long local5_4_m65de326665c2cf43 = this.random.nextLong();

      for (ServerPlayer local8_6_m65de326665c2cf43 : this.level.players()) {
         Vec3 local9_7_m65de326665c2cf43 = local8_6_m65de326665c2cf43.position();
         Vec3 local10_8_m65de326665c2cf43 = Vec3.atCenterOf(arg0_m65de326665c2cf43);
         double local11_9_m65de326665c2cf43 = Math.sqrt(
            (local10_8_m65de326665c2cf43.x - local9_7_m65de326665c2cf43.x) * (local10_8_m65de326665c2cf43.x - local9_7_m65de326665c2cf43.x)
               + (local10_8_m65de326665c2cf43.z - local9_7_m65de326665c2cf43.z) * (local10_8_m65de326665c2cf43.z - local9_7_m65de326665c2cf43.z)
         );
         double local13_10_m65de326665c2cf43 = local9_7_m65de326665c2cf43.x
            + 13.0 / local11_9_m65de326665c2cf43 * (local10_8_m65de326665c2cf43.x - local9_7_m65de326665c2cf43.x);
         double local15_11_m65de326665c2cf43 = local9_7_m65de326665c2cf43.z
            + 13.0 / local11_9_m65de326665c2cf43 * (local10_8_m65de326665c2cf43.z - local9_7_m65de326665c2cf43.z);
         if (local11_9_m65de326665c2cf43 <= 64.0 || local4_3_m65de326665c2cf43.contains(local8_6_m65de326665c2cf43)) {
            local8_6_m65de326665c2cf43.connection
               .send(
                  new ClientboundSoundPacket(
                     SoundEvents.RAID_HORN,
                     SoundSource.NEUTRAL,
                     local13_10_m65de326665c2cf43,
                     local8_6_m65de326665c2cf43.getY(),
                     local15_11_m65de326665c2cf43,
                     64.0F,
                     1.0F,
                     local5_4_m65de326665c2cf43
                  )
               );
         }
      }
   }

   private boolean shouldSpawnBonusGroup() {
      return this.isFinalWave() && this.getTotalRaidersAlive() == 0 && this.hasBonusWave();
   }

   public int getId() {
      return this.id;
   }

   public int getNumGroups(Difficulty arg0_m9158b7267e6b311b) {
      switch (arg0_m9158b7267e6b311b) {
         case EASY:
            return 3;
         case NORMAL:
            return 5;
         case HARD:
            return 7;
         default:
            return 0;
      }
   }

   public boolean isStarted() {
      return this.started;
   }

   public boolean isActive() {
      return this.active;
   }

   public boolean hasFirstWaveSpawned() {
      return this.groupsSpawned > 0;
   }

   public void setRaidOmenLevel(int arg0_m5c1312dae8d67f92) {
      this.raidOmenLevel = arg0_m5c1312dae8d67f92;
   }

   public static ItemStack getOminousBannerInstance(HolderGetter<BannerPattern> arg0_mb3ab40f67c98a872) {
      ItemStack local1_1_mb3ab40f67c98a872 = new ItemStack(Items.WHITE_BANNER);
      BannerPatternLayers local2_2_mb3ab40f67c98a872 = new BannerPatternLayers.Builder()
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.RHOMBUS_MIDDLE, DyeColor.CYAN)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.STRIPE_BOTTOM, DyeColor.LIGHT_GRAY)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.STRIPE_CENTER, DyeColor.GRAY)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.BORDER, DyeColor.LIGHT_GRAY)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.STRIPE_MIDDLE, DyeColor.BLACK)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.HALF_HORIZONTAL, DyeColor.LIGHT_GRAY)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.CIRCLE_MIDDLE, DyeColor.LIGHT_GRAY)
         .addIfRegistered(arg0_mb3ab40f67c98a872, BannerPatterns.BORDER, DyeColor.BLACK)
         .build();
      local1_1_mb3ab40f67c98a872.set(DataComponents.BANNER_PATTERNS, local2_2_mb3ab40f67c98a872);
      local1_1_mb3ab40f67c98a872.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
      local1_1_mb3ab40f67c98a872.set(DataComponents.ITEM_NAME, OMINOUS_BANNER_PATTERN_NAME);
      local1_1_mb3ab40f67c98a872.set(DataComponents.RARITY, Rarity.UNCOMMON);
      return local1_1_mb3ab40f67c98a872;
   }

   public void removeFromRaid(Raider arg0_mca6d14957dfaa162, boolean arg1_mca6d14957dfaa162) {
      Set<Raider> local3_1_mca6d14957dfaa162 = this.groupRaiderMap.get(arg0_mca6d14957dfaa162.getWave());
      if (local3_1_mca6d14957dfaa162 != null) {
         boolean local4_2_mca6d14957dfaa162 = local3_1_mca6d14957dfaa162.remove(arg0_mca6d14957dfaa162);
         if (local4_2_mca6d14957dfaa162) {
            if (arg1_mca6d14957dfaa162) {
               this.totalHealth = this.totalHealth - arg0_mca6d14957dfaa162.getHealth();
            }

            arg0_mca6d14957dfaa162.setCurrentRaid(null);
            this.updateBossbar();
            this.setDirty();
         }
      }
   }

   public float getTotalHealth() {
      return this.totalHealth;
   }

   public boolean isOver() {
      return this.isVictory() || this.isLoss();
   }

   public int getRaidOmenLevel() {
      return this.raidOmenLevel;
   }

   public boolean absorbRaidOmen(ServerPlayer arg0_m26043935635e38f7) {
      MobEffectInstance local2_1_m26043935635e38f7 = arg0_m26043935635e38f7.getEffect(MobEffects.RAID_OMEN);
      if (local2_1_m26043935635e38f7 == null) {
         return false;
      }

      this.raidOmenLevel = this.raidOmenLevel + local2_1_m26043935635e38f7.getAmplifier() + 1;
      this.raidOmenLevel = Mth.clamp(this.raidOmenLevel, 0, this.getMaxRaidOmenLevel());
      if (!this.hasFirstWaveSpawned()) {
         arg0_m26043935635e38f7.awardStat(Stats.RAID_TRIGGER);
         CriteriaTriggers.RAID_OMEN.trigger(arg0_m26043935635e38f7);
      }

      return true;
   }

   private Optional<BlockPos> getValidSpawnPos() {
      BlockPos local1_1_ma8215243fed3b5fd = this.findRandomSpawnPos(8);
      return local1_1_ma8215243fed3b5fd != null ? Optional.of(local1_1_ma8215243fed3b5fd) : Optional.empty();
   }

   private boolean hasMoreWaves() {
      return this.hasBonusWave() ? !this.hasSpawnedBonusWave() : !this.isFinalWave();
   }

   public boolean isStopped() {
      return this.status == Raid.RaidStatus.STOPPED;
   }

   private boolean shouldSpawnGroup() {
      return this.raidCooldownTicks == 0 && (this.groupsSpawned < this.numGroups || this.shouldSpawnBonusGroup()) && this.getTotalRaidersAlive() == 0;
   }

   private int getDefaultNumSpawns(Raid.RaiderType arg0_m55fca07157ddc0dd, int arg1_m55fca07157ddc0dd, boolean arg2_m55fca07157ddc0dd) {
      return arg2_m55fca07157ddc0dd
         ? arg0_m55fca07157ddc0dd.spawnsPerWaveBeforeBonus[this.numGroups]
         : arg0_m55fca07157ddc0dd.spawnsPerWaveBeforeBonus[arg1_m55fca07157ddc0dd];
   }

   public void tick() {
      if (!this.isStopped()) {
         if (this.status == Raid.RaidStatus.ONGOING) {
            boolean local1_1_mb87eb78198293fc3 = this.active;
            this.active = this.level.hasChunkAt(this.center);
            if (this.level.getDifficulty() == Difficulty.PEACEFUL) {
               this.stop();
               return;
            }

            if (local1_1_mb87eb78198293fc3 != this.active) {
               this.raidEvent.setVisible(this.active);
            }

            if (!this.active) {
               return;
            }

            if (!this.level.isVillage(this.center)) {
               this.moveRaidCenterToNearbyVillageSection();
            }

            if (!this.level.isVillage(this.center)) {
               if (this.groupsSpawned > 0) {
                  this.status = Raid.RaidStatus.LOSS;
               } else {
                  this.stop();
               }
            }

            this.ticksActive++;
            if (this.ticksActive >= 48000L) {
               this.stop();
               return;
            }

            int local2_9_mb87eb78198293fc3 = this.getTotalRaidersAlive();
            if (local2_9_mb87eb78198293fc3 == 0 && this.hasMoreWaves()) {
               if (this.raidCooldownTicks <= 0) {
                  if (this.raidCooldownTicks == 0 && this.groupsSpawned > 0) {
                     this.raidCooldownTicks = 300;
                     this.raidEvent.setName(RAID_NAME_COMPONENT);
                     return;
                  }
               } else {
                  boolean local3_11_mb87eb78198293fc3 = this.waveSpawnPos.isPresent();
                  boolean local4_14_mb87eb78198293fc3 = !local3_11_mb87eb78198293fc3 && this.raidCooldownTicks % 5 == 0;
                  if (local3_11_mb87eb78198293fc3 && !this.level.isPositionEntityTicking(this.waveSpawnPos.get())) {
                     local4_14_mb87eb78198293fc3 = true;
                  }

                  if (local4_14_mb87eb78198293fc3) {
                     this.waveSpawnPos = this.getValidSpawnPos();
                  }

                  if (this.raidCooldownTicks == 300 || this.raidCooldownTicks % 20 == 0) {
                     this.updatePlayers();
                  }

                  this.raidCooldownTicks--;
                  this.raidEvent.setProgress(Mth.clamp((300 - this.raidCooldownTicks) / 300.0F, 0.0F, 1.0F));
               }
            }

            if (this.ticksActive % 20L == 0L) {
               this.updatePlayers();
               this.updateRaiders();
               if (local2_9_mb87eb78198293fc3 > 0) {
                  if (local2_9_mb87eb78198293fc3 <= 2) {
                     this.raidEvent
                        .setName(
                           RAID_NAME_COMPONENT.copy()
                              .append(" - ")
                              .append(Component.translatable("event.minecraft.raid.raiders_remaining", local2_9_mb87eb78198293fc3))
                        );
                  } else {
                     this.raidEvent.setName(RAID_NAME_COMPONENT);
                  }
               } else {
                  this.raidEvent.setName(RAID_NAME_COMPONENT);
               }
            }

            boolean local3_23_mb87eb78198293fc3 = false;
            int local4_24_mb87eb78198293fc3 = 0;

            while (this.shouldSpawnGroup()) {
               BlockPos local5_25_mb87eb78198293fc3 = this.waveSpawnPos.orElseGet(() -> this.findRandomSpawnPos(20));
               if (local5_25_mb87eb78198293fc3 != null) {
                  this.started = true;
                  this.spawnGroup(local5_25_mb87eb78198293fc3);
                  if (!local3_23_mb87eb78198293fc3) {
                     this.playSound(local5_25_mb87eb78198293fc3);
                     local3_23_mb87eb78198293fc3 = true;
                  }
               } else {
                  local4_24_mb87eb78198293fc3++;
               }

               if (local4_24_mb87eb78198293fc3 > 5) {
                  this.stop();
                  break;
               }
            }

            if (this.isStarted() && !this.hasMoreWaves() && local2_9_mb87eb78198293fc3 == 0) {
               if (this.postRaidTicks < 40) {
                  this.postRaidTicks++;
               } else {
                  this.status = Raid.RaidStatus.VICTORY;

                  for (UUID local6_32_mb87eb78198293fc3 : this.heroesOfTheVillage) {
                     Entity local7_33_mb87eb78198293fc3 = this.level.getEntity(local6_32_mb87eb78198293fc3);
                     if (local7_33_mb87eb78198293fc3 instanceof LivingEntity local8_34_mb87eb78198293fc3 && !local7_33_mb87eb78198293fc3.isSpectator()) {
                        local8_34_mb87eb78198293fc3.addEffect(
                           new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, 48000, this.raidOmenLevel - 1, false, false, true)
                        );
                        if (local8_34_mb87eb78198293fc3 instanceof ServerPlayer local9_35_mb87eb78198293fc3) {
                           local9_35_mb87eb78198293fc3.awardStat(Stats.RAID_WIN);
                           CriteriaTriggers.RAID_WIN.trigger(local9_35_mb87eb78198293fc3);
                        }
                     }
                  }
               }
            }

            this.setDirty();
         } else if (this.isOver()) {
            this.celebrationTicks++;
            if (this.celebrationTicks >= 600) {
               this.stop();
               return;
            }

            if (this.celebrationTicks % 20 == 0) {
               this.updatePlayers();
               this.raidEvent.setVisible(true);
               if (this.isVictory()) {
                  this.raidEvent.setProgress(0.0F);
                  this.raidEvent.setName(RAID_BAR_VICTORY_COMPONENT);
               } else {
                  this.raidEvent.setName(RAID_BAR_DEFEAT_COMPONENT);
               }
            }
         }
      }
   }

   @Nullable
   private BlockPos findRandomSpawnPos(int arg0_m8c6800be25e2bb54) {
      int local2_1_m8c6800be25e2bb54 = this.raidCooldownTicks / 20;
      float local3_2_m8c6800be25e2bb54 = 0.22F * local2_1_m8c6800be25e2bb54 - 0.24F;
      BlockPos.MutableBlockPos local4_3_m8c6800be25e2bb54 = new BlockPos.MutableBlockPos();
      float local5_4_m8c6800be25e2bb54 = this.level.random.nextFloat() * (float) (Math.PI * 2);

      for (int local6_5_m8c6800be25e2bb54 = 0; local6_5_m8c6800be25e2bb54 < arg0_m8c6800be25e2bb54; local6_5_m8c6800be25e2bb54++) {
         float local7_6_m8c6800be25e2bb54 = local5_4_m8c6800be25e2bb54 + (float) Math.PI * local6_5_m8c6800be25e2bb54 / 8.0F;
         int local8_7_m8c6800be25e2bb54 = this.center.getX()
            + Mth.floor(Mth.cos(local7_6_m8c6800be25e2bb54) * 32.0F * local3_2_m8c6800be25e2bb54)
            + this.level.random.nextInt(3) * Mth.floor(local3_2_m8c6800be25e2bb54);
         int local9_8_m8c6800be25e2bb54 = this.center.getZ()
            + Mth.floor(Mth.sin(local7_6_m8c6800be25e2bb54) * 32.0F * local3_2_m8c6800be25e2bb54)
            + this.level.random.nextInt(3) * Mth.floor(local3_2_m8c6800be25e2bb54);
         int local10_9_m8c6800be25e2bb54 = this.level.getHeight(Heightmap.Types.WORLD_SURFACE, local8_7_m8c6800be25e2bb54, local9_8_m8c6800be25e2bb54);
         if (Mth.abs(local10_9_m8c6800be25e2bb54 - this.center.getY()) <= 96) {
            local4_3_m8c6800be25e2bb54.set(local8_7_m8c6800be25e2bb54, local10_9_m8c6800be25e2bb54, local9_8_m8c6800be25e2bb54);
            if (!this.level.isVillage(local4_3_m8c6800be25e2bb54) || local2_1_m8c6800be25e2bb54 <= 7) {
               int local11_11_m8c6800be25e2bb54 = 10;
               if (this.level
                     .hasChunksAt(
                        local4_3_m8c6800be25e2bb54.getX() - 10,
                        local4_3_m8c6800be25e2bb54.getZ() - 10,
                        local4_3_m8c6800be25e2bb54.getX() + 10,
                        local4_3_m8c6800be25e2bb54.getZ() + 10
                     )
                  && this.level.isPositionEntityTicking(local4_3_m8c6800be25e2bb54)
                  && (
                     RAVAGER_SPAWN_PLACEMENT_TYPE.isSpawnPositionOk(this.level, local4_3_m8c6800be25e2bb54, EntityType.RAVAGER)
                        || this.level.getBlockState(local4_3_m8c6800be25e2bb54.below()).is(Blocks.SNOW)
                           && this.level.getBlockState(local4_3_m8c6800be25e2bb54).isAir()
                  )) {
                  return local4_3_m8c6800be25e2bb54;
               }
            }
         }
      }

      return null;
   }

   public void addHeroOfTheVillage(Entity arg0_mec13f0f0ec792075) {
      this.heroesOfTheVillage.add(arg0_mec13f0f0ec792075.getUUID());
   }

   public CompoundTag save(CompoundTag arg0_mb9c8bbe87105e576) {
      arg0_mb9c8bbe87105e576.putInt("Id", this.id);
      arg0_mb9c8bbe87105e576.putBoolean("Started", this.started);
      arg0_mb9c8bbe87105e576.putBoolean("Active", this.active);
      arg0_mb9c8bbe87105e576.putLong("TicksActive", this.ticksActive);
      arg0_mb9c8bbe87105e576.putInt("BadOmenLevel", this.raidOmenLevel);
      arg0_mb9c8bbe87105e576.putInt("GroupsSpawned", this.groupsSpawned);
      arg0_mb9c8bbe87105e576.putInt("PreRaidTicks", this.raidCooldownTicks);
      arg0_mb9c8bbe87105e576.putInt("PostRaidTicks", this.postRaidTicks);
      arg0_mb9c8bbe87105e576.putFloat("TotalHealth", this.totalHealth);
      arg0_mb9c8bbe87105e576.putInt("NumGroups", this.numGroups);
      arg0_mb9c8bbe87105e576.putString("Status", this.status.getName());
      arg0_mb9c8bbe87105e576.putInt("CX", this.center.getX());
      arg0_mb9c8bbe87105e576.putInt("CY", this.center.getY());
      arg0_mb9c8bbe87105e576.putInt("CZ", this.center.getZ());
      ListTag local2_1_mb9c8bbe87105e576 = new ListTag();

      for (UUID local4_3_mb9c8bbe87105e576 : this.heroesOfTheVillage) {
         local2_1_mb9c8bbe87105e576.add(NbtUtils.createUUID(local4_3_mb9c8bbe87105e576));
      }

      arg0_mb9c8bbe87105e576.put("HeroesOfTheVillage", local2_1_mb9c8bbe87105e576);
      return arg0_mb9c8bbe87105e576;
   }

   public Set<Raider> getAllRaiders() {
      Set<Raider> local1_1_m260bcad5fc1a604f = Sets.newHashSet();

      for (Set<Raider> local3_3_m260bcad5fc1a604f : this.groupRaiderMap.values()) {
         local1_1_m260bcad5fc1a604f.addAll(local3_3_m260bcad5fc1a604f);
      }

      return local1_1_m260bcad5fc1a604f;
   }

   public boolean isBetweenWaves() {
      return this.hasFirstWaveSpawned() && this.getTotalRaidersAlive() == 0 && this.raidCooldownTicks > 0;
   }

   private void spawnGroup(BlockPos arg0_m25612dcb4fd0da0f) {
      boolean local2_1_m25612dcb4fd0da0f = false;
      int local3_2_m25612dcb4fd0da0f = this.groupsSpawned + 1;
      this.totalHealth = 0.0F;
      DifficultyInstance local4_3_m25612dcb4fd0da0f = this.level.getCurrentDifficultyAt(arg0_m25612dcb4fd0da0f);
      boolean local5_4_m25612dcb4fd0da0f = this.shouldSpawnBonusGroup();

      for (Raid.RaiderType local9_6_m25612dcb4fd0da0f : Raid.RaiderType.VALUES) {
         int local10_7_m25612dcb4fd0da0f = this.getDefaultNumSpawns(local9_6_m25612dcb4fd0da0f, local3_2_m25612dcb4fd0da0f, local5_4_m25612dcb4fd0da0f)
            + this.getPotentialBonusSpawns(
               local9_6_m25612dcb4fd0da0f, this.random, local3_2_m25612dcb4fd0da0f, local4_3_m25612dcb4fd0da0f, local5_4_m25612dcb4fd0da0f
            );
         int local11_8_m25612dcb4fd0da0f = 0;

         for (int local12_9_m25612dcb4fd0da0f = 0; local12_9_m25612dcb4fd0da0f < local10_7_m25612dcb4fd0da0f; local12_9_m25612dcb4fd0da0f++) {
            Raider local13_10_m25612dcb4fd0da0f = local9_6_m25612dcb4fd0da0f.entityType.create(this.level, EntitySpawnReason.EVENT);
            if (local13_10_m25612dcb4fd0da0f == null) {
               break;
            }

            if (!local2_1_m25612dcb4fd0da0f && local13_10_m25612dcb4fd0da0f.canBeLeader()) {
               local13_10_m25612dcb4fd0da0f.setPatrolLeader(true);
               this.setLeader(local3_2_m25612dcb4fd0da0f, local13_10_m25612dcb4fd0da0f);
               local2_1_m25612dcb4fd0da0f = true;
            }

            this.joinRaid(local3_2_m25612dcb4fd0da0f, local13_10_m25612dcb4fd0da0f, arg0_m25612dcb4fd0da0f, false);
            if (local9_6_m25612dcb4fd0da0f.entityType == EntityType.RAVAGER) {
               Raider local14_13_m25612dcb4fd0da0f = null;
               if (local3_2_m25612dcb4fd0da0f == this.getNumGroups(Difficulty.NORMAL)) {
                  local14_13_m25612dcb4fd0da0f = EntityType.PILLAGER.create(this.level, EntitySpawnReason.EVENT);
               } else if (local3_2_m25612dcb4fd0da0f >= this.getNumGroups(Difficulty.HARD)) {
                  if (local11_8_m25612dcb4fd0da0f == 0) {
                     local14_13_m25612dcb4fd0da0f = EntityType.EVOKER.create(this.level, EntitySpawnReason.EVENT);
                  } else {
                     local14_13_m25612dcb4fd0da0f = EntityType.VINDICATOR.create(this.level, EntitySpawnReason.EVENT);
                  }
               }

               local11_8_m25612dcb4fd0da0f++;
               if (local14_13_m25612dcb4fd0da0f != null) {
                  this.joinRaid(local3_2_m25612dcb4fd0da0f, local14_13_m25612dcb4fd0da0f, arg0_m25612dcb4fd0da0f, false);
                  local14_13_m25612dcb4fd0da0f.moveTo(arg0_m25612dcb4fd0da0f, 0.0F, 0.0F);
                  local14_13_m25612dcb4fd0da0f.startRiding(local13_10_m25612dcb4fd0da0f);
               }
            }
         }
      }

      this.waveSpawnPos = Optional.empty();
      this.groupsSpawned++;
      this.updateBossbar();
      this.setDirty();
   }

   public int getGroupsSpawned() {
      return this.groupsSpawned;
   }

   public int getTotalRaidersAlive() {
      return this.groupRaiderMap.values().stream().mapToInt(Set::size).sum();
   }

   @Nullable
   public Raider getLeader(int arg0_m623a4e2e3fdc454b) {
      return this.groupToLeaderMap.get(arg0_m623a4e2e3fdc454b);
   }

   public Level getLevel() {
      return this.level;
   }

   private boolean hasBonusWave() {
      return this.raidOmenLevel > 1;
   }

   public boolean isLoss() {
      return this.status == Raid.RaidStatus.LOSS;
   }

   public void joinRaid(int arg0_m1dbbe6dbf21b254f, Raider arg1_m1dbbe6dbf21b254f, @Nullable BlockPos arg2_m1dbbe6dbf21b254f, boolean arg3_m1dbbe6dbf21b254f) {
      boolean local5_1_m1dbbe6dbf21b254f = this.addWaveMob(arg0_m1dbbe6dbf21b254f, arg1_m1dbbe6dbf21b254f);
      if (local5_1_m1dbbe6dbf21b254f) {
         arg1_m1dbbe6dbf21b254f.setCurrentRaid(this);
         arg1_m1dbbe6dbf21b254f.setWave(arg0_m1dbbe6dbf21b254f);
         arg1_m1dbbe6dbf21b254f.setCanJoinRaid(true);
         arg1_m1dbbe6dbf21b254f.setTicksOutsideRaid(0);
         if (!arg3_m1dbbe6dbf21b254f && arg2_m1dbbe6dbf21b254f != null) {
            arg1_m1dbbe6dbf21b254f.setPos(arg2_m1dbbe6dbf21b254f.getX() + 0.5, arg2_m1dbbe6dbf21b254f.getY() + 1.0, arg2_m1dbbe6dbf21b254f.getZ() + 0.5);
            arg1_m1dbbe6dbf21b254f.finalizeSpawn(this.level, this.level.getCurrentDifficultyAt(arg2_m1dbbe6dbf21b254f), EntitySpawnReason.EVENT, null);
            arg1_m1dbbe6dbf21b254f.applyRaidBuffs(this.level, arg0_m1dbbe6dbf21b254f, false);
            arg1_m1dbbe6dbf21b254f.setOnGround(true);
            this.level.addFreshEntityWithPassengers(arg1_m1dbbe6dbf21b254f);
         }
      }
   }

   private void moveRaidCenterToNearbyVillageSection() {
      Stream<SectionPos> local1_1_m8aee0fe7548183c8 = SectionPos.cube(SectionPos.of(this.center), 2);
      local1_1_m8aee0fe7548183c8.filter(this.level::isVillage)
         .map(SectionPos::center)
         .min(Comparator.comparingDouble(arg0_m286651f7eda5baff -> arg0_m286651f7eda5baff.distSqr(this.center)))
         .ifPresent(this::setCenter);
   }

   enum RaidStatus {
      ONGOING,
      VICTORY,
      LOSS,
      STOPPED;

      private static final Raid.RaidStatus[] VALUES = values();

      static Raid.RaidStatus getByName(String var0) {
         for (Raid.RaidStatus var4 : VALUES) {
            if (var0.equalsIgnoreCase(var4.name())) {
               return var4;
            }
         }

         return ONGOING;
      }

      public String getName() {
         return this.name().toLowerCase(Locale.ROOT);
      }
   }

   enum RaiderType {
      VINDICATOR(EntityType.VINDICATOR, new int[]{0, 0, 2, 0, 1, 4, 2, 5}),
      EVOKER(EntityType.EVOKER, new int[]{0, 0, 0, 0, 0, 1, 1, 2}),
      PILLAGER(EntityType.PILLAGER, new int[]{0, 4, 3, 3, 4, 4, 4, 2}),
      WITCH(EntityType.WITCH, new int[]{0, 0, 0, 0, 3, 0, 0, 1}),
      RAVAGER(EntityType.RAVAGER, new int[]{0, 0, 0, 1, 0, 1, 0, 2});

      static final Raid.RaiderType[] VALUES = values();
      final EntityType<? extends Raider> entityType;
      final int[] spawnsPerWaveBeforeBonus;

      RaiderType(EntityType<? extends Raider> var3, int[] var4) {
         this.entityType = var3;
         this.spawnsPerWaveBeforeBonus = var4;
      }
   }
}

package net.minecraft.world.entity.raid;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PathfindToRaidGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

public abstract class Raider extends PatrollingMonster {
   protected static final EntityDataAccessor<Boolean> IS_CELEBRATING = SynchedEntityData.defineId(Raider.class, EntityDataSerializers.BOOLEAN);
   static final Predicate<ItemEntity> ALLOWED_ITEMS = arg0_mfa73fa6ccc15a7a9 -> !arg0_mfa73fa6ccc15a7a9.hasPickUpDelay()
      && arg0_mfa73fa6ccc15a7a9.isAlive()
      && ItemStack.matches(
         arg0_mfa73fa6ccc15a7a9.getItem(), Raid.getOminousBannerInstance(arg0_mfa73fa6ccc15a7a9.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN))
      );
   @Nullable
   protected Raid raid;
   private int wave;
   private boolean canJoinRaid;
   private int ticksOutsideRaid;

   @Override
   protected void pickUpItem(ServerLevel arg0_m7efd8be3673f79b2, ItemEntity arg1_m7efd8be3673f79b2) {
      ItemStack local3_1_m7efd8be3673f79b2 = arg1_m7efd8be3673f79b2.getItem();
      boolean local4_4_m7efd8be3673f79b2 = this.hasActiveRaid() && this.getCurrentRaid().getLeader(this.getWave()) != null;
      if (this.hasActiveRaid()
         && !local4_4_m7efd8be3673f79b2
         && ItemStack.matches(local3_1_m7efd8be3673f79b2, Raid.getOminousBannerInstance(this.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN)))) {
         EquipmentSlot local5_5_m7efd8be3673f79b2 = EquipmentSlot.HEAD;
         ItemStack local6_6_m7efd8be3673f79b2 = this.getItemBySlot(local5_5_m7efd8be3673f79b2);
         double local7_7_m7efd8be3673f79b2 = this.getEquipmentDropChance(local5_5_m7efd8be3673f79b2);
         if (!local6_6_m7efd8be3673f79b2.isEmpty() && Math.max(this.random.nextFloat() - 0.1F, 0.0F) < local7_7_m7efd8be3673f79b2) {
            this.spawnAtLocation(arg0_m7efd8be3673f79b2, local6_6_m7efd8be3673f79b2);
         }

         this.onItemPickup(arg1_m7efd8be3673f79b2);
         this.setItemSlot(local5_5_m7efd8be3673f79b2, local3_1_m7efd8be3673f79b2);
         this.take(arg1_m7efd8be3673f79b2, local3_1_m7efd8be3673f79b2.getCount());
         arg1_m7efd8be3673f79b2.discard();
         this.getCurrentRaid().setLeader(this.getWave(), this);
         this.setPatrolLeader(true);
      } else {
         super.pickUpItem(arg0_m7efd8be3673f79b2, arg1_m7efd8be3673f79b2);
      }
   }

   public boolean isCelebrating() {
      return this.entityData.get(IS_CELEBRATING);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mcf351d479fc61576) {
      super.defineSynchedData(arg0_mcf351d479fc61576);
      arg0_mcf351d479fc61576.define(IS_CELEBRATING, false);
   }

   @Override
   public void die(DamageSource arg0_m5d5b9e1b93fecc6c) {
      if (this.level() instanceof ServerLevel) {
         Entity local2_1_m5d5b9e1b93fecc6c = arg0_m5d5b9e1b93fecc6c.getEntity();
         Raid local3_2_m5d5b9e1b93fecc6c = this.getCurrentRaid();
         if (local3_2_m5d5b9e1b93fecc6c != null) {
            if (this.isPatrolLeader()) {
               local3_2_m5d5b9e1b93fecc6c.removeLeader(this.getWave());
            }

            if (local2_1_m5d5b9e1b93fecc6c != null && local2_1_m5d5b9e1b93fecc6c.getType() == EntityType.PLAYER) {
               local3_2_m5d5b9e1b93fecc6c.addHeroOfTheVillage(local2_1_m5d5b9e1b93fecc6c);
            }

            local3_2_m5d5b9e1b93fecc6c.removeFromRaid(this, false);
         }
      }

      super.die(arg0_m5d5b9e1b93fecc6c);
   }

   public void setWave(int arg0_m5f0817aa9dc4f9df) {
      this.wave = arg0_m5f0817aa9dc4f9df;
   }

   public void setCelebrating(boolean arg0_mb123cc21eeafca1e) {
      this.entityData.set(IS_CELEBRATING, arg0_mb123cc21eeafca1e);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m0856ce1da528e8c0,
      DifficultyInstance arg1_m0856ce1da528e8c0,
      EntitySpawnReason arg2_m0856ce1da528e8c0,
      @Nullable SpawnGroupData arg3_m0856ce1da528e8c0
   ) {
      this.setCanJoinRaid(this.getType() != EntityType.WITCH || arg2_m0856ce1da528e8c0 != EntitySpawnReason.NATURAL);
      return super.finalizeSpawn(arg0_m0856ce1da528e8c0, arg1_m0856ce1da528e8c0, arg2_m0856ce1da528e8c0, arg3_m0856ce1da528e8c0);
   }

   @Override
   public boolean requiresCustomPersistence() {
      return super.requiresCustomPersistence() || this.getCurrentRaid() != null;
   }

   public abstract SoundEvent getCelebrateSound();

   public boolean hasRaid() {
      return this.level() instanceof ServerLevel local1_1_m8956e92d278c79e8
         ? this.getCurrentRaid() != null || local1_1_m8956e92d278c79e8.getRaidAt(this.blockPosition()) != null
         : false;
   }

   public void setCanJoinRaid(boolean arg0_m1154c61943b8a8dd) {
      this.canJoinRaid = arg0_m1154c61943b8a8dd;
   }

   @Override
   protected void updateNoActionTime() {
      this.noActionTime += 2;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_md104215c3ed3dbf0) {
      super.readAdditionalSaveData(arg0_md104215c3ed3dbf0);
      this.wave = arg0_md104215c3ed3dbf0.getInt("Wave");
      this.canJoinRaid = arg0_md104215c3ed3dbf0.getBoolean("CanJoinRaid");
      if (arg0_md104215c3ed3dbf0.contains("RaidId", 3)) {
         if (this.level() instanceof ServerLevel) {
            this.raid = ((ServerLevel)this.level()).getRaids().get(arg0_md104215c3ed3dbf0.getInt("RaidId"));
         }

         if (this.raid != null) {
            this.raid.addWaveMob(this.wave, this, false);
            if (this.isPatrolLeader()) {
               this.raid.setLeader(this.wave, this);
            }
         }
      }
   }

   public void setCurrentRaid(@Nullable Raid arg0_m7e33775cc1363ef2) {
      this.raid = arg0_m7e33775cc1363ef2;
   }

   public abstract void applyRaidBuffs(ServerLevel var1, int var2, boolean var3);

   @Override
   public boolean removeWhenFarAway(double arg0_m20afb57d389a071a) {
      return this.getCurrentRaid() == null ? super.removeWhenFarAway(arg0_m20afb57d389a071a) : false;
   }

   public boolean canJoinRaid() {
      return this.canJoinRaid;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new Raider.ObtainRaidLeaderBannerGoal<>(this));
      this.goalSelector.addGoal(3, new PathfindToRaidGoal<>(this));
      this.goalSelector.addGoal(4, new Raider.RaiderMoveThroughVillageGoal(this, 1.05F, 1));
      this.goalSelector.addGoal(5, new Raider.RaiderCelebration(this));
   }

   public boolean isCaptain() {
      ItemStack local1_1_m33ffd68c9e8edab6 = this.getItemBySlot(EquipmentSlot.HEAD);
      boolean local2_4_m33ffd68c9e8edab6 = !local1_1_m33ffd68c9e8edab6.isEmpty()
         && ItemStack.matches(local1_1_m33ffd68c9e8edab6, Raid.getOminousBannerInstance(this.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN)));
      boolean local3_5_m33ffd68c9e8edab6 = this.isPatrolLeader();
      return local2_4_m33ffd68c9e8edab6 && local3_5_m33ffd68c9e8edab6;
   }

   @Override
   public void aiStep() {
      if (this.level() instanceof ServerLevel && this.isAlive()) {
         Raid local1_1_m3c3785625e187c57 = this.getCurrentRaid();
         if (this.canJoinRaid()) {
            if (local1_1_m3c3785625e187c57 == null) {
               if (this.level().getGameTime() % 20L == 0L) {
                  Raid local2_2_m3c3785625e187c57 = ((ServerLevel)this.level()).getRaidAt(this.blockPosition());
                  if (local2_2_m3c3785625e187c57 != null && Raids.canJoinRaid(this, local2_2_m3c3785625e187c57)) {
                     local2_2_m3c3785625e187c57.joinRaid(local2_2_m3c3785625e187c57.getGroupsSpawned(), this, null, true);
                  }
               }
            } else {
               LivingEntity local2_5_m3c3785625e187c57 = this.getTarget();
               if (local2_5_m3c3785625e187c57 != null
                  && (local2_5_m3c3785625e187c57.getType() == EntityType.PLAYER || local2_5_m3c3785625e187c57.getType() == EntityType.IRON_GOLEM)) {
                  this.noActionTime = 0;
               }
            }
         }
      }

      super.aiStep();
   }

   public int getTicksOutsideRaid() {
      return this.ticksOutsideRaid;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_md2085573ecc413db) {
      super.addAdditionalSaveData(arg0_md2085573ecc413db);
      arg0_md2085573ecc413db.putInt("Wave", this.wave);
      arg0_md2085573ecc413db.putBoolean("CanJoinRaid", this.canJoinRaid);
      if (this.raid != null) {
         arg0_md2085573ecc413db.putInt("RaidId", this.raid.getId());
      }
   }

   @Override
   public boolean canJoinPatrol() {
      return !this.hasActiveRaid();
   }

   public boolean hasActiveRaid() {
      return this.getCurrentRaid() != null && this.getCurrentRaid().isActive();
   }

   public void setTicksOutsideRaid(int arg0_ma72fa06260c37473) {
      this.ticksOutsideRaid = arg0_ma72fa06260c37473;
   }

   protected Raider(EntityType<? extends Raider> arg0_me39cc45b301db3fb, Level arg1_me39cc45b301db3fb) {
      super(arg0_me39cc45b301db3fb, arg1_me39cc45b301db3fb);
   }

   @Nullable
   public Raid getCurrentRaid() {
      return this.raid;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m6f76c095c61ccac1, DamageSource arg1_m6f76c095c61ccac1, float arg2_m6f76c095c61ccac1) {
      if (this.hasActiveRaid()) {
         this.getCurrentRaid().updateBossbar();
      }

      return super.hurtServer(arg0_m6f76c095c61ccac1, arg1_m6f76c095c61ccac1, arg2_m6f76c095c61ccac1);
   }

   public int getWave() {
      return this.wave;
   }

   protected static class HoldGroundAttackGoal extends Goal {
      private final Raider mob;
      private final float hostileRadiusSqr;
      public final TargetingConditions shoutTargeting = TargetingConditions.forNonCombat().range(8.0).ignoreLineOfSight().ignoreInvisibilityTesting();

      @Override
      public void start() {
         super.start();
         this.mob.getNavigation().stop();

         for (Raider local2_2_m7687397a0f1e2c77 : getServerLevel(this.mob)
            .getNearbyEntities(Raider.class, this.shoutTargeting, this.mob, this.mob.getBoundingBox().inflate(8.0, 8.0, 8.0))) {
            local2_2_m7687397a0f1e2c77.setTarget(this.mob.getTarget());
         }
      }

      public HoldGroundAttackGoal(AbstractIllager arg0_mad1375b145efd02d, float arg1_mad1375b145efd02d) {
         this.mob = arg0_mad1375b145efd02d;
         this.hostileRadiusSqr = arg1_mad1375b145efd02d * arg1_mad1375b145efd02d;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void tick() {
         LivingEntity local1_1_mcc5ca2c04d41398f = this.mob.getTarget();
         if (local1_1_mcc5ca2c04d41398f != null) {
            if (this.mob.distanceToSqr(local1_1_mcc5ca2c04d41398f) > this.hostileRadiusSqr) {
               this.mob.getLookControl().setLookAt(local1_1_mcc5ca2c04d41398f, 30.0F, 30.0F);
               if (this.mob.random.nextInt(50) == 0) {
                  this.mob.playAmbientSound();
               }
            } else {
               this.mob.setAggressive(true);
            }

            super.tick();
         }
      }

      @Override
      public void stop() {
         super.stop();
         LivingEntity local1_1_m6b0aa4e647222b16 = this.mob.getTarget();
         if (local1_1_m6b0aa4e647222b16 != null) {
            for (Raider local3_3_m6b0aa4e647222b16 : getServerLevel(this.mob)
               .getNearbyEntities(Raider.class, this.shoutTargeting, this.mob, this.mob.getBoundingBox().inflate(8.0, 8.0, 8.0))) {
               local3_3_m6b0aa4e647222b16.setTarget(local1_1_m6b0aa4e647222b16);
               local3_3_m6b0aa4e647222b16.setAggressive(true);
            }

            this.mob.setAggressive(true);
         }
      }

      @Override
      public boolean canUse() {
         LivingEntity local1_1_mb0c0f0af71de3c97 = this.mob.getLastHurtByMob();
         return this.mob.getCurrentRaid() == null
            && this.mob.isPatrolling()
            && this.mob.getTarget() != null
            && !this.mob.isAggressive()
            && (local1_1_mb0c0f0af71de3c97 == null || local1_1_mb0c0f0af71de3c97.getType() != EntityType.PLAYER);
      }
   }

   public class ObtainRaidLeaderBannerGoal<T extends Raider> extends Goal {
      private final T mob;
      private Int2LongOpenHashMap unreachableBannerCache = new Int2LongOpenHashMap();
      @Nullable
      private Path pathToBanner;
      @Nullable
      private ItemEntity pursuedBannerItemEntity;

      @Override
      public boolean canContinueToUse() {
         if (this.pursuedBannerItemEntity == null || this.pathToBanner == null) {
            return false;
         } else if (this.pursuedBannerItemEntity.isRemoved()) {
            return false;
         } else {
            return this.pathToBanner.isDone() ? false : !this.cannotPickUpBanner();
         }
      }

      @Override
      public boolean canUse() {
         if (this.cannotPickUpBanner()) {
            return false;
         }

         Int2LongOpenHashMap local1_2_m12c0bc4801578665 = new Int2LongOpenHashMap();
         double local2_3_m12c0bc4801578665 = Raider.this.getAttributeValue(Attributes.FOLLOW_RANGE);

         for (ItemEntity local5_5_m12c0bc4801578665 : this.mob
            .level()
            .getEntitiesOfClass(
               ItemEntity.class, this.mob.getBoundingBox().inflate(local2_3_m12c0bc4801578665, 8.0, local2_3_m12c0bc4801578665), Raider.ALLOWED_ITEMS
            )) {
            long local6_6_m12c0bc4801578665 = this.unreachableBannerCache.getOrDefault(local5_5_m12c0bc4801578665.getId(), Long.MIN_VALUE);
            if (Raider.this.level().getGameTime() < local6_6_m12c0bc4801578665) {
               local1_2_m12c0bc4801578665.put(local5_5_m12c0bc4801578665.getId(), local6_6_m12c0bc4801578665);
            } else {
               Path local8_8_m12c0bc4801578665 = this.mob.getNavigation().createPath(local5_5_m12c0bc4801578665, 1);
               if (local8_8_m12c0bc4801578665 != null && local8_8_m12c0bc4801578665.canReach()) {
                  this.pathToBanner = local8_8_m12c0bc4801578665;
                  this.pursuedBannerItemEntity = local5_5_m12c0bc4801578665;
                  return true;
               }

               local1_2_m12c0bc4801578665.put(local5_5_m12c0bc4801578665.getId(), Raider.this.level().getGameTime() + 600L);
            }
         }

         this.unreachableBannerCache = local1_2_m12c0bc4801578665;
         return false;
      }

      private boolean cannotPickUpBanner() {
         if (!this.mob.hasActiveRaid()) {
            return true;
         }

         if (this.mob.getCurrentRaid().isOver()) {
            return true;
         }

         if (!this.mob.canBeLeader()) {
            return true;
         }

         if (ItemStack.matches(
            this.mob.getItemBySlot(EquipmentSlot.HEAD), Raid.getOminousBannerInstance(this.mob.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN))
         )) {
            return true;
         }

         Raider local1_5_mf2f54f62b1af5073 = Raider.this.raid.getLeader(this.mob.getWave());
         return local1_5_mf2f54f62b1af5073 != null && local1_5_mf2f54f62b1af5073.isAlive();
      }

      @Override
      public void tick() {
         if (this.pursuedBannerItemEntity != null && this.pursuedBannerItemEntity.closerThan(this.mob, 1.414)) {
            this.mob.pickUpItem(getServerLevel(Raider.this.level()), this.pursuedBannerItemEntity);
         }
      }

      @Override
      public void start() {
         this.mob.getNavigation().moveTo(this.pathToBanner, 1.15F);
      }

      @Override
      public void stop() {
         this.pathToBanner = null;
         this.pursuedBannerItemEntity = null;
      }

      public ObtainRaidLeaderBannerGoal(T arg1_m31e6edc6da001520) {
         this.mob = arg1_m31e6edc6da001520;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
   }

   public class RaiderCelebration extends Goal {
      private final Raider mob;

      RaiderCelebration(Raider var2) {
         this.mob = var2;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public void start() {
         this.mob.setCelebrating(true);
         super.start();
      }

      @Override
      public boolean canUse() {
         Raid var1 = this.mob.getCurrentRaid();
         return this.mob.isAlive() && this.mob.getTarget() == null && var1 != null && var1.isLoss();
      }

      @Override
      public void tick() {
         if (!this.mob.isSilent() && this.mob.random.nextInt(this.adjustedTickDelay(100)) == 0) {
            Raider.this.makeSound(Raider.this.getCelebrateSound());
         }

         if (!this.mob.isPassenger() && this.mob.random.nextInt(this.adjustedTickDelay(50)) == 0) {
            this.mob.getJumpControl().jump();
         }

         super.tick();
      }

      @Override
      public void stop() {
         this.mob.setCelebrating(false);
         super.stop();
      }
   }

   static class RaiderMoveThroughVillageGoal extends Goal {
      private final Raider raider;
      private final double speedModifier;
      private BlockPos poiPos;
      private final List<BlockPos> visited = Lists.newArrayList();
      private final int distanceToPoi;
      private boolean stuck;

      @Override
      public boolean canUse() {
         this.updateVisited();
         return this.isValidRaid() && this.hasSuitablePoi() && this.raider.getTarget() == null;
      }

      private void updateVisited() {
         if (this.visited.size() > 2) {
            this.visited.remove(0);
         }
      }

      @Override
      public void tick() {
         if (this.raider.getNavigation().isDone()) {
            Vec3 local1_1_med9fb6517de05f0e = Vec3.atBottomCenterOf(this.poiPos);
            Vec3 local2_2_med9fb6517de05f0e = DefaultRandomPos.getPosTowards(this.raider, 16, 7, local1_1_med9fb6517de05f0e, (float) (Math.PI / 10));
            if (local2_2_med9fb6517de05f0e == null) {
               local2_2_med9fb6517de05f0e = DefaultRandomPos.getPosTowards(this.raider, 8, 7, local1_1_med9fb6517de05f0e, (float) (Math.PI / 2));
            }

            if (local2_2_med9fb6517de05f0e == null) {
               this.stuck = true;
               return;
            }

            this.raider.getNavigation().moveTo(local2_2_med9fb6517de05f0e.x, local2_2_med9fb6517de05f0e.y, local2_2_med9fb6517de05f0e.z, this.speedModifier);
         }
      }

      private boolean hasNotVisited(BlockPos arg0_m7089b68067fefc27) {
         for (BlockPos local3_2_m7089b68067fefc27 : this.visited) {
            if (Objects.equals(arg0_m7089b68067fefc27, local3_2_m7089b68067fefc27)) {
               return false;
            }
         }

         return true;
      }

      private boolean hasSuitablePoi() {
         ServerLevel local1_1_m78c1dcc002f4f279 = (ServerLevel)this.raider.level();
         BlockPos local2_2_m78c1dcc002f4f279 = this.raider.blockPosition();
         Optional<BlockPos> local3_3_m78c1dcc002f4f279 = local1_1_m78c1dcc002f4f279.getPoiManager()
            .getRandom(
               arg0_m485d7286f1ffc329 -> arg0_m485d7286f1ffc329.is(PoiTypes.HOME),
               this::hasNotVisited,
               PoiManager.Occupancy.ANY,
               local2_2_m78c1dcc002f4f279,
               48,
               this.raider.random
            );
         if (local3_3_m78c1dcc002f4f279.isEmpty()) {
            return false;
         }

         this.poiPos = local3_3_m78c1dcc002f4f279.get().immutable();
         return true;
      }

      @Override
      public void stop() {
         if (this.poiPos.closerToCenterThan(this.raider.position(), this.distanceToPoi)) {
            this.visited.add(this.poiPos);
         }
      }

      public RaiderMoveThroughVillageGoal(Raider arg0_m11b9a99bb2fdfd06, double arg1_m11b9a99bb2fdfd06, int arg2_m11b9a99bb2fdfd06) {
         this.raider = arg0_m11b9a99bb2fdfd06;
         this.speedModifier = arg1_m11b9a99bb2fdfd06;
         this.distanceToPoi = arg2_m11b9a99bb2fdfd06;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      private boolean isValidRaid() {
         return this.raider.hasActiveRaid() && !this.raider.getCurrentRaid().isOver();
      }

      @Override
      public boolean canContinueToUse() {
         return this.raider.getNavigation().isDone()
            ? false
            : this.raider.getTarget() == null
               && !this.poiPos.closerToCenterThan(this.raider.position(), this.raider.getBbWidth() + this.distanceToPoi)
               && !this.stuck;
      }

      @Override
      public void start() {
         super.start();
         this.raider.setNoActionTime(0);
         this.raider.getNavigation().moveTo(this.poiPos.getX(), this.poiPos.getY(), this.poiPos.getZ(), this.speedModifier);
         this.stuck = false;
      }
   }
}

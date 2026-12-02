package net.minecraft.world.entity;

import com.google.common.annotations.VisibleForTesting;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public abstract class AgeableMob extends PathfinderMob {
   private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);
   public static final int BABY_START_AGE = -24000;
   private static final int FORCED_AGE_PARTICLE_TICKS = 40;
   protected int age;
   protected int forcedAge;
   protected int forcedAgeTimer;

   @VisibleForTesting
   public int getForcedAge() {
      return this.forcedAge;
   }

   public void ageUp(int arg0_m200bfb47ee4c1514, boolean arg1_m200bfb47ee4c1514) {
      int local3_1_m200bfb47ee4c1514 = this.getAge();
      local3_1_m200bfb47ee4c1514 += arg0_m200bfb47ee4c1514 * 20;
      if (local3_1_m200bfb47ee4c1514 > 0) {
         local3_1_m200bfb47ee4c1514 = 0;
      }

      int local4_3_m200bfb47ee4c1514 = local3_1_m200bfb47ee4c1514 - local3_1_m200bfb47ee4c1514;
      this.setAge(local3_1_m200bfb47ee4c1514);
      if (arg1_m200bfb47ee4c1514) {
         this.forcedAge += local4_3_m200bfb47ee4c1514;
         if (this.forcedAgeTimer == 0) {
            this.forcedAgeTimer = 40;
         }
      }

      if (this.getAge() == 0) {
         this.setAge(this.forcedAge);
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide) {
         if (this.forcedAgeTimer > 0) {
            if (this.forcedAgeTimer % 4 == 0) {
               this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
            }

            this.forcedAgeTimer--;
         }
      } else if (this.isAlive()) {
         int local1_3_m290b1d063f114329 = this.getAge();
         if (local1_3_m290b1d063f114329 < 0) {
            this.setAge(++local1_3_m290b1d063f114329);
         } else if (local1_3_m290b1d063f114329 > 0) {
            this.setAge(--local1_3_m290b1d063f114329);
         }
      }
   }

   public int getAge() {
      if (this.level().isClientSide) {
         return this.entityData.get(DATA_BABY_ID) ? -1 : 1;
      } else {
         return this.age;
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m024e0eb71812a3cd) {
      super.defineSynchedData(arg0_m024e0eb71812a3cd);
      arg0_m024e0eb71812a3cd.define(DATA_BABY_ID, false);
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m738c148755608f03,
      DifficultyInstance arg1_m738c148755608f03,
      EntitySpawnReason arg2_m738c148755608f03,
      @Nullable SpawnGroupData arg3_m738c148755608f03
   ) {
      if (arg3_m738c148755608f03 == null) {
         arg3_m738c148755608f03 = new AgeableMob.AgeableMobGroupData(true);
      }

      AgeableMob.AgeableMobGroupData local5_2_m738c148755608f03 = (AgeableMob.AgeableMobGroupData)arg3_m738c148755608f03;
      if (local5_2_m738c148755608f03.isShouldSpawnBaby()
         && local5_2_m738c148755608f03.getGroupSize() > 0
         && arg0_m738c148755608f03.getRandom().nextFloat() <= local5_2_m738c148755608f03.getBabySpawnChance()) {
         this.setAge(-24000);
      }

      local5_2_m738c148755608f03.increaseGroupSizeByOne();
      return super.finalizeSpawn(arg0_m738c148755608f03, arg1_m738c148755608f03, arg2_m738c148755608f03, arg3_m738c148755608f03);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m17a5dc3f7076c38b) {
      if (DATA_BABY_ID.equals(arg0_m17a5dc3f7076c38b)) {
         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(arg0_m17a5dc3f7076c38b);
   }

   public void setAge(int arg0_mef1b904a49abc0ca) {
      int local2_1_mef1b904a49abc0ca = this.getAge();
      this.age = arg0_mef1b904a49abc0ca;
      if (local2_1_mef1b904a49abc0ca < 0 && arg0_mef1b904a49abc0ca >= 0 || local2_1_mef1b904a49abc0ca >= 0 && arg0_mef1b904a49abc0ca < 0) {
         this.entityData.set(DATA_BABY_ID, arg0_mef1b904a49abc0ca < 0);
         this.ageBoundaryReached();
      }
   }

   @VisibleForTesting
   public int getForcedAgeTimer() {
      return this.forcedAgeTimer;
   }

   protected AgeableMob(EntityType<? extends AgeableMob> arg0_m329d19ea6a60f183, Level arg1_m329d19ea6a60f183) {
      super(arg0_m329d19ea6a60f183, arg1_m329d19ea6a60f183);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m08074330a0d92802) {
      super.addAdditionalSaveData(arg0_m08074330a0d92802);
      arg0_m08074330a0d92802.putInt("Age", this.getAge());
      arg0_m08074330a0d92802.putInt("ForcedAge", this.forcedAge);
   }

   public boolean canBreed() {
      return false;
   }

   @Override
   public void setBaby(boolean arg0_mef46be9ddf8c133c) {
      this.setAge(arg0_mef46be9ddf8c133c ? -24000 : 0);
   }

   @Nullable
   public abstract AgeableMob getBreedOffspring(ServerLevel var1, AgeableMob var2);

   public void ageUp(int arg0_mb577ab8b7f318b27) {
      this.ageUp(arg0_mb577ab8b7f318b27, false);
   }

   public static int getSpeedUpSecondsWhenFeeding(int arg0_m85e3ed68ac35ea30) {
      return (int)(arg0_m85e3ed68ac35ea30 / 20 * 0.1F);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m14c9460436cbb4d7) {
      super.readAdditionalSaveData(arg0_m14c9460436cbb4d7);
      this.setAge(arg0_m14c9460436cbb4d7.getInt("Age"));
      this.forcedAge = arg0_m14c9460436cbb4d7.getInt("ForcedAge");
   }

   protected void ageBoundaryReached() {
      if (!this.isBaby()
         && this.isPassenger()
         && this.getVehicle() instanceof AbstractBoat local1_1_m639b9cb2a3e8b4e1
         && !local1_1_m639b9cb2a3e8b4e1.hasEnoughSpaceFor(this)) {
         this.stopRiding();
      }
   }

   @Override
   public boolean isBaby() {
      return this.getAge() < 0;
   }

   public static class AgeableMobGroupData implements SpawnGroupData {
      private int groupSize;
      private final boolean shouldSpawnBaby;
      private final float babySpawnChance;

      public float getBabySpawnChance() {
         return this.babySpawnChance;
      }

      public AgeableMobGroupData(boolean arg0_m73ae41f37a591f81) {
         this(arg0_m73ae41f37a591f81, 0.05F);
      }

      public boolean isShouldSpawnBaby() {
         return this.shouldSpawnBaby;
      }

      public int getGroupSize() {
         return this.groupSize;
      }

      public void increaseGroupSizeByOne() {
         this.groupSize++;
      }

      public AgeableMobGroupData(float arg0_mc5b0a9d1ac1407b0) {
         this(true, arg0_mc5b0a9d1ac1407b0);
      }

      public AgeableMobGroupData(boolean arg0_ma0974d09e50c8098, float arg1_ma0974d09e50c8098) {
         this.shouldSpawnBaby = arg0_ma0974d09e50c8098;
         this.babySpawnChance = arg1_ma0974d09e50c8098;
      }
   }
}

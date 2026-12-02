package net.minecraft.world.entity.monster;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class Skeleton extends AbstractSkeleton {
   private static final int TOTAL_CONVERSION_TIME = 300;
   private static final EntityDataAccessor<Boolean> DATA_STRAY_CONVERSION_ID = SynchedEntityData.defineId(Skeleton.class, EntityDataSerializers.BOOLEAN);
   public static final String CONVERSION_TAG = "StrayConversionTime";
   private int inPowderSnowTime;
   private int conversionTime;

   public void setFreezeConverting(boolean arg0_m85ed1150c7de7897) {
      this.entityData.set(DATA_STRAY_CONVERSION_ID, arg0_m85ed1150c7de7897);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m23abe1d780206ab8) {
      super.defineSynchedData(arg0_m23abe1d780206ab8);
      arg0_m23abe1d780206ab8.define(DATA_STRAY_CONVERSION_ID, false);
   }

   public boolean isFreezeConverting() {
      return this.getEntityData().get(DATA_STRAY_CONVERSION_ID);
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m74bf458022d715c6, DamageSource arg1_m74bf458022d715c6, boolean arg2_m74bf458022d715c6) {
      super.dropCustomDeathLoot(arg0_m74bf458022d715c6, arg1_m74bf458022d715c6, arg2_m74bf458022d715c6);
      if (arg1_m74bf458022d715c6.getEntity() instanceof Creeper local4_1_m74bf458022d715c6 && local4_1_m74bf458022d715c6.canDropMobsSkull()) {
         local4_1_m74bf458022d715c6.increaseDroppedSkulls();
         this.spawnAtLocation(arg0_m74bf458022d715c6, Items.SKELETON_SKULL);
      }
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide && this.isAlive() && !this.isNoAi()) {
         if (this.isInPowderSnow) {
            if (this.isFreezeConverting()) {
               this.conversionTime--;
               if (this.conversionTime < 0) {
                  this.doFreezeConversion();
               }
            } else {
               this.inPowderSnowTime++;
               if (this.inPowderSnowTime >= 140) {
                  this.startFreezeConversion(300);
               }
            }
         } else {
            this.inPowderSnowTime = -1;
            this.setFreezeConverting(false);
         }
      }

      super.tick();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SKELETON_AMBIENT;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m7aa58a33e380a57a) {
      super.readAdditionalSaveData(arg0_m7aa58a33e380a57a);
      if (arg0_m7aa58a33e380a57a.contains("StrayConversionTime", 99) && arg0_m7aa58a33e380a57a.getInt("StrayConversionTime") > -1) {
         this.startFreezeConversion(arg0_m7aa58a33e380a57a.getInt("StrayConversionTime"));
      }
   }

   public Skeleton(EntityType<? extends Skeleton> arg0_mda036db23614cccd, Level arg1_mda036db23614cccd) {
      super(arg0_mda036db23614cccd, arg1_mda036db23614cccd);
   }

   @Override
   public boolean isShaking() {
      return this.isFreezeConverting();
   }

   @Override
   public boolean canFreeze() {
      return false;
   }

   protected void doFreezeConversion() {
      this.convertTo(EntityType.STRAY, ConversionParams.single(this, true, true), arg0_m526abbf3755d777f -> {
         if (!this.isSilent()) {
            this.level().levelEvent(null, 1048, this.blockPosition(), 0);
         }
      });
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SKELETON_DEATH;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m8daf1511225cb034) {
      return SoundEvents.SKELETON_HURT;
   }

   @Override
   SoundEvent getStepSound() {
      return SoundEvents.SKELETON_STEP;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m813068af3360da40) {
      super.addAdditionalSaveData(arg0_m813068af3360da40);
      arg0_m813068af3360da40.putInt("StrayConversionTime", this.isFreezeConverting() ? this.conversionTime : -1);
   }

   @VisibleForTesting
   public void startFreezeConversion(int arg0_m1b46b09c245cf41a) {
      this.conversionTime = arg0_m1b46b09c245cf41a;
      this.setFreezeConverting(true);
   }
}

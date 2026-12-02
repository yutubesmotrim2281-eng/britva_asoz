package net.minecraft.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class ItemBasedSteering {
   private static final int MIN_BOOST_TIME = 140;
   private static final int MAX_BOOST_TIME = 700;
   private final SynchedEntityData entityData;
   private final EntityDataAccessor<Integer> boostTimeAccessor;
   private final EntityDataAccessor<Boolean> hasSaddleAccessor;
   private boolean boosting;
   private int boostTime;

   private int boostTimeTotal() {
      return this.entityData.get(this.boostTimeAccessor);
   }

   public void tickBoost() {
      if (this.boosting && this.boostTime++ > this.boostTimeTotal()) {
         this.boosting = false;
      }
   }

   public ItemBasedSteering(
      SynchedEntityData arg0_mb0f4c76ee597efd6, EntityDataAccessor<Integer> arg1_mb0f4c76ee597efd6, EntityDataAccessor<Boolean> arg2_mb0f4c76ee597efd6
   ) {
      this.entityData = arg0_mb0f4c76ee597efd6;
      this.boostTimeAccessor = arg1_mb0f4c76ee597efd6;
      this.hasSaddleAccessor = arg2_mb0f4c76ee597efd6;
   }

   public boolean boost(RandomSource arg0_mb3776f14b1933f67) {
      if (this.boosting) {
         return false;
      }

      this.boosting = true;
      this.boostTime = 0;
      this.entityData.set(this.boostTimeAccessor, arg0_mb3776f14b1933f67.nextInt(841) + 140);
      return true;
   }

   public void readAdditionalSaveData(CompoundTag arg0_m364f62d16fda03da) {
      this.setSaddle(arg0_m364f62d16fda03da.getBoolean("Saddle"));
   }

   public float boostFactor() {
      return this.boosting ? 1.0F + 1.15F * Mth.sin((float)this.boostTime / this.boostTimeTotal() * (float) Math.PI) : 1.0F;
   }

   public boolean hasSaddle() {
      return this.entityData.get(this.hasSaddleAccessor);
   }

   public void setSaddle(boolean arg0_m948733c3a3173fa3) {
      this.entityData.set(this.hasSaddleAccessor, arg0_m948733c3a3173fa3);
   }

   public void onSynced() {
      this.boosting = true;
      this.boostTime = 0;
   }

   public void addAdditionalSaveData(CompoundTag arg0_m9db84f2d7037f672) {
      arg0_m9db84f2d7037f672.putBoolean("Saddle", this.hasSaddle());
   }
}

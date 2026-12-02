package net.minecraft.world.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class EyeOfEnder extends Entity implements ItemSupplier {
   private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25F;
   private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK = SynchedEntityData.defineId(EyeOfEnder.class, EntityDataSerializers.ITEM_STACK);
   private double tx;
   private double ty;
   private double tz;
   private int life;
   private boolean surviveAfterDeath;

   @Override
   public void tick() {
      super.tick();
      Vec3 local1_1_m29d8d229fa3181c0 = this.getDeltaMovement();
      double local2_2_m29d8d229fa3181c0 = this.getX() + local1_1_m29d8d229fa3181c0.x;
      double local4_3_m29d8d229fa3181c0 = this.getY() + local1_1_m29d8d229fa3181c0.y;
      double local6_4_m29d8d229fa3181c0 = this.getZ() + local1_1_m29d8d229fa3181c0.z;
      double local8_5_m29d8d229fa3181c0 = local1_1_m29d8d229fa3181c0.horizontalDistance();
      this.setXRot(Projectile.lerpRotation(this.xRotO, (float)(Mth.atan2(local1_1_m29d8d229fa3181c0.y, local8_5_m29d8d229fa3181c0) * 180.0 / (float) Math.PI)));
      this.setYRot(
         Projectile.lerpRotation(this.yRotO, (float)(Mth.atan2(local1_1_m29d8d229fa3181c0.x, local1_1_m29d8d229fa3181c0.z) * 180.0 / (float) Math.PI))
      );
      if (!this.level().isClientSide) {
         double local10_6_m29d8d229fa3181c0 = this.tx - local2_2_m29d8d229fa3181c0;
         double local12_7_m29d8d229fa3181c0 = this.tz - local6_4_m29d8d229fa3181c0;
         float local14_8_m29d8d229fa3181c0 = (float)Math.sqrt(
            local10_6_m29d8d229fa3181c0 * local10_6_m29d8d229fa3181c0 + local12_7_m29d8d229fa3181c0 * local12_7_m29d8d229fa3181c0
         );
         float local15_9_m29d8d229fa3181c0 = (float)Mth.atan2(local12_7_m29d8d229fa3181c0, local10_6_m29d8d229fa3181c0);
         double local16_10_m29d8d229fa3181c0 = Mth.lerp(0.0025, local8_5_m29d8d229fa3181c0, local14_8_m29d8d229fa3181c0);
         double local18_11_m29d8d229fa3181c0 = local1_1_m29d8d229fa3181c0.y;
         if (local14_8_m29d8d229fa3181c0 < 1.0F) {
            local16_10_m29d8d229fa3181c0 *= 0.8;
            local18_11_m29d8d229fa3181c0 *= 0.8;
         }

         int local20_15_m29d8d229fa3181c0 = this.getY() < this.ty ? 1 : -1;
         local1_1_m29d8d229fa3181c0 = new Vec3(
            Math.cos(local15_9_m29d8d229fa3181c0) * local16_10_m29d8d229fa3181c0,
            local18_11_m29d8d229fa3181c0 + (local20_15_m29d8d229fa3181c0 - local18_11_m29d8d229fa3181c0) * 0.015F,
            Math.sin(local15_9_m29d8d229fa3181c0) * local16_10_m29d8d229fa3181c0
         );
         this.setDeltaMovement(local1_1_m29d8d229fa3181c0);
      }

      float local10_17_m29d8d229fa3181c0 = 0.25F;
      if (this.isInWater()) {
         for (int local11_18_m29d8d229fa3181c0 = 0; local11_18_m29d8d229fa3181c0 < 4; local11_18_m29d8d229fa3181c0++) {
            this.level()
               .addParticle(
                  ParticleTypes.BUBBLE,
                  local2_2_m29d8d229fa3181c0 - local1_1_m29d8d229fa3181c0.x * 0.25,
                  local4_3_m29d8d229fa3181c0 - local1_1_m29d8d229fa3181c0.y * 0.25,
                  local6_4_m29d8d229fa3181c0 - local1_1_m29d8d229fa3181c0.z * 0.25,
                  local1_1_m29d8d229fa3181c0.x,
                  local1_1_m29d8d229fa3181c0.y,
                  local1_1_m29d8d229fa3181c0.z
               );
         }
      } else {
         this.level()
            .addParticle(
               ParticleTypes.PORTAL,
               local2_2_m29d8d229fa3181c0 - local1_1_m29d8d229fa3181c0.x * 0.25 + this.random.nextDouble() * 0.6 - 0.3,
               local4_3_m29d8d229fa3181c0 - local1_1_m29d8d229fa3181c0.y * 0.25 - 0.5,
               local6_4_m29d8d229fa3181c0 - local1_1_m29d8d229fa3181c0.z * 0.25 + this.random.nextDouble() * 0.6 - 0.3,
               local1_1_m29d8d229fa3181c0.x,
               local1_1_m29d8d229fa3181c0.y,
               local1_1_m29d8d229fa3181c0.z
            );
      }

      if (!this.level().isClientSide) {
         this.setPos(local2_2_m29d8d229fa3181c0, local4_3_m29d8d229fa3181c0, local6_4_m29d8d229fa3181c0);
         this.life++;
         if (this.life > 80 && !this.level().isClientSide) {
            this.playSound(SoundEvents.ENDER_EYE_DEATH, 1.0F, 1.0F);
            this.discard();
            if (this.surviveAfterDeath) {
               this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), this.getItem()));
            } else {
               this.level().levelEvent(2003, this.blockPosition(), 0);
            }
         }
      } else {
         this.setPosRaw(local2_2_m29d8d229fa3181c0, local4_3_m29d8d229fa3181c0, local6_4_m29d8d229fa3181c0);
      }
   }

   @Override
   public ItemStack getItem() {
      return this.getEntityData().get(DATA_ITEM_STACK);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m89646ada6d8851d1) {
      arg0_m89646ada6d8851d1.put("Item", this.getItem().save(this.registryAccess()));
   }

   private ItemStack getDefaultItem() {
      return new ItemStack(Items.ENDER_EYE);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m59b280a726cecc19) {
      if (arg0_m59b280a726cecc19.contains("Item", 10)) {
         this.setItem(ItemStack.parse(this.registryAccess(), arg0_m59b280a726cecc19.getCompound("Item")).orElse(this.getDefaultItem()));
      } else {
         this.setItem(this.getDefaultItem());
      }
   }

   public void signalTo(BlockPos arg0_m8eec17881e978dd4) {
      double local2_1_m8eec17881e978dd4 = arg0_m8eec17881e978dd4.getX();
      int local4_2_m8eec17881e978dd4 = arg0_m8eec17881e978dd4.getY();
      double local5_3_m8eec17881e978dd4 = arg0_m8eec17881e978dd4.getZ();
      double local7_4_m8eec17881e978dd4 = local2_1_m8eec17881e978dd4 - this.getX();
      double local9_5_m8eec17881e978dd4 = local5_3_m8eec17881e978dd4 - this.getZ();
      double local11_6_m8eec17881e978dd4 = Math.sqrt(
         local7_4_m8eec17881e978dd4 * local7_4_m8eec17881e978dd4 + local9_5_m8eec17881e978dd4 * local9_5_m8eec17881e978dd4
      );
      if (local11_6_m8eec17881e978dd4 > 12.0) {
         this.tx = this.getX() + local7_4_m8eec17881e978dd4 / local11_6_m8eec17881e978dd4 * 12.0;
         this.tz = this.getZ() + local9_5_m8eec17881e978dd4 / local11_6_m8eec17881e978dd4 * 12.0;
         this.ty = this.getY() + 8.0;
      } else {
         this.tx = local2_1_m8eec17881e978dd4;
         this.ty = local4_2_m8eec17881e978dd4;
         this.tz = local5_3_m8eec17881e978dd4;
      }

      this.life = 0;
      this.surviveAfterDeath = this.random.nextInt(5) > 0;
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   public void setItem(ItemStack arg0_m910561dfd78138fa) {
      if (arg0_m910561dfd78138fa.isEmpty()) {
         this.getEntityData().set(DATA_ITEM_STACK, this.getDefaultItem());
      } else {
         this.getEntityData().set(DATA_ITEM_STACK, arg0_m910561dfd78138fa.copyWithCount(1));
      }
   }

   public EyeOfEnder(EntityType<? extends EyeOfEnder> arg0_m5e1527c40812aeb3, Level arg1_m5e1527c40812aeb3) {
      super(arg0_m5e1527c40812aeb3, arg1_m5e1527c40812aeb3);
   }

   public EyeOfEnder(Level arg0_m05e0d4f44eee1ea2, double arg1_m05e0d4f44eee1ea2, double arg2_m05e0d4f44eee1ea2, double arg3_m05e0d4f44eee1ea2) {
      this(EntityType.EYE_OF_ENDER, arg0_m05e0d4f44eee1ea2);
      this.setPos(arg1_m05e0d4f44eee1ea2, arg2_m05e0d4f44eee1ea2, arg3_m05e0d4f44eee1ea2);
   }

   @Override
   public void lerpMotion(double arg0_me0d6502e345ec355, double arg1_me0d6502e345ec355, double arg2_me0d6502e345ec355) {
      this.setDeltaMovement(arg0_me0d6502e345ec355, arg1_me0d6502e345ec355, arg2_me0d6502e345ec355);
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         double local7_1_me0d6502e345ec355 = Math.sqrt(arg0_me0d6502e345ec355 * arg0_me0d6502e345ec355 + arg2_me0d6502e345ec355 * arg2_me0d6502e345ec355);
         this.setYRot((float)(Mth.atan2(arg0_me0d6502e345ec355, arg2_me0d6502e345ec355) * 180.0 / (float) Math.PI));
         this.setXRot((float)(Mth.atan2(arg1_me0d6502e345ec355, local7_1_me0d6502e345ec355) * 180.0 / (float) Math.PI));
         this.yRotO = this.getYRot();
         this.xRotO = this.getXRot();
      }
   }

   @Override
   public boolean isAttackable() {
      return false;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m4891e7200ae2326e) {
      if (this.tickCount < 2 && arg0_m4891e7200ae2326e < 12.25) {
         return false;
      }

      double local3_2_m4891e7200ae2326e = this.getBoundingBox().getSize() * 4.0;
      if (Double.isNaN(local3_2_m4891e7200ae2326e)) {
         local3_2_m4891e7200ae2326e = 4.0;
      }

      local3_2_m4891e7200ae2326e *= 64.0;
      return arg0_m4891e7200ae2326e < local3_2_m4891e7200ae2326e * local3_2_m4891e7200ae2326e;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mb15a59f60b91e91f, DamageSource arg1_mb15a59f60b91e91f, float arg2_mb15a59f60b91e91f) {
      return false;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6b7f965550b3ddc7) {
      arg0_m6b7f965550b3ddc7.define(DATA_ITEM_STACK, this.getDefaultItem());
   }
}

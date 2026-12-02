package net.minecraft.world.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractHurtingProjectile extends Projectile {
   public static final double INITAL_ACCELERATION_POWER = 0.1;
   public static final double DEFLECTION_SCALE = 0.5;
   public double accelerationPower = 0.1;

   @Override
   protected void onDeflection(@Nullable Entity arg0_mfd8980cc6841ae23, boolean arg1_mfd8980cc6841ae23) {
      super.onDeflection(arg0_mfd8980cc6841ae23, arg1_mfd8980cc6841ae23);
      if (arg1_mfd8980cc6841ae23) {
         this.accelerationPower = 0.1;
      } else {
         this.accelerationPower *= 0.5;
      }
   }

   protected AbstractHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> arg0_m5c5ee1f51bc54ed4, Level arg1_m5c5ee1f51bc54ed4) {
      super(arg0_m5c5ee1f51bc54ed4, arg1_m5c5ee1f51bc54ed4);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_me7e9f68c95aeeb94) {
   }

   private void assignDirectionalMovement(Vec3 arg0_mb034dc93253dc5b5, double arg1_mb034dc93253dc5b5) {
      this.setDeltaMovement(arg0_mb034dc93253dc5b5.normalize().scale(arg1_mb034dc93253dc5b5));
      this.hasImpulse = true;
   }

   public AbstractHurtingProjectile(
      EntityType<? extends AbstractHurtingProjectile> arg0_maed81d416c078a44,
      double arg1_maed81d416c078a44,
      double arg2_maed81d416c078a44,
      double arg3_maed81d416c078a44,
      Vec3 arg4_maed81d416c078a44,
      Level arg5_maed81d416c078a44
   ) {
      this(arg0_maed81d416c078a44, arg5_maed81d416c078a44);
      this.moveTo(arg1_maed81d416c078a44, arg2_maed81d416c078a44, arg3_maed81d416c078a44, this.getYRot(), this.getXRot());
      this.reapplyPosition();
      this.assignDirectionalMovement(arg4_maed81d416c078a44, this.accelerationPower);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m92361e5d3bb9f793) {
      super.readAdditionalSaveData(arg0_m92361e5d3bb9f793);
      if (arg0_m92361e5d3bb9f793.contains("acceleration_power", 6)) {
         this.accelerationPower = arg0_m92361e5d3bb9f793.getDouble("acceleration_power");
      }
   }

   protected ClipContext.Block getClipType() {
      return ClipContext.Block.COLLIDER;
   }

   protected boolean shouldBurn() {
      return true;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_mb990f5d108406100) {
      double local3_1_mb990f5d108406100 = this.getBoundingBox().getSize() * 4.0;
      if (Double.isNaN(local3_1_mb990f5d108406100)) {
         local3_1_mb990f5d108406100 = 4.0;
      }

      local3_1_mb990f5d108406100 *= 64.0;
      return arg0_mb990f5d108406100 < local3_1_mb990f5d108406100 * local3_1_mb990f5d108406100;
   }

   @Override
   protected boolean canHitEntity(Entity arg0_m5251ee37c01eed1c) {
      return super.canHitEntity(arg0_m5251ee37c01eed1c) && !arg0_m5251ee37c01eed1c.noPhysics;
   }

   public AbstractHurtingProjectile(
      EntityType<? extends AbstractHurtingProjectile> arg0_m6b4292f765570855,
      LivingEntity arg1_m6b4292f765570855,
      Vec3 arg2_m6b4292f765570855,
      Level arg3_m6b4292f765570855
   ) {
      this(
         arg0_m6b4292f765570855,
         arg1_m6b4292f765570855.getX(),
         arg1_m6b4292f765570855.getY(),
         arg1_m6b4292f765570855.getZ(),
         arg2_m6b4292f765570855,
         arg3_m6b4292f765570855
      );
      this.setOwner(arg1_m6b4292f765570855);
      this.setRot(arg1_m6b4292f765570855.getYRot(), arg1_m6b4292f765570855.getXRot());
   }

   protected AbstractHurtingProjectile(
      EntityType<? extends AbstractHurtingProjectile> arg0_mf180bf3bc5aab197,
      double arg1_mf180bf3bc5aab197,
      double arg2_mf180bf3bc5aab197,
      double arg3_mf180bf3bc5aab197,
      Level arg4_mf180bf3bc5aab197
   ) {
      this(arg0_mf180bf3bc5aab197, arg4_mf180bf3bc5aab197);
      this.setPos(arg1_mf180bf3bc5aab197, arg2_mf180bf3bc5aab197, arg3_mf180bf3bc5aab197);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_md62dd4ca0295d129, DamageSource arg1_md62dd4ca0295d129, float arg2_md62dd4ca0295d129) {
      return false;
   }

   private void applyInertia() {
      Vec3 local1_1_m20f42fe28fbceee5 = this.getDeltaMovement();
      Vec3 local2_2_m20f42fe28fbceee5 = this.position();
      float local3_7_m20f42fe28fbceee5;
      if (this.isInWater()) {
         for (int local4_3_m20f42fe28fbceee5 = 0; local4_3_m20f42fe28fbceee5 < 4; local4_3_m20f42fe28fbceee5++) {
            float local5_4_m20f42fe28fbceee5 = 0.25F;
            this.level()
               .addParticle(
                  ParticleTypes.BUBBLE,
                  local2_2_m20f42fe28fbceee5.x - local1_1_m20f42fe28fbceee5.x * 0.25,
                  local2_2_m20f42fe28fbceee5.y - local1_1_m20f42fe28fbceee5.y * 0.25,
                  local2_2_m20f42fe28fbceee5.z - local1_1_m20f42fe28fbceee5.z * 0.25,
                  local1_1_m20f42fe28fbceee5.x,
                  local1_1_m20f42fe28fbceee5.y,
                  local1_1_m20f42fe28fbceee5.z
               );
         }

         local3_7_m20f42fe28fbceee5 = this.getLiquidInertia();
      } else {
         local3_7_m20f42fe28fbceee5 = this.getInertia();
      }

      this.setDeltaMovement(
         local1_1_m20f42fe28fbceee5.add(local1_1_m20f42fe28fbceee5.normalize().scale(this.accelerationPower)).scale(local3_7_m20f42fe28fbceee5)
      );
   }

   protected float getInertia() {
      return 0.95F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m52928b50ebbd9702) {
      super.addAdditionalSaveData(arg0_m52928b50ebbd9702);
      arg0_m52928b50ebbd9702.putDouble("acceleration_power", this.accelerationPower);
   }

   private void createParticleTrail() {
      ParticleOptions local1_1_mcf5266ae150a092a = this.getTrailParticle();
      Vec3 local2_2_mcf5266ae150a092a = this.position();
      if (local1_1_mcf5266ae150a092a != null) {
         this.level()
            .addParticle(
               local1_1_mcf5266ae150a092a, local2_2_mcf5266ae150a092a.x, local2_2_mcf5266ae150a092a.y + 0.5, local2_2_mcf5266ae150a092a.z, 0.0, 0.0, 0.0
            );
      }
   }

   @Override
   public void tick() {
      Entity local1_1_m661c15a21fa17255 = this.getOwner();
      this.applyInertia();
      if (this.level().isClientSide
         || (local1_1_m661c15a21fa17255 == null || !local1_1_m661c15a21fa17255.isRemoved()) && this.level().hasChunkAt(this.blockPosition())) {
         HitResult local2_4_m661c15a21fa17255 = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, this.getClipType());
         Vec3 local3_5_m661c15a21fa17255;
         if (local2_4_m661c15a21fa17255.getType() != HitResult.Type.MISS) {
            local3_5_m661c15a21fa17255 = local2_4_m661c15a21fa17255.getLocation();
         } else {
            local3_5_m661c15a21fa17255 = this.position().add(this.getDeltaMovement());
         }

         ProjectileUtil.rotateTowardsMovement(this, 0.2F);
         this.setPos(local3_5_m661c15a21fa17255);
         this.applyEffectsFromBlocks();
         super.tick();
         if (this.shouldBurn()) {
            this.igniteForSeconds(1.0F);
         }

         if (local2_4_m661c15a21fa17255.getType() != HitResult.Type.MISS && this.isAlive()) {
            this.hitTargetOrDeflectSelf(local2_4_m661c15a21fa17255);
         }

         this.createParticleTrail();
      } else {
         this.discard();
      }
   }

   @Nullable
   protected ParticleOptions getTrailParticle() {
      return ParticleTypes.SMOKE;
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   protected float getLiquidInertia() {
      return 0.8F;
   }
}

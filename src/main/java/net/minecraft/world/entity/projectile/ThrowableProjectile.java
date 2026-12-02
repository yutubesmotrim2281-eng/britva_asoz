package net.minecraft.world.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class ThrowableProjectile extends Projectile {
   private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25F;

   @Override
   public void tick() {
      this.handleFirstTickBubbleColumn();
      this.applyGravity();
      this.applyInertia();
      HitResult local1_1_mcef49d493b263d4b = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      Vec3 local2_2_mcef49d493b263d4b;
      if (local1_1_mcef49d493b263d4b.getType() != HitResult.Type.MISS) {
         local2_2_mcef49d493b263d4b = local1_1_mcef49d493b263d4b.getLocation();
      } else {
         local2_2_mcef49d493b263d4b = this.position().add(this.getDeltaMovement());
      }

      this.setPos(local2_2_mcef49d493b263d4b);
      this.updateRotation();
      this.applyEffectsFromBlocks();
      super.tick();
      if (local1_1_mcef49d493b263d4b.getType() != HitResult.Type.MISS && this.isAlive()) {
         this.hitTargetOrDeflectSelf(local1_1_mcef49d493b263d4b);
      }
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m761f08947416ebb6) {
      if (this.tickCount < 2 && arg0_m761f08947416ebb6 < 12.25) {
         return false;
      }

      double local3_2_m761f08947416ebb6 = this.getBoundingBox().getSize() * 4.0;
      if (Double.isNaN(local3_2_m761f08947416ebb6)) {
         local3_2_m761f08947416ebb6 = 4.0;
      }

      local3_2_m761f08947416ebb6 *= 64.0;
      return arg0_m761f08947416ebb6 < local3_2_m761f08947416ebb6 * local3_2_m761f08947416ebb6;
   }

   @Override
   public boolean canUsePortal(boolean arg0_m3433647f78132b34) {
      return true;
   }

   @Override
   protected double getDefaultGravity() {
      return 0.03;
   }

   protected ThrowableProjectile(EntityType<? extends ThrowableProjectile> arg0_ma1dc8742e19e1d6e, Level arg1_ma1dc8742e19e1d6e) {
      super(arg0_ma1dc8742e19e1d6e, arg1_ma1dc8742e19e1d6e);
   }

   private void applyInertia() {
      Vec3 local1_1_mc16dded2fe7c7f32 = this.getDeltaMovement();
      Vec3 local2_2_mc16dded2fe7c7f32 = this.position();
      float local3_7_mc16dded2fe7c7f32;
      if (this.isInWater()) {
         for (int local4_3_mc16dded2fe7c7f32 = 0; local4_3_mc16dded2fe7c7f32 < 4; local4_3_mc16dded2fe7c7f32++) {
            float local5_4_mc16dded2fe7c7f32 = 0.25F;
            this.level()
               .addParticle(
                  ParticleTypes.BUBBLE,
                  local2_2_mc16dded2fe7c7f32.x - local1_1_mc16dded2fe7c7f32.x * 0.25,
                  local2_2_mc16dded2fe7c7f32.y - local1_1_mc16dded2fe7c7f32.y * 0.25,
                  local2_2_mc16dded2fe7c7f32.z - local1_1_mc16dded2fe7c7f32.z * 0.25,
                  local1_1_mc16dded2fe7c7f32.x,
                  local1_1_mc16dded2fe7c7f32.y,
                  local1_1_mc16dded2fe7c7f32.z
               );
         }

         local3_7_mc16dded2fe7c7f32 = 0.8F;
      } else {
         local3_7_mc16dded2fe7c7f32 = 0.99F;
      }

      this.setDeltaMovement(local1_1_mc16dded2fe7c7f32.scale(local3_7_mc16dded2fe7c7f32));
   }

   protected ThrowableProjectile(
      EntityType<? extends ThrowableProjectile> arg0_m8be012e3f1bcdb6a,
      double arg1_m8be012e3f1bcdb6a,
      double arg2_m8be012e3f1bcdb6a,
      double arg3_m8be012e3f1bcdb6a,
      Level arg4_m8be012e3f1bcdb6a
   ) {
      this(arg0_m8be012e3f1bcdb6a, arg4_m8be012e3f1bcdb6a);
      this.setPos(arg1_m8be012e3f1bcdb6a, arg2_m8be012e3f1bcdb6a, arg3_m8be012e3f1bcdb6a);
   }

   private void handleFirstTickBubbleColumn() {
      if (this.firstTick) {
         for (BlockPos local2_2_mda46f07f6c9b6619 : BlockPos.betweenClosed(this.getBoundingBox())) {
            BlockState local3_3_mda46f07f6c9b6619 = this.level().getBlockState(local2_2_mda46f07f6c9b6619);
            if (local3_3_mda46f07f6c9b6619.is(Blocks.BUBBLE_COLUMN)) {
               local3_3_mda46f07f6c9b6619.entityInside(this.level(), local2_2_mda46f07f6c9b6619, this);
            }
         }
      }
   }
}

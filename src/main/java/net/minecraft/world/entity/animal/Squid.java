package net.minecraft.world.entity.animal;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

public class Squid extends AgeableWaterCreature {
   public float xBodyRot;
   public float xBodyRotO;
   public float zBodyRot;
   public float zBodyRotO;
   public float tentacleMovement;
   public float oldTentacleMovement;
   public float tentacleAngle;
   public float oldTentacleAngle;
   private float speed;
   private float tentacleSpeed;
   private float rotateSpeed;
   Vec3 movementVector = Vec3.ZERO;

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m73eb2f1e3090ada3,
      DifficultyInstance arg1_m73eb2f1e3090ada3,
      EntitySpawnReason arg2_m73eb2f1e3090ada3,
      @Nullable SpawnGroupData arg3_m73eb2f1e3090ada3
   ) {
      SpawnGroupData local5_1_m73eb2f1e3090ada3 = Objects.requireNonNullElseGet(arg3_m73eb2f1e3090ada3, () -> new AgeableMob.AgeableMobGroupData(0.05F));
      return super.finalizeSpawn(arg0_m73eb2f1e3090ada3, arg1_m73eb2f1e3090ada3, arg2_m73eb2f1e3090ada3, local5_1_m73eb2f1e3090ada3);
   }

   protected SoundEvent getSquirtSound() {
      return SoundEvents.SQUID_SQUIRT;
   }

   public boolean hasMovementVector() {
      return this.movementVector.lengthSqr() > 1.0E-5F;
   }

   private Vec3 rotateVector(Vec3 arg0_m9dd8eaf0abde8564) {
      Vec3 local2_1_m9dd8eaf0abde8564 = arg0_m9dd8eaf0abde8564.xRot(this.xBodyRotO * (float) (Math.PI / 180.0));
      return local2_1_m9dd8eaf0abde8564.yRot(-this.yBodyRotO * (float) (Math.PI / 180.0));
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.xBodyRotO = this.xBodyRot;
      this.zBodyRotO = this.zBodyRot;
      this.oldTentacleMovement = this.tentacleMovement;
      this.oldTentacleAngle = this.tentacleAngle;
      this.tentacleMovement = this.tentacleMovement + this.tentacleSpeed;
      if (this.tentacleMovement > Math.PI * 2) {
         if (this.level().isClientSide) {
            this.tentacleMovement = (float) (Math.PI * 2);
         } else {
            this.tentacleMovement -= (float) (Math.PI * 2);
            if (this.random.nextInt(10) == 0) {
               this.tentacleSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
            }

            this.level().broadcastEntityEvent(this, (byte)19);
         }
      }

      if (this.isInWaterOrBubble()) {
         if (this.tentacleMovement < (float) Math.PI) {
            float local1_4_m8cfaeb0b5908b5d8 = this.tentacleMovement / (float) Math.PI;
            this.tentacleAngle = Mth.sin(local1_4_m8cfaeb0b5908b5d8 * local1_4_m8cfaeb0b5908b5d8 * (float) Math.PI) * (float) Math.PI * 0.25F;
            if (local1_4_m8cfaeb0b5908b5d8 > 0.75) {
               if (this.isControlledByLocalInstance()) {
                  this.setDeltaMovement(this.movementVector);
               }

               this.rotateSpeed = 1.0F;
            } else {
               this.rotateSpeed *= 0.8F;
            }
         } else {
            this.tentacleAngle = 0.0F;
            if (this.isControlledByLocalInstance()) {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
            }

            this.rotateSpeed *= 0.99F;
         }

         Vec3 local1_11_m8cfaeb0b5908b5d8 = this.getDeltaMovement();
         double local2_12_m8cfaeb0b5908b5d8 = local1_11_m8cfaeb0b5908b5d8.horizontalDistance();
         this.yBodyRot = this.yBodyRot
            + (-((float)Mth.atan2(local1_11_m8cfaeb0b5908b5d8.x, local1_11_m8cfaeb0b5908b5d8.z)) * (180.0F / (float)Math.PI) - this.yBodyRot) * 0.1F;
         this.setYRot(this.yBodyRot);
         this.zBodyRot = this.zBodyRot + (float) Math.PI * this.rotateSpeed * 1.5F;
         this.xBodyRot = this.xBodyRot
            + (-((float)Mth.atan2(local2_12_m8cfaeb0b5908b5d8, local1_11_m8cfaeb0b5908b5d8.y)) * (180.0F / (float)Math.PI) - this.xBodyRot) * 0.1F;
      } else {
         this.tentacleAngle = Mth.abs(Mth.sin(this.tentacleMovement)) * (float) Math.PI * 0.25F;
         if (!this.level().isClientSide) {
            double local1_15_m8cfaeb0b5908b5d8 = this.getDeltaMovement().y;
            if (this.hasEffect(MobEffects.LEVITATION)) {
               local1_15_m8cfaeb0b5908b5d8 = 0.05 * (this.getEffect(MobEffects.LEVITATION).getAmplifier() + 1);
            } else {
               local1_15_m8cfaeb0b5908b5d8 -= this.getGravity();
            }

            this.setDeltaMovement(0.0, local1_15_m8cfaeb0b5908b5d8 * 0.98F, 0.0);
         }

         this.xBodyRot = this.xBodyRot + (-90.0F - this.xBodyRot) * 0.02F;
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SQUID_DEATH;
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m7b0bd0f146678b57) {
      return SoundEvents.SQUID_HURT;
   }

   @Override
   public void handleEntityEvent(byte arg0_m97eecd86acd92e9c) {
      if (arg0_m97eecd86acd92e9c == 19) {
         this.tentacleMovement = 0.0F;
      } else {
         super.handleEntityEvent(arg0_m97eecd86acd92e9c);
      }
   }

   @Override
   protected double getDefaultGravity() {
      return 0.08;
   }

   private void spawnInk() {
      this.makeSound(this.getSquirtSound());
      Vec3 local1_1_mca9ffe76d3b43f4d = this.rotateVector(new Vec3(0.0, -1.0, 0.0)).add(this.getX(), this.getY(), this.getZ());

      for (int local2_2_mca9ffe76d3b43f4d = 0; local2_2_mca9ffe76d3b43f4d < 30; local2_2_mca9ffe76d3b43f4d++) {
         Vec3 local3_3_mca9ffe76d3b43f4d = this.rotateVector(new Vec3(this.random.nextFloat() * 0.6 - 0.3, -1.0, this.random.nextFloat() * 0.6 - 0.3));
         float local4_6_mca9ffe76d3b43f4d = this.isBaby() ? 0.1F : 0.3F;
         Vec3 local5_7_mca9ffe76d3b43f4d = local3_3_mca9ffe76d3b43f4d.scale(local4_6_mca9ffe76d3b43f4d + this.random.nextFloat() * 2.0F);
         ((ServerLevel)this.level())
            .sendParticles(
               this.getInkParticle(),
               local1_1_mca9ffe76d3b43f4d.x,
               local1_1_mca9ffe76d3b43f4d.y + 0.5,
               local1_1_mca9ffe76d3b43f4d.z,
               0,
               local5_7_mca9ffe76d3b43f4d.x,
               local5_7_mca9ffe76d3b43f4d.y,
               local5_7_mca9ffe76d3b43f4d.z,
               0.1F
            );
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0);
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   protected float getSoundVolume() {
      return 0.4F;
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m521bba1f7d17fb42, AgeableMob arg1_m521bba1f7d17fb42) {
      return EntityType.SQUID.create(arg0_m521bba1f7d17fb42, EntitySpawnReason.BREEDING);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new Squid.SquidRandomMovementGoal(this));
      this.goalSelector.addGoal(1, new Squid.SquidFleeGoal());
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m6e4920db59a2281e, DamageSource arg1_m6e4920db59a2281e, float arg2_m6e4920db59a2281e) {
      if (super.hurtServer(arg0_m6e4920db59a2281e, arg1_m6e4920db59a2281e, arg2_m6e4920db59a2281e) && this.getLastHurtByMob() != null) {
         this.spawnInk();
         return true;
      } else {
         return false;
      }
   }

   public Squid(EntityType<? extends Squid> arg0_me782d758ffc1a593, Level arg1_me782d758ffc1a593) {
      super(arg0_me782d758ffc1a593, arg1_me782d758ffc1a593);
      this.random.setSeed(this.getId());
      this.tentacleSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
   }

   @Override
   public void travel(Vec3 arg0_m382422b66dc56637) {
      if (this.isControlledByLocalInstance()) {
         this.move(MoverType.SELF, this.getDeltaMovement());
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.SQUID_AMBIENT;
   }

   protected ParticleOptions getInkParticle() {
      return ParticleTypes.SQUID_INK;
   }

   class SquidFleeGoal extends Goal {
      private static final float SQUID_FLEE_SPEED = 3.0F;
      private static final float SQUID_FLEE_MIN_DISTANCE = 5.0F;
      private static final float SQUID_FLEE_MAX_DISTANCE = 10.0F;
      private int fleeTicks;

      @Override
      public boolean canUse() {
         LivingEntity local1_1_m831f2347210a1504 = Squid.this.getLastHurtByMob();
         return Squid.this.isInWater() && local1_1_m831f2347210a1504 != null ? Squid.this.distanceToSqr(local1_1_m831f2347210a1504) < 100.0 : false;
      }

      @Override
      public void tick() {
         this.fleeTicks++;
         LivingEntity local1_1_m8fcec72c7d77d159 = Squid.this.getLastHurtByMob();
         if (local1_1_m8fcec72c7d77d159 != null) {
            Vec3 local2_2_m8fcec72c7d77d159 = new Vec3(
               Squid.this.getX() - local1_1_m8fcec72c7d77d159.getX(),
               Squid.this.getY() - local1_1_m8fcec72c7d77d159.getY(),
               Squid.this.getZ() - local1_1_m8fcec72c7d77d159.getZ()
            );
            BlockState local3_3_m8fcec72c7d77d159 = Squid.this.level()
               .getBlockState(
                  BlockPos.containing(
                     Squid.this.getX() + local2_2_m8fcec72c7d77d159.x,
                     Squid.this.getY() + local2_2_m8fcec72c7d77d159.y,
                     Squid.this.getZ() + local2_2_m8fcec72c7d77d159.z
                  )
               );
            FluidState local4_4_m8fcec72c7d77d159 = Squid.this.level()
               .getFluidState(
                  BlockPos.containing(
                     Squid.this.getX() + local2_2_m8fcec72c7d77d159.x,
                     Squid.this.getY() + local2_2_m8fcec72c7d77d159.y,
                     Squid.this.getZ() + local2_2_m8fcec72c7d77d159.z
                  )
               );
            if (local4_4_m8fcec72c7d77d159.is(FluidTags.WATER) || local3_3_m8fcec72c7d77d159.isAir()) {
               double local5_6_m8fcec72c7d77d159 = local2_2_m8fcec72c7d77d159.length();
               if (local5_6_m8fcec72c7d77d159 > 0.0) {
                  local2_2_m8fcec72c7d77d159.normalize();
                  double local7_7_m8fcec72c7d77d159 = 3.0;
                  if (local5_6_m8fcec72c7d77d159 > 5.0) {
                     local7_7_m8fcec72c7d77d159 -= (local5_6_m8fcec72c7d77d159 - 5.0) / 5.0;
                  }

                  if (local7_7_m8fcec72c7d77d159 > 0.0) {
                     local2_2_m8fcec72c7d77d159 = local2_2_m8fcec72c7d77d159.scale(local7_7_m8fcec72c7d77d159);
                  }
               }

               if (local3_3_m8fcec72c7d77d159.isAir()) {
                  local2_2_m8fcec72c7d77d159 = local2_2_m8fcec72c7d77d159.subtract(0.0, local2_2_m8fcec72c7d77d159.y, 0.0);
               }

               Squid.this.movementVector = new Vec3(
                  local2_2_m8fcec72c7d77d159.x / 20.0, local2_2_m8fcec72c7d77d159.y / 20.0, local2_2_m8fcec72c7d77d159.z / 20.0
               );
            }

            if (this.fleeTicks % 10 == 5) {
               Squid.this.level().addParticle(ParticleTypes.BUBBLE, Squid.this.getX(), Squid.this.getY(), Squid.this.getZ(), 0.0, 0.0, 0.0);
            }
         }
      }

      @Override
      public void start() {
         this.fleeTicks = 0;
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }
   }

   static class SquidRandomMovementGoal extends Goal {
      private final Squid squid;

      public SquidRandomMovementGoal(Squid arg0_mca96844d22d4bc65) {
         this.squid = arg0_mca96844d22d4bc65;
      }

      @Override
      public boolean canUse() {
         return true;
      }

      @Override
      public void tick() {
         int local1_1_m4f10e5856a2d9eeb = this.squid.getNoActionTime();
         if (local1_1_m4f10e5856a2d9eeb > 100) {
            this.squid.movementVector = Vec3.ZERO;
         } else if (this.squid.getRandom().nextInt(reducedTickDelay(50)) == 0 || !this.squid.wasTouchingWater || !this.squid.hasMovementVector()) {
            float local2_4_m4f10e5856a2d9eeb = this.squid.getRandom().nextFloat() * (float) (Math.PI * 2);
            this.squid.movementVector = new Vec3(
               Mth.cos(local2_4_m4f10e5856a2d9eeb) * 0.2F, -0.1F + this.squid.getRandom().nextFloat() * 0.2F, Mth.sin(local2_4_m4f10e5856a2d9eeb) * 0.2F
            );
         }
      }
   }
}

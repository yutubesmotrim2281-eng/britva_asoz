package net.minecraft.world.entity.monster.breeze;

import com.mojang.serialization.Dynamic;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Breeze extends Monster {
   private static final int SLIDE_PARTICLES_AMOUNT = 20;
   private static final int IDLE_PARTICLES_AMOUNT = 1;
   private static final int JUMP_DUST_PARTICLES_AMOUNT = 20;
   private static final int JUMP_TRAIL_PARTICLES_AMOUNT = 3;
   private static final int JUMP_TRAIL_DURATION_TICKS = 5;
   private static final int JUMP_CIRCLE_DISTANCE_Y = 10;
   private static final float FALL_DISTANCE_SOUND_TRIGGER_THRESHOLD = 3.0F;
   private static final int WHIRL_SOUND_FREQUENCY_MIN = 1;
   private static final int WHIRL_SOUND_FREQUENCY_MAX = 80;
   public AnimationState idle = new AnimationState();
   public AnimationState slide = new AnimationState();
   public AnimationState slideBack = new AnimationState();
   public AnimationState longJump = new AnimationState();
   public AnimationState shoot = new AnimationState();
   public AnimationState inhale = new AnimationState();
   private int jumpTrailStartedTick = 0;
   private int soundTick = 0;
   private static final ProjectileDeflection PROJECTILE_DEFLECTION = (arg0_mb91a52909299059a, arg1_mb91a52909299059a, arg2_mb91a52909299059a) -> {
      arg1_mb91a52909299059a.level().playSound(null, arg1_mb91a52909299059a, SoundEvents.BREEZE_DEFLECT, arg1_mb91a52909299059a.getSoundSource(), 1.0F, 1.0F);
      ProjectileDeflection.REVERSE.deflect(arg0_mb91a52909299059a, arg1_mb91a52909299059a, arg2_mb91a52909299059a);
   };

   @Override
   protected SoundEvent getAmbientSound() {
      return this.onGround() ? SoundEvents.BREEZE_IDLE_GROUND : SoundEvents.BREEZE_IDLE_AIR;
   }

   public void playWhirlSound() {
      float local1_1_m9fc5db848f275bbc = 0.7F + 0.4F * this.random.nextFloat();
      float local2_2_m9fc5db848f275bbc = 0.8F + 0.2F * this.random.nextFloat();
      this.level().playLocalSound(this, SoundEvents.BREEZE_WHIRL, this.getSoundSource(), local2_2_m9fc5db848f275bbc, local1_1_m9fc5db848f275bbc);
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   public Optional<LivingEntity> getHurtBy() {
      return this.getBrain()
         .getMemory(MemoryModuleType.HURT_BY)
         .map(DamageSource::getEntity)
         .filter(arg0_m183ec21fb6205651 -> arg0_m183ec21fb6205651 instanceof LivingEntity)
         .map(arg0_m9c63ae923acbf170 -> (LivingEntity)arg0_m9c63ae923acbf170);
   }

   @Override
   public ProjectileDeflection deflection(Projectile arg0_me49af9dd0b276c94) {
      if (arg0_me49af9dd0b276c94.getType() != EntityType.BREEZE_WIND_CHARGE && arg0_me49af9dd0b276c94.getType() != EntityType.WIND_CHARGE) {
         return this.getType().is(EntityTypeTags.DEFLECTS_PROJECTILES) ? PROJECTILE_DEFLECTION : ProjectileDeflection.NONE;
      } else {
         return ProjectileDeflection.NONE;
      }
   }

   @Override
   public int getMaxHeadYRot() {
      return 30;
   }

   @Override
   public int getHeadRotSpeed() {
      return 25;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mcb850687bebf7dfb) {
      return SoundEvents.BREEZE_HURT;
   }

   @Override
   public void playAmbientSound() {
      if (this.getTarget() == null || !this.onGround()) {
         this.level().playLocalSound(this, this.getAmbientSound(), this.getSoundSource(), 1.0F, 1.0F);
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.63F)
         .add(Attributes.MAX_HEALTH, 30.0)
         .add(Attributes.FOLLOW_RANGE, 24.0)
         .add(Attributes.ATTACK_DAMAGE, 3.0);
   }

   @Override
   public Brain<Breeze> getBrain() {
      return (Brain<Breeze>)super.getBrain();
   }

   public double getFiringYPosition() {
      return this.getY() + this.getBbHeight() / 2.0F + 0.3F;
   }

   public Breeze(EntityType<? extends Monster> arg0_m4cf876b0e01ee5ab, Level arg1_m4cf876b0e01ee5ab) {
      super(arg0_m4cf876b0e01ee5ab, arg1_m4cf876b0e01ee5ab);
      this.setPathfindingMalus(PathType.DANGER_TRAPDOOR, -1.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
      this.xpReward = 10;
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   public void emitGroundParticles(int arg0_m373c6c8d9aa440c3) {
      if (!this.isPassenger()) {
         Vec3 local2_1_m373c6c8d9aa440c3 = this.getBoundingBox().getCenter();
         Vec3 local3_2_m373c6c8d9aa440c3 = new Vec3(local2_1_m373c6c8d9aa440c3.x, this.position().y, local2_1_m373c6c8d9aa440c3.z);
         BlockState local4_5_m373c6c8d9aa440c3 = !this.getInBlockState().isAir() ? this.getInBlockState() : this.getBlockStateOn();
         if (local4_5_m373c6c8d9aa440c3.getRenderShape() != RenderShape.INVISIBLE) {
            for (int local5_6_m373c6c8d9aa440c3 = 0; local5_6_m373c6c8d9aa440c3 < arg0_m373c6c8d9aa440c3; local5_6_m373c6c8d9aa440c3++) {
               this.level()
                  .addParticle(
                     new BlockParticleOption(ParticleTypes.BLOCK, local4_5_m373c6c8d9aa440c3),
                     local3_2_m373c6c8d9aa440c3.x,
                     local3_2_m373c6c8d9aa440c3.y,
                     local3_2_m373c6c8d9aa440c3.z,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }
      }
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m2cd66cbc67b466be) {
      ProfilerFiller local2_1_m2cd66cbc67b466be = Profiler.get();
      local2_1_m2cd66cbc67b466be.push("breezeBrain");
      this.getBrain().tick(arg0_m2cd66cbc67b466be, this);
      local2_1_m2cd66cbc67b466be.popPush("breezeActivityUpdate");
      BreezeAi.updateActivity(this);
      local2_1_m2cd66cbc67b466be.pop();
      super.customServerAiStep(arg0_m2cd66cbc67b466be);
   }

   public Breeze resetJumpTrail() {
      this.jumpTrailStartedTick = 0;
      return this;
   }

   public void emitJumpTrailParticles() {
      if (++this.jumpTrailStartedTick <= 5) {
         BlockState local1_3_m19644d10ae8ebd08 = !this.getInBlockState().isAir() ? this.getInBlockState() : this.getBlockStateOn();
         Vec3 local2_4_m19644d10ae8ebd08 = this.getDeltaMovement();
         Vec3 local3_5_m19644d10ae8ebd08 = this.position().add(local2_4_m19644d10ae8ebd08).add(0.0, 0.1F, 0.0);

         for (int local4_6_m19644d10ae8ebd08 = 0; local4_6_m19644d10ae8ebd08 < 3; local4_6_m19644d10ae8ebd08++) {
            this.level()
               .addParticle(
                  new BlockParticleOption(ParticleTypes.BLOCK, local1_3_m19644d10ae8ebd08),
                  local3_5_m19644d10ae8ebd08.x,
                  local3_5_m19644d10ae8ebd08.y,
                  local3_5_m19644d10ae8ebd08.z,
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   @Override
   public boolean isInvulnerableTo(ServerLevel arg0_m3181c0c6f5b4dd14, DamageSource arg1_m3181c0c6f5b4dd14) {
      return arg1_m3181c0c6f5b4dd14.getEntity() instanceof Breeze || super.isInvulnerableTo(arg0_m3181c0c6f5b4dd14, arg1_m3181c0c6f5b4dd14);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.BREEZE_DEATH;
   }

   @Override
   public boolean canAttackType(EntityType<?> arg0_m46258dfbbee96ccc) {
      return arg0_m46258dfbbee96ccc == EntityType.PLAYER || arg0_m46258dfbbee96ccc == EntityType.IRON_GOLEM;
   }

   @Override
   public void tick() {
      Pose local1_1_m2d0c9e5a8d85afb1 = this.getPose();
      switch (local1_1_m2d0c9e5a8d85afb1) {
         case SHOOTING:
         case INHALING:
         case STANDING:
            this.resetJumpTrail().emitGroundParticles(1 + this.getRandom().nextInt(1));
            break;
         case SLIDING:
            this.emitGroundParticles(20);
            break;
         case LONG_JUMPING:
            this.longJump.startIfStopped(this.tickCount);
            this.emitJumpTrailParticles();
      }

      this.idle.startIfStopped(this.tickCount);
      if (local1_1_m2d0c9e5a8d85afb1 != Pose.SLIDING && this.slide.isStarted()) {
         this.slideBack.start(this.tickCount);
         this.slide.stop();
      }

      this.soundTick = this.soundTick == 0 ? this.random.nextIntBetweenInclusive(1, 80) : this.soundTick - 1;
      if (this.soundTick == 0) {
         this.playWhirlSound();
      }

      super.tick();
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m4677efef794340e0) {
      if (this.level().isClientSide() && DATA_POSE.equals(arg0_m4677efef794340e0)) {
         this.resetAnimations();
         Pose local2_1_m4677efef794340e0 = this.getPose();
         switch (local2_1_m4677efef794340e0) {
            case SHOOTING:
               this.shoot.startIfStopped(this.tickCount);
               break;
            case INHALING:
               this.inhale.startIfStopped(this.tickCount);
               break;
            case SLIDING:
               this.slide.startIfStopped(this.tickCount);
         }
      }

      super.onSyncedDataUpdated(arg0_m4677efef794340e0);
   }

   public boolean withinInnerCircleRange(Vec3 arg0_m07948bbe91b5fb60) {
      Vec3 local2_1_m07948bbe91b5fb60 = this.blockPosition().getCenter();
      return arg0_m07948bbe91b5fb60.closerThan(local2_1_m07948bbe91b5fb60, 4.0, 10.0);
   }

   @Override
   public boolean causeFallDamage(float arg0_m98310ff4f9431aae, float arg1_m98310ff4f9431aae, DamageSource arg2_m98310ff4f9431aae) {
      if (arg0_m98310ff4f9431aae > 3.0F) {
         this.playSound(SoundEvents.BREEZE_LAND, 1.0F, 1.0F);
      }

      return super.causeFallDamage(arg0_m98310ff4f9431aae, arg1_m98310ff4f9431aae, arg2_m98310ff4f9431aae);
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
      DebugPackets.sendBreezeInfo(this);
   }

   @Override
   public double getFluidJumpThreshold() {
      return this.getEyeHeight();
   }

   @Override
   protected Brain.Provider<Breeze> brainProvider() {
      return Brain.provider(BreezeAi.MEMORY_TYPES, BreezeAi.SENSOR_TYPES);
   }

   private void resetAnimations() {
      this.shoot.stop();
      this.idle.stop();
      this.inhale.stop();
      this.longJump.stop();
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mfc03fb450d9eeb52) {
      return BreezeAi.makeBrain(this, this.brainProvider().makeBrain(arg0_mfc03fb450d9eeb52));
   }
}

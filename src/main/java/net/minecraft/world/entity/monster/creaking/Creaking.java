package net.minecraft.world.entity.monster.creaking;

import com.mojang.serialization.Dynamic;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Creaking extends Monster {
   private static final EntityDataAccessor<Boolean> CAN_MOVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_ACTIVE = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> IS_TEARING_DOWN = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Optional<BlockPos>> HOME_POS = SynchedEntityData.defineId(Creaking.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
   private static final int ATTACK_ANIMATION_DURATION = 15;
   private static final int MAX_HEALTH = 1;
   private static final float ATTACK_DAMAGE = 3.0F;
   private static final float FOLLOW_RANGE = 32.0F;
   private static final float ACTIVATION_RANGE_SQ = 144.0F;
   public static final int ATTACK_INTERVAL = 40;
   private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.4F;
   public static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.3F;
   public static final int CREAKING_ORANGE = 16545810;
   public static final int CREAKING_GRAY = 6250335;
   public static final int INVULNERABILITY_ANIMATION_DURATION = 8;
   public static final int TWITCH_DEATH_DURATION = 45;
   private static final int MAX_PLAYER_STUCK_COUNTER = 4;
   private int attackAnimationRemainingTicks;
   public final AnimationState attackAnimationState = new AnimationState();
   public final AnimationState invulnerabilityAnimationState = new AnimationState();
   public final AnimationState deathAnimationState = new AnimationState();
   private int invulnerabilityAnimationRemainingTicks;
   private boolean eyesGlowing;
   private int nextFlickerTime;
   private int playerStuckCounter;

   public Creaking(EntityType<? extends Creaking> arg0_m4d2ecbc719fc7c8e, Level arg1_m4d2ecbc719fc7c8e) {
      super(arg0_m4d2ecbc719fc7c8e, arg1_m4d2ecbc719fc7c8e);
      this.lookControl = new Creaking.CreakingLookControl(this);
      this.moveControl = new Creaking.CreakingMoveControl(this);
      this.jumpControl = new Creaking.CreakingJumpControl(this);
      GroundPathNavigation local3_1_m4d2ecbc719fc7c8e = (GroundPathNavigation)this.getNavigation();
      local3_1_m4d2ecbc719fc7c8e.setCanFloat(true);
      this.xpReward = 0;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mdb5836a523b08fa3) {
      return this.isHeartBound() ? SoundEvents.CREAKING_SWAY : super.getHurtSound(arg0_mdb5836a523b08fa3);
   }

   public void creakingDeathEffects(DamageSource arg0_mf0f5ebb0200de3e5) {
      this.blameSourceForDamage(arg0_mf0f5ebb0200de3e5);
      this.die(arg0_mf0f5ebb0200de3e5);
      this.makeSound(SoundEvents.CREAKING_TWITCH);
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m31fd4cf19f67c6dc, Entity arg1_m31fd4cf19f67c6dc) {
      if (!(arg1_m31fd4cf19f67c6dc instanceof LivingEntity)) {
         return false;
      }

      this.attackAnimationRemainingTicks = 15;
      this.level().broadcastEntityEvent(this, (byte)4);
      return super.doHurtTarget(arg0_m31fd4cf19f67c6dc, arg1_m31fd4cf19f67c6dc);
   }

   @Override
   public boolean canUsePortal(boolean arg0_m5ee6bdef54330092) {
      return !this.isHeartBound() && super.canUsePortal(arg0_m5ee6bdef54330092);
   }

   @Nullable
   public BlockPos getHomePos() {
      return this.entityData.get(HOME_POS).orElse(null);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_me5461c86e0de64cd) {
      super.defineSynchedData(arg0_me5461c86e0de64cd);
      arg0_me5461c86e0de64cd.define(CAN_MOVE, true);
      arg0_me5461c86e0de64cd.define(IS_ACTIVE, false);
      arg0_me5461c86e0de64cd.define(IS_TEARING_DOWN, false);
      arg0_me5461c86e0de64cd.define(HOME_POS, Optional.empty());
   }

   public Player blameSourceForDamage(DamageSource arg0_m2201d2ad99216341) {
      this.resolveMobResponsibleForDamage(arg0_m2201d2ad99216341);
      return this.resolvePlayerResponsibleForDamage(arg0_m2201d2ad99216341);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m5ff51c15369dedee) {
      return CreakingAi.makeBrain(this.brainProvider().makeBrain(arg0_m5ff51c15369dedee));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m4e27c7960381d332) {
      super.addAdditionalSaveData(arg0_m4e27c7960381d332);
      BlockPos local2_1_m4e27c7960381d332 = this.getHomePos();
      if (local2_1_m4e27c7960381d332 != null) {
         arg0_m4e27c7960381d332.put("home_pos", NbtUtils.writeBlockPos(local2_1_m4e27c7960381d332));
      }
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide) {
         BlockPos local1_1_m0ee67a68b502d1ec = this.getHomePos();
         if (local1_1_m0ee67a68b502d1ec != null) {
            boolean local2_3_m0ee67a68b502d1ec;
            if (this.level().getBlockEntity(local1_1_m0ee67a68b502d1ec) instanceof CreakingHeartBlockEntity local3_2_m0ee67a68b502d1ec
               && local3_2_m0ee67a68b502d1ec.isProtector(this)) {
               local2_3_m0ee67a68b502d1ec = true;
            } else {
               local2_3_m0ee67a68b502d1ec = false;
            }

            boolean local3_6_m0ee67a68b502d1ec = local2_3_m0ee67a68b502d1ec;
            if (!local3_6_m0ee67a68b502d1ec) {
               this.setHealth(0.0F);
            }
         }
      }

      super.tick();
      if (this.level().isClientSide) {
         this.setupAnimationStates();
         this.checkEyeBlink();
      }
   }

   public void setIsActive(boolean arg0_m698148c5ce09b31f) {
      this.entityData.set(IS_ACTIVE, arg0_m698148c5ce09b31f);
   }

   @Override
   protected boolean canAddPassenger(Entity arg0_m1ee2aa87112a861e) {
      return !this.isHeartBound() && super.canAddPassenger(arg0_m1ee2aa87112a861e);
   }

   @Override
   public Brain<Creaking> getBrain() {
      return (Brain<Creaking>)super.getBrain();
   }

   @Override
   protected boolean couldAcceptPassenger() {
      return !this.isHeartBound() && super.couldAcceptPassenger();
   }

   @Override
   protected void updateWalkAnimation(float arg0_m96faeaba8ff77618) {
      float local2_1_m96faeaba8ff77618 = Math.min(arg0_m96faeaba8ff77618 * 25.0F, 3.0F);
      this.walkAnimation.update(local2_1_m96faeaba8ff77618, 0.4F, 1.0F);
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new Creaking.CreakingBodyRotationControl(this);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_md4ad36e9e36b9c49) {
      ProfilerFiller local2_1_md4ad36e9e36b9c49 = Profiler.get();
      local2_1_md4ad36e9e36b9c49.push("creakingBrain");
      this.getBrain().tick((ServerLevel)this.level(), this);
      local2_1_md4ad36e9e36b9c49.pop();
      CreakingAi.updateActivity(this);
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m1f26a6feff1073c0, LevelReader arg1_m1f26a6feff1073c0) {
      return 0.0F;
   }

   public boolean playerIsStuckInYou() {
      List<Player> local1_1_m9bcb989804be9899 = this.brain.getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
      if (local1_1_m9bcb989804be9899.isEmpty()) {
         this.playerStuckCounter = 0;
         return false;
      }

      AABB local2_3_m9bcb989804be9899 = this.getBoundingBox();

      for (Player local4_5_m9bcb989804be9899 : local1_1_m9bcb989804be9899) {
         if (local2_3_m9bcb989804be9899.contains(local4_5_m9bcb989804be9899.getEyePosition())) {
            this.playerStuckCounter++;
            return this.playerStuckCounter > 4;
         }
      }

      this.playerStuckCounter = 0;
      return false;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isActive() ? null : SoundEvents.CREAKING_AMBIENT;
   }

   @Override
   public boolean isPushable() {
      return super.isPushable() && this.canMove();
   }

   @Override
   protected Brain.Provider<Creaking> brainProvider() {
      return CreakingAi.brainProvider();
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_mcaff28489740424c) {
      return new Creaking.CreakingPathNavigation(this, arg0_mcaff28489740424c);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CREAKING_DEATH;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 1.0)
         .add(Attributes.MOVEMENT_SPEED, 0.4F)
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.STEP_HEIGHT, 1.0625);
   }

   private void setupAnimationStates() {
      this.attackAnimationState.animateWhen(this.attackAnimationRemainingTicks > 0, this.tickCount);
      this.invulnerabilityAnimationState.animateWhen(this.invulnerabilityAnimationRemainingTicks > 0, this.tickCount);
      this.deathAnimationState.animateWhen(this.isTearingDown(), this.tickCount);
   }

   @Override
   public void knockback(double arg0_m2082c3dc9c6aea57, double arg1_m2082c3dc9c6aea57, double arg2_m2082c3dc9c6aea57) {
      if (this.canMove()) {
         super.knockback(arg0_m2082c3dc9c6aea57, arg1_m2082c3dc9c6aea57, arg2_m2082c3dc9c6aea57);
      }
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m948c412cb87b0d06, DamageSource arg1_m948c412cb87b0d06, float arg2_m948c412cb87b0d06) {
      BlockPos local4_1_m948c412cb87b0d06 = this.getHomePos();
      if (local4_1_m948c412cb87b0d06 == null || arg1_m948c412cb87b0d06.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurtServer(arg0_m948c412cb87b0d06, arg1_m948c412cb87b0d06, arg2_m948c412cb87b0d06);
      }

      if (!this.isInvulnerableTo(arg0_m948c412cb87b0d06, arg1_m948c412cb87b0d06) && this.invulnerabilityAnimationRemainingTicks <= 0 && !this.isDeadOrDying()) {
         Player local5_4_m948c412cb87b0d06 = this.blameSourceForDamage(arg1_m948c412cb87b0d06);
         Entity local6_5_m948c412cb87b0d06 = arg1_m948c412cb87b0d06.getDirectEntity();
         if (!(local6_5_m948c412cb87b0d06 instanceof LivingEntity) && !(local6_5_m948c412cb87b0d06 instanceof Projectile) && local5_4_m948c412cb87b0d06 == null
            )
          {
            return false;
         }

         this.invulnerabilityAnimationRemainingTicks = 8;
         this.level().broadcastEntityEvent(this, (byte)66);
         if (this.level().getBlockEntity(local4_1_m948c412cb87b0d06) instanceof CreakingHeartBlockEntity local7_7_m948c412cb87b0d06
            && local7_7_m948c412cb87b0d06.isProtector(this)) {
            if (local5_4_m948c412cb87b0d06 != null) {
               local7_7_m948c412cb87b0d06.creakingHurt();
            }

            this.playHurtSound(arg1_m948c412cb87b0d06);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean canBeNameTagged() {
      return !this.isHeartBound() && super.canBeNameTagged();
   }

   public boolean checkCanMove() {
      List<Player> local1_1_m5d6b1cfa93e6124e = this.brain.getMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
      boolean local2_2_m5d6b1cfa93e6124e = this.isActive();
      if (local1_1_m5d6b1cfa93e6124e.isEmpty()) {
         if (local2_2_m5d6b1cfa93e6124e) {
            this.deactivate();
         }

         return true;
      } else {
         boolean local3_5_m5d6b1cfa93e6124e = false;

         for (Player local5_7_m5d6b1cfa93e6124e : local1_1_m5d6b1cfa93e6124e) {
            if (this.canAttack(local5_7_m5d6b1cfa93e6124e) && !this.isAlliedTo(local5_7_m5d6b1cfa93e6124e)) {
               local3_5_m5d6b1cfa93e6124e = true;
               if ((!local2_2_m5d6b1cfa93e6124e || LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(local5_7_m5d6b1cfa93e6124e))
                  && this.isLookingAtMe(
                     local5_7_m5d6b1cfa93e6124e, 0.5, false, true, this.getEyeY(), this.getY() + 0.5 * this.getScale(), (this.getEyeY() + this.getY()) / 2.0
                  )) {
                  if (local2_2_m5d6b1cfa93e6124e) {
                     return false;
                  }

                  if (local5_7_m5d6b1cfa93e6124e.distanceToSqr(this) < 144.0) {
                     this.activate(local5_7_m5d6b1cfa93e6124e);
                     return false;
                  }
               }
            }
         }

         if (!local3_5_m5d6b1cfa93e6124e && local2_2_m5d6b1cfa93e6124e) {
            this.deactivate();
         }

         return true;
      }
   }

   public void setHomePos(BlockPos arg0_me71fc9d02b8dc86a) {
      this.entityData.set(HOME_POS, Optional.of(arg0_me71fc9d02b8dc86a));
   }

   @Override
   public void aiStep() {
      if (this.invulnerabilityAnimationRemainingTicks > 0) {
         this.invulnerabilityAnimationRemainingTicks--;
      }

      if (this.attackAnimationRemainingTicks > 0) {
         this.attackAnimationRemainingTicks--;
      }

      if (!this.level().isClientSide) {
         boolean local1_3_ma0a062ed00ac37bc = this.entityData.get(CAN_MOVE);
         boolean local2_4_ma0a062ed00ac37bc = this.checkCanMove();
         if (local2_4_ma0a062ed00ac37bc != local1_3_ma0a062ed00ac37bc) {
            this.gameEvent(GameEvent.ENTITY_ACTION);
            if (local2_4_ma0a062ed00ac37bc) {
               this.makeSound(SoundEvents.CREAKING_UNFREEZE);
            } else {
               this.stopInPlace();
               this.makeSound(SoundEvents.CREAKING_FREEZE);
            }
         }

         this.entityData.set(CAN_MOVE, local2_4_ma0a062ed00ac37bc);
      }

      super.aiStep();
   }

   public void setTearingDown() {
      this.entityData.set(IS_TEARING_DOWN, true);
   }

   public boolean isTearingDown() {
      return this.entityData.get(IS_TEARING_DOWN);
   }

   public boolean canMove() {
      return this.entityData.get(CAN_MOVE);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m3285cd1ff2ddd65d) {
      super.readAdditionalSaveData(arg0_m3285cd1ff2ddd65d);
      if (arg0_m3285cd1ff2ddd65d.contains("home_pos")) {
         this.setTransient(NbtUtils.readBlockPos(arg0_m3285cd1ff2ddd65d, "home_pos").orElseThrow());
      }
   }

   public void checkEyeBlink() {
      if (this.deathTime > this.nextFlickerTime) {
         this.nextFlickerTime = this.deathTime
            + this.getRandom().nextIntBetweenInclusive(this.eyesGlowing ? 2 : this.deathTime / 4, this.eyesGlowing ? 8 : this.deathTime / 2);
         this.eyesGlowing = !this.eyesGlowing;
      }
   }

   @Override
   public void playAttackSound() {
      this.makeSound(SoundEvents.CREAKING_ATTACK);
   }

   public void deactivate() {
      this.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
      this.gameEvent(GameEvent.ENTITY_ACTION);
      this.makeSound(SoundEvents.CREAKING_DEACTIVATE);
      this.setIsActive(false);
   }

   public void tearDown() {
      if (this.level() instanceof ServerLevel local1_1_m07788e644fa6bea6) {
         AABB local2_2_m07788e644fa6bea6 = this.getBoundingBox();
         Vec3 local3_3_m07788e644fa6bea6 = local2_2_m07788e644fa6bea6.getCenter();
         double local4_4_m07788e644fa6bea6 = local2_2_m07788e644fa6bea6.getXsize() * 0.3;
         double local6_5_m07788e644fa6bea6 = local2_2_m07788e644fa6bea6.getYsize() * 0.3;
         double local8_6_m07788e644fa6bea6 = local2_2_m07788e644fa6bea6.getZsize() * 0.3;
         local1_1_m07788e644fa6bea6.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, Blocks.PALE_OAK_WOOD.defaultBlockState()),
            local3_3_m07788e644fa6bea6.x,
            local3_3_m07788e644fa6bea6.y,
            local3_3_m07788e644fa6bea6.z,
            100,
            local4_4_m07788e644fa6bea6,
            local6_5_m07788e644fa6bea6,
            local8_6_m07788e644fa6bea6,
            0.0
         );
         local1_1_m07788e644fa6bea6.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK_CRUMBLE, Blocks.CREAKING_HEART.defaultBlockState().setValue(CreakingHeartBlock.ACTIVE, true)),
            local3_3_m07788e644fa6bea6.x,
            local3_3_m07788e644fa6bea6.y,
            local3_3_m07788e644fa6bea6.z,
            10,
            local4_4_m07788e644fa6bea6,
            local6_5_m07788e644fa6bea6,
            local8_6_m07788e644fa6bea6,
            0.0
         );
      }

      this.makeSound(this.getDeathSound());
      this.remove(Entity.RemovalReason.DISCARDED);
   }

   public boolean isActive() {
      return this.entityData.get(IS_ACTIVE);
   }

   @Override
   public void handleEntityEvent(byte arg0_m91456dac6f5802f1) {
      if (arg0_m91456dac6f5802f1 == 66) {
         this.invulnerabilityAnimationRemainingTicks = 8;
         this.playHurtSound(this.damageSources().generic());
      } else if (arg0_m91456dac6f5802f1 == 4) {
         this.attackAnimationRemainingTicks = 15;
         this.playAttackSound();
      } else {
         super.handleEntityEvent(arg0_m91456dac6f5802f1);
      }
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   public boolean fireImmune() {
      return this.isHeartBound() || super.fireImmune();
   }

   @Override
   protected void playStepSound(BlockPos arg0_m5bcc35f68f634318, BlockState arg1_m5bcc35f68f634318) {
      this.playSound(SoundEvents.CREAKING_STEP, 0.15F, 1.0F);
   }

   @Override
   public void push(double arg0_m7041e567be97ef0f, double arg1_m7041e567be97ef0f, double arg2_m7041e567be97ef0f) {
      if (this.canMove()) {
         super.push(arg0_m7041e567be97ef0f, arg1_m7041e567be97ef0f, arg2_m7041e567be97ef0f);
      }
   }

   @Override
   protected void addPassenger(Entity arg0_m7a91e8831bc7cc4b) {
      if (this.isHeartBound()) {
         throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
      }
   }

   public void setTransient(BlockPos arg0_md4463706d1748dfc) {
      this.setHomePos(arg0_md4463706d1748dfc);
      this.setPathfindingMalus(PathType.DAMAGE_OTHER, 8.0F);
      this.setPathfindingMalus(PathType.POWDER_SNOW, 8.0F);
      this.setPathfindingMalus(PathType.LAVA, 8.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
      this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
   }

   public void activate(Player arg0_m70347a52b952ba65) {
      this.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, arg0_m70347a52b952ba65);
      this.gameEvent(GameEvent.ENTITY_ACTION);
      this.makeSound(SoundEvents.CREAKING_ACTIVATE);
      this.setIsActive(true);
   }

   @Override
   protected void tickDeath() {
      if (this.isHeartBound() && this.isTearingDown()) {
         this.deathTime++;
         if (!this.level().isClientSide() && this.deathTime > 45 && !this.isRemoved()) {
            this.tearDown();
         }
      } else {
         super.tickDeath();
      }
   }

   public boolean hasGlowingEyes() {
      return this.eyesGlowing;
   }

   public boolean isHeartBound() {
      return this.getHomePos() != null;
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   class CreakingBodyRotationControl extends BodyRotationControl {
      public CreakingBodyRotationControl(Creaking var2) {
         super(var2);
      }

      @Override
      public void clientTick() {
         if (Creaking.this.canMove()) {
            super.clientTick();
         }
      }
   }

   class CreakingJumpControl extends JumpControl {
      public CreakingJumpControl(Creaking var2) {
         super(var2);
      }

      @Override
      public void tick() {
         if (Creaking.this.canMove()) {
            super.tick();
         } else {
            Creaking.this.setJumping(false);
         }
      }
   }

   class CreakingLookControl extends LookControl {
      @Override
      public void tick() {
         if (Creaking.this.canMove()) {
            super.tick();
         }
      }

      public CreakingLookControl(Creaking var2) {
         super(var2);
      }
   }

   class CreakingMoveControl extends MoveControl {
      public CreakingMoveControl(Creaking var2) {
         super(var2);
      }

      @Override
      public void tick() {
         if (Creaking.this.canMove()) {
            super.tick();
         }
      }
   }

   class CreakingPathNavigation extends GroundPathNavigation {
      CreakingPathNavigation(Creaking arg1_m1d7be09113ed7bb3, Level arg2_m1d7be09113ed7bb3) {
         super(arg1_m1d7be09113ed7bb3, arg2_m1d7be09113ed7bb3);
      }

      @Override
      public void tick() {
         if (Creaking.this.canMove()) {
            super.tick();
         }
      }

      @Override
      protected PathFinder createPathFinder(int arg0_m96e0b1ed083cf809) {
         this.nodeEvaluator = Creaking.this.new HomeNodeEvaluator();
         this.nodeEvaluator.setCanPassDoors(true);
         return new PathFinder(this.nodeEvaluator, arg0_m96e0b1ed083cf809);
      }
   }

   class HomeNodeEvaluator extends WalkNodeEvaluator {
      private static final int MAX_DISTANCE_TO_HOME_SQ = 1024;

      @Override
      public PathType getPathType(PathfindingContext arg0_md65cf6e121ba75ae, int arg1_md65cf6e121ba75ae, int arg2_md65cf6e121ba75ae, int arg3_md65cf6e121ba75ae) {
         BlockPos local5_1_md65cf6e121ba75ae = Creaking.this.getHomePos();
         if (local5_1_md65cf6e121ba75ae == null) {
            return super.getPathType(arg0_md65cf6e121ba75ae, arg1_md65cf6e121ba75ae, arg2_md65cf6e121ba75ae, arg3_md65cf6e121ba75ae);
         }

         double local6_3_md65cf6e121ba75ae = local5_1_md65cf6e121ba75ae.distSqr(
            new Vec3i(arg1_md65cf6e121ba75ae, arg2_md65cf6e121ba75ae, arg3_md65cf6e121ba75ae)
         );
         return local6_3_md65cf6e121ba75ae > 1024.0 && local6_3_md65cf6e121ba75ae >= local5_1_md65cf6e121ba75ae.distSqr(arg0_md65cf6e121ba75ae.mobPosition())
            ? PathType.BLOCKED
            : super.getPathType(arg0_md65cf6e121ba75ae, arg1_md65cf6e121ba75ae, arg2_md65cf6e121ba75ae, arg3_md65cf6e121ba75ae);
      }
   }
}

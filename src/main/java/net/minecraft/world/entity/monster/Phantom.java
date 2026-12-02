package net.minecraft.world.entity.monster;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class Phantom extends FlyingMob implements Enemy {
   public static final float FLAP_DEGREES_PER_TICK = 7.448451F;
   public static final int TICKS_PER_FLAP = Mth.ceil(24.166098F);
   private static final EntityDataAccessor<Integer> ID_SIZE = SynchedEntityData.defineId(Phantom.class, EntityDataSerializers.INT);
   Vec3 moveTargetPoint = Vec3.ZERO;
   BlockPos anchorPoint = BlockPos.ZERO;
   Phantom.AttackPhase attackPhase = Phantom.AttackPhase.CIRCLE;

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new Phantom.PhantomAttackStrategyGoal());
      this.goalSelector.addGoal(2, new Phantom.PhantomSweepAttackGoal());
      this.goalSelector.addGoal(3, new Phantom.PhantomCircleAroundAnchorGoal());
      this.targetSelector.addGoal(1, new Phantom.PhantomAttackPlayerTargetGoal());
   }

   boolean canAttack(ServerLevel arg0_m1bd3ade6004d5fa6, LivingEntity arg1_m1bd3ade6004d5fa6, TargetingConditions arg2_m1bd3ade6004d5fa6) {
      return arg2_m1bd3ade6004d5fa6.test(arg0_m1bd3ade6004d5fa6, this, arg1_m1bd3ade6004d5fa6);
   }

   @Override
   protected float getSoundVolume() {
      return 1.0F;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.PHANTOM_AMBIENT;
   }

   public int getPhantomSize() {
      return this.entityData.get(ID_SIZE);
   }

   @Override
   public boolean canAttackType(EntityType<?> arg0_m3cccab7519d35ebd) {
      return true;
   }

   @Override
   public void aiStep() {
      if (this.isAlive() && this.isSunBurnTick()) {
         this.igniteForSeconds(8.0F);
      }

      super.aiStep();
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_mb4073c0b27d6802a) {
      return true;
   }

   public int getUniqueFlapTickOffset() {
      return this.getId() * 3;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return true;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m7bebf5bf6f7e7544) {
      if (ID_SIZE.equals(arg0_m7bebf5bf6f7e7544)) {
         this.updatePhantomSizeInfo();
      }

      super.onSyncedDataUpdated(arg0_m7bebf5bf6f7e7544);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m96f783ed345beea6) {
      super.readAdditionalSaveData(arg0_m96f783ed345beea6);
      if (arg0_m96f783ed345beea6.contains("AX")) {
         this.anchorPoint = new BlockPos(arg0_m96f783ed345beea6.getInt("AX"), arg0_m96f783ed345beea6.getInt("AY"), arg0_m96f783ed345beea6.getInt("AZ"));
      }

      this.setPhantomSize(arg0_m96f783ed345beea6.getInt("Size"));
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m43989a3251720fe7,
      DifficultyInstance arg1_m43989a3251720fe7,
      EntitySpawnReason arg2_m43989a3251720fe7,
      @Nullable SpawnGroupData arg3_m43989a3251720fe7
   ) {
      this.anchorPoint = this.blockPosition().above(5);
      this.setPhantomSize(0);
      return super.finalizeSpawn(arg0_m43989a3251720fe7, arg1_m43989a3251720fe7, arg2_m43989a3251720fe7, arg3_m43989a3251720fe7);
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m3f7e211883e6f00b) {
      int local2_1_m3f7e211883e6f00b = this.getPhantomSize();
      EntityDimensions local3_2_m3f7e211883e6f00b = super.getDefaultDimensions(arg0_m3f7e211883e6f00b);
      return local3_2_m3f7e211883e6f00b.scale(1.0F + 0.15F * local2_1_m3f7e211883e6f00b);
   }

   @Override
   public boolean isFlapping() {
      return (this.getUniqueFlapTickOffset() + this.tickCount) % TICKS_PER_FLAP == 0;
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.HOSTILE;
   }

   public void setPhantomSize(int arg0_m733157abd50a7260) {
      this.entityData.set(ID_SIZE, Mth.clamp(arg0_m733157abd50a7260, 0, 64));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m6cc883e4163d6a18) {
      super.addAdditionalSaveData(arg0_m6cc883e4163d6a18);
      arg0_m6cc883e4163d6a18.putInt("AX", this.anchorPoint.getX());
      arg0_m6cc883e4163d6a18.putInt("AY", this.anchorPoint.getY());
      arg0_m6cc883e4163d6a18.putInt("AZ", this.anchorPoint.getZ());
      arg0_m6cc883e4163d6a18.putInt("Size", this.getPhantomSize());
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         float local1_1_mc1e76de70190b9ce = Mth.cos((this.getUniqueFlapTickOffset() + this.tickCount) * 7.448451F * (float) (Math.PI / 180.0) + (float) Math.PI);
         float local2_2_mc1e76de70190b9ce = Mth.cos(
            (this.getUniqueFlapTickOffset() + this.tickCount + 1) * 7.448451F * (float) (Math.PI / 180.0) + (float) Math.PI
         );
         if (local1_1_mc1e76de70190b9ce > 0.0F && local2_2_mc1e76de70190b9ce <= 0.0F) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.PHANTOM_FLAP,
                  this.getSoundSource(),
                  0.95F + this.random.nextFloat() * 0.05F,
                  0.95F + this.random.nextFloat() * 0.05F,
                  false
               );
         }

         float local3_4_mc1e76de70190b9ce = this.getBbWidth() * 1.48F;
         float local4_5_mc1e76de70190b9ce = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)) * local3_4_mc1e76de70190b9ce;
         float local5_6_mc1e76de70190b9ce = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)) * local3_4_mc1e76de70190b9ce;
         float local6_7_mc1e76de70190b9ce = (0.3F + local1_1_mc1e76de70190b9ce * 0.45F) * this.getBbHeight() * 2.5F;
         this.level()
            .addParticle(
               ParticleTypes.MYCELIUM,
               this.getX() + local4_5_mc1e76de70190b9ce,
               this.getY() + local6_7_mc1e76de70190b9ce,
               this.getZ() + local5_6_mc1e76de70190b9ce,
               0.0,
               0.0,
               0.0
            );
         this.level()
            .addParticle(
               ParticleTypes.MYCELIUM,
               this.getX() - local4_5_mc1e76de70190b9ce,
               this.getY() + local6_7_mc1e76de70190b9ce,
               this.getZ() - local5_6_mc1e76de70190b9ce,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new Phantom.PhantomBodyRotationControl(this);
   }

   private void updatePhantomSizeInfo() {
      this.refreshDimensions();
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(6 + this.getPhantomSize());
   }

   public Phantom(EntityType<? extends Phantom> arg0_m862a9b853f507899, Level arg1_m862a9b853f507899) {
      super(arg0_m862a9b853f507899, arg1_m862a9b853f507899);
      this.xpReward = 5;
      this.moveControl = new Phantom.PhantomMoveControl(this);
      this.lookControl = new Phantom.PhantomLookControl(this);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PHANTOM_DEATH;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mc1b0ee15f15e7f22) {
      super.defineSynchedData(arg0_mc1b0ee15f15e7f22);
      arg0_mc1b0ee15f15e7f22.define(ID_SIZE, 0);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mf78a0b9150acea4d) {
      return SoundEvents.PHANTOM_HURT;
   }

   enum AttackPhase {
      CIRCLE,
      SWOOP;
   }

   class PhantomAttackPlayerTargetGoal extends Goal {
      private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0);
      private int nextScanTick = reducedTickDelay(20);

      @Override
      public boolean canUse() {
         if (this.nextScanTick > 0) {
            this.nextScanTick--;
            return false;
         }

         this.nextScanTick = reducedTickDelay(60);
         ServerLevel var1 = getServerLevel(Phantom.this.level());
         java.util.List<net.minecraft.world.entity.player.Player> var2 = var1.getNearbyPlayers(this.attackTargeting, Phantom.this, Phantom.this.getBoundingBox().inflate(16.0, 64.0, 16.0));
         if (!var2.isEmpty()) {
            var2.sort(Comparator.<Entity, Double>comparing(Entity::getY).reversed());

            for (Player var4 : var2) {
               if (Phantom.this.canAttack(var1, var4, TargetingConditions.DEFAULT)) {
                  Phantom.this.setTarget(var4);
                  return true;
               }
            }
         }

         return false;
      }

      @Override
      public boolean canContinueToUse() {
         LivingEntity var1 = Phantom.this.getTarget();
         return var1 != null ? Phantom.this.canAttack(getServerLevel(Phantom.this.level()), var1, TargetingConditions.DEFAULT) : false;
      }
   }

   class PhantomAttackStrategyGoal extends Goal {
      private int nextSweepTick;

      @Override
      public void tick() {
         if (Phantom.this.attackPhase == Phantom.AttackPhase.CIRCLE) {
            this.nextSweepTick--;
            if (this.nextSweepTick <= 0) {
               Phantom.this.attackPhase = Phantom.AttackPhase.SWOOP;
               this.setAnchorAboveTarget();
               this.nextSweepTick = this.adjustedTickDelay((8 + Phantom.this.random.nextInt(4)) * 20);
               Phantom.this.playSound(SoundEvents.PHANTOM_SWOOP, 10.0F, 0.95F + Phantom.this.random.nextFloat() * 0.1F);
            }
         }
      }

      @Override
      public void stop() {
         Phantom.this.anchorPoint = Phantom.this.level()
            .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, Phantom.this.anchorPoint)
            .above(10 + Phantom.this.random.nextInt(20));
      }

      @Override
      public void start() {
         this.nextSweepTick = this.adjustedTickDelay(10);
         Phantom.this.attackPhase = Phantom.AttackPhase.CIRCLE;
         this.setAnchorAboveTarget();
      }

      private void setAnchorAboveTarget() {
         Phantom.this.anchorPoint = Phantom.this.getTarget().blockPosition().above(20 + Phantom.this.random.nextInt(20));
         if (Phantom.this.anchorPoint.getY() < Phantom.this.level().getSeaLevel()) {
            Phantom.this.anchorPoint = new BlockPos(Phantom.this.anchorPoint.getX(), Phantom.this.level().getSeaLevel() + 1, Phantom.this.anchorPoint.getZ());
         }
      }

      @Override
      public boolean canUse() {
         LivingEntity var1 = Phantom.this.getTarget();
         return var1 != null ? Phantom.this.canAttack(getServerLevel(Phantom.this.level()), var1, TargetingConditions.DEFAULT) : false;
      }
   }

   class PhantomBodyRotationControl extends BodyRotationControl {
      public PhantomBodyRotationControl(Mob var2) {
         super(var2);
      }

      @Override
      public void clientTick() {
         Phantom.this.yHeadRot = Phantom.this.yBodyRot;
         Phantom.this.yBodyRot = Phantom.this.getYRot();
      }
   }

   class PhantomCircleAroundAnchorGoal extends Phantom.PhantomMoveTargetGoal {
      private float angle;
      private float distance;
      private float height;
      private float clockwise;

      @Override
      public void tick() {
         if (Phantom.this.random.nextInt(this.adjustedTickDelay(350)) == 0) {
            this.height = -4.0F + Phantom.this.random.nextFloat() * 9.0F;
         }

         if (Phantom.this.random.nextInt(this.adjustedTickDelay(250)) == 0) {
            this.distance++;
            if (this.distance > 15.0F) {
               this.distance = 5.0F;
               this.clockwise = -this.clockwise;
            }
         }

         if (Phantom.this.random.nextInt(this.adjustedTickDelay(450)) == 0) {
            this.angle = Phantom.this.random.nextFloat() * 2.0F * (float) Math.PI;
            this.selectNext();
         }

         if (this.touchingTarget()) {
            this.selectNext();
         }

         if (Phantom.this.moveTargetPoint.y < Phantom.this.getY() && !Phantom.this.level().isEmptyBlock(Phantom.this.blockPosition().below(1))) {
            this.height = Math.max(1.0F, this.height);
            this.selectNext();
         }

         if (Phantom.this.moveTargetPoint.y > Phantom.this.getY() && !Phantom.this.level().isEmptyBlock(Phantom.this.blockPosition().above(1))) {
            this.height = Math.min(-1.0F, this.height);
            this.selectNext();
         }
      }

      @Override
      public void start() {
         this.distance = 5.0F + Phantom.this.random.nextFloat() * 10.0F;
         this.height = -4.0F + Phantom.this.random.nextFloat() * 9.0F;
         this.clockwise = Phantom.this.random.nextBoolean() ? 1.0F : -1.0F;
         this.selectNext();
      }

      private void selectNext() {
         if (BlockPos.ZERO.equals(Phantom.this.anchorPoint)) {
            Phantom.this.anchorPoint = Phantom.this.blockPosition();
         }

         this.angle = this.angle + this.clockwise * 15.0F * (float) (Math.PI / 180.0);
         Phantom.this.moveTargetPoint = Vec3.atLowerCornerOf(Phantom.this.anchorPoint)
            .add(this.distance * Mth.cos(this.angle), -4.0F + this.height, this.distance * Mth.sin(this.angle));
      }

      @Override
      public boolean canUse() {
         return Phantom.this.getTarget() == null || Phantom.this.attackPhase == Phantom.AttackPhase.CIRCLE;
      }
   }

   static class PhantomLookControl extends LookControl {
      public PhantomLookControl(Mob var1) {
         super(var1);
      }

      @Override
      public void tick() {
      }
   }

   class PhantomMoveControl extends MoveControl {
      private float speed = 0.1F;

      public PhantomMoveControl(Mob arg1_m7a93f297040d56bd) {
         super(arg1_m7a93f297040d56bd);
      }

      @Override
      public void tick() {
         if (Phantom.this.horizontalCollision) {
            Phantom.this.setYRot(Phantom.this.getYRot() + 180.0F);
            this.speed = 0.1F;
         }

         double local1_2_m832f21f86c711cf3 = Phantom.this.moveTargetPoint.x - Phantom.this.getX();
         double local3_3_m832f21f86c711cf3 = Phantom.this.moveTargetPoint.y - Phantom.this.getY();
         double local5_4_m832f21f86c711cf3 = Phantom.this.moveTargetPoint.z - Phantom.this.getZ();
         double local7_5_m832f21f86c711cf3 = Math.sqrt(
            local1_2_m832f21f86c711cf3 * local1_2_m832f21f86c711cf3 + local5_4_m832f21f86c711cf3 * local5_4_m832f21f86c711cf3
         );
         if (Math.abs(local7_5_m832f21f86c711cf3) > 1.0E-5F) {
            double local9_6_m832f21f86c711cf3 = 1.0 - Math.abs(local3_3_m832f21f86c711cf3 * 0.7F) / local7_5_m832f21f86c711cf3;
            local1_2_m832f21f86c711cf3 *= local9_6_m832f21f86c711cf3;
            local5_4_m832f21f86c711cf3 *= local9_6_m832f21f86c711cf3;
            local7_5_m832f21f86c711cf3 = Math.sqrt(
               local1_2_m832f21f86c711cf3 * local1_2_m832f21f86c711cf3 + local5_4_m832f21f86c711cf3 * local5_4_m832f21f86c711cf3
            );
            double local11_7_m832f21f86c711cf3 = Math.sqrt(
               local1_2_m832f21f86c711cf3 * local1_2_m832f21f86c711cf3
                  + local5_4_m832f21f86c711cf3 * local5_4_m832f21f86c711cf3
                  + local3_3_m832f21f86c711cf3 * local3_3_m832f21f86c711cf3
            );
            float local13_8_m832f21f86c711cf3 = Phantom.this.getYRot();
            float local14_9_m832f21f86c711cf3 = (float)Mth.atan2(local5_4_m832f21f86c711cf3, local1_2_m832f21f86c711cf3);
            float local15_10_m832f21f86c711cf3 = Mth.wrapDegrees(Phantom.this.getYRot() + 90.0F);
            float local16_11_m832f21f86c711cf3 = Mth.wrapDegrees(local14_9_m832f21f86c711cf3 * (180.0F / (float)Math.PI));
            Phantom.this.setYRot(Mth.approachDegrees(local15_10_m832f21f86c711cf3, local16_11_m832f21f86c711cf3, 4.0F) - 90.0F);
            Phantom.this.yBodyRot = Phantom.this.getYRot();
            if (Mth.degreesDifferenceAbs(local13_8_m832f21f86c711cf3, Phantom.this.getYRot()) < 3.0F) {
               this.speed = Mth.approach(this.speed, 1.8F, 0.005F * (1.8F / this.speed));
            } else {
               this.speed = Mth.approach(this.speed, 0.2F, 0.025F);
            }

            float local17_14_m832f21f86c711cf3 = (float)(-(Mth.atan2(-local3_3_m832f21f86c711cf3, local7_5_m832f21f86c711cf3) * 180.0 / (float) Math.PI));
            Phantom.this.setXRot(local17_14_m832f21f86c711cf3);
            float local18_15_m832f21f86c711cf3 = Phantom.this.getYRot() + 90.0F;
            double local19_16_m832f21f86c711cf3 = this.speed * Mth.cos(local18_15_m832f21f86c711cf3 * (float) (Math.PI / 180.0))
               * Math.abs(local1_2_m832f21f86c711cf3 / local11_7_m832f21f86c711cf3);
            double local21_17_m832f21f86c711cf3 = this.speed * Mth.sin(local18_15_m832f21f86c711cf3 * (float) (Math.PI / 180.0))
               * Math.abs(local5_4_m832f21f86c711cf3 / local11_7_m832f21f86c711cf3);
            double local23_18_m832f21f86c711cf3 = this.speed * Mth.sin(local17_14_m832f21f86c711cf3 * (float) (Math.PI / 180.0))
               * Math.abs(local3_3_m832f21f86c711cf3 / local11_7_m832f21f86c711cf3);
            Vec3 local25_19_m832f21f86c711cf3 = Phantom.this.getDeltaMovement();
            Phantom.this.setDeltaMovement(
               local25_19_m832f21f86c711cf3.add(
                  new Vec3(local19_16_m832f21f86c711cf3, local23_18_m832f21f86c711cf3, local21_17_m832f21f86c711cf3)
                     .subtract(local25_19_m832f21f86c711cf3)
                     .scale(0.2)
               )
            );
         }
      }
   }

   abstract class PhantomMoveTargetGoal extends Goal {
      public PhantomMoveTargetGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      protected boolean touchingTarget() {
         return Phantom.this.moveTargetPoint.distanceToSqr(Phantom.this.getX(), Phantom.this.getY(), Phantom.this.getZ()) < 4.0;
      }
   }

   class PhantomSweepAttackGoal extends Phantom.PhantomMoveTargetGoal {
      private static final int CAT_SEARCH_TICK_DELAY = 20;
      private boolean isScaredOfCat;
      private int catSearchTick;

      @Override
      public void stop() {
         Phantom.this.setTarget(null);
         Phantom.this.attackPhase = Phantom.AttackPhase.CIRCLE;
      }

      @Override
      public void start() {
      }

      @Override
      public void tick() {
         LivingEntity var1 = Phantom.this.getTarget();
         if (var1 != null) {
            Phantom.this.moveTargetPoint = new Vec3(var1.getX(), var1.getY(0.5), var1.getZ());
            if (Phantom.this.getBoundingBox().inflate(0.2F).intersects(var1.getBoundingBox())) {
               Phantom.this.doHurtTarget(getServerLevel(Phantom.this.level()), var1);
               Phantom.this.attackPhase = Phantom.AttackPhase.CIRCLE;
               if (!Phantom.this.isSilent()) {
                  Phantom.this.level().levelEvent(1039, Phantom.this.blockPosition(), 0);
               }
            } else if (Phantom.this.horizontalCollision || Phantom.this.hurtTime > 0) {
               Phantom.this.attackPhase = Phantom.AttackPhase.CIRCLE;
            }
         }
      }

      @Override
      public boolean canContinueToUse() {
         LivingEntity var1 = Phantom.this.getTarget();
         if (var1 == null) {
            return false;
         } else if (!var1.isAlive()) {
            return false;
         } else if (var1 instanceof Player var2 && (var1.isSpectator() || var2.isCreative())) {
            return false;
         } else {
            if (!this.canUse()) {
               return false;
            }

            if (Phantom.this.tickCount > this.catSearchTick) {
               this.catSearchTick = Phantom.this.tickCount + 20;
               java.util.List<net.minecraft.world.entity.animal.Cat> var5 = Phantom.this.level().getEntitiesOfClass(Cat.class, Phantom.this.getBoundingBox().inflate(16.0), EntitySelector.ENTITY_STILL_ALIVE);

               for (Cat var4 : var5) {
                  var4.hiss();
               }

               this.isScaredOfCat = !var5.isEmpty();
            }

            return !this.isScaredOfCat;
         }
      }

      @Override
      public boolean canUse() {
         return Phantom.this.getTarget() != null && Phantom.this.attackPhase == Phantom.AttackPhase.SWOOP;
      }
   }
}

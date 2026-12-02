package net.minecraft.world.entity.monster;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Ravager extends Raider {
   private static final Predicate<Entity> ROAR_TARGET_WITH_GRIEFING = arg0_m4f7ab2d00690952f -> !(arg0_m4f7ab2d00690952f instanceof Ravager)
      && arg0_m4f7ab2d00690952f.isAlive();
   private static final Predicate<Entity> ROAR_TARGET_WITHOUT_GRIEFING = arg0_ma636a5a4b92ffa04 -> ROAR_TARGET_WITH_GRIEFING.test(arg0_ma636a5a4b92ffa04)
      && !arg0_ma636a5a4b92ffa04.getType().equals(EntityType.ARMOR_STAND);
   private static final Predicate<LivingEntity> ROAR_TARGET_ON_CLIENT = arg0_m9b7b91bfcec2dc45 -> !(arg0_m9b7b91bfcec2dc45 instanceof Ravager)
      && arg0_m9b7b91bfcec2dc45.isAlive()
      && arg0_m9b7b91bfcec2dc45.isControlledByLocalInstance();
   private static final double BASE_MOVEMENT_SPEED = 0.3;
   private static final double ATTACK_MOVEMENT_SPEED = 0.35;
   private static final int STUNNED_COLOR = 8356754;
   private static final float STUNNED_COLOR_BLUE = 0.57254905F;
   private static final float STUNNED_COLOR_GREEN = 0.5137255F;
   private static final float STUNNED_COLOR_RED = 0.49803922F;
   public static final int ATTACK_DURATION = 10;
   public static final int STUN_DURATION = 40;
   private int attackTick;
   private int stunnedTick;
   private int roarTick;

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mf895f91e678bd604) {
      return SoundEvents.RAVAGER_HURT;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.isAlive()) {
         if (this.isImmobile()) {
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0);
         } else {
            double local1_4_me3bde48f0b9a56c3 = this.getTarget() != null ? 0.35 : 0.3;
            double local3_5_me3bde48f0b9a56c3 = this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue();
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(Mth.lerp(0.1, local3_5_me3bde48f0b9a56c3, local1_4_me3bde48f0b9a56c3));
         }

         if (this.level() instanceof ServerLevel local1_7_me3bde48f0b9a56c3
            && this.horizontalCollision
            && local1_7_me3bde48f0b9a56c3.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            boolean local2_8_me3bde48f0b9a56c3 = false;
            AABB local3_9_me3bde48f0b9a56c3 = this.getBoundingBox().inflate(0.2);

            for (BlockPos local5_11_me3bde48f0b9a56c3 : BlockPos.betweenClosed(
               Mth.floor(local3_9_me3bde48f0b9a56c3.minX),
               Mth.floor(local3_9_me3bde48f0b9a56c3.minY),
               Mth.floor(local3_9_me3bde48f0b9a56c3.minZ),
               Mth.floor(local3_9_me3bde48f0b9a56c3.maxX),
               Mth.floor(local3_9_me3bde48f0b9a56c3.maxY),
               Mth.floor(local3_9_me3bde48f0b9a56c3.maxZ)
            )) {
               BlockState local6_12_me3bde48f0b9a56c3 = local1_7_me3bde48f0b9a56c3.getBlockState(local5_11_me3bde48f0b9a56c3);
               Block local7_13_me3bde48f0b9a56c3 = local6_12_me3bde48f0b9a56c3.getBlock();
               if (local7_13_me3bde48f0b9a56c3 instanceof LeavesBlock) {
                  local2_8_me3bde48f0b9a56c3 = local1_7_me3bde48f0b9a56c3.destroyBlock(local5_11_me3bde48f0b9a56c3, true, this) || local2_8_me3bde48f0b9a56c3;
               }
            }

            if (!local2_8_me3bde48f0b9a56c3 && this.onGround()) {
               this.jumpFromGround();
            }
         }

         if (this.roarTick > 0) {
            this.roarTick--;
            if (this.roarTick == 10) {
               this.roar();
            }
         }

         if (this.attackTick > 0) {
            this.attackTick--;
         }

         if (this.stunnedTick > 0) {
            this.stunnedTick--;
            this.stunEffect();
            if (this.stunnedTick == 0) {
               this.playSound(SoundEvents.RAVAGER_ROAR, 1.0F, 1.0F);
               this.roarTick = 20;
            }
         }
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.RAVAGER_DEATH;
   }

   @Override
   protected void playStepSound(BlockPos arg0_m25585b6641ab1447, BlockState arg1_m25585b6641ab1447) {
      this.playSound(SoundEvents.RAVAGER_STEP, 0.15F, 1.0F);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m0a7cc0f3d2b54bb8) {
      super.readAdditionalSaveData(arg0_m0a7cc0f3d2b54bb8);
      this.attackTick = arg0_m0a7cc0f3d2b54bb8.getInt("AttackTick");
      this.stunnedTick = arg0_m0a7cc0f3d2b54bb8.getInt("StunTick");
      this.roarTick = arg0_m0a7cc0f3d2b54bb8.getInt("RoarTick");
   }

   @Override
   protected void blockedByShield(LivingEntity arg0_m2bbb53a5d246a6d6) {
      if (this.roarTick == 0) {
         if (this.random.nextDouble() < 0.5) {
            this.stunnedTick = 40;
            this.playSound(SoundEvents.RAVAGER_STUNNED, 1.0F, 1.0F);
            this.level().broadcastEntityEvent(this, (byte)39);
            arg0_m2bbb53a5d246a6d6.push(this);
         } else {
            this.strongKnockback(arg0_m2bbb53a5d246a6d6);
         }

         arg0_m2bbb53a5d246a6d6.hurtMarked = true;
      }
   }

   @Override
   public void handleEntityEvent(byte arg0_m4871e21a9e5d751f) {
      if (arg0_m4871e21a9e5d751f == 4) {
         this.attackTick = 10;
         this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0F, 1.0F);
      } else if (arg0_m4871e21a9e5d751f == 39) {
         this.stunnedTick = 40;
      }

      super.handleEntityEvent(arg0_m4871e21a9e5d751f);
   }

   @Override
   protected void updateControlFlags() {
      boolean local1_4_mcbbc23595c9961ff = !(this.getControllingPassenger() instanceof Mob)
         || this.getControllingPassenger().getType().is(EntityTypeTags.RAIDERS);
      boolean local2_7_mcbbc23595c9961ff = !(this.getVehicle() instanceof AbstractBoat);
      this.goalSelector.setControlFlag(Goal.Flag.MOVE, local1_4_mcbbc23595c9961ff);
      this.goalSelector.setControlFlag(Goal.Flag.JUMP, local1_4_mcbbc23595c9961ff && local2_7_mcbbc23595c9961ff);
      this.goalSelector.setControlFlag(Goal.Flag.LOOK, local1_4_mcbbc23595c9961ff);
      this.goalSelector.setControlFlag(Goal.Flag.TARGET, local1_4_mcbbc23595c9961ff);
   }

   public Ravager(EntityType<? extends Ravager> arg0_mcd7a73295e602350, Level arg1_mcd7a73295e602350) {
      super(arg0_mcd7a73295e602350, arg1_mcd7a73295e602350);
      this.xpReward = 20;
      this.setPathfindingMalus(PathType.LEAVES, 0.0F);
   }

   public int getAttackTick() {
      return this.attackTick;
   }

   @Override
   public void applyRaidBuffs(ServerLevel arg0_m45d5b97195531c5b, int arg1_m45d5b97195531c5b, boolean arg2_m45d5b97195531c5b) {
   }

   private void roar() {
      if (this.isAlive()) {
         if (this.level() instanceof ServerLevel local1_1_mcdbab563c92b96a1) {
            Predicate<Entity> local2_4_mcdbab563c92b96a1 = local1_1_mcdbab563c92b96a1.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
               ? ROAR_TARGET_WITH_GRIEFING
               : ROAR_TARGET_WITHOUT_GRIEFING;

            for (LivingEntity local4_6_mcdbab563c92b96a1 : this.level()
               .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0), local2_4_mcdbab563c92b96a1)) {
               if (!(local4_6_mcdbab563c92b96a1 instanceof AbstractIllager)) {
                  local4_6_mcdbab563c92b96a1.hurtServer(local1_1_mcdbab563c92b96a1, this.damageSources().mobAttack(this), 6.0F);
               }

               if (!(local4_6_mcdbab563c92b96a1 instanceof Player)) {
                  this.strongKnockback(local4_6_mcdbab563c92b96a1);
               }
            }

            this.gameEvent(GameEvent.ENTITY_ACTION);
         } else {
            for (LivingEntity local3_13_mcdbab563c92b96a1 : this.level()
               .getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.0), ROAR_TARGET_ON_CLIENT)) {
               this.strongKnockback(local3_13_mcdbab563c92b96a1);
            }

            Vec3 local2_16_mcdbab563c92b96a1 = this.getBoundingBox().getCenter();

            for (int local3_17_mcdbab563c92b96a1 = 0; local3_17_mcdbab563c92b96a1 < 40; local3_17_mcdbab563c92b96a1++) {
               double local4_18_mcdbab563c92b96a1 = this.random.nextGaussian() * 0.2;
               double local6_19_mcdbab563c92b96a1 = this.random.nextGaussian() * 0.2;
               double local8_20_mcdbab563c92b96a1 = this.random.nextGaussian() * 0.2;
               this.level()
                  .addParticle(
                     ParticleTypes.POOF,
                     local2_16_mcdbab563c92b96a1.x,
                     local2_16_mcdbab563c92b96a1.y,
                     local2_16_mcdbab563c92b96a1.z,
                     local4_18_mcdbab563c92b96a1,
                     local6_19_mcdbab563c92b96a1,
                     local8_20_mcdbab563c92b96a1
                  );
            }
         }
      }
   }

   private void stunEffect() {
      if (this.random.nextInt(6) == 0) {
         double local1_1_m707b4bcac8673d0b = this.getX()
            - this.getBbWidth() * Math.sin(this.yBodyRot * (float) (Math.PI / 180.0))
            + (this.random.nextDouble() * 0.6 - 0.3);
         double local3_2_m707b4bcac8673d0b = this.getY() + this.getBbHeight() - 0.3;
         double local5_3_m707b4bcac8673d0b = this.getZ()
            + this.getBbWidth() * Math.cos(this.yBodyRot * (float) (Math.PI / 180.0))
            + (this.random.nextDouble() * 0.6 - 0.3);
         this.level()
            .addParticle(
               ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.49803922F, 0.5137255F, 0.57254905F),
               local1_1_m707b4bcac8673d0b,
               local3_2_m707b4bcac8673d0b,
               local5_3_m707b4bcac8673d0b,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_ma5c15fc60b1dbf69, Entity arg1_ma5c15fc60b1dbf69) {
      this.attackTick = 10;
      arg0_ma5c15fc60b1dbf69.broadcastEntityEvent(this, (byte)4);
      this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0F, 1.0F);
      return super.doHurtTarget(arg0_ma5c15fc60b1dbf69, arg1_ma5c15fc60b1dbf69);
   }

   @Override
   public boolean canBeLeader() {
      return false;
   }

   @Override
   protected AABB getAttackBoundingBox() {
      AABB local1_1_m7b951514fdfac30a = super.getAttackBoundingBox();
      return local1_1_m7b951514fdfac30a.deflate(0.05, 0.0, 0.05);
   }

   @Override
   public int getMaxHeadYRot() {
      return 45;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.75)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.ATTACK_KNOCKBACK, 1.5)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.4));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector
         .addGoal(
            4,
            new NearestAttackableTargetGoal<>(
               this, AbstractVillager.class, true, (arg0_m739abd43030c6de3, arg1_m739abd43030c6de3) -> !arg0_m739abd43030c6de3.isBaby()
            )
         );
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
   }

   private void strongKnockback(Entity arg0_ma69c9ff78e59cb87) {
      double local2_1_ma69c9ff78e59cb87 = arg0_ma69c9ff78e59cb87.getX() - this.getX();
      double local4_2_ma69c9ff78e59cb87 = arg0_ma69c9ff78e59cb87.getZ() - this.getZ();
      double local6_3_ma69c9ff78e59cb87 = Math.max(
         local2_1_ma69c9ff78e59cb87 * local2_1_ma69c9ff78e59cb87 + local4_2_ma69c9ff78e59cb87 * local4_2_ma69c9ff78e59cb87, 0.001
      );
      arg0_ma69c9ff78e59cb87.push(
         local2_1_ma69c9ff78e59cb87 / local6_3_ma69c9ff78e59cb87 * 4.0, 0.2, local4_2_ma69c9ff78e59cb87 / local6_3_ma69c9ff78e59cb87 * 4.0
      );
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.RAVAGER_CELEBRATE;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m417cc4e866c793ea) {
      super.addAdditionalSaveData(arg0_m417cc4e866c793ea);
      arg0_m417cc4e866c793ea.putInt("AttackTick", this.attackTick);
      arg0_m417cc4e866c793ea.putInt("StunTick", this.stunnedTick);
      arg0_m417cc4e866c793ea.putInt("RoarTick", this.roarTick);
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.RAVAGER_AMBIENT;
   }

   public int getStunnedTick() {
      return this.stunnedTick;
   }

   @Override
   protected boolean isImmobile() {
      return super.isImmobile() || this.attackTick > 0 || this.stunnedTick > 0 || this.roarTick > 0;
   }

   @Override
   public boolean hasLineOfSight(Entity arg0_meadd768bd90910e9) {
      return this.stunnedTick <= 0 && this.roarTick <= 0 ? super.hasLineOfSight(arg0_meadd768bd90910e9) : false;
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_m158ce4f8f897619b) {
      return !arg0_m158ce4f8f897619b.containsAnyLiquid(this.getBoundingBox());
   }

   public int getRoarTick() {
      return this.roarTick;
   }
}

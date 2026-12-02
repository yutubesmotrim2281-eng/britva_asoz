package net.minecraft.world.entity.boss.wither;

import com.google.common.collect.ImmutableList;
import java.util.EnumSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class WitherBoss extends Monster implements RangedAttackMob {
   private static final EntityDataAccessor<Integer> DATA_TARGET_A = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_TARGET_B = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_TARGET_C = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
   private static final List<EntityDataAccessor<Integer>> DATA_TARGETS = ImmutableList.of(DATA_TARGET_A, DATA_TARGET_B, DATA_TARGET_C);
   private static final EntityDataAccessor<Integer> DATA_ID_INV = SynchedEntityData.defineId(WitherBoss.class, EntityDataSerializers.INT);
   private static final int INVULNERABLE_TICKS = 220;
   private final float[] xRotHeads = new float[2];
   private final float[] yRotHeads = new float[2];
   private final float[] xRotOHeads = new float[2];
   private final float[] yRotOHeads = new float[2];
   private final int[] nextHeadUpdate = new int[2];
   private final int[] idleHeadUpdates = new int[2];
   private int destroyBlocksTick;
   private final ServerBossEvent bossEvent = (ServerBossEvent)new ServerBossEvent(
         this.getDisplayName(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS
      )
      .setDarkenScreen(true);
   private static final TargetingConditions.Selector LIVING_ENTITY_SELECTOR = (arg0_m3041edd157f84c06, arg1_m3041edd157f84c06) -> !arg0_m3041edd157f84c06.getType()
         .is(EntityTypeTags.WITHER_FRIENDS)
      && arg0_m3041edd157f84c06.attackable();
   private static final TargetingConditions TARGETING_CONDITIONS = TargetingConditions.forCombat().range(20.0).selector(LIVING_ENTITY_SELECTOR);

   @Override
   public boolean hurtServer(ServerLevel arg0_mef24a302f9a0a891, DamageSource arg1_mef24a302f9a0a891, float arg2_mef24a302f9a0a891) {
      if (this.isInvulnerableTo(arg0_mef24a302f9a0a891, arg1_mef24a302f9a0a891)) {
         return false;
      }

      if (arg1_mef24a302f9a0a891.is(DamageTypeTags.WITHER_IMMUNE_TO) || arg1_mef24a302f9a0a891.getEntity() instanceof WitherBoss) {
         return false;
      }

      if (this.getInvulnerableTicks() > 0 && !arg1_mef24a302f9a0a891.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }

      if (this.isPowered()) {
         Entity local4_5_mef24a302f9a0a891 = arg1_mef24a302f9a0a891.getDirectEntity();
         if (local4_5_mef24a302f9a0a891 instanceof AbstractArrow || local4_5_mef24a302f9a0a891 instanceof WindCharge) {
            return false;
         }
      }

      Entity local4_8_mef24a302f9a0a891 = arg1_mef24a302f9a0a891.getEntity();
      if (local4_8_mef24a302f9a0a891 != null && local4_8_mef24a302f9a0a891.getType().is(EntityTypeTags.WITHER_FRIENDS)) {
         return false;
      }

      if (this.destroyBlocksTick <= 0) {
         this.destroyBlocksTick = 20;
      }

      for (int local5_11_mef24a302f9a0a891 = 0; local5_11_mef24a302f9a0a891 < this.idleHeadUpdates.length; local5_11_mef24a302f9a0a891++) {
         this.idleHeadUpdates[local5_11_mef24a302f9a0a891] = this.idleHeadUpdates[local5_11_mef24a302f9a0a891] + 3;
      }

      return super.hurtServer(arg0_mef24a302f9a0a891, arg1_mef24a302f9a0a891, arg2_mef24a302f9a0a891);
   }

   private double getHeadX(int arg0_m30eb60623b3b1531) {
      if (arg0_m30eb60623b3b1531 <= 0) {
         return this.getX();
      }

      float local2_2_m30eb60623b3b1531 = (this.yBodyRot + 180 * (arg0_m30eb60623b3b1531 - 1)) * (float) (Math.PI / 180.0);
      float local3_3_m30eb60623b3b1531 = Mth.cos(local2_2_m30eb60623b3b1531);
      return this.getX() + local3_3_m30eb60623b3b1531 * 1.3 * this.getScale();
   }

   public boolean isPowered() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   public void setInvulnerableTicks(int arg0_m9768ffbecb73f32c) {
      this.entityData.set(DATA_ID_INV, arg0_m9768ffbecb73f32c);
   }

   @Override
   public boolean canBeAffected(MobEffectInstance arg0_mfbeacaf5ec2df6d4) {
      return arg0_mfbeacaf5ec2df6d4.is(MobEffects.WITHER) ? false : super.canBeAffected(arg0_mfbeacaf5ec2df6d4);
   }

   public void makeInvulnerable() {
      this.setInvulnerableTicks(220);
      this.bossEvent.setProgress(0.0F);
      this.setHealth(this.getMaxHealth() / 3.0F);
   }

   public WitherBoss(EntityType<? extends WitherBoss> arg0_m7fd3b7c064138224, Level arg1_m7fd3b7c064138224) {
      super(arg0_m7fd3b7c064138224, arg1_m7fd3b7c064138224);
      this.moveControl = new FlyingMoveControl(this, 10, false);
      this.setHealth(this.getMaxHealth());
      this.xpReward = 50;
   }

   public float[] getHeadYRots() {
      return this.yRotHeads;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m03bc6810ac793971) {
      super.readAdditionalSaveData(arg0_m03bc6810ac793971);
      this.setInvulnerableTicks(arg0_m03bc6810ac793971.getInt("Invul"));
      if (this.hasCustomName()) {
         this.bossEvent.setName(this.getDisplayName());
      }
   }

   private void performRangedAttack(
      int arg0_mac4e1bc3e91d832e, double arg1_mac4e1bc3e91d832e, double arg2_mac4e1bc3e91d832e, double arg3_mac4e1bc3e91d832e, boolean arg4_mac4e1bc3e91d832e
   ) {
      if (!this.isSilent()) {
         this.level().levelEvent(null, 1024, this.blockPosition(), 0);
      }

      double local9_2_mac4e1bc3e91d832e = this.getHeadX(arg0_mac4e1bc3e91d832e);
      double local11_3_mac4e1bc3e91d832e = this.getHeadY(arg0_mac4e1bc3e91d832e);
      double local13_4_mac4e1bc3e91d832e = this.getHeadZ(arg0_mac4e1bc3e91d832e);
      double local15_5_mac4e1bc3e91d832e = arg1_mac4e1bc3e91d832e - local9_2_mac4e1bc3e91d832e;
      double local17_6_mac4e1bc3e91d832e = arg2_mac4e1bc3e91d832e - local11_3_mac4e1bc3e91d832e;
      double local19_7_mac4e1bc3e91d832e = arg3_mac4e1bc3e91d832e - local13_4_mac4e1bc3e91d832e;
      Vec3 local21_8_mac4e1bc3e91d832e = new Vec3(local15_5_mac4e1bc3e91d832e, local17_6_mac4e1bc3e91d832e, local19_7_mac4e1bc3e91d832e);
      WitherSkull local22_9_mac4e1bc3e91d832e = new WitherSkull(this.level(), this, local21_8_mac4e1bc3e91d832e.normalize());
      local22_9_mac4e1bc3e91d832e.setOwner(this);
      if (arg4_mac4e1bc3e91d832e) {
         local22_9_mac4e1bc3e91d832e.setDangerous(true);
      }

      local22_9_mac4e1bc3e91d832e.setPos(local9_2_mac4e1bc3e91d832e, local11_3_mac4e1bc3e91d832e, local13_4_mac4e1bc3e91d832e);
      this.level().addFreshEntity(local22_9_mac4e1bc3e91d832e);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m57d1f5b38af82eba) {
      return SoundEvents.WITHER_HURT;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m4c52cd17661581aa) {
      FlyingPathNavigation local2_1_m4c52cd17661581aa = new FlyingPathNavigation(this, arg0_m4c52cd17661581aa);
      local2_1_m4c52cd17661581aa.setCanOpenDoors(false);
      local2_1_m4c52cd17661581aa.setCanFloat(true);
      return local2_1_m4c52cd17661581aa;
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m1d6c092047fa2c90) {
      if (this.getInvulnerableTicks() > 0) {
         int local2_1_m1d6c092047fa2c90 = this.getInvulnerableTicks() - 1;
         this.bossEvent.setProgress(1.0F - local2_1_m1d6c092047fa2c90 / 220.0F);
         if (local2_1_m1d6c092047fa2c90 <= 0) {
            arg0_m1d6c092047fa2c90.explode(this, this.getX(), this.getEyeY(), this.getZ(), 7.0F, false, Level.ExplosionInteraction.MOB);
            if (!this.isSilent()) {
               arg0_m1d6c092047fa2c90.globalLevelEvent(1023, this.blockPosition(), 0);
            }
         }

         this.setInvulnerableTicks(local2_1_m1d6c092047fa2c90);
         if (this.tickCount % 10 == 0) {
            this.heal(10.0F);
         }
      } else {
         super.customServerAiStep(arg0_m1d6c092047fa2c90);

         for (int local2_5_m1d6c092047fa2c90 = 1; local2_5_m1d6c092047fa2c90 < 3; local2_5_m1d6c092047fa2c90++) {
            if (this.tickCount >= this.nextHeadUpdate[local2_5_m1d6c092047fa2c90 - 1]) {
               this.nextHeadUpdate[local2_5_m1d6c092047fa2c90 - 1] = this.tickCount + 10 + this.random.nextInt(10);
               if ((arg0_m1d6c092047fa2c90.getDifficulty() == Difficulty.NORMAL || arg0_m1d6c092047fa2c90.getDifficulty() == Difficulty.HARD)
                  && this.idleHeadUpdates[local2_5_m1d6c092047fa2c90 - 1]++ > 15) {
                  float local3_7_m1d6c092047fa2c90 = 10.0F;
                  float local4_8_m1d6c092047fa2c90 = 5.0F;
                  double local5_9_m1d6c092047fa2c90 = Mth.nextDouble(this.random, this.getX() - 10.0, this.getX() + 10.0);
                  double local7_10_m1d6c092047fa2c90 = Mth.nextDouble(this.random, this.getY() - 5.0, this.getY() + 5.0);
                  double local9_11_m1d6c092047fa2c90 = Mth.nextDouble(this.random, this.getZ() - 10.0, this.getZ() + 10.0);
                  this.performRangedAttack(
                     local2_5_m1d6c092047fa2c90 + 1, local5_9_m1d6c092047fa2c90, local7_10_m1d6c092047fa2c90, local9_11_m1d6c092047fa2c90, true
                  );
                  this.idleHeadUpdates[local2_5_m1d6c092047fa2c90 - 1] = 0;
               }

               int local3_13_m1d6c092047fa2c90 = this.getAlternativeTarget(local2_5_m1d6c092047fa2c90);
               if (local3_13_m1d6c092047fa2c90 > 0) {
                  LivingEntity local4_14_m1d6c092047fa2c90 = (LivingEntity)arg0_m1d6c092047fa2c90.getEntity(local3_13_m1d6c092047fa2c90);
                  if (local4_14_m1d6c092047fa2c90 != null
                     && this.canAttack(local4_14_m1d6c092047fa2c90)
                     && !(this.distanceToSqr(local4_14_m1d6c092047fa2c90) > 900.0)
                     && this.hasLineOfSight(local4_14_m1d6c092047fa2c90)) {
                     this.performRangedAttack(local2_5_m1d6c092047fa2c90 + 1, local4_14_m1d6c092047fa2c90);
                     this.nextHeadUpdate[local2_5_m1d6c092047fa2c90 - 1] = this.tickCount + 40 + this.random.nextInt(20);
                     this.idleHeadUpdates[local2_5_m1d6c092047fa2c90 - 1] = 0;
                  } else {
                     this.setAlternativeTarget(local2_5_m1d6c092047fa2c90, 0);
                  }
               } else {
                  List<LivingEntity> local4_18_m1d6c092047fa2c90 = arg0_m1d6c092047fa2c90.getNearbyEntities(
                     LivingEntity.class, TARGETING_CONDITIONS, this, this.getBoundingBox().inflate(20.0, 8.0, 20.0)
                  );
                  if (!local4_18_m1d6c092047fa2c90.isEmpty()) {
                     LivingEntity local5_19_m1d6c092047fa2c90 = local4_18_m1d6c092047fa2c90.get(this.random.nextInt(local4_18_m1d6c092047fa2c90.size()));
                     this.setAlternativeTarget(local2_5_m1d6c092047fa2c90, local5_19_m1d6c092047fa2c90.getId());
                  }
               }
            }
         }

         if (this.getTarget() != null) {
            this.setAlternativeTarget(0, this.getTarget().getId());
         } else {
            this.setAlternativeTarget(0, 0);
         }

         if (this.destroyBlocksTick > 0) {
            this.destroyBlocksTick--;
            if (this.destroyBlocksTick == 0 && arg0_m1d6c092047fa2c90.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
               boolean local2_24_m1d6c092047fa2c90 = false;
               int local3_25_m1d6c092047fa2c90 = Mth.floor(this.getBbWidth() / 2.0F + 1.0F);
               int local4_26_m1d6c092047fa2c90 = Mth.floor(this.getBbHeight());

               for (BlockPos local6_28_m1d6c092047fa2c90 : BlockPos.betweenClosed(
                  this.getBlockX() - local3_25_m1d6c092047fa2c90,
                  this.getBlockY(),
                  this.getBlockZ() - local3_25_m1d6c092047fa2c90,
                  this.getBlockX() + local3_25_m1d6c092047fa2c90,
                  this.getBlockY() + local4_26_m1d6c092047fa2c90,
                  this.getBlockZ() + local3_25_m1d6c092047fa2c90
               )) {
                  BlockState local7_29_m1d6c092047fa2c90 = arg0_m1d6c092047fa2c90.getBlockState(local6_28_m1d6c092047fa2c90);
                  if (canDestroy(local7_29_m1d6c092047fa2c90)) {
                     local2_24_m1d6c092047fa2c90 = arg0_m1d6c092047fa2c90.destroyBlock(local6_28_m1d6c092047fa2c90, true, this) || local2_24_m1d6c092047fa2c90;
                  }
               }

               if (local2_24_m1d6c092047fa2c90) {
                  arg0_m1d6c092047fa2c90.levelEvent(null, 1022, this.blockPosition(), 0);
               }
            }
         }

         if (this.tickCount % 20 == 0) {
            this.heal(1.0F);
         }

         this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
      }
   }

   private void performRangedAttack(int arg0_mfd86cf46e9b1b22b, LivingEntity arg1_mfd86cf46e9b1b22b) {
      this.performRangedAttack(
         arg0_mfd86cf46e9b1b22b,
         arg1_mfd86cf46e9b1b22b.getX(),
         arg1_mfd86cf46e9b1b22b.getY() + arg1_mfd86cf46e9b1b22b.getEyeHeight() * 0.5,
         arg1_mfd86cf46e9b1b22b.getZ(),
         arg0_mfd86cf46e9b1b22b == 0 && this.random.nextFloat() < 0.001F
      );
   }

   public float[] getHeadXRots() {
      return this.xRotHeads;
   }

   @Override
   public boolean canUsePortal(boolean arg0_md24b3d86d92c24bc) {
      return false;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m2bdcc2b645c4e952) {
      super.addAdditionalSaveData(arg0_m2bdcc2b645c4e952);
      arg0_m2bdcc2b645c4e952.putInt("Invul", this.getInvulnerableTicks());
   }

   public void setAlternativeTarget(int arg0_m8e121e358d3e0878, int arg1_m8e121e358d3e0878) {
      this.entityData.set(DATA_TARGETS.get(arg0_m8e121e358d3e0878), arg1_m8e121e358d3e0878);
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m6f5508f4b9d7f24e, DamageSource arg1_m6f5508f4b9d7f24e, boolean arg2_m6f5508f4b9d7f24e) {
      super.dropCustomDeathLoot(arg0_m6f5508f4b9d7f24e, arg1_m6f5508f4b9d7f24e, arg2_m6f5508f4b9d7f24e);
      ItemEntity local4_1_m6f5508f4b9d7f24e = this.spawnAtLocation(arg0_m6f5508f4b9d7f24e, Items.NETHER_STAR);
      if (local4_1_m6f5508f4b9d7f24e != null) {
         local4_1_m6f5508f4b9d7f24e.setExtendedLifetime();
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mebb60b59c1e8e1d1) {
      super.defineSynchedData(arg0_mebb60b59c1e8e1d1);
      arg0_mebb60b59c1e8e1d1.define(DATA_TARGET_A, 0);
      arg0_mebb60b59c1e8e1d1.define(DATA_TARGET_B, 0);
      arg0_mebb60b59c1e8e1d1.define(DATA_TARGET_C, 0);
      arg0_mebb60b59c1e8e1d1.define(DATA_ID_INV, 0);
   }

   public static boolean canDestroy(BlockState arg0_m54b09a6792e3340f) {
      return !arg0_m54b09a6792e3340f.isAir() && !arg0_m54b09a6792e3340f.is(BlockTags.WITHER_IMMUNE);
   }

   @Override
   public void aiStep() {
      Vec3 local1_1_m936354527b03603c = this.getDeltaMovement().multiply(1.0, 0.6, 1.0);
      if (!this.level().isClientSide && this.getAlternativeTarget(0) > 0) {
         Entity local2_2_m936354527b03603c = this.level().getEntity(this.getAlternativeTarget(0));
         if (local2_2_m936354527b03603c != null) {
            double local3_3_m936354527b03603c = local1_1_m936354527b03603c.y;
            if (this.getY() < local2_2_m936354527b03603c.getY() || !this.isPowered() && this.getY() < local2_2_m936354527b03603c.getY() + 5.0) {
               local3_3_m936354527b03603c = Math.max(0.0, local3_3_m936354527b03603c);
               local3_3_m936354527b03603c += 0.3 - local3_3_m936354527b03603c * 0.6F;
            }

            local1_1_m936354527b03603c = new Vec3(local1_1_m936354527b03603c.x, local3_3_m936354527b03603c, local1_1_m936354527b03603c.z);
            Vec3 local5_6_m936354527b03603c = new Vec3(local2_2_m936354527b03603c.getX() - this.getX(), 0.0, local2_2_m936354527b03603c.getZ() - this.getZ());
            if (local5_6_m936354527b03603c.horizontalDistanceSqr() > 9.0) {
               Vec3 local6_7_m936354527b03603c = local5_6_m936354527b03603c.normalize();
               local1_1_m936354527b03603c = local1_1_m936354527b03603c.add(
                  local6_7_m936354527b03603c.x * 0.3 - local1_1_m936354527b03603c.x * 0.6,
                  0.0,
                  local6_7_m936354527b03603c.z * 0.3 - local1_1_m936354527b03603c.z * 0.6
               );
            }
         }
      }

      this.setDeltaMovement(local1_1_m936354527b03603c);
      if (local1_1_m936354527b03603c.horizontalDistanceSqr() > 0.05) {
         this.setYRot((float)Mth.atan2(local1_1_m936354527b03603c.z, local1_1_m936354527b03603c.x) * (180.0F / (float)Math.PI) - 90.0F);
      }

      super.aiStep();

      for (int local2_10_m936354527b03603c = 0; local2_10_m936354527b03603c < 2; local2_10_m936354527b03603c++) {
         this.yRotOHeads[local2_10_m936354527b03603c] = this.yRotHeads[local2_10_m936354527b03603c];
         this.xRotOHeads[local2_10_m936354527b03603c] = this.xRotHeads[local2_10_m936354527b03603c];
      }

      for (int local2_12_m936354527b03603c = 0; local2_12_m936354527b03603c < 2; local2_12_m936354527b03603c++) {
         int local3_13_m936354527b03603c = this.getAlternativeTarget(local2_12_m936354527b03603c + 1);
         Entity local4_14_m936354527b03603c = null;
         if (local3_13_m936354527b03603c > 0) {
            local4_14_m936354527b03603c = this.level().getEntity(local3_13_m936354527b03603c);
         }

         if (local4_14_m936354527b03603c != null) {
            double local5_16_m936354527b03603c = this.getHeadX(local2_12_m936354527b03603c + 1);
            double local7_17_m936354527b03603c = this.getHeadY(local2_12_m936354527b03603c + 1);
            double local9_18_m936354527b03603c = this.getHeadZ(local2_12_m936354527b03603c + 1);
            double local11_19_m936354527b03603c = local4_14_m936354527b03603c.getX() - local5_16_m936354527b03603c;
            double local13_20_m936354527b03603c = local4_14_m936354527b03603c.getEyeY() - local7_17_m936354527b03603c;
            double local15_21_m936354527b03603c = local4_14_m936354527b03603c.getZ() - local9_18_m936354527b03603c;
            double local17_22_m936354527b03603c = Math.sqrt(
               local11_19_m936354527b03603c * local11_19_m936354527b03603c + local15_21_m936354527b03603c * local15_21_m936354527b03603c
            );
            float local19_23_m936354527b03603c = (float)(Mth.atan2(local15_21_m936354527b03603c, local11_19_m936354527b03603c) * 180.0 / (float) Math.PI)
               - 90.0F;
            float local20_24_m936354527b03603c = (float)(-(Mth.atan2(local13_20_m936354527b03603c, local17_22_m936354527b03603c) * 180.0 / (float) Math.PI));
            this.xRotHeads[local2_12_m936354527b03603c] = this.rotlerp(this.xRotHeads[local2_12_m936354527b03603c], local20_24_m936354527b03603c, 40.0F);
            this.yRotHeads[local2_12_m936354527b03603c] = this.rotlerp(this.yRotHeads[local2_12_m936354527b03603c], local19_23_m936354527b03603c, 10.0F);
         } else {
            this.yRotHeads[local2_12_m936354527b03603c] = this.rotlerp(this.yRotHeads[local2_12_m936354527b03603c], this.yBodyRot, 10.0F);
         }
      }

      boolean local2_29_m936354527b03603c = this.isPowered();

      for (int local3_30_m936354527b03603c = 0; local3_30_m936354527b03603c < 3; local3_30_m936354527b03603c++) {
         double local4_31_m936354527b03603c = this.getHeadX(local3_30_m936354527b03603c);
         double local6_32_m936354527b03603c = this.getHeadY(local3_30_m936354527b03603c);
         double local8_33_m936354527b03603c = this.getHeadZ(local3_30_m936354527b03603c);
         float local10_34_m936354527b03603c = 0.3F * this.getScale();
         this.level()
            .addParticle(
               ParticleTypes.SMOKE,
               local4_31_m936354527b03603c + this.random.nextGaussian() * local10_34_m936354527b03603c,
               local6_32_m936354527b03603c + this.random.nextGaussian() * local10_34_m936354527b03603c,
               local8_33_m936354527b03603c + this.random.nextGaussian() * local10_34_m936354527b03603c,
               0.0,
               0.0,
               0.0
            );
         if (local2_29_m936354527b03603c && this.level().random.nextInt(4) == 0) {
            this.level()
               .addParticle(
                  ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7F, 0.7F, 0.5F),
                  local4_31_m936354527b03603c + this.random.nextGaussian() * local10_34_m936354527b03603c,
                  local6_32_m936354527b03603c + this.random.nextGaussian() * local10_34_m936354527b03603c,
                  local8_33_m936354527b03603c + this.random.nextGaussian() * local10_34_m936354527b03603c,
                  0.0,
                  0.0,
                  0.0
               );
         }
      }

      if (this.getInvulnerableTicks() > 0) {
         float local3_37_m936354527b03603c = 3.3F * this.getScale();

         for (int local4_38_m936354527b03603c = 0; local4_38_m936354527b03603c < 3; local4_38_m936354527b03603c++) {
            this.level()
               .addParticle(
                  ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.7F, 0.7F, 0.9F),
                  this.getX() + this.random.nextGaussian(),
                  this.getY() + this.random.nextFloat() * local3_37_m936354527b03603c,
                  this.getZ() + this.random.nextGaussian(),
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 300.0)
         .add(Attributes.MOVEMENT_SPEED, 0.6F)
         .add(Attributes.FLYING_SPEED, 0.6F)
         .add(Attributes.FOLLOW_RANGE, 40.0)
         .add(Attributes.ARMOR, 4.0);
   }

   @Override
   public void makeStuckInBlock(BlockState arg0_m2cad542f59761222, Vec3 arg1_m2cad542f59761222) {
   }

   @Override
   public void checkDespawn() {
      if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.shouldDespawnInPeaceful()) {
         this.discard();
      } else {
         this.noActionTime = 0;
      }
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m9f76557138dc0a65, float arg1_m9f76557138dc0a65) {
      this.performRangedAttack(0, arg0_m9f76557138dc0a65);
   }

   @Override
   public boolean addEffect(MobEffectInstance arg0_ma07c3e299a57c01c, @Nullable Entity arg1_ma07c3e299a57c01c) {
      return false;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new WitherBoss.WitherDoNothingGoal());
      this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 20.0F));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomFlyingGoal(this, 1.0));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, false, false, LIVING_ENTITY_SELECTOR));
   }

   @Override
   public void startSeenByPlayer(ServerPlayer arg0_mecc3cf434c48b4a3) {
      super.startSeenByPlayer(arg0_mecc3cf434c48b4a3);
      this.bossEvent.addPlayer(arg0_mecc3cf434c48b4a3);
   }

   private double getHeadY(int arg0_m3ec4da364f1685b9) {
      float local2_3_m3ec4da364f1685b9 = arg0_m3ec4da364f1685b9 <= 0 ? 3.0F : 2.2F;
      return this.getY() + local2_3_m3ec4da364f1685b9 * this.getScale();
   }

   private float rotlerp(float arg0_m2c43651923cb07e0, float arg1_m2c43651923cb07e0, float arg2_m2c43651923cb07e0) {
      float local4_1_m2c43651923cb07e0 = Mth.wrapDegrees(arg1_m2c43651923cb07e0 - arg0_m2c43651923cb07e0);
      if (local4_1_m2c43651923cb07e0 > arg2_m2c43651923cb07e0) {
         local4_1_m2c43651923cb07e0 = arg2_m2c43651923cb07e0;
      }

      if (local4_1_m2c43651923cb07e0 < -arg2_m2c43651923cb07e0) {
         local4_1_m2c43651923cb07e0 = -arg2_m2c43651923cb07e0;
      }

      return arg0_m2c43651923cb07e0 + local4_1_m2c43651923cb07e0;
   }

   @Override
   protected boolean canRide(Entity arg0_m4605308f60907348) {
      return false;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITHER_AMBIENT;
   }

   public int getAlternativeTarget(int arg0_m98174be8f6095c1f) {
      return this.entityData.get(DATA_TARGETS.get(arg0_m98174be8f6095c1f));
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WITHER_DEATH;
   }

   public int getInvulnerableTicks() {
      return this.entityData.get(DATA_ID_INV);
   }

   @Override
   public void setCustomName(@Nullable Component arg0_mc22073cc24d280f2) {
      super.setCustomName(arg0_mc22073cc24d280f2);
      this.bossEvent.setName(this.getDisplayName());
   }

   private double getHeadZ(int arg0_m6467ece94641b4c7) {
      if (arg0_m6467ece94641b4c7 <= 0) {
         return this.getZ();
      }

      float local2_2_m6467ece94641b4c7 = (this.yBodyRot + 180 * (arg0_m6467ece94641b4c7 - 1)) * (float) (Math.PI / 180.0);
      float local3_3_m6467ece94641b4c7 = Mth.sin(local2_2_m6467ece94641b4c7);
      return this.getZ() + local3_3_m6467ece94641b4c7 * 1.3 * this.getScale();
   }

   @Override
   public void stopSeenByPlayer(ServerPlayer arg0_mdb5f65b2534cbc17) {
      super.stopSeenByPlayer(arg0_mdb5f65b2534cbc17);
      this.bossEvent.removePlayer(arg0_mdb5f65b2534cbc17);
   }

   class WitherDoNothingGoal extends Goal {
      @Override
      public boolean canUse() {
         return WitherBoss.this.getInvulnerableTicks() > 0;
      }

      public WitherDoNothingGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP, Goal.Flag.LOOK));
      }
   }
}

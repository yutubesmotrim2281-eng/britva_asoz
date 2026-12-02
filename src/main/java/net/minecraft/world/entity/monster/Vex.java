package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class Vex extends Monster implements TraceableEntity {
   public static final float FLAP_DEGREES_PER_TICK = 45.836624F;
   public static final int TICKS_PER_FLAP = Mth.ceil((float) (Math.PI * 5.0 / 4.0));
   protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Vex.class, EntityDataSerializers.BYTE);
   private static final int FLAG_IS_CHARGING = 1;
   @Nullable
   Mob owner;
   @Nullable
   private BlockPos boundOrigin;
   private boolean hasLimitedLife;
   private int limitedLifeTicks;

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_mea9f9ed538f25847, DifficultyInstance arg1_mea9f9ed538f25847) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
      this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
   }

   private void setVexFlag(int arg0_m91e6c8f969890314, boolean arg1_m91e6c8f969890314) {
      int local3_1_m91e6c8f969890314 = this.entityData.get(DATA_FLAGS_ID);
      if (arg1_m91e6c8f969890314) {
         local3_1_m91e6c8f969890314 |= arg0_m91e6c8f969890314;
      } else {
         local3_1_m91e6c8f969890314 &= ~arg0_m91e6c8f969890314;
      }

      this.entityData.set(DATA_FLAGS_ID, (byte)(local3_1_m91e6c8f969890314 & 0xFF));
   }

   public void setIsCharging(boolean arg0_m8f3aa0cf8df55726) {
      this.setVexFlag(1, arg0_m8f3aa0cf8df55726);
   }

   public void setOwner(Mob arg0_m95af175aad5cd0b5) {
      this.owner = arg0_m95af175aad5cd0b5;
   }

   public void setLimitedLife(int arg0_m918a333251685208) {
      this.hasLimitedLife = true;
      this.limitedLifeTicks = arg0_m918a333251685208;
   }

   @Override
   public void restoreFrom(Entity arg0_m662f57f663fa9770) {
      super.restoreFrom(arg0_m662f57f663fa9770);
      if (arg0_m662f57f663fa9770 instanceof Vex local2_1_m662f57f663fa9770) {
         this.owner = local2_1_m662f57f663fa9770.getOwner();
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mac09c80db191a14e) {
      super.addAdditionalSaveData(arg0_mac09c80db191a14e);
      if (this.boundOrigin != null) {
         arg0_mac09c80db191a14e.putInt("BoundX", this.boundOrigin.getX());
         arg0_mac09c80db191a14e.putInt("BoundY", this.boundOrigin.getY());
         arg0_mac09c80db191a14e.putInt("BoundZ", this.boundOrigin.getZ());
      }

      if (this.hasLimitedLife) {
         arg0_mac09c80db191a14e.putInt("LifeTicks", this.limitedLifeTicks);
      }
   }

   @Override
   public boolean isFlapping() {
      return this.tickCount % TICKS_PER_FLAP == 0;
   }

   @Override
   protected boolean isAffectedByBlocks() {
      return !this.isRemoved();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.VEX_DEATH;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mee5fc028ac10c157,
      DifficultyInstance arg1_mee5fc028ac10c157,
      EntitySpawnReason arg2_mee5fc028ac10c157,
      @Nullable SpawnGroupData arg3_mee5fc028ac10c157
   ) {
      RandomSource local5_1_mee5fc028ac10c157 = arg0_mee5fc028ac10c157.getRandom();
      this.populateDefaultEquipmentSlots(local5_1_mee5fc028ac10c157, arg1_mee5fc028ac10c157);
      this.populateDefaultEquipmentEnchantments(arg0_mee5fc028ac10c157, local5_1_mee5fc028ac10c157, arg1_mee5fc028ac10c157);
      return super.finalizeSpawn(arg0_mee5fc028ac10c157, arg1_mee5fc028ac10c157, arg2_mee5fc028ac10c157, arg3_mee5fc028ac10c157);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mc86fe508bbb9c615) {
      return SoundEvents.VEX_HURT;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m63adb66daf829445) {
      super.defineSynchedData(arg0_m63adb66daf829445);
      arg0_m63adb66daf829445.define(DATA_FLAGS_ID, (byte)0);
   }

   @Override
   public void tick() {
      this.noPhysics = true;
      super.tick();
      this.noPhysics = false;
      this.setNoGravity(true);
      if (this.hasLimitedLife && --this.limitedLifeTicks <= 0) {
         this.limitedLifeTicks = 20;
         this.hurt(this.damageSources().starve(), 1.0F);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m10406988961958ca) {
      super.readAdditionalSaveData(arg0_m10406988961958ca);
      if (arg0_m10406988961958ca.contains("BoundX")) {
         this.boundOrigin = new BlockPos(
            arg0_m10406988961958ca.getInt("BoundX"), arg0_m10406988961958ca.getInt("BoundY"), arg0_m10406988961958ca.getInt("BoundZ")
         );
      }

      if (arg0_m10406988961958ca.contains("LifeTicks")) {
         this.setLimitedLife(arg0_m10406988961958ca.getInt("LifeTicks"));
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ATTACK_DAMAGE, 4.0);
   }

   private boolean getVexFlag(int arg0_m68f0c941cc30d460) {
      int local2_1_m68f0c941cc30d460 = this.entityData.get(DATA_FLAGS_ID);
      return (local2_1_m68f0c941cc30d460 & arg0_m68f0c941cc30d460) != 0;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(4, new Vex.VexChargeAttackGoal());
      this.goalSelector.addGoal(8, new Vex.VexRandomMoveGoal());
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
      this.targetSelector.addGoal(2, new Vex.VexCopyOwnerTargetGoal(this));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.VEX_AMBIENT;
   }

   public boolean isCharging() {
      return this.getVexFlag(1);
   }

   @Nullable
   public BlockPos getBoundOrigin() {
      return this.boundOrigin;
   }

   public Vex(EntityType<? extends Vex> arg0_ma42522d806441fd1, Level arg1_ma42522d806441fd1) {
      super(arg0_ma42522d806441fd1, arg1_ma42522d806441fd1);
      this.moveControl = new Vex.VexMoveControl(this);
      this.xpReward = 3;
   }

   @Override
   public float getLightLevelDependentMagicValue() {
      return 1.0F;
   }

   @Nullable
   public Mob getOwner() {
      return this.owner;
   }

   public void setBoundOrigin(@Nullable BlockPos arg0_m0adf5c19a37a460a) {
      this.boundOrigin = arg0_m0adf5c19a37a460a;
   }

   class VexChargeAttackGoal extends Goal {
      @Override
      public void stop() {
         Vex.this.setIsCharging(false);
      }

      @Override
      public void tick() {
         LivingEntity local1_1_m00390683756a6847 = Vex.this.getTarget();
         if (local1_1_m00390683756a6847 != null) {
            if (Vex.this.getBoundingBox().intersects(local1_1_m00390683756a6847.getBoundingBox())) {
               Vex.this.doHurtTarget(getServerLevel(Vex.this.level()), local1_1_m00390683756a6847);
               Vex.this.setIsCharging(false);
            } else {
               double local2_3_m00390683756a6847 = Vex.this.distanceToSqr(local1_1_m00390683756a6847);
               if (local2_3_m00390683756a6847 < 9.0) {
                  Vec3 local4_4_m00390683756a6847 = local1_1_m00390683756a6847.getEyePosition();
                  Vex.this.moveControl.setWantedPosition(local4_4_m00390683756a6847.x, local4_4_m00390683756a6847.y, local4_4_m00390683756a6847.z, 1.0);
               }
            }
         }
      }

      public VexChargeAttackGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public boolean canContinueToUse() {
         return Vex.this.getMoveControl().hasWanted() && Vex.this.isCharging() && Vex.this.getTarget() != null && Vex.this.getTarget().isAlive();
      }

      @Override
      public boolean canUse() {
         LivingEntity local1_1_m12a049e9669c99b8 = Vex.this.getTarget();
         return local1_1_m12a049e9669c99b8 != null
               && local1_1_m12a049e9669c99b8.isAlive()
               && !Vex.this.getMoveControl().hasWanted()
               && Vex.this.random.nextInt(reducedTickDelay(7)) == 0
            ? Vex.this.distanceToSqr(local1_1_m12a049e9669c99b8) > 4.0
            : false;
      }

      @Override
      public void start() {
         LivingEntity local1_1_m06dc353ea9436ef5 = Vex.this.getTarget();
         if (local1_1_m06dc353ea9436ef5 != null) {
            Vec3 local2_2_m06dc353ea9436ef5 = local1_1_m06dc353ea9436ef5.getEyePosition();
            Vex.this.moveControl.setWantedPosition(local2_2_m06dc353ea9436ef5.x, local2_2_m06dc353ea9436ef5.y, local2_2_m06dc353ea9436ef5.z, 1.0);
         }

         Vex.this.setIsCharging(true);
         Vex.this.playSound(SoundEvents.VEX_CHARGE, 1.0F, 1.0F);
      }
   }

   class VexCopyOwnerTargetGoal extends TargetGoal {
      private final TargetingConditions copyOwnerTargeting = TargetingConditions.forNonCombat().ignoreLineOfSight().ignoreInvisibilityTesting();

      @Override
      public void start() {
         Vex.this.setTarget(Vex.this.owner.getTarget());
         super.start();
      }

      public VexCopyOwnerTargetGoal(PathfinderMob var2) {
         super(var2, false);
      }

      @Override
      public boolean canUse() {
         return Vex.this.owner != null && Vex.this.owner.getTarget() != null && this.canAttack(Vex.this.owner.getTarget(), this.copyOwnerTargeting);
      }
   }

   class VexMoveControl extends MoveControl {
      @Override
      public void tick() {
         if (this.operation == MoveControl.Operation.MOVE_TO) {
            Vec3 local1_1_m2fb05894989bfbca = new Vec3(this.wantedX - Vex.this.getX(), this.wantedY - Vex.this.getY(), this.wantedZ - Vex.this.getZ());
            double local2_2_m2fb05894989bfbca = local1_1_m2fb05894989bfbca.length();
            if (local2_2_m2fb05894989bfbca < Vex.this.getBoundingBox().getSize()) {
               this.operation = MoveControl.Operation.WAIT;
               Vex.this.setDeltaMovement(Vex.this.getDeltaMovement().scale(0.5));
            } else {
               Vex.this.setDeltaMovement(
                  Vex.this.getDeltaMovement().add(local1_1_m2fb05894989bfbca.scale(this.speedModifier * 0.05 / local2_2_m2fb05894989bfbca))
               );
               if (Vex.this.getTarget() == null) {
                  Vec3 local4_4_m2fb05894989bfbca = Vex.this.getDeltaMovement();
                  Vex.this.setYRot(-((float)Mth.atan2(local4_4_m2fb05894989bfbca.x, local4_4_m2fb05894989bfbca.z)) * (180.0F / (float)Math.PI));
                  Vex.this.yBodyRot = Vex.this.getYRot();
               } else {
                  double local4_7_m2fb05894989bfbca = Vex.this.getTarget().getX() - Vex.this.getX();
                  double local6_8_m2fb05894989bfbca = Vex.this.getTarget().getZ() - Vex.this.getZ();
                  Vex.this.setYRot(-((float)Mth.atan2(local4_7_m2fb05894989bfbca, local6_8_m2fb05894989bfbca)) * (180.0F / (float)Math.PI));
                  Vex.this.yBodyRot = Vex.this.getYRot();
               }
            }
         }
      }

      public VexMoveControl(Vex arg1_m29e91cd20e78ae81) {
         super(arg1_m29e91cd20e78ae81);
      }
   }

   class VexRandomMoveGoal extends Goal {
      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public void tick() {
         BlockPos local1_1_m716cf1d21dead2b5 = Vex.this.getBoundOrigin();
         if (local1_1_m716cf1d21dead2b5 == null) {
            local1_1_m716cf1d21dead2b5 = Vex.this.blockPosition();
         }

         for (int local2_3_m716cf1d21dead2b5 = 0; local2_3_m716cf1d21dead2b5 < 3; local2_3_m716cf1d21dead2b5++) {
            BlockPos local3_4_m716cf1d21dead2b5 = local1_1_m716cf1d21dead2b5.offset(
               Vex.this.random.nextInt(15) - 7, Vex.this.random.nextInt(11) - 5, Vex.this.random.nextInt(15) - 7
            );
            if (Vex.this.level().isEmptyBlock(local3_4_m716cf1d21dead2b5)) {
               Vex.this.moveControl
                  .setWantedPosition(
                     local3_4_m716cf1d21dead2b5.getX() + 0.5, local3_4_m716cf1d21dead2b5.getY() + 0.5, local3_4_m716cf1d21dead2b5.getZ() + 0.5, 0.25
                  );
               if (Vex.this.getTarget() == null) {
                  Vex.this.getLookControl()
                     .setLookAt(
                        local3_4_m716cf1d21dead2b5.getX() + 0.5,
                        local3_4_m716cf1d21dead2b5.getY() + 0.5,
                        local3_4_m716cf1d21dead2b5.getZ() + 0.5,
                        180.0F,
                        20.0F
                     );
               }
               break;
            }
         }
      }

      public VexRandomMoveGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public boolean canUse() {
         return !Vex.this.getMoveControl().hasWanted() && Vex.this.random.nextInt(reducedTickDelay(7)) == 0;
      }
   }
}

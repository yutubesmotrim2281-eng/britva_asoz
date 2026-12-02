package net.minecraft.world.entity.animal;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreathAirGoal;
import net.minecraft.world.entity.ai.goal.DolphinJumpGoal;
import net.minecraft.world.entity.ai.goal.FollowBoatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

public class Dolphin extends AgeableWaterCreature {
   private static final EntityDataAccessor<BlockPos> TREASURE_POS = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.BLOCK_POS);
   private static final EntityDataAccessor<Boolean> GOT_FISH = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> MOISTNESS_LEVEL = SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.INT);
   static final TargetingConditions SWIM_WITH_PLAYER_TARGETING = TargetingConditions.forNonCombat().range(10.0).ignoreLineOfSight();
   public static final int TOTAL_AIR_SUPPLY = 4800;
   private static final int TOTAL_MOISTNESS_LEVEL = 2400;
   public static final Predicate<ItemEntity> ALLOWED_ITEMS = arg0_m748930418485b64d -> !arg0_m748930418485b64d.hasPickUpDelay()
      && arg0_m748930418485b64d.isAlive()
      && arg0_m748930418485b64d.isInWater();
   public static final float BABY_SCALE = 0.65F;

   public int getMoistnessLevel() {
      return this.entityData.get(MOISTNESS_LEVEL);
   }

   @Override
   public int getMaxAirSupply() {
      return 4800;
   }

   @Override
   public boolean canBeLeashed() {
      return true;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mf79007cdd1447c19) {
      return SoundEvents.DOLPHIN_HURT;
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.DOLPHIN_SWIM;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m257b3421f0b85b84) {
      return new WaterBoundPathNavigation(this, arg0_m257b3421f0b85b84);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m4922601adc4580fd) {
      super.addAdditionalSaveData(arg0_m4922601adc4580fd);
      arg0_m4922601adc4580fd.putInt("TreasurePosX", this.getTreasurePos().getX());
      arg0_m4922601adc4580fd.putInt("TreasurePosY", this.getTreasurePos().getY());
      arg0_m4922601adc4580fd.putInt("TreasurePosZ", this.getTreasurePos().getZ());
      arg0_m4922601adc4580fd.putBoolean("GotFish", this.gotFish());
      arg0_m4922601adc4580fd.putInt("Moistness", this.getMoistnessLevel());
   }

   public void setGotFish(boolean arg0_mf08f1c59ae541eff) {
      this.entityData.set(GOT_FISH, arg0_mf08f1c59ae541eff);
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return this.isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 1.2F).add(Attributes.ATTACK_DAMAGE, 3.0);
   }

   public Dolphin(EntityType<? extends Dolphin> arg0_m665e99db1e976789, Level arg1_m665e99db1e976789) {
      super(arg0_m665e99db1e976789, arg1_m665e99db1e976789);
      this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
      this.lookControl = new SmoothSwimmingLookControl(this, 10);
      this.setCanPickUpLoot(true);
   }

   @Override
   protected void pickUpItem(ServerLevel arg0_m7782ca9c64b0173c, ItemEntity arg1_m7782ca9c64b0173c) {
      if (this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
         ItemStack local3_1_m7782ca9c64b0173c = arg1_m7782ca9c64b0173c.getItem();
         if (this.canHoldItem(local3_1_m7782ca9c64b0173c)) {
            this.onItemPickup(arg1_m7782ca9c64b0173c);
            this.setItemSlot(EquipmentSlot.MAINHAND, local3_1_m7782ca9c64b0173c);
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.take(arg1_m7782ca9c64b0173c, local3_1_m7782ca9c64b0173c.getCount());
            arg1_m7782ca9c64b0173c.discard();
         }
      }
   }

   public void setMoisntessLevel(int arg0_m576da75085de6b6e) {
      this.entityData.set(MOISTNESS_LEVEL, arg0_m576da75085de6b6e);
   }

   private void addParticlesAroundSelf(ParticleOptions arg0_m52829c5fad629711) {
      for (int local2_1_m52829c5fad629711 = 0; local2_1_m52829c5fad629711 < 7; local2_1_m52829c5fad629711++) {
         double local3_2_m52829c5fad629711 = this.random.nextGaussian() * 0.01;
         double local5_3_m52829c5fad629711 = this.random.nextGaussian() * 0.01;
         double local7_4_m52829c5fad629711 = this.random.nextGaussian() * 0.01;
         this.level()
            .addParticle(
               arg0_m52829c5fad629711,
               this.getRandomX(1.0),
               this.getRandomY() + 0.2,
               this.getRandomZ(1.0),
               local3_2_m52829c5fad629711,
               local5_3_m52829c5fad629711,
               local7_4_m52829c5fad629711
            );
      }
   }

   @Override
   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_mecf7417ea36d024d) {
      return arg0_mecf7417ea36d024d == EquipmentSlot.MAINHAND && this.canPickUpLoot();
   }

   @Nullable
   public Dolphin getBreedOffspring(ServerLevel arg0_m6cc6a80a64e011ed, AgeableMob arg1_m6cc6a80a64e011ed) {
      return EntityType.DOLPHIN.create(arg0_m6cc6a80a64e011ed, EntitySpawnReason.BREEDING);
   }

   public void setTreasurePos(BlockPos arg0_mb2b7ef3d263a7fc1) {
      this.entityData.set(TREASURE_POS, arg0_mb2b7ef3d263a7fc1);
   }

   @Override
   public float getAgeScale() {
      return this.isBaby() ? 0.65F : 1.0F;
   }

   @Override
   public int getMaxHeadYRot() {
      return 1;
   }

   public boolean gotFish() {
      return this.entityData.get(GOT_FISH);
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_m657fd2d7375b83b5, InteractionHand arg1_m657fd2d7375b83b5) {
      ItemStack local3_1_m657fd2d7375b83b5 = arg0_m657fd2d7375b83b5.getItemInHand(arg1_m657fd2d7375b83b5);
      if (!local3_1_m657fd2d7375b83b5.isEmpty() && local3_1_m657fd2d7375b83b5.is(ItemTags.FISHES)) {
         if (!this.level().isClientSide) {
            this.playSound(SoundEvents.DOLPHIN_EAT, 1.0F, 1.0F);
         }

         if (this.isBaby()) {
            local3_1_m657fd2d7375b83b5.consume(1, arg0_m657fd2d7375b83b5);
            this.ageUp(getSpeedUpSecondsWhenFeeding(-this.age), true);
         } else {
            this.setGotFish(true);
            local3_1_m657fd2d7375b83b5.consume(1, arg0_m657fd2d7375b83b5);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_m657fd2d7375b83b5, arg1_m657fd2d7375b83b5);
      }
   }

   @Override
   protected int increaseAirSupply(int arg0_m5691a1bfd12b1a13) {
      return this.getMaxAirSupply();
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m1034488710296e6a) {
      int local2_1_m1034488710296e6a = arg0_m1034488710296e6a.getInt("TreasurePosX");
      int local3_2_m1034488710296e6a = arg0_m1034488710296e6a.getInt("TreasurePosY");
      int local4_3_m1034488710296e6a = arg0_m1034488710296e6a.getInt("TreasurePosZ");
      this.setTreasurePos(new BlockPos(local2_1_m1034488710296e6a, local3_2_m1034488710296e6a, local4_3_m1034488710296e6a));
      super.readAdditionalSaveData(arg0_m1034488710296e6a);
      this.setGotFish(arg0_m1034488710296e6a.getBoolean("GotFish"));
      this.setMoisntessLevel(arg0_m1034488710296e6a.getInt("Moistness"));
   }

   protected boolean closeToNextPos() {
      BlockPos local1_1_m417a7cb2f58ef042 = this.getNavigation().getTargetPos();
      return local1_1_m417a7cb2f58ef042 != null ? local1_1_m417a7cb2f58ef042.closerToCenterThan(this.position(), 12.0) : false;
   }

   public BlockPos getTreasurePos() {
      return this.entityData.get(TREASURE_POS);
   }

   @Override
   protected void handleAirSupply(int arg0_m164b636c56e3456c) {
   }

   @Override
   public void handleEntityEvent(byte arg0_m21dca614d2b9433b) {
      if (arg0_m21dca614d2b9433b == 38) {
         this.addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
      } else {
         super.handleEntityEvent(arg0_m21dca614d2b9433b);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mff641fbe9a300765) {
      super.defineSynchedData(arg0_mff641fbe9a300765);
      arg0_mff641fbe9a300765.define(TREASURE_POS, BlockPos.ZERO);
      arg0_mff641fbe9a300765.define(GOT_FISH, false);
      arg0_mff641fbe9a300765.define(MOISTNESS_LEVEL, 2400);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isNoAi()) {
         this.setAirSupply(this.getMaxAirSupply());
      } else {
         if (this.isInWaterRainOrBubble()) {
            this.setMoisntessLevel(2400);
         } else {
            this.setMoisntessLevel(this.getMoistnessLevel() - 1);
            if (this.getMoistnessLevel() <= 0) {
               this.hurt(this.damageSources().dryOut(), 1.0F);
            }

            if (this.onGround()) {
               this.setDeltaMovement(
                  this.getDeltaMovement().add((this.random.nextFloat() * 2.0F - 1.0F) * 0.2F, 0.5, (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F)
               );
               this.setYRot(this.random.nextFloat() * 360.0F);
               this.setOnGround(false);
               this.hasImpulse = true;
            }
         }

         if (this.level().isClientSide && this.isInWater() && this.getDeltaMovement().lengthSqr() > 0.03) {
            Vec3 local1_5_m4c85463d19eeb566 = this.getViewVector(0.0F);
            float local2_6_m4c85463d19eeb566 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)) * 0.3F;
            float local3_7_m4c85463d19eeb566 = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)) * 0.3F;
            float local4_8_m4c85463d19eeb566 = 1.2F - this.random.nextFloat() * 0.7F;

            for (int local5_9_m4c85463d19eeb566 = 0; local5_9_m4c85463d19eeb566 < 2; local5_9_m4c85463d19eeb566++) {
               this.level()
                  .addParticle(
                     ParticleTypes.DOLPHIN,
                     this.getX() - local1_5_m4c85463d19eeb566.x * local4_8_m4c85463d19eeb566 + local2_6_m4c85463d19eeb566,
                     this.getY() - local1_5_m4c85463d19eeb566.y,
                     this.getZ() - local1_5_m4c85463d19eeb566.z * local4_8_m4c85463d19eeb566 + local3_7_m4c85463d19eeb566,
                     0.0,
                     0.0,
                     0.0
                  );
               this.level()
                  .addParticle(
                     ParticleTypes.DOLPHIN,
                     this.getX() - local1_5_m4c85463d19eeb566.x * local4_8_m4c85463d19eeb566 - local2_6_m4c85463d19eeb566,
                     this.getY() - local1_5_m4c85463d19eeb566.y,
                     this.getZ() - local1_5_m4c85463d19eeb566.z * local4_8_m4c85463d19eeb566 - local3_7_m4c85463d19eeb566,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }
      }
   }

   @Override
   public boolean canAttack(LivingEntity arg0_m7ee1fbe3bacf5d78) {
      return !this.isBaby() && super.canAttack(arg0_m7ee1fbe3bacf5d78);
   }

   @Override
   public int getMaxHeadXRot() {
      return 1;
   }

   @Override
   protected SoundEvent getSwimSplashSound() {
      return SoundEvents.DOLPHIN_SPLASH;
   }

   @Override
   public void playAttackSound() {
      this.playSound(SoundEvents.DOLPHIN_ATTACK, 1.0F, 1.0F);
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.DOLPHIN_DEATH;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new BreathAirGoal(this));
      this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
      this.goalSelector.addGoal(1, new Dolphin.DolphinSwimToTreasureGoal(this));
      this.goalSelector.addGoal(2, new Dolphin.DolphinSwimWithPlayerGoal(this, 4.0));
      this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.0, 10));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(5, new DolphinJumpGoal(this, 10));
      this.goalSelector.addGoal(6, new MeleeAttackGoal(this, 1.2F, true));
      this.goalSelector.addGoal(8, new Dolphin.PlayWithItemsGoal());
      this.goalSelector.addGoal(8, new FollowBoatGoal(this));
      this.goalSelector.addGoal(9, new AvoidEntityGoal<>(this, Guardian.class, 8.0F, 1.0, 1.0));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Guardian.class).setAlertOthers());
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m8033b6adb327f1af,
      DifficultyInstance arg1_m8033b6adb327f1af,
      EntitySpawnReason arg2_m8033b6adb327f1af,
      @Nullable SpawnGroupData arg3_m8033b6adb327f1af
   ) {
      this.setAirSupply(this.getMaxAirSupply());
      this.setXRot(0.0F);
      SpawnGroupData local5_1_m8033b6adb327f1af = Objects.requireNonNullElseGet(arg3_m8033b6adb327f1af, () -> new AgeableMob.AgeableMobGroupData(0.1F));
      return super.finalizeSpawn(arg0_m8033b6adb327f1af, arg1_m8033b6adb327f1af, arg2_m8033b6adb327f1af, local5_1_m8033b6adb327f1af);
   }

   @Override
   public void travel(Vec3 arg0_m690a2eea1c352ddc) {
      if (this.isControlledByLocalInstance() && this.isInWater()) {
         this.moveRelative(this.getSpeed(), arg0_m690a2eea1c352ddc);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
         if (this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
         }
      } else {
         super.travel(arg0_m690a2eea1c352ddc);
      }
   }

   @Override
   protected boolean canRide(Entity arg0_m371835b6d8d55ba2) {
      return true;
   }

   static class DolphinSwimToTreasureGoal extends Goal {
      private final Dolphin dolphin;
      private boolean stuck;

      @Override
      public boolean canUse() {
         return this.dolphin.gotFish() && this.dolphin.getAirSupply() >= 100;
      }

      DolphinSwimToTreasureGoal(Dolphin var1) {
         this.dolphin = var1;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public void start() {
         if (this.dolphin.level() instanceof ServerLevel) {
            ServerLevel var1 = (ServerLevel)this.dolphin.level();
            this.stuck = false;
            this.dolphin.getNavigation().stop();
            BlockPos var2 = this.dolphin.blockPosition();
            BlockPos var3 = var1.findNearestMapStructure(StructureTags.DOLPHIN_LOCATED, var2, 50, false);
            if (var3 != null) {
               this.dolphin.setTreasurePos(var3);
               var1.broadcastEntityEvent(this.dolphin, (byte)38);
            } else {
               this.stuck = true;
            }
         }
      }

      @Override
      public void tick() {
         Level var1 = this.dolphin.level();
         if (this.dolphin.closeToNextPos() || this.dolphin.getNavigation().isDone()) {
            Vec3 var2 = Vec3.atCenterOf(this.dolphin.getTreasurePos());
            Vec3 var3 = DefaultRandomPos.getPosTowards(this.dolphin, 16, 1, var2, (float) (Math.PI / 8));
            if (var3 == null) {
               var3 = DefaultRandomPos.getPosTowards(this.dolphin, 8, 4, var2, (float) (Math.PI / 2));
            }

            if (var3 != null) {
               BlockPos var4 = BlockPos.containing(var3);
               if (!var1.getFluidState(var4).is(FluidTags.WATER) || !var1.getBlockState(var4).isPathfindable(PathComputationType.WATER)) {
                  var3 = DefaultRandomPos.getPosTowards(this.dolphin, 8, 5, var2, (float) (Math.PI / 2));
               }
            }

            if (var3 == null) {
               this.stuck = true;
               return;
            }

            this.dolphin.getLookControl().setLookAt(var3.x, var3.y, var3.z, this.dolphin.getMaxHeadYRot() + 20, this.dolphin.getMaxHeadXRot());
            this.dolphin.getNavigation().moveTo(var3.x, var3.y, var3.z, 1.3);
            if (var1.random.nextInt(this.adjustedTickDelay(80)) == 0) {
               var1.broadcastEntityEvent(this.dolphin, (byte)38);
            }
         }
      }

      @Override
      public boolean canContinueToUse() {
         BlockPos var1 = this.dolphin.getTreasurePos();
         return !BlockPos.containing(var1.getX(), this.dolphin.getY(), var1.getZ()).closerToCenterThan(this.dolphin.position(), 4.0)
            && !this.stuck
            && this.dolphin.getAirSupply() >= 100;
      }

      @Override
      public void stop() {
         BlockPos var1 = this.dolphin.getTreasurePos();
         if (BlockPos.containing(var1.getX(), this.dolphin.getY(), var1.getZ()).closerToCenterThan(this.dolphin.position(), 4.0) || this.stuck) {
            this.dolphin.setGotFish(false);
         }
      }

      @Override
      public boolean isInterruptable() {
         return false;
      }
   }

   static class DolphinSwimWithPlayerGoal extends Goal {
      private final Dolphin dolphin;
      private final double speedModifier;
      @Nullable
      private Player player;

      @Override
      public boolean canContinueToUse() {
         return this.player != null && this.player.isSwimming() && this.dolphin.distanceToSqr(this.player) < 256.0;
      }

      DolphinSwimWithPlayerGoal(Dolphin arg0_mb870d49ed232410e, double arg1_mb870d49ed232410e) {
         this.dolphin = arg0_mb870d49ed232410e;
         this.speedModifier = arg1_mb870d49ed232410e;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public boolean canUse() {
         this.player = getServerLevel(this.dolphin).getNearestPlayer(Dolphin.SWIM_WITH_PLAYER_TARGETING, this.dolphin);
         return this.player == null ? false : this.player.isSwimming() && this.dolphin.getTarget() != this.player;
      }

      @Override
      public void tick() {
         this.dolphin.getLookControl().setLookAt(this.player, this.dolphin.getMaxHeadYRot() + 20, this.dolphin.getMaxHeadXRot());
         if (this.dolphin.distanceToSqr(this.player) < 6.25) {
            this.dolphin.getNavigation().stop();
         } else {
            this.dolphin.getNavigation().moveTo(this.player, this.speedModifier);
         }

         if (this.player.isSwimming() && this.player.level().random.nextInt(6) == 0) {
            this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin);
         }
      }

      @Override
      public void stop() {
         this.player = null;
         this.dolphin.getNavigation().stop();
      }

      @Override
      public void start() {
         this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin);
      }
   }

   class PlayWithItemsGoal extends Goal {
      private int cooldown;

      @Override
      public void start() {
         List<ItemEntity> local1_1_me34bb66e8ce5d636 = Dolphin.this.level()
            .getEntitiesOfClass(ItemEntity.class, Dolphin.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Dolphin.ALLOWED_ITEMS);
         if (!local1_1_me34bb66e8ce5d636.isEmpty()) {
            Dolphin.this.getNavigation().moveTo(local1_1_me34bb66e8ce5d636.get(0), 1.2F);
            Dolphin.this.playSound(SoundEvents.DOLPHIN_PLAY, 1.0F, 1.0F);
         }

         this.cooldown = 0;
      }

      @Override
      public void tick() {
         List<ItemEntity> local1_1_m014671ab01f5e4d5 = Dolphin.this.level()
            .getEntitiesOfClass(ItemEntity.class, Dolphin.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Dolphin.ALLOWED_ITEMS);
         ItemStack local2_2_m014671ab01f5e4d5 = Dolphin.this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (!local2_2_m014671ab01f5e4d5.isEmpty()) {
            this.drop(local2_2_m014671ab01f5e4d5);
            Dolphin.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
         } else if (!local1_1_m014671ab01f5e4d5.isEmpty()) {
            Dolphin.this.getNavigation().moveTo(local1_1_m014671ab01f5e4d5.get(0), 1.2F);
         }
      }

      @Override
      public boolean canUse() {
         if (this.cooldown > Dolphin.this.tickCount) {
            return false;
         }

         List<ItemEntity> local1_2_m92902da77235a62d = Dolphin.this.level()
            .getEntitiesOfClass(ItemEntity.class, Dolphin.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Dolphin.ALLOWED_ITEMS);
         return !local1_2_m92902da77235a62d.isEmpty() || !Dolphin.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
      }

      @Override
      public void stop() {
         ItemStack local1_1_m443d0e28fb773444 = Dolphin.this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (!local1_1_m443d0e28fb773444.isEmpty()) {
            this.drop(local1_1_m443d0e28fb773444);
            Dolphin.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            this.cooldown = Dolphin.this.tickCount + Dolphin.this.random.nextInt(100);
         }
      }

      private void drop(ItemStack arg0_m5848a23bbcceea6f) {
         if (!arg0_m5848a23bbcceea6f.isEmpty()) {
            double local2_1_m5848a23bbcceea6f = Dolphin.this.getEyeY() - 0.3F;
            ItemEntity local4_2_m5848a23bbcceea6f = new ItemEntity(
               Dolphin.this.level(), Dolphin.this.getX(), local2_1_m5848a23bbcceea6f, Dolphin.this.getZ(), arg0_m5848a23bbcceea6f
            );
            local4_2_m5848a23bbcceea6f.setPickUpDelay(40);
            local4_2_m5848a23bbcceea6f.setThrower(Dolphin.this);
            float local5_3_m5848a23bbcceea6f = 0.3F;
            float local6_4_m5848a23bbcceea6f = Dolphin.this.random.nextFloat() * (float) (Math.PI * 2);
            float local7_5_m5848a23bbcceea6f = 0.02F * Dolphin.this.random.nextFloat();
            local4_2_m5848a23bbcceea6f.setDeltaMovement(
               0.3F * -Mth.sin(Dolphin.this.getYRot() * (float) (Math.PI / 180.0)) * Mth.cos(Dolphin.this.getXRot() * (float) (Math.PI / 180.0))
                  + Mth.cos(local6_4_m5848a23bbcceea6f) * local7_5_m5848a23bbcceea6f,
               0.3F * Mth.sin(Dolphin.this.getXRot() * (float) (Math.PI / 180.0)) * 1.5F,
               0.3F * Mth.cos(Dolphin.this.getYRot() * (float) (Math.PI / 180.0)) * Mth.cos(Dolphin.this.getXRot() * (float) (Math.PI / 180.0))
                  + Mth.sin(local6_4_m5848a23bbcceea6f) * local7_5_m5848a23bbcceea6f
            );
            Dolphin.this.level().addFreshEntity(local4_2_m5848a23bbcceea6f);
         }
      }
   }
}

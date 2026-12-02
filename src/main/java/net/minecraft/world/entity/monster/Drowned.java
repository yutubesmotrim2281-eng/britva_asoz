package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Drowned extends Zombie implements RangedAttackMob {
   public static final float NAUTILUS_SHELL_CHANCE = 0.03F;
   boolean searchingForLand;
   protected final WaterBoundPathNavigation waterNavigation;
   protected final GroundPathNavigation groundNavigation;

   public static boolean checkDrownedSpawnRules(
      EntityType<Drowned> arg0_md77f485bcb5619ca,
      ServerLevelAccessor arg1_md77f485bcb5619ca,
      EntitySpawnReason arg2_md77f485bcb5619ca,
      BlockPos arg3_md77f485bcb5619ca,
      RandomSource arg4_md77f485bcb5619ca
   ) {
      if (!arg1_md77f485bcb5619ca.getFluidState(arg3_md77f485bcb5619ca.below()).is(FluidTags.WATER) && !EntitySpawnReason.isSpawner(arg2_md77f485bcb5619ca)) {
         return false;
      } else {
         Holder<Biome> local5_2_md77f485bcb5619ca = arg1_md77f485bcb5619ca.getBiome(arg3_md77f485bcb5619ca);
         boolean local6_7_md77f485bcb5619ca = arg1_md77f485bcb5619ca.getDifficulty() != Difficulty.PEACEFUL
            && (
               EntitySpawnReason.ignoresLightRequirements(arg2_md77f485bcb5619ca)
                  || isDarkEnoughToSpawn(arg1_md77f485bcb5619ca, arg3_md77f485bcb5619ca, arg4_md77f485bcb5619ca)
            )
            && (EntitySpawnReason.isSpawner(arg2_md77f485bcb5619ca) || arg1_md77f485bcb5619ca.getFluidState(arg3_md77f485bcb5619ca).is(FluidTags.WATER));
         if (!local6_7_md77f485bcb5619ca || !EntitySpawnReason.isSpawner(arg2_md77f485bcb5619ca) && arg2_md77f485bcb5619ca != EntitySpawnReason.REINFORCEMENT) {
            return local5_2_md77f485bcb5619ca.is(BiomeTags.MORE_FREQUENT_DROWNED_SPAWNS)
               ? arg4_md77f485bcb5619ca.nextInt(15) == 0 && local6_7_md77f485bcb5619ca
               : arg4_md77f485bcb5619ca.nextInt(40) == 0 && isDeepEnoughToSpawn(arg1_md77f485bcb5619ca, arg3_md77f485bcb5619ca) && local6_7_md77f485bcb5619ca;
         } else {
            return true;
         }
      }
   }

   @Override
   protected ItemStack getSkull() {
      return ItemStack.EMPTY;
   }

   @Override
   protected boolean convertsInWater() {
      return false;
   }

   boolean wantsToSwim() {
      if (this.searchingForLand) {
         return true;
      }

      LivingEntity local1_2_m95af4861f393b12c = this.getTarget();
      return local1_2_m95af4861f393b12c != null && local1_2_m95af4861f393b12c.isInWater();
   }

   @Override
   protected boolean canSpawnInLiquids() {
      return true;
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_mf2d5154cce619045) {
      return arg0_mf2d5154cce619045.isUnobstructed(this);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return this.isInWater() ? SoundEvents.DROWNED_DEATH_WATER : SoundEvents.DROWNED_DEATH;
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_ma251ff803a1a88d8, DifficultyInstance arg1_ma251ff803a1a88d8) {
      if (arg0_ma251ff803a1a88d8.nextFloat() > 0.9) {
         int local3_1_ma251ff803a1a88d8 = arg0_ma251ff803a1a88d8.nextInt(16);
         if (local3_1_ma251ff803a1a88d8 < 10) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
         } else {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.FISHING_ROD));
         }
      }
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m17b6adfc191f039b, float arg1_m17b6adfc191f039b) {
      ItemStack local3_1_m17b6adfc191f039b = this.getMainHandItem();
      ItemStack local4_4_m17b6adfc191f039b = local3_1_m17b6adfc191f039b.is(Items.TRIDENT) ? local3_1_m17b6adfc191f039b : new ItemStack(Items.TRIDENT);
      ThrownTrident local5_5_m17b6adfc191f039b = new ThrownTrident(this.level(), this, local4_4_m17b6adfc191f039b);
      double local6_6_m17b6adfc191f039b = arg0_m17b6adfc191f039b.getX() - this.getX();
      double local8_7_m17b6adfc191f039b = arg0_m17b6adfc191f039b.getY(0.3333333333333333) - local5_5_m17b6adfc191f039b.getY();
      double local10_8_m17b6adfc191f039b = arg0_m17b6adfc191f039b.getZ() - this.getZ();
      double local12_9_m17b6adfc191f039b = Math.sqrt(
         local6_6_m17b6adfc191f039b * local6_6_m17b6adfc191f039b + local10_8_m17b6adfc191f039b * local10_8_m17b6adfc191f039b
      );
      if (this.level() instanceof ServerLevel local14_10_m17b6adfc191f039b) {
         Projectile.spawnProjectileUsingShoot(
            local5_5_m17b6adfc191f039b,
            local14_10_m17b6adfc191f039b,
            local4_4_m17b6adfc191f039b,
            local6_6_m17b6adfc191f039b,
            local8_7_m17b6adfc191f039b + local12_9_m17b6adfc191f039b * 0.2F,
            local10_8_m17b6adfc191f039b,
            1.6F,
            14 - this.level().getDifficulty().getId() * 4
         );
      }

      this.playSound(SoundEvents.DROWNED_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
   }

   @Override
   protected void addBehaviourGoals() {
      this.goalSelector.addGoal(1, new Drowned.DrownedGoToWaterGoal(this, 1.0));
      this.goalSelector.addGoal(2, new Drowned.DrownedTridentAttackGoal(this, 1.0, 40, 10.0F));
      this.goalSelector.addGoal(2, new Drowned.DrownedAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(5, new Drowned.DrownedGoToBeachGoal(this, 1.0));
      this.goalSelector.addGoal(6, new Drowned.DrownedSwimUpGoal(this, 1.0, this.level().getSeaLevel()));
      this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Drowned.class).setAlertOthers(ZombifiedPiglin.class));
      this.targetSelector
         .addGoal(
            2,
            new NearestAttackableTargetGoal<>(
               this, Player.class, 10, true, false, (arg0_me50fc87d836d96ae, arg1_me50fc87d836d96ae) -> this.okTarget(arg0_me50fc87d836d96ae)
            )
         );
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Axolotl.class, true, false));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m1309dade080605e4,
      DifficultyInstance arg1_m1309dade080605e4,
      EntitySpawnReason arg2_m1309dade080605e4,
      @Nullable SpawnGroupData arg3_m1309dade080605e4
   ) {
      arg3_m1309dade080605e4 = super.finalizeSpawn(arg0_m1309dade080605e4, arg1_m1309dade080605e4, arg2_m1309dade080605e4, arg3_m1309dade080605e4);
      if (this.getItemBySlot(EquipmentSlot.OFFHAND).isEmpty() && arg0_m1309dade080605e4.getRandom().nextFloat() < 0.03F) {
         this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.NAUTILUS_SHELL));
         this.setGuaranteedDrop(EquipmentSlot.OFFHAND);
      }

      return arg3_m1309dade080605e4;
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.DROWNED_SWIM;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Zombie.createAttributes().add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public void travel(Vec3 arg0_m8bc75e4159ccc794) {
      if (this.isControlledByLocalInstance() && this.isUnderWater() && this.wantsToSwim()) {
         this.moveRelative(0.01F, arg0_m8bc75e4159ccc794);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
      } else {
         super.travel(arg0_m8bc75e4159ccc794);
      }
   }

   @Override
   protected SoundEvent getStepSound() {
      return SoundEvents.DROWNED_STEP;
   }

   @Override
   public boolean isVisuallySwimming() {
      return this.isSwimming();
   }

   private static boolean isDeepEnoughToSpawn(LevelAccessor arg0_m3eb105ed8f158585, BlockPos arg1_m3eb105ed8f158585) {
      return arg1_m3eb105ed8f158585.getY() < arg0_m3eb105ed8f158585.getSeaLevel() - 5;
   }

   @Override
   protected boolean canReplaceCurrentItem(ItemStack arg0_mb03834a8663d8f68, ItemStack arg1_mb03834a8663d8f68, EquipmentSlot arg2_mb03834a8663d8f68) {
      return arg1_mb03834a8663d8f68.is(Items.NAUTILUS_SHELL)
         ? false
         : super.canReplaceCurrentItem(arg0_mb03834a8663d8f68, arg1_mb03834a8663d8f68, arg2_mb03834a8663d8f68);
   }

   @Override
   public void updateSwimming() {
      if (!this.level().isClientSide) {
         if (this.isEffectiveAi() && this.isUnderWater() && this.wantsToSwim()) {
            this.navigation = this.waterNavigation;
            this.setSwimming(true);
         } else {
            this.navigation = this.groundNavigation;
            this.setSwimming(false);
         }
      }
   }

   @Override
   public boolean isPushedByFluid() {
      return !this.isSwimming();
   }

   public void setSearchingForLand(boolean arg0_m14ce2a1f3ac058cc) {
      this.searchingForLand = arg0_m14ce2a1f3ac058cc;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m62c8d4fcc19bc929) {
      return this.isInWater() ? SoundEvents.DROWNED_HURT_WATER : SoundEvents.DROWNED_HURT;
   }

   @Override
   public TagKey<Item> getPreferredWeaponType() {
      return ItemTags.DROWNED_PREFERRED_WEAPONS;
   }

   public Drowned(EntityType<? extends Drowned> arg0_m8d11dde940485a23, Level arg1_m8d11dde940485a23) {
      super(arg0_m8d11dde940485a23, arg1_m8d11dde940485a23);
      this.moveControl = new Drowned.DrownedMoveControl(this);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
      this.waterNavigation = new WaterBoundPathNavigation(this, arg1_m8d11dde940485a23);
      this.groundNavigation = new GroundPathNavigation(this, arg1_m8d11dde940485a23);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isInWater() ? SoundEvents.DROWNED_AMBIENT_WATER : SoundEvents.DROWNED_AMBIENT;
   }

   public boolean okTarget(@Nullable LivingEntity arg0_md81113806d13ec2e) {
      return arg0_md81113806d13ec2e != null ? !this.level().isDay() || arg0_md81113806d13ec2e.isInWater() : false;
   }

   protected boolean closeToNextPos() {
      Path local1_1_m6b5a3e3f5995710e = this.getNavigation().getPath();
      if (local1_1_m6b5a3e3f5995710e != null) {
         BlockPos local2_2_m6b5a3e3f5995710e = local1_1_m6b5a3e3f5995710e.getTarget();
         if (local2_2_m6b5a3e3f5995710e != null) {
            double local3_3_m6b5a3e3f5995710e = this.distanceToSqr(
               local2_2_m6b5a3e3f5995710e.getX(), local2_2_m6b5a3e3f5995710e.getY(), local2_2_m6b5a3e3f5995710e.getZ()
            );
            if (local3_3_m6b5a3e3f5995710e < 4.0) {
               return true;
            }
         }
      }

      return false;
   }

   static class DrownedAttackGoal extends ZombieAttackGoal {
      private final Drowned drowned;

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && this.drowned.okTarget(this.drowned.getTarget());
      }

      public DrownedAttackGoal(Drowned arg0_m20781836ec30a19e, double arg1_m20781836ec30a19e, boolean arg2_m20781836ec30a19e) {
         super(arg0_m20781836ec30a19e, arg1_m20781836ec30a19e, arg2_m20781836ec30a19e);
         this.drowned = arg0_m20781836ec30a19e;
      }

      @Override
      public boolean canUse() {
         return super.canUse() && this.drowned.okTarget(this.drowned.getTarget());
      }
   }

   static class DrownedGoToBeachGoal extends MoveToBlockGoal {
      private final Drowned drowned;

      @Override
      public void stop() {
         super.stop();
      }

      public DrownedGoToBeachGoal(Drowned arg0_m5517124f51bfb803, double arg1_m5517124f51bfb803) {
         super(arg0_m5517124f51bfb803, arg1_m5517124f51bfb803, 8, 2);
         this.drowned = arg0_m5517124f51bfb803;
      }

      @Override
      public void start() {
         this.drowned.setSearchingForLand(false);
         this.drowned.navigation = this.drowned.groundNavigation;
         super.start();
      }

      @Override
      protected boolean isValidTarget(LevelReader arg0_m2991d05022eec7eb, BlockPos arg1_m2991d05022eec7eb) {
         BlockPos local3_1_m2991d05022eec7eb = arg1_m2991d05022eec7eb.above();
         return arg0_m2991d05022eec7eb.isEmptyBlock(local3_1_m2991d05022eec7eb) && arg0_m2991d05022eec7eb.isEmptyBlock(local3_1_m2991d05022eec7eb.above())
            ? arg0_m2991d05022eec7eb.getBlockState(arg1_m2991d05022eec7eb).entityCanStandOn(arg0_m2991d05022eec7eb, arg1_m2991d05022eec7eb, this.drowned)
            : false;
      }

      @Override
      public boolean canUse() {
         return super.canUse() && !this.drowned.level().isDay() && this.drowned.isInWater() && this.drowned.getY() >= this.drowned.level().getSeaLevel() - 3;
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse();
      }
   }

   static class DrownedGoToWaterGoal extends Goal {
      private final PathfinderMob mob;
      private double wantedX;
      private double wantedY;
      private double wantedZ;
      private final double speedModifier;
      private final Level level;

      @Override
      public boolean canUse() {
         if (!this.level.isDay()) {
            return false;
         }

         if (this.mob.isInWater()) {
            return false;
         }

         Vec3 local1_3_m065f7be4d15f1151 = this.getWaterPos();
         if (local1_3_m065f7be4d15f1151 == null) {
            return false;
         }

         this.wantedX = local1_3_m065f7be4d15f1151.x;
         this.wantedY = local1_3_m065f7be4d15f1151.y;
         this.wantedZ = local1_3_m065f7be4d15f1151.z;
         return true;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.mob.getNavigation().isDone();
      }

      @Nullable
      private Vec3 getWaterPos() {
         RandomSource local1_1_me41a52ecf53d940a = this.mob.getRandom();
         BlockPos local2_2_me41a52ecf53d940a = this.mob.blockPosition();

         for (int local3_3_me41a52ecf53d940a = 0; local3_3_me41a52ecf53d940a < 10; local3_3_me41a52ecf53d940a++) {
            BlockPos local4_4_me41a52ecf53d940a = local2_2_me41a52ecf53d940a.offset(
               local1_1_me41a52ecf53d940a.nextInt(20) - 10, 2 - local1_1_me41a52ecf53d940a.nextInt(8), local1_1_me41a52ecf53d940a.nextInt(20) - 10
            );
            if (this.level.getBlockState(local4_4_me41a52ecf53d940a).is(Blocks.WATER)) {
               return Vec3.atBottomCenterOf(local4_4_me41a52ecf53d940a);
            }
         }

         return null;
      }

      public DrownedGoToWaterGoal(PathfinderMob arg0_m7380ab4d777c23ed, double arg1_m7380ab4d777c23ed) {
         this.mob = arg0_m7380ab4d777c23ed;
         this.speedModifier = arg1_m7380ab4d777c23ed;
         this.level = arg0_m7380ab4d777c23ed.level();
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public void start() {
         this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
      }
   }

   static class DrownedMoveControl extends MoveControl {
      private final Drowned drowned;

      public DrownedMoveControl(Drowned arg0_m83214d10925c3eb5) {
         super(arg0_m83214d10925c3eb5);
         this.drowned = arg0_m83214d10925c3eb5;
      }

      @Override
      public void tick() {
         LivingEntity local1_1_mb2c5ea7af32c9b84 = this.drowned.getTarget();
         if (this.drowned.wantsToSwim() && this.drowned.isInWater()) {
            if (local1_1_mb2c5ea7af32c9b84 != null && local1_1_mb2c5ea7af32c9b84.getY() > this.drowned.getY() || this.drowned.searchingForLand) {
               this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(0.0, 0.002, 0.0));
            }

            if (this.operation != MoveControl.Operation.MOVE_TO || this.drowned.getNavigation().isDone()) {
               this.drowned.setSpeed(0.0F);
               return;
            }

            double local2_7_mb2c5ea7af32c9b84 = this.wantedX - this.drowned.getX();
            double local4_8_mb2c5ea7af32c9b84 = this.wantedY - this.drowned.getY();
            double local6_9_mb2c5ea7af32c9b84 = this.wantedZ - this.drowned.getZ();
            double local8_10_mb2c5ea7af32c9b84 = Math.sqrt(
               local2_7_mb2c5ea7af32c9b84 * local2_7_mb2c5ea7af32c9b84
                  + local4_8_mb2c5ea7af32c9b84 * local4_8_mb2c5ea7af32c9b84
                  + local6_9_mb2c5ea7af32c9b84 * local6_9_mb2c5ea7af32c9b84
            );
            local4_8_mb2c5ea7af32c9b84 /= local8_10_mb2c5ea7af32c9b84;
            float local10_11_mb2c5ea7af32c9b84 = (float)(Mth.atan2(local6_9_mb2c5ea7af32c9b84, local2_7_mb2c5ea7af32c9b84) * 180.0 / (float) Math.PI) - 90.0F;
            this.drowned.setYRot(this.rotlerp(this.drowned.getYRot(), local10_11_mb2c5ea7af32c9b84, 90.0F));
            this.drowned.yBodyRot = this.drowned.getYRot();
            float local11_12_mb2c5ea7af32c9b84 = (float)(this.speedModifier * this.drowned.getAttributeValue(Attributes.MOVEMENT_SPEED));
            float local12_13_mb2c5ea7af32c9b84 = Mth.lerp(0.125F, this.drowned.getSpeed(), local11_12_mb2c5ea7af32c9b84);
            this.drowned.setSpeed(local12_13_mb2c5ea7af32c9b84);
            this.drowned
               .setDeltaMovement(
                  this.drowned
                     .getDeltaMovement()
                     .add(
                        local12_13_mb2c5ea7af32c9b84 * local2_7_mb2c5ea7af32c9b84 * 0.005,
                        local12_13_mb2c5ea7af32c9b84 * local4_8_mb2c5ea7af32c9b84 * 0.1,
                        local12_13_mb2c5ea7af32c9b84 * local6_9_mb2c5ea7af32c9b84 * 0.005
                     )
               );
         } else {
            if (!this.drowned.onGround()) {
               this.drowned.setDeltaMovement(this.drowned.getDeltaMovement().add(0.0, -0.008, 0.0));
            }

            super.tick();
         }
      }
   }

   static class DrownedSwimUpGoal extends Goal {
      private final Drowned drowned;
      private final double speedModifier;
      private final int seaLevel;
      private boolean stuck;

      @Override
      public boolean canContinueToUse() {
         return this.canUse() && !this.stuck;
      }

      @Override
      public void stop() {
         this.drowned.setSearchingForLand(false);
      }

      @Override
      public boolean canUse() {
         return !this.drowned.level().isDay() && this.drowned.isInWater() && this.drowned.getY() < this.seaLevel - 2;
      }

      @Override
      public void start() {
         this.drowned.setSearchingForLand(true);
         this.stuck = false;
      }

      public DrownedSwimUpGoal(Drowned arg0_m9d1956ae7317d623, double arg1_m9d1956ae7317d623, int arg2_m9d1956ae7317d623) {
         this.drowned = arg0_m9d1956ae7317d623;
         this.speedModifier = arg1_m9d1956ae7317d623;
         this.seaLevel = arg2_m9d1956ae7317d623;
      }

      @Override
      public void tick() {
         if (this.drowned.getY() < this.seaLevel - 1 && (this.drowned.getNavigation().isDone() || this.drowned.closeToNextPos())) {
            Vec3 local1_2_m17597416d5bd6e12 = DefaultRandomPos.getPosTowards(
               this.drowned, 4, 8, new Vec3(this.drowned.getX(), this.seaLevel - 1, this.drowned.getZ()), (float) (Math.PI / 2)
            );
            if (local1_2_m17597416d5bd6e12 == null) {
               this.stuck = true;
               return;
            }

            this.drowned.getNavigation().moveTo(local1_2_m17597416d5bd6e12.x, local1_2_m17597416d5bd6e12.y, local1_2_m17597416d5bd6e12.z, this.speedModifier);
         }
      }
   }

   static class DrownedTridentAttackGoal extends RangedAttackGoal {
      private final Drowned drowned;

      public DrownedTridentAttackGoal(
         RangedAttackMob arg0_m294c79d9a92d86ce, double arg1_m294c79d9a92d86ce, int arg2_m294c79d9a92d86ce, float arg3_m294c79d9a92d86ce
      ) {
         super(arg0_m294c79d9a92d86ce, arg1_m294c79d9a92d86ce, arg2_m294c79d9a92d86ce, arg3_m294c79d9a92d86ce);
         this.drowned = (Drowned)arg0_m294c79d9a92d86ce;
      }

      @Override
      public void stop() {
         super.stop();
         this.drowned.stopUsingItem();
         this.drowned.setAggressive(false);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && this.drowned.getMainHandItem().is(Items.TRIDENT);
      }

      @Override
      public void start() {
         super.start();
         this.drowned.setAggressive(true);
         this.drowned.startUsingItem(InteractionHand.MAIN_HAND);
      }
   }
}

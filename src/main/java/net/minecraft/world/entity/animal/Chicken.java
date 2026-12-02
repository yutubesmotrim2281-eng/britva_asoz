package net.minecraft.world.entity.animal;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

public class Chicken extends Animal {
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.CHICKEN.getDimensions().scale(0.5F).withEyeHeight(0.2975F);
   public float flap;
   public float flapSpeed;
   public float oFlapSpeed;
   public float oFlap;
   public float flapping = 1.0F;
   private float nextFlap = 1.0F;
   public int eggTime = this.random.nextInt(6000) + 6000;
   public boolean isChickenJockey;

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_mec02546a2dee0d3f) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_mec02546a2dee0d3f);
   }

   public Chicken(EntityType<? extends Chicken> arg0_m5e28104331a5a051, Level arg1_m5e28104331a5a051) {
      super(arg0_m5e28104331a5a051, arg1_m5e28104331a5a051);
      this.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   @Override
   protected void onFlap() {
      this.nextFlap = this.flyDist + this.flapSpeed / 2.0F;
   }

   @Nullable
   public Chicken getBreedOffspring(ServerLevel arg0_m99f2c177bb2ce348, AgeableMob arg1_m99f2c177bb2ce348) {
      return EntityType.CHICKEN.create(arg0_m99f2c177bb2ce348, EntitySpawnReason.BREEDING);
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_m2c59fddbb0b4bdfa) {
      return this.isChickenJockey() ? 10 : super.getBaseExperienceReward(arg0_m2c59fddbb0b4bdfa);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.4));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, arg0_m9181f035f05fa4f2 -> arg0_m9181f035f05fa4f2.is(ItemTags.CHICKEN_FOOD), false));
      this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
   }

   @Override
   public boolean isFood(ItemStack arg0_m60e143bf3614de65) {
      return arg0_m60e143bf3614de65.is(ItemTags.CHICKEN_FOOD);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   @Override
   protected boolean isFlapping() {
      return this.flyDist > this.nextFlap;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      this.oFlap = this.flap;
      this.oFlapSpeed = this.flapSpeed;
      this.flapSpeed = this.flapSpeed + (this.onGround() ? -1.0F : 4.0F) * 0.3F;
      this.flapSpeed = Mth.clamp(this.flapSpeed, 0.0F, 1.0F);
      if (!this.onGround() && this.flapping < 1.0F) {
         this.flapping = 1.0F;
      }

      this.flapping *= 0.9F;
      Vec3 local1_4_m1e9ffb1a55969af8 = this.getDeltaMovement();
      if (!this.onGround() && local1_4_m1e9ffb1a55969af8.y < 0.0) {
         this.setDeltaMovement(local1_4_m1e9ffb1a55969af8.multiply(1.0, 0.6, 1.0));
      }

      this.flap = this.flap + this.flapping * 2.0F;
      if (this.level() instanceof ServerLevel local2_6_m1e9ffb1a55969af8 && this.isAlive() && !this.isBaby() && !this.isChickenJockey() && --this.eggTime <= 0) {
         if (this.dropFromGiftLootTable(local2_6_m1e9ffb1a55969af8, BuiltInLootTables.CHICKEN_LAY, this::spawnAtLocation)) {
            this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.gameEvent(GameEvent.ENTITY_PLACE);
         }

         this.eggTime = this.random.nextInt(6000) + 6000;
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CHICKEN_DEATH;
   }

   public void setChickenJockey(boolean arg0_m62433aacd2f3b475) {
      this.isChickenJockey = arg0_m62433aacd2f3b475;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mb747601b72ae6ea2) {
      return SoundEvents.CHICKEN_HURT;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m63b45d97d24e179f) {
      return this.isChickenJockey();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.CHICKEN_AMBIENT;
   }

   @Override
   protected void playStepSound(BlockPos arg0_mb0227bb47ef48e72, BlockState arg1_mb0227bb47ef48e72) {
      this.playSound(SoundEvents.CHICKEN_STEP, 0.15F, 1.0F);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m70229b5566aa7cbf) {
      super.addAdditionalSaveData(arg0_m70229b5566aa7cbf);
      arg0_m70229b5566aa7cbf.putBoolean("IsChickenJockey", this.isChickenJockey);
      arg0_m70229b5566aa7cbf.putInt("EggLayTime", this.eggTime);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mcf91a1a394f44806) {
      super.readAdditionalSaveData(arg0_mcf91a1a394f44806);
      this.isChickenJockey = arg0_mcf91a1a394f44806.getBoolean("IsChickenJockey");
      if (arg0_mcf91a1a394f44806.contains("EggLayTime")) {
         this.eggTime = arg0_mcf91a1a394f44806.getInt("EggLayTime");
      }
   }

   @Override
   protected void positionRider(Entity arg0_m7ecf8f2b55ed1109, Entity.MoveFunction arg1_m7ecf8f2b55ed1109) {
      super.positionRider(arg0_m7ecf8f2b55ed1109, arg1_m7ecf8f2b55ed1109);
      if (arg0_m7ecf8f2b55ed1109 instanceof LivingEntity) {
         ((LivingEntity)arg0_m7ecf8f2b55ed1109).yBodyRot = this.yBodyRot;
      }
   }

   public boolean isChickenJockey() {
      return this.isChickenJockey;
   }
}

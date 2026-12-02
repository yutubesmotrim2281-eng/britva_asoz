package net.minecraft.world.entity.animal;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractFish extends WaterAnimal implements Bucketable {
   private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(AbstractFish.class, EntityDataSerializers.BOOLEAN);

   @Override
   public void saveToBucketTag(ItemStack arg0_med863efbc9aff1c9) {
      Bucketable.saveDefaultDataToBucketTag(this, arg0_med863efbc9aff1c9);
   }

   @Override
   public SoundEvent getPickupSound() {
      return SoundEvents.BUCKET_FILL_FISH;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m6ba56538774ab529) {
      return new WaterBoundPathNavigation(this, arg0_m6ba56538774ab529);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mcddd88a346b98f9e) {
      super.readAdditionalSaveData(arg0_mcddd88a346b98f9e);
      this.setFromBucket(arg0_mcddd88a346b98f9e.getBoolean("FromBucket"));
   }

   @Override
   public void setFromBucket(boolean arg0_mcceefa0ac1dae0f2) {
      this.entityData.set(FROM_BUCKET, arg0_mcceefa0ac1dae0f2);
   }

   public AbstractFish(EntityType<? extends AbstractFish> arg0_m674f0957c2be0ce2, Level arg1_m674f0957c2be0ce2) {
      super(arg0_m674f0957c2be0ce2, arg1_m674f0957c2be0ce2);
      this.moveControl = new AbstractFish.FishMoveControl(this);
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new PanicGoal(this, 1.25));
      this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0F, 1.6, 1.4, EntitySelector.NO_SPECTATORS::test));
      this.goalSelector.addGoal(4, new AbstractFish.FishSwimGoal(this));
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m23046d3cdd7e3b2e) {
      super.defineSynchedData(arg0_m23046d3cdd7e3b2e);
      arg0_m23046d3cdd7e3b2e.define(FROM_BUCKET, false);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0);
   }

   @Override
   public void loadFromBucketTag(CompoundTag arg0_m241c6f48da391adf) {
      Bucketable.loadDefaultDataFromBucketTag(this, arg0_m241c6f48da391adf);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m31875eb3bac1f8b8, BlockState arg1_m31875eb3bac1f8b8) {
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m8346c1886e573679) {
      super.addAdditionalSaveData(arg0_m8346c1886e573679);
      arg0_m8346c1886e573679.putBoolean("FromBucket", this.fromBucket());
   }

   @Override
   public boolean fromBucket() {
      return this.entityData.get(FROM_BUCKET);
   }

   protected abstract SoundEvent getFlopSound();

   @Override
   public boolean requiresCustomPersistence() {
      return super.requiresCustomPersistence() || this.fromBucket();
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m62bc4a61deee2e62) {
      return !this.fromBucket() && !this.hasCustomName();
   }

   @Override
   public void aiStep() {
      if (!this.isInWater() && this.onGround() && this.verticalCollision) {
         this.setDeltaMovement(
            this.getDeltaMovement().add((this.random.nextFloat() * 2.0F - 1.0F) * 0.05F, 0.4F, (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F)
         );
         this.setOnGround(false);
         this.hasImpulse = true;
         this.makeSound(this.getFlopSound());
      }

      super.aiStep();
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 8;
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_m53ca1180f7ba928f, InteractionHand arg1_m53ca1180f7ba928f) {
      return Bucketable.bucketMobPickup(arg0_m53ca1180f7ba928f, arg1_m53ca1180f7ba928f, this)
         .orElse(super.mobInteract(arg0_m53ca1180f7ba928f, arg1_m53ca1180f7ba928f));
   }

   @Override
   public void travel(Vec3 arg0_m44a191b88d8b508a) {
      if (this.isControlledByLocalInstance() && this.isInWater()) {
         this.moveRelative(0.01F, arg0_m44a191b88d8b508a);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
         if (this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
         }
      } else {
         super.travel(arg0_m44a191b88d8b508a);
      }
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.FISH_SWIM;
   }

   protected boolean canRandomSwim() {
      return true;
   }

   static class FishMoveControl extends MoveControl {
      private final AbstractFish fish;

      FishMoveControl(AbstractFish arg0_m6601099b369b87f8) {
         super(arg0_m6601099b369b87f8);
         this.fish = arg0_m6601099b369b87f8;
      }

      @Override
      public void tick() {
         if (this.fish.isEyeInFluid(FluidTags.WATER)) {
            this.fish.setDeltaMovement(this.fish.getDeltaMovement().add(0.0, 0.005, 0.0));
         }

         if (this.operation == MoveControl.Operation.MOVE_TO && !this.fish.getNavigation().isDone()) {
            float local1_2_m5b191ce5d36fa9f1 = (float)(this.speedModifier * this.fish.getAttributeValue(Attributes.MOVEMENT_SPEED));
            this.fish.setSpeed(Mth.lerp(0.125F, this.fish.getSpeed(), local1_2_m5b191ce5d36fa9f1));
            double local2_3_m5b191ce5d36fa9f1 = this.wantedX - this.fish.getX();
            double local4_4_m5b191ce5d36fa9f1 = this.wantedY - this.fish.getY();
            double local6_5_m5b191ce5d36fa9f1 = this.wantedZ - this.fish.getZ();
            if (local4_4_m5b191ce5d36fa9f1 != 0.0) {
               double local8_6_m5b191ce5d36fa9f1 = Math.sqrt(
                  local2_3_m5b191ce5d36fa9f1 * local2_3_m5b191ce5d36fa9f1
                     + local4_4_m5b191ce5d36fa9f1 * local4_4_m5b191ce5d36fa9f1
                     + local6_5_m5b191ce5d36fa9f1 * local6_5_m5b191ce5d36fa9f1
               );
               this.fish
                  .setDeltaMovement(
                     this.fish.getDeltaMovement().add(0.0, this.fish.getSpeed() * (local4_4_m5b191ce5d36fa9f1 / local8_6_m5b191ce5d36fa9f1) * 0.1, 0.0)
                  );
            }

            if (local2_3_m5b191ce5d36fa9f1 != 0.0 || local6_5_m5b191ce5d36fa9f1 != 0.0) {
               float local8_9_m5b191ce5d36fa9f1 = (float)(Mth.atan2(local6_5_m5b191ce5d36fa9f1, local2_3_m5b191ce5d36fa9f1) * 180.0 / (float) Math.PI) - 90.0F;
               this.fish.setYRot(this.rotlerp(this.fish.getYRot(), local8_9_m5b191ce5d36fa9f1, 90.0F));
               this.fish.yBodyRot = this.fish.getYRot();
            }
         } else {
            this.fish.setSpeed(0.0F);
         }
      }
   }

   static class FishSwimGoal extends RandomSwimmingGoal {
      private final AbstractFish fish;

      @Override
      public boolean canUse() {
         return this.fish.canRandomSwim() && super.canUse();
      }

      public FishSwimGoal(AbstractFish var1) {
         super(var1, 1.0, 40);
         this.fish = var1;
      }
   }
}

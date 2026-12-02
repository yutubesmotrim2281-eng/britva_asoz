package net.minecraft.world.entity.animal;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Saddleable;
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
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Pig extends Animal implements ItemSteerable, Saddleable {
   private static final EntityDataAccessor<Boolean> DATA_SADDLE_ID = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_BOOST_TIME = SynchedEntityData.defineId(Pig.class, EntityDataSerializers.INT);
   private final ItemBasedSteering steering = new ItemBasedSteering(this.entityData, DATA_BOOST_TIME, DATA_SADDLE_ID);

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
      this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, arg0_mf96e72e480cce9a3 -> arg0_mf96e72e480cce9a3.is(Items.CARROT_ON_A_STICK), false));
      this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, arg0_m7830acd86725e166 -> arg0_m7830acd86725e166.is(ItemTags.PIG_FOOD), false));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.6F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   @Nullable
   @Override
   public LivingEntity getControllingPassenger() {
      return this.isSaddled()
            && this.getFirstPassenger() instanceof Player local1_1_m59010a13d84b56d9
            && local1_1_m59010a13d84b56d9.isHolding(Items.CARROT_ON_A_STICK)
         ? local1_1_m59010a13d84b56d9
         : super.getControllingPassenger();
   }

   @Override
   public boolean isSaddled() {
      return this.steering.hasSaddle();
   }

   @Override
   protected void playStepSound(BlockPos arg0_mc4df80220c9c9f79, BlockState arg1_mc4df80220c9c9f79) {
      this.playSound(SoundEvents.PIG_STEP, 0.15F, 1.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m4aaa93867bbec872) {
      super.defineSynchedData(arg0_m4aaa93867bbec872);
      arg0_m4aaa93867bbec872.define(DATA_SADDLE_ID, false);
      arg0_m4aaa93867bbec872.define(DATA_BOOST_TIME, 0);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_md780334c8a851268) {
      return SoundEvents.PIG_HURT;
   }

   @Override
   public boolean isSaddleable() {
      return this.isAlive() && !this.isBaby();
   }

   @Override
   public Vec3 getDismountLocationForPassenger(LivingEntity arg0_m2a6ea9edd93c4348) {
      Direction local2_1_m2a6ea9edd93c4348 = this.getMotionDirection();
      if (local2_1_m2a6ea9edd93c4348.getAxis() == Direction.Axis.Y) {
         return super.getDismountLocationForPassenger(arg0_m2a6ea9edd93c4348);
      }

      int[][] local3_3_m2a6ea9edd93c4348 = DismountHelper.offsetsForDirection(local2_1_m2a6ea9edd93c4348);
      BlockPos local4_4_m2a6ea9edd93c4348 = this.blockPosition();
      BlockPos.MutableBlockPos local5_5_m2a6ea9edd93c4348 = new BlockPos.MutableBlockPos();

      for (Pose local7_7_m2a6ea9edd93c4348 : arg0_m2a6ea9edd93c4348.getDismountPoses()) {
         AABB local8_8_m2a6ea9edd93c4348 = arg0_m2a6ea9edd93c4348.getLocalBoundsForPose(local7_7_m2a6ea9edd93c4348);

         for (int[] local12_10_m2a6ea9edd93c4348 : local3_3_m2a6ea9edd93c4348) {
            local5_5_m2a6ea9edd93c4348.set(
               local4_4_m2a6ea9edd93c4348.getX() + local12_10_m2a6ea9edd93c4348[0],
               local4_4_m2a6ea9edd93c4348.getY(),
               local4_4_m2a6ea9edd93c4348.getZ() + local12_10_m2a6ea9edd93c4348[1]
            );
            double local13_11_m2a6ea9edd93c4348 = this.level().getBlockFloorHeight(local5_5_m2a6ea9edd93c4348);
            if (DismountHelper.isBlockFloorValid(local13_11_m2a6ea9edd93c4348)) {
               Vec3 local15_12_m2a6ea9edd93c4348 = Vec3.upFromBottomCenterOf(local5_5_m2a6ea9edd93c4348, local13_11_m2a6ea9edd93c4348);
               if (DismountHelper.canDismountTo(this.level(), arg0_m2a6ea9edd93c4348, local8_8_m2a6ea9edd93c4348.move(local15_12_m2a6ea9edd93c4348))) {
                  arg0_m2a6ea9edd93c4348.setPose(local7_7_m2a6ea9edd93c4348);
                  return local15_12_m2a6ea9edd93c4348;
               }
            }
         }
      }

      return super.getDismountLocationForPassenger(arg0_m2a6ea9edd93c4348);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m01bc96a3d49ef48a, InteractionHand arg1_m01bc96a3d49ef48a) {
      boolean local3_1_m01bc96a3d49ef48a = this.isFood(arg0_m01bc96a3d49ef48a.getItemInHand(arg1_m01bc96a3d49ef48a));
      if (!local3_1_m01bc96a3d49ef48a && this.isSaddled() && !this.isVehicle() && !arg0_m01bc96a3d49ef48a.isSecondaryUseActive()) {
         if (!this.level().isClientSide) {
            arg0_m01bc96a3d49ef48a.startRiding(this);
         }

         return InteractionResult.SUCCESS;
      } else {
         InteractionResult local4_4_m01bc96a3d49ef48a = super.mobInteract(arg0_m01bc96a3d49ef48a, arg1_m01bc96a3d49ef48a);
         if (!local4_4_m01bc96a3d49ef48a.consumesAction()) {
            ItemStack local5_5_m01bc96a3d49ef48a = arg0_m01bc96a3d49ef48a.getItemInHand(arg1_m01bc96a3d49ef48a);
            return local5_5_m01bc96a3d49ef48a.is(Items.SADDLE)
               ? local5_5_m01bc96a3d49ef48a.interactLivingEntity(arg0_m01bc96a3d49ef48a, this, arg1_m01bc96a3d49ef48a)
               : InteractionResult.PASS;
         } else {
            return local4_4_m01bc96a3d49ef48a;
         }
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m748238d7cad76ac3) {
      super.readAdditionalSaveData(arg0_m748238d7cad76ac3);
      this.steering.readAdditionalSaveData(arg0_m748238d7cad76ac3);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.PIG_AMBIENT;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mf94ab814ec1e02a7) {
      if (DATA_BOOST_TIME.equals(arg0_mf94ab814ec1e02a7) && this.level().isClientSide) {
         this.steering.onSynced();
      }

      super.onSyncedDataUpdated(arg0_mf94ab814ec1e02a7);
   }

   @Override
   protected float getRiddenSpeed(Player arg0_m04d4c909c72e53cd) {
      return (float)(this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.225 * this.steering.boostFactor());
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PIG_DEATH;
   }

   @Override
   public boolean isFood(ItemStack arg0_m3dee3c5943a06c05) {
      return arg0_m3dee3c5943a06c05.is(ItemTags.PIG_FOOD);
   }

   @Override
   protected Vec3 getRiddenInput(Player arg0_m8d771eeb75f51b73, Vec3 arg1_m8d771eeb75f51b73) {
      return new Vec3(0.0, 0.0, 1.0);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   @Override
   protected void dropEquipment(ServerLevel arg0_m44d66b3adb254c63) {
      super.dropEquipment(arg0_m44d66b3adb254c63);
      if (this.isSaddled()) {
         this.spawnAtLocation(arg0_m44d66b3adb254c63, Items.SADDLE);
      }
   }

   @Nullable
   public Pig getBreedOffspring(ServerLevel arg0_m20a56c4fbfc6e373, AgeableMob arg1_m20a56c4fbfc6e373) {
      return EntityType.PIG.create(arg0_m20a56c4fbfc6e373, EntitySpawnReason.BREEDING);
   }

   @Override
   public void thunderHit(ServerLevel arg0_mf970ca7f2611f788, LightningBolt arg1_mf970ca7f2611f788) {
      if (arg0_mf970ca7f2611f788.getDifficulty() != Difficulty.PEACEFUL) {
         ZombifiedPiglin local3_1_mf970ca7f2611f788 = this.convertTo(
            EntityType.ZOMBIFIED_PIGLIN, ConversionParams.single(this, false, true), arg0_mb986b61e0809ec2e -> {
               if (this.getMainHandItem().isEmpty()) {
                  arg0_mb986b61e0809ec2e.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
               }

               arg0_mb986b61e0809ec2e.setPersistenceRequired();
            }
         );
         if (local3_1_mf970ca7f2611f788 == null) {
            super.thunderHit(arg0_mf970ca7f2611f788, arg1_mf970ca7f2611f788);
         }
      } else {
         super.thunderHit(arg0_mf970ca7f2611f788, arg1_mf970ca7f2611f788);
      }
   }

   @Override
   public void equipSaddle(ItemStack arg0_mcead8529d59cb89d, @Nullable SoundSource arg1_mcead8529d59cb89d) {
      this.steering.setSaddle(true);
      if (arg1_mcead8529d59cb89d != null) {
         this.level().playSound(null, this, SoundEvents.PIG_SADDLE, arg1_mcead8529d59cb89d, 0.5F, 1.0F);
      }
   }

   @Override
   public boolean boost() {
      return this.steering.boost(this.getRandom());
   }

   @Override
   protected void tickRidden(Player arg0_mf74865ce402d21aa, Vec3 arg1_mf74865ce402d21aa) {
      super.tickRidden(arg0_mf74865ce402d21aa, arg1_mf74865ce402d21aa);
      this.setRot(arg0_mf74865ce402d21aa.getYRot(), arg0_mf74865ce402d21aa.getXRot() * 0.5F);
      this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
      this.steering.tickBoost();
   }

   public Pig(EntityType<? extends Pig> arg0_m20e4988c3c05c9f9, Level arg1_m20e4988c3c05c9f9) {
      super(arg0_m20e4988c3c05c9f9, arg1_m20e4988c3c05c9f9);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mb0ef94ebe26940fd) {
      super.addAdditionalSaveData(arg0_mb0ef94ebe26940fd);
      this.steering.addAdditionalSaveData(arg0_mb0ef94ebe26940fd);
   }
}

package net.minecraft.world.entity.monster;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ItemBasedSteering;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class Strider extends Animal implements Saddleable, ItemSteerable {
   private static final ResourceLocation SUFFOCATING_MODIFIER_ID = ResourceLocation.withDefaultNamespace("suffocating");
   private static final AttributeModifier SUFFOCATING_MODIFIER = new AttributeModifier(
      SUFFOCATING_MODIFIER_ID, -0.34F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
   );
   private static final float SUFFOCATE_STEERING_MODIFIER = 0.35F;
   private static final float STEERING_MODIFIER = 0.55F;
   private static final EntityDataAccessor<Integer> DATA_BOOST_TIME = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_SUFFOCATING = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_SADDLE_ID = SynchedEntityData.defineId(Strider.class, EntityDataSerializers.BOOLEAN);
   private final ItemBasedSteering steering = new ItemBasedSteering(this.entityData, DATA_BOOST_TIME, DATA_SADDLE_ID);
   @Nullable
   private TemptGoal temptGoal;

   @Override
   protected float getRiddenSpeed(Player arg0_m016c67d4aca4afee) {
      return (float)(this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (this.isSuffocating() ? 0.35F : 0.55F) * this.steering.boostFactor());
   }

   public static boolean checkStriderSpawnRules(
      EntityType<Strider> arg0_mf055b0b38758f3d4,
      LevelAccessor arg1_mf055b0b38758f3d4,
      EntitySpawnReason arg2_mf055b0b38758f3d4,
      BlockPos arg3_mf055b0b38758f3d4,
      RandomSource arg4_mf055b0b38758f3d4
   ) {
      BlockPos.MutableBlockPos local5_1_mf055b0b38758f3d4 = arg3_mf055b0b38758f3d4.mutable();

      do {
         local5_1_mf055b0b38758f3d4.move(Direction.UP);
      } while (arg1_mf055b0b38758f3d4.getFluidState(local5_1_mf055b0b38758f3d4).is(FluidTags.LAVA));

      return arg1_mf055b0b38758f3d4.getBlockState(local5_1_mf055b0b38758f3d4).isAir();
   }

   @Override
   public boolean isFood(ItemStack arg0_m638d5d782ea32524) {
      return arg0_m638d5d782ea32524.is(ItemTags.STRIDER_FOOD);
   }

   @Override
   public boolean boost() {
      return this.steering.boost(this.getRandom());
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.STRIDER_DEATH;
   }

   public void setSuffocating(boolean arg0_m97c8a570051b2f39) {
      this.entityData.set(DATA_SUFFOCATING, arg0_m97c8a570051b2f39);
      AttributeInstance local2_1_m97c8a570051b2f39 = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (local2_1_m97c8a570051b2f39 != null) {
         if (arg0_m97c8a570051b2f39) {
            local2_1_m97c8a570051b2f39.addOrUpdateTransientModifier(SUFFOCATING_MODIFIER);
         } else {
            local2_1_m97c8a570051b2f39.removeModifier(SUFFOCATING_MODIFIER_ID);
         }
      }
   }

   @Nullable
   public Strider getBreedOffspring(ServerLevel arg0_md395a07a7e5c1564, AgeableMob arg1_md395a07a7e5c1564) {
      return EntityType.STRIDER.create(arg0_md395a07a7e5c1564, EntitySpawnReason.BREEDING);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.65));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.temptGoal = new TemptGoal(this, 1.4, arg0_m9c3f5ac26e3b8112 -> arg0_m9c3f5ac26e3b8112.is(ItemTags.STRIDER_TEMPT_ITEMS), false);
      this.goalSelector.addGoal(3, this.temptGoal);
      this.goalSelector.addGoal(4, new Strider.StriderGoToLavaGoal(this, 1.0));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0, 60));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Strider.class, 8.0F));
   }

   @Override
   public boolean canStandOnFluid(FluidState arg0_mb6b4c72ffe6729aa) {
      return arg0_mb6b4c72ffe6729aa.is(FluidTags.LAVA);
   }

   public Strider(EntityType<? extends Strider> arg0_m5013b57cff712fb9, Level arg1_m5013b57cff712fb9) {
      super(arg0_m5013b57cff712fb9, arg1_m5013b57cff712fb9);
      this.blocksBuilding = true;
      this.setPathfindingMalus(PathType.WATER, -1.0F);
      this.setPathfindingMalus(PathType.LAVA, 0.0F);
      this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return !this.isPanicking() && !this.isBeingTempted() ? SoundEvents.STRIDER_AMBIENT : null;
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_me3f36fe89cdfd968, EntityDimensions arg1_me3f36fe89cdfd968, float arg2_me3f36fe89cdfd968) {
      float local4_1_me3f36fe89cdfd968 = Math.min(0.25F, this.walkAnimation.speed());
      float local5_2_me3f36fe89cdfd968 = this.walkAnimation.position();
      float local6_3_me3f36fe89cdfd968 = 0.12F * Mth.cos(local5_2_me3f36fe89cdfd968 * 1.5F) * 2.0F * local4_1_me3f36fe89cdfd968;
      return super.getPassengerAttachmentPoint(arg0_me3f36fe89cdfd968, arg1_me3f36fe89cdfd968, arg2_me3f36fe89cdfd968)
         .add(0.0, local6_3_me3f36fe89cdfd968 * arg2_me3f36fe89cdfd968, 0.0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m2716eaf232d6d9c1) {
      super.readAdditionalSaveData(arg0_m2716eaf232d6d9c1);
      this.steering.readAdditionalSaveData(arg0_m2716eaf232d6d9c1);
   }

   private void floatStrider() {
      if (this.isInLava()) {
         CollisionContext local1_1_mba2ff91e5f05550f = CollisionContext.of(this);
         if (local1_1_mba2ff91e5f05550f.isAbove(LiquidBlock.STABLE_SHAPE, this.blockPosition(), true)
            && !this.level().getFluidState(this.blockPosition().above()).is(FluidTags.LAVA)) {
            this.setOnGround(true);
         } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.05, 0.0));
         }
      }
   }

   @Override
   protected boolean shouldPassengersInheritMalus() {
      return true;
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.6F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m0f3cd72952a53004, InteractionHand arg1_m0f3cd72952a53004) {
      boolean local3_1_m0f3cd72952a53004 = this.isFood(arg0_m0f3cd72952a53004.getItemInHand(arg1_m0f3cd72952a53004));
      if (!local3_1_m0f3cd72952a53004 && this.isSaddled() && !this.isVehicle() && !arg0_m0f3cd72952a53004.isSecondaryUseActive()) {
         if (!this.level().isClientSide) {
            arg0_m0f3cd72952a53004.startRiding(this);
         }

         return InteractionResult.SUCCESS;
      } else {
         InteractionResult local4_4_m0f3cd72952a53004 = super.mobInteract(arg0_m0f3cd72952a53004, arg1_m0f3cd72952a53004);
         if (!local4_4_m0f3cd72952a53004.consumesAction()) {
            ItemStack local5_5_m0f3cd72952a53004 = arg0_m0f3cd72952a53004.getItemInHand(arg1_m0f3cd72952a53004);
            return local5_5_m0f3cd72952a53004.is(Items.SADDLE)
               ? local5_5_m0f3cd72952a53004.interactLivingEntity(arg0_m0f3cd72952a53004, this, arg1_m0f3cd72952a53004)
               : InteractionResult.PASS;
         }

         if (local3_1_m0f3cd72952a53004 && !this.isSilent()) {
            this.level()
               .playSound(
                  null,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.STRIDER_EAT,
                  this.getSoundSource(),
                  1.0F,
                  1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
               );
         }

         return local4_4_m0f3cd72952a53004;
      }
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m5e9ab2e6fc27e6d6,
      DifficultyInstance arg1_m5e9ab2e6fc27e6d6,
      EntitySpawnReason arg2_m5e9ab2e6fc27e6d6,
      @Nullable SpawnGroupData arg3_m5e9ab2e6fc27e6d6
   ) {
      if (this.isBaby()) {
         return super.finalizeSpawn(arg0_m5e9ab2e6fc27e6d6, arg1_m5e9ab2e6fc27e6d6, arg2_m5e9ab2e6fc27e6d6, arg3_m5e9ab2e6fc27e6d6);
      }

      RandomSource local5_2_m5e9ab2e6fc27e6d6 = arg0_m5e9ab2e6fc27e6d6.getRandom();
      if (local5_2_m5e9ab2e6fc27e6d6.nextInt(30) == 0) {
         Mob local6_3_m5e9ab2e6fc27e6d6 = EntityType.ZOMBIFIED_PIGLIN.create(arg0_m5e9ab2e6fc27e6d6.getLevel(), EntitySpawnReason.JOCKEY);
         if (local6_3_m5e9ab2e6fc27e6d6 != null) {
            arg3_m5e9ab2e6fc27e6d6 = this.spawnJockey(
               arg0_m5e9ab2e6fc27e6d6,
               arg1_m5e9ab2e6fc27e6d6,
               local6_3_m5e9ab2e6fc27e6d6,
               new Zombie.ZombieGroupData(Zombie.getSpawnAsBabyOdds(local5_2_m5e9ab2e6fc27e6d6), false)
            );
            local6_3_m5e9ab2e6fc27e6d6.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.WARPED_FUNGUS_ON_A_STICK));
            this.equipSaddle(new ItemStack(Items.SADDLE), null);
         }
      } else if (local5_2_m5e9ab2e6fc27e6d6.nextInt(10) == 0) {
         AgeableMob local6_6_m5e9ab2e6fc27e6d6 = EntityType.STRIDER.create(arg0_m5e9ab2e6fc27e6d6.getLevel(), EntitySpawnReason.JOCKEY);
         if (local6_6_m5e9ab2e6fc27e6d6 != null) {
            local6_6_m5e9ab2e6fc27e6d6.setAge(-24000);
            arg3_m5e9ab2e6fc27e6d6 = this.spawnJockey(arg0_m5e9ab2e6fc27e6d6, arg1_m5e9ab2e6fc27e6d6, local6_6_m5e9ab2e6fc27e6d6, null);
         }
      } else {
         arg3_m5e9ab2e6fc27e6d6 = new AgeableMob.AgeableMobGroupData(0.5F);
      }

      return super.finalizeSpawn(arg0_m5e9ab2e6fc27e6d6, arg1_m5e9ab2e6fc27e6d6, arg2_m5e9ab2e6fc27e6d6, arg3_m5e9ab2e6fc27e6d6);
   }

   @Override
   public boolean isSensitiveToWater() {
      return true;
   }

   @Override
   public Vec3 getDismountLocationForPassenger(LivingEntity arg0_mb1224d4394820ae0) {
      Vec3[] local2_1_mb1224d4394820ae0 = new Vec3[]{
         getCollisionHorizontalEscapeVector(this.getBbWidth(), arg0_mb1224d4394820ae0.getBbWidth(), arg0_mb1224d4394820ae0.getYRot()),
         getCollisionHorizontalEscapeVector(this.getBbWidth(), arg0_mb1224d4394820ae0.getBbWidth(), arg0_mb1224d4394820ae0.getYRot() - 22.5F),
         getCollisionHorizontalEscapeVector(this.getBbWidth(), arg0_mb1224d4394820ae0.getBbWidth(), arg0_mb1224d4394820ae0.getYRot() + 22.5F),
         getCollisionHorizontalEscapeVector(this.getBbWidth(), arg0_mb1224d4394820ae0.getBbWidth(), arg0_mb1224d4394820ae0.getYRot() - 45.0F),
         getCollisionHorizontalEscapeVector(this.getBbWidth(), arg0_mb1224d4394820ae0.getBbWidth(), arg0_mb1224d4394820ae0.getYRot() + 45.0F)
      };
      Set<BlockPos> local3_2_mb1224d4394820ae0 = Sets.newLinkedHashSet();
      double local4_3_mb1224d4394820ae0 = this.getBoundingBox().maxY;
      double local6_4_mb1224d4394820ae0 = this.getBoundingBox().minY - 0.5;
      BlockPos.MutableBlockPos local8_5_mb1224d4394820ae0 = new BlockPos.MutableBlockPos();

      for (Vec3 local12_7_mb1224d4394820ae0 : local2_1_mb1224d4394820ae0) {
         local8_5_mb1224d4394820ae0.set(this.getX() + local12_7_mb1224d4394820ae0.x, local4_3_mb1224d4394820ae0, this.getZ() + local12_7_mb1224d4394820ae0.z);

         for (double local13_8_mb1224d4394820ae0 = local4_3_mb1224d4394820ae0;
            local13_8_mb1224d4394820ae0 > local6_4_mb1224d4394820ae0;
            local13_8_mb1224d4394820ae0--
         ) {
            local3_2_mb1224d4394820ae0.add(local8_5_mb1224d4394820ae0.immutable());
            local8_5_mb1224d4394820ae0.move(Direction.DOWN);
         }
      }

      for (BlockPos local10_12_mb1224d4394820ae0 : local3_2_mb1224d4394820ae0) {
         if (!this.level().getFluidState(local10_12_mb1224d4394820ae0).is(FluidTags.LAVA)) {
            double local11_13_mb1224d4394820ae0 = this.level().getBlockFloorHeight(local10_12_mb1224d4394820ae0);
            if (DismountHelper.isBlockFloorValid(local11_13_mb1224d4394820ae0)) {
               Vec3 local13_14_mb1224d4394820ae0 = Vec3.upFromBottomCenterOf(local10_12_mb1224d4394820ae0, local11_13_mb1224d4394820ae0);

               for (Pose local15_16_mb1224d4394820ae0 : arg0_mb1224d4394820ae0.getDismountPoses()) {
                  AABB local16_17_mb1224d4394820ae0 = arg0_mb1224d4394820ae0.getLocalBoundsForPose(local15_16_mb1224d4394820ae0);
                  if (DismountHelper.canDismountTo(this.level(), arg0_mb1224d4394820ae0, local16_17_mb1224d4394820ae0.move(local13_14_mb1224d4394820ae0))) {
                     arg0_mb1224d4394820ae0.setPose(local15_16_mb1224d4394820ae0);
                     return local13_14_mb1224d4394820ae0;
                  }
               }
            }
         }
      }

      return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
   }

   @Override
   protected boolean canAddPassenger(Entity arg0_m63eb2fc983cb9df6) {
      return !this.isVehicle() && !this.isEyeInFluid(FluidTags.LAVA);
   }

   @Override
   public boolean isOnFire() {
      return false;
   }

   @Override
   protected void playStepSound(BlockPos arg0_m1d746d57462c0c61, BlockState arg1_m1d746d57462c0c61) {
      this.playSound(this.isInLava() ? SoundEvents.STRIDER_STEP_LAVA : SoundEvents.STRIDER_STEP, 1.0F, 1.0F);
   }

   private SpawnGroupData spawnJockey(
      ServerLevelAccessor arg0_ma8630951edd10de7,
      DifficultyInstance arg1_ma8630951edd10de7,
      Mob arg2_ma8630951edd10de7,
      @Nullable SpawnGroupData arg3_ma8630951edd10de7
   ) {
      arg2_ma8630951edd10de7.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
      arg2_ma8630951edd10de7.finalizeSpawn(arg0_ma8630951edd10de7, arg1_ma8630951edd10de7, EntitySpawnReason.JOCKEY, arg3_ma8630951edd10de7);
      arg2_ma8630951edd10de7.startRiding(this, true);
      return new AgeableMob.AgeableMobGroupData(0.0F);
   }

   @Override
   protected void tickRidden(Player arg0_m9992f02e78f603ae, Vec3 arg1_m9992f02e78f603ae) {
      this.setRot(arg0_m9992f02e78f603ae.getYRot(), arg0_m9992f02e78f603ae.getXRot() * 0.5F);
      this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
      this.steering.tickBoost();
      super.tickRidden(arg0_m9992f02e78f603ae, arg1_m9992f02e78f603ae);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mdbd3a5fb5c108a28) {
      return SoundEvents.STRIDER_HURT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.175F);
   }

   @Override
   protected Vec3 getRiddenInput(Player arg0_m67592e130c8f1265, Vec3 arg1_m67592e130c8f1265) {
      return new Vec3(0.0, 0.0, 1.0);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m83339a7cdc2574dc) {
      if (DATA_BOOST_TIME.equals(arg0_m83339a7cdc2574dc) && this.level().isClientSide) {
         this.steering.onSynced();
      }

      super.onSyncedDataUpdated(arg0_m83339a7cdc2574dc);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_mc9decb86eeb55917) {
      return arg0_mc9decb86eeb55917.isUnobstructed(this);
   }

   @Override
   public boolean isSaddled() {
      return this.steering.hasSaddle();
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m7345f9fd8fabf353) {
      return new Strider.StriderPathNavigation(this, arg0_m7345f9fd8fabf353);
   }

   @Override
   protected void checkFallDamage(
      double arg0_m9522b0482b96becb, boolean arg1_m9522b0482b96becb, BlockState arg2_m9522b0482b96becb, BlockPos arg3_m9522b0482b96becb
   ) {
      if (this.isInLava()) {
         this.resetFallDistance();
      } else {
         super.checkFallDamage(arg0_m9522b0482b96becb, arg1_m9522b0482b96becb, arg2_m9522b0482b96becb, arg3_m9522b0482b96becb);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m1de8034f9872fef7) {
      super.addAdditionalSaveData(arg0_m1de8034f9872fef7);
      this.steering.addAdditionalSaveData(arg0_m1de8034f9872fef7);
   }

   @Override
   public void equipSaddle(ItemStack arg0_m9646c5850abb7c03, @Nullable SoundSource arg1_m9646c5850abb7c03) {
      this.steering.setSaddle(true);
      if (arg1_m9646c5850abb7c03 != null) {
         this.level().playSound(null, this, SoundEvents.STRIDER_SADDLE, arg1_m9646c5850abb7c03, 0.5F, 1.0F);
      }
   }

   private boolean isBeingTempted() {
      return this.temptGoal != null && this.temptGoal.isRunning();
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_m072f13a3bf49adfb, LevelReader arg1_m072f13a3bf49adfb) {
      if (arg1_m072f13a3bf49adfb.getBlockState(arg0_m072f13a3bf49adfb).getFluidState().is(FluidTags.LAVA)) {
         return 10.0F;
      } else {
         return this.isInLava() ? Float.NEGATIVE_INFINITY : 0.0F;
      }
   }

   public boolean isSuffocating() {
      return this.entityData.get(DATA_SUFFOCATING);
   }

   @Override
   public boolean isSaddleable() {
      return this.isAlive() && !this.isBaby();
   }

   @Override
   public void tick() {
      if (this.isBeingTempted() && this.random.nextInt(140) == 0) {
         this.makeSound(SoundEvents.STRIDER_HAPPY);
      } else if (this.isPanicking() && this.random.nextInt(60) == 0) {
         this.makeSound(SoundEvents.STRIDER_RETREAT);
      }

      if (!this.isNoAi()) {
         BlockState local3_3_mff682cd904755955 = this.level().getBlockState(this.blockPosition());
         BlockState local4_4_mff682cd904755955 = this.getBlockStateOnLegacy();
         boolean local1_8_mff682cd904755955 = local3_3_mff682cd904755955.is(BlockTags.STRIDER_WARM_BLOCKS)
            || local4_4_mff682cd904755955.is(BlockTags.STRIDER_WARM_BLOCKS)
            || this.getFluidHeight(FluidTags.LAVA) > 0.0;
         boolean local2_10_mff682cd904755955;
         if (this.getVehicle() instanceof Strider local5_9_mff682cd904755955 && local5_9_mff682cd904755955.isSuffocating()) {
            local2_10_mff682cd904755955 = true;
         } else {
            local2_10_mff682cd904755955 = false;
         }

         boolean local3_13_mff682cd904755955 = local2_10_mff682cd904755955;
         this.setSuffocating(!local1_8_mff682cd904755955 || local3_13_mff682cd904755955);
      }

      super.tick();
      this.floatStrider();
   }

   @Override
   protected float nextStep() {
      return this.moveDist + 0.6F;
   }

   @Override
   protected void dropEquipment(ServerLevel arg0_m464925f6dd03a98c) {
      super.dropEquipment(arg0_m464925f6dd03a98c);
      if (this.isSaddled()) {
         this.spawnAtLocation(arg0_m464925f6dd03a98c, Items.SADDLE);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m47b410c92a872814) {
      super.defineSynchedData(arg0_m47b410c92a872814);
      arg0_m47b410c92a872814.define(DATA_BOOST_TIME, 0);
      arg0_m47b410c92a872814.define(DATA_SUFFOCATING, false);
      arg0_m47b410c92a872814.define(DATA_SADDLE_ID, false);
   }

   @Nullable
   @Override
   public LivingEntity getControllingPassenger() {
      return this.isSaddled()
            && this.getFirstPassenger() instanceof Player local1_1_me7c135c4416d2cb6
            && local1_1_me7c135c4416d2cb6.isHolding(Items.WARPED_FUNGUS_ON_A_STICK)
         ? local1_1_me7c135c4416d2cb6
         : super.getControllingPassenger();
   }

   static class StriderGoToLavaGoal extends MoveToBlockGoal {
      private final Strider strider;

      @Override
      protected boolean isValidTarget(LevelReader arg0_m6d7366a0092d1cb6, BlockPos arg1_m6d7366a0092d1cb6) {
         return arg0_m6d7366a0092d1cb6.getBlockState(arg1_m6d7366a0092d1cb6).is(Blocks.LAVA)
            && arg0_m6d7366a0092d1cb6.getBlockState(arg1_m6d7366a0092d1cb6.above()).isPathfindable(PathComputationType.LAND);
      }

      @Override
      public BlockPos getMoveToTarget() {
         return this.blockPos;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.strider.isInLava() && this.isValidTarget(this.strider.level(), this.blockPos);
      }

      StriderGoToLavaGoal(Strider arg0_m7cf6470ab535711e, double arg1_m7cf6470ab535711e) {
         super(arg0_m7cf6470ab535711e, arg1_m7cf6470ab535711e, 8, 2);
         this.strider = arg0_m7cf6470ab535711e;
      }

      @Override
      public boolean canUse() {
         return !this.strider.isInLava() && super.canUse();
      }

      @Override
      public boolean shouldRecalculatePath() {
         return this.tryTicks % 20 == 0;
      }
   }

   static class StriderPathNavigation extends GroundPathNavigation {
      StriderPathNavigation(Strider arg0_m1468f248a985b251, Level arg1_m1468f248a985b251) {
         super(arg0_m1468f248a985b251, arg1_m1468f248a985b251);
      }

      @Override
      protected boolean hasValidPathType(PathType arg0_md9bd51aee668c145) {
         return arg0_md9bd51aee668c145 != PathType.LAVA && arg0_md9bd51aee668c145 != PathType.DAMAGE_FIRE && arg0_md9bd51aee668c145 != PathType.DANGER_FIRE
            ? super.hasValidPathType(arg0_md9bd51aee668c145)
            : true;
      }

      @Override
      public boolean isStableDestination(BlockPos arg0_mee883e338c224910) {
         return this.level.getBlockState(arg0_mee883e338c224910).is(Blocks.LAVA) || super.isStableDestination(arg0_mee883e338c224910);
      }

      @Override
      protected PathFinder createPathFinder(int arg0_m899ad5cddc699885) {
         this.nodeEvaluator = new WalkNodeEvaluator();
         return new PathFinder(this.nodeEvaluator, arg0_m899ad5cddc699885);
      }
   }
}

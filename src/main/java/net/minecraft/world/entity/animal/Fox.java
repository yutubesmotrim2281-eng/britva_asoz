package net.minecraft.world.entity.animal;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.JumpGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.StrollThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Fox extends Animal implements VariantHolder<Fox.Variant> {
   private static final EntityDataAccessor<Integer> DATA_TYPE_ID = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.BYTE);
   private static final int FLAG_SITTING = 1;
   public static final int FLAG_CROUCHING = 4;
   public static final int FLAG_INTERESTED = 8;
   public static final int FLAG_POUNCING = 16;
   private static final int FLAG_SLEEPING = 32;
   private static final int FLAG_FACEPLANTED = 64;
   private static final int FLAG_DEFENDING = 128;
   private static final EntityDataAccessor<Optional<UUID>> DATA_TRUSTED_ID_0 = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.OPTIONAL_UUID);
   private static final EntityDataAccessor<Optional<UUID>> DATA_TRUSTED_ID_1 = SynchedEntityData.defineId(Fox.class, EntityDataSerializers.OPTIONAL_UUID);
   static final Predicate<ItemEntity> ALLOWED_ITEMS = arg0_m6d0ad423ecc77e89 -> !arg0_m6d0ad423ecc77e89.hasPickUpDelay() && arg0_m6d0ad423ecc77e89.isAlive();
   private static final Predicate<Entity> TRUSTED_TARGET_SELECTOR = arg0_m2bb118fa3ea68a73 -> arg0_m2bb118fa3ea68a73 instanceof LivingEntity local1_1_m2bb118fa3ea68a73
      ? local1_1_m2bb118fa3ea68a73.getLastHurtMob() != null
         && local1_1_m2bb118fa3ea68a73.getLastHurtMobTimestamp() < local1_1_m2bb118fa3ea68a73.tickCount + 600
      : false;
   static final Predicate<Entity> STALKABLE_PREY = arg0_mcd15b62b02616bd6 -> arg0_mcd15b62b02616bd6 instanceof Chicken
      || arg0_mcd15b62b02616bd6 instanceof Rabbit;
   private static final Predicate<Entity> AVOID_PLAYERS = arg0_m311a47a351a40223 -> !arg0_m311a47a351a40223.isDiscrete()
      && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(arg0_m311a47a351a40223);
   private static final int MIN_TICKS_BEFORE_EAT = 600;
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.FOX.getDimensions().scale(0.5F).withEyeHeight(0.2975F);
   private Goal landTargetGoal;
   private Goal turtleEggTargetGoal;
   private Goal fishTargetGoal;
   private float interestedAngle;
   private float interestedAngleO;
   float crouchAmount;
   float crouchAmountO;
   private int ticksSinceEaten;

   @Override
   public void handleEntityEvent(byte arg0_mc72f12f1e27027c3) {
      if (arg0_mc72f12f1e27027c3 == 45) {
         ItemStack local2_1_mc72f12f1e27027c3 = this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (!local2_1_mc72f12f1e27027c3.isEmpty()) {
            for (int local3_2_mc72f12f1e27027c3 = 0; local3_2_mc72f12f1e27027c3 < 8; local3_2_mc72f12f1e27027c3++) {
               Vec3 local4_3_mc72f12f1e27027c3 = new Vec3((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                  .xRot(-this.getXRot() * (float) (Math.PI / 180.0))
                  .yRot(-this.getYRot() * (float) (Math.PI / 180.0));
               this.level()
                  .addParticle(
                     new ItemParticleOption(ParticleTypes.ITEM, local2_1_mc72f12f1e27027c3),
                     this.getX() + this.getLookAngle().x / 2.0,
                     this.getY(),
                     this.getZ() + this.getLookAngle().z / 2.0,
                     local4_3_mc72f12f1e27027c3.x,
                     local4_3_mc72f12f1e27027c3.y + 0.05,
                     local4_3_mc72f12f1e27027c3.z
                  );
            }
         }
      } else {
         super.handleEntityEvent(arg0_mc72f12f1e27027c3);
      }
   }

   public void setVariant(Fox.Variant arg0_md82d0a4a41ab3458) {
      this.entityData.set(DATA_TYPE_ID, arg0_md82d0a4a41ab3458.getId());
   }

   public float getCrouchAmount(float arg0_mbcf92a12e11bf819) {
      return Mth.lerp(arg0_mbcf92a12e11bf819, this.crouchAmountO, this.crouchAmount);
   }

   public boolean isPouncing() {
      return this.getFlag(16);
   }

   void wakeUp() {
      this.setSleeping(false);
   }

   @Override
   public void aiStep() {
      if (!this.level().isClientSide && this.isAlive() && this.isEffectiveAi()) {
         this.ticksSinceEaten++;
         ItemStack local1_1_mc5114e079ecdca75 = this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (this.canEat(local1_1_mc5114e079ecdca75)) {
            if (this.ticksSinceEaten > 600) {
               ItemStack local2_2_mc5114e079ecdca75 = local1_1_mc5114e079ecdca75.finishUsingItem(this.level(), this);
               if (!local2_2_mc5114e079ecdca75.isEmpty()) {
                  this.setItemSlot(EquipmentSlot.MAINHAND, local2_2_mc5114e079ecdca75);
               }

               this.ticksSinceEaten = 0;
            } else if (this.ticksSinceEaten > 560 && this.random.nextFloat() < 0.1F) {
               this.playEatingSound();
               this.level().broadcastEntityEvent(this, (byte)45);
            }
         }

         LivingEntity local2_7_mc5114e079ecdca75 = this.getTarget();
         if (local2_7_mc5114e079ecdca75 == null || !local2_7_mc5114e079ecdca75.isAlive()) {
            this.setIsCrouching(false);
            this.setIsInterested(false);
         }
      }

      if (this.isSleeping() || this.isImmobile()) {
         this.jumping = false;
         this.xxa = 0.0F;
         this.zza = 0.0F;
      }

      super.aiStep();
      if (this.isDefending() && this.random.nextFloat() < 0.05F) {
         this.playSound(SoundEvents.FOX_AGGRO, 1.0F, 1.0F);
      }
   }

   @Override
   public boolean canHoldItem(ItemStack arg0_m690b709037bd2933) {
      ItemStack local2_1_m690b709037bd2933 = this.getItemBySlot(EquipmentSlot.MAINHAND);
      return local2_1_m690b709037bd2933.isEmpty()
         || this.ticksSinceEaten > 0 && arg0_m690b709037bd2933.has(DataComponents.FOOD) && !local2_1_m690b709037bd2933.has(DataComponents.FOOD);
   }

   @Override
   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_m5a3a398528d15919) {
      return arg0_m5a3a398528d15919 == EquipmentSlot.MAINHAND && this.canPickUpLoot();
   }

   private void spitOutItem(ItemStack arg0_me48a8b1259db16d8) {
      if (!arg0_me48a8b1259db16d8.isEmpty() && !this.level().isClientSide) {
         ItemEntity local2_1_me48a8b1259db16d8 = new ItemEntity(
            this.level(), this.getX() + this.getLookAngle().x, this.getY() + 1.0, this.getZ() + this.getLookAngle().z, arg0_me48a8b1259db16d8
         );
         local2_1_me48a8b1259db16d8.setPickUpDelay(40);
         local2_1_me48a8b1259db16d8.setThrower(this);
         this.playSound(SoundEvents.FOX_SPIT, 1.0F, 1.0F);
         this.level().addFreshEntity(local2_1_me48a8b1259db16d8);
      }
   }

   @Override
   protected void onOffspringSpawnedFromEgg(Player arg0_m5c3d93e3654ad942, Mob arg1_m5c3d93e3654ad942) {
      ((Fox)arg1_m5c3d93e3654ad942).addTrustedUUID(arg0_m5c3d93e3654ad942.getUUID());
   }

   public boolean isFaceplanted() {
      return this.getFlag(64);
   }

   boolean isDefending() {
      return this.getFlag(128);
   }

   @Override
   protected boolean isImmobile() {
      return this.isDeadOrDying();
   }

   @Nullable
   public Fox getBreedOffspring(ServerLevel arg0_m545d46bf8b764dce, AgeableMob arg1_m545d46bf8b764dce) {
      Fox local3_1_m545d46bf8b764dce = EntityType.FOX.create(arg0_m545d46bf8b764dce, EntitySpawnReason.BREEDING);
      if (local3_1_m545d46bf8b764dce != null) {
         local3_1_m545d46bf8b764dce.setVariant(this.random.nextBoolean() ? this.getVariant() : ((Fox)arg1_m545d46bf8b764dce).getVariant());
      }

      return local3_1_m545d46bf8b764dce;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.MAX_HEALTH, 10.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.SAFE_FALL_DISTANCE, 5.0)
         .add(Attributes.FOLLOW_RANGE, 32.0);
   }

   @Override
   public void playAmbientSound() {
      SoundEvent local1_1_mccc4c534a57ded9f = this.getAmbientSound();
      if (local1_1_mccc4c534a57ded9f == SoundEvents.FOX_SCREECH) {
         this.playSound(local1_1_mccc4c534a57ded9f, 2.0F, this.getVoicePitch());
      } else {
         super.playAmbientSound();
      }
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.FOX_DEATH;
   }

   boolean canMove() {
      return !this.isSleeping() && !this.isSitting() && !this.isFaceplanted();
   }

   @Override
   public boolean isCrouching() {
      return this.getFlag(4);
   }

   void addTrustedUUID(@Nullable UUID arg0_m81b9e43601475943) {
      if (this.entityData.get(DATA_TRUSTED_ID_0).isPresent()) {
         this.entityData.set(DATA_TRUSTED_ID_1, Optional.ofNullable(arg0_m81b9e43601475943));
      } else {
         this.entityData.set(DATA_TRUSTED_ID_0, Optional.ofNullable(arg0_m81b9e43601475943));
      }
   }

   void setFaceplanted(boolean arg0_m42c2e1f28044cd0d) {
      this.setFlag(64, arg0_m42c2e1f28044cd0d);
   }

   public void setIsInterested(boolean arg0_md7cf869ab3646c34) {
      this.setFlag(8, arg0_md7cf869ab3646c34);
   }

   List<UUID> getTrustedUUIDs() {
      Optional<UUID> local1_1_mdae318702003d868 = this.entityData.get(DATA_TRUSTED_ID_0);
      Optional<UUID> local2_2_mdae318702003d868 = this.entityData.get(DATA_TRUSTED_ID_1);
      if (local1_1_mdae318702003d868.isPresent() && local2_2_mdae318702003d868.isPresent()) {
         return List.of(local1_1_mdae318702003d868.get(), local2_2_mdae318702003d868.get());
      } else if (local1_1_mdae318702003d868.isPresent()) {
         return List.of(local1_1_mdae318702003d868.get());
      } else {
         return local2_2_mdae318702003d868.isPresent() ? List.of(local2_2_mdae318702003d868.get()) : List.of();
      }
   }

   @Override
   protected void registerGoals() {
      this.landTargetGoal = new NearestAttackableTargetGoal<>(
         this,
         Animal.class,
         10,
         false,
         false,
         (arg0_m99d5863a88aa889f, arg1_m99d5863a88aa889f) -> arg0_m99d5863a88aa889f instanceof Chicken || arg0_m99d5863a88aa889f instanceof Rabbit
      );
      this.turtleEggTargetGoal = new NearestAttackableTargetGoal<>(this, Turtle.class, 10, false, false, Turtle.BABY_ON_LAND_SELECTOR);
      this.fishTargetGoal = new NearestAttackableTargetGoal<>(
         this,
         AbstractFish.class,
         20,
         false,
         false,
         (arg0_m87856325e56ea20d, arg1_m87856325e56ea20d) -> arg0_m87856325e56ea20d instanceof AbstractSchoolingFish
      );
      this.goalSelector.addGoal(0, new Fox.FoxFloatGoal());
      this.goalSelector.addGoal(0, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
      this.goalSelector.addGoal(1, new Fox.FaceplantGoal());
      this.goalSelector.addGoal(2, new Fox.FoxPanicGoal(2.2));
      this.goalSelector.addGoal(3, new Fox.FoxBreedGoal(1.0));
      this.goalSelector
         .addGoal(
            4,
            new AvoidEntityGoal<>(
               this,
               Player.class,
               16.0F,
               1.6,
               1.4,
               arg0_mf52d19b9b228e57a -> AVOID_PLAYERS.test(arg0_mf52d19b9b228e57a) && !this.trusts(arg0_mf52d19b9b228e57a.getUUID()) && !this.isDefending()
            )
         );
      this.goalSelector
         .addGoal(
            4,
            new AvoidEntityGoal<>(this, Wolf.class, 8.0F, 1.6, 1.4, arg0_mc2a9a8597965211d -> !((Wolf)arg0_mc2a9a8597965211d).isTame() && !this.isDefending())
         );
      this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, PolarBear.class, 8.0F, 1.6, 1.4, arg0_m6105b81c75451c1c -> !this.isDefending()));
      this.goalSelector.addGoal(5, new Fox.StalkPreyGoal());
      this.goalSelector.addGoal(6, new Fox.FoxPounceGoal());
      this.goalSelector.addGoal(6, new Fox.SeekShelterGoal(1.25));
      this.goalSelector.addGoal(7, new Fox.FoxMeleeAttackGoal(1.2F, true));
      this.goalSelector.addGoal(7, new Fox.SleepGoal());
      this.goalSelector.addGoal(8, new Fox.FoxFollowParentGoal(this, 1.25));
      this.goalSelector.addGoal(9, new Fox.FoxStrollThroughVillageGoal(32, 200));
      this.goalSelector.addGoal(10, new Fox.FoxEatBerriesGoal(1.2F, 12, 1));
      this.goalSelector.addGoal(10, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(11, new Fox.FoxSearchForItemsGoal());
      this.goalSelector.addGoal(12, new Fox.FoxLookAtPlayerGoal(this, Player.class, 24.0F));
      this.goalSelector.addGoal(13, new Fox.PerchAndSearchGoal());
      this.targetSelector
         .addGoal(
            3,
            new Fox.DefendTrustedTargetGoal(
               LivingEntity.class,
               false,
               false,
               (arg0_mc806b886df9e35b3, arg1_mc806b886df9e35b3) -> TRUSTED_TARGET_SELECTOR.test(arg0_mc806b886df9e35b3)
                  && !this.trusts(arg0_mc806b886df9e35b3.getUUID())
            )
         );
   }

   void clearStates() {
      this.setIsInterested(false);
      this.setIsCrouching(false);
      this.setSitting(false);
      this.setSleeping(false);
      this.setDefending(false);
      this.setFaceplanted(false);
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      if (this.isSleeping()) {
         return SoundEvents.FOX_SLEEP;
      }

      if (!this.level().isDay() && this.random.nextFloat() < 0.1F) {
         List<Player> local1_2_mcf44edb59dced6b7 = this.level()
            .getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0, 16.0, 16.0), EntitySelector.NO_SPECTATORS);
         if (local1_2_mcf44edb59dced6b7.isEmpty()) {
            return SoundEvents.FOX_SCREECH;
         }
      }

      return SoundEvents.FOX_AMBIENT;
   }

   void setDefending(boolean arg0_m25bf60e42bcfbeb8) {
      this.setFlag(128, arg0_m25bf60e42bcfbeb8);
   }

   public boolean isInterested() {
      return this.getFlag(8);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isEffectiveAi()) {
         boolean local1_1_m5d987c9237af84d2 = this.isInWater();
         if (local1_1_m5d987c9237af84d2 || this.getTarget() != null || this.level().isThundering()) {
            this.wakeUp();
         }

         if (local1_1_m5d987c9237af84d2 || this.isSleeping()) {
            this.setSitting(false);
         }

         if (this.isFaceplanted() && this.level().random.nextFloat() < 0.2F) {
            BlockPos local2_6_m5d987c9237af84d2 = this.blockPosition();
            BlockState local3_7_m5d987c9237af84d2 = this.level().getBlockState(local2_6_m5d987c9237af84d2);
            this.level().levelEvent(2001, local2_6_m5d987c9237af84d2, Block.getId(local3_7_m5d987c9237af84d2));
         }
      }

      this.interestedAngleO = this.interestedAngle;
      if (this.isInterested()) {
         this.interestedAngle = this.interestedAngle + (1.0F - this.interestedAngle) * 0.4F;
      } else {
         this.interestedAngle = this.interestedAngle + (0.0F - this.interestedAngle) * 0.4F;
      }

      this.crouchAmountO = this.crouchAmount;
      if (this.isCrouching()) {
         this.crouchAmount += 0.2F;
         if (this.crouchAmount > 3.0F) {
            this.crouchAmount = 3.0F;
         }
      } else {
         this.crouchAmount = 0.0F;
      }
   }

   @Override
   protected void playEatingSound() {
      this.playSound(SoundEvents.FOX_EAT, 1.0F, 1.0F);
   }

   @Override
   public void setTarget(@Nullable LivingEntity arg0_md440c1ce45a1f6ac) {
      if (this.isDefending() && arg0_md440c1ce45a1f6ac == null) {
         this.setDefending(false);
      }

      super.setTarget(arg0_md440c1ce45a1f6ac);
   }

   public static boolean checkFoxSpawnRules(
      EntityType<Fox> arg0_mac722af96d69ce28,
      LevelAccessor arg1_mac722af96d69ce28,
      EntitySpawnReason arg2_mac722af96d69ce28,
      BlockPos arg3_mac722af96d69ce28,
      RandomSource arg4_mac722af96d69ce28
   ) {
      return arg1_mac722af96d69ce28.getBlockState(arg3_mac722af96d69ce28.below()).is(BlockTags.FOXES_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_mac722af96d69ce28, arg3_mac722af96d69ce28);
   }

   @Override
   protected void pickUpItem(ServerLevel arg0_m846e01bfee521566, ItemEntity arg1_m846e01bfee521566) {
      ItemStack local3_1_m846e01bfee521566 = arg1_m846e01bfee521566.getItem();
      if (this.canHoldItem(local3_1_m846e01bfee521566)) {
         int local4_2_m846e01bfee521566 = local3_1_m846e01bfee521566.getCount();
         if (local4_2_m846e01bfee521566 > 1) {
            this.dropItemStack(local3_1_m846e01bfee521566.split(local4_2_m846e01bfee521566 - 1));
         }

         this.spitOutItem(this.getItemBySlot(EquipmentSlot.MAINHAND));
         this.onItemPickup(arg1_m846e01bfee521566);
         this.setItemSlot(EquipmentSlot.MAINHAND, local3_1_m846e01bfee521566.split(1));
         this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
         this.take(arg1_m846e01bfee521566, local3_1_m846e01bfee521566.getCount());
         arg1_m846e01bfee521566.discard();
         this.ticksSinceEaten = 0;
      }
   }

   boolean trusts(UUID arg0_maed11d71d290feed) {
      return this.getTrustedUUIDs().contains(arg0_maed11d71d290feed);
   }

   public boolean isFullyCrouched() {
      return this.crouchAmount == 3.0F;
   }

   public boolean isSitting() {
      return this.getFlag(1);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m70ca1c66f5f282f9) {
      super.readAdditionalSaveData(arg0_m70ca1c66f5f282f9);

      for (Tag local3_2_m70ca1c66f5f282f9 : arg0_m70ca1c66f5f282f9.getList("Trusted", 11)) {
         this.addTrustedUUID(NbtUtils.loadUUID(local3_2_m70ca1c66f5f282f9));
      }

      this.setSleeping(arg0_m70ca1c66f5f282f9.getBoolean("Sleeping"));
      this.setVariant(Fox.Variant.byName(arg0_m70ca1c66f5f282f9.getString("Type")));
      this.setSitting(arg0_m70ca1c66f5f282f9.getBoolean("Sitting"));
      this.setIsCrouching(arg0_m70ca1c66f5f282f9.getBoolean("Crouching"));
      if (this.level() instanceof ServerLevel) {
         this.setTargetGoals();
      }
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.55F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   private boolean getFlag(int arg0_m473280e31f63c88a) {
      return (this.entityData.get(DATA_FLAGS_ID) & arg0_m473280e31f63c88a) != 0;
   }

   private void setFlag(int arg0_mc13317e45265c852, boolean arg1_mc13317e45265c852) {
      if (arg1_mc13317e45265c852) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(this.entityData.get(DATA_FLAGS_ID) | arg0_mc13317e45265c852));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(this.entityData.get(DATA_FLAGS_ID) & ~arg0_mc13317e45265c852));
      }
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_ma68531bfab8e67a1) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_ma68531bfab8e67a1);
   }

   private void setTargetGoals() {
      if (this.getVariant() == Fox.Variant.RED) {
         this.targetSelector.addGoal(4, this.landTargetGoal);
         this.targetSelector.addGoal(4, this.turtleEggTargetGoal);
         this.targetSelector.addGoal(6, this.fishTargetGoal);
      } else {
         this.targetSelector.addGoal(4, this.fishTargetGoal);
         this.targetSelector.addGoal(6, this.landTargetGoal);
         this.targetSelector.addGoal(6, this.turtleEggTargetGoal);
      }
   }

   private void dropItemStack(ItemStack arg0_m3699ac375dba5609) {
      ItemEntity local2_1_m3699ac375dba5609 = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), arg0_m3699ac375dba5609);
      this.level().addFreshEntity(local2_1_m3699ac375dba5609);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mb53036902e5afb92,
      DifficultyInstance arg1_mb53036902e5afb92,
      EntitySpawnReason arg2_mb53036902e5afb92,
      @Nullable SpawnGroupData arg3_mb53036902e5afb92
   ) {
      Holder<Biome> local5_1_mb53036902e5afb92 = arg0_mb53036902e5afb92.getBiome(this.blockPosition());
      Fox.Variant local6_2_mb53036902e5afb92 = Fox.Variant.byBiome(local5_1_mb53036902e5afb92);
      boolean local7_3_mb53036902e5afb92 = false;
      if (arg3_mb53036902e5afb92 instanceof Fox.FoxGroupData local8_4_mb53036902e5afb92) {
         local6_2_mb53036902e5afb92 = local8_4_mb53036902e5afb92.variant;
         if (local8_4_mb53036902e5afb92.getGroupSize() >= 2) {
            local7_3_mb53036902e5afb92 = true;
         }
      } else {
         arg3_mb53036902e5afb92 = new Fox.FoxGroupData(local6_2_mb53036902e5afb92);
      }

      this.setVariant(local6_2_mb53036902e5afb92);
      if (local7_3_mb53036902e5afb92) {
         this.setAge(-24000);
      }

      if (arg0_mb53036902e5afb92 instanceof ServerLevel) {
         this.setTargetGoals();
      }

      this.populateDefaultEquipmentSlots(arg0_mb53036902e5afb92.getRandom(), arg1_mb53036902e5afb92);
      return super.finalizeSpawn(arg0_mb53036902e5afb92, arg1_mb53036902e5afb92, arg2_mb53036902e5afb92, arg3_mb53036902e5afb92);
   }

   public void setIsCrouching(boolean arg0_m5ee533b65352ddf2) {
      this.setFlag(4, arg0_m5ee533b65352ddf2);
   }

   @Override
   public boolean isSleeping() {
      return this.getFlag(32);
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_m1b7b83ba27cceb28, DifficultyInstance arg1_m1b7b83ba27cceb28) {
      if (arg0_m1b7b83ba27cceb28.nextFloat() < 0.2F) {
         float local3_1_m1b7b83ba27cceb28 = arg0_m1b7b83ba27cceb28.nextFloat();
         ItemStack local4_2_m1b7b83ba27cceb28;
         if (local3_1_m1b7b83ba27cceb28 < 0.05F) {
            local4_2_m1b7b83ba27cceb28 = new ItemStack(Items.EMERALD);
         } else if (local3_1_m1b7b83ba27cceb28 < 0.2F) {
            local4_2_m1b7b83ba27cceb28 = new ItemStack(Items.EGG);
         } else if (local3_1_m1b7b83ba27cceb28 < 0.4F) {
            local4_2_m1b7b83ba27cceb28 = arg0_m1b7b83ba27cceb28.nextBoolean() ? new ItemStack(Items.RABBIT_FOOT) : new ItemStack(Items.RABBIT_HIDE);
         } else if (local3_1_m1b7b83ba27cceb28 < 0.6F) {
            local4_2_m1b7b83ba27cceb28 = new ItemStack(Items.WHEAT);
         } else if (local3_1_m1b7b83ba27cceb28 < 0.8F) {
            local4_2_m1b7b83ba27cceb28 = new ItemStack(Items.LEATHER);
         } else {
            local4_2_m1b7b83ba27cceb28 = new ItemStack(Items.FEATHER);
         }

         this.setItemSlot(EquipmentSlot.MAINHAND, local4_2_m1b7b83ba27cceb28);
      }
   }

   public Fox.Variant getVariant() {
      return Fox.Variant.byId(this.entityData.get(DATA_TYPE_ID));
   }

   public static boolean isPathClear(Fox arg0_mef379f4669d997f1, LivingEntity arg1_mef379f4669d997f1) {
      double local2_1_mef379f4669d997f1 = arg1_mef379f4669d997f1.getZ() - arg0_mef379f4669d997f1.getZ();
      double local4_2_mef379f4669d997f1 = arg1_mef379f4669d997f1.getX() - arg0_mef379f4669d997f1.getX();
      double local6_3_mef379f4669d997f1 = local2_1_mef379f4669d997f1 / local4_2_mef379f4669d997f1;
      int local8_4_mef379f4669d997f1 = 6;

      for (int local9_5_mef379f4669d997f1 = 0; local9_5_mef379f4669d997f1 < 6; local9_5_mef379f4669d997f1++) {
         double local10_8_mef379f4669d997f1 = local6_3_mef379f4669d997f1 == 0.0 ? 0.0 : local2_1_mef379f4669d997f1 * (local9_5_mef379f4669d997f1 / 6.0F);
         double local12_11_mef379f4669d997f1 = local6_3_mef379f4669d997f1 == 0.0
            ? local4_2_mef379f4669d997f1 * (local9_5_mef379f4669d997f1 / 6.0F)
            : local10_8_mef379f4669d997f1 / local6_3_mef379f4669d997f1;

         for (int local14_12_mef379f4669d997f1 = 1; local14_12_mef379f4669d997f1 < 4; local14_12_mef379f4669d997f1++) {
            if (!arg0_mef379f4669d997f1.level()
               .getBlockState(
                  BlockPos.containing(
                     arg0_mef379f4669d997f1.getX() + local12_11_mef379f4669d997f1,
                     arg0_mef379f4669d997f1.getY() + local14_12_mef379f4669d997f1,
                     arg0_mef379f4669d997f1.getZ() + local10_8_mef379f4669d997f1
                  )
               )
               .canBeReplaced()) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public boolean isFood(ItemStack arg0_m05c32c0a875e05d5) {
      return arg0_m05c32c0a875e05d5.is(ItemTags.FOX_FOOD);
   }

   public float getHeadRollAngle(float arg0_m484a4333f0a456a5) {
      return Mth.lerp(arg0_m484a4333f0a456a5, this.interestedAngleO, this.interestedAngle) * 0.11F * (float) Math.PI;
   }

   private boolean canEat(ItemStack arg0_m15b0902d5a7a8f89) {
      return arg0_m15b0902d5a7a8f89.has(DataComponents.FOOD) && this.getTarget() == null && this.onGround() && !this.isSleeping();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m780a6116ca08e50b) {
      super.defineSynchedData(arg0_m780a6116ca08e50b);
      arg0_m780a6116ca08e50b.define(DATA_TRUSTED_ID_0, Optional.empty());
      arg0_m780a6116ca08e50b.define(DATA_TRUSTED_ID_1, Optional.empty());
      arg0_m780a6116ca08e50b.define(DATA_TYPE_ID, 0);
      arg0_m780a6116ca08e50b.define(DATA_FLAGS_ID, (byte)0);
   }

   public void setIsPouncing(boolean arg0_m274ec4fb7580bfd2) {
      this.setFlag(16, arg0_m274ec4fb7580bfd2);
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_maed093cbc2056974) {
      return SoundEvents.FOX_HURT;
   }

   public void setSitting(boolean arg0_mb223af98fb45e8bb) {
      this.setFlag(1, arg0_mb223af98fb45e8bb);
   }

   public boolean isJumping() {
      return this.jumping;
   }

   public Fox(EntityType<? extends Fox> arg0_mcb34ac515101c7a3, Level arg1_mcb34ac515101c7a3) {
      super(arg0_mcb34ac515101c7a3, arg1_mcb34ac515101c7a3);
      this.lookControl = new Fox.FoxLookControl();
      this.moveControl = new Fox.FoxMoveControl();
      this.setPathfindingMalus(PathType.DANGER_OTHER, 0.0F);
      this.setPathfindingMalus(PathType.DAMAGE_OTHER, 0.0F);
      this.setCanPickUpLoot(true);
      this.getNavigation().setRequiredPathLength(32.0F);
   }

   @Override
   protected void dropAllDeathLoot(ServerLevel arg0_ma8d1584e7a901943, DamageSource arg1_ma8d1584e7a901943) {
      ItemStack local3_1_ma8d1584e7a901943 = this.getItemBySlot(EquipmentSlot.MAINHAND);
      if (!local3_1_ma8d1584e7a901943.isEmpty()) {
         this.spawnAtLocation(arg0_ma8d1584e7a901943, local3_1_ma8d1584e7a901943);
         this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      }

      super.dropAllDeathLoot(arg0_ma8d1584e7a901943, arg1_ma8d1584e7a901943);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m670bb6303567699a) {
      super.addAdditionalSaveData(arg0_m670bb6303567699a);
      List<UUID> local2_1_m670bb6303567699a = this.getTrustedUUIDs();
      ListTag local3_2_m670bb6303567699a = new ListTag();

      for (UUID local5_4_m670bb6303567699a : local2_1_m670bb6303567699a) {
         local3_2_m670bb6303567699a.add(NbtUtils.createUUID(local5_4_m670bb6303567699a));
      }

      arg0_m670bb6303567699a.put("Trusted", local3_2_m670bb6303567699a);
      arg0_m670bb6303567699a.putBoolean("Sleeping", this.isSleeping());
      arg0_m670bb6303567699a.putString("Type", this.getVariant().getSerializedName());
      arg0_m670bb6303567699a.putBoolean("Sitting", this.isSitting());
      arg0_m670bb6303567699a.putBoolean("Crouching", this.isCrouching());
   }

   void setSleeping(boolean arg0_m9df9b1b3fc884143) {
      this.setFlag(32, arg0_m9df9b1b3fc884143);
   }

   class DefendTrustedTargetGoal extends NearestAttackableTargetGoal<LivingEntity> {
      @Nullable
      private LivingEntity trustedLastHurtBy;
      @Nullable
      private LivingEntity trustedLastHurt;
      private int timestamp;

      @Override
      public void start() {
         this.setTarget(this.trustedLastHurtBy);
         this.target = this.trustedLastHurtBy;
         if (this.trustedLastHurt != null) {
            this.timestamp = this.trustedLastHurt.getLastHurtByMobTimestamp();
         }

         Fox.this.playSound(SoundEvents.FOX_AGGRO, 1.0F, 1.0F);
         Fox.this.setDefending(true);
         Fox.this.wakeUp();
         super.start();
      }

      public DefendTrustedTargetGoal(
         Class<LivingEntity> arg1_m1168f349218e0641,
         boolean arg2_m1168f349218e0641,
         boolean arg3_m1168f349218e0641,
         @Nullable TargetingConditions.Selector arg4_m1168f349218e0641
      ) {
         super(Fox.this, arg1_m1168f349218e0641, 10, arg2_m1168f349218e0641, arg3_m1168f349218e0641, arg4_m1168f349218e0641);
      }

      @Override
      public boolean canUse() {
         if (this.randomInterval > 0 && this.mob.getRandom().nextInt(this.randomInterval) != 0) {
            return false;
         }

         ServerLevel local1_2_mafcc49bc5989d1f3 = getServerLevel(Fox.this.level());

         for (UUID local3_4_mafcc49bc5989d1f3 : Fox.this.getTrustedUUIDs()) {
            if (local1_2_mafcc49bc5989d1f3.getEntity(local3_4_mafcc49bc5989d1f3) instanceof LivingEntity local4_5_mafcc49bc5989d1f3) {
               this.trustedLastHurt = local4_5_mafcc49bc5989d1f3;
               this.trustedLastHurtBy = local4_5_mafcc49bc5989d1f3.getLastHurtByMob();
               int local5_6_mafcc49bc5989d1f3 = local4_5_mafcc49bc5989d1f3.getLastHurtByMobTimestamp();
               return local5_6_mafcc49bc5989d1f3 != this.timestamp && this.canAttack(this.trustedLastHurtBy, this.targetConditions);
            }
         }

         return false;
      }
   }

   class FaceplantGoal extends Goal {
      int countdown;

      @Override
      public void tick() {
         this.countdown--;
      }

      @Override
      public void start() {
         this.countdown = this.adjustedTickDelay(40);
      }

      @Override
      public boolean canUse() {
         return Fox.this.isFaceplanted();
      }

      @Override
      public void stop() {
         Fox.this.setFaceplanted(false);
      }

      public FaceplantGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.JUMP, Goal.Flag.MOVE));
      }

      @Override
      public boolean canContinueToUse() {
         return this.canUse() && this.countdown > 0;
      }
   }

   public class FoxAlertableEntitiesSelector implements TargetingConditions.Selector {
      @Override
      public boolean test(LivingEntity var1, ServerLevel var2) {
         if (var1 instanceof Fox) {
            return false;
         } else if (var1 instanceof Chicken || var1 instanceof Rabbit || var1 instanceof Monster) {
            return true;
         } else if (var1 instanceof TamableAnimal) {
            return !((TamableAnimal)var1).isTame();
         } else if (!(var1 instanceof Player) || !var1.isSpectator() && !((Player)var1).isCreative()) {
            return Fox.this.trusts(var1.getUUID()) ? false : !var1.isSleeping() && !var1.isDiscrete();
         } else {
            return false;
         }
      }
   }

   abstract class FoxBehaviorGoal extends Goal {
      private final TargetingConditions alertableTargeting = TargetingConditions.forCombat()
         .range(12.0)
         .ignoreLineOfSight()
         .selector(Fox.this.new FoxAlertableEntitiesSelector());

      protected boolean hasShelter() {
         BlockPos var1 = BlockPos.containing(Fox.this.getX(), Fox.this.getBoundingBox().maxY, Fox.this.getZ());
         return !Fox.this.level().canSeeSky(var1) && Fox.this.getWalkTargetValue(var1) >= 0.0F;
      }

      protected boolean alertable() {
         return !getServerLevel(Fox.this.level())
            .getNearbyEntities(LivingEntity.class, this.alertableTargeting, Fox.this, Fox.this.getBoundingBox().inflate(12.0, 6.0, 12.0))
            .isEmpty();
      }
   }

   class FoxBreedGoal extends BreedGoal {
      public FoxBreedGoal(double arg1_m64557c30a2722e3e) {
         super(Fox.this, arg1_m64557c30a2722e3e);
      }

      @Override
      protected void breed() {
         ServerLevel local1_1_m62adf1ae57093fc0 = this.level;
         Fox local2_2_m62adf1ae57093fc0 = (Fox)this.animal.getBreedOffspring(local1_1_m62adf1ae57093fc0, this.partner);
         if (local2_2_m62adf1ae57093fc0 != null) {
            ServerPlayer local3_3_m62adf1ae57093fc0 = this.animal.getLoveCause();
            ServerPlayer local4_4_m62adf1ae57093fc0 = this.partner.getLoveCause();
            ServerPlayer local5_5_m62adf1ae57093fc0 = local3_3_m62adf1ae57093fc0;
            if (local3_3_m62adf1ae57093fc0 != null) {
               local2_2_m62adf1ae57093fc0.addTrustedUUID(local3_3_m62adf1ae57093fc0.getUUID());
            } else {
               local5_5_m62adf1ae57093fc0 = local4_4_m62adf1ae57093fc0;
            }

            if (local4_4_m62adf1ae57093fc0 != null && local3_3_m62adf1ae57093fc0 != local4_4_m62adf1ae57093fc0) {
               local2_2_m62adf1ae57093fc0.addTrustedUUID(local4_4_m62adf1ae57093fc0.getUUID());
            }

            if (local5_5_m62adf1ae57093fc0 != null) {
               local5_5_m62adf1ae57093fc0.awardStat(Stats.ANIMALS_BRED);
               CriteriaTriggers.BRED_ANIMALS.trigger(local5_5_m62adf1ae57093fc0, this.animal, this.partner, local2_2_m62adf1ae57093fc0);
            }

            this.animal.setAge(6000);
            this.partner.setAge(6000);
            this.animal.resetLove();
            this.partner.resetLove();
            local2_2_m62adf1ae57093fc0.setAge(-24000);
            local2_2_m62adf1ae57093fc0.moveTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0F, 0.0F);
            local1_1_m62adf1ae57093fc0.addFreshEntityWithPassengers(local2_2_m62adf1ae57093fc0);
            this.level.broadcastEntityEvent(this.animal, (byte)18);
            if (local1_1_m62adf1ae57093fc0.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
               this.level
                  .addFreshEntity(
                     new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(), this.animal.getRandom().nextInt(7) + 1)
                  );
            }
         }
      }

      @Override
      public void start() {
         ((Fox)this.animal).clearStates();
         ((Fox)this.partner).clearStates();
         super.start();
      }
   }

   public class FoxEatBerriesGoal extends MoveToBlockGoal {
      private static final int WAIT_TICKS = 40;
      protected int ticksWaited;

      private void pickGlowBerry(BlockState arg0_m04c1358e4bf1b5de) {
         CaveVines.use(Fox.this, arg0_m04c1358e4bf1b5de, Fox.this.level(), this.blockPos);
      }

      public FoxEatBerriesGoal(double arg1_m3af14a3313cad7af, int arg2_m3af14a3313cad7af, int arg3_m3af14a3313cad7af) {
         super(Fox.this, arg1_m3af14a3313cad7af, arg2_m3af14a3313cad7af, arg3_m3af14a3313cad7af);
      }

      @Override
      protected boolean isValidTarget(LevelReader arg0_md4b1d2ca539207eb, BlockPos arg1_md4b1d2ca539207eb) {
         BlockState local3_1_md4b1d2ca539207eb = arg0_md4b1d2ca539207eb.getBlockState(arg1_md4b1d2ca539207eb);
         return local3_1_md4b1d2ca539207eb.is(Blocks.SWEET_BERRY_BUSH) && local3_1_md4b1d2ca539207eb.getValue(SweetBerryBushBlock.AGE) >= 2
            || CaveVines.hasGlowBerries(local3_1_md4b1d2ca539207eb);
      }

      @Override
      public boolean canUse() {
         return !Fox.this.isSleeping() && super.canUse();
      }

      protected void onReachedTarget() {
         if (getServerLevel(Fox.this.level()).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            BlockState local1_1_mbd3304d534474327 = Fox.this.level().getBlockState(this.blockPos);
            if (local1_1_mbd3304d534474327.is(Blocks.SWEET_BERRY_BUSH)) {
               this.pickSweetBerries(local1_1_mbd3304d534474327);
            } else if (CaveVines.hasGlowBerries(local1_1_mbd3304d534474327)) {
               this.pickGlowBerry(local1_1_mbd3304d534474327);
            }
         }
      }

      private void pickSweetBerries(BlockState arg0_mb7bf668f8872baa8) {
         int local2_1_mb7bf668f8872baa8 = arg0_mb7bf668f8872baa8.getValue(SweetBerryBushBlock.AGE);
         arg0_mb7bf668f8872baa8.setValue(SweetBerryBushBlock.AGE, 1);
         int local3_4_mb7bf668f8872baa8 = 1 + Fox.this.level().random.nextInt(2) + (local2_1_mb7bf668f8872baa8 == 3 ? 1 : 0);
         ItemStack local4_5_mb7bf668f8872baa8 = Fox.this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (local4_5_mb7bf668f8872baa8.isEmpty()) {
            Fox.this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.SWEET_BERRIES));
            local3_4_mb7bf668f8872baa8--;
         }

         if (local3_4_mb7bf668f8872baa8 > 0) {
            Block.popResource(Fox.this.level(), this.blockPos, new ItemStack(Items.SWEET_BERRIES, local3_4_mb7bf668f8872baa8));
         }

         Fox.this.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1.0F, 1.0F);
         Fox.this.level().setBlock(this.blockPos, arg0_mb7bf668f8872baa8.setValue(SweetBerryBushBlock.AGE, 1), 2);
         Fox.this.level().gameEvent(GameEvent.BLOCK_CHANGE, this.blockPos, GameEvent.Context.of(Fox.this));
      }

      @Override
      public void tick() {
         if (this.isReachedTarget()) {
            if (this.ticksWaited >= 40) {
               this.onReachedTarget();
            } else {
               this.ticksWaited++;
            }
         } else if (!this.isReachedTarget() && Fox.this.random.nextFloat() < 0.05F) {
            Fox.this.playSound(SoundEvents.FOX_SNIFF, 1.0F, 1.0F);
         }

         super.tick();
      }

      @Override
      public double acceptedDistance() {
         return 2.0;
      }

      @Override
      public void start() {
         this.ticksWaited = 0;
         Fox.this.setSitting(false);
         super.start();
      }

      @Override
      public boolean shouldRecalculatePath() {
         return this.tryTicks % 100 == 0;
      }
   }

   class FoxFloatGoal extends FloatGoal {
      @Override
      public boolean canUse() {
         return Fox.this.isInWater() && Fox.this.getFluidHeight(FluidTags.WATER) > 0.25 || Fox.this.isInLava();
      }

      @Override
      public void start() {
         super.start();
         Fox.this.clearStates();
      }

      public FoxFloatGoal() {
         super(Fox.this);
      }
   }

   static class FoxFollowParentGoal extends FollowParentGoal {
      private final Fox fox;

      public FoxFollowParentGoal(Fox arg0_m9952e40a277c74a5, double arg1_m9952e40a277c74a5) {
         super(arg0_m9952e40a277c74a5, arg1_m9952e40a277c74a5);
         this.fox = arg0_m9952e40a277c74a5;
      }

      @Override
      public boolean canUse() {
         return !this.fox.isDefending() && super.canUse();
      }

      @Override
      public boolean canContinueToUse() {
         return !this.fox.isDefending() && super.canContinueToUse();
      }

      @Override
      public void start() {
         this.fox.clearStates();
         super.start();
      }
   }

   public static class FoxGroupData extends AgeableMob.AgeableMobGroupData {
      public final Fox.Variant variant;

      public FoxGroupData(Fox.Variant var1) {
         super(false);
         this.variant = var1;
      }
   }

   class FoxLookAtPlayerGoal extends LookAtPlayerGoal {
      public FoxLookAtPlayerGoal(Mob arg1_m8a0d3adfdebdee21, Class<? extends LivingEntity> arg2_m8a0d3adfdebdee21, float arg3_m8a0d3adfdebdee21) {
         super(arg1_m8a0d3adfdebdee21, arg2_m8a0d3adfdebdee21, arg3_m8a0d3adfdebdee21);
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && !Fox.this.isFaceplanted() && !Fox.this.isInterested();
      }

      @Override
      public boolean canUse() {
         return super.canUse() && !Fox.this.isFaceplanted() && !Fox.this.isInterested();
      }
   }

   public class FoxLookControl extends LookControl {
      public FoxLookControl() {
         super(Fox.this);
      }

      @Override
      protected boolean resetXRotOnTick() {
         return !Fox.this.isPouncing() && !Fox.this.isCrouching() && !Fox.this.isInterested() && !Fox.this.isFaceplanted();
      }

      @Override
      public void tick() {
         if (!Fox.this.isSleeping()) {
            super.tick();
         }
      }
   }

   class FoxMeleeAttackGoal extends MeleeAttackGoal {
      @Override
      public void start() {
         Fox.this.setIsInterested(false);
         super.start();
      }

      @Override
      public boolean canUse() {
         return !Fox.this.isSitting() && !Fox.this.isSleeping() && !Fox.this.isCrouching() && !Fox.this.isFaceplanted() && super.canUse();
      }

      @Override
      protected void checkAndPerformAttack(LivingEntity arg0_m606e1bb80ab3f3c2) {
         if (this.canPerformAttack(arg0_m606e1bb80ab3f3c2)) {
            this.resetAttackCooldown();
            this.mob.doHurtTarget(getServerLevel(this.mob), arg0_m606e1bb80ab3f3c2);
            Fox.this.playSound(SoundEvents.FOX_BITE, 1.0F, 1.0F);
         }
      }

      public FoxMeleeAttackGoal(double arg1_m3750ee7383de9185, boolean arg2_m3750ee7383de9185) {
         super(Fox.this, arg1_m3750ee7383de9185, arg2_m3750ee7383de9185);
      }
   }

   class FoxMoveControl extends MoveControl {
      public FoxMoveControl() {
         super(Fox.this);
      }

      @Override
      public void tick() {
         if (Fox.this.canMove()) {
            super.tick();
         }
      }
   }

   class FoxPanicGoal extends PanicGoal {
      public FoxPanicGoal(double arg1_m1d63b9ca730fa9ed) {
         super(Fox.this, arg1_m1d63b9ca730fa9ed);
      }

      @Override
      public boolean shouldPanic() {
         return !Fox.this.isDefending() && super.shouldPanic();
      }
   }

   public class FoxPounceGoal extends JumpGoal {
      @Override
      public boolean isInterruptable() {
         return false;
      }

      @Override
      public boolean canContinueToUse() {
         LivingEntity local1_1_mb5cebbf41a863fa2 = Fox.this.getTarget();
         if (local1_1_mb5cebbf41a863fa2 != null && local1_1_mb5cebbf41a863fa2.isAlive()) {
            double local2_2_mb5cebbf41a863fa2 = Fox.this.getDeltaMovement().y;
            return (!(local2_2_mb5cebbf41a863fa2 * local2_2_mb5cebbf41a863fa2 < 0.05F) || !(Math.abs(Fox.this.getXRot()) < 15.0F) || !Fox.this.onGround())
               && !Fox.this.isFaceplanted();
         } else {
            return false;
         }
      }

      @Override
      public boolean canUse() {
         if (!Fox.this.isFullyCrouched()) {
            return false;
         }

         LivingEntity local1_2_m79f6ce111e61424c = Fox.this.getTarget();
         if (local1_2_m79f6ce111e61424c != null && local1_2_m79f6ce111e61424c.isAlive()) {
            if (local1_2_m79f6ce111e61424c.getMotionDirection() != local1_2_m79f6ce111e61424c.getDirection()) {
               return false;
            }

            boolean local2_4_m79f6ce111e61424c = Fox.isPathClear(Fox.this, local1_2_m79f6ce111e61424c);
            if (!local2_4_m79f6ce111e61424c) {
               Fox.this.getNavigation().createPath(local1_2_m79f6ce111e61424c, 0);
               Fox.this.setIsCrouching(false);
               Fox.this.setIsInterested(false);
            }

            return local2_4_m79f6ce111e61424c;
         } else {
            return false;
         }
      }

      @Override
      public void start() {
         Fox.this.setJumping(true);
         Fox.this.setIsPouncing(true);
         Fox.this.setIsInterested(false);
         LivingEntity local1_1_me2009b6564ae5f94 = Fox.this.getTarget();
         if (local1_1_me2009b6564ae5f94 != null) {
            Fox.this.getLookControl().setLookAt(local1_1_me2009b6564ae5f94, 60.0F, 30.0F);
            Vec3 local2_2_me2009b6564ae5f94 = new Vec3(
                  local1_1_me2009b6564ae5f94.getX() - Fox.this.getX(),
                  local1_1_me2009b6564ae5f94.getY() - Fox.this.getY(),
                  local1_1_me2009b6564ae5f94.getZ() - Fox.this.getZ()
               )
               .normalize();
            Fox.this.setDeltaMovement(Fox.this.getDeltaMovement().add(local2_2_me2009b6564ae5f94.x * 0.8, 0.9, local2_2_me2009b6564ae5f94.z * 0.8));
         }

         Fox.this.getNavigation().stop();
      }

      @Override
      public void stop() {
         Fox.this.setIsCrouching(false);
         Fox.this.crouchAmount = 0.0F;
         Fox.this.crouchAmountO = 0.0F;
         Fox.this.setIsInterested(false);
         Fox.this.setIsPouncing(false);
      }

      @Override
      public void tick() {
         LivingEntity local1_1_m6455c4dea0e5aa4f = Fox.this.getTarget();
         if (local1_1_m6455c4dea0e5aa4f != null) {
            Fox.this.getLookControl().setLookAt(local1_1_m6455c4dea0e5aa4f, 60.0F, 30.0F);
         }

         if (!Fox.this.isFaceplanted()) {
            Vec3 local2_3_m6455c4dea0e5aa4f = Fox.this.getDeltaMovement();
            if (local2_3_m6455c4dea0e5aa4f.y * local2_3_m6455c4dea0e5aa4f.y < 0.03F && Fox.this.getXRot() != 0.0F) {
               Fox.this.setXRot(Mth.rotLerp(0.2F, Fox.this.getXRot(), 0.0F));
            } else {
               double local3_5_m6455c4dea0e5aa4f = local2_3_m6455c4dea0e5aa4f.horizontalDistance();
               double local5_6_m6455c4dea0e5aa4f = Math.signum(-local2_3_m6455c4dea0e5aa4f.y)
                  * Math.acos(local3_5_m6455c4dea0e5aa4f / local2_3_m6455c4dea0e5aa4f.length())
                  * 180.0
                  / (float) Math.PI;
               Fox.this.setXRot((float)local5_6_m6455c4dea0e5aa4f);
            }
         }

         if (local1_1_m6455c4dea0e5aa4f != null && Fox.this.distanceTo(local1_1_m6455c4dea0e5aa4f) <= 2.0F) {
            Fox.this.doHurtTarget(getServerLevel(Fox.this.level()), local1_1_m6455c4dea0e5aa4f);
         } else if (Fox.this.getXRot() > 0.0F
            && Fox.this.onGround()
            && (float)Fox.this.getDeltaMovement().y != 0.0F
            && Fox.this.level().getBlockState(Fox.this.blockPosition()).is(Blocks.SNOW)) {
            Fox.this.setXRot(60.0F);
            Fox.this.setTarget(null);
            Fox.this.setFaceplanted(true);
         }
      }
   }

   class FoxSearchForItemsGoal extends Goal {
      @Override
      public void tick() {
         java.util.List<net.minecraft.world.entity.item.ItemEntity> var1 = Fox.this.level().getEntitiesOfClass(ItemEntity.class, Fox.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Fox.ALLOWED_ITEMS);
         ItemStack var2 = Fox.this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (var2.isEmpty() && !var1.isEmpty()) {
            Fox.this.getNavigation().moveTo((Entity)var1.get(0), 1.2F);
         }
      }

      @Override
      public void start() {
         java.util.List<net.minecraft.world.entity.item.ItemEntity> var1 = Fox.this.level().getEntitiesOfClass(ItemEntity.class, Fox.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Fox.ALLOWED_ITEMS);
         if (!var1.isEmpty()) {
            Fox.this.getNavigation().moveTo((Entity)var1.get(0), 1.2F);
         }
      }

      @Override
      public boolean canUse() {
         if (!Fox.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            return false;
         }

         if (Fox.this.getTarget() != null || Fox.this.getLastHurtByMob() != null) {
            return false;
         }

         if (!Fox.this.canMove()) {
            return false;
         }

         if (Fox.this.getRandom().nextInt(reducedTickDelay(10)) != 0) {
            return false;
         }

         java.util.List<net.minecraft.world.entity.item.ItemEntity> var1 = Fox.this.level().getEntitiesOfClass(ItemEntity.class, Fox.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Fox.ALLOWED_ITEMS);
         return !var1.isEmpty() && Fox.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
      }

      public FoxSearchForItemsGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }
   }

   class FoxStrollThroughVillageGoal extends StrollThroughVillageGoal {
      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && this.canFoxMove();
      }

      @Override
      public void start() {
         Fox.this.clearStates();
         super.start();
      }

      private boolean canFoxMove() {
         return !Fox.this.isSleeping() && !Fox.this.isSitting() && !Fox.this.isDefending() && Fox.this.getTarget() == null;
      }

      public FoxStrollThroughVillageGoal(int arg1_m2d1f8d3c06bf1e5f, int arg2_m2d1f8d3c06bf1e5f) {
         super(Fox.this, arg2_m2d1f8d3c06bf1e5f);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && this.canFoxMove();
      }
   }

   class PerchAndSearchGoal extends Fox.FoxBehaviorGoal {
      private double relX;
      private double relZ;
      private int lookTime;
      private int looksRemaining;

      @Override
      public boolean canContinueToUse() {
         return this.looksRemaining > 0;
      }

      @Override
      public void start() {
         this.resetLook();
         this.looksRemaining = 2 + Fox.this.getRandom().nextInt(3);
         Fox.this.setSitting(true);
         Fox.this.getNavigation().stop();
      }

      public PerchAndSearchGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public boolean canUse() {
         return Fox.this.getLastHurtByMob() == null
            && Fox.this.getRandom().nextFloat() < 0.02F
            && !Fox.this.isSleeping()
            && Fox.this.getTarget() == null
            && Fox.this.getNavigation().isDone()
            && !this.alertable()
            && !Fox.this.isPouncing()
            && !Fox.this.isCrouching();
      }

      @Override
      public void stop() {
         Fox.this.setSitting(false);
      }

      @Override
      public void tick() {
         this.lookTime--;
         if (this.lookTime <= 0) {
            this.looksRemaining--;
            this.resetLook();
         }

         Fox.this.getLookControl()
            .setLookAt(Fox.this.getX() + this.relX, Fox.this.getEyeY(), Fox.this.getZ() + this.relZ, Fox.this.getMaxHeadYRot(), Fox.this.getMaxHeadXRot());
      }

      private void resetLook() {
         double local1_1_m4fa70e8cb9a8c990 = (Math.PI * 2) * Fox.this.getRandom().nextDouble();
         this.relX = Math.cos(local1_1_m4fa70e8cb9a8c990);
         this.relZ = Math.sin(local1_1_m4fa70e8cb9a8c990);
         this.lookTime = this.adjustedTickDelay(80 + Fox.this.getRandom().nextInt(20));
      }
   }

   class SeekShelterGoal extends FleeSunGoal {
      private int interval = reducedTickDelay(100);

      public SeekShelterGoal(double arg1_m83cba416497977bf) {
         super(Fox.this, arg1_m83cba416497977bf);
      }

      @Override
      public void start() {
         Fox.this.clearStates();
         super.start();
      }

      @Override
      public boolean canUse() {
         if (!Fox.this.isSleeping() && this.mob.getTarget() == null) {
            if (Fox.this.level().isThundering() && Fox.this.level().canSeeSky(this.mob.blockPosition())) {
               return this.setWantedPos();
            } else if (this.interval > 0) {
               this.interval--;
               return false;
            } else {
               this.interval = 100;
               BlockPos local1_3_m2370dce0fccf10d9 = this.mob.blockPosition();
               return Fox.this.level().isDay()
                  && Fox.this.level().canSeeSky(local1_3_m2370dce0fccf10d9)
                  && !((ServerLevel)Fox.this.level()).isVillage(local1_3_m2370dce0fccf10d9)
                  && this.setWantedPos();
            }
         } else {
            return false;
         }
      }
   }

   class SleepGoal extends Fox.FoxBehaviorGoal {
      private static final int WAIT_TIME_BEFORE_SLEEP = reducedTickDelay(140);
      private int countdown = Fox.this.random.nextInt(WAIT_TIME_BEFORE_SLEEP);

      @Override
      public void stop() {
         this.countdown = Fox.this.random.nextInt(WAIT_TIME_BEFORE_SLEEP);
         Fox.this.clearStates();
      }

      private boolean canSleep() {
         if (this.countdown > 0) {
            this.countdown--;
            return false;
         } else {
            return Fox.this.level().isDay() && this.hasShelter() && !this.alertable() && !Fox.this.isInPowderSnow;
         }
      }

      @Override
      public boolean canContinueToUse() {
         return this.canSleep();
      }

      @Override
      public void start() {
         Fox.this.setSitting(false);
         Fox.this.setIsCrouching(false);
         Fox.this.setIsInterested(false);
         Fox.this.setJumping(false);
         Fox.this.setSleeping(true);
         Fox.this.getNavigation().stop();
         Fox.this.getMoveControl().setWantedPosition(Fox.this.getX(), Fox.this.getY(), Fox.this.getZ(), 0.0);
      }

      @Override
      public boolean canUse() {
         return Fox.this.xxa == 0.0F && Fox.this.yya == 0.0F && Fox.this.zza == 0.0F ? this.canSleep() || Fox.this.isSleeping() : false;
      }

      public SleepGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
      }
   }

   class StalkPreyGoal extends Goal {
      @Override
      public boolean canUse() {
         if (Fox.this.isSleeping()) {
            return false;
         }

         LivingEntity var1 = Fox.this.getTarget();
         return var1 != null
            && var1.isAlive()
            && Fox.STALKABLE_PREY.test(var1)
            && Fox.this.distanceToSqr(var1) > 36.0
            && !Fox.this.isCrouching()
            && !Fox.this.isInterested()
            && !Fox.this.jumping;
      }

      @Override
      public void start() {
         Fox.this.setSitting(false);
         Fox.this.setFaceplanted(false);
      }

      public StalkPreyGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public void tick() {
         LivingEntity var1 = Fox.this.getTarget();
         if (var1 != null) {
            Fox.this.getLookControl().setLookAt(var1, Fox.this.getMaxHeadYRot(), Fox.this.getMaxHeadXRot());
            if (Fox.this.distanceToSqr(var1) <= 36.0) {
               Fox.this.setIsInterested(true);
               Fox.this.setIsCrouching(true);
               Fox.this.getNavigation().stop();
            } else {
               Fox.this.getNavigation().moveTo(var1, 1.5);
            }
         }
      }

      @Override
      public void stop() {
         LivingEntity var1 = Fox.this.getTarget();
         if (var1 != null && Fox.isPathClear(Fox.this, var1)) {
            Fox.this.setIsInterested(true);
            Fox.this.setIsCrouching(true);
            Fox.this.getNavigation().stop();
            Fox.this.getLookControl().setLookAt(var1, Fox.this.getMaxHeadYRot(), Fox.this.getMaxHeadXRot());
         } else {
            Fox.this.setIsInterested(false);
            Fox.this.setIsCrouching(false);
         }
      }
   }

   public enum Variant implements StringRepresentable {
      RED(0, "red"),
      SNOW(1, "snow");

      public static final StringRepresentable.EnumCodec<Fox.Variant> CODEC = StringRepresentable.fromEnum(Fox.Variant::values);
      private static final IntFunction<Fox.Variant> BY_ID = ByIdMap.continuous(Fox.Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
      private final int id;
      private final String name;

      Variant(int arg2_m8379ac5bd9ccb11c, String arg3_m8379ac5bd9ccb11c) {
         this.id = arg2_m8379ac5bd9ccb11c;
         this.name = arg3_m8379ac5bd9ccb11c;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public int getId() {
         return this.id;
      }

      public static Fox.Variant byName(String arg0_m215e5c424164e813) {
         return CODEC.byName(arg0_m215e5c424164e813, RED);
      }

      public static Fox.Variant byId(int arg0_m16aeee32aa42433e) {
         return BY_ID.apply(arg0_m16aeee32aa42433e);
      }

      public static Fox.Variant byBiome(Holder<Biome> arg0_m41842487a1498bd6) {
         return arg0_m41842487a1498bd6.is(BiomeTags.SPAWNS_SNOW_FOXES) ? SNOW : RED;
      }
   }
}

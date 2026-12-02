package net.minecraft.world.entity.animal;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.CatVariantTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.CatLieOnBedGoal;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OcelotAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.AABB;

public class Cat extends TamableAnimal implements VariantHolder<Holder<CatVariant>> {
   public static final double TEMPT_SPEED_MOD = 0.6;
   public static final double WALK_SPEED_MOD = 0.8;
   public static final double SPRINT_SPEED_MOD = 1.33;
   private static final EntityDataAccessor<Holder<CatVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.CAT_VARIANT);
   private static final EntityDataAccessor<Boolean> IS_LYING = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> RELAX_STATE_ONE = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR = SynchedEntityData.defineId(Cat.class, EntityDataSerializers.INT);
   private static final ResourceKey<CatVariant> DEFAULT_VARIANT = CatVariant.BLACK;
   @Nullable
   private Cat.CatAvoidEntityGoal<Player> avoidPlayersGoal;
   @Nullable
   private TemptGoal temptGoal;
   private float lieDownAmount;
   private float lieDownAmountO;
   private float lieDownAmountTail;
   private float lieDownAmountOTail;
   private boolean isLyingOnTopOfSleepingPlayer;
   private float relaxStateOneAmount;
   private float relaxStateOneAmountO;

   public float getLieDownAmount(float arg0_mb0d1af190922be2a) {
      return Mth.lerp(arg0_mb0d1af190922be2a, this.lieDownAmountO, this.lieDownAmount);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.temptGoal != null && this.temptGoal.isRunning() && !this.isTame() && this.tickCount % 100 == 0) {
         this.playSound(SoundEvents.CAT_BEG_FOR_FOOD, 1.0F, 1.0F);
      }

      this.handleLieDown();
   }

   public Holder<CatVariant> getVariant() {
      return this.entityData.get(DATA_VARIANT_ID);
   }

   @Override
   protected void registerGoals() {
      this.temptGoal = new Cat.CatTemptGoal(this, 0.6, arg0_mbc6dbca5ddc5d95e -> arg0_mbc6dbca5ddc5d95e.is(ItemTags.CAT_FOOD), true);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(1, new TamableAnimal.TamableAnimalPanicGoal(1.5));
      this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(3, new Cat.CatRelaxOnOwnerGoal(this));
      this.goalSelector.addGoal(4, this.temptGoal);
      this.goalSelector.addGoal(5, new CatLieOnBedGoal(this, 1.1, 8));
      this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
      this.goalSelector.addGoal(7, new CatSitOnBlockGoal(this, 0.8));
      this.goalSelector.addGoal(8, new LeapAtTargetGoal(this, 0.3F));
      this.goalSelector.addGoal(9, new OcelotAttackGoal(this));
      this.goalSelector.addGoal(10, new BreedGoal(this, 0.8));
      this.goalSelector.addGoal(11, new WaterAvoidingRandomStrollGoal(this, 0.8, 1.0000001E-5F));
      this.goalSelector.addGoal(12, new LookAtPlayerGoal(this, Player.class, 10.0F));
      this.targetSelector.addGoal(1, new NonTameRandomTargetGoal<>(this, Rabbit.class, false, null));
      this.targetSelector.addGoal(1, new NonTameRandomTargetGoal<>(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
   }

   public void setLying(boolean arg0_m8ab34e1b2b5a9660) {
      this.entityData.set(IS_LYING, arg0_m8ab34e1b2b5a9660);
   }

   @Override
   public boolean isSteppingCarefully() {
      return this.isCrouching() || super.isSteppingCarefully();
   }

   private void updateRelaxStateOneAmount() {
      this.relaxStateOneAmountO = this.relaxStateOneAmount;
      if (this.isRelaxStateOne()) {
         this.relaxStateOneAmount = Math.min(1.0F, this.relaxStateOneAmount + 0.1F);
      } else {
         this.relaxStateOneAmount = Math.max(0.0F, this.relaxStateOneAmount - 0.13F);
      }
   }

   private void tryToTame(Player arg0_md5ce32250e1a6732) {
      if (this.random.nextInt(3) == 0) {
         this.tame(arg0_md5ce32250e1a6732);
         this.setOrderedToSit(true);
         this.level().broadcastEntityEvent(this, (byte)7);
      } else {
         this.level().broadcastEntityEvent(this, (byte)6);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m296dec446ff43874) {
      super.defineSynchedData(arg0_m296dec446ff43874);
      arg0_m296dec446ff43874.define(DATA_VARIANT_ID, BuiltInRegistries.CAT_VARIANT.getOrThrow(DEFAULT_VARIANT));
      arg0_m296dec446ff43874.define(IS_LYING, false);
      arg0_m296dec446ff43874.define(RELAX_STATE_ONE, false);
      arg0_m296dec446ff43874.define(DATA_COLLAR_COLOR, DyeColor.RED.getId());
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m7fc8806c0875d869, InteractionHand arg1_m7fc8806c0875d869) {
      ItemStack local3_1_m7fc8806c0875d869 = arg0_m7fc8806c0875d869.getItemInHand(arg1_m7fc8806c0875d869);
      Item local4_2_m7fc8806c0875d869 = local3_1_m7fc8806c0875d869.getItem();
      if (this.isTame()) {
         if (this.isOwnedBy(arg0_m7fc8806c0875d869)) {
            if (local4_2_m7fc8806c0875d869 instanceof DyeItem local5_3_m7fc8806c0875d869) {
               DyeColor local6_4_m7fc8806c0875d869 = local5_3_m7fc8806c0875d869.getDyeColor();
               if (local6_4_m7fc8806c0875d869 != this.getCollarColor()) {
                  if (!this.level().isClientSide()) {
                     this.setCollarColor(local6_4_m7fc8806c0875d869);
                     local3_1_m7fc8806c0875d869.consume(1, arg0_m7fc8806c0875d869);
                     this.setPersistenceRequired();
                  }

                  return InteractionResult.SUCCESS;
               }
            } else if (this.isFood(local3_1_m7fc8806c0875d869) && this.getHealth() < this.getMaxHealth()) {
               if (!this.level().isClientSide()) {
                  this.usePlayerItem(arg0_m7fc8806c0875d869, arg1_m7fc8806c0875d869, local3_1_m7fc8806c0875d869);
                  FoodProperties local6_8_m7fc8806c0875d869 = local3_1_m7fc8806c0875d869.get(DataComponents.FOOD);
                  this.heal(local6_8_m7fc8806c0875d869 != null ? local6_8_m7fc8806c0875d869.nutrition() : 1.0F);
                  this.playEatingSound();
               }

               return InteractionResult.SUCCESS;
            }

            InteractionResult local5_13_m7fc8806c0875d869 = super.mobInteract(arg0_m7fc8806c0875d869, arg1_m7fc8806c0875d869);
            if (!local5_13_m7fc8806c0875d869.consumesAction()) {
               this.setOrderedToSit(!this.isOrderedToSit());
               return InteractionResult.SUCCESS;
            }

            return local5_13_m7fc8806c0875d869;
         }
      } else if (this.isFood(local3_1_m7fc8806c0875d869)) {
         if (!this.level().isClientSide()) {
            this.usePlayerItem(arg0_m7fc8806c0875d869, arg1_m7fc8806c0875d869, local3_1_m7fc8806c0875d869);
            this.tryToTame(arg0_m7fc8806c0875d869);
            this.setPersistenceRequired();
            this.playEatingSound();
         }

         return InteractionResult.SUCCESS;
      }

      InteractionResult local5_20_m7fc8806c0875d869 = super.mobInteract(arg0_m7fc8806c0875d869, arg1_m7fc8806c0875d869);
      if (local5_20_m7fc8806c0875d869.consumesAction()) {
         this.setPersistenceRequired();
      }

      return local5_20_m7fc8806c0875d869;
   }

   private void handleLieDown() {
      if ((this.isLying() || this.isRelaxStateOne()) && this.tickCount % 5 == 0) {
         this.playSound(SoundEvents.CAT_PURR, 0.6F + 0.4F * (this.random.nextFloat() - this.random.nextFloat()), 1.0F);
      }

      this.updateLieDownAmount();
      this.updateRelaxStateOneAmount();
      this.isLyingOnTopOfSleepingPlayer = false;
      if (this.isLying()) {
         BlockPos local1_3_m90a336f1b186e08d = this.blockPosition();

         for (Player local3_5_m90a336f1b186e08d : this.level().getEntitiesOfClass(Player.class, new AABB(local1_3_m90a336f1b186e08d).inflate(2.0, 2.0, 2.0))) {
            if (local3_5_m90a336f1b186e08d.isSleeping()) {
               this.isLyingOnTopOfSleepingPlayer = true;
               break;
            }
         }
      }
   }

   public boolean isLying() {
      return this.entityData.get(IS_LYING);
   }

   private void updateLieDownAmount() {
      this.lieDownAmountO = this.lieDownAmount;
      this.lieDownAmountOTail = this.lieDownAmountTail;
      if (this.isLying()) {
         this.lieDownAmount = Math.min(1.0F, this.lieDownAmount + 0.15F);
         this.lieDownAmountTail = Math.min(1.0F, this.lieDownAmountTail + 0.08F);
      } else {
         this.lieDownAmount = Math.max(0.0F, this.lieDownAmount - 0.22F);
         this.lieDownAmountTail = Math.max(0.0F, this.lieDownAmountTail - 0.13F);
      }
   }

   @Override
   protected void playEatingSound() {
      this.playSound(SoundEvents.CAT_EAT, 1.0F, 1.0F);
   }

   public boolean isLyingOnTopOfSleepingPlayer() {
      return this.isLyingOnTopOfSleepingPlayer;
   }

   private void setCollarColor(DyeColor arg0_m227eaa311945b510) {
      this.entityData.set(DATA_COLLAR_COLOR, arg0_m227eaa311945b510.getId());
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mdfd688935d756fb2) {
      super.addAdditionalSaveData(arg0_mdfd688935d756fb2);
      arg0_mdfd688935d756fb2.putString("variant", this.getVariant().unwrapKey().orElse(DEFAULT_VARIANT).location().toString());
      arg0_mdfd688935d756fb2.putByte("CollarColor", (byte)this.getCollarColor().getId());
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CAT_DEATH;
   }

   public void setVariant(Holder<CatVariant> arg0_mdcba5d1cccac1d3f) {
      this.entityData.set(DATA_VARIANT_ID, arg0_mdcba5d1cccac1d3f);
   }

   @Override
   public int getAmbientSoundInterval() {
      return 120;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m8a89fd941072be9e) {
      return !this.isTame() && this.tickCount > 2400;
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      if (this.isTame()) {
         if (this.isInLove()) {
            return SoundEvents.CAT_PURR;
         } else {
            return this.random.nextInt(4) == 0 ? SoundEvents.CAT_PURREOW : SoundEvents.CAT_AMBIENT;
         }
      } else {
         return SoundEvents.CAT_STRAY_AMBIENT;
      }
   }

   boolean isRelaxStateOne() {
      return this.entityData.get(RELAX_STATE_ONE);
   }

   public void hiss() {
      this.makeSound(SoundEvents.CAT_HISS);
   }

   protected void reassessTameGoals() {
      if (this.avoidPlayersGoal == null) {
         this.avoidPlayersGoal = new Cat.CatAvoidEntityGoal<>(this, Player.class, 16.0F, 0.8, 1.33);
      }

      this.goalSelector.removeGoal(this.avoidPlayersGoal);
      if (!this.isTame()) {
         this.goalSelector.addGoal(4, this.avoidPlayersGoal);
      }
   }

   public float getLieDownAmountTail(float arg0_m868e1fb7f81df258) {
      return Mth.lerp(arg0_m868e1fb7f81df258, this.lieDownAmountOTail, this.lieDownAmountTail);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m8201d92f28361eaf,
      DifficultyInstance arg1_m8201d92f28361eaf,
      EntitySpawnReason arg2_m8201d92f28361eaf,
      @Nullable SpawnGroupData arg3_m8201d92f28361eaf
   ) {
      arg3_m8201d92f28361eaf = super.finalizeSpawn(arg0_m8201d92f28361eaf, arg1_m8201d92f28361eaf, arg2_m8201d92f28361eaf, arg3_m8201d92f28361eaf);
      boolean local5_3_m8201d92f28361eaf = arg0_m8201d92f28361eaf.getMoonBrightness() > 0.9F;
      TagKey<CatVariant> local6_6_m8201d92f28361eaf = local5_3_m8201d92f28361eaf ? CatVariantTags.FULL_MOON_SPAWNS : CatVariantTags.DEFAULT_SPAWNS;
      BuiltInRegistries.CAT_VARIANT.getRandomElementOf(local6_6_m8201d92f28361eaf, arg0_m8201d92f28361eaf.getRandom()).ifPresent(this::setVariant);
      ServerLevel local7_7_m8201d92f28361eaf = arg0_m8201d92f28361eaf.getLevel();
      if (local7_7_m8201d92f28361eaf.structureManager().getStructureWithPieceAt(this.blockPosition(), StructureTags.CATS_SPAWN_AS_BLACK).isValid()) {
         this.setVariant(BuiltInRegistries.CAT_VARIANT.getOrThrow(CatVariant.ALL_BLACK));
         this.setPersistenceRequired();
      }

      return arg3_m8201d92f28361eaf;
   }

   @Nullable
   public Cat getBreedOffspring(ServerLevel arg0_mbf5731621fcf6b13, AgeableMob arg1_mbf5731621fcf6b13) {
      Cat local3_1_mbf5731621fcf6b13 = EntityType.CAT.create(arg0_mbf5731621fcf6b13, EntitySpawnReason.BREEDING);
      if (local3_1_mbf5731621fcf6b13 != null && arg1_mbf5731621fcf6b13 instanceof Cat local4_2_mbf5731621fcf6b13) {
         if (this.random.nextBoolean()) {
            local3_1_mbf5731621fcf6b13.setVariant(this.getVariant());
         } else {
            local3_1_mbf5731621fcf6b13.setVariant(local4_2_mbf5731621fcf6b13.getVariant());
         }

         if (this.isTame()) {
            local3_1_mbf5731621fcf6b13.setOwnerUUID(this.getOwnerUUID());
            local3_1_mbf5731621fcf6b13.setTame(true, true);
            DyeColor local5_5_mbf5731621fcf6b13 = this.getCollarColor();
            DyeColor local6_6_mbf5731621fcf6b13 = local4_2_mbf5731621fcf6b13.getCollarColor();
            local3_1_mbf5731621fcf6b13.setCollarColor(DyeColor.getMixedColor(arg0_mbf5731621fcf6b13, local5_5_mbf5731621fcf6b13, local6_6_mbf5731621fcf6b13));
         }
      }

      return local3_1_mbf5731621fcf6b13;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mabf1a0b0730eefe0) {
      return SoundEvents.CAT_HURT;
   }

   public Cat(EntityType<? extends Cat> arg0_m775c7ff6de8fee05, Level arg1_m775c7ff6de8fee05) {
      super(arg0_m775c7ff6de8fee05, arg1_m775c7ff6de8fee05);
      this.reassessTameGoals();
   }

   @Override
   public boolean isFood(ItemStack arg0_m7133bdcf6927de5a) {
      return arg0_m7133bdcf6927de5a.is(ItemTags.CAT_FOOD);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m4473e2ad03a5f8f5) {
      super.readAdditionalSaveData(arg0_m4473e2ad03a5f8f5);
      Optional.ofNullable(ResourceLocation.tryParse(arg0_m4473e2ad03a5f8f5.getString("variant")))
         .map(arg0_mb5f0fcada0eabccb -> ResourceKey.create(Registries.CAT_VARIANT, arg0_mb5f0fcada0eabccb))
         .flatMap(BuiltInRegistries.CAT_VARIANT::get)
         .ifPresent(this::setVariant);
      if (arg0_m4473e2ad03a5f8f5.contains("CollarColor", 99)) {
         this.setCollarColor(DyeColor.byId(arg0_m4473e2ad03a5f8f5.getInt("CollarColor")));
      }
   }

   public float getRelaxStateOneAmount(float arg0_me70e0f1d683ea8af) {
      return Mth.lerp(arg0_me70e0f1d683ea8af, this.relaxStateOneAmountO, this.relaxStateOneAmount);
   }

   public DyeColor getCollarColor() {
      return DyeColor.byId(this.entityData.get(DATA_COLLAR_COLOR));
   }

   @Override
   public boolean canMate(Animal arg0_m79165110fd23ff79) {
      if (!this.isTame()) {
         return false;
      } else {
         return arg0_m79165110fd23ff79 instanceof Cat local2_2_m79165110fd23ff79
            ? local2_2_m79165110fd23ff79.isTame() && super.canMate(arg0_m79165110fd23ff79)
            : false;
      }
   }

   @Override
   public void customServerAiStep(ServerLevel arg0_m888e58405abf9c59) {
      if (this.getMoveControl().hasWanted()) {
         double local2_1_m888e58405abf9c59 = this.getMoveControl().getSpeedModifier();
         if (local2_1_m888e58405abf9c59 == 0.6) {
            this.setPose(Pose.CROUCHING);
            this.setSprinting(false);
         } else if (local2_1_m888e58405abf9c59 == 1.33) {
            this.setPose(Pose.STANDING);
            this.setSprinting(true);
         } else {
            this.setPose(Pose.STANDING);
            this.setSprinting(false);
         }
      } else {
         this.setPose(Pose.STANDING);
         this.setSprinting(false);
      }
   }

   @Override
   public void setTame(boolean arg0_m75396dee64ef4c88, boolean arg1_m75396dee64ef4c88) {
      super.setTame(arg0_m75396dee64ef4c88, arg1_m75396dee64ef4c88);
      this.reassessTameGoals();
   }

   void setRelaxStateOne(boolean arg0_m9635c51f263fea9c) {
      this.entityData.set(RELAX_STATE_ONE, arg0_m9635c51f263fea9c);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.3F).add(Attributes.ATTACK_DAMAGE, 3.0);
   }

   static class CatAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
      private final Cat cat;

      @Override
      public boolean canUse() {
         return !this.cat.isTame() && super.canUse();
      }

      public CatAvoidEntityGoal(
         Cat arg0_m30926332e551fc65,
         Class<T> arg1_m30926332e551fc65,
         float arg2_m30926332e551fc65,
         double arg3_m30926332e551fc65,
         double arg4_m30926332e551fc65
      ) {
         super(
            arg0_m30926332e551fc65,
            arg1_m30926332e551fc65,
            arg2_m30926332e551fc65,
            arg3_m30926332e551fc65,
            arg4_m30926332e551fc65,
            EntitySelector.NO_CREATIVE_OR_SPECTATOR::test
         );
         this.cat = arg0_m30926332e551fc65;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.cat.isTame() && super.canContinueToUse();
      }
   }

   static class CatRelaxOnOwnerGoal extends Goal {
      private final Cat cat;
      @Nullable
      private Player ownerPlayer;
      @Nullable
      private BlockPos goalPos;
      private int onBedTicks;

      @Override
      public boolean canUse() {
         if (!this.cat.isTame()) {
            return false;
         }

         if (this.cat.isOrderedToSit()) {
            return false;
         }

         LivingEntity local1_3_m36abcffc5df4eeb1 = this.cat.getOwner();
         if (local1_3_m36abcffc5df4eeb1 instanceof Player) {
            this.ownerPlayer = (Player)local1_3_m36abcffc5df4eeb1;
            if (!local1_3_m36abcffc5df4eeb1.isSleeping()) {
               return false;
            }

            if (this.cat.distanceToSqr(this.ownerPlayer) > 100.0) {
               return false;
            }

            BlockPos local2_6_m36abcffc5df4eeb1 = this.ownerPlayer.blockPosition();
            BlockState local3_7_m36abcffc5df4eeb1 = this.cat.level().getBlockState(local2_6_m36abcffc5df4eeb1);
            if (local3_7_m36abcffc5df4eeb1.is(BlockTags.BEDS)) {
               this.goalPos = local3_7_m36abcffc5df4eeb1.getOptionalValue(BedBlock.FACING)
                  .map(arg1_md3a1da316b86d613 -> local2_6_m36abcffc5df4eeb1.relative(arg1_md3a1da316b86d613.getOpposite()))
                  .orElseGet(() -> new BlockPos(local2_6_m36abcffc5df4eeb1));
               return !this.spaceIsOccupied();
            }
         }

         return false;
      }

      private boolean spaceIsOccupied() {
         for (Cat local2_2_mcc035e07865aa40d : this.cat.level().getEntitiesOfClass(Cat.class, new AABB(this.goalPos).inflate(2.0))) {
            if (local2_2_mcc035e07865aa40d != this.cat && (local2_2_mcc035e07865aa40d.isLying() || local2_2_mcc035e07865aa40d.isRelaxStateOne())) {
               return true;
            }
         }

         return false;
      }

      @Override
      public void stop() {
         this.cat.setLying(false);
         float local1_1_mf6a727c1556f3301 = this.cat.level().getTimeOfDay(1.0F);
         if (this.ownerPlayer.getSleepTimer() >= 100
            && local1_1_mf6a727c1556f3301 > 0.77
            && local1_1_mf6a727c1556f3301 < 0.8
            && this.cat.level().getRandom().nextFloat() < 0.7) {
            this.giveMorningGift();
         }

         this.onBedTicks = 0;
         this.cat.setRelaxStateOne(false);
         this.cat.getNavigation().stop();
      }

      private void giveMorningGift() {
         RandomSource local1_1_mc7e297e9e58d5e18 = this.cat.getRandom();
         BlockPos.MutableBlockPos local2_2_mc7e297e9e58d5e18 = new BlockPos.MutableBlockPos();
         local2_2_mc7e297e9e58d5e18.set(this.cat.isLeashed() ? this.cat.getLeashHolder().blockPosition() : this.cat.blockPosition());
         this.cat
            .randomTeleport(
               local2_2_mc7e297e9e58d5e18.getX() + local1_1_mc7e297e9e58d5e18.nextInt(11) - 5,
               local2_2_mc7e297e9e58d5e18.getY() + local1_1_mc7e297e9e58d5e18.nextInt(5) - 2,
               local2_2_mc7e297e9e58d5e18.getZ() + local1_1_mc7e297e9e58d5e18.nextInt(11) - 5,
               false
            );
         local2_2_mc7e297e9e58d5e18.set(this.cat.blockPosition());
         this.cat
            .dropFromGiftLootTable(
               getServerLevel(this.cat),
               BuiltInLootTables.CAT_MORNING_GIFT,
               (arg1_mf799d6d804d77421, arg2_mf799d6d804d77421) -> arg1_mf799d6d804d77421.addFreshEntity(
                  new ItemEntity(
                     arg1_mf799d6d804d77421,
                     (double)local2_2_mc7e297e9e58d5e18.getX() - Mth.sin(this.cat.yBodyRot * (float) (Math.PI / 180.0)),
                     local2_2_mc7e297e9e58d5e18.getY(),
                     (double)local2_2_mc7e297e9e58d5e18.getZ() + Mth.cos(this.cat.yBodyRot * (float) (Math.PI / 180.0)),
                     arg2_mf799d6d804d77421
                  )
               )
            );
      }

      @Override
      public void start() {
         if (this.goalPos != null) {
            this.cat.setInSittingPose(false);
            this.cat.getNavigation().moveTo(this.goalPos.getX(), this.goalPos.getY(), this.goalPos.getZ(), 1.1F);
         }
      }

      @Override
      public void tick() {
         if (this.ownerPlayer != null && this.goalPos != null) {
            this.cat.setInSittingPose(false);
            this.cat.getNavigation().moveTo(this.goalPos.getX(), this.goalPos.getY(), this.goalPos.getZ(), 1.1F);
            if (this.cat.distanceToSqr(this.ownerPlayer) < 2.5) {
               this.onBedTicks++;
               if (this.onBedTicks > this.adjustedTickDelay(16)) {
                  this.cat.setLying(true);
                  this.cat.setRelaxStateOne(false);
               } else {
                  this.cat.lookAt(this.ownerPlayer, 45.0F, 45.0F);
                  this.cat.setRelaxStateOne(true);
               }
            } else {
               this.cat.setLying(false);
            }
         }
      }

      @Override
      public boolean canContinueToUse() {
         return this.cat.isTame()
            && !this.cat.isOrderedToSit()
            && this.ownerPlayer != null
            && this.ownerPlayer.isSleeping()
            && this.goalPos != null
            && !this.spaceIsOccupied();
      }

      public CatRelaxOnOwnerGoal(Cat arg0_medb57daaee01b5eb) {
         this.cat = arg0_medb57daaee01b5eb;
      }
   }

   static class CatTemptGoal extends TemptGoal {
      @Nullable
      private Player selectedPlayer;
      private final Cat cat;

      @Override
      protected boolean canScare() {
         return this.selectedPlayer != null && this.selectedPlayer.equals(this.player) ? false : super.canScare();
      }

      public CatTemptGoal(
         Cat arg0_mf99177939995d8c7, double arg1_mf99177939995d8c7, Predicate<ItemStack> arg2_mf99177939995d8c7, boolean arg3_mf99177939995d8c7
      ) {
         super(arg0_mf99177939995d8c7, arg1_mf99177939995d8c7, arg2_mf99177939995d8c7, arg3_mf99177939995d8c7);
         this.cat = arg0_mf99177939995d8c7;
      }

      @Override
      public boolean canUse() {
         return super.canUse() && !this.cat.isTame();
      }

      @Override
      public void tick() {
         super.tick();
         if (this.selectedPlayer == null && this.mob.getRandom().nextInt(this.adjustedTickDelay(600)) == 0) {
            this.selectedPlayer = this.player;
         } else if (this.mob.getRandom().nextInt(this.adjustedTickDelay(500)) == 0) {
            this.selectedPlayer = null;
         }
      }
   }
}

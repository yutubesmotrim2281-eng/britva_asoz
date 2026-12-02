package net.minecraft.world.entity.animal;

import java.util.EnumSet;
import java.util.List;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

public class Panda extends Animal {
   private static final EntityDataAccessor<Integer> UNHAPPY_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SNEEZE_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> EAT_COUNTER = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Byte> MAIN_GENE_ID = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Byte> HIDDEN_GENE_ID = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(Panda.class, EntityDataSerializers.BYTE);
   static final TargetingConditions BREED_TARGETING = TargetingConditions.forNonCombat().range(8.0);
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.PANDA
      .getDimensions()
      .scale(0.5F)
      .withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0F, 0.40625F, 0.0F));
   private static final int FLAG_SNEEZE = 2;
   private static final int FLAG_ROLL = 4;
   private static final int FLAG_SIT = 8;
   private static final int FLAG_ON_BACK = 16;
   private static final int EAT_TICK_INTERVAL = 5;
   public static final int TOTAL_ROLL_STEPS = 32;
   private static final int TOTAL_UNHAPPY_TIME = 32;
   boolean gotBamboo;
   boolean didBite;
   public int rollCounter;
   private Vec3 rollDelta;
   private float sitAmount;
   private float sitAmountO;
   private float onBackAmount;
   private float onBackAmountO;
   private float rollAmount;
   private float rollAmountO;
   Panda.PandaLookAtPlayerGoal lookAtPlayerGoal;

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m36d0f397eef5da46,
      DifficultyInstance arg1_m36d0f397eef5da46,
      EntitySpawnReason arg2_m36d0f397eef5da46,
      @Nullable SpawnGroupData arg3_m36d0f397eef5da46
   ) {
      RandomSource local5_1_m36d0f397eef5da46 = arg0_m36d0f397eef5da46.getRandom();
      this.setMainGene(Panda.Gene.getRandom(local5_1_m36d0f397eef5da46));
      this.setHiddenGene(Panda.Gene.getRandom(local5_1_m36d0f397eef5da46));
      this.setAttributes();
      if (arg3_m36d0f397eef5da46 == null) {
         arg3_m36d0f397eef5da46 = new AgeableMob.AgeableMobGroupData(0.2F);
      }

      return super.finalizeSpawn(arg0_m36d0f397eef5da46, arg1_m36d0f397eef5da46, arg2_m36d0f397eef5da46, arg3_m36d0f397eef5da46);
   }

   @Override
   public boolean isFood(ItemStack arg0_me7a030e6c6dfa25b) {
      return arg0_me7a030e6c6dfa25b.is(ItemTags.PANDA_FOOD);
   }

   private void updateOnBackAnimation() {
      this.onBackAmountO = this.onBackAmount;
      if (this.isOnBack()) {
         this.onBackAmount = Math.min(1.0F, this.onBackAmount + 0.15F);
      } else {
         this.onBackAmount = Math.max(0.0F, this.onBackAmount - 0.19F);
      }
   }

   private void handleEating() {
      if (!this.isEating() && this.isSitting() && !this.isScared() && !this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && this.random.nextInt(80) == 1) {
         this.eat(true);
      } else if (this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || !this.isSitting()) {
         this.eat(false);
      }

      if (this.isEating()) {
         this.addEatingParticles();
         if (!this.level().isClientSide && this.getEatCounter() > 80 && this.random.nextInt(20) == 1) {
            if (this.getEatCounter() > 100 && this.getItemBySlot(EquipmentSlot.MAINHAND).is(ItemTags.PANDA_EATS_FROM_GROUND)) {
               if (!this.level().isClientSide) {
                  this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                  this.gameEvent(GameEvent.EAT);
               }

               this.sit(false);
            }

            this.eat(false);
            return;
         }

         this.setEatCounter(this.getEatCounter() + 1);
      }
   }

   public void setGeneFromParents(Panda arg0_m0a8247e5108d7ad3, @Nullable Panda arg1_m0a8247e5108d7ad3) {
      if (arg1_m0a8247e5108d7ad3 == null) {
         if (this.random.nextBoolean()) {
            this.setMainGene(arg0_m0a8247e5108d7ad3.getOneOfGenesRandomly());
            this.setHiddenGene(Panda.Gene.getRandom(this.random));
         } else {
            this.setMainGene(Panda.Gene.getRandom(this.random));
            this.setHiddenGene(arg0_m0a8247e5108d7ad3.getOneOfGenesRandomly());
         }
      } else if (this.random.nextBoolean()) {
         this.setMainGene(arg0_m0a8247e5108d7ad3.getOneOfGenesRandomly());
         this.setHiddenGene(arg1_m0a8247e5108d7ad3.getOneOfGenesRandomly());
      } else {
         this.setMainGene(arg1_m0a8247e5108d7ad3.getOneOfGenesRandomly());
         this.setHiddenGene(arg0_m0a8247e5108d7ad3.getOneOfGenesRandomly());
      }

      if (this.random.nextInt(32) == 0) {
         this.setMainGene(Panda.Gene.getRandom(this.random));
      }

      if (this.random.nextInt(32) == 0) {
         this.setHiddenGene(Panda.Gene.getRandom(this.random));
      }
   }

   public void setUnhappyCounter(int arg0_mab1d5ce939d86de6) {
      this.entityData.set(UNHAPPY_COUNTER, arg0_mab1d5ce939d86de6);
   }

   public boolean isPlayful() {
      return this.getVariant() == Panda.Gene.PLAYFUL;
   }

   public float getSitAmount(float arg0_mba500a86ef7d6b69) {
      return Mth.lerp(arg0_mba500a86ef7d6b69, this.sitAmountO, this.sitAmount);
   }

   private Panda.Gene getOneOfGenesRandomly() {
      return this.random.nextBoolean() ? this.getMainGene() : this.getHiddenGene();
   }

   public boolean isOnBack() {
      return this.getFlag(16);
   }

   private void afterSneeze() {
      Vec3 local1_1_m083d31e8394e470a = this.getDeltaMovement();
      Level local2_2_m083d31e8394e470a = this.level();
      local2_2_m083d31e8394e470a.addParticle(
         ParticleTypes.SNEEZE,
         this.getX() - (this.getBbWidth() + 1.0F) * 0.5 * Mth.sin(this.yBodyRot * (float) (Math.PI / 180.0)),
         this.getEyeY() - 0.1F,
         this.getZ() + (this.getBbWidth() + 1.0F) * 0.5 * Mth.cos(this.yBodyRot * (float) (Math.PI / 180.0)),
         local1_1_m083d31e8394e470a.x,
         0.0,
         local1_1_m083d31e8394e470a.z
      );
      this.playSound(SoundEvents.PANDA_SNEEZE, 1.0F, 1.0F);

      for (Panda local4_4_m083d31e8394e470a : local2_2_m083d31e8394e470a.getEntitiesOfClass(Panda.class, this.getBoundingBox().inflate(10.0))) {
         if (!local4_4_m083d31e8394e470a.isBaby()
            && local4_4_m083d31e8394e470a.onGround()
            && !local4_4_m083d31e8394e470a.isInWater()
            && local4_4_m083d31e8394e470a.canPerformAction()) {
            local4_4_m083d31e8394e470a.jumpFromGround();
         }
      }

      if (this.level() instanceof ServerLevel local3_7_m083d31e8394e470a && local3_7_m083d31e8394e470a.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
         this.dropFromGiftLootTable(local3_7_m083d31e8394e470a, BuiltInLootTables.PANDA_SNEEZE, this::spawnAtLocation);
      }
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   public Panda.Gene getHiddenGene() {
      return Panda.Gene.byId(this.entityData.get(HIDDEN_GENE_ID));
   }

   private void addEatingParticles() {
      if (this.getEatCounter() % 5 == 0) {
         this.playSound(SoundEvents.PANDA_EAT, 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);

         for (int local1_1_m346036e5c2a71e96 = 0; local1_1_m346036e5c2a71e96 < 6; local1_1_m346036e5c2a71e96++) {
            Vec3 local2_2_m346036e5c2a71e96 = new Vec3((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, (this.random.nextFloat() - 0.5) * 0.1);
            local2_2_m346036e5c2a71e96 = local2_2_m346036e5c2a71e96.xRot(-this.getXRot() * (float) (Math.PI / 180.0));
            local2_2_m346036e5c2a71e96 = local2_2_m346036e5c2a71e96.yRot(-this.getYRot() * (float) (Math.PI / 180.0));
            double local3_3_m346036e5c2a71e96 = -this.random.nextFloat() * 0.6 - 0.3;
            Vec3 local5_4_m346036e5c2a71e96 = new Vec3(
               (this.random.nextFloat() - 0.5) * 0.8, local3_3_m346036e5c2a71e96, 1.0 + (this.random.nextFloat() - 0.5) * 0.4
            );
            local5_4_m346036e5c2a71e96 = local5_4_m346036e5c2a71e96.yRot(-this.yBodyRot * (float) (Math.PI / 180.0));
            local5_4_m346036e5c2a71e96 = local5_4_m346036e5c2a71e96.add(this.getX(), this.getEyeY() + 1.0, this.getZ());
            this.level()
               .addParticle(
                  new ItemParticleOption(ParticleTypes.ITEM, this.getItemBySlot(EquipmentSlot.MAINHAND)),
                  local5_4_m346036e5c2a71e96.x,
                  local5_4_m346036e5c2a71e96.y,
                  local5_4_m346036e5c2a71e96.z,
                  local2_2_m346036e5c2a71e96.x,
                  local2_2_m346036e5c2a71e96.y + 0.05,
                  local2_2_m346036e5c2a71e96.z
               );
         }
      }
   }

   @Override
   public boolean isAggressive() {
      return this.getVariant() == Panda.Gene.AGGRESSIVE;
   }

   @Override
   public void playAttackSound() {
      this.playSound(SoundEvents.PANDA_BITE, 1.0F, 1.0F);
   }

   @Override
   protected void pickUpItem(ServerLevel arg0_me5dbc277c6f4c1c1, ItemEntity arg1_me5dbc277c6f4c1c1) {
      if (this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && canPickUpAndEat(arg1_me5dbc277c6f4c1c1)) {
         this.onItemPickup(arg1_me5dbc277c6f4c1c1);
         ItemStack local3_1_me5dbc277c6f4c1c1 = arg1_me5dbc277c6f4c1c1.getItem();
         this.setItemSlot(EquipmentSlot.MAINHAND, local3_1_me5dbc277c6f4c1c1);
         this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
         this.take(arg1_me5dbc277c6f4c1c1, local3_1_me5dbc277c6f4c1c1.getCount());
         arg1_me5dbc277c6f4c1c1.discard();
      }
   }

   private void handleRoll() {
      this.rollCounter++;
      if (this.rollCounter > 32) {
         this.roll(false);
      } else if (!this.level().isClientSide) {
         Vec3 local1_2_m89ed46e5beaa11c3 = this.getDeltaMovement();
         if (this.rollCounter == 1) {
            float local2_3_m89ed46e5beaa11c3 = this.getYRot() * (float) (Math.PI / 180.0);
            float local3_6_m89ed46e5beaa11c3 = this.isBaby() ? 0.1F : 0.2F;
            this.rollDelta = new Vec3(
               local1_2_m89ed46e5beaa11c3.x + -Mth.sin(local2_3_m89ed46e5beaa11c3) * local3_6_m89ed46e5beaa11c3,
               0.0,
               local1_2_m89ed46e5beaa11c3.z + Mth.cos(local2_3_m89ed46e5beaa11c3) * local3_6_m89ed46e5beaa11c3
            );
            this.setDeltaMovement(this.rollDelta.add(0.0, 0.27, 0.0));
         } else if (this.rollCounter != 7.0F && this.rollCounter != 15.0F && this.rollCounter != 23.0F) {
            this.setDeltaMovement(this.rollDelta.x, local1_2_m89ed46e5beaa11c3.y, this.rollDelta.z);
         } else {
            this.setDeltaMovement(0.0, this.onGround() ? 0.27 : local1_2_m89ed46e5beaa11c3.y, 0.0);
         }
      }
   }

   public void setHiddenGene(Panda.Gene arg0_m8afbee4146a59351) {
      if (arg0_m8afbee4146a59351.getId() > 6) {
         arg0_m8afbee4146a59351 = Panda.Gene.getRandom(this.random);
      }

      this.entityData.set(HIDDEN_GENE_ID, (byte)arg0_m8afbee4146a59351.getId());
   }

   public boolean isEating() {
      return this.entityData.get(EAT_COUNTER) > 0;
   }

   public int getUnhappyCounter() {
      return this.entityData.get(UNHAPPY_COUNTER);
   }

   public boolean isSneezing() {
      return this.getFlag(2);
   }

   public boolean canPerformAction() {
      return !this.isOnBack() && !this.isScared() && !this.isEating() && !this.isRolling() && !this.isSitting();
   }

   public boolean isLazy() {
      return this.getVariant() == Panda.Gene.LAZY;
   }

   public boolean isRolling() {
      return this.getFlag(4);
   }

   public float getLieOnBackAmount(float arg0_m023792507e99e82d) {
      return Mth.lerp(arg0_m023792507e99e82d, this.onBackAmountO, this.onBackAmount);
   }

   public void eat(boolean arg0_m2889b7e3fbd8768c) {
      this.entityData.set(EAT_COUNTER, arg0_m2889b7e3fbd8768c ? 1 : 0);
   }

   public void roll(boolean arg0_m5d39c08c5fafc5b2) {
      this.setFlag(4, arg0_m5d39c08c5fafc5b2);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m010b85bd48d14a91) {
      super.defineSynchedData(arg0_m010b85bd48d14a91);
      arg0_m010b85bd48d14a91.define(UNHAPPY_COUNTER, 0);
      arg0_m010b85bd48d14a91.define(SNEEZE_COUNTER, 0);
      arg0_m010b85bd48d14a91.define(MAIN_GENE_ID, (byte)0);
      arg0_m010b85bd48d14a91.define(HIDDEN_GENE_ID, (byte)0);
      arg0_m010b85bd48d14a91.define(DATA_ID_FLAGS, (byte)0);
      arg0_m010b85bd48d14a91.define(EAT_COUNTER, 0);
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      if (this.isAggressive()) {
         return SoundEvents.PANDA_AGGRESSIVE_AMBIENT;
      } else {
         return this.isWorried() ? SoundEvents.PANDA_WORRIED_AMBIENT : SoundEvents.PANDA_AMBIENT;
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.15F).add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m6d42c321fcf0d251) {
      super.addAdditionalSaveData(arg0_m6d42c321fcf0d251);
      arg0_m6d42c321fcf0d251.putString("MainGene", this.getMainGene().getSerializedName());
      arg0_m6d42c321fcf0d251.putString("HiddenGene", this.getHiddenGene().getSerializedName());
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m160cd77fed18f8b0) {
      return SoundEvents.PANDA_HURT;
   }

   public int getSneezeCounter() {
      return this.entityData.get(SNEEZE_COUNTER);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isWorried()) {
         if (this.level().isThundering() && !this.isInWater()) {
            this.sit(true);
            this.eat(false);
         } else if (!this.isEating()) {
            this.sit(false);
         }
      }

      LivingEntity local1_3_mee76f15d2446c7d7 = this.getTarget();
      if (local1_3_mee76f15d2446c7d7 == null) {
         this.gotBamboo = false;
         this.didBite = false;
      }

      if (this.getUnhappyCounter() > 0) {
         if (local1_3_mee76f15d2446c7d7 != null) {
            this.lookAt(local1_3_mee76f15d2446c7d7, 90.0F, 90.0F);
         }

         if (this.getUnhappyCounter() == 29 || this.getUnhappyCounter() == 14) {
            this.playSound(SoundEvents.PANDA_CANT_BREED, 1.0F, 1.0F);
         }

         this.setUnhappyCounter(this.getUnhappyCounter() - 1);
      }

      if (this.isSneezing()) {
         this.setSneezeCounter(this.getSneezeCounter() + 1);
         if (this.getSneezeCounter() > 20) {
            this.sneeze(false);
            this.afterSneeze();
         } else if (this.getSneezeCounter() == 1) {
            this.playSound(SoundEvents.PANDA_PRE_SNEEZE, 1.0F, 1.0F);
         }
      }

      if (this.isRolling()) {
         this.handleRoll();
      } else {
         this.rollCounter = 0;
      }

      if (this.isSitting()) {
         this.setXRot(0.0F);
      }

      this.updateSitAmount();
      this.handleEating();
      this.updateOnBackAnimation();
      this.updateRollAmount();
   }

   public float getRollAmount(float arg0_m0347bc6d8c6fcaf6) {
      return Mth.lerp(arg0_m0347bc6d8c6fcaf6, this.rollAmountO, this.rollAmount);
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PANDA_DEATH;
   }

   private boolean getFlag(int arg0_m8060c80bd9c3cbe8) {
      return (this.entityData.get(DATA_ID_FLAGS) & arg0_m8060c80bd9c3cbe8) != 0;
   }

   private void updateRollAmount() {
      this.rollAmountO = this.rollAmount;
      if (this.isRolling()) {
         this.rollAmount = Math.min(1.0F, this.rollAmount + 0.15F);
      } else {
         this.rollAmount = Math.max(0.0F, this.rollAmount - 0.19F);
      }
   }

   private void updateSitAmount() {
      this.sitAmountO = this.sitAmount;
      if (this.isSitting()) {
         this.sitAmount = Math.min(1.0F, this.sitAmount + 0.15F);
      } else {
         this.sitAmount = Math.max(0.0F, this.sitAmount - 0.19F);
      }
   }

   public boolean isBrown() {
      return this.getVariant() == Panda.Gene.BROWN;
   }

   public Panda(EntityType<? extends Panda> arg0_m09d9455e79917769, Level arg1_m09d9455e79917769) {
      super(arg0_m09d9455e79917769, arg1_m09d9455e79917769);
      this.moveControl = new Panda.PandaMoveControl(this);
      if (!this.isBaby()) {
         this.setCanPickUpLoot(true);
      }
   }

   @Override
   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_m69922b8b339541de) {
      return arg0_m69922b8b339541de == EquipmentSlot.MAINHAND && this.canPickUpLoot();
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_mb3b6c25a2a0ecab4, AgeableMob arg1_mb3b6c25a2a0ecab4) {
      Panda local3_1_mb3b6c25a2a0ecab4 = EntityType.PANDA.create(arg0_mb3b6c25a2a0ecab4, EntitySpawnReason.BREEDING);
      if (local3_1_mb3b6c25a2a0ecab4 != null) {
         if (arg1_mb3b6c25a2a0ecab4 instanceof Panda local4_2_mb3b6c25a2a0ecab4) {
            local3_1_mb3b6c25a2a0ecab4.setGeneFromParents(this, local4_2_mb3b6c25a2a0ecab4);
         }

         local3_1_mb3b6c25a2a0ecab4.setAttributes();
      }

      return local3_1_mb3b6c25a2a0ecab4;
   }

   public void setOnBack(boolean arg0_m5c2ecc8a4d6e9406) {
      this.setFlag(16, arg0_m5c2ecc8a4d6e9406);
   }

   public boolean isWorried() {
      return this.getVariant() == Panda.Gene.WORRIED;
   }

   public void sit(boolean arg0_m828a97d735ae8f57) {
      this.setFlag(8, arg0_m828a97d735ae8f57);
   }

   private int getEatCounter() {
      return this.entityData.get(EAT_COUNTER);
   }

   public void sneeze(boolean arg0_mc5ee7bea442945c3) {
      this.setFlag(2, arg0_mc5ee7bea442945c3);
      if (!arg0_mc5ee7bea442945c3) {
         this.setSneezeCounter(0);
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new Panda.PandaPanicGoal(this, 2.0));
      this.goalSelector.addGoal(2, new Panda.PandaBreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new Panda.PandaAttackGoal(this, 1.2F, true));
      this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, arg0_m60bddb014b6f7adf -> arg0_m60bddb014b6f7adf.is(ItemTags.PANDA_FOOD), false));
      this.goalSelector.addGoal(6, new Panda.PandaAvoidGoal<>(this, Player.class, 8.0F, 2.0, 2.0));
      this.goalSelector.addGoal(6, new Panda.PandaAvoidGoal<>(this, Monster.class, 4.0F, 2.0, 2.0));
      this.goalSelector.addGoal(7, new Panda.PandaSitGoal());
      this.goalSelector.addGoal(8, new Panda.PandaLieOnBackGoal(this));
      this.goalSelector.addGoal(8, new Panda.PandaSneezeGoal(this));
      this.lookAtPlayerGoal = new Panda.PandaLookAtPlayerGoal(this, Player.class, 6.0F);
      this.goalSelector.addGoal(9, this.lookAtPlayerGoal);
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(12, new Panda.PandaRollGoal(this));
      this.goalSelector.addGoal(13, new FollowParentGoal(this, 1.25));
      this.goalSelector.addGoal(14, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.targetSelector.addGoal(1, new Panda.PandaHurtByTargetGoal(this).setAlertOthers());
   }

   private void setEatCounter(int arg0_meb17de82e3649841) {
      this.entityData.set(EAT_COUNTER, arg0_meb17de82e3649841);
   }

   public boolean isSitting() {
      return this.getFlag(8);
   }

   public boolean isWeak() {
      return this.getVariant() == Panda.Gene.WEAK;
   }

   public Panda.Gene getVariant() {
      return Panda.Gene.getVariantFromGenes(this.getMainGene(), this.getHiddenGene());
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m353e732549f386ce, Entity arg1_m353e732549f386ce) {
      if (!this.isAggressive()) {
         this.didBite = true;
      }

      return super.doHurtTarget(arg0_m353e732549f386ce, arg1_m353e732549f386ce);
   }

   public boolean isScared() {
      return this.isWorried() && this.level().isThundering();
   }

   public void setSneezeCounter(int arg0_ma1685dba52f35bd8) {
      this.entityData.set(SNEEZE_COUNTER, arg0_ma1685dba52f35bd8);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_meb21a0ef7f488464, InteractionHand arg1_meb21a0ef7f488464) {
      ItemStack local3_1_meb21a0ef7f488464 = arg0_meb21a0ef7f488464.getItemInHand(arg1_meb21a0ef7f488464);
      if (this.isScared()) {
         return InteractionResult.PASS;
      }

      if (this.isOnBack()) {
         this.setOnBack(false);
         return InteractionResult.SUCCESS;
      }

      if (this.isFood(local3_1_meb21a0ef7f488464)) {
         if (this.getTarget() != null) {
            this.gotBamboo = true;
         }

         if (this.isBaby()) {
            this.usePlayerItem(arg0_meb21a0ef7f488464, arg1_meb21a0ef7f488464, local3_1_meb21a0ef7f488464);
            this.ageUp((int)(-this.getAge() / 20 * 0.1F), true);
         } else if (!this.level().isClientSide && this.getAge() == 0 && this.canFallInLove()) {
            this.usePlayerItem(arg0_meb21a0ef7f488464, arg1_meb21a0ef7f488464, local3_1_meb21a0ef7f488464);
            this.setInLove(arg0_meb21a0ef7f488464);
         } else {
            if (!(this.level() instanceof ServerLevel local4_7_meb21a0ef7f488464) || this.isSitting() || this.isInWater()) {
               return InteractionResult.PASS;
            }

            this.tryToSit();
            this.eat(true);
            ItemStack local5_10_meb21a0ef7f488464 = this.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!local5_10_meb21a0ef7f488464.isEmpty() && !arg0_meb21a0ef7f488464.hasInfiniteMaterials()) {
               this.spawnAtLocation(local4_7_meb21a0ef7f488464, local5_10_meb21a0ef7f488464);
            }

            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(local3_1_meb21a0ef7f488464.getItem(), 1));
            this.usePlayerItem(arg0_meb21a0ef7f488464, arg1_meb21a0ef7f488464, local3_1_meb21a0ef7f488464);
         }

         return InteractionResult.SUCCESS_SERVER;
      } else {
         return InteractionResult.PASS;
      }
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m5454165f16db72dd, DamageSource arg1_m5454165f16db72dd, float arg2_m5454165f16db72dd) {
      this.sit(false);
      return super.hurtServer(arg0_m5454165f16db72dd, arg1_m5454165f16db72dd, arg2_m5454165f16db72dd);
   }

   private void setFlag(int arg0_m35fea684fc7dfe89, boolean arg1_m35fea684fc7dfe89) {
      byte local3_1_m35fea684fc7dfe89 = this.entityData.get(DATA_ID_FLAGS);
      if (arg1_m35fea684fc7dfe89) {
         this.entityData.set(DATA_ID_FLAGS, (byte)(local3_1_m35fea684fc7dfe89 | arg0_m35fea684fc7dfe89));
      } else {
         this.entityData.set(DATA_ID_FLAGS, (byte)(local3_1_m35fea684fc7dfe89 & ~arg0_m35fea684fc7dfe89));
      }
   }

   public void setMainGene(Panda.Gene arg0_mf0ed19fd430699c3) {
      if (arg0_mf0ed19fd430699c3.getId() > 6) {
         arg0_mf0ed19fd430699c3 = Panda.Gene.getRandom(this.random);
      }

      this.entityData.set(MAIN_GENE_ID, (byte)arg0_mf0ed19fd430699c3.getId());
   }

   @Override
   protected void playStepSound(BlockPos arg0_m2ec5b4de19bb29a7, BlockState arg1_m2ec5b4de19bb29a7) {
      this.playSound(SoundEvents.PANDA_STEP, 0.15F, 1.0F);
   }

   private static boolean canPickUpAndEat(ItemEntity arg0_mab5638609042cd5a) {
      return arg0_mab5638609042cd5a.getItem().is(ItemTags.PANDA_EATS_FROM_GROUND)
         && arg0_mab5638609042cd5a.isAlive()
         && !arg0_mab5638609042cd5a.hasPickUpDelay();
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_mc57d0403f0cc7b0d) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_mc57d0403f0cc7b0d);
   }

   public Panda.Gene getMainGene() {
      return Panda.Gene.byId(this.entityData.get(MAIN_GENE_ID));
   }

   void tryToSit() {
      if (!this.isInWater()) {
         this.setZza(0.0F);
         this.getNavigation().stop();
         this.sit(true);
      }
   }

   public void setAttributes() {
      if (this.isWeak()) {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0);
      }

      if (this.isLazy()) {
         this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.07F);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m3b179e8868299613) {
      super.readAdditionalSaveData(arg0_m3b179e8868299613);
      this.setMainGene(Panda.Gene.byName(arg0_m3b179e8868299613.getString("MainGene")));
      this.setHiddenGene(Panda.Gene.byName(arg0_m3b179e8868299613.getString("HiddenGene")));
   }

   public enum Gene implements StringRepresentable {
      NORMAL(0, "normal", false),
      LAZY(1, "lazy", false),
      WORRIED(2, "worried", false),
      PLAYFUL(3, "playful", false),
      BROWN(4, "brown", true),
      WEAK(5, "weak", true),
      AGGRESSIVE(6, "aggressive", false);

      public static final StringRepresentable.EnumCodec<Panda.Gene> CODEC = StringRepresentable.fromEnum(Panda.Gene::values);
      private static final IntFunction<Panda.Gene> BY_ID = ByIdMap.continuous(Panda.Gene::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
      private static final int MAX_GENE = 6;
      private final int id;
      private final String name;
      private final boolean isRecessive;

      Gene(int arg2_m600e597ead0730c3, String arg3_m600e597ead0730c3, boolean arg4_m600e597ead0730c3) {
         this.id = arg2_m600e597ead0730c3;
         this.name = arg3_m600e597ead0730c3;
         this.isRecessive = arg4_m600e597ead0730c3;
      }

      public int getId() {
         return this.id;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      public boolean isRecessive() {
         return this.isRecessive;
      }

      static Panda.Gene getVariantFromGenes(Panda.Gene arg0_m6842b2753ddee0a8, Panda.Gene arg1_m6842b2753ddee0a8) {
         if (arg0_m6842b2753ddee0a8.isRecessive()) {
            return arg0_m6842b2753ddee0a8 == arg1_m6842b2753ddee0a8 ? arg0_m6842b2753ddee0a8 : NORMAL;
         } else {
            return arg0_m6842b2753ddee0a8;
         }
      }

      public static Panda.Gene byId(int arg0_m594ada97b0520868) {
         return BY_ID.apply(arg0_m594ada97b0520868);
      }

      public static Panda.Gene byName(String arg0_me939986b709885fb) {
         return CODEC.byName(arg0_me939986b709885fb, NORMAL);
      }

      public static Panda.Gene getRandom(RandomSource arg0_m8089c2fcd0ed73c6) {
         int local1_1_m8089c2fcd0ed73c6 = arg0_m8089c2fcd0ed73c6.nextInt(16);
         if (local1_1_m8089c2fcd0ed73c6 == 0) {
            return LAZY;
         } else if (local1_1_m8089c2fcd0ed73c6 == 1) {
            return WORRIED;
         } else if (local1_1_m8089c2fcd0ed73c6 == 2) {
            return PLAYFUL;
         } else if (local1_1_m8089c2fcd0ed73c6 == 4) {
            return AGGRESSIVE;
         } else if (local1_1_m8089c2fcd0ed73c6 < 9) {
            return WEAK;
         } else {
            return local1_1_m8089c2fcd0ed73c6 < 11 ? BROWN : NORMAL;
         }
      }
   }

   static class PandaAttackGoal extends MeleeAttackGoal {
      private final Panda panda;

      @Override
      public boolean canUse() {
         return this.panda.canPerformAction() && super.canUse();
      }

      public PandaAttackGoal(Panda arg0_mec3d247f6251204a, double arg1_mec3d247f6251204a, boolean arg2_mec3d247f6251204a) {
         super(arg0_mec3d247f6251204a, arg1_mec3d247f6251204a, arg2_mec3d247f6251204a);
         this.panda = arg0_mec3d247f6251204a;
      }
   }

   static class PandaAvoidGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
      private final Panda panda;

      public PandaAvoidGoal(
         Panda arg0_m76f1ca9557e46f09,
         Class<T> arg1_m76f1ca9557e46f09,
         float arg2_m76f1ca9557e46f09,
         double arg3_m76f1ca9557e46f09,
         double arg4_m76f1ca9557e46f09
      ) {
         super(
            arg0_m76f1ca9557e46f09,
            arg1_m76f1ca9557e46f09,
            arg2_m76f1ca9557e46f09,
            arg3_m76f1ca9557e46f09,
            arg4_m76f1ca9557e46f09,
            EntitySelector.NO_SPECTATORS::test
         );
         this.panda = arg0_m76f1ca9557e46f09;
      }

      @Override
      public boolean canUse() {
         return this.panda.isWorried() && this.panda.canPerformAction() && super.canUse();
      }
   }

   static class PandaBreedGoal extends BreedGoal {
      private final Panda panda;
      private int unhappyCooldown;

      @Override
      public boolean canUse() {
         if (!super.canUse() || this.panda.getUnhappyCounter() != 0) {
            return false;
         }

         if (!this.canFindBamboo()) {
            if (this.unhappyCooldown <= this.panda.tickCount) {
               this.panda.setUnhappyCounter(32);
               this.unhappyCooldown = this.panda.tickCount + 600;
               if (this.panda.isEffectiveAi()) {
                  Player local1_3_m19e5eaaafc16c570 = this.level.getNearestPlayer(Panda.BREED_TARGETING, this.panda);
                  this.panda.lookAtPlayerGoal.setTarget(local1_3_m19e5eaaafc16c570);
               }
            }

            return false;
         } else {
            return true;
         }
      }

      public PandaBreedGoal(Panda arg0_m51b6198d7db61231, double arg1_m51b6198d7db61231) {
         super(arg0_m51b6198d7db61231, arg1_m51b6198d7db61231);
         this.panda = arg0_m51b6198d7db61231;
      }

      private boolean canFindBamboo() {
         BlockPos local1_1_mf6e97686e6e14a95 = this.panda.blockPosition();
         BlockPos.MutableBlockPos local2_2_mf6e97686e6e14a95 = new BlockPos.MutableBlockPos();

         for (int local3_3_mf6e97686e6e14a95 = 0; local3_3_mf6e97686e6e14a95 < 3; local3_3_mf6e97686e6e14a95++) {
            for (int local4_4_mf6e97686e6e14a95 = 0; local4_4_mf6e97686e6e14a95 < 8; local4_4_mf6e97686e6e14a95++) {
               for (int local5_5_mf6e97686e6e14a95 = 0;
                  local5_5_mf6e97686e6e14a95 <= local4_4_mf6e97686e6e14a95;
                  local5_5_mf6e97686e6e14a95 = local5_5_mf6e97686e6e14a95 > 0 ? -local5_5_mf6e97686e6e14a95 : 1 - local5_5_mf6e97686e6e14a95
               ) {
                  for (int local6_8_mf6e97686e6e14a95 = local5_5_mf6e97686e6e14a95 < local4_4_mf6e97686e6e14a95
                           && local5_5_mf6e97686e6e14a95 > -local4_4_mf6e97686e6e14a95
                        ? local4_4_mf6e97686e6e14a95
                        : 0;
                     local6_8_mf6e97686e6e14a95 <= local4_4_mf6e97686e6e14a95;
                     local6_8_mf6e97686e6e14a95 = local6_8_mf6e97686e6e14a95 > 0 ? -local6_8_mf6e97686e6e14a95 : 1 - local6_8_mf6e97686e6e14a95
                  ) {
                     local2_2_mf6e97686e6e14a95.setWithOffset(
                        local1_1_mf6e97686e6e14a95, local5_5_mf6e97686e6e14a95, local3_3_mf6e97686e6e14a95, local6_8_mf6e97686e6e14a95
                     );
                     if (this.level.getBlockState(local2_2_mf6e97686e6e14a95).is(Blocks.BAMBOO)) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   static class PandaHurtByTargetGoal extends HurtByTargetGoal {
      private final Panda panda;

      public PandaHurtByTargetGoal(Panda var1, Class<?>... var2) {
         super(var1, var2);
         this.panda = var1;
      }

      @Override
      public boolean canContinueToUse() {
         if (!this.panda.gotBamboo && !this.panda.didBite) {
            return super.canContinueToUse();
         }

         this.panda.setTarget(null);
         return false;
      }

      @Override
      protected void alertOther(Mob var1, LivingEntity var2) {
         if (var1 instanceof Panda && var1.isAggressive()) {
            var1.setTarget(var2);
         }
      }
   }

   static class PandaLieOnBackGoal extends Goal {
      private final Panda panda;
      private int cooldown;

      public PandaLieOnBackGoal(Panda var1) {
         this.panda = var1;
      }

      @Override
      public void start() {
         this.panda.setOnBack(true);
         this.cooldown = 0;
      }

      @Override
      public void stop() {
         this.panda.setOnBack(false);
         this.cooldown = this.panda.tickCount + 200;
      }

      @Override
      public boolean canContinueToUse() {
         return !this.panda.isInWater() && (this.panda.isLazy() || this.panda.random.nextInt(reducedTickDelay(600)) != 1)
            ? this.panda.random.nextInt(reducedTickDelay(2000)) != 1
            : false;
      }

      @Override
      public boolean canUse() {
         return this.cooldown < this.panda.tickCount
            && this.panda.isLazy()
            && this.panda.canPerformAction()
            && this.panda.random.nextInt(reducedTickDelay(400)) == 1;
      }
   }

   static class PandaLookAtPlayerGoal extends LookAtPlayerGoal {
      private final Panda panda;

      @Override
      public void tick() {
         if (this.lookAt != null) {
            super.tick();
         }
      }

      @Override
      public boolean canUse() {
         if (this.mob.getRandom().nextFloat() >= this.probability) {
            return false;
         }

         if (this.lookAt == null) {
            ServerLevel local1_2_mf5ef561215c3465e = getServerLevel(this.mob);
            if (this.lookAtType == Player.class) {
               this.lookAt = local1_2_mf5ef561215c3465e.getNearestPlayer(this.lookAtContext, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
            } else {
               this.lookAt = local1_2_mf5ef561215c3465e.getNearestEntity(
                  this.mob
                     .level()
                     .getEntitiesOfClass(
                        this.lookAtType, this.mob.getBoundingBox().inflate(this.lookDistance, 3.0, this.lookDistance), arg0_mbc5e11c1de50c863 -> true
                     ),
                  this.lookAtContext,
                  this.mob,
                  this.mob.getX(),
                  this.mob.getEyeY(),
                  this.mob.getZ()
               );
            }
         }

         return this.panda.canPerformAction() && this.lookAt != null;
      }

      @Override
      public boolean canContinueToUse() {
         return this.lookAt != null && super.canContinueToUse();
      }

      public void setTarget(LivingEntity arg0_m48c99fbeb2d8fc86) {
         this.lookAt = arg0_m48c99fbeb2d8fc86;
      }

      public PandaLookAtPlayerGoal(Panda arg0_md48949ed8bd08e35, Class<? extends LivingEntity> arg1_md48949ed8bd08e35, float arg2_md48949ed8bd08e35) {
         super(arg0_md48949ed8bd08e35, arg1_md48949ed8bd08e35, arg2_md48949ed8bd08e35);
         this.panda = arg0_md48949ed8bd08e35;
      }
   }

   static class PandaMoveControl extends MoveControl {
      private final Panda panda;

      @Override
      public void tick() {
         if (this.panda.canPerformAction()) {
            super.tick();
         }
      }

      public PandaMoveControl(Panda var1) {
         super(var1);
         this.panda = var1;
      }
   }

   static class PandaPanicGoal extends PanicGoal {
      private final Panda panda;

      public PandaPanicGoal(Panda arg0_m11e540a07f1faca4, double arg1_m11e540a07f1faca4) {
         super(arg0_m11e540a07f1faca4, arg1_m11e540a07f1faca4, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES);
         this.panda = arg0_m11e540a07f1faca4;
      }

      @Override
      public boolean canContinueToUse() {
         if (this.panda.isSitting()) {
            this.panda.getNavigation().stop();
            return false;
         } else {
            return super.canContinueToUse();
         }
      }
   }

   static class PandaRollGoal extends Goal {
      private final Panda panda;

      @Override
      public void start() {
         this.panda.roll(true);
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public boolean isInterruptable() {
         return false;
      }

      @Override
      public boolean canUse() {
         if ((this.panda.isBaby() || this.panda.isPlayful()) && this.panda.onGround()) {
            if (!this.panda.canPerformAction()) {
               return false;
            } else {
               float local1_3_mf32559c1dfe1cc71 = this.panda.getYRot() * (float) (Math.PI / 180.0);
               float local2_4_mf32559c1dfe1cc71 = -Mth.sin(local1_3_mf32559c1dfe1cc71);
               float local3_5_mf32559c1dfe1cc71 = Mth.cos(local1_3_mf32559c1dfe1cc71);
               int local4_8_mf32559c1dfe1cc71 = Math.abs(local2_4_mf32559c1dfe1cc71) > 0.5 ? Mth.sign(local2_4_mf32559c1dfe1cc71) : 0;
               int local5_11_mf32559c1dfe1cc71 = Math.abs(local3_5_mf32559c1dfe1cc71) > 0.5 ? Mth.sign(local3_5_mf32559c1dfe1cc71) : 0;
               if (this.panda.level().getBlockState(this.panda.blockPosition().offset(local4_8_mf32559c1dfe1cc71, -1, local5_11_mf32559c1dfe1cc71)).isAir()) {
                  return true;
               } else {
                  return this.panda.isPlayful() && this.panda.random.nextInt(reducedTickDelay(60)) == 1
                     ? true
                     : this.panda.random.nextInt(reducedTickDelay(500)) == 1;
               }
            }
         } else {
            return false;
         }
      }

      public PandaRollGoal(Panda arg0_m84c79fed379f79ce) {
         this.panda = arg0_m84c79fed379f79ce;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
      }
   }

   class PandaSitGoal extends Goal {
      private int cooldown;

      @Override
      public boolean canUse() {
         if (this.cooldown <= Panda.this.tickCount
            && !Panda.this.isBaby()
            && !Panda.this.isInWater()
            && Panda.this.canPerformAction()
            && Panda.this.getUnhappyCounter() <= 0) {
            return !Panda.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()
               ? true
               : !Panda.this.level().getEntitiesOfClass(ItemEntity.class, Panda.this.getBoundingBox().inflate(6.0, 6.0, 6.0), Panda::canPickUpAndEat).isEmpty();
         } else {
            return false;
         }
      }

      @Override
      public void stop() {
         ItemStack local1_1_m68c51131c7dd4fcb = Panda.this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (!local1_1_m68c51131c7dd4fcb.isEmpty()) {
            Panda.this.spawnAtLocation(getServerLevel(Panda.this.level()), local1_1_m68c51131c7dd4fcb);
            Panda.this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            int local2_4_m68c51131c7dd4fcb = Panda.this.isLazy() ? Panda.this.random.nextInt(50) + 10 : Panda.this.random.nextInt(150) + 10;
            this.cooldown = Panda.this.tickCount + local2_4_m68c51131c7dd4fcb * 20;
         }

         Panda.this.sit(false);
      }

      @Override
      public void tick() {
         if (!Panda.this.isSitting() && !Panda.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            Panda.this.tryToSit();
         }
      }

      @Override
      public boolean canContinueToUse() {
         return !Panda.this.isInWater() && (Panda.this.isLazy() || Panda.this.random.nextInt(reducedTickDelay(600)) != 1)
            ? Panda.this.random.nextInt(reducedTickDelay(2000)) != 1
            : false;
      }

      public PandaSitGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public void start() {
         if (Panda.this.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            List<ItemEntity> local1_1_mb400b56aaf3ac6f7 = Panda.this.level()
               .getEntitiesOfClass(ItemEntity.class, Panda.this.getBoundingBox().inflate(8.0, 8.0, 8.0), Panda::canPickUpAndEat);
            if (!local1_1_mb400b56aaf3ac6f7.isEmpty()) {
               Panda.this.getNavigation().moveTo(local1_1_mb400b56aaf3ac6f7.getFirst(), 1.2F);
            }
         } else {
            Panda.this.tryToSit();
         }

         this.cooldown = 0;
      }
   }

   static class PandaSneezeGoal extends Goal {
      private final Panda panda;

      @Override
      public void start() {
         this.panda.sneeze(true);
      }

      public PandaSneezeGoal(Panda var1) {
         this.panda = var1;
      }

      @Override
      public boolean canContinueToUse() {
         return false;
      }

      @Override
      public boolean canUse() {
         if (this.panda.isBaby() && this.panda.canPerformAction()) {
            return this.panda.isWeak() && this.panda.random.nextInt(reducedTickDelay(500)) == 1 ? true : this.panda.random.nextInt(reducedTickDelay(6000)) == 1;
         } else {
            return false;
         }
      }
   }
}

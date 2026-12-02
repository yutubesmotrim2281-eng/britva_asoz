package net.minecraft.world.entity.animal.horse;

import java.util.UUID;
import java.util.function.DoubleSupplier;
import java.util.function.IntUnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStandGoal;
import net.minecraft.world.entity.ai.goal.RunAroundLikeCrazyGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.ContainerSingleItem;

public abstract class AbstractHorse extends Animal implements Saddleable, PlayerRideableJumping, HasCustomInventoryScreen, OwnableEntity, ContainerListener {
   public static final int EQUIPMENT_SLOT_OFFSET = 400;
   public static final int CHEST_SLOT_OFFSET = 499;
   public static final int INVENTORY_SLOT_OFFSET = 500;
   public static final double BREEDING_CROSS_FACTOR = 0.15;
   private static final float MIN_MOVEMENT_SPEED = (float)generateSpeed(() -> 0.0);
   private static final float MAX_MOVEMENT_SPEED = (float)generateSpeed(() -> 1.0);
   private static final float MIN_JUMP_STRENGTH = (float)generateJumpStrength(() -> 0.0);
   private static final float MAX_JUMP_STRENGTH = (float)generateJumpStrength(() -> 1.0);
   private static final float MIN_HEALTH = generateMaxHealth(arg0_m738ad92d20bf331a -> 0);
   private static final float MAX_HEALTH = generateMaxHealth(arg0_m8dc1b82fd384fb24 -> arg0_m8dc1b82fd384fb24 - 1);
   private static final float BACKWARDS_MOVE_SPEED_FACTOR = 0.25F;
   private static final float SIDEWAYS_MOVE_SPEED_FACTOR = 0.5F;
   private static final TargetingConditions.Selector PARENT_HORSE_SELECTOR = (arg0_mb13c84ceba2aed81, arg1_mb13c84ceba2aed81) -> arg0_mb13c84ceba2aed81 instanceof AbstractHorse local2_1_mb13c84ceba2aed81
      && local2_1_mb13c84ceba2aed81.isBred();
   private static final TargetingConditions MOMMY_TARGETING = TargetingConditions.forNonCombat()
      .range(16.0)
      .ignoreLineOfSight()
      .selector(PARENT_HORSE_SELECTOR);
   private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(AbstractHorse.class, EntityDataSerializers.BYTE);
   private static final int FLAG_TAME = 2;
   private static final int FLAG_SADDLE = 4;
   private static final int FLAG_BRED = 8;
   private static final int FLAG_EATING = 16;
   private static final int FLAG_STANDING = 32;
   private static final int FLAG_OPEN_MOUTH = 64;
   public static final int INV_SLOT_SADDLE = 0;
   public static final int INV_BASE_COUNT = 1;
   public static final int INVENTORY_ROWS = 3;
   private int eatingCounter;
   private int mouthCounter;
   private int standCounter;
   public int tailCounter;
   public int sprintCounter;
   protected boolean isJumping;
   protected SimpleContainer inventory;
   protected int temper;
   protected float playerJumpPendingScale;
   protected boolean allowStandSliding;
   private float eatAnim;
   private float eatAnimO;
   private float standAnim;
   private float standAnimO;
   private float mouthAnim;
   private float mouthAnimO;
   protected boolean canGallop = true;
   protected int gallopSoundCounter;
   @Nullable
   private UUID owner;
   private final Container bodyArmorAccess = new ContainerSingleItem() {
      @Override
      public boolean stillValid(Player var1) {
         return var1.getVehicle() == AbstractHorse.this || var1.canInteractWithEntity(AbstractHorse.this, 4.0);
      }

      @Override
      public void setChanged() {
      }

      @Override
      public void setTheItem(ItemStack var1) {
         AbstractHorse.this.setBodyArmorItem(var1);
      }

      @Override
      public ItemStack getTheItem() {
         return AbstractHorse.this.getBodyArmorItem();
      }
   };

   public float getMouthAnim(float arg0_md9466130ad1d0dcb) {
      return Mth.lerp(arg0_md9466130ad1d0dcb, this.mouthAnimO, this.mouthAnim);
   }

   public int getMaxTemper() {
      return 100;
   }

   public final Container getBodyArmorAccess() {
      return this.bodyArmorAccess;
   }

   public int getAmbientStandInterval() {
      return this.getAmbientSoundInterval();
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m4592d6e522c063cf, InteractionHand arg1_m4592d6e522c063cf) {
      if (this.isVehicle() || this.isBaby()) {
         return super.mobInteract(arg0_m4592d6e522c063cf, arg1_m4592d6e522c063cf);
      }

      if (this.isTamed() && arg0_m4592d6e522c063cf.isSecondaryUseActive()) {
         this.openCustomInventoryScreen(arg0_m4592d6e522c063cf);
         return InteractionResult.SUCCESS;
      }

      ItemStack local3_4_m4592d6e522c063cf = arg0_m4592d6e522c063cf.getItemInHand(arg1_m4592d6e522c063cf);
      if (!local3_4_m4592d6e522c063cf.isEmpty()) {
         InteractionResult local4_5_m4592d6e522c063cf = local3_4_m4592d6e522c063cf.interactLivingEntity(arg0_m4592d6e522c063cf, this, arg1_m4592d6e522c063cf);
         if (local4_5_m4592d6e522c063cf.consumesAction()) {
            return local4_5_m4592d6e522c063cf;
         }

         if (this.isEquippableInSlot(local3_4_m4592d6e522c063cf, EquipmentSlot.BODY) && !this.isWearingBodyArmor()) {
            this.equipBodyArmor(arg0_m4592d6e522c063cf, local3_4_m4592d6e522c063cf);
            return InteractionResult.SUCCESS;
         }
      }

      this.doPlayerRide(arg0_m4592d6e522c063cf);
      return InteractionResult.SUCCESS;
   }

   protected void playJumpSound() {
      this.playSound(SoundEvents.HORSE_JUMP, 0.4F, 1.0F);
   }

   private boolean isWoodSoundType(SoundType arg0_m82dac73ef5f59312) {
      return arg0_m82dac73ef5f59312 == SoundType.WOOD
         || arg0_m82dac73ef5f59312 == SoundType.NETHER_WOOD
         || arg0_m82dac73ef5f59312 == SoundType.STEM
         || arg0_m82dac73ef5f59312 == SoundType.CHERRY_WOOD
         || arg0_m82dac73ef5f59312 == SoundType.BAMBOO_WOOD;
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 6;
   }

   protected void setOffspringAttributes(AgeableMob arg0_m675ebdd947e0edf6, AbstractHorse arg1_m675ebdd947e0edf6) {
      this.setOffspringAttribute(arg0_m675ebdd947e0edf6, arg1_m675ebdd947e0edf6, Attributes.MAX_HEALTH, MIN_HEALTH, MAX_HEALTH);
      this.setOffspringAttribute(arg0_m675ebdd947e0edf6, arg1_m675ebdd947e0edf6, Attributes.JUMP_STRENGTH, MIN_JUMP_STRENGTH, MAX_JUMP_STRENGTH);
      this.setOffspringAttribute(arg0_m675ebdd947e0edf6, arg1_m675ebdd947e0edf6, Attributes.MOVEMENT_SPEED, MIN_MOVEMENT_SPEED, MAX_MOVEMENT_SPEED);
   }

   @Override
   protected float getRiddenSpeed(Player arg0_me48997d78da4f3b0) {
      return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED);
   }

   protected void syncSaddleToClients() {
      if (!this.level().isClientSide) {
         this.setFlag(4, !this.inventory.getItem(0).isEmpty());
      }
   }

   @Nullable
   public SoundEvent getAmbientStandSound() {
      return this.getAmbientSound();
   }

   public static int getInventorySize(int arg0_m268461a85a1b8886) {
      return arg0_m268461a85a1b8886 * 3 + 1;
   }

   @Override
   public boolean handleLeashAtDistance(Entity arg0_md95284e9f11c2bf7, float arg1_md95284e9f11c2bf7) {
      if (arg1_md95284e9f11c2bf7 > 6.0F && this.isEating()) {
         this.setEating(false);
      }

      return true;
   }

   private void eating() {
      this.openMouth();
      if (!this.isSilent()) {
         SoundEvent local1_1_m904d99b17443de11 = this.getEatingSound();
         if (local1_1_m904d99b17443de11 != null) {
            this.level()
               .playSound(
                  null,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  local1_1_m904d99b17443de11,
                  this.getSoundSource(),
                  1.0F,
                  1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F
               );
         }
      }
   }

   protected boolean canParent() {
      return !this.isVehicle() && !this.isPassenger() && this.isTamed() && !this.isBaby() && this.getHealth() >= this.getMaxHealth() && this.isInLove();
   }

   @Override
   public boolean canJump() {
      return this.isSaddled();
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_macf46b6f3ff8cd3a, DamageSource arg1_macf46b6f3ff8cd3a, float arg2_macf46b6f3ff8cd3a) {
      boolean local4_1_macf46b6f3ff8cd3a = super.hurtServer(arg0_macf46b6f3ff8cd3a, arg1_macf46b6f3ff8cd3a, arg2_macf46b6f3ff8cd3a);
      if (local4_1_macf46b6f3ff8cd3a && this.random.nextInt(3) == 0) {
         this.standIfPossible();
      }

      return local4_1_macf46b6f3ff8cd3a;
   }

   @Override
   public void handleEntityEvent(byte arg0_m6056d34a360891df) {
      if (arg0_m6056d34a360891df == 7) {
         this.spawnTamingParticles(true);
      } else if (arg0_m6056d34a360891df == 6) {
         this.spawnTamingParticles(false);
      } else {
         super.handleEntityEvent(arg0_m6056d34a360891df);
      }
   }

   protected boolean canPerformRearing() {
      return true;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.2));
      this.goalSelector.addGoal(1, new RunAroundLikeCrazyGoal(this, 1.2));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0, AbstractHorse.class));
      this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      if (this.canPerformRearing()) {
         this.goalSelector.addGoal(9, new RandomStandGoal(this));
      }

      this.addBehaviourGoals();
   }

   @Override
   public boolean isSaddled() {
      return this.getFlag(4);
   }

   @Override
   protected float getSoundVolume() {
      return 0.8F;
   }

   @Nullable
   protected SoundEvent getEatingSound() {
      return null;
   }

   protected void createInventory() {
      SimpleContainer local1_1_mb72fdcc826b5fee8 = this.inventory;
      this.inventory = new SimpleContainer(this.getInventorySize());
      if (local1_1_mb72fdcc826b5fee8 != null) {
         local1_1_mb72fdcc826b5fee8.removeListener(this);
         int local2_2_mb72fdcc826b5fee8 = Math.min(local1_1_mb72fdcc826b5fee8.getContainerSize(), this.inventory.getContainerSize());

         for (int local3_3_mb72fdcc826b5fee8 = 0; local3_3_mb72fdcc826b5fee8 < local2_2_mb72fdcc826b5fee8; local3_3_mb72fdcc826b5fee8++) {
            ItemStack local4_4_mb72fdcc826b5fee8 = local1_1_mb72fdcc826b5fee8.getItem(local3_3_mb72fdcc826b5fee8);
            if (!local4_4_mb72fdcc826b5fee8.isEmpty()) {
               this.inventory.setItem(local3_3_mb72fdcc826b5fee8, local4_4_mb72fdcc826b5fee8.copy());
            }
         }
      }

      this.inventory.addListener(this);
      this.syncSaddleToClients();
   }

   private void setOffspringAttribute(
      AgeableMob arg0_madee8caa44021f6b,
      AbstractHorse arg1_madee8caa44021f6b,
      Holder<Attribute> arg2_madee8caa44021f6b,
      double arg3_madee8caa44021f6b,
      double arg4_madee8caa44021f6b
   ) {
      double local8_1_madee8caa44021f6b = createOffspringAttribute(
         this.getAttributeBaseValue(arg2_madee8caa44021f6b),
         arg0_madee8caa44021f6b.getAttributeBaseValue(arg2_madee8caa44021f6b),
         arg3_madee8caa44021f6b,
         arg4_madee8caa44021f6b,
         this.random
      );
      arg1_madee8caa44021f6b.getAttribute(arg2_madee8caa44021f6b).setBaseValue(local8_1_madee8caa44021f6b);
   }

   @Override
   public boolean isSaddleable() {
      return this.isAlive() && !this.isBaby() && this.isTamed();
   }

   @Override
   public boolean canMate(Animal arg0_mb36f773fc02a56ef) {
      return false;
   }

   @Override
   protected void dropEquipment(ServerLevel arg0_md6596d90a29fdb44) {
      super.dropEquipment(arg0_md6596d90a29fdb44);
      if (this.inventory != null) {
         for (int local2_1_md6596d90a29fdb44 = 0; local2_1_md6596d90a29fdb44 < this.inventory.getContainerSize(); local2_1_md6596d90a29fdb44++) {
            ItemStack local3_2_md6596d90a29fdb44 = this.inventory.getItem(local2_1_md6596d90a29fdb44);
            if (!local3_2_md6596d90a29fdb44.isEmpty() && !EnchantmentHelper.has(local3_2_md6596d90a29fdb44, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)
               )
             {
               this.spawnAtLocation(arg0_md6596d90a29fdb44, local3_2_md6596d90a29fdb44);
            }
         }
      }
   }

   public void makeMad() {
      if (!this.isStanding()) {
         this.standIfPossible();
         this.makeSound(this.getAngrySound());
      }
   }

   @Override
   public boolean onClimbable() {
      return false;
   }

   @Override
   public void onPlayerJump(int arg0_m9bc7d49c74a7b5df) {
      if (this.isSaddled()) {
         if (arg0_m9bc7d49c74a7b5df < 0) {
            arg0_m9bc7d49c74a7b5df = 0;
         } else {
            this.allowStandSliding = true;
            this.standIfPossible();
         }

         if (arg0_m9bc7d49c74a7b5df >= 90) {
            this.playerJumpPendingScale = 1.0F;
         } else {
            this.playerJumpPendingScale = 0.4F + 0.4F * arg0_m9bc7d49c74a7b5df / 90.0F;
         }
      }
   }

   @Override
   public boolean causeFallDamage(float arg0_m83ab690e33007e03, float arg1_m83ab690e33007e03, DamageSource arg2_m83ab690e33007e03) {
      if (arg0_m83ab690e33007e03 > 1.0F) {
         this.playSound(SoundEvents.HORSE_LAND, 0.4F, 1.0F);
      }

      int local4_2_m83ab690e33007e03 = this.calculateFallDamage(arg0_m83ab690e33007e03, arg1_m83ab690e33007e03);
      if (local4_2_m83ab690e33007e03 <= 0) {
         return false;
      }

      this.hurt(arg2_m83ab690e33007e03, local4_2_m83ab690e33007e03);
      if (this.isVehicle()) {
         for (Entity local6_5_m83ab690e33007e03 : this.getIndirectPassengers()) {
            local6_5_m83ab690e33007e03.hurt(arg2_m83ab690e33007e03, local4_2_m83ab690e33007e03);
         }
      }

      this.playBlockFallSound();
      return true;
   }

   protected boolean handleEating(Player arg0_mbefc3166ba6b6159, ItemStack arg1_mbefc3166ba6b6159) {
      boolean local3_1_mbefc3166ba6b6159 = false;
      float local4_2_mbefc3166ba6b6159 = 0.0F;
      int local5_3_mbefc3166ba6b6159 = 0;
      int local6_4_mbefc3166ba6b6159 = 0;
      if (arg1_mbefc3166ba6b6159.is(Items.WHEAT)) {
         local4_2_mbefc3166ba6b6159 = 2.0F;
         local5_3_mbefc3166ba6b6159 = 20;
         local6_4_mbefc3166ba6b6159 = 3;
      } else if (arg1_mbefc3166ba6b6159.is(Items.SUGAR)) {
         local4_2_mbefc3166ba6b6159 = 1.0F;
         local5_3_mbefc3166ba6b6159 = 30;
         local6_4_mbefc3166ba6b6159 = 3;
      } else if (arg1_mbefc3166ba6b6159.is(Blocks.HAY_BLOCK.asItem())) {
         local4_2_mbefc3166ba6b6159 = 20.0F;
         local5_3_mbefc3166ba6b6159 = 180;
      } else if (arg1_mbefc3166ba6b6159.is(Items.APPLE)) {
         local4_2_mbefc3166ba6b6159 = 3.0F;
         local5_3_mbefc3166ba6b6159 = 60;
         local6_4_mbefc3166ba6b6159 = 3;
      } else if (arg1_mbefc3166ba6b6159.is(Items.GOLDEN_CARROT)) {
         local4_2_mbefc3166ba6b6159 = 4.0F;
         local5_3_mbefc3166ba6b6159 = 60;
         local6_4_mbefc3166ba6b6159 = 5;
         if (!this.level().isClientSide && this.isTamed() && this.getAge() == 0 && !this.isInLove()) {
            local3_1_mbefc3166ba6b6159 = true;
            this.setInLove(arg0_mbefc3166ba6b6159);
         }
      } else if (arg1_mbefc3166ba6b6159.is(Items.GOLDEN_APPLE) || arg1_mbefc3166ba6b6159.is(Items.ENCHANTED_GOLDEN_APPLE)) {
         local4_2_mbefc3166ba6b6159 = 10.0F;
         local5_3_mbefc3166ba6b6159 = 240;
         local6_4_mbefc3166ba6b6159 = 10;
         if (!this.level().isClientSide && this.isTamed() && this.getAge() == 0 && !this.isInLove()) {
            local3_1_mbefc3166ba6b6159 = true;
            this.setInLove(arg0_mbefc3166ba6b6159);
         }
      }

      if (this.getHealth() < this.getMaxHealth() && local4_2_mbefc3166ba6b6159 > 0.0F) {
         this.heal(local4_2_mbefc3166ba6b6159);
         local3_1_mbefc3166ba6b6159 = true;
      }

      if (this.isBaby() && local5_3_mbefc3166ba6b6159 > 0) {
         this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
         if (!this.level().isClientSide) {
            this.ageUp(local5_3_mbefc3166ba6b6159);
            local3_1_mbefc3166ba6b6159 = true;
         }
      }

      if (local6_4_mbefc3166ba6b6159 > 0
         && (local3_1_mbefc3166ba6b6159 || !this.isTamed())
         && this.getTemper() < this.getMaxTemper()
         && !this.level().isClientSide) {
         this.modifyTemper(local6_4_mbefc3166ba6b6159);
         local3_1_mbefc3166ba6b6159 = true;
      }

      if (local3_1_mbefc3166ba6b6159) {
         this.eating();
         this.gameEvent(GameEvent.EAT);
      }

      return local3_1_mbefc3166ba6b6159;
   }

   public float getEatAnim(float arg0_m54fd00462a6b2778) {
      return Mth.lerp(arg0_m54fd00462a6b2778, this.eatAnimO, this.eatAnim);
   }

   public int getTemper() {
      return this.temper;
   }

   public void standIfPossible() {
      if (this.canPerformRearing() && this.isEffectiveAi()) {
         this.standCounter = 1;
         this.setStanding(true);
      }
   }

   protected void setFlag(int arg0_m5900c230da4bae88, boolean arg1_m5900c230da4bae88) {
      byte local3_1_m5900c230da4bae88 = this.entityData.get(DATA_ID_FLAGS);
      if (arg1_m5900c230da4bae88) {
         this.entityData.set(DATA_ID_FLAGS, (byte)(local3_1_m5900c230da4bae88 | arg0_m5900c230da4bae88));
      } else {
         this.entityData.set(DATA_ID_FLAGS, (byte)(local3_1_m5900c230da4bae88 & ~arg0_m5900c230da4bae88));
      }
   }

   public void setEating(boolean arg0_mbb93ac077b6b671c) {
      this.setFlag(16, arg0_mbb93ac077b6b671c);
   }

   protected AbstractHorse(EntityType<? extends AbstractHorse> arg0_me2dfa7835b4931ff, Level arg1_me2dfa7835b4931ff) {
      super(arg0_me2dfa7835b4931ff, arg1_me2dfa7835b4931ff);
      this.createInventory();
   }

   public int modifyTemper(int arg0_m45a884768a6f548b) {
      int local2_1_m45a884768a6f548b = Mth.clamp(this.getTemper() + arg0_m45a884768a6f548b, 0, this.getMaxTemper());
      this.setTemper(local2_1_m45a884768a6f548b);
      return local2_1_m45a884768a6f548b;
   }

   @Override
   protected void tickRidden(Player arg0_m977169c10ff54d1e, Vec3 arg1_m977169c10ff54d1e) {
      super.tickRidden(arg0_m977169c10ff54d1e, arg1_m977169c10ff54d1e);
      Vec2 local3_1_m977169c10ff54d1e = this.getRiddenRotation(arg0_m977169c10ff54d1e);
      this.setRot(local3_1_m977169c10ff54d1e.y, local3_1_m977169c10ff54d1e.x);
      this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
      if (this.isControlledByLocalInstance()) {
         if (arg1_m977169c10ff54d1e.z <= 0.0) {
            this.gallopSoundCounter = 0;
         }

         if (this.onGround()) {
            this.setIsJumping(false);
            if (this.playerJumpPendingScale > 0.0F && !this.isJumping()) {
               this.executeRidersJump(this.playerJumpPendingScale, arg1_m977169c10ff54d1e);
            }

            this.playerJumpPendingScale = 0.0F;
         }
      }
   }

   @Override
   public SlotAccess getSlot(int arg0_m7d4b9cfb2b142e4f) {
      int local2_1_m7d4b9cfb2b142e4f = arg0_m7d4b9cfb2b142e4f - 400;
      if (local2_1_m7d4b9cfb2b142e4f == 0) {
         return new SlotAccess() {
            @Override
            public boolean set(ItemStack var1) {
               if (!var1.isEmpty() && !var1.is(Items.SADDLE)) {
                  return false;
               }

               AbstractHorse.this.inventory.setItem(0, var1);
               AbstractHorse.this.syncSaddleToClients();
               return true;
            }

            @Override
            public ItemStack get() {
               return AbstractHorse.this.inventory.getItem(0);
            }
         };
      }

      int local3_3_m7d4b9cfb2b142e4f = arg0_m7d4b9cfb2b142e4f - 500 + 1;
      return local3_3_m7d4b9cfb2b142e4f >= 1 && local3_3_m7d4b9cfb2b142e4f < this.inventory.getContainerSize()
         ? SlotAccess.forContainer(this.inventory, local3_3_m7d4b9cfb2b142e4f)
         : super.getSlot(arg0_m7d4b9cfb2b142e4f);
   }

   @Override
   protected void positionRider(Entity arg0_mcb5e4f65a326d34a, Entity.MoveFunction arg1_mcb5e4f65a326d34a) {
      super.positionRider(arg0_mcb5e4f65a326d34a, arg1_mcb5e4f65a326d34a);
      if (arg0_mcb5e4f65a326d34a instanceof LivingEntity) {
         ((LivingEntity)arg0_mcb5e4f65a326d34a).yBodyRot = this.yBodyRot;
      }
   }

   public void setTemper(int arg0_m9b4399d4e2dc5122) {
      this.temper = arg0_m9b4399d4e2dc5122;
   }

   @Nullable
   @Override
   public UUID getOwnerUUID() {
      return this.owner;
   }

   @Override
   protected Vec3 getRiddenInput(Player arg0_mbd06264b476af114, Vec3 arg1_mbd06264b476af114) {
      if (this.onGround() && this.playerJumpPendingScale == 0.0F && this.isStanding() && !this.allowStandSliding) {
         return Vec3.ZERO;
      }

      float local3_2_mbd06264b476af114 = arg0_mbd06264b476af114.xxa * 0.5F;
      float local4_3_mbd06264b476af114 = arg0_mbd06264b476af114.zza;
      if (local4_3_mbd06264b476af114 <= 0.0F) {
         local4_3_mbd06264b476af114 *= 0.25F;
      }

      return new Vec3(local3_2_mbd06264b476af114, 0.0, local4_3_mbd06264b476af114);
   }

   public boolean isEating() {
      return this.getFlag(16);
   }

   public boolean hasInventoryChanged(Container arg0_m80a1c74d10741923) {
      return this.inventory != arg0_m80a1c74d10741923;
   }

   public void setStanding(boolean arg0_m5255c1dcdeae5f88) {
      if (arg0_m5255c1dcdeae5f88) {
         this.setEating(false);
      }

      this.setFlag(32, arg0_m5255c1dcdeae5f88);
   }

   protected void spawnTamingParticles(boolean arg0_md1a06b808bf6452d) {
      ParticleOptions local2_3_md1a06b808bf6452d = arg0_md1a06b808bf6452d ? ParticleTypes.HEART : ParticleTypes.SMOKE;

      for (int local3_4_md1a06b808bf6452d = 0; local3_4_md1a06b808bf6452d < 7; local3_4_md1a06b808bf6452d++) {
         double local4_5_md1a06b808bf6452d = this.random.nextGaussian() * 0.02;
         double local6_6_md1a06b808bf6452d = this.random.nextGaussian() * 0.02;
         double local8_7_md1a06b808bf6452d = this.random.nextGaussian() * 0.02;
         this.level()
            .addParticle(
               local2_3_md1a06b808bf6452d,
               this.getRandomX(1.0),
               this.getRandomY() + 0.5,
               this.getRandomZ(1.0),
               local4_5_md1a06b808bf6452d,
               local6_6_md1a06b808bf6452d,
               local8_7_md1a06b808bf6452d
            );
      }
   }

   public void setOwnerUUID(@Nullable UUID arg0_m9cb4a2e4e9167c5f) {
      this.owner = arg0_m9cb4a2e4e9167c5f;
   }

   public boolean isTamed() {
      return this.getFlag(2);
   }

   public float getStandAnim(float arg0_m4c7bbf9d612b3a08) {
      return Mth.lerp(arg0_m4c7bbf9d612b3a08, this.standAnimO, this.standAnim);
   }

   static double createOffspringAttribute(
      double arg0_m93c84ca308aac16b,
      double arg1_m93c84ca308aac16b,
      double arg2_m93c84ca308aac16b,
      double arg3_m93c84ca308aac16b,
      RandomSource arg4_m93c84ca308aac16b
   ) {
      if (arg3_m93c84ca308aac16b <= arg2_m93c84ca308aac16b) {
         throw new IllegalArgumentException("Incorrect range for an attribute");
      } else {
         arg0_m93c84ca308aac16b = Mth.clamp(arg0_m93c84ca308aac16b, arg2_m93c84ca308aac16b, arg3_m93c84ca308aac16b);
         arg1_m93c84ca308aac16b = Mth.clamp(arg1_m93c84ca308aac16b, arg2_m93c84ca308aac16b, arg3_m93c84ca308aac16b);
         double local9_2_m93c84ca308aac16b = 0.15 * (arg3_m93c84ca308aac16b - arg2_m93c84ca308aac16b);
         double local11_3_m93c84ca308aac16b = Math.abs(arg0_m93c84ca308aac16b - arg1_m93c84ca308aac16b) + local9_2_m93c84ca308aac16b * 2.0;
         double local13_4_m93c84ca308aac16b = (arg0_m93c84ca308aac16b + arg1_m93c84ca308aac16b) / 2.0;
         double local15_5_m93c84ca308aac16b = (arg4_m93c84ca308aac16b.nextDouble() + arg4_m93c84ca308aac16b.nextDouble() + arg4_m93c84ca308aac16b.nextDouble())
               / 3.0
            - 0.5;
         double local17_6_m93c84ca308aac16b = local13_4_m93c84ca308aac16b + local11_3_m93c84ca308aac16b * local15_5_m93c84ca308aac16b;
         if (local17_6_m93c84ca308aac16b > arg3_m93c84ca308aac16b) {
            double local19_7_m93c84ca308aac16b = local17_6_m93c84ca308aac16b - arg3_m93c84ca308aac16b;
            return arg3_m93c84ca308aac16b - local19_7_m93c84ca308aac16b;
         } else if (local17_6_m93c84ca308aac16b < arg2_m93c84ca308aac16b) {
            double local19_9_m93c84ca308aac16b = arg2_m93c84ca308aac16b - local17_6_m93c84ca308aac16b;
            return arg2_m93c84ca308aac16b + local19_9_m93c84ca308aac16b;
         } else {
            return local17_6_m93c84ca308aac16b;
         }
      }
   }

   @Override
   public Vec3 getDismountLocationForPassenger(LivingEntity arg0_m4668a79ac9833548) {
      Vec3 local2_3_m4668a79ac9833548 = getCollisionHorizontalEscapeVector(
         this.getBbWidth(), arg0_m4668a79ac9833548.getBbWidth(), this.getYRot() + (arg0_m4668a79ac9833548.getMainArm() == HumanoidArm.RIGHT ? 90.0F : -90.0F)
      );
      Vec3 local3_4_m4668a79ac9833548 = this.getDismountLocationInDirection(local2_3_m4668a79ac9833548, arg0_m4668a79ac9833548);
      if (local3_4_m4668a79ac9833548 != null) {
         return local3_4_m4668a79ac9833548;
      }

      Vec3 local4_8_m4668a79ac9833548 = getCollisionHorizontalEscapeVector(
         this.getBbWidth(), arg0_m4668a79ac9833548.getBbWidth(), this.getYRot() + (arg0_m4668a79ac9833548.getMainArm() == HumanoidArm.LEFT ? 90.0F : -90.0F)
      );
      Vec3 local5_9_m4668a79ac9833548 = this.getDismountLocationInDirection(local4_8_m4668a79ac9833548, arg0_m4668a79ac9833548);
      return local5_9_m4668a79ac9833548 != null ? local5_9_m4668a79ac9833548 : this.position();
   }

   public int getInventoryColumns() {
      return 0;
   }

   protected void randomizeAttributes(RandomSource arg0_mc429a0ba4454ab8d) {
   }

   protected void followMommy(ServerLevel arg0_mf777cf0554c76953) {
      if (this.isBred() && this.isBaby() && !this.isEating()) {
         LivingEntity local2_1_mf777cf0554c76953 = arg0_mf777cf0554c76953.getNearestEntity(
            AbstractHorse.class, MOMMY_TARGETING, this, this.getX(), this.getY(), this.getZ(), this.getBoundingBox().inflate(16.0)
         );
         if (local2_1_mf777cf0554c76953 != null && this.distanceToSqr(local2_1_mf777cf0554c76953) > 4.0) {
            this.navigation.createPath(local2_1_mf777cf0554c76953, 0);
         }
      }
   }

   @Override
   public void handleStartJump(int arg0_m62ef37bc4f37c3fe) {
      this.allowStandSliding = true;
      this.standIfPossible();
      this.playJumpSound();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mccb621ea61d6b7b1) {
      super.defineSynchedData(arg0_mccb621ea61d6b7b1);
      arg0_mccb621ea61d6b7b1.define(DATA_ID_FLAGS, (byte)0);
   }

   public boolean isJumping() {
      return this.isJumping;
   }

   public void equipBodyArmor(Player arg0_maa7df01866d92c9e, ItemStack arg1_maa7df01866d92c9e) {
      if (this.isEquippableInSlot(arg1_maa7df01866d92c9e, EquipmentSlot.BODY)) {
         this.setBodyArmorItem(arg1_maa7df01866d92c9e.consumeAndReturn(1, arg0_maa7df01866d92c9e));
      }
   }

   public InteractionResult fedFood(Player arg0_m7389e6d314ea1b27, ItemStack arg1_m7389e6d314ea1b27) {
      boolean local3_1_m7389e6d314ea1b27 = this.handleEating(arg0_m7389e6d314ea1b27, arg1_m7389e6d314ea1b27);
      if (local3_1_m7389e6d314ea1b27) {
         arg1_m7389e6d314ea1b27.consume(1, arg0_m7389e6d314ea1b27);
      }

      return (InteractionResult)(!local3_1_m7389e6d314ea1b27 && !this.level().isClientSide ? InteractionResult.PASS : InteractionResult.SUCCESS_SERVER);
   }

   public boolean tameWithName(Player arg0_m28f32629ef29faab) {
      this.setOwnerUUID(arg0_m28f32629ef29faab.getUUID());
      this.setTamed(true);
      if (arg0_m28f32629ef29faab instanceof ServerPlayer) {
         CriteriaTriggers.TAME_ANIMAL.trigger((ServerPlayer)arg0_m28f32629ef29faab, this);
      }

      this.level().broadcastEntityEvent(this, (byte)7);
      return true;
   }

   @Override
   public void equipSaddle(ItemStack arg0_m5aaf6f0db0ea8f3d, @Nullable SoundSource arg1_m5aaf6f0db0ea8f3d) {
      this.inventory.setItem(0, arg0_m5aaf6f0db0ea8f3d);
   }

   @Override
   public boolean isImmobile() {
      return super.isImmobile() && this.isVehicle() && this.isSaddled() || this.isEating() || this.isStanding();
   }

   protected static double generateSpeed(DoubleSupplier arg0_mc304eb111d9d3ead) {
      return (0.45F + arg0_mc304eb111d9d3ead.getAsDouble() * 0.3 + arg0_mc304eb111d9d3ead.getAsDouble() * 0.3 + arg0_mc304eb111d9d3ead.getAsDouble() * 0.3)
         * 0.25;
   }

   @Nullable
   private Vec3 getDismountLocationInDirection(Vec3 arg0_m831d7aee5d17dd26, LivingEntity arg1_m831d7aee5d17dd26) {
      double local3_1_m831d7aee5d17dd26 = this.getX() + arg0_m831d7aee5d17dd26.x;
      double local5_2_m831d7aee5d17dd26 = this.getBoundingBox().minY;
      double local7_3_m831d7aee5d17dd26 = this.getZ() + arg0_m831d7aee5d17dd26.z;
      BlockPos.MutableBlockPos local9_4_m831d7aee5d17dd26 = new BlockPos.MutableBlockPos();

      for (Pose local11_6_m831d7aee5d17dd26 : arg1_m831d7aee5d17dd26.getDismountPoses()) {
         local9_4_m831d7aee5d17dd26.set(local3_1_m831d7aee5d17dd26, local5_2_m831d7aee5d17dd26, local7_3_m831d7aee5d17dd26);
         double local12_7_m831d7aee5d17dd26 = this.getBoundingBox().maxY + 0.75;

         do {
            double local14_8_m831d7aee5d17dd26 = this.level().getBlockFloorHeight(local9_4_m831d7aee5d17dd26);
            if (local9_4_m831d7aee5d17dd26.getY() + local14_8_m831d7aee5d17dd26 > local12_7_m831d7aee5d17dd26) {
               break;
            }

            if (DismountHelper.isBlockFloorValid(local14_8_m831d7aee5d17dd26)) {
               AABB local16_10_m831d7aee5d17dd26 = arg1_m831d7aee5d17dd26.getLocalBoundsForPose(local11_6_m831d7aee5d17dd26);
               Vec3 local17_11_m831d7aee5d17dd26 = new Vec3(
                  local3_1_m831d7aee5d17dd26, local9_4_m831d7aee5d17dd26.getY() + local14_8_m831d7aee5d17dd26, local7_3_m831d7aee5d17dd26
               );
               if (DismountHelper.canDismountTo(this.level(), arg1_m831d7aee5d17dd26, local16_10_m831d7aee5d17dd26.move(local17_11_m831d7aee5d17dd26))) {
                  arg1_m831d7aee5d17dd26.setPose(local11_6_m831d7aee5d17dd26);
                  return local17_11_m831d7aee5d17dd26;
               }
            }

            local9_4_m831d7aee5d17dd26.move(Direction.UP);
         } while (!(local9_4_m831d7aee5d17dd26.getY() < local12_7_m831d7aee5d17dd26));
      }

      return null;
   }

   public void setTamed(boolean arg0_m059430f326707b10) {
      this.setFlag(2, arg0_m059430f326707b10);
   }

   @Override
   public void openCustomInventoryScreen(Player arg0_m0e293cfdec701bf8) {
      if (!this.level().isClientSide && (!this.isVehicle() || this.hasPassenger(arg0_m0e293cfdec701bf8)) && this.isTamed()) {
         arg0_m0e293cfdec701bf8.openHorseInventory(this, this.inventory);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m0c641cde94def190) {
      super.addAdditionalSaveData(arg0_m0c641cde94def190);
      arg0_m0c641cde94def190.putBoolean("EatingHaystack", this.isEating());
      arg0_m0c641cde94def190.putBoolean("Bred", this.isBred());
      arg0_m0c641cde94def190.putInt("Temper", this.getTemper());
      arg0_m0c641cde94def190.putBoolean("Tame", this.isTamed());
      if (this.getOwnerUUID() != null) {
         arg0_m0c641cde94def190.putUUID("Owner", this.getOwnerUUID());
      }

      if (!this.inventory.getItem(0).isEmpty()) {
         arg0_m0c641cde94def190.put("SaddleItem", this.inventory.getItem(0).save(this.registryAccess()));
      }
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m7829fc8d9e840422, AgeableMob arg1_m7829fc8d9e840422) {
      return null;
   }

   @Override
   public void aiStep() {
      if (this.random.nextInt(200) == 0) {
         this.moveTail();
      }

      super.aiStep();
      if (this.level() instanceof ServerLevel local1_2_mae68a6857065f682 && this.isAlive()) {
         if (this.random.nextInt(900) == 0 && this.deathTime == 0) {
            this.heal(1.0F);
         }

         if (this.canEatGrass()) {
            if (!this.isEating()
               && !this.isVehicle()
               && this.random.nextInt(300) == 0
               && local1_2_mae68a6857065f682.getBlockState(this.blockPosition().below()).is(Blocks.GRASS_BLOCK)) {
               this.setEating(true);
            }

            if (this.isEating() && ++this.eatingCounter > 50) {
               this.eatingCounter = 0;
               this.setEating(false);
            }
         }

         this.followMommy(local1_2_mae68a6857065f682);
      }
   }

   @Override
   public boolean isFood(ItemStack arg0_mbe74fc781e669eb3) {
      return arg0_mbe74fc781e669eb3.is(ItemTags.HORSE_FOOD);
   }

   private void openMouth() {
      if (!this.level().isClientSide) {
         this.mouthCounter = 1;
         this.setFlag(64, true);
      }
   }

   @Nullable
   @Override
   public LivingEntity getControllingPassenger() {
      if (this.isSaddled()) {
         Entity local1_1_m0103645222617382 = this.getFirstPassenger();
         if (local1_1_m0103645222617382 instanceof Player) {
            return (Player)local1_1_m0103645222617382;
         }
      }

      return super.getControllingPassenger();
   }

   @Override
   public boolean isPushable() {
      return !this.isVehicle();
   }

   @Override
   public int getAmbientSoundInterval() {
      return 400;
   }

   public static AttributeSupplier.Builder createBaseHorseAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.JUMP_STRENGTH, 0.7)
         .add(Attributes.MAX_HEALTH, 53.0)
         .add(Attributes.MOVEMENT_SPEED, 0.225F)
         .add(Attributes.STEP_HEIGHT, 1.0)
         .add(Attributes.SAFE_FALL_DISTANCE, 6.0)
         .add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.5);
   }

   protected void executeRidersJump(float arg0_m932ffe31c5cde879, Vec3 arg1_m932ffe31c5cde879) {
      double local3_1_m932ffe31c5cde879 = this.getJumpPower(arg0_m932ffe31c5cde879);
      Vec3 local5_2_m932ffe31c5cde879 = this.getDeltaMovement();
      this.setDeltaMovement(local5_2_m932ffe31c5cde879.x, local3_1_m932ffe31c5cde879, local5_2_m932ffe31c5cde879.z);
      this.setIsJumping(true);
      this.hasImpulse = true;
      if (arg1_m932ffe31c5cde879.z > 0.0) {
         float local6_3_m932ffe31c5cde879 = Mth.sin(this.getYRot() * (float) (Math.PI / 180.0));
         float local7_4_m932ffe31c5cde879 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0));
         this.setDeltaMovement(
            this.getDeltaMovement()
               .add(-0.4F * local6_3_m932ffe31c5cde879 * arg0_m932ffe31c5cde879, 0.0, 0.4F * local7_4_m932ffe31c5cde879 * arg0_m932ffe31c5cde879)
         );
      }
   }

   protected static float generateMaxHealth(IntUnaryOperator arg0_m6931e301c6bfde3b) {
      return 15.0F + arg0_m6931e301c6bfde3b.applyAsInt(8) + arg0_m6931e301c6bfde3b.applyAsInt(9);
   }

   protected void addBehaviourGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, arg0_m41067d7102dbc754 -> arg0_m41067d7102dbc754.is(ItemTags.HORSE_TEMPT_ITEMS), false));
   }

   public boolean isBred() {
      return this.getFlag(8);
   }

   private void moveTail() {
      this.tailCounter = 1;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.mouthCounter > 0 && ++this.mouthCounter > 30) {
         this.mouthCounter = 0;
         this.setFlag(64, false);
      }

      if (this.isEffectiveAi() && this.standCounter > 0 && ++this.standCounter > 20) {
         this.standCounter = 0;
         this.setStanding(false);
      }

      if (this.tailCounter > 0 && ++this.tailCounter > 8) {
         this.tailCounter = 0;
      }

      if (this.sprintCounter > 0) {
         this.sprintCounter++;
         if (this.sprintCounter > 300) {
            this.sprintCounter = 0;
         }
      }

      this.eatAnimO = this.eatAnim;
      if (this.isEating()) {
         this.eatAnim = this.eatAnim + (1.0F - this.eatAnim) * 0.4F + 0.05F;
         if (this.eatAnim > 1.0F) {
            this.eatAnim = 1.0F;
         }
      } else {
         this.eatAnim = this.eatAnim + ((0.0F - this.eatAnim) * 0.4F - 0.05F);
         if (this.eatAnim < 0.0F) {
            this.eatAnim = 0.0F;
         }
      }

      this.standAnimO = this.standAnim;
      if (this.isStanding()) {
         this.eatAnim = 0.0F;
         this.eatAnimO = this.eatAnim;
         this.standAnim = this.standAnim + (1.0F - this.standAnim) * 0.4F + 0.05F;
         if (this.standAnim > 1.0F) {
            this.standAnim = 1.0F;
         }
      } else {
         this.allowStandSliding = false;
         this.standAnim = this.standAnim + ((0.8F * this.standAnim * this.standAnim * this.standAnim - this.standAnim) * 0.6F - 0.05F);
         if (this.standAnim < 0.0F) {
            this.standAnim = 0.0F;
         }
      }

      this.mouthAnimO = this.mouthAnim;
      if (this.getFlag(64)) {
         this.mouthAnim = this.mouthAnim + (1.0F - this.mouthAnim) * 0.7F + 0.05F;
         if (this.mouthAnim > 1.0F) {
            this.mouthAnim = 1.0F;
         }
      } else {
         this.mouthAnim = this.mouthAnim + ((0.0F - this.mouthAnim) * 0.7F - 0.05F);
         if (this.mouthAnim < 0.0F) {
            this.mouthAnim = 0.0F;
         }
      }
   }

   protected Vec2 getRiddenRotation(LivingEntity arg0_mb94ce29173be6a6d) {
      return new Vec2(arg0_mb94ce29173be6a6d.getXRot() * 0.5F, arg0_mb94ce29173be6a6d.getYRot());
   }

   public boolean canEatGrass() {
      return true;
   }

   @Override
   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_m5ea07edcc0acfd85) {
      return arg0_m5ea07edcc0acfd85 == EquipmentSlot.BODY && this.isTamed() || super.canDispenserEquipIntoSlot(arg0_m5ea07edcc0acfd85);
   }

   protected void doPlayerRide(Player arg0_m12bdacefbd3511ac) {
      this.setEating(false);
      this.setStanding(false);
      if (!this.level().isClientSide) {
         arg0_m12bdacefbd3511ac.setYRot(this.getYRot());
         arg0_m12bdacefbd3511ac.setXRot(this.getXRot());
         arg0_m12bdacefbd3511ac.startRiding(this);
      }
   }

   @Override
   public void handleStopJump() {
   }

   @Nullable
   protected SoundEvent getAngrySound() {
      return null;
   }

   protected void playGallopSound(SoundType arg0_m42d4e3bd7c268a9f) {
      this.playSound(SoundEvents.HORSE_GALLOP, arg0_m42d4e3bd7c268a9f.getVolume() * 0.15F, arg0_m42d4e3bd7c268a9f.getPitch());
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m056670c624a36616,
      DifficultyInstance arg1_m056670c624a36616,
      EntitySpawnReason arg2_m056670c624a36616,
      @Nullable SpawnGroupData arg3_m056670c624a36616
   ) {
      if (arg3_m056670c624a36616 == null) {
         arg3_m056670c624a36616 = new AgeableMob.AgeableMobGroupData(0.2F);
      }

      this.randomizeAttributes(arg0_m056670c624a36616.getRandom());
      return super.finalizeSpawn(arg0_m056670c624a36616, arg1_m056670c624a36616, arg2_m056670c624a36616, arg3_m056670c624a36616);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m2ae9e10af764fec9) {
      super.readAdditionalSaveData(arg0_m2ae9e10af764fec9);
      this.setEating(arg0_m2ae9e10af764fec9.getBoolean("EatingHaystack"));
      this.setBred(arg0_m2ae9e10af764fec9.getBoolean("Bred"));
      this.setTemper(arg0_m2ae9e10af764fec9.getInt("Temper"));
      this.setTamed(arg0_m2ae9e10af764fec9.getBoolean("Tame"));
      UUID local2_1_m2ae9e10af764fec9;
      if (arg0_m2ae9e10af764fec9.hasUUID("Owner")) {
         local2_1_m2ae9e10af764fec9 = arg0_m2ae9e10af764fec9.getUUID("Owner");
      } else {
         String local3_3_m2ae9e10af764fec9 = arg0_m2ae9e10af764fec9.getString("Owner");
         local2_1_m2ae9e10af764fec9 = OldUsersConverter.convertMobOwnerIfNecessary(this.getServer(), local3_3_m2ae9e10af764fec9);
      }

      if (local2_1_m2ae9e10af764fec9 != null) {
         this.setOwnerUUID(local2_1_m2ae9e10af764fec9);
      }

      if (arg0_m2ae9e10af764fec9.contains("SaddleItem", 10)) {
         ItemStack local3_6_m2ae9e10af764fec9 = ItemStack.parse(this.registryAccess(), arg0_m2ae9e10af764fec9.getCompound("SaddleItem"))
            .orElse(ItemStack.EMPTY);
         if (local3_6_m2ae9e10af764fec9.is(Items.SADDLE)) {
            this.inventory.setItem(0, local3_6_m2ae9e10af764fec9);
         }
      }

      this.syncSaddleToClients();
   }

   @Override
   public void containerChanged(Container arg0_m55aaf654a0898532) {
      boolean local2_1_m55aaf654a0898532 = this.isSaddled();
      this.syncSaddleToClients();
      if (this.tickCount > 20 && !local2_1_m55aaf654a0898532 && this.isSaddled()) {
         this.playSound(this.getSaddleSoundEvent(), 0.5F, 1.0F);
      }
   }

   public void setIsJumping(boolean arg0_m5546962b9ad87516) {
      this.isJumping = arg0_m5546962b9ad87516;
   }

   public final int getInventorySize() {
      return getInventorySize(this.getInventoryColumns());
   }

   @Override
   protected void playStepSound(BlockPos arg0_m2a22115ccfc7423e, BlockState arg1_m2a22115ccfc7423e) {
      if (!arg1_m2a22115ccfc7423e.liquid()) {
         BlockState local3_1_m2a22115ccfc7423e = this.level().getBlockState(arg0_m2a22115ccfc7423e.above());
         SoundType local4_2_m2a22115ccfc7423e = arg1_m2a22115ccfc7423e.getSoundType();
         if (local3_1_m2a22115ccfc7423e.is(Blocks.SNOW)) {
            local4_2_m2a22115ccfc7423e = local3_1_m2a22115ccfc7423e.getSoundType();
         }

         if (this.isVehicle() && this.canGallop) {
            this.gallopSoundCounter++;
            if (this.gallopSoundCounter > 5 && this.gallopSoundCounter % 3 == 0) {
               this.playGallopSound(local4_2_m2a22115ccfc7423e);
            } else if (this.gallopSoundCounter <= 5) {
               this.playSound(SoundEvents.HORSE_STEP_WOOD, local4_2_m2a22115ccfc7423e.getVolume() * 0.15F, local4_2_m2a22115ccfc7423e.getPitch());
            }
         } else if (this.isWoodSoundType(local4_2_m2a22115ccfc7423e)) {
            this.playSound(SoundEvents.HORSE_STEP_WOOD, local4_2_m2a22115ccfc7423e.getVolume() * 0.15F, local4_2_m2a22115ccfc7423e.getPitch());
         } else {
            this.playSound(SoundEvents.HORSE_STEP, local4_2_m2a22115ccfc7423e.getVolume() * 0.15F, local4_2_m2a22115ccfc7423e.getPitch());
         }
      }
   }

   public boolean isStanding() {
      return this.getFlag(32);
   }

   @Override
   protected Vec3 getPassengerAttachmentPoint(Entity arg0_m4af141af480a37f3, EntityDimensions arg1_m4af141af480a37f3, float arg2_m4af141af480a37f3) {
      return super.getPassengerAttachmentPoint(arg0_m4af141af480a37f3, arg1_m4af141af480a37f3, arg2_m4af141af480a37f3)
         .add(
            new Vec3(0.0, 0.15 * this.standAnimO * arg2_m4af141af480a37f3, -0.7 * this.standAnimO * arg2_m4af141af480a37f3)
               .yRot(-this.getYRot() * (float) (Math.PI / 180.0))
         );
   }

   public void setBred(boolean arg0_m1ef80e5cd01385ff) {
      this.setFlag(8, arg0_m1ef80e5cd01385ff);
   }

   protected static double generateJumpStrength(DoubleSupplier arg0_m60393e9902849bfb) {
      return 0.4F + arg0_m60393e9902849bfb.getAsDouble() * 0.2 + arg0_m60393e9902849bfb.getAsDouble() * 0.2 + arg0_m60393e9902849bfb.getAsDouble() * 0.2;
   }

   protected boolean getFlag(int arg0_mdb5e14cd01993aa7) {
      return (this.entityData.get(DATA_ID_FLAGS) & arg0_mdb5e14cd01993aa7) != 0;
   }
}

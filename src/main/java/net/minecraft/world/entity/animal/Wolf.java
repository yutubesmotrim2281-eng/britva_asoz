package net.minecraft.world.entity.animal;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BegGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Wolf extends TamableAnimal implements NeutralMob, VariantHolder<Holder<WolfVariant>> {
   private static final EntityDataAccessor<Boolean> DATA_INTERESTED_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_REMAINING_ANGER_TIME = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Holder<WolfVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(Wolf.class, EntityDataSerializers.WOLF_VARIANT);
   public static final TargetingConditions.Selector PREY_SELECTOR = (arg0_ma206b2d74cc5045f, arg1_ma206b2d74cc5045f) -> {
      EntityType<?> local2_1_ma206b2d74cc5045f = arg0_ma206b2d74cc5045f.getType();
      return local2_1_ma206b2d74cc5045f == EntityType.SHEEP || local2_1_ma206b2d74cc5045f == EntityType.RABBIT || local2_1_ma206b2d74cc5045f == EntityType.FOX;
   };
   private static final float START_HEALTH = 8.0F;
   private static final float TAME_HEALTH = 40.0F;
   private static final float ARMOR_REPAIR_UNIT = 0.125F;
   public static final float DEFAULT_TAIL_ANGLE = (float) (Math.PI / 5);
   private float interestedAngle;
   private float interestedAngleO;
   private boolean isWet;
   private boolean isShaking;
   private float shakeAnim;
   private float shakeAnimO;
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   @Nullable
   private UUID persistentAngerTarget;

   @Override
   protected void applyTamingSideEffects() {
      if (this.isTame()) {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0);
         this.setHealth(40.0F);
      } else {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(8.0);
      }
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_ma8048451c21f0ee0, DamageSource arg1_ma8048451c21f0ee0, float arg2_ma8048451c21f0ee0) {
      if (this.isInvulnerableTo(arg0_ma8048451c21f0ee0, arg1_ma8048451c21f0ee0)) {
         return false;
      }

      this.setOrderedToSit(false);
      return super.hurtServer(arg0_ma8048451c21f0ee0, arg1_ma8048451c21f0ee0, arg2_ma8048451c21f0ee0);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.3F).add(Attributes.MAX_HEALTH, 8.0).add(Attributes.ATTACK_DAMAGE, 4.0);
   }

   @Nullable
   public Wolf getBreedOffspring(ServerLevel arg0_mf03573d2acb0533b, AgeableMob arg1_mf03573d2acb0533b) {
      Wolf local3_1_mf03573d2acb0533b = EntityType.WOLF.create(arg0_mf03573d2acb0533b, EntitySpawnReason.BREEDING);
      if (local3_1_mf03573d2acb0533b != null && arg1_mf03573d2acb0533b instanceof Wolf local4_2_mf03573d2acb0533b) {
         if (this.random.nextBoolean()) {
            local3_1_mf03573d2acb0533b.setVariant(this.getVariant());
         } else {
            local3_1_mf03573d2acb0533b.setVariant(local4_2_mf03573d2acb0533b.getVariant());
         }

         if (this.isTame()) {
            local3_1_mf03573d2acb0533b.setOwnerUUID(this.getOwnerUUID());
            local3_1_mf03573d2acb0533b.setTame(true, true);
            DyeColor local5_5_mf03573d2acb0533b = this.getCollarColor();
            DyeColor local6_6_mf03573d2acb0533b = local4_2_mf03573d2acb0533b.getCollarColor();
            local3_1_mf03573d2acb0533b.setCollarColor(DyeColor.getMixedColor(arg0_mf03573d2acb0533b, local5_5_mf03573d2acb0533b, local6_6_mf03573d2acb0533b));
         }
      }

      return local3_1_mf03573d2acb0533b;
   }

   public void setVariant(Holder<WolfVariant> arg0_m8c7cf0ab67828277) {
      this.entityData.set(DATA_VARIANT_ID, arg0_m8c7cf0ab67828277);
   }

   @Override
   public void setPersistentAngerTarget(@Nullable UUID arg0_m0fc3dd19e469105a) {
      this.persistentAngerTarget = arg0_m0fc3dd19e469105a;
   }

   @Override
   protected float getSoundVolume() {
      return 0.4F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m736b8d4fb0442ab2) {
      super.addAdditionalSaveData(arg0_m736b8d4fb0442ab2);
      arg0_m736b8d4fb0442ab2.putByte("CollarColor", (byte)this.getCollarColor().getId());
      this.getVariant()
         .unwrapKey()
         .ifPresent(arg1_m6e2820879d735749 -> arg0_m736b8d4fb0442ab2.putString("variant", arg1_m6e2820879d735749.location().toString()));
      this.addPersistentAngerSaveData(arg0_m736b8d4fb0442ab2);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      if (this.isAngry()) {
         return SoundEvents.WOLF_GROWL;
      } else if (this.random.nextInt(3) != 0) {
         return SoundEvents.WOLF_AMBIENT;
      } else {
         return this.isTame() && this.getHealth() < 20.0F ? SoundEvents.WOLF_WHINE : SoundEvents.WOLF_PANT;
      }
   }

   @Override
   public void setRemainingPersistentAngerTime(int arg0_m687450241984e529) {
      this.entityData.set(DATA_REMAINING_ANGER_TIME, arg0_m687450241984e529);
   }

   public static boolean checkWolfSpawnRules(
      EntityType<Wolf> arg0_m9a7eab799306847d,
      LevelAccessor arg1_m9a7eab799306847d,
      EntitySpawnReason arg2_m9a7eab799306847d,
      BlockPos arg3_m9a7eab799306847d,
      RandomSource arg4_m9a7eab799306847d
   ) {
      return arg1_m9a7eab799306847d.getBlockState(arg3_m9a7eab799306847d.below()).is(BlockTags.WOLVES_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_m9a7eab799306847d, arg3_m9a7eab799306847d);
   }

   public DyeColor getCollarColor() {
      return DyeColor.byId(this.entityData.get(DATA_COLLAR_COLOR));
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(1, new TamableAnimal.TamableAnimalPanicGoal(1.5, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
      this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(3, new Wolf.WolfAvoidEntityGoal<>(this, Llama.class, 24.0F, 1.5, 1.5));
      this.goalSelector.addGoal(4, new LeapAtTargetGoal(this, 0.4F));
      this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(6, new FollowOwnerGoal(this, 1.0, 10.0F, 2.0F));
      this.goalSelector.addGoal(7, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(9, new BegGoal(this, 8.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
      this.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(this, Animal.class, false, PREY_SELECTOR));
      this.targetSelector.addGoal(6, new NonTameRandomTargetGoal<>(this, Turtle.class, false, Turtle.BABY_ON_LAND_SELECTOR));
      this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, AbstractSkeleton.class, false));
      this.targetSelector.addGoal(8, new ResetUniversalAngerTargetGoal<>(this, true));
   }

   public Wolf(EntityType<? extends Wolf> arg0_mf8f5b5caf27955cd, Level arg1_mf8f5b5caf27955cd) {
      super(arg0_mf8f5b5caf27955cd, arg1_mf8f5b5caf27955cd);
      this.setTame(false, false);
      this.setPathfindingMalus(PathType.POWDER_SNOW, -1.0F);
      this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0F);
   }

   @Override
   public boolean wantsToAttack(LivingEntity arg0_mba42e637258ff546, LivingEntity arg1_mba42e637258ff546) {
      if (arg0_mba42e637258ff546 instanceof Creeper || arg0_mba42e637258ff546 instanceof Ghast || arg0_mba42e637258ff546 instanceof ArmorStand) {
         return false;
      }

      if (!(arg0_mba42e637258ff546 instanceof Wolf local3_3_mba42e637258ff546)) {
         if (arg0_mba42e637258ff546 instanceof Player local4_8_mba42e637258ff546
            && arg1_mba42e637258ff546 instanceof Player local5_9_mba42e637258ff546
            && !local5_9_mba42e637258ff546.canHarmPlayer(local4_8_mba42e637258ff546)) {
            return false;
         } else {
            return arg0_mba42e637258ff546 instanceof AbstractHorse local4_11_mba42e637258ff546 && local4_11_mba42e637258ff546.isTamed()
               ? false
               : !(arg0_mba42e637258ff546 instanceof TamableAnimal local4_13_mba42e637258ff546 && local4_13_mba42e637258ff546.isTame());
         }
      } else {
         return !local3_3_mba42e637258ff546.isTame() || local3_3_mba42e637258ff546.getOwner() != arg1_mba42e637258ff546;
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_m492084215498e88a, BlockState arg1_m492084215498e88a) {
      this.playSound(SoundEvents.WOLF_STEP, 0.15F, 1.0F);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m94af77a844d708c7) {
      super.readAdditionalSaveData(arg0_m94af77a844d708c7);
      Optional.ofNullable(ResourceLocation.tryParse(arg0_m94af77a844d708c7.getString("variant")))
         .map(arg0_mc16d1f159473671c -> ResourceKey.create(Registries.WOLF_VARIANT, arg0_mc16d1f159473671c))
         .flatMap(arg0_m9a7c5eb0660641c1 -> this.registryAccess().lookupOrThrow(Registries.WOLF_VARIANT).get((ResourceKey<WolfVariant>)arg0_m9a7c5eb0660641c1))
         .ifPresent(this::setVariant);
      if (arg0_m94af77a844d708c7.contains("CollarColor", 99)) {
         this.setCollarColor(DyeColor.byId(arg0_m94af77a844d708c7.getInt("CollarColor")));
      }

      this.readPersistentAngerSaveData(this.level(), arg0_m94af77a844d708c7);
   }

   public void setIsInterested(boolean arg0_m35fc6da82aab3657) {
      this.entityData.set(DATA_INTERESTED_ID, arg0_m35fc6da82aab3657);
   }

   @Override
   public boolean canMate(Animal arg0_m71e2122dc950e9e7) {
      if (arg0_m71e2122dc950e9e7 == this) {
         return false;
      }

      if (!this.isTame()) {
         return false;
      }

      if (arg0_m71e2122dc950e9e7 instanceof Wolf local2_3_m71e2122dc950e9e7) {
         if (!local2_3_m71e2122dc950e9e7.isTame()) {
            return false;
         } else {
            return local2_3_m71e2122dc950e9e7.isInSittingPose() ? false : this.isInLove() && local2_3_m71e2122dc950e9e7.isInLove();
         }
      } else {
         return false;
      }
   }

   public float getShakeAnim(float arg0_m922cef5136a23cfd) {
      return Mth.lerp(arg0_m922cef5136a23cfd, this.shakeAnimO, this.shakeAnim);
   }

   @Override
   protected void hurtArmor(DamageSource arg0_m841877a263a2ce1a, float arg1_m841877a263a2ce1a) {
      this.doHurtEquipment(arg0_m841877a263a2ce1a, arg1_m841877a263a2ce1a, EquipmentSlot.BODY);
   }

   private void tryToTame(Player arg0_m40e3780a6b6d6423) {
      if (this.random.nextInt(3) == 0) {
         this.tame(arg0_m40e3780a6b6d6423);
         this.navigation.stop();
         this.setTarget(null);
         this.setOrderedToSit(true);
         this.level().broadcastEntityEvent(this, (byte)7);
      } else {
         this.level().broadcastEntityEvent(this, (byte)6);
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.isAlive()) {
         this.interestedAngleO = this.interestedAngle;
         if (this.isInterested()) {
            this.interestedAngle = this.interestedAngle + (1.0F - this.interestedAngle) * 0.4F;
         } else {
            this.interestedAngle = this.interestedAngle + (0.0F - this.interestedAngle) * 0.4F;
         }

         if (this.isInWaterRainOrBubble()) {
            this.isWet = true;
            if (this.isShaking && !this.level().isClientSide) {
               this.level().broadcastEntityEvent(this, (byte)56);
               this.cancelShake();
            }
         } else if ((this.isWet || this.isShaking) && this.isShaking) {
            if (this.shakeAnim == 0.0F) {
               this.playSound(SoundEvents.WOLF_SHAKE, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
               this.gameEvent(GameEvent.ENTITY_ACTION);
            }

            this.shakeAnimO = this.shakeAnim;
            this.shakeAnim += 0.05F;
            if (this.shakeAnimO >= 2.0F) {
               this.isWet = false;
               this.isShaking = false;
               this.shakeAnimO = 0.0F;
               this.shakeAnim = 0.0F;
            }

            if (this.shakeAnim > 0.4F) {
               float local1_7_m424a77387b54e9c4 = (float)this.getY();
               int local2_8_m424a77387b54e9c4 = (int)(Mth.sin((this.shakeAnim - 0.4F) * (float) Math.PI) * 7.0F);
               Vec3 local3_9_m424a77387b54e9c4 = this.getDeltaMovement();

               for (int local4_10_m424a77387b54e9c4 = 0; local4_10_m424a77387b54e9c4 < local2_8_m424a77387b54e9c4; local4_10_m424a77387b54e9c4++) {
                  float local5_11_m424a77387b54e9c4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.getBbWidth() * 0.5F;
                  float local6_12_m424a77387b54e9c4 = (this.random.nextFloat() * 2.0F - 1.0F) * this.getBbWidth() * 0.5F;
                  this.level()
                     .addParticle(
                        ParticleTypes.SPLASH,
                        this.getX() + local5_11_m424a77387b54e9c4,
                        local1_7_m424a77387b54e9c4 + 0.8F,
                        this.getZ() + local6_12_m424a77387b54e9c4,
                        local3_9_m424a77387b54e9c4.x,
                        local3_9_m424a77387b54e9c4.y,
                        local3_9_m424a77387b54e9c4.z
                     );
               }
            }
         }
      }
   }

   private void setCollarColor(DyeColor arg0_mda0598f09fca678d) {
      this.entityData.set(DATA_COLLAR_COLOR, arg0_mda0598f09fca678d.getId());
   }

   @Override
   public boolean canBeLeashed() {
      return !this.isAngry();
   }

   @Nullable
   @Override
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   public ResourceLocation getTexture() {
      WolfVariant local1_1_m44bb3f9c19ed5572 = this.getVariant().value();
      if (this.isTame()) {
         return local1_1_m44bb3f9c19ed5572.tameTexture();
      } else {
         return this.isAngry() ? local1_1_m44bb3f9c19ed5572.angryTexture() : local1_1_m44bb3f9c19ed5572.wildTexture();
      }
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mcf4f17603e6c1d94,
      DifficultyInstance arg1_mcf4f17603e6c1d94,
      EntitySpawnReason arg2_mcf4f17603e6c1d94,
      @Nullable SpawnGroupData arg3_mcf4f17603e6c1d94
   ) {
      Holder<Biome> local5_1_mcf4f17603e6c1d94 = arg0_mcf4f17603e6c1d94.getBiome(this.blockPosition());
      Holder<WolfVariant> local6_3_mcf4f17603e6c1d94;
      if (arg3_mcf4f17603e6c1d94 instanceof Wolf.WolfPackData local7_2_mcf4f17603e6c1d94) {
         local6_3_mcf4f17603e6c1d94 = local7_2_mcf4f17603e6c1d94.type;
      } else {
         local6_3_mcf4f17603e6c1d94 = WolfVariants.getSpawnVariant(this.registryAccess(), local5_1_mcf4f17603e6c1d94);
         arg3_mcf4f17603e6c1d94 = new Wolf.WolfPackData(local6_3_mcf4f17603e6c1d94);
      }

      this.setVariant(local6_3_mcf4f17603e6c1d94);
      return super.finalizeSpawn(arg0_mcf4f17603e6c1d94, arg1_mcf4f17603e6c1d94, arg2_mcf4f17603e6c1d94, arg3_mcf4f17603e6c1d94);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_me0b5c1e7a0da2d5d, InteractionHand arg1_me0b5c1e7a0da2d5d) {
      ItemStack local3_1_me0b5c1e7a0da2d5d = arg0_me0b5c1e7a0da2d5d.getItemInHand(arg1_me0b5c1e7a0da2d5d);
      Item local4_2_me0b5c1e7a0da2d5d = local3_1_me0b5c1e7a0da2d5d.getItem();
      if (this.isTame()) {
         if (this.isFood(local3_1_me0b5c1e7a0da2d5d) && this.getHealth() < this.getMaxHealth()) {
            this.usePlayerItem(arg0_me0b5c1e7a0da2d5d, arg1_me0b5c1e7a0da2d5d, local3_1_me0b5c1e7a0da2d5d);
            FoodProperties local5_3_me0b5c1e7a0da2d5d = local3_1_me0b5c1e7a0da2d5d.get(DataComponents.FOOD);
            float local6_6_me0b5c1e7a0da2d5d = local5_3_me0b5c1e7a0da2d5d != null ? local5_3_me0b5c1e7a0da2d5d.nutrition() : 1.0F;
            this.heal(2.0F * local6_6_me0b5c1e7a0da2d5d);
            return InteractionResult.SUCCESS;
         }

         if (local4_2_me0b5c1e7a0da2d5d instanceof DyeItem local5_8_me0b5c1e7a0da2d5d && this.isOwnedBy(arg0_me0b5c1e7a0da2d5d)) {
            DyeColor local6_9_me0b5c1e7a0da2d5d = local5_8_me0b5c1e7a0da2d5d.getDyeColor();
            if (local6_9_me0b5c1e7a0da2d5d != this.getCollarColor()) {
               this.setCollarColor(local6_9_me0b5c1e7a0da2d5d);
               local3_1_me0b5c1e7a0da2d5d.consume(1, arg0_me0b5c1e7a0da2d5d);
               return InteractionResult.SUCCESS;
            } else {
               return super.mobInteract(arg0_me0b5c1e7a0da2d5d, arg1_me0b5c1e7a0da2d5d);
            }
         } else {
            if (this.isEquippableInSlot(local3_1_me0b5c1e7a0da2d5d, EquipmentSlot.BODY)
               && !this.isWearingBodyArmor()
               && this.isOwnedBy(arg0_me0b5c1e7a0da2d5d)
               && !this.isBaby()) {
               this.setBodyArmorItem(local3_1_me0b5c1e7a0da2d5d.copyWithCount(1));
               local3_1_me0b5c1e7a0da2d5d.consume(1, arg0_me0b5c1e7a0da2d5d);
               return InteractionResult.SUCCESS;
            }

            if (!local3_1_me0b5c1e7a0da2d5d.is(Items.SHEARS)
               || !this.isOwnedBy(arg0_me0b5c1e7a0da2d5d)
               || !this.isWearingBodyArmor()
               || EnchantmentHelper.has(this.getBodyArmorItem(), EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) && !arg0_me0b5c1e7a0da2d5d.isCreative()) {
               if (this.isInSittingPose()
                  && this.isWearingBodyArmor()
                  && this.isOwnedBy(arg0_me0b5c1e7a0da2d5d)
                  && this.getBodyArmorItem().isDamaged()
                  && this.getBodyArmorItem().isValidRepairItem(local3_1_me0b5c1e7a0da2d5d)) {
                  local3_1_me0b5c1e7a0da2d5d.shrink(1);
                  this.playSound(SoundEvents.WOLF_ARMOR_REPAIR);
                  ItemStack local5_18_me0b5c1e7a0da2d5d = this.getBodyArmorItem();
                  int local6_19_me0b5c1e7a0da2d5d = (int)(local5_18_me0b5c1e7a0da2d5d.getMaxDamage() * 0.125F);
                  local5_18_me0b5c1e7a0da2d5d.setDamageValue(Math.max(0, local5_18_me0b5c1e7a0da2d5d.getDamageValue() - local6_19_me0b5c1e7a0da2d5d));
                  return InteractionResult.SUCCESS;
               } else {
                  InteractionResult local5_21_me0b5c1e7a0da2d5d = super.mobInteract(arg0_me0b5c1e7a0da2d5d, arg1_me0b5c1e7a0da2d5d);
                  if (!local5_21_me0b5c1e7a0da2d5d.consumesAction() && this.isOwnedBy(arg0_me0b5c1e7a0da2d5d)) {
                     this.setOrderedToSit(!this.isOrderedToSit());
                     this.jumping = false;
                     this.navigation.stop();
                     this.setTarget(null);
                     return InteractionResult.SUCCESS.withoutItem();
                  } else {
                     return local5_21_me0b5c1e7a0da2d5d;
                  }
               }
            } else {
               local3_1_me0b5c1e7a0da2d5d.hurtAndBreak(1, arg0_me0b5c1e7a0da2d5d, getSlotForHand(arg1_me0b5c1e7a0da2d5d));
               this.playSound(SoundEvents.ARMOR_UNEQUIP_WOLF);
               ItemStack local5_14_me0b5c1e7a0da2d5d = this.getBodyArmorItem();
               this.setBodyArmorItem(ItemStack.EMPTY);
               if (this.level() instanceof ServerLevel local6_15_me0b5c1e7a0da2d5d) {
                  this.spawnAtLocation(local6_15_me0b5c1e7a0da2d5d, local5_14_me0b5c1e7a0da2d5d);
               }

               return InteractionResult.SUCCESS;
            }
         }
      } else if (!this.level().isClientSide && local3_1_me0b5c1e7a0da2d5d.is(Items.BONE) && !this.isAngry()) {
         local3_1_me0b5c1e7a0da2d5d.consume(1, arg0_me0b5c1e7a0da2d5d);
         this.tryToTame(arg0_me0b5c1e7a0da2d5d);
         return InteractionResult.SUCCESS_SERVER;
      } else {
         return super.mobInteract(arg0_me0b5c1e7a0da2d5d, arg1_me0b5c1e7a0da2d5d);
      }
   }

   public float getWetShade(float arg0_mfc4c200b796234b4) {
      return !this.isWet ? 1.0F : Math.min(0.75F + Mth.lerp(arg0_mfc4c200b796234b4, this.shakeAnimO, this.shakeAnim) / 2.0F * 0.25F, 1.0F);
   }

   public float getHeadRollAngle(float arg0_mb5bb831f26166552) {
      return Mth.lerp(arg0_mb5bb831f26166552, this.interestedAngleO, this.interestedAngle) * 0.15F * (float) Math.PI;
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.6F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   private void cancelShake() {
      this.isShaking = false;
      this.shakeAnim = 0.0F;
      this.shakeAnimO = 0.0F;
   }

   @Override
   public boolean canUseSlot(EquipmentSlot arg0_m6bbea53dd44213ad) {
      return true;
   }

   public Holder<WolfVariant> getVariant() {
      return this.entityData.get(DATA_VARIANT_ID);
   }

   private boolean canArmorAbsorb(DamageSource arg0_m4e12a7a9a7071614) {
      return this.getBodyArmorItem().is(Items.WOLF_ARMOR) && !arg0_m4e12a7a9a7071614.is(DamageTypeTags.BYPASSES_WOLF_ARMOR);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide && this.isWet && !this.isShaking && !this.isPathFinding() && this.onGround()) {
         this.isShaking = true;
         this.shakeAnim = 0.0F;
         this.shakeAnimO = 0.0F;
         this.level().broadcastEntityEvent(this, (byte)8);
      }

      if (!this.level().isClientSide) {
         this.updatePersistentAnger((ServerLevel)this.level(), true);
      }
   }

   @Override
   public boolean isFood(ItemStack arg0_mbf087dbb821bfd79) {
      return arg0_mbf087dbb821bfd79.is(ItemTags.WOLF_FOOD);
   }

   @Override
   public void handleEntityEvent(byte arg0_m4e28dddaf812a545) {
      if (arg0_m4e28dddaf812a545 == 8) {
         this.isShaking = true;
         this.shakeAnim = 0.0F;
         this.shakeAnimO = 0.0F;
      } else if (arg0_m4e28dddaf812a545 == 56) {
         this.cancelShake();
      } else {
         super.handleEntityEvent(arg0_m4e28dddaf812a545);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mc617d334139d1635) {
      super.defineSynchedData(arg0_mc617d334139d1635);
      RegistryAccess local2_1_mc617d334139d1635 = this.registryAccess();
      Registry<WolfVariant> local3_2_mc617d334139d1635 = local2_1_mc617d334139d1635.lookupOrThrow(Registries.WOLF_VARIANT);
      arg0_mc617d334139d1635.define(DATA_VARIANT_ID, local3_2_mc617d334139d1635.get(WolfVariants.DEFAULT).or(local3_2_mc617d334139d1635::getAny).orElseThrow());
      arg0_mc617d334139d1635.define(DATA_INTERESTED_ID, false);
      arg0_mc617d334139d1635.define(DATA_COLLAR_COLOR, DyeColor.RED.getId());
      arg0_mc617d334139d1635.define(DATA_REMAINING_ANGER_TIME, 0);
   }

   public float getTailAngle() {
      if (this.isAngry()) {
         return 1.5393804F;
      } else if (this.isTame()) {
         float local1_2_mb321674539558d91 = this.getMaxHealth();
         float local2_3_mb321674539558d91 = (local1_2_mb321674539558d91 - this.getHealth()) / local1_2_mb321674539558d91;
         return (0.55F - local2_3_mb321674539558d91 * 0.4F) * (float) Math.PI;
      } else {
         return (float) (Math.PI / 5);
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WOLF_DEATH;
   }

   @Override
   public int getRemainingPersistentAngerTime() {
      return this.entityData.get(DATA_REMAINING_ANGER_TIME);
   }

   @Override
   public int getMaxHeadXRot() {
      return this.isInSittingPose() ? 20 : super.getMaxHeadXRot();
   }

   @Override
   public void startPersistentAngerTimer() {
      this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   public boolean isInterested() {
      return this.entityData.get(DATA_INTERESTED_ID);
   }

   @Override
   public int getMaxSpawnClusterSize() {
      return 8;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m8f16d9e5d5b4b472) {
      return this.canArmorAbsorb(arg0_m8f16d9e5d5b4b472) ? SoundEvents.WOLF_ARMOR_DAMAGE : SoundEvents.WOLF_HURT;
   }

   @Override
   public void die(DamageSource arg0_mb6a679e640cc9cf8) {
      this.isWet = false;
      this.isShaking = false;
      this.shakeAnimO = 0.0F;
      this.shakeAnim = 0.0F;
      super.die(arg0_mb6a679e640cc9cf8);
   }

   @Override
   protected void actuallyHurt(ServerLevel arg0_mf86fb99697ceb487, DamageSource arg1_mf86fb99697ceb487, float arg2_mf86fb99697ceb487) {
      if (!this.canArmorAbsorb(arg1_mf86fb99697ceb487)) {
         super.actuallyHurt(arg0_mf86fb99697ceb487, arg1_mf86fb99697ceb487, arg2_mf86fb99697ceb487);
      } else {
         ItemStack local4_2_mf86fb99697ceb487 = this.getBodyArmorItem();
         int local5_3_mf86fb99697ceb487 = local4_2_mf86fb99697ceb487.getDamageValue();
         int local6_4_mf86fb99697ceb487 = local4_2_mf86fb99697ceb487.getMaxDamage();
         local4_2_mf86fb99697ceb487.hurtAndBreak(Mth.ceil(arg2_mf86fb99697ceb487), this, EquipmentSlot.BODY);
         if (Crackiness.WOLF_ARMOR.byDamage(local5_3_mf86fb99697ceb487, local6_4_mf86fb99697ceb487) != Crackiness.WOLF_ARMOR.byDamage(this.getBodyArmorItem())) {
            this.playSound(SoundEvents.WOLF_ARMOR_CRACK);
            arg0_mf86fb99697ceb487.sendParticles(
               new ItemParticleOption(ParticleTypes.ITEM, Items.ARMADILLO_SCUTE.getDefaultInstance()),
               this.getX(),
               this.getY() + 1.0,
               this.getZ(),
               20,
               0.2,
               0.1,
               0.2,
               0.1
            );
         }
      }
   }

   class WolfAvoidEntityGoal<T extends LivingEntity> extends AvoidEntityGoal<T> {
      private final Wolf wolf;

      private boolean avoidLlama(Llama arg0_m4227237a7d373aca) {
         return arg0_m4227237a7d373aca.getStrength() >= Wolf.this.random.nextInt(5);
      }

      @Override
      public void tick() {
         Wolf.this.setTarget(null);
         super.tick();
      }

      @Override
      public void start() {
         Wolf.this.setTarget(null);
         super.start();
      }

      @Override
      public boolean canUse() {
         return super.canUse() && this.toAvoid instanceof Llama ? !this.wolf.isTame() && this.avoidLlama((Llama)this.toAvoid) : false;
      }

      public WolfAvoidEntityGoal(
         Wolf arg1_md44e18ba2b07fa45,
         Class<T> arg2_md44e18ba2b07fa45,
         float arg3_md44e18ba2b07fa45,
         double arg4_md44e18ba2b07fa45,
         double arg5_md44e18ba2b07fa45
      ) {
         super(arg1_md44e18ba2b07fa45, arg2_md44e18ba2b07fa45, arg3_md44e18ba2b07fa45, arg4_md44e18ba2b07fa45, arg5_md44e18ba2b07fa45);
         this.wolf = arg1_md44e18ba2b07fa45;
      }
   }

   public static class WolfPackData extends AgeableMob.AgeableMobGroupData {
      public final Holder<WolfVariant> type;

      public WolfPackData(Holder<WolfVariant> var1) {
         super(false);
         this.type = var1;
      }
   }
}

package net.minecraft.world.entity.monster.piglin;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.VisibleForDebug;

public class Piglin extends AbstractPiglin implements CrossbowAttackMob, InventoryCarrier {
   private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_IS_DANCING = SynchedEntityData.defineId(Piglin.class, EntityDataSerializers.BOOLEAN);
   private static final ResourceLocation SPEED_MODIFIER_BABY_ID = ResourceLocation.withDefaultNamespace("baby");
   private static final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(
      SPEED_MODIFIER_BABY_ID, 0.2F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
   );
   private static final int MAX_HEALTH = 16;
   private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.35F;
   private static final int ATTACK_DAMAGE = 5;
   private static final float CHANCE_OF_WEARING_EACH_ARMOUR_ITEM = 0.1F;
   private static final int MAX_PASSENGERS_ON_ONE_HOGLIN = 3;
   private static final float PROBABILITY_OF_SPAWNING_AS_BABY = 0.2F;
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.PIGLIN.getDimensions().scale(0.5F).withEyeHeight(0.97F);
   private static final double PROBABILITY_OF_SPAWNING_WITH_CROSSBOW_INSTEAD_OF_SWORD = 0.5;
   private final SimpleContainer inventory = new SimpleContainer(8);
   private boolean cannotHunt;
   protected static final ImmutableList<SensorType<? extends Sensor<? super Piglin>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.NEAREST_ITEMS, SensorType.HURT_BY, SensorType.PIGLIN_SPECIFIC_SENSOR
   );
   protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.DOORS_TO_CLOSE,
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ADULT_PIGLINS,
      MemoryModuleType.NEARBY_ADULT_PIGLINS,
      MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
      MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.ATTACK_TARGET,
      MemoryModuleType.ATTACK_COOLING_DOWN,
      MemoryModuleType.INTERACTION_TARGET,
      MemoryModuleType.PATH,
      MemoryModuleType.ANGRY_AT,
      MemoryModuleType.UNIVERSAL_ANGER,
      MemoryModuleType.AVOID_TARGET,
      MemoryModuleType.ADMIRING_ITEM,
      MemoryModuleType.TIME_TRYING_TO_REACH_ADMIRE_ITEM,
      MemoryModuleType.ADMIRING_DISABLED,
      MemoryModuleType.DISABLE_WALK_TO_ADMIRE_ITEM,
      MemoryModuleType.CELEBRATE_LOCATION,
      MemoryModuleType.DANCING,
      MemoryModuleType.HUNTED_RECENTLY,
      MemoryModuleType.NEAREST_VISIBLE_BABY_HOGLIN,
      MemoryModuleType.NEAREST_VISIBLE_NEMESIS,
      MemoryModuleType.NEAREST_VISIBLE_ZOMBIFIED,
      MemoryModuleType.RIDE_TARGET,
      MemoryModuleType.VISIBLE_ADULT_PIGLIN_COUNT,
      MemoryModuleType.VISIBLE_ADULT_HOGLIN_COUNT,
      MemoryModuleType.NEAREST_VISIBLE_HUNTABLE_HOGLIN,
      MemoryModuleType.NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD,
      MemoryModuleType.NEAREST_PLAYER_HOLDING_WANTED_ITEM,
      MemoryModuleType.ATE_RECENTLY,
      MemoryModuleType.NEAREST_REPELLENT
   );

   protected void holdInOffHand(ItemStack arg0_m423a33b3c7c42b54) {
      if (arg0_m423a33b3c7c42b54.is(PiglinAi.BARTERING_ITEM)) {
         this.setItemSlot(EquipmentSlot.OFFHAND, arg0_m423a33b3c7c42b54);
         this.setGuaranteedDrop(EquipmentSlot.OFFHAND);
      } else {
         this.setItemSlotAndDropWhenKilled(EquipmentSlot.OFFHAND, arg0_m423a33b3c7c42b54);
      }
   }

   private Entity getTopPassenger(Entity arg0_m6fc56949ff36e495, int arg1_m6fc56949ff36e495) {
      List<Entity> local3_1_m6fc56949ff36e495 = arg0_m6fc56949ff36e495.getPassengers();
      return arg1_m6fc56949ff36e495 != 1 && !local3_1_m6fc56949ff36e495.isEmpty()
         ? this.getTopPassenger(local3_1_m6fc56949ff36e495.get(0), arg1_m6fc56949ff36e495 - 1)
         : arg0_m6fc56949ff36e495;
   }

   private void setCannotHunt(boolean arg0_me06a94ec486d868c) {
      this.cannotHunt = arg0_me06a94ec486d868c;
   }

   @Override
   public boolean isBaby() {
      return this.getEntityData().get(DATA_BABY_ID);
   }

   protected void holdInMainHand(ItemStack arg0_m03a833156d04a3e8) {
      this.setItemSlotAndDropWhenKilled(EquipmentSlot.MAINHAND, arg0_m03a833156d04a3e8);
   }

   @Override
   public void onCrossbowAttackPerformed() {
      this.noActionTime = 0;
   }

   @Override
   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   protected boolean canReplaceCurrentItem(ItemStack arg0_m280ad920afef716a) {
      EquipmentSlot local2_1_m280ad920afef716a = this.getEquipmentSlotForItem(arg0_m280ad920afef716a);
      ItemStack local3_2_m280ad920afef716a = this.getItemBySlot(local2_1_m280ad920afef716a);
      return this.canReplaceCurrentItem(arg0_m280ad920afef716a, local3_2_m280ad920afef716a, local2_1_m280ad920afef716a);
   }

   @Override
   public void setChargingCrossbow(boolean arg0_mf0f50820c56b3215) {
      this.entityData.set(DATA_IS_CHARGING_CROSSBOW, arg0_mf0f50820c56b3215);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.35F).add(Attributes.ATTACK_DAMAGE, 5.0);
   }

   private boolean isChargingCrossbow() {
      return this.entityData.get(DATA_IS_CHARGING_CROSSBOW);
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_ma3ee7f485c5eefaf) {
      return this.xpReward;
   }

   public Piglin(EntityType<? extends AbstractPiglin> arg0_m18526cd9c1df74c7, Level arg1_m18526cd9c1df74c7) {
      super(arg0_m18526cd9c1df74c7, arg1_m18526cd9c1df74c7);
      this.xpReward = 5;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_meb1af45a883e46e0) {
      super.onSyncedDataUpdated(arg0_meb1af45a883e46e0);
      if (DATA_BABY_ID.equals(arg0_meb1af45a883e46e0)) {
         this.refreshDimensions();
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_mf95ef72d856fefe6, BlockState arg1_mf95ef72d856fefe6) {
      this.playSound(SoundEvents.PIGLIN_STEP, 0.15F, 1.0F);
   }

   @Override
   protected boolean canReplaceCurrentItem(ItemStack arg0_m9dc0a52735fafae4, ItemStack arg1_m9dc0a52735fafae4, EquipmentSlot arg2_m9dc0a52735fafae4) {
      if (EnchantmentHelper.has(arg1_m9dc0a52735fafae4, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
         return false;
      } else {
         TagKey<Item> local4_2_m9dc0a52735fafae4 = this.getPreferredWeaponType();
         boolean local5_6_m9dc0a52735fafae4 = PiglinAi.isLovedItem(arg0_m9dc0a52735fafae4)
            || local4_2_m9dc0a52735fafae4 != null && arg0_m9dc0a52735fafae4.is(local4_2_m9dc0a52735fafae4);
         boolean local6_10_m9dc0a52735fafae4 = PiglinAi.isLovedItem(arg1_m9dc0a52735fafae4)
            || local4_2_m9dc0a52735fafae4 != null && arg1_m9dc0a52735fafae4.is(local4_2_m9dc0a52735fafae4);
         if (local5_6_m9dc0a52735fafae4 && !local6_10_m9dc0a52735fafae4) {
            return true;
         } else {
            return !local5_6_m9dc0a52735fafae4 && local6_10_m9dc0a52735fafae4
               ? false
               : super.canReplaceCurrentItem(arg0_m9dc0a52735fafae4, arg1_m9dc0a52735fafae4, arg2_m9dc0a52735fafae4);
         }
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_md873d72d0f03dcac) {
      super.readAdditionalSaveData(arg0_md873d72d0f03dcac);
      this.setBaby(arg0_md873d72d0f03dcac.getBoolean("IsBaby"));
      this.setCannotHunt(arg0_md873d72d0f03dcac.getBoolean("CannotHunt"));
      this.readInventoryFromTag(arg0_md873d72d0f03dcac, this.registryAccess());
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m5a035d272ddea0e5) {
      return !this.isPersistenceRequired();
   }

   @Override
   public void setBaby(boolean arg0_mdc2c4bf0d6286954) {
      this.getEntityData().set(DATA_BABY_ID, arg0_mdc2c4bf0d6286954);
      if (!this.level().isClientSide) {
         AttributeInstance local2_1_mdc2c4bf0d6286954 = this.getAttribute(Attributes.MOVEMENT_SPEED);
         local2_1_mdc2c4bf0d6286954.removeModifier(SPEED_MODIFIER_BABY.id());
         if (arg0_mdc2c4bf0d6286954) {
            local2_1_mdc2c4bf0d6286954.addTransientModifier(SPEED_MODIFIER_BABY);
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m0f8fee2bf3d26a77) {
      super.defineSynchedData(arg0_m0f8fee2bf3d26a77);
      arg0_m0f8fee2bf3d26a77.define(DATA_BABY_ID, false);
      arg0_m0f8fee2bf3d26a77.define(DATA_IS_CHARGING_CROSSBOW, false);
      arg0_m0f8fee2bf3d26a77.define(DATA_IS_DANCING, false);
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m777c2aeacb6ff66c, DamageSource arg1_m777c2aeacb6ff66c, boolean arg2_m777c2aeacb6ff66c) {
      super.dropCustomDeathLoot(arg0_m777c2aeacb6ff66c, arg1_m777c2aeacb6ff66c, arg2_m777c2aeacb6ff66c);
      if (arg1_m777c2aeacb6ff66c.getEntity() instanceof Creeper local4_1_m777c2aeacb6ff66c && local4_1_m777c2aeacb6ff66c.canDropMobsSkull()) {
         ItemStack local5_2_m777c2aeacb6ff66c = new ItemStack(Items.PIGLIN_HEAD);
         local4_1_m777c2aeacb6ff66c.increaseDroppedSkulls();
         this.spawnAtLocation(arg0_m777c2aeacb6ff66c, local5_2_m777c2aeacb6ff66c);
      }

      this.inventory.removeAllItems().forEach(arg1_m3620f64e42fd2767 -> this.spawnAtLocation(arg0_m777c2aeacb6ff66c, arg1_m3620f64e42fd2767));
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mc3ffeb70200944f3) {
      return PiglinAi.makeBrain(this, this.brainProvider().makeBrain(arg0_mc3ffeb70200944f3));
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m394c99f278da5d44, float arg1_m394c99f278da5d44) {
      this.performCrossbowAttack(this, 1.6F);
   }

   @Override
   public PiglinArmPose getArmPose() {
      if (this.isDancing()) {
         return PiglinArmPose.DANCING;
      } else if (PiglinAi.isLovedItem(this.getOffhandItem())) {
         return PiglinArmPose.ADMIRING_ITEM;
      } else if (this.isAggressive() && this.isHoldingMeleeWeapon()) {
         return PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON;
      } else if (this.isChargingCrossbow()) {
         return PiglinArmPose.CROSSBOW_CHARGE;
      } else {
         return this.isHolding(Items.CROSSBOW) && CrossbowItem.isCharged(this.getWeaponItem()) ? PiglinArmPose.CROSSBOW_HOLD : PiglinArmPose.DEFAULT;
      }
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_mb36cfd23122bb506, DifficultyInstance arg1_mb36cfd23122bb506) {
      if (this.isAdult()) {
         this.maybeWearArmor(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET), arg0_mb36cfd23122bb506);
         this.maybeWearArmor(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE), arg0_mb36cfd23122bb506);
         this.maybeWearArmor(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS), arg0_mb36cfd23122bb506);
         this.maybeWearArmor(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS), arg0_mb36cfd23122bb506);
      }
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m67ff15f9bf675f00, InteractionHand arg1_m67ff15f9bf675f00) {
      InteractionResult local3_1_m67ff15f9bf675f00 = super.mobInteract(arg0_m67ff15f9bf675f00, arg1_m67ff15f9bf675f00);
      if (local3_1_m67ff15f9bf675f00.consumesAction()) {
         return local3_1_m67ff15f9bf675f00;
      } else if (this.level() instanceof ServerLevel local4_3_m67ff15f9bf675f00) {
         return PiglinAi.mobInteract(local4_3_m67ff15f9bf675f00, this, arg0_m67ff15f9bf675f00, arg1_m67ff15f9bf675f00);
      } else {
         boolean local5_7_m67ff15f9bf675f00 = PiglinAi.canAdmire(this, arg0_m67ff15f9bf675f00.getItemInHand(arg1_m67ff15f9bf675f00))
            && this.getArmPose() != PiglinArmPose.ADMIRING_ITEM;
         return (InteractionResult)(local5_7_m67ff15f9bf675f00 ? InteractionResult.SUCCESS : InteractionResult.PASS);
      }
   }

   @Override
   public boolean wantsToPickUp(ServerLevel arg0_ma9bf22550c358164, ItemStack arg1_ma9bf22550c358164) {
      return arg0_ma9bf22550c358164.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
         && this.canPickUpLoot()
         && PiglinAi.wantsToPickup(this, arg1_ma9bf22550c358164);
   }

   @Override
   public Brain<Piglin> getBrain() {
      return (Brain<Piglin>)super.getBrain();
   }

   @Override
   protected Brain.Provider<Piglin> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m27c05474c0680f0b,
      DifficultyInstance arg1_m27c05474c0680f0b,
      EntitySpawnReason arg2_m27c05474c0680f0b,
      @Nullable SpawnGroupData arg3_m27c05474c0680f0b
   ) {
      RandomSource local5_1_m27c05474c0680f0b = arg0_m27c05474c0680f0b.getRandom();
      if (arg2_m27c05474c0680f0b != EntitySpawnReason.STRUCTURE) {
         if (local5_1_m27c05474c0680f0b.nextFloat() < 0.2F) {
            this.setBaby(true);
         } else if (this.isAdult()) {
            this.setItemSlot(EquipmentSlot.MAINHAND, this.createSpawnWeapon());
         }
      }

      PiglinAi.initMemories(this, arg0_m27c05474c0680f0b.getRandom());
      this.populateDefaultEquipmentSlots(local5_1_m27c05474c0680f0b, arg1_m27c05474c0680f0b);
      this.populateDefaultEquipmentEnchantments(arg0_m27c05474c0680f0b, local5_1_m27c05474c0680f0b, arg1_m27c05474c0680f0b);
      return super.finalizeSpawn(arg0_m27c05474c0680f0b, arg1_m27c05474c0680f0b, arg2_m27c05474c0680f0b, arg3_m27c05474c0680f0b);
   }

   private ItemStack createSpawnWeapon() {
      return this.random.nextFloat() < 0.5 ? new ItemStack(Items.CROSSBOW) : new ItemStack(Items.GOLDEN_SWORD);
   }

   @Override
   public boolean startRiding(Entity arg0_m4aa3426b81dc1064, boolean arg1_m4aa3426b81dc1064) {
      if (this.isBaby() && arg0_m4aa3426b81dc1064.getType() == EntityType.HOGLIN) {
         arg0_m4aa3426b81dc1064 = this.getTopPassenger(arg0_m4aa3426b81dc1064, 3);
      }

      return super.startRiding(arg0_m4aa3426b81dc1064, arg1_m4aa3426b81dc1064);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m031c850a6c4f070f) {
      return SoundEvents.PIGLIN_HURT;
   }

   @Override
   public boolean canFireProjectileWeapon(ProjectileWeaponItem arg0_md5709973e048f4ae) {
      return arg0_md5709973e048f4ae == Items.CROSSBOW;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m2e1b4de5b7ecdd4c, DamageSource arg1_m2e1b4de5b7ecdd4c, float arg2_m2e1b4de5b7ecdd4c) {
      boolean local4_1_m2e1b4de5b7ecdd4c = super.hurtServer(arg0_m2e1b4de5b7ecdd4c, arg1_m2e1b4de5b7ecdd4c, arg2_m2e1b4de5b7ecdd4c);
      if (local4_1_m2e1b4de5b7ecdd4c && arg1_m2e1b4de5b7ecdd4c.getEntity() instanceof LivingEntity local5_2_m2e1b4de5b7ecdd4c) {
         PiglinAi.wasHurtBy(arg0_m2e1b4de5b7ecdd4c, this, local5_2_m2e1b4de5b7ecdd4c);
      }

      return local4_1_m2e1b4de5b7ecdd4c;
   }

   @Override
   protected void pickUpItem(ServerLevel arg0_mcbe223cbb2e04a75, ItemEntity arg1_mcbe223cbb2e04a75) {
      this.onItemPickup(arg1_mcbe223cbb2e04a75);
      PiglinAi.pickUpItem(arg0_mcbe223cbb2e04a75, this, arg1_mcbe223cbb2e04a75);
   }

   @Override
   protected void playConvertedSound() {
      this.makeSound(SoundEvents.PIGLIN_CONVERTED_TO_ZOMBIFIED);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m3afb93c10678b96c) {
      ProfilerFiller local2_1_m3afb93c10678b96c = Profiler.get();
      local2_1_m3afb93c10678b96c.push("piglinBrain");
      this.getBrain().tick(arg0_m3afb93c10678b96c, this);
      local2_1_m3afb93c10678b96c.pop();
      PiglinAi.updateActivity(this);
      super.customServerAiStep(arg0_m3afb93c10678b96c);
   }

   public static boolean checkPiglinSpawnRules(
      EntityType<Piglin> arg0_m9020f814d4ece51d,
      LevelAccessor arg1_m9020f814d4ece51d,
      EntitySpawnReason arg2_m9020f814d4ece51d,
      BlockPos arg3_m9020f814d4ece51d,
      RandomSource arg4_m9020f814d4ece51d
   ) {
      return !arg1_m9020f814d4ece51d.getBlockState(arg3_m9020f814d4ece51d.below()).is(Blocks.NETHER_WART_BLOCK);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m994b7c7b23a8b006) {
      super.addAdditionalSaveData(arg0_m994b7c7b23a8b006);
      if (this.isBaby()) {
         arg0_m994b7c7b23a8b006.putBoolean("IsBaby", true);
      }

      if (this.cannotHunt) {
         arg0_m994b7c7b23a8b006.putBoolean("CannotHunt", true);
      }

      this.writeInventoryToTag(arg0_m994b7c7b23a8b006, this.registryAccess());
   }

   public void setDancing(boolean arg0_m3b40c6c729b0dbb0) {
      this.entityData.set(DATA_IS_DANCING, arg0_m3b40c6c729b0dbb0);
   }

   protected boolean canAddToInventory(ItemStack arg0_m58b7d2eb6db86e0d) {
      return this.inventory.canAddItem(arg0_m58b7d2eb6db86e0d);
   }

   protected ItemStack addToInventory(ItemStack arg0_m05c483e743929d43) {
      return this.inventory.addItem(arg0_m05c483e743929d43);
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m71c5b1e7af6aa8ad) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_m71c5b1e7af6aa8ad);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PIGLIN_DEATH;
   }

   public boolean isDancing() {
      return this.entityData.get(DATA_IS_DANCING);
   }

   @Override
   protected boolean canHunt() {
      return !this.cannotHunt;
   }

   @Override
   public TagKey<Item> getPreferredWeaponType() {
      return this.isBaby() ? null : ItemTags.PIGLIN_PREFERRED_WEAPONS;
   }

   @net.minecraft.util.VisibleForDebug
   @Override
   public SimpleContainer getInventory() {
      return this.inventory;
   }

   private void maybeWearArmor(EquipmentSlot arg0_m07a866e8274c333d, ItemStack arg1_m07a866e8274c333d, RandomSource arg2_m07a866e8274c333d) {
      if (arg2_m07a866e8274c333d.nextFloat() < 0.1F) {
         this.setItemSlot(arg0_m07a866e8274c333d, arg1_m07a866e8274c333d);
      }
   }

   @Override
   protected void finishConversion(ServerLevel arg0_m9f1c246f3d46809a) {
      PiglinAi.cancelAdmiring(arg0_m9f1c246f3d46809a, this);
      this.inventory.removeAllItems().forEach(arg1_m76a133d96c38b95f -> this.spawnAtLocation(arg0_m9f1c246f3d46809a, arg1_m76a133d96c38b95f));
      super.finishConversion(arg0_m9f1c246f3d46809a);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.level().isClientSide ? null : PiglinAi.getSoundForCurrentActivity(this).orElse(null);
   }
}

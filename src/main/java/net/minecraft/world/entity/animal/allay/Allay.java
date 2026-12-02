package net.minecraft.world.entity.animal.allay;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class Allay extends PathfinderMob implements VibrationSystem, InventoryCarrier {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Vec3i ITEM_PICKUP_REACH = new Vec3i(1, 1, 1);
   private static final int LIFTING_ITEM_ANIMATION_DURATION = 5;
   private static final float DANCING_LOOP_DURATION = 55.0F;
   private static final float SPINNING_ANIMATION_DURATION = 15.0F;
   private static final int DUPLICATION_COOLDOWN_TICKS = 6000;
   private static final int NUM_OF_DUPLICATION_HEARTS = 3;
   public static final int MAX_NOTEBLOCK_DISTANCE = 1024;
   private static final EntityDataAccessor<Boolean> DATA_DANCING = SynchedEntityData.defineId(Allay.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_CAN_DUPLICATE = SynchedEntityData.defineId(Allay.class, EntityDataSerializers.BOOLEAN);
   protected static final ImmutableList<SensorType<? extends Sensor<? super Allay>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, SensorType.NEAREST_ITEMS
   );
   protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.PATH,
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
      MemoryModuleType.LIKED_PLAYER,
      MemoryModuleType.LIKED_NOTEBLOCK_POSITION,
      MemoryModuleType.LIKED_NOTEBLOCK_COOLDOWN_TICKS,
      MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS,
      MemoryModuleType.IS_PANICKING
   );
   public static final ImmutableList<Float> THROW_SOUND_PITCHES = ImmutableList.of(
      0.5625F, 0.625F, 0.75F, 0.9375F, 1.0F, 1.0F, 1.125F, 1.25F, 1.5F, 1.875F, 2.0F, 2.25F, 2.5F, 3.0F, 3.75F, 4.0F
   );
   private final DynamicGameEventListener<VibrationSystem.Listener> dynamicVibrationListener;
   private VibrationSystem.Data vibrationData;
   private final VibrationSystem.User vibrationUser;
   private final DynamicGameEventListener<Allay.JukeboxListener> dynamicJukeboxListener;
   private final SimpleContainer inventory = new SimpleContainer(1);
   @Nullable
   private BlockPos jukeboxPos;
   private long duplicationCooldown;
   private float holdingItemAnimationTicks;
   private float holdingItemAnimationTicks0;
   private float dancingAnimationTicks;
   private float spinningAnimationTicks;
   private float spinningAnimationTicks0;

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ALLAY_DEATH;
   }

   private void duplicateAllay() {
      Allay local1_1_mf1e99c3817bcea9e = EntityType.ALLAY.create(this.level(), EntitySpawnReason.BREEDING);
      if (local1_1_mf1e99c3817bcea9e != null) {
         local1_1_mf1e99c3817bcea9e.moveTo(this.position());
         local1_1_mf1e99c3817bcea9e.setPersistenceRequired();
         local1_1_mf1e99c3817bcea9e.resetDuplicationCooldown();
         this.resetDuplicationCooldown();
         this.level().addFreshEntity(local1_1_mf1e99c3817bcea9e);
      }
   }

   public float getSpinningProgress(float arg0_ma109cde7fba98c9b) {
      return Mth.lerp(arg0_ma109cde7fba98c9b, this.spinningAnimationTicks0, this.spinningAnimationTicks) / 15.0F;
   }

   @Override
   protected Brain.Provider<Allay> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   public void setDancing(boolean arg0_m8422952617d386ad) {
      if (!this.level().isClientSide && this.isEffectiveAi() && (!arg0_m8422952617d386ad || !this.isPanicking())) {
         this.entityData.set(DATA_DANCING, arg0_m8422952617d386ad);
      }
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, this.getEyeHeight() * 0.6, this.getBbWidth() * 0.1);
   }

   private boolean shouldStopDancing() {
      return this.jukeboxPos == null
         || !this.jukeboxPos.closerToCenterThan(this.position(), GameEvent.JUKEBOX_PLAY.value().notificationRadius())
         || !this.level().getBlockState(this.jukeboxPos).is(Blocks.JUKEBOX);
   }

   @Override
   protected void checkFallDamage(
      double arg0_m5ad1bb08fc97d0ea, boolean arg1_m5ad1bb08fc97d0ea, BlockState arg2_m5ad1bb08fc97d0ea, BlockPos arg3_m5ad1bb08fc97d0ea
   ) {
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide && this.isAlive() && this.tickCount % 10 == 0) {
         this.heal(1.0F);
      }

      if (this.isDancing() && this.shouldStopDancing() && this.tickCount % 20 == 0) {
         this.setDancing(false);
         this.jukeboxPos = null;
      }

      this.updateDuplicationCooldown();
   }

   @Override
   public VibrationSystem.User getVibrationUser() {
      return this.vibrationUser;
   }

   private boolean isOnPickupCooldown() {
      return this.getBrain().checkMemory(MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS, MemoryStatus.VALUE_PRESENT);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_meaf2be5f29c6e2cc) {
      ProfilerFiller local2_1_meaf2be5f29c6e2cc = Profiler.get();
      local2_1_meaf2be5f29c6e2cc.push("allayBrain");
      this.getBrain().tick(arg0_meaf2be5f29c6e2cc, this);
      local2_1_meaf2be5f29c6e2cc.pop();
      local2_1_meaf2be5f29c6e2cc.push("allayActivityUpdate");
      AllayAi.updateActivity(this);
      local2_1_meaf2be5f29c6e2cc.pop();
      super.customServerAiStep(arg0_meaf2be5f29c6e2cc);
   }

   private boolean hasNonMatchingPotion(ItemStack arg0_m7f87fd76c3006c96, ItemStack arg1_m7f87fd76c3006c96) {
      PotionContents local3_1_m7f87fd76c3006c96 = arg0_m7f87fd76c3006c96.get(DataComponents.POTION_CONTENTS);
      PotionContents local4_2_m7f87fd76c3006c96 = arg1_m7f87fd76c3006c96.get(DataComponents.POTION_CONTENTS);
      return !Objects.equals(local3_1_m7f87fd76c3006c96, local4_2_m7f87fd76c3006c96);
   }

   @Override
   public void travel(Vec3 arg0_m928e695cf20c2e42) {
      if (this.isControlledByLocalInstance()) {
         if (this.isInWater()) {
            this.moveRelative(0.02F, arg0_m928e695cf20c2e42);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.8F));
         } else if (this.isInLava()) {
            this.moveRelative(0.02F, arg0_m928e695cf20c2e42);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
         } else {
            this.moveRelative(this.getSpeed(), arg0_m928e695cf20c2e42);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91F));
         }
      }
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_m0eb7d2c1eb1735b5, InteractionHand arg1_m0eb7d2c1eb1735b5) {
      ItemStack local3_1_m0eb7d2c1eb1735b5 = arg0_m0eb7d2c1eb1735b5.getItemInHand(arg1_m0eb7d2c1eb1735b5);
      ItemStack local4_2_m0eb7d2c1eb1735b5 = this.getItemInHand(InteractionHand.MAIN_HAND);
      if (this.isDancing() && local3_1_m0eb7d2c1eb1735b5.is(ItemTags.DUPLICATES_ALLAYS) && this.canDuplicate()) {
         this.duplicateAllay();
         this.level().broadcastEntityEvent(this, (byte)18);
         this.level().playSound(arg0_m0eb7d2c1eb1735b5, this, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 2.0F, 1.0F);
         this.removeInteractionItem(arg0_m0eb7d2c1eb1735b5, local3_1_m0eb7d2c1eb1735b5);
         return InteractionResult.SUCCESS;
      }

      if (local4_2_m0eb7d2c1eb1735b5.isEmpty() && !local3_1_m0eb7d2c1eb1735b5.isEmpty()) {
         ItemStack local5_4_m0eb7d2c1eb1735b5 = local3_1_m0eb7d2c1eb1735b5.copyWithCount(1);
         this.setItemInHand(InteractionHand.MAIN_HAND, local5_4_m0eb7d2c1eb1735b5);
         this.removeInteractionItem(arg0_m0eb7d2c1eb1735b5, local3_1_m0eb7d2c1eb1735b5);
         this.level().playSound(arg0_m0eb7d2c1eb1735b5, this, SoundEvents.ALLAY_ITEM_GIVEN, SoundSource.NEUTRAL, 2.0F, 1.0F);
         this.getBrain().setMemory(MemoryModuleType.LIKED_PLAYER, arg0_m0eb7d2c1eb1735b5.getUUID());
         return InteractionResult.SUCCESS;
      }

      if (!local4_2_m0eb7d2c1eb1735b5.isEmpty() && arg1_m0eb7d2c1eb1735b5 == InteractionHand.MAIN_HAND && local3_1_m0eb7d2c1eb1735b5.isEmpty()) {
         this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
         this.level().playSound(arg0_m0eb7d2c1eb1735b5, this, SoundEvents.ALLAY_ITEM_TAKEN, SoundSource.NEUTRAL, 2.0F, 1.0F);
         this.swing(InteractionHand.MAIN_HAND);

         for (ItemStack local6_7_m0eb7d2c1eb1735b5 : this.getInventory().removeAllItems()) {
            BehaviorUtils.throwItem(this, local6_7_m0eb7d2c1eb1735b5, this.position());
         }

         this.getBrain().eraseMemory(MemoryModuleType.LIKED_PLAYER);
         arg0_m0eb7d2c1eb1735b5.addItem(local4_2_m0eb7d2c1eb1735b5);
         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_m0eb7d2c1eb1735b5, arg1_m0eb7d2c1eb1735b5);
      }
   }

   @Override
   protected boolean considersEntityAsAlly(Entity arg0_mb02aa2cf701f47b2) {
      return this.isLikedPlayer(arg0_mb02aa2cf701f47b2) || super.considersEntityAsAlly(arg0_mb02aa2cf701f47b2);
   }

   @Override
   protected void playStepSound(BlockPos arg0_me0a8029d5caffcee, BlockState arg1_me0a8029d5caffcee) {
   }

   public float getHoldingItemAnimationProgress(float arg0_m9f7108024162c5fc) {
      return Mth.lerp(arg0_m9f7108024162c5fc, this.holdingItemAnimationTicks0, this.holdingItemAnimationTicks) / 5.0F;
   }

   @Override
   public void handleEntityEvent(byte arg0_mcafedf021415d859) {
      if (arg0_mcafedf021415d859 == 18) {
         for (int local2_1_mcafedf021415d859 = 0; local2_1_mcafedf021415d859 < 3; local2_1_mcafedf021415d859++) {
            this.spawnHeartParticle();
         }
      } else {
         super.handleEntityEvent(arg0_mcafedf021415d859);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m536f7214b82941cd) {
      super.defineSynchedData(arg0_m536f7214b82941cd);
      arg0_m536f7214b82941cd.define(DATA_DANCING, false);
      arg0_m536f7214b82941cd.define(DATA_CAN_DUPLICATE, true);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.FLYING_SPEED, 0.1F)
         .add(Attributes.MOVEMENT_SPEED, 0.1F)
         .add(Attributes.ATTACK_DAMAGE, 2.0);
   }

   private void removeInteractionItem(Player arg0_m3f230090a54fa219, ItemStack arg1_m3f230090a54fa219) {
      arg1_m3f230090a54fa219.consume(1, arg0_m3f230090a54fa219);
   }

   public Allay(EntityType<? extends Allay> arg0_macc6e38995378cba, Level arg1_macc6e38995378cba) {
      super(arg0_macc6e38995378cba, arg1_macc6e38995378cba);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.setCanPickUpLoot(this.canPickUpLoot());
      this.vibrationUser = new Allay.VibrationUser();
      this.vibrationData = new VibrationSystem.Data();
      this.dynamicVibrationListener = new DynamicGameEventListener<>(new VibrationSystem.Listener(this));
      this.dynamicJukeboxListener = new DynamicGameEventListener<>(
         new Allay.JukeboxListener(this.vibrationUser.getPositionSource(), GameEvent.JUKEBOX_PLAY.value().notificationRadius())
      );
   }

   @Override
   public boolean isFlapping() {
      return !this.onGround();
   }

   private void updateDuplicationCooldown() {
      if (this.duplicationCooldown > 0L) {
         this.duplicationCooldown--;
      }

      if (!this.level().isClientSide() && this.duplicationCooldown == 0L && !this.canDuplicate()) {
         this.entityData.set(DATA_CAN_DUPLICATE, true);
      }
   }

   public boolean isSpinning() {
      float local1_1_m0184cc8d177a857e = this.dancingAnimationTicks % 55.0F;
      return local1_1_m0184cc8d177a857e < 15.0F;
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m0bb8550be2b116b5) {
      super.readAdditionalSaveData(arg0_m0bb8550be2b116b5);
      this.readInventoryFromTag(arg0_m0bb8550be2b116b5, this.registryAccess());
      RegistryOps<Tag> local2_1_m0bb8550be2b116b5 = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      if (arg0_m0bb8550be2b116b5.contains("listener", 10)) {
         VibrationSystem.Data.CODEC
            .parse(local2_1_m0bb8550be2b116b5, arg0_m0bb8550be2b116b5.getCompound("listener"))
            .resultOrPartial(arg0_m1cd52276e5354645 -> LOGGER.error("Failed to parse vibration listener for Allay: '{}'", arg0_m1cd52276e5354645))
            .ifPresent(arg0_m70112dd4e31f6512 -> this.vibrationData = arg0_m70112dd4e31f6512);
      }

      this.duplicationCooldown = arg0_m0bb8550be2b116b5.getInt("DuplicationCooldown");
      this.entityData.set(DATA_CAN_DUPLICATE, arg0_m0bb8550be2b116b5.getBoolean("CanDuplicate"));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m3e76c148ba35af00) {
      return SoundEvents.ALLAY_HURT;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc3ef6cec0ef52aa7) {
      super.addAdditionalSaveData(arg0_mc3ef6cec0ef52aa7);
      this.writeInventoryToTag(arg0_mc3ef6cec0ef52aa7, this.registryAccess());
      RegistryOps<Tag> local2_1_mc3ef6cec0ef52aa7 = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      VibrationSystem.Data.CODEC
         .encodeStart(local2_1_mc3ef6cec0ef52aa7, this.vibrationData)
         .resultOrPartial(arg0_m3fdfc3d5dff7cde0 -> LOGGER.error("Failed to encode vibration listener for Allay: '{}'", arg0_m3fdfc3d5dff7cde0))
         .ifPresent(arg1_m0fa618fc454a3be3 -> arg0_mc3ef6cec0ef52aa7.put("listener", arg1_m0fa618fc454a3be3));
      arg0_mc3ef6cec0ef52aa7.putLong("DuplicationCooldown", this.duplicationCooldown);
      arg0_mc3ef6cec0ef52aa7.putBoolean("CanDuplicate", this.canDuplicate());
   }

   @Override
   public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> arg0_m4187681c440c3d10) {
      if (this.level() instanceof ServerLevel local2_1_m4187681c440c3d10) {
         arg0_m4187681c440c3d10.accept(this.dynamicVibrationListener, local2_1_m4187681c440c3d10);
         arg0_m4187681c440c3d10.accept(this.dynamicJukeboxListener, local2_1_m4187681c440c3d10);
      }
   }

   private void spawnHeartParticle() {
      double local1_1_mbf4c7eaf94f880d6 = this.random.nextGaussian() * 0.02;
      double local3_2_mbf4c7eaf94f880d6 = this.random.nextGaussian() * 0.02;
      double local5_3_mbf4c7eaf94f880d6 = this.random.nextGaussian() * 0.02;
      this.level()
         .addParticle(
            ParticleTypes.HEART,
            this.getRandomX(1.0),
            this.getRandomY() + 0.5,
            this.getRandomZ(1.0),
            local1_1_mbf4c7eaf94f880d6,
            local3_2_mbf4c7eaf94f880d6,
            local5_3_mbf4c7eaf94f880d6
         );
   }

   @Override
   public boolean equipmentHasChanged(ItemStack arg0_m22ffd45dbee0c9da, ItemStack arg1_m22ffd45dbee0c9da) {
      return !this.allayConsidersItemEqual(arg0_m22ffd45dbee0c9da, arg1_m22ffd45dbee0c9da);
   }

   @Override
   public Brain<Allay> getBrain() {
      return (Brain<Allay>)super.getBrain();
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.holdingItemAnimationTicks0 = this.holdingItemAnimationTicks;
         if (this.hasItemInHand()) {
            this.holdingItemAnimationTicks = Mth.clamp(this.holdingItemAnimationTicks + 1.0F, 0.0F, 5.0F);
         } else {
            this.holdingItemAnimationTicks = Mth.clamp(this.holdingItemAnimationTicks - 1.0F, 0.0F, 5.0F);
         }

         if (this.isDancing()) {
            this.dancingAnimationTicks++;
            this.spinningAnimationTicks0 = this.spinningAnimationTicks;
            if (this.isSpinning()) {
               this.spinningAnimationTicks++;
            } else {
               this.spinningAnimationTicks--;
            }

            this.spinningAnimationTicks = Mth.clamp(this.spinningAnimationTicks, 0.0F, 15.0F);
         } else {
            this.dancingAnimationTicks = 0.0F;
            this.spinningAnimationTicks = 0.0F;
            this.spinningAnimationTicks0 = 0.0F;
         }
      } else {
         VibrationSystem.Ticker.tick(this.level(), this.vibrationData, this.vibrationUser);
         if (this.isPanicking()) {
            this.setDancing(false);
         }
      }
   }

   private void resetDuplicationCooldown() {
      this.duplicationCooldown = 6000L;
      this.entityData.set(DATA_CAN_DUPLICATE, false);
   }

   @Override
   protected void pickUpItem(ServerLevel arg0_m2b98105b1388a36d, ItemEntity arg1_m2b98105b1388a36d) {
      InventoryCarrier.pickUpItem(arg0_m2b98105b1388a36d, this, this, arg1_m2b98105b1388a36d);
   }

   @Override
   protected float getSoundVolume() {
      return 0.4F;
   }

   @Override
   protected boolean shouldStayCloseToLeashHolder() {
      return false;
   }

   @Override
   public SimpleContainer getInventory() {
      return this.inventory;
   }

   @Override
   public boolean wantsToPickUp(ServerLevel arg0_mba457f36f4ed42f3, ItemStack arg1_mba457f36f4ed42f3) {
      ItemStack local3_1_mba457f36f4ed42f3 = this.getItemInHand(InteractionHand.MAIN_HAND);
      return !local3_1_mba457f36f4ed42f3.isEmpty()
         && arg0_mba457f36f4ed42f3.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
         && this.inventory.canAddItem(arg1_mba457f36f4ed42f3)
         && this.allayConsidersItemEqual(local3_1_mba457f36f4ed42f3, arg1_mba457f36f4ed42f3);
   }

   @Override
   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_m0b56b1956c882e9f) {
      return false;
   }

   @Override
   protected Vec3i getPickupReach() {
      return ITEM_PICKUP_REACH;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_mab423b7dd53ef379) {
      FlyingPathNavigation local2_1_mab423b7dd53ef379 = new FlyingPathNavigation(this, arg0_mab423b7dd53ef379);
      local2_1_mab423b7dd53ef379.setCanOpenDoors(false);
      local2_1_mab423b7dd53ef379.setCanFloat(true);
      local2_1_mab423b7dd53ef379.setRequiredPathLength(48.0F);
      return local2_1_mab423b7dd53ef379;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_md0882a0eda456bc3) {
      return false;
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_medf3497d0a9ad334) {
      return AllayAi.makeBrain(this.brainProvider().makeBrain(arg0_medf3497d0a9ad334));
   }

   public void setJukeboxPlaying(BlockPos arg0_mc8dd5b2f6e0d4c1b, boolean arg1_mc8dd5b2f6e0d4c1b) {
      if (arg1_mc8dd5b2f6e0d4c1b) {
         if (!this.isDancing()) {
            this.jukeboxPos = arg0_mc8dd5b2f6e0d4c1b;
            this.setDancing(true);
         }
      } else if (arg0_mc8dd5b2f6e0d4c1b.equals(this.jukeboxPos) || this.jukeboxPos == null) {
         this.jukeboxPos = null;
         this.setDancing(false);
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.hasItemInSlot(EquipmentSlot.MAINHAND) ? SoundEvents.ALLAY_AMBIENT_WITH_ITEM : SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
   }

   public boolean hasItemInHand() {
      return !this.getItemInHand(InteractionHand.MAIN_HAND).isEmpty();
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mfa22f702f73dd2dd, DamageSource arg1_mfa22f702f73dd2dd, float arg2_mfa22f702f73dd2dd) {
      return this.isLikedPlayer(arg1_mfa22f702f73dd2dd.getEntity())
         ? false
         : super.hurtServer(arg0_mfa22f702f73dd2dd, arg1_mfa22f702f73dd2dd, arg2_mfa22f702f73dd2dd);
   }

   private boolean isLikedPlayer(@Nullable Entity arg0_m8eb1700eebfe9f5d) {
      if (!(arg0_m8eb1700eebfe9f5d instanceof Player local2_1_m8eb1700eebfe9f5d)) {
         return false;
      } else {
         Optional<UUID> local3_4_m8eb1700eebfe9f5d = this.getBrain().getMemory(MemoryModuleType.LIKED_PLAYER);
         return local3_4_m8eb1700eebfe9f5d.isPresent() && local2_1_m8eb1700eebfe9f5d.getUUID().equals(local3_4_m8eb1700eebfe9f5d.get());
      }
   }

   @Override
   public boolean canPickUpLoot() {
      return !this.isOnPickupCooldown() && this.hasItemInHand();
   }

   private boolean canDuplicate() {
      return this.entityData.get(DATA_CAN_DUPLICATE);
   }

   private boolean allayConsidersItemEqual(ItemStack arg0_m58f21f08fb568850, ItemStack arg1_m58f21f08fb568850) {
      return ItemStack.isSameItem(arg0_m58f21f08fb568850, arg1_m58f21f08fb568850) && !this.hasNonMatchingPotion(arg0_m58f21f08fb568850, arg1_m58f21f08fb568850);
   }

   public boolean isDancing() {
      return this.entityData.get(DATA_DANCING);
   }

   @Override
   public VibrationSystem.Data getVibrationData() {
      return this.vibrationData;
   }

   @Override
   protected void dropEquipment(ServerLevel arg0_mf7e3686999d94dc9) {
      super.dropEquipment(arg0_mf7e3686999d94dc9);
      this.inventory.removeAllItems().forEach(arg1_me4011958459b3549 -> this.spawnAtLocation(arg0_mf7e3686999d94dc9, arg1_me4011958459b3549));
      ItemStack local2_1_mf7e3686999d94dc9 = this.getItemBySlot(EquipmentSlot.MAINHAND);
      if (!local2_1_mf7e3686999d94dc9.isEmpty() && !EnchantmentHelper.has(local2_1_mf7e3686999d94dc9, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
         this.spawnAtLocation(arg0_mf7e3686999d94dc9, local2_1_mf7e3686999d94dc9);
         this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      }
   }

   class JukeboxListener implements GameEventListener {
      private final PositionSource listenerSource;
      private final int listenerRadius;

      @Override
      public boolean handleGameEvent(
         ServerLevel arg0_mf198698c781e33a0, Holder<GameEvent> arg1_mf198698c781e33a0, GameEvent.Context arg2_mf198698c781e33a0, Vec3 arg3_mf198698c781e33a0
      ) {
         if (arg1_mf198698c781e33a0.is(GameEvent.JUKEBOX_PLAY)) {
            Allay.this.setJukeboxPlaying(BlockPos.containing(arg3_mf198698c781e33a0), true);
            return true;
         } else if (arg1_mf198698c781e33a0.is(GameEvent.JUKEBOX_STOP_PLAY)) {
            Allay.this.setJukeboxPlaying(BlockPos.containing(arg3_mf198698c781e33a0), false);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public PositionSource getListenerSource() {
         return this.listenerSource;
      }

      public JukeboxListener(PositionSource arg1_m333884e0158798bc, int arg2_m333884e0158798bc) {
         this.listenerSource = arg1_m333884e0158798bc;
         this.listenerRadius = arg2_m333884e0158798bc;
      }

      @Override
      public int getListenerRadius() {
         return this.listenerRadius;
      }
   }

   class VibrationUser implements VibrationSystem.User {
      private static final int VIBRATION_EVENT_LISTENER_RANGE = 16;
      private final PositionSource positionSource = new EntityPositionSource(Allay.this, Allay.this.getEyeHeight());

      @Override
      public int getListenerRadius() {
         return 16;
      }

      @Override
      public PositionSource getPositionSource() {
         return this.positionSource;
      }

      @Override
      public TagKey<GameEvent> getListenableEvents() {
         return GameEventTags.ALLAY_CAN_LISTEN;
      }

      @Override
      public void onReceiveVibration(
         ServerLevel arg0_mdb139c2a9dfd4bb2,
         BlockPos arg1_mdb139c2a9dfd4bb2,
         Holder<GameEvent> arg2_mdb139c2a9dfd4bb2,
         @Nullable Entity arg3_mdb139c2a9dfd4bb2,
         @Nullable Entity arg4_mdb139c2a9dfd4bb2,
         float arg5_mdb139c2a9dfd4bb2
      ) {
         if (arg2_mdb139c2a9dfd4bb2.is(GameEvent.NOTE_BLOCK_PLAY)) {
            AllayAi.hearNoteblock(Allay.this, new BlockPos(arg1_mdb139c2a9dfd4bb2));
         }
      }

      @Override
      public boolean canReceiveVibration(
         ServerLevel arg0_mfd91fd9a8cd2d645,
         BlockPos arg1_mfd91fd9a8cd2d645,
         Holder<GameEvent> arg2_mfd91fd9a8cd2d645,
         GameEvent.Context arg3_mfd91fd9a8cd2d645
      ) {
         if (Allay.this.isNoAi()) {
            return false;
         }

         Optional<GlobalPos> local5_2_mfd91fd9a8cd2d645 = Allay.this.getBrain().getMemory(MemoryModuleType.LIKED_NOTEBLOCK_POSITION);
         if (local5_2_mfd91fd9a8cd2d645.isEmpty()) {
            return true;
         }

         GlobalPos local6_4_mfd91fd9a8cd2d645 = local5_2_mfd91fd9a8cd2d645.get();
         return local6_4_mfd91fd9a8cd2d645.isCloseEnough(arg0_mfd91fd9a8cd2d645.dimension(), Allay.this.blockPosition(), 1024)
            && local6_4_mfd91fd9a8cd2d645.pos().equals(arg1_mfd91fd9a8cd2d645);
      }
   }
}

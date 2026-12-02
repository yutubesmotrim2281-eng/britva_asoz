package net.minecraft.world.entity.player;

import britva.client.BritvaClient;
import britva.client.event.impl.MovementRotationEvent;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.math.IntMath;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.Team;
import org.slf4j.Logger;

public abstract class Player extends LivingEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final HumanoidArm DEFAULT_MAIN_HAND = HumanoidArm.RIGHT;
   public static final int DEFAULT_MODEL_CUSTOMIZATION = 0;
   public static final int MAX_HEALTH = 20;
   public static final int SLEEP_DURATION = 100;
   public static final int WAKE_UP_DURATION = 10;
   public static final int ENDER_SLOT_OFFSET = 200;
   public static final int HELD_ITEM_SLOT = 499;
   public static final int CRAFTING_SLOT_OFFSET = 500;
   public static final float DEFAULT_BLOCK_INTERACTION_RANGE = 4.5F;
   public static final float DEFAULT_ENTITY_INTERACTION_RANGE = 3.0F;
   public static final float CROUCH_BB_HEIGHT = 1.5F;
   public static final float SWIMMING_BB_WIDTH = 0.6F;
   public static final float SWIMMING_BB_HEIGHT = 0.6F;
   public static final float DEFAULT_EYE_HEIGHT = 1.62F;
   private static final int CURRENT_IMPULSE_CONTEXT_RESET_GRACE_TIME_TICKS = 40;
   public static final Vec3 DEFAULT_VEHICLE_ATTACHMENT = new Vec3(0.0, 0.6, 0.0);
   public static final EntityDimensions STANDING_DIMENSIONS = EntityDimensions.scalable(0.6F, 1.8F)
      .withEyeHeight(1.62F)
      .withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, DEFAULT_VEHICLE_ATTACHMENT));
   private static final Map<Pose, EntityDimensions> POSES = ImmutableMap.<Pose, EntityDimensions>builder()
      .put(Pose.STANDING, STANDING_DIMENSIONS)
      .put(Pose.SLEEPING, SLEEPING_DIMENSIONS)
      .put(Pose.FALL_FLYING, EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F))
      .put(Pose.SWIMMING, EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F))
      .put(Pose.SPIN_ATTACK, EntityDimensions.scalable(0.6F, 0.6F).withEyeHeight(0.4F))
      .put(
         Pose.CROUCHING,
         EntityDimensions.scalable(0.6F, 1.5F)
            .withEyeHeight(1.27F)
            .withAttachments(EntityAttachments.builder().attach(EntityAttachment.VEHICLE, DEFAULT_VEHICLE_ATTACHMENT))
      )
      .put(Pose.DYING, EntityDimensions.fixed(0.2F, 0.2F).withEyeHeight(1.62F))
      .build();
   private static final EntityDataAccessor<Float> DATA_PLAYER_ABSORPTION_ID = SynchedEntityData.defineId(Player.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_SCORE_ID = SynchedEntityData.defineId(Player.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Byte> DATA_PLAYER_MODE_CUSTOMISATION = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BYTE);
   protected static final EntityDataAccessor<Byte> DATA_PLAYER_MAIN_HAND = SynchedEntityData.defineId(Player.class, EntityDataSerializers.BYTE);
   protected static final EntityDataAccessor<CompoundTag> DATA_SHOULDER_LEFT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.COMPOUND_TAG);
   protected static final EntityDataAccessor<CompoundTag> DATA_SHOULDER_RIGHT = SynchedEntityData.defineId(Player.class, EntityDataSerializers.COMPOUND_TAG);
   public static final int CLIENT_LOADED_TIMEOUT_TIME = 60;
   private long timeEntitySatOnShoulder;
   final Inventory inventory = new Inventory(this);
   protected PlayerEnderChestContainer enderChestInventory = new PlayerEnderChestContainer();
   public final InventoryMenu inventoryMenu;
   public AbstractContainerMenu containerMenu;
   protected FoodData foodData = new FoodData();
   protected int jumpTriggerTime;
   private boolean clientLoaded = false;
   protected int clientLoadedTimeoutTimer = 60;
   public float oBob;
   public float bob;
   public int takeXpDelay;
   public double xCloakO;
   public double yCloakO;
   public double zCloakO;
   public double xCloak;
   public double yCloak;
   public double zCloak;
   private int sleepCounter;
   protected boolean wasUnderwater;
   private final Abilities abilities = new Abilities();
   public int experienceLevel;
   public int totalExperience;
   public float experienceProgress;
   protected int enchantmentSeed;
   protected final float defaultFlySpeed = 0.02F;
   private int lastLevelUpTime;
   private final GameProfile gameProfile;
   private boolean reducedDebugInfo;
   private ItemStack lastItemInMainHand = ItemStack.EMPTY;
   private final ItemCooldowns cooldowns = this.createItemCooldowns();
   private Optional<GlobalPos> lastDeathLocation = Optional.empty();
   @Nullable
   public FishingHook fishing;
   protected float hurtDir;
   @Nullable
   public Vec3 currentImpulseImpactPos;
   @Nullable
   public Entity currentExplosionCause;
   private boolean ignoreFallDamageFromCurrentImpulse;
   private int currentImpulseContextResetGraceTime;

   @Override
   protected void serverAiStep() {
      super.serverAiStep();
      this.updateSwingTime();
      this.yHeadRot = this.getYRot();
   }

   @Override
   public float getAbsorptionAmount() {
      return this.getEntityData().get(DATA_PLAYER_ABSORPTION_ID);
   }

   public void startAutoSpinAttack(int arg0_m30a00bd170fb2002, float arg1_m30a00bd170fb2002, ItemStack arg2_m30a00bd170fb2002) {
      this.autoSpinAttackTicks = arg0_m30a00bd170fb2002;
      this.autoSpinAttackDmg = arg1_m30a00bd170fb2002;
      this.autoSpinAttackItemStack = arg2_m30a00bd170fb2002;
      if (!this.level().isClientSide) {
         this.removeEntitiesOnShoulder();
         this.setLivingEntityFlag(4, true);
      }
   }

   public CompoundTag getShoulderEntityLeft() {
      return this.entityData.get(DATA_SHOULDER_LEFT);
   }

   public boolean addItem(ItemStack arg0_m538d5f591484e6a3) {
      return this.inventory.add(arg0_m538d5f591484e6a3);
   }

   public void sweepAttack() {
      double local1_1_mfa3d8780c569d5e3 = -Mth.sin(this.getYRot() * (float) (Math.PI / 180.0));
      double local3_2_mfa3d8780c569d5e3 = Mth.cos(this.getYRot() * (float) (Math.PI / 180.0));
      if (this.level() instanceof ServerLevel) {
         ((ServerLevel)this.level())
            .sendParticles(
               ParticleTypes.SWEEP_ATTACK,
               this.getX() + local1_1_mfa3d8780c569d5e3,
               this.getY(0.5),
               this.getZ() + local3_2_mfa3d8780c569d5e3,
               0,
               local1_1_mfa3d8780c569d5e3,
               0.0,
               local3_2_mfa3d8780c569d5e3,
               0.0
            );
      }
   }

   @Override
   public void setItemSlot(EquipmentSlot arg0_m9d3599d8546abb2a, ItemStack arg1_m9d3599d8546abb2a) {
      this.verifyEquippedItem(arg1_m9d3599d8546abb2a);
      if (arg0_m9d3599d8546abb2a == EquipmentSlot.MAINHAND) {
         this.onEquipItem(arg0_m9d3599d8546abb2a, this.inventory.items.set(this.inventory.selected, arg1_m9d3599d8546abb2a), arg1_m9d3599d8546abb2a);
      } else if (arg0_m9d3599d8546abb2a == EquipmentSlot.OFFHAND) {
         this.onEquipItem(arg0_m9d3599d8546abb2a, this.inventory.offhand.set(0, arg1_m9d3599d8546abb2a), arg1_m9d3599d8546abb2a);
      } else if (arg0_m9d3599d8546abb2a.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
         this.onEquipItem(arg0_m9d3599d8546abb2a, this.inventory.armor.set(arg0_m9d3599d8546abb2a.getIndex(), arg1_m9d3599d8546abb2a), arg1_m9d3599d8546abb2a);
      }
   }

   protected void setShoulderEntityRight(CompoundTag arg0_m6605c16342fd35ff) {
      this.entityData.set(DATA_SHOULDER_RIGHT, arg0_m6605c16342fd35ff);
   }

   public void setClientLoaded(boolean arg0_medbe348397dc3599) {
      this.clientLoaded = arg0_medbe348397dc3599;
      if (!this.clientLoaded) {
         this.clientLoadedTimeoutTimer = 60;
      }
   }

   @Override
   public Iterable<ItemStack> getHandSlots() {
      return Lists.newArrayList(this.getMainHandItem(), this.getOffhandItem());
   }

   public CompoundTag getShoulderEntityRight() {
      return this.entityData.get(DATA_SHOULDER_RIGHT);
   }

   public void openJigsawBlock(JigsawBlockEntity arg0_m77ad7327245d5ad8) {
   }

   @Override
   public void rideTick() {
      if (!this.level().isClientSide && this.wantsToStopRiding() && this.isPassenger()) {
         this.stopRiding();
         this.setShiftKeyDown(false);
      } else {
         super.rideTick();
         this.oBob = this.bob;
         this.bob = 0.0F;
      }
   }

   protected boolean wantsToStopRiding() {
      return this.isShiftKeyDown();
   }

   @Override
   public void aiStep() {
      if (this.jumpTriggerTime > 0) {
         this.jumpTriggerTime--;
      }

      this.tickRegeneration();
      this.inventory.tick();
      this.oBob = this.bob;
      if (this.abilities.flying && !this.isPassenger()) {
         this.resetFallDistance();
      }

      super.aiStep();
      this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED));
      float local1_3_mafb265a95bd214bf;
      if (this.onGround() && !this.isDeadOrDying() && !this.isSwimming()) {
         local1_3_mafb265a95bd214bf = Math.min(0.1F, (float)this.getDeltaMovement().horizontalDistance());
      } else {
         local1_3_mafb265a95bd214bf = 0.0F;
      }

      this.bob = this.bob + (local1_3_mafb265a95bd214bf - this.bob) * 0.4F;
      if (this.getHealth() > 0.0F && !this.isSpectator()) {
         AABB local2_6_mafb265a95bd214bf;
         if (this.isPassenger() && !this.getVehicle().isRemoved()) {
            local2_6_mafb265a95bd214bf = this.getBoundingBox().minmax(this.getVehicle().getBoundingBox()).inflate(1.0, 0.0, 1.0);
         } else {
            local2_6_mafb265a95bd214bf = this.getBoundingBox().inflate(1.0, 0.5, 1.0);
         }

         List<Entity> local3_9_mafb265a95bd214bf = this.level().getEntities(this, local2_6_mafb265a95bd214bf);
         List<Entity> local4_10_mafb265a95bd214bf = Lists.newArrayList();

         for (Entity local6_12_mafb265a95bd214bf : local3_9_mafb265a95bd214bf) {
            if (local6_12_mafb265a95bd214bf.getType() == EntityType.EXPERIENCE_ORB) {
               local4_10_mafb265a95bd214bf.add(local6_12_mafb265a95bd214bf);
            } else if (!local6_12_mafb265a95bd214bf.isRemoved()) {
               this.touch(local6_12_mafb265a95bd214bf);
            }
         }

         if (!local4_10_mafb265a95bd214bf.isEmpty()) {
            this.touch(Util.getRandom(local4_10_mafb265a95bd214bf, this.random));
         }
      }

      this.playShoulderEntityAmbientSound(this.getShoulderEntityLeft());
      this.playShoulderEntityAmbientSound(this.getShoulderEntityRight());
      if (!this.level().isClientSide && (this.fallDistance > 0.5F || this.isInWater()) || this.abilities.flying || this.isSleeping() || this.isInPowderSnow) {
         this.removeEntitiesOnShoulder();
      }
   }

   public void awardStat(ResourceLocation arg0_m107cf119f996d349, int arg1_m107cf119f996d349) {
      this.awardStat(Stats.CUSTOM.get(arg0_m107cf119f996d349), arg1_m107cf119f996d349);
   }

   public Either<Player.BedSleepingProblem, Unit> startSleepInBed(BlockPos arg0_mf4681ea7c1ad0369) {
      this.startSleeping(arg0_mf4681ea7c1ad0369);
      this.sleepCounter = 0;
      return Either.right(Unit.INSTANCE);
   }

   public boolean setEntityOnShoulder(CompoundTag arg0_m161adff471b7cf96) {
      if (this.isPassenger() || !this.onGround() || this.isInWater() || this.isInPowderSnow) {
         return false;
      } else if (this.getShoulderEntityLeft().isEmpty()) {
         this.setShoulderEntityLeft(arg0_m161adff471b7cf96);
         this.timeEntitySatOnShoulder = this.level().getGameTime();
         return true;
      } else if (this.getShoulderEntityRight().isEmpty()) {
         this.setShoulderEntityRight(arg0_m161adff471b7cf96);
         this.timeEntitySatOnShoulder = this.level().getGameTime();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_mda4e1cc2a4ff9444) {
      return POSES.getOrDefault(arg0_mda4e1cc2a4ff9444, STANDING_DIMENSIONS);
   }

   protected ItemCooldowns createItemCooldowns() {
      return new ItemCooldowns();
   }

   public void setLastDeathLocation(Optional<GlobalPos> arg0_m4daad5e15785cb15) {
      this.lastDeathLocation = arg0_m4daad5e15785cb15;
   }

   public boolean canInteractWithBlock(BlockPos arg0_m5799007129a098cd, double arg1_m5799007129a098cd) {
      double local4_1_m5799007129a098cd = this.blockInteractionRange() + arg1_m5799007129a098cd;
      return new AABB(arg0_m5799007129a098cd).distanceToSqr(this.getEyePosition()) < local4_1_m5799007129a098cd * local4_1_m5799007129a098cd;
   }

   @Override
   public boolean isPushedByFluid() {
      return !this.abilities.flying;
   }

   private MutableComponent decorateDisplayNameComponent(MutableComponent arg0_m49906cb616fa443f) {
      String local2_1_m49906cb616fa443f = this.getGameProfile().getName();
      return arg0_m49906cb616fa443f.withStyle(
         arg1_me5a270b04e2507a2 -> arg1_me5a270b04e2507a2.withClickEvent(
               new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tell " + local2_1_m49906cb616fa443f + " ")
            )
            .withHoverEvent(this.createHoverEvent())
            .withInsertion(local2_1_m49906cb616fa443f)
      );
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public void tryResetCurrentImpulseContext() {
      if (this.currentImpulseContextResetGraceTime == 0) {
         this.resetCurrentImpulseContext();
      }
   }

   @Override
   public void handleEntityEvent(byte arg0_m52713ed4ff633a4e) {
      if (arg0_m52713ed4ff633a4e == 9) {
         this.completeUsingItem();
      } else if (arg0_m52713ed4ff633a4e == 23) {
         this.reducedDebugInfo = false;
      } else if (arg0_m52713ed4ff633a4e == 22) {
         this.reducedDebugInfo = true;
      } else {
         super.handleEntityEvent(arg0_m52713ed4ff633a4e);
      }
   }

   public InteractionResult interactOn(Entity arg0_m95e2cd78caf42689, InteractionHand arg1_m95e2cd78caf42689) {
      if (this.isSpectator()) {
         if (arg0_m95e2cd78caf42689 instanceof MenuProvider) {
            this.openMenu((MenuProvider)arg0_m95e2cd78caf42689);
         }

         return InteractionResult.PASS;
      } else {
         ItemStack local3_3_m95e2cd78caf42689 = this.getItemInHand(arg1_m95e2cd78caf42689);
         ItemStack local4_4_m95e2cd78caf42689 = local3_3_m95e2cd78caf42689.copy();
         InteractionResult local5_5_m95e2cd78caf42689 = arg0_m95e2cd78caf42689.interact(this, arg1_m95e2cd78caf42689);
         if (local5_5_m95e2cd78caf42689.consumesAction()) {
            if (this.abilities.instabuild
               && local3_3_m95e2cd78caf42689 == this.getItemInHand(arg1_m95e2cd78caf42689)
               && local3_3_m95e2cd78caf42689.getCount() < local4_4_m95e2cd78caf42689.getCount()) {
               local3_3_m95e2cd78caf42689.setCount(local4_4_m95e2cd78caf42689.getCount());
            }

            return local5_5_m95e2cd78caf42689;
         } else {
            if (!local3_3_m95e2cd78caf42689.isEmpty() && arg0_m95e2cd78caf42689 instanceof LivingEntity) {
               if (this.abilities.instabuild) {
                  local3_3_m95e2cd78caf42689 = local4_4_m95e2cd78caf42689;
               }

               InteractionResult local6_9_m95e2cd78caf42689 = local3_3_m95e2cd78caf42689.interactLivingEntity(
                  this, (LivingEntity)arg0_m95e2cd78caf42689, arg1_m95e2cd78caf42689
               );
               if (local6_9_m95e2cd78caf42689.consumesAction()) {
                  this.level().gameEvent(GameEvent.ENTITY_INTERACT, arg0_m95e2cd78caf42689.position(), GameEvent.Context.of(this));
                  if (local3_3_m95e2cd78caf42689.isEmpty() && !this.abilities.instabuild) {
                     this.setItemInHand(arg1_m95e2cd78caf42689, ItemStack.EMPTY);
                  }

                  return local6_9_m95e2cd78caf42689;
               }
            }

            return InteractionResult.PASS;
         }
      }
   }

   @Override
   public ItemStack getProjectile(ItemStack arg0_m8e32bec0d40d1c62) {
      if (!(arg0_m8e32bec0d40d1c62.getItem() instanceof ProjectileWeaponItem)) {
         return ItemStack.EMPTY;
      }

      Predicate<ItemStack> local2_2_m8e32bec0d40d1c62 = ((ProjectileWeaponItem)arg0_m8e32bec0d40d1c62.getItem()).getSupportedHeldProjectiles();
      ItemStack local3_3_m8e32bec0d40d1c62 = ProjectileWeaponItem.getHeldProjectile(this, local2_2_m8e32bec0d40d1c62);
      if (!local3_3_m8e32bec0d40d1c62.isEmpty()) {
         return local3_3_m8e32bec0d40d1c62;
      }

      local2_2_m8e32bec0d40d1c62 = ((ProjectileWeaponItem)arg0_m8e32bec0d40d1c62.getItem()).getAllSupportedProjectiles();

      for (int local4_5_m8e32bec0d40d1c62 = 0; local4_5_m8e32bec0d40d1c62 < this.inventory.getContainerSize(); local4_5_m8e32bec0d40d1c62++) {
         ItemStack local5_6_m8e32bec0d40d1c62 = this.inventory.getItem(local4_5_m8e32bec0d40d1c62);
         if (local2_2_m8e32bec0d40d1c62.test(local5_6_m8e32bec0d40d1c62)) {
            return local5_6_m8e32bec0d40d1c62;
         }
      }

      return this.abilities.instabuild ? new ItemStack(Items.ARROW) : ItemStack.EMPTY;
   }

   public void triggerRecipeCrafted(RecipeHolder<?> arg0_mb85a3d2869558bdf, List<ItemStack> arg1_mb85a3d2869558bdf) {
   }

   public boolean mayBuild() {
      return this.abilities.mayBuild;
   }

   protected boolean updateIsUnderwater() {
      this.wasUnderwater = this.isEyeInFluid(FluidTags.WATER);
      return this.wasUnderwater;
   }

   public void causeFoodExhaustion(float arg0_m34dd353d6913f070) {
      if (!this.abilities.invulnerable && !this.level().isClientSide) {
         this.foodData.addExhaustion(arg0_m34dd353d6913f070);
      }
   }

   public double entityInteractionRange() {
      return this.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
   }

   private boolean canFallAtLeast(double arg0_md5ff41ead93d2f88, double arg1_md5ff41ead93d2f88, float arg2_md5ff41ead93d2f88) {
      AABB local6_1_md5ff41ead93d2f88 = this.getBoundingBox();
      return this.level()
         .noCollision(
            this,
            new AABB(
               local6_1_md5ff41ead93d2f88.minX + arg0_md5ff41ead93d2f88,
               local6_1_md5ff41ead93d2f88.minY - arg2_md5ff41ead93d2f88 - 1.0E-5F,
               local6_1_md5ff41ead93d2f88.minZ + arg1_md5ff41ead93d2f88,
               local6_1_md5ff41ead93d2f88.maxX + arg0_md5ff41ead93d2f88,
               local6_1_md5ff41ead93d2f88.minY,
               local6_1_md5ff41ead93d2f88.maxZ + arg1_md5ff41ead93d2f88
            )
         );
   }

   public boolean canDropItems() {
      return true;
   }

   @Override
   public boolean hasInfiniteMaterials() {
      return this.abilities.instabuild;
   }

   public boolean isModelPartShown(PlayerModelPart arg0_m77856f19845100f0) {
      return (this.getEntityData().get(DATA_PLAYER_MODE_CUSTOMISATION) & arg0_m77856f19845100f0.getMask()) == arg0_m77856f19845100f0.getMask();
   }

   private boolean isEquipped(Item arg0_mf6f9398d3c961281) {
      for (EquipmentSlot local3_2_mf6f9398d3c961281 : EquipmentSlot.VALUES) {
         ItemStack local4_3_mf6f9398d3c961281 = this.getItemBySlot(local3_2_mf6f9398d3c961281);
         Equippable local5_4_mf6f9398d3c961281 = local4_3_mf6f9398d3c961281.get(DataComponents.EQUIPPABLE);
         if (local4_3_mf6f9398d3c961281.is(arg0_mf6f9398d3c961281)
            && local5_4_mf6f9398d3c961281 != null
            && local5_4_mf6f9398d3c961281.slot() == local3_2_mf6f9398d3c961281) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m32237e0a07dee904) {
      super.addAdditionalSaveData(arg0_m32237e0a07dee904);
      NbtUtils.addCurrentDataVersion(arg0_m32237e0a07dee904);
      arg0_m32237e0a07dee904.put("Inventory", this.inventory.save(new ListTag()));
      arg0_m32237e0a07dee904.putInt("SelectedItemSlot", this.inventory.selected);
      arg0_m32237e0a07dee904.putShort("SleepTimer", (short)this.sleepCounter);
      arg0_m32237e0a07dee904.putFloat("XpP", this.experienceProgress);
      arg0_m32237e0a07dee904.putInt("XpLevel", this.experienceLevel);
      arg0_m32237e0a07dee904.putInt("XpTotal", this.totalExperience);
      arg0_m32237e0a07dee904.putInt("XpSeed", this.enchantmentSeed);
      arg0_m32237e0a07dee904.putInt("Score", this.getScore());
      this.foodData.addAdditionalSaveData(arg0_m32237e0a07dee904);
      this.abilities.addSaveData(arg0_m32237e0a07dee904);
      arg0_m32237e0a07dee904.put("EnderItems", this.enderChestInventory.createTag(this.registryAccess()));
      if (!this.getShoulderEntityLeft().isEmpty()) {
         arg0_m32237e0a07dee904.put("ShoulderEntityLeft", this.getShoulderEntityLeft());
      }

      if (!this.getShoulderEntityRight().isEmpty()) {
         arg0_m32237e0a07dee904.put("ShoulderEntityRight", this.getShoulderEntityRight());
      }

      this.getLastDeathLocation()
         .flatMap(arg0_mb224e262362c6cb8 -> GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, arg0_mb224e262362c6cb8).resultOrPartial(LOGGER::error))
         .ifPresent(arg1_m35f3295fd2f50638 -> arg0_m32237e0a07dee904.put("LastDeathLocation", arg1_m35f3295fd2f50638));
      if (this.currentImpulseImpactPos != null) {
         arg0_m32237e0a07dee904.put("current_explosion_impact_pos", Vec3.CODEC.encodeStart(NbtOps.INSTANCE, this.currentImpulseImpactPos).getOrThrow());
      }

      arg0_m32237e0a07dee904.putBoolean("ignore_fall_damage_from_current_explosion", this.ignoreFallDamageFromCurrentImpulse);
      arg0_m32237e0a07dee904.putInt("current_impulse_context_reset_grace_time", this.currentImpulseContextResetGraceTime);
   }

   @Override
   protected SoundEvent getSwimSplashSound() {
      return SoundEvents.PLAYER_SPLASH;
   }

   @Override
   public ImmutableList<Pose> getDismountPoses() {
      return ImmutableList.of(Pose.STANDING, Pose.CROUCHING, Pose.SWIMMING);
   }

   public float getCurrentItemAttackStrengthDelay() {
      return (float)(1.0 / this.getAttributeValue(Attributes.ATTACK_SPEED) * 20.0);
   }

   public Scoreboard getScoreboard() {
      return this.level().getScoreboard();
   }

   protected boolean freeAt(BlockPos arg0_m1849e03a1eb97af7) {
      return !this.level().getBlockState(arg0_m1849e03a1eb97af7).isSuffocating(this.level(), arg0_m1849e03a1eb97af7);
   }

   public Player(Level arg0_ma8d7135a37f8a7e7, BlockPos arg1_ma8d7135a37f8a7e7, float arg2_ma8d7135a37f8a7e7, GameProfile arg3_ma8d7135a37f8a7e7) {
      super(EntityType.PLAYER, arg0_ma8d7135a37f8a7e7);
      this.setUUID(arg3_ma8d7135a37f8a7e7.getId());
      this.gameProfile = arg3_ma8d7135a37f8a7e7;
      this.inventoryMenu = new InventoryMenu(this.inventory, !arg0_ma8d7135a37f8a7e7.isClientSide, this);
      this.containerMenu = this.inventoryMenu;
      this.moveTo(arg1_ma8d7135a37f8a7e7.getX() + 0.5, arg1_ma8d7135a37f8a7e7.getY() + 1, arg1_ma8d7135a37f8a7e7.getZ() + 0.5, arg2_ma8d7135a37f8a7e7, 0.0F);
      this.rotOffs = 180.0F;
   }

   @Override
   public boolean killedEntity(ServerLevel arg0_mbf3e4eb56887faae, LivingEntity arg1_mbf3e4eb56887faae) {
      this.awardStat(Stats.ENTITY_KILLED.get(arg1_mbf3e4eb56887faae.getType()));
      return true;
   }

   @Override
   protected void doAutoAttackOnTouch(LivingEntity arg0_m8bb532f1478f9a03) {
      this.attack(arg0_m8bb532f1478f9a03);
   }

   public void awardStat(Stat<?> arg0_m9427e064f8ce7163, int arg1_m9427e064f8ce7163) {
   }

   @Override
   public boolean onClimbable() {
      return this.abilities.flying ? false : super.onClimbable();
   }

   @Override
   public Component getDisplayName() {
      MutableComponent local1_1_m18bcc5d571995e03 = PlayerTeam.formatNameForTeam(this.getTeam(), this.getName());
      return this.decorateDisplayNameComponent(local1_1_m18bcc5d571995e03);
   }

   @Override
   public boolean canBeSeenAsEnemy() {
      return !this.getAbilities().invulnerable && super.canBeSeenAsEnemy();
   }

   protected void closeContainer() {
      this.containerMenu = this.inventoryMenu;
   }

   public void giveExperiencePoints(int arg0_m7da1760d88228fbc) {
      this.increaseScore(arg0_m7da1760d88228fbc);
      this.experienceProgress = this.experienceProgress + (float)arg0_m7da1760d88228fbc / this.getXpNeededForNextLevel();
      this.totalExperience = Mth.clamp(this.totalExperience + arg0_m7da1760d88228fbc, 0, Integer.MAX_VALUE);

      while (this.experienceProgress < 0.0F) {
         float local2_2_m7da1760d88228fbc = this.experienceProgress * this.getXpNeededForNextLevel();
         if (this.experienceLevel > 0) {
            this.giveExperienceLevels(-1);
            this.experienceProgress = 1.0F + local2_2_m7da1760d88228fbc / this.getXpNeededForNextLevel();
         } else {
            this.giveExperienceLevels(-1);
            this.experienceProgress = 0.0F;
         }
      }

      while (this.experienceProgress >= 1.0F) {
         this.experienceProgress = (this.experienceProgress - 1.0F) * this.getXpNeededForNextLevel();
         this.giveExperienceLevels(1);
         this.experienceProgress = this.experienceProgress / this.getXpNeededForNextLevel();
      }
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_mc7bdb007e6c63c60) {
      return !arg0_mc7bdb007e6c63c60.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY) && !this.isSpectator()
         ? Math.min(this.experienceLevel * 7, 100)
         : 0;
   }

   protected void doCloseContainer() {
   }

   public void giveExperienceLevels(int arg0_m70bf2c445927f98d) {
      this.experienceLevel = IntMath.saturatedAdd(this.experienceLevel, arg0_m70bf2c445927f98d);
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experienceProgress = 0.0F;
         this.totalExperience = 0;
      }

      if (arg0_m70bf2c445927f98d > 0 && this.experienceLevel % 5 == 0 && this.lastLevelUpTime < this.tickCount - 100.0F) {
         float local2_4_m70bf2c445927f98d = this.experienceLevel > 30 ? 1.0F : this.experienceLevel / 30.0F;
         this.level()
            .playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_LEVELUP, this.getSoundSource(), local2_4_m70bf2c445927f98d * 0.75F, 1.0F);
         this.lastLevelUpTime = this.tickCount;
      }
   }

   @Override
   public SlotAccess getSlot(int arg0_mff18fdb8eca52dcf) {
      if (arg0_mff18fdb8eca52dcf == 499) {
         return new SlotAccess() {
            @Override
            public ItemStack get() {
               return Player.this.containerMenu.getCarried();
            }

            @Override
            public boolean set(ItemStack var1) {
               Player.this.containerMenu.setCarried(var1);
               return true;
            }
         };
      }

      final int local2_2_mff18fdb8eca52dcf = arg0_mff18fdb8eca52dcf - 500;
      if (local2_2_mff18fdb8eca52dcf >= 0 && local2_2_mff18fdb8eca52dcf < 4) {
         return new SlotAccess() {
            @Override
            public ItemStack get() {
               return Player.this.inventoryMenu.getCraftSlots().getItem(local2_2_mff18fdb8eca52dcf);
            }

            @Override
            public boolean set(ItemStack var1) {
               Player.this.inventoryMenu.getCraftSlots().setItem(local2_2_mff18fdb8eca52dcf, var1);
               Player.this.inventoryMenu.slotsChanged(Player.this.inventory);
               return true;
            }
         };
      }

      if (arg0_mff18fdb8eca52dcf >= 0 && arg0_mff18fdb8eca52dcf < this.inventory.items.size()) {
         return SlotAccess.forContainer(this.inventory, arg0_mff18fdb8eca52dcf);
      }

      int local3_5_mff18fdb8eca52dcf = arg0_mff18fdb8eca52dcf - 200;
      return local3_5_mff18fdb8eca52dcf >= 0 && local3_5_mff18fdb8eca52dcf < this.enderChestInventory.getContainerSize()
         ? SlotAccess.forContainer(this.enderChestInventory, local3_5_mff18fdb8eca52dcf)
         : super.getSlot(arg0_mff18fdb8eca52dcf);
   }

   @Override
   public void die(DamageSource arg0_mfa32a2d325e64c06) {
      super.die(arg0_mfa32a2d325e64c06);
      this.reapplyPosition();
      if (!this.isSpectator() && this.level() instanceof ServerLevel local2_1_mfa32a2d325e64c06) {
         this.dropAllDeathLoot(local2_1_mfa32a2d325e64c06, arg0_mfa32a2d325e64c06);
      }

      if (arg0_mfa32a2d325e64c06 != null) {
         this.setDeltaMovement(
            -Mth.cos((this.getHurtDir() + this.getYRot()) * (float) (Math.PI / 180.0)) * 0.1F,
            0.1F,
            -Mth.sin((this.getHurtDir() + this.getYRot()) * (float) (Math.PI / 180.0)) * 0.1F
         );
      } else {
         this.setDeltaMovement(0.0, 0.1, 0.0);
      }

      this.awardStat(Stats.DEATHS);
      this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
      this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
      this.clearFire();
      this.setSharedFlagOnFire(false);
      this.setLastDeathLocation(Optional.of(GlobalPos.of(this.level().dimension(), this.blockPosition())));
   }

   public void handleCreativeModeItemDrop(ItemStack arg0_m1ba14d315f75839a) {
   }

   private void playShoulderEntityAmbientSound(@Nullable CompoundTag arg0_m6e1bcb4e0c05ff1b) {
      if (arg0_m6e1bcb4e0c05ff1b != null
         && (!arg0_m6e1bcb4e0c05ff1b.contains("Silent") || !arg0_m6e1bcb4e0c05ff1b.getBoolean("Silent"))
         && this.level().random.nextInt(200) == 0) {
         String local2_2_m6e1bcb4e0c05ff1b = arg0_m6e1bcb4e0c05ff1b.getString("id");
         EntityType.byString(local2_2_m6e1bcb4e0c05ff1b)
            .filter(arg0_m17b69c3d7eea2ee0 -> arg0_m17b69c3d7eea2ee0 == EntityType.PARROT)
            .ifPresent(
               arg0_mc14f7ea4eeaefd43 -> {
                  if (!Parrot.imitateNearbyMobs(this.level(), this)) {
                     this.level()
                        .playSound(
                           null,
                           this.getX(),
                           this.getY(),
                           this.getZ(),
                           Parrot.getAmbient(this.level(), this.level().random),
                           this.getSoundSource(),
                           1.0F,
                           Parrot.getPitch(this.level().random)
                        );
                  }
               }
            );
      }
   }

   @Override
   public Component getName() {
      return Component.literal(this.gameProfile.getName());
   }

   @Nonnull
   @Override
   public ItemStack getWeaponItem() {
      return this.isAutoSpinAttack() && this.autoSpinAttackItemStack != null ? this.autoSpinAttackItemStack : super.getWeaponItem();
   }

   private boolean isAboveGround(float arg0_m6b9eb1c3dad18454) {
      return this.onGround() || this.fallDistance < arg0_m6b9eb1c3dad18454 && !this.canFallAtLeast(0.0, 0.0, arg0_m6b9eb1c3dad18454 - this.fallDistance);
   }

   @Override
   public boolean canBeHitByProjectile() {
      return !this.isSpectator() && super.canBeHitByProjectile();
   }

   public boolean mayUseItemAt(BlockPos arg0_mc5441d3358de440a, Direction arg1_mc5441d3358de440a, ItemStack arg2_mc5441d3358de440a) {
      if (this.abilities.mayBuild) {
         return true;
      }

      BlockPos local4_2_mc5441d3358de440a = arg0_mc5441d3358de440a.relative(arg1_mc5441d3358de440a.getOpposite());
      BlockInWorld local5_3_mc5441d3358de440a = new BlockInWorld(this.level(), local4_2_mc5441d3358de440a, false);
      return arg2_mc5441d3358de440a.canPlaceOnBlockInAdventureMode(local5_3_mc5441d3358de440a);
   }

   public boolean isSleepingLongEnough() {
      return this.isSleeping() && this.sleepCounter >= 100;
   }

   public void openTextEdit(SignBlockEntity arg0_mbff8bd9363c167d5, boolean arg1_mbff8bd9363c167d5) {
   }

   @Override
   public String getScoreboardName() {
      return this.getGameProfile().getName();
   }

   public void stopFallFlying() {
      this.setSharedFlag(7, true);
      this.setSharedFlag(7, false);
   }

   public boolean hasContainerOpen() {
      return this.containerMenu != this.inventoryMenu;
   }

   @Override
   protected float getBlockSpeedFactor() {
      return !this.abilities.flying && !this.isFallFlying() ? super.getBlockSpeedFactor() : 1.0F;
   }

   public void onEnchantmentPerformed(ItemStack arg0_m6cc48c30e76c187e, int arg1_m6cc48c30e76c187e) {
      this.experienceLevel -= arg1_m6cc48c30e76c187e;
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experienceProgress = 0.0F;
         this.totalExperience = 0;
      }

      this.enchantmentSeed = this.random.nextInt();
   }

   @Override
   public boolean causeFallDamage(float arg0_mfce90447e055ad0c, float arg1_mfce90447e055ad0c, DamageSource arg2_mfce90447e055ad0c) {
      if (this.abilities.mayfly) {
         return false;
      }

      if (arg0_mfce90447e055ad0c >= 2.0F) {
         this.awardStat(Stats.FALL_ONE_CM, (int)Math.round(arg0_mfce90447e055ad0c * 100.0));
      }

      boolean local4_5_mfce90447e055ad0c = this.currentImpulseImpactPos != null && this.ignoreFallDamageFromCurrentImpulse;
      float local5_6_mfce90447e055ad0c;
      if (local4_5_mfce90447e055ad0c) {
         local5_6_mfce90447e055ad0c = Math.min(arg0_mfce90447e055ad0c, (float)(this.currentImpulseImpactPos.y - this.getY()));
         boolean local6_9_mfce90447e055ad0c = local5_6_mfce90447e055ad0c <= 0.0F;
         if (local6_9_mfce90447e055ad0c) {
            this.resetCurrentImpulseContext();
         } else {
            this.tryResetCurrentImpulseContext();
         }
      } else {
         local5_6_mfce90447e055ad0c = arg0_mfce90447e055ad0c;
      }

      if (local5_6_mfce90447e055ad0c > 0.0F && super.causeFallDamage(local5_6_mfce90447e055ad0c, arg1_mfce90447e055ad0c, arg2_mfce90447e055ad0c)) {
         this.resetCurrentImpulseContext();
         return true;
      } else {
         return false;
      }
   }

   public boolean tryToStartFallFlying() {
      if (!this.isFallFlying() && this.canGlide() && !this.isInWater()) {
         this.startFallFlying();
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_m505d1a2d5c596340, BlockState arg1_m505d1a2d5c596340) {
      if (this.isInWater()) {
         this.waterSwimSound();
         this.playMuffledStepSound(arg1_m505d1a2d5c596340);
      } else {
         BlockPos local3_2_m505d1a2d5c596340 = this.getPrimaryStepSoundBlockPos(arg0_m505d1a2d5c596340);
         if (!arg0_m505d1a2d5c596340.equals(local3_2_m505d1a2d5c596340)) {
            BlockState local4_3_m505d1a2d5c596340 = this.level().getBlockState(local3_2_m505d1a2d5c596340);
            if (local4_3_m505d1a2d5c596340.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
               this.playCombinationStepSounds(local4_3_m505d1a2d5c596340, arg1_m505d1a2d5c596340);
            } else {
               super.playStepSound(local3_2_m505d1a2d5c596340, local4_3_m505d1a2d5c596340);
            }
         } else {
            super.playStepSound(arg0_m505d1a2d5c596340, arg1_m505d1a2d5c596340);
         }
      }
   }

   @Override
   public void playSound(SoundEvent arg0_mb279821875e18538, float arg1_mb279821875e18538, float arg2_mb279821875e18538) {
      this.level()
         .playSound(this, this.getX(), this.getY(), this.getZ(), arg0_mb279821875e18538, this.getSoundSource(), arg1_mb279821875e18538, arg2_mb279821875e18538);
   }

   public boolean hasCorrectToolForDrops(BlockState arg0_m8affa94a8528ea5d) {
      return !arg0_m8affa94a8528ea5d.requiresCorrectToolForDrops() || this.inventory.getSelected().isCorrectToolForDrops(arg0_m8affa94a8528ea5d);
   }

   @Override
   protected void dropEquipment(ServerLevel arg0_m9a26a9fbc4f521cd) {
      super.dropEquipment(arg0_m9a26a9fbc4f521cd);
      if (!arg0_m9a26a9fbc4f521cd.getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
         this.destroyVanishingCursedItems();
         this.inventory.dropAll();
      }
   }

   @Override
   public int getDimensionChangingDelay() {
      return 10;
   }

   public float getLuck() {
      return (float)this.getAttributeValue(Attributes.LUCK);
   }

   public void crit(Entity arg0_me84c99e2eb7edef6) {
   }

   public void resetCurrentImpulseContext() {
      this.currentImpulseContextResetGraceTime = 0;
      this.currentExplosionCause = null;
      this.currentImpulseImpactPos = null;
      this.ignoreFallDamageFromCurrentImpulse = false;
   }

   public void awardStat(Stat<?> arg0_mc406cb99f146e364) {
      this.awardStat(arg0_mc406cb99f146e364, 1);
   }

   protected void tickRegeneration() {
   }

   public void resetAttackStrengthTicker() {
      this.attackStrengthTicker = 0;
   }

   @Override
   public void updateSwimming() {
      if (this.abilities.flying) {
         this.setSwimming(false);
      } else {
         super.updateSwimming();
      }
   }

   @Override
   public boolean isInvulnerableTo(ServerLevel arg0_m94098377fff88cbf, DamageSource arg1_m94098377fff88cbf) {
      if (super.isInvulnerableTo(arg0_m94098377fff88cbf, arg1_m94098377fff88cbf)) {
         return true;
      } else if (arg1_m94098377fff88cbf.is(DamageTypeTags.IS_DROWNING)) {
         return !arg0_m94098377fff88cbf.getGameRules().getBoolean(GameRules.RULE_DROWNING_DAMAGE);
      } else if (arg1_m94098377fff88cbf.is(DamageTypeTags.IS_FALL)) {
         return !arg0_m94098377fff88cbf.getGameRules().getBoolean(GameRules.RULE_FALL_DAMAGE);
      } else if (arg1_m94098377fff88cbf.is(DamageTypeTags.IS_FIRE)) {
         return !arg0_m94098377fff88cbf.getGameRules().getBoolean(GameRules.RULE_FIRE_DAMAGE);
      } else {
         return arg1_m94098377fff88cbf.is(DamageTypeTags.IS_FREEZING) ? !arg0_m94098377fff88cbf.getGameRules().getBoolean(GameRules.RULE_FREEZE_DAMAGE) : false;
      }
   }

   protected void setShoulderEntityLeft(CompoundTag arg0_m0a9c3089e1c5b29f) {
      this.entityData.set(DATA_SHOULDER_LEFT, arg0_m0a9c3089e1c5b29f);
   }

   @Override
   public void tick() {
      this.noPhysics = this.isSpectator();
      if (this.isSpectator() || this.isPassenger()) {
         this.setOnGround(false);
      }

      if (this.takeXpDelay > 0) {
         this.takeXpDelay--;
      }

      if (this.isSleeping()) {
         this.sleepCounter++;
         if (this.sleepCounter > 100) {
            this.sleepCounter = 100;
         }

         if (!this.level().isClientSide && this.level().isDay()) {
            this.stopSleepInBed(false, true);
         }
      } else if (this.sleepCounter > 0) {
         this.sleepCounter++;
         if (this.sleepCounter >= 110) {
            this.sleepCounter = 0;
         }
      }

      this.updateIsUnderwater();
      super.tick();
      if (!this.level().isClientSide && this.containerMenu != null && !this.containerMenu.stillValid(this)) {
         this.closeContainer();
         this.containerMenu = this.inventoryMenu;
      }

      this.moveCloak();
      if (this instanceof ServerPlayer local1_8_ma52655c0e4709c2e) {
         this.foodData.tick(local1_8_ma52655c0e4709c2e);
         this.awardStat(Stats.PLAY_TIME);
         this.awardStat(Stats.TOTAL_WORLD_TIME);
         if (this.isAlive()) {
            this.awardStat(Stats.TIME_SINCE_DEATH);
         }

         if (this.isDiscrete()) {
            this.awardStat(Stats.CROUCH_TIME);
         }

         if (!this.isSleeping()) {
            this.awardStat(Stats.TIME_SINCE_REST);
         }
      }

      int local1_12_ma52655c0e4709c2e = 29999999;
      double local2_13_ma52655c0e4709c2e = Mth.clamp(this.getX(), -2.9999999E7, 2.9999999E7);
      double local4_14_ma52655c0e4709c2e = Mth.clamp(this.getZ(), -2.9999999E7, 2.9999999E7);
      if (local2_13_ma52655c0e4709c2e != this.getX() || local4_14_ma52655c0e4709c2e != this.getZ()) {
         this.setPos(local2_13_ma52655c0e4709c2e, this.getY(), local4_14_ma52655c0e4709c2e);
      }

      this.attackStrengthTicker++;
      ItemStack local6_17_ma52655c0e4709c2e = this.getMainHandItem();
      if (!ItemStack.matches(this.lastItemInMainHand, local6_17_ma52655c0e4709c2e)) {
         if (!ItemStack.isSameItem(this.lastItemInMainHand, local6_17_ma52655c0e4709c2e)) {
            this.resetAttackStrengthTicker();
         }

         this.lastItemInMainHand = local6_17_ma52655c0e4709c2e.copy();
      }

      if (!this.isEyeInFluid(FluidTags.WATER) && this.isEquipped(Items.TURTLE_HELMET)) {
         this.turtleHelmetTick();
      }

      this.cooldowns.tick();
      this.updatePlayerPose();
      if (this.currentImpulseContextResetGraceTime > 0) {
         this.currentImpulseContextResetGraceTime--;
      }
   }

   public boolean canInteractWithEntity(AABB arg0_m2dc3e6df92571a92, double arg1_m2dc3e6df92571a92) {
      double local4_1_m2dc3e6df92571a92 = this.entityInteractionRange() + arg1_m2dc3e6df92571a92;
      return arg0_m2dc3e6df92571a92.distanceToSqr(this.getEyePosition()) < local4_1_m2dc3e6df92571a92 * local4_1_m2dc3e6df92571a92;
   }

   public Abilities getAbilities() {
      return this.abilities;
   }

   @Override
   public Iterable<ItemStack> getArmorSlots() {
      return this.inventory.armor;
   }

   public void awardStat(ResourceLocation arg0_m160cd688a9e6a9e4) {
      this.awardStat(Stats.CUSTOM.get(arg0_m160cd688a9e6a9e4));
   }

   public void openItemGui(ItemStack arg0_m6eaad21c78045327, InteractionHand arg1_m6eaad21c78045327) {
   }

   public void displayClientMessage(Component arg0_m38b3c382ca65b37a, boolean arg1_m38b3c382ca65b37a) {
   }

   @Override
   protected float getMaxHeadRotationRelativeToBody() {
      return this.isBlocking() ? 15.0F : super.getMaxHeadRotationRelativeToBody();
   }

   @Override
   protected void blockUsingShield(LivingEntity arg0_m52cc62f3e4294c17) {
      super.blockUsingShield(arg0_m52cc62f3e4294c17);
      ItemStack local2_1_m52cc62f3e4294c17 = this.getItemBlockingWith();
      if (arg0_m52cc62f3e4294c17.canDisableShield() && local2_1_m52cc62f3e4294c17 != null) {
         this.disableShield(local2_1_m52cc62f3e4294c17);
      }
   }

   public void awardRecipesByKey(List<ResourceKey<Recipe<?>>> arg0_m54e691f97930c800) {
   }

   @Override
   public boolean isAlwaysTicking() {
      return true;
   }

   public ItemCooldowns getCooldowns() {
      return this.cooldowns;
   }

   @Override
   public boolean canSprint() {
      return true;
   }

   public void disableShield(ItemStack arg0_m53ec93edc6dc3e15) {
      this.getCooldowns().addCooldown(arg0_m53ec93edc6dc3e15, 100);
      this.stopUsingItem();
      this.level().broadcastEntityEvent(this, (byte)30);
   }

   public boolean canHarmPlayer(Player arg0_mef06bd7f4d3fa148) {
      Team local2_1_mef06bd7f4d3fa148 = this.getTeam();
      Team local3_2_mef06bd7f4d3fa148 = arg0_mef06bd7f4d3fa148.getTeam();
      if (local2_1_mef06bd7f4d3fa148 == null) {
         return true;
      } else {
         return !local2_1_mef06bd7f4d3fa148.isAlliedTo(local3_2_mef06bd7f4d3fa148) ? true : local2_1_mef06bd7f4d3fa148.isAllowFriendlyFire();
      }
   }

   public abstract boolean isCreative();

   public boolean shouldRotateWithMinecart() {
      return false;
   }

   public void startFallFlying() {
      this.setSharedFlag(7, true);
   }

   public boolean isLocalPlayer() {
      return false;
   }

   public boolean canEat(boolean arg0_m1d4d357c55fd33f4) {
      return this.abilities.invulnerable || arg0_m1d4d357c55fd33f4 || this.foodData.needsFood();
   }

   @Override
   protected boolean doesEmitEquipEvent(EquipmentSlot arg0_m2f03b4d67aa06a6c) {
      return arg0_m2f03b4d67aa06a6c.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
   }

   @Nullable
   public ItemEntity drop(ItemStack arg0_m3cc7341f7a6a1944, boolean arg1_m3cc7341f7a6a1944, boolean arg2_m3cc7341f7a6a1944) {
      if (!arg0_m3cc7341f7a6a1944.isEmpty() && this.level().isClientSide) {
         this.swing(InteractionHand.MAIN_HAND);
      }

      return null;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_md4a762b09ced1911) {
      super.defineSynchedData(arg0_md4a762b09ced1911);
      arg0_md4a762b09ced1911.define(DATA_PLAYER_ABSORPTION_ID, 0.0F);
      arg0_md4a762b09ced1911.define(DATA_SCORE_ID, 0);
      arg0_md4a762b09ced1911.define(DATA_PLAYER_MODE_CUSTOMISATION, (byte)0);
      arg0_md4a762b09ced1911.define(DATA_PLAYER_MAIN_HAND, (byte)DEFAULT_MAIN_HAND.getId());
      arg0_md4a762b09ced1911.define(DATA_SHOULDER_LEFT, new CompoundTag());
      arg0_md4a762b09ced1911.define(DATA_SHOULDER_RIGHT, new CompoundTag());
   }

   @Override
   public float getHurtDir() {
      return this.hurtDir;
   }

   public OptionalInt openMenu(@Nullable MenuProvider arg0_m5290a39ff50199e6) {
      return OptionalInt.empty();
   }

   public void setScore(int arg0_m1cfca83069896ed7) {
      this.entityData.set(DATA_SCORE_ID, arg0_m1cfca83069896ed7);
   }

   public Optional<WardenSpawnTracker> getWardenSpawnTracker() {
      return Optional.empty();
   }

   @Override
   public void travel(Vec3 arg0_m85fe44c2e9f0f964) {
      if (this.isPassenger()) {
         super.travel(arg0_m85fe44c2e9f0f964);
      } else {
         if (this.isSwimming()) {
            MovementRotationEvent local2_2_m85fe44c2e9f0f964 = new MovementRotationEvent(this.getYRot(), this.getXRot());
            BritvaClient.getInstance().getEventBus().post(local2_2_m85fe44c2e9f0f964);
            double local3_3_m85fe44c2e9f0f964 = this.calculateViewVector(local2_2_m85fe44c2e9f0f964.getPitch(), local2_2_m85fe44c2e9f0f964.getYaw()).y;
            double local5_6_m85fe44c2e9f0f964 = local3_3_m85fe44c2e9f0f964 < -0.2 ? 0.085 : 0.06;
            if (local3_3_m85fe44c2e9f0f964 <= 0.0
               || this.jumping
               || !this.level().getFluidState(BlockPos.containing(this.getX(), this.getY() + 1.0 - 0.1, this.getZ())).isEmpty()) {
               Vec3 local7_8_m85fe44c2e9f0f964 = this.getDeltaMovement();
               this.setDeltaMovement(
                  local7_8_m85fe44c2e9f0f964.add(0.0, (local3_3_m85fe44c2e9f0f964 - local7_8_m85fe44c2e9f0f964.y) * local5_6_m85fe44c2e9f0f964, 0.0)
               );
            }
         }

         if (this.getAbilities().flying) {
            double local2_10_m85fe44c2e9f0f964 = this.getDeltaMovement().y;
            super.travel(arg0_m85fe44c2e9f0f964);
            this.setDeltaMovement(this.getDeltaMovement().with(Direction.Axis.Y, local2_10_m85fe44c2e9f0f964 * 0.6));
         } else {
            super.travel(arg0_m85fe44c2e9f0f964);
         }
      }
   }

   protected void removeEntitiesOnShoulder() {
      if (this.timeEntitySatOnShoulder + 20L < this.level().getGameTime()) {
         this.respawnEntityOnShoulder(this.getShoulderEntityLeft());
         this.setShoulderEntityLeft(new CompoundTag());
         this.respawnEntityOnShoulder(this.getShoulderEntityRight());
         this.setShoulderEntityRight(new CompoundTag());
      }
   }

   public void respawn() {
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public void setMainArm(HumanoidArm arg0_m5d984bc91d3d254e) {
      this.entityData.set(DATA_PLAYER_MAIN_HAND, (byte)(arg0_m5d984bc91d3d254e == HumanoidArm.LEFT ? 0 : 1));
   }

   protected float getEnchantedDamage(Entity arg0_me95b6726291b4b82, float arg1_me95b6726291b4b82, DamageSource arg2_me95b6726291b4b82) {
      return arg1_me95b6726291b4b82;
   }

   @Override
   public boolean canUseSlot(EquipmentSlot arg0_m77063ab5c731b6c2) {
      return arg0_m77063ab5c731b6c2 != EquipmentSlot.BODY;
   }

   public void setIgnoreFallDamageFromCurrentImpulse(boolean arg0_mdf0dbb8bd2208203) {
      this.ignoreFallDamageFromCurrentImpulse = arg0_mdf0dbb8bd2208203;
      if (arg0_mdf0dbb8bd2208203) {
         this.currentImpulseContextResetGraceTime = 40;
      } else {
         this.currentImpulseContextResetGraceTime = 0;
      }
   }

   @Override
   protected SoundEvent getSwimHighSpeedSplashSound() {
      return SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
   }

   public void openCommandBlock(CommandBlockEntity arg0_mb681be81c5f1ef54) {
   }

   @Override
   public void remove(Entity.RemovalReason arg0_mc10f6bc3956f39bd) {
      super.remove(arg0_mc10f6bc3956f39bd);
      this.inventoryMenu.removed(this);
      if (this.containerMenu != null && this.hasContainerOpen()) {
         this.doCloseContainer();
      }
   }

   public int awardRecipes(Collection<RecipeHolder<?>> arg0_m7a6c68b7e41a1ead) {
      return 0;
   }

   public int resetRecipes(Collection<RecipeHolder<?>> arg0_m7d7692be9a792216) {
      return 0;
   }

   @Override
   public void onAboveBubbleCol(boolean arg0_m9256c2e3da29f1e4) {
      if (!this.getAbilities().flying) {
         super.onAboveBubbleCol(arg0_m9256c2e3da29f1e4);
      }
   }

   public boolean hasPermissions(int arg0_mb8f2b252ee735f20) {
      return this.getPermissionLevel() >= arg0_mb8f2b252ee735f20;
   }

   public FoodData getFoodData() {
      return this.foodData;
   }

   public boolean isTextFilteringEnabled() {
      return false;
   }

   @Override
   public boolean shouldBeSaved() {
      return false;
   }

   @Override
   public void removeVehicle() {
      super.removeVehicle();
      this.boardingCooldown = 0;
   }

   private void turtleHelmetTick() {
      this.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true));
   }

   @Override
   protected boolean isImmobile() {
      return super.isImmobile() || this.isSleeping();
   }

   @Override
   public SoundSource getSoundSource() {
      return SoundSource.PLAYERS;
   }

   public boolean blockActionRestricted(Level arg0_m405802f557e25b5b, BlockPos arg1_m405802f557e25b5b, GameType arg2_m405802f557e25b5b) {
      if (!arg2_m405802f557e25b5b.isBlockPlacingRestricted()) {
         return false;
      }

      if (arg2_m405802f557e25b5b == GameType.SPECTATOR) {
         return true;
      }

      if (this.mayBuild()) {
         return false;
      }

      ItemStack local4_4_m405802f557e25b5b = this.getMainHandItem();
      return local4_4_m405802f557e25b5b.isEmpty()
         || !local4_4_m405802f557e25b5b.canBreakBlockInAdventureMode(new BlockInWorld(arg0_m405802f557e25b5b, arg1_m405802f557e25b5b, false));
   }

   @Override
   public void animateHurt(float arg0_m29200079498e3d52) {
      super.animateHurt(arg0_m29200079498e3d52);
      this.hurtDir = arg0_m29200079498e3d52;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return !this.abilities.flying && (!this.onGround() || !this.isDiscrete()) ? Entity.MovementEmission.ALL : Entity.MovementEmission.NONE;
   }

   public int getPermissionLevel() {
      return 0;
   }

   public boolean isIgnoringFallDamageFromCurrentImpulse() {
      return this.ignoreFallDamageFromCurrentImpulse;
   }

   @Override
   protected void hurtArmor(DamageSource arg0_m8e68470be5a1a3c4, float arg1_m8e68470be5a1a3c4) {
      this.doHurtEquipment(arg0_m8e68470be5a1a3c4, arg1_m8e68470be5a1a3c4, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
   }

   public void resetStat(Stat<?> arg0_mdf8cda93c7ad0756) {
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_md3e3da2f2a939e86) {
      super.readAdditionalSaveData(arg0_md3e3da2f2a939e86);
      this.setUUID(this.gameProfile.getId());
      ListTag local2_1_md3e3da2f2a939e86 = arg0_md3e3da2f2a939e86.getList("Inventory", 10);
      this.inventory.load(local2_1_md3e3da2f2a939e86);
      this.inventory.selected = arg0_md3e3da2f2a939e86.getInt("SelectedItemSlot");
      this.sleepCounter = arg0_md3e3da2f2a939e86.getShort("SleepTimer");
      this.experienceProgress = arg0_md3e3da2f2a939e86.getFloat("XpP");
      this.experienceLevel = arg0_md3e3da2f2a939e86.getInt("XpLevel");
      this.totalExperience = arg0_md3e3da2f2a939e86.getInt("XpTotal");
      this.enchantmentSeed = arg0_md3e3da2f2a939e86.getInt("XpSeed");
      if (this.enchantmentSeed == 0) {
         this.enchantmentSeed = this.random.nextInt();
      }

      this.setScore(arg0_md3e3da2f2a939e86.getInt("Score"));
      this.foodData.readAdditionalSaveData(arg0_md3e3da2f2a939e86);
      this.abilities.loadSaveData(arg0_md3e3da2f2a939e86);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.abilities.getWalkingSpeed());
      if (arg0_md3e3da2f2a939e86.contains("EnderItems", 9)) {
         this.enderChestInventory.fromTag(arg0_md3e3da2f2a939e86.getList("EnderItems", 10), this.registryAccess());
      }

      if (arg0_md3e3da2f2a939e86.contains("ShoulderEntityLeft", 10)) {
         this.setShoulderEntityLeft(arg0_md3e3da2f2a939e86.getCompound("ShoulderEntityLeft"));
      }

      if (arg0_md3e3da2f2a939e86.contains("ShoulderEntityRight", 10)) {
         this.setShoulderEntityRight(arg0_md3e3da2f2a939e86.getCompound("ShoulderEntityRight"));
      }

      if (arg0_md3e3da2f2a939e86.contains("LastDeathLocation", 10)) {
         this.setLastDeathLocation(GlobalPos.CODEC.parse(NbtOps.INSTANCE, arg0_md3e3da2f2a939e86.get("LastDeathLocation")).resultOrPartial(LOGGER::error));
      }

      if (arg0_md3e3da2f2a939e86.contains("current_explosion_impact_pos", 9)) {
         Vec3.CODEC
            .parse(NbtOps.INSTANCE, arg0_md3e3da2f2a939e86.get("current_explosion_impact_pos"))
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg0_me9d876ffce73ea82 -> this.currentImpulseImpactPos = arg0_me9d876ffce73ea82);
      }

      this.ignoreFallDamageFromCurrentImpulse = arg0_md3e3da2f2a939e86.getBoolean("ignore_fall_damage_from_current_explosion");
      this.currentImpulseContextResetGraceTime = arg0_md3e3da2f2a939e86.getInt("current_impulse_context_reset_grace_time");
   }

   @Override
   protected void hurtCurrentlyUsedShield(float arg0_m57e571ee0940a3d0) {
      if (this.useItem.is(Items.SHIELD)) {
         if (!this.level().isClientSide) {
            this.awardStat(Stats.ITEM_USED.get(this.useItem.getItem()));
         }

         if (arg0_m57e571ee0940a3d0 >= 3.0F) {
            int local2_2_m57e571ee0940a3d0 = 1 + Mth.floor(arg0_m57e571ee0940a3d0);
            InteractionHand local3_3_m57e571ee0940a3d0 = this.getUsedItemHand();
            this.useItem.hurtAndBreak(local2_2_m57e571ee0940a3d0, this, getSlotForHand(local3_3_m57e571ee0940a3d0));
            if (this.useItem.isEmpty()) {
               if (local3_3_m57e571ee0940a3d0 == InteractionHand.MAIN_HAND) {
                  this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
               } else {
                  this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
               }

               this.useItem = ItemStack.EMPTY;
               this.playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + this.level().random.nextFloat() * 0.4F);
            }
         }
      }
   }

   public void tickClientLoadTimeout() {
      if (!this.clientLoaded) {
         this.clientLoadedTimeoutTimer--;
      }
   }

   public void sendMerchantOffers(
      int arg0_mebbd2bd831c2651e,
      MerchantOffers arg1_mebbd2bd831c2651e,
      int arg2_mebbd2bd831c2651e,
      int arg3_mebbd2bd831c2651e,
      boolean arg4_mebbd2bd831c2651e,
      boolean arg5_mebbd2bd831c2651e
   ) {
   }

   @Override
   public void makeStuckInBlock(BlockState arg0_m9079a1996e01347b, Vec3 arg1_m9079a1996e01347b) {
      if (!this.abilities.flying) {
         super.makeStuckInBlock(arg0_m9079a1996e01347b, arg1_m9079a1996e01347b);
      }

      this.tryResetCurrentImpulseContext();
   }

   @Override
   protected boolean canGlide() {
      return !this.abilities.flying && super.canGlide();
   }

   @Override
   public LivingEntity.Fallsounds getFallSounds() {
      return new LivingEntity.Fallsounds(SoundEvents.PLAYER_SMALL_FALL, SoundEvents.PLAYER_BIG_FALL);
   }

   public boolean canUseGameMasterBlocks() {
      return this.abilities.instabuild && this.getPermissionLevel() >= 2;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PLAYER_DEATH;
   }

   public void openStructureBlock(StructureBlockEntity arg0_m23b7823422968db8) {
   }

   @Override
   public HumanoidArm getMainArm() {
      return this.entityData.get(DATA_PLAYER_MAIN_HAND) == 0 ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
   }

   @Override
   public boolean isSwimming() {
      return !this.abilities.flying && !this.isSpectator() && super.isSwimming();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return LivingEntity.createLivingAttributes()
         .add(Attributes.ATTACK_DAMAGE, 1.0)
         .add(Attributes.MOVEMENT_SPEED, 0.1F)
         .add(Attributes.ATTACK_SPEED)
         .add(Attributes.LUCK)
         .add(Attributes.BLOCK_INTERACTION_RANGE, 4.5)
         .add(Attributes.ENTITY_INTERACTION_RANGE, 3.0)
         .add(Attributes.BLOCK_BREAK_SPEED)
         .add(Attributes.SUBMERGED_MINING_SPEED)
         .add(Attributes.SNEAKING_SPEED)
         .add(Attributes.MINING_EFFICIENCY)
         .add(Attributes.SWEEPING_DAMAGE_RATIO);
   }

   @Override
   protected void actuallyHurt(ServerLevel arg0_med59a08d4b564acd, DamageSource arg1_med59a08d4b564acd, float arg2_med59a08d4b564acd) {
      if (!this.isInvulnerableTo(arg0_med59a08d4b564acd, arg1_med59a08d4b564acd)) {
         arg2_med59a08d4b564acd = this.getDamageAfterArmorAbsorb(arg1_med59a08d4b564acd, arg2_med59a08d4b564acd);
         arg2_med59a08d4b564acd = this.getDamageAfterMagicAbsorb(arg1_med59a08d4b564acd, arg2_med59a08d4b564acd);
         float local4_1_med59a08d4b564acd = Math.max(arg2_med59a08d4b564acd - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (arg2_med59a08d4b564acd - local4_1_med59a08d4b564acd));
         float local5_2_med59a08d4b564acd = arg2_med59a08d4b564acd - local4_1_med59a08d4b564acd;
         if (local5_2_med59a08d4b564acd > 0.0F && local5_2_med59a08d4b564acd < 3.4028235E37F) {
            this.awardStat(Stats.DAMAGE_ABSORBED, Math.round(local5_2_med59a08d4b564acd * 10.0F));
         }

         if (local4_1_med59a08d4b564acd != 0.0F) {
            this.causeFoodExhaustion(arg1_med59a08d4b564acd.getFoodExhaustion());
            this.getCombatTracker().recordDamage(arg1_med59a08d4b564acd, local4_1_med59a08d4b564acd);
            this.setHealth(this.getHealth() - local4_1_med59a08d4b564acd);
            if (local4_1_med59a08d4b564acd < 3.4028235E37F) {
               this.awardStat(Stats.DAMAGE_TAKEN, Math.round(local4_1_med59a08d4b564acd * 10.0F));
            }

            this.gameEvent(GameEvent.ENTITY_DAMAGE);
         }
      }
   }

   private void respawnEntityOnShoulder(CompoundTag arg0_m8a490bdcc1fd8de5) {
      if (!this.level().isClientSide && !arg0_m8a490bdcc1fd8de5.isEmpty()) {
         EntityType.create(arg0_m8a490bdcc1fd8de5, this.level(), EntitySpawnReason.LOAD).ifPresent(arg0_m01de1dcf529e1597 -> {
            if (arg0_m01de1dcf529e1597 instanceof TamableAnimal) {
               ((TamableAnimal)arg0_m01de1dcf529e1597).setOwnerUUID(this.uuid);
            }

            arg0_m01de1dcf529e1597.setPos(this.getX(), this.getY() + 0.7F, this.getZ());
            ((ServerLevel)this.level()).addWithUUID(arg0_m01de1dcf529e1597);
         });
      }
   }

   public void stopSleepInBed(boolean arg0_md2c91c9c5c47837e, boolean arg1_md2c91c9c5c47837e) {
      super.stopSleeping();
      if (this.level() instanceof ServerLevel && arg1_md2c91c9c5c47837e) {
         ((ServerLevel)this.level()).updateSleepingPlayerList();
      }

      this.sleepCounter = arg0_md2c91c9c5c47837e ? 0 : 100;
   }

   @Override
   public Vec3 getRopeHoldPosition(float arg0_m0211f0e000d2c146) {
      double local2_3_m0211f0e000d2c146 = 0.22 * (this.getMainArm() == HumanoidArm.RIGHT ? -1.0 : 1.0);
      float local4_4_m0211f0e000d2c146 = Mth.lerp(arg0_m0211f0e000d2c146 * 0.5F, this.getXRot(), this.xRotO) * (float) (Math.PI / 180.0);
      float local5_5_m0211f0e000d2c146 = Mth.lerp(arg0_m0211f0e000d2c146, this.yBodyRotO, this.yBodyRot) * (float) (Math.PI / 180.0);
      if (this.isFallFlying() || this.isAutoSpinAttack()) {
         Vec3 local6_7_m0211f0e000d2c146 = this.getViewVector(arg0_m0211f0e000d2c146);
         Vec3 local7_8_m0211f0e000d2c146 = this.getDeltaMovement();
         double local8_9_m0211f0e000d2c146 = local7_8_m0211f0e000d2c146.horizontalDistanceSqr();
         double local10_10_m0211f0e000d2c146 = local6_7_m0211f0e000d2c146.horizontalDistanceSqr();
         float local12_13_m0211f0e000d2c146;
         if (local8_9_m0211f0e000d2c146 > 0.0 && local10_10_m0211f0e000d2c146 > 0.0) {
            double local13_11_m0211f0e000d2c146 = (
                  local7_8_m0211f0e000d2c146.x * local6_7_m0211f0e000d2c146.x + local7_8_m0211f0e000d2c146.z * local6_7_m0211f0e000d2c146.z
               )
               / Math.sqrt(local8_9_m0211f0e000d2c146 * local10_10_m0211f0e000d2c146);
            double local15_12_m0211f0e000d2c146 = local7_8_m0211f0e000d2c146.x * local6_7_m0211f0e000d2c146.z
               - local7_8_m0211f0e000d2c146.z * local6_7_m0211f0e000d2c146.x;
            local12_13_m0211f0e000d2c146 = (float)(Math.signum(local15_12_m0211f0e000d2c146) * Math.acos(local13_11_m0211f0e000d2c146));
         } else {
            local12_13_m0211f0e000d2c146 = 0.0F;
         }

         return this.getPosition(arg0_m0211f0e000d2c146)
            .add(
               new Vec3(local2_3_m0211f0e000d2c146, -0.11, 0.85)
                  .zRot(-local12_13_m0211f0e000d2c146)
                  .xRot(-local4_4_m0211f0e000d2c146)
                  .yRot(-local5_5_m0211f0e000d2c146)
            );
      } else {
         if (this.isVisuallySwimming()) {
            return this.getPosition(arg0_m0211f0e000d2c146)
               .add(new Vec3(local2_3_m0211f0e000d2c146, 0.2, -0.15).xRot(-local4_4_m0211f0e000d2c146).yRot(-local5_5_m0211f0e000d2c146));
         }

         double local6_18_m0211f0e000d2c146 = this.getBoundingBox().getYsize() - 1.0;
         double local8_21_m0211f0e000d2c146 = this.isCrouching() ? -0.2 : 0.07;
         return this.getPosition(arg0_m0211f0e000d2c146)
            .add(new Vec3(local2_3_m0211f0e000d2c146, local6_18_m0211f0e000d2c146, local8_21_m0211f0e000d2c146).yRot(-local5_5_m0211f0e000d2c146));
      }
   }

   @Override
   protected float getFlyingSpeed() {
      if (this.abilities.flying && !this.isPassenger()) {
         return this.isSprinting() ? this.abilities.getFlyingSpeed() * 2.0F : this.abilities.getFlyingSpeed();
      } else {
         return this.isSprinting() ? 0.025999999F : 0.02F;
      }
   }

   @Override
   protected int getFireImmuneTicks() {
      return 20;
   }

   @Override
   public float getSpeed() {
      return (float)this.getAttributeValue(Attributes.MOVEMENT_SPEED);
   }

   public float getAttackStrengthScale(float arg0_m7cd6406e4c5a1983) {
      return Mth.clamp((this.attackStrengthTicker + arg0_m7cd6406e4c5a1983) / this.getCurrentItemAttackStrengthDelay(), 0.0F, 1.0F);
   }

   public void openMinecartCommandBlock(BaseCommandBlock arg0_m0fc9644d81e7e2f8) {
   }

   public void increaseScore(int arg0_m183d5ab0170e98b7) {
      int local2_1_m183d5ab0170e98b7 = this.getScore();
      this.entityData.set(DATA_SCORE_ID, local2_1_m183d5ab0170e98b7 + arg0_m183d5ab0170e98b7);
   }

   public PlayerEnderChestContainer getEnderChestInventory() {
      return this.enderChestInventory;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mc6b3d06155704dbe) {
      return arg0_mc6b3d06155704dbe.type().effects().sound();
   }

   public boolean isReducedDebugInfo() {
      return this.reducedDebugInfo;
   }

   public float getDestroySpeed(BlockState arg0_m8017b7ede2deeb8d) {
      float local2_1_m8017b7ede2deeb8d = this.inventory.getDestroySpeed(arg0_m8017b7ede2deeb8d);
      if (local2_1_m8017b7ede2deeb8d > 1.0F) {
         local2_1_m8017b7ede2deeb8d += (float)this.getAttributeValue(Attributes.MINING_EFFICIENCY);
      }

      if (MobEffectUtil.hasDigSpeed(this)) {
         local2_1_m8017b7ede2deeb8d *= 1.0F + (MobEffectUtil.getDigSpeedAmplification(this) + 1) * 0.2F;
      }

      if (this.hasEffect(MobEffects.DIG_SLOWDOWN)) {
         float local3_9_m8017b7ede2deeb8d = switch (this.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) {
            case 0 -> 0.3F;
            case 1 -> 0.09F;
            case 2 -> 0.0027F;
            default -> 8.1E-4F;
         };
         local2_1_m8017b7ede2deeb8d *= local3_9_m8017b7ede2deeb8d;
      }

      local2_1_m8017b7ede2deeb8d *= (float)this.getAttributeValue(Attributes.BLOCK_BREAK_SPEED);
      if (this.isEyeInFluid(FluidTags.WATER)) {
         local2_1_m8017b7ede2deeb8d *= (float)this.getAttribute(Attributes.SUBMERGED_MINING_SPEED).getValue();
      }

      if (!this.onGround()) {
         local2_1_m8017b7ede2deeb8d /= 5.0F;
      }

      return local2_1_m8017b7ede2deeb8d;
   }

   @Override
   protected SoundEvent getSwimSound() {
      return SoundEvents.PLAYER_SWIM;
   }

   private void touch(Entity arg0_md759a21e8276f9f9) {
      arg0_md759a21e8276f9f9.playerTouch(this);
   }

   public Optional<GlobalPos> getLastDeathLocation() {
      return this.lastDeathLocation;
   }

   @Override
   public boolean shouldShowName() {
      return true;
   }

   @Override
   protected boolean isAlwaysExperienceDropper() {
      return true;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mc8b7e0cc2c66cb3f, DamageSource arg1_mc8b7e0cc2c66cb3f, float arg2_mc8b7e0cc2c66cb3f) {
      if (this.isInvulnerableTo(arg0_mc8b7e0cc2c66cb3f, arg1_mc8b7e0cc2c66cb3f)) {
         return false;
      }

      if (this.abilities.invulnerable && !arg1_mc8b7e0cc2c66cb3f.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }

      this.noActionTime = 0;
      if (this.isDeadOrDying()) {
         return false;
      }

      this.removeEntitiesOnShoulder();
      if (arg1_mc8b7e0cc2c66cb3f.scalesWithDifficulty()) {
         if (arg0_mc8b7e0cc2c66cb3f.getDifficulty() == Difficulty.PEACEFUL) {
            arg2_mc8b7e0cc2c66cb3f = 0.0F;
         }

         if (arg0_mc8b7e0cc2c66cb3f.getDifficulty() == Difficulty.EASY) {
            arg2_mc8b7e0cc2c66cb3f = Math.min(arg2_mc8b7e0cc2c66cb3f / 2.0F + 1.0F, arg2_mc8b7e0cc2c66cb3f);
         }

         if (arg0_mc8b7e0cc2c66cb3f.getDifficulty() == Difficulty.HARD) {
            arg2_mc8b7e0cc2c66cb3f = arg2_mc8b7e0cc2c66cb3f * 3.0F / 2.0F;
         }
      }

      return arg2_mc8b7e0cc2c66cb3f == 0.0F ? false : super.hurtServer(arg0_mc8b7e0cc2c66cb3f, arg1_mc8b7e0cc2c66cb3f, arg2_mc8b7e0cc2c66cb3f);
   }

   @Override
   protected void internalSetAbsorptionAmount(float arg0_m9e062306b82c1fd4) {
      this.getEntityData().set(DATA_PLAYER_ABSORPTION_ID, arg0_m9e062306b82c1fd4);
   }

   @Override
   protected void hurtHelmet(DamageSource arg0_meb53f69eafd28f12, float arg1_meb53f69eafd28f12) {
      this.doHurtEquipment(arg0_meb53f69eafd28f12, arg1_meb53f69eafd28f12, EquipmentSlot.HEAD);
   }

   @Override
   public void stopSleeping() {
      this.stopSleepInBed(true, true);
   }

   protected void destroyVanishingCursedItems() {
      for (int local1_1_m8c8b5dae80126650 = 0; local1_1_m8c8b5dae80126650 < this.inventory.getContainerSize(); local1_1_m8c8b5dae80126650++) {
         ItemStack local2_2_m8c8b5dae80126650 = this.inventory.getItem(local1_1_m8c8b5dae80126650);
         if (!local2_2_m8c8b5dae80126650.isEmpty() && EnchantmentHelper.has(local2_2_m8c8b5dae80126650, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
            this.inventory.removeItemNoUpdate(local1_1_m8c8b5dae80126650);
         }
      }
   }

   public double blockInteractionRange() {
      return this.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
   }

   @Override
   public boolean isControlledByClient() {
      return true;
   }

   public int getScore() {
      return this.entityData.get(DATA_SCORE_ID);
   }

   public void openHorseInventory(AbstractHorse arg0_m055cdcc81135114c, Container arg1_m055cdcc81135114c) {
   }

   private void moveCloak() {
      this.xCloakO = this.xCloak;
      this.yCloakO = this.yCloak;
      this.zCloakO = this.zCloak;
      double local1_1_m988fb7240a3fc98f = this.getX() - this.xCloak;
      double local3_2_m988fb7240a3fc98f = this.getY() - this.yCloak;
      double local5_3_m988fb7240a3fc98f = this.getZ() - this.zCloak;
      double local7_4_m988fb7240a3fc98f = 10.0;
      if (local1_1_m988fb7240a3fc98f > 10.0) {
         this.xCloak = this.getX();
         this.xCloakO = this.xCloak;
      }

      if (local5_3_m988fb7240a3fc98f > 10.0) {
         this.zCloak = this.getZ();
         this.zCloakO = this.zCloak;
      }

      if (local3_2_m988fb7240a3fc98f > 10.0) {
         this.yCloak = this.getY();
         this.yCloakO = this.yCloak;
      }

      if (local1_1_m988fb7240a3fc98f < -10.0) {
         this.xCloak = this.getX();
         this.xCloakO = this.xCloak;
      }

      if (local5_3_m988fb7240a3fc98f < -10.0) {
         this.zCloak = this.getZ();
         this.zCloakO = this.zCloak;
      }

      if (local3_2_m988fb7240a3fc98f < -10.0) {
         this.yCloak = this.getY();
         this.yCloakO = this.yCloak;
      }

      this.xCloak += local1_1_m988fb7240a3fc98f * 0.25;
      this.zCloak += local5_3_m988fb7240a3fc98f * 0.25;
      this.yCloak += local3_2_m988fb7240a3fc98f * 0.25;
   }

   public void attack(Entity arg0_mee16f92d0844783a) {
      if (arg0_mee16f92d0844783a.isAttackable() && !arg0_mee16f92d0844783a.skipAttackInteraction(this)) {
         float local2_3_mee16f92d0844783a = this.isAutoSpinAttack() ? this.autoSpinAttackDmg : (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
         ItemStack local3_4_mee16f92d0844783a = this.getWeaponItem();
         DamageSource local4_5_mee16f92d0844783a = Optional.ofNullable(local3_4_mee16f92d0844783a.getItem().getDamageSource(this))
            .orElse(this.damageSources().playerAttack(this));
         float local5_6_mee16f92d0844783a = this.getEnchantedDamage(arg0_mee16f92d0844783a, local2_3_mee16f92d0844783a, local4_5_mee16f92d0844783a)
            - local2_3_mee16f92d0844783a;
         float local6_7_mee16f92d0844783a = this.getAttackStrengthScale(0.5F);
         local2_3_mee16f92d0844783a *= 0.2F + local6_7_mee16f92d0844783a * local6_7_mee16f92d0844783a * 0.8F;
         local5_6_mee16f92d0844783a *= local6_7_mee16f92d0844783a;
         this.resetAttackStrengthTicker();
         if (arg0_mee16f92d0844783a.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE)
            && arg0_mee16f92d0844783a instanceof Projectile local7_8_mee16f92d0844783a
            && local7_8_mee16f92d0844783a.deflect(ProjectileDeflection.AIM_DEFLECT, this, this, true)) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, this.getSoundSource());
            return;
         }

         if (local2_3_mee16f92d0844783a > 0.0F || local5_6_mee16f92d0844783a > 0.0F) {
            boolean local7_13_mee16f92d0844783a = local6_7_mee16f92d0844783a > 0.9F;
            boolean local8_14_mee16f92d0844783a;
            if (this.isSprinting() && local7_13_mee16f92d0844783a) {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, this.getSoundSource(), 1.0F, 1.0F);
               local8_14_mee16f92d0844783a = true;
            } else {
               local8_14_mee16f92d0844783a = false;
            }

            local2_3_mee16f92d0844783a += local3_4_mee16f92d0844783a.getItem()
               .getAttackDamageBonus(arg0_mee16f92d0844783a, local2_3_mee16f92d0844783a, local4_5_mee16f92d0844783a);
            boolean local9_19_mee16f92d0844783a = local7_13_mee16f92d0844783a
               && this.fallDistance > 0.0F
               && !this.onGround()
               && !this.onClimbable()
               && !this.isInWater()
               && !this.hasEffect(MobEffects.BLINDNESS)
               && !this.isPassenger()
               && arg0_mee16f92d0844783a instanceof LivingEntity
               && !this.isSprinting();
            if (local9_19_mee16f92d0844783a) {
               local2_3_mee16f92d0844783a *= 1.5F;
            }

            float local10_21_mee16f92d0844783a = local2_3_mee16f92d0844783a + local5_6_mee16f92d0844783a;
            boolean local11_22_mee16f92d0844783a = false;
            if (local7_13_mee16f92d0844783a && !local9_19_mee16f92d0844783a && !local8_14_mee16f92d0844783a && this.onGround()) {
               double local12_23_mee16f92d0844783a = this.getKnownMovement().horizontalDistanceSqr();
               double local14_24_mee16f92d0844783a = this.getSpeed() * 2.5;
               if (local12_23_mee16f92d0844783a < Mth.square(local14_24_mee16f92d0844783a) && this.getItemInHand(InteractionHand.MAIN_HAND).is(ItemTags.SWORDS)
                  )
                {
                  local11_22_mee16f92d0844783a = true;
               }
            }

            float local12_26_mee16f92d0844783a = 0.0F;
            if (arg0_mee16f92d0844783a instanceof LivingEntity local13_27_mee16f92d0844783a) {
               local12_26_mee16f92d0844783a = local13_27_mee16f92d0844783a.getHealth();
            }

            Vec3 local13_29_mee16f92d0844783a = arg0_mee16f92d0844783a.getDeltaMovement();
            boolean local14_30_mee16f92d0844783a = arg0_mee16f92d0844783a.hurtOrSimulate(local4_5_mee16f92d0844783a, local10_21_mee16f92d0844783a);
            if (local14_30_mee16f92d0844783a) {
               float local15_33_mee16f92d0844783a = this.getKnockback(arg0_mee16f92d0844783a, local4_5_mee16f92d0844783a)
                  + (local8_14_mee16f92d0844783a ? 1.0F : 0.0F);
               if (local15_33_mee16f92d0844783a > 0.0F) {
                  if (arg0_mee16f92d0844783a instanceof LivingEntity local16_34_mee16f92d0844783a) {
                     local16_34_mee16f92d0844783a.knockback(
                        local15_33_mee16f92d0844783a * 0.5F,
                        Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)),
                        -Mth.cos(this.getYRot() * (float) (Math.PI / 180.0))
                     );
                  } else {
                     arg0_mee16f92d0844783a.push(
                        -Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)) * local15_33_mee16f92d0844783a * 0.5F,
                        0.1,
                        Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)) * local15_33_mee16f92d0844783a * 0.5F
                     );
                  }

                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
                  this.setSprinting(false);
               }

               if (local11_22_mee16f92d0844783a) {
                  float local16_38_mee16f92d0844783a = 1.0F + (float)this.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO) * local2_3_mee16f92d0844783a;

                  for (LivingEntity local18_40_mee16f92d0844783a : this.level()
                     .getEntitiesOfClass(LivingEntity.class, arg0_mee16f92d0844783a.getBoundingBox().inflate(1.0, 0.25, 1.0))) {
                     if (local18_40_mee16f92d0844783a != this
                        && local18_40_mee16f92d0844783a != arg0_mee16f92d0844783a
                        && !this.isAlliedTo(local18_40_mee16f92d0844783a)
                        && (!(local18_40_mee16f92d0844783a instanceof ArmorStand) || !((ArmorStand)local18_40_mee16f92d0844783a).isMarker())
                        && this.distanceToSqr(local18_40_mee16f92d0844783a) < 9.0) {
                        float local19_42_mee16f92d0844783a = this.getEnchantedDamage(
                              local18_40_mee16f92d0844783a, local16_38_mee16f92d0844783a, local4_5_mee16f92d0844783a
                           )
                           * local6_7_mee16f92d0844783a;
                        local18_40_mee16f92d0844783a.knockback(
                           0.4F, Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)), -Mth.cos(this.getYRot() * (float) (Math.PI / 180.0))
                        );
                        local18_40_mee16f92d0844783a.hurt(local4_5_mee16f92d0844783a, local19_42_mee16f92d0844783a);
                        if (this.level() instanceof ServerLevel local20_43_mee16f92d0844783a) {
                           EnchantmentHelper.doPostAttackEffects(local20_43_mee16f92d0844783a, local18_40_mee16f92d0844783a, local4_5_mee16f92d0844783a);
                        }
                     }
                  }

                  this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, this.getSoundSource(), 1.0F, 1.0F);
                  this.sweepAttack();
               }

               if (arg0_mee16f92d0844783a instanceof ServerPlayer && arg0_mee16f92d0844783a.hurtMarked) {
                  ((ServerPlayer)arg0_mee16f92d0844783a).connection.send(new ClientboundSetEntityMotionPacket(arg0_mee16f92d0844783a));
                  arg0_mee16f92d0844783a.hurtMarked = false;
                  arg0_mee16f92d0844783a.setDeltaMovement(local13_29_mee16f92d0844783a);
               }

               if (local9_19_mee16f92d0844783a) {
                  this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, this.getSoundSource(), 1.0F, 1.0F);
                  this.crit(arg0_mee16f92d0844783a);
               }

               if (!local9_19_mee16f92d0844783a && !local11_22_mee16f92d0844783a) {
                  if (local7_13_mee16f92d0844783a) {
                     this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, this.getSoundSource(), 1.0F, 1.0F);
                  } else {
                     this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_WEAK, this.getSoundSource(), 1.0F, 1.0F);
                  }
               }

               if (local5_6_mee16f92d0844783a > 0.0F) {
                  this.magicCrit(arg0_mee16f92d0844783a);
               }

               this.setLastHurtMob(arg0_mee16f92d0844783a);
               Entity local16_52_mee16f92d0844783a = arg0_mee16f92d0844783a;
               if (arg0_mee16f92d0844783a instanceof EnderDragonPart) {
                  local16_52_mee16f92d0844783a = ((EnderDragonPart)arg0_mee16f92d0844783a).parentMob;
               }

               boolean local17_54_mee16f92d0844783a = false;
               if (this.level() instanceof ServerLevel local18_55_mee16f92d0844783a) {
                  if (local16_52_mee16f92d0844783a instanceof LivingEntity local19_56_mee16f92d0844783a) {
                     local17_54_mee16f92d0844783a = local3_4_mee16f92d0844783a.hurtEnemy(local19_56_mee16f92d0844783a, this);
                  }

                  EnchantmentHelper.doPostAttackEffects(local18_55_mee16f92d0844783a, arg0_mee16f92d0844783a, local4_5_mee16f92d0844783a);
               }

               if (!this.level().isClientSide && !local3_4_mee16f92d0844783a.isEmpty() && local16_52_mee16f92d0844783a instanceof LivingEntity) {
                  if (local17_54_mee16f92d0844783a) {
                     local3_4_mee16f92d0844783a.postHurtEnemy((LivingEntity)local16_52_mee16f92d0844783a, this);
                  }

                  if (local3_4_mee16f92d0844783a.isEmpty()) {
                     if (local3_4_mee16f92d0844783a == this.getMainHandItem()) {
                        this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                     } else {
                        this.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                     }
                  }
               }

               if (arg0_mee16f92d0844783a instanceof LivingEntity) {
                  float local18_62_mee16f92d0844783a = local12_26_mee16f92d0844783a - ((LivingEntity)arg0_mee16f92d0844783a).getHealth();
                  this.awardStat(Stats.DAMAGE_DEALT, Math.round(local18_62_mee16f92d0844783a * 10.0F));
                  if (this.level() instanceof ServerLevel && local18_62_mee16f92d0844783a > 2.0F) {
                     int local19_63_mee16f92d0844783a = (int)(local18_62_mee16f92d0844783a * 0.5);
                     ((ServerLevel)this.level())
                        .sendParticles(
                           ParticleTypes.DAMAGE_INDICATOR,
                           arg0_mee16f92d0844783a.getX(),
                           arg0_mee16f92d0844783a.getY(0.5),
                           arg0_mee16f92d0844783a.getZ(),
                           local19_63_mee16f92d0844783a,
                           0.1,
                           0.0,
                           0.1,
                           0.2
                        );
                  }
               }

               this.causeFoodExhaustion(0.1F);
            } else {
               this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, this.getSoundSource(), 1.0F, 1.0F);
            }
         }
      }
   }

   @Override
   public abstract boolean isSpectator();

   protected void updatePlayerPose() {
      if (this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.SWIMMING)) {
         Pose local1_1_m6c6f4e19ca74cd7e;
         if (this.isFallFlying()) {
            local1_1_m6c6f4e19ca74cd7e = Pose.FALL_FLYING;
         } else if (this.isSleeping()) {
            local1_1_m6c6f4e19ca74cd7e = Pose.SLEEPING;
         } else if (this.isSwimming()) {
            local1_1_m6c6f4e19ca74cd7e = Pose.SWIMMING;
         } else if (this.isAutoSpinAttack()) {
            local1_1_m6c6f4e19ca74cd7e = Pose.SPIN_ATTACK;
         } else if (this.isShiftKeyDown() && !this.abilities.flying) {
            local1_1_m6c6f4e19ca74cd7e = Pose.CROUCHING;
         } else {
            local1_1_m6c6f4e19ca74cd7e = Pose.STANDING;
         }

         Pose local2_13_m6c6f4e19ca74cd7e;
         if (this.isSpectator() || this.isPassenger() || this.canPlayerFitWithinBlocksAndEntitiesWhen(local1_1_m6c6f4e19ca74cd7e)) {
            local2_13_m6c6f4e19ca74cd7e = local1_1_m6c6f4e19ca74cd7e;
         } else if (this.canPlayerFitWithinBlocksAndEntitiesWhen(Pose.CROUCHING)) {
            local2_13_m6c6f4e19ca74cd7e = Pose.CROUCHING;
         } else {
            local2_13_m6c6f4e19ca74cd7e = Pose.SWIMMING;
         }

         this.setPose(local2_13_m6c6f4e19ca74cd7e);
      }
   }

   public boolean isHurt() {
      return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
   }

   public void setReducedDebugInfo(boolean arg0_m03e1d871c330fa23) {
      this.reducedDebugInfo = arg0_m03e1d871c330fa23;
   }

   public void magicCrit(Entity arg0_me50372453b0d77d3) {
   }

   public int getXpNeededForNextLevel() {
      if (this.experienceLevel >= 30) {
         return 112 + (this.experienceLevel - 30) * 9;
      } else {
         return this.experienceLevel >= 15 ? 37 + (this.experienceLevel - 15) * 5 : 7 + this.experienceLevel * 2;
      }
   }

   protected boolean isStayingOnGroundSurface() {
      return this.isShiftKeyDown();
   }

   @Nullable
   public ItemEntity drop(ItemStack arg0_m75b7212593624a75, boolean arg1_m75b7212593624a75) {
      return this.drop(arg0_m75b7212593624a75, false, arg1_m75b7212593624a75);
   }

   public int getEnchantmentSeed() {
      return this.enchantmentSeed;
   }

   public void onUpdateAbilities() {
   }

   @Override
   protected void doWaterSplashEffect() {
      if (!this.isSpectator()) {
         super.doWaterSplashEffect();
      }
   }

   public boolean hasClientLoaded() {
      return this.clientLoaded || this.clientLoadedTimeoutTimer <= 0;
   }

   @Override
   public void onInsideBubbleColumn(boolean arg0_m022cc1ef91595fd1) {
      if (!this.getAbilities().flying) {
         super.onInsideBubbleColumn(arg0_m022cc1ef91595fd1);
      }
   }

   @Override
   public boolean isAffectedByFluids() {
      return !this.abilities.flying;
   }

   public boolean canInteractWithEntity(Entity arg0_mc270574337460ab5, double arg1_mc270574337460ab5) {
      return arg0_mc270574337460ab5.isRemoved() ? false : this.canInteractWithEntity(arg0_mc270574337460ab5.getBoundingBox(), arg1_mc270574337460ab5);
   }

   public void playNotifySound(
      SoundEvent arg0_m2b7651a1f38cf9a7, SoundSource arg1_m2b7651a1f38cf9a7, float arg2_m2b7651a1f38cf9a7, float arg3_m2b7651a1f38cf9a7
   ) {
   }

   public boolean isSecondaryUseActive() {
      return this.isShiftKeyDown();
   }

   public void updateTutorialInventoryAction(ItemStack arg0_m19449c66ca3596ae, ItemStack arg1_m19449c66ca3596ae, ClickAction arg2_m19449c66ca3596ae) {
   }

   protected boolean canPlayerFitWithinBlocksAndEntitiesWhen(Pose arg0_m9d4ec5b334030863) {
      return this.level().noCollision(this, this.getDimensions(arg0_m9d4ec5b334030863).makeBoundingBox(this.position()).deflate(1.0E-7));
   }

   public boolean isScoping() {
      return this.isUsingItem() && this.getUseItem().is(Items.SPYGLASS);
   }

   public int getSleepTimer() {
      return this.sleepCounter;
   }

   @Override
   protected Vec3 maybeBackOffFromEdge(Vec3 arg0_m89bc12691535006d, MoverType arg1_m89bc12691535006d) {
      float local3_1_m89bc12691535006d = this.maxUpStep();
      if (!this.abilities.flying
         && !(arg0_m89bc12691535006d.y > 0.0)
         && (arg1_m89bc12691535006d == MoverType.SELF || arg1_m89bc12691535006d == MoverType.PLAYER)
         && this.isStayingOnGroundSurface()
         && this.isAboveGround(local3_1_m89bc12691535006d)) {
         double local4_3_m89bc12691535006d = arg0_m89bc12691535006d.x;
         double local6_4_m89bc12691535006d = arg0_m89bc12691535006d.z;
         double local8_5_m89bc12691535006d = 0.05;
         double local10_6_m89bc12691535006d = Math.signum(local4_3_m89bc12691535006d) * 0.05;
         double local12_7_m89bc12691535006d = Math.signum(local6_4_m89bc12691535006d) * 0.05;

         while (local4_3_m89bc12691535006d != 0.0 && this.canFallAtLeast(local4_3_m89bc12691535006d, 0.0, local3_1_m89bc12691535006d)) {
            if (Math.abs(local4_3_m89bc12691535006d) <= 0.05) {
               local4_3_m89bc12691535006d = 0.0;
               break;
            }

            local4_3_m89bc12691535006d -= local10_6_m89bc12691535006d;
         }

         while (local6_4_m89bc12691535006d != 0.0 && this.canFallAtLeast(0.0, local6_4_m89bc12691535006d, local3_1_m89bc12691535006d)) {
            if (Math.abs(local6_4_m89bc12691535006d) <= 0.05) {
               local6_4_m89bc12691535006d = 0.0;
               break;
            }

            local6_4_m89bc12691535006d -= local12_7_m89bc12691535006d;
         }

         while (
            local4_3_m89bc12691535006d != 0.0
               && local6_4_m89bc12691535006d != 0.0
               && this.canFallAtLeast(local4_3_m89bc12691535006d, local6_4_m89bc12691535006d, local3_1_m89bc12691535006d)
         ) {
            if (Math.abs(local4_3_m89bc12691535006d) <= 0.05) {
               local4_3_m89bc12691535006d = 0.0;
            } else {
               local4_3_m89bc12691535006d -= local10_6_m89bc12691535006d;
            }

            if (Math.abs(local6_4_m89bc12691535006d) <= 0.05) {
               local6_4_m89bc12691535006d = 0.0;
            } else {
               local6_4_m89bc12691535006d -= local12_7_m89bc12691535006d;
            }
         }

         return new Vec3(local4_3_m89bc12691535006d, arg0_m89bc12691535006d.y, local6_4_m89bc12691535006d);
      } else {
         return arg0_m89bc12691535006d;
      }
   }

   @Override
   public void setRemainingFireTicks(int arg0_m640fd4be125f823f) {
      super.setRemainingFireTicks(this.abilities.invulnerable ? Math.min(arg0_m640fd4be125f823f, 1) : arg0_m640fd4be125f823f);
   }

   @Override
   public ItemStack getItemBySlot(EquipmentSlot arg0_m63e9f84f54c75703) {
      if (arg0_m63e9f84f54c75703 == EquipmentSlot.MAINHAND) {
         return this.inventory.getSelected();
      } else if (arg0_m63e9f84f54c75703 == EquipmentSlot.OFFHAND) {
         return this.inventory.offhand.getFirst();
      } else {
         return arg0_m63e9f84f54c75703.getType() == EquipmentSlot.Type.HUMANOID_ARMOR
            ? this.inventory.armor.get(arg0_m63e9f84f54c75703.getIndex())
            : ItemStack.EMPTY;
      }
   }

   public enum BedSleepingProblem {
      NOT_POSSIBLE_HERE,
      NOT_POSSIBLE_NOW(Component.translatable("block.minecraft.bed.no_sleep")),
      TOO_FAR_AWAY(Component.translatable("block.minecraft.bed.too_far_away")),
      OBSTRUCTED(Component.translatable("block.minecraft.bed.obstructed")),
      OTHER_PROBLEM,
      NOT_SAFE(Component.translatable("block.minecraft.bed.not_safe"));

      @Nullable
      private final Component message;

      BedSleepingProblem() {
         this.message = null;
      }

      BedSleepingProblem(Component var3) {
         this.message = var3;
      }

      @Nullable
      public Component getMessage() {
         return this.message;
      }
   }
}

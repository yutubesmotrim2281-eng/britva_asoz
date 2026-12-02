package net.minecraft.world.entity;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.RotationMoveEvent;
import britva.client.BritvaClient;
import britva.client.event.impl.MovementRotationEvent;
import britva.client.event.impl.PlayerJumpEvent;
import britva.client.event.impl.PlayerTravelEvent;
import britva.client.event.impl.SwingAnimationEvent;
import britva.client.module.impl.player.NoJumpDelay;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import org.slf4j.Logger;

public abstract class LivingEntity extends Entity implements Attackable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TAG_ACTIVE_EFFECTS = "active_effects";
   private static final ResourceLocation SPEED_MODIFIER_POWDER_SNOW_ID = ResourceLocation.withDefaultNamespace("powder_snow");
   private static final ResourceLocation SPRINTING_MODIFIER_ID = ResourceLocation.withDefaultNamespace("sprinting");
   private static final AttributeModifier SPEED_MODIFIER_SPRINTING = new AttributeModifier(
      SPRINTING_MODIFIER_ID, 0.3F, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
   );
   public static final int HAND_SLOTS = 2;
   public static final int ARMOR_SLOTS = 4;
   public static final int EQUIPMENT_SLOT_OFFSET = 98;
   public static final int ARMOR_SLOT_OFFSET = 100;
   public static final int BODY_ARMOR_OFFSET = 105;
   public static final int SWING_DURATION = 6;
   public static final int PLAYER_HURT_EXPERIENCE_TIME = 100;
   private static final int DAMAGE_SOURCE_TIMEOUT = 40;
   public static final double MIN_MOVEMENT_DISTANCE = 0.003;
   public static final double DEFAULT_BASE_GRAVITY = 0.08;
   public static final int DEATH_DURATION = 20;
   private static final int TICKS_PER_ELYTRA_FREE_FALL_EVENT = 10;
   private static final int FREE_FALL_EVENTS_PER_ELYTRA_BREAK = 2;
   public static final float BASE_JUMP_POWER = 0.42F;
   private static final double MAX_LINE_OF_SIGHT_TEST_RANGE = 128.0;
   protected static final int LIVING_ENTITY_FLAG_IS_USING = 1;
   protected static final int LIVING_ENTITY_FLAG_OFF_HAND = 2;
   protected static final int LIVING_ENTITY_FLAG_SPIN_ATTACK = 4;
   protected static final EntityDataAccessor<Byte> DATA_LIVING_ENTITY_FLAGS = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Float> DATA_HEALTH_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<List<ParticleOptions>> DATA_EFFECT_PARTICLES = SynchedEntityData.defineId(
      LivingEntity.class, EntityDataSerializers.PARTICLES
   );
   private static final EntityDataAccessor<Boolean> DATA_EFFECT_AMBIENCE_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_ARROW_COUNT_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> DATA_STINGER_COUNT_ID = SynchedEntityData.defineId(LivingEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Optional<BlockPos>> SLEEPING_POS_ID = SynchedEntityData.defineId(
      LivingEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS
   );
   private static final int PARTICLE_FREQUENCY_WHEN_INVISIBLE = 15;
   protected static final EntityDimensions SLEEPING_DIMENSIONS = EntityDimensions.fixed(0.2F, 0.2F).withEyeHeight(0.2F);
   public static final float EXTRA_RENDER_CULLING_SIZE_WITH_BIG_HAT = 0.5F;
   public static final float DEFAULT_BABY_SCALE = 0.5F;
   public static final String ATTRIBUTES_FIELD = "attributes";
   public static final Predicate<LivingEntity> PLAYER_NOT_WEARING_DISGUISE_ITEM = arg0_ma8bb55c87519af09 -> {
      if (arg0_ma8bb55c87519af09 instanceof Player local1_1_ma8bb55c87519af09) {
         ItemStack local2_2_ma8bb55c87519af09 = local1_1_ma8bb55c87519af09.getItemBySlot(EquipmentSlot.HEAD);
         return !local2_2_ma8bb55c87519af09.is(ItemTags.GAZE_DISGUISE_EQUIPMENT);
      } else {
         return true;
      }
   };
   private final AttributeMap attributes;
   private final CombatTracker combatTracker = new CombatTracker(this);
   private final Map<Holder<MobEffect>, MobEffectInstance> activeEffects = Maps.newHashMap();
   private final NonNullList<ItemStack> lastHandItemStacks = NonNullList.withSize(2, ItemStack.EMPTY);
   private final NonNullList<ItemStack> lastArmorItemStacks = NonNullList.withSize(4, ItemStack.EMPTY);
   private ItemStack lastBodyItemStack = ItemStack.EMPTY;
   public boolean swinging;
   private boolean discardFriction = false;
   public InteractionHand swingingArm;
   public int swingTime;
   public int removeArrowTime;
   public int removeStingerTime;
   public int hurtTime;
   public int hurtDuration;
   public int deathTime;
   public float oAttackAnim;
   public float attackAnim;
   private RotationMoveEvent jumpRotationEvent;
   private RotationMoveEvent elytraRotationEvent;
   protected int attackStrengthTicker;
   public final WalkAnimationState walkAnimation = new WalkAnimationState();
   public final int invulnerableDuration = 20;
   public final float timeOffs;
   public final float rotA;
   public float yBodyRot;
   public float yBodyRotO;
   public float yHeadRot;
   public float yHeadRotO;
   public final ElytraAnimationState elytraAnimationState = new ElytraAnimationState(this);
   @Nullable
   protected Player lastHurtByPlayer;
   protected int lastHurtByPlayerTime;
   protected boolean dead;
   protected int noActionTime;
   protected float oRun;
   protected float run;
   protected float animStep;
   protected float animStepO;
   protected float rotOffs;
   protected float lastHurt;
   protected boolean jumping;
   public float xxa;
   public float yya;
   public float zza;
   protected int lerpSteps;
   protected double lerpX;
   protected double lerpY;
   protected double lerpZ;
   protected double lerpYRot;
   protected double lerpXRot;
   protected double lerpYHeadRot;
   protected int lerpHeadSteps;
   private boolean effectsDirty = true;
   @Nullable
   private LivingEntity lastHurtByMob;
   private int lastHurtByMobTimestamp;
   @Nullable
   private LivingEntity lastHurtMob;
   private int lastHurtMobTimestamp;
   private float speed;
   private int noJumpDelay;
   private float absorptionAmount;
   protected ItemStack useItem = ItemStack.EMPTY;
   protected int useItemRemaining;
   protected int fallFlyTicks;
   private BlockPos lastPos;
   private Optional<BlockPos> lastClimbablePos = Optional.empty();
   @Nullable
   private DamageSource lastDamageSource;
   private long lastDamageStamp;
   protected int autoSpinAttackTicks;
   protected float autoSpinAttackDmg;
   @Nullable
   protected ItemStack autoSpinAttackItemStack;
   private float swimAmount;
   private float swimAmountO;
   protected Brain<?> brain;
   private boolean skipDropExperience;
   private final EnumMap<EquipmentSlot, Reference2ObjectMap<Enchantment, Set<EnchantmentLocationBasedEffect>>> activeLocationDependentEnchantments = new EnumMap<>(
      EquipmentSlot.class
   );
   protected float appliedScale = 1.0F;

   @Override
   public Vec3 getRelativePortalPosition(Direction.Axis arg0_m004fe04cc66baf15, BlockUtil.FoundRectangle arg1_m004fe04cc66baf15) {
      return resetForwardDirectionOfRelativePortalPosition(super.getRelativePortalPosition(arg0_m004fe04cc66baf15, arg1_m004fe04cc66baf15));
   }

   private void handleHandSwap(Map<EquipmentSlot, ItemStack> arg0_m2c2973ee6c9684d2) {
      ItemStack local2_1_m2c2973ee6c9684d2 = arg0_m2c2973ee6c9684d2.get(EquipmentSlot.MAINHAND);
      ItemStack local3_2_m2c2973ee6c9684d2 = arg0_m2c2973ee6c9684d2.get(EquipmentSlot.OFFHAND);
      if (local2_1_m2c2973ee6c9684d2 != null
         && local3_2_m2c2973ee6c9684d2 != null
         && ItemStack.matches(local2_1_m2c2973ee6c9684d2, this.getLastHandItem(EquipmentSlot.OFFHAND))
         && ItemStack.matches(local3_2_m2c2973ee6c9684d2, this.getLastHandItem(EquipmentSlot.MAINHAND))) {
         ((ServerLevel)this.level()).getChunkSource().broadcast(this, new ClientboundEntityEventPacket(this, (byte)55));
         arg0_m2c2973ee6c9684d2.remove(EquipmentSlot.MAINHAND);
         arg0_m2c2973ee6c9684d2.remove(EquipmentSlot.OFFHAND);
         this.setLastHandItem(EquipmentSlot.MAINHAND, local2_1_m2c2973ee6c9684d2.copy());
         this.setLastHandItem(EquipmentSlot.OFFHAND, local3_2_m2c2973ee6c9684d2.copy());
      }
   }

   @Override
   public float getVisualRotationYInDegrees() {
      return this.yBodyRot;
   }

   private ItemStack getLastArmorItem(EquipmentSlot arg0_mf3b5ed59ebcd253b) {
      return this.lastArmorItemStacks.get(arg0_mf3b5ed59ebcd253b.getIndex());
   }

   private void stopLocationBasedEffects(ItemStack arg0_m5b70ddbf2b5f185f, EquipmentSlot arg1_m5b70ddbf2b5f185f, AttributeMap arg2_m5b70ddbf2b5f185f) {
      arg0_m5b70ddbf2b5f185f.forEachModifier(arg1_m5b70ddbf2b5f185f, (arg1_m458ebac21b7df225, arg2_m458ebac21b7df225) -> {
         AttributeInstance local3_1_m458ebac21b7df225 = arg2_m5b70ddbf2b5f185f.getInstance(arg1_m458ebac21b7df225);
         if (local3_1_m458ebac21b7df225 != null) {
            local3_1_m458ebac21b7df225.removeModifier(arg2_m458ebac21b7df225);
         }
      });
      EnchantmentHelper.stopLocationBasedEffects(arg0_m5b70ddbf2b5f185f, this, arg1_m5b70ddbf2b5f185f);
   }

   public boolean canAttack(LivingEntity arg0_m3d1821bf73ec23a6) {
      return arg0_m3d1821bf73ec23a6 instanceof Player && this.level().getDifficulty() == Difficulty.PEACEFUL
         ? false
         : arg0_m3d1821bf73ec23a6.canBeSeenAsEnemy();
   }

   protected Brain<?> makeBrain(Dynamic<?> arg0_mc12d1c033a3c10a5) {
      return this.brainProvider().makeBrain(arg0_mc12d1c033a3c10a5);
   }

   private void setLastArmorItem(EquipmentSlot arg0_m1afad91affd003bc, ItemStack arg1_m1afad91affd003bc) {
      this.lastArmorItemStacks.set(arg0_m1afad91affd003bc.getIndex(), arg1_m1afad91affd003bc);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m6f6b2c5c71e89b1e) {
      super.onSyncedDataUpdated(arg0_m6f6b2c5c71e89b1e);
      if (SLEEPING_POS_ID.equals(arg0_m6f6b2c5c71e89b1e)) {
         if (this.level().isClientSide) {
            this.getSleepingPos().ifPresent(this::setPosToBed);
         }
      } else if (DATA_LIVING_ENTITY_FLAGS.equals(arg0_m6f6b2c5c71e89b1e) && this.level().isClientSide) {
         if (this.isUsingItem() && this.useItem.isEmpty()) {
            this.useItem = this.getItemInHand(this.getUsedItemHand());
            if (!this.useItem.isEmpty()) {
               this.useItemRemaining = this.useItem.getUseDuration(this);
            }
         } else if (!this.isUsingItem() && !this.useItem.isEmpty()) {
            this.useItem = ItemStack.EMPTY;
            this.useItemRemaining = 0;
         }
      }
   }

   protected int getBaseExperienceReward(ServerLevel arg0_m1127199014d2bf6c) {
      return 0;
   }

   protected LivingEntity(EntityType<? extends LivingEntity> arg0_m63ab410ea22e9742, Level arg1_m63ab410ea22e9742) {
      super(arg0_m63ab410ea22e9742, arg1_m63ab410ea22e9742);
      this.attributes = new AttributeMap(DefaultAttributes.getSupplier(arg0_m63ab410ea22e9742));
      this.setHealth(this.getMaxHealth());
      this.blocksBuilding = true;
      this.rotA = (float)((Math.random() + 1.0) * 0.01F);
      this.reapplyPosition();
      this.timeOffs = (float)Math.random() * 12398.0F;
      this.setYRot((float)(Math.random() * (float) (Math.PI * 2)));
      this.yHeadRot = this.getYRot();
      NbtOps local3_1_m63ab410ea22e9742 = NbtOps.INSTANCE;
      this.brain = this.makeBrain(
         new Dynamic<>(
            local3_1_m63ab410ea22e9742,
            local3_1_m63ab410ea22e9742.createMap(ImmutableMap.of(local3_1_m63ab410ea22e9742.createString("memories"), local3_1_m63ab410ea22e9742.emptyMap()))
         )
      );
   }

   public double getVisibilityPercent(@Nullable Entity arg0_m9ed14f5272a82af5) {
      double local2_1_m9ed14f5272a82af5 = 1.0;
      if (this.isDiscrete()) {
         local2_1_m9ed14f5272a82af5 *= 0.8;
      }

      if (this.isInvisible()) {
         float local4_3_m9ed14f5272a82af5 = this.getArmorCoverPercentage();
         if (local4_3_m9ed14f5272a82af5 < 0.1F) {
            local4_3_m9ed14f5272a82af5 = 0.1F;
         }

         local2_1_m9ed14f5272a82af5 *= 0.7 * local4_3_m9ed14f5272a82af5;
      }

      if (arg0_m9ed14f5272a82af5 != null) {
         ItemStack local4_6_m9ed14f5272a82af5 = this.getItemBySlot(EquipmentSlot.HEAD);
         EntityType<?> local5_7_m9ed14f5272a82af5 = arg0_m9ed14f5272a82af5.getType();
         if (local5_7_m9ed14f5272a82af5 == EntityType.SKELETON && local4_6_m9ed14f5272a82af5.is(Items.SKELETON_SKULL)
            || local5_7_m9ed14f5272a82af5 == EntityType.ZOMBIE && local4_6_m9ed14f5272a82af5.is(Items.ZOMBIE_HEAD)
            || local5_7_m9ed14f5272a82af5 == EntityType.PIGLIN && local4_6_m9ed14f5272a82af5.is(Items.PIGLIN_HEAD)
            || local5_7_m9ed14f5272a82af5 == EntityType.PIGLIN_BRUTE && local4_6_m9ed14f5272a82af5.is(Items.PIGLIN_HEAD)
            || local5_7_m9ed14f5272a82af5 == EntityType.CREEPER && local4_6_m9ed14f5272a82af5.is(Items.CREEPER_HEAD)) {
            local2_1_m9ed14f5272a82af5 *= 0.5;
         }
      }

      return local2_1_m9ed14f5272a82af5;
   }

   protected void dropExperience(ServerLevel arg0_md4efe358e288a640, @Nullable Entity arg1_md4efe358e288a640) {
      if (!this.wasExperienceConsumed()
         && (
            this.isAlwaysExperienceDropper()
               || this.lastHurtByPlayerTime > 0 && this.shouldDropExperience() && arg0_md4efe358e288a640.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)
         )) {
         ExperienceOrb.award(arg0_md4efe358e288a640, this.position(), this.getExperienceReward(arg0_md4efe358e288a640, arg1_md4efe358e288a640));
      }
   }

   @Override
   public void lookAt(EntityAnchorArgument.Anchor arg0_m7e4b6c7d19982973, Vec3 arg1_m7e4b6c7d19982973) {
      super.lookAt(arg0_m7e4b6c7d19982973, arg1_m7e4b6c7d19982973);
      this.yHeadRotO = this.yHeadRot;
      this.yBodyRot = this.yHeadRot;
      this.yBodyRotO = this.yBodyRot;
   }

   public final boolean canBreatheUnderwater() {
      return this.getType().is(EntityTypeTags.CAN_BREATHE_UNDER_WATER);
   }

   protected void dropFromLootTable(ServerLevel arg0_ma6257f38056452df, DamageSource arg1_ma6257f38056452df, boolean arg2_ma6257f38056452df) {
      Optional<ResourceKey<LootTable>> local4_1_ma6257f38056452df = this.getLootTable();
      if (!local4_1_ma6257f38056452df.isEmpty()) {
         LootTable local5_2_ma6257f38056452df = arg0_ma6257f38056452df.getServer().reloadableRegistries().getLootTable(local4_1_ma6257f38056452df.get());
         LootParams.Builder local6_3_ma6257f38056452df = new LootParams.Builder(arg0_ma6257f38056452df)
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.DAMAGE_SOURCE, arg1_ma6257f38056452df)
            .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, arg1_ma6257f38056452df.getEntity())
            .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, arg1_ma6257f38056452df.getDirectEntity());
         if (arg2_ma6257f38056452df && this.lastHurtByPlayer != null) {
            local6_3_ma6257f38056452df = local6_3_ma6257f38056452df.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, this.lastHurtByPlayer)
               .withLuck(this.lastHurtByPlayer.getLuck());
         }

         LootParams local7_5_ma6257f38056452df = local6_3_ma6257f38056452df.create(LootContextParamSets.ENTITY);
         local5_2_ma6257f38056452df.getRandomItems(
            local7_5_ma6257f38056452df, this.getLootTableSeed(), arg1_m122954eb143ab4d5 -> this.spawnAtLocation(arg0_ma6257f38056452df, arg1_m122954eb143ab4d5)
         );
      }
   }

   @Nullable
   public LivingEntity getLastHurtByMob() {
      return this.lastHurtByMob;
   }

   @Nullable
   public LivingEntity getLastHurtMob() {
      return this.lastHurtMob;
   }

   private void updateGlowingStatus() {
      boolean local1_1_m62b35c2d84b4ed3b = this.isCurrentlyGlowing();
      if (this.getSharedFlag(6) != local1_1_m62b35c2d84b4ed3b) {
         this.setSharedFlag(6, local1_1_m62b35c2d84b4ed3b);
      }
   }

   public LivingEntity.Fallsounds getFallSounds() {
      return new LivingEntity.Fallsounds(SoundEvents.GENERIC_SMALL_FALL, SoundEvents.GENERIC_BIG_FALL);
   }

   protected void lerpHeadRotationStep(int arg0_md78b0485a943576b, double arg1_md78b0485a943576b) {
      this.yHeadRot = (float)Mth.rotLerp(1.0 / arg0_md78b0485a943576b, this.yHeadRot, arg1_md78b0485a943576b);
   }

   @Nonnull
   @Override
   public ItemStack getWeaponItem() {
      return this.getMainHandItem();
   }

   public boolean removeEffect(Holder<MobEffect> arg0_m241bed3e59d4399f) {
      MobEffectInstance local2_1_m241bed3e59d4399f = this.removeEffectNoUpdate(arg0_m241bed3e59d4399f);
      if (local2_1_m241bed3e59d4399f != null) {
         this.onEffectsRemoved(List.of(local2_1_m241bed3e59d4399f));
         return true;
      } else {
         return false;
      }
   }

   protected float getMaxHeadRotationRelativeToBody() {
      return 50.0F;
   }

   public void setNoActionTime(int arg0_m00b2a22f1e27e525) {
      this.noActionTime = arg0_m00b2a22f1e27e525;
   }

   public boolean isBlocking() {
      return this.getItemBlockingWith() != null;
   }

   public Iterable<ItemStack> getArmorAndBodyArmorSlots() {
      return this.getArmorSlots();
   }

   public boolean canStandOnFluid(FluidState arg0_m2a9f9911b2f6b5a8) {
      return false;
   }

   @Override
   public void animateHurt(float arg0_m1b8bb742fd212672) {
      this.hurtDuration = 10;
      this.hurtTime = this.hurtDuration;
   }

   public abstract void setItemSlot(EquipmentSlot var1, ItemStack var2);

   public boolean hasEffect(Holder<MobEffect> arg0_m2efe964dab6d2ab5) {
      return this.activeEffects.containsKey(arg0_m2efe964dab6d2ab5);
   }

   public void setLastHurtByMob(@Nullable LivingEntity arg0_m791f2343dfec7c0f) {
      this.lastHurtByMob = arg0_m791f2343dfec7c0f;
      this.lastHurtByMobTimestamp = this.tickCount;
   }

   public void skipDropExperience() {
      this.skipDropExperience = true;
   }

   @Override
   public boolean isVisuallySwimming() {
      return super.isVisuallySwimming() || !this.isFallFlying() && this.hasPose(Pose.FALL_FLYING);
   }

   protected void removeEffectParticles() {
      this.entityData.set(DATA_EFFECT_PARTICLES, List.of());
   }

   public float getVoicePitch() {
      return this.isBaby()
         ? (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.5F
         : (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F;
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return SoundEvents.GENERIC_DEATH;
   }

   public CombatTracker getCombatTracker() {
      return this.combatTracker;
   }

   public long getLootTableSeed() {
      return 0L;
   }

   public boolean canBeSeenAsEnemy() {
      return !this.isInvulnerable() && this.canBeSeenByAnyone();
   }

   public double getAttributeValue(Holder<Attribute> arg0_m4899878c2dc91e6c) {
      return this.getAttributes().getValue(arg0_m4899878c2dc91e6c);
   }

   public Optional<BlockPos> getSleepingPos() {
      return this.entityData.get(SLEEPING_POS_ID);
   }

   protected int calculateFallDamage(float arg0_m18fe82c855d4d76f, float arg1_m18fe82c855d4d76f) {
      if (this.getType().is(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
         return 0;
      }

      float local3_2_m18fe82c855d4d76f = (float)this.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
      float local4_3_m18fe82c855d4d76f = arg0_m18fe82c855d4d76f - local3_2_m18fe82c855d4d76f;
      return Mth.ceil(local4_3_m18fe82c855d4d76f * arg1_m18fe82c855d4d76f * this.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER));
   }

   public ItemStack getItemInHand(InteractionHand arg0_md84e18abdbb5fe9d) {
      if (arg0_md84e18abdbb5fe9d == InteractionHand.MAIN_HAND) {
         return this.getItemBySlot(EquipmentSlot.MAINHAND);
      } else if (arg0_md84e18abdbb5fe9d == InteractionHand.OFF_HAND) {
         return this.getItemBySlot(EquipmentSlot.OFFHAND);
      } else {
         throw new IllegalArgumentException("Invalid hand " + arg0_md84e18abdbb5fe9d);
      }
   }

   @Override
   public void rideTick() {
      super.rideTick();
      this.oRun = this.run;
      this.run = 0.0F;
      this.resetFallDistance();
   }

   private boolean checkTotemDeathProtection(DamageSource arg0_mabbbfc7bdd7ec6be) {
      if (arg0_mabbbfc7bdd7ec6be.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }

      ItemStack local2_2_mabbbfc7bdd7ec6be = null;
      DeathProtection local3_3_mabbbfc7bdd7ec6be = null;

      for (InteractionHand local7_5_mabbbfc7bdd7ec6be : InteractionHand.values()) {
         ItemStack local8_6_mabbbfc7bdd7ec6be = this.getItemInHand(local7_5_mabbbfc7bdd7ec6be);
         local3_3_mabbbfc7bdd7ec6be = local8_6_mabbbfc7bdd7ec6be.get(DataComponents.DEATH_PROTECTION);
         if (local3_3_mabbbfc7bdd7ec6be != null) {
            local2_2_mabbbfc7bdd7ec6be = local8_6_mabbbfc7bdd7ec6be.copy();
            local8_6_mabbbfc7bdd7ec6be.shrink(1);
            break;
         }
      }

      if (local2_2_mabbbfc7bdd7ec6be != null) {
         if (this instanceof ServerPlayer local4_9_mabbbfc7bdd7ec6be) {
            local4_9_mabbbfc7bdd7ec6be.awardStat(Stats.ITEM_USED.get(local2_2_mabbbfc7bdd7ec6be.getItem()));
            CriteriaTriggers.USED_TOTEM.trigger(local4_9_mabbbfc7bdd7ec6be, local2_2_mabbbfc7bdd7ec6be);
            this.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
         }

         this.setHealth(1.0F);
         local3_3_mabbbfc7bdd7ec6be.applyEffects(local2_2_mabbbfc7bdd7ec6be, this);
         this.level().broadcastEntityEvent(this, (byte)35);
      }

      return local3_3_mabbbfc7bdd7ec6be != null;
   }

   public ItemStack getUseItem() {
      return this.useItem;
   }

   protected float getJumpPower() {
      return this.getJumpPower(1.0F);
   }

   private void travelInFluid(Vec3 arg0_m3cc64b82c94b24b2) {
      boolean local2_3_m3cc64b82c94b24b2 = this.getDeltaMovement().y <= 0.0;
      double local3_4_m3cc64b82c94b24b2 = this.getY();
      double local5_5_m3cc64b82c94b24b2 = this.getEffectiveGravity();
      if (this.isInWater()) {
         float local7_8_m3cc64b82c94b24b2 = this.isSprinting() ? 0.9F : this.getWaterSlowDown();
         float local8_9_m3cc64b82c94b24b2 = 0.02F;
         float local9_10_m3cc64b82c94b24b2 = (float)this.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
         if (!this.onGround()) {
            local9_10_m3cc64b82c94b24b2 *= 0.5F;
         }

         if (local9_10_m3cc64b82c94b24b2 > 0.0F) {
            local7_8_m3cc64b82c94b24b2 += (0.54600006F - local7_8_m3cc64b82c94b24b2) * local9_10_m3cc64b82c94b24b2;
            local8_9_m3cc64b82c94b24b2 += (this.getSpeed() - local8_9_m3cc64b82c94b24b2) * local9_10_m3cc64b82c94b24b2;
         }

         if (this.hasEffect(MobEffects.DOLPHINS_GRACE)) {
            local7_8_m3cc64b82c94b24b2 = 0.96F;
         }

         this.moveRelative(local8_9_m3cc64b82c94b24b2, arg0_m3cc64b82c94b24b2);
         this.move(MoverType.SELF, this.getDeltaMovement());
         Vec3 local10_14_m3cc64b82c94b24b2 = this.getDeltaMovement();
         if (this.horizontalCollision && this.onClimbable()) {
            local10_14_m3cc64b82c94b24b2 = new Vec3(local10_14_m3cc64b82c94b24b2.x, 0.2, local10_14_m3cc64b82c94b24b2.z);
         }

         local10_14_m3cc64b82c94b24b2 = local10_14_m3cc64b82c94b24b2.multiply(local7_8_m3cc64b82c94b24b2, 0.8F, local7_8_m3cc64b82c94b24b2);
         this.setDeltaMovement(this.getFluidFallingAdjustedMovement(local5_5_m3cc64b82c94b24b2, local2_3_m3cc64b82c94b24b2, local10_14_m3cc64b82c94b24b2));
      } else {
         this.moveRelative(0.02F, arg0_m3cc64b82c94b24b2);
         this.move(MoverType.SELF, this.getDeltaMovement());
         if (this.getFluidHeight(FluidTags.LAVA) <= this.getFluidJumpThreshold()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.5, 0.8F, 0.5));
            Vec3 local7_18_m3cc64b82c94b24b2 = this.getFluidFallingAdjustedMovement(
               local5_5_m3cc64b82c94b24b2, local2_3_m3cc64b82c94b24b2, this.getDeltaMovement()
            );
            this.setDeltaMovement(local7_18_m3cc64b82c94b24b2);
         } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
         }

         if (local5_5_m3cc64b82c94b24b2 != 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -local5_5_m3cc64b82c94b24b2 / 4.0, 0.0));
         }
      }

      Vec3 local7_23_m3cc64b82c94b24b2 = this.getDeltaMovement();
      if (this.horizontalCollision
         && this.isFree(
            local7_23_m3cc64b82c94b24b2.x, local7_23_m3cc64b82c94b24b2.y + 0.6F - this.getY() + local3_4_m3cc64b82c94b24b2, local7_23_m3cc64b82c94b24b2.z
         )) {
         this.setDeltaMovement(local7_23_m3cc64b82c94b24b2.x, 0.3F, local7_23_m3cc64b82c94b24b2.z);
      }
   }

   protected float getDamageAfterMagicAbsorb(DamageSource arg0_me84ca135e8a23427, float arg1_me84ca135e8a23427) {
      if (arg0_me84ca135e8a23427.is(DamageTypeTags.BYPASSES_EFFECTS)) {
         return arg1_me84ca135e8a23427;
      }

      if (this.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !arg0_me84ca135e8a23427.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
         int local3_2_me84ca135e8a23427 = (this.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() + 1) * 5;
         int local4_3_me84ca135e8a23427 = 25 - local3_2_me84ca135e8a23427;
         float local5_4_me84ca135e8a23427 = arg1_me84ca135e8a23427 * local4_3_me84ca135e8a23427;
         float local6_5_me84ca135e8a23427 = arg1_me84ca135e8a23427;
         arg1_me84ca135e8a23427 = Math.max(local5_4_me84ca135e8a23427 / 25.0F, 0.0F);
         float local7_6_me84ca135e8a23427 = local6_5_me84ca135e8a23427 - arg1_me84ca135e8a23427;
         if (local7_6_me84ca135e8a23427 > 0.0F && local7_6_me84ca135e8a23427 < 3.4028235E37F) {
            if (this instanceof ServerPlayer) {
               ((ServerPlayer)this).awardStat(Stats.DAMAGE_RESISTED, Math.round(local7_6_me84ca135e8a23427 * 10.0F));
            } else if (arg0_me84ca135e8a23427.getEntity() instanceof ServerPlayer) {
               ((ServerPlayer)arg0_me84ca135e8a23427.getEntity()).awardStat(Stats.DAMAGE_DEALT_RESISTED, Math.round(local7_6_me84ca135e8a23427 * 10.0F));
            }
         }
      }

      if (arg1_me84ca135e8a23427 <= 0.0F) {
         return 0.0F;
      }

      if (arg0_me84ca135e8a23427.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
         return arg1_me84ca135e8a23427;
      }

      float local3_12_me84ca135e8a23427;
      if (this.level() instanceof ServerLevel local4_11_me84ca135e8a23427) {
         local3_12_me84ca135e8a23427 = EnchantmentHelper.getDamageProtection(local4_11_me84ca135e8a23427, this, arg0_me84ca135e8a23427);
      } else {
         local3_12_me84ca135e8a23427 = 0.0F;
      }

      if (local3_12_me84ca135e8a23427 > 0.0F) {
         arg1_me84ca135e8a23427 = CombatRules.getDamageAfterMagicAbsorb(arg1_me84ca135e8a23427, local3_12_me84ca135e8a23427);
      }

      return arg1_me84ca135e8a23427;
   }

   public void stopSleeping() {
      this.getSleepingPos()
         .filter(this.level()::hasChunkAt)
         .ifPresent(
            arg0_m76d4e9ef8c05c49b -> {
               BlockState local2_1_m76d4e9ef8c05c49b = this.level().getBlockState(arg0_m76d4e9ef8c05c49b);
               if (local2_1_m76d4e9ef8c05c49b.getBlock() instanceof BedBlock) {
                  Direction local3_2_m76d4e9ef8c05c49b = local2_1_m76d4e9ef8c05c49b.getValue(BedBlock.FACING);
                  this.level().setBlock(arg0_m76d4e9ef8c05c49b, local2_1_m76d4e9ef8c05c49b.setValue(BedBlock.OCCUPIED, false), 3);
                  Vec3 local4_3_m76d4e9ef8c05c49b = BedBlock.findStandUpPosition(
                        this.getType(), this.level(), arg0_m76d4e9ef8c05c49b, local3_2_m76d4e9ef8c05c49b, this.getYRot()
                     )
                     .orElseGet(() -> {
                        BlockPos local1_1_mc161a78a1eb0bf5f = arg0_m76d4e9ef8c05c49b.above();
                        return new Vec3(
                           local1_1_mc161a78a1eb0bf5f.getX() + 0.5, local1_1_mc161a78a1eb0bf5f.getY() + 0.1, local1_1_mc161a78a1eb0bf5f.getZ() + 0.5
                        );
                     });
                  Vec3 local5_4_m76d4e9ef8c05c49b = Vec3.atBottomCenterOf(arg0_m76d4e9ef8c05c49b).subtract(local4_3_m76d4e9ef8c05c49b).normalize();
                  float local6_5_m76d4e9ef8c05c49b = (float)Mth.wrapDegrees(
                     Mth.atan2(local5_4_m76d4e9ef8c05c49b.z, local5_4_m76d4e9ef8c05c49b.x) * 180.0 / (float) Math.PI - 90.0
                  );
                  this.setPos(local4_3_m76d4e9ef8c05c49b.x, local4_3_m76d4e9ef8c05c49b.y, local4_3_m76d4e9ef8c05c49b.z);
                  this.setYRot(local6_5_m76d4e9ef8c05c49b);
                  this.setXRot(0.0F);
               }
            }
         );
      Vec3 local1_1_m958e994d305316cc = this.position();
      this.setPose(Pose.STANDING);
      this.setPos(local1_1_m958e994d305316cc.x, local1_1_m958e994d305316cc.y, local1_1_m958e994d305316cc.z);
      this.clearSleepingPos();
   }

   @Override
   public void igniteForTicks(int arg0_md59fe9f2c002514c) {
      super.igniteForTicks(Mth.ceil(arg0_md59fe9f2c002514c * this.getAttributeValue(Attributes.BURNING_TIME)));
   }

   @Override
   public double lerpTargetZ() {
      return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
   }

   private static SlotAccess createEquipmentSlotAccess(LivingEntity arg0_m6691aaeeb88fd203, EquipmentSlot arg1_m6691aaeeb88fd203) {
      return arg1_m6691aaeeb88fd203 != EquipmentSlot.HEAD
            && arg1_m6691aaeeb88fd203 != EquipmentSlot.MAINHAND
            && arg1_m6691aaeeb88fd203 != EquipmentSlot.OFFHAND
         ? SlotAccess.forEquipmentSlot(
            arg0_m6691aaeeb88fd203,
            arg1_m6691aaeeb88fd203,
            arg2_mb20fa1b44d7f33cd -> arg2_mb20fa1b44d7f33cd.isEmpty()
               || arg0_m6691aaeeb88fd203.getEquipmentSlotForItem(arg2_mb20fa1b44d7f33cd) == arg1_m6691aaeeb88fd203
         )
         : SlotAccess.forEquipmentSlot(arg0_m6691aaeeb88fd203, arg1_m6691aaeeb88fd203);
   }

   @Nullable
   protected Player resolvePlayerResponsibleForDamage(DamageSource arg0_m9284f35d92cd5770) {
      Entity local2_1_m9284f35d92cd5770 = arg0_m9284f35d92cd5770.getEntity();
      if (local2_1_m9284f35d92cd5770 instanceof Player local3_2_m9284f35d92cd5770) {
         this.lastHurtByPlayerTime = 100;
         this.lastHurtByPlayer = local3_2_m9284f35d92cd5770;
         return local3_2_m9284f35d92cd5770;
      } else if (local2_1_m9284f35d92cd5770 instanceof Wolf local4_4_m9284f35d92cd5770 && local4_4_m9284f35d92cd5770.isTame()) {
         this.lastHurtByPlayerTime = 100;
         if (local4_4_m9284f35d92cd5770.getOwner() instanceof Player local5_5_m9284f35d92cd5770) {
            this.lastHurtByPlayer = local5_5_m9284f35d92cd5770;
         } else {
            this.lastHurtByPlayer = null;
         }

         return this.lastHurtByPlayer;
      } else {
         return null;
      }
   }

   protected AABB getHitbox() {
      AABB local1_1_m00a3c67017cc3ead = this.getBoundingBox();
      Entity local2_2_m00a3c67017cc3ead = this.getVehicle();
      if (local2_2_m00a3c67017cc3ead != null) {
         Vec3 local3_3_m00a3c67017cc3ead = local2_2_m00a3c67017cc3ead.getPassengerRidingPosition(this);
         return local1_1_m00a3c67017cc3ead.setMinY(Math.max(local3_3_m00a3c67017cc3ead.y, local1_1_m00a3c67017cc3ead.minY));
      } else {
         return local1_1_m00a3c67017cc3ead;
      }
   }

   protected void removeFrost() {
      AttributeInstance local1_1_mcb1b420241295466 = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (local1_1_mcb1b420241295466 != null && local1_1_mcb1b420241295466.getModifier(SPEED_MODIFIER_POWDER_SNOW_ID) != null) {
         local1_1_mcb1b420241295466.removeModifier(SPEED_MODIFIER_POWDER_SNOW_ID);
      }
   }

   protected float getWaterSlowDown() {
      return 0.8F;
   }

   protected boolean canGlide() {
      if (!this.onGround() && !this.isPassenger() && !this.hasEffect(MobEffects.LEVITATION)) {
         for (EquipmentSlot local2_2_m71e139537047a96a : EquipmentSlot.VALUES) {
            if (canGlideUsing(this.getItemBySlot(local2_2_m71e139537047a96a), local2_2_m71e139537047a96a)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public float getSwimAmount(float arg0_me798c2e91b420c88) {
      return Mth.lerp(arg0_me798c2e91b420c88, this.swimAmountO, this.swimAmount);
   }

   protected float getKnockback(Entity arg0_m2e05d93f57f64c81, DamageSource arg1_m2e05d93f57f64c81) {
      float local3_1_m2e05d93f57f64c81 = (float)this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
      return this.level() instanceof ServerLevel local4_2_m2e05d93f57f64c81
         ? EnchantmentHelper.modifyKnockback(
            local4_2_m2e05d93f57f64c81, this.getWeaponItem(), arg0_m2e05d93f57f64c81, arg1_m2e05d93f57f64c81, local3_1_m2e05d93f57f64c81
         )
         : local3_1_m2e05d93f57f64c81;
   }

   public boolean equipmentHasChanged(ItemStack arg0_m1a6da21a9f8b212d, ItemStack arg1_m1a6da21a9f8b212d) {
      return !ItemStack.matches(arg1_m1a6da21a9f8b212d, arg0_m1a6da21a9f8b212d);
   }

   public boolean canBeSeenByAnyone() {
      return !this.isSpectator() && this.isAlive();
   }

   public float getArmorCoverPercentage() {
      Iterable<ItemStack> local1_1_mfca6be8a9900d5e4 = this.getArmorSlots();
      int local2_2_mfca6be8a9900d5e4 = 0;
      int local3_3_mfca6be8a9900d5e4 = 0;

      for (ItemStack local5_5_mfca6be8a9900d5e4 : local1_1_mfca6be8a9900d5e4) {
         if (!local5_5_mfca6be8a9900d5e4.isEmpty()) {
            local3_3_mfca6be8a9900d5e4++;
         }

         local2_2_mfca6be8a9900d5e4++;
      }

      return local2_2_mfca6be8a9900d5e4 > 0 ? (float)local3_3_mfca6be8a9900d5e4 / local2_2_mfca6be8a9900d5e4 : 0.0F;
   }

   public float getSpeed() {
      return this.speed;
   }

   public float getJumpBoostPower() {
      return this.hasEffect(MobEffects.JUMP) ? 0.1F * (this.getEffect(MobEffects.JUMP).getAmplifier() + 1.0F) : 0.0F;
   }

   public boolean isSensitiveToWater() {
      return false;
   }

   public static AttributeSupplier.Builder createLivingAttributes() {
      return AttributeSupplier.builder()
         .add(Attributes.MAX_HEALTH)
         .add(Attributes.KNOCKBACK_RESISTANCE)
         .add(Attributes.MOVEMENT_SPEED)
         .add(Attributes.ARMOR)
         .add(Attributes.ARMOR_TOUGHNESS)
         .add(Attributes.MAX_ABSORPTION)
         .add(Attributes.STEP_HEIGHT)
         .add(Attributes.SCALE)
         .add(Attributes.GRAVITY)
         .add(Attributes.SAFE_FALL_DISTANCE)
         .add(Attributes.FALL_DAMAGE_MULTIPLIER)
         .add(Attributes.JUMP_STRENGTH)
         .add(Attributes.OXYGEN_BONUS)
         .add(Attributes.BURNING_TIME)
         .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE)
         .add(Attributes.WATER_MOVEMENT_EFFICIENCY)
         .add(Attributes.MOVEMENT_EFFICIENCY)
         .add(Attributes.ATTACK_KNOCKBACK);
   }

   @Override
   public void lerpTo(
      double arg0_mccbbec754b61ad47,
      double arg1_mccbbec754b61ad47,
      double arg2_mccbbec754b61ad47,
      float arg3_mccbbec754b61ad47,
      float arg4_mccbbec754b61ad47,
      int arg5_mccbbec754b61ad47
   ) {
      this.lerpX = arg0_mccbbec754b61ad47;
      this.lerpY = arg1_mccbbec754b61ad47;
      this.lerpZ = arg2_mccbbec754b61ad47;
      this.lerpYRot = arg3_mccbbec754b61ad47;
      this.lerpXRot = arg4_mccbbec754b61ad47;
      this.lerpSteps = arg5_mccbbec754b61ad47;
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved();
   }

   @Override
   public void stopRiding() {
      Entity local1_1_mda9737bc4a78b061 = this.getVehicle();
      super.stopRiding();
      if (local1_1_mda9737bc4a78b061 != null && local1_1_mda9737bc4a78b061 != this.getVehicle() && !this.level().isClientSide) {
         this.dismountVehicle(local1_1_mda9737bc4a78b061);
      }
   }

   @Override
   public void push(Entity arg0_maa7b04cf26cef0f3) {
      if (!this.isSleeping()) {
         super.push(arg0_maa7b04cf26cef0f3);
      }
   }

   @Override
   public void handleEntityEvent(byte arg0_mb7171aade37f030d) {
      switch (arg0_mb7171aade37f030d) {
         case 3:
            SoundEvent local2_2_mb7171aade37f030d = this.getDeathSound();
            if (local2_2_mb7171aade37f030d != null) {
               this.playSound(local2_2_mb7171aade37f030d, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            if (!(this instanceof Player)) {
               this.setHealth(0.0F);
               this.die(this.damageSources().generic());
            }
            break;
         case 29:
            this.playSound(SoundEvents.SHIELD_BLOCK, 1.0F, 0.8F + this.level().random.nextFloat() * 0.4F);
            break;
         case 30:
            this.playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + this.level().random.nextFloat() * 0.4F);
            break;
         case 46:
            int local3_7_mb7171aade37f030d = 128;

            for (int local4_8_mb7171aade37f030d = 0; local4_8_mb7171aade37f030d < 128; local4_8_mb7171aade37f030d++) {
               double local5_9_mb7171aade37f030d = local4_8_mb7171aade37f030d / 127.0;
               float local7_10_mb7171aade37f030d = (this.random.nextFloat() - 0.5F) * 0.2F;
               float local8_11_mb7171aade37f030d = (this.random.nextFloat() - 0.5F) * 0.2F;
               float local9_12_mb7171aade37f030d = (this.random.nextFloat() - 0.5F) * 0.2F;
               double local10_13_mb7171aade37f030d = Mth.lerp(local5_9_mb7171aade37f030d, this.xo, this.getX())
                  + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 2.0;
               double local12_14_mb7171aade37f030d = Mth.lerp(local5_9_mb7171aade37f030d, this.yo, this.getY()) + this.random.nextDouble() * this.getBbHeight();
               double local14_15_mb7171aade37f030d = Mth.lerp(local5_9_mb7171aade37f030d, this.zo, this.getZ())
                  + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 2.0;
               this.level()
                  .addParticle(
                     ParticleTypes.PORTAL,
                     local10_13_mb7171aade37f030d,
                     local12_14_mb7171aade37f030d,
                     local14_15_mb7171aade37f030d,
                     local7_10_mb7171aade37f030d,
                     local8_11_mb7171aade37f030d,
                     local9_12_mb7171aade37f030d
                  );
            }
            break;
         case 47:
            this.breakItem(this.getItemBySlot(EquipmentSlot.MAINHAND));
            break;
         case 48:
            this.breakItem(this.getItemBySlot(EquipmentSlot.OFFHAND));
            break;
         case 49:
            this.breakItem(this.getItemBySlot(EquipmentSlot.HEAD));
            break;
         case 50:
            this.breakItem(this.getItemBySlot(EquipmentSlot.CHEST));
            break;
         case 51:
            this.breakItem(this.getItemBySlot(EquipmentSlot.LEGS));
            break;
         case 52:
            this.breakItem(this.getItemBySlot(EquipmentSlot.FEET));
            break;
         case 54:
            HoneyBlock.showJumpParticles(this);
            break;
         case 55:
            this.swapHandItems();
            break;
         case 60:
            this.makePoofParticles();
            break;
         case 65:
            this.breakItem(this.getItemBySlot(EquipmentSlot.BODY));
            break;
         default:
            super.handleEntityEvent(arg0_mb7171aade37f030d);
      }
   }

   private Vec3 handleRelativeFrictionAndCalculateMovement(Vec3 arg0_m736b51b6f3ada3d1, float arg1_m736b51b6f3ada3d1) {
      this.moveRelative(this.getFrictionInfluencedSpeed(arg1_m736b51b6f3ada3d1), arg0_m736b51b6f3ada3d1);
      this.setDeltaMovement(this.handleOnClimbable(this.getDeltaMovement()));
      this.move(MoverType.SELF, this.getDeltaMovement());
      Vec3 local3_1_m736b51b6f3ada3d1 = this.getDeltaMovement();
      if ((this.horizontalCollision || this.jumping)
         && (this.onClimbable() || this.getInBlockState().is(Blocks.POWDER_SNOW) && PowderSnowBlock.canEntityWalkOnPowderSnow(this))) {
         local3_1_m736b51b6f3ada3d1 = new Vec3(local3_1_m736b51b6f3ada3d1.x, 0.2, local3_1_m736b51b6f3ada3d1.z);
      }

      return local3_1_m736b51b6f3ada3d1;
   }

   public abstract ItemStack getItemBySlot(EquipmentSlot var1);

   public void aiStep() {
      if (this.noJumpDelay > 0) {
         this.noJumpDelay--;
      }

      if (this.lerpSteps > 0) {
         this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
         this.lerpSteps--;
      } else if (!this.isEffectiveAi()) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
      }

      if (this.lerpHeadSteps > 0) {
         this.lerpHeadRotationStep(this.lerpHeadSteps, this.lerpYHeadRot);
         this.lerpHeadSteps--;
      }

      Vec3 local1_5_mb4c2c380918adfb6 = this.getDeltaMovement();
      double local2_6_mb4c2c380918adfb6 = local1_5_mb4c2c380918adfb6.x;
      double local4_7_mb4c2c380918adfb6 = local1_5_mb4c2c380918adfb6.y;
      double local6_8_mb4c2c380918adfb6 = local1_5_mb4c2c380918adfb6.z;
      if (Math.abs(local1_5_mb4c2c380918adfb6.x) < 0.003) {
         local2_6_mb4c2c380918adfb6 = 0.0;
      }

      if (Math.abs(local1_5_mb4c2c380918adfb6.y) < 0.003) {
         local4_7_mb4c2c380918adfb6 = 0.0;
      }

      if (Math.abs(local1_5_mb4c2c380918adfb6.z) < 0.003) {
         local6_8_mb4c2c380918adfb6 = 0.0;
      }

      this.setDeltaMovement(local2_6_mb4c2c380918adfb6, local4_7_mb4c2c380918adfb6, local6_8_mb4c2c380918adfb6);
      ProfilerFiller local8_12_mb4c2c380918adfb6 = Profiler.get();
      local8_12_mb4c2c380918adfb6.push("ai");
      if (this.isImmobile()) {
         this.jumping = false;
         this.xxa = 0.0F;
         this.zza = 0.0F;
      } else if (this.isEffectiveAi()) {
         local8_12_mb4c2c380918adfb6.push("newAi");
         this.serverAiStep();
         local8_12_mb4c2c380918adfb6.pop();
      }

      local8_12_mb4c2c380918adfb6.pop();
      local8_12_mb4c2c380918adfb6.push("jump");
      if (this.jumping && this.isAffectedByFluids()) {
         double local9_15_mb4c2c380918adfb6;
         if (this.isInLava()) {
            local9_15_mb4c2c380918adfb6 = this.getFluidHeight(FluidTags.LAVA);
         } else {
            local9_15_mb4c2c380918adfb6 = this.getFluidHeight(FluidTags.WATER);
         }

         boolean local11_20_mb4c2c380918adfb6 = this.isInWater() && local9_15_mb4c2c380918adfb6 > 0.0;
         double local12_21_mb4c2c380918adfb6 = this.getFluidJumpThreshold();
         if (!local11_20_mb4c2c380918adfb6 || this.onGround() && !(local9_15_mb4c2c380918adfb6 > local12_21_mb4c2c380918adfb6)) {
            if (!this.isInLava() || this.onGround() && !(local9_15_mb4c2c380918adfb6 > local12_21_mb4c2c380918adfb6)) {
               if ((this.onGround() || local11_20_mb4c2c380918adfb6 && local9_15_mb4c2c380918adfb6 <= local12_21_mb4c2c380918adfb6) && this.noJumpDelay == 0) {
                  this.jumpFromGround();
                  this.noJumpDelay = 10;
               }
            } else {
               this.jumpInLiquid(FluidTags.LAVA);
            }
         } else {
            this.jumpInLiquid(FluidTags.WATER);
         }
      } else {
         this.noJumpDelay = 0;
      }

      local8_12_mb4c2c380918adfb6.pop();
      local8_12_mb4c2c380918adfb6.push("travel");
      this.xxa *= 0.98F;
      this.zza *= 0.98F;
      if (this.isFallFlying()) {
         this.updateFallFlying();
      }

      AABB local9_31_mb4c2c380918adfb6 = this.getBoundingBox();
      Vec3 local10_32_mb4c2c380918adfb6 = new Vec3(this.xxa, this.yya, this.zza);
      if (this.hasEffect(MobEffects.SLOW_FALLING) || this.hasEffect(MobEffects.LEVITATION)) {
         this.resetFallDistance();
      }

      if (this.getControllingPassenger() instanceof Player local11_35_mb4c2c380918adfb6 && this.isAlive()) {
         this.travelRidden(local11_35_mb4c2c380918adfb6, local10_32_mb4c2c380918adfb6);
      } else {
         this.travel(local10_32_mb4c2c380918adfb6);
      }

      if (!this.level().isClientSide() || this.isControlledByLocalInstance()) {
         this.applyEffectsFromBlocks();
      }

      this.calculateEntityAnimation(this instanceof FlyingAnimal);
      local8_12_mb4c2c380918adfb6.pop();
      local8_12_mb4c2c380918adfb6.push("freezing");
      if (!this.level().isClientSide && !this.isDeadOrDying()) {
         int local11_40_mb4c2c380918adfb6 = this.getTicksFrozen();
         if (this.isInPowderSnow && this.canFreeze()) {
            this.setTicksFrozen(Math.min(this.getTicksRequiredToFreeze(), local11_40_mb4c2c380918adfb6 + 1));
         } else {
            this.setTicksFrozen(Math.max(0, local11_40_mb4c2c380918adfb6 - 2));
         }
      }

      this.removeFrost();
      this.tryAddFrost();
      if (this.level() instanceof ServerLevel local11_43_mb4c2c380918adfb6 && this.tickCount % 40 == 0 && this.isFullyFrozen() && this.canFreeze()) {
         this.hurtServer(local11_43_mb4c2c380918adfb6, this.damageSources().freeze(), 1.0F);
      }

      local8_12_mb4c2c380918adfb6.pop();
      local8_12_mb4c2c380918adfb6.push("push");
      if (this.autoSpinAttackTicks > 0) {
         this.autoSpinAttackTicks--;
         this.checkAutoSpinAttack(local9_31_mb4c2c380918adfb6, this.getBoundingBox());
      }

      this.pushEntities();
      local8_12_mb4c2c380918adfb6.pop();
      if (this.level() instanceof ServerLevel local11_46_mb4c2c380918adfb6 && this.isSensitiveToWater() && this.isInWaterRainOrBubble()) {
         this.hurtServer(local11_46_mb4c2c380918adfb6, this.damageSources().drown(), 1.0F);
      }
   }

   public static boolean canGlideUsing(ItemStack arg0_me1a806201d20cbf4, EquipmentSlot arg1_me1a806201d20cbf4) {
      if (!arg0_me1a806201d20cbf4.has(DataComponents.GLIDER)) {
         return false;
      }

      Equippable local2_2_me1a806201d20cbf4 = arg0_me1a806201d20cbf4.get(DataComponents.EQUIPPABLE);
      return local2_2_me1a806201d20cbf4 != null && arg1_me1a806201d20cbf4 == local2_2_me1a806201d20cbf4.slot() && !arg0_me1a806201d20cbf4.nextDamageWillBreak();
   }

   public ItemStack getProjectile(ItemStack arg0_maacad36d20c34b10) {
      return ItemStack.EMPTY;
   }

   @Override
   public boolean isInWall() {
      return !this.isSleeping() && super.isInWall();
   }

   public void swing(InteractionHand arg0_me624fbe1e416bece, boolean arg1_me624fbe1e416bece) {
      if (!this.swinging || this.swingTime >= this.getCurrentSwingDuration() / 2 || this.swingTime < 0) {
         this.swingTime = -1;
         this.swinging = true;
         this.swingingArm = arg0_me624fbe1e416bece;
         if (this.level() instanceof ServerLevel) {
            ClientboundAnimatePacket local3_5_me624fbe1e416bece = new ClientboundAnimatePacket(
               this, arg0_me624fbe1e416bece == InteractionHand.MAIN_HAND ? 0 : 3
            );
            ServerChunkCache local4_6_me624fbe1e416bece = ((ServerLevel)this.level()).getChunkSource();
            if (arg1_me624fbe1e416bece) {
               local4_6_me624fbe1e416bece.broadcastAndSend(this, local3_5_me624fbe1e416bece);
            } else {
               local4_6_me624fbe1e416bece.broadcast(this, local3_5_me624fbe1e416bece);
            }
         }
      }
   }

   public final int getStingerCount() {
      return this.entityData.get(DATA_STINGER_COUNT_ID);
   }

   public final boolean isEquippableInSlot(ItemStack arg0_md8d533ec5790f344, EquipmentSlot arg1_md8d533ec5790f344) {
      Equippable local3_1_md8d533ec5790f344 = arg0_md8d533ec5790f344.get(DataComponents.EQUIPPABLE);
      return local3_1_md8d533ec5790f344 == null
         ? arg1_md8d533ec5790f344 == EquipmentSlot.MAINHAND && this.canUseSlot(EquipmentSlot.MAINHAND)
         : arg1_md8d533ec5790f344 == local3_1_md8d533ec5790f344.slot()
            && this.canUseSlot(local3_1_md8d533ec5790f344.slot())
            && local3_1_md8d533ec5790f344.canBeEquippedBy(this.getType());
   }

   protected boolean canDispenserEquipIntoSlot(EquipmentSlot arg0_m65e6541355df832e) {
      return true;
   }

   public float getAbsorptionAmount() {
      return this.absorptionAmount;
   }

   public InteractionHand getUsedItemHand() {
      return (this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 2) > 0 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
   }

   public ItemStack getMainHandItem() {
      return this.getItemBySlot(EquipmentSlot.MAINHAND);
   }

   protected Vec3 getRiddenInput(Player arg0_m970be65e334afc64, Vec3 arg1_m970be65e334afc64) {
      return arg1_m970be65e334afc64;
   }

   public void indicateDamage(double arg0_m1c26a497fa76b6ae, double arg1_m1c26a497fa76b6ae) {
   }

   protected void jumpInLiquid(TagKey<Fluid> arg0_m4ca36410ffda1590) {
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.04F, 0.0));
   }

   public void spawnItemParticles(ItemStack arg0_m21a64844cce951d2, int arg1_m21a64844cce951d2) {
      for (int local3_1_m21a64844cce951d2 = 0; local3_1_m21a64844cce951d2 < arg1_m21a64844cce951d2; local3_1_m21a64844cce951d2++) {
         Vec3 local4_2_m21a64844cce951d2 = new Vec3((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
         local4_2_m21a64844cce951d2 = local4_2_m21a64844cce951d2.xRot(-this.getXRot() * (float) (Math.PI / 180.0));
         local4_2_m21a64844cce951d2 = local4_2_m21a64844cce951d2.yRot(-this.getYRot() * (float) (Math.PI / 180.0));
         double local5_3_m21a64844cce951d2 = -this.random.nextFloat() * 0.6 - 0.3;
         Vec3 local7_4_m21a64844cce951d2 = new Vec3((this.random.nextFloat() - 0.5) * 0.3, local5_3_m21a64844cce951d2, 0.6);
         local7_4_m21a64844cce951d2 = local7_4_m21a64844cce951d2.xRot(-this.getXRot() * (float) (Math.PI / 180.0));
         local7_4_m21a64844cce951d2 = local7_4_m21a64844cce951d2.yRot(-this.getYRot() * (float) (Math.PI / 180.0));
         local7_4_m21a64844cce951d2 = local7_4_m21a64844cce951d2.add(this.getX(), this.getEyeY(), this.getZ());
         this.level()
            .addParticle(
               new ItemParticleOption(ParticleTypes.ITEM, arg0_m21a64844cce951d2),
               local7_4_m21a64844cce951d2.x,
               local7_4_m21a64844cce951d2.y,
               local7_4_m21a64844cce951d2.z,
               local4_2_m21a64844cce951d2.x,
               local4_2_m21a64844cce951d2.y + 0.05,
               local4_2_m21a64844cce951d2.z
            );
      }
   }

   protected float getFlyingSpeed() {
      return this.getControllingPassenger() instanceof Player ? this.getSpeed() * 0.1F : 0.02F;
   }

   public void setDiscardFriction(boolean arg0_md05be654885487c0) {
      this.discardFriction = arg0_md05be654885487c0;
   }

   private void travelFallFlying() {
      Vec3 local1_1_ma9e882a41642fcb7 = this.getDeltaMovement();
      double local2_2_ma9e882a41642fcb7 = local1_1_ma9e882a41642fcb7.horizontalDistance();
      this.setDeltaMovement(this.updateFallFlyingMovement(local1_1_ma9e882a41642fcb7));
      this.move(MoverType.SELF, this.getDeltaMovement());
      if (this.elytraRotationEvent != null) {
         this.setYRot(this.elytraRotationEvent.getOriginal().getYaw());
         this.setXRot(this.elytraRotationEvent.getOriginal().getPitch());
         this.elytraRotationEvent = null;
      }

      if (!this.level().isClientSide) {
         double local4_4_ma9e882a41642fcb7 = this.getDeltaMovement().horizontalDistance();
         this.handleFallFlyingCollisions(local2_2_ma9e882a41642fcb7, local4_4_ma9e882a41642fcb7);
      }
   }

   protected void onEffectUpdated(MobEffectInstance arg0_m495ac2651c5551de, boolean arg1_m495ac2651c5551de, @Nullable Entity arg2_m495ac2651c5551de) {
      this.effectsDirty = true;
      if (arg1_m495ac2651c5551de && !this.level().isClientSide) {
         MobEffect local4_1_m495ac2651c5551de = arg0_m495ac2651c5551de.getEffect().value();
         local4_1_m495ac2651c5551de.removeAttributeModifiers(this.getAttributes());
         local4_1_m495ac2651c5551de.addAttributeModifiers(this.getAttributes(), arg0_m495ac2651c5551de.getAmplifier());
         this.refreshDirtyAttributes();
      }

      if (!this.level().isClientSide) {
         this.sendEffectToPassengers(arg0_m495ac2651c5551de);
      }
   }

   @Nullable
   public DamageSource getLastDamageSource() {
      if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
         this.lastDamageSource = null;
      }

      return this.lastDamageSource;
   }

   @Override
   public boolean causeFallDamage(float arg0_m29f477c422a77957, float arg1_m29f477c422a77957, DamageSource arg2_m29f477c422a77957) {
      boolean local4_1_m29f477c422a77957 = super.causeFallDamage(arg0_m29f477c422a77957, arg1_m29f477c422a77957, arg2_m29f477c422a77957);
      int local5_2_m29f477c422a77957 = this.calculateFallDamage(arg0_m29f477c422a77957, arg1_m29f477c422a77957);
      if (local5_2_m29f477c422a77957 > 0) {
         this.playSound(this.getFallDamageSound(local5_2_m29f477c422a77957), 1.0F, 1.0F);
         this.playBlockFallSound();
         this.hurt(arg2_m29f477c422a77957, local5_2_m29f477c422a77957);
         return true;
      } else {
         return local4_1_m29f477c422a77957;
      }
   }

   protected void internalSetAbsorptionAmount(float arg0_m3729ca0d9a442b98) {
      this.absorptionAmount = arg0_m3729ca0d9a442b98;
   }

   @Override
   public void setYHeadRot(float arg0_md28a3bcdf59f470e) {
      this.yHeadRot = arg0_md28a3bcdf59f470e;
   }

   public AABB getLocalBoundsForPose(Pose arg0_m2433546abb983fc5) {
      EntityDimensions local2_1_m2433546abb983fc5 = this.getDimensions(arg0_m2433546abb983fc5);
      return new AABB(
         -local2_1_m2433546abb983fc5.width() / 2.0F,
         0.0,
         -local2_1_m2433546abb983fc5.width() / 2.0F,
         local2_1_m2433546abb983fc5.width() / 2.0F,
         local2_1_m2433546abb983fc5.height(),
         local2_1_m2433546abb983fc5.width() / 2.0F
      );
   }

   public boolean isDeadOrDying() {
      return this.getHealth() <= 0.0F;
   }

   private boolean trapdoorUsableAsLadder(BlockPos arg0_mc7c1430514f901b7, BlockState arg1_mc7c1430514f901b7) {
      if (!arg1_mc7c1430514f901b7.getValue(TrapDoorBlock.OPEN)) {
         return false;
      }

      BlockState local3_2_mc7c1430514f901b7 = this.level().getBlockState(arg0_mc7c1430514f901b7.below());
      return local3_2_mc7c1430514f901b7.is(Blocks.LADDER)
         && local3_2_mc7c1430514f901b7.getValue(LadderBlock.FACING) == arg1_mc7c1430514f901b7.getValue(TrapDoorBlock.FACING);
   }

   private void handleFallFlyingCollisions(double arg0_m2248f33013b6c205, double arg1_m2248f33013b6c205) {
      if (this.horizontalCollision) {
         double local5_1_m2248f33013b6c205 = arg0_m2248f33013b6c205 - arg1_m2248f33013b6c205;
         float local7_2_m2248f33013b6c205 = (float)(local5_1_m2248f33013b6c205 * 10.0 - 3.0);
         if (local7_2_m2248f33013b6c205 > 0.0F) {
            this.playSound(this.getFallDamageSound((int)local7_2_m2248f33013b6c205), 1.0F, 1.0F);
            this.hurt(this.damageSources().flyIntoWall(), local7_2_m2248f33013b6c205);
         }
      }
   }

   protected float getSoundVolume() {
      return 1.0F;
   }

   protected void hurtCurrentlyUsedShield(float arg0_m32a06a556227164e) {
   }

   protected void hurtHelmet(DamageSource arg0_m74d0748a309e0777, float arg1_m74d0748a309e0777) {
   }

   @Override
   public float lerpTargetXRot() {
      return this.lerpSteps > 0 ? (float)this.lerpXRot : this.getXRot();
   }

   private void setLastHandItem(EquipmentSlot arg0_m7ee9338abbee98a3, ItemStack arg1_m7ee9338abbee98a3) {
      this.lastHandItemStacks.set(arg0_m7ee9338abbee98a3.getIndex(), arg1_m7ee9338abbee98a3);
   }

   public boolean hasLandedInLiquid() {
      return this.getDeltaMovement().y() < 1.0E-5F && this.isInLiquid();
   }

   public void handleExtraItemsCreatedOnUse(ItemStack arg0_mc0321c078947d112) {
   }

   public void startSleeping(BlockPos arg0_mbfd0ba09174085ea) {
      if (this.isPassenger()) {
         this.stopRiding();
      }

      BlockState local2_2_mbfd0ba09174085ea = this.level().getBlockState(arg0_mbfd0ba09174085ea);
      if (local2_2_mbfd0ba09174085ea.getBlock() instanceof BedBlock) {
         this.level().setBlock(arg0_mbfd0ba09174085ea, local2_2_mbfd0ba09174085ea.setValue(BedBlock.OCCUPIED, true), 3);
      }

      this.setPose(Pose.SLEEPING);
      this.setPosToBed(arg0_mbfd0ba09174085ea);
      this.setSleepingPos(arg0_mbfd0ba09174085ea);
      this.setDeltaMovement(Vec3.ZERO);
      this.hasImpulse = true;
   }

   public boolean hasInfiniteMaterials() {
      return false;
   }

   protected int decreaseAirSupply(int arg0_m33266613135aa1d8) {
      AttributeInstance local2_1_m33266613135aa1d8 = this.getAttribute(Attributes.OXYGEN_BONUS);
      double local3_2_m33266613135aa1d8;
      if (local2_1_m33266613135aa1d8 != null) {
         local3_2_m33266613135aa1d8 = local2_1_m33266613135aa1d8.getValue();
      } else {
         local3_2_m33266613135aa1d8 = 0.0;
      }

      return local3_2_m33266613135aa1d8 > 0.0 && this.random.nextDouble() >= 1.0 / (local3_2_m33266613135aa1d8 + 1.0)
         ? arg0_m33266613135aa1d8
         : arg0_m33266613135aa1d8 - 1;
   }

   protected void goDownInWater() {
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04F, 0.0));
   }

   public boolean removeAllEffects() {
      if (this.level().isClientSide) {
         return false;
      }

      if (this.activeEffects.isEmpty()) {
         return false;
      }

      Map<Holder<MobEffect>, MobEffectInstance> local1_3_m5123c027b78df1ff = Maps.newHashMap(this.activeEffects);
      this.activeEffects.clear();
      this.onEffectsRemoved(local1_3_m5123c027b78df1ff.values());
      return true;
   }

   public void die(DamageSource arg0_mf29e93959cb0bc1b) {
      if (!this.isRemoved() && !this.dead) {
         Entity local2_1_mf29e93959cb0bc1b = arg0_mf29e93959cb0bc1b.getEntity();
         LivingEntity local3_2_mf29e93959cb0bc1b = this.getKillCredit();
         if (local3_2_mf29e93959cb0bc1b != null) {
            local3_2_mf29e93959cb0bc1b.awardKillScore(this, arg0_mf29e93959cb0bc1b);
         }

         if (this.isSleeping()) {
            this.stopSleeping();
         }

         if (!this.level().isClientSide && this.hasCustomName()) {
            LOGGER.info("Named entity {} died: {}", this, this.getCombatTracker().getDeathMessage().getString());
         }

         this.dead = true;
         this.getCombatTracker().recheckStatus();
         if (this.level() instanceof ServerLevel local4_6_mf29e93959cb0bc1b) {
            if (local2_1_mf29e93959cb0bc1b == null || local2_1_mf29e93959cb0bc1b.killedEntity(local4_6_mf29e93959cb0bc1b, this)) {
               this.gameEvent(GameEvent.ENTITY_DIE);
               this.dropAllDeathLoot(local4_6_mf29e93959cb0bc1b, arg0_mf29e93959cb0bc1b);
               this.createWitherRose(local3_2_mf29e93959cb0bc1b);
            }

            this.level().broadcastEntityEvent(this, (byte)3);
         }

         this.setPose(Pose.DYING);
      }
   }

   @Override
   public int getMaxFallDistance() {
      return this.getComfortableFallDistance(0.0F);
   }

   protected void dropCustomDeathLoot(ServerLevel arg0_m26c50d8df9096213, DamageSource arg1_m26c50d8df9096213, boolean arg2_m26c50d8df9096213) {
   }

   public Map<Enchantment, Set<EnchantmentLocationBasedEffect>> activeLocationDependentEnchantments(EquipmentSlot arg0_mc56a94bddfb40eda) {
      return this.activeLocationDependentEnchantments.computeIfAbsent(arg0_mc56a94bddfb40eda, arg0_m5b19afe7b6f7cb51 -> new Reference2ObjectArrayMap<>());
   }

   private Optional<IBaritone> getBaritone() {
      return this instanceof LocalPlayer ? Optional.ofNullable(BaritoneAPI.getProvider().getBaritoneForPlayer((LocalPlayer)this)) : Optional.empty();
   }

   public boolean shouldDropExperience() {
      return !this.isBaby();
   }

   protected void resolveMobResponsibleForDamage(DamageSource arg0_m9ec6755e62b25e7a) {
      if (arg0_m9ec6755e62b25e7a.getEntity() instanceof LivingEntity local2_1_m9ec6755e62b25e7a
         && !arg0_m9ec6755e62b25e7a.is(DamageTypeTags.NO_ANGER)
         && (!arg0_m9ec6755e62b25e7a.is(DamageTypes.WIND_CHARGE) || !this.getType().is(EntityTypeTags.NO_ANGER_FROM_WIND_CHARGE))) {
         this.setLastHurtByMob(local2_1_m9ec6755e62b25e7a);
      }
   }

   protected void doHurtEquipment(DamageSource arg0_m0bad0644e3b52bdb, float arg1_m0bad0644e3b52bdb, EquipmentSlot... arg2_m0bad0644e3b52bdb) {
      if (!(arg1_m0bad0644e3b52bdb <= 0.0F)) {
         int local4_1_m0bad0644e3b52bdb = (int)Math.max(1.0F, arg1_m0bad0644e3b52bdb / 4.0F);

         for (EquipmentSlot local8_3_m0bad0644e3b52bdb : arg2_m0bad0644e3b52bdb) {
            ItemStack local9_4_m0bad0644e3b52bdb = this.getItemBySlot(local8_3_m0bad0644e3b52bdb);
            Equippable local10_5_m0bad0644e3b52bdb = local9_4_m0bad0644e3b52bdb.get(DataComponents.EQUIPPABLE);
            if (local10_5_m0bad0644e3b52bdb != null
               && local10_5_m0bad0644e3b52bdb.damageOnHurt()
               && local9_4_m0bad0644e3b52bdb.isDamageableItem()
               && local9_4_m0bad0644e3b52bdb.canBeHurtBy(arg0_m0bad0644e3b52bdb)) {
               local9_4_m0bad0644e3b52bdb.hurtAndBreak(local4_1_m0bad0644e3b52bdb, this, local8_3_m0bad0644e3b52bdb);
            }
         }
      }
   }

   protected void updateUsingItem(ItemStack arg0_m09b71f1c05ef8e48) {
      arg0_m09b71f1c05ef8e48.onUseTick(this.level(), this, this.getUseItemRemainingTicks());
      if (--this.useItemRemaining == 0 && !this.level().isClientSide && !arg0_m09b71f1c05ef8e48.useOnRelease()) {
         this.completeUsingItem();
      }
   }

   protected final int getComfortableFallDistance(float arg0_m4700a4f84bd5525d) {
      return Mth.floor(arg0_m4700a4f84bd5525d + 3.0F);
   }

   protected void playBlockFallSound() {
      if (!this.isSilent()) {
         int local1_1_m555b6e8f78e6f9a0 = Mth.floor(this.getX());
         int local2_2_m555b6e8f78e6f9a0 = Mth.floor(this.getY() - 0.2F);
         int local3_3_m555b6e8f78e6f9a0 = Mth.floor(this.getZ());
         BlockState local4_4_m555b6e8f78e6f9a0 = this.level()
            .getBlockState(new BlockPos(local1_1_m555b6e8f78e6f9a0, local2_2_m555b6e8f78e6f9a0, local3_3_m555b6e8f78e6f9a0));
         if (!local4_4_m555b6e8f78e6f9a0.isAir()) {
            SoundType local5_5_m555b6e8f78e6f9a0 = local4_4_m555b6e8f78e6f9a0.getSoundType();
            this.playSound(
               local5_5_m555b6e8f78e6f9a0.getFallSound(), local5_5_m555b6e8f78e6f9a0.getVolume() * 0.5F, local5_5_m555b6e8f78e6f9a0.getPitch() * 0.75F
            );
         }
      }
   }

   protected float sanitizeScale(float arg0_m518e24a16b95cb49) {
      return arg0_m518e24a16b95cb49;
   }

   private ItemStack getLastHandItem(EquipmentSlot arg0_ma0ba56bf43ea12a4) {
      return this.lastHandItemStacks.get(arg0_ma0ba56bf43ea12a4.getIndex());
   }

   private SoundEvent getFallDamageSound(int arg0_m3247d23836820ed0) {
      return arg0_m3247d23836820ed0 > 4 ? this.getFallSounds().big() : this.getFallSounds().small();
   }

   public void onItemPickup(ItemEntity arg0_m8370e3bbcd28a827) {
      Entity local2_1_m8370e3bbcd28a827 = arg0_m8370e3bbcd28a827.getOwner();
      if (local2_1_m8370e3bbcd28a827 instanceof ServerPlayer) {
         CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_ENTITY.trigger((ServerPlayer)local2_1_m8370e3bbcd28a827, arg0_m8370e3bbcd28a827.getItem(), this);
      }
   }

   public float getHurtDir() {
      return 0.0F;
   }

   protected void onChangedBlock(ServerLevel arg0_m9000fe331007fbe0, BlockPos arg1_m9000fe331007fbe0) {
      EnchantmentHelper.runLocationChangedEffects(arg0_m9000fe331007fbe0, this);
   }

   public boolean canBeNameTagged() {
      return true;
   }

   public boolean isInvertedHealAndHarm() {
      return this.getType().is(EntityTypeTags.INVERTED_HEALING_AND_HARM);
   }

   protected boolean dropFromLootTable(
      ServerLevel arg0_mb4904a7a56f82942,
      ResourceKey<LootTable> arg1_mb4904a7a56f82942,
      Function<LootParams.Builder, LootParams> arg2_mb4904a7a56f82942,
      BiConsumer<ServerLevel, ItemStack> arg3_mb4904a7a56f82942
   ) {
      LootTable local5_1_mb4904a7a56f82942 = arg0_mb4904a7a56f82942.getServer().reloadableRegistries().getLootTable(arg1_mb4904a7a56f82942);
      LootParams local6_2_mb4904a7a56f82942 = arg2_mb4904a7a56f82942.apply(new LootParams.Builder(arg0_mb4904a7a56f82942));
      List<ItemStack> local7_3_mb4904a7a56f82942 = local5_1_mb4904a7a56f82942.getRandomItems(local6_2_mb4904a7a56f82942);
      if (!local7_3_mb4904a7a56f82942.isEmpty()) {
         local7_3_mb4904a7a56f82942.forEach(arg2_me6f3ab076f4329e6 -> arg3_mb4904a7a56f82942.accept(arg0_mb4904a7a56f82942, arg2_me6f3ab076f4329e6));
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void checkFallDamage(
      double arg0_m46473fab6dc7b042, boolean arg1_m46473fab6dc7b042, BlockState arg2_m46473fab6dc7b042, BlockPos arg3_m46473fab6dc7b042
   ) {
      if (!this.isInWater()) {
         this.updateInWaterStateAndDoWaterCurrentPushing();
      }

      if (this.level() instanceof ServerLevel local6_2_m46473fab6dc7b042 && arg1_m46473fab6dc7b042 && this.fallDistance > 0.0F) {
         this.onChangedBlock(local6_2_m46473fab6dc7b042, arg3_m46473fab6dc7b042);
         double local7_3_m46473fab6dc7b042 = this.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);
         if (this.fallDistance > local7_3_m46473fab6dc7b042 && !arg2_m46473fab6dc7b042.isAir()) {
            double local9_4_m46473fab6dc7b042 = this.getX();
            double local11_5_m46473fab6dc7b042 = this.getY();
            double local13_6_m46473fab6dc7b042 = this.getZ();
            BlockPos local15_7_m46473fab6dc7b042 = this.blockPosition();
            if (arg3_m46473fab6dc7b042.getX() != local15_7_m46473fab6dc7b042.getX() || arg3_m46473fab6dc7b042.getZ() != local15_7_m46473fab6dc7b042.getZ()) {
               double local16_9_m46473fab6dc7b042 = local9_4_m46473fab6dc7b042 - arg3_m46473fab6dc7b042.getX() - 0.5;
               double local18_10_m46473fab6dc7b042 = local13_6_m46473fab6dc7b042 - arg3_m46473fab6dc7b042.getZ() - 0.5;
               double local20_11_m46473fab6dc7b042 = Math.max(Math.abs(local16_9_m46473fab6dc7b042), Math.abs(local18_10_m46473fab6dc7b042));
               local9_4_m46473fab6dc7b042 = arg3_m46473fab6dc7b042.getX() + 0.5 + local16_9_m46473fab6dc7b042 / local20_11_m46473fab6dc7b042 * 0.5;
               local13_6_m46473fab6dc7b042 = arg3_m46473fab6dc7b042.getZ() + 0.5 + local18_10_m46473fab6dc7b042 / local20_11_m46473fab6dc7b042 * 0.5;
            }

            float local16_13_m46473fab6dc7b042 = Mth.ceil(this.fallDistance - local7_3_m46473fab6dc7b042);
            double local17_14_m46473fab6dc7b042 = Math.min(0.2F + local16_13_m46473fab6dc7b042 / 15.0F, 2.5);
            int local19_15_m46473fab6dc7b042 = (int)(150.0 * local17_14_m46473fab6dc7b042);
            local6_2_m46473fab6dc7b042.sendParticles(
               new BlockParticleOption(ParticleTypes.BLOCK, arg2_m46473fab6dc7b042),
               local9_4_m46473fab6dc7b042,
               local11_5_m46473fab6dc7b042,
               local13_6_m46473fab6dc7b042,
               local19_15_m46473fab6dc7b042,
               0.0,
               0.0,
               0.0,
               0.15F
            );
         }
      }

      super.checkFallDamage(arg0_m46473fab6dc7b042, arg1_m46473fab6dc7b042, arg2_m46473fab6dc7b042, arg3_m46473fab6dc7b042);
      if (arg1_m46473fab6dc7b042) {
         this.lastClimbablePos = Optional.empty();
      }
   }

   protected boolean isAffectedByFluids() {
      return true;
   }

   public final void setStingerCount(int arg0_m1cde1c07e99befda) {
      this.entityData.set(DATA_STINGER_COUNT_ID, arg0_m1cde1c07e99befda);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m938bc6fba25bf913) {
      this.internalSetAbsorptionAmount(arg0_m938bc6fba25bf913.getFloat("AbsorptionAmount"));
      if (arg0_m938bc6fba25bf913.contains("attributes", 9) && this.level() != null && !this.level().isClientSide) {
         this.getAttributes().load(arg0_m938bc6fba25bf913.getList("attributes", 10));
      }

      if (arg0_m938bc6fba25bf913.contains("active_effects", 9)) {
         ListTag local2_2_m938bc6fba25bf913 = arg0_m938bc6fba25bf913.getList("active_effects", 10);

         for (int local3_3_m938bc6fba25bf913 = 0; local3_3_m938bc6fba25bf913 < local2_2_m938bc6fba25bf913.size(); local3_3_m938bc6fba25bf913++) {
            CompoundTag local4_4_m938bc6fba25bf913 = local2_2_m938bc6fba25bf913.getCompound(local3_3_m938bc6fba25bf913);
            MobEffectInstance local5_5_m938bc6fba25bf913 = MobEffectInstance.load(local4_4_m938bc6fba25bf913);
            if (local5_5_m938bc6fba25bf913 != null) {
               this.activeEffects.put(local5_5_m938bc6fba25bf913.getEffect(), local5_5_m938bc6fba25bf913);
            }
         }
      }

      if (arg0_m938bc6fba25bf913.contains("Health", 99)) {
         this.setHealth(arg0_m938bc6fba25bf913.getFloat("Health"));
      }

      this.hurtTime = arg0_m938bc6fba25bf913.getShort("HurtTime");
      this.deathTime = arg0_m938bc6fba25bf913.getShort("DeathTime");
      this.lastHurtByMobTimestamp = arg0_m938bc6fba25bf913.getInt("HurtByTimestamp");
      if (arg0_m938bc6fba25bf913.contains("Team", 8)) {
         String local2_9_m938bc6fba25bf913 = arg0_m938bc6fba25bf913.getString("Team");
         Scoreboard local3_10_m938bc6fba25bf913 = this.level().getScoreboard();
         PlayerTeam local4_11_m938bc6fba25bf913 = local3_10_m938bc6fba25bf913.getPlayerTeam(local2_9_m938bc6fba25bf913);
         boolean local5_14_m938bc6fba25bf913 = local4_11_m938bc6fba25bf913 != null
            && local3_10_m938bc6fba25bf913.addPlayerToTeam(this.getStringUUID(), local4_11_m938bc6fba25bf913);
         if (!local5_14_m938bc6fba25bf913) {
            LOGGER.warn("Unable to add mob to team \"{}\" (that team probably doesn't exist)", local2_9_m938bc6fba25bf913);
         }
      }

      if (arg0_m938bc6fba25bf913.getBoolean("FallFlying")) {
         this.setSharedFlag(7, true);
      }

      if (arg0_m938bc6fba25bf913.contains("SleepingX", 99)
         && arg0_m938bc6fba25bf913.contains("SleepingY", 99)
         && arg0_m938bc6fba25bf913.contains("SleepingZ", 99)) {
         BlockPos local2_17_m938bc6fba25bf913 = new BlockPos(
            arg0_m938bc6fba25bf913.getInt("SleepingX"), arg0_m938bc6fba25bf913.getInt("SleepingY"), arg0_m938bc6fba25bf913.getInt("SleepingZ")
         );
         this.setSleepingPos(local2_17_m938bc6fba25bf913);
         this.entityData.set(DATA_POSE, Pose.SLEEPING);
         if (!this.firstTick) {
            this.setPosToBed(local2_17_m938bc6fba25bf913);
         }
      }

      if (arg0_m938bc6fba25bf913.contains("Brain", 10)) {
         this.brain = this.makeBrain(new Dynamic<>(NbtOps.INSTANCE, arg0_m938bc6fba25bf913.get("Brain")));
      }
   }

   public float getAgeScale() {
      return this.isBaby() ? 0.5F : 1.0F;
   }

   public boolean doHurtTarget(ServerLevel arg0_me1b59999318acc8e, Entity arg1_me1b59999318acc8e) {
      this.setLastHurtMob(arg1_me1b59999318acc8e);
      return false;
   }

   public void setItemInHand(InteractionHand arg0_mede959ec55d07e14, ItemStack arg1_mede959ec55d07e14) {
      if (arg0_mede959ec55d07e14 == InteractionHand.MAIN_HAND) {
         this.setItemSlot(EquipmentSlot.MAINHAND, arg1_mede959ec55d07e14);
      } else {
         if (arg0_mede959ec55d07e14 != InteractionHand.OFF_HAND) {
            throw new IllegalArgumentException("Invalid hand " + arg0_mede959ec55d07e14);
         }

         this.setItemSlot(EquipmentSlot.OFFHAND, arg1_mede959ec55d07e14);
      }
   }

   @Override
   public void remove(Entity.RemovalReason arg0_m5ff01e043b20dbc2) {
      if ((arg0_m5ff01e043b20dbc2 == Entity.RemovalReason.KILLED || arg0_m5ff01e043b20dbc2 == Entity.RemovalReason.DISCARDED)
         && this.level() instanceof ServerLevel local2_2_m5ff01e043b20dbc2) {
         this.triggerOnDeathMobEffects(local2_2_m5ff01e043b20dbc2, arg0_m5ff01e043b20dbc2);
      }

      super.remove(arg0_m5ff01e043b20dbc2);
      this.brain.clearMemories();
   }

   public boolean isAutoSpinAttack() {
      return (this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 4) != 0;
   }

   private void breakItem(ItemStack arg0_ma873ffe176e83208) {
      if (!arg0_ma873ffe176e83208.isEmpty()) {
         if (!this.isSilent()) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  arg0_ma873ffe176e83208.getBreakingSound(),
                  this.getSoundSource(),
                  0.8F,
                  0.8F + this.level().random.nextFloat() * 0.4F,
                  false
               );
         }

         this.spawnItemParticles(arg0_ma873ffe176e83208, 5);
      }
   }

   @Override
   public void kill(ServerLevel arg0_m3c8660b3cc8ffbd9) {
      this.hurtServer(arg0_m3c8660b3cc8ffbd9, this.damageSources().genericKill(), Float.MAX_VALUE);
   }

   public final void setArrowCount(int arg0_mc980006bdffa9f0d) {
      this.entityData.set(DATA_ARROW_COUNT_ID, arg0_mc980006bdffa9f0d);
   }

   protected float tickHeadTurn(float arg0_mc737c041fa455800, float arg1_mc737c041fa455800) {
      float local3_1_mc737c041fa455800 = Mth.wrapDegrees(arg0_mc737c041fa455800 - this.yBodyRot);
      this.yBodyRot += local3_1_mc737c041fa455800 * 0.3F;
      float local4_2_mc737c041fa455800 = Mth.wrapDegrees(this.getYRot() - this.yBodyRot);
      float local5_3_mc737c041fa455800 = this.getMaxHeadRotationRelativeToBody();
      if (Math.abs(local4_2_mc737c041fa455800) > local5_3_mc737c041fa455800) {
         this.yBodyRot = this.yBodyRot + (local4_2_mc737c041fa455800 - Mth.sign(local4_2_mc737c041fa455800) * local5_3_mc737c041fa455800);
      }

      boolean local6_8_mc737c041fa455800 = local4_2_mc737c041fa455800 < -90.0F || local4_2_mc737c041fa455800 >= 90.0F;
      if (local6_8_mc737c041fa455800) {
         arg1_mc737c041fa455800 *= -1.0F;
      }

      return arg1_mc737c041fa455800;
   }

   protected void dropEquipment(ServerLevel arg0_m16a988804bbcaa66) {
   }

   @Override
   public boolean isPushable() {
      return this.isAlive() && !this.isSpectator() && !this.onClimbable();
   }

   public Map<Holder<MobEffect>, MobEffectInstance> getActiveEffectsMap() {
      return this.activeEffects;
   }

   public Iterable<ItemStack> getAllSlots() {
      return Iterables.concat(this.getHandSlots(), this.getArmorAndBodyArmorSlots());
   }

   @Nullable
   public MobEffectInstance getEffect(Holder<MobEffect> arg0_m675122f447086786) {
      return this.activeEffects.get(arg0_m675122f447086786);
   }

   @Override
   protected double getDefaultGravity() {
      return this.getAttributeValue(Attributes.GRAVITY);
   }

   private int getCurrentSwingDuration() {
      int local1_1_md14f08e181704a7f;
      if (MobEffectUtil.hasDigSpeed(this)) {
         local1_1_md14f08e181704a7f = 6 - (1 + MobEffectUtil.getDigSpeedAmplification(this));
      } else {
         local1_1_md14f08e181704a7f = this.hasEffect(MobEffects.DIG_SLOWDOWN) ? 6 + (1 + this.getEffect(MobEffects.DIG_SLOWDOWN).getAmplifier()) * 2 : 6;
      }

      SwingAnimationEvent local2_6_md14f08e181704a7f = new SwingAnimationEvent(local1_1_md14f08e181704a7f);
      BritvaClient.getInstance().getEventBus().post(local2_6_md14f08e181704a7f);
      return local2_6_md14f08e181704a7f.getAnimation();
   }

   @Nullable
   public MobEffectInstance removeEffectNoUpdate(Holder<MobEffect> arg0_me60d1cb42bb7156c) {
      return this.activeEffects.remove(arg0_me60d1cb42bb7156c);
   }

   public int getNoActionTime() {
      return this.noActionTime;
   }

   @VisibleForTesting
   public void jumpFromGround() {
      this.getBaritone().ifPresent(arg0_m4fc4178e9ed9b384 -> {
         this.jumpRotationEvent = new RotationMoveEvent(RotationMoveEvent.Type.JUMP, this.getYRot(), this.getXRot());
         arg0_m4fc4178e9ed9b384.getGameEventHandler().onPlayerRotationMove(this.jumpRotationEvent);
      });
      float local1_1_m0a7833c0c51e4b47 = this.getJumpPower();
      if (!(local1_1_m0a7833c0c51e4b47 <= 1.0E-5F)) {
         if (this == Minecraft.getInstance().player) {
            PlayerJumpEvent local2_2_m0a7833c0c51e4b47 = new PlayerJumpEvent();
            BritvaClient.getInstance().getEventBus().post(local2_2_m0a7833c0c51e4b47);
         }

         Vec3 local2_4_m0a7833c0c51e4b47 = this.getDeltaMovement();
         this.setDeltaMovement(local2_4_m0a7833c0c51e4b47.x, Math.max(local1_1_m0a7833c0c51e4b47, local2_4_m0a7833c0c51e4b47.y), local2_4_m0a7833c0c51e4b47.z);
         if (this.isSprinting()) {
            float local3_5_m0a7833c0c51e4b47 = this.overrideJumpYaw() * (float) (Math.PI / 180.0);
            this.addDeltaMovement(new Vec3(-Mth.sin(local3_5_m0a7833c0c51e4b47) * 0.2, 0.0, Mth.cos(local3_5_m0a7833c0c51e4b47) * 0.2));
         }

         this.hasImpulse = true;
      }
   }

   public boolean canAttackType(EntityType<?> arg0_m99f4eedab7e97598) {
      return true;
   }

   private void updateSwimAmount() {
      this.swimAmountO = this.swimAmount;
      if (this.isVisuallySwimming()) {
         this.swimAmount = Math.min(1.0F, this.swimAmount + 0.09F);
      } else {
         this.swimAmount = Math.max(0.0F, this.swimAmount - 0.09F);
      }
   }

   @Nullable
   private static EquipmentSlot getEquipmentSlot(int arg0_m570c1d83b259ef90) {
      if (arg0_m570c1d83b259ef90 == 100 + EquipmentSlot.HEAD.getIndex()) {
         return EquipmentSlot.HEAD;
      } else if (arg0_m570c1d83b259ef90 == 100 + EquipmentSlot.CHEST.getIndex()) {
         return EquipmentSlot.CHEST;
      } else if (arg0_m570c1d83b259ef90 == 100 + EquipmentSlot.LEGS.getIndex()) {
         return EquipmentSlot.LEGS;
      } else if (arg0_m570c1d83b259ef90 == 100 + EquipmentSlot.FEET.getIndex()) {
         return EquipmentSlot.FEET;
      } else if (arg0_m570c1d83b259ef90 == 98) {
         return EquipmentSlot.MAINHAND;
      } else if (arg0_m570c1d83b259ef90 == 99) {
         return EquipmentSlot.OFFHAND;
      } else {
         return arg0_m570c1d83b259ef90 == 105 ? EquipmentSlot.BODY : null;
      }
   }

   @Override
   public float getPreciseBodyRotation(float arg0_mefb4f257596120f2) {
      return Mth.lerp(arg0_mefb4f257596120f2, this.yBodyRotO, this.yBodyRot);
   }

   @Override
   public float lerpTargetYRot() {
      return this.lerpSteps > 0 ? (float)this.lerpYRot : this.getYRot();
   }

   protected void updateEffectVisibility() {
      this.effectsDirty = true;
   }

   public final boolean addEffect(MobEffectInstance arg0_mba162135b7732788) {
      return this.addEffect(arg0_mba162135b7732788, null);
   }

   protected void updateWalkAnimation(float arg0_mbf8a95edc74ec071) {
      float local2_1_mbf8a95edc74ec071 = Math.min(arg0_mbf8a95edc74ec071 * 4.0F, 1.0F);
      this.walkAnimation.update(local2_1_mbf8a95edc74ec071, 0.4F, this.isBaby() ? 3.0F : 1.0F);
   }

   public double getAttributeBaseValue(Holder<Attribute> arg0_m2aaf992f3d4e88dc) {
      return this.getAttributes().getBaseValue(arg0_m2aaf992f3d4e88dc);
   }

   public void makePoofParticles() {
      for (int local1_1_m905f41a99b23e24d = 0; local1_1_m905f41a99b23e24d < 20; local1_1_m905f41a99b23e24d++) {
         double local2_2_m905f41a99b23e24d = this.random.nextGaussian() * 0.02;
         double local4_3_m905f41a99b23e24d = this.random.nextGaussian() * 0.02;
         double local6_4_m905f41a99b23e24d = this.random.nextGaussian() * 0.02;
         double local8_5_m905f41a99b23e24d = 10.0;
         this.level()
            .addParticle(
               ParticleTypes.POOF,
               this.getRandomX(1.0) - local2_2_m905f41a99b23e24d * 10.0,
               this.getRandomY() - local4_3_m905f41a99b23e24d * 10.0,
               this.getRandomZ(1.0) - local6_4_m905f41a99b23e24d * 10.0,
               local2_2_m905f41a99b23e24d,
               local4_3_m905f41a99b23e24d,
               local6_4_m905f41a99b23e24d
            );
      }
   }

   public boolean isInvulnerableTo(ServerLevel arg0_m0de1d4b604a7de0b, DamageSource arg1_m0de1d4b604a7de0b) {
      return this.isInvulnerableToBase(arg1_m0de1d4b604a7de0b) || EnchantmentHelper.isImmuneToDamage(arg0_m0de1d4b604a7de0b, this, arg1_m0de1d4b604a7de0b);
   }

   @Override
   public void handleDamageEvent(DamageSource arg0_m0433d4e880114408) {
      this.walkAnimation.setSpeed(1.5F);
      this.invulnerableTime = 20;
      this.hurtDuration = 10;
      this.hurtTime = this.hurtDuration;
      SoundEvent local2_1_m0433d4e880114408 = this.getHurtSound(arg0_m0433d4e880114408);
      if (local2_1_m0433d4e880114408 != null) {
         this.playSound(local2_1_m0433d4e880114408, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
      }

      this.lastDamageSource = arg0_m0433d4e880114408;
      this.lastDamageStamp = this.level().getGameTime();
   }

   @Override
   public float getViewYRot(float arg0_m8eea8f842410ee45) {
      return arg0_m8eea8f842410ee45 == 1.0F ? this.yHeadRot : Mth.rotLerp(arg0_m8eea8f842410ee45, this.yHeadRotO, this.yHeadRot);
   }

   private boolean checkBedExists() {
      return this.getSleepingPos()
         .map(arg0_mdebb0c563ecb9ea7 -> this.level().getBlockState(arg0_mdebb0c563ecb9ea7).getBlock() instanceof BedBlock)
         .orElse(false);
   }

   public final float getScale() {
      AttributeMap local1_1_m37f865c7c0a46f0d = this.getAttributes();
      return local1_1_m37f865c7c0a46f0d == null ? 1.0F : this.sanitizeScale((float)local1_1_m37f865c7c0a46f0d.getValue(Attributes.SCALE));
   }

   public int getFallFlyingTicks() {
      return this.fallFlyTicks;
   }

   protected void setLivingEntityFlag(int arg0_mcbb810b0260638e2, boolean arg1_mcbb810b0260638e2) {
      int local3_1_mcbb810b0260638e2 = this.entityData.get(DATA_LIVING_ENTITY_FLAGS);
      if (arg1_mcbb810b0260638e2) {
         local3_1_mcbb810b0260638e2 |= arg0_mcbb810b0260638e2;
      } else {
         local3_1_mcbb810b0260638e2 &= ~arg0_mcbb810b0260638e2;
      }

      this.entityData.set(DATA_LIVING_ENTITY_FLAGS, (byte)local3_1_mcbb810b0260638e2);
   }

   public Optional<BlockPos> getLastClimbablePos() {
      return this.lastClimbablePos;
   }

   private static byte entityEventForEquipmentBreak(EquipmentSlot arg0_m69a24903f612ddac) {
      return switch (arg0_m69a24903f612ddac) {
         case MAINHAND -> 47;
         case OFFHAND -> 48;
         case HEAD -> 49;
         case CHEST -> 50;
         case FEET -> 52;
         case LEGS -> 51;
         case BODY -> 65;
      };
   }

   @Override
   public boolean shouldShowName() {
      return this.isCustomNameVisible();
   }

   private void handleEquipmentChanges(Map<EquipmentSlot, ItemStack> arg0_ma9b6eb5418bedde2) {
      List<Pair<EquipmentSlot, ItemStack>> local2_1_ma9b6eb5418bedde2 = Lists.newArrayListWithCapacity(arg0_ma9b6eb5418bedde2.size());
      arg0_ma9b6eb5418bedde2.forEach((arg1_mb6552f8138a75470, arg2_mb6552f8138a75470) -> {
         ItemStack local4_1_mb6552f8138a75470 = arg2_mb6552f8138a75470.copy();
         local2_1_ma9b6eb5418bedde2.add(Pair.of(arg1_mb6552f8138a75470, local4_1_mb6552f8138a75470));
         switch (arg1_mb6552f8138a75470.getType()) {
            case HAND:
               this.setLastHandItem(arg1_mb6552f8138a75470, local4_1_mb6552f8138a75470);
               break;
            case HUMANOID_ARMOR:
               this.setLastArmorItem(arg1_mb6552f8138a75470, local4_1_mb6552f8138a75470);
               break;
            case ANIMAL_ARMOR:
               this.lastBodyItemStack = local4_1_mb6552f8138a75470;
         }
      });
      ((ServerLevel)this.level()).getChunkSource().broadcast(this, new ClientboundSetEquipmentPacket(this.getId(), local2_1_ma9b6eb5418bedde2));
   }

   public void setHealth(float arg0_ma0b886737eb32b72) {
      this.entityData.set(DATA_HEALTH_ID, Mth.clamp(arg0_ma0b886737eb32b72, 0.0F, this.getMaxHealth()));
   }

   public boolean isUsingItem() {
      return (this.entityData.get(DATA_LIVING_ENTITY_FLAGS) & 1) > 0;
   }

   public abstract HumanoidArm getMainArm();

   public AttributeMap getAttributes() {
      return this.attributes;
   }

   protected void dropFromShearingLootTable(
      ServerLevel arg0_md9f7c9849a54a704,
      ResourceKey<LootTable> arg1_md9f7c9849a54a704,
      ItemStack arg2_md9f7c9849a54a704,
      BiConsumer<ServerLevel, ItemStack> arg3_md9f7c9849a54a704
   ) {
      this.dropFromLootTable(
         arg0_md9f7c9849a54a704,
         arg1_md9f7c9849a54a704,
         arg1_m2f29e1ff01d2d7c4 -> arg1_m2f29e1ff01d2d7c4.withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .withParameter(LootContextParams.TOOL, arg2_md9f7c9849a54a704)
            .create(LootContextParamSets.SHEARING),
         arg3_md9f7c9849a54a704
      );
   }

   public boolean randomTeleport(double arg0_m28a3a7bfe935b06e, double arg1_m28a3a7bfe935b06e, double arg2_m28a3a7bfe935b06e, boolean arg3_m28a3a7bfe935b06e) {
      double local8_1_m28a3a7bfe935b06e = this.getX();
      double local10_2_m28a3a7bfe935b06e = this.getY();
      double local12_3_m28a3a7bfe935b06e = this.getZ();
      double local14_4_m28a3a7bfe935b06e = arg1_m28a3a7bfe935b06e;
      boolean local16_5_m28a3a7bfe935b06e = false;
      BlockPos local17_6_m28a3a7bfe935b06e = BlockPos.containing(arg0_m28a3a7bfe935b06e, arg1_m28a3a7bfe935b06e, arg2_m28a3a7bfe935b06e);
      Level local18_7_m28a3a7bfe935b06e = this.level();
      if (local18_7_m28a3a7bfe935b06e.hasChunkAt(local17_6_m28a3a7bfe935b06e)) {
         boolean local19_8_m28a3a7bfe935b06e = false;

         while (!local19_8_m28a3a7bfe935b06e && local17_6_m28a3a7bfe935b06e.getY() > local18_7_m28a3a7bfe935b06e.getMinY()) {
            BlockPos local20_9_m28a3a7bfe935b06e = local17_6_m28a3a7bfe935b06e.below();
            BlockState local21_10_m28a3a7bfe935b06e = local18_7_m28a3a7bfe935b06e.getBlockState(local20_9_m28a3a7bfe935b06e);
            if (local21_10_m28a3a7bfe935b06e.blocksMotion()) {
               local19_8_m28a3a7bfe935b06e = true;
            } else {
               local14_4_m28a3a7bfe935b06e--;
               local17_6_m28a3a7bfe935b06e = local20_9_m28a3a7bfe935b06e;
            }
         }

         if (local19_8_m28a3a7bfe935b06e) {
            this.teleportTo(arg0_m28a3a7bfe935b06e, local14_4_m28a3a7bfe935b06e, arg2_m28a3a7bfe935b06e);
            if (local18_7_m28a3a7bfe935b06e.noCollision(this) && !local18_7_m28a3a7bfe935b06e.containsAnyLiquid(this.getBoundingBox())) {
               local16_5_m28a3a7bfe935b06e = true;
            }
         }
      }

      if (!local16_5_m28a3a7bfe935b06e) {
         this.teleportTo(local8_1_m28a3a7bfe935b06e, local10_2_m28a3a7bfe935b06e, local12_3_m28a3a7bfe935b06e);
         return false;
      }

      if (arg3_m28a3a7bfe935b06e) {
         local18_7_m28a3a7bfe935b06e.broadcastEntityEvent(this, (byte)46);
      }

      if (this instanceof PathfinderMob local19_17_m28a3a7bfe935b06e) {
         local19_17_m28a3a7bfe935b06e.getNavigation().stop();
      }

      return true;
   }

   public boolean dropFromGiftLootTable(
      ServerLevel arg0_me57e92b908ddb612, ResourceKey<LootTable> arg1_me57e92b908ddb612, BiConsumer<ServerLevel, ItemStack> arg2_me57e92b908ddb612
   ) {
      return this.dropFromLootTable(
         arg0_me57e92b908ddb612,
         arg1_me57e92b908ddb612,
         arg0_mb9236378125702b9 -> arg0_mb9236378125702b9.withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .create(LootContextParamSets.GIFT),
         arg2_me57e92b908ddb612
      );
   }

   protected void tickRidden(Player arg0_m7fd3915a5fcdd338, Vec3 arg1_m7fd3915a5fcdd338) {
   }

   @Override
   public void tick() {
      super.tick();
      this.updatingUsingItem();
      this.updateSwimAmount();
      if (this instanceof LocalPlayer && NoJumpDelay.INSTANCE.get().isActiveForCurrentSession()) {
         this.noJumpDelay = 0;
      }

      if (!this.level().isClientSide) {
         int local1_2_m4090381550ffd8e4 = this.getArrowCount();
         if (local1_2_m4090381550ffd8e4 > 0) {
            if (this.removeArrowTime <= 0) {
               this.removeArrowTime = 20 * (30 - local1_2_m4090381550ffd8e4);
            }

            this.removeArrowTime--;
            if (this.removeArrowTime <= 0) {
               this.setArrowCount(local1_2_m4090381550ffd8e4 - 1);
            }
         }

         int local2_5_m4090381550ffd8e4 = this.getStingerCount();
         if (local2_5_m4090381550ffd8e4 > 0) {
            if (this.removeStingerTime <= 0) {
               this.removeStingerTime = 20 * (30 - local2_5_m4090381550ffd8e4);
            }

            this.removeStingerTime--;
            if (this.removeStingerTime <= 0) {
               this.setStingerCount(local2_5_m4090381550ffd8e4 - 1);
            }
         }

         this.detectEquipmentUpdates();
         if (this.tickCount % 20 == 0) {
            this.getCombatTracker().recheckStatus();
         }

         if (this.isSleeping() && !this.checkBedExists()) {
            this.stopSleeping();
         }
      }

      if (!this.isRemoved()) {
         this.aiStep();
      }

      double local1_11_m4090381550ffd8e4 = this.getX() - this.xo;
      double local3_12_m4090381550ffd8e4 = this.getZ() - this.zo;
      float local5_13_m4090381550ffd8e4 = (float)(
         local1_11_m4090381550ffd8e4 * local1_11_m4090381550ffd8e4 + local3_12_m4090381550ffd8e4 * local3_12_m4090381550ffd8e4
      );
      float local6_14_m4090381550ffd8e4 = this.yBodyRot;
      float local7_15_m4090381550ffd8e4 = 0.0F;
      this.oRun = this.run;
      float local8_16_m4090381550ffd8e4 = 0.0F;
      if (local5_13_m4090381550ffd8e4 > 0.0025000002F) {
         local8_16_m4090381550ffd8e4 = 1.0F;
         local7_15_m4090381550ffd8e4 = (float)Math.sqrt(local5_13_m4090381550ffd8e4) * 3.0F;
         float local9_17_m4090381550ffd8e4 = (float)Mth.atan2(local3_12_m4090381550ffd8e4, local1_11_m4090381550ffd8e4) * (180.0F / (float)Math.PI) - 90.0F;
         float local10_18_m4090381550ffd8e4 = Mth.abs(Mth.wrapDegrees(this.getYRot()) - local9_17_m4090381550ffd8e4);
         if (95.0F < local10_18_m4090381550ffd8e4 && local10_18_m4090381550ffd8e4 < 265.0F) {
            local6_14_m4090381550ffd8e4 = local9_17_m4090381550ffd8e4 - 180.0F;
         } else {
            local6_14_m4090381550ffd8e4 = local9_17_m4090381550ffd8e4;
         }
      }

      if (this.attackAnim > 0.0F) {
         local6_14_m4090381550ffd8e4 = this.getYRot();
      }

      if (!this.onGround()) {
         local8_16_m4090381550ffd8e4 = 0.0F;
      }

      this.run = this.run + (local8_16_m4090381550ffd8e4 - this.run) * 0.3F;
      ProfilerFiller local9_23_m4090381550ffd8e4 = Profiler.get();
      local9_23_m4090381550ffd8e4.push("headTurn");
      local7_15_m4090381550ffd8e4 = this.tickHeadTurn(local6_14_m4090381550ffd8e4, local7_15_m4090381550ffd8e4);
      local9_23_m4090381550ffd8e4.pop();
      local9_23_m4090381550ffd8e4.push("rangeChecks");

      while (this.getYRot() - this.yRotO < -180.0F) {
         this.yRotO -= 360.0F;
      }

      while (this.getYRot() - this.yRotO >= 180.0F) {
         this.yRotO += 360.0F;
      }

      while (this.yBodyRot - this.yBodyRotO < -180.0F) {
         this.yBodyRotO -= 360.0F;
      }

      while (this.yBodyRot - this.yBodyRotO >= 180.0F) {
         this.yBodyRotO += 360.0F;
      }

      while (this.getXRot() - this.xRotO < -180.0F) {
         this.xRotO -= 360.0F;
      }

      while (this.getXRot() - this.xRotO >= 180.0F) {
         this.xRotO += 360.0F;
      }

      while (this.yHeadRot - this.yHeadRotO < -180.0F) {
         this.yHeadRotO -= 360.0F;
      }

      while (this.yHeadRot - this.yHeadRotO >= 180.0F) {
         this.yHeadRotO += 360.0F;
      }

      local9_23_m4090381550ffd8e4.pop();
      this.animStep += local7_15_m4090381550ffd8e4;
      if (this.isFallFlying()) {
         this.fallFlyTicks++;
      } else {
         this.fallFlyTicks = 0;
      }

      if (this.isSleeping()) {
         this.setXRot(0.0F);
      }

      this.refreshDirtyAttributes();
      float local10_36_m4090381550ffd8e4 = this.getScale();
      if (local10_36_m4090381550ffd8e4 != this.appliedScale) {
         this.appliedScale = local10_36_m4090381550ffd8e4;
         this.refreshDimensions();
      }

      this.elytraAnimationState.tick();
   }

   @Override
   public Vec3 getPassengerRidingPosition(Entity arg0_m3e01dc77a2e6a812) {
      return this.position()
         .add(this.getPassengerAttachmentPoint(arg0_m3e01dc77a2e6a812, this.getDimensions(this.getPose()), this.getScale() * this.getAgeScale()));
   }

   @Override
   public boolean canFreeze() {
      if (this.isSpectator()) {
         return false;
      }

      boolean local1_4_mbd2941e90df4abe8 = !this.getItemBySlot(EquipmentSlot.HEAD).is(ItemTags.FREEZE_IMMUNE_WEARABLES)
         && !this.getItemBySlot(EquipmentSlot.CHEST).is(ItemTags.FREEZE_IMMUNE_WEARABLES)
         && !this.getItemBySlot(EquipmentSlot.LEGS).is(ItemTags.FREEZE_IMMUNE_WEARABLES)
         && !this.getItemBySlot(EquipmentSlot.FEET).is(ItemTags.FREEZE_IMMUNE_WEARABLES)
         && !this.getItemBySlot(EquipmentSlot.BODY).is(ItemTags.FREEZE_IMMUNE_WEARABLES);
      return local1_4_mbd2941e90df4abe8 && super.canFreeze();
   }

   private float overrideJumpYaw() {
      return this instanceof LocalPlayer && BaritoneAPI.getProvider().getBaritoneForPlayer((LocalPlayer)this) != null
         ? this.jumpRotationEvent.getYaw()
         : this.getYRot();
   }

   protected void completeUsingItem() {
      if (!this.level().isClientSide || this.isUsingItem()) {
         InteractionHand local1_2_m0fd2562d461a2ce6 = this.getUsedItemHand();
         if (!this.useItem.equals(this.getItemInHand(local1_2_m0fd2562d461a2ce6))) {
            this.releaseUsingItem();
         } else if (!this.useItem.isEmpty() && this.isUsingItem()) {
            ItemStack local2_4_m0fd2562d461a2ce6 = this.useItem.finishUsingItem(this.level(), this);
            if (local2_4_m0fd2562d461a2ce6 != this.useItem) {
               this.setItemInHand(local1_2_m0fd2562d461a2ce6, local2_4_m0fd2562d461a2ce6);
            }

            this.stopUsingItem();
         }
      }
   }

   protected double getEffectiveGravity() {
      boolean local1_3_m6ad66635894ae4f6 = this.getDeltaMovement().y <= 0.0;
      return local1_3_m6ad66635894ae4f6 && this.hasEffect(MobEffects.SLOW_FALLING) ? Math.min(this.getGravity(), 0.01) : this.getGravity();
   }

   private Vec3 updateFallFlyingMovement(Vec3 arg0_me3bf3d9cf8fb9eb1) {
      this.getBaritone().ifPresent(arg0_m3dce224f290546bb -> {
         this.elytraRotationEvent = new RotationMoveEvent(RotationMoveEvent.Type.MOTION_UPDATE, this.getYRot(), this.getXRot());
         arg0_m3dce224f290546bb.getGameEventHandler().onPlayerRotationMove(this.elytraRotationEvent);
         this.setYRot(this.elytraRotationEvent.getYaw());
         this.setXRot(this.elytraRotationEvent.getPitch());
      });
      Vec3 local2_1_me3bf3d9cf8fb9eb1 = this.getLookAngle();
      if (this instanceof LocalPlayer) {
         MovementRotationEvent local3_2_me3bf3d9cf8fb9eb1 = new MovementRotationEvent(this.getYRot(), this.getXRot());
         BritvaClient.getInstance().getEventBus().post(local3_2_me3bf3d9cf8fb9eb1);
         local2_1_me3bf3d9cf8fb9eb1 = this.getVectorForRotation(local3_2_me3bf3d9cf8fb9eb1.getPitch(), local3_2_me3bf3d9cf8fb9eb1.getYaw());
      }

      float local3_4_me3bf3d9cf8fb9eb1 = this.getXRot() * (float) (Math.PI / 180.0);
      double local4_5_me3bf3d9cf8fb9eb1 = Math.sqrt(
         local2_1_me3bf3d9cf8fb9eb1.x * local2_1_me3bf3d9cf8fb9eb1.x + local2_1_me3bf3d9cf8fb9eb1.z * local2_1_me3bf3d9cf8fb9eb1.z
      );
      double local6_6_me3bf3d9cf8fb9eb1 = arg0_me3bf3d9cf8fb9eb1.horizontalDistance();
      double local8_7_me3bf3d9cf8fb9eb1 = this.getEffectiveGravity();
      double local10_8_me3bf3d9cf8fb9eb1 = Mth.square(Math.cos(local3_4_me3bf3d9cf8fb9eb1));
      arg0_me3bf3d9cf8fb9eb1 = arg0_me3bf3d9cf8fb9eb1.add(0.0, local8_7_me3bf3d9cf8fb9eb1 * (-1.0 + local10_8_me3bf3d9cf8fb9eb1 * 0.75), 0.0);
      if (arg0_me3bf3d9cf8fb9eb1.y < 0.0 && local4_5_me3bf3d9cf8fb9eb1 > 0.0) {
         double local12_9_me3bf3d9cf8fb9eb1 = arg0_me3bf3d9cf8fb9eb1.y * -0.1 * local10_8_me3bf3d9cf8fb9eb1;
         arg0_me3bf3d9cf8fb9eb1 = arg0_me3bf3d9cf8fb9eb1.add(
            local2_1_me3bf3d9cf8fb9eb1.x * local12_9_me3bf3d9cf8fb9eb1 / local4_5_me3bf3d9cf8fb9eb1,
            local12_9_me3bf3d9cf8fb9eb1,
            local2_1_me3bf3d9cf8fb9eb1.z * local12_9_me3bf3d9cf8fb9eb1 / local4_5_me3bf3d9cf8fb9eb1
         );
      }

      if (local3_4_me3bf3d9cf8fb9eb1 < 0.0F && local4_5_me3bf3d9cf8fb9eb1 > 0.0) {
         double local12_11_me3bf3d9cf8fb9eb1 = local6_6_me3bf3d9cf8fb9eb1 * -Mth.sin(local3_4_me3bf3d9cf8fb9eb1) * 0.04;
         arg0_me3bf3d9cf8fb9eb1 = arg0_me3bf3d9cf8fb9eb1.add(
            -local2_1_me3bf3d9cf8fb9eb1.x * local12_11_me3bf3d9cf8fb9eb1 / local4_5_me3bf3d9cf8fb9eb1,
            local12_11_me3bf3d9cf8fb9eb1 * 3.2,
            -local2_1_me3bf3d9cf8fb9eb1.z * local12_11_me3bf3d9cf8fb9eb1 / local4_5_me3bf3d9cf8fb9eb1
         );
      }

      if (local4_5_me3bf3d9cf8fb9eb1 > 0.0) {
         arg0_me3bf3d9cf8fb9eb1 = arg0_me3bf3d9cf8fb9eb1.add(
            (local2_1_me3bf3d9cf8fb9eb1.x / local4_5_me3bf3d9cf8fb9eb1 * local6_6_me3bf3d9cf8fb9eb1 - arg0_me3bf3d9cf8fb9eb1.x) * 0.1,
            0.0,
            (local2_1_me3bf3d9cf8fb9eb1.z / local4_5_me3bf3d9cf8fb9eb1 * local6_6_me3bf3d9cf8fb9eb1 - arg0_me3bf3d9cf8fb9eb1.z) * 0.1
         );
      }

      return arg0_me3bf3d9cf8fb9eb1.multiply(0.99F, 0.98F, 0.99F);
   }

   public void clearSleepingPos() {
      this.entityData.set(SLEEPING_POS_ID, Optional.empty());
   }

   public boolean addEffect(MobEffectInstance arg0_mfd03d5e1333be2be, @Nullable Entity arg1_mfd03d5e1333be2be) {
      if (!this.canBeAffected(arg0_mfd03d5e1333be2be)) {
         return false;
      }

      MobEffectInstance local3_2_mfd03d5e1333be2be = this.activeEffects.get(arg0_mfd03d5e1333be2be.getEffect());
      boolean local4_3_mfd03d5e1333be2be = false;
      if (local3_2_mfd03d5e1333be2be == null) {
         this.activeEffects.put(arg0_mfd03d5e1333be2be.getEffect(), arg0_mfd03d5e1333be2be);
         this.onEffectAdded(arg0_mfd03d5e1333be2be, arg1_mfd03d5e1333be2be);
         local4_3_mfd03d5e1333be2be = true;
         arg0_mfd03d5e1333be2be.onEffectAdded(this);
      } else if (local3_2_mfd03d5e1333be2be.update(arg0_mfd03d5e1333be2be)) {
         this.onEffectUpdated(local3_2_mfd03d5e1333be2be, true, arg1_mfd03d5e1333be2be);
         local4_3_mfd03d5e1333be2be = true;
      }

      arg0_mfd03d5e1333be2be.onEffectStarted(this);
      return local4_3_mfd03d5e1333be2be;
   }

   protected void tickEffects() {
      Iterator<Holder<MobEffect>> local1_1_mf7adba97807c257c = this.activeEffects.keySet().iterator();

      try {
         while (local1_1_mf7adba97807c257c.hasNext()) {
            Holder<MobEffect> local2_2_mf7adba97807c257c = local1_1_mf7adba97807c257c.next();
            MobEffectInstance local3_3_mf7adba97807c257c = this.activeEffects.get(local2_2_mf7adba97807c257c);
            if (!local3_3_mf7adba97807c257c.tick(this, () -> this.onEffectUpdated(local3_3_mf7adba97807c257c, true, null))) {
               if (!this.level().isClientSide) {
                  local1_1_mf7adba97807c257c.remove();
                  this.onEffectsRemoved(List.of(local3_3_mf7adba97807c257c));
               }
            } else if (local3_3_mf7adba97807c257c.getDuration() % 600 == 0) {
               this.onEffectUpdated(local3_3_mf7adba97807c257c, false, null);
            }
         }
      } catch (ConcurrentModificationException var6) {
      }

      if (this.effectsDirty) {
         if (!this.level().isClientSide) {
            this.updateInvisibilityStatus();
            this.updateGlowingStatus();
         }

         this.effectsDirty = false;
      }

      List<ParticleOptions> local2_11_mf7adba97807c257c = this.entityData.get(DATA_EFFECT_PARTICLES);
      if (!local2_11_mf7adba97807c257c.isEmpty()) {
         boolean local3_12_mf7adba97807c257c = this.entityData.get(DATA_EFFECT_AMBIENCE_ID);
         int local4_15_mf7adba97807c257c = this.isInvisible() ? 15 : 4;
         int local5_18_mf7adba97807c257c = local3_12_mf7adba97807c257c ? 5 : 1;
         if (this.random.nextInt(local4_15_mf7adba97807c257c * local5_18_mf7adba97807c257c) == 0) {
            this.level()
               .addParticle(
                  Util.getRandom(local2_11_mf7adba97807c257c, this.random), this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 1.0, 1.0, 1.0
               );
         }
      }
   }

   @Override
   protected float getBlockSpeedFactor() {
      return Mth.lerp((float)this.getAttributeValue(Attributes.MOVEMENT_EFFICIENCY), super.getBlockSpeedFactor(), 1.0F);
   }

   public int getUseItemRemainingTicks() {
      return this.useItemRemaining;
   }

   protected EntityDimensions getDefaultDimensions(Pose arg0_m8a539a3d40b8c690) {
      return this.getType().getDimensions().scale(this.getAgeScale());
   }

   @Override
   public LivingEntity getLastAttacker() {
      return this.getLastHurtByMob();
   }

   protected float getDamageAfterArmorAbsorb(DamageSource arg0_m6256d3a358197f63, float arg1_m6256d3a358197f63) {
      if (!arg0_m6256d3a358197f63.is(DamageTypeTags.BYPASSES_ARMOR)) {
         this.hurtArmor(arg0_m6256d3a358197f63, arg1_m6256d3a358197f63);
         arg1_m6256d3a358197f63 = CombatRules.getDamageAfterAbsorb(
            this, arg1_m6256d3a358197f63, arg0_m6256d3a358197f63, this.getArmorValue(), (float)this.getAttributeValue(Attributes.ARMOR_TOUGHNESS)
         );
      }

      return arg1_m6256d3a358197f63;
   }

   public ImmutableList<Pose> getDismountPoses() {
      return ImmutableList.of(Pose.STANDING);
   }

   public void setSleepingPos(BlockPos arg0_maa78235c386d6a66) {
      this.entityData.set(SLEEPING_POS_ID, Optional.of(arg0_maa78235c386d6a66));
   }

   public boolean canBeAffected(MobEffectInstance arg0_m34c68bbe9e52768c) {
      if (this.getType().is(EntityTypeTags.IMMUNE_TO_INFESTED)) {
         return !arg0_m34c68bbe9e52768c.is(MobEffects.INFESTED);
      } else if (this.getType().is(EntityTypeTags.IMMUNE_TO_OOZING)) {
         return !arg0_m34c68bbe9e52768c.is(MobEffects.OOZING);
      } else {
         return !this.getType().is(EntityTypeTags.IGNORES_POISON_AND_REGEN)
            ? true
            : !arg0_m34c68bbe9e52768c.is(MobEffects.REGENERATION) && !arg0_m34c68bbe9e52768c.is(MobEffects.POISON);
      }
   }

   public boolean hasLineOfSight(
      Entity arg0_m20179c4fefa02c80, ClipContext.Block arg1_m20179c4fefa02c80, ClipContext.Fluid arg2_m20179c4fefa02c80, double arg3_m20179c4fefa02c80
   ) {
      if (arg0_m20179c4fefa02c80.level() != this.level()) {
         return false;
      }

      Vec3 local6_2_m20179c4fefa02c80 = new Vec3(this.getX(), this.getEyeY(), this.getZ());
      Vec3 local7_3_m20179c4fefa02c80 = new Vec3(arg0_m20179c4fefa02c80.getX(), arg3_m20179c4fefa02c80, arg0_m20179c4fefa02c80.getZ());
      return local7_3_m20179c4fefa02c80.distanceTo(local6_2_m20179c4fefa02c80) > 128.0
         ? false
         : this.level()
               .clip(new ClipContext(local6_2_m20179c4fefa02c80, local7_3_m20179c4fefa02c80, arg1_m20179c4fefa02c80, arg2_m20179c4fefa02c80, this))
               .getType()
            == HitResult.Type.MISS;
   }

   private void detectEquipmentUpdates() {
      Map<EquipmentSlot, ItemStack> local1_1_m4f9596be711f797a = this.collectEquipmentChanges();
      if (local1_1_m4f9596be711f797a != null) {
         this.handleHandSwap(local1_1_m4f9596be711f797a);
         if (!local1_1_m4f9596be711f797a.isEmpty()) {
            this.handleEquipmentChanges(local1_1_m4f9596be711f797a);
         }
      }
   }

   @Override
   public double lerpTargetX() {
      return this.lerpSteps > 0 ? this.lerpX : this.getX();
   }

   public final float getMaxHealth() {
      return (float)this.getAttributeValue(Attributes.MAX_HEALTH);
   }

   public void calculateEntityAnimation(boolean arg0_m802916715bf86d30) {
      float local2_3_m802916715bf86d30 = (float)Mth.length(this.getX() - this.xo, arg0_m802916715bf86d30 ? this.getY() - this.yo : 0.0, this.getZ() - this.zo);
      if (!this.isPassenger() && this.isAlive()) {
         this.updateWalkAnimation(local2_3_m802916715bf86d30);
      } else {
         this.walkAnimation.stop();
      }
   }

   public void onEquipItem(EquipmentSlot arg0_mc8a7bee7169abb41, ItemStack arg1_mc8a7bee7169abb41, ItemStack arg2_mc8a7bee7169abb41) {
      if (!this.level().isClientSide() && !this.isSpectator()) {
         boolean local4_3_mc8a7bee7169abb41 = arg2_mc8a7bee7169abb41.isEmpty() && arg1_mc8a7bee7169abb41.isEmpty();
         if (!local4_3_mc8a7bee7169abb41 && !ItemStack.isSameItemSameComponents(arg1_mc8a7bee7169abb41, arg2_mc8a7bee7169abb41) && !this.firstTick) {
            Equippable local5_4_mc8a7bee7169abb41 = arg2_mc8a7bee7169abb41.get(DataComponents.EQUIPPABLE);
            if (!this.isSilent() && local5_4_mc8a7bee7169abb41 != null && arg0_mc8a7bee7169abb41 == local5_4_mc8a7bee7169abb41.slot()) {
               this.level()
                  .playSeededSound(
                     null,
                     this.getX(),
                     this.getY(),
                     this.getZ(),
                     local5_4_mc8a7bee7169abb41.equipSound(),
                     this.getSoundSource(),
                     1.0F,
                     1.0F,
                     this.random.nextLong()
                  );
            }

            if (this.doesEmitEquipEvent(arg0_mc8a7bee7169abb41)) {
               this.gameEvent(local5_4_mc8a7bee7169abb41 != null ? GameEvent.EQUIP : GameEvent.UNEQUIP);
            }
         }
      }
   }

   public final void setAbsorptionAmount(float arg0_mc0bce3d71db5e300) {
      this.internalSetAbsorptionAmount(Mth.clamp(arg0_mc0bce3d71db5e300, 0.0F, this.getMaxAbsorption()));
   }

   @Nullable
   public ItemStack getItemBlockingWith() {
      if (this.isUsingItem() && !this.useItem.isEmpty()) {
         Item local1_1_m62f02488a292d9ca = this.useItem.getItem();
         if (local1_1_m62f02488a292d9ca.getUseAnimation(this.useItem) != ItemUseAnimation.BLOCK) {
            return null;
         } else {
            return local1_1_m62f02488a292d9ca.getUseDuration(this.useItem, this) - this.useItemRemaining < 5 ? null : this.useItem;
         }
      } else {
         return null;
      }
   }

   protected boolean isAlwaysExperienceDropper() {
      return false;
   }

   public boolean hasLineOfSight(Entity arg0_m01921ce5f2afba39) {
      return this.hasLineOfSight(arg0_m01921ce5f2afba39, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arg0_m01921ce5f2afba39.getEyeY());
   }

   protected void updateInvisibilityStatus() {
      if (this.activeEffects.isEmpty()) {
         this.removeEffectParticles();
         this.setInvisible(false);
      } else {
         this.setInvisible(this.hasEffect(MobEffects.INVISIBILITY));
         this.updateSynchronizedMobEffectParticles();
      }
   }

   protected boolean wouldNotSuffocateAtTargetPose(Pose arg0_m9ecfcc8eb2b21525) {
      AABB local2_1_m9ecfcc8eb2b21525 = this.getDimensions(arg0_m9ecfcc8eb2b21525).makeBoundingBox(this.position());
      return this.level().noBlockCollision(this, local2_1_m9ecfcc8eb2b21525);
   }

   @Override
   public boolean canUsePortal(boolean arg0_m9fc75f395937e7d7) {
      return super.canUsePortal(arg0_m9fc75f395937e7d7) && !this.isSleeping();
   }

   @Override
   public double lerpTargetY() {
      return this.lerpSteps > 0 ? this.lerpY : this.getY();
   }

   public boolean canUseSlot(EquipmentSlot arg0_mfeaab5786f063d76) {
      return false;
   }

   public void setJumping(boolean arg0_m1990b478910f419a) {
      this.jumping = arg0_m1990b478910f419a;
   }

   public Vec3 getFluidFallingAdjustedMovement(double arg0_mf9db0cbb2a4e0fc3, boolean arg1_mf9db0cbb2a4e0fc3, Vec3 arg2_mf9db0cbb2a4e0fc3) {
      if (arg0_mf9db0cbb2a4e0fc3 != 0.0 && !this.isSprinting()) {
         double local5_1_mf9db0cbb2a4e0fc3;
         if (arg1_mf9db0cbb2a4e0fc3
            && Math.abs(arg2_mf9db0cbb2a4e0fc3.y - 0.005) >= 0.003
            && Math.abs(arg2_mf9db0cbb2a4e0fc3.y - arg0_mf9db0cbb2a4e0fc3 / 16.0) < 0.003) {
            local5_1_mf9db0cbb2a4e0fc3 = -0.003;
         } else {
            local5_1_mf9db0cbb2a4e0fc3 = arg2_mf9db0cbb2a4e0fc3.y - arg0_mf9db0cbb2a4e0fc3 / 16.0;
         }

         return new Vec3(arg2_mf9db0cbb2a4e0fc3.x, local5_1_mf9db0cbb2a4e0fc3, arg2_mf9db0cbb2a4e0fc3.z);
      } else {
         return arg2_mf9db0cbb2a4e0fc3;
      }
   }

   protected void doPush(Entity arg0_m7e85c3750b019142) {
      arg0_m7e85c3750b019142.push(this);
   }

   protected void dropAllDeathLoot(ServerLevel arg0_m00eb78c0bc128afe, DamageSource arg1_m00eb78c0bc128afe) {
      boolean local3_3_m00eb78c0bc128afe = this.lastHurtByPlayerTime > 0;
      if (this.shouldDropLoot() && arg0_m00eb78c0bc128afe.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
         this.dropFromLootTable(arg0_m00eb78c0bc128afe, arg1_m00eb78c0bc128afe, local3_3_m00eb78c0bc128afe);
         this.dropCustomDeathLoot(arg0_m00eb78c0bc128afe, arg1_m00eb78c0bc128afe, local3_3_m00eb78c0bc128afe);
      }

      this.dropEquipment(arg0_m00eb78c0bc128afe);
      this.dropExperience(arg0_m00eb78c0bc128afe, arg1_m00eb78c0bc128afe.getEntity());
   }

   public void makeSound(@Nullable SoundEvent arg0_m0dc5d21d729388a3) {
      if (arg0_m0dc5d21d729388a3 != null) {
         this.playSound(arg0_m0dc5d21d729388a3, this.getSoundVolume(), this.getVoicePitch());
      }
   }

   public void take(Entity arg0_m8d8af5fedf48106d, int arg1_m8d8af5fedf48106d) {
      if (!arg0_m8d8af5fedf48106d.isRemoved()
         && !this.level().isClientSide
         && (arg0_m8d8af5fedf48106d instanceof ItemEntity || arg0_m8d8af5fedf48106d instanceof AbstractArrow || arg0_m8d8af5fedf48106d instanceof ExperienceOrb)
         )
       {
         ((ServerLevel)this.level())
            .getChunkSource()
            .broadcast(arg0_m8d8af5fedf48106d, new ClientboundTakeItemEntityPacket(arg0_m8d8af5fedf48106d.getId(), this.getId(), arg1_m8d8af5fedf48106d));
      }
   }

   private void travelInAir(Vec3 arg0_md917df22f34832db) {
      BlockPos local2_1_md917df22f34832db = this.getBlockPosBelowThatAffectsMyMovement();
      float local3_4_md917df22f34832db = this.onGround() ? this.level().getBlockState(local2_1_md917df22f34832db).getBlock().getFriction() : 1.0F;
      float local4_5_md917df22f34832db = local3_4_md917df22f34832db * 0.91F;
      Vec3 local5_6_md917df22f34832db = this.handleRelativeFrictionAndCalculateMovement(arg0_md917df22f34832db, local3_4_md917df22f34832db);
      double local6_7_md917df22f34832db = local5_6_md917df22f34832db.y;
      MobEffectInstance local8_8_md917df22f34832db = this.getEffect(MobEffects.LEVITATION);
      if (local8_8_md917df22f34832db != null) {
         local6_7_md917df22f34832db += (0.05 * (local8_8_md917df22f34832db.getAmplifier() + 1) - local5_6_md917df22f34832db.y) * 0.2;
      } else if (!this.level().isClientSide || this.level().hasChunkAt(local2_1_md917df22f34832db)) {
         local6_7_md917df22f34832db -= this.getEffectiveGravity();
      } else if (this.getY() > this.level().getMinY()) {
         local6_7_md917df22f34832db = -0.1;
      } else {
         local6_7_md917df22f34832db = 0.0;
      }

      if (this.shouldDiscardFriction()) {
         this.setDeltaMovement(local5_6_md917df22f34832db.x, local6_7_md917df22f34832db, local5_6_md917df22f34832db.z);
      } else {
         float local9_17_md917df22f34832db = this instanceof FlyingAnimal ? local4_5_md917df22f34832db : 0.98F;
         this.setDeltaMovement(
            local5_6_md917df22f34832db.x * local4_5_md917df22f34832db,
            local6_7_md917df22f34832db * local9_17_md917df22f34832db,
            local5_6_md917df22f34832db.z * local4_5_md917df22f34832db
         );
      }
   }

   private void dismountVehicle(Entity arg0_m317cb97ec8c62769) {
      Vec3 local2_1_m317cb97ec8c62769;
      if (this.isRemoved()) {
         local2_1_m317cb97ec8c62769 = this.position();
      } else if (!arg0_m317cb97ec8c62769.isRemoved() && !this.level().getBlockState(arg0_m317cb97ec8c62769.blockPosition()).is(BlockTags.PORTALS)) {
         local2_1_m317cb97ec8c62769 = arg0_m317cb97ec8c62769.getDismountLocationForPassenger(this);
      } else {
         double local3_5_m317cb97ec8c62769 = Math.max(this.getY(), arg0_m317cb97ec8c62769.getY());
         local2_1_m317cb97ec8c62769 = new Vec3(this.getX(), local3_5_m317cb97ec8c62769, this.getZ());
         boolean local5_9_m317cb97ec8c62769 = this.getBbWidth() <= 4.0F && this.getBbHeight() <= 4.0F;
         if (local5_9_m317cb97ec8c62769) {
            double local6_10_m317cb97ec8c62769 = this.getBbHeight() / 2.0;
            Vec3 local8_11_m317cb97ec8c62769 = local2_1_m317cb97ec8c62769.add(0.0, local6_10_m317cb97ec8c62769, 0.0);
            VoxelShape local9_12_m317cb97ec8c62769 = Shapes.create(
               AABB.ofSize(local8_11_m317cb97ec8c62769, this.getBbWidth(), this.getBbHeight(), this.getBbWidth())
            );
            local2_1_m317cb97ec8c62769 = this.level()
               .findFreePosition(this, local9_12_m317cb97ec8c62769, local8_11_m317cb97ec8c62769, this.getBbWidth(), this.getBbHeight(), this.getBbWidth())
               .map(arg1_ma894a09da2bc66cc -> arg1_ma894a09da2bc66cc.add(0.0, -local6_10_m317cb97ec8c62769, 0.0))
               .orElse(local2_1_m317cb97ec8c62769);
         }
      }

      this.dismountTo(local2_1_m317cb97ec8c62769.x, local2_1_m317cb97ec8c62769.y, local2_1_m317cb97ec8c62769.z);
   }

   protected Brain.Provider<?> brainProvider() {
      return Brain.provider(ImmutableList.of(), ImmutableList.of());
   }

   protected void updateSwingTime() {
      int local1_1_mfda92a8f64e541ae = this.getCurrentSwingDuration();
      if (this.swinging) {
         this.swingTime++;
         if (this.swingTime >= local1_1_mfda92a8f64e541ae) {
            this.swingTime = 0;
            this.swinging = false;
         }
      } else {
         this.swingTime = 0;
      }

      this.attackAnim = (float)this.swingTime / local1_1_mfda92a8f64e541ae;
   }

   public void travel(Vec3 arg0_me5f4c9c45da13f02) {
      if (this.isControlledByLocalInstance()) {
         FluidState local2_1_me5f4c9c45da13f02 = this.level().getFluidState(this.blockPosition());
         if ((this.isInWater() || this.isInLava()) && this.isAffectedByFluids() && !this.canStandOnFluid(local2_1_me5f4c9c45da13f02)) {
            this.travelInFluid(arg0_me5f4c9c45da13f02);
         } else if (this.isFallFlying()) {
            this.travelFallFlying();
         } else {
            this.travelInAir(arg0_me5f4c9c45da13f02);
         }
      }

      if (this == Minecraft.getInstance().player) {
         BritvaClient.getInstance().getEventBus().post(new PlayerTravelEvent(arg0_me5f4c9c45da13f02));
      }
   }

   public static Vec3 resetForwardDirectionOfRelativePortalPosition(Vec3 arg0_m38e397f687937b1f) {
      return new Vec3(arg0_m38e397f687937b1f.x, arg0_m38e397f687937b1f.y, 0.0);
   }

   protected void blockUsingShield(LivingEntity arg0_mc68275c42e48a683) {
      arg0_mc68275c42e48a683.blockedByShield(this);
   }

   @Override
   public boolean isCurrentlyGlowing() {
      return !this.level().isClientSide() && this.hasEffect(MobEffects.GLOWING) || super.isCurrentlyGlowing();
   }

   @Override
   public void lerpHeadTo(float arg0_md372cb8cc7371f75, int arg1_md372cb8cc7371f75) {
      this.lerpYHeadRot = arg0_md372cb8cc7371f75;
      this.lerpHeadSteps = arg1_md372cb8cc7371f75;
   }

   protected boolean isImmobile() {
      return this.isDeadOrDying();
   }

   @Nullable
   public Direction getBedOrientation() {
      BlockPos local1_1_m04b928716d6d33f9 = this.getSleepingPos().orElse(null);
      return local1_1_m04b928716d6d33f9 != null ? BedBlock.getBedOrientation(this.level(), local1_1_m04b928716d6d33f9) : null;
   }

   public ItemStack getOffhandItem() {
      return this.getItemBySlot(EquipmentSlot.OFFHAND);
   }

   public Brain<?> getBrain() {
      return this.brain;
   }

   public void setLastHurtMob(Entity arg0_m2624d15e6ad588d0) {
      if (arg0_m2624d15e6ad588d0 instanceof LivingEntity) {
         this.lastHurtMob = (LivingEntity)arg0_m2624d15e6ad588d0;
      } else {
         this.lastHurtMob = null;
      }

      this.lastHurtMobTimestamp = this.tickCount;
   }

   public boolean isFallFlying() {
      return this.getSharedFlag(7);
   }

   public boolean canDisableShield() {
      return this.getWeaponItem().getItem() instanceof AxeItem;
   }

   public int getTicksUsingItem() {
      return this.isUsingItem() ? this.useItem.getUseDuration(this) - this.getUseItemRemainingTicks() : 0;
   }

   protected void onEffectsRemoved(Collection<MobEffectInstance> arg0_m7c7d08bdc15737e5) {
      this.effectsDirty = true;
      if (!this.level().isClientSide) {
         for (MobEffectInstance local3_2_m7c7d08bdc15737e5 : arg0_m7c7d08bdc15737e5) {
            local3_2_m7c7d08bdc15737e5.getEffect().value().removeAttributeModifiers(this.getAttributes());

            for (Entity local5_4_m7c7d08bdc15737e5 : this.getPassengers()) {
               if (local5_4_m7c7d08bdc15737e5 instanceof ServerPlayer local6_5_m7c7d08bdc15737e5) {
                  local6_5_m7c7d08bdc15737e5.connection.send(new ClientboundRemoveMobEffectPacket(this.getId(), local3_2_m7c7d08bdc15737e5.getEffect()));
               }
            }
         }

         this.refreshDirtyAttributes();
      }
   }

   public boolean canPickUpLoot() {
      return false;
   }

   @VisibleForTesting
   public int getLastHurtByPlayerTime() {
      return this.lastHurtByPlayerTime;
   }

   public boolean isAffectedByPotions() {
      return !this.isDeadOrDying();
   }

   public boolean hasItemInSlot(EquipmentSlot arg0_m2dc9401170edc5a0) {
      return !this.getItemBySlot(arg0_m2dc9401170edc5a0).isEmpty();
   }

   public boolean isBaby() {
      return false;
   }

   public int getLastHurtByMobTimestamp() {
      return this.lastHurtByMobTimestamp;
   }

   public abstract Iterable<ItemStack> getArmorSlots();

   public float getHealth() {
      return this.entityData.get(DATA_HEALTH_ID);
   }

   public boolean isHolding(Item arg0_m676f74e85deb76e7) {
      return this.isHolding(arg1_mdf36fbb06e02df99 -> arg1_mdf36fbb06e02df99.is(arg0_m676f74e85deb76e7));
   }

   @Override
   public void baseTick() {
      this.oAttackAnim = this.attackAnim;
      if (this.firstTick) {
         this.getSleepingPos().ifPresent(this::setPosToBed);
      }

      if (this.level() instanceof ServerLevel local1_2_m529a1789c57fd2ec) {
         EnchantmentHelper.tickEffects(local1_2_m529a1789c57fd2ec, this);
      }

      super.baseTick();
      ProfilerFiller local1_4_m529a1789c57fd2ec = Profiler.get();
      local1_4_m529a1789c57fd2ec.push("livingEntityBaseTick");
      if (this.fireImmune() || this.level().isClientSide) {
         this.clearFire();
      }

      if (this.isAlive()) {
         boolean local2_7_m529a1789c57fd2ec = this instanceof Player;
         if (this.level() instanceof ServerLevel local3_8_m529a1789c57fd2ec) {
            if (this.isInWall()) {
               this.hurtServer(local3_8_m529a1789c57fd2ec, this.damageSources().inWall(), 1.0F);
            } else if (local2_7_m529a1789c57fd2ec && !this.level().getWorldBorder().isWithinBounds(this.getBoundingBox())) {
               double local4_10_m529a1789c57fd2ec = this.level().getWorldBorder().getDistanceToBorder(this) + this.level().getWorldBorder().getDamageSafeZone();
               if (local4_10_m529a1789c57fd2ec < 0.0) {
                  double local6_11_m529a1789c57fd2ec = this.level().getWorldBorder().getDamagePerBlock();
                  if (local6_11_m529a1789c57fd2ec > 0.0) {
                     this.hurtServer(
                        local3_8_m529a1789c57fd2ec,
                        this.damageSources().outOfBorder(),
                        Math.max(1, Mth.floor(-local4_10_m529a1789c57fd2ec * local6_11_m529a1789c57fd2ec))
                     );
                  }
               }
            }
         }

         if (this.isEyeInFluid(FluidTags.WATER)
            && !this.level().getBlockState(BlockPos.containing(this.getX(), this.getEyeY(), this.getZ())).is(Blocks.BUBBLE_COLUMN)) {
            boolean local3_16_m529a1789c57fd2ec = !this.canBreatheUnderwater()
               && !MobEffectUtil.hasWaterBreathing(this)
               && (!local2_7_m529a1789c57fd2ec || !((Player)this).getAbilities().invulnerable);
            if (local3_16_m529a1789c57fd2ec) {
               this.setAirSupply(this.decreaseAirSupply(this.getAirSupply()));
               if (this.getAirSupply() == -20) {
                  this.setAirSupply(0);
                  Vec3 local4_17_m529a1789c57fd2ec = this.getDeltaMovement();

                  for (int local5_18_m529a1789c57fd2ec = 0; local5_18_m529a1789c57fd2ec < 8; local5_18_m529a1789c57fd2ec++) {
                     double local6_19_m529a1789c57fd2ec = this.random.nextDouble() - this.random.nextDouble();
                     double local8_20_m529a1789c57fd2ec = this.random.nextDouble() - this.random.nextDouble();
                     double local10_21_m529a1789c57fd2ec = this.random.nextDouble() - this.random.nextDouble();
                     this.level()
                        .addParticle(
                           ParticleTypes.BUBBLE,
                           this.getX() + local6_19_m529a1789c57fd2ec,
                           this.getY() + local8_20_m529a1789c57fd2ec,
                           this.getZ() + local10_21_m529a1789c57fd2ec,
                           local4_17_m529a1789c57fd2ec.x,
                           local4_17_m529a1789c57fd2ec.y,
                           local4_17_m529a1789c57fd2ec.z
                        );
                  }

                  this.hurt(this.damageSources().drown(), 2.0F);
               }
            } else if (this.getAirSupply() < this.getMaxAirSupply()) {
               this.setAirSupply(this.increaseAirSupply(this.getAirSupply()));
            }

            if (!this.level().isClientSide && this.isPassenger() && this.getVehicle() != null && this.getVehicle().dismountsUnderwater()) {
               this.stopRiding();
            }
         } else if (this.getAirSupply() < this.getMaxAirSupply()) {
            this.setAirSupply(this.increaseAirSupply(this.getAirSupply()));
         }

         if (this.level() instanceof ServerLevel local3_30_m529a1789c57fd2ec) {
            BlockPos local4_31_m529a1789c57fd2ec = this.blockPosition();
            if (!Objects.equal(this.lastPos, local4_31_m529a1789c57fd2ec)) {
               this.lastPos = local4_31_m529a1789c57fd2ec;
               this.onChangedBlock(local3_30_m529a1789c57fd2ec, local4_31_m529a1789c57fd2ec);
            }
         }
      }

      if (this.isAlive() && (this.isInWaterRainOrBubble() || this.isInPowderSnow)) {
         this.extinguishFire();
      }

      if (this.hurtTime > 0) {
         this.hurtTime--;
      }

      if (this.invulnerableTime > 0 && !(this instanceof ServerPlayer)) {
         this.invulnerableTime--;
      }

      if (this.isDeadOrDying() && this.level().shouldTickDeath(this)) {
         this.tickDeath();
      }

      if (this.lastHurtByPlayerTime > 0) {
         this.lastHurtByPlayerTime--;
      } else {
         this.lastHurtByPlayer = null;
      }

      if (this.lastHurtMob != null && !this.lastHurtMob.isAlive()) {
         this.lastHurtMob = null;
      }

      if (this.lastHurtByMob != null) {
         if (!this.lastHurtByMob.isAlive()) {
            this.setLastHurtByMob(null);
         } else if (this.tickCount - this.lastHurtByMobTimestamp > 100) {
            this.setLastHurtByMob(null);
         }
      }

      this.tickEffects();
      this.animStepO = this.animStep;
      this.yBodyRotO = this.yBodyRot;
      this.yHeadRotO = this.yHeadRot;
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
      local1_4_m529a1789c57fd2ec.pop();
   }

   @Nullable
   public LivingEntity getKillCredit() {
      if (this.lastHurtByPlayer != null) {
         return this.lastHurtByPlayer;
      } else {
         return this.lastHurtByMob != null ? this.lastHurtByMob : null;
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m7a80595d8c2aa47b) {
      arg0_m7a80595d8c2aa47b.define(DATA_LIVING_ENTITY_FLAGS, (byte)0);
      arg0_m7a80595d8c2aa47b.define(DATA_EFFECT_PARTICLES, List.of());
      arg0_m7a80595d8c2aa47b.define(DATA_EFFECT_AMBIENCE_ID, false);
      arg0_m7a80595d8c2aa47b.define(DATA_ARROW_COUNT_ID, 0);
      arg0_m7a80595d8c2aa47b.define(DATA_STINGER_COUNT_ID, 0);
      arg0_m7a80595d8c2aa47b.define(DATA_HEALTH_ID, 1.0F);
      arg0_m7a80595d8c2aa47b.define(SLEEPING_POS_ID, Optional.empty());
   }

   public boolean onClimbable() {
      if (this.isSpectator()) {
         return false;
      } else {
         BlockPos local1_2_m19bb5c13d26ee336 = this.blockPosition();
         BlockState local2_3_m19bb5c13d26ee336 = this.getInBlockState();
         if (local2_3_m19bb5c13d26ee336.is(BlockTags.CLIMBABLE)) {
            this.lastClimbablePos = Optional.of(local1_2_m19bb5c13d26ee336);
            return true;
         } else if (local2_3_m19bb5c13d26ee336.getBlock() instanceof TrapDoorBlock
            && this.trapdoorUsableAsLadder(local1_2_m19bb5c13d26ee336, local2_3_m19bb5c13d26ee336)) {
            this.lastClimbablePos = Optional.of(local1_2_m19bb5c13d26ee336);
            return true;
         } else {
            return false;
         }
      }
   }

   private Vec3 handleOnClimbable(Vec3 arg0_mabb28e520e809f4a) {
      if (this.onClimbable()) {
         this.resetFallDistance();
         float local2_1_mabb28e520e809f4a = 0.15F;
         double local3_2_mabb28e520e809f4a = Mth.clamp(arg0_mabb28e520e809f4a.x, -0.15F, 0.15F);
         double local5_3_mabb28e520e809f4a = Mth.clamp(arg0_mabb28e520e809f4a.z, -0.15F, 0.15F);
         double local7_4_mabb28e520e809f4a = Math.max(arg0_mabb28e520e809f4a.y, -0.15F);
         if (local7_4_mabb28e520e809f4a < 0.0
            && !this.getInBlockState().is(Blocks.SCAFFOLDING)
            && this.isSuppressingSlidingDownLadder()
            && this instanceof Player) {
            local7_4_mabb28e520e809f4a = 0.0;
         }

         arg0_mabb28e520e809f4a = new Vec3(local3_2_mabb28e520e809f4a, local7_4_mabb28e520e809f4a, local5_3_mabb28e520e809f4a);
      }

      return arg0_mabb28e520e809f4a;
   }

   public final int getExperienceReward(ServerLevel arg0_m3a4910c7b3b5e18a, @Nullable Entity arg1_m3a4910c7b3b5e18a) {
      return EnchantmentHelper.processMobExperience(arg0_m3a4910c7b3b5e18a, arg1_m3a4910c7b3b5e18a, this, this.getBaseExperienceReward(arg0_m3a4910c7b3b5e18a));
   }

   public void knockback(double arg0_mae184f25ee76a920, double arg1_mae184f25ee76a920, double arg2_mae184f25ee76a920) {
      arg0_mae184f25ee76a920 *= 1.0 - this.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
      if (!(arg0_mae184f25ee76a920 <= 0.0)) {
         this.hasImpulse = true;
         Vec3 local7_1_mae184f25ee76a920 = this.getDeltaMovement();

         while (arg1_mae184f25ee76a920 * arg1_mae184f25ee76a920 + arg2_mae184f25ee76a920 * arg2_mae184f25ee76a920 < 1.0E-5F) {
            arg1_mae184f25ee76a920 = (Math.random() - Math.random()) * 0.01;
            arg2_mae184f25ee76a920 = (Math.random() - Math.random()) * 0.01;
         }

         Vec3 local8_3_mae184f25ee76a920 = new Vec3(arg1_mae184f25ee76a920, 0.0, arg2_mae184f25ee76a920).normalize().scale(arg0_mae184f25ee76a920);
         this.setDeltaMovement(
            local7_1_mae184f25ee76a920.x / 2.0 - local8_3_mae184f25ee76a920.x,
            this.onGround() ? Math.min(0.4, local7_1_mae184f25ee76a920.y / 2.0 + arg0_mae184f25ee76a920) : local7_1_mae184f25ee76a920.y,
            local7_1_mae184f25ee76a920.z / 2.0 - local8_3_mae184f25ee76a920.z
         );
      }
   }

   protected float getRiddenSpeed(Player arg0_m13dbbe58e69e9b76) {
      return this.getSpeed();
   }

   public static EquipmentSlot getSlotForHand(InteractionHand arg0_mbd81f33f3c402f1d) {
      return arg0_mbd81f33f3c402f1d == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
   }

   @Nullable
   private Map<EquipmentSlot, ItemStack> collectEquipmentChanges() {
      Map<EquipmentSlot, ItemStack> local1_1_mf5a3cd282deec6c9 = null;

      for (EquipmentSlot local3_3_mf5a3cd282deec6c9 : EquipmentSlot.VALUES) {
         ItemStack local4_9_mf5a3cd282deec6c9 = switch (local3_3_mf5a3cd282deec6c9.getType()) {
            case HAND -> this.getLastHandItem(local3_3_mf5a3cd282deec6c9);
            case HUMANOID_ARMOR -> this.getLastArmorItem(local3_3_mf5a3cd282deec6c9);
            case ANIMAL_ARMOR -> this.lastBodyItemStack;
         };
         ItemStack local5_10_mf5a3cd282deec6c9 = this.getItemBySlot(local3_3_mf5a3cd282deec6c9);
         if (this.equipmentHasChanged(local4_9_mf5a3cd282deec6c9, local5_10_mf5a3cd282deec6c9)) {
            if (local1_1_mf5a3cd282deec6c9 == null) {
               local1_1_mf5a3cd282deec6c9 = Maps.newEnumMap(EquipmentSlot.class);
            }

            local1_1_mf5a3cd282deec6c9.put(local3_3_mf5a3cd282deec6c9, local5_10_mf5a3cd282deec6c9);
            AttributeMap local6_12_mf5a3cd282deec6c9 = this.getAttributes();
            if (!local4_9_mf5a3cd282deec6c9.isEmpty()) {
               this.stopLocationBasedEffects(local4_9_mf5a3cd282deec6c9, local3_3_mf5a3cd282deec6c9, local6_12_mf5a3cd282deec6c9);
            }
         }
      }

      if (local1_1_mf5a3cd282deec6c9 != null) {
         for (Entry<EquipmentSlot, ItemStack> local3_16_mf5a3cd282deec6c9 : local1_1_mf5a3cd282deec6c9.entrySet()) {
            EquipmentSlot local4_17_mf5a3cd282deec6c9 = local3_16_mf5a3cd282deec6c9.getKey();
            ItemStack local5_18_mf5a3cd282deec6c9 = local3_16_mf5a3cd282deec6c9.getValue();
            if (!local5_18_mf5a3cd282deec6c9.isEmpty() && !local5_18_mf5a3cd282deec6c9.isBroken()) {
               local5_18_mf5a3cd282deec6c9.forEachModifier(local4_17_mf5a3cd282deec6c9, (arg0_m6f83ef0c32561054, arg1_m6f83ef0c32561054) -> {
                  AttributeInstance local3_1_m6f83ef0c32561054 = this.attributes.getInstance(arg0_m6f83ef0c32561054);
                  if (local3_1_m6f83ef0c32561054 != null) {
                     local3_1_m6f83ef0c32561054.removeModifier(arg1_m6f83ef0c32561054.id());
                     local3_1_m6f83ef0c32561054.addTransientModifier(arg1_m6f83ef0c32561054);
                  }
               });
               if (this.level() instanceof ServerLevel local6_19_mf5a3cd282deec6c9) {
                  EnchantmentHelper.runLocationChangedEffects(local6_19_mf5a3cd282deec6c9, local5_18_mf5a3cd282deec6c9, this, local4_17_mf5a3cd282deec6c9);
               }
            }
         }
      }

      return local1_1_mf5a3cd282deec6c9;
   }

   @Override
   public void cancelLerp() {
      this.lerpSteps = 0;
   }

   public boolean isSleeping() {
      return this.getSleepingPos().isPresent();
   }

   public void releaseUsingItem() {
      if (!this.useItem.isEmpty()) {
         this.useItem.releaseUsing(this.level(), this, this.getUseItemRemainingTicks());
         if (this.useItem.useOnRelease()) {
            this.updatingUsingItem();
         }
      }

      this.stopUsingItem();
   }

   public boolean isLookingAtMe(
      LivingEntity arg0_m83d0be78305fa7e6,
      double arg1_m83d0be78305fa7e6,
      boolean arg2_m83d0be78305fa7e6,
      boolean arg3_m83d0be78305fa7e6,
      double... arg4_m83d0be78305fa7e6
   ) {
      Vec3 local7_1_m83d0be78305fa7e6 = arg0_m83d0be78305fa7e6.getViewVector(1.0F).normalize();

      for (double local11_3_m83d0be78305fa7e6 : arg4_m83d0be78305fa7e6) {
         Vec3 local13_4_m83d0be78305fa7e6 = new Vec3(
            this.getX() - arg0_m83d0be78305fa7e6.getX(),
            local11_3_m83d0be78305fa7e6 - arg0_m83d0be78305fa7e6.getEyeY(),
            this.getZ() - arg0_m83d0be78305fa7e6.getZ()
         );
         double local14_5_m83d0be78305fa7e6 = local13_4_m83d0be78305fa7e6.length();
         local13_4_m83d0be78305fa7e6 = local13_4_m83d0be78305fa7e6.normalize();
         double local16_6_m83d0be78305fa7e6 = local7_1_m83d0be78305fa7e6.dot(local13_4_m83d0be78305fa7e6);
         if (local16_6_m83d0be78305fa7e6 > 1.0 - arg1_m83d0be78305fa7e6 / (arg2_m83d0be78305fa7e6 ? local14_5_m83d0be78305fa7e6 : 1.0)
            && arg0_m83d0be78305fa7e6.hasLineOfSight(
               this, arg3_m83d0be78305fa7e6 ? ClipContext.Block.VISUAL : ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, local11_3_m83d0be78305fa7e6
            )) {
            return true;
         }
      }

      return false;
   }

   public final EquipmentSlot getEquipmentSlotForItem(ItemStack arg0_m1310dec4202cc77e) {
      Equippable local2_1_m1310dec4202cc77e = arg0_m1310dec4202cc77e.get(DataComponents.EQUIPPABLE);
      return local2_1_m1310dec4202cc77e != null && this.canUseSlot(local2_1_m1310dec4202cc77e.slot())
         ? local2_1_m1310dec4202cc77e.slot()
         : EquipmentSlot.MAINHAND;
   }

   public boolean isHolding(Predicate<ItemStack> arg0_mb6a9c190c6365800) {
      return arg0_mb6a9c190c6365800.test(this.getMainHandItem()) || arg0_mb6a9c190c6365800.test(this.getOffhandItem());
   }

   public final int getArrowCount() {
      return this.entityData.get(DATA_ARROW_COUNT_ID);
   }

   protected void playHurtSound(DamageSource arg0_m98c9e60af62fb9b8) {
      this.makeSound(this.getHurtSound(arg0_m98c9e60af62fb9b8));
   }

   public void onLeaveCombat() {
   }

   private void refreshDirtyAttributes() {
      Set<AttributeInstance> local1_1_md84d29f46bd810ab = this.getAttributes().getAttributesToUpdate();

      for (AttributeInstance local3_3_md84d29f46bd810ab : local1_1_md84d29f46bd810ab) {
         this.onAttributeUpdated(local3_3_md84d29f46bd810ab.getAttribute());
      }

      local1_1_md84d29f46bd810ab.clear();
   }

   public void onEquippedItemBroken(Item arg0_m7d2ee8fbba1e9296, EquipmentSlot arg1_m7d2ee8fbba1e9296) {
      this.level().broadcastEntityEvent(this, entityEventForEquipmentBreak(arg1_m7d2ee8fbba1e9296));
      this.stopLocationBasedEffects(this.getItemBySlot(arg1_m7d2ee8fbba1e9296), arg1_m7d2ee8fbba1e9296, this.attributes);
   }

   public ItemStack getItemHeldByArm(HumanoidArm arg0_m3c164d2eb6d9a566) {
      return this.getMainArm() == arg0_m3c164d2eb6d9a566 ? this.getMainHandItem() : this.getOffhandItem();
   }

   protected void actuallyHurt(ServerLevel arg0_m588ea89f86f25079, DamageSource arg1_m588ea89f86f25079, float arg2_m588ea89f86f25079) {
      if (!this.isInvulnerableTo(arg0_m588ea89f86f25079, arg1_m588ea89f86f25079)) {
         arg2_m588ea89f86f25079 = this.getDamageAfterArmorAbsorb(arg1_m588ea89f86f25079, arg2_m588ea89f86f25079);
         arg2_m588ea89f86f25079 = this.getDamageAfterMagicAbsorb(arg1_m588ea89f86f25079, arg2_m588ea89f86f25079);
         float local4_1_m588ea89f86f25079 = Math.max(arg2_m588ea89f86f25079 - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (arg2_m588ea89f86f25079 - local4_1_m588ea89f86f25079));
         float local5_2_m588ea89f86f25079 = arg2_m588ea89f86f25079 - local4_1_m588ea89f86f25079;
         if (local5_2_m588ea89f86f25079 > 0.0F
            && local5_2_m588ea89f86f25079 < 3.4028235E37F
            && arg1_m588ea89f86f25079.getEntity() instanceof ServerPlayer local6_3_m588ea89f86f25079) {
            local6_3_m588ea89f86f25079.awardStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(local5_2_m588ea89f86f25079 * 10.0F));
         }

         if (local4_1_m588ea89f86f25079 != 0.0F) {
            this.getCombatTracker().recordDamage(arg1_m588ea89f86f25079, local4_1_m588ea89f86f25079);
            this.setHealth(this.getHealth() - local4_1_m588ea89f86f25079);
            this.setAbsorptionAmount(this.getAbsorptionAmount() - local4_1_m588ea89f86f25079);
            this.gameEvent(GameEvent.ENTITY_DAMAGE);
         }
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_ma866236e34a0f45b) {
      arg0_ma866236e34a0f45b.putFloat("Health", this.getHealth());
      arg0_ma866236e34a0f45b.putShort("HurtTime", (short)this.hurtTime);
      arg0_ma866236e34a0f45b.putInt("HurtByTimestamp", this.lastHurtByMobTimestamp);
      arg0_ma866236e34a0f45b.putShort("DeathTime", (short)this.deathTime);
      arg0_ma866236e34a0f45b.putFloat("AbsorptionAmount", this.getAbsorptionAmount());
      arg0_ma866236e34a0f45b.put("attributes", this.getAttributes().save());
      if (!this.activeEffects.isEmpty()) {
         ListTag local2_1_ma866236e34a0f45b = new ListTag();

         for (MobEffectInstance local4_3_ma866236e34a0f45b : this.activeEffects.values()) {
            local2_1_ma866236e34a0f45b.add(local4_3_ma866236e34a0f45b.save());
         }

         arg0_ma866236e34a0f45b.put("active_effects", local2_1_ma866236e34a0f45b);
      }

      arg0_ma866236e34a0f45b.putBoolean("FallFlying", this.isFallFlying());
      this.getSleepingPos().ifPresent(arg1_m21c730319c97edab -> {
         arg0_ma866236e34a0f45b.putInt("SleepingX", arg1_m21c730319c97edab.getX());
         arg0_ma866236e34a0f45b.putInt("SleepingY", arg1_m21c730319c97edab.getY());
         arg0_ma866236e34a0f45b.putInt("SleepingZ", arg1_m21c730319c97edab.getZ());
      });
      DataResult<Tag> local2_7_ma866236e34a0f45b = this.brain.serializeStart(NbtOps.INSTANCE);
      local2_7_ma866236e34a0f45b.resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m249b2ac2c18888b5 -> arg0_ma866236e34a0f45b.put("Brain", arg1_m249b2ac2c18888b5));
   }

   protected void doAutoAttackOnTouch(LivingEntity arg0_m18ce135f776bc332) {
   }

   protected void triggerOnDeathMobEffects(ServerLevel arg0_m7aa56b45ffdb440f, Entity.RemovalReason arg1_m7aa56b45ffdb440f) {
      for (MobEffectInstance local4_2_m7aa56b45ffdb440f : this.getActiveEffects()) {
         local4_2_m7aa56b45ffdb440f.onMobRemoved(arg0_m7aa56b45ffdb440f, this, arg1_m7aa56b45ffdb440f);
      }

      this.activeEffects.clear();
   }

   protected void pushEntities() {
      if (this.level() instanceof ServerLevel local1_1_m8dad9dcef971d905) {
         List<Entity> local2_4_m8dad9dcef971d905 = this.level().getEntities(this, this.getBoundingBox(), EntitySelector.pushableBy(this));
         if (!local2_4_m8dad9dcef971d905.isEmpty()) {
            int local3_5_m8dad9dcef971d905 = local1_1_m8dad9dcef971d905.getGameRules().getInt(GameRules.RULE_MAX_ENTITY_CRAMMING);
            if (local3_5_m8dad9dcef971d905 > 0 && local2_4_m8dad9dcef971d905.size() > local3_5_m8dad9dcef971d905 - 1 && this.random.nextInt(4) == 0) {
               int local4_6_m8dad9dcef971d905 = 0;

               for (Entity local6_8_m8dad9dcef971d905 : local2_4_m8dad9dcef971d905) {
                  if (!local6_8_m8dad9dcef971d905.isPassenger()) {
                     local4_6_m8dad9dcef971d905++;
                  }
               }

               if (local4_6_m8dad9dcef971d905 > local3_5_m8dad9dcef971d905 - 1) {
                  this.hurtServer(local1_1_m8dad9dcef971d905, this.damageSources().cramming(), 6.0F);
               }
            }

            for (Entity local5_13_m8dad9dcef971d905 : local2_4_m8dad9dcef971d905) {
               this.doPush(local5_13_m8dad9dcef971d905);
            }
         }
      } else {
         this.level().getEntities(EntityTypeTest.forClass(Player.class), this.getBoundingBox(), EntitySelector.pushableBy(this)).forEach(this::doPush);
      }
   }

   public final Vec3 getVectorForRotation(float arg0_maa93ae561a725b65, float arg1_maa93ae561a725b65) {
      float local3_1_maa93ae561a725b65 = arg0_maa93ae561a725b65 * (float) (Math.PI / 180.0);
      float local4_2_maa93ae561a725b65 = -arg1_maa93ae561a725b65 * (float) (Math.PI / 180.0);
      float local5_3_maa93ae561a725b65 = Mth.cos(local4_2_maa93ae561a725b65);
      float local6_4_maa93ae561a725b65 = Mth.sin(local4_2_maa93ae561a725b65);
      float local7_5_maa93ae561a725b65 = Mth.cos(local3_1_maa93ae561a725b65);
      float local8_6_maa93ae561a725b65 = Mth.sin(local3_1_maa93ae561a725b65);
      return new Vec3(
         local6_4_maa93ae561a725b65 * local7_5_maa93ae561a725b65, -local8_6_maa93ae561a725b65, local5_3_maa93ae561a725b65 * local7_5_maa93ae561a725b65
      );
   }

   public boolean attackable() {
      return true;
   }

   protected void onEffectAdded(MobEffectInstance arg0_mcf2d8e6fbe207b4e, @Nullable Entity arg1_mcf2d8e6fbe207b4e) {
      this.effectsDirty = true;
      if (!this.level().isClientSide) {
         arg0_mcf2d8e6fbe207b4e.getEffect().value().addAttributeModifiers(this.getAttributes(), arg0_mcf2d8e6fbe207b4e.getAmplifier());
         this.sendEffectToPassengers(arg0_mcf2d8e6fbe207b4e);
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_md8b19444b79585ad) {
      double local2_1_md8b19444b79585ad = arg0_md8b19444b79585ad.getX();
      double local4_2_md8b19444b79585ad = arg0_md8b19444b79585ad.getY();
      double local6_3_md8b19444b79585ad = arg0_md8b19444b79585ad.getZ();
      float local8_4_md8b19444b79585ad = arg0_md8b19444b79585ad.getYRot();
      float local9_5_md8b19444b79585ad = arg0_md8b19444b79585ad.getXRot();
      this.syncPacketPositionCodec(local2_1_md8b19444b79585ad, local4_2_md8b19444b79585ad, local6_3_md8b19444b79585ad);
      this.yBodyRot = arg0_md8b19444b79585ad.getYHeadRot();
      this.yHeadRot = arg0_md8b19444b79585ad.getYHeadRot();
      this.yBodyRotO = this.yBodyRot;
      this.yHeadRotO = this.yHeadRot;
      this.setId(arg0_md8b19444b79585ad.getId());
      this.setUUID(arg0_md8b19444b79585ad.getUUID());
      this.absMoveTo(local2_1_md8b19444b79585ad, local4_2_md8b19444b79585ad, local6_3_md8b19444b79585ad, local8_4_md8b19444b79585ad, local9_5_md8b19444b79585ad);
      this.setDeltaMovement(arg0_md8b19444b79585ad.getXa(), arg0_md8b19444b79585ad.getYa(), arg0_md8b19444b79585ad.getZa());
   }

   protected void hurtArmor(DamageSource arg0_me71befd15d1e46fb, float arg1_me71befd15d1e46fb) {
   }

   public void setRecordPlayingNearby(BlockPos arg0_mcd4ab03da85f7160, boolean arg1_mcd4ab03da85f7160) {
   }

   public int getLastHurtMobTimestamp() {
      return this.lastHurtMobTimestamp;
   }

   public void stopUsingItem() {
      if (!this.level().isClientSide) {
         boolean local1_1_m400d0c5eac38816a = this.isUsingItem();
         this.setLivingEntityFlag(1, false);
         if (local1_1_m400d0c5eac38816a) {
            this.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
         }
      }

      this.useItem = ItemStack.EMPTY;
      this.useItemRemaining = 0;
   }

   @Nullable
   public AttributeInstance getAttribute(Holder<Attribute> arg0_mbbdd1960e7463c70) {
      return this.getAttributes().getInstance(arg0_mbbdd1960e7463c70);
   }

   private void swapHandItems() {
      ItemStack local1_1_me7e805bbd286992f = this.getItemBySlot(EquipmentSlot.OFFHAND);
      this.setItemSlot(EquipmentSlot.OFFHAND, this.getItemBySlot(EquipmentSlot.MAINHAND));
      this.setItemSlot(EquipmentSlot.MAINHAND, local1_1_me7e805bbd286992f);
   }

   private void travelRidden(Player arg0_m91b738c4ebd866fd, Vec3 arg1_m91b738c4ebd866fd) {
      Vec3 local3_1_m91b738c4ebd866fd = this.getRiddenInput(arg0_m91b738c4ebd866fd, arg1_m91b738c4ebd866fd);
      this.tickRidden(arg0_m91b738c4ebd866fd, local3_1_m91b738c4ebd866fd);
      if (this.isControlledByLocalInstance()) {
         this.setSpeed(this.getRiddenSpeed(arg0_m91b738c4ebd866fd));
         this.travel(local3_1_m91b738c4ebd866fd);
      } else {
         this.setDeltaMovement(Vec3.ZERO);
      }
   }

   @Override
   public void setSprinting(boolean arg0_m213806a4240fc862) {
      super.setSprinting(arg0_m213806a4240fc862);
      AttributeInstance local2_1_m213806a4240fc862 = this.getAttribute(Attributes.MOVEMENT_SPEED);
      local2_1_m213806a4240fc862.removeModifier(SPEED_MODIFIER_SPRINTING.id());
      if (arg0_m213806a4240fc862) {
         local2_1_m213806a4240fc862.addTransientModifier(SPEED_MODIFIER_SPRINTING);
      }
   }

   protected void checkAutoSpinAttack(AABB arg0_m2597294a0768caf1, AABB arg1_m2597294a0768caf1) {
      AABB local3_1_m2597294a0768caf1 = arg0_m2597294a0768caf1.minmax(arg1_m2597294a0768caf1);
      List<Entity> local4_2_m2597294a0768caf1 = this.level().getEntities(this, local3_1_m2597294a0768caf1);
      if (!local4_2_m2597294a0768caf1.isEmpty()) {
         for (Entity local6_4_m2597294a0768caf1 : local4_2_m2597294a0768caf1) {
            if (local6_4_m2597294a0768caf1 instanceof LivingEntity) {
               this.doAutoAttackOnTouch((LivingEntity)local6_4_m2597294a0768caf1);
               this.autoSpinAttackTicks = 0;
               this.setDeltaMovement(this.getDeltaMovement().scale(-0.2));
               break;
            }
         }
      } else if (this.horizontalCollision) {
         this.autoSpinAttackTicks = 0;
      }

      if (!this.level().isClientSide && this.autoSpinAttackTicks <= 0) {
         this.setLivingEntityFlag(4, false);
         this.autoSpinAttackDmg = 0.0F;
         this.autoSpinAttackItemStack = null;
      }
   }

   protected void blockedByShield(LivingEntity arg0_m99f1579551d4c01a) {
      arg0_m99f1579551d4c01a.knockback(0.5, arg0_m99f1579551d4c01a.getX() - this.getX(), arg0_m99f1579551d4c01a.getZ() - this.getZ());
   }

   public void heal(float arg0_m8ddae8bd854d6386) {
      float local2_1_m8ddae8bd854d6386 = this.getHealth();
      if (local2_1_m8ddae8bd854d6386 > 0.0F) {
         this.setHealth(local2_1_m8ddae8bd854d6386 + arg0_m8ddae8bd854d6386);
      }
   }

   @Override
   public SlotAccess getSlot(int arg0_m403d7eba15023cc4) {
      EquipmentSlot local2_1_m403d7eba15023cc4 = getEquipmentSlot(arg0_m403d7eba15023cc4);
      return local2_1_m403d7eba15023cc4 != null ? createEquipmentSlotAccess(this, local2_1_m403d7eba15023cc4) : super.getSlot(arg0_m403d7eba15023cc4);
   }

   protected float getJumpPower(float arg0_m16056f432a437efe) {
      return (float)this.getAttributeValue(Attributes.JUMP_STRENGTH) * arg0_m16056f432a437efe * this.getBlockJumpFactor() + this.getJumpBoostPower();
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m68665c4e83a90ca9, DamageSource arg1_m68665c4e83a90ca9, float arg2_m68665c4e83a90ca9) {
      if (this.isInvulnerableTo(arg0_m68665c4e83a90ca9, arg1_m68665c4e83a90ca9)) {
         return false;
      }

      if (this.isDeadOrDying()) {
         return false;
      }

      if (arg1_m68665c4e83a90ca9.is(DamageTypeTags.IS_FIRE) && this.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         return false;
      }

      if (this.isSleeping()) {
         this.stopSleeping();
      }

      this.noActionTime = 0;
      if (arg2_m68665c4e83a90ca9 < 0.0F) {
         arg2_m68665c4e83a90ca9 = 0.0F;
      }

      float local4_6_m68665c4e83a90ca9 = arg2_m68665c4e83a90ca9;
      boolean local5_7_m68665c4e83a90ca9 = false;
      float local6_8_m68665c4e83a90ca9 = 0.0F;
      if (arg2_m68665c4e83a90ca9 > 0.0F && this.isDamageSourceBlocked(arg1_m68665c4e83a90ca9)) {
         this.hurtCurrentlyUsedShield(arg2_m68665c4e83a90ca9);
         local6_8_m68665c4e83a90ca9 = arg2_m68665c4e83a90ca9;
         arg2_m68665c4e83a90ca9 = 0.0F;
         if (!arg1_m68665c4e83a90ca9.is(DamageTypeTags.IS_PROJECTILE)
            && arg1_m68665c4e83a90ca9.getDirectEntity() instanceof LivingEntity local7_9_m68665c4e83a90ca9) {
            this.blockUsingShield(local7_9_m68665c4e83a90ca9);
         }

         local5_7_m68665c4e83a90ca9 = true;
      }

      if (arg1_m68665c4e83a90ca9.is(DamageTypeTags.IS_FREEZING) && this.getType().is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
         arg2_m68665c4e83a90ca9 *= 5.0F;
      }

      if (arg1_m68665c4e83a90ca9.is(DamageTypeTags.DAMAGES_HELMET) && !this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
         this.hurtHelmet(arg1_m68665c4e83a90ca9, arg2_m68665c4e83a90ca9);
         arg2_m68665c4e83a90ca9 *= 0.75F;
      }

      this.walkAnimation.setSpeed(1.5F);
      if (Float.isNaN(arg2_m68665c4e83a90ca9) || Float.isInfinite(arg2_m68665c4e83a90ca9)) {
         arg2_m68665c4e83a90ca9 = Float.MAX_VALUE;
      }

      boolean local7_16_m68665c4e83a90ca9 = true;
      if (this.invulnerableTime > 10.0F && !arg1_m68665c4e83a90ca9.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
         if (arg2_m68665c4e83a90ca9 <= this.lastHurt) {
            return false;
         }

         this.actuallyHurt(arg0_m68665c4e83a90ca9, arg1_m68665c4e83a90ca9, arg2_m68665c4e83a90ca9 - this.lastHurt);
         this.lastHurt = arg2_m68665c4e83a90ca9;
         local7_16_m68665c4e83a90ca9 = false;
      } else {
         this.lastHurt = arg2_m68665c4e83a90ca9;
         this.invulnerableTime = 20;
         this.actuallyHurt(arg0_m68665c4e83a90ca9, arg1_m68665c4e83a90ca9, arg2_m68665c4e83a90ca9);
         this.hurtDuration = 10;
         this.hurtTime = this.hurtDuration;
      }

      this.resolveMobResponsibleForDamage(arg1_m68665c4e83a90ca9);
      this.resolvePlayerResponsibleForDamage(arg1_m68665c4e83a90ca9);
      if (local7_16_m68665c4e83a90ca9) {
         if (local5_7_m68665c4e83a90ca9) {
            arg0_m68665c4e83a90ca9.broadcastEntityEvent(this, (byte)29);
         } else {
            arg0_m68665c4e83a90ca9.broadcastDamageEvent(this, arg1_m68665c4e83a90ca9);
         }

         if (!arg1_m68665c4e83a90ca9.is(DamageTypeTags.NO_IMPACT) && (!local5_7_m68665c4e83a90ca9 || arg2_m68665c4e83a90ca9 > 0.0F)) {
            this.markHurt();
         }

         if (!arg1_m68665c4e83a90ca9.is(DamageTypeTags.NO_KNOCKBACK)) {
            double local8_24_m68665c4e83a90ca9 = 0.0;
            double local10_25_m68665c4e83a90ca9 = 0.0;
            if (arg1_m68665c4e83a90ca9.getDirectEntity() instanceof Projectile local12_26_m68665c4e83a90ca9) {
               DoubleDoubleImmutablePair local13_27_m68665c4e83a90ca9 = local12_26_m68665c4e83a90ca9.calculateHorizontalHurtKnockbackDirection(
                  this, arg1_m68665c4e83a90ca9
               );
               local8_24_m68665c4e83a90ca9 = -local13_27_m68665c4e83a90ca9.leftDouble();
               local10_25_m68665c4e83a90ca9 = -local13_27_m68665c4e83a90ca9.rightDouble();
            } else if (arg1_m68665c4e83a90ca9.getSourcePosition() != null) {
               local8_24_m68665c4e83a90ca9 = arg1_m68665c4e83a90ca9.getSourcePosition().x() - this.getX();
               local10_25_m68665c4e83a90ca9 = arg1_m68665c4e83a90ca9.getSourcePosition().z() - this.getZ();
            }

            this.knockback(0.4F, local8_24_m68665c4e83a90ca9, local10_25_m68665c4e83a90ca9);
            if (!local5_7_m68665c4e83a90ca9) {
               this.indicateDamage(local8_24_m68665c4e83a90ca9, local10_25_m68665c4e83a90ca9);
            }
         }
      }

      if (this.isDeadOrDying()) {
         if (!this.checkTotemDeathProtection(arg1_m68665c4e83a90ca9)) {
            if (local7_16_m68665c4e83a90ca9) {
               this.makeSound(this.getDeathSound());
            }

            this.die(arg1_m68665c4e83a90ca9);
         }
      } else if (local7_16_m68665c4e83a90ca9) {
         this.playHurtSound(arg1_m68665c4e83a90ca9);
      }

      boolean local8_38_m68665c4e83a90ca9 = !local5_7_m68665c4e83a90ca9 || arg2_m68665c4e83a90ca9 > 0.0F;
      if (local8_38_m68665c4e83a90ca9) {
         this.lastDamageSource = arg1_m68665c4e83a90ca9;
         this.lastDamageStamp = this.level().getGameTime();

         for (MobEffectInstance local10_40_m68665c4e83a90ca9 : this.getActiveEffects()) {
            local10_40_m68665c4e83a90ca9.onMobHurt(arg0_m68665c4e83a90ca9, this, arg1_m68665c4e83a90ca9, arg2_m68665c4e83a90ca9);
         }
      }

      if (this instanceof ServerPlayer local9_43_m68665c4e83a90ca9) {
         CriteriaTriggers.ENTITY_HURT_PLAYER
            .trigger(local9_43_m68665c4e83a90ca9, arg1_m68665c4e83a90ca9, local4_6_m68665c4e83a90ca9, arg2_m68665c4e83a90ca9, local5_7_m68665c4e83a90ca9);
         if (local6_8_m68665c4e83a90ca9 > 0.0F && local6_8_m68665c4e83a90ca9 < 3.4028235E37F) {
            local9_43_m68665c4e83a90ca9.awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round(local6_8_m68665c4e83a90ca9 * 10.0F));
         }
      }

      if (arg1_m68665c4e83a90ca9.getEntity() instanceof ServerPlayer local9_45_m68665c4e83a90ca9) {
         CriteriaTriggers.PLAYER_HURT_ENTITY
            .trigger(local9_45_m68665c4e83a90ca9, this, arg1_m68665c4e83a90ca9, local4_6_m68665c4e83a90ca9, arg2_m68665c4e83a90ca9, local5_7_m68665c4e83a90ca9);
      }

      return local8_38_m68665c4e83a90ca9;
   }

   public Iterable<ItemStack> getHandSlots() {
      return List.of();
   }

   public void setSpeed(float arg0_m2dfce6d40b07f2af) {
      this.speed = arg0_m2dfce6d40b07f2af;
   }

   public Collection<MobEffectInstance> getActiveEffects() {
      return this.activeEffects.values();
   }

   protected void updateFallFlying() {
      this.checkSlowFallDistance();
      if (!this.level().isClientSide) {
         if (!this.canGlide()) {
            this.setSharedFlag(7, false);
            return;
         }

         int local1_2_ma6d58d5e25971d95 = this.fallFlyTicks + 1;
         if (local1_2_ma6d58d5e25971d95 % 10 == 0) {
            int local2_3_ma6d58d5e25971d95 = local1_2_ma6d58d5e25971d95 / 10;
            if (local2_3_ma6d58d5e25971d95 % 2 == 0) {
               List<EquipmentSlot> local3_4_ma6d58d5e25971d95 = EquipmentSlot.VALUES
                  .stream()
                  .filter(arg0_mf16575fe775f6c0b -> canGlideUsing(this.getItemBySlot(arg0_mf16575fe775f6c0b), arg0_mf16575fe775f6c0b))
                  .toList();
               EquipmentSlot local4_5_ma6d58d5e25971d95 = Util.getRandom(local3_4_ma6d58d5e25971d95, this.random);
               this.getItemBySlot(local4_5_ma6d58d5e25971d95).hurtAndBreak(1, this, local4_5_ma6d58d5e25971d95);
            }

            this.gameEvent(GameEvent.ELYTRA_GLIDE);
         }
      }
   }

   private void updateSynchronizedMobEffectParticles() {
      List<ParticleOptions> local1_1_mf3970d3e231ef95d = this.activeEffects
         .values()
         .stream()
         .filter(MobEffectInstance::isVisible)
         .map(MobEffectInstance::getParticleOptions)
         .toList();
      this.entityData.set(DATA_EFFECT_PARTICLES, local1_1_mf3970d3e231ef95d);
      this.entityData.set(DATA_EFFECT_AMBIENCE_ID, areAllEffectsAmbient(this.activeEffects.values()));
   }

   private void updatingUsingItem() {
      if (this.isUsingItem()) {
         if (ItemStack.isSameItem(this.getItemInHand(this.getUsedItemHand()), this.useItem)) {
            this.useItem = this.getItemInHand(this.getUsedItemHand());
            this.updateUsingItem(this.useItem);
         } else {
            this.stopUsingItem();
         }
      }
   }

   @Override
   public float maxUpStep() {
      float local1_1_ma5d6ae198bd2f825 = (float)this.getAttributeValue(Attributes.STEP_HEIGHT);
      return this.getControllingPassenger() instanceof Player ? Math.max(local1_1_ma5d6ae198bd2f825, 1.0F) : local1_1_ma5d6ae198bd2f825;
   }

   public boolean shouldDiscardFriction() {
      return this.discardFriction;
   }

   @Nullable
   protected SoundEvent getHurtSound(DamageSource arg0_m91fedc88de1e99e1) {
      return SoundEvents.GENERIC_HURT;
   }

   public void sendEffectToPassengers(MobEffectInstance arg0_m5a8fe8be8bae7a0c) {
      for (Entity local3_2_m5a8fe8be8bae7a0c : this.getPassengers()) {
         if (local3_2_m5a8fe8be8bae7a0c instanceof ServerPlayer local4_3_m5a8fe8be8bae7a0c) {
            local4_3_m5a8fe8be8bae7a0c.connection.send(new ClientboundUpdateMobEffectPacket(this.getId(), arg0_m5a8fe8be8bae7a0c, false));
         }
      }
   }

   public void startUsingItem(InteractionHand arg0_m953204473e096fc8) {
      ItemStack local2_1_m953204473e096fc8 = this.getItemInHand(arg0_m953204473e096fc8);
      if (!local2_1_m953204473e096fc8.isEmpty() && !this.isUsingItem()) {
         this.useItem = local2_1_m953204473e096fc8;
         this.useItemRemaining = local2_1_m953204473e096fc8.getUseDuration(this);
         if (!this.level().isClientSide) {
            this.setLivingEntityFlag(1, true);
            this.setLivingEntityFlag(2, arg0_m953204473e096fc8 == InteractionHand.OFF_HAND);
            this.gameEvent(GameEvent.ITEM_INTERACT_START);
         }
      }
   }

   protected int increaseAirSupply(int arg0_m2bc03df84bc92e5f) {
      return Math.min(arg0_m2bc03df84bc92e5f + 4, this.getMaxAirSupply());
   }

   protected void tryAddFrost() {
      if (!this.getBlockStateOnLegacy().isAir()) {
         int local1_1_m8c6c1c4ef319e87f = this.getTicksFrozen();
         if (local1_1_m8c6c1c4ef319e87f > 0) {
            AttributeInstance local2_2_m8c6c1c4ef319e87f = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (local2_2_m8c6c1c4ef319e87f == null) {
               return;
            }

            float local3_4_m8c6c1c4ef319e87f = -0.05F * this.getPercentFrozen();
            local2_2_m8c6c1c4ef319e87f.addTransientModifier(
               new AttributeModifier(SPEED_MODIFIER_POWDER_SNOW_ID, local3_4_m8c6c1c4ef319e87f, AttributeModifier.Operation.ADD_VALUE)
            );
         }
      }
   }

   public void onEnterCombat() {
   }

   protected boolean doesEmitEquipEvent(EquipmentSlot arg0_m09e8015c32310e61) {
      return true;
   }

   private float getFrictionInfluencedSpeed(float arg0_mf2c2428c0be08101) {
      return this.onGround()
         ? this.getSpeed() * (0.21600002F / (arg0_mf2c2428c0be08101 * arg0_mf2c2428c0be08101 * arg0_mf2c2428c0be08101))
         : this.getFlyingSpeed();
   }

   public void setLastHurtByPlayer(@Nullable Player arg0_m32c5aa02288928bf) {
      this.lastHurtByPlayer = arg0_m32c5aa02288928bf;
      this.lastHurtByPlayerTime = this.tickCount;
   }

   public void forceAddEffect(MobEffectInstance arg0_mdbd11806e5dc212d, @Nullable Entity arg1_mdbd11806e5dc212d) {
      if (this.canBeAffected(arg0_mdbd11806e5dc212d)) {
         MobEffectInstance local3_1_mdbd11806e5dc212d = this.activeEffects.put(arg0_mdbd11806e5dc212d.getEffect(), arg0_mdbd11806e5dc212d);
         if (local3_1_mdbd11806e5dc212d == null) {
            this.onEffectAdded(arg0_mdbd11806e5dc212d, arg1_mdbd11806e5dc212d);
         } else {
            arg0_mdbd11806e5dc212d.copyBlendState(local3_1_mdbd11806e5dc212d);
            this.onEffectUpdated(arg0_mdbd11806e5dc212d, true, arg1_mdbd11806e5dc212d);
         }
      }
   }

   public boolean isDamageSourceBlocked(DamageSource arg0_mb107884142b24218) {
      Entity local2_1_mb107884142b24218 = arg0_mb107884142b24218.getDirectEntity();
      boolean local3_2_mb107884142b24218 = false;
      if (local2_1_mb107884142b24218 instanceof AbstractArrow local4_3_mb107884142b24218 && local4_3_mb107884142b24218.getPierceLevel() > 0) {
         local3_2_mb107884142b24218 = true;
      }

      ItemStack local4_5_mb107884142b24218 = this.getItemBlockingWith();
      if (!arg0_mb107884142b24218.is(DamageTypeTags.BYPASSES_SHIELD)
         && local4_5_mb107884142b24218 != null
         && local4_5_mb107884142b24218.getItem() instanceof ShieldItem
         && !local3_2_mb107884142b24218) {
         Vec3 local5_6_mb107884142b24218 = arg0_mb107884142b24218.getSourcePosition();
         if (local5_6_mb107884142b24218 != null) {
            Vec3 local6_7_mb107884142b24218 = this.calculateViewVector(0.0F, this.getYHeadRot());
            Vec3 local7_8_mb107884142b24218 = local5_6_mb107884142b24218.vectorTo(this.position());
            local7_8_mb107884142b24218 = new Vec3(local7_8_mb107884142b24218.x, 0.0, local7_8_mb107884142b24218.z).normalize();
            return local7_8_mb107884142b24218.dot(local6_7_mb107884142b24218) < 0.0;
         }
      }

      return false;
   }

   public float getAttackAnim(float arg0_mabd43d41290b0ff3) {
      float local2_1_mabd43d41290b0ff3 = this.attackAnim - this.oAttackAnim;
      if (local2_1_mabd43d41290b0ff3 < 0.0F) {
         local2_1_mabd43d41290b0ff3++;
      }

      return this.oAttackAnim + local2_1_mabd43d41290b0ff3 * arg0_mabd43d41290b0ff3;
   }

   protected boolean shouldDropLoot() {
      return !this.isBaby();
   }

   @Override
   public float getYHeadRot() {
      return this.yHeadRot;
   }

   protected void verifyEquippedItem(ItemStack arg0_me777192021f20b31) {
      arg0_me777192021f20b31.getItem().verifyComponentsAfterLoad(arg0_me777192021f20b31);
   }

   public void swing(InteractionHand arg0_m4b9c37219432884e) {
      this.swing(arg0_m4b9c37219432884e, false);
   }

   public final boolean canEquipWithDispenser(ItemStack arg0_meaa52817d41d451d) {
      if (this.isAlive() && !this.isSpectator()) {
         Equippable local2_1_meaa52817d41d451d = arg0_meaa52817d41d451d.get(DataComponents.EQUIPPABLE);
         if (local2_1_meaa52817d41d451d != null && local2_1_meaa52817d41d451d.dispensable()) {
            EquipmentSlot local3_2_meaa52817d41d451d = local2_1_meaa52817d41d451d.slot();
            return this.canUseSlot(local3_2_meaa52817d41d451d) && local2_1_meaa52817d41d451d.canBeEquippedBy(this.getType())
               ? this.getItemBySlot(local3_2_meaa52817d41d451d).isEmpty() && this.canDispenserEquipIntoSlot(local3_2_meaa52817d41d451d)
               : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   protected void tickDeath() {
      this.deathTime++;
      if (this.deathTime >= 20 && !this.level().isClientSide() && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(Entity.RemovalReason.KILLED);
      }
   }

   @Override
   public final EntityDimensions getDimensions(Pose arg0_m8cd0c6b0922c9def) {
      return arg0_m8cd0c6b0922c9def == Pose.SLEEPING ? SLEEPING_DIMENSIONS : this.getDefaultDimensions(arg0_m8cd0c6b0922c9def).scale(this.getScale());
   }

   private void setPosToBed(BlockPos arg0_m97caf234724ec5fc) {
      this.setPos(arg0_m97caf234724ec5fc.getX() + 0.5, arg0_m97caf234724ec5fc.getY() + 0.6875, arg0_m97caf234724ec5fc.getZ() + 0.5);
   }

   public int getArmorValue() {
      return Mth.floor(this.getAttributeValue(Attributes.ARMOR));
   }

   public boolean isSuppressingSlidingDownLadder() {
      return this.isShiftKeyDown();
   }

   @Override
   protected void onBelowWorld() {
      this.hurt(this.damageSources().fellOutOfWorld(), 4.0F);
   }

   @Override
   public void setYBodyRot(float arg0_ma0dddbdcf524c0e6) {
      this.yBodyRot = arg0_ma0dddbdcf524c0e6;
   }

   @Override
   public boolean isAlive() {
      return !this.isRemoved() && this.getHealth() > 0.0F;
   }

   protected void createWitherRose(@Nullable LivingEntity arg0_m17dcda52e17d7170) {
      if (this.level() instanceof ServerLevel local2_1_m17dcda52e17d7170) {
         boolean local3_2_m17dcda52e17d7170 = false;
         if (arg0_m17dcda52e17d7170 instanceof WitherBoss) {
            if (local2_1_m17dcda52e17d7170.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
               BlockPos local4_3_m17dcda52e17d7170 = this.blockPosition();
               BlockState local5_4_m17dcda52e17d7170 = Blocks.WITHER_ROSE.defaultBlockState();
               if (this.level().getBlockState(local4_3_m17dcda52e17d7170).isAir()
                  && local5_4_m17dcda52e17d7170.canSurvive(this.level(), local4_3_m17dcda52e17d7170)) {
                  this.level().setBlock(local4_3_m17dcda52e17d7170, local5_4_m17dcda52e17d7170, 3);
                  local3_2_m17dcda52e17d7170 = true;
               }
            }

            if (!local3_2_m17dcda52e17d7170) {
               ItemEntity local4_6_m17dcda52e17d7170 = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), new ItemStack(Items.WITHER_ROSE));
               this.level().addFreshEntity(local4_6_m17dcda52e17d7170);
            }
         }
      }
   }

   public boolean wasExperienceConsumed() {
      return this.skipDropExperience;
   }

   public static boolean areAllEffectsAmbient(Collection<MobEffectInstance> arg0_mf4e4f3708ccd4f24) {
      for (MobEffectInstance local2_2_mf4e4f3708ccd4f24 : arg0_mf4e4f3708ccd4f24) {
         if (local2_2_mf4e4f3708ccd4f24.isVisible() && !local2_2_mf4e4f3708ccd4f24.isAmbient()) {
            return false;
         }
      }

      return true;
   }

   protected void serverAiStep() {
   }

   public final float getMaxAbsorption() {
      return (float)this.getAttributeValue(Attributes.MAX_ABSORPTION);
   }

   protected void onAttributeUpdated(Holder<Attribute> arg0_me50e14e1b4600108) {
      if (arg0_me50e14e1b4600108.is(Attributes.MAX_HEALTH)) {
         float local2_1_me50e14e1b4600108 = this.getMaxHealth();
         if (this.getHealth() > local2_1_me50e14e1b4600108) {
            this.setHealth(local2_1_me50e14e1b4600108);
         }
      } else if (arg0_me50e14e1b4600108.is(Attributes.MAX_ABSORPTION)) {
         float local2_4_me50e14e1b4600108 = this.getMaxAbsorption();
         if (this.getAbsorptionAmount() > local2_4_me50e14e1b4600108) {
            this.setAbsorptionAmount(local2_4_me50e14e1b4600108);
         }
      }
   }

   public record Fallsounds(SoundEvent small, SoundEvent big) {
   }
}

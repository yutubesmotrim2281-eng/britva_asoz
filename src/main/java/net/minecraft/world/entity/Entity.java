package net.minecraft.world.entity;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.RotationMoveEvent;
import britva.client.BritvaClient;
import britva.client.event.impl.EntityRaytraceEvent;
import britva.client.event.impl.EntityTurnEvent;
import britva.client.event.impl.MovementRotationEvent;
import britva.client.event.impl.PlayerMoveEvent;
import britva.client.event.impl.StrafeEvent;
import britva.client.module.impl.render.SeeInvisible;
import britva.client.module.impl.render.Trails;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.floats.FloatArraySet;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import it.unimi.dsi.fastutil.floats.FloatSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import it.unimi.dsi.fastutil.objects.ReferenceArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Nameable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Team;
import org.slf4j.Logger;

public abstract class Entity implements EntityAccess, Nameable, ScoreHolder, SyncedDataHolder {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final String ID_TAG = "id";
   public static final String PASSENGERS_TAG = "Passengers";
   private static final AtomicInteger ENTITY_COUNTER = new AtomicInteger();
   public static final int CONTENTS_SLOT_INDEX = 0;
   public static final int BOARDING_COOLDOWN = 60;
   public static final int TOTAL_AIR_SUPPLY = 300;
   public static final int MAX_ENTITY_TAG_COUNT = 1024;
   public ArrayList<Trails.Point> points = new ArrayList<>();
   public static final float DELTA_AFFECTED_BY_BLOCKS_BELOW_0_2 = 0.2F;
   public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_0_5 = 0.500001;
   public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_1_0 = 0.999999;
   public static final int BASE_TICKS_REQUIRED_TO_FREEZE = 140;
   public static final int FREEZE_HURT_FREQUENCY = 40;
   public static final int BASE_SAFE_FALL_DISTANCE = 3;
   private static final AABB INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
   private static final double WATER_FLOW_SCALE = 0.014;
   private static final double LAVA_FAST_FLOW_SCALE = 0.007;
   private static final double LAVA_SLOW_FLOW_SCALE = 0.0023333333333333335;
   public static final String UUID_TAG = "UUID";
   private static double viewScale = 1.0;
   private final EntityType<?> type;
   private int id = ENTITY_COUNTER.incrementAndGet();
   public boolean blocksBuilding;
   private ImmutableList<Entity> passengers = ImmutableList.of();
   protected int boardingCooldown;
   @Nullable
   private Entity vehicle;
   private Level level;
   public double xo;
   private RotationMoveEvent motionUpdateRotationEvent;
   public double yo;
   public double zo;
   private Vec3 position;
   private BlockPos blockPosition;
   private ChunkPos chunkPosition;
   private Vec3 deltaMovement = Vec3.ZERO;
   private float yRot;
   private float xRot;
   public float yRotO;
   public float xRotO;
   private AABB bb = INITIAL_AABB;
   private boolean onGround;
   public boolean horizontalCollision;
   public boolean verticalCollision;
   public boolean verticalCollisionBelow;
   public boolean minorHorizontalCollision;
   public boolean hurtMarked;
   protected Vec3 stuckSpeedMultiplier = Vec3.ZERO;
   @Nullable
   private Entity.RemovalReason removalReason;
   public static final float DEFAULT_BB_WIDTH = 0.6F;
   public static final float DEFAULT_BB_HEIGHT = 1.8F;
   public float moveDist;
   public float flyDist;
   public float fallDistance;
   private float nextStep = 1.0F;
   public double xOld;
   public double yOld;
   public double zOld;
   public boolean noPhysics;
   private boolean wasOnFire;
   protected final RandomSource random = RandomSource.create();
   public int tickCount;
   private int remainingFireTicks = -this.getFireImmuneTicks();
   protected boolean wasTouchingWater;
   protected Object2DoubleMap<TagKey<Fluid>> fluidHeight = new Object2DoubleArrayMap<>(2);
   protected boolean wasEyeInWater;
   private final Set<TagKey<Fluid>> fluidOnEyes = new HashSet<>();
   public int invulnerableTime;
   protected boolean firstTick = true;
   protected final SynchedEntityData entityData;
   protected static final EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BYTE);
   protected static final int FLAG_ONFIRE = 0;
   private static final int FLAG_SHIFT_KEY_DOWN = 1;
   private static final int FLAG_SPRINTING = 3;
   private static final int FLAG_SWIMMING = 4;
   private static final int FLAG_INVISIBLE = 5;
   protected static final int FLAG_GLOWING = 6;
   protected static final int FLAG_FALL_FLYING = 7;
   private static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME = SynchedEntityData.defineId(
      Entity.class, EntityDataSerializers.OPTIONAL_COMPONENT
   );
   private static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_SILENT = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
   protected static final EntityDataAccessor<Pose> DATA_POSE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.POSE);
   private static final EntityDataAccessor<Integer> DATA_TICKS_FROZEN = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
   private EntityInLevelCallback levelCallback = EntityInLevelCallback.NULL;
   private final VecDeltaCodec packetPositionCodec = new VecDeltaCodec();
   public boolean hasImpulse;
   @Nullable
   public PortalProcessor portalProcess;
   private int portalCooldown;
   private boolean invulnerable;
   protected UUID uuid = Mth.createInsecureUUID(this.random);
   protected String stringUUID = this.uuid.toString();
   private boolean hasGlowingTag;
   private final Set<String> tags = Sets.newHashSet();
   private final double[] pistonDeltas = new double[]{0.0, 0.0, 0.0};
   private long pistonDeltasGameTime;
   private EntityDimensions dimensions;
   private float eyeHeight;
   public boolean isInPowderSnow;
   public boolean wasInPowderSnow;
   public Optional<BlockPos> mainSupportingBlockPos = Optional.empty();
   private boolean onGroundNoBlocks = false;
   private float crystalSoundIntensity;
   private int lastCrystalSoundPlayTick;
   private boolean hasVisualFire;
   @Nullable
   private BlockState inBlockState = null;
   private final List<Entity.Movement> movementThisTick = new ArrayList<>();
   private final Set<BlockState> blocksInside = new ReferenceArraySet<>();
   private final LongSet visitedBlocks = new LongOpenHashSet();

   public final void setGlowingTag(boolean arg0_m7fe556015470f5ac) {
      this.hasGlowingTag = arg0_m7fe556015470f5ac;
      this.setSharedFlag(6, this.isCurrentlyGlowing());
   }

   protected boolean couldAcceptPassenger() {
      return true;
   }

   public void setInvulnerable(boolean arg0_m2df139e265ea8d08) {
      this.invulnerable = arg0_m2df139e265ea8d08;
   }

   public boolean canUsePortal(boolean arg0_m41c06e9868b365de) {
      return (arg0_m41c06e9868b365de || !this.isPassenger()) && this.isAlive();
   }

   public void checkDespawn() {
   }

   public void push(double arg0_m05693bc55bbc833e, double arg1_m05693bc55bbc833e, double arg2_m05693bc55bbc833e) {
      this.setDeltaMovement(this.getDeltaMovement().add(arg0_m05693bc55bbc833e, arg1_m05693bc55bbc833e, arg2_m05693bc55bbc833e));
      this.hasImpulse = true;
   }

   public EntityType<?> getType() {
      return this.type;
   }

   public float getPickRadius() {
      return 0.0F;
   }

   @Nullable
   public Entity getControlledVehicle() {
      return this.vehicle != null && this.vehicle.getControllingPassenger() == this ? this.vehicle : null;
   }

   public int getMaxAirSupply() {
      return 300;
   }

   public float getVisualRotationYInDegrees() {
      return this.getYRot();
   }

   @Nullable
   public Entity teleport(TeleportTransition arg0_mb57e4aeadabc00ac) {
      if (this.level() instanceof ServerLevel local2_1_mb57e4aeadabc00ac && !this.isRemoved()) {
         ServerLevel local3_2_mb57e4aeadabc00ac = arg0_mb57e4aeadabc00ac.newLevel();
         boolean local4_5_mb57e4aeadabc00ac = local3_2_mb57e4aeadabc00ac.dimension() != local2_1_mb57e4aeadabc00ac.dimension();
         if (!arg0_mb57e4aeadabc00ac.asPassenger()) {
            this.stopRiding();
         }

         return local4_5_mb57e4aeadabc00ac
            ? this.teleportCrossDimension(local3_2_mb57e4aeadabc00ac, arg0_mb57e4aeadabc00ac)
            : this.teleportSameDimension(local2_1_mb57e4aeadabc00ac, arg0_mb57e4aeadabc00ac);
      } else {
         return null;
      }
   }

   public boolean fireImmune() {
      return this.getType().fireImmune();
   }

   public void setYBodyRot(float arg0_mfb90991d45f4b8b7) {
   }

   public void moveTo(Vec3 arg0_m3083e5e124962f6f) {
      this.moveTo(arg0_m3083e5e124962f6f.x, arg0_m3083e5e124962f6f.y, arg0_m3083e5e124962f6f.z);
   }

   protected boolean repositionEntityAfterLoad() {
      return true;
   }

   public boolean isSilent() {
      return this.entityData.get(DATA_SILENT);
   }

   public BlockPos getBlockPosBelowThatAffectsMyMovement() {
      return this.getOnPos(0.500001F);
   }

   public void setPose(Pose arg0_mbf48dbce8a4b8d41) {
      this.entityData.set(DATA_POSE, arg0_mbf48dbce8a4b8d41);
   }

   public final List<Entity> getPassengers() {
      return this.passengers;
   }

   protected void reapplyPosition() {
      this.setPos(this.position.x, this.position.y, this.position.z);
   }

   public void onAboveBubbleCol(boolean arg0_mb5d712a05e8baaf5) {
      Vec3 local2_1_mb5d712a05e8baaf5 = this.getDeltaMovement();
      double local3_2_mb5d712a05e8baaf5;
      if (arg0_mb5d712a05e8baaf5) {
         local3_2_mb5d712a05e8baaf5 = Math.max(-0.9, local2_1_mb5d712a05e8baaf5.y - 0.03);
      } else {
         local3_2_mb5d712a05e8baaf5 = Math.min(1.8, local2_1_mb5d712a05e8baaf5.y + 0.1);
      }

      this.setDeltaMovement(local2_1_mb5d712a05e8baaf5.x, local3_2_mb5d712a05e8baaf5, local2_1_mb5d712a05e8baaf5.z);
   }

   public boolean hasPose(Pose arg0_mfd3b8fc4227d200b) {
      return this.getPose() == arg0_mfd3b8fc4227d200b;
   }

   public boolean canBeRaytracing() {
      EntityRaytraceEvent local1_1_m9a167d442fe80204 = new EntityRaytraceEvent(this);
      BritvaClient.getInstance().getEventBus().post(local1_1_m9a167d442fe80204);
      return !local1_1_m9a167d442fe80204.isCancelled();
   }

   public void setTicksFrozen(int arg0_mb9984ba40b2dba07) {
      this.entityData.set(DATA_TICKS_FROZEN, arg0_mb9984ba40b2dba07);
   }

   @Nullable
   public ItemEntity spawnAtLocation(ServerLevel arg0_mc4ac9145e28c0bfa, ItemStack arg1_mc4ac9145e28c0bfa) {
      return this.spawnAtLocation(arg0_mc4ac9145e28c0bfa, arg1_mc4ac9145e28c0bfa, 0.0F);
   }

   public final Vec3 getUpVector(float arg0_mab3278c9ab82196b) {
      return this.calculateUpVector(this.getViewXRot(arg0_mab3278c9ab82196b), this.getViewYRot(arg0_mab3278c9ab82196b));
   }

   public boolean shouldBlockExplode(
      Explosion arg0_m788aaaf3792fd913,
      BlockGetter arg1_m788aaaf3792fd913,
      BlockPos arg2_m788aaaf3792fd913,
      BlockState arg3_m788aaaf3792fd913,
      float arg4_m788aaaf3792fd913
   ) {
      return true;
   }

   public void setOldRot() {
      this.setOldRot(this.getYRot(), this.getXRot());
   }

   public void setAsInsidePortal(Portal arg0_mf13dec684d62f79e, BlockPos arg1_mf13dec684d62f79e) {
      if (this.isOnPortalCooldown()) {
         this.setPortalCooldown();
      } else if (this.portalProcess == null || !this.portalProcess.isSamePortal(arg0_mf13dec684d62f79e)) {
         this.portalProcess = new PortalProcessor(arg0_mf13dec684d62f79e, arg1_mf13dec684d62f79e.immutable());
      } else if (!this.portalProcess.isInsidePortalThisTick()) {
         this.portalProcess.updateEntryPosition(arg1_mf13dec684d62f79e.immutable());
         this.portalProcess.setAsInsidePortalThisTick(true);
      }
   }

   protected boolean isFlapping() {
      return false;
   }

   public Vec3 getForward() {
      return Vec3.directionFromRotation(this.getRotationVector());
   }

   public HitResult pick(double arg0_mfa331bad66c97213, float arg1_mfa331bad66c97213, boolean arg2_mfa331bad66c97213) {
      Vec3 local5_1_mfa331bad66c97213 = this.getEyePosition(arg1_mfa331bad66c97213);
      Vec3 local6_2_mfa331bad66c97213 = this.getViewVector(arg1_mfa331bad66c97213);
      Vec3 local7_3_mfa331bad66c97213 = local5_1_mfa331bad66c97213.add(
         local6_2_mfa331bad66c97213.x * arg0_mfa331bad66c97213,
         local6_2_mfa331bad66c97213.y * arg0_mfa331bad66c97213,
         local6_2_mfa331bad66c97213.z * arg0_mfa331bad66c97213
      );
      return this.level()
         .clip(
            new ClipContext(
               local5_1_mfa331bad66c97213,
               local7_3_mfa331bad66c97213,
               ClipContext.Block.OUTLINE,
               arg2_mfa331bad66c97213 ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE,
               this
            )
         );
   }

   public boolean isVisuallySwimming() {
      return this.hasPose(Pose.SWIMMING);
   }

   protected abstract void readAdditionalSaveData(CompoundTag var1);

   public void baseTick() {
      ProfilerFiller local1_1_mb1d17a96fa628b2b = Profiler.get();
      local1_1_mb1d17a96fa628b2b.push("entityBaseTick");
      this.inBlockState = null;
      if (this.isPassenger() && this.getVehicle().isRemoved()) {
         this.stopRiding();
      }

      if (this.boardingCooldown > 0) {
         this.boardingCooldown--;
      }

      this.handlePortal();
      if (this.canSpawnSprintParticle()) {
         this.spawnSprintParticle();
      }

      this.wasInPowderSnow = this.isInPowderSnow;
      this.isInPowderSnow = false;
      this.updateInWaterStateAndDoFluidPushing();
      this.updateFluidOnEyes();
      this.updateSwimming();
      if (this.level() instanceof ServerLevel local2_5_mb1d17a96fa628b2b) {
         if (this.remainingFireTicks > 0) {
            if (this.fireImmune()) {
               this.setRemainingFireTicks(this.remainingFireTicks - 4);
               if (this.remainingFireTicks < 0) {
                  this.clearFire();
               }
            } else {
               if (this.remainingFireTicks % 20 == 0 && !this.isInLava()) {
                  this.hurtServer(local2_5_mb1d17a96fa628b2b, this.damageSources().onFire(), 1.0F);
               }

               this.setRemainingFireTicks(this.remainingFireTicks - 1);
            }

            if (this.getTicksFrozen() > 0) {
               this.setTicksFrozen(0);
               this.level().levelEvent(null, 1009, this.blockPosition, 1);
            }
         }
      } else {
         this.clearFire();
      }

      if (this.isInLava()) {
         this.lavaHurt();
         this.fallDistance *= 0.5F;
      }

      this.checkBelowWorld();
      if (!this.level().isClientSide) {
         this.setSharedFlagOnFire(this.remainingFireTicks > 0);
      }

      this.firstTick = false;
      if (this.level() instanceof ServerLevel local2_15_mb1d17a96fa628b2b && this instanceof Leashable) {
         Leashable.tickLeash(local2_15_mb1d17a96fa628b2b, (Entity & Leashable)this);
      }

      local1_1_mb1d17a96fa628b2b.pop();
   }

   public void thunderHit(ServerLevel arg0_mca4b00d7f5f82ace, LightningBolt arg1_mca4b00d7f5f82ace) {
      this.setRemainingFireTicks(this.remainingFireTicks + 1);
      if (this.remainingFireTicks == 0) {
         this.igniteForSeconds(8.0F);
      }

      this.hurtServer(arg0_mca4b00d7f5f82ace, this.damageSources().lightningBolt(), 5.0F);
   }

   protected Component getTypeName() {
      return this.type.getDescription();
   }

   public PushReaction getPistonPushReaction() {
      return PushReaction.NORMAL;
   }

   protected Vec3 limitPistonMovement(Vec3 arg0_m72b763777790aeb3) {
      if (arg0_m72b763777790aeb3.lengthSqr() <= 1.0E-7) {
         return arg0_m72b763777790aeb3;
      }

      long local2_2_m72b763777790aeb3 = this.level().getGameTime();
      if (local2_2_m72b763777790aeb3 != this.pistonDeltasGameTime) {
         Arrays.fill(this.pistonDeltas, 0.0);
         this.pistonDeltasGameTime = local2_2_m72b763777790aeb3;
      }

      if (arg0_m72b763777790aeb3.x != 0.0) {
         double local4_4_m72b763777790aeb3 = this.applyPistonMovementRestriction(Direction.Axis.X, arg0_m72b763777790aeb3.x);
         return Math.abs(local4_4_m72b763777790aeb3) <= 1.0E-5F ? Vec3.ZERO : new Vec3(local4_4_m72b763777790aeb3, 0.0, 0.0);
      } else if (arg0_m72b763777790aeb3.y != 0.0) {
         double local4_8_m72b763777790aeb3 = this.applyPistonMovementRestriction(Direction.Axis.Y, arg0_m72b763777790aeb3.y);
         return Math.abs(local4_8_m72b763777790aeb3) <= 1.0E-5F ? Vec3.ZERO : new Vec3(0.0, local4_8_m72b763777790aeb3, 0.0);
      } else if (arg0_m72b763777790aeb3.z != 0.0) {
         double local4_12_m72b763777790aeb3 = this.applyPistonMovementRestriction(Direction.Axis.Z, arg0_m72b763777790aeb3.z);
         return Math.abs(local4_12_m72b763777790aeb3) <= 1.0E-5F ? Vec3.ZERO : new Vec3(0.0, 0.0, local4_12_m72b763777790aeb3);
      } else {
         return Vec3.ZERO;
      }
   }

   public final void igniteForSeconds(float arg0_m5da51b5e0ad0a578) {
      this.igniteForTicks(Mth.floor(arg0_m5da51b5e0ad0a578 * 20.0F));
   }

   protected Vec3 getPassengerAttachmentPoint(Entity arg0_m974b81808c37929f, EntityDimensions arg1_m974b81808c37929f, float arg2_m974b81808c37929f) {
      return getDefaultPassengerAttachmentPoint(this, arg0_m974b81808c37929f, arg1_m974b81808c37929f.attachments());
   }

   public void ejectPassengers() {
      for (int local1_1_m21ffc1ed0cedec9e = this.passengers.size() - 1; local1_1_m21ffc1ed0cedec9e >= 0; local1_1_m21ffc1ed0cedec9e--) {
         this.passengers.get(local1_1_m21ffc1ed0cedec9e).stopRiding();
      }
   }

   public float lerpTargetXRot() {
      return this.getXRot();
   }

   public boolean isEyeInFluid(TagKey<Fluid> arg0_mae26ce88009be1a5) {
      return this.fluidOnEyes.contains(arg0_mae26ce88009be1a5);
   }

   protected void playCombinationStepSounds(BlockState arg0_m58a67ee5d068733a, BlockState arg1_m58a67ee5d068733a) {
      SoundType local3_1_m58a67ee5d068733a = arg0_m58a67ee5d068733a.getSoundType();
      this.playSound(local3_1_m58a67ee5d068733a.getStepSound(), local3_1_m58a67ee5d068733a.getVolume() * 0.15F, local3_1_m58a67ee5d068733a.getPitch());
      this.playMuffledStepSound(arg1_m58a67ee5d068733a);
   }

   public void stopRiding() {
      this.removeVehicle();
   }

   public boolean hasPassenger(Entity arg0_m99d0e928130df023) {
      return this.passengers.contains(arg0_m99d0e928130df023);
   }

   public final Vec3 oldPosition() {
      return new Vec3(this.xOld, this.yOld, this.zOld);
   }

   public void moveTo(Vec3 arg0_me5c8bf34731f83e7, float arg1_me5c8bf34731f83e7, float arg2_me5c8bf34731f83e7) {
      this.moveTo(arg0_me5c8bf34731f83e7.x, arg0_me5c8bf34731f83e7.y, arg0_me5c8bf34731f83e7.z, arg1_me5c8bf34731f83e7, arg2_me5c8bf34731f83e7);
   }

   public RandomSource getRandom() {
      return this.random;
   }

   public void setNoGravity(boolean arg0_m320ae956c08c217b) {
      this.entityData.set(DATA_NO_GRAVITY, arg0_m320ae956c08c217b);
   }

   public void tick() {
      this.baseTick();
   }

   private double applyPistonMovementRestriction(Direction.Axis arg0_m377222150a55b96b, double arg1_m377222150a55b96b) {
      int local4_1_m377222150a55b96b = arg0_m377222150a55b96b.ordinal();
      double local5_2_m377222150a55b96b = Mth.clamp(arg1_m377222150a55b96b + this.pistonDeltas[local4_1_m377222150a55b96b], -0.51, 0.51);
      arg1_m377222150a55b96b = local5_2_m377222150a55b96b - this.pistonDeltas[local4_1_m377222150a55b96b];
      this.pistonDeltas[local4_1_m377222150a55b96b] = local5_2_m377222150a55b96b;
      return arg1_m377222150a55b96b;
   }

   public boolean isDescending() {
      return this.isShiftKeyDown();
   }

   private static List<VoxelShape> collectColliders(
      @Nullable Entity arg0_mba94a80d2ff6d38e, Level arg1_mba94a80d2ff6d38e, List<VoxelShape> arg2_mba94a80d2ff6d38e, AABB arg3_mba94a80d2ff6d38e
   ) {
      Builder<VoxelShape> local4_1_mba94a80d2ff6d38e = ImmutableList.builderWithExpectedSize(arg2_mba94a80d2ff6d38e.size() + 1);
      if (!arg2_mba94a80d2ff6d38e.isEmpty()) {
         local4_1_mba94a80d2ff6d38e.addAll(arg2_mba94a80d2ff6d38e);
      }

      WorldBorder local5_3_mba94a80d2ff6d38e = arg1_mba94a80d2ff6d38e.getWorldBorder();
      boolean local6_6_mba94a80d2ff6d38e = arg0_mba94a80d2ff6d38e != null
         && local5_3_mba94a80d2ff6d38e.isInsideCloseToBorder(arg0_mba94a80d2ff6d38e, arg3_mba94a80d2ff6d38e);
      if (local6_6_mba94a80d2ff6d38e) {
         local4_1_mba94a80d2ff6d38e.add(local5_3_mba94a80d2ff6d38e.getCollisionShape());
      }

      local4_1_mba94a80d2ff6d38e.addAll(arg1_mba94a80d2ff6d38e.getBlockCollisions(arg0_mba94a80d2ff6d38e, arg3_mba94a80d2ff6d38e));
      return local4_1_mba94a80d2ff6d38e.build();
   }

   protected SoundEvent getSwimSound() {
      return SoundEvents.GENERIC_SWIM;
   }

   public boolean hasPassenger(Predicate<Entity> arg0_m1fce1fcc8cbce2d1) {
      for (Entity local3_2_m1fce1fcc8cbce2d1 : this.passengers) {
         if (arg0_m1fce1fcc8cbce2d1.test(local3_2_m1fce1fcc8cbce2d1)) {
            return true;
         }
      }

      return false;
   }

   public boolean isSpectator() {
      return false;
   }

   public int getDimensionChangingDelay() {
      Entity local1_1_m1497fef42335f2a3 = this.getFirstPassenger();
      return local1_1_m1497fef42335f2a3 instanceof ServerPlayer ? local1_1_m1497fef42335f2a3.getDimensionChangingDelay() : 300;
   }

   public double getDistanceEyePos(LivingEntity arg0_m94ed8c3c2276a1f6) {
      double local2_1_m94ed8c3c2276a1f6 = arg0_m94ed8c3c2276a1f6.getBbWidth() / 2.0F;
      double local4_2_m94ed8c3c2276a1f6 = Mth.clamp(this.getX() - arg0_m94ed8c3c2276a1f6.getX(), -local2_1_m94ed8c3c2276a1f6, local2_1_m94ed8c3c2276a1f6);
      double local6_3_m94ed8c3c2276a1f6 = Mth.clamp(
         this.getY() + this.getEyeHeight() - arg0_m94ed8c3c2276a1f6.getY(), 0.0, arg0_m94ed8c3c2276a1f6.getBbHeight()
      );
      double local8_4_m94ed8c3c2276a1f6 = Mth.clamp(this.getZ() - arg0_m94ed8c3c2276a1f6.getZ(), -local2_1_m94ed8c3c2276a1f6, local2_1_m94ed8c3c2276a1f6);
      return this.getEyePosition(1.0F)
         .distanceTo(arg0_m94ed8c3c2276a1f6.position().add(local4_2_m94ed8c3c2276a1f6, local6_3_m94ed8c3c2276a1f6, local8_4_m94ed8c3c2276a1f6));
   }

   protected void addPassenger(Entity arg0_m2fe4106ebcaae190) {
      if (arg0_m2fe4106ebcaae190.getVehicle() != this) {
         throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
      }

      if (this.passengers.isEmpty()) {
         this.passengers = ImmutableList.of(arg0_m2fe4106ebcaae190);
      } else {
         List<Entity> local2_3_m2fe4106ebcaae190 = Lists.newArrayList(this.passengers);
         if (!this.level().isClientSide && arg0_m2fe4106ebcaae190 instanceof Player && !(this.getFirstPassenger() instanceof Player)) {
            local2_3_m2fe4106ebcaae190.add(0, arg0_m2fe4106ebcaae190);
         } else {
            local2_3_m2fe4106ebcaae190.add(arg0_m2fe4106ebcaae190);
         }

         this.passengers = ImmutableList.copyOf(local2_3_m2fe4106ebcaae190);
      }

      this.gameEvent(GameEvent.ENTITY_MOUNT, arg0_m2fe4106ebcaae190);
   }

   public boolean isVisuallyCrawling() {
      return this.isVisuallySwimming() && !this.isInWater();
   }

   public Direction getNearestViewDirection() {
      return Direction.getApproximateNearest(this.getViewVector(1.0F));
   }

   public void lerpHeadTo(float arg0_m49e4ebca52d2fd45, int arg1_m49e4ebca52d2fd45) {
      this.setYHeadRot(arg0_m49e4ebca52d2fd45);
   }

   @Nullable
   public ItemEntity spawnAtLocation(ServerLevel arg0_mc0169ed573d5f216, ItemStack arg1_mc0169ed573d5f216, float arg2_mc0169ed573d5f216) {
      if (arg1_mc0169ed573d5f216.isEmpty()) {
         return null;
      }

      ItemEntity local4_2_mc0169ed573d5f216 = new ItemEntity(
         arg0_mc0169ed573d5f216, this.getX(), this.getY() + arg2_mc0169ed573d5f216, this.getZ(), arg1_mc0169ed573d5f216
      );
      local4_2_mc0169ed573d5f216.setDefaultPickUpDelay();
      arg0_mc0169ed573d5f216.addFreshEntity(local4_2_mc0169ed573d5f216);
      return local4_2_mc0169ed573d5f216;
   }

   public double getFluidJumpThreshold() {
      return this.getEyeHeight() < 0.4 ? 0.0 : 0.4;
   }

   public void onExplosionHit(@Nullable Entity arg0_m0f05abe4cfa64c02) {
   }

   public SynchedEntityData getEntityData() {
      return this.entityData;
   }

   public void moveRelative(float arg0_m22584d1273f2862c, Vec3 arg1_m22584d1273f2862c) {
      if (this instanceof LocalPlayer) {
         IBaritone local3_1_m22584d1273f2862c = BaritoneAPI.getProvider().getBaritoneForPlayer((LocalPlayer)this);
         if (local3_1_m22584d1273f2862c != null) {
            this.motionUpdateRotationEvent = new RotationMoveEvent(RotationMoveEvent.Type.MOTION_UPDATE, this.yRot, this.xRot);
            local3_1_m22584d1273f2862c.getGameEventHandler().onPlayerRotationMove(this.motionUpdateRotationEvent);
            this.yRot = this.motionUpdateRotationEvent.getYaw();
            this.xRot = this.motionUpdateRotationEvent.getPitch();
         }
      }

      try {
         float local3_3_m22584d1273f2862c = this.yRot;
         StrafeEvent local4_4_m22584d1273f2862c = new StrafeEvent(arg0_m22584d1273f2862c, arg1_m22584d1273f2862c, this.yRot);
         if (this instanceof LocalPlayer) {
            BritvaClient.getInstance().getEventBus().post(local4_4_m22584d1273f2862c);
            if (local4_4_m22584d1273f2862c.isCancelled()) {
               return;
            }
         }

         if (this instanceof LocalPlayer) {
            MovementRotationEvent local5_8_m22584d1273f2862c = new MovementRotationEvent(local3_3_m22584d1273f2862c, this.xRot);
            local3_3_m22584d1273f2862c = local5_8_m22584d1273f2862c.getYaw();
         }

         Vec3 local5_10_m22584d1273f2862c = getInputVector(arg1_m22584d1273f2862c, arg0_m22584d1273f2862c, local3_3_m22584d1273f2862c);
         this.setDeltaMovement(this.getDeltaMovement().add(local5_10_m22584d1273f2862c));
      } finally {
         if (this.motionUpdateRotationEvent != null) {
            this.yRot = this.motionUpdateRotationEvent.getOriginal().getYaw();
            this.xRot = this.motionUpdateRotationEvent.getOriginal().getPitch();
            this.motionUpdateRotationEvent = null;
         }
      }
   }

   private void checkInsideBlocks(List<Entity.Movement> arg0_mb5cb149f49b2bbeb, Set<BlockState> arg1_mb5cb149f49b2bbeb) {
      if (this.isAffectedByBlocks()) {
         LongSet local3_1_mb5cb149f49b2bbeb = this.visitedBlocks;

         for (Entity.Movement local5_3_mb5cb149f49b2bbeb : arg0_mb5cb149f49b2bbeb) {
            Vec3 local6_4_mb5cb149f49b2bbeb = local5_3_mb5cb149f49b2bbeb.from();
            Vec3 local7_5_mb5cb149f49b2bbeb = local5_3_mb5cb149f49b2bbeb.to();
            AABB local8_6_mb5cb149f49b2bbeb = this.makeBoundingBox(local7_5_mb5cb149f49b2bbeb).deflate(1.0E-5F);

            for (BlockPos local10_8_mb5cb149f49b2bbeb : BlockGetter.boxTraverseBlocks(
               local6_4_mb5cb149f49b2bbeb, local7_5_mb5cb149f49b2bbeb, local8_6_mb5cb149f49b2bbeb
            )) {
               if (!this.isAlive()) {
                  return;
               }

               BlockState local11_10_mb5cb149f49b2bbeb = this.level().getBlockState(local10_8_mb5cb149f49b2bbeb);
               if (!local11_10_mb5cb149f49b2bbeb.isAir() && local3_1_mb5cb149f49b2bbeb.add(local10_8_mb5cb149f49b2bbeb.asLong())) {
                  try {
                     VoxelShape local12_12_mb5cb149f49b2bbeb = local11_10_mb5cb149f49b2bbeb.getEntityInsideCollisionShape(
                        this.level(), local10_8_mb5cb149f49b2bbeb
                     );
                     if (local12_12_mb5cb149f49b2bbeb != Shapes.block()
                        && !this.collidedWithShapeMovingFrom(
                           local6_4_mb5cb149f49b2bbeb, local7_5_mb5cb149f49b2bbeb, local10_8_mb5cb149f49b2bbeb, local12_12_mb5cb149f49b2bbeb
                        )) {
                        continue;
                     }

                     local11_10_mb5cb149f49b2bbeb.entityInside(this.level(), local10_8_mb5cb149f49b2bbeb, this);
                     this.onInsideBlock(local11_10_mb5cb149f49b2bbeb);
                  } catch (Throwable local12_17_mb5cb149f49b2bbeb) {
                     CrashReport local13_18_mb5cb149f49b2bbeb = CrashReport.forThrowable(local12_17_mb5cb149f49b2bbeb, "Colliding entity with block");
                     CrashReportCategory local14_19_mb5cb149f49b2bbeb = local13_18_mb5cb149f49b2bbeb.addCategory("Block being collided with");
                     CrashReportCategory.populateBlockDetails(
                        local14_19_mb5cb149f49b2bbeb, this.level(), local10_8_mb5cb149f49b2bbeb, local11_10_mb5cb149f49b2bbeb
                     );
                     CrashReportCategory local15_20_mb5cb149f49b2bbeb = local13_18_mb5cb149f49b2bbeb.addCategory("Entity being checked for collision");
                     this.fillCrashReportCategory(local15_20_mb5cb149f49b2bbeb);
                     throw new ReportedException(local13_18_mb5cb149f49b2bbeb);
                  }

                  arg1_mb5cb149f49b2bbeb.add(local11_10_mb5cb149f49b2bbeb);
               }
            }
         }

         local3_1_mb5cb149f49b2bbeb.clear();
      }
   }

   public void lerpTo(
      double arg0_ma16edd7dbe385c6e,
      double arg1_ma16edd7dbe385c6e,
      double arg2_ma16edd7dbe385c6e,
      float arg3_ma16edd7dbe385c6e,
      float arg4_ma16edd7dbe385c6e,
      int arg5_ma16edd7dbe385c6e
   ) {
      this.setPos(arg0_ma16edd7dbe385c6e, arg1_ma16edd7dbe385c6e, arg2_ma16edd7dbe385c6e);
      this.setRot(arg3_ma16edd7dbe385c6e, arg4_ma16edd7dbe385c6e);
   }

   @Override
   public BlockPos blockPosition() {
      return this.blockPosition;
   }

   protected void unsetRemoved() {
      this.removalReason = null;
   }

   public Vec3 getLeashOffset(float arg0_m44d1bbac11868e36) {
      return this.getLeashOffset();
   }

   public boolean isInWaterOrBubble() {
      return this.isInWater() || this.isInBubbleColumn();
   }

   public void absRotateTo(float arg0_m9776a67254e2ef84, float arg1_m9776a67254e2ef84) {
      this.setYRot(arg0_m9776a67254e2ef84 % 360.0F);
      this.setXRot(Mth.clamp(arg1_m9776a67254e2ef84, -90.0F, 90.0F) % 360.0F);
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   public void dismountTo(double arg0_m1849221f1b34a7f7, double arg1_m1849221f1b34a7f7, double arg2_m1849221f1b34a7f7) {
      this.teleportTo(arg0_m1849221f1b34a7f7, arg1_m1849221f1b34a7f7, arg2_m1849221f1b34a7f7);
   }

   protected void checkFallDamage(
      double arg0_m05ec5352eacd6e2e, boolean arg1_m05ec5352eacd6e2e, BlockState arg2_m05ec5352eacd6e2e, BlockPos arg3_m05ec5352eacd6e2e
   ) {
      if (arg1_m05ec5352eacd6e2e) {
         if (this.fallDistance > 0.0F) {
            arg2_m05ec5352eacd6e2e.getBlock().fallOn(this.level(), arg2_m05ec5352eacd6e2e, arg3_m05ec5352eacd6e2e, this, this.fallDistance);
            this.level()
               .gameEvent(
                  GameEvent.HIT_GROUND,
                  this.position,
                  GameEvent.Context.of(
                     this,
                     this.mainSupportingBlockPos
                        .<BlockState>map(arg0_m217feae3018ecf03 -> this.level().getBlockState(arg0_m217feae3018ecf03))
                        .orElse(arg2_m05ec5352eacd6e2e)
                  )
               );
         }

         this.resetFallDistance();
      } else if (arg0_m05ec5352eacd6e2e < 0.0) {
         this.fallDistance -= (float)arg0_m05ec5352eacd6e2e;
      }
   }

   public boolean isInvisible() {
      return this.getSharedFlag(5);
   }

   public final EntityAttachments getAttachments() {
      return this.dimensions.attachments();
   }

   public boolean canCollideWith(Entity arg0_m58d2df6cae69ca4a) {
      return arg0_m58d2df6cae69ca4a.canBeCollidedWith() && !this.isPassengerOfSameVehicle(arg0_m58d2df6cae69ca4a);
   }

   public void applyEffectsFromBlocks() {
      this.applyEffectsFromBlocks(this.oldPosition(), this.position);
   }

   public float mirror(Mirror arg0_md3fccd3dda7febc7) {
      float local2_1_md3fccd3dda7febc7 = Mth.wrapDegrees(this.getYRot());
      switch (arg0_md3fccd3dda7febc7) {
         case FRONT_BACK:
            return -local2_1_md3fccd3dda7febc7;
         case LEFT_RIGHT:
            return 180.0F - local2_1_md3fccd3dda7febc7;
         default:
            return local2_1_md3fccd3dda7febc7;
      }
   }

   public CompoundTag saveWithoutId(CompoundTag arg0_m0b556cab756fa4df) {
      try {
         if (this.vehicle != null) {
            arg0_m0b556cab756fa4df.put("Pos", this.newDoubleList(this.vehicle.getX(), this.getY(), this.vehicle.getZ()));
         } else {
            arg0_m0b556cab756fa4df.put("Pos", this.newDoubleList(this.getX(), this.getY(), this.getZ()));
         }

         Vec3 local2_3_m0b556cab756fa4df = this.getDeltaMovement();
         arg0_m0b556cab756fa4df.put("Motion", this.newDoubleList(local2_3_m0b556cab756fa4df.x, local2_3_m0b556cab756fa4df.y, local2_3_m0b556cab756fa4df.z));
         arg0_m0b556cab756fa4df.put("Rotation", this.newFloatList(this.getYRot(), this.getXRot()));
         arg0_m0b556cab756fa4df.putFloat("FallDistance", this.fallDistance);
         arg0_m0b556cab756fa4df.putShort("Fire", (short)this.remainingFireTicks);
         arg0_m0b556cab756fa4df.putShort("Air", (short)this.getAirSupply());
         arg0_m0b556cab756fa4df.putBoolean("OnGround", this.onGround());
         arg0_m0b556cab756fa4df.putBoolean("Invulnerable", this.invulnerable);
         arg0_m0b556cab756fa4df.putInt("PortalCooldown", this.portalCooldown);
         arg0_m0b556cab756fa4df.putUUID("UUID", this.getUUID());
         Component local3_4_m0b556cab756fa4df = this.getCustomName();
         if (local3_4_m0b556cab756fa4df != null) {
            arg0_m0b556cab756fa4df.putString("CustomName", Component.Serializer.toJson(local3_4_m0b556cab756fa4df, this.registryAccess()));
         }

         if (this.isCustomNameVisible()) {
            arg0_m0b556cab756fa4df.putBoolean("CustomNameVisible", this.isCustomNameVisible());
         }

         if (this.isSilent()) {
            arg0_m0b556cab756fa4df.putBoolean("Silent", this.isSilent());
         }

         if (this.isNoGravity()) {
            arg0_m0b556cab756fa4df.putBoolean("NoGravity", this.isNoGravity());
         }

         if (this.hasGlowingTag) {
            arg0_m0b556cab756fa4df.putBoolean("Glowing", true);
         }

         int local4_10_m0b556cab756fa4df = this.getTicksFrozen();
         if (local4_10_m0b556cab756fa4df > 0) {
            arg0_m0b556cab756fa4df.putInt("TicksFrozen", this.getTicksFrozen());
         }

         if (this.hasVisualFire) {
            arg0_m0b556cab756fa4df.putBoolean("HasVisualFire", this.hasVisualFire);
         }

         if (!this.tags.isEmpty()) {
            ListTag local5_13_m0b556cab756fa4df = new ListTag();

            for (String local7_15_m0b556cab756fa4df : this.tags) {
               local5_13_m0b556cab756fa4df.add(StringTag.valueOf(local7_15_m0b556cab756fa4df));
            }

            arg0_m0b556cab756fa4df.put("Tags", local5_13_m0b556cab756fa4df);
         }

         this.addAdditionalSaveData(arg0_m0b556cab756fa4df);
         if (this.isVehicle()) {
            ListTag local5_19_m0b556cab756fa4df = new ListTag();

            for (Entity local7_21_m0b556cab756fa4df : this.getPassengers()) {
               CompoundTag local8_22_m0b556cab756fa4df = new CompoundTag();
               if (local7_21_m0b556cab756fa4df.saveAsPassenger(local8_22_m0b556cab756fa4df)) {
                  local5_19_m0b556cab756fa4df.add(local8_22_m0b556cab756fa4df);
               }
            }

            if (!local5_19_m0b556cab756fa4df.isEmpty()) {
               arg0_m0b556cab756fa4df.put("Passengers", local5_19_m0b556cab756fa4df);
            }
         }

         return arg0_m0b556cab756fa4df;
      } catch (Throwable local2_28_m0b556cab756fa4df) {
         CrashReport local3_29_m0b556cab756fa4df = CrashReport.forThrowable(local2_28_m0b556cab756fa4df, "Saving entity NBT");
         CrashReportCategory local4_30_m0b556cab756fa4df = local3_29_m0b556cab756fa4df.addCategory("Entity being saved");
         this.fillCrashReportCategory(local4_30_m0b556cab756fa4df);
         throw new ReportedException(local3_29_m0b556cab756fa4df);
      }
   }

   public final Vec3 calculateViewVector(float arg0_m9cd8b13b812f36c9, float arg1_m9cd8b13b812f36c9) {
      float local3_1_m9cd8b13b812f36c9 = arg0_m9cd8b13b812f36c9 * (float) (Math.PI / 180.0);
      float local4_2_m9cd8b13b812f36c9 = -arg1_m9cd8b13b812f36c9 * (float) (Math.PI / 180.0);
      float local5_3_m9cd8b13b812f36c9 = Mth.cos(local4_2_m9cd8b13b812f36c9);
      float local6_4_m9cd8b13b812f36c9 = Mth.sin(local4_2_m9cd8b13b812f36c9);
      float local7_5_m9cd8b13b812f36c9 = Mth.cos(local3_1_m9cd8b13b812f36c9);
      float local8_6_m9cd8b13b812f36c9 = Mth.sin(local3_1_m9cd8b13b812f36c9);
      return new Vec3(
         local6_4_m9cd8b13b812f36c9 * local7_5_m9cd8b13b812f36c9, -local8_6_m9cd8b13b812f36c9, local5_3_m9cd8b13b812f36c9 * local7_5_m9cd8b13b812f36c9
      );
   }

   public Vec3 getDeltaMovement() {
      return this.deltaMovement;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean displayFireAnimation() {
      return this.isOnFire() && !this.isSpectator();
   }

   public void setCustomName(@Nullable Component arg0_meb9920a53fa88eef) {
      this.entityData.set(DATA_CUSTOM_NAME, Optional.ofNullable(arg0_meb9920a53fa88eef));
   }

   protected BlockPos getOnPos(float arg0_ma102a7ca9ab883c2) {
      if (this.mainSupportingBlockPos.isPresent()) {
         BlockPos local2_1_ma102a7ca9ab883c2 = this.mainSupportingBlockPos.get();
         if (!(arg0_ma102a7ca9ab883c2 > 1.0E-5F)) {
            return local2_1_ma102a7ca9ab883c2;
         }

         BlockState local3_3_ma102a7ca9ab883c2 = this.level().getBlockState(local2_1_ma102a7ca9ab883c2);
         return (!(arg0_ma102a7ca9ab883c2 <= 0.5) || !local3_3_ma102a7ca9ab883c2.is(BlockTags.FENCES))
               && !local3_3_ma102a7ca9ab883c2.is(BlockTags.WALLS)
               && !(local3_3_ma102a7ca9ab883c2.getBlock() instanceof FenceGateBlock)
            ? local2_1_ma102a7ca9ab883c2.atY(Mth.floor(this.position.y - arg0_ma102a7ca9ab883c2))
            : local2_1_ma102a7ca9ab883c2;
      } else {
         int local2_8_ma102a7ca9ab883c2 = Mth.floor(this.position.x);
         int local3_9_ma102a7ca9ab883c2 = Mth.floor(this.position.y - arg0_ma102a7ca9ab883c2);
         int local4_10_ma102a7ca9ab883c2 = Mth.floor(this.position.z);
         return new BlockPos(local2_8_ma102a7ca9ab883c2, local3_9_ma102a7ca9ab883c2, local4_10_ma102a7ca9ab883c2);
      }
   }

   public Set<String> getTags() {
      return this.tags;
   }

   protected float nextStep() {
      return (int)this.moveDist + 1;
   }

   protected void playSwimSound(float arg0_me1b7bf56f0b5b5e1) {
      this.playSound(this.getSwimSound(), arg0_me1b7bf56f0b5b5e1, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
   }

   protected void onBelowWorld() {
      this.discard();
   }

   public Vec2 getRotationVector() {
      return new Vec2(this.getXRot(), this.getYRot());
   }

   protected void setSharedFlag(int arg0_m28a9b0ce4e093447, boolean arg1_m28a9b0ce4e093447) {
      byte local3_1_m28a9b0ce4e093447 = this.entityData.get(DATA_SHARED_FLAGS_ID);
      if (arg1_m28a9b0ce4e093447) {
         this.entityData.set(DATA_SHARED_FLAGS_ID, (byte)(local3_1_m28a9b0ce4e093447 | 1 << arg0_m28a9b0ce4e093447));
      } else {
         this.entityData.set(DATA_SHARED_FLAGS_ID, (byte)(local3_1_m28a9b0ce4e093447 & ~(1 << arg0_m28a9b0ce4e093447)));
      }
   }

   public void refreshDimensions() {
      EntityDimensions local1_1_m4bcea90222b5a92e = this.dimensions;
      Pose local2_2_m4bcea90222b5a92e = this.getPose();
      EntityDimensions local3_3_m4bcea90222b5a92e = this.getDimensions(local2_2_m4bcea90222b5a92e);
      this.dimensions = local3_3_m4bcea90222b5a92e;
      this.eyeHeight = local3_3_m4bcea90222b5a92e.eyeHeight();
      this.reapplyPosition();
      boolean local4_6_m4bcea90222b5a92e = local3_3_m4bcea90222b5a92e.width() <= 4.0F && local3_3_m4bcea90222b5a92e.height() <= 4.0F;
      if (!this.level.isClientSide
         && !this.firstTick
         && !this.noPhysics
         && local4_6_m4bcea90222b5a92e
         && (
            local3_3_m4bcea90222b5a92e.width() > local1_1_m4bcea90222b5a92e.width()
               || local3_3_m4bcea90222b5a92e.height() > local1_1_m4bcea90222b5a92e.height()
         )
         && !(this instanceof Player)) {
         this.fudgePositionAfterSizeChange(local1_1_m4bcea90222b5a92e);
      }
   }

   public boolean isEffectiveAi() {
      return !this.level().isClientSide;
   }

   public boolean onGround() {
      return this.onGround;
   }

   public boolean isFree(double arg0_m4487c67386f09e74, double arg1_m4487c67386f09e74, double arg2_m4487c67386f09e74) {
      return this.isFree(this.getBoundingBox().move(arg0_m4487c67386f09e74, arg1_m4487c67386f09e74, arg2_m4487c67386f09e74));
   }

   public float getXRot(float arg0_m325db94886d46e52) {
      return arg0_m325db94886d46e52 == 1.0F ? this.getXRot() : Mth.lerp(arg0_m325db94886d46e52, this.xRotO, this.getXRot());
   }

   @Override
   public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> arg0_mf153f10d5043540e) {
   }

   public final boolean hasControllingPassenger() {
      return this.getControllingPassenger() != null;
   }

   public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> arg0_m8913c71096335c5a) {
   }

   public void setInvisible(boolean arg0_mf341f5874769db75) {
      this.setSharedFlag(5, arg0_mf341f5874769db75);
   }

   public void rideTick() {
      this.setDeltaMovement(Vec3.ZERO);
      this.tick();
      if (this.isPassenger()) {
         this.getVehicle().positionRider(this);
      }
   }

   public Direction getDirection() {
      return Direction.fromYRot(this.getYRot());
   }

   private void walkingStepSound(BlockPos arg0_m87858d72f068a6d2, BlockState arg1_m87858d72f068a6d2) {
      this.playStepSound(arg0_m87858d72f068a6d2, arg1_m87858d72f068a6d2);
      if (this.shouldPlayAmethystStepSound(arg1_m87858d72f068a6d2)) {
         this.playAmethystStepSound();
      }
   }

   private boolean isStateClimbable(BlockState arg0_md0e1255279e87173) {
      return arg0_md0e1255279e87173.is(BlockTags.CLIMBABLE) || arg0_md0e1255279e87173.is(Blocks.POWDER_SNOW);
   }

   public final int getBlockZ() {
      return this.blockPosition.getZ();
   }

   public void checkBelowWorld() {
      if (this.getY() < this.level().getMinY() - 64) {
         this.onBelowWorld();
      }
   }

   public double getRandomZ(double arg0_m948f3a7164c3873a) {
      return this.getZ((2.0 * this.random.nextDouble() - 1.0) * arg0_m948f3a7164c3873a);
   }

   public void setPos(double arg0_ma559090f926509f7, double arg1_ma559090f926509f7, double arg2_ma559090f926509f7) {
      this.setPosRaw(arg0_ma559090f926509f7, arg1_ma559090f926509f7, arg2_ma559090f926509f7);
      this.setBoundingBox(this.makeBoundingBox());
   }

   protected ListTag newFloatList(float... arg0_m4831525350ad79ba) {
      ListTag local2_1_m4831525350ad79ba = new ListTag();

      for (float local6_3_m4831525350ad79ba : arg0_m4831525350ad79ba) {
         local2_1_m4831525350ad79ba.add(FloatTag.valueOf(local6_3_m4831525350ad79ba));
      }

      return local2_1_m4831525350ad79ba;
   }

   public void setOnGround(boolean arg0_m38f618be6937a9ff) {
      this.onGround = arg0_m38f618be6937a9ff;
      this.checkSupportingBlock(arg0_m38f618be6937a9ff, null);
   }

   public boolean isInLava() {
      return !this.firstTick && this.fluidHeight.getDouble(FluidTags.LAVA) > 0.0;
   }

   protected void lerpPositionAndRotationStep(
      int arg0_mea43e498c33351cb,
      double arg1_mea43e498c33351cb,
      double arg2_mea43e498c33351cb,
      double arg3_mea43e498c33351cb,
      double arg4_mea43e498c33351cb,
      double arg5_mea43e498c33351cb
   ) {
      double local12_1_mea43e498c33351cb = 1.0 / arg0_mea43e498c33351cb;
      double local14_2_mea43e498c33351cb = Mth.lerp(local12_1_mea43e498c33351cb, this.getX(), arg1_mea43e498c33351cb);
      double local16_3_mea43e498c33351cb = Mth.lerp(local12_1_mea43e498c33351cb, this.getY(), arg2_mea43e498c33351cb);
      double local18_4_mea43e498c33351cb = Mth.lerp(local12_1_mea43e498c33351cb, this.getZ(), arg3_mea43e498c33351cb);
      float local20_5_mea43e498c33351cb = (float)Mth.rotLerp(local12_1_mea43e498c33351cb, this.getYRot(), arg4_mea43e498c33351cb);
      float local21_6_mea43e498c33351cb = (float)Mth.lerp(local12_1_mea43e498c33351cb, this.getXRot(), arg5_mea43e498c33351cb);
      this.setPos(local14_2_mea43e498c33351cb, local16_3_mea43e498c33351cb, local18_4_mea43e498c33351cb);
      this.setRot(local20_5_mea43e498c33351cb, local21_6_mea43e498c33351cb);
   }

   public String getStringUUID() {
      return this.stringUUID;
   }

   protected void removeAfterChangingDimensions() {
      this.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION);
      if (this instanceof Leashable local1_1_m306624cb698da7fb) {
         local1_1_m306624cb698da7fb.removeLeash();
      }
   }

   protected void setLevel(Level arg0_m94c4b4284d4e14a3) {
      this.level = arg0_m94c4b4284d4e14a3;
   }

   public boolean isAttackable() {
      return true;
   }

   protected boolean canRide(Entity arg0_mba6da3c0186d5836) {
      return !this.isShiftKeyDown() && this.boardingCooldown <= 0;
   }

   public double getRandomY() {
      return this.getY(this.random.nextDouble());
   }

   public double getX(double arg0_md0a5ad25fd17e717) {
      return this.position.x + this.getBbWidth() * arg0_md0a5ad25fd17e717;
   }

   protected HoverEvent createHoverEvent() {
      return new HoverEvent(HoverEvent.Action.SHOW_ENTITY, new HoverEvent.EntityTooltipInfo(this.getType(), this.getUUID(), this.getName()));
   }

   public double distanceToSqr(Vec3 arg0_m36e16c76e5694cfe) {
      double local2_1_m36e16c76e5694cfe = this.getX() - arg0_m36e16c76e5694cfe.x;
      double local4_2_m36e16c76e5694cfe = this.getY() - arg0_m36e16c76e5694cfe.y;
      double local6_3_m36e16c76e5694cfe = this.getZ() - arg0_m36e16c76e5694cfe.z;
      return local2_1_m36e16c76e5694cfe * local2_1_m36e16c76e5694cfe
         + local4_2_m36e16c76e5694cfe * local4_2_m36e16c76e5694cfe
         + local6_3_m36e16c76e5694cfe * local6_3_m36e16c76e5694cfe;
   }

   public void setYHeadRot(float arg0_me5e3d0130d841021) {
   }

   public void teleportTo(double arg0_mc680f95aff0a3fd3, double arg1_mc680f95aff0a3fd3, double arg2_mc680f95aff0a3fd3) {
      if (this.level() instanceof ServerLevel) {
         this.moveTo(arg0_mc680f95aff0a3fd3, arg1_mc680f95aff0a3fd3, arg2_mc680f95aff0a3fd3, this.getYRot(), this.getXRot());
         this.teleportPassengers();
      }
   }

   public void playSound(SoundEvent arg0_m46f8c55f9e0cae7c, float arg1_m46f8c55f9e0cae7c, float arg2_m46f8c55f9e0cae7c) {
      if (!this.isSilent()) {
         this.level()
            .playSound(
               null, this.getX(), this.getY(), this.getZ(), arg0_m46f8c55f9e0cae7c, this.getSoundSource(), arg1_m46f8c55f9e0cae7c, arg2_m46f8c55f9e0cae7c
            );
      }
   }

   public Optional<ResourceKey<LootTable>> getLootTable() {
      return this.type.getDefaultLootTable();
   }

   protected void positionRider(Entity arg0_ma1b41d950091a94e, Entity.MoveFunction arg1_ma1b41d950091a94e) {
      Vec3 local3_1_ma1b41d950091a94e = this.getPassengerRidingPosition(arg0_ma1b41d950091a94e);
      Vec3 local4_2_ma1b41d950091a94e = arg0_ma1b41d950091a94e.getVehicleAttachmentPoint(this);
      arg1_ma1b41d950091a94e.accept(
         arg0_ma1b41d950091a94e,
         local3_1_ma1b41d950091a94e.x - local4_2_ma1b41d950091a94e.x,
         local3_1_ma1b41d950091a94e.y - local4_2_ma1b41d950091a94e.y,
         local3_1_ma1b41d950091a94e.z - local4_2_ma1b41d950091a94e.z
      );
   }

   public void kill(ServerLevel arg0_m91c9a4a96237e917) {
      this.remove(Entity.RemovalReason.KILLED);
      this.gameEvent(GameEvent.ENTITY_DIE);
   }

   public VecDeltaCodec getPositionCodec() {
      return this.packetPositionCodec;
   }

   protected ListTag newDoubleList(double... arg0_m776b8a960a7d5c63) {
      ListTag local2_1_m776b8a960a7d5c63 = new ListTag();

      for (double local6_3_m776b8a960a7d5c63 : arg0_m776b8a960a7d5c63) {
         local2_1_m776b8a960a7d5c63.add(DoubleTag.valueOf(local6_3_m776b8a960a7d5c63));
      }

      return local2_1_m776b8a960a7d5c63;
   }

   public void absMoveTo(double arg0_mbe20bfe556f72ec4, double arg1_mbe20bfe556f72ec4, double arg2_mbe20bfe556f72ec4) {
      double local7_1_mbe20bfe556f72ec4 = Mth.clamp(arg0_mbe20bfe556f72ec4, -3.0E7, 3.0E7);
      double local9_2_mbe20bfe556f72ec4 = Mth.clamp(arg2_mbe20bfe556f72ec4, -3.0E7, 3.0E7);
      this.xo = local7_1_mbe20bfe556f72ec4;
      this.yo = arg1_mbe20bfe556f72ec4;
      this.zo = local9_2_mbe20bfe556f72ec4;
      this.setPos(local7_1_mbe20bfe556f72ec4, arg1_mbe20bfe556f72ec4, local9_2_mbe20bfe556f72ec4);
   }

   public void load(CompoundTag arg0_mc4baedb0c15f225d) {
      try {
         ListTag local2_1_mc4baedb0c15f225d = arg0_mc4baedb0c15f225d.getList("Pos", 6);
         ListTag local3_2_mc4baedb0c15f225d = arg0_mc4baedb0c15f225d.getList("Motion", 6);
         ListTag local4_3_mc4baedb0c15f225d = arg0_mc4baedb0c15f225d.getList("Rotation", 5);
         double local5_4_mc4baedb0c15f225d = local3_2_mc4baedb0c15f225d.getDouble(0);
         double local7_5_mc4baedb0c15f225d = local3_2_mc4baedb0c15f225d.getDouble(1);
         double local9_6_mc4baedb0c15f225d = local3_2_mc4baedb0c15f225d.getDouble(2);
         this.setDeltaMovement(
            Math.abs(local5_4_mc4baedb0c15f225d) > 10.0 ? 0.0 : local5_4_mc4baedb0c15f225d,
            Math.abs(local7_5_mc4baedb0c15f225d) > 10.0 ? 0.0 : local7_5_mc4baedb0c15f225d,
            Math.abs(local9_6_mc4baedb0c15f225d) > 10.0 ? 0.0 : local9_6_mc4baedb0c15f225d
         );
         this.hasImpulse = true;
         double local11_13_mc4baedb0c15f225d = 3.0000512E7;
         this.setPosRaw(
            Mth.clamp(local2_1_mc4baedb0c15f225d.getDouble(0), -3.0000512E7, 3.0000512E7),
            Mth.clamp(local2_1_mc4baedb0c15f225d.getDouble(1), -2.0E7, 2.0E7),
            Mth.clamp(local2_1_mc4baedb0c15f225d.getDouble(2), -3.0000512E7, 3.0000512E7)
         );
         this.setYRot(local4_3_mc4baedb0c15f225d.getFloat(0));
         this.setXRot(local4_3_mc4baedb0c15f225d.getFloat(1));
         this.setOldPosAndRot();
         this.setYHeadRot(this.getYRot());
         this.setYBodyRot(this.getYRot());
         this.fallDistance = arg0_mc4baedb0c15f225d.getFloat("FallDistance");
         this.remainingFireTicks = arg0_mc4baedb0c15f225d.getShort("Fire");
         if (arg0_mc4baedb0c15f225d.contains("Air")) {
            this.setAirSupply(arg0_mc4baedb0c15f225d.getShort("Air"));
         }

         this.onGround = arg0_mc4baedb0c15f225d.getBoolean("OnGround");
         this.invulnerable = arg0_mc4baedb0c15f225d.getBoolean("Invulnerable");
         this.portalCooldown = arg0_mc4baedb0c15f225d.getInt("PortalCooldown");
         if (arg0_mc4baedb0c15f225d.hasUUID("UUID")) {
            this.uuid = arg0_mc4baedb0c15f225d.getUUID("UUID");
            this.stringUUID = this.uuid.toString();
         }

         if (!Double.isFinite(this.getX()) || !Double.isFinite(this.getY()) || !Double.isFinite(this.getZ())) {
            throw new IllegalStateException("Entity has invalid position");
         }

         if (Double.isFinite(this.getYRot()) && Double.isFinite(this.getXRot())) {
            this.reapplyPosition();
            this.setRot(this.getYRot(), this.getXRot());
            if (arg0_mc4baedb0c15f225d.contains("CustomName", 8)) {
               String local13_18_mc4baedb0c15f225d = arg0_mc4baedb0c15f225d.getString("CustomName");

               try {
                  this.setCustomName(Component.Serializer.fromJson(local13_18_mc4baedb0c15f225d, this.registryAccess()));
               } catch (Exception local14_21_mc4baedb0c15f225d) {
                  LOGGER.warn("Failed to parse entity custom name {}", local13_18_mc4baedb0c15f225d, local14_21_mc4baedb0c15f225d);
               }
            } else {
               this.entityData.set(DATA_CUSTOM_NAME, Optional.empty());
            }

            this.setCustomNameVisible(arg0_mc4baedb0c15f225d.getBoolean("CustomNameVisible"));
            this.setSilent(arg0_mc4baedb0c15f225d.getBoolean("Silent"));
            this.setNoGravity(arg0_mc4baedb0c15f225d.getBoolean("NoGravity"));
            this.setGlowingTag(arg0_mc4baedb0c15f225d.getBoolean("Glowing"));
            this.setTicksFrozen(arg0_mc4baedb0c15f225d.getInt("TicksFrozen"));
            this.hasVisualFire = arg0_mc4baedb0c15f225d.getBoolean("HasVisualFire");
            if (arg0_mc4baedb0c15f225d.contains("Tags", 9)) {
               this.tags.clear();
               ListTag local13_25_mc4baedb0c15f225d = arg0_mc4baedb0c15f225d.getList("Tags", 8);
               int local14_26_mc4baedb0c15f225d = Math.min(local13_25_mc4baedb0c15f225d.size(), 1024);

               for (int local15_27_mc4baedb0c15f225d = 0; local15_27_mc4baedb0c15f225d < local14_26_mc4baedb0c15f225d; local15_27_mc4baedb0c15f225d++) {
                  this.tags.add(local13_25_mc4baedb0c15f225d.getString(local15_27_mc4baedb0c15f225d));
               }
            }

            this.readAdditionalSaveData(arg0_mc4baedb0c15f225d);
            if (this.repositionEntityAfterLoad()) {
               this.reapplyPosition();
            }
         } else {
            throw new IllegalStateException("Entity has invalid rotation");
         }
      } catch (Throwable local2_32_mc4baedb0c15f225d) {
         CrashReport local3_33_mc4baedb0c15f225d = CrashReport.forThrowable(local2_32_mc4baedb0c15f225d, "Loading entity NBT");
         CrashReportCategory local4_34_mc4baedb0c15f225d = local3_33_mc4baedb0c15f225d.addCategory("Entity being loaded");
         this.fillCrashReportCategory(local4_34_mc4baedb0c15f225d);
         throw new ReportedException(local3_33_mc4baedb0c15f225d);
      }
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_mfd1993f741846b24) {
      return new ClientboundAddEntityPacket(this, arg0_mfd1993f741846b24);
   }

   public int getRemainingFireTicks() {
      return this.remainingFireTicks;
   }

   public void playerTouch(Player arg0_m2891f61f2c57db33) {
   }

   public boolean dampensVibrations() {
      return false;
   }

   public final double getX() {
      return this.position.x;
   }

   public double getY(double arg0_me9e169f82ed8de9f) {
      return this.position.y + this.getBbHeight() * arg0_me9e169f82ed8de9f;
   }

   public Vec3 getDismountLocationForPassenger(LivingEntity arg0_m8b4e1c70bd054f9c) {
      return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
   }

   public boolean isInWall() {
      if (this.noPhysics) {
         return false;
      }

      float local1_2_m124a814abd562a2b = this.dimensions.width() * 0.8F;
      AABB local2_3_m124a814abd562a2b = AABB.ofSize(this.getEyePosition(), local1_2_m124a814abd562a2b, 1.0E-6, local1_2_m124a814abd562a2b);
      return BlockPos.betweenClosedStream(local2_3_m124a814abd562a2b)
         .anyMatch(
            arg1_mc07f97a80ca1b910 -> {
               BlockState local3_1_mc07f97a80ca1b910 = this.level().getBlockState(arg1_mc07f97a80ca1b910);
               return !local3_1_mc07f97a80ca1b910.isAir()
                  && local3_1_mc07f97a80ca1b910.isSuffocating(this.level(), arg1_mc07f97a80ca1b910)
                  && Shapes.joinIsNotEmpty(
                     local3_1_mc07f97a80ca1b910.getCollisionShape(this.level(), arg1_mc07f97a80ca1b910)
                        .move(arg1_mc07f97a80ca1b910.getX(), arg1_mc07f97a80ca1b910.getY(), arg1_mc07f97a80ca1b910.getZ()),
                     Shapes.create(local2_3_m124a814abd562a2b),
                     BooleanOp.AND
                  );
            }
         );
   }

   public void moveTo(double arg0_m0f9f6df83d916c06, double arg1_m0f9f6df83d916c06, double arg2_m0f9f6df83d916c06) {
      this.moveTo(arg0_m0f9f6df83d916c06, arg1_m0f9f6df83d916c06, arg2_m0f9f6df83d916c06, this.getYRot(), this.getXRot());
   }

   public void clearFire() {
      this.setRemainingFireTicks(0);
   }

   public boolean isCrouching() {
      return this.hasPose(Pose.CROUCHING);
   }

   public boolean closerThan(Entity arg0_m0039c6c22ac5daaf, double arg1_m0039c6c22ac5daaf) {
      return this.position().closerThan(arg0_m0039c6c22ac5daaf.position(), arg1_m0039c6c22ac5daaf);
   }

   public boolean showVehicleHealth() {
      return this instanceof LivingEntity;
   }

   public boolean isInvulnerable() {
      return this.invulnerable;
   }

   public boolean isCustomNameVisible() {
      return this.entityData.get(DATA_CUSTOM_NAME_VISIBLE);
   }

   public final Vec3 getEyePosition() {
      return new Vec3(this.getX(), this.getEyeY(), this.getZ());
   }

   private boolean isInBubbleColumn() {
      return this.getInBlockState().is(Blocks.BUBBLE_COLUMN);
   }

   public void cancelLerp() {
   }

   protected SoundEvent getSwimHighSpeedSplashSound() {
      return SoundEvents.GENERIC_SPLASH;
   }

   public void setUUID(UUID arg0_mf498787e402c1fcc) {
      this.uuid = arg0_mf498787e402c1fcc;
      this.stringUUID = this.uuid.toString();
   }

   public void onClientRemoval() {
   }

   protected void processPortalCooldown() {
      if (this.isOnPortalCooldown()) {
         this.portalCooldown--;
      }
   }

   protected final boolean isInvulnerableToBase(DamageSource arg0_m4f5ad2bde4d95715) {
      return this.isRemoved()
         || this.invulnerable && !arg0_m4f5ad2bde4d95715.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !arg0_m4f5ad2bde4d95715.isCreativePlayer()
         || arg0_m4f5ad2bde4d95715.is(DamageTypeTags.IS_FIRE) && this.fireImmune()
         || arg0_m4f5ad2bde4d95715.is(DamageTypeTags.IS_FALL) && this.getType().is(EntityTypeTags.FALL_DAMAGE_IMMUNE);
   }

   public Direction getMotionDirection() {
      return this.getDirection();
   }

   public double distanceToSqr(double arg0_m34ec7f868bd66cca, double arg1_m34ec7f868bd66cca, double arg2_m34ec7f868bd66cca) {
      double local7_1_m34ec7f868bd66cca = this.getX() - arg0_m34ec7f868bd66cca;
      double local9_2_m34ec7f868bd66cca = this.getY() - arg1_m34ec7f868bd66cca;
      double local11_3_m34ec7f868bd66cca = this.getZ() - arg2_m34ec7f868bd66cca;
      return local7_1_m34ec7f868bd66cca * local7_1_m34ec7f868bd66cca
         + local9_2_m34ec7f868bd66cca * local9_2_m34ec7f868bd66cca
         + local11_3_m34ec7f868bd66cca * local11_3_m34ec7f868bd66cca;
   }

   public boolean isUnderWater() {
      return this.wasEyeInWater && this.isInWater();
   }

   public final boolean isRemoved() {
      return this.removalReason != null;
   }

   @Nullable
   public MinecraftServer getServer() {
      return this.level().getServer();
   }

   protected abstract void defineSynchedData(SynchedEntityData.Builder var1);

   protected void moveTowardsClosestSpace(double arg0_mc29bd2acd14b60bb, double arg1_mc29bd2acd14b60bb, double arg2_mc29bd2acd14b60bb) {
      BlockPos local7_1_mc29bd2acd14b60bb = BlockPos.containing(arg0_mc29bd2acd14b60bb, arg1_mc29bd2acd14b60bb, arg2_mc29bd2acd14b60bb);
      Vec3 local8_2_mc29bd2acd14b60bb = new Vec3(
         arg0_mc29bd2acd14b60bb - local7_1_mc29bd2acd14b60bb.getX(),
         arg1_mc29bd2acd14b60bb - local7_1_mc29bd2acd14b60bb.getY(),
         arg2_mc29bd2acd14b60bb - local7_1_mc29bd2acd14b60bb.getZ()
      );
      BlockPos.MutableBlockPos local9_3_mc29bd2acd14b60bb = new BlockPos.MutableBlockPos();
      Direction local10_4_mc29bd2acd14b60bb = Direction.UP;
      double local11_5_mc29bd2acd14b60bb = Double.MAX_VALUE;

      for (Direction local16_7_mc29bd2acd14b60bb : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP}) {
         local9_3_mc29bd2acd14b60bb.setWithOffset(local7_1_mc29bd2acd14b60bb, local16_7_mc29bd2acd14b60bb);
         if (!this.level().getBlockState(local9_3_mc29bd2acd14b60bb).isCollisionShapeFullBlock(this.level(), local9_3_mc29bd2acd14b60bb)) {
            double local17_8_mc29bd2acd14b60bb = local8_2_mc29bd2acd14b60bb.get(local16_7_mc29bd2acd14b60bb.getAxis());
            double local19_11_mc29bd2acd14b60bb = local16_7_mc29bd2acd14b60bb.getAxisDirection() == Direction.AxisDirection.POSITIVE
               ? 1.0 - local17_8_mc29bd2acd14b60bb
               : local17_8_mc29bd2acd14b60bb;
            if (local19_11_mc29bd2acd14b60bb < local11_5_mc29bd2acd14b60bb) {
               local11_5_mc29bd2acd14b60bb = local19_11_mc29bd2acd14b60bb;
               local10_4_mc29bd2acd14b60bb = local16_7_mc29bd2acd14b60bb;
            }
         }
      }

      float local13_14_mc29bd2acd14b60bb = this.random.nextFloat() * 0.2F + 0.1F;
      float local14_15_mc29bd2acd14b60bb = local10_4_mc29bd2acd14b60bb.getAxisDirection().getStep();
      Vec3 local15_16_mc29bd2acd14b60bb = this.getDeltaMovement().scale(0.75);
      if (local10_4_mc29bd2acd14b60bb.getAxis() == Direction.Axis.X) {
         this.setDeltaMovement(local14_15_mc29bd2acd14b60bb * local13_14_mc29bd2acd14b60bb, local15_16_mc29bd2acd14b60bb.y, local15_16_mc29bd2acd14b60bb.z);
      } else if (local10_4_mc29bd2acd14b60bb.getAxis() == Direction.Axis.Y) {
         this.setDeltaMovement(local15_16_mc29bd2acd14b60bb.x, local14_15_mc29bd2acd14b60bb * local13_14_mc29bd2acd14b60bb, local15_16_mc29bd2acd14b60bb.z);
      } else if (local10_4_mc29bd2acd14b60bb.getAxis() == Direction.Axis.Z) {
         this.setDeltaMovement(local15_16_mc29bd2acd14b60bb.x, local15_16_mc29bd2acd14b60bb.y, local14_15_mc29bd2acd14b60bb * local13_14_mc29bd2acd14b60bb);
      }
   }

   public float getPercentFrozen() {
      int local1_1_m0aae9439c115be7e = this.getTicksRequiredToFreeze();
      return (float)Math.min(this.getTicksFrozen(), local1_1_m0aae9439c115be7e) / local1_1_m0aae9439c115be7e;
   }

   public boolean isControlledByLocalInstance() {
      return this.getControllingPassenger() instanceof Player local1_1_ma3854c11746d282e ? local1_1_ma3854c11746d282e.isLocalPlayer() : this.isEffectiveAi();
   }

   @Override
   public boolean isAlwaysTicking() {
      return false;
   }

   public void extinguishFire() {
      if (!this.level().isClientSide && this.wasOnFire) {
         this.playEntityOnFireExtinguishedSound();
      }

      this.clearFire();
   }

   public boolean isPushedByFluid() {
      return true;
   }

   public int countPlayerPassengers() {
      return (int)this.getIndirectPassengersStream().filter(arg0_ma56a851cab34d6fb -> arg0_ma56a851cab34d6fb instanceof Player).count();
   }

   public void push(Vec3 arg0_m6e33588c19157eef) {
      this.push(arg0_m6e33588c19157eef.x, arg0_m6e33588c19157eef.y, arg0_m6e33588c19157eef.z);
   }

   public boolean isControlledByClient() {
      LivingEntity local1_1_me571eccc4de2ff2c = this.getControllingPassenger();
      return local1_1_me571eccc4de2ff2c != null && local1_1_me571eccc4de2ff2c.isControlledByClient();
   }

   public EntityDimensions getDimensions(Pose arg0_m3ab3885bbc9266e7) {
      return this.type.getDimensions();
   }

   protected void playMuffledStepSound(BlockState arg0_m7fcfd4531cbafe4f) {
      SoundType local2_1_m7fcfd4531cbafe4f = arg0_m7fcfd4531cbafe4f.getSoundType();
      this.playSound(local2_1_m7fcfd4531cbafe4f.getStepSound(), local2_1_m7fcfd4531cbafe4f.getVolume() * 0.05F, local2_1_m7fcfd4531cbafe4f.getPitch() * 0.8F);
   }

   public void restoreFrom(Entity arg0_m9963c087de024604) {
      CompoundTag local2_1_m9963c087de024604 = arg0_m9963c087de024604.saveWithoutId(new CompoundTag());
      local2_1_m9963c087de024604.remove("Dimension");
      this.load(local2_1_m9963c087de024604);
      this.portalCooldown = arg0_m9963c087de024604.portalCooldown;
      this.portalProcess = arg0_m9963c087de024604.portalProcess;
   }

   public Vec3 trackingPosition() {
      return this.position();
   }

   public boolean save(CompoundTag arg0_m69c7f77c60135c54) {
      return this.isPassenger() ? false : this.saveAsPassenger(arg0_m69c7f77c60135c54);
   }

   public void startSeenByPlayer(ServerPlayer arg0_mb8f096174717ecb8) {
   }

   public final AABB makeBoundingBox() {
      return this.makeBoundingBox(this.position);
   }

   public final float getEyeHeight(Pose arg0_m8bf67a32183c7cd2) {
      return this.getDimensions(arg0_m8bf67a32183c7cd2).eyeHeight();
   }

   private static Component removeAction(Component arg0_m7d787d86050e10f3) {
      MutableComponent local1_1_m7d787d86050e10f3 = arg0_m7d787d86050e10f3.plainCopy().setStyle(arg0_m7d787d86050e10f3.getStyle().withClickEvent(null));

      for (Component local3_3_m7d787d86050e10f3 : arg0_m7d787d86050e10f3.getSiblings()) {
         local1_1_m7d787d86050e10f3.append(removeAction(local3_3_m7d787d86050e10f3));
      }

      return local1_1_m7d787d86050e10f3;
   }

   public DamageSources damageSources() {
      return this.level().damageSources();
   }

   public BlockState getInBlockState() {
      if (this.inBlockState == null) {
         this.inBlockState = this.level().getBlockState(this.blockPosition());
      }

      return this.inBlockState;
   }

   public boolean isAlive() {
      return !this.isRemoved();
   }

   public void setOnGroundWithMovement(boolean arg0_m6d2f7c233bd53e66, boolean arg1_m6d2f7c233bd53e66, Vec3 arg2_m6d2f7c233bd53e66) {
      this.onGround = arg0_m6d2f7c233bd53e66;
      this.horizontalCollision = arg1_m6d2f7c233bd53e66;
      this.checkSupportingBlock(arg0_m6d2f7c233bd53e66, arg2_m6d2f7c233bd53e66);
   }

   public float getYRot() {
      return this.yRot;
   }

   public static double getViewScale() {
      return viewScale;
   }

   public void igniteForTicks(int arg0_m295c5774c85641fb) {
      if (this.remainingFireTicks < arg0_m295c5774c85641fb) {
         this.setRemainingFireTicks(arg0_m295c5774c85641fb);
      }
   }

   protected Vec3 maybeBackOffFromEdge(Vec3 arg0_m87a3c463166ffc93, MoverType arg1_m87a3c463166ffc93) {
      return arg0_m87a3c463166ffc93;
   }

   public final float getEyeHeight() {
      return this.eyeHeight;
   }

   public void setYRot(float arg0_m469fab49744a682a) {
      if (!Float.isFinite(arg0_m469fab49744a682a)) {
         Util.logAndPauseIfInIde("Invalid entity rotation: " + arg0_m469fab49744a682a + ", discarding.");
      } else {
         this.yRot = arg0_m469fab49744a682a;
      }
   }

   protected void processFlappingMovement() {
      if (this.isFlapping()) {
         this.onFlap();
         if (this.getMovementEmission().emitsEvents()) {
            this.gameEvent(GameEvent.FLAP);
         }
      }
   }

   public ChunkPos chunkPosition() {
      return this.chunkPosition;
   }

   protected void onFlap() {
   }

   public boolean isFreezing() {
      return (this.isInPowderSnow || this.wasInPowderSnow) && this.canFreeze();
   }

   @Override
   public String toString() {
      String local1_3_mce38e108cceae238 = this.level() == null ? "~NULL~" : this.level().toString();
      return this.removalReason != null
         ? String.format(
            Locale.ROOT,
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f, removed=%s]",
            this.getClass().getSimpleName(),
            this.getName().getString(),
            this.id,
            local1_3_mce38e108cceae238,
            this.getX(),
            this.getY(),
            this.getZ(),
            this.removalReason
         )
         : String.format(
            Locale.ROOT,
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
            this.getClass().getSimpleName(),
            this.getName().getString(),
            this.id,
            local1_3_mce38e108cceae238,
            this.getX(),
            this.getY(),
            this.getZ()
         );
   }

   public void setShiftKeyDown(boolean arg0_m9037def0f84d2305) {
      this.setSharedFlag(1, arg0_m9037def0f84d2305);
   }

   protected boolean isHorizontalCollisionMinor(Vec3 arg0_m39c31802b00b51ae) {
      return false;
   }

   protected void applyGravity() {
      double local1_1_m0b87c8bed33ac585 = this.getGravity();
      if (local1_1_m0b87c8bed33ac585 != 0.0) {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -local1_1_m0b87c8bed33ac585, 0.0));
      }
   }

   protected void removePassenger(Entity arg0_mbbd7522825d2aec8) {
      if (arg0_mbbd7522825d2aec8.getVehicle() == this) {
         throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
      }

      if (this.passengers.size() == 1 && this.passengers.get(0) == arg0_mbbd7522825d2aec8) {
         this.passengers = ImmutableList.of();
      } else {
         this.passengers = this.passengers
            .stream()
            .filter(arg1_m9eda7b7edd8c04d8 -> arg1_m9eda7b7edd8c04d8 != arg0_mbbd7522825d2aec8)
            .collect(ImmutableList.toImmutableList());
      }

      arg0_mbbd7522825d2aec8.boardingCooldown = 60;
      this.gameEvent(GameEvent.ENTITY_DISMOUNT, arg0_mbbd7522825d2aec8);
   }

   public void setDeltaMovement(Vec3 arg0_md81948a0cd50bf1b) {
      this.deltaMovement = arg0_md81948a0cd50bf1b;
   }

   public final void discard() {
      this.remove(Entity.RemovalReason.DISCARDED);
   }

   public boolean mayInteract(ServerLevel arg0_m659365fe0b7c8eb2, BlockPos arg1_m659365fe0b7c8eb2) {
      return true;
   }

   public void addDeltaMovement(Vec3 arg0_m87cad625141d3af1) {
      this.setDeltaMovement(this.getDeltaMovement().add(arg0_m87cad625141d3af1));
   }

   public void checkSlowFallDistance() {
      if (this.getDeltaMovement().y() > -0.5 && this.fallDistance > 1.0F) {
         this.fallDistance = 1.0F;
      }
   }

   @Nullable
   protected final String getEncodeId() {
      EntityType<?> local1_1_m8a17b6cb755b86b2 = this.getType();
      ResourceLocation local2_2_m8a17b6cb755b86b2 = EntityType.getKey(local1_1_m8a17b6cb755b86b2);
      return local1_1_m8a17b6cb755b86b2.canSerialize() && local2_2_m8a17b6cb755b86b2 != null ? local2_2_m8a17b6cb755b86b2.toString() : null;
   }

   @Deprecated
   public final void hurt(DamageSource arg0_made7351eee1e41b2, float arg1_made7351eee1e41b2) {
      if (this.level instanceof ServerLevel local3_1_made7351eee1e41b2) {
         this.hurtServer(local3_1_made7351eee1e41b2, arg0_made7351eee1e41b2, arg1_made7351eee1e41b2);
      }
   }

   public InteractionResult interact(Player arg0_meca0017fe3488334, InteractionHand arg1_meca0017fe3488334) {
      if (this.isAlive() && this instanceof Leashable local3_1_meca0017fe3488334) {
         if (local3_1_meca0017fe3488334.getLeashHolder() == arg0_meca0017fe3488334) {
            if (!this.level().isClientSide()) {
               if (arg0_meca0017fe3488334.hasInfiniteMaterials()) {
                  local3_1_meca0017fe3488334.removeLeash();
               } else {
                  local3_1_meca0017fe3488334.dropLeash();
               }

               this.gameEvent(GameEvent.ENTITY_INTERACT, arg0_meca0017fe3488334);
            }

            return InteractionResult.SUCCESS.withoutItem();
         }

         ItemStack local4_6_meca0017fe3488334 = arg0_meca0017fe3488334.getItemInHand(arg1_meca0017fe3488334);
         if (local4_6_meca0017fe3488334.is(Items.LEAD) && local3_1_meca0017fe3488334.canHaveALeashAttachedToIt()) {
            if (!this.level().isClientSide()) {
               local3_1_meca0017fe3488334.setLeashedTo(arg0_meca0017fe3488334, true);
            }

            local4_6_meca0017fe3488334.shrink(1);
            return InteractionResult.SUCCESS;
         }
      }

      return InteractionResult.PASS;
   }

   public double lerpTargetY() {
      return this.getY();
   }

   public boolean canSprint() {
      return false;
   }

   public void move(MoverType arg0_m97fe57d82b672dfa, Vec3 arg1_m97fe57d82b672dfa) {
      if (this.noPhysics) {
         this.setPos(this.getX() + arg1_m97fe57d82b672dfa.x, this.getY() + arg1_m97fe57d82b672dfa.y, this.getZ() + arg1_m97fe57d82b672dfa.z);
      } else {
         this.wasOnFire = this.isOnFire();
         if (arg0_m97fe57d82b672dfa == MoverType.PISTON) {
            arg1_m97fe57d82b672dfa = this.limitPistonMovement(arg1_m97fe57d82b672dfa);
            if (arg1_m97fe57d82b672dfa.equals(Vec3.ZERO)) {
               return;
            }
         }

         ProfilerFiller local3_3_m97fe57d82b672dfa = Profiler.get();
         local3_3_m97fe57d82b672dfa.push("move");
         if (this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7) {
            arg1_m97fe57d82b672dfa = arg1_m97fe57d82b672dfa.multiply(this.stuckSpeedMultiplier);
            this.stuckSpeedMultiplier = Vec3.ZERO;
            this.setDeltaMovement(Vec3.ZERO);
         }

         arg1_m97fe57d82b672dfa = this.maybeBackOffFromEdge(arg1_m97fe57d82b672dfa, arg0_m97fe57d82b672dfa);
         Vec3 local5_6_m97fe57d82b672dfa = this.position().add(arg1_m97fe57d82b672dfa);
         Vec3 local6_7_m97fe57d82b672dfa = this.position();
         Vec3 local7_8_m97fe57d82b672dfa = this.collide(arg1_m97fe57d82b672dfa);
         double local8_9_m97fe57d82b672dfa = local7_8_m97fe57d82b672dfa.lengthSqr();
         boolean local10_12_m97fe57d82b672dfa = !Mth.equal(arg1_m97fe57d82b672dfa.y, local7_8_m97fe57d82b672dfa.y);
         boolean local11_16_m97fe57d82b672dfa = !Mth.equal(arg1_m97fe57d82b672dfa.x, local7_8_m97fe57d82b672dfa.x)
            || !Mth.equal(arg1_m97fe57d82b672dfa.z, local7_8_m97fe57d82b672dfa.z);
         boolean local12_19_m97fe57d82b672dfa = local10_12_m97fe57d82b672dfa && arg1_m97fe57d82b672dfa.y < 0.0;
         boolean local13_20_m97fe57d82b672dfa = false;
         boolean local14_21_m97fe57d82b672dfa = false;
         if (this instanceof LocalPlayer) {
            AABB local15_22_m97fe57d82b672dfa = this.getBoundingBox();
            PlayerMoveEvent local16_23_m97fe57d82b672dfa = new PlayerMoveEvent(
               local6_7_m97fe57d82b672dfa,
               local5_6_m97fe57d82b672dfa,
               arg1_m97fe57d82b672dfa,
               local12_19_m97fe57d82b672dfa,
               local15_22_m97fe57d82b672dfa,
               local14_21_m97fe57d82b672dfa,
               local13_20_m97fe57d82b672dfa,
               local11_16_m97fe57d82b672dfa,
               local10_12_m97fe57d82b672dfa
            );
            BritvaClient.getInstance().getEventBus().post(local16_23_m97fe57d82b672dfa);
            arg1_m97fe57d82b672dfa = local16_23_m97fe57d82b672dfa.getMovement();
            local14_21_m97fe57d82b672dfa = local16_23_m97fe57d82b672dfa.isIgnoreHorizontalCollisions();
            local13_20_m97fe57d82b672dfa = local16_23_m97fe57d82b672dfa.isIgnoreVerticalCollisions();
         }

         Vec3 local15_25_m97fe57d82b672dfa = this.collide(arg1_m97fe57d82b672dfa, local14_21_m97fe57d82b672dfa, local13_20_m97fe57d82b672dfa);
         if (local8_9_m97fe57d82b672dfa > 1.0E-7 || arg1_m97fe57d82b672dfa.lengthSqr() - local8_9_m97fe57d82b672dfa < 1.0E-7) {
            if (this.fallDistance != 0.0F && local8_9_m97fe57d82b672dfa >= 1.0) {
               BlockHitResult local16_27_m97fe57d82b672dfa = this.level()
                  .clip(
                     new ClipContext(
                        this.position(),
                        this.position().add(local15_25_m97fe57d82b672dfa),
                        ClipContext.Block.FALLDAMAGE_RESETTING,
                        ClipContext.Fluid.WATER,
                        this
                     )
                  );
               if (local16_27_m97fe57d82b672dfa.getType() != HitResult.Type.MISS) {
                  this.resetFallDistance();
               }
            }

            this.setPos(
               this.getX() + local15_25_m97fe57d82b672dfa.x, this.getY() + local15_25_m97fe57d82b672dfa.y, this.getZ() + local15_25_m97fe57d82b672dfa.z
            );
         }

         local3_3_m97fe57d82b672dfa.pop();
         local3_3_m97fe57d82b672dfa.push("rest");
         boolean local16_32_m97fe57d82b672dfa = !Mth.equal(arg1_m97fe57d82b672dfa.x, local15_25_m97fe57d82b672dfa.x);
         boolean local17_35_m97fe57d82b672dfa = !Mth.equal(arg1_m97fe57d82b672dfa.z, local15_25_m97fe57d82b672dfa.z);
         this.horizontalCollision = local16_32_m97fe57d82b672dfa || local17_35_m97fe57d82b672dfa;
         if (Math.abs(arg1_m97fe57d82b672dfa.y) > 0.0 || this.isControlledByOrIsLocalPlayer()) {
            this.verticalCollision = arg1_m97fe57d82b672dfa.y != local15_25_m97fe57d82b672dfa.y;
            this.verticalCollisionBelow = this.verticalCollision && arg1_m97fe57d82b672dfa.y < 0.0;
            this.setOnGroundWithMovement(this.verticalCollisionBelow, this.horizontalCollision, local15_25_m97fe57d82b672dfa);
         }

         if (this.horizontalCollision) {
            this.minorHorizontalCollision = this.isHorizontalCollisionMinor(local15_25_m97fe57d82b672dfa);
         } else {
            this.minorHorizontalCollision = false;
         }

         BlockPos local18_47_m97fe57d82b672dfa = this.getOnPosLegacy();
         BlockState local19_48_m97fe57d82b672dfa = this.level().getBlockState(local18_47_m97fe57d82b672dfa);
         if ((!this.level().isClientSide() || this.isControlledByLocalInstance()) && !this.isControlledByClient()) {
            this.checkFallDamage(local15_25_m97fe57d82b672dfa.y, this.onGround(), local19_48_m97fe57d82b672dfa, local18_47_m97fe57d82b672dfa);
         }

         if (this.isRemoved()) {
            local3_3_m97fe57d82b672dfa.pop();
         } else {
            if (this.horizontalCollision) {
               Vec3 local20_52_m97fe57d82b672dfa = this.getDeltaMovement();
               this.setDeltaMovement(
                  local16_32_m97fe57d82b672dfa ? 0.0 : local20_52_m97fe57d82b672dfa.x,
                  local20_52_m97fe57d82b672dfa.y,
                  local17_35_m97fe57d82b672dfa ? 0.0 : local20_52_m97fe57d82b672dfa.z
               );
            }

            if (this.isControlledByLocalInstance()) {
               Block local20_58_m97fe57d82b672dfa = local19_48_m97fe57d82b672dfa.getBlock();
               if (arg1_m97fe57d82b672dfa.y != local15_25_m97fe57d82b672dfa.y) {
                  local20_58_m97fe57d82b672dfa.updateEntityMovementAfterFallOn(this.level(), this);
               }
            }

            if (!this.level().isClientSide() || this.isControlledByLocalInstance()) {
               Entity.MovementEmission local20_61_m97fe57d82b672dfa = this.getMovementEmission();
               if (local20_61_m97fe57d82b672dfa.emitsAnything() && !this.isPassenger()) {
                  this.applyMovementEmissionAndPlaySound(
                     local20_61_m97fe57d82b672dfa, local15_25_m97fe57d82b672dfa, local18_47_m97fe57d82b672dfa, local19_48_m97fe57d82b672dfa
                  );
               }
            }

            float local20_63_m97fe57d82b672dfa = this.getBlockSpeedFactor();
            this.setDeltaMovement(this.getDeltaMovement().multiply(local20_63_m97fe57d82b672dfa, 1.0, local20_63_m97fe57d82b672dfa));
            local3_3_m97fe57d82b672dfa.pop();
         }
      }
   }

   public float getViewYRot(float arg0_mfd302cbef6684c1e) {
      return this.getYRot(arg0_mfd302cbef6684c1e);
   }

   public boolean dismountsUnderwater() {
      return this.getType().is(EntityTypeTags.DISMOUNTS_UNDERWATER);
   }

   protected BlockPos getPrimaryStepSoundBlockPos(BlockPos arg0_mfddd3ec0b10cd784) {
      BlockPos local2_1_mfddd3ec0b10cd784 = arg0_mfddd3ec0b10cd784.above();
      BlockState local3_2_mfddd3ec0b10cd784 = this.level().getBlockState(local2_1_mfddd3ec0b10cd784);
      return !local3_2_mfddd3ec0b10cd784.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) && !local3_2_mfddd3ec0b10cd784.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)
         ? arg0_mfddd3ec0b10cd784
         : local2_1_mfddd3ec0b10cd784;
   }

   public boolean canControlVehicle() {
      return !this.getType().is(EntityTypeTags.NON_CONTROLLING_RIDER);
   }

   public boolean isInLiquid() {
      return this.isInWaterOrBubble() || this.isInLava();
   }

   public final Vec3 getPosition(float arg0_m67533ceef887d09b) {
      double local2_1_m67533ceef887d09b = Mth.lerp(arg0_m67533ceef887d09b, this.xo, this.getX());
      double local4_2_m67533ceef887d09b = Mth.lerp(arg0_m67533ceef887d09b, this.yo, this.getY());
      double local6_3_m67533ceef887d09b = Mth.lerp(arg0_m67533ceef887d09b, this.zo, this.getZ());
      return new Vec3(local2_1_m67533ceef887d09b, local4_2_m67533ceef887d09b, local6_3_m67533ceef887d09b);
   }

   public void turn(double arg0_m880fbb4321357339, double arg1_m880fbb4321357339) {
      float local5_1_m880fbb4321357339 = (float)arg1_m880fbb4321357339 * 0.15F;
      float local6_2_m880fbb4321357339 = (float)arg0_m880fbb4321357339 * 0.15F;
      EntityTurnEvent local7_3_m880fbb4321357339 = new EntityTurnEvent(local6_2_m880fbb4321357339, local5_1_m880fbb4321357339);
      BritvaClient.getInstance().getEventBus().post(local7_3_m880fbb4321357339);
      this.setXRot(this.getXRot() + local5_1_m880fbb4321357339);
      this.setYRot(this.getYRot() + local6_2_m880fbb4321357339);
      this.setXRot(Mth.clamp(this.getXRot(), -90.0F, 90.0F));
      this.xRotO += local5_1_m880fbb4321357339;
      this.yRotO += local6_2_m880fbb4321357339;
      this.xRotO = Mth.clamp(this.xRotO, -90.0F, 90.0F);
      if (this.vehicle != null) {
         this.vehicle.onPassengerTurned(this);
      }
   }

   protected void checkSupportingBlock(boolean arg0_m59d520a51bc5cfb4, @Nullable Vec3 arg1_m59d520a51bc5cfb4) {
      if (arg0_m59d520a51bc5cfb4) {
         AABB local3_1_m59d520a51bc5cfb4 = this.getBoundingBox();
         AABB local4_2_m59d520a51bc5cfb4 = new AABB(
            local3_1_m59d520a51bc5cfb4.minX,
            local3_1_m59d520a51bc5cfb4.minY - 1.0E-6,
            local3_1_m59d520a51bc5cfb4.minZ,
            local3_1_m59d520a51bc5cfb4.maxX,
            local3_1_m59d520a51bc5cfb4.minY,
            local3_1_m59d520a51bc5cfb4.maxZ
         );
         Optional<BlockPos> local5_3_m59d520a51bc5cfb4 = this.level.findSupportingBlock(this, local4_2_m59d520a51bc5cfb4);
         if (local5_3_m59d520a51bc5cfb4.isPresent() || this.onGroundNoBlocks) {
            this.mainSupportingBlockPos = local5_3_m59d520a51bc5cfb4;
         } else if (arg1_m59d520a51bc5cfb4 != null) {
            AABB local6_6_m59d520a51bc5cfb4 = local4_2_m59d520a51bc5cfb4.move(-arg1_m59d520a51bc5cfb4.x, 0.0, -arg1_m59d520a51bc5cfb4.z);
            local5_3_m59d520a51bc5cfb4 = this.level.findSupportingBlock(this, local6_6_m59d520a51bc5cfb4);
            this.mainSupportingBlockPos = local5_3_m59d520a51bc5cfb4;
         }

         this.onGroundNoBlocks = local5_3_m59d520a51bc5cfb4.isEmpty();
      } else {
         this.onGroundNoBlocks = false;
         if (this.mainSupportingBlockPos.isPresent()) {
            this.mainSupportingBlockPos = Optional.empty();
         }
      }
   }

   protected float getBlockJumpFactor() {
      float local1_1_m0a012821c845c0bc = this.level().getBlockState(this.blockPosition()).getBlock().getJumpFactor();
      float local2_2_m0a012821c845c0bc = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getJumpFactor();
      return local1_1_m0a012821c845c0bc == 1.0 ? local2_2_m0a012821c845c0bc : local1_1_m0a012821c845c0bc;
   }

   @Nullable
   @Override
   public Component getCustomName() {
      return this.entityData.get(DATA_CUSTOM_NAME).orElse(null);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mbb36f50d06435596) {
      if (DATA_POSE.equals(arg0_mbb36f50d06435596)) {
         this.refreshDimensions();
      }
   }

   public boolean teleportTo(
      ServerLevel arg0_mf6c6ede0cd3093fb,
      double arg1_mf6c6ede0cd3093fb,
      double arg2_mf6c6ede0cd3093fb,
      double arg3_mf6c6ede0cd3093fb,
      Set<Relative> arg4_mf6c6ede0cd3093fb,
      float arg5_mf6c6ede0cd3093fb,
      float arg6_mf6c6ede0cd3093fb,
      boolean arg7_mf6c6ede0cd3093fb
   ) {
      float local12_1_mf6c6ede0cd3093fb = Mth.clamp(arg6_mf6c6ede0cd3093fb, -90.0F, 90.0F);
      Entity local13_2_mf6c6ede0cd3093fb = this.teleport(
         new TeleportTransition(
            arg0_mf6c6ede0cd3093fb,
            new Vec3(arg1_mf6c6ede0cd3093fb, arg2_mf6c6ede0cd3093fb, arg3_mf6c6ede0cd3093fb),
            Vec3.ZERO,
            arg5_mf6c6ede0cd3093fb,
            local12_1_mf6c6ede0cd3093fb,
            arg4_mf6c6ede0cd3093fb,
            TeleportTransition.DO_NOTHING
         )
      );
      return local13_2_mf6c6ede0cd3093fb != null;
   }

   public boolean hasExactlyOnePlayerPassenger() {
      return this.countPlayerPassengers() == 1;
   }

   @Override
   public final AABB getBoundingBox() {
      return this.bb;
   }

   public double lerpTargetX() {
      return this.getX();
   }

   public float getXRot() {
      return this.xRot;
   }

   private void playAmethystStepSound() {
      this.crystalSoundIntensity = this.crystalSoundIntensity * (float)Math.pow(0.997, this.tickCount - this.lastCrystalSoundPlayTick);
      this.crystalSoundIntensity = Math.min(1.0F, this.crystalSoundIntensity + 0.07F);
      float local1_1_mea75a3e3abb0f1a7 = 0.5F + this.crystalSoundIntensity * this.random.nextFloat() * 1.2F;
      float local2_2_mea75a3e3abb0f1a7 = 0.1F + this.crystalSoundIntensity * 1.2F;
      this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, local2_2_mea75a3e3abb0f1a7, local1_1_mea75a3e3abb0f1a7);
      this.lastCrystalSoundPlayTick = this.tickCount;
   }

   public boolean touchingUnloadedChunk() {
      AABB local1_1_m864839a2f78316cc = this.getBoundingBox().inflate(1.0);
      int local2_2_m864839a2f78316cc = Mth.floor(local1_1_m864839a2f78316cc.minX);
      int local3_3_m864839a2f78316cc = Mth.ceil(local1_1_m864839a2f78316cc.maxX);
      int local4_4_m864839a2f78316cc = Mth.floor(local1_1_m864839a2f78316cc.minZ);
      int local5_5_m864839a2f78316cc = Mth.ceil(local1_1_m864839a2f78316cc.maxZ);
      return !this.level().hasChunksAt(local2_2_m864839a2f78316cc, local4_4_m864839a2f78316cc, local3_3_m864839a2f78316cc, local5_5_m864839a2f78316cc);
   }

   public Vec3 getRelativePortalPosition(Direction.Axis arg0_md8a34796ba33e349, BlockUtil.FoundRectangle arg1_md8a34796ba33e349) {
      return PortalShape.getRelativePosition(arg1_md8a34796ba33e349, arg0_md8a34796ba33e349, this.position(), this.getDimensions(this.getPose()));
   }

   public boolean startRiding(Entity arg0_ma7fbdb61925255d0, boolean arg1_ma7fbdb61925255d0) {
      if (arg0_ma7fbdb61925255d0 == this.vehicle) {
         return false;
      }

      if (!arg0_ma7fbdb61925255d0.couldAcceptPassenger()) {
         return false;
      }

      if (!this.level().isClientSide() && !arg0_ma7fbdb61925255d0.type.canSerialize()) {
         return false;
      }

      for (Entity local3_4_ma7fbdb61925255d0 = arg0_ma7fbdb61925255d0;
         local3_4_ma7fbdb61925255d0.vehicle != null;
         local3_4_ma7fbdb61925255d0 = local3_4_ma7fbdb61925255d0.vehicle
      ) {
         if (local3_4_ma7fbdb61925255d0.vehicle == this) {
            return false;
         }
      }

      if (arg1_ma7fbdb61925255d0 || this.canRide(arg0_ma7fbdb61925255d0) && arg0_ma7fbdb61925255d0.canAddPassenger(this)) {
         if (this.isPassenger()) {
            this.stopRiding();
         }

         this.setPose(Pose.STANDING);
         this.vehicle = arg0_ma7fbdb61925255d0;
         this.vehicle.addPassenger(this);
         arg0_ma7fbdb61925255d0.getIndirectPassengersStream()
            .filter(arg0_md298a284a4ee9eb9 -> arg0_md298a284a4ee9eb9 instanceof ServerPlayer)
            .forEach(arg0_m63472e12b103a230 -> CriteriaTriggers.START_RIDING_TRIGGER.trigger((ServerPlayer)arg0_m63472e12b103a230));
         return true;
      } else {
         return false;
      }
   }

   private void setOldRot(float arg0_mf0231cd083e6c74a, float arg1_mf0231cd083e6c74a) {
      this.yRotO = arg0_mf0231cd083e6c74a;
      this.xRotO = arg1_mf0231cd083e6c74a;
   }

   private void sendTeleportTransitionToRidingPlayers(TeleportTransition arg0_mec70ceca09f6e241) {
      Entity local2_1_mec70ceca09f6e241 = this.getControllingPassenger();

      for (Entity local4_3_mec70ceca09f6e241 : this.getIndirectPassengers()) {
         if (local4_3_mec70ceca09f6e241 instanceof ServerPlayer local5_4_mec70ceca09f6e241) {
            if (local2_1_mec70ceca09f6e241 != null && local5_4_mec70ceca09f6e241.getId() == local2_1_mec70ceca09f6e241.getId()) {
               local5_4_mec70ceca09f6e241.connection
                  .send(
                     ClientboundTeleportEntityPacket.teleport(
                        this.getId(), PositionMoveRotation.of(arg0_mec70ceca09f6e241), arg0_mec70ceca09f6e241.relatives(), this.onGround
                     )
                  );
            } else {
               local5_4_mec70ceca09f6e241.connection
                  .send(ClientboundTeleportEntityPacket.teleport(this.getId(), PositionMoveRotation.of(this), Set.of(), this.onGround));
            }
         }
      }
   }

   public final double getY() {
      return this.position.y;
   }

   public boolean saveAsPassenger(CompoundTag arg0_m56de937b4dbc7a0b) {
      if (this.removalReason != null && !this.removalReason.shouldSave()) {
         return false;
      }

      String local2_2_m56de937b4dbc7a0b = this.getEncodeId();
      if (local2_2_m56de937b4dbc7a0b == null) {
         return false;
      }

      arg0_m56de937b4dbc7a0b.putString("id", local2_2_m56de937b4dbc7a0b);
      this.saveWithoutId(arg0_m56de937b4dbc7a0b);
      return true;
   }

   @Deprecated
   public BlockPos getOnPosLegacy() {
      return this.getOnPos(0.2F);
   }

   public boolean isSuppressingBounce() {
      return this.isShiftKeyDown();
   }

   public final boolean hasGlowingTag() {
      return this.hasGlowingTag;
   }

   public boolean canTeleport(Level arg0_md984d7ebbca7e17b, Level arg1_md984d7ebbca7e17b) {
      if (arg0_md984d7ebbca7e17b.dimension() == Level.END && arg1_md984d7ebbca7e17b.dimension() == Level.OVERWORLD) {
         for (Entity local4_2_md984d7ebbca7e17b : this.getPassengers()) {
            if (local4_2_md984d7ebbca7e17b instanceof ServerPlayer local5_3_md984d7ebbca7e17b && !local5_3_md984d7ebbca7e17b.seenCredits) {
               return false;
            }
         }
      }

      return true;
   }

   public void setId(int arg0_m627c8696bd9ddc77) {
      this.id = arg0_m627c8696bd9ddc77;
   }

   public BlockState getBlockStateOn() {
      return this.level().getBlockState(this.getOnPos());
   }

   public void removeVehicle() {
      if (this.vehicle != null) {
         Entity local1_1_m7b26f6167c37667d = this.vehicle;
         this.vehicle = null;
         local1_1_m7b26f6167c37667d.removePassenger(this);
      }
   }

   public void updateSwimming() {
      if (this.isSwimming()) {
         this.setSwimming(this.isSprinting() && this.isInWater() && !this.isPassenger());
      } else {
         this.setSwimming(
            this.isSprinting() && this.isUnderWater() && !this.isPassenger() && this.level().getFluidState(this.blockPosition).is(FluidTags.WATER)
         );
      }
   }

   public final void setBoundingBox(AABB arg0_m201cd5f67edd8433) {
      this.bb = arg0_m201cd5f67edd8433;
   }

   @Deprecated
   public float getLightLevelDependentMagicValue() {
      return this.level().hasChunkAt(this.getBlockX(), this.getBlockZ())
         ? this.level().getLightLevelDependentMagicValue(BlockPos.containing(this.getX(), this.getEyeY(), this.getZ()))
         : 0.0F;
   }

   @Override
   public int hashCode() {
      return this.id;
   }

   public void awardKillScore(Entity arg0_m0377eb18a15b504f, DamageSource arg1_m0377eb18a15b504f) {
      if (arg0_m0377eb18a15b504f instanceof ServerPlayer) {
         CriteriaTriggers.ENTITY_KILLED_PLAYER.trigger((ServerPlayer)arg0_m0377eb18a15b504f, this, arg1_m0377eb18a15b504f);
      }
   }

   protected void playStepSound(BlockPos arg0_md157bb8f139440ae, BlockState arg1_md157bb8f139440ae) {
      SoundType local3_1_md157bb8f139440ae = arg1_md157bb8f139440ae.getSoundType();
      this.playSound(local3_1_md157bb8f139440ae.getStepSound(), local3_1_md157bb8f139440ae.getVolume() * 0.15F, local3_1_md157bb8f139440ae.getPitch());
   }

   public void recreateFromPacket(ClientboundAddEntityPacket arg0_m41583b899fafa5a6) {
      int local2_1_m41583b899fafa5a6 = arg0_m41583b899fafa5a6.getId();
      double local3_2_m41583b899fafa5a6 = arg0_m41583b899fafa5a6.getX();
      double local5_3_m41583b899fafa5a6 = arg0_m41583b899fafa5a6.getY();
      double local7_4_m41583b899fafa5a6 = arg0_m41583b899fafa5a6.getZ();
      this.syncPacketPositionCodec(local3_2_m41583b899fafa5a6, local5_3_m41583b899fafa5a6, local7_4_m41583b899fafa5a6);
      this.moveTo(
         local3_2_m41583b899fafa5a6, local5_3_m41583b899fafa5a6, local7_4_m41583b899fafa5a6, arg0_m41583b899fafa5a6.getYRot(), arg0_m41583b899fafa5a6.getXRot()
      );
      this.setId(local2_1_m41583b899fafa5a6);
      this.setUUID(arg0_m41583b899fafa5a6.getUUID());
   }

   public final void setPosRaw(double arg0_m4d9de8ed743feac9, double arg1_m4d9de8ed743feac9, double arg2_m4d9de8ed743feac9) {
      if (this.position.x != arg0_m4d9de8ed743feac9 || this.position.y != arg1_m4d9de8ed743feac9 || this.position.z != arg2_m4d9de8ed743feac9) {
         this.position = new Vec3(arg0_m4d9de8ed743feac9, arg1_m4d9de8ed743feac9, arg2_m4d9de8ed743feac9);
         int local7_2_m4d9de8ed743feac9 = Mth.floor(arg0_m4d9de8ed743feac9);
         int local8_3_m4d9de8ed743feac9 = Mth.floor(arg1_m4d9de8ed743feac9);
         int local9_4_m4d9de8ed743feac9 = Mth.floor(arg2_m4d9de8ed743feac9);
         if (local7_2_m4d9de8ed743feac9 != this.blockPosition.getX()
            || local8_3_m4d9de8ed743feac9 != this.blockPosition.getY()
            || local9_4_m4d9de8ed743feac9 != this.blockPosition.getZ()) {
            this.blockPosition = new BlockPos(local7_2_m4d9de8ed743feac9, local8_3_m4d9de8ed743feac9, local9_4_m4d9de8ed743feac9);
            this.inBlockState = null;
            if (SectionPos.blockToSectionCoord(local7_2_m4d9de8ed743feac9) != this.chunkPosition.x
               || SectionPos.blockToSectionCoord(local9_4_m4d9de8ed743feac9) != this.chunkPosition.z) {
               this.chunkPosition = new ChunkPos(this.blockPosition);
            }
         }

         this.levelCallback.onMove();
      }
   }

   @Override
   public boolean equals(Object arg0_m95119a19c2f9f159) {
      return arg0_m95119a19c2f9f159 instanceof Entity ? ((Entity)arg0_m95119a19c2f9f159).id == this.id : false;
   }

   public void setPortalCooldown() {
      this.portalCooldown = this.getDimensionChangingDelay();
   }

   public BlockPos getOnPos() {
      return this.getOnPos(1.0E-5F);
   }

   public final int getBlockX() {
      return this.blockPosition.getX();
   }

   public void fillCrashReportCategory(CrashReportCategory arg0_m92543ebc941b26b6) {
      arg0_m92543ebc941b26b6.setDetail("Entity Type", () -> EntityType.getKey(this.getType()) + " (" + this.getClass().getCanonicalName() + ")");
      arg0_m92543ebc941b26b6.setDetail("Entity ID", this.id);
      arg0_m92543ebc941b26b6.setDetail("Entity Name", () -> this.getName().getString());
      arg0_m92543ebc941b26b6.setDetail("Entity's Exact location", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()));
      arg0_m92543ebc941b26b6.setDetail(
         "Entity's Block location", CrashReportCategory.formatLocation(this.level(), Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()))
      );
      Vec3 local2_1_m92543ebc941b26b6 = this.getDeltaMovement();
      arg0_m92543ebc941b26b6.setDetail(
         "Entity's Momentum",
         String.format(Locale.ROOT, "%.2f, %.2f, %.2f", local2_1_m92543ebc941b26b6.x, local2_1_m92543ebc941b26b6.y, local2_1_m92543ebc941b26b6.z)
      );
      arg0_m92543ebc941b26b6.setDetail("Entity's Passengers", () -> this.getPassengers().toString());
      arg0_m92543ebc941b26b6.setDetail("Entity's Vehicle", () -> String.valueOf(this.getVehicle()));
   }

   public final Vec3 getViewVector(float arg0_m5c475fd301d42ce0) {
      return this.calculateViewVector(this.getViewXRot(arg0_m5c475fd301d42ce0), this.getViewYRot(arg0_m5c475fd301d42ce0));
   }

   public float getYHeadRot() {
      return 0.0F;
   }

   public InteractionResult interactAt(Player arg0_m634a33cc3e67a3cb, Vec3 arg1_m634a33cc3e67a3cb, InteractionHand arg2_m634a33cc3e67a3cb) {
      return InteractionResult.PASS;
   }

   public void lerpMotion(double arg0_mfb007563d1561bf1, double arg1_mfb007563d1561bf1, double arg2_mfb007563d1561bf1) {
      this.setDeltaMovement(arg0_mfb007563d1561bf1, arg1_mfb007563d1561bf1, arg2_mfb007563d1561bf1);
   }

   public Vec3 getVehicleAttachmentPoint(Entity arg0_mba2ebeff1d44a357) {
      return this.getAttachments().get(EntityAttachment.VEHICLE, 0, this.yRot);
   }

   public void setSprinting(boolean arg0_m4126b89937597070) {
      this.setSharedFlag(3, arg0_m4126b89937597070);
   }

   public boolean hurtClient(DamageSource arg0_md9fa51eb86ea7ddc) {
      return false;
   }

   public Vec3 getRopeHoldPosition(float arg0_m01f46dded149e469) {
      return this.getPosition(arg0_m01f46dded149e469).add(0.0, this.eyeHeight * 0.7, 0.0);
   }

   protected void doWaterSplashEffect() {
      Entity local1_1_mdf009079b325ff98 = Objects.requireNonNullElse(this.getControllingPassenger(), this);
      float local2_4_mdf009079b325ff98 = local1_1_mdf009079b325ff98 == this ? 0.2F : 0.9F;
      Vec3 local3_5_mdf009079b325ff98 = local1_1_mdf009079b325ff98.getDeltaMovement();
      float local4_6_mdf009079b325ff98 = Math.min(
         1.0F,
         (float)Math.sqrt(
               local3_5_mdf009079b325ff98.x * local3_5_mdf009079b325ff98.x * 0.2F
                  + local3_5_mdf009079b325ff98.y * local3_5_mdf009079b325ff98.y
                  + local3_5_mdf009079b325ff98.z * local3_5_mdf009079b325ff98.z * 0.2F
            )
            * local2_4_mdf009079b325ff98
      );
      if (local4_6_mdf009079b325ff98 < 0.25F) {
         this.playSound(this.getSwimSplashSound(), local4_6_mdf009079b325ff98, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
      } else {
         this.playSound(this.getSwimHighSpeedSplashSound(), local4_6_mdf009079b325ff98, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
      }

      float local5_9_mdf009079b325ff98 = Mth.floor(this.getY());

      for (int local6_10_mdf009079b325ff98 = 0; local6_10_mdf009079b325ff98 < 1.0F + this.dimensions.width() * 20.0F; local6_10_mdf009079b325ff98++) {
         double local7_11_mdf009079b325ff98 = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
         double local9_12_mdf009079b325ff98 = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
         this.level()
            .addParticle(
               ParticleTypes.BUBBLE,
               this.getX() + local7_11_mdf009079b325ff98,
               local5_9_mdf009079b325ff98 + 1.0F,
               this.getZ() + local9_12_mdf009079b325ff98,
               local3_5_mdf009079b325ff98.x,
               local3_5_mdf009079b325ff98.y - this.random.nextDouble() * 0.2F,
               local3_5_mdf009079b325ff98.z
            );
      }

      for (int local6_15_mdf009079b325ff98 = 0; local6_15_mdf009079b325ff98 < 1.0F + this.dimensions.width() * 20.0F; local6_15_mdf009079b325ff98++) {
         double local7_16_mdf009079b325ff98 = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
         double local9_17_mdf009079b325ff98 = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
         this.level()
            .addParticle(
               ParticleTypes.SPLASH,
               this.getX() + local7_16_mdf009079b325ff98,
               local5_9_mdf009079b325ff98 + 1.0F,
               this.getZ() + local9_17_mdf009079b325ff98,
               local3_5_mdf009079b325ff98.x,
               local3_5_mdf009079b325ff98.y,
               local3_5_mdf009079b325ff98.z
            );
      }

      this.gameEvent(GameEvent.SPLASH);
   }

   public boolean isOnRails() {
      return false;
   }

   private Vec3 collide(Vec3 arg0_m2515aae783d0b077) {
      AABB local2_1_m2515aae783d0b077 = this.getBoundingBox();
      List<VoxelShape> local3_2_m2515aae783d0b077 = this.level().getEntityCollisions(this, local2_1_m2515aae783d0b077.expandTowards(arg0_m2515aae783d0b077));
      Vec3 local4_5_m2515aae783d0b077 = arg0_m2515aae783d0b077.lengthSqr() == 0.0
         ? arg0_m2515aae783d0b077
         : collideBoundingBox(this, arg0_m2515aae783d0b077, local2_1_m2515aae783d0b077, this.level(), local3_2_m2515aae783d0b077);
      boolean local5_8_m2515aae783d0b077 = arg0_m2515aae783d0b077.x != local4_5_m2515aae783d0b077.x;
      boolean local6_11_m2515aae783d0b077 = arg0_m2515aae783d0b077.y != local4_5_m2515aae783d0b077.y;
      boolean local7_14_m2515aae783d0b077 = arg0_m2515aae783d0b077.z != local4_5_m2515aae783d0b077.z;
      boolean local8_17_m2515aae783d0b077 = local6_11_m2515aae783d0b077 && arg0_m2515aae783d0b077.y < 0.0;
      if (this.maxUpStep() > 0.0F && (local8_17_m2515aae783d0b077 || this.onGround()) && (local5_8_m2515aae783d0b077 || local7_14_m2515aae783d0b077)) {
         AABB local9_22_m2515aae783d0b077 = local8_17_m2515aae783d0b077
            ? local2_1_m2515aae783d0b077.move(0.0, local4_5_m2515aae783d0b077.y, 0.0)
            : local2_1_m2515aae783d0b077;
         AABB local10_23_m2515aae783d0b077 = local9_22_m2515aae783d0b077.expandTowards(arg0_m2515aae783d0b077.x, this.maxUpStep(), arg0_m2515aae783d0b077.z);
         if (!local8_17_m2515aae783d0b077) {
            local10_23_m2515aae783d0b077 = local10_23_m2515aae783d0b077.expandTowards(0.0, -1.0E-5F, 0.0);
         }

         List<VoxelShape> local11_25_m2515aae783d0b077 = collectColliders(this, this.level, local3_2_m2515aae783d0b077, local10_23_m2515aae783d0b077);
         float local12_26_m2515aae783d0b077 = (float)local4_5_m2515aae783d0b077.y;
         float[] local13_27_m2515aae783d0b077 = collectCandidateStepUpHeights(
            local9_22_m2515aae783d0b077, local11_25_m2515aae783d0b077, this.maxUpStep(), local12_26_m2515aae783d0b077
         );

         for (float local17_29_m2515aae783d0b077 : local13_27_m2515aae783d0b077) {
            Vec3 local18_30_m2515aae783d0b077 = collideWithShapes(
               new Vec3(arg0_m2515aae783d0b077.x, local17_29_m2515aae783d0b077, arg0_m2515aae783d0b077.z),
               local9_22_m2515aae783d0b077,
               local11_25_m2515aae783d0b077
            );
            if (local18_30_m2515aae783d0b077.horizontalDistanceSqr() > local4_5_m2515aae783d0b077.horizontalDistanceSqr()) {
               double local19_31_m2515aae783d0b077 = local2_1_m2515aae783d0b077.minY - local9_22_m2515aae783d0b077.minY;
               return local18_30_m2515aae783d0b077.add(0.0, -local19_31_m2515aae783d0b077, 0.0);
            }
         }
      }

      return local4_5_m2515aae783d0b077;
   }

   public int getTicksRequiredToFreeze() {
      return 140;
   }

   public boolean killedEntity(ServerLevel arg0_m4da8b6e93367a476, LivingEntity arg1_m4da8b6e93367a476) {
      return true;
   }

   public Pose getPose() {
      return this.entityData.get(DATA_POSE);
   }

   public static Vec3 collideBoundingBox(
      @Nullable Entity arg0_m8378a947c653998a,
      Vec3 arg1_m8378a947c653998a,
      AABB arg2_m8378a947c653998a,
      Level arg3_m8378a947c653998a,
      List<VoxelShape> arg4_m8378a947c653998a,
      boolean arg5_m8378a947c653998a,
      boolean arg6_m8378a947c653998a
   ) {
      List<VoxelShape> local7_1_m8378a947c653998a = collectColliders(
         arg0_m8378a947c653998a, arg3_m8378a947c653998a, arg4_m8378a947c653998a, arg2_m8378a947c653998a.expandTowards(arg1_m8378a947c653998a)
      );
      return collideWithShapes(arg1_m8378a947c653998a, arg2_m8378a947c653998a, local7_1_m8378a947c653998a, arg5_m8378a947c653998a, arg6_m8378a947c653998a);
   }

   public void onPassengerTurned(Entity arg0_m2ead999cfadbd12c) {
   }

   public void setXRot(float arg0_m0aa41d286f5a41a8) {
      if (!Float.isFinite(arg0_m0aa41d286f5a41a8)) {
         Util.logAndPauseIfInIde("Invalid entity rotation: " + arg0_m0aa41d286f5a41a8 + ", discarding.");
      } else {
         this.xRot = Math.clamp(arg0_m0aa41d286f5a41a8 % 360.0F, -90.0F, 90.0F);
      }
   }

   public void makeStuckInBlock(BlockState arg0_md00ebb51047a4104, Vec3 arg1_md00ebb51047a4104) {
      this.resetFallDistance();
      this.stuckSpeedMultiplier = arg1_md00ebb51047a4104;
   }

   public void setSilent(boolean arg0_m51c9f5b3b5dad824) {
      this.entityData.set(DATA_SILENT, arg0_m51c9f5b3b5dad824);
   }

   public void gameEvent(Holder<GameEvent> arg0_m616578ac0bf8a26a, @Nullable Entity arg1_m616578ac0bf8a26a) {
      this.level().gameEvent(arg1_m616578ac0bf8a26a, arg0_m616578ac0bf8a26a, this.position);
   }

   public double getFluidHeight(TagKey<Fluid> arg0_m71765be0557d5036) {
      return this.fluidHeight.getDouble(arg0_m71765be0557d5036);
   }

   public boolean isSwimming() {
      return this.getSharedFlag(4);
   }

   public float getPreciseBodyRotation(float arg0_m89f6a0e300af0803) {
      return Mth.lerp(arg0_m89f6a0e300af0803, this.yRotO, this.yRot);
   }

   public boolean updateFluidHeightAndDoFluidPushing(TagKey<Fluid> arg0_md91312830139efde, double arg1_md91312830139efde) {
      if (this.touchingUnloadedChunk()) {
         return false;
      }

      AABB local4_2_md91312830139efde = this.getBoundingBox().deflate(0.001);
      int local5_3_md91312830139efde = Mth.floor(local4_2_md91312830139efde.minX);
      int local6_4_md91312830139efde = Mth.ceil(local4_2_md91312830139efde.maxX);
      int local7_5_md91312830139efde = Mth.floor(local4_2_md91312830139efde.minY);
      int local8_6_md91312830139efde = Mth.ceil(local4_2_md91312830139efde.maxY);
      int local9_7_md91312830139efde = Mth.floor(local4_2_md91312830139efde.minZ);
      int local10_8_md91312830139efde = Mth.ceil(local4_2_md91312830139efde.maxZ);
      double local11_9_md91312830139efde = 0.0;
      boolean local13_10_md91312830139efde = this.isPushedByFluid();
      boolean local14_11_md91312830139efde = false;
      Vec3 local15_12_md91312830139efde = Vec3.ZERO;
      int local16_13_md91312830139efde = 0;
      BlockPos.MutableBlockPos local17_14_md91312830139efde = new BlockPos.MutableBlockPos();

      for (int local18_15_md91312830139efde = local5_3_md91312830139efde;
         local18_15_md91312830139efde < local6_4_md91312830139efde;
         local18_15_md91312830139efde++
      ) {
         for (int local19_16_md91312830139efde = local7_5_md91312830139efde;
            local19_16_md91312830139efde < local8_6_md91312830139efde;
            local19_16_md91312830139efde++
         ) {
            for (int local20_17_md91312830139efde = local9_7_md91312830139efde;
               local20_17_md91312830139efde < local10_8_md91312830139efde;
               local20_17_md91312830139efde++
            ) {
               local17_14_md91312830139efde.set(local18_15_md91312830139efde, local19_16_md91312830139efde, local20_17_md91312830139efde);
               FluidState local21_18_md91312830139efde = this.level().getFluidState(local17_14_md91312830139efde);
               if (local21_18_md91312830139efde.is(arg0_md91312830139efde)) {
                  double local22_19_md91312830139efde = local19_16_md91312830139efde
                     + local21_18_md91312830139efde.getHeight(this.level(), local17_14_md91312830139efde);
                  if (local22_19_md91312830139efde >= local4_2_md91312830139efde.minY) {
                     local14_11_md91312830139efde = true;
                     local11_9_md91312830139efde = Math.max(local22_19_md91312830139efde - local4_2_md91312830139efde.minY, local11_9_md91312830139efde);
                     if (local13_10_md91312830139efde) {
                        Vec3 local24_20_md91312830139efde = local21_18_md91312830139efde.getFlow(this.level(), local17_14_md91312830139efde);
                        if (local11_9_md91312830139efde < 0.4) {
                           local24_20_md91312830139efde = local24_20_md91312830139efde.scale(local11_9_md91312830139efde);
                        }

                        local15_12_md91312830139efde = local15_12_md91312830139efde.add(local24_20_md91312830139efde);
                        local16_13_md91312830139efde++;
                     }
                  }
               }
            }
         }
      }

      if (local15_12_md91312830139efde.length() > 0.0) {
         if (local16_13_md91312830139efde > 0) {
            local15_12_md91312830139efde = local15_12_md91312830139efde.scale(1.0 / local16_13_md91312830139efde);
         }

         if (!(this instanceof Player)) {
            local15_12_md91312830139efde = local15_12_md91312830139efde.normalize();
         }

         Vec3 local18_28_md91312830139efde = this.getDeltaMovement();
         local15_12_md91312830139efde = local15_12_md91312830139efde.scale(arg1_md91312830139efde);
         double local19_29_md91312830139efde = 0.003;
         if (Math.abs(local18_28_md91312830139efde.x) < 0.003
            && Math.abs(local18_28_md91312830139efde.z) < 0.003
            && local15_12_md91312830139efde.length() < 0.0045000000000000005) {
            local15_12_md91312830139efde = local15_12_md91312830139efde.normalize().scale(0.0045000000000000005);
         }

         this.setDeltaMovement(this.getDeltaMovement().add(local15_12_md91312830139efde));
      }

      this.fluidHeight.put(arg0_md91312830139efde, local11_9_md91312830139efde);
      return local14_11_md91312830139efde;
   }

   public boolean isNoGravity() {
      return this.entityData.get(DATA_NO_GRAVITY);
   }

   public boolean closerThan(Entity arg0_m26e443b27a62dad4, double arg1_m26e443b27a62dad4, double arg2_m26e443b27a62dad4) {
      double local6_1_m26e443b27a62dad4 = arg0_m26e443b27a62dad4.getX() - this.getX();
      double local8_2_m26e443b27a62dad4 = arg0_m26e443b27a62dad4.getY() - this.getY();
      double local10_3_m26e443b27a62dad4 = arg0_m26e443b27a62dad4.getZ() - this.getZ();
      return Mth.lengthSquared(local6_1_m26e443b27a62dad4, local10_3_m26e443b27a62dad4) < Mth.square(arg1_m26e443b27a62dad4)
         && Mth.square(local8_2_m26e443b27a62dad4) < Mth.square(arg2_m26e443b27a62dad4);
   }

   public void placePortalTicket(BlockPos arg0_m7974ef32c304eb3e) {
      if (this.level() instanceof ServerLevel local2_1_m7974ef32c304eb3e) {
         local2_1_m7974ef32c304eb3e.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(arg0_m7974ef32c304eb3e), 3, arg0_m7974ef32c304eb3e);
      }
   }

   @Override
   public Component getName() {
      Component local1_1_m1256ec468057d592 = this.getCustomName();
      return local1_1_m1256ec468057d592 != null ? removeAction(local1_1_m1256ec468057d592) : this.getTypeName();
   }

   public final void unRide() {
      if (this.isVehicle()) {
         this.ejectPassengers();
      }

      if (this.isPassenger()) {
         this.stopRiding();
      }
   }

   @Nullable
   public ItemEntity spawnAtLocation(ServerLevel arg0_mb1d91e28dce10952, ItemLike arg1_mb1d91e28dce10952) {
      return this.spawnAtLocation(arg0_mb1d91e28dce10952, arg1_mb1d91e28dce10952, 0);
   }

   private void updateFluidOnEyes() {
      this.wasEyeInWater = this.isEyeInFluid(FluidTags.WATER);
      this.fluidOnEyes.clear();
      double local1_1_m5c45584443e71836 = this.getEyeY();
      if (!(
         this.getVehicle() instanceof AbstractBoat local3_2_m5c45584443e71836
            && !local3_2_m5c45584443e71836.isUnderWater()
            && local3_2_m5c45584443e71836.getBoundingBox().maxY >= local1_1_m5c45584443e71836
            && local3_2_m5c45584443e71836.getBoundingBox().minY <= local1_1_m5c45584443e71836
      )) {
         BlockPos local3_4_m5c45584443e71836 = BlockPos.containing(this.getX(), local1_1_m5c45584443e71836, this.getZ());
         FluidState local4_5_m5c45584443e71836 = this.level().getFluidState(local3_4_m5c45584443e71836);
         double local5_6_m5c45584443e71836 = local3_4_m5c45584443e71836.getY() + local4_5_m5c45584443e71836.getHeight(this.level(), local3_4_m5c45584443e71836);
         if (local5_6_m5c45584443e71836 > local1_1_m5c45584443e71836) {
            local4_5_m5c45584443e71836.getTags().forEach(this.fluidOnEyes::add);
         }
      }
   }

   public int getPortalCooldown() {
      return this.portalCooldown;
   }

   protected void markHurt() {
      this.hurtMarked = true;
   }

   private static float[] collectCandidateStepUpHeights(
      AABB arg0_m11879cce048b84a2, List<VoxelShape> arg1_m11879cce048b84a2, float arg2_m11879cce048b84a2, float arg3_m11879cce048b84a2
   ) {
      FloatSet local4_1_m11879cce048b84a2 = new FloatArraySet(4);

      for (VoxelShape local6_3_m11879cce048b84a2 : arg1_m11879cce048b84a2) {
         for (double local8_5_m11879cce048b84a2 : local6_3_m11879cce048b84a2.getCoords(Direction.Axis.Y)) {
            float local10_6_m11879cce048b84a2 = (float)(local8_5_m11879cce048b84a2 - arg0_m11879cce048b84a2.minY);
            if (!(local10_6_m11879cce048b84a2 < 0.0F) && local10_6_m11879cce048b84a2 != arg3_m11879cce048b84a2) {
               if (local10_6_m11879cce048b84a2 > arg2_m11879cce048b84a2) {
                  break;
               }

               local4_1_m11879cce048b84a2.add(local10_6_m11879cce048b84a2);
            }
         }
      }

      float[] local5_11_m11879cce048b84a2 = local4_1_m11879cce048b84a2.toFloatArray();
      FloatArrays.unstableSort(local5_11_m11879cce048b84a2);
      return local5_11_m11879cce048b84a2;
   }

   protected void playEntityOnFireExtinguishedSound() {
      this.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F, 1.6F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
   }

   public void absMoveTo(
      double arg0_mfc90fd28f115fea1, double arg1_mfc90fd28f115fea1, double arg2_mfc90fd28f115fea1, float arg3_mfc90fd28f115fea1, float arg4_mfc90fd28f115fea1
   ) {
      this.absMoveTo(arg0_mfc90fd28f115fea1, arg1_mfc90fd28f115fea1, arg2_mfc90fd28f115fea1);
      this.absRotateTo(arg3_mfc90fd28f115fea1, arg4_mfc90fd28f115fea1);
   }

   public double getEyeY() {
      return this.position.y + this.eyeHeight;
   }

   protected boolean canAddPassenger(Entity arg0_m2b60d820eaaf54ed) {
      return this.passengers.isEmpty();
   }

   void updateInWaterStateAndDoWaterCurrentPushing() {
      if (this.getVehicle() instanceof AbstractBoat local1_1_m29ec9be402513c29 && !local1_1_m29ec9be402513c29.isUnderWater()) {
         this.wasTouchingWater = false;
      } else {
         if (this.updateFluidHeightAndDoFluidPushing(FluidTags.WATER, 0.014)) {
            if (!this.wasTouchingWater && !this.firstTick) {
               this.doWaterSplashEffect();
            }

            this.resetFallDistance();
            this.wasTouchingWater = true;
            this.clearFire();
         } else {
            this.wasTouchingWater = false;
         }
      }
   }

   private boolean collidedWithShapeMovingFrom(
      Vec3 arg0_m55f1e3070168a1b3, Vec3 arg1_m55f1e3070168a1b3, BlockPos arg2_m55f1e3070168a1b3, VoxelShape arg3_m55f1e3070168a1b3
   ) {
      AABB local5_1_m55f1e3070168a1b3 = this.makeBoundingBox(arg0_m55f1e3070168a1b3);
      Vec3 local6_2_m55f1e3070168a1b3 = arg1_m55f1e3070168a1b3.subtract(arg0_m55f1e3070168a1b3);
      return local5_1_m55f1e3070168a1b3.collidedAlongVector(local6_2_m55f1e3070168a1b3, arg3_m55f1e3070168a1b3.move(new Vec3(arg2_m55f1e3070168a1b3)).toAabbs());
   }

   public Vec3 getKnownMovement() {
      return this.getControllingPassenger() instanceof Player local1_1_m1bb98319014d6b6c && this.isAlive()
         ? local1_1_m1bb98319014d6b6c.getKnownMovement()
         : this.getDeltaMovement();
   }

   public void setSwimming(boolean arg0_mda87fbc9ddf95295) {
      this.setSharedFlag(4, arg0_mda87fbc9ddf95295);
   }

   @Override
   public final void setRemoved(Entity.RemovalReason arg0_m9cda049c7ebd8b9c) {
      if (this.removalReason == null) {
         this.removalReason = arg0_m9cda049c7ebd8b9c;
      }

      if (this.removalReason.shouldDestroy()) {
         this.stopRiding();
      }

      this.getPassengers().forEach(Entity::stopRiding);
      this.levelCallback.onRemove(arg0_m9cda049c7ebd8b9c);
      this.onRemoval(arg0_m9cda049c7ebd8b9c);
   }

   public void setRemainingFireTicks(int arg0_m56a4747ec68b3c19) {
      this.remainingFireTicks = arg0_m56a4747ec68b3c19;
   }

   protected void handlePortal() {
      if (this.level() instanceof ServerLevel local1_1_mbeefa29feab7ce3b) {
         this.processPortalCooldown();
         if (this.portalProcess != null) {
            if (this.portalProcess.processPortalTeleportation(local1_1_mbeefa29feab7ce3b, this, this.canUsePortal(false))) {
               ProfilerFiller local2_2_mbeefa29feab7ce3b = Profiler.get();
               local2_2_mbeefa29feab7ce3b.push("portal");
               this.setPortalCooldown();
               TeleportTransition local3_3_mbeefa29feab7ce3b = this.portalProcess.getPortalDestination(local1_1_mbeefa29feab7ce3b, this);
               if (local3_3_mbeefa29feab7ce3b != null) {
                  ServerLevel local4_4_mbeefa29feab7ce3b = local3_3_mbeefa29feab7ce3b.newLevel();
                  if (local1_1_mbeefa29feab7ce3b.getServer().isLevelEnabled(local4_4_mbeefa29feab7ce3b)
                     && (
                        local4_4_mbeefa29feab7ce3b.dimension() == local1_1_mbeefa29feab7ce3b.dimension()
                           || this.canTeleport(local1_1_mbeefa29feab7ce3b, local4_4_mbeefa29feab7ce3b)
                     )) {
                     this.teleport(local3_3_mbeefa29feab7ce3b);
                  }
               }

               local2_2_mbeefa29feab7ce3b.pop();
            } else if (this.portalProcess.hasExpired()) {
               this.portalProcess = null;
            }
         }
      }
   }

   public void resetFallDistance() {
      this.fallDistance = 0.0F;
   }

   public Iterable<Entity> getIndirectPassengers() {
      return () -> this.getIndirectPassengersStream().iterator();
   }

   @Nullable
   public ItemStack getPickResult() {
      return null;
   }

   public void copyPosition(Entity arg0_m62409992ff9e28c2) {
      this.moveTo(
         arg0_m62409992ff9e28c2.getX(),
         arg0_m62409992ff9e28c2.getY(),
         arg0_m62409992ff9e28c2.getZ(),
         arg0_m62409992ff9e28c2.getYRot(),
         arg0_m62409992ff9e28c2.getXRot()
      );
   }

   public final double getGravity() {
      return this.isNoGravity() ? 0.0 : this.getDefaultGravity();
   }

   private Entity teleportCrossDimension(ServerLevel arg0_m93c6d64fa26cfda1, TeleportTransition arg1_m93c6d64fa26cfda1) {
      List<Entity> local3_1_m93c6d64fa26cfda1 = this.getPassengers();
      List<Entity> local4_2_m93c6d64fa26cfda1 = new ArrayList<>(local3_1_m93c6d64fa26cfda1.size());
      this.ejectPassengers();

      for (Entity local6_4_m93c6d64fa26cfda1 : local3_1_m93c6d64fa26cfda1) {
         Entity local7_5_m93c6d64fa26cfda1 = local6_4_m93c6d64fa26cfda1.teleport(
            this.calculatePassengerTransition(arg1_m93c6d64fa26cfda1, local6_4_m93c6d64fa26cfda1)
         );
         if (local7_5_m93c6d64fa26cfda1 != null) {
            local4_2_m93c6d64fa26cfda1.add(local7_5_m93c6d64fa26cfda1);
         }
      }

      ProfilerFiller local5_8_m93c6d64fa26cfda1 = Profiler.get();
      local5_8_m93c6d64fa26cfda1.push("teleportCrossDimension");
      Entity local6_9_m93c6d64fa26cfda1 = this.getType().create(arg0_m93c6d64fa26cfda1, EntitySpawnReason.DIMENSION_TRAVEL);
      if (local6_9_m93c6d64fa26cfda1 == null) {
         local5_8_m93c6d64fa26cfda1.pop();
         return null;
      }

      local6_9_m93c6d64fa26cfda1.restoreFrom(this);
      this.removeAfterChangingDimensions();
      local6_9_m93c6d64fa26cfda1.teleportSetPosition(PositionMoveRotation.of(arg1_m93c6d64fa26cfda1), arg1_m93c6d64fa26cfda1.relatives());
      arg0_m93c6d64fa26cfda1.addDuringTeleport(local6_9_m93c6d64fa26cfda1);

      for (Entity local8_12_m93c6d64fa26cfda1 : local4_2_m93c6d64fa26cfda1) {
         local8_12_m93c6d64fa26cfda1.startRiding(local6_9_m93c6d64fa26cfda1, true);
      }

      arg0_m93c6d64fa26cfda1.resetEmptyTime();
      arg1_m93c6d64fa26cfda1.postTeleportTransition().onTransition(local6_9_m93c6d64fa26cfda1);
      local5_8_m93c6d64fa26cfda1.pop();
      return local6_9_m93c6d64fa26cfda1;
   }

   @Nullable
   public Entity.RemovalReason getRemovalReason() {
      return this.removalReason;
   }

   public boolean isPassenger() {
      return this.getVehicle() != null;
   }

   @Deprecated
   public final boolean hurtOrSimulate(DamageSource arg0_mc2bda000e5f5e90c, float arg1_mc2bda000e5f5e90c) {
      return this.level instanceof ServerLevel local3_1_mc2bda000e5f5e90c
         ? this.hurtServer(local3_1_mc2bda000e5f5e90c, arg0_mc2bda000e5f5e90c, arg1_mc2bda000e5f5e90c)
         : this.hurtClient(arg0_mc2bda000e5f5e90c);
   }

   public void setAirSupply(int arg0_me8fe550db5a08553) {
      this.entityData.set(DATA_AIR_SUPPLY_ID, arg0_me8fe550db5a08553);
   }

   public boolean removeTag(String arg0_mf50f6723c5f944ab) {
      return this.tags.remove(arg0_mf50f6723c5f944ab);
   }

   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.ALL;
   }

   public void applyEffectsFromBlocks(Vec3 arg0_m07f16981796f3149, Vec3 arg1_m07f16981796f3149) {
      if (this.isAffectedByBlocks()) {
         if (this.onGround()) {
            BlockPos local3_1_m07f16981796f3149 = this.getOnPosLegacy();
            BlockState local4_2_m07f16981796f3149 = this.level().getBlockState(local3_1_m07f16981796f3149);
            local4_2_m07f16981796f3149.getBlock().stepOn(this.level(), local3_1_m07f16981796f3149, local4_2_m07f16981796f3149, this);
         }

         this.movementThisTick.add(new Entity.Movement(arg0_m07f16981796f3149, arg1_m07f16981796f3149));
         List<Entity.Movement> local3_4_m07f16981796f3149 = List.copyOf(this.movementThisTick);
         this.movementThisTick.clear();
         this.checkInsideBlocks(local3_4_m07f16981796f3149, this.blocksInside);
         boolean local4_5_m07f16981796f3149 = Iterables.any(
            this.blocksInside, arg0_m29a09ae80fe00195 -> arg0_m29a09ae80fe00195.is(BlockTags.FIRE) || arg0_m29a09ae80fe00195.is(Blocks.LAVA)
         );
         this.blocksInside.clear();
         if (!local4_5_m07f16981796f3149 && this.isAlive()) {
            if (this.remainingFireTicks <= 0) {
               this.setRemainingFireTicks(-this.getFireImmuneTicks());
            }

            if (this.wasOnFire && (this.isInPowderSnow || this.isInWaterRainOrBubble())) {
               this.playEntityOnFireExtinguishedSound();
            }
         }

         if (this.isOnFire() && (this.isInPowderSnow || this.isInWaterRainOrBubble())) {
            this.setRemainingFireTicks(-this.getFireImmuneTicks());
         }
      }
   }

   public boolean shouldShowName() {
      return this.isCustomNameVisible();
   }

   public boolean isInWaterOrRain() {
      return this.isInWater() || this.isInRain();
   }

   public Level level() {
      return this.level;
   }

   public static void setViewScale(double arg0_m930ac1cf394cb1a0) {
      viewScale = arg0_m930ac1cf394cb1a0;
   }

   public double distanceToSqr(Entity arg0_meeeb4c0e8b918273) {
      return this.distanceToSqr(arg0_meeeb4c0e8b918273.position());
   }

   private Entity teleportSameDimension(ServerLevel arg0_mb79dd5d55f763224, TeleportTransition arg1_mb79dd5d55f763224) {
      for (Entity local4_2_mb79dd5d55f763224 : this.getPassengers()) {
         local4_2_mb79dd5d55f763224.teleport(this.calculatePassengerTransition(arg1_mb79dd5d55f763224, local4_2_mb79dd5d55f763224));
      }

      ProfilerFiller local3_5_mb79dd5d55f763224 = Profiler.get();
      local3_5_mb79dd5d55f763224.push("teleportSameDimension");
      this.teleportSetPosition(PositionMoveRotation.of(arg1_mb79dd5d55f763224), arg1_mb79dd5d55f763224.relatives());
      if (!arg1_mb79dd5d55f763224.asPassenger()) {
         this.sendTeleportTransitionToRidingPlayers(arg1_mb79dd5d55f763224);
      }

      arg1_mb79dd5d55f763224.postTeleportTransition().onTransition(this);
      local3_5_mb79dd5d55f763224.pop();
      return this;
   }

   public int getTeamColor() {
      Team local1_1_m877bfdfa41fc6113 = this.getTeam();
      return local1_1_m877bfdfa41fc6113 != null && local1_1_m877bfdfa41fc6113.getColor().getColor() != null
         ? local1_1_m877bfdfa41fc6113.getColor().getColor()
         : 16777215;
   }

   public BlockPos adjustSpawnLocation(ServerLevel arg0_m3c66f0df528e9fb8, BlockPos arg1_m3c66f0df528e9fb8) {
      BlockPos local3_1_m3c66f0df528e9fb8 = arg0_m3c66f0df528e9fb8.getSharedSpawnPos();
      Vec3 local4_2_m3c66f0df528e9fb8 = local3_1_m3c66f0df528e9fb8.getCenter();
      int local5_3_m3c66f0df528e9fb8 = arg0_m3c66f0df528e9fb8.getChunkAt(local3_1_m3c66f0df528e9fb8)
            .getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, local3_1_m3c66f0df528e9fb8.getX(), local3_1_m3c66f0df528e9fb8.getZ())
         + 1;
      return BlockPos.containing(local4_2_m3c66f0df528e9fb8.x, local5_3_m3c66f0df528e9fb8, local4_2_m3c66f0df528e9fb8.z);
   }

   public static Vec3 collideBoundingBox(
      @Nullable Entity arg0_m855cf528ba95a232,
      Vec3 arg1_m855cf528ba95a232,
      AABB arg2_m855cf528ba95a232,
      Level arg3_m855cf528ba95a232,
      List<VoxelShape> arg4_m855cf528ba95a232
   ) {
      List<VoxelShape> local5_1_m855cf528ba95a232 = collectColliders(
         arg0_m855cf528ba95a232, arg3_m855cf528ba95a232, arg4_m855cf528ba95a232, arg2_m855cf528ba95a232.expandTowards(arg1_m855cf528ba95a232)
      );
      return collideWithShapes(arg1_m855cf528ba95a232, arg2_m855cf528ba95a232, local5_1_m855cf528ba95a232);
   }

   protected double getDefaultGravity() {
      return 0.0;
   }

   private boolean isFree(AABB arg0_m92473e38d2f15ce9) {
      return this.level().noCollision(this, arg0_m92473e38d2f15ce9) && !this.level().containsAnyLiquid(arg0_m92473e38d2f15ce9);
   }

   public final boolean isAlliedTo(@Nullable Entity arg0_mcf4eccac2d6551cd) {
      return arg0_mcf4eccac2d6551cd == null
         ? false
         : this == arg0_mcf4eccac2d6551cd || this.considersEntityAsAlly(arg0_mcf4eccac2d6551cd) || arg0_mcf4eccac2d6551cd.considersEntityAsAlly(this);
   }

   public boolean isCurrentlyGlowing() {
      return this.level().isClientSide() ? this.getSharedFlag(6) : this.hasGlowingTag;
   }

   public Vec3 position() {
      return this.position;
   }

   @Override
   public int getId() {
      return this.id;
   }

   public Vec3 getHandHoldingItemAngle(Item arg0_m6ec260137bbc5cc1) {
      if (!(this instanceof Player local2_1_m6ec260137bbc5cc1)) {
         return Vec3.ZERO;
      } else {
         boolean local3_6_m6ec260137bbc5cc1 = local2_1_m6ec260137bbc5cc1.getOffhandItem().is(arg0_m6ec260137bbc5cc1)
            && !local2_1_m6ec260137bbc5cc1.getMainHandItem().is(arg0_m6ec260137bbc5cc1);
         HumanoidArm local4_9_m6ec260137bbc5cc1 = local3_6_m6ec260137bbc5cc1
            ? local2_1_m6ec260137bbc5cc1.getMainArm().getOpposite()
            : local2_1_m6ec260137bbc5cc1.getMainArm();
         return this.calculateViewVector(0.0F, this.getYRot() + (local4_9_m6ec260137bbc5cc1 == HumanoidArm.RIGHT ? 80 : -80)).scale(0.5);
      }
   }

   @Deprecated
   protected void fixupDimensions() {
      Pose local1_1_m89cd6085804d3311 = this.getPose();
      EntityDimensions local2_2_m89cd6085804d3311 = this.getDimensions(local1_1_m89cd6085804d3311);
      this.dimensions = local2_2_m89cd6085804d3311;
      this.eyeHeight = local2_2_m89cd6085804d3311.eyeHeight();
   }

   public boolean hasIndirectPassenger(Entity arg0_m3dc7124ea9d8ae47) {
      if (!arg0_m3dc7124ea9d8ae47.isPassenger()) {
         return false;
      }

      Entity local2_2_m3dc7124ea9d8ae47 = arg0_m3dc7124ea9d8ae47.getVehicle();
      return local2_2_m3dc7124ea9d8ae47 == this ? true : this.hasIndirectPassenger(local2_2_m3dc7124ea9d8ae47);
   }

   public boolean isSupportedBy(BlockPos arg0_mc76d9df17dc8a222) {
      return this.mainSupportingBlockPos.isPresent() && this.mainSupportingBlockPos.get().equals(arg0_mc76d9df17dc8a222);
   }

   public boolean shouldRender(double arg0_m638f769a01160af1, double arg1_m638f769a01160af1, double arg2_m638f769a01160af1) {
      double local7_1_m638f769a01160af1 = this.getX() - arg0_m638f769a01160af1;
      double local9_2_m638f769a01160af1 = this.getY() - arg1_m638f769a01160af1;
      double local11_3_m638f769a01160af1 = this.getZ() - arg2_m638f769a01160af1;
      double local13_4_m638f769a01160af1 = local7_1_m638f769a01160af1 * local7_1_m638f769a01160af1
         + local9_2_m638f769a01160af1 * local9_2_m638f769a01160af1
         + local11_3_m638f769a01160af1 * local11_3_m638f769a01160af1;
      return this.shouldRenderAtSqrDistance(local13_4_m638f769a01160af1);
   }

   public boolean isVehicle() {
      return !this.passengers.isEmpty();
   }

   public boolean isShiftKeyDown() {
      return this.getSharedFlag(1);
   }

   public final int getBlockY() {
      return this.blockPosition.getY();
   }

   public boolean fudgePositionAfterSizeChange(EntityDimensions arg0_mf17cb33ed9d9f683) {
      EntityDimensions local2_1_mf17cb33ed9d9f683 = this.getDimensions(this.getPose());
      Vec3 local3_2_mf17cb33ed9d9f683 = this.position().add(0.0, arg0_mf17cb33ed9d9f683.height() / 2.0, 0.0);
      double local4_3_mf17cb33ed9d9f683 = Math.max(0.0F, local2_1_mf17cb33ed9d9f683.width() - arg0_mf17cb33ed9d9f683.width()) + 1.0E-6;
      double local6_4_mf17cb33ed9d9f683 = Math.max(0.0F, local2_1_mf17cb33ed9d9f683.height() - arg0_mf17cb33ed9d9f683.height()) + 1.0E-6;
      VoxelShape local8_5_mf17cb33ed9d9f683 = Shapes.create(
         AABB.ofSize(local3_2_mf17cb33ed9d9f683, local4_3_mf17cb33ed9d9f683, local6_4_mf17cb33ed9d9f683, local4_3_mf17cb33ed9d9f683)
      );
      Optional<Vec3> local9_6_mf17cb33ed9d9f683 = this.level
         .findFreePosition(
            this,
            local8_5_mf17cb33ed9d9f683,
            local3_2_mf17cb33ed9d9f683,
            local2_1_mf17cb33ed9d9f683.width(),
            local2_1_mf17cb33ed9d9f683.height(),
            local2_1_mf17cb33ed9d9f683.width()
         );
      if (local9_6_mf17cb33ed9d9f683.isPresent()) {
         this.setPos(local9_6_mf17cb33ed9d9f683.get().add(0.0, -local2_1_mf17cb33ed9d9f683.height() / 2.0, 0.0));
         return true;
      }

      if (local2_1_mf17cb33ed9d9f683.width() > arg0_mf17cb33ed9d9f683.width() && local2_1_mf17cb33ed9d9f683.height() > arg0_mf17cb33ed9d9f683.height()) {
         VoxelShape local10_8_mf17cb33ed9d9f683 = Shapes.create(
            AABB.ofSize(local3_2_mf17cb33ed9d9f683, local4_3_mf17cb33ed9d9f683, 1.0E-6, local4_3_mf17cb33ed9d9f683)
         );
         Optional<Vec3> local11_9_mf17cb33ed9d9f683 = this.level
            .findFreePosition(
               this,
               local10_8_mf17cb33ed9d9f683,
               local3_2_mf17cb33ed9d9f683,
               local2_1_mf17cb33ed9d9f683.width(),
               arg0_mf17cb33ed9d9f683.height(),
               local2_1_mf17cb33ed9d9f683.width()
            );
         if (local11_9_mf17cb33ed9d9f683.isPresent()) {
            this.setPos(local11_9_mf17cb33ed9d9f683.get().add(0.0, -arg0_mf17cb33ed9d9f683.height() / 2.0 + 1.0E-6, 0.0));
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean hasCustomName() {
      return this.entityData.get(DATA_CUSTOM_NAME).isPresent();
   }

   public boolean skipAttackInteraction(Entity arg0_m4f99908a139598a5) {
      return false;
   }

   protected boolean getSharedFlag(int arg0_m607eea2bbb4bc591) {
      return (this.entityData.get(DATA_SHARED_FLAGS_ID) & 1 << arg0_m607eea2bbb4bc591) != 0;
   }

   public final Vec3 getEyePosition(float arg0_m954b0cdce30bbfd8) {
      double local2_1_m954b0cdce30bbfd8 = Mth.lerp(arg0_m954b0cdce30bbfd8, this.xo, this.getX());
      double local4_2_m954b0cdce30bbfd8 = Mth.lerp(arg0_m954b0cdce30bbfd8, this.yo, this.getY()) + this.getEyeHeight();
      double local6_3_m954b0cdce30bbfd8 = Mth.lerp(arg0_m954b0cdce30bbfd8, this.zo, this.getZ());
      return new Vec3(local2_1_m954b0cdce30bbfd8, local4_2_m954b0cdce30bbfd8, local6_3_m954b0cdce30bbfd8);
   }

   private void setOldPos(Vec3 arg0_m3d712ab476a2ebf0) {
      this.xo = this.xOld = arg0_m3d712ab476a2ebf0.x;
      this.yo = this.yOld = arg0_m3d712ab476a2ebf0.y;
      this.zo = this.zOld = arg0_m3d712ab476a2ebf0.z;
   }

   private boolean shouldPlayAmethystStepSound(BlockState arg0_mfa2c01211d59b2dc) {
      return arg0_mfa2c01211d59b2dc.is(BlockTags.CRYSTAL_SOUND_BLOCKS) && this.tickCount >= this.lastCrystalSoundPlayTick + 20;
   }

   @Override
   public void setLevelCallback(EntityInLevelCallback arg0_mf4e5929fb4c153a7) {
      this.levelCallback = arg0_mf4e5929fb4c153a7;
   }

   public void teleportRelative(double arg0_m734ea0370e249d5b, double arg1_m734ea0370e249d5b, double arg2_m734ea0370e249d5b) {
      this.teleportTo(this.getX() + arg0_m734ea0370e249d5b, this.getY() + arg1_m734ea0370e249d5b, this.getZ() + arg2_m734ea0370e249d5b);
   }

   @Override
   public boolean shouldBeSaved() {
      if (this.removalReason != null && !this.removalReason.shouldSave()) {
         return false;
      } else {
         return this.isPassenger() ? false : !this.isVehicle() || !this.hasExactlyOnePlayerPassenger();
      }
   }

   public boolean isPassengerOfSameVehicle(Entity arg0_mb71cd6e9d2981498) {
      return this.getRootVehicle() == arg0_mb71cd6e9d2981498.getRootVehicle();
   }

   public float maxUpStep() {
      return 0.0F;
   }

   private Vec3 collide(Vec3 arg0_m447d495ec76f0254, boolean arg1_m447d495ec76f0254, boolean arg2_m447d495ec76f0254) {
      AABB local4_1_m447d495ec76f0254 = this.getBoundingBox();
      List<VoxelShape> local5_2_m447d495ec76f0254 = this.level().getEntityCollisions(this, local4_1_m447d495ec76f0254.expandTowards(arg0_m447d495ec76f0254));
      Vec3 local6_5_m447d495ec76f0254 = arg0_m447d495ec76f0254.lengthSqr() == 0.0
         ? arg0_m447d495ec76f0254
         : collideBoundingBox(
            this, arg0_m447d495ec76f0254, local4_1_m447d495ec76f0254, this.level(), local5_2_m447d495ec76f0254, arg1_m447d495ec76f0254, arg2_m447d495ec76f0254
         );
      boolean local7_8_m447d495ec76f0254 = arg0_m447d495ec76f0254.x != local6_5_m447d495ec76f0254.x;
      boolean local8_11_m447d495ec76f0254 = arg0_m447d495ec76f0254.y != local6_5_m447d495ec76f0254.y;
      boolean local9_14_m447d495ec76f0254 = arg0_m447d495ec76f0254.z != local6_5_m447d495ec76f0254.z;
      boolean local10_17_m447d495ec76f0254 = local8_11_m447d495ec76f0254 && arg0_m447d495ec76f0254.y < 0.0;
      if (this.maxUpStep() > 0.0F && (local10_17_m447d495ec76f0254 || this.onGround()) && (local7_8_m447d495ec76f0254 || local9_14_m447d495ec76f0254)) {
         AABB local11_22_m447d495ec76f0254 = local10_17_m447d495ec76f0254
            ? local4_1_m447d495ec76f0254.move(0.0, local6_5_m447d495ec76f0254.y, 0.0)
            : local4_1_m447d495ec76f0254;
         AABB local12_23_m447d495ec76f0254 = local11_22_m447d495ec76f0254.expandTowards(arg0_m447d495ec76f0254.x, this.maxUpStep(), arg0_m447d495ec76f0254.z);
         if (!local10_17_m447d495ec76f0254) {
            local12_23_m447d495ec76f0254 = local12_23_m447d495ec76f0254.expandTowards(0.0, -1.0E-5F, 0.0);
         }

         List<VoxelShape> local13_25_m447d495ec76f0254 = collectColliders(this, this.level, local5_2_m447d495ec76f0254, local12_23_m447d495ec76f0254);
         float local14_26_m447d495ec76f0254 = (float)local6_5_m447d495ec76f0254.y;
         float[] local15_27_m447d495ec76f0254 = collectCandidateStepUpHeights(
            local11_22_m447d495ec76f0254, local13_25_m447d495ec76f0254, this.maxUpStep(), local14_26_m447d495ec76f0254
         );

         for (float local19_29_m447d495ec76f0254 : local15_27_m447d495ec76f0254) {
            Vec3 local20_30_m447d495ec76f0254 = collideWithShapes(
               new Vec3(arg0_m447d495ec76f0254.x, local19_29_m447d495ec76f0254, arg0_m447d495ec76f0254.z),
               local11_22_m447d495ec76f0254,
               local13_25_m447d495ec76f0254,
               arg1_m447d495ec76f0254,
               arg2_m447d495ec76f0254
            );
            if (local20_30_m447d495ec76f0254.horizontalDistanceSqr() > local6_5_m447d495ec76f0254.horizontalDistanceSqr()) {
               double local21_31_m447d495ec76f0254 = local4_1_m447d495ec76f0254.minY - local11_22_m447d495ec76f0254.minY;
               return local20_30_m447d495ec76f0254.add(0.0, -local21_31_m447d495ec76f0254, 0.0);
            }
         }
      }

      return local6_5_m447d495ec76f0254;
   }

   @Override
   public UUID getUUID() {
      return this.uuid;
   }

   public void teleportSetPosition(PositionMoveRotation arg0_mfd7579f2fcf20c1a, Set<Relative> arg1_mfd7579f2fcf20c1a) {
      PositionMoveRotation local3_1_mfd7579f2fcf20c1a = PositionMoveRotation.of(this);
      PositionMoveRotation local4_2_mfd7579f2fcf20c1a = PositionMoveRotation.calculateAbsolute(
         local3_1_mfd7579f2fcf20c1a, arg0_mfd7579f2fcf20c1a, arg1_mfd7579f2fcf20c1a
      );
      this.setPosRaw(local4_2_mfd7579f2fcf20c1a.position().x, local4_2_mfd7579f2fcf20c1a.position().y, local4_2_mfd7579f2fcf20c1a.position().z);
      this.setYRot(local4_2_mfd7579f2fcf20c1a.yRot());
      this.setYHeadRot(local4_2_mfd7579f2fcf20c1a.yRot());
      this.setXRot(local4_2_mfd7579f2fcf20c1a.xRot());
      this.reapplyPosition();
      this.setOldPosAndRot();
      this.setDeltaMovement(local4_2_mfd7579f2fcf20c1a.deltaMovement());
      this.movementThisTick.clear();
   }

   public boolean shouldRenderAtSqrDistance(double arg0_mc0146fa4121d0478) {
      double local3_1_mc0146fa4121d0478 = this.getBoundingBox().getSize();
      if (Double.isNaN(local3_1_mc0146fa4121d0478)) {
         local3_1_mc0146fa4121d0478 = 1.0;
      }

      local3_1_mc0146fa4121d0478 *= 64.0 * viewScale;
      return arg0_mc0146fa4121d0478 < local3_1_mc0146fa4121d0478 * local3_1_mc0146fa4121d0478;
   }

   protected void onInsideBlock(BlockState arg0_ma90d8b876d118637) {
   }

   @Nullable
   public Entity getVehicle() {
      return this.vehicle;
   }

   public final void setPos(Vec3 arg0_m0dcafb91dd0594ab) {
      this.setPos(arg0_m0dcafb91dd0594ab.x(), arg0_m0dcafb91dd0594ab.y(), arg0_m0dcafb91dd0594ab.z());
   }

   @Override
   public Component getDisplayName() {
      return PlayerTeam.formatNameForTeam(this.getTeam(), this.getName())
         .withStyle(arg0_m194a36096a03c23b -> arg0_m194a36096a03c23b.withHoverEvent(this.createHoverEvent()).withInsertion(this.getStringUUID()));
   }

   @Nullable
   public ItemStack getWeaponItem() {
      return null;
   }

   public void moveTo(BlockPos arg0_m21e771bd855f5bbd, float arg1_m21e771bd855f5bbd, float arg2_m21e771bd855f5bbd) {
      this.moveTo(arg0_m21e771bd855f5bbd.getBottomCenter(), arg1_m21e771bd855f5bbd, arg2_m21e771bd855f5bbd);
   }

   public double lerpTargetZ() {
      return this.getZ();
   }

   public void gameEvent(Holder<GameEvent> arg0_m23c8267487376e64) {
      this.gameEvent(arg0_m23c8267487376e64, this);
   }

   public int getAirSupply() {
      return this.entityData.get(DATA_AIR_SUPPLY_ID);
   }

   public boolean isPushable() {
      return false;
   }

   public CommandSourceStack createCommandSourceStackForNameResolution(ServerLevel arg0_mc45defd48953cbd9) {
      return new CommandSourceStack(
         CommandSource.NULL,
         this.position(),
         this.getRotationVector(),
         arg0_mc45defd48953cbd9,
         0,
         this.getName().getString(),
         this.getDisplayName(),
         arg0_mc45defd48953cbd9.getServer(),
         this
      );
   }

   private static Vec3 collideWithShapes(Vec3 arg0_me650fb8bf80707be, AABB arg1_me650fb8bf80707be, List<VoxelShape> arg2_me650fb8bf80707be) {
      if (arg2_me650fb8bf80707be.isEmpty()) {
         return arg0_me650fb8bf80707be;
      }

      double local3_2_me650fb8bf80707be = arg0_me650fb8bf80707be.x;
      double local5_3_me650fb8bf80707be = arg0_me650fb8bf80707be.y;
      double local7_4_me650fb8bf80707be = arg0_me650fb8bf80707be.z;
      if (local5_3_me650fb8bf80707be != 0.0) {
         local5_3_me650fb8bf80707be = Shapes.collide(Direction.Axis.Y, arg1_me650fb8bf80707be, arg2_me650fb8bf80707be, local5_3_me650fb8bf80707be);
         if (local5_3_me650fb8bf80707be != 0.0) {
            arg1_me650fb8bf80707be = arg1_me650fb8bf80707be.move(0.0, local5_3_me650fb8bf80707be, 0.0);
         }
      }

      boolean local9_8_me650fb8bf80707be = Math.abs(local3_2_me650fb8bf80707be) < Math.abs(local7_4_me650fb8bf80707be);
      if (local9_8_me650fb8bf80707be && local7_4_me650fb8bf80707be != 0.0) {
         local7_4_me650fb8bf80707be = Shapes.collide(Direction.Axis.Z, arg1_me650fb8bf80707be, arg2_me650fb8bf80707be, local7_4_me650fb8bf80707be);
         if (local7_4_me650fb8bf80707be != 0.0) {
            arg1_me650fb8bf80707be = arg1_me650fb8bf80707be.move(0.0, 0.0, local7_4_me650fb8bf80707be);
         }
      }

      if (local3_2_me650fb8bf80707be != 0.0) {
         local3_2_me650fb8bf80707be = Shapes.collide(Direction.Axis.X, arg1_me650fb8bf80707be, arg2_me650fb8bf80707be, local3_2_me650fb8bf80707be);
         if (!local9_8_me650fb8bf80707be && local3_2_me650fb8bf80707be != 0.0) {
            arg1_me650fb8bf80707be = arg1_me650fb8bf80707be.move(local3_2_me650fb8bf80707be, 0.0, 0.0);
         }
      }

      if (!local9_8_me650fb8bf80707be && local7_4_me650fb8bf80707be != 0.0) {
         local7_4_me650fb8bf80707be = Shapes.collide(Direction.Axis.Z, arg1_me650fb8bf80707be, arg2_me650fb8bf80707be, local7_4_me650fb8bf80707be);
      }

      return new Vec3(local3_2_me650fb8bf80707be, local5_3_me650fb8bf80707be, local7_4_me650fb8bf80707be);
   }

   public final float getBbHeight() {
      return this.dimensions.height();
   }

   protected final Vec3 calculateUpVector(float arg0_m7c66349508252a1a, float arg1_m7c66349508252a1a) {
      return this.calculateViewVector(arg0_m7c66349508252a1a - 90.0F, arg1_m7c66349508252a1a);
   }

   public SoundSource getSoundSource() {
      return SoundSource.NEUTRAL;
   }

   public RegistryAccess registryAccess() {
      return this.level().registryAccess();
   }

   public boolean isInWaterRainOrBubble() {
      return this.isInWater() || this.isInRain() || this.isInBubbleColumn();
   }

   public SlotAccess getSlot(int arg0_m670547f06a5c00b2) {
      return SlotAccess.NULL;
   }

   private Stream<Entity> getIndirectPassengersStream() {
      return this.passengers.stream().flatMap(Entity::getSelfAndPassengers);
   }

   public boolean isOnFire() {
      boolean local1_3_m65bfb05712f37cef = this.level() != null && this.level().isClientSide;
      return !this.fireImmune() && (this.remainingFireTicks > 0 || local1_3_m65bfb05712f37cef && this.getSharedFlag(0));
   }

   public final void setOldPosAndRot() {
      this.setOldPos();
      this.setOldRot();
   }

   public Vec3 getPassengerRidingPosition(Entity arg0_m82415fb16cab1040) {
      return this.position().add(this.getPassengerAttachmentPoint(arg0_m82415fb16cab1040, this.dimensions, 1.0F));
   }

   public Entity getRootVehicle() {
      Entity local1_1_m9b90eb5531ebc1e7 = this;

      while (local1_1_m9b90eb5531ebc1e7.isPassenger()) {
         local1_1_m9b90eb5531ebc1e7 = local1_1_m9b90eb5531ebc1e7.getVehicle();
      }

      return local1_1_m9b90eb5531ebc1e7;
   }

   public Level getCommandSenderWorld() {
      return this.level();
   }

   public boolean isSprinting() {
      return this.getSharedFlag(3);
   }

   protected abstract void addAdditionalSaveData(CompoundTag var1);

   public final double getZ() {
      return this.position.z;
   }

   protected Vec3 getLeashOffset() {
      return new Vec3(0.0, this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   public boolean addTag(String arg0_m68b23494230e82b1) {
      return this.tags.size() >= 1024 ? false : this.tags.add(arg0_m68b23494230e82b1);
   }

   public void animateHurt(float arg0_m30ef4f974b9d102d) {
   }

   public void onInsideBubbleColumn(boolean arg0_mad3bf5a6be3a043b) {
      Vec3 local2_1_mad3bf5a6be3a043b = this.getDeltaMovement();
      double local3_2_mad3bf5a6be3a043b;
      if (arg0_mad3bf5a6be3a043b) {
         local3_2_mad3bf5a6be3a043b = Math.max(-0.3, local2_1_mad3bf5a6be3a043b.y - 0.03);
      } else {
         local3_2_mad3bf5a6be3a043b = Math.min(0.7, local2_1_mad3bf5a6be3a043b.y + 0.06);
      }

      this.setDeltaMovement(local2_1_mad3bf5a6be3a043b.x, local3_2_mad3bf5a6be3a043b, local2_1_mad3bf5a6be3a043b.z);
      this.resetFallDistance();
   }

   @Nullable
   public ItemEntity spawnAtLocation(ServerLevel arg0_meb1a7601e251e9c2, ItemLike arg1_meb1a7601e251e9c2, int arg2_meb1a7601e251e9c2) {
      return this.spawnAtLocation(arg0_meb1a7601e251e9c2, new ItemStack(arg1_meb1a7601e251e9c2), arg2_meb1a7601e251e9c2);
   }

   public int getTicksFrozen() {
      return this.entityData.get(DATA_TICKS_FROZEN);
   }

   protected boolean considersEntityAsAlly(Entity arg0_med7fb5086e709cbb) {
      return this.isAlliedTo(arg0_med7fb5086e709cbb.getTeam());
   }

   public void playSound(SoundEvent arg0_m2045878ff5ed7bc8) {
      if (!this.isSilent()) {
         this.playSound(arg0_m2045878ff5ed7bc8, 1.0F, 1.0F);
      }
   }

   public boolean isSteppingCarefully() {
      return this.isShiftKeyDown();
   }

   private void teleportPassengers() {
      this.getSelfAndPassengers().forEach(arg0_m0eaba21c0c751353 -> {
         for (Entity local2_2_m0eaba21c0c751353 : arg0_m0eaba21c0c751353.passengers) {
            arg0_m0eaba21c0c751353.positionRider(local2_2_m0eaba21c0c751353, Entity::moveTo);
         }
      });
   }

   public boolean is(Entity arg0_m70868eaf4996331b) {
      return this == arg0_m70868eaf4996331b;
   }

   public ProjectileDeflection deflection(Projectile arg0_m29028c91ea6e5d72) {
      return this.getType().is(EntityTypeTags.DEFLECTS_PROJECTILES) ? ProjectileDeflection.REVERSE : ProjectileDeflection.NONE;
   }

   public float distanceTo(Entity arg0_m755cb5391a84fe30) {
      float local2_1_m755cb5391a84fe30 = (float)(this.getX() - arg0_m755cb5391a84fe30.getX());
      float local3_2_m755cb5391a84fe30 = (float)(this.getY() - arg0_m755cb5391a84fe30.getY());
      float local4_3_m755cb5391a84fe30 = (float)(this.getZ() - arg0_m755cb5391a84fe30.getZ());
      return Mth.sqrt(
         local2_1_m755cb5391a84fe30 * local2_1_m755cb5391a84fe30
            + local3_2_m755cb5391a84fe30 * local3_2_m755cb5391a84fe30
            + local4_3_m755cb5391a84fe30 * local4_3_m755cb5391a84fe30
      );
   }

   public void lookAt(EntityAnchorArgument.Anchor arg0_m74040685bdef03da, Vec3 arg1_m74040685bdef03da) {
      Vec3 local3_1_m74040685bdef03da = arg0_m74040685bdef03da.apply(this);
      double local4_2_m74040685bdef03da = arg1_m74040685bdef03da.x - local3_1_m74040685bdef03da.x;
      double local6_3_m74040685bdef03da = arg1_m74040685bdef03da.y - local3_1_m74040685bdef03da.y;
      double local8_4_m74040685bdef03da = arg1_m74040685bdef03da.z - local3_1_m74040685bdef03da.z;
      double local10_5_m74040685bdef03da = Math.sqrt(
         local4_2_m74040685bdef03da * local4_2_m74040685bdef03da + local8_4_m74040685bdef03da * local8_4_m74040685bdef03da
      );
      this.setXRot(Mth.wrapDegrees((float)(-(Mth.atan2(local6_3_m74040685bdef03da, local10_5_m74040685bdef03da) * 180.0 / (float) Math.PI))));
      this.setYRot(Mth.wrapDegrees((float)(Mth.atan2(local8_4_m74040685bdef03da, local4_2_m74040685bdef03da) * 180.0 / (float) Math.PI) - 90.0F));
      this.setYHeadRot(this.getYRot());
      this.xRotO = this.getXRot();
      this.yRotO = this.getYRot();
   }

   public boolean isPickable() {
      return false;
   }

   public boolean isColliding(BlockPos arg0_mf19a9131f1effd70, BlockState arg1_mf19a9131f1effd70) {
      VoxelShape local3_1_mf19a9131f1effd70 = arg1_mf19a9131f1effd70.getCollisionShape(this.level(), arg0_mf19a9131f1effd70, CollisionContext.of(this));
      VoxelShape local4_2_mf19a9131f1effd70 = local3_1_mf19a9131f1effd70.move(
         arg0_mf19a9131f1effd70.getX(), arg0_mf19a9131f1effd70.getY(), arg0_mf19a9131f1effd70.getZ()
      );
      return Shapes.joinIsNotEmpty(local4_2_mf19a9131f1effd70, Shapes.create(this.getBoundingBox()), BooleanOp.AND);
   }

   protected SoundEvent getSwimSplashSound() {
      return SoundEvents.GENERIC_SPLASH;
   }

   public void push(Entity arg0_md7fb39a34dde6a95) {
      if (!this.isPassengerOfSameVehicle(arg0_md7fb39a34dde6a95) && !arg0_md7fb39a34dde6a95.noPhysics && !this.noPhysics) {
         double local2_1_md7fb39a34dde6a95 = arg0_md7fb39a34dde6a95.getX() - this.getX();
         double local4_2_md7fb39a34dde6a95 = arg0_md7fb39a34dde6a95.getZ() - this.getZ();
         double local6_3_md7fb39a34dde6a95 = Mth.absMax(local2_1_md7fb39a34dde6a95, local4_2_md7fb39a34dde6a95);
         if (local6_3_md7fb39a34dde6a95 >= 0.01F) {
            local6_3_md7fb39a34dde6a95 = Math.sqrt(local6_3_md7fb39a34dde6a95);
            local2_1_md7fb39a34dde6a95 /= local6_3_md7fb39a34dde6a95;
            local4_2_md7fb39a34dde6a95 /= local6_3_md7fb39a34dde6a95;
            double local8_4_md7fb39a34dde6a95 = 1.0 / local6_3_md7fb39a34dde6a95;
            if (local8_4_md7fb39a34dde6a95 > 1.0) {
               local8_4_md7fb39a34dde6a95 = 1.0;
            }

            local2_1_md7fb39a34dde6a95 *= local8_4_md7fb39a34dde6a95;
            local4_2_md7fb39a34dde6a95 *= local8_4_md7fb39a34dde6a95;
            local2_1_md7fb39a34dde6a95 *= 0.05F;
            local4_2_md7fb39a34dde6a95 *= 0.05F;
            if (!this.isVehicle() && this.isPushable()) {
               this.push(-local2_1_md7fb39a34dde6a95, 0.0, -local4_2_md7fb39a34dde6a95);
            }

            if (!arg0_md7fb39a34dde6a95.isVehicle() && arg0_md7fb39a34dde6a95.isPushable()) {
               arg0_md7fb39a34dde6a95.push(local2_1_md7fb39a34dde6a95, 0.0, local4_2_md7fb39a34dde6a95);
            }
         }
      }
   }

   public float getBlockExplosionResistance(
      Explosion arg0_mea5b0345e06618a7,
      BlockGetter arg1_mea5b0345e06618a7,
      BlockPos arg2_mea5b0345e06618a7,
      BlockState arg3_mea5b0345e06618a7,
      FluidState arg4_mea5b0345e06618a7,
      float arg5_mea5b0345e06618a7
   ) {
      return arg5_mea5b0345e06618a7;
   }

   public void moveTo(
      double arg0_m31a2000714ebea70, double arg1_m31a2000714ebea70, double arg2_m31a2000714ebea70, float arg3_m31a2000714ebea70, float arg4_m31a2000714ebea70
   ) {
      this.setPosRaw(arg0_m31a2000714ebea70, arg1_m31a2000714ebea70, arg2_m31a2000714ebea70);
      this.setYRot(arg3_m31a2000714ebea70);
      this.setXRot(arg4_m31a2000714ebea70);
      this.setOldPosAndRot();
      this.reapplyPosition();
   }

   public void syncPacketPositionCodec(double arg0_md8d5bff9f66ac244, double arg1_md8d5bff9f66ac244, double arg2_md8d5bff9f66ac244) {
      this.packetPositionCodec.setBase(new Vec3(arg0_md8d5bff9f66ac244, arg1_md8d5bff9f66ac244, arg2_md8d5bff9f66ac244));
   }

   public boolean causeFallDamage(float arg0_mbbb9e1ac700fbfda, float arg1_mbbb9e1ac700fbfda, DamageSource arg2_mbbb9e1ac700fbfda) {
      if (this.type.is(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
         return false;
      }

      if (this.isVehicle()) {
         for (Entity local5_3_mbbb9e1ac700fbfda : this.getPassengers()) {
            local5_3_mbbb9e1ac700fbfda.causeFallDamage(arg0_mbbb9e1ac700fbfda, arg1_mbbb9e1ac700fbfda, arg2_mbbb9e1ac700fbfda);
         }
      }

      return false;
   }

   private boolean isInRain() {
      BlockPos local1_1_md86b4694ee12d49c = this.blockPosition();
      return this.level().isRainingAt(local1_1_md86b4694ee12d49c)
         || this.level().isRainingAt(BlockPos.containing(local1_1_md86b4694ee12d49c.getX(), this.getBoundingBox().maxY, local1_1_md86b4694ee12d49c.getZ()));
   }

   public float distanceToXZ(Player arg0_mb4c4471ac88423b4) {
      float local2_1_mb4c4471ac88423b4 = (float)(this.getX() - arg0_mb4c4471ac88423b4.getX());
      float local3_2_mb4c4471ac88423b4 = (float)(this.getZ() - arg0_mb4c4471ac88423b4.getZ());
      return Mth.sqrt(local2_1_mb4c4471ac88423b4 * local2_1_mb4c4471ac88423b4 + local3_2_mb4c4471ac88423b4 * local3_2_mb4c4471ac88423b4);
   }

   public float rotate(Rotation arg0_m886821b9b8e82f0e) {
      float local2_1_m886821b9b8e82f0e = Mth.wrapDegrees(this.getYRot());
      switch (arg0_m886821b9b8e82f0e) {
         case CLOCKWISE_180:
            return local2_1_m886821b9b8e82f0e + 180.0F;
         case COUNTERCLOCKWISE_90:
            return local2_1_m886821b9b8e82f0e + 270.0F;
         case CLOCKWISE_90:
            return local2_1_m886821b9b8e82f0e + 90.0F;
         default:
            return local2_1_m886821b9b8e82f0e;
      }
   }

   public Vec3 getLightProbePosition(float arg0_md56e66f8d5983761) {
      return this.getEyePosition(arg0_md56e66f8d5983761);
   }

   public void setDeltaMovement(double arg0_m0dba0519e99ce288, double arg1_m0dba0519e99ce288, double arg2_m0dba0519e99ce288) {
      this.setDeltaMovement(new Vec3(arg0_m0dba0519e99ce288, arg1_m0dba0519e99ce288, arg2_m0dba0519e99ce288));
   }

   public double getZ(double arg0_mc07c632d710c698c) {
      return this.position.z + this.getBbWidth() * arg0_mc07c632d710c698c;
   }

   protected boolean isAffectedByBlocks() {
      return !this.isRemoved() && !this.noPhysics;
   }

   public final void doCheckFallDamage(
      double arg0_m121e7002d024248d, double arg1_m121e7002d024248d, double arg2_m121e7002d024248d, boolean arg3_m121e7002d024248d
   ) {
      if (!this.touchingUnloadedChunk()) {
         this.checkSupportingBlock(arg3_m121e7002d024248d, new Vec3(arg0_m121e7002d024248d, arg1_m121e7002d024248d, arg2_m121e7002d024248d));
         BlockPos local8_1_m121e7002d024248d = this.getOnPosLegacy();
         BlockState local9_2_m121e7002d024248d = this.level().getBlockState(local8_1_m121e7002d024248d);
         this.checkFallDamage(arg1_m121e7002d024248d, arg3_m121e7002d024248d, local9_2_m121e7002d024248d, local8_1_m121e7002d024248d);
      }
   }

   public boolean canBeHitByProjectile() {
      return this.isAlive() && this.isPickable();
   }

   public void remove(Entity.RemovalReason arg0_m82a4d07fd7dc761a) {
      this.setRemoved(arg0_m82a4d07fd7dc761a);
   }

   public void lavaHurt() {
      if (!this.fireImmune()) {
         this.igniteForSeconds(15.0F);
         if (this.level() instanceof ServerLevel local1_1_m9a06c78e33aaf689
            && this.hurtServer(local1_1_m9a06c78e33aaf689, this.damageSources().lava(), 4.0F)
            && this.shouldPlayLavaHurtSound()
            && !this.isSilent()) {
            local1_1_m9a06c78e33aaf689.playSound(
               null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_BURN, this.getSoundSource(), 0.4F, 2.0F + this.random.nextFloat() * 0.4F
            );
         }
      }
   }

   public boolean isAlliedTo(@Nullable Team arg0_mbd370be008e5469a) {
      return this.getTeam() != null ? this.getTeam().isAlliedTo(arg0_mbd370be008e5469a) : false;
   }

   public final void setOldPosAndRot(Vec3 arg0_m4ba7679a86616a35, float arg1_m4ba7679a86616a35, float arg2_m4ba7679a86616a35) {
      this.setOldPos(arg0_m4ba7679a86616a35);
      this.setOldRot(arg1_m4ba7679a86616a35, arg2_m4ba7679a86616a35);
   }

   public void setCustomNameVisible(boolean arg0_m80932cf31a833963) {
      this.entityData.set(DATA_CUSTOM_NAME_VISIBLE, arg0_m80932cf31a833963);
   }

   @Override
   public String getScoreboardName() {
      return this.stringUUID;
   }

   protected void setOldPos() {
      this.setOldPos(this.position);
   }

   public void onRemoval(Entity.RemovalReason arg0_mc743f9027f77ed25) {
   }

   @Override
   public Stream<Entity> getSelfAndPassengers() {
      return Stream.concat(Stream.of(this), this.getIndirectPassengersStream());
   }

   public int getMaxFallDistance() {
      return 3;
   }

   @Deprecated
   protected BlockState getBlockStateOnLegacy() {
      return this.level().getBlockState(this.getOnPosLegacy());
   }

   protected AABB makeBoundingBox(Vec3 arg0_m7df19d9bc576ca71) {
      return this.dimensions.makeBoundingBox(arg0_m7df19d9bc576ca71);
   }

   public boolean broadcastToPlayer(ServerPlayer arg0_mfa39c441c9c21ca9) {
      return true;
   }

   public void setOnGroundWithMovement(boolean arg0_md9c3ca967fcb5884, Vec3 arg1_md9c3ca967fcb5884) {
      this.setOnGroundWithMovement(arg0_md9c3ca967fcb5884, this.horizontalCollision, arg1_md9c3ca967fcb5884);
   }

   public Vec3 getLookAngle() {
      return this.calculateViewVector(this.getXRot(), this.getYRot());
   }

   public boolean isOnPortalCooldown() {
      return this.portalCooldown > 0;
   }

   protected float getBlockSpeedFactor() {
      BlockState local1_1_m910838bdaef93a15 = this.level().getBlockState(this.blockPosition());
      float local2_2_m910838bdaef93a15 = local1_1_m910838bdaef93a15.getBlock().getSpeedFactor();
      if (!local1_1_m910838bdaef93a15.is(Blocks.WATER) && !local1_1_m910838bdaef93a15.is(Blocks.BUBBLE_COLUMN)) {
         return local2_2_m910838bdaef93a15 == 1.0
            ? this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getSpeedFactor()
            : local2_2_m910838bdaef93a15;
      } else {
         return local2_2_m910838bdaef93a15;
      }
   }

   public void handleEntityEvent(byte arg0_m4d7269aba006c328) {
      switch (arg0_m4d7269aba006c328) {
         case 53:
            HoneyBlock.showSlideParticles(this);
      }
   }

   public boolean canSpawnSprintParticle() {
      return this.isSprinting() && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive();
   }

   public boolean ignoreExplosion(Explosion arg0_ma129549f8b5d59c4) {
      return false;
   }

   private TeleportTransition calculatePassengerTransition(TeleportTransition arg0_m41a3fb0166937abb, Entity arg1_m41a3fb0166937abb) {
      float local3_3_m41a3fb0166937abb = arg0_m41a3fb0166937abb.yRot()
         + (arg0_m41a3fb0166937abb.relatives().contains(Relative.Y_ROT) ? 0.0F : arg1_m41a3fb0166937abb.getYRot() - this.getYRot());
      float local4_6_m41a3fb0166937abb = arg0_m41a3fb0166937abb.xRot()
         + (arg0_m41a3fb0166937abb.relatives().contains(Relative.X_ROT) ? 0.0F : arg1_m41a3fb0166937abb.getXRot() - this.getXRot());
      Vec3 local5_7_m41a3fb0166937abb = arg1_m41a3fb0166937abb.position().subtract(this.position());
      Vec3 local6_14_m41a3fb0166937abb = arg0_m41a3fb0166937abb.position()
         .add(
            arg0_m41a3fb0166937abb.relatives().contains(Relative.X) ? 0.0 : local5_7_m41a3fb0166937abb.x(),
            arg0_m41a3fb0166937abb.relatives().contains(Relative.Y) ? 0.0 : local5_7_m41a3fb0166937abb.y(),
            arg0_m41a3fb0166937abb.relatives().contains(Relative.Z) ? 0.0 : local5_7_m41a3fb0166937abb.z()
         );
      return arg0_m41a3fb0166937abb.withPosition(local6_14_m41a3fb0166937abb)
         .withRotation(local3_3_m41a3fb0166937abb, local4_6_m41a3fb0166937abb)
         .transitionAsPassenger();
   }

   protected boolean updateInWaterStateAndDoFluidPushing() {
      this.fluidHeight.clear();
      this.updateInWaterStateAndDoWaterCurrentPushing();
      double local1_3_ma930d7dc21cce65f = this.level().dimensionType().ultraWarm() ? 0.007 : 0.0023333333333333335;
      boolean local3_4_ma930d7dc21cce65f = this.updateFluidHeightAndDoFluidPushing(FluidTags.LAVA, local1_3_ma930d7dc21cce65f);
      return this.isInWater() || local3_4_ma930d7dc21cce65f;
   }

   protected void waterSwimSound() {
      Entity local1_1_mb173e01c05a98b1e = Objects.requireNonNullElse(this.getControllingPassenger(), this);
      float local2_4_mb173e01c05a98b1e = local1_1_mb173e01c05a98b1e == this ? 0.35F : 0.4F;
      Vec3 local3_5_mb173e01c05a98b1e = local1_1_mb173e01c05a98b1e.getDeltaMovement();
      float local4_6_mb173e01c05a98b1e = Math.min(
         1.0F,
         (float)Math.sqrt(
               local3_5_mb173e01c05a98b1e.x * local3_5_mb173e01c05a98b1e.x * 0.2F
                  + local3_5_mb173e01c05a98b1e.y * local3_5_mb173e01c05a98b1e.y
                  + local3_5_mb173e01c05a98b1e.z * local3_5_mb173e01c05a98b1e.z * 0.2F
            )
            * local2_4_mb173e01c05a98b1e
      );
      this.playSwimSound(local4_6_mb173e01c05a98b1e);
   }

   public boolean isControlledByOrIsLocalPlayer() {
      return this instanceof Player local1_1_m4cd23f7002e02954 ? local1_1_m4cd23f7002e02954.isLocalPlayer() : this.isControlledByLocalInstance();
   }

   protected int getFireImmuneTicks() {
      return 1;
   }

   public void setSharedFlagOnFire(boolean arg0_mb07013f6c600fe5b) {
      this.setSharedFlag(0, arg0_mb07013f6c600fe5b || this.hasVisualFire);
   }

   public final void positionRider(Entity arg0_m6d9a4c7803f01ddb) {
      if (this.hasPassenger(arg0_m6d9a4c7803f01ddb)) {
         this.positionRider(arg0_m6d9a4c7803f01ddb, Entity::setPos);
      }
   }

   public float getViewXRot(float arg0_m9980348925b9a1c7) {
      return this.getXRot(arg0_m9980348925b9a1c7);
   }

   public void setPortalCooldown(int arg0_mf95eeb93a9ba913f) {
      this.portalCooldown = arg0_mf95eeb93a9ba913f;
   }

   public void setIsInPowderSnow(boolean arg0_mee2763d58064c5be) {
      this.isInPowderSnow = arg0_mee2763d58064c5be;
   }

   public boolean startRiding(Entity arg0_mea9d48b68ef784e1) {
      return this.startRiding(arg0_mea9d48b68ef784e1, false);
   }

   public void forceSetRotation(float arg0_m9c0345cefc29f78f, float arg1_m9c0345cefc29f78f) {
      this.setYRot(arg0_m9c0345cefc29f78f);
      this.setYHeadRot(arg0_m9c0345cefc29f78f);
      this.setXRot(arg1_m9c0345cefc29f78f);
      this.setOldRot();
   }

   protected boolean shouldPlayLavaHurtSound() {
      return true;
   }

   private boolean vibrationAndSoundEffectsFromBlock(
      BlockPos arg0_mfc4abee398912db2,
      BlockState arg1_mfc4abee398912db2,
      boolean arg2_mfc4abee398912db2,
      boolean arg3_mfc4abee398912db2,
      Vec3 arg4_mfc4abee398912db2
   ) {
      if (arg1_mfc4abee398912db2.isAir()) {
         return false;
      }

      boolean local6_2_mfc4abee398912db2 = this.isStateClimbable(arg1_mfc4abee398912db2);
      if ((this.onGround() || local6_2_mfc4abee398912db2 || this.isCrouching() && arg4_mfc4abee398912db2.y == 0.0 || this.isOnRails()) && !this.isSwimming()) {
         if (arg2_mfc4abee398912db2) {
            this.walkingStepSound(arg0_mfc4abee398912db2, arg1_mfc4abee398912db2);
         }

         if (arg3_mfc4abee398912db2) {
            this.level().gameEvent(GameEvent.STEP, this.position(), GameEvent.Context.of(this, arg1_mfc4abee398912db2));
         }

         return true;
      } else {
         return false;
      }
   }

   public abstract boolean hurtServer(ServerLevel var1, DamageSource var2, float var3);

   public float lerpTargetYRot() {
      return this.getYRot();
   }

   public boolean isFullyFrozen() {
      return this.getTicksFrozen() >= this.getTicksRequiredToFreeze();
   }

   @Nullable
   public Entity getFirstPassenger() {
      return this.passengers.isEmpty() ? null : this.passengers.get(0);
   }

   private void applyMovementEmissionAndPlaySound(
      Entity.MovementEmission arg0_mb2e9e82313719d21, Vec3 arg1_mb2e9e82313719d21, BlockPos arg2_mb2e9e82313719d21, BlockState arg3_mb2e9e82313719d21
   ) {
      float local5_1_mb2e9e82313719d21 = 0.6F;
      float local6_2_mb2e9e82313719d21 = (float)(arg1_mb2e9e82313719d21.length() * 0.6F);
      float local7_3_mb2e9e82313719d21 = (float)(arg1_mb2e9e82313719d21.horizontalDistance() * 0.6F);
      BlockPos local8_4_mb2e9e82313719d21 = this.getOnPos();
      BlockState local9_5_mb2e9e82313719d21 = this.level().getBlockState(local8_4_mb2e9e82313719d21);
      boolean local10_6_mb2e9e82313719d21 = this.isStateClimbable(local9_5_mb2e9e82313719d21);
      this.moveDist += local10_6_mb2e9e82313719d21 ? local6_2_mb2e9e82313719d21 : local7_3_mb2e9e82313719d21;
      this.flyDist += local6_2_mb2e9e82313719d21;
      if (this.moveDist > this.nextStep && !local9_5_mb2e9e82313719d21.isAir()) {
         boolean local11_9_mb2e9e82313719d21 = local8_4_mb2e9e82313719d21.equals(arg2_mb2e9e82313719d21);
         boolean local12_10_mb2e9e82313719d21 = this.vibrationAndSoundEffectsFromBlock(
            arg2_mb2e9e82313719d21, arg3_mb2e9e82313719d21, arg0_mb2e9e82313719d21.emitsSounds(), local11_9_mb2e9e82313719d21, arg1_mb2e9e82313719d21
         );
         if (!local11_9_mb2e9e82313719d21) {
            local12_10_mb2e9e82313719d21 |= this.vibrationAndSoundEffectsFromBlock(
               local8_4_mb2e9e82313719d21, local9_5_mb2e9e82313719d21, false, arg0_mb2e9e82313719d21.emitsEvents(), arg1_mb2e9e82313719d21
            );
         }

         if (local12_10_mb2e9e82313719d21) {
            this.nextStep = this.nextStep();
         } else if (this.isInWater()) {
            this.nextStep = this.nextStep();
            if (arg0_mb2e9e82313719d21.emitsSounds()) {
               this.waterSwimSound();
            }

            if (arg0_mb2e9e82313719d21.emitsEvents()) {
               this.gameEvent(GameEvent.SWIM);
            }
         }
      } else if (local9_5_mb2e9e82313719d21.isAir()) {
         this.processFlappingMovement();
      }
   }

   public void handleDamageEvent(DamageSource arg0_mc2eda1d19d3638bb) {
   }

   public double getRandomX(double arg0_me1841df88fb3dc2b) {
      return this.getX((2.0 * this.random.nextDouble() - 1.0) * arg0_me1841df88fb3dc2b);
   }

   protected static Vec3 getCollisionHorizontalEscapeVector(double arg0_mb5ae0d7954e6e857, double arg1_mb5ae0d7954e6e857, float arg2_mb5ae0d7954e6e857) {
      double local5_1_mb5ae0d7954e6e857 = (arg0_mb5ae0d7954e6e857 + arg1_mb5ae0d7954e6e857 + 1.0E-5F) / 2.0;
      float local7_2_mb5ae0d7954e6e857 = -Mth.sin(arg2_mb5ae0d7954e6e857 * (float) (Math.PI / 180.0));
      float local8_3_mb5ae0d7954e6e857 = Mth.cos(arg2_mb5ae0d7954e6e857 * (float) (Math.PI / 180.0));
      float local9_4_mb5ae0d7954e6e857 = Math.max(Math.abs(local7_2_mb5ae0d7954e6e857), Math.abs(local8_3_mb5ae0d7954e6e857));
      return new Vec3(
         local7_2_mb5ae0d7954e6e857 * local5_1_mb5ae0d7954e6e857 / local9_4_mb5ae0d7954e6e857,
         0.0,
         local8_3_mb5ae0d7954e6e857 * local5_1_mb5ae0d7954e6e857 / local9_4_mb5ae0d7954e6e857
      );
   }

   @Nullable
   public PlayerTeam getTeam() {
      return this.level().getScoreboard().getPlayersTeam(this.getScoreboardName());
   }

   @Override
   public Stream<Entity> getPassengersAndSelf() {
      return Stream.concat(this.passengers.stream().flatMap(Entity::getPassengersAndSelf), Stream.of(this));
   }

   public boolean isInWater() {
      return this.wasTouchingWater;
   }

   private static Vec3 collideWithShapes(
      Vec3 arg0_me89123b32d33d5a2,
      AABB arg1_me89123b32d33d5a2,
      List<VoxelShape> arg2_me89123b32d33d5a2,
      boolean arg3_me89123b32d33d5a2,
      boolean arg4_me89123b32d33d5a2
   ) {
      if (arg2_me89123b32d33d5a2.isEmpty()) {
         return arg0_me89123b32d33d5a2;
      }

      double local5_2_me89123b32d33d5a2 = arg0_me89123b32d33d5a2.x;
      double local7_3_me89123b32d33d5a2 = arg0_me89123b32d33d5a2.y;
      double local9_4_me89123b32d33d5a2 = arg0_me89123b32d33d5a2.z;
      if (!arg4_me89123b32d33d5a2 && local7_3_me89123b32d33d5a2 != 0.0) {
         local7_3_me89123b32d33d5a2 = Shapes.collide(Direction.Axis.Y, arg1_me89123b32d33d5a2, arg2_me89123b32d33d5a2, local7_3_me89123b32d33d5a2);
         if (local7_3_me89123b32d33d5a2 != 0.0) {
            arg1_me89123b32d33d5a2 = arg1_me89123b32d33d5a2.move(0.0, local7_3_me89123b32d33d5a2, 0.0);
         }
      }

      boolean local11_8_me89123b32d33d5a2 = Math.abs(local5_2_me89123b32d33d5a2) < Math.abs(local9_4_me89123b32d33d5a2);
      if (!arg3_me89123b32d33d5a2) {
         if (local11_8_me89123b32d33d5a2 && local9_4_me89123b32d33d5a2 != 0.0) {
            local9_4_me89123b32d33d5a2 = Shapes.collide(Direction.Axis.Z, arg1_me89123b32d33d5a2, arg2_me89123b32d33d5a2, local9_4_me89123b32d33d5a2);
            if (local9_4_me89123b32d33d5a2 != 0.0) {
               arg1_me89123b32d33d5a2 = arg1_me89123b32d33d5a2.move(0.0, 0.0, local9_4_me89123b32d33d5a2);
            }
         }

         if (local5_2_me89123b32d33d5a2 != 0.0) {
            local5_2_me89123b32d33d5a2 = Shapes.collide(Direction.Axis.X, arg1_me89123b32d33d5a2, arg2_me89123b32d33d5a2, local5_2_me89123b32d33d5a2);
            if (!local11_8_me89123b32d33d5a2 && local5_2_me89123b32d33d5a2 != 0.0) {
               arg1_me89123b32d33d5a2 = arg1_me89123b32d33d5a2.move(local5_2_me89123b32d33d5a2, 0.0, 0.0);
            }
         }

         if (!local11_8_me89123b32d33d5a2 && local9_4_me89123b32d33d5a2 != 0.0) {
            local9_4_me89123b32d33d5a2 = Shapes.collide(Direction.Axis.Z, arg1_me89123b32d33d5a2, arg2_me89123b32d33d5a2, local9_4_me89123b32d33d5a2);
         }
      }

      return new Vec3(local5_2_me89123b32d33d5a2, local7_3_me89123b32d33d5a2, local9_4_me89123b32d33d5a2);
   }

   @Nullable
   public LivingEntity getControllingPassenger() {
      return null;
   }

   public void recordMovementThroughBlocks(Vec3 arg0_me93510590bd7c330, Vec3 arg1_me93510590bd7c330) {
      this.movementThisTick.add(new Entity.Movement(arg0_me93510590bd7c330, arg1_me93510590bd7c330));
   }

   public final float getBbWidth() {
      return this.dimensions.width();
   }

   public Entity(EntityType<?> arg0_mec7a470806c51a45, Level arg1_mec7a470806c51a45) {
      this.type = arg0_mec7a470806c51a45;
      this.level = arg1_mec7a470806c51a45;
      this.dimensions = arg0_mec7a470806c51a45.getDimensions();
      this.position = Vec3.ZERO;
      this.blockPosition = BlockPos.ZERO;
      this.chunkPosition = ChunkPos.ZERO;
      SynchedEntityData.Builder local3_1_mec7a470806c51a45 = new SynchedEntityData.Builder(this);
      local3_1_mec7a470806c51a45.define(DATA_SHARED_FLAGS_ID, (byte)0);
      local3_1_mec7a470806c51a45.define(DATA_AIR_SUPPLY_ID, this.getMaxAirSupply());
      local3_1_mec7a470806c51a45.define(DATA_CUSTOM_NAME_VISIBLE, false);
      local3_1_mec7a470806c51a45.define(DATA_CUSTOM_NAME, Optional.empty());
      local3_1_mec7a470806c51a45.define(DATA_SILENT, false);
      local3_1_mec7a470806c51a45.define(DATA_NO_GRAVITY, false);
      local3_1_mec7a470806c51a45.define(DATA_POSE, Pose.STANDING);
      local3_1_mec7a470806c51a45.define(DATA_TICKS_FROZEN, 0);
      this.defineSynchedData(local3_1_mec7a470806c51a45);
      this.entityData = local3_1_mec7a470806c51a45.build();
      this.setPos(0.0, 0.0, 0.0);
      this.eyeHeight = this.dimensions.eyeHeight();
   }

   public boolean isDiscrete() {
      return this.isShiftKeyDown();
   }

   protected void setRot(float arg0_m6037675f715c42f2, float arg1_m6037675f715c42f2) {
      this.setYRot(arg0_m6037675f715c42f2 % 360.0F);
      this.setXRot(arg1_m6037675f715c42f2 % 360.0F);
   }

   protected static Vec3 getInputVector(Vec3 arg0_m8f2f90e4c613d31d, float arg1_m8f2f90e4c613d31d, float arg2_m8f2f90e4c613d31d) {
      double local3_1_m8f2f90e4c613d31d = arg0_m8f2f90e4c613d31d.lengthSqr();
      if (local3_1_m8f2f90e4c613d31d < 1.0E-7) {
         return Vec3.ZERO;
      }

      Vec3 local5_5_m8f2f90e4c613d31d = (local3_1_m8f2f90e4c613d31d > 1.0 ? arg0_m8f2f90e4c613d31d.normalize() : arg0_m8f2f90e4c613d31d)
         .scale(arg1_m8f2f90e4c613d31d);
      float local6_6_m8f2f90e4c613d31d = Mth.sin(arg2_m8f2f90e4c613d31d * (float) (Math.PI / 180.0));
      float local7_7_m8f2f90e4c613d31d = Mth.cos(arg2_m8f2f90e4c613d31d * (float) (Math.PI / 180.0));
      return new Vec3(
         local5_5_m8f2f90e4c613d31d.x * local7_7_m8f2f90e4c613d31d - local5_5_m8f2f90e4c613d31d.z * local6_6_m8f2f90e4c613d31d,
         local5_5_m8f2f90e4c613d31d.y,
         local5_5_m8f2f90e4c613d31d.z * local7_7_m8f2f90e4c613d31d + local5_5_m8f2f90e4c613d31d.x * local6_6_m8f2f90e4c613d31d
      );
   }

   public float getYRot(float arg0_m630e01b8a86bf85f) {
      return arg0_m630e01b8a86bf85f == 1.0F ? this.getYRot() : Mth.rotLerp(arg0_m630e01b8a86bf85f, this.yRotO, this.getYRot());
   }

   protected void spawnSprintParticle() {
      BlockPos local1_1_m51b67a32d63a4611 = this.getOnPosLegacy();
      BlockState local2_2_m51b67a32d63a4611 = this.level().getBlockState(local1_1_m51b67a32d63a4611);
      if (local2_2_m51b67a32d63a4611.getRenderShape() != RenderShape.INVISIBLE) {
         Vec3 local3_3_m51b67a32d63a4611 = this.getDeltaMovement();
         BlockPos local4_4_m51b67a32d63a4611 = this.blockPosition();
         double local5_5_m51b67a32d63a4611 = this.getX() + (this.random.nextDouble() - 0.5) * this.dimensions.width();
         double local7_6_m51b67a32d63a4611 = this.getZ() + (this.random.nextDouble() - 0.5) * this.dimensions.width();
         if (local4_4_m51b67a32d63a4611.getX() != local1_1_m51b67a32d63a4611.getX()) {
            local5_5_m51b67a32d63a4611 = Mth.clamp(local5_5_m51b67a32d63a4611, local1_1_m51b67a32d63a4611.getX(), local1_1_m51b67a32d63a4611.getX() + 1.0);
         }

         if (local4_4_m51b67a32d63a4611.getZ() != local1_1_m51b67a32d63a4611.getZ()) {
            local7_6_m51b67a32d63a4611 = Mth.clamp(local7_6_m51b67a32d63a4611, local1_1_m51b67a32d63a4611.getZ(), local1_1_m51b67a32d63a4611.getZ() + 1.0);
         }

         this.level()
            .addParticle(
               new BlockParticleOption(ParticleTypes.BLOCK, local2_2_m51b67a32d63a4611),
               local5_5_m51b67a32d63a4611,
               this.getY() + 0.1,
               local7_6_m51b67a32d63a4611,
               local3_3_m51b67a32d63a4611.x * -4.0,
               1.5,
               local3_3_m51b67a32d63a4611.z * -4.0
            );
      }
   }

   public void stopSeenByPlayer(ServerPlayer arg0_mfb2dcbceed73c937) {
   }

   protected static Vec3 getDefaultPassengerAttachmentPoint(
      Entity arg0_m6a7b592d6743449a, Entity arg1_m6a7b592d6743449a, EntityAttachments arg2_m6a7b592d6743449a
   ) {
      int local3_1_m6a7b592d6743449a = arg0_m6a7b592d6743449a.getPassengers().indexOf(arg1_m6a7b592d6743449a);
      return arg2_m6a7b592d6743449a.getClamped(EntityAttachment.PASSENGER, local3_1_m6a7b592d6743449a, arg0_m6a7b592d6743449a.yRot);
   }

   public boolean isIgnoringBlockTriggers() {
      return false;
   }

   public boolean canFreeze() {
      return !this.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES);
   }

   public boolean isInvisibleTo(Player arg0_mf1e52e1640aef967) {
      if (this instanceof ArmorStand) {
         return this.isInvisible();
      }

      if (SeeInvisible.INSTANCE.get().isActiveForPrimarySession()) {
         return false;
      }

      if (arg0_mf1e52e1640aef967.isSpectator()) {
         return false;
      }

      Team local2_4_mf1e52e1640aef967 = this.getTeam();
      return local2_4_mf1e52e1640aef967 != null
            && arg0_mf1e52e1640aef967 != null
            && arg0_mf1e52e1640aef967.getTeam() == local2_4_mf1e52e1640aef967
            && local2_4_mf1e52e1640aef967.canSeeFriendlyInvisibles()
         ? false
         : this.isInvisible();
   }

   @FunctionalInterface
   public interface MoveFunction {
      void accept(Entity var1, double var2, double var4, double var6);
   }

   record Movement(Vec3 from, Vec3 to) {
   }

   public enum MovementEmission {
      NONE(false, false),
      SOUNDS(true, false),
      EVENTS(false, true),
      ALL(true, true);

      final boolean sounds;
      final boolean events;

      MovementEmission(boolean arg2_mf0189f11bbbdf80b, boolean arg3_mf0189f11bbbdf80b) {
         this.sounds = arg2_mf0189f11bbbdf80b;
         this.events = arg3_mf0189f11bbbdf80b;
      }

      public boolean emitsAnything() {
         return this.events || this.sounds;
      }

      public boolean emitsEvents() {
         return this.events;
      }

      public boolean emitsSounds() {
         return this.sounds;
      }
   }

   public enum RemovalReason {
      KILLED(true, false),
      DISCARDED(true, false),
      UNLOADED_TO_CHUNK(false, true),
      UNLOADED_WITH_PLAYER(false, false),
      CHANGED_DIMENSION(false, false);

      private final boolean destroy;
      private final boolean save;

      RemovalReason(boolean arg2_md42ec1754a8f5f0b, boolean arg3_md42ec1754a8f5f0b) {
         this.destroy = arg2_md42ec1754a8f5f0b;
         this.save = arg3_md42ec1754a8f5f0b;
      }

      public boolean shouldDestroy() {
         return this.destroy;
      }

      public boolean shouldSave() {
         return this.save;
      }
   }
}

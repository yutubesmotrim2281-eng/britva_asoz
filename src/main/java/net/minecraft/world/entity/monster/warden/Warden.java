package net.minecraft.world.entity.monster.warden;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import java.util.Collections;
import java.util.Optional;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.slf4j.Logger;

public class Warden extends Monster implements VibrationSystem {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int VIBRATION_COOLDOWN_TICKS = 40;
   private static final int TIME_TO_USE_MELEE_UNTIL_SONIC_BOOM = 200;
   private static final int MAX_HEALTH = 500;
   private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.3F;
   private static final float KNOCKBACK_RESISTANCE = 1.0F;
   private static final float ATTACK_KNOCKBACK = 1.5F;
   private static final int ATTACK_DAMAGE = 30;
   private static final int FOLLOW_RANGE = 24;
   private static final EntityDataAccessor<Integer> CLIENT_ANGER_LEVEL = SynchedEntityData.defineId(Warden.class, EntityDataSerializers.INT);
   private static final int DARKNESS_DISPLAY_LIMIT = 200;
   private static final int DARKNESS_DURATION = 260;
   private static final int DARKNESS_RADIUS = 20;
   private static final int DARKNESS_INTERVAL = 120;
   private static final int ANGERMANAGEMENT_TICK_DELAY = 20;
   private static final int DEFAULT_ANGER = 35;
   private static final int PROJECTILE_ANGER = 10;
   private static final int ON_HURT_ANGER_BOOST = 20;
   private static final int RECENT_PROJECTILE_TICK_THRESHOLD = 100;
   private static final int TOUCH_COOLDOWN_TICKS = 20;
   private static final int DIGGING_PARTICLES_AMOUNT = 30;
   private static final float DIGGING_PARTICLES_DURATION = 4.5F;
   private static final float DIGGING_PARTICLES_OFFSET = 0.7F;
   private static final int PROJECTILE_ANGER_DISTANCE = 30;
   private int tendrilAnimation;
   private int tendrilAnimationO;
   private int heartAnimation;
   private int heartAnimationO;
   public AnimationState roarAnimationState = new AnimationState();
   public AnimationState sniffAnimationState = new AnimationState();
   public AnimationState emergeAnimationState = new AnimationState();
   public AnimationState diggingAnimationState = new AnimationState();
   public AnimationState attackAnimationState = new AnimationState();
   public AnimationState sonicBoomAnimationState = new AnimationState();
   private final DynamicGameEventListener<VibrationSystem.Listener> dynamicGameEventListener;
   private final VibrationSystem.User vibrationUser;
   private VibrationSystem.Data vibrationData;
   AngerManagement angerManagement = new AngerManagement(this::canTargetEntity, Collections.emptyList());

   private int getHeartBeatDelay() {
      float local1_1_m4285fc0b98702898 = (float)this.getClientAngerLevel() / AngerLevel.ANGRY.getMinimumAnger();
      return 40 - Mth.floor(Mth.clamp(local1_1_m4285fc0b98702898, 0.0F, 1.0F) * 30.0F);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WARDEN_DEATH;
   }

   @VisibleForTesting
   public void increaseAngerAt(@Nullable Entity arg0_m216919d722093012, int arg1_m216919d722093012, boolean arg2_m216919d722093012) {
      if (!this.isNoAi() && this.canTargetEntity(arg0_m216919d722093012)) {
         WardenAi.setDigCooldown(this);
         boolean local4_3_m216919d722093012 = !(this.getTarget() instanceof Player);
         int local5_4_m216919d722093012 = this.angerManagement.increaseAnger(arg0_m216919d722093012, arg1_m216919d722093012);
         if (arg0_m216919d722093012 instanceof Player && local4_3_m216919d722093012 && AngerLevel.byAnger(local5_4_m216919d722093012).isAngry()) {
            this.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
         }

         if (arg2_m216919d722093012) {
            this.playListeningSound();
         }
      }
   }

   public Warden(EntityType<? extends Monster> arg0_m1f9b3c49104147a8, Level arg1_m1f9b3c49104147a8) {
      super(arg0_m1f9b3c49104147a8, arg1_m1f9b3c49104147a8);
      this.vibrationUser = new Warden.VibrationUser();
      this.vibrationData = new VibrationSystem.Data();
      this.dynamicGameEventListener = new DynamicGameEventListener<>(new VibrationSystem.Listener(this));
      this.xpReward = 5;
      this.getNavigation().setCanFloat(true);
      this.setPathfindingMalus(PathType.UNPASSABLE_RAIL, 0.0F);
      this.setPathfindingMalus(PathType.DAMAGE_OTHER, 8.0F);
      this.setPathfindingMalus(PathType.POWDER_SNOW, 8.0F);
      this.setPathfindingMalus(PathType.LAVA, 8.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
      this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mee3113b384851b6e) {
      return WardenAi.makeBrain(this, arg0_mee3113b384851b6e);
   }

   public AngerLevel getAngerLevel() {
      return AngerLevel.byAnger(this.getActiveAnger());
   }

   private int getActiveAnger() {
      return this.angerManagement.getActiveAnger(this.getTarget());
   }

   public void increaseAngerAt(@Nullable Entity arg0_m8e92e02b2c86ef57) {
      this.increaseAngerAt(arg0_m8e92e02b2c86ef57, 35, true);
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_m36fb893ae5262652) {
      super.recreateFromPacket(arg0_m36fb893ae5262652);
      if (arg0_m36fb893ae5262652.getData() == 1) {
         this.setPose(Pose.EMERGING);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc06ec87905a9d191) {
      super.addAdditionalSaveData(arg0_mc06ec87905a9d191);
      RegistryOps<Tag> local2_1_mc06ec87905a9d191 = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      AngerManagement.codec(this::canTargetEntity)
         .encodeStart(local2_1_mc06ec87905a9d191, this.angerManagement)
         .resultOrPartial(arg0_md10b7b50f1da2bd8 -> LOGGER.error("Failed to encode anger state for Warden: '{}'", arg0_md10b7b50f1da2bd8))
         .ifPresent(arg1_mf435a012a7583773 -> arg0_mc06ec87905a9d191.put("anger", arg1_mf435a012a7583773));
      VibrationSystem.Data.CODEC
         .encodeStart(local2_1_mc06ec87905a9d191, this.vibrationData)
         .resultOrPartial(arg0_m2a04a248322c9166 -> LOGGER.error("Failed to encode vibration listener for Warden: '{}'", arg0_m2a04a248322c9166))
         .ifPresent(arg1_ma10f0103bf8862c5 -> arg0_mc06ec87905a9d191.put("listener", arg1_ma10f0103bf8862c5));
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 500.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.ATTACK_KNOCKBACK, 1.5)
         .add(Attributes.ATTACK_DAMAGE, 30.0)
         .add(Attributes.FOLLOW_RANGE, 24.0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m3d2465a12e9ca15a) {
      super.readAdditionalSaveData(arg0_m3d2465a12e9ca15a);
      RegistryOps<Tag> local2_1_m3d2465a12e9ca15a = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      if (arg0_m3d2465a12e9ca15a.contains("anger")) {
         AngerManagement.codec(this::canTargetEntity)
            .parse(local2_1_m3d2465a12e9ca15a, arg0_m3d2465a12e9ca15a.get("anger"))
            .resultOrPartial(arg0_me92e963a7c0213d8 -> LOGGER.error("Failed to parse anger state for Warden: '{}'", arg0_me92e963a7c0213d8))
            .ifPresent(arg0_m2840bc054a7aa67e -> this.angerManagement = arg0_m2840bc054a7aa67e);
         this.syncClientAngerLevel();
      }

      if (arg0_m3d2465a12e9ca15a.contains("listener", 10)) {
         VibrationSystem.Data.CODEC
            .parse(local2_1_m3d2465a12e9ca15a, arg0_m3d2465a12e9ca15a.getCompound("listener"))
            .resultOrPartial(arg0_mae7a0253d1e80054 -> LOGGER.error("Failed to parse vibration listener for Warden: '{}'", arg0_mae7a0253d1e80054))
            .ifPresent(arg0_m7b77d3d7ee3d88dc -> this.vibrationData = arg0_m7b77d3d7ee3d88dc);
      }
   }

   public static void applyDarknessAround(
      ServerLevel arg0_m703485b2a517fd54, Vec3 arg1_m703485b2a517fd54, @Nullable Entity arg2_m703485b2a517fd54, int arg3_m703485b2a517fd54
   ) {
      MobEffectInstance local4_1_m703485b2a517fd54 = new MobEffectInstance(MobEffects.DARKNESS, 260, 0, false, false);
      MobEffectUtil.addEffectToPlayersAround(
         arg0_m703485b2a517fd54, arg2_m703485b2a517fd54, arg1_m703485b2a517fd54, arg3_m703485b2a517fd54, local4_1_m703485b2a517fd54, 200
      );
   }

   public int getClientAngerLevel() {
      return this.entityData.get(CLIENT_ANGER_LEVEL);
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   @Override
   public boolean dampensVibrations() {
      return true;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_md7de36626ce00a75) {
      return false;
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_mf1ef7e8be4452fd7) {
      return new GroundPathNavigation(this, arg0_mf1ef7e8be4452fd7) {
         @Override
         protected PathFinder createPathFinder(int arg0_m1a15bf72ae180a0e) {
            this.nodeEvaluator = new WalkNodeEvaluator();
            return new PathFinder(this.nodeEvaluator, arg0_m1a15bf72ae180a0e) {
               @Override
               protected float distance(Node arg0_m2dd2ea88bcc82416, Node arg1_m2dd2ea88bcc82416) {
                  return arg0_m2dd2ea88bcc82416.distanceToXZ(arg1_m2dd2ea88bcc82416);
               }
            };
         }
      };
   }

   @Override
   public Brain<Warden> getBrain() {
      return (Brain<Warden>)super.getBrain();
   }

   private void syncClientAngerLevel() {
      this.entityData.set(CLIENT_ANGER_LEVEL, this.getActiveAnger());
   }

   @Override
   protected float nextStep() {
      return this.moveDist + 0.55F;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_me315ffba3550b30d) {
      return SoundEvents.WARDEN_HURT;
   }

   boolean isDiggingOrEmerging() {
      return this.hasPose(Pose.DIGGING) || this.hasPose(Pose.EMERGING);
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mab5df13e48b37472,
      DifficultyInstance arg1_mab5df13e48b37472,
      EntitySpawnReason arg2_mab5df13e48b37472,
      @Nullable SpawnGroupData arg3_mab5df13e48b37472
   ) {
      this.getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
      if (arg2_mab5df13e48b37472 == EntitySpawnReason.TRIGGERED) {
         this.setPose(Pose.EMERGING);
         this.getBrain().setMemoryWithExpiry(MemoryModuleType.IS_EMERGING, Unit.INSTANCE, WardenAi.EMERGE_DURATION);
         this.playSound(SoundEvents.WARDEN_AGITATED, 5.0F, 1.0F);
      }

      return super.finalizeSpawn(arg0_mab5df13e48b37472, arg1_mab5df13e48b37472, arg2_mab5df13e48b37472, arg3_mab5df13e48b37472);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m1c7610eb9ae07c7d) {
      if (DATA_POSE.equals(arg0_m1c7610eb9ae07c7d)) {
         switch (this.getPose()) {
            case EMERGING:
               this.emergeAnimationState.start(this.tickCount);
               break;
            case DIGGING:
               this.diggingAnimationState.start(this.tickCount);
               break;
            case ROARING:
               this.roarAnimationState.start(this.tickCount);
               break;
            case SNIFFING:
               this.sniffAnimationState.start(this.tickCount);
         }
      }

      super.onSyncedDataUpdated(arg0_m1c7610eb9ae07c7d);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m7965f6e0fa194ef4) {
      super.defineSynchedData(arg0_m7965f6e0fa194ef4);
      arg0_m7965f6e0fa194ef4.define(CLIENT_ANGER_LEVEL, 0);
   }

   @Contract("null->false")
   public boolean canTargetEntity(@Nullable Entity arg0_m001a4024419cf583) {
      return arg0_m001a4024419cf583 instanceof LivingEntity local2_1_m001a4024419cf583
         && this.level() == arg0_m001a4024419cf583.level()
         && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(arg0_m001a4024419cf583)
         && !this.isAlliedTo(arg0_m001a4024419cf583)
         && local2_1_m001a4024419cf583.getType() != EntityType.ARMOR_STAND
         && local2_1_m001a4024419cf583.getType() != EntityType.WARDEN
         && !local2_1_m001a4024419cf583.isInvulnerable()
         && !local2_1_m001a4024419cf583.isDeadOrDying()
         && this.level().getWorldBorder().isWithinBounds(local2_1_m001a4024419cf583.getBoundingBox());
   }

   @Override
   public VibrationSystem.Data getVibrationData() {
      return this.vibrationData;
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_mdfc2dea3285ed332) {
      return new ClientboundAddEntityPacket(this, arg0_mdfc2dea3285ed332, this.hasPose(Pose.EMERGING) ? 1 : 0);
   }

   @Override
   public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> arg0_ma36a7f5c2e23edf5) {
      if (this.level() instanceof ServerLevel local2_1_ma36a7f5c2e23edf5) {
         arg0_ma36a7f5c2e23edf5.accept(this.dynamicGameEventListener, local2_1_ma36a7f5c2e23edf5);
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_md070795a9a51ead4, BlockState arg1_md070795a9a51ead4) {
      this.playSound(SoundEvents.WARDEN_STEP, 10.0F, 1.0F);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_ma5074ab748d89731) {
      ProfilerFiller local2_1_ma5074ab748d89731 = Profiler.get();
      local2_1_ma5074ab748d89731.push("wardenBrain");
      this.getBrain().tick(arg0_ma5074ab748d89731, this);
      local2_1_ma5074ab748d89731.pop();
      super.customServerAiStep(arg0_ma5074ab748d89731);
      if ((this.tickCount + this.getId()) % 120 == 0) {
         applyDarknessAround(arg0_ma5074ab748d89731, this.position(), this, 20);
      }

      if (this.tickCount % 20 == 0) {
         this.angerManagement.tick(arg0_ma5074ab748d89731, this::canTargetEntity);
         this.syncClientAngerLevel();
      }

      WardenAi.updateActivity(this);
   }

   public void clearAnger(Entity arg0_m718f27216a24fa24) {
      this.angerManagement.clearAnger(arg0_m718f27216a24fa24);
   }

   public Optional<LivingEntity> getEntityAngryAt() {
      return this.getAngerLevel().isAngry() ? this.angerManagement.getActiveEntity() : Optional.empty();
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_ma26a2fff2d1162e6, LevelReader arg1_ma26a2fff2d1162e6) {
      return 0.0F;
   }

   private void clientDiggingParticles(AnimationState arg0_m7ab52703153ad0a0) {
      if ((float)arg0_m7ab52703153ad0a0.getTimeInMillis(this.tickCount) < 4500.0F) {
         RandomSource local2_1_m7ab52703153ad0a0 = this.getRandom();
         BlockState local3_2_m7ab52703153ad0a0 = this.getBlockStateOn();
         if (local3_2_m7ab52703153ad0a0.getRenderShape() != RenderShape.INVISIBLE) {
            for (int local4_3_m7ab52703153ad0a0 = 0; local4_3_m7ab52703153ad0a0 < 30; local4_3_m7ab52703153ad0a0++) {
               double local5_4_m7ab52703153ad0a0 = this.getX() + Mth.randomBetween(local2_1_m7ab52703153ad0a0, -0.7F, 0.7F);
               double local7_5_m7ab52703153ad0a0 = this.getY();
               double local9_6_m7ab52703153ad0a0 = this.getZ() + Mth.randomBetween(local2_1_m7ab52703153ad0a0, -0.7F, 0.7F);
               this.level()
                  .addParticle(
                     new BlockParticleOption(ParticleTypes.BLOCK, local3_2_m7ab52703153ad0a0),
                     local5_4_m7ab52703153ad0a0,
                     local7_5_m7ab52703153ad0a0,
                     local9_6_m7ab52703153ad0a0,
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }
      }
   }

   public float getHeartAnimation(float arg0_m62b256663f04a2a9) {
      return Mth.lerp(arg0_m62b256663f04a2a9, this.heartAnimationO, this.heartAnimation) / 10.0F;
   }

   @VisibleForTesting
   public AngerManagement getAngerManagement() {
      return this.angerManagement;
   }

   @Override
   public boolean ignoreExplosion(Explosion arg0_m685051bcea385539) {
      return this.isDiggingOrEmerging();
   }

   @Override
   protected boolean canRide(Entity arg0_madcf4e26e9f9aeb5) {
      return false;
   }

   public float getTendrilAnimation(float arg0_mc43047361e79c8fa) {
      return Mth.lerp(arg0_mc43047361e79c8fa, this.tendrilAnimationO, this.tendrilAnimation) / 10.0F;
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return !this.hasPose(Pose.ROARING) && !this.isDiggingOrEmerging() ? this.getAngerLevel().getAmbientSound() : null;
   }

   private void playListeningSound() {
      if (!this.hasPose(Pose.ROARING)) {
         this.playSound(this.getAngerLevel().getListeningSound(), 10.0F, this.getVoicePitch());
      }
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m175736085c69fc62, Entity arg1_m175736085c69fc62) {
      arg0_m175736085c69fc62.broadcastEntityEvent(this, (byte)4);
      this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 10.0F, this.getVoicePitch());
      SonicBoom.setCooldown(this, 40);
      return super.doHurtTarget(arg0_m175736085c69fc62, arg1_m175736085c69fc62);
   }

   public void setAttackTarget(LivingEntity arg0_m61ea0ee4cabd2ec9) {
      this.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
      this.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, arg0_m61ea0ee4cabd2ec9);
      this.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
      SonicBoom.setCooldown(this, 200);
   }

   @Override
   protected void doPush(Entity arg0_m5b84819e8e279729) {
      if (!this.isNoAi() && !this.getBrain().hasMemoryValue(MemoryModuleType.TOUCH_COOLDOWN)) {
         this.getBrain().setMemoryWithExpiry(MemoryModuleType.TOUCH_COOLDOWN, Unit.INSTANCE, 20L);
         this.increaseAngerAt(arg0_m5b84819e8e279729);
         WardenAi.setDisturbanceLocation(this, arg0_m5b84819e8e279729.blockPosition());
      }

      super.doPush(arg0_m5b84819e8e279729);
   }

   @Override
   protected float getSoundVolume() {
      return 4.0F;
   }

   @Override
   public boolean isPushable() {
      return !this.isDiggingOrEmerging() && super.isPushable();
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m402254d4e0039125) {
      EntityDimensions local2_1_m402254d4e0039125 = super.getDefaultDimensions(arg0_m402254d4e0039125);
      return this.isDiggingOrEmerging() ? EntityDimensions.fixed(local2_1_m402254d4e0039125.width(), 1.0F) : local2_1_m402254d4e0039125;
   }

   @Override
   public VibrationSystem.User getVibrationUser() {
      return this.vibrationUser;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m3e2c00002cb055c2, DamageSource arg1_m3e2c00002cb055c2, float arg2_m3e2c00002cb055c2) {
      boolean local4_1_m3e2c00002cb055c2 = super.hurtServer(arg0_m3e2c00002cb055c2, arg1_m3e2c00002cb055c2, arg2_m3e2c00002cb055c2);
      if (!this.isNoAi() && !this.isDiggingOrEmerging()) {
         Entity local5_2_m3e2c00002cb055c2 = arg1_m3e2c00002cb055c2.getEntity();
         this.increaseAngerAt(local5_2_m3e2c00002cb055c2, AngerLevel.ANGRY.getMinimumAnger() + 20, false);
         if (this.brain.getMemory(MemoryModuleType.ATTACK_TARGET).isEmpty()
            && local5_2_m3e2c00002cb055c2 instanceof LivingEntity local6_3_m3e2c00002cb055c2
            && (arg1_m3e2c00002cb055c2.isDirect() || this.closerThan(local6_3_m3e2c00002cb055c2, 5.0))) {
            this.setAttackTarget(local6_3_m3e2c00002cb055c2);
         }
      }

      return local4_1_m3e2c00002cb055c2;
   }

   @Override
   public boolean isInvulnerableTo(ServerLevel arg0_ma2988424b27f5b00, DamageSource arg1_ma2988424b27f5b00) {
      return this.isDiggingOrEmerging() && !arg1_ma2988424b27f5b00.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
         ? true
         : super.isInvulnerableTo(arg0_ma2988424b27f5b00, arg1_ma2988424b27f5b00);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_m8c5baffd388205e1) {
      return super.checkSpawnObstruction(arg0_m8c5baffd388205e1)
         && arg0_m8c5baffd388205e1.noCollision(this, this.getType().getDimensions().makeBoundingBox(this.position()));
   }

   @Override
   public void tick() {
      if (this.level() instanceof ServerLevel local1_1_mf52cf5b14ced822d) {
         VibrationSystem.Ticker.tick(local1_1_mf52cf5b14ced822d, this.vibrationData, this.vibrationUser);
         if (this.isPersistenceRequired() || this.requiresCustomPersistence()) {
            WardenAi.setDigCooldown(this);
         }
      }

      super.tick();
      if (this.level().isClientSide()) {
         if (this.tickCount % this.getHeartBeatDelay() == 0) {
            this.heartAnimation = 10;
            if (!this.isSilent()) {
               this.level()
                  .playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_HEARTBEAT, this.getSoundSource(), 5.0F, this.getVoicePitch(), false);
            }
         }

         this.tendrilAnimationO = this.tendrilAnimation;
         if (this.tendrilAnimation > 0) {
            this.tendrilAnimation--;
         }

         this.heartAnimationO = this.heartAnimation;
         if (this.heartAnimation > 0) {
            this.heartAnimation--;
         }

         switch (this.getPose()) {
            case EMERGING:
               this.clientDiggingParticles(this.emergeAnimationState);
               break;
            case DIGGING:
               this.clientDiggingParticles(this.diggingAnimationState);
         }
      }
   }

   @Override
   public boolean canDisableShield() {
      return true;
   }

   @Override
   public void handleEntityEvent(byte arg0_meead5302483efaf0) {
      if (arg0_meead5302483efaf0 == 4) {
         this.roarAnimationState.stop();
         this.attackAnimationState.start(this.tickCount);
      } else if (arg0_meead5302483efaf0 == 61) {
         this.tendrilAnimation = 10;
      } else if (arg0_meead5302483efaf0 == 62) {
         this.sonicBoomAnimationState.start(this.tickCount);
      } else {
         super.handleEntityEvent(arg0_meead5302483efaf0);
      }
   }

   class VibrationUser implements VibrationSystem.User {
      private static final int GAME_EVENT_LISTENER_RANGE = 16;
      private final PositionSource positionSource = new EntityPositionSource(Warden.this, Warden.this.getEyeHeight());

      @Override
      public PositionSource getPositionSource() {
         return this.positionSource;
      }

      @Override
      public TagKey<GameEvent> getListenableEvents() {
         return GameEventTags.WARDEN_CAN_LISTEN;
      }

      @Override
      public boolean canReceiveVibration(
         ServerLevel arg0_m2c441ccf89bcba86,
         BlockPos arg1_m2c441ccf89bcba86,
         Holder<GameEvent> arg2_m2c441ccf89bcba86,
         GameEvent.Context arg3_m2c441ccf89bcba86
      ) {
         return !Warden.this.isNoAi()
               && !Warden.this.isDeadOrDying()
               && !Warden.this.getBrain().hasMemoryValue(MemoryModuleType.VIBRATION_COOLDOWN)
               && !Warden.this.isDiggingOrEmerging()
               && arg0_m2c441ccf89bcba86.getWorldBorder().isWithinBounds(arg1_m2c441ccf89bcba86)
            ? !(
               arg3_m2c441ccf89bcba86.sourceEntity() instanceof LivingEntity local5_1_m2c441ccf89bcba86
                  && !Warden.this.canTargetEntity(local5_1_m2c441ccf89bcba86)
            )
            : false;
      }

      @Override
      public int getListenerRadius() {
         return 16;
      }

      @Override
      public boolean canTriggerAvoidVibration() {
         return true;
      }

      @Override
      public void onReceiveVibration(
         ServerLevel arg0_m4f3db1576ee590ab,
         BlockPos arg1_m4f3db1576ee590ab,
         Holder<GameEvent> arg2_m4f3db1576ee590ab,
         @Nullable Entity arg3_m4f3db1576ee590ab,
         @Nullable Entity arg4_m4f3db1576ee590ab,
         float arg5_m4f3db1576ee590ab
      ) {
         if (!Warden.this.isDeadOrDying()) {
            Warden.this.brain.setMemoryWithExpiry(MemoryModuleType.VIBRATION_COOLDOWN, Unit.INSTANCE, 40L);
            arg0_m4f3db1576ee590ab.broadcastEntityEvent(Warden.this, (byte)61);
            Warden.this.playSound(SoundEvents.WARDEN_TENDRIL_CLICKS, 5.0F, Warden.this.getVoicePitch());
            BlockPos local7_1_m4f3db1576ee590ab = arg1_m4f3db1576ee590ab;
            if (arg4_m4f3db1576ee590ab != null) {
               if (Warden.this.closerThan(arg4_m4f3db1576ee590ab, 30.0)) {
                  if (Warden.this.getBrain().hasMemoryValue(MemoryModuleType.RECENT_PROJECTILE)) {
                     if (Warden.this.canTargetEntity(arg4_m4f3db1576ee590ab)) {
                        local7_1_m4f3db1576ee590ab = arg4_m4f3db1576ee590ab.blockPosition();
                     }

                     Warden.this.increaseAngerAt(arg4_m4f3db1576ee590ab);
                  } else {
                     Warden.this.increaseAngerAt(arg4_m4f3db1576ee590ab, 10, true);
                  }
               }

               Warden.this.getBrain().setMemoryWithExpiry(MemoryModuleType.RECENT_PROJECTILE, Unit.INSTANCE, 100L);
            } else {
               Warden.this.increaseAngerAt(arg3_m4f3db1576ee590ab);
            }

            if (!Warden.this.getAngerLevel().isAngry()) {
               Optional<LivingEntity> local8_7_m4f3db1576ee590ab = Warden.this.angerManagement.getActiveEntity();
               if (arg4_m4f3db1576ee590ab != null || local8_7_m4f3db1576ee590ab.isEmpty() || local8_7_m4f3db1576ee590ab.get() == arg3_m4f3db1576ee590ab) {
                  WardenAi.setDisturbanceLocation(Warden.this, local7_1_m4f3db1576ee590ab);
               }
            }
         }
      }
   }
}

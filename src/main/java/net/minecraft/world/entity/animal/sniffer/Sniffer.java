package net.minecraft.world.entity.animal.sniffer;

import com.mojang.serialization.Dynamic;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;

public class Sniffer extends Animal {
   private static final int DIGGING_PARTICLES_DELAY_TICKS = 1700;
   private static final int DIGGING_PARTICLES_DURATION_TICKS = 6000;
   private static final int DIGGING_PARTICLES_AMOUNT = 30;
   private static final int DIGGING_DROP_SEED_OFFSET_TICKS = 120;
   private static final int SNIFFER_BABY_AGE_TICKS = 48000;
   private static final float DIGGING_BB_HEIGHT_OFFSET = 0.4F;
   private static final EntityDimensions DIGGING_DIMENSIONS = EntityDimensions.scalable(EntityType.SNIFFER.getWidth(), EntityType.SNIFFER.getHeight() - 0.4F)
      .withEyeHeight(0.81F);
   private static final EntityDataAccessor<Sniffer.State> DATA_STATE = SynchedEntityData.defineId(Sniffer.class, EntityDataSerializers.SNIFFER_STATE);
   private static final EntityDataAccessor<Integer> DATA_DROP_SEED_AT_TICK = SynchedEntityData.defineId(Sniffer.class, EntityDataSerializers.INT);
   public final AnimationState feelingHappyAnimationState = new AnimationState();
   public final AnimationState scentingAnimationState = new AnimationState();
   public final AnimationState sniffingAnimationState = new AnimationState();
   public final AnimationState diggingAnimationState = new AnimationState();
   public final AnimationState risingAnimationState = new AnimationState();

   private Sniffer onScentingStart() {
      this.playSound(SoundEvents.SNIFFER_SCENTING, 1.0F, this.isBaby() ? 1.3F : 1.0F);
      return this;
   }

   private boolean canDig(BlockPos arg0_m55511dafd3cb9c6b) {
      return this.level().getBlockState(arg0_m55511dafd3cb9c6b).is(BlockTags.SNIFFER_DIGGABLE_BLOCK)
         && this.getExploredPositions()
            .noneMatch(arg1_m8f84ff2a143c7e90 -> GlobalPos.of(this.level().dimension(), arg0_m55511dafd3cb9c6b).equals(arg1_m8f84ff2a143c7e90))
         && Optional.ofNullable(this.getNavigation().createPath(arg0_m55511dafd3cb9c6b, 1)).map(Path::canReach).orElse(false);
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mf8847f6c3e839a59) {
      return SnifferAi.makeBrain(this.brainProvider().makeBrain(arg0_mf8847f6c3e839a59));
   }

   private void playSearchingSound() {
      if (this.level().isClientSide() && this.tickCount % 20 == 0) {
         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SNIFFER_SEARCHING, this.getSoundSource(), 1.0F, 1.0F, false);
      }
   }

   private void resetAnimations() {
      this.diggingAnimationState.stop();
      this.sniffingAnimationState.stop();
      this.risingAnimationState.stop();
      this.feelingHappyAnimationState.stop();
      this.scentingAnimationState.stop();
   }

   public Sniffer transitionTo(Sniffer.State arg0_m8ed3ac5c44e416b0) {
      switch (arg0_m8ed3ac5c44e416b0) {
         case IDLING:
            this.setState(Sniffer.State.IDLING);
            break;
         case FEELING_HAPPY:
            this.playSound(SoundEvents.SNIFFER_HAPPY, 1.0F, 1.0F);
            this.setState(Sniffer.State.FEELING_HAPPY);
            break;
         case SCENTING:
            this.setState(Sniffer.State.SCENTING).onScentingStart();
            break;
         case SNIFFING:
            this.playSound(SoundEvents.SNIFFER_SNIFFING, 1.0F, 1.0F);
            this.setState(Sniffer.State.SNIFFING);
            break;
         case SEARCHING:
            this.setState(Sniffer.State.SEARCHING);
            break;
         case DIGGING:
            this.setState(Sniffer.State.DIGGING).onDiggingStart();
            break;
         case RISING:
            this.playSound(SoundEvents.SNIFFER_DIGGING_STOP, 1.0F, 1.0F);
            this.setState(Sniffer.State.RISING);
      }

      return this;
   }

   @Override
   public void onPathfindingDone() {
      this.setPathfindingMalus(PathType.WATER, -1.0F);
   }

   private Sniffer emitDiggingParticles(AnimationState arg0_mb20b899d7c59c0ae) {
      boolean local2_3_mb20b899d7c59c0ae = arg0_mb20b899d7c59c0ae.getTimeInMillis(this.tickCount) > 1700L
         && arg0_mb20b899d7c59c0ae.getTimeInMillis(this.tickCount) < 6000L;
      if (local2_3_mb20b899d7c59c0ae) {
         BlockPos local3_4_mb20b899d7c59c0ae = this.getHeadBlock();
         BlockState local4_5_mb20b899d7c59c0ae = this.level().getBlockState(local3_4_mb20b899d7c59c0ae.below());
         if (local4_5_mb20b899d7c59c0ae.getRenderShape() != RenderShape.INVISIBLE) {
            for (int local5_6_mb20b899d7c59c0ae = 0; local5_6_mb20b899d7c59c0ae < 30; local5_6_mb20b899d7c59c0ae++) {
               Vec3 local6_7_mb20b899d7c59c0ae = Vec3.atCenterOf(local3_4_mb20b899d7c59c0ae).add(0.0, -0.65F, 0.0);
               this.level()
                  .addParticle(
                     new BlockParticleOption(ParticleTypes.BLOCK, local4_5_mb20b899d7c59c0ae),
                     local6_7_mb20b899d7c59c0ae.x,
                     local6_7_mb20b899d7c59c0ae.y,
                     local6_7_mb20b899d7c59c0ae.z,
                     0.0,
                     0.0,
                     0.0
                  );
            }

            if (this.tickCount % 10 == 0) {
               this.level()
                  .playLocalSound(
                     this.getX(), this.getY(), this.getZ(), local4_5_mb20b899d7c59c0ae.getSoundType().getHitSound(), this.getSoundSource(), 0.5F, 0.5F, false
                  );
            }
         }
      }

      if (this.tickCount % 10 == 0) {
         this.level().gameEvent(GameEvent.ENTITY_ACTION, this.getHeadBlock(), GameEvent.Context.of(this));
      }

      return this;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m6a5d9cb234bed329, InteractionHand arg1_m6a5d9cb234bed329) {
      ItemStack local3_1_m6a5d9cb234bed329 = arg0_m6a5d9cb234bed329.getItemInHand(arg1_m6a5d9cb234bed329);
      boolean local4_2_m6a5d9cb234bed329 = this.isFood(local3_1_m6a5d9cb234bed329);
      InteractionResult local5_3_m6a5d9cb234bed329 = super.mobInteract(arg0_m6a5d9cb234bed329, arg1_m6a5d9cb234bed329);
      if (local5_3_m6a5d9cb234bed329.consumesAction() && local4_2_m6a5d9cb234bed329) {
         this.playEatingSound();
      }

      return local5_3_m6a5d9cb234bed329;
   }

   private Vec3 getHeadPosition() {
      return this.position().add(this.getForward().scale(2.25));
   }

   private void dropSeed() {
      if (this.level() instanceof ServerLevel local1_1_m3e44de47dc70d4c8 && this.entityData.get(DATA_DROP_SEED_AT_TICK) == this.tickCount) {
         BlockPos local2_2_m3e44de47dc70d4c8 = this.getHeadBlock();
         this.dropFromGiftLootTable(
            local1_1_m3e44de47dc70d4c8,
            BuiltInLootTables.SNIFFER_DIGGING,
            (arg1_m99c00fd018595165, arg2_m99c00fd018595165) -> {
               ItemEntity local4_1_m99c00fd018595165 = new ItemEntity(
                  this.level(), local2_2_m3e44de47dc70d4c8.getX(), local2_2_m3e44de47dc70d4c8.getY(), local2_2_m3e44de47dc70d4c8.getZ(), arg2_m99c00fd018595165
               );
               local4_1_m99c00fd018595165.setDefaultPickUpDelay();
               arg1_m99c00fd018595165.addFreshEntity(local4_1_m99c00fd018595165);
            }
         );
         this.playSound(SoundEvents.SNIFFER_DROP_SEED, 1.0F, 1.0F);
      }
   }

   private Sniffer.State getState() {
      return this.entityData.get(DATA_STATE);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_mebde6ec130b95588) {
      ProfilerFiller local2_1_mebde6ec130b95588 = Profiler.get();
      local2_1_mebde6ec130b95588.push("snifferBrain");
      this.getBrain().tick(arg0_mebde6ec130b95588, this);
      local2_1_mebde6ec130b95588.popPush("snifferActivityUpdate");
      SnifferAi.updateActivity(this);
      local2_1_mebde6ec130b95588.pop();
      super.customServerAiStep(arg0_mebde6ec130b95588);
   }

   private Sniffer storeExploredPosition(BlockPos arg0_me6826bc9ec82f031) {
      List<GlobalPos> local2_1_me6826bc9ec82f031 = this.getExploredPositions().limit(20L).collect(Collectors.toList());
      local2_1_me6826bc9ec82f031.add(0, GlobalPos.of(this.level().dimension(), arg0_me6826bc9ec82f031));
      this.getBrain().setMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS, local2_1_me6826bc9ec82f031);
      return this;
   }

   public Sniffer(EntityType<? extends Animal> arg0_mfdfc0bc2729eb289, Level arg1_mfdfc0bc2729eb289) {
      super(arg0_mfdfc0bc2729eb289, arg1_mfdfc0bc2729eb289);
      this.getNavigation().setCanFloat(true);
      this.setPathfindingMalus(PathType.WATER, -1.0F);
      this.setPathfindingMalus(PathType.DANGER_POWDER_SNOW, -1.0F);
      this.setPathfindingMalus(PathType.DAMAGE_CAUTIOUS, -1.0F);
   }

   private Stream<GlobalPos> getExploredPositions() {
      return this.getBrain().getMemory(MemoryModuleType.SNIFFER_EXPLORED_POSITIONS).stream().flatMap(Collection::stream);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return Set.of(Sniffer.State.DIGGING, Sniffer.State.SEARCHING).contains(this.getState()) ? null : SoundEvents.SNIFFER_IDLE;
   }

   @Override
   public void onPathfindingStart() {
      super.onPathfindingStart();
      if (this.isOnFire() || this.isInWater()) {
         this.setPathfindingMalus(PathType.WATER, 0.0F);
      }
   }

   public boolean isSearching() {
      return this.getState() == Sniffer.State.SEARCHING;
   }

   @Override
   public void spawnChildFromBreeding(ServerLevel arg0_m20083dff32d30fe3, Animal arg1_m20083dff32d30fe3) {
      ItemStack local3_1_m20083dff32d30fe3 = new ItemStack(Items.SNIFFER_EGG);
      ItemEntity local4_2_m20083dff32d30fe3 = new ItemEntity(
         arg0_m20083dff32d30fe3, this.position().x(), this.position().y(), this.position().z(), local3_1_m20083dff32d30fe3
      );
      local4_2_m20083dff32d30fe3.setDefaultPickUpDelay();
      this.finalizeSpawnChildFromBreeding(arg0_m20083dff32d30fe3, arg1_m20083dff32d30fe3, null);
      this.playSound(SoundEvents.SNIFFER_EGG_PLOP, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.5F);
      arg0_m20083dff32d30fe3.addFreshEntity(local4_2_m20083dff32d30fe3);
   }

   @Override
   public void die(DamageSource arg0_mad8246ac06deea6c) {
      this.transitionTo(Sniffer.State.IDLING);
      super.die(arg0_mad8246ac06deea6c);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_maaa90db9c073a9db) {
      if (DATA_STATE.equals(arg0_maaa90db9c073a9db)) {
         Sniffer.State local2_1_maaa90db9c073a9db = this.getState();
         this.resetAnimations();
         switch (local2_1_maaa90db9c073a9db) {
            case FEELING_HAPPY:
               this.feelingHappyAnimationState.startIfStopped(this.tickCount);
               break;
            case SCENTING:
               this.scentingAnimationState.startIfStopped(this.tickCount);
               break;
            case SNIFFING:
               this.sniffingAnimationState.startIfStopped(this.tickCount);
            case SEARCHING:
            default:
               break;
            case DIGGING:
               this.diggingAnimationState.startIfStopped(this.tickCount);
               break;
            case RISING:
               this.risingAnimationState.startIfStopped(this.tickCount);
         }

         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(arg0_maaa90db9c073a9db);
   }

   public Sniffer onDiggingComplete(boolean arg0_m02206e6e9c2a6d8a) {
      if (arg0_m02206e6e9c2a6d8a) {
         this.storeExploredPosition(this.getOnPos());
      }

      return this;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mee85064d2c6f65c6) {
      return SoundEvents.SNIFFER_HURT;
   }

   private BlockPos getHeadBlock() {
      Vec3 local1_1_m8eff9f3e88cd9295 = this.getHeadPosition();
      return BlockPos.containing(local1_1_m8eff9f3e88cd9295.x(), this.getY() + 0.2F, local1_1_m8eff9f3e88cd9295.z());
   }

   @Override
   public void jumpFromGround() {
      super.jumpFromGround();
      double local1_1_m7856a3f328363afa = this.moveControl.getSpeedModifier();
      if (local1_1_m7856a3f328363afa > 0.0) {
         double local3_2_m7856a3f328363afa = this.getDeltaMovement().horizontalDistanceSqr();
         if (local3_2_m7856a3f328363afa < 0.01) {
            this.moveRelative(0.1F, new Vec3(0.0, 0.0, 1.0));
         }
      }
   }

   @Override
   protected void playEatingSound() {
      this.level().playSound(null, this, SoundEvents.SNIFFER_EAT, SoundSource.NEUTRAL, 1.0F, Mth.randomBetween(this.level().random, 0.8F, 1.2F));
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 0.1F).add(Attributes.MAX_HEALTH, 14.0);
   }

   public boolean isTempted() {
      return this.brain.getMemory(MemoryModuleType.IS_TEMPTED).orElse(false);
   }

   public boolean canSniff() {
      return !this.isTempted() && !this.isPanicking() && !this.isInWater() && !this.isInLove() && this.onGround() && !this.isPassenger() && !this.isLeashed();
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m702faf5e5a19dfb3) {
      return this.getState() == Sniffer.State.DIGGING ? DIGGING_DIMENSIONS.scale(this.getAgeScale()) : super.getDefaultDimensions(arg0_m702faf5e5a19dfb3);
   }

   public boolean canPlayDiggingSound() {
      return this.getState() == Sniffer.State.DIGGING || this.getState() == Sniffer.State.SEARCHING;
   }

   @Override
   public boolean isFood(ItemStack arg0_m1c811797a57cb294) {
      return arg0_m1c811797a57cb294.is(ItemTags.SNIFFER_FOOD);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.SNIFFER_DEATH;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m5d1c4b4659122b38) {
      super.defineSynchedData(arg0_m5d1c4b4659122b38);
      arg0_m5d1c4b4659122b38.define(DATA_STATE, Sniffer.State.IDLING);
      arg0_m5d1c4b4659122b38.define(DATA_DROP_SEED_AT_TICK, 0);
   }

   @Override
   public int getMaxHeadYRot() {
      return 50;
   }

   private Sniffer setState(Sniffer.State arg0_mc44cc99d4b044a1c) {
      this.entityData.set(DATA_STATE, arg0_mc44cc99d4b044a1c);
      return this;
   }

   @Override
   public boolean canMate(Animal arg0_m7fba3cf41e0e4c4b) {
      if (!(arg0_m7fba3cf41e0e4c4b instanceof Sniffer local2_1_m7fba3cf41e0e4c4b)) {
         return false;
      } else {
         Set<Sniffer.State> local3_4_m7fba3cf41e0e4c4b = Set.of(Sniffer.State.IDLING, Sniffer.State.SCENTING, Sniffer.State.FEELING_HAPPY);
         return local3_4_m7fba3cf41e0e4c4b.contains(this.getState())
            && local3_4_m7fba3cf41e0e4c4b.contains(local2_1_m7fba3cf41e0e4c4b.getState())
            && super.canMate(arg0_m7fba3cf41e0e4c4b);
      }
   }

   Optional<BlockPos> calculateDigPosition() {
      return IntStream.range(0, 5)
         .mapToObj(arg0_m0a160650812140af -> LandRandomPos.getPos(this, 10 + 2 * arg0_m0a160650812140af, 3))
         .filter(Objects::nonNull)
         .map(BlockPos::containing)
         .filter(arg0_mf985a0d28b298c79 -> this.level().getWorldBorder().isWithinBounds(arg0_mf985a0d28b298c79))
         .map(BlockPos::below)
         .filter(this::canDig)
         .findFirst();
   }

   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m3f34ee6d8bb8b593, AgeableMob arg1_m3f34ee6d8bb8b593) {
      return EntityType.SNIFFER.create(arg0_m3f34ee6d8bb8b593, EntitySpawnReason.BREEDING);
   }

   @Override
   public void tick() {
      switch (this.getState()) {
         case SEARCHING:
            this.playSearchingSound();
            break;
         case DIGGING:
            this.emitDiggingParticles(this.diggingAnimationState).dropSeed();
      }

      super.tick();
   }

   @Override
   protected void playStepSound(BlockPos arg0_me0383b25b1fe4e35, BlockState arg1_me0383b25b1fe4e35) {
      this.playSound(SoundEvents.SNIFFER_STEP, 0.15F, 1.0F);
   }

   boolean canDig() {
      return !this.isPanicking()
         && !this.isTempted()
         && !this.isBaby()
         && !this.isInWater()
         && this.onGround()
         && !this.isPassenger()
         && this.canDig(this.getHeadBlock().below());
   }

   @Override
   public void setBaby(boolean arg0_m826aa0e1a784f0e6) {
      this.setAge(arg0_m826aa0e1a784f0e6 ? -48000 : 0);
   }

   private Sniffer onDiggingStart() {
      this.entityData.set(DATA_DROP_SEED_AT_TICK, this.tickCount + 120);
      this.level().broadcastEntityEvent(this, (byte)63);
      return this;
   }

   @Override
   protected Brain.Provider<Sniffer> brainProvider() {
      return Brain.provider(SnifferAi.MEMORY_TYPES, SnifferAi.SENSOR_TYPES);
   }

   @Override
   public Brain<Sniffer> getBrain() {
      return (Brain<Sniffer>)super.getBrain();
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   public enum State {
      IDLING(0),
      FEELING_HAPPY(1),
      SCENTING(2),
      SNIFFING(3),
      SEARCHING(4),
      DIGGING(5),
      RISING(6);

      public static final IntFunction<Sniffer.State> BY_ID = ByIdMap.continuous(Sniffer.State::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
      public static final StreamCodec<ByteBuf, Sniffer.State> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Sniffer.State::id);
      private final int id;

      State(int arg2_mb65a6920de56f201) {
         this.id = arg2_mb65a6920de56f201;
      }

      public int id() {
         return this.id;
      }
   }
}

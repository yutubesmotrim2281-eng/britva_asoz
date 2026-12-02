package net.minecraft.world.entity.animal.armadillo;

import com.mojang.serialization.Dynamic;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class Armadillo extends Animal {
   public static final float BABY_SCALE = 0.6F;
   public static final float MAX_HEAD_ROTATION_EXTENT = 32.5F;
   public static final int SCARE_CHECK_INTERVAL = 80;
   private static final double SCARE_DISTANCE_HORIZONTAL = 7.0;
   private static final double SCARE_DISTANCE_VERTICAL = 2.0;
   private static final EntityDataAccessor<Armadillo.ArmadilloState> ARMADILLO_STATE = SynchedEntityData.defineId(
      Armadillo.class, EntityDataSerializers.ARMADILLO_STATE
   );
   private long inStateTicks = 0L;
   public final AnimationState rollOutAnimationState = new AnimationState();
   public final AnimationState rollUpAnimationState = new AnimationState();
   public final AnimationState peekAnimationState = new AnimationState();
   private int scuteTime;
   private boolean peekReceivedClient = false;

   private int pickNextScuteDropTime() {
      return this.random.nextInt(20 * TimeUtil.SECONDS_PER_MINUTE * 5) + 20 * TimeUtil.SECONDS_PER_MINUTE * 5;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }

      if (this.isScared()) {
         this.clampHeadRotationToBody();
      }

      this.inStateTicks++;
   }

   public boolean isScared() {
      return this.entityData.get(ARMADILLO_STATE) != Armadillo.ArmadilloState.IDLE;
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m8921a651f03887e7, BlockState arg1_m8921a651f03887e7) {
      this.playSound(SoundEvents.ARMADILLO_STEP, 0.15F, 1.0F);
   }

   public boolean canStayRolledUp() {
      return !this.isPanicking() && !this.isInLiquid() && !this.isLeashed() && !this.isPassenger() && !this.isVehicle();
   }

   @Override
   public float getAgeScale() {
      return this.isBaby() ? 0.6F : 1.0F;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.14);
   }

   public boolean shouldHideInShell() {
      return this.getState().shouldHideInShell(this.inStateTicks);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m13a156047c58ad2b) {
      super.readAdditionalSaveData(arg0_m13a156047c58ad2b);
      this.switchToState(Armadillo.ArmadilloState.fromName(arg0_m13a156047c58ad2b.getString("state")));
      if (arg0_m13a156047c58ad2b.contains("scute_time")) {
         this.scuteTime = arg0_m13a156047c58ad2b.getInt("scute_time");
      }
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_me3b53e87f1e74e91) {
      ProfilerFiller local2_1_me3b53e87f1e74e91 = Profiler.get();
      local2_1_me3b53e87f1e74e91.push("armadilloBrain");
      ((Brain<Armadillo>)this.brain).tick(arg0_me3b53e87f1e74e91, this);
      local2_1_me3b53e87f1e74e91.pop();
      local2_1_me3b53e87f1e74e91.push("armadilloActivityUpdate");
      ArmadilloAi.updateActivity(this);
      local2_1_me3b53e87f1e74e91.pop();
      if (this.isAlive() && !this.isBaby() && --this.scuteTime <= 0) {
         if (this.dropFromGiftLootTable(arg0_me3b53e87f1e74e91, BuiltInLootTables.ARMADILLO_SHED, this::spawnAtLocation)) {
            this.playSound(SoundEvents.ARMADILLO_SCUTE_DROP, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.gameEvent(GameEvent.ENTITY_PLACE);
         }

         this.scuteTime = this.pickNextScuteDropTime();
      }

      super.customServerAiStep(arg0_me3b53e87f1e74e91);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mc4d4209bc9e1b5ee) {
      return this.isScared() ? SoundEvents.ARMADILLO_HURT_REDUCED : SoundEvents.ARMADILLO_HURT;
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_mfae780c5e3c5b969) {
      return ArmadilloAi.makeBrain(this.brainProvider().makeBrain(arg0_mfae780c5e3c5b969));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m11ef4c8184107276) {
      super.addAdditionalSaveData(arg0_m11ef4c8184107276);
      arg0_m11ef4c8184107276.putString("state", this.getState().getSerializedName());
      arg0_m11ef4c8184107276.putInt("scute_time", this.scuteTime);
   }

   @Override
   public int getMaxHeadYRot() {
      return this.isScared() ? 0 : 32;
   }

   public void rollUp() {
      if (!this.isScared()) {
         this.stopInPlace();
         this.resetLove();
         this.gameEvent(GameEvent.ENTITY_ACTION);
         this.makeSound(SoundEvents.ARMADILLO_ROLL);
         this.switchToState(Armadillo.ArmadilloState.ROLLING);
      }
   }

   public void switchToState(Armadillo.ArmadilloState arg0_md5c669bedc71fe53) {
      this.entityData.set(ARMADILLO_STATE, arg0_md5c669bedc71fe53);
   }

   @Override
   public void handleEntityEvent(byte arg0_m34dc9e6945259ca7) {
      if (arg0_m34dc9e6945259ca7 == 64 && this.level().isClientSide) {
         this.peekReceivedClient = true;
         this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ARMADILLO_PEEK, this.getSoundSource(), 1.0F, 1.0F, false);
      } else {
         super.handleEntityEvent(arg0_m34dc9e6945259ca7);
      }
   }

   private void setupAnimationStates() {
      switch (this.getState()) {
         case IDLE:
            this.rollOutAnimationState.stop();
            this.rollUpAnimationState.stop();
            this.peekAnimationState.stop();
            break;
         case ROLLING:
            this.rollOutAnimationState.stop();
            this.rollUpAnimationState.startIfStopped(this.tickCount);
            this.peekAnimationState.stop();
            break;
         case SCARED:
            this.rollOutAnimationState.stop();
            this.rollUpAnimationState.stop();
            if (this.peekReceivedClient) {
               this.peekAnimationState.stop();
               this.peekReceivedClient = false;
            }

            if (this.inStateTicks == 0L) {
               this.peekAnimationState.start(this.tickCount);
               this.peekAnimationState.fastForward(Armadillo.ArmadilloState.SCARED.animationDuration(), 1.0F);
            } else {
               this.peekAnimationState.startIfStopped(this.tickCount);
            }
            break;
         case UNROLLING:
            this.rollOutAnimationState.startIfStopped(this.tickCount);
            this.rollUpAnimationState.stop();
            this.peekAnimationState.stop();
      }
   }

   public boolean isScaredBy(LivingEntity arg0_mfe402ffbb81837a7) {
      if (!this.getBoundingBox().inflate(7.0, 2.0, 7.0).intersects(arg0_mfe402ffbb81837a7.getBoundingBox())) {
         return false;
      } else if (arg0_mfe402ffbb81837a7.getType().is(EntityTypeTags.UNDEAD)) {
         return true;
      } else if (this.getLastHurtByMob() == arg0_mfe402ffbb81837a7) {
         return true;
      } else if (!(arg0_mfe402ffbb81837a7 instanceof Player local2_4_mfe402ffbb81837a7)) {
         return false;
      } else {
         return local2_4_mfe402ffbb81837a7.isSpectator() ? false : local2_4_mfe402ffbb81837a7.isSprinting() || local2_4_mfe402ffbb81837a7.isPassenger();
      }
   }

   public static boolean checkArmadilloSpawnRules(
      EntityType<Armadillo> arg0_mf1306c2694b1a7ce,
      LevelAccessor arg1_mf1306c2694b1a7ce,
      EntitySpawnReason arg2_mf1306c2694b1a7ce,
      BlockPos arg3_mf1306c2694b1a7ce,
      RandomSource arg4_mf1306c2694b1a7ce
   ) {
      return arg1_mf1306c2694b1a7ce.getBlockState(arg3_mf1306c2694b1a7ce.below()).is(BlockTags.ARMADILLO_SPAWNABLE_ON)
         && isBrightEnoughToSpawn(arg1_mf1306c2694b1a7ce, arg3_mf1306c2694b1a7ce);
   }

   public Armadillo.ArmadilloState getState() {
      return this.entityData.get(ARMADILLO_STATE);
   }

   public void rollOut() {
      if (this.isScared()) {
         this.gameEvent(GameEvent.ENTITY_ACTION);
         this.makeSound(SoundEvents.ARMADILLO_UNROLL_FINISH);
         this.switchToState(Armadillo.ArmadilloState.IDLE);
      }
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            if (!Armadillo.this.isScared()) {
               super.clientTick();
            }
         }
      };
   }

   public boolean brushOffScute() {
      if (this.isBaby()) {
         return false;
      }

      if (this.level() instanceof ServerLevel local1_2_m46422748acb0e290) {
         this.spawnAtLocation(local1_2_m46422748acb0e290, new ItemStack(Items.ARMADILLO_SCUTE));
         this.gameEvent(GameEvent.ENTITY_INTERACT);
         this.playSound(SoundEvents.ARMADILLO_BRUSH);
      }

      return true;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_ma4c39bb931011ce9, InteractionHand arg1_ma4c39bb931011ce9) {
      ItemStack local3_1_ma4c39bb931011ce9 = arg0_ma4c39bb931011ce9.getItemInHand(arg1_ma4c39bb931011ce9);
      if (local3_1_ma4c39bb931011ce9.is(Items.BRUSH) && this.brushOffScute()) {
         local3_1_ma4c39bb931011ce9.hurtAndBreak(16, arg0_ma4c39bb931011ce9, getSlotForHand(arg1_ma4c39bb931011ce9));
         return InteractionResult.SUCCESS;
      } else {
         return this.isScared() ? InteractionResult.FAIL : super.mobInteract(arg0_ma4c39bb931011ce9, arg1_ma4c39bb931011ce9);
      }
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_m0ca428c7758f4ceb, AgeableMob arg1_m0ca428c7758f4ceb) {
      return EntityType.ARMADILLO.create(arg0_m0ca428c7758f4ceb, EntitySpawnReason.BREEDING);
   }

   public Armadillo(EntityType<? extends Animal> arg0_m1e83142525146869, Level arg1_m1e83142525146869) {
      super(arg0_m1e83142525146869, arg1_m1e83142525146869);
      this.getNavigation().setCanFloat(true);
      this.scuteTime = this.pickNextScuteDropTime();
   }

   @Override
   public boolean isFood(ItemStack arg0_m49e6359d99da8d3b) {
      return arg0_m49e6359d99da8d3b.is(ItemTags.ARMADILLO_FOOD);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ARMADILLO_DEATH;
   }

   @Override
   protected void actuallyHurt(ServerLevel arg0_me356bd78f084cc38, DamageSource arg1_me356bd78f084cc38, float arg2_me356bd78f084cc38) {
      super.actuallyHurt(arg0_me356bd78f084cc38, arg1_me356bd78f084cc38, arg2_me356bd78f084cc38);
      if (!this.isNoAi() && !this.isDeadOrDying()) {
         if (arg1_me356bd78f084cc38.getEntity() instanceof LivingEntity) {
            this.getBrain().setMemoryWithExpiry(MemoryModuleType.DANGER_DETECTED_RECENTLY, true, 80L);
            if (this.canStayRolledUp()) {
               this.rollUp();
            }
         } else if (arg1_me356bd78f084cc38.is(DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES)) {
            this.rollOut();
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isScared() ? null : SoundEvents.ARMADILLO_AMBIENT;
   }

   @Override
   public boolean canFallInLove() {
      return super.canFallInLove() && !this.isScared();
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m362f87eee27552b9, DamageSource arg1_m362f87eee27552b9, float arg2_m362f87eee27552b9) {
      if (this.isScared()) {
         arg2_m362f87eee27552b9 = (arg2_m362f87eee27552b9 - 1.0F) / 2.0F;
      }

      return super.hurtServer(arg0_m362f87eee27552b9, arg1_m362f87eee27552b9, arg2_m362f87eee27552b9);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m903df02091a310bc) {
      if (ARMADILLO_STATE.equals(arg0_m903df02091a310bc)) {
         this.inStateTicks = 0L;
      }

      super.onSyncedDataUpdated(arg0_m903df02091a310bc);
   }

   @Override
   protected void playEatingSound() {
      this.makeSound(SoundEvents.ARMADILLO_EAT);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m7b83ef4c89221ff0) {
      super.defineSynchedData(arg0_m7b83ef4c89221ff0);
      arg0_m7b83ef4c89221ff0.define(ARMADILLO_STATE, Armadillo.ArmadilloState.IDLE);
   }

   public boolean shouldSwitchToScaredState() {
      return this.getState() == Armadillo.ArmadilloState.ROLLING && this.inStateTicks > Armadillo.ArmadilloState.ROLLING.animationDuration();
   }

   @Override
   protected Brain.Provider<Armadillo> brainProvider() {
      return ArmadilloAi.brainProvider();
   }

   public enum ArmadilloState implements StringRepresentable {
      IDLE("idle", false, 0, 0) {
         @Override
         public boolean shouldHideInShell(long arg0_m7fa8cc934028a94a) {
            return false;
         }
      },
      ROLLING("rolling", true, 10, 1) {
         @Override
         public boolean shouldHideInShell(long arg0_m3d937b7ca5e6a2b5) {
            return arg0_m3d937b7ca5e6a2b5 > 5L;
         }
      },
      SCARED("scared", true, 50, 2) {
         @Override
         public boolean shouldHideInShell(long arg0_m9ea51384ca38ff07) {
            return true;
         }
      },
      UNROLLING("unrolling", true, 30, 3) {
         @Override
         public boolean shouldHideInShell(long arg0_m76f55d18e26865d5) {
            return arg0_m76f55d18e26865d5 < 26L;
         }
      };

      private static final StringRepresentable.EnumCodec<Armadillo.ArmadilloState> CODEC = StringRepresentable.fromEnum(Armadillo.ArmadilloState::values);
      private static final IntFunction<Armadillo.ArmadilloState> BY_ID = ByIdMap.continuous(
         Armadillo.ArmadilloState::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      public static final StreamCodec<ByteBuf, Armadillo.ArmadilloState> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Armadillo.ArmadilloState::id);
      private final String name;
      private final boolean isThreatened;
      private final int animationDuration;
      private final int id;

      ArmadilloState(String arg2_md0f46d984bf62898, boolean arg3_md0f46d984bf62898, int arg4_md0f46d984bf62898, int arg5_md0f46d984bf62898) {
         this.name = arg2_md0f46d984bf62898;
         this.isThreatened = arg3_md0f46d984bf62898;
         this.animationDuration = arg4_md0f46d984bf62898;
         this.id = arg5_md0f46d984bf62898;
      }

      public static Armadillo.ArmadilloState fromName(String arg0_m5365f1b392ab7628) {
         return CODEC.byName(arg0_m5365f1b392ab7628, IDLE);
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      private int id() {
         return this.id;
      }

      public abstract boolean shouldHideInShell(long var1);

      public boolean isThreatened() {
         return this.isThreatened;
      }

      public int animationDuration() {
         return this.animationDuration;
      }
   }
}

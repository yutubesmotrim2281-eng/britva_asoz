package net.minecraft.world.entity.animal.frog;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Dynamic;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class Tadpole extends AbstractFish {
   @VisibleForTesting
   public static int ticksToBeFrog = Math.abs(-24000);
   public static final float HITBOX_WIDTH = 0.4F;
   public static final float HITBOX_HEIGHT = 0.3F;
   private int age;
   protected static final ImmutableList<SensorType<? extends Sensor<? super Tadpole>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS, SensorType.HURT_BY, SensorType.FROG_TEMPTATIONS
   );
   protected static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.PATH,
      MemoryModuleType.NEAREST_VISIBLE_ADULT,
      MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
      MemoryModuleType.IS_TEMPTED,
      MemoryModuleType.TEMPTING_PLAYER,
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.IS_PANICKING
   );

   private void setAge(int arg0_mb078ef2f8f06dc6a) {
      this.age = arg0_mb078ef2f8f06dc6a;
      if (this.age >= ticksToBeFrog) {
         this.ageUp();
      }
   }

   private void usePlayerItem(Player arg0_mc9364db6973e65e4, ItemStack arg1_mc9364db6973e65e4) {
      arg1_mc9364db6973e65e4.consume(1, arg0_mc9364db6973e65e4);
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      return null;
   }

   @Override
   public boolean fromBucket() {
      return true;
   }

   @Override
   protected Brain.Provider<Tadpole> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   @Nullable
   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m30ccc56c56ce70bc) {
      return SoundEvents.TADPOLE_HURT;
   }

   private boolean isFood(ItemStack arg0_mef33f49f4bcc16a7) {
      return arg0_mef33f49f4bcc16a7.is(ItemTags.FROG_FOOD);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         this.setAge(this.age + 1);
      }
   }

   private void feed(Player arg0_me6a45878ea14d80f, ItemStack arg1_me6a45878ea14d80f) {
      this.usePlayerItem(arg0_me6a45878ea14d80f, arg1_me6a45878ea14d80f);
      this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(this.getTicksLeftUntilAdult()));
      this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), 0.0, 0.0, 0.0);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_me958799f68dfb3aa) {
      super.readAdditionalSaveData(arg0_me958799f68dfb3aa);
      this.setAge(arg0_me958799f68dfb3aa.getInt("Age"));
   }

   @Nullable
   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.TADPOLE_DEATH;
   }

   private int getAge() {
      return this.age;
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m30db2e94d77391c7) {
      return TadpoleAi.makeBrain(this.brainProvider().makeBrain(arg0_m30db2e94d77391c7));
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   public Tadpole(EntityType<? extends AbstractFish> arg0_m9f96592a147f72bd, Level arg1_m9f96592a147f72bd) {
      super(arg0_m9f96592a147f72bd, arg1_m9f96592a147f72bd);
      this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
      this.lookControl = new SmoothSwimmingLookControl(this, 10);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m28b48ef3fae32453) {
      super.addAdditionalSaveData(arg0_m28b48ef3fae32453);
      arg0_m28b48ef3fae32453.putInt("Age", this.age);
   }

   private void ageUp() {
      if (this.level() instanceof ServerLevel local1_1_m22d1c0665a360b95) {
         this.convertTo(
            EntityType.FROG,
            ConversionParams.single(this, false, false),
            arg1_m1574f3bc296b0e35 -> {
               arg1_m1574f3bc296b0e35.finalizeSpawn(
                  local1_1_m22d1c0665a360b95, this.level().getCurrentDifficultyAt(arg1_m1574f3bc296b0e35.blockPosition()), EntitySpawnReason.CONVERSION, null
               );
               arg1_m1574f3bc296b0e35.setPersistenceRequired();
               arg1_m1574f3bc296b0e35.fudgePositionAfterSizeChange(this.getDimensions(this.getPose()));
               this.playSound(SoundEvents.TADPOLE_GROW_UP, 0.15F, 1.0F);
            }
         );
      }
   }

   @Override
   protected SoundEvent getFlopSound() {
      return SoundEvents.TADPOLE_FLOP;
   }

   @Override
   public void setFromBucket(boolean arg0_m2f5fb87900e44a65) {
   }

   @Override
   public void loadFromBucketTag(CompoundTag arg0_m14463a4a16252080) {
      Bucketable.loadDefaultDataFromBucketTag(this, arg0_m14463a4a16252080);
      if (arg0_m14463a4a16252080.contains("Age")) {
         this.setAge(arg0_m14463a4a16252080.getInt("Age"));
      }
   }

   @Override
   public SoundEvent getPickupSound() {
      return SoundEvents.BUCKET_FILL_TADPOLE;
   }

   private void ageUp(int arg0_ma495710231988fbb) {
      this.setAge(this.age + arg0_ma495710231988fbb * 20);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m8b35f1289bf49d54, InteractionHand arg1_m8b35f1289bf49d54) {
      ItemStack local3_1_m8b35f1289bf49d54 = arg0_m8b35f1289bf49d54.getItemInHand(arg1_m8b35f1289bf49d54);
      if (this.isFood(local3_1_m8b35f1289bf49d54)) {
         this.feed(arg0_m8b35f1289bf49d54, local3_1_m8b35f1289bf49d54);
         return InteractionResult.SUCCESS;
      } else {
         return Bucketable.bucketMobPickup(arg0_m8b35f1289bf49d54, arg1_m8b35f1289bf49d54, this)
            .orElse(super.mobInteract(arg0_m8b35f1289bf49d54, arg1_m8b35f1289bf49d54));
      }
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m1aee1bf1edd23b39) {
      return new WaterBoundPathNavigation(this, arg0_m1aee1bf1edd23b39);
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m530e5a3b2a3e7c7e) {
      ProfilerFiller local2_1_m530e5a3b2a3e7c7e = Profiler.get();
      local2_1_m530e5a3b2a3e7c7e.push("tadpoleBrain");
      this.getBrain().tick(arg0_m530e5a3b2a3e7c7e, this);
      local2_1_m530e5a3b2a3e7c7e.pop();
      local2_1_m530e5a3b2a3e7c7e.push("tadpoleActivityUpdate");
      TadpoleAi.updateActivity(this);
      local2_1_m530e5a3b2a3e7c7e.pop();
      super.customServerAiStep(arg0_m530e5a3b2a3e7c7e);
   }

   private int getTicksLeftUntilAdult() {
      return Math.max(0, ticksToBeFrog - this.age);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MOVEMENT_SPEED, 1.0).add(Attributes.MAX_HEALTH, 6.0);
   }

   @Override
   public ItemStack getBucketItemStack() {
      return new ItemStack(Items.TADPOLE_BUCKET);
   }

   @Override
   public boolean shouldDropExperience() {
      return false;
   }

   @Override
   public void saveToBucketTag(ItemStack arg0_m93d80f2f288796a7) {
      Bucketable.saveDefaultDataToBucketTag(this, arg0_m93d80f2f288796a7);
      CustomData.update(
         DataComponents.BUCKET_ENTITY_DATA, arg0_m93d80f2f288796a7, arg0_mc1edc33f458996ab -> arg0_mc1edc33f458996ab.putInt("Age", this.getAge())
      );
   }

   @Override
   public Brain<Tadpole> getBrain() {
      return (Brain<Tadpole>)super.getBrain();
   }
}

package net.minecraft.world.entity;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

public class OminousItemSpawner extends Entity {
   private static final int SPAWN_ITEM_DELAY_MIN = 60;
   private static final int SPAWN_ITEM_DELAY_MAX = 120;
   private static final String TAG_SPAWN_ITEM_AFTER_TICKS = "spawn_item_after_ticks";
   private static final String TAG_ITEM = "item";
   private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(OminousItemSpawner.class, EntityDataSerializers.ITEM_STACK);
   public static final int TICKS_BEFORE_ABOUT_TO_SPAWN_SOUND = 36;
   private long spawnItemAfterTicks;

   @Override
   protected void addPassenger(Entity arg0_m445b65d310e8f225) {
      throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
   }

   private Entity spawnProjectile(ServerLevel arg0_m89bad0b0f6320f65, ProjectileItem arg1_m89bad0b0f6320f65, ItemStack arg2_m89bad0b0f6320f65) {
      ProjectileItem.DispenseConfig local4_1_m89bad0b0f6320f65 = arg1_m89bad0b0f6320f65.createDispenseConfig();
      local4_1_m89bad0b0f6320f65.overrideDispenseEvent()
         .ifPresent(arg1_m056bd0372703f658 -> arg0_m89bad0b0f6320f65.levelEvent(arg1_m056bd0372703f658, this.blockPosition(), 0));
      Direction local5_2_m89bad0b0f6320f65 = Direction.DOWN;
      Projectile local6_3_m89bad0b0f6320f65 = Projectile.spawnProjectileUsingShoot(
         arg1_m89bad0b0f6320f65.asProjectile(arg0_m89bad0b0f6320f65, this.position(), arg2_m89bad0b0f6320f65, local5_2_m89bad0b0f6320f65),
         arg0_m89bad0b0f6320f65,
         arg2_m89bad0b0f6320f65,
         local5_2_m89bad0b0f6320f65.getStepX(),
         local5_2_m89bad0b0f6320f65.getStepY(),
         local5_2_m89bad0b0f6320f65.getStepZ(),
         local4_1_m89bad0b0f6320f65.power(),
         local4_1_m89bad0b0f6320f65.uncertainty()
      );
      local6_3_m89bad0b0f6320f65.setOwner(this);
      return local6_3_m89bad0b0f6320f65;
   }

   private void setItem(ItemStack arg0_m40d03a15c099088e) {
      this.getEntityData().set(DATA_ITEM, arg0_m40d03a15c099088e);
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m67db8144cf49c49d, DamageSource arg1_m67db8144cf49c49d, float arg2_m67db8144cf49c49d) {
      return false;
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   public OminousItemSpawner(EntityType<? extends OminousItemSpawner> arg0_m00185e43da06c530, Level arg1_m00185e43da06c530) {
      super(arg0_m00185e43da06c530, arg1_m00185e43da06c530);
      this.noPhysics = true;
   }

   public ItemStack getItem() {
      return this.getEntityData().get(DATA_ITEM);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m0edc601448f21a59) {
      ItemStack local2_3_m0edc601448f21a59 = arg0_m0edc601448f21a59.contains("item", 10)
         ? ItemStack.parse(this.registryAccess(), arg0_m0edc601448f21a59.getCompound("item")).orElse(ItemStack.EMPTY)
         : ItemStack.EMPTY;
      this.setItem(local2_3_m0edc601448f21a59);
      this.spawnItemAfterTicks = arg0_m0edc601448f21a59.getLong("spawn_item_after_ticks");
   }

   private void tickClient() {
      if (this.level().getGameTime() % 5L == 0L) {
         this.addParticles();
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m0754a9019138c664) {
      if (!this.getItem().isEmpty()) {
         arg0_m0754a9019138c664.put("item", this.getItem().save(this.registryAccess()).copy());
      }

      arg0_m0754a9019138c664.putLong("spawn_item_after_ticks", this.spawnItemAfterTicks);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel local1_1_m7bac2449d245aa81) {
         this.tickServer(local1_1_m7bac2449d245aa81);
      } else {
         this.tickClient();
      }
   }

   public void addParticles() {
      Vec3 local1_1_m08fdcedbb13115eb = this.position();
      int local2_2_m08fdcedbb13115eb = this.random.nextIntBetweenInclusive(1, 3);

      for (int local3_3_m08fdcedbb13115eb = 0; local3_3_m08fdcedbb13115eb < local2_2_m08fdcedbb13115eb; local3_3_m08fdcedbb13115eb++) {
         double local4_4_m08fdcedbb13115eb = 0.4;
         Vec3 local6_5_m08fdcedbb13115eb = new Vec3(
            this.getX() + 0.4 * (this.random.nextGaussian() - this.random.nextGaussian()),
            this.getY() + 0.4 * (this.random.nextGaussian() - this.random.nextGaussian()),
            this.getZ() + 0.4 * (this.random.nextGaussian() - this.random.nextGaussian())
         );
         Vec3 local7_6_m08fdcedbb13115eb = local1_1_m08fdcedbb13115eb.vectorTo(local6_5_m08fdcedbb13115eb);
         this.level()
            .addParticle(
               ParticleTypes.OMINOUS_SPAWNING,
               local1_1_m08fdcedbb13115eb.x(),
               local1_1_m08fdcedbb13115eb.y(),
               local1_1_m08fdcedbb13115eb.z(),
               local7_6_m08fdcedbb13115eb.x(),
               local7_6_m08fdcedbb13115eb.y(),
               local7_6_m08fdcedbb13115eb.z()
            );
      }
   }

   public static OminousItemSpawner create(Level arg0_mbca9389e65664120, ItemStack arg1_mbca9389e65664120) {
      OminousItemSpawner local2_1_mbca9389e65664120 = new OminousItemSpawner(EntityType.OMINOUS_ITEM_SPAWNER, arg0_mbca9389e65664120);
      local2_1_mbca9389e65664120.spawnItemAfterTicks = arg0_mbca9389e65664120.random.nextIntBetweenInclusive(60, 120);
      local2_1_mbca9389e65664120.setItem(arg1_mbca9389e65664120);
      return local2_1_mbca9389e65664120;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mf282b18c7193e6d1) {
      arg0_mf282b18c7193e6d1.define(DATA_ITEM, ItemStack.EMPTY);
   }

   @Override
   protected boolean canAddPassenger(Entity arg0_m632665ffe7469d8a) {
      return false;
   }

   private void tickServer(ServerLevel arg0_m4282b0e6afee9f20) {
      if (this.tickCount == this.spawnItemAfterTicks - 36L) {
         arg0_m4282b0e6afee9f20.playSound(null, this.blockPosition(), SoundEvents.TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM, SoundSource.NEUTRAL);
      }

      if (this.tickCount >= this.spawnItemAfterTicks) {
         this.spawnItem();
         this.kill(arg0_m4282b0e6afee9f20);
      }
   }

   @Override
   protected boolean couldAcceptPassenger() {
      return false;
   }

   @Override
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   private void spawnItem() {
      if (this.level() instanceof ServerLevel local1_1_m8a9a96271a130372) {
         ItemStack local2_2_m8a9a96271a130372 = this.getItem();
         if (!local2_2_m8a9a96271a130372.isEmpty()) {
            Entity local3_4_m8a9a96271a130372;
            if (local2_2_m8a9a96271a130372.getItem() instanceof ProjectileItem local4_3_m8a9a96271a130372) {
               local3_4_m8a9a96271a130372 = this.spawnProjectile(local1_1_m8a9a96271a130372, local4_3_m8a9a96271a130372, local2_2_m8a9a96271a130372);
            } else {
               local3_4_m8a9a96271a130372 = new ItemEntity(local1_1_m8a9a96271a130372, this.getX(), this.getY(), this.getZ(), local2_2_m8a9a96271a130372);
               local1_1_m8a9a96271a130372.addFreshEntity(local3_4_m8a9a96271a130372);
            }

            local1_1_m8a9a96271a130372.levelEvent(3021, this.blockPosition(), 1);
            local1_1_m8a9a96271a130372.gameEvent(local3_4_m8a9a96271a130372, GameEvent.ENTITY_PLACE, this.position());
            this.setItem(ItemStack.EMPTY);
         }
      }
   }
}

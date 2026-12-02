package net.minecraft.world.entity.monster;

import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SwellGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public class Creeper extends Monster {
   private static final EntityDataAccessor<Integer> DATA_SWELL_DIR = SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_IS_POWERED = SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_IS_IGNITED = SynchedEntityData.defineId(Creeper.class, EntityDataSerializers.BOOLEAN);
   private int oldSwell;
   private int swell;
   private int maxSwell = 30;
   private int explosionRadius = 3;
   private int droppedSkulls;

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m2c58d131555f976d) {
      super.readAdditionalSaveData(arg0_m2c58d131555f976d);
      this.entityData.set(DATA_IS_POWERED, arg0_m2c58d131555f976d.getBoolean("powered"));
      if (arg0_m2c58d131555f976d.contains("Fuse", 99)) {
         this.maxSwell = arg0_m2c58d131555f976d.getShort("Fuse");
      }

      if (arg0_m2c58d131555f976d.contains("ExplosionRadius", 99)) {
         this.explosionRadius = arg0_m2c58d131555f976d.getByte("ExplosionRadius");
      }

      if (arg0_m2c58d131555f976d.getBoolean("ignited")) {
         this.ignite();
      }
   }

   public void setSwellDir(int arg0_mab6647439cfce318) {
      this.entityData.set(DATA_SWELL_DIR, arg0_mab6647439cfce318);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m210d935944ab1bb3) {
      super.addAdditionalSaveData(arg0_m210d935944ab1bb3);
      if (this.entityData.get(DATA_IS_POWERED)) {
         arg0_m210d935944ab1bb3.putBoolean("powered", true);
      }

      arg0_m210d935944ab1bb3.putShort("Fuse", (short)this.maxSwell);
      arg0_m210d935944ab1bb3.putByte("ExplosionRadius", (byte)this.explosionRadius);
      arg0_m210d935944ab1bb3.putBoolean("ignited", this.isIgnited());
   }

   @Override
   public boolean causeFallDamage(float arg0_m20f97b753d02a6e5, float arg1_m20f97b753d02a6e5, DamageSource arg2_m20f97b753d02a6e5) {
      boolean local4_1_m20f97b753d02a6e5 = super.causeFallDamage(arg0_m20f97b753d02a6e5, arg1_m20f97b753d02a6e5, arg2_m20f97b753d02a6e5);
      this.swell += (int)(arg0_m20f97b753d02a6e5 * 1.5F);
      if (this.swell > this.maxSwell - 5) {
         this.swell = this.maxSwell - 5;
      }

      return local4_1_m20f97b753d02a6e5;
   }

   @Override
   public int getMaxFallDistance() {
      return this.getTarget() == null ? this.getComfortableFallDistance(0.0F) : this.getComfortableFallDistance(this.getHealth() - 1.0F);
   }

   private void spawnLingeringCloud() {
      Collection<MobEffectInstance> local1_1_ma004b53d0eaa084f = this.getActiveEffects();
      if (!local1_1_ma004b53d0eaa084f.isEmpty()) {
         AreaEffectCloud local2_2_ma004b53d0eaa084f = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
         local2_2_ma004b53d0eaa084f.setRadius(2.5F);
         local2_2_ma004b53d0eaa084f.setRadiusOnUse(-0.5F);
         local2_2_ma004b53d0eaa084f.setWaitTime(10);
         local2_2_ma004b53d0eaa084f.setDuration(local2_2_ma004b53d0eaa084f.getDuration() / 2);
         local2_2_ma004b53d0eaa084f.setRadiusPerTick(-local2_2_ma004b53d0eaa084f.getRadius() / local2_2_ma004b53d0eaa084f.getDuration());

         for (MobEffectInstance local4_4_ma004b53d0eaa084f : local1_1_ma004b53d0eaa084f) {
            local2_2_ma004b53d0eaa084f.addEffect(new MobEffectInstance(local4_4_ma004b53d0eaa084f));
         }

         this.level().addFreshEntity(local2_2_ma004b53d0eaa084f);
      }
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m390168bbda793231, Entity arg1_m390168bbda793231) {
      return true;
   }

   @Override
   public void tick() {
      if (this.isAlive()) {
         this.oldSwell = this.swell;
         if (this.isIgnited()) {
            this.setSwellDir(1);
         }

         int local1_2_m5f95a0b23948dbf8 = this.getSwellDir();
         if (local1_2_m5f95a0b23948dbf8 > 0 && this.swell == 0) {
            this.playSound(SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
            this.gameEvent(GameEvent.PRIME_FUSE);
         }

         this.swell += local1_2_m5f95a0b23948dbf8;
         if (this.swell < 0) {
            this.swell = 0;
         }

         if (this.swell >= this.maxSwell) {
            this.swell = this.maxSwell;
            this.explodeCreeper();
         }
      }

      super.tick();
   }

   public float getSwelling(float arg0_m1605d9b950d05a47) {
      return Mth.lerp(arg0_m1605d9b950d05a47, this.oldSwell, this.swell) / (this.maxSwell - 2);
   }

   public boolean canDropMobsSkull() {
      return this.isPowered() && this.droppedSkulls < 1;
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_m3f9b033d1a491a75, InteractionHand arg1_m3f9b033d1a491a75) {
      ItemStack local3_1_m3f9b033d1a491a75 = arg0_m3f9b033d1a491a75.getItemInHand(arg1_m3f9b033d1a491a75);
      if (local3_1_m3f9b033d1a491a75.is(ItemTags.CREEPER_IGNITERS)) {
         SoundEvent local4_4_m3f9b033d1a491a75 = local3_1_m3f9b033d1a491a75.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE;
         this.level()
            .playSound(
               arg0_m3f9b033d1a491a75,
               this.getX(),
               this.getY(),
               this.getZ(),
               local4_4_m3f9b033d1a491a75,
               this.getSoundSource(),
               1.0F,
               this.random.nextFloat() * 0.4F + 0.8F
            );
         if (!this.level().isClientSide) {
            this.ignite();
            if (!local3_1_m3f9b033d1a491a75.isDamageableItem()) {
               local3_1_m3f9b033d1a491a75.shrink(1);
            } else {
               local3_1_m3f9b033d1a491a75.hurtAndBreak(1, arg0_m3f9b033d1a491a75, getSlotForHand(arg1_m3f9b033d1a491a75));
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_m3f9b033d1a491a75, arg1_m3f9b033d1a491a75);
      }
   }

   public boolean isPowered() {
      return this.entityData.get(DATA_IS_POWERED);
   }

   public void ignite() {
      this.entityData.set(DATA_IS_IGNITED, true);
   }

   private void explodeCreeper() {
      if (this.level() instanceof ServerLevel local1_1_m5e153538f9f7bb3b) {
         float local2_4_m5e153538f9f7bb3b = this.isPowered() ? 2.0F : 1.0F;
         this.dead = true;
         local1_1_m5e153538f9f7bb3b.explode(
            this, this.getX(), this.getY(), this.getZ(), this.explosionRadius * local2_4_m5e153538f9f7bb3b, Level.ExplosionInteraction.MOB
         );
         this.spawnLingeringCloud();
         this.triggerOnDeathMobEffects(local1_1_m5e153538f9f7bb3b, Entity.RemovalReason.KILLED);
         this.discard();
      }
   }

   public Creeper(EntityType<? extends Creeper> arg0_m5d07da22dc74453e, Level arg1_m5d07da22dc74453e) {
      super(arg0_m5d07da22dc74453e, arg1_m5d07da22dc74453e);
   }

   @Override
   public void thunderHit(ServerLevel arg0_m8a101af65059791c, LightningBolt arg1_m8a101af65059791c) {
      super.thunderHit(arg0_m8a101af65059791c, arg1_m8a101af65059791c);
      this.entityData.set(DATA_IS_POWERED, true);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m2eefef245c7a59b1) {
      super.defineSynchedData(arg0_m2eefef245c7a59b1);
      arg0_m2eefef245c7a59b1.define(DATA_SWELL_DIR, -1);
      arg0_m2eefef245c7a59b1.define(DATA_IS_POWERED, false);
      arg0_m2eefef245c7a59b1.define(DATA_IS_IGNITED, false);
   }

   public void increaseDroppedSkulls() {
      this.droppedSkulls++;
   }

   @Override
   public void setTarget(@Nullable LivingEntity arg0_m6c8f625c64217a68) {
      if (!(arg0_m6c8f625c64217a68 instanceof Goat)) {
         super.setTarget(arg0_m6c8f625c64217a68);
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new SwellGoal(this));
      this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Ocelot.class, 6.0F, 1.0, 1.2));
      this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Cat.class, 6.0F, 1.0, 1.2));
      this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.CREEPER_DEATH;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_me3e4cf1b8d5c3757) {
      return SoundEvents.CREEPER_HURT;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   public boolean isIgnited() {
      return this.entityData.get(DATA_IS_IGNITED);
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m3acd7dbcd39b85b0, DamageSource arg1_m3acd7dbcd39b85b0, boolean arg2_m3acd7dbcd39b85b0) {
      super.dropCustomDeathLoot(arg0_m3acd7dbcd39b85b0, arg1_m3acd7dbcd39b85b0, arg2_m3acd7dbcd39b85b0);
      Entity local4_1_m3acd7dbcd39b85b0 = arg1_m3acd7dbcd39b85b0.getEntity();
      if (local4_1_m3acd7dbcd39b85b0 != this
         && local4_1_m3acd7dbcd39b85b0 instanceof Creeper local5_2_m3acd7dbcd39b85b0
         && local5_2_m3acd7dbcd39b85b0.canDropMobsSkull()) {
         local5_2_m3acd7dbcd39b85b0.increaseDroppedSkulls();
         this.spawnAtLocation(arg0_m3acd7dbcd39b85b0, Items.CREEPER_HEAD);
      }
   }

   public int getSwellDir() {
      return this.entityData.get(DATA_SWELL_DIR);
   }
}

package net.minecraft.world.entity.animal;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class Pufferfish extends AbstractFish {
   private static final EntityDataAccessor<Integer> PUFF_STATE = SynchedEntityData.defineId(Pufferfish.class, EntityDataSerializers.INT);
   int inflateCounter;
   int deflateTimer;
   private static final TargetingConditions.Selector SCARY_MOB = (arg0_m30b09a3d73448ed4, arg1_m30b09a3d73448ed4) -> arg0_m30b09a3d73448ed4 instanceof Player local2_1_m30b09a3d73448ed4
         && local2_1_m30b09a3d73448ed4.isCreative()
      ? false
      : !arg0_m30b09a3d73448ed4.getType().is(EntityTypeTags.NOT_SCARY_FOR_PUFFERFISH);
   static final TargetingConditions TARGETING_CONDITIONS = TargetingConditions.forNonCombat()
      .ignoreInvisibilityTesting()
      .ignoreLineOfSight()
      .selector(SCARY_MOB);
   public static final int STATE_SMALL = 0;
   public static final int STATE_MID = 1;
   public static final int STATE_FULL = 2;

   private void touch(ServerLevel arg0_m1ddd2613d27484f8, Mob arg1_m1ddd2613d27484f8) {
      int local3_1_m1ddd2613d27484f8 = this.getPuffState();
      if (arg1_m1ddd2613d27484f8.hurtServer(arg0_m1ddd2613d27484f8, this.damageSources().mobAttack(this), 1 + local3_1_m1ddd2613d27484f8)) {
         arg1_m1ddd2613d27484f8.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * local3_1_m1ddd2613d27484f8, 0), this);
         this.playSound(SoundEvents.PUFFER_FISH_STING, 1.0F, 1.0F);
      }
   }

   @Override
   protected SoundEvent getFlopSound() {
      return SoundEvents.PUFFER_FISH_FLOP;
   }

   public Pufferfish(EntityType<? extends Pufferfish> arg0_m0048c1eddd54bf7d, Level arg1_m0048c1eddd54bf7d) {
      super(arg0_m0048c1eddd54bf7d, arg1_m0048c1eddd54bf7d);
      this.refreshDimensions();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mff0bd57ade4f23ac) {
      return SoundEvents.PUFFER_FISH_HURT;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level() instanceof ServerLevel local1_1_m62e55aa7594a006b && this.isAlive() && this.getPuffState() > 0) {
         for (Mob local3_3_m62e55aa7594a006b : this.level()
            .getEntitiesOfClass(
               Mob.class,
               this.getBoundingBox().inflate(0.3),
               arg1_mef8b238b42ee5fa5 -> TARGETING_CONDITIONS.test(local1_1_m62e55aa7594a006b, this, arg1_mef8b238b42ee5fa5)
            )) {
            if (local3_3_m62e55aa7594a006b.isAlive()) {
               this.touch(local1_1_m62e55aa7594a006b, local3_3_m62e55aa7594a006b);
            }
         }
      }
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m9cc73b5708a2f860) {
      return super.getDefaultDimensions(arg0_m9cc73b5708a2f860).scale(getScale(this.getPuffState()));
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide && this.isAlive() && this.isEffectiveAi()) {
         if (this.inflateCounter > 0) {
            if (this.getPuffState() == 0) {
               this.makeSound(SoundEvents.PUFFER_FISH_BLOW_UP);
               this.setPuffState(1);
            } else if (this.inflateCounter > 40 && this.getPuffState() == 1) {
               this.makeSound(SoundEvents.PUFFER_FISH_BLOW_UP);
               this.setPuffState(2);
            }

            this.inflateCounter++;
         } else if (this.getPuffState() != 0) {
            if (this.deflateTimer > 60 && this.getPuffState() == 2) {
               this.makeSound(SoundEvents.PUFFER_FISH_BLOW_OUT);
               this.setPuffState(1);
            } else if (this.deflateTimer > 100 && this.getPuffState() == 1) {
               this.makeSound(SoundEvents.PUFFER_FISH_BLOW_OUT);
               this.setPuffState(0);
            }

            this.deflateTimer++;
         }
      }

      super.tick();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mfa2b1769df07a86b) {
      super.defineSynchedData(arg0_mfa2b1769df07a86b);
      arg0_mfa2b1769df07a86b.define(PUFF_STATE, 0);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mfd1302e4e2d259aa) {
      if (PUFF_STATE.equals(arg0_mfd1302e4e2d259aa)) {
         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(arg0_mfd1302e4e2d259aa);
   }

   private static float getScale(int arg0_m1c95c322a6442a6d) {
      switch (arg0_m1c95c322a6442a6d) {
         case 0:
            return 0.5F;
         case 1:
            return 0.7F;
         default:
            return 1.0F;
      }
   }

   public void setPuffState(int arg0_mcab21cb04b1873ce) {
      this.entityData.set(PUFF_STATE, arg0_mcab21cb04b1873ce);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.PUFFER_FISH_AMBIENT;
   }

   @Override
   public ItemStack getBucketItemStack() {
      return new ItemStack(Items.PUFFERFISH_BUCKET);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mcf26c80e8043fe16) {
      super.addAdditionalSaveData(arg0_mcf26c80e8043fe16);
      arg0_mcf26c80e8043fe16.putInt("PuffState", this.getPuffState());
   }

   public int getPuffState() {
      return this.entityData.get(PUFF_STATE);
   }

   @Override
   public void playerTouch(Player arg0_me73ab808473d862f) {
      int local2_1_me73ab808473d862f = this.getPuffState();
      if (arg0_me73ab808473d862f instanceof ServerPlayer local3_2_me73ab808473d862f
         && local2_1_me73ab808473d862f > 0
         && arg0_me73ab808473d862f.hurtServer(local3_2_me73ab808473d862f.serverLevel(), this.damageSources().mobAttack(this), 1 + local2_1_me73ab808473d862f)) {
         if (!this.isSilent()) {
            local3_2_me73ab808473d862f.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.PUFFER_FISH_STING, 0.0F));
         }

         arg0_me73ab808473d862f.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * local2_1_me73ab808473d862f, 0), this);
      }
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new Pufferfish.PufferfishPuffGoal(this));
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.PUFFER_FISH_DEATH;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mffb2636de768c44f) {
      super.readAdditionalSaveData(arg0_mffb2636de768c44f);
      this.setPuffState(Math.min(arg0_mffb2636de768c44f.getInt("PuffState"), 2));
   }

   static class PufferfishPuffGoal extends Goal {
      private final Pufferfish fish;

      public PufferfishPuffGoal(Pufferfish var1) {
         this.fish = var1;
      }

      @Override
      public boolean canUse() {
         java.util.List<net.minecraft.world.entity.LivingEntity> var1 = this.fish
            .level()
            .getEntitiesOfClass(
               LivingEntity.class,
               this.fish.getBoundingBox().inflate(2.0),
               var1x -> Pufferfish.TARGETING_CONDITIONS.test(getServerLevel(this.fish), this.fish, var1x)
            );
         return !var1.isEmpty();
      }

      @Override
      public void start() {
         this.fish.inflateCounter = 1;
         this.fish.deflateTimer = 0;
      }

      @Override
      public void stop() {
         this.fish.inflateCounter = 0;
      }
   }
}

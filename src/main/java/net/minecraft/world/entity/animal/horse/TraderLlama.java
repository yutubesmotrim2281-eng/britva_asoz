package net.minecraft.world.entity.animal.horse;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class TraderLlama extends Llama {
   private int despawnDelay = 47999;

   @Override
   public boolean isTraderLlama() {
      return true;
   }

   @Override
   protected void doPlayerRide(Player arg0_mf4a971a434c886ad) {
      Entity local2_1_mf4a971a434c886ad = this.getLeashHolder();
      if (!(local2_1_mf4a971a434c886ad instanceof WanderingTrader)) {
         super.doPlayerRide(arg0_mf4a971a434c886ad);
      }
   }

   public void setDespawnDelay(int arg0_md5860159425eb8c0) {
      this.despawnDelay = arg0_md5860159425eb8c0;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_ma73504c95f1bdc83) {
      super.addAdditionalSaveData(arg0_ma73504c95f1bdc83);
      arg0_ma73504c95f1bdc83.putInt("DespawnDelay", this.despawnDelay);
   }

   private void maybeDespawn() {
      if (this.canDespawn()) {
         this.despawnDelay = this.isLeashedToWanderingTrader() ? ((WanderingTrader)this.getLeashHolder()).getDespawnDelay() - 1 : this.despawnDelay - 1;
         if (this.despawnDelay <= 0) {
            this.removeLeash();
            this.discard();
         }
      }
   }

   private boolean canDespawn() {
      return !this.isTamed() && !this.isLeashedToSomethingOtherThanTheWanderingTrader() && !this.hasExactlyOnePlayerPassenger();
   }

   @Nullable
   @Override
   protected Llama makeNewLlama() {
      return EntityType.TRADER_LLAMA.create(this.level(), EntitySpawnReason.BREEDING);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mdc68b2d20fa01f62) {
      super.readAdditionalSaveData(arg0_mdc68b2d20fa01f62);
      if (arg0_mdc68b2d20fa01f62.contains("DespawnDelay", 99)) {
         this.despawnDelay = arg0_mdc68b2d20fa01f62.getInt("DespawnDelay");
      }
   }

   public TraderLlama(EntityType<? extends TraderLlama> arg0_m04a03e6922cf9f19, Level arg1_m04a03e6922cf9f19) {
      super(arg0_m04a03e6922cf9f19, arg1_m04a03e6922cf9f19);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         this.maybeDespawn();
      }
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
      this.targetSelector.addGoal(1, new TraderLlama.TraderLlamaDefendWanderingTraderGoal(this));
      this.targetSelector
         .addGoal(
            2,
            new NearestAttackableTargetGoal<>(
               this, Zombie.class, true, (arg0_m7dfc64ee1f4a7cd6, arg1_m7dfc64ee1f4a7cd6) -> arg0_m7dfc64ee1f4a7cd6.getType() != EntityType.ZOMBIFIED_PIGLIN
            )
         );
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, AbstractIllager.class, true));
   }

   private boolean isLeashedToWanderingTrader() {
      return this.getLeashHolder() instanceof WanderingTrader;
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m3d626d4217394562,
      DifficultyInstance arg1_m3d626d4217394562,
      EntitySpawnReason arg2_m3d626d4217394562,
      @Nullable SpawnGroupData arg3_m3d626d4217394562
   ) {
      if (arg2_m3d626d4217394562 == EntitySpawnReason.EVENT) {
         this.setAge(0);
      }

      if (arg3_m3d626d4217394562 == null) {
         arg3_m3d626d4217394562 = new AgeableMob.AgeableMobGroupData(false);
      }

      return super.finalizeSpawn(arg0_m3d626d4217394562, arg1_m3d626d4217394562, arg2_m3d626d4217394562, arg3_m3d626d4217394562);
   }

   private boolean isLeashedToSomethingOtherThanTheWanderingTrader() {
      return this.isLeashed() && !this.isLeashedToWanderingTrader();
   }

   protected static class TraderLlamaDefendWanderingTraderGoal extends TargetGoal {
      private final Llama llama;
      private LivingEntity ownerLastHurtBy;
      private int timestamp;

      @Override
      public void start() {
         this.mob.setTarget(this.ownerLastHurtBy);
         Entity local1_1_mef4197ca9eb91800 = this.llama.getLeashHolder();
         if (local1_1_mef4197ca9eb91800 instanceof WanderingTrader) {
            this.timestamp = ((WanderingTrader)local1_1_mef4197ca9eb91800).getLastHurtByMobTimestamp();
         }

         super.start();
      }

      @Override
      public boolean canUse() {
         if (!this.llama.isLeashed()) {
            return false;
         } else if (!(this.llama.getLeashHolder() instanceof WanderingTrader local1_2_mb975e2175622e590)) {
            return false;
         } else {
            this.ownerLastHurtBy = local1_2_mb975e2175622e590.getLastHurtByMob();
            int local2_5_mb975e2175622e590 = local1_2_mb975e2175622e590.getLastHurtByMobTimestamp();
            return local2_5_mb975e2175622e590 != this.timestamp && this.canAttack(this.ownerLastHurtBy, TargetingConditions.DEFAULT);
         }
      }

      public TraderLlamaDefendWanderingTraderGoal(Llama arg0_me204ad5d90086a7c) {
         super(arg0_me204ad5d90086a7c, false);
         this.llama = arg0_me204ad5d90086a7c;
         this.setFlags(EnumSet.of(Goal.Flag.TARGET));
      }
   }
}

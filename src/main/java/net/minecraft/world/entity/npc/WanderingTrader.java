package net.minecraft.world.entity.npc;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.UseItemGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zoglin;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.Pair;

public class WanderingTrader extends AbstractVillager implements Consumable.OverrideConsumeSound {
   private static final int NUMBER_OF_TRADE_OFFERS = 5;
   @Nullable
   private BlockPos wanderTarget;
   private int despawnDelay;

   @Override
   protected void rewardTradeXp(MerchantOffer arg0_m34ce9c791bff9ec4) {
      if (arg0_m34ce9c791bff9ec4.shouldRewardExp()) {
         int local2_1_m34ce9c791bff9ec4 = 3 + this.random.nextInt(4);
         this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), local2_1_m34ce9c791bff9ec4));
      }
   }

   public void setWanderTarget(@Nullable BlockPos arg0_mb805c7ee666153cf) {
      this.wanderTarget = arg0_mb805c7ee666153cf;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m5139c79e5b641f8e) {
      super.addAdditionalSaveData(arg0_m5139c79e5b641f8e);
      arg0_m5139c79e5b641f8e.putInt("DespawnDelay", this.despawnDelay);
      if (this.wanderTarget != null) {
         arg0_m5139c79e5b641f8e.put("wander_target", NbtUtils.writeBlockPos(this.wanderTarget));
      }
   }

   @Override
   protected void updateTrades() {
      if (this.level().enabledFeatures().contains(FeatureFlags.TRADE_REBALANCE)) {
         this.experimentalUpdateTrades();
      } else {
         VillagerTrades.ItemListing[] local1_2_me748565b3d4373d8 = VillagerTrades.WANDERING_TRADER_TRADES.get(1);
         VillagerTrades.ItemListing[] local2_3_me748565b3d4373d8 = VillagerTrades.WANDERING_TRADER_TRADES.get(2);
         if (local1_2_me748565b3d4373d8 != null && local2_3_me748565b3d4373d8 != null) {
            MerchantOffers local3_4_me748565b3d4373d8 = this.getOffers();
            this.addOffersFromItemListings(local3_4_me748565b3d4373d8, local1_2_me748565b3d4373d8, 5);
            int local4_5_me748565b3d4373d8 = this.random.nextInt(local2_3_me748565b3d4373d8.length);
            VillagerTrades.ItemListing local5_6_me748565b3d4373d8 = local2_3_me748565b3d4373d8[local4_5_me748565b3d4373d8];
            MerchantOffer local6_7_me748565b3d4373d8 = local5_6_me748565b3d4373d8.getOffer(this, this.random);
            if (local6_7_me748565b3d4373d8 != null) {
               local3_4_me748565b3d4373d8.add(local6_7_me748565b3d4373d8);
            }
         }
      }
   }

   @Override
   public SoundEvent getNotifyTradeSound() {
      return SoundEvents.WANDERING_TRADER_YES;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         this.maybeDespawn();
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WANDERING_TRADER_DEATH;
   }

   @Override
   protected SoundEvent getTradeUpdatedSound(boolean arg0_m3620cf036786ca55) {
      return arg0_m3620cf036786ca55 ? SoundEvents.WANDERING_TRADER_YES : SoundEvents.WANDERING_TRADER_NO;
   }

   public void setDespawnDelay(int arg0_m6263da6e6187f455) {
      this.despawnDelay = arg0_m6263da6e6187f455;
   }

   public int getDespawnDelay() {
      return this.despawnDelay;
   }

   @Override
   public boolean showProgressBar() {
      return false;
   }

   private void experimentalUpdateTrades() {
      MerchantOffers local1_1_m619f670374eea65b = this.getOffers();

      for (Pair<VillagerTrades.ItemListing[], Integer> local3_3_m619f670374eea65b : VillagerTrades.EXPERIMENTAL_WANDERING_TRADER_TRADES) {
         VillagerTrades.ItemListing[] local4_4_m619f670374eea65b = local3_3_m619f670374eea65b.getLeft();
         this.addOffersFromItemListings(local1_1_m619f670374eea65b, local4_4_m619f670374eea65b, local3_3_m619f670374eea65b.getRight());
      }
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_mcc4ac7cd0c44f320, AgeableMob arg1_mcc4ac7cd0c44f320) {
      return null;
   }

   private void maybeDespawn() {
      if (this.despawnDelay > 0 && !this.isTrading() && --this.despawnDelay == 0) {
         this.discard();
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector
         .addGoal(
            0,
            new UseItemGoal<>(
               this,
               PotionContents.createItemStack(Items.POTION, Potions.INVISIBILITY),
               SoundEvents.WANDERING_TRADER_DISAPPEARED,
               arg0_m355d0cfa8a66cb2b -> this.level().isNight() && !arg0_m355d0cfa8a66cb2b.isInvisible()
            )
         );
      this.goalSelector
         .addGoal(
            0,
            new UseItemGoal<>(
               this,
               new ItemStack(Items.MILK_BUCKET),
               SoundEvents.WANDERING_TRADER_REAPPEARED,
               arg0_m849bc9db16c73010 -> this.level().isDay() && arg0_m849bc9db16c73010.isInvisible()
            )
         );
      this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Evoker.class, 12.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Vindicator.class, 8.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Vex.class, 8.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Pillager.class, 15.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Illusioner.class, 12.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zoglin.class, 10.0F, 0.5, 0.5));
      this.goalSelector.addGoal(1, new PanicGoal(this, 0.5));
      this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
      this.goalSelector.addGoal(2, new WanderingTrader.WanderToPositionGoal(this, 2.0, 0.35));
      this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35));
      this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35));
      this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
   }

   @Nullable
   BlockPos getWanderTarget() {
      return this.wanderTarget;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m73487c02518c9255, InteractionHand arg1_m73487c02518c9255) {
      ItemStack local3_1_m73487c02518c9255 = arg0_m73487c02518c9255.getItemInHand(arg1_m73487c02518c9255);
      if (!local3_1_m73487c02518c9255.is(Items.VILLAGER_SPAWN_EGG) && this.isAlive() && !this.isTrading() && !this.isBaby()) {
         if (arg1_m73487c02518c9255 == InteractionHand.MAIN_HAND) {
            arg0_m73487c02518c9255.awardStat(Stats.TALKED_TO_VILLAGER);
         }

         if (!this.level().isClientSide) {
            if (this.getOffers().isEmpty()) {
               return InteractionResult.CONSUME;
            }

            this.setTradingPlayer(arg0_m73487c02518c9255);
            this.openTradingScreen(arg0_m73487c02518c9255, this.getDisplayName(), 1);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_m73487c02518c9255, arg1_m73487c02518c9255);
      }
   }

   public WanderingTrader(EntityType<? extends WanderingTrader> arg0_mcca2432fcd413948, Level arg1_mcca2432fcd413948) {
      super(arg0_mcca2432fcd413948, arg1_mcca2432fcd413948);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isTrading() ? SoundEvents.WANDERING_TRADER_TRADE : SoundEvents.WANDERING_TRADER_AMBIENT;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m58d27163a211f26b) {
      return false;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m642728c60f39c864) {
      return SoundEvents.WANDERING_TRADER_HURT;
   }

   @Override
   public SoundEvent getConsumeSound(ItemStack arg0_me28ccbebd530c834) {
      return arg0_me28ccbebd530c834.is(Items.MILK_BUCKET) ? SoundEvents.WANDERING_TRADER_DRINK_MILK : SoundEvents.WANDERING_TRADER_DRINK_POTION;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mef471b0f95480f12) {
      super.readAdditionalSaveData(arg0_mef471b0f95480f12);
      if (arg0_mef471b0f95480f12.contains("DespawnDelay", 99)) {
         this.despawnDelay = arg0_mef471b0f95480f12.getInt("DespawnDelay");
      }

      NbtUtils.readBlockPos(arg0_mef471b0f95480f12, "wander_target").ifPresent(arg0_m75267d1cb835347e -> this.wanderTarget = arg0_m75267d1cb835347e);
      this.setAge(Math.max(0, this.getAge()));
   }

   class WanderToPositionGoal extends Goal {
      final WanderingTrader trader;
      final double stopDistance;
      final double speedModifier;

      @Override
      public void stop() {
         this.trader.setWanderTarget(null);
         WanderingTrader.this.navigation.stop();
      }

      @Override
      public boolean canUse() {
         BlockPos local1_1_m6e61bfed362b8130 = this.trader.getWanderTarget();
         return local1_1_m6e61bfed362b8130 != null && this.isTooFarAway(local1_1_m6e61bfed362b8130, this.stopDistance);
      }

      WanderToPositionGoal(WanderingTrader arg1_mda32a80eb4969948, double arg2_mda32a80eb4969948, double arg3_mda32a80eb4969948) {
         this.trader = arg1_mda32a80eb4969948;
         this.stopDistance = arg2_mda32a80eb4969948;
         this.speedModifier = arg3_mda32a80eb4969948;
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      private boolean isTooFarAway(BlockPos arg0_mba85df1e47dc6ce9, double arg1_mba85df1e47dc6ce9) {
         return !arg0_mba85df1e47dc6ce9.closerToCenterThan(this.trader.position(), arg1_mba85df1e47dc6ce9);
      }

      @Override
      public void tick() {
         BlockPos local1_1_m3dc5783728484c50 = this.trader.getWanderTarget();
         if (local1_1_m3dc5783728484c50 != null && WanderingTrader.this.navigation.isDone()) {
            if (this.isTooFarAway(local1_1_m3dc5783728484c50, 10.0)) {
               Vec3 local2_2_m3dc5783728484c50 = new Vec3(
                     local1_1_m3dc5783728484c50.getX() - this.trader.getX(),
                     local1_1_m3dc5783728484c50.getY() - this.trader.getY(),
                     local1_1_m3dc5783728484c50.getZ() - this.trader.getZ()
                  )
                  .normalize();
               Vec3 local3_3_m3dc5783728484c50 = local2_2_m3dc5783728484c50.scale(10.0).add(this.trader.getX(), this.trader.getY(), this.trader.getZ());
               WanderingTrader.this.navigation
                  .moveTo(local3_3_m3dc5783728484c50.x, local3_3_m3dc5783728484c50.y, local3_3_m3dc5783728484c50.z, this.speedModifier);
            } else {
               WanderingTrader.this.navigation
                  .moveTo(local1_1_m3dc5783728484c50.getX(), local1_1_m3dc5783728484c50.getY(), local1_1_m3dc5783728484c50.getZ(), this.speedModifier);
            }
         }
      }
   }
}

package net.minecraft.world.entity.npc;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import net.minecraft.world.entity.npc.Npc;

public abstract class AbstractVillager extends AgeableMob implements InventoryCarrier, net.minecraft.world.entity.npc.Npc, Merchant {
   private static final EntityDataAccessor<Integer> DATA_UNHAPPY_COUNTER = SynchedEntityData.defineId(AbstractVillager.class, EntityDataSerializers.INT);
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int VILLAGER_SLOT_OFFSET = 300;
   private static final int VILLAGER_INVENTORY_SIZE = 8;
   @Nullable
   private Player tradingPlayer;
   @Nullable
   protected MerchantOffers offers;
   private final SimpleContainer inventory = new SimpleContainer(8);

   @Override
   public boolean showProgressBar() {
      return true;
   }

   public void setUnhappyCounter(int arg0_m6f9fe8d4b786fe00) {
      this.entityData.set(DATA_UNHAPPY_COUNTER, arg0_m6f9fe8d4b786fe00);
   }

   @Override
   public void setTradingPlayer(@Nullable Player arg0_m444bcf66c0e217bf) {
      this.tradingPlayer = arg0_m444bcf66c0e217bf;
   }

   protected void addParticlesAroundSelf(ParticleOptions arg0_m40027f194138d19c) {
      for (int local2_1_m40027f194138d19c = 0; local2_1_m40027f194138d19c < 5; local2_1_m40027f194138d19c++) {
         double local3_2_m40027f194138d19c = this.random.nextGaussian() * 0.02;
         double local5_3_m40027f194138d19c = this.random.nextGaussian() * 0.02;
         double local7_4_m40027f194138d19c = this.random.nextGaussian() * 0.02;
         this.level()
            .addParticle(
               arg0_m40027f194138d19c,
               this.getRandomX(1.0),
               this.getRandomY() + 1.0,
               this.getRandomZ(1.0),
               local3_2_m40027f194138d19c,
               local5_3_m40027f194138d19c,
               local7_4_m40027f194138d19c
            );
      }
   }

   @Override
   public void notifyTrade(MerchantOffer arg0_mc2700a2c25f7be5f) {
      arg0_mc2700a2c25f7be5f.increaseUses();
      this.ambientSoundTime = -this.getAmbientSoundInterval();
      this.rewardTradeXp(arg0_mc2700a2c25f7be5f);
      if (this.tradingPlayer instanceof ServerPlayer) {
         CriteriaTriggers.TRADE.trigger((ServerPlayer)this.tradingPlayer, this, arg0_mc2700a2c25f7be5f.getResult());
      }
   }

   protected void stopTrading() {
      this.setTradingPlayer(null);
   }

   @Nullable
   @Override
   public Entity teleport(TeleportTransition arg0_m13067049b617f4c8) {
      this.stopTrading();
      return super.teleport(arg0_m13067049b617f4c8);
   }

   public AbstractVillager(EntityType<? extends AbstractVillager> arg0_mf978ad1caceaa729, Level arg1_mf978ad1caceaa729) {
      super(arg0_mf978ad1caceaa729, arg1_mf978ad1caceaa729);
      this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
   }

   protected void addOffersFromItemListings(
      MerchantOffers arg0_m32bb98beb940b52f, VillagerTrades.ItemListing[] arg1_m32bb98beb940b52f, int arg2_m32bb98beb940b52f
   ) {
      ArrayList<VillagerTrades.ItemListing> local4_1_m32bb98beb940b52f = Lists.newArrayList(arg1_m32bb98beb940b52f);
      int local5_2_m32bb98beb940b52f = 0;

      while (local5_2_m32bb98beb940b52f < arg2_m32bb98beb940b52f && !local4_1_m32bb98beb940b52f.isEmpty()) {
         MerchantOffer local6_3_m32bb98beb940b52f = local4_1_m32bb98beb940b52f.remove(this.random.nextInt(local4_1_m32bb98beb940b52f.size()))
            .getOffer(this, this.random);
         if (local6_3_m32bb98beb940b52f != null) {
            arg0_m32bb98beb940b52f.add(local6_3_m32bb98beb940b52f);
            local5_2_m32bb98beb940b52f++;
         }
      }
   }

   @Override
   public SimpleContainer getInventory() {
      return this.inventory;
   }

   protected abstract void updateTrades();

   public void playCelebrateSound() {
      this.makeSound(SoundEvents.VILLAGER_CELEBRATE);
   }

   @Override
   public void die(DamageSource arg0_m748dfaed2ea44439) {
      super.die(arg0_m748dfaed2ea44439);
      this.stopTrading();
   }

   @Override
   public boolean stillValid(Player arg0_m923c2e5ec78257cd) {
      return this.getTradingPlayer() == arg0_m923c2e5ec78257cd && this.isAlive() && arg0_m923c2e5ec78257cd.canInteractWithEntity(this, 4.0);
   }

   @Nullable
   @Override
   public Player getTradingPlayer() {
      return this.tradingPlayer;
   }

   protected SoundEvent getTradeUpdatedSound(boolean arg0_m9b8bc602b11a48ac) {
      return arg0_m9b8bc602b11a48ac ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO;
   }

   @Override
   public int getVillagerXp() {
      return 0;
   }

   @Override
   public Vec3 getRopeHoldPosition(float arg0_mebc8ef00ee781c42) {
      float local2_1_mebc8ef00ee781c42 = Mth.lerp(arg0_mebc8ef00ee781c42, this.yBodyRotO, this.yBodyRot) * (float) (Math.PI / 180.0);
      Vec3 local3_2_mebc8ef00ee781c42 = new Vec3(0.0, this.getBoundingBox().getYsize() - 1.0, 0.2);
      return this.getPosition(arg0_mebc8ef00ee781c42).add(local3_2_mebc8ef00ee781c42.yRot(-local2_1_mebc8ef00ee781c42));
   }

   protected abstract void rewardTradeXp(MerchantOffer var1);

   @Override
   public MerchantOffers getOffers() {
      if (this.level().isClientSide) {
         throw new IllegalStateException("Cannot load Villager offers on the client");
      }

      if (this.offers == null) {
         this.offers = new MerchantOffers();
         this.updateTrades();
      }

      return this.offers;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mbb9e2d5f5991b8e5) {
      super.readAdditionalSaveData(arg0_mbb9e2d5f5991b8e5);
      if (arg0_mbb9e2d5f5991b8e5.contains("Offers")) {
         MerchantOffers.CODEC
            .parse(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), arg0_mbb9e2d5f5991b8e5.get("Offers"))
            .resultOrPartial(Util.prefix("Failed to load offers: ", LOGGER::warn))
            .ifPresent(arg0_me9b0dac05722d92a -> this.offers = arg0_me9b0dac05722d92a);
      }

      this.readInventoryFromTag(arg0_mbb9e2d5f5991b8e5, this.registryAccess());
   }

   public boolean isTrading() {
      return this.tradingPlayer != null;
   }

   @Override
   public boolean canBeLeashed() {
      return false;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m8be1685ab39aa905) {
      super.defineSynchedData(arg0_m8be1685ab39aa905);
      arg0_m8be1685ab39aa905.define(DATA_UNHAPPY_COUNTER, 0);
   }

   @Override
   public void notifyTradeUpdated(ItemStack arg0_m7d0e7ff2f995a401) {
      if (!this.level().isClientSide && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
         this.ambientSoundTime = -this.getAmbientSoundInterval();
         this.makeSound(this.getTradeUpdatedSound(!arg0_m7d0e7ff2f995a401.isEmpty()));
      }
   }

   @Override
   public boolean isClientSide() {
      return this.level().isClientSide;
   }

   public int getUnhappyCounter() {
      return this.entityData.get(DATA_UNHAPPY_COUNTER);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m5b4925892c017c87) {
      super.addAdditionalSaveData(arg0_m5b4925892c017c87);
      if (!this.level().isClientSide) {
         MerchantOffers local2_1_m5b4925892c017c87 = this.getOffers();
         if (!local2_1_m5b4925892c017c87.isEmpty()) {
            arg0_m5b4925892c017c87.put(
               "Offers",
               MerchantOffers.CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), local2_1_m5b4925892c017c87).getOrThrow()
            );
         }
      }

      this.writeInventoryToTag(arg0_m5b4925892c017c87, this.registryAccess());
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_mc99a337b26c32c80,
      DifficultyInstance arg1_mc99a337b26c32c80,
      EntitySpawnReason arg2_mc99a337b26c32c80,
      @Nullable SpawnGroupData arg3_mc99a337b26c32c80
   ) {
      if (arg3_mc99a337b26c32c80 == null) {
         arg3_mc99a337b26c32c80 = new AgeableMob.AgeableMobGroupData(false);
      }

      return super.finalizeSpawn(arg0_mc99a337b26c32c80, arg1_mc99a337b26c32c80, arg2_mc99a337b26c32c80, arg3_mc99a337b26c32c80);
   }

   @Override
   public void overrideOffers(@Nullable MerchantOffers arg0_m7ea83bc8400db0c2) {
   }

   @Override
   public SoundEvent getNotifyTradeSound() {
      return SoundEvents.VILLAGER_YES;
   }

   @Override
   public void overrideXp(int arg0_m05190a078f2b7455) {
   }

   @Override
   public SlotAccess getSlot(int arg0_md832ccc6ad455b3a) {
      int local2_1_md832ccc6ad455b3a = arg0_md832ccc6ad455b3a - 300;
      return local2_1_md832ccc6ad455b3a >= 0 && local2_1_md832ccc6ad455b3a < this.inventory.getContainerSize()
         ? SlotAccess.forContainer(this.inventory, local2_1_md832ccc6ad455b3a)
         : super.getSlot(arg0_md832ccc6ad455b3a);
   }
}

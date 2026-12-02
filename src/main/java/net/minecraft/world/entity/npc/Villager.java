package net.minecraft.world.entity.npc;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.SpawnUtil;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ReputationEventHandler;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.VillagerGoalPackages;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.sensing.GolemSensor;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.schedule.Schedule;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public class Villager extends AbstractVillager implements ReputationEventHandler, VillagerDataHolder {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final EntityDataAccessor<VillagerData> DATA_VILLAGER_DATA = SynchedEntityData.defineId(Villager.class, EntityDataSerializers.VILLAGER_DATA);
   public static final int BREEDING_FOOD_THRESHOLD = 12;
   public static final Map<Item, Integer> FOOD_POINTS = ImmutableMap.of(Items.BREAD, 4, Items.POTATO, 1, Items.CARROT, 1, Items.BEETROOT, 1);
   private static final int TRADES_PER_LEVEL = 2;
   private static final int MAX_GOSSIP_TOPICS = 10;
   private static final int GOSSIP_COOLDOWN = 1200;
   private static final int GOSSIP_DECAY_INTERVAL = 24000;
   private static final int HOW_FAR_AWAY_TO_TALK_TO_OTHER_VILLAGERS_ABOUT_GOLEMS = 10;
   private static final int HOW_MANY_VILLAGERS_NEED_TO_AGREE_TO_SPAWN_A_GOLEM = 5;
   private static final long TIME_SINCE_SLEEPING_FOR_GOLEM_SPAWNING = 24000L;
   @VisibleForTesting
   public static final float SPEED_MODIFIER = 0.5F;
   private int updateMerchantTimer;
   private boolean increaseProfessionLevelOnUpdate;
   @Nullable
   private Player lastTradedPlayer;
   private boolean chasing;
   private int foodLevel;
   private final GossipContainer gossips = new GossipContainer();
   private long lastGossipTime;
   private long lastGossipDecayTime;
   private int villagerXp;
   private long lastRestockGameTime;
   private int numberOfRestocksToday;
   private long lastRestockCheckDayTime;
   private boolean assignProfessionWhenSpawned;
   private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
      MemoryModuleType.HOME,
      MemoryModuleType.JOB_SITE,
      MemoryModuleType.POTENTIAL_JOB_SITE,
      MemoryModuleType.MEETING_POINT,
      MemoryModuleType.NEAREST_LIVING_ENTITIES,
      MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
      MemoryModuleType.VISIBLE_VILLAGER_BABIES,
      MemoryModuleType.NEAREST_PLAYERS,
      MemoryModuleType.NEAREST_VISIBLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
      MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
      MemoryModuleType.ITEM_PICKUP_COOLDOWN_TICKS,
      MemoryModuleType.WALK_TARGET,
      MemoryModuleType.LOOK_TARGET,
      MemoryModuleType.INTERACTION_TARGET,
      MemoryModuleType.BREED_TARGET,
      MemoryModuleType.PATH,
      MemoryModuleType.DOORS_TO_CLOSE,
      MemoryModuleType.NEAREST_BED,
      MemoryModuleType.HURT_BY,
      MemoryModuleType.HURT_BY_ENTITY,
      MemoryModuleType.NEAREST_HOSTILE,
      MemoryModuleType.SECONDARY_JOB_SITE,
      MemoryModuleType.HIDING_PLACE,
      MemoryModuleType.HEARD_BELL_TIME,
      MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
      MemoryModuleType.LAST_SLEPT,
      MemoryModuleType.LAST_WOKEN,
      MemoryModuleType.LAST_WORKED_AT_POI,
      MemoryModuleType.GOLEM_DETECTED_RECENTLY
   );
   private static final ImmutableList<SensorType<? extends Sensor<? super Villager>>> SENSOR_TYPES = ImmutableList.of(
      SensorType.NEAREST_LIVING_ENTITIES,
      SensorType.NEAREST_PLAYERS,
      SensorType.NEAREST_ITEMS,
      SensorType.NEAREST_BED,
      SensorType.HURT_BY,
      SensorType.VILLAGER_HOSTILES,
      SensorType.VILLAGER_BABIES,
      SensorType.SECONDARY_POIS,
      SensorType.GOLEM_DETECTED
   );
   public static final Map<MemoryModuleType<GlobalPos>, BiPredicate<Villager, Holder<PoiType>>> POI_MEMORIES = ImmutableMap.of(
      MemoryModuleType.HOME,
      (arg0_m5f1a9030219c722d, arg1_m5f1a9030219c722d) -> arg1_m5f1a9030219c722d.is(PoiTypes.HOME),
      MemoryModuleType.JOB_SITE,
      (arg0_m55f92932b31c76f1, arg1_m55f92932b31c76f1) -> arg0_m55f92932b31c76f1.getVillagerData().getProfession().heldJobSite().test(arg1_m55f92932b31c76f1),
      MemoryModuleType.POTENTIAL_JOB_SITE,
      (arg0_ma26df8319795f0c7, arg1_ma26df8319795f0c7) -> VillagerProfession.ALL_ACQUIRABLE_JOBS.test(arg1_ma26df8319795f0c7),
      MemoryModuleType.MEETING_POINT,
      (arg0_m5cfeb15abcce0cb5, arg1_m5cfeb15abcce0cb5) -> arg1_m5cfeb15abcce0cb5.is(PoiTypes.MEETING)
   );

   @Override
   protected void pickUpItem(ServerLevel arg0_mea26eddb0aead22f, ItemEntity arg1_mea26eddb0aead22f) {
      InventoryCarrier.pickUpItem(arg0_mea26eddb0aead22f, this, this, arg1_mea26eddb0aead22f);
   }

   public GossipContainer getGossips() {
      return this.gossips;
   }

   public boolean shouldRestock() {
      long local1_1_maec76fc6e1bdaaaf = this.lastRestockGameTime + 12000L;
      long local3_2_maec76fc6e1bdaaaf = this.level().getGameTime();
      boolean local5_5_maec76fc6e1bdaaaf = local3_2_maec76fc6e1bdaaaf > local1_1_maec76fc6e1bdaaaf;
      long local6_6_maec76fc6e1bdaaaf = this.level().getDayTime();
      if (this.lastRestockCheckDayTime > 0L) {
         long local8_7_maec76fc6e1bdaaaf = this.lastRestockCheckDayTime / 24000L;
         long local10_8_maec76fc6e1bdaaaf = local6_6_maec76fc6e1bdaaaf / 24000L;
         local5_5_maec76fc6e1bdaaaf |= local10_8_maec76fc6e1bdaaaf > local8_7_maec76fc6e1bdaaaf;
      }

      this.lastRestockCheckDayTime = local6_6_maec76fc6e1bdaaaf;
      if (local5_5_maec76fc6e1bdaaaf) {
         this.lastRestockGameTime = local3_2_maec76fc6e1bdaaaf;
         this.resetNumberOfRestocks();
      }

      return this.allowedToRestock() && this.needsToRestock();
   }

   private void resetSpecialPrices() {
      if (!this.level().isClientSide()) {
         for (MerchantOffer local2_2_md59f291bd6930b19 : this.getOffers()) {
            local2_2_md59f291bd6930b19.resetSpecialPriceDiff();
         }
      }
   }

   public void eatAndDigestFood() {
      this.eatUntilFull();
      this.digestFood(12);
   }

   @Override
   protected Component getTypeName() {
      return Component.translatable(
         this.getType().getDescriptionId() + "." + BuiltInRegistries.VILLAGER_PROFESSION.getKey(this.getVillagerData().getProfession()).getPath()
      );
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m248309b566bfa36f) {
      return SoundEvents.VILLAGER_HURT;
   }

   private void updateDemand() {
      for (MerchantOffer local2_2_mce7222d8360023f4 : this.getOffers()) {
         local2_2_mce7222d8360023f4.updateDemand();
      }
   }

   @Override
   public void onReputationEventFrom(ReputationEventType arg0_m77ea3616a61c8560, Entity arg1_m77ea3616a61c8560) {
      if (arg0_m77ea3616a61c8560 == ReputationEventType.ZOMBIE_VILLAGER_CURED) {
         this.gossips.add(arg1_m77ea3616a61c8560.getUUID(), GossipType.MAJOR_POSITIVE, 20);
         this.gossips.add(arg1_m77ea3616a61c8560.getUUID(), GossipType.MINOR_POSITIVE, 25);
      } else if (arg0_m77ea3616a61c8560 == ReputationEventType.TRADE) {
         this.gossips.add(arg1_m77ea3616a61c8560.getUUID(), GossipType.TRADING, 2);
      } else if (arg0_m77ea3616a61c8560 == ReputationEventType.VILLAGER_HURT) {
         this.gossips.add(arg1_m77ea3616a61c8560.getUUID(), GossipType.MINOR_NEGATIVE, 25);
      } else if (arg0_m77ea3616a61c8560 == ReputationEventType.VILLAGER_KILLED) {
         this.gossips.add(arg1_m77ea3616a61c8560.getUUID(), GossipType.MAJOR_NEGATIVE, 25);
      }
   }

   private void resendOffersToTradingPlayer() {
      MerchantOffers local1_1_mba1efdad3c3b6f7e = this.getOffers();
      Player local2_2_mba1efdad3c3b6f7e = this.getTradingPlayer();
      if (local2_2_mba1efdad3c3b6f7e != null && !local1_1_mba1efdad3c3b6f7e.isEmpty()) {
         local2_2_mba1efdad3c3b6f7e.sendMerchantOffers(
            local2_2_mba1efdad3c3b6f7e.containerMenu.containerId,
            local1_1_mba1efdad3c3b6f7e,
            this.getVillagerData().getLevel(),
            this.getVillagerXp(),
            this.showProgressBar(),
            this.canRestock()
         );
      }
   }

   public Villager(EntityType<? extends Villager> arg0_me906ad0b852b8a27, Level arg1_me906ad0b852b8a27) {
      this(arg0_me906ad0b852b8a27, arg1_me906ad0b852b8a27, VillagerType.PLAINS);
   }

   @Nullable
   public Villager getBreedOffspring(ServerLevel arg0_m56a21b83d090bbfe, AgeableMob arg1_m56a21b83d090bbfe) {
      double local3_1_m56a21b83d090bbfe = this.random.nextDouble();
      VillagerType local5_2_m56a21b83d090bbfe;
      if (local3_1_m56a21b83d090bbfe < 0.5) {
         local5_2_m56a21b83d090bbfe = VillagerType.byBiome(arg0_m56a21b83d090bbfe.getBiome(this.blockPosition()));
      } else if (local3_1_m56a21b83d090bbfe < 0.75) {
         local5_2_m56a21b83d090bbfe = this.getVillagerData().getType();
      } else {
         local5_2_m56a21b83d090bbfe = ((Villager)arg1_m56a21b83d090bbfe).getVillagerData().getType();
      }

      Villager local6_7_m56a21b83d090bbfe = new Villager(EntityType.VILLAGER, arg0_m56a21b83d090bbfe, local5_2_m56a21b83d090bbfe);
      local6_7_m56a21b83d090bbfe.finalizeSpawn(
         arg0_m56a21b83d090bbfe, arg0_m56a21b83d090bbfe.getCurrentDifficultyAt(local6_7_m56a21b83d090bbfe.blockPosition()), EntitySpawnReason.BREEDING, null
      );
      return local6_7_m56a21b83d090bbfe;
   }

   private void increaseMerchantCareer() {
      this.setVillagerData(this.getVillagerData().setLevel(this.getVillagerData().getLevel() + 1));
      this.updateTrades();
   }

   public boolean hasExcessFood() {
      return this.countFoodPointsInInventory() >= 24;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m7a98178ed79510d1) {
      super.readAdditionalSaveData(arg0_m7a98178ed79510d1);
      if (arg0_m7a98178ed79510d1.contains("VillagerData", 10)) {
         VillagerData.CODEC
            .parse(NbtOps.INSTANCE, arg0_m7a98178ed79510d1.get("VillagerData"))
            .resultOrPartial(LOGGER::error)
            .ifPresent(arg0_ma35fb5bb513f9204 -> this.entityData.set(DATA_VILLAGER_DATA, arg0_ma35fb5bb513f9204));
      }

      if (arg0_m7a98178ed79510d1.contains("FoodLevel", 1)) {
         this.foodLevel = arg0_m7a98178ed79510d1.getByte("FoodLevel");
      }

      ListTag local2_3_m7a98178ed79510d1 = arg0_m7a98178ed79510d1.getList("Gossips", 10);
      this.gossips.update(new Dynamic<>(NbtOps.INSTANCE, local2_3_m7a98178ed79510d1));
      if (arg0_m7a98178ed79510d1.contains("Xp", 3)) {
         this.villagerXp = arg0_m7a98178ed79510d1.getInt("Xp");
      }

      this.lastRestockGameTime = arg0_m7a98178ed79510d1.getLong("LastRestock");
      this.lastGossipDecayTime = arg0_m7a98178ed79510d1.getLong("LastGossipDecay");
      if (this.level() instanceof ServerLevel) {
         this.refreshBrain((ServerLevel)this.level());
      }

      this.numberOfRestocksToday = arg0_m7a98178ed79510d1.getInt("RestocksToday");
      if (arg0_m7a98178ed79510d1.contains("AssignProfessionWhenSpawned")) {
         this.assignProfessionWhenSpawned = arg0_m7a98178ed79510d1.getBoolean("AssignProfessionWhenSpawned");
      }
   }

   @Override
   public void stopSleeping() {
      super.stopSleeping();
      this.brain.setMemory(MemoryModuleType.LAST_WOKEN, this.level().getGameTime());
   }

   public void gossip(ServerLevel arg0_m29f97aab3f4e2f46, Villager arg1_m29f97aab3f4e2f46, long arg2_m29f97aab3f4e2f46) {
      if ((arg2_m29f97aab3f4e2f46 < this.lastGossipTime || arg2_m29f97aab3f4e2f46 >= this.lastGossipTime + 1200L)
         && (arg2_m29f97aab3f4e2f46 < arg1_m29f97aab3f4e2f46.lastGossipTime || arg2_m29f97aab3f4e2f46 >= arg1_m29f97aab3f4e2f46.lastGossipTime + 1200L)) {
         this.gossips.transferFrom(arg1_m29f97aab3f4e2f46.gossips, this.random, 10);
         this.lastGossipTime = arg2_m29f97aab3f4e2f46;
         arg1_m29f97aab3f4e2f46.lastGossipTime = arg2_m29f97aab3f4e2f46;
         this.spawnGolemIfNeeded(arg0_m29f97aab3f4e2f46, arg2_m29f97aab3f4e2f46, 5);
      }
   }

   public boolean wantsToSpawnGolem(long arg0_mcb4c744818adfeba) {
      return !this.golemSpawnConditionsMet(this.level().getGameTime()) ? false : !this.brain.hasMemoryValue(MemoryModuleType.GOLEM_DETECTED_RECENTLY);
   }

   private void updateSpecialPrices(Player arg0_mb5b0426ac4cbc4a5) {
      int local2_1_mb5b0426ac4cbc4a5 = this.getPlayerReputation(arg0_mb5b0426ac4cbc4a5);
      if (local2_1_mb5b0426ac4cbc4a5 != 0) {
         for (MerchantOffer local4_3_mb5b0426ac4cbc4a5 : this.getOffers()) {
            local4_3_mb5b0426ac4cbc4a5.addToSpecialPriceDiff(-Mth.floor(local2_1_mb5b0426ac4cbc4a5 * local4_3_mb5b0426ac4cbc4a5.getPriceMultiplier()));
         }
      }

      if (arg0_mb5b0426ac4cbc4a5.hasEffect(MobEffects.HERO_OF_THE_VILLAGE)) {
         MobEffectInstance local3_6_mb5b0426ac4cbc4a5 = arg0_mb5b0426ac4cbc4a5.getEffect(MobEffects.HERO_OF_THE_VILLAGE);
         int local4_7_mb5b0426ac4cbc4a5 = local3_6_mb5b0426ac4cbc4a5.getAmplifier();

         for (MerchantOffer local6_9_mb5b0426ac4cbc4a5 : this.getOffers()) {
            double local7_10_mb5b0426ac4cbc4a5 = 0.3 + 0.0625 * local4_7_mb5b0426ac4cbc4a5;
            int local9_11_mb5b0426ac4cbc4a5 = (int)Math.floor(local7_10_mb5b0426ac4cbc4a5 * local6_9_mb5b0426ac4cbc4a5.getBaseCostA().getCount());
            local6_9_mb5b0426ac4cbc4a5.addToSpecialPriceDiff(-Math.max(local9_11_mb5b0426ac4cbc4a5, 1));
         }
      }
   }

   @Override
   public VillagerData getVillagerData() {
      return this.entityData.get(DATA_VILLAGER_DATA);
   }

   public void restock() {
      this.updateDemand();

      for (MerchantOffer local2_2_m6335d6dee883d265 : this.getOffers()) {
         local2_2_m6335d6dee883d265.resetUses();
      }

      this.resendOffersToTradingPlayer();
      this.lastRestockGameTime = this.level().getGameTime();
      this.numberOfRestocksToday++;
   }

   public Villager(EntityType<? extends Villager> arg0_m7f7e9a0b91b5dab8, Level arg1_m7f7e9a0b91b5dab8, VillagerType arg2_m7f7e9a0b91b5dab8) {
      super(arg0_m7f7e9a0b91b5dab8, arg1_m7f7e9a0b91b5dab8);
      ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
      this.getNavigation().setCanFloat(true);
      this.getNavigation().setRequiredPathLength(48.0F);
      this.setCanPickUpLoot(true);
      this.setVillagerData(this.getVillagerData().setType(arg2_m7f7e9a0b91b5dab8).setProfession(VillagerProfession.NONE));
   }

   @Override
   public boolean canRestock() {
      return true;
   }

   private void eatUntilFull() {
      if (this.hungry() && this.countFoodPointsInInventory() != 0) {
         for (int local1_1_mcedafd963a4853b3 = 0; local1_1_mcedafd963a4853b3 < this.getInventory().getContainerSize(); local1_1_mcedafd963a4853b3++) {
            ItemStack local2_2_mcedafd963a4853b3 = this.getInventory().getItem(local1_1_mcedafd963a4853b3);
            if (!local2_2_mcedafd963a4853b3.isEmpty()) {
               Integer local3_3_mcedafd963a4853b3 = FOOD_POINTS.get(local2_2_mcedafd963a4853b3.getItem());
               if (local3_3_mcedafd963a4853b3 != null) {
                  int local4_4_mcedafd963a4853b3 = local2_2_mcedafd963a4853b3.getCount();

                  for (int local5_5_mcedafd963a4853b3 = local4_4_mcedafd963a4853b3; local5_5_mcedafd963a4853b3 > 0; local5_5_mcedafd963a4853b3--) {
                     this.foodLevel = this.foodLevel + local3_3_mcedafd963a4853b3;
                     this.getInventory().removeItem(local1_1_mcedafd963a4853b3, 1);
                     if (!this.hungry()) {
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private void maybeDecayGossip() {
      long local1_1_mc48158d001d4a060 = this.level().getGameTime();
      if (this.lastGossipDecayTime == 0L) {
         this.lastGossipDecayTime = local1_1_mc48158d001d4a060;
      } else if (local1_1_mc48158d001d4a060 >= this.lastGossipDecayTime + 24000L) {
         this.gossips.decay();
         this.lastGossipDecayTime = local1_1_mc48158d001d4a060;
      }
   }

   @Nullable
   @Override
   protected SoundEvent getAmbientSound() {
      if (this.isSleeping()) {
         return null;
      } else {
         return this.isTrading() ? SoundEvents.VILLAGER_TRADE : SoundEvents.VILLAGER_AMBIENT;
      }
   }

   private void setUnhappy() {
      this.setUnhappyCounter(40);
      if (!this.level().isClientSide()) {
         this.makeSound(SoundEvents.VILLAGER_NO);
      }
   }

   @Override
   public int getVillagerXp() {
      return this.villagerXp;
   }

   public boolean wantsMoreFood() {
      return this.countFoodPointsInInventory() < 12;
   }

   @Override
   public void setTradingPlayer(@Nullable Player arg0_mc000407de81d297a) {
      boolean local2_3_mc000407de81d297a = this.getTradingPlayer() != null && arg0_mc000407de81d297a == null;
      super.setTradingPlayer(arg0_mc000407de81d297a);
      if (local2_3_mc000407de81d297a) {
         this.stopTrading();
      }
   }

   @Override
   protected void stopTrading() {
      super.stopTrading();
      this.resetSpecialPrices();
   }

   private void catchUpDemand() {
      int local1_1_mcb05fe711759f340 = 2 - this.numberOfRestocksToday;
      if (local1_1_mcb05fe711759f340 > 0) {
         for (MerchantOffer local3_3_mcb05fe711759f340 : this.getOffers()) {
            local3_3_mcb05fe711759f340.resetUses();
         }
      }

      for (int local2_6_mcb05fe711759f340 = 0; local2_6_mcb05fe711759f340 < local1_1_mcb05fe711759f340; local2_6_mcb05fe711759f340++) {
         this.updateDemand();
      }

      this.resendOffersToTradingPlayer();
   }

   @Override
   public void thunderHit(ServerLevel arg0_m6a2bba140241be43, LightningBolt arg1_m6a2bba140241be43) {
      if (arg0_m6a2bba140241be43.getDifficulty() != Difficulty.PEACEFUL) {
         LOGGER.info("Villager {} was struck by lightning {}.", this, arg1_m6a2bba140241be43);
         Witch local3_1_m6a2bba140241be43 = this.convertTo(
            EntityType.WITCH,
            ConversionParams.single(this, false, false),
            arg1_m2e8007b8579f9900 -> {
               arg1_m2e8007b8579f9900.finalizeSpawn(
                  arg0_m6a2bba140241be43,
                  arg0_m6a2bba140241be43.getCurrentDifficultyAt(arg1_m2e8007b8579f9900.blockPosition()),
                  EntitySpawnReason.CONVERSION,
                  null
               );
               arg1_m2e8007b8579f9900.setPersistenceRequired();
               this.releaseAllPois();
            }
         );
         if (local3_1_m6a2bba140241be43 == null) {
            super.thunderHit(arg0_m6a2bba140241be43, arg1_m6a2bba140241be43);
         }
      } else {
         super.thunderHit(arg0_m6a2bba140241be43, arg1_m6a2bba140241be43);
      }
   }

   @Override
   protected Brain<?> makeBrain(Dynamic<?> arg0_m79a7a9f815e82125) {
      Brain<Villager> local2_1_m79a7a9f815e82125 = this.brainProvider().makeBrain(arg0_m79a7a9f815e82125);
      this.registerBrainGoals(local2_1_m79a7a9f815e82125);
      return local2_1_m79a7a9f815e82125;
   }

   @Override
   protected void rewardTradeXp(MerchantOffer arg0_m64ff538add8bbdd2) {
      int local2_1_m64ff538add8bbdd2 = 3 + this.random.nextInt(4);
      this.villagerXp = this.villagerXp + arg0_m64ff538add8bbdd2.getXp();
      this.lastTradedPlayer = this.getTradingPlayer();
      if (this.shouldIncreaseLevel()) {
         this.updateMerchantTimer = 40;
         this.increaseProfessionLevelOnUpdate = true;
         local2_1_m64ff538add8bbdd2 += 5;
      }

      if (arg0_m64ff538add8bbdd2.shouldRewardExp()) {
         this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5, this.getZ(), local2_1_m64ff538add8bbdd2));
      }
   }

   public void spawnGolemIfNeeded(ServerLevel arg0_m2348305da42c5bba, long arg1_m2348305da42c5bba, int arg2_m2348305da42c5bba) {
      if (this.wantsToSpawnGolem(arg1_m2348305da42c5bba)) {
         AABB local5_1_m2348305da42c5bba = this.getBoundingBox().inflate(10.0, 10.0, 10.0);
         List<Villager> local6_2_m2348305da42c5bba = arg0_m2348305da42c5bba.getEntitiesOfClass(Villager.class, local5_1_m2348305da42c5bba);
         List<Villager> local7_3_m2348305da42c5bba = local6_2_m2348305da42c5bba.stream()
            .filter(arg1_mc9fed18cca4da1f6 -> arg1_mc9fed18cca4da1f6.wantsToSpawnGolem(arg1_m2348305da42c5bba))
            .limit(5L)
            .toList();
         if (local7_3_m2348305da42c5bba.size() >= arg2_m2348305da42c5bba
            && !SpawnUtil.trySpawnMob(
                  EntityType.IRON_GOLEM,
                  EntitySpawnReason.MOB_SUMMONED,
                  arg0_m2348305da42c5bba,
                  this.blockPosition(),
                  10,
                  8,
                  6,
                  SpawnUtil.Strategy.LEGACY_IRON_GOLEM,
                  false
               )
               .isEmpty()) {
            local6_2_m2348305da42c5bba.forEach(GolemSensor::golemDetected);
         }
      }
   }

   @Override
   public void setVillagerData(VillagerData arg0_m79b8d4ab1bd7b690) {
      VillagerData local2_1_m79b8d4ab1bd7b690 = this.getVillagerData();
      if (local2_1_m79b8d4ab1bd7b690.getProfession() != arg0_m79b8d4ab1bd7b690.getProfession()) {
         this.offers = null;
      }

      this.entityData.set(DATA_VILLAGER_DATA, arg0_m79b8d4ab1bd7b690);
   }

   public boolean assignProfessionWhenSpawned() {
      return this.assignProfessionWhenSpawned;
   }

   @Override
   public boolean removeWhenFarAway(double arg0_m86c5130dd4f132e8) {
      return false;
   }

   private boolean needsToRestock() {
      for (MerchantOffer local2_2_mf752aa982b36be0d : this.getOffers()) {
         if (local2_2_mf752aa982b36be0d.needsRestock()) {
            return true;
         }
      }

      return false;
   }

   @Override
   protected Brain.Provider<Villager> brainProvider() {
      return Brain.provider(MEMORY_TYPES, SENSOR_TYPES);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.getUnhappyCounter() > 0) {
         this.setUnhappyCounter(this.getUnhappyCounter() - 1);
      }

      this.maybeDecayGossip();
   }

   private boolean golemSpawnConditionsMet(long arg0_m2271fe68499706ff) {
      Optional<Long> local3_1_m2271fe68499706ff = this.brain.getMemory(MemoryModuleType.LAST_SLEPT);
      return local3_1_m2271fe68499706ff.filter(arg1_m3bb8365db6c24ec9 -> arg0_m2271fe68499706ff - arg1_m3bb8365db6c24ec9 < 24000L).isPresent();
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m0cac9f1e9c3fbddb,
      DifficultyInstance arg1_m0cac9f1e9c3fbddb,
      EntitySpawnReason arg2_m0cac9f1e9c3fbddb,
      @Nullable SpawnGroupData arg3_m0cac9f1e9c3fbddb
   ) {
      if (arg2_m0cac9f1e9c3fbddb == EntitySpawnReason.BREEDING) {
         this.setVillagerData(this.getVillagerData().setProfession(VillagerProfession.NONE));
      }

      if (arg2_m0cac9f1e9c3fbddb == EntitySpawnReason.COMMAND
         || arg2_m0cac9f1e9c3fbddb == EntitySpawnReason.SPAWN_ITEM_USE
         || EntitySpawnReason.isSpawner(arg2_m0cac9f1e9c3fbddb)
         || arg2_m0cac9f1e9c3fbddb == EntitySpawnReason.DISPENSER) {
         this.setVillagerData(this.getVillagerData().setType(VillagerType.byBiome(arg0_m0cac9f1e9c3fbddb.getBiome(this.blockPosition()))));
      }

      if (arg2_m0cac9f1e9c3fbddb == EntitySpawnReason.STRUCTURE) {
         this.assignProfessionWhenSpawned = true;
      }

      return super.finalizeSpawn(arg0_m0cac9f1e9c3fbddb, arg1_m0cac9f1e9c3fbddb, arg2_m0cac9f1e9c3fbddb, arg3_m0cac9f1e9c3fbddb);
   }

   private void startTrading(Player arg0_md6c333894261465f) {
      this.updateSpecialPrices(arg0_md6c333894261465f);
      this.setTradingPlayer(arg0_md6c333894261465f);
      this.openTradingScreen(arg0_md6c333894261465f, this.getDisplayName(), this.getVillagerData().getLevel());
   }

   private void tellWitnessesThatIWasMurdered(Entity arg0_ma3f34494abe2adab) {
      if (this.level() instanceof ServerLevel local2_1_ma3f34494abe2adab) {
         Optional<NearestVisibleLivingEntities> local3_2_ma3f34494abe2adab = this.brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
         if (!local3_2_ma3f34494abe2adab.isEmpty()) {
            local3_2_ma3f34494abe2adab.get()
               .findAll(ReputationEventHandler.class::isInstance)
               .forEach(
                  arg2_mc3c35e6aaca4a45a -> local2_1_ma3f34494abe2adab.onReputationEvent(
                     ReputationEventType.VILLAGER_KILLED, arg0_ma3f34494abe2adab, (ReputationEventHandler)arg2_mc3c35e6aaca4a45a
                  )
               );
         }
      }
   }

   public int getPlayerReputation(Player arg0_m06009d440196d6ed) {
      return this.gossips.getReputation(arg0_m06009d440196d6ed.getUUID(), arg0_mc9c425f053f24d77 -> true);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m76c415297866a24e) {
      super.defineSynchedData(arg0_m76c415297866a24e);
      arg0_m76c415297866a24e.define(DATA_VILLAGER_DATA, new VillagerData(VillagerType.PLAINS, VillagerProfession.NONE, 1));
   }

   private void releaseAllPois() {
      this.releasePoi(MemoryModuleType.HOME);
      this.releasePoi(MemoryModuleType.JOB_SITE);
      this.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
      this.releasePoi(MemoryModuleType.MEETING_POINT);
   }

   public void setVillagerXp(int arg0_ma31ceb9cdde17e36) {
      this.villagerXp = arg0_ma31ceb9cdde17e36;
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   private int countFoodPointsInInventory() {
      SimpleContainer local1_1_m4f5a63851ba675a3 = this.getInventory();
      return FOOD_POINTS.entrySet()
         .stream()
         .mapToInt(arg1_mdd72eca3ebb5a65f -> local1_1_m4f5a63851ba675a3.countItem(arg1_mdd72eca3ebb5a65f.getKey()) * arg1_mdd72eca3ebb5a65f.getValue())
         .sum();
   }

   public boolean hasFarmSeeds() {
      return this.getInventory().hasAnyMatching(arg0_md45adce642d62352 -> arg0_md45adce642d62352.is(ItemTags.VILLAGER_PLANTABLE_SEEDS));
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m9e6f52d0abaff8c2) {
      ProfilerFiller local2_1_m9e6f52d0abaff8c2 = Profiler.get();
      local2_1_m9e6f52d0abaff8c2.push("villagerBrain");
      this.getBrain().tick(arg0_m9e6f52d0abaff8c2, this);
      local2_1_m9e6f52d0abaff8c2.pop();
      if (this.assignProfessionWhenSpawned) {
         this.assignProfessionWhenSpawned = false;
      }

      if (!this.isTrading() && this.updateMerchantTimer > 0) {
         this.updateMerchantTimer--;
         if (this.updateMerchantTimer <= 0) {
            if (this.increaseProfessionLevelOnUpdate) {
               this.increaseMerchantCareer();
               this.increaseProfessionLevelOnUpdate = false;
            }

            this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
         }
      }

      if (this.lastTradedPlayer != null) {
         arg0_m9e6f52d0abaff8c2.onReputationEvent(ReputationEventType.TRADE, this.lastTradedPlayer, this);
         arg0_m9e6f52d0abaff8c2.broadcastEntityEvent(this, (byte)14);
         this.lastTradedPlayer = null;
      }

      if (!this.isNoAi() && this.random.nextInt(100) == 0) {
         Raid local3_6_m9e6f52d0abaff8c2 = arg0_m9e6f52d0abaff8c2.getRaidAt(this.blockPosition());
         if (local3_6_m9e6f52d0abaff8c2 != null && local3_6_m9e6f52d0abaff8c2.isActive() && !local3_6_m9e6f52d0abaff8c2.isOver()) {
            arg0_m9e6f52d0abaff8c2.broadcastEntityEvent(this, (byte)42);
         }
      }

      if (this.getVillagerData().getProfession() == VillagerProfession.NONE && this.isTrading()) {
         this.stopTrading();
      }

      super.customServerAiStep(arg0_m9e6f52d0abaff8c2);
   }

   private boolean shouldIncreaseLevel() {
      int local1_1_mb0964b8eb101d4b9 = this.getVillagerData().getLevel();
      return VillagerData.canLevelUp(local1_1_mb0964b8eb101d4b9) && this.villagerXp >= VillagerData.getMaxXpPerLevel(local1_1_mb0964b8eb101d4b9);
   }

   private void digestFood(int arg0_me87256c56f4bd5ef) {
      this.foodLevel -= arg0_me87256c56f4bd5ef;
   }

   @Override
   public void die(DamageSource arg0_m2507841ebee704af) {
      LOGGER.info("Villager {} died, message: '{}'", this, arg0_m2507841ebee704af.getLocalizedDeathMessage(this).getString());
      Entity local2_1_m2507841ebee704af = arg0_m2507841ebee704af.getEntity();
      if (local2_1_m2507841ebee704af != null) {
         this.tellWitnessesThatIWasMurdered(local2_1_m2507841ebee704af);
      }

      this.releaseAllPois();
      super.die(arg0_m2507841ebee704af);
   }

   private void resetNumberOfRestocks() {
      this.catchUpDemand();
      this.numberOfRestocksToday = 0;
   }

   @Override
   public boolean wantsToPickUp(ServerLevel arg0_mfa7aae9f2dd93ee3, ItemStack arg1_mfa7aae9f2dd93ee3) {
      Item local3_1_mfa7aae9f2dd93ee3 = arg1_mfa7aae9f2dd93ee3.getItem();
      return (
            arg1_mfa7aae9f2dd93ee3.is(ItemTags.VILLAGER_PICKS_UP)
               || this.getVillagerData().getProfession().requestedItems().contains(local3_1_mfa7aae9f2dd93ee3)
         )
         && this.getInventory().canAddItem(arg1_mfa7aae9f2dd93ee3);
   }

   public void refreshBrain(ServerLevel arg0_m4b027a10e42db53e) {
      Brain<Villager> local2_1_m4b027a10e42db53e = this.getBrain();
      local2_1_m4b027a10e42db53e.stopAll(arg0_m4b027a10e42db53e, this);
      this.brain = local2_1_m4b027a10e42db53e.copyWithoutBehaviors();
      this.registerBrainGoals(this.getBrain());
   }

   private void registerBrainGoals(Brain<Villager> arg0_m4a56f15739f0c400) {
      VillagerProfession local2_1_m4a56f15739f0c400 = this.getVillagerData().getProfession();
      if (this.isBaby()) {
         arg0_m4a56f15739f0c400.setSchedule(Schedule.VILLAGER_BABY);
         arg0_m4a56f15739f0c400.addActivity(Activity.PLAY, VillagerGoalPackages.getPlayPackage(0.5F));
      } else {
         arg0_m4a56f15739f0c400.setSchedule(Schedule.VILLAGER_DEFAULT);
         arg0_m4a56f15739f0c400.addActivityWithConditions(
            Activity.WORK,
            VillagerGoalPackages.getWorkPackage(local2_1_m4a56f15739f0c400, 0.5F),
            ImmutableSet.of(Pair.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT))
         );
      }

      arg0_m4a56f15739f0c400.addActivity(Activity.CORE, VillagerGoalPackages.getCorePackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.addActivityWithConditions(
         Activity.MEET,
         VillagerGoalPackages.getMeetPackage(local2_1_m4a56f15739f0c400, 0.5F),
         ImmutableSet.of(Pair.of(MemoryModuleType.MEETING_POINT, MemoryStatus.VALUE_PRESENT))
      );
      arg0_m4a56f15739f0c400.addActivity(Activity.REST, VillagerGoalPackages.getRestPackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.addActivity(Activity.IDLE, VillagerGoalPackages.getIdlePackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.addActivity(Activity.PANIC, VillagerGoalPackages.getPanicPackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.addActivity(Activity.PRE_RAID, VillagerGoalPackages.getPreRaidPackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.addActivity(Activity.RAID, VillagerGoalPackages.getRaidPackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.addActivity(Activity.HIDE, VillagerGoalPackages.getHidePackage(local2_1_m4a56f15739f0c400, 0.5F));
      arg0_m4a56f15739f0c400.setCoreActivities(ImmutableSet.of(Activity.CORE));
      arg0_m4a56f15739f0c400.setDefaultActivity(Activity.IDLE);
      arg0_m4a56f15739f0c400.setActiveActivityIfPossible(Activity.IDLE);
      arg0_m4a56f15739f0c400.updateActivityFromSchedule(this.level().getDayTime(), this.level().getGameTime());
   }

   @Override
   public void startSleeping(BlockPos arg0_m81a65fdd198382dc) {
      super.startSleeping(arg0_m81a65fdd198382dc);
      this.brain.setMemory(MemoryModuleType.LAST_SLEPT, this.level().getGameTime());
      this.brain.eraseMemory(MemoryModuleType.WALK_TARGET);
      this.brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.VILLAGER_DEATH;
   }

   @Override
   public void setLastHurtByMob(@Nullable LivingEntity arg0_mcda8858852b34dea) {
      if (arg0_mcda8858852b34dea != null && this.level() instanceof ServerLevel) {
         ((ServerLevel)this.level()).onReputationEvent(ReputationEventType.VILLAGER_HURT, arg0_mcda8858852b34dea, this);
         if (this.isAlive() && arg0_mcda8858852b34dea instanceof Player) {
            this.level().broadcastEntityEvent(this, (byte)13);
         }
      }

      super.setLastHurtByMob(arg0_mcda8858852b34dea);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.5);
   }

   @Override
   protected void ageBoundaryReached() {
      super.ageBoundaryReached();
      if (this.level() instanceof ServerLevel) {
         this.refreshBrain((ServerLevel)this.level());
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mffcb1c4438826c0a) {
      super.addAdditionalSaveData(arg0_mffcb1c4438826c0a);
      VillagerData.CODEC
         .encodeStart(NbtOps.INSTANCE, this.getVillagerData())
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m8214cf782c0965e4 -> arg0_mffcb1c4438826c0a.put("VillagerData", arg1_m8214cf782c0965e4));
      arg0_mffcb1c4438826c0a.putByte("FoodLevel", (byte)this.foodLevel);
      arg0_mffcb1c4438826c0a.put("Gossips", this.gossips.store(NbtOps.INSTANCE));
      arg0_mffcb1c4438826c0a.putInt("Xp", this.villagerXp);
      arg0_mffcb1c4438826c0a.putLong("LastRestock", this.lastRestockGameTime);
      arg0_mffcb1c4438826c0a.putLong("LastGossipDecay", this.lastGossipDecayTime);
      arg0_mffcb1c4438826c0a.putInt("RestocksToday", this.numberOfRestocksToday);
      if (this.assignProfessionWhenSpawned) {
         arg0_mffcb1c4438826c0a.putBoolean("AssignProfessionWhenSpawned", true);
      }
   }

   private boolean hungry() {
      return this.foodLevel < 12;
   }

   public void releasePoi(MemoryModuleType<GlobalPos> arg0_m41a3bb8c25e84565) {
      if (this.level() instanceof ServerLevel) {
         MinecraftServer local2_1_m41a3bb8c25e84565 = ((ServerLevel)this.level()).getServer();
         this.brain.getMemory(arg0_m41a3bb8c25e84565).ifPresent(arg2_m9e8a69b7e3ddaad8 -> {
            ServerLevel local4_1_m9e8a69b7e3ddaad8 = local2_1_m41a3bb8c25e84565.getLevel(arg2_m9e8a69b7e3ddaad8.dimension());
            if (local4_1_m9e8a69b7e3ddaad8 != null) {
               PoiManager local5_2_m9e8a69b7e3ddaad8 = local4_1_m9e8a69b7e3ddaad8.getPoiManager();
               Optional<Holder<PoiType>> local6_3_m9e8a69b7e3ddaad8 = local5_2_m9e8a69b7e3ddaad8.getType(arg2_m9e8a69b7e3ddaad8.pos());
               BiPredicate<Villager, Holder<PoiType>> local7_4_m9e8a69b7e3ddaad8 = POI_MEMORIES.get(arg0_m41a3bb8c25e84565);
               if (local6_3_m9e8a69b7e3ddaad8.isPresent() && local7_4_m9e8a69b7e3ddaad8.test(this, local6_3_m9e8a69b7e3ddaad8.get())) {
                  local5_2_m9e8a69b7e3ddaad8.release(arg2_m9e8a69b7e3ddaad8.pos());
                  DebugPackets.sendPoiTicketCountPacket(local4_1_m9e8a69b7e3ddaad8, arg2_m9e8a69b7e3ddaad8.pos());
               }
            }
         });
      }
   }

   @Override
   public Brain<Villager> getBrain() {
      return (Brain<Villager>)super.getBrain();
   }

   @Override
   public void handleEntityEvent(byte arg0_mf555d286c42a9380) {
      if (arg0_mf555d286c42a9380 == 12) {
         this.addParticlesAroundSelf(ParticleTypes.HEART);
      } else if (arg0_mf555d286c42a9380 == 13) {
         this.addParticlesAroundSelf(ParticleTypes.ANGRY_VILLAGER);
      } else if (arg0_mf555d286c42a9380 == 14) {
         this.addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
      } else if (arg0_mf555d286c42a9380 == 42) {
         this.addParticlesAroundSelf(ParticleTypes.SPLASH);
      } else {
         super.handleEntityEvent(arg0_mf555d286c42a9380);
      }
   }

   public void setOffers(MerchantOffers arg0_m5f25bf12ecf7b2e7) {
      this.offers = arg0_m5f25bf12ecf7b2e7;
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m4fd3895bca08eb4f, InteractionHand arg1_m4fd3895bca08eb4f) {
      ItemStack local3_1_m4fd3895bca08eb4f = arg0_m4fd3895bca08eb4f.getItemInHand(arg1_m4fd3895bca08eb4f);
      if (local3_1_m4fd3895bca08eb4f.is(Items.VILLAGER_SPAWN_EGG) || !this.isAlive() || this.isTrading() || this.isSleeping()) {
         return super.mobInteract(arg0_m4fd3895bca08eb4f, arg1_m4fd3895bca08eb4f);
      }

      if (this.isBaby()) {
         this.setUnhappy();
         return InteractionResult.SUCCESS;
      }

      if (!this.level().isClientSide) {
         boolean local4_5_m4fd3895bca08eb4f = this.getOffers().isEmpty();
         if (arg1_m4fd3895bca08eb4f == InteractionHand.MAIN_HAND) {
            if (local4_5_m4fd3895bca08eb4f) {
               this.setUnhappy();
            }

            arg0_m4fd3895bca08eb4f.awardStat(Stats.TALKED_TO_VILLAGER);
         }

         if (local4_5_m4fd3895bca08eb4f) {
            return InteractionResult.CONSUME;
         }

         this.startTrading(arg0_m4fd3895bca08eb4f);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   public boolean canBreed() {
      return this.foodLevel + this.countFoodPointsInInventory() >= 12 && !this.isSleeping() && this.getAge() == 0;
   }

   private boolean allowedToRestock() {
      return this.numberOfRestocksToday == 0 || this.numberOfRestocksToday < 2 && this.level().getGameTime() > this.lastRestockGameTime + 2400L;
   }

   @Override
   protected void updateTrades() {
      VillagerData local1_1_m849be9a0b4c95e14 = this.getVillagerData();
      Int2ObjectMap<VillagerTrades.ItemListing[]> local2_5_m849be9a0b4c95e14;
      if (this.level().enabledFeatures().contains(FeatureFlags.TRADE_REBALANCE)) {
         Int2ObjectMap<VillagerTrades.ItemListing[]> local3_2_m849be9a0b4c95e14 = VillagerTrades.EXPERIMENTAL_TRADES
            .get(local1_1_m849be9a0b4c95e14.getProfession());
         local2_5_m849be9a0b4c95e14 = local3_2_m849be9a0b4c95e14 != null
            ? local3_2_m849be9a0b4c95e14
            : VillagerTrades.TRADES.get(local1_1_m849be9a0b4c95e14.getProfession());
      } else {
         local2_5_m849be9a0b4c95e14 = VillagerTrades.TRADES.get(local1_1_m849be9a0b4c95e14.getProfession());
      }

      if (local2_5_m849be9a0b4c95e14 != null && !local2_5_m849be9a0b4c95e14.isEmpty()) {
         VillagerTrades.ItemListing[] local3_8_m849be9a0b4c95e14 = local2_5_m849be9a0b4c95e14.get(local1_1_m849be9a0b4c95e14.getLevel());
         if (local3_8_m849be9a0b4c95e14 != null) {
            MerchantOffers local4_9_m849be9a0b4c95e14 = this.getOffers();
            this.addOffersFromItemListings(local4_9_m849be9a0b4c95e14, local3_8_m849be9a0b4c95e14, 2);
         }
      }
   }

   public void setGossips(Tag arg0_mc97284aedf1526ce) {
      this.gossips.update(new Dynamic<>(NbtOps.INSTANCE, arg0_mc97284aedf1526ce));
   }

   public void playWorkSound() {
      this.makeSound(this.getVillagerData().getProfession().workSound());
   }
}

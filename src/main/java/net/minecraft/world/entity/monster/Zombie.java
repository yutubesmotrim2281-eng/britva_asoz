package net.minecraft.world.entity.monster;

import com.google.common.annotations.VisibleForTesting;
import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class Zombie extends Monster {
   private static final ResourceLocation SPEED_MODIFIER_BABY_ID = ResourceLocation.withDefaultNamespace("baby");
   private static final AttributeModifier SPEED_MODIFIER_BABY = new AttributeModifier(
      SPEED_MODIFIER_BABY_ID, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
   );
   private static final ResourceLocation REINFORCEMENT_CALLER_CHARGE_ID = ResourceLocation.withDefaultNamespace("reinforcement_caller_charge");
   private static final AttributeModifier ZOMBIE_REINFORCEMENT_CALLEE_CHARGE = new AttributeModifier(
      ResourceLocation.withDefaultNamespace("reinforcement_callee_charge"), -0.05F, AttributeModifier.Operation.ADD_VALUE
   );
   private static final ResourceLocation LEADER_ZOMBIE_BONUS_ID = ResourceLocation.withDefaultNamespace("leader_zombie_bonus");
   private static final ResourceLocation ZOMBIE_RANDOM_SPAWN_BONUS_ID = ResourceLocation.withDefaultNamespace("zombie_random_spawn_bonus");
   private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> DATA_SPECIAL_TYPE_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> DATA_DROWNED_CONVERSION_ID = SynchedEntityData.defineId(Zombie.class, EntityDataSerializers.BOOLEAN);
   public static final float ZOMBIE_LEADER_CHANCE = 0.05F;
   public static final int REINFORCEMENT_ATTEMPTS = 50;
   public static final int REINFORCEMENT_RANGE_MAX = 40;
   public static final int REINFORCEMENT_RANGE_MIN = 7;
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.ZOMBIE.getDimensions().scale(0.5F).withEyeHeight(0.93F);
   private static final float BREAK_DOOR_CHANCE = 0.1F;
   private static final Predicate<Difficulty> DOOR_BREAKING_PREDICATE = arg0_m323e0f476122f27c -> arg0_m323e0f476122f27c == Difficulty.HARD;
   private final BreakDoorGoal breakDoorGoal = new BreakDoorGoal(this, DOOR_BREAKING_PREDICATE);
   private boolean canBreakDoors;
   private int inWaterTime;
   private int conversionTime;

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_mcdd4361ca41378c3, DamageSource arg1_mcdd4361ca41378c3, boolean arg2_mcdd4361ca41378c3) {
      super.dropCustomDeathLoot(arg0_mcdd4361ca41378c3, arg1_mcdd4361ca41378c3, arg2_mcdd4361ca41378c3);
      if (arg1_mcdd4361ca41378c3.getEntity() instanceof Creeper local4_1_mcdd4361ca41378c3 && local4_1_mcdd4361ca41378c3.canDropMobsSkull()) {
         ItemStack local5_2_mcdd4361ca41378c3 = this.getSkull();
         if (!local5_2_mcdd4361ca41378c3.isEmpty()) {
            local4_1_mcdd4361ca41378c3.increaseDroppedSkulls();
            this.spawnAtLocation(arg0_mcdd4361ca41378c3, local5_2_mcdd4361ca41378c3);
         }
      }
   }

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_md3be3146e93b7893, DifficultyInstance arg1_md3be3146e93b7893) {
      super.populateDefaultEquipmentSlots(arg0_md3be3146e93b7893, arg1_md3be3146e93b7893);
      if (arg0_md3be3146e93b7893.nextFloat() < (this.level().getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) {
         int local3_3_md3be3146e93b7893 = arg0_md3be3146e93b7893.nextInt(3);
         if (local3_3_md3be3146e93b7893 == 0) {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
         } else {
            this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
         }
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mff92aa89646c8245) {
      if (DATA_BABY_ID.equals(arg0_mff92aa89646c8245)) {
         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(arg0_mff92aa89646c8245);
   }

   public Zombie(EntityType<? extends Zombie> arg0_m335ce68094287559, Level arg1_m335ce68094287559) {
      super(arg0_m335ce68094287559, arg1_m335ce68094287559);
   }

   public void setCanBreakDoors(boolean arg0_ma38d86127b2ee9b5) {
      if (GoalUtils.hasGroundPathNavigation(this)) {
         if (this.canBreakDoors != arg0_ma38d86127b2ee9b5) {
            this.canBreakDoors = arg0_ma38d86127b2ee9b5;
            ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(arg0_ma38d86127b2ee9b5);
            if (arg0_ma38d86127b2ee9b5) {
               this.goalSelector.addGoal(1, this.breakDoorGoal);
            } else {
               this.goalSelector.removeGoal(this.breakDoorGoal);
            }
         }
      } else if (this.canBreakDoors) {
         this.goalSelector.removeGoal(this.breakDoorGoal);
         this.canBreakDoors = false;
      }
   }

   @Override
   protected void playStepSound(BlockPos arg0_mb200ea717f7e580a, BlockState arg1_mb200ea717f7e580a) {
      this.playSound(this.getStepSound(), 0.15F, 1.0F);
   }

   @Override
   protected int getBaseExperienceReward(ServerLevel arg0_me0c42b6d9fec77b4) {
      if (this.isBaby()) {
         this.xpReward = (int)(this.xpReward * 2.5);
      }

      return super.getBaseExperienceReward(arg0_me0c42b6d9fec77b4);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ZOMBIE_DEATH;
   }

   @Override
   public boolean killedEntity(ServerLevel arg0_m3ac33804eed96b4e, LivingEntity arg1_m3ac33804eed96b4e) {
      boolean local3_1_m3ac33804eed96b4e = super.killedEntity(arg0_m3ac33804eed96b4e, arg1_m3ac33804eed96b4e);
      if ((arg0_m3ac33804eed96b4e.getDifficulty() == Difficulty.NORMAL || arg0_m3ac33804eed96b4e.getDifficulty() == Difficulty.HARD)
         && arg1_m3ac33804eed96b4e instanceof Villager local4_3_m3ac33804eed96b4e) {
         if (arg0_m3ac33804eed96b4e.getDifficulty() != Difficulty.HARD && this.random.nextBoolean()) {
            return local3_1_m3ac33804eed96b4e;
         }

         if (this.convertVillagerToZombieVillager(arg0_m3ac33804eed96b4e, local4_3_m3ac33804eed96b4e)) {
            local3_1_m3ac33804eed96b4e = false;
         }
      }

      return local3_1_m3ac33804eed96b4e;
   }

   public boolean canBreakDoors() {
      return this.canBreakDoors;
   }

   @VisibleForTesting
   public boolean convertVillagerToZombieVillager(ServerLevel arg0_m0c8bad8ac9e2b077, Villager arg1_m0c8bad8ac9e2b077) {
      ZombieVillager local3_1_m0c8bad8ac9e2b077 = arg1_m0c8bad8ac9e2b077.convertTo(
         EntityType.ZOMBIE_VILLAGER,
         ConversionParams.single(arg1_m0c8bad8ac9e2b077, true, true),
         arg2_me45edc15331c34c5 -> {
            arg2_me45edc15331c34c5.finalizeSpawn(
               arg0_m0c8bad8ac9e2b077,
               arg0_m0c8bad8ac9e2b077.getCurrentDifficultyAt(arg2_me45edc15331c34c5.blockPosition()),
               EntitySpawnReason.CONVERSION,
               new Zombie.ZombieGroupData(false, true)
            );
            arg2_me45edc15331c34c5.setVillagerData(arg1_m0c8bad8ac9e2b077.getVillagerData());
            arg2_me45edc15331c34c5.setGossips(arg1_m0c8bad8ac9e2b077.getGossips().store(NbtOps.INSTANCE));
            arg2_me45edc15331c34c5.setTradeOffers(arg1_m0c8bad8ac9e2b077.getOffers().copy());
            arg2_me45edc15331c34c5.setVillagerXp(arg1_m0c8bad8ac9e2b077.getVillagerXp());
            if (!this.isSilent()) {
               arg0_m0c8bad8ac9e2b077.levelEvent(null, 1026, this.blockPosition(), 0);
            }
         }
      );
      return local3_1_m0c8bad8ac9e2b077 != null;
   }

   @Override
   public EntityType<? extends Zombie> getType() {
      return (EntityType<? extends Zombie>)super.getType();
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mfc9bec56d599ebdf, DamageSource arg1_mfc9bec56d599ebdf, float arg2_mfc9bec56d599ebdf) {
      if (!super.hurtServer(arg0_mfc9bec56d599ebdf, arg1_mfc9bec56d599ebdf, arg2_mfc9bec56d599ebdf)) {
         return false;
      }

      LivingEntity local4_2_mfc9bec56d599ebdf = this.getTarget();
      if (local4_2_mfc9bec56d599ebdf == null && arg1_mfc9bec56d599ebdf.getEntity() instanceof LivingEntity) {
         local4_2_mfc9bec56d599ebdf = (LivingEntity)arg1_mfc9bec56d599ebdf.getEntity();
      }

      if (local4_2_mfc9bec56d599ebdf != null
         && arg0_mfc9bec56d599ebdf.getDifficulty() == Difficulty.HARD
         && this.random.nextFloat() < this.getAttributeValue(Attributes.SPAWN_REINFORCEMENTS_CHANCE)
         && arg0_mfc9bec56d599ebdf.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
         int local5_4_mfc9bec56d599ebdf = Mth.floor(this.getX());
         int local6_5_mfc9bec56d599ebdf = Mth.floor(this.getY());
         int local7_6_mfc9bec56d599ebdf = Mth.floor(this.getZ());
         EntityType<? extends Zombie> local8_7_mfc9bec56d599ebdf = this.getType();
         Zombie local9_8_mfc9bec56d599ebdf = local8_7_mfc9bec56d599ebdf.create(arg0_mfc9bec56d599ebdf, EntitySpawnReason.REINFORCEMENT);
         if (local9_8_mfc9bec56d599ebdf == null) {
            return true;
         }

         for (int local10_10_mfc9bec56d599ebdf = 0; local10_10_mfc9bec56d599ebdf < 50; local10_10_mfc9bec56d599ebdf++) {
            int local11_11_mfc9bec56d599ebdf = local5_4_mfc9bec56d599ebdf + Mth.nextInt(this.random, 7, 40) * Mth.nextInt(this.random, -1, 1);
            int local12_12_mfc9bec56d599ebdf = local6_5_mfc9bec56d599ebdf + Mth.nextInt(this.random, 7, 40) * Mth.nextInt(this.random, -1, 1);
            int local13_13_mfc9bec56d599ebdf = local7_6_mfc9bec56d599ebdf + Mth.nextInt(this.random, 7, 40) * Mth.nextInt(this.random, -1, 1);
            BlockPos local14_14_mfc9bec56d599ebdf = new BlockPos(local11_11_mfc9bec56d599ebdf, local12_12_mfc9bec56d599ebdf, local13_13_mfc9bec56d599ebdf);
            if (SpawnPlacements.isSpawnPositionOk(local8_7_mfc9bec56d599ebdf, arg0_mfc9bec56d599ebdf, local14_14_mfc9bec56d599ebdf)
               && SpawnPlacements.checkSpawnRules(
                  local8_7_mfc9bec56d599ebdf,
                  arg0_mfc9bec56d599ebdf,
                  EntitySpawnReason.REINFORCEMENT,
                  local14_14_mfc9bec56d599ebdf,
                  arg0_mfc9bec56d599ebdf.random
               )) {
               local9_8_mfc9bec56d599ebdf.setPos(local11_11_mfc9bec56d599ebdf, local12_12_mfc9bec56d599ebdf, local13_13_mfc9bec56d599ebdf);
               if (!arg0_mfc9bec56d599ebdf.hasNearbyAlivePlayer(local11_11_mfc9bec56d599ebdf, local12_12_mfc9bec56d599ebdf, local13_13_mfc9bec56d599ebdf, 7.0)
                  && arg0_mfc9bec56d599ebdf.isUnobstructed(local9_8_mfc9bec56d599ebdf)
                  && arg0_mfc9bec56d599ebdf.noCollision(local9_8_mfc9bec56d599ebdf)
                  && (local9_8_mfc9bec56d599ebdf.canSpawnInLiquids() || !arg0_mfc9bec56d599ebdf.containsAnyLiquid(local9_8_mfc9bec56d599ebdf.getBoundingBox()))
                  )
                {
                  local9_8_mfc9bec56d599ebdf.setTarget(local4_2_mfc9bec56d599ebdf);
                  local9_8_mfc9bec56d599ebdf.finalizeSpawn(
                     arg0_mfc9bec56d599ebdf,
                     arg0_mfc9bec56d599ebdf.getCurrentDifficultyAt(local9_8_mfc9bec56d599ebdf.blockPosition()),
                     EntitySpawnReason.REINFORCEMENT,
                     null
                  );
                  arg0_mfc9bec56d599ebdf.addFreshEntityWithPassengers(local9_8_mfc9bec56d599ebdf);
                  AttributeInstance local15_16_mfc9bec56d599ebdf = this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
                  AttributeModifier local16_17_mfc9bec56d599ebdf = local15_16_mfc9bec56d599ebdf.getModifier(REINFORCEMENT_CALLER_CHARGE_ID);
                  double local17_20_mfc9bec56d599ebdf = local16_17_mfc9bec56d599ebdf != null ? local16_17_mfc9bec56d599ebdf.amount() : 0.0;
                  local15_16_mfc9bec56d599ebdf.removeModifier(REINFORCEMENT_CALLER_CHARGE_ID);
                  local15_16_mfc9bec56d599ebdf.addPermanentModifier(
                     new AttributeModifier(REINFORCEMENT_CALLER_CHARGE_ID, local17_20_mfc9bec56d599ebdf - 0.05, AttributeModifier.Operation.ADD_VALUE)
                  );
                  local9_8_mfc9bec56d599ebdf.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).addPermanentModifier(ZOMBIE_REINFORCEMENT_CALLEE_CHARGE);
                  break;
               }
            }
         }
      }

      return true;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(4, new Zombie.ZombieAttackTurtleEggGoal(this, 1.0, 3));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.addBehaviourGoals();
   }

   @Override
   public boolean wantsToPickUp(ServerLevel arg0_m5a7a114797d7cd1e, ItemStack arg1_m5a7a114797d7cd1e) {
      return arg1_m5a7a114797d7cd1e.is(Items.GLOW_INK_SAC) ? false : super.wantsToPickUp(arg0_m5a7a114797d7cd1e, arg1_m5a7a114797d7cd1e);
   }

   protected ItemStack getSkull() {
      return new ItemStack(Items.ZOMBIE_HEAD);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m830f0788801e591c) {
      super.defineSynchedData(arg0_m830f0788801e591c);
      arg0_m830f0788801e591c.define(DATA_BABY_ID, false);
      arg0_m830f0788801e591c.define(DATA_SPECIAL_TYPE_ID, 0);
      arg0_m830f0788801e591c.define(DATA_DROWNED_CONVERSION_ID, false);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.ZOMBIE_AMBIENT;
   }

   protected void convertToZombieType(EntityType<? extends Zombie> arg0_m0497694f55a47de3) {
      this.convertTo(
         arg0_m0497694f55a47de3,
         ConversionParams.single(this, true, true),
         arg0_m10b016b7b89c38e4 -> arg0_m10b016b7b89c38e4.handleAttributes(
            arg0_m10b016b7b89c38e4.level().getCurrentDifficultyAt(arg0_m10b016b7b89c38e4.blockPosition()).getSpecialMultiplier()
         )
      );
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.FOLLOW_RANGE, 35.0)
         .add(Attributes.MOVEMENT_SPEED, 0.23F)
         .add(Attributes.ATTACK_DAMAGE, 3.0)
         .add(Attributes.ARMOR, 2.0)
         .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m90f61c79f2642444,
      DifficultyInstance arg1_m90f61c79f2642444,
      EntitySpawnReason arg2_m90f61c79f2642444,
      @Nullable SpawnGroupData arg3_m90f61c79f2642444
   ) {
      RandomSource local5_1_m90f61c79f2642444 = arg0_m90f61c79f2642444.getRandom();
      arg3_m90f61c79f2642444 = super.finalizeSpawn(arg0_m90f61c79f2642444, arg1_m90f61c79f2642444, arg2_m90f61c79f2642444, arg3_m90f61c79f2642444);
      float local6_2_m90f61c79f2642444 = arg1_m90f61c79f2642444.getSpecialMultiplier();
      if (arg2_m90f61c79f2642444 != EntitySpawnReason.CONVERSION) {
         this.setCanPickUpLoot(local5_1_m90f61c79f2642444.nextFloat() < 0.55F * local6_2_m90f61c79f2642444);
      }

      if (arg3_m90f61c79f2642444 == null) {
         arg3_m90f61c79f2642444 = new Zombie.ZombieGroupData(getSpawnAsBabyOdds(local5_1_m90f61c79f2642444), true);
      }

      if (arg3_m90f61c79f2642444 instanceof Zombie.ZombieGroupData local7_7_m90f61c79f2642444) {
         if (local7_7_m90f61c79f2642444.isBaby) {
            this.setBaby(true);
            if (local7_7_m90f61c79f2642444.canSpawnJockey) {
               if (local5_1_m90f61c79f2642444.nextFloat() < 0.05) {
                  List<Chicken> local8_8_m90f61c79f2642444 = arg0_m90f61c79f2642444.getEntitiesOfClass(
                     Chicken.class, this.getBoundingBox().inflate(5.0, 3.0, 5.0), EntitySelector.ENTITY_NOT_BEING_RIDDEN
                  );
                  if (!local8_8_m90f61c79f2642444.isEmpty()) {
                     Chicken local9_9_m90f61c79f2642444 = local8_8_m90f61c79f2642444.get(0);
                     local9_9_m90f61c79f2642444.setChickenJockey(true);
                     this.startRiding(local9_9_m90f61c79f2642444);
                  }
               } else if (local5_1_m90f61c79f2642444.nextFloat() < 0.05) {
                  Chicken local8_12_m90f61c79f2642444 = EntityType.CHICKEN.create(this.level(), EntitySpawnReason.JOCKEY);
                  if (local8_12_m90f61c79f2642444 != null) {
                     local8_12_m90f61c79f2642444.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
                     local8_12_m90f61c79f2642444.finalizeSpawn(arg0_m90f61c79f2642444, arg1_m90f61c79f2642444, EntitySpawnReason.JOCKEY, null);
                     local8_12_m90f61c79f2642444.setChickenJockey(true);
                     this.startRiding(local8_12_m90f61c79f2642444);
                     arg0_m90f61c79f2642444.addFreshEntity(local8_12_m90f61c79f2642444);
                  }
               }
            }
         }

         this.setCanBreakDoors(local5_1_m90f61c79f2642444.nextFloat() < local6_2_m90f61c79f2642444 * 0.1F);
         if (arg2_m90f61c79f2642444 != EntitySpawnReason.CONVERSION) {
            this.populateDefaultEquipmentSlots(local5_1_m90f61c79f2642444, arg1_m90f61c79f2642444);
            this.populateDefaultEquipmentEnchantments(arg0_m90f61c79f2642444, local5_1_m90f61c79f2642444, arg1_m90f61c79f2642444);
         }
      }

      if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
         LocalDate local7_17_m90f61c79f2642444 = LocalDate.now();
         int local8_18_m90f61c79f2642444 = local7_17_m90f61c79f2642444.get(ChronoField.DAY_OF_MONTH);
         int local9_19_m90f61c79f2642444 = local7_17_m90f61c79f2642444.get(ChronoField.MONTH_OF_YEAR);
         if (local9_19_m90f61c79f2642444 == 10 && local8_18_m90f61c79f2642444 == 31 && local5_1_m90f61c79f2642444.nextFloat() < 0.25F) {
            this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(local5_1_m90f61c79f2642444.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
            this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.0F;
         }
      }

      this.handleAttributes(local6_2_m90f61c79f2642444);
      return arg3_m90f61c79f2642444;
   }

   @Override
   public void tick() {
      if (!this.level().isClientSide && this.isAlive() && !this.isNoAi()) {
         if (this.isUnderWaterConverting()) {
            this.conversionTime--;
            if (this.conversionTime < 0) {
               this.doUnderWaterConversion();
            }
         } else if (this.convertsInWater()) {
            if (this.isEyeInFluid(FluidTags.WATER)) {
               this.inWaterTime++;
               if (this.inWaterTime >= 600) {
                  this.startUnderWaterConversion(300);
               }
            } else {
               this.inWaterTime = -1;
            }
         }
      }

      super.tick();
   }

   public static boolean getSpawnAsBabyOdds(RandomSource arg0_m337d4ae531d47fa4) {
      return arg0_m337d4ae531d47fa4.nextFloat() < 0.05F;
   }

   @VisibleForTesting
   public void setInWaterTime(int arg0_m4204aa9a37077c91) {
      this.inWaterTime = arg0_m4204aa9a37077c91;
   }

   @Override
   public void aiStep() {
      if (this.isAlive()) {
         boolean local1_3_m637aefc7e3c9b5a6 = this.isSunSensitive() && this.isSunBurnTick();
         if (local1_3_m637aefc7e3c9b5a6) {
            ItemStack local2_4_m637aefc7e3c9b5a6 = this.getItemBySlot(EquipmentSlot.HEAD);
            if (!local2_4_m637aefc7e3c9b5a6.isEmpty()) {
               if (local2_4_m637aefc7e3c9b5a6.isDamageableItem()) {
                  Item local3_5_m637aefc7e3c9b5a6 = local2_4_m637aefc7e3c9b5a6.getItem();
                  local2_4_m637aefc7e3c9b5a6.setDamageValue(local2_4_m637aefc7e3c9b5a6.getDamageValue() + this.random.nextInt(2));
                  if (local2_4_m637aefc7e3c9b5a6.getDamageValue() >= local2_4_m637aefc7e3c9b5a6.getMaxDamage()) {
                     this.onEquippedItemBroken(local3_5_m637aefc7e3c9b5a6, EquipmentSlot.HEAD);
                     this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                  }
               }

               local1_3_m637aefc7e3c9b5a6 = false;
            }

            if (local1_3_m637aefc7e3c9b5a6) {
               this.igniteForSeconds(8.0F);
            }
         }
      }

      super.aiStep();
   }

   protected boolean canSpawnInLiquids() {
      return false;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m0e2fcdbcd1287c86) {
      super.readAdditionalSaveData(arg0_m0e2fcdbcd1287c86);
      this.setBaby(arg0_m0e2fcdbcd1287c86.getBoolean("IsBaby"));
      this.setCanBreakDoors(arg0_m0e2fcdbcd1287c86.getBoolean("CanBreakDoors"));
      this.inWaterTime = arg0_m0e2fcdbcd1287c86.getInt("InWaterTime");
      if (arg0_m0e2fcdbcd1287c86.contains("DrownedConversionTime", 99) && arg0_m0e2fcdbcd1287c86.getInt("DrownedConversionTime") > -1) {
         this.startUnderWaterConversion(arg0_m0e2fcdbcd1287c86.getInt("DrownedConversionTime"));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m4aa5f82d765ca906) {
      super.addAdditionalSaveData(arg0_m4aa5f82d765ca906);
      arg0_m4aa5f82d765ca906.putBoolean("IsBaby", this.isBaby());
      arg0_m4aa5f82d765ca906.putBoolean("CanBreakDoors", this.canBreakDoors());
      arg0_m4aa5f82d765ca906.putInt("InWaterTime", this.isInWater() ? this.inWaterTime : -1);
      arg0_m4aa5f82d765ca906.putInt("DrownedConversionTime", this.isUnderWaterConverting() ? this.conversionTime : -1);
   }

   public Zombie(Level arg0_m4830938d20f8d148) {
      this(EntityType.ZOMBIE, arg0_m4830938d20f8d148);
   }

   @Override
   public void setBaby(boolean arg0_m42fef625b6169fd2) {
      this.getEntityData().set(DATA_BABY_ID, arg0_m42fef625b6169fd2);
      if (this.level() != null && !this.level().isClientSide) {
         AttributeInstance local2_1_m42fef625b6169fd2 = this.getAttribute(Attributes.MOVEMENT_SPEED);
         local2_1_m42fef625b6169fd2.removeModifier(SPEED_MODIFIER_BABY_ID);
         if (arg0_m42fef625b6169fd2) {
            local2_1_m42fef625b6169fd2.addTransientModifier(SPEED_MODIFIER_BABY);
         }
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m3c76d9813580746c) {
      return SoundEvents.ZOMBIE_HURT;
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m84aa1f4f858eed7d, Entity arg1_m84aa1f4f858eed7d) {
      boolean local3_1_m84aa1f4f858eed7d = super.doHurtTarget(arg0_m84aa1f4f858eed7d, arg1_m84aa1f4f858eed7d);
      if (local3_1_m84aa1f4f858eed7d) {
         float local4_2_m84aa1f4f858eed7d = this.level().getCurrentDifficultyAt(this.blockPosition()).getEffectiveDifficulty();
         if (this.getMainHandItem().isEmpty() && this.isOnFire() && this.random.nextFloat() < local4_2_m84aa1f4f858eed7d * 0.3F) {
            arg1_m84aa1f4f858eed7d.igniteForSeconds(2 * (int)local4_2_m84aa1f4f858eed7d);
         }
      }

      return local3_1_m84aa1f4f858eed7d;
   }

   @Override
   public boolean isBaby() {
      return this.getEntityData().get(DATA_BABY_ID);
   }

   public boolean isUnderWaterConverting() {
      return this.getEntityData().get(DATA_DROWNED_CONVERSION_ID);
   }

   protected void handleAttributes(float arg0_mb1bdbe558bc06b7d) {
      this.randomizeReinforcementsChance();
      this.getAttribute(Attributes.KNOCKBACK_RESISTANCE)
         .addOrReplacePermanentModifier(new AttributeModifier(RANDOM_SPAWN_BONUS_ID, this.random.nextDouble() * 0.05F, AttributeModifier.Operation.ADD_VALUE));
      double local2_1_mb1bdbe558bc06b7d = this.random.nextDouble() * 1.5 * arg0_mb1bdbe558bc06b7d;
      if (local2_1_mb1bdbe558bc06b7d > 1.0) {
         this.getAttribute(Attributes.FOLLOW_RANGE)
            .addOrReplacePermanentModifier(
               new AttributeModifier(ZOMBIE_RANDOM_SPAWN_BONUS_ID, local2_1_mb1bdbe558bc06b7d, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            );
      }

      if (this.random.nextFloat() < arg0_mb1bdbe558bc06b7d * 0.05F) {
         this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE)
            .addOrReplacePermanentModifier(
               new AttributeModifier(LEADER_ZOMBIE_BONUS_ID, this.random.nextDouble() * 0.25 + 0.5, AttributeModifier.Operation.ADD_VALUE)
            );
         this.getAttribute(Attributes.MAX_HEALTH)
            .addOrReplacePermanentModifier(
               new AttributeModifier(LEADER_ZOMBIE_BONUS_ID, this.random.nextDouble() * 3.0 + 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            );
         this.setCanBreakDoors(true);
      }
   }

   private void startUnderWaterConversion(int arg0_mf3a70084e2a692ba) {
      this.conversionTime = arg0_mf3a70084e2a692ba;
      this.getEntityData().set(DATA_DROWNED_CONVERSION_ID, true);
   }

   protected void addBehaviourGoals() {
      this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(6, new MoveThroughVillageGoal(this, 1.0, true, 4, this::canBreakDoors));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(ZombifiedPiglin.class));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Turtle.class, 10, true, false, Turtle.BABY_ON_LAND_SELECTOR));
   }

   @VisibleForTesting
   public void setConversionTime(int arg0_m15393b4dc15f5634) {
      this.conversionTime = arg0_m15393b4dc15f5634;
   }

   protected boolean convertsInWater() {
      return true;
   }

   protected boolean isSunSensitive() {
      return true;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m930afc01a42f8ccd) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_m930afc01a42f8ccd);
   }

   protected SoundEvent getStepSound() {
      return SoundEvents.ZOMBIE_STEP;
   }

   @Override
   public boolean canHoldItem(ItemStack arg0_m660fdffec43413d1) {
      return arg0_m660fdffec43413d1.is(Items.EGG) && this.isBaby() && this.isPassenger() ? false : super.canHoldItem(arg0_m660fdffec43413d1);
   }

   protected void randomizeReinforcementsChance() {
      this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(this.random.nextDouble() * 0.1F);
   }

   protected void doUnderWaterConversion() {
      this.convertToZombieType(EntityType.DROWNED);
      if (!this.isSilent()) {
         this.level().levelEvent(null, 1040, this.blockPosition(), 0);
      }
   }

   class ZombieAttackTurtleEggGoal extends RemoveBlockGoal {
      @Override
      public double acceptedDistance() {
         return 1.14;
      }

      @Override
      public void playBreakSound(Level arg0_mddff0358cf2b60e1, BlockPos arg1_mddff0358cf2b60e1) {
         arg0_mddff0358cf2b60e1.playSound(
            (Player)null,
            arg1_mddff0358cf2b60e1,
            SoundEvents.TURTLE_EGG_BREAK,
            SoundSource.BLOCKS,
            0.7F,
            0.9F + arg0_mddff0358cf2b60e1.random.nextFloat() * 0.2F
         );
      }

      ZombieAttackTurtleEggGoal(PathfinderMob arg1_mf03a19e1daf01c44, double arg2_mf03a19e1daf01c44, int arg3_mf03a19e1daf01c44) {
         super(Blocks.TURTLE_EGG, arg1_mf03a19e1daf01c44, arg2_mf03a19e1daf01c44, arg3_mf03a19e1daf01c44);
      }

      @Override
      public void playDestroyProgressSound(LevelAccessor arg0_m15b787ad0bd53a35, BlockPos arg1_m15b787ad0bd53a35) {
         arg0_m15b787ad0bd53a35.playSound(
            null, arg1_m15b787ad0bd53a35, SoundEvents.ZOMBIE_DESTROY_EGG, SoundSource.HOSTILE, 0.5F, 0.9F + Zombie.this.random.nextFloat() * 0.2F
         );
      }
   }

   public static class ZombieGroupData implements SpawnGroupData {
      public final boolean isBaby;
      public final boolean canSpawnJockey;

      public ZombieGroupData(boolean arg0_ma20771d9f21259c9, boolean arg1_ma20771d9f21259c9) {
         this.isBaby = arg0_ma20771d9f21259c9;
         this.canSpawnJockey = arg1_ma20771d9f21259c9;
      }
   }
}

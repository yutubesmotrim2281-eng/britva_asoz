package net.minecraft.world.entity.animal;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.AirRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.VisibleForDebug;

public class Bee extends Animal implements NeutralMob, FlyingAnimal {
   public static final float FLAP_DEGREES_PER_TICK = 120.32113F;
   public static final int TICKS_PER_FLAP = Mth.ceil(1.4959966F);
   private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Bee.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Integer> DATA_REMAINING_ANGER_TIME = SynchedEntityData.defineId(Bee.class, EntityDataSerializers.INT);
   private static final int FLAG_ROLL = 2;
   private static final int FLAG_HAS_STUNG = 4;
   private static final int FLAG_HAS_NECTAR = 8;
   private static final int STING_DEATH_COUNTDOWN = 1200;
   private static final int TICKS_BEFORE_GOING_TO_KNOWN_FLOWER = 600;
   private static final int TICKS_WITHOUT_NECTAR_BEFORE_GOING_HOME = 3600;
   private static final int MIN_ATTACK_DIST = 4;
   private static final int MAX_CROPS_GROWABLE = 10;
   private static final int POISON_SECONDS_NORMAL = 10;
   private static final int POISON_SECONDS_HARD = 18;
   private static final int TOO_FAR_DISTANCE = 48;
   private static final int HIVE_CLOSE_ENOUGH_DISTANCE = 2;
   private static final int RESTRICTED_WANDER_DISTANCE_REDUCTION = 24;
   private static final int DEFAULT_WANDER_DISTANCE_REDUCTION = 16;
   private static final int PATHFIND_TO_HIVE_WHEN_CLOSER_THAN = 16;
   private static final int HIVE_SEARCH_DISTANCE = 20;
   public static final String TAG_CROPS_GROWN_SINCE_POLLINATION = "CropsGrownSincePollination";
   public static final String TAG_CANNOT_ENTER_HIVE_TICKS = "CannotEnterHiveTicks";
   public static final String TAG_TICKS_SINCE_POLLINATION = "TicksSincePollination";
   public static final String TAG_HAS_STUNG = "HasStung";
   public static final String TAG_HAS_NECTAR = "HasNectar";
   public static final String TAG_FLOWER_POS = "flower_pos";
   public static final String TAG_HIVE_POS = "hive_pos";
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   @Nullable
   private UUID persistentAngerTarget;
   private float rollAmount;
   private float rollAmountO;
   private int timeSinceSting;
   int ticksWithoutNectarSinceExitingHive;
   private int stayOutOfHiveCountdown;
   private int numCropsGrownSincePollination;
   private static final int COOLDOWN_BEFORE_LOCATING_NEW_HIVE = 200;
   int remainingCooldownBeforeLocatingNewHive;
   private static final int COOLDOWN_BEFORE_LOCATING_NEW_FLOWER = 200;
   private static final int MIN_FIND_FLOWER_RETRY_COOLDOWN = 20;
   private static final int MAX_FIND_FLOWER_RETRY_COOLDOWN = 60;
   int remainingCooldownBeforeLocatingNewFlower = Mth.nextInt(this.random, 20, 60);
   @Nullable
   BlockPos savedFlowerPos;
   @Nullable
   BlockPos hivePos;
   Bee.BeePollinateGoal beePollinateGoal;
   Bee.BeeGoToHiveGoal goToHiveGoal;
   private Bee.BeeGoToKnownFlowerGoal goToKnownFlowerGoal;
   private int underWaterTicks;

   @Override
   protected void playStepSound(BlockPos arg0_m7997f4725c4f1530, BlockState arg1_m7997f4725c4f1530) {
   }

   @net.minecraft.util.VisibleForDebug
   public GoalSelector getGoalSelector() {
      return this.goalSelector;
   }

   @Nullable
   public BlockPos getSavedFlowerPos() {
      return this.savedFlowerPos;
   }

   private void updateRollAmount() {
      this.rollAmountO = this.rollAmount;
      if (this.isRolling()) {
         this.rollAmount = Math.min(1.0F, this.rollAmount + 0.2F);
      } else {
         this.rollAmount = Math.max(0.0F, this.rollAmount - 0.24F);
      }
   }

   public void setStayOutOfHiveCountdown(int arg0_mf6296735b1ce352d) {
      this.stayOutOfHiveCountdown = arg0_mf6296735b1ce352d;
   }

   boolean wantsToEnterHive() {
      if (this.stayOutOfHiveCountdown <= 0 && !this.beePollinateGoal.isPollinating() && !this.hasStung() && this.getTarget() == null) {
         boolean local1_4_m29b9f03433b378a3 = this.isTiredOfLookingForNectar() || isNightOrRaining(this.level()) || this.hasNectar();
         return local1_4_m29b9f03433b378a3 && !this.isHiveNearFire();
      } else {
         return false;
      }
   }

   private void setFlag(int arg0_m4b4a33b36c32cd78, boolean arg1_m4b4a33b36c32cd78) {
      if (arg1_m4b4a33b36c32cd78) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(this.entityData.get(DATA_FLAGS_ID) | arg0_m4b4a33b36c32cd78));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(this.entityData.get(DATA_FLAGS_ID) & ~arg0_m4b4a33b36c32cd78));
      }
   }

   boolean isHiveValid() {
      return this.getBeehiveBlockEntity() != null;
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m83770960638330f0) {
      boolean local2_1_m83770960638330f0 = this.hasStung();
      if (this.isInWaterOrBubble()) {
         this.underWaterTicks++;
      } else {
         this.underWaterTicks = 0;
      }

      if (this.underWaterTicks > 20) {
         this.hurtServer(arg0_m83770960638330f0, this.damageSources().drown(), 1.0F);
      }

      if (local2_1_m83770960638330f0) {
         this.timeSinceSting++;
         if (this.timeSinceSting % 5 == 0 && this.random.nextInt(Mth.clamp(1200 - this.timeSinceSting, 1, 1200)) == 0) {
            this.hurtServer(arg0_m83770960638330f0, this.damageSources().generic(), this.getHealth());
         }
      }

      if (!this.hasNectar()) {
         this.ticksWithoutNectarSinceExitingHive++;
      }

      this.updatePersistentAnger(arg0_m83770960638330f0, false);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         if (this.stayOutOfHiveCountdown > 0) {
            this.stayOutOfHiveCountdown--;
         }

         if (this.remainingCooldownBeforeLocatingNewHive > 0) {
            this.remainingCooldownBeforeLocatingNewHive--;
         }

         if (this.remainingCooldownBeforeLocatingNewFlower > 0) {
            this.remainingCooldownBeforeLocatingNewFlower--;
         }

         boolean local1_6_m453a6044637c75f4 = this.isAngry() && !this.hasStung() && this.getTarget() != null && this.getTarget().distanceToSqr(this) < 4.0;
         this.setRolling(local1_6_m453a6044637c75f4);
         if (this.tickCount % 20 == 0 && !this.isHiveValid()) {
            this.hivePos = null;
         }
      }
   }

   void dropFlower() {
      this.savedFlowerPos = null;
      this.remainingCooldownBeforeLocatingNewFlower = Mth.nextInt(this.random, 20, 60);
   }

   @Nullable
   @Override
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   public void resetTicksWithoutNectarSinceExitingHive() {
      this.ticksWithoutNectarSinceExitingHive = 0;
   }

   @Override
   public boolean isFlying() {
      return !this.onGround();
   }

   public boolean hasNectar() {
      return this.getFlag(8);
   }

   @Override
   protected void jumpInLiquid(TagKey<Fluid> arg0_mc429b1aa2793e0c0) {
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.01, 0.0));
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m99a52581df325f32) {
      return SoundEvents.BEE_HURT;
   }

   private void setRolling(boolean arg0_m261e5e3e864867a7) {
      this.setFlag(2, arg0_m261e5e3e864867a7);
   }

   @net.minecraft.util.VisibleForDebug
   public List<BlockPos> getBlacklistedHives() {
      return this.goToHiveGoal.blacklistedTargets;
   }

   public boolean hasSavedFlowerPos() {
      return this.savedFlowerPos != null;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 10.0)
         .add(Attributes.FLYING_SPEED, 0.6F)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.ATTACK_DAMAGE, 2.0);
   }

   private boolean doesHiveHaveSpace(BlockPos arg0_m88ac44bd8fa01137) {
      BlockEntity local2_1_m88ac44bd8fa01137 = this.level().getBlockEntity(arg0_m88ac44bd8fa01137);
      return local2_1_m88ac44bd8fa01137 instanceof BeehiveBlockEntity ? !((BeehiveBlockEntity)local2_1_m88ac44bd8fa01137).isFull() : false;
   }

   @Override
   protected float getSoundVolume() {
      return 0.4F;
   }

   public void setSavedFlowerPos(BlockPos arg0_m2f602a93e626e5f3) {
      this.savedFlowerPos = arg0_m2f602a93e626e5f3;
   }

   @Nullable
   @net.minecraft.util.VisibleForDebug
   public BlockPos getHivePos() {
      return this.hivePos;
   }

   private boolean getFlag(int arg0_mffcb6b3eaedff554) {
      return (this.entityData.get(DATA_FLAGS_ID) & arg0_mffcb6b3eaedff554) != 0;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.hasNectar() && this.getCropsGrownSincePollination() < 10 && this.random.nextFloat() < 0.05F) {
         for (int local1_1_mdaee8d7c9bcccb90 = 0; local1_1_mdaee8d7c9bcccb90 < this.random.nextInt(2) + 1; local1_1_mdaee8d7c9bcccb90++) {
            this.spawnFluidParticle(
               this.level(), this.getX() - 0.3F, this.getX() + 0.3F, this.getZ() - 0.3F, this.getZ() + 0.3F, this.getY(0.5), ParticleTypes.FALLING_NECTAR
            );
         }
      }

      this.updateRollAmount();
   }

   @Override
   public void setRemainingPersistentAngerTime(int arg0_md072c1fb5d62d456) {
      this.entityData.set(DATA_REMAINING_ANGER_TIME, arg0_md072c1fb5d62d456);
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m8418f471f1407313, Entity arg1_m8418f471f1407313) {
      DamageSource local3_1_m8418f471f1407313 = this.damageSources().sting(this);
      boolean local4_2_m8418f471f1407313 = arg1_m8418f471f1407313.hurtServer(
         arg0_m8418f471f1407313, local3_1_m8418f471f1407313, (int)this.getAttributeValue(Attributes.ATTACK_DAMAGE)
      );
      if (local4_2_m8418f471f1407313) {
         EnchantmentHelper.doPostAttackEffects(arg0_m8418f471f1407313, arg1_m8418f471f1407313, local3_1_m8418f471f1407313);
         if (arg1_m8418f471f1407313 instanceof LivingEntity local5_3_m8418f471f1407313) {
            local5_3_m8418f471f1407313.setStingerCount(local5_3_m8418f471f1407313.getStingerCount() + 1);
            int local6_4_m8418f471f1407313 = 0;
            if (this.level().getDifficulty() == Difficulty.NORMAL) {
               local6_4_m8418f471f1407313 = 10;
            } else if (this.level().getDifficulty() == Difficulty.HARD) {
               local6_4_m8418f471f1407313 = 18;
            }

            if (local6_4_m8418f471f1407313 > 0) {
               local5_3_m8418f471f1407313.addEffect(new MobEffectInstance(MobEffects.POISON, local6_4_m8418f471f1407313 * 20, 0), this);
            }
         }

         this.setHasStung(true);
         this.stopBeingAngry();
         this.playSound(SoundEvents.BEE_STING, 1.0F, 1.0F);
      }

      return local4_2_m8418f471f1407313;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mf0b3029e075a6337, DamageSource arg1_mf0b3029e075a6337, float arg2_mf0b3029e075a6337) {
      if (this.isInvulnerableTo(arg0_mf0b3029e075a6337, arg1_mf0b3029e075a6337)) {
         return false;
      }

      this.beePollinateGoal.stopPollinating();
      return super.hurtServer(arg0_mf0b3029e075a6337, arg1_mf0b3029e075a6337, arg2_mf0b3029e075a6337);
   }

   @Override
   public void startPersistentAngerTimer() {
      this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   public void setHivePos(BlockPos arg0_maf30d393bcf1fac0) {
      this.hivePos = arg0_maf30d393bcf1fac0;
   }

   public void dropOffNectar() {
      this.setHasNectar(false);
      this.resetNumCropsGrownSincePollination();
   }

   @Override
   public boolean isFlapping() {
      return this.isFlying() && this.tickCount % TICKS_PER_FLAP == 0;
   }

   boolean isTooFarAway(BlockPos arg0_m86a6ce1ba85979fe) {
      return !this.closerThan(arg0_m86a6ce1ba85979fe, 48);
   }

   @Override
   public void setPersistentAngerTarget(@Nullable UUID arg0_m018cedd1a1f1cd88) {
      this.persistentAngerTarget = arg0_m018cedd1a1f1cd88;
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.5F * this.getEyeHeight(), this.getBbWidth() * 0.2F);
   }

   private void resetNumCropsGrownSincePollination() {
      this.numCropsGrownSincePollination = 0;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m7f1d664acbf6f96f) {
      super.addAdditionalSaveData(arg0_m7f1d664acbf6f96f);
      if (this.hasHive()) {
         arg0_m7f1d664acbf6f96f.put("hive_pos", NbtUtils.writeBlockPos(this.getHivePos()));
      }

      if (this.hasSavedFlowerPos()) {
         arg0_m7f1d664acbf6f96f.put("flower_pos", NbtUtils.writeBlockPos(this.getSavedFlowerPos()));
      }

      arg0_m7f1d664acbf6f96f.putBoolean("HasNectar", this.hasNectar());
      arg0_m7f1d664acbf6f96f.putBoolean("HasStung", this.hasStung());
      arg0_m7f1d664acbf6f96f.putInt("TicksSincePollination", this.ticksWithoutNectarSinceExitingHive);
      arg0_m7f1d664acbf6f96f.putInt("CannotEnterHiveTicks", this.stayOutOfHiveCountdown);
      arg0_m7f1d664acbf6f96f.putInt("CropsGrownSincePollination", this.numCropsGrownSincePollination);
      this.addPersistentAngerSaveData(arg0_m7f1d664acbf6f96f);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_md76ddb4c6c3a1ac9) {
      super.defineSynchedData(arg0_md76ddb4c6c3a1ac9);
      arg0_md76ddb4c6c3a1ac9.define(DATA_FLAGS_ID, (byte)0);
      arg0_md76ddb4c6c3a1ac9.define(DATA_REMAINING_ANGER_TIME, 0);
   }

   @Override
   public int getRemainingPersistentAngerTime() {
      return this.entityData.get(DATA_REMAINING_ANGER_TIME);
   }

   public static boolean isNightOrRaining(Level arg0_m845e8fff87d1c5b6) {
      return arg0_m845e8fff87d1c5b6.dimensionType().hasSkyLight() && (arg0_m845e8fff87d1c5b6.isNight() || arg0_m845e8fff87d1c5b6.isRaining());
   }

   @Override
   protected PathNavigation createNavigation(Level arg0_m8566778790a7aa20) {
      FlyingPathNavigation local2_1_m8566778790a7aa20 = new FlyingPathNavigation(this, arg0_m8566778790a7aa20) {
         @Override
         public boolean isStableDestination(BlockPos var1) {
            return !this.level.getBlockState(var1.below()).isAir();
         }

         @Override
         public void tick() {
            if (!Bee.this.beePollinateGoal.isPollinating()) {
               super.tick();
            }
         }
      };
      local2_1_m8566778790a7aa20.setCanOpenDoors(false);
      local2_1_m8566778790a7aa20.setCanFloat(false);
      local2_1_m8566778790a7aa20.setRequiredPathLength(48.0F);
      return local2_1_m8566778790a7aa20;
   }

   private boolean isHiveNearFire() {
      BeehiveBlockEntity local1_1_me8859cbb42f8c6d6 = this.getBeehiveBlockEntity();
      return local1_1_me8859cbb42f8c6d6 != null && local1_1_me8859cbb42f8c6d6.isFireNearby();
   }

   int getCropsGrownSincePollination() {
      return this.numCropsGrownSincePollination;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new Bee.BeeAttackGoal(this, 1.4F, true));
      this.goalSelector.addGoal(1, new Bee.BeeEnterHiveGoal());
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, arg0_m751d9bc2ce26f29a -> arg0_m751d9bc2ce26f29a.is(ItemTags.BEE_FOOD), false));
      this.goalSelector.addGoal(3, new Bee.ValidateHiveGoal());
      this.goalSelector.addGoal(3, new Bee.ValidateFlowerGoal());
      this.beePollinateGoal = new Bee.BeePollinateGoal();
      this.goalSelector.addGoal(4, this.beePollinateGoal);
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.25));
      this.goalSelector.addGoal(5, new Bee.BeeLocateHiveGoal());
      this.goToHiveGoal = new Bee.BeeGoToHiveGoal();
      this.goalSelector.addGoal(5, this.goToHiveGoal);
      this.goToKnownFlowerGoal = new Bee.BeeGoToKnownFlowerGoal();
      this.goalSelector.addGoal(6, this.goToKnownFlowerGoal);
      this.goalSelector.addGoal(7, new Bee.BeeGrowCropGoal());
      this.goalSelector.addGoal(8, new Bee.BeeWanderGoal());
      this.goalSelector.addGoal(9, new FloatGoal(this));
      this.targetSelector.addGoal(1, new Bee.BeeHurtByOtherGoal(this).setAlertOthers());
      this.targetSelector.addGoal(2, new Bee.BeeBecomeAngryTargetGoal(this));
      this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
   }

   void incrementNumCropsGrownSincePollination() {
      this.numCropsGrownSincePollination++;
   }

   @Override
   public float getWalkTargetValue(BlockPos arg0_me5554ba31aa1efab, LevelReader arg1_me5554ba31aa1efab) {
      return arg1_me5554ba31aa1efab.getBlockState(arg0_me5554ba31aa1efab).isAir() ? 10.0F : 0.0F;
   }

   void pathfindRandomlyTowards(BlockPos arg0_me796ff8483e785f9) {
      Vec3 local2_1_me796ff8483e785f9 = Vec3.atBottomCenterOf(arg0_me796ff8483e785f9);
      int local3_2_me796ff8483e785f9 = 0;
      BlockPos local4_3_me796ff8483e785f9 = this.blockPosition();
      int local5_4_me796ff8483e785f9 = (int)local2_1_me796ff8483e785f9.y - local4_3_me796ff8483e785f9.getY();
      if (local5_4_me796ff8483e785f9 > 2) {
         local3_2_me796ff8483e785f9 = 4;
      } else if (local5_4_me796ff8483e785f9 < -2) {
         local3_2_me796ff8483e785f9 = -4;
      }

      int local6_7_me796ff8483e785f9 = 6;
      int local7_8_me796ff8483e785f9 = 8;
      int local8_9_me796ff8483e785f9 = local4_3_me796ff8483e785f9.distManhattan(arg0_me796ff8483e785f9);
      if (local8_9_me796ff8483e785f9 < 15) {
         local6_7_me796ff8483e785f9 = local8_9_me796ff8483e785f9 / 2;
         local7_8_me796ff8483e785f9 = local8_9_me796ff8483e785f9 / 2;
      }

      Vec3 local9_11_me796ff8483e785f9 = AirRandomPos.getPosTowards(
         this, local6_7_me796ff8483e785f9, local7_8_me796ff8483e785f9, local3_2_me796ff8483e785f9, local2_1_me796ff8483e785f9, (float) (Math.PI / 10)
      );
      if (local9_11_me796ff8483e785f9 != null) {
         this.navigation.setMaxVisitedNodesMultiplier(0.5F);
         this.navigation.moveTo(local9_11_me796ff8483e785f9.x, local9_11_me796ff8483e785f9.y, local9_11_me796ff8483e785f9.z, 1.0);
      }
   }

   @Nullable
   public Bee getBreedOffspring(ServerLevel arg0_ma50aefc303e6a821, AgeableMob arg1_ma50aefc303e6a821) {
      return EntityType.BEE.create(arg0_ma50aefc303e6a821, EntitySpawnReason.BREEDING);
   }

   private boolean isRolling() {
      return this.getFlag(2);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_m61cc8495f3fd160a, InteractionHand arg1_m61cc8495f3fd160a) {
      ItemStack local3_1_m61cc8495f3fd160a = arg0_m61cc8495f3fd160a.getItemInHand(arg1_m61cc8495f3fd160a);
      if (this.isFood(local3_1_m61cc8495f3fd160a)
         && local3_1_m61cc8495f3fd160a.getItem() instanceof BlockItem local4_2_m61cc8495f3fd160a
         && local4_2_m61cc8495f3fd160a.getBlock() instanceof FlowerBlock local5_3_m61cc8495f3fd160a) {
         MobEffectInstance local6_4_m61cc8495f3fd160a = local5_3_m61cc8495f3fd160a.getBeeInteractionEffect();
         if (local6_4_m61cc8495f3fd160a != null) {
            this.usePlayerItem(arg0_m61cc8495f3fd160a, arg1_m61cc8495f3fd160a, local3_1_m61cc8495f3fd160a);
            if (!this.level().isClientSide) {
               this.addEffect(local6_4_m61cc8495f3fd160a);
            }

            return InteractionResult.SUCCESS;
         }
      }

      return super.mobInteract(arg0_m61cc8495f3fd160a, arg1_m61cc8495f3fd160a);
   }

   @Override
   public boolean isFood(ItemStack arg0_m200c114f7ace9f15) {
      return arg0_m200c114f7ace9f15.is(ItemTags.BEE_FOOD);
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendBeeInfo(this);
   }

   @net.minecraft.util.VisibleForDebug
   public boolean hasHive() {
      return this.hivePos != null;
   }

   private void setHasStung(boolean arg0_m51a795f42931684f) {
      this.setFlag(4, arg0_m51a795f42931684f);
   }

   private void spawnFluidParticle(
      Level arg0_m5f8e5f6e43588bc3,
      double arg1_m5f8e5f6e43588bc3,
      double arg2_m5f8e5f6e43588bc3,
      double arg3_m5f8e5f6e43588bc3,
      double arg4_m5f8e5f6e43588bc3,
      double arg5_m5f8e5f6e43588bc3,
      ParticleOptions arg6_m5f8e5f6e43588bc3
   ) {
      arg0_m5f8e5f6e43588bc3.addParticle(
         arg6_m5f8e5f6e43588bc3,
         Mth.lerp(arg0_m5f8e5f6e43588bc3.random.nextDouble(), arg1_m5f8e5f6e43588bc3, arg2_m5f8e5f6e43588bc3),
         arg5_m5f8e5f6e43588bc3,
         Mth.lerp(arg0_m5f8e5f6e43588bc3.random.nextDouble(), arg3_m5f8e5f6e43588bc3, arg4_m5f8e5f6e43588bc3),
         0.0,
         0.0,
         0.0
      );
   }

   void setHasNectar(boolean arg0_mea3e635d380501b7) {
      if (arg0_mea3e635d380501b7) {
         this.resetTicksWithoutNectarSinceExitingHive();
      }

      this.setFlag(8, arg0_mea3e635d380501b7);
   }

   @Nullable
   BeehiveBlockEntity getBeehiveBlockEntity() {
      if (this.hivePos == null) {
         return null;
      } else {
         return this.isTooFarAway(this.hivePos) ? null : this.level().getBlockEntity(this.hivePos, BlockEntityType.BEEHIVE).orElse(null);
      }
   }

   boolean closerThan(BlockPos arg0_m4b88f080ebc32afc, int arg1_m4b88f080ebc32afc) {
      return arg0_m4b88f080ebc32afc.closerThan(this.blockPosition(), arg1_m4b88f080ebc32afc);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mfa2d925e10523b5d) {
      super.readAdditionalSaveData(arg0_mfa2d925e10523b5d);
      this.setHasNectar(arg0_mfa2d925e10523b5d.getBoolean("HasNectar"));
      this.setHasStung(arg0_mfa2d925e10523b5d.getBoolean("HasStung"));
      this.ticksWithoutNectarSinceExitingHive = arg0_mfa2d925e10523b5d.getInt("TicksSincePollination");
      this.stayOutOfHiveCountdown = arg0_mfa2d925e10523b5d.getInt("CannotEnterHiveTicks");
      this.numCropsGrownSincePollination = arg0_mfa2d925e10523b5d.getInt("CropsGrownSincePollination");
      this.hivePos = NbtUtils.readBlockPos(arg0_mfa2d925e10523b5d, "hive_pos").orElse(null);
      this.savedFlowerPos = NbtUtils.readBlockPos(arg0_mfa2d925e10523b5d, "flower_pos").orElse(null);
      this.readPersistentAngerSaveData(this.level(), arg0_mfa2d925e10523b5d);
   }

   private boolean isTiredOfLookingForNectar() {
      return this.ticksWithoutNectarSinceExitingHive > 3600;
   }

   public boolean hasStung() {
      return this.getFlag(4);
   }

   public float getRollAmount(float arg0_mfbde8b20f25a8aa3) {
      return Mth.lerp(arg0_mfbde8b20f25a8aa3, this.rollAmountO, this.rollAmount);
   }

   public static boolean attractsBees(BlockState arg0_m3ce3f2bc021a32a6) {
      if (arg0_m3ce3f2bc021a32a6.is(BlockTags.BEE_ATTRACTIVE)) {
         if (arg0_m3ce3f2bc021a32a6.getValueOrElse(BlockStateProperties.WATERLOGGED, false)) {
            return false;
         } else {
            return arg0_m3ce3f2bc021a32a6.is(Blocks.SUNFLOWER) ? arg0_m3ce3f2bc021a32a6.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER : true;
         }
      } else {
         return false;
      }
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.BEE_DEATH;
   }

   @Override
   protected void checkFallDamage(
      double arg0_m7ed77355b03516d4, boolean arg1_m7ed77355b03516d4, BlockState arg2_m7ed77355b03516d4, BlockPos arg3_m7ed77355b03516d4
   ) {
   }

   @net.minecraft.util.VisibleForDebug
   public int getTravellingTicks() {
      return Math.max(this.goToHiveGoal.travellingTicks, this.goToKnownFlowerGoal.travellingTicks);
   }

   void dropHive() {
      this.hivePos = null;
      this.remainingCooldownBeforeLocatingNewHive = 200;
   }

   public Bee(EntityType<? extends Bee> arg0_m0e3759a79fbea1bf, Level arg1_m0e3759a79fbea1bf) {
      super(arg0_m0e3759a79fbea1bf, arg1_m0e3759a79fbea1bf);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.lookControl = new Bee.BeeLookControl(this);
      this.setPathfindingMalus(PathType.DANGER_FIRE, -1.0F);
      this.setPathfindingMalus(PathType.WATER, -1.0F);
      this.setPathfindingMalus(PathType.WATER_BORDER, 16.0F);
      this.setPathfindingMalus(PathType.COCOA, -1.0F);
      this.setPathfindingMalus(PathType.FENCE, -1.0F);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return null;
   }

   abstract class BaseBeeGoal extends Goal {
      public abstract boolean canBeeUse();

      public abstract boolean canBeeContinueToUse();

      @Override
      public boolean canUse() {
         return this.canBeeUse() && !Bee.this.isAngry();
      }

      @Override
      public boolean canContinueToUse() {
         return this.canBeeContinueToUse() && !Bee.this.isAngry();
      }
   }

   class BeeAttackGoal extends MeleeAttackGoal {
      BeeAttackGoal(PathfinderMob arg1_m46d45f84c6b32970, double arg2_m46d45f84c6b32970, boolean arg3_m46d45f84c6b32970) {
         super(arg1_m46d45f84c6b32970, arg2_m46d45f84c6b32970, arg3_m46d45f84c6b32970);
      }

      @Override
      public boolean canUse() {
         return super.canUse() && Bee.this.isAngry() && !Bee.this.hasStung();
      }

      @Override
      public boolean canContinueToUse() {
         return super.canContinueToUse() && Bee.this.isAngry() && !Bee.this.hasStung();
      }
   }

   static class BeeBecomeAngryTargetGoal extends NearestAttackableTargetGoal<Player> {
      BeeBecomeAngryTargetGoal(Bee arg0_m40f1289836d300af) {
         super(arg0_m40f1289836d300af, Player.class, 10, true, false, arg0_m40f1289836d300af::isAngryAt);
      }

      @Override
      public boolean canContinueToUse() {
         boolean local1_1_m0565c1b219e8410e = this.beeCanTarget();
         if (local1_1_m0565c1b219e8410e && this.mob.getTarget() != null) {
            return super.canContinueToUse();
         }

         this.targetMob = null;
         return false;
      }

      @Override
      public boolean canUse() {
         return this.beeCanTarget() && super.canUse();
      }

      private boolean beeCanTarget() {
         Bee local1_1_m0fe4915121342178 = (Bee)this.mob;
         return local1_1_m0fe4915121342178.isAngry() && !local1_1_m0fe4915121342178.hasStung();
      }
   }

   class BeeEnterHiveGoal extends Bee.BaseBeeGoal {
      @Override
      public boolean canBeeContinueToUse() {
         return false;
      }

      @Override
      public boolean canBeeUse() {
         if (Bee.this.hivePos != null && Bee.this.wantsToEnterHive() && Bee.this.hivePos.closerToCenterThan(Bee.this.position(), 2.0)) {
            BeehiveBlockEntity var1 = Bee.this.getBeehiveBlockEntity();
            if (var1 != null) {
               if (!var1.isFull()) {
                  return true;
               }

               Bee.this.hivePos = null;
            }
         }

         return false;
      }

      @Override
      public void start() {
         BeehiveBlockEntity var1 = Bee.this.getBeehiveBlockEntity();
         if (var1 != null) {
            var1.addOccupant(Bee.this);
         }
      }
   }

   @net.minecraft.util.VisibleForDebug
   public class BeeGoToHiveGoal extends Bee.BaseBeeGoal {
      public static final int MAX_TRAVELLING_TICKS = 2400;
      int travellingTicks = Bee.this.level().random.nextInt(10);
      private static final int MAX_BLACKLISTED_TARGETS = 3;
      final List<BlockPos> blacklistedTargets = Lists.newArrayList();
      @Nullable
      private Path lastPath;
      private static final int TICKS_BEFORE_HIVE_DROP = 60;
      private int ticksStuck;

      @Override
      public void stop() {
         this.travellingTicks = 0;
         this.ticksStuck = 0;
         Bee.this.navigation.stop();
         Bee.this.navigation.resetMaxVisitedNodesMultiplier();
      }

      private boolean pathfindDirectlyTowards(BlockPos arg0_m7d7bc2c54d269983) {
         int local2_3_m7d7bc2c54d269983 = Bee.this.closerThan(arg0_m7d7bc2c54d269983, 3) ? 1 : 2;
         Bee.this.navigation.setMaxVisitedNodesMultiplier(10.0F);
         Bee.this.navigation
            .moveTo(arg0_m7d7bc2c54d269983.getX(), arg0_m7d7bc2c54d269983.getY(), arg0_m7d7bc2c54d269983.getZ(), local2_3_m7d7bc2c54d269983, 1.0);
         return Bee.this.navigation.getPath() != null && Bee.this.navigation.getPath().canReach();
      }

      @Override
      public void start() {
         this.travellingTicks = 0;
         this.ticksStuck = 0;
         super.start();
      }

      private void dropAndBlacklistHive() {
         if (Bee.this.hivePos != null) {
            this.blacklistTarget(Bee.this.hivePos);
         }

         Bee.this.dropHive();
      }

      private void blacklistTarget(BlockPos arg0_m043130d6fcfe22bf) {
         this.blacklistedTargets.add(arg0_m043130d6fcfe22bf);

         while (this.blacklistedTargets.size() > 3) {
            this.blacklistedTargets.remove(0);
         }
      }

      boolean isTargetBlacklisted(BlockPos arg0_m9ddc21690aacbb39) {
         return this.blacklistedTargets.contains(arg0_m9ddc21690aacbb39);
      }

      @Override
      public boolean canBeeUse() {
         return Bee.this.hivePos != null
            && !Bee.this.isTooFarAway(Bee.this.hivePos)
            && !Bee.this.hasRestriction()
            && Bee.this.wantsToEnterHive()
            && !this.hasReachedTarget(Bee.this.hivePos)
            && Bee.this.level().getBlockState(Bee.this.hivePos).is(BlockTags.BEEHIVES);
      }

      BeeGoToHiveGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public void tick() {
         if (Bee.this.hivePos != null) {
            this.travellingTicks++;
            if (this.travellingTicks > this.adjustedTickDelay(2400)) {
               this.dropAndBlacklistHive();
            } else if (!Bee.this.navigation.isInProgress()) {
               if (!Bee.this.closerThan(Bee.this.hivePos, 16)) {
                  if (Bee.this.isTooFarAway(Bee.this.hivePos)) {
                     Bee.this.dropHive();
                  } else {
                     Bee.this.pathfindRandomlyTowards(Bee.this.hivePos);
                  }
               } else {
                  boolean local1_4_me3d2371f66e878b8 = this.pathfindDirectlyTowards(Bee.this.hivePos);
                  if (!local1_4_me3d2371f66e878b8) {
                     this.dropAndBlacklistHive();
                  } else if (this.lastPath != null && Bee.this.navigation.getPath().sameAs(this.lastPath)) {
                     this.ticksStuck++;
                     if (this.ticksStuck > 60) {
                        Bee.this.dropHive();
                        this.ticksStuck = 0;
                     }
                  } else {
                     this.lastPath = Bee.this.navigation.getPath();
                  }
               }
            }
         }
      }

      private boolean hasReachedTarget(BlockPos arg0_me15c4712068eff13) {
         if (Bee.this.closerThan(arg0_me15c4712068eff13, 2)) {
            return true;
         }

         Path local2_2_me15c4712068eff13 = Bee.this.navigation.getPath();
         return local2_2_me15c4712068eff13 != null
            && local2_2_me15c4712068eff13.getTarget().equals(arg0_me15c4712068eff13)
            && local2_2_me15c4712068eff13.canReach()
            && local2_2_me15c4712068eff13.isDone();
      }

      @Override
      public boolean canBeeContinueToUse() {
         return this.canBeeUse();
      }

      void clearBlacklist() {
         this.blacklistedTargets.clear();
      }
   }

   public class BeeGoToKnownFlowerGoal extends Bee.BaseBeeGoal {
      private static final int MAX_TRAVELLING_TICKS = 2400;
      int travellingTicks = Bee.this.level().random.nextInt(10);

      @Override
      public boolean canBeeUse() {
         return Bee.this.savedFlowerPos != null
            && !Bee.this.hasRestriction()
            && this.wantsToGoToKnownFlower()
            && !Bee.this.closerThan(Bee.this.savedFlowerPos, 2);
      }

      BeeGoToKnownFlowerGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public void tick() {
         if (Bee.this.savedFlowerPos != null) {
            this.travellingTicks++;
            if (this.travellingTicks > this.adjustedTickDelay(2400)) {
               Bee.this.dropFlower();
            } else if (!Bee.this.navigation.isInProgress()) {
               if (Bee.this.isTooFarAway(Bee.this.savedFlowerPos)) {
                  Bee.this.dropFlower();
               } else {
                  Bee.this.pathfindRandomlyTowards(Bee.this.savedFlowerPos);
               }
            }
         }
      }

      @Override
      public void start() {
         this.travellingTicks = 0;
         super.start();
      }

      @Override
      public void stop() {
         this.travellingTicks = 0;
         Bee.this.navigation.stop();
         Bee.this.navigation.resetMaxVisitedNodesMultiplier();
      }

      private boolean wantsToGoToKnownFlower() {
         return Bee.this.ticksWithoutNectarSinceExitingHive > 600;
      }

      @Override
      public boolean canBeeContinueToUse() {
         return this.canBeeUse();
      }
   }

   class BeeGrowCropGoal extends Bee.BaseBeeGoal {
      static final int GROW_CHANCE = 30;

      @Override
      public boolean canBeeUse() {
         if (Bee.this.getCropsGrownSincePollination() >= 10) {
            return false;
         } else {
            return Bee.this.random.nextFloat() < 0.3F ? false : Bee.this.hasNectar() && Bee.this.isHiveValid();
         }
      }

      @Override
      public boolean canBeeContinueToUse() {
         return this.canBeeUse();
      }

      @Override
      public void tick() {
         if (Bee.this.random.nextInt(this.adjustedTickDelay(30)) == 0) {
            for (int local1_1_m2e8d9224686240f7 = 1; local1_1_m2e8d9224686240f7 <= 2; local1_1_m2e8d9224686240f7++) {
               BlockPos local2_2_m2e8d9224686240f7 = Bee.this.blockPosition().below(local1_1_m2e8d9224686240f7);
               BlockState local3_3_m2e8d9224686240f7 = Bee.this.level().getBlockState(local2_2_m2e8d9224686240f7);
               Block local4_4_m2e8d9224686240f7 = local3_3_m2e8d9224686240f7.getBlock();
               BlockState local5_5_m2e8d9224686240f7 = null;
               if (local3_3_m2e8d9224686240f7.is(BlockTags.BEE_GROWABLES)) {
                  if (local4_4_m2e8d9224686240f7 instanceof CropBlock local6_6_m2e8d9224686240f7) {
                     if (!local6_6_m2e8d9224686240f7.isMaxAge(local3_3_m2e8d9224686240f7)) {
                        local5_5_m2e8d9224686240f7 = local6_6_m2e8d9224686240f7.getStateForAge(
                           local6_6_m2e8d9224686240f7.getAge(local3_3_m2e8d9224686240f7) + 1
                        );
                     }
                  } else if (local4_4_m2e8d9224686240f7 instanceof StemBlock) {
                     int local6_9_m2e8d9224686240f7 = local3_3_m2e8d9224686240f7.getValue(StemBlock.AGE);
                     if (local6_9_m2e8d9224686240f7 < 7) {
                        local5_5_m2e8d9224686240f7 = local3_3_m2e8d9224686240f7.setValue(StemBlock.AGE, local6_9_m2e8d9224686240f7 + 1);
                     }
                  } else if (local3_3_m2e8d9224686240f7.is(Blocks.SWEET_BERRY_BUSH)) {
                     int local6_12_m2e8d9224686240f7 = local3_3_m2e8d9224686240f7.getValue(SweetBerryBushBlock.AGE);
                     if (local6_12_m2e8d9224686240f7 < 3) {
                        local5_5_m2e8d9224686240f7 = local3_3_m2e8d9224686240f7.setValue(SweetBerryBushBlock.AGE, local6_12_m2e8d9224686240f7 + 1);
                     }
                  } else if (local3_3_m2e8d9224686240f7.is(Blocks.CAVE_VINES) || local3_3_m2e8d9224686240f7.is(Blocks.CAVE_VINES_PLANT)) {
                     BonemealableBlock local6_16_m2e8d9224686240f7 = (BonemealableBlock)local3_3_m2e8d9224686240f7.getBlock();
                     if (local6_16_m2e8d9224686240f7.isValidBonemealTarget(Bee.this.level(), local2_2_m2e8d9224686240f7, local3_3_m2e8d9224686240f7)) {
                        local6_16_m2e8d9224686240f7.performBonemeal(
                           (ServerLevel)Bee.this.level(), Bee.this.random, local2_2_m2e8d9224686240f7, local3_3_m2e8d9224686240f7
                        );
                        local5_5_m2e8d9224686240f7 = Bee.this.level().getBlockState(local2_2_m2e8d9224686240f7);
                     }
                  }

                  if (local5_5_m2e8d9224686240f7 != null) {
                     Bee.this.level().levelEvent(2011, local2_2_m2e8d9224686240f7, 15);
                     Bee.this.level().setBlockAndUpdate(local2_2_m2e8d9224686240f7, local5_5_m2e8d9224686240f7);
                     Bee.this.incrementNumCropsGrownSincePollination();
                  }
               }
            }
         }
      }
   }

   class BeeHurtByOtherGoal extends HurtByTargetGoal {
      @Override
      protected void alertOther(Mob var1, LivingEntity var2) {
         if (var1 instanceof Bee && this.mob.hasLineOfSight(var2)) {
            var1.setTarget(var2);
         }
      }

      @Override
      public boolean canContinueToUse() {
         return Bee.this.isAngry() && super.canContinueToUse();
      }

      BeeHurtByOtherGoal(Bee var2) {
         super(var2);
      }
   }

   class BeeLocateHiveGoal extends Bee.BaseBeeGoal {
      @Override
      public boolean canBeeUse() {
         return Bee.this.remainingCooldownBeforeLocatingNewHive == 0 && !Bee.this.hasHive() && Bee.this.wantsToEnterHive();
      }

      private List<BlockPos> findNearbyHivesWithSpace() {
         BlockPos var1 = Bee.this.blockPosition();
         PoiManager var2 = ((ServerLevel)Bee.this.level()).getPoiManager();
         java.util.stream.Stream<net.minecraft.world.entity.ai.village.poi.PoiRecord> var3 = var2.getInRange(var0 -> var0.is(PoiTypeTags.BEE_HOME), var1, 20, PoiManager.Occupancy.ANY);
         return var3.map(PoiRecord::getPos)
            .filter(Bee.this::doesHiveHaveSpace)
            .sorted(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)))
            .collect(Collectors.toList());
      }

      @Override
      public boolean canBeeContinueToUse() {
         return false;
      }

      @Override
      public void start() {
         Bee.this.remainingCooldownBeforeLocatingNewHive = 200;
         java.util.List<net.minecraft.core.BlockPos> var1 = this.findNearbyHivesWithSpace();
         if (!var1.isEmpty()) {
            for (BlockPos var3 : var1) {
               if (!Bee.this.goToHiveGoal.isTargetBlacklisted(var3)) {
                  Bee.this.hivePos = var3;
                  return;
               }
            }

            Bee.this.goToHiveGoal.clearBlacklist();
            Bee.this.hivePos = (BlockPos)var1.get(0);
         }
      }
   }

   class BeeLookControl extends LookControl {
      @Override
      protected boolean resetXRotOnTick() {
         return !Bee.this.beePollinateGoal.isPollinating();
      }

      @Override
      public void tick() {
         if (!Bee.this.isAngry()) {
            super.tick();
         }
      }

      BeeLookControl(Mob var2) {
         super(var2);
      }
   }

   class BeePollinateGoal extends Bee.BaseBeeGoal {
      private static final int MIN_POLLINATION_TICKS = 400;
      private static final double ARRIVAL_THRESHOLD = 0.1;
      private static final int POSITION_CHANGE_CHANCE = 25;
      private static final float SPEED_MODIFIER = 0.35F;
      private static final float HOVER_HEIGHT_WITHIN_FLOWER = 0.6F;
      private static final float HOVER_POS_OFFSET = 0.33333334F;
      private static final int FLOWER_SEARCH_RADIUS = 5;
      private int successfulPollinatingTicks;
      private int lastSoundPlayedTick;
      private boolean pollinating;
      @Nullable
      private Vec3 hoverPos;
      private int pollinatingTicks;
      private static final int MAX_POLLINATING_TICKS = 600;
      private Long2LongOpenHashMap unreachableFlowerCache = new Long2LongOpenHashMap();

      private boolean hasPollinatedLongEnough() {
         return this.successfulPollinatingTicks > 400;
      }

      BeePollinateGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      private Optional<BlockPos> findNearbyFlower() {
         Iterable<BlockPos> local1_1_m6b17f9ccc0bca9a9 = BlockPos.withinManhattan(Bee.this.blockPosition(), 5, 5, 5);
         Long2LongOpenHashMap local2_2_m6b17f9ccc0bca9a9 = new Long2LongOpenHashMap();

         for (BlockPos local4_4_m6b17f9ccc0bca9a9 : local1_1_m6b17f9ccc0bca9a9) {
            long local5_5_m6b17f9ccc0bca9a9 = this.unreachableFlowerCache.getOrDefault(local4_4_m6b17f9ccc0bca9a9.asLong(), Long.MIN_VALUE);
            if (Bee.this.level().getGameTime() < local5_5_m6b17f9ccc0bca9a9) {
               local2_2_m6b17f9ccc0bca9a9.put(local4_4_m6b17f9ccc0bca9a9.asLong(), local5_5_m6b17f9ccc0bca9a9);
            } else if (Bee.attractsBees(Bee.this.level().getBlockState(local4_4_m6b17f9ccc0bca9a9))) {
               Path local7_7_m6b17f9ccc0bca9a9 = Bee.this.navigation.createPath(local4_4_m6b17f9ccc0bca9a9, 1);
               if (local7_7_m6b17f9ccc0bca9a9 != null && local7_7_m6b17f9ccc0bca9a9.canReach()) {
                  return Optional.of(local4_4_m6b17f9ccc0bca9a9);
               }

               local2_2_m6b17f9ccc0bca9a9.put(local4_4_m6b17f9ccc0bca9a9.asLong(), Bee.this.level().getGameTime() + 600L);
            }
         }

         this.unreachableFlowerCache = local2_2_m6b17f9ccc0bca9a9;
         return Optional.empty();
      }

      private void setWantedPos() {
         Bee.this.getMoveControl().setWantedPosition(this.hoverPos.x(), this.hoverPos.y(), this.hoverPos.z(), 0.35F);
      }

      private float getOffset() {
         return (Bee.this.random.nextFloat() * 2.0F - 1.0F) * 0.33333334F;
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public boolean canBeeUse() {
         if (Bee.this.remainingCooldownBeforeLocatingNewFlower > 0) {
            return false;
         } else if (Bee.this.hasNectar()) {
            return false;
         } else if (Bee.this.level().isRaining()) {
            return false;
         } else {
            Optional<BlockPos> local1_4_mf8f966a00eb3d28f = this.findNearbyFlower();
            if (local1_4_mf8f966a00eb3d28f.isPresent()) {
               Bee.this.savedFlowerPos = local1_4_mf8f966a00eb3d28f.get();
               Bee.this.navigation
                  .moveTo(Bee.this.savedFlowerPos.getX() + 0.5, Bee.this.savedFlowerPos.getY() + 0.5, Bee.this.savedFlowerPos.getZ() + 0.5, 1.2F);
               return true;
            } else {
               Bee.this.remainingCooldownBeforeLocatingNewFlower = Mth.nextInt(Bee.this.random, 20, 60);
               return false;
            }
         }
      }

      @Override
      public void start() {
         this.successfulPollinatingTicks = 0;
         this.pollinatingTicks = 0;
         this.lastSoundPlayedTick = 0;
         this.pollinating = true;
         Bee.this.resetTicksWithoutNectarSinceExitingHive();
      }

      boolean isPollinating() {
         return this.pollinating;
      }

      @Override
      public void tick() {
         if (Bee.this.hasSavedFlowerPos()) {
            this.pollinatingTicks++;
            if (this.pollinatingTicks > 600) {
               Bee.this.dropFlower();
               this.pollinating = false;
               Bee.this.remainingCooldownBeforeLocatingNewFlower = 200;
            } else {
               Vec3 local1_2_mdaed8471a52d50dd = Vec3.atBottomCenterOf(Bee.this.savedFlowerPos).add(0.0, 0.6F, 0.0);
               if (local1_2_mdaed8471a52d50dd.distanceTo(Bee.this.position()) > 1.0) {
                  this.hoverPos = local1_2_mdaed8471a52d50dd;
                  this.setWantedPos();
               } else {
                  if (this.hoverPos == null) {
                     this.hoverPos = local1_2_mdaed8471a52d50dd;
                  }

                  boolean local2_7_mdaed8471a52d50dd = Bee.this.position().distanceTo(this.hoverPos) <= 0.1;
                  boolean local3_8_mdaed8471a52d50dd = true;
                  if (!local2_7_mdaed8471a52d50dd && this.pollinatingTicks > 600) {
                     Bee.this.dropFlower();
                  } else {
                     if (local2_7_mdaed8471a52d50dd) {
                        boolean local4_12_mdaed8471a52d50dd = Bee.this.random.nextInt(25) == 0;
                        if (local4_12_mdaed8471a52d50dd) {
                           this.hoverPos = new Vec3(
                              local1_2_mdaed8471a52d50dd.x() + this.getOffset(),
                              local1_2_mdaed8471a52d50dd.y(),
                              local1_2_mdaed8471a52d50dd.z() + this.getOffset()
                           );
                           Bee.this.navigation.stop();
                        } else {
                           local3_8_mdaed8471a52d50dd = false;
                        }

                        Bee.this.getLookControl().setLookAt(local1_2_mdaed8471a52d50dd.x(), local1_2_mdaed8471a52d50dd.y(), local1_2_mdaed8471a52d50dd.z());
                     }

                     if (local3_8_mdaed8471a52d50dd) {
                        this.setWantedPos();
                     }

                     this.successfulPollinatingTicks++;
                     if (Bee.this.random.nextFloat() < 0.05F && this.successfulPollinatingTicks > this.lastSoundPlayedTick + 60) {
                        this.lastSoundPlayedTick = this.successfulPollinatingTicks;
                        Bee.this.playSound(SoundEvents.BEE_POLLINATE, 1.0F, 1.0F);
                     }
                  }
               }
            }
         }
      }

      @Override
      public void stop() {
         if (this.hasPollinatedLongEnough()) {
            Bee.this.setHasNectar(true);
         }

         this.pollinating = false;
         Bee.this.navigation.stop();
         Bee.this.remainingCooldownBeforeLocatingNewFlower = 200;
      }

      @Override
      public boolean canBeeContinueToUse() {
         if (!this.pollinating) {
            return false;
         } else if (!Bee.this.hasSavedFlowerPos()) {
            return false;
         } else if (Bee.this.level().isRaining()) {
            return false;
         } else {
            return this.hasPollinatedLongEnough() ? Bee.this.random.nextFloat() < 0.2F : true;
         }
      }

      void stopPollinating() {
         this.pollinating = false;
      }
   }

   class BeeWanderGoal extends Goal {
      @Override
      public boolean canUse() {
         return Bee.this.navigation.isDone() && Bee.this.random.nextInt(10) == 0;
      }

      @Override
      public void start() {
         Vec3 local1_1_m1ef4f0ce9bc627df = this.findPos();
         if (local1_1_m1ef4f0ce9bc627df != null) {
            Bee.this.navigation.moveTo(Bee.this.navigation.createPath(BlockPos.containing(local1_1_m1ef4f0ce9bc627df), 1), 1.0);
         }
      }

      BeeWanderGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE));
      }

      @Override
      public boolean canContinueToUse() {
         return Bee.this.navigation.isInProgress();
      }

      private int getWanderThreshold() {
         int local1_3_mcc650b5782335654 = !Bee.this.hasHive() && !Bee.this.hasSavedFlowerPos() ? 16 : 24;
         return 48 - local1_3_mcc650b5782335654;
      }

      @Nullable
      private Vec3 findPos() {
         Vec3 local1_2_m489ac7fbf3548857;
         if (Bee.this.isHiveValid() && !Bee.this.closerThan(Bee.this.hivePos, this.getWanderThreshold())) {
            Vec3 local2_1_m489ac7fbf3548857 = Vec3.atCenterOf(Bee.this.hivePos);
            local1_2_m489ac7fbf3548857 = local2_1_m489ac7fbf3548857.subtract(Bee.this.position()).normalize();
         } else {
            local1_2_m489ac7fbf3548857 = Bee.this.getViewVector(0.0F);
         }

         int local2_5_m489ac7fbf3548857 = 8;
         Vec3 local3_6_m489ac7fbf3548857 = HoverRandomPos.getPos(
            Bee.this, 8, 7, local1_2_m489ac7fbf3548857.x, local1_2_m489ac7fbf3548857.z, (float) (Math.PI / 2), 3, 1
         );
         return local3_6_m489ac7fbf3548857 != null
            ? local3_6_m489ac7fbf3548857
            : AirAndWaterRandomPos.getPos(Bee.this, 8, 4, -2, local1_2_m489ac7fbf3548857.x, local1_2_m489ac7fbf3548857.z, (float) (Math.PI / 2));
      }
   }

   class ValidateFlowerGoal extends Bee.BaseBeeGoal {
      private final int validateFlowerCooldown = Mth.nextInt(Bee.this.random, 20, 40);
      private long lastValidateTick = -1L;

      @Override
      public boolean canBeeContinueToUse() {
         return false;
      }

      @Override
      public void start() {
         if (Bee.this.savedFlowerPos != null && Bee.this.level().isLoaded(Bee.this.savedFlowerPos) && !this.isFlower(Bee.this.savedFlowerPos)) {
            Bee.this.dropFlower();
         }

         this.lastValidateTick = Bee.this.level().getGameTime();
      }

      private boolean isFlower(BlockPos var1) {
         return Bee.attractsBees(Bee.this.level().getBlockState(var1));
      }

      @Override
      public boolean canBeeUse() {
         return Bee.this.level().getGameTime() > this.lastValidateTick + this.validateFlowerCooldown;
      }
   }

   class ValidateHiveGoal extends Bee.BaseBeeGoal {
      private final int VALIDATE_HIVE_COOLDOWN = Mth.nextInt(Bee.this.random, 20, 40);
      private long lastValidateTick = -1L;

      @Override
      public boolean canBeeUse() {
         return Bee.this.level().getGameTime() > this.lastValidateTick + this.VALIDATE_HIVE_COOLDOWN;
      }

      @Override
      public boolean canBeeContinueToUse() {
         return false;
      }

      @Override
      public void start() {
         if (Bee.this.hivePos != null && Bee.this.level().isLoaded(Bee.this.hivePos) && !Bee.this.isHiveValid()) {
            Bee.this.dropHive();
         }

         this.lastValidateTick = Bee.this.level().getGameTime();
      }
   }
}

package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class EnderMan extends Monster implements NeutralMob {
   private static final ResourceLocation SPEED_MODIFIER_ATTACKING_ID = ResourceLocation.withDefaultNamespace("attacking");
   private static final AttributeModifier SPEED_MODIFIER_ATTACKING = new AttributeModifier(
      SPEED_MODIFIER_ATTACKING_ID, 0.15F, AttributeModifier.Operation.ADD_VALUE
   );
   private static final int DELAY_BETWEEN_CREEPY_STARE_SOUND = 400;
   private static final int MIN_DEAGGRESSION_TIME = 600;
   private static final EntityDataAccessor<Optional<BlockState>> DATA_CARRY_STATE = SynchedEntityData.defineId(
      EnderMan.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE
   );
   private static final EntityDataAccessor<Boolean> DATA_CREEPY = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> DATA_STARED_AT = SynchedEntityData.defineId(EnderMan.class, EntityDataSerializers.BOOLEAN);
   private int lastStareSound = Integer.MIN_VALUE;
   private int targetChangeTime;
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   private int remainingPersistentAngerTime;
   @Nullable
   private UUID persistentAngerTarget;

   @Nullable
   public BlockState getCarriedBlock() {
      return this.entityData.get(DATA_CARRY_STATE).orElse(null);
   }

   public void setCarriedBlock(@Nullable BlockState arg0_m875f5e95480bb66f) {
      this.entityData.set(DATA_CARRY_STATE, Optional.ofNullable(arg0_m875f5e95480bb66f));
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isCreepy() ? SoundEvents.ENDERMAN_SCREAM : SoundEvents.ENDERMAN_AMBIENT;
   }

   public void setBeingStaredAt() {
      this.entityData.set(DATA_STARED_AT, true);
   }

   @Override
   public void setRemainingPersistentAngerTime(int arg0_m241ccdfcc1dfc324) {
      this.remainingPersistentAngerTime = arg0_m241ccdfcc1dfc324;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m1bee6ed09a6e432e) {
      super.addAdditionalSaveData(arg0_m1bee6ed09a6e432e);
      BlockState local2_1_m1bee6ed09a6e432e = this.getCarriedBlock();
      if (local2_1_m1bee6ed09a6e432e != null) {
         arg0_m1bee6ed09a6e432e.put("carriedBlockState", NbtUtils.writeBlockState(local2_1_m1bee6ed09a6e432e));
      }

      this.addPersistentAngerSaveData(arg0_m1bee6ed09a6e432e);
   }

   public EnderMan(EntityType<? extends EnderMan> arg0_m4cbb4bb8ec89678c, Level arg1_m4cbb4bb8ec89678c) {
      super(arg0_m4cbb4bb8ec89678c, arg1_m4cbb4bb8ec89678c);
      this.setPathfindingMalus(PathType.WATER, -1.0F);
   }

   private boolean hurtWithCleanWater(
      ServerLevel arg0_mce27932588076b74, DamageSource arg1_mce27932588076b74, ThrownPotion arg2_mce27932588076b74, float arg3_mce27932588076b74
   ) {
      ItemStack local5_1_mce27932588076b74 = arg2_mce27932588076b74.getItem();
      PotionContents local6_2_mce27932588076b74 = local5_1_mce27932588076b74.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      return local6_2_mce27932588076b74.is(Potions.WATER) ? super.hurtServer(arg0_mce27932588076b74, arg1_mce27932588076b74, arg3_mce27932588076b74) : false;
   }

   public boolean hasBeenStaredAt() {
      return this.entityData.get(DATA_STARED_AT);
   }

   protected boolean teleport() {
      if (!this.level().isClientSide() && this.isAlive()) {
         double local1_1_m25e4c2dc7371bfa9 = this.getX() + (this.random.nextDouble() - 0.5) * 64.0;
         double local3_2_m25e4c2dc7371bfa9 = this.getY() + (this.random.nextInt(64) - 32);
         double local5_3_m25e4c2dc7371bfa9 = this.getZ() + (this.random.nextDouble() - 0.5) * 64.0;
         return this.teleport(local1_1_m25e4c2dc7371bfa9, local3_2_m25e4c2dc7371bfa9, local5_3_m25e4c2dc7371bfa9);
      } else {
         return false;
      }
   }

   boolean teleportTowards(Entity arg0_mba9ee9349ef04ba7) {
      Vec3 local2_1_mba9ee9349ef04ba7 = new Vec3(
         this.getX() - arg0_mba9ee9349ef04ba7.getX(), this.getY(0.5) - arg0_mba9ee9349ef04ba7.getEyeY(), this.getZ() - arg0_mba9ee9349ef04ba7.getZ()
      );
      local2_1_mba9ee9349ef04ba7 = local2_1_mba9ee9349ef04ba7.normalize();
      double local3_2_mba9ee9349ef04ba7 = 16.0;
      double local5_3_mba9ee9349ef04ba7 = this.getX() + (this.random.nextDouble() - 0.5) * 8.0 - local2_1_mba9ee9349ef04ba7.x * 16.0;
      double local7_4_mba9ee9349ef04ba7 = this.getY() + (this.random.nextInt(16) - 8) - local2_1_mba9ee9349ef04ba7.y * 16.0;
      double local9_5_mba9ee9349ef04ba7 = this.getZ() + (this.random.nextDouble() - 0.5) * 8.0 - local2_1_mba9ee9349ef04ba7.z * 16.0;
      return this.teleport(local5_3_mba9ee9349ef04ba7, local7_4_mba9ee9349ef04ba7, local9_5_mba9ee9349ef04ba7);
   }

   public void playStareSound() {
      if (this.tickCount >= this.lastStareSound + 400) {
         this.lastStareSound = this.tickCount;
         if (!this.isSilent()) {
            this.level().playLocalSound(this.getX(), this.getEyeY(), this.getZ(), SoundEvents.ENDERMAN_STARE, this.getSoundSource(), 2.5F, 1.0F, false);
         }
      }
   }

   @Override
   protected void dropCustomDeathLoot(ServerLevel arg0_m9c30ac89cb4a61bd, DamageSource arg1_m9c30ac89cb4a61bd, boolean arg2_m9c30ac89cb4a61bd) {
      super.dropCustomDeathLoot(arg0_m9c30ac89cb4a61bd, arg1_m9c30ac89cb4a61bd, arg2_m9c30ac89cb4a61bd);
      BlockState local4_1_m9c30ac89cb4a61bd = this.getCarriedBlock();
      if (local4_1_m9c30ac89cb4a61bd != null) {
         ItemStack local5_2_m9c30ac89cb4a61bd = new ItemStack(Items.DIAMOND_AXE);
         EnchantmentHelper.enchantItemFromProvider(
            local5_2_m9c30ac89cb4a61bd,
            arg0_m9c30ac89cb4a61bd.registryAccess(),
            VanillaEnchantmentProviders.ENDERMAN_LOOT_DROP,
            arg0_m9c30ac89cb4a61bd.getCurrentDifficultyAt(this.blockPosition()),
            this.getRandom()
         );
         LootParams.Builder local6_3_m9c30ac89cb4a61bd = new LootParams.Builder((ServerLevel)this.level())
            .withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.TOOL, local5_2_m9c30ac89cb4a61bd)
            .withOptionalParameter(LootContextParams.THIS_ENTITY, this);

         for (ItemStack local8_5_m9c30ac89cb4a61bd : local4_1_m9c30ac89cb4a61bd.getDrops(local6_3_m9c30ac89cb4a61bd)) {
            this.spawnAtLocation(arg0_m9c30ac89cb4a61bd, local8_5_m9c30ac89cb4a61bd);
         }
      }
   }

   @Override
   public void setPersistentAngerTarget(@Nullable UUID arg0_m30c399ea23f50da7) {
      this.persistentAngerTarget = arg0_m30c399ea23f50da7;
   }

   @Override
   public void setTarget(@Nullable LivingEntity arg0_maf63067822e35d63) {
      super.setTarget(arg0_maf63067822e35d63);
      AttributeInstance local2_1_maf63067822e35d63 = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (arg0_maf63067822e35d63 == null) {
         this.targetChangeTime = 0;
         this.entityData.set(DATA_CREEPY, false);
         this.entityData.set(DATA_STARED_AT, false);
         local2_1_maf63067822e35d63.removeModifier(SPEED_MODIFIER_ATTACKING_ID);
      } else {
         this.targetChangeTime = this.tickCount;
         this.entityData.set(DATA_CREEPY, true);
         if (!local2_1_maf63067822e35d63.hasModifier(SPEED_MODIFIER_ATTACKING_ID)) {
            local2_1_maf63067822e35d63.addTransientModifier(SPEED_MODIFIER_ATTACKING);
         }
      }
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m9fce78a837dc494c) {
      if (arg0_m9fce78a837dc494c.isDay() && this.tickCount >= this.targetChangeTime + 600) {
         float local2_1_m9fce78a837dc494c = this.getLightLevelDependentMagicValue();
         if (local2_1_m9fce78a837dc494c > 0.5F
            && arg0_m9fce78a837dc494c.canSeeSky(this.blockPosition())
            && this.random.nextFloat() * 30.0F < (local2_1_m9fce78a837dc494c - 0.4F) * 2.0F) {
            this.setTarget(null);
            this.teleport();
         }
      }

      super.customServerAiStep(arg0_m9fce78a837dc494c);
   }

   boolean isBeingStaredBy(Player arg0_m582ec2858f2faea0) {
      return !LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.test(arg0_m582ec2858f2faea0)
         ? false
         : this.isLookingAtMe(arg0_m582ec2858f2faea0, 0.025, true, false, this.getEyeY());
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new EnderMan.EndermanFreezeWhenLookedAt(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.0F));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.goalSelector.addGoal(10, new EnderMan.EndermanLeaveBlockGoal(this));
      this.goalSelector.addGoal(11, new EnderMan.EndermanTakeBlockGoal(this));
      this.targetSelector.addGoal(1, new EnderMan.EndermanLookForPlayerGoal(this, this::isAngryAt));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Endermite.class, true, false));
      this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, false));
   }

   @Override
   public void aiStep() {
      if (this.level().isClientSide) {
         for (int local1_1_m0453bb71d776fa87 = 0; local1_1_m0453bb71d776fa87 < 2; local1_1_m0453bb71d776fa87++) {
            this.level()
               .addParticle(
                  ParticleTypes.PORTAL,
                  this.getRandomX(0.5),
                  this.getRandomY() - 0.25,
                  this.getRandomZ(0.5),
                  (this.random.nextDouble() - 0.5) * 2.0,
                  -this.random.nextDouble(),
                  (this.random.nextDouble() - 0.5) * 2.0
               );
         }
      }

      this.jumping = false;
      if (!this.level().isClientSide) {
         this.updatePersistentAnger((ServerLevel)this.level(), true);
      }

      super.aiStep();
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m5bb7601117767445) {
      if (DATA_CREEPY.equals(arg0_m5bb7601117767445) && this.hasBeenStaredAt() && this.level().isClientSide) {
         this.playStareSound();
      }

      super.onSyncedDataUpdated(arg0_m5bb7601117767445);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 40.0)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.ATTACK_DAMAGE, 7.0)
         .add(Attributes.FOLLOW_RANGE, 64.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   private boolean teleport(double arg0_m1a341910d0a6ee0a, double arg1_m1a341910d0a6ee0a, double arg2_m1a341910d0a6ee0a) {
      BlockPos.MutableBlockPos local7_1_m1a341910d0a6ee0a = new BlockPos.MutableBlockPos(arg0_m1a341910d0a6ee0a, arg1_m1a341910d0a6ee0a, arg2_m1a341910d0a6ee0a);

      while (local7_1_m1a341910d0a6ee0a.getY() > this.level().getMinY() && !this.level().getBlockState(local7_1_m1a341910d0a6ee0a).blocksMotion()) {
         local7_1_m1a341910d0a6ee0a.move(Direction.DOWN);
      }

      BlockState local8_3_m1a341910d0a6ee0a = this.level().getBlockState(local7_1_m1a341910d0a6ee0a);
      boolean local9_4_m1a341910d0a6ee0a = local8_3_m1a341910d0a6ee0a.blocksMotion();
      boolean local10_5_m1a341910d0a6ee0a = local8_3_m1a341910d0a6ee0a.getFluidState().is(FluidTags.WATER);
      if (local9_4_m1a341910d0a6ee0a && !local10_5_m1a341910d0a6ee0a) {
         Vec3 local11_6_m1a341910d0a6ee0a = this.position();
         boolean local12_7_m1a341910d0a6ee0a = this.randomTeleport(arg0_m1a341910d0a6ee0a, arg1_m1a341910d0a6ee0a, arg2_m1a341910d0a6ee0a, true);
         if (local12_7_m1a341910d0a6ee0a) {
            this.level().gameEvent(GameEvent.TELEPORT, local11_6_m1a341910d0a6ee0a, GameEvent.Context.of(this));
            if (!this.isSilent()) {
               this.level().playSound(null, this.xo, this.yo, this.zo, SoundEvents.ENDERMAN_TELEPORT, this.getSoundSource(), 1.0F, 1.0F);
               this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            }
         }

         return local12_7_m1a341910d0a6ee0a;
      } else {
         return false;
      }
   }

   @Override
   public void startPersistentAngerTimer() {
      this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   @Override
   public int getRemainingPersistentAngerTime() {
      return this.remainingPersistentAngerTime;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mf47afa84f15f0e9c) {
      super.defineSynchedData(arg0_mf47afa84f15f0e9c);
      arg0_mf47afa84f15f0e9c.define(DATA_CARRY_STATE, Optional.empty());
      arg0_mf47afa84f15f0e9c.define(DATA_CREEPY, false);
      arg0_mf47afa84f15f0e9c.define(DATA_STARED_AT, false);
   }

   @Override
   public boolean requiresCustomPersistence() {
      return super.requiresCustomPersistence() || this.getCarriedBlock() != null;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m0996f901b0a4fa1b) {
      return SoundEvents.ENDERMAN_HURT;
   }

   @Nullable
   @Override
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   @Override
   public boolean isSensitiveToWater() {
      return true;
   }

   public boolean isCreepy() {
      return this.entityData.get(DATA_CREEPY);
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_mb287930294fa58b2, DamageSource arg1_mb287930294fa58b2, float arg2_mb287930294fa58b2) {
      if (this.isInvulnerableTo(arg0_mb287930294fa58b2, arg1_mb287930294fa58b2)) {
         return false;
      }

      boolean local4_2_mb287930294fa58b2 = arg1_mb287930294fa58b2.getDirectEntity() instanceof ThrownPotion;
      if (!arg1_mb287930294fa58b2.is(DamageTypeTags.IS_PROJECTILE) && !local4_2_mb287930294fa58b2) {
         boolean local5_3_mb287930294fa58b2 = super.hurtServer(arg0_mb287930294fa58b2, arg1_mb287930294fa58b2, arg2_mb287930294fa58b2);
         if (!(arg1_mb287930294fa58b2.getEntity() instanceof LivingEntity) && this.random.nextInt(10) != 0) {
            this.teleport();
         }

         return local5_3_mb287930294fa58b2;
      } else {
         boolean local5_8_mb287930294fa58b2 = local4_2_mb287930294fa58b2
            && this.hurtWithCleanWater(
               arg0_mb287930294fa58b2, arg1_mb287930294fa58b2, (ThrownPotion)arg1_mb287930294fa58b2.getDirectEntity(), arg2_mb287930294fa58b2
            );

         for (int local6_9_mb287930294fa58b2 = 0; local6_9_mb287930294fa58b2 < 64; local6_9_mb287930294fa58b2++) {
            if (this.teleport()) {
               return true;
            }
         }

         return local5_8_mb287930294fa58b2;
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mad2a43242f0bd822) {
      super.readAdditionalSaveData(arg0_mad2a43242f0bd822);
      BlockState local2_1_mad2a43242f0bd822 = null;
      if (arg0_mad2a43242f0bd822.contains("carriedBlockState", 10)) {
         local2_1_mad2a43242f0bd822 = NbtUtils.readBlockState(
            this.level().holderLookup(Registries.BLOCK), arg0_mad2a43242f0bd822.getCompound("carriedBlockState")
         );
         if (local2_1_mad2a43242f0bd822.isAir()) {
            local2_1_mad2a43242f0bd822 = null;
         }
      }

      this.setCarriedBlock(local2_1_mad2a43242f0bd822);
      this.readPersistentAngerSaveData(this.level(), arg0_mad2a43242f0bd822);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ENDERMAN_DEATH;
   }

   static class EndermanFreezeWhenLookedAt extends Goal {
      private final EnderMan enderman;
      @Nullable
      private LivingEntity target;

      @Override
      public boolean canUse() {
         this.target = this.enderman.getTarget();
         if (!(this.target instanceof Player)) {
            return false;
         }

         double local1_2_m61687dfa60b1de87 = this.target.distanceToSqr(this.enderman);
         return local1_2_m61687dfa60b1de87 > 256.0 ? false : this.enderman.isBeingStaredBy((Player)this.target);
      }

      public EndermanFreezeWhenLookedAt(EnderMan arg0_m1aef379712e28e52) {
         this.enderman = arg0_m1aef379712e28e52;
         this.setFlags(EnumSet.of(Goal.Flag.JUMP, Goal.Flag.MOVE));
      }

      @Override
      public void start() {
         this.enderman.getNavigation().stop();
      }

      @Override
      public void tick() {
         this.enderman.getLookControl().setLookAt(this.target.getX(), this.target.getEyeY(), this.target.getZ());
      }
   }

   static class EndermanLeaveBlockGoal extends Goal {
      private final EnderMan enderman;

      @Override
      public void tick() {
         RandomSource local1_1_m3a12a14eff028153 = this.enderman.getRandom();
         Level local2_2_m3a12a14eff028153 = this.enderman.level();
         int local3_3_m3a12a14eff028153 = Mth.floor(this.enderman.getX() - 1.0 + local1_1_m3a12a14eff028153.nextDouble() * 2.0);
         int local4_4_m3a12a14eff028153 = Mth.floor(this.enderman.getY() + local1_1_m3a12a14eff028153.nextDouble() * 2.0);
         int local5_5_m3a12a14eff028153 = Mth.floor(this.enderman.getZ() - 1.0 + local1_1_m3a12a14eff028153.nextDouble() * 2.0);
         BlockPos local6_6_m3a12a14eff028153 = new BlockPos(local3_3_m3a12a14eff028153, local4_4_m3a12a14eff028153, local5_5_m3a12a14eff028153);
         BlockState local7_7_m3a12a14eff028153 = local2_2_m3a12a14eff028153.getBlockState(local6_6_m3a12a14eff028153);
         BlockPos local8_8_m3a12a14eff028153 = local6_6_m3a12a14eff028153.below();
         BlockState local9_9_m3a12a14eff028153 = local2_2_m3a12a14eff028153.getBlockState(local8_8_m3a12a14eff028153);
         BlockState local10_10_m3a12a14eff028153 = this.enderman.getCarriedBlock();
         if (local10_10_m3a12a14eff028153 != null) {
            local10_10_m3a12a14eff028153 = Block.updateFromNeighbourShapes(local10_10_m3a12a14eff028153, this.enderman.level(), local6_6_m3a12a14eff028153);
            if (this.canPlaceBlock(
               local2_2_m3a12a14eff028153,
               local6_6_m3a12a14eff028153,
               local10_10_m3a12a14eff028153,
               local7_7_m3a12a14eff028153,
               local9_9_m3a12a14eff028153,
               local8_8_m3a12a14eff028153
            )) {
               local2_2_m3a12a14eff028153.setBlock(local6_6_m3a12a14eff028153, local10_10_m3a12a14eff028153, 3);
               local2_2_m3a12a14eff028153.gameEvent(
                  GameEvent.BLOCK_PLACE, local6_6_m3a12a14eff028153, GameEvent.Context.of(this.enderman, local10_10_m3a12a14eff028153)
               );
               this.enderman.setCarriedBlock(null);
            }
         }
      }

      private boolean canPlaceBlock(
         Level arg0_me33c4e4387527f0a,
         BlockPos arg1_me33c4e4387527f0a,
         BlockState arg2_me33c4e4387527f0a,
         BlockState arg3_me33c4e4387527f0a,
         BlockState arg4_me33c4e4387527f0a,
         BlockPos arg5_me33c4e4387527f0a
      ) {
         return arg3_me33c4e4387527f0a.isAir()
            && !arg4_me33c4e4387527f0a.isAir()
            && !arg4_me33c4e4387527f0a.is(Blocks.BEDROCK)
            && arg4_me33c4e4387527f0a.isCollisionShapeFullBlock(arg0_me33c4e4387527f0a, arg5_me33c4e4387527f0a)
            && arg2_me33c4e4387527f0a.canSurvive(arg0_me33c4e4387527f0a, arg1_me33c4e4387527f0a)
            && arg0_me33c4e4387527f0a.getEntities(this.enderman, AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(arg1_me33c4e4387527f0a))).isEmpty();
      }

      public EndermanLeaveBlockGoal(EnderMan arg0_m3b54109d445edd09) {
         this.enderman = arg0_m3b54109d445edd09;
      }

      @Override
      public boolean canUse() {
         if (this.enderman.getCarriedBlock() == null) {
            return false;
         } else {
            return !getServerLevel(this.enderman).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
               ? false
               : this.enderman.getRandom().nextInt(reducedTickDelay(2000)) == 0;
         }
      }
   }

   static class EndermanLookForPlayerGoal extends NearestAttackableTargetGoal<Player> {
      private final EnderMan enderman;
      @Nullable
      private Player pendingTarget;
      private int aggroTime;
      private int teleportTime;
      private final TargetingConditions startAggroTargetConditions;
      private final TargetingConditions continueAggroTargetConditions = TargetingConditions.forCombat().ignoreLineOfSight();
      private final TargetingConditions.Selector isAngerInducing;

      @Override
      public void tick() {
         if (this.enderman.getTarget() == null) {
            super.setTarget(null);
         }

         if (this.pendingTarget != null) {
            if (--this.aggroTime <= 0) {
               this.target = this.pendingTarget;
               this.pendingTarget = null;
               super.start();
            }
         } else {
            if (this.target != null && !this.enderman.isPassenger()) {
               if (this.enderman.isBeingStaredBy((Player)this.target)) {
                  if (this.target.distanceToSqr(this.enderman) < 16.0) {
                     this.enderman.teleport();
                  }

                  this.teleportTime = 0;
               } else if (this.target.distanceToSqr(this.enderman) > 256.0
                  && this.teleportTime++ >= this.adjustedTickDelay(30)
                  && this.enderman.teleportTowards(this.target)) {
                  this.teleportTime = 0;
               }
            }

            super.tick();
         }
      }

      @Override
      public boolean canContinueToUse() {
         if (this.pendingTarget != null) {
            if (!this.isAngerInducing.test(this.pendingTarget, getServerLevel(this.enderman))) {
               return false;
            }

            this.enderman.lookAt(this.pendingTarget, 10.0F, 10.0F);
            return true;
         } else {
            if (this.target != null) {
               if (this.enderman.hasIndirectPassenger(this.target)) {
                  return false;
               }

               if (this.continueAggroTargetConditions.test(getServerLevel(this.enderman), this.enderman, this.target)) {
                  return true;
               }
            }

            return super.canContinueToUse();
         }
      }

      @Override
      public void start() {
         this.aggroTime = this.adjustedTickDelay(5);
         this.teleportTime = 0;
         this.enderman.setBeingStaredAt();
      }

      @Override
      public void stop() {
         this.pendingTarget = null;
         super.stop();
      }

      public EndermanLookForPlayerGoal(EnderMan var1, @Nullable TargetingConditions.Selector var2) {
         super(var1, Player.class, 10, false, false, var2);
         this.enderman = var1;
         this.isAngerInducing = (var1x, var2x) -> (var1.isBeingStaredBy((Player)var1x) || var1.isAngryAt(var1x, var2x)) && !var1.hasIndirectPassenger(var1x);
         this.startAggroTargetConditions = TargetingConditions.forCombat().range(this.getFollowDistance()).selector(this.isAngerInducing);
      }

      @Override
      public boolean canUse() {
         this.pendingTarget = getServerLevel(this.enderman).getNearestPlayer(this.startAggroTargetConditions.range(this.getFollowDistance()), this.enderman);
         return this.pendingTarget != null;
      }
   }

   static class EndermanTakeBlockGoal extends Goal {
      private final EnderMan enderman;

      public EndermanTakeBlockGoal(EnderMan arg0_m7085e6088d973980) {
         this.enderman = arg0_m7085e6088d973980;
      }

      @Override
      public boolean canUse() {
         if (this.enderman.getCarriedBlock() != null) {
            return false;
         } else {
            return !getServerLevel(this.enderman).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
               ? false
               : this.enderman.getRandom().nextInt(reducedTickDelay(20)) == 0;
         }
      }

      @Override
      public void tick() {
         RandomSource local1_1_m99d8fd3a8567f839 = this.enderman.getRandom();
         Level local2_2_m99d8fd3a8567f839 = this.enderman.level();
         int local3_3_m99d8fd3a8567f839 = Mth.floor(this.enderman.getX() - 2.0 + local1_1_m99d8fd3a8567f839.nextDouble() * 4.0);
         int local4_4_m99d8fd3a8567f839 = Mth.floor(this.enderman.getY() + local1_1_m99d8fd3a8567f839.nextDouble() * 3.0);
         int local5_5_m99d8fd3a8567f839 = Mth.floor(this.enderman.getZ() - 2.0 + local1_1_m99d8fd3a8567f839.nextDouble() * 4.0);
         BlockPos local6_6_m99d8fd3a8567f839 = new BlockPos(local3_3_m99d8fd3a8567f839, local4_4_m99d8fd3a8567f839, local5_5_m99d8fd3a8567f839);
         BlockState local7_7_m99d8fd3a8567f839 = local2_2_m99d8fd3a8567f839.getBlockState(local6_6_m99d8fd3a8567f839);
         Vec3 local8_8_m99d8fd3a8567f839 = new Vec3(this.enderman.getBlockX() + 0.5, local4_4_m99d8fd3a8567f839 + 0.5, this.enderman.getBlockZ() + 0.5);
         Vec3 local9_9_m99d8fd3a8567f839 = new Vec3(local3_3_m99d8fd3a8567f839 + 0.5, local4_4_m99d8fd3a8567f839 + 0.5, local5_5_m99d8fd3a8567f839 + 0.5);
         BlockHitResult local10_10_m99d8fd3a8567f839 = local2_2_m99d8fd3a8567f839.clip(
            new ClipContext(local8_8_m99d8fd3a8567f839, local9_9_m99d8fd3a8567f839, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this.enderman)
         );
         boolean local11_11_m99d8fd3a8567f839 = local10_10_m99d8fd3a8567f839.getBlockPos().equals(local6_6_m99d8fd3a8567f839);
         if (local7_7_m99d8fd3a8567f839.is(BlockTags.ENDERMAN_HOLDABLE) && local11_11_m99d8fd3a8567f839) {
            local2_2_m99d8fd3a8567f839.removeBlock(local6_6_m99d8fd3a8567f839, false);
            local2_2_m99d8fd3a8567f839.gameEvent(
               GameEvent.BLOCK_DESTROY, local6_6_m99d8fd3a8567f839, GameEvent.Context.of(this.enderman, local7_7_m99d8fd3a8567f839)
            );
            this.enderman.setCarriedBlock(local7_7_m99d8fd3a8567f839.getBlock().defaultBlockState());
         }
      }
   }
}

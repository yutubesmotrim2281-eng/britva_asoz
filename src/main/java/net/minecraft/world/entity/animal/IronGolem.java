package net.minecraft.world.entity.animal;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Crackiness;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GolemRandomStrollInVillageGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveBackToVillageGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.OfferFlowerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.DefendVillageTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class IronGolem extends AbstractGolem implements NeutralMob {
   protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(IronGolem.class, EntityDataSerializers.BYTE);
   private static final int IRON_INGOT_HEAL_AMOUNT = 25;
   private int attackAnimationTick;
   private int offerFlowerTick;
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   private int remainingPersistentAngerTime;
   @Nullable
   private UUID persistentAngerTarget;

   @Override
   public void handleEntityEvent(byte arg0_m2933a4ddc783c63a) {
      if (arg0_m2933a4ddc783c63a == 4) {
         this.attackAnimationTick = 10;
         this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
      } else if (arg0_m2933a4ddc783c63a == 11) {
         this.offerFlowerTick = 400;
      } else if (arg0_m2933a4ddc783c63a == 34) {
         this.offerFlowerTick = 0;
      } else {
         super.handleEntityEvent(arg0_m2933a4ddc783c63a);
      }
   }

   @Override
   protected int decreaseAirSupply(int arg0_mef2548648acc20f4) {
      return arg0_mef2548648acc20f4;
   }

   @Override
   protected void playStepSound(BlockPos arg0_mfee29aba3654d3bd, BlockState arg1_mfee29aba3654d3bd) {
      this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 1.0F);
   }

   private float getAttackDamage() {
      return (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_mf41f83425290d272) {
      BlockPos local2_1_mf41f83425290d272 = this.blockPosition();
      BlockPos local3_2_mf41f83425290d272 = local2_1_mf41f83425290d272.below();
      BlockState local4_3_mf41f83425290d272 = arg0_mf41f83425290d272.getBlockState(local3_2_mf41f83425290d272);
      if (!local4_3_mf41f83425290d272.entityCanStandOn(arg0_mf41f83425290d272, local3_2_mf41f83425290d272, this)) {
         return false;
      }

      for (int local5_5_mf41f83425290d272 = 1; local5_5_mf41f83425290d272 < 3; local5_5_mf41f83425290d272++) {
         BlockPos local6_6_mf41f83425290d272 = local2_1_mf41f83425290d272.above(local5_5_mf41f83425290d272);
         BlockState local7_7_mf41f83425290d272 = arg0_mf41f83425290d272.getBlockState(local6_6_mf41f83425290d272);
         if (!NaturalSpawner.isValidEmptySpawnBlock(
            arg0_mf41f83425290d272, local6_6_mf41f83425290d272, local7_7_mf41f83425290d272, local7_7_mf41f83425290d272.getFluidState(), EntityType.IRON_GOLEM
         )) {
            return false;
         }
      }

      return NaturalSpawner.isValidEmptySpawnBlock(
            arg0_mf41f83425290d272,
            local2_1_mf41f83425290d272,
            arg0_mf41f83425290d272.getBlockState(local2_1_mf41f83425290d272),
            Fluids.EMPTY.defaultFluidState(),
            EntityType.IRON_GOLEM
         )
         && arg0_mf41f83425290d272.isUnobstructed(this);
   }

   @Override
   public void setPersistentAngerTarget(@Nullable UUID arg0_m1cc456bdd6a268a1) {
      this.persistentAngerTarget = arg0_m1cc456bdd6a268a1;
   }

   @Override
   public boolean canAttackType(EntityType<?> arg0_m8ed726b4f9a48b05) {
      if (this.isPlayerCreated() && arg0_m8ed726b4f9a48b05 == EntityType.PLAYER) {
         return false;
      } else {
         return arg0_m8ed726b4f9a48b05 == EntityType.CREEPER ? false : super.canAttackType(arg0_m8ed726b4f9a48b05);
      }
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m5e0190e10e358b8f, DamageSource arg1_m5e0190e10e358b8f, float arg2_m5e0190e10e358b8f) {
      Crackiness.Level local4_1_m5e0190e10e358b8f = this.getCrackiness();
      boolean local5_2_m5e0190e10e358b8f = super.hurtServer(arg0_m5e0190e10e358b8f, arg1_m5e0190e10e358b8f, arg2_m5e0190e10e358b8f);
      if (local5_2_m5e0190e10e358b8f && this.getCrackiness() != local4_1_m5e0190e10e358b8f) {
         this.playSound(SoundEvents.IRON_GOLEM_DAMAGE, 1.0F, 1.0F);
      }

      return local5_2_m5e0190e10e358b8f;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_mb3240b94a6a3e841) {
      return SoundEvents.IRON_GOLEM_HURT;
   }

   public int getAttackAnimationTick() {
      return this.attackAnimationTick;
   }

   @Override
   public void startPersistentAngerTimer() {
      this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   public int getOfferFlowerTick() {
      return this.offerFlowerTick;
   }

   @Override
   public boolean canSpawnSprintParticle() {
      return this.getDeltaMovement().horizontalDistanceSqr() > 2.5000003E-7F && this.random.nextInt(5) == 0;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc63b8727581e2f83) {
      super.addAdditionalSaveData(arg0_mc63b8727581e2f83);
      arg0_mc63b8727581e2f83.putBoolean("PlayerCreated", this.isPlayerCreated());
      this.addPersistentAngerSaveData(arg0_mc63b8727581e2f83);
   }

   public void offerFlower(boolean arg0_m5b7c25e353824da8) {
      if (arg0_m5b7c25e353824da8) {
         this.offerFlowerTick = 400;
         this.level().broadcastEntityEvent(this, (byte)11);
      } else {
         this.offerFlowerTick = 0;
         this.level().broadcastEntityEvent(this, (byte)34);
      }
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes()
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
         .add(Attributes.ATTACK_DAMAGE, 15.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   @Override
   public void setRemainingPersistentAngerTime(int arg0_mc8be6c2e92771a82) {
      this.remainingPersistentAngerTime = arg0_mc8be6c2e92771a82;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m956dc77c7a6cb3ce) {
      super.defineSynchedData(arg0_m956dc77c7a6cb3ce);
      arg0_m956dc77c7a6cb3ce.define(DATA_FLAGS_ID, (byte)0);
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_m6b3f03469beae92a, Entity arg1_m6b3f03469beae92a) {
      this.attackAnimationTick = 10;
      arg0_m6b3f03469beae92a.broadcastEntityEvent(this, (byte)4);
      float local3_1_m6b3f03469beae92a = this.getAttackDamage();
      float local4_4_m6b3f03469beae92a = (int)local3_1_m6b3f03469beae92a > 0
         ? local3_1_m6b3f03469beae92a / 2.0F + this.random.nextInt((int)local3_1_m6b3f03469beae92a)
         : local3_1_m6b3f03469beae92a;
      DamageSource local5_5_m6b3f03469beae92a = this.damageSources().mobAttack(this);
      boolean local6_6_m6b3f03469beae92a = arg1_m6b3f03469beae92a.hurtServer(arg0_m6b3f03469beae92a, local5_5_m6b3f03469beae92a, local4_4_m6b3f03469beae92a);
      if (local6_6_m6b3f03469beae92a) {
         double local7_10_m6b3f03469beae92a = arg1_m6b3f03469beae92a instanceof LivingEntity local9_7_m6b3f03469beae92a
            ? local9_7_m6b3f03469beae92a.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)
            : 0.0;
         double local9_11_m6b3f03469beae92a = Math.max(0.0, 1.0 - local7_10_m6b3f03469beae92a);
         arg1_m6b3f03469beae92a.setDeltaMovement(arg1_m6b3f03469beae92a.getDeltaMovement().add(0.0, 0.4F * local9_11_m6b3f03469beae92a, 0.0));
         EnchantmentHelper.doPostAttackEffects(arg0_m6b3f03469beae92a, arg1_m6b3f03469beae92a, local5_5_m6b3f03469beae92a);
      }

      this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
      return local6_6_m6b3f03469beae92a;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.IRON_GOLEM_DEATH;
   }

   public boolean isPlayerCreated() {
      return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
   }

   @Override
   protected void doPush(Entity arg0_mc56526b74fc586e0) {
      if (arg0_mc56526b74fc586e0 instanceof Enemy && !(arg0_mc56526b74fc586e0 instanceof Creeper) && this.getRandom().nextInt(20) == 0) {
         this.setTarget((LivingEntity)arg0_mc56526b74fc586e0);
      }

      super.doPush(arg0_mc56526b74fc586e0);
   }

   @Nullable
   @Override
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.attackAnimationTick > 0) {
         this.attackAnimationTick--;
      }

      if (this.offerFlowerTick > 0) {
         this.offerFlowerTick--;
      }

      if (!this.level().isClientSide) {
         this.updatePersistentAnger((ServerLevel)this.level(), true);
      }
   }

   @Override
   public int getRemainingPersistentAngerTime() {
      return this.remainingPersistentAngerTime;
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_mbc27679e81fca534, InteractionHand arg1_mbc27679e81fca534) {
      ItemStack local3_1_mbc27679e81fca534 = arg0_mbc27679e81fca534.getItemInHand(arg1_mbc27679e81fca534);
      if (!local3_1_mbc27679e81fca534.is(Items.IRON_INGOT)) {
         return InteractionResult.PASS;
      }

      float local4_3_mbc27679e81fca534 = this.getHealth();
      this.heal(25.0F);
      if (this.getHealth() == local4_3_mbc27679e81fca534) {
         return InteractionResult.PASS;
      }

      float local5_5_mbc27679e81fca534 = 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
      this.playSound(SoundEvents.IRON_GOLEM_REPAIR, 1.0F, local5_5_mbc27679e81fca534);
      local3_1_mbc27679e81fca534.consume(1, arg0_mbc27679e81fca534);
      return InteractionResult.SUCCESS;
   }

   public IronGolem(EntityType<? extends IronGolem> arg0_m2a8a69ca7503b42e, Level arg1_m2a8a69ca7503b42e) {
      super(arg0_m2a8a69ca7503b42e, arg1_m2a8a69ca7503b42e);
   }

   public void setPlayerCreated(boolean arg0_mcf9fb8f83259e043) {
      byte local2_1_mcf9fb8f83259e043 = this.entityData.get(DATA_FLAGS_ID);
      if (arg0_mcf9fb8f83259e043) {
         this.entityData.set(DATA_FLAGS_ID, (byte)(local2_1_mcf9fb8f83259e043 | 1));
      } else {
         this.entityData.set(DATA_FLAGS_ID, (byte)(local2_1_mcf9fb8f83259e043 & -2));
      }
   }

   public Crackiness.Level getCrackiness() {
      return Crackiness.GOLEM.byFraction(this.getHealth() / this.getMaxHealth());
   }

   @Override
   public Vec3 getLeashOffset() {
      return new Vec3(0.0, 0.875F * this.getEyeHeight(), this.getBbWidth() * 0.4F);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 0.9, 32.0F));
      this.goalSelector.addGoal(2, new MoveBackToVillageGoal(this, 0.6, false));
      this.goalSelector.addGoal(4, new GolemRandomStrollInVillageGoal(this, 0.6));
      this.goalSelector.addGoal(5, new OfferFlowerGoal(this));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new DefendVillageTargetGoal(this));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
      this.targetSelector
         .addGoal(
            3,
            new NearestAttackableTargetGoal<>(
               this,
               Mob.class,
               5,
               false,
               false,
               (arg0_mfb735b051318fb49, arg1_mfb735b051318fb49) -> arg0_mfb735b051318fb49 instanceof Enemy && !(arg0_mfb735b051318fb49 instanceof Creeper)
            )
         );
      this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal<>(this, false));
   }

   @Override
   public void die(DamageSource arg0_mb224fe1c496d111d) {
      super.die(arg0_mb224fe1c496d111d);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m8c85ced605fd0cdf) {
      super.readAdditionalSaveData(arg0_m8c85ced605fd0cdf);
      this.setPlayerCreated(arg0_m8c85ced605fd0cdf.getBoolean("PlayerCreated"));
      this.readPersistentAngerSaveData(this.level(), arg0_m8c85ced605fd0cdf);
   }
}

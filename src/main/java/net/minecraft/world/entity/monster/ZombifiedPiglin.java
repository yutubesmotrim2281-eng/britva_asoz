package net.minecraft.world.entity.monster;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;

public class ZombifiedPiglin extends Zombie implements NeutralMob {
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.ZOMBIFIED_PIGLIN.getDimensions().scale(0.5F).withEyeHeight(0.97F);
   private static final ResourceLocation SPEED_MODIFIER_ATTACKING_ID = ResourceLocation.withDefaultNamespace("attacking");
   private static final AttributeModifier SPEED_MODIFIER_ATTACKING = new AttributeModifier(
      SPEED_MODIFIER_ATTACKING_ID, 0.05, AttributeModifier.Operation.ADD_VALUE
   );
   private static final UniformInt FIRST_ANGER_SOUND_DELAY = TimeUtil.rangeOfSeconds(0, 1);
   private int playFirstAngerSoundIn;
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   private int remainingPersistentAngerTime;
   @Nullable
   private UUID persistentAngerTarget;
   private static final int ALERT_RANGE_Y = 10;
   private static final UniformInt ALERT_INTERVAL = TimeUtil.rangeOfSeconds(4, 6);
   private int ticksUntilNextAlert;

   @Override
   protected void populateDefaultEquipmentSlots(RandomSource arg0_m68a09b6e5002ccc7, DifficultyInstance arg1_m68a09b6e5002ccc7) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
   }

   @Override
   public boolean isPreventingPlayerRest(ServerLevel arg0_m3d988ce75f747478, Player arg1_m3d988ce75f747478) {
      return this.isAngryAt(arg1_m3d988ce75f747478, arg0_m3d988ce75f747478);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mdcd69a31dc7fc330) {
      super.addAdditionalSaveData(arg0_mdcd69a31dc7fc330);
      this.addPersistentAngerSaveData(arg0_mdcd69a31dc7fc330);
   }

   @Override
   public void setPersistentAngerTarget(@Nullable UUID arg0_ma0ed8113205b86b5) {
      this.persistentAngerTarget = arg0_ma0ed8113205b86b5;
   }

   @Override
   protected void addBehaviourGoals() {
      this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
      this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, true));
   }

   @Override
   public boolean checkSpawnObstruction(LevelReader arg0_m8af8c01093fa2177) {
      return arg0_m8af8c01093fa2177.isUnobstructed(this) && !arg0_m8af8c01093fa2177.containsAnyLiquid(this.getBoundingBox());
   }

   @Override
   protected boolean convertsInWater() {
      return false;
   }

   private void alertOthers() {
      double local1_1_mb8b1155e785d33fa = this.getAttributeValue(Attributes.FOLLOW_RANGE);
      AABB local3_2_mb8b1155e785d33fa = AABB.unitCubeFromLowerCorner(this.position()).inflate(local1_1_mb8b1155e785d33fa, 10.0, local1_1_mb8b1155e785d33fa);
      this.level()
         .getEntitiesOfClass(ZombifiedPiglin.class, local3_2_mb8b1155e785d33fa, EntitySelector.NO_SPECTATORS)
         .stream()
         .filter(arg0_mda265db2f9a9cc49 -> arg0_mda265db2f9a9cc49 != this)
         .filter(arg0_mca50ee9e582240fb -> arg0_mca50ee9e582240fb.getTarget() == null)
         .filter(arg0_m3d76cf7749867708 -> !arg0_m3d76cf7749867708.isAlliedTo(this.getTarget()))
         .forEach(arg0_m94b1ee566e0e9854 -> arg0_m94b1ee566e0e9854.setTarget(this.getTarget()));
   }

   private void maybePlayFirstAngerSound() {
      if (this.playFirstAngerSoundIn > 0) {
         this.playFirstAngerSoundIn--;
         if (this.playFirstAngerSoundIn == 0) {
            this.playAngerSound();
         }
      }
   }

   @Override
   public boolean wantsToPickUp(ServerLevel arg0_m0527ca5d2d0be234, ItemStack arg1_m0527ca5d2d0be234) {
      return this.canHoldItem(arg1_m0527ca5d2d0be234);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ZOMBIFIED_PIGLIN_DEATH;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m8b20a05f03117be5) {
      return SoundEvents.ZOMBIFIED_PIGLIN_HURT;
   }

   @Override
   public void setRemainingPersistentAngerTime(int arg0_mab00c94afb7c7fef) {
      this.remainingPersistentAngerTime = arg0_mab00c94afb7c7fef;
   }

   @Nullable
   @Override
   public UUID getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   @Override
   public void startPersistentAngerTimer() {
      this.setRemainingPersistentAngerTime(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mf6127a31b95517f3) {
      super.readAdditionalSaveData(arg0_mf6127a31b95517f3);
      this.readPersistentAngerSaveData(this.level(), arg0_mf6127a31b95517f3);
   }

   public ZombifiedPiglin(EntityType<? extends ZombifiedPiglin> arg0_mf939bb2a940c38e2, Level arg1_mf939bb2a940c38e2) {
      super(arg0_mf939bb2a940c38e2, arg1_mf939bb2a940c38e2);
      this.setPathfindingMalus(PathType.LAVA, 8.0F);
   }

   @Override
   public int getRemainingPersistentAngerTime() {
      return this.remainingPersistentAngerTime;
   }

   @Override
   protected ItemStack getSkull() {
      return ItemStack.EMPTY;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return this.isAngry() ? SoundEvents.ZOMBIFIED_PIGLIN_ANGRY : SoundEvents.ZOMBIFIED_PIGLIN_AMBIENT;
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_mae9f241bf7d0136f) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_mae9f241bf7d0136f);
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Zombie.createAttributes()
         .add(Attributes.SPAWN_REINFORCEMENTS_CHANCE, 0.0)
         .add(Attributes.MOVEMENT_SPEED, 0.23F)
         .add(Attributes.ATTACK_DAMAGE, 5.0);
   }

   @Override
   public void setTarget(@Nullable LivingEntity arg0_mbf4016ed30474b78) {
      if (this.getTarget() == null && arg0_mbf4016ed30474b78 != null) {
         this.playFirstAngerSoundIn = FIRST_ANGER_SOUND_DELAY.sample(this.random);
         this.ticksUntilNextAlert = ALERT_INTERVAL.sample(this.random);
      }

      if (arg0_mbf4016ed30474b78 instanceof Player) {
         this.setLastHurtByPlayer((Player)arg0_mbf4016ed30474b78);
      }

      super.setTarget(arg0_mbf4016ed30474b78);
   }

   private void playAngerSound() {
      this.playSound(SoundEvents.ZOMBIFIED_PIGLIN_ANGRY, this.getSoundVolume() * 2.0F, this.getVoicePitch() * 1.8F);
   }

   @Override
   protected void randomizeReinforcementsChance() {
      this.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE).setBaseValue(0.0);
   }

   private void maybeAlertOthers() {
      if (this.ticksUntilNextAlert > 0) {
         this.ticksUntilNextAlert--;
      } else {
         if (this.getSensing().hasLineOfSight(this.getTarget())) {
            this.alertOthers();
         }

         this.ticksUntilNextAlert = ALERT_INTERVAL.sample(this.random);
      }
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_m94bd891fd2b65e8e) {
      AttributeInstance local2_1_m94bd891fd2b65e8e = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (this.isAngry()) {
         if (!this.isBaby() && !local2_1_m94bd891fd2b65e8e.hasModifier(SPEED_MODIFIER_ATTACKING_ID)) {
            local2_1_m94bd891fd2b65e8e.addTransientModifier(SPEED_MODIFIER_ATTACKING);
         }

         this.maybePlayFirstAngerSound();
      } else if (local2_1_m94bd891fd2b65e8e.hasModifier(SPEED_MODIFIER_ATTACKING_ID)) {
         local2_1_m94bd891fd2b65e8e.removeModifier(SPEED_MODIFIER_ATTACKING_ID);
      }

      this.updatePersistentAnger(arg0_m94bd891fd2b65e8e, true);
      if (this.getTarget() != null) {
         this.maybeAlertOthers();
      }

      if (this.isAngry()) {
         this.lastHurtByPlayerTime = this.tickCount;
      }

      super.customServerAiStep(arg0_m94bd891fd2b65e8e);
   }

   public static boolean checkZombifiedPiglinSpawnRules(
      EntityType<ZombifiedPiglin> arg0_m0f110d6a469ad713,
      LevelAccessor arg1_m0f110d6a469ad713,
      EntitySpawnReason arg2_m0f110d6a469ad713,
      BlockPos arg3_m0f110d6a469ad713,
      RandomSource arg4_m0f110d6a469ad713
   ) {
      return arg1_m0f110d6a469ad713.getDifficulty() != Difficulty.PEACEFUL
         && !arg1_m0f110d6a469ad713.getBlockState(arg3_m0f110d6a469ad713.below()).is(Blocks.NETHER_WART_BLOCK);
   }
}

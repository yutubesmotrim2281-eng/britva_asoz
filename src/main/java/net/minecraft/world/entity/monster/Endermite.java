package net.minecraft.world.entity.monster;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class Endermite extends Monster {
   private static final int MAX_LIFE = 2400;
   private int life;

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.ENDERMITE_AMBIENT;
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
      this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 2.0);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m2c7d0d5a7d34e7a6) {
      return SoundEvents.ENDERMITE_HURT;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m46ffd53c958fc669) {
      super.readAdditionalSaveData(arg0_m46ffd53c958fc669);
      this.life = arg0_m46ffd53c958fc669.getInt("Lifetime");
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mb8330796c6e7db33) {
      super.addAdditionalSaveData(arg0_mb8330796c6e7db33);
      arg0_mb8330796c6e7db33.putInt("Lifetime", this.life);
   }

   public static boolean checkEndermiteSpawnRules(
      EntityType<Endermite> arg0_mcab66e0553791ddf,
      LevelAccessor arg1_mcab66e0553791ddf,
      EntitySpawnReason arg2_mcab66e0553791ddf,
      BlockPos arg3_mcab66e0553791ddf,
      RandomSource arg4_mcab66e0553791ddf
   ) {
      if (!checkAnyLightMonsterSpawnRules(
         arg0_mcab66e0553791ddf, arg1_mcab66e0553791ddf, arg2_mcab66e0553791ddf, arg3_mcab66e0553791ddf, arg4_mcab66e0553791ddf
      )) {
         return false;
      }

      if (EntitySpawnReason.isSpawner(arg2_mcab66e0553791ddf)) {
         return true;
      }

      Player local5_3_mcab66e0553791ddf = arg1_mcab66e0553791ddf.getNearestPlayer(
         arg3_mcab66e0553791ddf.getX() + 0.5, arg3_mcab66e0553791ddf.getY() + 0.5, arg3_mcab66e0553791ddf.getZ() + 0.5, 5.0, true
      );
      return local5_3_mcab66e0553791ddf == null;
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide) {
         for (int local1_1_m8004cd33c349a9c8 = 0; local1_1_m8004cd33c349a9c8 < 2; local1_1_m8004cd33c349a9c8++) {
            this.level()
               .addParticle(
                  ParticleTypes.PORTAL,
                  this.getRandomX(0.5),
                  this.getRandomY(),
                  this.getRandomZ(0.5),
                  (this.random.nextDouble() - 0.5) * 2.0,
                  -this.random.nextDouble(),
                  (this.random.nextDouble() - 0.5) * 2.0
               );
         }
      } else {
         if (!this.isPersistenceRequired()) {
            this.life++;
         }

         if (this.life >= 2400) {
            this.discard();
         }
      }
   }

   @Override
   public void setYBodyRot(float arg0_m7e3bc93665985578) {
      this.setYRot(arg0_m7e3bc93665985578);
      super.setYBodyRot(arg0_m7e3bc93665985578);
   }

   @Override
   protected void playStepSound(BlockPos arg0_m72599e9a519e124f, BlockState arg1_m72599e9a519e124f) {
      this.playSound(SoundEvents.ENDERMITE_STEP, 0.15F, 1.0F);
   }

   public Endermite(EntityType<? extends Endermite> arg0_m9aeb9ee793bf5dc7, Level arg1_m9aeb9ee793bf5dc7) {
      super(arg0_m9aeb9ee793bf5dc7, arg1_m9aeb9ee793bf5dc7);
      this.xpReward = 3;
   }

   @Override
   protected Entity.MovementEmission getMovementEmission() {
      return Entity.MovementEmission.EVENTS;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ENDERMITE_DEATH;
   }

   @Override
   public void tick() {
      this.yBodyRot = this.getYRot();
      super.tick();
   }
}

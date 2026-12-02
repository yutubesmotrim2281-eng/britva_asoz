package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class Illusioner extends SpellcasterIllager implements RangedAttackMob {
   private static final int NUM_ILLUSIONS = 4;
   private static final int ILLUSION_TRANSITION_TICKS = 3;
   public static final int ILLUSION_SPREAD = 3;
   private int clientSideIllusionTicks;
   private final Vec3[][] clientSideIllusionOffsets;

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide && this.isInvisible()) {
         this.clientSideIllusionTicks--;
         if (this.clientSideIllusionTicks < 0) {
            this.clientSideIllusionTicks = 0;
         }

         if (this.hurtTime == 1 || this.tickCount % 1200 == 0) {
            this.clientSideIllusionTicks = 3;
            float local1_3_m6cf8cd6093df0bb9 = -6.0F;
            int local2_4_m6cf8cd6093df0bb9 = 13;

            for (int local3_5_m6cf8cd6093df0bb9 = 0; local3_5_m6cf8cd6093df0bb9 < 4; local3_5_m6cf8cd6093df0bb9++) {
               this.clientSideIllusionOffsets[0][local3_5_m6cf8cd6093df0bb9] = this.clientSideIllusionOffsets[1][local3_5_m6cf8cd6093df0bb9];
               this.clientSideIllusionOffsets[1][local3_5_m6cf8cd6093df0bb9] = new Vec3(
                  (-6.0F + this.random.nextInt(13)) * 0.5, Math.max(0, this.random.nextInt(6) - 4), (-6.0F + this.random.nextInt(13)) * 0.5
               );
            }

            for (int local3_7_m6cf8cd6093df0bb9 = 0; local3_7_m6cf8cd6093df0bb9 < 16; local3_7_m6cf8cd6093df0bb9++) {
               this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.5), this.getRandomY(), this.getZ(0.5), 0.0, 0.0, 0.0);
            }

            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, this.getSoundSource(), 1.0F, 1.0F, false);
         } else if (this.hurtTime == this.hurtDuration - 1) {
            this.clientSideIllusionTicks = 3;

            for (int local1_11_m6cf8cd6093df0bb9 = 0; local1_11_m6cf8cd6093df0bb9 < 4; local1_11_m6cf8cd6093df0bb9++) {
               this.clientSideIllusionOffsets[0][local1_11_m6cf8cd6093df0bb9] = this.clientSideIllusionOffsets[1][local1_11_m6cf8cd6093df0bb9];
               this.clientSideIllusionOffsets[1][local1_11_m6cf8cd6093df0bb9] = new Vec3(0.0, 0.0, 0.0);
            }
         }
      }
   }

   @Override
   public AbstractIllager.IllagerArmPose getArmPose() {
      if (this.isCastingSpell()) {
         return AbstractIllager.IllagerArmPose.SPELLCASTING;
      } else {
         return this.isAggressive() ? AbstractIllager.IllagerArmPose.BOW_AND_ARROW : AbstractIllager.IllagerArmPose.CROSSED;
      }
   }

   @Override
   public void applyRaidBuffs(ServerLevel arg0_m48003257a84d4886, int arg1_m48003257a84d4886, boolean arg2_m48003257a84d4886) {
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ILLUSIONER_DEATH;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.ILLUSIONER_AMBIENT;
   }

   public Illusioner(EntityType<? extends Illusioner> arg0_m788a298c0342b61c, Level arg1_m788a298c0342b61c) {
      super(arg0_m788a298c0342b61c, arg1_m788a298c0342b61c);
      this.xpReward = 5;
      this.clientSideIllusionOffsets = new Vec3[2][4];

      for (int local3_1_m788a298c0342b61c = 0; local3_1_m788a298c0342b61c < 4; local3_1_m788a298c0342b61c++) {
         this.clientSideIllusionOffsets[0][local3_1_m788a298c0342b61c] = Vec3.ZERO;
         this.clientSideIllusionOffsets[1][local3_1_m788a298c0342b61c] = Vec3.ZERO;
      }
   }

   @Override
   protected SoundEvent getCastingSoundEvent() {
      return SoundEvents.ILLUSIONER_CAST_SPELL;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m7803dc6a76c3bddd) {
      return SoundEvents.ILLUSIONER_HURT;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new SpellcasterIllager.SpellcasterCastingSpellGoal());
      this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, Creaking.class, 8.0F, 1.0, 1.2));
      this.goalSelector.addGoal(4, new Illusioner.IllusionerMirrorSpellGoal());
      this.goalSelector.addGoal(5, new Illusioner.IllusionerBlindnessSpellGoal());
      this.goalSelector.addGoal(6, new RangedBowAttackGoal<>(this, 0.5, 20, 15.0F));
      this.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
      this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true).setUnseenMemoryTicks(300));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, false).setUnseenMemoryTicks(300));
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 18.0).add(Attributes.MAX_HEALTH, 32.0);
   }

   public Vec3[] getIllusionOffsets(float arg0_m8f57b9464b8fa75c) {
      if (this.clientSideIllusionTicks <= 0) {
         return this.clientSideIllusionOffsets[1];
      }

      double local2_2_m8f57b9464b8fa75c = (this.clientSideIllusionTicks - arg0_m8f57b9464b8fa75c) / 3.0F;
      local2_2_m8f57b9464b8fa75c = Math.pow(local2_2_m8f57b9464b8fa75c, 0.25);
      Vec3[] local4_3_m8f57b9464b8fa75c = new Vec3[4];

      for (int local5_4_m8f57b9464b8fa75c = 0; local5_4_m8f57b9464b8fa75c < 4; local5_4_m8f57b9464b8fa75c++) {
         local4_3_m8f57b9464b8fa75c[local5_4_m8f57b9464b8fa75c] = this.clientSideIllusionOffsets[1][local5_4_m8f57b9464b8fa75c]
            .scale(1.0 - local2_2_m8f57b9464b8fa75c)
            .add(this.clientSideIllusionOffsets[0][local5_4_m8f57b9464b8fa75c].scale(local2_2_m8f57b9464b8fa75c));
      }

      return local4_3_m8f57b9464b8fa75c;
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m2695d0a4cfe6d45d, float arg1_m2695d0a4cfe6d45d) {
      ItemStack local3_1_m2695d0a4cfe6d45d = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, Items.BOW));
      ItemStack local4_2_m2695d0a4cfe6d45d = this.getProjectile(local3_1_m2695d0a4cfe6d45d);
      AbstractArrow local5_3_m2695d0a4cfe6d45d = ProjectileUtil.getMobArrow(
         this, local4_2_m2695d0a4cfe6d45d, arg1_m2695d0a4cfe6d45d, local3_1_m2695d0a4cfe6d45d
      );
      double local6_4_m2695d0a4cfe6d45d = arg0_m2695d0a4cfe6d45d.getX() - this.getX();
      double local8_5_m2695d0a4cfe6d45d = arg0_m2695d0a4cfe6d45d.getY(0.3333333333333333) - local5_3_m2695d0a4cfe6d45d.getY();
      double local10_6_m2695d0a4cfe6d45d = arg0_m2695d0a4cfe6d45d.getZ() - this.getZ();
      double local12_7_m2695d0a4cfe6d45d = Math.sqrt(
         local6_4_m2695d0a4cfe6d45d * local6_4_m2695d0a4cfe6d45d + local10_6_m2695d0a4cfe6d45d * local10_6_m2695d0a4cfe6d45d
      );
      if (this.level() instanceof ServerLevel local14_8_m2695d0a4cfe6d45d) {
         Projectile.spawnProjectileUsingShoot(
            local5_3_m2695d0a4cfe6d45d,
            local14_8_m2695d0a4cfe6d45d,
            local4_2_m2695d0a4cfe6d45d,
            local6_4_m2695d0a4cfe6d45d,
            local8_5_m2695d0a4cfe6d45d + local12_7_m2695d0a4cfe6d45d * 0.2F,
            local10_6_m2695d0a4cfe6d45d,
            1.6F,
            14 - local14_8_m2695d0a4cfe6d45d.getDifficulty().getId() * 4
         );
      }

      this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.ILLUSIONER_AMBIENT;
   }

   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m6224a8e922f01e32,
      DifficultyInstance arg1_m6224a8e922f01e32,
      EntitySpawnReason arg2_m6224a8e922f01e32,
      @Nullable SpawnGroupData arg3_m6224a8e922f01e32
   ) {
      this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
      return super.finalizeSpawn(arg0_m6224a8e922f01e32, arg1_m6224a8e922f01e32, arg2_m6224a8e922f01e32, arg3_m6224a8e922f01e32);
   }

   class IllusionerBlindnessSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
      private int lastTargetId;

      @Override
      public void start() {
         super.start();
         LivingEntity var1 = Illusioner.this.getTarget();
         if (var1 != null) {
            this.lastTargetId = var1.getId();
         }
      }

      @Override
      protected int getCastingInterval() {
         return 180;
      }

      @Override
      protected int getCastingTime() {
         return 20;
      }

      @Override
      protected SoundEvent getSpellPrepareSound() {
         return SoundEvents.ILLUSIONER_PREPARE_BLINDNESS;
      }

      @Override
      protected void performSpellCasting() {
         Illusioner.this.getTarget().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400), Illusioner.this);
      }

      @Override
      protected SpellcasterIllager.IllagerSpell getSpell() {
         return SpellcasterIllager.IllagerSpell.BLINDNESS;
      }

      @Override
      public boolean canUse() {
         if (!super.canUse()) {
            return false;
         } else if (Illusioner.this.getTarget() == null) {
            return false;
         } else {
            return Illusioner.this.getTarget().getId() == this.lastTargetId
               ? false
               : Illusioner.this.level().getCurrentDifficultyAt(Illusioner.this.blockPosition()).isHarderThan(Difficulty.NORMAL.ordinal());
         }
      }
   }

   class IllusionerMirrorSpellGoal extends SpellcasterIllager.SpellcasterUseSpellGoal {
      @Override
      protected int getCastingInterval() {
         return 340;
      }

      @Override
      protected SpellcasterIllager.IllagerSpell getSpell() {
         return SpellcasterIllager.IllagerSpell.DISAPPEAR;
      }

      @Override
      protected void performSpellCasting() {
         Illusioner.this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200));
      }

      @Override
      public boolean canUse() {
         return !super.canUse() ? false : !Illusioner.this.hasEffect(MobEffects.INVISIBILITY);
      }

      @Nullable
      @Override
      protected SoundEvent getSpellPrepareSound() {
         return SoundEvents.ILLUSIONER_PREPARE_MIRROR;
      }

      @Override
      protected int getCastingTime() {
         return 20;
      }
   }
}

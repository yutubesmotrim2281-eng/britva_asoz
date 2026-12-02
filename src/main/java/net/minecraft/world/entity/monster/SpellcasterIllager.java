package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

public abstract class SpellcasterIllager extends AbstractIllager {
   private static final EntityDataAccessor<Byte> DATA_SPELL_CASTING_ID = SynchedEntityData.defineId(SpellcasterIllager.class, EntityDataSerializers.BYTE);
   protected int spellCastingTickCount;
   private SpellcasterIllager.IllagerSpell currentSpell = SpellcasterIllager.IllagerSpell.NONE;

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide && this.isCastingSpell()) {
         SpellcasterIllager.IllagerSpell local1_1_mce95cbaafef6da4e = this.getCurrentSpell();
         float local2_2_mce95cbaafef6da4e = (float)local1_1_mce95cbaafef6da4e.spellColor[0];
         float local3_3_mce95cbaafef6da4e = (float)local1_1_mce95cbaafef6da4e.spellColor[1];
         float local4_4_mce95cbaafef6da4e = (float)local1_1_mce95cbaafef6da4e.spellColor[2];
         float local5_5_mce95cbaafef6da4e = this.yBodyRot * (float) (Math.PI / 180.0) + Mth.cos(this.tickCount * 0.6662F) * 0.25F;
         float local6_6_mce95cbaafef6da4e = Mth.cos(local5_5_mce95cbaafef6da4e);
         float local7_7_mce95cbaafef6da4e = Mth.sin(local5_5_mce95cbaafef6da4e);
         double local8_8_mce95cbaafef6da4e = 0.6 * this.getScale();
         double local10_9_mce95cbaafef6da4e = 1.8 * this.getScale();
         this.level()
            .addParticle(
               ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, local2_2_mce95cbaafef6da4e, local3_3_mce95cbaafef6da4e, local4_4_mce95cbaafef6da4e),
               this.getX() + local6_6_mce95cbaafef6da4e * local8_8_mce95cbaafef6da4e,
               this.getY() + local10_9_mce95cbaafef6da4e,
               this.getZ() + local7_7_mce95cbaafef6da4e * local8_8_mce95cbaafef6da4e,
               0.0,
               0.0,
               0.0
            );
         this.level()
            .addParticle(
               ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, local2_2_mce95cbaafef6da4e, local3_3_mce95cbaafef6da4e, local4_4_mce95cbaafef6da4e),
               this.getX() - local6_6_mce95cbaafef6da4e * local8_8_mce95cbaafef6da4e,
               this.getY() + local10_9_mce95cbaafef6da4e,
               this.getZ() - local7_7_mce95cbaafef6da4e * local8_8_mce95cbaafef6da4e,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m9b287bd7a8c0c1ae) {
      super.addAdditionalSaveData(arg0_m9b287bd7a8c0c1ae);
      arg0_m9b287bd7a8c0c1ae.putInt("SpellTicks", this.spellCastingTickCount);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m032029ded2ad17d6) {
      super.defineSynchedData(arg0_m032029ded2ad17d6);
      arg0_m032029ded2ad17d6.define(DATA_SPELL_CASTING_ID, (byte)0);
   }

   protected SpellcasterIllager.IllagerSpell getCurrentSpell() {
      return !this.level().isClientSide ? this.currentSpell : SpellcasterIllager.IllagerSpell.byId(this.entityData.get(DATA_SPELL_CASTING_ID));
   }

   protected SpellcasterIllager(EntityType<? extends SpellcasterIllager> arg0_m42ed7ade1aaa975d, Level arg1_m42ed7ade1aaa975d) {
      super(arg0_m42ed7ade1aaa975d, arg1_m42ed7ade1aaa975d);
   }

   public void setIsCastingSpell(SpellcasterIllager.IllagerSpell arg0_m827733a717deef3d) {
      this.currentSpell = arg0_m827733a717deef3d;
      this.entityData.set(DATA_SPELL_CASTING_ID, (byte)arg0_m827733a717deef3d.id);
   }

   protected int getSpellCastingTime() {
      return this.spellCastingTickCount;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m3ca506e25e442398) {
      super.readAdditionalSaveData(arg0_m3ca506e25e442398);
      this.spellCastingTickCount = arg0_m3ca506e25e442398.getInt("SpellTicks");
   }

   @Override
   public AbstractIllager.IllagerArmPose getArmPose() {
      if (this.isCastingSpell()) {
         return AbstractIllager.IllagerArmPose.SPELLCASTING;
      } else {
         return this.isCelebrating() ? AbstractIllager.IllagerArmPose.CELEBRATING : AbstractIllager.IllagerArmPose.CROSSED;
      }
   }

   protected abstract SoundEvent getCastingSoundEvent();

   @Override
   protected void customServerAiStep(ServerLevel arg0_m66b6c0ef15172b1b) {
      super.customServerAiStep(arg0_m66b6c0ef15172b1b);
      if (this.spellCastingTickCount > 0) {
         this.spellCastingTickCount--;
      }
   }

   public boolean isCastingSpell() {
      return this.level().isClientSide ? this.entityData.get(DATA_SPELL_CASTING_ID) > 0 : this.spellCastingTickCount > 0;
   }

   protected enum IllagerSpell {
      NONE(0, 0.0, 0.0, 0.0),
      SUMMON_VEX(1, 0.7, 0.7, 0.8),
      FANGS(2, 0.4, 0.3, 0.35),
      WOLOLO(3, 0.7, 0.5, 0.2),
      DISAPPEAR(4, 0.3, 0.3, 0.8),
      BLINDNESS(5, 0.1, 0.1, 0.2);

      private static final IntFunction<SpellcasterIllager.IllagerSpell> BY_ID = ByIdMap.continuous(
         arg0_m96789820a45820c5 -> arg0_m96789820a45820c5.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      final int id;
      final double[] spellColor;

      IllagerSpell(int arg2_mabd416af56a9c7a6, double arg3_mabd416af56a9c7a6, double arg4_mabd416af56a9c7a6, double arg5_mabd416af56a9c7a6) {
         this.id = arg2_mabd416af56a9c7a6;
         this.spellColor = new double[]{arg3_mabd416af56a9c7a6, arg4_mabd416af56a9c7a6, arg5_mabd416af56a9c7a6};
      }

      public static SpellcasterIllager.IllagerSpell byId(int arg0_m6ef186138f7065bf) {
         return BY_ID.apply(arg0_m6ef186138f7065bf);
      }
   }

   protected class SpellcasterCastingSpellGoal extends Goal {
      public SpellcasterCastingSpellGoal() {
         this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
      }

      @Override
      public void stop() {
         super.stop();
         SpellcasterIllager.this.setIsCastingSpell(SpellcasterIllager.IllagerSpell.NONE);
      }

      @Override
      public void start() {
         super.start();
         SpellcasterIllager.this.navigation.stop();
      }

      @Override
      public boolean canUse() {
         return SpellcasterIllager.this.getSpellCastingTime() > 0;
      }

      @Override
      public void tick() {
         if (SpellcasterIllager.this.getTarget() != null) {
            SpellcasterIllager.this.getLookControl()
               .setLookAt(SpellcasterIllager.this.getTarget(), SpellcasterIllager.this.getMaxHeadYRot(), SpellcasterIllager.this.getMaxHeadXRot());
         }
      }
   }

   protected abstract class SpellcasterUseSpellGoal extends Goal {
      protected int attackWarmupDelay;
      protected int nextAttackTickCount;

      protected int getCastWarmupTime() {
         return 20;
      }

      @Override
      public boolean canContinueToUse() {
         LivingEntity var1 = SpellcasterIllager.this.getTarget();
         return var1 != null && var1.isAlive() && this.attackWarmupDelay > 0;
      }

      @Override
      public void start() {
         this.attackWarmupDelay = this.adjustedTickDelay(this.getCastWarmupTime());
         SpellcasterIllager.this.spellCastingTickCount = this.getCastingTime();
         this.nextAttackTickCount = SpellcasterIllager.this.tickCount + this.getCastingInterval();
         SoundEvent var1 = this.getSpellPrepareSound();
         if (var1 != null) {
            SpellcasterIllager.this.playSound(var1, 1.0F, 1.0F);
         }

         SpellcasterIllager.this.setIsCastingSpell(this.getSpell());
      }

      @Override
      public boolean canUse() {
         LivingEntity var1 = SpellcasterIllager.this.getTarget();
         if (var1 != null && var1.isAlive()) {
            return SpellcasterIllager.this.isCastingSpell() ? false : SpellcasterIllager.this.tickCount >= this.nextAttackTickCount;
         } else {
            return false;
         }
      }

      protected abstract int getCastingInterval();

      @Nullable
      protected abstract SoundEvent getSpellPrepareSound();

      protected abstract void performSpellCasting();

      protected abstract int getCastingTime();

      @Override
      public void tick() {
         this.attackWarmupDelay--;
         if (this.attackWarmupDelay == 0) {
            this.performSpellCasting();
            SpellcasterIllager.this.playSound(SpellcasterIllager.this.getCastingSoundEvent(), 1.0F, 1.0F);
         }
      }

      protected abstract SpellcasterIllager.IllagerSpell getSpell();
   }
}

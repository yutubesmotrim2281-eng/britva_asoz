package net.minecraft.world.entity.monster.piglin;

import com.google.common.annotations.VisibleForTesting;
import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class AbstractPiglin extends Monster {
   protected static final EntityDataAccessor<Boolean> DATA_IMMUNE_TO_ZOMBIFICATION = SynchedEntityData.defineId(
      AbstractPiglin.class, EntityDataSerializers.BOOLEAN
   );
   public static final int CONVERSION_TIME = 300;
   protected int timeInOverworld;

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m2e9b748253f47a8c) {
      super.readAdditionalSaveData(arg0_m2e9b748253f47a8c);
      this.setImmuneToZombification(arg0_m2e9b748253f47a8c.getBoolean("IsImmuneToZombification"));
      this.timeInOverworld = arg0_m2e9b748253f47a8c.getInt("TimeInOverworld");
   }

   protected abstract void playConvertedSound();

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.getTargetFromBrain();
   }

   @Override
   protected void customServerAiStep(ServerLevel arg0_me9800487738bd60a) {
      super.customServerAiStep(arg0_me9800487738bd60a);
      if (this.isConverting()) {
         this.timeInOverworld++;
      } else {
         this.timeInOverworld = 0;
      }

      if (this.timeInOverworld > 300) {
         this.playConvertedSound();
         this.finishConversion(arg0_me9800487738bd60a);
      }
   }

   @Override
   public void playAmbientSound() {
      if (PiglinAi.isIdle(this)) {
         super.playAmbientSound();
      }
   }

   public boolean isConverting() {
      return !this.level().dimensionType().piglinSafe() && !this.isImmuneToZombification() && !this.isNoAi();
   }

   public abstract PiglinArmPose getArmPose();

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m043649211d594797) {
      super.defineSynchedData(arg0_m043649211d594797);
      arg0_m043649211d594797.define(DATA_IMMUNE_TO_ZOMBIFICATION, false);
   }

   protected void finishConversion(ServerLevel arg0_maa0aa27ed953e7d7) {
      this.convertTo(
         EntityType.ZOMBIFIED_PIGLIN,
         ConversionParams.single(this, true, true),
         arg0_me3da9745891a8b6b -> arg0_me3da9745891a8b6b.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0))
      );
   }

   private void applyOpenDoorsAbility() {
      if (GoalUtils.hasGroundPathNavigation(this)) {
         ((GroundPathNavigation)this.getNavigation()).setCanOpenDoors(true);
      }
   }

   public void setImmuneToZombification(boolean arg0_m96a1efc32aef9727) {
      this.getEntityData().set(DATA_IMMUNE_TO_ZOMBIFICATION, arg0_m96a1efc32aef9727);
   }

   @VisibleForTesting
   public void setTimeInOverworld(int arg0_m0f35cbded82b0e3f) {
      this.timeInOverworld = arg0_m0f35cbded82b0e3f;
   }

   public boolean isAdult() {
      return !this.isBaby();
   }

   @Override
   protected void sendDebugPackets() {
      super.sendDebugPackets();
      DebugPackets.sendEntityBrain(this);
   }

   protected boolean isHoldingMeleeWeapon() {
      return this.getMainHandItem().has(DataComponents.TOOL);
   }

   public AbstractPiglin(EntityType<? extends AbstractPiglin> arg0_me642dbc5a52b216c, Level arg1_me642dbc5a52b216c) {
      super(arg0_me642dbc5a52b216c, arg1_me642dbc5a52b216c);
      this.setCanPickUpLoot(true);
      this.applyOpenDoorsAbility();
      this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0F);
      this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0F);
   }

   protected boolean isImmuneToZombification() {
      return this.getEntityData().get(DATA_IMMUNE_TO_ZOMBIFICATION);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m0004d7f1961f95cc) {
      super.addAdditionalSaveData(arg0_m0004d7f1961f95cc);
      if (this.isImmuneToZombification()) {
         arg0_m0004d7f1961f95cc.putBoolean("IsImmuneToZombification", true);
      }

      arg0_m0004d7f1961f95cc.putInt("TimeInOverworld", this.timeInOverworld);
   }

   protected abstract boolean canHunt();
}

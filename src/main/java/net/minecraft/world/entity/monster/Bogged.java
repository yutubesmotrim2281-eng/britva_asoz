package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class Bogged extends AbstractSkeleton implements Shearable {
   private static final int HARD_ATTACK_INTERVAL = 50;
   private static final int NORMAL_ATTACK_INTERVAL = 70;
   private static final EntityDataAccessor<Boolean> DATA_SHEARED = SynchedEntityData.defineId(Bogged.class, EntityDataSerializers.BOOLEAN);
   public static final String SHEARED_TAG_NAME = "sheared";

   @Override
   protected AbstractArrow getArrow(ItemStack arg0_m023d7165029c3bb1, float arg1_m023d7165029c3bb1, @Nullable ItemStack arg2_m023d7165029c3bb1) {
      AbstractArrow local4_1_m023d7165029c3bb1 = super.getArrow(arg0_m023d7165029c3bb1, arg1_m023d7165029c3bb1, arg2_m023d7165029c3bb1);
      if (local4_1_m023d7165029c3bb1 instanceof Arrow local5_2_m023d7165029c3bb1) {
         local5_2_m023d7165029c3bb1.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
      }

      return local4_1_m023d7165029c3bb1;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 16.0);
   }

   public void setSheared(boolean arg0_maa487fb1057bc78e) {
      this.entityData.set(DATA_SHEARED, arg0_maa487fb1057bc78e);
   }

   private void spawnShearedMushrooms(ServerLevel arg0_m4484751df78d9571, ItemStack arg1_m4484751df78d9571) {
      this.dropFromShearingLootTable(
         arg0_m4484751df78d9571,
         BuiltInLootTables.BOGGED_SHEAR,
         arg1_m4484751df78d9571,
         (arg0_m03206c2d9ce1bcdf, arg1_m03206c2d9ce1bcdf) -> this.spawnAtLocation(arg0_m03206c2d9ce1bcdf, arg1_m03206c2d9ce1bcdf, (float)this.getBbHeight())
      );
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m383e558cdfa7e232) {
      super.defineSynchedData(arg0_m383e558cdfa7e232);
      arg0_m383e558cdfa7e232.define(DATA_SHEARED, false);
   }

   public boolean isSheared() {
      return this.entityData.get(DATA_SHEARED);
   }

   @Override
   protected int getHardAttackInterval() {
      return 50;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.BOGGED_DEATH;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mc05b016498d83370) {
      super.readAdditionalSaveData(arg0_mc05b016498d83370);
      this.setSheared(arg0_mc05b016498d83370.getBoolean("sheared"));
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.BOGGED_AMBIENT;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mf060532cf42dc365) {
      super.addAdditionalSaveData(arg0_mf060532cf42dc365);
      arg0_mf060532cf42dc365.putBoolean("sheared", this.isSheared());
   }

   @Override
   public boolean readyForShearing() {
      return !this.isSheared() && this.isAlive();
   }

   @Override
   protected SoundEvent getStepSound() {
      return SoundEvents.BOGGED_STEP;
   }

   public Bogged(EntityType<? extends Bogged> arg0_me5578ae83a3bf01c, Level arg1_me5578ae83a3bf01c) {
      super(arg0_me5578ae83a3bf01c, arg1_me5578ae83a3bf01c);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m36ac5198eec28b9d) {
      return SoundEvents.BOGGED_HURT;
   }

   @Override
   protected int getAttackInterval() {
      return 70;
   }

   @Override
   protected InteractionResult mobInteract(Player arg0_m730894e1632bc5dc, InteractionHand arg1_m730894e1632bc5dc) {
      ItemStack local3_1_m730894e1632bc5dc = arg0_m730894e1632bc5dc.getItemInHand(arg1_m730894e1632bc5dc);
      if (local3_1_m730894e1632bc5dc.is(Items.SHEARS) && this.readyForShearing()) {
         if (this.level() instanceof ServerLevel local4_2_m730894e1632bc5dc) {
            this.shear(local4_2_m730894e1632bc5dc, SoundSource.PLAYERS, local3_1_m730894e1632bc5dc);
            this.gameEvent(GameEvent.SHEAR, arg0_m730894e1632bc5dc);
            local3_1_m730894e1632bc5dc.hurtAndBreak(1, arg0_m730894e1632bc5dc, getSlotForHand(arg1_m730894e1632bc5dc));
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(arg0_m730894e1632bc5dc, arg1_m730894e1632bc5dc);
      }
   }

   @Override
   public void shear(ServerLevel arg0_m784a9042a59d6344, SoundSource arg1_m784a9042a59d6344, ItemStack arg2_m784a9042a59d6344) {
      arg0_m784a9042a59d6344.playSound(null, this, SoundEvents.BOGGED_SHEAR, arg1_m784a9042a59d6344, 1.0F, 1.0F);
      this.spawnShearedMushrooms(arg0_m784a9042a59d6344, arg2_m784a9042a59d6344);
      this.setSheared(true);
   }
}

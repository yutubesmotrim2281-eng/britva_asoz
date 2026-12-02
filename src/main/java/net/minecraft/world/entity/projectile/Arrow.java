package net.minecraft.world.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

public class Arrow extends AbstractArrow {
   private static final int EXPOSED_POTION_DECAY_TIME = 600;
   private static final int NO_EFFECT_COLOR = -1;
   private static final EntityDataAccessor<Integer> ID_EFFECT_COLOR = SynchedEntityData.defineId(Arrow.class, EntityDataSerializers.INT);
   private static final byte EVENT_POTION_PUFF = 0;

   public Arrow(
      Level arg0_mf386f0f47f7ca45a,
      double arg1_mf386f0f47f7ca45a,
      double arg2_mf386f0f47f7ca45a,
      double arg3_mf386f0f47f7ca45a,
      ItemStack arg4_mf386f0f47f7ca45a,
      @Nullable ItemStack arg5_mf386f0f47f7ca45a
   ) {
      super(
         EntityType.ARROW,
         arg1_mf386f0f47f7ca45a,
         arg2_mf386f0f47f7ca45a,
         arg3_mf386f0f47f7ca45a,
         arg0_mf386f0f47f7ca45a,
         arg4_mf386f0f47f7ca45a,
         arg5_mf386f0f47f7ca45a
      );
      this.updateColor();
   }

   @Override
   protected void doPostHurtEffects(LivingEntity arg0_m299e3e4f69daa9af) {
      super.doPostHurtEffects(arg0_m299e3e4f69daa9af);
      Entity local2_1_m299e3e4f69daa9af = this.getEffectSource();
      PotionContents local3_2_m299e3e4f69daa9af = this.getPotionContents();
      if (local3_2_m299e3e4f69daa9af.potion().isPresent()) {
         for (MobEffectInstance local5_4_m299e3e4f69daa9af : local3_2_m299e3e4f69daa9af.potion().get().value().getEffects()) {
            arg0_m299e3e4f69daa9af.addEffect(
               new MobEffectInstance(
                  local5_4_m299e3e4f69daa9af.getEffect(),
                  Math.max(local5_4_m299e3e4f69daa9af.mapDuration(arg0_m73cbc6ccb42993a6 -> arg0_m73cbc6ccb42993a6 / 8), 1),
                  local5_4_m299e3e4f69daa9af.getAmplifier(),
                  local5_4_m299e3e4f69daa9af.isAmbient(),
                  local5_4_m299e3e4f69daa9af.isVisible()
               ),
               local2_1_m299e3e4f69daa9af
            );
         }
      }

      for (MobEffectInstance local5_8_m299e3e4f69daa9af : local3_2_m299e3e4f69daa9af.customEffects()) {
         arg0_m299e3e4f69daa9af.addEffect(local5_8_m299e3e4f69daa9af, local2_1_m299e3e4f69daa9af);
      }
   }

   public void addEffect(MobEffectInstance arg0_m3e1bde71e26a459f) {
      this.setPotionContents(this.getPotionContents().withEffectAdded(arg0_m3e1bde71e26a459f));
   }

   @Override
   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.ARROW);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (this.isInGround()) {
            if (this.inGroundTime % 5 == 0) {
               this.makeParticle(1);
            }
         } else {
            this.makeParticle(2);
         }
      } else if (this.isInGround() && this.inGroundTime != 0 && !this.getPotionContents().equals(PotionContents.EMPTY) && this.inGroundTime >= 600) {
         this.level().broadcastEntityEvent(this, (byte)0);
         this.setPickupItemStack(new ItemStack(Items.ARROW));
      }
   }

   public int getColor() {
      return this.entityData.get(ID_EFFECT_COLOR);
   }

   @Override
   public void handleEntityEvent(byte arg0_m68e531c109f60045) {
      if (arg0_m68e531c109f60045 == 0) {
         int local2_1_m68e531c109f60045 = this.getColor();
         if (local2_1_m68e531c109f60045 != -1) {
            float local3_2_m68e531c109f60045 = (local2_1_m68e531c109f60045 >> 16 & 0xFF) / 255.0F;
            float local4_3_m68e531c109f60045 = (local2_1_m68e531c109f60045 >> 8 & 0xFF) / 255.0F;
            float local5_4_m68e531c109f60045 = (local2_1_m68e531c109f60045 >> 0 & 0xFF) / 255.0F;

            for (int local6_5_m68e531c109f60045 = 0; local6_5_m68e531c109f60045 < 20; local6_5_m68e531c109f60045++) {
               this.level()
                  .addParticle(
                     ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, local3_2_m68e531c109f60045, local4_3_m68e531c109f60045, local5_4_m68e531c109f60045),
                     this.getRandomX(0.5),
                     this.getRandomY(),
                     this.getRandomZ(0.5),
                     0.0,
                     0.0,
                     0.0
                  );
            }
         }
      } else {
         super.handleEntityEvent(arg0_m68e531c109f60045);
      }
   }

   private void updateColor() {
      PotionContents local1_1_mf85ba3e1eb2697e5 = this.getPotionContents();
      this.entityData.set(ID_EFFECT_COLOR, local1_1_mf85ba3e1eb2697e5.equals(PotionContents.EMPTY) ? -1 : local1_1_mf85ba3e1eb2697e5.getColor());
   }

   private PotionContents getPotionContents() {
      return this.getPickupItemStackOrigin().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
   }

   private void makeParticle(int arg0_ma92957958593dd7f) {
      int local2_1_ma92957958593dd7f = this.getColor();
      if (local2_1_ma92957958593dd7f != -1 && arg0_ma92957958593dd7f > 0) {
         for (int local3_2_ma92957958593dd7f = 0; local3_2_ma92957958593dd7f < arg0_ma92957958593dd7f; local3_2_ma92957958593dd7f++) {
            this.level()
               .addParticle(
                  ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, local2_1_ma92957958593dd7f),
                  this.getRandomX(0.5),
                  this.getRandomY(),
                  this.getRandomZ(0.5),
                  0.0,
                  0.0,
                  0.0
               );
         }
      }
   }

   @Override
   protected void setPickupItemStack(ItemStack arg0_m93d6ab2c9b61a1db) {
      super.setPickupItemStack(arg0_m93d6ab2c9b61a1db);
      this.updateColor();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_md006ba32310d2ced) {
      super.defineSynchedData(arg0_md006ba32310d2ced);
      arg0_md006ba32310d2ced.define(ID_EFFECT_COLOR, -1);
   }

   public Arrow(EntityType<? extends Arrow> arg0_mce258fbfaca25120, Level arg1_mce258fbfaca25120) {
      super(arg0_mce258fbfaca25120, arg1_mce258fbfaca25120);
   }

   private void setPotionContents(PotionContents arg0_mdc0ee385fec5e051) {
      this.getPickupItemStackOrigin().set(DataComponents.POTION_CONTENTS, arg0_mdc0ee385fec5e051);
      this.updateColor();
   }

   public Arrow(Level arg0_m0b706d6229bc546e, LivingEntity arg1_m0b706d6229bc546e, ItemStack arg2_m0b706d6229bc546e, @Nullable ItemStack arg3_m0b706d6229bc546e) {
      super(EntityType.ARROW, arg1_m0b706d6229bc546e, arg0_m0b706d6229bc546e, arg2_m0b706d6229bc546e, arg3_m0b706d6229bc546e);
      this.updateColor();
   }
}

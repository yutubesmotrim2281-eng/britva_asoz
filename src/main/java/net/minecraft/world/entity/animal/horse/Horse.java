package net.minecraft.world.entity.animal.horse;

import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.VariantHolder;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;

public class Horse extends AbstractHorse implements VariantHolder<Variant> {
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(Horse.class, EntityDataSerializers.INT);
   private static final EntityDimensions BABY_DIMENSIONS = EntityType.HORSE
      .getDimensions()
      .withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0F, EntityType.HORSE.getHeight() + 0.125F, 0.0F))
      .scale(0.5F);

   public Markings getMarkings() {
      return Markings.byId((this.getTypeVariant() & 0xFF00) >> 8);
   }

   private int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mc5381399b28d8b43) {
      super.addAdditionalSaveData(arg0_mc5381399b28d8b43);
      arg0_mc5381399b28d8b43.putInt("Variant", this.getTypeVariant());
   }

   @Override
   protected void playGallopSound(SoundType arg0_m0cedacbd7ec11d7a) {
      super.playGallopSound(arg0_m0cedacbd7ec11d7a);
      if (this.random.nextInt(10) == 0) {
         this.playSound(SoundEvents.HORSE_BREATHE, arg0_m0cedacbd7ec11d7a.getVolume() * 0.6F, arg0_m0cedacbd7ec11d7a.getPitch());
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m8ef71f01e7fb5643) {
      return SoundEvents.HORSE_HURT;
   }

   @Override
   public boolean canUseSlot(EquipmentSlot arg0_ma9fc7a1038d49fa3) {
      return true;
   }

   @Override
   protected SoundEvent getAngrySound() {
      return SoundEvents.HORSE_ANGRY;
   }

   @Nullable
   @Override
   public AgeableMob getBreedOffspring(ServerLevel arg0_mb8f63aa8ec25e369, AgeableMob arg1_mb8f63aa8ec25e369) {
      if (arg1_mb8f63aa8ec25e369 instanceof Donkey) {
         Mule local3_1_mb8f63aa8ec25e369 = EntityType.MULE.create(arg0_mb8f63aa8ec25e369, EntitySpawnReason.BREEDING);
         if (local3_1_mb8f63aa8ec25e369 != null) {
            this.setOffspringAttributes(arg1_mb8f63aa8ec25e369, local3_1_mb8f63aa8ec25e369);
         }

         return local3_1_mb8f63aa8ec25e369;
      } else {
         Horse local3_4_mb8f63aa8ec25e369 = (Horse)arg1_mb8f63aa8ec25e369;
         Horse local4_5_mb8f63aa8ec25e369 = EntityType.HORSE.create(arg0_mb8f63aa8ec25e369, EntitySpawnReason.BREEDING);
         if (local4_5_mb8f63aa8ec25e369 != null) {
            int local5_6_mb8f63aa8ec25e369 = this.random.nextInt(9);
            Variant local6_7_mb8f63aa8ec25e369;
            if (local5_6_mb8f63aa8ec25e369 < 4) {
               local6_7_mb8f63aa8ec25e369 = this.getVariant();
            } else if (local5_6_mb8f63aa8ec25e369 < 8) {
               local6_7_mb8f63aa8ec25e369 = local3_4_mb8f63aa8ec25e369.getVariant();
            } else {
               local6_7_mb8f63aa8ec25e369 = Util.getRandom(Variant.values(), this.random);
            }

            int local7_12_mb8f63aa8ec25e369 = this.random.nextInt(5);
            Markings local8_13_mb8f63aa8ec25e369;
            if (local7_12_mb8f63aa8ec25e369 < 2) {
               local8_13_mb8f63aa8ec25e369 = this.getMarkings();
            } else if (local7_12_mb8f63aa8ec25e369 < 4) {
               local8_13_mb8f63aa8ec25e369 = local3_4_mb8f63aa8ec25e369.getMarkings();
            } else {
               local8_13_mb8f63aa8ec25e369 = Util.getRandom(Markings.values(), this.random);
            }

            local4_5_mb8f63aa8ec25e369.setVariantAndMarkings(local6_7_mb8f63aa8ec25e369, local8_13_mb8f63aa8ec25e369);
            this.setOffspringAttributes(arg1_mb8f63aa8ec25e369, local4_5_mb8f63aa8ec25e369);
         }

         return local4_5_mb8f63aa8ec25e369;
      }
   }

   @Override
   protected void hurtArmor(DamageSource arg0_m224cb804cfcd5797, float arg1_m224cb804cfcd5797) {
      this.doHurtEquipment(arg0_m224cb804cfcd5797, arg1_m224cb804cfcd5797, EquipmentSlot.BODY);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m41ed49c063f174fc) {
      super.readAdditionalSaveData(arg0_m41ed49c063f174fc);
      this.setTypeVariant(arg0_m41ed49c063f174fc.getInt("Variant"));
   }

   @Override
   public EntityDimensions getDefaultDimensions(Pose arg0_m3bc72768172e6bf4) {
      return this.isBaby() ? BABY_DIMENSIONS : super.getDefaultDimensions(arg0_m3bc72768172e6bf4);
   }

   private void setTypeVariant(int arg0_m0222398c6c743810) {
      this.entityData.set(DATA_ID_TYPE_VARIANT, arg0_m0222398c6c743810);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mdf11adf24c7c9db6) {
      super.defineSynchedData(arg0_mdf11adf24c7c9db6);
      arg0_mdf11adf24c7c9db6.define(DATA_ID_TYPE_VARIANT, 0);
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.HORSE_DEATH;
   }

   @Override
   protected void randomizeAttributes(RandomSource arg0_m1423340f82dfa3a1) {
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(generateMaxHealth(arg0_m1423340f82dfa3a1::nextInt));
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(generateSpeed(arg0_m1423340f82dfa3a1::nextDouble));
      this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(generateJumpStrength(arg0_m1423340f82dfa3a1::nextDouble));
   }

   @Nullable
   @Override
   protected SoundEvent getEatingSound() {
      return SoundEvents.HORSE_EAT;
   }

   public void setVariant(Variant arg0_m216fda4da06b3650) {
      this.setTypeVariant(arg0_m216fda4da06b3650.getId() & 0xFF | this.getTypeVariant() & -256);
   }

   public Horse(EntityType<? extends Horse> arg0_mef112f400316c9ce, Level arg1_mef112f400316c9ce) {
      super(arg0_mef112f400316c9ce, arg1_mef112f400316c9ce);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m859a186c92c7ce94,
      DifficultyInstance arg1_m859a186c92c7ce94,
      EntitySpawnReason arg2_m859a186c92c7ce94,
      @Nullable SpawnGroupData arg3_m859a186c92c7ce94
   ) {
      RandomSource local5_1_m859a186c92c7ce94 = arg0_m859a186c92c7ce94.getRandom();
      Variant local6_2_m859a186c92c7ce94;
      if (arg3_m859a186c92c7ce94 instanceof Horse.HorseGroupData) {
         local6_2_m859a186c92c7ce94 = ((Horse.HorseGroupData)arg3_m859a186c92c7ce94).variant;
      } else {
         local6_2_m859a186c92c7ce94 = Util.getRandom(Variant.values(), local5_1_m859a186c92c7ce94);
         arg3_m859a186c92c7ce94 = new Horse.HorseGroupData(local6_2_m859a186c92c7ce94);
      }

      this.setVariantAndMarkings(local6_2_m859a186c92c7ce94, Util.getRandom(Markings.values(), local5_1_m859a186c92c7ce94));
      return super.finalizeSpawn(arg0_m859a186c92c7ce94, arg1_m859a186c92c7ce94, arg2_m859a186c92c7ce94, arg3_m859a186c92c7ce94);
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.HORSE_AMBIENT;
   }

   private void setVariantAndMarkings(Variant arg0_mf626823619e0a9b7, Markings arg1_mf626823619e0a9b7) {
      this.setTypeVariant(arg0_mf626823619e0a9b7.getId() & 0xFF | arg1_mf626823619e0a9b7.getId() << 8 & 0xFF00);
   }

   public Variant getVariant() {
      return Variant.byId(this.getTypeVariant() & 0xFF);
   }

   @Override
   public InteractionResult mobInteract(Player arg0_me60a63e179489617, InteractionHand arg1_me60a63e179489617) {
      boolean local3_3_me60a63e179489617 = !this.isBaby() && this.isTamed() && arg0_me60a63e179489617.isSecondaryUseActive();
      if (!this.isVehicle() && !local3_3_me60a63e179489617) {
         ItemStack local4_4_me60a63e179489617 = arg0_me60a63e179489617.getItemInHand(arg1_me60a63e179489617);
         if (!local4_4_me60a63e179489617.isEmpty()) {
            if (this.isFood(local4_4_me60a63e179489617)) {
               return this.fedFood(arg0_me60a63e179489617, local4_4_me60a63e179489617);
            }

            if (!this.isTamed()) {
               this.makeMad();
               return InteractionResult.SUCCESS;
            }
         }

         return super.mobInteract(arg0_me60a63e179489617, arg1_me60a63e179489617);
      } else {
         return super.mobInteract(arg0_me60a63e179489617, arg1_me60a63e179489617);
      }
   }

   @Override
   public boolean canMate(Animal arg0_macaa4c1c4cc7cad8) {
      if (arg0_macaa4c1c4cc7cad8 == this) {
         return false;
      } else {
         return !(arg0_macaa4c1c4cc7cad8 instanceof Donkey) && !(arg0_macaa4c1c4cc7cad8 instanceof Horse)
            ? false
            : this.canParent() && ((AbstractHorse)arg0_macaa4c1c4cc7cad8).canParent();
      }
   }

   public static class HorseGroupData extends AgeableMob.AgeableMobGroupData {
      public final Variant variant;

      public HorseGroupData(Variant var1) {
         super(true);
         this.variant = var1;
      }
   }
}

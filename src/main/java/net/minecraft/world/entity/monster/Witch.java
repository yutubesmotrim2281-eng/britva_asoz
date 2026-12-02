package net.minecraft.world.entity.monster;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableWitchTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestHealableRaiderTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class Witch extends Raider implements RangedAttackMob {
   private static final ResourceLocation SPEED_MODIFIER_DRINKING_ID = ResourceLocation.withDefaultNamespace("drinking");
   private static final AttributeModifier SPEED_MODIFIER_DRINKING = new AttributeModifier(
      SPEED_MODIFIER_DRINKING_ID, -0.25, AttributeModifier.Operation.ADD_VALUE
   );
   private static final EntityDataAccessor<Boolean> DATA_USING_ITEM = SynchedEntityData.defineId(Witch.class, EntityDataSerializers.BOOLEAN);
   private int usingTime;
   private NearestHealableRaiderTargetGoal<Raider> healRaidersGoal;
   private NearestAttackableWitchTargetGoal<Player> attackPlayersGoal;

   @Override
   public void handleEntityEvent(byte arg0_mdfbb760851c3ff93) {
      if (arg0_mdfbb760851c3ff93 == 15) {
         for (int local2_1_mdfbb760851c3ff93 = 0; local2_1_mdfbb760851c3ff93 < this.random.nextInt(35) + 10; local2_1_mdfbb760851c3ff93++) {
            this.level()
               .addParticle(
                  ParticleTypes.WITCH,
                  this.getX() + this.random.nextGaussian() * 0.13F,
                  this.getBoundingBox().maxY + 0.5 + this.random.nextGaussian() * 0.13F,
                  this.getZ() + this.random.nextGaussian() * 0.13F,
                  0.0,
                  0.0,
                  0.0
               );
         }
      } else {
         super.handleEntityEvent(arg0_mdfbb760851c3ff93);
      }
   }

   @Override
   public void applyRaidBuffs(ServerLevel arg0_m7b8cb166392456ef, int arg1_m7b8cb166392456ef, boolean arg2_m7b8cb166392456ef) {
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.MOVEMENT_SPEED, 0.25);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource arg0_m7f534df25e3c8c8d) {
      return SoundEvents.WITCH_HURT;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6bfeae9fdc882f1c) {
      super.defineSynchedData(arg0_m6bfeae9fdc882f1c);
      arg0_m6bfeae9fdc882f1c.define(DATA_USING_ITEM, false);
   }

   @Override
   public void aiStep() {
      if (!this.level().isClientSide && this.isAlive()) {
         this.healRaidersGoal.decrementCooldown();
         if (this.healRaidersGoal.getCooldown() <= 0) {
            this.attackPlayersGoal.setCanAttack(true);
         } else {
            this.attackPlayersGoal.setCanAttack(false);
         }

         if (this.isDrinkingPotion()) {
            if (this.usingTime-- <= 0) {
               this.setUsingItem(false);
               ItemStack local1_3_m5f3055c96aed0074 = this.getMainHandItem();
               this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
               PotionContents local2_4_m5f3055c96aed0074 = local1_3_m5f3055c96aed0074.get(DataComponents.POTION_CONTENTS);
               if (local1_3_m5f3055c96aed0074.is(Items.POTION) && local2_4_m5f3055c96aed0074 != null) {
                  local2_4_m5f3055c96aed0074.forEachEffect(this::addEffect);
               }

               this.gameEvent(GameEvent.DRINK);
               this.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED_MODIFIER_DRINKING.id());
            }
         } else {
            Holder<Potion> local1_8_m5f3055c96aed0074 = null;
            if (this.random.nextFloat() < 0.15F && this.isEyeInFluid(FluidTags.WATER) && !this.hasEffect(MobEffects.WATER_BREATHING)) {
               local1_8_m5f3055c96aed0074 = Potions.WATER_BREATHING;
            } else if (this.random.nextFloat() < 0.15F
               && (this.isOnFire() || this.getLastDamageSource() != null && this.getLastDamageSource().is(DamageTypeTags.IS_FIRE))
               && !this.hasEffect(MobEffects.FIRE_RESISTANCE)) {
               local1_8_m5f3055c96aed0074 = Potions.FIRE_RESISTANCE;
            } else if (this.random.nextFloat() < 0.05F && this.getHealth() < this.getMaxHealth()) {
               local1_8_m5f3055c96aed0074 = Potions.HEALING;
            } else if (this.random.nextFloat() < 0.5F
               && this.getTarget() != null
               && !this.hasEffect(MobEffects.MOVEMENT_SPEED)
               && this.getTarget().distanceToSqr(this) > 121.0) {
               local1_8_m5f3055c96aed0074 = Potions.SWIFTNESS;
            }

            if (local1_8_m5f3055c96aed0074 != null) {
               this.setItemSlot(EquipmentSlot.MAINHAND, PotionContents.createItemStack(Items.POTION, local1_8_m5f3055c96aed0074));
               this.usingTime = this.getMainHandItem().getUseDuration(this);
               this.setUsingItem(true);
               if (!this.isSilent()) {
                  this.level()
                     .playSound(
                        null,
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        SoundEvents.WITCH_DRINK,
                        this.getSoundSource(),
                        1.0F,
                        0.8F + this.random.nextFloat() * 0.4F
                     );
               }

               AttributeInstance local2_15_m5f3055c96aed0074 = this.getAttribute(Attributes.MOVEMENT_SPEED);
               local2_15_m5f3055c96aed0074.removeModifier(SPEED_MODIFIER_DRINKING_ID);
               local2_15_m5f3055c96aed0074.addTransientModifier(SPEED_MODIFIER_DRINKING);
            }
         }

         if (this.random.nextFloat() < 7.5E-4F) {
            this.level().broadcastEntityEvent(this, (byte)15);
         }
      }

      super.aiStep();
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SoundEvents.WITCH_AMBIENT;
   }

   @Override
   protected void registerGoals() {
      super.registerGoals();
      this.healRaidersGoal = new NearestHealableRaiderTargetGoal<>(
         this,
         Raider.class,
         true,
         (arg0_mc0e90d5c35d7a07e, arg1_mc0e90d5c35d7a07e) -> this.hasActiveRaid() && arg0_mc0e90d5c35d7a07e.getType() != EntityType.WITCH
      );
      this.attackPlayersGoal = new NearestAttackableWitchTargetGoal<>(this, Player.class, 10, true, false, null);
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 60, 10.0F));
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class));
      this.targetSelector.addGoal(2, this.healRaidersGoal);
      this.targetSelector.addGoal(3, this.attackPlayersGoal);
   }

   @Override
   public boolean canBeLeader() {
      return false;
   }

   @Override
   public void performRangedAttack(LivingEntity arg0_m565246a0f837c260, float arg1_m565246a0f837c260) {
      if (!this.isDrinkingPotion()) {
         Vec3 local3_1_m565246a0f837c260 = arg0_m565246a0f837c260.getDeltaMovement();
         double local4_2_m565246a0f837c260 = arg0_m565246a0f837c260.getX() + local3_1_m565246a0f837c260.x - this.getX();
         double local6_3_m565246a0f837c260 = arg0_m565246a0f837c260.getEyeY() - 1.1F - this.getY();
         double local8_4_m565246a0f837c260 = arg0_m565246a0f837c260.getZ() + local3_1_m565246a0f837c260.z - this.getZ();
         double local10_5_m565246a0f837c260 = Math.sqrt(
            local4_2_m565246a0f837c260 * local4_2_m565246a0f837c260 + local8_4_m565246a0f837c260 * local8_4_m565246a0f837c260
         );
         Holder<Potion> local12_6_m565246a0f837c260 = Potions.HARMING;
         if (arg0_m565246a0f837c260 instanceof Raider) {
            if (arg0_m565246a0f837c260.getHealth() <= 4.0F) {
               local12_6_m565246a0f837c260 = Potions.HEALING;
            } else {
               local12_6_m565246a0f837c260 = Potions.REGENERATION;
            }

            this.setTarget(null);
         } else if (local10_5_m565246a0f837c260 >= 8.0 && !arg0_m565246a0f837c260.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            local12_6_m565246a0f837c260 = Potions.SLOWNESS;
         } else if (arg0_m565246a0f837c260.getHealth() >= 8.0F && !arg0_m565246a0f837c260.hasEffect(MobEffects.POISON)) {
            local12_6_m565246a0f837c260 = Potions.POISON;
         } else if (local10_5_m565246a0f837c260 <= 3.0 && !arg0_m565246a0f837c260.hasEffect(MobEffects.WEAKNESS) && this.random.nextFloat() < 0.25F) {
            local12_6_m565246a0f837c260 = Potions.WEAKNESS;
         }

         if (this.level() instanceof ServerLevel local13_13_m565246a0f837c260) {
            ItemStack local14_14_m565246a0f837c260 = PotionContents.createItemStack(Items.SPLASH_POTION, local12_6_m565246a0f837c260);
            Projectile.spawnProjectileUsingShoot(
               ThrownPotion::new,
               local13_13_m565246a0f837c260,
               local14_14_m565246a0f837c260,
               this,
               local4_2_m565246a0f837c260,
               local6_3_m565246a0f837c260 + local10_5_m565246a0f837c260 * 0.2,
               local8_4_m565246a0f837c260,
               0.75F,
               8.0F
            );
         }

         if (!this.isSilent()) {
            this.level()
               .playSound(
                  null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_THROW, this.getSoundSource(), 1.0F, 0.8F + this.random.nextFloat() * 0.4F
               );
         }
      }
   }

   public void setUsingItem(boolean arg0_m1bdb8cee3cf45684) {
      this.getEntityData().set(DATA_USING_ITEM, arg0_m1bdb8cee3cf45684);
   }

   @Override
   public SoundEvent getCelebrateSound() {
      return SoundEvents.WITCH_CELEBRATE;
   }

   @Override
   protected float getDamageAfterMagicAbsorb(DamageSource arg0_m651782720c87ffe4, float arg1_m651782720c87ffe4) {
      arg1_m651782720c87ffe4 = super.getDamageAfterMagicAbsorb(arg0_m651782720c87ffe4, arg1_m651782720c87ffe4);
      if (arg0_m651782720c87ffe4.getEntity() == this) {
         arg1_m651782720c87ffe4 = 0.0F;
      }

      if (arg0_m651782720c87ffe4.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
         arg1_m651782720c87ffe4 *= 0.15F;
      }

      return arg1_m651782720c87ffe4;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.WITCH_DEATH;
   }

   public Witch(EntityType<? extends Witch> arg0_m5040baaed1e9d4f1, Level arg1_m5040baaed1e9d4f1) {
      super(arg0_m5040baaed1e9d4f1, arg1_m5040baaed1e9d4f1);
   }

   public boolean isDrinkingPotion() {
      return this.getEntityData().get(DATA_USING_ITEM);
   }
}

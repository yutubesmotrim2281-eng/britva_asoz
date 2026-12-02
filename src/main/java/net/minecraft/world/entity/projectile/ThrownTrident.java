package net.minecraft.world.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownTrident extends AbstractArrow {
   private static final EntityDataAccessor<Byte> ID_LOYALTY = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Boolean> ID_FOIL = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BOOLEAN);
   private static final float WATER_INERTIA = 0.99F;
   private boolean dealtDamage;
   public int clientSideReturnTridentTickCount;

   @Override
   public boolean shouldRender(double arg0_maa5e82dd30262eb9, double arg1_maa5e82dd30262eb9, double arg2_maa5e82dd30262eb9) {
      return true;
   }

   @Override
   public void tick() {
      if (this.inGroundTime > 4) {
         this.dealtDamage = true;
      }

      Entity local1_2_m3355fb95a1c66b1b = this.getOwner();
      int local2_3_m3355fb95a1c66b1b = this.entityData.get(ID_LOYALTY);
      if (local2_3_m3355fb95a1c66b1b > 0 && (this.dealtDamage || this.isNoPhysics()) && local1_2_m3355fb95a1c66b1b != null) {
         if (!this.isAcceptibleReturnOwner()) {
            if (this.level() instanceof ServerLevel local3_5_m3355fb95a1c66b1b && this.pickup == AbstractArrow.Pickup.ALLOWED) {
               this.spawnAtLocation(local3_5_m3355fb95a1c66b1b, this.getPickupItem(), (float)0.1F);
            }

            this.discard();
         } else {
            if (!(local1_2_m3355fb95a1c66b1b instanceof Player)
               && this.position().distanceTo(local1_2_m3355fb95a1c66b1b.getEyePosition()) < local1_2_m3355fb95a1c66b1b.getBbWidth() + 1.0) {
               this.discard();
               return;
            }

            this.setNoPhysics(true);
            Vec3 local3_9_m3355fb95a1c66b1b = local1_2_m3355fb95a1c66b1b.getEyePosition().subtract(this.position());
            this.setPosRaw(this.getX(), this.getY() + local3_9_m3355fb95a1c66b1b.y * 0.015 * local2_3_m3355fb95a1c66b1b, this.getZ());
            double local4_10_m3355fb95a1c66b1b = 0.05 * local2_3_m3355fb95a1c66b1b;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(local3_9_m3355fb95a1c66b1b.normalize().scale(local4_10_m3355fb95a1c66b1b)));
            if (this.clientSideReturnTridentTickCount == 0) {
               this.playSound(SoundEvents.TRIDENT_RETURN, 10.0F, 1.0F);
            }

            this.clientSideReturnTridentTickCount++;
         }
      }

      super.tick();
   }

   @Nullable
   @Override
   protected EntityHitResult findHitEntity(Vec3 arg0_m892482b7b6949e60, Vec3 arg1_m892482b7b6949e60) {
      return this.dealtDamage ? null : super.findHitEntity(arg0_m892482b7b6949e60, arg1_m892482b7b6949e60);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m5eae03d7672700a7) {
      super.addAdditionalSaveData(arg0_m5eae03d7672700a7);
      arg0_m5eae03d7672700a7.putBoolean("DealtDamage", this.dealtDamage);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_md9421570c4b1665c) {
      Entity local2_1_md9421570c4b1665c = arg0_md9421570c4b1665c.getEntity();
      float local3_2_md9421570c4b1665c = 8.0F;
      Entity local4_3_md9421570c4b1665c = this.getOwner();
      DamageSource local5_6_md9421570c4b1665c = this.damageSources().trident(this, local4_3_md9421570c4b1665c == null ? this : local4_3_md9421570c4b1665c);
      if (this.level() instanceof ServerLevel local6_7_md9421570c4b1665c) {
         local3_2_md9421570c4b1665c = EnchantmentHelper.modifyDamage(
            local6_7_md9421570c4b1665c, this.getWeaponItem(), local2_1_md9421570c4b1665c, local5_6_md9421570c4b1665c, local3_2_md9421570c4b1665c
         );
      }

      this.dealtDamage = true;
      if (local2_1_md9421570c4b1665c.hurtOrSimulate(local5_6_md9421570c4b1665c, local3_2_md9421570c4b1665c)) {
         if (local2_1_md9421570c4b1665c.getType() == EntityType.ENDERMAN) {
            return;
         }

         if (this.level() instanceof ServerLevel local6_10_md9421570c4b1665c) {
            EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(
               local6_10_md9421570c4b1665c,
               local2_1_md9421570c4b1665c,
               local5_6_md9421570c4b1665c,
               this.getWeaponItem(),
               arg1_me469d8da59186db4 -> this.kill(local6_10_md9421570c4b1665c)
            );
         }

         if (local2_1_md9421570c4b1665c instanceof LivingEntity local6_12_md9421570c4b1665c) {
            this.doKnockback(local6_12_md9421570c4b1665c, local5_6_md9421570c4b1665c);
            this.doPostHurtEffects(local6_12_md9421570c4b1665c);
         }
      }

      this.deflect(ProjectileDeflection.REVERSE, local2_1_md9421570c4b1665c, this.getOwner(), false);
      this.setDeltaMovement(this.getDeltaMovement().multiply(0.02, 0.2, 0.02));
      this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);
   }

   @Override
   public ItemStack getWeaponItem() {
      return this.getPickupItemStackOrigin();
   }

   @Override
   protected float getWaterInertia() {
      return 0.99F;
   }

   @Override
   public void playerTouch(Player arg0_m4a88f2eeceae94e1) {
      if (this.ownedBy(arg0_m4a88f2eeceae94e1) || this.getOwner() == null) {
         super.playerTouch(arg0_m4a88f2eeceae94e1);
      }
   }

   @Override
   protected ItemStack getDefaultPickupItem() {
      return new ItemStack(Items.TRIDENT);
   }

   private byte getLoyaltyFromItem(ItemStack arg0_m0eb49aead6e3f12c) {
      return this.level() instanceof ServerLevel local2_1_m0eb49aead6e3f12c
         ? (byte)Mth.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(local2_1_m0eb49aead6e3f12c, arg0_m0eb49aead6e3f12c, this), 0, 127)
         : 0;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_mbc14bbb0ba6389e3) {
      super.defineSynchedData(arg0_mbc14bbb0ba6389e3);
      arg0_mbc14bbb0ba6389e3.define(ID_LOYALTY, (byte)0);
      arg0_mbc14bbb0ba6389e3.define(ID_FOIL, false);
   }

   @Override
   protected boolean tryPickup(Player arg0_m8767caa489837166) {
      return super.tryPickup(arg0_m8767caa489837166)
         || this.isNoPhysics() && this.ownedBy(arg0_m8767caa489837166) && arg0_m8767caa489837166.getInventory().add(this.getPickupItem());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_mf34338d3bfcdb2ac) {
      super.readAdditionalSaveData(arg0_mf34338d3bfcdb2ac);
      this.dealtDamage = arg0_mf34338d3bfcdb2ac.getBoolean("DealtDamage");
      this.entityData.set(ID_LOYALTY, this.getLoyaltyFromItem(this.getPickupItemStackOrigin()));
   }

   private boolean isAcceptibleReturnOwner() {
      Entity local1_1_m883184d2b0b97e79 = this.getOwner();
      return local1_1_m883184d2b0b97e79 != null && local1_1_m883184d2b0b97e79.isAlive()
         ? !(local1_1_m883184d2b0b97e79 instanceof ServerPlayer) || !local1_1_m883184d2b0b97e79.isSpectator()
         : false;
   }

   public boolean isFoil() {
      return this.entityData.get(ID_FOIL);
   }

   @Override
   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return SoundEvents.TRIDENT_HIT_GROUND;
   }

   public ThrownTrident(Level arg0_mad155385420eba59, LivingEntity arg1_mad155385420eba59, ItemStack arg2_mad155385420eba59) {
      super(EntityType.TRIDENT, arg1_mad155385420eba59, arg0_mad155385420eba59, arg2_mad155385420eba59, null);
      this.entityData.set(ID_LOYALTY, this.getLoyaltyFromItem(arg2_mad155385420eba59));
      this.entityData.set(ID_FOIL, arg2_mad155385420eba59.hasFoil());
   }

   @Override
   public void tickDespawn() {
      int local1_1_mcdf2d0b415f8205d = this.entityData.get(ID_LOYALTY);
      if (this.pickup != AbstractArrow.Pickup.ALLOWED || local1_1_mcdf2d0b415f8205d <= 0) {
         super.tickDespawn();
      }
   }

   public ThrownTrident(EntityType<? extends ThrownTrident> arg0_m4d389d0cca29db13, Level arg1_m4d389d0cca29db13) {
      super(arg0_m4d389d0cca29db13, arg1_m4d389d0cca29db13);
   }

   @Override
   protected void hitBlockEnchantmentEffects(ServerLevel arg0_m2130e52ed63fb0b4, BlockHitResult arg1_m2130e52ed63fb0b4, ItemStack arg2_m2130e52ed63fb0b4) {
      Vec3 local4_1_m2130e52ed63fb0b4 = arg1_m2130e52ed63fb0b4.getBlockPos().clampLocationWithin(arg1_m2130e52ed63fb0b4.getLocation());
      EnchantmentHelper.onHitBlock(
         arg0_m2130e52ed63fb0b4,
         arg2_m2130e52ed63fb0b4,
         this.getOwner() instanceof LivingEntity local5_2_m2130e52ed63fb0b4 ? local5_2_m2130e52ed63fb0b4 : null,
         this,
         null,
         local4_1_m2130e52ed63fb0b4,
         arg0_m2130e52ed63fb0b4.getBlockState(arg1_m2130e52ed63fb0b4.getBlockPos()),
         arg1_md5bf3e77c07699e6 -> this.kill(arg0_m2130e52ed63fb0b4)
      );
   }

   public ThrownTrident(
      Level arg0_me05aef70e429bfbd,
      double arg1_me05aef70e429bfbd,
      double arg2_me05aef70e429bfbd,
      double arg3_me05aef70e429bfbd,
      ItemStack arg4_me05aef70e429bfbd
   ) {
      super(
         EntityType.TRIDENT,
         arg1_me05aef70e429bfbd,
         arg2_me05aef70e429bfbd,
         arg3_me05aef70e429bfbd,
         arg0_me05aef70e429bfbd,
         arg4_me05aef70e429bfbd,
         arg4_me05aef70e429bfbd
      );
      this.entityData.set(ID_LOYALTY, this.getLoyaltyFromItem(arg4_me05aef70e429bfbd));
      this.entityData.set(ID_FOIL, arg4_me05aef70e429bfbd.hasFoil());
   }
}

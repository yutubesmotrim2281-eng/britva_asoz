package net.minecraft.world.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WitherSkull extends AbstractHurtingProjectile {
   private static final EntityDataAccessor<Boolean> DATA_DANGEROUS = SynchedEntityData.defineId(WitherSkull.class, EntityDataSerializers.BOOLEAN);

   public boolean isDangerous() {
      return this.entityData.get(DATA_DANGEROUS);
   }

   public WitherSkull(Level arg0_m7c32d04e22b5eca0, LivingEntity arg1_m7c32d04e22b5eca0, Vec3 arg2_m7c32d04e22b5eca0) {
      super(EntityType.WITHER_SKULL, arg1_m7c32d04e22b5eca0, arg2_m7c32d04e22b5eca0, arg0_m7c32d04e22b5eca0);
   }

   @Override
   public float getBlockExplosionResistance(
      Explosion arg0_m19b98078b755758e,
      BlockGetter arg1_m19b98078b755758e,
      BlockPos arg2_m19b98078b755758e,
      BlockState arg3_m19b98078b755758e,
      FluidState arg4_m19b98078b755758e,
      float arg5_m19b98078b755758e
   ) {
      return this.isDangerous() && WitherBoss.canDestroy(arg3_m19b98078b755758e) ? Math.min(0.8F, arg5_m19b98078b755758e) : arg5_m19b98078b755758e;
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m08f60659165d79f6) {
      super.readAdditionalSaveData(arg0_m08f60659165d79f6);
      this.setDangerous(arg0_m08f60659165d79f6.getBoolean("dangerous"));
   }

   @Override
   public boolean isOnFire() {
      return false;
   }

   public WitherSkull(EntityType<? extends WitherSkull> arg0_m87b092ce78c87efc, Level arg1_m87b092ce78c87efc) {
      super(arg0_m87b092ce78c87efc, arg1_m87b092ce78c87efc);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_mf21448acf13880fd) {
      super.addAdditionalSaveData(arg0_mf21448acf13880fd);
      arg0_mf21448acf13880fd.putBoolean("dangerous", this.isDangerous());
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_m765d08c82a30b66d) {
      super.onHitEntity(arg0_m765d08c82a30b66d);
      if (this.level() instanceof ServerLevel local2_1_m765d08c82a30b66d) {
         Entity local3_2_m765d08c82a30b66d = arg0_m765d08c82a30b66d.getEntity();
         boolean local4_5_m765d08c82a30b66d;
         if (this.getOwner() instanceof LivingEntity local5_3_m765d08c82a30b66d) {
            DamageSource local6_4_m765d08c82a30b66d = this.damageSources().witherSkull(this, local5_3_m765d08c82a30b66d);
            local4_5_m765d08c82a30b66d = local3_2_m765d08c82a30b66d.hurtServer(local2_1_m765d08c82a30b66d, local6_4_m765d08c82a30b66d, 8.0F);
            if (local4_5_m765d08c82a30b66d) {
               if (local3_2_m765d08c82a30b66d.isAlive()) {
                  EnchantmentHelper.doPostAttackEffects(local2_1_m765d08c82a30b66d, local3_2_m765d08c82a30b66d, local6_4_m765d08c82a30b66d);
               } else {
                  local5_3_m765d08c82a30b66d.heal(5.0F);
               }
            }
         } else {
            local4_5_m765d08c82a30b66d = local3_2_m765d08c82a30b66d.hurtServer(local2_1_m765d08c82a30b66d, this.damageSources().magic(), 5.0F);
         }

         if (local4_5_m765d08c82a30b66d && local3_2_m765d08c82a30b66d instanceof LivingEntity local5_10_m765d08c82a30b66d) {
            int local6_11_m765d08c82a30b66d = 0;
            if (this.level().getDifficulty() == Difficulty.NORMAL) {
               local6_11_m765d08c82a30b66d = 10;
            } else if (this.level().getDifficulty() == Difficulty.HARD) {
               local6_11_m765d08c82a30b66d = 40;
            }

            if (local6_11_m765d08c82a30b66d > 0) {
               local5_10_m765d08c82a30b66d.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * local6_11_m765d08c82a30b66d, 1), this.getEffectSource());
            }
         }
      }
   }

   @Override
   protected boolean shouldBurn() {
      return false;
   }

   public void setDangerous(boolean arg0_m7a9389fe43ec5d30) {
      this.entityData.set(DATA_DANGEROUS, arg0_m7a9389fe43ec5d30);
   }

   @Override
   protected float getInertia() {
      return this.isDangerous() ? 0.73F : super.getInertia();
   }

   @Override
   protected void onHit(HitResult arg0_m27cfa7fd7d238a7b) {
      super.onHit(arg0_m27cfa7fd7d238a7b);
      if (!this.level().isClientSide) {
         this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.0F, false, Level.ExplosionInteraction.MOB);
         this.discard();
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m36f3975eb3338bb2) {
      arg0_m36f3975eb3338bb2.define(DATA_DANGEROUS, false);
   }
}

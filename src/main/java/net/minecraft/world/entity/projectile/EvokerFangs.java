package net.minecraft.world.entity.projectile;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

public class EvokerFangs extends Entity implements TraceableEntity {
   public static final int ATTACK_DURATION = 20;
   public static final int LIFE_OFFSET = 2;
   public static final int ATTACK_TRIGGER_TICKS = 14;
   private int warmupDelayTicks;
   private boolean sentSpikeEvent;
   private int lifeTicks = 22;
   private boolean clientSideAttackStarted;
   @Nullable
   private LivingEntity owner;
   @Nullable
   private UUID ownerUUID;

   @Override
   public boolean hurtServer(ServerLevel arg0_m2c3ee8d49280f520, DamageSource arg1_m2c3ee8d49280f520, float arg2_m2c3ee8d49280f520) {
      return false;
   }

   private void dealDamageTo(LivingEntity arg0_m446507da2e28fa47) {
      LivingEntity local2_1_m446507da2e28fa47 = this.getOwner();
      if (arg0_m446507da2e28fa47.isAlive() && !arg0_m446507da2e28fa47.isInvulnerable() && arg0_m446507da2e28fa47 != local2_1_m446507da2e28fa47) {
         if (local2_1_m446507da2e28fa47 == null) {
            arg0_m446507da2e28fa47.hurt(this.damageSources().magic(), 6.0F);
         } else {
            if (local2_1_m446507da2e28fa47.isAlliedTo(arg0_m446507da2e28fa47)) {
               return;
            }

            DamageSource local3_4_m446507da2e28fa47 = this.damageSources().indirectMagic(this, local2_1_m446507da2e28fa47);
            if (this.level() instanceof ServerLevel local4_5_m446507da2e28fa47
               && arg0_m446507da2e28fa47.hurtServer(local4_5_m446507da2e28fa47, local3_4_m446507da2e28fa47, 6.0F)) {
               EnchantmentHelper.doPostAttackEffects(local4_5_m446507da2e28fa47, arg0_m446507da2e28fa47, local3_4_m446507da2e28fa47);
            }
         }
      }
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel) {
         Entity local1_1_md38636ea14a1f2e5 = ((ServerLevel)this.level()).getEntity(this.ownerUUID);
         if (local1_1_md38636ea14a1f2e5 instanceof LivingEntity) {
            this.owner = (LivingEntity)local1_1_md38636ea14a1f2e5;
         }
      }

      return this.owner;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m04b2264e965ac167) {
      arg0_m04b2264e965ac167.putInt("Warmup", this.warmupDelayTicks);
      if (this.ownerUUID != null) {
         arg0_m04b2264e965ac167.putUUID("Owner", this.ownerUUID);
      }
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m14cb9e8fe91b0a15) {
      this.warmupDelayTicks = arg0_m14cb9e8fe91b0a15.getInt("Warmup");
      if (arg0_m14cb9e8fe91b0a15.hasUUID("Owner")) {
         this.ownerUUID = arg0_m14cb9e8fe91b0a15.getUUID("Owner");
      }
   }

   public EvokerFangs(EntityType<? extends EvokerFangs> arg0_m30552d214532fa2e, Level arg1_m30552d214532fa2e) {
      super(arg0_m30552d214532fa2e, arg1_m30552d214532fa2e);
   }

   public void setOwner(@Nullable LivingEntity arg0_mb86a67152ce4a7dc) {
      this.owner = arg0_mb86a67152ce4a7dc;
      this.ownerUUID = arg0_mb86a67152ce4a7dc == null ? null : arg0_mb86a67152ce4a7dc.getUUID();
   }

   public float getAnimationProgress(float arg0_m3fa1fb56480b84cb) {
      if (!this.clientSideAttackStarted) {
         return 0.0F;
      }

      int local2_2_m3fa1fb56480b84cb = this.lifeTicks - 2;
      return local2_2_m3fa1fb56480b84cb <= 0 ? 1.0F : 1.0F - (local2_2_m3fa1fb56480b84cb - arg0_m3fa1fb56480b84cb) / 20.0F;
   }

   public EvokerFangs(
      Level arg0_m4dbc6e40d969df2a,
      double arg1_m4dbc6e40d969df2a,
      double arg2_m4dbc6e40d969df2a,
      double arg3_m4dbc6e40d969df2a,
      float arg4_m4dbc6e40d969df2a,
      int arg5_m4dbc6e40d969df2a,
      LivingEntity arg6_m4dbc6e40d969df2a
   ) {
      this(EntityType.EVOKER_FANGS, arg0_m4dbc6e40d969df2a);
      this.warmupDelayTicks = arg5_m4dbc6e40d969df2a;
      this.setOwner(arg6_m4dbc6e40d969df2a);
      this.setYRot(arg4_m4dbc6e40d969df2a * (180.0F / (float)Math.PI));
      this.setPos(arg1_m4dbc6e40d969df2a, arg2_m4dbc6e40d969df2a, arg3_m4dbc6e40d969df2a);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         if (this.clientSideAttackStarted) {
            this.lifeTicks--;
            if (this.lifeTicks == 14) {
               for (int local1_1_md4fa58715732fa8b = 0; local1_1_md4fa58715732fa8b < 12; local1_1_md4fa58715732fa8b++) {
                  double local2_2_md4fa58715732fa8b = this.getX() + (this.random.nextDouble() * 2.0 - 1.0) * this.getBbWidth() * 0.5;
                  double local4_3_md4fa58715732fa8b = this.getY() + 0.05 + this.random.nextDouble();
                  double local6_4_md4fa58715732fa8b = this.getZ() + (this.random.nextDouble() * 2.0 - 1.0) * this.getBbWidth() * 0.5;
                  double local8_5_md4fa58715732fa8b = (this.random.nextDouble() * 2.0 - 1.0) * 0.3;
                  double local10_6_md4fa58715732fa8b = 0.3 + this.random.nextDouble() * 0.3;
                  double local12_7_md4fa58715732fa8b = (this.random.nextDouble() * 2.0 - 1.0) * 0.3;
                  this.level()
                     .addParticle(
                        ParticleTypes.CRIT,
                        local2_2_md4fa58715732fa8b,
                        local4_3_md4fa58715732fa8b + 1.0,
                        local6_4_md4fa58715732fa8b,
                        local8_5_md4fa58715732fa8b,
                        local10_6_md4fa58715732fa8b,
                        local12_7_md4fa58715732fa8b
                     );
               }
            }
         }
      } else if (--this.warmupDelayTicks < 0) {
         if (this.warmupDelayTicks == -8) {
            for (LivingEntity local2_12_md4fa58715732fa8b : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.2, 0.0, 0.2))) {
               this.dealDamageTo(local2_12_md4fa58715732fa8b);
            }
         }

         if (!this.sentSpikeEvent) {
            this.level().broadcastEntityEvent(this, (byte)4);
            this.sentSpikeEvent = true;
         }

         if (--this.lifeTicks < 0) {
            this.discard();
         }
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_me3b56ebc591d6271) {
   }

   @Override
   public void handleEntityEvent(byte arg0_m62d87947d2fa8cd2) {
      super.handleEntityEvent(arg0_m62d87947d2fa8cd2);
      if (arg0_m62d87947d2fa8cd2 == 4) {
         this.clientSideAttackStarted = true;
         if (!this.isSilent()) {
            this.level()
               .playLocalSound(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  SoundEvents.EVOKER_FANGS_ATTACK,
                  this.getSoundSource(),
                  1.0F,
                  this.random.nextFloat() * 0.2F + 0.85F,
                  false
               );
         }
      }
   }
}

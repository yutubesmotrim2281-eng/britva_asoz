package net.minecraft.world.entity.projectile;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class LlamaSpit extends Projectile {
   public LlamaSpit(EntityType<? extends LlamaSpit> arg0_m063d565b1282fe4b, Level arg1_m063d565b1282fe4b) {
      super(arg0_m063d565b1282fe4b, arg1_m063d565b1282fe4b);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_mdbb930b105806ffa) {
      super.onHitEntity(arg0_mdbb930b105806ffa);
      if (this.getOwner() instanceof LivingEntity local2_1_mdbb930b105806ffa) {
         Entity local3_2_mdbb930b105806ffa = arg0_mdbb930b105806ffa.getEntity();
         DamageSource local4_3_mdbb930b105806ffa = this.damageSources().spit(this, local2_1_mdbb930b105806ffa);
         if (this.level() instanceof ServerLevel local5_4_mdbb930b105806ffa
            && local3_2_mdbb930b105806ffa.hurtServer(local5_4_mdbb930b105806ffa, local4_3_mdbb930b105806ffa, 1.0F)) {
            EnchantmentHelper.doPostAttackEffects(local5_4_mdbb930b105806ffa, local3_2_mdbb930b105806ffa, local4_3_mdbb930b105806ffa);
         }
      }
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_m113523cae7516feb) {
      super.onHitBlock(arg0_m113523cae7516feb);
      if (!this.level().isClientSide) {
         this.discard();
      }
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_m5356fe47708972ce) {
      super.recreateFromPacket(arg0_m5356fe47708972ce);
      double local2_1_m5356fe47708972ce = arg0_m5356fe47708972ce.getXa();
      double local4_2_m5356fe47708972ce = arg0_m5356fe47708972ce.getYa();
      double local6_3_m5356fe47708972ce = arg0_m5356fe47708972ce.getZa();

      for (int local8_4_m5356fe47708972ce = 0; local8_4_m5356fe47708972ce < 7; local8_4_m5356fe47708972ce++) {
         double local9_5_m5356fe47708972ce = 0.4 + 0.1 * local8_4_m5356fe47708972ce;
         this.level()
            .addParticle(
               ParticleTypes.SPIT,
               this.getX(),
               this.getY(),
               this.getZ(),
               local2_1_m5356fe47708972ce * local9_5_m5356fe47708972ce,
               local4_2_m5356fe47708972ce,
               local6_3_m5356fe47708972ce * local9_5_m5356fe47708972ce
            );
      }

      this.setDeltaMovement(local2_1_m5356fe47708972ce, local4_2_m5356fe47708972ce, local6_3_m5356fe47708972ce);
   }

   public LlamaSpit(Level arg0_mbeaa8e765204f9f2, Llama arg1_mbeaa8e765204f9f2) {
      this(EntityType.LLAMA_SPIT, arg0_mbeaa8e765204f9f2);
      this.setOwner(arg1_mbeaa8e765204f9f2);
      this.setPos(
         arg1_mbeaa8e765204f9f2.getX()
            - (arg1_mbeaa8e765204f9f2.getBbWidth() + 1.0F) * 0.5 * Mth.sin(arg1_mbeaa8e765204f9f2.yBodyRot * (float) (Math.PI / 180.0)),
         arg1_mbeaa8e765204f9f2.getEyeY() - 0.1F,
         arg1_mbeaa8e765204f9f2.getZ()
            + (arg1_mbeaa8e765204f9f2.getBbWidth() + 1.0F) * 0.5 * Mth.cos(arg1_mbeaa8e765204f9f2.yBodyRot * (float) (Math.PI / 180.0))
      );
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 local1_1_me7c59e0181436269 = this.getDeltaMovement();
      HitResult local2_2_me7c59e0181436269 = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
      this.hitTargetOrDeflectSelf(local2_2_me7c59e0181436269);
      double local3_3_me7c59e0181436269 = this.getX() + local1_1_me7c59e0181436269.x;
      double local5_4_me7c59e0181436269 = this.getY() + local1_1_me7c59e0181436269.y;
      double local7_5_me7c59e0181436269 = this.getZ() + local1_1_me7c59e0181436269.z;
      this.updateRotation();
      float local9_6_me7c59e0181436269 = 0.99F;
      if (this.level().getBlockStates(this.getBoundingBox()).noneMatch(BlockBehaviour.BlockStateBase::isAir)) {
         this.discard();
      } else if (this.isInWaterOrBubble()) {
         this.discard();
      } else {
         this.setDeltaMovement(local1_1_me7c59e0181436269.scale(0.99F));
         this.applyGravity();
         this.setPos(local3_3_me7c59e0181436269, local5_4_me7c59e0181436269, local7_5_me7c59e0181436269);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m420cc5e4f5f7ff6b) {
   }

   @Override
   protected double getDefaultGravity() {
      return 0.06;
   }
}

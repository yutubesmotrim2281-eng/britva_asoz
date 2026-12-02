package net.minecraft.world.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SmallFireball extends Fireball {
   public SmallFireball(EntityType<? extends SmallFireball> arg0_m2c4a3827ec1035cf, Level arg1_m2c4a3827ec1035cf) {
      super(arg0_m2c4a3827ec1035cf, arg1_m2c4a3827ec1035cf);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_mcb0f2d95b53d1eae) {
      super.onHitEntity(arg0_mcb0f2d95b53d1eae);
      if (this.level() instanceof ServerLevel local2_1_mcb0f2d95b53d1eae) {
         Entity local3_2_mcb0f2d95b53d1eae = arg0_mcb0f2d95b53d1eae.getEntity();
         Entity local4_3_mcb0f2d95b53d1eae = this.getOwner();
         int local5_4_mcb0f2d95b53d1eae = local3_2_mcb0f2d95b53d1eae.getRemainingFireTicks();
         local3_2_mcb0f2d95b53d1eae.igniteForSeconds(5.0F);
         DamageSource local6_5_mcb0f2d95b53d1eae = this.damageSources().fireball(this, local4_3_mcb0f2d95b53d1eae);
         if (!local3_2_mcb0f2d95b53d1eae.hurtServer(local2_1_mcb0f2d95b53d1eae, local6_5_mcb0f2d95b53d1eae, 5.0F)) {
            local3_2_mcb0f2d95b53d1eae.setRemainingFireTicks(local5_4_mcb0f2d95b53d1eae);
         } else {
            EnchantmentHelper.doPostAttackEffects(local2_1_mcb0f2d95b53d1eae, local3_2_mcb0f2d95b53d1eae, local6_5_mcb0f2d95b53d1eae);
         }
      }
   }

   @Override
   protected void onHitBlock(BlockHitResult arg0_mc3e8b02088dc8872) {
      super.onHitBlock(arg0_mc3e8b02088dc8872);
      if (this.level() instanceof ServerLevel local2_1_mc3e8b02088dc8872) {
         Entity local3_2_mc3e8b02088dc8872 = this.getOwner();
         if (!(local3_2_mc3e8b02088dc8872 instanceof Mob) || local2_1_mc3e8b02088dc8872.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            BlockPos local4_4_mc3e8b02088dc8872 = arg0_mc3e8b02088dc8872.getBlockPos().relative(arg0_mc3e8b02088dc8872.getDirection());
            if (this.level().isEmptyBlock(local4_4_mc3e8b02088dc8872)) {
               this.level().setBlockAndUpdate(local4_4_mc3e8b02088dc8872, BaseFireBlock.getState(this.level(), local4_4_mc3e8b02088dc8872));
            }
         }
      }
   }

   @Override
   protected void onHit(HitResult arg0_m81d0310d9f725c7c) {
      super.onHit(arg0_m81d0310d9f725c7c);
      if (!this.level().isClientSide) {
         this.discard();
      }
   }

   public SmallFireball(
      Level arg0_m4b8cc8c83dabd559, double arg1_m4b8cc8c83dabd559, double arg2_m4b8cc8c83dabd559, double arg3_m4b8cc8c83dabd559, Vec3 arg4_m4b8cc8c83dabd559
   ) {
      super(EntityType.SMALL_FIREBALL, arg1_m4b8cc8c83dabd559, arg2_m4b8cc8c83dabd559, arg3_m4b8cc8c83dabd559, arg4_m4b8cc8c83dabd559, arg0_m4b8cc8c83dabd559);
   }

   public SmallFireball(Level arg0_m0a81fba85000f6b4, LivingEntity arg1_m0a81fba85000f6b4, Vec3 arg2_m0a81fba85000f6b4) {
      super(EntityType.SMALL_FIREBALL, arg1_m0a81fba85000f6b4, arg2_m0a81fba85000f6b4, arg0_m0a81fba85000f6b4);
   }
}

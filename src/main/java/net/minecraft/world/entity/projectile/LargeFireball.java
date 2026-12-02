package net.minecraft.world.entity.projectile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class LargeFireball extends Fireball {
   private int explosionPower = 1;

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_ma26fb3958bfaf0b2) {
      super.addAdditionalSaveData(arg0_ma26fb3958bfaf0b2);
      arg0_ma26fb3958bfaf0b2.putByte("ExplosionPower", (byte)this.explosionPower);
   }

   @Override
   protected void onHitEntity(EntityHitResult arg0_mae022bf88485aab3) {
      super.onHitEntity(arg0_mae022bf88485aab3);
      if (this.level() instanceof ServerLevel local2_1_mae022bf88485aab3) {
         Entity local3_2_mae022bf88485aab3 = arg0_mae022bf88485aab3.getEntity();
         Entity local4_3_mae022bf88485aab3 = this.getOwner();
         DamageSource local5_4_mae022bf88485aab3 = this.damageSources().fireball(this, local4_3_mae022bf88485aab3);
         local3_2_mae022bf88485aab3.hurtServer(local2_1_mae022bf88485aab3, local5_4_mae022bf88485aab3, 6.0F);
         EnchantmentHelper.doPostAttackEffects(local2_1_mae022bf88485aab3, local3_2_mae022bf88485aab3, local5_4_mae022bf88485aab3);
      }
   }

   public LargeFireball(EntityType<? extends LargeFireball> arg0_m8bace746cba517bc, Level arg1_m8bace746cba517bc) {
      super(arg0_m8bace746cba517bc, arg1_m8bace746cba517bc);
   }

   @Override
   protected void onHit(HitResult arg0_mca6a67498c1320fe) {
      super.onHit(arg0_mca6a67498c1320fe);
      if (this.level() instanceof ServerLevel local2_1_mca6a67498c1320fe) {
         boolean local3_2_mca6a67498c1320fe = local2_1_mca6a67498c1320fe.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
         this.level().explode(this, this.getX(), this.getY(), this.getZ(), this.explosionPower, local3_2_mca6a67498c1320fe, Level.ExplosionInteraction.MOB);
         this.discard();
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_m00635d0b4ee86682) {
      super.readAdditionalSaveData(arg0_m00635d0b4ee86682);
      if (arg0_m00635d0b4ee86682.contains("ExplosionPower", 99)) {
         this.explosionPower = arg0_m00635d0b4ee86682.getByte("ExplosionPower");
      }
   }

   public LargeFireball(Level arg0_mc213505a261ac3a5, LivingEntity arg1_mc213505a261ac3a5, Vec3 arg2_mc213505a261ac3a5, int arg3_mc213505a261ac3a5) {
      super(EntityType.FIREBALL, arg1_mc213505a261ac3a5, arg2_mc213505a261ac3a5, arg0_mc213505a261ac3a5);
      this.explosionPower = arg3_mc213505a261ac3a5;
   }
}

package net.minecraft.world.entity.monster.hoglin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

public interface HoglinBase {
   int ATTACK_ANIMATION_DURATION = 10;
   float PROBABILITY_OF_SPAWNING_AS_BABY = 0.2F;

   static void throwTarget(LivingEntity arg0_m2f1ec058d093cf7a, LivingEntity arg1_m2f1ec058d093cf7a) {
      double local2_1_m2f1ec058d093cf7a = arg0_m2f1ec058d093cf7a.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
      double local4_2_m2f1ec058d093cf7a = arg1_m2f1ec058d093cf7a.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
      double local6_3_m2f1ec058d093cf7a = local2_1_m2f1ec058d093cf7a - local4_2_m2f1ec058d093cf7a;
      if (!(local6_3_m2f1ec058d093cf7a <= 0.0)) {
         double local8_4_m2f1ec058d093cf7a = arg1_m2f1ec058d093cf7a.getX() - arg0_m2f1ec058d093cf7a.getX();
         double local10_5_m2f1ec058d093cf7a = arg1_m2f1ec058d093cf7a.getZ() - arg0_m2f1ec058d093cf7a.getZ();
         float local12_6_m2f1ec058d093cf7a = arg0_m2f1ec058d093cf7a.level().random.nextInt(21) - 10;
         double local13_7_m2f1ec058d093cf7a = local6_3_m2f1ec058d093cf7a * (arg0_m2f1ec058d093cf7a.level().random.nextFloat() * 0.5F + 0.2F);
         Vec3 local15_8_m2f1ec058d093cf7a = new Vec3(local8_4_m2f1ec058d093cf7a, 0.0, local10_5_m2f1ec058d093cf7a)
            .normalize()
            .scale(local13_7_m2f1ec058d093cf7a)
            .yRot(local12_6_m2f1ec058d093cf7a);
         double local16_9_m2f1ec058d093cf7a = local6_3_m2f1ec058d093cf7a * arg0_m2f1ec058d093cf7a.level().random.nextFloat() * 0.5;
         arg1_m2f1ec058d093cf7a.push(local15_8_m2f1ec058d093cf7a.x, local16_9_m2f1ec058d093cf7a, local15_8_m2f1ec058d093cf7a.z);
         arg1_m2f1ec058d093cf7a.hurtMarked = true;
      }
   }

   int getAttackAnimationRemainingTicks();

   static boolean hurtAndThrowTarget(ServerLevel arg0_md892f67d92733b60, LivingEntity arg1_md892f67d92733b60, LivingEntity arg2_md892f67d92733b60) {
      float local3_1_md892f67d92733b60 = (float)arg1_md892f67d92733b60.getAttributeValue(Attributes.ATTACK_DAMAGE);
      float local4_2_md892f67d92733b60;
      if (!arg1_md892f67d92733b60.isBaby() && (int)local3_1_md892f67d92733b60 > 0) {
         local4_2_md892f67d92733b60 = local3_1_md892f67d92733b60 / 2.0F + arg0_md892f67d92733b60.random.nextInt((int)local3_1_md892f67d92733b60);
      } else {
         local4_2_md892f67d92733b60 = local3_1_md892f67d92733b60;
      }

      DamageSource local5_5_md892f67d92733b60 = arg1_md892f67d92733b60.damageSources().mobAttack(arg1_md892f67d92733b60);
      boolean local6_6_md892f67d92733b60 = arg2_md892f67d92733b60.hurtServer(arg0_md892f67d92733b60, local5_5_md892f67d92733b60, local4_2_md892f67d92733b60);
      if (local6_6_md892f67d92733b60) {
         EnchantmentHelper.doPostAttackEffects(arg0_md892f67d92733b60, arg2_md892f67d92733b60, local5_5_md892f67d92733b60);
         if (!arg1_md892f67d92733b60.isBaby()) {
            throwTarget(arg1_md892f67d92733b60, arg2_md892f67d92733b60);
         }
      }

      return local6_6_md892f67d92733b60;
   }
}

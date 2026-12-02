package net.minecraft.world.damagesource;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class CombatRules {
   public static final float MAX_ARMOR = 20.0F;
   public static final float ARMOR_PROTECTION_DIVIDER = 25.0F;
   public static final float BASE_ARMOR_TOUGHNESS = 2.0F;
   public static final float MIN_ARMOR_RATIO = 0.2F;
   private static final int NUM_ARMOR_ITEMS = 4;

   public static float getDamageAfterAbsorb(
      LivingEntity arg0_mfa47d639d9ff055a,
      float arg1_mfa47d639d9ff055a,
      DamageSource arg2_mfa47d639d9ff055a,
      float arg3_mfa47d639d9ff055a,
      float arg4_mfa47d639d9ff055a
   ) {
      float local5_1_mfa47d639d9ff055a = 2.0F + arg4_mfa47d639d9ff055a / 4.0F;
      float local6_2_mfa47d639d9ff055a = Mth.clamp(
         arg3_mfa47d639d9ff055a - arg1_mfa47d639d9ff055a / local5_1_mfa47d639d9ff055a, arg3_mfa47d639d9ff055a * 0.2F, 20.0F
      );
      float local7_3_mfa47d639d9ff055a = local6_2_mfa47d639d9ff055a / 25.0F;
      ItemStack local8_4_mfa47d639d9ff055a = arg2_mfa47d639d9ff055a.getWeaponItem();
      float local9_6_mfa47d639d9ff055a;
      if (local8_4_mfa47d639d9ff055a != null && arg0_mfa47d639d9ff055a.level() instanceof ServerLevel local10_5_mfa47d639d9ff055a) {
         local9_6_mfa47d639d9ff055a = Mth.clamp(
            EnchantmentHelper.modifyArmorEffectiveness(
               local10_5_mfa47d639d9ff055a, local8_4_mfa47d639d9ff055a, arg0_mfa47d639d9ff055a, arg2_mfa47d639d9ff055a, local7_3_mfa47d639d9ff055a
            ),
            0.0F,
            1.0F
         );
      } else {
         local9_6_mfa47d639d9ff055a = local7_3_mfa47d639d9ff055a;
      }

      float local10_9_mfa47d639d9ff055a = 1.0F - local9_6_mfa47d639d9ff055a;
      return arg1_mfa47d639d9ff055a * local10_9_mfa47d639d9ff055a;
   }

   public static float getDamageAfterMagicAbsorb(float arg0_mb0440de91c7c7b21, float arg1_mb0440de91c7c7b21) {
      float local2_1_mb0440de91c7c7b21 = Mth.clamp(arg1_mb0440de91c7c7b21, 0.0F, 20.0F);
      return arg0_mb0440de91c7c7b21 * (1.0F - local2_1_mb0440de91c7c7b21 / 25.0F);
   }
}

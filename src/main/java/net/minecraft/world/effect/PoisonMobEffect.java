package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class PoisonMobEffect extends MobEffect {
   public static final int DAMAGE_INTERVAL = 25;

   protected PoisonMobEffect(MobEffectCategory arg0_m31fdef60677b906c, int arg1_m31fdef60677b906c) {
      super(arg0_m31fdef60677b906c, arg1_m31fdef60677b906c);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_m6df23310d9ac80b2, int arg1_m6df23310d9ac80b2) {
      int local3_1_m6df23310d9ac80b2 = 25 >> arg1_m6df23310d9ac80b2;
      return local3_1_m6df23310d9ac80b2 > 0 ? arg0_m6df23310d9ac80b2 % local3_1_m6df23310d9ac80b2 == 0 : true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel arg0_mcc17c002056e9722, LivingEntity arg1_mcc17c002056e9722, int arg2_mcc17c002056e9722) {
      if (arg1_mcc17c002056e9722.getHealth() > 1.0F) {
         arg1_mcc17c002056e9722.hurtServer(arg0_mcc17c002056e9722, arg1_mcc17c002056e9722.damageSources().magic(), 1.0F);
      }

      return true;
   }
}

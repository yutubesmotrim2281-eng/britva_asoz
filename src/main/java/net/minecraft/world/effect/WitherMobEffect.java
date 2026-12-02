package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class WitherMobEffect extends MobEffect {
   public static final int DAMAGE_INTERVAL = 40;

   @Override
   public boolean applyEffectTick(ServerLevel arg0_m7bb6c8252c0690b5, LivingEntity arg1_m7bb6c8252c0690b5, int arg2_m7bb6c8252c0690b5) {
      arg1_m7bb6c8252c0690b5.hurtServer(arg0_m7bb6c8252c0690b5, arg1_m7bb6c8252c0690b5.damageSources().wither(), 1.0F);
      return true;
   }

   protected WitherMobEffect(MobEffectCategory arg0_mdd47a1dac9f5e37d, int arg1_mdd47a1dac9f5e37d) {
      super(arg0_mdd47a1dac9f5e37d, arg1_mdd47a1dac9f5e37d);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_m31363648afa49c71, int arg1_m31363648afa49c71) {
      int local3_1_m31363648afa49c71 = 40 >> arg1_m31363648afa49c71;
      return local3_1_m31363648afa49c71 > 0 ? arg0_m31363648afa49c71 % local3_1_m31363648afa49c71 == 0 : true;
   }
}

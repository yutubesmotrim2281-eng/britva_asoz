package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

class RegenerationMobEffect extends MobEffect {
   @Override
   public boolean applyEffectTick(ServerLevel arg0_mce86aadcd858bff2, LivingEntity arg1_mce86aadcd858bff2, int arg2_mce86aadcd858bff2) {
      if (arg1_mce86aadcd858bff2.getHealth() < arg1_mce86aadcd858bff2.getMaxHealth()) {
         arg1_mce86aadcd858bff2.heal(1.0F);
      }

      return true;
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_m7a7b4a001c615e1d, int arg1_m7a7b4a001c615e1d) {
      int local3_1_m7a7b4a001c615e1d = 50 >> arg1_m7a7b4a001c615e1d;
      return local3_1_m7a7b4a001c615e1d > 0 ? arg0_m7a7b4a001c615e1d % local3_1_m7a7b4a001c615e1d == 0 : true;
   }

   protected RegenerationMobEffect(MobEffectCategory arg0_m8c54bb9fd69b533e, int arg1_m8c54bb9fd69b533e) {
      super(arg0_m8c54bb9fd69b533e, arg1_m8c54bb9fd69b533e);
   }
}

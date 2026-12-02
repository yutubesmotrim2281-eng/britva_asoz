package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

class SaturationMobEffect extends InstantenousMobEffect {
   protected SaturationMobEffect(MobEffectCategory arg0_m586f0109c510ba77, int arg1_m586f0109c510ba77) {
      super(arg0_m586f0109c510ba77, arg1_m586f0109c510ba77);
   }

   @Override
   public boolean applyEffectTick(ServerLevel arg0_m5ab55381f364bb35, LivingEntity arg1_m5ab55381f364bb35, int arg2_m5ab55381f364bb35) {
      if (arg1_m5ab55381f364bb35 instanceof Player local4_1_m5ab55381f364bb35) {
         local4_1_m5ab55381f364bb35.getFoodData().eat(arg2_m5ab55381f364bb35 + 1, 1.0F);
      }

      return true;
   }
}

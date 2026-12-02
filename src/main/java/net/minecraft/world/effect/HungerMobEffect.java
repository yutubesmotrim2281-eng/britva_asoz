package net.minecraft.world.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

class HungerMobEffect extends MobEffect {
   protected HungerMobEffect(MobEffectCategory arg0_mb9427d3e45a8be27, int arg1_mb9427d3e45a8be27) {
      super(arg0_mb9427d3e45a8be27, arg1_mb9427d3e45a8be27);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_m0e149c05f59b6075, int arg1_m0e149c05f59b6075) {
      return true;
   }

   @Override
   public boolean applyEffectTick(ServerLevel arg0_mc857cd0c019dc8e3, LivingEntity arg1_mc857cd0c019dc8e3, int arg2_mc857cd0c019dc8e3) {
      if (arg1_mc857cd0c019dc8e3 instanceof Player local4_1_mc857cd0c019dc8e3) {
         local4_1_mc857cd0c019dc8e3.causeFoodExhaustion(0.005F * (arg2_mc857cd0c019dc8e3 + 1));
      }

      return true;
   }
}

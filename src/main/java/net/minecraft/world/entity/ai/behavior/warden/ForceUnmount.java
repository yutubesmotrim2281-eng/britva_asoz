package net.minecraft.world.entity.ai.behavior.warden;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class ForceUnmount extends Behavior<LivingEntity> {
   public ForceUnmount() {
      super(ImmutableMap.of());
   }

   @Override
   protected boolean checkExtraStartConditions(ServerLevel arg0_mc698fbf0d2d0b29e, LivingEntity arg1_mc698fbf0d2d0b29e) {
      return arg1_mc698fbf0d2d0b29e.isPassenger();
   }

   @Override
   protected void start(ServerLevel arg0_m987be928f48a5b43, LivingEntity arg1_m987be928f48a5b43, long arg2_m987be928f48a5b43) {
      arg1_m987be928f48a5b43.unRide();
   }
}

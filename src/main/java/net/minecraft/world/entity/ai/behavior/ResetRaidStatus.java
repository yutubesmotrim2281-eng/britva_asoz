package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;

public class ResetRaidStatus {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m3ed14193b8c502c6 -> arg0_m3ed14193b8c502c6.point((arg0_m6ac9359e6b9b78cc, arg1_m6ac9359e6b9b78cc, arg2_m6ac9359e6b9b78cc) -> {
            if (arg0_m6ac9359e6b9b78cc.random.nextInt(20) != 0) {
               return false;
            }

            Brain<?> local4_2_m6ac9359e6b9b78cc = arg1_m6ac9359e6b9b78cc.getBrain();
            Raid local5_3_m6ac9359e6b9b78cc = arg0_m6ac9359e6b9b78cc.getRaidAt(arg1_m6ac9359e6b9b78cc.blockPosition());
            if (local5_3_m6ac9359e6b9b78cc == null || local5_3_m6ac9359e6b9b78cc.isStopped() || local5_3_m6ac9359e6b9b78cc.isLoss()) {
               local4_2_m6ac9359e6b9b78cc.setDefaultActivity(Activity.IDLE);
               local4_2_m6ac9359e6b9b78cc.updateActivityFromSchedule(arg0_m6ac9359e6b9b78cc.getDayTime(), arg0_m6ac9359e6b9b78cc.getGameTime());
            }

            return true;
         })
      );
   }
}

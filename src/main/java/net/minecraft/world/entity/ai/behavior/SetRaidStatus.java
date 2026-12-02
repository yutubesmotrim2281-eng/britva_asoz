package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.schedule.Activity;

public class SetRaidStatus {
   public static BehaviorControl<LivingEntity> create() {
      return BehaviorBuilder.create(
         arg0_m5d1a904e58f04597 -> arg0_m5d1a904e58f04597.point((arg0_m890f38bbb8544fe1, arg1_m890f38bbb8544fe1, arg2_m890f38bbb8544fe1) -> {
            if (arg0_m890f38bbb8544fe1.random.nextInt(20) != 0) {
               return false;
            }

            Brain<?> local4_2_m890f38bbb8544fe1 = arg1_m890f38bbb8544fe1.getBrain();
            Raid local5_3_m890f38bbb8544fe1 = arg0_m890f38bbb8544fe1.getRaidAt(arg1_m890f38bbb8544fe1.blockPosition());
            if (local5_3_m890f38bbb8544fe1 != null) {
               if (local5_3_m890f38bbb8544fe1.hasFirstWaveSpawned() && !local5_3_m890f38bbb8544fe1.isBetweenWaves()) {
                  local4_2_m890f38bbb8544fe1.setDefaultActivity(Activity.RAID);
                  local4_2_m890f38bbb8544fe1.setActiveActivityIfPossible(Activity.RAID);
               } else {
                  local4_2_m890f38bbb8544fe1.setDefaultActivity(Activity.PRE_RAID);
                  local4_2_m890f38bbb8544fe1.setActiveActivityIfPossible(Activity.PRE_RAID);
               }
            }

            return true;
         })
      );
   }
}

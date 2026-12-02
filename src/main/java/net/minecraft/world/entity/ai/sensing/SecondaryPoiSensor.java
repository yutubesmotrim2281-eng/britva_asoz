package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;

public class SecondaryPoiSensor extends Sensor<Villager> {
   private static final int SCAN_RATE = 40;

   protected void doTick(ServerLevel arg0_m32af585bdac6f131, Villager arg1_m32af585bdac6f131) {
      ResourceKey<Level> local3_1_m32af585bdac6f131 = arg0_m32af585bdac6f131.dimension();
      BlockPos local4_2_m32af585bdac6f131 = arg1_m32af585bdac6f131.blockPosition();
      List<GlobalPos> local5_3_m32af585bdac6f131 = Lists.newArrayList();
      int local6_4_m32af585bdac6f131 = 4;

      for (int local7_5_m32af585bdac6f131 = -4; local7_5_m32af585bdac6f131 <= 4; local7_5_m32af585bdac6f131++) {
         for (int local8_6_m32af585bdac6f131 = -2; local8_6_m32af585bdac6f131 <= 2; local8_6_m32af585bdac6f131++) {
            for (int local9_7_m32af585bdac6f131 = -4; local9_7_m32af585bdac6f131 <= 4; local9_7_m32af585bdac6f131++) {
               BlockPos local10_8_m32af585bdac6f131 = local4_2_m32af585bdac6f131.offset(
                  local7_5_m32af585bdac6f131, local8_6_m32af585bdac6f131, local9_7_m32af585bdac6f131
               );
               if (arg1_m32af585bdac6f131.getVillagerData()
                  .getProfession()
                  .secondaryPoi()
                  .contains(arg0_m32af585bdac6f131.getBlockState(local10_8_m32af585bdac6f131).getBlock())) {
                  local5_3_m32af585bdac6f131.add(GlobalPos.of(local3_1_m32af585bdac6f131, local10_8_m32af585bdac6f131));
               }
            }
         }
      }

      Brain<?> local7_13_m32af585bdac6f131 = arg1_m32af585bdac6f131.getBrain();
      if (!local5_3_m32af585bdac6f131.isEmpty()) {
         local7_13_m32af585bdac6f131.setMemory(MemoryModuleType.SECONDARY_JOB_SITE, local5_3_m32af585bdac6f131);
      } else {
         local7_13_m32af585bdac6f131.eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
      }
   }

   @Override
   public Set<MemoryModuleType<?>> requires() {
      return ImmutableSet.of(MemoryModuleType.SECONDARY_JOB_SITE);
   }

   public SecondaryPoiSensor() {
      super(40);
   }
}

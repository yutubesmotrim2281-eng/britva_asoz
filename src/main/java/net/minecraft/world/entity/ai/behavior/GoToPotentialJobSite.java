package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;

public class GoToPotentialJobSite extends Behavior<Villager> {
   private static final int TICKS_UNTIL_TIMEOUT = 1200;
   final float speedModifier;

   protected boolean checkExtraStartConditions(ServerLevel arg0_maabc41c6c0abcc2d, Villager arg1_maabc41c6c0abcc2d) {
      return arg1_maabc41c6c0abcc2d.getBrain()
         .getActiveNonCoreActivity()
         .map(
            arg0_ma431ed52a494babd -> arg0_ma431ed52a494babd == Activity.IDLE
               || arg0_ma431ed52a494babd == Activity.WORK
               || arg0_ma431ed52a494babd == Activity.PLAY
         )
         .orElse(true);
   }

   protected void tick(ServerLevel arg0_m01e6f713566c0c1b, Villager arg1_m01e6f713566c0c1b, long arg2_m01e6f713566c0c1b) {
      BehaviorUtils.setWalkAndLookTargetMemories(
         arg1_m01e6f713566c0c1b, arg1_m01e6f713566c0c1b.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).get().pos(), this.speedModifier, 1
      );
   }

   protected boolean canStillUse(ServerLevel arg0_me9dc1687da6d2d26, Villager arg1_me9dc1687da6d2d26, long arg2_me9dc1687da6d2d26) {
      return arg1_me9dc1687da6d2d26.getBrain().hasMemoryValue(MemoryModuleType.POTENTIAL_JOB_SITE);
   }

   public GoToPotentialJobSite(float arg0_mdd1f74989421da3b) {
      super(ImmutableMap.of(MemoryModuleType.POTENTIAL_JOB_SITE, MemoryStatus.VALUE_PRESENT), 1200);
      this.speedModifier = arg0_mdd1f74989421da3b;
   }

   protected void stop(ServerLevel arg0_md908a8a8fee9387f, Villager arg1_md908a8a8fee9387f, long arg2_md908a8a8fee9387f) {
      Optional<GlobalPos> local5_1_md908a8a8fee9387f = arg1_md908a8a8fee9387f.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
      local5_1_md908a8a8fee9387f.ifPresent(arg1_m390c48c8eedde831 -> {
         BlockPos local2_1_m390c48c8eedde831 = arg1_m390c48c8eedde831.pos();
         ServerLevel local3_2_m390c48c8eedde831 = arg0_md908a8a8fee9387f.getServer().getLevel(arg1_m390c48c8eedde831.dimension());
         if (local3_2_m390c48c8eedde831 != null) {
            PoiManager local4_3_m390c48c8eedde831 = local3_2_m390c48c8eedde831.getPoiManager();
            if (local4_3_m390c48c8eedde831.exists(local2_1_m390c48c8eedde831, arg0_m8a237a93b07763b1 -> true)) {
               local4_3_m390c48c8eedde831.release(local2_1_m390c48c8eedde831);
            }

            DebugPackets.sendPoiTicketCountPacket(arg0_md908a8a8fee9387f, local2_1_m390c48c8eedde831);
         }
      });
      arg1_md908a8a8fee9387f.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
   }
}

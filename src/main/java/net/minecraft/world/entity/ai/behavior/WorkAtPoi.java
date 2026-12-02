package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.npc.Villager;

public class WorkAtPoi extends Behavior<Villager> {
   private static final int CHECK_COOLDOWN = 300;
   private static final double DISTANCE = 1.73;
   private long lastCheck;

   protected boolean checkExtraStartConditions(ServerLevel arg0_m4757e916de83ff97, Villager arg1_m4757e916de83ff97) {
      if (arg0_m4757e916de83ff97.getGameTime() - this.lastCheck < 300L) {
         return false;
      }

      if (arg0_m4757e916de83ff97.random.nextInt(2) != 0) {
         return false;
      }

      this.lastCheck = arg0_m4757e916de83ff97.getGameTime();
      GlobalPos local3_3_m4757e916de83ff97 = arg1_m4757e916de83ff97.getBrain().getMemory(MemoryModuleType.JOB_SITE).get();
      return local3_3_m4757e916de83ff97.dimension() == arg0_m4757e916de83ff97.dimension()
         && local3_3_m4757e916de83ff97.pos().closerToCenterThan(arg1_m4757e916de83ff97.position(), 1.73);
   }

   protected void useWorkstation(ServerLevel arg0_m6c485119c20e8d9b, Villager arg1_m6c485119c20e8d9b) {
   }

   public WorkAtPoi() {
      super(ImmutableMap.of(MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED));
   }

   protected void start(ServerLevel arg0_m8af4b1b48896417c, Villager arg1_m8af4b1b48896417c, long arg2_m8af4b1b48896417c) {
      Brain<Villager> local5_1_m8af4b1b48896417c = arg1_m8af4b1b48896417c.getBrain();
      local5_1_m8af4b1b48896417c.setMemory(MemoryModuleType.LAST_WORKED_AT_POI, arg2_m8af4b1b48896417c);
      local5_1_m8af4b1b48896417c.getMemory(MemoryModuleType.JOB_SITE)
         .ifPresent(
            arg1_m4b35bdcf2ef5fe8b -> local5_1_m8af4b1b48896417c.setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(arg1_m4b35bdcf2ef5fe8b.pos()))
         );
      arg1_m8af4b1b48896417c.playWorkSound();
      this.useWorkstation(arg0_m8af4b1b48896417c, arg1_m8af4b1b48896417c);
      if (arg1_m8af4b1b48896417c.shouldRestock()) {
         arg1_m8af4b1b48896417c.restock();
      }
   }

   protected boolean canStillUse(ServerLevel arg0_mce338fa55b0e0631, Villager arg1_mce338fa55b0e0631, long arg2_mce338fa55b0e0631) {
      Optional<GlobalPos> local5_1_mce338fa55b0e0631 = arg1_mce338fa55b0e0631.getBrain().getMemory(MemoryModuleType.JOB_SITE);
      if (local5_1_mce338fa55b0e0631.isEmpty()) {
         return false;
      }

      GlobalPos local6_3_mce338fa55b0e0631 = local5_1_mce338fa55b0e0631.get();
      return local6_3_mce338fa55b0e0631.dimension() == arg0_mce338fa55b0e0631.dimension()
         && local6_3_mce338fa55b0e0631.pos().closerToCenterThan(arg1_mce338fa55b0e0631.position(), 1.73);
   }
}

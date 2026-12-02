package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;

public class VillagerPanicTrigger extends Behavior<Villager> {
   public static boolean isHurt(LivingEntity arg0_m172a29bd37c1a681) {
      return arg0_m172a29bd37c1a681.getBrain().hasMemoryValue(MemoryModuleType.HURT_BY);
   }

   public VillagerPanicTrigger() {
      super(ImmutableMap.of());
   }

   protected void start(ServerLevel arg0_mf27a38c9ece7a769, Villager arg1_mf27a38c9ece7a769, long arg2_mf27a38c9ece7a769) {
      if (isHurt(arg1_mf27a38c9ece7a769) || hasHostile(arg1_mf27a38c9ece7a769)) {
         Brain<?> local5_2_mf27a38c9ece7a769 = arg1_mf27a38c9ece7a769.getBrain();
         if (!local5_2_mf27a38c9ece7a769.isActive(Activity.PANIC)) {
            local5_2_mf27a38c9ece7a769.eraseMemory(MemoryModuleType.PATH);
            local5_2_mf27a38c9ece7a769.eraseMemory(MemoryModuleType.WALK_TARGET);
            local5_2_mf27a38c9ece7a769.eraseMemory(MemoryModuleType.LOOK_TARGET);
            local5_2_mf27a38c9ece7a769.eraseMemory(MemoryModuleType.BREED_TARGET);
            local5_2_mf27a38c9ece7a769.eraseMemory(MemoryModuleType.INTERACTION_TARGET);
         }

         local5_2_mf27a38c9ece7a769.setActiveActivityIfPossible(Activity.PANIC);
      }
   }

   public static boolean hasHostile(LivingEntity arg0_m6ecaead82e18f68a) {
      return arg0_m6ecaead82e18f68a.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
   }

   protected boolean canStillUse(ServerLevel arg0_mb3103e1e77322f9d, Villager arg1_mb3103e1e77322f9d, long arg2_mb3103e1e77322f9d) {
      return isHurt(arg1_mb3103e1e77322f9d) || hasHostile(arg1_mb3103e1e77322f9d);
   }

   protected void tick(ServerLevel arg0_mf7dea7a41434e724, Villager arg1_mf7dea7a41434e724, long arg2_mf7dea7a41434e724) {
      if (arg2_mf7dea7a41434e724 % 100L == 0L) {
         arg1_mf7dea7a41434e724.spawnGolemIfNeeded(arg0_mf7dea7a41434e724, arg2_mf7dea7a41434e724, 3);
      }
   }
}

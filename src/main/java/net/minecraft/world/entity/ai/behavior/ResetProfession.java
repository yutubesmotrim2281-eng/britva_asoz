package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;

public class ResetProfession {
   public static BehaviorControl<Villager> create() {
      return BehaviorBuilder.create(
         arg0_mba81bf0f7dbafcb4 -> arg0_mba81bf0f7dbafcb4.group(arg0_mba81bf0f7dbafcb4.absent(MemoryModuleType.JOB_SITE))
            .apply(
               arg0_mba81bf0f7dbafcb4,
               arg0_m9eb6c24e8e2a28f0 -> (arg0_m79d94e9be5726981, arg1_m79d94e9be5726981, arg2_m79d94e9be5726981) -> {
                  VillagerData local4_1_m79d94e9be5726981 = arg1_m79d94e9be5726981.getVillagerData();
                  if (local4_1_m79d94e9be5726981.getProfession() != VillagerProfession.NONE
                     && local4_1_m79d94e9be5726981.getProfession() != VillagerProfession.NITWIT
                     && arg1_m79d94e9be5726981.getVillagerXp() == 0
                     && local4_1_m79d94e9be5726981.getLevel() <= 1) {
                     arg1_m79d94e9be5726981.setVillagerData(arg1_m79d94e9be5726981.getVillagerData().setProfession(VillagerProfession.NONE));
                     arg1_m79d94e9be5726981.refreshBrain(arg0_m79d94e9be5726981);
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}

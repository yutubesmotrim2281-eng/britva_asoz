package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public class AssignProfessionFromJobSite {
   public static BehaviorControl<Villager> create() {
      return BehaviorBuilder.create(
         arg0_md8f980f731b530e7 -> arg0_md8f980f731b530e7.group(
               arg0_md8f980f731b530e7.present(MemoryModuleType.POTENTIAL_JOB_SITE), arg0_md8f980f731b530e7.registered(MemoryModuleType.JOB_SITE)
            )
            .apply(
               arg0_md8f980f731b530e7,
               (arg1_mbbc6993f1b340fe7, arg2_mbbc6993f1b340fe7) -> (arg3_m23ec1a4869dacc13, arg4_m23ec1a4869dacc13, arg5_m23ec1a4869dacc13) -> {
                  GlobalPos local7_1_m23ec1a4869dacc13 = arg0_md8f980f731b530e7.get(arg1_mbbc6993f1b340fe7);
                  if (!local7_1_m23ec1a4869dacc13.pos().closerToCenterThan(arg4_m23ec1a4869dacc13.position(), 2.0)
                     && !arg4_m23ec1a4869dacc13.assignProfessionWhenSpawned()) {
                     return false;
                  }

                  arg1_mbbc6993f1b340fe7.erase();
                  arg2_mbbc6993f1b340fe7.set(local7_1_m23ec1a4869dacc13);
                  arg3_m23ec1a4869dacc13.broadcastEntityEvent(arg4_m23ec1a4869dacc13, (byte)14);
                  if (arg4_m23ec1a4869dacc13.getVillagerData().getProfession() != VillagerProfession.NONE) {
                     return true;
                  }

                  MinecraftServer local8_4_m23ec1a4869dacc13 = arg3_m23ec1a4869dacc13.getServer();
                  Optional.ofNullable(local8_4_m23ec1a4869dacc13.getLevel(local7_1_m23ec1a4869dacc13.dimension()))
                     .flatMap(arg1_mc0b8cd9234bbc643 -> arg1_mc0b8cd9234bbc643.getPoiManager().getType(local7_1_m23ec1a4869dacc13.pos()))
                     .flatMap(
                        arg0_m201b32c4de707b29 -> BuiltInRegistries.VILLAGER_PROFESSION
                           .stream()
                           .filter(arg1_mcb7997c06a885bb6 -> arg1_mcb7997c06a885bb6.heldJobSite().test((Holder<PoiType>)arg0_m201b32c4de707b29))
                           .findFirst()
                     )
                     .ifPresent(arg2_m9d0fbe98bdc27231 -> {
                        arg4_m23ec1a4869dacc13.setVillagerData(arg4_m23ec1a4869dacc13.getVillagerData().setProfession(arg2_m9d0fbe98bdc27231));
                        arg4_m23ec1a4869dacc13.refreshBrain(arg3_m23ec1a4869dacc13);
                     });
                  return true;
               }
            )
      );
   }
}

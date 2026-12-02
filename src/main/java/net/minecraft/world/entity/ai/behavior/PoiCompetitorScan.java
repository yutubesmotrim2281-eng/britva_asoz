package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public class PoiCompetitorScan {
   private static boolean competesForSameJobsite(GlobalPos arg0_m488911637a3e3cf6, Holder<PoiType> arg1_m488911637a3e3cf6, Villager arg2_m488911637a3e3cf6) {
      Optional<GlobalPos> local3_1_m488911637a3e3cf6 = arg2_m488911637a3e3cf6.getBrain().getMemory(MemoryModuleType.JOB_SITE);
      return local3_1_m488911637a3e3cf6.isPresent()
         && arg0_m488911637a3e3cf6.equals(local3_1_m488911637a3e3cf6.get())
         && hasMatchingProfession(arg1_m488911637a3e3cf6, arg2_m488911637a3e3cf6.getVillagerData().getProfession());
   }

   public static BehaviorControl<Villager> create() {
      return BehaviorBuilder.create(
         arg0_ma6f4c27170912f15 -> arg0_ma6f4c27170912f15.group(
               arg0_ma6f4c27170912f15.present(MemoryModuleType.JOB_SITE), arg0_ma6f4c27170912f15.present(MemoryModuleType.NEAREST_LIVING_ENTITIES)
            )
            .apply(
               arg0_ma6f4c27170912f15,
               (arg1_mcc42a8c07a2ff332, arg2_mcc42a8c07a2ff332) -> (arg3_md2b5220b9cfbe0bb, arg4_md2b5220b9cfbe0bb, arg5_md2b5220b9cfbe0bb) -> {
                  GlobalPos local7_1_md2b5220b9cfbe0bb = arg0_ma6f4c27170912f15.get(arg1_mcc42a8c07a2ff332);
                  arg3_md2b5220b9cfbe0bb.getPoiManager()
                     .getType(local7_1_md2b5220b9cfbe0bb.pos())
                     .ifPresent(
                        arg4_m8dc49ea52996b3cf -> arg0_ma6f4c27170912f15.<List<LivingEntity>>get(arg2_mcc42a8c07a2ff332)
                           .stream()
                           .filter(arg1_m21fa81bb85ae12b6 -> arg1_m21fa81bb85ae12b6 instanceof Villager && arg1_m21fa81bb85ae12b6 != arg4_md2b5220b9cfbe0bb)
                           .map(arg0_me90a329ed291ef33 -> (Villager)arg0_me90a329ed291ef33)
                           .filter(LivingEntity::isAlive)
                           .filter(arg2_m197dabc94fc210af -> competesForSameJobsite(local7_1_md2b5220b9cfbe0bb, arg4_m8dc49ea52996b3cf, arg2_m197dabc94fc210af))
                           .reduce(arg4_md2b5220b9cfbe0bb, PoiCompetitorScan::selectWinner)
                     );
                  return true;
               }
            )
      );
   }

   private static boolean hasMatchingProfession(Holder<PoiType> arg0_mdb43eacc054b567d, VillagerProfession arg1_mdb43eacc054b567d) {
      return arg1_mdb43eacc054b567d.heldJobSite().test(arg0_mdb43eacc054b567d);
   }

   private static Villager selectWinner(Villager arg0_m75c38be94a17a310, Villager arg1_m75c38be94a17a310) {
      Villager local2_1_m75c38be94a17a310;
      Villager local3_2_m75c38be94a17a310;
      if (arg0_m75c38be94a17a310.getVillagerXp() > arg1_m75c38be94a17a310.getVillagerXp()) {
         local2_1_m75c38be94a17a310 = arg0_m75c38be94a17a310;
         local3_2_m75c38be94a17a310 = arg1_m75c38be94a17a310;
      } else {
         local2_1_m75c38be94a17a310 = arg1_m75c38be94a17a310;
         local3_2_m75c38be94a17a310 = arg0_m75c38be94a17a310;
      }

      local3_2_m75c38be94a17a310.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
      return local2_1_m75c38be94a17a310;
   }
}

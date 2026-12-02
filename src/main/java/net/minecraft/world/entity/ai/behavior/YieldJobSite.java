package net.minecraft.world.entity.ai.behavior;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.level.pathfinder.Path;

public class YieldJobSite {
   public static BehaviorControl<Villager> create(float arg0_md2f395991fdd57a8) {
      return BehaviorBuilder.create(
         arg1_m4f510aff35ab58c8 -> arg1_m4f510aff35ab58c8.group(
               arg1_m4f510aff35ab58c8.present(MemoryModuleType.POTENTIAL_JOB_SITE),
               arg1_m4f510aff35ab58c8.absent(MemoryModuleType.JOB_SITE),
               arg1_m4f510aff35ab58c8.present(MemoryModuleType.NEAREST_LIVING_ENTITIES),
               arg1_m4f510aff35ab58c8.registered(MemoryModuleType.WALK_TARGET),
               arg1_m4f510aff35ab58c8.registered(MemoryModuleType.LOOK_TARGET)
            )
            .apply(
               arg1_m4f510aff35ab58c8,
               (arg2_mc20f7ebb0f93d906, arg3_mc20f7ebb0f93d906, arg4_mc20f7ebb0f93d906, arg5_mc20f7ebb0f93d906, arg6_mc20f7ebb0f93d906) -> (arg6_m8c28e83abd1a20b0, arg7_m8c28e83abd1a20b0, arg8_m8c28e83abd1a20b0) -> {
                  if (arg7_m8c28e83abd1a20b0.isBaby()) {
                     return false;
                  }

                  if (arg7_m8c28e83abd1a20b0.getVillagerData().getProfession() != VillagerProfession.NONE) {
                     return false;
                  }

                  BlockPos local10_3_m8c28e83abd1a20b0 = arg1_m4f510aff35ab58c8.<GlobalPos>get(arg2_mc20f7ebb0f93d906).pos();
                  Optional<Holder<PoiType>> local11_4_m8c28e83abd1a20b0 = arg6_m8c28e83abd1a20b0.getPoiManager().getType(local10_3_m8c28e83abd1a20b0);
                  if (local11_4_m8c28e83abd1a20b0.isEmpty()) {
                     return true;
                  }

                  arg1_m4f510aff35ab58c8.<List<LivingEntity>>get(arg4_mc20f7ebb0f93d906)
                     .stream()
                     .filter(arg1_m93e8f3f7b12769f6 -> arg1_m93e8f3f7b12769f6 instanceof Villager && arg1_m93e8f3f7b12769f6 != arg7_m8c28e83abd1a20b0)
                     .map(arg0_m0aab1deeae5d5c49 -> (Villager)arg0_m0aab1deeae5d5c49)
                     .filter(LivingEntity::isAlive)
                     .filter(
                        arg2_m157a9e0abae9f8c4 -> nearbyWantsJobsite(local11_4_m8c28e83abd1a20b0.get(), arg2_m157a9e0abae9f8c4, local10_3_m8c28e83abd1a20b0)
                     )
                     .findFirst()
                     .ifPresent(
                        arg6_m2e31fea16871057f -> {
                           arg5_mc20f7ebb0f93d906.erase();
                           arg6_mc20f7ebb0f93d906.erase();
                           arg2_mc20f7ebb0f93d906.erase();
                           if (arg6_m2e31fea16871057f.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty()) {
                              BehaviorUtils.setWalkAndLookTargetMemories(arg6_m2e31fea16871057f, local10_3_m8c28e83abd1a20b0, arg0_md2f395991fdd57a8, 1);
                              arg6_m2e31fea16871057f.getBrain()
                                 .setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, GlobalPos.of(arg6_m8c28e83abd1a20b0.dimension(), local10_3_m8c28e83abd1a20b0));
                              DebugPackets.sendPoiTicketCountPacket(arg6_m8c28e83abd1a20b0, local10_3_m8c28e83abd1a20b0);
                           }
                        }
                     );
                  return true;
               }
            )
      );
   }

   private static boolean nearbyWantsJobsite(Holder<PoiType> arg0_ma30b403b9e032982, Villager arg1_ma30b403b9e032982, BlockPos arg2_ma30b403b9e032982) {
      boolean local3_1_ma30b403b9e032982 = arg1_ma30b403b9e032982.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).isPresent();
      if (local3_1_ma30b403b9e032982) {
         return false;
      } else {
         Optional<GlobalPos> local4_3_ma30b403b9e032982 = arg1_ma30b403b9e032982.getBrain().getMemory(MemoryModuleType.JOB_SITE);
         VillagerProfession local5_4_ma30b403b9e032982 = arg1_ma30b403b9e032982.getVillagerData().getProfession();
         if (local5_4_ma30b403b9e032982.heldJobSite().test(arg0_ma30b403b9e032982)) {
            return local4_3_ma30b403b9e032982.isEmpty()
               ? canReachPos(arg1_ma30b403b9e032982, arg2_ma30b403b9e032982, arg0_ma30b403b9e032982.value())
               : local4_3_ma30b403b9e032982.get().pos().equals(arg2_ma30b403b9e032982);
         } else {
            return false;
         }
      }
   }

   private static boolean canReachPos(PathfinderMob arg0_m417172518610272c, BlockPos arg1_m417172518610272c, PoiType arg2_m417172518610272c) {
      Path local3_1_m417172518610272c = arg0_m417172518610272c.getNavigation().createPath(arg1_m417172518610272c, arg2_m417172518610272c.validRange());
      return local3_1_m417172518610272c != null && local3_1_m417172518610272c.canReach();
   }
}

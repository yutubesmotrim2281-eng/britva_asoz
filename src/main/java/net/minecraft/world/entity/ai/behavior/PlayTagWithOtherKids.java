package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class PlayTagWithOtherKids {
   private static final int MAX_FLEE_XZ_DIST = 20;
   private static final int MAX_FLEE_Y_DIST = 8;
   private static final float FLEE_SPEED_MODIFIER = 0.6F;
   private static final float CHASE_SPEED_MODIFIER = 0.6F;
   private static final int MAX_CHASERS_PER_TARGET = 5;
   private static final int AVERAGE_WAIT_TIME_BETWEEN_RUNS = 10;

   private static void chaseKid(
      MemoryAccessor<?, LivingEntity> arg0_m7862f713d965503d,
      MemoryAccessor<?, PositionTracker> arg1_m7862f713d965503d,
      MemoryAccessor<?, WalkTarget> arg2_m7862f713d965503d,
      LivingEntity arg3_m7862f713d965503d
   ) {
      arg0_m7862f713d965503d.set(arg3_m7862f713d965503d);
      arg1_m7862f713d965503d.set(new EntityTracker(arg3_m7862f713d965503d, true));
      arg2_m7862f713d965503d.set(new WalkTarget(new EntityTracker(arg3_m7862f713d965503d, false), 0.6F, 1));
   }

   private static Optional<LivingEntity> findSomeoneBeingChased(List<LivingEntity> arg0_md2cfd5935c7ad6b3) {
      Map<LivingEntity, Integer> local1_1_md2cfd5935c7ad6b3 = checkHowManyChasersEachFriendHas(arg0_md2cfd5935c7ad6b3);
      return local1_1_md2cfd5935c7ad6b3.entrySet()
         .stream()
         .sorted(Comparator.comparingInt(Entry::getValue))
         .filter(arg0_mbf4beb048b7e865a -> arg0_mbf4beb048b7e865a.getValue() > 0 && arg0_mbf4beb048b7e865a.getValue() <= 5)
         .map(Entry::getKey)
         .findFirst();
   }

   private static Map<LivingEntity, Integer> checkHowManyChasersEachFriendHas(List<LivingEntity> arg0_m578d0c1c5c5c677f) {
      Map<LivingEntity, Integer> local1_1_m578d0c1c5c5c677f = Maps.newHashMap();
      arg0_m578d0c1c5c5c677f.stream()
         .filter(PlayTagWithOtherKids::isChasingSomeone)
         .forEach(
            arg1_m2a6402174bcf8edb -> local1_1_m578d0c1c5c5c677f.compute(
               whoAreYouChasing(arg1_m2a6402174bcf8edb),
               (arg0_mf27528946268db0e, arg1_mf27528946268db0e) -> arg1_mf27528946268db0e == null ? 1 : arg1_mf27528946268db0e + 1
            )
         );
      return local1_1_m578d0c1c5c5c677f;
   }

   private static boolean isChasingSomeone(LivingEntity arg0_me9a60fc62db163e5) {
      return arg0_me9a60fc62db163e5.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).isPresent();
   }

   public static BehaviorControl<PathfinderMob> create() {
      return BehaviorBuilder.create(
         arg0_m471dee43eb173a69 -> arg0_m471dee43eb173a69.group(
               arg0_m471dee43eb173a69.present(MemoryModuleType.VISIBLE_VILLAGER_BABIES),
               arg0_m471dee43eb173a69.absent(MemoryModuleType.WALK_TARGET),
               arg0_m471dee43eb173a69.registered(MemoryModuleType.LOOK_TARGET),
               arg0_m471dee43eb173a69.registered(MemoryModuleType.INTERACTION_TARGET)
            )
            .apply(
               arg0_m471dee43eb173a69,
               (arg1_md0566b2369a1a0ab, arg2_md0566b2369a1a0ab, arg3_md0566b2369a1a0ab, arg4_md0566b2369a1a0ab) -> (arg5_m44326f0ab84175ef, arg6_m44326f0ab84175ef, arg7_m44326f0ab84175ef) -> {
                  if (arg5_m44326f0ab84175ef.getRandom().nextInt(10) != 0) {
                     return false;
                  }

                  List<LivingEntity> local9_2_m44326f0ab84175ef = arg0_m471dee43eb173a69.get(arg1_md0566b2369a1a0ab);
                  Optional<LivingEntity> local10_3_m44326f0ab84175ef = local9_2_m44326f0ab84175ef.stream()
                     .filter(arg1_me5e4770f0e581be5 -> isFriendChasingMe(arg6_m44326f0ab84175ef, arg1_me5e4770f0e581be5))
                     .findAny();
                  if (!local10_3_m44326f0ab84175ef.isPresent()) {
                     Optional<LivingEntity> local11_4_m44326f0ab84175ef = findSomeoneBeingChased(local9_2_m44326f0ab84175ef);
                     if (local11_4_m44326f0ab84175ef.isPresent()) {
                        chaseKid(arg4_md0566b2369a1a0ab, arg3_md0566b2369a1a0ab, arg2_md0566b2369a1a0ab, local11_4_m44326f0ab84175ef.get());
                        return true;
                     } else {
                        local9_2_m44326f0ab84175ef.stream()
                           .findAny()
                           .ifPresent(
                              arg3_m260df0fed3d9303e -> chaseKid(arg4_md0566b2369a1a0ab, arg3_md0566b2369a1a0ab, arg2_md0566b2369a1a0ab, arg3_m260df0fed3d9303e)
                           );
                        return true;
                     }
                  } else {
                     for (int local11_7_m44326f0ab84175ef = 0; local11_7_m44326f0ab84175ef < 10; local11_7_m44326f0ab84175ef++) {
                        Vec3 local12_8_m44326f0ab84175ef = LandRandomPos.getPos(arg6_m44326f0ab84175ef, 20, 8);
                        if (local12_8_m44326f0ab84175ef != null && arg5_m44326f0ab84175ef.isVillage(BlockPos.containing(local12_8_m44326f0ab84175ef))) {
                           arg2_md0566b2369a1a0ab.set(new WalkTarget(local12_8_m44326f0ab84175ef, 0.6F, 0));
                           break;
                        }
                     }

                     return true;
                  }
               }
            )
      );
   }

   private static boolean isFriendChasingMe(LivingEntity arg0_me205406c152a391c, LivingEntity arg1_me205406c152a391c) {
      return arg1_me205406c152a391c.getBrain()
         .getMemory(MemoryModuleType.INTERACTION_TARGET)
         .filter(arg1_m6951cf1e8319008f -> arg1_m6951cf1e8319008f == arg0_me205406c152a391c)
         .isPresent();
   }

   private static LivingEntity whoAreYouChasing(LivingEntity arg0_m1f6e3a9df101050f) {
      return arg0_m1f6e3a9df101050f.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
   }
}

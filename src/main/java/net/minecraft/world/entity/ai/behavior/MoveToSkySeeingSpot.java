package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class MoveToSkySeeingSpot {
   public static OneShot<LivingEntity> create(float arg0_m3b56d6bca4e737be) {
      return BehaviorBuilder.create(
         arg1_m4f897790e61ab582 -> arg1_m4f897790e61ab582.group(arg1_m4f897790e61ab582.absent(MemoryModuleType.WALK_TARGET))
            .apply(
               arg1_m4f897790e61ab582,
               arg1_m9040fbb30c13f01e -> (arg2_m6b2287858e81d924, arg3_m6b2287858e81d924, arg4_m6b2287858e81d924) -> {
                  if (arg2_m6b2287858e81d924.canSeeSky(arg3_m6b2287858e81d924.blockPosition())) {
                     return false;
                  }

                  Optional<Vec3> local6_2_m6b2287858e81d924 = Optional.ofNullable(getOutdoorPosition(arg2_m6b2287858e81d924, arg3_m6b2287858e81d924));
                  local6_2_m6b2287858e81d924.ifPresent(
                     arg2_m36acb25713e4b573 -> arg1_m9040fbb30c13f01e.set(new WalkTarget(arg2_m36acb25713e4b573, arg0_m3b56d6bca4e737be, 0))
                  );
                  return true;
               }
            )
      );
   }

   public static boolean hasNoBlocksAbove(ServerLevel arg0_mf92d54eda1512e43, LivingEntity arg1_mf92d54eda1512e43, BlockPos arg2_mf92d54eda1512e43) {
      return arg0_mf92d54eda1512e43.canSeeSky(arg2_mf92d54eda1512e43)
         && arg0_mf92d54eda1512e43.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, arg2_mf92d54eda1512e43).getY() <= arg1_mf92d54eda1512e43.getY();
   }

   @Nullable
   private static Vec3 getOutdoorPosition(ServerLevel arg0_m323d1656ee18e238, LivingEntity arg1_m323d1656ee18e238) {
      RandomSource local2_1_m323d1656ee18e238 = arg1_m323d1656ee18e238.getRandom();
      BlockPos local3_2_m323d1656ee18e238 = arg1_m323d1656ee18e238.blockPosition();

      for (int local4_3_m323d1656ee18e238 = 0; local4_3_m323d1656ee18e238 < 10; local4_3_m323d1656ee18e238++) {
         BlockPos local5_4_m323d1656ee18e238 = local3_2_m323d1656ee18e238.offset(
            local2_1_m323d1656ee18e238.nextInt(20) - 10, local2_1_m323d1656ee18e238.nextInt(6) - 3, local2_1_m323d1656ee18e238.nextInt(20) - 10
         );
         if (hasNoBlocksAbove(arg0_m323d1656ee18e238, arg1_m323d1656ee18e238, local5_4_m323d1656ee18e238)) {
            return Vec3.atBottomCenterOf(local5_4_m323d1656ee18e238);
         }
      }

      return null;
   }
}

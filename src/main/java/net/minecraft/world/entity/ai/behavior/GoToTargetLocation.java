package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;

public class GoToTargetLocation {
   public static <E extends Mob> OneShot<E> create(MemoryModuleType<BlockPos> arg0_mcea747ccd7eb5bef, int arg1_mcea747ccd7eb5bef, float arg2_mcea747ccd7eb5bef) {
      return BehaviorBuilder.create(
         arg3_m04ac2a4797e3df31 -> arg3_m04ac2a4797e3df31.group(
               arg3_m04ac2a4797e3df31.present(arg0_mcea747ccd7eb5bef),
               arg3_m04ac2a4797e3df31.absent(MemoryModuleType.ATTACK_TARGET),
               arg3_m04ac2a4797e3df31.absent(MemoryModuleType.WALK_TARGET),
               arg3_m04ac2a4797e3df31.registered(MemoryModuleType.LOOK_TARGET)
            )
            .apply(
               arg3_m04ac2a4797e3df31,
               (arg3_m4506bbee21c9dcd3, arg4_m4506bbee21c9dcd3, arg5_m4506bbee21c9dcd3, arg6_m4506bbee21c9dcd3) -> (arg4_m0661247905b1b71f, arg5_m0661247905b1b71f, arg6_m0661247905b1b71f) -> {
                  BlockPos local8_1_m0661247905b1b71f = arg3_m04ac2a4797e3df31.get(arg3_m4506bbee21c9dcd3);
                  boolean local9_2_m0661247905b1b71f = local8_1_m0661247905b1b71f.closerThan(arg5_m0661247905b1b71f.blockPosition(), arg1_mcea747ccd7eb5bef);
                  if (!local9_2_m0661247905b1b71f) {
                     BehaviorUtils.setWalkAndLookTargetMemories(
                        arg5_m0661247905b1b71f,
                        getNearbyPos(arg5_m0661247905b1b71f, local8_1_m0661247905b1b71f),
                        arg2_mcea747ccd7eb5bef,
                        arg1_mcea747ccd7eb5bef
                     );
                  }

                  return true;
               }
            )
      );
   }

   private static BlockPos getNearbyPos(Mob arg0_mc77121415c06215a, BlockPos arg1_mc77121415c06215a) {
      RandomSource local2_1_mc77121415c06215a = arg0_mc77121415c06215a.level().random;
      return arg1_mc77121415c06215a.offset(getRandomOffset(local2_1_mc77121415c06215a), 0, getRandomOffset(local2_1_mc77121415c06215a));
   }

   private static int getRandomOffset(RandomSource arg0_m8b765a1554789065) {
      return arg0_m8b765a1554789065.nextInt(3) - 1;
   }
}

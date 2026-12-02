package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableLong;

public class TryFindWater {
   public static BehaviorControl<PathfinderMob> create(int searchRange, float speed) {
      MutableLong local2_1_me8cac9b610a2e5ca = new MutableLong(0L);
      return BehaviorBuilder.create(
         instance -> instance.group(
               instance.absent(MemoryModuleType.ATTACK_TARGET),
               instance.absent(MemoryModuleType.WALK_TARGET),
               instance.registered(MemoryModuleType.LOOK_TARGET)
            )
            .apply(
               instance,
               (attackTarget, walkTarget, lookTarget) -> (level, mob, gameTime) -> {
                  if (level.getFluidState(mob.blockPosition()).is(FluidTags.WATER)) {
                     return false;
                  }

                  if (gameTime < local2_1_me8cac9b610a2e5ca.getValue()) {
                     local2_1_me8cac9b610a2e5ca.setValue(gameTime + 20L + 2L);
                     return true;
                  }

                  BlockPos local9_3_m14d6776905173343 = null;
                  BlockPos local10_4_m14d6776905173343 = null;
                  BlockPos local11_5_m14d6776905173343 = mob.blockPosition();

                  for (BlockPos local13_7_m14d6776905173343 : BlockPos.withinManhattan(
                     local11_5_m14d6776905173343, searchRange, searchRange, searchRange
                  )) {
                     if (local13_7_m14d6776905173343.getX() != local11_5_m14d6776905173343.getX()
                        || local13_7_m14d6776905173343.getZ() != local11_5_m14d6776905173343.getZ()) {
                        BlockState local14_9_m14d6776905173343 = mob.level().getBlockState(local13_7_m14d6776905173343.above());
                        BlockState local15_10_m14d6776905173343 = mob.level().getBlockState(local13_7_m14d6776905173343);
                        if (local15_10_m14d6776905173343.is(Blocks.WATER)) {
                           if (local14_9_m14d6776905173343.isAir()) {
                              local9_3_m14d6776905173343 = local13_7_m14d6776905173343.immutable();
                              break;
                           }

                           if (local10_4_m14d6776905173343 == null && !local13_7_m14d6776905173343.closerToCenterThan(mob.position(), 1.5)) {
                              local10_4_m14d6776905173343 = local13_7_m14d6776905173343.immutable();
                           }
                        }
                     }
                  }

                  if (local9_3_m14d6776905173343 == null) {
                     local9_3_m14d6776905173343 = local10_4_m14d6776905173343;
                  }

                  if (local9_3_m14d6776905173343 != null) {
                     lookTarget.set(new BlockPosTracker(local9_3_m14d6776905173343));
                     walkTarget.set(new WalkTarget(new BlockPosTracker(local9_3_m14d6776905173343), speed, 0));
                  }

                  local2_1_me8cac9b610a2e5ca.setValue(gameTime + 40L);
                  return true;
               }
            )
      );
   }
}

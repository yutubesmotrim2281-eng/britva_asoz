package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.apache.commons.lang3.mutable.MutableLong;

public class TryFindLandNearWater {
   public static BehaviorControl<PathfinderMob> create(int searchRange, float speed) {
      MutableLong local2_1_m6da0580d914fab66 = new MutableLong(0L);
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

                  if (gameTime < local2_1_m6da0580d914fab66.getValue()) {
                     local2_1_m6da0580d914fab66.setValue(gameTime + 40L);
                     return true;
                  }

                  CollisionContext local9_3_md87fa5a7d6b7c743 = CollisionContext.of(mob);
                  BlockPos local10_4_md87fa5a7d6b7c743 = mob.blockPosition();
                  BlockPos.MutableBlockPos local11_5_md87fa5a7d6b7c743 = new BlockPos.MutableBlockPos();

                  label42:
                  for (BlockPos local13_7_md87fa5a7d6b7c743 : BlockPos.withinManhattan(
                     local10_4_md87fa5a7d6b7c743, searchRange, searchRange, searchRange
                  )) {
                     if ((
                           local13_7_md87fa5a7d6b7c743.getX() != local10_4_md87fa5a7d6b7c743.getX()
                              || local13_7_md87fa5a7d6b7c743.getZ() != local10_4_md87fa5a7d6b7c743.getZ()
                        )
                        && level.getBlockState(local13_7_md87fa5a7d6b7c743)
                           .getCollisionShape(level, local13_7_md87fa5a7d6b7c743, local9_3_md87fa5a7d6b7c743)
                           .isEmpty()
                        && !level.getBlockState(local11_5_md87fa5a7d6b7c743.setWithOffset(local13_7_md87fa5a7d6b7c743, Direction.DOWN))
                           .getCollisionShape(level, local13_7_md87fa5a7d6b7c743, local9_3_md87fa5a7d6b7c743)
                           .isEmpty()) {
                        for (Direction local15_10_md87fa5a7d6b7c743 : Direction.Plane.HORIZONTAL) {
                           local11_5_md87fa5a7d6b7c743.setWithOffset(local13_7_md87fa5a7d6b7c743, local15_10_md87fa5a7d6b7c743);
                           if (level.getBlockState(local11_5_md87fa5a7d6b7c743).isAir()
                              && level.getBlockState(local11_5_md87fa5a7d6b7c743.move(Direction.DOWN)).is(Blocks.WATER)) {
                              lookTarget.set(new BlockPosTracker(local13_7_md87fa5a7d6b7c743));
                              walkTarget.set(new WalkTarget(new BlockPosTracker(local13_7_md87fa5a7d6b7c743), speed, 0));
                              break label42;
                           }
                        }
                     }
                  }

                  local2_1_m6da0580d914fab66.setValue(gameTime + 40L);
                  return true;
               }
            )
      );
   }
}

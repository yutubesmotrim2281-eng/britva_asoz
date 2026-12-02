package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.apache.commons.lang3.mutable.MutableLong;

public class TryFindLand {
   private static final int COOLDOWN_TICKS = 60;

   public static BehaviorControl<PathfinderMob> create(int arg0_m51ef2549917d036c, float arg1_m51ef2549917d036c) {
      MutableLong local2_1_m51ef2549917d036c = new MutableLong(0L);
      return BehaviorBuilder.create(
         arg3_m618804ff7327cd74 -> arg3_m618804ff7327cd74.group(
               arg3_m618804ff7327cd74.absent(MemoryModuleType.ATTACK_TARGET),
               arg3_m618804ff7327cd74.absent(MemoryModuleType.WALK_TARGET),
               arg3_m618804ff7327cd74.registered(MemoryModuleType.LOOK_TARGET)
            )
            .apply(
               arg3_m618804ff7327cd74,
               (arg3_m2fb142be9c4ccead, arg4_m2fb142be9c4ccead, arg5_m2fb142be9c4ccead) -> (arg5_m463631bbfb8c3b68, arg6_m463631bbfb8c3b68, arg7_m463631bbfb8c3b68) -> {
                  if (!arg5_m463631bbfb8c3b68.getFluidState(arg6_m463631bbfb8c3b68.blockPosition()).is(FluidTags.WATER)) {
                     return false;
                  }

                  if (arg7_m463631bbfb8c3b68 < local2_1_m51ef2549917d036c.getValue()) {
                     local2_1_m51ef2549917d036c.setValue(arg7_m463631bbfb8c3b68 + 60L);
                     return true;
                  }

                  BlockPos local9_3_m463631bbfb8c3b68 = arg6_m463631bbfb8c3b68.blockPosition();
                  BlockPos.MutableBlockPos local10_4_m463631bbfb8c3b68 = new BlockPos.MutableBlockPos();
                  CollisionContext local11_5_m463631bbfb8c3b68 = CollisionContext.of(arg6_m463631bbfb8c3b68);

                  for (BlockPos local13_7_m463631bbfb8c3b68 : BlockPos.withinManhattan(
                     local9_3_m463631bbfb8c3b68, arg0_m51ef2549917d036c, arg0_m51ef2549917d036c, arg0_m51ef2549917d036c
                  )) {
                     if (local13_7_m463631bbfb8c3b68.getX() != local9_3_m463631bbfb8c3b68.getX()
                        || local13_7_m463631bbfb8c3b68.getZ() != local9_3_m463631bbfb8c3b68.getZ()) {
                        BlockState local14_9_m463631bbfb8c3b68 = arg5_m463631bbfb8c3b68.getBlockState(local13_7_m463631bbfb8c3b68);
                        BlockState local15_10_m463631bbfb8c3b68 = arg5_m463631bbfb8c3b68.getBlockState(
                           local10_4_m463631bbfb8c3b68.setWithOffset(local13_7_m463631bbfb8c3b68, Direction.DOWN)
                        );
                        if (!local14_9_m463631bbfb8c3b68.is(Blocks.WATER)
                           && arg5_m463631bbfb8c3b68.getFluidState(local13_7_m463631bbfb8c3b68).isEmpty()
                           && local14_9_m463631bbfb8c3b68.getCollisionShape(arg5_m463631bbfb8c3b68, local13_7_m463631bbfb8c3b68, local11_5_m463631bbfb8c3b68)
                              .isEmpty()
                           && local15_10_m463631bbfb8c3b68.isFaceSturdy(arg5_m463631bbfb8c3b68, local10_4_m463631bbfb8c3b68, Direction.UP)) {
                           BlockPos local16_11_m463631bbfb8c3b68 = local13_7_m463631bbfb8c3b68.immutable();
                           arg5_m2fb142be9c4ccead.set(new BlockPosTracker(local16_11_m463631bbfb8c3b68));
                           arg4_m2fb142be9c4ccead.set(new WalkTarget(new BlockPosTracker(local16_11_m463631bbfb8c3b68), arg1_m51ef2549917d036c, 1));
                           break;
                        }
                     }
                  }

                  local2_1_m51ef2549917d036c.setValue(arg7_m463631bbfb8c3b68 + 60L);
                  return true;
               }
            )
      );
   }
}

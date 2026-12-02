package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;

public class TryLaySpawnOnWaterNearLand {
   public static BehaviorControl<LivingEntity> create(Block arg0_m67132c0c82e3a09a) {
      return BehaviorBuilder.create(
         arg1_m5c70eb1def1578d5 -> arg1_m5c70eb1def1578d5.group(
               arg1_m5c70eb1def1578d5.absent(MemoryModuleType.ATTACK_TARGET),
               arg1_m5c70eb1def1578d5.present(MemoryModuleType.WALK_TARGET),
               arg1_m5c70eb1def1578d5.present(MemoryModuleType.IS_PREGNANT)
            )
            .apply(
               arg1_m5c70eb1def1578d5,
               (arg1_m6ba5ddbd5c695db0, arg2_m6ba5ddbd5c695db0, arg3_m6ba5ddbd5c695db0) -> (arg2_ma02eb7b019c7e36f, arg3_ma02eb7b019c7e36f, arg4_ma02eb7b019c7e36f) -> {
                  if (!arg3_ma02eb7b019c7e36f.isInWater() && arg3_ma02eb7b019c7e36f.onGround()) {
                     BlockPos local6_1_ma02eb7b019c7e36f = arg3_ma02eb7b019c7e36f.blockPosition().below();

                     for (Direction local8_3_ma02eb7b019c7e36f : Direction.Plane.HORIZONTAL) {
                        BlockPos local9_4_ma02eb7b019c7e36f = local6_1_ma02eb7b019c7e36f.relative(local8_3_ma02eb7b019c7e36f);
                        if (arg2_ma02eb7b019c7e36f.getBlockState(local9_4_ma02eb7b019c7e36f)
                              .getCollisionShape(arg2_ma02eb7b019c7e36f, local9_4_ma02eb7b019c7e36f)
                              .getFaceShape(Direction.UP)
                              .isEmpty()
                           && arg2_ma02eb7b019c7e36f.getFluidState(local9_4_ma02eb7b019c7e36f).is(Fluids.WATER)) {
                           BlockPos local10_5_ma02eb7b019c7e36f = local9_4_ma02eb7b019c7e36f.above();
                           if (arg2_ma02eb7b019c7e36f.getBlockState(local10_5_ma02eb7b019c7e36f).isAir()) {
                              BlockState local11_6_ma02eb7b019c7e36f = arg0_m67132c0c82e3a09a.defaultBlockState();
                              arg2_ma02eb7b019c7e36f.setBlock(local10_5_ma02eb7b019c7e36f, local11_6_ma02eb7b019c7e36f, 3);
                              arg2_ma02eb7b019c7e36f.gameEvent(
                                 GameEvent.BLOCK_PLACE, local10_5_ma02eb7b019c7e36f, GameEvent.Context.of(arg3_ma02eb7b019c7e36f, local11_6_ma02eb7b019c7e36f)
                              );
                              arg2_ma02eb7b019c7e36f.playSound(null, arg3_ma02eb7b019c7e36f, SoundEvents.FROG_LAY_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
                              arg3_m6ba5ddbd5c695db0.erase();
                              return true;
                           }
                        }
                     }

                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}

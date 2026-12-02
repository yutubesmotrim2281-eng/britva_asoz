package net.minecraft.world.phys.shapes;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public interface CollisionContext {
   boolean canStandOnFluid(FluidState var1, FluidState var2);

   VoxelShape getCollisionShape(BlockState var1, CollisionGetter var2, BlockPos var3);

   static CollisionContext empty() {
      return EntityCollisionContext.EMPTY;
   }

   static CollisionContext of(Entity arg0_m93633a48bce097ce) {
      Objects.requireNonNull(arg0_m93633a48bce097ce);

      return switch (arg0_m93633a48bce097ce) {
         case AbstractMinecart local3_3_m93633a48bce097ce -> AbstractMinecart.useExperimentalMovement(local3_3_m93633a48bce097ce.level())
            ? new MinecartCollisionContext(local3_3_m93633a48bce097ce, false)
            : new EntityCollisionContext(arg0_m93633a48bce097ce, false);
         default -> new EntityCollisionContext(arg0_m93633a48bce097ce, false);
      };
   }

   static CollisionContext of(Entity arg0_m1d572a3e1dedf4a3, boolean arg1_m1d572a3e1dedf4a3) {
      return new EntityCollisionContext(arg0_m1d572a3e1dedf4a3, arg1_m1d572a3e1dedf4a3);
   }

   boolean isAbove(VoxelShape var1, BlockPos var2, boolean var3);

   boolean isHoldingItem(Item var1);

   boolean isDescending();
}

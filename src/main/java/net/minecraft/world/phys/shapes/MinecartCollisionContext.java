package net.minecraft.world.phys.shapes;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;

public class MinecartCollisionContext extends EntityCollisionContext {
   @Nullable
   private BlockPos ingoreBelow;
   @Nullable
   private BlockPos slopeIgnore;

   @Override
   public VoxelShape getCollisionShape(BlockState arg0_m6105bcbae10dacfc, CollisionGetter arg1_m6105bcbae10dacfc, BlockPos arg2_m6105bcbae10dacfc) {
      return !arg2_m6105bcbae10dacfc.equals(this.ingoreBelow) && !arg2_m6105bcbae10dacfc.equals(this.slopeIgnore)
         ? super.getCollisionShape(arg0_m6105bcbae10dacfc, arg1_m6105bcbae10dacfc, arg2_m6105bcbae10dacfc)
         : Shapes.empty();
   }

   protected MinecartCollisionContext(AbstractMinecart arg0_m67d9ec729955f675, boolean arg1_m67d9ec729955f675) {
      super(arg0_m67d9ec729955f675, arg1_m67d9ec729955f675);
      this.setupContext(arg0_m67d9ec729955f675);
   }

   private void setupContext(AbstractMinecart arg0_m4d6f3b93f8366c6b) {
      BlockPos local2_1_m4d6f3b93f8366c6b = arg0_m4d6f3b93f8366c6b.getCurrentBlockPosOrRailBelow();
      BlockState local3_2_m4d6f3b93f8366c6b = arg0_m4d6f3b93f8366c6b.level().getBlockState(local2_1_m4d6f3b93f8366c6b);
      boolean local4_3_m4d6f3b93f8366c6b = BaseRailBlock.isRail(local3_2_m4d6f3b93f8366c6b);
      if (local4_3_m4d6f3b93f8366c6b) {
         this.ingoreBelow = local2_1_m4d6f3b93f8366c6b.below();
         RailShape local5_4_m4d6f3b93f8366c6b = local3_2_m4d6f3b93f8366c6b.getValue(((BaseRailBlock)local3_2_m4d6f3b93f8366c6b.getBlock()).getShapeProperty());
         if (local5_4_m4d6f3b93f8366c6b.isSlope()) {
            this.slopeIgnore = switch (local5_4_m4d6f3b93f8366c6b) {
               case ASCENDING_EAST -> local2_1_m4d6f3b93f8366c6b.east();
               case ASCENDING_WEST -> local2_1_m4d6f3b93f8366c6b.west();
               case ASCENDING_NORTH -> local2_1_m4d6f3b93f8366c6b.north();
               case ASCENDING_SOUTH -> local2_1_m4d6f3b93f8366c6b.south();
               default -> null;
            };
         }
      }
   }
}

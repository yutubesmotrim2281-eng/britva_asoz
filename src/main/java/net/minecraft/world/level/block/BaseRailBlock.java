package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BaseRailBlock extends Block implements SimpleWaterloggedBlock {
   protected static final VoxelShape FLAT_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
   protected static final VoxelShape HALF_BLOCK_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private final boolean isStraight;

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m267715301d6bbc86) {
      FluidState local2_1_m267715301d6bbc86 = arg0_m267715301d6bbc86.getLevel().getFluidState(arg0_m267715301d6bbc86.getClickedPos());
      boolean local3_4_m267715301d6bbc86 = local2_1_m267715301d6bbc86.getType() == Fluids.WATER;
      BlockState local4_5_m267715301d6bbc86 = super.defaultBlockState();
      Direction local5_6_m267715301d6bbc86 = arg0_m267715301d6bbc86.getHorizontalDirection();
      boolean local6_10_m267715301d6bbc86 = local5_6_m267715301d6bbc86 == Direction.EAST || local5_6_m267715301d6bbc86 == Direction.WEST;
      return local4_5_m267715301d6bbc86.setValue(this.getShapeProperty(), local6_10_m267715301d6bbc86 ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH)
         .setValue(WATERLOGGED, local3_4_m267715301d6bbc86);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m6a2a6f1edf9b53d8, BlockGetter arg1_m6a2a6f1edf9b53d8, BlockPos arg2_m6a2a6f1edf9b53d8, CollisionContext arg3_m6a2a6f1edf9b53d8
   ) {
      RailShape local5_3_m6a2a6f1edf9b53d8 = arg0_m6a2a6f1edf9b53d8.is(this) ? arg0_m6a2a6f1edf9b53d8.getValue(this.getShapeProperty()) : null;
      return local5_3_m6a2a6f1edf9b53d8 != null && local5_3_m6a2a6f1edf9b53d8.isSlope() ? HALF_BLOCK_AABB : FLAT_AABB;
   }

   @Override
   protected void onPlace(
      BlockState arg0_m87886015f7d9cb21,
      Level arg1_m87886015f7d9cb21,
      BlockPos arg2_m87886015f7d9cb21,
      BlockState arg3_m87886015f7d9cb21,
      boolean arg4_m87886015f7d9cb21
   ) {
      if (!arg3_m87886015f7d9cb21.is(arg0_m87886015f7d9cb21.getBlock())) {
         this.updateState(arg0_m87886015f7d9cb21, arg1_m87886015f7d9cb21, arg2_m87886015f7d9cb21, arg4_m87886015f7d9cb21);
      }
   }

   private static boolean shouldBeRemoved(BlockPos arg0_m1eb3272d7015eb23, Level arg1_m1eb3272d7015eb23, RailShape arg2_m1eb3272d7015eb23) {
      if (!canSupportRigidBlock(arg1_m1eb3272d7015eb23, arg0_m1eb3272d7015eb23.below())) {
         return true;
      }

      switch (arg2_m1eb3272d7015eb23) {
         case ASCENDING_EAST:
            return !canSupportRigidBlock(arg1_m1eb3272d7015eb23, arg0_m1eb3272d7015eb23.east());
         case ASCENDING_WEST:
            return !canSupportRigidBlock(arg1_m1eb3272d7015eb23, arg0_m1eb3272d7015eb23.west());
         case ASCENDING_NORTH:
            return !canSupportRigidBlock(arg1_m1eb3272d7015eb23, arg0_m1eb3272d7015eb23.north());
         case ASCENDING_SOUTH:
            return !canSupportRigidBlock(arg1_m1eb3272d7015eb23, arg0_m1eb3272d7015eb23.south());
         default:
            return false;
      }
   }

   public abstract Property<RailShape> getShapeProperty();

   @Override
   protected boolean canSurvive(BlockState arg0_m7c7dd9aff69c827f, LevelReader arg1_m7c7dd9aff69c827f, BlockPos arg2_m7c7dd9aff69c827f) {
      return canSupportRigidBlock(arg1_m7c7dd9aff69c827f, arg2_m7c7dd9aff69c827f.below());
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m8bde392b00702731,
      LevelReader arg1_m8bde392b00702731,
      ScheduledTickAccess arg2_m8bde392b00702731,
      BlockPos arg3_m8bde392b00702731,
      Direction arg4_m8bde392b00702731,
      BlockPos arg5_m8bde392b00702731,
      BlockState arg6_m8bde392b00702731,
      RandomSource arg7_m8bde392b00702731
   ) {
      if (arg0_m8bde392b00702731.getValue(WATERLOGGED)) {
         arg2_m8bde392b00702731.scheduleTick(arg3_m8bde392b00702731, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m8bde392b00702731));
      }

      return super.updateShape(
         arg0_m8bde392b00702731,
         arg1_m8bde392b00702731,
         arg2_m8bde392b00702731,
         arg3_m8bde392b00702731,
         arg4_m8bde392b00702731,
         arg5_m8bde392b00702731,
         arg6_m8bde392b00702731,
         arg7_m8bde392b00702731
      );
   }

   public static boolean isRail(BlockState arg0_md509682c2e6883ed) {
      return arg0_md509682c2e6883ed.is(BlockTags.RAILS) && arg0_md509682c2e6883ed.getBlock() instanceof BaseRailBlock;
   }

   protected BlockState updateState(
      BlockState arg0_m665b724c37996c3d, Level arg1_m665b724c37996c3d, BlockPos arg2_m665b724c37996c3d, boolean arg3_m665b724c37996c3d
   ) {
      arg0_m665b724c37996c3d = this.updateDir(arg1_m665b724c37996c3d, arg2_m665b724c37996c3d, arg0_m665b724c37996c3d, true);
      if (this.isStraight) {
         arg1_m665b724c37996c3d.neighborChanged(arg0_m665b724c37996c3d, arg2_m665b724c37996c3d, this, null, arg3_m665b724c37996c3d);
      }

      return arg0_m665b724c37996c3d;
   }

   public boolean isStraight() {
      return this.isStraight;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m4282515c18a1dc12,
      Level arg1_m4282515c18a1dc12,
      BlockPos arg2_m4282515c18a1dc12,
      Block arg3_m4282515c18a1dc12,
      @Nullable Orientation arg4_m4282515c18a1dc12,
      boolean arg5_m4282515c18a1dc12
   ) {
      if (!arg1_m4282515c18a1dc12.isClientSide && arg1_m4282515c18a1dc12.getBlockState(arg2_m4282515c18a1dc12).is(this)) {
         RailShape local7_1_m4282515c18a1dc12 = arg0_m4282515c18a1dc12.getValue(this.getShapeProperty());
         if (shouldBeRemoved(arg2_m4282515c18a1dc12, arg1_m4282515c18a1dc12, local7_1_m4282515c18a1dc12)) {
            dropResources(arg0_m4282515c18a1dc12, arg1_m4282515c18a1dc12, arg2_m4282515c18a1dc12);
            arg1_m4282515c18a1dc12.removeBlock(arg2_m4282515c18a1dc12, arg5_m4282515c18a1dc12);
         } else {
            this.updateState(arg0_m4282515c18a1dc12, arg1_m4282515c18a1dc12, arg2_m4282515c18a1dc12, arg3_m4282515c18a1dc12);
         }
      }
   }

   protected BaseRailBlock(boolean arg0_m3ecee4c71195a05b, BlockBehaviour.Properties arg1_m3ecee4c71195a05b) {
      super(arg1_m3ecee4c71195a05b);
      this.isStraight = arg0_m3ecee4c71195a05b;
   }

   protected BlockState updateDir(
      Level arg0_medb12c65b681756e, BlockPos arg1_medb12c65b681756e, BlockState arg2_medb12c65b681756e, boolean arg3_medb12c65b681756e
   ) {
      if (arg0_medb12c65b681756e.isClientSide) {
         return arg2_medb12c65b681756e;
      }

      RailShape local5_2_medb12c65b681756e = arg2_medb12c65b681756e.getValue(this.getShapeProperty());
      return new RailState(arg0_medb12c65b681756e, arg1_medb12c65b681756e, arg2_medb12c65b681756e)
         .place(arg0_medb12c65b681756e.hasNeighborSignal(arg1_medb12c65b681756e), arg3_medb12c65b681756e, local5_2_medb12c65b681756e)
         .getState();
   }

   @Override
   protected void onRemove(
      BlockState arg0_m2d910bc8574a817c,
      Level arg1_m2d910bc8574a817c,
      BlockPos arg2_m2d910bc8574a817c,
      BlockState arg3_m2d910bc8574a817c,
      boolean arg4_m2d910bc8574a817c
   ) {
      if (!arg4_m2d910bc8574a817c) {
         super.onRemove(arg0_m2d910bc8574a817c, arg1_m2d910bc8574a817c, arg2_m2d910bc8574a817c, arg3_m2d910bc8574a817c, arg4_m2d910bc8574a817c);
         if (arg0_m2d910bc8574a817c.getValue(this.getShapeProperty()).isSlope()) {
            arg1_m2d910bc8574a817c.updateNeighborsAt(arg2_m2d910bc8574a817c.above(), this);
         }

         if (this.isStraight) {
            arg1_m2d910bc8574a817c.updateNeighborsAt(arg2_m2d910bc8574a817c, this);
            arg1_m2d910bc8574a817c.updateNeighborsAt(arg2_m2d910bc8574a817c.below(), this);
         }
      }
   }

   @Override
   protected abstract MapCodec<? extends BaseRailBlock> codec();

   protected void updateState(BlockState arg0_ma04fc45733bb35f6, Level arg1_ma04fc45733bb35f6, BlockPos arg2_ma04fc45733bb35f6, Block arg3_ma04fc45733bb35f6) {
   }

   public static boolean isRail(Level arg0_mdd949e82d827dead, BlockPos arg1_mdd949e82d827dead) {
      return isRail(arg0_mdd949e82d827dead.getBlockState(arg1_mdd949e82d827dead));
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_md9da5fb6e956c80a) {
      return arg0_md9da5fb6e956c80a.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_md9da5fb6e956c80a);
   }
}

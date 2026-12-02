package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.MinecartCommandBlock;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;

public class DetectorRailBlock extends BaseRailBlock {
   public static final MapCodec<DetectorRailBlock> CODEC = simpleCodec(DetectorRailBlock::new);
   public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final int PRESSED_CHECK_PERIOD = 20;

   @Override
   public Property<RailShape> getShapeProperty() {
      return SHAPE;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m46db37eb7e71c37a) {
      return true;
   }

   @Override
   protected BlockState rotate(BlockState arg0_m012c3fd1fd83a750, Rotation arg1_m012c3fd1fd83a750) {
      switch (arg1_m012c3fd1fd83a750) {
         case CLOCKWISE_180:
            switch ((RailShape)arg0_m012c3fd1fd83a750.getValue(SHAPE)) {
               case ASCENDING_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case ASCENDING_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case ASCENDING_NORTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_SOUTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case SOUTH_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_WEST);
               case SOUTH_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_EAST);
               case NORTH_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.SOUTH_WEST);
            }
         case COUNTERCLOCKWISE_90:
            switch ((RailShape)arg0_m012c3fd1fd83a750.getValue(SHAPE)) {
               case ASCENDING_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case ASCENDING_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_NORTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case ASCENDING_SOUTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case SOUTH_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_EAST);
               case SOUTH_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.SOUTH_WEST);
               case NORTH_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_WEST);
               case NORTH_SOUTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.EAST_WEST);
               case EAST_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_SOUTH);
            }
         case CLOCKWISE_90:
            switch ((RailShape)arg0_m012c3fd1fd83a750.getValue(SHAPE)) {
               case ASCENDING_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case ASCENDING_NORTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case ASCENDING_SOUTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case SOUTH_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.SOUTH_WEST);
               case SOUTH_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_WEST);
               case NORTH_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_EAST);
               case NORTH_EAST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_SOUTH:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.EAST_WEST);
               case EAST_WEST:
                  return arg0_m012c3fd1fd83a750.setValue(SHAPE, RailShape.NORTH_SOUTH);
            }
         default:
            return arg0_m012c3fd1fd83a750;
      }
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_me12f1471ebcaad8a) {
      return true;
   }

   private AABB getSearchBB(BlockPos arg0_m4dd8638c8c41071f) {
      double local2_1_m4dd8638c8c41071f = 0.2;
      return new AABB(
         arg0_m4dd8638c8c41071f.getX() + 0.2,
         arg0_m4dd8638c8c41071f.getY(),
         arg0_m4dd8638c8c41071f.getZ() + 0.2,
         arg0_m4dd8638c8c41071f.getX() + 1 - 0.2,
         arg0_m4dd8638c8c41071f.getY() + 1 - 0.2,
         arg0_m4dd8638c8c41071f.getZ() + 1 - 0.2
      );
   }

   private <T extends AbstractMinecart> List<T> getInteractingMinecartOfType(
      Level arg0_m49fea934959b1c25, BlockPos arg1_m49fea934959b1c25, Class<T> arg2_m49fea934959b1c25, Predicate<Entity> arg3_m49fea934959b1c25
   ) {
      return arg0_m49fea934959b1c25.getEntitiesOfClass(arg2_m49fea934959b1c25, this.getSearchBB(arg1_m49fea934959b1c25), arg3_m49fea934959b1c25);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m28124a2ef87f60d6, Mirror arg1_m28124a2ef87f60d6) {
      RailShape local3_1_m28124a2ef87f60d6 = arg0_m28124a2ef87f60d6.getValue(SHAPE);
      switch (arg1_m28124a2ef87f60d6) {
         case LEFT_RIGHT:
            switch (local3_1_m28124a2ef87f60d6) {
               case ASCENDING_NORTH:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.ASCENDING_SOUTH);
               case ASCENDING_SOUTH:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.ASCENDING_NORTH);
               case SOUTH_EAST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.NORTH_EAST);
               case SOUTH_WEST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.NORTH_WEST);
               case NORTH_WEST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.SOUTH_WEST);
               case NORTH_EAST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.SOUTH_EAST);
               default:
                  return super.mirror(arg0_m28124a2ef87f60d6, arg1_m28124a2ef87f60d6);
            }
         case FRONT_BACK:
            switch (local3_1_m28124a2ef87f60d6) {
               case ASCENDING_EAST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.ASCENDING_WEST);
               case ASCENDING_WEST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.ASCENDING_EAST);
               case ASCENDING_NORTH:
               case ASCENDING_SOUTH:
               default:
                  break;
               case SOUTH_EAST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.SOUTH_WEST);
               case SOUTH_WEST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.SOUTH_EAST);
               case NORTH_WEST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.NORTH_EAST);
               case NORTH_EAST:
                  return arg0_m28124a2ef87f60d6.setValue(SHAPE, RailShape.NORTH_WEST);
            }
         default:
            return super.mirror(arg0_m28124a2ef87f60d6, arg1_m28124a2ef87f60d6);
      }
   }

   public DetectorRailBlock(BlockBehaviour.Properties arg0_mb859fcab860c47e6) {
      super(true, arg0_mb859fcab860c47e6);
      this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false).setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(WATERLOGGED, false));
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_m0d0212c07471f31b, BlockGetter arg1_m0d0212c07471f31b, BlockPos arg2_m0d0212c07471f31b, Direction arg3_m0d0212c07471f31b
   ) {
      if (!arg0_m0d0212c07471f31b.getValue(POWERED)) {
         return 0;
      } else {
         return arg3_m0d0212c07471f31b == Direction.UP ? 15 : 0;
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m2f7d3fccb8b32bca) {
      arg0_m2f7d3fccb8b32bca.add(SHAPE, POWERED, WATERLOGGED);
   }

   @Override
   public MapCodec<DetectorRailBlock> codec() {
      return CODEC;
   }

   @Override
   protected void onPlace(
      BlockState arg0_mc961e80243f6fc3a,
      Level arg1_mc961e80243f6fc3a,
      BlockPos arg2_mc961e80243f6fc3a,
      BlockState arg3_mc961e80243f6fc3a,
      boolean arg4_mc961e80243f6fc3a
   ) {
      if (!arg3_mc961e80243f6fc3a.is(arg0_mc961e80243f6fc3a.getBlock())) {
         BlockState local6_1_mc961e80243f6fc3a = this.updateState(
            arg0_mc961e80243f6fc3a, arg1_mc961e80243f6fc3a, arg2_mc961e80243f6fc3a, arg4_mc961e80243f6fc3a
         );
         this.checkPressed(arg1_mc961e80243f6fc3a, arg2_mc961e80243f6fc3a, local6_1_mc961e80243f6fc3a);
      }
   }

   @Override
   protected void tick(
      BlockState arg0_md4a2ebfb8373a386, ServerLevel arg1_md4a2ebfb8373a386, BlockPos arg2_md4a2ebfb8373a386, RandomSource arg3_md4a2ebfb8373a386
   ) {
      if (arg0_md4a2ebfb8373a386.getValue(POWERED)) {
         this.checkPressed(arg1_md4a2ebfb8373a386, arg2_md4a2ebfb8373a386, arg0_md4a2ebfb8373a386);
      }
   }

   @Override
   protected int getSignal(
      BlockState arg0_ma38766265f5a9ed5, BlockGetter arg1_ma38766265f5a9ed5, BlockPos arg2_ma38766265f5a9ed5, Direction arg3_ma38766265f5a9ed5
   ) {
      return arg0_ma38766265f5a9ed5.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_mafa6988d2308dac6, Level arg1_mafa6988d2308dac6, BlockPos arg2_mafa6988d2308dac6) {
      if (arg0_mafa6988d2308dac6.getValue(POWERED)) {
         List<MinecartCommandBlock> local4_1_mafa6988d2308dac6 = this.getInteractingMinecartOfType(
            arg1_mafa6988d2308dac6, arg2_mafa6988d2308dac6, MinecartCommandBlock.class, arg0_m23ea820456fe364d -> true
         );
         if (!local4_1_mafa6988d2308dac6.isEmpty()) {
            return local4_1_mafa6988d2308dac6.get(0).getCommandBlock().getSuccessCount();
         }

         List<AbstractMinecart> local5_3_mafa6988d2308dac6 = this.getInteractingMinecartOfType(
            arg1_mafa6988d2308dac6, arg2_mafa6988d2308dac6, AbstractMinecart.class, EntitySelector.CONTAINER_ENTITY_SELECTOR
         );
         if (!local5_3_mafa6988d2308dac6.isEmpty()) {
            return AbstractContainerMenu.getRedstoneSignalFromContainer((Container)local5_3_mafa6988d2308dac6.get(0));
         }
      }

      return 0;
   }

   @Override
   protected void entityInside(BlockState arg0_m7243aae2a9e47996, Level arg1_m7243aae2a9e47996, BlockPos arg2_m7243aae2a9e47996, Entity arg3_m7243aae2a9e47996) {
      if (!arg1_m7243aae2a9e47996.isClientSide && !arg0_m7243aae2a9e47996.getValue(POWERED)) {
         this.checkPressed(arg1_m7243aae2a9e47996, arg2_m7243aae2a9e47996, arg0_m7243aae2a9e47996);
      }
   }

   protected void updatePowerToConnected(
      Level arg0_m0af86f147c33d761, BlockPos arg1_m0af86f147c33d761, BlockState arg2_m0af86f147c33d761, boolean arg3_m0af86f147c33d761
   ) {
      RailState local5_1_m0af86f147c33d761 = new RailState(arg0_m0af86f147c33d761, arg1_m0af86f147c33d761, arg2_m0af86f147c33d761);

      for (BlockPos local7_3_m0af86f147c33d761 : local5_1_m0af86f147c33d761.getConnections()) {
         BlockState local8_4_m0af86f147c33d761 = arg0_m0af86f147c33d761.getBlockState(local7_3_m0af86f147c33d761);
         arg0_m0af86f147c33d761.neighborChanged(local8_4_m0af86f147c33d761, local7_3_m0af86f147c33d761, local8_4_m0af86f147c33d761.getBlock(), null, false);
      }
   }

   private void checkPressed(Level arg0_mede41fda89523a28, BlockPos arg1_mede41fda89523a28, BlockState arg2_mede41fda89523a28) {
      if (this.canSurvive(arg2_mede41fda89523a28, arg0_mede41fda89523a28, arg1_mede41fda89523a28)) {
         boolean local4_1_mede41fda89523a28 = arg2_mede41fda89523a28.getValue(POWERED);
         boolean local5_2_mede41fda89523a28 = false;
         List<AbstractMinecart> local6_3_mede41fda89523a28 = this.getInteractingMinecartOfType(
            arg0_mede41fda89523a28, arg1_mede41fda89523a28, AbstractMinecart.class, arg0_macccd1a1b1265f9f -> true
         );
         if (!local6_3_mede41fda89523a28.isEmpty()) {
            local5_2_mede41fda89523a28 = true;
         }

         if (local5_2_mede41fda89523a28 && !local4_1_mede41fda89523a28) {
            BlockState local7_5_mede41fda89523a28 = arg2_mede41fda89523a28.setValue(POWERED, true);
            arg0_mede41fda89523a28.setBlock(arg1_mede41fda89523a28, local7_5_mede41fda89523a28, 3);
            this.updatePowerToConnected(arg0_mede41fda89523a28, arg1_mede41fda89523a28, local7_5_mede41fda89523a28, true);
            arg0_mede41fda89523a28.updateNeighborsAt(arg1_mede41fda89523a28, this);
            arg0_mede41fda89523a28.updateNeighborsAt(arg1_mede41fda89523a28.below(), this);
            arg0_mede41fda89523a28.setBlocksDirty(arg1_mede41fda89523a28, arg2_mede41fda89523a28, local7_5_mede41fda89523a28);
         }

         if (!local5_2_mede41fda89523a28 && local4_1_mede41fda89523a28) {
            BlockState local7_7_mede41fda89523a28 = arg2_mede41fda89523a28.setValue(POWERED, false);
            arg0_mede41fda89523a28.setBlock(arg1_mede41fda89523a28, local7_7_mede41fda89523a28, 3);
            this.updatePowerToConnected(arg0_mede41fda89523a28, arg1_mede41fda89523a28, local7_7_mede41fda89523a28, false);
            arg0_mede41fda89523a28.updateNeighborsAt(arg1_mede41fda89523a28, this);
            arg0_mede41fda89523a28.updateNeighborsAt(arg1_mede41fda89523a28.below(), this);
            arg0_mede41fda89523a28.setBlocksDirty(arg1_mede41fda89523a28, arg2_mede41fda89523a28, local7_7_mede41fda89523a28);
         }

         if (local5_2_mede41fda89523a28) {
            arg0_mede41fda89523a28.scheduleTick(arg1_mede41fda89523a28, this, 20);
         }

         arg0_mede41fda89523a28.updateNeighbourForOutputSignal(arg1_mede41fda89523a28, this);
      }
   }
}

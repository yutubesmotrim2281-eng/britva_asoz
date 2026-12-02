package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class IronBarsBlock extends CrossCollisionBlock {
   public static final MapCodec<IronBarsBlock> CODEC = simpleCodec(IronBarsBlock::new);

   @Override
   public MapCodec<? extends IronBarsBlock> codec() {
      return CODEC;
   }

   public final boolean attachsTo(BlockState arg0_mf63fd00f9c382731, boolean arg1_mf63fd00f9c382731) {
      return !isExceptionForConnection(arg0_mf63fd00f9c382731) && arg1_mf63fd00f9c382731
         || arg0_mf63fd00f9c382731.getBlock() instanceof IronBarsBlock
         || arg0_mf63fd00f9c382731.is(BlockTags.WALLS);
   }

   @Override
   protected VoxelShape getVisualShape(
      BlockState arg0_m73f376c58b721379, BlockGetter arg1_m73f376c58b721379, BlockPos arg2_m73f376c58b721379, CollisionContext arg3_m73f376c58b721379
   ) {
      return Shapes.empty();
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m6ca2e78520a45a46) {
      arg0_m6ca2e78520a45a46.add(NORTH, EAST, WEST, SOUTH, WATERLOGGED);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mcc9aab9ebc7e4daf) {
      BlockGetter local2_1_mcc9aab9ebc7e4daf = arg0_mcc9aab9ebc7e4daf.getLevel();
      BlockPos local3_2_mcc9aab9ebc7e4daf = arg0_mcc9aab9ebc7e4daf.getClickedPos();
      FluidState local4_3_mcc9aab9ebc7e4daf = arg0_mcc9aab9ebc7e4daf.getLevel().getFluidState(arg0_mcc9aab9ebc7e4daf.getClickedPos());
      BlockPos local5_4_mcc9aab9ebc7e4daf = local3_2_mcc9aab9ebc7e4daf.north();
      BlockPos local6_5_mcc9aab9ebc7e4daf = local3_2_mcc9aab9ebc7e4daf.south();
      BlockPos local7_6_mcc9aab9ebc7e4daf = local3_2_mcc9aab9ebc7e4daf.west();
      BlockPos local8_7_mcc9aab9ebc7e4daf = local3_2_mcc9aab9ebc7e4daf.east();
      BlockState local9_8_mcc9aab9ebc7e4daf = local2_1_mcc9aab9ebc7e4daf.getBlockState(local5_4_mcc9aab9ebc7e4daf);
      BlockState local10_9_mcc9aab9ebc7e4daf = local2_1_mcc9aab9ebc7e4daf.getBlockState(local6_5_mcc9aab9ebc7e4daf);
      BlockState local11_10_mcc9aab9ebc7e4daf = local2_1_mcc9aab9ebc7e4daf.getBlockState(local7_6_mcc9aab9ebc7e4daf);
      BlockState local12_11_mcc9aab9ebc7e4daf = local2_1_mcc9aab9ebc7e4daf.getBlockState(local8_7_mcc9aab9ebc7e4daf);
      return this.defaultBlockState()
         .setValue(
            NORTH,
            this.attachsTo(
               local9_8_mcc9aab9ebc7e4daf, local9_8_mcc9aab9ebc7e4daf.isFaceSturdy(local2_1_mcc9aab9ebc7e4daf, local5_4_mcc9aab9ebc7e4daf, Direction.SOUTH)
            )
         )
         .setValue(
            SOUTH,
            this.attachsTo(
               local10_9_mcc9aab9ebc7e4daf, local10_9_mcc9aab9ebc7e4daf.isFaceSturdy(local2_1_mcc9aab9ebc7e4daf, local6_5_mcc9aab9ebc7e4daf, Direction.NORTH)
            )
         )
         .setValue(
            WEST,
            this.attachsTo(
               local11_10_mcc9aab9ebc7e4daf, local11_10_mcc9aab9ebc7e4daf.isFaceSturdy(local2_1_mcc9aab9ebc7e4daf, local7_6_mcc9aab9ebc7e4daf, Direction.EAST)
            )
         )
         .setValue(
            EAST,
            this.attachsTo(
               local12_11_mcc9aab9ebc7e4daf, local12_11_mcc9aab9ebc7e4daf.isFaceSturdy(local2_1_mcc9aab9ebc7e4daf, local8_7_mcc9aab9ebc7e4daf, Direction.WEST)
            )
         )
         .setValue(WATERLOGGED, local4_3_mcc9aab9ebc7e4daf.getType() == Fluids.WATER);
   }

   @Override
   protected boolean skipRendering(BlockState arg0_m33dac14d3e2a55ee, BlockState arg1_m33dac14d3e2a55ee, Direction arg2_m33dac14d3e2a55ee) {
      if (arg1_m33dac14d3e2a55ee.is(this)) {
         if (!arg2_m33dac14d3e2a55ee.getAxis().isHorizontal()) {
            return true;
         }

         if (arg0_m33dac14d3e2a55ee.getValue(PROPERTY_BY_DIRECTION.get(arg2_m33dac14d3e2a55ee))
            && arg1_m33dac14d3e2a55ee.getValue(PROPERTY_BY_DIRECTION.get(arg2_m33dac14d3e2a55ee.getOpposite()))) {
            return true;
         }
      }

      return super.skipRendering(arg0_m33dac14d3e2a55ee, arg1_m33dac14d3e2a55ee, arg2_m33dac14d3e2a55ee);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m26775b1530b50735,
      LevelReader arg1_m26775b1530b50735,
      ScheduledTickAccess arg2_m26775b1530b50735,
      BlockPos arg3_m26775b1530b50735,
      Direction arg4_m26775b1530b50735,
      BlockPos arg5_m26775b1530b50735,
      BlockState arg6_m26775b1530b50735,
      RandomSource arg7_m26775b1530b50735
   ) {
      if (arg0_m26775b1530b50735.getValue(WATERLOGGED)) {
         arg2_m26775b1530b50735.scheduleTick(arg3_m26775b1530b50735, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m26775b1530b50735));
      }

      return arg4_m26775b1530b50735.getAxis().isHorizontal()
         ? arg0_m26775b1530b50735.setValue(
            PROPERTY_BY_DIRECTION.get(arg4_m26775b1530b50735),
            this.attachsTo(
               arg6_m26775b1530b50735,
               arg6_m26775b1530b50735.isFaceSturdy(arg1_m26775b1530b50735, arg5_m26775b1530b50735, arg4_m26775b1530b50735.getOpposite())
            )
         )
         : super.updateShape(
            arg0_m26775b1530b50735,
            arg1_m26775b1530b50735,
            arg2_m26775b1530b50735,
            arg3_m26775b1530b50735,
            arg4_m26775b1530b50735,
            arg5_m26775b1530b50735,
            arg6_m26775b1530b50735,
            arg7_m26775b1530b50735
         );
   }

   protected IronBarsBlock(BlockBehaviour.Properties arg0_m9791f4f983169779) {
      super(1.0F, 1.0F, 16.0F, 16.0F, 16.0F, arg0_m9791f4f983169779);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(WATERLOGGED, false)
      );
   }
}

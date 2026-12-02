package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ScaffoldingBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<ScaffoldingBlock> CODEC = simpleCodec(ScaffoldingBlock::new);
   private static final int TICK_DELAY = 1;
   private static final VoxelShape STABLE_SHAPE;
   private static final VoxelShape UNSTABLE_SHAPE;
   private static final VoxelShape UNSTABLE_SHAPE_BOTTOM = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
   private static final VoxelShape BELOW_BLOCK = Shapes.block().move(0.0, -1.0, 0.0);
   public static final int STABILITY_MAX_DISTANCE = 7;
   public static final IntegerProperty DISTANCE = BlockStateProperties.STABILITY_DISTANCE;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;

   @Override
   protected boolean canSurvive(BlockState arg0_ma03d30ec127404a8, LevelReader arg1_ma03d30ec127404a8, BlockPos arg2_ma03d30ec127404a8) {
      return getDistance(arg1_ma03d30ec127404a8, arg2_ma03d30ec127404a8) < 7;
   }

   static {
      VoxelShape local0_0_m94a5c402eb779c3a = Block.box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0);
      VoxelShape local1_1_m94a5c402eb779c3a = Block.box(0.0, 0.0, 0.0, 2.0, 16.0, 2.0);
      VoxelShape local2_2_m94a5c402eb779c3a = Block.box(14.0, 0.0, 0.0, 16.0, 16.0, 2.0);
      VoxelShape local3_3_m94a5c402eb779c3a = Block.box(0.0, 0.0, 14.0, 2.0, 16.0, 16.0);
      VoxelShape local4_4_m94a5c402eb779c3a = Block.box(14.0, 0.0, 14.0, 16.0, 16.0, 16.0);
      STABLE_SHAPE = Shapes.or(
         local0_0_m94a5c402eb779c3a, local1_1_m94a5c402eb779c3a, local2_2_m94a5c402eb779c3a, local3_3_m94a5c402eb779c3a, local4_4_m94a5c402eb779c3a
      );
      VoxelShape local5_5_m94a5c402eb779c3a = Block.box(0.0, 0.0, 0.0, 2.0, 2.0, 16.0);
      VoxelShape local6_6_m94a5c402eb779c3a = Block.box(14.0, 0.0, 0.0, 16.0, 2.0, 16.0);
      VoxelShape local7_7_m94a5c402eb779c3a = Block.box(0.0, 0.0, 14.0, 16.0, 2.0, 16.0);
      VoxelShape local8_8_m94a5c402eb779c3a = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 2.0);
      UNSTABLE_SHAPE = Shapes.or(
         ScaffoldingBlock.UNSTABLE_SHAPE_BOTTOM,
         STABLE_SHAPE,
         local6_6_m94a5c402eb779c3a,
         local5_5_m94a5c402eb779c3a,
         local8_8_m94a5c402eb779c3a,
         local7_7_m94a5c402eb779c3a
      );
   }

   protected ScaffoldingBlock(BlockBehaviour.Properties arg0_m604848eb7be751f4) {
      super(arg0_m604848eb7be751f4);
      this.registerDefaultState(this.stateDefinition.any().setValue(DISTANCE, 7).setValue(WATERLOGGED, false).setValue(BOTTOM, false));
   }

   @Override
   protected VoxelShape getInteractionShape(BlockState arg0_m11dc1e41969847db, BlockGetter arg1_m11dc1e41969847db, BlockPos arg2_m11dc1e41969847db) {
      return Shapes.block();
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m31d9ccd76aa7b4a4,
      LevelReader arg1_m31d9ccd76aa7b4a4,
      ScheduledTickAccess arg2_m31d9ccd76aa7b4a4,
      BlockPos arg3_m31d9ccd76aa7b4a4,
      Direction arg4_m31d9ccd76aa7b4a4,
      BlockPos arg5_m31d9ccd76aa7b4a4,
      BlockState arg6_m31d9ccd76aa7b4a4,
      RandomSource arg7_m31d9ccd76aa7b4a4
   ) {
      if (arg0_m31d9ccd76aa7b4a4.getValue(WATERLOGGED)) {
         arg2_m31d9ccd76aa7b4a4.scheduleTick(arg3_m31d9ccd76aa7b4a4, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m31d9ccd76aa7b4a4));
      }

      if (!arg1_m31d9ccd76aa7b4a4.isClientSide()) {
         arg2_m31d9ccd76aa7b4a4.scheduleTick(arg3_m31d9ccd76aa7b4a4, this, 1);
      }

      return arg0_m31d9ccd76aa7b4a4;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_mf70ec9e69f79659d) {
      return arg0_mf70ec9e69f79659d.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_mf70ec9e69f79659d);
   }

   private boolean isBottom(BlockGetter arg0_m536f3d507130cdd8, BlockPos arg1_m536f3d507130cdd8, int arg2_m536f3d507130cdd8) {
      return arg2_m536f3d507130cdd8 > 0 && !arg0_m536f3d507130cdd8.getBlockState(arg1_m536f3d507130cdd8.below()).is(this);
   }

   @Override
   protected void tick(
      BlockState arg0_m652f48f0d0957ccd, ServerLevel arg1_m652f48f0d0957ccd, BlockPos arg2_m652f48f0d0957ccd, RandomSource arg3_m652f48f0d0957ccd
   ) {
      int local5_1_m652f48f0d0957ccd = getDistance(arg1_m652f48f0d0957ccd, arg2_m652f48f0d0957ccd);
      BlockState local6_2_m652f48f0d0957ccd = arg0_m652f48f0d0957ccd.setValue(DISTANCE, local5_1_m652f48f0d0957ccd)
         .setValue(BOTTOM, this.isBottom(arg1_m652f48f0d0957ccd, arg2_m652f48f0d0957ccd, local5_1_m652f48f0d0957ccd));
      if (local6_2_m652f48f0d0957ccd.getValue(DISTANCE) == 7) {
         if (arg0_m652f48f0d0957ccd.getValue(DISTANCE) == 7) {
            FallingBlockEntity.fall(arg1_m652f48f0d0957ccd, arg2_m652f48f0d0957ccd, local6_2_m652f48f0d0957ccd);
         } else {
            arg1_m652f48f0d0957ccd.destroyBlock(arg2_m652f48f0d0957ccd, true);
         }
      } else if (arg0_m652f48f0d0957ccd != local6_2_m652f48f0d0957ccd) {
         arg1_m652f48f0d0957ccd.setBlock(arg2_m652f48f0d0957ccd, local6_2_m652f48f0d0957ccd, 3);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m3c283f77496ec301, BlockGetter arg1_m3c283f77496ec301, BlockPos arg2_m3c283f77496ec301, CollisionContext arg3_m3c283f77496ec301
   ) {
      if (!arg3_m3c283f77496ec301.isHoldingItem(arg0_m3c283f77496ec301.getBlock().asItem())) {
         return arg0_m3c283f77496ec301.getValue(BOTTOM) ? UNSTABLE_SHAPE : STABLE_SHAPE;
      } else {
         return Shapes.block();
      }
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m7aef379dd75ca956, BlockGetter arg1_m7aef379dd75ca956, BlockPos arg2_m7aef379dd75ca956, CollisionContext arg3_m7aef379dd75ca956
   ) {
      if (arg3_m7aef379dd75ca956.isAbove(Shapes.block(), arg2_m7aef379dd75ca956, true) && !arg3_m7aef379dd75ca956.isDescending()) {
         return STABLE_SHAPE;
      } else {
         return arg0_m7aef379dd75ca956.getValue(DISTANCE) != 0
               && arg0_m7aef379dd75ca956.getValue(BOTTOM)
               && arg3_m7aef379dd75ca956.isAbove(BELOW_BLOCK, arg2_m7aef379dd75ca956, true)
            ? UNSTABLE_SHAPE_BOTTOM
            : Shapes.empty();
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mdc5c693df2df225d) {
      arg0_mdc5c693df2df225d.add(DISTANCE, WATERLOGGED, BOTTOM);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m282e5d04526a42da) {
      BlockPos local2_1_m282e5d04526a42da = arg0_m282e5d04526a42da.getClickedPos();
      Level local3_2_m282e5d04526a42da = arg0_m282e5d04526a42da.getLevel();
      int local4_3_m282e5d04526a42da = getDistance(local3_2_m282e5d04526a42da, local2_1_m282e5d04526a42da);
      return this.defaultBlockState()
         .setValue(WATERLOGGED, local3_2_m282e5d04526a42da.getFluidState(local2_1_m282e5d04526a42da).getType() == Fluids.WATER)
         .setValue(DISTANCE, local4_3_m282e5d04526a42da)
         .setValue(BOTTOM, this.isBottom(local3_2_m282e5d04526a42da, local2_1_m282e5d04526a42da, local4_3_m282e5d04526a42da));
   }

   @Override
   public MapCodec<ScaffoldingBlock> codec() {
      return CODEC;
   }

   public static int getDistance(BlockGetter arg0_mdfa5b3f5ec00bd9b, BlockPos arg1_mdfa5b3f5ec00bd9b) {
      BlockPos.MutableBlockPos local2_1_mdfa5b3f5ec00bd9b = arg1_mdfa5b3f5ec00bd9b.mutable().move(Direction.DOWN);
      BlockState local3_2_mdfa5b3f5ec00bd9b = arg0_mdfa5b3f5ec00bd9b.getBlockState(local2_1_mdfa5b3f5ec00bd9b);
      int local4_3_mdfa5b3f5ec00bd9b = 7;
      if (local3_2_mdfa5b3f5ec00bd9b.is(Blocks.SCAFFOLDING)) {
         local4_3_mdfa5b3f5ec00bd9b = local3_2_mdfa5b3f5ec00bd9b.getValue(DISTANCE);
      } else if (local3_2_mdfa5b3f5ec00bd9b.isFaceSturdy(arg0_mdfa5b3f5ec00bd9b, local2_1_mdfa5b3f5ec00bd9b, Direction.UP)) {
         return 0;
      }

      for (Direction local6_7_mdfa5b3f5ec00bd9b : Direction.Plane.HORIZONTAL) {
         BlockState local7_8_mdfa5b3f5ec00bd9b = arg0_mdfa5b3f5ec00bd9b.getBlockState(
            local2_1_mdfa5b3f5ec00bd9b.setWithOffset(arg1_mdfa5b3f5ec00bd9b, local6_7_mdfa5b3f5ec00bd9b)
         );
         if (local7_8_mdfa5b3f5ec00bd9b.is(Blocks.SCAFFOLDING)) {
            local4_3_mdfa5b3f5ec00bd9b = Math.min(local4_3_mdfa5b3f5ec00bd9b, local7_8_mdfa5b3f5ec00bd9b.getValue(DISTANCE) + 1);
            if (local4_3_mdfa5b3f5ec00bd9b == 1) {
               break;
            }
         }
      }

      return local4_3_mdfa5b3f5ec00bd9b;
   }

   @Override
   protected void onPlace(
      BlockState arg0_m3e7205b3b226e665,
      Level arg1_m3e7205b3b226e665,
      BlockPos arg2_m3e7205b3b226e665,
      BlockState arg3_m3e7205b3b226e665,
      boolean arg4_m3e7205b3b226e665
   ) {
      if (!arg1_m3e7205b3b226e665.isClientSide) {
         arg1_m3e7205b3b226e665.scheduleTick(arg2_m3e7205b3b226e665, this, 1);
      }
   }

   @Override
   protected boolean canBeReplaced(BlockState arg0_m85d0133c8ffe14e8, BlockPlaceContext arg1_m85d0133c8ffe14e8) {
      return arg1_m85d0133c8ffe14e8.getItemInHand().is(this.asItem());
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PinkPetalsBlock extends BushBlock implements BonemealableBlock {
   public static final MapCodec<PinkPetalsBlock> CODEC = simpleCodec(PinkPetalsBlock::new);
   public static final int MIN_FLOWERS = 1;
   public static final int MAX_FLOWERS = 4;
   public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final IntegerProperty AMOUNT = BlockStateProperties.FLOWER_AMOUNT;
   private static final BiFunction<Direction, Integer, VoxelShape> SHAPE_BY_PROPERTIES = Util.memoize(
      (arg0_mc3536809c579a1fe, arg1_mc3536809c579a1fe) -> {
         VoxelShape[] local2_1_mc3536809c579a1fe = new VoxelShape[]{
            Block.box(8.0, 0.0, 8.0, 16.0, 3.0, 16.0),
            Block.box(8.0, 0.0, 0.0, 16.0, 3.0, 8.0),
            Block.box(0.0, 0.0, 0.0, 8.0, 3.0, 8.0),
            Block.box(0.0, 0.0, 8.0, 8.0, 3.0, 16.0)
         };
         VoxelShape local3_2_mc3536809c579a1fe = Shapes.empty();

         for (int local4_3_mc3536809c579a1fe = 0; local4_3_mc3536809c579a1fe < arg1_mc3536809c579a1fe; local4_3_mc3536809c579a1fe++) {
            int local5_4_mc3536809c579a1fe = Math.floorMod(local4_3_mc3536809c579a1fe - arg0_mc3536809c579a1fe.get2DDataValue(), 4);
            local3_2_mc3536809c579a1fe = Shapes.or(local3_2_mc3536809c579a1fe, local2_1_mc3536809c579a1fe[local5_4_mc3536809c579a1fe]);
         }

         return local3_2_mc3536809c579a1fe.singleEncompassing();
      }
   );

   protected PinkPetalsBlock(BlockBehaviour.Properties arg0_m0650bb8cc3af3b7e) {
      super(arg0_m0650bb8cc3af3b7e);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AMOUNT, 1));
   }

   @Override
   public BlockState rotate(BlockState arg0_m90d55fe0ec2c2615, Rotation arg1_m90d55fe0ec2c2615) {
      return arg0_m90d55fe0ec2c2615.setValue(FACING, arg1_m90d55fe0ec2c2615.rotate(arg0_m90d55fe0ec2c2615.getValue(FACING)));
   }

   @Override
   public VoxelShape getShape(
      BlockState arg0_m18b8a8df99122727, BlockGetter arg1_m18b8a8df99122727, BlockPos arg2_m18b8a8df99122727, CollisionContext arg3_m18b8a8df99122727
   ) {
      return SHAPE_BY_PROPERTIES.apply(arg0_m18b8a8df99122727.getValue(FACING), arg0_m18b8a8df99122727.getValue(AMOUNT));
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m4d7a11bc4d6d7cf6, BlockPos arg1_m4d7a11bc4d6d7cf6, BlockState arg2_m4d7a11bc4d6d7cf6) {
      return true;
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m940ad726915f2f87, RandomSource arg1_m940ad726915f2f87, BlockPos arg2_m940ad726915f2f87, BlockState arg3_m940ad726915f2f87
   ) {
      return true;
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_macbdd2bbb64991d1, RandomSource arg1_macbdd2bbb64991d1, BlockPos arg2_macbdd2bbb64991d1, BlockState arg3_macbdd2bbb64991d1
   ) {
      int local5_1_macbdd2bbb64991d1 = arg3_macbdd2bbb64991d1.getValue(AMOUNT);
      if (local5_1_macbdd2bbb64991d1 < 4) {
         arg0_macbdd2bbb64991d1.setBlock(arg2_macbdd2bbb64991d1, arg3_macbdd2bbb64991d1.setValue(AMOUNT, local5_1_macbdd2bbb64991d1 + 1), 2);
      } else {
         popResource(arg0_macbdd2bbb64991d1, arg2_macbdd2bbb64991d1, new ItemStack(this));
      }
   }

   @Override
   public boolean canBeReplaced(BlockState arg0_m9c40793af6eee814, BlockPlaceContext arg1_m9c40793af6eee814) {
      return !arg1_m9c40793af6eee814.isSecondaryUseActive()
            && arg1_m9c40793af6eee814.getItemInHand().is(this.asItem())
            && arg0_m9c40793af6eee814.getValue(AMOUNT) < 4
         ? true
         : super.canBeReplaced(arg0_m9c40793af6eee814, arg1_m9c40793af6eee814);
   }

   @Override
   public MapCodec<PinkPetalsBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mcc6f960afde20f6e) {
      arg0_mcc6f960afde20f6e.add(FACING, AMOUNT);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m8364adee709cfd62) {
      BlockState local2_1_m8364adee709cfd62 = arg0_m8364adee709cfd62.getLevel().getBlockState(arg0_m8364adee709cfd62.getClickedPos());
      return local2_1_m8364adee709cfd62.is(this)
         ? local2_1_m8364adee709cfd62.setValue(AMOUNT, Math.min(4, local2_1_m8364adee709cfd62.getValue(AMOUNT) + 1))
         : this.defaultBlockState().setValue(FACING, arg0_m8364adee709cfd62.getHorizontalDirection().getOpposite());
   }

   @Override
   public BlockState mirror(BlockState arg0_m86418df7281f89d3, Mirror arg1_m86418df7281f89d3) {
      return arg0_m86418df7281f89d3.rotate(arg1_m86418df7281f89d3.getRotation(arg0_m86418df7281f89d3.getValue(FACING)));
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BigDripleafStemBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, BonemealableBlock {
   public static final MapCodec<BigDripleafStemBlock> CODEC = simpleCodec(BigDripleafStemBlock::new);
   private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final int STEM_WIDTH = 6;
   protected static final VoxelShape NORTH_SHAPE = Block.box(5.0, 0.0, 9.0, 11.0, 16.0, 15.0);
   protected static final VoxelShape SOUTH_SHAPE = Block.box(5.0, 0.0, 1.0, 11.0, 16.0, 7.0);
   protected static final VoxelShape EAST_SHAPE = Block.box(1.0, 0.0, 5.0, 7.0, 16.0, 11.0);
   protected static final VoxelShape WEST_SHAPE = Block.box(9.0, 0.0, 5.0, 15.0, 16.0, 11.0);

   @Override
   public void performBonemeal(
      ServerLevel arg0_ma2088f344f6737b4, RandomSource arg1_ma2088f344f6737b4, BlockPos arg2_ma2088f344f6737b4, BlockState arg3_ma2088f344f6737b4
   ) {
      Optional<BlockPos> local5_1_ma2088f344f6737b4 = BlockUtil.getTopConnectedBlock(
         arg0_ma2088f344f6737b4, arg2_ma2088f344f6737b4, arg3_ma2088f344f6737b4.getBlock(), Direction.UP, Blocks.BIG_DRIPLEAF
      );
      if (!local5_1_ma2088f344f6737b4.isEmpty()) {
         BlockPos local6_2_ma2088f344f6737b4 = local5_1_ma2088f344f6737b4.get();
         BlockPos local7_3_ma2088f344f6737b4 = local6_2_ma2088f344f6737b4.above();
         Direction local8_4_ma2088f344f6737b4 = arg3_ma2088f344f6737b4.getValue(FACING);
         place(arg0_ma2088f344f6737b4, local6_2_ma2088f344f6737b4, arg0_ma2088f344f6737b4.getFluidState(local6_2_ma2088f344f6737b4), local8_4_ma2088f344f6737b4);
         BigDripleafBlock.place(
            arg0_ma2088f344f6737b4, local7_3_ma2088f344f6737b4, arg0_ma2088f344f6737b4.getFluidState(local7_3_ma2088f344f6737b4), local8_4_ma2088f344f6737b4
         );
      }
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m6b993c4599f19acb, BlockPos arg1_m6b993c4599f19acb, BlockState arg2_m6b993c4599f19acb) {
      Optional<BlockPos> local4_1_m6b993c4599f19acb = BlockUtil.getTopConnectedBlock(
         arg0_m6b993c4599f19acb, arg1_m6b993c4599f19acb, arg2_m6b993c4599f19acb.getBlock(), Direction.UP, Blocks.BIG_DRIPLEAF
      );
      if (local4_1_m6b993c4599f19acb.isEmpty()) {
         return false;
      }

      BlockPos local5_3_m6b993c4599f19acb = local4_1_m6b993c4599f19acb.get().above();
      BlockState local6_4_m6b993c4599f19acb = arg0_m6b993c4599f19acb.getBlockState(local5_3_m6b993c4599f19acb);
      return BigDripleafBlock.canPlaceAt(arg0_m6b993c4599f19acb, local5_3_m6b993c4599f19acb, local6_4_m6b993c4599f19acb);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_m030296c065678d92, RandomSource arg1_m030296c065678d92, BlockPos arg2_m030296c065678d92, BlockState arg3_m030296c065678d92
   ) {
      return true;
   }

   protected BigDripleafStemBlock(BlockBehaviour.Properties arg0_mf08d2ed068b38b4e) {
      super(arg0_mf08d2ed068b38b4e);
      this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH));
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m9693528e7f6bb5d4) {
      return arg0_m9693528e7f6bb5d4.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m9693528e7f6bb5d4);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_ma759409e3a44fbf8, BlockGetter arg1_ma759409e3a44fbf8, BlockPos arg2_ma759409e3a44fbf8, CollisionContext arg3_ma759409e3a44fbf8
   ) {
      switch ((Direction)arg0_ma759409e3a44fbf8.getValue(FACING)) {
         case SOUTH:
            return SOUTH_SHAPE;
         case NORTH:
         default:
            return NORTH_SHAPE;
         case WEST:
            return WEST_SHAPE;
         case EAST:
            return EAST_SHAPE;
      }
   }

   @Override
   public MapCodec<BigDripleafStemBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m3cd600226ebd5f08,
      LevelReader arg1_m3cd600226ebd5f08,
      ScheduledTickAccess arg2_m3cd600226ebd5f08,
      BlockPos arg3_m3cd600226ebd5f08,
      Direction arg4_m3cd600226ebd5f08,
      BlockPos arg5_m3cd600226ebd5f08,
      BlockState arg6_m3cd600226ebd5f08,
      RandomSource arg7_m3cd600226ebd5f08
   ) {
      if ((arg4_m3cd600226ebd5f08 == Direction.DOWN || arg4_m3cd600226ebd5f08 == Direction.UP)
         && !arg0_m3cd600226ebd5f08.canSurvive(arg1_m3cd600226ebd5f08, arg3_m3cd600226ebd5f08)) {
         arg2_m3cd600226ebd5f08.scheduleTick(arg3_m3cd600226ebd5f08, this, 1);
      }

      if (arg0_m3cd600226ebd5f08.getValue(WATERLOGGED)) {
         arg2_m3cd600226ebd5f08.scheduleTick(arg3_m3cd600226ebd5f08, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m3cd600226ebd5f08));
      }

      return super.updateShape(
         arg0_m3cd600226ebd5f08,
         arg1_m3cd600226ebd5f08,
         arg2_m3cd600226ebd5f08,
         arg3_m3cd600226ebd5f08,
         arg4_m3cd600226ebd5f08,
         arg5_m3cd600226ebd5f08,
         arg6_m3cd600226ebd5f08,
         arg7_m3cd600226ebd5f08
      );
   }

   @Override
   protected void tick(
      BlockState arg0_mf06d9a9871dc0b1e, ServerLevel arg1_mf06d9a9871dc0b1e, BlockPos arg2_mf06d9a9871dc0b1e, RandomSource arg3_mf06d9a9871dc0b1e
   ) {
      if (!arg0_mf06d9a9871dc0b1e.canSurvive(arg1_mf06d9a9871dc0b1e, arg2_mf06d9a9871dc0b1e)) {
         arg1_mf06d9a9871dc0b1e.destroyBlock(arg2_mf06d9a9871dc0b1e, true);
      }
   }

   protected static boolean place(
      LevelAccessor arg0_m67e4662738748545, BlockPos arg1_m67e4662738748545, FluidState arg2_m67e4662738748545, Direction arg3_m67e4662738748545
   ) {
      BlockState local4_1_m67e4662738748545 = Blocks.BIG_DRIPLEAF_STEM
         .defaultBlockState()
         .setValue(WATERLOGGED, arg2_m67e4662738748545.isSourceOfType(Fluids.WATER))
         .setValue(FACING, arg3_m67e4662738748545);
      return arg0_m67e4662738748545.setBlock(arg1_m67e4662738748545, local4_1_m67e4662738748545, 3);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m8e5df3ebc65862cb, BlockPos arg1_m8e5df3ebc65862cb, BlockState arg2_m8e5df3ebc65862cb, boolean arg3_m8e5df3ebc65862cb
   ) {
      return new ItemStack(Blocks.BIG_DRIPLEAF);
   }

   @Override
   protected boolean canSurvive(BlockState arg0_ma37d2155f23492d2, LevelReader arg1_ma37d2155f23492d2, BlockPos arg2_ma37d2155f23492d2) {
      BlockPos local4_1_ma37d2155f23492d2 = arg2_ma37d2155f23492d2.below();
      BlockState local5_2_ma37d2155f23492d2 = arg1_ma37d2155f23492d2.getBlockState(local4_1_ma37d2155f23492d2);
      BlockState local6_3_ma37d2155f23492d2 = arg1_ma37d2155f23492d2.getBlockState(arg2_ma37d2155f23492d2.above());
      return (local5_2_ma37d2155f23492d2.is(this) || local5_2_ma37d2155f23492d2.is(BlockTags.BIG_DRIPLEAF_PLACEABLE))
         && (local6_3_ma37d2155f23492d2.is(this) || local6_3_ma37d2155f23492d2.is(Blocks.BIG_DRIPLEAF));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_md715947e8612b16f) {
      arg0_md715947e8612b16f.add(WATERLOGGED, FACING);
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MangrovePropaguleBlock extends SaplingBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<MangrovePropaguleBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mf092ae9affac4b7c -> arg0_mf092ae9affac4b7c.group(
            TreeGrower.CODEC.fieldOf("tree").forGetter(arg0_meae7e9a051eb0bd0 -> arg0_meae7e9a051eb0bd0.treeGrower), propertiesCodec()
         )
         .apply(arg0_mf092ae9affac4b7c, MangrovePropaguleBlock::new)
   );
   public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
   public static final int MAX_AGE = 4;
   private static final VoxelShape[] SHAPE_PER_AGE = new VoxelShape[]{
      Block.box(7.0, 13.0, 7.0, 9.0, 16.0, 9.0),
      Block.box(7.0, 10.0, 7.0, 9.0, 16.0, 9.0),
      Block.box(7.0, 7.0, 7.0, 9.0, 16.0, 9.0),
      Block.box(7.0, 3.0, 7.0, 9.0, 16.0, 9.0),
      Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0)
   };
   private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   public static final BooleanProperty HANGING = BlockStateProperties.HANGING;

   @Override
   public MapCodec<MangrovePropaguleBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m685590c9426510ec, LevelReader arg1_m685590c9426510ec, BlockPos arg2_m685590c9426510ec) {
      return isHanging(arg0_m685590c9426510ec)
         ? arg1_m685590c9426510ec.getBlockState(arg2_m685590c9426510ec.above()).is(Blocks.MANGROVE_LEAVES)
         : super.canSurvive(arg0_m685590c9426510ec, arg1_m685590c9426510ec, arg2_m685590c9426510ec);
   }

   @Override
   protected void randomTick(
      BlockState arg0_m79e855a99ed896c6, ServerLevel arg1_m79e855a99ed896c6, BlockPos arg2_m79e855a99ed896c6, RandomSource arg3_m79e855a99ed896c6
   ) {
      if (!isHanging(arg0_m79e855a99ed896c6)) {
         if (arg3_m79e855a99ed896c6.nextInt(7) == 0) {
            this.advanceTree(arg1_m79e855a99ed896c6, arg2_m79e855a99ed896c6, arg0_m79e855a99ed896c6, arg3_m79e855a99ed896c6);
         }
      } else if (!isFullyGrown(arg0_m79e855a99ed896c6)) {
         arg1_m79e855a99ed896c6.setBlock(arg2_m79e855a99ed896c6, arg0_m79e855a99ed896c6.cycle(AGE), 2);
      }
   }

   private static boolean isHanging(BlockState arg0_m9aed62bc0298c1e9) {
      return arg0_m9aed62bc0298c1e9.getValue(HANGING);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mcf9be9e98d85fd4f, RandomSource arg1_mcf9be9e98d85fd4f, BlockPos arg2_mcf9be9e98d85fd4f, BlockState arg3_mcf9be9e98d85fd4f
   ) {
      return isHanging(arg3_mcf9be9e98d85fd4f)
         ? !isFullyGrown(arg3_mcf9be9e98d85fd4f)
         : super.isBonemealSuccess(arg0_mcf9be9e98d85fd4f, arg1_mcf9be9e98d85fd4f, arg2_mcf9be9e98d85fd4f, arg3_mcf9be9e98d85fd4f);
   }

   public static BlockState createNewHangingPropagule(int arg0_mc16f49404f499ce8) {
      return Blocks.MANGROVE_PROPAGULE.defaultBlockState().setValue(HANGING, true).setValue(AGE, arg0_mc16f49404f499ce8);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_ma153d07038fd8457,
      LevelReader arg1_ma153d07038fd8457,
      ScheduledTickAccess arg2_ma153d07038fd8457,
      BlockPos arg3_ma153d07038fd8457,
      Direction arg4_ma153d07038fd8457,
      BlockPos arg5_ma153d07038fd8457,
      BlockState arg6_ma153d07038fd8457,
      RandomSource arg7_ma153d07038fd8457
   ) {
      if (arg0_ma153d07038fd8457.getValue(WATERLOGGED)) {
         arg2_ma153d07038fd8457.scheduleTick(arg3_ma153d07038fd8457, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_ma153d07038fd8457));
      }

      return arg4_ma153d07038fd8457 == Direction.UP && !arg0_ma153d07038fd8457.canSurvive(arg1_ma153d07038fd8457, arg3_ma153d07038fd8457)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_ma153d07038fd8457,
            arg1_ma153d07038fd8457,
            arg2_ma153d07038fd8457,
            arg3_ma153d07038fd8457,
            arg4_ma153d07038fd8457,
            arg5_ma153d07038fd8457,
            arg6_ma153d07038fd8457,
            arg7_ma153d07038fd8457
         );
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_me77920a0f4072029, BlockGetter arg1_me77920a0f4072029, BlockPos arg2_me77920a0f4072029) {
      return super.mayPlaceOn(arg0_me77920a0f4072029, arg1_me77920a0f4072029, arg2_me77920a0f4072029) || arg0_me77920a0f4072029.is(Blocks.CLAY);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m88afd975ed391a08) {
      FluidState local2_1_m88afd975ed391a08 = arg0_m88afd975ed391a08.getLevel().getFluidState(arg0_m88afd975ed391a08.getClickedPos());
      boolean local3_4_m88afd975ed391a08 = local2_1_m88afd975ed391a08.getType() == Fluids.WATER;
      return super.getStateForPlacement(arg0_m88afd975ed391a08).setValue(WATERLOGGED, local3_4_m88afd975ed391a08).setValue(AGE, 4);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m501703d563c633ed) {
      arg0_m501703d563c633ed.add(STAGE).add(AGE).add(WATERLOGGED).add(HANGING);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m11e8d5ea4ff30b62, BlockGetter arg1_m11e8d5ea4ff30b62, BlockPos arg2_m11e8d5ea4ff30b62, CollisionContext arg3_m11e8d5ea4ff30b62
   ) {
      Vec3 local5_1_m11e8d5ea4ff30b62 = arg0_m11e8d5ea4ff30b62.getOffset(arg2_m11e8d5ea4ff30b62);
      VoxelShape local6_2_m11e8d5ea4ff30b62;
      if (!arg0_m11e8d5ea4ff30b62.getValue(HANGING)) {
         local6_2_m11e8d5ea4ff30b62 = SHAPE_PER_AGE[4];
      } else {
         local6_2_m11e8d5ea4ff30b62 = SHAPE_PER_AGE[arg0_m11e8d5ea4ff30b62.getValue(AGE)];
      }

      return local6_2_m11e8d5ea4ff30b62.move(local5_1_m11e8d5ea4ff30b62.x, local5_1_m11e8d5ea4ff30b62.y, local5_1_m11e8d5ea4ff30b62.z);
   }

   public MangrovePropaguleBlock(TreeGrower arg0_m2744addb8968d753, BlockBehaviour.Properties arg1_m2744addb8968d753) {
      super(arg0_m2744addb8968d753, arg1_m2744addb8968d753);
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0).setValue(AGE, 0).setValue(WATERLOGGED, false).setValue(HANGING, false));
   }

   public static BlockState createNewHangingPropagule() {
      return createNewHangingPropagule(0);
   }

   private static boolean isFullyGrown(BlockState arg0_m2095b25f9db90aae) {
      return arg0_m2095b25f9db90aae.getValue(AGE) == 4;
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m3bdbc1db670da450) {
      return arg0_m3bdbc1db670da450.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m3bdbc1db670da450);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m862212ef202f6766, BlockPos arg1_m862212ef202f6766, BlockState arg2_m862212ef202f6766) {
      return !isHanging(arg2_m862212ef202f6766) || !isFullyGrown(arg2_m862212ef202f6766);
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m6269d443bd660ff1, RandomSource arg1_m6269d443bd660ff1, BlockPos arg2_m6269d443bd660ff1, BlockState arg3_m6269d443bd660ff1
   ) {
      if (isHanging(arg3_m6269d443bd660ff1) && !isFullyGrown(arg3_m6269d443bd660ff1)) {
         arg0_m6269d443bd660ff1.setBlock(arg2_m6269d443bd660ff1, arg3_m6269d443bd660ff1.cycle(AGE), 2);
      } else {
         super.performBonemeal(arg0_m6269d443bd660ff1, arg1_m6269d443bd660ff1, arg2_m6269d443bd660ff1, arg3_m6269d443bd660ff1);
      }
   }
}

package net.minecraft.world.level.block.piston;

import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.PistonType;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PistonHeadBlock extends DirectionalBlock {
   public static final MapCodec<PistonHeadBlock> CODEC = simpleCodec(PistonHeadBlock::new);
   public static final EnumProperty<PistonType> TYPE = BlockStateProperties.PISTON_TYPE;
   public static final BooleanProperty SHORT = BlockStateProperties.SHORT;
   public static final float PLATFORM = 4.0F;
   protected static final VoxelShape EAST_AABB = Block.box(12.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape WEST_AABB = Block.box(0.0, 0.0, 0.0, 4.0, 16.0, 16.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 12.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 4.0);
   protected static final VoxelShape UP_AABB = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0);
   protected static final float AABB_OFFSET = 2.0F;
   protected static final float EDGE_MIN = 6.0F;
   protected static final float EDGE_MAX = 10.0F;
   protected static final VoxelShape UP_ARM_AABB = Block.box(6.0, -4.0, 6.0, 10.0, 12.0, 10.0);
   protected static final VoxelShape DOWN_ARM_AABB = Block.box(6.0, 4.0, 6.0, 10.0, 20.0, 10.0);
   protected static final VoxelShape SOUTH_ARM_AABB = Block.box(6.0, 6.0, -4.0, 10.0, 10.0, 12.0);
   protected static final VoxelShape NORTH_ARM_AABB = Block.box(6.0, 6.0, 4.0, 10.0, 10.0, 20.0);
   protected static final VoxelShape EAST_ARM_AABB = Block.box(-4.0, 6.0, 6.0, 12.0, 10.0, 10.0);
   protected static final VoxelShape WEST_ARM_AABB = Block.box(4.0, 6.0, 6.0, 20.0, 10.0, 10.0);
   protected static final VoxelShape SHORT_UP_ARM_AABB = Block.box(6.0, 0.0, 6.0, 10.0, 12.0, 10.0);
   protected static final VoxelShape SHORT_DOWN_ARM_AABB = Block.box(6.0, 4.0, 6.0, 10.0, 16.0, 10.0);
   protected static final VoxelShape SHORT_SOUTH_ARM_AABB = Block.box(6.0, 6.0, 0.0, 10.0, 10.0, 12.0);
   protected static final VoxelShape SHORT_NORTH_ARM_AABB = Block.box(6.0, 6.0, 4.0, 10.0, 10.0, 16.0);
   protected static final VoxelShape SHORT_EAST_ARM_AABB = Block.box(0.0, 6.0, 6.0, 12.0, 10.0, 10.0);
   protected static final VoxelShape SHORT_WEST_ARM_AABB = Block.box(4.0, 6.0, 6.0, 16.0, 10.0, 10.0);
   private static final VoxelShape[] SHAPES_SHORT = makeShapes(true);
   private static final VoxelShape[] SHAPES_LONG = makeShapes(false);

   @Override
   protected BlockState mirror(BlockState arg0_mabb641df41fddd72, Mirror arg1_mabb641df41fddd72) {
      return arg0_mabb641df41fddd72.rotate(arg1_mabb641df41fddd72.getRotation(arg0_mabb641df41fddd72.getValue(FACING)));
   }

   public PistonHeadBlock(BlockBehaviour.Properties arg0_m91085b8d80311a69) {
      super(arg0_m91085b8d80311a69);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, PistonType.DEFAULT).setValue(SHORT, false));
   }

   private static VoxelShape calculateShape(Direction arg0_m605dd442e568fda6, boolean arg1_m605dd442e568fda6) {
      switch (arg0_m605dd442e568fda6) {
         case DOWN:
         default:
            return Shapes.or(DOWN_AABB, arg1_m605dd442e568fda6 ? SHORT_DOWN_ARM_AABB : DOWN_ARM_AABB);
         case UP:
            return Shapes.or(UP_AABB, arg1_m605dd442e568fda6 ? SHORT_UP_ARM_AABB : UP_ARM_AABB);
         case NORTH:
            return Shapes.or(NORTH_AABB, arg1_m605dd442e568fda6 ? SHORT_NORTH_ARM_AABB : NORTH_ARM_AABB);
         case SOUTH:
            return Shapes.or(SOUTH_AABB, arg1_m605dd442e568fda6 ? SHORT_SOUTH_ARM_AABB : SOUTH_ARM_AABB);
         case WEST:
            return Shapes.or(WEST_AABB, arg1_m605dd442e568fda6 ? SHORT_WEST_ARM_AABB : WEST_ARM_AABB);
         case EAST:
            return Shapes.or(EAST_AABB, arg1_m605dd442e568fda6 ? SHORT_EAST_ARM_AABB : EAST_ARM_AABB);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mfaa073ffe110dfa9, BlockGetter arg1_mfaa073ffe110dfa9, BlockPos arg2_mfaa073ffe110dfa9, CollisionContext arg3_mfaa073ffe110dfa9
   ) {
      return (arg0_mfaa073ffe110dfa9.getValue(SHORT) ? SHAPES_SHORT : SHAPES_LONG)[arg0_mfaa073ffe110dfa9.getValue(FACING).ordinal()];
   }

   @Override
   protected void onRemove(
      BlockState arg0_mea83a7daf6fcc2f8,
      Level arg1_mea83a7daf6fcc2f8,
      BlockPos arg2_mea83a7daf6fcc2f8,
      BlockState arg3_mea83a7daf6fcc2f8,
      boolean arg4_mea83a7daf6fcc2f8
   ) {
      if (!arg0_mea83a7daf6fcc2f8.is(arg3_mea83a7daf6fcc2f8.getBlock())) {
         super.onRemove(arg0_mea83a7daf6fcc2f8, arg1_mea83a7daf6fcc2f8, arg2_mea83a7daf6fcc2f8, arg3_mea83a7daf6fcc2f8, arg4_mea83a7daf6fcc2f8);
         BlockPos local6_1_mea83a7daf6fcc2f8 = arg2_mea83a7daf6fcc2f8.relative(arg0_mea83a7daf6fcc2f8.getValue(FACING).getOpposite());
         if (this.isFittingBase(arg0_mea83a7daf6fcc2f8, arg1_mea83a7daf6fcc2f8.getBlockState(local6_1_mea83a7daf6fcc2f8))) {
            arg1_mea83a7daf6fcc2f8.destroyBlock(local6_1_mea83a7daf6fcc2f8, true);
         }
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m920e64be5cc9910d, PathComputationType arg1_m920e64be5cc9910d) {
      return false;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_md9c9b6fd2dceee53,
      Level arg1_md9c9b6fd2dceee53,
      BlockPos arg2_md9c9b6fd2dceee53,
      Block arg3_md9c9b6fd2dceee53,
      @Nullable Orientation arg4_md9c9b6fd2dceee53,
      boolean arg5_md9c9b6fd2dceee53
   ) {
      if (arg0_md9c9b6fd2dceee53.canSurvive(arg1_md9c9b6fd2dceee53, arg2_md9c9b6fd2dceee53)) {
         arg1_md9c9b6fd2dceee53.neighborChanged(
            arg2_md9c9b6fd2dceee53.relative(arg0_md9c9b6fd2dceee53.getValue(FACING).getOpposite()),
            arg3_md9c9b6fd2dceee53,
            ExperimentalRedstoneUtils.withFront(arg4_md9c9b6fd2dceee53, arg0_md9c9b6fd2dceee53.getValue(FACING).getOpposite())
         );
      }
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_mb00761da03e00350) {
      return true;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m2eef25a6732f612f) {
      arg0_m2eef25a6732f612f.add(FACING, TYPE, SHORT);
   }

   @Override
   protected MapCodec<PistonHeadBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m213e9016abaf9332, LevelReader arg1_m213e9016abaf9332, BlockPos arg2_m213e9016abaf9332) {
      BlockState local4_1_m213e9016abaf9332 = arg1_m213e9016abaf9332.getBlockState(
         arg2_m213e9016abaf9332.relative(arg0_m213e9016abaf9332.getValue(FACING).getOpposite())
      );
      return this.isFittingBase(arg0_m213e9016abaf9332, local4_1_m213e9016abaf9332)
         || local4_1_m213e9016abaf9332.is(Blocks.MOVING_PISTON) && local4_1_m213e9016abaf9332.getValue(FACING) == arg0_m213e9016abaf9332.getValue(FACING);
   }

   private static VoxelShape[] makeShapes(boolean arg0_m19b343530d159a94) {
      return Arrays.stream(Direction.values())
         .map(arg1_m448431ad63dfe58f -> calculateShape(arg1_m448431ad63dfe58f, arg0_m19b343530d159a94))
         .toArray(VoxelShape[]::new);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m6038db77b767ddab, BlockPos arg1_m6038db77b767ddab, BlockState arg2_m6038db77b767ddab, boolean arg3_m6038db77b767ddab
   ) {
      return new ItemStack(arg2_m6038db77b767ddab.getValue(TYPE) == PistonType.STICKY ? Blocks.STICKY_PISTON : Blocks.PISTON);
   }

   @Override
   protected BlockState rotate(BlockState arg0_m8cd6bd375c073d1a, Rotation arg1_m8cd6bd375c073d1a) {
      return arg0_m8cd6bd375c073d1a.setValue(FACING, arg1_m8cd6bd375c073d1a.rotate(arg0_m8cd6bd375c073d1a.getValue(FACING)));
   }

   private boolean isFittingBase(BlockState arg0_mbdb74ec0b1b68f4b, BlockState arg1_mbdb74ec0b1b68f4b) {
      Block local3_3_mbdb74ec0b1b68f4b = arg0_mbdb74ec0b1b68f4b.getValue(TYPE) == PistonType.DEFAULT ? Blocks.PISTON : Blocks.STICKY_PISTON;
      return arg1_mbdb74ec0b1b68f4b.is(local3_3_mbdb74ec0b1b68f4b)
         && arg1_mbdb74ec0b1b68f4b.getValue(PistonBaseBlock.EXTENDED)
         && arg1_mbdb74ec0b1b68f4b.getValue(FACING) == arg0_mbdb74ec0b1b68f4b.getValue(FACING);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_ma1dfa9e29a665517,
      LevelReader arg1_ma1dfa9e29a665517,
      ScheduledTickAccess arg2_ma1dfa9e29a665517,
      BlockPos arg3_ma1dfa9e29a665517,
      Direction arg4_ma1dfa9e29a665517,
      BlockPos arg5_ma1dfa9e29a665517,
      BlockState arg6_ma1dfa9e29a665517,
      RandomSource arg7_ma1dfa9e29a665517
   ) {
      return arg4_ma1dfa9e29a665517.getOpposite() == arg0_ma1dfa9e29a665517.getValue(FACING)
            && !arg0_ma1dfa9e29a665517.canSurvive(arg1_ma1dfa9e29a665517, arg3_ma1dfa9e29a665517)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_ma1dfa9e29a665517,
            arg1_ma1dfa9e29a665517,
            arg2_ma1dfa9e29a665517,
            arg3_ma1dfa9e29a665517,
            arg4_ma1dfa9e29a665517,
            arg5_ma1dfa9e29a665517,
            arg6_ma1dfa9e29a665517,
            arg7_ma1dfa9e29a665517
         );
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m7651cf024c68180b, BlockPos arg1_m7651cf024c68180b, BlockState arg2_m7651cf024c68180b, Player arg3_m7651cf024c68180b
   ) {
      if (!arg0_m7651cf024c68180b.isClientSide && arg3_m7651cf024c68180b.getAbilities().instabuild) {
         BlockPos local5_1_m7651cf024c68180b = arg1_m7651cf024c68180b.relative(arg2_m7651cf024c68180b.getValue(FACING).getOpposite());
         if (this.isFittingBase(arg2_m7651cf024c68180b, arg0_m7651cf024c68180b.getBlockState(local5_1_m7651cf024c68180b))) {
            arg0_m7651cf024c68180b.destroyBlock(local5_1_m7651cf024c68180b, false);
         }
      }

      return super.playerWillDestroy(arg0_m7651cf024c68180b, arg1_m7651cf024c68180b, arg2_m7651cf024c68180b, arg3_m7651cf024c68180b);
   }
}

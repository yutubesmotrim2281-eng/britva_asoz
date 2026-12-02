package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluids;

public class DoublePlantBlock extends BushBlock {
   public static final MapCodec<DoublePlantBlock> CODEC = simpleCodec(DoublePlantBlock::new);
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

   @Override
   protected boolean canSurvive(BlockState arg0_m968a1f4e93171c35, LevelReader arg1_m968a1f4e93171c35, BlockPos arg2_m968a1f4e93171c35) {
      if (arg0_m968a1f4e93171c35.getValue(HALF) != DoubleBlockHalf.UPPER) {
         return super.canSurvive(arg0_m968a1f4e93171c35, arg1_m968a1f4e93171c35, arg2_m968a1f4e93171c35);
      }

      BlockState local4_2_m968a1f4e93171c35 = arg1_m968a1f4e93171c35.getBlockState(arg2_m968a1f4e93171c35.below());
      return local4_2_m968a1f4e93171c35.is(this) && local4_2_m968a1f4e93171c35.getValue(HALF) == DoubleBlockHalf.LOWER;
   }

   @Override
   public MapCodec<? extends DoublePlantBlock> codec() {
      return CODEC;
   }

   @Override
   public void setPlacedBy(
      Level arg0_m646e1f4af87bcf9d,
      BlockPos arg1_m646e1f4af87bcf9d,
      BlockState arg2_m646e1f4af87bcf9d,
      LivingEntity arg3_m646e1f4af87bcf9d,
      ItemStack arg4_m646e1f4af87bcf9d
   ) {
      BlockPos local6_1_m646e1f4af87bcf9d = arg1_m646e1f4af87bcf9d.above();
      arg0_m646e1f4af87bcf9d.setBlock(
         local6_1_m646e1f4af87bcf9d,
         copyWaterloggedFrom(arg0_m646e1f4af87bcf9d, local6_1_m646e1f4af87bcf9d, this.defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER)),
         3
      );
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_mc07da7d8f286058e, BlockPos arg1_mc07da7d8f286058e, BlockState arg2_mc07da7d8f286058e, Player arg3_mc07da7d8f286058e
   ) {
      if (!arg0_mc07da7d8f286058e.isClientSide) {
         if (arg3_mc07da7d8f286058e.isCreative()) {
            preventDropFromBottomPart(arg0_mc07da7d8f286058e, arg1_mc07da7d8f286058e, arg2_mc07da7d8f286058e, arg3_mc07da7d8f286058e);
         } else {
            dropResources(
               arg2_mc07da7d8f286058e, arg0_mc07da7d8f286058e, arg1_mc07da7d8f286058e, null, arg3_mc07da7d8f286058e, arg3_mc07da7d8f286058e.getMainHandItem()
            );
         }
      }

      return super.playerWillDestroy(arg0_mc07da7d8f286058e, arg1_mc07da7d8f286058e, arg2_mc07da7d8f286058e, arg3_mc07da7d8f286058e);
   }

   @Override
   protected long getSeed(BlockState arg0_ma89ac9d64fd9d6bf, BlockPos arg1_ma89ac9d64fd9d6bf) {
      return Mth.getSeed(
         arg1_ma89ac9d64fd9d6bf.getX(),
         arg1_ma89ac9d64fd9d6bf.below(arg0_ma89ac9d64fd9d6bf.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1).getY(),
         arg1_ma89ac9d64fd9d6bf.getZ()
      );
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m6e9b7b3fbe4aa9b7) {
      BlockPos local2_1_m6e9b7b3fbe4aa9b7 = arg0_m6e9b7b3fbe4aa9b7.getClickedPos();
      Level local3_2_m6e9b7b3fbe4aa9b7 = arg0_m6e9b7b3fbe4aa9b7.getLevel();
      return local2_1_m6e9b7b3fbe4aa9b7.getY() < local3_2_m6e9b7b3fbe4aa9b7.getMaxY()
            && local3_2_m6e9b7b3fbe4aa9b7.getBlockState(local2_1_m6e9b7b3fbe4aa9b7.above()).canBeReplaced(arg0_m6e9b7b3fbe4aa9b7)
         ? super.getStateForPlacement(arg0_m6e9b7b3fbe4aa9b7)
         : null;
   }

   public static BlockState copyWaterloggedFrom(LevelReader arg0_ma464e4076babd62e, BlockPos arg1_ma464e4076babd62e, BlockState arg2_ma464e4076babd62e) {
      return arg2_ma464e4076babd62e.hasProperty(BlockStateProperties.WATERLOGGED)
         ? arg2_ma464e4076babd62e.setValue(BlockStateProperties.WATERLOGGED, arg0_ma464e4076babd62e.isWaterAt(arg1_ma464e4076babd62e))
         : arg2_ma464e4076babd62e;
   }

   public static void placeAt(
      LevelAccessor arg0_m236f033365d88ceb, BlockState arg1_m236f033365d88ceb, BlockPos arg2_m236f033365d88ceb, int arg3_m236f033365d88ceb
   ) {
      BlockPos local4_1_m236f033365d88ceb = arg2_m236f033365d88ceb.above();
      arg0_m236f033365d88ceb.setBlock(
         arg2_m236f033365d88ceb,
         copyWaterloggedFrom(arg0_m236f033365d88ceb, arg2_m236f033365d88ceb, arg1_m236f033365d88ceb.setValue(HALF, DoubleBlockHalf.LOWER)),
         arg3_m236f033365d88ceb
      );
      arg0_m236f033365d88ceb.setBlock(
         local4_1_m236f033365d88ceb,
         copyWaterloggedFrom(arg0_m236f033365d88ceb, local4_1_m236f033365d88ceb, arg1_m236f033365d88ceb.setValue(HALF, DoubleBlockHalf.UPPER)),
         arg3_m236f033365d88ceb
      );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m88d995baa97dc999) {
      arg0_m88d995baa97dc999.add(HALF);
   }

   public DoublePlantBlock(BlockBehaviour.Properties arg0_m211a8a768fe36344) {
      super(arg0_m211a8a768fe36344);
      this.registerDefaultState(this.stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER));
   }

   protected static void preventDropFromBottomPart(
      Level arg0_m6544997dc6344cdc, BlockPos arg1_m6544997dc6344cdc, BlockState arg2_m6544997dc6344cdc, Player arg3_m6544997dc6344cdc
   ) {
      DoubleBlockHalf local4_1_m6544997dc6344cdc = arg2_m6544997dc6344cdc.getValue(HALF);
      if (local4_1_m6544997dc6344cdc == DoubleBlockHalf.UPPER) {
         BlockPos local5_2_m6544997dc6344cdc = arg1_m6544997dc6344cdc.below();
         BlockState local6_3_m6544997dc6344cdc = arg0_m6544997dc6344cdc.getBlockState(local5_2_m6544997dc6344cdc);
         if (local6_3_m6544997dc6344cdc.is(arg2_m6544997dc6344cdc.getBlock()) && local6_3_m6544997dc6344cdc.getValue(HALF) == DoubleBlockHalf.LOWER) {
            BlockState local7_6_m6544997dc6344cdc = local6_3_m6544997dc6344cdc.getFluidState().is(Fluids.WATER)
               ? Blocks.WATER.defaultBlockState()
               : Blocks.AIR.defaultBlockState();
            arg0_m6544997dc6344cdc.setBlock(local5_2_m6544997dc6344cdc, local7_6_m6544997dc6344cdc, 35);
            arg0_m6544997dc6344cdc.levelEvent(arg3_m6544997dc6344cdc, 2001, local5_2_m6544997dc6344cdc, Block.getId(local6_3_m6544997dc6344cdc));
         }
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m09881ce39ddf0c45,
      LevelReader arg1_m09881ce39ddf0c45,
      ScheduledTickAccess arg2_m09881ce39ddf0c45,
      BlockPos arg3_m09881ce39ddf0c45,
      Direction arg4_m09881ce39ddf0c45,
      BlockPos arg5_m09881ce39ddf0c45,
      BlockState arg6_m09881ce39ddf0c45,
      RandomSource arg7_m09881ce39ddf0c45
   ) {
      DoubleBlockHalf local9_1_m09881ce39ddf0c45 = arg0_m09881ce39ddf0c45.getValue(HALF);
      if (arg4_m09881ce39ddf0c45.getAxis() != Direction.Axis.Y
         || local9_1_m09881ce39ddf0c45 == DoubleBlockHalf.LOWER != (arg4_m09881ce39ddf0c45 == Direction.UP)
         || arg6_m09881ce39ddf0c45.is(this) && arg6_m09881ce39ddf0c45.getValue(HALF) != local9_1_m09881ce39ddf0c45) {
         return local9_1_m09881ce39ddf0c45 == DoubleBlockHalf.LOWER
               && arg4_m09881ce39ddf0c45 == Direction.DOWN
               && !arg0_m09881ce39ddf0c45.canSurvive(arg1_m09881ce39ddf0c45, arg3_m09881ce39ddf0c45)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(
               arg0_m09881ce39ddf0c45,
               arg1_m09881ce39ddf0c45,
               arg2_m09881ce39ddf0c45,
               arg3_m09881ce39ddf0c45,
               arg4_m09881ce39ddf0c45,
               arg5_m09881ce39ddf0c45,
               arg6_m09881ce39ddf0c45,
               arg7_m09881ce39ddf0c45
            );
      } else {
         return Blocks.AIR.defaultBlockState();
      }
   }

   @Override
   public void playerDestroy(
      Level arg0_m2b49b93efe757d17,
      Player arg1_m2b49b93efe757d17,
      BlockPos arg2_m2b49b93efe757d17,
      BlockState arg3_m2b49b93efe757d17,
      @Nullable BlockEntity arg4_m2b49b93efe757d17,
      ItemStack arg5_m2b49b93efe757d17
   ) {
      super.playerDestroy(
         arg0_m2b49b93efe757d17, arg1_m2b49b93efe757d17, arg2_m2b49b93efe757d17, Blocks.AIR.defaultBlockState(), arg4_m2b49b93efe757d17, arg5_m2b49b93efe757d17
      );
   }
}

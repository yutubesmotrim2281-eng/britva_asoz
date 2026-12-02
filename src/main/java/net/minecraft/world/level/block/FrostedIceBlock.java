package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.redstone.Orientation;

public class FrostedIceBlock extends IceBlock {
   public static final MapCodec<FrostedIceBlock> CODEC = simpleCodec(FrostedIceBlock::new);
   public static final int MAX_AGE = 3;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
   private static final int NEIGHBORS_TO_AGE = 4;
   private static final int NEIGHBORS_TO_MELT = 2;

   @Override
   protected void neighborChanged(
      BlockState arg0_m1150c588a4eac793,
      Level arg1_m1150c588a4eac793,
      BlockPos arg2_m1150c588a4eac793,
      Block arg3_m1150c588a4eac793,
      @Nullable Orientation arg4_m1150c588a4eac793,
      boolean arg5_m1150c588a4eac793
   ) {
      if (arg3_m1150c588a4eac793.defaultBlockState().is(this) && this.fewerNeigboursThan(arg1_m1150c588a4eac793, arg2_m1150c588a4eac793, 2)) {
         this.melt(arg0_m1150c588a4eac793, arg1_m1150c588a4eac793, arg2_m1150c588a4eac793);
      }

      super.neighborChanged(
         arg0_m1150c588a4eac793, arg1_m1150c588a4eac793, arg2_m1150c588a4eac793, arg3_m1150c588a4eac793, arg4_m1150c588a4eac793, arg5_m1150c588a4eac793
      );
   }

   @Override
   public MapCodec<FrostedIceBlock> codec() {
      return CODEC;
   }

   @Override
   public void onPlace(
      BlockState arg0_mac70f2d0c291ce2e,
      Level arg1_mac70f2d0c291ce2e,
      BlockPos arg2_mac70f2d0c291ce2e,
      BlockState arg3_mac70f2d0c291ce2e,
      boolean arg4_mac70f2d0c291ce2e
   ) {
      arg1_mac70f2d0c291ce2e.scheduleTick(arg2_mac70f2d0c291ce2e, this, Mth.nextInt(arg1_mac70f2d0c291ce2e.getRandom(), 60, 120));
   }

   private boolean slightlyMelt(BlockState arg0_m159fa65ff5805420, Level arg1_m159fa65ff5805420, BlockPos arg2_m159fa65ff5805420) {
      int local4_1_m159fa65ff5805420 = arg0_m159fa65ff5805420.getValue(AGE);
      if (local4_1_m159fa65ff5805420 < 3) {
         arg1_m159fa65ff5805420.setBlock(arg2_m159fa65ff5805420, arg0_m159fa65ff5805420.setValue(AGE, local4_1_m159fa65ff5805420 + 1), 2);
         return false;
      } else {
         this.melt(arg0_m159fa65ff5805420, arg1_m159fa65ff5805420, arg2_m159fa65ff5805420);
         return true;
      }
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m05618afce58ef146, BlockPos arg1_m05618afce58ef146, BlockState arg2_m05618afce58ef146, boolean arg3_m05618afce58ef146
   ) {
      return ItemStack.EMPTY;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m92bed29771095171) {
      arg0_m92bed29771095171.add(AGE);
   }

   @Override
   protected void tick(
      BlockState arg0_mea760d1882e70fff, ServerLevel arg1_mea760d1882e70fff, BlockPos arg2_mea760d1882e70fff, RandomSource arg3_mea760d1882e70fff
   ) {
      if ((arg3_mea760d1882e70fff.nextInt(3) == 0 || this.fewerNeigboursThan(arg1_mea760d1882e70fff, arg2_mea760d1882e70fff, 4))
         && arg1_mea760d1882e70fff.getMaxLocalRawBrightness(arg2_mea760d1882e70fff)
            > 11 - arg0_mea760d1882e70fff.getValue(AGE) - arg0_mea760d1882e70fff.getLightBlock()
         && this.slightlyMelt(arg0_mea760d1882e70fff, arg1_mea760d1882e70fff, arg2_mea760d1882e70fff)) {
         BlockPos.MutableBlockPos local5_2_mea760d1882e70fff = new BlockPos.MutableBlockPos();

         for (Direction local9_4_mea760d1882e70fff : Direction.values()) {
            local5_2_mea760d1882e70fff.setWithOffset(arg2_mea760d1882e70fff, local9_4_mea760d1882e70fff);
            BlockState local10_5_mea760d1882e70fff = arg1_mea760d1882e70fff.getBlockState(local5_2_mea760d1882e70fff);
            if (local10_5_mea760d1882e70fff.is(this) && !this.slightlyMelt(local10_5_mea760d1882e70fff, arg1_mea760d1882e70fff, local5_2_mea760d1882e70fff)) {
               arg1_mea760d1882e70fff.scheduleTick(local5_2_mea760d1882e70fff, this, Mth.nextInt(arg3_mea760d1882e70fff, 20, 40));
            }
         }
      } else {
         arg1_mea760d1882e70fff.scheduleTick(arg2_mea760d1882e70fff, this, Mth.nextInt(arg3_mea760d1882e70fff, 20, 40));
      }
   }

   private boolean fewerNeigboursThan(BlockGetter arg0_m3b842b19ccc5cb56, BlockPos arg1_m3b842b19ccc5cb56, int arg2_m3b842b19ccc5cb56) {
      int local4_1_m3b842b19ccc5cb56 = 0;
      BlockPos.MutableBlockPos local5_2_m3b842b19ccc5cb56 = new BlockPos.MutableBlockPos();

      for (Direction local9_4_m3b842b19ccc5cb56 : Direction.values()) {
         local5_2_m3b842b19ccc5cb56.setWithOffset(arg1_m3b842b19ccc5cb56, local9_4_m3b842b19ccc5cb56);
         if (arg0_m3b842b19ccc5cb56.getBlockState(local5_2_m3b842b19ccc5cb56).is(this)) {
            if (++local4_1_m3b842b19ccc5cb56 >= arg2_m3b842b19ccc5cb56) {
               return false;
            }
         }
      }

      return true;
   }

   public FrostedIceBlock(BlockBehaviour.Properties arg0_m0cc063ca621ecf24) {
      super(arg0_m0cc063ca621ecf24);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;

public class RedstoneLampBlock extends Block {
   public static final MapCodec<RedstoneLampBlock> CODEC = simpleCodec(RedstoneLampBlock::new);
   public static final BooleanProperty LIT = RedstoneTorchBlock.LIT;

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m7c9a783a6aa62594) {
      arg0_m7c9a783a6aa62594.add(LIT);
   }

   @Override
   public MapCodec<RedstoneLampBlock> codec() {
      return CODEC;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m2b358a39b2fdac87) {
      return this.defaultBlockState().setValue(LIT, arg0_m2b358a39b2fdac87.getLevel().hasNeighborSignal(arg0_m2b358a39b2fdac87.getClickedPos()));
   }

   public RedstoneLampBlock(BlockBehaviour.Properties arg0_m68372d56b5424555) {
      super(arg0_m68372d56b5424555);
      this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
   }

   @Override
   protected void tick(
      BlockState arg0_mf46b85985d18e228, ServerLevel arg1_mf46b85985d18e228, BlockPos arg2_mf46b85985d18e228, RandomSource arg3_mf46b85985d18e228
   ) {
      if (arg0_mf46b85985d18e228.getValue(LIT) && !arg1_mf46b85985d18e228.hasNeighborSignal(arg2_mf46b85985d18e228)) {
         arg1_mf46b85985d18e228.setBlock(arg2_mf46b85985d18e228, arg0_mf46b85985d18e228.cycle(LIT), 2);
      }
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m867c94a07d7db47e,
      Level arg1_m867c94a07d7db47e,
      BlockPos arg2_m867c94a07d7db47e,
      Block arg3_m867c94a07d7db47e,
      @Nullable Orientation arg4_m867c94a07d7db47e,
      boolean arg5_m867c94a07d7db47e
   ) {
      if (!arg1_m867c94a07d7db47e.isClientSide) {
         boolean local7_1_m867c94a07d7db47e = arg0_m867c94a07d7db47e.getValue(LIT);
         if (local7_1_m867c94a07d7db47e != arg1_m867c94a07d7db47e.hasNeighborSignal(arg2_m867c94a07d7db47e)) {
            if (local7_1_m867c94a07d7db47e) {
               arg1_m867c94a07d7db47e.scheduleTick(arg2_m867c94a07d7db47e, this, 4);
            } else {
               arg1_m867c94a07d7db47e.setBlock(arg2_m867c94a07d7db47e, arg0_m867c94a07d7db47e.cycle(LIT), 2);
            }
         }
      }
   }
}

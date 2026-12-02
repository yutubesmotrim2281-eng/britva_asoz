package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public class EndRodBlock extends RodBlock {
   public static final MapCodec<EndRodBlock> CODEC = simpleCodec(EndRodBlock::new);

   @Override
   public MapCodec<EndRodBlock> codec() {
      return CODEC;
   }

   protected EndRodBlock(BlockBehaviour.Properties arg0_maa7d855275510959) {
      super(arg0_maa7d855275510959);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
   }

   @Override
   public void animateTick(
      BlockState arg0_m54c2bf99f38b269b, Level arg1_m54c2bf99f38b269b, BlockPos arg2_m54c2bf99f38b269b, RandomSource arg3_m54c2bf99f38b269b
   ) {
      Direction local5_1_m54c2bf99f38b269b = arg0_m54c2bf99f38b269b.getValue(FACING);
      double local6_2_m54c2bf99f38b269b = arg2_m54c2bf99f38b269b.getX() + 0.55 - arg3_m54c2bf99f38b269b.nextFloat() * 0.1F;
      double local8_3_m54c2bf99f38b269b = arg2_m54c2bf99f38b269b.getY() + 0.55 - arg3_m54c2bf99f38b269b.nextFloat() * 0.1F;
      double local10_4_m54c2bf99f38b269b = arg2_m54c2bf99f38b269b.getZ() + 0.55 - arg3_m54c2bf99f38b269b.nextFloat() * 0.1F;
      double local12_5_m54c2bf99f38b269b = 0.4F - (arg3_m54c2bf99f38b269b.nextFloat() + arg3_m54c2bf99f38b269b.nextFloat()) * 0.4F;
      if (arg3_m54c2bf99f38b269b.nextInt(5) == 0) {
         arg1_m54c2bf99f38b269b.addParticle(
            ParticleTypes.END_ROD,
            local6_2_m54c2bf99f38b269b + local5_1_m54c2bf99f38b269b.getStepX() * local12_5_m54c2bf99f38b269b,
            local8_3_m54c2bf99f38b269b + local5_1_m54c2bf99f38b269b.getStepY() * local12_5_m54c2bf99f38b269b,
            local10_4_m54c2bf99f38b269b + local5_1_m54c2bf99f38b269b.getStepZ() * local12_5_m54c2bf99f38b269b,
            arg3_m54c2bf99f38b269b.nextGaussian() * 0.005,
            arg3_m54c2bf99f38b269b.nextGaussian() * 0.005,
            arg3_m54c2bf99f38b269b.nextGaussian() * 0.005
         );
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m8f7862f40cc956cc) {
      Direction local2_1_m8f7862f40cc956cc = arg0_m8f7862f40cc956cc.getClickedFace();
      BlockState local3_2_m8f7862f40cc956cc = arg0_m8f7862f40cc956cc.getLevel()
         .getBlockState(arg0_m8f7862f40cc956cc.getClickedPos().relative(local2_1_m8f7862f40cc956cc.getOpposite()));
      return local3_2_m8f7862f40cc956cc.is(this) && local3_2_m8f7862f40cc956cc.getValue(FACING) == local2_1_m8f7862f40cc956cc
         ? this.defaultBlockState().setValue(FACING, local2_1_m8f7862f40cc956cc.getOpposite())
         : this.defaultBlockState().setValue(FACING, local2_1_m8f7862f40cc956cc);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m5d90ba7fe11be952) {
      arg0_m5d90ba7fe11be952.add(FACING);
   }
}

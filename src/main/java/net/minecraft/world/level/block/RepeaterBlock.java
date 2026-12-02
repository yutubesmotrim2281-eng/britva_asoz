package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

public class RepeaterBlock extends DiodeBlock {
   public static final MapCodec<RepeaterBlock> CODEC = simpleCodec(RepeaterBlock::new);
   public static final BooleanProperty LOCKED = BlockStateProperties.LOCKED;
   public static final IntegerProperty DELAY = BlockStateProperties.DELAY;

   @Override
   public boolean isLocked(LevelReader arg0_m7b7c387c45987e54, BlockPos arg1_m7b7c387c45987e54, BlockState arg2_m7b7c387c45987e54) {
      return this.getAlternateSignal(arg0_m7b7c387c45987e54, arg1_m7b7c387c45987e54, arg2_m7b7c387c45987e54) > 0;
   }

   @Override
   protected boolean sideInputDiodesOnly() {
      return true;
   }

   @Override
   protected int getDelay(BlockState arg0_m6e5a5de399a8e49a) {
      return arg0_m6e5a5de399a8e49a.getValue(DELAY) * 2;
   }

   protected RepeaterBlock(BlockBehaviour.Properties arg0_mf12e81e101e78cd4) {
      super(arg0_mf12e81e101e78cd4);
      this.registerDefaultState(
         this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(DELAY, 1).setValue(LOCKED, false).setValue(POWERED, false)
      );
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m14241dc8a62bf8ff,
      LevelReader arg1_m14241dc8a62bf8ff,
      ScheduledTickAccess arg2_m14241dc8a62bf8ff,
      BlockPos arg3_m14241dc8a62bf8ff,
      Direction arg4_m14241dc8a62bf8ff,
      BlockPos arg5_m14241dc8a62bf8ff,
      BlockState arg6_m14241dc8a62bf8ff,
      RandomSource arg7_m14241dc8a62bf8ff
   ) {
      if (arg4_m14241dc8a62bf8ff == Direction.DOWN && !this.canSurviveOn(arg1_m14241dc8a62bf8ff, arg5_m14241dc8a62bf8ff, arg6_m14241dc8a62bf8ff)) {
         return Blocks.AIR.defaultBlockState();
      } else {
         return !arg1_m14241dc8a62bf8ff.isClientSide() && arg4_m14241dc8a62bf8ff.getAxis() != arg0_m14241dc8a62bf8ff.getValue(FACING).getAxis()
            ? arg0_m14241dc8a62bf8ff.setValue(LOCKED, this.isLocked(arg1_m14241dc8a62bf8ff, arg3_m14241dc8a62bf8ff, arg0_m14241dc8a62bf8ff))
            : super.updateShape(
               arg0_m14241dc8a62bf8ff,
               arg1_m14241dc8a62bf8ff,
               arg2_m14241dc8a62bf8ff,
               arg3_m14241dc8a62bf8ff,
               arg4_m14241dc8a62bf8ff,
               arg5_m14241dc8a62bf8ff,
               arg6_m14241dc8a62bf8ff,
               arg7_m14241dc8a62bf8ff
            );
      }
   }

   @Override
   public MapCodec<RepeaterBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mf07acf135d6937f0) {
      arg0_mf07acf135d6937f0.add(FACING, DELAY, LOCKED, POWERED);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m0771a2147ba9b3f9) {
      BlockState local2_1_m0771a2147ba9b3f9 = super.getStateForPlacement(arg0_m0771a2147ba9b3f9);
      return local2_1_m0771a2147ba9b3f9.setValue(
         LOCKED, this.isLocked(arg0_m0771a2147ba9b3f9.getLevel(), arg0_m0771a2147ba9b3f9.getClickedPos(), local2_1_m0771a2147ba9b3f9)
      );
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_maa412e12e47985d2,
      Level arg1_maa412e12e47985d2,
      BlockPos arg2_maa412e12e47985d2,
      Player arg3_maa412e12e47985d2,
      BlockHitResult arg4_maa412e12e47985d2
   ) {
      if (!arg3_maa412e12e47985d2.getAbilities().mayBuild) {
         return InteractionResult.PASS;
      }

      arg1_maa412e12e47985d2.setBlock(arg2_maa412e12e47985d2, arg0_maa412e12e47985d2.cycle(DELAY), 3);
      return InteractionResult.SUCCESS;
   }

   @Override
   public void animateTick(
      BlockState arg0_md2bdff4f4eb2ffc6, Level arg1_md2bdff4f4eb2ffc6, BlockPos arg2_md2bdff4f4eb2ffc6, RandomSource arg3_md2bdff4f4eb2ffc6
   ) {
      if (arg0_md2bdff4f4eb2ffc6.getValue(POWERED)) {
         Direction local5_1_md2bdff4f4eb2ffc6 = arg0_md2bdff4f4eb2ffc6.getValue(FACING);
         double local6_2_md2bdff4f4eb2ffc6 = arg2_md2bdff4f4eb2ffc6.getX() + 0.5 + (arg3_md2bdff4f4eb2ffc6.nextDouble() - 0.5) * 0.2;
         double local8_3_md2bdff4f4eb2ffc6 = arg2_md2bdff4f4eb2ffc6.getY() + 0.4 + (arg3_md2bdff4f4eb2ffc6.nextDouble() - 0.5) * 0.2;
         double local10_4_md2bdff4f4eb2ffc6 = arg2_md2bdff4f4eb2ffc6.getZ() + 0.5 + (arg3_md2bdff4f4eb2ffc6.nextDouble() - 0.5) * 0.2;
         float local12_5_md2bdff4f4eb2ffc6 = -5.0F;
         if (arg3_md2bdff4f4eb2ffc6.nextBoolean()) {
            local12_5_md2bdff4f4eb2ffc6 = arg0_md2bdff4f4eb2ffc6.getValue(DELAY) * 2 - 1;
         }

         local12_5_md2bdff4f4eb2ffc6 /= 16.0F;
         double local13_7_md2bdff4f4eb2ffc6 = local12_5_md2bdff4f4eb2ffc6 * local5_1_md2bdff4f4eb2ffc6.getStepX();
         double local15_8_md2bdff4f4eb2ffc6 = local12_5_md2bdff4f4eb2ffc6 * local5_1_md2bdff4f4eb2ffc6.getStepZ();
         arg1_md2bdff4f4eb2ffc6.addParticle(
            DustParticleOptions.REDSTONE,
            local6_2_md2bdff4f4eb2ffc6 + local13_7_md2bdff4f4eb2ffc6,
            local8_3_md2bdff4f4eb2ffc6,
            local10_4_md2bdff4f4eb2ffc6 + local15_8_md2bdff4f4eb2ffc6,
            0.0,
            0.0,
            0.0
         );
      }
   }
}

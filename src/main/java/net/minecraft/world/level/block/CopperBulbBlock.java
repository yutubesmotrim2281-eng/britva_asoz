package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;

public class CopperBulbBlock extends Block {
   public static final MapCodec<CopperBulbBlock> CODEC = simpleCodec(CopperBulbBlock::new);
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty LIT = BlockStateProperties.LIT;

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_me9b4372cbbd26df8, Level arg1_me9b4372cbbd26df8, BlockPos arg2_me9b4372cbbd26df8) {
      return arg1_me9b4372cbbd26df8.getBlockState(arg2_me9b4372cbbd26df8).getValue(LIT) ? 15 : 0;
   }

   public void checkAndFlip(BlockState arg0_m816feb409e4fa187, ServerLevel arg1_m816feb409e4fa187, BlockPos arg2_m816feb409e4fa187) {
      boolean local4_1_m816feb409e4fa187 = arg1_m816feb409e4fa187.hasNeighborSignal(arg2_m816feb409e4fa187);
      if (local4_1_m816feb409e4fa187 != arg0_m816feb409e4fa187.getValue(POWERED)) {
         BlockState local5_2_m816feb409e4fa187 = arg0_m816feb409e4fa187;
         if (!arg0_m816feb409e4fa187.getValue(POWERED)) {
            local5_2_m816feb409e4fa187 = arg0_m816feb409e4fa187.cycle(LIT);
            arg1_m816feb409e4fa187.playSound(
               null,
               arg2_m816feb409e4fa187,
               local5_2_m816feb409e4fa187.getValue(LIT) ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF,
               SoundSource.BLOCKS
            );
         }

         arg1_m816feb409e4fa187.setBlock(arg2_m816feb409e4fa187, local5_2_m816feb409e4fa187.setValue(POWERED, local4_1_m816feb409e4fa187), 3);
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m7da97e34acb6564b) {
      arg0_m7da97e34acb6564b.add(LIT, POWERED);
   }

   @Override
   protected void onPlace(
      BlockState arg0_mdf0bdc990739d4e2,
      Level arg1_mdf0bdc990739d4e2,
      BlockPos arg2_mdf0bdc990739d4e2,
      BlockState arg3_mdf0bdc990739d4e2,
      boolean arg4_mdf0bdc990739d4e2
   ) {
      if (arg3_mdf0bdc990739d4e2.getBlock() != arg0_mdf0bdc990739d4e2.getBlock() && arg1_mdf0bdc990739d4e2 instanceof ServerLevel local6_1_mdf0bdc990739d4e2) {
         this.checkAndFlip(arg0_mdf0bdc990739d4e2, local6_1_mdf0bdc990739d4e2, arg2_mdf0bdc990739d4e2);
      }
   }

   public CopperBulbBlock(BlockBehaviour.Properties arg0_m5eebf688e508d40a) {
      super(arg0_m5eebf688e508d40a);
      this.registerDefaultState(this.defaultBlockState().setValue(LIT, false).setValue(POWERED, false));
   }

   @Override
   protected MapCodec<? extends CopperBulbBlock> codec() {
      return CODEC;
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_me9e74854aae1286b,
      Level arg1_me9e74854aae1286b,
      BlockPos arg2_me9e74854aae1286b,
      Block arg3_me9e74854aae1286b,
      @Nullable Orientation arg4_me9e74854aae1286b,
      boolean arg5_me9e74854aae1286b
   ) {
      if (arg1_me9e74854aae1286b instanceof ServerLevel local7_1_me9e74854aae1286b) {
         this.checkAndFlip(arg0_me9e74854aae1286b, local7_1_me9e74854aae1286b, arg2_me9e74854aae1286b);
      }
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m63150ed3120cb1f4) {
      return true;
   }
}

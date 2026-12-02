package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class HayBlock extends RotatedPillarBlock {
   public static final MapCodec<HayBlock> CODEC = simpleCodec(HayBlock::new);

   public HayBlock(BlockBehaviour.Properties arg0_m673be6e9d19f1bf2) {
      super(arg0_m673be6e9d19f1bf2);
      this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y));
   }

   @Override
   public void fallOn(
      Level arg0_m92da589e9e7e1ed7,
      BlockState arg1_m92da589e9e7e1ed7,
      BlockPos arg2_m92da589e9e7e1ed7,
      Entity arg3_m92da589e9e7e1ed7,
      float arg4_m92da589e9e7e1ed7
   ) {
      arg3_m92da589e9e7e1ed7.causeFallDamage(arg4_m92da589e9e7e1ed7, 0.2F, arg0_m92da589e9e7e1ed7.damageSources().fall());
   }

   @Override
   public MapCodec<HayBlock> codec() {
      return CODEC;
   }
}

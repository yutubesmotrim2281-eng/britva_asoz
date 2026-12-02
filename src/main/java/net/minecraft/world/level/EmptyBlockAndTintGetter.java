package net.minecraft.world.level;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public enum EmptyBlockAndTintGetter implements BlockAndTintGetter {
   INSTANCE;

   @Override
   public float getShade(Direction arg0_m4f01b993199962b8, boolean arg1_m4f01b993199962b8) {
      return 1.0F;
   }

   @Override
   public LevelLightEngine getLightEngine() {
      return LevelLightEngine.EMPTY;
   }

   @Override
   public int getBlockTint(BlockPos arg0_m4fd572e65c3c47d1, ColorResolver arg1_m4fd572e65c3c47d1) {
      return -1;
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_m746c6cb1110238d0) {
      return null;
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_m5b45e637d22616d0) {
      return Blocks.AIR.defaultBlockState();
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m02bbca19d4682d7a) {
      return Fluids.EMPTY.defaultFluidState();
   }

   @Override
   public int getHeight() {
      return 0;
   }

   @Override
   public int getMinY() {
      return 0;
   }
}

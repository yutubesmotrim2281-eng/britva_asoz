package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FallingBlockRenderState extends EntityRenderState implements BlockAndTintGetter {
   public BlockPos startBlockPos = BlockPos.ZERO;
   public BlockPos blockPos = BlockPos.ZERO;
   public BlockState blockState = Blocks.SAND.defaultBlockState();
   @Nullable
   public Holder<Biome> biome;
   public BlockAndTintGetter level = EmptyBlockAndTintGetter.INSTANCE;

   @Override
   public LevelLightEngine getLightEngine() {
      return this.level.getLightEngine();
   }

   @Nullable
   @Override
   public BlockEntity getBlockEntity(BlockPos arg0_mff1772c86226d82c) {
      return null;
   }

   @Override
   public int getHeight() {
      return 1;
   }

   @Override
   public int getMinY() {
      return this.blockPos.getY();
   }

   @Override
   public FluidState getFluidState(BlockPos arg0_m080fe92713aed582) {
      return this.getBlockState(arg0_m080fe92713aed582).getFluidState();
   }

   @Override
   public float getShade(Direction arg0_m714350e52b73c276, boolean arg1_m714350e52b73c276) {
      return this.level.getShade(arg0_m714350e52b73c276, arg1_m714350e52b73c276);
   }

   @Override
   public int getBlockTint(BlockPos arg0_ma77f91fa19b10243, ColorResolver arg1_ma77f91fa19b10243) {
      return this.biome == null ? -1 : arg1_ma77f91fa19b10243.getColor(this.biome.value(), arg0_ma77f91fa19b10243.getX(), arg0_ma77f91fa19b10243.getZ());
   }

   @Override
   public BlockState getBlockState(BlockPos arg0_m1909082b4fd7d480) {
      return arg0_m1909082b4fd7d480.equals(this.blockPos) ? this.blockState : Blocks.AIR.defaultBlockState();
   }
}

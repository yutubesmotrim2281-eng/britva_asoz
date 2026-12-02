package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TwistingVinesPlantBlock extends GrowingPlantBodyBlock {
   public static final MapCodec<net.minecraft.world.level.block.TwistingVinesPlantBlock> CODEC = simpleCodec(net.minecraft.world.level.block.TwistingVinesPlantBlock::new);
   public static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0);

   public TwistingVinesPlantBlock(BlockBehaviour.Properties var1) {
      super(var1, Direction.UP, SHAPE, false);
   }

   @Override
   public MapCodec<net.minecraft.world.level.block.TwistingVinesPlantBlock> codec() {
      return CODEC;
   }

   @Override
   protected GrowingPlantHeadBlock getHeadBlock() {
      return (GrowingPlantHeadBlock)Blocks.TWISTING_VINES;
   }
}

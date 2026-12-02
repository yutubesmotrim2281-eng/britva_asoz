package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TorchflowerCropBlock extends CropBlock {
   public static final MapCodec<TorchflowerCropBlock> CODEC = simpleCodec(TorchflowerCropBlock::new);
   public static final int MAX_AGE = 2;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_1;
   private static final float AABB_OFFSET = 3.0F;
   private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0), Block.box(5.0, 0.0, 5.0, 11.0, 10.0, 11.0)};
   private static final int BONEMEAL_INCREASE = 1;

   @Override
   public void randomTick(
      BlockState arg0_m652875aa421e651f, ServerLevel arg1_m652875aa421e651f, BlockPos arg2_m652875aa421e651f, RandomSource arg3_m652875aa421e651f
   ) {
      if (arg3_m652875aa421e651f.nextInt(3) != 0) {
         super.randomTick(arg0_m652875aa421e651f, arg1_m652875aa421e651f, arg2_m652875aa421e651f, arg3_m652875aa421e651f);
      }
   }

   public TorchflowerCropBlock(BlockBehaviour.Properties arg0_mc2aac5c61752e414) {
      super(arg0_mc2aac5c61752e414);
   }

   @Override
   public MapCodec<TorchflowerCropBlock> codec() {
      return CODEC;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m4288da549d5d656c) {
      arg0_m4288da549d5d656c.add(AGE);
   }

   @Override
   protected ItemLike getBaseSeedId() {
      return Items.TORCHFLOWER_SEEDS;
   }

   @Override
   public BlockState getStateForAge(int arg0_m80b4cc25739a7d19) {
      return arg0_m80b4cc25739a7d19 == 2 ? Blocks.TORCHFLOWER.defaultBlockState() : super.getStateForAge(arg0_m80b4cc25739a7d19);
   }

   @Override
   protected IntegerProperty getAgeProperty() {
      return AGE;
   }

   @Override
   public int getMaxAge() {
      return 2;
   }

   @Override
   protected int getBonemealAgeIncrease(Level arg0_m3a16a910d5b274e5) {
      return 1;
   }

   @Override
   public VoxelShape getShape(
      BlockState arg0_m4d32f0d84f42c6dc, BlockGetter arg1_m4d32f0d84f42c6dc, BlockPos arg2_m4d32f0d84f42c6dc, CollisionContext arg3_m4d32f0d84f42c6dc
   ) {
      return SHAPE_BY_AGE[this.getAge(arg0_m4d32f0d84f42c6dc)];
   }
}

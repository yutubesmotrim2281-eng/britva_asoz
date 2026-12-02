package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NetherWartBlock extends BushBlock {
   public static final MapCodec<NetherWartBlock> CODEC = simpleCodec(NetherWartBlock::new);
   public static final int MAX_AGE = 3;
   public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
   private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
      Block.box(0.0, 0.0, 0.0, 16.0, 5.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 11.0, 16.0),
      Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0)
   };

   @Override
   public MapCodec<NetherWartBlock> codec() {
      return CODEC;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m9feedb89edde7ebb, BlockPos arg1_m9feedb89edde7ebb, BlockState arg2_m9feedb89edde7ebb, boolean arg3_m9feedb89edde7ebb
   ) {
      return new ItemStack(Items.NETHER_WART);
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_m88cc709d928a1031) {
      return arg0_m88cc709d928a1031.getValue(AGE) < 3;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m4ef5691d2e6328bd, ServerLevel arg1_m4ef5691d2e6328bd, BlockPos arg2_m4ef5691d2e6328bd, RandomSource arg3_m4ef5691d2e6328bd
   ) {
      int local5_1_m4ef5691d2e6328bd = arg0_m4ef5691d2e6328bd.getValue(AGE);
      if (local5_1_m4ef5691d2e6328bd < 3 && arg3_m4ef5691d2e6328bd.nextInt(10) == 0) {
         arg0_m4ef5691d2e6328bd = arg0_m4ef5691d2e6328bd.setValue(AGE, local5_1_m4ef5691d2e6328bd + 1);
         arg1_m4ef5691d2e6328bd.setBlock(arg2_m4ef5691d2e6328bd, arg0_m4ef5691d2e6328bd, 2);
      }
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m5683367dd10602ea) {
      arg0_m5683367dd10602ea.add(AGE);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mf955fce6637eb970, BlockGetter arg1_mf955fce6637eb970, BlockPos arg2_mf955fce6637eb970, CollisionContext arg3_mf955fce6637eb970
   ) {
      return SHAPE_BY_AGE[arg0_mf955fce6637eb970.getValue(AGE)];
   }

   protected NetherWartBlock(BlockBehaviour.Properties arg0_m4fcee733368cf6f5) {
      super(arg0_m4fcee733368cf6f5);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   protected boolean mayPlaceOn(BlockState arg0_md33052727156d011, BlockGetter arg1_md33052727156d011, BlockPos arg2_md33052727156d011) {
      return arg0_md33052727156d011.is(Blocks.SOUL_SAND);
   }
}

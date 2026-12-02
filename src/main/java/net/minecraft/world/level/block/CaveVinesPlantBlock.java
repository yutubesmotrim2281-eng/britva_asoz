package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

public class CaveVinesPlantBlock extends GrowingPlantBodyBlock implements CaveVines {
   public static final MapCodec<CaveVinesPlantBlock> CODEC = simpleCodec(CaveVinesPlantBlock::new);

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m9f4f0eae003e4acc) {
      arg0_m9f4f0eae003e4acc.add(BERRIES);
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m7f5dec22bd53b531, RandomSource arg1_m7f5dec22bd53b531, BlockPos arg2_m7f5dec22bd53b531, BlockState arg3_m7f5dec22bd53b531
   ) {
      arg0_m7f5dec22bd53b531.setBlock(arg2_m7f5dec22bd53b531, arg3_m7f5dec22bd53b531.setValue(BERRIES, true), 2);
   }

   public CaveVinesPlantBlock(BlockBehaviour.Properties arg0_m59a1ec7b095e9e5d) {
      super(arg0_m59a1ec7b095e9e5d, Direction.DOWN, SHAPE, false);
      this.registerDefaultState(this.stateDefinition.any().setValue(BERRIES, false));
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mdb7654a3f02c12a1, BlockPos arg1_mdb7654a3f02c12a1, BlockState arg2_mdb7654a3f02c12a1) {
      return !arg2_mdb7654a3f02c12a1.getValue(BERRIES);
   }

   @Override
   public MapCodec<CaveVinesPlantBlock> codec() {
      return CODEC;
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_mab7059f3a4b4ff5f, BlockPos arg1_mab7059f3a4b4ff5f, BlockState arg2_mab7059f3a4b4ff5f, boolean arg3_mab7059f3a4b4ff5f
   ) {
      return new ItemStack(Items.GLOW_BERRIES);
   }

   @Override
   protected BlockState updateHeadAfterConvertedFromBody(BlockState arg0_me235d87ed9be69bb, BlockState arg1_me235d87ed9be69bb) {
      return arg1_me235d87ed9be69bb.setValue(BERRIES, arg0_me235d87ed9be69bb.getValue(BERRIES));
   }

   @Override
   protected GrowingPlantHeadBlock getHeadBlock() {
      return (GrowingPlantHeadBlock)Blocks.CAVE_VINES;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_me6d87b7d0dccdb60,
      Level arg1_me6d87b7d0dccdb60,
      BlockPos arg2_me6d87b7d0dccdb60,
      Player arg3_me6d87b7d0dccdb60,
      BlockHitResult arg4_me6d87b7d0dccdb60
   ) {
      return CaveVines.use(arg3_me6d87b7d0dccdb60, arg0_me6d87b7d0dccdb60, arg1_me6d87b7d0dccdb60, arg2_me6d87b7d0dccdb60);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mc20e9ea9ee856b41, RandomSource arg1_mc20e9ea9ee856b41, BlockPos arg2_mc20e9ea9ee856b41, BlockState arg3_mc20e9ea9ee856b41
   ) {
      return true;
   }
}

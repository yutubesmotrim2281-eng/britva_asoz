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

public class CaveVinesBlock extends GrowingPlantHeadBlock implements CaveVines {
   public static final MapCodec<CaveVinesBlock> CODEC = simpleCodec(CaveVinesBlock::new);
   private static final float CHANCE_OF_BERRIES_ON_GROWTH = 0.11F;

   public CaveVinesBlock(BlockBehaviour.Properties arg0_m1a04b894047dac87) {
      super(arg0_m1a04b894047dac87, Direction.DOWN, SHAPE, false, 0.1);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(BERRIES, false));
   }

   @Override
   protected boolean canGrowInto(BlockState arg0_m830e4c8170c18b11) {
      return arg0_m830e4c8170c18b11.isAir();
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m0dfb19f1b20fa44c) {
      super.createBlockStateDefinition(arg0_m0dfb19f1b20fa44c);
      arg0_m0dfb19f1b20fa44c.add(BERRIES);
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m60f6f9bb4ca04f5c,
      Level arg1_m60f6f9bb4ca04f5c,
      BlockPos arg2_m60f6f9bb4ca04f5c,
      Player arg3_m60f6f9bb4ca04f5c,
      BlockHitResult arg4_m60f6f9bb4ca04f5c
   ) {
      return CaveVines.use(arg3_m60f6f9bb4ca04f5c, arg0_m60f6f9bb4ca04f5c, arg1_m60f6f9bb4ca04f5c, arg2_m60f6f9bb4ca04f5c);
   }

   @Override
   public MapCodec<CaveVinesBlock> codec() {
      return CODEC;
   }

   @Override
   protected int getBlocksToGrowWhenBonemealed(RandomSource arg0_m3b6163336b274a69) {
      return 1;
   }

   @Override
   protected Block getBodyBlock() {
      return Blocks.CAVE_VINES_PLANT;
   }

   @Override
   protected BlockState getGrowIntoState(BlockState arg0_m3bc4ed9947a53047, RandomSource arg1_m3bc4ed9947a53047) {
      return super.getGrowIntoState(arg0_m3bc4ed9947a53047, arg1_m3bc4ed9947a53047).setValue(BERRIES, arg1_m3bc4ed9947a53047.nextFloat() < 0.11F);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mdabbfcc535c6c491, RandomSource arg1_mdabbfcc535c6c491, BlockPos arg2_mdabbfcc535c6c491, BlockState arg3_mdabbfcc535c6c491
   ) {
      return true;
   }

   @Override
   protected BlockState updateBodyAfterConvertedFromHead(BlockState arg0_m59ffad41094c4518, BlockState arg1_m59ffad41094c4518) {
      return arg1_m59ffad41094c4518.setValue(BERRIES, arg0_m59ffad41094c4518.getValue(BERRIES));
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_m6a37caf7069cd79a, BlockPos arg1_m6a37caf7069cd79a, BlockState arg2_m6a37caf7069cd79a) {
      return !arg2_m6a37caf7069cd79a.getValue(BERRIES);
   }

   @Override
   protected ItemStack getCloneItemStack(
      LevelReader arg0_m49319c38a3ac6b82, BlockPos arg1_m49319c38a3ac6b82, BlockState arg2_m49319c38a3ac6b82, boolean arg3_m49319c38a3ac6b82
   ) {
      return new ItemStack(Items.GLOW_BERRIES);
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m8c9f633f003b7c72, RandomSource arg1_m8c9f633f003b7c72, BlockPos arg2_m8c9f633f003b7c72, BlockState arg3_m8c9f633f003b7c72
   ) {
      arg0_m8c9f633f003b7c72.setBlock(arg2_m8c9f633f003b7c72, arg3_m8c9f633f003b7c72.setValue(BERRIES, true), 2);
   }
}

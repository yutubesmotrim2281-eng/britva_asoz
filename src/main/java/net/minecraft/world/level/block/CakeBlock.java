package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CakeBlock extends Block {
   public static final MapCodec<CakeBlock> CODEC = simpleCodec(CakeBlock::new);
   public static final int MAX_BITES = 6;
   public static final IntegerProperty BITES = BlockStateProperties.BITES;
   public static final int FULL_CAKE_SIGNAL = getOutputSignal(0);
   protected static final float AABB_OFFSET = 1.0F;
   protected static final float AABB_SIZE_PER_BITE = 2.0F;
   protected static final VoxelShape[] SHAPE_BY_BITE = new VoxelShape[]{
      Block.box(1.0, 0.0, 1.0, 15.0, 8.0, 15.0),
      Block.box(3.0, 0.0, 1.0, 15.0, 8.0, 15.0),
      Block.box(5.0, 0.0, 1.0, 15.0, 8.0, 15.0),
      Block.box(7.0, 0.0, 1.0, 15.0, 8.0, 15.0),
      Block.box(9.0, 0.0, 1.0, 15.0, 8.0, 15.0),
      Block.box(11.0, 0.0, 1.0, 15.0, 8.0, 15.0),
      Block.box(13.0, 0.0, 1.0, 15.0, 8.0, 15.0)
   };

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mbdf0b169704f34d7,
      Level arg1_mbdf0b169704f34d7,
      BlockPos arg2_mbdf0b169704f34d7,
      Player arg3_mbdf0b169704f34d7,
      BlockHitResult arg4_mbdf0b169704f34d7
   ) {
      if (arg1_mbdf0b169704f34d7.isClientSide) {
         if (eat(arg1_mbdf0b169704f34d7, arg2_mbdf0b169704f34d7, arg0_mbdf0b169704f34d7, arg3_mbdf0b169704f34d7).consumesAction()) {
            return InteractionResult.SUCCESS;
         }

         if (arg3_mbdf0b169704f34d7.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()) {
            return InteractionResult.CONSUME;
         }
      }

      return eat(arg1_mbdf0b169704f34d7, arg2_mbdf0b169704f34d7, arg0_mbdf0b169704f34d7, arg3_mbdf0b169704f34d7);
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m64b334ed391dd947, Level arg1_m64b334ed391dd947, BlockPos arg2_m64b334ed391dd947) {
      return getOutputSignal(arg0_m64b334ed391dd947.getValue(BITES));
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m9e308a8c8eb53b78) {
      return true;
   }

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m3043f059d84afcba,
      BlockState arg1_m3043f059d84afcba,
      Level arg2_m3043f059d84afcba,
      BlockPos arg3_m3043f059d84afcba,
      Player arg4_m3043f059d84afcba,
      InteractionHand arg5_m3043f059d84afcba,
      BlockHitResult arg6_m3043f059d84afcba
   ) {
      Item local8_1_m3043f059d84afcba = arg0_m3043f059d84afcba.getItem();
      if (arg0_m3043f059d84afcba.is(ItemTags.CANDLES)
         && arg1_m3043f059d84afcba.getValue(BITES) == 0
         && Block.byItem(local8_1_m3043f059d84afcba) instanceof CandleBlock local9_2_m3043f059d84afcba) {
         arg0_m3043f059d84afcba.consume(1, arg4_m3043f059d84afcba);
         arg2_m3043f059d84afcba.playSound((Player)null, arg3_m3043f059d84afcba, SoundEvents.CAKE_ADD_CANDLE, SoundSource.BLOCKS, 1.0F, 1.0F);
         arg2_m3043f059d84afcba.setBlockAndUpdate(arg3_m3043f059d84afcba, CandleCakeBlock.byCandle(local9_2_m3043f059d84afcba));
         arg2_m3043f059d84afcba.gameEvent(arg4_m3043f059d84afcba, GameEvent.BLOCK_CHANGE, arg3_m3043f059d84afcba);
         arg4_m3043f059d84afcba.awardStat(Stats.ITEM_USED.get(local8_1_m3043f059d84afcba));
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m18a45f672c97de8e,
      LevelReader arg1_m18a45f672c97de8e,
      ScheduledTickAccess arg2_m18a45f672c97de8e,
      BlockPos arg3_m18a45f672c97de8e,
      Direction arg4_m18a45f672c97de8e,
      BlockPos arg5_m18a45f672c97de8e,
      BlockState arg6_m18a45f672c97de8e,
      RandomSource arg7_m18a45f672c97de8e
   ) {
      return arg4_m18a45f672c97de8e == Direction.DOWN && !arg0_m18a45f672c97de8e.canSurvive(arg1_m18a45f672c97de8e, arg3_m18a45f672c97de8e)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m18a45f672c97de8e,
            arg1_m18a45f672c97de8e,
            arg2_m18a45f672c97de8e,
            arg3_m18a45f672c97de8e,
            arg4_m18a45f672c97de8e,
            arg5_m18a45f672c97de8e,
            arg6_m18a45f672c97de8e,
            arg7_m18a45f672c97de8e
         );
   }

   @Override
   public MapCodec<CakeBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m889e54f9e3708338, PathComputationType arg1_m889e54f9e3708338) {
      return false;
   }

   public static int getOutputSignal(int arg0_mfd7ccaedc254efed) {
      return (7 - arg0_mfd7ccaedc254efed) * 2;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m71963f62a9dfa33f) {
      arg0_m71963f62a9dfa33f.add(BITES);
   }

   protected CakeBlock(BlockBehaviour.Properties arg0_mb9387ee503c45243) {
      super(arg0_mb9387ee503c45243);
      this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0));
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m99ac2f4a9654ec36, LevelReader arg1_m99ac2f4a9654ec36, BlockPos arg2_m99ac2f4a9654ec36) {
      return arg1_m99ac2f4a9654ec36.getBlockState(arg2_m99ac2f4a9654ec36.below()).isSolid();
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mc0065dea62e0832d, BlockGetter arg1_mc0065dea62e0832d, BlockPos arg2_mc0065dea62e0832d, CollisionContext arg3_mc0065dea62e0832d
   ) {
      return SHAPE_BY_BITE[arg0_mc0065dea62e0832d.getValue(BITES)];
   }

   protected static InteractionResult eat(
      LevelAccessor arg0_m8564717132c39a70, BlockPos arg1_m8564717132c39a70, BlockState arg2_m8564717132c39a70, Player arg3_m8564717132c39a70
   ) {
      if (!arg3_m8564717132c39a70.canEat(false)) {
         return InteractionResult.PASS;
      }

      arg3_m8564717132c39a70.awardStat(Stats.EAT_CAKE_SLICE);
      arg3_m8564717132c39a70.getFoodData().eat(2, 0.1F);
      int local4_2_m8564717132c39a70 = arg2_m8564717132c39a70.getValue(BITES);
      arg0_m8564717132c39a70.gameEvent(arg3_m8564717132c39a70, GameEvent.EAT, arg1_m8564717132c39a70);
      if (local4_2_m8564717132c39a70 < 6) {
         arg0_m8564717132c39a70.setBlock(arg1_m8564717132c39a70, arg2_m8564717132c39a70.setValue(BITES, local4_2_m8564717132c39a70 + 1), 3);
      } else {
         arg0_m8564717132c39a70.removeBlock(arg1_m8564717132c39a70, false);
         arg0_m8564717132c39a70.gameEvent(arg3_m8564717132c39a70, GameEvent.BLOCK_DESTROY, arg1_m8564717132c39a70);
      }

      return InteractionResult.SUCCESS;
   }
}

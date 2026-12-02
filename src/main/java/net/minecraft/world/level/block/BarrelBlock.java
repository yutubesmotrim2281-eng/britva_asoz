package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BarrelBlock extends BaseEntityBlock {
   public static final MapCodec<BarrelBlock> CODEC = simpleCodec(BarrelBlock::new);
   public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

   @Override
   protected void tick(
      BlockState arg0_m55ba26778c673490, ServerLevel arg1_m55ba26778c673490, BlockPos arg2_m55ba26778c673490, RandomSource arg3_m55ba26778c673490
   ) {
      BlockEntity local5_1_m55ba26778c673490 = arg1_m55ba26778c673490.getBlockEntity(arg2_m55ba26778c673490);
      if (local5_1_m55ba26778c673490 instanceof BarrelBlockEntity) {
         ((BarrelBlockEntity)local5_1_m55ba26778c673490).recheckOpen();
      }
   }

   @Nullable
   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_m02da1fa3b3d895ba, BlockState arg1_m02da1fa3b3d895ba) {
      return new BarrelBlockEntity(arg0_m02da1fa3b3d895ba, arg1_m02da1fa3b3d895ba);
   }

   @Override
   protected BlockState mirror(BlockState arg0_m9f7fccf3181b5819, Mirror arg1_m9f7fccf3181b5819) {
      return arg0_m9f7fccf3181b5819.rotate(arg1_m9f7fccf3181b5819.getRotation(arg0_m9f7fccf3181b5819.getValue(FACING)));
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m4fe6041901a195a2) {
      return true;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m7742030b7b16ac7c) {
      return this.defaultBlockState().setValue(FACING, arg0_m7742030b7b16ac7c.getNearestLookingDirection().getOpposite());
   }

   @Override
   protected void onRemove(
      BlockState arg0_mbeaac64f77a5b40d,
      Level arg1_mbeaac64f77a5b40d,
      BlockPos arg2_mbeaac64f77a5b40d,
      BlockState arg3_mbeaac64f77a5b40d,
      boolean arg4_mbeaac64f77a5b40d
   ) {
      Containers.dropContentsOnDestroy(arg0_mbeaac64f77a5b40d, arg3_mbeaac64f77a5b40d, arg1_mbeaac64f77a5b40d, arg2_mbeaac64f77a5b40d);
      super.onRemove(arg0_mbeaac64f77a5b40d, arg1_mbeaac64f77a5b40d, arg2_mbeaac64f77a5b40d, arg3_mbeaac64f77a5b40d, arg4_mbeaac64f77a5b40d);
   }

   @Override
   protected BlockState rotate(BlockState arg0_mdb27483d9cc0e744, Rotation arg1_mdb27483d9cc0e744) {
      return arg0_mdb27483d9cc0e744.setValue(FACING, arg1_mdb27483d9cc0e744.rotate(arg0_mdb27483d9cc0e744.getValue(FACING)));
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m3d9f1b0da3ccf1ac, Level arg1_m3d9f1b0da3ccf1ac, BlockPos arg2_m3d9f1b0da3ccf1ac) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_m3d9f1b0da3ccf1ac.getBlockEntity(arg2_m3d9f1b0da3ccf1ac));
   }

   @Override
   public MapCodec<BarrelBlock> codec() {
      return CODEC;
   }

   public BarrelBlock(BlockBehaviour.Properties arg0_m46722b86a68274c3) {
      super(arg0_m46722b86a68274c3);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m8fbc2edb1091c51a,
      Level arg1_m8fbc2edb1091c51a,
      BlockPos arg2_m8fbc2edb1091c51a,
      Player arg3_m8fbc2edb1091c51a,
      BlockHitResult arg4_m8fbc2edb1091c51a
   ) {
      if (arg1_m8fbc2edb1091c51a instanceof ServerLevel local6_1_m8fbc2edb1091c51a
         && arg1_m8fbc2edb1091c51a.getBlockEntity(arg2_m8fbc2edb1091c51a) instanceof BarrelBlockEntity local7_2_m8fbc2edb1091c51a) {
         arg3_m8fbc2edb1091c51a.openMenu(local7_2_m8fbc2edb1091c51a);
         arg3_m8fbc2edb1091c51a.awardStat(Stats.OPEN_BARREL);
         PiglinAi.angerNearbyPiglins(local6_1_m8fbc2edb1091c51a, arg3_m8fbc2edb1091c51a, true);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_ma9b27d9ddaa64368) {
      arg0_ma9b27d9ddaa64368.add(FACING, OPEN);
   }
}

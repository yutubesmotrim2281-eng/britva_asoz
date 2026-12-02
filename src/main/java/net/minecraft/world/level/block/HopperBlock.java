package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HopperBlock extends BaseEntityBlock {
   public static final MapCodec<HopperBlock> CODEC = simpleCodec(HopperBlock::new);
   public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING_HOPPER;
   public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;
   private static final VoxelShape TOP = Block.box(0.0, 10.0, 0.0, 16.0, 16.0, 16.0);
   private static final VoxelShape FUNNEL = Block.box(4.0, 4.0, 4.0, 12.0, 10.0, 12.0);
   private static final VoxelShape CONVEX_BASE = Shapes.or(FUNNEL, TOP);
   private static final VoxelShape INSIDE = box(2.0, 11.0, 2.0, 14.0, 16.0, 14.0);
   private static final VoxelShape BASE = Shapes.join(CONVEX_BASE, INSIDE, BooleanOp.ONLY_FIRST);
   private static final VoxelShape DOWN_SHAPE = Shapes.or(BASE, Block.box(6.0, 0.0, 6.0, 10.0, 4.0, 10.0));
   private static final VoxelShape EAST_SHAPE = Shapes.or(BASE, Block.box(12.0, 4.0, 6.0, 16.0, 8.0, 10.0));
   private static final VoxelShape NORTH_SHAPE = Shapes.or(BASE, Block.box(6.0, 4.0, 0.0, 10.0, 8.0, 4.0));
   private static final VoxelShape SOUTH_SHAPE = Shapes.or(BASE, Block.box(6.0, 4.0, 12.0, 10.0, 8.0, 16.0));
   private static final VoxelShape WEST_SHAPE = Shapes.or(BASE, Block.box(0.0, 4.0, 6.0, 4.0, 8.0, 10.0));
   private static final VoxelShape DOWN_INTERACTION_SHAPE = INSIDE;
   private static final VoxelShape EAST_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(12.0, 8.0, 6.0, 16.0, 10.0, 10.0));
   private static final VoxelShape NORTH_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(6.0, 8.0, 0.0, 10.0, 10.0, 4.0));
   private static final VoxelShape SOUTH_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(6.0, 8.0, 12.0, 10.0, 10.0, 16.0));
   private static final VoxelShape WEST_INTERACTION_SHAPE = Shapes.or(INSIDE, Block.box(0.0, 8.0, 6.0, 4.0, 10.0, 10.0));

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m28cd9dabffb84247,
      Level arg1_m28cd9dabffb84247,
      BlockPos arg2_m28cd9dabffb84247,
      Player arg3_m28cd9dabffb84247,
      BlockHitResult arg4_m28cd9dabffb84247
   ) {
      if (!arg1_m28cd9dabffb84247.isClientSide
         && arg1_m28cd9dabffb84247.getBlockEntity(arg2_m28cd9dabffb84247) instanceof HopperBlockEntity local6_1_m28cd9dabffb84247) {
         arg3_m28cd9dabffb84247.openMenu(local6_1_m28cd9dabffb84247);
         arg3_m28cd9dabffb84247.awardStat(Stats.INSPECT_HOPPER);
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected VoxelShape getInteractionShape(BlockState arg0_m4bb938fc6b0f435d, BlockGetter arg1_m4bb938fc6b0f435d, BlockPos arg2_m4bb938fc6b0f435d) {
      switch ((Direction)arg0_m4bb938fc6b0f435d.getValue(FACING)) {
         case DOWN:
            return DOWN_INTERACTION_SHAPE;
         case NORTH:
            return NORTH_INTERACTION_SHAPE;
         case SOUTH:
            return SOUTH_INTERACTION_SHAPE;
         case WEST:
            return WEST_INTERACTION_SHAPE;
         case EAST:
            return EAST_INTERACTION_SHAPE;
         default:
            return INSIDE;
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_mbffed211d7a974cb, Mirror arg1_mbffed211d7a974cb) {
      return arg0_mbffed211d7a974cb.rotate(arg1_mbffed211d7a974cb.getRotation(arg0_mbffed211d7a974cb.getValue(FACING)));
   }

   @Override
   protected BlockState rotate(BlockState arg0_m6d2c7c9cc6b90ea7, Rotation arg1_m6d2c7c9cc6b90ea7) {
      return arg0_m6d2c7c9cc6b90ea7.setValue(FACING, arg1_m6d2c7c9cc6b90ea7.rotate(arg0_m6d2c7c9cc6b90ea7.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb2587735a7a1e1f3) {
      arg0_mb2587735a7a1e1f3.add(FACING, ENABLED);
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_mba3ca2e78e8292dc, Level arg1_mba3ca2e78e8292dc, BlockPos arg2_mba3ca2e78e8292dc) {
      return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(arg1_mba3ca2e78e8292dc.getBlockEntity(arg2_mba3ca2e78e8292dc));
   }

   @Override
   protected void onPlace(
      BlockState arg0_mf7d41a230a7c96f5,
      Level arg1_mf7d41a230a7c96f5,
      BlockPos arg2_mf7d41a230a7c96f5,
      BlockState arg3_mf7d41a230a7c96f5,
      boolean arg4_mf7d41a230a7c96f5
   ) {
      if (!arg3_mf7d41a230a7c96f5.is(arg0_mf7d41a230a7c96f5.getBlock())) {
         this.checkPoweredState(arg1_mf7d41a230a7c96f5, arg2_mf7d41a230a7c96f5, arg0_mf7d41a230a7c96f5);
      }
   }

   @Override
   protected void entityInside(BlockState arg0_m454d59cdb278c8ad, Level arg1_m454d59cdb278c8ad, BlockPos arg2_m454d59cdb278c8ad, Entity arg3_m454d59cdb278c8ad) {
      BlockEntity local5_1_m454d59cdb278c8ad = arg1_m454d59cdb278c8ad.getBlockEntity(arg2_m454d59cdb278c8ad);
      if (local5_1_m454d59cdb278c8ad instanceof HopperBlockEntity) {
         HopperBlockEntity.entityInside(
            arg1_m454d59cdb278c8ad, arg2_m454d59cdb278c8ad, arg0_m454d59cdb278c8ad, arg3_m454d59cdb278c8ad, (HopperBlockEntity)local5_1_m454d59cdb278c8ad
         );
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m2ac69b76b1b3b4f3, PathComputationType arg1_m2ac69b76b1b3b4f3) {
      return false;
   }

   @Nullable
   @Override
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level arg0_m44bea7137397940f, BlockState arg1_m44bea7137397940f, BlockEntityType<T> arg2_m44bea7137397940f
   ) {
      return arg0_m44bea7137397940f.isClientSide ? null : createTickerHelper(arg2_m44bea7137397940f, BlockEntityType.HOPPER, HopperBlockEntity::pushItemsTick);
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m56754fe1843dcc2e) {
      return true;
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_ma85ebc859c981fcb) {
      Direction local2_1_ma85ebc859c981fcb = arg0_ma85ebc859c981fcb.getClickedFace().getOpposite();
      return this.defaultBlockState()
         .setValue(FACING, local2_1_ma85ebc859c981fcb.getAxis() == Direction.Axis.Y ? Direction.DOWN : local2_1_ma85ebc859c981fcb)
         .setValue(ENABLED, true);
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m5d14cc326ef79134,
      Level arg1_m5d14cc326ef79134,
      BlockPos arg2_m5d14cc326ef79134,
      Block arg3_m5d14cc326ef79134,
      @Nullable Orientation arg4_m5d14cc326ef79134,
      boolean arg5_m5d14cc326ef79134
   ) {
      this.checkPoweredState(arg1_m5d14cc326ef79134, arg2_m5d14cc326ef79134, arg0_m5d14cc326ef79134);
   }

   private void checkPoweredState(Level arg0_m273fbaf4034346ee, BlockPos arg1_m273fbaf4034346ee, BlockState arg2_m273fbaf4034346ee) {
      boolean local4_3_m273fbaf4034346ee = !arg0_m273fbaf4034346ee.hasNeighborSignal(arg1_m273fbaf4034346ee);
      if (local4_3_m273fbaf4034346ee != arg2_m273fbaf4034346ee.getValue(ENABLED)) {
         arg0_m273fbaf4034346ee.setBlock(arg1_m273fbaf4034346ee, arg2_m273fbaf4034346ee.setValue(ENABLED, local4_3_m273fbaf4034346ee), 2);
      }
   }

   public HopperBlock(BlockBehaviour.Properties arg0_m97256408177ba503) {
      super(arg0_m97256408177ba503);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.DOWN).setValue(ENABLED, true));
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m5acb894fb1ecc656, BlockGetter arg1_m5acb894fb1ecc656, BlockPos arg2_m5acb894fb1ecc656, CollisionContext arg3_m5acb894fb1ecc656
   ) {
      switch ((Direction)arg0_m5acb894fb1ecc656.getValue(FACING)) {
         case DOWN:
            return DOWN_SHAPE;
         case NORTH:
            return NORTH_SHAPE;
         case SOUTH:
            return SOUTH_SHAPE;
         case WEST:
            return WEST_SHAPE;
         case EAST:
            return EAST_SHAPE;
         default:
            return BASE;
      }
   }

   @Override
   public MapCodec<HopperBlock> codec() {
      return CODEC;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mb317d255b88606b2, BlockState arg1_mb317d255b88606b2) {
      return new HopperBlockEntity(arg0_mb317d255b88606b2, arg1_mb317d255b88606b2);
   }

   @Override
   protected void onRemove(
      BlockState arg0_mbed27c41683c7001,
      Level arg1_mbed27c41683c7001,
      BlockPos arg2_mbed27c41683c7001,
      BlockState arg3_mbed27c41683c7001,
      boolean arg4_mbed27c41683c7001
   ) {
      Containers.dropContentsOnDestroy(arg0_mbed27c41683c7001, arg3_mbed27c41683c7001, arg1_mbed27c41683c7001, arg2_mbed27c41683c7001);
      super.onRemove(arg0_mbed27c41683c7001, arg1_mbed27c41683c7001, arg2_mbed27c41683c7001, arg3_mbed27c41683c7001, arg4_mbed27c41683c7001);
   }
}

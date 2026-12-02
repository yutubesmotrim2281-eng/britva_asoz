package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LecternBlock extends BaseEntityBlock {
   public static final MapCodec<LecternBlock> CODEC = simpleCodec(LecternBlock::new);
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty HAS_BOOK = BlockStateProperties.HAS_BOOK;
   public static final VoxelShape SHAPE_BASE = Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0);
   public static final VoxelShape SHAPE_POST = Block.box(4.0, 2.0, 4.0, 12.0, 14.0, 12.0);
   public static final VoxelShape SHAPE_COMMON = Shapes.or(SHAPE_BASE, SHAPE_POST);
   public static final VoxelShape SHAPE_TOP_PLATE = Block.box(0.0, 15.0, 0.0, 16.0, 15.0, 16.0);
   public static final VoxelShape SHAPE_COLLISION = Shapes.or(SHAPE_COMMON, SHAPE_TOP_PLATE);
   public static final VoxelShape SHAPE_WEST = Shapes.or(
      Block.box(1.0, 10.0, 0.0, 5.333333, 14.0, 16.0),
      Block.box(5.333333, 12.0, 0.0, 9.666667, 16.0, 16.0),
      Block.box(9.666667, 14.0, 0.0, 14.0, 18.0, 16.0),
      SHAPE_COMMON
   );
   public static final VoxelShape SHAPE_NORTH = Shapes.or(
      Block.box(0.0, 10.0, 1.0, 16.0, 14.0, 5.333333),
      Block.box(0.0, 12.0, 5.333333, 16.0, 16.0, 9.666667),
      Block.box(0.0, 14.0, 9.666667, 16.0, 18.0, 14.0),
      SHAPE_COMMON
   );
   public static final VoxelShape SHAPE_EAST = Shapes.or(
      Block.box(10.666667, 10.0, 0.0, 15.0, 14.0, 16.0),
      Block.box(6.333333, 12.0, 0.0, 10.666667, 16.0, 16.0),
      Block.box(2.0, 14.0, 0.0, 6.333333, 18.0, 16.0),
      SHAPE_COMMON
   );
   public static final VoxelShape SHAPE_SOUTH = Shapes.or(
      Block.box(0.0, 10.0, 10.666667, 16.0, 14.0, 15.0),
      Block.box(0.0, 12.0, 6.333333, 16.0, 16.0, 10.666667),
      Block.box(0.0, 14.0, 2.0, 16.0, 18.0, 6.333333),
      SHAPE_COMMON
   );
   private static final int PAGE_CHANGE_IMPULSE_TICKS = 2;

   @Override
   protected InteractionResult useItemOn(
      ItemStack arg0_m96755c1878adf1b5,
      BlockState arg1_m96755c1878adf1b5,
      Level arg2_m96755c1878adf1b5,
      BlockPos arg3_m96755c1878adf1b5,
      Player arg4_m96755c1878adf1b5,
      InteractionHand arg5_m96755c1878adf1b5,
      BlockHitResult arg6_m96755c1878adf1b5
   ) {
      if (arg1_m96755c1878adf1b5.getValue(HAS_BOOK)) {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      } else {
         return arg0_m96755c1878adf1b5.is(ItemTags.LECTERN_BOOKS)
            ? (InteractionResult)(
               tryPlaceBook(arg4_m96755c1878adf1b5, arg2_m96755c1878adf1b5, arg3_m96755c1878adf1b5, arg1_m96755c1878adf1b5, arg0_m96755c1878adf1b5)
                  ? InteractionResult.SUCCESS
                  : InteractionResult.PASS
            )
            : (InteractionResult)(
               arg0_m96755c1878adf1b5.isEmpty() && arg5_m96755c1878adf1b5 == InteractionHand.MAIN_HAND
                  ? InteractionResult.PASS
                  : InteractionResult.TRY_WITH_EMPTY_HAND
            );
      }
   }

   private void popBook(BlockState arg0_m4a41868acdfe5670, Level arg1_m4a41868acdfe5670, BlockPos arg2_m4a41868acdfe5670) {
      if (arg1_m4a41868acdfe5670.getBlockEntity(arg2_m4a41868acdfe5670) instanceof LecternBlockEntity local4_1_m4a41868acdfe5670) {
         Direction local5_2_m4a41868acdfe5670 = arg0_m4a41868acdfe5670.getValue(FACING);
         ItemStack local6_3_m4a41868acdfe5670 = local4_1_m4a41868acdfe5670.getBook().copy();
         float local7_4_m4a41868acdfe5670 = 0.25F * local5_2_m4a41868acdfe5670.getStepX();
         float local8_5_m4a41868acdfe5670 = 0.25F * local5_2_m4a41868acdfe5670.getStepZ();
         ItemEntity local9_6_m4a41868acdfe5670 = new ItemEntity(
            arg1_m4a41868acdfe5670,
            arg2_m4a41868acdfe5670.getX() + 0.5 + local7_4_m4a41868acdfe5670,
            arg2_m4a41868acdfe5670.getY() + 1,
            arg2_m4a41868acdfe5670.getZ() + 0.5 + local8_5_m4a41868acdfe5670,
            local6_3_m4a41868acdfe5670
         );
         local9_6_m4a41868acdfe5670.setDefaultPickUpDelay();
         arg1_m4a41868acdfe5670.addFreshEntity(local9_6_m4a41868acdfe5670);
         local4_1_m4a41868acdfe5670.clearContent();
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m489a548b1e9faf47) {
      Level local2_1_m489a548b1e9faf47 = arg0_m489a548b1e9faf47.getLevel();
      ItemStack local3_2_m489a548b1e9faf47 = arg0_m489a548b1e9faf47.getItemInHand();
      Player local4_3_m489a548b1e9faf47 = arg0_m489a548b1e9faf47.getPlayer();
      boolean local5_4_m489a548b1e9faf47 = false;
      if (!local2_1_m489a548b1e9faf47.isClientSide && local4_3_m489a548b1e9faf47 != null && local4_3_m489a548b1e9faf47.canUseGameMasterBlocks()) {
         CustomData local6_5_m489a548b1e9faf47 = local3_2_m489a548b1e9faf47.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
         if (local6_5_m489a548b1e9faf47.contains("Book")) {
            local5_4_m489a548b1e9faf47 = true;
         }
      }

      return this.defaultBlockState()
         .setValue(FACING, arg0_m489a548b1e9faf47.getHorizontalDirection().getOpposite())
         .setValue(HAS_BOOK, local5_4_m489a548b1e9faf47);
   }

   public static boolean tryPlaceBook(
      @Nullable LivingEntity arg0_m07c388b11c69f61a,
      Level arg1_m07c388b11c69f61a,
      BlockPos arg2_m07c388b11c69f61a,
      BlockState arg3_m07c388b11c69f61a,
      ItemStack arg4_m07c388b11c69f61a
   ) {
      if (!arg3_m07c388b11c69f61a.getValue(HAS_BOOK)) {
         if (!arg1_m07c388b11c69f61a.isClientSide) {
            placeBook(arg0_m07c388b11c69f61a, arg1_m07c388b11c69f61a, arg2_m07c388b11c69f61a, arg3_m07c388b11c69f61a, arg4_m07c388b11c69f61a);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   protected BlockState mirror(BlockState arg0_m33a9903f6dd0b5c4, Mirror arg1_m33a9903f6dd0b5c4) {
      return arg0_m33a9903f6dd0b5c4.rotate(arg1_m33a9903f6dd0b5c4.getRotation(arg0_m33a9903f6dd0b5c4.getValue(FACING)));
   }

   private static void placeBook(
      @Nullable LivingEntity arg0_m1120a18235002aff,
      Level arg1_m1120a18235002aff,
      BlockPos arg2_m1120a18235002aff,
      BlockState arg3_m1120a18235002aff,
      ItemStack arg4_m1120a18235002aff
   ) {
      if (arg1_m1120a18235002aff.getBlockEntity(arg2_m1120a18235002aff) instanceof LecternBlockEntity local5_1_m1120a18235002aff) {
         local5_1_m1120a18235002aff.setBook(arg4_m1120a18235002aff.consumeAndReturn(1, arg0_m1120a18235002aff));
         resetBookState(arg0_m1120a18235002aff, arg1_m1120a18235002aff, arg2_m1120a18235002aff, arg3_m1120a18235002aff, true);
         arg1_m1120a18235002aff.playSound((Player)null, arg2_m1120a18235002aff, SoundEvents.BOOK_PUT, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m1cfaa49e9d90375c, PathComputationType arg1_m1cfaa49e9d90375c) {
      return false;
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m44c82d8e798adf76, BlockGetter arg1_m44c82d8e798adf76, BlockPos arg2_m44c82d8e798adf76, CollisionContext arg3_m44c82d8e798adf76
   ) {
      return SHAPE_COLLISION;
   }

   protected LecternBlock(BlockBehaviour.Properties arg0_m8ac595e5937a417e) {
      super(arg0_m8ac595e5937a417e);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(HAS_BOOK, false));
   }

   @Override
   protected int getAnalogOutputSignal(BlockState arg0_m91bc6657c1821def, Level arg1_m91bc6657c1821def, BlockPos arg2_m91bc6657c1821def) {
      if (arg0_m91bc6657c1821def.getValue(HAS_BOOK)) {
         BlockEntity local4_1_m91bc6657c1821def = arg1_m91bc6657c1821def.getBlockEntity(arg2_m91bc6657c1821def);
         if (local4_1_m91bc6657c1821def instanceof LecternBlockEntity) {
            return ((LecternBlockEntity)local4_1_m91bc6657c1821def).getRedstoneSignal();
         }
      }

      return 0;
   }

   @Override
   protected boolean hasAnalogOutputSignal(BlockState arg0_m48d8a91524abcb30) {
      return true;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos arg0_mc251ed2d9c90d199, BlockState arg1_mc251ed2d9c90d199) {
      return new LecternBlockEntity(arg0_mc251ed2d9c90d199, arg1_mc251ed2d9c90d199);
   }

   @Override
   protected BlockState rotate(BlockState arg0_maa9451c771cd54f9, Rotation arg1_maa9451c771cd54f9) {
      return arg0_maa9451c771cd54f9.setValue(FACING, arg1_maa9451c771cd54f9.rotate(arg0_maa9451c771cd54f9.getValue(FACING)));
   }

   public static void resetBookState(
      @Nullable Entity arg0_m6484c15e3af1a4d1,
      Level arg1_m6484c15e3af1a4d1,
      BlockPos arg2_m6484c15e3af1a4d1,
      BlockState arg3_m6484c15e3af1a4d1,
      boolean arg4_m6484c15e3af1a4d1
   ) {
      BlockState local5_1_m6484c15e3af1a4d1 = arg3_m6484c15e3af1a4d1.setValue(POWERED, false).setValue(HAS_BOOK, arg4_m6484c15e3af1a4d1);
      arg1_m6484c15e3af1a4d1.setBlock(arg2_m6484c15e3af1a4d1, local5_1_m6484c15e3af1a4d1, 3);
      arg1_m6484c15e3af1a4d1.gameEvent(GameEvent.BLOCK_CHANGE, arg2_m6484c15e3af1a4d1, GameEvent.Context.of(arg0_m6484c15e3af1a4d1, local5_1_m6484c15e3af1a4d1));
      updateBelow(arg1_m6484c15e3af1a4d1, arg2_m6484c15e3af1a4d1, arg3_m6484c15e3af1a4d1);
   }

   @Override
   protected VoxelShape getOcclusionShape(BlockState arg0_m8dc4cfea2d1b7968) {
      return SHAPE_COMMON;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m22ebc8140590de82) {
      arg0_m22ebc8140590de82.add(FACING, POWERED, HAS_BOOK);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m86e9b42b18dbcdf8, BlockGetter arg1_m86e9b42b18dbcdf8, BlockPos arg2_m86e9b42b18dbcdf8, CollisionContext arg3_m86e9b42b18dbcdf8
   ) {
      switch ((Direction)arg0_m86e9b42b18dbcdf8.getValue(FACING)) {
         case NORTH:
            return SHAPE_NORTH;
         case SOUTH:
            return SHAPE_SOUTH;
         case EAST:
            return SHAPE_EAST;
         case WEST:
            return SHAPE_WEST;
         default:
            return SHAPE_COMMON;
      }
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_mf22f16ad9c20d4bf, BlockGetter arg1_mf22f16ad9c20d4bf, BlockPos arg2_mf22f16ad9c20d4bf, Direction arg3_mf22f16ad9c20d4bf
   ) {
      return arg3_mf22f16ad9c20d4bf == Direction.UP && arg0_mf22f16ad9c20d4bf.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected int getSignal(
      BlockState arg0_mb772df89627369fc, BlockGetter arg1_mb772df89627369fc, BlockPos arg2_mb772df89627369fc, Direction arg3_mb772df89627369fc
   ) {
      return arg0_mb772df89627369fc.getValue(POWERED) ? 15 : 0;
   }

   public static void signalPageChange(Level arg0_m55ecf274a7d07a1e, BlockPos arg1_m55ecf274a7d07a1e, BlockState arg2_m55ecf274a7d07a1e) {
      changePowered(arg0_m55ecf274a7d07a1e, arg1_m55ecf274a7d07a1e, arg2_m55ecf274a7d07a1e, true);
      arg0_m55ecf274a7d07a1e.scheduleTick(arg1_m55ecf274a7d07a1e, arg2_m55ecf274a7d07a1e.getBlock(), 2);
      arg0_m55ecf274a7d07a1e.levelEvent(1043, arg1_m55ecf274a7d07a1e, 0);
   }

   private static void updateBelow(Level arg0_mc4271bd3845b37d7, BlockPos arg1_mc4271bd3845b37d7, BlockState arg2_mc4271bd3845b37d7) {
      Orientation local3_1_mc4271bd3845b37d7 = ExperimentalRedstoneUtils.initialOrientation(
         arg0_mc4271bd3845b37d7, arg2_mc4271bd3845b37d7.getValue(FACING).getOpposite(), Direction.UP
      );
      arg0_mc4271bd3845b37d7.updateNeighborsAt(arg1_mc4271bd3845b37d7.below(), arg2_mc4271bd3845b37d7.getBlock(), local3_1_mc4271bd3845b37d7);
   }

   @Override
   protected void onRemove(
      BlockState arg0_m8af7f09b2e76444f,
      Level arg1_m8af7f09b2e76444f,
      BlockPos arg2_m8af7f09b2e76444f,
      BlockState arg3_m8af7f09b2e76444f,
      boolean arg4_m8af7f09b2e76444f
   ) {
      if (!arg0_m8af7f09b2e76444f.is(arg3_m8af7f09b2e76444f.getBlock())) {
         if (arg0_m8af7f09b2e76444f.getValue(HAS_BOOK)) {
            this.popBook(arg0_m8af7f09b2e76444f, arg1_m8af7f09b2e76444f, arg2_m8af7f09b2e76444f);
         }

         super.onRemove(arg0_m8af7f09b2e76444f, arg1_m8af7f09b2e76444f, arg2_m8af7f09b2e76444f, arg3_m8af7f09b2e76444f, arg4_m8af7f09b2e76444f);
         if (arg0_m8af7f09b2e76444f.getValue(POWERED)) {
            updateBelow(arg1_m8af7f09b2e76444f, arg2_m8af7f09b2e76444f, arg0_m8af7f09b2e76444f);
         }
      }
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_m6338c55dd5cc96c3) {
      return true;
   }

   private static void changePowered(
      Level arg0_me24b8488151f61c9, BlockPos arg1_me24b8488151f61c9, BlockState arg2_me24b8488151f61c9, boolean arg3_me24b8488151f61c9
   ) {
      arg0_me24b8488151f61c9.setBlock(arg1_me24b8488151f61c9, arg2_me24b8488151f61c9.setValue(POWERED, arg3_me24b8488151f61c9), 3);
      updateBelow(arg0_me24b8488151f61c9, arg1_me24b8488151f61c9, arg2_me24b8488151f61c9);
   }

   @Override
   public MapCodec<LecternBlock> codec() {
      return CODEC;
   }

   @Override
   protected void tick(
      BlockState arg0_m472b76ed9d0a8c41, ServerLevel arg1_m472b76ed9d0a8c41, BlockPos arg2_m472b76ed9d0a8c41, RandomSource arg3_m472b76ed9d0a8c41
   ) {
      changePowered(arg1_m472b76ed9d0a8c41, arg2_m472b76ed9d0a8c41, arg0_m472b76ed9d0a8c41, false);
   }

   private void openScreen(Level arg0_mfaa2ffb829319b9d, BlockPos arg1_mfaa2ffb829319b9d, Player arg2_mfaa2ffb829319b9d) {
      BlockEntity local4_1_mfaa2ffb829319b9d = arg0_mfaa2ffb829319b9d.getBlockEntity(arg1_mfaa2ffb829319b9d);
      if (local4_1_mfaa2ffb829319b9d instanceof LecternBlockEntity) {
         arg2_mfaa2ffb829319b9d.openMenu((LecternBlockEntity)local4_1_mfaa2ffb829319b9d);
         arg2_mfaa2ffb829319b9d.awardStat(Stats.INTERACT_WITH_LECTERN);
      }
   }

   @Override
   protected boolean useShapeForLightOcclusion(BlockState arg0_m13872fdf01a00ccd) {
      return true;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m8610e1a886d8fccc,
      Level arg1_m8610e1a886d8fccc,
      BlockPos arg2_m8610e1a886d8fccc,
      Player arg3_m8610e1a886d8fccc,
      BlockHitResult arg4_m8610e1a886d8fccc
   ) {
      if (arg0_m8610e1a886d8fccc.getValue(HAS_BOOK)) {
         if (!arg1_m8610e1a886d8fccc.isClientSide) {
            this.openScreen(arg1_m8610e1a886d8fccc, arg2_m8610e1a886d8fccc, arg3_m8610e1a886d8fccc);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.CONSUME;
      }
   }

   @Nullable
   @Override
   protected MenuProvider getMenuProvider(BlockState arg0_m66352e4b456edd84, Level arg1_m66352e4b456edd84, BlockPos arg2_m66352e4b456edd84) {
      return !arg0_m66352e4b456edd84.getValue(HAS_BOOK) ? null : super.getMenuProvider(arg0_m66352e4b456edd84, arg1_m66352e4b456edd84, arg2_m66352e4b456edd84);
   }
}

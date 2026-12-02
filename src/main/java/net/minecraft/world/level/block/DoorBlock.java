package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DoorBlock extends Block {
   public static final MapCodec<DoorBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mc96cd2fc539c9ab4 -> arg0_mc96cd2fc539c9ab4.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(DoorBlock::type), propertiesCodec())
         .apply(arg0_mc96cd2fc539c9ab4, DoorBlock::new)
   );
   public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
   protected static final float AABB_DOOR_THICKNESS = 3.0F;
   protected static final VoxelShape SOUTH_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
   protected static final VoxelShape NORTH_AABB = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape WEST_AABB = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
   private final BlockSetType type;

   @Override
   protected boolean canSurvive(BlockState arg0_m50ff7c5c29997435, LevelReader arg1_m50ff7c5c29997435, BlockPos arg2_m50ff7c5c29997435) {
      BlockPos local4_1_m50ff7c5c29997435 = arg2_m50ff7c5c29997435.below();
      BlockState local5_2_m50ff7c5c29997435 = arg1_m50ff7c5c29997435.getBlockState(local4_1_m50ff7c5c29997435);
      return arg0_m50ff7c5c29997435.getValue(HALF) == DoubleBlockHalf.LOWER
         ? local5_2_m50ff7c5c29997435.isFaceSturdy(arg1_m50ff7c5c29997435, local4_1_m50ff7c5c29997435, Direction.UP)
         : local5_2_m50ff7c5c29997435.is(this);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m078aa79973e00c8a) {
      arg0_m078aa79973e00c8a.add(HALF, FACING, OPEN, HINGE, POWERED);
   }

   public BlockSetType type() {
      return this.type;
   }

   @Override
   public void setPlacedBy(
      Level arg0_m01664d83e3a0e367,
      BlockPos arg1_m01664d83e3a0e367,
      BlockState arg2_m01664d83e3a0e367,
      LivingEntity arg3_m01664d83e3a0e367,
      ItemStack arg4_m01664d83e3a0e367
   ) {
      arg0_m01664d83e3a0e367.setBlock(arg1_m01664d83e3a0e367.above(), arg2_m01664d83e3a0e367.setValue(HALF, DoubleBlockHalf.UPPER), 3);
   }

   @Override
   protected BlockState mirror(BlockState arg0_maa761c63e4a46a30, Mirror arg1_maa761c63e4a46a30) {
      return arg1_maa761c63e4a46a30 == Mirror.NONE
         ? arg0_maa761c63e4a46a30
         : arg0_maa761c63e4a46a30.rotate(arg1_maa761c63e4a46a30.getRotation(arg0_maa761c63e4a46a30.getValue(FACING))).cycle(HINGE);
   }

   @Override
   public BlockState playerWillDestroy(
      Level arg0_m361889fff497aa76, BlockPos arg1_m361889fff497aa76, BlockState arg2_m361889fff497aa76, Player arg3_m361889fff497aa76
   ) {
      if (!arg0_m361889fff497aa76.isClientSide
         && (arg3_m361889fff497aa76.isCreative() || !arg3_m361889fff497aa76.hasCorrectToolForDrops(arg2_m361889fff497aa76))) {
         DoublePlantBlock.preventDropFromBottomPart(arg0_m361889fff497aa76, arg1_m361889fff497aa76, arg2_m361889fff497aa76, arg3_m361889fff497aa76);
      }

      return super.playerWillDestroy(arg0_m361889fff497aa76, arg1_m361889fff497aa76, arg2_m361889fff497aa76, arg3_m361889fff497aa76);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m06963d8795f08c3f,
      LevelReader arg1_m06963d8795f08c3f,
      ScheduledTickAccess arg2_m06963d8795f08c3f,
      BlockPos arg3_m06963d8795f08c3f,
      Direction arg4_m06963d8795f08c3f,
      BlockPos arg5_m06963d8795f08c3f,
      BlockState arg6_m06963d8795f08c3f,
      RandomSource arg7_m06963d8795f08c3f
   ) {
      DoubleBlockHalf local9_1_m06963d8795f08c3f = arg0_m06963d8795f08c3f.getValue(HALF);
      if (arg4_m06963d8795f08c3f.getAxis() == Direction.Axis.Y
         && local9_1_m06963d8795f08c3f == DoubleBlockHalf.LOWER == (arg4_m06963d8795f08c3f == Direction.UP)) {
         return arg6_m06963d8795f08c3f.getBlock() instanceof DoorBlock && arg6_m06963d8795f08c3f.getValue(HALF) != local9_1_m06963d8795f08c3f
            ? arg6_m06963d8795f08c3f.setValue(HALF, local9_1_m06963d8795f08c3f)
            : Blocks.AIR.defaultBlockState();
      } else {
         return local9_1_m06963d8795f08c3f == DoubleBlockHalf.LOWER
               && arg4_m06963d8795f08c3f == Direction.DOWN
               && !arg0_m06963d8795f08c3f.canSurvive(arg1_m06963d8795f08c3f, arg3_m06963d8795f08c3f)
            ? Blocks.AIR.defaultBlockState()
            : super.updateShape(
               arg0_m06963d8795f08c3f,
               arg1_m06963d8795f08c3f,
               arg2_m06963d8795f08c3f,
               arg3_m06963d8795f08c3f,
               arg4_m06963d8795f08c3f,
               arg5_m06963d8795f08c3f,
               arg6_m06963d8795f08c3f,
               arg7_m06963d8795f08c3f
            );
      }
   }

   @Override
   public MapCodec<? extends DoorBlock> codec() {
      return CODEC;
   }

   public void setOpen(
      @Nullable Entity arg0_m6f1ca55e421d94b8,
      Level arg1_m6f1ca55e421d94b8,
      BlockState arg2_m6f1ca55e421d94b8,
      BlockPos arg3_m6f1ca55e421d94b8,
      boolean arg4_m6f1ca55e421d94b8
   ) {
      if (arg2_m6f1ca55e421d94b8.is(this) && arg2_m6f1ca55e421d94b8.getValue(OPEN) != arg4_m6f1ca55e421d94b8) {
         arg1_m6f1ca55e421d94b8.setBlock(arg3_m6f1ca55e421d94b8, arg2_m6f1ca55e421d94b8.setValue(OPEN, arg4_m6f1ca55e421d94b8), 10);
         this.playSound(arg0_m6f1ca55e421d94b8, arg1_m6f1ca55e421d94b8, arg3_m6f1ca55e421d94b8, arg4_m6f1ca55e421d94b8);
         arg1_m6f1ca55e421d94b8.gameEvent(arg0_m6f1ca55e421d94b8, arg4_m6f1ca55e421d94b8 ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, arg3_m6f1ca55e421d94b8);
      }
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m830e287fe439a53b,
      ServerLevel arg1_m830e287fe439a53b,
      BlockPos arg2_m830e287fe439a53b,
      Explosion arg3_m830e287fe439a53b,
      BiConsumer<ItemStack, BlockPos> arg4_m830e287fe439a53b
   ) {
      if (arg3_m830e287fe439a53b.canTriggerBlocks()
         && arg0_m830e287fe439a53b.getValue(HALF) == DoubleBlockHalf.LOWER
         && this.type.canOpenByWindCharge()
         && !arg0_m830e287fe439a53b.getValue(POWERED)) {
         this.setOpen(null, arg1_m830e287fe439a53b, arg0_m830e287fe439a53b, arg2_m830e287fe439a53b, !this.isOpen(arg0_m830e287fe439a53b));
      }

      super.onExplosionHit(arg0_m830e287fe439a53b, arg1_m830e287fe439a53b, arg2_m830e287fe439a53b, arg3_m830e287fe439a53b, arg4_m830e287fe439a53b);
   }

   public static boolean isWoodenDoor(Level arg0_m385aa20e910d9e8d, BlockPos arg1_m385aa20e910d9e8d) {
      return isWoodenDoor(arg0_m385aa20e910d9e8d.getBlockState(arg1_m385aa20e910d9e8d));
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_m35081a1e50d4898e,
      Level arg1_m35081a1e50d4898e,
      BlockPos arg2_m35081a1e50d4898e,
      Block arg3_m35081a1e50d4898e,
      @Nullable Orientation arg4_m35081a1e50d4898e,
      boolean arg5_m35081a1e50d4898e
   ) {
      boolean local7_6_m35081a1e50d4898e = arg1_m35081a1e50d4898e.hasNeighborSignal(arg2_m35081a1e50d4898e)
         || arg1_m35081a1e50d4898e.hasNeighborSignal(
            arg2_m35081a1e50d4898e.relative(arg0_m35081a1e50d4898e.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN)
         );
      if (!this.defaultBlockState().is(arg3_m35081a1e50d4898e) && local7_6_m35081a1e50d4898e != arg0_m35081a1e50d4898e.getValue(POWERED)) {
         if (local7_6_m35081a1e50d4898e != arg0_m35081a1e50d4898e.getValue(OPEN)) {
            this.playSound(null, arg1_m35081a1e50d4898e, arg2_m35081a1e50d4898e, local7_6_m35081a1e50d4898e);
            arg1_m35081a1e50d4898e.gameEvent(null, local7_6_m35081a1e50d4898e ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, arg2_m35081a1e50d4898e);
         }

         arg1_m35081a1e50d4898e.setBlock(
            arg2_m35081a1e50d4898e, arg0_m35081a1e50d4898e.setValue(POWERED, local7_6_m35081a1e50d4898e).setValue(OPEN, local7_6_m35081a1e50d4898e), 2
         );
      }
   }

   private DoorHingeSide getHinge(BlockPlaceContext arg0_m705e218ae7a2418e) {
      BlockGetter local2_1_m705e218ae7a2418e = arg0_m705e218ae7a2418e.getLevel();
      BlockPos local3_2_m705e218ae7a2418e = arg0_m705e218ae7a2418e.getClickedPos();
      Direction local4_3_m705e218ae7a2418e = arg0_m705e218ae7a2418e.getHorizontalDirection();
      BlockPos local5_4_m705e218ae7a2418e = local3_2_m705e218ae7a2418e.above();
      Direction local6_5_m705e218ae7a2418e = local4_3_m705e218ae7a2418e.getCounterClockWise();
      BlockPos local7_6_m705e218ae7a2418e = local3_2_m705e218ae7a2418e.relative(local6_5_m705e218ae7a2418e);
      BlockState local8_7_m705e218ae7a2418e = local2_1_m705e218ae7a2418e.getBlockState(local7_6_m705e218ae7a2418e);
      BlockPos local9_8_m705e218ae7a2418e = local5_4_m705e218ae7a2418e.relative(local6_5_m705e218ae7a2418e);
      BlockState local10_9_m705e218ae7a2418e = local2_1_m705e218ae7a2418e.getBlockState(local9_8_m705e218ae7a2418e);
      Direction local11_10_m705e218ae7a2418e = local4_3_m705e218ae7a2418e.getClockWise();
      BlockPos local12_11_m705e218ae7a2418e = local3_2_m705e218ae7a2418e.relative(local11_10_m705e218ae7a2418e);
      BlockState local13_12_m705e218ae7a2418e = local2_1_m705e218ae7a2418e.getBlockState(local12_11_m705e218ae7a2418e);
      BlockPos local14_13_m705e218ae7a2418e = local5_4_m705e218ae7a2418e.relative(local11_10_m705e218ae7a2418e);
      BlockState local15_14_m705e218ae7a2418e = local2_1_m705e218ae7a2418e.getBlockState(local14_13_m705e218ae7a2418e);
      int local16_23_m705e218ae7a2418e = (local8_7_m705e218ae7a2418e.isCollisionShapeFullBlock(local2_1_m705e218ae7a2418e, local7_6_m705e218ae7a2418e) ? -1 : 0)
         + (local10_9_m705e218ae7a2418e.isCollisionShapeFullBlock(local2_1_m705e218ae7a2418e, local9_8_m705e218ae7a2418e) ? -1 : 0)
         + (local13_12_m705e218ae7a2418e.isCollisionShapeFullBlock(local2_1_m705e218ae7a2418e, local12_11_m705e218ae7a2418e) ? 1 : 0)
         + (local15_14_m705e218ae7a2418e.isCollisionShapeFullBlock(local2_1_m705e218ae7a2418e, local14_13_m705e218ae7a2418e) ? 1 : 0);
      boolean local17_26_m705e218ae7a2418e = local8_7_m705e218ae7a2418e.getBlock() instanceof DoorBlock
         && local8_7_m705e218ae7a2418e.getValue(HALF) == DoubleBlockHalf.LOWER;
      boolean local18_29_m705e218ae7a2418e = local13_12_m705e218ae7a2418e.getBlock() instanceof DoorBlock
         && local13_12_m705e218ae7a2418e.getValue(HALF) == DoubleBlockHalf.LOWER;
      if ((!local17_26_m705e218ae7a2418e || local18_29_m705e218ae7a2418e) && local16_23_m705e218ae7a2418e <= 0) {
         if ((!local18_29_m705e218ae7a2418e || local17_26_m705e218ae7a2418e) && local16_23_m705e218ae7a2418e >= 0) {
            int local19_32_m705e218ae7a2418e = local4_3_m705e218ae7a2418e.getStepX();
            int local20_33_m705e218ae7a2418e = local4_3_m705e218ae7a2418e.getStepZ();
            Vec3 local21_34_m705e218ae7a2418e = arg0_m705e218ae7a2418e.getClickLocation();
            double local22_35_m705e218ae7a2418e = local21_34_m705e218ae7a2418e.x - local3_2_m705e218ae7a2418e.getX();
            double local24_36_m705e218ae7a2418e = local21_34_m705e218ae7a2418e.z - local3_2_m705e218ae7a2418e.getZ();
            return local19_32_m705e218ae7a2418e < 0 && local24_36_m705e218ae7a2418e < 0.5
                  || local19_32_m705e218ae7a2418e > 0 && local24_36_m705e218ae7a2418e > 0.5
                  || local20_33_m705e218ae7a2418e < 0 && local22_35_m705e218ae7a2418e > 0.5
                  || local20_33_m705e218ae7a2418e > 0 && local22_35_m705e218ae7a2418e < 0.5
               ? DoorHingeSide.RIGHT
               : DoorHingeSide.LEFT;
         } else {
            return DoorHingeSide.LEFT;
         }
      } else {
         return DoorHingeSide.RIGHT;
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m56e8c9a73eb9f954, BlockGetter arg1_m56e8c9a73eb9f954, BlockPos arg2_m56e8c9a73eb9f954, CollisionContext arg3_m56e8c9a73eb9f954
   ) {
      Direction local5_1_m56e8c9a73eb9f954 = arg0_m56e8c9a73eb9f954.getValue(FACING);
      boolean local6_4_m56e8c9a73eb9f954 = !arg0_m56e8c9a73eb9f954.getValue(OPEN);
      boolean local7_7_m56e8c9a73eb9f954 = arg0_m56e8c9a73eb9f954.getValue(HINGE) == DoorHingeSide.RIGHT;

      return switch (local5_1_m56e8c9a73eb9f954) {
         case SOUTH -> local6_4_m56e8c9a73eb9f954 ? SOUTH_AABB : (local7_7_m56e8c9a73eb9f954 ? EAST_AABB : WEST_AABB);
         case WEST -> local6_4_m56e8c9a73eb9f954 ? WEST_AABB : (local7_7_m56e8c9a73eb9f954 ? SOUTH_AABB : NORTH_AABB);
         case NORTH -> local6_4_m56e8c9a73eb9f954 ? NORTH_AABB : (local7_7_m56e8c9a73eb9f954 ? WEST_AABB : EAST_AABB);
         default -> local6_4_m56e8c9a73eb9f954 ? EAST_AABB : (local7_7_m56e8c9a73eb9f954 ? NORTH_AABB : SOUTH_AABB);
      };
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_ma7b367cdf86e1a99, PathComputationType arg1_ma7b367cdf86e1a99) {
      return switch (arg1_ma7b367cdf86e1a99) {
         case LAND, AIR -> arg0_ma7b367cdf86e1a99.getValue(OPEN);
         case WATER -> false;
      };
   }

   protected DoorBlock(BlockSetType arg0_m2032c84de1a0b3b3, BlockBehaviour.Properties arg1_m2032c84de1a0b3b3) {
      super(arg1_m2032c84de1a0b3b3.sound(arg0_m2032c84de1a0b3b3.soundType()));
      this.type = arg0_m2032c84de1a0b3b3;
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false)
            .setValue(HINGE, DoorHingeSide.LEFT)
            .setValue(POWERED, false)
            .setValue(HALF, DoubleBlockHalf.LOWER)
      );
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m0f7971cce297e231) {
      BlockPos local2_1_m0f7971cce297e231 = arg0_m0f7971cce297e231.getClickedPos();
      Level local3_2_m0f7971cce297e231 = arg0_m0f7971cce297e231.getLevel();
      if (local2_1_m0f7971cce297e231.getY() < local3_2_m0f7971cce297e231.getMaxY()
         && local3_2_m0f7971cce297e231.getBlockState(local2_1_m0f7971cce297e231.above()).canBeReplaced(arg0_m0f7971cce297e231)) {
         boolean local4_6_m0f7971cce297e231 = local3_2_m0f7971cce297e231.hasNeighborSignal(local2_1_m0f7971cce297e231)
            || local3_2_m0f7971cce297e231.hasNeighborSignal(local2_1_m0f7971cce297e231.above());
         return this.defaultBlockState()
            .setValue(FACING, arg0_m0f7971cce297e231.getHorizontalDirection())
            .setValue(HINGE, this.getHinge(arg0_m0f7971cce297e231))
            .setValue(POWERED, local4_6_m0f7971cce297e231)
            .setValue(OPEN, local4_6_m0f7971cce297e231)
            .setValue(HALF, DoubleBlockHalf.LOWER);
      } else {
         return null;
      }
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m47e1c15f0f867075,
      Level arg1_m47e1c15f0f867075,
      BlockPos arg2_m47e1c15f0f867075,
      Player arg3_m47e1c15f0f867075,
      BlockHitResult arg4_m47e1c15f0f867075
   ) {
      if (!this.type.canOpenByHand()) {
         return InteractionResult.PASS;
      }

      arg0_m47e1c15f0f867075 = arg0_m47e1c15f0f867075.cycle(OPEN);
      arg1_m47e1c15f0f867075.setBlock(arg2_m47e1c15f0f867075, arg0_m47e1c15f0f867075, 10);
      this.playSound(arg3_m47e1c15f0f867075, arg1_m47e1c15f0f867075, arg2_m47e1c15f0f867075, arg0_m47e1c15f0f867075.getValue(OPEN));
      arg1_m47e1c15f0f867075.gameEvent(
         arg3_m47e1c15f0f867075, this.isOpen(arg0_m47e1c15f0f867075) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, arg2_m47e1c15f0f867075
      );
      return InteractionResult.SUCCESS;
   }

   @Override
   protected BlockState rotate(BlockState arg0_md5cc7e5f48e066b4, Rotation arg1_md5cc7e5f48e066b4) {
      return arg0_md5cc7e5f48e066b4.setValue(FACING, arg1_md5cc7e5f48e066b4.rotate(arg0_md5cc7e5f48e066b4.getValue(FACING)));
   }

   public static boolean isWoodenDoor(BlockState arg0_m2dd4f3f3f23507be) {
      return arg0_m2dd4f3f3f23507be.getBlock() instanceof DoorBlock local1_1_m2dd4f3f3f23507be && local1_1_m2dd4f3f3f23507be.type().canOpenByHand();
   }

   @Override
   protected long getSeed(BlockState arg0_m30fefc09c9c42ce7, BlockPos arg1_m30fefc09c9c42ce7) {
      return Mth.getSeed(
         arg1_m30fefc09c9c42ce7.getX(),
         arg1_m30fefc09c9c42ce7.below(arg0_m30fefc09c9c42ce7.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1).getY(),
         arg1_m30fefc09c9c42ce7.getZ()
      );
   }

   private void playSound(
      @Nullable Entity arg0_mb1d5ad907849802e, Level arg1_mb1d5ad907849802e, BlockPos arg2_mb1d5ad907849802e, boolean arg3_mb1d5ad907849802e
   ) {
      arg1_mb1d5ad907849802e.playSound(
         arg0_mb1d5ad907849802e,
         arg2_mb1d5ad907849802e,
         arg3_mb1d5ad907849802e ? this.type.doorOpen() : this.type.doorClose(),
         SoundSource.BLOCKS,
         1.0F,
         arg1_mb1d5ad907849802e.getRandom().nextFloat() * 0.1F + 0.9F
      );
   }

   public boolean isOpen(BlockState arg0_madca6cdf062030cc) {
      return arg0_madca6cdf062030cc.getValue(OPEN);
   }
}

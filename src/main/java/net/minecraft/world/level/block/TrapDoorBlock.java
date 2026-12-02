package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TrapDoorBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
   public static final MapCodec<TrapDoorBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m24ab5ba141b375c4 -> arg0_m24ab5ba141b375c4.group(
            BlockSetType.CODEC.fieldOf("block_set_type").forGetter(arg0_mc4183a0228a7b06b -> arg0_mc4183a0228a7b06b.type), propertiesCodec()
         )
         .apply(arg0_m24ab5ba141b375c4, TrapDoorBlock::new)
   );
   public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
   public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   protected static final int AABB_THICKNESS = 3;
   protected static final VoxelShape EAST_OPEN_AABB = Block.box(0.0, 0.0, 0.0, 3.0, 16.0, 16.0);
   protected static final VoxelShape WEST_OPEN_AABB = Block.box(13.0, 0.0, 0.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape SOUTH_OPEN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 3.0);
   protected static final VoxelShape NORTH_OPEN_AABB = Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0);
   protected static final VoxelShape BOTTOM_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0);
   protected static final VoxelShape TOP_AABB = Block.box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);
   private final BlockSetType type;

   private void toggle(
      BlockState arg0_md8d0c885425f9e15, Level arg1_md8d0c885425f9e15, BlockPos arg2_md8d0c885425f9e15, @Nullable Player arg3_md8d0c885425f9e15
   ) {
      BlockState local5_1_md8d0c885425f9e15 = arg0_md8d0c885425f9e15.cycle(OPEN);
      arg1_md8d0c885425f9e15.setBlock(arg2_md8d0c885425f9e15, local5_1_md8d0c885425f9e15, 2);
      if (local5_1_md8d0c885425f9e15.getValue(WATERLOGGED)) {
         arg1_md8d0c885425f9e15.scheduleTick(arg2_md8d0c885425f9e15, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_md8d0c885425f9e15));
      }

      this.playSound(arg3_md8d0c885425f9e15, arg1_md8d0c885425f9e15, arg2_md8d0c885425f9e15, local5_1_md8d0c885425f9e15.getValue(OPEN));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mbbeadef4fdd330cd) {
      arg0_mbbeadef4fdd330cd.add(FACING, OPEN, HALF, POWERED, WATERLOGGED);
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m8bb1c6a66a38a45f, PathComputationType arg1_m8bb1c6a66a38a45f) {
      switch (arg1_m8bb1c6a66a38a45f) {
         case LAND:
            return arg0_m8bb1c6a66a38a45f.getValue(OPEN);
         case WATER:
            return arg0_m8bb1c6a66a38a45f.getValue(WATERLOGGED);
         case AIR:
            return arg0_m8bb1c6a66a38a45f.getValue(OPEN);
         default:
            return false;
      }
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m337a99305bb76441) {
      return arg0_m337a99305bb76441.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m337a99305bb76441);
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_mcdb396c14267e60c,
      ServerLevel arg1_mcdb396c14267e60c,
      BlockPos arg2_mcdb396c14267e60c,
      Explosion arg3_mcdb396c14267e60c,
      BiConsumer<ItemStack, BlockPos> arg4_mcdb396c14267e60c
   ) {
      if (arg3_mcdb396c14267e60c.canTriggerBlocks() && this.type.canOpenByWindCharge() && !arg0_mcdb396c14267e60c.getValue(POWERED)) {
         this.toggle(arg0_mcdb396c14267e60c, arg1_mcdb396c14267e60c, arg2_mcdb396c14267e60c, null);
      }

      super.onExplosionHit(arg0_mcdb396c14267e60c, arg1_mcdb396c14267e60c, arg2_mcdb396c14267e60c, arg3_mcdb396c14267e60c, arg4_mcdb396c14267e60c);
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_me8abf905606de0b4,
      Level arg1_me8abf905606de0b4,
      BlockPos arg2_me8abf905606de0b4,
      Block arg3_me8abf905606de0b4,
      @Nullable Orientation arg4_me8abf905606de0b4,
      boolean arg5_me8abf905606de0b4
   ) {
      if (!arg1_me8abf905606de0b4.isClientSide) {
         boolean local7_1_me8abf905606de0b4 = arg1_me8abf905606de0b4.hasNeighborSignal(arg2_me8abf905606de0b4);
         if (local7_1_me8abf905606de0b4 != arg0_me8abf905606de0b4.getValue(POWERED)) {
            if (arg0_me8abf905606de0b4.getValue(OPEN) != local7_1_me8abf905606de0b4) {
               arg0_me8abf905606de0b4 = arg0_me8abf905606de0b4.setValue(OPEN, local7_1_me8abf905606de0b4);
               this.playSound(null, arg1_me8abf905606de0b4, arg2_me8abf905606de0b4, local7_1_me8abf905606de0b4);
            }

            arg1_me8abf905606de0b4.setBlock(arg2_me8abf905606de0b4, arg0_me8abf905606de0b4.setValue(POWERED, local7_1_me8abf905606de0b4), 2);
            if (arg0_me8abf905606de0b4.getValue(WATERLOGGED)) {
               arg1_me8abf905606de0b4.scheduleTick(arg2_me8abf905606de0b4, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_me8abf905606de0b4));
            }
         }
      }
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m789fdb3f77aa3c1e,
      LevelReader arg1_m789fdb3f77aa3c1e,
      ScheduledTickAccess arg2_m789fdb3f77aa3c1e,
      BlockPos arg3_m789fdb3f77aa3c1e,
      Direction arg4_m789fdb3f77aa3c1e,
      BlockPos arg5_m789fdb3f77aa3c1e,
      BlockState arg6_m789fdb3f77aa3c1e,
      RandomSource arg7_m789fdb3f77aa3c1e
   ) {
      if (arg0_m789fdb3f77aa3c1e.getValue(WATERLOGGED)) {
         arg2_m789fdb3f77aa3c1e.scheduleTick(arg3_m789fdb3f77aa3c1e, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m789fdb3f77aa3c1e));
      }

      return super.updateShape(
         arg0_m789fdb3f77aa3c1e,
         arg1_m789fdb3f77aa3c1e,
         arg2_m789fdb3f77aa3c1e,
         arg3_m789fdb3f77aa3c1e,
         arg4_m789fdb3f77aa3c1e,
         arg5_m789fdb3f77aa3c1e,
         arg6_m789fdb3f77aa3c1e,
         arg7_m789fdb3f77aa3c1e
      );
   }

   @Override
   public MapCodec<? extends TrapDoorBlock> codec() {
      return CODEC;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m4962f205b3ebcccb,
      Level arg1_m4962f205b3ebcccb,
      BlockPos arg2_m4962f205b3ebcccb,
      Player arg3_m4962f205b3ebcccb,
      BlockHitResult arg4_m4962f205b3ebcccb
   ) {
      if (!this.type.canOpenByHand()) {
         return InteractionResult.PASS;
      }

      this.toggle(arg0_m4962f205b3ebcccb, arg1_m4962f205b3ebcccb, arg2_m4962f205b3ebcccb, arg3_m4962f205b3ebcccb);
      return InteractionResult.SUCCESS;
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mb8ae48aba34c9a7a, BlockGetter arg1_mb8ae48aba34c9a7a, BlockPos arg2_mb8ae48aba34c9a7a, CollisionContext arg3_mb8ae48aba34c9a7a
   ) {
      if (!arg0_mb8ae48aba34c9a7a.getValue(OPEN)) {
         return arg0_mb8ae48aba34c9a7a.getValue(HALF) == Half.TOP ? TOP_AABB : BOTTOM_AABB;
      }

      switch ((Direction)arg0_mb8ae48aba34c9a7a.getValue(FACING)) {
         case NORTH:
         default:
            return NORTH_OPEN_AABB;
         case SOUTH:
            return SOUTH_OPEN_AABB;
         case WEST:
            return WEST_OPEN_AABB;
         case EAST:
            return EAST_OPEN_AABB;
      }
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m0d63cf0affdf2921) {
      BlockState local2_1_m0d63cf0affdf2921 = this.defaultBlockState();
      FluidState local3_2_m0d63cf0affdf2921 = arg0_m0d63cf0affdf2921.getLevel().getFluidState(arg0_m0d63cf0affdf2921.getClickedPos());
      Direction local4_3_m0d63cf0affdf2921 = arg0_m0d63cf0affdf2921.getClickedFace();
      if (!arg0_m0d63cf0affdf2921.replacingClickedOnBlock() && local4_3_m0d63cf0affdf2921.getAxis().isHorizontal()) {
         local2_1_m0d63cf0affdf2921 = local2_1_m0d63cf0affdf2921.setValue(FACING, local4_3_m0d63cf0affdf2921)
            .setValue(HALF, arg0_m0d63cf0affdf2921.getClickLocation().y - arg0_m0d63cf0affdf2921.getClickedPos().getY() > 0.5 ? Half.TOP : Half.BOTTOM);
      } else {
         local2_1_m0d63cf0affdf2921 = local2_1_m0d63cf0affdf2921.setValue(FACING, arg0_m0d63cf0affdf2921.getHorizontalDirection().getOpposite())
            .setValue(HALF, local4_3_m0d63cf0affdf2921 == Direction.UP ? Half.BOTTOM : Half.TOP);
      }

      if (arg0_m0d63cf0affdf2921.getLevel().hasNeighborSignal(arg0_m0d63cf0affdf2921.getClickedPos())) {
         local2_1_m0d63cf0affdf2921 = local2_1_m0d63cf0affdf2921.setValue(OPEN, true).setValue(POWERED, true);
      }

      return local2_1_m0d63cf0affdf2921.setValue(WATERLOGGED, local3_2_m0d63cf0affdf2921.getType() == Fluids.WATER);
   }

   protected BlockSetType getType() {
      return this.type;
   }

   protected TrapDoorBlock(BlockSetType arg0_mac8b9e395b036df4, BlockBehaviour.Properties arg1_mac8b9e395b036df4) {
      super(arg1_mac8b9e395b036df4.sound(arg0_mac8b9e395b036df4.soundType()));
      this.type = arg0_mac8b9e395b036df4;
      this.registerDefaultState(
         this.stateDefinition
            .any()
            .setValue(FACING, Direction.NORTH)
            .setValue(OPEN, false)
            .setValue(HALF, Half.BOTTOM)
            .setValue(POWERED, false)
            .setValue(WATERLOGGED, false)
      );
   }

   protected void playSound(
      @Nullable Player arg0_m8a882db65744e2a6, Level arg1_m8a882db65744e2a6, BlockPos arg2_m8a882db65744e2a6, boolean arg3_m8a882db65744e2a6
   ) {
      arg1_m8a882db65744e2a6.playSound(
         arg0_m8a882db65744e2a6,
         arg2_m8a882db65744e2a6,
         arg3_m8a882db65744e2a6 ? this.type.trapdoorOpen() : this.type.trapdoorClose(),
         SoundSource.BLOCKS,
         1.0F,
         arg1_m8a882db65744e2a6.getRandom().nextFloat() * 0.1F + 0.9F
      );
      arg1_m8a882db65744e2a6.gameEvent(arg0_m8a882db65744e2a6, arg3_m8a882db65744e2a6 ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, arg2_m8a882db65744e2a6);
   }
}

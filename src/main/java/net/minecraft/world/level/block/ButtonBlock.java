package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ButtonBlock extends FaceAttachedHorizontalDirectionalBlock {
   public static final MapCodec<ButtonBlock> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mfa062e895409e450 -> arg0_mfa062e895409e450.group(
            BlockSetType.CODEC.fieldOf("block_set_type").forGetter(arg0_m638cb3b0285d85c4 -> arg0_m638cb3b0285d85c4.type),
            Codec.intRange(1, 1024).fieldOf("ticks_to_stay_pressed").forGetter(arg0_mbaaab161c96c8a08 -> arg0_mbaaab161c96c8a08.ticksToStayPressed),
            propertiesCodec()
         )
         .apply(arg0_mfa062e895409e450, ButtonBlock::new)
   );
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
   private static final int PRESSED_DEPTH = 1;
   private static final int UNPRESSED_DEPTH = 2;
   protected static final int HALF_AABB_HEIGHT = 2;
   protected static final int HALF_AABB_WIDTH = 3;
   protected static final VoxelShape CEILING_AABB_X = Block.box(6.0, 14.0, 5.0, 10.0, 16.0, 11.0);
   protected static final VoxelShape CEILING_AABB_Z = Block.box(5.0, 14.0, 6.0, 11.0, 16.0, 10.0);
   protected static final VoxelShape FLOOR_AABB_X = Block.box(6.0, 0.0, 5.0, 10.0, 2.0, 11.0);
   protected static final VoxelShape FLOOR_AABB_Z = Block.box(5.0, 0.0, 6.0, 11.0, 2.0, 10.0);
   protected static final VoxelShape NORTH_AABB = Block.box(5.0, 6.0, 14.0, 11.0, 10.0, 16.0);
   protected static final VoxelShape SOUTH_AABB = Block.box(5.0, 6.0, 0.0, 11.0, 10.0, 2.0);
   protected static final VoxelShape WEST_AABB = Block.box(14.0, 6.0, 5.0, 16.0, 10.0, 11.0);
   protected static final VoxelShape EAST_AABB = Block.box(0.0, 6.0, 5.0, 2.0, 10.0, 11.0);
   protected static final VoxelShape PRESSED_CEILING_AABB_X = Block.box(6.0, 15.0, 5.0, 10.0, 16.0, 11.0);
   protected static final VoxelShape PRESSED_CEILING_AABB_Z = Block.box(5.0, 15.0, 6.0, 11.0, 16.0, 10.0);
   protected static final VoxelShape PRESSED_FLOOR_AABB_X = Block.box(6.0, 0.0, 5.0, 10.0, 1.0, 11.0);
   protected static final VoxelShape PRESSED_FLOOR_AABB_Z = Block.box(5.0, 0.0, 6.0, 11.0, 1.0, 10.0);
   protected static final VoxelShape PRESSED_NORTH_AABB = Block.box(5.0, 6.0, 15.0, 11.0, 10.0, 16.0);
   protected static final VoxelShape PRESSED_SOUTH_AABB = Block.box(5.0, 6.0, 0.0, 11.0, 10.0, 1.0);
   protected static final VoxelShape PRESSED_WEST_AABB = Block.box(15.0, 6.0, 5.0, 16.0, 10.0, 11.0);
   protected static final VoxelShape PRESSED_EAST_AABB = Block.box(0.0, 6.0, 5.0, 1.0, 10.0, 11.0);
   private final BlockSetType type;
   private final int ticksToStayPressed;

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_mae0730cd27337cbb,
      Level arg1_mae0730cd27337cbb,
      BlockPos arg2_mae0730cd27337cbb,
      Player arg3_mae0730cd27337cbb,
      BlockHitResult arg4_mae0730cd27337cbb
   ) {
      if (arg0_mae0730cd27337cbb.getValue(POWERED)) {
         return InteractionResult.CONSUME;
      }

      this.press(arg0_mae0730cd27337cbb, arg1_mae0730cd27337cbb, arg2_mae0730cd27337cbb, arg3_mae0730cd27337cbb);
      return InteractionResult.SUCCESS;
   }

   public void press(BlockState arg0_m9ecb9c1c17e15655, Level arg1_m9ecb9c1c17e15655, BlockPos arg2_m9ecb9c1c17e15655, @Nullable Player arg3_m9ecb9c1c17e15655) {
      arg1_m9ecb9c1c17e15655.setBlock(arg2_m9ecb9c1c17e15655, arg0_m9ecb9c1c17e15655.setValue(POWERED, true), 3);
      this.updateNeighbours(arg0_m9ecb9c1c17e15655, arg1_m9ecb9c1c17e15655, arg2_m9ecb9c1c17e15655);
      arg1_m9ecb9c1c17e15655.scheduleTick(arg2_m9ecb9c1c17e15655, this, this.ticksToStayPressed);
      this.playSound(arg3_m9ecb9c1c17e15655, arg1_m9ecb9c1c17e15655, arg2_m9ecb9c1c17e15655, true);
      arg1_m9ecb9c1c17e15655.gameEvent(arg3_m9ecb9c1c17e15655, GameEvent.BLOCK_ACTIVATE, arg2_m9ecb9c1c17e15655);
   }

   @Override
   protected int getSignal(
      BlockState arg0_m0115c452df7fd866, BlockGetter arg1_m0115c452df7fd866, BlockPos arg2_m0115c452df7fd866, Direction arg3_m0115c452df7fd866
   ) {
      return arg0_m0115c452df7fd866.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected void tick(
      BlockState arg0_m2a7bb9317b519cf4, ServerLevel arg1_m2a7bb9317b519cf4, BlockPos arg2_m2a7bb9317b519cf4, RandomSource arg3_m2a7bb9317b519cf4
   ) {
      if (arg0_m2a7bb9317b519cf4.getValue(POWERED)) {
         this.checkPressed(arg0_m2a7bb9317b519cf4, arg1_m2a7bb9317b519cf4, arg2_m2a7bb9317b519cf4);
      }
   }

   @Override
   protected int getDirectSignal(
      BlockState arg0_mdf5c79d97514678a, BlockGetter arg1_mdf5c79d97514678a, BlockPos arg2_mdf5c79d97514678a, Direction arg3_mdf5c79d97514678a
   ) {
      return arg0_mdf5c79d97514678a.getValue(POWERED) && getConnectedDirection(arg0_mdf5c79d97514678a) == arg3_mdf5c79d97514678a ? 15 : 0;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m969b042ff54a90d2) {
      arg0_m969b042ff54a90d2.add(FACING, POWERED, FACE);
   }

   @Override
   protected void onRemove(
      BlockState arg0_m23c1952c8e2eb9c3,
      Level arg1_m23c1952c8e2eb9c3,
      BlockPos arg2_m23c1952c8e2eb9c3,
      BlockState arg3_m23c1952c8e2eb9c3,
      boolean arg4_m23c1952c8e2eb9c3
   ) {
      if (!arg4_m23c1952c8e2eb9c3 && !arg0_m23c1952c8e2eb9c3.is(arg3_m23c1952c8e2eb9c3.getBlock())) {
         if (arg0_m23c1952c8e2eb9c3.getValue(POWERED)) {
            this.updateNeighbours(arg0_m23c1952c8e2eb9c3, arg1_m23c1952c8e2eb9c3, arg2_m23c1952c8e2eb9c3);
         }

         super.onRemove(arg0_m23c1952c8e2eb9c3, arg1_m23c1952c8e2eb9c3, arg2_m23c1952c8e2eb9c3, arg3_m23c1952c8e2eb9c3, arg4_m23c1952c8e2eb9c3);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mc1b16af2e028b30e, BlockGetter arg1_mc1b16af2e028b30e, BlockPos arg2_mc1b16af2e028b30e, CollisionContext arg3_mc1b16af2e028b30e
   ) {
      Direction local5_1_mc1b16af2e028b30e = arg0_mc1b16af2e028b30e.getValue(FACING);
      boolean local6_2_mc1b16af2e028b30e = arg0_mc1b16af2e028b30e.getValue(POWERED);
      switch ((AttachFace)arg0_mc1b16af2e028b30e.getValue(FACE)) {
         case FLOOR:
            if (local5_1_mc1b16af2e028b30e.getAxis() == Direction.Axis.X) {
               return local6_2_mc1b16af2e028b30e ? PRESSED_FLOOR_AABB_X : FLOOR_AABB_X;
            }

            return local6_2_mc1b16af2e028b30e ? PRESSED_FLOOR_AABB_Z : FLOOR_AABB_Z;
         case WALL:
            return switch (local5_1_mc1b16af2e028b30e) {
               case EAST -> local6_2_mc1b16af2e028b30e ? PRESSED_EAST_AABB : EAST_AABB;
               case WEST -> local6_2_mc1b16af2e028b30e ? PRESSED_WEST_AABB : WEST_AABB;
               case SOUTH -> local6_2_mc1b16af2e028b30e ? PRESSED_SOUTH_AABB : SOUTH_AABB;
               case NORTH, UP, DOWN -> local6_2_mc1b16af2e028b30e ? PRESSED_NORTH_AABB : NORTH_AABB;
            };
         case CEILING:
         default:
            if (local5_1_mc1b16af2e028b30e.getAxis() == Direction.Axis.X) {
               return local6_2_mc1b16af2e028b30e ? PRESSED_CEILING_AABB_X : CEILING_AABB_X;
            } else {
               return local6_2_mc1b16af2e028b30e ? PRESSED_CEILING_AABB_Z : CEILING_AABB_Z;
            }
      }
   }

   @Override
   protected void onExplosionHit(
      BlockState arg0_m6eaaae7121ad18d3,
      ServerLevel arg1_m6eaaae7121ad18d3,
      BlockPos arg2_m6eaaae7121ad18d3,
      Explosion arg3_m6eaaae7121ad18d3,
      BiConsumer<ItemStack, BlockPos> arg4_m6eaaae7121ad18d3
   ) {
      if (arg3_m6eaaae7121ad18d3.canTriggerBlocks() && !arg0_m6eaaae7121ad18d3.getValue(POWERED)) {
         this.press(arg0_m6eaaae7121ad18d3, arg1_m6eaaae7121ad18d3, arg2_m6eaaae7121ad18d3, null);
      }

      super.onExplosionHit(arg0_m6eaaae7121ad18d3, arg1_m6eaaae7121ad18d3, arg2_m6eaaae7121ad18d3, arg3_m6eaaae7121ad18d3, arg4_m6eaaae7121ad18d3);
   }

   protected SoundEvent getSound(boolean arg0_md5bcb26a93797a7a) {
      return arg0_md5bcb26a93797a7a ? this.type.buttonClickOn() : this.type.buttonClickOff();
   }

   @Override
   protected void entityInside(BlockState arg0_m770cb204501159ac, Level arg1_m770cb204501159ac, BlockPos arg2_m770cb204501159ac, Entity arg3_m770cb204501159ac) {
      if (!arg1_m770cb204501159ac.isClientSide && this.type.canButtonBeActivatedByArrows() && !arg0_m770cb204501159ac.getValue(POWERED)) {
         this.checkPressed(arg0_m770cb204501159ac, arg1_m770cb204501159ac, arg2_m770cb204501159ac);
      }
   }

   protected ButtonBlock(BlockSetType arg0_m69784bd27401d669, int arg1_m69784bd27401d669, BlockBehaviour.Properties arg2_m69784bd27401d669) {
      super(arg2_m69784bd27401d669.sound(arg0_m69784bd27401d669.soundType()));
      this.type = arg0_m69784bd27401d669;
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false).setValue(FACE, AttachFace.WALL));
      this.ticksToStayPressed = arg1_m69784bd27401d669;
   }

   @Override
   protected boolean isSignalSource(BlockState arg0_ma2c419f860ecf679) {
      return true;
   }

   private void updateNeighbours(BlockState arg0_m0c5832a10dc52391, Level arg1_m0c5832a10dc52391, BlockPos arg2_m0c5832a10dc52391) {
      Direction local4_1_m0c5832a10dc52391 = getConnectedDirection(arg0_m0c5832a10dc52391).getOpposite();
      Orientation local5_4_m0c5832a10dc52391 = ExperimentalRedstoneUtils.initialOrientation(
         arg1_m0c5832a10dc52391,
         local4_1_m0c5832a10dc52391,
         local4_1_m0c5832a10dc52391.getAxis().isHorizontal() ? Direction.UP : arg0_m0c5832a10dc52391.getValue(FACING)
      );
      arg1_m0c5832a10dc52391.updateNeighborsAt(arg2_m0c5832a10dc52391, this, local5_4_m0c5832a10dc52391);
      arg1_m0c5832a10dc52391.updateNeighborsAt(arg2_m0c5832a10dc52391.relative(local4_1_m0c5832a10dc52391), this, local5_4_m0c5832a10dc52391);
   }

   protected void checkPressed(BlockState arg0_m0a4be2ce534cb4a4, Level arg1_m0a4be2ce534cb4a4, BlockPos arg2_m0a4be2ce534cb4a4) {
      AbstractArrow local4_3_m0a4be2ce534cb4a4 = this.type.canButtonBeActivatedByArrows()
         ? arg1_m0a4be2ce534cb4a4.getEntitiesOfClass(
               AbstractArrow.class, arg0_m0a4be2ce534cb4a4.getShape(arg1_m0a4be2ce534cb4a4, arg2_m0a4be2ce534cb4a4).bounds().move(arg2_m0a4be2ce534cb4a4)
            )
            .stream()
            .findFirst()
            .orElse(null)
         : null;
      boolean local5_6_m0a4be2ce534cb4a4 = local4_3_m0a4be2ce534cb4a4 != null;
      boolean local6_7_m0a4be2ce534cb4a4 = arg0_m0a4be2ce534cb4a4.getValue(POWERED);
      if (local5_6_m0a4be2ce534cb4a4 != local6_7_m0a4be2ce534cb4a4) {
         arg1_m0a4be2ce534cb4a4.setBlock(arg2_m0a4be2ce534cb4a4, arg0_m0a4be2ce534cb4a4.setValue(POWERED, local5_6_m0a4be2ce534cb4a4), 3);
         this.updateNeighbours(arg0_m0a4be2ce534cb4a4, arg1_m0a4be2ce534cb4a4, arg2_m0a4be2ce534cb4a4);
         this.playSound(null, arg1_m0a4be2ce534cb4a4, arg2_m0a4be2ce534cb4a4, local5_6_m0a4be2ce534cb4a4);
         arg1_m0a4be2ce534cb4a4.gameEvent(
            local4_3_m0a4be2ce534cb4a4, local5_6_m0a4be2ce534cb4a4 ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, arg2_m0a4be2ce534cb4a4
         );
      }

      if (local5_6_m0a4be2ce534cb4a4) {
         arg1_m0a4be2ce534cb4a4.scheduleTick(new BlockPos(arg2_m0a4be2ce534cb4a4), this, this.ticksToStayPressed);
      }
   }

   @Override
   public MapCodec<ButtonBlock> codec() {
      return CODEC;
   }

   protected void playSound(
      @Nullable Player arg0_m810fd5c5f2fef2b9, LevelAccessor arg1_m810fd5c5f2fef2b9, BlockPos arg2_m810fd5c5f2fef2b9, boolean arg3_m810fd5c5f2fef2b9
   ) {
      arg1_m810fd5c5f2fef2b9.playSound(
         arg3_m810fd5c5f2fef2b9 ? arg0_m810fd5c5f2fef2b9 : null, arg2_m810fd5c5f2fef2b9, this.getSound(arg3_m810fd5c5f2fef2b9), SoundSource.BLOCKS
      );
   }
}

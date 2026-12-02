package net.minecraft.world.level.block;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Tilt;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BigDripleafBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, BonemealableBlock {
   public static final MapCodec<BigDripleafBlock> CODEC = simpleCodec(BigDripleafBlock::new);
   private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final EnumProperty<Tilt> TILT = BlockStateProperties.TILT;
   private static final int NO_TICK = -1;
   private static final Object2IntMap<Tilt> DELAY_UNTIL_NEXT_TILT_STATE = Util.make(new Object2IntArrayMap<>(), arg0_m10416414bba4ddca -> {
      arg0_m10416414bba4ddca.defaultReturnValue(-1);
      arg0_m10416414bba4ddca.put(Tilt.UNSTABLE, 10);
      arg0_m10416414bba4ddca.put(Tilt.PARTIAL, 10);
      arg0_m10416414bba4ddca.put(Tilt.FULL, 100);
   });
   private static final int MAX_GEN_HEIGHT = 5;
   private static final int STEM_WIDTH = 6;
   private static final int ENTITY_DETECTION_MIN_Y = 11;
   private static final int LOWEST_LEAF_TOP = 13;
   private static final Map<Tilt, VoxelShape> LEAF_SHAPES = ImmutableMap.of(
      Tilt.NONE,
      Block.box(0.0, 11.0, 0.0, 16.0, 15.0, 16.0),
      Tilt.UNSTABLE,
      Block.box(0.0, 11.0, 0.0, 16.0, 15.0, 16.0),
      Tilt.PARTIAL,
      Block.box(0.0, 11.0, 0.0, 16.0, 13.0, 16.0),
      Tilt.FULL,
      Shapes.empty()
   );
   private static final VoxelShape STEM_SLICER = Block.box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);
   private static final Map<Direction, VoxelShape> STEM_SHAPES = ImmutableMap.of(
      Direction.NORTH,
      Shapes.joinUnoptimized(BigDripleafStemBlock.NORTH_SHAPE, STEM_SLICER, BooleanOp.ONLY_FIRST),
      Direction.SOUTH,
      Shapes.joinUnoptimized(BigDripleafStemBlock.SOUTH_SHAPE, STEM_SLICER, BooleanOp.ONLY_FIRST),
      Direction.EAST,
      Shapes.joinUnoptimized(BigDripleafStemBlock.EAST_SHAPE, STEM_SLICER, BooleanOp.ONLY_FIRST),
      Direction.WEST,
      Shapes.joinUnoptimized(BigDripleafStemBlock.WEST_SHAPE, STEM_SLICER, BooleanOp.ONLY_FIRST)
   );
   private final Map<BlockState, VoxelShape> shapesCache;

   private static void resetTilt(BlockState arg0_mf847ed2d7bccb85f, Level arg1_mf847ed2d7bccb85f, BlockPos arg2_mf847ed2d7bccb85f) {
      setTilt(arg0_mf847ed2d7bccb85f, arg1_mf847ed2d7bccb85f, arg2_mf847ed2d7bccb85f, Tilt.NONE);
      if (arg0_mf847ed2d7bccb85f.getValue(TILT) != Tilt.NONE) {
         playTiltSound(arg1_mf847ed2d7bccb85f, arg2_mf847ed2d7bccb85f, SoundEvents.BIG_DRIPLEAF_TILT_UP);
      }
   }

   @Override
   protected void tick(
      BlockState arg0_mf0a37e894f6d5320, ServerLevel arg1_mf0a37e894f6d5320, BlockPos arg2_mf0a37e894f6d5320, RandomSource arg3_mf0a37e894f6d5320
   ) {
      if (arg1_mf0a37e894f6d5320.hasNeighborSignal(arg2_mf0a37e894f6d5320)) {
         resetTilt(arg0_mf0a37e894f6d5320, arg1_mf0a37e894f6d5320, arg2_mf0a37e894f6d5320);
      } else {
         Tilt local5_2_mf0a37e894f6d5320 = arg0_mf0a37e894f6d5320.getValue(TILT);
         if (local5_2_mf0a37e894f6d5320 == Tilt.UNSTABLE) {
            this.setTiltAndScheduleTick(
               arg0_mf0a37e894f6d5320, arg1_mf0a37e894f6d5320, arg2_mf0a37e894f6d5320, Tilt.PARTIAL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN
            );
         } else if (local5_2_mf0a37e894f6d5320 == Tilt.PARTIAL) {
            this.setTiltAndScheduleTick(arg0_mf0a37e894f6d5320, arg1_mf0a37e894f6d5320, arg2_mf0a37e894f6d5320, Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN);
         } else if (local5_2_mf0a37e894f6d5320 == Tilt.FULL) {
            resetTilt(arg0_mf0a37e894f6d5320, arg1_mf0a37e894f6d5320, arg2_mf0a37e894f6d5320);
         }
      }
   }

   private static boolean canEntityTilt(BlockPos arg0_mfa2537738b636581, Entity arg1_mfa2537738b636581) {
      return arg1_mfa2537738b636581.onGround() && arg1_mfa2537738b636581.position().y > arg0_mfa2537738b636581.getY() + 0.6875F;
   }

   public static void placeWithRandomHeight(
      LevelAccessor arg0_m1910b9824b57e95c, RandomSource arg1_m1910b9824b57e95c, BlockPos arg2_m1910b9824b57e95c, Direction arg3_m1910b9824b57e95c
   ) {
      int local4_1_m1910b9824b57e95c = Mth.nextInt(arg1_m1910b9824b57e95c, 2, 5);
      BlockPos.MutableBlockPos local5_2_m1910b9824b57e95c = arg2_m1910b9824b57e95c.mutable();
      int local6_3_m1910b9824b57e95c = 0;

      while (
         local6_3_m1910b9824b57e95c < local4_1_m1910b9824b57e95c
            && canPlaceAt(arg0_m1910b9824b57e95c, local5_2_m1910b9824b57e95c, arg0_m1910b9824b57e95c.getBlockState(local5_2_m1910b9824b57e95c))
      ) {
         local6_3_m1910b9824b57e95c++;
         local5_2_m1910b9824b57e95c.move(Direction.UP);
      }

      int local7_5_m1910b9824b57e95c = arg2_m1910b9824b57e95c.getY() + local6_3_m1910b9824b57e95c - 1;
      local5_2_m1910b9824b57e95c.setY(arg2_m1910b9824b57e95c.getY());

      while (local5_2_m1910b9824b57e95c.getY() < local7_5_m1910b9824b57e95c) {
         BigDripleafStemBlock.place(
            arg0_m1910b9824b57e95c, local5_2_m1910b9824b57e95c, arg0_m1910b9824b57e95c.getFluidState(local5_2_m1910b9824b57e95c), arg3_m1910b9824b57e95c
         );
         local5_2_m1910b9824b57e95c.move(Direction.UP);
      }

      place(arg0_m1910b9824b57e95c, local5_2_m1910b9824b57e95c, arg0_m1910b9824b57e95c.getFluidState(local5_2_m1910b9824b57e95c), arg3_m1910b9824b57e95c);
   }

   protected BigDripleafBlock(BlockBehaviour.Properties arg0_m28b4ac6ef40c3038) {
      super(arg0_m28b4ac6ef40c3038);
      this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH).setValue(TILT, Tilt.NONE));
      this.shapesCache = this.getShapeForEachState(BigDripleafBlock::calculateShape);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_m8e8511d2b56ee43b) {
      BlockState local2_1_m8e8511d2b56ee43b = arg0_m8e8511d2b56ee43b.getLevel().getBlockState(arg0_m8e8511d2b56ee43b.getClickedPos().below());
      FluidState local3_2_m8e8511d2b56ee43b = arg0_m8e8511d2b56ee43b.getLevel().getFluidState(arg0_m8e8511d2b56ee43b.getClickedPos());
      boolean local4_6_m8e8511d2b56ee43b = local2_1_m8e8511d2b56ee43b.is(Blocks.BIG_DRIPLEAF) || local2_1_m8e8511d2b56ee43b.is(Blocks.BIG_DRIPLEAF_STEM);
      return this.defaultBlockState()
         .setValue(WATERLOGGED, local3_2_m8e8511d2b56ee43b.isSourceOfType(Fluids.WATER))
         .setValue(
            FACING, local4_6_m8e8511d2b56ee43b ? local2_1_m8e8511d2b56ee43b.getValue(FACING) : arg0_m8e8511d2b56ee43b.getHorizontalDirection().getOpposite()
         );
   }

   @Override
   protected void entityInside(BlockState arg0_m44714f395d5cb135, Level arg1_m44714f395d5cb135, BlockPos arg2_m44714f395d5cb135, Entity arg3_m44714f395d5cb135) {
      if (!arg1_m44714f395d5cb135.isClientSide
         && arg0_m44714f395d5cb135.getValue(TILT) == Tilt.NONE
         && canEntityTilt(arg2_m44714f395d5cb135, arg3_m44714f395d5cb135)
         && !arg1_m44714f395d5cb135.hasNeighborSignal(arg2_m44714f395d5cb135)) {
         this.setTiltAndScheduleTick(arg0_m44714f395d5cb135, arg1_m44714f395d5cb135, arg2_m44714f395d5cb135, Tilt.UNSTABLE, null);
      }
   }

   @Override
   protected void neighborChanged(
      BlockState arg0_md7365e03bdd20ed4,
      Level arg1_md7365e03bdd20ed4,
      BlockPos arg2_md7365e03bdd20ed4,
      Block arg3_md7365e03bdd20ed4,
      @Nullable Orientation arg4_md7365e03bdd20ed4,
      boolean arg5_md7365e03bdd20ed4
   ) {
      if (arg1_md7365e03bdd20ed4.hasNeighborSignal(arg2_md7365e03bdd20ed4)) {
         resetTilt(arg0_md7365e03bdd20ed4, arg1_md7365e03bdd20ed4, arg2_md7365e03bdd20ed4);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_mdc0fc6f5f2628a54, BlockGetter arg1_mdc0fc6f5f2628a54, BlockPos arg2_mdc0fc6f5f2628a54, CollisionContext arg3_mdc0fc6f5f2628a54
   ) {
      return this.shapesCache.get(arg0_mdc0fc6f5f2628a54);
   }

   private static boolean canReplace(BlockState arg0_mae9e4cf249dba733) {
      return arg0_mae9e4cf249dba733.isAir() || arg0_mae9e4cf249dba733.is(Blocks.WATER) || arg0_mae9e4cf249dba733.is(Blocks.SMALL_DRIPLEAF);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mea97deab82e5460b,
      LevelReader arg1_mea97deab82e5460b,
      ScheduledTickAccess arg2_mea97deab82e5460b,
      BlockPos arg3_mea97deab82e5460b,
      Direction arg4_mea97deab82e5460b,
      BlockPos arg5_mea97deab82e5460b,
      BlockState arg6_mea97deab82e5460b,
      RandomSource arg7_mea97deab82e5460b
   ) {
      if (arg4_mea97deab82e5460b == Direction.DOWN && !arg0_mea97deab82e5460b.canSurvive(arg1_mea97deab82e5460b, arg3_mea97deab82e5460b)) {
         return Blocks.AIR.defaultBlockState();
      }

      if (arg0_mea97deab82e5460b.getValue(WATERLOGGED)) {
         arg2_mea97deab82e5460b.scheduleTick(arg3_mea97deab82e5460b, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_mea97deab82e5460b));
      }

      return arg4_mea97deab82e5460b == Direction.UP && arg6_mea97deab82e5460b.is(this)
         ? Blocks.BIG_DRIPLEAF_STEM.withPropertiesOf(arg0_mea97deab82e5460b)
         : super.updateShape(
            arg0_mea97deab82e5460b,
            arg1_mea97deab82e5460b,
            arg2_mea97deab82e5460b,
            arg3_mea97deab82e5460b,
            arg4_mea97deab82e5460b,
            arg5_mea97deab82e5460b,
            arg6_mea97deab82e5460b,
            arg7_mea97deab82e5460b
         );
   }

   private static VoxelShape calculateShape(BlockState arg0_mf1509174ce4555c7) {
      return Shapes.or(LEAF_SHAPES.get(arg0_mf1509174ce4555c7.getValue(TILT)), STEM_SHAPES.get(arg0_mf1509174ce4555c7.getValue(FACING)));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m848a8378789f909d) {
      arg0_m848a8378789f909d.add(WATERLOGGED, FACING, TILT);
   }

   @Override
   protected void onProjectileHit(
      Level arg0_m01719b93180be074, BlockState arg1_m01719b93180be074, BlockHitResult arg2_m01719b93180be074, Projectile arg3_m01719b93180be074
   ) {
      this.setTiltAndScheduleTick(
         arg1_m01719b93180be074, arg0_m01719b93180be074, arg2_m01719b93180be074.getBlockPos(), Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN
      );
   }

   @Override
   public MapCodec<BigDripleafBlock> codec() {
      return CODEC;
   }

   private void setTiltAndScheduleTick(
      BlockState arg0_m15169de37fe1a0f9,
      Level arg1_m15169de37fe1a0f9,
      BlockPos arg2_m15169de37fe1a0f9,
      Tilt arg3_m15169de37fe1a0f9,
      @Nullable SoundEvent arg4_m15169de37fe1a0f9
   ) {
      setTilt(arg0_m15169de37fe1a0f9, arg1_m15169de37fe1a0f9, arg2_m15169de37fe1a0f9, arg3_m15169de37fe1a0f9);
      if (arg4_m15169de37fe1a0f9 != null) {
         playTiltSound(arg1_m15169de37fe1a0f9, arg2_m15169de37fe1a0f9, arg4_m15169de37fe1a0f9);
      }

      int local6_2_m15169de37fe1a0f9 = DELAY_UNTIL_NEXT_TILT_STATE.getInt(arg3_m15169de37fe1a0f9);
      if (local6_2_m15169de37fe1a0f9 != -1) {
         arg1_m15169de37fe1a0f9.scheduleTick(arg2_m15169de37fe1a0f9, this, local6_2_m15169de37fe1a0f9);
      }
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m55c7baac1e143896, BlockGetter arg1_m55c7baac1e143896, BlockPos arg2_m55c7baac1e143896, CollisionContext arg3_m55c7baac1e143896
   ) {
      return LEAF_SHAPES.get(arg0_m55c7baac1e143896.getValue(TILT));
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader arg0_mba4e9dc49489ec2d, BlockPos arg1_mba4e9dc49489ec2d, BlockState arg2_mba4e9dc49489ec2d) {
      BlockState local4_1_mba4e9dc49489ec2d = arg0_mba4e9dc49489ec2d.getBlockState(arg1_mba4e9dc49489ec2d.above());
      return canReplace(local4_1_mba4e9dc49489ec2d);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m79cd0bc48335c1e8) {
      return arg0_m79cd0bc48335c1e8.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m79cd0bc48335c1e8);
   }

   private static void playTiltSound(Level arg0_m378d5b5c16958e14, BlockPos arg1_m378d5b5c16958e14, SoundEvent arg2_m378d5b5c16958e14) {
      float local3_1_m378d5b5c16958e14 = Mth.randomBetween(arg0_m378d5b5c16958e14.random, 0.8F, 1.2F);
      arg0_m378d5b5c16958e14.playSound((Player)null, arg1_m378d5b5c16958e14, arg2_m378d5b5c16958e14, SoundSource.BLOCKS, 1.0F, local3_1_m378d5b5c16958e14);
   }

   protected static boolean place(
      LevelAccessor arg0_m4cb09e3bea1bed02, BlockPos arg1_m4cb09e3bea1bed02, FluidState arg2_m4cb09e3bea1bed02, Direction arg3_m4cb09e3bea1bed02
   ) {
      BlockState local4_1_m4cb09e3bea1bed02 = Blocks.BIG_DRIPLEAF
         .defaultBlockState()
         .setValue(WATERLOGGED, arg2_m4cb09e3bea1bed02.isSourceOfType(Fluids.WATER))
         .setValue(FACING, arg3_m4cb09e3bea1bed02);
      return arg0_m4cb09e3bea1bed02.setBlock(arg1_m4cb09e3bea1bed02, local4_1_m4cb09e3bea1bed02, 3);
   }

   @Override
   public void performBonemeal(
      ServerLevel arg0_m58da6698d8bd97aa, RandomSource arg1_m58da6698d8bd97aa, BlockPos arg2_m58da6698d8bd97aa, BlockState arg3_m58da6698d8bd97aa
   ) {
      BlockPos local5_1_m58da6698d8bd97aa = arg2_m58da6698d8bd97aa.above();
      BlockState local6_2_m58da6698d8bd97aa = arg0_m58da6698d8bd97aa.getBlockState(local5_1_m58da6698d8bd97aa);
      if (canPlaceAt(arg0_m58da6698d8bd97aa, local5_1_m58da6698d8bd97aa, local6_2_m58da6698d8bd97aa)) {
         Direction local7_3_m58da6698d8bd97aa = arg3_m58da6698d8bd97aa.getValue(FACING);
         BigDripleafStemBlock.place(arg0_m58da6698d8bd97aa, arg2_m58da6698d8bd97aa, arg3_m58da6698d8bd97aa.getFluidState(), local7_3_m58da6698d8bd97aa);
         place(arg0_m58da6698d8bd97aa, local5_1_m58da6698d8bd97aa, local6_2_m58da6698d8bd97aa.getFluidState(), local7_3_m58da6698d8bd97aa);
      }
   }

   @Override
   protected boolean canSurvive(BlockState arg0_mdfb1140f9c1da0c8, LevelReader arg1_mdfb1140f9c1da0c8, BlockPos arg2_mdfb1140f9c1da0c8) {
      BlockPos local4_1_mdfb1140f9c1da0c8 = arg2_mdfb1140f9c1da0c8.below();
      BlockState local5_2_mdfb1140f9c1da0c8 = arg1_mdfb1140f9c1da0c8.getBlockState(local4_1_mdfb1140f9c1da0c8);
      return local5_2_mdfb1140f9c1da0c8.is(this)
         || local5_2_mdfb1140f9c1da0c8.is(Blocks.BIG_DRIPLEAF_STEM)
         || local5_2_mdfb1140f9c1da0c8.is(BlockTags.BIG_DRIPLEAF_PLACEABLE);
   }

   @Override
   public boolean isBonemealSuccess(
      Level arg0_mff22709352f26d1d, RandomSource arg1_mff22709352f26d1d, BlockPos arg2_mff22709352f26d1d, BlockState arg3_mff22709352f26d1d
   ) {
      return true;
   }

   protected static boolean canPlaceAt(LevelHeightAccessor arg0_m0ff6519fb723cdfe, BlockPos arg1_m0ff6519fb723cdfe, BlockState arg2_m0ff6519fb723cdfe) {
      return !arg0_m0ff6519fb723cdfe.isOutsideBuildHeight(arg1_m0ff6519fb723cdfe) && canReplace(arg2_m0ff6519fb723cdfe);
   }

   private static void setTilt(BlockState arg0_m9a7b2fb894e19421, Level arg1_m9a7b2fb894e19421, BlockPos arg2_m9a7b2fb894e19421, Tilt arg3_m9a7b2fb894e19421) {
      Tilt local4_1_m9a7b2fb894e19421 = arg0_m9a7b2fb894e19421.getValue(TILT);
      arg1_m9a7b2fb894e19421.setBlock(arg2_m9a7b2fb894e19421, arg0_m9a7b2fb894e19421.setValue(TILT, arg3_m9a7b2fb894e19421), 2);
      if (arg3_m9a7b2fb894e19421.causesVibration() && arg3_m9a7b2fb894e19421 != local4_1_m9a7b2fb894e19421) {
         arg1_m9a7b2fb894e19421.gameEvent(null, GameEvent.BLOCK_CHANGE, arg2_m9a7b2fb894e19421);
      }
   }
}

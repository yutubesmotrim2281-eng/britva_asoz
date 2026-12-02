package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.OptionalInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LeavesBlock extends Block implements SimpleWaterloggedBlock {
   public static final MapCodec<LeavesBlock> CODEC = simpleCodec(LeavesBlock::new);
   public static final int DECAY_DISTANCE = 7;
   public static final IntegerProperty DISTANCE = BlockStateProperties.DISTANCE;
   public static final BooleanProperty PERSISTENT = BlockStateProperties.PERSISTENT;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final int TICK_DELAY = 1;

   @Override
   protected BlockState updateShape(
      BlockState arg0_m1c440b70fa6e5acc,
      LevelReader arg1_m1c440b70fa6e5acc,
      ScheduledTickAccess arg2_m1c440b70fa6e5acc,
      BlockPos arg3_m1c440b70fa6e5acc,
      Direction arg4_m1c440b70fa6e5acc,
      BlockPos arg5_m1c440b70fa6e5acc,
      BlockState arg6_m1c440b70fa6e5acc,
      RandomSource arg7_m1c440b70fa6e5acc
   ) {
      if (arg0_m1c440b70fa6e5acc.getValue(WATERLOGGED)) {
         arg2_m1c440b70fa6e5acc.scheduleTick(arg3_m1c440b70fa6e5acc, Fluids.WATER, Fluids.WATER.getTickDelay(arg1_m1c440b70fa6e5acc));
      }

      int local9_2_m1c440b70fa6e5acc = getDistanceAt(arg6_m1c440b70fa6e5acc) + 1;
      if (local9_2_m1c440b70fa6e5acc != 1 || arg0_m1c440b70fa6e5acc.getValue(DISTANCE) != local9_2_m1c440b70fa6e5acc) {
         arg2_m1c440b70fa6e5acc.scheduleTick(arg3_m1c440b70fa6e5acc, this, 1);
      }

      return arg0_m1c440b70fa6e5acc;
   }

   @Override
   public MapCodec<? extends LeavesBlock> codec() {
      return CODEC;
   }

   private static int getDistanceAt(BlockState arg0_m89818d0d11f5e812) {
      return getOptionalDistanceAt(arg0_m89818d0d11f5e812).orElse(7);
   }

   private static BlockState updateDistance(BlockState arg0_m7bec631a9262f6eb, LevelAccessor arg1_m7bec631a9262f6eb, BlockPos arg2_m7bec631a9262f6eb) {
      int local3_1_m7bec631a9262f6eb = 7;
      BlockPos.MutableBlockPos local4_2_m7bec631a9262f6eb = new BlockPos.MutableBlockPos();

      for (Direction local8_4_m7bec631a9262f6eb : Direction.values()) {
         local4_2_m7bec631a9262f6eb.setWithOffset(arg2_m7bec631a9262f6eb, local8_4_m7bec631a9262f6eb);
         local3_1_m7bec631a9262f6eb = Math.min(local3_1_m7bec631a9262f6eb, getDistanceAt(arg1_m7bec631a9262f6eb.getBlockState(local4_2_m7bec631a9262f6eb)) + 1);
         if (local3_1_m7bec631a9262f6eb == 1) {
            break;
         }
      }

      return arg0_m7bec631a9262f6eb.setValue(DISTANCE, local3_1_m7bec631a9262f6eb);
   }

   @Override
   protected FluidState getFluidState(BlockState arg0_m8ea9e9db29fd5a18) {
      return arg0_m8ea9e9db29fd5a18.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(arg0_m8ea9e9db29fd5a18);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext arg0_mf2b3692a3fd8cb3d) {
      FluidState local2_1_mf2b3692a3fd8cb3d = arg0_mf2b3692a3fd8cb3d.getLevel().getFluidState(arg0_mf2b3692a3fd8cb3d.getClickedPos());
      BlockState local3_4_mf2b3692a3fd8cb3d = this.defaultBlockState()
         .setValue(PERSISTENT, true)
         .setValue(WATERLOGGED, local2_1_mf2b3692a3fd8cb3d.getType() == Fluids.WATER);
      return updateDistance(local3_4_mf2b3692a3fd8cb3d, arg0_mf2b3692a3fd8cb3d.getLevel(), arg0_mf2b3692a3fd8cb3d.getClickedPos());
   }

   @Override
   public void animateTick(
      BlockState arg0_m44aa813fa2ff99ec, Level arg1_m44aa813fa2ff99ec, BlockPos arg2_m44aa813fa2ff99ec, RandomSource arg3_m44aa813fa2ff99ec
   ) {
      if (arg1_m44aa813fa2ff99ec.isRainingAt(arg2_m44aa813fa2ff99ec.above()) && arg3_m44aa813fa2ff99ec.nextInt(15) == 1) {
         BlockPos local5_1_m44aa813fa2ff99ec = arg2_m44aa813fa2ff99ec.below();
         BlockState local6_2_m44aa813fa2ff99ec = arg1_m44aa813fa2ff99ec.getBlockState(local5_1_m44aa813fa2ff99ec);
         if (!local6_2_m44aa813fa2ff99ec.canOcclude()
            || !local6_2_m44aa813fa2ff99ec.isFaceSturdy(arg1_m44aa813fa2ff99ec, local5_1_m44aa813fa2ff99ec, Direction.UP)) {
            ParticleUtils.spawnParticleBelow(arg1_m44aa813fa2ff99ec, arg2_m44aa813fa2ff99ec, arg3_m44aa813fa2ff99ec, ParticleTypes.DRIPPING_WATER);
         }
      }
   }

   @Override
   protected void randomTick(
      BlockState arg0_ma9a91c372fd21948, ServerLevel arg1_ma9a91c372fd21948, BlockPos arg2_ma9a91c372fd21948, RandomSource arg3_ma9a91c372fd21948
   ) {
      if (this.decaying(arg0_ma9a91c372fd21948)) {
         dropResources(arg0_ma9a91c372fd21948, arg1_ma9a91c372fd21948, arg2_ma9a91c372fd21948);
         arg1_ma9a91c372fd21948.removeBlock(arg2_ma9a91c372fd21948, false);
      }
   }

   @Override
   protected void tick(
      BlockState arg0_m4aec23985dcb1616, ServerLevel arg1_m4aec23985dcb1616, BlockPos arg2_m4aec23985dcb1616, RandomSource arg3_m4aec23985dcb1616
   ) {
      arg1_m4aec23985dcb1616.setBlock(arg2_m4aec23985dcb1616, updateDistance(arg0_m4aec23985dcb1616, arg1_m4aec23985dcb1616, arg2_m4aec23985dcb1616), 3);
   }

   public LeavesBlock(BlockBehaviour.Properties arg0_m5c2544ec6800bc2d) {
      super(arg0_m5c2544ec6800bc2d);
      this.registerDefaultState(this.stateDefinition.any().setValue(DISTANCE, 7).setValue(PERSISTENT, false).setValue(WATERLOGGED, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_m62baf0a19834ea27) {
      arg0_m62baf0a19834ea27.add(DISTANCE, PERSISTENT, WATERLOGGED);
   }

   @Override
   protected VoxelShape getBlockSupportShape(BlockState arg0_md8f2f061c9d3a24d, BlockGetter arg1_md8f2f061c9d3a24d, BlockPos arg2_md8f2f061c9d3a24d) {
      return Shapes.empty();
   }

   @Override
   protected int getLightBlock(BlockState arg0_m3bcdf7dd6be15a52) {
      return 1;
   }

   @Override
   protected boolean isRandomlyTicking(BlockState arg0_mb8bc850f174afb28) {
      return arg0_mb8bc850f174afb28.getValue(DISTANCE) == 7 && !arg0_mb8bc850f174afb28.getValue(PERSISTENT);
   }

   public static OptionalInt getOptionalDistanceAt(BlockState arg0_m449087a5a80ee946) {
      if (arg0_m449087a5a80ee946.is(BlockTags.LOGS)) {
         return OptionalInt.of(0);
      } else {
         return arg0_m449087a5a80ee946.hasProperty(DISTANCE) ? OptionalInt.of(arg0_m449087a5a80ee946.getValue(DISTANCE)) : OptionalInt.empty();
      }
   }

   protected boolean decaying(BlockState arg0_m21c491c482dbaa70) {
      return !arg0_m21c491c482dbaa70.getValue(PERSISTENT) && arg0_m21c491c482dbaa70.getValue(DISTANCE) == 7;
   }
}

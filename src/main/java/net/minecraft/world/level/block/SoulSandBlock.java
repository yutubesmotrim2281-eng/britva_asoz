package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SoulSandBlock extends Block {
   public static final MapCodec<SoulSandBlock> CODEC = simpleCodec(SoulSandBlock::new);
   protected static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);
   private static final int BUBBLE_COLUMN_CHECK_DELAY = 20;

   @Override
   protected float getShadeBrightness(BlockState arg0_m329e836aa647d72f, BlockGetter arg1_m329e836aa647d72f, BlockPos arg2_m329e836aa647d72f) {
      return 0.2F;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m8d51634a80f09ffb, PathComputationType arg1_m8d51634a80f09ffb) {
      return false;
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m2d440faa144f9070, BlockGetter arg1_m2d440faa144f9070, BlockPos arg2_m2d440faa144f9070, CollisionContext arg3_m2d440faa144f9070
   ) {
      return SHAPE;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mf53040abf3fefb2e,
      LevelReader arg1_mf53040abf3fefb2e,
      ScheduledTickAccess arg2_mf53040abf3fefb2e,
      BlockPos arg3_mf53040abf3fefb2e,
      Direction arg4_mf53040abf3fefb2e,
      BlockPos arg5_mf53040abf3fefb2e,
      BlockState arg6_mf53040abf3fefb2e,
      RandomSource arg7_mf53040abf3fefb2e
   ) {
      if (arg4_mf53040abf3fefb2e == Direction.UP && arg6_mf53040abf3fefb2e.is(Blocks.WATER)) {
         arg2_mf53040abf3fefb2e.scheduleTick(arg3_mf53040abf3fefb2e, this, 20);
      }

      return super.updateShape(
         arg0_mf53040abf3fefb2e,
         arg1_mf53040abf3fefb2e,
         arg2_mf53040abf3fefb2e,
         arg3_mf53040abf3fefb2e,
         arg4_mf53040abf3fefb2e,
         arg5_mf53040abf3fefb2e,
         arg6_mf53040abf3fefb2e,
         arg7_mf53040abf3fefb2e
      );
   }

   @Override
   protected void onPlace(
      BlockState arg0_m52df22b20cdcaf38,
      Level arg1_m52df22b20cdcaf38,
      BlockPos arg2_m52df22b20cdcaf38,
      BlockState arg3_m52df22b20cdcaf38,
      boolean arg4_m52df22b20cdcaf38
   ) {
      arg1_m52df22b20cdcaf38.scheduleTick(arg2_m52df22b20cdcaf38, this, 20);
   }

   @Override
   protected VoxelShape getVisualShape(
      BlockState arg0_m020b589f9c3c9812, BlockGetter arg1_m020b589f9c3c9812, BlockPos arg2_m020b589f9c3c9812, CollisionContext arg3_m020b589f9c3c9812
   ) {
      return Shapes.block();
   }

   @Override
   public MapCodec<SoulSandBlock> codec() {
      return CODEC;
   }

   @Override
   protected VoxelShape getBlockSupportShape(BlockState arg0_m11eacde9619fe494, BlockGetter arg1_m11eacde9619fe494, BlockPos arg2_m11eacde9619fe494) {
      return Shapes.block();
   }

   @Override
   protected void tick(
      BlockState arg0_mbbcef4ecf429ce35, ServerLevel arg1_mbbcef4ecf429ce35, BlockPos arg2_mbbcef4ecf429ce35, RandomSource arg3_mbbcef4ecf429ce35
   ) {
      BubbleColumnBlock.updateColumn(arg1_mbbcef4ecf429ce35, arg2_mbbcef4ecf429ce35.above(), arg0_mbbcef4ecf429ce35);
   }

   public SoulSandBlock(BlockBehaviour.Properties arg0_mc2c25409ab7f0d9a) {
      super(arg0_mc2c25409ab7f0d9a);
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CactusBlock extends Block {
   public static final MapCodec<CactusBlock> CODEC = simpleCodec(CactusBlock::new);
   public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
   public static final int MAX_AGE = 15;
   protected static final int AABB_OFFSET = 1;
   protected static final VoxelShape COLLISION_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 15.0, 15.0);
   protected static final VoxelShape OUTLINE_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

   @Override
   protected BlockState updateShape(
      BlockState arg0_m8138d7082b82b49d,
      LevelReader arg1_m8138d7082b82b49d,
      ScheduledTickAccess arg2_m8138d7082b82b49d,
      BlockPos arg3_m8138d7082b82b49d,
      Direction arg4_m8138d7082b82b49d,
      BlockPos arg5_m8138d7082b82b49d,
      BlockState arg6_m8138d7082b82b49d,
      RandomSource arg7_m8138d7082b82b49d
   ) {
      if (!arg0_m8138d7082b82b49d.canSurvive(arg1_m8138d7082b82b49d, arg3_m8138d7082b82b49d)) {
         arg2_m8138d7082b82b49d.scheduleTick(arg3_m8138d7082b82b49d, this, 1);
      }

      return super.updateShape(
         arg0_m8138d7082b82b49d,
         arg1_m8138d7082b82b49d,
         arg2_m8138d7082b82b49d,
         arg3_m8138d7082b82b49d,
         arg4_m8138d7082b82b49d,
         arg5_m8138d7082b82b49d,
         arg6_m8138d7082b82b49d,
         arg7_m8138d7082b82b49d
      );
   }

   @Override
   protected void tick(
      BlockState arg0_mf40d61e261c15e52, ServerLevel arg1_mf40d61e261c15e52, BlockPos arg2_mf40d61e261c15e52, RandomSource arg3_mf40d61e261c15e52
   ) {
      if (!arg0_mf40d61e261c15e52.canSurvive(arg1_mf40d61e261c15e52, arg2_mf40d61e261c15e52)) {
         arg1_mf40d61e261c15e52.destroyBlock(arg2_mf40d61e261c15e52, true);
      }
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m42512b2ed0232b4c, BlockGetter arg1_m42512b2ed0232b4c, BlockPos arg2_m42512b2ed0232b4c, CollisionContext arg3_m42512b2ed0232b4c
   ) {
      return OUTLINE_SHAPE;
   }

   @Override
   protected void randomTick(
      BlockState arg0_m4ed96fe1709d6e46, ServerLevel arg1_m4ed96fe1709d6e46, BlockPos arg2_m4ed96fe1709d6e46, RandomSource arg3_m4ed96fe1709d6e46
   ) {
      BlockPos local5_1_m4ed96fe1709d6e46 = arg2_m4ed96fe1709d6e46.above();
      if (arg1_m4ed96fe1709d6e46.isEmptyBlock(local5_1_m4ed96fe1709d6e46)) {
         int local6_2_m4ed96fe1709d6e46 = 1;

         while (arg1_m4ed96fe1709d6e46.getBlockState(arg2_m4ed96fe1709d6e46.below(local6_2_m4ed96fe1709d6e46)).is(this)) {
            local6_2_m4ed96fe1709d6e46++;
         }

         if (local6_2_m4ed96fe1709d6e46 < 3) {
            int local7_4_m4ed96fe1709d6e46 = arg0_m4ed96fe1709d6e46.getValue(AGE);
            if (local7_4_m4ed96fe1709d6e46 == 15) {
               arg1_m4ed96fe1709d6e46.setBlockAndUpdate(local5_1_m4ed96fe1709d6e46, this.defaultBlockState());
               BlockState local8_5_m4ed96fe1709d6e46 = arg0_m4ed96fe1709d6e46.setValue(AGE, 0);
               arg1_m4ed96fe1709d6e46.setBlock(arg2_m4ed96fe1709d6e46, local8_5_m4ed96fe1709d6e46, 4);
               arg1_m4ed96fe1709d6e46.neighborChanged(local8_5_m4ed96fe1709d6e46, local5_1_m4ed96fe1709d6e46, this, null, false);
            } else {
               arg1_m4ed96fe1709d6e46.setBlock(arg2_m4ed96fe1709d6e46, arg0_m4ed96fe1709d6e46.setValue(AGE, local7_4_m4ed96fe1709d6e46 + 1), 4);
            }
         }
      }
   }

   protected CactusBlock(BlockBehaviour.Properties arg0_m4ed7944de456a640) {
      super(arg0_m4ed7944de456a640);
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
   }

   @Override
   public MapCodec<CactusBlock> codec() {
      return CODEC;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m8fa069a9db844357, PathComputationType arg1_m8fa069a9db844357) {
      return false;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> arg0_mb80c7b702b7089c1) {
      arg0_mb80c7b702b7089c1.add(AGE);
   }

   @Override
   protected void entityInside(BlockState arg0_mafe8e7256a529e92, Level arg1_mafe8e7256a529e92, BlockPos arg2_mafe8e7256a529e92, Entity arg3_mafe8e7256a529e92) {
      arg3_mafe8e7256a529e92.hurt(arg1_mafe8e7256a529e92.damageSources().cactus(), 1.0F);
   }

   @Override
   protected VoxelShape getCollisionShape(
      BlockState arg0_m1797b192d096a840, BlockGetter arg1_m1797b192d096a840, BlockPos arg2_m1797b192d096a840, CollisionContext arg3_m1797b192d096a840
   ) {
      return COLLISION_SHAPE;
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m65d0ca3f4d9f413a, LevelReader arg1_m65d0ca3f4d9f413a, BlockPos arg2_m65d0ca3f4d9f413a) {
      for (Direction local5_2_m65d0ca3f4d9f413a : Direction.Plane.HORIZONTAL) {
         BlockState local6_3_m65d0ca3f4d9f413a = arg1_m65d0ca3f4d9f413a.getBlockState(arg2_m65d0ca3f4d9f413a.relative(local5_2_m65d0ca3f4d9f413a));
         if (local6_3_m65d0ca3f4d9f413a.isSolid()
            || arg1_m65d0ca3f4d9f413a.getFluidState(arg2_m65d0ca3f4d9f413a.relative(local5_2_m65d0ca3f4d9f413a)).is(FluidTags.LAVA)) {
            return false;
         }
      }

      BlockState local4_7_m65d0ca3f4d9f413a = arg1_m65d0ca3f4d9f413a.getBlockState(arg2_m65d0ca3f4d9f413a.below());
      return (local4_7_m65d0ca3f4d9f413a.is(Blocks.CACTUS) || local4_7_m65d0ca3f4d9f413a.is(BlockTags.SAND))
         && !arg1_m65d0ca3f4d9f413a.getBlockState(arg2_m65d0ca3f4d9f413a.above()).liquid();
   }
}

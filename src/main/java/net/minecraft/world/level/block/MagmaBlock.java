package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class MagmaBlock extends Block {
   public static final MapCodec<MagmaBlock> CODEC = simpleCodec(MagmaBlock::new);
   private static final int BUBBLE_COLUMN_CHECK_DELAY = 20;

   @Override
   public MapCodec<MagmaBlock> codec() {
      return CODEC;
   }

   @Override
   public void stepOn(Level arg0_mf2a6486182cd2b16, BlockPos arg1_mf2a6486182cd2b16, BlockState arg2_mf2a6486182cd2b16, Entity arg3_mf2a6486182cd2b16) {
      if (!arg3_mf2a6486182cd2b16.isSteppingCarefully() && arg3_mf2a6486182cd2b16 instanceof LivingEntity) {
         arg3_mf2a6486182cd2b16.hurt(arg0_mf2a6486182cd2b16.damageSources().hotFloor(), 1.0F);
      }

      super.stepOn(arg0_mf2a6486182cd2b16, arg1_mf2a6486182cd2b16, arg2_mf2a6486182cd2b16, arg3_mf2a6486182cd2b16);
   }

   @Override
   protected void onPlace(
      BlockState arg0_m7a9d1ed9bbc4a043,
      Level arg1_m7a9d1ed9bbc4a043,
      BlockPos arg2_m7a9d1ed9bbc4a043,
      BlockState arg3_m7a9d1ed9bbc4a043,
      boolean arg4_m7a9d1ed9bbc4a043
   ) {
      arg1_m7a9d1ed9bbc4a043.scheduleTick(arg2_m7a9d1ed9bbc4a043, this, 20);
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_mc192067ebbc81f86,
      LevelReader arg1_mc192067ebbc81f86,
      ScheduledTickAccess arg2_mc192067ebbc81f86,
      BlockPos arg3_mc192067ebbc81f86,
      Direction arg4_mc192067ebbc81f86,
      BlockPos arg5_mc192067ebbc81f86,
      BlockState arg6_mc192067ebbc81f86,
      RandomSource arg7_mc192067ebbc81f86
   ) {
      if (arg4_mc192067ebbc81f86 == Direction.UP && arg6_mc192067ebbc81f86.is(Blocks.WATER)) {
         arg2_mc192067ebbc81f86.scheduleTick(arg3_mc192067ebbc81f86, this, 20);
      }

      return super.updateShape(
         arg0_mc192067ebbc81f86,
         arg1_mc192067ebbc81f86,
         arg2_mc192067ebbc81f86,
         arg3_mc192067ebbc81f86,
         arg4_mc192067ebbc81f86,
         arg5_mc192067ebbc81f86,
         arg6_mc192067ebbc81f86,
         arg7_mc192067ebbc81f86
      );
   }

   @Override
   protected void tick(
      BlockState arg0_m879530791aa9b0fd, ServerLevel arg1_m879530791aa9b0fd, BlockPos arg2_m879530791aa9b0fd, RandomSource arg3_m879530791aa9b0fd
   ) {
      BubbleColumnBlock.updateColumn(arg1_m879530791aa9b0fd, arg2_m879530791aa9b0fd.above(), arg0_m879530791aa9b0fd);
   }

   public MagmaBlock(BlockBehaviour.Properties arg0_mc9363dc5c7a75a63) {
      super(arg0_mc9363dc5c7a75a63);
   }
}

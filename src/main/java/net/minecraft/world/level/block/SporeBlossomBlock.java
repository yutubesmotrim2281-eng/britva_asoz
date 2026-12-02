package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SporeBlossomBlock extends Block {
   public static final MapCodec<SporeBlossomBlock> CODEC = simpleCodec(SporeBlossomBlock::new);
   private static final VoxelShape SHAPE = Block.box(2.0, 13.0, 2.0, 14.0, 16.0, 14.0);
   private static final int ADD_PARTICLE_ATTEMPTS = 14;
   private static final int PARTICLE_XZ_RADIUS = 10;
   private static final int PARTICLE_Y_MAX = 10;

   @Override
   public void animateTick(
      BlockState arg0_mf70d4f17c9ce189f, Level arg1_mf70d4f17c9ce189f, BlockPos arg2_mf70d4f17c9ce189f, RandomSource arg3_mf70d4f17c9ce189f
   ) {
      int local5_1_mf70d4f17c9ce189f = arg2_mf70d4f17c9ce189f.getX();
      int local6_2_mf70d4f17c9ce189f = arg2_mf70d4f17c9ce189f.getY();
      int local7_3_mf70d4f17c9ce189f = arg2_mf70d4f17c9ce189f.getZ();
      double local8_4_mf70d4f17c9ce189f = local5_1_mf70d4f17c9ce189f + arg3_mf70d4f17c9ce189f.nextDouble();
      double local10_5_mf70d4f17c9ce189f = local6_2_mf70d4f17c9ce189f + 0.7;
      double local12_6_mf70d4f17c9ce189f = local7_3_mf70d4f17c9ce189f + arg3_mf70d4f17c9ce189f.nextDouble();
      arg1_mf70d4f17c9ce189f.addParticle(
         ParticleTypes.FALLING_SPORE_BLOSSOM, local8_4_mf70d4f17c9ce189f, local10_5_mf70d4f17c9ce189f, local12_6_mf70d4f17c9ce189f, 0.0, 0.0, 0.0
      );
      BlockPos.MutableBlockPos local14_7_mf70d4f17c9ce189f = new BlockPos.MutableBlockPos();

      for (int local15_8_mf70d4f17c9ce189f = 0; local15_8_mf70d4f17c9ce189f < 14; local15_8_mf70d4f17c9ce189f++) {
         local14_7_mf70d4f17c9ce189f.set(
            local5_1_mf70d4f17c9ce189f + Mth.nextInt(arg3_mf70d4f17c9ce189f, -10, 10),
            local6_2_mf70d4f17c9ce189f - arg3_mf70d4f17c9ce189f.nextInt(10),
            local7_3_mf70d4f17c9ce189f + Mth.nextInt(arg3_mf70d4f17c9ce189f, -10, 10)
         );
         BlockState local16_9_mf70d4f17c9ce189f = arg1_mf70d4f17c9ce189f.getBlockState(local14_7_mf70d4f17c9ce189f);
         if (!local16_9_mf70d4f17c9ce189f.isCollisionShapeFullBlock(arg1_mf70d4f17c9ce189f, local14_7_mf70d4f17c9ce189f)) {
            arg1_mf70d4f17c9ce189f.addParticle(
               ParticleTypes.SPORE_BLOSSOM_AIR,
               local14_7_mf70d4f17c9ce189f.getX() + arg3_mf70d4f17c9ce189f.nextDouble(),
               local14_7_mf70d4f17c9ce189f.getY() + arg3_mf70d4f17c9ce189f.nextDouble(),
               local14_7_mf70d4f17c9ce189f.getZ() + arg3_mf70d4f17c9ce189f.nextDouble(),
               0.0,
               0.0,
               0.0
            );
         }
      }
   }

   @Override
   public MapCodec<SporeBlossomBlock> codec() {
      return CODEC;
   }

   @Override
   protected BlockState updateShape(
      BlockState arg0_m79a18a71c0d56435,
      LevelReader arg1_m79a18a71c0d56435,
      ScheduledTickAccess arg2_m79a18a71c0d56435,
      BlockPos arg3_m79a18a71c0d56435,
      Direction arg4_m79a18a71c0d56435,
      BlockPos arg5_m79a18a71c0d56435,
      BlockState arg6_m79a18a71c0d56435,
      RandomSource arg7_m79a18a71c0d56435
   ) {
      return arg4_m79a18a71c0d56435 == Direction.UP && !this.canSurvive(arg0_m79a18a71c0d56435, arg1_m79a18a71c0d56435, arg3_m79a18a71c0d56435)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(
            arg0_m79a18a71c0d56435,
            arg1_m79a18a71c0d56435,
            arg2_m79a18a71c0d56435,
            arg3_m79a18a71c0d56435,
            arg4_m79a18a71c0d56435,
            arg5_m79a18a71c0d56435,
            arg6_m79a18a71c0d56435,
            arg7_m79a18a71c0d56435
         );
   }

   @Override
   protected boolean canSurvive(BlockState arg0_m8a015a45601cadaa, LevelReader arg1_m8a015a45601cadaa, BlockPos arg2_m8a015a45601cadaa) {
      return Block.canSupportCenter(arg1_m8a015a45601cadaa, arg2_m8a015a45601cadaa.above(), Direction.DOWN)
         && !arg1_m8a015a45601cadaa.isWaterAt(arg2_m8a015a45601cadaa);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_md839f691979142d0, BlockGetter arg1_md839f691979142d0, BlockPos arg2_md839f691979142d0, CollisionContext arg3_md839f691979142d0
   ) {
      return SHAPE;
   }

   public SporeBlossomBlock(BlockBehaviour.Properties arg0_m6d83fad636247cb2) {
      super(arg0_m6d83fad636247cb2);
   }
}

package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DragonEggBlock extends FallingBlock {
   public static final MapCodec<DragonEggBlock> CODEC = simpleCodec(DragonEggBlock::new);
   protected static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

   private void teleport(BlockState arg0_mf21ffbc6d31dea13, Level arg1_mf21ffbc6d31dea13, BlockPos arg2_mf21ffbc6d31dea13) {
      WorldBorder local4_1_mf21ffbc6d31dea13 = arg1_mf21ffbc6d31dea13.getWorldBorder();

      for (int local5_2_mf21ffbc6d31dea13 = 0; local5_2_mf21ffbc6d31dea13 < 1000; local5_2_mf21ffbc6d31dea13++) {
         BlockPos local6_3_mf21ffbc6d31dea13 = arg2_mf21ffbc6d31dea13.offset(
            arg1_mf21ffbc6d31dea13.random.nextInt(16) - arg1_mf21ffbc6d31dea13.random.nextInt(16),
            arg1_mf21ffbc6d31dea13.random.nextInt(8) - arg1_mf21ffbc6d31dea13.random.nextInt(8),
            arg1_mf21ffbc6d31dea13.random.nextInt(16) - arg1_mf21ffbc6d31dea13.random.nextInt(16)
         );
         if (arg1_mf21ffbc6d31dea13.getBlockState(local6_3_mf21ffbc6d31dea13).isAir() && local4_1_mf21ffbc6d31dea13.isWithinBounds(local6_3_mf21ffbc6d31dea13)) {
            if (arg1_mf21ffbc6d31dea13.isClientSide) {
               for (int local7_4_mf21ffbc6d31dea13 = 0; local7_4_mf21ffbc6d31dea13 < 128; local7_4_mf21ffbc6d31dea13++) {
                  double local8_5_mf21ffbc6d31dea13 = arg1_mf21ffbc6d31dea13.random.nextDouble();
                  float local10_6_mf21ffbc6d31dea13 = (arg1_mf21ffbc6d31dea13.random.nextFloat() - 0.5F) * 0.2F;
                  float local11_7_mf21ffbc6d31dea13 = (arg1_mf21ffbc6d31dea13.random.nextFloat() - 0.5F) * 0.2F;
                  float local12_8_mf21ffbc6d31dea13 = (arg1_mf21ffbc6d31dea13.random.nextFloat() - 0.5F) * 0.2F;
                  double local13_9_mf21ffbc6d31dea13 = Mth.lerp(local8_5_mf21ffbc6d31dea13, local6_3_mf21ffbc6d31dea13.getX(), arg2_mf21ffbc6d31dea13.getX())
                     + (arg1_mf21ffbc6d31dea13.random.nextDouble() - 0.5)
                     + 0.5;
                  double local15_10_mf21ffbc6d31dea13 = Mth.lerp(local8_5_mf21ffbc6d31dea13, local6_3_mf21ffbc6d31dea13.getY(), arg2_mf21ffbc6d31dea13.getY())
                     + arg1_mf21ffbc6d31dea13.random.nextDouble()
                     - 0.5;
                  double local17_11_mf21ffbc6d31dea13 = Mth.lerp(local8_5_mf21ffbc6d31dea13, local6_3_mf21ffbc6d31dea13.getZ(), arg2_mf21ffbc6d31dea13.getZ())
                     + (arg1_mf21ffbc6d31dea13.random.nextDouble() - 0.5)
                     + 0.5;
                  arg1_mf21ffbc6d31dea13.addParticle(
                     ParticleTypes.PORTAL,
                     local13_9_mf21ffbc6d31dea13,
                     local15_10_mf21ffbc6d31dea13,
                     local17_11_mf21ffbc6d31dea13,
                     local10_6_mf21ffbc6d31dea13,
                     local11_7_mf21ffbc6d31dea13,
                     local12_8_mf21ffbc6d31dea13
                  );
               }
            } else {
               arg1_mf21ffbc6d31dea13.setBlock(local6_3_mf21ffbc6d31dea13, arg0_mf21ffbc6d31dea13, 2);
               arg1_mf21ffbc6d31dea13.removeBlock(arg2_mf21ffbc6d31dea13, false);
            }

            return;
         }
      }
   }

   @Override
   public MapCodec<DragonEggBlock> codec() {
      return CODEC;
   }

   public DragonEggBlock(BlockBehaviour.Properties arg0_mbfd4e72c8b58df6a) {
      super(arg0_mbfd4e72c8b58df6a);
   }

   @Override
   protected VoxelShape getShape(
      BlockState arg0_m9111de434d917904, BlockGetter arg1_m9111de434d917904, BlockPos arg2_m9111de434d917904, CollisionContext arg3_m9111de434d917904
   ) {
      return SHAPE;
   }

   @Override
   protected int getDelayAfterPlace() {
      return 5;
   }

   @Override
   protected InteractionResult useWithoutItem(
      BlockState arg0_m15d75c08f5467110,
      Level arg1_m15d75c08f5467110,
      BlockPos arg2_m15d75c08f5467110,
      Player arg3_m15d75c08f5467110,
      BlockHitResult arg4_m15d75c08f5467110
   ) {
      this.teleport(arg0_m15d75c08f5467110, arg1_m15d75c08f5467110, arg2_m15d75c08f5467110);
      return InteractionResult.SUCCESS;
   }

   @Override
   protected boolean isPathfindable(BlockState arg0_m7d8d442c1949767d, PathComputationType arg1_m7d8d442c1949767d) {
      return false;
   }

   @Override
   protected void attack(BlockState arg0_mf335d41a727900c3, Level arg1_mf335d41a727900c3, BlockPos arg2_mf335d41a727900c3, Player arg3_mf335d41a727900c3) {
      this.teleport(arg0_mf335d41a727900c3, arg1_mf335d41a727900c3, arg2_mf335d41a727900c3);
   }
}

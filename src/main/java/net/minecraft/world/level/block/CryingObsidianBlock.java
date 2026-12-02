package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class CryingObsidianBlock extends Block {
   public static final MapCodec<CryingObsidianBlock> CODEC = simpleCodec(CryingObsidianBlock::new);

   @Override
   public MapCodec<CryingObsidianBlock> codec() {
      return CODEC;
   }

   @Override
   public void animateTick(
      BlockState arg0_me8b057bb9f2afc21, Level arg1_me8b057bb9f2afc21, BlockPos arg2_me8b057bb9f2afc21, RandomSource arg3_me8b057bb9f2afc21
   ) {
      if (arg3_me8b057bb9f2afc21.nextInt(5) == 0) {
         Direction local5_1_me8b057bb9f2afc21 = Direction.getRandom(arg3_me8b057bb9f2afc21);
         if (local5_1_me8b057bb9f2afc21 != Direction.UP) {
            BlockPos local6_2_me8b057bb9f2afc21 = arg2_me8b057bb9f2afc21.relative(local5_1_me8b057bb9f2afc21);
            BlockState local7_3_me8b057bb9f2afc21 = arg1_me8b057bb9f2afc21.getBlockState(local6_2_me8b057bb9f2afc21);
            if (!arg0_me8b057bb9f2afc21.canOcclude()
               || !local7_3_me8b057bb9f2afc21.isFaceSturdy(arg1_me8b057bb9f2afc21, local6_2_me8b057bb9f2afc21, local5_1_me8b057bb9f2afc21.getOpposite())) {
               double local8_7_me8b057bb9f2afc21 = local5_1_me8b057bb9f2afc21.getStepX() == 0
                  ? arg3_me8b057bb9f2afc21.nextDouble()
                  : 0.5 + local5_1_me8b057bb9f2afc21.getStepX() * 0.6;
               double local10_10_me8b057bb9f2afc21 = local5_1_me8b057bb9f2afc21.getStepY() == 0
                  ? arg3_me8b057bb9f2afc21.nextDouble()
                  : 0.5 + local5_1_me8b057bb9f2afc21.getStepY() * 0.6;
               double local12_13_me8b057bb9f2afc21 = local5_1_me8b057bb9f2afc21.getStepZ() == 0
                  ? arg3_me8b057bb9f2afc21.nextDouble()
                  : 0.5 + local5_1_me8b057bb9f2afc21.getStepZ() * 0.6;
               arg1_me8b057bb9f2afc21.addParticle(
                  ParticleTypes.DRIPPING_OBSIDIAN_TEAR,
                  arg2_me8b057bb9f2afc21.getX() + local8_7_me8b057bb9f2afc21,
                  arg2_me8b057bb9f2afc21.getY() + local10_10_me8b057bb9f2afc21,
                  arg2_me8b057bb9f2afc21.getZ() + local12_13_me8b057bb9f2afc21,
                  0.0,
                  0.0,
                  0.0
               );
            }
         }
      }
   }

   public CryingObsidianBlock(BlockBehaviour.Properties arg0_m3cf2da9e125755aa) {
      super(arg0_m3cf2da9e125755aa);
   }
}

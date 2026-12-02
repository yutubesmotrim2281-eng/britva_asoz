package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class WetSpongeBlock extends Block {
   public static final MapCodec<WetSpongeBlock> CODEC = simpleCodec(WetSpongeBlock::new);

   @Override
   public MapCodec<WetSpongeBlock> codec() {
      return CODEC;
   }

   @Override
   public void animateTick(
      BlockState arg0_me51fea55279e74d7, Level arg1_me51fea55279e74d7, BlockPos arg2_me51fea55279e74d7, RandomSource arg3_me51fea55279e74d7
   ) {
      Direction local5_1_me51fea55279e74d7 = Direction.getRandom(arg3_me51fea55279e74d7);
      if (local5_1_me51fea55279e74d7 != Direction.UP) {
         BlockPos local6_2_me51fea55279e74d7 = arg2_me51fea55279e74d7.relative(local5_1_me51fea55279e74d7);
         BlockState local7_3_me51fea55279e74d7 = arg1_me51fea55279e74d7.getBlockState(local6_2_me51fea55279e74d7);
         if (!arg0_me51fea55279e74d7.canOcclude()
            || !local7_3_me51fea55279e74d7.isFaceSturdy(arg1_me51fea55279e74d7, local6_2_me51fea55279e74d7, local5_1_me51fea55279e74d7.getOpposite())) {
            double local8_5_me51fea55279e74d7 = arg2_me51fea55279e74d7.getX();
            double local10_6_me51fea55279e74d7 = arg2_me51fea55279e74d7.getY();
            double local12_7_me51fea55279e74d7 = arg2_me51fea55279e74d7.getZ();
            if (local5_1_me51fea55279e74d7 == Direction.DOWN) {
               local10_6_me51fea55279e74d7 -= 0.05;
               local8_5_me51fea55279e74d7 += arg3_me51fea55279e74d7.nextDouble();
               local12_7_me51fea55279e74d7 += arg3_me51fea55279e74d7.nextDouble();
            } else {
               local10_6_me51fea55279e74d7 += arg3_me51fea55279e74d7.nextDouble() * 0.8;
               if (local5_1_me51fea55279e74d7.getAxis() == Direction.Axis.X) {
                  local12_7_me51fea55279e74d7 += arg3_me51fea55279e74d7.nextDouble();
                  if (local5_1_me51fea55279e74d7 == Direction.EAST) {
                     local8_5_me51fea55279e74d7++;
                  } else {
                     local8_5_me51fea55279e74d7 += 0.05;
                  }
               } else {
                  local8_5_me51fea55279e74d7 += arg3_me51fea55279e74d7.nextDouble();
                  if (local5_1_me51fea55279e74d7 == Direction.SOUTH) {
                     local12_7_me51fea55279e74d7++;
                  } else {
                     local12_7_me51fea55279e74d7 += 0.05;
                  }
               }
            }

            arg1_me51fea55279e74d7.addParticle(
               ParticleTypes.DRIPPING_WATER, local8_5_me51fea55279e74d7, local10_6_me51fea55279e74d7, local12_7_me51fea55279e74d7, 0.0, 0.0, 0.0
            );
         }
      }
   }

   protected WetSpongeBlock(BlockBehaviour.Properties arg0_md64e6babfdb6f14b) {
      super(arg0_md64e6babfdb6f14b);
   }

   @Override
   protected void onPlace(
      BlockState arg0_mdcd39a1e0db8d233,
      Level arg1_mdcd39a1e0db8d233,
      BlockPos arg2_mdcd39a1e0db8d233,
      BlockState arg3_mdcd39a1e0db8d233,
      boolean arg4_mdcd39a1e0db8d233
   ) {
      if (arg1_mdcd39a1e0db8d233.dimensionType().ultraWarm()) {
         arg1_mdcd39a1e0db8d233.setBlock(arg2_mdcd39a1e0db8d233, Blocks.SPONGE.defaultBlockState(), 3);
         arg1_mdcd39a1e0db8d233.levelEvent(2009, arg2_mdcd39a1e0db8d233, 0);
         arg1_mdcd39a1e0db8d233.playSound(
            (Player)null,
            arg2_mdcd39a1e0db8d233,
            SoundEvents.WET_SPONGE_DRIES,
            SoundSource.BLOCKS,
            1.0F,
            (1.0F + arg1_mdcd39a1e0db8d233.getRandom().nextFloat() * 0.2F) * 0.7F
         );
      }
   }
}

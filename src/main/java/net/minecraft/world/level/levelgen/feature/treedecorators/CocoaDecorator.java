package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;

public class CocoaDecorator extends TreeDecorator {
   public static final MapCodec<CocoaDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
      .fieldOf("probability")
      .xmap(CocoaDecorator::new, arg0_m45db020fee449ee0 -> arg0_m45db020fee449ee0.probability);
   private final float probability;

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.COCOA;
   }

   @Override
   public void place(TreeDecorator.Context arg0_m7ba5e19c55654e2c) {
      RandomSource local2_1_m7ba5e19c55654e2c = arg0_m7ba5e19c55654e2c.random();
      if (!(local2_1_m7ba5e19c55654e2c.nextFloat() >= this.probability)) {
         List<BlockPos> local3_2_m7ba5e19c55654e2c = arg0_m7ba5e19c55654e2c.logs();
         if (!local3_2_m7ba5e19c55654e2c.isEmpty()) {
            int local4_3_m7ba5e19c55654e2c = local3_2_m7ba5e19c55654e2c.getFirst().getY();
            local3_2_m7ba5e19c55654e2c.stream()
               .filter(arg1_m8287519eef1ed9f4 -> arg1_m8287519eef1ed9f4.getY() - local4_3_m7ba5e19c55654e2c <= 2)
               .forEach(
                  arg2_m9cce0d551b15e610 -> {
                     for (Direction local4_2_m9cce0d551b15e610 : Direction.Plane.HORIZONTAL) {
                        if (local2_1_m7ba5e19c55654e2c.nextFloat() <= 0.25F) {
                           Direction local5_3_m9cce0d551b15e610 = local4_2_m9cce0d551b15e610.getOpposite();
                           BlockPos local6_4_m9cce0d551b15e610 = arg2_m9cce0d551b15e610.offset(
                              local5_3_m9cce0d551b15e610.getStepX(), 0, local5_3_m9cce0d551b15e610.getStepZ()
                           );
                           if (arg0_m7ba5e19c55654e2c.isAir(local6_4_m9cce0d551b15e610)) {
                              arg0_m7ba5e19c55654e2c.setBlock(
                                 local6_4_m9cce0d551b15e610,
                                 Blocks.COCOA
                                    .defaultBlockState()
                                    .setValue(CocoaBlock.AGE, local2_1_m7ba5e19c55654e2c.nextInt(3))
                                    .setValue(CocoaBlock.FACING, local4_2_m9cce0d551b15e610)
                              );
                           }
                        }
                     }
                  }
               );
         }
      }
   }

   public CocoaDecorator(float arg0_m43d4ace7d29dab69) {
      this.probability = arg0_m43d4ace7d29dab69;
   }
}

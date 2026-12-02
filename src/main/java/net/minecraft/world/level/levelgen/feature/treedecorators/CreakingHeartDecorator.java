package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CreakingHeartBlock;

public class CreakingHeartDecorator extends TreeDecorator {
   public static final MapCodec<CreakingHeartDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
      .fieldOf("probability")
      .xmap(CreakingHeartDecorator::new, arg0_mf5f738de4b6d32e7 -> arg0_mf5f738de4b6d32e7.probability);
   private final float probability;

   public CreakingHeartDecorator(float arg0_m07c34939b96d7bd1) {
      this.probability = arg0_m07c34939b96d7bd1;
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.CREAKING_HEART;
   }

   @Override
   public void place(TreeDecorator.Context arg0_m16b3f90bea2e1c2c) {
      RandomSource local2_1_m16b3f90bea2e1c2c = arg0_m16b3f90bea2e1c2c.random();
      List<BlockPos> local3_2_m16b3f90bea2e1c2c = arg0_m16b3f90bea2e1c2c.logs();
      if (!local3_2_m16b3f90bea2e1c2c.isEmpty() && !(local2_1_m16b3f90bea2e1c2c.nextFloat() >= this.probability)) {
         List<BlockPos> local4_3_m16b3f90bea2e1c2c = new ArrayList<>(local3_2_m16b3f90bea2e1c2c);
         Util.shuffle(local4_3_m16b3f90bea2e1c2c, local2_1_m16b3f90bea2e1c2c);
         Optional<BlockPos> local5_4_m16b3f90bea2e1c2c = local4_3_m16b3f90bea2e1c2c.stream()
            .filter(
               arg1_md34020b27506306f -> {
                  for (Direction local5_2_md34020b27506306f : Direction.values()) {
                     if (!arg0_m16b3f90bea2e1c2c.checkBlock(
                        arg1_md34020b27506306f.relative(local5_2_md34020b27506306f), arg0_m042763fd27378a31 -> arg0_m042763fd27378a31.is(BlockTags.LOGS)
                     )) {
                        return false;
                     }
                  }

                  return true;
               }
            )
            .findFirst();
         if (!local5_4_m16b3f90bea2e1c2c.isEmpty()) {
            arg0_m16b3f90bea2e1c2c.setBlock(
               local5_4_m16b3f90bea2e1c2c.get(),
               Blocks.CREAKING_HEART.defaultBlockState().setValue(CreakingHeartBlock.ACTIVE, true).setValue(CreakingHeartBlock.NATURAL, true)
            );
         }
      }
   }
}

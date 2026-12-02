package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BeehiveDecorator extends TreeDecorator {
   public static final MapCodec<BeehiveDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
      .fieldOf("probability")
      .xmap(BeehiveDecorator::new, arg0_mf95e0c07888e0eb9 -> arg0_mf95e0c07888e0eb9.probability);
   private static final Direction WORLDGEN_FACING = Direction.SOUTH;
   private static final Direction[] SPAWN_DIRECTIONS = Direction.Plane.HORIZONTAL
      .stream()
      .filter(arg0_mfd6dc0ddc2c4a71d -> arg0_mfd6dc0ddc2c4a71d != WORLDGEN_FACING.getOpposite())
      .toArray(Direction[]::new);
   private final float probability;

   @Override
   public void place(TreeDecorator.Context arg0_mba3c5b13ee190048) {
      List<BlockPos> local2_1_mba3c5b13ee190048 = arg0_mba3c5b13ee190048.leaves();
      List<BlockPos> local3_2_mba3c5b13ee190048 = arg0_mba3c5b13ee190048.logs();
      if (!local3_2_mba3c5b13ee190048.isEmpty()) {
         RandomSource local4_3_mba3c5b13ee190048 = arg0_mba3c5b13ee190048.random();
         if (!(local4_3_mba3c5b13ee190048.nextFloat() >= this.probability)) {
            int local5_6_mba3c5b13ee190048 = !local2_1_mba3c5b13ee190048.isEmpty()
               ? Math.max(local2_1_mba3c5b13ee190048.getFirst().getY() - 1, local3_2_mba3c5b13ee190048.getFirst().getY() + 1)
               : Math.min(local3_2_mba3c5b13ee190048.getFirst().getY() + 1 + local4_3_mba3c5b13ee190048.nextInt(3), local3_2_mba3c5b13ee190048.getLast().getY());
            List<BlockPos> local6_7_mba3c5b13ee190048 = local3_2_mba3c5b13ee190048.stream()
               .filter(arg1_m95cfa556885805ec -> arg1_m95cfa556885805ec.getY() == local5_6_mba3c5b13ee190048)
               .flatMap(arg0_m254cd932e092305d -> Stream.of(SPAWN_DIRECTIONS).map(arg0_m254cd932e092305d::relative))
               .collect(Collectors.toList());
            if (!local6_7_mba3c5b13ee190048.isEmpty()) {
               Util.shuffle(local6_7_mba3c5b13ee190048, local4_3_mba3c5b13ee190048);
               Optional<BlockPos> local7_8_mba3c5b13ee190048 = local6_7_mba3c5b13ee190048.stream()
                  .filter(
                     arg1_m8e22390a962d61a6 -> arg0_mba3c5b13ee190048.isAir(arg1_m8e22390a962d61a6)
                        && arg0_mba3c5b13ee190048.isAir(arg1_m8e22390a962d61a6.relative(WORLDGEN_FACING))
                  )
                  .findFirst();
               if (!local7_8_mba3c5b13ee190048.isEmpty()) {
                  arg0_mba3c5b13ee190048.setBlock(
                     local7_8_mba3c5b13ee190048.get(), Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, WORLDGEN_FACING)
                  );
                  arg0_mba3c5b13ee190048.level()
                     .getBlockEntity(local7_8_mba3c5b13ee190048.get(), BlockEntityType.BEEHIVE)
                     .ifPresent(arg1_m3888ddbaf88902b2 -> {
                        int local2_1_m3888ddbaf88902b2 = 2 + local4_3_mba3c5b13ee190048.nextInt(2);

                        for (int local3_2_m3888ddbaf88902b2 = 0; local3_2_m3888ddbaf88902b2 < local2_1_m3888ddbaf88902b2; local3_2_m3888ddbaf88902b2++) {
                           arg1_m3888ddbaf88902b2.storeBee(BeehiveBlockEntity.Occupant.create(local4_3_mba3c5b13ee190048.nextInt(599)));
                        }
                     });
               }
            }
         }
      }
   }

   public BeehiveDecorator(float arg0_m8befd3a85b222471) {
      this.probability = arg0_m8befd3a85b222471;
   }

   @Override
   protected TreeDecoratorType<?> type() {
      return TreeDecoratorType.BEEHIVE;
   }
}

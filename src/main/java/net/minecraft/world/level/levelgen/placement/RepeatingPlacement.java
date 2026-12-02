package net.minecraft.world.level.levelgen.placement;

import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public abstract class RepeatingPlacement extends PlacementModifier {
   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_m09dbdaf6dbe7046c, RandomSource arg1_m09dbdaf6dbe7046c, BlockPos arg2_m09dbdaf6dbe7046c) {
      return IntStream.range(0, this.count(arg1_m09dbdaf6dbe7046c, arg2_m09dbdaf6dbe7046c)).mapToObj(arg1_mf2a90826adbbf2ff -> arg2_m09dbdaf6dbe7046c);
   }

   protected abstract int count(RandomSource var1, BlockPos var2);
}

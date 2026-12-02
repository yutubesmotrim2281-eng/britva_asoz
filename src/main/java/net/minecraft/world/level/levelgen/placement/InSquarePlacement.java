package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

public class InSquarePlacement extends PlacementModifier {
   private static final InSquarePlacement INSTANCE = new InSquarePlacement();
   public static final MapCodec<InSquarePlacement> CODEC = MapCodec.unit(() -> INSTANCE);

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.IN_SQUARE;
   }

   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_m5babf57387536d20, RandomSource arg1_m5babf57387536d20, BlockPos arg2_m5babf57387536d20) {
      int local4_1_m5babf57387536d20 = arg1_m5babf57387536d20.nextInt(16) + arg2_m5babf57387536d20.getX();
      int local5_2_m5babf57387536d20 = arg1_m5babf57387536d20.nextInt(16) + arg2_m5babf57387536d20.getZ();
      return Stream.of(new BlockPos(local4_1_m5babf57387536d20, arg2_m5babf57387536d20.getY(), local5_2_m5babf57387536d20));
   }

   public static InSquarePlacement spread() {
      return INSTANCE;
   }
}

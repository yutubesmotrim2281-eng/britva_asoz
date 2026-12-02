package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;

public class RandomOffsetPlacement extends PlacementModifier {
   public static final MapCodec<RandomOffsetPlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8254141f660af0b8 -> arg0_m8254141f660af0b8.group(
            IntProvider.codec(-16, 16).fieldOf("xz_spread").forGetter(arg0_m2b7e52095deaf572 -> arg0_m2b7e52095deaf572.xzSpread),
            IntProvider.codec(-16, 16).fieldOf("y_spread").forGetter(arg0_maf4a15c612ea7970 -> arg0_maf4a15c612ea7970.ySpread)
         )
         .apply(arg0_m8254141f660af0b8, RandomOffsetPlacement::new)
   );
   private final IntProvider xzSpread;
   private final IntProvider ySpread;

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.RANDOM_OFFSET;
   }

   public static RandomOffsetPlacement horizontal(IntProvider arg0_m69c240dc97a8831b) {
      return new RandomOffsetPlacement(arg0_m69c240dc97a8831b, ConstantInt.of(0));
   }

   private RandomOffsetPlacement(IntProvider arg0_m54a96a3ff207a847, IntProvider arg1_m54a96a3ff207a847) {
      this.xzSpread = arg0_m54a96a3ff207a847;
      this.ySpread = arg1_m54a96a3ff207a847;
   }

   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_m2db0da9ecdb78c97, RandomSource arg1_m2db0da9ecdb78c97, BlockPos arg2_m2db0da9ecdb78c97) {
      int local4_1_m2db0da9ecdb78c97 = arg2_m2db0da9ecdb78c97.getX() + this.xzSpread.sample(arg1_m2db0da9ecdb78c97);
      int local5_2_m2db0da9ecdb78c97 = arg2_m2db0da9ecdb78c97.getY() + this.ySpread.sample(arg1_m2db0da9ecdb78c97);
      int local6_3_m2db0da9ecdb78c97 = arg2_m2db0da9ecdb78c97.getZ() + this.xzSpread.sample(arg1_m2db0da9ecdb78c97);
      return Stream.of(new BlockPos(local4_1_m2db0da9ecdb78c97, local5_2_m2db0da9ecdb78c97, local6_3_m2db0da9ecdb78c97));
   }

   public static RandomOffsetPlacement vertical(IntProvider arg0_m19ed58dc23c8747a) {
      return new RandomOffsetPlacement(ConstantInt.of(0), arg0_m19ed58dc23c8747a);
   }

   public static RandomOffsetPlacement of(IntProvider arg0_m6d8551a673ca3b51, IntProvider arg1_m6d8551a673ca3b51) {
      return new RandomOffsetPlacement(arg0_m6d8551a673ca3b51, arg1_m6d8551a673ca3b51);
   }
}

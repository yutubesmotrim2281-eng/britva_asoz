package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

@Deprecated
public class CountOnEveryLayerPlacement extends PlacementModifier {
   public static final MapCodec<CountOnEveryLayerPlacement> CODEC = IntProvider.codec(0, 256)
      .fieldOf("count")
      .xmap(CountOnEveryLayerPlacement::new, arg0_m1158d9661f1b2d6c -> arg0_m1158d9661f1b2d6c.count);
   private final IntProvider count;

   public static CountOnEveryLayerPlacement of(IntProvider arg0_mb5fec8b021f8d94f) {
      return new CountOnEveryLayerPlacement(arg0_mb5fec8b021f8d94f);
   }

   public static CountOnEveryLayerPlacement of(int arg0_m638b85a80d404421) {
      return of(ConstantInt.of(arg0_m638b85a80d404421));
   }

   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_m90bd88ae395eafe7, RandomSource arg1_m90bd88ae395eafe7, BlockPos arg2_m90bd88ae395eafe7) {
      Builder<BlockPos> local4_1_m90bd88ae395eafe7 = Stream.builder();
      int local5_2_m90bd88ae395eafe7 = 0;

      boolean local6_3_m90bd88ae395eafe7;
      do {
         local6_3_m90bd88ae395eafe7 = false;

         for (int local7_4_m90bd88ae395eafe7 = 0; local7_4_m90bd88ae395eafe7 < this.count.sample(arg1_m90bd88ae395eafe7); local7_4_m90bd88ae395eafe7++) {
            int local8_5_m90bd88ae395eafe7 = arg1_m90bd88ae395eafe7.nextInt(16) + arg2_m90bd88ae395eafe7.getX();
            int local9_6_m90bd88ae395eafe7 = arg1_m90bd88ae395eafe7.nextInt(16) + arg2_m90bd88ae395eafe7.getZ();
            int local10_7_m90bd88ae395eafe7 = arg0_m90bd88ae395eafe7.getHeight(
               Heightmap.Types.MOTION_BLOCKING, local8_5_m90bd88ae395eafe7, local9_6_m90bd88ae395eafe7
            );
            int local11_8_m90bd88ae395eafe7 = findOnGroundYPosition(
               arg0_m90bd88ae395eafe7, local8_5_m90bd88ae395eafe7, local10_7_m90bd88ae395eafe7, local9_6_m90bd88ae395eafe7, local5_2_m90bd88ae395eafe7
            );
            if (local11_8_m90bd88ae395eafe7 != Integer.MAX_VALUE) {
               local4_1_m90bd88ae395eafe7.add(new BlockPos(local8_5_m90bd88ae395eafe7, local11_8_m90bd88ae395eafe7, local9_6_m90bd88ae395eafe7));
               local6_3_m90bd88ae395eafe7 = true;
            }
         }

         local5_2_m90bd88ae395eafe7++;
      } while (local6_3_m90bd88ae395eafe7);

      return local4_1_m90bd88ae395eafe7.build();
   }

   private CountOnEveryLayerPlacement(IntProvider arg0_mf2955a756696e005) {
      this.count = arg0_mf2955a756696e005;
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.COUNT_ON_EVERY_LAYER;
   }

   private static boolean isEmpty(BlockState arg0_m71e69277f38b2bef) {
      return arg0_m71e69277f38b2bef.isAir() || arg0_m71e69277f38b2bef.is(Blocks.WATER) || arg0_m71e69277f38b2bef.is(Blocks.LAVA);
   }

   private static int findOnGroundYPosition(
      PlacementContext arg0_m16cba727ff41b124, int arg1_m16cba727ff41b124, int arg2_m16cba727ff41b124, int arg3_m16cba727ff41b124, int arg4_m16cba727ff41b124
   ) {
      BlockPos.MutableBlockPos local5_1_m16cba727ff41b124 = new BlockPos.MutableBlockPos(arg1_m16cba727ff41b124, arg2_m16cba727ff41b124, arg3_m16cba727ff41b124);
      int local6_2_m16cba727ff41b124 = 0;
      BlockState local7_3_m16cba727ff41b124 = arg0_m16cba727ff41b124.getBlockState(local5_1_m16cba727ff41b124);

      for (int local8_4_m16cba727ff41b124 = arg2_m16cba727ff41b124;
         local8_4_m16cba727ff41b124 >= arg0_m16cba727ff41b124.getMinY() + 1;
         local8_4_m16cba727ff41b124--
      ) {
         local5_1_m16cba727ff41b124.setY(local8_4_m16cba727ff41b124 - 1);
         BlockState local9_5_m16cba727ff41b124 = arg0_m16cba727ff41b124.getBlockState(local5_1_m16cba727ff41b124);
         if (!isEmpty(local9_5_m16cba727ff41b124) && isEmpty(local7_3_m16cba727ff41b124) && !local9_5_m16cba727ff41b124.is(Blocks.BEDROCK)) {
            if (local6_2_m16cba727ff41b124 == arg4_m16cba727ff41b124) {
               return local5_1_m16cba727ff41b124.getY() + 1;
            }

            local6_2_m16cba727ff41b124++;
         }

         local7_3_m16cba727ff41b124 = local9_5_m16cba727ff41b124;
      }

      return Integer.MAX_VALUE;
   }
}

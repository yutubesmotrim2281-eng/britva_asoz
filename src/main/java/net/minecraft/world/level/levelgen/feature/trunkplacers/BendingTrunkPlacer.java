package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class BendingTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<BendingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m790856f29e6ca56d -> trunkPlacerParts(arg0_m790856f29e6ca56d)
         .and(
            arg0_m790856f29e6ca56d.group(
               ExtraCodecs.POSITIVE_INT
                  .optionalFieldOf("min_height_for_leaves", 1)
                  .forGetter(arg0_m5eedeb81395899b8 -> arg0_m5eedeb81395899b8.minHeightForLeaves),
               IntProvider.codec(1, 64).fieldOf("bend_length").forGetter(arg0_m7f41e6b6dbfa60d9 -> arg0_m7f41e6b6dbfa60d9.bendLength)
            )
         )
         .apply(arg0_m790856f29e6ca56d, BendingTrunkPlacer::new)
   );
   private final int minHeightForLeaves;
   private final IntProvider bendLength;

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.BENDING_TRUNK_PLACER;
   }

   public BendingTrunkPlacer(
      int arg0_m9821f339e5889fa4, int arg1_m9821f339e5889fa4, int arg2_m9821f339e5889fa4, int arg3_m9821f339e5889fa4, IntProvider arg4_m9821f339e5889fa4
   ) {
      super(arg0_m9821f339e5889fa4, arg1_m9821f339e5889fa4, arg2_m9821f339e5889fa4);
      this.minHeightForLeaves = arg3_m9821f339e5889fa4;
      this.bendLength = arg4_m9821f339e5889fa4;
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_m0fcae95f5ef9cb49,
      BiConsumer<BlockPos, BlockState> arg1_m0fcae95f5ef9cb49,
      RandomSource arg2_m0fcae95f5ef9cb49,
      int arg3_m0fcae95f5ef9cb49,
      BlockPos arg4_m0fcae95f5ef9cb49,
      TreeConfiguration arg5_m0fcae95f5ef9cb49
   ) {
      Direction local7_1_m0fcae95f5ef9cb49 = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_m0fcae95f5ef9cb49);
      int local8_2_m0fcae95f5ef9cb49 = arg3_m0fcae95f5ef9cb49 - 1;
      BlockPos.MutableBlockPos local9_3_m0fcae95f5ef9cb49 = arg4_m0fcae95f5ef9cb49.mutable();
      BlockPos local10_4_m0fcae95f5ef9cb49 = local9_3_m0fcae95f5ef9cb49.below();
      setDirtAt(arg0_m0fcae95f5ef9cb49, arg1_m0fcae95f5ef9cb49, arg2_m0fcae95f5ef9cb49, local10_4_m0fcae95f5ef9cb49, arg5_m0fcae95f5ef9cb49);
      List<FoliagePlacer.FoliageAttachment> local11_5_m0fcae95f5ef9cb49 = Lists.newArrayList();

      for (int local12_6_m0fcae95f5ef9cb49 = 0; local12_6_m0fcae95f5ef9cb49 <= local8_2_m0fcae95f5ef9cb49; local12_6_m0fcae95f5ef9cb49++) {
         if (local12_6_m0fcae95f5ef9cb49 + 1 >= local8_2_m0fcae95f5ef9cb49 + arg2_m0fcae95f5ef9cb49.nextInt(2)) {
            local9_3_m0fcae95f5ef9cb49.move(local7_1_m0fcae95f5ef9cb49);
         }

         if (TreeFeature.validTreePos(arg0_m0fcae95f5ef9cb49, local9_3_m0fcae95f5ef9cb49)) {
            this.placeLog(arg0_m0fcae95f5ef9cb49, arg1_m0fcae95f5ef9cb49, arg2_m0fcae95f5ef9cb49, local9_3_m0fcae95f5ef9cb49, arg5_m0fcae95f5ef9cb49);
         }

         if (local12_6_m0fcae95f5ef9cb49 >= this.minHeightForLeaves) {
            local11_5_m0fcae95f5ef9cb49.add(new FoliagePlacer.FoliageAttachment(local9_3_m0fcae95f5ef9cb49.immutable(), 0, false));
         }

         local9_3_m0fcae95f5ef9cb49.move(Direction.UP);
      }

      int local12_11_m0fcae95f5ef9cb49 = this.bendLength.sample(arg2_m0fcae95f5ef9cb49);

      for (int local13_12_m0fcae95f5ef9cb49 = 0; local13_12_m0fcae95f5ef9cb49 <= local12_11_m0fcae95f5ef9cb49; local13_12_m0fcae95f5ef9cb49++) {
         if (TreeFeature.validTreePos(arg0_m0fcae95f5ef9cb49, local9_3_m0fcae95f5ef9cb49)) {
            this.placeLog(arg0_m0fcae95f5ef9cb49, arg1_m0fcae95f5ef9cb49, arg2_m0fcae95f5ef9cb49, local9_3_m0fcae95f5ef9cb49, arg5_m0fcae95f5ef9cb49);
         }

         local11_5_m0fcae95f5ef9cb49.add(new FoliagePlacer.FoliageAttachment(local9_3_m0fcae95f5ef9cb49.immutable(), 0, false));
         local9_3_m0fcae95f5ef9cb49.move(local7_1_m0fcae95f5ef9cb49);
      }

      return local11_5_m0fcae95f5ef9cb49;
   }
}

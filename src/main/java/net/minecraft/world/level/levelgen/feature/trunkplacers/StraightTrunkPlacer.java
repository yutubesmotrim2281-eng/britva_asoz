package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public class StraightTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m099abc531066d203 -> trunkPlacerParts(arg0_m099abc531066d203).apply(arg0_m099abc531066d203, net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer::new)
   );

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_ma4f760b08c5369bd,
      BiConsumer<BlockPos, BlockState> arg1_ma4f760b08c5369bd,
      RandomSource arg2_ma4f760b08c5369bd,
      int arg3_ma4f760b08c5369bd,
      BlockPos arg4_ma4f760b08c5369bd,
      TreeConfiguration arg5_ma4f760b08c5369bd
   ) {
      setDirtAt(arg0_ma4f760b08c5369bd, arg1_ma4f760b08c5369bd, arg2_ma4f760b08c5369bd, arg4_ma4f760b08c5369bd.below(), arg5_ma4f760b08c5369bd);

      for (int local7_1_ma4f760b08c5369bd = 0; local7_1_ma4f760b08c5369bd < arg3_ma4f760b08c5369bd; local7_1_ma4f760b08c5369bd++) {
         this.placeLog(
            arg0_ma4f760b08c5369bd,
            arg1_ma4f760b08c5369bd,
            arg2_ma4f760b08c5369bd,
            arg4_ma4f760b08c5369bd.above(local7_1_ma4f760b08c5369bd),
            arg5_ma4f760b08c5369bd
         );
      }

      return ImmutableList.of(new FoliagePlacer.FoliageAttachment(arg4_ma4f760b08c5369bd.above(arg3_ma4f760b08c5369bd), 0, false));
   }

   public StraightTrunkPlacer(int arg0_mc22c217c019bce15, int arg1_mc22c217c019bce15, int arg2_mc22c217c019bce15) {
      super(arg0_mc22c217c019bce15, arg1_mc22c217c019bce15, arg2_mc22c217c019bce15);
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.STRAIGHT_TRUNK_PLACER;
   }
}

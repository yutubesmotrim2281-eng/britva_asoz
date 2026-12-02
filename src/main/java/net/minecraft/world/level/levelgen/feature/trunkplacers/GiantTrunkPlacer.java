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

public class GiantTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<GiantTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m183b6ece1f81095c -> trunkPlacerParts(arg0_m183b6ece1f81095c).apply(arg0_m183b6ece1f81095c, GiantTrunkPlacer::new)
   );

   public GiantTrunkPlacer(int arg0_ma8506545564eecde, int arg1_ma8506545564eecde, int arg2_ma8506545564eecde) {
      super(arg0_ma8506545564eecde, arg1_ma8506545564eecde, arg2_ma8506545564eecde);
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_mcad456fb375b3e9b,
      BiConsumer<BlockPos, BlockState> arg1_mcad456fb375b3e9b,
      RandomSource arg2_mcad456fb375b3e9b,
      int arg3_mcad456fb375b3e9b,
      BlockPos arg4_mcad456fb375b3e9b,
      TreeConfiguration arg5_mcad456fb375b3e9b
   ) {
      BlockPos local7_1_mcad456fb375b3e9b = arg4_mcad456fb375b3e9b.below();
      setDirtAt(arg0_mcad456fb375b3e9b, arg1_mcad456fb375b3e9b, arg2_mcad456fb375b3e9b, local7_1_mcad456fb375b3e9b, arg5_mcad456fb375b3e9b);
      setDirtAt(arg0_mcad456fb375b3e9b, arg1_mcad456fb375b3e9b, arg2_mcad456fb375b3e9b, local7_1_mcad456fb375b3e9b.east(), arg5_mcad456fb375b3e9b);
      setDirtAt(arg0_mcad456fb375b3e9b, arg1_mcad456fb375b3e9b, arg2_mcad456fb375b3e9b, local7_1_mcad456fb375b3e9b.south(), arg5_mcad456fb375b3e9b);
      setDirtAt(arg0_mcad456fb375b3e9b, arg1_mcad456fb375b3e9b, arg2_mcad456fb375b3e9b, local7_1_mcad456fb375b3e9b.south().east(), arg5_mcad456fb375b3e9b);
      BlockPos.MutableBlockPos local8_2_mcad456fb375b3e9b = new BlockPos.MutableBlockPos();

      for (int local9_3_mcad456fb375b3e9b = 0; local9_3_mcad456fb375b3e9b < arg3_mcad456fb375b3e9b; local9_3_mcad456fb375b3e9b++) {
         this.placeLogIfFreeWithOffset(
            arg0_mcad456fb375b3e9b,
            arg1_mcad456fb375b3e9b,
            arg2_mcad456fb375b3e9b,
            local8_2_mcad456fb375b3e9b,
            arg5_mcad456fb375b3e9b,
            arg4_mcad456fb375b3e9b,
            0,
            local9_3_mcad456fb375b3e9b,
            0
         );
         if (local9_3_mcad456fb375b3e9b < arg3_mcad456fb375b3e9b - 1) {
            this.placeLogIfFreeWithOffset(
               arg0_mcad456fb375b3e9b,
               arg1_mcad456fb375b3e9b,
               arg2_mcad456fb375b3e9b,
               local8_2_mcad456fb375b3e9b,
               arg5_mcad456fb375b3e9b,
               arg4_mcad456fb375b3e9b,
               1,
               local9_3_mcad456fb375b3e9b,
               0
            );
            this.placeLogIfFreeWithOffset(
               arg0_mcad456fb375b3e9b,
               arg1_mcad456fb375b3e9b,
               arg2_mcad456fb375b3e9b,
               local8_2_mcad456fb375b3e9b,
               arg5_mcad456fb375b3e9b,
               arg4_mcad456fb375b3e9b,
               1,
               local9_3_mcad456fb375b3e9b,
               1
            );
            this.placeLogIfFreeWithOffset(
               arg0_mcad456fb375b3e9b,
               arg1_mcad456fb375b3e9b,
               arg2_mcad456fb375b3e9b,
               local8_2_mcad456fb375b3e9b,
               arg5_mcad456fb375b3e9b,
               arg4_mcad456fb375b3e9b,
               0,
               local9_3_mcad456fb375b3e9b,
               1
            );
         }
      }

      return ImmutableList.of(new FoliagePlacer.FoliageAttachment(arg4_mcad456fb375b3e9b.above(arg3_mcad456fb375b3e9b), 0, true));
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.GIANT_TRUNK_PLACER;
   }

   private void placeLogIfFreeWithOffset(
      LevelSimulatedReader arg0_mb977136d6f076ad1,
      BiConsumer<BlockPos, BlockState> arg1_mb977136d6f076ad1,
      RandomSource arg2_mb977136d6f076ad1,
      BlockPos.MutableBlockPos arg3_mb977136d6f076ad1,
      TreeConfiguration arg4_mb977136d6f076ad1,
      BlockPos arg5_mb977136d6f076ad1,
      int arg6_mb977136d6f076ad1,
      int arg7_mb977136d6f076ad1,
      int arg8_mb977136d6f076ad1
   ) {
      arg3_mb977136d6f076ad1.setWithOffset(arg5_mb977136d6f076ad1, arg6_mb977136d6f076ad1, arg7_mb977136d6f076ad1, arg8_mb977136d6f076ad1);
      this.placeLogIfFree(arg0_mb977136d6f076ad1, arg1_mb977136d6f076ad1, arg2_mb977136d6f076ad1, arg3_mb977136d6f076ad1, arg4_mb977136d6f076ad1);
   }
}

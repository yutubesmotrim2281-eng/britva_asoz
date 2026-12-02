package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;

public class MegaJungleTrunkPlacer extends GiantTrunkPlacer {
   public static final MapCodec<MegaJungleTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m0192570574e15f22 -> trunkPlacerParts(arg0_m0192570574e15f22).apply(arg0_m0192570574e15f22, MegaJungleTrunkPlacer::new)
   );

   public MegaJungleTrunkPlacer(int arg0_mad8e0bdd6691ded4, int arg1_mad8e0bdd6691ded4, int arg2_mad8e0bdd6691ded4) {
      super(arg0_mad8e0bdd6691ded4, arg1_mad8e0bdd6691ded4, arg2_mad8e0bdd6691ded4);
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_mada9dc088e0c8a6a,
      BiConsumer<BlockPos, BlockState> arg1_mada9dc088e0c8a6a,
      RandomSource arg2_mada9dc088e0c8a6a,
      int arg3_mada9dc088e0c8a6a,
      BlockPos arg4_mada9dc088e0c8a6a,
      TreeConfiguration arg5_mada9dc088e0c8a6a
   ) {
      List<FoliagePlacer.FoliageAttachment> local7_1_mada9dc088e0c8a6a = Lists.newArrayList();
      local7_1_mada9dc088e0c8a6a.addAll(
         super.placeTrunk(
            arg0_mada9dc088e0c8a6a, arg1_mada9dc088e0c8a6a, arg2_mada9dc088e0c8a6a, arg3_mada9dc088e0c8a6a, arg4_mada9dc088e0c8a6a, arg5_mada9dc088e0c8a6a
         )
      );

      for (int local8_2_mada9dc088e0c8a6a = arg3_mada9dc088e0c8a6a - 2 - arg2_mada9dc088e0c8a6a.nextInt(4);
         local8_2_mada9dc088e0c8a6a > arg3_mada9dc088e0c8a6a / 2;
         local8_2_mada9dc088e0c8a6a -= 2 + arg2_mada9dc088e0c8a6a.nextInt(4)
      ) {
         float local9_3_mada9dc088e0c8a6a = arg2_mada9dc088e0c8a6a.nextFloat() * (float) (Math.PI * 2);
         int local10_4_mada9dc088e0c8a6a = 0;
         int local11_5_mada9dc088e0c8a6a = 0;

         for (int local12_6_mada9dc088e0c8a6a = 0; local12_6_mada9dc088e0c8a6a < 5; local12_6_mada9dc088e0c8a6a++) {
            local10_4_mada9dc088e0c8a6a = (int)(1.5F + Mth.cos(local9_3_mada9dc088e0c8a6a) * local12_6_mada9dc088e0c8a6a);
            local11_5_mada9dc088e0c8a6a = (int)(1.5F + Mth.sin(local9_3_mada9dc088e0c8a6a) * local12_6_mada9dc088e0c8a6a);
            BlockPos local13_7_mada9dc088e0c8a6a = arg4_mada9dc088e0c8a6a.offset(
               local10_4_mada9dc088e0c8a6a, local8_2_mada9dc088e0c8a6a - 3 + local12_6_mada9dc088e0c8a6a / 2, local11_5_mada9dc088e0c8a6a
            );
            this.placeLog(arg0_mada9dc088e0c8a6a, arg1_mada9dc088e0c8a6a, arg2_mada9dc088e0c8a6a, local13_7_mada9dc088e0c8a6a, arg5_mada9dc088e0c8a6a);
         }

         local7_1_mada9dc088e0c8a6a.add(
            new FoliagePlacer.FoliageAttachment(
               arg4_mada9dc088e0c8a6a.offset(local10_4_mada9dc088e0c8a6a, local8_2_mada9dc088e0c8a6a, local11_5_mada9dc088e0c8a6a), -2, false
            )
         );
      }

      return local7_1_mada9dc088e0c8a6a;
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.MEGA_JUNGLE_TRUNK_PLACER;
   }
}

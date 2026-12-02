package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.OptionalInt;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public class ForkingTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7bb883a36d9219d2 -> trunkPlacerParts(arg0_m7bb883a36d9219d2).apply(arg0_m7bb883a36d9219d2, net.minecraft.world.level.levelgen.feature.trunkplacers.ForkingTrunkPlacer::new)
   );

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_ma767bbe8fbc591ee,
      BiConsumer<BlockPos, BlockState> arg1_ma767bbe8fbc591ee,
      RandomSource arg2_ma767bbe8fbc591ee,
      int arg3_ma767bbe8fbc591ee,
      BlockPos arg4_ma767bbe8fbc591ee,
      TreeConfiguration arg5_ma767bbe8fbc591ee
   ) {
      setDirtAt(arg0_ma767bbe8fbc591ee, arg1_ma767bbe8fbc591ee, arg2_ma767bbe8fbc591ee, arg4_ma767bbe8fbc591ee.below(), arg5_ma767bbe8fbc591ee);
      List<FoliagePlacer.FoliageAttachment> local7_1_ma767bbe8fbc591ee = Lists.newArrayList();
      Direction local8_2_ma767bbe8fbc591ee = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_ma767bbe8fbc591ee);
      int local9_3_ma767bbe8fbc591ee = arg3_ma767bbe8fbc591ee - arg2_ma767bbe8fbc591ee.nextInt(4) - 1;
      int local10_4_ma767bbe8fbc591ee = 3 - arg2_ma767bbe8fbc591ee.nextInt(3);
      BlockPos.MutableBlockPos local11_5_ma767bbe8fbc591ee = new BlockPos.MutableBlockPos();
      int local12_6_ma767bbe8fbc591ee = arg4_ma767bbe8fbc591ee.getX();
      int local13_7_ma767bbe8fbc591ee = arg4_ma767bbe8fbc591ee.getZ();
      OptionalInt local14_8_ma767bbe8fbc591ee = OptionalInt.empty();

      for (int local15_9_ma767bbe8fbc591ee = 0; local15_9_ma767bbe8fbc591ee < arg3_ma767bbe8fbc591ee; local15_9_ma767bbe8fbc591ee++) {
         int local16_10_ma767bbe8fbc591ee = arg4_ma767bbe8fbc591ee.getY() + local15_9_ma767bbe8fbc591ee;
         if (local15_9_ma767bbe8fbc591ee >= local9_3_ma767bbe8fbc591ee && local10_4_ma767bbe8fbc591ee > 0) {
            local12_6_ma767bbe8fbc591ee += local8_2_ma767bbe8fbc591ee.getStepX();
            local13_7_ma767bbe8fbc591ee += local8_2_ma767bbe8fbc591ee.getStepZ();
            local10_4_ma767bbe8fbc591ee--;
         }

         if (this.placeLog(
            arg0_ma767bbe8fbc591ee,
            arg1_ma767bbe8fbc591ee,
            arg2_ma767bbe8fbc591ee,
            local11_5_ma767bbe8fbc591ee.set(local12_6_ma767bbe8fbc591ee, local16_10_ma767bbe8fbc591ee, local13_7_ma767bbe8fbc591ee),
            arg5_ma767bbe8fbc591ee
         )) {
            local14_8_ma767bbe8fbc591ee = OptionalInt.of(local16_10_ma767bbe8fbc591ee + 1);
         }
      }

      if (local14_8_ma767bbe8fbc591ee.isPresent()) {
         local7_1_ma767bbe8fbc591ee.add(
            new FoliagePlacer.FoliageAttachment(
               new BlockPos(local12_6_ma767bbe8fbc591ee, local14_8_ma767bbe8fbc591ee.getAsInt(), local13_7_ma767bbe8fbc591ee), 1, false
            )
         );
      }

      local12_6_ma767bbe8fbc591ee = arg4_ma767bbe8fbc591ee.getX();
      local13_7_ma767bbe8fbc591ee = arg4_ma767bbe8fbc591ee.getZ();
      Direction local15_15_ma767bbe8fbc591ee = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_ma767bbe8fbc591ee);
      if (local15_15_ma767bbe8fbc591ee != local8_2_ma767bbe8fbc591ee) {
         int local16_16_ma767bbe8fbc591ee = local9_3_ma767bbe8fbc591ee - arg2_ma767bbe8fbc591ee.nextInt(2) - 1;
         int local17_17_ma767bbe8fbc591ee = 1 + arg2_ma767bbe8fbc591ee.nextInt(3);
         local14_8_ma767bbe8fbc591ee = OptionalInt.empty();

         for (int local18_18_ma767bbe8fbc591ee = local16_16_ma767bbe8fbc591ee;
            local18_18_ma767bbe8fbc591ee < arg3_ma767bbe8fbc591ee && local17_17_ma767bbe8fbc591ee > 0;
            local17_17_ma767bbe8fbc591ee--
         ) {
            if (local18_18_ma767bbe8fbc591ee >= 1) {
               int local19_19_ma767bbe8fbc591ee = arg4_ma767bbe8fbc591ee.getY() + local18_18_ma767bbe8fbc591ee;
               local12_6_ma767bbe8fbc591ee += local15_15_ma767bbe8fbc591ee.getStepX();
               local13_7_ma767bbe8fbc591ee += local15_15_ma767bbe8fbc591ee.getStepZ();
               if (this.placeLog(
                  arg0_ma767bbe8fbc591ee,
                  arg1_ma767bbe8fbc591ee,
                  arg2_ma767bbe8fbc591ee,
                  local11_5_ma767bbe8fbc591ee.set(local12_6_ma767bbe8fbc591ee, local19_19_ma767bbe8fbc591ee, local13_7_ma767bbe8fbc591ee),
                  arg5_ma767bbe8fbc591ee
               )) {
                  local14_8_ma767bbe8fbc591ee = OptionalInt.of(local19_19_ma767bbe8fbc591ee + 1);
               }
            }

            local18_18_ma767bbe8fbc591ee++;
         }

         if (local14_8_ma767bbe8fbc591ee.isPresent()) {
            local7_1_ma767bbe8fbc591ee.add(
               new FoliagePlacer.FoliageAttachment(
                  new BlockPos(local12_6_ma767bbe8fbc591ee, local14_8_ma767bbe8fbc591ee.getAsInt(), local13_7_ma767bbe8fbc591ee), 0, false
               )
            );
         }
      }

      return local7_1_ma767bbe8fbc591ee;
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.FORKING_TRUNK_PLACER;
   }

   public ForkingTrunkPlacer(int arg0_mad2e477aa7495869, int arg1_mad2e477aa7495869, int arg2_mad2e477aa7495869) {
      super(arg0_mad2e477aa7495869, arg1_mad2e477aa7495869, arg2_mad2e477aa7495869);
   }
}

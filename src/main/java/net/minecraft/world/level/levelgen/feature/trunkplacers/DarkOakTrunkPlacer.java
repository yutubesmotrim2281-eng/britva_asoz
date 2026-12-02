package net.minecraft.world.level.levelgen.feature.trunkplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

public class DarkOakTrunkPlacer extends TrunkPlacer {
   public static final MapCodec<net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8f04b2bfbbd77e77 -> trunkPlacerParts(arg0_m8f04b2bfbbd77e77).apply(arg0_m8f04b2bfbbd77e77, net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer::new)
   );

   public DarkOakTrunkPlacer(int arg0_mb9e839e98806edec, int arg1_mb9e839e98806edec, int arg2_mb9e839e98806edec) {
      super(arg0_mb9e839e98806edec, arg1_mb9e839e98806edec, arg2_mb9e839e98806edec);
   }

   @Override
   protected TrunkPlacerType<?> type() {
      return TrunkPlacerType.DARK_OAK_TRUNK_PLACER;
   }

   @Override
   public List<FoliagePlacer.FoliageAttachment> placeTrunk(
      LevelSimulatedReader arg0_mb579bd8104cf44ec,
      BiConsumer<BlockPos, BlockState> arg1_mb579bd8104cf44ec,
      RandomSource arg2_mb579bd8104cf44ec,
      int arg3_mb579bd8104cf44ec,
      BlockPos arg4_mb579bd8104cf44ec,
      TreeConfiguration arg5_mb579bd8104cf44ec
   ) {
      List<FoliagePlacer.FoliageAttachment> local7_1_mb579bd8104cf44ec = Lists.newArrayList();
      BlockPos local8_2_mb579bd8104cf44ec = arg4_mb579bd8104cf44ec.below();
      setDirtAt(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local8_2_mb579bd8104cf44ec, arg5_mb579bd8104cf44ec);
      setDirtAt(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local8_2_mb579bd8104cf44ec.east(), arg5_mb579bd8104cf44ec);
      setDirtAt(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local8_2_mb579bd8104cf44ec.south(), arg5_mb579bd8104cf44ec);
      setDirtAt(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local8_2_mb579bd8104cf44ec.south().east(), arg5_mb579bd8104cf44ec);
      Direction local9_3_mb579bd8104cf44ec = Direction.Plane.HORIZONTAL.getRandomDirection(arg2_mb579bd8104cf44ec);
      int local10_4_mb579bd8104cf44ec = arg3_mb579bd8104cf44ec - arg2_mb579bd8104cf44ec.nextInt(4);
      int local11_5_mb579bd8104cf44ec = 2 - arg2_mb579bd8104cf44ec.nextInt(3);
      int local12_6_mb579bd8104cf44ec = arg4_mb579bd8104cf44ec.getX();
      int local13_7_mb579bd8104cf44ec = arg4_mb579bd8104cf44ec.getY();
      int local14_8_mb579bd8104cf44ec = arg4_mb579bd8104cf44ec.getZ();
      int local15_9_mb579bd8104cf44ec = local12_6_mb579bd8104cf44ec;
      int local16_10_mb579bd8104cf44ec = local14_8_mb579bd8104cf44ec;
      int local17_11_mb579bd8104cf44ec = local13_7_mb579bd8104cf44ec + arg3_mb579bd8104cf44ec - 1;

      for (int local18_12_mb579bd8104cf44ec = 0; local18_12_mb579bd8104cf44ec < arg3_mb579bd8104cf44ec; local18_12_mb579bd8104cf44ec++) {
         if (local18_12_mb579bd8104cf44ec >= local10_4_mb579bd8104cf44ec && local11_5_mb579bd8104cf44ec > 0) {
            local15_9_mb579bd8104cf44ec += local9_3_mb579bd8104cf44ec.getStepX();
            local16_10_mb579bd8104cf44ec += local9_3_mb579bd8104cf44ec.getStepZ();
            local11_5_mb579bd8104cf44ec--;
         }

         int local19_14_mb579bd8104cf44ec = local13_7_mb579bd8104cf44ec + local18_12_mb579bd8104cf44ec;
         BlockPos local20_15_mb579bd8104cf44ec = new BlockPos(local15_9_mb579bd8104cf44ec, local19_14_mb579bd8104cf44ec, local16_10_mb579bd8104cf44ec);
         if (TreeFeature.isAirOrLeaves(arg0_mb579bd8104cf44ec, local20_15_mb579bd8104cf44ec)) {
            this.placeLog(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local20_15_mb579bd8104cf44ec, arg5_mb579bd8104cf44ec);
            this.placeLog(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local20_15_mb579bd8104cf44ec.east(), arg5_mb579bd8104cf44ec);
            this.placeLog(arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local20_15_mb579bd8104cf44ec.south(), arg5_mb579bd8104cf44ec);
            this.placeLog(
               arg0_mb579bd8104cf44ec, arg1_mb579bd8104cf44ec, arg2_mb579bd8104cf44ec, local20_15_mb579bd8104cf44ec.east().south(), arg5_mb579bd8104cf44ec
            );
         }
      }

      local7_1_mb579bd8104cf44ec.add(
         new FoliagePlacer.FoliageAttachment(new BlockPos(local15_9_mb579bd8104cf44ec, local17_11_mb579bd8104cf44ec, local16_10_mb579bd8104cf44ec), 0, true)
      );

      for (int local18_18_mb579bd8104cf44ec = -1; local18_18_mb579bd8104cf44ec <= 2; local18_18_mb579bd8104cf44ec++) {
         for (int local19_19_mb579bd8104cf44ec = -1; local19_19_mb579bd8104cf44ec <= 2; local19_19_mb579bd8104cf44ec++) {
            if ((local18_18_mb579bd8104cf44ec < 0 || local18_18_mb579bd8104cf44ec > 1 || local19_19_mb579bd8104cf44ec < 0 || local19_19_mb579bd8104cf44ec > 1)
               && arg2_mb579bd8104cf44ec.nextInt(3) <= 0) {
               int local20_21_mb579bd8104cf44ec = arg2_mb579bd8104cf44ec.nextInt(3) + 2;

               for (int local21_22_mb579bd8104cf44ec = 0; local21_22_mb579bd8104cf44ec < local20_21_mb579bd8104cf44ec; local21_22_mb579bd8104cf44ec++) {
                  this.placeLog(
                     arg0_mb579bd8104cf44ec,
                     arg1_mb579bd8104cf44ec,
                     arg2_mb579bd8104cf44ec,
                     new BlockPos(
                        local12_6_mb579bd8104cf44ec + local18_18_mb579bd8104cf44ec,
                        local17_11_mb579bd8104cf44ec - local21_22_mb579bd8104cf44ec - 1,
                        local14_8_mb579bd8104cf44ec + local19_19_mb579bd8104cf44ec
                     ),
                     arg5_mb579bd8104cf44ec
                  );
               }

               local7_1_mb579bd8104cf44ec.add(
                  new FoliagePlacer.FoliageAttachment(
                     new BlockPos(
                        local12_6_mb579bd8104cf44ec + local18_18_mb579bd8104cf44ec,
                        local17_11_mb579bd8104cf44ec,
                        local14_8_mb579bd8104cf44ec + local19_19_mb579bd8104cf44ec
                     ),
                     0,
                     false
                  )
               );
            }
         }
      }

      return local7_1_mb579bd8104cf44ec;
   }
}

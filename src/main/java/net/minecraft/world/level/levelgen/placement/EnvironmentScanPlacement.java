package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

public class EnvironmentScanPlacement extends PlacementModifier {
   private final Direction directionOfSearch;
   private final BlockPredicate targetCondition;
   private final BlockPredicate allowedSearchCondition;
   private final int maxSteps;
   public static final MapCodec<EnvironmentScanPlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m214e5758d6ece434 -> arg0_m214e5758d6ece434.group(
            Direction.VERTICAL_CODEC.fieldOf("direction_of_search").forGetter(arg0_m7d337cfc5311f90b -> arg0_m7d337cfc5311f90b.directionOfSearch),
            BlockPredicate.CODEC.fieldOf("target_condition").forGetter(arg0_m762753006a24cc7a -> arg0_m762753006a24cc7a.targetCondition),
            BlockPredicate.CODEC
               .optionalFieldOf("allowed_search_condition", BlockPredicate.alwaysTrue())
               .forGetter(arg0_m3a9bf5e5cff89819 -> arg0_m3a9bf5e5cff89819.allowedSearchCondition),
            Codec.intRange(1, 32).fieldOf("max_steps").forGetter(arg0_m0359c3e9174dc676 -> arg0_m0359c3e9174dc676.maxSteps)
         )
         .apply(arg0_m214e5758d6ece434, EnvironmentScanPlacement::new)
   );

   public static EnvironmentScanPlacement scanningFor(Direction arg0_m874d13b0e4cd83bd, BlockPredicate arg1_m874d13b0e4cd83bd, int arg2_m874d13b0e4cd83bd) {
      return scanningFor(arg0_m874d13b0e4cd83bd, arg1_m874d13b0e4cd83bd, BlockPredicate.alwaysTrue(), arg2_m874d13b0e4cd83bd);
   }

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.ENVIRONMENT_SCAN;
   }

   private EnvironmentScanPlacement(
      Direction arg0_mdb436b83647bde00, BlockPredicate arg1_mdb436b83647bde00, BlockPredicate arg2_mdb436b83647bde00, int arg3_mdb436b83647bde00
   ) {
      this.directionOfSearch = arg0_mdb436b83647bde00;
      this.targetCondition = arg1_mdb436b83647bde00;
      this.allowedSearchCondition = arg2_mdb436b83647bde00;
      this.maxSteps = arg3_mdb436b83647bde00;
   }

   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_m2bcc97667c7b3545, RandomSource arg1_m2bcc97667c7b3545, BlockPos arg2_m2bcc97667c7b3545) {
      BlockPos.MutableBlockPos local4_1_m2bcc97667c7b3545 = arg2_m2bcc97667c7b3545.mutable();
      WorldGenLevel local5_2_m2bcc97667c7b3545 = arg0_m2bcc97667c7b3545.getLevel();
      if (!this.allowedSearchCondition.test(local5_2_m2bcc97667c7b3545, local4_1_m2bcc97667c7b3545)) {
         return Stream.of();
      }

      for (int local6_4_m2bcc97667c7b3545 = 0; local6_4_m2bcc97667c7b3545 < this.maxSteps; local6_4_m2bcc97667c7b3545++) {
         if (this.targetCondition.test(local5_2_m2bcc97667c7b3545, local4_1_m2bcc97667c7b3545)) {
            return Stream.of(local4_1_m2bcc97667c7b3545);
         }

         local4_1_m2bcc97667c7b3545.move(this.directionOfSearch);
         if (local5_2_m2bcc97667c7b3545.isOutsideBuildHeight(local4_1_m2bcc97667c7b3545.getY())) {
            return Stream.of();
         }

         if (!this.allowedSearchCondition.test(local5_2_m2bcc97667c7b3545, local4_1_m2bcc97667c7b3545)) {
            break;
         }
      }

      return this.targetCondition.test(local5_2_m2bcc97667c7b3545, local4_1_m2bcc97667c7b3545) ? Stream.of(local4_1_m2bcc97667c7b3545) : Stream.of();
   }

   public static EnvironmentScanPlacement scanningFor(
      Direction arg0_mb6d56db1024b5693, BlockPredicate arg1_mb6d56db1024b5693, BlockPredicate arg2_mb6d56db1024b5693, int arg3_mb6d56db1024b5693
   ) {
      return new EnvironmentScanPlacement(arg0_mb6d56db1024b5693, arg1_mb6d56db1024b5693, arg2_mb6d56db1024b5693, arg3_mb6d56db1024b5693);
   }
}

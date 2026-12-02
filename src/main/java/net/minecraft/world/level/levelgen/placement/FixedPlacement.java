package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;

public class FixedPlacement extends PlacementModifier {
   public static final MapCodec<FixedPlacement> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7ddeeee28f22c2ff -> arg0_m7ddeeee28f22c2ff.group(
            BlockPos.CODEC.listOf().fieldOf("positions").forGetter(arg0_md0bf4a90d5c87db5 -> arg0_md0bf4a90d5c87db5.positions)
         )
         .apply(arg0_m7ddeeee28f22c2ff, FixedPlacement::new)
   );
   private final List<BlockPos> positions;

   @Override
   public PlacementModifierType<?> type() {
      return PlacementModifierType.FIXED_PLACEMENT;
   }

   public static FixedPlacement of(BlockPos... arg0_md9a696f5cdb1a6d4) {
      return new FixedPlacement(List.of(arg0_md9a696f5cdb1a6d4));
   }

   private FixedPlacement(List<BlockPos> arg0_mf3769f871920e397) {
      this.positions = arg0_mf3769f871920e397;
   }

   private static boolean isSameChunk(int arg0_m566b90f8d75c172e, int arg1_m566b90f8d75c172e, BlockPos arg2_m566b90f8d75c172e) {
      return arg0_m566b90f8d75c172e == SectionPos.blockToSectionCoord(arg2_m566b90f8d75c172e.getX())
         && arg1_m566b90f8d75c172e == SectionPos.blockToSectionCoord(arg2_m566b90f8d75c172e.getZ());
   }

   @Override
   public Stream<BlockPos> getPositions(PlacementContext arg0_mde1322ce415c3c9f, RandomSource arg1_mde1322ce415c3c9f, BlockPos arg2_mde1322ce415c3c9f) {
      int local4_1_mde1322ce415c3c9f = SectionPos.blockToSectionCoord(arg2_mde1322ce415c3c9f.getX());
      int local5_2_mde1322ce415c3c9f = SectionPos.blockToSectionCoord(arg2_mde1322ce415c3c9f.getZ());
      boolean local6_3_mde1322ce415c3c9f = false;

      for (BlockPos local8_5_mde1322ce415c3c9f : this.positions) {
         if (isSameChunk(local4_1_mde1322ce415c3c9f, local5_2_mde1322ce415c3c9f, local8_5_mde1322ce415c3c9f)) {
            local6_3_mde1322ce415c3c9f = true;
            break;
         }
      }

      return !local6_3_mde1322ce415c3c9f
         ? Stream.empty()
         : this.positions
            .stream()
            .filter(arg2_me876bd96f4eef781 -> isSameChunk(local4_1_mde1322ce415c3c9f, local5_2_mde1322ce415c3c9f, arg2_me876bd96f4eef781));
   }
}

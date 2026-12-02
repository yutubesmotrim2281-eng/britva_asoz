package baritone.process.elytra;

import baritone.api.utils.BetterBlockPos;
import dev.babbaj.pathfinder.PathSegment;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class UnpackedSegment {
   private final Stream<BetterBlockPos> path;
   private final boolean finished;

   public UnpackedSegment(Stream<BetterBlockPos> arg0_md0341f56565eb802, boolean arg1_md0341f56565eb802) {
      this.path = arg0_md0341f56565eb802;
      this.finished = arg1_md0341f56565eb802;
   }

   public static UnpackedSegment from(PathSegment arg0_m44709cb2a3616187) {
      return new UnpackedSegment(Arrays.stream(arg0_m44709cb2a3616187.packed).mapToObj(BetterBlockPos::deserializeFromLong), arg0_m44709cb2a3616187.finished);
   }

   public boolean isFinished() {
      return this.finished;
   }

   public UnpackedSegment prepend(Stream<BetterBlockPos> arg0_m35060a70c87c38ad) {
      return new UnpackedSegment(Stream.concat(arg0_m35060a70c87c38ad, this.path), this.finished);
   }

   public UnpackedSegment append(Stream<BetterBlockPos> arg0_m68f3a9dcb8d5da7b, boolean arg1_m68f3a9dcb8d5da7b) {
      return new UnpackedSegment(Stream.concat(this.path, arg0_m68f3a9dcb8d5da7b), arg1_m68f3a9dcb8d5da7b);
   }

   public List<BetterBlockPos> collect() {
      List<BetterBlockPos> local1_1_md91b958ef0415af0 = this.path.collect(Collectors.toList());
      Map<BetterBlockPos, Integer> local2_2_md91b958ef0415af0 = new HashMap<>();

      for (int local3_3_md91b958ef0415af0 = 0; local3_3_md91b958ef0415af0 < local1_1_md91b958ef0415af0.size(); local3_3_md91b958ef0415af0++) {
         BetterBlockPos local4_4_md91b958ef0415af0 = local1_1_md91b958ef0415af0.get(local3_3_md91b958ef0415af0);
         if (local2_2_md91b958ef0415af0.containsKey(local4_4_md91b958ef0415af0)) {
            for (int local5_5_md91b958ef0415af0 = local2_2_md91b958ef0415af0.get(local4_4_md91b958ef0415af0);
               local3_3_md91b958ef0415af0 > local5_5_md91b958ef0415af0;
               local3_3_md91b958ef0415af0--
            ) {
               local1_1_md91b958ef0415af0.remove(local3_3_md91b958ef0415af0);
            }
         } else {
            local2_2_md91b958ef0415af0.put(local4_4_md91b958ef0415af0, local3_3_md91b958ef0415af0);
         }
      }

      return local1_1_md91b958ef0415af0;
   }
}

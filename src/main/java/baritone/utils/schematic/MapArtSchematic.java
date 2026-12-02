package baritone.utils.schematic;

import baritone.api.schematic.IStaticSchematic;
import baritone.api.schematic.MaskSchematic;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;

public class MapArtSchematic extends MaskSchematic {
   private final int[][] heightMap;

   public MapArtSchematic(IStaticSchematic arg0_m91ed9102b2aee9cb) {
      super(arg0_m91ed9102b2aee9cb);
      this.heightMap = generateHeightMap(arg0_m91ed9102b2aee9cb);
   }

   @Override
   protected boolean partOfMask(int arg0_m297eb69e8599f4eb, int arg1_m297eb69e8599f4eb, int arg2_m297eb69e8599f4eb, BlockState arg3_m297eb69e8599f4eb) {
      return arg1_m297eb69e8599f4eb >= this.heightMap[arg0_m297eb69e8599f4eb][arg2_m297eb69e8599f4eb];
   }

   private static int[][] generateHeightMap(IStaticSchematic arg0_m47604d1e058ac51b) {
      int[][] local1_1_m47604d1e058ac51b = new int[arg0_m47604d1e058ac51b.widthX()][arg0_m47604d1e058ac51b.lengthZ()];
      int local2_2_m47604d1e058ac51b = 0;

      for (int local3_3_m47604d1e058ac51b = 0; local3_3_m47604d1e058ac51b < arg0_m47604d1e058ac51b.widthX(); local3_3_m47604d1e058ac51b++) {
         for (int local4_4_m47604d1e058ac51b = 0; local4_4_m47604d1e058ac51b < arg0_m47604d1e058ac51b.lengthZ(); local4_4_m47604d1e058ac51b++) {
            BlockState[] local5_5_m47604d1e058ac51b = arg0_m47604d1e058ac51b.getColumn(local3_3_m47604d1e058ac51b, local4_4_m47604d1e058ac51b);
            OptionalInt local6_6_m47604d1e058ac51b = lastIndexMatching(
               local5_5_m47604d1e058ac51b, arg0_m5bdd6fcd874abd7f -> !(arg0_m5bdd6fcd874abd7f.getBlock() instanceof AirBlock)
            );
            if (local6_6_m47604d1e058ac51b.isPresent()) {
               local1_1_m47604d1e058ac51b[local3_3_m47604d1e058ac51b][local4_4_m47604d1e058ac51b] = local6_6_m47604d1e058ac51b.getAsInt();
            } else {
               local2_2_m47604d1e058ac51b++;
               local1_1_m47604d1e058ac51b[local3_3_m47604d1e058ac51b][local4_4_m47604d1e058ac51b] = Integer.MAX_VALUE;
            }
         }
      }

      if (local2_2_m47604d1e058ac51b != 0) {
         System.out.println(local2_2_m47604d1e058ac51b + " columns had no block despite being in a map art, letting them be whatever");
      }

      return local1_1_m47604d1e058ac51b;
   }

   private static <T> OptionalInt lastIndexMatching(T[] arg0_m3878c00e9d8920c4, Predicate<? super T> arg1_m3878c00e9d8920c4) {
      for (int local2_1_m3878c00e9d8920c4 = arg0_m3878c00e9d8920c4.length - 1; local2_1_m3878c00e9d8920c4 >= 0; local2_1_m3878c00e9d8920c4--) {
         if (arg1_m3878c00e9d8920c4.test(arg0_m3878c00e9d8920c4[local2_1_m3878c00e9d8920c4])) {
            return OptionalInt.of(local2_1_m3878c00e9d8920c4);
         }
      }

      return OptionalInt.empty();
   }
}

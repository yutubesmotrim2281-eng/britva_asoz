package net.minecraft.world.level.block.state.properties;

import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.util.SegmentedAnglePrecision;

public class RotationSegment {
   private static final SegmentedAnglePrecision SEGMENTED_ANGLE16 = new SegmentedAnglePrecision(4);
   private static final int MAX_SEGMENT_INDEX = SEGMENTED_ANGLE16.getMask();
   private static final int NORTH_0 = 0;
   private static final int EAST_90 = 4;
   private static final int SOUTH_180 = 8;
   private static final int WEST_270 = 12;

   public static int convertToSegment(float arg0_m7e8cf970f8c5c9b6) {
      return SEGMENTED_ANGLE16.fromDegrees(arg0_m7e8cf970f8c5c9b6);
   }

   public static float convertToDegrees(int arg0_m2ff5118d36a00c03) {
      return SEGMENTED_ANGLE16.toDegrees(arg0_m2ff5118d36a00c03);
   }

   public static Optional<Direction> convertToDirection(int arg0_m0f4cc601a75156d6) {
      Direction local1_7_m0f4cc601a75156d6 = switch (arg0_m0f4cc601a75156d6) {
         case 0 -> Direction.NORTH;
         case 4 -> Direction.EAST;
         case 8 -> Direction.SOUTH;
         case 12 -> Direction.WEST;
         default -> null;
      };
      return Optional.ofNullable(local1_7_m0f4cc601a75156d6);
   }

   public static int convertToSegment(Direction arg0_ma14560c0c12ec630) {
      return SEGMENTED_ANGLE16.fromDirection(arg0_ma14560c0c12ec630);
   }

   public static int getMaxSegmentIndex() {
      return MAX_SEGMENT_INDEX;
   }
}

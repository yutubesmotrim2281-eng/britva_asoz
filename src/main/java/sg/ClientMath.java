package sg;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import net.minecraft.util.Mth;

public final class ClientMath {
   private static final double DECIMAL_BASE = 10.0;
   private static final String INVALID_RANGE_MESSAGE = "max не может быть меньше min.";
   private static final String INVALID_INCREMENT_MESSAGE = "Increment must be greater than zero";
   private static final long MILLIS_PER_HOUR = 3600000L;
   private static final long MINUTE_REMAINDER_HOUR = 3600000L;
   private static final long MILLIS_PER_MINUTE = 60000L;
   private static final long SECOND_REMAINDER_WINDOW = 360000L;
   private static final long SECOND_REMAINDER_MINUTE = 60000L;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final String DURATION_FORMAT = "%02d:%02d:%02d";
   private static final float SMALL_ANGLE_THRESHOLD = 0.001F;
   private static final double ROUND_HALF_DIVISOR = 2.0;
   private static final double ROUND_TRUNCATION_SCALE = 1000.0;
   private static final double ROUND_TRUNCATION_DIVISOR = 1000.0;
   private static final double EASE_EXPONENTIAL_BASE = 2.0;
   private static final float EASE_EXPONENTIAL_RATE = -10.0F;
   private static final String UTILITY_CONSTRUCTOR_MESSAGE = "This is a utility class and cannot be instantiated";

   public static double roundToIncrement(double value, int decimals, double increment) {
      double halfIncrement = increment / ROUND_HALF_DIVISOR;
      double lowerIncrement = Math.floor(value / increment) * increment;
      return value >= lowerIncrement + halfIncrement
         ? new BigDecimal(Math.ceil(value / increment) * increment)
            .setScale(decimals, RoundingMode.HALF_UP)
            .doubleValue()
         : new BigDecimal(lowerIncrement).setScale(decimals, RoundingMode.HALF_UP).doubleValue();
   }

   public static float subtract(float left, float right) {
      return left - right;
   }

   public static String formatDuration(long millis) {
      long hours = millis / MILLIS_PER_HOUR;
      long minutes = millis % MINUTE_REMAINDER_HOUR / MILLIS_PER_MINUTE;
      long seconds = millis % SECOND_REMAINDER_WINDOW % SECOND_REMAINDER_MINUTE / MILLIS_PER_SECOND;
      return String.format(DURATION_FORMAT, hours, minutes, seconds);
   }

   public static float randomFloat(float min, float max) {
      checkRange(min, max);
      return min + ThreadLocalRandom.current().nextFloat() * (max - min);
   }

   public static double roundDecimals(double value, int decimals) {
      double scale = Math.pow(DECIMAL_BASE, decimals);
      return Math.round(value * scale) / scale;
   }

   public static Number roundIncrementToTwoDecimals(double value, double increment) {
      if (increment <= 0.0) {
         throw new IllegalArgumentException(INVALID_INCREMENT_MESSAGE);
      }

      double rounded = Math.round(value / increment) * increment;
      BigDecimal decimal = BigDecimal.valueOf(rounded);
      decimal = decimal.setScale(2, RoundingMode.HALF_UP);
      return decimal.doubleValue();
   }

   public static double randomBetween(double from, double to) {
      if (from == to) {
         return from;
      }

      if (from > to) {
         double swap = from;
         from = to;
         to = swap;
      }

      return ThreadLocalRandom.current().nextDouble() * (to - from) + from;
   }

   public static double distance(
      double x0,
      double y0,
      double z0,
      double x1,
      double y1,
      double z1
   ) {
      double dx = x1 - x0;
      double dy = y1 - y0;
      double dz = z1 - z0;
      return Math.sqrt(
         dx * dx
            + dy * dy
            + dz * dz
      );
   }

   public static float lerp(float from, float to, float progress) {
      return from + (to - from) * progress;
   }

   public static double randomDouble(double min, double max) {
      checkRange(min, max);
      return min + ThreadLocalRandom.current().nextDouble() * (max - min);
   }

   public static double interpolateByProgress(double progress, double from, double to) {
      return from + progress * (to - from);
   }

   @Generated
   private ClientMath() {
      throw new UnsupportedOperationException(UTILITY_CONSTRUCTOR_MESSAGE);
   }

   public static float inverseLerp(float value, float from, float to) {
      return (value - from) / (to - from);
   }

   public static float clampUnit(float value) {
      return (float)clamp(0.0, 1.0, value);
   }

   public static float easeOutExpo(float progress) {
      return progress == 1.0F ? 1.0F : (float)(1.0 - Math.pow(EASE_EXPONENTIAL_BASE, EASE_EXPONENTIAL_RATE * progress));
   }

   public static float sphericalAngleInterpolation(float fromDegrees, float toDegrees, float progress) {
      progress = Math.max(0.0F, Math.min(1.0F, progress));
      float fromRadians = (float)Math.toRadians(fromDegrees);
      float toRadians = (float)Math.toRadians(toDegrees);
      float dot = (float)Math.cos(fromRadians) * (float)Math.cos(toRadians)
         + (float)Math.sin(fromRadians) * (float)Math.sin(toRadians);
      float angle = (float)Math.acos(dot);
      if (Math.abs(angle) < SMALL_ANGLE_THRESHOLD) {
         return fromDegrees;
      }

      float fromWeight = (float)(Math.sin((1.0F - progress) * angle) / Math.sin(angle));
      float toWeight = (float)(Math.sin(progress * angle) / Math.sin(angle));
      float interpolated = fromDegrees * fromWeight + toDegrees * toWeight;
      return (float)Mth.clamp(Mth.wrapDegrees(Math.toDegrees(interpolated)), fromDegrees, toDegrees);
   }

   public static double clamp(double min, double max, double value) {
      return Math.max(min, Math.min(max, value));
   }

   private static void checkRange(double min, double max) {
      if (max < min) {
         throw new IllegalArgumentException(INVALID_RANGE_MESSAGE);
      }
   }

   public static double roundAndTruncate(double value, double increment) {
      double rounded = Math.round(value / increment) * increment;
      rounded *= ROUND_TRUNCATION_SCALE;
      rounded = (int)rounded;
      return rounded / ROUND_TRUNCATION_DIVISOR;
   }

   public static double approach(double target, double current, double factor) {
      return current + (target - current) * factor;
   }
}

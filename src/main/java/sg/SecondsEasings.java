package sg;

import lombok.Generated;

public final class SecondsEasings {
   public static final double BACK_OVERSHOOT = 1.70158;
   public static final double BACK_IN_OUT_OVERSHOOT = 2.5949095;
   public static final double BACK_CUBIC_COEFFICIENT = 2.70158;
   public static final double ELASTIC_PHASE_SCALE = Math.PI * 2.0 / 3.0;
   public static final double ELASTIC_IN_OUT_PHASE_SCALE = Math.PI * 4.0 / 9.0;
   public static final sg.SecondsEasingFunction LINEAR = progress -> progress;
   public static final sg.SecondsEasingFunction QUAD_IN = easeIn(2);
   public static final sg.SecondsEasingFunction QUAD_OUT = easeOutWithIntegerPower(2);
   public static final sg.SecondsEasingFunction QUAD_IN_OUT = easeInOut(sg.SecondsEasings.QUAD_EXPONENT);
   public static final sg.SecondsEasingFunction CUBIC_IN = easeIn(3);
   public static final sg.SecondsEasingFunction CUBIC_OUT = easeOutWithIntegerPower(3);
   public static final sg.SecondsEasingFunction CUBIC_IN_OUT = easeInOut(sg.SecondsEasings.CUBIC_EXPONENT);
   public static final sg.SecondsEasingFunction QUART_IN = easeIn(4);
   public static final sg.SecondsEasingFunction QUART_OUT = easeOutWithIntegerPower(4);
   public static final sg.SecondsEasingFunction QUART_IN_OUT = easeInOut(sg.SecondsEasings.QUART_EXPONENT);
   public static final sg.SecondsEasingFunction QUINT_IN = easeIn(5);
   public static final sg.SecondsEasingFunction QUINT_OUT = easeOutWithIntegerPower(5);
   public static final sg.SecondsEasingFunction QUINT_IN_OUT = easeInOut(sg.SecondsEasings.QUINT_EXPONENT);
   public static final sg.SecondsEasingFunction SINE_IN = progress -> 1.0
      - Math.cos(progress * sg.SecondsEasings.SINE_IN_PHASE_SCALE / sg.SecondsEasings.SINE_IN_DIVISOR);
   public static final sg.SecondsEasingFunction SINE_OUT = progress -> Math.sin(
      progress * sg.SecondsEasings.SINE_OUT_PHASE_SCALE / sg.SecondsEasings.SINE_OUT_DIVISOR
   );
   public static final sg.SecondsEasingFunction SINE_IN_OUT = progress -> -(
         Math.cos(sg.SecondsEasings.SINE_IN_OUT_PHASE_SCALE * progress) - 1.0
      )
      / sg.SecondsEasings.SINE_IN_OUT_DIVISOR;
   public static final sg.SecondsEasingFunction CIRC_IN = progress -> 1.0 - Math.sqrt(1.0 - Math.pow(progress, sg.SecondsEasings.CIRC_IN_POWER));
   public static final sg.SecondsEasingFunction CIRC_OUT = progress -> Math.sqrt(1.0 - Math.pow(progress - 1.0, sg.SecondsEasings.CIRC_OUT_POWER));
   public static final sg.SecondsEasingFunction CIRC_IN_OUT = progress -> progress < sg.SecondsEasings.CIRC_IN_OUT_MIDPOINT
      ? (1.0 - Math.sqrt(1.0 - Math.pow(sg.SecondsEasings.CIRC_IN_OUT_IN_PROGRESS_SCALE * progress, sg.SecondsEasings.CIRC_IN_OUT_IN_POWER)))
         / sg.SecondsEasings.CIRC_IN_OUT_IN_DIVISOR
      : (
            Math.sqrt(1.0 - Math.pow(sg.SecondsEasings.CIRC_IN_OUT_OUT_PROGRESS_SCALE * progress + sg.SecondsEasings.CIRC_IN_OUT_OUT_PROGRESS_OFFSET, sg.SecondsEasings.CIRC_IN_OUT_OUT_POWER))
               + 1.0
         )
         / sg.SecondsEasings.CIRC_IN_OUT_OUT_DIVISOR;
   public static final sg.SecondsEasingFunction ELASTIC_IN = progress -> progress != 0.0 && progress != 1.0
      ? Math.pow(sg.SecondsEasings.ELASTIC_IN_POWER_BASE, sg.SecondsEasings.ELASTIC_IN_EXPONENT_SCALE * progress - sg.SecondsEasings.ELASTIC_IN_EXPONENT_OFFSET)
         * Math.sin((progress * sg.SecondsEasings.ELASTIC_IN_PHASE_SCALE - sg.SecondsEasings.ELASTIC_IN_PHASE_OFFSET) * sg.SecondsEasings.ELASTIC_IN_PHASE_MULTIPLIER)
      : progress;
   public static final sg.SecondsEasingFunction ELASTIC_OUT = progress -> progress != 0.0 && progress != 1.0
      ? Math.pow(sg.SecondsEasings.ELASTIC_OUT_POWER_BASE, sg.SecondsEasings.ELASTIC_OUT_EXPONENT_SCALE * progress)
            * Math.sin((progress * sg.SecondsEasings.ELASTIC_OUT_PHASE_SCALE - sg.SecondsEasings.ELASTIC_OUT_PHASE_OFFSET) * sg.SecondsEasings.ELASTIC_OUT_PHASE_MULTIPLIER)
         + 1.0
      : progress;
   public static final sg.SecondsEasingFunction ELASTIC_IN_OUT = progress -> {
      if (progress != 0.0 && progress != 1.0) {
         return progress < sg.SecondsEasings.ELASTIC_IN_OUT_MIDPOINT
            ? -(
                  Math.pow(sg.SecondsEasings.ELASTIC_IN_OUT_IN_POWER_BASE, sg.SecondsEasings.ELASTIC_IN_OUT_IN_EXPONENT_SCALE * progress - sg.SecondsEasings.ELASTIC_IN_OUT_IN_EXPONENT_OFFSET)
                     * Math.sin((sg.SecondsEasings.ELASTIC_IN_OUT_IN_PHASE_SCALE * progress - sg.SecondsEasings.ELASTIC_IN_OUT_IN_PHASE_OFFSET) * sg.SecondsEasings.ELASTIC_IN_OUT_IN_PHASE_MULTIPLIER)
               )
               / sg.SecondsEasings.ELASTIC_IN_OUT_IN_DIVISOR
            : Math.pow(sg.SecondsEasings.ELASTIC_IN_OUT_OUT_POWER_BASE, sg.SecondsEasings.ELASTIC_IN_OUT_OUT_EXPONENT_SCALE * progress + sg.SecondsEasings.ELASTIC_IN_OUT_OUT_EXPONENT_OFFSET)
                  * Math.sin((sg.SecondsEasings.ELASTIC_IN_OUT_OUT_PHASE_SCALE * progress - sg.SecondsEasings.ELASTIC_IN_OUT_OUT_PHASE_OFFSET) * sg.SecondsEasings.ELASTIC_IN_OUT_OUT_PHASE_MULTIPLIER)
                  / sg.SecondsEasings.ELASTIC_IN_OUT_OUT_DIVISOR
               + 1.0;
      } else {
         return progress;
      }
   };
   public static final sg.SecondsEasingFunction EXPO_IN = progress -> progress != 0.0
      ? Math.pow(sg.SecondsEasings.EXPO_IN_POWER_BASE, sg.SecondsEasings.EXPO_IN_EXPONENT_SCALE * progress - sg.SecondsEasings.EXPO_IN_EXPONENT_OFFSET)
      : progress;
   public static final sg.SecondsEasingFunction EXPO_OUT = progress -> progress != 1.0
      ? 1.0 - Math.pow(sg.SecondsEasings.EXPO_OUT_POWER_BASE, sg.SecondsEasings.EXPO_OUT_EXPONENT_SCALE * progress)
      : progress;
   public static final sg.SecondsEasingFunction EXPO_IN_OUT = progress -> {
      if (progress != 0.0 && progress != 1.0) {
         return progress < sg.SecondsEasings.EXPO_IN_OUT_MIDPOINT
            ? Math.pow(sg.SecondsEasings.EXPO_IN_OUT_IN_POWER_BASE, sg.SecondsEasings.EXPO_IN_OUT_IN_EXPONENT_SCALE * progress - sg.SecondsEasings.EXPO_IN_OUT_IN_EXPONENT_OFFSET)
               / sg.SecondsEasings.EXPO_IN_OUT_IN_DIVISOR
            : (
                  sg.SecondsEasings.EXPO_IN_OUT_OUT_NUMERATOR_OFFSET
                     - Math.pow(sg.SecondsEasings.EXPO_IN_OUT_OUT_POWER_BASE, sg.SecondsEasings.EXPO_IN_OUT_OUT_EXPONENT_SCALE * progress + sg.SecondsEasings.EXPO_IN_OUT_OUT_EXPONENT_OFFSET)
               )
               / sg.SecondsEasings.EXPO_IN_OUT_OUT_DIVISOR;
      } else {
         return progress;
      }
   };
   public static final sg.SecondsEasingFunction BACK_IN = progress -> sg.SecondsEasings.BACK_IN_CUBIC_COEFFICIENT
         * Math.pow(progress, sg.SecondsEasings.BACK_IN_CUBIC_POWER)
      - sg.SecondsEasings.BACK_IN_QUADRATIC_COEFFICIENT * Math.pow(progress, sg.SecondsEasings.BACK_IN_QUADRATIC_POWER);
   public static final sg.SecondsEasingFunction BACK_OUT = progress -> 1.0
      + sg.SecondsEasings.BACK_OUT_CUBIC_COEFFICIENT * Math.pow(progress - 1.0, sg.SecondsEasings.BACK_OUT_CUBIC_POWER)
      + sg.SecondsEasings.BACK_OUT_QUADRATIC_COEFFICIENT * Math.pow(progress - 1.0, sg.SecondsEasings.BACK_OUT_QUADRATIC_POWER);
   public static final sg.SecondsEasingFunction BACK_IN_OUT = progress -> progress < sg.SecondsEasings.BACK_IN_OUT_MIDPOINT
      ? Math.pow(sg.SecondsEasings.BACK_IN_OUT_IN_PROGRESS_SCALE * progress, sg.SecondsEasings.BACK_IN_OUT_IN_POWER)
         * (sg.SecondsEasings.BACK_IN_OUT_IN_LINEAR_COEFFICIENT * progress - sg.SecondsEasings.BACK_IN_OUT_IN_OVERSHOOT)
         / sg.SecondsEasings.BACK_IN_OUT_IN_DIVISOR
      : (
            Math.pow(sg.SecondsEasings.BACK_IN_OUT_OUT_PROGRESS_SCALE * progress - sg.SecondsEasings.BACK_IN_OUT_OUT_PROGRESS_OFFSET, sg.SecondsEasings.BACK_IN_OUT_OUT_POWER)
                  * (
                     sg.SecondsEasings.BACK_IN_OUT_OUT_LINEAR_COEFFICIENT * (progress * sg.SecondsEasings.BACK_IN_OUT_OUT_LINEAR_SCALE - sg.SecondsEasings.BACK_IN_OUT_OUT_LINEAR_OFFSET)
                        + sg.SecondsEasings.BACK_IN_OUT_OUT_OVERSHOOT
                  )
               + sg.SecondsEasings.BACK_IN_OUT_OUT_OFFSET
         )
         / sg.SecondsEasings.BACK_IN_OUT_OUT_DIVISOR;
   public static final sg.SecondsEasingFunction BOUNCE_OUT = progress -> {
      double bounceCoefficient = sg.SecondsEasings.BOUNCE_OUT_COEFFICIENT;
      double intervalDivisor = sg.SecondsEasings.BOUNCE_OUT_INTERVAL_DIVISOR;
      if (progress < 1.0 / intervalDivisor) {
         return bounceCoefficient * Math.pow(progress, sg.SecondsEasings.BOUNCE_OUT_FIRST_POWER);
      } else if (progress < sg.SecondsEasings.BOUNCE_OUT_SECOND_BOUNDARY / intervalDivisor) {
         return bounceCoefficient
               * Math.pow(progress - sg.SecondsEasings.BOUNCE_OUT_SECOND_SHIFT / intervalDivisor, sg.SecondsEasings.BOUNCE_OUT_SECOND_POWER)
            + sg.SecondsEasings.BOUNCE_OUT_SECOND_OFFSET;
      } else {
         return progress < sg.SecondsEasings.BOUNCE_OUT_THIRD_BOUNDARY / intervalDivisor
            ? bounceCoefficient
                  * Math.pow(progress - sg.SecondsEasings.BOUNCE_OUT_THIRD_SHIFT / intervalDivisor, sg.SecondsEasings.BOUNCE_OUT_THIRD_POWER)
               + sg.SecondsEasings.BOUNCE_OUT_THIRD_OFFSET
            : bounceCoefficient
                  * Math.pow(progress - sg.SecondsEasings.BOUNCE_OUT_LAST_SHIFT / intervalDivisor, sg.SecondsEasings.BOUNCE_OUT_LAST_POWER)
               + sg.SecondsEasings.BOUNCE_OUT_LAST_OFFSET;
      }
   };
   public static final sg.SecondsEasingFunction BOUNCE_IN = progress -> 1.0 - BOUNCE_OUT.apply(1.0 - progress);
   public static final sg.SecondsEasingFunction BOUNCE_IN_OUT = progress -> progress < sg.SecondsEasings.BOUNCE_IN_OUT_MIDPOINT
      ? (1.0 - BOUNCE_OUT.apply(1.0 - sg.SecondsEasings.BOUNCE_IN_OUT_IN_PROGRESS_SCALE * progress)) / sg.SecondsEasings.BOUNCE_IN_OUT_IN_DIVISOR
      : (1.0 + BOUNCE_OUT.apply(sg.SecondsEasings.BOUNCE_IN_OUT_OUT_PROGRESS_SCALE * progress - 1.0)) / sg.SecondsEasings.BOUNCE_IN_OUT_OUT_DIVISOR;
   private static final String UTILITY_CONSTRUCTOR_MESSAGE = "This is a utility class and cannot be instantiated";
   private static final double POWER_IN_OUT_MIDPOINT = 0.5;
   private static final double POWER_IN_OUT_IN_BASE = 2.0;
   private static final double POWER_IN_OUT_OUT_PROGRESS_SCALE = -2.0;
   private static final double POWER_IN_OUT_OUT_PROGRESS_OFFSET = 2.0;
   private static final double POWER_IN_OUT_OUT_DIVISOR = 2.0;
   private static final double BOUNCE_IN_OUT_MIDPOINT = 0.5;
   private static final double BOUNCE_IN_OUT_IN_PROGRESS_SCALE = 2.0;
   private static final double BOUNCE_IN_OUT_IN_DIVISOR = 2.0;
   private static final double BOUNCE_IN_OUT_OUT_PROGRESS_SCALE = 2.0;
   private static final double BOUNCE_IN_OUT_OUT_DIVISOR = 2.0;
   private static final double BOUNCE_OUT_COEFFICIENT = 7.5625;
   private static final double BOUNCE_OUT_INTERVAL_DIVISOR = 2.75;
   private static final double BOUNCE_OUT_FIRST_POWER = 2.0;
   private static final double BOUNCE_OUT_SECOND_BOUNDARY = 2.0;
   private static final double BOUNCE_OUT_SECOND_SHIFT = 1.5;
   private static final double BOUNCE_OUT_SECOND_POWER = 2.0;
   private static final double BOUNCE_OUT_SECOND_OFFSET = 0.75;
   private static final double BOUNCE_OUT_THIRD_BOUNDARY = 2.5;
   private static final double BOUNCE_OUT_THIRD_SHIFT = 2.25;
   private static final double BOUNCE_OUT_THIRD_POWER = 2.0;
   private static final double BOUNCE_OUT_THIRD_OFFSET = 0.9375;
   private static final double BOUNCE_OUT_LAST_SHIFT = 2.625;
   private static final double BOUNCE_OUT_LAST_POWER = 2.0;
   private static final double BOUNCE_OUT_LAST_OFFSET = 0.984375;
   private static final double BACK_IN_OUT_MIDPOINT = 0.5;
   private static final double BACK_IN_OUT_IN_PROGRESS_SCALE = 2.0;
   private static final double BACK_IN_OUT_IN_POWER = 2.0;
   private static final double BACK_IN_OUT_IN_LINEAR_COEFFICIENT = 7.189819;
   private static final double BACK_IN_OUT_IN_OVERSHOOT = 2.5949095;
   private static final double BACK_IN_OUT_IN_DIVISOR = 2.0;
   private static final double BACK_IN_OUT_OUT_PROGRESS_SCALE = 2.0;
   private static final double BACK_IN_OUT_OUT_PROGRESS_OFFSET = 2.0;
   private static final double BACK_IN_OUT_OUT_POWER = 2.0;
   private static final double BACK_IN_OUT_OUT_LINEAR_COEFFICIENT = 3.5949095;
   private static final double BACK_IN_OUT_OUT_LINEAR_SCALE = 2.0;
   private static final double BACK_IN_OUT_OUT_LINEAR_OFFSET = 2.0;
   private static final double BACK_IN_OUT_OUT_OVERSHOOT = 2.5949095;
   private static final double BACK_IN_OUT_OUT_OFFSET = 2.0;
   private static final double BACK_IN_OUT_OUT_DIVISOR = 2.0;
   private static final double BACK_OUT_CUBIC_COEFFICIENT = 2.70158;
   private static final double BACK_OUT_CUBIC_POWER = 3.0;
   private static final double BACK_OUT_QUADRATIC_COEFFICIENT = 1.70158;
   private static final double BACK_OUT_QUADRATIC_POWER = 2.0;
   private static final double BACK_IN_CUBIC_COEFFICIENT = 2.70158;
   private static final double BACK_IN_CUBIC_POWER = 3.0;
   private static final double BACK_IN_QUADRATIC_COEFFICIENT = 1.70158;
   private static final double BACK_IN_QUADRATIC_POWER = 2.0;
   private static final double EXPO_IN_OUT_MIDPOINT = 0.5;
   private static final double EXPO_IN_OUT_IN_POWER_BASE = 2.0;
   private static final double EXPO_IN_OUT_IN_EXPONENT_SCALE = 20.0;
   private static final double EXPO_IN_OUT_IN_EXPONENT_OFFSET = 10.0;
   private static final double EXPO_IN_OUT_IN_DIVISOR = 2.0;
   private static final double EXPO_IN_OUT_OUT_NUMERATOR_OFFSET = 2.0;
   private static final double EXPO_IN_OUT_OUT_POWER_BASE = 2.0;
   private static final double EXPO_IN_OUT_OUT_EXPONENT_SCALE = -20.0;
   private static final double EXPO_IN_OUT_OUT_EXPONENT_OFFSET = 10.0;
   private static final double EXPO_IN_OUT_OUT_DIVISOR = 2.0;
   private static final double EXPO_OUT_POWER_BASE = 2.0;
   private static final double EXPO_OUT_EXPONENT_SCALE = -10.0;
   private static final double EXPO_IN_POWER_BASE = 2.0;
   private static final double EXPO_IN_EXPONENT_SCALE = 10.0;
   private static final double EXPO_IN_EXPONENT_OFFSET = 10.0;
   private static final double ELASTIC_IN_OUT_MIDPOINT = 0.5;
   private static final double ELASTIC_IN_OUT_IN_POWER_BASE = 2.0;
   private static final double ELASTIC_IN_OUT_IN_EXPONENT_SCALE = 20.0;
   private static final double ELASTIC_IN_OUT_IN_EXPONENT_OFFSET = 10.0;
   private static final double ELASTIC_IN_OUT_IN_PHASE_SCALE = 20.0;
   private static final double ELASTIC_IN_OUT_IN_PHASE_OFFSET = 11.125;
   private static final double ELASTIC_IN_OUT_IN_PHASE_MULTIPLIER = Math.PI * 4.0 / 9.0;
   private static final double ELASTIC_IN_OUT_IN_DIVISOR = 2.0;
   private static final double ELASTIC_IN_OUT_OUT_POWER_BASE = 2.0;
   private static final double ELASTIC_IN_OUT_OUT_EXPONENT_SCALE = -20.0;
   private static final double ELASTIC_IN_OUT_OUT_EXPONENT_OFFSET = 10.0;
   private static final double ELASTIC_IN_OUT_OUT_PHASE_SCALE = 20.0;
   private static final double ELASTIC_IN_OUT_OUT_PHASE_OFFSET = 11.125;
   private static final double ELASTIC_IN_OUT_OUT_PHASE_MULTIPLIER = Math.PI * 4.0 / 9.0;
   private static final double ELASTIC_IN_OUT_OUT_DIVISOR = 2.0;
   private static final double ELASTIC_OUT_POWER_BASE = 2.0;
   private static final double ELASTIC_OUT_EXPONENT_SCALE = -10.0;
   private static final double ELASTIC_OUT_PHASE_SCALE = 10.0;
   private static final double ELASTIC_OUT_PHASE_OFFSET = 0.75;
   private static final double ELASTIC_OUT_PHASE_MULTIPLIER = Math.PI * 2.0 / 3.0;
   private static final double ELASTIC_IN_POWER_BASE = -2.0;
   private static final double ELASTIC_IN_EXPONENT_SCALE = 10.0;
   private static final double ELASTIC_IN_EXPONENT_OFFSET = 10.0;
   private static final double ELASTIC_IN_PHASE_SCALE = 10.0;
   private static final double ELASTIC_IN_PHASE_OFFSET = 10.75;
   private static final double ELASTIC_IN_PHASE_MULTIPLIER = Math.PI * 2.0 / 3.0;
   private static final double CIRC_IN_OUT_MIDPOINT = 0.5;
   private static final double CIRC_IN_OUT_IN_PROGRESS_SCALE = 2.0;
   private static final double CIRC_IN_OUT_IN_POWER = 2.0;
   private static final double CIRC_IN_OUT_IN_DIVISOR = 2.0;
   private static final double CIRC_IN_OUT_OUT_PROGRESS_SCALE = -2.0;
   private static final double CIRC_IN_OUT_OUT_PROGRESS_OFFSET = 2.0;
   private static final double CIRC_IN_OUT_OUT_POWER = 2.0;
   private static final double CIRC_IN_OUT_OUT_DIVISOR = 2.0;
   private static final double CIRC_OUT_POWER = 2.0;
   private static final double CIRC_IN_POWER = 2.0;
   private static final double SINE_IN_OUT_PHASE_SCALE = Math.PI;
   private static final double SINE_IN_OUT_DIVISOR = 2.0;
   private static final double SINE_OUT_PHASE_SCALE = Math.PI;
   private static final double SINE_OUT_DIVISOR = 2.0;
   private static final double SINE_IN_PHASE_SCALE = Math.PI;
   private static final double SINE_IN_DIVISOR = 2.0;
   private static final double QUAD_EXPONENT = 2.0;
   private static final double CUBIC_EXPONENT = 3.0;
   private static final double QUART_EXPONENT = 4.0;
   private static final double QUINT_EXPONENT = 5.0;

   public static sg.SecondsEasingFunction easeIn(int exponent) {
      return easeIn((double)exponent);
   }

   @Generated
   private SecondsEasings() {
      throw new UnsupportedOperationException(UTILITY_CONSTRUCTOR_MESSAGE);
   }

   public static sg.SecondsEasingFunction easeOutWithIntegerPower(int exponent) {
      return easeOut(exponent);
   }

   public static sg.SecondsEasingFunction easeIn(double exponent) {
      return progress -> Math.pow(progress, exponent);
   }

   public static sg.SecondsEasingFunction easeInOut(double exponent) {
      return progress -> progress < POWER_IN_OUT_MIDPOINT
         ? Math.pow(POWER_IN_OUT_IN_BASE, exponent - 1.0) * Math.pow(progress, exponent)
         : 1.0 - Math.pow(POWER_IN_OUT_OUT_PROGRESS_SCALE * progress + POWER_IN_OUT_OUT_PROGRESS_OFFSET, exponent) / POWER_IN_OUT_OUT_DIVISOR;
   }

   public static sg.SecondsEasingFunction easeOut(double exponent) {
      return progress -> 1.0 - Math.pow(1.0 - progress, exponent);
   }
}

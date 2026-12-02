package sg;

import lombok.Generated;

public final class DurationEasings {
   public static final double BACK_OVERSHOOT = 1.70158;
   public static final double BACK_IN_OUT_OVERSHOOT = 2.5949095;
   public static final double BACK_CUBIC_COEFFICIENT = 2.70158;
   public static final double ELASTIC_PHASE_SCALE = Math.PI * 2.0 / 3.0;
   public static final double ELASTIC_IN_OUT_PHASE_SCALE = Math.PI * 4.0 / 9.0;
   public static final sg.DurationEasingFunction LINEAR = progress -> progress;
   public static final sg.DurationEasingFunction QUAD_IN = easeIn(2);
   public static final sg.DurationEasingFunction QUAD_OUT = easeOut(2);
   public static final sg.DurationEasingFunction QUAD_IN_OUT = easeInOut(sg.DurationEasings.QUAD_EXPONENT);
   public static final sg.DurationEasingFunction CUBIC_IN = easeIn(3);
   public static final sg.DurationEasingFunction CUBIC_OUT = easeOut(3);
   public static final sg.DurationEasingFunction CUBIC_IN_OUT = easeInOut(sg.DurationEasings.CUBIC_EXPONENT);
   public static final sg.DurationEasingFunction QUART_IN = easeIn(4);
   public static final sg.DurationEasingFunction QUART_OUT = easeOut(4);
   public static final sg.DurationEasingFunction QUART_IN_OUT = easeInOut(sg.DurationEasings.QUART_EXPONENT);
   public static final sg.DurationEasingFunction QUINT_IN = easeIn(5);
   public static final sg.DurationEasingFunction QUINT_OUT = easeOut(5);
   public static final sg.DurationEasingFunction QUINT_IN_OUT = easeInOut(sg.DurationEasings.QUINT_EXPONENT);
   public static final sg.DurationEasingFunction SINE_IN = progress -> 1.0 - Math.cos(progress * sg.DurationEasings.SINE_IN_PHASE_SCALE / sg.DurationEasings.SINE_IN_DIVISOR);
   public static final sg.DurationEasingFunction SINE_OUT = progress -> Math.sin(progress * sg.DurationEasings.SINE_OUT_PHASE_SCALE / sg.DurationEasings.SINE_OUT_DIVISOR);
   public static final sg.DurationEasingFunction SINE_IN_OUT = progress -> -(Math.cos(sg.DurationEasings.SINE_IN_OUT_PHASE_SCALE * progress) - 1.0)
      / sg.DurationEasings.SINE_IN_OUT_DIVISOR;
   public static final sg.DurationEasingFunction CIRC_IN = progress -> 1.0 - Math.sqrt(1.0 - Math.pow(progress, sg.DurationEasings.CIRC_IN_POWER));
   public static final sg.DurationEasingFunction CIRC_OUT = progress -> Math.sqrt(1.0 - Math.pow(progress - 1.0, sg.DurationEasings.CIRC_OUT_POWER));
   public static final sg.DurationEasingFunction CIRC_IN_OUT = progress -> progress < sg.DurationEasings.CIRC_IN_OUT_MIDPOINT
      ? (1.0 - Math.sqrt(1.0 - Math.pow(sg.DurationEasings.CIRC_IN_OUT_IN_PROGRESS_SCALE * progress, sg.DurationEasings.CIRC_IN_OUT_IN_POWER))) / sg.DurationEasings.CIRC_IN_OUT_IN_DIVISOR
      : (Math.sqrt(1.0 - Math.pow(sg.DurationEasings.CIRC_IN_OUT_OUT_PROGRESS_SCALE * progress + sg.DurationEasings.CIRC_IN_OUT_OUT_PROGRESS_OFFSET, sg.DurationEasings.CIRC_IN_OUT_OUT_POWER)) + 1.0) / sg.DurationEasings.CIRC_IN_OUT_OUT_DIVISOR;
   public static final sg.DurationEasingFunction ELASTIC_IN = progress -> progress != 0.0 && progress != 1.0
      ? Math.pow(sg.DurationEasings.ELASTIC_IN_POWER_BASE, sg.DurationEasings.ELASTIC_IN_EXPONENT_SCALE * progress - sg.DurationEasings.ELASTIC_IN_EXPONENT_OFFSET)
         * Math.sin((progress * sg.DurationEasings.ELASTIC_IN_PHASE_SCALE - sg.DurationEasings.ELASTIC_IN_PHASE_OFFSET) * sg.DurationEasings.ELASTIC_IN_PHASE_MULTIPLIER)
      : progress;
   public static final sg.DurationEasingFunction ELASTIC_OUT = progress -> progress != 0.0 && progress != 1.0
      ? Math.pow(sg.DurationEasings.ELASTIC_OUT_POWER_BASE, sg.DurationEasings.ELASTIC_OUT_EXPONENT_SCALE * progress)
            * Math.sin((progress * sg.DurationEasings.ELASTIC_OUT_PHASE_SCALE - sg.DurationEasings.ELASTIC_OUT_PHASE_OFFSET) * sg.DurationEasings.ELASTIC_OUT_PHASE_MULTIPLIER)
         + 1.0
      : progress;
   public static final sg.DurationEasingFunction ELASTIC_IN_OUT = progress -> {
      if (progress != 0.0 && progress != 1.0) {
         return progress < sg.DurationEasings.ELASTIC_IN_OUT_MIDPOINT
            ? -(
                  Math.pow(sg.DurationEasings.ELASTIC_IN_OUT_IN_POWER_BASE, sg.DurationEasings.ELASTIC_IN_OUT_IN_EXPONENT_SCALE * progress - sg.DurationEasings.ELASTIC_IN_OUT_IN_EXPONENT_OFFSET)
                     * Math.sin((sg.DurationEasings.ELASTIC_IN_OUT_IN_PHASE_SCALE * progress - sg.DurationEasings.ELASTIC_IN_OUT_IN_PHASE_OFFSET) * sg.DurationEasings.ELASTIC_IN_OUT_IN_PHASE_MULTIPLIER)
               )
               / sg.DurationEasings.ELASTIC_IN_OUT_IN_DIVISOR
            : Math.pow(sg.DurationEasings.ELASTIC_IN_OUT_OUT_POWER_BASE, sg.DurationEasings.ELASTIC_IN_OUT_OUT_EXPONENT_SCALE * progress + sg.DurationEasings.ELASTIC_IN_OUT_OUT_EXPONENT_OFFSET)
                  * Math.sin((sg.DurationEasings.ELASTIC_IN_OUT_OUT_PHASE_SCALE * progress - sg.DurationEasings.ELASTIC_IN_OUT_OUT_PHASE_OFFSET) * sg.DurationEasings.ELASTIC_IN_OUT_OUT_PHASE_MULTIPLIER)
                  / sg.DurationEasings.ELASTIC_IN_OUT_OUT_DIVISOR
               + 1.0;
      } else {
         return progress;
      }
   };
   public static final sg.DurationEasingFunction EXPO_IN = progress -> progress != 0.0
      ? Math.pow(sg.DurationEasings.EXPO_IN_POWER_BASE, sg.DurationEasings.EXPO_IN_EXPONENT_SCALE * progress - sg.DurationEasings.EXPO_IN_EXPONENT_OFFSET)
      : progress;
   public static final sg.DurationEasingFunction EXPO_OUT = progress -> progress != 1.0
      ? 1.0 - Math.pow(sg.DurationEasings.EXPO_OUT_POWER_BASE, sg.DurationEasings.EXPO_OUT_EXPONENT_SCALE * progress)
      : progress;
   public static final sg.DurationEasingFunction EXPO_IN_OUT = progress -> {
      if (progress != 0.0 && progress != 1.0) {
         return progress < sg.DurationEasings.EXPO_IN_OUT_MIDPOINT
            ? Math.pow(sg.DurationEasings.EXPO_IN_OUT_IN_POWER_BASE, sg.DurationEasings.EXPO_IN_OUT_IN_EXPONENT_SCALE * progress - sg.DurationEasings.EXPO_IN_OUT_IN_EXPONENT_OFFSET) / sg.DurationEasings.EXPO_IN_OUT_IN_DIVISOR
            : (sg.DurationEasings.EXPO_IN_OUT_OUT_NUMERATOR_OFFSET - Math.pow(sg.DurationEasings.EXPO_IN_OUT_OUT_POWER_BASE, sg.DurationEasings.EXPO_IN_OUT_OUT_EXPONENT_SCALE * progress + sg.DurationEasings.EXPO_IN_OUT_OUT_EXPONENT_OFFSET))
               / sg.DurationEasings.EXPO_IN_OUT_OUT_DIVISOR;
      } else {
         return progress;
      }
   };
   public static final sg.DurationEasingFunction BACK_IN = progress -> sg.DurationEasings.BACK_IN_CUBIC_COEFFICIENT * Math.pow(progress, sg.DurationEasings.BACK_IN_CUBIC_POWER)
      - sg.DurationEasings.BACK_IN_QUADRATIC_COEFFICIENT * Math.pow(progress, sg.DurationEasings.BACK_IN_QUADRATIC_POWER);
   public static final sg.DurationEasingFunction BACK_OUT = progress -> 1.0
      + sg.DurationEasings.BACK_OUT_CUBIC_COEFFICIENT * Math.pow(progress - 1.0, sg.DurationEasings.BACK_OUT_CUBIC_POWER)
      + sg.DurationEasings.BACK_OUT_QUADRATIC_COEFFICIENT * Math.pow(progress - 1.0, sg.DurationEasings.BACK_OUT_QUADRATIC_POWER);
   public static final sg.DurationEasingFunction BACK_IN_OUT = progress -> progress < sg.DurationEasings.BACK_IN_OUT_MIDPOINT
      ? Math.pow(sg.DurationEasings.BACK_IN_OUT_IN_PROGRESS_SCALE * progress, sg.DurationEasings.BACK_IN_OUT_IN_POWER)
         * (sg.DurationEasings.BACK_IN_OUT_IN_LINEAR_COEFFICIENT * progress - sg.DurationEasings.BACK_IN_OUT_IN_OVERSHOOT)
         / sg.DurationEasings.BACK_IN_OUT_IN_DIVISOR
      : (
            Math.pow(sg.DurationEasings.BACK_IN_OUT_OUT_PROGRESS_SCALE * progress - sg.DurationEasings.BACK_IN_OUT_OUT_PROGRESS_OFFSET, sg.DurationEasings.BACK_IN_OUT_OUT_POWER)
                  * (sg.DurationEasings.BACK_IN_OUT_OUT_LINEAR_COEFFICIENT * (progress * sg.DurationEasings.BACK_IN_OUT_OUT_LINEAR_SCALE - sg.DurationEasings.BACK_IN_OUT_OUT_LINEAR_OFFSET) + sg.DurationEasings.BACK_IN_OUT_OUT_OVERSHOOT)
               + sg.DurationEasings.BACK_IN_OUT_OUT_OFFSET
         )
         / sg.DurationEasings.BACK_IN_OUT_OUT_DIVISOR;
   public static final sg.DurationEasingFunction BOUNCE_OUT = progress -> {
      double bounceCoefficient = sg.DurationEasings.BOUNCE_OUT_COEFFICIENT;
      double intervalDivisor = sg.DurationEasings.BOUNCE_OUT_INTERVAL_DIVISOR;
      if (progress < 1.0 / intervalDivisor) {
         return bounceCoefficient * Math.pow(progress, sg.DurationEasings.BOUNCE_OUT_FIRST_POWER);
      } else if (progress < sg.DurationEasings.BOUNCE_OUT_SECOND_BOUNDARY / intervalDivisor) {
         return bounceCoefficient * Math.pow(progress - sg.DurationEasings.BOUNCE_OUT_SECOND_SHIFT / intervalDivisor, sg.DurationEasings.BOUNCE_OUT_SECOND_POWER)
            + sg.DurationEasings.BOUNCE_OUT_SECOND_OFFSET;
      } else {
         return progress < sg.DurationEasings.BOUNCE_OUT_THIRD_BOUNDARY / intervalDivisor
            ? bounceCoefficient * Math.pow(progress - sg.DurationEasings.BOUNCE_OUT_THIRD_SHIFT / intervalDivisor, sg.DurationEasings.BOUNCE_OUT_THIRD_POWER)
               + sg.DurationEasings.BOUNCE_OUT_THIRD_OFFSET
            : bounceCoefficient * Math.pow(progress - sg.DurationEasings.BOUNCE_OUT_LAST_SHIFT / intervalDivisor, sg.DurationEasings.BOUNCE_OUT_LAST_POWER)
               + sg.DurationEasings.BOUNCE_OUT_LAST_OFFSET;
      }
   };
   public static final sg.DurationEasingFunction BOUNCE_IN = progress -> 1.0 - BOUNCE_OUT.apply(1.0 - progress);
   public static final sg.DurationEasingFunction BOUNCE_IN_OUT = progress -> progress < sg.DurationEasings.BOUNCE_IN_OUT_MIDPOINT
      ? (1.0 - BOUNCE_OUT.apply(1.0 - sg.DurationEasings.BOUNCE_IN_OUT_IN_PROGRESS_SCALE * progress)) / sg.DurationEasings.BOUNCE_IN_OUT_IN_DIVISOR
      : (1.0 + BOUNCE_OUT.apply(sg.DurationEasings.BOUNCE_IN_OUT_OUT_PROGRESS_SCALE * progress - 1.0)) / sg.DurationEasings.BOUNCE_IN_OUT_OUT_DIVISOR;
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

   public static sg.DurationEasingFunction easeOut(int exponent) {
      return easeOut((double)exponent);
   }

   public static sg.DurationEasingFunction easeIn(double exponent) {
      return progress -> Math.pow(progress, exponent);
   }

   public static sg.DurationEasingFunction easeInOut(double exponent) {
      return progress -> progress < POWER_IN_OUT_MIDPOINT
         ? Math.pow(POWER_IN_OUT_IN_BASE, exponent - 1.0) * Math.pow(progress, exponent)
         : 1.0 - Math.pow(POWER_IN_OUT_OUT_PROGRESS_SCALE * progress + POWER_IN_OUT_OUT_PROGRESS_OFFSET, exponent) / POWER_IN_OUT_OUT_DIVISOR;
   }

   public static sg.DurationEasingFunction easeOut(double exponent) {
      return progress -> 1.0 - Math.pow(1.0 - progress, exponent);
   }

   public static sg.DurationEasingFunction easeIn(int exponent) {
      return easeIn((double)exponent);
   }

   @Generated
   private DurationEasings() {
      throw new UnsupportedOperationException(UTILITY_CONSTRUCTOR_MESSAGE);
   }
}

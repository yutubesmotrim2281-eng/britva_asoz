package britva.client.util.animation;

import lombok.Generated;

public interface Easing {
   Easing LINEAR = (time, startValue, change, duration) -> change
         * time
         / duration
      + startValue;
   Easing QUAD_IN = (time, startValue, change, duration) -> {
      float normalizedTime;
      return change * (normalizedTime = time / duration) * normalizedTime + startValue;
   };
   Easing QUAD_OUT = (time, startValue, change, duration) -> {
      float normalizedTime;
      return -change * (normalizedTime = time / duration) * (normalizedTime - 2.0F) + startValue;
   };
   Easing QUAD_IN_OUT = (time, startValue, change, duration) -> {
      float normalizedTime;
      return (normalizedTime = time / (duration / 2.0F)) < 1.0F
         ? change / 2.0F * normalizedTime * normalizedTime + startValue
         : -change / 2.0F * (--normalizedTime * (normalizedTime - 2.0F) - 1.0F) + startValue;
   };
   Easing CUBIC_IN = (time, startValue, change, duration) -> {
      float normalizedTime;
      return change * (normalizedTime = time / duration) * normalizedTime * normalizedTime + startValue;
   };
   Easing CUBIC_OUT = (time, startValue, change, duration) -> {
      float shiftedTime;
      return change * ((shiftedTime = time / duration - 1.0F) * shiftedTime * shiftedTime + 1.0F) + startValue;
   };
   Easing CUBIC_IN_OUT = (time, startValue, change, duration) -> {
      float normalizedTime;
      float shiftedTime;
      return (normalizedTime = time / (duration / 2.0F)) < 1.0F
         ? change / 2.0F * normalizedTime * normalizedTime * normalizedTime + startValue
         : change / 2.0F * ((shiftedTime = normalizedTime - 2.0F) * shiftedTime * shiftedTime + 2.0F) + startValue;
   };
   Easing QUART_IN = (time, startValue, change, duration) -> {
      float normalizedTime;
      return change * (normalizedTime = time / duration) * normalizedTime * normalizedTime * normalizedTime + startValue;
   };
   Easing QUART_OUT = (time, startValue, change, duration) -> {
      float shiftedTime;
      return -change * ((shiftedTime = time / duration - 1.0F) * shiftedTime * shiftedTime * shiftedTime - 1.0F) + startValue;
   };
   Easing QUART_IN_OUT = (time, startValue, change, duration) -> {
      float normalizedTime;
      float shiftedTime;
      return (normalizedTime = time / (duration / 2.0F)) < 1.0F
         ? change / 2.0F * normalizedTime * normalizedTime * normalizedTime * normalizedTime + startValue
         : -change / 2.0F * ((shiftedTime = normalizedTime - 2.0F) * shiftedTime * shiftedTime * shiftedTime - 2.0F) + startValue;
   };
   Easing QUINT_IN = (time, startValue, change, duration) -> {
      float normalizedTime;
      return change * (normalizedTime = time / duration) * normalizedTime * normalizedTime * normalizedTime * normalizedTime + startValue;
   };
   Easing QUINT_OUT = (time, startValue, change, duration) -> {
      float shiftedTime;
      return change * ((shiftedTime = time / duration - 1.0F) * shiftedTime * shiftedTime * shiftedTime * shiftedTime + 1.0F)
         + startValue;
   };
   Easing QUINT_IN_OUT = (time, startValue, change, duration) -> {
      float normalizedTime;
      float shiftedTime;
      return (normalizedTime = time / (duration / 2.0F)) < 1.0F
         ? change / 2.0F * normalizedTime * normalizedTime * normalizedTime * normalizedTime * normalizedTime + startValue
         : change / 2.0F * ((shiftedTime = normalizedTime - 2.0F) * shiftedTime * shiftedTime * shiftedTime * shiftedTime + 2.0F) + startValue;
   };
   Easing SINE_IN = (time, startValue, change, duration) -> -change
         * (float)Math.cos(time / duration * (Math.PI / 2))
      + change
      + startValue;
   Easing SINE_OUT = (time, startValue, change, duration) -> change
         * (float)Math.sin(time / duration * (Math.PI / 2))
      + startValue;
   Easing SINE_IN_OUT = (time, startValue, change, duration) -> -change
         / 2.0F
         * ((float)Math.cos(Math.PI * time / duration) - 1.0F)
      + startValue;
   Easing EXPO_IN = (time, startValue, change, duration) -> time == 0.0F
      ? startValue
      : change * (float)Math.pow(2.0, 10.0F * (time / duration - 1.0F)) + startValue;
   Easing EXPO_OUT = (time, startValue, change, duration) -> time
         == duration
      ? startValue + change
      : change * (-((float)Math.pow(2.0, -10.0F * time / duration)) + 1.0F) + startValue;
   Easing EXPO_IN_OUT = (time, startValue, change, duration) -> {
      if (time == 0.0F) {
         return startValue;
      }

      if (time == duration) {
         return startValue + change;
      }

      float normalizedTime;
      return (normalizedTime = time / (duration / 2.0F)) < 1.0F
         ? change / 2.0F * (float)Math.pow(2.0, 10.0F * (normalizedTime - 1.0F)) + startValue
         : change / 2.0F * (-((float)Math.pow(2.0, -10.0F * --normalizedTime)) + 2.0F) + startValue;
   };
   Easing CIRC_IN = (time, startValue, change, duration) -> {
      float normalizedTime;
      return -change * ((float)Math.sqrt(1.0F - (normalizedTime = time / duration) * normalizedTime) - 1.0F)
         + startValue;
   };
   Easing CIRC_OUT = (time, startValue, change, duration) -> {
      float shiftedTime;
      return change * (float)Math.sqrt(1.0F - (shiftedTime = time / duration - 1.0F) * shiftedTime) + startValue;
   };
   Easing CIRC_IN_OUT = (time, startValue, change, duration) -> {
      float normalizedTime;
      float shiftedTime;
      return (normalizedTime = time / (duration / 2.0F)) < 1.0F
         ? -change / 2.0F * ((float)Math.sqrt(1.0F - normalizedTime * normalizedTime) - 1.0F) + startValue
         : change / 2.0F * ((float)Math.sqrt(1.0F - (shiftedTime = normalizedTime - 2.0F) * shiftedTime) + 1.0F) + startValue;
   };
   Easing.Elastic ELASTIC_IN = new Easing.ElasticIn();
   Easing.Elastic ELASTIC_OUT = new Easing.ElasticOut();
   Easing.Elastic ELASTIC_IN_OUT = new Easing.ElasticInOut();
   Easing.Back BACK_IN = new Easing.BackIn();
   Easing.Back BACK_OUT = new Easing.BackOut();
   Easing.Back BACK_IN_OUT = new Easing.BackInOut();
   Easing BOUNCE_OUT = (time, startValue, change, duration) -> {
      if ((time = time / duration) < 0.36363637F) {
         return change * (7.5625F * time * time) + startValue;
      } else if (time < 0.72727275F) {
         float secondBounceTime;
         return change * (7.5625F * (secondBounceTime = time - 0.54545456F) * secondBounceTime + 0.75F) + startValue;
      } else {
         float thirdBounceTime;
         float fourthBounceTime;
         return time < 0.90909094F
            ? change * (7.5625F * (thirdBounceTime = time - 0.8181818F) * thirdBounceTime + 0.9375F) + startValue
            : change * (7.5625F * (fourthBounceTime = time - 0.95454544F) * fourthBounceTime + 0.984375F) + startValue;
      }
   };
   Easing BOUNCE_IN = (time, startValue, change, duration) -> change
      - BOUNCE_OUT.ease(duration - time, 0.0F, change, duration)
      + startValue;
   Easing BOUNCE_IN_OUT = (time, startValue, change, duration) -> time
         < duration / 2.0F
      ? BOUNCE_IN.ease(time * 2.0F, 0.0F, change, duration) * 0.5F + startValue
      : BOUNCE_OUT.ease(time * 2.0F - duration, 0.0F, change, duration) * 0.5F
         + change * 0.5F
         + startValue;

   float ease(float time, float startValue, float change, float duration);

   abstract class Back implements Easing {
      public static final float DEFAULT_OVERSHOOT = 1.70158F;
      private float overshoot;
      private static final float DEFAULT_CONSTRUCTOR_OVERSHOOT = 1.70158F;

      public void setOvershoot(float overshoot) {
         this.overshoot = overshoot;
      }

      public float getOvershoot() {
         return this.overshoot;
      }

      public Back(float overshoot) {
         this.overshoot = overshoot;
      }

      public Back() {
         this(DEFAULT_CONSTRUCTOR_OVERSHOOT);
      }
   }

   class BackIn extends Easing.Back {
      public BackIn() {
      }

      @Override
      public float ease(float time, float startValue, float change, float duration) {
         float overshoot = this.getOvershoot();
         float normalizedTime;
         return change
               * (normalizedTime = time / duration)
               * normalizedTime
               * ((overshoot + 1.0F) * normalizedTime - overshoot)
            + startValue;
      }

      public BackIn(float overshoot) {
         super(overshoot);
      }
   }

   class BackInOut extends Easing.Back {
      private static final double IN_OVERSHOOT_SCALE = 1.525;
      private static final double OUT_OVERSHOOT_SCALE = 1.525;

      public BackInOut() {
      }

      @Override
      public float ease(float time, float startValue, float change, float duration) {
         float overshoot = this.getOvershoot();
         float normalizedTime;
         float shiftedTime;
         float inOvershoot;
         float outOvershoot;
         return (normalizedTime = time / (duration / 2.0F)) < 1.0F
            ? change / 2.0F * (normalizedTime * normalizedTime * (((inOvershoot = (float)(overshoot * IN_OVERSHOOT_SCALE)) + 1.0F) * normalizedTime - inOvershoot))
               + startValue
            : change / 2.0F * ((shiftedTime = normalizedTime - 2.0F) * shiftedTime * (((outOvershoot = (float)(overshoot * OUT_OVERSHOOT_SCALE)) + 1.0F) * shiftedTime + outOvershoot) + 2.0F)
               + startValue;
      }

      public BackInOut(float overshoot) {
         super(overshoot);
      }
   }

   class BackOut extends Easing.Back {
      public BackOut(float overshoot) {
         super(overshoot);
      }

      public BackOut() {
      }

      @Override
      public float ease(float time, float startValue, float change, float duration) {
         float overshoot = this.getOvershoot();
         float shiftedTime;
         return change
               * (
                  (shiftedTime = time / duration - 1.0F)
                        * shiftedTime
                        * ((overshoot + 1.0F) * shiftedTime + overshoot)
                     + 1.0F
               )
            + startValue;
      }
   }

   abstract class Elastic implements Easing {
      private float amplitude;
      private float period;
      private static final float DEFAULT_AMPLITUDE = -1.0F;

      @Generated
      public float getAmplitude() {
         return this.amplitude;
      }

      @Generated
      public float getPeriod() {
         return this.period;
      }

      @Generated
      public void setAmplitude(float amplitude) {
         this.amplitude = amplitude;
      }

      public Elastic() {
         this(DEFAULT_AMPLITUDE, 0.0F);
      }

      @Generated
      public void setPeriod(float period) {
         this.period = period;
      }

      public Elastic(float amplitude, float period) {
         this.amplitude = amplitude;
         this.period = period;
      }
   }

   class ElasticIn extends Easing.Elastic {
      private static final float DEFAULT_PERIOD_RATIO = 0.3F;
      private static final float PHASE_QUARTER_DIVISOR = 4.0F;
      private static final float PHASE_FULL_TURN = (float) (Math.PI * 2);
      private static final double EXPONENTIAL_BASE = 2.0;
      private static final float EXPONENTIAL_SCALE = 10.0F;
      private static final double WAVE_FULL_TURN = Math.PI * 2;

      public ElasticIn() {
      }

      @Override
      public float ease(float time, float startValue, float change, float duration) {
         float amplitude = this.getAmplitude();
         float period = this.getPeriod();
         if (time == 0.0F) {
            return startValue;
         }

         if ((time = time / duration) == 1.0F) {
            return startValue + change;
         }

         if (period == 0.0F) {
            period = duration * DEFAULT_PERIOD_RATIO;
         }

         float phaseShift = 0.0F;
         if (amplitude < Math.abs(change)) {
            amplitude = change;
            phaseShift = period / PHASE_QUARTER_DIVISOR;
         } else {
            phaseShift = period / PHASE_FULL_TURN * (float)Math.asin(change / amplitude);
         }

         return -(
               amplitude
                  * (float)Math.pow(EXPONENTIAL_BASE, EXPONENTIAL_SCALE * --time)
                  * (float)Math.sin((time * duration - phaseShift) * WAVE_FULL_TURN / period)
            )
            + startValue;
      }

      public ElasticIn(float amplitude, float period) {
         super(amplitude, period);
      }
   }

   class ElasticInOut extends Easing.Elastic {
      private static final float DEFAULT_PERIOD_RATIO = 0.45000002F;
      private static final float PHASE_QUARTER_DIVISOR = 4.0F;
      private static final float PHASE_FULL_TURN = (float) (Math.PI * 2);
      private static final float IN_HALF_SCALE = -0.5F;
      private static final double IN_EXPONENTIAL_BASE = 2.0;
      private static final float IN_EXPONENTIAL_SCALE = 10.0F;
      private static final double IN_WAVE_FULL_TURN = Math.PI * 2;
      private static final double OUT_EXPONENTIAL_BASE = 2.0;
      private static final float OUT_EXPONENTIAL_SCALE = -10.0F;
      private static final double OUT_WAVE_FULL_TURN = Math.PI * 2;
      private static final float OUT_HALF_SCALE = 0.5F;

      @Override
      public float ease(float time, float startValue, float change, float duration) {
         float amplitude = this.getAmplitude();
         float period = this.getPeriod();
         if (time == 0.0F) {
            return startValue;
         }

         if ((time = time / (duration / 2.0F)) == 2.0F) {
            return startValue + change;
         }

         if (period == 0.0F) {
            period = duration * DEFAULT_PERIOD_RATIO;
         }

         float phaseShift = 0.0F;
         if (amplitude < Math.abs(change)) {
            amplitude = change;
            phaseShift = period / PHASE_QUARTER_DIVISOR;
         } else {
            phaseShift = period / PHASE_FULL_TURN * (float)Math.asin(change / amplitude);
         }

         return time < 1.0F
            ? IN_HALF_SCALE
                  * (
                     amplitude
                        * (float)Math.pow(IN_EXPONENTIAL_BASE, IN_EXPONENTIAL_SCALE * --time)
                        * (float)Math.sin((time * duration - phaseShift) * IN_WAVE_FULL_TURN / period)
                  )
               + startValue
            : amplitude
                  * (float)Math.pow(OUT_EXPONENTIAL_BASE, OUT_EXPONENTIAL_SCALE * --time)
                  * (float)Math.sin((time * duration - phaseShift) * OUT_WAVE_FULL_TURN / period)
                  * OUT_HALF_SCALE
               + change
               + startValue;
      }

      public ElasticInOut() {
      }

      public ElasticInOut(float amplitude, float period) {
         super(amplitude, period);
      }
   }

   class ElasticOut extends Easing.Elastic {
      private static final float DEFAULT_PERIOD_RATIO = 0.3F;
      private static final float PHASE_QUARTER_DIVISOR = 4.0F;
      private static final float PHASE_FULL_TURN = (float) (Math.PI * 2);
      private static final double EXPONENTIAL_BASE = 2.0;
      private static final float EXPONENTIAL_SCALE = -10.0F;
      private static final double WAVE_FULL_TURN = Math.PI * 2;

      @Override
      public float ease(float time, float startValue, float change, float duration) {
         float amplitude = this.getAmplitude();
         float period = this.getPeriod();
         if (time == 0.0F) {
            return startValue;
         }

         if ((time = time / duration) == 1.0F) {
            return startValue + change;
         }

         if (period == 0.0F) {
            period = duration * DEFAULT_PERIOD_RATIO;
         }

         float phaseShift = 0.0F;
         if (amplitude < Math.abs(change)) {
            amplitude = change;
            phaseShift = period / PHASE_QUARTER_DIVISOR;
         } else {
            phaseShift = period / PHASE_FULL_TURN * (float)Math.asin(change / amplitude);
         }

         return amplitude
               * (float)Math.pow(EXPONENTIAL_BASE, EXPONENTIAL_SCALE * time)
               * (float)Math.sin((time * duration - phaseShift) * WAVE_FULL_TURN / period)
            + change
            + startValue;
      }

      public ElasticOut() {
      }

      public ElasticOut(float amplitude, float period) {
         super(amplitude, period);
      }
   }
}

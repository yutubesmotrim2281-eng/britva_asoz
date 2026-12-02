package net.minecraft.util.debugchart;

public abstract class AbstractSampleLogger implements SampleLogger {
   protected final long[] defaults;
   protected final long[] sample;

   @Override
   public void logPartialSample(long arg0_m4a7539b8fc719b5f, int arg1_m4a7539b8fc719b5f) {
      if (arg1_m4a7539b8fc719b5f >= 1 && arg1_m4a7539b8fc719b5f < this.sample.length) {
         this.sample[arg1_m4a7539b8fc719b5f] = arg0_m4a7539b8fc719b5f;
      } else {
         throw new IndexOutOfBoundsException(arg1_m4a7539b8fc719b5f + " out of bounds for dimensions " + this.sample.length);
      }
   }

   @Override
   public void logFullSample(long[] arg0_me65492c93791949d) {
      System.arraycopy(arg0_me65492c93791949d, 0, this.sample, 0, arg0_me65492c93791949d.length);
      this.useSample();
      this.resetSample();
   }

   protected void resetSample() {
      System.arraycopy(this.defaults, 0, this.sample, 0, this.defaults.length);
   }

   protected abstract void useSample();

   protected AbstractSampleLogger(int arg0_mc2a50ec7579104fb, long[] arg1_mc2a50ec7579104fb) {
      if (arg1_mc2a50ec7579104fb.length != arg0_mc2a50ec7579104fb) {
         throw new IllegalArgumentException("defaults have incorrect length of " + arg1_mc2a50ec7579104fb.length);
      }

      this.sample = new long[arg0_mc2a50ec7579104fb];
      this.defaults = arg1_mc2a50ec7579104fb;
   }

   @Override
   public void logSample(long arg0_mde3a00323c1a8a57) {
      this.sample[0] = arg0_mde3a00323c1a8a57;
      this.useSample();
      this.resetSample();
   }
}

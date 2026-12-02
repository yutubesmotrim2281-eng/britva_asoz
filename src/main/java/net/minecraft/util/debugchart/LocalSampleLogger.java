package net.minecraft.util.debugchart;

public class LocalSampleLogger extends AbstractSampleLogger implements SampleStorage {
   public static final int CAPACITY = 240;
   private final long[][] samples;
   private int start;
   private int size;

   @Override
   public long get(int arg0_mb7f201c147ec5806, int arg1_mb7f201c147ec5806) {
      if (arg0_mb7f201c147ec5806 >= 0 && arg0_mb7f201c147ec5806 < this.size) {
         long[] local3_1_mb7f201c147ec5806 = this.samples[this.wrapIndex(this.start + arg0_mb7f201c147ec5806)];
         if (arg1_mb7f201c147ec5806 >= 0 && arg1_mb7f201c147ec5806 < local3_1_mb7f201c147ec5806.length) {
            return local3_1_mb7f201c147ec5806[arg1_mb7f201c147ec5806];
         } else {
            throw new IndexOutOfBoundsException(arg1_mb7f201c147ec5806 + " out of bounds for dimensions " + local3_1_mb7f201c147ec5806.length);
         }
      } else {
         throw new IndexOutOfBoundsException(arg0_mb7f201c147ec5806 + " out of bounds for length " + this.size);
      }
   }

   @Override
   public int capacity() {
      return this.samples.length;
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public void reset() {
      this.start = 0;
      this.size = 0;
   }

   private int wrapIndex(int arg0_mce5087414c986939) {
      return arg0_mce5087414c986939 % 240;
   }

   public LocalSampleLogger(int arg0_m00526ac7a88a33ed, long[] arg1_m00526ac7a88a33ed) {
      super(arg0_m00526ac7a88a33ed, arg1_m00526ac7a88a33ed);
      this.samples = new long[240][arg0_m00526ac7a88a33ed];
   }

   public LocalSampleLogger(int arg0_m7a68d2bbcdec20d7) {
      this(arg0_m7a68d2bbcdec20d7, new long[arg0_m7a68d2bbcdec20d7]);
   }

   @Override
   public long get(int arg0_m14665a5a6ba29659) {
      return this.get(arg0_m14665a5a6ba29659, 0);
   }

   @Override
   protected void useSample() {
      int local1_1_m2a23e16a859f82b0 = this.wrapIndex(this.start + this.size);
      System.arraycopy(this.sample, 0, this.samples[local1_1_m2a23e16a859f82b0], 0, this.sample.length);
      if (this.size < 240) {
         this.size++;
      } else {
         this.start = this.wrapIndex(this.start + 1);
      }
   }
}

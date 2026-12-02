package baritone.behavior.look;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.LongSupplier;

public final class ForkableRandom {
   private static final double DOUBLE_UNIT = 1.110223E-16F;
   private final long[] s;

   public double nextDouble() {
      return (this.next() >>> 11) * 1.110223E-16F;
   }

   private ForkableRandom(long[] arg0_m4e8d4d4b968e3388) {
      this.s = arg0_m4e8d4d4b968e3388;
   }

   public ForkableRandom(long arg0_ma9373aa749714a8c) {
      AtomicLong local3_1_ma9373aa749714a8c = new AtomicLong(arg0_ma9373aa749714a8c);
      LongSupplier local4_2_ma9373aa749714a8c = () -> {
         long local1_1_m08cf1025a0541199 = local3_1_ma9373aa749714a8c.addAndGet(-7046029254386353131L);
         local1_1_m08cf1025a0541199 = (local1_1_m08cf1025a0541199 ^ local1_1_m08cf1025a0541199 >>> 30) * -4658895280553007687L;
         local1_1_m08cf1025a0541199 = (local1_1_m08cf1025a0541199 ^ local1_1_m08cf1025a0541199 >>> 27) * -7723592293110705685L;
         return local1_1_m08cf1025a0541199 ^ local1_1_m08cf1025a0541199 >>> 31;
      };
      this.s = new long[]{
         local4_2_ma9373aa749714a8c.getAsLong(),
         local4_2_ma9373aa749714a8c.getAsLong(),
         local4_2_ma9373aa749714a8c.getAsLong(),
         local4_2_ma9373aa749714a8c.getAsLong()
      };
   }

   private static long rotl(long arg0_m3ae3c0ecc8d645ed, int arg1_m3ae3c0ecc8d645ed) {
      return arg0_m3ae3c0ecc8d645ed << arg1_m3ae3c0ecc8d645ed | arg0_m3ae3c0ecc8d645ed >>> 64 - arg1_m3ae3c0ecc8d645ed;
   }

   public ForkableRandom fork() {
      return new ForkableRandom(Arrays.copyOf(this.s, 4));
   }

   public long next() {
      long local1_1_m382f9adde2ef991d = rotl(this.s[0] + this.s[3], 23) + this.s[0];
      long local3_2_m382f9adde2ef991d = this.s[1] << 17;
      this.s[2] = this.s[2] ^ this.s[0];
      this.s[3] = this.s[3] ^ this.s[1];
      this.s[1] = this.s[1] ^ this.s[2];
      this.s[0] = this.s[0] ^ this.s[3];
      this.s[2] = this.s[2] ^ local3_2_m382f9adde2ef991d;
      this.s[3] = rotl(this.s[3], 45);
      return local1_1_m382f9adde2ef991d;
   }

   public ForkableRandom() {
      this(System.nanoTime() ^ System.currentTimeMillis());
   }
}

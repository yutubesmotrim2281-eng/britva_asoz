package net.minecraft.util;

import java.util.Arrays;
import java.util.function.IntConsumer;
import org.apache.commons.lang3.Validate;

public class ZeroBitStorage implements BitStorage {
   public static final long[] RAW = new long[0];
   private final int size;

   @Override
   public void unpack(int[] arg0_meaf78f6b43a1c5a0) {
      Arrays.fill(arg0_meaf78f6b43a1c5a0, 0, this.size, 0);
   }

   @Override
   public int getAndSet(int arg0_m0a5394356ea0ce0c, int arg1_m0a5394356ea0ce0c) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m0a5394356ea0ce0c);
      Validate.inclusiveBetween(0L, 0L, arg1_m0a5394356ea0ce0c);
      return 0;
   }

   @Override
   public int getBits() {
      return 0;
   }

   @Override
   public BitStorage copy() {
      return this;
   }

   @Override
   public int getSize() {
      return this.size;
   }

   @Override
   public void getAll(IntConsumer arg0_md666417bf4637ef3) {
      for (int local2_1_md666417bf4637ef3 = 0; local2_1_md666417bf4637ef3 < this.size; local2_1_md666417bf4637ef3++) {
         arg0_md666417bf4637ef3.accept(0);
      }
   }

   public ZeroBitStorage(int arg0_md761fd78f938fdce) {
      this.size = arg0_md761fd78f938fdce;
   }

   @Override
   public void set(int arg0_m50e534618031d5a7, int arg1_m50e534618031d5a7) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m50e534618031d5a7);
      Validate.inclusiveBetween(0L, 0L, arg1_m50e534618031d5a7);
   }

   @Override
   public long[] getRaw() {
      return RAW;
   }

   @Override
   public int get(int arg0_m2202bea4120f9fd4) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m2202bea4120f9fd4);
      return 0;
   }
}

package com.mojang.math;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.NoSuchElementException;

public class Divisor implements IntIterator {
   private final int denominator;
   private final int quotient;
   private final int mod;
   private int returnedParts;
   private int remainder;

   @VisibleForTesting
   public static Iterable<Integer> asIterable(int arg0_m0f49baf6d4fa0aa6, int arg1_m0f49baf6d4fa0aa6) {
      return () -> new com.mojang.math.Divisor(arg0_m0f49baf6d4fa0aa6, arg1_m0f49baf6d4fa0aa6);
   }

   public Divisor(int arg0_m63c735cff98a6f53, int arg1_m63c735cff98a6f53) {
      this.denominator = arg1_m63c735cff98a6f53;
      if (arg1_m63c735cff98a6f53 > 0) {
         this.quotient = arg0_m63c735cff98a6f53 / arg1_m63c735cff98a6f53;
         this.mod = arg0_m63c735cff98a6f53 % arg1_m63c735cff98a6f53;
      } else {
         this.quotient = 0;
         this.mod = 0;
      }
   }

   @Override
   public boolean hasNext() {
      return this.returnedParts < this.denominator;
   }

   @Override
   public int nextInt() {
      if (!this.hasNext()) {
         throw new NoSuchElementException();
      }

      int local1_2_m32040ee35a225ce3 = this.quotient;
      this.remainder = this.remainder + this.mod;
      if (this.remainder >= this.denominator) {
         this.remainder = this.remainder - this.denominator;
         local1_2_m32040ee35a225ce3++;
      }

      this.returnedParts++;
      return local1_2_m32040ee35a225ce3;
   }
}

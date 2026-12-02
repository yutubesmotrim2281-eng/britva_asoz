package net.minecraft.util;

import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import org.apache.commons.lang3.Validate;

public class SimpleBitStorage implements BitStorage {
   private static final int[] MAGIC = new int[]{
      -1,
      -1,
      0,
      Integer.MIN_VALUE,
      0,
      0,
      1431655765,
      1431655765,
      0,
      Integer.MIN_VALUE,
      0,
      1,
      858993459,
      858993459,
      0,
      715827882,
      715827882,
      0,
      613566756,
      613566756,
      0,
      Integer.MIN_VALUE,
      0,
      2,
      477218588,
      477218588,
      0,
      429496729,
      429496729,
      0,
      390451572,
      390451572,
      0,
      357913941,
      357913941,
      0,
      330382099,
      330382099,
      0,
      306783378,
      306783378,
      0,
      286331153,
      286331153,
      0,
      Integer.MIN_VALUE,
      0,
      3,
      252645135,
      252645135,
      0,
      238609294,
      238609294,
      0,
      226050910,
      226050910,
      0,
      214748364,
      214748364,
      0,
      204522252,
      204522252,
      0,
      195225786,
      195225786,
      0,
      186737708,
      186737708,
      0,
      178956970,
      178956970,
      0,
      171798691,
      171798691,
      0,
      165191049,
      165191049,
      0,
      159072862,
      159072862,
      0,
      153391689,
      153391689,
      0,
      148102320,
      148102320,
      0,
      143165576,
      143165576,
      0,
      138547332,
      138547332,
      0,
      Integer.MIN_VALUE,
      0,
      4,
      130150524,
      130150524,
      0,
      126322567,
      126322567,
      0,
      122713351,
      122713351,
      0,
      119304647,
      119304647,
      0,
      116080197,
      116080197,
      0,
      113025455,
      113025455,
      0,
      110127366,
      110127366,
      0,
      107374182,
      107374182,
      0,
      104755299,
      104755299,
      0,
      102261126,
      102261126,
      0,
      99882960,
      99882960,
      0,
      97612893,
      97612893,
      0,
      95443717,
      95443717,
      0,
      93368854,
      93368854,
      0,
      91382282,
      91382282,
      0,
      89478485,
      89478485,
      0,
      87652393,
      87652393,
      0,
      85899345,
      85899345,
      0,
      84215045,
      84215045,
      0,
      82595524,
      82595524,
      0,
      81037118,
      81037118,
      0,
      79536431,
      79536431,
      0,
      78090314,
      78090314,
      0,
      76695844,
      76695844,
      0,
      75350303,
      75350303,
      0,
      74051160,
      74051160,
      0,
      72796055,
      72796055,
      0,
      71582788,
      71582788,
      0,
      70409299,
      70409299,
      0,
      69273666,
      69273666,
      0,
      68174084,
      68174084,
      0,
      Integer.MIN_VALUE,
      0,
      5
   };
   private final long[] data;
   private final int bits;
   private final long mask;
   private final int size;
   private final int valuesPerLong;
   private final int divideMul;
   private final int divideAdd;
   private final int divideShift;

   @Override
   public int getSize() {
      return this.size;
   }

   @Override
   public int getAndSet(int arg0_mf22d8a039754fdeb, int arg1_mf22d8a039754fdeb) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_mf22d8a039754fdeb);
      Validate.inclusiveBetween(0L, this.mask, arg1_mf22d8a039754fdeb);
      int local3_1_mf22d8a039754fdeb = this.cellIndex(arg0_mf22d8a039754fdeb);
      long local4_2_mf22d8a039754fdeb = this.data[local3_1_mf22d8a039754fdeb];
      int local6_3_mf22d8a039754fdeb = (arg0_mf22d8a039754fdeb - local3_1_mf22d8a039754fdeb * this.valuesPerLong) * this.bits;
      int local7_4_mf22d8a039754fdeb = (int)(local4_2_mf22d8a039754fdeb >> local6_3_mf22d8a039754fdeb & this.mask);
      this.data[local3_1_mf22d8a039754fdeb] = local4_2_mf22d8a039754fdeb & ~(this.mask << local6_3_mf22d8a039754fdeb)
         | (arg1_mf22d8a039754fdeb & this.mask) << local6_3_mf22d8a039754fdeb;
      return local7_4_mf22d8a039754fdeb;
   }

   @Override
   public void unpack(int[] arg0_m2228448cc157de4d) {
      int local2_1_m2228448cc157de4d = this.data.length;
      int local3_2_m2228448cc157de4d = 0;

      for (int local4_3_m2228448cc157de4d = 0; local4_3_m2228448cc157de4d < local2_1_m2228448cc157de4d - 1; local4_3_m2228448cc157de4d++) {
         long local5_4_m2228448cc157de4d = this.data[local4_3_m2228448cc157de4d];

         for (int local7_5_m2228448cc157de4d = 0; local7_5_m2228448cc157de4d < this.valuesPerLong; local7_5_m2228448cc157de4d++) {
            arg0_m2228448cc157de4d[local3_2_m2228448cc157de4d + local7_5_m2228448cc157de4d] = (int)(local5_4_m2228448cc157de4d & this.mask);
            local5_4_m2228448cc157de4d >>= this.bits;
         }

         local3_2_m2228448cc157de4d += this.valuesPerLong;
      }

      int local4_9_m2228448cc157de4d = this.size - local3_2_m2228448cc157de4d;
      if (local4_9_m2228448cc157de4d > 0) {
         long local5_10_m2228448cc157de4d = this.data[local2_1_m2228448cc157de4d - 1];

         for (int local7_11_m2228448cc157de4d = 0; local7_11_m2228448cc157de4d < local4_9_m2228448cc157de4d; local7_11_m2228448cc157de4d++) {
            arg0_m2228448cc157de4d[local3_2_m2228448cc157de4d + local7_11_m2228448cc157de4d] = (int)(local5_10_m2228448cc157de4d & this.mask);
            local5_10_m2228448cc157de4d >>= this.bits;
         }
      }
   }

   @Override
   public int getBits() {
      return this.bits;
   }

   @Override
   public BitStorage copy() {
      return new SimpleBitStorage(this.bits, this.size, (long[])this.data.clone());
   }

   @Override
   public void getAll(IntConsumer arg0_m3e7a6038c3771a8a) {
      int local2_1_m3e7a6038c3771a8a = 0;

      for (long local6_3_m3e7a6038c3771a8a : this.data) {
         for (int local8_4_m3e7a6038c3771a8a = 0; local8_4_m3e7a6038c3771a8a < this.valuesPerLong; local8_4_m3e7a6038c3771a8a++) {
            arg0_m3e7a6038c3771a8a.accept((int)(local6_3_m3e7a6038c3771a8a & this.mask));
            local6_3_m3e7a6038c3771a8a >>= this.bits;
            if (++local2_1_m3e7a6038c3771a8a >= this.size) {
               return;
            }
         }
      }
   }

   public SimpleBitStorage(int arg0_m663a91ba83685cb1, int arg1_m663a91ba83685cb1, @Nullable long[] arg2_m663a91ba83685cb1) {
      Validate.inclusiveBetween(1L, 32L, arg0_m663a91ba83685cb1);
      this.size = arg1_m663a91ba83685cb1;
      this.bits = arg0_m663a91ba83685cb1;
      this.mask = (1L << arg0_m663a91ba83685cb1) - 1L;
      this.valuesPerLong = (char)(64 / arg0_m663a91ba83685cb1);
      int local4_1_m663a91ba83685cb1 = 3 * (this.valuesPerLong - 1);
      this.divideMul = MAGIC[local4_1_m663a91ba83685cb1 + 0];
      this.divideAdd = MAGIC[local4_1_m663a91ba83685cb1 + 1];
      this.divideShift = MAGIC[local4_1_m663a91ba83685cb1 + 2];
      int local5_2_m663a91ba83685cb1 = (arg1_m663a91ba83685cb1 + this.valuesPerLong - 1) / this.valuesPerLong;
      if (arg2_m663a91ba83685cb1 != null) {
         if (arg2_m663a91ba83685cb1.length != local5_2_m663a91ba83685cb1) {
            throw new SimpleBitStorage.InitializationException(
               "Invalid length given for storage, got: " + arg2_m663a91ba83685cb1.length + " but expected: " + local5_2_m663a91ba83685cb1
            );
         }

         this.data = arg2_m663a91ba83685cb1;
      } else {
         this.data = new long[local5_2_m663a91ba83685cb1];
      }
   }

   public SimpleBitStorage(int arg0_mbb8b02aa6321822e, int arg1_mbb8b02aa6321822e, int[] arg2_mbb8b02aa6321822e) {
      this(arg0_mbb8b02aa6321822e, arg1_mbb8b02aa6321822e);
      int local4_1_mbb8b02aa6321822e = 0;

      int local5_2_mbb8b02aa6321822e;
      for (local5_2_mbb8b02aa6321822e = 0;
         local5_2_mbb8b02aa6321822e <= arg1_mbb8b02aa6321822e - this.valuesPerLong;
         local5_2_mbb8b02aa6321822e += this.valuesPerLong
      ) {
         long local6_3_mbb8b02aa6321822e = 0L;

         for (int local8_4_mbb8b02aa6321822e = this.valuesPerLong - 1; local8_4_mbb8b02aa6321822e >= 0; local8_4_mbb8b02aa6321822e--) {
            local6_3_mbb8b02aa6321822e <<= arg0_mbb8b02aa6321822e;
            local6_3_mbb8b02aa6321822e |= arg2_mbb8b02aa6321822e[local5_2_mbb8b02aa6321822e + local8_4_mbb8b02aa6321822e] & this.mask;
         }

         this.data[local4_1_mbb8b02aa6321822e++] = local6_3_mbb8b02aa6321822e;
      }

      int local6_8_mbb8b02aa6321822e = arg1_mbb8b02aa6321822e - local5_2_mbb8b02aa6321822e;
      if (local6_8_mbb8b02aa6321822e > 0) {
         long local7_9_mbb8b02aa6321822e = 0L;

         for (int local9_10_mbb8b02aa6321822e = local6_8_mbb8b02aa6321822e - 1; local9_10_mbb8b02aa6321822e >= 0; local9_10_mbb8b02aa6321822e--) {
            local7_9_mbb8b02aa6321822e <<= arg0_mbb8b02aa6321822e;
            local7_9_mbb8b02aa6321822e |= arg2_mbb8b02aa6321822e[local5_2_mbb8b02aa6321822e + local9_10_mbb8b02aa6321822e] & this.mask;
         }

         this.data[local4_1_mbb8b02aa6321822e] = local7_9_mbb8b02aa6321822e;
      }
   }

   public SimpleBitStorage(int arg0_m85e65a26627262aa, int arg1_m85e65a26627262aa) {
      this(arg0_m85e65a26627262aa, arg1_m85e65a26627262aa, (long[])null);
   }

   @Override
   public void set(int arg0_m473cff039b5ab530, int arg1_m473cff039b5ab530) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m473cff039b5ab530);
      Validate.inclusiveBetween(0L, this.mask, arg1_m473cff039b5ab530);
      int local3_1_m473cff039b5ab530 = this.cellIndex(arg0_m473cff039b5ab530);
      long local4_2_m473cff039b5ab530 = this.data[local3_1_m473cff039b5ab530];
      int local6_3_m473cff039b5ab530 = (arg0_m473cff039b5ab530 - local3_1_m473cff039b5ab530 * this.valuesPerLong) * this.bits;
      this.data[local3_1_m473cff039b5ab530] = local4_2_m473cff039b5ab530 & ~(this.mask << local6_3_m473cff039b5ab530)
         | (arg1_m473cff039b5ab530 & this.mask) << local6_3_m473cff039b5ab530;
   }

   @Override
   public int get(int arg0_m36c4b59c883c999c) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m36c4b59c883c999c);
      int local2_1_m36c4b59c883c999c = this.cellIndex(arg0_m36c4b59c883c999c);
      long local3_2_m36c4b59c883c999c = this.data[local2_1_m36c4b59c883c999c];
      int local5_3_m36c4b59c883c999c = (arg0_m36c4b59c883c999c - local2_1_m36c4b59c883c999c * this.valuesPerLong) * this.bits;
      return (int)(local3_2_m36c4b59c883c999c >> local5_3_m36c4b59c883c999c & this.mask);
   }

   @Override
   public long[] getRaw() {
      return this.data;
   }

   private int cellIndex(int arg0_m0e6e2dc847a461ad) {
      long local2_1_m0e6e2dc847a461ad = Integer.toUnsignedLong(this.divideMul);
      long local4_2_m0e6e2dc847a461ad = Integer.toUnsignedLong(this.divideAdd);
      return (int)(arg0_m0e6e2dc847a461ad * local2_1_m0e6e2dc847a461ad + local4_2_m0e6e2dc847a461ad >> 32 >> this.divideShift);
   }

   public static class InitializationException extends RuntimeException {
      InitializationException(String var1) {
         super(var1);
      }
   }
}

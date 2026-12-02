package net.minecraft.util.datafix;

import net.minecraft.util.Mth;
import org.apache.commons.lang3.Validate;

public class PackedBitStorage {
   private static final int BIT_TO_LONG_SHIFT = 6;
   private final long[] data;
   private final int bits;
   private final long mask;
   private final int size;

   public PackedBitStorage(int arg0_m53f6d1687ce0b3fc, int arg1_m53f6d1687ce0b3fc) {
      this(arg0_m53f6d1687ce0b3fc, arg1_m53f6d1687ce0b3fc, new long[Mth.roundToward(arg1_m53f6d1687ce0b3fc * arg0_m53f6d1687ce0b3fc, 64) / 64]);
   }

   public PackedBitStorage(int arg0_maaec09e256ea47b0, int arg1_maaec09e256ea47b0, long[] arg2_maaec09e256ea47b0) {
      Validate.inclusiveBetween(1L, 32L, arg0_maaec09e256ea47b0);
      this.size = arg1_maaec09e256ea47b0;
      this.bits = arg0_maaec09e256ea47b0;
      this.data = arg2_maaec09e256ea47b0;
      this.mask = (1L << arg0_maaec09e256ea47b0) - 1L;
      int local4_1_maaec09e256ea47b0 = Mth.roundToward(arg1_maaec09e256ea47b0 * arg0_maaec09e256ea47b0, 64) / 64;
      if (arg2_maaec09e256ea47b0.length != local4_1_maaec09e256ea47b0) {
         throw new IllegalArgumentException(
            "Invalid length given for storage, got: " + arg2_maaec09e256ea47b0.length + " but expected: " + local4_1_maaec09e256ea47b0
         );
      }
   }

   public int getBits() {
      return this.bits;
   }

   public int get(int arg0_m07c7a7111238b92b) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m07c7a7111238b92b);
      int local2_1_m07c7a7111238b92b = arg0_m07c7a7111238b92b * this.bits;
      int local3_2_m07c7a7111238b92b = local2_1_m07c7a7111238b92b >> 6;
      int local4_3_m07c7a7111238b92b = (arg0_m07c7a7111238b92b + 1) * this.bits - 1 >> 6;
      int local5_4_m07c7a7111238b92b = local2_1_m07c7a7111238b92b ^ local3_2_m07c7a7111238b92b << 6;
      if (local3_2_m07c7a7111238b92b == local4_3_m07c7a7111238b92b) {
         return (int)(this.data[local3_2_m07c7a7111238b92b] >>> local5_4_m07c7a7111238b92b & this.mask);
      }

      int local6_6_m07c7a7111238b92b = 64 - local5_4_m07c7a7111238b92b;
      return (int)(
         (this.data[local3_2_m07c7a7111238b92b] >>> local5_4_m07c7a7111238b92b | this.data[local4_3_m07c7a7111238b92b] << local6_6_m07c7a7111238b92b)
            & this.mask
      );
   }

   public void set(int arg0_m069a3b4f02f3887b, int arg1_m069a3b4f02f3887b) {
      Validate.inclusiveBetween(0L, this.size - 1, arg0_m069a3b4f02f3887b);
      Validate.inclusiveBetween(0L, this.mask, arg1_m069a3b4f02f3887b);
      int local3_1_m069a3b4f02f3887b = arg0_m069a3b4f02f3887b * this.bits;
      int local4_2_m069a3b4f02f3887b = local3_1_m069a3b4f02f3887b >> 6;
      int local5_3_m069a3b4f02f3887b = (arg0_m069a3b4f02f3887b + 1) * this.bits - 1 >> 6;
      int local6_4_m069a3b4f02f3887b = local3_1_m069a3b4f02f3887b ^ local4_2_m069a3b4f02f3887b << 6;
      this.data[local4_2_m069a3b4f02f3887b] = this.data[local4_2_m069a3b4f02f3887b] & ~(this.mask << local6_4_m069a3b4f02f3887b)
         | (arg1_m069a3b4f02f3887b & this.mask) << local6_4_m069a3b4f02f3887b;
      if (local4_2_m069a3b4f02f3887b != local5_3_m069a3b4f02f3887b) {
         int local7_5_m069a3b4f02f3887b = 64 - local6_4_m069a3b4f02f3887b;
         int local8_6_m069a3b4f02f3887b = this.bits - local7_5_m069a3b4f02f3887b;
         this.data[local5_3_m069a3b4f02f3887b] = this.data[local5_3_m069a3b4f02f3887b] >>> local8_6_m069a3b4f02f3887b << local8_6_m069a3b4f02f3887b
            | (arg1_m069a3b4f02f3887b & this.mask) >> local7_5_m069a3b4f02f3887b;
      }
   }

   public long[] getRaw() {
      return this.data;
   }
}

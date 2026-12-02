package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;

public interface BitRandomSource extends RandomSource {
   float FLOAT_MULTIPLIER = 5.9604645E-8F;
   double DOUBLE_MULTIPLIER = 1.110223E-16F;

   @Override
   default int nextInt(int arg0_md81569378e993d67) {
      if (arg0_md81569378e993d67 <= 0) {
         throw new IllegalArgumentException("Bound must be positive");
      }

      if ((arg0_md81569378e993d67 & arg0_md81569378e993d67 - 1) == 0) {
         return (int)((long)arg0_md81569378e993d67 * this.next(31) >> 31);
      }

      int local2_3_md81569378e993d67;
      int local3_4_md81569378e993d67;
      do {
         local2_3_md81569378e993d67 = this.next(31);
         local3_4_md81569378e993d67 = local2_3_md81569378e993d67 % arg0_md81569378e993d67;
      } while (local2_3_md81569378e993d67 - local3_4_md81569378e993d67 + (arg0_md81569378e993d67 - 1) < 0);

      return local3_4_md81569378e993d67;
   }

   @Override
   default boolean nextBoolean() {
      return this.next(1) != 0;
   }

   @Override
   default long nextLong() {
      int local1_1_m933c9683e625b037 = this.next(32);
      int local2_2_m933c9683e625b037 = this.next(32);
      long local3_3_m933c9683e625b037 = (long)local1_1_m933c9683e625b037 << 32;
      return local3_3_m933c9683e625b037 + local2_2_m933c9683e625b037;
   }

   @Override
   default double nextDouble() {
      int local1_1_m122413aac4534a6e = this.next(26);
      int local2_2_m122413aac4534a6e = this.next(27);
      long local3_3_m122413aac4534a6e = ((long)local1_1_m122413aac4534a6e << 27) + local2_2_m122413aac4534a6e;
      return local3_3_m122413aac4534a6e * 1.110223E-16F;
   }

   @Override
   default int nextInt() {
      return this.next(32);
   }

   int next(int var1);

   @Override
   default float nextFloat() {
      return this.next(24) * 5.9604645E-8F;
   }
}

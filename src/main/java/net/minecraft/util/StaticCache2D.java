package net.minecraft.util;

import java.util.Locale;
import java.util.function.Consumer;

public class StaticCache2D<T> {
   private final int minX;
   private final int minZ;
   private final int sizeX;
   private final int sizeZ;
   private final Object[] cache;

   @Override
   public String toString() {
      return String.format(Locale.ROOT, "StaticCache2D[%d, %d, %d, %d]", this.minX, this.minZ, this.minX + this.sizeX, this.minZ + this.sizeZ);
   }

   public boolean contains(int arg0_m4d5096de66c200b2, int arg1_m4d5096de66c200b2) {
      int local3_1_m4d5096de66c200b2 = arg0_m4d5096de66c200b2 - this.minX;
      int local4_2_m4d5096de66c200b2 = arg1_m4d5096de66c200b2 - this.minZ;
      return local3_1_m4d5096de66c200b2 >= 0
         && local3_1_m4d5096de66c200b2 < this.sizeX
         && local4_2_m4d5096de66c200b2 >= 0
         && local4_2_m4d5096de66c200b2 < this.sizeZ;
   }

   public T get(int arg0_mcfe117a9c1a5d89d, int arg1_mcfe117a9c1a5d89d) {
      if (!this.contains(arg0_mcfe117a9c1a5d89d, arg1_mcfe117a9c1a5d89d)) {
         throw new IllegalArgumentException("Requested out of range value (" + arg0_mcfe117a9c1a5d89d + "," + arg1_mcfe117a9c1a5d89d + ") from " + this);
      } else {
         return (T)this.cache[this.getIndex(arg0_mcfe117a9c1a5d89d, arg1_mcfe117a9c1a5d89d)];
      }
   }

   public static <T> StaticCache2D<T> create(
      int arg0_m1d1b93a06077f83b, int arg1_m1d1b93a06077f83b, int arg2_m1d1b93a06077f83b, StaticCache2D.Initializer<T> arg3_m1d1b93a06077f83b
   ) {
      int local4_1_m1d1b93a06077f83b = arg0_m1d1b93a06077f83b - arg2_m1d1b93a06077f83b;
      int local5_2_m1d1b93a06077f83b = arg1_m1d1b93a06077f83b - arg2_m1d1b93a06077f83b;
      int local6_3_m1d1b93a06077f83b = 2 * arg2_m1d1b93a06077f83b + 1;
      return new StaticCache2D<>(
         local4_1_m1d1b93a06077f83b, local5_2_m1d1b93a06077f83b, local6_3_m1d1b93a06077f83b, local6_3_m1d1b93a06077f83b, arg3_m1d1b93a06077f83b
      );
   }

   private StaticCache2D(
      int arg0_m45339300473879b1,
      int arg1_m45339300473879b1,
      int arg2_m45339300473879b1,
      int arg3_m45339300473879b1,
      StaticCache2D.Initializer<T> arg4_m45339300473879b1
   ) {
      this.minX = arg0_m45339300473879b1;
      this.minZ = arg1_m45339300473879b1;
      this.sizeX = arg2_m45339300473879b1;
      this.sizeZ = arg3_m45339300473879b1;
      this.cache = new Object[this.sizeX * this.sizeZ];

      for (int local6_1_m45339300473879b1 = arg0_m45339300473879b1;
         local6_1_m45339300473879b1 < arg0_m45339300473879b1 + arg2_m45339300473879b1;
         local6_1_m45339300473879b1++
      ) {
         for (int local7_2_m45339300473879b1 = arg1_m45339300473879b1;
            local7_2_m45339300473879b1 < arg1_m45339300473879b1 + arg3_m45339300473879b1;
            local7_2_m45339300473879b1++
         ) {
            this.cache[this.getIndex(local6_1_m45339300473879b1, local7_2_m45339300473879b1)] = arg4_m45339300473879b1.get(
               local6_1_m45339300473879b1, local7_2_m45339300473879b1
            );
         }
      }
   }

   private int getIndex(int arg0_m020a4f2d363cb0a8, int arg1_m020a4f2d363cb0a8) {
      int local3_1_m020a4f2d363cb0a8 = arg0_m020a4f2d363cb0a8 - this.minX;
      int local4_2_m020a4f2d363cb0a8 = arg1_m020a4f2d363cb0a8 - this.minZ;
      return local3_1_m020a4f2d363cb0a8 * this.sizeZ + local4_2_m020a4f2d363cb0a8;
   }

   public void forEach(Consumer<T> arg0_m4ba1b48d4894751a) {
      for (Object local5_2_m4ba1b48d4894751a : this.cache) {
         arg0_m4ba1b48d4894751a.accept((T)local5_2_m4ba1b48d4894751a);
      }
   }

   @FunctionalInterface
   public interface Initializer<T> {
      T get(int var1, int var2);
   }
}

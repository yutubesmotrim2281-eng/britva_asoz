package net.minecraft.util;

import io.netty.util.internal.ThreadLocalRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import net.minecraft.world.level.levelgen.ThreadSafeLegacyRandomSource;

public interface RandomSource {
   @Deprecated
   double GAUSSIAN_SPREAD_FACTOR = 2.297;

   long nextLong();

   default int nextIntBetweenInclusive(int arg0_m81dd72d172a14d39, int arg1_m81dd72d172a14d39) {
      return this.nextInt(arg1_m81dd72d172a14d39 - arg0_m81dd72d172a14d39 + 1) + arg0_m81dd72d172a14d39;
   }

   PositionalRandomFactory forkPositional();

   static RandomSource createNewThreadLocalInstance() {
      return new SingleThreadedRandomSource(ThreadLocalRandom.current().nextLong());
   }

   static RandomSource create() {
      return create(RandomSupport.generateUniqueSeed());
   }

   int nextInt();

   int nextInt(int var1);

   default int nextInt(int arg0_mda915a5d3b6e1122, int arg1_mda915a5d3b6e1122) {
      if (arg0_mda915a5d3b6e1122 >= arg1_mda915a5d3b6e1122) {
         throw new IllegalArgumentException("bound - origin is non positive");
      } else {
         return arg0_mda915a5d3b6e1122 + this.nextInt(arg1_mda915a5d3b6e1122 - arg0_mda915a5d3b6e1122);
      }
   }

   RandomSource fork();

   default float triangle(float arg0_m61107539807596fe, float arg1_m61107539807596fe) {
      return arg0_m61107539807596fe + arg1_m61107539807596fe * (this.nextFloat() - this.nextFloat());
   }

   static RandomSource create(long arg0_m03ee2c88c0abb62d) {
      return new LegacyRandomSource(arg0_m03ee2c88c0abb62d);
   }

   double nextGaussian();

   void setSeed(long var1);

   @Deprecated
   static RandomSource createThreadSafe() {
      return new ThreadSafeLegacyRandomSource(RandomSupport.generateUniqueSeed());
   }

   default double triangle(double arg0_madd4697c57e3e2c7, double arg1_madd4697c57e3e2c7) {
      return arg0_madd4697c57e3e2c7 + arg1_madd4697c57e3e2c7 * (this.nextDouble() - this.nextDouble());
   }

   boolean nextBoolean();

   default void consumeCount(int arg0_md7603c5954dd2843) {
      for (int local2_1_md7603c5954dd2843 = 0; local2_1_md7603c5954dd2843 < arg0_md7603c5954dd2843; local2_1_md7603c5954dd2843++) {
         this.nextInt();
      }
   }

   double nextDouble();

   float nextFloat();
}

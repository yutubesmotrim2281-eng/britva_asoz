package net.minecraft.world.level.levelgen;

import java.util.function.LongFunction;
import net.minecraft.util.RandomSource;

public class WorldgenRandom extends LegacyRandomSource {
   private final RandomSource randomSource;
   private int count;

   public long setDecorationSeed(long arg0_m6dc9d7755eedbd6a, int arg1_m6dc9d7755eedbd6a, int arg2_m6dc9d7755eedbd6a) {
      this.setSeed(arg0_m6dc9d7755eedbd6a);
      long local5_1_m6dc9d7755eedbd6a = this.nextLong() | 1L;
      long local7_2_m6dc9d7755eedbd6a = this.nextLong() | 1L;
      long local9_3_m6dc9d7755eedbd6a = arg1_m6dc9d7755eedbd6a * local5_1_m6dc9d7755eedbd6a + arg2_m6dc9d7755eedbd6a * local7_2_m6dc9d7755eedbd6a
         ^ arg0_m6dc9d7755eedbd6a;
      this.setSeed(local9_3_m6dc9d7755eedbd6a);
      return local9_3_m6dc9d7755eedbd6a;
   }

   @Override
   public int next(int arg0_m31a71cecefd18749) {
      this.count++;
      return this.randomSource instanceof LegacyRandomSource local2_1_m31a71cecefd18749
         ? local2_1_m31a71cecefd18749.next(arg0_m31a71cecefd18749)
         : (int)(this.randomSource.nextLong() >>> 64 - arg0_m31a71cecefd18749);
   }

   @Override
   public synchronized void setSeed(long arg0_mfcc54fbdae2bfcec) {
      if (this.randomSource != null) {
         this.randomSource.setSeed(arg0_mfcc54fbdae2bfcec);
      }
   }

   @Override
   public RandomSource fork() {
      return this.randomSource.fork();
   }

   @Override
   public PositionalRandomFactory forkPositional() {
      return this.randomSource.forkPositional();
   }

   public WorldgenRandom(RandomSource arg0_m6234704b49d4ba0b) {
      super(0L);
      this.randomSource = arg0_m6234704b49d4ba0b;
   }

   public static RandomSource seedSlimeChunk(int arg0_md9d91b4e624fe60c, int arg1_md9d91b4e624fe60c, long arg2_md9d91b4e624fe60c, long arg3_md9d91b4e624fe60c) {
      return RandomSource.create(
         arg2_md9d91b4e624fe60c
               + arg0_md9d91b4e624fe60c * arg0_md9d91b4e624fe60c * 4987142
               + arg0_md9d91b4e624fe60c * 5947611
               + arg1_md9d91b4e624fe60c * arg1_md9d91b4e624fe60c * 4392871L
               + arg1_md9d91b4e624fe60c * 389711
            ^ arg3_md9d91b4e624fe60c
      );
   }

   public int getCount() {
      return this.count;
   }

   public void setFeatureSeed(long arg0_mbfaeac9d3f15835f, int arg1_mbfaeac9d3f15835f, int arg2_mbfaeac9d3f15835f) {
      long local5_1_mbfaeac9d3f15835f = arg0_mbfaeac9d3f15835f + arg1_mbfaeac9d3f15835f + 10000 * arg2_mbfaeac9d3f15835f;
      this.setSeed(local5_1_mbfaeac9d3f15835f);
   }

   public void setLargeFeatureWithSalt(long arg0_m053402e9a20daaf1, int arg1_m053402e9a20daaf1, int arg2_m053402e9a20daaf1, int arg3_m053402e9a20daaf1) {
      long local6_1_m053402e9a20daaf1 = arg1_m053402e9a20daaf1 * 341873128712L
         + arg2_m053402e9a20daaf1 * 132897987541L
         + arg0_m053402e9a20daaf1
         + arg3_m053402e9a20daaf1;
      this.setSeed(local6_1_m053402e9a20daaf1);
   }

   public void setLargeFeatureSeed(long arg0_mff83773d883c7fb0, int arg1_mff83773d883c7fb0, int arg2_mff83773d883c7fb0) {
      this.setSeed(arg0_mff83773d883c7fb0);
      long local5_1_mff83773d883c7fb0 = this.nextLong();
      long local7_2_mff83773d883c7fb0 = this.nextLong();
      long local9_3_mff83773d883c7fb0 = arg1_mff83773d883c7fb0 * local5_1_mff83773d883c7fb0
         ^ arg2_mff83773d883c7fb0 * local7_2_mff83773d883c7fb0
         ^ arg0_mff83773d883c7fb0;
      this.setSeed(local9_3_mff83773d883c7fb0);
   }

   public enum Algorithm {
      LEGACY(LegacyRandomSource::new),
      XOROSHIRO(XoroshiroRandomSource::new);

      private final LongFunction<RandomSource> constructor;

      Algorithm(LongFunction<RandomSource> arg2_m94e3eed853fcb751) {
         this.constructor = arg2_m94e3eed853fcb751;
      }

      public RandomSource newInstance(long arg0_m28155eeb889ad9b0) {
         return this.constructor.apply(arg0_m28155eeb889ad9b0);
      }
   }
}

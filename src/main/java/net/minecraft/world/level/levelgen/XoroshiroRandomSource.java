package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class XoroshiroRandomSource implements RandomSource {
   private static final float FLOAT_UNIT = 5.9604645E-8F;
   private static final double DOUBLE_UNIT = 1.110223E-16F;
   public static final Codec<XoroshiroRandomSource> CODEC = Xoroshiro128PlusPlus.CODEC
      .xmap(arg0_m0d3b596b2c999b10 -> new XoroshiroRandomSource(arg0_m0d3b596b2c999b10), arg0_m576f769426682533 -> arg0_m576f769426682533.randomNumberGenerator);
   private Xoroshiro128PlusPlus randomNumberGenerator;
   private final MarsagliaPolarGaussian gaussianSource = new MarsagliaPolarGaussian(this);

   @Override
   public int nextInt() {
      return (int)this.randomNumberGenerator.nextLong();
   }

   public XoroshiroRandomSource(long arg0_m40d5d037268d6d20) {
      this.randomNumberGenerator = new Xoroshiro128PlusPlus(RandomSupport.upgradeSeedTo128bit(arg0_m40d5d037268d6d20));
   }

   @Override
   public long nextLong() {
      return this.randomNumberGenerator.nextLong();
   }

   @Override
   public boolean nextBoolean() {
      return (this.randomNumberGenerator.nextLong() & 1L) != 0L;
   }

   private long nextBits(int arg0_m3a7f7010b68bf219) {
      return this.randomNumberGenerator.nextLong() >>> 64 - arg0_m3a7f7010b68bf219;
   }

   @Override
   public void setSeed(long arg0_m8f1046b0ec83a205) {
      this.randomNumberGenerator = new Xoroshiro128PlusPlus(RandomSupport.upgradeSeedTo128bit(arg0_m8f1046b0ec83a205));
      this.gaussianSource.reset();
   }

   @Override
   public PositionalRandomFactory forkPositional() {
      return new XoroshiroRandomSource.XoroshiroPositionalRandomFactory(this.randomNumberGenerator.nextLong(), this.randomNumberGenerator.nextLong());
   }

   public XoroshiroRandomSource(RandomSupport.Seed128bit arg0_m2678ef337043b4aa) {
      this.randomNumberGenerator = new Xoroshiro128PlusPlus(arg0_m2678ef337043b4aa);
   }

   private XoroshiroRandomSource(Xoroshiro128PlusPlus arg0_m27a84c7f4164ef9c) {
      this.randomNumberGenerator = arg0_m27a84c7f4164ef9c;
   }

   @Override
   public float nextFloat() {
      return (float)this.nextBits(24) * 5.9604645E-8F;
   }

   @Override
   public int nextInt(int arg0_m231a84fb80d62e2f) {
      if (arg0_m231a84fb80d62e2f <= 0) {
         throw new IllegalArgumentException("Bound must be positive");
      }

      long local2_2_m231a84fb80d62e2f = Integer.toUnsignedLong(this.nextInt());
      long local4_3_m231a84fb80d62e2f = local2_2_m231a84fb80d62e2f * arg0_m231a84fb80d62e2f;
      long local6_4_m231a84fb80d62e2f = local4_3_m231a84fb80d62e2f & 4294967295L;
      if (local6_4_m231a84fb80d62e2f < arg0_m231a84fb80d62e2f) {
         for (int local8_5_m231a84fb80d62e2f = Integer.remainderUnsigned(~arg0_m231a84fb80d62e2f + 1, arg0_m231a84fb80d62e2f);
            local6_4_m231a84fb80d62e2f < local8_5_m231a84fb80d62e2f;
            local6_4_m231a84fb80d62e2f = local4_3_m231a84fb80d62e2f & 4294967295L
         ) {
            local2_2_m231a84fb80d62e2f = Integer.toUnsignedLong(this.nextInt());
            local4_3_m231a84fb80d62e2f = local2_2_m231a84fb80d62e2f * arg0_m231a84fb80d62e2f;
         }
      }

      long local8_7_m231a84fb80d62e2f = local4_3_m231a84fb80d62e2f >> 32;
      return (int)local8_7_m231a84fb80d62e2f;
   }

   public XoroshiroRandomSource(long arg0_m37548b1082cbde33, long arg1_m37548b1082cbde33) {
      this.randomNumberGenerator = new Xoroshiro128PlusPlus(arg0_m37548b1082cbde33, arg1_m37548b1082cbde33);
   }

   @Override
   public void consumeCount(int arg0_ma23b1e8f959f3b52) {
      for (int local2_1_ma23b1e8f959f3b52 = 0; local2_1_ma23b1e8f959f3b52 < arg0_ma23b1e8f959f3b52; local2_1_ma23b1e8f959f3b52++) {
         this.randomNumberGenerator.nextLong();
      }
   }

   @Override
   public double nextDouble() {
      return this.nextBits(53) * 1.110223E-16F;
   }

   @Override
   public RandomSource fork() {
      return new XoroshiroRandomSource(this.randomNumberGenerator.nextLong(), this.randomNumberGenerator.nextLong());
   }

   @Override
   public double nextGaussian() {
      return this.gaussianSource.nextGaussian();
   }

   public static class XoroshiroPositionalRandomFactory implements PositionalRandomFactory {
      private final long seedLo;
      private final long seedHi;

      @Override
      public RandomSource fromSeed(long arg0_md7491b80ab34796c) {
         return new XoroshiroRandomSource(arg0_md7491b80ab34796c ^ this.seedLo, arg0_md7491b80ab34796c ^ this.seedHi);
      }

      public XoroshiroPositionalRandomFactory(long arg0_m647b09377480b0c1, long arg1_m647b09377480b0c1) {
         this.seedLo = arg0_m647b09377480b0c1;
         this.seedHi = arg1_m647b09377480b0c1;
      }

      @Override
      public RandomSource fromHashOf(String arg0_m1edd699b03d7efcd) {
         RandomSupport.Seed128bit local2_1_m1edd699b03d7efcd = RandomSupport.seedFromHashOf(arg0_m1edd699b03d7efcd);
         return new XoroshiroRandomSource(local2_1_m1edd699b03d7efcd.xor(this.seedLo, this.seedHi));
      }

      @Override
      public RandomSource at(int arg0_m9285204a7ff849a5, int arg1_m9285204a7ff849a5, int arg2_m9285204a7ff849a5) {
         long local4_1_m9285204a7ff849a5 = Mth.getSeed(arg0_m9285204a7ff849a5, arg1_m9285204a7ff849a5, arg2_m9285204a7ff849a5);
         long local6_2_m9285204a7ff849a5 = local4_1_m9285204a7ff849a5 ^ this.seedLo;
         return new XoroshiroRandomSource(local6_2_m9285204a7ff849a5, this.seedHi);
      }

      @VisibleForTesting
      @Override
      public void parityConfigString(StringBuilder arg0_ma5ee231f9eab3e34) {
         arg0_ma5ee231f9eab3e34.append("seedLo: ").append(this.seedLo).append(", seedHi: ").append(this.seedHi);
      }
   }
}

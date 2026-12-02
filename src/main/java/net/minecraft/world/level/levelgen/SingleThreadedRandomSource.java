package net.minecraft.world.level.levelgen;

import net.minecraft.util.RandomSource;

public class SingleThreadedRandomSource implements BitRandomSource {
   private static final int MODULUS_BITS = 48;
   private static final long MODULUS_MASK = 281474976710655L;
   private static final long MULTIPLIER = 25214903917L;
   private static final long INCREMENT = 11L;
   private long seed;
   private final MarsagliaPolarGaussian gaussianSource = new MarsagliaPolarGaussian(this);

   @Override
   public double nextGaussian() {
      return this.gaussianSource.nextGaussian();
   }

   @Override
   public PositionalRandomFactory forkPositional() {
      return new LegacyRandomSource.LegacyPositionalRandomFactory(this.nextLong());
   }

   @Override
   public RandomSource fork() {
      return new SingleThreadedRandomSource(this.nextLong());
   }

   @Override
   public int next(int arg0_m9c64fd1fac1efd1a) {
      long local2_1_m9c64fd1fac1efd1a = this.seed * 25214903917L + 11L & 281474976710655L;
      this.seed = local2_1_m9c64fd1fac1efd1a;
      return (int)(local2_1_m9c64fd1fac1efd1a >> 48 - arg0_m9c64fd1fac1efd1a);
   }

   public SingleThreadedRandomSource(long arg0_mf26aff80e16c2010) {
      this.setSeed(arg0_mf26aff80e16c2010);
   }

   @Override
   public void setSeed(long arg0_m6144219a6b617aa7) {
      this.seed = (arg0_m6144219a6b617aa7 ^ 25214903917L) & 281474976710655L;
      this.gaussianSource.reset();
   }
}

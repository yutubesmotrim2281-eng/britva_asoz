package net.minecraft.world.level.levelgen;

import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.util.RandomSource;

@Deprecated
public class ThreadSafeLegacyRandomSource implements BitRandomSource {
   private static final int MODULUS_BITS = 48;
   private static final long MODULUS_MASK = 281474976710655L;
   private static final long MULTIPLIER = 25214903917L;
   private static final long INCREMENT = 11L;
   private final AtomicLong seed = new AtomicLong();
   private final MarsagliaPolarGaussian gaussianSource = new MarsagliaPolarGaussian(this);

   @Override
   public double nextGaussian() {
      return this.gaussianSource.nextGaussian();
   }

   @Override
   public RandomSource fork() {
      return new ThreadSafeLegacyRandomSource(this.nextLong());
   }

   @Override
   public void setSeed(long arg0_mc38cf70ea3faaa92) {
      this.seed.set((arg0_mc38cf70ea3faaa92 ^ 25214903917L) & 281474976710655L);
   }

   @Override
   public int next(int arg0_m84d32dacb3d70da3) {
      long local2_1_m84d32dacb3d70da3;
      long local4_2_m84d32dacb3d70da3;
      do {
         local2_1_m84d32dacb3d70da3 = this.seed.get();
         local4_2_m84d32dacb3d70da3 = local2_1_m84d32dacb3d70da3 * 25214903917L + 11L & 281474976710655L;
      } while (!this.seed.compareAndSet(local2_1_m84d32dacb3d70da3, local4_2_m84d32dacb3d70da3));

      return (int)(local4_2_m84d32dacb3d70da3 >>> 48 - arg0_m84d32dacb3d70da3);
   }

   @Override
   public PositionalRandomFactory forkPositional() {
      return new LegacyRandomSource.LegacyPositionalRandomFactory(this.nextLong());
   }

   public ThreadSafeLegacyRandomSource(long arg0_me5e32621d3dff6c6) {
      this.setSeed(arg0_me5e32621d3dff6c6);
   }
}

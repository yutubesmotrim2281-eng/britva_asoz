package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.ThreadingDetector;

public class LegacyRandomSource implements BitRandomSource {
   private static final int MODULUS_BITS = 48;
   private static final long MODULUS_MASK = 281474976710655L;
   private static final long MULTIPLIER = 25214903917L;
   private static final long INCREMENT = 11L;
   private final AtomicLong seed = new AtomicLong();
   private final MarsagliaPolarGaussian gaussianSource = new MarsagliaPolarGaussian(this);

   @Override
   public PositionalRandomFactory forkPositional() {
      return new LegacyRandomSource.LegacyPositionalRandomFactory(this.nextLong());
   }

   @Override
   public void setSeed(long arg0_m52373207a928b871) {
      if (!this.seed.compareAndSet(this.seed.get(), (arg0_m52373207a928b871 ^ 25214903917L) & 281474976710655L)) {
         throw ThreadingDetector.makeThreadingException("LegacyRandomSource", null);
      }

      this.gaussianSource.reset();
   }

   @Override
   public double nextGaussian() {
      return this.gaussianSource.nextGaussian();
   }

   @Override
   public int next(int arg0_mfe76fc60518ff3a2) {
      long local2_1_mfe76fc60518ff3a2 = this.seed.get();
      long local4_2_mfe76fc60518ff3a2 = local2_1_mfe76fc60518ff3a2 * 25214903917L + 11L & 281474976710655L;
      if (!this.seed.compareAndSet(local2_1_mfe76fc60518ff3a2, local4_2_mfe76fc60518ff3a2)) {
         throw ThreadingDetector.makeThreadingException("LegacyRandomSource", null);
      } else {
         return (int)(local4_2_mfe76fc60518ff3a2 >> 48 - arg0_mfe76fc60518ff3a2);
      }
   }

   public LegacyRandomSource(long arg0_mf0897bbadad0a74e) {
      this.setSeed(arg0_mf0897bbadad0a74e);
   }

   @Override
   public RandomSource fork() {
      return new LegacyRandomSource(this.nextLong());
   }

   public static class LegacyPositionalRandomFactory implements PositionalRandomFactory {
      private final long seed;

      @Override
      public RandomSource fromHashOf(String arg0_m38afae1ee58fa33e) {
         int local2_1_m38afae1ee58fa33e = arg0_m38afae1ee58fa33e.hashCode();
         return new LegacyRandomSource(local2_1_m38afae1ee58fa33e ^ this.seed);
      }

      @VisibleForTesting
      @Override
      public void parityConfigString(StringBuilder arg0_m40aedfc592495ddb) {
         arg0_m40aedfc592495ddb.append("LegacyPositionalRandomFactory{").append(this.seed).append("}");
      }

      public LegacyPositionalRandomFactory(long arg0_me7ce757635dd3da0) {
         this.seed = arg0_me7ce757635dd3da0;
      }

      @Override
      public RandomSource fromSeed(long arg0_me7d7ccf2637d9d5c) {
         return new LegacyRandomSource(arg0_me7d7ccf2637d9d5c);
      }

      @Override
      public RandomSource at(int arg0_mf4779ea4e65328b9, int arg1_mf4779ea4e65328b9, int arg2_mf4779ea4e65328b9) {
         long local4_1_mf4779ea4e65328b9 = Mth.getSeed(arg0_mf4779ea4e65328b9, arg1_mf4779ea4e65328b9, arg2_mf4779ea4e65328b9);
         long local6_2_mf4779ea4e65328b9 = local4_1_mf4779ea4e65328b9 ^ this.seed;
         return new LegacyRandomSource(local6_2_mf4779ea4e65328b9);
      }
   }
}

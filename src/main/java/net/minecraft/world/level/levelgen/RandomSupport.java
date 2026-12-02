package net.minecraft.world.level.levelgen;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.base.Charsets;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import com.google.common.primitives.Longs;
import java.util.concurrent.atomic.AtomicLong;

public final class RandomSupport {
   public static final long GOLDEN_RATIO_64 = -7046029254386353131L;
   public static final long SILVER_RATIO_64 = 7640891576956012809L;
   private static final HashFunction MD5_128 = Hashing.md5();
   private static final AtomicLong SEED_UNIQUIFIER = new AtomicLong(8682522807148012L);

   public static RandomSupport.Seed128bit seedFromHashOf(String arg0_m3538692bdca474c5) {
      byte[] local1_1_m3538692bdca474c5 = MD5_128.hashString(arg0_m3538692bdca474c5, Charsets.UTF_8).asBytes();
      long local2_2_m3538692bdca474c5 = Longs.fromBytes(
         local1_1_m3538692bdca474c5[0],
         local1_1_m3538692bdca474c5[1],
         local1_1_m3538692bdca474c5[2],
         local1_1_m3538692bdca474c5[3],
         local1_1_m3538692bdca474c5[4],
         local1_1_m3538692bdca474c5[5],
         local1_1_m3538692bdca474c5[6],
         local1_1_m3538692bdca474c5[7]
      );
      long local4_3_m3538692bdca474c5 = Longs.fromBytes(
         local1_1_m3538692bdca474c5[8],
         local1_1_m3538692bdca474c5[9],
         local1_1_m3538692bdca474c5[10],
         local1_1_m3538692bdca474c5[11],
         local1_1_m3538692bdca474c5[12],
         local1_1_m3538692bdca474c5[13],
         local1_1_m3538692bdca474c5[14],
         local1_1_m3538692bdca474c5[15]
      );
      return new RandomSupport.Seed128bit(local2_2_m3538692bdca474c5, local4_3_m3538692bdca474c5);
   }

   public static RandomSupport.Seed128bit upgradeSeedTo128bitUnmixed(long arg0_m3283d7f073e6bfb3) {
      long local2_1_m3283d7f073e6bfb3 = arg0_m3283d7f073e6bfb3 ^ 7640891576956012809L;
      long local4_2_m3283d7f073e6bfb3 = local2_1_m3283d7f073e6bfb3 + -7046029254386353131L;
      return new RandomSupport.Seed128bit(local2_1_m3283d7f073e6bfb3, local4_2_m3283d7f073e6bfb3);
   }

   @VisibleForTesting
   public static long mixStafford13(long arg0_m83526dbcf939959c) {
      arg0_m83526dbcf939959c = (arg0_m83526dbcf939959c ^ arg0_m83526dbcf939959c >>> 30) * -4658895280553007687L;
      arg0_m83526dbcf939959c = (arg0_m83526dbcf939959c ^ arg0_m83526dbcf939959c >>> 27) * -7723592293110705685L;
      return arg0_m83526dbcf939959c ^ arg0_m83526dbcf939959c >>> 31;
   }

   public static long generateUniqueSeed() {
      return SEED_UNIQUIFIER.updateAndGet(arg0_m7928843d248d88a4 -> arg0_m7928843d248d88a4 * 1181783497276652981L) ^ System.nanoTime();
   }

   public static RandomSupport.Seed128bit upgradeSeedTo128bit(long arg0_m7a7bb07d0491d303) {
      return upgradeSeedTo128bitUnmixed(arg0_m7a7bb07d0491d303).mixed();
   }

   public record Seed128bit(long seedLo, long seedHi) {
      public RandomSupport.Seed128bit xor(RandomSupport.Seed128bit arg0_ma26d4390e9062be6) {
         return this.xor(arg0_ma26d4390e9062be6.seedLo, arg0_ma26d4390e9062be6.seedHi);
      }

      public RandomSupport.Seed128bit mixed() {
         return new RandomSupport.Seed128bit(RandomSupport.mixStafford13(this.seedLo), RandomSupport.mixStafford13(this.seedHi));
      }

      public RandomSupport.Seed128bit xor(long arg0_m00f1bb55f7640b03, long arg1_m00f1bb55f7640b03) {
         return new RandomSupport.Seed128bit(this.seedLo ^ arg0_m00f1bb55f7640b03, this.seedHi ^ arg1_m00f1bb55f7640b03);
      }
   }
}

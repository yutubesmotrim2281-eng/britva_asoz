package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import java.util.stream.LongStream;
import net.minecraft.Util;

public class Xoroshiro128PlusPlus {
   private long seedLo;
   private long seedHi;
   public static final Codec<Xoroshiro128PlusPlus> CODEC = Codec.LONG_STREAM
      .comapFlatMap(
         arg0_ma78450fa10bd74ed -> Util.fixedSize(arg0_ma78450fa10bd74ed, 2)
            .map(arg0_ma55cdab7216d4a0e -> new Xoroshiro128PlusPlus(arg0_ma55cdab7216d4a0e[0], arg0_ma55cdab7216d4a0e[1])),
         arg0_m8a14d663ba16d6c7 -> LongStream.of(arg0_m8a14d663ba16d6c7.seedLo, arg0_m8a14d663ba16d6c7.seedHi)
      );

   public long nextLong() {
      long local1_1_m4b17c4123eb4c628 = this.seedLo;
      long local3_2_m4b17c4123eb4c628 = this.seedHi;
      long local5_3_m4b17c4123eb4c628 = Long.rotateLeft(local1_1_m4b17c4123eb4c628 + local3_2_m4b17c4123eb4c628, 17) + local1_1_m4b17c4123eb4c628;
      local3_2_m4b17c4123eb4c628 ^= local1_1_m4b17c4123eb4c628;
      this.seedLo = Long.rotateLeft(local1_1_m4b17c4123eb4c628, 49) ^ local3_2_m4b17c4123eb4c628 ^ local3_2_m4b17c4123eb4c628 << 21;
      this.seedHi = Long.rotateLeft(local3_2_m4b17c4123eb4c628, 28);
      return local5_3_m4b17c4123eb4c628;
   }

   public Xoroshiro128PlusPlus(long arg0_mf7ae327c2b397d2f, long arg1_mf7ae327c2b397d2f) {
      this.seedLo = arg0_mf7ae327c2b397d2f;
      this.seedHi = arg1_mf7ae327c2b397d2f;
      if ((this.seedLo | this.seedHi) == 0L) {
         this.seedLo = -7046029254386353131L;
         this.seedHi = 7640891576956012809L;
      }
   }

   public Xoroshiro128PlusPlus(RandomSupport.Seed128bit arg0_m412055c4fbeb2807) {
      this(arg0_m412055c4fbeb2807.seedLo(), arg0_m412055c4fbeb2807.seedHi());
   }
}

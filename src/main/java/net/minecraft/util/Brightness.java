package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record Brightness(int block, int sky) {
   public static final Codec<Integer> LIGHT_VALUE_CODEC = ExtraCodecs.intRange(0, 15);
   public static final Codec<Brightness> CODEC = RecordCodecBuilder.create(
      arg0_me5592bf510915969 -> arg0_me5592bf510915969.group(
            LIGHT_VALUE_CODEC.fieldOf("block").forGetter(Brightness::block), LIGHT_VALUE_CODEC.fieldOf("sky").forGetter(Brightness::sky)
         )
         .apply(arg0_me5592bf510915969, Brightness::new)
   );
   public static Brightness FULL_BRIGHT = new Brightness(15, 15);

   public int pack() {
      return this.block << 4 | this.sky << 20;
   }

   public static Brightness unpack(int arg0_mba693048cb5d557d) {
      int local1_1_mba693048cb5d557d = arg0_mba693048cb5d557d >> 4 & 65535;
      int local2_2_mba693048cb5d557d = arg0_mba693048cb5d557d >> 20 & 65535;
      return new Brightness(local1_1_mba693048cb5d557d, local2_2_mba693048cb5d557d);
   }
}

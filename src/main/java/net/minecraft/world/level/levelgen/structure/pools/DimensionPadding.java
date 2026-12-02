package net.minecraft.world.level.levelgen.structure.pools;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;

public record DimensionPadding(int bottom, int top) {
   private static final Codec<DimensionPadding> RECORD_CODEC = RecordCodecBuilder.create(
      arg0_m15c8a61e12b3ad04 -> arg0_m15c8a61e12b3ad04.group(
            ExtraCodecs.NON_NEGATIVE_INT.lenientOptionalFieldOf("bottom", 0).forGetter(arg0_m263dbbc61164b78c -> arg0_m263dbbc61164b78c.bottom),
            ExtraCodecs.NON_NEGATIVE_INT.lenientOptionalFieldOf("top", 0).forGetter(arg0_ma55b86d6ab1e6fb0 -> arg0_ma55b86d6ab1e6fb0.top)
         )
         .apply(arg0_m15c8a61e12b3ad04, DimensionPadding::new)
   );
   public static final Codec<DimensionPadding> CODEC = Codec.either(ExtraCodecs.NON_NEGATIVE_INT, RECORD_CODEC)
      .xmap(
         arg0_m299abaaf9d33ad63 -> arg0_m299abaaf9d33ad63.map(DimensionPadding::new, Function.identity()),
         arg0_m0b9655b0c06f9e48 -> arg0_m0b9655b0c06f9e48.hasEqualTopAndBottom()
            ? Either.left(arg0_m0b9655b0c06f9e48.bottom)
            : Either.right(arg0_m0b9655b0c06f9e48)
      );
   public static final DimensionPadding ZERO = new DimensionPadding(0);

   public boolean hasEqualTopAndBottom() {
      return this.top == this.bottom;
   }

   public DimensionPadding(int arg0_m84084799dbe770cf) {
      this(arg0_m84084799dbe770cf, arg0_m84084799dbe770cf);
   }
}

package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

public record DistancePredicate(
   MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z, MinMaxBounds.Doubles horizontal, MinMaxBounds.Doubles absolute
) {
   public static final Codec<DistancePredicate> CODEC = RecordCodecBuilder.create(
      arg0_md9e00ec447e911ee -> arg0_md9e00ec447e911ee.group(
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("x", MinMaxBounds.Doubles.ANY).forGetter(DistancePredicate::x),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("y", MinMaxBounds.Doubles.ANY).forGetter(DistancePredicate::y),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("z", MinMaxBounds.Doubles.ANY).forGetter(DistancePredicate::z),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("horizontal", MinMaxBounds.Doubles.ANY).forGetter(DistancePredicate::horizontal),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("absolute", MinMaxBounds.Doubles.ANY).forGetter(DistancePredicate::absolute)
         )
         .apply(arg0_md9e00ec447e911ee, DistancePredicate::new)
   );

   public static DistancePredicate absolute(MinMaxBounds.Doubles arg0_m9ed8bf0a1bfe4fa8) {
      return new DistancePredicate(
         MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY, arg0_m9ed8bf0a1bfe4fa8
      );
   }

   public boolean matches(
      double arg0_m6bfc928a7ffd6820,
      double arg1_m6bfc928a7ffd6820,
      double arg2_m6bfc928a7ffd6820,
      double arg3_m6bfc928a7ffd6820,
      double arg4_m6bfc928a7ffd6820,
      double arg5_m6bfc928a7ffd6820
   ) {
      float local13_1_m6bfc928a7ffd6820 = (float)(arg0_m6bfc928a7ffd6820 - arg3_m6bfc928a7ffd6820);
      float local14_2_m6bfc928a7ffd6820 = (float)(arg1_m6bfc928a7ffd6820 - arg4_m6bfc928a7ffd6820);
      float local15_3_m6bfc928a7ffd6820 = (float)(arg2_m6bfc928a7ffd6820 - arg5_m6bfc928a7ffd6820);
      if (this.x.matches(Mth.abs(local13_1_m6bfc928a7ffd6820))
         && this.y.matches(Mth.abs(local14_2_m6bfc928a7ffd6820))
         && this.z.matches(Mth.abs(local15_3_m6bfc928a7ffd6820))) {
         return !this.horizontal
               .matchesSqr(local13_1_m6bfc928a7ffd6820 * local13_1_m6bfc928a7ffd6820 + local15_3_m6bfc928a7ffd6820 * local15_3_m6bfc928a7ffd6820)
            ? false
            : this.absolute
               .matchesSqr(
                  local13_1_m6bfc928a7ffd6820 * local13_1_m6bfc928a7ffd6820
                     + local14_2_m6bfc928a7ffd6820 * local14_2_m6bfc928a7ffd6820
                     + local15_3_m6bfc928a7ffd6820 * local15_3_m6bfc928a7ffd6820
               );
      } else {
         return false;
      }
   }

   public static DistancePredicate vertical(MinMaxBounds.Doubles arg0_m3e181992dc580024) {
      return new DistancePredicate(
         MinMaxBounds.Doubles.ANY, arg0_m3e181992dc580024, MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY
      );
   }

   public static DistancePredicate horizontal(MinMaxBounds.Doubles arg0_mf86f63d74d610265) {
      return new DistancePredicate(
         MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY, MinMaxBounds.Doubles.ANY, arg0_mf86f63d74d610265, MinMaxBounds.Doubles.ANY
      );
   }
}

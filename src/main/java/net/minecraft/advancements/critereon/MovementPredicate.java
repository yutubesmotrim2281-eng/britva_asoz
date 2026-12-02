package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Mth;

public record MovementPredicate(
   MinMaxBounds.Doubles x,
   MinMaxBounds.Doubles y,
   MinMaxBounds.Doubles z,
   MinMaxBounds.Doubles speed,
   MinMaxBounds.Doubles horizontalSpeed,
   MinMaxBounds.Doubles verticalSpeed,
   MinMaxBounds.Doubles fallDistance
) {
   public static final Codec<MovementPredicate> CODEC = RecordCodecBuilder.create(
      arg0_ma2418e1eecbaa9e8 -> arg0_ma2418e1eecbaa9e8.group(
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("x", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::x),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("y", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::y),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("z", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::z),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("speed", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::speed),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("horizontal_speed", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::horizontalSpeed),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("vertical_speed", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::verticalSpeed),
            MinMaxBounds.Doubles.CODEC.optionalFieldOf("fall_distance", MinMaxBounds.Doubles.ANY).forGetter(MovementPredicate::fallDistance)
         )
         .apply(arg0_ma2418e1eecbaa9e8, MovementPredicate::new)
   );

   public boolean matches(double arg0_mde42e202ec955815, double arg1_mde42e202ec955815, double arg2_mde42e202ec955815, double arg3_mde42e202ec955815) {
      if (this.x.matches(arg0_mde42e202ec955815) && this.y.matches(arg1_mde42e202ec955815) && this.z.matches(arg2_mde42e202ec955815)) {
         double local9_1_mde42e202ec955815 = Mth.lengthSquared(arg0_mde42e202ec955815, arg1_mde42e202ec955815, arg2_mde42e202ec955815);
         if (!this.speed.matchesSqr(local9_1_mde42e202ec955815)) {
            return false;
         }

         double local11_3_mde42e202ec955815 = Mth.lengthSquared(arg0_mde42e202ec955815, arg2_mde42e202ec955815);
         if (!this.horizontalSpeed.matchesSqr(local11_3_mde42e202ec955815)) {
            return false;
         }

         double local13_5_mde42e202ec955815 = Math.abs(arg1_mde42e202ec955815);
         return !this.verticalSpeed.matches(local13_5_mde42e202ec955815) ? false : this.fallDistance.matches(arg3_mde42e202ec955815);
      } else {
         return false;
      }
   }

   public static MovementPredicate fallDistance(MinMaxBounds.Doubles arg0_ma2f8e0ea0ba27179) {
      return new MovementPredicate(
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         arg0_ma2f8e0ea0ba27179
      );
   }

   public static MovementPredicate speed(MinMaxBounds.Doubles arg0_m4a4954f2b48b27e4) {
      return new MovementPredicate(
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         arg0_m4a4954f2b48b27e4,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY
      );
   }

   public static MovementPredicate horizontalSpeed(MinMaxBounds.Doubles arg0_ma5661393d654fb27) {
      return new MovementPredicate(
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         arg0_ma5661393d654fb27,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY
      );
   }

   public static MovementPredicate verticalSpeed(MinMaxBounds.Doubles arg0_m4d146c78d8897114) {
      return new MovementPredicate(
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         MinMaxBounds.Doubles.ANY,
         arg0_m4d146c78d8897114,
         MinMaxBounds.Doubles.ANY
      );
   }
}

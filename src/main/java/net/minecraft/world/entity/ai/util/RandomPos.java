package net.minecraft.world.entity.ai.util;

import com.google.common.annotations.VisibleForTesting;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

public class RandomPos {
   private static final int RANDOM_POS_ATTEMPTS = 10;

   @VisibleForTesting
   public static BlockPos moveUpOutOfSolid(BlockPos arg0_ma9e279fe5bb0da9b, int arg1_ma9e279fe5bb0da9b, Predicate<BlockPos> arg2_ma9e279fe5bb0da9b) {
      if (!arg2_ma9e279fe5bb0da9b.test(arg0_ma9e279fe5bb0da9b)) {
         return arg0_ma9e279fe5bb0da9b;
      }

      BlockPos.MutableBlockPos local3_2_ma9e279fe5bb0da9b = arg0_ma9e279fe5bb0da9b.mutable().move(Direction.UP);

      while (local3_2_ma9e279fe5bb0da9b.getY() <= arg1_ma9e279fe5bb0da9b && arg2_ma9e279fe5bb0da9b.test(local3_2_ma9e279fe5bb0da9b)) {
         local3_2_ma9e279fe5bb0da9b.move(Direction.UP);
      }

      return local3_2_ma9e279fe5bb0da9b.immutable();
   }

   @Nullable
   public static Vec3 generateRandomPos(PathfinderMob arg0_m66e22851fa53071a, Supplier<BlockPos> arg1_m66e22851fa53071a) {
      return generateRandomPos(arg1_m66e22851fa53071a, arg0_m66e22851fa53071a::getWalkTargetValue);
   }

   @Nullable
   public static BlockPos generateRandomDirectionWithinRadians(
      RandomSource arg0_ma023f470e715d383,
      int arg1_ma023f470e715d383,
      int arg2_ma023f470e715d383,
      int arg3_ma023f470e715d383,
      double arg4_ma023f470e715d383,
      double arg5_ma023f470e715d383,
      double arg6_ma023f470e715d383
   ) {
      double local10_1_ma023f470e715d383 = Mth.atan2(arg5_ma023f470e715d383, arg4_ma023f470e715d383) - (float) (Math.PI / 2);
      double local12_2_ma023f470e715d383 = local10_1_ma023f470e715d383 + (2.0F * arg0_ma023f470e715d383.nextFloat() - 1.0F) * arg6_ma023f470e715d383;
      double local14_3_ma023f470e715d383 = Math.sqrt(arg0_ma023f470e715d383.nextDouble()) * Mth.SQRT_OF_TWO * arg1_ma023f470e715d383;
      double local16_4_ma023f470e715d383 = -local14_3_ma023f470e715d383 * Math.sin(local12_2_ma023f470e715d383);
      double local18_5_ma023f470e715d383 = local14_3_ma023f470e715d383 * Math.cos(local12_2_ma023f470e715d383);
      if (!(Math.abs(local16_4_ma023f470e715d383) > arg1_ma023f470e715d383) && !(Math.abs(local18_5_ma023f470e715d383) > arg1_ma023f470e715d383)) {
         int local20_6_ma023f470e715d383 = arg0_ma023f470e715d383.nextInt(2 * arg2_ma023f470e715d383 + 1) - arg2_ma023f470e715d383 + arg3_ma023f470e715d383;
         return BlockPos.containing(local16_4_ma023f470e715d383, local20_6_ma023f470e715d383, local18_5_ma023f470e715d383);
      } else {
         return null;
      }
   }

   public static BlockPos generateRandomPosTowardDirection(
      PathfinderMob arg0_mbde88025d953fe3e, int arg1_mbde88025d953fe3e, RandomSource arg2_mbde88025d953fe3e, BlockPos arg3_mbde88025d953fe3e
   ) {
      int local4_1_mbde88025d953fe3e = arg3_mbde88025d953fe3e.getX();
      int local5_2_mbde88025d953fe3e = arg3_mbde88025d953fe3e.getZ();
      if (arg0_mbde88025d953fe3e.hasRestriction() && arg1_mbde88025d953fe3e > 1) {
         BlockPos local6_3_mbde88025d953fe3e = arg0_mbde88025d953fe3e.getRestrictCenter();
         if (arg0_mbde88025d953fe3e.getX() > local6_3_mbde88025d953fe3e.getX()) {
            local4_1_mbde88025d953fe3e -= arg2_mbde88025d953fe3e.nextInt(arg1_mbde88025d953fe3e / 2);
         } else {
            local4_1_mbde88025d953fe3e += arg2_mbde88025d953fe3e.nextInt(arg1_mbde88025d953fe3e / 2);
         }

         if (arg0_mbde88025d953fe3e.getZ() > local6_3_mbde88025d953fe3e.getZ()) {
            local5_2_mbde88025d953fe3e -= arg2_mbde88025d953fe3e.nextInt(arg1_mbde88025d953fe3e / 2);
         } else {
            local5_2_mbde88025d953fe3e += arg2_mbde88025d953fe3e.nextInt(arg1_mbde88025d953fe3e / 2);
         }
      }

      return BlockPos.containing(
         local4_1_mbde88025d953fe3e + arg0_mbde88025d953fe3e.getX(),
         arg3_mbde88025d953fe3e.getY() + arg0_mbde88025d953fe3e.getY(),
         local5_2_mbde88025d953fe3e + arg0_mbde88025d953fe3e.getZ()
      );
   }

   public static BlockPos generateRandomDirection(RandomSource arg0_m0e529c2bc6a9e4b7, int arg1_m0e529c2bc6a9e4b7, int arg2_m0e529c2bc6a9e4b7) {
      int local3_1_m0e529c2bc6a9e4b7 = arg0_m0e529c2bc6a9e4b7.nextInt(2 * arg1_m0e529c2bc6a9e4b7 + 1) - arg1_m0e529c2bc6a9e4b7;
      int local4_2_m0e529c2bc6a9e4b7 = arg0_m0e529c2bc6a9e4b7.nextInt(2 * arg2_m0e529c2bc6a9e4b7 + 1) - arg2_m0e529c2bc6a9e4b7;
      int local5_3_m0e529c2bc6a9e4b7 = arg0_m0e529c2bc6a9e4b7.nextInt(2 * arg1_m0e529c2bc6a9e4b7 + 1) - arg1_m0e529c2bc6a9e4b7;
      return new BlockPos(local3_1_m0e529c2bc6a9e4b7, local4_2_m0e529c2bc6a9e4b7, local5_3_m0e529c2bc6a9e4b7);
   }

   @VisibleForTesting
   public static BlockPos moveUpToAboveSolid(
      BlockPos arg0_mb367cc169b750869, int arg1_mb367cc169b750869, int arg2_mb367cc169b750869, Predicate<BlockPos> arg3_mb367cc169b750869
   ) {
      if (arg1_mb367cc169b750869 < 0) {
         throw new IllegalArgumentException("aboveSolidAmount was " + arg1_mb367cc169b750869 + ", expected >= 0");
      }

      if (!arg3_mb367cc169b750869.test(arg0_mb367cc169b750869)) {
         return arg0_mb367cc169b750869;
      }

      BlockPos.MutableBlockPos local4_3_mb367cc169b750869 = arg0_mb367cc169b750869.mutable().move(Direction.UP);

      while (local4_3_mb367cc169b750869.getY() <= arg2_mb367cc169b750869 && arg3_mb367cc169b750869.test(local4_3_mb367cc169b750869)) {
         local4_3_mb367cc169b750869.move(Direction.UP);
      }

      int local5_5_mb367cc169b750869 = local4_3_mb367cc169b750869.getY();

      while (
         local4_3_mb367cc169b750869.getY() <= arg2_mb367cc169b750869 && local4_3_mb367cc169b750869.getY() - local5_5_mb367cc169b750869 < arg1_mb367cc169b750869
      ) {
         local4_3_mb367cc169b750869.move(Direction.UP);
         if (arg3_mb367cc169b750869.test(local4_3_mb367cc169b750869)) {
            local4_3_mb367cc169b750869.move(Direction.DOWN);
            break;
         }
      }

      return local4_3_mb367cc169b750869.immutable();
   }

   @Nullable
   public static Vec3 generateRandomPos(Supplier<BlockPos> arg0_m416ea9116168a386, ToDoubleFunction<BlockPos> arg1_m416ea9116168a386) {
      double local2_1_m416ea9116168a386 = Double.NEGATIVE_INFINITY;
      BlockPos local4_2_m416ea9116168a386 = null;

      for (int local5_3_m416ea9116168a386 = 0; local5_3_m416ea9116168a386 < 10; local5_3_m416ea9116168a386++) {
         BlockPos local6_4_m416ea9116168a386 = arg0_m416ea9116168a386.get();
         if (local6_4_m416ea9116168a386 != null) {
            double local7_5_m416ea9116168a386 = arg1_m416ea9116168a386.applyAsDouble(local6_4_m416ea9116168a386);
            if (local7_5_m416ea9116168a386 > local2_1_m416ea9116168a386) {
               local2_1_m416ea9116168a386 = local7_5_m416ea9116168a386;
               local4_2_m416ea9116168a386 = local6_4_m416ea9116168a386;
            }
         }
      }

      return local4_2_m416ea9116168a386 != null ? Vec3.atBottomCenterOf(local4_2_m416ea9116168a386) : null;
   }
}

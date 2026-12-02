package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.feature.configurations.PointedDripstoneConfiguration;

public class PointedDripstoneFeature extends Feature<PointedDripstoneConfiguration> {
   private static Optional<Direction> getTipDirection(
      LevelAccessor arg0_m51c5a0b221987a75, BlockPos arg1_m51c5a0b221987a75, RandomSource arg2_m51c5a0b221987a75
   ) {
      boolean local3_1_m51c5a0b221987a75 = DripstoneUtils.isDripstoneBase(arg0_m51c5a0b221987a75.getBlockState(arg1_m51c5a0b221987a75.above()));
      boolean local4_2_m51c5a0b221987a75 = DripstoneUtils.isDripstoneBase(arg0_m51c5a0b221987a75.getBlockState(arg1_m51c5a0b221987a75.below()));
      if (local3_1_m51c5a0b221987a75 && local4_2_m51c5a0b221987a75) {
         return Optional.of(arg2_m51c5a0b221987a75.nextBoolean() ? Direction.DOWN : Direction.UP);
      } else if (local3_1_m51c5a0b221987a75) {
         return Optional.of(Direction.DOWN);
      } else {
         return local4_2_m51c5a0b221987a75 ? Optional.of(Direction.UP) : Optional.empty();
      }
   }

   private static void createPatchOfDripstoneBlocks(
      LevelAccessor arg0_m32902b0e52bf4389,
      RandomSource arg1_m32902b0e52bf4389,
      BlockPos arg2_m32902b0e52bf4389,
      PointedDripstoneConfiguration arg3_m32902b0e52bf4389
   ) {
      DripstoneUtils.placeDripstoneBlockIfPossible(arg0_m32902b0e52bf4389, arg2_m32902b0e52bf4389);

      for (Direction local5_2_m32902b0e52bf4389 : Direction.Plane.HORIZONTAL) {
         if (!(arg1_m32902b0e52bf4389.nextFloat() > arg3_m32902b0e52bf4389.chanceOfDirectionalSpread)) {
            BlockPos local6_3_m32902b0e52bf4389 = arg2_m32902b0e52bf4389.relative(local5_2_m32902b0e52bf4389);
            DripstoneUtils.placeDripstoneBlockIfPossible(arg0_m32902b0e52bf4389, local6_3_m32902b0e52bf4389);
            if (!(arg1_m32902b0e52bf4389.nextFloat() > arg3_m32902b0e52bf4389.chanceOfSpreadRadius2)) {
               BlockPos local7_4_m32902b0e52bf4389 = local6_3_m32902b0e52bf4389.relative(Direction.getRandom(arg1_m32902b0e52bf4389));
               DripstoneUtils.placeDripstoneBlockIfPossible(arg0_m32902b0e52bf4389, local7_4_m32902b0e52bf4389);
               if (!(arg1_m32902b0e52bf4389.nextFloat() > arg3_m32902b0e52bf4389.chanceOfSpreadRadius3)) {
                  BlockPos local8_5_m32902b0e52bf4389 = local7_4_m32902b0e52bf4389.relative(Direction.getRandom(arg1_m32902b0e52bf4389));
                  DripstoneUtils.placeDripstoneBlockIfPossible(arg0_m32902b0e52bf4389, local8_5_m32902b0e52bf4389);
               }
            }
         }
      }
   }

   @Override
   public boolean place(FeaturePlaceContext<PointedDripstoneConfiguration> arg0_mc673be61751b1e17) {
      LevelAccessor local2_1_mc673be61751b1e17 = arg0_mc673be61751b1e17.level();
      BlockPos local3_2_mc673be61751b1e17 = arg0_mc673be61751b1e17.origin();
      RandomSource local4_3_mc673be61751b1e17 = arg0_mc673be61751b1e17.random();
      PointedDripstoneConfiguration local5_4_mc673be61751b1e17 = arg0_mc673be61751b1e17.config();
      Optional<Direction> local6_5_mc673be61751b1e17 = getTipDirection(local2_1_mc673be61751b1e17, local3_2_mc673be61751b1e17, local4_3_mc673be61751b1e17);
      if (local6_5_mc673be61751b1e17.isEmpty()) {
         return false;
      }

      BlockPos local7_7_mc673be61751b1e17 = local3_2_mc673be61751b1e17.relative(local6_5_mc673be61751b1e17.get().getOpposite());
      createPatchOfDripstoneBlocks(local2_1_mc673be61751b1e17, local4_3_mc673be61751b1e17, local7_7_mc673be61751b1e17, local5_4_mc673be61751b1e17);
      int local8_10_mc673be61751b1e17 = local4_3_mc673be61751b1e17.nextFloat() < local5_4_mc673be61751b1e17.chanceOfTallerDripstone
            && DripstoneUtils.isEmptyOrWater(local2_1_mc673be61751b1e17.getBlockState(local3_2_mc673be61751b1e17.relative(local6_5_mc673be61751b1e17.get())))
         ? 2
         : 1;
      DripstoneUtils.growPointedDripstone(
         local2_1_mc673be61751b1e17, local3_2_mc673be61751b1e17, local6_5_mc673be61751b1e17.get(), local8_10_mc673be61751b1e17, false
      );
      return true;
   }

   public PointedDripstoneFeature(Codec<PointedDripstoneConfiguration> arg0_m990b89db298c2cc1) {
      super(arg0_m990b89db298c2cc1);
   }
}

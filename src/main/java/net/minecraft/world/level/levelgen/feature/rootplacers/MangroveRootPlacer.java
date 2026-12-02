package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class MangroveRootPlacer extends RootPlacer {
   public static final int ROOT_WIDTH_LIMIT = 8;
   public static final int ROOT_LENGTH_LIMIT = 15;
   public static final MapCodec<MangroveRootPlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m8569ee91b196d74f -> rootPlacerParts(arg0_m8569ee91b196d74f)
         .and(MangroveRootPlacement.CODEC.fieldOf("mangrove_root_placement").forGetter(arg0_mf1bc4803c794b369 -> arg0_mf1bc4803c794b369.mangroveRootPlacement))
         .apply(arg0_m8569ee91b196d74f, MangroveRootPlacer::new)
   );
   private final MangroveRootPlacement mangroveRootPlacement;

   @Override
   protected boolean canPlaceRoot(LevelSimulatedReader arg0_m4da749abfeae78e9, BlockPos arg1_m4da749abfeae78e9) {
      return super.canPlaceRoot(arg0_m4da749abfeae78e9, arg1_m4da749abfeae78e9)
         || arg0_m4da749abfeae78e9.isStateAtPosition(
            arg1_m4da749abfeae78e9, arg0_m3ffbad0ce3abc541 -> arg0_m3ffbad0ce3abc541.is(this.mangroveRootPlacement.canGrowThrough())
         );
   }

   protected List<BlockPos> potentialRootPositions(
      BlockPos arg0_mb35c422ba10a9f72, Direction arg1_mb35c422ba10a9f72, RandomSource arg2_mb35c422ba10a9f72, BlockPos arg3_mb35c422ba10a9f72
   ) {
      BlockPos local5_1_mb35c422ba10a9f72 = arg0_mb35c422ba10a9f72.below();
      BlockPos local6_2_mb35c422ba10a9f72 = arg0_mb35c422ba10a9f72.relative(arg1_mb35c422ba10a9f72);
      int local7_3_mb35c422ba10a9f72 = arg0_mb35c422ba10a9f72.distManhattan(arg3_mb35c422ba10a9f72);
      int local8_4_mb35c422ba10a9f72 = this.mangroveRootPlacement.maxRootWidth();
      float local9_5_mb35c422ba10a9f72 = this.mangroveRootPlacement.randomSkewChance();
      if (local7_3_mb35c422ba10a9f72 > local8_4_mb35c422ba10a9f72 - 3 && local7_3_mb35c422ba10a9f72 <= local8_4_mb35c422ba10a9f72) {
         return arg2_mb35c422ba10a9f72.nextFloat() < local9_5_mb35c422ba10a9f72
            ? List.of(local5_1_mb35c422ba10a9f72, local6_2_mb35c422ba10a9f72.below())
            : List.of(local5_1_mb35c422ba10a9f72);
      } else if (local7_3_mb35c422ba10a9f72 > local8_4_mb35c422ba10a9f72) {
         return List.of(local5_1_mb35c422ba10a9f72);
      } else if (arg2_mb35c422ba10a9f72.nextFloat() < local9_5_mb35c422ba10a9f72) {
         return List.of(local5_1_mb35c422ba10a9f72);
      } else {
         return arg2_mb35c422ba10a9f72.nextBoolean() ? List.of(local6_2_mb35c422ba10a9f72) : List.of(local5_1_mb35c422ba10a9f72);
      }
   }

   private boolean simulateRoots(
      LevelSimulatedReader arg0_m4f699f1ca5d0077e,
      RandomSource arg1_m4f699f1ca5d0077e,
      BlockPos arg2_m4f699f1ca5d0077e,
      Direction arg3_m4f699f1ca5d0077e,
      BlockPos arg4_m4f699f1ca5d0077e,
      List<BlockPos> arg5_m4f699f1ca5d0077e,
      int arg6_m4f699f1ca5d0077e
   ) {
      int local8_1_m4f699f1ca5d0077e = this.mangroveRootPlacement.maxRootLength();
      if (arg6_m4f699f1ca5d0077e != local8_1_m4f699f1ca5d0077e && arg5_m4f699f1ca5d0077e.size() <= local8_1_m4f699f1ca5d0077e) {
         for (BlockPos local10_3_m4f699f1ca5d0077e : this.potentialRootPositions(
            arg2_m4f699f1ca5d0077e, arg3_m4f699f1ca5d0077e, arg1_m4f699f1ca5d0077e, arg4_m4f699f1ca5d0077e
         )) {
            if (this.canPlaceRoot(arg0_m4f699f1ca5d0077e, local10_3_m4f699f1ca5d0077e)) {
               arg5_m4f699f1ca5d0077e.add(local10_3_m4f699f1ca5d0077e);
               if (!this.simulateRoots(
                  arg0_m4f699f1ca5d0077e,
                  arg1_m4f699f1ca5d0077e,
                  local10_3_m4f699f1ca5d0077e,
                  arg3_m4f699f1ca5d0077e,
                  arg4_m4f699f1ca5d0077e,
                  arg5_m4f699f1ca5d0077e,
                  arg6_m4f699f1ca5d0077e + 1
               )) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void placeRoot(
      LevelSimulatedReader arg0_m8879b6ae7e31f13f,
      BiConsumer<BlockPos, BlockState> arg1_m8879b6ae7e31f13f,
      RandomSource arg2_m8879b6ae7e31f13f,
      BlockPos arg3_m8879b6ae7e31f13f,
      TreeConfiguration arg4_m8879b6ae7e31f13f
   ) {
      if (arg0_m8879b6ae7e31f13f.isStateAtPosition(
         arg3_m8879b6ae7e31f13f, arg0_m6ac24fa00d1998f2 -> arg0_m6ac24fa00d1998f2.is(this.mangroveRootPlacement.muddyRootsIn())
      )) {
         BlockState local6_1_m8879b6ae7e31f13f = this.mangroveRootPlacement.muddyRootsProvider().getState(arg2_m8879b6ae7e31f13f, arg3_m8879b6ae7e31f13f);
         arg1_m8879b6ae7e31f13f.accept(
            arg3_m8879b6ae7e31f13f, this.getPotentiallyWaterloggedState(arg0_m8879b6ae7e31f13f, arg3_m8879b6ae7e31f13f, local6_1_m8879b6ae7e31f13f)
         );
      } else {
         super.placeRoot(arg0_m8879b6ae7e31f13f, arg1_m8879b6ae7e31f13f, arg2_m8879b6ae7e31f13f, arg3_m8879b6ae7e31f13f, arg4_m8879b6ae7e31f13f);
      }
   }

   public MangroveRootPlacer(
      IntProvider arg0_m0e9bb502a2977c65,
      BlockStateProvider arg1_m0e9bb502a2977c65,
      Optional<AboveRootPlacement> arg2_m0e9bb502a2977c65,
      MangroveRootPlacement arg3_m0e9bb502a2977c65
   ) {
      super(arg0_m0e9bb502a2977c65, arg1_m0e9bb502a2977c65, arg2_m0e9bb502a2977c65);
      this.mangroveRootPlacement = arg3_m0e9bb502a2977c65;
   }

   @Override
   public boolean placeRoots(
      LevelSimulatedReader arg0_m7456d08c03227667,
      BiConsumer<BlockPos, BlockState> arg1_m7456d08c03227667,
      RandomSource arg2_m7456d08c03227667,
      BlockPos arg3_m7456d08c03227667,
      BlockPos arg4_m7456d08c03227667,
      TreeConfiguration arg5_m7456d08c03227667
   ) {
      List<BlockPos> local7_1_m7456d08c03227667 = Lists.newArrayList();
      BlockPos.MutableBlockPos local8_2_m7456d08c03227667 = arg3_m7456d08c03227667.mutable();

      while (local8_2_m7456d08c03227667.getY() < arg4_m7456d08c03227667.getY()) {
         if (!this.canPlaceRoot(arg0_m7456d08c03227667, local8_2_m7456d08c03227667)) {
            return false;
         }

         local8_2_m7456d08c03227667.move(Direction.UP);
      }

      local7_1_m7456d08c03227667.add(arg4_m7456d08c03227667.below());

      for (Direction local10_6_m7456d08c03227667 : Direction.Plane.HORIZONTAL) {
         BlockPos local11_7_m7456d08c03227667 = arg4_m7456d08c03227667.relative(local10_6_m7456d08c03227667);
         List<BlockPos> local12_8_m7456d08c03227667 = Lists.newArrayList();
         if (!this.simulateRoots(
            arg0_m7456d08c03227667,
            arg2_m7456d08c03227667,
            local11_7_m7456d08c03227667,
            local10_6_m7456d08c03227667,
            arg4_m7456d08c03227667,
            local12_8_m7456d08c03227667,
            0
         )) {
            return false;
         }

         local7_1_m7456d08c03227667.addAll(local12_8_m7456d08c03227667);
         local7_1_m7456d08c03227667.add(arg4_m7456d08c03227667.relative(local10_6_m7456d08c03227667));
      }

      for (BlockPos local10_13_m7456d08c03227667 : local7_1_m7456d08c03227667) {
         this.placeRoot(arg0_m7456d08c03227667, arg1_m7456d08c03227667, arg2_m7456d08c03227667, local10_13_m7456d08c03227667, arg5_m7456d08c03227667);
      }

      return true;
   }

   @Override
   protected RootPlacerType<?> type() {
      return RootPlacerType.MANGROVE_ROOT_PLACER;
   }
}

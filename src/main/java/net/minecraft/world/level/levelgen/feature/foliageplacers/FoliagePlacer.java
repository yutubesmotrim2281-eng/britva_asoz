package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.Products.P2;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.material.Fluids;

public abstract class FoliagePlacer {
   public static final Codec<FoliagePlacer> CODEC = BuiltInRegistries.FOLIAGE_PLACER_TYPE.byNameCodec().dispatch(FoliagePlacer::type, FoliagePlacerType::codec);
   protected final IntProvider radius;
   protected final IntProvider offset;

   protected boolean shouldSkipLocationSigned(
      RandomSource arg0_m5978cfc1b5dd524e,
      int arg1_m5978cfc1b5dd524e,
      int arg2_m5978cfc1b5dd524e,
      int arg3_m5978cfc1b5dd524e,
      int arg4_m5978cfc1b5dd524e,
      boolean arg5_m5978cfc1b5dd524e
   ) {
      int local7_1_m5978cfc1b5dd524e;
      int local8_2_m5978cfc1b5dd524e;
      if (arg5_m5978cfc1b5dd524e) {
         local7_1_m5978cfc1b5dd524e = Math.min(Math.abs(arg1_m5978cfc1b5dd524e), Math.abs(arg1_m5978cfc1b5dd524e - 1));
         local8_2_m5978cfc1b5dd524e = Math.min(Math.abs(arg3_m5978cfc1b5dd524e), Math.abs(arg3_m5978cfc1b5dd524e - 1));
      } else {
         local7_1_m5978cfc1b5dd524e = Math.abs(arg1_m5978cfc1b5dd524e);
         local8_2_m5978cfc1b5dd524e = Math.abs(arg3_m5978cfc1b5dd524e);
      }

      return this.shouldSkipLocation(
         arg0_m5978cfc1b5dd524e, local7_1_m5978cfc1b5dd524e, arg2_m5978cfc1b5dd524e, local8_2_m5978cfc1b5dd524e, arg4_m5978cfc1b5dd524e, arg5_m5978cfc1b5dd524e
      );
   }

   private static boolean tryPlaceExtension(
      LevelSimulatedReader arg0_m452b0a1f675e36c7,
      FoliagePlacer.FoliageSetter arg1_m452b0a1f675e36c7,
      RandomSource arg2_m452b0a1f675e36c7,
      TreeConfiguration arg3_m452b0a1f675e36c7,
      float arg4_m452b0a1f675e36c7,
      BlockPos arg5_m452b0a1f675e36c7,
      BlockPos.MutableBlockPos arg6_m452b0a1f675e36c7
   ) {
      if (arg6_m452b0a1f675e36c7.distManhattan(arg5_m452b0a1f675e36c7) >= 7) {
         return false;
      } else {
         return arg2_m452b0a1f675e36c7.nextFloat() > arg4_m452b0a1f675e36c7
            ? false
            : tryPlaceLeaf(arg0_m452b0a1f675e36c7, arg1_m452b0a1f675e36c7, arg2_m452b0a1f675e36c7, arg3_m452b0a1f675e36c7, arg6_m452b0a1f675e36c7);
      }
   }

   public abstract int foliageHeight(RandomSource var1, int var2, TreeConfiguration var3);

   protected static <P extends FoliagePlacer> P2<Mu<P>, IntProvider, IntProvider> foliagePlacerParts(Instance<P> arg0_mf7fc753ad1a65ddb) {
      return arg0_mf7fc753ad1a65ddb.group(
         IntProvider.codec(0, 16).fieldOf("radius").forGetter(arg0_m975e763beaa71221 -> arg0_m975e763beaa71221.radius),
         IntProvider.codec(0, 16).fieldOf("offset").forGetter(arg0_m004514763f4d89b4 -> arg0_m004514763f4d89b4.offset)
      );
   }

   protected final void placeLeavesRowWithHangingLeavesBelow(
      LevelSimulatedReader arg0_me1fd7eb233f471e5,
      FoliagePlacer.FoliageSetter arg1_me1fd7eb233f471e5,
      RandomSource arg2_me1fd7eb233f471e5,
      TreeConfiguration arg3_me1fd7eb233f471e5,
      BlockPos arg4_me1fd7eb233f471e5,
      int arg5_me1fd7eb233f471e5,
      int arg6_me1fd7eb233f471e5,
      boolean arg7_me1fd7eb233f471e5,
      float arg8_me1fd7eb233f471e5,
      float arg9_me1fd7eb233f471e5
   ) {
      this.placeLeavesRow(
         arg0_me1fd7eb233f471e5,
         arg1_me1fd7eb233f471e5,
         arg2_me1fd7eb233f471e5,
         arg3_me1fd7eb233f471e5,
         arg4_me1fd7eb233f471e5,
         arg5_me1fd7eb233f471e5,
         arg6_me1fd7eb233f471e5,
         arg7_me1fd7eb233f471e5
      );
      int local11_3_me1fd7eb233f471e5 = arg7_me1fd7eb233f471e5 ? 1 : 0;
      BlockPos local12_4_me1fd7eb233f471e5 = arg4_me1fd7eb233f471e5.below();
      BlockPos.MutableBlockPos local13_5_me1fd7eb233f471e5 = new BlockPos.MutableBlockPos();

      for (Direction local15_7_me1fd7eb233f471e5 : Direction.Plane.HORIZONTAL) {
         Direction local16_8_me1fd7eb233f471e5 = local15_7_me1fd7eb233f471e5.getClockWise();
         int local17_11_me1fd7eb233f471e5 = local16_8_me1fd7eb233f471e5.getAxisDirection() == Direction.AxisDirection.POSITIVE
            ? arg5_me1fd7eb233f471e5 + local11_3_me1fd7eb233f471e5
            : arg5_me1fd7eb233f471e5;
         local13_5_me1fd7eb233f471e5.setWithOffset(arg4_me1fd7eb233f471e5, 0, arg6_me1fd7eb233f471e5 - 1, 0)
            .move(local16_8_me1fd7eb233f471e5, local17_11_me1fd7eb233f471e5)
            .move(local15_7_me1fd7eb233f471e5, -arg5_me1fd7eb233f471e5);
         int local18_12_me1fd7eb233f471e5 = -arg5_me1fd7eb233f471e5;

         while (local18_12_me1fd7eb233f471e5 < arg5_me1fd7eb233f471e5 + local11_3_me1fd7eb233f471e5) {
            boolean local19_13_me1fd7eb233f471e5 = arg1_me1fd7eb233f471e5.isSet(local13_5_me1fd7eb233f471e5.move(Direction.UP));
            local13_5_me1fd7eb233f471e5.move(Direction.DOWN);
            if (local19_13_me1fd7eb233f471e5
               && tryPlaceExtension(
                  arg0_me1fd7eb233f471e5,
                  arg1_me1fd7eb233f471e5,
                  arg2_me1fd7eb233f471e5,
                  arg3_me1fd7eb233f471e5,
                  arg8_me1fd7eb233f471e5,
                  local12_4_me1fd7eb233f471e5,
                  local13_5_me1fd7eb233f471e5
               )) {
               local13_5_me1fd7eb233f471e5.move(Direction.DOWN);
               tryPlaceExtension(
                  arg0_me1fd7eb233f471e5,
                  arg1_me1fd7eb233f471e5,
                  arg2_me1fd7eb233f471e5,
                  arg3_me1fd7eb233f471e5,
                  arg9_me1fd7eb233f471e5,
                  local12_4_me1fd7eb233f471e5,
                  local13_5_me1fd7eb233f471e5
               );
               local13_5_me1fd7eb233f471e5.move(Direction.UP);
            }

            local18_12_me1fd7eb233f471e5++;
            local13_5_me1fd7eb233f471e5.move(local15_7_me1fd7eb233f471e5);
         }
      }
   }

   protected void placeLeavesRow(
      LevelSimulatedReader arg0_m79815fc6c6456c2d,
      FoliagePlacer.FoliageSetter arg1_m79815fc6c6456c2d,
      RandomSource arg2_m79815fc6c6456c2d,
      TreeConfiguration arg3_m79815fc6c6456c2d,
      BlockPos arg4_m79815fc6c6456c2d,
      int arg5_m79815fc6c6456c2d,
      int arg6_m79815fc6c6456c2d,
      boolean arg7_m79815fc6c6456c2d
   ) {
      int local9_3_m79815fc6c6456c2d = arg7_m79815fc6c6456c2d ? 1 : 0;
      BlockPos.MutableBlockPos local10_4_m79815fc6c6456c2d = new BlockPos.MutableBlockPos();

      for (int local11_5_m79815fc6c6456c2d = -arg5_m79815fc6c6456c2d;
         local11_5_m79815fc6c6456c2d <= arg5_m79815fc6c6456c2d + local9_3_m79815fc6c6456c2d;
         local11_5_m79815fc6c6456c2d++
      ) {
         for (int local12_6_m79815fc6c6456c2d = -arg5_m79815fc6c6456c2d;
            local12_6_m79815fc6c6456c2d <= arg5_m79815fc6c6456c2d + local9_3_m79815fc6c6456c2d;
            local12_6_m79815fc6c6456c2d++
         ) {
            if (!this.shouldSkipLocationSigned(
               arg2_m79815fc6c6456c2d,
               local11_5_m79815fc6c6456c2d,
               arg6_m79815fc6c6456c2d,
               local12_6_m79815fc6c6456c2d,
               arg5_m79815fc6c6456c2d,
               arg7_m79815fc6c6456c2d
            )) {
               local10_4_m79815fc6c6456c2d.setWithOffset(
                  arg4_m79815fc6c6456c2d, local11_5_m79815fc6c6456c2d, arg6_m79815fc6c6456c2d, local12_6_m79815fc6c6456c2d
               );
               tryPlaceLeaf(arg0_m79815fc6c6456c2d, arg1_m79815fc6c6456c2d, arg2_m79815fc6c6456c2d, arg3_m79815fc6c6456c2d, local10_4_m79815fc6c6456c2d);
            }
         }
      }
   }

   public int foliageRadius(RandomSource arg0_m46fef3af7984bf21, int arg1_m46fef3af7984bf21) {
      return this.radius.sample(arg0_m46fef3af7984bf21);
   }

   protected abstract FoliagePlacerType<?> type();

   protected static boolean tryPlaceLeaf(
      LevelSimulatedReader arg0_m986cd4516162647f,
      FoliagePlacer.FoliageSetter arg1_m986cd4516162647f,
      RandomSource arg2_m986cd4516162647f,
      TreeConfiguration arg3_m986cd4516162647f,
      BlockPos arg4_m986cd4516162647f
   ) {
      boolean local5_1_m986cd4516162647f = arg0_m986cd4516162647f.isStateAtPosition(
         arg4_m986cd4516162647f, arg0_m8a91e40525f58157 -> arg0_m8a91e40525f58157.getValueOrElse(BlockStateProperties.PERSISTENT, false)
      );
      if (!local5_1_m986cd4516162647f && TreeFeature.validTreePos(arg0_m986cd4516162647f, arg4_m986cd4516162647f)) {
         BlockState local6_2_m986cd4516162647f = arg3_m986cd4516162647f.foliageProvider.getState(arg2_m986cd4516162647f, arg4_m986cd4516162647f);
         if (local6_2_m986cd4516162647f.hasProperty(BlockStateProperties.WATERLOGGED)) {
            local6_2_m986cd4516162647f = local6_2_m986cd4516162647f.setValue(
               BlockStateProperties.WATERLOGGED,
               arg0_m986cd4516162647f.isFluidAtPosition(arg4_m986cd4516162647f, arg0_mc01acca66fccec12 -> arg0_mc01acca66fccec12.isSourceOfType(Fluids.WATER))
            );
         }

         arg1_m986cd4516162647f.set(arg4_m986cd4516162647f, local6_2_m986cd4516162647f);
         return true;
      } else {
         return false;
      }
   }

   public FoliagePlacer(IntProvider arg0_m71bd7a6e05228d49, IntProvider arg1_m71bd7a6e05228d49) {
      this.radius = arg0_m71bd7a6e05228d49;
      this.offset = arg1_m71bd7a6e05228d49;
   }

   protected abstract void createFoliage(
      LevelSimulatedReader var1,
      FoliagePlacer.FoliageSetter var2,
      RandomSource var3,
      TreeConfiguration var4,
      int var5,
      FoliagePlacer.FoliageAttachment var6,
      int var7,
      int var8,
      int var9
   );

   private int offset(RandomSource arg0_m24222edd22b65aab) {
      return this.offset.sample(arg0_m24222edd22b65aab);
   }

   protected abstract boolean shouldSkipLocation(RandomSource var1, int var2, int var3, int var4, int var5, boolean var6);

   public void createFoliage(
      LevelSimulatedReader arg0_m1aee25414d72b5bd,
      FoliagePlacer.FoliageSetter arg1_m1aee25414d72b5bd,
      RandomSource arg2_m1aee25414d72b5bd,
      TreeConfiguration arg3_m1aee25414d72b5bd,
      int arg4_m1aee25414d72b5bd,
      FoliagePlacer.FoliageAttachment arg5_m1aee25414d72b5bd,
      int arg6_m1aee25414d72b5bd,
      int arg7_m1aee25414d72b5bd
   ) {
      this.createFoliage(
         arg0_m1aee25414d72b5bd,
         arg1_m1aee25414d72b5bd,
         arg2_m1aee25414d72b5bd,
         arg3_m1aee25414d72b5bd,
         arg4_m1aee25414d72b5bd,
         arg5_m1aee25414d72b5bd,
         arg6_m1aee25414d72b5bd,
         arg7_m1aee25414d72b5bd,
         this.offset(arg2_m1aee25414d72b5bd)
      );
   }

   public static final class FoliageAttachment {
      private final BlockPos pos;
      private final int radiusOffset;
      private final boolean doubleTrunk;

      public FoliageAttachment(BlockPos arg0_m14c15ecf89c6a86d, int arg1_m14c15ecf89c6a86d, boolean arg2_m14c15ecf89c6a86d) {
         this.pos = arg0_m14c15ecf89c6a86d;
         this.radiusOffset = arg1_m14c15ecf89c6a86d;
         this.doubleTrunk = arg2_m14c15ecf89c6a86d;
      }

      public boolean doubleTrunk() {
         return this.doubleTrunk;
      }

      public int radiusOffset() {
         return this.radiusOffset;
      }

      public BlockPos pos() {
         return this.pos;
      }
   }

   public interface FoliageSetter {
      void set(BlockPos var1, BlockState var2);

      boolean isSet(BlockPos var1);
   }
}

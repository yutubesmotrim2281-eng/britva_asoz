package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.datafixers.Products.P3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import com.mojang.serialization.codecs.RecordCodecBuilder.Mu;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class BlobFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<BlobFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_ma57fead046b96c85 -> blobParts(arg0_ma57fead046b96c85).apply(arg0_ma57fead046b96c85, BlobFoliagePlacer::new)
   );
   protected final int height;

   public BlobFoliagePlacer(IntProvider arg0_m632693f039298130, IntProvider arg1_m632693f039298130, int arg2_m632693f039298130) {
      super(arg0_m632693f039298130, arg1_m632693f039298130);
      this.height = arg2_m632693f039298130;
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_mb5c86f787cd3675a,
      int arg1_mb5c86f787cd3675a,
      int arg2_mb5c86f787cd3675a,
      int arg3_mb5c86f787cd3675a,
      int arg4_mb5c86f787cd3675a,
      boolean arg5_mb5c86f787cd3675a
   ) {
      return arg1_mb5c86f787cd3675a == arg4_mb5c86f787cd3675a
         && arg3_mb5c86f787cd3675a == arg4_mb5c86f787cd3675a
         && (arg0_mb5c86f787cd3675a.nextInt(2) == 0 || arg2_mb5c86f787cd3675a == 0);
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.BLOB_FOLIAGE_PLACER;
   }

   @Override
   public int foliageHeight(RandomSource arg0_mce63bba34e168776, int arg1_mce63bba34e168776, TreeConfiguration arg2_mce63bba34e168776) {
      return this.height;
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m04defcbd897edcce,
      FoliagePlacer.FoliageSetter arg1_m04defcbd897edcce,
      RandomSource arg2_m04defcbd897edcce,
      TreeConfiguration arg3_m04defcbd897edcce,
      int arg4_m04defcbd897edcce,
      FoliagePlacer.FoliageAttachment arg5_m04defcbd897edcce,
      int arg6_m04defcbd897edcce,
      int arg7_m04defcbd897edcce,
      int arg8_m04defcbd897edcce
   ) {
      for (int local10_1_m04defcbd897edcce = arg8_m04defcbd897edcce;
         local10_1_m04defcbd897edcce >= arg8_m04defcbd897edcce - arg6_m04defcbd897edcce;
         local10_1_m04defcbd897edcce--
      ) {
         int local11_2_m04defcbd897edcce = Math.max(arg7_m04defcbd897edcce + arg5_m04defcbd897edcce.radiusOffset() - 1 - local10_1_m04defcbd897edcce / 2, 0);
         this.placeLeavesRow(
            arg0_m04defcbd897edcce,
            arg1_m04defcbd897edcce,
            arg2_m04defcbd897edcce,
            arg3_m04defcbd897edcce,
            arg5_m04defcbd897edcce.pos(),
            local11_2_m04defcbd897edcce,
            local10_1_m04defcbd897edcce,
            arg5_m04defcbd897edcce.doubleTrunk()
         );
      }
   }

   protected static <P extends BlobFoliagePlacer> P3<Mu<P>, IntProvider, IntProvider, Integer> blobParts(Instance<P> arg0_mcf1a5ba401b59bab) {
      return foliagePlacerParts(arg0_mcf1a5ba401b59bab)
         .and(Codec.intRange(0, 16).fieldOf("height").forGetter(arg0_m7873cbbb0153f840 -> arg0_m7873cbbb0153f840.height));
   }
}

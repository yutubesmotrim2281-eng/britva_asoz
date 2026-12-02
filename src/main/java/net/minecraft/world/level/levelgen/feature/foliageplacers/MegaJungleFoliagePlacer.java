package net.minecraft.world.level.levelgen.feature.foliageplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;

public class MegaJungleFoliagePlacer extends FoliagePlacer {
   public static final MapCodec<MegaJungleFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m2cb6edb87b44c885 -> foliagePlacerParts(arg0_m2cb6edb87b44c885)
         .and(Codec.intRange(0, 16).fieldOf("height").forGetter(arg0_md1de520e0a852f29 -> arg0_md1de520e0a852f29.height))
         .apply(arg0_m2cb6edb87b44c885, MegaJungleFoliagePlacer::new)
   );
   protected final int height;

   public MegaJungleFoliagePlacer(IntProvider arg0_m1710a55a6c2e35b5, IntProvider arg1_m1710a55a6c2e35b5, int arg2_m1710a55a6c2e35b5) {
      super(arg0_m1710a55a6c2e35b5, arg1_m1710a55a6c2e35b5);
      this.height = arg2_m1710a55a6c2e35b5;
   }

   @Override
   protected boolean shouldSkipLocation(
      RandomSource arg0_md6ba46c89abe19cb,
      int arg1_md6ba46c89abe19cb,
      int arg2_md6ba46c89abe19cb,
      int arg3_md6ba46c89abe19cb,
      int arg4_md6ba46c89abe19cb,
      boolean arg5_md6ba46c89abe19cb
   ) {
      return arg1_md6ba46c89abe19cb + arg3_md6ba46c89abe19cb >= 7
         ? true
         : arg1_md6ba46c89abe19cb * arg1_md6ba46c89abe19cb + arg3_md6ba46c89abe19cb * arg3_md6ba46c89abe19cb > arg4_md6ba46c89abe19cb * arg4_md6ba46c89abe19cb;
   }

   @Override
   protected void createFoliage(
      LevelSimulatedReader arg0_m5723501bd585dd1c,
      FoliagePlacer.FoliageSetter arg1_m5723501bd585dd1c,
      RandomSource arg2_m5723501bd585dd1c,
      TreeConfiguration arg3_m5723501bd585dd1c,
      int arg4_m5723501bd585dd1c,
      FoliagePlacer.FoliageAttachment arg5_m5723501bd585dd1c,
      int arg6_m5723501bd585dd1c,
      int arg7_m5723501bd585dd1c,
      int arg8_m5723501bd585dd1c
   ) {
      int local10_3_m5723501bd585dd1c = arg5_m5723501bd585dd1c.doubleTrunk() ? arg6_m5723501bd585dd1c : 1 + arg2_m5723501bd585dd1c.nextInt(2);

      for (int local11_4_m5723501bd585dd1c = arg8_m5723501bd585dd1c;
         local11_4_m5723501bd585dd1c >= arg8_m5723501bd585dd1c - local10_3_m5723501bd585dd1c;
         local11_4_m5723501bd585dd1c--
      ) {
         int local12_5_m5723501bd585dd1c = arg7_m5723501bd585dd1c + arg5_m5723501bd585dd1c.radiusOffset() + 1 - local11_4_m5723501bd585dd1c;
         this.placeLeavesRow(
            arg0_m5723501bd585dd1c,
            arg1_m5723501bd585dd1c,
            arg2_m5723501bd585dd1c,
            arg3_m5723501bd585dd1c,
            arg5_m5723501bd585dd1c.pos(),
            local12_5_m5723501bd585dd1c,
            local11_4_m5723501bd585dd1c,
            arg5_m5723501bd585dd1c.doubleTrunk()
         );
      }
   }

   @Override
   protected FoliagePlacerType<?> type() {
      return FoliagePlacerType.MEGA_JUNGLE_FOLIAGE_PLACER;
   }

   @Override
   public int foliageHeight(RandomSource arg0_me108ca28cc6eb0d9, int arg1_me108ca28cc6eb0d9, TreeConfiguration arg2_me108ca28cc6eb0d9) {
      return this.height;
   }
}

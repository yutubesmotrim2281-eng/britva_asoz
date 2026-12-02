package net.minecraft.util.valueproviders;

import java.util.Arrays;
import net.minecraft.util.RandomSource;

public class MultipliedFloats implements SampledFloat {
   private final SampledFloat[] values;

   public MultipliedFloats(SampledFloat... arg0_mdac294c6371215f4) {
      this.values = arg0_mdac294c6371215f4;
   }

   @Override
   public String toString() {
      return "MultipliedFloats" + Arrays.toString(this.values);
   }

   @Override
   public float sample(RandomSource arg0_m59ae2bb838f21733) {
      float local2_1_m59ae2bb838f21733 = 1.0F;

      for (SampledFloat local6_3_m59ae2bb838f21733 : this.values) {
         local2_1_m59ae2bb838f21733 *= local6_3_m59ae2bb838f21733.sample(arg0_m59ae2bb838f21733);
      }

      return local2_1_m59ae2bb838f21733;
   }
}

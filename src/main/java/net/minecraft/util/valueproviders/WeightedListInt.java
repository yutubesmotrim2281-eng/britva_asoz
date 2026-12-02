package net.minecraft.util.valueproviders;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;

public class WeightedListInt extends IntProvider {
   public static final MapCodec<WeightedListInt> CODEC = RecordCodecBuilder.mapCodec(
      arg0_mdd02a37ca7879117 -> arg0_mdd02a37ca7879117.group(
            SimpleWeightedRandomList.wrappedCodec(IntProvider.CODEC)
               .fieldOf("distribution")
               .forGetter(arg0_m5dec0359790775f4 -> arg0_m5dec0359790775f4.distribution)
         )
         .apply(arg0_mdd02a37ca7879117, WeightedListInt::new)
   );
   private final SimpleWeightedRandomList<IntProvider> distribution;
   private final int minValue;
   private final int maxValue;

   @Override
   public IntProviderType<?> getType() {
      return IntProviderType.WEIGHTED_LIST;
   }

   public WeightedListInt(SimpleWeightedRandomList<IntProvider> arg0_m8d31ce7b79bfc861) {
      this.distribution = arg0_m8d31ce7b79bfc861;
      List<WeightedEntry.Wrapper<IntProvider>> local2_1_m8d31ce7b79bfc861 = arg0_m8d31ce7b79bfc861.unwrap();
      int local3_2_m8d31ce7b79bfc861 = Integer.MAX_VALUE;
      int local4_3_m8d31ce7b79bfc861 = Integer.MIN_VALUE;

      for (WeightedEntry.Wrapper<IntProvider> local6_5_m8d31ce7b79bfc861 : local2_1_m8d31ce7b79bfc861) {
         int local7_6_m8d31ce7b79bfc861 = local6_5_m8d31ce7b79bfc861.data().getMinValue();
         int local8_7_m8d31ce7b79bfc861 = local6_5_m8d31ce7b79bfc861.data().getMaxValue();
         local3_2_m8d31ce7b79bfc861 = Math.min(local3_2_m8d31ce7b79bfc861, local7_6_m8d31ce7b79bfc861);
         local4_3_m8d31ce7b79bfc861 = Math.max(local4_3_m8d31ce7b79bfc861, local8_7_m8d31ce7b79bfc861);
      }

      this.minValue = local3_2_m8d31ce7b79bfc861;
      this.maxValue = local4_3_m8d31ce7b79bfc861;
   }

   @Override
   public int sample(RandomSource arg0_m19b2980c528fbf48) {
      return this.distribution.getRandomValue(arg0_m19b2980c528fbf48).orElseThrow(IllegalStateException::new).sample(arg0_m19b2980c528fbf48);
   }

   @Override
   public int getMinValue() {
      return this.minValue;
   }

   @Override
   public int getMaxValue() {
      return this.maxValue;
   }
}

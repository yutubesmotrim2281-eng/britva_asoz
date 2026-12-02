package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;

public class CountConfiguration implements FeatureConfiguration {
   public static final Codec<CountConfiguration> CODEC = IntProvider.codec(0, 256)
      .fieldOf("count")
      .xmap(CountConfiguration::new, CountConfiguration::count)
      .codec();
   private final IntProvider count;

   public CountConfiguration(int arg0_m37a937921b9fbd12) {
      this.count = ConstantInt.of(arg0_m37a937921b9fbd12);
   }

   public IntProvider count() {
      return this.count;
   }

   public CountConfiguration(IntProvider arg0_mfe9520558c7f9ba9) {
      this.count = arg0_mfe9520558c7f9ba9;
   }
}

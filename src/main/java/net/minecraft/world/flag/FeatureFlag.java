package net.minecraft.world.flag;

public class FeatureFlag {
   final FeatureFlagUniverse universe;
   final long mask;

   FeatureFlag(FeatureFlagUniverse arg0_m1b387aa87a158dea, int arg1_m1b387aa87a158dea) {
      this.universe = arg0_m1b387aa87a158dea;
      this.mask = 1L << arg1_m1b387aa87a158dea;
   }
}

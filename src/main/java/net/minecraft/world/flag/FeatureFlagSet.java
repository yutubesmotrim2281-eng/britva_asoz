package net.minecraft.world.flag;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Collection;
import javax.annotation.Nullable;

public final class FeatureFlagSet {
   private static final FeatureFlagSet EMPTY = new FeatureFlagSet(null, 0L);
   public static final int MAX_CONTAINER_SIZE = 64;
   @Nullable
   private final FeatureFlagUniverse universe;
   private final long mask;

   public static FeatureFlagSet of(FeatureFlag arg0_m8801357026dcc853) {
      return new FeatureFlagSet(arg0_m8801357026dcc853.universe, arg0_m8801357026dcc853.mask);
   }

   public FeatureFlagSet join(FeatureFlagSet arg0_ma6a158cdac77546f) {
      if (this.universe == null) {
         return arg0_ma6a158cdac77546f;
      } else if (arg0_ma6a158cdac77546f.universe == null) {
         return this;
      } else if (this.universe != arg0_ma6a158cdac77546f.universe) {
         throw new IllegalArgumentException("Mismatched set elements: '" + this.universe + "' != '" + arg0_ma6a158cdac77546f.universe + "'");
      } else {
         return new FeatureFlagSet(this.universe, this.mask | arg0_ma6a158cdac77546f.mask);
      }
   }

   public FeatureFlagSet subtract(FeatureFlagSet arg0_m4e3fbd7439335d83) {
      if (this.universe == null || arg0_m4e3fbd7439335d83.universe == null) {
         return this;
      }

      if (this.universe != arg0_m4e3fbd7439335d83.universe) {
         throw new IllegalArgumentException("Mismatched set elements: '" + this.universe + "' != '" + arg0_m4e3fbd7439335d83.universe + "'");
      }

      long local2_4_m4e3fbd7439335d83 = this.mask & ~arg0_m4e3fbd7439335d83.mask;
      return local2_4_m4e3fbd7439335d83 == 0L ? EMPTY : new FeatureFlagSet(this.universe, local2_4_m4e3fbd7439335d83);
   }

   private static long computeMask(FeatureFlagUniverse arg0_m73af25283139a1fa, long arg1_m73af25283139a1fa, Iterable<FeatureFlag> arg2_m73af25283139a1fa) {
      for (FeatureFlag local5_2_m73af25283139a1fa : arg2_m73af25283139a1fa) {
         if (arg0_m73af25283139a1fa != local5_2_m73af25283139a1fa.universe) {
            throw new IllegalStateException(
               "Mismatched feature universe, expected '" + arg0_m73af25283139a1fa + "', but got '" + local5_2_m73af25283139a1fa.universe + "'"
            );
         }

         arg1_m73af25283139a1fa |= local5_2_m73af25283139a1fa.mask;
      }

      return arg1_m73af25283139a1fa;
   }

   @Override
   public boolean equals(Object arg0_m5dee78278f898e44) {
      return this == arg0_m5dee78278f898e44
         ? true
         : arg0_m5dee78278f898e44 instanceof FeatureFlagSet local2_2_m5dee78278f898e44
            && this.universe == local2_2_m5dee78278f898e44.universe
            && this.mask == local2_2_m5dee78278f898e44.mask;
   }

   public boolean isSubsetOf(FeatureFlagSet arg0_m9c86f3ad32950636) {
      if (this.universe == null) {
         return true;
      } else {
         return this.universe != arg0_m9c86f3ad32950636.universe ? false : (this.mask & ~arg0_m9c86f3ad32950636.mask) == 0L;
      }
   }

   public boolean isEmpty() {
      return this.equals(EMPTY);
   }

   static FeatureFlagSet create(FeatureFlagUniverse arg0_m78b9867696fd4a87, Collection<FeatureFlag> arg1_m78b9867696fd4a87) {
      if (arg1_m78b9867696fd4a87.isEmpty()) {
         return EMPTY;
      }

      long local2_2_m78b9867696fd4a87 = computeMask(arg0_m78b9867696fd4a87, 0L, arg1_m78b9867696fd4a87);
      return new FeatureFlagSet(arg0_m78b9867696fd4a87, local2_2_m78b9867696fd4a87);
   }

   public boolean contains(FeatureFlag arg0_mc3484234347da647) {
      return this.universe != arg0_mc3484234347da647.universe ? false : (this.mask & arg0_mc3484234347da647.mask) != 0L;
   }

   public static FeatureFlagSet of(FeatureFlag arg0_m95b2837e1f0c61d6, FeatureFlag... arg1_m95b2837e1f0c61d6) {
      long local2_3_m95b2837e1f0c61d6 = arg1_m95b2837e1f0c61d6.length == 0
         ? arg0_m95b2837e1f0c61d6.mask
         : computeMask(arg0_m95b2837e1f0c61d6.universe, arg0_m95b2837e1f0c61d6.mask, Arrays.asList(arg1_m95b2837e1f0c61d6));
      return new FeatureFlagSet(arg0_m95b2837e1f0c61d6.universe, local2_3_m95b2837e1f0c61d6);
   }

   private FeatureFlagSet(@Nullable FeatureFlagUniverse arg0_me365001ae8b8a518, long arg1_me365001ae8b8a518) {
      this.universe = arg0_me365001ae8b8a518;
      this.mask = arg1_me365001ae8b8a518;
   }

   public static FeatureFlagSet of() {
      return EMPTY;
   }

   public boolean intersects(FeatureFlagSet arg0_mf3d8e33e26ed0606) {
      return this.universe != null && arg0_mf3d8e33e26ed0606.universe != null && this.universe == arg0_mf3d8e33e26ed0606.universe
         ? (this.mask & arg0_mf3d8e33e26ed0606.mask) != 0L
         : false;
   }

   @Override
   public int hashCode() {
      return (int)HashCommon.mix(this.mask);
   }
}

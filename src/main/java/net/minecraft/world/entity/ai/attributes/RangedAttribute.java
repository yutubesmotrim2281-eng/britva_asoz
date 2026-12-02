package net.minecraft.world.entity.ai.attributes;

import net.minecraft.util.Mth;

public class RangedAttribute extends Attribute {
   private final double minValue;
   private final double maxValue;

   public double getMinValue() {
      return this.minValue;
   }

   public double getMaxValue() {
      return this.maxValue;
   }

   @Override
   public double sanitizeValue(double arg0_m118a443634cec916) {
      return Double.isNaN(arg0_m118a443634cec916) ? this.minValue : Mth.clamp(arg0_m118a443634cec916, this.minValue, this.maxValue);
   }

   public RangedAttribute(String arg0_md363657fe0cdfaaf, double arg1_md363657fe0cdfaaf, double arg2_md363657fe0cdfaaf, double arg3_md363657fe0cdfaaf) {
      super(arg0_md363657fe0cdfaaf, arg1_md363657fe0cdfaaf);
      this.minValue = arg2_md363657fe0cdfaaf;
      this.maxValue = arg3_md363657fe0cdfaaf;
      if (arg2_md363657fe0cdfaaf > arg3_md363657fe0cdfaaf) {
         throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
      }

      if (arg1_md363657fe0cdfaaf < arg2_md363657fe0cdfaaf) {
         throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
      }

      if (arg1_md363657fe0cdfaaf > arg3_md363657fe0cdfaaf) {
         throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
      }
   }
}

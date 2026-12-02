package net.minecraft.util;

import net.minecraft.core.Direction;

public class SegmentedAnglePrecision {
   private final int mask;
   private final int precision;
   private final float degreeToAngle;
   private final float angleToDegree;

   public int getMask() {
      return this.mask;
   }

   public int fromDegreesWithTurns(float arg0_mcb75a5ab6a4a5838) {
      return Math.round(arg0_mcb75a5ab6a4a5838 * this.degreeToAngle);
   }

   public int normalize(int arg0_me762998f25dd65d4) {
      return arg0_me762998f25dd65d4 & this.mask;
   }

   public int fromDirection(Direction arg0_m97e74118cedc21c6) {
      if (arg0_m97e74118cedc21c6.getAxis().isVertical()) {
         return 0;
      }

      int local2_2_m97e74118cedc21c6 = arg0_m97e74118cedc21c6.get2DDataValue();
      return local2_2_m97e74118cedc21c6 << this.precision - 2;
   }

   public float toDegreesWithTurns(int arg0_m521f6086060fcbfb) {
      return arg0_m521f6086060fcbfb * this.angleToDegree;
   }

   public float toDegrees(int arg0_m42adc30fded1bfa5) {
      float local2_1_m42adc30fded1bfa5 = this.toDegreesWithTurns(this.normalize(arg0_m42adc30fded1bfa5));
      return local2_1_m42adc30fded1bfa5 >= 180.0F ? local2_1_m42adc30fded1bfa5 - 360.0F : local2_1_m42adc30fded1bfa5;
   }

   public SegmentedAnglePrecision(int arg0_mc3dac0832e766506) {
      if (arg0_mc3dac0832e766506 < 2) {
         throw new IllegalArgumentException("Precision cannot be less than 2 bits");
      }

      if (arg0_mc3dac0832e766506 > 30) {
         throw new IllegalArgumentException("Precision cannot be greater than 30 bits");
      }

      int local2_3_mc3dac0832e766506 = 1 << arg0_mc3dac0832e766506;
      this.mask = local2_3_mc3dac0832e766506 - 1;
      this.precision = arg0_mc3dac0832e766506;
      this.degreeToAngle = local2_3_mc3dac0832e766506 / 360.0F;
      this.angleToDegree = 360.0F / local2_3_mc3dac0832e766506;
   }

   public boolean isSameAxis(int arg0_mad281c837ed2e3f4, int arg1_mad281c837ed2e3f4) {
      int local3_1_mad281c837ed2e3f4 = this.getMask() >> 1;
      return (arg0_mad281c837ed2e3f4 & local3_1_mad281c837ed2e3f4) == (arg1_mad281c837ed2e3f4 & local3_1_mad281c837ed2e3f4);
   }

   public int fromDegrees(float arg0_mbc2ed9c7ca48e393) {
      return this.normalize(this.fromDegreesWithTurns(arg0_mbc2ed9c7ca48e393));
   }
}

package net.minecraft.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;

@OnlyIn(Dist.CLIENT)
public class ScrollWheelHandler {
   private double accumulatedScrollX;
   private double accumulatedScrollY;

   public Vector2i onMouseScroll(double arg0_mcc48e478b37fa585, double arg1_mcc48e478b37fa585) {
      if (this.accumulatedScrollX != 0.0 && Math.signum(arg0_mcc48e478b37fa585) != Math.signum(this.accumulatedScrollX)) {
         this.accumulatedScrollX = 0.0;
      }

      if (this.accumulatedScrollY != 0.0 && Math.signum(arg1_mcc48e478b37fa585) != Math.signum(this.accumulatedScrollY)) {
         this.accumulatedScrollY = 0.0;
      }

      this.accumulatedScrollX += arg0_mcc48e478b37fa585;
      this.accumulatedScrollY += arg1_mcc48e478b37fa585;
      int local5_3_mcc48e478b37fa585 = (int)this.accumulatedScrollX;
      int local6_4_mcc48e478b37fa585 = (int)this.accumulatedScrollY;
      if (local5_3_mcc48e478b37fa585 == 0 && local6_4_mcc48e478b37fa585 == 0) {
         return new Vector2i(0, 0);
      }

      this.accumulatedScrollX -= local5_3_mcc48e478b37fa585;
      this.accumulatedScrollY -= local6_4_mcc48e478b37fa585;
      return new Vector2i(local5_3_mcc48e478b37fa585, local6_4_mcc48e478b37fa585);
   }

   public static int getNextScrollWheelSelection(double arg0_med31ca4d90ec7220, int arg1_med31ca4d90ec7220, int arg2_med31ca4d90ec7220) {
      int local4_1_med31ca4d90ec7220 = (int)Math.signum(arg0_med31ca4d90ec7220);
      arg1_med31ca4d90ec7220 -= local4_1_med31ca4d90ec7220;
      arg1_med31ca4d90ec7220 = Math.max(-1, arg1_med31ca4d90ec7220);

      while (arg1_med31ca4d90ec7220 < 0) {
         arg1_med31ca4d90ec7220 += arg2_med31ca4d90ec7220;
      }

      while (arg1_med31ca4d90ec7220 >= arg2_med31ca4d90ec7220) {
         arg1_med31ca4d90ec7220 -= arg2_med31ca4d90ec7220;
      }

      return arg1_med31ca4d90ec7220;
   }
}

package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;

public interface Control {
   default float rotateTowards(float arg0_mcb8b50b1272c1be6, float arg1_mcb8b50b1272c1be6, float arg2_mcb8b50b1272c1be6) {
      float local4_1_mcb8b50b1272c1be6 = Mth.degreesDifference(arg0_mcb8b50b1272c1be6, arg1_mcb8b50b1272c1be6);
      float local5_2_mcb8b50b1272c1be6 = Mth.clamp(local4_1_mcb8b50b1272c1be6, -arg2_mcb8b50b1272c1be6, arg2_mcb8b50b1272c1be6);
      return arg0_mcb8b50b1272c1be6 + local5_2_mcb8b50b1272c1be6;
   }
}

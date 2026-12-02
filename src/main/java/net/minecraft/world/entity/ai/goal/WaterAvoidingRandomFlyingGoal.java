package net.minecraft.world.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;

public class WaterAvoidingRandomFlyingGoal extends WaterAvoidingRandomStrollGoal {
   public WaterAvoidingRandomFlyingGoal(PathfinderMob arg0_m5449d49ffb2d2440, double arg1_m5449d49ffb2d2440) {
      super(arg0_m5449d49ffb2d2440, arg1_m5449d49ffb2d2440);
   }

   @Nullable
   @Override
   protected Vec3 getPosition() {
      Vec3 local1_1_m07067a388b408b98 = this.mob.getViewVector(0.0F);
      int local2_2_m07067a388b408b98 = 8;
      Vec3 local3_3_m07067a388b408b98 = HoverRandomPos.getPos(
         this.mob, 8, 7, local1_1_m07067a388b408b98.x, local1_1_m07067a388b408b98.z, (float) (Math.PI / 2), 3, 1
      );
      return local3_3_m07067a388b408b98 != null
         ? local3_3_m07067a388b408b98
         : AirAndWaterRandomPos.getPos(this.mob, 8, 4, -2, local1_1_m07067a388b408b98.x, local1_1_m07067a388b408b98.z, (float) (Math.PI / 2));
   }
}

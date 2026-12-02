package net.minecraft.world.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class WaterAvoidingRandomStrollGoal extends RandomStrollGoal {
   public static final float PROBABILITY = 0.001F;
   protected final float probability;

   public WaterAvoidingRandomStrollGoal(PathfinderMob arg0_ma41f3507a8c7df30, double arg1_ma41f3507a8c7df30, float arg2_ma41f3507a8c7df30) {
      super(arg0_ma41f3507a8c7df30, arg1_ma41f3507a8c7df30);
      this.probability = arg2_ma41f3507a8c7df30;
   }

   @Nullable
   @Override
   protected Vec3 getPosition() {
      if (this.mob.isInWaterOrBubble()) {
         Vec3 local1_1_m138040886e72ad23 = LandRandomPos.getPos(this.mob, 15, 7);
         return local1_1_m138040886e72ad23 == null ? super.getPosition() : local1_1_m138040886e72ad23;
      } else {
         return this.mob.getRandom().nextFloat() >= this.probability ? LandRandomPos.getPos(this.mob, 10, 7) : super.getPosition();
      }
   }

   public WaterAvoidingRandomStrollGoal(PathfinderMob arg0_mfcea5355f5b660da, double arg1_mfcea5355f5b660da) {
      this(arg0_mfcea5355f5b660da, arg1_mfcea5355f5b660da, 0.001F);
   }
}

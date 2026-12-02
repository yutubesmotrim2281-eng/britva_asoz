package net.minecraft.world.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.phys.Vec3;

public class RandomSwimmingGoal extends RandomStrollGoal {
   public RandomSwimmingGoal(PathfinderMob arg0_mb6f0f555e996d8b2, double arg1_mb6f0f555e996d8b2, int arg2_mb6f0f555e996d8b2) {
      super(arg0_mb6f0f555e996d8b2, arg1_mb6f0f555e996d8b2, arg2_mb6f0f555e996d8b2);
   }

   @Nullable
   @Override
   protected Vec3 getPosition() {
      return BehaviorUtils.getRandomSwimmablePos(this.mob, 10, 7);
   }
}

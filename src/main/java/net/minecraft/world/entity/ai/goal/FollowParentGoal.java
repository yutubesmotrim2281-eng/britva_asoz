package net.minecraft.world.entity.ai.goal;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.entity.animal.Animal;

public class FollowParentGoal extends Goal {
   public static final int HORIZONTAL_SCAN_RANGE = 8;
   public static final int VERTICAL_SCAN_RANGE = 4;
   public static final int DONT_FOLLOW_IF_CLOSER_THAN = 3;
   private final Animal animal;
   @Nullable
   private Animal parent;
   private final double speedModifier;
   private int timeToRecalcPath;

   @Override
   public void start() {
      this.timeToRecalcPath = 0;
   }

   public FollowParentGoal(Animal arg0_m00453ebea589fcb4, double arg1_m00453ebea589fcb4) {
      this.animal = arg0_m00453ebea589fcb4;
      this.speedModifier = arg1_m00453ebea589fcb4;
   }

   @Override
   public void stop() {
      this.parent = null;
   }

   @Override
   public boolean canContinueToUse() {
      if (this.animal.getAge() >= 0) {
         return false;
      }

      if (!this.parent.isAlive()) {
         return false;
      }

      double local1_3_m4d7a9c9f9bf2174e = this.animal.distanceToSqr(this.parent);
      return !(local1_3_m4d7a9c9f9bf2174e < 9.0) && !(local1_3_m4d7a9c9f9bf2174e > 256.0);
   }

   @Override
   public boolean canUse() {
      if (this.animal.getAge() >= 0) {
         return false;
      }

      List<? extends Animal> local1_2_m29c6c04bd8e29cc4 = this.animal
         .level()
         .getEntitiesOfClass((Class<? extends Animal>)this.animal.getClass(), this.animal.getBoundingBox().inflate(8.0, 4.0, 8.0));
      Animal local2_3_m29c6c04bd8e29cc4 = null;
      double local3_4_m29c6c04bd8e29cc4 = Double.MAX_VALUE;

      for (Animal local6_6_m29c6c04bd8e29cc4 : local1_2_m29c6c04bd8e29cc4) {
         if (local6_6_m29c6c04bd8e29cc4.getAge() >= 0) {
            double local7_7_m29c6c04bd8e29cc4 = this.animal.distanceToSqr(local6_6_m29c6c04bd8e29cc4);
            if (!(local7_7_m29c6c04bd8e29cc4 > local3_4_m29c6c04bd8e29cc4)) {
               local3_4_m29c6c04bd8e29cc4 = local7_7_m29c6c04bd8e29cc4;
               local2_3_m29c6c04bd8e29cc4 = local6_6_m29c6c04bd8e29cc4;
            }
         }
      }

      if (local2_3_m29c6c04bd8e29cc4 == null) {
         return false;
      }

      if (local3_4_m29c6c04bd8e29cc4 < 9.0) {
         return false;
      }

      this.parent = local2_3_m29c6c04bd8e29cc4;
      return true;
   }

   @Override
   public void tick() {
      if (--this.timeToRecalcPath <= 0) {
         this.timeToRecalcPath = this.adjustedTickDelay(10);
         this.animal.getNavigation().moveTo(this.parent, this.speedModifier);
      }
   }
}

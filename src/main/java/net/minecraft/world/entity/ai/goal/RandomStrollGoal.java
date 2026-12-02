package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

public class RandomStrollGoal extends Goal {
   public static final int DEFAULT_INTERVAL = 120;
   protected final PathfinderMob mob;
   protected double wantedX;
   protected double wantedY;
   protected double wantedZ;
   protected final double speedModifier;
   protected int interval;
   protected boolean forceTrigger;
   private final boolean checkNoActionTime;

   @Nullable
   protected Vec3 getPosition() {
      return DefaultRandomPos.getPos(this.mob, 10, 7);
   }

   public RandomStrollGoal(PathfinderMob arg0_ma14388ad85059aaf, double arg1_ma14388ad85059aaf) {
      this(arg0_ma14388ad85059aaf, arg1_ma14388ad85059aaf, 120);
   }

   @Override
   public void stop() {
      this.mob.getNavigation().stop();
      super.stop();
   }

   public RandomStrollGoal(PathfinderMob arg0_mc552a2ec97b5b21a, double arg1_mc552a2ec97b5b21a, int arg2_mc552a2ec97b5b21a, boolean arg3_mc552a2ec97b5b21a) {
      this.mob = arg0_mc552a2ec97b5b21a;
      this.speedModifier = arg1_mc552a2ec97b5b21a;
      this.interval = arg2_mc552a2ec97b5b21a;
      this.checkNoActionTime = arg3_mc552a2ec97b5b21a;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public void start() {
      this.mob.getNavigation().moveTo(this.wantedX, this.wantedY, this.wantedZ, this.speedModifier);
   }

   @Override
   public boolean canContinueToUse() {
      return !this.mob.getNavigation().isDone() && !this.mob.hasControllingPassenger();
   }

   @Override
   public boolean canUse() {
      if (this.mob.hasControllingPassenger()) {
         return false;
      }

      if (!this.forceTrigger) {
         if (this.checkNoActionTime && this.mob.getNoActionTime() >= 100) {
            return false;
         }

         if (this.mob.getRandom().nextInt(reducedTickDelay(this.interval)) != 0) {
            return false;
         }
      }

      Vec3 local1_4_m075ba363437223b7 = this.getPosition();
      if (local1_4_m075ba363437223b7 == null) {
         return false;
      }

      this.wantedX = local1_4_m075ba363437223b7.x;
      this.wantedY = local1_4_m075ba363437223b7.y;
      this.wantedZ = local1_4_m075ba363437223b7.z;
      this.forceTrigger = false;
      return true;
   }

   public void setInterval(int arg0_me7ae5c8435a39eff) {
      this.interval = arg0_me7ae5c8435a39eff;
   }

   public void trigger() {
      this.forceTrigger = true;
   }

   public RandomStrollGoal(PathfinderMob arg0_m0c3462fa262532b6, double arg1_m0c3462fa262532b6, int arg2_m0c3462fa262532b6) {
      this(arg0_m0c3462fa262532b6, arg1_m0c3462fa262532b6, arg2_m0c3462fa262532b6, true);
   }
}

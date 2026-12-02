package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import javax.annotation.Nullable;

public class WrappedGoal extends Goal {
   private final Goal goal;
   private final int priority;
   private boolean isRunning;

   @Override
   public void start() {
      if (!this.isRunning) {
         this.isRunning = true;
         this.goal.start();
      }
   }

   public int getPriority() {
      return this.priority;
   }

   @Override
   public int hashCode() {
      return this.goal.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object arg0_mbfab030faad67b73) {
      if (this == arg0_mbfab030faad67b73) {
         return true;
      } else {
         return arg0_mbfab030faad67b73 != null && this.getClass() == arg0_mbfab030faad67b73.getClass()
            ? this.goal.equals(((WrappedGoal)arg0_mbfab030faad67b73).goal)
            : false;
      }
   }

   @Override
   public void setFlags(EnumSet<Goal.Flag> arg0_me3852590b518358a) {
      this.goal.setFlags(arg0_me3852590b518358a);
   }

   public Goal getGoal() {
      return this.goal;
   }

   @Override
   public boolean canContinueToUse() {
      return this.goal.canContinueToUse();
   }

   @Override
   public boolean requiresUpdateEveryTick() {
      return this.goal.requiresUpdateEveryTick();
   }

   @Override
   public void tick() {
      this.goal.tick();
   }

   @Override
   protected int adjustedTickDelay(int arg0_m3d08d43d1320350b) {
      return this.goal.adjustedTickDelay(arg0_m3d08d43d1320350b);
   }

   public boolean canBeReplacedBy(WrappedGoal arg0_ma41bc739011558fc) {
      return this.isInterruptable() && arg0_ma41bc739011558fc.getPriority() < this.getPriority();
   }

   public WrappedGoal(int arg0_mfbf64468618b2b29, Goal arg1_mfbf64468618b2b29) {
      this.priority = arg0_mfbf64468618b2b29;
      this.goal = arg1_mfbf64468618b2b29;
   }

   @Override
   public boolean isInterruptable() {
      return this.goal.isInterruptable();
   }

   @Override
   public EnumSet<Goal.Flag> getFlags() {
      return this.goal.getFlags();
   }

   @Override
   public boolean canUse() {
      return this.goal.canUse();
   }

   @Override
   public void stop() {
      if (this.isRunning) {
         this.isRunning = false;
         this.goal.stop();
      }
   }

   public boolean isRunning() {
      return this.isRunning;
   }
}

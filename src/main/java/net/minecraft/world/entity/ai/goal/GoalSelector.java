package net.minecraft.world.entity.ai.goal;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

public class GoalSelector {
   private static final WrappedGoal NO_GOAL = new WrappedGoal(Integer.MAX_VALUE, new Goal() {
      @Override
      public boolean canUse() {
         return false;
      }
   }) {
      @Override
      public boolean isRunning() {
         return false;
      }
   };
   private final Map<Goal.Flag, WrappedGoal> lockedFlags = new EnumMap<>(Goal.Flag.class);
   private final Set<WrappedGoal> availableGoals = new ObjectLinkedOpenHashSet<>();
   private final EnumSet<Goal.Flag> disabledFlags = EnumSet.noneOf(Goal.Flag.class);

   public void removeGoal(Goal arg0_m2d6d37bcfa535c6a) {
      for (WrappedGoal local3_2_m2d6d37bcfa535c6a : this.availableGoals) {
         if (local3_2_m2d6d37bcfa535c6a.getGoal() == arg0_m2d6d37bcfa535c6a && local3_2_m2d6d37bcfa535c6a.isRunning()) {
            local3_2_m2d6d37bcfa535c6a.stop();
         }
      }

      this.availableGoals.removeIf(arg1_meed19d1de17a83ee -> arg1_meed19d1de17a83ee.getGoal() == arg0_m2d6d37bcfa535c6a);
   }

   public void disableControlFlag(Goal.Flag arg0_m3d50ca74a882e598) {
      this.disabledFlags.add(arg0_m3d50ca74a882e598);
   }

   public void tick() {
      ProfilerFiller local1_1_m1252f3f3536ca043 = Profiler.get();
      local1_1_m1252f3f3536ca043.push("goalCleanup");

      for (WrappedGoal local3_3_m1252f3f3536ca043 : this.availableGoals) {
         if (local3_3_m1252f3f3536ca043.isRunning()
            && (goalContainsAnyFlags(local3_3_m1252f3f3536ca043, this.disabledFlags) || !local3_3_m1252f3f3536ca043.canContinueToUse())) {
            local3_3_m1252f3f3536ca043.stop();
         }
      }

      this.lockedFlags.entrySet().removeIf(arg0_m91869a9b0df1da34 -> !arg0_m91869a9b0df1da34.getValue().isRunning());
      local1_1_m1252f3f3536ca043.pop();
      local1_1_m1252f3f3536ca043.push("goalUpdate");

      for (WrappedGoal local3_8_m1252f3f3536ca043 : this.availableGoals) {
         if (!local3_8_m1252f3f3536ca043.isRunning()
            && !goalContainsAnyFlags(local3_8_m1252f3f3536ca043, this.disabledFlags)
            && goalCanBeReplacedForAllFlags(local3_8_m1252f3f3536ca043, this.lockedFlags)
            && local3_8_m1252f3f3536ca043.canUse()) {
            for (Goal.Flag local5_10_m1252f3f3536ca043 : local3_8_m1252f3f3536ca043.getFlags()) {
               WrappedGoal local6_11_m1252f3f3536ca043 = this.lockedFlags.getOrDefault(local5_10_m1252f3f3536ca043, NO_GOAL);
               local6_11_m1252f3f3536ca043.stop();
               this.lockedFlags.put(local5_10_m1252f3f3536ca043, local3_8_m1252f3f3536ca043);
            }

            local3_8_m1252f3f3536ca043.start();
         }
      }

      local1_1_m1252f3f3536ca043.pop();
      this.tickRunningGoals(true);
   }

   public Set<WrappedGoal> getAvailableGoals() {
      return this.availableGoals;
   }

   private static boolean goalContainsAnyFlags(WrappedGoal arg0_md39e1bbd001a82cf, EnumSet<Goal.Flag> arg1_md39e1bbd001a82cf) {
      for (Goal.Flag local3_2_md39e1bbd001a82cf : arg0_md39e1bbd001a82cf.getFlags()) {
         if (arg1_md39e1bbd001a82cf.contains(local3_2_md39e1bbd001a82cf)) {
            return true;
         }
      }

      return false;
   }

   private static boolean goalCanBeReplacedForAllFlags(WrappedGoal arg0_mad86020e64c5e051, Map<Goal.Flag, WrappedGoal> arg1_mad86020e64c5e051) {
      for (Goal.Flag local3_2_mad86020e64c5e051 : arg0_mad86020e64c5e051.getFlags()) {
         if (!arg1_mad86020e64c5e051.getOrDefault(local3_2_mad86020e64c5e051, NO_GOAL).canBeReplacedBy(arg0_mad86020e64c5e051)) {
            return false;
         }
      }

      return true;
   }

   public void tickRunningGoals(boolean arg0_mbf6adac096f439b1) {
      ProfilerFiller local2_1_mbf6adac096f439b1 = Profiler.get();
      local2_1_mbf6adac096f439b1.push("goalTick");

      for (WrappedGoal local4_3_mbf6adac096f439b1 : this.availableGoals) {
         if (local4_3_mbf6adac096f439b1.isRunning() && (arg0_mbf6adac096f439b1 || local4_3_mbf6adac096f439b1.requiresUpdateEveryTick())) {
            local4_3_mbf6adac096f439b1.tick();
         }
      }

      local2_1_mbf6adac096f439b1.pop();
   }

   public void setControlFlag(Goal.Flag arg0_m9878cd528a5d938f, boolean arg1_m9878cd528a5d938f) {
      if (arg1_m9878cd528a5d938f) {
         this.enableControlFlag(arg0_m9878cd528a5d938f);
      } else {
         this.disableControlFlag(arg0_m9878cd528a5d938f);
      }
   }

   public void addGoal(int arg0_m7354e15090a3bbfb, Goal arg1_m7354e15090a3bbfb) {
      this.availableGoals.add(new WrappedGoal(arg0_m7354e15090a3bbfb, arg1_m7354e15090a3bbfb));
   }

   public void enableControlFlag(Goal.Flag arg0_m112927b12891c8dc) {
      this.disabledFlags.remove(arg0_m112927b12891c8dc);
   }

   @VisibleForTesting
   public void removeAllGoals(Predicate<Goal> arg0_m81683791ef6ea992) {
      this.availableGoals.removeIf(arg1_m905f2167cd354c69 -> arg0_m81683791ef6ea992.test(arg1_m905f2167cd354c69.getGoal()));
   }
}

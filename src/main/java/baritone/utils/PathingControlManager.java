package baritone.utils;

import baritone.Baritone;
import baritone.api.event.events.TickEvent;
import baritone.api.event.listener.AbstractGameEventListener;
import baritone.api.pathing.calc.IPathingControlManager;
import baritone.api.pathing.goals.Goal;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.behavior.PathingBehavior;
import baritone.pathing.path.PathExecutor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;

public class PathingControlManager implements IPathingControlManager {
   private final Baritone baritone;
   private final HashSet<IBaritoneProcess> processes;
   private final List<IBaritoneProcess> active;
   private IBaritoneProcess inControlLastTick;
   private IBaritoneProcess inControlThisTick;
   private PathingCommand command;

   public boolean forceRevalidate(Goal arg0_mbeffb9cf9a603216) {
      PathExecutor local2_1_mbeffb9cf9a603216 = this.baritone.getPathingBehavior().getCurrent();
      if (local2_1_mbeffb9cf9a603216 != null) {
         return arg0_mbeffb9cf9a603216.isInGoal(local2_1_mbeffb9cf9a603216.getPath().getDest())
            ? false
            : !arg0_mbeffb9cf9a603216.equals(local2_1_mbeffb9cf9a603216.getPath().getGoal());
      } else {
         return false;
      }
   }

   private void postTick() {
      if (this.command != null) {
         PathingBehavior local1_2_m8276927fc61dae27 = this.baritone.getPathingBehavior();
         switch (this.command.commandType) {
            case FORCE_REVALIDATE_GOAL_AND_PATH:
               if (this.command.goal == null || this.forceRevalidate(this.command.goal) || this.revalidateGoal(this.command.goal)) {
                  local1_2_m8276927fc61dae27.softCancelIfSafe();
               }

               local1_2_m8276927fc61dae27.secretInternalSetGoalAndPath(this.command);
               break;
            case REVALIDATE_GOAL_AND_PATH:
               if (Baritone.settings().cancelOnGoalInvalidation.value && (this.command.goal == null || this.revalidateGoal(this.command.goal))) {
                  local1_2_m8276927fc61dae27.softCancelIfSafe();
               }

               local1_2_m8276927fc61dae27.secretInternalSetGoalAndPath(this.command);
         }
      }
   }

   @Override
   public void registerProcess(IBaritoneProcess arg0_m40f5c1e298313e84) {
      arg0_m40f5c1e298313e84.onLostControl();
      this.processes.add(arg0_m40f5c1e298313e84);
   }

   @Override
   public Optional<PathingCommand> mostRecentCommand() {
      return Optional.ofNullable(this.command);
   }

   public void cancelEverything() {
      this.inControlLastTick = null;
      this.inControlThisTick = null;
      this.command = null;
      this.active.clear();

      for (IBaritoneProcess local2_2_m1996c1b0e0eec684 : this.processes) {
         local2_2_m1996c1b0e0eec684.onLostControl();
         if (local2_2_m1996c1b0e0eec684.isActive() && !local2_2_m1996c1b0e0eec684.isTemporary()) {
            throw new IllegalStateException(local2_2_m1996c1b0e0eec684.displayName() + " stayed active after being cancelled");
         }
      }
   }

   public PathingCommand executeProcesses() {
      for (IBaritoneProcess local2_2_m00e98eb25e053553 : this.processes) {
         if (local2_2_m00e98eb25e053553.isActive()) {
            if (!this.active.contains(local2_2_m00e98eb25e053553)) {
               this.active.add(0, local2_2_m00e98eb25e053553);
            }
         } else {
            this.active.remove(local2_2_m00e98eb25e053553);
         }
      }

      this.active.sort(Comparator.comparingDouble(IBaritoneProcess::priority).reversed());
      Iterator<IBaritoneProcess> local1_6_m00e98eb25e053553 = this.active.iterator();

      while (local1_6_m00e98eb25e053553.hasNext()) {
         IBaritoneProcess local2_7_m00e98eb25e053553 = local1_6_m00e98eb25e053553.next();
         PathingCommand local3_10_m00e98eb25e053553 = local2_7_m00e98eb25e053553.onTick(
            Objects.equals(local2_7_m00e98eb25e053553, this.inControlLastTick) && this.baritone.getPathingBehavior().calcFailedLastTick(),
            this.baritone.getPathingBehavior().isSafeToCancel()
         );
         if (local3_10_m00e98eb25e053553 == null) {
            if (local2_7_m00e98eb25e053553.isActive()) {
               throw new IllegalStateException(local2_7_m00e98eb25e053553.displayName() + " actively returned null PathingCommand");
            }
         } else if (local3_10_m00e98eb25e053553.commandType != PathingCommandType.DEFER) {
            this.inControlThisTick = local2_7_m00e98eb25e053553;
            if (!local2_7_m00e98eb25e053553.isTemporary()) {
               local1_6_m00e98eb25e053553.forEachRemaining(IBaritoneProcess::onLostControl);
            }

            return local3_10_m00e98eb25e053553;
         }
      }

      return null;
   }

   @Override
   public Optional<IBaritoneProcess> mostRecentInControl() {
      return Optional.ofNullable(this.inControlThisTick);
   }

   public PathingControlManager(Baritone arg0_m0bd887d123da4d40) {
      this.baritone = arg0_m0bd887d123da4d40;
      this.processes = new HashSet<>();
      this.active = new ArrayList<>();
      arg0_m0bd887d123da4d40.getGameEventHandler().registerEventListener(new AbstractGameEventListener() {
         @Override
         public void onTick(TickEvent arg0_m355ba8546a2ebed5) {
            if (arg0_m355ba8546a2ebed5.getType() == TickEvent.Type.IN) {
               PathingControlManager.this.postTick();
            }
         }
      });
   }

   public boolean revalidateGoal(Goal arg0_m98e49fe16aaff3ad) {
      PathExecutor local2_1_m98e49fe16aaff3ad = this.baritone.getPathingBehavior().getCurrent();
      if (local2_1_m98e49fe16aaff3ad != null) {
         Goal local3_2_m98e49fe16aaff3ad = local2_1_m98e49fe16aaff3ad.getPath().getGoal();
         BlockPos local4_3_m98e49fe16aaff3ad = local2_1_m98e49fe16aaff3ad.getPath().getDest();
         if (local3_2_m98e49fe16aaff3ad.isInGoal(local4_3_m98e49fe16aaff3ad) && !arg0_m98e49fe16aaff3ad.isInGoal(local4_3_m98e49fe16aaff3ad)) {
            return true;
         }
      }

      return false;
   }

   public void preTick() {
      this.inControlLastTick = this.inControlThisTick;
      this.inControlThisTick = null;
      PathingBehavior local1_1_m53b06a5c5c14c662 = this.baritone.getPathingBehavior();
      this.command = this.executeProcesses();
      if (this.command == null) {
         local1_1_m53b06a5c5c14c662.cancelSegmentIfSafe();
         local1_1_m53b06a5c5c14c662.secretInternalSetGoal(null);
      } else {
         if (!Objects.equals(this.inControlThisTick, this.inControlLastTick)
            && this.command.commandType != PathingCommandType.REQUEST_PAUSE
            && this.inControlLastTick != null
            && !this.inControlLastTick.isTemporary()) {
            local1_1_m53b06a5c5c14c662.cancelSegmentIfSafe();
         }

         switch (this.command.commandType) {
            case SET_GOAL_AND_PAUSE:
               local1_1_m53b06a5c5c14c662.secretInternalSetGoalAndPath(this.command);
            case REQUEST_PAUSE:
               local1_1_m53b06a5c5c14c662.requestPause();
               break;
            case CANCEL_AND_SET_GOAL:
               local1_1_m53b06a5c5c14c662.secretInternalSetGoal(this.command.goal);
               local1_1_m53b06a5c5c14c662.cancelSegmentIfSafe();
               break;
            case FORCE_REVALIDATE_GOAL_AND_PATH:
            case REVALIDATE_GOAL_AND_PATH:
               if (!local1_1_m53b06a5c5c14c662.isPathing() && !local1_1_m53b06a5c5c14c662.getInProgress().isPresent()) {
                  local1_1_m53b06a5c5c14c662.secretInternalSetGoalAndPath(this.command);
               }
               break;
            case SET_GOAL_AND_PATH:
               if (this.command.goal != null) {
                  local1_1_m53b06a5c5c14c662.secretInternalSetGoalAndPath(this.command);
               }
               break;
            default:
               throw new IllegalStateException("Unexpected command type " + this.command.commandType);
         }
      }
   }
}

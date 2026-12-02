package baritone.behavior;

import baritone.Baritone;
import baritone.api.behavior.IPathingBehavior;
import baritone.api.event.events.PathEvent;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.events.SprintStateEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalRunAway;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.process.PathingCommand;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.PathCalculationResult;
import baritone.api.utils.input.Input;
import baritone.api.utils.interfaces.IGoalRenderPos;
import baritone.pathing.calc.AStarPathFinder;
import baritone.pathing.calc.AbstractNodeCostSearch;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.path.PathExecutor;
import baritone.utils.InputOverrideHandler;
import baritone.utils.PathRenderer;
import baritone.utils.PathingCommandContext;
import baritone.utils.pathing.Favoring;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.core.BlockPos;
import sg.MovementTraceRecorder;

public final class PathingBehavior extends Behavior implements IPathingBehavior, Helper {
   private PathExecutor current;
   private PathExecutor next;
   private Goal goal;
   private CalculationContext context;
   private int ticksElapsedSoFar;
   private BetterBlockPos startPosition;
   private boolean safeToCancel;
   private boolean pauseRequestedLastTick;
   private boolean unpausedLastTick;
   private boolean pausedThisTick;
   private boolean cancelRequested;
   private boolean calcFailedLastTick;
   private volatile AbstractNodeCostSearch inProgress;
   private final Object pathCalcLock = new Object();
   private final Object pathPlanLock = new Object();
   private boolean lastAutoJump;
   private BetterBlockPos expectedSegmentStart;
   private volatile boolean retargetPending;
   private volatile AbstractNodeCostSearch retargetOwner;
   private final LinkedBlockingQueue<PathEvent> toDispatch = new LinkedBlockingQueue<>();
   private volatile Goal lastFailedGoal;
   private volatile long lastFailedAt;

   private void dispatchEvents() {
      ArrayList<PathEvent> local1_1_m3f7a46747133fe7f = new ArrayList<>();
      this.toDispatch.drainTo(local1_1_m3f7a46747133fe7f);
      this.calcFailedLastTick = local1_1_m3f7a46747133fe7f.contains(PathEvent.CALC_FAILED);

      for (PathEvent local3_3_m3f7a46747133fe7f : local1_1_m3f7a46747133fe7f) {
         this.baritone.getGameEventHandler().onPathEvent(local3_3_m3f7a46747133fe7f);
      }
   }

   public long lastFailedAt() {
      return this.lastFailedAt;
   }

   private void tickPath() {
      this.pausedThisTick = false;
      if (this.pauseRequestedLastTick && this.safeToCancel) {
         this.pauseRequestedLastTick = false;
         if (this.unpausedLastTick) {
            this.baritone.getInputOverrideHandler().clearAllKeys();
            this.baritone.getInputOverrideHandler().getBlockBreakHelper().stopBreakingBlock();
         }

         this.unpausedLastTick = false;
         this.pausedThisTick = true;
      } else {
         this.unpausedLastTick = true;
         if (this.cancelRequested) {
            this.cancelRequested = false;
            this.baritone.getInputOverrideHandler().clearAllKeys();
         }

         synchronized (this.pathPlanLock) {
            synchronized (this.pathCalcLock) {
               if (this.inProgress != null) {
                  BetterBlockPos local3_6_mb170b4d02d37ba02 = this.inProgress.getStart();
                  Optional<IPath> local4_7_mb170b4d02d37ba02 = this.inProgress.bestPathSoFar();
                  if (!this.retargetPending
                     && (this.current == null || !this.current.getPath().getDest().equals(local3_6_mb170b4d02d37ba02))
                     && !local3_6_mb170b4d02d37ba02.equals(this.ctx.playerFeet())
                     && !local3_6_mb170b4d02d37ba02.equals(this.expectedSegmentStart)
                     && (
                        !local4_7_mb170b4d02d37ba02.isPresent()
                           || !local4_7_mb170b4d02d37ba02.get().positions().contains(this.ctx.playerFeet())
                              && !local4_7_mb170b4d02d37ba02.get().positions().contains(this.expectedSegmentStart)
                     )) {
                     this.inProgress.cancel();
                  }
               }
            }

            if (this.current != null) {
               this.safeToCancel = this.current.onTick();
               if (this.current.failed() || this.current.finished()) {
                  this.current = null;
                  if (this.goal != null && !this.goal.isInGoal(this.ctx.playerFeet())) {
                     if (this.next != null
                        && !this.next.getPath().positions().contains(this.ctx.playerFeet())
                        && !this.next.getPath().positions().contains(this.expectedSegmentStart)) {
                        this.logDebug("Discarding next path as it does not contain current position");
                        this.queuePathEvent(PathEvent.DISCARD_NEXT);
                        this.next = null;
                     }

                     if (this.next != null) {
                        this.logDebug("Continuing on to planned next path");
                        this.queuePathEvent(PathEvent.CONTINUING_ONTO_PLANNED_NEXT);
                        this.current = this.next;
                        this.next = null;
                        this.current.onTick();
                     } else {
                        synchronized (this.pathCalcLock) {
                           if (this.inProgress != null) {
                              this.queuePathEvent(PathEvent.PATH_FINISHED_NEXT_STILL_CALCULATING);
                              return;
                           }

                           this.queuePathEvent(PathEvent.CALC_STARTED);
                           this.findPathInNewThread(this.expectedSegmentStart, true, this.context);
                        }
                     }
                  } else {
                     this.logDebug("All done. At " + this.goal);
                     this.queuePathEvent(PathEvent.AT_GOAL);
                     this.next = null;
                     if (Baritone.settings().disconnectOnArrival.value) {
                        this.ctx.world().disconnect();
                     }
                  }
               } else if (this.safeToCancel && this.next != null && this.next.snipsnapifpossible()) {
                  this.logDebug("Splicing into planned next path early...");
                  this.queuePathEvent(PathEvent.SPLICING_ONTO_NEXT_EARLY);
                  this.current = this.next;
                  this.next = null;
                  this.current.onTick();
               } else {
                  if (Baritone.settings().splicePath.value) {
                     this.current = this.current.trySplice(this.next);
                  }

                  if (this.next != null && this.current.getPath().getDest().equals(this.next.getPath().getDest())) {
                     this.next = null;
                  }

                  synchronized (this.pathCalcLock) {
                     if (this.inProgress != null) {
                        return;
                     }

                     if (this.next != null) {
                        return;
                     }

                     if (this.goal == null || this.goal.isInGoal(this.current.getPath().getDest())) {
                        return;
                     }

                     if (this.ticksRemainingInSegment(false).get() < Baritone.settings().planningTickLookahead.value.intValue()) {
                        this.logDebug("Path almost over. Planning ahead...");
                        this.queuePathEvent(PathEvent.NEXT_SEGMENT_CALC_STARTED);
                        this.findPathInNewThread(this.current.getPath().getDest(), false, this.context);
                     }
                  }
               }
            }
         }
      }
   }

   public CalculationContext secretInternalGetCalculationContext() {
      return this.context;
   }

   public PathingBehavior(Baritone arg0_m3c0d56527efafccb) {
      super(arg0_m3c0d56527efafccb);
   }

   @Override
   public void onPlayerUpdate(PlayerUpdateEvent arg0_ma60dc662d6b7a9e0) {
      if (this.current != null) {
         switch (arg0_ma60dc662d6b7a9e0.getState()) {
            case PRE:
               this.lastAutoJump = this.ctx.minecraft().options.autoJump().get();
               this.ctx.minecraft().options.autoJump().set(false);
               break;
            case POST:
               this.ctx.minecraft().options.autoJump().set(this.lastAutoJump);
         }
      }
   }

   public void secretInternalSegmentCancel() {
      this.queuePathEvent(PathEvent.CANCELED);
      this.retargetPending = false;
      this.retargetOwner = null;
      synchronized (this.pathPlanLock) {
         this.getInProgress().ifPresent(AbstractNodeCostSearch::cancel);
         if (this.current != null) {
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "seg-cancel");
            this.current = null;
            this.next = null;
            this.baritone.getInputOverrideHandler().clearAllKeys();
            this.baritone.getInputOverrideHandler().getBlockBreakHelper().stopBreakingBlock();
         }
      }
   }

   public PathExecutor getCurrent() {
      return this.current;
   }

   public BetterBlockPos pathStart() {
      BetterBlockPos local1_1_ma54f399d92fbba54 = this.ctx.playerFeet();
      if (this.baritone.isCreativeFlyAllowed() && this.ctx.player().getAbilities().flying) {
         return local1_1_ma54f399d92fbba54;
      }

      if (Baritone.settings().humanSwim.value
         && this.ctx.player().onGround()
         && this.ctx.player().isInWater()
         && MovementHelper.isWater(this.ctx, local1_1_ma54f399d92fbba54)
         && MovementHelper.isWater(this.ctx, local1_1_ma54f399d92fbba54.above())) {
         BetterBlockPos local2_3_ma54f399d92fbba54 = local1_1_ma54f399d92fbba54;

         for (int local3_4_ma54f399d92fbba54 = 0;
            local3_4_ma54f399d92fbba54 < 3 && MovementHelper.isWater(this.ctx, local2_3_ma54f399d92fbba54.above());
            local3_4_ma54f399d92fbba54++
         ) {
            local2_3_ma54f399d92fbba54 = local2_3_ma54f399d92fbba54.above();
         }

         return local2_3_ma54f399d92fbba54;
      } else {
         if (!MovementHelper.canWalkOn(this.ctx, local1_1_ma54f399d92fbba54.below())) {
            boolean local2_9_ma54f399d92fbba54 = !this.ctx.player().onGround()
               && this.ctx.player().getDeltaMovement().y <= 0.0
               && this.ctx.player().position().y - local1_1_ma54f399d92fbba54.y < 0.5;
            if (this.ctx.player().onGround() || local2_9_ma54f399d92fbba54) {
               double local3_11_ma54f399d92fbba54 = this.ctx.player().position().x;
               double local5_12_ma54f399d92fbba54 = this.ctx.player().position().z;
               ArrayList<BetterBlockPos> local7_13_ma54f399d92fbba54 = new ArrayList<>();

               for (int local8_14_ma54f399d92fbba54 = -1; local8_14_ma54f399d92fbba54 <= 1; local8_14_ma54f399d92fbba54++) {
                  for (int local9_15_ma54f399d92fbba54 = -1; local9_15_ma54f399d92fbba54 <= 1; local9_15_ma54f399d92fbba54++) {
                     local7_13_ma54f399d92fbba54.add(
                        new BetterBlockPos(
                           local1_1_ma54f399d92fbba54.x + local8_14_ma54f399d92fbba54,
                           local1_1_ma54f399d92fbba54.y,
                           local1_1_ma54f399d92fbba54.z + local9_15_ma54f399d92fbba54
                        )
                     );
                  }
               }

               local7_13_ma54f399d92fbba54.sort(
                  Comparator.comparingDouble(
                     arg2_ma22ef218798a0f72 -> (arg2_ma22ef218798a0f72.x + 0.5 - local3_11_ma54f399d92fbba54)
                           * (arg2_ma22ef218798a0f72.x + 0.5 - local3_11_ma54f399d92fbba54)
                        + (arg2_ma22ef218798a0f72.z + 0.5 - local5_12_ma54f399d92fbba54) * (arg2_ma22ef218798a0f72.z + 0.5 - local5_12_ma54f399d92fbba54)
                  )
               );

               for (int local8_18_ma54f399d92fbba54 = 0; local8_18_ma54f399d92fbba54 < 4; local8_18_ma54f399d92fbba54++) {
                  BetterBlockPos local9_19_ma54f399d92fbba54 = local7_13_ma54f399d92fbba54.get(local8_18_ma54f399d92fbba54);
                  double local10_20_ma54f399d92fbba54 = Math.abs(local9_19_ma54f399d92fbba54.x + 0.5 - local3_11_ma54f399d92fbba54);
                  double local12_21_ma54f399d92fbba54 = Math.abs(local9_19_ma54f399d92fbba54.z + 0.5 - local5_12_ma54f399d92fbba54);
                  if ((!(local10_20_ma54f399d92fbba54 > 0.8) || !(local12_21_ma54f399d92fbba54 > 0.8))
                     && MovementHelper.canWalkOn(this.ctx, local9_19_ma54f399d92fbba54.below())
                     && MovementHelper.canWalkThrough(this.ctx, local9_19_ma54f399d92fbba54)
                     && MovementHelper.canWalkThrough(this.ctx, local9_19_ma54f399d92fbba54.above())) {
                     return local9_19_ma54f399d92fbba54;
                  }
               }
            }

            if (!this.ctx.player().onGround() && MovementHelper.canWalkOn(this.ctx, local1_1_ma54f399d92fbba54.below().below())) {
               return local1_1_ma54f399d92fbba54.below();
            }
         }

         return local1_1_ma54f399d92fbba54;
      }
   }

   private void resetEstimatedTicksToGoal() {
      this.resetEstimatedTicksToGoal(this.expectedSegmentStart);
   }

   public boolean cancelSegmentIfSafe() {
      if (this.isSafeToCancel()) {
         this.secretInternalSegmentCancel();
         return true;
      } else {
         return false;
      }
   }

   public boolean calcFailedLastTick() {
      return this.calcFailedLastTick;
   }

   public boolean secretInternalSetGoalAndPath(PathingCommand arg0_m5e292723dba4c1c2) {
      this.secretInternalSetGoal(arg0_m5e292723dba4c1c2.goal);
      if (arg0_m5e292723dba4c1c2 instanceof PathingCommandContext) {
         this.context = ((PathingCommandContext)arg0_m5e292723dba4c1c2).desiredCalcContext;
      } else {
         this.context = new CalculationContext(this.baritone, true);
      }

      if (this.goal == null) {
         return false;
      }

      if (this.goal.isInGoal(this.ctx.playerFeet())) {
         return false;
      }

      synchronized (this.pathPlanLock) {
         if (this.current != null) {
            return false;
         }

         boolean var10000;
         synchronized (this.pathCalcLock) {
            if (this.inProgress != null) {
               return false;
            }

            this.queuePathEvent(PathEvent.CALC_STARTED);
            this.findPathInNewThread(this.expectedSegmentStart, true, this.context);
            var10000 = true;
         }

         return var10000;
      }
   }

   private void findPathInNewThread(BlockPos arg0_m9651f80563984b15, boolean arg1_m9651f80563984b15, CalculationContext arg2_m9651f80563984b15) {
      if (!Thread.holdsLock(this.pathCalcLock)) {
         throw new IllegalStateException("Must be called with synchronization on pathCalcLock");
      }

      if (this.inProgress != null) {
         throw new IllegalStateException("Already doing it");
      }

      if (!arg2_m9651f80563984b15.safeForThreadedUse) {
         throw new IllegalStateException("Improper context thread safety level");
      }

      Goal local4_4_m9651f80563984b15 = this.goal;
      if (local4_4_m9651f80563984b15 == null) {
         this.logDebug("no goal");
      } else {
         long local5_6_m9651f80563984b15;
         long local7_7_m9651f80563984b15;
         if (this.current == null) {
            local5_6_m9651f80563984b15 = Baritone.settings().primaryTimeoutMS.value;
            local7_7_m9651f80563984b15 = Baritone.settings().failureTimeoutMS.value;
         } else {
            local5_6_m9651f80563984b15 = Baritone.settings().planAheadPrimaryTimeoutMS.value;
            local7_7_m9651f80563984b15 = Baritone.settings().planAheadFailureTimeoutMS.value;
         }

         Goal local9_11_m9651f80563984b15 = this.baritone.getWalkHumanizer().shapeGoal(arg0_m9651f80563984b15, local4_4_m9651f80563984b15);
         AbstractNodeCostSearch local10_14_m9651f80563984b15 = this.createPathfinder(
            arg0_m9651f80563984b15, local9_11_m9651f80563984b15, this.current == null ? null : this.current.getPath(), arg2_m9651f80563984b15
         );
         if (!Objects.equals(local10_14_m9651f80563984b15.getGoal(), local9_11_m9651f80563984b15)) {
            this.logDebug("Simplifying " + local9_11_m9651f80563984b15.getClass() + " to GoalXZ due to distance");
         }

         this.inProgress = local10_14_m9651f80563984b15;
         sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "calc-start" + (this.current == null ? " (stand)" : " (ahead)"));
         Baritone.getExecutor()
            .execute(
               () -> {
                  if (arg1_m9651f80563984b15) {
                     this.logDebug("Starting to search for path from " + arg0_m9651f80563984b15 + " to " + local4_4_m9651f80563984b15);
                  }

                  PathCalculationResult local11_2_ma963dfa8ec022b48 = local10_14_m9651f80563984b15.calculate(
                     local5_6_m9651f80563984b15, local7_7_m9651f80563984b15
                  );
                  synchronized (this.pathPlanLock) {
                     if (local9_11_m9651f80563984b15 == local4_4_m9651f80563984b15
                        || !local11_2_ma963dfa8ec022b48.getPath().isEmpty()
                        || local11_2_ma963dfa8ec022b48.getType() == PathCalculationResult.Type.CANCELLATION
                        || local11_2_ma963dfa8ec022b48.getType() == PathCalculationResult.Type.EXCEPTION
                        || this.retargetPending && this.retargetOwner == local10_14_m9651f80563984b15) {
                        Optional<PathExecutor> local13_12_ma963dfa8ec022b48 = local11_2_ma963dfa8ec022b48.getPath()
                           .map(arg0_m57a3b9ba8b7f723b -> new PathExecutor(this, arg0_m57a3b9ba8b7f723b));
                        if (this.retargetPending && this.retargetOwner == local10_14_m9651f80563984b15) {
                           this.retargetPending = false;
                           this.retargetOwner = null;
                           BetterBlockPos local14_13_ma963dfa8ec022b48 = this.ctx.playerFeet();
                           if (local13_12_ma963dfa8ec022b48.isPresent()
                              && (
                                 local13_12_ma963dfa8ec022b48.get().snapTo(local14_13_ma963dfa8ec022b48)
                                    || local13_12_ma963dfa8ec022b48.get().snapTo(this.retargetStart())
                              )) {
                              this.queuePathEvent(PathEvent.CALC_FINISHED_NOW_EXECUTING);
                              if (this.current != null) {
                                 local13_12_ma963dfa8ec022b48.get().inheritSprint(this.current);
                              }

                              this.current = local13_12_ma963dfa8ec022b48.get();
                              this.next = null;
                              this.resetEstimatedTicksToGoal(arg0_m9651f80563984b15);
                              sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "retarget-swap");
                           } else if (this.current != null) {
                              this.logDebug("Retarget path misses our position, falling back to soft cancel");
                              sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "retarget-miss");
                              this.current = null;
                              this.next = null;
                              this.cancelRequested = true;
                           }
                        } else if (this.current == null) {
                           if (local13_12_ma963dfa8ec022b48.isPresent()) {
                              if (local13_12_ma963dfa8ec022b48.get().getPath().positions().contains(this.expectedSegmentStart)) {
                                 this.queuePathEvent(PathEvent.CALC_FINISHED_NOW_EXECUTING);
                                 this.current = local13_12_ma963dfa8ec022b48.get();
                                 this.resetEstimatedTicksToGoal(arg0_m9651f80563984b15);
                              } else {
                                 this.logDebug("Warning: discarding orphan path segment with incorrect start");
                              }
                           } else if (local11_2_ma963dfa8ec022b48.getType() != PathCalculationResult.Type.CANCELLATION
                              && local11_2_ma963dfa8ec022b48.getType() != PathCalculationResult.Type.EXCEPTION) {
                              this.lastFailedGoal = local4_4_m9651f80563984b15;
                              this.lastFailedAt = System.currentTimeMillis();
                              this.queuePathEvent(PathEvent.CALC_FAILED);
                           }
                        } else if (this.next == null) {
                           if (local13_12_ma963dfa8ec022b48.isPresent()) {
                              if (local13_12_ma963dfa8ec022b48.get().getPath().getSrc().equals(this.current.getPath().getDest())) {
                                 this.queuePathEvent(PathEvent.NEXT_SEGMENT_CALC_FINISHED);
                                 this.next = local13_12_ma963dfa8ec022b48.get();
                              } else {
                                 this.logDebug("Warning: discarding orphan next segment with incorrect start");
                              }
                           } else {
                              this.queuePathEvent(PathEvent.NEXT_CALC_FAILED);
                           }
                        } else {
                           this.logDirect("Warning: PathingBehaivor illegal state! Discarding invalid path!");
                        }

                        if (arg1_m9651f80563984b15 && this.current != null && this.current.getPath() != null) {
                           if (local4_4_m9651f80563984b15.isInGoal(this.current.getPath().getDest())) {
                              this.logDebug(
                                 "Finished finding a path from "
                                    + arg0_m9651f80563984b15
                                    + " to "
                                    + local4_4_m9651f80563984b15
                                    + ". "
                                    + this.current.getPath().getNumNodesConsidered()
                                    + " nodes considered"
                              );
                           } else {
                              this.logDebug(
                                 "Found path segment from "
                                    + arg0_m9651f80563984b15
                                    + " towards "
                                    + local4_4_m9651f80563984b15
                                    + ". "
                                    + this.current.getPath().getNumNodesConsidered()
                                    + " nodes considered"
                              );
                           }
                        }

                        synchronized (this.pathCalcLock) {
                           this.inProgress = null;
                        }
                     } else {
                        this.baritone.getWalkHumanizer().carrotFailed();
                        synchronized (this.pathCalcLock) {
                           this.inProgress = null;
                           this.findPathInNewThread(arg0_m9651f80563984b15, arg1_m9651f80563984b15, arg2_m9651f80563984b15);
                        }
                     }
                  }
               }
            );
      }
   }

   @Override
   public void onRenderPass(RenderEvent arg0_m0d2e41d80497da60) {
      PathRenderer.render(arg0_m0d2e41d80497da60, this);
   }

   public boolean isSafeToCancel() {
      return this.current != null ? this.safeToCancel : !this.baritone.getElytraProcess().isActive() || this.baritone.getElytraProcess().isSafeToCancel();
   }

   public void secretInternalSetGoal(Goal arg0_m489baa6e59ec5c53) {
      this.goal = arg0_m489baa6e59ec5c53;
   }

   public void requestPause() {
      this.pauseRequestedLastTick = true;
   }

   public void softCancelIfSafe() {
      synchronized (this.pathPlanLock) {
         this.getInProgress().ifPresent(AbstractNodeCostSearch::cancel);
         if (!this.isSafeToCancel()) {
            return;
         }

         if (this.current != null) {
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "soft-cancel");
         }

         this.current = null;
         this.next = null;
      }

      this.cancelRequested = true;
   }

   public PathExecutor getNext() {
      return this.next;
   }

   private AbstractNodeCostSearch createPathfinder(
      BlockPos arg0_m09bed6f044988827, Goal arg1_m09bed6f044988827, IPath arg2_m09bed6f044988827, CalculationContext arg3_m09bed6f044988827
   ) {
      Goal local5_1_m09bed6f044988827 = arg1_m09bed6f044988827;
      if (Baritone.settings().simplifyUnloadedYCoord.value && arg1_m09bed6f044988827 instanceof IGoalRenderPos) {
         BlockPos local6_2_m09bed6f044988827 = ((IGoalRenderPos)arg1_m09bed6f044988827).getGoalPos();
         if (!arg3_m09bed6f044988827.bsi.worldContainsLoadedChunk(local6_2_m09bed6f044988827.getX(), local6_2_m09bed6f044988827.getZ())) {
            local5_1_m09bed6f044988827 = new GoalXZ(local6_2_m09bed6f044988827.getX(), local6_2_m09bed6f044988827.getZ());
         }
      }

      IPath local6_6_m09bed6f044988827 = arg1_m09bed6f044988827 instanceof GoalRunAway ? null : arg2_m09bed6f044988827;
      Favoring local7_7_m09bed6f044988827 = new Favoring(
         arg3_m09bed6f044988827.getBaritone().getPlayerContext(), local6_6_m09bed6f044988827, arg3_m09bed6f044988827
      );
      BetterBlockPos local8_8_m09bed6f044988827 = this.ctx.playerFeet();
      BetterBlockPos local9_9_m09bed6f044988827 = new BetterBlockPos(arg0_m09bed6f044988827);
      BlockPos local10_10_m09bed6f044988827 = local8_8_m09bed6f044988827.subtract(local9_9_m09bed6f044988827);
      if (local8_8_m09bed6f044988827.getY() == local9_9_m09bed6f044988827.getY()
         && Math.abs(local10_10_m09bed6f044988827.getX()) <= 1
         && Math.abs(local10_10_m09bed6f044988827.getZ()) <= 1) {
         local9_9_m09bed6f044988827 = local8_8_m09bed6f044988827;
      }

      return new AStarPathFinder(
         local9_9_m09bed6f044988827,
         arg0_m09bed6f044988827.getX(),
         arg0_m09bed6f044988827.getY(),
         arg0_m09bed6f044988827.getZ(),
         local5_1_m09bed6f044988827,
         local7_7_m09bed6f044988827,
         arg3_m09bed6f044988827
      );
   }

   private void resetEstimatedTicksToGoal(BlockPos arg0_mf7c9984e41c52cd1) {
      this.resetEstimatedTicksToGoal(new BetterBlockPos(arg0_mf7c9984e41c52cd1));
   }

   public boolean isRetargetPending() {
      return this.retargetPending;
   }

   @Override
   public void forceCancel() {
      this.cancelEverything();
      this.secretInternalSegmentCancel();
      synchronized (this.pathCalcLock) {
         this.inProgress = null;
      }
   }

   @Override
   public void onPlayerSprintState(SprintStateEvent arg0_m279435a740b42afe) {
      if (this.isPathing()) {
         arg0_m279435a740b42afe.setState(this.current.isSprinting());
      } else if (InputOverrideHandler.MODULE_SPRINT && this.baritone.getInputOverrideHandler().moduleDrives()) {
         arg0_m279435a740b42afe.setState(this.baritone.getInputOverrideHandler().isInputForcedDown(Input.SPRINT));
      }
   }

   public boolean secretInternalRetarget(Goal arg0_m59924e8b8340e2d6) {
      this.secretInternalSetGoal(arg0_m59924e8b8340e2d6);
      this.context = new CalculationContext(this.baritone, true);
      if (arg0_m59924e8b8340e2d6 != null && !arg0_m59924e8b8340e2d6.isInGoal(this.ctx.playerFeet())) {
         synchronized (this.pathPlanLock) {
            boolean var10000;
            synchronized (this.pathCalcLock) {
               if (this.current == null) {
                  if (this.inProgress != null) {
                     this.inProgress.cancel();
                     this.inProgress = null;
                  }

                  this.queuePathEvent(PathEvent.CALC_STARTED);
                  this.findPathInNewThread(this.expectedSegmentStart, true, this.context);
                  return true;
               }

               if (this.inProgress != null) {
                  this.inProgress.cancel();
                  this.inProgress = null;
               }

               this.next = null;
               this.retargetPending = true;
               this.queuePathEvent(PathEvent.CALC_STARTED);
               this.findPathInNewThread(this.retargetStart(), false, this.context);
               this.retargetOwner = this.inProgress;
               var10000 = true;
            }

            return var10000;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean isPathing() {
      return this.hasPath() && !this.pausedThisTick;
   }

   @Override
   public boolean cancelEverything() {
      boolean local1_1_mabd77880a59ecbb4 = this.isSafeToCancel();
      if (local1_1_mabd77880a59ecbb4) {
         this.secretInternalSegmentCancel();
      }

      this.baritone.getPathingControlManager().cancelEverything();
      return local1_1_mabd77880a59ecbb4;
   }

   private void queuePathEvent(PathEvent arg0_m495a668a109fdf34) {
      this.toDispatch.add(arg0_m495a668a109fdf34);
   }

   private BetterBlockPos retargetStart() {
      BetterBlockPos local1_1_m7193eae2c28f214c = this.ctx.playerFeet();
      return Baritone.settings().humanSwim.value
            && !this.ctx.player().onGround()
            && !this.ctx.player().isInWater()
            && MovementHelper.isWater(this.ctx, local1_1_m7193eae2c28f214c.below())
         ? this.pathStart()
         : local1_1_m7193eae2c28f214c;
   }

   @Override
   public Optional<Double> estimatedTicksToGoal() {
      BetterBlockPos local1_1_m9c58782b0a88a764 = this.ctx.playerFeet();
      if (this.goal != null && local1_1_m9c58782b0a88a764 != null && this.startPosition != null) {
         if (this.goal.isInGoal(this.ctx.playerFeet())) {
            this.resetEstimatedTicksToGoal();
            return Optional.of(0.0);
         }

         if (this.ticksElapsedSoFar == 0) {
            return Optional.empty();
         }

         double local2_6_m9c58782b0a88a764 = this.goal.heuristic(local1_1_m9c58782b0a88a764.x, local1_1_m9c58782b0a88a764.y, local1_1_m9c58782b0a88a764.z);
         double local4_7_m9c58782b0a88a764 = this.goal.heuristic(this.startPosition.x, this.startPosition.y, this.startPosition.z);
         if (local2_6_m9c58782b0a88a764 == local4_7_m9c58782b0a88a764) {
            return Optional.empty();
         }

         double local6_9_m9c58782b0a88a764 = Math.abs(local2_6_m9c58782b0a88a764 - this.goal.heuristic())
            * this.ticksElapsedSoFar
            / Math.abs(local4_7_m9c58782b0a88a764 - local2_6_m9c58782b0a88a764);
         return Optional.of(local6_9_m9c58782b0a88a764);
      } else {
         return Optional.empty();
      }
   }

   private void resetEstimatedTicksToGoal(BetterBlockPos arg0_mf7e702edd3f59cdc) {
      this.ticksElapsedSoFar = 0;
      this.startPosition = arg0_mf7e702edd3f59cdc;
   }

   public Goal lastFailedGoal() {
      return this.lastFailedGoal;
   }

   @Override
   public BotSession logOwner() {
      BotSession local1_1_mb05e09825bef3f23 = BotSessionManager.getInstance().findSessionForBaritone(this.baritone);
      return local1_1_mb05e09825bef3f23 != null ? local1_1_mb05e09825bef3f23 : Helper.super.logOwner();
   }

   @Override
   public void onTick(TickEvent arg0_m6c63d0068fa00695) {
      this.dispatchEvents();
      if (arg0_m6c63d0068fa00695.getType() == TickEvent.Type.OUT) {
         this.secretInternalSegmentCancel();
         this.baritone.getPathingControlManager().cancelEverything();
      } else {
         this.expectedSegmentStart = this.pathStart();
         this.baritone.getPathingControlManager().preTick();
         this.tickPath();
         synchronized (this.pathPlanLock) {
            if (this.current != null) {
               this.baritone.getWalkHumanizer().bridgeForget();
            } else if (this.inProgress != null && this.goal != null) {
               this.baritone.getWalkHumanizer().bridge(this.goal);
            } else {
               this.baritone.getWalkHumanizer().bridgeRelease();
            }
         }

         this.ticksElapsedSoFar++;
         this.dispatchEvents();
      }
   }

   @Override
   public Goal getGoal() {
      return this.goal;
   }

   @Override
   public Optional<AbstractNodeCostSearch> getInProgress() {
      return Optional.ofNullable(this.inProgress);
   }
}

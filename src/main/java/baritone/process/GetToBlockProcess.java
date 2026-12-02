package baritone.process;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.pathing.goals.GoalRunAway;
import baritone.api.pathing.goals.GoalTwoBlocks;
import baritone.api.process.IGetToBlockProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class GetToBlockProcess extends BaritoneProcessHelper implements IGetToBlockProcess {
   private BlockOptionalMeta gettingTo;
   private List<BlockPos> knownLocations;
   private List<BlockPos> blacklist;
   private BlockPos start;
   private int tickCount = 0;
   private int arrivalTickCount = 0;
   private final SmoothAim aim = new SmoothAim();

   @Override
   public synchronized PathingCommand onTick(boolean arg0_m6b05322722c959de, boolean arg1_m6b05322722c959de) {
      if (this.knownLocations == null) {
         this.rescan(new ArrayList<>(), new GetToBlockProcess.GetToBlockCalculationContext(false));
      }

      if (this.knownLocations.isEmpty()) {
         if (Baritone.settings().exploreForBlocks.value && !arg0_m6b05322722c959de) {
            return new PathingCommand(new GoalRunAway(1.0, this.start) {
               @Override
               public boolean isInGoal(int arg0_m1be99c00fe9035ca, int arg1_m1be99c00fe9035ca, int arg2_m1be99c00fe9035ca) {
                  return false;
               }

               @Override
               public double heuristic() {
                  return Double.NEGATIVE_INFINITY;
               }
            }, PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH);
         }

         this.logDirect("No known locations of " + this.gettingTo + ", canceling GetToBlock");
         if (arg1_m6b05322722c959de) {
            this.onLostControl();
         }

         return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
      } else {
         Goal local3_5_m6b05322722c959de = new GoalComposite(this.knownLocations.stream().map(this::createGoal).toArray(Goal[]::new));
         if (arg0_m6b05322722c959de) {
            if (Baritone.settings().blacklistClosestOnFailure.value) {
               this.logDirect("Unable to find any path to " + this.gettingTo + ", blacklisting presumably unreachable closest instances...");
               this.blacklistClosest();
               return this.onTick(false, arg1_m6b05322722c959de);
            }

            this.logDirect("Unable to find any path to " + this.gettingTo + ", canceling GetToBlock");
            if (arg1_m6b05322722c959de) {
               this.onLostControl();
            }

            return new PathingCommand(local3_5_m6b05322722c959de, PathingCommandType.CANCEL_AND_SET_GOAL);
         } else {
            int local4_9_m6b05322722c959de = Baritone.settings().mineGoalUpdateInterval.value;
            if (local4_9_m6b05322722c959de != 0 && this.tickCount++ % local4_9_m6b05322722c959de == 0) {
               List<BlockPos> local5_10_m6b05322722c959de = new ArrayList<>(this.knownLocations);
               CalculationContext local6_11_m6b05322722c959de = new GetToBlockProcess.GetToBlockCalculationContext(true);
               Baritone.getExecutor().execute(() -> this.rescan(local5_10_m6b05322722c959de, local6_11_m6b05322722c959de));
            }

            if (local3_5_m6b05322722c959de.isInGoal(this.ctx.playerFeet())
               && local3_5_m6b05322722c959de.isInGoal(this.baritone.getPathingBehavior().pathStart())
               && arg1_m6b05322722c959de) {
               if (!this.rightClickOnArrival(this.gettingTo.getBlock())) {
                  this.onLostControl();
                  return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
               }

               if (this.rightClick()) {
                  this.onLostControl();
                  return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
               }
            }

            return new PathingCommand(local3_5_m6b05322722c959de, PathingCommandType.REVALIDATE_GOAL_AND_PATH);
         }
      }
   }

   private boolean walkIntoInsteadOfAdjacent(Block arg0_m3030f02a35e288d0) {
      return !Baritone.settings().enterPortal.value ? false : arg0_m3030f02a35e288d0 == Blocks.NETHER_PORTAL;
   }

   @Override
   public synchronized boolean blacklistClosest() {
      List<BlockPos> local1_1_m51dc191a20ce33bf = new ArrayList<>();
      this.knownLocations.stream().min(Comparator.comparingDouble(this.ctx.playerFeet()::distSqr)).ifPresent(local1_1_m51dc191a20ce33bf::add);

      label32:
      while (true) {
         for (BlockPos local3_4_m51dc191a20ce33bf : this.knownLocations) {
            for (BlockPos local5_6_m51dc191a20ce33bf : local1_1_m51dc191a20ce33bf) {
               if (this.areAdjacent(local3_4_m51dc191a20ce33bf, local5_6_m51dc191a20ce33bf)) {
                  local1_1_m51dc191a20ce33bf.add(local3_4_m51dc191a20ce33bf);
                  this.knownLocations.remove(local3_4_m51dc191a20ce33bf);
                  continue label32;
               }
            }
         }

         switch (local1_1_m51dc191a20ce33bf.size()) {
            default:
               this.logDebug("Blacklisting unreachable locations " + local1_1_m51dc191a20ce33bf);
               this.blacklist.addAll(local1_1_m51dc191a20ce33bf);
               return !local1_1_m51dc191a20ce33bf.isEmpty();
         }
      }
   }

   private synchronized void rescan(List<BlockPos> arg0_m58b09b28279ae42f, CalculationContext arg1_m58b09b28279ae42f) {
      List<BlockPos> local3_1_m58b09b28279ae42f = MineProcess.searchWorld(
         arg1_m58b09b28279ae42f, new BlockOptionalMetaLookup(this.gettingTo), 64, arg0_m58b09b28279ae42f, this.blacklist, Collections.emptyList()
      );
      local3_1_m58b09b28279ae42f.removeIf(this.blacklist::contains);
      this.knownLocations = local3_1_m58b09b28279ae42f;
   }

   @Override
   public String displayName0() {
      return this.knownLocations.isEmpty()
         ? "Exploring randomly to find " + this.gettingTo + ", no known locations"
         : "Get To " + this.gettingTo + ", " + this.knownLocations.size() + " known locations";
   }

   @Override
   public void getToBlock(BlockOptionalMeta arg0_mcc0a3a77842bf337) {
      this.onLostControl();
      this.gettingTo = arg0_mcc0a3a77842bf337;
      this.start = this.ctx.playerFeet();
      this.blacklist = new ArrayList<>();
      this.arrivalTickCount = 0;
      this.rescan(new ArrayList<>(), new GetToBlockProcess.GetToBlockCalculationContext(false));
   }

   @Override
   public synchronized void onLostControl() {
      this.gettingTo = null;
      this.knownLocations = null;
      this.start = null;
      this.blacklist = null;
      this.baritone.getInputOverrideHandler().clearAllKeys();
   }

   private Goal createGoal(BlockPos arg0_m35e0deaeb11aa54f) {
      if (this.walkIntoInsteadOfAdjacent(this.gettingTo.getBlock())) {
         return new GoalTwoBlocks(arg0_m35e0deaeb11aa54f);
      } else {
         return this.blockOnTopMustBeRemoved(this.gettingTo.getBlock())
               && MovementHelper.isBlockNormalCube(this.baritone.bsi.get0(arg0_m35e0deaeb11aa54f.above()))
            ? new GoalBlock(arg0_m35e0deaeb11aa54f.above())
            : new GoalGetToBlock(arg0_m35e0deaeb11aa54f);
      }
   }

   private boolean blockOnTopMustBeRemoved(Block arg0_me635fc38e413401d) {
      return !this.rightClickOnArrival(arg0_me635fc38e413401d)
         ? false
         : arg0_me635fc38e413401d == Blocks.ENDER_CHEST || arg0_me635fc38e413401d == Blocks.CHEST || arg0_me635fc38e413401d == Blocks.TRAPPED_CHEST;
   }

   public GetToBlockProcess(Baritone arg0_m054f34db799e2b64) {
      super(arg0_m054f34db799e2b64);
   }

   @Override
   public boolean isActive() {
      return this.gettingTo != null;
   }

   private boolean rightClick() {
      for (BlockPos local2_2_m77f8b58300aa5f64 : this.knownLocations) {
         Optional<Rotation> local3_3_m77f8b58300aa5f64 = RotationUtils.reachable(
            this.ctx, local2_2_m77f8b58300aa5f64, this.ctx.playerController().getBlockReachDistance()
         );
         if (local3_3_m77f8b58300aa5f64.isPresent()) {
            this.aim.aim(this.baritone, local3_3_m77f8b58300aa5f64.get(), local2_2_m77f8b58300aa5f64);
            if (this.knownLocations.contains(this.ctx.getSelectedBlock().orElse(null))) {
               this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
               System.out.println(this.ctx.player().containerMenu);
               if (!(this.ctx.player().containerMenu instanceof InventoryMenu)) {
                  return true;
               }
            }

            if (this.arrivalTickCount++ > 20) {
               this.logDirect("Right click timed out");
               return true;
            }

            return false;
         }
      }

      this.logDirect("Arrived but failed to right click open");
      return true;
   }

   private boolean rightClickOnArrival(Block arg0_m68a9679765e33bb9) {
      return !Baritone.settings().rightClickContainerOnArrival.value
         ? false
         : arg0_m68a9679765e33bb9 == Blocks.CRAFTING_TABLE
            || arg0_m68a9679765e33bb9 == Blocks.FURNACE
            || arg0_m68a9679765e33bb9 == Blocks.BLAST_FURNACE
            || arg0_m68a9679765e33bb9 == Blocks.ENDER_CHEST
            || arg0_m68a9679765e33bb9 == Blocks.CHEST
            || arg0_m68a9679765e33bb9 == Blocks.TRAPPED_CHEST;
   }

   private boolean areAdjacent(BlockPos arg0_m778e31257d27ffea, BlockPos arg1_m778e31257d27ffea) {
      int local3_1_m778e31257d27ffea = Math.abs(arg0_m778e31257d27ffea.getX() - arg1_m778e31257d27ffea.getX());
      int local4_2_m778e31257d27ffea = Math.abs(arg0_m778e31257d27ffea.getY() - arg1_m778e31257d27ffea.getY());
      int local5_3_m778e31257d27ffea = Math.abs(arg0_m778e31257d27ffea.getZ() - arg1_m778e31257d27ffea.getZ());
      return local3_1_m778e31257d27ffea + local4_2_m778e31257d27ffea + local5_3_m778e31257d27ffea == 1;
   }

   public class GetToBlockCalculationContext extends CalculationContext {
      @Override
      public double breakCostMultiplierAt(int arg0_m749b8ddb0571f96c, int arg1_m749b8ddb0571f96c, int arg2_m749b8ddb0571f96c, BlockState arg3_m749b8ddb0571f96c) {
         return 1.0;
      }

      public GetToBlockCalculationContext(boolean arg1_m4233a45530064d57) {
         super(GetToBlockProcess.this.baritone, arg1_m4233a45530064d57);
      }
   }
}

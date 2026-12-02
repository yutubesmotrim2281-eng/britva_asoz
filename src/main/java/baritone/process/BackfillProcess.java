package baritone.process;

import baritone.Baritone;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.pathing.path.PathExecutor;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.EmptyLevelChunk;

public final class BackfillProcess extends BaritoneProcessHelper {
   public HashMap<BlockPos, BlockState> blocksToReplace = new HashMap<>();
   private final SmoothAim aim = new SmoothAim();

   @Override
   public boolean isActive() {
      if (this.ctx.player() != null && this.ctx.world() != null) {
         if (!Baritone.settings().backfill.value) {
            return false;
         }

         if (Baritone.settings().allowParkour.value) {
            this.logDirect("Backfill cannot be used with allowParkour true");
            Baritone.settings().backfill.value = false;
            return false;
         }

         for (BlockPos local2_6_meb26b70f1e8bf3ce : new ArrayList<>(this.blocksToReplace.keySet())) {
            if (this.ctx.world().getChunk(local2_6_meb26b70f1e8bf3ce) instanceof EmptyLevelChunk
               || this.ctx.world().getBlockState(local2_6_meb26b70f1e8bf3ce).getBlock() != Blocks.AIR) {
               this.blocksToReplace.remove(local2_6_meb26b70f1e8bf3ce);
            }
         }

         this.amIBreakingABlockHMMMMMMM();
         this.baritone.getInputOverrideHandler().clearAllKeys();
         return !this.toFillIn().isEmpty();
      } else {
         return false;
      }
   }

   public BackfillProcess(Baritone arg0_mf98f9a51734e810c) {
      super(arg0_mf98f9a51734e810c);
   }

   @Override
   public PathingCommand onTick(boolean arg0_m7290a7ee4b4f0976, boolean arg1_m7290a7ee4b4f0976) {
      if (!arg1_m7290a7ee4b4f0976) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      }

      this.baritone.getInputOverrideHandler().clearAllKeys();

      for (BlockPos local4_3_m7290a7ee4b4f0976 : this.toFillIn()) {
         MovementState local5_4_m7290a7ee4b4f0976 = new MovementState();
         switch (MovementHelper.attemptToPlaceABlock(local5_4_m7290a7ee4b4f0976, this.baritone, local4_3_m7290a7ee4b4f0976, false, false)) {
            case NO_OPTION:
               break;
            case READY_TO_PLACE:
               this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            case ATTEMPTING:
               this.aim.aim(this.baritone, local5_4_m7290a7ee4b4f0976.getTarget().getRotation().get(), local4_3_m7290a7ee4b4f0976);
               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            default:
               throw new IllegalStateException();
         }
      }

      return new PathingCommand(null, PathingCommandType.DEFER);
   }

   @Override
   public String displayName0() {
      return "Backfill";
   }

   @Override
   public boolean isTemporary() {
      return true;
   }

   @Override
   public double priority() {
      return 5.0;
   }

   private void amIBreakingABlockHMMMMMMM() {
      if (this.ctx.getSelectedBlock().isPresent() && this.baritone.getPathingBehavior().isPathing()) {
         this.blocksToReplace.put(this.ctx.getSelectedBlock().get(), this.ctx.world().getBlockState(this.ctx.getSelectedBlock().get()));
      }
   }

   private boolean partOfCurrentMovement(BlockPos arg0_m99abec2571071e3e) {
      PathExecutor local2_1_m99abec2571071e3e = this.baritone.getPathingBehavior().getCurrent();
      if (local2_1_m99abec2571071e3e != null && !local2_1_m99abec2571071e3e.finished() && !local2_1_m99abec2571071e3e.failed()) {
         Movement local3_4_m99abec2571071e3e = (Movement)local2_1_m99abec2571071e3e.getPath().movements().get(local2_1_m99abec2571071e3e.getPosition());
         return Arrays.asList(local3_4_m99abec2571071e3e.toBreakAll()).contains(arg0_m99abec2571071e3e);
      } else {
         return false;
      }
   }

   public List<BlockPos> toFillIn() {
      return this.blocksToReplace
         .keySet()
         .stream()
         .filter(arg0_md12329cbf13dd97b -> this.ctx.world().getBlockState(arg0_md12329cbf13dd97b).getBlock() == Blocks.AIR)
         .filter(arg0_m2d2809f419e701a3 -> this.baritone.getBuilderProcess().placementPlausible(arg0_m2d2809f419e701a3, Blocks.DIRT.defaultBlockState()))
         .filter(arg0_ma5eff00d92feed30 -> !this.partOfCurrentMovement(arg0_ma5eff00d92feed30))
         .sorted(Comparator.comparingDouble(this.ctx.playerFeet()::distSqr).reversed())
         .collect(Collectors.toList());
   }

   @Override
   public void onLostControl() {
      if (this.blocksToReplace != null && !this.blocksToReplace.isEmpty()) {
         this.blocksToReplace.clear();
      }
   }
}

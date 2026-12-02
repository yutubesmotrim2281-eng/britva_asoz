package baritone.pathing.movement;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.IMovement;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.behavior.PathingBehavior;
import baritone.utils.BlockStateInterface;
import baritone.utils.WalkHumanizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.phys.AABB;
import sg.FlightDebugLog;

public abstract class Movement implements IMovement, MovementHelper {
   public static final Direction[] HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP = new Direction[]{
      Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN
   };
   protected final IBaritone baritone;
   protected final IPlayerContext ctx;
   private MovementState currentState = new MovementState().setStatus(MovementStatus.PREPPING);
   private static final int MAX_TICKS_BLIND_SWINGING = 60;
   private int ticksBlindSwinging;
   protected final BetterBlockPos src;
   protected final BetterBlockPos dest;
   protected final BetterBlockPos[] positionsToBreak;
   protected final BetterBlockPos positionToPlace;
   private Double cost;
   public List<BlockPos> toBreakCached = null;
   public List<BlockPos> toPlaceCached = null;
   public List<BlockPos> toWalkIntoCached = null;
   private Set<BetterBlockPos> validPositionsCached = null;
   private Boolean calculatedWhileLoaded;

   protected boolean safeToCancel(MovementState arg0_m6ede9cde37d970f5) {
      return true;
   }

   @Override
   public BetterBlockPos getSrc() {
      return this.src;
   }

   @Override
   public double getCost() throws NullPointerException {
      return this.cost;
   }

   @Override
   public MovementStatus update() {
      if (!(this.baritone instanceof Baritone) || !((Baritone)this.baritone).isCreativeFlyAllowed()) {
         this.ctx.player().getAbilities().flying = false;
      }

      this.currentState.resetGaze();
      this.currentState = this.updateState(this.currentState);
      boolean local1_5_m79e14c19a4ed7e91 = this.ctx.player().getAbilities().flying
         && this.baritone instanceof Baritone
         && ((Baritone)this.baritone).isCreativeFlyAllowed();
      if (!local1_5_m79e14c19a4ed7e91 && !this.currentState.ownsSwim() && MovementHelper.isLiquid(this.ctx, this.ctx.playerFeet())) {
         WalkHumanizer local2_6_m79e14c19a4ed7e91 = WalkHumanizer.of(this.ctx);
         boolean local3_9_m79e14c19a4ed7e91 = local2_6_m79e14c19a4ed7e91 != null && local2_6_m79e14c19a4ed7e91.swimInputs(this.currentState, this.dest);
         if (!local3_9_m79e14c19a4ed7e91) {
            double var10001 = this.dest.y;
            if (this.ctx.player().position().y < var10001 + 0.6) {
               this.currentState.setInput(Input.JUMP, true);
            }
         }
      }

      if (this.ctx.player().isInWall()) {
         this.ctx
            .getSelectedBlock()
            .ifPresent(arg0_m30264fae4f2ef391 -> MovementHelper.switchToBestToolFor(this.ctx, BlockStateInterface.get(this.ctx, arg0_m30264fae4f2ef391)));
         this.currentState.setInput(Input.CLICK_LEFT, true);
      }

      if (this.currentState.getTarget().getRotation().isPresent()) {
         HumanGaze.Mode local2_14_m79e14c19a4ed7e91 = this.currentState.getTarget().hasToForceRotations()
            ? HumanGaze.Mode.PRECISE
            : this.currentState.gazeMode();
         WalkHumanizer local3_15_m79e14c19a4ed7e91 = WalkHumanizer.of(this.ctx);
         this.baritone
            .getLookBehavior()
            .gazeHint(
               local2_14_m79e14c19a4ed7e91,
               local2_14_m79e14c19a4ed7e91 != HumanGaze.Mode.PRECISE && local3_15_m79e14c19a4ed7e91 != null
                  ? local3_15_m79e14c19a4ed7e91.routeGazePoint()
                  : null
            );
      }

      this.currentState
         .getTarget()
         .getRotation()
         .ifPresent(
            arg0_m43db64a94e4b696e -> this.baritone.getLookBehavior().updateTarget(arg0_m43db64a94e4b696e, this.currentState.getTarget().hasToForceRotations())
         );
      this.baritone.getInputOverrideHandler().clearAllKeys();
      this.currentState
         .getInputStates()
         .forEach(
            (arg0_m218ac13b4a5dcd3b, arg1_m218ac13b4a5dcd3b) -> this.baritone
               .getInputOverrideHandler()
               .setInputForceState(arg0_m218ac13b4a5dcd3b, arg1_m218ac13b4a5dcd3b)
         );
      this.currentState.getInputStates().clear();
      if (this.currentState.getStatus().isComplete()) {
         this.baritone.getInputOverrideHandler().clearAllKeys();
      }

      return this.currentState.getStatus();
   }

   protected Movement(
      IBaritone arg0_m94651c24c3d410cb,
      BetterBlockPos arg1_m94651c24c3d410cb,
      BetterBlockPos arg2_m94651c24c3d410cb,
      BetterBlockPos[] arg3_m94651c24c3d410cb,
      BetterBlockPos arg4_m94651c24c3d410cb
   ) {
      this.baritone = arg0_m94651c24c3d410cb;
      this.ctx = arg0_m94651c24c3d410cb.getPlayerContext();
      this.src = arg1_m94651c24c3d410cb;
      this.dest = arg2_m94651c24c3d410cb;
      this.positionsToBreak = arg3_m94651c24c3d410cb;
      this.positionToPlace = arg4_m94651c24c3d410cb;
   }

   @Override
   public boolean safeToCancel() {
      return this.safeToCancel(this.currentState);
   }

   public void override(double arg0_m07aaea457fc83a77) {
      this.cost = arg0_m07aaea457fc83a77;
   }

   @Override
   public BlockPos getDirection() {
      return this.getDest().subtract(this.getSrc());
   }

   @Override
   public void reset() {
      this.currentState = new MovementState().setStatus(MovementStatus.PREPPING);
      this.ticksBlindSwinging = 0;
   }

   public List<BlockPos> toBreak(BlockStateInterface arg0_m3cdb7377539b2888) {
      if (this.toBreakCached != null) {
         return this.toBreakCached;
      }

      List<BlockPos> local2_2_m3cdb7377539b2888 = new ArrayList<>();

      for (BetterBlockPos local6_4_m3cdb7377539b2888 : this.positionsToBreak) {
         if (!MovementHelper.canWalkThrough(arg0_m3cdb7377539b2888, local6_4_m3cdb7377539b2888.x, local6_4_m3cdb7377539b2888.y, local6_4_m3cdb7377539b2888.z)) {
            local2_2_m3cdb7377539b2888.add(local6_4_m3cdb7377539b2888);
         }
      }

      this.toBreakCached = local2_2_m3cdb7377539b2888;
      return local2_2_m3cdb7377539b2888;
   }

   protected Movement(
      IBaritone arg0_m1e55155c78ac2fd2, BetterBlockPos arg1_m1e55155c78ac2fd2, BetterBlockPos arg2_m1e55155c78ac2fd2, BetterBlockPos[] arg3_m1e55155c78ac2fd2
   ) {
      this(arg0_m1e55155c78ac2fd2, arg1_m1e55155c78ac2fd2, arg2_m1e55155c78ac2fd2, arg3_m1e55155c78ac2fd2, null);
   }

   public Set<BetterBlockPos> getValidPositions() {
      if (this.validPositionsCached == null) {
         this.validPositionsCached = this.calculateValidPositions();
         Objects.requireNonNull(this.validPositionsCached);
      }

      return this.validPositionsCached;
   }

   public double recalculateCost(CalculationContext arg0_m86db0e1d887bca74) {
      this.cost = null;
      return this.getCost(arg0_m86db0e1d887bca74);
   }

   protected boolean prepared(MovementState arg0_mfd8fc29d4d0894d3) {
      if (arg0_mfd8fc29d4d0894d3.getStatus() == MovementStatus.WAITING) {
         return true;
      }

      boolean local2_2_mfd8fc29d4d0894d3 = false;

      for (BetterBlockPos local6_4_mfd8fc29d4d0894d3 : this.positionsToBreak) {
         if (this.shouldBreak(local6_4_mfd8fc29d4d0894d3)
            && (Baritone.settings().allowBreak.value || MovementHelper.canWalkThrough(this.ctx, local6_4_mfd8fc29d4d0894d3))) {
            if (!this.ctx
                  .world()
                  .getEntitiesOfClass(FallingBlockEntity.class, new AABB(0.0, 0.0, 0.0, 1.0, 1.1, 1.0).move(local6_4_mfd8fc29d4d0894d3))
                  .isEmpty()
               && Baritone.settings().pauseMiningForFallingBlocks.value) {
               return false;
            }

            if (!MovementHelper.canWalkThrough(this.ctx, local6_4_mfd8fc29d4d0894d3)) {
               MovementHelper.switchToBestToolFor(this.ctx, BlockStateInterface.get(this.ctx, local6_4_mfd8fc29d4d0894d3));
               Optional<Rotation> local7_8_mfd8fc29d4d0894d3 = RotationUtils.reachable(
                  this.ctx, local6_4_mfd8fc29d4d0894d3, this.ctx.playerController().getBlockReachDistance()
               );
               if (local7_8_mfd8fc29d4d0894d3.isPresent()) {
                  Rotation local8_9_mfd8fc29d4d0894d3 = local7_8_mfd8fc29d4d0894d3.get();
                  arg0_mfd8fc29d4d0894d3.setTarget(new MovementState.MovementTarget(local8_9_mfd8fc29d4d0894d3, true));
                  if (this.ctx.isLookingAt(local6_4_mfd8fc29d4d0894d3)) {
                     arg0_mfd8fc29d4d0894d3.setInput(Input.CLICK_LEFT, true);
                  }

                  this.ticksBlindSwinging = 0;
                  return false;
               }

               if (this.baritone instanceof Baritone local8_12_mfd8fc29d4d0894d3 && local8_12_mfd8fc29d4d0894d3.isCreativeFlyMode()) {
                  BlockPos local9_13_mfd8fc29d4d0894d3 = MovementHelper.softObstacleTowards(this.ctx, local6_4_mfd8fc29d4d0894d3);
                  if (local9_13_mfd8fc29d4d0894d3 != null) {
                     Optional<Rotation> local10_14_mfd8fc29d4d0894d3 = RotationUtils.reachable(
                        this.ctx, new BetterBlockPos(local9_13_mfd8fc29d4d0894d3), this.ctx.playerController().getBlockReachDistance()
                     );
                     if (local10_14_mfd8fc29d4d0894d3.isPresent()) {
                        arg0_mfd8fc29d4d0894d3.setTarget(new MovementState.MovementTarget(local10_14_mfd8fc29d4d0894d3.get(), true));
                        if (this.ctx.isLookingAt(local9_13_mfd8fc29d4d0894d3)) {
                           arg0_mfd8fc29d4d0894d3.setInput(Input.CLICK_LEFT, true);
                        }

                        sg.FlightDebugLog.logRateLimited(
                           "weed-move",
                           1000L,
                           this.ctx.player().getName().getString(),
                           "копка",
                           "трава "
                              + BlockStateInterface.get(this.ctx, local9_13_mfd8fc29d4d0894d3).getBlock()
                              + " в "
                              + local9_13_mfd8fc29d4d0894d3.toShortString()
                              + " перекрывает луч на "
                              + local6_4_mfd8fc29d4d0894d3.toShortString()
                              + " — выношу её"
                        );
                        this.ticksBlindSwinging = 0;
                        return false;
                     }
                  }
               }

               arg0_mfd8fc29d4d0894d3.setTarget(
                  new MovementState.MovementTarget(
                     RotationUtils.calcRotationFromVec3d(
                        this.ctx.playerHead(), VecUtils.getBlockPosCenter(local6_4_mfd8fc29d4d0894d3), this.ctx.playerRotations()
                     ),
                     true
                  )
               );
               if (this.ctx.isLookingAt(local6_4_mfd8fc29d4d0894d3)) {
                  arg0_mfd8fc29d4d0894d3.setInput(Input.CLICK_LEFT, true);
               }

               local2_2_mfd8fc29d4d0894d3 = true;
               break;
            }
         }
      }

      if (local2_2_mfd8fc29d4d0894d3) {
         if (++this.ticksBlindSwinging > 60) {
            this.ticksBlindSwinging = 0;
            arg0_mfd8fc29d4d0894d3.setStatus(MovementStatus.UNREACHABLE);
            return true;
         } else {
            return false;
         }
      } else {
         this.ticksBlindSwinging = 0;
         return true;
      }
   }

   public BlockPos[] toBreakAll() {
      return this.positionsToBreak;
   }

   protected abstract Set<BetterBlockPos> calculateValidPositions();

   protected boolean shouldBreak(BetterBlockPos arg0_m1ee4f219c270f62d) {
      return true;
   }

   public List<BlockPos> toWalkInto(BlockStateInterface arg0_mc5aef0c13f524ba6) {
      if (this.toWalkIntoCached == null) {
         this.toWalkIntoCached = new ArrayList<>();
      }

      return this.toWalkIntoCached;
   }

   public double getCost(CalculationContext arg0_m17d3fca381e62093) {
      if (this.cost == null) {
         this.cost = this.calculateCost(arg0_m17d3fca381e62093);
      }

      return this.cost;
   }

   @Override
   public BetterBlockPos getDest() {
      return this.dest;
   }

   public void checkLoadedChunk(CalculationContext arg0_m056a71d339496358) {
      this.calculatedWhileLoaded = arg0_m056a71d339496358.bsi.worldContainsLoadedChunk(this.dest.x, this.dest.z);
   }

   public abstract double calculateCost(CalculationContext var1);

   @Override
   public boolean calculatedWhileLoaded() {
      return this.calculatedWhileLoaded;
   }

   public MovementState updateState(MovementState arg0_m33f08d343d8e0dc2) {
      if (!this.prepared(arg0_m33f08d343d8e0dc2)) {
         return arg0_m33f08d343d8e0dc2.setStatus(MovementStatus.PREPPING);
      }

      if (arg0_m33f08d343d8e0dc2.getStatus() == MovementStatus.PREPPING) {
         arg0_m33f08d343d8e0dc2.setStatus(MovementStatus.WAITING);
      }

      if (arg0_m33f08d343d8e0dc2.getStatus() == MovementStatus.WAITING) {
         arg0_m33f08d343d8e0dc2.setStatus(MovementStatus.RUNNING);
      }

      return arg0_m33f08d343d8e0dc2;
   }

   public List<BlockPos> toPlace(BlockStateInterface arg0_m3615c3ea84d3b867) {
      if (this.toPlaceCached != null) {
         return this.toPlaceCached;
      }

      List<BlockPos> local2_2_m3615c3ea84d3b867 = new ArrayList<>();
      if (this.positionToPlace != null
         && !MovementHelper.canWalkOn(arg0_m3615c3ea84d3b867, this.positionToPlace.x, this.positionToPlace.y, this.positionToPlace.z)) {
         local2_2_m3615c3ea84d3b867.add(this.positionToPlace);
      }

      this.toPlaceCached = local2_2_m3615c3ea84d3b867;
      return local2_2_m3615c3ea84d3b867;
   }

   @Override
   public void resetBlockCache() {
      this.toBreakCached = null;
      this.toPlaceCached = null;
      this.toWalkIntoCached = null;
   }

   protected boolean playerInValidPosition() {
      BetterBlockPos local1_1_m68af7bba892add0d = this.ctx.playerFeet();
      if (!this.getValidPositions().contains(local1_1_m68af7bba892add0d)
         && !this.getValidPositions().contains(((PathingBehavior)this.baritone.getPathingBehavior()).pathStart())) {
         BetterBlockPos local2_4_m68af7bba892add0d = MovementHelper.landingCell(this.ctx, local1_1_m68af7bba892add0d);
         return local2_4_m68af7bba892add0d != null && this.getValidPositions().contains(local2_4_m68af7bba892add0d);
      } else {
         return true;
      }
   }
}

package baritone.pathing.path;

import baritone.Baritone;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.movement.IMovement;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.Voxels;
import baritone.api.utils.input.Input;
import baritone.behavior.PathingBehavior;
import baritone.pathing.calc.AbstractNodeCostSearch;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.movements.MovementAscend;
import baritone.pathing.movement.movements.MovementDescend;
import baritone.pathing.movement.movements.MovementDiagonal;
import baritone.pathing.movement.movements.MovementDownward;
import baritone.pathing.movement.movements.MovementFall;
import baritone.pathing.movement.movements.MovementParkour;
import baritone.pathing.movement.movements.MovementTraverse;
import baritone.utils.BlockStateInterface;
import baritone.utils.InputOverrideHandler;
import baritone.utils.WalkHumanizer;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import sg.ClientTraceLog;
import sg.MovementTraceRecorder;

public class PathExecutor implements Helper, IPathExecutor {
   private static final double MAX_MAX_DIST_FROM_PATH = 3.0;
   private static final double MAX_DIST_FROM_PATH = 2.0;
   private static final double MAX_TICKS_AWAY = 200.0;
   private static final int MAX_TICKS_AWAY_ON_GROUND = 10;
   private static final int MAX_TICKS_AWAY_TURNING = 20;
   private static final float TURN_TOLERANCE_DEG = 25.0F;
   private static final int MAX_TICKS_STUCK_ON_GROUND = 20;
   private static final int LAND_SKIP_STUCK = Integer.getInteger("exec.landSkipStuck", 3);
   private boolean skippedByLand;
   private static final double FALL_OFF_DIST = 1.0;
   private static final boolean FALL_SUPPORT = !"false".equals(System.getProperty("exec.fallSupport"));
   private int guardHeldTicks;
   private static final int GUARD_VETO_TICKS = 20;
   private static final int GROUND_FLICKER_TOLERANCE_TICKS = 4;
   private final IPath path;
   private int pathPosition;
   private int ticksAway;
   private int ticksStuck;
   private int ticksSinceGrounded;
   private int wallTicks;
   private static final int MAX_WALL_TICKS = 6;
   private static final int MAX_WALL_TICKS_STEP = Integer.getInteger("exec.stepWallTicks", 20);
   private int ticksOnCurrent;
   private Double currentMovementOriginalCostEstimate;
   private Integer costEstimateIndex;
   private boolean failed;
   private boolean recalcBP = true;
   private HashSet<BlockPos> toBreak = new HashSet<>();
   private HashSet<BlockPos> toPlace = new HashSet<>();
   private HashSet<BlockPos> toWalkInto = new HashSet<>();
   private final PathingBehavior behavior;
   private final IPlayerContext ctx;
   private boolean sprintNextTick;
   private boolean sprintLastTick;
   private boolean entered;
   private boolean swapped;
   public static final boolean FRESH_SPRINT = !"false".equals(System.getProperty("exec.freshSprint"));
   public static final int FRESH_PATH_SPRINT = Integer.getInteger("exec.freshPathSprint", 3);
   private static final float FRESH_PATH_SPRINT_YAW = 20.0F;
   private static final boolean BREAK_AHEAD = !"false".equals(System.getProperty("exec.breakAhead"));
   private static final float BREAK_AHEAD_YAW = 20.0F;
   private static final int BREAK_AHEAD_MOVES = 3;
   private int breakAheadMarkTick;
   private static final double ARRIVE_TOL = 0.12;
   private boolean arriveMarked;
   private int backCand = -1;
   private int backCandTicks;
   private static final int BACK_DWELL_TICKS = 3;
   private final Map<Integer, int[]> skipBacks = new HashMap<>();
   private int execTicks;
   private int maxReached = -1;
   private int sinceProgress;
   private static final long FAILED_EDGE_MS = 60000L;
   private static final long FAILED_MOVE_MS = 30000L;
   private boolean started;
   private static final int SEESAW_WINDOW = 16;
   private static final int SEESAW_FLIPS = 4;
   private static final double SEESAW_MOVE = 0.5;
   private final int[] seesawDir = new int[16];
   private final double[] seesawX = new double[16];
   private final double[] seesawZ = new double[16];
   private int seesawN;

   public boolean isSprinting() {
      return this.sprintNextTick;
   }

   @Override
   public IPath getPath() {
      return this.path;
   }

   private void onChangeInPathPosition() {
      this.entered = false;
      this.clearKeys();
      this.ticksOnCurrent = 0;
      this.ticksStuck = 0;
      if (this.pathPosition > this.maxReached) {
         this.maxReached = this.pathPosition;
         this.sinceProgress = 0;
      }

      this.markMovement();
   }

   public void inheritSprint(PathExecutor arg0_mfe6fafeeee486ce3) {
      this.sprintLastTick = arg0_mfe6fafeeee486ce3.sprintLastTick;
      this.swapped = true;
   }

   private boolean shouldSprintNextTick() {
      boolean local1_1_m8d2225db80c8f133 = this.behavior.baritone.getInputOverrideHandler().isInputForcedDown(Input.SPRINT);
      this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.SPRINT, false);
      if (!(new CalculationContext(this.behavior.baritone, false)).canSprint) {
         return false;
      }

      IMovement local2_3_m8d2225db80c8f133 = this.path.movements().get(this.pathPosition);
      if (this.approachingRiskyFall()) {
         return false;
      }

      if (local2_3_m8d2225db80c8f133 instanceof MovementTraverse && this.pathPosition < this.path.length() - 3) {
         IMovement local3_5_m8d2225db80c8f133 = this.path.movements().get(this.pathPosition + 1);
         if (local3_5_m8d2225db80c8f133 instanceof MovementAscend
            && sprintableAscend(
               this.ctx,
               (MovementTraverse)local2_3_m8d2225db80c8f133,
               (MovementAscend)local3_5_m8d2225db80c8f133,
               this.path.movements().get(this.pathPosition + 2)
            )) {
            if (skipNow(this.ctx, local2_3_m8d2225db80c8f133)) {
               this.logDebug("Skipping traverse to straight ascend");
               this.pathPosition++;
               this.onChangeInPathPosition();
               this.onTick();
               this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
               return true;
            }

            this.logDebug("Too far to the side to safely sprint ascend");
         }
      }

      if (local1_1_m8d2225db80c8f133) {
         return true;
      }

      if (local2_3_m8d2225db80c8f133 instanceof MovementDescend) {
         if (this.pathPosition < this.path.length() - 2) {
            IMovement local3_9_m8d2225db80c8f133 = this.path.movements().get(this.pathPosition + 1);
            if (MovementHelper.canUseFrostWalker(this.ctx, local3_9_m8d2225db80c8f133.getDest().below())
               && (local3_9_m8d2225db80c8f133 instanceof MovementTraverse || local3_9_m8d2225db80c8f133 instanceof MovementParkour)) {
               boolean local4_13_m8d2225db80c8f133 = Baritone.settings().allowPlace.value
                  && this.behavior.baritone.getInventoryBehavior().hasGenericThrowaway()
                  && local3_9_m8d2225db80c8f133 instanceof MovementParkour;
               boolean local5_16_m8d2225db80c8f133 = !local2_3_m8d2225db80c8f133.getDirection()
                     .above()
                     .offset(local3_9_m8d2225db80c8f133.getDirection())
                     .equals(BlockPos.ZERO)
                  && local2_3_m8d2225db80c8f133.getDirection().above().cross(local3_9_m8d2225db80c8f133.getDirection()).equals(BlockPos.ZERO);
               if (local5_16_m8d2225db80c8f133 && !local4_13_m8d2225db80c8f133) {
                  ((MovementDescend)local2_3_m8d2225db80c8f133).forceSafeMode();
               }
            }
         }

         if (((MovementDescend)local2_3_m8d2225db80c8f133).safeMode() && !((MovementDescend)local2_3_m8d2225db80c8f133).skipToAscend()) {
            this.logDebug("Sprinting would be unsafe");
            return false;
         }

         if (this.pathPosition < this.path.length() - 2) {
            IMovement local3_19_m8d2225db80c8f133 = this.path.movements().get(this.pathPosition + 1);
            if (local3_19_m8d2225db80c8f133 instanceof MovementAscend
               && local2_3_m8d2225db80c8f133.getDirection().above().equals(local3_19_m8d2225db80c8f133.getDirection().below())) {
               this.pathPosition++;
               this.onChangeInPathPosition();
               this.onTick();
               this.logDebug("Skipping descend to straight ascend");
               return true;
            }

            if (canSprintFromDescendInto(this.ctx, local2_3_m8d2225db80c8f133, local3_19_m8d2225db80c8f133)) {
               if (local3_19_m8d2225db80c8f133 instanceof MovementDescend && this.pathPosition < this.path.length() - 3) {
                  IMovement local4_21_m8d2225db80c8f133 = this.path.movements().get(this.pathPosition + 2);
                  if (local4_21_m8d2225db80c8f133 instanceof MovementDescend
                     && !canSprintFromDescendInto(this.ctx, local3_19_m8d2225db80c8f133, local4_21_m8d2225db80c8f133)) {
                     return false;
                  }
               }

               if (this.ctx.playerFeet().equals(local2_3_m8d2225db80c8f133.getDest())) {
                  this.pathPosition++;
                  this.onChangeInPathPosition();
                  this.onTick();
               }

               return true;
            }
         }
      }

      if (local2_3_m8d2225db80c8f133 instanceof MovementAscend && this.pathPosition != 0) {
         IMovement local3_25_m8d2225db80c8f133 = this.path.movements().get(this.pathPosition - 1);
         if (local3_25_m8d2225db80c8f133 instanceof MovementDescend
            && local3_25_m8d2225db80c8f133.getDirection().above().equals(local2_3_m8d2225db80c8f133.getDirection().below())) {
            BlockPos local4_26_m8d2225db80c8f133 = local2_3_m8d2225db80c8f133.getSrc().above();
            if (this.ctx.player().position().y >= local4_26_m8d2225db80c8f133.getY() - 0.07) {
               this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, false);
               return true;
            }
         }

         if (this.pathPosition < this.path.length() - 2
            && local3_25_m8d2225db80c8f133 instanceof MovementTraverse
            && sprintableAscend(
               this.ctx,
               (MovementTraverse)local3_25_m8d2225db80c8f133,
               (MovementAscend)local2_3_m8d2225db80c8f133,
               this.path.movements().get(this.pathPosition + 1)
            )) {
            return true;
         }
      }

      if (local2_3_m8d2225db80c8f133 instanceof MovementFall) {
         Tuple<Vec3, BlockPos> local3_29_m8d2225db80c8f133 = this.overrideFall((MovementFall)local2_3_m8d2225db80c8f133);
         if (local3_29_m8d2225db80c8f133 != null) {
            BetterBlockPos local4_30_m8d2225db80c8f133 = new BetterBlockPos(local3_29_m8d2225db80c8f133.getB());
            if (!this.path.positions().contains(local4_30_m8d2225db80c8f133)) {
               throw new IllegalStateException(
                  String.format(
                     "Fall override at %s %s %s returned illegal destination %s %s %s", local2_3_m8d2225db80c8f133.getSrc(), local4_30_m8d2225db80c8f133
                  )
               );
            }

            if (this.ctx.playerFeet().equals(local4_30_m8d2225db80c8f133)) {
               this.pathPosition = this.path.positions().indexOf(local4_30_m8d2225db80c8f133);
               this.onChangeInPathPosition();
               this.onTick();
               return true;
            }

            this.clearKeys();
            Rotation local5_33_m8d2225db80c8f133 = RotationUtils.calcRotationFromVec3d(
                  this.ctx.playerHead(), local3_29_m8d2225db80c8f133.getA(), this.ctx.playerRotations()
               )
               .withPitch(this.behavior.baritone.getWalkHumanizer().pitchTarget(this.ctx.playerRotations().getPitch()));
            this.behavior.baritone.getLookBehavior().updateTarget(local5_33_m8d2225db80c8f133, false);
            this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.MOVE_FORWARD, true);
            return true;
         }
      }

      return false;
   }

   public boolean snapTo(BetterBlockPos arg0_m22efc58017e5fac8) {
      int local2_1_m22efc58017e5fac8 = this.path.positions().indexOf(arg0_m22efc58017e5fac8);
      if (local2_1_m22efc58017e5fac8 == -1) {
         return false;
      }

      this.pathPosition = local2_1_m22efc58017e5fac8;
      return true;
   }

   private boolean approachingRiskyFall() {
      if (this.pathPosition + 1 < this.path.movements().size() && this.path.movements().get(this.pathPosition + 1) instanceof MovementFall) {
         IMovement local1_3_m1b904088f55540c1 = this.path.movements().get(this.pathPosition + 1);
         double local2_4_m1b904088f55540c1 = local1_3_m1b904088f55540c1.getSrc().x + 0.5 - this.ctx.player().position().x;
         double local4_5_m1b904088f55540c1 = local1_3_m1b904088f55540c1.getSrc().z + 0.5 - this.ctx.player().position().z;
         return local2_4_m1b904088f55540c1 * local2_4_m1b904088f55540c1 + local4_5_m1b904088f55540c1 * local4_5_m1b904088f55540c1 < 2.25
            && this.fallOvershootRisky(local1_3_m1b904088f55540c1);
      } else {
         return false;
      }
   }

   private boolean swimmingInColumn(Movement arg0_m47397c4ec4cd74b7, BetterBlockPos arg1_m47397c4ec4cd74b7) {
      if (!this.ctx.player().isInWater()) {
         return false;
      }

      for (BetterBlockPos local4_3_m47397c4ec4cd74b7 : arg0_m47397c4ec4cd74b7.getValidPositions()) {
         if (MovementHelper.swimInColumn(this.ctx, arg1_m47397c4ec4cd74b7, local4_3_m47397c4ec4cd74b7)) {
            return true;
         }
      }

      return false;
   }

   private void cancel() {
      this.clearKeys();
      this.behavior.baritone.getInputOverrideHandler().getBlockBreakHelper().stopBreakingBlock();
      this.pathPosition = this.path.length() + 3;
      this.failed = true;
   }

   @Override
   public int getPosition() {
      return this.pathPosition;
   }

   public Set<BlockPos> toPlace() {
      return Collections.unmodifiableSet(this.toPlace);
   }

   private static boolean canSprintFromDescendInto(IPlayerContext arg0_m49696b84838b32eb, IMovement arg1_m49696b84838b32eb, IMovement arg2_m49696b84838b32eb) {
      if (arg2_m49696b84838b32eb instanceof MovementDescend && arg2_m49696b84838b32eb.getDirection().equals(arg1_m49696b84838b32eb.getDirection())) {
         return true;
      } else if (!MovementHelper.canWalkOn(arg0_m49696b84838b32eb, arg1_m49696b84838b32eb.getDest().offset(arg1_m49696b84838b32eb.getDirection()))) {
         return false;
      } else {
         return arg2_m49696b84838b32eb instanceof MovementTraverse && arg2_m49696b84838b32eb.getDirection().equals(arg1_m49696b84838b32eb.getDirection())
            ? true
            : arg2_m49696b84838b32eb instanceof MovementDiagonal && Baritone.settings().allowOvershootDiagonalDescend.value;
      }
   }

   private boolean backDwellReady(int arg0_m226cb1c4005376dd) {
      if (this.backCand != arg0_m226cb1c4005376dd) {
         this.backCand = arg0_m226cb1c4005376dd;
         this.backCandTicks = 1;
      } else {
         this.backCandTicks++;
      }

      return this.backCandTicks >= 3;
   }

   private boolean fallOvershootRisky(IMovement arg0_mf22fe0fde6a542f4) {
      int local2_1_mf22fe0fde6a542f4 = arg0_mf22fe0fde6a542f4.getSrc().y - arg0_mf22fe0fde6a542f4.getDest().y;
      if (local2_1_mf22fe0fde6a542f4 >= 4) {
         return true;
      }

      BlockPos local3_3_mf22fe0fde6a542f4 = arg0_mf22fe0fde6a542f4.getDirection();
      BlockPos local4_4_mf22fe0fde6a542f4 = new BlockPos(
         arg0_mf22fe0fde6a542f4.getDest().x + Integer.signum(local3_3_mf22fe0fde6a542f4.getX()),
         arg0_mf22fe0fde6a542f4.getDest().y,
         arg0_mf22fe0fde6a542f4.getDest().z + Integer.signum(local3_3_mf22fe0fde6a542f4.getZ())
      );
      if (!MovementHelper.isLiquid(this.ctx, local4_4_mf22fe0fde6a542f4) && !MovementHelper.isLiquid(this.ctx, local4_4_mf22fe0fde6a542f4.below())) {
         if (!MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(local4_4_mf22fe0fde6a542f4))) {
            return false;
         } else {
            return MovementHelper.canWalkOn(this.ctx, local4_4_mf22fe0fde6a542f4.below())
               ? false
               : !MovementHelper.canWalkOn(this.ctx, local4_4_mf22fe0fde6a542f4.below(2))
                  || MovementHelper.isLiquid(this.ctx, local4_4_mf22fe0fde6a542f4.below(2));
         }
      } else {
         return true;
      }
   }

   private boolean underWaterNode(BlockPos arg0_me6fc6eaeffcba3f5) {
      if (MovementHelper.isWater(this.ctx, arg0_me6fc6eaeffcba3f5) && !(this.ctx.player().getY() >= arg0_me6fc6eaeffcba3f5.getY() + 1)) {
         int local2_3_me6fc6eaeffcba3f5 = Mth.floor(this.ctx.player().getX());
         int local3_4_me6fc6eaeffcba3f5 = Mth.floor(this.ctx.player().getZ());

         for (int local4_5_me6fc6eaeffcba3f5 = Mth.floor(this.ctx.player().getY());
            local4_5_me6fc6eaeffcba3f5 <= arg0_me6fc6eaeffcba3f5.getY();
            local4_5_me6fc6eaeffcba3f5++
         ) {
            if (!MovementHelper.isWater(this.ctx, new BlockPos(local2_3_me6fc6eaeffcba3f5, local4_5_me6fc6eaeffcba3f5, local3_4_me6fc6eaeffcba3f5))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean possiblyOffPath(Tuple<Double, BlockPos> arg0_m8c9817454ffadc35, double arg1_m8c9817454ffadc35) {
      double local4_1_m8c9817454ffadc35 = arg0_m8c9817454ffadc35.getA();
      if (local4_1_m8c9817454ffadc35 > arg1_m8c9817454ffadc35) {
         if (this.path.movements().get(this.pathPosition) instanceof MovementFall) {
            BlockPos local6_2_m8c9817454ffadc35 = this.path.positions().get(this.pathPosition + 1);
            return VecUtils.entityFlatDistanceToCenter(this.ctx.player(), local6_2_m8c9817454ffadc35) >= arg1_m8c9817454ffadc35;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean finished() {
      return this.pathPosition >= this.path.length();
   }

   private void edgeBanTrace(Movement arg0_m9443819d8ca67d1f, long arg1_m9443819d8ca67d1f, String arg2_m9443819d8ca67d1f) {
      if (sg.ClientTraceLog.isEnabled()) {
         BetterBlockPos local5_2_m9443819d8ca67d1f = this.ctx.playerFeet();
         sg.ClientTraceLog.log(
            "path",
            this.ctx.player().getName().getString()
               + ": ребро "
               + arg0_m9443819d8ca67d1f.getClass().getSimpleName().replace("Movement", "")
               + " "
               + arg0_m9443819d8ca67d1f.getSrc().x
               + ","
               + arg0_m9443819d8ca67d1f.getSrc().y
               + ","
               + arg0_m9443819d8ca67d1f.getSrc().z
               + ">"
               + arg0_m9443819d8ca67d1f.getDest().x
               + ","
               + arg0_m9443819d8ca67d1f.getDest().y
               + ","
               + arg0_m9443819d8ca67d1f.getDest().z
               + " под запрет на "
               + arg1_m9443819d8ca67d1f / 1000L
               + " с — "
               + arg2_m9443819d8ca67d1f
               + ", ноги "
               + local5_2_m9443819d8ca67d1f.x
               + ","
               + local5_2_m9443819d8ca67d1f.y
               + ","
               + local5_2_m9443819d8ca67d1f.z
         );
      }
   }

   public PathExecutor(PathingBehavior arg0_mc420c1b2dae148b1, IPath arg1_mc420c1b2dae148b1) {
      this.behavior = arg0_mc420c1b2dae148b1;
      this.ctx = arg0_mc420c1b2dae148b1.ctx;
      this.path = arg1_mc420c1b2dae148b1;
      this.pathPosition = 0;
   }

   private boolean seesaw() {
      InputOverrideHandler local1_1_m4a4acb1bb80bb6ce = this.behavior.baritone.getInputOverrideHandler();
      int local2_5_m4a4acb1bb80bb6ce = local1_1_m4a4acb1bb80bb6ce.isInputForcedDown(Input.MOVE_FORWARD)
         ? 1
         : (local1_1_m4a4acb1bb80bb6ce.isInputForcedDown(Input.MOVE_BACK) ? -1 : 0);
      if (!this.ctx.player().onGround() && !this.ctx.player().isInWater()) {
         local2_5_m4a4acb1bb80bb6ce = 0;
      }

      int local3_7_m4a4acb1bb80bb6ce = this.seesawN % 16;
      this.seesawDir[local3_7_m4a4acb1bb80bb6ce] = local2_5_m4a4acb1bb80bb6ce;
      this.seesawX[local3_7_m4a4acb1bb80bb6ce] = this.ctx.player().getX();
      this.seesawZ[local3_7_m4a4acb1bb80bb6ce] = this.ctx.player().getZ();
      this.seesawN++;
      if (this.seesawN >= 16 && this.ctx.player().onGround() && !this.ctx.player().isInWater()) {
         int local4_10_m4a4acb1bb80bb6ce = 0;
         int local5_11_m4a4acb1bb80bb6ce = 0;

         for (int local6_12_m4a4acb1bb80bb6ce = 0; local6_12_m4a4acb1bb80bb6ce < 16; local6_12_m4a4acb1bb80bb6ce++) {
            int local7_13_m4a4acb1bb80bb6ce = this.seesawDir[(this.seesawN + local6_12_m4a4acb1bb80bb6ce) % 16];
            if (local7_13_m4a4acb1bb80bb6ce != 0) {
               if (local5_11_m4a4acb1bb80bb6ce != 0 && local7_13_m4a4acb1bb80bb6ce != local5_11_m4a4acb1bb80bb6ce) {
                  local4_10_m4a4acb1bb80bb6ce++;
               }

               local5_11_m4a4acb1bb80bb6ce = local7_13_m4a4acb1bb80bb6ce;
            }
         }

         int local6_18_m4a4acb1bb80bb6ce = this.seesawN % 16;
         int local7_19_m4a4acb1bb80bb6ce = (this.seesawN - 1) % 16;
         if (local4_10_m4a4acb1bb80bb6ce >= 4
            && !(
               Math.hypot(
                     this.seesawX[local7_19_m4a4acb1bb80bb6ce] - this.seesawX[local6_18_m4a4acb1bb80bb6ce],
                     this.seesawZ[local7_19_m4a4acb1bb80bb6ce] - this.seesawZ[local6_18_m4a4acb1bb80bb6ce]
                  )
                  >= 0.5
            )) {
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel seesaw " + local4_10_m4a4acb1bb80bb6ce);
            this.cancel();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void stepFlight(IMovement arg0_mec8c6c11df8e8123, boolean arg1_mec8c6c11df8e8123) {
      InputOverrideHandler local3_1_mec8c6c11df8e8123 = this.behavior.baritone.getInputOverrideHandler();
      if (!local3_1_mec8c6c11df8e8123.flightControl(false)) {
         if (this.ctx.player().onGround() && !this.ctx.player().isInWater() && arg0_mec8c6c11df8e8123 instanceof Movement) {
            if (arg0_mec8c6c11df8e8123 instanceof MovementDiagonal local4_5_mec8c6c11df8e8123 && local4_5_mec8c6c11df8e8123.rowJumpWanted()) {
               BetterBlockPos local5_6_mec8c6c11df8e8123 = arg0_mec8c6c11df8e8123.getDest();
               local3_1_mec8c6c11df8e8123.setInputForceState(Input.JUMP, true);
               local3_1_mec8c6c11df8e8123.stepTarget(local5_6_mec8c6c11df8e8123.x, local5_6_mec8c6c11df8e8123.y, local5_6_mec8c6c11df8e8123.z, false);
            } else if (arg0_mec8c6c11df8e8123 instanceof MovementAscend local4_8_mec8c6c11df8e8123) {
               if (local3_1_mec8c6c11df8e8123.isInputForcedDown(Input.JUMP) || arg1_mec8c6c11df8e8123 && local4_8_mec8c6c11df8e8123.headBonkClear()) {
                  BetterBlockPos local5_10_mec8c6c11df8e8123 = local4_8_mec8c6c11df8e8123.getDest();
                  local3_1_mec8c6c11df8e8123.setInputForceState(Input.JUMP, true);
                  local3_1_mec8c6c11df8e8123.stepTarget(local5_10_mec8c6c11df8e8123.x, local5_10_mec8c6c11df8e8123.y, local5_10_mec8c6c11df8e8123.z, false);
               }
            } else if (this.plainWalk((Movement)arg0_mec8c6c11df8e8123) && arg0_mec8c6c11df8e8123.getDest().y <= arg0_mec8c6c11df8e8123.getSrc().y) {
               MovementAscend upcomingAscend = null;

               for (int local5_16_mec8c6c11df8e8123 = this.pathPosition + 1;
                  local5_16_mec8c6c11df8e8123 <= Math.min(this.pathPosition + 3, this.path.length() - 2);
                  local5_16_mec8c6c11df8e8123++
               ) {
                  IMovement local6_17_mec8c6c11df8e8123 = this.path.movements().get(local5_16_mec8c6c11df8e8123);
                  if (local6_17_mec8c6c11df8e8123 instanceof MovementAscend candidateAscend) {
                     upcomingAscend = candidateAscend;
                     break;
                  }

                  if (!this.plainWalk((Movement)local6_17_mec8c6c11df8e8123)
                     || local6_17_mec8c6c11df8e8123.getDest().y != local6_17_mec8c6c11df8e8123.getSrc().y) {
                     break;
                  }
               }

               Vec3 local5_21_mec8c6c11df8e8123 = this.ctx.player().getDeltaMovement();
               if (upcomingAscend != null
                  && upcomingAscend.headBonkClear()
                  && !(
                     local5_21_mec8c6c11df8e8123.x * local5_21_mec8c6c11df8e8123.x + local5_21_mec8c6c11df8e8123.z * local5_21_mec8c6c11df8e8123.z
                        < 0.004900000000000001
                  )) {
                  BetterBlockPos local6_24_mec8c6c11df8e8123 = upcomingAscend.getDest();
                  local3_1_mec8c6c11df8e8123.setInputForceState(Input.JUMP, true);
                  local3_1_mec8c6c11df8e8123.stepTarget(local6_24_mec8c6c11df8e8123.x, local6_24_mec8c6c11df8e8123.y, local6_24_mec8c6c11df8e8123.z, true);
               }
            }
         }
      }
   }

   @Override
   public BotSession logOwner() {
      BotSession local1_1_m970a6a8686abc32b = BotSessionManager.getInstance().findSessionForBaritone(this.behavior.baritone);
      return local1_1_m970a6a8686abc32b != null ? local1_1_m970a6a8686abc32b : Helper.super.logOwner();
   }

   public boolean onTick() {
      if (!this.started) {
         this.started = true;
         if (FRESH_SPRINT && !this.swapped && this.ctx.player() != null && this.ctx.player().isSprinting()) {
            this.sprintLastTick = true;
            this.swapped = true;
         }

         this.behavior.baritone.getWalkHumanizer().newRoute();
         this.markMovement();
      }

      if (this.pathPosition == this.path.length() - 1) {
         this.pathPosition++;
      }

      if (this.pathPosition >= this.path.length()) {
         return true;
      }

      Movement local1_5_m3512093fc8f807a3 = (Movement)this.path.movements().get(this.pathPosition);
      BetterBlockPos local2_6_m3512093fc8f807a3 = this.ctx.playerFeet();
      if (local1_5_m3512093fc8f807a3.getValidPositions().contains(local2_6_m3512093fc8f807a3)) {
         this.entered = true;
         this.backCand = -1;
      }

      if (!local1_5_m3512093fc8f807a3.getValidPositions().contains(local2_6_m3512093fc8f807a3)) {
         BetterBlockPos local3_8_m3512093fc8f807a3 = MovementHelper.landingCell(this.ctx, local2_6_m3512093fc8f807a3);
         boolean local4_11_m3512093fc8f807a3 = MovementFall.AIR_BRAKE
            && local1_5_m3512093fc8f807a3 instanceof MovementFall
            && !this.ctx.player().onGround()
            && !this.ctx.player().isInWater()
            && this.ctx.world().getFluidState(local1_5_m3512093fc8f807a3.getDest()).isEmpty();
         if (this.plainWalk(local1_5_m3512093fc8f807a3) && !local4_11_m3512093fc8f807a3) {
            for (int local5_12_m3512093fc8f807a3 = this.pathPosition + 1;
               local5_12_m3512093fc8f807a3 <= Math.min(this.pathPosition + 2, this.path.length() - 2);
               local5_12_m3512093fc8f807a3++
            ) {
               Set<BetterBlockPos> local6_13_m3512093fc8f807a3 = ((Movement)this.path.movements().get(local5_12_m3512093fc8f807a3)).getValidPositions();
               boolean local7_14_m3512093fc8f807a3 = local6_13_m3512093fc8f807a3.contains(local2_6_m3512093fc8f807a3);
               if (local7_14_m3512093fc8f807a3 || local3_8_m3512093fc8f807a3 != null && local6_13_m3512093fc8f807a3.contains(local3_8_m3512093fc8f807a3)) {
                  sg.MovementTraceRecorder.markForPlayer(
                     this.ctx.player(), "skip-ahead " + this.pathPosition + "->" + local5_12_m3512093fc8f807a3 + (local7_14_m3512093fc8f807a3 ? "" : " land")
                  );
                  this.skippedByLand = !local7_14_m3512093fc8f807a3;
                  this.pathPosition = local5_12_m3512093fc8f807a3;
                  this.onChangeInPathPosition();
                  this.onTick();
                  return false;
               }
            }
         }

         for (int local5_22_m3512093fc8f807a3 = 0;
            local5_22_m3512093fc8f807a3 < this.pathPosition && local5_22_m3512093fc8f807a3 < this.path.length();
            local5_22_m3512093fc8f807a3++
         ) {
            if (((Movement)this.path.movements().get(local5_22_m3512093fc8f807a3)).getValidPositions().contains(local2_6_m3512093fc8f807a3)) {
               if (this.backDwellReady(local5_22_m3512093fc8f807a3)) {
                  int local6_24_m3512093fc8f807a3 = this.pathPosition;
                  if (this.loopedBack(local6_24_m3512093fc8f807a3, local5_22_m3512093fc8f807a3)) {
                     return false;
                  }

                  this.behavior.baritone.getWalkHumanizer().newRoute();
                  this.pathPosition = local5_22_m3512093fc8f807a3;

                  for (int local7_26_m3512093fc8f807a3 = this.pathPosition;
                     local7_26_m3512093fc8f807a3 <= local6_24_m3512093fc8f807a3;
                     local7_26_m3512093fc8f807a3++
                  ) {
                     this.path.movements().get(local7_26_m3512093fc8f807a3).reset();
                  }

                  this.onChangeInPathPosition();
                  this.onTick();
                  return false;
               }
               break;
            }
         }

         for (int local5_30_m3512093fc8f807a3 = this.pathPosition + 3;
            !local4_11_m3512093fc8f807a3 && local5_30_m3512093fc8f807a3 < this.path.length() - 1;
            local5_30_m3512093fc8f807a3++
         ) {
            Set<BetterBlockPos> local6_31_m3512093fc8f807a3 = ((Movement)this.path.movements().get(local5_30_m3512093fc8f807a3)).getValidPositions();
            if (local6_31_m3512093fc8f807a3.contains(local2_6_m3512093fc8f807a3)
               || local3_8_m3512093fc8f807a3 != null && local6_31_m3512093fc8f807a3.contains(local3_8_m3512093fc8f807a3)) {
               if (local5_30_m3512093fc8f807a3 - this.pathPosition > 2) {
                  this.logDebug("Skipping forward " + (local5_30_m3512093fc8f807a3 - this.pathPosition) + " steps, to " + local5_30_m3512093fc8f807a3);
               }

               this.pathPosition = local5_30_m3512093fc8f807a3 - 1;
               this.onChangeInPathPosition();
               this.onTick();
               return false;
            }
         }
      }

      int local3_36_m3512093fc8f807a3 = this.behavior.baritone.getWalkHumanizer().advance(this.path, this.pathPosition, local2_6_m3512093fc8f807a3);
      if (local3_36_m3512093fc8f807a3 > this.pathPosition) {
         this.pathPosition = local3_36_m3512093fc8f807a3;
         this.onChangeInPathPosition();
         this.onTick();
         return false;
      }

      Tuple<Double, BlockPos> local3_38_m3512093fc8f807a3 = this.closestPathPos(this.path);
      boolean local4_42_m3512093fc8f807a3 = this.ctx.player().onGround() || this.ctx.player().isInWater();
      if (local4_42_m3512093fc8f807a3) {
         this.ticksSinceGrounded = 0;
      } else if (this.ticksSinceGrounded < Integer.MAX_VALUE) {
         this.ticksSinceGrounded++;
      }

      boolean local5_47_m3512093fc8f807a3 = this.ticksSinceGrounded <= 4;
      if (this.possiblyOffPath(local3_38_m3512093fc8f807a3, 2.0) && !this.behavior.baritone.getWalkHumanizer().smoothing()) {
         this.ticksAway++;
         double local6_48_m3512093fc8f807a3;
         if (!local5_47_m3512093fc8f807a3) {
            local6_48_m3512093fc8f807a3 = 200.0;
         } else if (!this.behavior.baritone.getLookBehavior().rotationsSettled(25.0F)) {
            local6_48_m3512093fc8f807a3 = 20.0;
         } else {
            local6_48_m3512093fc8f807a3 = 10.0;
         }

         this.logDebug(
            "Far away from path for " + this.ticksAway + " ticks. Distance: " + String.format("%.2f", local3_38_m3512093fc8f807a3.getA()) + ", threshold: 2.0"
         );
         if (this.ticksAway > local6_48_m3512093fc8f807a3) {
            this.logDebug(
               "Too far away from path ("
                  + String.format("%.2f", local3_38_m3512093fc8f807a3.getA())
                  + " blocks, "
                  + this.ticksAway
                  + " ticks, onGround="
                  + local4_42_m3512093fc8f807a3
                  + "), cancelling path"
            );
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel far " + String.format(Locale.ROOT, "%.2f", local3_38_m3512093fc8f807a3.getA()));
            this.cancel();
            return false;
         }
      } else {
         this.ticksAway = 0;
      }

      boolean local6_59_m3512093fc8f807a3 = local1_5_m3512093fc8f807a3.getValidPositions().contains(local2_6_m3512093fc8f807a3)
         || this.behavior.baritone.getWalkHumanizer().smoothing()
         || this.swimmingInColumn(local1_5_m3512093fc8f807a3, local2_6_m3512093fc8f807a3);
      if (local6_59_m3512093fc8f807a3) {
         this.ticksStuck = 0;
         this.skippedByLand = false;
      } else if (local5_47_m3512093fc8f807a3) {
         this.ticksStuck++;
         int local7_63_m3512093fc8f807a3 = this.skippedByLand && this.ctx.player().onGround() ? LAND_SKIP_STUCK : 20;
         if (this.ticksStuck > local7_63_m3512093fc8f807a3) {
            this.logDebug("Stuck off the current movement for " + this.ticksStuck + " ticks, cancelling path");
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel stuck");
            this.failHere("вне клеток движения " + this.ticksStuck + " т");
            this.cancel();
            return false;
         }
      }

      if (local6_59_m3512093fc8f807a3
         || !(local1_5_m3512093fc8f807a3 instanceof MovementFall)
         || !this.ctx.player().onGround()
         || this.ctx.player().isInWater()
         || !(VecUtils.entityFlatDistanceToCenter(this.ctx.player(), local1_5_m3512093fc8f807a3.getSrc()) > 1.0)
         || MovementFall.landedBeside(this.ctx, local2_6_m3512093fc8f807a3, local1_5_m3512093fc8f807a3.getDest())
         || FALL_SUPPORT && local1_5_m3512093fc8f807a3.getValidPositions().contains(this.behavior.pathStart())) {
         if (!local6_59_m3512093fc8f807a3
            && !(local1_5_m3512093fc8f807a3 instanceof MovementFall)
            && this.ctx.player().onGround()
            && !this.ctx.player().isInWater()
            && local2_6_m3512093fc8f807a3.y < Math.min(local1_5_m3512093fc8f807a3.getSrc().y, local1_5_m3512093fc8f807a3.getDest().y)) {
            this.logDebug("Below the movement, cancelling path");
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel below");
            this.cancel();
            return false;
         }

         this.guardHeldTicks = this.behavior.baritone.getInputOverrideHandler().guardStuckTicks() > 0 ? this.guardHeldTicks + 1 : 0;
         if (this.guardHeldTicks > 20) {
            this.logDebug("Fall guard holds the movement, cancelling path");
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel guard");
            this.failHere("страховка края держит " + this.guardHeldTicks + " т");
            this.cancel();
            return false;
         }

         boolean local7_73_m3512093fc8f807a3 = Baritone.settings().humanSwim.value && this.ctx.player().isInWater();
         Vec3 local8_74_m3512093fc8f807a3 = this.ctx.player().getDeltaMovement();
         if (local5_47_m3512093fc8f807a3
            && this.ctx.player().horizontalCollision
            && local8_74_m3512093fc8f807a3.horizontalDistanceSqr() < (local7_73_m3512093fc8f807a3 ? 9.0E-4 : 0.0144)
            && (!local7_73_m3512093fc8f807a3 || !(local8_74_m3512093fc8f807a3.y > 0.005) && !(local8_74_m3512093fc8f807a3.y < -0.03))
            && local1_5_m3512093fc8f807a3.safeToCancel()) {
            this.wallTicks++;
            if (this.wallTicks > (atOwnStep(local1_5_m3512093fc8f807a3, local2_6_m3512093fc8f807a3) ? MAX_WALL_TICKS_STEP : 6)) {
               sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel wall");
               this.failHere("упор в стену " + this.wallTicks + " т");
               this.cancel();
               return false;
            }
         } else {
            this.wallTicks = 0;
         }

         if (this.possiblyOffPath(local3_38_m3512093fc8f807a3, 3.0)) {
            this.logDebug("too far from path");
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel way-too-far");
            this.cancel();
            return false;
         }

         BlockStateInterface local9_83_m3512093fc8f807a3 = new BlockStateInterface(this.ctx);

         for (int local10_84_m3512093fc8f807a3 = this.pathPosition - 10; local10_84_m3512093fc8f807a3 < this.pathPosition + 10; local10_84_m3512093fc8f807a3++) {
            if (local10_84_m3512093fc8f807a3 >= 0 && local10_84_m3512093fc8f807a3 < this.path.movements().size()) {
               Movement local11_86_m3512093fc8f807a3 = (Movement)this.path.movements().get(local10_84_m3512093fc8f807a3);
               List<BlockPos> local12_87_m3512093fc8f807a3 = local11_86_m3512093fc8f807a3.toBreak(local9_83_m3512093fc8f807a3);
               List<BlockPos> local13_88_m3512093fc8f807a3 = local11_86_m3512093fc8f807a3.toPlace(local9_83_m3512093fc8f807a3);
               List<BlockPos> local14_89_m3512093fc8f807a3 = local11_86_m3512093fc8f807a3.toWalkInto(local9_83_m3512093fc8f807a3);
               local11_86_m3512093fc8f807a3.resetBlockCache();
               if (!local12_87_m3512093fc8f807a3.equals(local11_86_m3512093fc8f807a3.toBreak(local9_83_m3512093fc8f807a3))) {
                  this.recalcBP = true;
               }

               if (!local13_88_m3512093fc8f807a3.equals(local11_86_m3512093fc8f807a3.toPlace(local9_83_m3512093fc8f807a3))) {
                  this.recalcBP = true;
               }

               if (!local14_89_m3512093fc8f807a3.equals(local11_86_m3512093fc8f807a3.toWalkInto(local9_83_m3512093fc8f807a3))) {
                  this.recalcBP = true;
               }
            }
         }

         if (this.recalcBP) {
            HashSet<BlockPos> local10_94_m3512093fc8f807a3 = new HashSet<>();
            HashSet<BlockPos> local11_95_m3512093fc8f807a3 = new HashSet<>();
            HashSet<BlockPos> local12_96_m3512093fc8f807a3 = new HashSet<>();

            for (int local13_97_m3512093fc8f807a3 = this.pathPosition;
               local13_97_m3512093fc8f807a3 < this.path.movements().size();
               local13_97_m3512093fc8f807a3++
            ) {
               Movement local14_98_m3512093fc8f807a3 = (Movement)this.path.movements().get(local13_97_m3512093fc8f807a3);
               local10_94_m3512093fc8f807a3.addAll(local14_98_m3512093fc8f807a3.toBreak(local9_83_m3512093fc8f807a3));
               local11_95_m3512093fc8f807a3.addAll(local14_98_m3512093fc8f807a3.toPlace(local9_83_m3512093fc8f807a3));
               local12_96_m3512093fc8f807a3.addAll(local14_98_m3512093fc8f807a3.toWalkInto(local9_83_m3512093fc8f807a3));
            }

            this.toBreak = local10_94_m3512093fc8f807a3;
            this.toPlace = local11_95_m3512093fc8f807a3;
            this.toWalkInto = local12_96_m3512093fc8f807a3;
            this.recalcBP = false;
         }

         if (this.pathPosition < this.path.movements().size() - 1) {
            IMovement local10_102_m3512093fc8f807a3 = this.path.movements().get(this.pathPosition + 1);
            if (!this.behavior.baritone.bsi.worldContainsLoadedChunk(local10_102_m3512093fc8f807a3.getDest().x, local10_102_m3512093fc8f807a3.getDest().z)) {
               this.logDebug("Pausing since destination is at edge of loaded chunks");
               this.clearKeys();
               return true;
            }
         }

         boolean local10_104_m3512093fc8f807a3 = local1_5_m3512093fc8f807a3.safeToCancel();
         if (this.costEstimateIndex == null || this.costEstimateIndex != this.pathPosition) {
            this.costEstimateIndex = this.pathPosition;
            this.currentMovementOriginalCostEstimate = local1_5_m3512093fc8f807a3.getCost();

            for (int local11_106_m3512093fc8f807a3 = 1;
               local11_106_m3512093fc8f807a3 < Baritone.settings().costVerificationLookahead.value
                  && this.pathPosition + local11_106_m3512093fc8f807a3 < this.path.length() - 1;
               local11_106_m3512093fc8f807a3++
            ) {
               if (((Movement)this.path.movements().get(this.pathPosition + local11_106_m3512093fc8f807a3))
                        .calculateCost(this.behavior.secretInternalGetCalculationContext())
                     >= 1000000.0
                  && local10_104_m3512093fc8f807a3) {
                  this.logDebug("Something has changed in the world and a future movement has become impossible. Cancelling.");
                  this.cancel();
                  return true;
               }
            }
         }

         double local11_109_m3512093fc8f807a3 = local1_5_m3512093fc8f807a3.recalculateCost(this.behavior.secretInternalGetCalculationContext());
         if (local11_109_m3512093fc8f807a3 >= 1000000.0 && local10_104_m3512093fc8f807a3) {
            this.logDebug("Something has changed in the world and this movement has become impossible. Cancelling.");
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel impossible");
            this.cancel();
            return true;
         }

         if (!local1_5_m3512093fc8f807a3.calculatedWhileLoaded()
            && local11_109_m3512093fc8f807a3 - this.currentMovementOriginalCostEstimate > Baritone.settings().maxCostIncrease.value
            && local10_104_m3512093fc8f807a3) {
            this.logDebug("Original cost " + this.currentMovementOriginalCostEstimate + " current cost " + local11_109_m3512093fc8f807a3 + ". Cancelling.");
            this.cancel();
            return true;
         }

         if (this.shouldPause()) {
            this.logDebug("Pausing since current best path is a backtrack");
            this.clearKeys();
            return true;
         }

         if (this.noProgress()) {
            return true;
         }

         this.behavior.baritone.getWalkHumanizer().routeGaze(this.path, this.pathPosition);
         WalkHumanizer.Run local14_114_m3512093fc8f807a3 = this.behavior
            .baritone
            .getWalkHumanizer()
            .plan(this.path, this.pathPosition, local9_83_m3512093fc8f807a3);
         MovementStatus local13_115_m3512093fc8f807a3;
         if (local14_114_m3512093fc8f807a3 != null) {
            this.behavior.baritone.getWalkHumanizer().steer(local14_114_m3512093fc8f807a3);
            local13_115_m3512093fc8f807a3 = MovementStatus.RUNNING;
         } else {
            local13_115_m3512093fc8f807a3 = local1_5_m3512093fc8f807a3.update();
         }

         if (BREAK_AHEAD && local13_115_m3512093fc8f807a3 == MovementStatus.RUNNING) {
            this.breakAhead(local1_5_m3512093fc8f807a3, local9_83_m3512093fc8f807a3);
         }

         if (this.seesaw()) {
            return true;
         }

         if (local13_115_m3512093fc8f807a3 == MovementStatus.UNREACHABLE || local13_115_m3512093fc8f807a3 == MovementStatus.FAILED) {
            this.logDebug("Movement returns status " + local13_115_m3512093fc8f807a3);
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel status " + local13_115_m3512093fc8f807a3);
            if (!this.entered && local13_115_m3512093fc8f807a3 != MovementStatus.FAILED) {
               sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "stale start, edge kept");
            } else {
               this.failHere("движение ответило " + local13_115_m3512093fc8f807a3);
            }

            this.cancel();
            return true;
         } else {
            if (local13_115_m3512093fc8f807a3 == MovementStatus.SUCCESS) {
               this.pathPosition++;
               this.onChangeInPathPosition();
               this.onTick();
               return true;
            }

            if (Baritone.settings().stepJumpFlight.value) {
               this.stepFlight(local1_5_m3512093fc8f807a3, local14_114_m3512093fc8f807a3 != null);
            } else {
               this.earlyStepJump(local1_5_m3512093fc8f807a3);
            }

            this.sprintNextTick = this.shouldSprintNextTick();
            this.sprintNextTick = this.behavior
               .baritone
               .getWalkHumanizer()
               .gateSprint(this.sprintNextTick, this.behavior.baritone.getLookBehavior().yawResidualDeg());
            if (this.swapped) {
               this.swapped = false;
               if (!this.sprintNextTick
                  && this.sprintLastTick
                  && this.ctx.player().onGround()
                  && this.behavior.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_FORWARD)) {
                  this.sprintNextTick = true;
               }
            }

            if (FRESH_PATH_SPRINT > 0
               && !this.sprintNextTick
               && this.pathPosition == 0
               && this.ticksOnCurrent <= FRESH_PATH_SPRINT
               && (local1_5_m3512093fc8f807a3 instanceof MovementTraverse || local1_5_m3512093fc8f807a3 instanceof MovementDiagonal)
               && this.ctx.player().onGround()
               && !this.ctx.player().isInWater()
               && Baritone.settings().allowSprint.value
               && this.ctx.player().getFoodData().getFoodLevel() > 6
               && this.behavior.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_FORWARD)
               && Math.abs(this.behavior.baritone.getLookBehavior().yawResidualDeg()) <= 20.0F
               && !this.approachingRiskyFall()) {
               this.sprintNextTick = true;
            }

            if (Baritone.settings().forceSprint.value
               && !this.sprintNextTick
               && this.ctx.player().onGround()
               && !this.ctx.player().isInWater()
               && Baritone.settings().allowSprint.value
               && this.ctx.player().getFoodData().getFoodLevel() > 6
               && this.behavior.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_FORWARD)
               && !this.approachingRiskyFall()) {
               this.sprintNextTick = true;
            }

            if (Baritone.settings().humanSwim.value && this.ctx.player().isInWater()) {
               this.sprintNextTick = true;
               if (Baritone.settings().descendWaterSink.value
                  && !this.ctx.player().isSwimming()
                  && local1_5_m3512093fc8f807a3.getDest().y < this.ctx.playerFeet().y) {
                  this.sprintNextTick = false;
               }
            } else if (!this.ctx.player().onGround()) {
               this.sprintNextTick = this.sprintLastTick && this.behavior.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_FORWARD);
               if (this.behavior.baritone.getInputOverrideHandler().flightActive()) {
                  this.sprintNextTick = this.behavior.baritone.getInputOverrideHandler().flightSprint()
                     && this.behavior.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_FORWARD);
               }
            }

            this.sprintLastTick = this.sprintNextTick;
            this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.SPRINT, this.sprintNextTick);
            if (!this.sprintNextTick) {
               this.ctx.player().setSprinting(false);
            }

            this.arriveIntoDip(local1_5_m3512093fc8f807a3);
            this.ticksOnCurrent++;
            if (this.ticksOnCurrent > this.currentMovementOriginalCostEstimate + Baritone.settings().movementTimeoutTicks.value.intValue()) {
               this.logDebug(
                  "This movement has taken too long ("
                     + this.ticksOnCurrent
                     + " ticks, expected "
                     + this.currentMovementOriginalCostEstimate
                     + "). Cancelling."
               );
               sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel timeout");
               this.failHere("тайм-аут " + this.ticksOnCurrent + " т");
               this.cancel();
               return true;
            } else {
               return local10_104_m3512093fc8f807a3;
            }
         }
      } else {
         this.logDebug("Knocked off the fall movement, cancelling path");
         sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "exec-cancel fall-off");
         this.cancel();
         return false;
      }
   }

   private PathExecutor cutIfTooLong() {
      if (this.pathPosition > Baritone.settings().maxPathHistoryLength.value) {
         int local1_1_mbad0105d86be08a1 = Baritone.settings().pathHistoryCutoffAmount.value;
         CutoffPath local2_2_mbad0105d86be08a1 = new CutoffPath(this.path, local1_1_mbad0105d86be08a1, this.path.length() - 1);
         if (!local2_2_mbad0105d86be08a1.getDest().equals(this.path.getDest())) {
            throw new IllegalStateException(
               String.format("Path has end %s instead of %s after trimming its start", local2_2_mbad0105d86be08a1.getDest(), this.path.getDest())
            );
         }

         this.logDebug("Discarding earliest segment movements, length cut from " + this.path.length() + " to " + local2_2_mbad0105d86be08a1.length());
         PathExecutor local3_4_mbad0105d86be08a1 = new PathExecutor(this.behavior, local2_2_mbad0105d86be08a1);
         local3_4_mbad0105d86be08a1.pathPosition = this.pathPosition - local1_1_mbad0105d86be08a1;
         local3_4_mbad0105d86be08a1.currentMovementOriginalCostEstimate = this.currentMovementOriginalCostEstimate;
         if (this.costEstimateIndex != null) {
            local3_4_mbad0105d86be08a1.costEstimateIndex = this.costEstimateIndex - local1_1_mbad0105d86be08a1;
         }

         local3_4_mbad0105d86be08a1.ticksOnCurrent = this.ticksOnCurrent;
         return local3_4_mbad0105d86be08a1;
      } else {
         return this;
      }
   }

   private void earlyStepJump(IMovement arg0_m693ad688d6d844da) {
      if (!(arg0_m693ad688d6d844da instanceof MovementAscend) && this.plainWalk((Movement)arg0_m693ad688d6d844da) && this.ctx.player().onGround()) {
         MovementAscend upcomingAscend = null;

         for (int local3_4_m693ad688d6d844da = this.pathPosition + 1;
            local3_4_m693ad688d6d844da <= Math.min(this.pathPosition + 3, this.path.length() - 2);
            local3_4_m693ad688d6d844da++
         ) {
            IMovement local4_5_m693ad688d6d844da = this.path.movements().get(local3_4_m693ad688d6d844da);
            if (local4_5_m693ad688d6d844da instanceof MovementAscend candidateAscend) {
               upcomingAscend = candidateAscend;
               break;
            }

            if (!this.plainWalk((Movement)local4_5_m693ad688d6d844da) || local4_5_m693ad688d6d844da.getDest().y != local4_5_m693ad688d6d844da.getSrc().y) {
               break;
            }
         }

         if (upcomingAscend != null && upcomingAscend.headBonkClear()) {
            Vec3 local3_11_m693ad688d6d844da = this.ctx.player().getDeltaMovement();
            double local4_12_m693ad688d6d844da = Math.sqrt(
               local3_11_m693ad688d6d844da.x * local3_11_m693ad688d6d844da.x + local3_11_m693ad688d6d844da.z * local3_11_m693ad688d6d844da.z
            );
            BlockPos local6_13_m693ad688d6d844da = upcomingAscend.getDirection();
            double local7_14_m693ad688d6d844da = Math.sqrt(
               local6_13_m693ad688d6d844da.getX() * local6_13_m693ad688d6d844da.getX()
                  + local6_13_m693ad688d6d844da.getZ() * local6_13_m693ad688d6d844da.getZ()
            );
            if (!(local4_12_m693ad688d6d844da < 0.07)) {
               boolean local9_18_m693ad688d6d844da = local7_14_m693ad688d6d844da >= 0.5
                  && (local3_11_m693ad688d6d844da.x * local6_13_m693ad688d6d844da.getX() + local3_11_m693ad688d6d844da.z * local6_13_m693ad688d6d844da.getZ())
                        / (local4_12_m693ad688d6d844da * local7_14_m693ad688d6d844da)
                     >= 0.8;
               double local10_19_m693ad688d6d844da = MovementHelper.stepFaceDistance(this.ctx, 3.0);
               if (!(local10_19_m693ad688d6d844da < 0.0)) {
                  if (Baritone.settings().stepJumpAim.value) {
                     BetterBlockPos local12_21_m693ad688d6d844da = upcomingAscend.getDest();
                     if (MoveGeom.stepBlockAhead(
                           this.ctx.player().getX(),
                           this.ctx.player().getZ(),
                           local3_11_m693ad688d6d844da.x / local4_12_m693ad688d6d844da,
                           local3_11_m693ad688d6d844da.z / local4_12_m693ad688d6d844da,
                           local12_21_m693ad688d6d844da.x,
                           local12_21_m693ad688d6d844da.z,
                           3.0
                        )
                        < 0.0) {
                        return;
                     }

                     if (!local9_18_m693ad688d6d844da && local10_19_m693ad688d6d844da < MovementHelper.stepClearanceMin(this.ctx) + 0.1) {
                        return;
                     }

                     if (!MoveGeom.jumpRoom(
                        MovementHelper.voxels(this.ctx),
                        this.ctx.player().getX(),
                        this.ctx.player().getY(),
                        this.ctx.player().getZ(),
                        local3_11_m693ad688d6d844da.x / local4_12_m693ad688d6d844da,
                        local3_11_m693ad688d6d844da.z / local4_12_m693ad688d6d844da,
                        local10_19_m693ad688d6d844da
                     )) {
                        return;
                     }
                  } else if (!local9_18_m693ad688d6d844da) {
                     return;
                  }

                  this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
               }
            }
         }
      }
   }

   public boolean failed() {
      return this.failed;
   }

   private Tuple<Vec3, BlockPos> overrideFall(MovementFall arg0_m61e82ec5bb370f16) {
      if (!this.ctx.player().isInWater() && !MovementHelper.isWater(this.ctx, arg0_m61e82ec5bb370f16.getDest())) {
         Vec3i local2_3_m61e82ec5bb370f16 = arg0_m61e82ec5bb370f16.getDirection();
         if (local2_3_m61e82ec5bb370f16.getY() < -3) {
            return null;
         }

         if (!arg0_m61e82ec5bb370f16.toBreakCached.isEmpty()) {
            return null;
         }

         Vec3i local3_6_m61e82ec5bb370f16 = new Vec3i(local2_3_m61e82ec5bb370f16.getX(), 0, local2_3_m61e82ec5bb370f16.getZ());

         int local4_7_m61e82ec5bb370f16;
         label52:
         for (local4_7_m61e82ec5bb370f16 = this.pathPosition + 1;
            local4_7_m61e82ec5bb370f16 < this.path.length() - 1 && local4_7_m61e82ec5bb370f16 < this.pathPosition + 3;
            local4_7_m61e82ec5bb370f16++
         ) {
            IMovement local5_8_m61e82ec5bb370f16 = this.path.movements().get(local4_7_m61e82ec5bb370f16);
            if (!(local5_8_m61e82ec5bb370f16 instanceof MovementTraverse) || !local3_6_m61e82ec5bb370f16.equals(local5_8_m61e82ec5bb370f16.getDirection())) {
               break;
            }

            for (int local6_11_m61e82ec5bb370f16 = local5_8_m61e82ec5bb370f16.getDest().y;
               local6_11_m61e82ec5bb370f16 <= arg0_m61e82ec5bb370f16.getSrc().y + 1;
               local6_11_m61e82ec5bb370f16++
            ) {
               BlockPos local7_12_m61e82ec5bb370f16 = new BlockPos(
                  local5_8_m61e82ec5bb370f16.getDest().x, local6_11_m61e82ec5bb370f16, local5_8_m61e82ec5bb370f16.getDest().z
               );
               if (!MovementHelper.fullyPassable(this.ctx, local7_12_m61e82ec5bb370f16)) {
                  break label52;
               }
            }

            if (!MovementHelper.canWalkOn(this.ctx, local5_8_m61e82ec5bb370f16.getDest().below())) {
               break;
            }
         }

         if (--local4_7_m61e82ec5bb370f16 == this.pathPosition) {
            return null;
         }

         double local5_18_m61e82ec5bb370f16 = local4_7_m61e82ec5bb370f16 - this.pathPosition - 0.4;
         return new Tuple<>(
            new Vec3(
               local3_6_m61e82ec5bb370f16.getX() * local5_18_m61e82ec5bb370f16 + arg0_m61e82ec5bb370f16.getDest().x + 0.5,
               arg0_m61e82ec5bb370f16.getDest().y,
               local3_6_m61e82ec5bb370f16.getZ() * local5_18_m61e82ec5bb370f16 + arg0_m61e82ec5bb370f16.getDest().z + 0.5
            ),
            arg0_m61e82ec5bb370f16.getDest()
               .offset(
                  local3_6_m61e82ec5bb370f16.getX() * (local4_7_m61e82ec5bb370f16 - this.pathPosition),
                  0,
                  local3_6_m61e82ec5bb370f16.getZ() * (local4_7_m61e82ec5bb370f16 - this.pathPosition)
               )
         );
      } else {
         return null;
      }
   }

   private boolean loopedBack(int arg0_m8273d62839c5140d, int arg1_m8273d62839c5140d) {
      if (arg0_m8273d62839c5140d >= 0 && arg0_m8273d62839c5140d < this.path.movements().size()) {
         Movement local3_3_m8273d62839c5140d = (Movement)this.path.movements().get(arg0_m8273d62839c5140d);
         int[] local4_4_m8273d62839c5140d = this.skipBacks.computeIfAbsent(arg0_m8273d62839c5140d, arg0_m3b001bea7fa5df27 -> new int[]{0, -1073741824});
         if (this.execTicks - local4_4_m8273d62839c5140d[1] >= 10) {
            local4_4_m8273d62839c5140d[0]++;
         }

         local4_4_m8273d62839c5140d[1] = this.execTicks;
         int local5_6_m8273d62839c5140d = Math.max(
            local4_4_m8273d62839c5140d[0], this.behavior.baritone.noteSkipBack(local3_3_m8273d62839c5140d.getSrc(), local3_3_m8273d62839c5140d.getDest())
         );
         sg.MovementTraceRecorder.markForPlayer(
            this.ctx.player(),
            "skip-back "
               + arg0_m8273d62839c5140d
               + "->"
               + arg1_m8273d62839c5140d
               + " "
               + local3_3_m8273d62839c5140d.getClass().getSimpleName().replace("Movement", "")
               + " x"
               + local5_6_m8273d62839c5140d
         );
         if (local5_6_m8273d62839c5140d < 2) {
            return false;
         }

         this.behavior.baritone.failEdge(local3_3_m8273d62839c5140d.getSrc(), local3_3_m8273d62839c5140d.getDest(), 60000L);
         sg.MovementTraceRecorder.markForPlayer(
            this.ctx.player(),
            "exec-cancel loop "
               + local3_3_m8273d62839c5140d.getClass().getSimpleName().replace("Movement", "")
               + " "
               + local3_3_m8273d62839c5140d.getSrc().x
               + ","
               + local3_3_m8273d62839c5140d.getSrc().y
               + ","
               + local3_3_m8273d62839c5140d.getSrc().z
               + ">"
               + local3_3_m8273d62839c5140d.getDest().x
               + ","
               + local3_3_m8273d62839c5140d.getDest().y
               + ","
               + local3_3_m8273d62839c5140d.getDest().z
         );
         this.edgeBanTrace(local3_3_m8273d62839c5140d, 60000L, "петля отката x" + local5_6_m8273d62839c5140d);
         this.cancel();
         return true;
      } else {
         return false;
      }
   }

   private Tuple<Double, BlockPos> closestPathPos(IPath arg0_mf9ec97adec82ad0c) {
      double local2_1_mf9ec97adec82ad0c = -1.0;
      BlockPos local4_2_mf9ec97adec82ad0c = null;
      boolean local5_5_mf9ec97adec82ad0c = Baritone.settings().humanSwim.value && this.ctx.player().isInWater();

      for (IMovement local7_7_mf9ec97adec82ad0c : arg0_mf9ec97adec82ad0c.movements()) {
         for (BlockPos local9_9_mf9ec97adec82ad0c : ((Movement)local7_7_mf9ec97adec82ad0c).getValidPositions()) {
            double local10_10_mf9ec97adec82ad0c = VecUtils.entityDistanceToCenter(this.ctx.player(), local9_9_mf9ec97adec82ad0c);
            if (local5_5_mf9ec97adec82ad0c && this.underWaterNode(local9_9_mf9ec97adec82ad0c)) {
               local10_10_mf9ec97adec82ad0c = VecUtils.entityFlatDistanceToCenter(this.ctx.player(), local9_9_mf9ec97adec82ad0c);
            }

            if (local10_10_mf9ec97adec82ad0c < local2_1_mf9ec97adec82ad0c || local2_1_mf9ec97adec82ad0c == -1.0) {
               local2_1_mf9ec97adec82ad0c = local10_10_mf9ec97adec82ad0c;
               local4_2_mf9ec97adec82ad0c = local9_9_mf9ec97adec82ad0c;
            }
         }
      }

      return new Tuple<>(local2_1_mf9ec97adec82ad0c, local4_2_mf9ec97adec82ad0c);
   }

   private boolean noProgress() {
      this.execTicks++;
      if (this.pathPosition > this.maxReached) {
         this.maxReached = this.pathPosition;
         this.sinceProgress = 0;
         return false;
      }

      this.sinceProgress++;
      int local1_2_m082c90dd891f315c = Math.min(Math.max(this.maxReached, 0), this.path.movements().size() - 1);
      Movement local2_3_m082c90dd891f315c = (Movement)this.path.movements().get(local1_2_m082c90dd891f315c);
      double local3_6_m082c90dd891f315c = this.currentMovementOriginalCostEstimate == null ? 20.0 : Math.min(200.0, this.currentMovementOriginalCostEstimate);
      if (this.sinceProgress <= 60.0 + 3.0 * local3_6_m082c90dd891f315c) {
         return false;
      }

      this.behavior.baritone.failEdge(local2_3_m082c90dd891f315c.getSrc(), local2_3_m082c90dd891f315c.getDest(), 60000L);
      sg.MovementTraceRecorder.markForPlayer(
         this.ctx.player(),
         "exec-cancel noprogress "
            + local2_3_m082c90dd891f315c.getClass().getSimpleName().replace("Movement", "")
            + " "
            + local2_3_m082c90dd891f315c.getSrc().x
            + ","
            + local2_3_m082c90dd891f315c.getSrc().y
            + ","
            + local2_3_m082c90dd891f315c.getSrc().z
            + ">"
            + local2_3_m082c90dd891f315c.getDest().x
            + ","
            + local2_3_m082c90dd891f315c.getDest().y
            + ","
            + local2_3_m082c90dd891f315c.getDest().z
      );
      this.edgeBanTrace(local2_3_m082c90dd891f315c, 60000L, "нет продвижения " + this.sinceProgress + " т");
      this.cancel();
      return true;
   }

   private void breakAhead(Movement arg0_m73df1bdf07fc22fc, BlockStateInterface arg1_m73df1bdf07fc22fc) {
      LocalPlayer local3_1_m73df1bdf07fc22fc = this.ctx.player();
      if (local3_1_m73df1bdf07fc22fc != null
         && local3_1_m73df1bdf07fc22fc.onGround()
         && !local3_1_m73df1bdf07fc22fc.isInWater()
         && !local3_1_m73df1bdf07fc22fc.isInLava()
         && arg0_m73df1bdf07fc22fc.toBreak(arg1_m73df1bdf07fc22fc).isEmpty()
         && arg0_m73df1bdf07fc22fc.toPlace(arg1_m73df1bdf07fc22fc).isEmpty()) {
         Vec3 local4_4_m73df1bdf07fc22fc = local3_1_m73df1bdf07fc22fc.getDeltaMovement();
         if (!(
            local4_4_m73df1bdf07fc22fc.x * local4_4_m73df1bdf07fc22fc.x + local4_4_m73df1bdf07fc22fc.z * local4_4_m73df1bdf07fc22fc.z < 0.0025000000000000005
         )) {
            float local5_6_m73df1bdf07fc22fc = (float)Math.toDegrees(Math.atan2(-local4_4_m73df1bdf07fc22fc.x, local4_4_m73df1bdf07fc22fc.z));
            double local6_7_m73df1bdf07fc22fc = this.ctx.playerController().getBlockReachDistance();
            int local8_8_m73df1bdf07fc22fc = Math.min(this.pathPosition + 3, this.path.length() - 1);

            for (int local9_9_m73df1bdf07fc22fc = this.pathPosition + 1;
               local9_9_m73df1bdf07fc22fc <= local8_8_m73df1bdf07fc22fc && local9_9_m73df1bdf07fc22fc < this.path.movements().size();
               local9_9_m73df1bdf07fc22fc++
            ) {
               Movement local10_10_m73df1bdf07fc22fc = (Movement)this.path.movements().get(local9_9_m73df1bdf07fc22fc);
               if (!(local10_10_m73df1bdf07fc22fc instanceof MovementTraverse)
                  && !(local10_10_m73df1bdf07fc22fc instanceof MovementAscend)
                  && !(local10_10_m73df1bdf07fc22fc instanceof MovementDescend)) {
                  return;
               }

               List<BlockPos> local11_12_m73df1bdf07fc22fc = local10_10_m73df1bdf07fc22fc.toBreak(arg1_m73df1bdf07fc22fc);
               if (!local11_12_m73df1bdf07fc22fc.isEmpty()) {
                  BlockPos local12_14_m73df1bdf07fc22fc = local11_12_m73df1bdf07fc22fc.get(0);
                  BlockState local13_15_m73df1bdf07fc22fc = BlockStateInterface.get(this.ctx, local12_14_m73df1bdf07fc22fc);
                  if (!(local13_15_m73df1bdf07fc22fc.getBlock() instanceof FallingBlock)
                     && !(BlockStateInterface.get(this.ctx, local12_14_m73df1bdf07fc22fc.above()).getBlock() instanceof FallingBlock)
                     && !MovementHelper.avoidBreaking(
                        arg1_m73df1bdf07fc22fc,
                        local12_14_m73df1bdf07fc22fc.getX(),
                        local12_14_m73df1bdf07fc22fc.getY(),
                        local12_14_m73df1bdf07fc22fc.getZ(),
                        local13_15_m73df1bdf07fc22fc
                     )) {
                     Optional<Rotation> local14_18_m73df1bdf07fc22fc = RotationUtils.reachable(
                        this.ctx, local12_14_m73df1bdf07fc22fc, local6_7_m73df1bdf07fc22fc
                     );
                     if (!local14_18_m73df1bdf07fc22fc.isEmpty()
                        && !(Math.abs(Mth.wrapDegrees(local14_18_m73df1bdf07fc22fc.get().getYaw() - local5_6_m73df1bdf07fc22fc)) > 20.0F)) {
                        MovementHelper.switchToBestToolFor(this.ctx, local13_15_m73df1bdf07fc22fc);
                        if (local13_15_m73df1bdf07fc22fc.getDestroyProgress(local3_1_m73df1bdf07fc22fc, this.ctx.world(), local12_14_m73df1bdf07fc22fc) < 1.0F) {
                           return;
                        }

                        this.behavior.baritone.getLookBehavior().updateTarget(local14_18_m73df1bdf07fc22fc.get(), true);
                        if (this.ctx.isLookingAt(local12_14_m73df1bdf07fc22fc)) {
                           this.behavior.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
                           if (this.execTicks - this.breakAheadMarkTick > 20) {
                              this.breakAheadMarkTick = this.execTicks;
                              sg.MovementTraceRecorder.markForPlayer(
                                 local3_1_m73df1bdf07fc22fc,
                                 "break-ahead "
                                    + local12_14_m73df1bdf07fc22fc.getX()
                                    + ","
                                    + local12_14_m73df1bdf07fc22fc.getY()
                                    + ","
                                    + local12_14_m73df1bdf07fc22fc.getZ()
                              );
                           }
                        }

                        return;
                     }

                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   public PathExecutor trySplice(PathExecutor arg0_m1911e396888cf5a7) {
      return arg0_m1911e396888cf5a7 == null
         ? this.cutIfTooLong()
         : SplicedPath.trySplice(this.path, arg0_m1911e396888cf5a7.path, false)
            .map(
               arg1_m2fe976ae0883bb76 -> {
                  if (!arg1_m2fe976ae0883bb76.getDest().equals(arg0_m1911e396888cf5a7.getPath().getDest())) {
                     throw new IllegalStateException(
                        String.format(
                           "Path has end %s instead of %s after splicing", arg1_m2fe976ae0883bb76.getDest(), arg0_m1911e396888cf5a7.getPath().getDest()
                        )
                     );
                  }

                  PathExecutor local3_2_m2fe976ae0883bb76 = new PathExecutor(this.behavior, arg1_m2fe976ae0883bb76);
                  local3_2_m2fe976ae0883bb76.pathPosition = this.pathPosition;
                  local3_2_m2fe976ae0883bb76.currentMovementOriginalCostEstimate = this.currentMovementOriginalCostEstimate;
                  local3_2_m2fe976ae0883bb76.costEstimateIndex = this.costEstimateIndex;
                  local3_2_m2fe976ae0883bb76.ticksOnCurrent = this.ticksOnCurrent;
                  return local3_2_m2fe976ae0883bb76;
               }
            )
            .orElseGet(this::cutIfTooLong);
   }

   private void failHere(String arg0_mcfc9078138fc722f) {
      if (this.pathPosition >= 0 && this.pathPosition < this.path.movements().size()) {
         Movement local2_1_mcfc9078138fc722f = (Movement)this.path.movements().get(this.pathPosition);
         this.behavior.baritone.failEdge(local2_1_mcfc9078138fc722f.getSrc(), local2_1_mcfc9078138fc722f.getDest(), 30000L);
         String local3_2_mcfc9078138fc722f = local2_1_mcfc9078138fc722f.getClass().getSimpleName().replace("Movement", "")
            + " "
            + local2_1_mcfc9078138fc722f.getSrc().x
            + ","
            + local2_1_mcfc9078138fc722f.getSrc().y
            + ","
            + local2_1_mcfc9078138fc722f.getSrc().z
            + ">"
            + local2_1_mcfc9078138fc722f.getDest().x
            + ","
            + local2_1_mcfc9078138fc722f.getDest().y
            + ","
            + local2_1_mcfc9078138fc722f.getDest().z;
         sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "edge-fail " + local3_2_mcfc9078138fc722f);
         this.edgeBanTrace(local2_1_mcfc9078138fc722f, 30000L, arg0_mcfc9078138fc722f);
      }
   }

   private static boolean skipNow(IPlayerContext arg0_mdaeb253c27cdc3ad, IMovement arg1_mdaeb253c27cdc3ad) {
      double local2_1_mdaeb253c27cdc3ad = Math.abs(
            arg1_mdaeb253c27cdc3ad.getDirection().getX() * (arg1_mdaeb253c27cdc3ad.getSrc().z + 0.5 - arg0_mdaeb253c27cdc3ad.player().position().z)
         )
         + Math.abs(arg1_mdaeb253c27cdc3ad.getDirection().getZ() * (arg1_mdaeb253c27cdc3ad.getSrc().x + 0.5 - arg0_mdaeb253c27cdc3ad.player().position().x));
      if (local2_1_mdaeb253c27cdc3ad > 0.3) {
         return false;
      }

      BlockPos local4_3_mdaeb253c27cdc3ad = arg1_mdaeb253c27cdc3ad.getSrc().subtract(arg1_mdaeb253c27cdc3ad.getDirection()).above(2);
      if (MovementHelper.fullyPassable(arg0_mdaeb253c27cdc3ad, local4_3_mdaeb253c27cdc3ad)) {
         return true;
      }

      double local5_5_mdaeb253c27cdc3ad = Math.abs(
            arg1_mdaeb253c27cdc3ad.getDirection().getX() * (local4_3_mdaeb253c27cdc3ad.getX() + 0.5 - arg0_mdaeb253c27cdc3ad.player().position().x)
         )
         + Math.abs(arg1_mdaeb253c27cdc3ad.getDirection().getZ() * (local4_3_mdaeb253c27cdc3ad.getZ() + 0.5 - arg0_mdaeb253c27cdc3ad.player().position().z));
      return local5_5_mdaeb253c27cdc3ad > 0.8;
   }

   public boolean snipsnapifpossible() {
      if (!this.ctx.player().onGround() && this.ctx.world().getFluidState(this.ctx.playerFeet()).isEmpty()) {
         return false;
      }

      if (this.ctx.player().getDeltaMovement().y < -0.1) {
         return false;
      }

      int local1_3_ma932c6e8f195097a = this.path.positions().indexOf(this.ctx.playerFeet());
      if (local1_3_ma932c6e8f195097a == -1) {
         return false;
      }

      this.pathPosition = local1_3_ma932c6e8f195097a;
      this.clearKeys();
      return true;
   }

   public Set<BlockPos> toBreak() {
      return Collections.unmodifiableSet(this.toBreak);
   }

   private boolean plainWalk(Movement arg0_m6a3c24e7fda55199) {
      if (!(arg0_m6a3c24e7fda55199 instanceof MovementTraverse)
         && !(arg0_m6a3c24e7fda55199 instanceof MovementDiagonal)
         && !(arg0_m6a3c24e7fda55199 instanceof MovementAscend)
         && !(arg0_m6a3c24e7fda55199 instanceof MovementDescend)
         && !(arg0_m6a3c24e7fda55199 instanceof MovementFall)
         && !(arg0_m6a3c24e7fda55199 instanceof MovementDownward)) {
         return false;
      }

      BlockStateInterface local2_2_m6a3c24e7fda55199 = new BlockStateInterface(this.ctx);
      return arg0_m6a3c24e7fda55199.toBreak(local2_2_m6a3c24e7fda55199).isEmpty() && arg0_m6a3c24e7fda55199.toPlace(local2_2_m6a3c24e7fda55199).isEmpty();
   }

   private static boolean sprintableAscend(
      IPlayerContext arg0_mbd96c5e0af599990, MovementTraverse arg1_mbd96c5e0af599990, MovementAscend arg2_mbd96c5e0af599990, IMovement arg3_mbd96c5e0af599990
   ) {
      if (!Baritone.settings().sprintAscends.value) {
         return false;
      }

      if (!arg1_mbd96c5e0af599990.getDirection().equals(arg2_mbd96c5e0af599990.getDirection().below())) {
         return false;
      }

      if (arg3_mbd96c5e0af599990.getDirection().getX() == arg2_mbd96c5e0af599990.getDirection().getX()
         && arg3_mbd96c5e0af599990.getDirection().getZ() == arg2_mbd96c5e0af599990.getDirection().getZ()) {
         if (!MovementHelper.canWalkOn(arg0_mbd96c5e0af599990, arg1_mbd96c5e0af599990.getDest().below())) {
            return false;
         }

         if (!MovementHelper.canWalkOn(arg0_mbd96c5e0af599990, arg2_mbd96c5e0af599990.getDest().below())) {
            return false;
         }

         if (!arg2_mbd96c5e0af599990.toBreakCached.isEmpty()) {
            return false;
         }

         for (int local4_8_mbd96c5e0af599990 = 0; local4_8_mbd96c5e0af599990 < 2; local4_8_mbd96c5e0af599990++) {
            for (int local5_9_mbd96c5e0af599990 = 0; local5_9_mbd96c5e0af599990 < 3; local5_9_mbd96c5e0af599990++) {
               BlockPos local6_10_mbd96c5e0af599990 = arg1_mbd96c5e0af599990.getSrc().above(local5_9_mbd96c5e0af599990);
               if (local4_8_mbd96c5e0af599990 == 1) {
                  local6_10_mbd96c5e0af599990 = local6_10_mbd96c5e0af599990.offset(arg1_mbd96c5e0af599990.getDirection());
               }

               if (!MovementHelper.fullyPassable(arg0_mbd96c5e0af599990, local6_10_mbd96c5e0af599990)) {
                  return false;
               }
            }
         }

         return MovementHelper.avoidWalkingInto(arg0_mbd96c5e0af599990.world().getBlockState(arg1_mbd96c5e0af599990.getSrc().above(3)))
            ? false
            : !MovementHelper.avoidWalkingInto(arg0_mbd96c5e0af599990.world().getBlockState(arg2_mbd96c5e0af599990.getDest().above(2)));
      } else {
         return false;
      }
   }

   private boolean shouldPause() {
      Optional<AbstractNodeCostSearch> local1_1_mf709957df33539d9 = this.behavior.getInProgress();
      if (!local1_1_mf709957df33539d9.isPresent()) {
         return false;
      }

      if (this.behavior.isRetargetPending()) {
         return false;
      }

      if (!this.ctx.player().onGround()) {
         return false;
      }

      if (!MovementHelper.canWalkOn(this.ctx, this.ctx.playerFeet().below())) {
         return false;
      }

      if (!MovementHelper.canWalkThrough(this.ctx, this.ctx.playerFeet()) || !MovementHelper.canWalkThrough(this.ctx, this.ctx.playerFeet().above())) {
         return false;
      }

      if (!this.path.movements().get(this.pathPosition).safeToCancel()) {
         return false;
      }

      Optional<IPath> local2_9_mf709957df33539d9 = local1_1_mf709957df33539d9.get().bestPathSoFar();
      if (!local2_9_mf709957df33539d9.isPresent()) {
         return false;
      }

      List<BetterBlockPos> local3_11_mf709957df33539d9 = local2_9_mf709957df33539d9.get().positions();
      if (local3_11_mf709957df33539d9.size() >= 8 && this.path.length() - this.pathPosition >= 3) {
         local3_11_mf709957df33539d9 = local3_11_mf709957df33539d9.subList(1, local3_11_mf709957df33539d9.size());
         boolean local4_14_mf709957df33539d9 = local3_11_mf709957df33539d9.contains(this.ctx.playerFeet());
         if (local4_14_mf709957df33539d9) {
            sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "pause-backtrack");
         }

         return local4_14_mf709957df33539d9;
      } else {
         return false;
      }
   }

   private void markMovement() {
      if (sg.MovementTraceRecorder.isRecording() && this.pathPosition < this.path.movements().size()) {
         Movement local1_1_m332215ef511e1a4c = (Movement)this.path.movements().get(this.pathPosition);
         sg.MovementTraceRecorder.markForPlayer(
            this.ctx.player(),
            "mv "
               + this.pathPosition
               + "/"
               + this.path.movements().size()
               + " "
               + local1_1_m332215ef511e1a4c.getClass().getSimpleName().replace("Movement", "")
               + " "
               + local1_1_m332215ef511e1a4c.getSrc().x
               + ","
               + local1_1_m332215ef511e1a4c.getSrc().y
               + ","
               + local1_1_m332215ef511e1a4c.getSrc().z
               + ">"
               + local1_1_m332215ef511e1a4c.getDest().x
               + ","
               + local1_1_m332215ef511e1a4c.getDest().y
               + ","
               + local1_1_m332215ef511e1a4c.getDest().z
               + (local1_1_m332215ef511e1a4c.toWalkInto(new BlockStateInterface(this.ctx)).isEmpty() ? "" : " corner")
         );
      }
   }

   private void arriveIntoDip(Movement arg0_mcd3611c5c3c1a301) {
      if (this.pathPosition == this.path.length() - 2 && !this.ctx.player().isInWater()) {
         BetterBlockPos local2_3_mcd3611c5c3c1a301 = arg0_mcd3611c5c3c1a301.getSrc();
         BetterBlockPos local3_4_mcd3611c5c3c1a301 = arg0_mcd3611c5c3c1a301.getDest();
         if (local3_4_mcd3611c5c3c1a301.y < local2_3_mcd3611c5c3c1a301.y
            && this.path.getGoal() != null
            && this.path.getGoal().isInGoal(local3_4_mcd3611c5c3c1a301)) {
            Vec3 local4_7_mcd3611c5c3c1a301 = this.ctx.player().getDeltaMovement();
            double local5_8_mcd3611c5c3c1a301 = Math.sqrt(
               local4_7_mcd3611c5c3c1a301.x * local4_7_mcd3611c5c3c1a301.x + local4_7_mcd3611c5c3c1a301.z * local4_7_mcd3611c5c3c1a301.z
            );
            double local7_11_mcd3611c5c3c1a301 = local5_8_mcd3611c5c3c1a301 > 0.05
               ? local4_7_mcd3611c5c3c1a301.x / local5_8_mcd3611c5c3c1a301
               : local3_4_mcd3611c5c3c1a301.x - local2_3_mcd3611c5c3c1a301.x;
            double local9_14_mcd3611c5c3c1a301 = local5_8_mcd3611c5c3c1a301 > 0.05
               ? local4_7_mcd3611c5c3c1a301.z / local5_8_mcd3611c5c3c1a301
               : local3_4_mcd3611c5c3c1a301.z - local2_3_mcd3611c5c3c1a301.z;
            double local11_15_mcd3611c5c3c1a301 = Math.sqrt(
               local7_11_mcd3611c5c3c1a301 * local7_11_mcd3611c5c3c1a301 + local9_14_mcd3611c5c3c1a301 * local9_14_mcd3611c5c3c1a301
            );
            Voxels local13_16_mcd3611c5c3c1a301 = MovementHelper.voxels(this.ctx);
            if (!(local11_15_mcd3611c5c3c1a301 < 1.0E-6)
               && MoveGeom.dipSkim(
                  local13_16_mcd3611c5c3c1a301,
                  local3_4_mcd3611c5c3c1a301.x,
                  local3_4_mcd3611c5c3c1a301.y,
                  local3_4_mcd3611c5c3c1a301.z,
                  local7_11_mcd3611c5c3c1a301 / local11_15_mcd3611c5c3c1a301,
                  local9_14_mcd3611c5c3c1a301 / local11_15_mcd3611c5c3c1a301
               )) {
               Vec3 local14_19_mcd3611c5c3c1a301 = this.ctx.player().position();
               int local15_20_mcd3611c5c3c1a301 = MoveGeom.arriveKeys(
                  this.ctx.playerRotations().getYaw(),
                  local14_19_mcd3611c5c3c1a301.x,
                  local14_19_mcd3611c5c3c1a301.z,
                  local4_7_mcd3611c5c3c1a301.x,
                  local4_7_mcd3611c5c3c1a301.z,
                  local3_4_mcd3611c5c3c1a301.x + 0.5,
                  local3_4_mcd3611c5c3c1a301.z + 0.5,
                  MoveGeom.slip(local13_16_mcd3611c5c3c1a301, local14_19_mcd3611c5c3c1a301.x, local14_19_mcd3611c5c3c1a301.y, local14_19_mcd3611c5c3c1a301.z),
                  0.12
               );
               InputOverrideHandler local16_21_mcd3611c5c3c1a301 = this.behavior.baritone.getInputOverrideHandler();
               local16_21_mcd3611c5c3c1a301.setInputForceState(Input.MOVE_FORWARD, (local15_20_mcd3611c5c3c1a301 & 1) != 0);
               local16_21_mcd3611c5c3c1a301.setInputForceState(Input.MOVE_BACK, (local15_20_mcd3611c5c3c1a301 & 64) != 0);
               local16_21_mcd3611c5c3c1a301.setInputForceState(Input.MOVE_LEFT, (local15_20_mcd3611c5c3c1a301 & 2) != 0);
               local16_21_mcd3611c5c3c1a301.setInputForceState(Input.MOVE_RIGHT, (local15_20_mcd3611c5c3c1a301 & 4) != 0);
               local16_21_mcd3611c5c3c1a301.setInputForceState(Input.JUMP, false);
               local16_21_mcd3611c5c3c1a301.setInputForceState(Input.SPRINT, false);
               this.ctx.player().setSprinting(false);
               this.sprintLastTick = false;
               if (!this.arriveMarked) {
                  this.arriveMarked = true;
                  sg.MovementTraceRecorder.markForPlayer(
                     this.ctx.player(), "arrive-dip " + local3_4_mcd3611c5c3c1a301.x + "," + local3_4_mcd3611c5c3c1a301.y + "," + local3_4_mcd3611c5c3c1a301.z
                  );
               }
            }
         }
      }
   }

   private void clearKeys() {
      this.behavior.baritone.getInputOverrideHandler().clearAllKeys();
   }

   private static boolean atOwnStep(Movement arg0_m92c9cea77cf81cae, BetterBlockPos arg1_m92c9cea77cf81cae) {
      boolean local2_4_m92c9cea77cf81cae = arg0_m92c9cea77cf81cae instanceof MovementAscend
         || arg0_m92c9cea77cf81cae instanceof MovementDiagonal && arg0_m92c9cea77cf81cae.getDest().y > arg0_m92c9cea77cf81cae.getSrc().y;
      return local2_4_m92c9cea77cf81cae
         && (arg1_m92c9cea77cf81cae.equals(arg0_m92c9cea77cf81cae.getSrc()) || arg1_m92c9cea77cf81cae.equals(arg0_m92c9cea77cf81cae.getSrc().above()));
   }

   public Set<BlockPos> toWalkInto() {
      return Collections.unmodifiableSet(this.toWalkInto);
   }
}

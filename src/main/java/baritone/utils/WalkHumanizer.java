package baritone.utils;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.movement.IMovement;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.HumanMotion;
import baritone.api.utils.HumanPersona;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.Rotation;
import baritone.api.utils.Voxels;
import baritone.api.utils.input.Input;
import baritone.api.utils.interfaces.IGoalRenderPos;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.pathing.movement.movements.MovementAscend;
import baritone.pathing.movement.movements.MovementDescend;
import baritone.pathing.movement.movements.MovementDiagonal;
import baritone.pathing.movement.movements.MovementTraverse;
import baritone.pathing.path.PathExecutor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import sg.MovementTraceRecorder;

public final class WalkHumanizer {
   private static final double HUG = 1.1;
   private static final double CHECK_HALF = 0.45;
   private static final double WANDER_CHECK_HALF = 0.42;
   private static final double SAMPLE = 0.25;
   private static final float THROUGH_MAX_DEG = 100.0F;
   private static final double DROP_CHANCE = 0.0025;
   private static final float OLD_GATE_DEG = 25.0F;
   private static final float TURN_DEG_PER_TICK = 20.0F;
   private final Baritone baritone;
   private final IPlayerContext ctx;
   private final Random rand = new Random();
   private HumanPersona persona;
   private HumanMotion.Pink wanderSlow;
   private HumanMotion.Pink wanderFast;
   private HumanMotion.Pink pitchNoise;
   private int wanderTick = Integer.MIN_VALUE;
   private double wanderLat;
   private int pitchTick = -1073741824;
   private float pitchTargetDeg;
   private double pitchVel;
   private boolean pitchInit;
   private float lastYawSeen;
   private boolean turning;
   private int coupleSign = 1;
   private final Map<Long, Boolean> cellCache = new HashMap<>();
   private int cellCacheTick = Integer.MIN_VALUE;
   private int smoothFrom = -1;
   private int smoothEnd = -1;
   private Object smoothPath;
   private boolean smoothingNow;
   private WalkHumanizer.Gate gate = WalkHumanizer.Gate.OK;
   private float gateOff = 25.0F;
   private float gateOn = 25.0F;
   private double dropBudget;
   private int resumeAtTick;
   private int dropUntilTick;
   private int strafeSide;
   private int strafeTick = -1073741824;
   private int strafeLast;
   private int strafeEnded = -1073741824;
   private static final int STRAFE_FLIP_LOCK = 20;
   private final MoveGeom.FaceTurn faceTurn = new MoveGeom.FaceTurn();
   private static final float STEP_FACE_MAX_ERR = Float.parseFloat(System.getProperty("move.stepFaceErr", "60"));
   private static final float BIG_ERR_DEG = 100.0F;
   private static final float TURN_SIDE_DEG = 67.5F;
   private static final double CORNER_HALF = 0.33;
   private static final double[] CORNER_SHIFTS = new double[]{0.1, 0.18, 0.25, -0.1, -0.18, -0.25};
   private boolean bigErrHold;
   private int bigErrTick = -1073741824;
   private static final boolean WALL_NO_DIVE = !"false".equals(System.getProperty("move.wallNoDive"));
   private static final double SWIM_AHEAD = 4.0;
   private double routeShallow = Double.POSITIVE_INFINITY;
   private long routeSalt = new Random().nextLong();
   static final double ROUTE_LANE = 1.55;
   static final double STEP_REACH = 0.36;
   static final double ROUTE_PERIOD = 7.0;
   private WorldVoxels stepVoxels;
   private int stepVoxelsTick = -1073741824;
   private Object stepVoxelsLevel;
   private boolean hopping;
   private boolean wasAirborne;
   private int calmUntil = Integer.MIN_VALUE;
   private static final double SLIPPERY_FRICTION = 0.7;
   private Vec3 routeGaze;
   private int routeGazeTick = -1073741824;
   private int routeNodesLeft = Integer.MAX_VALUE;
   private boolean routeToGoal;
   private boolean routeDryAhead;
   private List<BetterBlockPos> routeStraightPath;
   private int routeStraightFrom;
   private BlockStateInterface lastBsi;
   private boolean bridging;
   private Goal lastCarrot;
   private int carrotOffUntil = Integer.MIN_VALUE;
   private final PlayerClock clock = new PlayerClock();

   public WalkHumanizer.Run plan(IPath arg0_m8f35211f3b06e65e, int arg1_m8f35211f3b06e65e, BlockStateInterface arg2_m8f35211f3b06e65e) {
      this.smoothingNow = false;
      if (Baritone.settings().humanStraightenPath.value && this.ctx.player() != null) {
         List<BetterBlockPos> local4_3_m8f35211f3b06e65e = arg0_m8f35211f3b06e65e.positions();
         List<IMovement> local5_4_m8f35211f3b06e65e = arg0_m8f35211f3b06e65e.movements();
         int local6_5_m8f35211f3b06e65e = local4_3_m8f35211f3b06e65e.size();
         if (arg1_m8f35211f3b06e65e >= 0 && arg1_m8f35211f3b06e65e < local6_5_m8f35211f3b06e65e - 2) {
            int local7_8_m8f35211f3b06e65e = this.lookahead();
            if (local7_8_m8f35211f3b06e65e <= 0) {
               return null;
            }

            int local8_10_m8f35211f3b06e65e = arg1_m8f35211f3b06e65e;

            while (
               local8_10_m8f35211f3b06e65e < local6_5_m8f35211f3b06e65e - 1
                  && local8_10_m8f35211f3b06e65e - arg1_m8f35211f3b06e65e < local7_8_m8f35211f3b06e65e
                  && this.smoothable(local5_4_m8f35211f3b06e65e.get(local8_10_m8f35211f3b06e65e), arg2_m8f35211f3b06e65e)
            ) {
               local8_10_m8f35211f3b06e65e++;
            }

            this.smoothPath = arg0_m8f35211f3b06e65e;
            this.smoothFrom = arg1_m8f35211f3b06e65e;
            this.smoothEnd = local8_10_m8f35211f3b06e65e;
            if (local8_10_m8f35211f3b06e65e < arg1_m8f35211f3b06e65e + 2) {
               return null;
            }

            Vec3 local9_13_m8f35211f3b06e65e = this.ctx.player().position();
            int local10_14_m8f35211f3b06e65e = local4_3_m8f35211f3b06e65e.get(arg1_m8f35211f3b06e65e).y;
            this.lastBsi = arg2_m8f35211f3b06e65e;
            int local11_15_m8f35211f3b06e65e = this.tick();
            if (local11_15_m8f35211f3b06e65e != this.cellCacheTick) {
               this.cellCacheTick = local11_15_m8f35211f3b06e65e;
               this.cellCache.clear();
            }

            double local12_17_m8f35211f3b06e65e = this.wanderLateral(local11_15_m8f35211f3b06e65e);
            int local14_18_m8f35211f3b06e65e = Math.max(
               arg1_m8f35211f3b06e65e + 2, projectionSegment(local4_3_m8f35211f3b06e65e, arg1_m8f35211f3b06e65e, local9_13_m8f35211f3b06e65e) + 2
            );

            for (int local15_19_m8f35211f3b06e65e = local8_10_m8f35211f3b06e65e;
               local15_19_m8f35211f3b06e65e >= local14_18_m8f35211f3b06e65e;
               local15_19_m8f35211f3b06e65e--
            ) {
               Vec3 local16_20_m8f35211f3b06e65e = this.stepPoint(local4_3_m8f35211f3b06e65e.get(local15_19_m8f35211f3b06e65e));
               if (hugs(
                  local4_3_m8f35211f3b06e65e,
                  arg1_m8f35211f3b06e65e + 1,
                  local15_19_m8f35211f3b06e65e,
                  local9_13_m8f35211f3b06e65e,
                  local16_20_m8f35211f3b06e65e
               )) {
                  for (double local20_23_m8f35211f3b06e65e : new double[]{1.0, 0.8, 0.6, 0.4, 0.2, 0.0}) {
                     if (local20_23_m8f35211f3b06e65e == 0.0
                        && local12_17_m8f35211f3b06e65e == 0.0
                        && local15_19_m8f35211f3b06e65e != local8_10_m8f35211f3b06e65e) {
                     }

                     Vec3 local22_25_m8f35211f3b06e65e = offsetPerp(
                        local9_13_m8f35211f3b06e65e, local16_20_m8f35211f3b06e65e, local12_17_m8f35211f3b06e65e * local20_23_m8f35211f3b06e65e
                     );
                     if (this.corridorClearY(
                        arg2_m8f35211f3b06e65e,
                        local9_13_m8f35211f3b06e65e,
                        local22_25_m8f35211f3b06e65e,
                        local10_14_m8f35211f3b06e65e,
                        local4_3_m8f35211f3b06e65e.get(local15_19_m8f35211f3b06e65e).y,
                        local20_23_m8f35211f3b06e65e > 0.0 ? 0.42 : 0.45
                     )) {
                        this.smoothingNow = true;
                        boolean local23_30_m8f35211f3b06e65e = local4_3_m8f35211f3b06e65e.get(local15_19_m8f35211f3b06e65e).y == local10_14_m8f35211f3b06e65e
                           && flatBetween(local4_3_m8f35211f3b06e65e, arg1_m8f35211f3b06e65e, local15_19_m8f35211f3b06e65e);
                        return new WalkHumanizer.Run(
                           local22_25_m8f35211f3b06e65e,
                           local15_19_m8f35211f3b06e65e,
                           local23_30_m8f35211f3b06e65e
                              && this.hopClear(arg2_m8f35211f3b06e65e, local9_13_m8f35211f3b06e65e, local22_25_m8f35211f3b06e65e, local10_14_m8f35211f3b06e65e),
                           local15_19_m8f35211f3b06e65e - arg1_m8f35211f3b06e65e
                        );
                     }

                     if (local12_17_m8f35211f3b06e65e == 0.0) {
                        break;
                     }
                  }
               }
            }

            BetterBlockPos local15_37_m8f35211f3b06e65e = this.ctx.playerFeet();
            boolean local16_38_m8f35211f3b06e65e = ((Movement)local5_4_m8f35211f3b06e65e.get(arg1_m8f35211f3b06e65e))
               .getValidPositions()
               .contains(local15_37_m8f35211f3b06e65e);
            if (!local16_38_m8f35211f3b06e65e) {
               for (int local17_39_m8f35211f3b06e65e = Math.max(
                     arg1_m8f35211f3b06e65e + 1, projectionSegment(local4_3_m8f35211f3b06e65e, arg1_m8f35211f3b06e65e, local9_13_m8f35211f3b06e65e) + 1
                  );
                  local17_39_m8f35211f3b06e65e <= local8_10_m8f35211f3b06e65e;
                  local17_39_m8f35211f3b06e65e++
               ) {
                  Vec3 local18_40_m8f35211f3b06e65e = this.stepPoint(local4_3_m8f35211f3b06e65e.get(local17_39_m8f35211f3b06e65e));
                  if (this.corridorClearY(
                     arg2_m8f35211f3b06e65e,
                     local9_13_m8f35211f3b06e65e,
                     local18_40_m8f35211f3b06e65e,
                     local10_14_m8f35211f3b06e65e,
                     local4_3_m8f35211f3b06e65e.get(local17_39_m8f35211f3b06e65e).y,
                     0.45
                  )) {
                     this.smoothingNow = true;
                     return new WalkHumanizer.Run(
                        local18_40_m8f35211f3b06e65e, local17_39_m8f35211f3b06e65e, false, local17_39_m8f35211f3b06e65e - arg1_m8f35211f3b06e65e
                     );
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public boolean swimInputs(MovementState arg0_m39044ef9ddc52fc7, BetterBlockPos arg1_m39044ef9ddc52fc7) {
      LocalPlayer local3_1_m39044ef9ddc52fc7 = this.ctx.player();
      if (local3_1_m39044ef9ddc52fc7 != null && Baritone.settings().humanSwim.value) {
         arg0_m39044ef9ddc52fc7.setInput(Input.SNEAK, false);
         if (arg1_m39044ef9ddc52fc7 != null && this.ctx.world().getFluidState(arg1_m39044ef9ddc52fc7).isEmpty()) {
            arg0_m39044ef9ddc52fc7.setInput(Input.JUMP, true);
            return true;
         }

         BetterBlockPos local4_5_m39044ef9ddc52fc7 = this.ctx.playerFeet();
         if (arg1_m39044ef9ddc52fc7 != null
            && arg1_m39044ef9ddc52fc7.x == local4_5_m39044ef9ddc52fc7.x
            && arg1_m39044ef9ddc52fc7.z == local4_5_m39044ef9ddc52fc7.z
            && arg1_m39044ef9ddc52fc7.y > (int)Math.floor(local3_1_m39044ef9ddc52fc7.getY())) {
            arg0_m39044ef9ddc52fc7.setInput(Input.JUMP, true);
            return true;
         }

         int local5_7_m39044ef9ddc52fc7 = MoveGeom.swimKeys(local3_1_m39044ef9ddc52fc7.isSwimming(), this.deepWater(), false);
         boolean local6_11_m39044ef9ddc52fc7 = local3_1_m39044ef9ddc52fc7.horizontalCollision
            && this.deepWater()
            && (
               !local3_1_m39044ef9ddc52fc7.isSwimming()
                  || local3_1_m39044ef9ddc52fc7.getDeltaMovement().horizontalDistanceSqr() < 0.0025000000000000005 && this.waterDepth() > 1.0
            );
         arg0_m39044ef9ddc52fc7.setInput(Input.JUMP, (local5_7_m39044ef9ddc52fc7 & 16) != 0 || local6_11_m39044ef9ddc52fc7);
         boolean local7_15_m39044ef9ddc52fc7 = this.diveNeeded();
         if (WALL_NO_DIVE
            && local7_15_m39044ef9ddc52fc7
            && local3_1_m39044ef9ddc52fc7.horizontalCollision
            && arg1_m39044ef9ddc52fc7 != null
            && arg1_m39044ef9ddc52fc7.getY() + 0.5 >= this.ctx.playerFeet().getY()) {
            local7_15_m39044ef9ddc52fc7 = false;
         }

         arg0_m39044ef9ddc52fc7.setInput(Input.SNEAK, local7_15_m39044ef9ddc52fc7);
         if ((local5_7_m39044ef9ddc52fc7 & 8) != 0) {
            arg0_m39044ef9ddc52fc7.setInput(Input.SPRINT, true);
         }

         return true;
      } else {
         return false;
      }
   }

   private int surfaceBlockY() {
      LocalPlayer local1_1_md1adb5046ee70bb5 = this.ctx.player();
      if (local1_1_md1adb5046ee70bb5 == null) {
         return Integer.MIN_VALUE;
      }

      BlockPos local2_3_md1adb5046ee70bb5 = BlockPos.containing(
         local1_1_md1adb5046ee70bb5.getX(), local1_1_md1adb5046ee70bb5.getY() + 0.001, local1_1_md1adb5046ee70bb5.getZ()
      );
      if (this.ctx.world().getFluidState(local2_3_md1adb5046ee70bb5).isEmpty()) {
         local2_3_md1adb5046ee70bb5 = BlockPos.containing(
            local1_1_md1adb5046ee70bb5.getX(),
            local1_1_md1adb5046ee70bb5.getY() + local1_1_md1adb5046ee70bb5.getBbHeight() * 0.5,
            local1_1_md1adb5046ee70bb5.getZ()
         );
         if (this.ctx.world().getFluidState(local2_3_md1adb5046ee70bb5).isEmpty()) {
            return Integer.MIN_VALUE;
         }
      }

      for (int local3_5_md1adb5046ee70bb5 = 0;
         local3_5_md1adb5046ee70bb5 < 24 && !this.ctx.world().getFluidState(local2_3_md1adb5046ee70bb5.above()).isEmpty();
         local3_5_md1adb5046ee70bb5++
      ) {
         local2_3_md1adb5046ee70bb5 = local2_3_md1adb5046ee70bb5.above();
      }

      return local2_3_md1adb5046ee70bb5.getY();
   }

   public boolean nearRouteEnd(int arg0_m7c74d4c40944effa) {
      return this.tick() - this.routeGazeTick <= 1 && this.routeToGoal && this.routeNodesLeft <= arg0_m7c74d4c40944effa;
   }

   public boolean swimToSurface() {
      return this.tick() - this.routeGazeTick <= 1 && this.routeDryAhead || this.nearRouteEnd(2);
   }

   public WalkHumanizer(Baritone arg0_m2b73f6e2ddb314fa) {
      this.baritone = arg0_m2b73f6e2ddb314fa;
      this.ctx = arg0_m2b73f6e2ddb314fa.getPlayerContext();
      this.redrawGate();
   }

   public Vec3 routeGazePoint() {
      return this.tick() - this.routeGazeTick <= 1 ? this.routeGaze : null;
   }

   private boolean cellOk0(BlockStateInterface arg0_m350e9f437b1102d7, int arg1_m350e9f437b1102d7, int arg2_m350e9f437b1102d7, int arg3_m350e9f437b1102d7) {
      BlockState local5_1_m350e9f437b1102d7 = arg0_m350e9f437b1102d7.get0(arg1_m350e9f437b1102d7, arg2_m350e9f437b1102d7, arg3_m350e9f437b1102d7);
      BlockState local6_2_m350e9f437b1102d7 = arg0_m350e9f437b1102d7.get0(arg1_m350e9f437b1102d7, arg2_m350e9f437b1102d7 + 1, arg3_m350e9f437b1102d7);
      if (!local5_1_m350e9f437b1102d7.getFluidState().isEmpty() || !local6_2_m350e9f437b1102d7.getFluidState().isEmpty()) {
         return false;
      }

      if (local5_1_m350e9f437b1102d7.getBlock() instanceof DoorBlock
         || local5_1_m350e9f437b1102d7.getBlock() instanceof FenceGateBlock
         || local6_2_m350e9f437b1102d7.getBlock() instanceof DoorBlock
         || local6_2_m350e9f437b1102d7.getBlock() instanceof FenceGateBlock) {
         return false;
      }

      if (!MovementHelper.avoidWalkingInto(local5_1_m350e9f437b1102d7) && !MovementHelper.avoidWalkingInto(local6_2_m350e9f437b1102d7)) {
         if (MovementHelper.canWalkThrough(
               arg0_m350e9f437b1102d7, arg1_m350e9f437b1102d7, arg2_m350e9f437b1102d7, arg3_m350e9f437b1102d7, local5_1_m350e9f437b1102d7
            )
            && MovementHelper.canWalkThrough(
               arg0_m350e9f437b1102d7, arg1_m350e9f437b1102d7, arg2_m350e9f437b1102d7 + 1, arg3_m350e9f437b1102d7, local6_2_m350e9f437b1102d7
            )) {
            BlockState local7_11_m350e9f437b1102d7 = arg0_m350e9f437b1102d7.get0(arg1_m350e9f437b1102d7, arg2_m350e9f437b1102d7 - 1, arg3_m350e9f437b1102d7);
            return local7_11_m350e9f437b1102d7.getFluidState().isEmpty()
               && MovementHelper.canWalkOn(
                  arg0_m350e9f437b1102d7, arg1_m350e9f437b1102d7, arg2_m350e9f437b1102d7 - 1, arg3_m350e9f437b1102d7, local7_11_m350e9f437b1102d7
               );
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static WalkHumanizer of(IPlayerContext arg0_m1029dfb38ffffce1) {
      if (arg0_m1029dfb38ffffce1 != null && arg0_m1029dfb38ffffce1.player() != null) {
         IBaritone local1_3_m1029dfb38ffffce1 = BaritoneAPI.getProvider().getBaritoneForPlayer(arg0_m1029dfb38ffffce1.player());
         return local1_3_m1029dfb38ffffce1 instanceof Baritone ? ((Baritone)local1_3_m1029dfb38ffffce1).getWalkHumanizer() : null;
      } else {
         return null;
      }
   }

   public double swimColumn() {
      double local1_1_m6c66f4816953c5ff = this.waterColumn();
      LocalPlayer local3_2_m6c66f4816953c5ff = this.ctx.player();
      int local4_3_m6c66f4816953c5ff = this.surfaceBlockY();
      if (local3_2_m6c66f4816953c5ff != null && local4_3_m6c66f4816953c5ff != Integer.MIN_VALUE) {
         local1_1_m6c66f4816953c5ff = Math.min(
            local1_1_m6c66f4816953c5ff,
            this.shallowAround(
               local3_2_m6c66f4816953c5ff.getX(), local3_2_m6c66f4816953c5ff.getZ(), 0.65, local4_3_m6c66f4816953c5ff, local1_1_m6c66f4816953c5ff
            )
         );
         if (this.tick() - this.routeGazeTick <= 1) {
            local1_1_m6c66f4816953c5ff = Math.min(local1_1_m6c66f4816953c5ff, this.routeShallow);
         }

         return local1_1_m6c66f4816953c5ff;
      } else {
         return local1_1_m6c66f4816953c5ff;
      }
   }

   public boolean isBridging() {
      return this.bridging;
   }

   public void bridge(Goal arg0_m6139a740d7210795) {
      if (Baritone.settings().humanBridge.value && this.ctx.player() != null) {
         Vec3 local2_3_m6139a740d7210795 = goalCenter(arg0_m6139a740d7210795, this.ctx.player().position().y);
         Vec3 local3_4_m6139a740d7210795 = this.ctx.player().position();
         if (!Baritone.settings().humanSwim.value || !this.ctx.player().isInWater() || !this.ctx.player().isSwimming() && !this.deepWater()) {
            if (local2_3_m6139a740d7210795 != null && !this.ctx.player().isInWater()) {
               double local4_9_m6139a740d7210795 = local2_3_m6139a740d7210795.x - local3_4_m6139a740d7210795.x;
               double local6_10_m6139a740d7210795 = local2_3_m6139a740d7210795.z - local3_4_m6139a740d7210795.z;
               if (local4_9_m6139a740d7210795 * local4_9_m6139a740d7210795 + local6_10_m6139a740d7210795 * local6_10_m6139a740d7210795 < 4.0) {
                  this.bridgeRelease();
               } else {
                  float local8_12_m6139a740d7210795 = (float)Math.toDegrees(Math.atan2(-local4_9_m6139a740d7210795, local6_10_m6139a740d7210795));
                  this.baritone
                     .getLookBehavior()
                     .updateTarget(new Rotation(local8_12_m6139a740d7210795, this.pitchTarget(this.ctx.playerRotations().getPitch())), false);
                  float local9_13_m6139a740d7210795 = Math.abs(Mth.wrapDegrees(local8_12_m6139a740d7210795 - this.ctx.playerRotations().getYaw()));
                  BlockStateInterface local10_14_m6139a740d7210795 = new BlockStateInterface(this.ctx);
                  int local11_15_m6139a740d7210795 = this.tick();
                  if (local11_15_m6139a740d7210795 != this.cellCacheTick) {
                     this.cellCacheTick = local11_15_m6139a740d7210795;
                     this.cellCache.clear();
                  }

                  boolean local12_19_m6139a740d7210795 = local9_13_m6139a740d7210795 < 60.0F
                     && this.aheadClear(local10_14_m6139a740d7210795, local3_4_m6139a740d7210795, this.ctx.playerRotations().getYaw());
                  InputOverrideHandler local13_20_m6139a740d7210795 = this.baritone.getInputOverrideHandler();
                  local13_20_m6139a740d7210795.setInputForceState(Input.MOVE_FORWARD, local12_19_m6139a740d7210795);
                  local13_20_m6139a740d7210795.setInputForceState(Input.SPRINT, local12_19_m6139a740d7210795);
                  if (local12_19_m6139a740d7210795 && !this.bridging) {
                     sg.MovementTraceRecorder.markForPlayer(this.ctx.player(), "bridge-b");
                  }

                  this.bridging = local12_19_m6139a740d7210795;
               }
            } else {
               this.bridgeRelease();
            }
         } else {
            this.swimBridge(local2_3_m6139a740d7210795);
         }
      } else {
         this.bridgeRelease();
      }
   }

   public double waterDepth() {
      LocalPlayer local1_1_m2921cdd3f7e9a8f6 = this.ctx.player();
      if (local1_1_m2921cdd3f7e9a8f6 == null) {
         return 0.0;
      }

      BlockPos local2_3_m2921cdd3f7e9a8f6 = BlockPos.containing(
         local1_1_m2921cdd3f7e9a8f6.getX(), local1_1_m2921cdd3f7e9a8f6.getY() + 0.001, local1_1_m2921cdd3f7e9a8f6.getZ()
      );
      if (this.ctx.world().getFluidState(local2_3_m2921cdd3f7e9a8f6).isEmpty()) {
         local2_3_m2921cdd3f7e9a8f6 = BlockPos.containing(
            local1_1_m2921cdd3f7e9a8f6.getX(),
            local1_1_m2921cdd3f7e9a8f6.getY() + local1_1_m2921cdd3f7e9a8f6.getBbHeight() * 0.5,
            local1_1_m2921cdd3f7e9a8f6.getZ()
         );
         if (this.ctx.world().getFluidState(local2_3_m2921cdd3f7e9a8f6).isEmpty()) {
            return 0.0;
         }
      }

      for (int local3_5_m2921cdd3f7e9a8f6 = 0;
         local3_5_m2921cdd3f7e9a8f6 < 24 && !this.ctx.world().getFluidState(local2_3_m2921cdd3f7e9a8f6.above()).isEmpty();
         local3_5_m2921cdd3f7e9a8f6++
      ) {
         local2_3_m2921cdd3f7e9a8f6 = local2_3_m2921cdd3f7e9a8f6.above();
      }

      return local2_3_m2921cdd3f7e9a8f6.getY()
            + this.ctx.world().getFluidState(local2_3_m2921cdd3f7e9a8f6).getHeight(this.ctx.world(), local2_3_m2921cdd3f7e9a8f6)
         - local1_1_m2921cdd3f7e9a8f6.getY();
   }

   private Voxels stepVoxels() {
      if (this.ctx.world() == null) {
         return null;
      }

      int local1_2_me425ae7b2b1382f7 = this.tick();
      if (this.stepVoxels == null || local1_2_me425ae7b2b1382f7 != this.stepVoxelsTick || this.stepVoxelsLevel != this.ctx.world()) {
         this.stepVoxels = new WorldVoxels(this.ctx.world(), this.ctx.player());
         this.stepVoxelsTick = local1_2_me425ae7b2b1382f7;
         this.stepVoxelsLevel = this.ctx.world();
      }

      return this.stepVoxels;
   }

   private boolean hopClear(BlockStateInterface arg0_m71925a6c55178b7f, Vec3 arg1_m71925a6c55178b7f, Vec3 arg2_m71925a6c55178b7f, int arg3_m71925a6c55178b7f) {
      double local5_1_m71925a6c55178b7f = arg2_m71925a6c55178b7f.x - arg1_m71925a6c55178b7f.x;
      double local7_2_m71925a6c55178b7f = arg2_m71925a6c55178b7f.z - arg1_m71925a6c55178b7f.z;
      double local9_3_m71925a6c55178b7f = Math.sqrt(
         local5_1_m71925a6c55178b7f * local5_1_m71925a6c55178b7f + local7_2_m71925a6c55178b7f * local7_2_m71925a6c55178b7f
      );
      if (local9_3_m71925a6c55178b7f < 1.0E-6) {
         return false;
      }

      int local11_5_m71925a6c55178b7f = (int)Math.ceil(Math.min(local9_3_m71925a6c55178b7f, 2.5) / 0.25);

      for (int local12_6_m71925a6c55178b7f = 0; local12_6_m71925a6c55178b7f <= local11_5_m71925a6c55178b7f; local12_6_m71925a6c55178b7f++) {
         double local13_7_m71925a6c55178b7f = Math.min(1.0, local12_6_m71925a6c55178b7f * 0.25 / local9_3_m71925a6c55178b7f);
         int local15_8_m71925a6c55178b7f = (int)Math.floor(arg1_m71925a6c55178b7f.x + local5_1_m71925a6c55178b7f * local13_7_m71925a6c55178b7f);
         int local16_9_m71925a6c55178b7f = (int)Math.floor(arg1_m71925a6c55178b7f.z + local7_2_m71925a6c55178b7f * local13_7_m71925a6c55178b7f);
         BlockState local17_10_m71925a6c55178b7f = arg0_m71925a6c55178b7f.get0(
            local15_8_m71925a6c55178b7f, arg3_m71925a6c55178b7f + 2, local16_9_m71925a6c55178b7f
         );
         if (!MovementHelper.canWalkThrough(
            arg0_m71925a6c55178b7f, local15_8_m71925a6c55178b7f, arg3_m71925a6c55178b7f + 2, local16_9_m71925a6c55178b7f, local17_10_m71925a6c55178b7f
         )) {
            return false;
         }
      }

      return true;
   }

   public boolean diveNeeded() {
      LocalPlayer local1_1_m00e59c9219884258 = this.ctx.player();
      return local1_1_m00e59c9219884258 != null
         && Baritone.settings().humanSwim.value
         && local1_1_m00e59c9219884258.isInWater()
         && !local1_1_m00e59c9219884258.isSwimming()
         && !local1_1_m00e59c9219884258.onGround()
         && !local1_1_m00e59c9219884258.isUnderWater()
         && this.deepWater();
   }

   private boolean smoothable(IMovement arg0_m378d9ffec051091d, BlockStateInterface arg1_m378d9ffec051091d) {
      boolean local3_4_m378d9ffec051091d = (arg0_m378d9ffec051091d instanceof MovementAscend || arg0_m378d9ffec051091d instanceof MovementDescend)
         && Baritone.settings().humanRopeSteps.value;
      if (!(arg0_m378d9ffec051091d instanceof MovementTraverse) && !(arg0_m378d9ffec051091d instanceof MovementDiagonal) && !local3_4_m378d9ffec051091d) {
         return false;
      }

      Movement local4_6_m378d9ffec051091d = (Movement)arg0_m378d9ffec051091d;
      BetterBlockPos local5_7_m378d9ffec051091d = local4_6_m378d9ffec051091d.getSrc();
      BetterBlockPos local6_8_m378d9ffec051091d = local4_6_m378d9ffec051091d.getDest();
      if (!local3_4_m378d9ffec051091d && local5_7_m378d9ffec051091d.y != local6_8_m378d9ffec051091d.y) {
         return false;
      }

      if (local3_4_m378d9ffec051091d) {
         if (Math.abs(local5_7_m378d9ffec051091d.y - local6_8_m378d9ffec051091d.y) != 1) {
            return false;
         }

         if (local5_7_m378d9ffec051091d.y < local6_8_m378d9ffec051091d.y
            && (
               !MovementHelper.canWalkThrough(
                     arg1_m378d9ffec051091d,
                     local5_7_m378d9ffec051091d.x,
                     local5_7_m378d9ffec051091d.y + 2,
                     local5_7_m378d9ffec051091d.z,
                     arg1_m378d9ffec051091d.get0(local5_7_m378d9ffec051091d.x, local5_7_m378d9ffec051091d.y + 2, local5_7_m378d9ffec051091d.z)
                  )
                  || !MovementHelper.canWalkThrough(
                     arg1_m378d9ffec051091d,
                     local6_8_m378d9ffec051091d.x,
                     local6_8_m378d9ffec051091d.y + 2,
                     local6_8_m378d9ffec051091d.z,
                     arg1_m378d9ffec051091d.get0(local6_8_m378d9ffec051091d.x, local6_8_m378d9ffec051091d.y + 2, local6_8_m378d9ffec051091d.z)
                  )
            )) {
            return false;
         }
      }

      if (local4_6_m378d9ffec051091d.toBreak(arg1_m378d9ffec051091d).isEmpty()
         && local4_6_m378d9ffec051091d.toPlace(arg1_m378d9ffec051091d).isEmpty()
         && local4_6_m378d9ffec051091d.toWalkInto(arg1_m378d9ffec051091d).isEmpty()) {
         BlockState local7_15_m378d9ffec051091d = arg1_m378d9ffec051091d.get0(
            local5_7_m378d9ffec051091d.x, local5_7_m378d9ffec051091d.y - 1, local5_7_m378d9ffec051091d.z
         );
         if (local7_15_m378d9ffec051091d.getBlock() == Blocks.LADDER || local7_15_m378d9ffec051091d.getBlock() == Blocks.VINE) {
            return false;
         } else if (!MovementHelper.canWalkOn(
               arg1_m378d9ffec051091d, local6_8_m378d9ffec051091d.x, local6_8_m378d9ffec051091d.y - 1, local6_8_m378d9ffec051091d.z
            )
            || !arg1_m378d9ffec051091d.get0(local6_8_m378d9ffec051091d.x, local6_8_m378d9ffec051091d.y - 1, local6_8_m378d9ffec051091d.z)
               .getFluidState()
               .isEmpty()) {
            return false;
         } else if (!this.cellOk(arg1_m378d9ffec051091d, local6_8_m378d9ffec051091d.x, local6_8_m378d9ffec051091d.y, local6_8_m378d9ffec051091d.z)
            || !this.cellOk(arg1_m378d9ffec051091d, local5_7_m378d9ffec051091d.x, local5_7_m378d9ffec051091d.y, local5_7_m378d9ffec051091d.z)) {
            return false;
         } else {
            return !(arg0_m378d9ffec051091d instanceof MovementDiagonal)
               ? true
               : this.cellOk(arg1_m378d9ffec051091d, local5_7_m378d9ffec051091d.x, local5_7_m378d9ffec051091d.y, local6_8_m378d9ffec051091d.z)
                  && this.cellOk(arg1_m378d9ffec051091d, local6_8_m378d9ffec051091d.x, local5_7_m378d9ffec051091d.y, local5_7_m378d9ffec051091d.z);
         }
      } else {
         return false;
      }
   }

   private static int projectionSegment(List<BetterBlockPos> arg0_m9bd2c36d4dc26a6a, int arg1_m9bd2c36d4dc26a6a, Vec3 arg2_m9bd2c36d4dc26a6a) {
      int local3_1_m9bd2c36d4dc26a6a = arg0_m9bd2c36d4dc26a6a.size();
      int local4_2_m9bd2c36d4dc26a6a = -1;
      double local5_3_m9bd2c36d4dc26a6a = Double.MAX_VALUE;

      for (int local7_4_m9bd2c36d4dc26a6a = Math.max(0, arg1_m9bd2c36d4dc26a6a - 1);
         local7_4_m9bd2c36d4dc26a6a < Math.min(local3_1_m9bd2c36d4dc26a6a - 1, arg1_m9bd2c36d4dc26a6a + 9);
         local7_4_m9bd2c36d4dc26a6a++
      ) {
         BetterBlockPos local8_5_m9bd2c36d4dc26a6a = arg0_m9bd2c36d4dc26a6a.get(local7_4_m9bd2c36d4dc26a6a);
         BetterBlockPos local9_6_m9bd2c36d4dc26a6a = arg0_m9bd2c36d4dc26a6a.get(local7_4_m9bd2c36d4dc26a6a + 1);
         double local10_7_m9bd2c36d4dc26a6a = local8_5_m9bd2c36d4dc26a6a.x + 0.5;
         double local12_8_m9bd2c36d4dc26a6a = local8_5_m9bd2c36d4dc26a6a.z + 0.5;
         double local14_9_m9bd2c36d4dc26a6a = local9_6_m9bd2c36d4dc26a6a.x - local8_5_m9bd2c36d4dc26a6a.x;
         double local16_10_m9bd2c36d4dc26a6a = local9_6_m9bd2c36d4dc26a6a.z - local8_5_m9bd2c36d4dc26a6a.z;
         double local18_11_m9bd2c36d4dc26a6a = local14_9_m9bd2c36d4dc26a6a * local14_9_m9bd2c36d4dc26a6a
            + local16_10_m9bd2c36d4dc26a6a * local16_10_m9bd2c36d4dc26a6a;
         double local20_14_m9bd2c36d4dc26a6a = local18_11_m9bd2c36d4dc26a6a < 1.0E-9
            ? 0.0
            : Math.max(
               0.0,
               Math.min(
                  1.0,
                  (
                        (arg2_m9bd2c36d4dc26a6a.x - local10_7_m9bd2c36d4dc26a6a) * local14_9_m9bd2c36d4dc26a6a
                           + (arg2_m9bd2c36d4dc26a6a.z - local12_8_m9bd2c36d4dc26a6a) * local16_10_m9bd2c36d4dc26a6a
                     )
                     / local18_11_m9bd2c36d4dc26a6a
               )
            );
         double local22_15_m9bd2c36d4dc26a6a = local10_7_m9bd2c36d4dc26a6a
            + local14_9_m9bd2c36d4dc26a6a * local20_14_m9bd2c36d4dc26a6a
            - arg2_m9bd2c36d4dc26a6a.x;
         double local24_16_m9bd2c36d4dc26a6a = local12_8_m9bd2c36d4dc26a6a
            + local16_10_m9bd2c36d4dc26a6a * local20_14_m9bd2c36d4dc26a6a
            - arg2_m9bd2c36d4dc26a6a.z;
         double local26_17_m9bd2c36d4dc26a6a = local22_15_m9bd2c36d4dc26a6a * local22_15_m9bd2c36d4dc26a6a
            + local24_16_m9bd2c36d4dc26a6a * local24_16_m9bd2c36d4dc26a6a;
         if (local26_17_m9bd2c36d4dc26a6a < local5_3_m9bd2c36d4dc26a6a - 1.0E-6) {
            local5_3_m9bd2c36d4dc26a6a = local26_17_m9bd2c36d4dc26a6a;
            local4_2_m9bd2c36d4dc26a6a = local7_4_m9bd2c36d4dc26a6a;
         }
      }

      return local4_2_m9bd2c36d4dc26a6a;
   }

   private boolean corridorClearY(
      BlockStateInterface arg0_mb12a6b88aefbe2f2,
      Vec3 arg1_mb12a6b88aefbe2f2,
      Vec3 arg2_mb12a6b88aefbe2f2,
      int arg3_mb12a6b88aefbe2f2,
      int arg4_mb12a6b88aefbe2f2,
      double arg5_mb12a6b88aefbe2f2
   ) {
      if (arg3_mb12a6b88aefbe2f2 == arg4_mb12a6b88aefbe2f2 && !Baritone.settings().humanRopeSteps.value) {
         return this.corridorClear(arg0_mb12a6b88aefbe2f2, arg1_mb12a6b88aefbe2f2, arg2_mb12a6b88aefbe2f2, arg3_mb12a6b88aefbe2f2, arg5_mb12a6b88aefbe2f2);
      }

      double local8_2_mb12a6b88aefbe2f2 = arg2_mb12a6b88aefbe2f2.x - arg1_mb12a6b88aefbe2f2.x;
      double local10_3_mb12a6b88aefbe2f2 = arg2_mb12a6b88aefbe2f2.z - arg1_mb12a6b88aefbe2f2.z;
      double local12_4_mb12a6b88aefbe2f2 = Math.sqrt(
         local8_2_mb12a6b88aefbe2f2 * local8_2_mb12a6b88aefbe2f2 + local10_3_mb12a6b88aefbe2f2 * local10_3_mb12a6b88aefbe2f2
      );
      if (local12_4_mb12a6b88aefbe2f2 < 1.0E-6) {
         return arg3_mb12a6b88aefbe2f2 == arg4_mb12a6b88aefbe2f2;
      }

      int local14_8_mb12a6b88aefbe2f2 = Math.max(1, (int)Math.ceil(local12_4_mb12a6b88aefbe2f2 / 0.25));
      double local15_9_mb12a6b88aefbe2f2 = arg5_mb12a6b88aefbe2f2 - 1.0E-6;
      double local17_10_mb12a6b88aefbe2f2 = -local10_3_mb12a6b88aefbe2f2 / local12_4_mb12a6b88aefbe2f2 * local15_9_mb12a6b88aefbe2f2;
      double local19_11_mb12a6b88aefbe2f2 = local8_2_mb12a6b88aefbe2f2 / local12_4_mb12a6b88aefbe2f2 * local15_9_mb12a6b88aefbe2f2;
      int local21_12_mb12a6b88aefbe2f2 = arg3_mb12a6b88aefbe2f2;
      double local22_13_mb12a6b88aefbe2f2 = arg1_mb12a6b88aefbe2f2.x;
      double local24_14_mb12a6b88aefbe2f2 = arg1_mb12a6b88aefbe2f2.z;

      for (int local26_15_mb12a6b88aefbe2f2 = 1; local26_15_mb12a6b88aefbe2f2 <= local14_8_mb12a6b88aefbe2f2; local26_15_mb12a6b88aefbe2f2++) {
         double local27_16_mb12a6b88aefbe2f2 = (double)local26_15_mb12a6b88aefbe2f2 / local14_8_mb12a6b88aefbe2f2;
         double local29_17_mb12a6b88aefbe2f2 = arg1_mb12a6b88aefbe2f2.x + local8_2_mb12a6b88aefbe2f2 * local27_16_mb12a6b88aefbe2f2;
         double local31_18_mb12a6b88aefbe2f2 = arg1_mb12a6b88aefbe2f2.z + local10_3_mb12a6b88aefbe2f2 * local27_16_mb12a6b88aefbe2f2;
         int local33_19_mb12a6b88aefbe2f2 = this.levelAt(
            arg0_mb12a6b88aefbe2f2, (int)Math.floor(local29_17_mb12a6b88aefbe2f2), local21_12_mb12a6b88aefbe2f2, (int)Math.floor(local31_18_mb12a6b88aefbe2f2)
         );
         if (local33_19_mb12a6b88aefbe2f2 == Integer.MIN_VALUE) {
            return false;
         }

         if (local33_19_mb12a6b88aefbe2f2 > local21_12_mb12a6b88aefbe2f2
            && (
               !jumpRoom(
                     arg0_mb12a6b88aefbe2f2,
                     local22_13_mb12a6b88aefbe2f2,
                     local24_14_mb12a6b88aefbe2f2,
                     local17_10_mb12a6b88aefbe2f2,
                     local19_11_mb12a6b88aefbe2f2,
                     local21_12_mb12a6b88aefbe2f2
                  )
                  || !jumpRoom(
                     arg0_mb12a6b88aefbe2f2,
                     local29_17_mb12a6b88aefbe2f2,
                     local31_18_mb12a6b88aefbe2f2,
                     local17_10_mb12a6b88aefbe2f2,
                     local19_11_mb12a6b88aefbe2f2,
                     local21_12_mb12a6b88aefbe2f2
                  )
            )) {
            return false;
         }

         local21_12_mb12a6b88aefbe2f2 = local33_19_mb12a6b88aefbe2f2;

         for (double local34_23_mb12a6b88aefbe2f2 = -1.0; local34_23_mb12a6b88aefbe2f2 <= 1.0; local34_23_mb12a6b88aefbe2f2 += 2.0) {
            int local36_24_mb12a6b88aefbe2f2 = (int)Math.floor(local29_17_mb12a6b88aefbe2f2 + local17_10_mb12a6b88aefbe2f2 * local34_23_mb12a6b88aefbe2f2);
            int local37_25_mb12a6b88aefbe2f2 = (int)Math.floor(local31_18_mb12a6b88aefbe2f2 + local19_11_mb12a6b88aefbe2f2 * local34_23_mb12a6b88aefbe2f2);
            int local38_26_mb12a6b88aefbe2f2 = this.levelAt(
               arg0_mb12a6b88aefbe2f2, local36_24_mb12a6b88aefbe2f2, local21_12_mb12a6b88aefbe2f2, local37_25_mb12a6b88aefbe2f2
            );
            if (local38_26_mb12a6b88aefbe2f2 == Integer.MIN_VALUE || local38_26_mb12a6b88aefbe2f2 > local21_12_mb12a6b88aefbe2f2) {
               return false;
            }

            if (local38_26_mb12a6b88aefbe2f2 < local21_12_mb12a6b88aefbe2f2
               && !MovementHelper.canWalkThrough(
                  arg0_mb12a6b88aefbe2f2,
                  local36_24_mb12a6b88aefbe2f2,
                  local21_12_mb12a6b88aefbe2f2 + 1,
                  local37_25_mb12a6b88aefbe2f2,
                  arg0_mb12a6b88aefbe2f2.get0(local36_24_mb12a6b88aefbe2f2, local21_12_mb12a6b88aefbe2f2 + 1, local37_25_mb12a6b88aefbe2f2)
               )) {
               return false;
            }
         }

         local22_13_mb12a6b88aefbe2f2 = local29_17_mb12a6b88aefbe2f2;
         local24_14_mb12a6b88aefbe2f2 = local31_18_mb12a6b88aefbe2f2;
      }

      return local21_12_mb12a6b88aefbe2f2 == arg4_mb12a6b88aefbe2f2;
   }

   private int strafeAllowed(int arg0_mc8928635e474f2dc, float arg1_mc8928635e474f2dc, int arg2_mc8928635e474f2dc) {
      if (arg0_mc8928635e474f2dc == this.strafeSide) {
         return arg0_mc8928635e474f2dc;
      } else {
         return this.strafeLast != 0
               && arg0_mc8928635e474f2dc != this.strafeLast
               && arg2_mc8928635e474f2dc - this.strafeEnded < 20
               && arg1_mc8928635e474f2dc <= 100.0F
            ? 0
            : arg0_mc8928635e474f2dc;
      }
   }

   public void carrotFailed() {
      this.carrotOffUntil = this.tick() + 100;
   }

   private int levelAt(BlockStateInterface arg0_md45523c5e5ecd2a3, int arg1_md45523c5e5ecd2a3, int arg2_md45523c5e5ecd2a3, int arg3_md45523c5e5ecd2a3) {
      if (this.cellOk(arg0_md45523c5e5ecd2a3, arg1_md45523c5e5ecd2a3, arg2_md45523c5e5ecd2a3, arg3_md45523c5e5ecd2a3)) {
         return arg2_md45523c5e5ecd2a3;
      } else if (!Baritone.settings().humanRopeSteps.value) {
         return Integer.MIN_VALUE;
      } else if (this.cellOk(arg0_md45523c5e5ecd2a3, arg1_md45523c5e5ecd2a3, arg2_md45523c5e5ecd2a3 + 1, arg3_md45523c5e5ecd2a3)) {
         return arg2_md45523c5e5ecd2a3 + 1;
      } else {
         return this.cellOk(arg0_md45523c5e5ecd2a3, arg1_md45523c5e5ecd2a3, arg2_md45523c5e5ecd2a3 - 1, arg3_md45523c5e5ecd2a3)
            ? arg2_md45523c5e5ecd2a3 - 1
            : Integer.MIN_VALUE;
      }
   }

   public void steerInputs(MovementState arg0_m4548cc543f65a51f, float arg1_m4548cc543f65a51f, boolean arg2_m4548cc543f65a51f) {
      float local4_1_m4548cc543f65a51f = Math.abs(arg1_m4548cc543f65a51f);
      int local5_4_m4548cc543f65a51f = arg1_m4548cc543f65a51f < 0.0F ? -1 : 1;
      int local6_5_m4548cc543f65a51f = this.tick();
      boolean local7_8_m4548cc543f65a51f = local6_5_m4548cc543f65a51f - this.strafeTick <= 1 && this.strafeSide == local5_4_m4548cc543f65a51f;
      float local8_11_m4548cc543f65a51f = local7_8_m4548cc543f65a51f ? this.steerDeg() - 7.0F : this.steerDeg();
      this.strafeTick = local6_5_m4548cc543f65a51f;
      if (this.ctx.player() != null && this.ctx.player().isSwimming()) {
         arg0_m4548cc543f65a51f.setInput(Input.MOVE_FORWARD, true);
         int local9_14_m4548cc543f65a51f = local4_1_m4548cc543f65a51f > local8_11_m4548cc543f65a51f
            ? this.strafeAllowed(local5_4_m4548cc543f65a51f, local4_1_m4548cc543f65a51f, local6_5_m4548cc543f65a51f)
            : 0;
         if (local9_14_m4548cc543f65a51f != 0) {
            arg0_m4548cc543f65a51f.setInput(local9_14_m4548cc543f65a51f < 0 ? Input.MOVE_LEFT : Input.MOVE_RIGHT, true);
         }

         this.strafeMark(local9_14_m4548cc543f65a51f, local6_5_m4548cc543f65a51f);
         this.bigErrHold = false;
      } else {
         boolean local9_21_m4548cc543f65a51f = arg2_m4548cc543f65a51f && this.ctx.player() != null && !this.ctx.player().isInWater();
         boolean local10_24_m4548cc543f65a51f = local9_21_m4548cc543f65a51f && this.ctx.player().horizontalCollision;
         if (local10_24_m4548cc543f65a51f
            && local4_1_m4548cc543f65a51f <= STEP_FACE_MAX_ERR
            && MovementHelper.stepAheadJumpable(this.ctx, this.baritone.getLookBehavior().steerYaw(this.ctx.player().getYRot()))) {
            local10_24_m4548cc543f65a51f = false;
         }

         if (this.faceTurn.update(local9_21_m4548cc543f65a51f, local10_24_m4548cc543f65a51f, arg1_m4548cc543f65a51f, local6_5_m4548cc543f65a51f)) {
            arg0_m4548cc543f65a51f.needPreciseGaze();
         } else if (local4_1_m4548cc543f65a51f <= local8_11_m4548cc543f65a51f) {
            arg0_m4548cc543f65a51f.setInput(Input.MOVE_FORWARD, true);
            this.strafeMark(0, local6_5_m4548cc543f65a51f);
            this.bigErrHold = false;
         } else if (arg2_m4548cc543f65a51f && local4_1_m4548cc543f65a51f > 67.5F && local4_1_m4548cc543f65a51f <= 100.0F && this.flatMoveNow()) {
            arg0_m4548cc543f65a51f.setInput(local5_4_m4548cc543f65a51f < 0 ? Input.MOVE_LEFT : Input.MOVE_RIGHT, true);
            this.strafeMark(local5_4_m4548cc543f65a51f, local6_5_m4548cc543f65a51f);
            this.bigErrHold = true;
            this.bigErrTick = local6_5_m4548cc543f65a51f;
            arg0_m4548cc543f65a51f.needPreciseGaze();
         } else if (!(local4_1_m4548cc543f65a51f <= 100.0F) && arg2_m4548cc543f65a51f) {
            this.strafeMark(0, local6_5_m4548cc543f65a51f);
            this.bigErrHold = true;
            this.bigErrTick = local6_5_m4548cc543f65a51f;
            arg0_m4548cc543f65a51f.needPreciseGaze();
            int local11_44_m4548cc543f65a51f = Math.round(arg1_m4548cc543f65a51f / 45.0F);
            if (local11_44_m4548cc543f65a51f > -4 && local11_44_m4548cc543f65a51f < 4) {
               if (Math.abs(local11_44_m4548cc543f65a51f) == 3) {
                  arg0_m4548cc543f65a51f.setInput(Input.MOVE_BACK, true);
               }

               arg0_m4548cc543f65a51f.setInput(local11_44_m4548cc543f65a51f < 0 ? Input.MOVE_LEFT : Input.MOVE_RIGHT, true);
            } else {
               arg0_m4548cc543f65a51f.setInput(Input.MOVE_BACK, true);
            }
         } else {
            arg0_m4548cc543f65a51f.setInput(Input.MOVE_FORWARD, true);
            int local11_32_m4548cc543f65a51f = this.strafeAllowed(local5_4_m4548cc543f65a51f, local4_1_m4548cc543f65a51f, local6_5_m4548cc543f65a51f);
            if (local11_32_m4548cc543f65a51f != 0) {
               arg0_m4548cc543f65a51f.setInput(local11_32_m4548cc543f65a51f < 0 ? Input.MOVE_LEFT : Input.MOVE_RIGHT, true);
            }

            this.strafeMark(local11_32_m4548cc543f65a51f, local6_5_m4548cc543f65a51f);
            boolean local12_38_m4548cc543f65a51f = local6_5_m4548cc543f65a51f - this.bigErrTick <= 1;
            this.bigErrHold = local4_1_m4548cc543f65a51f > 60.0F || local12_38_m4548cc543f65a51f && this.bigErrHold && local4_1_m4548cc543f65a51f > 40.0F;
            this.bigErrTick = local6_5_m4548cc543f65a51f;
            if (this.bigErrHold) {
               arg0_m4548cc543f65a51f.needPreciseGaze();
            }
         }
      }
   }

   public boolean swimInputs(MovementState arg0_m9780d6d698c687fd) {
      return this.swimInputs(arg0_m9780d6d698c687fd, null);
   }

   private double shallowAround(
      double arg0_m294e754a66ba12fb, double arg1_m294e754a66ba12fb, double arg2_m294e754a66ba12fb, int arg3_m294e754a66ba12fb, double arg4_m294e754a66ba12fb
   ) {
      for (int local10_1_m294e754a66ba12fb = Mth.floor(arg0_m294e754a66ba12fb - arg2_m294e754a66ba12fb);
         local10_1_m294e754a66ba12fb <= Mth.floor(arg0_m294e754a66ba12fb + arg2_m294e754a66ba12fb);
         local10_1_m294e754a66ba12fb++
      ) {
         for (int local11_2_m294e754a66ba12fb = Mth.floor(arg1_m294e754a66ba12fb - arg2_m294e754a66ba12fb);
            local11_2_m294e754a66ba12fb <= Mth.floor(arg1_m294e754a66ba12fb + arg2_m294e754a66ba12fb);
            local11_2_m294e754a66ba12fb++
         ) {
            double local12_3_m294e754a66ba12fb = this.columnAt(local10_1_m294e754a66ba12fb, local11_2_m294e754a66ba12fb, arg3_m294e754a66ba12fb);
            if (!Double.isNaN(local12_3_m294e754a66ba12fb)) {
               arg4_m294e754a66ba12fb = Math.min(arg4_m294e754a66ba12fb, local12_3_m294e754a66ba12fb);
            }
         }
      }

      return arg4_m294e754a66ba12fb;
   }

   public Vec3 cornerSafeStep(BlockPos arg0_m9cb9f4fac9b41a24, BlockPos arg1_m9cb9f4fac9b41a24, Vec3 arg2_m9cb9f4fac9b41a24) {
      if (this.ctx.player() != null && arg0_m9cb9f4fac9b41a24.getY() == arg1_m9cb9f4fac9b41a24.getY()) {
         BlockStateInterface local4_3_m9cb9f4fac9b41a24 = new BlockStateInterface(this.ctx);
         Vec3 local5_4_m9cb9f4fac9b41a24 = this.ctx.player().position();
         int local6_5_m9cb9f4fac9b41a24 = arg1_m9cb9f4fac9b41a24.getY();
         if (this.corridorClearY(
            local4_3_m9cb9f4fac9b41a24, local5_4_m9cb9f4fac9b41a24, arg2_m9cb9f4fac9b41a24, local6_5_m9cb9f4fac9b41a24, local6_5_m9cb9f4fac9b41a24, 0.33
         )) {
            return arg2_m9cb9f4fac9b41a24;
         }

         double local7_7_m9cb9f4fac9b41a24 = arg1_m9cb9f4fac9b41a24.getX() - arg0_m9cb9f4fac9b41a24.getX();
         double local9_8_m9cb9f4fac9b41a24 = arg1_m9cb9f4fac9b41a24.getZ() - arg0_m9cb9f4fac9b41a24.getZ();
         double local11_9_m9cb9f4fac9b41a24 = -local9_8_m9cb9f4fac9b41a24;
         double local13_10_m9cb9f4fac9b41a24 = local7_7_m9cb9f4fac9b41a24;

         for (double local18_12_m9cb9f4fac9b41a24 : CORNER_SHIFTS) {
            Vec3 local20_13_m9cb9f4fac9b41a24 = new Vec3(
               arg1_m9cb9f4fac9b41a24.getX() + 0.5 + local11_9_m9cb9f4fac9b41a24 * local18_12_m9cb9f4fac9b41a24,
               arg2_m9cb9f4fac9b41a24.y,
               arg1_m9cb9f4fac9b41a24.getZ() + 0.5 + local13_10_m9cb9f4fac9b41a24 * local18_12_m9cb9f4fac9b41a24
            );
            if (this.corridorClearY(
               local4_3_m9cb9f4fac9b41a24,
               local5_4_m9cb9f4fac9b41a24,
               local20_13_m9cb9f4fac9b41a24,
               local6_5_m9cb9f4fac9b41a24,
               local6_5_m9cb9f4fac9b41a24,
               0.33
            )) {
               return local20_13_m9cb9f4fac9b41a24;
            }
         }

         return arg2_m9cb9f4fac9b41a24;
      } else {
         return arg2_m9cb9f4fac9b41a24;
      }
   }

   private double wanderLateral(int arg0_m9f43d478565cf312) {
      double local2_1_m9f43d478565cf312 = Baritone.settings().humanWalkWander.value;
      if (local2_1_m9f43d478565cf312 <= 0.0) {
         return 0.0;
      }

      if (arg0_m9f43d478565cf312 != this.wanderTick) {
         this.wanderTick = arg0_m9f43d478565cf312;
         HumanPersona local4_3_m9f43d478565cf312 = this.persona();
         this.wanderLat = local2_1_m9f43d478565cf312
            * (local4_3_m9f43d478565cf312.wanderAmp * this.wanderSlow.next() + local4_3_m9f43d478565cf312.wanderFastAmp * this.wanderFast.next());
      }

      return this.wanderLat;
   }

   public boolean deepWater() {
      BetterBlockPos local1_1_meaddc1a5b5f24a25 = this.ctx.playerFeet();
      return !this.ctx.world().getFluidState(local1_1_meaddc1a5b5f24a25).isEmpty()
         && (
            !this.ctx.world().getFluidState(local1_1_meaddc1a5b5f24a25.below()).isEmpty()
               || !this.ctx.world().getFluidState(local1_1_meaddc1a5b5f24a25.above()).isEmpty()
         );
   }

   private boolean corridorClear(
      BlockStateInterface arg0_me5aad252a4b01976,
      Vec3 arg1_me5aad252a4b01976,
      Vec3 arg2_me5aad252a4b01976,
      int arg3_me5aad252a4b01976,
      double arg4_me5aad252a4b01976
   ) {
      double local7_1_me5aad252a4b01976 = arg2_me5aad252a4b01976.x - arg1_me5aad252a4b01976.x;
      double local9_2_me5aad252a4b01976 = arg2_me5aad252a4b01976.z - arg1_me5aad252a4b01976.z;
      double local11_3_me5aad252a4b01976 = Math.sqrt(
         local7_1_me5aad252a4b01976 * local7_1_me5aad252a4b01976 + local9_2_me5aad252a4b01976 * local9_2_me5aad252a4b01976
      );
      int local13_4_me5aad252a4b01976 = Math.max(1, (int)Math.ceil(local11_3_me5aad252a4b01976 / 0.25));
      double local14_5_me5aad252a4b01976 = arg4_me5aad252a4b01976 - 1.0E-6;

      for (int local16_6_me5aad252a4b01976 = 1; local16_6_me5aad252a4b01976 <= local13_4_me5aad252a4b01976; local16_6_me5aad252a4b01976++) {
         double local17_7_me5aad252a4b01976 = (double)local16_6_me5aad252a4b01976 / local13_4_me5aad252a4b01976;
         double local19_8_me5aad252a4b01976 = arg1_me5aad252a4b01976.x + local7_1_me5aad252a4b01976 * local17_7_me5aad252a4b01976;
         double local21_9_me5aad252a4b01976 = arg1_me5aad252a4b01976.z + local9_2_me5aad252a4b01976 * local17_7_me5aad252a4b01976;
         int local23_10_me5aad252a4b01976 = (int)Math.floor(local19_8_me5aad252a4b01976 - local14_5_me5aad252a4b01976);
         int local24_11_me5aad252a4b01976 = (int)Math.floor(local19_8_me5aad252a4b01976 + local14_5_me5aad252a4b01976);
         int local25_12_me5aad252a4b01976 = (int)Math.floor(local21_9_me5aad252a4b01976 - local14_5_me5aad252a4b01976);
         int local26_13_me5aad252a4b01976 = (int)Math.floor(local21_9_me5aad252a4b01976 + local14_5_me5aad252a4b01976);

         for (int local27_14_me5aad252a4b01976 = local23_10_me5aad252a4b01976;
            local27_14_me5aad252a4b01976 <= local24_11_me5aad252a4b01976;
            local27_14_me5aad252a4b01976++
         ) {
            for (int local28_15_me5aad252a4b01976 = local25_12_me5aad252a4b01976;
               local28_15_me5aad252a4b01976 <= local26_13_me5aad252a4b01976;
               local28_15_me5aad252a4b01976++
            ) {
               if (!this.cellOk(arg0_me5aad252a4b01976, local27_14_me5aad252a4b01976, arg3_me5aad252a4b01976, local28_15_me5aad252a4b01976)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   public boolean gateSprint(boolean arg0_mee5e1e84fcc5c3bd, float arg1_mee5e1e84fcc5c3bd) {
      if (!arg0_mee5e1e84fcc5c3bd) {
         return false;
      }

      float local3_2_mee5e1e84fcc5c3bd = Math.abs(arg1_mee5e1e84fcc5c3bd);
      if (!Baritone.settings().humanSprintGate.value) {
         return local3_2_mee5e1e84fcc5c3bd <= 25.0F;
      }

      HumanPersona local4_6_mee5e1e84fcc5c3bd = this.persona();
      int local5_7_mee5e1e84fcc5c3bd = this.tick();
      boolean local6_10_mee5e1e84fcc5c3bd = local3_2_mee5e1e84fcc5c3bd < 5.0F;
      switch (this.gate) {
         case OK:
            if (local3_2_mee5e1e84fcc5c3bd > this.gateOff) {
               if (local3_2_mee5e1e84fcc5c3bd < 100.0F) {
                  this.dropBudget = this.dropBudget + Math.max(1.0, Math.ceil((local3_2_mee5e1e84fcc5c3bd - 25.0F) / 20.0F));
                  this.gate = WalkHumanizer.Gate.THROUGH;
                  return true;
               }

               this.gate = WalkHumanizer.Gate.GATED;
               return false;
            } else {
               if (local6_10_mee5e1e84fcc5c3bd && this.dropBudget > 0.0 && this.rand.nextDouble() < 0.0025) {
                  int local7_14_mee5e1e84fcc5c3bd = 3 + this.rand.nextInt(6);
                  this.dropBudget -= local7_14_mee5e1e84fcc5c3bd;
                  this.dropUntilTick = local5_7_mee5e1e84fcc5c3bd + local7_14_mee5e1e84fcc5c3bd;
                  this.gate = WalkHumanizer.Gate.DROP;
                  return false;
               }

               return true;
            }
         case THROUGH:
            if (local3_2_mee5e1e84fcc5c3bd <= this.gateOn) {
               this.gate = WalkHumanizer.Gate.OK;
               this.redrawGate();
            }

            return true;
         case GATED:
            if (local3_2_mee5e1e84fcc5c3bd <= this.gateOn) {
               this.resumeAtTick = local5_7_mee5e1e84fcc5c3bd + this.rand.nextInt(local4_6_mee5e1e84fcc5c3bd.resumeDelayMaxTicks + 1);
               this.gate = WalkHumanizer.Gate.WAIT;
            }

            return false;
         case WAIT:
            if (local3_2_mee5e1e84fcc5c3bd > this.gateOff) {
               this.gate = WalkHumanizer.Gate.GATED;
               return false;
            } else {
               if (local5_7_mee5e1e84fcc5c3bd >= this.resumeAtTick) {
                  this.gate = WalkHumanizer.Gate.OK;
                  this.redrawGate();
                  return true;
               }

               return false;
            }
         case DROP:
            if (local5_7_mee5e1e84fcc5c3bd >= this.dropUntilTick) {
               this.gate = WalkHumanizer.Gate.OK;
               return true;
            }

            return false;
         default:
            return true;
      }
   }

   public Vec3 stepPoint(BlockPos arg0_m7c555f5f3914ba5b) {
      HumanPersona local2_1_m7c555f5f3914ba5b = this.persona();
      double local3_2_m7c555f5f3914ba5b = local2_1_m7c555f5f3914ba5b.walkOffset * (Baritone.settings().humanWalkOffset.value / 0.1);
      Vec3 local5_3_m7c555f5f3914ba5b = new Vec3(arg0_m7c555f5f3914ba5b.getX() + 0.5, arg0_m7c555f5f3914ba5b.getY(), arg0_m7c555f5f3914ba5b.getZ() + 0.5);
      if (local3_2_m7c555f5f3914ba5b <= 0.0) {
         return local5_3_m7c555f5f3914ba5b;
      }

      local3_2_m7c555f5f3914ba5b *= 0.75
         + 0.5 * HumanMotion.fieldNoise(arg0_m7c555f5f3914ba5b.getX(), arg0_m7c555f5f3914ba5b.getZ(), 24.0, local2_1_m7c555f5f3914ba5b.salt());
      long local6_5_m7c555f5f3914ba5b = local2_1_m7c555f5f3914ba5b.salt() ^ this.routeSalt;
      double local8_6_m7c555f5f3914ba5b = HumanMotion.fieldNoise(
            arg0_m7c555f5f3914ba5b.getX() + 0.5, arg0_m7c555f5f3914ba5b.getZ() + 0.5, 7.0, this.routeSalt * 31L + 1L
         )
         * 1.55;
      double local10_7_m7c555f5f3914ba5b = HumanMotion.fieldNoise(
            arg0_m7c555f5f3914ba5b.getX() + 0.5, arg0_m7c555f5f3914ba5b.getZ() + 0.5, 7.0, this.routeSalt * 31L + 2L
         )
         * 1.55;
      double local12_8_m7c555f5f3914ba5b = HumanMotion.bellOffset(local6_5_m7c555f5f3914ba5b, arg0_m7c555f5f3914ba5b, 1) * local3_2_m7c555f5f3914ba5b
         + local8_6_m7c555f5f3914ba5b;
      double local14_9_m7c555f5f3914ba5b = HumanMotion.bellOffset(local6_5_m7c555f5f3914ba5b, arg0_m7c555f5f3914ba5b, 2) * local3_2_m7c555f5f3914ba5b
         + local10_7_m7c555f5f3914ba5b;
      double local16_10_m7c555f5f3914ba5b = Math.sqrt(
         local12_8_m7c555f5f3914ba5b * local12_8_m7c555f5f3914ba5b + local14_9_m7c555f5f3914ba5b * local14_9_m7c555f5f3914ba5b
      );
      if (local16_10_m7c555f5f3914ba5b > 0.36) {
         local12_8_m7c555f5f3914ba5b *= 0.36 / local16_10_m7c555f5f3914ba5b;
         local14_9_m7c555f5f3914ba5b *= 0.36 / local16_10_m7c555f5f3914ba5b;
      }

      if (Baritone.settings().stepPointWall.value && (Math.abs(local12_8_m7c555f5f3914ba5b) > 0.1 || Math.abs(local14_9_m7c555f5f3914ba5b) > 0.1)) {
         Voxels local18_13_m7c555f5f3914ba5b = this.stepVoxels();
         if (local18_13_m7c555f5f3914ba5b != null) {
            double[] local19_14_m7c555f5f3914ba5b = MoveGeom.stepOffset(
               local18_13_m7c555f5f3914ba5b,
               arg0_m7c555f5f3914ba5b.getX(),
               arg0_m7c555f5f3914ba5b.getY(),
               arg0_m7c555f5f3914ba5b.getZ(),
               local12_8_m7c555f5f3914ba5b,
               local14_9_m7c555f5f3914ba5b
            );
            local12_8_m7c555f5f3914ba5b = local19_14_m7c555f5f3914ba5b[0];
            local14_9_m7c555f5f3914ba5b = local19_14_m7c555f5f3914ba5b[1];
         }
      }

      return local5_3_m7c555f5f3914ba5b.add(local12_8_m7c555f5f3914ba5b, 0.0, local14_9_m7c555f5f3914ba5b);
   }

   private double columnAt(int arg0_m27069f959ac009e6, int arg1_m27069f959ac009e6, int arg2_m27069f959ac009e6) {
      BlockPos local4_1_m27069f959ac009e6 = new BlockPos(arg0_m27069f959ac009e6, arg2_m27069f959ac009e6, arg1_m27069f959ac009e6);
      FluidState local5_2_m27069f959ac009e6 = this.ctx.world().getFluidState(local4_1_m27069f959ac009e6);
      if (!local5_2_m27069f959ac009e6.isEmpty() && this.ctx.world().getFluidState(local4_1_m27069f959ac009e6.above()).isEmpty()) {
         int local6_5_m27069f959ac009e6 = arg2_m27069f959ac009e6;

         while (
            arg2_m27069f959ac009e6 - local6_5_m27069f959ac009e6 < 32
               && !this.ctx.world().getFluidState(new BlockPos(arg0_m27069f959ac009e6, local6_5_m27069f959ac009e6 - 1, arg1_m27069f959ac009e6)).isEmpty()
         ) {
            local6_5_m27069f959ac009e6--;
         }

         return arg2_m27069f959ac009e6 + local5_2_m27069f959ac009e6.getHeight(this.ctx.world(), local4_1_m27069f959ac009e6) - local6_5_m27069f959ac009e6;
      } else {
         return Double.NaN;
      }
   }

   private void strafeMark(int arg0_mce06b08650c2a066, int arg1_mce06b08650c2a066) {
      if (arg0_mce06b08650c2a066 != this.strafeSide) {
         if (this.strafeSide != 0) {
            this.strafeLast = this.strafeSide;
            this.strafeEnded = arg1_mce06b08650c2a066;
         }

         this.strafeSide = arg0_mce06b08650c2a066;
      }
   }

   public synchronized HumanPersona persona() {
      String local1_1_m396697b88f8ad334 = null;

      try {
         if (this.ctx.player() != null) {
            local1_1_m396697b88f8ad334 = this.ctx.player().getGameProfile().getName();
         }
      } catch (Throwable var3) {
      }

      if (local1_1_m396697b88f8ad334 == null) {
         local1_1_m396697b88f8ad334 = "";
      }

      if (this.persona == null || !this.persona.name().equals(local1_1_m396697b88f8ad334)) {
         this.persona = HumanPersona.of(local1_1_m396697b88f8ad334);
         this.wanderSlow = new HumanMotion.Pink(this.persona.wanderCorr);
         this.wanderFast = new HumanMotion.Pink(this.persona.wanderFastCorr);
         this.pitchNoise = new HumanMotion.Pink(this.persona.pitchCorr);
         this.redrawGate();
      }

      return this.persona;
   }

   private boolean cellOk(BlockStateInterface arg0_m08aadf5d46b0e7fe, int arg1_m08aadf5d46b0e7fe, int arg2_m08aadf5d46b0e7fe, int arg3_m08aadf5d46b0e7fe) {
      long local5_1_m08aadf5d46b0e7fe = BetterBlockPos.longHash(arg1_m08aadf5d46b0e7fe, arg2_m08aadf5d46b0e7fe, arg3_m08aadf5d46b0e7fe);
      Boolean local7_2_m08aadf5d46b0e7fe = this.cellCache.get(local5_1_m08aadf5d46b0e7fe);
      if (local7_2_m08aadf5d46b0e7fe != null) {
         return local7_2_m08aadf5d46b0e7fe;
      }

      boolean local8_4_m08aadf5d46b0e7fe = this.cellOk0(arg0_m08aadf5d46b0e7fe, arg1_m08aadf5d46b0e7fe, arg2_m08aadf5d46b0e7fe, arg3_m08aadf5d46b0e7fe);
      this.cellCache.put(local5_1_m08aadf5d46b0e7fe, local8_4_m08aadf5d46b0e7fe);
      return local8_4_m08aadf5d46b0e7fe;
   }

   public void calm() {
      this.calmUntil = this.tick() + 1;
   }

   private boolean hopNow(boolean arg0_me3d6a5d0e7a75776, boolean arg1_me3d6a5d0e7a75776, int arg2_me3d6a5d0e7a75776, double arg3_me3d6a5d0e7a75776) {
      if (Baritone.settings().humanHop.value && this.ctx.player() != null) {
         boolean local6_5_me3d6a5d0e7a75776 = !this.ctx.player().onGround();
         if (local6_5_me3d6a5d0e7a75776) {
            this.wasAirborne = true;
            return false;
         }

         boolean local7_9_me3d6a5d0e7a75776 = arg2_me3d6a5d0e7a75776 >= 4
            && arg1_me3d6a5d0e7a75776
            && arg0_me3d6a5d0e7a75776
            && this.ctx.player().isSprinting()
            && !this.ctx.player().isInWater();
         double local8_10_me3d6a5d0e7a75776 = this.persona().hopShare;
         LocalPlayer local10_11_me3d6a5d0e7a75776 = this.ctx.player();
         double local11_12_me3d6a5d0e7a75776 = local10_11_me3d6a5d0e7a75776.level()
            .getBlockState(local10_11_me3d6a5d0e7a75776.getBlockPosBelowThatAffectsMyMovement())
            .getBlock()
            .getFriction();
         double local13_13_me3d6a5d0e7a75776 = Math.sqrt(local10_11_me3d6a5d0e7a75776.getDeltaMovement().horizontalDistanceSqr());
         boolean local15_16_me3d6a5d0e7a75776 = !MoveGeom.hopFaster(
            local10_11_me3d6a5d0e7a75776.getAttributeValue(Attributes.MOVEMENT_SPEED),
            local11_12_me3d6a5d0e7a75776,
            local13_13_me3d6a5d0e7a75776,
            arg3_me3d6a5d0e7a75776
         );
         if (local15_16_me3d6a5d0e7a75776 && this.tick() > this.calmUntil) {
            this.hopping = false;
            return false;
         }

         boolean local16_20_me3d6a5d0e7a75776 = local11_12_me3d6a5d0e7a75776 > 0.7 && !local15_16_me3d6a5d0e7a75776;
         if (this.wasAirborne) {
            this.wasAirborne = false;
            this.hopping = this.hopping
               ? this.rand.nextDouble() < (local16_20_me3d6a5d0e7a75776 ? 0.95 : 0.92)
               : this.rand.nextDouble() < (local16_20_me3d6a5d0e7a75776 ? Math.max(local8_10_me3d6a5d0e7a75776, 0.8) : local8_10_me3d6a5d0e7a75776);
         } else if (!this.hopping
            && local7_9_me3d6a5d0e7a75776
            && arg2_me3d6a5d0e7a75776 >= 5
            && this.rand.nextDouble() < (local16_20_me3d6a5d0e7a75776 ? 0.5 : 0.15 * local8_10_me3d6a5d0e7a75776)) {
            this.hopping = true;
         }

         if (!local7_9_me3d6a5d0e7a75776) {
            this.hopping = false;
         }

         return this.hopping;
      } else {
         return false;
      }
   }

   public void bridgeForget() {
      this.bridging = false;
   }

   public int advance(IPath arg0_meceb761ba080d440, int arg1_meceb761ba080d440, BetterBlockPos arg2_meceb761ba080d440) {
      if (this.smoothPath == arg0_meceb761ba080d440 && this.smoothFrom == arg1_meceb761ba080d440 && this.smoothEnd > arg1_meceb761ba080d440) {
         List<BetterBlockPos> local4_3_meceb761ba080d440 = arg0_meceb761ba080d440.positions();

         for (int local5_4_meceb761ba080d440 = Math.min(this.smoothEnd, local4_3_meceb761ba080d440.size() - 1);
            local5_4_meceb761ba080d440 > arg1_meceb761ba080d440;
            local5_4_meceb761ba080d440--
         ) {
            if (local4_3_meceb761ba080d440.get(local5_4_meceb761ba080d440).equals(arg2_meceb761ba080d440)) {
               return local5_4_meceb761ba080d440;
            }
         }

         return arg1_meceb761ba080d440;
      } else {
         return arg1_meceb761ba080d440;
      }
   }

   private static Vec3 offsetPerp(Vec3 arg0_m3a4aa3a163de7a18, Vec3 arg1_m3a4aa3a163de7a18, double arg2_m3a4aa3a163de7a18) {
      if (arg2_m3a4aa3a163de7a18 == 0.0) {
         return arg1_m3a4aa3a163de7a18;
      }

      double local4_2_m3a4aa3a163de7a18 = arg1_m3a4aa3a163de7a18.x - arg0_m3a4aa3a163de7a18.x;
      double local6_3_m3a4aa3a163de7a18 = arg1_m3a4aa3a163de7a18.z - arg0_m3a4aa3a163de7a18.z;
      double local8_4_m3a4aa3a163de7a18 = Math.sqrt(
         local4_2_m3a4aa3a163de7a18 * local4_2_m3a4aa3a163de7a18 + local6_3_m3a4aa3a163de7a18 * local6_3_m3a4aa3a163de7a18
      );
      return local8_4_m3a4aa3a163de7a18 < 1.0E-6
         ? arg1_m3a4aa3a163de7a18
         : new Vec3(
            arg1_m3a4aa3a163de7a18.x - local6_3_m3a4aa3a163de7a18 / local8_4_m3a4aa3a163de7a18 * arg2_m3a4aa3a163de7a18,
            arg1_m3a4aa3a163de7a18.y,
            arg1_m3a4aa3a163de7a18.z + local4_2_m3a4aa3a163de7a18 / local8_4_m3a4aa3a163de7a18 * arg2_m3a4aa3a163de7a18
         );
   }

   public int lookahead() {
      int local1_1_mc738986120379772 = Baritone.settings().humanLookahead.value;
      if (local1_1_mc738986120379772 < 0) {
         return 0;
      } else {
         return local1_1_mc738986120379772 > 0 ? local1_1_mc738986120379772 : this.persona().lookahead;
      }
   }

   private static boolean jumpRoom(
      BlockStateInterface arg0_m8e9296eeab08618a,
      double arg1_m8e9296eeab08618a,
      double arg2_m8e9296eeab08618a,
      double arg3_m8e9296eeab08618a,
      double arg4_m8e9296eeab08618a,
      int arg5_m8e9296eeab08618a
   ) {
      for (double local10_1_m8e9296eeab08618a = -1.0; local10_1_m8e9296eeab08618a <= 1.0; local10_1_m8e9296eeab08618a++) {
         int local12_2_m8e9296eeab08618a = (int)Math.floor(arg1_m8e9296eeab08618a + arg3_m8e9296eeab08618a * local10_1_m8e9296eeab08618a);
         int local13_3_m8e9296eeab08618a = (int)Math.floor(arg2_m8e9296eeab08618a + arg4_m8e9296eeab08618a * local10_1_m8e9296eeab08618a);
         if (!MovementHelper.canWalkThrough(
            arg0_m8e9296eeab08618a,
            local12_2_m8e9296eeab08618a,
            arg5_m8e9296eeab08618a + 2,
            local13_3_m8e9296eeab08618a,
            arg0_m8e9296eeab08618a.get0(local12_2_m8e9296eeab08618a, arg5_m8e9296eeab08618a + 2, local13_3_m8e9296eeab08618a)
         )) {
            return false;
         }
      }

      return true;
   }

   private boolean flatMoveNow() {
      try {
         PathExecutor local1_1_me82a29bd5b5052ca = this.baritone.getPathingBehavior().getCurrent();
         if (local1_1_me82a29bd5b5052ca == null) {
            return false;
         } else {
            List<IMovement> local2_4_me82a29bd5b5052ca = local1_1_me82a29bd5b5052ca.getPath().movements();
            int local3_5_me82a29bd5b5052ca = local1_1_me82a29bd5b5052ca.getPosition();
            if (local3_5_me82a29bd5b5052ca >= 0 && local3_5_me82a29bd5b5052ca < local2_4_me82a29bd5b5052ca.size()) {
               IMovement local4_9_me82a29bd5b5052ca = local2_4_me82a29bd5b5052ca.get(local3_5_me82a29bd5b5052ca);
               return (local4_9_me82a29bd5b5052ca instanceof MovementTraverse || local4_9_me82a29bd5b5052ca instanceof MovementDiagonal)
                  && local4_9_me82a29bd5b5052ca.getSrc().getY() == local4_9_me82a29bd5b5052ca.getDest().getY();
            } else {
               return false;
            }
         }
      } catch (Throwable local1_14_me82a29bd5b5052ca) {
         return false;
      }
   }

   public boolean smoothing() {
      return this.smoothingNow;
   }

   private boolean stepUpAhead(BlockStateInterface arg0_mf010ffb4c58eda73, Vec3 arg1_mf010ffb4c58eda73) {
      Vec3 local3_1_mf010ffb4c58eda73 = this.ctx.player().position();
      double local4_2_mf010ffb4c58eda73 = arg1_mf010ffb4c58eda73.x - local3_1_mf010ffb4c58eda73.x;
      double local6_3_mf010ffb4c58eda73 = arg1_mf010ffb4c58eda73.z - local3_1_mf010ffb4c58eda73.z;
      double local8_4_mf010ffb4c58eda73 = Math.sqrt(
         local4_2_mf010ffb4c58eda73 * local4_2_mf010ffb4c58eda73 + local6_3_mf010ffb4c58eda73 * local6_3_mf010ffb4c58eda73
      );
      if (local8_4_mf010ffb4c58eda73 < 0.3) {
         return false;
      }

      int local10_6_mf010ffb4c58eda73 = (int)Math.floor(local3_1_mf010ffb4c58eda73.x + local4_2_mf010ffb4c58eda73 / local8_4_mf010ffb4c58eda73 * 1.1);
      int local11_7_mf010ffb4c58eda73 = (int)Math.floor(local3_1_mf010ffb4c58eda73.z + local6_3_mf010ffb4c58eda73 / local8_4_mf010ffb4c58eda73 * 1.1);
      int local12_8_mf010ffb4c58eda73 = this.ctx.playerFeet().y;
      return !this.cellOk(arg0_mf010ffb4c58eda73, local10_6_mf010ffb4c58eda73, local12_8_mf010ffb4c58eda73, local11_7_mf010ffb4c58eda73)
         && this.cellOk(arg0_mf010ffb4c58eda73, local10_6_mf010ffb4c58eda73, local12_8_mf010ffb4c58eda73 + 1, local11_7_mf010ffb4c58eda73);
   }

   @Override
   public String toString() {
      return "WalkHumanizer["
         + this.persona()
         + ", gate="
         + this.gate
         + String.format(Locale.ROOT, " off=%.1f on=%.1f budget=%.0f]", this.gateOff, this.gateOn, this.dropBudget);
   }

   private void swimBridge(Vec3 arg0_md8bea68645c8fb42) {
      LocalPlayer local2_1_md8bea68645c8fb42 = this.ctx.player();
      float local3_2_md8bea68645c8fb42 = local2_1_md8bea68645c8fb42.getYRot();
      if (arg0_md8bea68645c8fb42 != null) {
         double local4_3_md8bea68645c8fb42 = arg0_md8bea68645c8fb42.x - local2_1_md8bea68645c8fb42.getX();
         double local6_4_md8bea68645c8fb42 = arg0_md8bea68645c8fb42.z - local2_1_md8bea68645c8fb42.getZ();
         float local8_5_md8bea68645c8fb42 = (float)Math.toDegrees(Math.atan2(-local4_3_md8bea68645c8fb42, local6_4_md8bea68645c8fb42));
         if (local4_3_md8bea68645c8fb42 * local4_3_md8bea68645c8fb42 + local6_4_md8bea68645c8fb42 * local6_4_md8bea68645c8fb42 > 0.25
            && Math.abs(Mth.wrapDegrees(local8_5_md8bea68645c8fb42 - local3_2_md8bea68645c8fb42)) < 90.0F) {
            local3_2_md8bea68645c8fb42 = local8_5_md8bea68645c8fb42;
         }
      }

      double local4_7_md8bea68645c8fb42 = this.waterDepth();
      double local6_8_md8bea68645c8fb42 = Math.min(local4_7_md8bea68645c8fb42, MoveGeom.swimTarget(false, this.swimColumn()));
      this.baritone
         .getLookBehavior()
         .updateTarget(
            new Rotation(
               local3_2_md8bea68645c8fb42,
               MoveGeom.swimPitch(local4_7_md8bea68645c8fb42, local2_1_md8bea68645c8fb42.getDeltaMovement().y, local6_8_md8bea68645c8fb42)
            ),
            false
         );
      InputOverrideHandler local8_9_md8bea68645c8fb42 = this.baritone.getInputOverrideHandler();
      local8_9_md8bea68645c8fb42.setInputForceState(Input.MOVE_FORWARD, true);
      local8_9_md8bea68645c8fb42.setInputForceState(Input.SPRINT, true);
      local8_9_md8bea68645c8fb42.setInputForceState(Input.JUMP, false);
      boolean local9_12_md8bea68645c8fb42 = arg0_md8bea68645c8fb42 != null
         && arg0_md8bea68645c8fb42.y > local2_1_md8bea68645c8fb42.getY() + local4_7_md8bea68645c8fb42 - 0.5;
      local8_9_md8bea68645c8fb42.setInputForceState(Input.SNEAK, this.diveNeeded() && !local9_12_md8bea68645c8fb42);
      if (!this.bridging) {
         sg.MovementTraceRecorder.markForPlayer(local2_1_md8bea68645c8fb42, "bridge-swim");
      }

      this.bridging = true;
   }

   public float pitchTarget(float arg0_m7451e0375b1368f7) {
      double local2_1_m7451e0375b1368f7 = Baritone.settings().humanWalkLookWander.value;
      if (local2_1_m7451e0375b1368f7 <= 0.0) {
         return arg0_m7451e0375b1368f7;
      }

      int local4_3_m7451e0375b1368f7 = this.tick();
      if (local4_3_m7451e0375b1368f7 != this.pitchTick) {
         boolean local5_6_m7451e0375b1368f7 = local4_3_m7451e0375b1368f7 - this.pitchTick > 3;
         this.pitchTick = local4_3_m7451e0375b1368f7;
         HumanPersona local6_7_m7451e0375b1368f7 = this.persona();
         float local7_10_m7451e0375b1368f7 = this.ctx.player() != null ? this.ctx.player().getYRot() : this.lastYawSeen;
         float local8_13_m7451e0375b1368f7 = this.pitchInit && !local5_6_m7451e0375b1368f7
            ? Mth.wrapDegrees(local7_10_m7451e0375b1368f7 - this.lastYawSeen)
            : 0.0F;
         this.lastYawSeen = local7_10_m7451e0375b1368f7;
         if (!this.pitchInit || local5_6_m7451e0375b1368f7) {
            this.pitchInit = true;
            this.pitchTargetDeg = Math.max(-35.0F, Math.min(50.0F, arg0_m7451e0375b1368f7));
            this.pitchVel = 0.0;
         }

         boolean local9_18_m7451e0375b1368f7 = Math.abs(local8_13_m7451e0375b1368f7) > 5.0F;
         if (local9_18_m7451e0375b1368f7 && !this.turning) {
            this.coupleSign = this.rand.nextBoolean() ? 1 : -1;
         }

         this.turning = local9_18_m7451e0375b1368f7;
         double local10_22_m7451e0375b1368f7 = local6_7_m7451e0375b1368f7.pitchVelCorr;
         this.pitchVel = local10_22_m7451e0375b1368f7 * this.pitchVel
            + local6_7_m7451e0375b1368f7.pitchVelSigma
               * local2_1_m7451e0375b1368f7
               * Math.sqrt(1.0 - local10_22_m7451e0375b1368f7 * local10_22_m7451e0375b1368f7)
               * this.rand.nextGaussian()
            + local6_7_m7451e0375b1368f7.pitchYawCouple * Mth.clamp(local8_13_m7451e0375b1368f7, -8.0F, 8.0F) * this.coupleSign
            - local6_7_m7451e0375b1368f7.pitchSpring * (this.pitchTargetDeg - local6_7_m7451e0375b1368f7.pitchBaseDeg);
         this.pitchTargetDeg = (float)Math.max(-35.0, Math.min(50.0, this.pitchTargetDeg + this.pitchVel));
      }

      return this.pitchTargetDeg;
   }

   public double waterColumn() {
      LocalPlayer local1_1_mf297972bd4521605 = this.ctx.player();
      double local2_2_mf297972bd4521605 = this.waterDepth();
      if (local1_1_mf297972bd4521605 != null && !(local2_2_mf297972bd4521605 <= 0.0)) {
         BlockPos local4_5_mf297972bd4521605 = BlockPos.containing(
            local1_1_mf297972bd4521605.getX(), local1_1_mf297972bd4521605.getY() + 0.001, local1_1_mf297972bd4521605.getZ()
         );
         int local5_6_mf297972bd4521605 = 0;

         while (local5_6_mf297972bd4521605++ < 32 && !this.ctx.world().getFluidState(local4_5_mf297972bd4521605.below()).isEmpty()) {
            local4_5_mf297972bd4521605 = local4_5_mf297972bd4521605.below();
         }

         return local1_1_mf297972bd4521605.getY() + local2_2_mf297972bd4521605 - local4_5_mf297972bd4521605.getY();
      } else {
         return 0.0;
      }
   }

   public float steerDeg() {
      return this.persona().steerDeg;
   }

   private static double[] along(List<double[]> arg0_m5aece1e03bf278ae, double arg1_m5aece1e03bf278ae) {
      double local3_1_m5aece1e03bf278ae = arg1_m5aece1e03bf278ae;

      for (int local5_2_m5aece1e03bf278ae = 1; local5_2_m5aece1e03bf278ae < arg0_m5aece1e03bf278ae.size(); local5_2_m5aece1e03bf278ae++) {
         double[] local6_3_m5aece1e03bf278ae = arg0_m5aece1e03bf278ae.get(local5_2_m5aece1e03bf278ae - 1);
         double[] local7_4_m5aece1e03bf278ae = arg0_m5aece1e03bf278ae.get(local5_2_m5aece1e03bf278ae);
         double local8_5_m5aece1e03bf278ae = Math.hypot(
            local7_4_m5aece1e03bf278ae[0] - local6_3_m5aece1e03bf278ae[0], local7_4_m5aece1e03bf278ae[2] - local6_3_m5aece1e03bf278ae[2]
         );
         if (local8_5_m5aece1e03bf278ae > 1.0E-9 && local3_1_m5aece1e03bf278ae <= local8_5_m5aece1e03bf278ae) {
            double local10_6_m5aece1e03bf278ae = local3_1_m5aece1e03bf278ae / local8_5_m5aece1e03bf278ae;
            return new double[]{
               local6_3_m5aece1e03bf278ae[0] + (local7_4_m5aece1e03bf278ae[0] - local6_3_m5aece1e03bf278ae[0]) * local10_6_m5aece1e03bf278ae,
               local6_3_m5aece1e03bf278ae[1] + (local7_4_m5aece1e03bf278ae[1] - local6_3_m5aece1e03bf278ae[1]) * local10_6_m5aece1e03bf278ae,
               local6_3_m5aece1e03bf278ae[2] + (local7_4_m5aece1e03bf278ae[2] - local6_3_m5aece1e03bf278ae[2]) * local10_6_m5aece1e03bf278ae
            };
         }

         local3_1_m5aece1e03bf278ae -= local8_5_m5aece1e03bf278ae;
      }

      return arg0_m5aece1e03bf278ae.get(arg0_m5aece1e03bf278ae.size() - 1);
   }

   private void redrawGate() {
      HumanPersona local1_1_mecf295f3f70d3e83 = this.persona;
      float local2_4_mecf295f3f70d3e83 = local1_1_mecf295f3f70d3e83 != null ? local1_1_mecf295f3f70d3e83.gateMeanDeg : 25.0F;
      float local3_7_mecf295f3f70d3e83 = local1_1_mecf295f3f70d3e83 != null ? local1_1_mecf295f3f70d3e83.gateSpreadDeg : 8.0F;
      float local4_10_mecf295f3f70d3e83 = local1_1_mecf295f3f70d3e83 != null ? local1_1_mecf295f3f70d3e83.gateHysteresisDeg : 8.0F;
      this.gateOff = local2_4_mecf295f3f70d3e83 + (this.rand.nextFloat() * 2.0F - 1.0F) * local3_7_mecf295f3f70d3e83;
      this.gateOn = Math.max(5.0F, this.gateOff - local4_10_mecf295f3f70d3e83);
   }

   private static boolean flatBetween(List<BetterBlockPos> arg0_m09a059e26560c16e, int arg1_m09a059e26560c16e, int arg2_m09a059e26560c16e) {
      int local3_1_m09a059e26560c16e = arg0_m09a059e26560c16e.get(arg1_m09a059e26560c16e).y;

      for (int local4_2_m09a059e26560c16e = arg1_m09a059e26560c16e + 1; local4_2_m09a059e26560c16e <= arg2_m09a059e26560c16e; local4_2_m09a059e26560c16e++) {
         if (arg0_m09a059e26560c16e.get(local4_2_m09a059e26560c16e).y != local3_1_m09a059e26560c16e) {
            return false;
         }
      }

      return true;
   }

   private int tick() {
      return this.clock.now(this.ctx.player());
   }

   private boolean aheadClear(BlockStateInterface arg0_m5a43229da1e2b9a0, Vec3 arg1_m5a43229da1e2b9a0, float arg2_m5a43229da1e2b9a0) {
      double local4_1_m5a43229da1e2b9a0 = -Math.sin(Math.toRadians(arg2_m5a43229da1e2b9a0));
      double local6_2_m5a43229da1e2b9a0 = Math.cos(Math.toRadians(arg2_m5a43229da1e2b9a0));
      int local8_3_m5a43229da1e2b9a0 = this.ctx.playerFeet().y;

      for (double local12_5_m5a43229da1e2b9a0 : new double[]{0.9, 1.8}) {
         int local14_6_m5a43229da1e2b9a0 = this.levelAt(
            arg0_m5a43229da1e2b9a0,
            (int)Math.floor(arg1_m5a43229da1e2b9a0.x + local4_1_m5a43229da1e2b9a0 * local12_5_m5a43229da1e2b9a0),
            local8_3_m5a43229da1e2b9a0,
            (int)Math.floor(arg1_m5a43229da1e2b9a0.z + local6_2_m5a43229da1e2b9a0 * local12_5_m5a43229da1e2b9a0)
         );
         if (local14_6_m5a43229da1e2b9a0 == Integer.MIN_VALUE) {
            return false;
         }

         local8_3_m5a43229da1e2b9a0 = local14_6_m5a43229da1e2b9a0;
      }

      return true;
   }

   public void bridgeRelease() {
      if (this.bridging) {
         this.bridging = false;
         InputOverrideHandler local1_2_m8c3c4e1a806a1a1f = this.baritone.getInputOverrideHandler();
         local1_2_m8c3c4e1a806a1a1f.setInputForceState(Input.MOVE_FORWARD, false);
         local1_2_m8c3c4e1a806a1a1f.setInputForceState(Input.SPRINT, false);
      }
   }

   public boolean hopFree(boolean arg0_m64a5805f44dd6477, double arg1_m64a5805f44dd6477) {
      return this.hopNow(true, arg0_m64a5805f44dd6477, 5, arg1_m64a5805f44dd6477);
   }

   public void newRoute() {
      this.routeSalt = this.rand.nextLong();
   }

   public void steer(WalkHumanizer.Run arg0_m5fd43d3e3cf106fc) {
      if (!this.baritone.isCreativeFlyAllowed()) {
         this.ctx.player().getAbilities().flying = false;
      }

      MovementState local2_2_m5fd43d3e3cf106fc = new MovementState().setStatus(MovementStatus.RUNNING);
      MovementHelper.moveTowardsPoint(this.ctx, local2_2_m5fd43d3e3cf106fc, arg0_m5fd43d3e3cf106fc.aim);
      local2_2_m5fd43d3e3cf106fc.setInput(Input.SPRINT, true);
      local2_2_m5fd43d3e3cf106fc.setInput(Input.SNEAK, false);
      if (this.hopNow(
         true,
         arg0_m5fd43d3e3cf106fc.hopClear,
         arg0_m5fd43d3e3cf106fc.length,
         Math.max(arg0_m5fd43d3e3cf106fc.length, this.ctx.player().position().distanceTo(arg0_m5fd43d3e3cf106fc.aim))
      )) {
         local2_2_m5fd43d3e3cf106fc.setInput(Input.JUMP, true);
      }

      if (Baritone.settings().humanRopeSteps.value
         && this.lastBsi != null
         && this.ctx.player().onGround()
         && this.stepUpAhead(this.lastBsi, arg0_m5fd43d3e3cf106fc.aim)) {
         local2_2_m5fd43d3e3cf106fc.setInput(Input.JUMP, true);
      }

      if (local2_2_m5fd43d3e3cf106fc.getTarget().getRotation().isPresent()) {
         HumanGaze.Mode local3_7_m5fd43d3e3cf106fc = local2_2_m5fd43d3e3cf106fc.gazeLocked() ? HumanGaze.Mode.PRECISE : HumanGaze.Mode.FREE;
         Vec3 local4_8_m5fd43d3e3cf106fc = this.routeGazePoint();
         this.baritone
            .getLookBehavior()
            .gazeHint(
               local3_7_m5fd43d3e3cf106fc,
               local3_7_m5fd43d3e3cf106fc == HumanGaze.Mode.PRECISE
                  ? null
                  : (local4_8_m5fd43d3e3cf106fc != null ? local4_8_m5fd43d3e3cf106fc : arg0_m5fd43d3e3cf106fc.aim)
            );
      }

      local2_2_m5fd43d3e3cf106fc.getTarget()
         .getRotation()
         .ifPresent(
            arg1_m0dcc745c29efe874 -> this.baritone
               .getLookBehavior()
               .updateTarget(arg1_m0dcc745c29efe874, local2_2_m5fd43d3e3cf106fc.getTarget().hasToForceRotations())
         );
      InputOverrideHandler local3_13_m5fd43d3e3cf106fc = this.baritone.getInputOverrideHandler();
      local3_13_m5fd43d3e3cf106fc.clearAllKeys();
      local2_2_m5fd43d3e3cf106fc.getInputStates().forEach(local3_13_m5fd43d3e3cf106fc::setInputForceState);
   }

   private static boolean hugs(
      List<BetterBlockPos> arg0_m85c041f8999d9375,
      int arg1_m85c041f8999d9375,
      int arg2_m85c041f8999d9375,
      Vec3 arg3_m85c041f8999d9375,
      Vec3 arg4_m85c041f8999d9375
   ) {
      double local5_1_m85c041f8999d9375 = arg4_m85c041f8999d9375.x - arg3_m85c041f8999d9375.x;
      double local7_2_m85c041f8999d9375 = arg4_m85c041f8999d9375.z - arg3_m85c041f8999d9375.z;
      double local9_3_m85c041f8999d9375 = local5_1_m85c041f8999d9375 * local5_1_m85c041f8999d9375 + local7_2_m85c041f8999d9375 * local7_2_m85c041f8999d9375;
      if (local9_3_m85c041f8999d9375 < 1.0E-9) {
         return true;
      }

      for (int local11_5_m85c041f8999d9375 = arg1_m85c041f8999d9375; local11_5_m85c041f8999d9375 < arg2_m85c041f8999d9375; local11_5_m85c041f8999d9375++) {
         BetterBlockPos local12_6_m85c041f8999d9375 = arg0_m85c041f8999d9375.get(local11_5_m85c041f8999d9375);
         double local13_7_m85c041f8999d9375 = local12_6_m85c041f8999d9375.x + 0.5 - arg3_m85c041f8999d9375.x;
         double local15_8_m85c041f8999d9375 = local12_6_m85c041f8999d9375.z + 0.5 - arg3_m85c041f8999d9375.z;
         double local17_9_m85c041f8999d9375 = Math.max(
            0.0,
            Math.min(
               1.0,
               (local13_7_m85c041f8999d9375 * local5_1_m85c041f8999d9375 + local15_8_m85c041f8999d9375 * local7_2_m85c041f8999d9375)
                  / local9_3_m85c041f8999d9375
            )
         );
         double local19_10_m85c041f8999d9375 = local13_7_m85c041f8999d9375 - local5_1_m85c041f8999d9375 * local17_9_m85c041f8999d9375;
         double local21_11_m85c041f8999d9375 = local15_8_m85c041f8999d9375 - local7_2_m85c041f8999d9375 * local17_9_m85c041f8999d9375;
         if (local19_10_m85c041f8999d9375 * local19_10_m85c041f8999d9375 + local21_11_m85c041f8999d9375 * local21_11_m85c041f8999d9375 > 1.2100000000000002) {
            return false;
         }
      }

      return true;
   }

   public Goal shapeGoal(BlockPos arg0_m22cf42cbcda1f26a, Goal arg1_m22cf42cbcda1f26a) {
      if (Baritone.settings().humanCarrot.value && arg1_m22cf42cbcda1f26a != null && this.ctx.player() != null && this.tick() >= this.carrotOffUntil) {
         Vec3 local3_3_m22cf42cbcda1f26a = goalCenter(arg1_m22cf42cbcda1f26a, arg0_m22cf42cbcda1f26a.getY());
         if (local3_3_m22cf42cbcda1f26a == null) {
            return arg1_m22cf42cbcda1f26a;
         }

         double local4_5_m22cf42cbcda1f26a = arg0_m22cf42cbcda1f26a.getX() + 0.5;
         double local6_6_m22cf42cbcda1f26a = arg0_m22cf42cbcda1f26a.getZ() + 0.5;
         double local8_7_m22cf42cbcda1f26a = local3_3_m22cf42cbcda1f26a.x - local4_5_m22cf42cbcda1f26a;
         double local10_8_m22cf42cbcda1f26a = local3_3_m22cf42cbcda1f26a.z - local6_6_m22cf42cbcda1f26a;
         double local12_9_m22cf42cbcda1f26a = Math.sqrt(
            local8_7_m22cf42cbcda1f26a * local8_7_m22cf42cbcda1f26a + local10_8_m22cf42cbcda1f26a * local10_8_m22cf42cbcda1f26a
         );
         if (local12_9_m22cf42cbcda1f26a <= 12.0) {
            return arg1_m22cf42cbcda1f26a;
         }

         BlockStateInterface local14_11_m22cf42cbcda1f26a = new BlockStateInterface(this.ctx);
         int local15_12_m22cf42cbcda1f26a = this.tick();
         if (local15_12_m22cf42cbcda1f26a != this.cellCacheTick) {
            this.cellCacheTick = local15_12_m22cf42cbcda1f26a;
            this.cellCache.clear();
         }

         double local16_14_m22cf42cbcda1f26a = local8_7_m22cf42cbcda1f26a / local12_9_m22cf42cbcda1f26a;
         double local18_15_m22cf42cbcda1f26a = local10_8_m22cf42cbcda1f26a / local12_9_m22cf42cbcda1f26a;
         double local20_16_m22cf42cbcda1f26a = -local18_15_m22cf42cbcda1f26a * 0.4;
         double local22_17_m22cf42cbcda1f26a = local16_14_m22cf42cbcda1f26a * 0.4;
         int local24_18_m22cf42cbcda1f26a = arg0_m22cf42cbcda1f26a.getY();
         int local25_19_m22cf42cbcda1f26a = arg0_m22cf42cbcda1f26a.getX();
         int local26_20_m22cf42cbcda1f26a = arg0_m22cf42cbcda1f26a.getZ();
         double local27_21_m22cf42cbcda1f26a = 0.0;

         for (double local29_22_m22cf42cbcda1f26a = 0.25; local29_22_m22cf42cbcda1f26a <= 8.000001; local29_22_m22cf42cbcda1f26a += 0.25) {
            double local31_23_m22cf42cbcda1f26a = local4_5_m22cf42cbcda1f26a + local16_14_m22cf42cbcda1f26a * local29_22_m22cf42cbcda1f26a;
            double local33_24_m22cf42cbcda1f26a = local6_6_m22cf42cbcda1f26a + local18_15_m22cf42cbcda1f26a * local29_22_m22cf42cbcda1f26a;
            int local35_25_m22cf42cbcda1f26a = this.levelAt(
               local14_11_m22cf42cbcda1f26a,
               (int)Math.floor(local31_23_m22cf42cbcda1f26a),
               local24_18_m22cf42cbcda1f26a,
               (int)Math.floor(local33_24_m22cf42cbcda1f26a)
            );
            if (local35_25_m22cf42cbcda1f26a == Integer.MIN_VALUE
               || this.levelAt(
                     local14_11_m22cf42cbcda1f26a,
                     (int)Math.floor(local31_23_m22cf42cbcda1f26a + local20_16_m22cf42cbcda1f26a),
                     local35_25_m22cf42cbcda1f26a,
                     (int)Math.floor(local33_24_m22cf42cbcda1f26a + local22_17_m22cf42cbcda1f26a)
                  )
                  == Integer.MIN_VALUE
               || this.levelAt(
                     local14_11_m22cf42cbcda1f26a,
                     (int)Math.floor(local31_23_m22cf42cbcda1f26a - local20_16_m22cf42cbcda1f26a),
                     local35_25_m22cf42cbcda1f26a,
                     (int)Math.floor(local33_24_m22cf42cbcda1f26a - local22_17_m22cf42cbcda1f26a)
                  )
                  == Integer.MIN_VALUE) {
               break;
            }

            local24_18_m22cf42cbcda1f26a = local35_25_m22cf42cbcda1f26a;
            local25_19_m22cf42cbcda1f26a = (int)Math.floor(local31_23_m22cf42cbcda1f26a);
            local26_20_m22cf42cbcda1f26a = (int)Math.floor(local33_24_m22cf42cbcda1f26a);
            local27_21_m22cf42cbcda1f26a = local29_22_m22cf42cbcda1f26a;
         }

         if (local27_21_m22cf42cbcda1f26a < 6.0) {
            return arg1_m22cf42cbcda1f26a;
         }

         this.lastCarrot = new GoalBlock(local25_19_m22cf42cbcda1f26a, local24_18_m22cf42cbcda1f26a, local26_20_m22cf42cbcda1f26a);
         sg.MovementTraceRecorder.markForPlayer(
            this.ctx.player(), "carrot-b " + local25_19_m22cf42cbcda1f26a + " " + local24_18_m22cf42cbcda1f26a + " " + local26_20_m22cf42cbcda1f26a
         );
         return this.lastCarrot;
      } else {
         return arg1_m22cf42cbcda1f26a;
      }
   }

   public boolean swimGazeFree() {
      Vec3 local1_1_mc05f477dcf8c203f = this.routeGazePoint();
      List<BetterBlockPos> local2_2_mc05f477dcf8c203f = this.routeStraightPath;
      if (local1_1_mc05f477dcf8c203f != null
         && local2_2_mc05f477dcf8c203f != null
         && !this.routeDryAhead
         && this.ctx.player() != null
         && this.ctx.player().isSwimming()) {
         Vec3 local3_5_mc05f477dcf8c203f = this.ctx.player().position();
         int local4_6_mc05f477dcf8c203f = this.routeStraightFrom;
         return MoveGeom.straightAhead(
            local3_5_mc05f477dcf8c203f.x,
            local3_5_mc05f477dcf8c203f.z,
            local1_1_mc05f477dcf8c203f.x,
            local1_1_mc05f477dcf8c203f.z,
            arg2_m8a278de0bb15919d -> local4_6_mc05f477dcf8c203f + arg2_m8a278de0bb15919d < local2_2_mc05f477dcf8c203f.size()
               ? new double[]{
                  local2_2_mc05f477dcf8c203f.get(local4_6_mc05f477dcf8c203f + arg2_m8a278de0bb15919d).x + 0.5,
                  local2_2_mc05f477dcf8c203f.get(local4_6_mc05f477dcf8c203f + arg2_m8a278de0bb15919d).z + 0.5
               }
               : null,
            1.0
         );
      } else {
         return false;
      }
   }

   public void routeGaze(IPath arg0_m1f4f4a1dc1c37071, int arg1_m1f4f4a1dc1c37071) {
      this.routeGazeTick = this.tick();
      this.routeGaze = null;
      this.routeStraightPath = null;
      this.routeDryAhead = false;
      this.routeToGoal = false;
      if (arg0_m1f4f4a1dc1c37071 != null && this.ctx.player() != null) {
         List<BetterBlockPos> local3_3_m1f4f4a1dc1c37071 = arg0_m1f4f4a1dc1c37071.positions();
         int local4_4_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.size();
         if (local4_4_m1f4f4a1dc1c37071 != 0) {
            this.routeNodesLeft = Math.max(0, local4_4_m1f4f4a1dc1c37071 - 1 - Math.max(0, arg1_m1f4f4a1dc1c37071));
            this.routeToGoal = arg0_m1f4f4a1dc1c37071.getGoal() != null
               && arg0_m1f4f4a1dc1c37071.getGoal().isInGoal(local3_3_m1f4f4a1dc1c37071.get(local4_4_m1f4f4a1dc1c37071 - 1));
            Vec3 local5_8_m1f4f4a1dc1c37071 = this.ctx.player().position();
            this.routeShallow = Double.POSITIVE_INFINITY;
            int local6_11_m1f4f4a1dc1c37071 = this.ctx.player().isInWater() ? this.surfaceBlockY() : Integer.MIN_VALUE;
            if (local6_11_m1f4f4a1dc1c37071 != Integer.MIN_VALUE) {
               double local7_12_m1f4f4a1dc1c37071 = local5_8_m1f4f4a1dc1c37071.x;
               double local9_13_m1f4f4a1dc1c37071 = local5_8_m1f4f4a1dc1c37071.z;
               double local11_14_m1f4f4a1dc1c37071 = 4.0;

               for (int local13_15_m1f4f4a1dc1c37071 = Math.max(0, arg1_m1f4f4a1dc1c37071 + 1);
                  local13_15_m1f4f4a1dc1c37071 < local4_4_m1f4f4a1dc1c37071 && local11_14_m1f4f4a1dc1c37071 > 0.0;
                  local13_15_m1f4f4a1dc1c37071++
               ) {
                  BetterBlockPos local14_16_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local13_15_m1f4f4a1dc1c37071);
                  double local15_17_m1f4f4a1dc1c37071 = local14_16_m1f4f4a1dc1c37071.x + 0.5;
                  double local17_18_m1f4f4a1dc1c37071 = local14_16_m1f4f4a1dc1c37071.z + 0.5;
                  double local19_19_m1f4f4a1dc1c37071 = Math.hypot(
                     local15_17_m1f4f4a1dc1c37071 - local7_12_m1f4f4a1dc1c37071, local17_18_m1f4f4a1dc1c37071 - local9_13_m1f4f4a1dc1c37071
                  );
                  int local21_20_m1f4f4a1dc1c37071 = Math.max(1, (int)Math.ceil(Math.min(local19_19_m1f4f4a1dc1c37071, local11_14_m1f4f4a1dc1c37071) / 0.5));

                  for (int local22_21_m1f4f4a1dc1c37071 = 1; local22_21_m1f4f4a1dc1c37071 <= local21_20_m1f4f4a1dc1c37071; local22_21_m1f4f4a1dc1c37071++) {
                     double local23_22_m1f4f4a1dc1c37071 = Math.min(1.0, local22_21_m1f4f4a1dc1c37071 * 0.5 / Math.max(local19_19_m1f4f4a1dc1c37071, 1.0E-6));
                     this.routeShallow = this.shallowAround(
                        local7_12_m1f4f4a1dc1c37071 + (local15_17_m1f4f4a1dc1c37071 - local7_12_m1f4f4a1dc1c37071) * local23_22_m1f4f4a1dc1c37071,
                        local9_13_m1f4f4a1dc1c37071 + (local17_18_m1f4f4a1dc1c37071 - local9_13_m1f4f4a1dc1c37071) * local23_22_m1f4f4a1dc1c37071,
                        0.35,
                        local6_11_m1f4f4a1dc1c37071,
                        this.routeShallow
                     );
                  }

                  local11_14_m1f4f4a1dc1c37071 -= local19_19_m1f4f4a1dc1c37071;
                  local7_12_m1f4f4a1dc1c37071 = local15_17_m1f4f4a1dc1c37071;
                  local9_13_m1f4f4a1dc1c37071 = local17_18_m1f4f4a1dc1c37071;
               }
            }

            if (this.ctx.player().isInWater()) {
               for (int local7_27_m1f4f4a1dc1c37071 = Math.max(0, arg1_m1f4f4a1dc1c37071 + 1);
                  local7_27_m1f4f4a1dc1c37071 < Math.min(local4_4_m1f4f4a1dc1c37071, arg1_m1f4f4a1dc1c37071 + 5);
                  local7_27_m1f4f4a1dc1c37071++
               ) {
                  BetterBlockPos local8_28_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local7_27_m1f4f4a1dc1c37071);
                  if (Math.hypot(
                        local8_28_m1f4f4a1dc1c37071.x + 0.5 - local5_8_m1f4f4a1dc1c37071.x, local8_28_m1f4f4a1dc1c37071.z + 0.5 - local5_8_m1f4f4a1dc1c37071.z
                     )
                     > 3.0) {
                     break;
                  }

                  if (this.ctx.world().getFluidState(local8_28_m1f4f4a1dc1c37071).isEmpty()) {
                     this.routeDryAhead = true;
                     break;
                  }
               }
            }

            if (local4_4_m1f4f4a1dc1c37071 == 1) {
               this.routeGaze = new Vec3(
                  local3_3_m1f4f4a1dc1c37071.get(0).x + 0.5, local3_3_m1f4f4a1dc1c37071.get(0).y + 1.5, local3_3_m1f4f4a1dc1c37071.get(0).z + 0.5
               );
            } else {
               this.routeStraightPath = local3_3_m1f4f4a1dc1c37071;
               this.routeStraightFrom = Math.max(0, arg1_m1f4f4a1dc1c37071 + 1);
               int local7_33_m1f4f4a1dc1c37071 = -1;
               double local8_34_m1f4f4a1dc1c37071 = Double.MAX_VALUE;
               double local10_35_m1f4f4a1dc1c37071 = 0.0;

               for (int local12_36_m1f4f4a1dc1c37071 = Math.max(0, arg1_m1f4f4a1dc1c37071 - 1);
                  local12_36_m1f4f4a1dc1c37071 < Math.min(local4_4_m1f4f4a1dc1c37071 - 1, arg1_m1f4f4a1dc1c37071 + 9);
                  local12_36_m1f4f4a1dc1c37071++
               ) {
                  BetterBlockPos local13_37_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local12_36_m1f4f4a1dc1c37071);
                  BetterBlockPos local14_38_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local12_36_m1f4f4a1dc1c37071 + 1);
                  double local15_39_m1f4f4a1dc1c37071 = local13_37_m1f4f4a1dc1c37071.x + 0.5;
                  double local17_40_m1f4f4a1dc1c37071 = local13_37_m1f4f4a1dc1c37071.z + 0.5;
                  double local19_41_m1f4f4a1dc1c37071 = local14_38_m1f4f4a1dc1c37071.x - local13_37_m1f4f4a1dc1c37071.x;
                  double local21_42_m1f4f4a1dc1c37071 = local14_38_m1f4f4a1dc1c37071.z - local13_37_m1f4f4a1dc1c37071.z;
                  double local23_43_m1f4f4a1dc1c37071 = local19_41_m1f4f4a1dc1c37071 * local19_41_m1f4f4a1dc1c37071
                     + local21_42_m1f4f4a1dc1c37071 * local21_42_m1f4f4a1dc1c37071;
                  double local25_46_m1f4f4a1dc1c37071 = local23_43_m1f4f4a1dc1c37071 < 1.0E-9
                     ? 0.0
                     : Math.max(
                        0.0,
                        Math.min(
                           1.0,
                           (
                                 (local5_8_m1f4f4a1dc1c37071.x - local15_39_m1f4f4a1dc1c37071) * local19_41_m1f4f4a1dc1c37071
                                    + (local5_8_m1f4f4a1dc1c37071.z - local17_40_m1f4f4a1dc1c37071) * local21_42_m1f4f4a1dc1c37071
                              )
                              / local23_43_m1f4f4a1dc1c37071
                        )
                     );
                  double local27_47_m1f4f4a1dc1c37071 = local15_39_m1f4f4a1dc1c37071
                     + local19_41_m1f4f4a1dc1c37071 * local25_46_m1f4f4a1dc1c37071
                     - local5_8_m1f4f4a1dc1c37071.x;
                  double local29_48_m1f4f4a1dc1c37071 = local17_40_m1f4f4a1dc1c37071
                     + local21_42_m1f4f4a1dc1c37071 * local25_46_m1f4f4a1dc1c37071
                     - local5_8_m1f4f4a1dc1c37071.z;
                  double local31_49_m1f4f4a1dc1c37071 = local27_47_m1f4f4a1dc1c37071 * local27_47_m1f4f4a1dc1c37071
                     + local29_48_m1f4f4a1dc1c37071 * local29_48_m1f4f4a1dc1c37071;
                  if (local31_49_m1f4f4a1dc1c37071 < local8_34_m1f4f4a1dc1c37071 - 1.0E-6) {
                     local8_34_m1f4f4a1dc1c37071 = local31_49_m1f4f4a1dc1c37071;
                     local7_33_m1f4f4a1dc1c37071 = local12_36_m1f4f4a1dc1c37071;
                     local10_35_m1f4f4a1dc1c37071 = local25_46_m1f4f4a1dc1c37071;
                  }
               }

               if (local7_33_m1f4f4a1dc1c37071 < 0) {
                  BetterBlockPos local12_52_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local4_4_m1f4f4a1dc1c37071 - 1);
                  this.routeGaze = new Vec3(local12_52_m1f4f4a1dc1c37071.x + 0.5, local12_52_m1f4f4a1dc1c37071.y + 1.5, local12_52_m1f4f4a1dc1c37071.z + 0.5);
               } else {
                  List<double[]> local12_54_m1f4f4a1dc1c37071 = new ArrayList<>();
                  BetterBlockPos local13_55_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local7_33_m1f4f4a1dc1c37071);
                  BetterBlockPos local14_56_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local7_33_m1f4f4a1dc1c37071 + 1);
                  local12_54_m1f4f4a1dc1c37071.add(
                     new double[]{
                        local13_55_m1f4f4a1dc1c37071.x + 0.5 + (local14_56_m1f4f4a1dc1c37071.x - local13_55_m1f4f4a1dc1c37071.x) * local10_35_m1f4f4a1dc1c37071,
                        local13_55_m1f4f4a1dc1c37071.y + (local14_56_m1f4f4a1dc1c37071.y - local13_55_m1f4f4a1dc1c37071.y) * local10_35_m1f4f4a1dc1c37071,
                        local13_55_m1f4f4a1dc1c37071.z + 0.5 + (local14_56_m1f4f4a1dc1c37071.z - local13_55_m1f4f4a1dc1c37071.z) * local10_35_m1f4f4a1dc1c37071
                     }
                  );

                  for (int local15_57_m1f4f4a1dc1c37071 = local7_33_m1f4f4a1dc1c37071 + 1;
                     local15_57_m1f4f4a1dc1c37071 < local4_4_m1f4f4a1dc1c37071;
                     local15_57_m1f4f4a1dc1c37071++
                  ) {
                     BetterBlockPos local16_58_m1f4f4a1dc1c37071 = local3_3_m1f4f4a1dc1c37071.get(local15_57_m1f4f4a1dc1c37071);
                     local12_54_m1f4f4a1dc1c37071.add(
                        new double[]{local16_58_m1f4f4a1dc1c37071.x + 0.5, local16_58_m1f4f4a1dc1c37071.y, local16_58_m1f4f4a1dc1c37071.z + 0.5}
                     );
                  }

                  double[] local13_61_m1f4f4a1dc1c37071 = along(local12_54_m1f4f4a1dc1c37071, 1.2);
                  double local14_62_m1f4f4a1dc1c37071 = local13_61_m1f4f4a1dc1c37071[0] - local5_8_m1f4f4a1dc1c37071.x;
                  double local16_63_m1f4f4a1dc1c37071 = local13_61_m1f4f4a1dc1c37071[2] - local5_8_m1f4f4a1dc1c37071.z;
                  double local18_64_m1f4f4a1dc1c37071 = Math.sqrt(
                     local14_62_m1f4f4a1dc1c37071 * local14_62_m1f4f4a1dc1c37071 + local16_63_m1f4f4a1dc1c37071 * local16_63_m1f4f4a1dc1c37071
                  );
                  double local20_65_m1f4f4a1dc1c37071 = this.persona().gazeAhead;
                  double local22_66_m1f4f4a1dc1c37071 = 0.0;
                  double[] local24_67_m1f4f4a1dc1c37071 = local12_54_m1f4f4a1dc1c37071.get(0);

                  for (int local25_68_m1f4f4a1dc1c37071 = 1; local25_68_m1f4f4a1dc1c37071 < local12_54_m1f4f4a1dc1c37071.size(); local25_68_m1f4f4a1dc1c37071++) {
                     double[] local26_69_m1f4f4a1dc1c37071 = local12_54_m1f4f4a1dc1c37071.get(local25_68_m1f4f4a1dc1c37071 - 1);
                     double[] local27_70_m1f4f4a1dc1c37071 = local12_54_m1f4f4a1dc1c37071.get(local25_68_m1f4f4a1dc1c37071);
                     double local28_71_m1f4f4a1dc1c37071 = Math.hypot(
                        local27_70_m1f4f4a1dc1c37071[0] - local26_69_m1f4f4a1dc1c37071[0], local27_70_m1f4f4a1dc1c37071[2] - local26_69_m1f4f4a1dc1c37071[2]
                     );
                     double local30_72_m1f4f4a1dc1c37071 = local27_70_m1f4f4a1dc1c37071[0] - local5_8_m1f4f4a1dc1c37071.x;
                     double local32_73_m1f4f4a1dc1c37071 = local27_70_m1f4f4a1dc1c37071[2] - local5_8_m1f4f4a1dc1c37071.z;
                     double local34_74_m1f4f4a1dc1c37071 = Math.sqrt(
                        local30_72_m1f4f4a1dc1c37071 * local30_72_m1f4f4a1dc1c37071 + local32_73_m1f4f4a1dc1c37071 * local32_73_m1f4f4a1dc1c37071
                     );
                     boolean local36_77_m1f4f4a1dc1c37071 = local18_64_m1f4f4a1dc1c37071 > 0.3
                        && local34_74_m1f4f4a1dc1c37071 > 0.3
                        && (local30_72_m1f4f4a1dc1c37071 * local14_62_m1f4f4a1dc1c37071 + local32_73_m1f4f4a1dc1c37071 * local16_63_m1f4f4a1dc1c37071)
                              / (local34_74_m1f4f4a1dc1c37071 * local18_64_m1f4f4a1dc1c37071)
                           < 0.5;
                     if (local36_77_m1f4f4a1dc1c37071 || local22_66_m1f4f4a1dc1c37071 + local28_71_m1f4f4a1dc1c37071 >= local20_65_m1f4f4a1dc1c37071) {
                        double local37_82_m1f4f4a1dc1c37071 = local36_77_m1f4f4a1dc1c37071
                           ? 0.0
                           : (
                              local28_71_m1f4f4a1dc1c37071 < 1.0E-9
                                 ? 0.0
                                 : (local20_65_m1f4f4a1dc1c37071 - local22_66_m1f4f4a1dc1c37071) / local28_71_m1f4f4a1dc1c37071
                           );
                        local24_67_m1f4f4a1dc1c37071 = new double[]{
                           local26_69_m1f4f4a1dc1c37071[0] + (local27_70_m1f4f4a1dc1c37071[0] - local26_69_m1f4f4a1dc1c37071[0]) * local37_82_m1f4f4a1dc1c37071,
                           local26_69_m1f4f4a1dc1c37071[1] + (local27_70_m1f4f4a1dc1c37071[1] - local26_69_m1f4f4a1dc1c37071[1]) * local37_82_m1f4f4a1dc1c37071,
                           local26_69_m1f4f4a1dc1c37071[2] + (local27_70_m1f4f4a1dc1c37071[2] - local26_69_m1f4f4a1dc1c37071[2]) * local37_82_m1f4f4a1dc1c37071
                        };
                        if (local36_77_m1f4f4a1dc1c37071 && local22_66_m1f4f4a1dc1c37071 < 1.2) {
                           local24_67_m1f4f4a1dc1c37071 = local13_61_m1f4f4a1dc1c37071;
                        }

                        this.routeGaze = new Vec3(local24_67_m1f4f4a1dc1c37071[0], local24_67_m1f4f4a1dc1c37071[1] + 1.5, local24_67_m1f4f4a1dc1c37071[2]);
                        return;
                     }

                     local22_66_m1f4f4a1dc1c37071 += local28_71_m1f4f4a1dc1c37071;
                     local24_67_m1f4f4a1dc1c37071 = local27_70_m1f4f4a1dc1c37071;
                  }

                  this.routeGaze = new Vec3(local24_67_m1f4f4a1dc1c37071[0], local24_67_m1f4f4a1dc1c37071[1] + 1.5, local24_67_m1f4f4a1dc1c37071[2]);
               }
            }
         }
      }
   }

   public static Vec3 goalCenter(Goal arg0_m64d560c2f652c3a9, double arg1_m64d560c2f652c3a9) {
      if (arg0_m64d560c2f652c3a9 instanceof IGoalRenderPos local3_1_m64d560c2f652c3a9) {
         BlockPos local4_2_m64d560c2f652c3a9 = local3_1_m64d560c2f652c3a9.getGoalPos();
         return new Vec3(local4_2_m64d560c2f652c3a9.getX() + 0.5, local4_2_m64d560c2f652c3a9.getY(), local4_2_m64d560c2f652c3a9.getZ() + 0.5);
      } else {
         return arg0_m64d560c2f652c3a9 instanceof GoalXZ local3_4_m64d560c2f652c3a9
            ? new Vec3(local3_4_m64d560c2f652c3a9.getX() + 0.5, arg1_m64d560c2f652c3a9, local3_4_m64d560c2f652c3a9.getZ() + 0.5)
            : null;
      }
   }

   private enum Gate {
      OK,
      THROUGH,
      GATED,
      WAIT,
      DROP;
   }

   public static final class Run {
      public final Vec3 aim;
      public final int node;
      public final boolean hopClear;
      public final int length;

      Run(Vec3 arg0_m11dd5f7aa5656427, int arg1_m11dd5f7aa5656427, boolean arg2_m11dd5f7aa5656427, int arg3_m11dd5f7aa5656427) {
         this.aim = arg0_m11dd5f7aa5656427;
         this.node = arg1_m11dd5f7aa5656427;
         this.hopClear = arg2_m11dd5f7aa5656427;
         this.length = arg3_m11dd5f7aa5656427;
      }
   }
}

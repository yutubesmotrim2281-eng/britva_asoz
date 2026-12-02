package baritone.utils;

import baritone.Baritone;
import baritone.api.event.events.TickEvent;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.IInputOverrideHandler;
import baritone.api.utils.MoveGeom;
import baritone.api.utils.Rotation;
import baritone.api.utils.Voxels;
import baritone.api.utils.input.Input;
import baritone.behavior.Behavior;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.movements.MovementDownward;
import baritone.pathing.movement.movements.MovementFall;
import baritone.pathing.movement.movements.MovementParkour;
import baritone.pathing.movement.movements.MovementPillar;
import baritone.pathing.path.PathExecutor;
import britva.client.bot.BotSessionManager;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import sg.ClientKeyboardInput;
import sg.ClientTraceLog;
import sg.MovementTraceRecorder;
import sg.BotDebugLog;

public final class InputOverrideHandler extends Behavior implements IInputOverrideHandler {
   private final Map<Input, Boolean> inputForceStateMap = new HashMap<>();
   private final BlockBreakHelper blockBreakHelper;
   private final BlockPlaceHelper blockPlaceHelper;
   private static final int MAX_JUMP_HOLD_TICKS = 10;
   private static final float JUMP_AIM_TOLERANCE_DEG = 12.0F;
   private static final float ACT_AIM_TOLERANCE_DEG = 2.5F;
   private int jumpHeldBack;
   private static final int MAX_PLACE_HOLD_TICKS = 35;
   private int placeHeldBack;
   private Rotation lastAimRot;
   private BlockPos lastAimBlock;
   private static final int MAX_BREAK_HOLD_TICKS = 45;
   private int breakHeldBack;
   private final Random humanRand = new Random();
   private int jumpExtraHold = -1;
   private float jumpMargin = 0.2F;
   private static final int NEVER = -1073741824;
   private int jumpNowTick = -1073741824;
   private int fallGuardMarkTick = -1073741824;
   private int directDriveTick = -1073741824;
   private final PlayerClock clock = new PlayerClock();
   private double guardPrevVx;
   private double guardPrevVz;
   private double guardPrevAx;
   private double guardPrevAz;
   private double guardPrevFr = 0.546;
   private int guardPrevTick = Integer.MIN_VALUE;
   private int guardSneakUntil = Integer.MIN_VALUE;
   static final int GUARD_FREE = 0;
   static final int GUARD_SNEAK = 1;
   static final int GUARD_STOP = 2;
   private int guardDescentLogTick = -1073741824;
   private double guardLastX;
   private double guardLastZ;
   private int guardLastTick = -1073741824;
   private static final boolean GUARD_STILL_BY_MOVE = !"false".equals(System.getProperty("exec.guardStillByMove"));
   private static final boolean GUARD_TRUST_DESCENT = "true".equals(System.getProperty("exec.guardTrustDescent"));
   private int guardStuck;
   private static final double GUARD_STILL = 0.02;
   private int stepTx;
   private int stepTy;
   private int stepTz;
   private int stepTick = -1073741824;
   private boolean stepEarly;
   private boolean flyActive;
   private int flyTx;
   private int flyTy;
   private int flyTz;
   private int flyTick;
   private boolean flySprint;
   private static final ResourceLocation SPRINT_MODIFIER = ResourceLocation.withDefaultNamespace("sprinting");
   private int knockTick = -1073741824;
   private double knockRefY;
   private double knockGroundY = Double.NaN;
   private int knockPrevHurt;
   private int knockPrefer = -1;
   private int knockMarkTick = -1073741824;
   private boolean knockFlying;
   private static final int KNOCK_FLIGHT_TICKS = 40;
   private int pressTicks;
   private int slipTicks;
   private boolean slipRight;
   private static final int SLIP_AFTER = 3;
   private static final int SLIP_HOLD = 3;
   private static final double SLIP_STILL = 0.02;
   private int gateNotAimed;
   private int gateNotSteady;
   private int gateAimJumped;
   private int gateTotal;
   private int holdUntilTick = Integer.MIN_VALUE;
   public static final boolean MODULE_SPRINT = !"false".equals(System.getProperty("input.moduleSprint"));
   static final boolean CROUCH_JUMP = !"false".equals(System.getProperty("input.crouchJump"));

   private static double walkAttr(LocalPlayer arg0_m18b4d3150dfa5cba) {
      AttributeInstance local1_1_m18b4d3150dfa5cba = arg0_m18b4d3150dfa5cba.getAttribute(Attributes.MOVEMENT_SPEED);
      if (local1_1_m18b4d3150dfa5cba == null) {
         return 0.1;
      }

      double local2_3_m18b4d3150dfa5cba = local1_1_m18b4d3150dfa5cba.getValue();
      return local1_1_m18b4d3150dfa5cba.getModifier(SPRINT_MODIFIER) != null ? local2_3_m18b4d3150dfa5cba / 1.3 : local2_3_m18b4d3150dfa5cba;
   }

   public int guardStuckTicks() {
      return this.guardStuck;
   }

   private boolean anyMoveKey() {
      return this.isInputForcedDown(Input.MOVE_FORWARD)
         || this.isInputForcedDown(Input.MOVE_LEFT)
         || this.isInputForcedDown(Input.MOVE_RIGHT)
         || this.isInputForcedDown(Input.MOVE_BACK);
   }

   public BlockBreakHelper getBlockBreakHelper() {
      return this.blockBreakHelper;
   }

   private static boolean plainJumpPhysics(LocalPlayer arg0_m83a5049a0e49cc97) {
      if (!arg0_m83a5049a0e49cc97.hasEffect(MobEffects.JUMP)
         && !arg0_m83a5049a0e49cc97.hasEffect(MobEffects.SLOW_FALLING)
         && !arg0_m83a5049a0e49cc97.hasEffect(MobEffects.LEVITATION)) {
         if (!(Math.abs(arg0_m83a5049a0e49cc97.getAttributeValue(Attributes.JUMP_STRENGTH) - 0.42) > 1.0E-6)
            && !(Math.abs(arg0_m83a5049a0e49cc97.getAttributeValue(Attributes.GRAVITY) - 0.08) > 1.0E-6)) {
            BlockPos local1_5_m83a5049a0e49cc97 = BlockPos.containing(
               arg0_m83a5049a0e49cc97.getX(), arg0_m83a5049a0e49cc97.getY() - 0.500001, arg0_m83a5049a0e49cc97.getZ()
            );
            return arg0_m83a5049a0e49cc97.level().getBlockState(arg0_m83a5049a0e49cc97.blockPosition()).getBlock().getJumpFactor() == 1.0F
               && arg0_m83a5049a0e49cc97.level().getBlockState(local1_5_m83a5049a0e49cc97).getBlock().getJumpFactor() == 1.0F;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void holdControl() {
      if (this.ctx.player() != null) {
         this.holdUntilTick = this.stampTick(this.ctx.player()) + 1;
      }
   }

   final boolean shouldJump() {
      if (!this.isInputForcedDown(Input.JUMP)) {
         this.jumpHeldBack = 0;
         this.jumpExtraHold = -1;
         return false;
      }

      if (this.jumpExtraHold < 0) {
         int local1_2_m5ef591e27b1fdcce = Math.max(0, Baritone.settings().humanJumpJitterTicks.value);
         this.jumpExtraHold = local1_2_m5ef591e27b1fdcce == 0 ? 0 : this.humanRand.nextInt(local1_2_m5ef591e27b1fdcce + 1);
         this.jumpMargin = 0.05F + 0.4F * this.humanRand.nextFloat();
      }

      if (this.ctx.player() != null && this.stampTick(this.ctx.player()) - this.jumpNowTick <= 1) {
         this.jumpHeldBack = 0;
         this.jumpExtraHold = -1;
         return true;
      }

      Boolean local1_7_m5ef591e27b1fdcce = this.flightJump();
      if (local1_7_m5ef591e27b1fdcce != null) {
         this.jumpHeldBack = 0;
         this.jumpExtraHold = -1;
         return local1_7_m5ef591e27b1fdcce;
      }

      if (MovementHelper.jumpUrgent(this.ctx)) {
         boolean local2_12_m5ef591e27b1fdcce = this.isInputForcedDown(Input.MOVE_FORWARD)
            || this.isInputForcedDown(Input.MOVE_LEFT)
            || this.isInputForcedDown(Input.MOVE_RIGHT)
            || this.isInputForcedDown(Input.MOVE_BACK);
         if (!local2_12_m5ef591e27b1fdcce && !MovementHelper.leavingSupport(this.ctx)) {
            return false;
         }

         this.jumpHeldBack = 0;
         this.jumpExtraHold = -1;
         return true;
      } else {
         double local2_15_m5ef591e27b1fdcce = MovementHelper.stepFaceDistance(this.ctx, 3.0);
         if (local2_15_m5ef591e27b1fdcce >= 0.0) {
            Vec3 local4_16_m5ef591e27b1fdcce = this.ctx.player().getDeltaMovement();
            boolean local5_17_m5ef591e27b1fdcce = MoveGeom.alignedForJump(
               this.guardYaw(this.ctx.player()),
               local4_16_m5ef591e27b1fdcce.x,
               local4_16_m5ef591e27b1fdcce.z,
               this.baritone.getLookBehavior().yawResidualDeg(),
               30.0F
            );
            if (local2_15_m5ef591e27b1fdcce <= MovementHelper.stepClearance(this.ctx) + this.jumpMargin && local5_17_m5ef591e27b1fdcce) {
               this.jumpHeldBack = 0;
               this.jumpExtraHold = -1;
               return true;
            } else {
               return false;
            }
         } else {
            if (this.jumpExtraHold < 0) {
               int local4_20_m5ef591e27b1fdcce = Math.max(0, Baritone.settings().humanJumpJitterTicks.value);
               this.jumpExtraHold = local4_20_m5ef591e27b1fdcce == 0 ? 0 : this.humanRand.nextInt(local4_20_m5ef591e27b1fdcce + 1);
            }

            if ((!this.baritone.getLookBehavior().yawSettled(12.0F) || this.jumpHeldBack < this.jumpExtraHold) && this.jumpHeldBack < 10) {
               this.jumpHeldBack++;
               return false;
            }

            if (!this.anyMoveKey() && this.inPlaceJumpPointless()) {
               return false;
            }

            this.jumpHeldBack = 0;
            this.jumpExtraHold = -1;
            return true;
         }
      }
   }

   public InputOverrideHandler(Baritone arg0_m413583e54496e861) {
      super(arg0_m413583e54496e861);
      this.blockBreakHelper = new BlockBreakHelper(arg0_m413583e54496e861.getPlayerContext());
      this.blockPlaceHelper = new BlockPlaceHelper(arg0_m413583e54496e861.getPlayerContext());
   }

   private float guardYaw(LocalPlayer arg0_m532dab5d3443f218) {
      return this.baritone.getLookBehavior().steerYaw(arg0_m532dab5d3443f218.getYRot());
   }

   public boolean flightActive() {
      return this.flyActive;
   }

   private void slipOffCorner() {
      if (this.slipTicks > 0) {
         this.slipTicks--;
         this.setInputForceState(this.slipRight ? Input.MOVE_RIGHT : Input.MOVE_LEFT, this.slipTicks > 0);
      } else {
         LocalPlayer local1_6_m2717f82d9454a9fc = this.ctx.player();
         if (local1_6_m2717f82d9454a9fc != null && local1_6_m2717f82d9454a9fc.onGround() && this.isInputForcedDown(Input.MOVE_FORWARD)) {
            Vec3 local2_9_m2717f82d9454a9fc = local1_6_m2717f82d9454a9fc.getDeltaMovement();
            boolean local3_12_m2717f82d9454a9fc = local1_6_m2717f82d9454a9fc.horizontalCollision
               && Math.sqrt(local2_9_m2717f82d9454a9fc.x * local2_9_m2717f82d9454a9fc.x + local2_9_m2717f82d9454a9fc.z * local2_9_m2717f82d9454a9fc.z) < 0.02;
            if (!local3_12_m2717f82d9454a9fc) {
               this.pressTicks = 0;
            } else if (++this.pressTicks >= 3) {
               this.pressTicks = 0;
               float local4_15_m2717f82d9454a9fc = this.baritone.getLookBehavior().steerYaw(local1_6_m2717f82d9454a9fc.getYRot());
               boolean local5_16_m2717f82d9454a9fc = this.canSideStep(local1_6_m2717f82d9454a9fc, local4_15_m2717f82d9454a9fc, true);
               boolean local6_17_m2717f82d9454a9fc = this.canSideStep(local1_6_m2717f82d9454a9fc, local4_15_m2717f82d9454a9fc, false);
               if (local5_16_m2717f82d9454a9fc || local6_17_m2717f82d9454a9fc) {
                  this.slipRight = local5_16_m2717f82d9454a9fc
                     && (
                        !local6_17_m2717f82d9454a9fc
                           || this.baritone.getLookBehavior().yawRest(local4_15_m2717f82d9454a9fc) - local4_15_m2717f82d9454a9fc > 0.0F
                     );
                  this.slipTicks = 3;
                  this.setInputForceState(this.slipRight ? Input.MOVE_RIGHT : Input.MOVE_LEFT, true);
               }
            }
         } else {
            this.pressTicks = 0;
         }
      }
   }

   private boolean inPlaceJumpPointless() {
      LocalPlayer local1_1_m11cfabb82ecbf59d = this.ctx.player();
      if (local1_1_m11cfabb82ecbf59d != null
         && local1_1_m11cfabb82ecbf59d.onGround()
         && !local1_1_m11cfabb82ecbf59d.isInWater()
         && !local1_1_m11cfabb82ecbf59d.isInLava()) {
         try {
            PathExecutor local2_4_m11cfabb82ecbf59d = this.baritone.getPathingBehavior().getCurrent();
            if (local2_4_m11cfabb82ecbf59d != null && local2_4_m11cfabb82ecbf59d.getPath() != null) {
               int local3_5_m11cfabb82ecbf59d = local2_4_m11cfabb82ecbf59d.getPosition();
               List<IMovement> local4_6_m11cfabb82ecbf59d = local2_4_m11cfabb82ecbf59d.getPath().movements();
               if (local3_5_m11cfabb82ecbf59d >= 0
                  && local3_5_m11cfabb82ecbf59d < local4_6_m11cfabb82ecbf59d.size()
                  && local4_6_m11cfabb82ecbf59d.get(local3_5_m11cfabb82ecbf59d) instanceof MovementPillar) {
                  return false;
               }
            }
         } catch (Throwable var5) {
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public final void clearAllKeys() {
      this.inputForceStateMap.clear();
   }

   public void releaseControl() {
      this.holdUntilTick = Integer.MIN_VALUE;
   }

   @Override
   public final void onTick(TickEvent arg0_mc19f24e06f9fc461) {
      if (arg0_mc19f24e06f9fc461.getType() != TickEvent.Type.OUT) {
         this.slipOffCorner();
         if (this.isInputForcedDown(Input.CLICK_LEFT)) {
            this.setInputForceState(Input.CLICK_RIGHT, false);
         }

         if (sg.BotDebugLog.isEnabled()) {
            StringBuilder local2_3_mc19f24e06f9fc461 = new StringBuilder();

            for (Input local6_5_mc19f24e06f9fc461 : Input.values()) {
               if (this.isInputForcedDown(local6_5_mc19f24e06f9fc461)) {
                  if (local2_3_mc19f24e06f9fc461.length() > 0) {
                     local2_3_mc19f24e06f9fc461.append(',');
                  }

                  local2_3_mc19f24e06f9fc461.append(local6_5_mc19f24e06f9fc461);
               }
            }

            sg.BotDebugLog.logChanged("input", "клавиши", "клавиши=" + (local2_3_mc19f24e06f9fc461.length() == 0 ? "нет" : local2_3_mc19f24e06f9fc461));
         }

         boolean local2_12_mc19f24e06f9fc461 = this.baritone.getLookBehavior().rotationsSettled(2.5F);
         Rotation local3_13_mc19f24e06f9fc461 = this.ctx.playerRotations();
         boolean local4_16_mc19f24e06f9fc461 = this.lastAimRot != null
            && Math.abs(Mth.wrapDegrees(local3_13_mc19f24e06f9fc461.getYaw() - this.lastAimRot.getYaw())) < 1.0F
            && Math.abs(local3_13_mc19f24e06f9fc461.getPitch() - this.lastAimRot.getPitch()) < 1.0F;
         this.lastAimRot = local3_13_mc19f24e06f9fc461;
         BlockPos local5_17_mc19f24e06f9fc461 = this.ctx.getSelectedBlock().orElse(null);
         boolean local6_20_mc19f24e06f9fc461 = local5_17_mc19f24e06f9fc461 != null && local5_17_mc19f24e06f9fc461.equals(this.lastAimBlock);
         this.lastAimBlock = local5_17_mc19f24e06f9fc461;
         boolean local7_23_mc19f24e06f9fc461 = local2_12_mc19f24e06f9fc461 && local4_16_mc19f24e06f9fc461 && local6_20_mc19f24e06f9fc461;
         if (this.isInputForcedDown(Input.CLICK_LEFT) && !local7_23_mc19f24e06f9fc461) {
            this.gateTotal++;
            if (!local2_12_mc19f24e06f9fc461) {
               this.gateNotAimed++;
            } else if (!local4_16_mc19f24e06f9fc461) {
               this.gateNotSteady++;
            } else {
               this.gateAimJumped++;
            }
         }

         if (this.isInputForcedDown(Input.CLICK_LEFT) && !local7_23_mc19f24e06f9fc461 && !this.blockBreakHelper.isBreaking()) {
            this.breakHeldBack++;
         } else {
            this.breakHeldBack = 0;
         }

         if (this.breakHeldBack == 45) {
            sg.BotDebugLog.log("dig", this.gateSummary() + "секунда без наводки на блок — не бью вслепую, перестраиваю путь");

            try {
               this.baritone.getPathingBehavior().softCancelIfSafe();
            } catch (Throwable var9) {
            }
         }

         this.blockBreakHelper.tick(this.isInputForcedDown(Input.CLICK_LEFT) && (local7_23_mc19f24e06f9fc461 || this.blockBreakHelper.isBreaking()));
         if (this.isInputForcedDown(Input.CLICK_RIGHT) && !local2_12_mc19f24e06f9fc461) {
            this.placeHeldBack++;
         } else {
            this.placeHeldBack = 0;
         }

         this.blockPlaceHelper.tick(this.isInputForcedDown(Input.CLICK_RIGHT) && (local2_12_mc19f24e06f9fc461 || this.placeHeldBack >= 35));
         if (this.inControl()) {
            if (this.ctx.player().input.getClass() != PlayerMovementInput.class) {
               this.ctx.player().input = new PlayerMovementInput(this);
            }
         } else if (this.ctx.player().input.getClass() == PlayerMovementInput.class) {
            this.ctx.player().input = new sg.ClientKeyboardInput(this.ctx.minecraft().options);
         }

         if (MODULE_SPRINT
            && !this.baritone.getPathingBehavior().isPathing()
            && this.moduleDrives()
            && !this.isInputForcedDown(Input.SPRINT)
            && this.ctx.player().isSprinting()
            && !this.ctx.player().isInWater()) {
            this.ctx.player().setSprinting(false);
         }
      }
   }

   private boolean inControl() {
      for (Input local4_2_m02ddf5a04a01de89 : new Input[]{Input.MOVE_FORWARD, Input.MOVE_BACK, Input.MOVE_LEFT, Input.MOVE_RIGHT, Input.SNEAK, Input.JUMP}) {
         if (this.isInputForcedDown(local4_2_m02ddf5a04a01de89)) {
            return true;
         }
      }

      if (this.ctx.player() != null && this.stampTick(this.ctx.player()) <= this.holdUntilTick) {
         return true;
      }

      boolean local1_8_m02ddf5a04a01de89 = this.ctx.player() != null && this.ctx.player() == BotSessionManager.getInstance().getForegroundPlayer();
      return this.baritone.getPathingBehavior().isPathing() || !local1_8_m02ddf5a04a01de89;
   }

   public void markDirectDrive() {
      if (this.ctx.player() != null) {
         this.directDriveTick = this.stampTick(this.ctx.player());
      }
   }

   public void jumpNow() {
      if (this.ctx.player() != null) {
         this.jumpNowTick = this.stampTick(this.ctx.player());
      }
   }

   public boolean flightSprint() {
      return this.flySprint;
   }

   public boolean moduleDrives() {
      return this.ctx.player() != null && this.stampTick(this.ctx.player()) <= this.holdUntilTick;
   }

   private String gateSummary() {
      String local1_3_m8fa4e6930b26e74c;
      try {
         local1_3_m8fa4e6930b26e74c = this.ctx.player().getName().getString() + (BotSessionManager.getInstance().isContextSwapped() ? " [фон] " : " [экран] ");
      } catch (Throwable local2_5_m8fa4e6930b26e74c) {
         local1_3_m8fa4e6930b26e74c = "";
      }

      if (this.gateTotal <= 0) {
         return local1_3_m8fa4e6930b26e74c;
      }

      String local2_8_m8fa4e6930b26e74c = local1_3_m8fa4e6930b26e74c
         + "(держали "
         + this.gateTotal
         + " тиков: не_доверн="
         + this.gateNotAimed
         + " угол_плыл="
         + this.gateNotSteady
         + " прицел_прыгнул="
         + this.gateAimJumped
         + ") ";
      this.gateTotal = 0;
      this.gateNotAimed = 0;
      this.gateNotSteady = 0;
      this.gateAimJumped = 0;
      return local2_8_m8fa4e6930b26e74c;
   }

   private boolean canSideStep(LocalPlayer arg0_m61c4bf2ffc232666, float arg1_m61c4bf2ffc232666, boolean arg2_m61c4bf2ffc232666) {
      double local4_3_m61c4bf2ffc232666 = Math.toRadians(arg1_m61c4bf2ffc232666 + (arg2_m61c4bf2ffc232666 ? 90.0 : -90.0));
      int local6_4_m61c4bf2ffc232666 = (int)Math.round(-Math.sin(local4_3_m61c4bf2ffc232666));
      int local7_5_m61c4bf2ffc232666 = (int)Math.round(Math.cos(local4_3_m61c4bf2ffc232666));
      if (local6_4_m61c4bf2ffc232666 == 0 && local7_5_m61c4bf2ffc232666 == 0) {
         return false;
      }

      BetterBlockPos local8_7_m61c4bf2ffc232666 = this.ctx.playerFeet();
      BetterBlockPos local9_8_m61c4bf2ffc232666 = new BetterBlockPos(
         local8_7_m61c4bf2ffc232666.x + local6_4_m61c4bf2ffc232666, local8_7_m61c4bf2ffc232666.y, local8_7_m61c4bf2ffc232666.z + local7_5_m61c4bf2ffc232666
      );
      BetterBlockPos local10_9_m61c4bf2ffc232666 = new BetterBlockPos(
         local9_8_m61c4bf2ffc232666.x, local9_8_m61c4bf2ffc232666.y + 1, local9_8_m61c4bf2ffc232666.z
      );
      BetterBlockPos local11_10_m61c4bf2ffc232666 = new BetterBlockPos(
         local9_8_m61c4bf2ffc232666.x, local9_8_m61c4bf2ffc232666.y - 1, local9_8_m61c4bf2ffc232666.z
      );
      return MovementHelper.canWalkThrough(this.ctx, local9_8_m61c4bf2ffc232666)
         && MovementHelper.canWalkThrough(this.ctx, local10_9_m61c4bf2ffc232666)
         && !MovementHelper.canWalkThrough(this.ctx, local11_10_m61c4bf2ffc232666);
   }

   private int stampTick(LocalPlayer arg0_m526cdcd57afac92c) {
      return this.clock.now(arg0_m526cdcd57afac92c);
   }

   int fallGuardMode(float arg0_m5514c393bc09f277, float arg1_m5514c393bc09f277, boolean arg2_m5514c393bc09f277) {
      int local4_1_m5514c393bc09f277 = this.fallGuardMode0(arg0_m5514c393bc09f277, arg1_m5514c393bc09f277, arg2_m5514c393bc09f277);
      LocalPlayer local5_2_m5514c393bc09f277 = this.ctx.player();
      boolean local6_3_m5514c393bc09f277 = false;
      if (local5_2_m5514c393bc09f277 != null) {
         int local7_4_m5514c393bc09f277 = this.stampTick(local5_2_m5514c393bc09f277);
         double local8_5_m5514c393bc09f277 = local5_2_m5514c393bc09f277.getX() - this.guardLastX;
         double local10_6_m5514c393bc09f277 = local5_2_m5514c393bc09f277.getZ() - this.guardLastZ;
         boolean local12_10_m5514c393bc09f277 = this.guardLastTick != local7_4_m5514c393bc09f277 - 1
            || local8_5_m5514c393bc09f277 * local8_5_m5514c393bc09f277 + local10_6_m5514c393bc09f277 * local10_6_m5514c393bc09f277 >= 4.0E-4;
         local6_3_m5514c393bc09f277 = local5_2_m5514c393bc09f277.getDeltaMovement().horizontalDistanceSqr() < 4.0E-4
            || GUARD_STILL_BY_MOVE && !local12_10_m5514c393bc09f277 && !this.isInputForcedDown(Input.SNEAK);
         this.guardLastX = local5_2_m5514c393bc09f277.getX();
         this.guardLastZ = local5_2_m5514c393bc09f277.getZ();
         this.guardLastTick = local7_4_m5514c393bc09f277;
      }

      if (local5_2_m5514c393bc09f277 != null
         && local4_1_m5514c393bc09f277 != 0
         && (arg0_m5514c393bc09f277 != 0.0F || arg1_m5514c393bc09f277 != 0.0F)
         && local6_3_m5514c393bc09f277) {
         this.guardStuck++;
      } else {
         this.guardStuck = 0;
      }

      return local4_1_m5514c393bc09f277;
   }

   public boolean knockFlight() {
      LocalPlayer local1_1_m90e20eac7067b3a3 = this.ctx.player();
      if (local1_1_m90e20eac7067b3a3 != null && !local1_1_m90e20eac7067b3a3.onGround() && this.knockTick != -1073741824) {
         int local2_4_m90e20eac7067b3a3 = this.stampTick(local1_1_m90e20eac7067b3a3) - this.knockTick;
         return local2_4_m90e20eac7067b3a3 >= 0 && local2_4_m90e20eac7067b3a3 <= 40;
      } else {
         return false;
      }
   }

   public boolean flightControl(boolean arg0_m1427286c74dd74fd) {
      LocalPlayer local2_1_m1427286c74dd74fd = this.ctx.player();
      if (this.flyActive && local2_1_m1427286c74dd74fd != null) {
         if (!local2_1_m1427286c74dd74fd.onGround()
            && !local2_1_m1427286c74dd74fd.isInWater()
            && !local2_1_m1427286c74dd74fd.isInLava()
            && this.stampTick(local2_1_m1427286c74dd74fd) - this.flyTick <= 40
            && Baritone.settings().stepJumpFlight.value) {
            Vec3 local3_6_m1427286c74dd74fd = local2_1_m1427286c74dd74fd.getDeltaMovement();
            Rotation local4_7_m1427286c74dd74fd = this.ctx.playerRotations();
            int local5_10_m1427286c74dd74fd = MoveGeom.landKeys(
               MovementHelper.voxels(this.ctx),
               local2_1_m1427286c74dd74fd.getX(),
               local2_1_m1427286c74dd74fd.getY(),
               local2_1_m1427286c74dd74fd.getZ(),
               local3_6_m1427286c74dd74fd.x,
               local3_6_m1427286c74dd74fd.y,
               local3_6_m1427286c74dd74fd.z,
               local4_7_m1427286c74dd74fd.getYaw(),
               this.flySprint,
               local2_1_m1427286c74dd74fd.horizontalCollision && !local2_1_m1427286c74dd74fd.minorHorizontalCollision,
               this.flyTx,
               this.flyTy,
               this.flyTz
            );
            boolean local6_13_m1427286c74dd74fd = (local5_10_m1427286c74dd74fd & 1) != 0;
            if (!local6_13_m1427286c74dd74fd) {
               this.flySprint = false;
            }

            this.setInputForceState(Input.MOVE_FORWARD, local6_13_m1427286c74dd74fd);
            this.setInputForceState(Input.MOVE_BACK, false);
            this.setInputForceState(Input.MOVE_LEFT, (local5_10_m1427286c74dd74fd & 2) != 0);
            this.setInputForceState(Input.MOVE_RIGHT, (local5_10_m1427286c74dd74fd & 4) != 0);
            if (arg0_m1427286c74dd74fd) {
               this.setInputForceState(Input.SPRINT, this.flySprint);
               if (!this.flySprint) {
                  local2_1_m1427286c74dd74fd.setSprinting(false);
                  local2_1_m1427286c74dd74fd.sprintCutUrgent();
               }
            }

            this.baritone.getLookBehavior().updateTarget(new Rotation(local4_7_m1427286c74dd74fd.getYaw(), local4_7_m1427286c74dd74fd.getPitch()), false);
            return true;
         } else {
            this.flyActive = false;
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public final boolean isInputForcedDown(Input arg0_m532faac01fda66e6) {
      return arg0_m532faac01fda66e6 == null ? false : this.inputForceStateMap.getOrDefault(arg0_m532faac01fda66e6, false);
   }

   private int fallGuardMode0(float arg0_m74c9b54324d82cdd, float arg1_m74c9b54324d82cdd, boolean arg2_m74c9b54324d82cdd) {
      LocalPlayer local4_1_m74c9b54324d82cdd = this.ctx.player();
      int local5_4_m74c9b54324d82cdd = local4_1_m74c9b54324d82cdd == null ? 0 : this.stampTick(local4_1_m74c9b54324d82cdd);
      boolean local6_7_m74c9b54324d82cdd = local4_1_m74c9b54324d82cdd != null && local5_4_m74c9b54324d82cdd <= this.guardSneakUntil;
      if (local4_1_m74c9b54324d82cdd != null
         && !local4_1_m74c9b54324d82cdd.onGround()
         && local6_7_m74c9b54324d82cdd
         && local4_1_m74c9b54324d82cdd.fallDistance < 0.6F
         && !local4_1_m74c9b54324d82cdd.isInWater()
         && !local4_1_m74c9b54324d82cdd.isInLava()
         && local4_1_m74c9b54324d82cdd.getDeltaMovement().y <= 0.0
         && MoveGeom.aboveGround(
            MovementHelper.voxels(this.ctx),
            local4_1_m74c9b54324d82cdd.getX(),
            local4_1_m74c9b54324d82cdd.getY(),
            local4_1_m74c9b54324d82cdd.getZ(),
            local4_1_m74c9b54324d82cdd.fallDistance
         )) {
         return 2;
      }

      if (local4_1_m74c9b54324d82cdd != null
         && local4_1_m74c9b54324d82cdd.onGround()
         && !local4_1_m74c9b54324d82cdd.isInWater()
         && !local4_1_m74c9b54324d82cdd.isInLava()
         && !local4_1_m74c9b54324d82cdd.isFallFlying()) {
         Vec3 local7_11_m74c9b54324d82cdd = local4_1_m74c9b54324d82cdd.getDeltaMovement();
         Voxels local8_12_m74c9b54324d82cdd = MovementHelper.voxels(this.ctx);
         double local9_13_m74c9b54324d82cdd = MoveGeom.slip(
            local8_12_m74c9b54324d82cdd, local4_1_m74c9b54324d82cdd.getX(), local4_1_m74c9b54324d82cdd.getY(), local4_1_m74c9b54324d82cdd.getZ()
         );
         double local11_14_m74c9b54324d82cdd = 0.0;
         double local13_15_m74c9b54324d82cdd = 0.0;
         if (this.guardPrevTick == local5_4_m74c9b54324d82cdd - 1 && !local4_1_m74c9b54324d82cdd.horizontalCollision) {
            local11_14_m74c9b54324d82cdd = local7_11_m74c9b54324d82cdd.x - (this.guardPrevVx + this.guardPrevAx) * this.guardPrevFr;
            local13_15_m74c9b54324d82cdd = local7_11_m74c9b54324d82cdd.z - (this.guardPrevVz + this.guardPrevAz) * this.guardPrevFr;
            if (local11_14_m74c9b54324d82cdd * local11_14_m74c9b54324d82cdd + local13_15_m74c9b54324d82cdd * local13_15_m74c9b54324d82cdd < 4.0E-4) {
               local11_14_m74c9b54324d82cdd = 0.0;
               local13_15_m74c9b54324d82cdd = 0.0;
            }
         }

         double local15_17_m74c9b54324d82cdd = Math.toRadians(this.guardYaw(local4_1_m74c9b54324d82cdd));
         double local17_18_m74c9b54324d82cdd = arg0_m74c9b54324d82cdd * 0.98;
         double local19_19_m74c9b54324d82cdd = arg1_m74c9b54324d82cdd * 0.98;
         double local21_20_m74c9b54324d82cdd = Math.sqrt(
            local17_18_m74c9b54324d82cdd * local17_18_m74c9b54324d82cdd + local19_19_m74c9b54324d82cdd * local19_19_m74c9b54324d82cdd
         );
         if (local21_20_m74c9b54324d82cdd > 1.0) {
            local17_18_m74c9b54324d82cdd /= local21_20_m74c9b54324d82cdd;
            local19_19_m74c9b54324d82cdd /= local21_20_m74c9b54324d82cdd;
         }

         this.guardPrevVx = local7_11_m74c9b54324d82cdd.x;
         this.guardPrevVz = local7_11_m74c9b54324d82cdd.z;
         double local23_24_m74c9b54324d82cdd = MoveGeom.groundAccel(
            local4_1_m74c9b54324d82cdd.getSpeed() * (local6_7_m74c9b54324d82cdd ? 0.3 : 1.0), local9_13_m74c9b54324d82cdd
         );
         this.guardPrevAx = (
               local19_19_m74c9b54324d82cdd * Math.cos(local15_17_m74c9b54324d82cdd) - local17_18_m74c9b54324d82cdd * Math.sin(local15_17_m74c9b54324d82cdd)
            )
            * local23_24_m74c9b54324d82cdd;
         this.guardPrevAz = (
               local17_18_m74c9b54324d82cdd * Math.cos(local15_17_m74c9b54324d82cdd) + local19_19_m74c9b54324d82cdd * Math.sin(local15_17_m74c9b54324d82cdd)
            )
            * local23_24_m74c9b54324d82cdd;
         this.guardPrevFr = local9_13_m74c9b54324d82cdd * 0.91;
         this.guardPrevTick = local5_4_m74c9b54324d82cdd;
         if (arg0_m74c9b54324d82cdd == 0.0F
            && arg1_m74c9b54324d82cdd == 0.0F
            && local7_11_m74c9b54324d82cdd.x * local7_11_m74c9b54324d82cdd.x + local7_11_m74c9b54324d82cdd.z * local7_11_m74c9b54324d82cdd.z < 0.0025
            && local11_14_m74c9b54324d82cdd == 0.0
            && local13_15_m74c9b54324d82cdd == 0.0) {
            return local6_7_m74c9b54324d82cdd ? 1 : 0;
         }

         Baritone.TrapCells local15_29_m74c9b54324d82cdd = this.baritone.trapCellsNow();
         MoveGeom.CellTest local16_32_m74c9b54324d82cdd = local15_29_m74c9b54324d82cdd == null ? null : local15_29_m74c9b54324d82cdd::trapped;
         MoveGeom.LandingPlan local17_33_m74c9b54324d82cdd = (arg0_m9aa8ca956a3f1596, arg1_m9aa8ca956a3f1596, arg2_m9aa8ca956a3f1596) -> -1.0;
         double[] local18_34_m74c9b54324d82cdd = null;
         boolean local19_35_m74c9b54324d82cdd = false;
         boolean local20_36_m74c9b54324d82cdd = false;
         double[] local21_37_m74c9b54324d82cdd = null;
         IMovement local22_38_m74c9b54324d82cdd = null;

         try {
            PathExecutor local23_39_m74c9b54324d82cdd = this.baritone.getPathingBehavior().getCurrent();
            if (local23_39_m74c9b54324d82cdd != null && local23_39_m74c9b54324d82cdd.getPath() != null) {
               List<IMovement> local24_40_m74c9b54324d82cdd = local23_39_m74c9b54324d82cdd.getPath().movements();
               int local25_41_m74c9b54324d82cdd = local23_39_m74c9b54324d82cdd.getPosition();
               if (local25_41_m74c9b54324d82cdd >= 0
                  && local25_41_m74c9b54324d82cdd < local24_40_m74c9b54324d82cdd.size()
                  && local24_40_m74c9b54324d82cdd.get(local25_41_m74c9b54324d82cdd) instanceof MovementParkour) {
                  return 0;
               }

               if (local25_41_m74c9b54324d82cdd >= 0 && local25_41_m74c9b54324d82cdd < local24_40_m74c9b54324d82cdd.size()) {
                  local19_35_m74c9b54324d82cdd = true;
                  IMovement local26_44_m74c9b54324d82cdd = local24_40_m74c9b54324d82cdd.get(local25_41_m74c9b54324d82cdd);
                  local22_38_m74c9b54324d82cdd = local26_44_m74c9b54324d82cdd;
                  boolean local27_47_m74c9b54324d82cdd = local26_44_m74c9b54324d82cdd.getDest().y < local26_44_m74c9b54324d82cdd.getSrc().y
                     && !(local26_44_m74c9b54324d82cdd instanceof MovementDownward);
                  if (local27_47_m74c9b54324d82cdd
                     && MovementFall.AIR_BRAKE
                     && local26_44_m74c9b54324d82cdd instanceof MovementFall
                     && this.ctx.world().getFluidState(local26_44_m74c9b54324d82cdd.getDest()).isEmpty()) {
                     BetterBlockPos local28_48_m74c9b54324d82cdd = local26_44_m74c9b54324d82cdd.getDest();
                     local21_37_m74c9b54324d82cdd = new double[]{
                        local28_48_m74c9b54324d82cdd.x + 0.5, local28_48_m74c9b54324d82cdd.z + 0.5, local28_48_m74c9b54324d82cdd.y
                     };
                  } else {
                     local20_36_m74c9b54324d82cdd = GUARD_TRUST_DESCENT && local27_47_m74c9b54324d82cdd;
                  }

                  BetterBlockPos local28_54_m74c9b54324d82cdd = local24_40_m74c9b54324d82cdd.get(local25_41_m74c9b54324d82cdd).getDest();
                  if (local25_41_m74c9b54324d82cdd + 1 < local24_40_m74c9b54324d82cdd.size()) {
                     BetterBlockPos local29_55_m74c9b54324d82cdd = local24_40_m74c9b54324d82cdd.get(local25_41_m74c9b54324d82cdd + 1).getDest();
                     local18_34_m74c9b54324d82cdd = new double[]{
                        local28_54_m74c9b54324d82cdd.x + 0.5,
                        local28_54_m74c9b54324d82cdd.z + 0.5,
                        local29_55_m74c9b54324d82cdd.x + 0.5,
                        local29_55_m74c9b54324d82cdd.z + 0.5
                     };
                  } else {
                     local18_34_m74c9b54324d82cdd = new double[]{local28_54_m74c9b54324d82cdd.x + 0.5, local28_54_m74c9b54324d82cdd.z + 0.5};
                  }

                  int local29_59_m74c9b54324d82cdd = Math.min(local24_40_m74c9b54324d82cdd.size(), local25_41_m74c9b54324d82cdd + 2)
                     - local25_41_m74c9b54324d82cdd;
                  int[][] local30_60_m74c9b54324d82cdd = new int[local29_59_m74c9b54324d82cdd][];
                  int[][] local31_61_m74c9b54324d82cdd = new int[local29_59_m74c9b54324d82cdd][];

                  for (int local32_62_m74c9b54324d82cdd = 0; local32_62_m74c9b54324d82cdd < local29_59_m74c9b54324d82cdd; local32_62_m74c9b54324d82cdd++) {
                     BetterBlockPos local33_63_m74c9b54324d82cdd = local24_40_m74c9b54324d82cdd.get(local25_41_m74c9b54324d82cdd + local32_62_m74c9b54324d82cdd)
                        .getSrc();
                     BetterBlockPos local34_64_m74c9b54324d82cdd = local24_40_m74c9b54324d82cdd.get(local25_41_m74c9b54324d82cdd + local32_62_m74c9b54324d82cdd)
                        .getDest();
                     local30_60_m74c9b54324d82cdd[local32_62_m74c9b54324d82cdd] = new int[]{
                        local33_63_m74c9b54324d82cdd.x, local33_63_m74c9b54324d82cdd.y, local33_63_m74c9b54324d82cdd.z
                     };
                     local31_61_m74c9b54324d82cdd[local32_62_m74c9b54324d82cdd] = new int[]{
                        local34_64_m74c9b54324d82cdd.x, local34_64_m74c9b54324d82cdd.y, local34_64_m74c9b54324d82cdd.z
                     };
                  }

                  local17_33_m74c9b54324d82cdd = MoveGeom.pathPlan(
                     local30_60_m74c9b54324d82cdd,
                     local31_61_m74c9b54324d82cdd,
                     (arg0_mfeb91d912e394e66, arg1_mfeb91d912e394e66, arg2_mfeb91d912e394e66) -> !this.ctx
                        .world()
                        .getFluidState(new BlockPos(arg0_mfeb91d912e394e66, arg1_mfeb91d912e394e66, arg2_mfeb91d912e394e66))
                        .isEmpty(),
                     3.0
                  );
               }
            }
         } catch (Throwable var35) {
         }

         if (!local19_35_m74c9b54324d82cdd && local5_4_m74c9b54324d82cdd - this.directDriveTick <= 1) {
            local17_33_m74c9b54324d82cdd = MoveGeom.directPlan(local8_12_m74c9b54324d82cdd, local16_32_m74c9b54324d82cdd, 2.0);
         }

         int local23_71_m74c9b54324d82cdd = MoveGeom.fallGuardCode(
            local8_12_m74c9b54324d82cdd,
            local4_1_m74c9b54324d82cdd.getX(),
            local4_1_m74c9b54324d82cdd.getY(),
            local4_1_m74c9b54324d82cdd.getZ(),
            local7_11_m74c9b54324d82cdd.x,
            local7_11_m74c9b54324d82cdd.z,
            this.guardYaw(local4_1_m74c9b54324d82cdd),
            arg0_m74c9b54324d82cdd,
            arg1_m74c9b54324d82cdd,
            arg2_m74c9b54324d82cdd,
            local4_1_m74c9b54324d82cdd.isSprinting(),
            local4_1_m74c9b54324d82cdd.getSpeed(),
            local16_32_m74c9b54324d82cdd,
            local17_33_m74c9b54324d82cdd,
            local18_34_m74c9b54324d82cdd,
            local11_14_m74c9b54324d82cdd,
            local13_15_m74c9b54324d82cdd,
            local20_36_m74c9b54324d82cdd,
            local21_37_m74c9b54324d82cdd
         );
         if (local23_71_m74c9b54324d82cdd >= 0) {
            boolean local24_79_m74c9b54324d82cdd = local6_7_m74c9b54324d82cdd
               ? MoveGeom.fallGuardCode(
                     local8_12_m74c9b54324d82cdd,
                     local4_1_m74c9b54324d82cdd.getX(),
                     local4_1_m74c9b54324d82cdd.getY(),
                     local4_1_m74c9b54324d82cdd.getZ(),
                     local7_11_m74c9b54324d82cdd.x,
                     local7_11_m74c9b54324d82cdd.z,
                     this.guardYaw(local4_1_m74c9b54324d82cdd),
                     arg0_m74c9b54324d82cdd,
                     arg1_m74c9b54324d82cdd,
                     arg2_m74c9b54324d82cdd,
                     false,
                     local4_1_m74c9b54324d82cdd.getSpeed() * 0.3,
                     local16_32_m74c9b54324d82cdd,
                     local17_33_m74c9b54324d82cdd,
                     local18_34_m74c9b54324d82cdd,
                     local11_14_m74c9b54324d82cdd,
                     local13_15_m74c9b54324d82cdd,
                     local20_36_m74c9b54324d82cdd,
                     local21_37_m74c9b54324d82cdd
                  )
                  > 0
               : local23_71_m74c9b54324d82cdd > 0;
            if (local24_79_m74c9b54324d82cdd) {
               this.guardSneakUntil = local5_4_m74c9b54324d82cdd + 8 + this.humanRand.nextInt(8);
            }

            if (local24_79_m74c9b54324d82cdd && local5_4_m74c9b54324d82cdd - this.fallGuardMarkTick > 20) {
               this.fallGuardMarkTick = local5_4_m74c9b54324d82cdd;
               sg.MovementTraceRecorder.markForPlayer(local4_1_m74c9b54324d82cdd, "fall guard");
               if (sg.ClientTraceLog.isEnabled()) {
                  String local25_83_m74c9b54324d82cdd = local22_38_m74c9b54324d82cdd == null
                     ? "-"
                     : local22_38_m74c9b54324d82cdd.getClass().getSimpleName().replace("Movement", "")
                        + " "
                        + local22_38_m74c9b54324d82cdd.getSrc().x
                        + ","
                        + local22_38_m74c9b54324d82cdd.getSrc().y
                        + ","
                        + local22_38_m74c9b54324d82cdd.getSrc().z
                        + ">"
                        + local22_38_m74c9b54324d82cdd.getDest().x
                        + ","
                        + local22_38_m74c9b54324d82cdd.getDest().y
                        + ","
                        + local22_38_m74c9b54324d82cdd.getDest().z;
                  sg.ClientTraceLog.log(
                     "path",
                     local4_1_m74c9b54324d82cdd.getName().getString()
                        + ": страховка края держит (код "
                        + local23_71_m74c9b54324d82cdd
                        + ", движение "
                        + local25_83_m74c9b54324d82cdd
                        + ", ноги "
                        + String.format(
                           Locale.ROOT,
                           "%.2f %.2f %.2f",
                           local4_1_m74c9b54324d82cdd.getX(),
                           local4_1_m74c9b54324d82cdd.getY(),
                           local4_1_m74c9b54324d82cdd.getZ()
                        )
                        + ")"
                  );
               }
            }

            return local24_79_m74c9b54324d82cdd ? 2 : (local6_7_m74c9b54324d82cdd ? 1 : 0);
         } else {
            if ((local20_36_m74c9b54324d82cdd || local21_37_m74c9b54324d82cdd != null)
               && local6_7_m74c9b54324d82cdd
               && local5_4_m74c9b54324d82cdd - this.guardDescentLogTick > 40) {
               this.guardDescentLogTick = local5_4_m74c9b54324d82cdd;
               sg.ClientTraceLog.log("path", local4_1_m74c9b54324d82cdd.getName().getString() + ": страховка отпускает присед — спуск по плану пути");
            }

            this.guardSneakUntil = Integer.MIN_VALUE;
            return 0;
         }
      } else {
         this.guardPrevTick = Integer.MIN_VALUE;
         return 0;
      }
   }

   public void stepTarget(int arg0_me2a0fca7f24a2c98, int arg1_me2a0fca7f24a2c98, int arg2_me2a0fca7f24a2c98, boolean arg3_me2a0fca7f24a2c98) {
      if (this.ctx.player() != null) {
         this.stepTx = arg0_me2a0fca7f24a2c98;
         this.stepTy = arg1_me2a0fca7f24a2c98;
         this.stepTz = arg2_me2a0fca7f24a2c98;
         this.stepEarly = arg3_me2a0fca7f24a2c98;
         this.stepTick = this.stampTick(this.ctx.player());
      }
   }

   @Override
   public final void setInputForceState(Input arg0_m47887b7abef55ae5, boolean arg1_m47887b7abef55ae5) {
      this.inputForceStateMap.put(arg0_m47887b7abef55ae5, arg1_m47887b7abef55ae5);
   }

   private Boolean flightJump() {
      LocalPlayer local1_1_m9d693eec98e55bd5 = this.ctx.player();
      if (local1_1_m9d693eec98e55bd5 == null || !Baritone.settings().stepJumpFlight.value || this.stampTick(local1_1_m9d693eec98e55bd5) - this.stepTick > 1) {
         return null;
      }

      if (local1_1_m9d693eec98e55bd5.onGround()
         && !local1_1_m9d693eec98e55bd5.isInWater()
         && !local1_1_m9d693eec98e55bd5.isInLava()
         && !local1_1_m9d693eec98e55bd5.isPassenger()
         && !local1_1_m9d693eec98e55bd5.isFallFlying()
         && plainJumpPhysics(local1_1_m9d693eec98e55bd5)) {
         boolean local2_8_m9d693eec98e55bd5 = CROUCH_JUMP && local1_1_m9d693eec98e55bd5.isMovingSlowly();
         boolean local3_12_m9d693eec98e55bd5 = !local2_8_m9d693eec98e55bd5
            && (this.isInputForcedDown(Input.SPRINT) || local1_1_m9d693eec98e55bd5.isSprinting());
         int local4_21_m9d693eec98e55bd5 = (this.isInputForcedDown(Input.MOVE_FORWARD) ? 1 : 0)
            | (local3_12_m9d693eec98e55bd5 ? 8 : 0)
            | (this.isInputForcedDown(Input.MOVE_LEFT) ? 2 : 0)
            | (this.isInputForcedDown(Input.MOVE_RIGHT) ? 4 : 0);
         Vec3 local5_22_m9d693eec98e55bd5 = local1_1_m9d693eec98e55bd5.getDeltaMovement();
         float local6_23_m9d693eec98e55bd5 = this.baritone.getLookBehavior().steerYaw(local1_1_m9d693eec98e55bd5.getYRot());
         float local7_24_m9d693eec98e55bd5 = this.baritone.getLookBehavior().yawRest(local6_23_m9d693eec98e55bd5);
         double local8_25_m9d693eec98e55bd5 = walkAttr(local1_1_m9d693eec98e55bd5);
         if (local2_8_m9d693eec98e55bd5) {
            local8_25_m9d693eec98e55bd5 *= local1_1_m9d693eec98e55bd5.getAttributeValue(Attributes.SNEAKING_SPEED);
         }

         int local10_29_m9d693eec98e55bd5 = MoveGeom.stepJumpKeys(
            MovementHelper.voxels(this.ctx),
            local1_1_m9d693eec98e55bd5.getX(),
            local1_1_m9d693eec98e55bd5.getY(),
            local1_1_m9d693eec98e55bd5.getZ(),
            local5_22_m9d693eec98e55bd5.x,
            local5_22_m9d693eec98e55bd5.z,
            local6_23_m9d693eec98e55bd5,
            local7_24_m9d693eec98e55bd5,
            local8_25_m9d693eec98e55bd5,
            local4_21_m9d693eec98e55bd5,
            local1_1_m9d693eec98e55bd5.horizontalCollision && !local1_1_m9d693eec98e55bd5.minorHorizontalCollision,
            this.stepTx,
            this.stepTy,
            this.stepTz,
            this.stepEarly
         );
         if (local10_29_m9d693eec98e55bd5 < 0) {
            return false;
         }

         if (local2_8_m9d693eec98e55bd5) {
            this.setInputForceState(Input.SPRINT, false);
            local1_1_m9d693eec98e55bd5.sprintCutUrgent();
         }

         boolean local11_34_m9d693eec98e55bd5 = (local10_29_m9d693eec98e55bd5 & 8) != 0;
         if (local3_12_m9d693eec98e55bd5 && !local11_34_m9d693eec98e55bd5) {
            this.setInputForceState(Input.SPRINT, false);
            local1_1_m9d693eec98e55bd5.setSprinting(false);
            local1_1_m9d693eec98e55bd5.sprintCutUrgent();
         }

         this.flyActive = true;
         this.flyTx = this.stepTx;
         this.flyTy = this.stepTy;
         this.flyTz = this.stepTz;
         this.flyTick = this.stampTick(local1_1_m9d693eec98e55bd5);
         this.flySprint = local11_34_m9d693eec98e55bd5;
         sg.MovementTraceRecorder.markForPlayer(
            local1_1_m9d693eec98e55bd5,
            "step flight "
               + this.flyTx
               + " "
               + this.flyTy
               + " "
               + this.flyTz
               + (local11_34_m9d693eec98e55bd5 ? "" : " nosprint")
               + (this.stepEarly ? " early" : "")
         );
         return true;
      } else {
         return null;
      }
   }

   int knockAirKeys(float arg0_m20aadd550198d8c6, float arg1_m20aadd550198d8c6) {
      LocalPlayer local3_1_m20aadd550198d8c6 = this.ctx.player();
      if (local3_1_m20aadd550198d8c6 == null) {
         return -1;
      }

      int local4_3_m20aadd550198d8c6 = this.stampTick(local3_1_m20aadd550198d8c6);
      if (local3_1_m20aadd550198d8c6.onGround()) {
         this.knockGroundY = local3_1_m20aadd550198d8c6.getY();
      }

      int local5_5_m20aadd550198d8c6 = local3_1_m20aadd550198d8c6.hurtTime;
      if (local5_5_m20aadd550198d8c6 > this.knockPrevHurt) {
         this.knockTick = local4_3_m20aadd550198d8c6;
         this.knockRefY = !local3_1_m20aadd550198d8c6.onGround() && !Double.isNaN(this.knockGroundY) ? this.knockGroundY : local3_1_m20aadd550198d8c6.getY();
         this.knockPrefer = -1;
         this.knockFlying = false;
      }

      this.knockPrevHurt = local5_5_m20aadd550198d8c6;
      if (!local3_1_m20aadd550198d8c6.onGround()) {
         this.knockFlying = true;
      } else if (this.knockFlying || local4_3_m20aadd550198d8c6 - this.knockTick > 3) {
         this.knockTick = -1073741824;
      }

      if (local4_3_m20aadd550198d8c6 - this.knockTick >= 1
         && local4_3_m20aadd550198d8c6 - this.knockTick <= 40
         && !local3_1_m20aadd550198d8c6.onGround()
         && !local3_1_m20aadd550198d8c6.isInWater()
         && !local3_1_m20aadd550198d8c6.isInLava()
         && !local3_1_m20aadd550198d8c6.isFallFlying()
         && !local3_1_m20aadd550198d8c6.getAbilities().flying
         && !local3_1_m20aadd550198d8c6.isPassenger()) {
         int local6_21_m20aadd550198d8c6 = (arg0_m20aadd550198d8c6 > 0.0F ? 1 : (arg0_m20aadd550198d8c6 < 0.0F ? 64 : 0))
            | (arg1_m20aadd550198d8c6 > 0.0F ? 2 : (arg1_m20aadd550198d8c6 < 0.0F ? 4 : 0));
         Vec3 local7_22_m20aadd550198d8c6 = local3_1_m20aadd550198d8c6.getDeltaMovement();
         Baritone.TrapCells local8_23_m20aadd550198d8c6 = this.baritone.trapCellsNow();
         int local9_26_m20aadd550198d8c6 = MoveGeom.knockKeys(
            MovementHelper.voxels(this.ctx),
            local3_1_m20aadd550198d8c6.getX(),
            local3_1_m20aadd550198d8c6.getY(),
            local3_1_m20aadd550198d8c6.getZ(),
            local7_22_m20aadd550198d8c6.x,
            local7_22_m20aadd550198d8c6.y,
            local7_22_m20aadd550198d8c6.z,
            this.guardYaw(local3_1_m20aadd550198d8c6),
            local6_21_m20aadd550198d8c6,
            this.knockPrefer,
            local3_1_m20aadd550198d8c6.isSprinting(),
            this.knockRefY,
            local8_23_m20aadd550198d8c6 == null ? null : local8_23_m20aadd550198d8c6::trapped
         );
         this.knockPrefer = local9_26_m20aadd550198d8c6;
         if (local9_26_m20aadd550198d8c6 >= 0 && local4_3_m20aadd550198d8c6 - this.knockMarkTick > 10) {
            this.knockMarkTick = local4_3_m20aadd550198d8c6;
            sg.MovementTraceRecorder.markForPlayer(local3_1_m20aadd550198d8c6, "knock keys " + local6_21_m20aadd550198d8c6 + ">" + local9_26_m20aadd550198d8c6);
         }

         return local9_26_m20aadd550198d8c6;
      } else {
         return -1;
      }
   }
}

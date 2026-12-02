package baritone.behavior;

import baritone.Baritone;
import baritone.api.Settings;
import baritone.api.behavior.ILookBehavior;
import baritone.api.behavior.look.IAimProcessor;
import baritone.api.behavior.look.ITickableAimProcessor;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.RotationMoveEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.utils.HumanDrift;
import baritone.api.utils.HumanGaze;
import baritone.api.utils.HumanMotion;
import baritone.api.utils.HumanPersona;
import baritone.api.utils.HumanTurn;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Rotation;
import baritone.api.utils.input.Input;
import baritone.behavior.look.ForkableRandom;
import britva.client.bot.BotSessionManager;
import britva.client.util.rotation.CameraRotationHandler;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import sg.NeuralRotationSmoother;
import sg.MovementTraceRecorder;
import sg.BotDebugLog;

public final class LookBehavior extends Behavior implements ILookBehavior {
   private LookBehavior.Target target;
   private volatile Rotation serverRotation;
   private Rotation prevRotation;
   private final LookBehavior.AimProcessor processor;
   private final Deque<Float> smoothYawBuffer;
   private final Deque<Float> smoothPitchBuffer;
   private Float smoothedYaw;
   private Float smoothedPitch;
   private int smoothedTick = -1;
   private int tickCounter;
   private final Random humanRand = new Random();
   private final HumanMotion.Pink jitterYawNoise = new HumanMotion.Pink(0.85);
   private final HumanMotion.Pink jitterPitchNoise = new HumanMotion.Pink(0.85);
   private final sg.NeuralRotationSmoother rotator = new sg.NeuralRotationSmoother();
   private final HumanTurn turnYaw = new HumanTurn();
   private final HumanTurn turnPitch = new HumanTurn();
   private final HumanMotion.Pink turnJitter = new HumanMotion.Pink(0.7);
   private float turnGainDraw = 1.0F;
   private HumanGaze gaze;
   private HumanPersona gazePersona;
   private static final float PRECISE_FLICK_PACE = 0.85F;
   private HumanDrift drift;
   private HumanPersona driftPersona;
   private HumanGaze.Mode hintMode;
   private Vec3 hintPoint;
   private int hintTick = -1;
   private HumanGaze.Mode gazeModeNow = HumanGaze.Mode.PRECISE;
   private Vec3 gazePointNow;
   private boolean pathProfile;
   private float pathResidualYaw;
   private float pathResidualPitch;
   private static final float AIM_CONTEXT_DISTANCE = 3.0F;
   private static final float PITCH_SPEED_SCALE = 1.0F;
   private static final float YAW_SPEED_SCALE = 1.0F;
   private static final float PITCH_SMOOTH_SCALE = 1.4F;
   public static final float AIM_PACE = aimPace();
   private static final int IDLE_RESEED_TICKS = 3;
   private static final double FALL_SPEEDUP_BLOCKS = 1.0;
   private double airMaxY;
   private final Object rotationTraceLock = new Object();
   private int sentPackets;
   private float sentSumYaw;
   private float sentMaxYaw;
   private float sentMaxPitch;
   private long sentSummaryAt;
   private static final int PACKET_FLOOD_PER_SEC = 120;
   private final Map<String, Integer> packetCounts = new ConcurrentHashMap<>();
   private final AtomicInteger packetTotal = new AtomicInteger();
   private final AtomicLong packetSummaryAt = new AtomicLong();
   private volatile boolean packetFloodFlagged;
   private double driftPhase1 = Math.random() * Math.PI * 2.0;
   private double driftPhase2 = Math.random() * Math.PI * 2.0;
   private double driftPhase3 = Math.random() * Math.PI * 2.0;
   private double driftYawAccum = 0.0;
   private double driftPitchAccum = 0.0;
   private int idleTicks = 0;
   private int lastActiveTick = -1;
   private int lastSteerTick = -1073741824;
   private static final int IDLE_DRIFT_AFTER_STEER = 40;
   private Float aimYaw;
   private Float aimPending;
   private int aimPendingAt;
   private static final int TURN_DEBOUNCE_TICKS = 4;
   private static final float TURN_BIG_DEG = 60.0F;
   private float gridCarryYaw;
   private float gridCarryPitch;
   private static final int HOLD_SERVER_ROTATION_TICKS = 40;
   private Float heldYaw;
   private Float heldPitch;
   private int heldUntilTick = -1;
   private volatile boolean britvaRotationTaken;

   public float yawRest(float arg0_m7129ad81bb08e3f6) {
      return this.turnYaw.restAngle(arg0_m7129ad81bb08e3f6, true);
   }

   private float onGridPitch(float arg0_me62d38384e38946f, float arg1_me62d38384e38946f) {
      float local3_1_me62d38384e38946f = this.mouseStep();
      if (local3_1_me62d38384e38946f <= 1.0E-6F) {
         return arg1_me62d38384e38946f;
      }

      float local4_3_me62d38384e38946f = arg1_me62d38384e38946f - arg0_me62d38384e38946f + this.gridCarryPitch;
      float local5_4_me62d38384e38946f = Math.round(local4_3_me62d38384e38946f / local3_1_me62d38384e38946f) * local3_1_me62d38384e38946f;
      this.gridCarryPitch = local4_3_me62d38384e38946f - local5_4_me62d38384e38946f;
      return Mth.clamp(arg0_me62d38384e38946f + local5_4_me62d38384e38946f, -90.0F, 90.0F);
   }

   private String packetOwner() {
      try {
         Player local1_3_m1639ff59b7900773 = this.ctx == null ? null : this.ctx.player();
         return local1_3_m1639ff59b7900773 == null ? "" : local1_3_m1639ff59b7900773.getGameProfile().getName() + ": ";
      } catch (Throwable local1_7_m1639ff59b7900773) {
         return "";
      }
   }

   private static String callerTag() {
      return StackWalker.getInstance().walk(arg0_me27786c99c6b1b6f -> arg0_me27786c99c6b1b6f.skip(2L).map(arg0_m95208da085fe23c7 -> {
         String local1_1_m95208da085fe23c7 = arg0_m95208da085fe23c7.getClassName();
         return local1_1_m95208da085fe23c7.substring(local1_1_m95208da085fe23c7.lastIndexOf(46) + 1);
      }).findFirst().orElse("?"));
   }

   private boolean smoothedApplies() {
      return this.target != null
         && (this.target.mode == LookBehavior.Target.Mode.CLIENT || this.target.mode == LookBehavior.Target.Mode.SERVER)
         && this.smoothingEnabled();
   }

   private float contextSpeed() {
      double local1_1_m0af08408a4af17fe = this.ctx.player().getX() - this.ctx.player().xo;
      double local3_2_m0af08408a4af17fe = this.ctx.player().getZ() - this.ctx.player().zo;
      return (float)Math.sqrt(local1_1_m0af08408a4af17fe * local1_1_m0af08408a4af17fe + local3_2_m0af08408a4af17fe * local3_2_m0af08408a4af17fe);
   }

   @Override
   public void onWorldEvent(WorldEvent arg0_mbf56fef0a99344b9) {
      this.serverRotation = null;
      this.target = null;
      this.smoothedYaw = null;
      this.smoothedPitch = null;
      this.smoothedTick = -1;
      this.airMaxY = 0.0;
      this.heldYaw = null;
      this.heldPitch = null;
      this.heldUntilTick = -1;
      this.rotator.reset();
      this.turnYaw.reset();
      this.turnPitch.reset();
      this.pathProfile = false;
   }

   @Override
   public void gazeHint(HumanGaze.Mode arg0_ma1dc42039566bef8, Vec3 arg1_ma1dc42039566bef8) {
      this.hintMode = arg0_ma1dc42039566bef8;
      this.hintPoint = arg1_ma1dc42039566bef8;
      this.hintTick = this.tickCounter;
   }

   @Override
   public boolean rotationsSettled(float arg0_mb288172c3f9d3178) {
      if (this.ctx == null || this.ctx.player() == null) {
         return true;
      } else if (!this.smoothingEnabled()) {
         return true;
      } else {
         return !this.pathProfile
            ? this.rotator.isSettledWithin(arg0_mb288172c3f9d3178)
            : Math.abs(this.pathResidualYaw) <= arg0_mb288172c3f9d3178 && Math.abs(this.pathResidualPitch) <= arg0_mb288172c3f9d3178;
      }
   }

   private float lookSpeed() {
      if (this.ctx.player() == null) {
         return 20.0F;
      }

      double local1_2_m9f7ab5eca7d0c847 = this.airMaxY - this.ctx.player().getY();
      return local1_2_m9f7ab5eca7d0c847 > 1.0 ? 25.0F : 20.0F;
   }

   private void traceSentRotation(Rotation arg0_m4b845b7e854a52f3, Rotation arg1_m4b845b7e854a52f3) {
      if (sg.BotDebugLog.isEnabled()) {
         String local3_2_m4b845b7e854a52f3 = null;
         String local4_3_m4b845b7e854a52f3 = null;
         synchronized (this.rotationTraceLock) {
            if (arg0_m4b845b7e854a52f3 != null) {
               float local6_5_m4b845b7e854a52f3 = Math.abs(Mth.wrapDegrees(arg1_m4b845b7e854a52f3.getYaw() - arg0_m4b845b7e854a52f3.getYaw()));
               float local7_6_m4b845b7e854a52f3 = Math.abs(arg1_m4b845b7e854a52f3.getPitch() - arg0_m4b845b7e854a52f3.getPitch());
               this.sentPackets++;
               this.sentSumYaw += local6_5_m4b845b7e854a52f3;
               if (local6_5_m4b845b7e854a52f3 > this.sentMaxYaw) {
                  this.sentMaxYaw = local6_5_m4b845b7e854a52f3;
               }

               if (local7_6_m4b845b7e854a52f3 > this.sentMaxPitch) {
                  this.sentMaxPitch = local7_6_m4b845b7e854a52f3;
               }

               if (local6_5_m4b845b7e854a52f3 >= 55.0F || local7_6_m4b845b7e854a52f3 >= 55.0F) {
                  local3_2_m4b845b7e854a52f3 = String.format(
                     "СНАП на сервер: dyaw=%.1f dpitch=%.1f -> yaw=%.1f pitch=%.1f режим=%s сглаж=%s цель=%s",
                     local6_5_m4b845b7e854a52f3,
                     local7_6_m4b845b7e854a52f3,
                     arg1_m4b845b7e854a52f3.getYaw(),
                     arg1_m4b845b7e854a52f3.getPitch(),
                     this.target == null ? "нет" : this.target.mode,
                     this.smoothedApplies(),
                     this.target == null ? "нет" : this.target.rotation
                  );
               }
            }

            long local6_15_m4b845b7e854a52f3 = System.currentTimeMillis();
            if (local6_15_m4b845b7e854a52f3 - this.sentSummaryAt >= 1000L) {
               if (this.sentPackets > 0) {
                  local4_3_m4b845b7e854a52f3 = String.format(
                     "поворот/сек: пакетов=%d сумма_yaw=%.1f° макс_yaw=%.1f° макс_pitch=%.1f° режим=%s сглаж=%s",
                     this.sentPackets,
                     this.sentSumYaw,
                     this.sentMaxYaw,
                     this.sentMaxPitch,
                     this.target == null ? "нет" : this.target.mode,
                     this.smoothedApplies()
                  );
               }

               this.sentSummaryAt = local6_15_m4b845b7e854a52f3;
               this.sentPackets = 0;
               this.sentSumYaw = 0.0F;
               this.sentMaxYaw = 0.0F;
               this.sentMaxPitch = 0.0F;
            }
         }

         if (local3_2_m4b845b7e854a52f3 != null) {
            sg.BotDebugLog.log("rot", local3_2_m4b845b7e854a52f3);
         }

         if (local4_3_m4b845b7e854a52f3 != null) {
            sg.BotDebugLog.logThrottled("rot", "сводка", 1000L, local4_3_m4b845b7e854a52f3);
         }
      }
   }

   @Override
   public boolean yawSettled(float arg0_me614a6404115a61f) {
      if (this.ctx == null || this.ctx.player() == null) {
         return true;
      } else if (!this.smoothingEnabled()) {
         return true;
      } else {
         return this.pathProfile ? Math.abs(this.pathResidualYaw) <= arg0_me614a6404115a61f : this.rotator.isYawSettled(arg0_me614a6404115a61f);
      }
   }

   public float yawResidualDeg() {
      if (this.ctx != null && this.ctx.player() != null && this.smoothingEnabled()) {
         return this.pathProfile ? this.pathResidualYaw : this.rotator.getYawResidual();
      } else {
         return 0.0F;
      }
   }

   private String summarizePacketCounts() {
      StringBuilder local1_1_m36da75cf81b94512 = new StringBuilder();
      this.packetCounts
         .entrySet()
         .stream()
         .sorted((arg0_m6331a471c072967f, arg1_m6331a471c072967f) -> arg1_m6331a471c072967f.getValue() - arg0_m6331a471c072967f.getValue())
         .forEach(
            arg1_m3ec7b357aec119d3 -> local1_1_m36da75cf81b94512.append(arg1_m3ec7b357aec119d3.getKey())
               .append('=')
               .append(arg1_m3ec7b357aec119d3.getValue())
               .append(' ')
         );
      return local1_1_m36da75cf81b94512.toString().trim();
   }

   private void ensureSmoothed(float arg0_m0eae62ba3aecc69f, float arg1_m0eae62ba3aecc69f) {
      if (this.smoothedYaw == null || this.smoothedTick != this.tickCounter) {
         float local3_2_m0eae62ba3aecc69f = Baritone.settings().humanJitterDeg.value.floatValue();
         if (local3_2_m0eae62ba3aecc69f > 0.0F) {
            arg0_m0eae62ba3aecc69f += (float)(this.jitterYawNoise.next() * 0.4 * local3_2_m0eae62ba3aecc69f);
            arg1_m0eae62ba3aecc69f += (float)(this.jitterPitchNoise.next() * 0.4 * local3_2_m0eae62ba3aecc69f);
         }

         float local4_4_m0eae62ba3aecc69f = this.ctx.player().getYRot();
         float local5_5_m0eae62ba3aecc69f = this.ctx.player().getXRot();
         if (this.target != null && this.target.mode == LookBehavior.Target.Mode.SERVER && this.serverRotation != null) {
            local4_4_m0eae62ba3aecc69f = this.serverRotation.getYaw();
            local5_5_m0eae62ba3aecc69f = this.serverRotation.getPitch();
         }

         boolean local6_9_m0eae62ba3aecc69f = this.target != null && !this.target.interact && Baritone.settings().humanTurnProfile.value;
         if (local6_9_m0eae62ba3aecc69f) {
            HumanPersona local7_10_m0eae62ba3aecc69f = this.baritone.persona();
            HumanGaze.Mode local8_11_m0eae62ba3aecc69f = this.gazeModeNow;
            float local9_12_m0eae62ba3aecc69f = arg0_m0eae62ba3aecc69f;
            if (local8_11_m0eae62ba3aecc69f != HumanGaze.Mode.PRECISE && this.gazePointNow != null) {
               double local10_13_m0eae62ba3aecc69f = this.gazePointNow.x - this.ctx.player().getX();
               double local12_14_m0eae62ba3aecc69f = this.gazePointNow.z - this.ctx.player().getZ();
               if (local10_13_m0eae62ba3aecc69f * local10_13_m0eae62ba3aecc69f + local12_14_m0eae62ba3aecc69f * local12_14_m0eae62ba3aecc69f > 0.64) {
                  local9_12_m0eae62ba3aecc69f = (float)Math.toDegrees(Math.atan2(-local10_13_m0eae62ba3aecc69f, local12_14_m0eae62ba3aecc69f));
               }
            }

            float[] local10_16_m0eae62ba3aecc69f = this.gaze()
               .target(local4_4_m0eae62ba3aecc69f, local5_5_m0eae62ba3aecc69f, local9_12_m0eae62ba3aecc69f, arg1_m0eae62ba3aecc69f, local8_11_m0eae62ba3aecc69f);
            float local11_17_m0eae62ba3aecc69f = local4_4_m0eae62ba3aecc69f + Mth.wrapDegrees(local10_16_m0eae62ba3aecc69f[0] - local4_4_m0eae62ba3aecc69f);
            if (sg.MovementTraceRecorder.isRecording()) {
               sg.MovementTraceRecorder.recordGuidanceRotation(local9_12_m0eae62ba3aecc69f, local8_11_m0eae62ba3aecc69f.code());
            }

            arg0_m0eae62ba3aecc69f = local11_17_m0eae62ba3aecc69f;
            arg1_m0eae62ba3aecc69f = local10_16_m0eae62ba3aecc69f[1];
            if (local8_11_m0eae62ba3aecc69f != HumanGaze.Mode.PRECISE && !this.gaze.inSaccade()) {
               this.turnYaw.reset();
               if (local8_11_m0eae62ba3aecc69f != HumanGaze.Mode.SWIM) {
                  this.turnPitch.reset();
               }
            }

            float local12_20_m0eae62ba3aecc69f = Mth.wrapDegrees(arg0_m0eae62ba3aecc69f - local4_4_m0eae62ba3aecc69f);
            float local13_21_m0eae62ba3aecc69f = 1.0F + (float)(this.turnJitter.next() * 0.12);
            if (Math.abs(local12_20_m0eae62ba3aecc69f) > 30.0F && Math.abs(this.pathResidualYaw) < 10.0F) {
               this.turnGainDraw = 0.75F + 0.6F * this.humanRand.nextFloat();
            }

            float local14_23_m0eae62ba3aecc69f = HumanTurn.capFor(
                  local12_20_m0eae62ba3aecc69f, local7_10_m0eae62ba3aecc69f.turnGain * this.turnGainDraw, 10.0F, 35.0F
               )
               * local13_21_m0eae62ba3aecc69f;
            float local15_24_m0eae62ba3aecc69f = HumanTurn.capFor(
               arg1_m0eae62ba3aecc69f - local5_5_m0eae62ba3aecc69f, local7_10_m0eae62ba3aecc69f.turnGain * 0.6F, 5.0F, 25.0F
            );
            float local16_27_m0eae62ba3aecc69f = local7_10_m0eae62ba3aecc69f.turnTime
               / 1.5F
               * (local8_11_m0eae62ba3aecc69f == HumanGaze.Mode.PRECISE ? 0.85F : 1.0F);
            float local17_28_m0eae62ba3aecc69f = this.turnYaw
               .stepFlick(
                  local4_4_m0eae62ba3aecc69f,
                  arg0_m0eae62ba3aecc69f,
                  true,
                  local16_27_m0eae62ba3aecc69f,
                  this.humanRand,
                  local14_23_m0eae62ba3aecc69f,
                  local7_10_m0eae62ba3aecc69f.turnTime
               );
            boolean local18_29_m0eae62ba3aecc69f = this.turnYaw.flicking();
            float local19_30_m0eae62ba3aecc69f = Mth.wrapDegrees(local17_28_m0eae62ba3aecc69f - local4_4_m0eae62ba3aecc69f);
            if (!local18_29_m0eae62ba3aecc69f && Math.abs(local19_30_m0eae62ba3aecc69f) > 2.0F) {
               float local20_31_m0eae62ba3aecc69f = (float)Math.max(0.6, Math.min(1.4, 1.0 + this.humanRand.nextGaussian() * 0.18));
               float local21_32_m0eae62ba3aecc69f = local19_30_m0eae62ba3aecc69f * local20_31_m0eae62ba3aecc69f;
               if (Math.abs(local21_32_m0eae62ba3aecc69f) > Math.abs(local12_20_m0eae62ba3aecc69f)) {
                  local21_32_m0eae62ba3aecc69f = local12_20_m0eae62ba3aecc69f;
               }

               local17_28_m0eae62ba3aecc69f = local4_4_m0eae62ba3aecc69f + local21_32_m0eae62ba3aecc69f;
            }

            float local20_35_m0eae62ba3aecc69f = this.turnYaw.flickFraction();
            float local21_36_m0eae62ba3aecc69f;
            if (local20_35_m0eae62ba3aecc69f >= 0.0F) {
               local21_36_m0eae62ba3aecc69f = local5_5_m0eae62ba3aecc69f + (arg1_m0eae62ba3aecc69f - local5_5_m0eae62ba3aecc69f) * local20_35_m0eae62ba3aecc69f;
               this.turnPitch.reset();
            } else {
               local21_36_m0eae62ba3aecc69f = this.turnPitch
                  .step(local5_5_m0eae62ba3aecc69f, arg1_m0eae62ba3aecc69f, false, local15_24_m0eae62ba3aecc69f, local7_10_m0eae62ba3aecc69f.turnTime * 0.7F);
            }

            if (local8_11_m0eae62ba3aecc69f != HumanGaze.Mode.PRECISE && !this.gaze.inSaccade()) {
               float[] local22_39_m0eae62ba3aecc69f = this.drift().step();
               local17_28_m0eae62ba3aecc69f += local22_39_m0eae62ba3aecc69f[0];
               if (local8_11_m0eae62ba3aecc69f != HumanGaze.Mode.SWIM) {
                  local21_36_m0eae62ba3aecc69f += local22_39_m0eae62ba3aecc69f[1];
               }
            }

            local21_36_m0eae62ba3aecc69f = Mth.clamp(local21_36_m0eae62ba3aecc69f, -90.0F, 90.0F);
            this.smoothedYaw = local17_28_m0eae62ba3aecc69f;
            this.smoothedPitch = local21_36_m0eae62ba3aecc69f;
            this.pathResidualYaw = Mth.wrapDegrees(arg0_m0eae62ba3aecc69f - local17_28_m0eae62ba3aecc69f);
            this.pathResidualPitch = arg1_m0eae62ba3aecc69f - local21_36_m0eae62ba3aecc69f;
            this.pathProfile = true;
            this.rotator.invalidate();
         } else {
            if (this.gaze != null) {
               this.gaze.reset();
            }

            this.rotator
               .update(
                  arg0_m0eae62ba3aecc69f,
                  arg1_m0eae62ba3aecc69f,
                  local4_4_m0eae62ba3aecc69f,
                  local5_5_m0eae62ba3aecc69f,
                  3.0F,
                  this.contextSpeed(),
                  this.lookSpeed()
               );
            this.smoothedYaw = this.rotator.getYaw();
            this.smoothedPitch = this.rotator.getPitch();
            this.pathProfile = false;
            this.turnYaw.reset();
            this.turnPitch.reset();
         }

         this.smoothedTick = this.tickCounter;
      }
   }

   private static float aimPace() {
      try {
         float local0_1_maeed0ae07e0fe248 = Float.parseFloat(System.getProperty("head.aimPace", "1.5"));
         return Float.isFinite(local0_1_maeed0ae07e0fe248) ? Math.max(0.5F, Math.min(2.5F, local0_1_maeed0ae07e0fe248)) : 1.5F;
      } catch (NumberFormatException local0_5_maeed0ae07e0fe248) {
         return 1.5F;
      }
   }

   public void britvaTakeRotation(boolean arg0_md4b0cf084092bf3e) {
      this.britvaRotationTaken = arg0_md4b0cf084092bf3e;
   }

   private boolean applyHeldRotation() {
      if (!Baritone.settings().freeLook.value || !this.smoothingEnabled()) {
         return false;
      }

      if (this.britvaRotationTaken) {
         return false;
      }

      boolean local1_4_m3beb3ce1bd4e4506;
      try {
         local1_4_m3beb3ce1bd4e4506 = BotSessionManager.getInstance().isContextSwapped();
      } catch (Throwable local2_6_m3beb3ce1bd4e4506) {
         local1_4_m3beb3ce1bd4e4506 = false;
      }

      Float local2_8_m3beb3ce1bd4e4506 = this.heldYaw;
      Float local3_9_m3beb3ce1bd4e4506 = this.heldPitch;
      boolean local4_13_m3beb3ce1bd4e4506 = local2_8_m3beb3ce1bd4e4506 == null || this.tickCounter > this.heldUntilTick;
      if (local4_13_m3beb3ce1bd4e4506) {
         if (!local1_4_m3beb3ce1bd4e4506) {
            return false;
         }

         if (local2_8_m3beb3ce1bd4e4506 == null) {
            if (this.serverRotation == null) {
               return false;
            }

            local2_8_m3beb3ce1bd4e4506 = this.serverRotation.getYaw();
            local3_9_m3beb3ce1bd4e4506 = this.serverRotation.getPitch();
         }
      }

      this.prevRotation = new Rotation(this.ctx.player().getYRot(), this.ctx.player().getXRot());
      this.ctx.player().setYRot(local2_8_m3beb3ce1bd4e4506);
      this.ctx.player().setXRot(local3_9_m3beb3ce1bd4e4506);
      return true;
   }

   @Override
   public void onTick(TickEvent arg0_m34bda061aac4561a) {
      if (arg0_m34bda061aac4561a.getType() == TickEvent.Type.IN) {
         this.processor.tick();
         this.tickCounter++;
         this.trackFall();
         if (this.tickCounter - this.lastActiveTick >= 3) {
            this.rotator.invalidate();
            this.turnYaw.reset();
            this.turnPitch.reset();
            if (this.gaze != null) {
               this.gaze.reset();
            }
         }

         this.applyIdleDrift();
      }
   }

   public Optional<Rotation> getEffectiveRotation() {
      return Baritone.settings().freeLook.value ? Optional.ofNullable(this.serverRotation) : Optional.empty();
   }

   private void tracePacketVolume(Packet<?> arg0_m307bc85bf92ca69d) {
      if (sg.BotDebugLog.isEnabled()) {
         String local2_2_m307bc85bf92ca69d = arg0_m307bc85bf92ca69d.getClass().getSimpleName();
         this.packetCounts
            .merge(local2_2_m307bc85bf92ca69d.isEmpty() ? arg0_m307bc85bf92ca69d.getClass().getName() : local2_2_m307bc85bf92ca69d, 1, Integer::sum);
         int local3_5_m307bc85bf92ca69d = this.packetTotal.incrementAndGet();
         long local4_6_m307bc85bf92ca69d = System.currentTimeMillis();
         long local6_7_m307bc85bf92ca69d = this.packetSummaryAt.get();
         long local8_8_m307bc85bf92ca69d = local4_6_m307bc85bf92ca69d - local6_7_m307bc85bf92ca69d;
         if (local3_5_m307bc85bf92ca69d >= 120 && !this.packetFloodFlagged && local8_8_m307bc85bf92ca69d < 1000L) {
            this.packetFloodFlagged = true;
            sg.BotDebugLog.log(
               "pkt", this.packetOwner() + "ФЛУД: " + local3_5_m307bc85bf92ca69d + " исходящих пакетов меньше чем за секунду — " + this.summarizePacketCounts()
            );
         }

         if (local8_8_m307bc85bf92ca69d >= 1000L && this.packetSummaryAt.compareAndSet(local6_7_m307bc85bf92ca69d, local4_6_m307bc85bf92ca69d)) {
            if (local3_5_m307bc85bf92ca69d > 0) {
               sg.BotDebugLog.log("pkt", this.packetOwner() + "исходящие пакеты/сек: всего=" + local3_5_m307bc85bf92ca69d + " " + this.summarizePacketCounts());
            }

            this.packetTotal.set(0);
            this.packetFloodFlagged = false;
            this.packetCounts.clear();
         }
      }
   }

   private HumanDrift drift() {
      HumanPersona local1_1_ma23f2fb9f9fac2b8 = this.baritone.persona();
      if (this.drift == null || this.driftPersona != local1_1_ma23f2fb9f9fac2b8) {
         this.drift = new HumanDrift(
            this.humanRand.nextLong(), local1_1_ma23f2fb9f9fac2b8.driftYaw, local1_1_ma23f2fb9f9fac2b8.driftPitch, local1_1_ma23f2fb9f9fac2b8.driftTau
         );
         this.driftPersona = local1_1_ma23f2fb9f9fac2b8;
      }

      return this.drift;
   }

   @Override
   public void onPlayerRotationMove(RotationMoveEvent arg0_m2015ffa56e1bbb38) {
      if (this.target != null) {
         Rotation local2_1_m2015ffa56e1bbb38 = this.processor.peekRotation(this.target.rotation);
         if (this.smoothedApplies()) {
            this.ensureSmoothed(this.target.rotation.getYaw(), local2_1_m2015ffa56e1bbb38.getPitch());
            arg0_m2015ffa56e1bbb38.setYaw(this.smoothedYaw);
            arg0_m2015ffa56e1bbb38.setPitch(this.smoothedPitch);
         } else {
            arg0_m2015ffa56e1bbb38.setYaw(local2_1_m2015ffa56e1bbb38.getYaw());
            arg0_m2015ffa56e1bbb38.setPitch(local2_1_m2015ffa56e1bbb38.getPitch());
         }
      }
   }

   private void trackFall() {
      if (this.ctx.player() != null) {
         if (this.ctx.player().onGround()) {
            this.airMaxY = this.ctx.player().getY();
         } else {
            this.airMaxY = Math.max(this.airMaxY, this.ctx.player().getY());
         }
      }
   }

   @Override
   public void onSendPacket(PacketEvent arg0_m8fb776db83d2c876) {
      if (arg0_m8fb776db83d2c876.getState() == EventState.PRE) {
         this.tracePacketVolume(arg0_m8fb776db83d2c876.getPacket());
         if (arg0_m8fb776db83d2c876.getPacket() instanceof ServerboundMovePlayerPacket) {
            ServerboundMovePlayerPacket local2_3_m8fb776db83d2c876 = (ServerboundMovePlayerPacket)arg0_m8fb776db83d2c876.getPacket();
            if (local2_3_m8fb776db83d2c876 instanceof ServerboundMovePlayerPacket.Rot
               || local2_3_m8fb776db83d2c876 instanceof ServerboundMovePlayerPacket.PosRot) {
               Rotation local3_5_m8fb776db83d2c876 = new Rotation(local2_3_m8fb776db83d2c876.getYRot(0.0F), local2_3_m8fb776db83d2c876.getXRot(0.0F));
               Rotation local4_7_m8fb776db83d2c876;
               synchronized (this.rotationTraceLock) {
                  local4_7_m8fb776db83d2c876 = this.serverRotation;
                  this.serverRotation = local3_5_m8fb776db83d2c876;
               }

               this.traceSentRotation(local4_7_m8fb776db83d2c876, local3_5_m8fb776db83d2c876);
            }
         }
      }
   }

   private HumanGaze.Mode gazeMode() {
      HumanGaze.Mode local1_1_m3ea05d98be146617 = this.hintMode;
      boolean local2_4_m3ea05d98be146617 = local1_1_m3ea05d98be146617 != null && this.tickCounter - this.hintTick <= 1;
      this.hintMode = null;
      if (!local2_4_m3ea05d98be146617) {
         this.gazePointNow = null;
         return HumanGaze.Mode.PRECISE;
      } else {
         this.gazePointNow = this.hintPoint;
         this.hintPoint = null;
         if (local1_1_m3ea05d98be146617 != HumanGaze.Mode.FREE) {
            return local1_1_m3ea05d98be146617;
         } else {
            return this.contextSpeed() < 0.03F
                  && !this.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_FORWARD)
                  && !this.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_LEFT)
                  && !this.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_RIGHT)
                  && !this.baritone.getInputOverrideHandler().isInputForcedDown(Input.MOVE_BACK)
               ? HumanGaze.Mode.STAND
               : local1_1_m3ea05d98be146617;
         }
      }
   }

   private HumanGaze gaze() {
      HumanPersona local1_1_m400b48da3e46d27b = this.baritone.persona();
      if (this.gaze == null) {
         this.gaze = new HumanGaze(this.humanRand.nextLong(), local1_1_m400b48da3e46d27b.gazeHabits());
         this.gazePersona = local1_1_m400b48da3e46d27b;
      } else if (this.gazePersona != local1_1_m400b48da3e46d27b) {
         this.gaze.habits(local1_1_m400b48da3e46d27b.gazeHabits());
         this.gazePersona = local1_1_m400b48da3e46d27b;
      }

      return this.gaze;
   }

   @Override
   public IAimProcessor getAimProcessor() {
      return this.processor;
   }

   private Rotation debounceTurn(Rotation arg0_m52b97cf5810208ac, boolean arg1_m52b97cf5810208ac) {
      if (arg1_m52b97cf5810208ac || !this.smoothingEnabled() || this.ctx == null || this.ctx.player() == null) {
         this.aimYaw = arg0_m52b97cf5810208ac.getYaw();
         this.aimPending = null;
         return arg0_m52b97cf5810208ac;
      }

      if (this.aimYaw == null) {
         this.aimYaw = arg0_m52b97cf5810208ac.getYaw();
         return arg0_m52b97cf5810208ac;
      }

      if (Math.abs(Mth.wrapDegrees(arg0_m52b97cf5810208ac.getYaw() - this.aimYaw)) <= 60.0F) {
         this.aimYaw = arg0_m52b97cf5810208ac.getYaw();
         this.aimPending = null;
         return arg0_m52b97cf5810208ac;
      }

      if (this.aimPending != null && !(Math.abs(Mth.wrapDegrees(arg0_m52b97cf5810208ac.getYaw() - this.aimPending)) > 60.0F)) {
         this.aimPending = arg0_m52b97cf5810208ac.getYaw();
         if (this.tickCounter - this.aimPendingAt < 4) {
            return new Rotation(this.aimYaw, arg0_m52b97cf5810208ac.getPitch());
         }

         this.aimYaw = arg0_m52b97cf5810208ac.getYaw();
         this.aimPending = null;
         return arg0_m52b97cf5810208ac;
      } else {
         this.aimPending = arg0_m52b97cf5810208ac.getYaw();
         this.aimPendingAt = this.tickCounter;
         return new Rotation(this.aimYaw, arg0_m52b97cf5810208ac.getPitch());
      }
   }

   private float mouseStep() {
      double local1_1_mc76e6f5b5b922287 = this.ctx.minecraft().options.sensitivity().get() * 0.6 + 0.2;
      return (float)(local1_1_mc76e6f5b5b922287 * local1_1_mc76e6f5b5b922287 * local1_1_mc76e6f5b5b922287 * 8.0) * 0.15F;
   }

   private boolean smoothingEnabled() {
      boolean local1_3_m6088c3f2dbfa4f11 = this.ctx.player().isFallFlying() ? Baritone.settings().elytraSmoothLook.value : Baritone.settings().smoothLook.value;
      if (!local1_3_m6088c3f2dbfa4f11) {
         return false;
      }

      double local2_5_m6088c3f2dbfa4f11 = Baritone.settings().smoothLookSpeed.value;
      return local2_5_m6088c3f2dbfa4f11 > 0.0 && local2_5_m6088c3f2dbfa4f11 < 1.0;
   }

   public float steerYaw(float arg0_m340f7db5876b5246) {
      if (this.target == null) {
         return arg0_m340f7db5876b5246;
      } else {
         return this.smoothedApplies() && this.smoothedTick == this.tickCounter ? this.smoothedYaw : this.target.rotation.getYaw();
      }
   }

   private float onGridYaw(float arg0_m3b2453c326cec240, float arg1_m3b2453c326cec240) {
      float local3_1_m3b2453c326cec240 = this.mouseStep();
      if (local3_1_m3b2453c326cec240 <= 1.0E-6F) {
         return arg1_m3b2453c326cec240;
      }

      float local4_3_m3b2453c326cec240 = arg1_m3b2453c326cec240 - arg0_m3b2453c326cec240 + this.gridCarryYaw;
      float local5_4_m3b2453c326cec240 = Math.round(local4_3_m3b2453c326cec240 / local3_1_m3b2453c326cec240) * local3_1_m3b2453c326cec240;
      this.gridCarryYaw = local4_3_m3b2453c326cec240 - local5_4_m3b2453c326cec240;
      return arg0_m3b2453c326cec240 + local5_4_m3b2453c326cec240;
   }

   public void moduleRotation(float arg0_maf66860edb93ece5, float arg1_maf66860edb93ece5) {
      if (this.ctx.player() != null) {
         if (Baritone.settings().freeLook.value && this.prevRotation == null && !this.britvaRotationTaken) {
            this.prevRotation = new Rotation(this.ctx.player().getYRot(), this.ctx.player().getXRot());
         }

         this.ctx.player().setYRot(arg0_maf66860edb93ece5);
         this.ctx.player().setXRot(arg1_maf66860edb93ece5);
         this.heldYaw = arg0_maf66860edb93ece5;
         this.heldPitch = arg1_maf66860edb93ece5;
         this.heldUntilTick = this.tickCounter + this.nextHoldTicks();
      }
   }

   public LookBehavior(Baritone arg0_mea35b72b603456eb) {
      super(arg0_mea35b72b603456eb);
      this.processor = new LookBehavior.AimProcessor(arg0_mea35b72b603456eb.getPlayerContext());
      this.smoothYawBuffer = new ArrayDeque<>();
      this.smoothPitchBuffer = new ArrayDeque<>();
      this.rotator.setPitchScales(1.0F * AIM_PACE, 1.4F);
      this.rotator.setYawSpeedScale(1.0F * AIM_PACE);
   }

   @Override
   public void onPlayerUpdate(PlayerUpdateEvent arg0_m3ae083ed68e64581) {
      if (this.britvaRotationTaken && this.target == null) {
         this.prevRotation = null;
      } else if (this.target == null) {
         switch (arg0_m3ae083ed68e64581.getState()) {
            case PRE:
               this.applyHeldRotation();
               break;
            case POST:
               if (this.prevRotation != null) {
                  this.ctx.player().setYRot(this.prevRotation.getYaw());
                  this.ctx.player().setXRot(this.prevRotation.getPitch());
                  this.prevRotation = null;
               }
         }
      } else {
         switch (arg0_m3ae083ed68e64581.getState()) {
            case PRE:
               if (this.target.mode == LookBehavior.Target.Mode.NONE) {
                  return;
               }

               this.prevRotation = new Rotation(this.ctx.player().getYRot(), this.ctx.player().getXRot());
               this.lastActiveTick = this.tickCounter;
               this.lastSteerTick = this.tickCounter;
               this.gazeModeNow = this.gazeMode();
               if (sg.MovementTraceRecorder.isRecording()) {
                  sg.MovementTraceRecorder.recordTargetRotation(this.target.rotation.getYaw(), this.target.rotation.getPitch(), this.target.source);
               }

               Rotation local2_9_m3ae083ed68e64581 = this.processor.peekRotation(this.target.rotation);
               sg.BotDebugLog.logChanged(
                  "look",
                  "режим",
                  "режим поворота="
                     + this.target.mode
                     + " сглаживание="
                     + this.smoothedApplies()
                     + " freeLook="
                     + Baritone.settings().freeLook.value
                     + " blockFreeLook="
                     + Baritone.settings().blockFreeLook.value
                     + " smoothLook="
                     + Baritone.settings().smoothLook.value
                     + " smoothLookSpeed="
                     + Baritone.settings().smoothLookSpeed.value
               );
               if (this.smoothedApplies()) {
                  this.ensureSmoothed(this.target.rotation.getYaw(), this.target.rotation.getPitch());
                  this.ctx.player().setYRot(this.onGridYaw(this.ctx.player().getYRot(), this.smoothedYaw));
                  this.ctx.player().setXRot(this.onGridPitch(this.ctx.player().getXRot(), this.smoothedPitch));
               } else {
                  this.ctx.player().setYRot(local2_9_m3ae083ed68e64581.getYaw());
                  this.ctx.player().setXRot(local2_9_m3ae083ed68e64581.getPitch());
               }

               this.heldYaw = this.ctx.player().getYRot();
               this.heldPitch = this.ctx.player().getXRot();
               this.heldUntilTick = this.tickCounter + this.nextHoldTicks();
               break;
            case POST:
               if (this.prevRotation != null) {
                  this.smoothYawBuffer.addLast(this.target.rotation.getYaw());

                  while (this.smoothYawBuffer.size() > Baritone.settings().smoothLookTicks.value) {
                     this.smoothYawBuffer.removeFirst();
                  }

                  this.smoothPitchBuffer.addLast(this.target.rotation.getPitch());

                  while (this.smoothPitchBuffer.size() > Baritone.settings().smoothLookTicks.value) {
                     this.smoothPitchBuffer.removeFirst();
                  }

                  if (this.target.mode == LookBehavior.Target.Mode.SERVER) {
                     this.ctx.player().setYRot(this.prevRotation.getYaw());
                     this.ctx.player().setXRot(this.prevRotation.getPitch());
                  } else if ((this.target.mode != LookBehavior.Target.Mode.CLIENT || !this.smoothingEnabled())
                     && this.ctx.player().isFallFlying() ? Baritone.settings().elytraSmoothLook.value : Baritone.settings().smoothLook.value) {
                     this.ctx
                        .player()
                        .setYRot(
                           (float)this.smoothYawBuffer
                              .stream()
                              .mapToDouble(arg0_m1de08deead8b61be -> arg0_m1de08deead8b61be.floatValue())
                              .average()
                              .orElse(this.prevRotation.getYaw())
                        );
                     if (this.ctx.player().isFallFlying()) {
                        this.ctx
                           .player()
                           .setXRot(
                              (float)this.smoothPitchBuffer
                                 .stream()
                                 .mapToDouble(arg0_m9f6dce1dce3b34b0 -> arg0_m9f6dce1dce3b34b0.floatValue())
                                 .average()
                                 .orElse(this.prevRotation.getPitch())
                           );
                     }
                  }

                  this.prevRotation = null;
               }

               this.target = null;
         }
      }
   }

   private void applyIdleDrift() {
      if (this.ctx.player() != null) {
         if (Baritone.settings().smoothLook.value) {
            if (CameraRotationHandler.hasOwners()) {
               this.idleTicks = 0;
            } else {
               boolean local1_4_m6dc1dbe0fb2470ec;
               try {
                  local1_4_m6dc1dbe0fb2470ec = this.baritone.getPathingControlManager().mostRecentInControl().isPresent();
               } catch (Throwable local2_6_m6dc1dbe0fb2470ec) {
                  local1_4_m6dc1dbe0fb2470ec = false;
               }

               if (local1_4_m6dc1dbe0fb2470ec && this.tickCounter - this.lastSteerTick <= 40) {
                  boolean local2_12_m6dc1dbe0fb2470ec = this.tickCounter - this.lastActiveTick < 3;
                  if (local2_12_m6dc1dbe0fb2470ec) {
                     this.idleTicks = 0;
                  } else {
                     this.idleTicks++;
                     if (this.idleTicks >= 4) {
                        double local3_15_m6dc1dbe0fb2470ec = this.tickCounter;
                        double local5_16_m6dc1dbe0fb2470ec = Math.sin(local3_15_m6dc1dbe0fb2470ec / 47.0 + this.driftPhase1) * 0.26
                           + Math.sin(local3_15_m6dc1dbe0fb2470ec / 83.0 + this.driftPhase2) * 0.15
                           + Math.sin(local3_15_m6dc1dbe0fb2470ec / 131.0 + this.driftPhase3) * 0.1;
                        double local7_17_m6dc1dbe0fb2470ec = Math.sin(local3_15_m6dc1dbe0fb2470ec / 59.0 + this.driftPhase2) * 0.18
                           + Math.sin(local3_15_m6dc1dbe0fb2470ec / 97.0 + this.driftPhase3) * 0.1;
                        this.driftYawAccum = this.driftYawAccum + this.humanRand.nextGaussian() * 0.04;
                        this.driftPitchAccum = this.driftPitchAccum + this.humanRand.nextGaussian() * 0.03;
                        this.driftYawAccum *= 0.96;
                        this.driftPitchAccum *= 0.96;
                        double local9_18_m6dc1dbe0fb2470ec = 0.0;
                        double local11_19_m6dc1dbe0fb2470ec = 0.0;
                        if (this.humanRand.nextInt(30) == 0) {
                           local9_18_m6dc1dbe0fb2470ec = this.humanRand.nextGaussian() * 0.9;
                           local11_19_m6dc1dbe0fb2470ec = this.humanRand.nextGaussian() * 0.5;
                        }

                        float local13_21_m6dc1dbe0fb2470ec = (float)(local5_16_m6dc1dbe0fb2470ec + this.driftYawAccum + local9_18_m6dc1dbe0fb2470ec);
                        float local14_22_m6dc1dbe0fb2470ec = (float)(local7_17_m6dc1dbe0fb2470ec + this.driftPitchAccum + local11_19_m6dc1dbe0fb2470ec);
                        this.ctx.player().setYRot(this.onGridYaw(this.ctx.player().getYRot(), this.ctx.player().getYRot() + local13_21_m6dc1dbe0fb2470ec));
                        this.ctx.player().setXRot(this.onGridPitch(this.ctx.player().getXRot(), this.ctx.player().getXRot() + local14_22_m6dc1dbe0fb2470ec));
                     }
                  }
               } else {
                  this.idleTicks = 0;
               }
            }
         }
      }
   }

   @Override
   public void updateTarget(Rotation arg0_m87a41bd9359c23d9, boolean arg1_m87a41bd9359c23d9) {
      arg0_m87a41bd9359c23d9 = this.debounceTurn(arg0_m87a41bd9359c23d9, arg1_m87a41bd9359c23d9);
      this.target = new LookBehavior.Target(
         arg0_m87a41bd9359c23d9,
         LookBehavior.Target.Mode.resolve(this.ctx, arg1_m87a41bd9359c23d9),
         arg1_m87a41bd9359c23d9,
         sg.MovementTraceRecorder.isRecording() ? callerTag() : ""
      );
   }

   public void pig() {
      if (this.target != null) {
         Rotation local1_1_mff18cff49bbab066 = this.processor.peekRotation(this.target.rotation);
         this.ctx.player().setYRot(local1_1_mff18cff49bbab066.getYaw());
      }
   }

   private int nextHoldTicks() {
      return 20 + this.humanRand.nextInt(51);
   }

   private abstract static class AbstractAimProcessor implements ITickableAimProcessor {
      protected final IPlayerContext ctx;
      private final ForkableRandom rand;
      private double randomYawOffset;
      private double randomPitchOffset;

      @Override
      public final Rotation peekRotation(Rotation arg0_m770afdd4d1835287) {
         Rotation local2_1_m770afdd4d1835287 = this.getPrevRotation();
         float local3_2_m770afdd4d1835287 = arg0_m770afdd4d1835287.getYaw();
         float local4_3_m770afdd4d1835287 = arg0_m770afdd4d1835287.getPitch();
         if (local4_3_m770afdd4d1835287 == local2_1_m770afdd4d1835287.getPitch()) {
            local4_3_m770afdd4d1835287 = this.nudgeToLevel(local4_3_m770afdd4d1835287);
         }

         local3_2_m770afdd4d1835287 = (float)(local3_2_m770afdd4d1835287 + this.randomYawOffset);
         local4_3_m770afdd4d1835287 = (float)(local4_3_m770afdd4d1835287 + this.randomPitchOffset);
         return new Rotation(
               this.calculateMouseMove(local2_1_m770afdd4d1835287.getYaw(), local3_2_m770afdd4d1835287),
               this.calculateMouseMove(local2_1_m770afdd4d1835287.getPitch(), local4_3_m770afdd4d1835287)
            )
            .clamp();
      }

      private AbstractAimProcessor(LookBehavior.AbstractAimProcessor arg0_m8aecc43b56129589) {
         this.ctx = arg0_m8aecc43b56129589.ctx;
         this.rand = arg0_m8aecc43b56129589.rand.fork();
         this.randomYawOffset = arg0_m8aecc43b56129589.randomYawOffset;
         this.randomPitchOffset = arg0_m8aecc43b56129589.randomPitchOffset;
      }

      private float calculateMouseMove(float arg0_m4345bf1f14126819, float arg1_m4345bf1f14126819) {
         float local3_1_m4345bf1f14126819 = arg1_m4345bf1f14126819 - arg0_m4345bf1f14126819;
         double local4_2_m4345bf1f14126819 = this.angleToMouse(local3_1_m4345bf1f14126819);
         return arg0_m4345bf1f14126819 + this.mouseToAngle(local4_2_m4345bf1f14126819);
      }

      protected abstract Rotation getPrevRotation();

      @Override
      public final void advance(int arg0_m86c5ae79d210bd78) {
         for (int local2_1_m86c5ae79d210bd78 = 0; local2_1_m86c5ae79d210bd78 < arg0_m86c5ae79d210bd78; local2_1_m86c5ae79d210bd78++) {
            this.tick();
         }
      }

      private float nudgeToLevel(float arg0_m753a9dad9a859007) {
         if (arg0_m753a9dad9a859007 < -20.0F) {
            return arg0_m753a9dad9a859007 + 1.0F;
         } else {
            return arg0_m753a9dad9a859007 > 10.0F ? arg0_m753a9dad9a859007 - 1.0F : arg0_m753a9dad9a859007;
         }
      }

      public AbstractAimProcessor(IPlayerContext arg0_mce765801141bb835) {
         this.ctx = arg0_mce765801141bb835;
         this.rand = new ForkableRandom();
      }

      @Override
      public Rotation nextRotation(Rotation arg0_madd5937e1155de0b) {
         Rotation local2_1_madd5937e1155de0b = this.peekRotation(arg0_madd5937e1155de0b);
         this.tick();
         return local2_1_madd5937e1155de0b;
      }

      private float mouseToAngle(double arg0_m850f97123611f8df) {
         double local3_1_m850f97123611f8df = this.ctx.minecraft().options.sensitivity().get() * 0.6F + 0.2F;
         return (float)(arg0_m850f97123611f8df * local3_1_m850f97123611f8df * local3_1_m850f97123611f8df * local3_1_m850f97123611f8df * 8.0) * 0.15F;
      }

      private double angleToMouse(float arg0_mb0425b406275fb89) {
         float local2_1_mb0425b406275fb89 = this.mouseToAngle(1.0);
         return Math.round(arg0_mb0425b406275fb89 / local2_1_mb0425b406275fb89);
      }

      @Override
      public final ITickableAimProcessor fork() {
         return new LookBehavior.AbstractAimProcessor(this) {
            private Rotation prev = AbstractAimProcessor.this.getPrevRotation();

            @Override
            public Rotation nextRotation(Rotation arg0_m3ca500572135ce40) {
               return this.prev = super.nextRotation(arg0_m3ca500572135ce40);
            }

            @Override
            protected Rotation getPrevRotation() {
               return this.prev;
            }
         };
      }

      @Override
      public final void tick() {
         this.randomYawOffset = (this.rand.nextDouble() - 0.5) * Baritone.settings().randomLooking.value;
         this.randomPitchOffset = (this.rand.nextDouble() - 0.5) * Baritone.settings().randomLooking.value;
         double local1_1_me208af22fcd08649 = this.rand.nextDouble() - 0.5;
         if (Math.abs(local1_1_me208af22fcd08649) < 0.1) {
            local1_1_me208af22fcd08649 *= 4.0;
         }

         this.randomYawOffset = this.randomYawOffset + local1_1_me208af22fcd08649 * Baritone.settings().randomLooking113.value;
      }
   }

   private static final class AimProcessor extends LookBehavior.AbstractAimProcessor {
      public AimProcessor(IPlayerContext arg0_m436755d1564633af) {
         super(arg0_m436755d1564633af);
      }

      @Override
      protected Rotation getPrevRotation() {
         return this.ctx.playerRotations();
      }
   }

   private static class Target {
      public final Rotation rotation;
      public final LookBehavior.Target.Mode mode;
      public final boolean interact;
      public final String source;

      public Target(
         Rotation arg0_m237811a482e95c06, LookBehavior.Target.Mode arg1_m237811a482e95c06, boolean arg2_m237811a482e95c06, String arg3_m237811a482e95c06
      ) {
         this.rotation = arg0_m237811a482e95c06;
         this.mode = arg1_m237811a482e95c06;
         this.interact = arg2_m237811a482e95c06;
         this.source = arg3_m237811a482e95c06 == null ? "" : arg3_m237811a482e95c06;
      }

      enum Mode {
         CLIENT,
         SERVER,
         NONE;

         static LookBehavior.Target.Mode resolve(IPlayerContext arg0_m4dfdb62e51f06758, boolean arg1_m4dfdb62e51f06758) {
            Settings local2_1_m4dfdb62e51f06758 = Baritone.settings();
            boolean local3_2_m4dfdb62e51f06758 = local2_1_m4dfdb62e51f06758.antiCheatCompatibility.value;
            boolean local4_3_m4dfdb62e51f06758 = local2_1_m4dfdb62e51f06758.blockFreeLook.value;
            if (arg0_m4dfdb62e51f06758.player().isFallFlying()) {
               return local2_1_m4dfdb62e51f06758.elytraFreeLook.value ? SERVER : CLIENT;
            }

            if (local2_1_m4dfdb62e51f06758.freeLook.value) {
               if (arg1_m4dfdb62e51f06758) {
                  return local4_3_m4dfdb62e51f06758 ? SERVER : CLIENT;
               } else {
                  return local3_2_m4dfdb62e51f06758 ? SERVER : NONE;
               }
            } else {
               return CLIENT;
            }
         }
      }
   }
}

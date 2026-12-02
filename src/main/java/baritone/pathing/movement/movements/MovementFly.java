package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanMotion;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import sg.FlightDebugLog;

public class MovementFly extends Movement {
   public static final double FLY_SPEED = 0.545;
   private static final double BRAKE_RADIUS = 6.0;
   private static final double BRAKE_MIN_SPEED = 0.1;
   public static final double FLY_ONE_BLOCK_COST = 1.8348623853211008;
   public static final double FLY_VERTICAL_FACTOR = 0.9;
   private static final int RUN_MAX_NODES = 16;
   private static final int STRAIGHT_RUN_MAX_NODES = 48;
   private static final double MAX_PATH_DEVIATION = 1.5;
   private static final double HALF_WIDTH = 0.35;
   private static final double SAMPLE_STEP = 0.5;
   private static final int MAX_CORRIDOR_CHECKS = 8;
   private static final double CENTER_EPS = 0.12;
   private static final double CENTER_EPS_Y = 0.3;
   private static final double FEET_TARGET = 0.08;
   private static final double Y_ALIGN_FIRST = 0.3;
   private static final double ARRIVED_EPS = 0.05;
   private static final double FLY_LAVA_DETOUR_BLOCKS = 4.0;
   private static final double FLY_WATER_DETOUR_BLOCKS = 1.0;
   private static final double AIR_MINING_FACTOR = 5.0;
   private static final int TAKEOFF_GRACE_TICKS = 10;
   private static final int STUCK_TICKS = 25;
   private int groundedTicks;
   private double bestDist = Double.MAX_VALUE;
   private int stuckTicks;
   private Vec3 runCache;
   private final HumanMotion.Pink speedNoise = new HumanMotion.Pink(0.85);
   private final HumanMotion.Pink swayNoise = new HumanMotion.Pink(0.85);
   private final HumanMotion.Pink bobNoise = new HumanMotion.Pink(0.85);
   private final HumanMotion.Pink lookYawNoise = new HumanMotion.Pink(0.9);
   private final HumanMotion.Pink lookPitchNoise = new HumanMotion.Pink(0.9);
   private final Random pauseRand = new Random();
   private int pauseLeft;
   private int pauseCooldown;
   private static final double CORNER_BLEND = 0.9;
   private static final double CORNER_MAX_OFF = 0.15;
   private static final double STRAIGHT_CHECK_HALF = 0.45;
   private BetterBlockPos runNode;
   private boolean runInit;

   @Override
   protected boolean shouldBreak(BetterBlockPos arg0_mdfcade7cbec75362) {
      return !this.passableForFlight(arg0_mdfcade7cbec75362);
   }

   @Override
   public double calculateCost(CalculationContext arg0_mba0c50ff4d02c1aa) {
      return cost(arg0_mba0c50ff4d02c1aa, this.src.x, this.src.y, this.src.z, this.dest.x, this.dest.y, this.dest.z);
   }

   private boolean fly(MovementState arg0_mb6d56550e9390a89) {
      Vec3 local2_1_mb6d56550e9390a89 = this.ctx.player().position();
      Vec3 local3_2_mb6d56550e9390a89 = this.runCache;
      Vec3 local4_5_mb6d56550e9390a89 = local3_2_mb6d56550e9390a89 != null
         ? local3_2_mb6d56550e9390a89
         : new Vec3(this.dest.x + 0.5, this.dest.y + 0.08, this.dest.z + 0.5);
      double local5_6_mb6d56550e9390a89 = local4_5_mb6d56550e9390a89.x - local2_1_mb6d56550e9390a89.x;
      double local7_7_mb6d56550e9390a89 = local4_5_mb6d56550e9390a89.y - local2_1_mb6d56550e9390a89.y;
      double local9_8_mb6d56550e9390a89 = local4_5_mb6d56550e9390a89.z - local2_1_mb6d56550e9390a89.z;
      double local11_9_mb6d56550e9390a89 = Math.sqrt(
         local5_6_mb6d56550e9390a89 * local5_6_mb6d56550e9390a89
            + local7_7_mb6d56550e9390a89 * local7_7_mb6d56550e9390a89
            + local9_8_mb6d56550e9390a89 * local9_8_mb6d56550e9390a89
      );
      if (local11_9_mb6d56550e9390a89 < this.bestDist - 0.01) {
         this.bestDist = local11_9_mb6d56550e9390a89;
         this.stuckTicks = 0;
      } else if (++this.stuckTicks > 25) {
         if (this.baritone instanceof Baritone local13_11_mb6d56550e9390a89) {
            local13_11_mb6d56550e9390a89.markCreativeFlyStuck(this.dest);
         }

         sg.FlightDebugLog.log(
            this.ctx.player().getName().getString(),
            "движение",
            "застрял на пути к "
               + this.dest.toShortString()
               + " остаток="
               + String.format(Locale.ROOT, "%.2f", local11_9_mb6d56550e9390a89)
               + " не сближаюсь "
               + this.stuckTicks
               + " тиков — помечаю клетку непроходимой и строю в обход"
         );
         return false;
      }

      double local13_14_mb6d56550e9390a89 = Math.abs(local7_7_mb6d56550e9390a89);
      boolean local15_17_mb6d56550e9390a89 = local13_14_mb6d56550e9390a89 > 0.3 && !this.ctx.player().onGround();
      if (local15_17_mb6d56550e9390a89) {
         BetterBlockPos local16_18_mb6d56550e9390a89 = this.ctx.playerFeet();
         double local17_19_mb6d56550e9390a89 = Math.hypot(local5_6_mb6d56550e9390a89, local9_8_mb6d56550e9390a89);
         double local19_22_mb6d56550e9390a89 = local13_14_mb6d56550e9390a89 < 0.9 && local17_19_mb6d56550e9390a89 > 0.001
            ? (0.9 - local13_14_mb6d56550e9390a89) / 0.9 * 0.15
            : 0.0;
         double local21_25_mb6d56550e9390a89 = local16_18_mb6d56550e9390a89.x
            + 0.5
            + (local19_22_mb6d56550e9390a89 > 0.0 ? local5_6_mb6d56550e9390a89 / local17_19_mb6d56550e9390a89 * local19_22_mb6d56550e9390a89 : 0.0);
         double local23_28_mb6d56550e9390a89 = local16_18_mb6d56550e9390a89.z
            + 0.5
            + (local19_22_mb6d56550e9390a89 > 0.0 ? local9_8_mb6d56550e9390a89 / local17_19_mb6d56550e9390a89 * local19_22_mb6d56550e9390a89 : 0.0);
         local5_6_mb6d56550e9390a89 = local21_25_mb6d56550e9390a89 - local2_1_mb6d56550e9390a89.x;
         local9_8_mb6d56550e9390a89 = local23_28_mb6d56550e9390a89 - local2_1_mb6d56550e9390a89.z;
      }

      double local16_30_mb6d56550e9390a89 = Math.sqrt(
         local5_6_mb6d56550e9390a89 * local5_6_mb6d56550e9390a89
            + local7_7_mb6d56550e9390a89 * local7_7_mb6d56550e9390a89
            + local9_8_mb6d56550e9390a89 * local9_8_mb6d56550e9390a89
      );
      if (local16_30_mb6d56550e9390a89 < 0.05) {
         this.hover();
         return true;
      }

      double local18_34_mb6d56550e9390a89 = this.baritone instanceof Baritone ? ((Baritone)this.baritone).getCreativeFlySpeed() : 0.545;
      boolean local20_35_mb6d56550e9390a89 = false;
      if (this.baritone instanceof Baritone) {
         BlockPos local21_36_mb6d56550e9390a89 = ((Baritone)this.baritone).getCreativeFlyBrake();
         if (local21_36_mb6d56550e9390a89 != null) {
            double local22_37_mb6d56550e9390a89 = local21_36_mb6d56550e9390a89.getX() + 0.5 - local2_1_mb6d56550e9390a89.x;
            double local24_38_mb6d56550e9390a89 = local21_36_mb6d56550e9390a89.getY() - local2_1_mb6d56550e9390a89.y;
            double local26_39_mb6d56550e9390a89 = local21_36_mb6d56550e9390a89.getZ() + 0.5 - local2_1_mb6d56550e9390a89.z;
            double local28_40_mb6d56550e9390a89 = Math.sqrt(
               local22_37_mb6d56550e9390a89 * local22_37_mb6d56550e9390a89
                  + local24_38_mb6d56550e9390a89 * local24_38_mb6d56550e9390a89
                  + local26_39_mb6d56550e9390a89 * local26_39_mb6d56550e9390a89
            );
            if (local28_40_mb6d56550e9390a89 < 6.0) {
               local20_35_mb6d56550e9390a89 = true;
               local18_34_mb6d56550e9390a89 = Math.max(0.1, local18_34_mb6d56550e9390a89 * (local28_40_mb6d56550e9390a89 / 6.0));
            }
         }
      }

      boolean local21_44_mb6d56550e9390a89 = !local15_17_mb6d56550e9390a89 && !local20_35_mb6d56550e9390a89 && local16_30_mb6d56550e9390a89 > 2.0;
      if (local21_44_mb6d56550e9390a89) {
         Settings local22_45_mb6d56550e9390a89 = BaritoneAPI.getSettings();
         double local23_46_mb6d56550e9390a89 = local22_45_mb6d56550e9390a89.humanFlySpeedJitter.value;
         if (local23_46_mb6d56550e9390a89 > 0.0) {
            double local25_47_mb6d56550e9390a89 = local23_46_mb6d56550e9390a89 * Math.max(0.0, this.speedNoise.next());
            local18_34_mb6d56550e9390a89 = Math.max(0.1, local18_34_mb6d56550e9390a89 * (1.0 - Math.min(0.5, local25_47_mb6d56550e9390a89)));
         }

         double local25_49_mb6d56550e9390a89 = Math.hypot(local5_6_mb6d56550e9390a89, local9_8_mb6d56550e9390a89);
         double local27_50_mb6d56550e9390a89 = local22_45_mb6d56550e9390a89.humanFlySway.value;
         if (local27_50_mb6d56550e9390a89 > 0.0 && local25_49_mb6d56550e9390a89 > 0.001) {
            boolean local29_53_mb6d56550e9390a89 = Math.abs(local5_6_mb6d56550e9390a89) > 1.0 && Math.abs(local9_8_mb6d56550e9390a89) > 1.0;
            double local30_56_mb6d56550e9390a89 = local29_53_mb6d56550e9390a89
               ? Math.min(local27_50_mb6d56550e9390a89, 0.12)
               : Math.min(local27_50_mb6d56550e9390a89, 0.18);
            double local32_57_mb6d56550e9390a89 = local30_56_mb6d56550e9390a89 * this.swayNoise.next() / 2.5;
            double local34_58_mb6d56550e9390a89 = -local9_8_mb6d56550e9390a89 / local25_49_mb6d56550e9390a89;
            double local36_59_mb6d56550e9390a89 = local5_6_mb6d56550e9390a89 / local25_49_mb6d56550e9390a89;
            local5_6_mb6d56550e9390a89 += local34_58_mb6d56550e9390a89 * local32_57_mb6d56550e9390a89;
            local9_8_mb6d56550e9390a89 += local36_59_mb6d56550e9390a89 * local32_57_mb6d56550e9390a89;
         }

         double local29_61_mb6d56550e9390a89 = local22_45_mb6d56550e9390a89.humanFlyBob.value;
         if (local29_61_mb6d56550e9390a89 > 0.0 && Math.abs(local7_7_mb6d56550e9390a89) < 0.3 && this.passableForFlight(this.ctx.playerFeet().above(2))) {
            local7_7_mb6d56550e9390a89 += Math.min(local29_61_mb6d56550e9390a89, 0.12) * this.bobNoise.next() / 2.5;
         }

         local16_30_mb6d56550e9390a89 = Math.sqrt(
            local5_6_mb6d56550e9390a89 * local5_6_mb6d56550e9390a89
               + local7_7_mb6d56550e9390a89 * local7_7_mb6d56550e9390a89
               + local9_8_mb6d56550e9390a89 * local9_8_mb6d56550e9390a89
         );
      }

      if (local21_44_mb6d56550e9390a89) {
         if (this.pauseCooldown > 0) {
            this.pauseCooldown--;
         }

         if (this.pauseLeft == 0 && this.pauseCooldown == 0) {
            double local22_65_mb6d56550e9390a89 = BaritoneAPI.getSettings().humanFlyPauseChance.value;
            if (local22_65_mb6d56550e9390a89 > 0.0 && this.pauseRand.nextDouble() < local22_65_mb6d56550e9390a89) {
               this.pauseLeft = 3 + this.pauseRand.nextInt(8);
               this.pauseCooldown = 100;
            }
         }

         if (this.pauseLeft > 0) {
            this.pauseLeft--;
            this.stuckTicks = 0;
            this.hover();
            return true;
         }
      }

      double local22_68_mb6d56550e9390a89 = Math.min(local18_34_mb6d56550e9390a89, local16_30_mb6d56550e9390a89) / local16_30_mb6d56550e9390a89;
      this.ctx
         .player()
         .setDeltaMovement(
            local5_6_mb6d56550e9390a89 * local22_68_mb6d56550e9390a89,
            local7_7_mb6d56550e9390a89 * local22_68_mb6d56550e9390a89,
            local9_8_mb6d56550e9390a89 * local22_68_mb6d56550e9390a89
         );
      this.ctx.player().fallDistance = 0.0F;
      sg.FlightDebugLog.logRateLimited(
         "fly-move-" + this.dest,
         500L,
         this.ctx.player().getName().getString(),
         "движение",
         (local15_17_mb6d56550e9390a89 ? "набираю высоту в центре колонны" : "лечу")
            + " к "
            + (local3_2_mb6d56550e9390a89 != null ? "отрезку до " + BlockPos.containing(local3_2_mb6d56550e9390a89).toShortString() : this.dest.toShortString())
            + " остаток="
            + String.format(Locale.ROOT, "%.2f", local16_30_mb6d56550e9390a89)
            + " скорость="
            + String.format(Locale.ROOT, "%.3f", Math.min(local18_34_mb6d56550e9390a89, local16_30_mb6d56550e9390a89))
            + " dy="
            + String.format(Locale.ROOT, "%.2f", local7_7_mb6d56550e9390a89)
            + " откл="
            + String.format(
               Locale.ROOT,
               "%.2f",
               Math.hypot(this.ctx.playerFeet().x + 0.5 - local2_1_mb6d56550e9390a89.x, this.ctx.playerFeet().z + 0.5 - local2_1_mb6d56550e9390a89.z)
            )
      );
      if (Math.abs(local4_5_mb6d56550e9390a89.x - local2_1_mb6d56550e9390a89.x) > 0.1
         || Math.abs(local4_5_mb6d56550e9390a89.z - local2_1_mb6d56550e9390a89.z) > 0.1) {
         float local24_74_mb6d56550e9390a89 = RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), local4_5_mb6d56550e9390a89, this.ctx.playerRotations())
            .getYaw();
         float local25_75_mb6d56550e9390a89 = this.ctx.playerRotations().getPitch();
         double local26_76_mb6d56550e9390a89 = BaritoneAPI.getSettings().humanFlyLookWander.value;
         if (local21_44_mb6d56550e9390a89 && local26_76_mb6d56550e9390a89 > 0.0) {
            local24_74_mb6d56550e9390a89 += (float)(local26_76_mb6d56550e9390a89 * this.lookYawNoise.next() / 2.5);
            local25_75_mb6d56550e9390a89 += (float)(local26_76_mb6d56550e9390a89 * 0.4 * this.lookPitchNoise.next() / 2.5);
            if (local25_75_mb6d56550e9390a89 > 45.0F) {
               local25_75_mb6d56550e9390a89 = 45.0F;
            }

            if (local25_75_mb6d56550e9390a89 < -35.0F) {
               local25_75_mb6d56550e9390a89 = -35.0F;
            }
         }

         arg0_mb6d56550e9390a89.setTarget(new MovementState.MovementTarget(new Rotation(local24_74_mb6d56550e9390a89, local25_75_mb6d56550e9390a89), false));
      }

      return true;
   }

   public MovementFly(IBaritone arg0_m135df70b5684c05c, BetterBlockPos arg1_m135df70b5684c05c, BetterBlockPos arg2_m135df70b5684c05c) {
      super(
         arg0_m135df70b5684c05c, arg1_m135df70b5684c05c, arg2_m135df70b5684c05c, new BetterBlockPos[]{arg2_m135df70b5684c05c, arg2_m135df70b5684c05c.above()}
      );
   }

   private void hover() {
      this.ctx.player().setDeltaMovement(0.0, 0.0, 0.0);
      this.ctx.player().fallDistance = 0.0F;
   }

   private boolean straightClear(BetterBlockPos arg0_mb6a43c5c93fa8c4d, BetterBlockPos arg1_mb6a43c5c93fa8c4d) {
      int local3_3_mb6a43c5c93fa8c4d = arg1_mb6a43c5c93fa8c4d.y > arg0_mb6a43c5c93fa8c4d.y ? 1 : -1;

      for (int local4_4_mb6a43c5c93fa8c4d = arg0_mb6a43c5c93fa8c4d.y;
         local4_4_mb6a43c5c93fa8c4d != arg1_mb6a43c5c93fa8c4d.y;
         local4_4_mb6a43c5c93fa8c4d += local3_3_mb6a43c5c93fa8c4d
      ) {
         if (!this.freeColumnCell(arg0_mb6a43c5c93fa8c4d.x, local4_4_mb6a43c5c93fa8c4d + local3_3_mb6a43c5c93fa8c4d, arg0_mb6a43c5c93fa8c4d.z)) {
            return false;
         }
      }

      double local4_7_mb6a43c5c93fa8c4d = arg0_mb6a43c5c93fa8c4d.x + 0.5;
      double local6_8_mb6a43c5c93fa8c4d = arg0_mb6a43c5c93fa8c4d.z + 0.5;
      double local8_9_mb6a43c5c93fa8c4d = arg1_mb6a43c5c93fa8c4d.x + 0.5 - local4_7_mb6a43c5c93fa8c4d;
      double local10_10_mb6a43c5c93fa8c4d = arg1_mb6a43c5c93fa8c4d.z + 0.5 - local6_8_mb6a43c5c93fa8c4d;
      int local12_11_mb6a43c5c93fa8c4d = (int)Math.ceil(
         Math.sqrt(local8_9_mb6a43c5c93fa8c4d * local8_9_mb6a43c5c93fa8c4d + local10_10_mb6a43c5c93fa8c4d * local10_10_mb6a43c5c93fa8c4d) / 0.5
      );

      for (int local13_12_mb6a43c5c93fa8c4d = 1; local13_12_mb6a43c5c93fa8c4d <= local12_11_mb6a43c5c93fa8c4d; local13_12_mb6a43c5c93fa8c4d++) {
         double local14_13_mb6a43c5c93fa8c4d = (double)local13_12_mb6a43c5c93fa8c4d / local12_11_mb6a43c5c93fa8c4d;
         double local16_14_mb6a43c5c93fa8c4d = local4_7_mb6a43c5c93fa8c4d + local8_9_mb6a43c5c93fa8c4d * local14_13_mb6a43c5c93fa8c4d;
         double local18_15_mb6a43c5c93fa8c4d = local6_8_mb6a43c5c93fa8c4d + local10_10_mb6a43c5c93fa8c4d * local14_13_mb6a43c5c93fa8c4d;
         int local20_16_mb6a43c5c93fa8c4d = (int)Math.floor(local16_14_mb6a43c5c93fa8c4d - 0.45);
         int local21_17_mb6a43c5c93fa8c4d = (int)Math.floor(local16_14_mb6a43c5c93fa8c4d + 0.45);
         int local22_18_mb6a43c5c93fa8c4d = (int)Math.floor(local18_15_mb6a43c5c93fa8c4d - 0.45);
         int local23_19_mb6a43c5c93fa8c4d = (int)Math.floor(local18_15_mb6a43c5c93fa8c4d + 0.45);

         for (int local24_20_mb6a43c5c93fa8c4d = local20_16_mb6a43c5c93fa8c4d;
            local24_20_mb6a43c5c93fa8c4d <= local21_17_mb6a43c5c93fa8c4d;
            local24_20_mb6a43c5c93fa8c4d++
         ) {
            for (int local25_21_mb6a43c5c93fa8c4d = local22_18_mb6a43c5c93fa8c4d;
               local25_21_mb6a43c5c93fa8c4d <= local23_19_mb6a43c5c93fa8c4d;
               local25_21_mb6a43c5c93fa8c4d++
            ) {
               if (!this.freeColumnCell(local24_20_mb6a43c5c93fa8c4d, arg1_mb6a43c5c93fa8c4d.y, local25_21_mb6a43c5c93fa8c4d)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private boolean hugsPath(
      List<BetterBlockPos> arg0_m1152a86e77db29ef,
      int arg1_m1152a86e77db29ef,
      int arg2_m1152a86e77db29ef,
      BetterBlockPos arg3_m1152a86e77db29ef,
      BetterBlockPos arg4_m1152a86e77db29ef
   ) {
      double local6_1_m1152a86e77db29ef = arg3_m1152a86e77db29ef.x + 0.5;
      double local8_2_m1152a86e77db29ef = arg3_m1152a86e77db29ef.z + 0.5;
      double local10_3_m1152a86e77db29ef = arg4_m1152a86e77db29ef.x + 0.5 - local6_1_m1152a86e77db29ef;
      double local12_4_m1152a86e77db29ef = arg4_m1152a86e77db29ef.z + 0.5 - local8_2_m1152a86e77db29ef;
      double local14_5_m1152a86e77db29ef = local10_3_m1152a86e77db29ef * local10_3_m1152a86e77db29ef
         + local12_4_m1152a86e77db29ef * local12_4_m1152a86e77db29ef;
      if (local14_5_m1152a86e77db29ef < 1.0E-6) {
         return true;
      }

      for (int local16_7_m1152a86e77db29ef = arg1_m1152a86e77db29ef; local16_7_m1152a86e77db29ef < arg2_m1152a86e77db29ef; local16_7_m1152a86e77db29ef++) {
         BetterBlockPos local17_8_m1152a86e77db29ef = arg0_m1152a86e77db29ef.get(local16_7_m1152a86e77db29ef);
         double local18_9_m1152a86e77db29ef = local17_8_m1152a86e77db29ef.x + 0.5 - local6_1_m1152a86e77db29ef;
         double local20_10_m1152a86e77db29ef = local17_8_m1152a86e77db29ef.z + 0.5 - local8_2_m1152a86e77db29ef;
         double local22_11_m1152a86e77db29ef = Math.max(
            0.0,
            Math.min(
               1.0,
               (local18_9_m1152a86e77db29ef * local10_3_m1152a86e77db29ef + local20_10_m1152a86e77db29ef * local12_4_m1152a86e77db29ef)
                  / local14_5_m1152a86e77db29ef
            )
         );
         double local24_12_m1152a86e77db29ef = local18_9_m1152a86e77db29ef - local10_3_m1152a86e77db29ef * local22_11_m1152a86e77db29ef;
         double local26_13_m1152a86e77db29ef = local20_10_m1152a86e77db29ef - local12_4_m1152a86e77db29ef * local22_11_m1152a86e77db29ef;
         if (local24_12_m1152a86e77db29ef * local24_12_m1152a86e77db29ef + local26_13_m1152a86e77db29ef * local26_13_m1152a86e77db29ef > 2.25) {
            return false;
         }
      }

      return true;
   }

   public static double cost(
      CalculationContext arg0_m6b602cca40d06828,
      int arg1_m6b602cca40d06828,
      int arg2_m6b602cca40d06828,
      int arg3_m6b602cca40d06828,
      int arg4_m6b602cca40d06828,
      int arg5_m6b602cca40d06828,
      int arg6_m6b602cca40d06828
   ) {
      if (!arg0_m6b602cca40d06828.allowFly) {
         return 1000000.0;
      }

      if (!arg0_m6b602cca40d06828.flyStuck.isEmpty()
         && arg0_m6b602cca40d06828.flyStuck.contains(BlockPos.asLong(arg4_m6b602cca40d06828, arg5_m6b602cca40d06828, arg6_m6b602cca40d06828))) {
         return 1000000.0;
      }

      double local7_3_m6b602cca40d06828 = clearCost(arg0_m6b602cca40d06828, arg4_m6b602cca40d06828, arg5_m6b602cca40d06828, arg6_m6b602cca40d06828);
      if (local7_3_m6b602cca40d06828 >= 1000000.0) {
         return 1000000.0;
      }

      double local9_5_m6b602cca40d06828 = 1.0 / Math.max(0.05, arg0_m6b602cca40d06828.flySpeed);
      return (arg5_m6b602cca40d06828 != arg2_m6b602cca40d06828 ? local9_5_m6b602cca40d06828 * 0.9 : local9_5_m6b602cca40d06828) + local7_3_m6b602cca40d06828;
   }

   private BetterBlockPos pickRunNode(BetterBlockPos arg0_m386f9513fe461ba9) {
      IPathExecutor local2_1_m386f9513fe461ba9 = this.baritone.getPathingBehavior().getCurrent();
      if (local2_1_m386f9513fe461ba9 != null && local2_1_m386f9513fe461ba9.getPath() != null) {
         List<BetterBlockPos> local3_4_m386f9513fe461ba9 = local2_1_m386f9513fe461ba9.getPath().positions();
         int local4_5_m386f9513fe461ba9 = local2_1_m386f9513fe461ba9.getPosition() + 1;
         if (local4_5_m386f9513fe461ba9 > 0
            && local4_5_m386f9513fe461ba9 < local3_4_m386f9513fe461ba9.size()
            && local3_4_m386f9513fe461ba9.get(local4_5_m386f9513fe461ba9).equals(this.dest)) {
            if (this.straightMode()) {
               int local5_8_m386f9513fe461ba9 = Math.min(local3_4_m386f9513fe461ba9.size() - 1, local4_5_m386f9513fe461ba9 + 48);
               int local6_9_m386f9513fe461ba9 = 0;

               for (int local7_10_m386f9513fe461ba9 = local5_8_m386f9513fe461ba9;
                  local7_10_m386f9513fe461ba9 > local4_5_m386f9513fe461ba9;
                  local7_10_m386f9513fe461ba9--
               ) {
                  BetterBlockPos local8_11_m386f9513fe461ba9 = local3_4_m386f9513fe461ba9.get(local7_10_m386f9513fe461ba9);
                  if (this.hugsPath(
                     local3_4_m386f9513fe461ba9, local4_5_m386f9513fe461ba9, local7_10_m386f9513fe461ba9, arg0_m386f9513fe461ba9, local8_11_m386f9513fe461ba9
                  )) {
                     if (++local6_9_m386f9513fe461ba9 > 8) {
                        break;
                     }

                     if (this.straightClear(arg0_m386f9513fe461ba9, local8_11_m386f9513fe461ba9)) {
                        return local8_11_m386f9513fe461ba9;
                     }
                  }
               }
            }

            int local5_16_m386f9513fe461ba9 = Math.min(local3_4_m386f9513fe461ba9.size() - 1, local4_5_m386f9513fe461ba9 + 16);

            for (int local6_17_m386f9513fe461ba9 = local5_16_m386f9513fe461ba9;
               local6_17_m386f9513fe461ba9 >= local4_5_m386f9513fe461ba9;
               local6_17_m386f9513fe461ba9--
            ) {
               BetterBlockPos local7_18_m386f9513fe461ba9 = local3_4_m386f9513fe461ba9.get(local6_17_m386f9513fe461ba9);
               if ((local7_18_m386f9513fe461ba9.x == arg0_m386f9513fe461ba9.x || local7_18_m386f9513fe461ba9.z == arg0_m386f9513fe461ba9.z)
                  && this.lShapeClear(arg0_m386f9513fe461ba9, local7_18_m386f9513fe461ba9)) {
                  return local7_18_m386f9513fe461ba9;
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

   private Vec3 runLeg(BetterBlockPos arg0_m24e6222db8db7fb7, BetterBlockPos arg1_m24e6222db8db7fb7) {
      double var10001 = arg1_m24e6222db8db7fb7.y;
      Vec3 local3_1_m24e6222db8db7fb7;
      if (Math.abs(this.ctx.player().position().y - (var10001 + 0.08)) > 0.5) {
         local3_1_m24e6222db8db7fb7 = new Vec3(arg0_m24e6222db8db7fb7.x + 0.5, arg1_m24e6222db8db7fb7.y + 0.08, arg0_m24e6222db8db7fb7.z + 0.5);
      } else {
         if (arg1_m24e6222db8db7fb7.equals(this.dest)) {
            return null;
         }

         local3_1_m24e6222db8db7fb7 = new Vec3(arg1_m24e6222db8db7fb7.x + 0.5, arg1_m24e6222db8db7fb7.y + 0.08, arg1_m24e6222db8db7fb7.z + 0.5);
      }

      return local3_1_m24e6222db8db7fb7.distanceToSqr(this.ctx.player().position()) < 0.04 ? null : local3_1_m24e6222db8db7fb7;
   }

   private boolean runCorridorClear(BetterBlockPos arg0_mc517c7aa92cf17d9, BetterBlockPos arg1_mc517c7aa92cf17d9) {
      return arg1_mc517c7aa92cf17d9.x != arg0_mc517c7aa92cf17d9.x && arg1_mc517c7aa92cf17d9.z != arg0_mc517c7aa92cf17d9.z
         ? this.straightClear(arg0_mc517c7aa92cf17d9, arg1_mc517c7aa92cf17d9)
         : this.lShapeClear(arg0_mc517c7aa92cf17d9, arg1_mc517c7aa92cf17d9);
   }

   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   @Override
   public void reset() {
      super.reset();
      this.groundedTicks = 0;
      this.stuckTicks = 0;
      this.bestDist = Double.MAX_VALUE;
      this.runNode = null;
      this.runInit = false;
      this.runCache = null;
      this.pauseLeft = 0;
      this.pauseCooldown = 0;
   }

   private boolean straightMode() {
      return this.baritone instanceof Baritone && ((Baritone)this.baritone).isCreativeFlyStraight();
   }

   @Override
   public MovementState updateState(MovementState arg0_m6ef5c2d400475dab) {
      super.updateState(arg0_m6ef5c2d400475dab);
      if (this.baritone instanceof Baritone local2_1_m6ef5c2d400475dab) {
         boolean local3_4_m6ef5c2d400475dab = arg0_m6ef5c2d400475dab.getStatus() != MovementStatus.RUNNING;
         local2_1_m6ef5c2d400475dab.setCreativeFlyDigging(local3_4_m6ef5c2d400475dab);
         local2_1_m6ef5c2d400475dab.setCreativeFlyDigTarget(local3_4_m6ef5c2d400475dab ? this.dest : null);
      }

      if (arg0_m6ef5c2d400475dab.getStatus() != MovementStatus.RUNNING) {
         this.hover();
         sg.FlightDebugLog.logRateLimited(
            "fly-break-" + this.dest,
            500L,
            this.ctx.player().getName().getString(),
            "копка",
            "прорубаю проход к "
               + this.dest.toShortString()
               + " ноги="
               + this.ctx.world().getBlockState(this.dest).getBlock()
               + " голова="
               + this.ctx.world().getBlockState(this.dest.above()).getBlock()
               + " прицел="
               + (this.ctx.isLookingAt(this.dest) || this.ctx.isLookingAt(this.dest.above()))
               + " врук="
               + this.ctx.player().getMainHandItem().getItem()
         );
         return arg0_m6ef5c2d400475dab;
      }

      if (this.ctx.player().getAbilities().flying && !this.ctx.player().onGround()) {
         this.groundedTicks = 0;
         this.runCache = this.runTarget();
         if (!this.ctx.playerFeet().equals(this.dest) || this.runCache == null && !this.centered()) {
            if (this.runCache == null && !this.playerInValidPosition()) {
               return arg0_m6ef5c2d400475dab.setStatus(MovementStatus.UNREACHABLE);
            } else {
               return !this.fly(arg0_m6ef5c2d400475dab) ? arg0_m6ef5c2d400475dab.setStatus(MovementStatus.UNREACHABLE) : arg0_m6ef5c2d400475dab;
            }
         } else {
            this.hover();
            return arg0_m6ef5c2d400475dab.setStatus(MovementStatus.SUCCESS);
         }
      } else if (++this.groundedTicks > 10) {
         sg.FlightDebugLog.log(
            this.ctx.player().getName().getString(),
            "движение",
            "не взлетаю "
               + this.groundedTicks
               + " тиков (летит="
               + this.ctx.player().getAbilities().flying
               + " земля="
               + this.ctx.player().onGround()
               + ") — отдаю путь на пересчёт"
         );
         return arg0_m6ef5c2d400475dab.setStatus(MovementStatus.UNREACHABLE);
      } else {
         return arg0_m6ef5c2d400475dab;
      }
   }

   @Override
   public boolean safeToCancel(MovementState arg0_m9f00e492923a1240) {
      return true;
   }

   private static double clearCost(
      CalculationContext arg0_m2b939147400dfa55, int arg1_m2b939147400dfa55, int arg2_m2b939147400dfa55, int arg3_m2b939147400dfa55
   ) {
      double local4_1_m2b939147400dfa55 = cellCost(arg0_m2b939147400dfa55, arg1_m2b939147400dfa55, arg2_m2b939147400dfa55, arg3_m2b939147400dfa55);
      if (local4_1_m2b939147400dfa55 >= 1000000.0) {
         return 1000000.0;
      }

      double local6_3_m2b939147400dfa55 = cellCost(arg0_m2b939147400dfa55, arg1_m2b939147400dfa55, arg2_m2b939147400dfa55 + 1, arg3_m2b939147400dfa55);
      return local6_3_m2b939147400dfa55 >= 1000000.0 ? 1000000.0 : local4_1_m2b939147400dfa55 + local6_3_m2b939147400dfa55;
   }

   private boolean passableForFlight(BetterBlockPos arg0_m22adbfc6eedea824) {
      BlockState local2_1_m22adbfc6eedea824 = this.ctx.world().getBlockState(arg0_m22adbfc6eedea824);
      return local2_1_m22adbfc6eedea824.getCollisionShape(this.ctx.world(), arg0_m22adbfc6eedea824).isEmpty();
   }

   private boolean lShapeClear(BetterBlockPos arg0_mf9a98b8acea1cbda, BetterBlockPos arg1_mf9a98b8acea1cbda) {
      int local3_3_mf9a98b8acea1cbda = arg1_mf9a98b8acea1cbda.y > arg0_mf9a98b8acea1cbda.y ? 1 : -1;

      for (int local4_4_mf9a98b8acea1cbda = arg0_mf9a98b8acea1cbda.y;
         local4_4_mf9a98b8acea1cbda != arg1_mf9a98b8acea1cbda.y;
         local4_4_mf9a98b8acea1cbda += local3_3_mf9a98b8acea1cbda
      ) {
         if (!this.freeColumnCell(arg0_mf9a98b8acea1cbda.x, local4_4_mf9a98b8acea1cbda + local3_3_mf9a98b8acea1cbda, arg0_mf9a98b8acea1cbda.z)) {
            return false;
         }
      }

      int local4_7_mf9a98b8acea1cbda = arg1_mf9a98b8acea1cbda.x - arg0_mf9a98b8acea1cbda.x;
      int local5_8_mf9a98b8acea1cbda = arg1_mf9a98b8acea1cbda.z - arg0_mf9a98b8acea1cbda.z;
      int local6_9_mf9a98b8acea1cbda = Math.max(Math.abs(local4_7_mf9a98b8acea1cbda), Math.abs(local5_8_mf9a98b8acea1cbda));

      for (int local7_10_mf9a98b8acea1cbda = 1; local7_10_mf9a98b8acea1cbda <= local6_9_mf9a98b8acea1cbda; local7_10_mf9a98b8acea1cbda++) {
         int local8_11_mf9a98b8acea1cbda = arg0_mf9a98b8acea1cbda.x
            + (int)Math.round((double)local4_7_mf9a98b8acea1cbda * local7_10_mf9a98b8acea1cbda / local6_9_mf9a98b8acea1cbda);
         int local9_12_mf9a98b8acea1cbda = arg0_mf9a98b8acea1cbda.z
            + (int)Math.round((double)local5_8_mf9a98b8acea1cbda * local7_10_mf9a98b8acea1cbda / local6_9_mf9a98b8acea1cbda);
         if (!this.freeColumnCell(local8_11_mf9a98b8acea1cbda, arg1_mf9a98b8acea1cbda.y, local9_12_mf9a98b8acea1cbda)) {
            return false;
         }
      }

      return true;
   }

   private boolean centered() {
      Vec3 local1_1_m9fc615f4daea7d3d = this.ctx.player().position();
      return Math.abs(this.dest.x + 0.5 - local1_1_m9fc615f4daea7d3d.x) < 0.12
         && Math.abs(this.dest.z + 0.5 - local1_1_m9fc615f4daea7d3d.z) < 0.12
         && Math.abs(this.dest.y + 0.08 - local1_1_m9fc615f4daea7d3d.y) < 0.3;
   }

   private Vec3 runTarget() {
      BetterBlockPos local1_1_mfa2610708072e837 = this.ctx.playerFeet();
      if (this.runInit) {
         if (this.runNode != null && !local1_1_mfa2610708072e837.equals(this.runNode) && this.runCorridorClear(local1_1_mfa2610708072e837, this.runNode)) {
            return this.runLeg(local1_1_mfa2610708072e837, this.runNode);
         }

         if (this.runNode == null) {
            return null;
         }
      }

      this.runInit = true;
      this.runNode = this.pickRunNode(local1_1_mfa2610708072e837);
      return this.runNode == null ? null : this.runLeg(local1_1_mfa2610708072e837, this.runNode);
   }

   private static double cellCost(CalculationContext arg0_me603ba7f149a7ac1, int arg1_me603ba7f149a7ac1, int arg2_me603ba7f149a7ac1, int arg3_me603ba7f149a7ac1) {
      BlockState local4_1_me603ba7f149a7ac1 = arg0_me603ba7f149a7ac1.get(arg1_me603ba7f149a7ac1, arg2_me603ba7f149a7ac1, arg3_me603ba7f149a7ac1);
      if (!local4_1_me603ba7f149a7ac1.blocksMotion() && !local4_1_me603ba7f149a7ac1.getFluidState().isEmpty()) {
         if (arg0_me603ba7f149a7ac1.allowFlyThroughLava && local4_1_me603ba7f149a7ac1.getFluidState().is(FluidTags.LAVA)) {
            return 4.0 / Math.max(0.05, arg0_me603ba7f149a7ac1.flySpeed);
         } else if (local4_1_me603ba7f149a7ac1.getFluidState().is(FluidTags.WATER)) {
            return arg0_me603ba7f149a7ac1.allowFlyThroughWater ? 1.0 / Math.max(0.05, arg0_me603ba7f149a7ac1.flySpeed) : 1000000.0;
         } else {
            return 1000000.0;
         }
      } else {
         if (MovementHelper.fullyPassable(
            arg0_me603ba7f149a7ac1, arg1_me603ba7f149a7ac1, arg2_me603ba7f149a7ac1, arg3_me603ba7f149a7ac1, local4_1_me603ba7f149a7ac1
         )) {
            return 0.0;
         }

         double local5_8_me603ba7f149a7ac1 = MovementHelper.getMiningDurationTicks(
            arg0_me603ba7f149a7ac1, arg1_me603ba7f149a7ac1, arg2_me603ba7f149a7ac1, arg3_me603ba7f149a7ac1, local4_1_me603ba7f149a7ac1, false
         );
         if (local5_8_me603ba7f149a7ac1 >= 1000000.0) {
            return 1000000.0;
         }

         double local7_10_me603ba7f149a7ac1 = 1.0 / Math.max(0.05, arg0_me603ba7f149a7ac1.flySpeed);
         return local5_8_me603ba7f149a7ac1 + arg0_me603ba7f149a7ac1.flyDigDetour * local7_10_me603ba7f149a7ac1;
      }
   }

   private boolean freeColumnCell(int arg0_m423994aa4231a670, int arg1_m423994aa4231a670, int arg2_m423994aa4231a670) {
      BetterBlockPos local4_1_m423994aa4231a670 = new BetterBlockPos(arg0_m423994aa4231a670, arg1_m423994aa4231a670, arg2_m423994aa4231a670);
      return this.passableForFlight(local4_1_m423994aa4231a670) && this.passableForFlight(local4_1_m423994aa4231a670.above());
   }

   @Override
   protected boolean prepared(MovementState arg0_m6478d015681bbfbc) {
      return this.passableForFlight(this.dest) && this.passableForFlight(this.dest.above()) ? true : super.prepared(arg0_m6478d015681bbfbc);
   }
}

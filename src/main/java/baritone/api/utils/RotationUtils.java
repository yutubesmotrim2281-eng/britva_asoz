package baritone.api.utils;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.utils.WalkHumanizer;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RotationUtils {
   public static final double DEG_TO_RAD = Math.PI / 180.0;
   public static final float DEG_TO_RAD_F = (float) (Math.PI / 180.0);
   public static final double RAD_TO_DEG = 180.0 / Math.PI;
   public static final float RAD_TO_DEG_F = (float) (180.0 / Math.PI);
   private static final Vec3[] BLOCK_SIDE_MULTIPLIERS = new Vec3[]{
      new Vec3(0.5, 0.0, 0.5), new Vec3(0.5, 1.0, 0.5), new Vec3(0.5, 0.5, 0.0), new Vec3(0.5, 0.5, 1.0), new Vec3(0.0, 0.5, 0.5), new Vec3(1.0, 0.5, 0.5)
   };

   private static Rotation calcRotationFromVec3d(Vec3 arg0_m1c07ba6180527bc8, Vec3 arg1_m1c07ba6180527bc8) {
      double[] local2_1_m1c07ba6180527bc8 = new double[]{
         arg0_m1c07ba6180527bc8.x - arg1_m1c07ba6180527bc8.x,
         arg0_m1c07ba6180527bc8.y - arg1_m1c07ba6180527bc8.y,
         arg0_m1c07ba6180527bc8.z - arg1_m1c07ba6180527bc8.z
      };
      double local3_2_m1c07ba6180527bc8 = Mth.atan2(local2_1_m1c07ba6180527bc8[0], -local2_1_m1c07ba6180527bc8[2]);
      double local5_3_m1c07ba6180527bc8 = Math.sqrt(
         local2_1_m1c07ba6180527bc8[0] * local2_1_m1c07ba6180527bc8[0] + local2_1_m1c07ba6180527bc8[2] * local2_1_m1c07ba6180527bc8[2]
      );
      double local7_4_m1c07ba6180527bc8 = Mth.atan2(local2_1_m1c07ba6180527bc8[1], local5_3_m1c07ba6180527bc8);
      return new Rotation((float)(local3_2_m1c07ba6180527bc8 * (180.0 / Math.PI)), (float)(local7_4_m1c07ba6180527bc8 * (180.0 / Math.PI)));
   }

   public static Optional<Rotation> reachable(IPlayerContext arg0_m4d19e8808db1422c, BlockPos arg1_m4d19e8808db1422c, double arg2_m4d19e8808db1422c) {
      return reachable(arg0_m4d19e8808db1422c, arg1_m4d19e8808db1422c, arg2_m4d19e8808db1422c, false);
   }

   public static Optional<Rotation> reachable(
      IPlayerContext arg0_m02c299114699dcdf, BlockPos arg1_m02c299114699dcdf, double arg2_m02c299114699dcdf, boolean arg3_m02c299114699dcdf
   ) {
      if (BaritoneAPI.getSettings().remainWithExistingLookDirection.value
         && arg0_m02c299114699dcdf.isLookingAt(arg1_m02c299114699dcdf)
         && !currentAimGrazes(arg0_m02c299114699dcdf, arg1_m02c299114699dcdf)) {
         Rotation local5_1_m02c299114699dcdf = arg0_m02c299114699dcdf.playerRotations().add(new Rotation(0.0F, 1.0E-4F));
         if (!arg3_m02c299114699dcdf) {
            return Optional.of(local5_1_m02c299114699dcdf);
         }

         HitResult local6_2_m02c299114699dcdf = RayTraceUtils.rayTraceTowards(
            arg0_m02c299114699dcdf.player(), local5_1_m02c299114699dcdf, arg2_m02c299114699dcdf, true
         );
         if (local6_2_m02c299114699dcdf != null
            && local6_2_m02c299114699dcdf.getType() == HitResult.Type.BLOCK
            && ((BlockHitResult)local6_2_m02c299114699dcdf).getBlockPos().equals(arg1_m02c299114699dcdf)) {
            return Optional.of(local5_1_m02c299114699dcdf);
         }
      }

      BlockState local5_6_m02c299114699dcdf = arg0_m02c299114699dcdf.world().getBlockState(arg1_m02c299114699dcdf);
      VoxelShape local6_7_m02c299114699dcdf = local5_6_m02c299114699dcdf.getShape(arg0_m02c299114699dcdf.world(), arg1_m02c299114699dcdf);
      if (local6_7_m02c299114699dcdf.isEmpty()) {
         local6_7_m02c299114699dcdf = Shapes.block();
      }

      Vec3 local7_11_m02c299114699dcdf = arg3_m02c299114699dcdf
         ? RayTraceUtils.inferSneakingEyePosition(arg0_m02c299114699dcdf.player())
         : arg0_m02c299114699dcdf.player().getEyePosition(1.0F);
      Vec3 local8_12_m02c299114699dcdf = local7_11_m02c299114699dcdf.subtract(
         VecUtils.calculateBlockCenter(arg0_m02c299114699dcdf.world(), arg1_m02c299114699dcdf)
      );
      Direction[] local9_13_m02c299114699dcdf = (Direction[])Direction.values().clone();
      Arrays.sort(
         local9_13_m02c299114699dcdf,
         (arg1_mcb9b7328934df8b0, arg2_mcb9b7328934df8b0) -> Double.compare(
            arg2_mcb9b7328934df8b0.getStepX() * local8_12_m02c299114699dcdf.x
               + arg2_mcb9b7328934df8b0.getStepY() * local8_12_m02c299114699dcdf.y
               + arg2_mcb9b7328934df8b0.getStepZ() * local8_12_m02c299114699dcdf.z,
            arg1_mcb9b7328934df8b0.getStepX() * local8_12_m02c299114699dcdf.x
               + arg1_mcb9b7328934df8b0.getStepY() * local8_12_m02c299114699dcdf.y
               + arg1_mcb9b7328934df8b0.getStepZ() * local8_12_m02c299114699dcdf.z
         )
      );
      double local10_14_m02c299114699dcdf = BaritoneAPI.getSettings().humanAimOffset.value;
      WalkHumanizer local12_15_m02c299114699dcdf = WalkHumanizer.of(arg0_m02c299114699dcdf);
      Long local13_18_m02c299114699dcdf = local12_15_m02c299114699dcdf != null ? local12_15_m02c299114699dcdf.persona().salt() : null;

      for (Direction local17_20_m02c299114699dcdf : local9_13_m02c299114699dcdf) {
         double local18_24_m02c299114699dcdf = local17_20_m02c299114699dcdf.getAxis() == Direction.Axis.X
            ? (
               local17_20_m02c299114699dcdf.getAxisDirection() == Direction.AxisDirection.POSITIVE
                  ? local6_7_m02c299114699dcdf.max(Direction.Axis.X)
                  : local6_7_m02c299114699dcdf.min(Direction.Axis.X)
            )
            : (local6_7_m02c299114699dcdf.min(Direction.Axis.X) + local6_7_m02c299114699dcdf.max(Direction.Axis.X)) / 2.0;
         double local20_28_m02c299114699dcdf = local17_20_m02c299114699dcdf.getAxis() == Direction.Axis.Y
            ? (
               local17_20_m02c299114699dcdf.getAxisDirection() == Direction.AxisDirection.POSITIVE
                  ? local6_7_m02c299114699dcdf.max(Direction.Axis.Y)
                  : local6_7_m02c299114699dcdf.min(Direction.Axis.Y)
            )
            : (local6_7_m02c299114699dcdf.min(Direction.Axis.Y) + local6_7_m02c299114699dcdf.max(Direction.Axis.Y)) / 2.0;
         double local22_32_m02c299114699dcdf = local17_20_m02c299114699dcdf.getAxis() == Direction.Axis.Z
            ? (
               local17_20_m02c299114699dcdf.getAxisDirection() == Direction.AxisDirection.POSITIVE
                  ? local6_7_m02c299114699dcdf.max(Direction.Axis.Z)
                  : local6_7_m02c299114699dcdf.min(Direction.Axis.Z)
            )
            : (local6_7_m02c299114699dcdf.min(Direction.Axis.Z) + local6_7_m02c299114699dcdf.max(Direction.Axis.Z)) / 2.0;
         if (local10_14_m02c299114699dcdf > 0.0) {
            int local24_33_m02c299114699dcdf = 100 + local17_20_m02c299114699dcdf.ordinal() * 3;
            if (local17_20_m02c299114699dcdf.getAxis() != Direction.Axis.X) {
               local18_24_m02c299114699dcdf += aimOffset(local13_18_m02c299114699dcdf, arg1_m02c299114699dcdf, local24_33_m02c299114699dcdf)
                  * local10_14_m02c299114699dcdf
                  * (local6_7_m02c299114699dcdf.max(Direction.Axis.X) - local6_7_m02c299114699dcdf.min(Direction.Axis.X))
                  / 2.0;
            }

            if (local17_20_m02c299114699dcdf.getAxis() != Direction.Axis.Y) {
               local20_28_m02c299114699dcdf += aimOffset(local13_18_m02c299114699dcdf, arg1_m02c299114699dcdf, local24_33_m02c299114699dcdf + 1)
                  * local10_14_m02c299114699dcdf
                  * (local6_7_m02c299114699dcdf.max(Direction.Axis.Y) - local6_7_m02c299114699dcdf.min(Direction.Axis.Y))
                  / 2.0;
            }

            if (local17_20_m02c299114699dcdf.getAxis() != Direction.Axis.Z) {
               local22_32_m02c299114699dcdf += aimOffset(local13_18_m02c299114699dcdf, arg1_m02c299114699dcdf, local24_33_m02c299114699dcdf + 2)
                  * local10_14_m02c299114699dcdf
                  * (local6_7_m02c299114699dcdf.max(Direction.Axis.Z) - local6_7_m02c299114699dcdf.min(Direction.Axis.Z))
                  / 2.0;
            }
         }

         Optional<Rotation> local24_37_m02c299114699dcdf = reachableOffset(
            arg0_m02c299114699dcdf,
            arg1_m02c299114699dcdf,
            new Vec3(arg1_m02c299114699dcdf.getX(), arg1_m02c299114699dcdf.getY(), arg1_m02c299114699dcdf.getZ())
               .add(local18_24_m02c299114699dcdf, local20_28_m02c299114699dcdf, local22_32_m02c299114699dcdf),
            arg2_m02c299114699dcdf,
            arg3_m02c299114699dcdf
         );
         if (local24_37_m02c299114699dcdf.isPresent()) {
            return local24_37_m02c299114699dcdf;
         }
      }

      Optional<Rotation> local14_40_m02c299114699dcdf = reachableCenter(
         arg0_m02c299114699dcdf, arg1_m02c299114699dcdf, arg2_m02c299114699dcdf, arg3_m02c299114699dcdf
      );
      if (local14_40_m02c299114699dcdf.isPresent()) {
         return local14_40_m02c299114699dcdf;
      }

      for (Vec3 local18_43_m02c299114699dcdf : BLOCK_SIDE_MULTIPLIERS) {
         double local19_44_m02c299114699dcdf = local6_7_m02c299114699dcdf.min(Direction.Axis.X) * local18_43_m02c299114699dcdf.x
            + local6_7_m02c299114699dcdf.max(Direction.Axis.X) * (1.0 - local18_43_m02c299114699dcdf.x);
         double local21_45_m02c299114699dcdf = local6_7_m02c299114699dcdf.min(Direction.Axis.Y) * local18_43_m02c299114699dcdf.y
            + local6_7_m02c299114699dcdf.max(Direction.Axis.Y) * (1.0 - local18_43_m02c299114699dcdf.y);
         double local23_46_m02c299114699dcdf = local6_7_m02c299114699dcdf.min(Direction.Axis.Z) * local18_43_m02c299114699dcdf.z
            + local6_7_m02c299114699dcdf.max(Direction.Axis.Z) * (1.0 - local18_43_m02c299114699dcdf.z);
         local14_40_m02c299114699dcdf = reachableOffset(
            arg0_m02c299114699dcdf,
            arg1_m02c299114699dcdf,
            new Vec3(arg1_m02c299114699dcdf.getX(), arg1_m02c299114699dcdf.getY(), arg1_m02c299114699dcdf.getZ())
               .add(local19_44_m02c299114699dcdf, local21_45_m02c299114699dcdf, local23_46_m02c299114699dcdf),
            arg2_m02c299114699dcdf,
            arg3_m02c299114699dcdf
         );
         if (local14_40_m02c299114699dcdf.isPresent()) {
            return local14_40_m02c299114699dcdf;
         }
      }

      return Optional.empty();
   }

   public static Rotation calcRotationFromVec3d(Vec3 arg0_m5458818469d0d892, Vec3 arg1_m5458818469d0d892, Rotation arg2_m5458818469d0d892) {
      return wrapAnglesToRelative(arg2_m5458818469d0d892, calcRotationFromVec3d(arg0_m5458818469d0d892, arg1_m5458818469d0d892));
   }

   private static double aimOffset(Long arg0_mf1b1e8ae11905de2, BlockPos arg1_mf1b1e8ae11905de2, int arg2_mf1b1e8ae11905de2) {
      return arg0_mf1b1e8ae11905de2 != null
         ? HumanMotion.blockOffset(arg0_mf1b1e8ae11905de2, arg1_mf1b1e8ae11905de2, arg2_mf1b1e8ae11905de2)
         : HumanMotion.blockOffset(arg1_mf1b1e8ae11905de2, arg2_mf1b1e8ae11905de2);
   }

   private static boolean currentAimGrazes(IPlayerContext arg0_m7cd3c1c1e08449d2, BlockPos arg1_m7cd3c1c1e08449d2) {
      if (arg0_m7cd3c1c1e08449d2.objectMouseOver() instanceof BlockHitResult local3_2_m7cd3c1c1e08449d2
         && local3_2_m7cd3c1c1e08449d2.getBlockPos().equals(arg1_m7cd3c1c1e08449d2)) {
         Vec3 local4_5_m7cd3c1c1e08449d2 = local3_2_m7cd3c1c1e08449d2.getLocation();
         double local5_6_m7cd3c1c1e08449d2 = local4_5_m7cd3c1c1e08449d2.x - arg1_m7cd3c1c1e08449d2.getX();
         double local7_7_m7cd3c1c1e08449d2 = local4_5_m7cd3c1c1e08449d2.y - arg1_m7cd3c1c1e08449d2.getY();
         double local9_8_m7cd3c1c1e08449d2 = local4_5_m7cd3c1c1e08449d2.z - arg1_m7cd3c1c1e08449d2.getZ();

         double local11_14_m7cd3c1c1e08449d2 = switch (local3_2_m7cd3c1c1e08449d2.getDirection().getAxis()) {
            case X -> Math.max(Math.abs(local7_7_m7cd3c1c1e08449d2 - 0.5), Math.abs(local9_8_m7cd3c1c1e08449d2 - 0.5));
            case Y -> Math.max(Math.abs(local5_6_m7cd3c1c1e08449d2 - 0.5), Math.abs(local9_8_m7cd3c1c1e08449d2 - 0.5));
            case Z -> Math.max(Math.abs(local5_6_m7cd3c1c1e08449d2 - 0.5), Math.abs(local7_7_m7cd3c1c1e08449d2 - 0.5));
         };
         return local11_14_m7cd3c1c1e08449d2 > 0.2;
      } else {
         return false;
      }
   }

   @Deprecated
   public static Optional<Rotation> reachableCenter(
      Entity arg0_m7da6de48b65fbd30, BlockPos arg1_m7da6de48b65fbd30, double arg2_m7da6de48b65fbd30, boolean arg3_m7da6de48b65fbd30
   ) {
      return reachableOffset(
         arg0_m7da6de48b65fbd30,
         arg1_m7da6de48b65fbd30,
         VecUtils.calculateBlockCenter(arg0_m7da6de48b65fbd30.level(), arg1_m7da6de48b65fbd30),
         arg2_m7da6de48b65fbd30,
         arg3_m7da6de48b65fbd30
      );
   }

   @Deprecated
   public static Optional<Rotation> reachable(
      LocalPlayer arg0_ma2418d3e4f528aef, BlockPos arg1_ma2418d3e4f528aef, double arg2_ma2418d3e4f528aef, boolean arg3_ma2418d3e4f528aef
   ) {
      IBaritone local5_1_ma2418d3e4f528aef = BaritoneAPI.getProvider().getBaritoneForPlayer(arg0_ma2418d3e4f528aef);
      IPlayerContext local6_2_ma2418d3e4f528aef = local5_1_ma2418d3e4f528aef.getPlayerContext();
      return reachable(local6_2_ma2418d3e4f528aef, arg1_ma2418d3e4f528aef, arg2_ma2418d3e4f528aef, arg3_ma2418d3e4f528aef);
   }

   public static Optional<Rotation> reachable(IPlayerContext arg0_mac5df7b2049dff68, BlockPos arg1_mac5df7b2049dff68, boolean arg2_mac5df7b2049dff68) {
      return reachable(
         arg0_mac5df7b2049dff68, arg1_mac5df7b2049dff68, arg0_mac5df7b2049dff68.playerController().getBlockReachDistance(), arg2_mac5df7b2049dff68
      );
   }

   public static Optional<Rotation> reachableOffset(
      IPlayerContext arg0_mc631c903d5f41e95,
      BlockPos arg1_mc631c903d5f41e95,
      Vec3 arg2_mc631c903d5f41e95,
      double arg3_mc631c903d5f41e95,
      boolean arg4_mc631c903d5f41e95
   ) {
      Vec3 local6_3_mc631c903d5f41e95 = arg4_mc631c903d5f41e95
         ? RayTraceUtils.inferSneakingEyePosition(arg0_mc631c903d5f41e95.player())
         : arg0_mc631c903d5f41e95.player().getEyePosition(1.0F);
      Rotation local7_4_mc631c903d5f41e95 = calcRotationFromVec3d(local6_3_mc631c903d5f41e95, arg2_mc631c903d5f41e95, arg0_mc631c903d5f41e95.playerRotations());
      Rotation local8_5_mc631c903d5f41e95 = BaritoneAPI.getProvider()
         .getBaritoneForPlayer(arg0_mc631c903d5f41e95.player())
         .getLookBehavior()
         .getAimProcessor()
         .peekRotation(local7_4_mc631c903d5f41e95);
      HitResult local9_6_mc631c903d5f41e95 = RayTraceUtils.rayTraceTowards(
         arg0_mc631c903d5f41e95.player(), local8_5_mc631c903d5f41e95, arg3_mc631c903d5f41e95, arg4_mc631c903d5f41e95
      );
      if (local9_6_mc631c903d5f41e95 != null && local9_6_mc631c903d5f41e95.getType() == HitResult.Type.BLOCK) {
         if (((BlockHitResult)local9_6_mc631c903d5f41e95).getBlockPos().equals(arg1_mc631c903d5f41e95)) {
            return Optional.of(local7_4_mc631c903d5f41e95);
         }

         if (arg0_mc631c903d5f41e95.world().getBlockState(arg1_mc631c903d5f41e95).getBlock() instanceof BaseFireBlock
            && ((BlockHitResult)local9_6_mc631c903d5f41e95).getBlockPos().equals(arg1_mc631c903d5f41e95.below())) {
            return Optional.of(local7_4_mc631c903d5f41e95);
         }
      }

      return Optional.empty();
   }

   @Deprecated
   public static Optional<Rotation> reachable(LocalPlayer arg0_ma9fcfd233eaeac6f, BlockPos arg1_ma9fcfd233eaeac6f, double arg2_ma9fcfd233eaeac6f) {
      return reachable(arg0_ma9fcfd233eaeac6f, arg1_ma9fcfd233eaeac6f, arg2_ma9fcfd233eaeac6f, false);
   }

   public static Rotation calcRotationFromCoords(BlockPos arg0_m4537e9b5cb76b234, BlockPos arg1_m4537e9b5cb76b234) {
      return calcRotationFromVec3d(
         new Vec3(arg0_m4537e9b5cb76b234.getX(), arg0_m4537e9b5cb76b234.getY(), arg0_m4537e9b5cb76b234.getZ()),
         new Vec3(arg1_m4537e9b5cb76b234.getX(), arg1_m4537e9b5cb76b234.getY(), arg1_m4537e9b5cb76b234.getZ())
      );
   }

   @Deprecated
   public static Vec3 calcVec3dFromRotation(Rotation arg0_mc2d65892f22756c3) {
      return calcLookDirectionFromRotation(arg0_mc2d65892f22756c3);
   }

   @Deprecated
   public static Optional<Rotation> reachableOffset(
      Entity arg0_m4402e73893ae07c0,
      BlockPos arg1_m4402e73893ae07c0,
      Vec3 arg2_m4402e73893ae07c0,
      double arg3_m4402e73893ae07c0,
      boolean arg4_m4402e73893ae07c0
   ) {
      Vec3 local6_3_m4402e73893ae07c0 = arg4_m4402e73893ae07c0
         ? RayTraceUtils.inferSneakingEyePosition(arg0_m4402e73893ae07c0)
         : arg0_m4402e73893ae07c0.getEyePosition(1.0F);
      Rotation local7_4_m4402e73893ae07c0 = calcRotationFromVec3d(
         local6_3_m4402e73893ae07c0, arg2_m4402e73893ae07c0, new Rotation(arg0_m4402e73893ae07c0.getYRot(), arg0_m4402e73893ae07c0.getXRot())
      );
      HitResult local8_5_m4402e73893ae07c0 = RayTraceUtils.rayTraceTowards(
         arg0_m4402e73893ae07c0, local7_4_m4402e73893ae07c0, arg3_m4402e73893ae07c0, arg4_m4402e73893ae07c0
      );
      if (local8_5_m4402e73893ae07c0 != null && local8_5_m4402e73893ae07c0.getType() == HitResult.Type.BLOCK) {
         if (((BlockHitResult)local8_5_m4402e73893ae07c0).getBlockPos().equals(arg1_m4402e73893ae07c0)) {
            return Optional.of(local7_4_m4402e73893ae07c0);
         }

         if (arg0_m4402e73893ae07c0.level().getBlockState(arg1_m4402e73893ae07c0).getBlock() instanceof BaseFireBlock
            && ((BlockHitResult)local8_5_m4402e73893ae07c0).getBlockPos().equals(arg1_m4402e73893ae07c0.below())) {
            return Optional.of(local7_4_m4402e73893ae07c0);
         }
      }

      return Optional.empty();
   }

   public static Rotation wrapAnglesToRelative(Rotation arg0_m0bdd69827c994973, Rotation arg1_m0bdd69827c994973) {
      return arg0_m0bdd69827c994973.yawIsReallyClose(arg1_m0bdd69827c994973)
         ? new Rotation(arg0_m0bdd69827c994973.getYaw(), arg1_m0bdd69827c994973.getPitch())
         : arg1_m0bdd69827c994973.subtract(arg0_m0bdd69827c994973).normalize().add(arg0_m0bdd69827c994973);
   }

   public static Optional<Rotation> reachable(IPlayerContext arg0_m3e49b53a83d08be1, BlockPos arg1_m3e49b53a83d08be1) {
      return reachable(arg0_m3e49b53a83d08be1, arg1_m3e49b53a83d08be1, false);
   }

   public static Vec3 calcLookDirectionFromRotation(Rotation arg0_m7e5322ad8ebf099c) {
      float local1_1_m7e5322ad8ebf099c = Mth.cos(-arg0_m7e5322ad8ebf099c.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float local2_2_m7e5322ad8ebf099c = Mth.sin(-arg0_m7e5322ad8ebf099c.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float local3_3_m7e5322ad8ebf099c = -Mth.cos(-arg0_m7e5322ad8ebf099c.getPitch() * (float) (Math.PI / 180.0));
      float local4_4_m7e5322ad8ebf099c = Mth.sin(-arg0_m7e5322ad8ebf099c.getPitch() * (float) (Math.PI / 180.0));
      return new Vec3(
         local2_2_m7e5322ad8ebf099c * local3_3_m7e5322ad8ebf099c, local4_4_m7e5322ad8ebf099c, local1_1_m7e5322ad8ebf099c * local3_3_m7e5322ad8ebf099c
      );
   }

   private RotationUtils() {
   }

   public static Optional<Rotation> reachableCenter(
      IPlayerContext arg0_mf70a4516d83efb07, BlockPos arg1_mf70a4516d83efb07, double arg2_mf70a4516d83efb07, boolean arg3_mf70a4516d83efb07
   ) {
      return reachableOffset(
         arg0_mf70a4516d83efb07,
         arg1_mf70a4516d83efb07,
         VecUtils.calculateBlockCenter(arg0_mf70a4516d83efb07.world(), arg1_mf70a4516d83efb07),
         arg2_mf70a4516d83efb07,
         arg3_mf70a4516d83efb07
      );
   }
}

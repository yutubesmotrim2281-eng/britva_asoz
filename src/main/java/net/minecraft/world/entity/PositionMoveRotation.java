package net.minecraft.world.entity;

import java.util.Set;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public record PositionMoveRotation(Vec3 position, Vec3 deltaMovement, float yRot, float xRot) {
   public static final StreamCodec<FriendlyByteBuf, PositionMoveRotation> STREAM_CODEC = StreamCodec.composite(
      Vec3.STREAM_CODEC,
      PositionMoveRotation::position,
      Vec3.STREAM_CODEC,
      PositionMoveRotation::deltaMovement,
      ByteBufCodecs.FLOAT,
      PositionMoveRotation::yRot,
      ByteBufCodecs.FLOAT,
      PositionMoveRotation::xRot,
      PositionMoveRotation::new
   );

   public static PositionMoveRotation ofEntityUsingLerpTarget(Entity arg0_m13c175c85a250ced) {
      return new PositionMoveRotation(
         new Vec3(arg0_m13c175c85a250ced.lerpTargetX(), arg0_m13c175c85a250ced.lerpTargetY(), arg0_m13c175c85a250ced.lerpTargetZ()),
         arg0_m13c175c85a250ced.getKnownMovement(),
         arg0_m13c175c85a250ced.getYRot(),
         arg0_m13c175c85a250ced.getXRot()
      );
   }

   public static PositionMoveRotation of(TeleportTransition arg0_m358415aa7bf0d8cc) {
      return new PositionMoveRotation(
         arg0_m358415aa7bf0d8cc.position(), arg0_m358415aa7bf0d8cc.deltaMovement(), arg0_m358415aa7bf0d8cc.yRot(), arg0_m358415aa7bf0d8cc.xRot()
      );
   }

   public static PositionMoveRotation calculateAbsolute(
      PositionMoveRotation arg0_m1baef7e9e9f352ad, PositionMoveRotation arg1_m1baef7e9e9f352ad, Set<Relative> arg2_m1baef7e9e9f352ad
   ) {
      double local3_3_m1baef7e9e9f352ad = arg2_m1baef7e9e9f352ad.contains(Relative.X) ? arg0_m1baef7e9e9f352ad.position.x : 0.0;
      double local5_6_m1baef7e9e9f352ad = arg2_m1baef7e9e9f352ad.contains(Relative.Y) ? arg0_m1baef7e9e9f352ad.position.y : 0.0;
      double local7_9_m1baef7e9e9f352ad = arg2_m1baef7e9e9f352ad.contains(Relative.Z) ? arg0_m1baef7e9e9f352ad.position.z : 0.0;
      float local9_12_m1baef7e9e9f352ad = arg2_m1baef7e9e9f352ad.contains(Relative.Y_ROT) ? arg0_m1baef7e9e9f352ad.yRot : 0.0F;
      float local10_15_m1baef7e9e9f352ad = arg2_m1baef7e9e9f352ad.contains(Relative.X_ROT) ? arg0_m1baef7e9e9f352ad.xRot : 0.0F;
      Vec3 local11_16_m1baef7e9e9f352ad = new Vec3(
         local3_3_m1baef7e9e9f352ad + arg1_m1baef7e9e9f352ad.position.x,
         local5_6_m1baef7e9e9f352ad + arg1_m1baef7e9e9f352ad.position.y,
         local7_9_m1baef7e9e9f352ad + arg1_m1baef7e9e9f352ad.position.z
      );
      float local12_17_m1baef7e9e9f352ad = local9_12_m1baef7e9e9f352ad + arg1_m1baef7e9e9f352ad.yRot;
      float local13_18_m1baef7e9e9f352ad = local10_15_m1baef7e9e9f352ad + arg1_m1baef7e9e9f352ad.xRot;
      Vec3 local14_19_m1baef7e9e9f352ad = arg0_m1baef7e9e9f352ad.deltaMovement;
      if (arg2_m1baef7e9e9f352ad.contains(Relative.ROTATE_DELTA)) {
         float local15_20_m1baef7e9e9f352ad = arg0_m1baef7e9e9f352ad.yRot - local12_17_m1baef7e9e9f352ad;
         float local16_21_m1baef7e9e9f352ad = arg0_m1baef7e9e9f352ad.xRot - local13_18_m1baef7e9e9f352ad;
         local14_19_m1baef7e9e9f352ad = local14_19_m1baef7e9e9f352ad.xRot((float)Math.toRadians(local16_21_m1baef7e9e9f352ad));
         local14_19_m1baef7e9e9f352ad = local14_19_m1baef7e9e9f352ad.yRot((float)Math.toRadians(local15_20_m1baef7e9e9f352ad));
      }

      Vec3 local15_23_m1baef7e9e9f352ad = new Vec3(
         calculateDelta(local14_19_m1baef7e9e9f352ad.x, arg1_m1baef7e9e9f352ad.deltaMovement.x, arg2_m1baef7e9e9f352ad, Relative.DELTA_X),
         calculateDelta(local14_19_m1baef7e9e9f352ad.y, arg1_m1baef7e9e9f352ad.deltaMovement.y, arg2_m1baef7e9e9f352ad, Relative.DELTA_Y),
         calculateDelta(local14_19_m1baef7e9e9f352ad.z, arg1_m1baef7e9e9f352ad.deltaMovement.z, arg2_m1baef7e9e9f352ad, Relative.DELTA_Z)
      );
      return new PositionMoveRotation(local11_16_m1baef7e9e9f352ad, local15_23_m1baef7e9e9f352ad, local12_17_m1baef7e9e9f352ad, local13_18_m1baef7e9e9f352ad);
   }

   private static double calculateDelta(
      double arg0_m50b91240af209d22, double arg1_m50b91240af209d22, Set<Relative> arg2_m50b91240af209d22, Relative arg3_m50b91240af209d22
   ) {
      return arg2_m50b91240af209d22.contains(arg3_m50b91240af209d22) ? arg0_m50b91240af209d22 + arg1_m50b91240af209d22 : arg1_m50b91240af209d22;
   }

   public static PositionMoveRotation of(Entity arg0_m9478a7dd2fcb2db6) {
      return new PositionMoveRotation(
         arg0_m9478a7dd2fcb2db6.position(), arg0_m9478a7dd2fcb2db6.getKnownMovement(), arg0_m9478a7dd2fcb2db6.getYRot(), arg0_m9478a7dd2fcb2db6.getXRot()
      );
   }
}

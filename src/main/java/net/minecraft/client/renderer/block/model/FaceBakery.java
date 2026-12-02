package net.minecraft.client.renderer.block.model;

import com.mojang.math.Transformation;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockMath;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

@OnlyIn(Dist.CLIENT)
public class FaceBakery {
   public static final int VERTEX_INT_SIZE = 8;
   private static final float RESCALE_22_5 = 1.0F / (float)Math.cos((float) (Math.PI / 8)) - 1.0F;
   private static final float RESCALE_45 = 1.0F / (float)Math.cos((float) (Math.PI / 4)) - 1.0F;
   public static final int VERTEX_COUNT = 4;
   private static final int COLOR_INDEX = 3;
   public static final int UV_INDEX = 4;

   private static void recalculateWinding(int[] arg0_m25c733ae923fab2c, Direction arg1_m25c733ae923fab2c) {
      int[] local2_1_m25c733ae923fab2c = new int[arg0_m25c733ae923fab2c.length];
      System.arraycopy(arg0_m25c733ae923fab2c, 0, local2_1_m25c733ae923fab2c, 0, arg0_m25c733ae923fab2c.length);
      float[] local3_2_m25c733ae923fab2c = new float[Direction.values().length];
      local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_X] = 999.0F;
      local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_Y] = 999.0F;
      local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_Z] = 999.0F;
      local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_X] = -999.0F;
      local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_Y] = -999.0F;
      local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_Z] = -999.0F;

      for (int local4_3_m25c733ae923fab2c = 0; local4_3_m25c733ae923fab2c < 4; local4_3_m25c733ae923fab2c++) {
         int local5_4_m25c733ae923fab2c = 8 * local4_3_m25c733ae923fab2c;
         float local6_5_m25c733ae923fab2c = Float.intBitsToFloat(local2_1_m25c733ae923fab2c[local5_4_m25c733ae923fab2c]);
         float local7_6_m25c733ae923fab2c = Float.intBitsToFloat(local2_1_m25c733ae923fab2c[local5_4_m25c733ae923fab2c + 1]);
         float local8_7_m25c733ae923fab2c = Float.intBitsToFloat(local2_1_m25c733ae923fab2c[local5_4_m25c733ae923fab2c + 2]);
         if (local6_5_m25c733ae923fab2c < local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_X]) {
            local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_X] = local6_5_m25c733ae923fab2c;
         }

         if (local7_6_m25c733ae923fab2c < local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_Y]) {
            local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_Y] = local7_6_m25c733ae923fab2c;
         }

         if (local8_7_m25c733ae923fab2c < local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_Z]) {
            local3_2_m25c733ae923fab2c[FaceInfo.Constants.MIN_Z] = local8_7_m25c733ae923fab2c;
         }

         if (local6_5_m25c733ae923fab2c > local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_X]) {
            local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_X] = local6_5_m25c733ae923fab2c;
         }

         if (local7_6_m25c733ae923fab2c > local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_Y]) {
            local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_Y] = local7_6_m25c733ae923fab2c;
         }

         if (local8_7_m25c733ae923fab2c > local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_Z]) {
            local3_2_m25c733ae923fab2c[FaceInfo.Constants.MAX_Z] = local8_7_m25c733ae923fab2c;
         }
      }

      FaceInfo local4_15_m25c733ae923fab2c = FaceInfo.fromFacing(arg1_m25c733ae923fab2c);

      for (int local5_16_m25c733ae923fab2c = 0; local5_16_m25c733ae923fab2c < 4; local5_16_m25c733ae923fab2c++) {
         int local6_17_m25c733ae923fab2c = 8 * local5_16_m25c733ae923fab2c;
         FaceInfo.VertexInfo local7_18_m25c733ae923fab2c = local4_15_m25c733ae923fab2c.getVertexInfo(local5_16_m25c733ae923fab2c);
         float local8_19_m25c733ae923fab2c = local3_2_m25c733ae923fab2c[local7_18_m25c733ae923fab2c.xFace];
         float local9_20_m25c733ae923fab2c = local3_2_m25c733ae923fab2c[local7_18_m25c733ae923fab2c.yFace];
         float local10_21_m25c733ae923fab2c = local3_2_m25c733ae923fab2c[local7_18_m25c733ae923fab2c.zFace];
         arg0_m25c733ae923fab2c[local6_17_m25c733ae923fab2c] = Float.floatToRawIntBits(local8_19_m25c733ae923fab2c);
         arg0_m25c733ae923fab2c[local6_17_m25c733ae923fab2c + 1] = Float.floatToRawIntBits(local9_20_m25c733ae923fab2c);
         arg0_m25c733ae923fab2c[local6_17_m25c733ae923fab2c + 2] = Float.floatToRawIntBits(local10_21_m25c733ae923fab2c);

         for (int local11_22_m25c733ae923fab2c = 0; local11_22_m25c733ae923fab2c < 4; local11_22_m25c733ae923fab2c++) {
            int local12_23_m25c733ae923fab2c = 8 * local11_22_m25c733ae923fab2c;
            float local13_24_m25c733ae923fab2c = Float.intBitsToFloat(local2_1_m25c733ae923fab2c[local12_23_m25c733ae923fab2c]);
            float local14_25_m25c733ae923fab2c = Float.intBitsToFloat(local2_1_m25c733ae923fab2c[local12_23_m25c733ae923fab2c + 1]);
            float local15_26_m25c733ae923fab2c = Float.intBitsToFloat(local2_1_m25c733ae923fab2c[local12_23_m25c733ae923fab2c + 2]);
            if (Mth.equal(local8_19_m25c733ae923fab2c, local13_24_m25c733ae923fab2c)
               && Mth.equal(local9_20_m25c733ae923fab2c, local14_25_m25c733ae923fab2c)
               && Mth.equal(local10_21_m25c733ae923fab2c, local15_26_m25c733ae923fab2c)) {
               arg0_m25c733ae923fab2c[local6_17_m25c733ae923fab2c + 4] = local2_1_m25c733ae923fab2c[local12_23_m25c733ae923fab2c + 4];
               arg0_m25c733ae923fab2c[local6_17_m25c733ae923fab2c + 4 + 1] = local2_1_m25c733ae923fab2c[local12_23_m25c733ae923fab2c + 4 + 1];
            }
         }
      }
   }

   public static BlockFaceUV recomputeUVs(BlockFaceUV arg0_m164478e0c553f6be, Direction arg1_m164478e0c553f6be, Transformation arg2_m164478e0c553f6be) {
      Matrix4f local3_1_m164478e0c553f6be = BlockMath.getUVLockTransform(arg2_m164478e0c553f6be, arg1_m164478e0c553f6be).getMatrix();
      float local4_2_m164478e0c553f6be = arg0_m164478e0c553f6be.getU(arg0_m164478e0c553f6be.getReverseIndex(0));
      float local5_3_m164478e0c553f6be = arg0_m164478e0c553f6be.getV(arg0_m164478e0c553f6be.getReverseIndex(0));
      Vector4f local6_4_m164478e0c553f6be = local3_1_m164478e0c553f6be.transform(
         new Vector4f(local4_2_m164478e0c553f6be / 16.0F, local5_3_m164478e0c553f6be / 16.0F, 0.0F, 1.0F)
      );
      float local7_5_m164478e0c553f6be = 16.0F * local6_4_m164478e0c553f6be.x();
      float local8_6_m164478e0c553f6be = 16.0F * local6_4_m164478e0c553f6be.y();
      float local9_7_m164478e0c553f6be = arg0_m164478e0c553f6be.getU(arg0_m164478e0c553f6be.getReverseIndex(2));
      float local10_8_m164478e0c553f6be = arg0_m164478e0c553f6be.getV(arg0_m164478e0c553f6be.getReverseIndex(2));
      Vector4f local11_9_m164478e0c553f6be = local3_1_m164478e0c553f6be.transform(
         new Vector4f(local9_7_m164478e0c553f6be / 16.0F, local10_8_m164478e0c553f6be / 16.0F, 0.0F, 1.0F)
      );
      float local12_10_m164478e0c553f6be = 16.0F * local11_9_m164478e0c553f6be.x();
      float local13_11_m164478e0c553f6be = 16.0F * local11_9_m164478e0c553f6be.y();
      float local14_12_m164478e0c553f6be;
      float local15_13_m164478e0c553f6be;
      if (Math.signum(local9_7_m164478e0c553f6be - local4_2_m164478e0c553f6be) == Math.signum(local12_10_m164478e0c553f6be - local7_5_m164478e0c553f6be)) {
         local14_12_m164478e0c553f6be = local7_5_m164478e0c553f6be;
         local15_13_m164478e0c553f6be = local12_10_m164478e0c553f6be;
      } else {
         local14_12_m164478e0c553f6be = local12_10_m164478e0c553f6be;
         local15_13_m164478e0c553f6be = local7_5_m164478e0c553f6be;
      }

      float local16_17_m164478e0c553f6be;
      float local17_18_m164478e0c553f6be;
      if (Math.signum(local10_8_m164478e0c553f6be - local5_3_m164478e0c553f6be) == Math.signum(local13_11_m164478e0c553f6be - local8_6_m164478e0c553f6be)) {
         local16_17_m164478e0c553f6be = local8_6_m164478e0c553f6be;
         local17_18_m164478e0c553f6be = local13_11_m164478e0c553f6be;
      } else {
         local16_17_m164478e0c553f6be = local13_11_m164478e0c553f6be;
         local17_18_m164478e0c553f6be = local8_6_m164478e0c553f6be;
      }

      float local18_22_m164478e0c553f6be = (float)Math.toRadians(arg0_m164478e0c553f6be.rotation);
      Matrix3f local19_23_m164478e0c553f6be = new Matrix3f(local3_1_m164478e0c553f6be);
      Vector3f local20_24_m164478e0c553f6be = local19_23_m164478e0c553f6be.transform(
         new Vector3f(Mth.cos(local18_22_m164478e0c553f6be), Mth.sin(local18_22_m164478e0c553f6be), 0.0F)
      );
      int local21_25_m164478e0c553f6be = Math.floorMod(
         -((int)Math.round(Math.toDegrees(Math.atan2(local20_24_m164478e0c553f6be.y(), local20_24_m164478e0c553f6be.x())) / 90.0)) * 90, 360
      );
      return new BlockFaceUV(
         new float[]{local14_12_m164478e0c553f6be, local16_17_m164478e0c553f6be, local15_13_m164478e0c553f6be, local17_18_m164478e0c553f6be},
         local21_25_m164478e0c553f6be
      );
   }

   private static Direction calculateFacing(int[] arg0_m776111a9a2cd86b0) {
      Vector3f local1_1_m776111a9a2cd86b0 = new Vector3f(
         Float.intBitsToFloat(arg0_m776111a9a2cd86b0[0]), Float.intBitsToFloat(arg0_m776111a9a2cd86b0[1]), Float.intBitsToFloat(arg0_m776111a9a2cd86b0[2])
      );
      Vector3f local2_2_m776111a9a2cd86b0 = new Vector3f(
         Float.intBitsToFloat(arg0_m776111a9a2cd86b0[8]), Float.intBitsToFloat(arg0_m776111a9a2cd86b0[9]), Float.intBitsToFloat(arg0_m776111a9a2cd86b0[10])
      );
      Vector3f local3_3_m776111a9a2cd86b0 = new Vector3f(
         Float.intBitsToFloat(arg0_m776111a9a2cd86b0[16]), Float.intBitsToFloat(arg0_m776111a9a2cd86b0[17]), Float.intBitsToFloat(arg0_m776111a9a2cd86b0[18])
      );
      Vector3f local4_4_m776111a9a2cd86b0 = new Vector3f(local1_1_m776111a9a2cd86b0).sub(local2_2_m776111a9a2cd86b0);
      Vector3f local5_5_m776111a9a2cd86b0 = new Vector3f(local3_3_m776111a9a2cd86b0).sub(local2_2_m776111a9a2cd86b0);
      Vector3f local6_6_m776111a9a2cd86b0 = new Vector3f(local5_5_m776111a9a2cd86b0).cross(local4_4_m776111a9a2cd86b0).normalize();
      if (!local6_6_m776111a9a2cd86b0.isFinite()) {
         return Direction.UP;
      }

      Direction local7_8_m776111a9a2cd86b0 = null;
      float local8_9_m776111a9a2cd86b0 = 0.0F;

      for (Direction local12_11_m776111a9a2cd86b0 : Direction.values()) {
         Vec3i local13_12_m776111a9a2cd86b0 = local12_11_m776111a9a2cd86b0.getUnitVec3i();
         Vector3f local14_13_m776111a9a2cd86b0 = new Vector3f(
            local13_12_m776111a9a2cd86b0.getX(), local13_12_m776111a9a2cd86b0.getY(), local13_12_m776111a9a2cd86b0.getZ()
         );
         float local15_14_m776111a9a2cd86b0 = local6_6_m776111a9a2cd86b0.dot(local14_13_m776111a9a2cd86b0);
         if (local15_14_m776111a9a2cd86b0 >= 0.0F && local15_14_m776111a9a2cd86b0 > local8_9_m776111a9a2cd86b0) {
            local8_9_m776111a9a2cd86b0 = local15_14_m776111a9a2cd86b0;
            local7_8_m776111a9a2cd86b0 = local12_11_m776111a9a2cd86b0;
         }
      }

      return local7_8_m776111a9a2cd86b0 == null ? Direction.UP : local7_8_m776111a9a2cd86b0;
   }

   private static float[] setupShape(Vector3f arg0_m5c256f679fe5186d, Vector3f arg1_m5c256f679fe5186d) {
      float[] local2_1_m5c256f679fe5186d = new float[Direction.values().length];
      local2_1_m5c256f679fe5186d[FaceInfo.Constants.MIN_X] = arg0_m5c256f679fe5186d.x() / 16.0F;
      local2_1_m5c256f679fe5186d[FaceInfo.Constants.MIN_Y] = arg0_m5c256f679fe5186d.y() / 16.0F;
      local2_1_m5c256f679fe5186d[FaceInfo.Constants.MIN_Z] = arg0_m5c256f679fe5186d.z() / 16.0F;
      local2_1_m5c256f679fe5186d[FaceInfo.Constants.MAX_X] = arg1_m5c256f679fe5186d.x() / 16.0F;
      local2_1_m5c256f679fe5186d[FaceInfo.Constants.MAX_Y] = arg1_m5c256f679fe5186d.y() / 16.0F;
      local2_1_m5c256f679fe5186d[FaceInfo.Constants.MAX_Z] = arg1_m5c256f679fe5186d.z() / 16.0F;
      return local2_1_m5c256f679fe5186d;
   }

   private static int[] makeVertices(
      BlockFaceUV arg0_me97341c2a4f2a74a,
      TextureAtlasSprite arg1_me97341c2a4f2a74a,
      Direction arg2_me97341c2a4f2a74a,
      float[] arg3_me97341c2a4f2a74a,
      Transformation arg4_me97341c2a4f2a74a,
      @Nullable BlockElementRotation arg5_me97341c2a4f2a74a
   ) {
      int[] local6_1_me97341c2a4f2a74a = new int[32];

      for (int local7_2_me97341c2a4f2a74a = 0; local7_2_me97341c2a4f2a74a < 4; local7_2_me97341c2a4f2a74a++) {
         bakeVertex(
            local6_1_me97341c2a4f2a74a,
            local7_2_me97341c2a4f2a74a,
            arg2_me97341c2a4f2a74a,
            arg0_me97341c2a4f2a74a,
            arg3_me97341c2a4f2a74a,
            arg1_me97341c2a4f2a74a,
            arg4_me97341c2a4f2a74a,
            arg5_me97341c2a4f2a74a
         );
      }

      return local6_1_me97341c2a4f2a74a;
   }

   private static void rotateVertexBy(
      Vector3f arg0_m74b011c24d068907, Vector3f arg1_m74b011c24d068907, Matrix4f arg2_m74b011c24d068907, Vector3f arg3_m74b011c24d068907
   ) {
      Vector4f local4_1_m74b011c24d068907 = arg2_m74b011c24d068907.transform(
         new Vector4f(
            arg0_m74b011c24d068907.x() - arg1_m74b011c24d068907.x(),
            arg0_m74b011c24d068907.y() - arg1_m74b011c24d068907.y(),
            arg0_m74b011c24d068907.z() - arg1_m74b011c24d068907.z(),
            1.0F
         )
      );
      local4_1_m74b011c24d068907.mul(new Vector4f(arg3_m74b011c24d068907, 1.0F));
      arg0_m74b011c24d068907.set(
         local4_1_m74b011c24d068907.x() + arg1_m74b011c24d068907.x(),
         local4_1_m74b011c24d068907.y() + arg1_m74b011c24d068907.y(),
         local4_1_m74b011c24d068907.z() + arg1_m74b011c24d068907.z()
      );
   }

   public static BakedQuad bakeQuad(
      Vector3f arg0_md1da9a33f30a3faf,
      Vector3f arg1_md1da9a33f30a3faf,
      BlockElementFace arg2_md1da9a33f30a3faf,
      TextureAtlasSprite arg3_md1da9a33f30a3faf,
      Direction arg4_md1da9a33f30a3faf,
      ModelState arg5_md1da9a33f30a3faf,
      @Nullable BlockElementRotation arg6_md1da9a33f30a3faf,
      boolean arg7_md1da9a33f30a3faf,
      int arg8_md1da9a33f30a3faf
   ) {
      BlockFaceUV local9_1_md1da9a33f30a3faf = arg2_md1da9a33f30a3faf.uv();
      if (arg5_md1da9a33f30a3faf.isUvLocked()) {
         local9_1_md1da9a33f30a3faf = recomputeUVs(arg2_md1da9a33f30a3faf.uv(), arg4_md1da9a33f30a3faf, arg5_md1da9a33f30a3faf.getRotation());
      }

      float[] local10_3_md1da9a33f30a3faf = new float[local9_1_md1da9a33f30a3faf.uvs.length];
      System.arraycopy(local9_1_md1da9a33f30a3faf.uvs, 0, local10_3_md1da9a33f30a3faf, 0, local10_3_md1da9a33f30a3faf.length);
      float local11_4_md1da9a33f30a3faf = arg3_md1da9a33f30a3faf.uvShrinkRatio();
      float local12_5_md1da9a33f30a3faf = (
            local9_1_md1da9a33f30a3faf.uvs[0] + local9_1_md1da9a33f30a3faf.uvs[0] + local9_1_md1da9a33f30a3faf.uvs[2] + local9_1_md1da9a33f30a3faf.uvs[2]
         )
         / 4.0F;
      float local13_6_md1da9a33f30a3faf = (
            local9_1_md1da9a33f30a3faf.uvs[1] + local9_1_md1da9a33f30a3faf.uvs[1] + local9_1_md1da9a33f30a3faf.uvs[3] + local9_1_md1da9a33f30a3faf.uvs[3]
         )
         / 4.0F;
      local9_1_md1da9a33f30a3faf.uvs[0] = Mth.lerp(local11_4_md1da9a33f30a3faf, local9_1_md1da9a33f30a3faf.uvs[0], local12_5_md1da9a33f30a3faf);
      local9_1_md1da9a33f30a3faf.uvs[2] = Mth.lerp(local11_4_md1da9a33f30a3faf, local9_1_md1da9a33f30a3faf.uvs[2], local12_5_md1da9a33f30a3faf);
      local9_1_md1da9a33f30a3faf.uvs[1] = Mth.lerp(local11_4_md1da9a33f30a3faf, local9_1_md1da9a33f30a3faf.uvs[1], local13_6_md1da9a33f30a3faf);
      local9_1_md1da9a33f30a3faf.uvs[3] = Mth.lerp(local11_4_md1da9a33f30a3faf, local9_1_md1da9a33f30a3faf.uvs[3], local13_6_md1da9a33f30a3faf);
      int[] local14_7_md1da9a33f30a3faf = makeVertices(
         local9_1_md1da9a33f30a3faf,
         arg3_md1da9a33f30a3faf,
         arg4_md1da9a33f30a3faf,
         setupShape(arg0_md1da9a33f30a3faf, arg1_md1da9a33f30a3faf),
         arg5_md1da9a33f30a3faf.getRotation(),
         arg6_md1da9a33f30a3faf
      );
      Direction local15_8_md1da9a33f30a3faf = calculateFacing(local14_7_md1da9a33f30a3faf);
      System.arraycopy(local10_3_md1da9a33f30a3faf, 0, local9_1_md1da9a33f30a3faf.uvs, 0, local10_3_md1da9a33f30a3faf.length);
      if (arg6_md1da9a33f30a3faf == null) {
         recalculateWinding(local14_7_md1da9a33f30a3faf, local15_8_md1da9a33f30a3faf);
      }

      return new BakedQuad(
         local14_7_md1da9a33f30a3faf,
         arg2_md1da9a33f30a3faf.tintIndex(),
         local15_8_md1da9a33f30a3faf,
         arg3_md1da9a33f30a3faf,
         arg7_md1da9a33f30a3faf,
         arg8_md1da9a33f30a3faf
      );
   }

   private static void applyModelRotation(Vector3f arg0_m83d4cf9c0198e919, Transformation arg1_m83d4cf9c0198e919) {
      if (arg1_m83d4cf9c0198e919 != Transformation.identity()) {
         rotateVertexBy(arg0_m83d4cf9c0198e919, new Vector3f(0.5F, 0.5F, 0.5F), arg1_m83d4cf9c0198e919.getMatrix(), new Vector3f(1.0F, 1.0F, 1.0F));
      }
   }

   private static void applyElementRotation(Vector3f arg0_m36719e16af51c045, @Nullable BlockElementRotation arg1_m36719e16af51c045) {
      if (arg1_m36719e16af51c045 != null) {
         Vector3f local2_2_m36719e16af51c045;
         Vector3f local3_3_m36719e16af51c045;
         switch (arg1_m36719e16af51c045.axis()) {
            case X:
               local2_2_m36719e16af51c045 = new Vector3f(1.0F, 0.0F, 0.0F);
               local3_3_m36719e16af51c045 = new Vector3f(0.0F, 1.0F, 1.0F);
               break;
            case Y:
               local2_2_m36719e16af51c045 = new Vector3f(0.0F, 1.0F, 0.0F);
               local3_3_m36719e16af51c045 = new Vector3f(1.0F, 0.0F, 1.0F);
               break;
            case Z:
               local2_2_m36719e16af51c045 = new Vector3f(0.0F, 0.0F, 1.0F);
               local3_3_m36719e16af51c045 = new Vector3f(1.0F, 1.0F, 0.0F);
               break;
            default:
               throw new IllegalArgumentException("There are only 3 axes");
         }

         Quaternionf local4_12_m36719e16af51c045 = new Quaternionf()
            .rotationAxis(arg1_m36719e16af51c045.angle() * (float) (Math.PI / 180.0), local2_2_m36719e16af51c045);
         if (arg1_m36719e16af51c045.rescale()) {
            if (Math.abs(arg1_m36719e16af51c045.angle()) == 22.5F) {
               local3_3_m36719e16af51c045.mul(RESCALE_22_5);
            } else {
               local3_3_m36719e16af51c045.mul(RESCALE_45);
            }

            local3_3_m36719e16af51c045.add(1.0F, 1.0F, 1.0F);
         } else {
            local3_3_m36719e16af51c045.set(1.0F, 1.0F, 1.0F);
         }

         rotateVertexBy(
            arg0_m36719e16af51c045,
            new Vector3f(arg1_m36719e16af51c045.origin()),
            new Matrix4f().rotation(local4_12_m36719e16af51c045),
            local3_3_m36719e16af51c045
         );
      }
   }

   private static void bakeVertex(
      int[] arg0_md0ab31b54185c1cd,
      int arg1_md0ab31b54185c1cd,
      Direction arg2_md0ab31b54185c1cd,
      BlockFaceUV arg3_md0ab31b54185c1cd,
      float[] arg4_md0ab31b54185c1cd,
      TextureAtlasSprite arg5_md0ab31b54185c1cd,
      Transformation arg6_md0ab31b54185c1cd,
      @Nullable BlockElementRotation arg7_md0ab31b54185c1cd
   ) {
      FaceInfo.VertexInfo local8_1_md0ab31b54185c1cd = FaceInfo.fromFacing(arg2_md0ab31b54185c1cd).getVertexInfo(arg1_md0ab31b54185c1cd);
      Vector3f local9_2_md0ab31b54185c1cd = new Vector3f(
         arg4_md0ab31b54185c1cd[local8_1_md0ab31b54185c1cd.xFace],
         arg4_md0ab31b54185c1cd[local8_1_md0ab31b54185c1cd.yFace],
         arg4_md0ab31b54185c1cd[local8_1_md0ab31b54185c1cd.zFace]
      );
      applyElementRotation(local9_2_md0ab31b54185c1cd, arg7_md0ab31b54185c1cd);
      applyModelRotation(local9_2_md0ab31b54185c1cd, arg6_md0ab31b54185c1cd);
      fillVertex(arg0_md0ab31b54185c1cd, arg1_md0ab31b54185c1cd, local9_2_md0ab31b54185c1cd, arg5_md0ab31b54185c1cd, arg3_md0ab31b54185c1cd);
   }

   private static void fillVertex(
      int[] arg0_mec71559ed9e5a5df,
      int arg1_mec71559ed9e5a5df,
      Vector3f arg2_mec71559ed9e5a5df,
      TextureAtlasSprite arg3_mec71559ed9e5a5df,
      BlockFaceUV arg4_mec71559ed9e5a5df
   ) {
      int local5_1_mec71559ed9e5a5df = arg1_mec71559ed9e5a5df * 8;
      arg0_mec71559ed9e5a5df[local5_1_mec71559ed9e5a5df] = Float.floatToRawIntBits(arg2_mec71559ed9e5a5df.x());
      arg0_mec71559ed9e5a5df[local5_1_mec71559ed9e5a5df + 1] = Float.floatToRawIntBits(arg2_mec71559ed9e5a5df.y());
      arg0_mec71559ed9e5a5df[local5_1_mec71559ed9e5a5df + 2] = Float.floatToRawIntBits(arg2_mec71559ed9e5a5df.z());
      arg0_mec71559ed9e5a5df[local5_1_mec71559ed9e5a5df + 3] = -1;
      arg0_mec71559ed9e5a5df[local5_1_mec71559ed9e5a5df + 4] = Float.floatToRawIntBits(
         arg3_mec71559ed9e5a5df.getU(arg4_mec71559ed9e5a5df.getU(arg1_mec71559ed9e5a5df) / 16.0F)
      );
      arg0_mec71559ed9e5a5df[local5_1_mec71559ed9e5a5df + 4 + 1] = Float.floatToRawIntBits(
         arg3_mec71559ed9e5a5df.getV(arg4_mec71559ed9e5a5df.getV(arg1_mec71559ed9e5a5df) / 16.0F)
      );
   }
}

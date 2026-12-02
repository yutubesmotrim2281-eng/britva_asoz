package sg;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class FpvDroneBoxModel {
   public static final int FRAME_GROUP = 0;
   public static final int FIRST_ROTOR_GROUP = 1;
   public static final int STATE_DETAIL_GROUP = 5;
   public static final int ACCENT_GROUP = 6;
   public static final List<sg.FpvDroneBoxModel.Box> boxes = new ArrayList<>();
   public static final float[][] rotorCenters = new float[4][3];
   public static final int[] rotorSpinSigns = new int[]{1, -1, -1, 1};
   private static final float TEXTURE_COORDINATE_SCALE = 0.0078125F;
   private static final float CORE_FRAME_WIDTH = 0.3F;
   private static final float CORE_FRAME_HEIGHT = 0.045F;
   private static final float CORE_FRAME_DEPTH = 0.34F;
   private static final float CORE_FRAME_U_END = 32.0F;
   private static final float CORE_FRAME_V_END = 32.0F;
   private static final float UPPER_FRAME_CENTER_Y = 0.055F;
   private static final float UPPER_FRAME_CENTER_Z = 0.02F;
   private static final float UPPER_FRAME_WIDTH = 0.24F;
   private static final float UPPER_FRAME_HEIGHT = 0.042F;
   private static final float UPPER_FRAME_DEPTH = 0.26F;
   private static final float UPPER_FRAME_U_START = 32.0F;
   private static final float UPPER_FRAME_U_END = 64.0F;
   private static final float UPPER_FRAME_V_END = 32.0F;
   private static final float TOP_FRAME_CENTER_Y = 0.118F;
   private static final float TOP_FRAME_CENTER_Z = -0.02F;
   private static final float TOP_FRAME_WIDTH = 0.15F;
   private static final float TOP_FRAME_HEIGHT = 0.078F;
   private static final float TOP_FRAME_DEPTH = 0.28F;
   private static final float TOP_FRAME_V_START = 48.0F;
   private static final float TOP_FRAME_U_END = 48.0F;
   private static final float TOP_FRAME_V_END = 80.0F;
   private static final float LOWER_FRAME_CENTER_Y = -0.038F;
   private static final float LOWER_FRAME_WIDTH = 0.26F;
   private static final float LOWER_FRAME_HEIGHT = 0.03F;
   private static final float LOWER_FRAME_DEPTH = 0.3F;
   private static final float LOWER_FRAME_U_START = 64.0F;
   private static final float LOWER_FRAME_V_START = 64.0F;
   private static final float LOWER_FRAME_U_END = 128.0F;
   private static final float LOWER_FRAME_V_END = 96.0F;
   private static final float ARM_BASE_YAW_DEGREES = 45.0F;
   private static final float ARM_YAW_STEP_DEGREES = 90.0F;
   private static final float RADIAL_ARM_CENTER_X = 0.14F;
   private static final float RADIAL_ARM_CENTER_Y = -0.002F;
   private static final float RADIAL_ARM_CENTER_Z = 0.14F;
   private static final float RADIAL_ARM_WIDTH = 0.055F;
   private static final float RADIAL_ARM_HEIGHT = 0.028F;
   private static final float RADIAL_ARM_DEPTH = 0.3F;
   private static final float RADIAL_ARM_V_START = 32.0F;
   private static final float RADIAL_ARM_U_END = 32.0F;
   private static final float RADIAL_ARM_V_END = 48.0F;
   private static final float ROTOR_RADIAL_X = 0.235F;
   private static final float ROTOR_RADIAL_Z = 0.235F;
   private static final float ROTOR_SUPPORT_CENTER_Y = 0.035F;
   private static final float ROTOR_SUPPORT_WIDTH = 0.068F;
   private static final float ROTOR_SUPPORT_HEIGHT = 0.062F;
   private static final float ROTOR_SUPPORT_DEPTH = 0.068F;
   private static final float ROTOR_SUPPORT_U_START = 64.0F;
   private static final float ROTOR_SUPPORT_U_END = 80.0F;
   private static final float ROTOR_SUPPORT_V_END = 16.0F;
   private static final float ROTOR_CENTER_Y = 0.075F;
   private static final float REAR_STATE_DETAIL_CENTER_X = 0.2F;
   private static final float REAR_STATE_DETAIL_CENTER_Y = 0.018F;
   private static final float REAR_STATE_DETAIL_CENTER_Z = 0.2F;
   private static final float REAR_STATE_DETAIL_WIDTH = 0.055F;
   private static final float REAR_STATE_DETAIL_HEIGHT = 0.012F;
   private static final float REAR_STATE_DETAIL_DEPTH = 0.1F;
   private static final float REAR_STATE_DETAIL_U_START = 104.0F;
   private static final float REAR_STATE_DETAIL_U_END = 112.0F;
   private static final float REAR_STATE_DETAIL_V_END = 8.0F;
   private static final float LONGITUDINAL_ROTOR_BLADE_WIDTH = 0.315F;
   private static final float LONGITUDINAL_ROTOR_BLADE_HEIGHT = 0.011F;
   private static final float LONGITUDINAL_ROTOR_BLADE_DEPTH = 0.032F;
   private static final float LONGITUDINAL_ROTOR_BLADE_ROLL_DEGREES = 6.0F;
   private static final float LONGITUDINAL_ROTOR_BLADE_U_START = 112.0F;
   private static final float LONGITUDINAL_ROTOR_BLADE_U_END = 128.0F;
   private static final float LONGITUDINAL_ROTOR_BLADE_V_END = 8.0F;
   private static final float TRANSVERSE_ROTOR_BLADE_WIDTH = 0.032F;
   private static final float TRANSVERSE_ROTOR_BLADE_HEIGHT = 0.011F;
   private static final float TRANSVERSE_ROTOR_BLADE_DEPTH = 0.315F;
   private static final float TRANSVERSE_ROTOR_BLADE_U_START = 112.0F;
   private static final float TRANSVERSE_ROTOR_BLADE_V_START = 8.0F;
   private static final float TRANSVERSE_ROTOR_BLADE_U_END = 128.0F;
   private static final float TRANSVERSE_ROTOR_BLADE_V_END = 16.0F;
   private static final float ROTOR_HUB_CENTER_Y = 0.008F;
   private static final float ROTOR_HUB_WIDTH = 0.03F;
   private static final float ROTOR_HUB_HEIGHT = 0.02F;
   private static final float ROTOR_HUB_DEPTH = 0.03F;
   private static final float ROTOR_HUB_U_START = 70.0F;
   private static final float ROTOR_HUB_V_START = 6.0F;
   private static final float ROTOR_HUB_U_END = 74.0F;
   private static final float ROTOR_HUB_V_END = 10.0F;
   private static final float FRONT_PITCHED_FRAME_CENTER_Y = 0.05F;
   private static final float FRONT_PITCHED_FRAME_CENTER_Z = 0.185F;
   private static final float FRONT_PITCHED_FRAME_WIDTH = 0.09F;
   private static final float FRONT_PITCHED_FRAME_HEIGHT = 0.075F;
   private static final float FRONT_PITCHED_FRAME_DEPTH = 0.07F;
   private static final float FRONT_PITCHED_FRAME_PITCH_DEGREES = -18.0F;
   private static final float FRONT_PITCHED_FRAME_U_START = 80.0F;
   private static final float FRONT_PITCHED_FRAME_U_END = 96.0F;
   private static final float FRONT_PITCHED_FRAME_V_END = 16.0F;
   private static final float FRONT_ACCENT_CENTER_Y = 0.055F;
   private static final float FRONT_ACCENT_CENTER_Z = 0.225F;
   private static final float FRONT_ACCENT_WIDTH = 0.045F;
   private static final float FRONT_ACCENT_HEIGHT = 0.045F;
   private static final float FRONT_ACCENT_DEPTH = 0.012F;
   private static final float FRONT_ACCENT_PITCH_DEGREES = -18.0F;
   private static final float FRONT_ACCENT_U_START = 84.0F;
   private static final float FRONT_ACCENT_V_START = 4.0F;
   private static final float FRONT_ACCENT_U_END = 92.0F;
   private static final float FRONT_ACCENT_V_END = 12.0F;
   private static final float OFFSET_REAR_PITCHED_FRAME_CENTER_X = -0.05F;
   private static final float OFFSET_REAR_PITCHED_FRAME_CENTER_Y = 0.13F;
   private static final float OFFSET_REAR_PITCHED_FRAME_CENTER_Z = -0.17F;
   private static final float OFFSET_REAR_PITCHED_FRAME_WIDTH = 0.016F;
   private static final float OFFSET_REAR_PITCHED_FRAME_HEIGHT = 0.16F;
   private static final float OFFSET_REAR_PITCHED_FRAME_DEPTH = 0.016F;
   private static final float OFFSET_REAR_PITCHED_FRAME_PITCH_DEGREES = 35.0F;
   private static final float OFFSET_REAR_PITCHED_FRAME_U_START = 96.0F;
   private static final float OFFSET_REAR_PITCHED_FRAME_U_END = 104.0F;
   private static final float OFFSET_REAR_PITCHED_FRAME_V_END = 16.0F;
   private static final float LOWER_CENTRAL_FRAME_CENTER_Y = -0.1F;
   private static final float LOWER_CENTRAL_FRAME_CENTER_Z = 0.03F;
   private static final float LOWER_CENTRAL_FRAME_WIDTH = 0.095F;
   private static final float LOWER_CENTRAL_FRAME_HEIGHT = 0.095F;
   private static final float LOWER_CENTRAL_FRAME_DEPTH = 0.3F;
   private static final float LOWER_CENTRAL_FRAME_U_START = 64.0F;
   private static final float LOWER_CENTRAL_FRAME_V_START = 42.0F;
   private static final float LOWER_CENTRAL_FRAME_U_END = 112.0F;
   private static final float LOWER_CENTRAL_FRAME_V_END = 56.0F;
   private static final float LOWER_FRONT_FRAME_CENTER_Y = -0.1F;
   private static final float LOWER_FRONT_FRAME_CENTER_Z = 0.225F;
   private static final float LOWER_FRONT_FRAME_WIDTH = 0.07F;
   private static final float LOWER_FRONT_FRAME_HEIGHT = 0.07F;
   private static final float LOWER_FRONT_FRAME_DEPTH = 0.12F;
   private static final float LOWER_FRONT_FRAME_U_START = 64.0F;
   private static final float LOWER_FRONT_FRAME_V_START = 32.0F;
   private static final float LOWER_FRONT_FRAME_U_END = 112.0F;
   private static final float LOWER_FRONT_FRAME_V_END = 42.0F;
   private static final float LOWER_FRONT_TIP_CENTER_Y = -0.1F;
   private static final float LOWER_FRONT_TIP_CENTER_Z = 0.3F;
   private static final float LOWER_FRONT_TIP_WIDTH = 0.034F;
   private static final float LOWER_FRONT_TIP_HEIGHT = 0.034F;
   private static final float LOWER_FRONT_TIP_DEPTH = 0.055F;
   private static final float LOWER_FRONT_TIP_U_START = 64.0F;
   private static final float LOWER_FRONT_TIP_V_START = 32.0F;
   private static final float LOWER_FRONT_TIP_U_END = 96.0F;
   private static final float LOWER_FRONT_TIP_V_END = 40.0F;
   private static final float REAR_HORIZONTAL_FRAME_CENTER_Y = -0.1F;
   private static final float REAR_HORIZONTAL_FRAME_CENTER_Z = -0.13F;
   private static final float REAR_HORIZONTAL_FRAME_WIDTH = 0.2F;
   private static final float REAR_HORIZONTAL_FRAME_HEIGHT = 0.014F;
   private static final float REAR_HORIZONTAL_FRAME_DEPTH = 0.1F;
   private static final float REAR_HORIZONTAL_FRAME_U_START = 112.0F;
   private static final float REAR_HORIZONTAL_FRAME_V_START = 32.0F;
   private static final float REAR_HORIZONTAL_FRAME_U_END = 128.0F;
   private static final float REAR_HORIZONTAL_FRAME_V_END = 64.0F;
   private static final float REAR_VERTICAL_FRAME_CENTER_Y = -0.1F;
   private static final float REAR_VERTICAL_FRAME_CENTER_Z = -0.13F;
   private static final float REAR_VERTICAL_FRAME_WIDTH = 0.014F;
   private static final float REAR_VERTICAL_FRAME_HEIGHT = 0.2F;
   private static final float REAR_VERTICAL_FRAME_DEPTH = 0.1F;
   private static final float REAR_VERTICAL_FRAME_U_START = 112.0F;
   private static final float REAR_VERTICAL_FRAME_V_START = 32.0F;
   private static final float REAR_VERTICAL_FRAME_U_END = 128.0F;
   private static final float REAR_VERTICAL_FRAME_V_END = 64.0F;
   private static final float U_START_SCALE = 0.0078125F;
   private static final float V_START_SCALE = 0.0078125F;
   private static final float U_END_SCALE = 0.0078125F;
   private static final float V_END_SCALE = 0.0078125F;
   private static final float BOTTOM_FACE_SHADE = 0.55F;
   private static final float FRONT_FACE_SHADE = 0.85F;
   private static final float BACK_FACE_SHADE = 0.75F;
   private static final float RIGHT_FACE_SHADE = 0.7F;
   private static final float LEFT_FACE_SHADE = 0.7F;

   private static void emitFace(
      Matrix4f matrix,
      BufferBuilder buffer,
      float u0,
      float v0,
      float u1,
      float v1,
      float red,
      float green,
      float blue,
      float alpha,
      float shade,
      float x0,
      float y0,
      float z0,
      float x1,
      float y1,
      float z1,
      float x2,
      float y2,
      float z2,
      float x3,
      float y3,
      float z3
   ) {
      float shadedRed = sg.AnimationMath.clampUnit(red * shade);
      float shadedGreen = sg.AnimationMath.clampUnit(green * shade);
      float shadedBlue = sg.AnimationMath.clampUnit(blue * shade);
      float clampedAlpha = sg.AnimationMath.clampUnit(alpha);
      buffer.addVertex(matrix, x0, y0, z0)
         .setUv(u0, v0)
         .setColor(shadedRed, shadedGreen, shadedBlue, clampedAlpha);
      buffer.addVertex(matrix, x1, y1, z1)
         .setUv(u0, v1)
         .setColor(shadedRed, shadedGreen, shadedBlue, clampedAlpha);
      buffer.addVertex(matrix, x2, y2, z2)
         .setUv(u1, v1)
         .setColor(shadedRed, shadedGreen, shadedBlue, clampedAlpha);
      buffer.addVertex(matrix, x3, y3, z3)
         .setUv(u1, v0)
         .setColor(shadedRed, shadedGreen, shadedBlue, clampedAlpha);
   }

   static {
      initializeGeometry();
   }

   public static void emitBox(
      PoseStack poseStack,
      BufferBuilder buffer,
      sg.FpvDroneBoxModel.Box box,
      float red,
      float green,
      float blue,
      float alpha,
      float brightness
   ) {
      poseStack.pushPose();
      poseStack.translate(box.cx(), box.cy(), box.cz());
      if (box.yaw() != 0.0F || box.pitch() != 0.0F || box.roll() != 0.0F) {
         poseStack.mulPose(
            new Quaternionf()
               .rotationYXZ(
                  sg.AnimationMath.toRadians(-box.yaw()),
                  sg.AnimationMath.toRadians(box.pitch()),
                  sg.AnimationMath.toRadians(box.roll())
               )
         );
      }

      Matrix4f matrix = poseStack.last().pose();
      float halfWidth = box.sx() / 2.0F;
      float halfHeight = box.sy() / 2.0F;
      float halfDepth = box.sz() / 2.0F;
      float u0 = box.u0() * U_START_SCALE;
      float v0 = box.v0() * V_START_SCALE;
      float u1 = box.u1() * U_END_SCALE;
      float v1 = box.v1() * V_END_SCALE;
      emitFace(
         matrix,
         buffer,
         u0,
         v0,
         u1,
         v1,
         red,
         green,
         blue,
         alpha,
         1.0F * brightness,
         -halfWidth,
         halfHeight,
         halfDepth,
         halfWidth,
         halfHeight,
         halfDepth,
         halfWidth,
         halfHeight,
         -halfDepth,
         -halfWidth,
         halfHeight,
         -halfDepth
      );
      emitFace(
         matrix,
         buffer,
         u0,
         v0,
         u1,
         v1,
         red,
         green,
         blue,
         alpha,
         BOTTOM_FACE_SHADE * brightness,
         -halfWidth,
         -halfHeight,
         -halfDepth,
         halfWidth,
         -halfHeight,
         -halfDepth,
         halfWidth,
         -halfHeight,
         halfDepth,
         -halfWidth,
         -halfHeight,
         halfDepth
      );
      emitFace(
         matrix,
         buffer,
         u0,
         v0,
         u1,
         v1,
         red,
         green,
         blue,
         alpha,
         FRONT_FACE_SHADE * brightness,
         -halfWidth,
         halfHeight,
         halfDepth,
         -halfWidth,
         -halfHeight,
         halfDepth,
         halfWidth,
         -halfHeight,
         halfDepth,
         halfWidth,
         halfHeight,
         halfDepth
      );
      emitFace(
         matrix,
         buffer,
         u0,
         v0,
         u1,
         v1,
         red,
         green,
         blue,
         alpha,
         BACK_FACE_SHADE * brightness,
         halfWidth,
         halfHeight,
         -halfDepth,
         halfWidth,
         -halfHeight,
         -halfDepth,
         -halfWidth,
         -halfHeight,
         -halfDepth,
         -halfWidth,
         halfHeight,
         -halfDepth
      );
      emitFace(
         matrix,
         buffer,
         u0,
         v0,
         u1,
         v1,
         red,
         green,
         blue,
         alpha,
         RIGHT_FACE_SHADE * brightness,
         halfWidth,
         halfHeight,
         halfDepth,
         halfWidth,
         -halfHeight,
         halfDepth,
         halfWidth,
         -halfHeight,
         -halfDepth,
         halfWidth,
         halfHeight,
         -halfDepth
      );
      emitFace(
         matrix,
         buffer,
         u0,
         v0,
         u1,
         v1,
         red,
         green,
         blue,
         alpha,
         LEFT_FACE_SHADE * brightness,
         -halfWidth,
         halfHeight,
         -halfDepth,
         -halfWidth,
         -halfHeight,
         -halfDepth,
         -halfWidth,
         -halfHeight,
         halfDepth,
         -halfWidth,
         halfHeight,
         halfDepth
      );
      poseStack.popPose();
   }

   private static void initializeGeometry() {
      addBox(0.0F, 0.0F, 0.0F, CORE_FRAME_WIDTH, CORE_FRAME_HEIGHT, CORE_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, CORE_FRAME_U_END, CORE_FRAME_V_END, 0);
      addBox(0.0F, UPPER_FRAME_CENTER_Y, UPPER_FRAME_CENTER_Z, UPPER_FRAME_WIDTH, UPPER_FRAME_HEIGHT, UPPER_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, UPPER_FRAME_U_START, 0.0F, UPPER_FRAME_U_END, UPPER_FRAME_V_END, 0);
      addBox(0.0F, TOP_FRAME_CENTER_Y, TOP_FRAME_CENTER_Z, TOP_FRAME_WIDTH, TOP_FRAME_HEIGHT, TOP_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, 0.0F, TOP_FRAME_V_START, TOP_FRAME_U_END, TOP_FRAME_V_END, 0);
      addBox(0.0F, LOWER_FRAME_CENTER_Y, 0.0F, LOWER_FRAME_WIDTH, LOWER_FRAME_HEIGHT, LOWER_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, LOWER_FRAME_U_START, LOWER_FRAME_V_START, LOWER_FRAME_U_END, LOWER_FRAME_V_END, 0);

      for (int armIndex = 0; armIndex < 4; armIndex++) {
         float yaw = ARM_BASE_YAW_DEGREES + ARM_YAW_STEP_DEGREES * armIndex;
         double angleRadians = Math.toRadians(yaw);
         float directionX = (float)(-Math.sin(angleRadians));
         float directionZ = (float)Math.cos(angleRadians);
         addBox(
            directionX * RADIAL_ARM_CENTER_X,
            RADIAL_ARM_CENTER_Y,
            directionZ * RADIAL_ARM_CENTER_Z,
            RADIAL_ARM_WIDTH,
            RADIAL_ARM_HEIGHT,
            RADIAL_ARM_DEPTH,
            yaw,
            0.0F,
            0.0F,
            0.0F,
            RADIAL_ARM_V_START,
            RADIAL_ARM_U_END,
            RADIAL_ARM_V_END,
            0
         );
         float rotorX = directionX * ROTOR_RADIAL_X;
         float rotorZ = directionZ * ROTOR_RADIAL_Z;
         addBox(rotorX, ROTOR_SUPPORT_CENTER_Y, rotorZ, ROTOR_SUPPORT_WIDTH, ROTOR_SUPPORT_HEIGHT, ROTOR_SUPPORT_DEPTH, yaw, 0.0F, 0.0F, ROTOR_SUPPORT_U_START, 0.0F, ROTOR_SUPPORT_U_END, ROTOR_SUPPORT_V_END, 0);
         rotorCenters[armIndex][0] = rotorX;
         rotorCenters[armIndex][1] = ROTOR_CENTER_Y;
         rotorCenters[armIndex][2] = rotorZ;
         if (directionZ < 0.0F) {
            addBox(
               directionX * REAR_STATE_DETAIL_CENTER_X,
               REAR_STATE_DETAIL_CENTER_Y,
               directionZ * REAR_STATE_DETAIL_CENTER_Z,
               REAR_STATE_DETAIL_WIDTH,
               REAR_STATE_DETAIL_HEIGHT,
               REAR_STATE_DETAIL_DEPTH,
               yaw,
               0.0F,
               0.0F,
               REAR_STATE_DETAIL_U_START,
               0.0F,
               REAR_STATE_DETAIL_U_END,
               REAR_STATE_DETAIL_V_END,
               5
            );
         }
      }

      for (int rotorIndex = 0; rotorIndex < 4; rotorIndex++) {
         int rotorGroup = 1 + rotorIndex;
         addBox(0.0F, 0.0F, 0.0F, LONGITUDINAL_ROTOR_BLADE_WIDTH, LONGITUDINAL_ROTOR_BLADE_HEIGHT, LONGITUDINAL_ROTOR_BLADE_DEPTH, 0.0F, 0.0F, LONGITUDINAL_ROTOR_BLADE_ROLL_DEGREES, LONGITUDINAL_ROTOR_BLADE_U_START, 0.0F, LONGITUDINAL_ROTOR_BLADE_U_END, LONGITUDINAL_ROTOR_BLADE_V_END, rotorGroup);
         addBox(0.0F, 0.0F, 0.0F, TRANSVERSE_ROTOR_BLADE_WIDTH, TRANSVERSE_ROTOR_BLADE_HEIGHT, TRANSVERSE_ROTOR_BLADE_DEPTH, 0.0F, 0.0F, 0.0F, TRANSVERSE_ROTOR_BLADE_U_START, TRANSVERSE_ROTOR_BLADE_V_START, TRANSVERSE_ROTOR_BLADE_U_END, TRANSVERSE_ROTOR_BLADE_V_END, rotorGroup);
         addBox(0.0F, ROTOR_HUB_CENTER_Y, 0.0F, ROTOR_HUB_WIDTH, ROTOR_HUB_HEIGHT, ROTOR_HUB_DEPTH, 0.0F, 0.0F, 0.0F, ROTOR_HUB_U_START, ROTOR_HUB_V_START, ROTOR_HUB_U_END, ROTOR_HUB_V_END, rotorGroup);
      }

      addBox(0.0F, FRONT_PITCHED_FRAME_CENTER_Y, FRONT_PITCHED_FRAME_CENTER_Z, FRONT_PITCHED_FRAME_WIDTH, FRONT_PITCHED_FRAME_HEIGHT, FRONT_PITCHED_FRAME_DEPTH, 0.0F, FRONT_PITCHED_FRAME_PITCH_DEGREES, 0.0F, FRONT_PITCHED_FRAME_U_START, 0.0F, FRONT_PITCHED_FRAME_U_END, FRONT_PITCHED_FRAME_V_END, 0);
      addBox(0.0F, FRONT_ACCENT_CENTER_Y, FRONT_ACCENT_CENTER_Z, FRONT_ACCENT_WIDTH, FRONT_ACCENT_HEIGHT, FRONT_ACCENT_DEPTH, 0.0F, FRONT_ACCENT_PITCH_DEGREES, 0.0F, FRONT_ACCENT_U_START, FRONT_ACCENT_V_START, FRONT_ACCENT_U_END, FRONT_ACCENT_V_END, 6);
      addBox(OFFSET_REAR_PITCHED_FRAME_CENTER_X, OFFSET_REAR_PITCHED_FRAME_CENTER_Y, OFFSET_REAR_PITCHED_FRAME_CENTER_Z, OFFSET_REAR_PITCHED_FRAME_WIDTH, OFFSET_REAR_PITCHED_FRAME_HEIGHT, OFFSET_REAR_PITCHED_FRAME_DEPTH, 0.0F, OFFSET_REAR_PITCHED_FRAME_PITCH_DEGREES, 0.0F, OFFSET_REAR_PITCHED_FRAME_U_START, 0.0F, OFFSET_REAR_PITCHED_FRAME_U_END, OFFSET_REAR_PITCHED_FRAME_V_END, 0);
      addBox(0.0F, LOWER_CENTRAL_FRAME_CENTER_Y, LOWER_CENTRAL_FRAME_CENTER_Z, LOWER_CENTRAL_FRAME_WIDTH, LOWER_CENTRAL_FRAME_HEIGHT, LOWER_CENTRAL_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, LOWER_CENTRAL_FRAME_U_START, LOWER_CENTRAL_FRAME_V_START, LOWER_CENTRAL_FRAME_U_END, LOWER_CENTRAL_FRAME_V_END, 0);
      addBox(0.0F, LOWER_FRONT_FRAME_CENTER_Y, LOWER_FRONT_FRAME_CENTER_Z, LOWER_FRONT_FRAME_WIDTH, LOWER_FRONT_FRAME_HEIGHT, LOWER_FRONT_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, LOWER_FRONT_FRAME_U_START, LOWER_FRONT_FRAME_V_START, LOWER_FRONT_FRAME_U_END, LOWER_FRONT_FRAME_V_END, 0);
      addBox(0.0F, LOWER_FRONT_TIP_CENTER_Y, LOWER_FRONT_TIP_CENTER_Z, LOWER_FRONT_TIP_WIDTH, LOWER_FRONT_TIP_HEIGHT, LOWER_FRONT_TIP_DEPTH, 0.0F, 0.0F, 0.0F, LOWER_FRONT_TIP_U_START, LOWER_FRONT_TIP_V_START, LOWER_FRONT_TIP_U_END, LOWER_FRONT_TIP_V_END, 0);
      addBox(0.0F, REAR_HORIZONTAL_FRAME_CENTER_Y, REAR_HORIZONTAL_FRAME_CENTER_Z, REAR_HORIZONTAL_FRAME_WIDTH, REAR_HORIZONTAL_FRAME_HEIGHT, REAR_HORIZONTAL_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, REAR_HORIZONTAL_FRAME_U_START, REAR_HORIZONTAL_FRAME_V_START, REAR_HORIZONTAL_FRAME_U_END, REAR_HORIZONTAL_FRAME_V_END, 0);
      addBox(0.0F, REAR_VERTICAL_FRAME_CENTER_Y, REAR_VERTICAL_FRAME_CENTER_Z, REAR_VERTICAL_FRAME_WIDTH, REAR_VERTICAL_FRAME_HEIGHT, REAR_VERTICAL_FRAME_DEPTH, 0.0F, 0.0F, 0.0F, REAR_VERTICAL_FRAME_U_START, REAR_VERTICAL_FRAME_V_START, REAR_VERTICAL_FRAME_U_END, REAR_VERTICAL_FRAME_V_END, 0);
   }

   private static void addBox(
      float centerX,
      float centerY,
      float centerZ,
      float width,
      float height,
      float depth,
      float yaw,
      float pitch,
      float roll,
      float u0,
      float v0,
      float u1,
      float v1,
      int group
   ) {
      boxes.add(
         new sg.FpvDroneBoxModel.Box(
            centerX,
            centerY,
            centerZ,
            width,
            height,
            depth,
            yaw,
            pitch,
            roll,
            u0,
            v0,
            u1,
            v1,
            group
         )
      );
   }

   private FpvDroneBoxModel() {
   }

   public record Box(
      float cx, float cy, float cz, float sx, float sy, float sz, float yaw, float pitch, float roll, float u0, float v0, float u1, float v1, int group
   ) {
   }
}

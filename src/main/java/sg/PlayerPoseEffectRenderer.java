package sg;

import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBInstancedArrays;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

public final class PlayerPoseEffectRenderer {
   private static final float IН = 0.9375F;
   private static final Matrix4f poseMatrix = new Matrix4f();
   private static final Matrix4f partMatrix = new Matrix4f();
   private static final Vector3f scratchVector = new Vector3f();
   private static final float[] partOrigin = new float[3];
   private static final float[] partAxes = new float[9];
   private static VertexBuffer fallbackVertexBuffer;
   private static final int о4 = 20;
   private static final int оц = 4096;
   private static int instanceVertexArray;
   private static int staticVertexBuffer;
   private static int instanceVertexBuffer;
   private static int staticVertexCount;
   private static FloatBuffer instanceData;
   static final int о诶 = 1;
   private static final FloatBuffer matrixBuffer = BufferUtils.createFloatBuffer(16);
   private static final float[][] boxEdges = new float[][]{
      {0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.BOTTOM_FRONT_EDGE_Z_SIDE},
      {0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.TOP_BACK_EDGE_Y_SIDE, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, sg.PlayerPoseEffectRenderer.TOP_FRONT_EDGE_Y_SIDE, 0.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.TOP_FRONT_EDGE_Z_SIDE},
      {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, sg.PlayerPoseEffectRenderer.BOTTOM_RIGHT_EDGE_X_SIDE, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.TOP_LEFT_EDGE_Y_SIDE, 0.0F},
      {1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, sg.PlayerPoseEffectRenderer.TOP_RIGHT_EDGE_X_SIDE, 0.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.TOP_RIGHT_EDGE_Y_SIDE, 0.0F},
      {0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, sg.PlayerPoseEffectRenderer.BACK_RIGHT_EDGE_X_SIDE, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.FRONT_LEFT_EDGE_Z_SIDE},
      {1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, sg.PlayerPoseEffectRenderer.FRONT_RIGHT_EDGE_X_SIDE, 0.0F, 0.0F, 0.0F, 0.0F, sg.PlayerPoseEffectRenderer.FRONT_RIGHT_EDGE_Z_SIDE}
   };
   private static final float[][] boxFaces = new float[][]{
      {0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F},
      {1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F}
   };
   private static final float[] segmentOrigin = new float[3];
   private static final float[] segmentAxis = new float[3];
   private static final float[] segmentSide = new float[3];
   private static final float IИ = 0.9985F;
   private static final LongOpenHashSet visitedPositions = new LongOpenHashSet();
   private static final ArrayList<sg.PlayerPoseCache.Pose3D> uniquePoses = new ArrayList<>();
   private static final float MIN_EFFECT_OPACITY = 0.004F;
   private static final long DASH_WORLD_TIME_PERIOD = 24000L;
   private static final float DASH_TIME_SCALE = 0.05F;
   private static final float STROKE_DASH_PERIOD = 0.3F;
   private static final float STROKE_DASH_DUTY = 0.55F;
   private static final float START_CAP_WIDTH = 3.2F;
   private static final float END_CAP_WIDTH = 3.2F;
   private static final float FACE_FIRST_AXIS_MODE = 3.0F;
   private static final float FACE_FIRST_SIDE_SIGN = -1.0F;
   private static final float FACE_SECOND_AXIS_MODE = 3.0F;
   private static final float FACE_SECOND_SIDE_SIGN = -1.0F;
   private static final float FACE_THIRD_AXIS_MODE = 3.0F;
   private static final float FACE_FOURTH_AXIS_MODE = 3.0F;
   private static final int STATIC_BIND_TARGET = 34962;
   private static final int STATIC_UPLOAD_TARGET = 34962;
   private static final int STATIC_USAGE = 35044;
   private static final String LOCAL_ATTRIBUTE = "aLocal";
   private static final String AXIS_ATTRIBUTE = "aAxis";
   private static final String SIDE_ATTRIBUTE = "aSide";
   private static final int INSTANCE_BIND_TARGET = 34962;
   private static final int INSTANCE_ALLOCATE_TARGET = 34962;
   private static final long INSTANCE_BUFFER_BYTES = 327680L;
   private static final int INSTANCE_USAGE = 35048;
   private static final String MATRIX_ROW_ZERO_ATTRIBUTE = "iMat0";
   private static final String MATRIX_ROW_ONE_ATTRIBUTE = "iMat1";
   private static final String MATRIX_ROW_TWO_ATTRIBUTE = "iMat2";
   private static final String MINIMUM_ATTRIBUTE = "iMin";
   private static final String MAXIMUM_ATTRIBUTE = "iMax";
   private static final int INITIALIZE_UNBIND_TARGET = 34962;
   private static final int SECONDARY_GROUP_COLOR = 65280;
   private static final int INSTANCE_FLOAT_CAPACITY = 81920;
   private static final long INSTANCE_POSITION_X_MASK = 67108863L;
   private static final long INSTANCE_POSITION_Z_MASK = 67108863L;
   private static final long INSTANCE_POSITION_Y_MASK = 4095L;
   private static final int SCRATCH_INSTANCE_FLOAT_CAPACITY = 81920;
   private static final float PART_TRANSLATE_X_DIVISOR = 16.0F;
   private static final float PART_TRANSLATE_Y_DIVISOR = 16.0F;
   private static final float PART_TRANSLATE_Z_DIVISOR = 16.0F;
   private static final float PART_MIN_X_DIVISOR = 16.0F;
   private static final float PART_MIN_Y_DIVISOR = 16.0F;
   private static final float PART_MIN_Z_DIVISOR = 16.0F;
   private static final float PART_MAX_X_DIVISOR = 16.0F;
   private static final float PART_MAX_Y_DIVISOR = 16.0F;
   private static final float PART_MAX_Z_DIVISOR = 16.0F;
   private static final float INSTANCED_FILL_ALPHA_RATIO = 0.1F;
   private static final float INSTANCED_EDGE_ALPHA_RATIO = 0.5F;
   private static final float RED_DIVISOR = 255.0F;
   private static final float GREEN_DIVISOR = 255.0F;
   private static final float BLUE_DIVISOR = 255.0F;
   private static final float INSTANCE_DASH_PERIOD = 0.3F;
   private static final float INSTANCE_DASH_DUTY = 0.55F;
   private static final int UPLOAD_BIND_TARGET = 34962;
   private static final int UPLOAD_TARGET = 34962;
   private static final int DRAW_UNBIND_TARGET = 34962;
   private static final long STROKE_POSITION_X_MASK = 67108863L;
   private static final long STROKE_POSITION_Z_MASK = 67108863L;
   private static final long STROKE_POSITION_Y_MASK = 4095L;
   private static final int STROKE_SECONDARY_GROUP_COLOR = 65280;
   private static final float STROKE_FILL_ALPHA_RATIO = 0.1F;
   private static final float STROKE_EDGE_ALPHA_RATIO = 0.5F;
   private static final float POSITION_CAMERA_BIAS = 0.9985F;
   private static final float DIRECTION_CAMERA_BIAS = 0.9985F;
   private static final float FACE_FIRST_U = -3.0F;
   private static final float FACE_FIRST_V = -1.0F;
   private static final float FACE_SECOND_U = -3.0F;
   private static final float FACE_THIRD_U = -2.2F;
   private static final float FACE_FOURTH_U = -2.2F;
   private static final float FACE_FOURTH_V = -1.0F;
   private static final float MIN_EDGE_LENGTH = 1.0E-5F;
   private static final float MAX_EDGE_CAP_LENGTH = 0.55F;
   private static final float EDGE_CAP_LENGTH_RATIO = 0.3F;
   private static final float MIN_SIDE_LENGTH = 1.0E-5F;
   private static final float MIN_SPLIT_CAP_LENGTH = 1.0E-4F;
   private static final float UNSPLIT_CAP_WIDTH = 3.2F;
   private static final float UNSPLIT_SOLID_U = -1.0F;
   private static final float SPLIT_START_CAP_WIDTH = 3.2F;
   private static final float START_CAP_SOLID_U = -1.0F;
   private static final float SPLIT_END_CAP_WIDTH = 3.2F;
   private static final float END_CAP_SOLID_U = -1.0F;
   private static final float START_HALF_WIDTH_SCALE = 0.5F;
   private static final float END_HALF_WIDTH_SCALE = 0.5F;
   private static final float START_SOLID_U_THRESHOLD = -0.5F;
   private static final float START_SOLID_U = -1.0F;
   private static final float END_SOLID_U_THRESHOLD = -0.5F;
   private static final float END_SOLID_U = -1.0F;
   private static final float START_NEGATIVE_SIDE_V = -1.0F;
   private static final float END_NEGATIVE_SIDE_V = -1.0F;
   private static final long FALLBACK_POSITION_X_MASK = 67108863L;
   private static final long FALLBACK_POSITION_Z_MASK = 67108863L;
   private static final long FALLBACK_POSITION_Y_MASK = 4095L;
   private static final float FALLBACK_FILL_ALPHA_RATIO = 0.1F;
   private static final float FALLBACK_EDGE_ALPHA_RATIO = 0.5F;
   private static final int FALLBACK_SECONDARY_GROUP_COLOR = 65280;
   private static final float CROUCH_OFFSET_PIXELS = -2.0F;
   private static final float CROUCH_OFFSET_DIVISOR = 16.0F;
   private static final float BODY_YAW_OFFSET_DEGREES = 180.0F;
   private static final float FLYING_PITCH_OFFSET_DEGREES = -90.0F;
   private static final float SPIN_PITCH_OFFSET_DEGREES = -90.0F;
   private static final float SPIN_YAW_DEGREES_PER_TICK = -75.0F;
   private static final float WATER_SWIM_PITCH_OFFSET_DEGREES = -90.0F;
   private static final float SWIM_PITCH_DEGREES = -90.0F;
   private static final float SWIM_TRANSLATE_Y = -1.0F;
   private static final float SWIM_TRANSLATE_Z = 0.3F;
   private static final float MODEL_FLIP_X = -1.0F;
   private static final float MODEL_FLIP_Y = -1.0F;
   private static final float PLAYER_MODEL_SCALE = 0.9375F;
   private static final float MODEL_TRANSLATE_Y = -1.501F;
   private static final float MAX_PART_HALF_WIDTH = 0.6F;
   private static final float PART_X_CENTER_SCALE = 0.5F;
   private static final float PART_Z_CENTER_SCALE = 0.5F;
   private static final float BOX_TRANSLATE_X_DIVISOR = 16.0F;
   private static final float BOX_TRANSLATE_Y_DIVISOR = 16.0F;
   private static final float BOX_TRANSLATE_Z_DIVISOR = 16.0F;
   private static final float BOX_ORIGIN_X_DIVISOR = 16.0F;
   private static final float BOX_ORIGIN_Y_DIVISOR = 16.0F;
   private static final float BOX_ORIGIN_Z_DIVISOR = 16.0F;
   private static final float BOX_AXIS_X_DIVISOR = 16.0F;
   private static final float BOX_AXIS_Y_DIVISOR = 16.0F;
   private static final float BOX_AXIS_Z_DIVISOR = 16.0F;
   private static final float BOTTOM_FRONT_EDGE_Z_SIDE = -1.0F;
   private static final float TOP_BACK_EDGE_Y_SIDE = -1.0F;
   private static final float TOP_FRONT_EDGE_Y_SIDE = -1.0F;
   private static final float TOP_FRONT_EDGE_Z_SIDE = -1.0F;
   private static final float BOTTOM_RIGHT_EDGE_X_SIDE = -1.0F;
   private static final float TOP_LEFT_EDGE_Y_SIDE = -1.0F;
   private static final float TOP_RIGHT_EDGE_X_SIDE = -1.0F;
   private static final float TOP_RIGHT_EDGE_Y_SIDE = -1.0F;
   private static final float BACK_RIGHT_EDGE_X_SIDE = -1.0F;
   private static final float FRONT_LEFT_EDGE_Z_SIDE = -1.0F;
   private static final float FRONT_RIGHT_EDGE_X_SIDE = -1.0F;
   private static final float FRONT_RIGHT_EDGE_Z_SIDE = -1.0F;

   static int collectPartInstances(Iterable<sg.PlayerPoseCache.Pose3D> poses, Vec3 cameraPosition, int group) {
      if (instanceData == null) {
         instanceData = MemoryUtil.memAllocFloat(INSTANCE_FLOAT_CAPACITY);
      }

      instanceData.clear();
      visitedPositions.clear();
      int instanceCount = 0;

      for (sg.PlayerPoseCache.Pose3D pose : poses) {
         if (group < 0 || pose.effectGroup == group) {
            long positionKey = ((long)Math.floor(pose.x) & INSTANCE_POSITION_X_MASK) << 38
               | ((long)Math.floor(pose.z) & INSTANCE_POSITION_Z_MASK) << 12
               | (long)Math.floor(pose.y) & INSTANCE_POSITION_Y_MASK;
            if (visitedPositions.add(positionKey)) {
               setPoseTransform(
                  pose,
                  (float)(pose.x - cameraPosition.x),
                  (float)(pose.y - cameraPosition.y),
                  (float)(pose.z - cameraPosition.z),
                  poseMatrix
               );

               for (int partIndex = 0; partIndex < 6 && instanceCount < 4096; partIndex++) {
                  if (appendPartInstance(pose, partIndex, instanceData)) {
                     instanceCount++;
                  }
               }
            }
         }
      }

      instanceData.flip();
      return instanceCount;
   }

   static void drawInstances(
      int instanceCount,
      float dashTravel,
      float pixelScale,
      int color,
      float fillAlpha,
      float edgeAlpha,
      float capAlpha,
      boolean throughWalls
   ) {
      drawInstancePasses(
         instanceCount,
         dashTravel,
         pixelScale,
         color,
         fillAlpha,
         edgeAlpha,
         capAlpha,
         throughWalls,
         true
      );
   }

   private static void emitStrokeSegment(
      BufferBuilder builder,
      float start,
      float end,
      float width,
      float pixelScale,
      int color,
      float solidSelector
   ) {
      float startX = segmentOrigin[0] + segmentAxis[0] * start;
      float startY = segmentOrigin[1] + segmentAxis[1] * start;
      float startZ = segmentOrigin[2] + segmentAxis[2] * start;
      float endX = segmentOrigin[0] + segmentAxis[0] * end;
      float endY = segmentOrigin[1] + segmentAxis[1] * end;
      float endZ = segmentOrigin[2] + segmentAxis[2] * end;
      float startHalfWidth = width
         * pixelScale
         * (float)Math.sqrt(
            startX * startX
               + startY * startY
               + startZ * startZ
         )
         * START_HALF_WIDTH_SCALE;
      float endHalfWidth = width
         * pixelScale
         * (float)Math.sqrt(
            endX * endX
               + endY * endY
               + endZ * endZ
         )
         * END_HALF_WIDTH_SCALE;
      float startU = solidSelector < START_SOLID_U_THRESHOLD ? START_SOLID_U : start;
      float endU = solidSelector < END_SOLID_U_THRESHOLD ? END_SOLID_U : end;
      builder.addVertex(
            startX - segmentSide[0] * startHalfWidth,
            startY - segmentSide[1] * startHalfWidth,
            startZ - segmentSide[2] * startHalfWidth
         )
         .setUv(startU, START_NEGATIVE_SIDE_V)
         .setColor(color);
      builder.addVertex(
            startX + segmentSide[0] * startHalfWidth,
            startY + segmentSide[1] * startHalfWidth,
            startZ + segmentSide[2] * startHalfWidth
         )
         .setUv(startU, 1.0F)
         .setColor(color);
      builder.addVertex(
            endX + segmentSide[0] * endHalfWidth,
            endY + segmentSide[1] * endHalfWidth,
            endZ + segmentSide[2] * endHalfWidth
         )
         .setUv(endU, 1.0F)
         .setColor(color);
      builder.addVertex(
            endX - segmentSide[0] * endHalfWidth,
            endY - segmentSide[1] * endHalfWidth,
            endZ - segmentSide[2] * endHalfWidth
         )
         .setUv(endU, END_NEGATIVE_SIDE_V)
         .setColor(color);
   }

   private static void drawFallbackBuffer(RenderType renderType) {
      renderType.setupRenderState();
      fallbackVertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
      renderType.clearRenderState();
   }

   private static void emitStrokeEdge(
      BufferBuilder builder,
      float[] edge,
      int edgeColor,
      int capColor,
      float pixelScale
   ) {
      transformBoxPosition(segmentOrigin, edge[0], edge[1], edge[2]);
      transformBoxDirection(
         segmentAxis,
         edge[3] - edge[0],
         edge[4] - edge[1],
         edge[5] - edge[2]
      );
      float edgeLength = (float)Math.sqrt(segmentAxis[0] * segmentAxis[0] + segmentAxis[1] * segmentAxis[1] + segmentAxis[2] * segmentAxis[2]);
      if (!(edgeLength < MIN_EDGE_LENGTH)) {
         segmentAxis[0] = segmentAxis[0] / edgeLength;
         segmentAxis[1] = segmentAxis[1] / edgeLength;
         segmentAxis[2] = segmentAxis[2] / edgeLength;
         float capLength = Math.min(MAX_EDGE_CAP_LENGTH, edgeLength * EDGE_CAP_LENGTH_RATIO);

         for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
            int sideOffset = sideIndex == 0 ? 6 : 9;
            transformBoxDirection(
               segmentSide,
               edge[sideOffset],
               edge[sideOffset + 1],
               edge[sideOffset + 2]
            );
            float sideLength = (float)Math.sqrt(segmentSide[0] * segmentSide[0] + segmentSide[1] * segmentSide[1] + segmentSide[2] * segmentSide[2]);
            if (!(sideLength < MIN_SIDE_LENGTH)) {
               segmentSide[0] = segmentSide[0] / sideLength;
               segmentSide[1] = segmentSide[1] / sideLength;
               segmentSide[2] = segmentSide[2] / sideLength;
               if (capLength <= MIN_SPLIT_CAP_LENGTH) {
                  emitStrokeSegment(builder, 0.0F, edgeLength, UNSPLIT_CAP_WIDTH, pixelScale, capColor, UNSPLIT_SOLID_U);
               } else {
                  emitStrokeSegment(builder, 0.0F, capLength, SPLIT_START_CAP_WIDTH, pixelScale, capColor, START_CAP_SOLID_U);
                  emitStrokeSegment(
                     builder,
                     edgeLength - capLength,
                     edgeLength,
                     SPLIT_END_CAP_WIDTH,
                     pixelScale,
                     capColor,
                     END_CAP_SOLID_U
                  );
                  emitStrokeSegment(
                     builder,
                     capLength,
                     edgeLength - capLength,
                     2.0F,
                     pixelScale,
                     edgeColor,
                     0.0F
                  );
               }
            }
         }
      }
   }

   private static void drawStrokeBuffer(float dashTravel, boolean throughWalls) {
      CompiledShaderProgram program = sg.EspStrokeShaders.stroke(dashTravel, STROKE_DASH_PERIOD, STROKE_DASH_DUTY);
      if (program != null) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         if (throughWalls) {
            RenderSystem.depthFunc(516);
            fallbackVertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), program);
         }

         RenderSystem.depthFunc(515);
         fallbackVertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), program);
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   static int remainingInstanceCapacity() {
      return instanceData == null ? 4096 : instanceData.remaining() / 20;
   }

   static boolean appendPartInstance(sg.PlayerPoseCache.Pose3D pose, int partIndex, FloatBuffer output) {
      if (pose.sleeping) {
         return false;
      } else {
         int partOffset = partIndex * 12;
         if (!(pose.partData[partOffset + 9] - pose.partData[partOffset + 6] <= 0.0F)
            && !(pose.partData[partOffset + 10] - pose.partData[partOffset + 7] <= 0.0F)
            && !(pose.partData[partOffset + 11] - pose.partData[partOffset + 8] <= 0.0F)) {
            partMatrix.set(poseMatrix);
            partMatrix.translate(
               pose.partData[partOffset] / PART_TRANSLATE_X_DIVISOR,
               pose.partData[partOffset + 1] / PART_TRANSLATE_Y_DIVISOR,
               pose.partData[partOffset + 2] / PART_TRANSLATE_Z_DIVISOR
            );
            partMatrix.rotateZ(pose.partData[partOffset + 5]);
            partMatrix.rotateY(pose.partData[partOffset + 4]);
            partMatrix.rotateX(pose.partData[partOffset + 3]);
            output.put(partMatrix.m00()).put(partMatrix.m10()).put(partMatrix.m20()).put(partMatrix.m30());
            output.put(partMatrix.m01()).put(partMatrix.m11()).put(partMatrix.m21()).put(partMatrix.m31());
            output.put(partMatrix.m02()).put(partMatrix.m12()).put(partMatrix.m22()).put(partMatrix.m32());
            output.put(pose.partData[partOffset + 6] / PART_MIN_X_DIVISOR)
               .put(pose.partData[partOffset + 7] / PART_MIN_Y_DIVISOR)
               .put(pose.partData[partOffset + 8] / PART_MIN_Z_DIVISOR)
               .put(1.0F);
            output.put(pose.partData[partOffset + 9] / PART_MAX_X_DIVISOR)
               .put(pose.partData[partOffset + 10] / PART_MAX_Y_DIVISOR)
               .put(pose.partData[partOffset + 11] / PART_MAX_Z_DIVISOR)
               .put(1.0F);
            return true;
         } else {
            return false;
         }
      }
   }

   static int collectAllPartInstances(Iterable<sg.PlayerPoseCache.Pose3D> poses, Vec3 cameraPosition) {
      return collectPartInstances(poses, cameraPosition, -1);
   }

   static boolean canUseInstancing() {
      return !sg.EspStrokeShaders.instancingFailed();
   }

   static void setPoseTransform(
      sg.PlayerPoseCache.Pose3D pose,
      float x,
      float y,
      float z,
      Matrix4f matrix
   ) {
      float crouchOffset = pose.crouching ? pose.scale * CROUCH_OFFSET_PIXELS / CROUCH_OFFSET_DIVISOR : 0.0F;
      matrix.translation(x, y + crouchOffset, z);
      matrix.scale(pose.scale);
      matrix.rotateY((float)Math.toRadians(BODY_YAW_OFFSET_DEGREES - pose.bodyYaw));
      if (pose.fallFlying) {
         if (!pose.autoSpinAttack) {
            matrix.rotateX((float)Math.toRadians(pose.fallFlyingScale * (FLYING_PITCH_OFFSET_DEGREES - pose.pitch)));
         }

         if (pose.applyFlyingYaw) {
            matrix.rotateY(pose.flyingYaw);
         }
      } else if (pose.autoSpinAttack) {
         matrix.rotateX((float)Math.toRadians(SPIN_PITCH_OFFSET_DEGREES - pose.pitch));
         matrix.rotateY((float)Math.toRadians(pose.ageInTicks * SPIN_YAW_DEGREES_PER_TICK));
      } else if (pose.swimAmount > 0.0F) {
         float swimPitch = pose.inWater ? WATER_SWIM_PITCH_OFFSET_DEGREES - pose.pitch : SWIM_PITCH_DEGREES;
         matrix.rotateX((float)Math.toRadians(Mth.lerp(pose.swimAmount, 0.0F, swimPitch)));
         if (pose.visuallySwimming) {
            matrix.translate(0.0F, SWIM_TRANSLATE_Y, SWIM_TRANSLATE_Z);
         }
      }

      matrix.scale(MODEL_FLIP_X, MODEL_FLIP_Y, 1.0F);
      matrix.scale(PLAYER_MODEL_SCALE);
      matrix.translate(0.0F, MODEL_TRANSLATE_Y, 0.0F);
   }

   static boolean computePartBox(
      sg.PlayerPoseCache.Pose3D pose,
      int partIndex,
      Matrix4f matrix,
      float halfWidthOverride,
      float[] origin,
      float[] axes
   ) {
      if (pose.sleeping) {
         return false;
      }

      int partOffset = partIndex * 12;
      float minX = pose.partData[partOffset + 6];
      float minZ = pose.partData[partOffset + 8];
      float maxX = pose.partData[partOffset + 9];
      float maxZ = pose.partData[partOffset + 11];
      if (halfWidthOverride > 0.0F) {
         float halfWidth = Math.min(halfWidthOverride, MAX_PART_HALF_WIDTH);
         float centerX = (minX + maxX) * PART_X_CENTER_SCALE;
         float centerZ = (minZ + maxZ) * PART_Z_CENTER_SCALE;
         minX = centerX - halfWidth;
         maxX = centerX + halfWidth;
         minZ = centerZ - halfWidth;
         maxZ = centerZ + halfWidth;
      }

      float width = maxX - minX;
      float height = pose.partData[partOffset + 10]
         - pose.partData[partOffset + 7];
      float depth = maxZ - minZ;
      if (!(width <= 0.0F) && !(height <= 0.0F) && !(depth <= 0.0F)) {
         partMatrix.set(matrix);
         partMatrix.translate(
            pose.partData[partOffset] / BOX_TRANSLATE_X_DIVISOR,
            pose.partData[partOffset + 1] / BOX_TRANSLATE_Y_DIVISOR,
            pose.partData[partOffset + 2] / BOX_TRANSLATE_Z_DIVISOR
         );
         partMatrix.rotateZ(pose.partData[partOffset + 5]);
         partMatrix.rotateY(pose.partData[partOffset + 4]);
         partMatrix.rotateX(pose.partData[partOffset + 3]);
         scratchVector.set(minX / BOX_ORIGIN_X_DIVISOR, pose.partData[partOffset + 7] / BOX_ORIGIN_Y_DIVISOR, minZ / BOX_ORIGIN_Z_DIVISOR);
         partMatrix.transformPosition(scratchVector);
         origin[0] = scratchVector.x;
         origin[1] = scratchVector.y;
         origin[2] = scratchVector.z;
         scratchVector.set(width / BOX_AXIS_X_DIVISOR, 0.0F, 0.0F);
         partMatrix.transformDirection(scratchVector);
         axes[0] = scratchVector.x;
         axes[1] = scratchVector.y;
         axes[2] = scratchVector.z;
         scratchVector.set(0.0F, height / BOX_AXIS_Y_DIVISOR, 0.0F);
         partMatrix.transformDirection(scratchVector);
         axes[3] = scratchVector.x;
         axes[4] = scratchVector.y;
         axes[5] = scratchVector.z;
         scratchVector.set(0.0F, 0.0F, depth / BOX_AXIS_Z_DIVISOR);
         partMatrix.transformDirection(scratchVector);
         axes[6] = scratchVector.x;
         axes[7] = scratchVector.y;
         axes[8] = scratchVector.z;
         return true;
      } else {
         return false;
      }
   }

   static int groupColor(sg.RenderEffectSettings settings, int group) {
      return group == 1 ? SECONDARY_GROUP_COLOR : settings.entityEffectColor;
   }

   private static void transformBoxDirection(float[] output, float x, float y, float z) {
      for (int componentIndex = 0; componentIndex < 3; componentIndex++) {
         output[componentIndex] = (
               x * partAxes[componentIndex]
                  + y * partAxes[3 + componentIndex]
                  + z * partAxes[6 + componentIndex]
            )
            * DIRECTION_CAMERA_BIAS;
      }
   }

   static FloatBuffer instanceBuffer() {
      return instanceData;
   }

   static FloatBuffer beginInstances() {
      if (instanceData == null) {
         instanceData = MemoryUtil.memAllocFloat(SCRATCH_INSTANCE_FLOAT_CAPACITY);
      }

      instanceData.clear();
      return instanceData;
   }

   static void drawInstancePasses(
      int instanceCount,
      float dashTravel,
      float pixelScale,
      int color,
      float fillAlpha,
      float edgeAlpha,
      float capAlpha,
      boolean throughWalls,
      boolean drawVisible
   ) {
      sg.EspStrokeShaders.InstancedProgram program = sg.EspStrokeShaders.instanced();
      if (program != null) {
         initializeInstanceBuffers();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         GL20.glUseProgram(program.programId);
         RenderSystem.getModelViewMatrix().get(matrixBuffer);
         GL20.glUniformMatrix4fv(program.modelViewLocation, false, matrixBuffer);
         RenderSystem.getProjectionMatrix().get(matrixBuffer);
         GL20.glUniformMatrix4fv(program.projectionLocation, false, matrixBuffer);
         GL20.glUniform1f(program.pixelScaleLocation, pixelScale);
         GL20.glUniform3f(
            program.lineColorLocation,
            (color >> 16 & 0xFF) / RED_DIVISOR,
            (color >> 8 & 0xFF) / GREEN_DIVISOR,
            (color & 0xFF) / BLUE_DIVISOR
         );
         GL20.glUniform3f(program.alphasLocation, fillAlpha, edgeAlpha, capAlpha);
         GL20.glUniform1f(program.dashTravelLocation, dashTravel);
         GL20.glUniform1f(program.dashPeriodLocation, INSTANCE_DASH_PERIOD);
         GL20.glUniform1f(program.dashDutyLocation, INSTANCE_DASH_DUTY);
         GL30.glBindVertexArray(instanceVertexArray);
         GL15.glBindBuffer(UPLOAD_BIND_TARGET, instanceVertexBuffer);
         GL15.glBufferSubData(UPLOAD_TARGET, 0L, instanceData);
         if (throughWalls) {
            RenderSystem.depthFunc(516);
            GL31.glDrawArraysInstanced(4, 0, staticVertexCount, instanceCount);
         }

         RenderSystem.depthFunc(515);
         if (drawVisible) {
            GL31.glDrawArraysInstanced(4, 0, staticVertexCount, instanceCount);
         }

         GL30.glBindVertexArray(0);
         GL15.glBindBuffer(DRAW_UNBIND_TARGET, 0);
         GL20.glUseProgram(0);
         com.mojang.blaze3d.vertex.BufferUploader.invalidate();
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   private static void initializeInstanceBuffers() {
      if (instanceVertexArray == 0) {
         float[] vertices = buildStaticVertices();
         staticVertexCount = vertices.length / 12;
         instanceVertexArray = GL30.glGenVertexArrays();
         GL30.glBindVertexArray(instanceVertexArray);
         staticVertexBuffer = GL15.glGenBuffers();
         GL15.glBindBuffer(STATIC_BIND_TARGET, staticVertexBuffer);
         GL15.glBufferData(STATIC_UPLOAD_TARGET, vertices, STATIC_USAGE);
         int programId = sg.EspStrokeShaders.instanced().programId;
         int localLocation = GL20.glGetAttribLocation(programId, LOCAL_ATTRIBUTE);
         int axisLocation = GL20.glGetAttribLocation(programId, AXIS_ATTRIBUTE);
         int sideLocation = GL20.glGetAttribLocation(programId, SIDE_ATTRIBUTE);
         configureAttribute(localLocation, 4, 48, 0, 0);
         configureAttribute(axisLocation, 4, 48, 16, 0);
         configureAttribute(sideLocation, 4, 48, 32, 0);
         instanceVertexBuffer = GL15.glGenBuffers();
         GL15.glBindBuffer(INSTANCE_BIND_TARGET, instanceVertexBuffer);
         GL15.glBufferData(INSTANCE_ALLOCATE_TARGET, INSTANCE_BUFFER_BYTES, INSTANCE_USAGE);
         int instanceStride = 80;
         configureAttribute(GL20.glGetAttribLocation(programId, MATRIX_ROW_ZERO_ATTRIBUTE), 4, instanceStride, 0, 1);
         configureAttribute(GL20.glGetAttribLocation(programId, MATRIX_ROW_ONE_ATTRIBUTE), 4, instanceStride, 16, 1);
         configureAttribute(GL20.glGetAttribLocation(programId, MATRIX_ROW_TWO_ATTRIBUTE), 4, instanceStride, 32, 1);
         configureAttribute(GL20.glGetAttribLocation(programId, MINIMUM_ATTRIBUTE), 4, instanceStride, 48, 1);
         configureAttribute(GL20.glGetAttribLocation(programId, MAXIMUM_ATTRIBUTE), 4, instanceStride, 64, 1);
         GL30.glBindVertexArray(0);
         GL15.glBindBuffer(INITIALIZE_UNBIND_TARGET, 0);
      }
   }

   static void appendAxisAlignedInstance(
      FloatBuffer output,
      float x,
      float y,
      float z,
      float width,
      float height,
      float depth,
      boolean dashed,
      float alphaScale
   ) {
      output.put(1.0F).put(0.0F).put(0.0F).put(0.0F);
      output.put(0.0F).put(1.0F).put(0.0F).put(0.0F);
      output.put(0.0F).put(0.0F).put(1.0F).put(0.0F);
      output.put(x).put(y).put(z).put(dashed ? 1.0F : 0.0F);
      output.put(x + width)
         .put(y + height)
         .put(z + depth)
         .put(alphaScale);
   }

   static void emitStrokePoses(
      BufferBuilder builder,
      Iterable<sg.PlayerPoseCache.Pose3D> poses,
      Vec3 cameraPosition,
      int color,
      float opacity,
      float pixelScale
   ) {
      visitedPositions.clear();
      uniquePoses.clear();

      for (sg.PlayerPoseCache.Pose3D pose : poses) {
         long positionKey = ((long)Math.floor(pose.x) & STROKE_POSITION_X_MASK) << 38
            | ((long)Math.floor(pose.z) & STROKE_POSITION_Z_MASK) << 12
            | (long)Math.floor(pose.y) & STROKE_POSITION_Y_MASK;
         if (visitedPositions.add(positionKey)) {
            uniquePoses.add(pose);
         }
      }

      for (sg.PlayerPoseCache.Pose3D pose : uniquePoses) {
         int poseColor = pose.effectGroup == 1 ? STROKE_SECONDARY_GROUP_COLOR : color;
         int fillColor = sg.WorldOverlayGeometry.withAlpha(poseColor, opacity * STROKE_FILL_ALPHA_RATIO);
         int edgeColor = sg.WorldOverlayGeometry.withAlpha(poseColor, opacity * STROKE_EDGE_ALPHA_RATIO);
         int capColor = sg.WorldOverlayGeometry.withAlpha(poseColor, opacity);
         setPoseTransform(
            pose,
            (float)(pose.x - cameraPosition.x),
            (float)(pose.y - cameraPosition.y),
            (float)(pose.z - cameraPosition.z),
            poseMatrix
         );

         for (int partIndex = 0; partIndex < 6; partIndex++) {
            if (computePartBox(pose, partIndex, poseMatrix, 0.0F, partOrigin, partAxes)) {
               for (float[] face : boxFaces) {
                  emitStrokeFace(builder, face, fillColor);
               }

               for (float[] edge : boxEdges) {
                  emitStrokeEdge(
                     builder, edge, edgeColor, capColor, pixelScale
                  );
               }
            }
         }
      }
   }

   private static float[] buildStaticVertices() {
      ArrayList<float[]> vertices = new ArrayList<>();

      for (float[] edge : boxEdges) {
         float axisX = edge[3] - edge[0];
         float axisY = edge[4] - edge[1];
         float axisZ = edge[5] - edge[2];

         for (int sideIndex = 0; sideIndex < 2; sideIndex++) {
            int sideOffset = sideIndex == 0 ? 6 : 9;
            float sideX = edge[sideOffset];
            float sideY = edge[sideOffset + 1];
            float sideZ = edge[sideOffset + 2];
            appendEdgeQuad(
               vertices,
               edge,
               axisX,
               axisY,
               axisZ,
               sideX,
               sideY,
               sideZ,
               1.0F,
               START_CAP_WIDTH
            );
            appendEdgeQuad(
               vertices,
               edge,
               axisX,
               axisY,
               axisZ,
               sideX,
               sideY,
               sideZ,
               2.0F,
               END_CAP_WIDTH
            );
            appendEdgeQuad(
               vertices,
               edge,
               axisX,
               axisY,
               axisZ,
               sideX,
               sideY,
               sideZ,
               0.0F,
               2.0F
            );
         }
      }

      for (float[] face : boxFaces) {
         appendQuadTriangles(
            vertices,
            packStaticVertex(
               face[0],
               face[1],
               face[2],
               0.0F,
               face[3],
               face[4],
               face[5],
               FACE_FIRST_AXIS_MODE,
               face[6],
               face[7],
               face[8],
               FACE_FIRST_SIDE_SIGN
            ),
            packStaticVertex(
               face[0],
               face[1],
               face[2],
               1.0F,
               face[3],
               face[4],
               face[5],
               FACE_SECOND_AXIS_MODE,
               face[6],
               face[7],
               face[8],
               FACE_SECOND_SIDE_SIGN
            ),
            packStaticVertex(
               face[0],
               face[1],
               face[2],
               1.0F,
               face[3],
               face[4],
               face[5],
               FACE_THIRD_AXIS_MODE,
               face[6],
               face[7],
               face[8],
               1.0F
            ),
            packStaticVertex(
               face[0],
               face[1],
               face[2],
               0.0F,
               face[3],
               face[4],
               face[5],
               FACE_FOURTH_AXIS_MODE,
               face[6],
               face[7],
               face[8],
               1.0F
            )
         );
      }

      float[] packedVertices = new float[vertices.size() * 12];

      for (int vertexIndex = 0; vertexIndex < vertices.size(); vertexIndex++) {
         System.arraycopy(vertices.get(vertexIndex), 0, packedVertices, vertexIndex * 12, 12);
      }

      return packedVertices;
   }

   private static void emitStrokeFace(BufferBuilder builder, float[] face, int color) {
      transformBoxPosition(segmentOrigin, face[0], face[1], face[2]);
      transformBoxDirection(segmentAxis, face[3], face[4], face[5]);
      transformBoxDirection(segmentSide, face[6], face[7], face[8]);
      builder.addVertex(segmentOrigin[0], segmentOrigin[1], segmentOrigin[2]).setUv(FACE_FIRST_U, FACE_FIRST_V).setColor(color);
      builder.addVertex(segmentOrigin[0] + segmentAxis[0], segmentOrigin[1] + segmentAxis[1], segmentOrigin[2] + segmentAxis[2]).setUv(FACE_SECOND_U, 1.0F).setColor(color);
      builder.addVertex(segmentOrigin[0] + segmentAxis[0] + segmentSide[0], segmentOrigin[1] + segmentAxis[1] + segmentSide[1], segmentOrigin[2] + segmentAxis[2] + segmentSide[2]).setUv(FACE_THIRD_U, 1.0F).setColor(color);
      builder.addVertex(segmentOrigin[0] + segmentSide[0], segmentOrigin[1] + segmentSide[1], segmentOrigin[2] + segmentSide[2]).setUv(FACE_FOURTH_U, FACE_FOURTH_V).setColor(color);
   }

   public static void render(Camera camera, long worldTime, float partialTick) {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      if (settings.entityEffectEnabled) {
         Iterable<sg.PlayerPoseCache.Pose3D> poses = sg.PlayerPoseCache.advanceFrameAndGetPoses();
         float opacity = Mth.clamp(settings.entityEffectOpacity, 0.0F, 1.0F);
         if (!(opacity <= MIN_EFFECT_OPACITY)) {
            Vec3 cameraPosition = camera.getPosition();
            float pixelScale = sg.WorldOverlayGeometry.worldUnitsPerPixel();
            float dashTravel = ((float)(worldTime % DASH_WORLD_TIME_PERIOD) + partialTick) * DASH_TIME_SCALE * settings.entityEffectDashSpeed;
            if (!sg.EspStrokeShaders.instancingFailed()) {
               int groupMask = sg.PlayerPoseCache.activeGroupMask();

               for (int group = 0; group < 2; group++) {
                  if ((groupMask & 1 << group) != 0) {
                     int instanceCount = collectPartInstances(poses, cameraPosition, group);
                     if (instanceCount > 0) {
                        drawPoseInstances(
                           instanceCount,
                           dashTravel,
                           pixelScale,
                           groupColor(settings, group),
                           opacity,
                           settings.entityEffectThroughWalls
                        );
                     }
                  }
               }
            } else if (!sg.EspStrokeShaders.strokeFailed()) {
               BufferBuilder strokeBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
               emitStrokePoses(
                  strokeBuilder,
                  poses,
                  cameraPosition,
                  settings.entityEffectColor,
                  opacity,
                  pixelScale
               );
               MeshData strokeMesh = strokeBuilder.build();
               if (strokeMesh != null) {
                  if (fallbackVertexBuffer == null) {
                     fallbackVertexBuffer = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
                  }

                  fallbackVertexBuffer.bind();
                  fallbackVertexBuffer.upload(strokeMesh);
                  drawStrokeBuffer(dashTravel, settings.entityEffectThroughWalls);
                  VertexBuffer.unbind();
               }
            } else {
               BufferBuilder fallbackBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
               emitFallbackPoses(
                  fallbackBuilder,
                  poses,
                  cameraPosition,
                  settings.entityEffectColor,
                  opacity,
                  dashTravel,
                  pixelScale
               );
               MeshData fallbackMesh = fallbackBuilder.build();
               if (fallbackMesh != null) {
                  if (fallbackVertexBuffer == null) {
                     fallbackVertexBuffer = new VertexBuffer(BufferUsage.DYNAMIC_WRITE);
                  }

                  fallbackVertexBuffer.bind();
                  fallbackVertexBuffer.upload(fallbackMesh);
                  if (settings.entityEffectThroughWalls) {
                     drawFallbackBuffer(RenderType.abilityPreviewBehind());
                  }

                  drawFallbackBuffer(RenderType.abilityPreview());
                  VertexBuffer.unbind();
               }
            }
         }
      }
   }

   static void emitFallbackPoses(
      BufferBuilder builder,
      Iterable<sg.PlayerPoseCache.Pose3D> poses,
      Vec3 cameraPosition,
      int color,
      float opacity,
      float dashTravel,
      float pixelScale
   ) {
      visitedPositions.clear();
      uniquePoses.clear();

      for (sg.PlayerPoseCache.Pose3D pose : poses) {
         long positionKey = ((long)Math.floor(pose.x) & FALLBACK_POSITION_X_MASK) << 38
            | ((long)Math.floor(pose.z) & FALLBACK_POSITION_Z_MASK) << 12
            | (long)Math.floor(pose.y) & FALLBACK_POSITION_Y_MASK;
         if (visitedPositions.add(positionKey)) {
            uniquePoses.add(pose);
         }
      }

      for (sg.PlayerPoseCache.Pose3D pose : uniquePoses) {
         int fillColor = sg.WorldOverlayGeometry.withAlpha(
            poseColor(pose, color), opacity * FALLBACK_FILL_ALPHA_RATIO
         );
         emitFallbackPose(
            builder, pose, cameraPosition, fillColor, 0, 0, 0.0F, pixelScale, true
         );
      }

      for (sg.PlayerPoseCache.Pose3D pose : uniquePoses) {
         int poseColor = poseColor(pose, color);
         int edgeColor = sg.WorldOverlayGeometry.withAlpha(poseColor, opacity * FALLBACK_EDGE_ALPHA_RATIO);
         int capColor = sg.WorldOverlayGeometry.withAlpha(poseColor, opacity);
         emitFallbackPose(
            builder,
            pose,
            cameraPosition,
            0,
            edgeColor,
            capColor,
            dashTravel,
            pixelScale,
            false
         );
      }
   }

   private static void drawPoseInstances(
      int instanceCount,
      float dashTravel,
      float pixelScale,
      int color,
      float opacity,
      boolean throughWalls
   ) {
      drawInstances(
         instanceCount,
         dashTravel,
         pixelScale,
         color,
         opacity * INSTANCED_FILL_ALPHA_RATIO,
         opacity * INSTANCED_EDGE_ALPHA_RATIO,
         opacity,
         throughWalls
      );
   }

   private static float[] packStaticVertex(
      float localX,
      float localY,
      float localZ,
      float along,
      float axisX,
      float axisY,
      float axisZ,
      float mode,
      float sideX,
      float sideY,
      float sideZ,
      float signedWidth
   ) {
      return new float[]{
         localX,
         localY,
         localZ,
         along,
         axisX,
         axisY,
         axisZ,
         mode,
         sideX,
         sideY,
         sideZ,
         signedWidth
      };
   }

   private static void appendEdgeQuad(
      ArrayList<float[]> vertices,
      float[] edge,
      float axisX,
      float axisY,
      float axisZ,
      float sideX,
      float sideY,
      float sideZ,
      float mode,
      float width
   ) {
      appendQuadTriangles(
         vertices,
         packStaticVertex(
            edge[0],
            edge[1],
            edge[2],
            0.0F,
            axisX,
            axisY,
            axisZ,
            mode,
            sideX,
            sideY,
            sideZ,
            -width
         ),
         packStaticVertex(
            edge[0],
            edge[1],
            edge[2],
            0.0F,
            axisX,
            axisY,
            axisZ,
            mode,
            sideX,
            sideY,
            sideZ,
            width
         ),
         packStaticVertex(
            edge[0],
            edge[1],
            edge[2],
            1.0F,
            axisX,
            axisY,
            axisZ,
            mode,
            sideX,
            sideY,
            sideZ,
            width
         ),
         packStaticVertex(
            edge[0],
            edge[1],
            edge[2],
            1.0F,
            axisX,
            axisY,
            axisZ,
            mode,
            sideX,
            sideY,
            sideZ,
            -width
         )
      );
   }

   private static void transformBoxPosition(
      float[] output, float x, float y, float z
   ) {
      for (int componentIndex = 0; componentIndex < 3; componentIndex++) {
         output[componentIndex] = (
               partOrigin[componentIndex]
                  + x * partAxes[componentIndex]
                  + y * partAxes[3 + componentIndex]
                  + z * partAxes[6 + componentIndex]
            )
            * POSITION_CAMERA_BIAS;
      }
   }

   private static void appendQuadTriangles(
      ArrayList<float[]> vertices,
      float[] first,
      float[] second,
      float[] third,
      float[] fourth
   ) {
      vertices.add(first);
      vertices.add(second);
      vertices.add(third);
      vertices.add(first);
      vertices.add(third);
      vertices.add(fourth);
   }

   private static void emitFallbackPose(
      BufferBuilder builder,
      sg.PlayerPoseCache.Pose3D pose,
      Vec3 cameraPosition,
      int fillColor,
      int edgeColor,
      int capColor,
      float dashTravel,
      float pixelScale,
      boolean fillOnly
   ) {
      setPoseTransform(
         pose,
         (float)(pose.x - cameraPosition.x),
         (float)(pose.y - cameraPosition.y),
         (float)(pose.z - cameraPosition.z),
         poseMatrix
      );

      for (int partIndex = 0; partIndex < 6; partIndex++) {
         if (computePartBox(pose, partIndex, poseMatrix, 0.0F, partOrigin, partAxes)) {
            if (fillOnly) {
               sg.WorldOverlayGeometry.appendBoxFill(
                  builder,
                  partOrigin[0],
                  partOrigin[1],
                  partOrigin[2],
                  partAxes[0],
                  partAxes[1],
                  partAxes[2],
                  partAxes[3],
                  partAxes[4],
                  partAxes[5],
                  partAxes[6],
                  partAxes[7],
                  partAxes[8],
                  fillColor,
                  pixelScale
               );
            } else {
               sg.WorldOverlayGeometry.appendBoxOutline(
                  builder,
                  partOrigin[0],
                  partOrigin[1],
                  partOrigin[2],
                  partAxes[0],
                  partAxes[1],
                  partAxes[2],
                  partAxes[3],
                  partAxes[4],
                  partAxes[5],
                  partAxes[6],
                  partAxes[7],
                  partAxes[8],
                  edgeColor,
                  capColor,
                  dashTravel,
                  pixelScale,
                  true
               );
            }
         }
      }
   }

   public static void close() {
      if (RenderSystem.isOnRenderThread()) {
         if (fallbackVertexBuffer != null) {
            fallbackVertexBuffer.close();
            fallbackVertexBuffer = null;
         }

         if (instanceVertexArray != 0) {
            GL30.glDeleteVertexArrays(instanceVertexArray);
            GL15.glDeleteBuffers(staticVertexBuffer);
            GL15.glDeleteBuffers(instanceVertexBuffer);
            instanceVertexArray = 0;
            staticVertexBuffer = 0;
            instanceVertexBuffer = 0;
         }

         if (instanceData != null) {
            MemoryUtil.memFree(instanceData);
            instanceData = null;
         }
      }
   }

   private static int poseColor(sg.PlayerPoseCache.Pose3D pose, int fallbackColor) {
      return pose.effectGroup == 1 ? FALLBACK_SECONDARY_GROUP_COLOR : fallbackColor;
   }

   private static void configureAttribute(
      int location, int components, int stride, int offset, int divisor
   ) {
      if (location >= 0) {
         GL20.glEnableVertexAttribArray(location);
         GL20.glVertexAttribPointer(location, components, 5126, false, stride, offset);
         if (GL.getCapabilities().OpenGL33) {
            GL33.glVertexAttribDivisor(location, divisor);
         } else {
            ARBInstancedArrays.glVertexAttribDivisorARB(location, divisor);
         }
      }
   }
}

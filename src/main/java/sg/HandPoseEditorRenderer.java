package sg;

import britva.client.config.ModuleConfigSerializer;
import britva.client.module.api.Modules;
import britva.client.module.impl.render.Animations;
import britva.client.render.ColorUtils;
import britva.client.render.font.Fonts;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class HandPoseEditorRenderer {
   private static final sg.HandPoseDragController.PoseAccess POSE_ACCESS = new sg.HandPoseDragController.PoseAccess() {
      @Override
      public float getValue(boolean rightHand, int transformIndex) {
         Animations animations = sg.HandPoseEditorRenderer.getAnimations();
         return animations == null ? 0.0F : animations.getHandTransformSetting(rightHand, transformIndex).getValue();
      }

      @Override
      public void setValue(boolean rightHand, int transformIndex, float value) {
         Animations animations = sg.HandPoseEditorRenderer.getAnimations();
         if (animations != null) {
            animations.getHandTransformSetting(rightHand, transformIndex).setValue(value);
         }
      }

      @Override
      public float getDefaultValue(boolean rightHand, int transformIndex) {
         Animations animations = sg.HandPoseEditorRenderer.getAnimations();
         return animations == null
            ? (transformIndex == 6 ? 1.0F : 0.0F)
            : animations.getHandTransformSetting(rightHand, transformIndex).getDefaultValue();
      }
   };
   private static final sg.HandPoseDragController dragController = new sg.HandPoseDragController(POSE_ACCESS);
   private static long lastUpdateNanos;
   private static float minVertexX;
   private static float minVertexY;
   private static float minVertexZ;
   private static float maxVertexX;
   private static float maxVertexY;
   private static float maxVertexZ;
   private static boolean hasCapturedVertices;
   private static final int ш8 = 128;
   private static final int ш5 = 60000;
   private static final float[] projectedQuadX = new float[4];
   private static final float[] projectedQuadY = new float[4];
   private static final float[] quadUvs = new float[8];
   private static final float[] spriteUvBounds = new float[4];
   private static final float[] interpolatedUv = new float[2];
   private static final Map<VertexConsumer, sg.HandPoseEditorRenderer.Tracker> trackers = new IdentityHashMap<>();
   private static MultiBufferSource captureBuffers;
   private static final MultiBufferSource trackingBuffers = renderType -> trackers.computeIfAbsent(captureBuffers.getBuffer(renderType), consumer -> {
      sg.HandPoseEditorRenderer.Tracker tracker = new sg.HandPoseEditorRenderer.Tracker();
      tracker.delegate = consumer;
      ResourceLocation texture = renderType.britvaTexture();
      tracker.blockAtlas = TextureAtlas.LOCATION_BLOCKS.equals(texture);
      tracker.glint = texture != null && texture.getPath().contains(sg.HandPoseEditorRenderer.ENCHANTED_GLINT_TEXTURE_FRAGMENT);
      return tracker;
   });
   private static final float[] handBoundsMin = new float[4];
   private static final float[] handBoundsMax = new float[4];
   private static final long[] captureNanos = new long[2];
   private static final long[][] capturedMasks = new long[2][];
   private static final float[][] maskOccupancy = new float[2][];
   private static final long[][] hysteresisMasks = new long[2][];
   private static final long[] maskUpdateNanos = new long[2];
   private static sg.HandPoseEditorRenderer.AtlasIndex atlasIndex;
   private static final int ш衣 = 1;
   private static boolean configDirty;
   private static final sg.HandPoseEditorRenderer.Hint[] HINTS = new sg.HandPoseEditorRenderer.Hint[]{
      new sg.HandPoseEditorRenderer.Hint(sg.HandPoseEditorRenderer.RESET_TRANSLATION_HINT_KEY, sg.HandPoseEditorRenderer.RESET_TRANSLATION_HINT_DESCRIPTION),
      new sg.HandPoseEditorRenderer.Hint(sg.HandPoseEditorRenderer.RESET_ROTATION_HINT_KEY, sg.HandPoseEditorRenderer.RESET_ROTATION_HINT_DESCRIPTION),
      new sg.HandPoseEditorRenderer.Hint(sg.HandPoseEditorRenderer.SCALE_HINT_KEY, sg.HandPoseEditorRenderer.SCALE_HINT_DESCRIPTION),
      new sg.HandPoseEditorRenderer.Hint(sg.HandPoseEditorRenderer.RESET_SCALE_HINT_KEY, sg.HandPoseEditorRenderer.RESET_SCALE_HINT_DESCRIPTION),
      new sg.HandPoseEditorRenderer.Hint(sg.HandPoseEditorRenderer.RESET_BOTH_HINT_KEY, sg.HandPoseEditorRenderer.RESET_BOTH_HINT_DESCRIPTION)
   };
   private static final float йЮ = 8.0F;
   private static final float йЛ = 0.33F;
   private static final float й_ = 12.0F;
   private static final float йм = 0.6F;
   private static final float йШ = 0.55F;
   private static final float йд = 18.0F;
   private static long lastOutlineNanos;
   private static float dashPhase;
   private static float dashSpacing;
   private static final float[] segmentStart = new float[2];
   private static final float[] segmentEnd = new float[2];
   private static final float вБ = 5.0F;
   private static final float в2 = 2.2F;
   private static final float в西 = 3.1F;
   private static final float вЙ = 4.0F;
   private static final float вн = 1.1F;
   private static final long[][] cachedContourMasks = new long[2][];
   private static final List[] cachedContours = new List[2];
   private static final boolean[] deferContourRebuild = new boolean[2];
   private static final int шЪ = 128;
   private static final float вк = 0.35F;
   private static final List<sg.HandPoseEditorRenderer.OutlineLoop>[] normalizedLoops = new List[2];
   private static final long[] loopUpdateNanos = new long[2];
   private static final int[] verticalDistanceScratch = new int[16384];
   private static final String RESET_BOTH_MESSAGE = "Руки возвращены в исходное";
   private static final float INITIAL_MIN_VERTEX = Float.MAX_VALUE;
   private static final float INITIAL_MAX_VERTEX = -Float.MAX_VALUE;
   private static final float INITIAL_MIN_SCREEN_X = Float.MAX_VALUE;
   private static final float INITIAL_MIN_SCREEN_Y = Float.MAX_VALUE;
   private static final float INITIAL_MAX_SCREEN_X = -Float.MAX_VALUE;
   private static final float INITIAL_MAX_SCREEN_Y = -Float.MAX_VALUE;
   private static final float BOUNDS_PROJECTION_W_EPSILON = 1.0E-5F;
   private static final float BOUNDS_X_HALF_SCALE = 0.5F;
   private static final float BOUNDS_X_CENTER = 0.5F;
   private static final float BOUNDS_Y_CENTER = 0.5F;
   private static final float BOUNDS_Y_HALF_SCALE = 0.5F;
   private static final float CAPTURE_VISIBILITY_THRESHOLD = 0.01F;
   private static final long CAPTURE_STALE_NANOS = 100000000L;
   private static final long MASK_RESET_NANOS = 300000000L;
   private static final float MASK_BLEND_PROGRESS = 0.28F;
   private static final float MASK_SET_THRESHOLD = 0.62F;
   private static final float MASK_CLEAR_THRESHOLD = 0.38F;
   private static final long INVERT_BIT_MASK = -1L;
   private static final float RASTER_PROJECTION_W_EPSILON = 1.0E-5F;
   private static final float RASTER_X_HALF_SCALE = 0.5F;
   private static final float RASTER_X_CENTER = 0.5F;
   private static final float RASTER_Y_CENTER = 0.5F;
   private static final float RASTER_Y_HALF_SCALE = 0.5F;
   private static final float QUAD_U_CENTER_SCALE = 0.25F;
   private static final float QUAD_V_CENTER_SCALE = 0.25F;
   private static final float SPRITE_U_EPSILON = 1.0E-9F;
   private static final float SPRITE_V_EPSILON = 1.0E-9F;
   private static final float THIN_SPRITE_WIDTH = 1.5F;
   private static final float THIN_SPRITE_HEIGHT = 1.5F;
   private static final float RASTER_PIXEL_CENTER_X = 0.5F;
   private static final float RASTER_PIXEL_CENTER_Y = 0.5F;
   private static final float TINY_QUAD_U_CENTER_SCALE = 0.25F;
   private static final float TINY_QUAD_V_CENTER_SCALE = 0.25F;
   private static final float TRIANGLE_AREA_EPSILON = 1.0E-9F;
   private static final float BASIS_ORIGIN_W_EPSILON = 1.0E-5F;
   private static final float BASIS_ORIGIN_X_HALF_SCALE = 0.5F;
   private static final float BASIS_ORIGIN_X_CENTER = 0.5F;
   private static final float BASIS_ORIGIN_Y_CENTER = 0.5F;
   private static final float BASIS_ORIGIN_Y_HALF_SCALE = 0.5F;
   private static final float BASIS_PROJECTION_STEP = 0.05F;
   private static final float BASIS_X_W_EPSILON = 1.0E-5F;
   private static final float BASIS_Y_W_EPSILON = 1.0E-5F;
   private static final float BASIS_X_X_HALF_SCALE = 0.5F;
   private static final float BASIS_X_X_CENTER = 0.5F;
   private static final float BASIS_Y_X_HALF_SCALE = 0.5F;
   private static final float BASIS_Y_X_CENTER = 0.5F;
   private static final float BASIS_X_Y_CENTER = 0.5F;
   private static final float BASIS_X_Y_HALF_SCALE = 0.5F;
   private static final float BASIS_Y_Y_CENTER = 0.5F;
   private static final float BASIS_Y_Y_HALF_SCALE = 0.5F;
   private static final String RESET_TRANSLATION_MESSAGE = "Сдвиг руки сброшен";
   private static final String RESET_ROTATION_MESSAGE = "Поворот руки сброшен";
   private static final String RESET_SCALE_MESSAGE = "Размер руки сброшен";
   private static final float IDLE_OUTLINE_ALPHA_FACTOR = 0.72F;
   private static final float OUTLINE_VISIBILITY_THRESHOLD = 0.01F;
   private static final float FALLBACK_PADDING_GAIN = 1.5F;
   private static final float FALLBACK_OUTLINE_ALPHA = 120.0F;
   private static final float FALLBACK_SHADOW_RADIUS = 7.0F;
   private static final float FALLBACK_SHADOW_ALPHA = 46.0F;
   private static final float FALLBACK_SHADOW_SPREAD = 16.0F;
   private static final float FALLBACK_SHADOW_BLUR = 4.0F;
   private static final float FALLBACK_SHADOW_FIRST_INTENSITY = 0.9F;
   private static final float FALLBACK_SHADOW_SECOND_INTENSITY = 0.9F;
   private static final float FALLBACK_SHADOW_NOISE = 0.06F;
   private static final float FALLBACK_OUTLINE_RADIUS = 7.0F;
   private static final float FALLBACK_LINE_WIDTH = 1.2F;
   private static final float HINT_VISIBILITY_THRESHOLD = 0.01F;
   private static final float HINT_TEXT_SIZE = 6.0F;
   private static final float HINT_COLUMN_GAP = 6.0F;
   private static final float HINT_PADDING_X = 6.0F;
   private static final float HINT_PADDING_Y = 5.0F;
   private static final float HINT_ROW_GAP = 3.0F;
   private static final float HINT_RIGHT_GAP = 8.0F;
   private static final float HINT_RIGHT_SCREEN_MARGIN = 4.0F;
   private static final float HINT_LEFT_GAP = 8.0F;
   private static final float HINT_MIN_X = 4.0F;
   private static final float HINT_MAX_X_MARGIN = 4.0F;
   private static final float HINT_MIN_Y = 4.0F;
   private static final float HINT_MAX_Y_MARGIN = 4.0F;
   private static final float HINT_FILL_ALPHA = 215.0F;
   private static final float HINT_OUTLINE_ALPHA = 28.0F;
   private static final float HINT_KEY_ALPHA = 235.0F;
   private static final float HINT_DESCRIPTION_ALPHA = 225.0F;
   private static final float HINT_SHADOW_RADIUS = 5.0F;
   private static final float HINT_SHADOW_ALPHA = 70.0F;
   private static final float HINT_SHADOW_SPREAD = 14.0F;
   private static final float HINT_SHADOW_BLUR = 5.0F;
   private static final float HINT_SHADOW_FIRST_INTENSITY = 0.9F;
   private static final float HINT_SHADOW_SECOND_INTENSITY = 0.9F;
   private static final float HINT_SHADOW_NOISE = 0.06F;
   private static final float HINT_FILL_RADIUS = 5.0F;
   private static final float HINT_OUTLINE_RADIUS = 5.0F;
   private static final float SILHOUETTE_SHADOW_ALPHA = 80.0F;
   private static final float SILHOUETTE_LINE_ALPHA = 200.0F;
   private static final float MAXIMUM_DASH_SPACING = 8.0F;
   private static final float MINIMUM_DASH_SPACING = 7.0F;
   private static final float DASH_SPACING_PERIMETER_DIVISOR = 18.0F;
   private static final float INITIAL_OUTLINE_DELTA_SECONDS = 0.016666668F;
   private static final float OUTLINE_NANOS_PER_SECOND = 1.0E9F;
   private static final float MAXIMUM_OUTLINE_DELTA_SECONDS = 0.25F;
   private static final float DASH_SPACING_RESET_DELTA_SECONDS = 0.24F;
   private static final float DASH_SPACING_SMOOTH_RATE = 8.0F;
   private static final float OUTLINE_HALF_WIDTH = 0.6F;
   private static final float REVEAL_SMOOTHSTEP_THREE = 3.0F;
   private static final float SHADOW_LINE_WIDTH_GAIN = 0.35F;
   private static final float DASH_COUNT_MIN_SPACING_FACTOR = 0.8F;
   private static final float DASH_COUNT_MAX_SPACING_FACTOR = 1.25F;
   private static final float DASH_PHASE_SPACING_EPSILON = 1.0E-4F;
   private static final float DASH_SPEED = 12.0F;
   private static final float MINIMUM_DASH_PERIMETER = 6.0F;
   private static final float DASH_LENGTH_FACTOR = 0.33F;
   private static final float MINIMUM_DASH_INTERVAL = 0.4F;
   private static final float DASH_SEGMENT_LENGTH_EPSILON = 1.0E-4F;
   private static final float DASH_FRINGE_WIDTH = 0.55F;
   private static final int TRANSPARENT_RGB_MASK = 16777215;
   private static final float CONTOUR_SAMPLE_LENGTH_EPSILON = 1.0E-6F;
   private static final float NEGATIVE_CONTOUR_WINDING = -1.0F;
   private static final float INCOMING_CONTOUR_EDGE_EPSILON = 1.0E-5F;
   private static final float OUTGOING_CONTOUR_EDGE_EPSILON = 1.0E-5F;
   private static final float CONTOUR_BISECTOR_EPSILON = 1.0E-4F;
   private static final float MINIMUM_GRID_RADIUS = 0.25F;
   private static final float MAXIMUM_GRID_RADIUS = 6.0F;
   private static final float MINIMUM_SCREEN_PIXEL_SCALE = 0.05F;
   private static final float SCREEN_PIXEL_SCALE_AVERAGE_FACTOR = 0.5F;
   private static final float CONTOUR_CLOSE_RADIUS = 5.0F;
   private static final float CONTOUR_OPEN_RADIUS = 2.2F;
   private static final float CONTOUR_DILATE_RADIUS = 3.1F;
   private static final float CONTOUR_SIMPLIFY_TOLERANCE = 1.1F;
   private static final float CONTOUR_OFFSET_DISTANCE = 3.1F;
   private static final float CONTOUR_CORNER_RADIUS = 4.0F;
   private static final float MINIMUM_UNUSED_CONTOUR_SCALE = 0.4F;
   private static final float MAXIMUM_UNUSED_CONTOUR_SCALE = 2.2F;
   private static final float UNUSED_CONTOUR_SCALE_DIVISOR = 280.0F;
   private static final long CONTOUR_CONTINUITY_NANOS = 300000000L;
   private static final float MAXIMUM_CONTOUR_DELTA_SECONDS = 0.25F;
   private static final float CONTOUR_NANOS_PER_SECOND = 1.0E9F;
   private static final float INITIAL_CONTOUR_DELTA_SECONDS = 0.016666668F;
   private static final float MAXIMUM_CONTOUR_MATCH_DISTANCE = 0.25F;
   private static final float CONTOUR_SMOOTH_PROGRESS = 0.35F;
   private static final float CONTOUR_REVEAL_RATE = 8.0F;
   private static final float INITIAL_CONTOUR_MATCH_DISTANCE_SQUARED = Float.MAX_VALUE;
   private static final float CONTOUR_ALIGN_CURVATURE_EPSILON = 1.0E-12F;
   private static final float CONTOUR_ALIGN_HALF_STEP = 0.5F;
   private static final float MINIMUM_CONTOUR_SUBPOINT_OFFSET = -0.5F;
   private static final float CLAMPED_MINIMUM_CONTOUR_SUBPOINT_OFFSET = -0.5F;
   private static final float MAXIMUM_CONTOUR_SUBPOINT_OFFSET = 0.5F;
   private static final float CLAMPED_MAXIMUM_CONTOUR_SUBPOINT_OFFSET = 0.5F;
   private static final float CONTOUR_START_Y_EPSILON = 1.0E-4F;
   private static final float CONTOUR_START_EQUAL_Y_EPSILON = 1.0E-4F;
   private static final float MINIMUM_RESAMPLED_PERIMETER = 8.0F;
   private static final float CONTOUR_RESAMPLE_COUNT = 128.0F;
   private static final float INITIAL_NEAREST_DISTANCE_SQUARED = Float.MAX_VALUE;
   private static final float CORNER_RADIUS_EDGE_FACTOR = 0.42F;
   private static final float MINIMUM_ROUNDED_CORNER_RADIUS = 0.3F;
   private static final float ROUND_INCOMING_EDGE_EPSILON = 1.0E-5F;
   private static final float ROUND_OUTGOING_EDGE_EPSILON = 1.0E-5F;
   private static final float SIMPLIFY_SEGMENT_LENGTH_EPSILON = 1.0E-6F;
   private static final float INITIAL_UPDATE_DELTA_SECONDS = 0.016666668F;
   private static final float UPDATE_NANOS_PER_SECOND = 1.0E9F;
   private static final float MAXIMUM_UPDATE_DELTA_SECONDS = 0.25F;
   private static final String ENCHANTED_GLINT_TEXTURE_FRAGMENT = "enchanted_glint";
   private static final String RESET_TRANSLATION_HINT_KEY = "CTRL + ЛКМ";
   private static final String RESET_TRANSLATION_HINT_DESCRIPTION = "сбросить сдвиг";
   private static final String RESET_ROTATION_HINT_KEY = "CTRL + ПКМ";
   private static final String RESET_ROTATION_HINT_DESCRIPTION = "сбросить поворот";
   private static final String SCALE_HINT_KEY = "CTRL + колесо";
   private static final String SCALE_HINT_DESCRIPTION = "размер";
   private static final String RESET_SCALE_HINT_KEY = "CTRL + СКМ";
   private static final String RESET_SCALE_HINT_DESCRIPTION = "сбросить размер";
   private static final String RESET_BOTH_HINT_KEY = "CTRL + СКМ в пустоте";
   private static final String RESET_BOTH_HINT_DESCRIPTION = "обе руки в дефолт";

   private static sg.HandPoseEditorRenderer.AtlasIndex getAtlasIndex() {
      try {
         TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
         if (atlas == null) {
            return null;
         }

         sg.HandPoseEditorRenderer.AtlasIndex index = atlasIndex;
         if (index == null || index.sprites != atlas.britvaSprites()) {
            atlasIndex = index = new sg.HandPoseEditorRenderer.AtlasIndex(atlas.britvaSprites());
         }

         return index;
      } catch (Throwable atlasFailure) {
         return null;
      }
   }

   private static float[] removeCollinearGridPoints(List<Integer> loop, int resolution) {
      int stride = resolution + 1;
      int pointCount = loop.size();
      float[] points = new float[pointCount * 2];
      int outputCount = 0;

      for (int index = 0; index < pointCount; index++) {
         int previous = loop.get((index + pointCount - 1) % pointCount);
         int current = loop.get(index);
         int next = loop.get((index + 1) % pointCount);
         int previousX = previous % stride;
         int previousY = previous / stride;
         int currentX = current % stride;
         int currentY = current / stride;
         int nextX = next % stride;
         int nextY = next / stride;
         if ((currentX - previousX) * (nextY - currentY)
               - (currentY - previousY) * (nextX - currentX)
            != 0) {
            points[outputCount * 2] = currentX;
            points[outputCount * 2 + 1] = currentY;
            outputCount++;
         }
      }

      return Arrays.copyOf(points, outputCount * 2);
   }

   public static void endCapture(boolean leftHand) {
      captureBuffers = null;
      if (hasCapturedVertices) {
         Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewStack());
         Minecraft minecraft = Minecraft.getInstance();
         int screenWidth = minecraft.getWindow().getScreenWidth();
         int screenHeight = minecraft.getWindow().getScreenHeight();
         float minX = INITIAL_MIN_SCREEN_X;
         float minY = INITIAL_MIN_SCREEN_Y;
         float maxX = INITIAL_MAX_SCREEN_X;
         float maxY = INITIAL_MAX_SCREEN_Y;
         Vector4f projected = new Vector4f();

         for (int corner = 0; corner < 8; corner++) {
            projected.set(
               (corner & 1) == 0 ? minVertexX : maxVertexX,
               (corner & 2) == 0 ? minVertexY : maxVertexY,
               (corner & 4) == 0 ? minVertexZ : maxVertexZ,
               1.0F
            );
            projection.transform(projected);
            if (projected.w <= BOUNDS_PROJECTION_W_EPSILON) {
               return;
            }

            float x = (projected.x / projected.w * BOUNDS_X_HALF_SCALE + BOUNDS_X_CENTER) * screenWidth;
            float y = (BOUNDS_Y_CENTER - projected.y / projected.w * BOUNDS_Y_HALF_SCALE) * screenHeight;
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
         }

         long nowNanos = System.nanoTime();
         dragController.setProjectedBounds(
            !leftHand,
            minX,
            minY,
            maxX,
            maxY,
            nowNanos
         );
         int handIndex = leftHand ? 1 : 0;
         handBoundsMin[handIndex * 2] = minX;
         handBoundsMin[handIndex * 2 + 1] = minY;
         handBoundsMax[handIndex * 2] = maxX;
         handBoundsMax[handIndex * 2 + 1] = maxY;
         captureNanos[handIndex] = nowNanos;
         if (needsSilhouetteCapture()) {
            capturedMasks[handIndex] = rasterizeCapturedBounds(
               projection,
               screenWidth,
               screenHeight,
               minX,
               minY,
               maxX,
               maxY
            );
         } else {
            dragController.setSilhouette(
               !leftHand,
               smoothMask(
                  !leftHand,
                  rasterizeCapturedBounds(
                     projection,
                     screenWidth,
                     screenHeight,
                     minX,
                     minY,
                     maxX,
                     maxY
                  ),
                  nowNanos
               ),
               128
            );
         }
      }
   }

   private static boolean interpolateTriangleUv(
      float x, float y, int first, int second, int third
   ) {
      float firstEdge = quadEdgeCrossProduct(first, second, x, y);
      float secondEdge = quadEdgeCrossProduct(second, third, x, y);
      float thirdEdge = quadEdgeCrossProduct(third, first, x, y);
      boolean inside = firstEdge >= 0.0F && secondEdge >= 0.0F && thirdEdge >= 0.0F
         || firstEdge <= 0.0F && secondEdge <= 0.0F && thirdEdge <= 0.0F;
      if (!inside) {
         return false;
      } else {
         float area = firstEdge + secondEdge + thirdEdge;
         if (Math.abs(area) < TRIANGLE_AREA_EPSILON) {
            interpolatedUv[0] = quadUvs[first * 2];
            interpolatedUv[1] = quadUvs[first * 2 + 1];
            return true;
         } else {
            float firstWeight = secondEdge / area;
            float secondWeight = thirdEdge / area;
            float thirdWeight = firstEdge / area;
            interpolatedUv[0] = firstWeight * quadUvs[first * 2]
               + secondWeight * quadUvs[second * 2]
               + thirdWeight * quadUvs[third * 2];
            interpolatedUv[1] = firstWeight * quadUvs[first * 2 + 1]
               + secondWeight * quadUvs[second * 2 + 1]
               + thirdWeight * quadUvs[third * 2 + 1];
            return true;
         }
      }
   }

   static float[] roundContourCorners(float[] points, float radius) {
      int pointCount = points.length / 2;
      if (pointCount < 3) {
         return points;
      }

      int subdivisions = 4;
      float[] roundedPoints = new float[pointCount * (subdivisions + 1) * 2];
      int outputCount = 0;

      for (int index = 0; index < pointCount; index++) {
         int previous = (index + pointCount - 1) % pointCount;
         int next = (index + 1) % pointCount;
         float x = points[index * 2];
         float y = points[index * 2 + 1];
         float incomingX = x - points[previous * 2];
         float incomingY = y - points[previous * 2 + 1];
         float outgoingX = points[next * 2] - x;
         float outgoingY = points[next * 2 + 1] - y;
         float incomingLength = (float)Math.sqrt(
            incomingX * incomingX + incomingY * incomingY
         );
         float outgoingLength = (float)Math.sqrt(
            outgoingX * outgoingX + outgoingY * outgoingY
         );
         float cornerRadius = Math.min(radius, CORNER_RADIUS_EDGE_FACTOR * Math.min(incomingLength, outgoingLength));
         if (!(cornerRadius < MINIMUM_ROUNDED_CORNER_RADIUS) && !(incomingLength < ROUND_INCOMING_EDGE_EPSILON) && !(outgoingLength < ROUND_OUTGOING_EDGE_EPSILON)) {
            float entryX = x
               - incomingX / incomingLength * cornerRadius;
            float entryY = y
               - incomingY / incomingLength * cornerRadius;
            float exitX = x
               + outgoingX / outgoingLength * cornerRadius;
            float exitY = y
               + outgoingY / outgoingLength * cornerRadius;

            for (int step = 0; step <= subdivisions; step++) {
               float t = (float)step / subdivisions;
               float entryWeight = (1.0F - t) * (1.0F - t);
               float cornerWeight = 2.0F * t * (1.0F - t);
               float exitWeight = t * t;
               roundedPoints[outputCount * 2] = entryWeight * entryX
                  + cornerWeight * x
                  + exitWeight * exitX;
               roundedPoints[outputCount * 2 + 1] = entryWeight * entryY
                  + cornerWeight * y
                  + exitWeight * exitY;
               outputCount++;
            }
         } else {
            roundedPoints[outputCount * 2] = x;
            roundedPoints[outputCount * 2 + 1] = y;
            outputCount++;
         }
      }

      return Arrays.copyOf(roundedPoints, outputCount * 2);
   }

   static long[] closeMask(long[] mask, int resolution, float radius) {
      return erodeMask(dilateMask(mask, resolution, radius), resolution, radius);
   }

   public static boolean isDragging() {
      return dragController.isDragging();
   }

   static List<float[]> buildContours(
      long[] mask, int resolution, float width, float height, float unusedContourScale
   ) {
      float pixelScale = Math.max(MINIMUM_SCREEN_PIXEL_SCALE, (width + height) * SCREEN_PIXEL_SCALE_AVERAGE_FACTOR / resolution);
      long[] erodedMask = erodeMask(mask, resolution, 1.0F);
      int erodedCount = 0;

      for (long erodedWord : erodedMask) {
         erodedCount += Long.bitCount(erodedWord);
      }

      if (erodedCount < 8) {
         erodedMask = mask;
      }

      long[] closedMask = closeMask(erodedMask, resolution, toGridRadius(CONTOUR_CLOSE_RADIUS, pixelScale));
      long[] openedMask = openMask(
         closedMask, resolution, toGridRadius(CONTOUR_OPEN_RADIUS, pixelScale)
      );
      int sourceCount = 0;

      for (long sourceWord : erodedMask) {
         sourceCount += Long.bitCount(sourceWord);
      }

      int openedCount = 0;

      for (long openedWord : openedMask) {
         openedCount += Long.bitCount(openedWord);
      }

      long[] expandedMask = dilateMask(
         openedCount * 100 >= sourceCount * 45 ? openedMask : closedMask,
         resolution,
         toGridRadius(CONTOUR_DILATE_RADIUS, pixelScale)
      );
      List<float[]> contours = new ArrayList<>();

      for (float[] gridPoints : traceMaskContours(expandedMask, resolution)) {
         float[] simplifiedPoints = simplifyContour(gridPoints, toGridRadius(CONTOUR_SIMPLIFY_TOLERANCE, pixelScale));
         if (simplifiedPoints.length >= 6) {
            for (int pointIndex = 0; pointIndex < simplifiedPoints.length; pointIndex += 2) {
               simplifiedPoints[pointIndex] = simplifiedPoints[pointIndex]
                  / resolution
                  * width;
               simplifiedPoints[pointIndex + 1] = simplifiedPoints[pointIndex + 1]
                  / resolution
                  * height;
            }

            simplifiedPoints = offsetContour(simplifiedPoints, CONTOUR_OFFSET_DISTANCE);
            simplifiedPoints = roundContourCorners(simplifiedPoints, CONTOUR_CORNER_RADIUS);
            contours.add(simplifiedPoints);
         }
      }

      return contours;
   }

   private static void rasterizeQuad(long[] mask, int resolution, SpriteContents sprite) {
      int minX = clampGridCoordinate(
         (int)Math.floor(Math.min(Math.min(projectedQuadX[0], projectedQuadX[1]), Math.min(projectedQuadX[2], projectedQuadX[3]))), resolution
      );
      int maxX = clampGridCoordinate(
         (int)Math.floor(Math.max(Math.max(projectedQuadX[0], projectedQuadX[1]), Math.max(projectedQuadX[2], projectedQuadX[3]))), resolution
      );
      int minY = clampGridCoordinate((int)Math.floor(Math.min(Math.min(projectedQuadY[0], projectedQuadY[1]), Math.min(projectedQuadY[2], projectedQuadY[3]))), resolution);
      int maxY = clampGridCoordinate((int)Math.floor(Math.max(Math.max(projectedQuadY[0], projectedQuadY[1]), Math.max(projectedQuadY[2], projectedQuadY[3]))), resolution);
      boolean tinyQuad = maxX - minX <= 1
         && maxY - minY <= 1;

      for (int y = minY; y <= maxY; y++) {
         for (int x = minX;
            x <= maxX;
            x++
         ) {
            float sampleX = x + RASTER_PIXEL_CENTER_X;
            float sampleY = y + RASTER_PIXEL_CENTER_Y;
            boolean hasUv = false;
            boolean inside;
            if (tinyQuad) {
               inside = true;
               if (sprite != null) {
                  interpolatedUv[0] = (quadUvs[0] + quadUvs[2] + quadUvs[4] + quadUvs[6]) * TINY_QUAD_U_CENTER_SCALE;
                  interpolatedUv[1] = (quadUvs[1] + quadUvs[3] + quadUvs[5] + quadUvs[7]) * TINY_QUAD_V_CENTER_SCALE;
                  hasUv = true;
               }
            } else if (!interpolateTriangleUv(sampleX, sampleY, 0, 1, 2)
               && !interpolateTriangleUv(sampleX, sampleY, 0, 2, 3)) {
               inside = false;
            } else {
               inside = true;
               hasUv = sprite != null;
            }

            if (inside) {
               if (sprite != null && hasUv) {
                  float spriteWidth = spriteUvBounds[2] - spriteUvBounds[0];
                  float spriteHeight = spriteUvBounds[3] - spriteUvBounds[1];
                  if (spriteWidth > 0.0F
                     && spriteHeight > 0.0F
                     && !sprite.britvaOpaque(
                        (interpolatedUv[0] - spriteUvBounds[0]) / spriteWidth, (interpolatedUv[1] - spriteUvBounds[1]) / spriteHeight
                     )) {
                     continue;
                  }
               }

               int pixelIndex = y * resolution + x;
               mask[pixelIndex >> 6] = mask[pixelIndex >> 6]
                  | 1L << (pixelIndex & 63);
            }
         }
      }
   }

   private static float updateDeltaSeconds(long nowNanos) {
      float deltaSeconds = lastUpdateNanos == 0L ? INITIAL_UPDATE_DELTA_SECONDS : (float)(nowNanos - lastUpdateNanos) / UPDATE_NANOS_PER_SECOND;
      lastUpdateNanos = nowNanos;
      return Math.max(0.0F, Math.min(MAXIMUM_UPDATE_DELTA_SECONDS, deltaSeconds));
   }

   private static long[] rasterizeTrackedGeometry(
      Matrix4f projection,
      int screenWidth,
      int screenHeight,
      float x,
      float y,
      float width,
      float height,
      int resolution
   ) {
      long[] mask = new long[resolution * resolution + 63 >> 6];
      sg.HandPoseEditorRenderer.AtlasIndex atlasIndex = getAtlasIndex();
      Vector4f projected = new Vector4f();

      for (sg.HandPoseEditorRenderer.Tracker tracker : trackers.values()) {
         if (!tracker.glint) {
            int quadCount = tracker.positionCount / 12;

            for (int quadIndex = 0; quadIndex < quadCount; quadIndex++) {
               int vertexOffset = quadIndex * 12;
               boolean visible = true;

               for (int vertexIndex = 0; vertexIndex < 4 && visible; vertexIndex++) {
                  projected.set(
                     tracker.positions[vertexOffset + vertexIndex * 3],
                     tracker.positions[vertexOffset + vertexIndex * 3 + 1],
                     tracker.positions[vertexOffset + vertexIndex * 3 + 2],
                     1.0F
                  );
                  projection.transform(projected);
                  if (projected.w <= RASTER_PROJECTION_W_EPSILON) {
                     visible = false;
                     break;
                  }

                  projectedQuadX[vertexIndex] = (
                        (projected.x / projected.w * RASTER_X_HALF_SCALE + RASTER_X_CENTER) * screenWidth - x
                     )
                     / width
                     * resolution;
                  projectedQuadY[vertexIndex] = (
                        (RASTER_Y_CENTER - projected.y / projected.w * RASTER_Y_HALF_SCALE) * screenHeight - y
                     )
                     / height
                     * resolution;
                  int uvOffset = (vertexOffset / 3 + vertexIndex) * 2;
                  quadUvs[vertexIndex * 2] = tracker.uvs[uvOffset];
                  quadUvs[vertexIndex * 2 + 1] = tracker.uvs[uvOffset + 1];
               }

               if (visible) {
                  SpriteContents sprite = null;
                  if (atlasIndex != null
                     && tracker.blockAtlas
                     && !Float.isNaN(quadUvs[0])
                     && !Float.isNaN(quadUvs[2])
                     && !Float.isNaN(quadUvs[4])
                     && !Float.isNaN(quadUvs[6])) {
                     float centerU = (quadUvs[0] + quadUvs[2] + quadUvs[4] + quadUvs[6]) * QUAD_U_CENTER_SCALE;
                     float centerV = (quadUvs[1] + quadUvs[3] + quadUvs[5] + quadUvs[7]) * QUAD_V_CENTER_SCALE;
                     sprite = atlasIndex.findSprite(centerU, centerV, spriteUvBounds);
                     boolean thinSprite = false;
                     if (sprite != null) {
                        float uvWidth = Math.max(SPRITE_U_EPSILON, spriteUvBounds[2] - spriteUvBounds[0]);
                        float uvHeight = Math.max(SPRITE_V_EPSILON, spriteUvBounds[3] - spriteUvBounds[1]);
                        float spritePixelWidth = (
                              Math.max(Math.max(quadUvs[0], quadUvs[2]), Math.max(quadUvs[4], quadUvs[6])) - Math.min(Math.min(quadUvs[0], quadUvs[2]), Math.min(quadUvs[4], quadUvs[6]))
                           )
                           / uvWidth
                           * sprite.width();
                        float spritePixelHeight = (
                              Math.max(Math.max(quadUvs[1], quadUvs[3]), Math.max(quadUvs[5], quadUvs[7])) - Math.min(Math.min(quadUvs[1], quadUvs[3]), Math.min(quadUvs[5], quadUvs[7]))
                           )
                           / uvHeight
                           * sprite.height();
                        thinSprite = spritePixelWidth <= THIN_SPRITE_WIDTH || spritePixelHeight <= THIN_SPRITE_HEIGHT;
                        if (thinSprite) {
                           sprite = null;
                        }
                     }
                  }

                  rasterizeQuad(mask, resolution, sprite);
               }
            }
         }
      }

      return mask;
   }

   public static void onMouseDragged(
      int button, double deltaX, double deltaY, double mouseX, double mouseY
   ) {
      if (!isEditorActive()) {
         dragController.endDrag();
      } else {
         sg.HudEditor hudEditor = sg.HudEditor.getInstance();
         dragController.drag(
            button,
            deltaX,
            deltaY,
            mouseX,
            mouseY,
            hudEditor != null && hudEditor.isPointerOverDraggable(mouseX, mouseY),
            hudEditor != null && hudEditor.hasInteractingItem(),
            isControlDown(),
            System.nanoTime()
         );
         if (dragController.isDragging()) {
            markConfigDirty();
         }
      }
   }

   public static boolean needsSilhouetteCapture() {
      return dragController.hoverProgress() > CAPTURE_VISIBILITY_THRESHOLD || dragController.isDragging();
   }

   private static float crossProduct(
      float firstX,
      float firstY,
      float secondX,
      float secondY,
      float pointX,
      float pointY
   ) {
      return (secondX - firstX) * (pointY - firstY)
         - (secondY - firstY) * (pointX - firstX);
   }

   static List<float[]> traceMaskContours(long[] mask, int resolution) {
      new HashMap();
      List<int[]> edges = new ArrayList<>();

      for (int y = 0; y < resolution; y++) {
         for (int x = 0; x < resolution; x++) {
            int pixelIndex = y * resolution + x;
            if ((mask[pixelIndex >> 6] & 1L << (pixelIndex & 63)) != 0L) {
               if (y == 0
                  || (
                        mask[pixelIndex - resolution >> 6]
                           & 1L << (pixelIndex - resolution & 63)
                     )
                     == 0L) {
                  addGridEdge(
                     edges,
                     x,
                     y,
                     x + 1,
                     y,
                     resolution
                  );
               }

               if (y == resolution - 1
                  || (
                        mask[pixelIndex + resolution >> 6]
                           & 1L << (pixelIndex + resolution & 63)
                     )
                     == 0L) {
                  addGridEdge(
                     edges,
                     x,
                     y + 1,
                     x + 1,
                     y + 1,
                     resolution
                  );
               }

               if (x == 0
                  || (mask[pixelIndex - 1 >> 6] & 1L << (pixelIndex - 1 & 63)) == 0L) {
                  addGridEdge(
                     edges,
                     x,
                     y,
                     x,
                     y + 1,
                     resolution
                  );
               }

               if (x == resolution - 1
                  || (mask[pixelIndex + 1 >> 6] & 1L << (pixelIndex + 1 & 63)) == 0L) {
                  addGridEdge(
                     edges,
                     x + 1,
                     y,
                     x + 1,
                     y + 1,
                     resolution
                  );
               }
            }
         }
      }

      Map<Integer, List<int[]>> adjacency = new HashMap<>();

      for (int[] edge : edges) {
         adjacency.computeIfAbsent(edge[0], firstBucket -> new ArrayList<>(2))
            .add(edge);
         adjacency.computeIfAbsent(edge[1], secondBucket -> new ArrayList<>(2))
            .add(edge);
      }

      List<float[]> contours = new ArrayList<>();

      for (int[] startEdge : edges) {
         if (startEdge[2] == 0) {
            startEdge[2] = 1;
            List<Integer> loop = new ArrayList<>();
            int startVertex = startEdge[0];
            int currentVertex = startEdge[1];
            loop.add(startVertex);

            while (currentVertex != startVertex) {
               loop.add(currentVertex);
               List<int[]> candidates = adjacency.get(currentVertex);
               int[] nextEdge = null;
               if (candidates != null) {
                  for (int[] candidate : candidates) {
                     if (candidate[2] == 0) {
                        nextEdge = candidate;
                        break;
                     }
                  }
               }

               if (nextEdge == null) {
                  break;
               }

               nextEdge[2] = 1;
               currentVertex = nextEdge[0] == currentVertex
                  ? nextEdge[1]
                  : nextEdge[0];
            }

            if (currentVertex == startVertex && loop.size() >= 4) {
               contours.add(removeCollinearGridPoints(loop, resolution));
            }
         }
      }

      return contours;
   }

   static void markConfigDirty() {
      configDirty = true;
   }

   static float[] offsetContour(float[] points, float distance) {
      int pointCount = points.length / 2;
      if (pointCount >= 3 && !(distance <= 0.0F)) {
         float signedArea = 0.0F;

         for (int index = 0; index < pointCount; index++) {
            int next = (index + 1) % pointCount;
            signedArea += points[index * 2] * points[next * 2 + 1]
               - points[next * 2] * points[index * 2 + 1];
         }

         float winding = signedArea > 0.0F ? 1.0F : NEGATIVE_CONTOUR_WINDING;
         float[] offsetPoints = new float[points.length];

         for (int pointIndex = 0; pointIndex < pointCount; pointIndex++) {
            int previous = (pointIndex + pointCount - 1) % pointCount;
            int following = (pointIndex + 1) % pointCount;
            float incomingX = points[pointIndex * 2]
               - points[previous * 2];
            float incomingY = points[pointIndex * 2 + 1]
               - points[previous * 2 + 1];
            float outgoingX = points[following * 2]
               - points[pointIndex * 2];
            float outgoingY = points[following * 2 + 1]
               - points[pointIndex * 2 + 1];
            float incomingLength = (float)Math.sqrt(
               incomingX * incomingX + incomingY * incomingY
            );
            float outgoingLength = (float)Math.sqrt(
               outgoingX * outgoingX + outgoingY * outgoingY
            );
            if (incomingLength > INCOMING_CONTOUR_EDGE_EPSILON) {
               incomingX /= incomingLength;
               incomingY /= incomingLength;
            }

            if (outgoingLength > OUTGOING_CONTOUR_EDGE_EPSILON) {
               outgoingX /= outgoingLength;
               outgoingY /= outgoingLength;
            }

            float firstNormalX = incomingY * winding;
            float firstNormalY = -incomingX * winding;
            float secondNormalX = outgoingY * winding;
            float secondNormalY = -outgoingX * winding;
            float bisectorX = firstNormalX + secondNormalX;
            float bisectorY = firstNormalY + secondNormalY;
            float bisectorLength = (float)Math.sqrt(
               bisectorX * bisectorX + bisectorY * bisectorY
            );
            if (bisectorLength < CONTOUR_BISECTOR_EPSILON) {
               bisectorX = firstNormalX;
               bisectorY = firstNormalY;
            } else {
               bisectorX /= bisectorLength;
               bisectorY /= bisectorLength;
            }

            offsetPoints[pointIndex * 2] = points[pointIndex * 2]
               + bisectorX * distance;
            offsetPoints[pointIndex * 2 + 1] = points[pointIndex * 2 + 1]
               + bisectorY * distance;
         }

         return hasSelfIntersections(offsetPoints) ? points : offsetPoints;
      } else {
         return points;
      }
   }

   private static long[] smoothMask(boolean rightHand, long[] mask, long nowNanos) {
      int handIndex = rightHand ? 0 : 1;
      if (mask == null) {
         maskUpdateNanos[handIndex] = 0L;
         return null;
      }

      int pixelCount = 16384;
      if (maskOccupancy[handIndex] == null) {
         maskOccupancy[handIndex] = new float[pixelCount];
         hysteresisMasks[handIndex] = new long[mask.length];
      }

      if (maskUpdateNanos[handIndex] == 0L || nowNanos - maskUpdateNanos[handIndex] > MASK_RESET_NANOS) {
         Arrays.fill(maskOccupancy[handIndex], 0.0F);
         Arrays.fill(hysteresisMasks[handIndex], 0L);
      }

      maskUpdateNanos[handIndex] = nowNanos;
      blendMaskValues(maskOccupancy[handIndex], mask, 128, MASK_BLEND_PROGRESS);
      applyMaskHysteresis(maskOccupancy[handIndex], hysteresisMasks[handIndex], 128);
      return dilateMaskSquare(fillMaskHoles(hysteresisMasks[handIndex], 128), 128);
   }

   static void applyMaskHysteresis(float[] values, long[] mask, int resolution) {
      int pixelCount = resolution * resolution;

      for (int index = 0; index < pixelCount; index++) {
         long bit = 1L << (index & 63);
         if (values[index] > MASK_SET_THRESHOLD) {
            mask[index >> 6] = mask[index >> 6] | bit;
         } else if (values[index] < MASK_CLEAR_THRESHOLD) {
            mask[index >> 6] = mask[index >> 6]
               & (bit ^ INVERT_BIT_MASK);
         }
      }
   }

   private static boolean isEditorActive() {
      Minecraft minecraft = Minecraft.getInstance();
      Animations animations = getAnimations();
      return animations != null
         && animations.isActiveForPrimarySession()
         && minecraft.player != null
         && minecraft.screen instanceof ChatScreen;
   }

   private HandPoseEditorRenderer() {
   }

   public static boolean onMouseScrolled(double amount, double mouseX, double mouseY) {
      if (!isEditorActive()) {
         return false;
      }

      sg.HudEditor hudEditor = sg.HudEditor.getInstance();
      boolean handled = dragController.scrollScale(
         amount,
         mouseX,
         mouseY,
         hudEditor != null && hudEditor.isPointerOverDraggable(mouseX, mouseY),
         hudEditor != null && hudEditor.hasInteractingItem(),
         isControlDown(),
         System.nanoTime()
      );
      if (handled) {
         markConfigDirty();
      }

      return handled;
   }

   public static void onMousePressed(int button, double mouseX, double mouseY) {
      if (isEditorActive()) {
         sg.HudEditor hudEditor = sg.HudEditor.getInstance();
         dragController.drag(
            button,
            0.0,
            0.0,
            mouseX,
            mouseY,
            hudEditor != null && hudEditor.isPointerOverDraggable(mouseX, mouseY),
            hudEditor != null && hudEditor.hasInteractingItem(),
            false,
            System.nanoTime()
         );
      }
   }

   public static boolean onMouseClicked(int button, double mouseX, double mouseY) {
      if (!isEditorActive()) {
         return false;
      }

      sg.HudEditor hudEditor = sg.HudEditor.getInstance();
      int resetType = dragController.resetFromButton(
         button,
         mouseX,
         mouseY,
         hudEditor != null && hudEditor.isPointerOverDraggable(mouseX, mouseY),
         hudEditor != null && hudEditor.hasInteractingItem(),
         isControlDown(),
         System.nanoTime()
      );
      switch (resetType) {
         case 1:
            showResetMessage(RESET_TRANSLATION_MESSAGE);
            break;
         case 2:
            showResetMessage(RESET_ROTATION_MESSAGE);
            break;
         case 3:
            showResetMessage(RESET_SCALE_MESSAGE);
            break;
         default:
            return false;
      }

      markConfigDirty();
      return true;
   }

   static long[] fillMaskHoles(long[] mask, int resolution) {
      boolean[] visited = new boolean[resolution * resolution];
      int[] stack = new int[resolution * resolution];
      int stackSize = 0;

      for (int column = 0; column < resolution; column++) {
         stackSize = pushEmptyPixel(
            mask,
            visited,
            stack,
            stackSize,
            column,
            resolution
         );
         stackSize = pushEmptyPixel(
            mask,
            visited,
            stack,
            stackSize,
            (resolution - 1) * resolution + column,
            resolution
         );
      }

      for (int row = 0; row < resolution; row++) {
         stackSize = pushEmptyPixel(
            mask,
            visited,
            stack,
            stackSize,
            row * resolution,
            resolution
         );
         stackSize = pushEmptyPixel(
            mask,
            visited,
            stack,
            stackSize,
            row * resolution + resolution - 1,
            resolution
         );
      }

      while (stackSize > 0) {
         int pixelIndex = stack[--stackSize];
         int x = pixelIndex % resolution;
         int y = pixelIndex / resolution;
         if (x > 0) {
            stackSize = pushEmptyPixel(
               mask,
               visited,
               stack,
               stackSize,
               pixelIndex - 1,
               resolution
            );
         }

         if (x < resolution - 1) {
            stackSize = pushEmptyPixel(
               mask,
               visited,
               stack,
               stackSize,
               pixelIndex + 1,
               resolution
            );
         }

         if (y > 0) {
            stackSize = pushEmptyPixel(
               mask,
               visited,
               stack,
               stackSize,
               pixelIndex - resolution,
               resolution
            );
         }

         if (y < resolution - 1) {
            stackSize = pushEmptyPixel(
               mask,
               visited,
               stack,
               stackSize,
               pixelIndex + resolution,
               resolution
            );
         }
      }

      long[] filledMask = new long[mask.length];

      for (int index = 0; index < resolution * resolution; index++) {
         boolean occupied = (mask[index >> 6] & 1L << (index & 63)) != 0L;
         if (occupied || !visited[index]) {
            filledMask[index >> 6] = filledMask[index >> 6]
               | 1L << (index & 63);
         }
      }

      return filledMask;
   }

   public static void updateSilhouettes() {
      long nowNanos = System.nanoTime();
      int selectedHand = dragController.highlightedRightHand() ? 0 : 1;

      for (int handIndex = 0; handIndex < 2; handIndex++) {
         if (nowNanos - captureNanos[handIndex] > CAPTURE_STALE_NANOS) {
            capturedMasks[handIndex] = null;
         } else if (handIndex != selectedHand) {
            if (capturedMasks[handIndex] != null) {
               dragController.setSilhouette(
                  handIndex == 0,
                  smoothMask(handIndex == 0, capturedMasks[handIndex], nowNanos),
                  128
               );
            }
         } else {
            long[] capturedMask = sg.HandSilhouetteCapture.readSilhouette(
               handBoundsMin[handIndex * 2],
               handBoundsMin[handIndex * 2 + 1],
               handBoundsMax[handIndex * 2],
               handBoundsMax[handIndex * 2 + 1]
            );
            long[] geometryMask = capturedMasks[handIndex];
            if (capturedMask != null && geometryMask != null) {
               long[] expandedGeometryMask = dilateMask(geometryMask, 128, 2.0F);

               for (int wordIndex = 0; wordIndex < capturedMask.length; wordIndex++) {
                  capturedMask[wordIndex] &= expandedGeometryMask[wordIndex];
               }

               int coveredPixels = 0;

               for (long maskWord : capturedMask) {
                  coveredPixels += Long.bitCount(maskWord);
               }

               if (coveredPixels < 8) {
                  capturedMask = null;
               }
            }

            if (capturedMask == null) {
               capturedMask = geometryMask;
            }

            if (capturedMask != null) {
               dragController.setSilhouette(
                  handIndex == 0, smoothMask(handIndex == 0, capturedMask, nowNanos), 128
               );
            }
         }
      }
   }

   static long[] dilateMaskSquare(long[] mask, int resolution) {
      long[] expandedMask = new long[mask.length];
      int radius = 1;

      for (int y = 0; y < resolution; y++) {
         for (int x = 0; x < resolution; x++) {
            int pixelIndex = y * resolution + x;
            if ((mask[pixelIndex >> 6] & 1L << (pixelIndex & 63)) != 0L) {
               int minY = Math.max(0, y - radius);
               int maxY = Math.min(resolution - 1, y + radius);
               int minX = Math.max(0, x - radius);
               int maxX = Math.min(resolution - 1, x + radius);

               for (int outputY = minY;
                  outputY <= maxY;
                  outputY++
               ) {
                  for (int outputX = minX;
                     outputX <= maxX;
                     outputX++
                  ) {
                     int outputIndex = outputY * resolution + outputX;
                     expandedMask[outputIndex >> 6] = expandedMask[outputIndex >> 6]
                        | 1L << (outputIndex & 63);
                  }
               }
            }
         }
      }

      return expandedMask;
   }

   private static Animations getAnimations() {
      try {
         return Modules.getInstance().get(Animations.class);
      } catch (Throwable moduleLookupFailure) {
         return null;
      }
   }

   static float[] simplifyContour(float[] points, float tolerance) {
      int pointCount = points.length / 2;
      if (pointCount <= 4) {
         return points;
      }

      boolean[] keptPoints = new boolean[pointCount];
      int midpoint = pointCount / 2;
      keptPoints[0] = true;
      keptPoints[midpoint] = true;
      simplifyContourSection(points, 0, midpoint, keptPoints, tolerance);
      simplifyContourSection(points, midpoint, pointCount, keptPoints, tolerance);
      int keptCount = 0;

      for (boolean kept : keptPoints) {
         if (kept) {
            keptCount++;
         }
      }

      float[] output = new float[keptCount * 2];
      int outputIndex = 0;

      for (int index = 0; index < pointCount; index++) {
         if (keptPoints[index]) {
            output[outputIndex * 2] = points[index * 2];
            output[outputIndex * 2 + 1] = points[index * 2 + 1];
            outputIndex++;
         }
      }

      return output;
   }

   static void simplifyContourSection(
      float[] points, int start, int end, boolean[] keptPoints, float tolerance
   ) {
      if (end - start >= 2) {
         int pointCount = points.length / 2;
         float startX = points[start * 2];
         float startY = points[start * 2 + 1];
         int endIndex = end % pointCount;
         float endX = points[endIndex * 2];
         float endY = points[endIndex * 2 + 1];
         float deltaX = endX - startX;
         float deltaY = endY - startY;
         float length = (float)Math.sqrt(
            deltaX * deltaX + deltaY * deltaY
         );
         int farthestIndex = -1;
         float farthestDistance = tolerance;

         for (int index = start + 1;
            index < end;
            index++
         ) {
            float pointDeltaX = points[index * 2] - startX;
            float pointDeltaY = points[index * 2 + 1] - startY;
            float distance;
            if (length < SIMPLIFY_SEGMENT_LENGTH_EPSILON) {
               distance = (float)Math.sqrt(
                  pointDeltaX * pointDeltaX + pointDeltaY * pointDeltaY
               );
            } else {
               distance = Math.abs(
                     pointDeltaX * deltaY - pointDeltaY * deltaX
                  )
                  / length;
            }

            if (distance > farthestDistance) {
               farthestDistance = distance;
               farthestIndex = index;
            }
         }

         if (farthestIndex >= 0) {
            keptPoints[farthestIndex] = true;
            simplifyContourSection(points, start, farthestIndex, keptPoints, tolerance);
            simplifyContourSection(points, farthestIndex, end, keptPoints, tolerance);
         }
      }
   }

   private static boolean segmentsIntersect(
      float firstStartX,
      float firstStartY,
      float firstEndX,
      float firstEndY,
      float secondStartX,
      float secondStartY,
      float secondEndX,
      float secondEndY
   ) {
      float firstStartSide = crossProduct(
         secondStartX, secondStartY, secondEndX, secondEndY, firstStartX, firstStartY
      );
      float firstEndSide = crossProduct(
         secondStartX, secondStartY, secondEndX, secondEndY, firstEndX, firstEndY
      );
      float secondStartSide = crossProduct(
         firstStartX, firstStartY, firstEndX, firstEndY, secondStartX, secondStartY
      );
      float secondEndSide = crossProduct(
         firstStartX, firstStartY, firstEndX, firstEndY, secondEndX, secondEndY
      );
      return (firstStartSide > 0.0F && firstEndSide < 0.0F || firstStartSide < 0.0F && firstEndSide > 0.0F)
         && (
            secondStartSide > 0.0F && secondEndSide < 0.0F
               || secondStartSide < 0.0F && secondEndSide > 0.0F
         );
   }

   private static float[] alignContourStart(float[] previousPoints, float[] points) {
      int pointCount = points.length / 2;
      float referenceX = previousPoints[0];
      float referenceY = previousPoints[1];
      float[] distances = new float[pointCount];
      int closestIndex = 0;
      float closestDistance = INITIAL_CONTOUR_MATCH_DISTANCE_SQUARED;

      for (int index = 0; index < pointCount; index++) {
         float deltaX = points[index * 2] - referenceX;
         float deltaY = points[index * 2 + 1] - referenceY;
         float distance = deltaX * deltaX
            + deltaY * deltaY;
         distances[index] = distance;
         if (distance < closestDistance) {
            closestDistance = distance;
            closestIndex = index;
         }
      }

      float previousDistance = distances[(closestIndex + pointCount - 1) % pointCount];
      float nextDistance = distances[(closestIndex + 1) % pointCount];
      float curvature = previousDistance - 2.0F * closestDistance + nextDistance;
      float subpointOffset = Math.abs(curvature) < CONTOUR_ALIGN_CURVATURE_EPSILON
         ? 0.0F
         : CONTOUR_ALIGN_HALF_STEP * (previousDistance - nextDistance) / curvature;
      if (subpointOffset < MINIMUM_CONTOUR_SUBPOINT_OFFSET) {
         subpointOffset = CLAMPED_MINIMUM_CONTOUR_SUBPOINT_OFFSET;
      }

      if (subpointOffset > MAXIMUM_CONTOUR_SUBPOINT_OFFSET) {
         subpointOffset = CLAMPED_MAXIMUM_CONTOUR_SUBPOINT_OFFSET;
      }

      float startOffset = closestIndex + subpointOffset;
      float[] alignedPoints = new float[points.length];

      for (int outputIndex = 0; outputIndex < pointCount; outputIndex++) {
         float sampleIndex = outputIndex + startOffset;
         int integerIndex = (int)Math.floor(sampleIndex);
         float fraction = sampleIndex - integerIndex;
         int firstIndex = (integerIndex % pointCount + pointCount)
            % pointCount;
         int secondIndex = (firstIndex + 1) % pointCount;
         alignedPoints[outputIndex * 2] = points[firstIndex * 2]
            + (points[secondIndex * 2] - points[firstIndex * 2])
               * fraction;
         alignedPoints[outputIndex * 2 + 1] = points[firstIndex * 2 + 1]
            + (points[secondIndex * 2 + 1] - points[firstIndex * 2 + 1])
               * fraction;
      }

      return alignedPoints;
   }

   static void sampleContour(float[] points, float[] cumulativeLengths, float distance, float[] result) {
      int low = 0;
      int high = cumulativeLengths.length - 1;

      while (low + 1 < high) {
         int mid = low + high >>> 1;
         if (cumulativeLengths[mid] <= distance) {
            low = mid;
         } else {
            high = mid;
         }
      }

      int pointCount = points.length / 2;
      int next = (low + 1) % pointCount;
      float length = cumulativeLengths[low + 1] - cumulativeLengths[low];
      float progress = length < CONTOUR_SAMPLE_LENGTH_EPSILON
         ? 0.0F
         : (distance - cumulativeLengths[low]) / length;
      result[0] = points[low * 2]
         + (points[next * 2] - points[low * 2]) * progress;
      result[1] = points[low * 2 + 1]
         + (points[next * 2 + 1] - points[low * 2 + 1])
            * progress;
   }

   static int chooseDashCount(float perimeter, float spacing, int previousCount) {
      int count = Math.max(4, Math.round(perimeter / Math.max(1.0F, spacing)));
      if (previousCount >= 4) {
         float previousSpacing = perimeter / previousCount;
         if (previousSpacing >= spacing * DASH_COUNT_MIN_SPACING_FACTOR && previousSpacing <= spacing * DASH_COUNT_MAX_SPACING_FACTOR) {
            return previousCount;
         }
      }

      return count;
   }

   static long[] dilateMask(long[] mask, int resolution, float radius) {
      int[] verticalDistances = verticalDistanceTransform(mask, resolution, true, false);
      return thresholdDistanceMask(verticalDistances, resolution, radius, true);
   }

   private static List<float[]> getCachedContours(
      boolean rightHand, long[] mask, int resolution, float width, float height
   ) {
      int handIndex = rightHand ? 0 : 1;
      boolean unchangedMask = cachedContourMasks[handIndex] != null
         && Arrays.equals(cachedContourMasks[handIndex], mask);
      if (cachedContours[handIndex] != null && (unchangedMask || deferContourRebuild[handIndex])) {
         deferContourRebuild[handIndex] = unchangedMask && deferContourRebuild[handIndex];
         if (!unchangedMask) {
            deferContourRebuild[handIndex] = false;
         }

         return cachedContours[handIndex];
      } else {
         cachedContours[handIndex] = buildContours(
            mask,
            resolution,
            width,
            height,
            Math.max(MINIMUM_UNUSED_CONTOUR_SCALE, Math.min(MAXIMUM_UNUSED_CONTOUR_SCALE, (float)Math.hypot(width, height) / UNUSED_CONTOUR_SCALE_DIVISOR))
         );
         cachedContourMasks[handIndex] = (long[])mask.clone();
         deferContourRebuild[handIndex] = true;
         return cachedContours[handIndex];
      }
   }

   private static float[] resampleContour(float[] points) {
      int pointCount = points.length / 2;
      if (pointCount < 3) {
         return null;
      }

      float[] cumulativeLengths = new float[pointCount + 1];
      int startIndex = 0;

      for (int index = 0; index < pointCount; index++) {
         int next = (index + 1) % pointCount;
         float deltaX = points[next * 2] - points[index * 2];
         float deltaY = points[next * 2 + 1]
            - points[index * 2 + 1];
         cumulativeLengths[index + 1] = cumulativeLengths[index]
            + (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY);
         if (points[index * 2 + 1] < points[startIndex * 2 + 1] - CONTOUR_START_Y_EPSILON
            || Math.abs(points[index * 2 + 1] - points[startIndex * 2 + 1]) <= CONTOUR_START_EQUAL_Y_EPSILON
               && points[index * 2] < points[startIndex * 2]) {
            startIndex = index;
         }
      }

      float perimeter = cumulativeLengths[pointCount];
      if (perimeter < MINIMUM_RESAMPLED_PERIMETER) {
         return null;
      }

      float[] resampledPoints = new float[256];
      float startDistance = cumulativeLengths[startIndex];

      for (int sampleIndex = 0; sampleIndex < 128; sampleIndex++) {
         float distance = (startDistance + perimeter * sampleIndex / CONTOUR_RESAMPLE_COUNT)
            % perimeter;
         sampleContour(points, cumulativeLengths, distance, interpolatedUv);
         resampledPoints[sampleIndex * 2] = interpolatedUv[0];
         resampledPoints[sampleIndex * 2 + 1] = interpolatedUv[1];
      }

      return resampledPoints;
   }

   public static void captureProjectionBasis(boolean rightHand, PoseStack poseStack) {
      if (isEditorActive()) {
         Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix())
            .mul(RenderSystem.getModelViewStack())
            .mul(poseStack.last().pose());
         Minecraft minecraft = Minecraft.getInstance();
         int screenWidth = minecraft.getWindow().getScreenWidth();
         int screenHeight = minecraft.getWindow().getScreenHeight();
         Vector4f origin = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
         projection.transform(origin);
         if (!(origin.w <= BASIS_ORIGIN_W_EPSILON)) {
            float originX = (origin.x / origin.w * BASIS_ORIGIN_X_HALF_SCALE + BASIS_ORIGIN_X_CENTER) * screenWidth;
            float originY = (BASIS_ORIGIN_Y_CENTER - origin.y / origin.w * BASIS_ORIGIN_Y_HALF_SCALE) * screenHeight;
            float step = BASIS_PROJECTION_STEP;
            float signedStep = rightHand ? step : -step;
            Vector4f xBasis = new Vector4f(signedStep, 0.0F, 0.0F, 1.0F);
            Vector4f yBasis = new Vector4f(0.0F, step, 0.0F, 1.0F);
            projection.transform(xBasis);
            projection.transform(yBasis);
            if (!(xBasis.w <= BASIS_X_W_EPSILON) && !(yBasis.w <= BASIS_Y_W_EPSILON)) {
               dragController.setTranslationJacobian(
                  rightHand,
                  ((xBasis.x / xBasis.w * BASIS_X_X_HALF_SCALE + BASIS_X_X_CENTER) * screenWidth - originX)
                     / step,
                  ((yBasis.x / yBasis.w * BASIS_Y_X_HALF_SCALE + BASIS_Y_X_CENTER) * screenWidth - originX)
                     / step,
                  ((BASIS_X_Y_CENTER - xBasis.y / xBasis.w * BASIS_X_Y_HALF_SCALE) * screenHeight - originY)
                     / step,
                  ((BASIS_Y_Y_CENTER - yBasis.y / yBasis.w * BASIS_Y_Y_HALF_SCALE) * screenHeight - originY)
                     / step
               );
            }
         }
      }
   }

   static void emitDashSegment(
      BufferBuilder buffer,
      float[] points,
      float[] cumulativeLengths,
      float start,
      float end,
      int color,
      float halfWidth
   ) {
      if (!(end - start < MINIMUM_DASH_INTERVAL)) {
         sampleContour(points, cumulativeLengths, start, segmentStart);
         sampleContour(points, cumulativeLengths, end, segmentEnd);
         float deltaX = segmentEnd[0] - segmentStart[0];
         float deltaY = segmentEnd[1] - segmentStart[1];
         float length = (float)Math.sqrt(
            deltaX * deltaX + deltaY * deltaY
         );
         if (!(length < DASH_SEGMENT_LENGTH_EPSILON)) {
            deltaX /= length;
            deltaY /= length;
            float normalX = -deltaY;
            float normalY = deltaX;
            float fringeWidth = DASH_FRINGE_WIDTH;
            int transparentColor = color & TRANSPARENT_RGB_MASK;
            emitQuad(
               buffer,
               segmentStart[0] - normalX * halfWidth,
               segmentStart[1] - normalY * halfWidth,
               color,
               segmentStart[0] + normalX * halfWidth,
               segmentStart[1] + normalY * halfWidth,
               color,
               segmentEnd[0] + normalX * halfWidth,
               segmentEnd[1] + normalY * halfWidth,
               color,
               segmentEnd[0] - normalX * halfWidth,
               segmentEnd[1] - normalY * halfWidth,
               color
            );
            emitQuad(
               buffer,
               segmentStart[0] - normalX * (halfWidth + fringeWidth),
               segmentStart[1] - normalY * (halfWidth + fringeWidth),
               transparentColor,
               segmentStart[0] - normalX * halfWidth,
               segmentStart[1] - normalY * halfWidth,
               color,
               segmentEnd[0] - normalX * halfWidth,
               segmentEnd[1] - normalY * halfWidth,
               color,
               segmentEnd[0] - normalX * (halfWidth + fringeWidth),
               segmentEnd[1] - normalY * (halfWidth + fringeWidth),
               transparentColor
            );
            emitQuad(
               buffer,
               segmentStart[0] + normalX * (halfWidth + fringeWidth),
               segmentStart[1] + normalY * (halfWidth + fringeWidth),
               transparentColor,
               segmentStart[0] + normalX * halfWidth,
               segmentStart[1] + normalY * halfWidth,
               color,
               segmentEnd[0] + normalX * halfWidth,
               segmentEnd[1] + normalY * halfWidth,
               color,
               segmentEnd[0] + normalX * (halfWidth + fringeWidth),
               segmentEnd[1] + normalY * (halfWidth + fringeWidth),
               transparentColor
            );
            emitQuad(
               buffer,
               segmentStart[0] - normalX * halfWidth - deltaX * fringeWidth,
               segmentStart[1] - normalY * halfWidth - deltaY * fringeWidth,
               transparentColor,
               segmentStart[0] + normalX * halfWidth - deltaX * fringeWidth,
               segmentStart[1] + normalY * halfWidth - deltaY * fringeWidth,
               transparentColor,
               segmentStart[0] + normalX * halfWidth,
               segmentStart[1] + normalY * halfWidth,
               color,
               segmentStart[0] - normalX * halfWidth,
               segmentStart[1] - normalY * halfWidth,
               color
            );
            emitQuad(
               buffer,
               segmentEnd[0] - normalX * halfWidth,
               segmentEnd[1] - normalY * halfWidth,
               color,
               segmentEnd[0] + normalX * halfWidth,
               segmentEnd[1] + normalY * halfWidth,
               color,
               segmentEnd[0] + normalX * halfWidth + deltaX * fringeWidth,
               segmentEnd[1] + normalY * halfWidth + deltaY * fringeWidth,
               transparentColor,
               segmentEnd[0] - normalX * halfWidth + deltaX * fringeWidth,
               segmentEnd[1] - normalY * halfWidth + deltaY * fringeWidth,
               transparentColor
            );
         }
      }
   }

   static List<sg.HandPoseEditorRenderer.OutlineLoop> smoothContours(
      boolean rightHand,
      List<float[]> contours,
      float width,
      float height,
      long nowNanos
   ) {
      int handIndex = rightHand ? 0 : 1;
      boolean hasRecentLoops = normalizedLoops[handIndex] != null && nowNanos - loopUpdateNanos[handIndex] < CONTOUR_CONTINUITY_NANOS;
      List<sg.HandPoseEditorRenderer.OutlineLoop> previousLoops = hasRecentLoops ? normalizedLoops[handIndex] : null;
      float deltaSeconds = hasRecentLoops
         ? Math.min(MAXIMUM_CONTOUR_DELTA_SECONDS, (float)(nowNanos - loopUpdateNanos[handIndex]) / CONTOUR_NANOS_PER_SECOND)
         : INITIAL_CONTOUR_DELTA_SECONDS;
      List<sg.HandPoseEditorRenderer.OutlineLoop> nextLoops = new ArrayList<>(contours.size());
      boolean[] matchedLoops = previousLoops == null ? null : new boolean[previousLoops.size()];

      for (float[] points : contours) {
         float[] resampledPoints = resampleContour(points);
         if (resampledPoints != null) {
            for (int pointIndex = 0; pointIndex < resampledPoints.length; pointIndex += 2) {
               resampledPoints[pointIndex] /= width;
               resampledPoints[pointIndex + 1] = resampledPoints[pointIndex + 1]
                  / height;
            }

            float centerX = 0.0F;
            float centerY = 0.0F;

            for (int centerPointIndex = 0; centerPointIndex < resampledPoints.length; centerPointIndex += 2) {
               centerX += resampledPoints[centerPointIndex];
               centerY += resampledPoints[centerPointIndex + 1];
            }

            centerX /= resampledPoints.length / 2.0F;
            centerY /= resampledPoints.length / 2.0F;
            sg.HandPoseEditorRenderer.OutlineLoop matchedLoop = null;
            if (previousLoops != null) {
               float nearestDistance = MAXIMUM_CONTOUR_MATCH_DISTANCE;
               int nearestIndex = -1;

               for (int previousIndex = 0; previousIndex < previousLoops.size(); previousIndex++) {
                  if (!matchedLoops[previousIndex]) {
                     float[] previousPoints = previousLoops.get(previousIndex).points;
                     float previousCenterX = 0.0F;
                     float previousCenterY = 0.0F;

                     for (int previousPointIndex = 0;
                        previousPointIndex < previousPoints.length;
                        previousPointIndex += 2
                     ) {
                        previousCenterX += previousPoints[previousPointIndex];
                        previousCenterY += previousPoints[previousPointIndex + 1];
                     }

                     previousCenterX /= previousPoints.length / 2.0F;
                     previousCenterY /= previousPoints.length / 2.0F;
                     float centerDistance = (float)Math.hypot(
                        centerX - previousCenterX, centerY - previousCenterY
                     );
                     if (centerDistance < nearestDistance) {
                        nearestDistance = centerDistance;
                        nearestIndex = previousIndex;
                     }
                  }
               }

               if (nearestIndex >= 0) {
                  matchedLoops[nearestIndex] = true;
                  matchedLoop = previousLoops.get(nearestIndex);
               }
            }

            sg.HandPoseEditorRenderer.OutlineLoop nextLoop = new sg.HandPoseEditorRenderer.OutlineLoop();
            nextLoop.dashCount = matchedLoop == null ? 0 : matchedLoop.dashCount;
            if (matchedLoop == null) {
               nextLoop.points = resampledPoints;
               nextLoop.reveal = 0.0F;
            } else {
               float[] alignedPoints = alignContourStart(matchedLoop.points, resampledPoints);

               for (int coordinateIndex = 0; coordinateIndex < alignedPoints.length; coordinateIndex++) {
                  alignedPoints[coordinateIndex] = matchedLoop.points[coordinateIndex]
                     + (alignedPoints[coordinateIndex] - matchedLoop.points[coordinateIndex]) * CONTOUR_SMOOTH_PROGRESS;
               }

               nextLoop.points = alignedPoints;
               nextLoop.reveal = Math.min(1.0F, matchedLoop.reveal + deltaSeconds * CONTOUR_REVEAL_RATE);
            }

            nextLoops.add(nextLoop);
         }
      }

      normalizedLoops[handIndex] = nextLoops;
      loopUpdateNanos[handIndex] = nowNanos;
      List<sg.HandPoseEditorRenderer.OutlineLoop> screenLoops = new ArrayList<>(nextLoops.size());

      for (sg.HandPoseEditorRenderer.OutlineLoop normalizedLoop : nextLoops) {
         sg.HandPoseEditorRenderer.OutlineLoop screenLoop = new sg.HandPoseEditorRenderer.OutlineLoop();
         screenLoop.points = new float[normalizedLoop.points.length];
         screenLoop.reveal = normalizedLoop.reveal;
         screenLoop.dashCount = normalizedLoop.dashCount;
         screenLoop.normalizedLoop = normalizedLoop;

         for (int screenPointIndex = 0; screenPointIndex < normalizedLoop.points.length; screenPointIndex += 2) {
            screenLoop.points[screenPointIndex] = normalizedLoop.points[screenPointIndex]
               * width;
            screenLoop.points[screenPointIndex + 1] = normalizedLoop.points[screenPointIndex + 1]
               * height;
         }

         screenLoops.add(screenLoop);
      }

      return screenLoops;
   }

   private static void addGridEdge(
      List<int[]> edges,
      int startX,
      int startY,
      int endX,
      int endY,
      int resolution
   ) {
      edges.add(
         new int[]{
            startY * (resolution + 1) + startX,
            endY * (resolution + 1) + endX,
            0
         }
      );
   }

   private static float toGridRadius(float radius, float pixelScale) {
      return Math.max(MINIMUM_GRID_RADIUS, Math.min(MAXIMUM_GRID_RADIUS, radius / pixelScale));
   }

   static void emitDashedContour(
      BufferBuilder buffer,
      float[] points,
      float phase,
      int color,
      float halfWidth,
      int dashCount
   ) {
      int pointCount = points.length / 2;
      if (pointCount >= 3) {
         float[] cumulativeLengths = new float[pointCount + 1];

         for (int index = 0; index < pointCount; index++) {
            int next = (index + 1) % pointCount;
            float deltaX = points[next * 2] - points[index * 2];
            float deltaY = points[next * 2 + 1]
               - points[index * 2 + 1];
            cumulativeLengths[index + 1] = cumulativeLengths[index]
               + (float)Math.sqrt(deltaX * deltaX + deltaY * deltaY);
         }

         float perimeter = cumulativeLengths[pointCount];
         if (!(perimeter < MINIMUM_DASH_PERIMETER)) {
            int count = Math.max(4, dashCount);
            float spacing = perimeter / count;
            float dashLength = spacing * DASH_LENGTH_FACTOR;
            float phaseOffset = (phase - (float)Math.floor(phase)) * spacing;

            for (int dashIndex = 0; dashIndex < count; dashIndex++) {
               float start = (phaseOffset + dashIndex * spacing)
                  % perimeter;
               float end = start + dashLength;
               if (end <= perimeter) {
                  emitDashSegment(
                     buffer,
                     points,
                     cumulativeLengths,
                     start,
                     end,
                     color,
                     halfWidth
                  );
               } else {
                  emitDashSegment(
                     buffer,
                     points,
                     cumulativeLengths,
                     start,
                     perimeter,
                     color,
                     halfWidth
                  );
                  emitDashSegment(
                     buffer,
                     points,
                     cumulativeLengths,
                     0.0F,
                     end - perimeter,
                     color,
                     halfWidth
                  );
               }
            }
         }
      }
   }

   private static int pushEmptyPixel(
      long[] mask,
      boolean[] visited,
      int[] stack,
      int stackSize,
      int pixelIndex,
      int resolution
   ) {
      if (!visited[pixelIndex] && (mask[pixelIndex >> 6] & 1L << (pixelIndex & 63)) == 0L) {
         visited[pixelIndex] = true;
         stack[stackSize] = pixelIndex;
         return stackSize + 1;
      } else {
         return stackSize;
      }
   }

   private static void renderHints(float[] bounds, float visibility) {
      if (!(visibility <= HINT_VISIBILITY_THRESHOLD)) {
         Minecraft minecraft = Minecraft.getInstance();
         float screenWidth = minecraft.getWindow().getGuiScaledWidth();
         float screenHeight = minecraft.getWindow().getGuiScaledHeight();
         float textSize = HINT_TEXT_SIZE;
         float columnGap = HINT_COLUMN_GAP;
         float paddingX = HINT_PADDING_X;
         float paddingY = HINT_PADDING_Y;
         float rowHeight = Fonts.SUS_MEDIUM.get(textSize).fontSize() + HINT_ROW_GAP;
         float keyWidth = 0.0F;
         float descriptionWidth = 0.0F;

         for (sg.HandPoseEditorRenderer.Hint hint : HINTS) {
            keyWidth = Math.max(
               keyWidth, Fonts.SUS_MEDIUM.get(textSize).stringWidth(hint.key())
            );
            descriptionWidth = Math.max(
               descriptionWidth, Fonts.SUS_MEDIUM.get(textSize).stringWidth(hint.what())
            );
         }

         float width = paddingX * 2.0F
            + keyWidth
            + columnGap
            + descriptionWidth;
         float height = paddingY * 2.0F + rowHeight * HINTS.length;
         float x = bounds[0] + bounds[2] + HINT_RIGHT_GAP;
         if (x + width > screenWidth - HINT_RIGHT_SCREEN_MARGIN) {
            x = bounds[0] - width - HINT_LEFT_GAP;
         }

         x = Math.max(HINT_MIN_X, Math.min(x, screenWidth - width - HINT_MAX_X_MARGIN));
         float y = bounds[1] + bounds[3] / 2.0F - height / 2.0F;
         y = Math.max(HINT_MIN_Y, Math.min(y, screenHeight - height - HINT_MAX_Y_MARGIN));
         int fillColor = ColorUtils.argb(16, 16, 18, Math.round(HINT_FILL_ALPHA * visibility));
         int outlineColor = ColorUtils.argb(255, 255, 255, Math.round(HINT_OUTLINE_ALPHA * visibility));
         int keyColor = ColorUtils.argb(255, 255, 255, Math.round(HINT_KEY_ALPHA * visibility));
         int descriptionColor = ColorUtils.argb(160, 163, 170, Math.round(HINT_DESCRIPTION_ALPHA * visibility));
         sg.ShaderGuiDrawing.Shadow.draw(
            x,
            y,
            width,
            height,
            HINT_SHADOW_RADIUS,
            ColorUtils.argb(0, 0, 0, Math.round(HINT_SHADOW_ALPHA * visibility)),
            HINT_SHADOW_SPREAD,
            HINT_SHADOW_BLUR,
            HINT_SHADOW_FIRST_INTENSITY,
            HINT_SHADOW_SECOND_INTENSITY,
            HINT_SHADOW_NOISE
         );
         sg.ShaderGuiDrawing.Rounded.draw(
            x,
            y,
            width,
            height,
            HINT_FILL_RADIUS,
            fillColor
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            x,
            y,
            width,
            height,
            HINT_OUTLINE_RADIUS,
            outlineColor,
            1.0F
         );
         float rowY = y + paddingY;

         for (sg.HandPoseEditorRenderer.Hint renderHint : HINTS) {
            float centerY = rowY + rowHeight / 2.0F;
            Fonts.SUS_MEDIUM
               .get(textSize)
               .drawStringVerticallyCentered(
                  renderHint.key(),
                  x + paddingX,
                  centerY,
                  keyColor
               );
            Fonts.SUS_MEDIUM
               .get(textSize)
               .drawStringVerticallyCentered(
                  renderHint.what(),
                  x + paddingX + keyWidth + columnGap,
                  centerY,
                  descriptionColor
               );
            rowY += rowHeight;
         }
      }
   }

   static long[] erodeMask(long[] mask, int resolution, float radius) {
      int[] verticalDistances = verticalDistanceTransform(mask, resolution, false, true);
      return thresholdDistanceMask(verticalDistances, resolution, radius, false);
   }

   public static MultiBufferSource beginCapture(MultiBufferSource buffers) {
      captureBuffers = buffers;
      trackers.clear();
      minVertexX = minVertexY = minVertexZ = INITIAL_MIN_VERTEX;
      maxVertexX = maxVertexY = maxVertexZ = INITIAL_MAX_VERTEX;
      hasCapturedVertices = false;
      return trackingBuffers;
   }

   public static void renderOverlay() {
      Minecraft minecraft = Minecraft.getInstance();
      long nowNanos = System.nanoTime();
      float visibility = dragController.hoverProgress() * (dragController.isDragging() ? 1.0F : IDLE_OUTLINE_ALPHA_FACTOR);
      if (!(visibility <= OUTLINE_VISIBILITY_THRESHOLD)) {
         boolean rightHand = dragController.highlightedRightHand();
         float[] bounds = dragController.recentProjectedBounds(rightHand, nowNanos);
         if (bounds != null) {
            float guiScale = (float)Math.max(1.0, minecraft.getWindow().getGuiScale());
            float[] guiBounds = new float[]{
               bounds[0] / guiScale,
               bounds[1] / guiScale,
               (bounds[2] - bounds[0]) / guiScale,
               (bounds[3] - bounds[1]) / guiScale
            };
            float hintVisibility = dragController.isDragging() ? 0.0F : dragController.hoverProgress();
            if (renderSilhouetteOutline(
               rightHand,
               bounds,
               dragController.silhouetteBits(rightHand),
               dragController.silhouetteResolution(rightHand),
               guiScale,
               visibility,
               nowNanos
            )) {
               renderHints(guiBounds, hintVisibility);
            } else {
               float x = guiBounds[0];
               float y = guiBounds[1];
               float width = guiBounds[2];
               float height = guiBounds[3];
               float padding = 2.0F + FALLBACK_PADDING_GAIN * visibility;
               int alpha = Math.round(FALLBACK_OUTLINE_ALPHA * visibility);
               sg.ShaderGuiDrawing.Shadow.draw(
                  x - padding,
                  y - padding,
                  width + padding * 2.0F,
                  height + padding * 2.0F,
                  FALLBACK_SHADOW_RADIUS,
                  ColorUtils.argb(0, 0, 0, Math.round(FALLBACK_SHADOW_ALPHA * visibility)),
                  FALLBACK_SHADOW_SPREAD,
                  FALLBACK_SHADOW_BLUR,
                  FALLBACK_SHADOW_FIRST_INTENSITY,
                  FALLBACK_SHADOW_SECOND_INTENSITY,
                  FALLBACK_SHADOW_NOISE
               );
               sg.ShaderGuiDrawing.DashOutline.draw(
                  x - padding,
                  y - padding,
                  width + padding * 2.0F,
                  height + padding * 2.0F,
                  FALLBACK_OUTLINE_RADIUS,
                  ColorUtils.argb(255, 255, 255, alpha),
                  FALLBACK_LINE_WIDTH,
                  1.0F
               );
               renderHints(guiBounds, hintVisibility);
            }
         }
      }
   }

   private static boolean isControlDown() {
      long window = Minecraft.getInstance().getWindow().getWindow();
      return InputConstants.isKeyDown(window, 341) || InputConstants.isKeyDown(window, 345);
   }

   private static long[] thresholdDistanceMask(int[] verticalDistances, int resolution, float radius, boolean dilate) {
      long[] mask = new long[resolution * resolution + 63 >> 6];
      int searchRadius = (int)Math.ceil(radius);
      float radiusSquared = radius * radius;

      for (int y = 0; y < resolution; y++) {
         int rowOffset = y * resolution;

         for (int x = 0; x < resolution; x++) {
            float nearestDistanceSquared = INITIAL_NEAREST_DISTANCE_SQUARED;
            int minX = Math.max(0, x - searchRadius);
            int maxX = Math.min(resolution - 1, x + searchRadius);

            for (int candidateX = minX;
               candidateX <= maxX;
               candidateX++
            ) {
               int verticalDistance = verticalDistances[rowOffset + candidateX];
               float distanceSquared = (float)verticalDistance * verticalDistance
                  + (float)(candidateX - x) * (candidateX - x);
               if (distanceSquared < nearestDistanceSquared) {
                  nearestDistanceSquared = distanceSquared;
               }
            }

            if (!dilate) {
               float leftBorderDistanceSquared = (float)(x + 1) * (x + 1);
               float rightBorderDistanceSquared = (float)(resolution - x)
                  * (resolution - x);
               nearestDistanceSquared = Math.min(nearestDistanceSquared, Math.min(leftBorderDistanceSquared, rightBorderDistanceSquared));
            }

            boolean withinRadius = nearestDistanceSquared <= radiusSquared;
            boolean occupied = dilate == withinRadius;
            if (occupied) {
               int pixelIndex = rowOffset + x;
               mask[pixelIndex >> 6] = mask[pixelIndex >> 6]
                  | 1L << (pixelIndex & 63);
            }
         }
      }

      return mask;
   }

   static long[] openMask(long[] mask, int resolution, float radius) {
      return dilateMask(erodeMask(mask, resolution, radius), resolution, radius);
   }

   private static long[] rasterizeCapturedBounds(
      Matrix4f projection,
      int screenWidth,
      int screenHeight,
      float minX,
      float minY,
      float maxX,
      float maxY
   ) {
      float width = maxX - minX;
      float height = maxY - minY;
      if (!(width < 1.0F) && !(height < 1.0F)) {
         int resolution = 128;
         return rasterizeTrackedGeometry(
            projection,
            screenWidth,
            screenHeight,
            minX,
            minY,
            width,
            height,
            resolution
         );
      } else {
         return null;
      }
   }

   private static void emitQuad(
      BufferBuilder buffer,
      float firstX,
      float firstY,
      int firstColor,
      float secondX,
      float secondY,
      int secondColor,
      float thirdX,
      float thirdY,
      int thirdColor,
      float fourthX,
      float fourthY,
      int fourthColor
   ) {
      buffer.addVertex(firstX, firstY, 0.0F).setColor(firstColor);
      buffer.addVertex(secondX, secondY, 0.0F).setColor(secondColor);
      buffer.addVertex(thirdX, thirdY, 0.0F).setColor(thirdColor);
      buffer.addVertex(fourthX, fourthY, 0.0F).setColor(fourthColor);
   }

   private static int clampGridCoordinate(int coordinate, int resolution) {
      return coordinate < 0 ? 0 : Math.min(coordinate, resolution - 1);
   }

   private static int[] verticalDistanceTransform(long[] mask, int resolution, boolean targetOccupied, boolean includeBorder) {
      int[] distances = verticalDistanceScratch;
      int maximumDistance = resolution + 2;

      for (int x = 0; x < resolution; x++) {
         int distance = includeBorder ? 1 : maximumDistance;

         for (int y = 0; y < resolution; y++) {
            int pixelIndex = y * resolution + x;
            boolean target = (mask[pixelIndex >> 6] & 1L << (pixelIndex & 63))
               != 0L
               == targetOccupied;
            distance = target ? 0 : Math.min(maximumDistance, distance + 1);
            distances[pixelIndex] = distance;
         }

         distance = includeBorder ? 1 : maximumDistance;

         for (int reverseY = resolution - 1; reverseY >= 0; reverseY--) {
            int reversePixelIndex = reverseY * resolution + x;
            boolean reverseTarget = (mask[reversePixelIndex >> 6] & 1L << (reversePixelIndex & 63))
               != 0L
               == targetOccupied;
            distance = reverseTarget ? 0 : Math.min(maximumDistance, distance + 1);
            distances[reversePixelIndex] = Math.min(
               distances[reversePixelIndex], distance
            );
         }
      }

      return distances;
   }

   static float advanceDashPhase(float phase, float deltaSeconds, float spacing) {
      if (spacing <= DASH_PHASE_SPACING_EPSILON) {
         return phase;
      }

      float nextPhase = phase + deltaSeconds * DASH_SPEED / spacing;
      return nextPhase - (float)Math.floor(nextPhase);
   }

   private static void showResetMessage(String message) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.gui != null) {
         minecraft.gui.setOverlayMessage(Component.literal(message), false);
      }
   }

   public static void resetBothHands() {
      dragController.resetAll();
      markConfigDirty();
      showResetMessage(RESET_BOTH_MESSAGE);
   }

   public static void update() {
      Minecraft minecraft = Minecraft.getInstance();
      long nowNanos = System.nanoTime();
      float deltaSeconds = updateDeltaSeconds(nowNanos);
      sg.HudEditor hudEditor = sg.HudEditor.getInstance();
      double mouseX = minecraft.mouseHandler.xpos();
      double mouseY = minecraft.mouseHandler.ypos();
      dragController.update(
         deltaSeconds,
         minecraft.getWindow().getScreenWidth(),
         minecraft.getWindow().getScreenHeight(),
         mouseX,
         mouseY,
         hudEditor != null && hudEditor.isPointerOverDraggable(mouseX, mouseY),
         hudEditor != null && hudEditor.hasInteractingItem(),
         isEditorActive(),
         nowNanos
      );
      sg.HandSilhouetteCapture.updateIdleCleanup(needsSilhouetteCapture(), nowNanos);
      if (configDirty && !isEditorActive()) {
         configDirty = false;

         try {
            ModuleConfigSerializer.getInstance().saveCurrent();
         } catch (Throwable saveFailure) {
         }
      }
   }

   static boolean hasSelfIntersections(float[] points) {
      int pointCount = points.length / 2;

      for (int firstIndex = 0; firstIndex < pointCount; firstIndex++) {
         int firstNext = (firstIndex + 1) % pointCount;

         for (int secondIndex = firstIndex + 2;
            secondIndex < pointCount;
            secondIndex++
         ) {
            int secondNext = (secondIndex + 1) % pointCount;
            if (secondNext != firstIndex
               && segmentsIntersect(
                  points[firstIndex * 2],
                  points[firstIndex * 2 + 1],
                  points[firstNext * 2],
                  points[firstNext * 2 + 1],
                  points[secondIndex * 2],
                  points[secondIndex * 2 + 1],
                  points[secondNext * 2],
                  points[secondNext * 2 + 1]
               )) {
               return true;
            }
         }
      }

      return false;
   }

   private static boolean renderSilhouetteOutline(
      boolean rightHand,
      float[] bounds,
      long[] mask,
      int resolution,
      float guiScale,
      float visibility,
      long nowNanos
   ) {
      if (mask != null && resolution > 0) {
         float width = (bounds[2] - bounds[0]) / guiScale;
         float height = (bounds[3] - bounds[1]) / guiScale;
         float x = bounds[0] / guiScale;
         float y = bounds[1] / guiScale;
         if (!(width < 2.0F) && !(height < 2.0F)) {
            float contourWidth = (bounds[2] - bounds[0]) / guiScale;
            float contourHeight = (bounds[3] - bounds[1]) / guiScale;
            List<sg.HandPoseEditorRenderer.OutlineLoop> loops = smoothContours(
               rightHand,
               getCachedContours(rightHand, mask, resolution, contourWidth, contourHeight),
               contourWidth,
               contourHeight,
               nowNanos
            );
            if (loops.isEmpty()) {
               return false;
            }

            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
            int shadowAlpha = Math.round(SILHOUETTE_SHADOW_ALPHA * visibility);
            int lineAlpha = Math.round(SILHOUETTE_LINE_ALPHA * visibility);
            float maximumPerimeter = 0.0F;

            for (sg.HandPoseEditorRenderer.OutlineLoop loop : loops) {
               float[] points = loop.points;
               int pointCount = points.length / 2;
               float perimeter = 0.0F;

               for (int index = 0; index < pointCount; index++) {
                  int next = (index + 1) % pointCount;
                  perimeter += (float)Math.hypot(
                     points[next * 2] - points[index * 2],
                     points[next * 2 + 1] - points[index * 2 + 1]
                  );
               }

               maximumPerimeter = Math.max(maximumPerimeter, perimeter);
            }

            float targetSpacing = Math.min(MAXIMUM_DASH_SPACING, Math.max(MINIMUM_DASH_SPACING, maximumPerimeter / DASH_SPACING_PERIMETER_DIVISOR));
            float deltaSeconds = lastOutlineNanos == 0L ? INITIAL_OUTLINE_DELTA_SECONDS : (float)(nowNanos - lastOutlineNanos) / OUTLINE_NANOS_PER_SECOND;
            lastOutlineNanos = nowNanos;
            deltaSeconds = Math.max(0.0F, Math.min(MAXIMUM_OUTLINE_DELTA_SECONDS, deltaSeconds));
            if (!(dashSpacing <= 0.0F) && !(deltaSeconds >= DASH_SPACING_RESET_DELTA_SECONDS)) {
               dashSpacing = dashSpacing + (targetSpacing - dashSpacing) * (1.0F - (float)Math.exp(-deltaSeconds * DASH_SPACING_SMOOTH_RATE));
            } else {
               dashSpacing = targetSpacing;
            }

            float spacing = dashSpacing;
            dashPhase = advanceDashPhase(dashPhase, deltaSeconds, spacing);
            float halfWidth = OUTLINE_HALF_WIDTH;

            for (sg.HandPoseEditorRenderer.OutlineLoop renderLoop : loops) {
               float[] renderPoints = renderLoop.points;

               for (int pointIndex = 0; pointIndex < renderPoints.length; pointIndex += 2) {
                  renderPoints[pointIndex] += x;
                  renderPoints[pointIndex + 1] = renderPoints[pointIndex + 1]
                     + y;
               }

               float reveal = renderLoop.reveal
                  * renderLoop.reveal
                  * (REVEAL_SMOOTHSTEP_THREE - 2.0F * renderLoop.reveal);
               int shadowColor = ColorUtils.argb(0, 0, 0, Math.round(shadowAlpha * reveal));
               int lineColor = ColorUtils.argb(255, 255, 255, Math.round(lineAlpha * reveal));
               float renderPerimeter = 0.0F;
               int renderPointCount = renderPoints.length / 2;

               for (int renderIndex = 0; renderIndex < renderPointCount; renderIndex++) {
                  int renderNext = (renderIndex + 1) % renderPointCount;
                  renderPerimeter += (float)Math.hypot(
                     renderPoints[renderNext * 2] - renderPoints[renderIndex * 2],
                     renderPoints[renderNext * 2 + 1] - renderPoints[renderIndex * 2 + 1]
                  );
               }

               int dashCount = chooseDashCount(renderPerimeter, spacing, renderLoop.dashCount);
               if (renderLoop.normalizedLoop != null) {
                  renderLoop.normalizedLoop.dashCount = dashCount;
               }

               renderLoop.dashCount = dashCount;
               emitDashedContour(
                  buffer,
                  renderPoints,
                  dashPhase,
                  shadowColor,
                  halfWidth + SHADOW_LINE_WIDTH_GAIN,
                  dashCount
               );
               emitDashedContour(
                  buffer,
                  renderPoints,
                  dashPhase,
                  lineColor,
                  halfWidth,
                  dashCount
               );
            }

            MeshData mesh = buffer.build();
            if (mesh != null) {
               RenderType.gui().draw(mesh);
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static float quadEdgeCrossProduct(int first, int second, float x, float y) {
      return (projectedQuadX[second] - projectedQuadX[first]) * (y - projectedQuadY[first])
         - (projectedQuadY[second] - projectedQuadY[first]) * (x - projectedQuadX[first]);
   }

   public static boolean shouldCapture(ItemDisplayContext displayContext) {
      return displayContext.firstPerson() && isEditorActive();
   }

   public static void cancelDrag() {
      dragController.endDrag();
   }

   static void blendMaskValues(float[] values, long[] mask, int resolution, float progress) {
      int pixelCount = resolution * resolution;

      for (int index = 0; index < pixelCount; index++) {
         float target = (mask[index >> 6] & 1L << (index & 63)) != 0L
            ? 1.0F
            : 0.0F;
         values[index] += (target - values[index])
            * progress;
      }
   }

   private static final class AtlasIndex {
      final Map<ResourceLocation, TextureAtlasSprite> sprites;
      final float[] minU;
      final float[] minV;
      final float[] maxU;
      final float[] maxV;
      final SpriteContents[] contents;
      final int[][] buckets = new int[4096][];
      private static final float BUCKET_RESOLUTION = 64.0F;

      private static int getBucketCoordinate(float uv) {
         int coordinate = (int)(uv * BUCKET_RESOLUTION);
         return coordinate < 0 ? 0 : Math.min(coordinate, 63);
      }

      SpriteContents findSprite(float u, float v, float[] bounds) {
         int[] indices = this.buckets[getBucketCoordinate(v) * 64 + getBucketCoordinate(u)];
         if (indices == null) {
            return null;
         }

         for (int index : indices) {
            if (u >= this.minU[index]
               && u <= this.maxU[index]
               && v >= this.minV[index]
               && v <= this.maxV[index]) {
               bounds[0] = this.minU[index];
               bounds[1] = this.minV[index];
               bounds[2] = this.maxU[index];
               bounds[3] = this.maxV[index];
               return this.contents[index];
            }
         }

         return null;
      }

      AtlasIndex(Map<ResourceLocation, TextureAtlasSprite> sprites) {
         this.sprites = sprites;
         int spriteCount = sprites.size();
         this.minU = new float[spriteCount];
         this.minV = new float[spriteCount];
         this.maxU = new float[spriteCount];
         this.maxV = new float[spriteCount];
         this.contents = new SpriteContents[spriteCount];
         List<List<Integer>> buckets = new ArrayList<>(4096);

         for (int bucketIndex = 0; bucketIndex < 4096; bucketIndex++) {
            buckets.add(null);
         }

         int spriteIndex = 0;

         for (TextureAtlasSprite sprite : sprites.values()) {
            this.minU[spriteIndex] = sprite.getU0();
            this.minV[spriteIndex] = sprite.getV0();
            this.maxU[spriteIndex] = sprite.getU1();
            this.maxV[spriteIndex] = sprite.getV1();
            this.contents[spriteIndex] = sprite.contents();
            int minBucketX = getBucketCoordinate(this.minU[spriteIndex]);
            int maxBucketX = getBucketCoordinate(this.maxU[spriteIndex]);
            int minBucketY = getBucketCoordinate(this.minV[spriteIndex]);
            int maxBucketY = getBucketCoordinate(this.maxV[spriteIndex]);

            for (int bucketY = minBucketY;
               bucketY <= maxBucketY;
               bucketY++
            ) {
               for (int bucketX = minBucketX;
                  bucketX <= maxBucketX;
                  bucketX++
               ) {
                  int bucketIndexForSprite = bucketY * 64 + bucketX;
                  List<Integer> indices = buckets.get(bucketIndexForSprite);
                  if (indices == null) {
                     buckets.set(bucketIndexForSprite, indices = new ArrayList<>(4));
                  }

                  indices.add(spriteIndex);
               }
            }

            spriteIndex++;
         }

         for (int outputBucket = 0; outputBucket < 4096; outputBucket++) {
            List<Integer> sourceIndices = buckets.get(outputBucket);
            if (sourceIndices != null) {
               int[] outputIndices = new int[sourceIndices.size()];

               for (int index = 0; index < outputIndices.length; index++) {
                  outputIndices[index] = sourceIndices.get(index);
               }

               this.buckets[outputBucket] = outputIndices;
            }
         }
      }
   }

   private record Hint(String key, String what) {
   }

   static final class OutlineLoop {
      float[] points;
      float reveal;
      int dashCount;
      sg.HandPoseEditorRenderer.OutlineLoop normalizedLoop;
   }

   private static final class Tracker implements VertexConsumer {
      private VertexConsumer delegate;
      private float[] positions = new float[4096];
      private float[] uvs = new float[2732];
      private int positionCount;
      private boolean blockAtlas;
      private boolean glint;
      private static final int MAXIMUM_POSITION_COUNT = 60000;
      private static final int MAXIMUM_POSITION_CAPACITY = 60000;

      @Override
      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         this.delegate.setColor(red, green, blue, alpha);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         this.delegate.setUv1(u, v);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
         this.delegate.setNormal(normalX, normalY, normalZ);
         return this;
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         if (this.positionCount > 0) {
            int vertexIndex = this.positionCount / 3 - 1;
            this.uvs[vertexIndex * 2] = u;
            this.uvs[vertexIndex * 2 + 1] = v;
         }

         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         this.delegate.setUv2(u, v);
         return this;
      }

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate.addVertex(x, y, z);
         if (x < sg.HandPoseEditorRenderer.minVertexX) {
            sg.HandPoseEditorRenderer.minVertexX = x;
         }

         if (x > sg.HandPoseEditorRenderer.maxVertexX) {
            sg.HandPoseEditorRenderer.maxVertexX = x;
         }

         if (y < sg.HandPoseEditorRenderer.minVertexY) {
            sg.HandPoseEditorRenderer.minVertexY = y;
         }

         if (y > sg.HandPoseEditorRenderer.maxVertexY) {
            sg.HandPoseEditorRenderer.maxVertexY = y;
         }

         if (z < sg.HandPoseEditorRenderer.minVertexZ) {
            sg.HandPoseEditorRenderer.minVertexZ = z;
         }

         if (z > sg.HandPoseEditorRenderer.maxVertexZ) {
            sg.HandPoseEditorRenderer.maxVertexZ = z;
         }

         sg.HandPoseEditorRenderer.hasCapturedVertices = true;
         if (this.positionCount + 3 <= MAXIMUM_POSITION_COUNT) {
            if (this.positionCount + 3 > this.positions.length) {
               this.positions = Arrays.copyOf(this.positions, Math.min(MAXIMUM_POSITION_CAPACITY, this.positions.length * 2));
            }

            int vertexIndex = this.positionCount / 3;
            if ((vertexIndex + 1) * 2 > this.uvs.length) {
               this.uvs = Arrays.copyOf(this.uvs, Math.max((vertexIndex + 1) * 2, this.uvs.length * 2));
            }

            this.uvs[vertexIndex * 2] = Float.NaN;
            this.uvs[vertexIndex * 2 + 1] = Float.NaN;
            this.positions[this.positionCount] = x;
            this.positions[this.positionCount + 1] = y;
            this.positions[this.positionCount + 2] = z;
            this.positionCount += 3;
         }

         return this;
      }
   }
}

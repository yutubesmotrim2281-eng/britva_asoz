package sg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public final class WorldOverlayGeometry {
   public static final float в弟 = 0.3F;
   public static final float вт = 0.55F;
   public static final float в7 = 0.55F;
   public static final float вщ = 2.0F;
   public static final float вЖ = 3.2F;
   private static final float вЩ = 1.0F;
   private static final float вl = 0.0015F;
   private static final float[][] BOX_FACES = new float[][]{
      {0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F},
      {1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F}
   };
   private static final float[][] BOX_EDGES = new float[][]{
      {0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.Z_MAX_X_EDGE_SECOND_NORMAL_Z},
      {0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.Y_MAX_X_EDGE_FIRST_NORMAL_Y, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, sg.WorldOverlayGeometry.Y_MAX_Z_MAX_X_EDGE_FIRST_NORMAL_Y, 0.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.Y_MAX_Z_MAX_X_EDGE_SECOND_NORMAL_Z},
      {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {1.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, sg.WorldOverlayGeometry.X_MAX_Z_EDGE_FIRST_NORMAL_X, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F},
      {0.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.Y_MAX_Z_EDGE_SECOND_NORMAL_Y, 0.0F},
      {1.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, sg.WorldOverlayGeometry.X_MAX_Y_MAX_Z_EDGE_FIRST_NORMAL_X, 0.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.X_MAX_Y_MAX_Z_EDGE_SECOND_NORMAL_Y, 0.0F},
      {0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F, sg.WorldOverlayGeometry.X_MAX_Y_EDGE_FIRST_NORMAL_X, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F},
      {0.0F, 0.0F, 1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.Z_MAX_Y_EDGE_SECOND_NORMAL_Z},
      {1.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, sg.WorldOverlayGeometry.X_MAX_Z_MAX_Y_EDGE_FIRST_NORMAL_X, 0.0F, 0.0F, 0.0F, 0.0F, sg.WorldOverlayGeometry.X_MAX_Z_MAX_Y_EDGE_SECOND_NORMAL_Z}
   };
   private static final sg.WorldOverlayGeometry.Strip strip = new sg.WorldOverlayGeometry.Strip();
   private static final sg.WorldOverlayGeometry.Pen pen = new sg.WorldOverlayGeometry.Pen();
   private static final float[] normalizedBasis = new float[9];
   private static final float[] basisLengths = new float[3];
   private static final float MIN_PROJECTION_SCALE = 1.0E-4F;
   private static final float FALLBACK_WORLD_UNITS_PER_PIXEL = 0.001F;
   private static final float MIN_WORLD_STROKE_WIDTH = 1.0E-4F;
   private static final float ALPHA_CHANNEL_SCALE = 255.0F;
   private static final int RGB_MASK = 16777215;
   private static final float BOX_CENTER_X_FRACTION = 0.5F;
   private static final float BOX_CENTER_Y_FRACTION = 0.5F;
   private static final float BOX_CENTER_Z_FRACTION = 0.5F;
   private static final float MAX_SOLID_EDGE_CAP_LENGTH = 0.55F;
   private static final float SOLID_EDGE_CAP_LENGTH_FRACTION = 0.3F;
   private static final float MIN_SOLID_EDGE_CAP_LENGTH = 1.0E-4F;
   private static final float WHOLE_EDGE_GLOW_PIXELS = 3.2F;
   private static final float START_EDGE_CAP_GLOW_PIXELS = 3.2F;
   private static final float END_EDGE_CAP_GLOW_PIXELS = 3.2F;
   private static final float MIN_DASHED_EDGE_LENGTH = 1.0E-5F;
   private static final float DASH_SPACING = 0.3F;
   private static final float DASH_VISIBLE_FRACTION = 0.55F;
   private static final float GLOW_EDGE_MIDPOINT_FRACTION = 0.5F;
   private static final float GLOW_FEATHER_WIDTH_FRACTION = 0.33F;
   private static final float EDGE_FEATHER_LENGTH_FRACTION = 0.3F;
   private static final float MIN_BASIS_LENGTH = 1.0E-6F;
   private static final float Z_MAX_X_EDGE_SECOND_NORMAL_Z = -1.0F;
   private static final float Y_MAX_X_EDGE_FIRST_NORMAL_Y = -1.0F;
   private static final float Y_MAX_Z_MAX_X_EDGE_FIRST_NORMAL_Y = -1.0F;
   private static final float Y_MAX_Z_MAX_X_EDGE_SECOND_NORMAL_Z = -1.0F;
   private static final float X_MAX_Z_EDGE_FIRST_NORMAL_X = -1.0F;
   private static final float Y_MAX_Z_EDGE_SECOND_NORMAL_Y = -1.0F;
   private static final float X_MAX_Y_MAX_Z_EDGE_FIRST_NORMAL_X = -1.0F;
   private static final float X_MAX_Y_MAX_Z_EDGE_SECOND_NORMAL_Y = -1.0F;
   private static final float X_MAX_Y_EDGE_FIRST_NORMAL_X = -1.0F;
   private static final float Z_MAX_Y_EDGE_SECOND_NORMAL_Z = -1.0F;
   private static final float X_MAX_Z_MAX_Y_EDGE_FIRST_NORMAL_X = -1.0F;
   private static final float X_MAX_Z_MAX_Y_EDGE_SECOND_NORMAL_Z = -1.0F;

   public static void appendDashedEdge(
      BufferBuilder buffer,
      float start,
      float end,
      float dashPhase,
      float pixelScale,
      int color
   ) {
      float length = end - start;
      if (!(length < MIN_DASHED_EDGE_LENGTH)) {
         int segmentCount = Math.max(1, Math.round(length / DASH_SPACING));
         float phase = fractionalPart(dashPhase * segmentCount / length);

         for (int segmentIndex = -1; segmentIndex < segmentCount; segmentIndex++) {
            float segmentStart = Math.max(0.0F, (segmentIndex + phase) / segmentCount);
            float segmentEnd = Math.min(1.0F, (segmentIndex + phase + DASH_VISIBLE_FRACTION) / segmentCount);
            if (segmentEnd > segmentStart) {
               appendGlowingEdge(
                  buffer,
                  start + length * segmentStart,
                  start + length * segmentEnd,
                  2.0F,
                  pixelScale,
                  color
               );
            }
         }
      }
   }

   private static float basisProjectedLength(float[] vector, int offset) {
      return Math.abs(vector[offset]) * basisLengths[0]
         + Math.abs(vector[offset + 1]) * basisLengths[1]
         + Math.abs(vector[offset + 2]) * basisLengths[2];
   }

   public static sg.WorldOverlayGeometry.Pen pen() {
      return pen;
   }

   public static float fractionalPart(float value) {
      return value - Mth.floor(value);
   }

   private static float normalizeBasisVector(int index, float x, float y, float z) {
      float length = Mth.sqrt(
         x * x + y * y + z * z
      );
      float inverseLength = length < MIN_BASIS_LENGTH ? 0.0F : 1.0F / length;
      normalizedBasis[index * 3] = x * inverseLength;
      normalizedBasis[index * 3 + 1] = y * inverseLength;
      normalizedBasis[index * 3 + 2] = z * inverseLength;
      return length;
   }

   public static sg.WorldOverlayGeometry.Strip strip() {
      return strip;
   }

   public static void appendBoxOutline(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      float basisXX,
      float basisXY,
      float basisXZ,
      float basisYX,
      float basisYY,
      float basisYZ,
      float basisZX,
      float basisZY,
      float basisZZ,
      int edgeColor,
      int capColor,
      float dashPhase,
      float pixelScale,
      boolean dashed
   ) {
      setBasis(
         basisXX,
         basisXY,
         basisXZ,
         basisYX,
         basisYY,
         basisYZ,
         basisZX,
         basisZY,
         basisZZ
      );

      for (float[] edge : BOX_EDGES) {
         float startX = x
            + edge[0] * basisXX
            + edge[1] * basisYX
            + edge[2] * basisZX;
         float startY = y
            + edge[0] * basisXY
            + edge[1] * basisYY
            + edge[2] * basisZY;
         float startZ = z
            + edge[0] * basisXZ
            + edge[1] * basisYZ
            + edge[2] * basisZZ;
         float localAxisX = edge[3] - edge[0];
         float localAxisY = edge[4] - edge[1];
         float localAxisZ = edge[5] - edge[2];
         float length = Math.abs(localAxisX) * basisLengths[0]
            + Math.abs(localAxisY) * basisLengths[1]
            + Math.abs(localAxisZ) * basisLengths[2];
         strip.setFrame(
            startX,
            startY,
            startZ,
            transformComponent(localAxisX, localAxisY, localAxisZ, 0),
            transformComponent(localAxisX, localAxisY, localAxisZ, 1),
            transformComponent(localAxisX, localAxisY, localAxisZ, 2),
            transformX(edge, 6),
            transformY(edge, 6),
            transformZ(edge, 6),
            transformX(edge, 9),
            transformY(edge, 9),
            transformZ(edge, 9)
         );
         float capLength = Math.min(MAX_SOLID_EDGE_CAP_LENGTH, length * SOLID_EDGE_CAP_LENGTH_FRACTION);
         if (capLength <= MIN_SOLID_EDGE_CAP_LENGTH) {
            appendGlowingEdge(buffer, 0.0F, length, WHOLE_EDGE_GLOW_PIXELS, pixelScale, capColor);
         } else {
            appendGlowingEdge(buffer, 0.0F, capLength, START_EDGE_CAP_GLOW_PIXELS, pixelScale, capColor);
            appendGlowingEdge(
               buffer,
               length - capLength,
               length,
               END_EDGE_CAP_GLOW_PIXELS,
               pixelScale,
               capColor
            );
            if (dashed) {
               appendDashedEdge(
                  buffer,
                  capLength,
                  length - capLength,
                  dashPhase,
                  pixelScale,
                  edgeColor
               );
            } else {
               appendGlowingEdge(
                  buffer,
                  capLength,
                  length - capLength,
                  2.0F,
                  pixelScale,
                  edgeColor
               );
            }
         }
      }
   }

   public static void appendBoxFill(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      float basisXX,
      float basisXY,
      float basisXZ,
      float basisYX,
      float basisYY,
      float basisYZ,
      float basisZX,
      float basisZY,
      float basisZZ,
      int color,
      float pixelScale
   ) {
      setBasis(
         basisXX,
         basisXY,
         basisXZ,
         basisYX,
         basisYY,
         basisYZ,
         basisZX,
         basisZY,
         basisZZ
      );
      float centerX = x + (basisXX + basisYX + basisZX) * BOX_CENTER_X_FRACTION;
      float centerY = y + (basisXY + basisYY + basisZY) * BOX_CENTER_Y_FRACTION;
      float centerZ = z + (basisXZ + basisYZ + basisZZ) * BOX_CENTER_Z_FRACTION;
      float featherWidth = worldStrokeWidth(
         pixelScale,
         Mth.sqrt(
            centerX * centerX
               + centerY * centerY
               + centerZ * centerZ
         )
      );

      for (float[] face : BOX_FACES) {
         float originX = x
            + face[0] * basisXX
            + face[1] * basisYX
            + face[2] * basisZX;
         float originY = y
            + face[0] * basisXY
            + face[1] * basisYY
            + face[2] * basisZY;
         float originZ = z
            + face[0] * basisXZ
            + face[1] * basisYZ
            + face[2] * basisZZ;
         strip.setFrame(
            originX,
            originY,
            originZ,
            transformX(face, 3),
            transformY(face, 3),
            transformZ(face, 3),
            transformX(face, 6),
            transformY(face, 6),
            transformZ(face, 6),
            0.0F,
            0.0F,
            0.0F
         );
         strip.selectSecondNormal(false);
         pen.configure(buffer, strip, featherWidth)
            .featheredRectangle(0.0F, 0.0F, basisProjectedLength(face, 3), basisProjectedLength(face, 6), color);
      }
   }

   public static int withAlpha(int color, float alpha) {
      return Mth.clamp((int)(alpha * ALPHA_CHANNEL_SCALE), 0, 255) << 24 | color & RGB_MASK;
   }

   private static float transformComponent(float x, float y, float z, int component) {
      return x * normalizedBasis[component]
         + y * normalizedBasis[3 + component]
         + z * normalizedBasis[6 + component];
   }

   public static void appendGlowingEdge(
      BufferBuilder buffer,
      float start,
      float end,
      float glowPixels,
      float pixelScale,
      int color
   ) {
      float cameraDistance = strip.cameraDistanceAt((start + end) * GLOW_EDGE_MIDPOINT_FRACTION);
      float glowWidth = glowPixels * pixelScale * cameraDistance;
      float worldPixelWidth = worldStrokeWidth(pixelScale, cameraDistance);
      float featherWidth = Math.min(
         worldPixelWidth, Math.min(glowWidth * GLOW_FEATHER_WIDTH_FRACTION, (end - start) * EDGE_FEATHER_LENGTH_FRACTION)
      );
      strip.selectSecondNormal(false);
      pen.configure(buffer, strip, featherWidth)
         .featheredRectangle(start, -featherWidth, end, glowWidth, color);
      strip.selectSecondNormal(true);
      pen.configure(buffer, strip, featherWidth)
         .featheredRectangle(start, -featherWidth, end, glowWidth, color);
   }

   private static float transformZ(float[] vector, int offset) {
      return transformComponent(
         vector[offset],
         vector[offset + 1],
         vector[offset + 2],
         2
      );
   }

   public static float worldStrokeWidth(float pixelScale, float cameraDistance) {
      return Math.max(MIN_WORLD_STROKE_WIDTH, 1.0F * pixelScale * cameraDistance);
   }

   private static float transformX(float[] vector, int offset) {
      return transformComponent(
         vector[offset],
         vector[offset + 1],
         vector[offset + 2],
         0
      );
   }

   public static void appendDashedBoxOutline(
      BufferBuilder buffer,
      float x,
      float y,
      float z,
      float basisXX,
      float basisXY,
      float basisXZ,
      float basisYX,
      float basisYY,
      float basisYZ,
      float basisZX,
      float basisZY,
      float basisZZ,
      int edgeColor,
      int capColor,
      float dashPhase,
      float pixelScale
   ) {
      appendBoxOutline(
         buffer,
         x,
         y,
         z,
         basisXX,
         basisXY,
         basisXZ,
         basisYX,
         basisYY,
         basisYZ,
         basisZX,
         basisZY,
         basisZZ,
         edgeColor,
         capColor,
         dashPhase,
         pixelScale,
         true
      );
   }

   private static float transformY(float[] vector, int offset) {
      return transformComponent(
         vector[offset],
         vector[offset + 1],
         vector[offset + 2],
         1
      );
   }

   public static float worldUnitsPerPixel() {
      float projectionScale = RenderSystem.getProjectionMatrix().m11();
      int windowHeight = Minecraft.getInstance().getWindow().getHeight();
      return projectionScale > MIN_PROJECTION_SCALE && windowHeight > 0 ? 2.0F / (projectionScale * windowHeight) : FALLBACK_WORLD_UNITS_PER_PIXEL;
   }

   private static void setBasis(
      float basisXX,
      float basisXY,
      float basisXZ,
      float basisYX,
      float basisYY,
      float basisYZ,
      float basisZX,
      float basisZY,
      float basisZZ
   ) {
      basisLengths[0] = normalizeBasisVector(0, basisXX, basisXY, basisXZ);
      basisLengths[1] = normalizeBasisVector(1, basisYX, basisYY, basisYZ);
      basisLengths[2] = normalizeBasisVector(2, basisZX, basisZY, basisZZ);
   }

   public static final class Pen {
      private BufferBuilder bufferBuilder;
      private sg.WorldOverlayGeometry.Surface surface;
      private float featherWidth;
      private final float[] quadCorners = new float[8];
      private final float[] insetCorners = new float[8];
      private final float[] edgeNormals = new float[8];
      private static final float MIN_RECTANGLE_WIDTH = 1.0E-5F;
      private static final float MIN_RECTANGLE_HEIGHT = 1.0E-5F;
      private static final int RECTANGLE_RGB_MASK = 16777215;
      private static final float QUAD_CENTER_X_FRACTION = 0.25F;
      private static final float QUAD_CENTER_Y_FRACTION = 0.25F;
      private static final float MIN_QUAD_EDGE_LENGTH = 1.0E-5F;
      private static final float QUAD_EDGE_MIDPOINT_X_FRACTION = 0.5F;
      private static final float QUAD_EDGE_MIDPOINT_Y_FRACTION = 0.5F;
      private static final float MIN_MITER_DENOMINATOR = 0.1F;
      private static final int QUAD_RGB_MASK = 16777215;

      public sg.WorldOverlayGeometry.Pen configure(BufferBuilder buffer, sg.WorldOverlayGeometry.Surface surface, float featherWidth) {
         this.bufferBuilder = buffer;
         this.surface = surface;
         this.featherWidth = featherWidth;
         return this;
      }

      public void featheredQuad(
         float x0,
         float y0,
         float x1,
         float y1,
         float x2,
         float y2,
         float x3,
         float y3,
         int color
      ) {
         this.quadCorners[0] = x0;
         this.quadCorners[1] = y0;
         this.quadCorners[2] = x1;
         this.quadCorners[3] = y1;
         this.quadCorners[4] = x2;
         this.quadCorners[5] = y2;
         this.quadCorners[6] = x3;
         this.quadCorners[7] = y3;
         float centerX = (x0 + x1 + x2 + x3) * QUAD_CENTER_X_FRACTION;
         float centerY = (y0 + y1 + y2 + y3) * QUAD_CENTER_Y_FRACTION;

         for (int edgeIndex = 0; edgeIndex < 4; edgeIndex++) {
            int nextIndex = (edgeIndex + 1) % 4;
            float edgeX = this.quadCorners[nextIndex * 2] - this.quadCorners[edgeIndex * 2];
            float edgeY = this.quadCorners[nextIndex * 2 + 1] - this.quadCorners[edgeIndex * 2 + 1];
            float edgeLength = Mth.sqrt(
               edgeX * edgeX + edgeY * edgeY
            );
            float normalX = 0.0F;
            float normalY = 0.0F;
            if (edgeLength >= MIN_QUAD_EDGE_LENGTH) {
               normalX = -edgeY / edgeLength;
               normalY = edgeX / edgeLength;
               if (normalX
                        * (centerX - (this.quadCorners[edgeIndex * 2] + this.quadCorners[nextIndex * 2]) * QUAD_EDGE_MIDPOINT_X_FRACTION)
                     + normalY
                        * (centerY - (this.quadCorners[edgeIndex * 2 + 1] + this.quadCorners[nextIndex * 2 + 1]) * QUAD_EDGE_MIDPOINT_Y_FRACTION)
                  < 0.0F) {
                  normalX = -normalX;
                  normalY = -normalY;
               }
            }

            this.edgeNormals[edgeIndex * 2] = normalX;
            this.edgeNormals[edgeIndex * 2 + 1] = normalY;
         }

         for (int cornerIndex = 0; cornerIndex < 4; cornerIndex++) {
            int previousIndex = (cornerIndex + 3) % 4;
            float miterX = this.edgeNormals[previousIndex * 2] + this.edgeNormals[cornerIndex * 2];
            float miterY = this.edgeNormals[previousIndex * 2 + 1] + this.edgeNormals[cornerIndex * 2 + 1];
            float denominator = Math.max(
               MIN_MITER_DENOMINATOR,
               1.0F
                  + this.edgeNormals[previousIndex * 2] * this.edgeNormals[cornerIndex * 2]
                  + this.edgeNormals[previousIndex * 2 + 1] * this.edgeNormals[cornerIndex * 2 + 1]
            );
            this.insetCorners[cornerIndex * 2] = this.quadCorners[cornerIndex * 2]
               + miterX / denominator * this.featherWidth;
            this.insetCorners[cornerIndex * 2 + 1] = this.quadCorners[cornerIndex * 2 + 1]
               + miterY / denominator * this.featherWidth;
         }

         for (int insetVertexIndex = 0; insetVertexIndex < 4; insetVertexIndex++) {
            this.surface.emitVertex(this.bufferBuilder, this.insetCorners[insetVertexIndex * 2], this.insetCorners[insetVertexIndex * 2 + 1], color);
         }

         int transparentColor = color & QUAD_RGB_MASK;

         for (int borderEdgeIndex = 0; borderEdgeIndex < 4; borderEdgeIndex++) {
            int nextBorderIndex = (borderEdgeIndex + 1) % 4;
            this.surface
               .emitVertex(this.bufferBuilder, this.quadCorners[borderEdgeIndex * 2], this.quadCorners[borderEdgeIndex * 2 + 1], transparentColor);
            this.surface
               .emitVertex(this.bufferBuilder, this.quadCorners[nextBorderIndex * 2], this.quadCorners[nextBorderIndex * 2 + 1], transparentColor);
            this.surface.emitVertex(this.bufferBuilder, this.insetCorners[nextBorderIndex * 2], this.insetCorners[nextBorderIndex * 2 + 1], color);
            this.surface.emitVertex(this.bufferBuilder, this.insetCorners[borderEdgeIndex * 2], this.insetCorners[borderEdgeIndex * 2 + 1], color);
         }
      }

      public void quad(
         float x0,
         float y0,
         float x1,
         float y1,
         float x2,
         float y2,
         float x3,
         float y3,
         int color0,
         int color1,
         int color2,
         int color3
      ) {
         this.surface.emitVertex(this.bufferBuilder, x0, y0, color0);
         this.surface.emitVertex(this.bufferBuilder, x1, y1, color1);
         this.surface.emitVertex(this.bufferBuilder, x2, y2, color2);
         this.surface.emitVertex(this.bufferBuilder, x3, y3, color3);
      }

      public void featheredRectangle(
         float minX, float minY, float maxX, float maxY, int color
      ) {
         if (maxX - minX >= MIN_RECTANGLE_WIDTH && maxY - minY >= MIN_RECTANGLE_HEIGHT) {
            float featherWidth = this.featherWidth;
            float innerMinX = minX + featherWidth;
            float innerMinY = minY + featherWidth;
            float innerMaxX = maxX - featherWidth;
            float innerMaxY = maxY - featherWidth;
            sg.WorldOverlayGeometry.Surface surface = this.surface;
            BufferBuilder buffer = this.bufferBuilder;
            surface.emitVertex(buffer, innerMinX, innerMinY, color);
            surface.emitVertex(buffer, innerMaxX, innerMinY, color);
            surface.emitVertex(buffer, innerMaxX, innerMaxY, color);
            surface.emitVertex(buffer, innerMinX, innerMaxY, color);
            int transparentColor = color & RECTANGLE_RGB_MASK;
            surface.emitVertex(buffer, minX, minY, transparentColor);
            surface.emitVertex(buffer, maxX, minY, transparentColor);
            surface.emitVertex(buffer, innerMaxX, innerMinY, color);
            surface.emitVertex(buffer, innerMinX, innerMinY, color);
            surface.emitVertex(buffer, maxX, minY, transparentColor);
            surface.emitVertex(buffer, maxX, maxY, transparentColor);
            surface.emitVertex(buffer, innerMaxX, innerMaxY, color);
            surface.emitVertex(buffer, innerMaxX, innerMinY, color);
            surface.emitVertex(buffer, maxX, maxY, transparentColor);
            surface.emitVertex(buffer, minX, maxY, transparentColor);
            surface.emitVertex(buffer, innerMinX, innerMaxY, color);
            surface.emitVertex(buffer, innerMaxX, innerMaxY, color);
            surface.emitVertex(buffer, minX, maxY, transparentColor);
            surface.emitVertex(buffer, minX, minY, transparentColor);
            surface.emitVertex(buffer, innerMinX, innerMinY, color);
            surface.emitVertex(buffer, innerMinX, innerMaxY, color);
         } else {
            this.featheredQuad(
               minX,
               minY,
               maxX,
               minY,
               maxX,
               maxY,
               minX,
               maxY,
               color
            );
         }
      }
   }

   public static final class Strip implements sg.WorldOverlayGeometry.Surface {
      private float originX;
      private float originY;
      private float originZ;
      private float axisX;
      private float axisY;
      private float axisZ;
      private final float[] normals = new float[6];
      private int normalOffset;
      private static final float CAMERA_INWARD_BIAS = 0.9985F;
      private static final float MIN_CAMERA_DISTANCE = 1.0E-4F;

      @Override
      public void emitVertex(BufferBuilder buffer, float x, float y, int color) {
         buffer.addVertex(
               this.originX + this.axisX * x + this.normals[this.normalOffset] * y,
               this.originY + this.axisY * x + this.normals[this.normalOffset + 1] * y,
               this.originZ + this.axisZ * x + this.normals[this.normalOffset + 2] * y
            )
            .setColor(color);
      }

      public float cameraDistanceAt(float position) {
         float x = this.originX + this.axisX * position;
         float y = this.originY + this.axisY * position;
         float z = this.originZ + this.axisZ * position;
         return Math.max(
            MIN_CAMERA_DISTANCE,
            Mth.sqrt(
               x * x
                  + y * y
                  + z * z
            )
         );
      }

      public void setFrame(
         float originX,
         float originY,
         float originZ,
         float axisX,
         float axisY,
         float axisZ,
         float firstNormalX,
         float firstNormalY,
         float firstNormalZ,
         float secondNormalX,
         float secondNormalY,
         float secondNormalZ
      ) {
         float inwardBias = CAMERA_INWARD_BIAS;
         this.originX = originX * inwardBias;
         this.originY = originY * inwardBias;
         this.originZ = originZ * inwardBias;
         this.axisX = axisX;
         this.axisY = axisY;
         this.axisZ = axisZ;
         this.normals[0] = firstNormalX;
         this.normals[1] = firstNormalY;
         this.normals[2] = firstNormalZ;
         this.normals[3] = secondNormalX;
         this.normals[4] = secondNormalY;
         this.normals[5] = secondNormalZ;
         this.normalOffset = 0;
      }

      public void selectSecondNormal(boolean secondNormal) {
         this.normalOffset = secondNormal ? 3 : 0;
      }
   }

   @FunctionalInterface
   public interface Surface {
      void emitVertex(BufferBuilder buffer, float x, float y, int color);
   }
}

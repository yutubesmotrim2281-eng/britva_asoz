package sg;

import java.util.Arrays;

public final class UiContourGeometry {
   private static final int intValue9 = 7;
   private static final int intValue5 = 24;
   private static final int intValue4 = 8;
   private static final float цс = 0.75F;
   private static final float цу = 0.03F;
   public static final int MAX_CONTOUR_VERTICES = 90;
   private final float[] shapes = new float[168];
   private final float[] groupMergeRadii = new float[8];
   private int shapeCount;
   private int groupCount;
   private float groupUnionRadius;
   private float originX;
   private float originY;
   private float[] cachedGeometryInputs = new float[0];
   private float[] vertices = new float[256];
   private int[] contourVertexOffsets = new int[4];
   private int[] contourVertexCounts = new int[4];
   private int contourCount;
   private int geometryRevision;
   private static final long ш西 = 240L;
   private static final long шЙ = 250L;
   private static final float ц1 = 0.7F;
   private int[] segmentCountFrom = new int[4];
   private int[] segmentCountTo = new int[4];
   private long[] segmentTransitionMillis = new long[4];
   private long lastSegmentCountUpdateMillis;
   private int previousContourCount;
   private float simplificationTolerance;
   private static final long INITIAL_SEGMENT_UPDATE_MILLIS = -4611686018427387904L;
   private static final float SQUIRCLE_RADIUS_RATIO_THRESHOLD = 0.49F;
   private static final float SQUIRCLE_EXPONENT = 4.0F;
   private static final float QUANTIZE_MULTIPLIER = 1024.0F;
   private static final float QUANTIZE_DIVISOR = 1024.0F;
   private static final float SHAPE_CENTER_X_FACTOR = 0.5F;
   private static final float SHAPE_CENTER_Y_FACTOR = 0.5F;
   private static final float SHAPE_HALF_WIDTH_FACTOR = 0.5F;
   private static final float SHAPE_HALF_HEIGHT_FACTOR = 0.5F;
   private static final float MIN_CORNER_RADIUS = 0.001F;
   private static final float SQUIRCLE_EXPONENT_THRESHOLD = 3.0F;
   private static final double SQUIRCLE_X_NORMALIZATION_EPSILON = 1.0E-6;
   private static final double SQUIRCLE_Y_NORMALIZATION_EPSILON = 1.0E-6;
   private static final double CIRCLE_X_NORMALIZATION_EPSILON = 1.0E-6;
   private static final double CIRCLE_Y_NORMALIZATION_EPSILON = 1.0E-6;
   private static final double GRADIENT_LENGTH_EPSILON = 1.0E-6;
   private static final float SMOOTH_UNION_BLEND_BASE = 0.5F;
   private static final float SMOOTH_UNION_BLEND_SCALE = 0.5F;
   private static final float INITIAL_UNION_DISTANCE = Float.MAX_VALUE;
   private static final float INITIAL_GROUP_DISTANCE = Float.MAX_VALUE;
   private static final long SEGMENT_RESET_GAP_MILLIS = 250L;
   private static final float MIN_SEGMENT_LENGTH = 0.001F;
   private static final long INITIAL_SEGMENT_TRANSITION_MILLIS = -4611686018427387904L;
   private static final long SEGMENT_TRANSITION_DURATION_MILLIS = 240L;
   private static final float SEGMENT_COUNT_HYSTERESIS = 0.7F;
   private static final float SEGMENT_TRANSITION_DURATION_FLOAT = 240.0F;
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;
   private static final float MAX_INTERMEDIATE_TRANSITION_PROGRESS = 0.999F;
   private static final float INITIAL_MIN_X = Float.MAX_VALUE;
   private static final float INITIAL_MIN_Y = Float.MAX_VALUE;
   private static final float INITIAL_MAX_X = -Float.MAX_VALUE;
   private static final float INITIAL_MAX_Y = -Float.MAX_VALUE;
   private static final float GRID_EXTRA_PADDING = 2.25F;
   private static final float GRID_WIDTH_STEP = 0.75F;
   private static final float GRID_HEIGHT_STEP = 0.75F;
   private static final float GRID_SAMPLE_Y_STEP = 0.75F;
   private static final float GRID_SAMPLE_X_STEP = 0.75F;
   private static final float ZERO_DISTANCE_REPLACEMENT = 1.0E-6F;
   private static final float CELL_CENTER_AVERAGE_FACTOR = 0.25F;
   private static final float BOUNDS_CENTER_X_FACTOR = 0.5F;
   private static final float CONTOUR_GRADIENT_STEP = 0.02F;
   private static final float MIN_GRADIENT_LENGTH_SQUARED = 1.0E-8F;
   private static final float PROJECTION_DISTANCE_TOLERANCE = 1.0E-4F;
   private static final float PREFERRED_START_LOWER_Y_TOLERANCE = 0.01F;
   private static final float PREFERRED_START_UPPER_Y_TOLERANCE = 0.01F;
   private static final float INITIAL_SIMPLIFICATION_TOLERANCE = 0.03F;
   private static final float SIMPLIFICATION_TOLERANCE_GROWTH = 1.35F;
   private static final float MIN_ALIGNMENT_EDGE_WIDTH = 1.0E-4F;
   private static final float ALIGNMENT_DISTANCE_TOLERANCE = 1.0E-4F;
   private static final float ALIGNMENT_GRADIENT_STEP = 0.02F;
   private static final float MIN_ALIGNMENT_GRADIENT = 0.001F;
   private static final float MAX_ALIGNMENT_Y_SHIFT = 0.75F;
   private static final float FINAL_ALIGNMENT_DISTANCE_TOLERANCE = 0.001F;
   private static final float ALIGNMENT_LEFT_VERTEX_TOLERANCE = 0.001F;
   private static final float ALIGNMENT_RIGHT_VERTEX_TOLERANCE = 0.001F;
   private static final float HORIZONTAL_INTERSECTION_X_STEP = 0.75F;
   private static final float HORIZONTAL_INTERSECTION_Y_STEP = 0.75F;
   private static final float VERTICAL_INTERSECTION_X_STEP = 0.75F;
   private static final float VERTICAL_INTERSECTION_Y_STEP = 0.75F;
   private static final float INITIAL_MAX_DISTANCE_SQUARED = -1.0F;
   private static final float DEGENERATE_LINE_LENGTH_SQUARED = 1.0E-10F;

   public void addRoundedRectangle(
      float left, float top, float right, float bottom, float radius
   ) {
      if (this.shapeCount < 24 && !(right <= left) && !(bottom <= top)) {
         float width = right - left;
         float height = bottom - top;
         float clampedRadius = Math.max(
            0.0F, Math.min(radius, Math.min(width, height) / 2.0F)
         );
         int shapeOffset = this.shapeCount * 7;
         this.shapes[shapeOffset] = quantize(left - this.originX);
         this.shapes[shapeOffset + 1] = quantize(top - this.originY);
         this.shapes[shapeOffset + 2] = quantize(right - this.originX);
         this.shapes[shapeOffset + 3] = quantize(bottom - this.originY);
         this.shapes[shapeOffset + 4] = quantize(clampedRadius);
         this.shapes[shapeOffset + 5] = clampedRadius < Math.min(width, height) * SQUIRCLE_RADIUS_RATIO_THRESHOLD
            ? SQUIRCLE_EXPONENT
            : 2.0F;
         this.shapes[shapeOffset + 6] = this.groupCount - 1;
         this.shapeCount++;
      }
   }

   public void setGroupUnionRadius(float radius) {
      this.groupUnionRadius = Math.max(0.0F, radius);
   }

   public int vertexCount() {
      int totalVertexCount = 0;

      for (int contourIndex = 0; contourIndex < this.contourCount; contourIndex++) {
         totalVertexCount += this.contourVertexCounts[contourIndex];
      }

      return totalVertexCount;
   }

   private static float smoothUnionDistance(float firstDistance, float secondDistance, float unionRadius) {
      if (unionRadius <= 0.0F) {
         return Math.min(firstDistance, secondDistance);
      }

      float blendFactor = Math.max(0.0F, Math.min(1.0F, SMOOTH_UNION_BLEND_BASE + SMOOTH_UNION_BLEND_SCALE * (secondDistance - firstDistance) / unionRadius));
      return secondDistance
         + (firstDistance - secondDistance) * blendFactor
         - unionRadius * blendFactor * (1.0F - blendFactor);
   }

   private static void writeEdgeIntersection(
      int edgeIndex,
      int gridWidth,
      int horizontalEdgeCount,
      float gridOriginX,
      float gridOriginY,
      float[] distanceGrid,
      float[] outputVertices,
      int outputVertexIndex
   ) {
      float intersectionX;
      float intersectionY;
      if (edgeIndex < horizontalEdgeCount) {
         int row = edgeIndex / (gridWidth - 1);
         int column = edgeIndex % (gridWidth - 1);
         float leftDistance = distanceGrid[row * gridWidth + column];
         float rightDistance = distanceGrid[row * gridWidth + column + 1];
         float horizontalFraction = leftDistance / (leftDistance - rightDistance);
         intersectionX = gridOriginX + (column + horizontalFraction) * HORIZONTAL_INTERSECTION_X_STEP;
         intersectionY = gridOriginY + row * HORIZONTAL_INTERSECTION_Y_STEP;
      } else {
         int verticalEdgeIndex = edgeIndex - horizontalEdgeCount;
         int row = verticalEdgeIndex / gridWidth;
         int column = verticalEdgeIndex % gridWidth;
         float topDistance = distanceGrid[row * gridWidth + column];
         float bottomDistance = distanceGrid[(row + 1) * gridWidth + column];
         float verticalFraction = topDistance / (topDistance - bottomDistance);
         intersectionX = gridOriginX + column * VERTICAL_INTERSECTION_X_STEP;
         intersectionY = gridOriginY + (row + verticalFraction) * VERTICAL_INTERSECTION_Y_STEP;
      }

      outputVertices[outputVertexIndex * 2] = intersectionX;
      outputVertices[outputVertexIndex * 2 + 1] = intersectionY;
   }

   public UiContourGeometry() {
      this.lastSegmentCountUpdateMillis = INITIAL_SEGMENT_UPDATE_MILLIS;
      this.previousContourCount = -1;
   }

   private static void simplifyRange(
      float[] vertices, int startIndex, int endIndex, float tolerance, boolean[] keepVertices
   ) {
      if (endIndex > startIndex + 1) {
         float startX = vertices[startIndex * 2];
         float startY = vertices[startIndex * 2 + 1];
         float endX = vertices[endIndex * 2];
         float endY = vertices[endIndex * 2 + 1];
         float lineDeltaX = endX - startX;
         float lineDeltaY = endY - startY;
         float lineLengthSquared = lineDeltaX * lineDeltaX
            + lineDeltaY * lineDeltaY;
         int farthestIndex = -1;
         float maxDistance = tolerance;

         for (int vertexIndex = startIndex + 1;
            vertexIndex < endIndex;
            vertexIndex++
         ) {
            float pointDeltaX = vertices[vertexIndex * 2] - startX;
            float pointDeltaY = vertices[vertexIndex * 2 + 1] - startY;
            float distance;
            if (lineLengthSquared < DEGENERATE_LINE_LENGTH_SQUARED) {
               distance = (float)Math.sqrt(
                  pointDeltaX * pointDeltaX + pointDeltaY * pointDeltaY
               );
            } else {
               float projectionFactor = Math.max(
                  0.0F,
                  Math.min(
                     1.0F,
                     (pointDeltaX * lineDeltaX + pointDeltaY * lineDeltaY)
                        / lineLengthSquared
                  )
               );
               float perpendicularX = pointDeltaX - lineDeltaX * projectionFactor;
               float perpendicularY = pointDeltaY - lineDeltaY * projectionFactor;
               distance = (float)Math.sqrt(
                  perpendicularX * perpendicularX + perpendicularY * perpendicularY
               );
            }

            if (distance > maxDistance) {
               maxDistance = distance;
               farthestIndex = vertexIndex;
            }
         }

         if (farthestIndex >= 0) {
            keepVertices[farthestIndex] = true;
            simplifyRange(vertices, startIndex, farthestIndex, tolerance, keepVertices);
            simplifyRange(vertices, farthestIndex, endIndex, tolerance, keepVertices);
         }
      }
   }

   private static void connectEdges(int[] firstNeighbors, int[] secondNeighbors, int firstEdge, int secondEdge) {
      if (firstNeighbors[firstEdge] < 0) {
         firstNeighbors[firstEdge] = secondEdge;
      } else {
         secondNeighbors[firstEdge] = secondEdge;
      }

      if (firstNeighbors[secondEdge] < 0) {
         firstNeighbors[secondEdge] = firstEdge;
      } else {
         secondNeighbors[secondEdge] = firstEdge;
      }
   }

   public float vertexY(int contourIndex, int vertexIndex) {
      return this.vertices[(this.contourVertexOffsets[contourIndex] + vertexIndex) * 2 + 1] + this.originY;
   }

   public int contourCount() {
      return this.contourCount;
   }

   private void rebuildContours(float distanceOffset) {
      this.contourCount = 0;
      float minX = INITIAL_MIN_X;
      float minY = INITIAL_MIN_Y;
      float maxX = INITIAL_MAX_X;
      float maxY = INITIAL_MAX_Y;

      for (int shapeIndex = 0; shapeIndex < this.shapeCount; shapeIndex++) {
         int shapeOffset = shapeIndex * 7;
         minX = Math.min(minX, this.shapes[shapeOffset]);
         minY = Math.min(minY, this.shapes[shapeOffset + 1]);
         maxX = Math.max(maxX, this.shapes[shapeOffset + 2]);
         maxY = Math.max(maxY, this.shapes[shapeOffset + 3]);
      }

      float padding = distanceOffset + GRID_EXTRA_PADDING;
      float gridOriginX = minX - padding;
      float gridOriginY = minY - padding;
      int gridWidth = (int)Math.ceil((maxX - minX + padding * 2.0F) / GRID_WIDTH_STEP) + 1;
      int gridHeight = (int)Math.ceil((maxY - minY + padding * 2.0F) / GRID_HEIGHT_STEP)
         + 1;
      float[] distanceGrid = new float[gridWidth * gridHeight];

      for (int row = 0; row < gridHeight; row++) {
         float sampleY = gridOriginY + row * GRID_SAMPLE_Y_STEP;

         for (int column = 0; column < gridWidth; column++) {
            float sampleDistance = this.localSignedDistance(gridOriginX + column * GRID_SAMPLE_X_STEP, sampleY)
               - distanceOffset;
            distanceGrid[row * gridWidth + column] = sampleDistance
                  == 0.0F
               ? ZERO_DISTANCE_REPLACEMENT
               : sampleDistance;
         }
      }

      int horizontalEdgeCount = gridHeight * (gridWidth - 1);
      int totalEdgeCount = horizontalEdgeCount + (gridHeight - 1) * gridWidth;
      int[] firstNeighbors = new int[totalEdgeCount];
      int[] secondNeighbors = new int[totalEdgeCount];
      Arrays.fill(firstNeighbors, -1);
      Arrays.fill(secondNeighbors, -1);

      for (int cellRow = 0; cellRow < gridHeight - 1; cellRow++) {
         for (int cellColumn = 0; cellColumn < gridWidth - 1; cellColumn++) {
            float topLeftDistance = distanceGrid[cellRow * gridWidth
               + cellColumn];
            float topRightDistance = distanceGrid[cellRow * gridWidth
               + cellColumn
               + 1];
            float bottomRightDistance = distanceGrid[(cellRow + 1) * gridWidth
               + cellColumn
               + 1];
            float bottomLeftDistance = distanceGrid[(cellRow + 1) * gridWidth
               + cellColumn];
            int cellMask = (topLeftDistance < 0.0F ? 1 : 0)
               | (topRightDistance < 0.0F ? 2 : 0)
               | (bottomRightDistance < 0.0F ? 4 : 0)
               | (bottomLeftDistance < 0.0F ? 8 : 0);
            if (cellMask != 0 && cellMask != 15) {
               int topEdge = cellRow * (gridWidth - 1) + cellColumn;
               int bottomEdge = (cellRow + 1) * (gridWidth - 1) + cellColumn;
               int leftEdge = horizontalEdgeCount
                  + cellRow * gridWidth
                  + cellColumn;
               int rightEdge = horizontalEdgeCount
                  + cellRow * gridWidth
                  + cellColumn
                  + 1;
               switch (cellMask) {
                  case 1:
                  case 14:
                     connectEdges(firstNeighbors, secondNeighbors, leftEdge, topEdge);
                     break;
                  case 2:
                  case 13:
                     connectEdges(firstNeighbors, secondNeighbors, topEdge, rightEdge);
                     break;
                  case 3:
                  case 12:
                     connectEdges(firstNeighbors, secondNeighbors, leftEdge, rightEdge);
                     break;
                  case 4:
                  case 11:
                     connectEdges(firstNeighbors, secondNeighbors, rightEdge, bottomEdge);
                     break;
                  case 5:
                  case 10:
                     boolean centerInside = (
                              topLeftDistance + topRightDistance + bottomRightDistance + bottomLeftDistance
                           )
                           * CELL_CENTER_AVERAGE_FACTOR
                        < 0.0F;
                     boolean topLeftBottomRightInside = cellMask == 5;
                     if (topLeftBottomRightInside == centerInside) {
                        connectEdges(firstNeighbors, secondNeighbors, leftEdge, bottomEdge);
                        connectEdges(firstNeighbors, secondNeighbors, topEdge, rightEdge);
                     } else {
                        connectEdges(firstNeighbors, secondNeighbors, leftEdge, topEdge);
                        connectEdges(firstNeighbors, secondNeighbors, rightEdge, bottomEdge);
                     }
                     break;
                  case 6:
                  case 9:
                     connectEdges(firstNeighbors, secondNeighbors, topEdge, bottomEdge);
                     break;
                  case 7:
                  case 8:
                     connectEdges(firstNeighbors, secondNeighbors, leftEdge, bottomEdge);
               }
            }
         }
      }

      boolean[] visitedEdges = new boolean[totalEdgeCount];
      float[] rawVertices = new float[512];
      int rawVertexCount = 0;
      int[] rawContourOffsets = new int[8];
      int[] rawContourCounts = new int[8];
      int rawContourCount = 0;

      for (int startEdge = 0;
         startEdge < totalEdgeCount && rawContourCount < 8;
         startEdge++
      ) {
         if (!visitedEdges[startEdge] && firstNeighbors[startEdge] >= 0) {
            int contourStartOffset = rawVertexCount;
            int previousEdge = -1;
            int currentEdge = startEdge;

            while (true) {
               visitedEdges[currentEdge] = true;
               if (rawVertexCount * 2 + 2 > rawVertices.length) {
                  rawVertices = Arrays.copyOf(rawVertices, rawVertices.length * 2);
               }

               writeEdgeIntersection(
                  currentEdge,
                  gridWidth,
                  horizontalEdgeCount,
                  gridOriginX,
                  gridOriginY,
                  distanceGrid,
                  rawVertices,
                  rawVertexCount
               );
               rawVertexCount++;
               int nextEdge = firstNeighbors[currentEdge] != previousEdge
                  ? firstNeighbors[currentEdge]
                  : secondNeighbors[currentEdge];
               if (nextEdge < 0
                  || nextEdge == startEdge
                  || visitedEdges[nextEdge]) {
                  if (rawVertexCount - contourStartOffset >= 3) {
                     rawContourOffsets[rawContourCount] = contourStartOffset;
                     rawContourCounts[rawContourCount] = rawVertexCount - contourStartOffset;
                     rawContourCount++;
                  } else {
                     rawVertexCount = contourStartOffset;
                  }
                  break;
               }

               previousEdge = currentEdge;
               currentEdge = nextEdge;
            }
         }
      }

      float[][] alignedContours = new float[rawContourCount][];
      float centerX = (minX + maxX) * BOUNDS_CENTER_X_FACTOR;

      for (int contourIndex = 0; contourIndex < rawContourCount; contourIndex++) {
         int vertexCount = rawContourCounts[contourIndex];
         float[] contourVertices = new float[vertexCount * 2];

         for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
            float vertexX = rawVertices[(
                  rawContourOffsets[contourIndex] + vertexIndex
               )
               * 2];
            float vertexY = rawVertices[(
                     rawContourOffsets[contourIndex] + vertexIndex
                  )
                  * 2
               + 1];

            for (int projectionIteration = 0; projectionIteration < 4; projectionIteration++) {
               float gradientStep = CONTOUR_GRADIENT_STEP;
               float distanceError = this.localSignedDistance(vertexX, vertexY) - distanceOffset;
               float gradientX = (
                     this.localSignedDistance(vertexX + gradientStep, vertexY)
                        - this.localSignedDistance(vertexX - gradientStep, vertexY)
                  )
                  / (2.0F * gradientStep);
               float gradientY = (
                     this.localSignedDistance(vertexX, vertexY + gradientStep)
                        - this.localSignedDistance(vertexX, vertexY - gradientStep)
                  )
                  / (2.0F * gradientStep);
               float gradientLengthSquared = gradientX * gradientX
                  + gradientY * gradientY;
               if (gradientLengthSquared < MIN_GRADIENT_LENGTH_SQUARED) {
                  break;
               }

               vertexX -= distanceError * gradientX / gradientLengthSquared;
               vertexY -= distanceError * gradientY / gradientLengthSquared;
               if (Math.abs(distanceError) < PROJECTION_DISTANCE_TOLERANCE) {
                  break;
               }
            }

            contourVertices[vertexIndex * 2] = vertexX;
            contourVertices[vertexIndex * 2 + 1] = vertexY;
         }

         double signedDoubleArea = 0.0;

         for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
            int vertexOffset = vertexIndex * 2;
            int nextVertexOffset = (vertexIndex + 1) % vertexCount * 2;
            signedDoubleArea += (double)contourVertices[vertexOffset]
                  * contourVertices[nextVertexOffset + 1]
               - (double)contourVertices[nextVertexOffset] * contourVertices[vertexOffset + 1];
         }

         if (signedDoubleArea < 0.0) {
            reverseVertices(contourVertices, vertexCount);
         }

         int preferredStartIndex = 0;

         for (int candidateIndex = 1; candidateIndex < vertexCount; candidateIndex++) {
            float candidateY = contourVertices[candidateIndex * 2 + 1];
            float currentStartY = contourVertices[preferredStartIndex * 2 + 1];
            if (candidateY < currentStartY - PREFERRED_START_LOWER_Y_TOLERANCE
               || candidateY < currentStartY + PREFERRED_START_UPPER_Y_TOLERANCE
                  && Math.abs(contourVertices[candidateIndex * 2] - centerX)
                     < Math.abs(contourVertices[preferredStartIndex * 2] - centerX)) {
               preferredStartIndex = candidateIndex;
            }
         }

         alignedContours[contourIndex] = this.alignContourStart(
            contourVertices, vertexCount, preferredStartIndex, centerX, distanceOffset
         );
      }

      float tolerance = INITIAL_SIMPLIFICATION_TOLERANCE;
      float[][] simplifiedContours = new float[rawContourCount][];

      while (true) {
         int totalCount = 0;

         for (int contourIndex = 0; contourIndex < rawContourCount; contourIndex++) {
            simplifiedContours[contourIndex] = simplifyContour(
               alignedContours[contourIndex],
               alignedContours[contourIndex].length / 2,
               tolerance
            );
            totalCount += simplifiedContours[contourIndex].length / 2;
         }

         if (totalCount <= 90 || tolerance > 1.0F) {
            totalCount = 0;
            float[] packedVertices = new float[256];

            for (int contourIndex = 0; contourIndex < rawContourCount; contourIndex++) {
               int vertexCount = simplifiedContours[contourIndex].length / 2;
               if (totalCount + vertexCount * 2 > packedVertices.length) {
                  packedVertices = Arrays.copyOf(
                     packedVertices,
                     Math.max(packedVertices.length * 2, totalCount + vertexCount * 2)
                  );
               }

               System.arraycopy(
                  simplifiedContours[contourIndex],
                  0,
                  packedVertices,
                  totalCount,
                  vertexCount * 2
               );
               if (this.contourCount == this.contourVertexOffsets.length) {
                  this.contourVertexOffsets = Arrays.copyOf(this.contourVertexOffsets, this.contourCount * 2);
                  this.contourVertexCounts = Arrays.copyOf(this.contourVertexCounts, this.contourCount * 2);
               }

               this.contourVertexOffsets[this.contourCount] = totalCount / 2;
               this.contourVertexCounts[this.contourCount] = vertexCount;
               this.contourCount++;
               totalCount += vertexCount * 2;
            }

            this.vertices = packedVertices;
            this.simplificationTolerance = tolerance;
            return;
         }

         tolerance *= SIMPLIFICATION_TOLERANCE_GROWTH;
      }
   }

   public int contourVertexCount(int contourIndex) {
      return this.contourVertexCounts[contourIndex];
   }

   private static float quantize(float value) {
      return Math.round(value * QUANTIZE_MULTIPLIER) / QUANTIZE_DIVISOR;
   }

   public float vertexX(int contourIndex, int vertexIndex) {
      return this.vertices[(this.contourVertexOffsets[contourIndex] + vertexIndex) * 2] + this.originX;
   }

   public boolean updateContours(float distanceOffset) {
      if (this.shapeCount == 0) {
         this.contourCount = 0;
         return false;
      }

      float[] geometryInputs = new float[this.shapeCount * 7 + this.groupCount + 2];
      System.arraycopy(this.shapes, 0, geometryInputs, 0, this.shapeCount * 7);
      System.arraycopy(this.groupMergeRadii, 0, geometryInputs, this.shapeCount * 7, this.groupCount);
      geometryInputs[geometryInputs.length - 2] = this.groupUnionRadius;
      geometryInputs[geometryInputs.length - 1] = distanceOffset;
      if (Arrays.equals(geometryInputs, this.cachedGeometryInputs)) {
         return this.contourCount > 0;
      }

      this.cachedGeometryInputs = geometryInputs;
      this.rebuildContours(distanceOffset);
      this.geometryRevision++;
      return this.contourCount > 0;
   }

   public float signedDistance(float x, float y) {
      return this.localSignedDistance(x - this.originX, y - this.originY);
   }

   private static void reverseVertices(float[] vertices, int vertexCount) {
      int leftIndex = 0;

      for (int rightIndex = vertexCount - 1; leftIndex < rightIndex; rightIndex--) {
         float savedX = vertices[leftIndex * 2];
         float savedY = vertices[leftIndex * 2 + 1];
         vertices[leftIndex * 2] = vertices[rightIndex * 2];
         vertices[leftIndex * 2 + 1] = vertices[rightIndex * 2 + 1];
         vertices[rightIndex * 2] = savedX;
         vertices[rightIndex * 2 + 1] = savedY;
         leftIndex++;
      }
   }

   public float contourLength(int contourIndex) {
      float length = 0.0F;
      int vertexCount = this.contourVertexCounts[contourIndex];
      int contourOffset = this.contourVertexOffsets[contourIndex];

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         int vertexOffset = (contourOffset + vertexIndex) * 2;
         int nextVertexOffset = (contourOffset + (vertexIndex + 1) % vertexCount) * 2;
         length += (float)Math.hypot(
            this.vertices[nextVertexOffset] - this.vertices[vertexOffset],
            this.vertices[nextVertexOffset + 1] - this.vertices[vertexOffset + 1]
         );
      }

      return length;
   }

   public void beginGroup(float mergeRadius) {
      if (this.groupCount > 0 && this.firstShapeInGroup(this.groupCount - 1) == this.shapeCount) {
         this.groupMergeRadii[this.groupCount - 1] = Math.max(0.0F, mergeRadius);
      } else if (this.groupCount < 8) {
         this.groupMergeRadii[this.groupCount++] = Math.max(0.0F, mergeRadius);
      }
   }

   private float[] alignContourStart(
      float[] vertices, int vertexCount, int preferredStartIndex, float centerX, float distanceOffset
   ) {
      int leftVertexIndex = vertices[preferredStartIndex * 2] <= centerX
         ? preferredStartIndex
         : (preferredStartIndex - 1 + vertexCount) % vertexCount;
      int rightVertexIndex = (leftVertexIndex + 1) % vertexCount;
      float leftX = vertices[leftVertexIndex * 2];
      float leftY = vertices[leftVertexIndex * 2 + 1];
      float rightX = vertices[rightVertexIndex * 2];
      float rightY = vertices[rightVertexIndex * 2 + 1];
      int startIndex = preferredStartIndex;
      float[] insertedVertex = null;
      if ((leftX - centerX) * (rightX - centerX) <= 0.0F
         && Math.abs(rightX - leftX) > MIN_ALIGNMENT_EDGE_WIDTH) {
         float interpolatedY = leftY
            + (rightY - leftY)
               * (centerX - leftX)
               / (rightX - leftX);
         float projectedY = interpolatedY;

         for (int projectionIteration = 0; projectionIteration < 6; projectionIteration++) {
            float distanceError = this.localSignedDistance(centerX, projectedY) - distanceOffset;
            if (Math.abs(distanceError) < ALIGNMENT_DISTANCE_TOLERANCE) {
               break;
            }

            float gradientStep = ALIGNMENT_GRADIENT_STEP;
            float gradientY = (
                  this.localSignedDistance(centerX, projectedY + gradientStep)
                     - this.localSignedDistance(centerX, projectedY - gradientStep)
               )
               / (2.0F * gradientStep);
            if (Math.abs(gradientY) < MIN_ALIGNMENT_GRADIENT) {
               break;
            }

            projectedY -= distanceError / gradientY;
         }

         if (Math.abs(projectedY - interpolatedY) < MAX_ALIGNMENT_Y_SHIFT
            && Math.abs(this.localSignedDistance(centerX, projectedY) - distanceOffset) < FINAL_ALIGNMENT_DISTANCE_TOLERANCE) {
            float leftDistanceX = Math.abs(centerX - leftX);
            float rightDistanceX = Math.abs(rightX - centerX);
            if (leftDistanceX < ALIGNMENT_LEFT_VERTEX_TOLERANCE) {
               startIndex = leftVertexIndex;
               vertices[leftVertexIndex * 2 + 1] = projectedY;
            } else if (rightDistanceX < ALIGNMENT_RIGHT_VERTEX_TOLERANCE) {
               startIndex = rightVertexIndex;
               vertices[rightVertexIndex * 2 + 1] = projectedY;
            } else {
               insertedVertex = new float[]{centerX, projectedY};
               startIndex = rightVertexIndex;
            }
         }
      }

      int alignedVertexCount = vertexCount + (insertedVertex == null ? 0 : 1);
      float[] alignedVertices = new float[alignedVertexCount * 2];
      int outputVertexIndex = 0;
      if (insertedVertex != null) {
         alignedVertices[0] = insertedVertex[0];
         alignedVertices[1] = insertedVertex[1];
         outputVertexIndex = 1;
      }

      for (int sourceVertexIndex = 0; sourceVertexIndex < vertexCount; outputVertexIndex++) {
         alignedVertices[outputVertexIndex * 2] = vertices[(startIndex + sourceVertexIndex)
            % vertexCount
            * 2];
         alignedVertices[outputVertexIndex * 2 + 1] = vertices[(
                  startIndex + sourceVertexIndex
               )
               % vertexCount
               * 2
            + 1];
         sourceVertexIndex++;
      }

      return alignedVertices;
   }

   private int firstShapeInGroup(int groupIndex) {
      for (int shapeIndex = 0; shapeIndex < this.shapeCount; shapeIndex++) {
         if ((int)this.shapes[shapeIndex * 7 + 6] == groupIndex) {
            return shapeIndex;
         }
      }

      return this.shapeCount;
   }

   public int shapeCount() {
      return this.shapeCount;
   }

   public void writeAnimatedSegmentCounts(float segmentLength, float[] outputCounts) {
      long nowMillis = sg.UiAnimationClock.millis();
      boolean resetTransitions = nowMillis - this.lastSegmentCountUpdateMillis > SEGMENT_RESET_GAP_MILLIS || this.previousContourCount != this.contourCount;
      this.lastSegmentCountUpdateMillis = nowMillis;
      this.previousContourCount = this.contourCount;
      if (this.segmentCountFrom.length < this.contourCount) {
         this.segmentCountFrom = Arrays.copyOf(this.segmentCountFrom, this.contourCount);
         this.segmentCountTo = Arrays.copyOf(this.segmentCountTo, this.contourCount);
         this.segmentTransitionMillis = Arrays.copyOf(this.segmentTransitionMillis, this.contourCount);
      }

      for (int contourIndex = 0; contourIndex < this.contourCount; contourIndex++) {
         float desiredSegmentCount = this.contourLength(contourIndex) / Math.max(MIN_SEGMENT_LENGTH, segmentLength);
         int roundedSegmentCount = Math.max(3, Math.round(desiredSegmentCount));
         if (resetTransitions) {
            this.segmentCountFrom[contourIndex] = roundedSegmentCount;
            this.segmentCountTo[contourIndex] = roundedSegmentCount;
            this.segmentTransitionMillis[contourIndex] = INITIAL_SEGMENT_TRANSITION_MILLIS;
         } else {
            if (nowMillis - this.segmentTransitionMillis[contourIndex] >= SEGMENT_TRANSITION_DURATION_MILLIS) {
               this.segmentCountFrom[contourIndex] = this.segmentCountTo[contourIndex];
            }

            if (this.segmentCountFrom[contourIndex] == this.segmentCountTo[contourIndex]
               && Math.abs(desiredSegmentCount - this.segmentCountTo[contourIndex]) > SEGMENT_COUNT_HYSTERESIS
               && roundedSegmentCount != this.segmentCountTo[contourIndex]) {
               this.segmentCountTo[contourIndex] = roundedSegmentCount;
               this.segmentTransitionMillis[contourIndex] = nowMillis;
            }
         }

         float transitionProgress = Math.max(0.0F, Math.min(1.0F, (float)(nowMillis - this.segmentTransitionMillis[contourIndex]) / SEGMENT_TRANSITION_DURATION_FLOAT));
         if (transitionProgress >= 1.0F) {
            this.segmentCountFrom[contourIndex] = this.segmentCountTo[contourIndex];
         }

         float easedProgress = transitionProgress * transitionProgress * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * transitionProgress);
         outputCounts[contourIndex * 2] = this.segmentCountFrom[contourIndex];
         outputCounts[contourIndex * 2 + 1] = this.segmentCountTo[contourIndex]
            + (this.segmentCountFrom[contourIndex] == this.segmentCountTo[contourIndex] ? 0.0F : Math.min(MAX_INTERMEDIATE_TRANSITION_PROGRESS, easedProgress));
      }
   }

   public void resetShapes(float originX, float originY) {
      this.shapeCount = 0;
      this.groupCount = 0;
      this.groupUnionRadius = 0.0F;
      this.originX = originX;
      this.originY = originY;
      this.beginGroup(0.0F);
   }

   public int geometryRevision() {
      return this.geometryRevision;
   }

   private static float[] simplifyContour(float[] vertices, int vertexCount, float tolerance) {
      if (vertexCount <= 8) {
         return Arrays.copyOf(vertices, vertexCount * 2);
      }

      boolean[] keepVertices = new boolean[vertexCount + 1];
      float[] closedVertices = Arrays.copyOf(vertices, (vertexCount + 1) * 2);
      closedVertices[vertexCount * 2] = vertices[0];
      closedVertices[vertexCount * 2 + 1] = vertices[1];
      int farthestIndex = 0;
      float maxDistanceSquared = INITIAL_MAX_DISTANCE_SQUARED;

      for (int vertexIndex = 1; vertexIndex < vertexCount; vertexIndex++) {
         float deltaX = closedVertices[vertexIndex * 2] - closedVertices[0];
         float deltaY = closedVertices[vertexIndex * 2 + 1] - closedVertices[1];
         float distanceSquared = deltaX * deltaX + deltaY * deltaY;
         if (distanceSquared > maxDistanceSquared) {
            maxDistanceSquared = distanceSquared;
            farthestIndex = vertexIndex;
         }
      }

      keepVertices[0] = true;
      keepVertices[farthestIndex] = true;
      keepVertices[vertexCount] = true;
      simplifyRange(closedVertices, 0, farthestIndex, tolerance, keepVertices);
      simplifyRange(closedVertices, farthestIndex, vertexCount, tolerance, keepVertices);
      int keptVertexCount = 0;

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         if (keepVertices[vertexIndex]) {
            keptVertexCount++;
         }
      }

      float[] simplifiedVertices = new float[keptVertexCount * 2];
      int outputVertexIndex = 0;

      for (int vertexIndex = 0; vertexIndex < vertexCount; vertexIndex++) {
         if (keepVertices[vertexIndex]) {
            simplifiedVertices[outputVertexIndex * 2] = closedVertices[vertexIndex * 2];
            simplifiedVertices[outputVertexIndex * 2 + 1] = closedVertices[vertexIndex * 2 + 1];
            outputVertexIndex++;
         }
      }

      return simplifiedVertices;
   }

   private static float shapeSignedDistance(float x, float y, float[] shapes, int shapeOffset) {
      float centerX = (shapes[shapeOffset] + shapes[shapeOffset + 2]) * SHAPE_CENTER_X_FACTOR;
      float centerY = (shapes[shapeOffset + 1] + shapes[shapeOffset + 3]) * SHAPE_CENTER_Y_FACTOR;
      float halfWidth = (shapes[shapeOffset + 2] - shapes[shapeOffset]) * SHAPE_HALF_WIDTH_FACTOR;
      float halfHeight = (shapes[shapeOffset + 3] - shapes[shapeOffset + 1]) * SHAPE_HALF_HEIGHT_FACTOR;
      float radius = shapes[shapeOffset + 4];
      float cornerDeltaX = Math.abs(x - centerX)
         - (halfWidth - radius);
      float cornerDeltaY = Math.abs(y - centerY)
         - (halfHeight - radius);
      if (cornerDeltaX > 0.0F && cornerDeltaY > 0.0F) {
         if (radius < MIN_CORNER_RADIUS) {
            return (float)Math.sqrt(cornerDeltaX * cornerDeltaX + cornerDeltaY * cornerDeltaY);
         }

         double normalizedX = cornerDeltaX / radius;
         double normalizedY = cornerDeltaY / radius;
         double normalizedDistance;
         double gradientX;
         double gradientY;
         if (shapes[shapeOffset + 5] > SQUIRCLE_EXPONENT_THRESHOLD) {
            double normalizedXSquared = normalizedX * normalizedX;
            double normalizedYSquared = normalizedY * normalizedY;
            normalizedDistance = Math.sqrt(
               Math.sqrt(normalizedXSquared * normalizedXSquared + normalizedYSquared * normalizedYSquared)
            );
            double normalizedGradientX = normalizedX / Math.max(normalizedDistance, SQUIRCLE_X_NORMALIZATION_EPSILON);
            double normalizedGradientY = normalizedY / Math.max(normalizedDistance, SQUIRCLE_Y_NORMALIZATION_EPSILON);
            gradientX = normalizedGradientX * normalizedGradientX * normalizedGradientX;
            gradientY = normalizedGradientY * normalizedGradientY * normalizedGradientY;
         } else {
            normalizedDistance = Math.sqrt(
               normalizedX * normalizedX + normalizedY * normalizedY
            );
            gradientX = normalizedX / Math.max(normalizedDistance, CIRCLE_X_NORMALIZATION_EPSILON);
            gradientY = normalizedY / Math.max(normalizedDistance, CIRCLE_Y_NORMALIZATION_EPSILON);
         }

         double gradientLength = Math.max(
            Math.sqrt(gradientX * gradientX + gradientY * gradientY), GRADIENT_LENGTH_EPSILON
         );
         double distanceBlend = Math.min(Math.max(normalizedDistance, 0.0), 1.0);
         return (float)(
            (normalizedDistance - 1.0) * radius / (1.0 + (gradientLength - 1.0) * distanceBlend)
         );
      } else {
         return cornerDeltaX > cornerDeltaY
            ? cornerDeltaX - radius
            : cornerDeltaY - radius;
      }
   }

   public float simplificationTolerance() {
      return this.simplificationTolerance;
   }

   float localSignedDistance(float x, float y) {
      float unionDistance = INITIAL_UNION_DISTANCE;
      boolean hasGroupDistance = false;

      for (int groupIndex = 0; groupIndex < this.groupCount; groupIndex++) {
         float groupDistance = INITIAL_GROUP_DISTANCE;
         boolean hasShapeDistance = false;
         float mergeRadius = this.groupMergeRadii[groupIndex];

         for (int shapeIndex = 0; shapeIndex < this.shapeCount; shapeIndex++) {
            int shapeOffset = shapeIndex * 7;
            if ((int)this.shapes[shapeOffset + 6] == groupIndex) {
               float shapeDistance = shapeSignedDistance(x, y, this.shapes, shapeOffset);
               groupDistance = hasShapeDistance
                  ? smoothUnionDistance(groupDistance, shapeDistance, mergeRadius)
                  : shapeDistance;
               hasShapeDistance = true;
            }
         }

         if (hasShapeDistance) {
            unionDistance = hasGroupDistance
               ? smoothUnionDistance(unionDistance, groupDistance, this.groupUnionRadius)
               : groupDistance;
            hasGroupDistance = true;
         }
      }

      return unionDistance;
   }
}

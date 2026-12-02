package sg;

public final class UiStrokePath {
   public static final int LINE_SEGMENT = 0;
   public static final int ARC_SEGMENT = 1;
   public static final int SEGMENT_STRIDE = 6;
   public static final int MAX_SEGMENTS = 32;
   private final float[] segments = new float[192];
   private int segmentCount;
   private static final float 西Ф = (float) (Math.PI / 2);
   private static final float 西ш = (float) Math.PI;
   public static final int RECTANGLE_STRIDE = 5;
   private static final float MIN_LINE_X_DISTANCE = 1.0E-4F;
   private static final float MIN_LINE_Y_DISTANCE = 1.0E-4F;
   private static final float MIN_ARC_RADIUS = 1.0E-4F;
   private static final float MIN_ARC_SWEEP_ANGLE = 1.0E-5F;
   private static final float RECT_TOP_RIGHT_START_ANGLE = (float) (-Math.PI / 2);
   private static final float RECT_TOP_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float RECT_BOTTOM_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float RECT_BOTTOM_LEFT_START_ANGLE = (float) (Math.PI / 2);
   private static final float RECT_BOTTOM_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float RECT_TOP_LEFT_START_ANGLE = (float) Math.PI;
   private static final float RECT_TOP_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STACK_TOP_RIGHT_START_ANGLE = (float) (-Math.PI / 2);
   private static final float STACK_TOP_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STACK_BOTTOM_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float MIN_RIGHT_EDGE_STEP = 0.05F;
   private static final float MIN_OUTWARD_RIGHT_INNER_RADIUS = 0.05F;
   private static final float OUTWARD_RIGHT_INNER_START_ANGLE = (float) Math.PI;
   private static final float OUTWARD_RIGHT_INNER_SWEEP_ANGLE = (float) (-Math.PI / 2);
   private static final float OUTWARD_RIGHT_OUTER_START_ANGLE = (float) (-Math.PI / 2);
   private static final float OUTWARD_RIGHT_OUTER_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float INWARD_RIGHT_OUTER_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float MIN_INWARD_RIGHT_INNER_RADIUS = 0.05F;
   private static final float INWARD_RIGHT_INNER_START_ANGLE = (float) (-Math.PI / 2);
   private static final float INWARD_RIGHT_INNER_SWEEP_ANGLE = (float) (-Math.PI / 2);
   private static final float STACK_BOTTOM_LEFT_START_ANGLE = (float) (Math.PI / 2);
   private static final float STACK_BOTTOM_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STACK_TOP_LEFT_START_ANGLE = (float) Math.PI;
   private static final float STACK_TOP_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float MIN_LEFT_EDGE_STEP = 0.05F;
   private static final float MIN_OUTWARD_LEFT_INNER_RADIUS = 0.05F;
   private static final float OUTWARD_LEFT_INNER_SWEEP_ANGLE = (float) (-Math.PI / 2);
   private static final float OUTWARD_LEFT_OUTER_START_ANGLE = (float) (Math.PI / 2);
   private static final float OUTWARD_LEFT_OUTER_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float INWARD_LEFT_OUTER_START_ANGLE = (float) Math.PI;
   private static final float INWARD_LEFT_OUTER_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float MIN_INWARD_LEFT_INNER_RADIUS = 0.05F;
   private static final float INWARD_LEFT_INNER_START_ANGLE = (float) (Math.PI / 2);
   private static final float INWARD_LEFT_INNER_SWEEP_ANGLE = (float) (-Math.PI / 2);
   private static final float MIN_CORNER_RADIUS_SUM = 1.0E-4F;
   private static final float MIN_STEPPED_INNER_RADIUS = 0.5F;
   private static final float STEPPED_TOP_RIGHT_START_ANGLE = (float) (-Math.PI / 2);
   private static final float STEPPED_TOP_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_RIGHT_INNER_START_ANGLE = (float) Math.PI;
   private static final float STEPPED_RIGHT_INNER_SWEEP_ANGLE = (float) (-Math.PI / 2);
   private static final float STEPPED_BOTTOM_TOP_RIGHT_START_ANGLE = (float) (-Math.PI / 2);
   private static final float STEPPED_BOTTOM_TOP_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_BOTTOM_BOTTOM_RIGHT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_BOTTOM_BOTTOM_LEFT_START_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_BOTTOM_BOTTOM_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_BOTTOM_TOP_LEFT_START_ANGLE = (float) Math.PI;
   private static final float STEPPED_BOTTOM_TOP_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_LEFT_INNER_START_ANGLE = (float) (Math.PI / 2);
   private static final float STEPPED_LEFT_INNER_SWEEP_ANGLE = (float) (-Math.PI / 2);
   private static final float STEPPED_TOP_LEFT_START_ANGLE = (float) Math.PI;
   private static final float STEPPED_TOP_LEFT_SWEEP_ANGLE = (float) (Math.PI / 2);

   public int segmentCount() {
      return this.segmentCount;
   }

   private void appendSegment(
      float segmentType,
      float originX,
      float originY,
      float endXOrRadius,
      float endYOrStartAngle,
      float sweepAngle
   ) {
      int segmentOffset = this.segmentCount * 6;
      this.segments[segmentOffset] = segmentType;
      this.segments[segmentOffset + 1] = originX;
      this.segments[segmentOffset + 2] = originY;
      this.segments[segmentOffset + 3] = endXOrRadius;
      this.segments[segmentOffset + 4] = endYOrStartAngle;
      this.segments[segmentOffset + 5] = sweepAngle;
      this.segmentCount++;
   }

   public void addLine(float startX, float startY, float endX, float endY) {
      if (this.segmentCount < 32
         && (
            !(Math.abs(endX - startX) < MIN_LINE_X_DISTANCE)
               || !(Math.abs(endY - startY) < MIN_LINE_Y_DISTANCE)
         )) {
         this.appendSegment(0.0F, startX, startY, endX, endY, 0.0F);
      }
   }

   public void addStackedRectanglesOutline(float[] rectangles, int rectangleCount, float innerCornerRadius, float outset) {
      if (rectangleCount > 0) {
         float offset = outset;
         float firstRadius = rectangleCornerRadius(rectangles, 0);
         float firstLeft = rectangles[0];
         float firstTop = rectangles[1];
         float firstRight = rectangles[2];
         this.addLine(
            firstLeft + firstRadius,
            firstTop - offset,
            firstRight - firstRadius,
            firstTop - offset
         );
         this.addArc(
            firstRight - firstRadius,
            firstTop + firstRadius,
            firstRadius + offset,
            STACK_TOP_RIGHT_START_ANGLE,
            STACK_TOP_RIGHT_SWEEP_ANGLE
         );
         float edgeCursorY = firstTop + firstRadius;

         for (int rightRectIndex = 0; rightRectIndex < rectangleCount; rightRectIndex++) {
            int rightRectOffset = rightRectIndex * 5;
            float currentRight = rectangles[rightRectOffset + 2];
            float currentBottom = rectangles[rightRectOffset + 3];
            float currentRadius = rectangleCornerRadius(rectangles, rightRectIndex);
            if (rightRectIndex == rectangleCount - 1) {
               this.addLine(
                  currentRight + offset,
                  edgeCursorY,
                  currentRight + offset,
                  currentBottom - currentRadius
               );
               this.addArc(
                  currentRight - currentRadius,
                  currentBottom - currentRadius,
                  currentRadius + offset,
                  0.0F,
                  STACK_BOTTOM_RIGHT_SWEEP_ANGLE
               );
               break;
            }

            float nextRight = rectangles[rightRectOffset + 5 + 2];
            float nextRadius = rectangleCornerRadius(rectangles, rightRectIndex + 1);
            if (!(Math.abs(nextRight - currentRight) < MIN_RIGHT_EDGE_STEP)) {
               if (nextRight > currentRight) {
                  float[] outwardRightRadii = fitCornerRadii(
                     nextRight - currentRight, innerCornerRadius, nextRadius
                  );
                  float innerRightRadius = outwardRightRadii[0];
                  float nextOuterRightRadius = outwardRightRadii[1];
                  this.addLine(
                     currentRight + offset,
                     edgeCursorY,
                     currentRight + offset,
                     currentBottom - Math.max(innerRightRadius, offset)
                  );
                  if (innerRightRadius - offset > MIN_OUTWARD_RIGHT_INNER_RADIUS) {
                     this.addArc(
                        currentRight + innerRightRadius,
                        currentBottom - innerRightRadius,
                        innerRightRadius - offset,
                        OUTWARD_RIGHT_INNER_START_ANGLE,
                        OUTWARD_RIGHT_INNER_SWEEP_ANGLE
                     );
                  }

                  this.addLine(
                     currentRight + Math.max(innerRightRadius, offset),
                     currentBottom - offset,
                     nextRight - nextOuterRightRadius,
                     currentBottom - offset
                  );
                  this.addArc(
                     nextRight - nextOuterRightRadius,
                     currentBottom + nextOuterRightRadius,
                     nextOuterRightRadius + offset,
                     OUTWARD_RIGHT_OUTER_START_ANGLE,
                     OUTWARD_RIGHT_OUTER_SWEEP_ANGLE
                  );
                  edgeCursorY = currentBottom + nextOuterRightRadius;
               } else {
                  float[] inwardRightRadii = fitCornerRadii(
                     currentRight - nextRight, innerCornerRadius, currentRadius
                  );
                  float nextInnerRightRadius = inwardRightRadii[0];
                  float currentOuterRightRadius = inwardRightRadii[1];
                  this.addLine(
                     currentRight + offset,
                     edgeCursorY,
                     currentRight + offset,
                     currentBottom - currentOuterRightRadius
                  );
                  this.addArc(
                     currentRight - currentOuterRightRadius,
                     currentBottom - currentOuterRightRadius,
                     currentOuterRightRadius + offset,
                     0.0F,
                     INWARD_RIGHT_OUTER_SWEEP_ANGLE
                  );
                  this.addLine(
                     currentRight - currentOuterRightRadius,
                     currentBottom + offset,
                     nextRight + Math.max(nextInnerRightRadius, offset),
                     currentBottom + offset
                  );
                  if (nextInnerRightRadius - offset > MIN_INWARD_RIGHT_INNER_RADIUS) {
                     this.addArc(
                        nextRight + nextInnerRightRadius,
                        currentBottom + nextInnerRightRadius,
                        nextInnerRightRadius - offset,
                        INWARD_RIGHT_INNER_START_ANGLE,
                        INWARD_RIGHT_INNER_SWEEP_ANGLE
                     );
                  }

                  edgeCursorY = currentBottom + Math.max(nextInnerRightRadius, offset);
               }
            }
         }

         int lastRectOffset = (rectangleCount - 1) * 5;
         float lastRadius = rectangleCornerRadius(rectangles, rectangleCount - 1);
         float lastLeft = rectangles[lastRectOffset];
         float lastRight = rectangles[lastRectOffset + 2];
         float lastBottom = rectangles[lastRectOffset + 3];
         this.addLine(
            lastRight - lastRadius,
            lastBottom + offset,
            lastLeft + lastRadius,
            lastBottom + offset
         );
         this.addArc(
            lastLeft + lastRadius,
            lastBottom - lastRadius,
            lastRadius + offset,
            STACK_BOTTOM_LEFT_START_ANGLE,
            STACK_BOTTOM_LEFT_SWEEP_ANGLE
         );
         edgeCursorY = lastBottom - lastRadius;

         for (int leftRectIndex = rectangleCount - 1; leftRectIndex >= 0; leftRectIndex--) {
            int leftRectOffset = leftRectIndex * 5;
            float currentLeft = rectangles[leftRectOffset];
            float currentTop = rectangles[leftRectOffset + 1];
            float leftRadius = rectangleCornerRadius(rectangles, leftRectIndex);
            if (leftRectIndex == 0) {
               this.addLine(
                  currentLeft - offset,
                  edgeCursorY,
                  currentLeft - offset,
                  currentTop + leftRadius
               );
               this.addArc(
                  currentLeft + leftRadius,
                  currentTop + leftRadius,
                  leftRadius + offset,
                  STACK_TOP_LEFT_START_ANGLE,
                  STACK_TOP_LEFT_SWEEP_ANGLE
               );
               break;
            }

            float previousLeft = rectangles[leftRectOffset - 5];
            float previousRadius = rectangleCornerRadius(rectangles, leftRectIndex - 1);
            if (!(Math.abs(previousLeft - currentLeft) < MIN_LEFT_EDGE_STEP)) {
               if (previousLeft < currentLeft) {
                  float[] outwardLeftRadii = fitCornerRadii(
                     currentLeft - previousLeft, innerCornerRadius, previousRadius
                  );
                  float innerLeftRadius = outwardLeftRadii[0];
                  float previousOuterLeftRadius = outwardLeftRadii[1];
                  this.addLine(
                     currentLeft - offset,
                     edgeCursorY,
                     currentLeft - offset,
                     currentTop + Math.max(innerLeftRadius, offset)
                  );
                  if (innerLeftRadius - offset > MIN_OUTWARD_LEFT_INNER_RADIUS) {
                     this.addArc(
                        currentLeft - innerLeftRadius,
                        currentTop + innerLeftRadius,
                        innerLeftRadius - offset,
                        0.0F,
                        OUTWARD_LEFT_INNER_SWEEP_ANGLE
                     );
                  }

                  this.addLine(
                     currentLeft - Math.max(innerLeftRadius, offset),
                     currentTop + offset,
                     previousLeft + previousOuterLeftRadius,
                     currentTop + offset
                  );
                  this.addArc(
                     previousLeft + previousOuterLeftRadius,
                     currentTop - previousOuterLeftRadius,
                     previousOuterLeftRadius + offset,
                     OUTWARD_LEFT_OUTER_START_ANGLE,
                     OUTWARD_LEFT_OUTER_SWEEP_ANGLE
                  );
                  edgeCursorY = currentTop - previousOuterLeftRadius;
               } else {
                  float[] inwardLeftRadii = fitCornerRadii(
                     previousLeft - currentLeft, innerCornerRadius, leftRadius
                  );
                  float previousInnerLeftRadius = inwardLeftRadii[0];
                  float currentOuterLeftRadius = inwardLeftRadii[1];
                  this.addLine(
                     currentLeft - offset,
                     edgeCursorY,
                     currentLeft - offset,
                     currentTop + currentOuterLeftRadius
                  );
                  this.addArc(
                     currentLeft + currentOuterLeftRadius,
                     currentTop + currentOuterLeftRadius,
                     currentOuterLeftRadius + offset,
                     INWARD_LEFT_OUTER_START_ANGLE,
                     INWARD_LEFT_OUTER_SWEEP_ANGLE
                  );
                  this.addLine(
                     currentLeft + currentOuterLeftRadius,
                     currentTop - offset,
                     previousLeft - Math.max(previousInnerLeftRadius, offset),
                     currentTop - offset
                  );
                  if (previousInnerLeftRadius - offset > MIN_INWARD_LEFT_INNER_RADIUS) {
                     this.addArc(
                        previousLeft - previousInnerLeftRadius,
                        currentTop - previousInnerLeftRadius,
                        previousInnerLeftRadius - offset,
                        INWARD_LEFT_INNER_START_ANGLE,
                        INWARD_LEFT_INNER_SWEEP_ANGLE
                     );
                  }

                  edgeCursorY = currentTop - Math.max(previousInnerLeftRadius, offset);
               }
            }
         }
      }
   }

   public void addSteppedOutline(
      float topX,
      float topY,
      float topWidth,
      float bottomX,
      float bottomY,
      float bottomWidth,
      float bottomHeight,
      float outerCornerRadius,
      float innerCornerRadius,
      float outset
   ) {
      float expandedOuterRadius = outerCornerRadius + outset;
      float contractedInnerRadius = Math.max(MIN_STEPPED_INNER_RADIUS, innerCornerRadius - outset);
      float topLeft = topX - outset;
      float topRight = topX + topWidth + outset;
      float topTop = topY - outset;
      float bottomLeft = bottomX - outset;
      float bottomRight = bottomX + bottomWidth + outset;
      float bottomTop = bottomY - outset;
      float bottomBottom = bottomY + bottomHeight + outset;
      this.addLine(
         topLeft + expandedOuterRadius,
         topTop,
         topRight - expandedOuterRadius,
         topTop
      );
      this.addArc(
         topRight - expandedOuterRadius,
         topTop + expandedOuterRadius,
         expandedOuterRadius,
         STEPPED_TOP_RIGHT_START_ANGLE,
         STEPPED_TOP_RIGHT_SWEEP_ANGLE
      );
      this.addLine(
         topRight,
         topTop + expandedOuterRadius,
         topRight,
         bottomTop - contractedInnerRadius
      );
      this.addArc(
         topRight + contractedInnerRadius,
         bottomTop - contractedInnerRadius,
         contractedInnerRadius,
         STEPPED_RIGHT_INNER_START_ANGLE,
         STEPPED_RIGHT_INNER_SWEEP_ANGLE
      );
      this.addLine(
         topRight + contractedInnerRadius,
         bottomTop,
         bottomRight - expandedOuterRadius,
         bottomTop
      );
      this.addArc(
         bottomRight - expandedOuterRadius,
         bottomTop + expandedOuterRadius,
         expandedOuterRadius,
         STEPPED_BOTTOM_TOP_RIGHT_START_ANGLE,
         STEPPED_BOTTOM_TOP_RIGHT_SWEEP_ANGLE
      );
      this.addLine(
         bottomRight,
         bottomTop + expandedOuterRadius,
         bottomRight,
         bottomBottom - expandedOuterRadius
      );
      this.addArc(
         bottomRight - expandedOuterRadius,
         bottomBottom - expandedOuterRadius,
         expandedOuterRadius,
         0.0F,
         STEPPED_BOTTOM_BOTTOM_RIGHT_SWEEP_ANGLE
      );
      this.addLine(
         bottomRight - expandedOuterRadius,
         bottomBottom,
         bottomLeft + expandedOuterRadius,
         bottomBottom
      );
      this.addArc(
         bottomLeft + expandedOuterRadius,
         bottomBottom - expandedOuterRadius,
         expandedOuterRadius,
         STEPPED_BOTTOM_BOTTOM_LEFT_START_ANGLE,
         STEPPED_BOTTOM_BOTTOM_LEFT_SWEEP_ANGLE
      );
      this.addLine(
         bottomLeft,
         bottomBottom - expandedOuterRadius,
         bottomLeft,
         bottomTop + expandedOuterRadius
      );
      this.addArc(
         bottomLeft + expandedOuterRadius,
         bottomTop + expandedOuterRadius,
         expandedOuterRadius,
         STEPPED_BOTTOM_TOP_LEFT_START_ANGLE,
         STEPPED_BOTTOM_TOP_LEFT_SWEEP_ANGLE
      );
      this.addLine(
         bottomLeft + expandedOuterRadius,
         bottomTop,
         topLeft - contractedInnerRadius,
         bottomTop
      );
      this.addArc(
         topLeft - contractedInnerRadius,
         bottomTop - contractedInnerRadius,
         contractedInnerRadius,
         STEPPED_LEFT_INNER_START_ANGLE,
         STEPPED_LEFT_INNER_SWEEP_ANGLE
      );
      this.addLine(
         topLeft,
         bottomTop - contractedInnerRadius,
         topLeft,
         topTop + expandedOuterRadius
      );
      this.addArc(
         topLeft + expandedOuterRadius,
         topTop + expandedOuterRadius,
         expandedOuterRadius,
         STEPPED_TOP_LEFT_START_ANGLE,
         STEPPED_TOP_LEFT_SWEEP_ANGLE
      );
   }

   public float segmentLength(int segmentIndex) {
      int segmentOffset = segmentIndex * 6;
      return this.segments[segmentOffset] == 0.0F
         ? (float)Math.hypot(
            this.segments[segmentOffset + 3] - this.segments[segmentOffset + 1],
            this.segments[segmentOffset + 4] - this.segments[segmentOffset + 2]
         )
         : Math.abs(this.segments[segmentOffset + 5]) * this.segments[segmentOffset + 3];
   }

   private static float[] fitCornerRadii(float availableWidth, float firstRadius, float secondRadius) {
      float radiusSum = firstRadius + secondRadius;
      if (!(radiusSum <= availableWidth) && !(radiusSum <= MIN_CORNER_RADIUS_SUM)) {
         float fitScale = availableWidth / radiusSum;
         return new float[]{firstRadius * fitScale, secondRadius * fitScale};
      } else {
         return new float[]{firstRadius, secondRadius};
      }
   }

   public void addArc(
      float centerX, float centerY, float radius, float startAngle, float sweepAngle
   ) {
      if (this.segmentCount < 32 && !(radius <= MIN_ARC_RADIUS) && !(Math.abs(sweepAngle) < MIN_ARC_SWEEP_ANGLE)) {
         this.appendSegment(1.0F, centerX, centerY, radius, startAngle, sweepAngle);
      }
   }

   public void addRoundedRectangle(
      float x,
      float y,
      float width,
      float height,
      float cornerRadius,
      float outset
   ) {
      float expandedRadius = Math.max(0.0F, Math.min(cornerRadius, Math.min(width, height) / 2.0F))
         + outset;
      float left = x - outset;
      float top = y - outset;
      float right = x + width + outset;
      float bottom = y + height + outset;
      this.addLine(
         left + expandedRadius,
         top,
         right - expandedRadius,
         top
      );
      this.addArc(
         right - expandedRadius,
         top + expandedRadius,
         expandedRadius,
         RECT_TOP_RIGHT_START_ANGLE,
         RECT_TOP_RIGHT_SWEEP_ANGLE
      );
      this.addLine(
         right,
         top + expandedRadius,
         right,
         bottom - expandedRadius
      );
      this.addArc(
         right - expandedRadius,
         bottom - expandedRadius,
         expandedRadius,
         0.0F,
         RECT_BOTTOM_RIGHT_SWEEP_ANGLE
      );
      this.addLine(
         right - expandedRadius,
         bottom,
         left + expandedRadius,
         bottom
      );
      this.addArc(
         left + expandedRadius,
         bottom - expandedRadius,
         expandedRadius,
         RECT_BOTTOM_LEFT_START_ANGLE,
         RECT_BOTTOM_LEFT_SWEEP_ANGLE
      );
      this.addLine(
         left,
         bottom - expandedRadius,
         left,
         top + expandedRadius
      );
      this.addArc(
         left + expandedRadius,
         top + expandedRadius,
         expandedRadius,
         RECT_TOP_LEFT_START_ANGLE,
         RECT_TOP_LEFT_SWEEP_ANGLE
      );
   }

   public void clear() {
      this.segmentCount = 0;
   }

   public float length() {
      float totalLength = 0.0F;

      for (int segmentIndex = 0; segmentIndex < this.segmentCount; segmentIndex++) {
         totalLength += this.segmentLength(segmentIndex);
      }

      return totalLength;
   }

   private static float rectangleCornerRadius(float[] rectangles, int rectangleIndex) {
      int rectangleOffset = rectangleIndex * 5;
      float width = rectangles[rectangleOffset + 2] - rectangles[rectangleOffset];
      float height = rectangles[rectangleOffset + 3] - rectangles[rectangleOffset + 1];
      return Math.max(
         0.0F, Math.min(rectangles[rectangleOffset + 4], Math.min(width, height) / 2.0F)
      );
   }

   public float[] segments() {
      return this.segments;
   }
}

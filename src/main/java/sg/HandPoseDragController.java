package sg;

public final class HandPoseDragController {
   public static final int 西П = 0;
   public static final int 西э = 1;
   public static final int 西1 = 3;
   public static final int 西О = 4;
   public static final int 西з = 6;
   public static final int 西С = 0;
   public static final int 西З = 1;
   public static final int 西Ю = 2;
   public static final int 西Л = 3;
   public static final int 西_ = 4;
   private static final float floatValue10 = 1.0F;
   private static final float floatValue5 = 0.02F;
   private static final float floatValue14 = 0.07F;
   private static final long БЙ = 300000000L;
   private static final float floatValue11 = 0.12F;
   private static final float floatValue = 0.09F;
   private static final float floatValue13 = 0.03F;
   private static final float floatValue6 = 0.97F;
   private static final float floatValue8 = 0.05F;
   private static final float floatValue3 = 1.3F;
   private final sg.HandPoseDragController.PoseAccess poseAccess;
   private final float[][] projectedBounds = new float[2][4];
   private final long[] boundsUpdatedAtNanos = new long[2];
   private final long[][] silhouetteBits = new long[2][];
   private final int[] silhouetteResolution = new int[2];
   private final float[][] translationJacobians;
   private final float[][] pendingPoseDeltas;
   private final float[] scratch2;
   private final float[] rotationMatrix;
   private final float[] scratch3;
   private boolean dragging;
   private boolean translationSettling;
   private boolean scaleCenterLocked;
   private boolean scaleLockedRightHand;
   private float scaleCenterX;
   private float scaleCenterY;
   private int dragButton;
   private float dragOffsetX;
   private float dragOffsetY;
   private double mouseX;
   private double mouseY;
   private boolean draggedRightHand;
   private float hoverProgress;
   private boolean highlightedRightHand;
   private final float[][] silhouetteBounds;
   private final boolean[] hasSilhouetteBounds;
   private static final float RIGHT_DEFAULT_JACOBIAN_XX = 800.0F;
   private static final float RIGHT_DEFAULT_JACOBIAN_YY = -800.0F;
   private static final float LEFT_DEFAULT_JACOBIAN_XX = -800.0F;
   private static final float LEFT_DEFAULT_JACOBIAN_YY = -800.0F;
   private static final float MIN_JACOBIAN_DETERMINANT = 0.001F;
   private static final long BOUNDS_MAX_AGE_NANOS = 300000000L;
   private static final float DRAG_CENTER_X_FRACTION = 0.5F;
   private static final float DRAG_CENTER_Y_FRACTION = 0.5F;
   private static final float LEFT_ROTATION_SIGN = -1.0F;
   private static final float FALLBACK_ROTATION_RADIUS = 280.0F;
   private static final float ROTATION_CENTER_X_FRACTION = 0.5F;
   private static final float ROTATION_CENTER_Y_FRACTION = 0.5F;
   private static final float ROTATION_RADIUS_DIAGONAL_FRACTION = 0.55F;
   private static final float MIN_ROTATION_RADIUS_THRESHOLD = 40.0F;
   private static final float MIN_ROTATION_RADIUS = 40.0F;
   private static final float MIN_ROTATION_DEPTH_SQUARED_FRACTION = 0.0625F;
   private static final float RADIANS_TO_DEGREES = (float) (180.0 / Math.PI);
   private static final float SCROLL_SCALE_INCREMENT = 0.02F;
   private static final float SCROLL_SCALE_DECREMENT = -0.02F;
   private static final float SCALE_CENTER_X_FRACTION = 0.5F;
   private static final float SCALE_CENTER_Y_FRACTION = 0.5F;
   private static final float HOVER_TIME_CONSTANT = 0.07F;
   private static final float LOCKED_CENTER_MIN_X_FRACTION = 0.03F;
   private static final float LOCKED_CENTER_MAX_X_FRACTION = 0.97F;
   private static final float LOCKED_CENTER_MIN_Y_FRACTION = 0.05F;
   private static final float LOCKED_CENTER_MAX_Y_FRACTION = 1.3F;
   private static final float TARGET_CENTER_X_FRACTION = 0.5F;
   private static final float TARGET_CENTER_Y_FRACTION = 0.5F;
   private static final float TRANSLATION_SETTLE_PIXEL_THRESHOLD = 0.6F;
   private static final float SCALE_SETTLE_DELTA_THRESHOLD = 1.0E-4F;
   private static final float SCALE_SETTLE_PIXEL_THRESHOLD = 0.6F;
   private static final float TARGET_X_TIME_CONSTANT = 0.07F;
   private static final float TARGET_Y_TIME_CONSTANT = 0.07F;
   private static final float TRANSLATION_X_TIME_CONSTANT = 0.07F;
   private static final float TRANSLATION_Y_TIME_CONSTANT = 0.07F;
   private static final float BOUNDS_CENTER_X_FRACTION = 0.5F;
   private static final float BOUNDS_CENTER_Y_FRACTION = 0.5F;
   private static final float SCREEN_MIN_X_FRACTION = 0.03F;
   private static final float SCREEN_MAX_X_FRACTION = 0.97F;
   private static final float SCREEN_MIN_Y_FRACTION = 0.05F;
   private static final float SCREEN_MAX_Y_FRACTION = 1.3F;
   private static final float SCREEN_PADDING_WIDTH_FRACTION = 0.12F;
   private static final float SCREEN_PADDING_HEIGHT_FRACTION = 0.12F;
   private static final float BOUNDS_CORRECTION_X_TIME_CONSTANT = 0.09F;
   private static final float BOUNDS_CORRECTION_Y_TIME_CONSTANT = 0.09F;
   private static final float POSE_DELTA_TIME_CONSTANT = 0.07F;
   private static final float MIN_APPLIED_DELTA_FRACTION = 0.5F;

   public boolean highlightedRightHand() {
      return this.highlightedRightHand;
   }

   public HandPoseDragController(sg.HandPoseDragController.PoseAccess poseAccess) {
      this.translationJacobians = new float[][]{{RIGHT_DEFAULT_JACOBIAN_XX, 0.0F, 0.0F, RIGHT_DEFAULT_JACOBIAN_YY}, {LEFT_DEFAULT_JACOBIAN_XX, 0.0F, 0.0F, LEFT_DEFAULT_JACOBIAN_YY}};
      this.pendingPoseDeltas = new float[2][7];
      this.scratch2 = new float[2];
      this.rotationMatrix = new float[9];
      this.scratch3 = new float[3];
      this.scaleLockedRightHand = true;
      this.dragButton = -1;
      this.draggedRightHand = true;
      this.highlightedRightHand = true;
      this.silhouetteBounds = new float[2][4];
      this.hasSilhouetteBounds = new boolean[2];
      this.poseAccess = poseAccess;
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public int silhouetteResolution(boolean rightHand) {
      return this.silhouetteResolution[handIndex(rightHand)];
   }

   private void updateHand(
      boolean rightHand, float deltaSeconds, float screenWidth, float screenHeight, long nowNanos
   ) {
      float[] pendingDeltas = this.pendingPoseDeltas[handIndex(rightHand)];
      float[] jacobian = this.translationJacobians[handIndex(rightHand)];
      float[] bounds = this.recentProjectedBounds(rightHand, nowNanos);
      boolean boundsCorrectionRequired = false;
      boolean translationFollowsMouse = (this.dragging && this.dragButton == 0 || this.translationSettling) && handIndex(rightHand) == handIndex(this.draggedRightHand);
      boolean scaleCenterHeld = this.scaleCenterLocked && this.scaleLockedRightHand == rightHand && !translationFollowsMouse;
      boolean centerHeld = translationFollowsMouse || scaleCenterHeld;
      float[] heldBounds = this.recentProjectedBounds(rightHand, nowNanos);
      float translationXDelta;
      float translationYDelta;
      if (centerHeld && heldBounds != null) {
         float targetCenterX = translationFollowsMouse ? (float)this.mouseX + this.dragOffsetX : this.scaleCenterX;
         float targetCenterY = translationFollowsMouse ? (float)this.mouseY + this.dragOffsetY : this.scaleCenterY;
         if (!translationFollowsMouse) {
            targetCenterX = Math.max(screenWidth * LOCKED_CENTER_MIN_X_FRACTION, Math.min(screenWidth * LOCKED_CENTER_MAX_X_FRACTION, targetCenterX));
            targetCenterY = Math.max(screenHeight * LOCKED_CENTER_MIN_Y_FRACTION, Math.min(screenHeight * LOCKED_CENTER_MAX_Y_FRACTION, targetCenterY));
         }

         float centerErrorX = targetCenterX - (heldBounds[0] + heldBounds[2]) * TARGET_CENTER_X_FRACTION;
         float centerErrorY = targetCenterY - (heldBounds[1] + heldBounds[3]) * TARGET_CENTER_Y_FRACTION;
         if (this.translationSettling && !this.dragging && Math.abs(centerErrorX) + Math.abs(centerErrorY) < TRANSLATION_SETTLE_PIXEL_THRESHOLD) {
            this.translationSettling = false;
         }

         if (scaleCenterHeld
            && Math.abs(pendingDeltas[6]) < SCALE_SETTLE_DELTA_THRESHOLD
            && Math.abs(centerErrorX) + Math.abs(centerErrorY) < SCALE_SETTLE_PIXEL_THRESHOLD) {
            this.scaleCenterLocked = false;
         }

         sg.HandDragMath.solveLinear2(
            this.translationJacobians[handIndex(rightHand)],
            sg.HandDragMath.exponentialDelta(centerErrorX, deltaSeconds, TARGET_X_TIME_CONSTANT),
            sg.HandDragMath.exponentialDelta(centerErrorY, deltaSeconds, TARGET_Y_TIME_CONSTANT),
            this.scratch2
         );
         translationXDelta = this.scratch2[0];
         translationYDelta = this.scratch2[1];
         pendingDeltas[0] = 0.0F;
         pendingDeltas[1] = 0.0F;
      } else {
         translationXDelta = sg.HandDragMath.exponentialDelta(pendingDeltas[0], deltaSeconds, TRANSLATION_X_TIME_CONSTANT);
         translationYDelta = sg.HandDragMath.exponentialDelta(pendingDeltas[1], deltaSeconds, TRANSLATION_Y_TIME_CONSTANT);
      }

      if (bounds != null) {
         float boundsCenterX = (bounds[0] + bounds[2]) * BOUNDS_CENTER_X_FRACTION;
         float boundsCenterY = (bounds[1] + bounds[3]) * BOUNDS_CENTER_Y_FRACTION;
         float screenMinX = screenWidth * SCREEN_MIN_X_FRACTION;
         float screenMaxX = screenWidth * SCREEN_MAX_X_FRACTION;
         float screenMinY = screenHeight * SCREEN_MIN_Y_FRACTION;
         float screenMaxY = screenHeight * SCREEN_MAX_Y_FRACTION;
         float projectedDeltaX = jacobian[0] * translationXDelta
            + jacobian[1] * translationYDelta;
         float projectedDeltaY = jacobian[2] * translationXDelta
            + jacobian[3] * translationYDelta;
         float[] collisionBounds = this.collisionBounds(rightHand, nowNanos);
         if (collisionBounds == null) {
            collisionBounds = bounds;
         }

         float[] otherCollisionBounds = this.collisionBounds(!rightHand, nowNanos);
         float widthPadding = (collisionBounds[2] - collisionBounds[0]) * SCREEN_PADDING_WIDTH_FRACTION;
         float heightPadding = (collisionBounds[3] - collisionBounds[1]) * SCREEN_PADDING_HEIGHT_FRACTION;
         float minAllowedX = -widthPadding;
         float maxAllowedX = screenWidth + widthPadding;
         float minAllowedY = -heightPadding;
         float maxAllowedY = screenHeight + heightPadding;
         float clampedDeltaX = sg.HandDragMath.clampIntervalDisplacement(
            projectedDeltaX,
            collisionBounds[0],
            collisionBounds[2],
            minAllowedX,
            maxAllowedX
         );
         float clampedDeltaY = sg.HandDragMath.clampIntervalDisplacement(
            projectedDeltaY,
            collisionBounds[1],
            collisionBounds[3],
            minAllowedY,
            maxAllowedY
         );
         sg.HandDragMath.preventIncreasingOverlap(collisionBounds, otherCollisionBounds, clampedDeltaX, clampedDeltaY, this.scratch2);
         clampedDeltaX = this.scratch2[0];
         clampedDeltaY = this.scratch2[1];
         float correctionX = sg.HandDragMath.intervalBoundsCorrection(
            collisionBounds[0], collisionBounds[2], minAllowedX, maxAllowedX
         );
         float correctionY = sg.HandDragMath.intervalBoundsCorrection(
            collisionBounds[1], collisionBounds[3], minAllowedY, maxAllowedY
         );
         sg.HandDragMath.separationVector(collisionBounds, otherCollisionBounds, this.scratch2);
         correctionX += this.scratch2[0];
         correctionY += this.scratch2[1];
         if (correctionX != 0.0F || correctionY != 0.0F) {
            clampedDeltaX += sg.HandDragMath.exponentialDelta(correctionX, deltaSeconds, BOUNDS_CORRECTION_X_TIME_CONSTANT);
            clampedDeltaY += sg.HandDragMath.exponentialDelta(correctionY, deltaSeconds, BOUNDS_CORRECTION_Y_TIME_CONSTANT);
            boundsCorrectionRequired = true;
         }

         boolean projectedDeltaChanged = boundsCorrectionRequired
            || clampedDeltaX != projectedDeltaX
            || clampedDeltaY != projectedDeltaY;
         if (projectedDeltaChanged) {
            sg.HandDragMath.solveLinear2(jacobian, clampedDeltaX, clampedDeltaY, this.scratch2);
            translationXDelta = this.scratch2[0];
            translationYDelta = this.scratch2[1];
         }
      }

      this.applyPoseDelta(rightHand, 0, translationXDelta, pendingDeltas);
      this.applyPoseDelta(rightHand, 1, translationYDelta, pendingDeltas);

      for (int component = 2; component < 7; component++) {
         float componentDelta = sg.HandDragMath.exponentialDelta(pendingDeltas[component], deltaSeconds, POSE_DELTA_TIME_CONSTANT);
         if (componentDelta != 0.0F) {
            this.applyPoseDelta(rightHand, component, componentDelta, pendingDeltas);
         }
      }
   }

   public float hoverProgress() {
      return this.hoverProgress;
   }

   public Boolean interactiveHandAt(
      double mouseX, double mouseY, boolean blockedByHudHit, boolean blockedByHudDrag, long nowNanos
   ) {
      int interactionMode = sg.HandDragMath.interactionMode(
         blockedByHudDrag, blockedByHudHit, this.handAt(mouseX, mouseY, nowNanos) != null
      );
      return interactionMode != 2 ? null : this.handAt(mouseX, mouseY, nowNanos);
   }

   private static boolean hitSilhouette(
      float[] bounds, long[] silhouetteBits, int resolution, double mouseX, double mouseY
   ) {
      if (bounds == null
         || mouseX < bounds[0]
         || mouseX > bounds[2]
         || mouseY < bounds[1]
         || mouseY > bounds[3]) {
         return false;
      }

      if (silhouetteBits != null && resolution > 0) {
         float width = bounds[2] - bounds[0];
         float height = bounds[3] - bounds[1];
         if (!(width <= 0.0F) && !(height <= 0.0F)) {
            int pixelX = (int)((mouseX - bounds[0]) / width * resolution);
            int pixelY = (int)((mouseY - bounds[1]) / height * resolution);
            if (pixelX < 0) {
               pixelX = 0;
            }

            if (pixelX >= resolution) {
               pixelX = resolution - 1;
            }

            if (pixelY < 0) {
               pixelY = 0;
            }

            if (pixelY >= resolution) {
               pixelY = resolution - 1;
            }

            int pixelIndex = pixelY * resolution + pixelX;
            return (silhouetteBits[pixelIndex >> 6] & 1L << (pixelIndex & 63)) != 0L;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }

   private void updateSilhouetteBounds(int handIndex, long[] silhouetteBits, int resolution) {
      this.hasSilhouetteBounds[handIndex] = false;
      if (silhouetteBits != null && resolution > 0) {
         int minPixelX = resolution;
         int minPixelY = resolution;
         int maxPixelX = -1;
         int maxPixelY = -1;

         for (int pixelY = 0; pixelY < resolution; pixelY++) {
            for (int pixelX = 0; pixelX < resolution; pixelX++) {
               int pixelIndex = pixelY * resolution + pixelX;
               if ((silhouetteBits[pixelIndex >> 6] & 1L << (pixelIndex & 63)) != 0L) {
                  if (pixelX < minPixelX) {
                     minPixelX = pixelX;
                  }

                  if (pixelX > maxPixelX) {
                     maxPixelX = pixelX;
                  }

                  if (pixelY < minPixelY) {
                     minPixelY = pixelY;
                  }

                  if (pixelY > maxPixelY) {
                     maxPixelY = pixelY;
                  }
               }
            }
         }

         if (maxPixelX >= minPixelX && maxPixelY >= minPixelY) {
            float[] bounds = this.projectedBounds[handIndex];
            float width = bounds[2] - bounds[0];
            float height = bounds[3] - bounds[1];
            this.silhouetteBounds[handIndex][0] = bounds[0]
               + width * minPixelX / resolution;
            this.silhouetteBounds[handIndex][1] = bounds[1]
               + height * minPixelY / resolution;
            this.silhouetteBounds[handIndex][2] = bounds[0]
               + width * (maxPixelX + 1) / resolution;
            this.silhouetteBounds[handIndex][3] = bounds[1]
               + height * (maxPixelY + 1) / resolution;
            this.hasSilhouetteBounds[handIndex] = true;
         }
      }
   }

   public int resetFromButton(
      int button,
      double mouseX,
      double mouseY,
      boolean blockedByHudHit,
      boolean blockedByHudDrag,
      boolean enabled,
      long nowNanos
   ) {
      if (enabled && button >= 0 && button <= 2) {
         Boolean rightHand = this.interactiveHandAt(
            mouseX, mouseY, blockedByHudHit, blockedByHudDrag, nowNanos
         );
         if (rightHand != null) {
            float[] pendingDeltas = this.pendingPoseDeltas[handIndex(rightHand)];
            this.dragging = false;
            this.translationSettling = false;
            switch (button) {
               case 0:
                  for (int translationComponent = 0; translationComponent <= 2; translationComponent++) {
                     pendingDeltas[translationComponent] = this.poseAccess.getDefaultValue(rightHand, translationComponent)
                        - this.poseAccess.getValue(rightHand, translationComponent);
                  }

                  return 1;
               case 1:
                  for (int rotationComponent = 3; rotationComponent <= 5; rotationComponent++) {
                     pendingDeltas[rotationComponent] = this.poseAccess.getDefaultValue(rightHand, rotationComponent)
                        - this.poseAccess.getValue(rightHand, rotationComponent);
                  }

                  return 2;
               default:
                  pendingDeltas[6] = this.poseAccess.getDefaultValue(rightHand, 6) - this.poseAccess.getValue(rightHand, 6);
                  this.lockScaleCenter(rightHand, nowNanos);
                  return 3;
            }
         } else if (button == 2 && !blockedByHudHit && !blockedByHudDrag) {
            this.resetAll();
            return 4;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public void drag(
      int button,
      double deltaX,
      double deltaY,
      double mouseX,
      double mouseY,
      boolean blockedByHudHit,
      boolean blockedByHudDrag,
      boolean resetGesture,
      long nowNanos
   ) {
      if ((button == 0 || button == 1) && !resetGesture) {
         if (!this.dragging) {
            Boolean rightHand = this.interactiveHandAt(
               mouseX, mouseY, blockedByHudHit, blockedByHudDrag, nowNanos
            );
            if (rightHand == null) {
               return;
            }

            this.draggedRightHand = rightHand;
            this.dragging = true;
            this.translationSettling = false;
            this.scaleCenterLocked = false;
            this.dragButton = button;
            float[] initialBounds = this.recentProjectedBounds(this.draggedRightHand, nowNanos);
            if (initialBounds != null) {
               this.dragOffsetX = (initialBounds[0] + initialBounds[2]) * DRAG_CENTER_X_FRACTION - (float)mouseX;
               this.dragOffsetY = (initialBounds[1] + initialBounds[3]) * DRAG_CENTER_Y_FRACTION - (float)mouseY;
            } else {
               this.dragOffsetX = 0.0F;
               this.dragOffsetY = 0.0F;
            }
         }

         this.mouseX = mouseX;
         this.mouseY = mouseY;
         float[] pendingDeltas = this.pendingPoseDeltas[handIndex(this.draggedRightHand)];
         if (button == 1) {
            float handSign = this.draggedRightHand ? 1.0F : LEFT_ROTATION_SIGN;
            float[] bounds = this.recentProjectedBounds(this.draggedRightHand, nowNanos);
            float cursorOffsetX = 0.0F;
            float cursorOffsetY = 0.0F;
            float rotationRadius = FALLBACK_ROTATION_RADIUS;
            if (bounds != null) {
               cursorOffsetX = (float)mouseX - (bounds[0] + bounds[2]) * ROTATION_CENTER_X_FRACTION;
               cursorOffsetY = (float)mouseY - (bounds[1] + bounds[3]) * ROTATION_CENTER_Y_FRACTION;
               rotationRadius = ROTATION_RADIUS_DIAGONAL_FRACTION
                  * (float)Math.hypot(
                     bounds[2] - bounds[0], bounds[3] - bounds[1]
                  );
               if (rotationRadius < MIN_ROTATION_RADIUS_THRESHOLD) {
                  rotationRadius = MIN_ROTATION_RADIUS;
               }
            }

            float radiusSquared = rotationRadius * rotationRadius;
            float depthSquared = radiusSquared
               - (cursorOffsetX * cursorOffsetX + cursorOffsetY * cursorOffsetY);
            float depth = (float)Math.sqrt(Math.max(depthSquared, radiusSquared * MIN_ROTATION_DEPTH_SQUARED_FRACTION));
            float degreesPerRadiusSquared = RADIANS_TO_DEGREES / radiusSquared;
            float rotationXDelta = -depth * (float)deltaY * degreesPerRadiusSquared;
            float rotationYDelta = -depth * (float)deltaX * degreesPerRadiusSquared;
            float rotationZDelta = (
                  cursorOffsetY * (float)deltaX - cursorOffsetX * (float)deltaY
               )
               * degreesPerRadiusSquared;
            sg.HandDragMath.rotationCoefficientMatrix(
               this.poseAccess.getValue(this.draggedRightHand, 3) + pendingDeltas[3],
               this.poseAccess.getValue(this.draggedRightHand, 4) + pendingDeltas[4],
               handSign,
               this.rotationMatrix
            );
            sg.HandDragMath.solveLinear3(this.rotationMatrix, rotationXDelta, rotationYDelta, rotationZDelta, this.scratch3);
            pendingDeltas[3] += this.scratch3[0];
            pendingDeltas[4] += this.scratch3[1];
            pendingDeltas[5] += this.scratch3[2];
         }
      } else {
         this.dragging = false;
      }
   }

   private void lockScaleCenter(boolean rightHand, long nowNanos) {
      float[] bounds = this.collisionBounds(rightHand, nowNanos);
      if (bounds != null) {
         if (!this.scaleCenterLocked || this.scaleLockedRightHand != rightHand) {
            this.scaleCenterLocked = true;
            this.scaleLockedRightHand = rightHand;
            this.scaleCenterX = (bounds[0] + bounds[2]) * SCALE_CENTER_X_FRACTION;
            this.scaleCenterY = (bounds[1] + bounds[3]) * SCALE_CENTER_Y_FRACTION;
         }
      }
   }

   public void setProjectedBounds(
      boolean rightHand,
      float minX,
      float minY,
      float maxX,
      float maxY,
      long nowNanos
   ) {
      float[] bounds = this.projectedBounds[handIndex(rightHand)];
      bounds[0] = minX;
      bounds[1] = minY;
      bounds[2] = maxX;
      bounds[3] = maxY;
      this.boundsUpdatedAtNanos[handIndex(rightHand)] = nowNanos;
   }

   public void endDrag() {
      if (this.dragging && this.dragButton == 0) {
         this.translationSettling = true;
      }

      this.dragging = false;
      this.dragButton = -1;
   }

   public void setTranslationJacobian(
      boolean rightHand, float xx, float xy, float yx, float yy
   ) {
      if (!(Math.abs(xx * yy - xy * yx) < MIN_JACOBIAN_DETERMINANT)) {
         float[] jacobian = this.translationJacobians[handIndex(rightHand)];
         jacobian[0] = xx;
         jacobian[1] = xy;
         jacobian[2] = yx;
         jacobian[3] = yy;
      }
   }

   public void resetAll() {
      for (int handIndex = 0; handIndex < 2; handIndex++) {
         boolean rightHand = handIndex == 0;
         float[] pendingDeltas = this.pendingPoseDeltas[handIndex];

         for (int component = 0; component < 7; component++) {
            pendingDeltas[component] = this.poseAccess.getDefaultValue(rightHand, component)
               - this.poseAccess.getValue(rightHand, component);
         }
      }

      this.dragging = false;
      this.translationSettling = false;
      this.scaleCenterLocked = false;
   }

   private void applyPoseDelta(boolean rightHand, int component, float delta, float[] pendingDeltas) {
      if (delta != 0.0F) {
         float previousValue = this.poseAccess.getValue(rightHand, component);
         this.poseAccess.setValue(rightHand, component, previousValue + delta);
         float appliedDelta = this.poseAccess.getValue(rightHand, component) - previousValue;
         boolean deltaClamped = appliedDelta * delta <= 0.0F
            || Math.abs(appliedDelta) < Math.abs(delta) * MIN_APPLIED_DELTA_FRACTION;
         if (deltaClamped) {
            pendingDeltas[component] = 0.0F;
         } else {
            pendingDeltas[component] -= appliedDelta;
         }
      }
   }

   public void update(
      float deltaSeconds,
      float screenWidth,
      float screenHeight,
      double mouseX,
      double mouseY,
      boolean blockedByHudHit,
      boolean blockedByHudDrag,
      boolean enabled,
      long nowNanos
   ) {
      if (!enabled && (this.dragging || this.translationSettling || this.scaleCenterLocked)) {
         this.dragging = false;
         this.dragButton = -1;
         this.translationSettling = false;
         this.scaleCenterLocked = false;
      }

      this.updateHand(true, deltaSeconds, screenWidth, screenHeight, nowNanos);
      this.updateHand(false, deltaSeconds, screenWidth, screenHeight, nowNanos);
      Boolean hoveredRightHand = enabled
         ? this.interactiveHandAt(mouseX, mouseY, blockedByHudHit, blockedByHudDrag, nowNanos)
         : null;
      boolean highlighted = enabled && (this.dragging || hoveredRightHand != null);
      if (this.dragging) {
         this.highlightedRightHand = this.draggedRightHand;
      } else if (hoveredRightHand != null) {
         this.highlightedRightHand = hoveredRightHand;
      }

      this.hoverProgress = sg.HandDragMath.exponentialInterpolate(this.hoverProgress, highlighted ? 1.0F : 0.0F, deltaSeconds, HOVER_TIME_CONSTANT);
   }

   private Boolean handAt(double mouseX, double mouseY, long nowNanos) {
      float[] rightBounds = this.recentProjectedBounds(true, nowNanos);
      float[] leftBounds = this.recentProjectedBounds(false, nowNanos);
      boolean rightHit = hitSilhouette(rightBounds, this.silhouetteBits[0], this.silhouetteResolution[0], mouseX, mouseY);
      boolean leftHit = hitSilhouette(
         leftBounds, this.silhouetteBits[1], this.silhouetteResolution[1], mouseX, mouseY
      );
      if (rightHit && leftHit) {
         double rightCenterDistance = Math.hypot(
            mouseX - (rightBounds[0] + rightBounds[2]) / 2.0F,
            mouseY - (rightBounds[1] + rightBounds[3]) / 2.0F
         );
         double leftCenterDistance = Math.hypot(
            mouseX - (leftBounds[0] + leftBounds[2]) / 2.0F,
            mouseY - (leftBounds[1] + leftBounds[3]) / 2.0F
         );
         return rightCenterDistance <= leftCenterDistance;
      } else if (rightHit) {
         return Boolean.TRUE;
      } else {
         return leftHit ? Boolean.FALSE : null;
      }
   }

   public boolean scrollScale(
      double scrollDelta,
      double mouseX,
      double mouseY,
      boolean blockedByHudHit,
      boolean blockedByHudDrag,
      boolean enabled,
      long nowNanos
   ) {
      if (scrollDelta != 0.0 && enabled) {
         Boolean rightHand = this.interactiveHandAt(
            mouseX, mouseY, blockedByHudHit, blockedByHudDrag, nowNanos
         );
         if (rightHand == null) {
            return false;
         }

         float scaleDelta = scrollDelta > 0.0 ? SCROLL_SCALE_INCREMENT : SCROLL_SCALE_DECREMENT;
         float previousScale = this.poseAccess.getValue(rightHand, 6);
         this.poseAccess.setValue(rightHand, 6, previousScale + scaleDelta);
         boolean scaleCanChange = this.poseAccess.getValue(rightHand, 6) != previousScale;
         this.poseAccess.setValue(rightHand, 6, previousScale);
         if (!scaleCanChange) {
            return false;
         }

         this.pendingPoseDeltas[handIndex(rightHand)][6] += scaleDelta;
         this.lockScaleCenter(rightHand, nowNanos);
         return true;
      } else {
         return false;
      }
   }

   private static int handIndex(boolean rightHand) {
      return rightHand ? 0 : 1;
   }

   public long[] silhouetteBits(boolean rightHand) {
      return this.silhouetteBits[handIndex(rightHand)];
   }

   public float[] translationJacobian(boolean rightHand) {
      return this.translationJacobians[handIndex(rightHand)];
   }

   public float[] pendingPoseDeltas(boolean rightHand) {
      return this.pendingPoseDeltas[handIndex(rightHand)];
   }

   public void setSilhouette(boolean rightHand, long[] silhouetteBits, int resolution) {
      int handIndex = handIndex(rightHand);
      this.silhouetteBits[handIndex] = silhouetteBits;
      this.silhouetteResolution[handIndex] = resolution;
      this.updateSilhouetteBounds(handIndex, silhouetteBits, resolution);
   }

   public float[] collisionBounds(boolean rightHand, long nowNanos) {
      float[] bounds = this.recentProjectedBounds(rightHand, nowNanos);
      if (bounds == null) {
         return null;
      } else {
         return this.hasSilhouetteBounds[handIndex(rightHand)] ? this.silhouetteBounds[handIndex(rightHand)] : bounds;
      }
   }

   public float[] recentProjectedBounds(boolean rightHand, long nowNanos) {
      long updatedAtNanos = this.boundsUpdatedAtNanos[handIndex(rightHand)];
      return updatedAtNanos != 0L && nowNanos - updatedAtNanos <= BOUNDS_MAX_AGE_NANOS
         ? this.projectedBounds[handIndex(rightHand)]
         : null;
   }

   public interface PoseAccess {
      float getValue(boolean rightHand, int component);

      float getDefaultValue(boolean rightHand, int component);

      void setValue(boolean rightHand, int component, float value);
   }
}

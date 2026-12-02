package sg;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class TrailRibbonMeshBuilder {
   private static final float чЮ = 0.05F;
   private final Vector3f cameraPoint = new Vector3f();
   private final Quaternionf inverseCameraRotation = new Quaternionf();
   private double cameraX;
   private double cameraY;
   private double cameraZ;
   private double rightX;
   private double rightY;
   private double rightZ;
   private double upX;
   private double upY;
   private double upZ;
   private double worldUnitsPerPixelAtUnitDepth;
   private float[] cameraSpacePoints = new float[0];
   private boolean cullBehindCamera = true;
   private static final float PREVIOUS_NEAR_PLANE = 0.05F;
   private static final float NEXT_NEAR_PLANE = 0.05F;
   private static final double MIN_PROJECTED_TANGENT_LENGTH = 1.0E-9;
   private static final double MIN_HALF_WIDTH = 0.004;
   private static final double WIDTH_BASE_FACTOR = 0.45;
   private static final double WIDTH_FADE_FACTOR = 0.55;
   private static final float SEGMENT_START_NEAR_PLANE = 0.05F;
   private static final float SEGMENT_END_NEAR_PLANE = 0.05F;

   public void configureCamera(
      double cameraX,
      double cameraY,
      double cameraZ,
      Quaternionf inverseRotation,
      double rightX,
      double rightY,
      double rightZ,
      double upX,
      double upY,
      double upZ,
      double pixelScale
   ) {
      this.cameraX = cameraX;
      this.cameraY = cameraY;
      this.cameraZ = cameraZ;
      this.inverseCameraRotation.set(inverseRotation);
      this.rightX = rightX;
      this.rightY = rightY;
      this.rightZ = rightZ;
      this.upX = upX;
      this.upY = upY;
      this.upZ = upZ;
      this.worldUnitsPerPixelAtUnitDepth = pixelScale;
   }

   private static void emitSegment(
      sg.TrailRibbonMeshBuilder.Sink sink,
      double startX,
      double startY,
      double startZ,
      double startHalfWidthX,
      double startHalfWidthY,
      double startHalfWidthZ,
      double endX,
      double endY,
      double endZ,
      double endHalfWidthX,
      double endHalfWidthY,
      double endHalfWidthZ,
      int color,
      int edgeColor
   ) {
      double startLeftX = startX - startHalfWidthX;
      double startLeftY = startY - startHalfWidthY;
      double startLeftZ = startZ - startHalfWidthZ;
      double startRightX = startX + startHalfWidthX;
      double startRightY = startY + startHalfWidthY;
      double startRightZ = startZ + startHalfWidthZ;
      double endLeftX = endX - endHalfWidthX;
      double endLeftY = endY - endHalfWidthY;
      double endLeftZ = endZ - endHalfWidthZ;
      double endRightX = endX + endHalfWidthX;
      double endRightY = endY + endHalfWidthY;
      double endRightZ = endZ + endHalfWidthZ;
      sink.vertex(startLeftX, startLeftY, startLeftZ, color);
      sink.vertex(startRightX, startRightY, startRightZ, color);
      sink.vertex(
         endRightX, endRightY, endRightZ, color
      );
      sink.vertex(endLeftX, endLeftY, endLeftZ, color);
      sink.vertex(
         startLeftX - startHalfWidthX,
         startLeftY - startHalfWidthY,
         startLeftZ - startHalfWidthZ,
         edgeColor
      );
      sink.vertex(startLeftX, startLeftY, startLeftZ, color);
      sink.vertex(endLeftX, endLeftY, endLeftZ, color);
      sink.vertex(
         endLeftX - endHalfWidthX,
         endLeftY - endHalfWidthY,
         endLeftZ - endHalfWidthZ,
         edgeColor
      );
      sink.vertex(startRightX, startRightY, startRightZ, color);
      sink.vertex(
         startRightX + startHalfWidthX,
         startRightY + startHalfWidthY,
         startRightZ + startHalfWidthZ,
         edgeColor
      );
      sink.vertex(
         endRightX + endHalfWidthX,
         endRightY + endHalfWidthY,
         endRightZ + endHalfWidthZ,
         edgeColor
      );
      sink.vertex(
         endRightX, endRightY, endRightZ, color
      );
   }

   public void setCullBehindCamera(boolean cull) {
      this.cullBehindCamera = cull;
   }

   public void emitRibbon(
      double[] points,
      int pointCount,
      double visibleSegments,
      double fade,
      double widthPixels,
      int color,
      int edgeColor,
      sg.TrailRibbonMeshBuilder.Sink sink
   ) {
      if (pointCount >= 2) {
         double visibleEnd = clamp(visibleSegments, 0.0, pointCount - 1.0);
         if (!(visibleEnd <= 0.0)) {
            int visiblePointCount = Math.min(pointCount, (int)Math.ceil(visibleEnd) + 1);
            int transformPointCount = Math.min(pointCount, visiblePointCount + 1);
            if (this.cameraSpacePoints.length < transformPointCount * 3) {
               this.cameraSpacePoints = new float[transformPointCount * 3];
            }

            for (int point = 0; point < transformPointCount; point++) {
               int pointOffset = point * 3;
               this.cameraPoint
                  .set(
                     (float)(points[pointOffset] - this.cameraX),
                     (float)(points[pointOffset + 1] - this.cameraY),
                     (float)(points[pointOffset + 2] - this.cameraZ)
                  );
               this.inverseCameraRotation.transform(this.cameraPoint);
               this.cameraSpacePoints[pointOffset] = this.cameraPoint.x;
               this.cameraSpacePoints[pointOffset + 1] = this.cameraPoint.y;
               this.cameraSpacePoints[pointOffset + 2] = this.cameraPoint.z;
            }

            double normalX = 0.0;
            double normalY = 0.0;
            double normalZ = 0.0;
            double previousNormalX = 0.0;
            double previousNormalY = 0.0;
            double previousNormalZ = 0.0;
            boolean hasPrevious = false;
            double previousHalfWidth = 0.0;

            for (int point = 0; point < visiblePointCount; point++) {
               int pointOffset = point * 3;
               double pointX = points[pointOffset];
               double pointY = points[pointOffset + 1];
               double pointZ = points[pointOffset + 2];
               int previousOffset = Math.max(0, point - 1) * 3;
               int nextOffset = Math.min(pointCount - 1, point + 1) * 3;
               boolean hasProjectedNormal = false;
               if (-this.cameraSpacePoints[previousOffset + 2] >= PREVIOUS_NEAR_PLANE && -this.cameraSpacePoints[nextOffset + 2] >= NEXT_NEAR_PLANE) {
                  double projectedPreviousX = this.cameraSpacePoints[previousOffset]
                     / -this.cameraSpacePoints[previousOffset + 2];
                  double projectedPreviousY = this.cameraSpacePoints[previousOffset + 1]
                     / -this.cameraSpacePoints[previousOffset + 2];
                  double projectedNextX = this.cameraSpacePoints[nextOffset]
                     / -this.cameraSpacePoints[nextOffset + 2];
                  double projectedNextY = this.cameraSpacePoints[nextOffset + 1]
                     / -this.cameraSpacePoints[nextOffset + 2];
                  double tangentX = projectedNextX - projectedPreviousX;
                  double tangentY = projectedNextY - projectedPreviousY;
                  double tangentLength = Math.sqrt(
                     tangentX * tangentX + tangentY * tangentY
                  );
                  if (tangentLength >= MIN_PROJECTED_TANGENT_LENGTH) {
                     double projectedNormalX = -tangentY / tangentLength;
                     double projectedNormalY = tangentX / tangentLength;
                     normalX = this.rightX * projectedNormalX + this.upX * projectedNormalY;
                     normalY = this.rightY * projectedNormalX + this.upY * projectedNormalY;
                     normalZ = this.rightZ * projectedNormalX + this.upZ * projectedNormalY;
                     hasProjectedNormal = true;
                  }
               }

               if (!hasProjectedNormal) {
                  normalX = hasPrevious ? previousNormalX : this.rightX;
                  normalY = hasPrevious ? previousNormalY : this.rightY;
                  normalZ = hasPrevious ? previousNormalZ : this.rightZ;
               }

               double cameraDeltaX = this.cameraX - pointX;
               double cameraDeltaY = this.cameraY - pointY;
               double cameraDeltaZ = this.cameraZ - pointZ;
               double distance = Math.sqrt(
                  cameraDeltaX * cameraDeltaX
                     + cameraDeltaY * cameraDeltaY
                     + cameraDeltaZ * cameraDeltaZ
               );
               double halfWidth = Math.max(
                  MIN_HALF_WIDTH, distance * widthPixels * this.worldUnitsPerPixelAtUnitDepth * (WIDTH_BASE_FACTOR + WIDTH_FADE_FACTOR * fade)
               );
               if (hasPrevious) {
                  double segmentFraction = clamp(visibleEnd - (point - 1), 0.0, 1.0);
                  if (segmentFraction <= 0.0) {
                     break;
                  }

                  int startOffset = (point - 1) * 3;
                  double startX = points[startOffset];
                  double startY = points[startOffset + 1];
                  double startZ = points[startOffset + 2];
                  double endX = segmentFraction < 1.0
                     ? startX + (pointX - startX) * segmentFraction
                     : pointX;
                  double endY = segmentFraction < 1.0
                     ? startY + (pointY - startY) * segmentFraction
                     : pointY;
                  double endZ = segmentFraction < 1.0
                     ? startZ + (pointZ - startZ) * segmentFraction
                     : pointZ;
                  double endHalfWidth = previousHalfWidth
                     + (halfWidth - previousHalfWidth) * segmentFraction;
                  boolean behindCamera = this.cullBehindCamera
                     && -this.cameraSpacePoints[startOffset + 2] < SEGMENT_START_NEAR_PLANE
                     && -this.cameraSpacePoints[pointOffset + 2] < SEGMENT_END_NEAR_PLANE;
                  if (!behindCamera) {
                     emitSegment(
                        sink,
                        startX,
                        startY,
                        startZ,
                        previousNormalX * previousHalfWidth,
                        previousNormalY * previousHalfWidth,
                        previousNormalZ * previousHalfWidth,
                        endX,
                        endY,
                        endZ,
                        normalX * endHalfWidth,
                        normalY * endHalfWidth,
                        normalZ * endHalfWidth,
                        color,
                        edgeColor
                     );
                  }
               }

               previousNormalX = normalX;
               previousNormalY = normalY;
               previousNormalZ = normalZ;
               hasPrevious = true;
               previousHalfWidth = halfWidth;
            }
         }
      }
   }

   private static double clamp(double value, double minimum, double maximum) {
      return value < minimum ? minimum : Math.min(value, maximum);
   }

   public interface Sink {
      void vertex(double x, double y, double z, int color);
   }
}

package sg;

import com.mojang.math.GivensParameters;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Math;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MatrixUtil {
   private static final float G = 3.0F + 2.0F * Math.sqrt(2.0F);
   private static final GivensParameters PI_4 = GivensParameters.fromPositiveAngle((float) (java.lang.Math.PI / 4));

   private MatrixUtil() {
   }

   private static GivensParameters approxGivensQuat(float diagonalX, float offDiagonal, float diagonalY) {
      float twiceDiagonalDifference = 2.0F * (diagonalX - diagonalY);
      return G * offDiagonal * offDiagonal < twiceDiagonalDifference * twiceDiagonalDifference
         ? GivensParameters.fromUnnormalized(offDiagonal, twiceDiagonalDifference)
         : PI_4;
   }

   public static Quaternionf eigenvalueJacobi(Matrix3f matrix, int iterationCount) {
      Quaternionf accumulatedRotation = new Quaternionf();
      Matrix3f rotationMatrix = new Matrix3f();
      Quaternionf rotation = new Quaternionf();

      for (int iteration = 0; iteration < iterationCount; iteration++) {
         stepJacobi(matrix, rotationMatrix, rotation, accumulatedRotation);
      }

      accumulatedRotation.normalize();
      return accumulatedRotation;
   }

   private static GivensParameters qrGivensQuat(float a, float b) {
      float magnitude = (float)java.lang.Math.hypot(a, b);
      float firstComponent = magnitude > 1.0E-6F ? b : 0.0F;
      float secondComponent = Math.abs(a) + Math.max(magnitude, 1.0E-6F);
      if (a < 0.0F) {
         float swapComponent = firstComponent;
         firstComponent = secondComponent;
         secondComponent = swapComponent;
      }

      return GivensParameters.fromUnnormalized(firstComponent, secondComponent);
   }

   public static Matrix4f mulComponentWise(Matrix4f matrix, float scale) {
      return matrix.set(
         matrix.m00() * scale,
         matrix.m01() * scale,
         matrix.m02() * scale,
         matrix.m03() * scale,
         matrix.m10() * scale,
         matrix.m11() * scale,
         matrix.m12() * scale,
         matrix.m13() * scale,
         matrix.m20() * scale,
         matrix.m21() * scale,
         matrix.m22() * scale,
         matrix.m23() * scale,
         matrix.m30() * scale,
         matrix.m31() * scale,
         matrix.m32() * scale,
         matrix.m33() * scale
      );
   }

   public static boolean isOrthonormal(Matrix4f matrix) {
      return (matrix.properties() & 16) != 0;
   }

   private static void stepJacobi(
      Matrix3f matrix, Matrix3f rotationMatrix, Quaternionf rotation, Quaternionf accumulatedRotation
   ) {
      if (matrix.m01 * matrix.m01 + matrix.m10 * matrix.m10 > 1.0E-6F) {
         GivensParameters zGivens = approxGivensQuat(
            matrix.m00, 0.5F * (matrix.m01 + matrix.m10), matrix.m11
         );
         Quaternionf zRotation = zGivens.aroundZ(rotation);
         accumulatedRotation.mul(zRotation);
         zGivens.aroundZ(rotationMatrix);
         similarityTransform(matrix, rotationMatrix);
      }

      if (matrix.m02 * matrix.m02 + matrix.m20 * matrix.m20 > 1.0E-6F) {
         GivensParameters yGivens = approxGivensQuat(
               matrix.m00, 0.5F * (matrix.m02 + matrix.m20), matrix.m22
            )
            .inverse();
         Quaternionf yRotation = yGivens.aroundY(rotation);
         accumulatedRotation.mul(yRotation);
         yGivens.aroundY(rotationMatrix);
         similarityTransform(matrix, rotationMatrix);
      }

      if (matrix.m12 * matrix.m12 + matrix.m21 * matrix.m21 > 1.0E-6F) {
         GivensParameters xGivens = approxGivensQuat(
            matrix.m11, 0.5F * (matrix.m12 + matrix.m21), matrix.m22
         );
         Quaternionf xRotation = xGivens.aroundX(rotation);
         accumulatedRotation.mul(xRotation);
         xGivens.aroundX(rotationMatrix);
         similarityTransform(matrix, rotationMatrix);
      }
   }

   public static boolean isIdentity(Matrix4f matrix) {
      return (matrix.properties() & 4) != 0;
   }

   private static void similarityTransform(Matrix3f matrix, Matrix3f transform) {
      matrix.mul(transform);
      transform.transpose();
      transform.mul(matrix);
      matrix.set(transform);
   }

   public static Triple<Quaternionf, Vector3f, Quaternionf> svdDecompose(Matrix3f matrix) {
      Matrix3f normalMatrix = new Matrix3f(matrix);
      normalMatrix.transpose();
      normalMatrix.mul(matrix);
      Quaternionf rightRotation = eigenvalueJacobi(normalMatrix, 5);
      float firstEigenvalue = normalMatrix.m00;
      float secondEigenvalue = normalMatrix.m11;
      boolean firstAxisDegenerate = firstEigenvalue < 1.0E-6;
      boolean secondAxisDegenerate = secondEigenvalue < 1.0E-6;
      Matrix3f rotatedMatrix = matrix.rotate(rightRotation);
      Quaternionf leftRotation = new Quaternionf();
      Quaternionf scratchRotation = new Quaternionf();
      GivensParameters givens;
      if (firstAxisDegenerate) {
         givens = qrGivensQuat(rotatedMatrix.m11, -rotatedMatrix.m10);
      } else {
         givens = qrGivensQuat(rotatedMatrix.m00, rotatedMatrix.m01);
      }

      Quaternionf zRotation = givens.aroundZ(scratchRotation);
      Matrix3f zMatrix = givens.aroundZ(normalMatrix);
      leftRotation.mul(zRotation);
      zMatrix.transpose().mul(rotatedMatrix);
      if (firstAxisDegenerate) {
         givens = qrGivensQuat(zMatrix.m22, -zMatrix.m20);
      } else {
         givens = qrGivensQuat(zMatrix.m00, zMatrix.m02);
      }

      givens = givens.inverse();
      Quaternionf yRotation = givens.aroundY(scratchRotation);
      Matrix3f yMatrix = givens.aroundY(rotatedMatrix);
      leftRotation.mul(yRotation);
      yMatrix.transpose().mul(zMatrix);
      if (secondAxisDegenerate) {
         givens = qrGivensQuat(yMatrix.m22, -yMatrix.m21);
      } else {
         givens = qrGivensQuat(yMatrix.m11, yMatrix.m12);
      }

      Quaternionf xRotation = givens.aroundX(scratchRotation);
      Matrix3f xMatrix = givens.aroundX(zMatrix);
      leftRotation.mul(xRotation);
      xMatrix.transpose().mul(yMatrix);
      Vector3f scale = new Vector3f(xMatrix.m00, xMatrix.m11, xMatrix.m22);
      return Triple.of(leftRotation, scale, rightRotation.conjugate());
   }

   public static boolean isPureTranslation(Matrix4f matrix) {
      return (matrix.properties() & 8) != 0;
   }
}

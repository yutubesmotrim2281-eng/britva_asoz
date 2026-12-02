package com.mojang.blaze3d.vertex;

import com.google.common.collect.Queues;
import java.util.Deque;
import net.minecraft.Util;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import sg.MatrixUtil;

@OnlyIn(Dist.CLIENT)
public class PoseStack {
   private final Deque<PoseStack.Pose> poseStack = Util.make(Queues.newArrayDeque(), arg0_m9d7a585b32dcd5b8 -> {
      Matrix4f local1_1_m9d7a585b32dcd5b8 = new Matrix4f();
      Matrix3f local2_2_m9d7a585b32dcd5b8 = new Matrix3f();
      arg0_m9d7a585b32dcd5b8.add(new PoseStack.Pose(local1_1_m9d7a585b32dcd5b8, local2_2_m9d7a585b32dcd5b8));
   });

   public void translate(float arg0_m512a87bb08f61e33, float arg1_m512a87bb08f61e33, float arg2_m512a87bb08f61e33) {
      PoseStack.Pose local4_1_m512a87bb08f61e33 = this.poseStack.getLast();
      local4_1_m512a87bb08f61e33.pose.translate(arg0_m512a87bb08f61e33, arg1_m512a87bb08f61e33, arg2_m512a87bb08f61e33);
   }

   public void scale(float scaleX, float scaleY, float scaleZ) {
      PoseStack.Pose currentPose = this.poseStack.getLast();
      currentPose.pose.scale(scaleX, scaleY, scaleZ);
      if (Math.abs(scaleX) != Math.abs(scaleY) || Math.abs(scaleY) != Math.abs(scaleZ)) {
         currentPose.normal.scale(1.0F / scaleX, 1.0F / scaleY, 1.0F / scaleZ);
         currentPose.trustedNormals = false;
      } else if (scaleX < 0.0F || scaleY < 0.0F || scaleZ < 0.0F) {
         currentPose.normal.scale(Math.signum(scaleX), Math.signum(scaleY), Math.signum(scaleZ));
      }
   }

   public PoseStack.Pose last() {
      return this.poseStack.getLast();
   }

   public void translate(Vec3 arg0_m34907924f23db130) {
      this.translate(arg0_m34907924f23db130.x, arg0_m34907924f23db130.y, arg0_m34907924f23db130.z);
   }

   public void mulPose(Matrix4f arg0_m7acf00f2655c9533) {
      PoseStack.Pose local2_1_m7acf00f2655c9533 = this.poseStack.getLast();
      local2_1_m7acf00f2655c9533.pose.mul(arg0_m7acf00f2655c9533);
      if (!sg.MatrixUtil.isPureTranslation(arg0_m7acf00f2655c9533)) {
         if (sg.MatrixUtil.isOrthonormal(arg0_m7acf00f2655c9533)) {
            local2_1_m7acf00f2655c9533.normal.mul(new Matrix3f(arg0_m7acf00f2655c9533));
         } else {
            local2_1_m7acf00f2655c9533.computeNormalMatrix();
         }
      }
   }

   public void translate(double arg0_m1d4a8769d989f57f, double arg1_m1d4a8769d989f57f, double arg2_m1d4a8769d989f57f) {
      this.translate((float)arg0_m1d4a8769d989f57f, (float)arg1_m1d4a8769d989f57f, (float)arg2_m1d4a8769d989f57f);
   }

   public void rotateAround(Quaternionf arg0_m4799031e6aed7fe2, float arg1_m4799031e6aed7fe2, float arg2_m4799031e6aed7fe2, float arg3_m4799031e6aed7fe2) {
      PoseStack.Pose local5_1_m4799031e6aed7fe2 = this.poseStack.getLast();
      local5_1_m4799031e6aed7fe2.pose.rotateAround(arg0_m4799031e6aed7fe2, arg1_m4799031e6aed7fe2, arg2_m4799031e6aed7fe2, arg3_m4799031e6aed7fe2);
      local5_1_m4799031e6aed7fe2.normal.rotate(arg0_m4799031e6aed7fe2);
   }

   public void mulPose(Quaternionf arg0_mbd11c73ca624b0ce) {
      PoseStack.Pose local2_1_mbd11c73ca624b0ce = this.poseStack.getLast();
      local2_1_mbd11c73ca624b0ce.pose.rotate(arg0_mbd11c73ca624b0ce);
      local2_1_mbd11c73ca624b0ce.normal.rotate(arg0_mbd11c73ca624b0ce);
   }

   public boolean clear() {
      return this.poseStack.size() == 1;
   }

   public void pushPose() {
      this.poseStack.addLast(new PoseStack.Pose(this.poseStack.getLast()));
   }

   public void popPose() {
      this.poseStack.removeLast();
   }

   public void setIdentity() {
      PoseStack.Pose local1_1_m9fd261e192c49f71 = this.poseStack.getLast();
      local1_1_m9fd261e192c49f71.pose.identity();
      local1_1_m9fd261e192c49f71.normal.identity();
      local1_1_m9fd261e192c49f71.trustedNormals = true;
   }

   @OnlyIn(Dist.CLIENT)
   public static final class Pose {
      final Matrix4f pose;
      final Matrix3f normal;
      boolean trustedNormals = true;

      public Vector3f transformNormal(Vector3f arg0_md5606eba84f064d6, Vector3f arg1_md5606eba84f064d6) {
         return this.transformNormal(arg0_md5606eba84f064d6.x, arg0_md5606eba84f064d6.y, arg0_md5606eba84f064d6.z, arg1_md5606eba84f064d6);
      }

      public PoseStack.Pose copy() {
         return new PoseStack.Pose(this);
      }

      public Vector3f transformNormal(float arg0_m279e136f42b54ef9, float arg1_m279e136f42b54ef9, float arg2_m279e136f42b54ef9, Vector3f arg3_m279e136f42b54ef9) {
         Vector3f local5_1_m279e136f42b54ef9 = this.normal
            .transform(arg0_m279e136f42b54ef9, arg1_m279e136f42b54ef9, arg2_m279e136f42b54ef9, arg3_m279e136f42b54ef9);
         return this.trustedNormals ? local5_1_m279e136f42b54ef9 : local5_1_m279e136f42b54ef9.normalize();
      }

      void computeNormalMatrix() {
         this.normal.set(this.pose).invert().transpose();
         this.trustedNormals = false;
      }

      Pose(Matrix4f arg0_md36ed4204bb47f2f, Matrix3f arg1_md36ed4204bb47f2f) {
         this.pose = arg0_md36ed4204bb47f2f;
         this.normal = arg1_md36ed4204bb47f2f;
      }

      public Matrix3f normal() {
         return this.normal;
      }

      Pose(PoseStack.Pose arg0_m7393e99d997371d2) {
         this.pose = new Matrix4f(arg0_m7393e99d997371d2.pose);
         this.normal = new Matrix3f(arg0_m7393e99d997371d2.normal);
         this.trustedNormals = arg0_m7393e99d997371d2.trustedNormals;
      }

      public Matrix4f pose() {
         return this.pose;
      }
   }
}

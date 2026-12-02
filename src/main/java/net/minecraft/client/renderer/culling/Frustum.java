package net.minecraft.client.renderer.culling;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.FrustumIntersection;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@OnlyIn(Dist.CLIENT)
public class Frustum {
   public static final int OFFSET_STEP = 4;
   private final FrustumIntersection intersection = new FrustumIntersection();
   private final Matrix4f matrix = new Matrix4f();
   private Vector4f viewVector;
   private double camX;
   private double camY;
   private double camZ;

   public boolean isVisible(AABB arg0_mb1a9f00067cff7f3) {
      int local2_1_mb1a9f00067cff7f3 = this.cubeInFrustum(
         arg0_mb1a9f00067cff7f3.minX,
         arg0_mb1a9f00067cff7f3.minY,
         arg0_mb1a9f00067cff7f3.minZ,
         arg0_mb1a9f00067cff7f3.maxX,
         arg0_mb1a9f00067cff7f3.maxY,
         arg0_mb1a9f00067cff7f3.maxZ
      );
      return local2_1_mb1a9f00067cff7f3 == -2 || local2_1_mb1a9f00067cff7f3 == -1;
   }

   public double getCamZ() {
      return this.camZ;
   }

   private void calculateFrustum(Matrix4f arg0_mff923f1fda2bb34e, Matrix4f arg1_mff923f1fda2bb34e) {
      arg1_mff923f1fda2bb34e.mul(arg0_mff923f1fda2bb34e, this.matrix);
      this.intersection.set(this.matrix);
      this.viewVector = this.matrix.transformTranspose(new Vector4f(0.0F, 0.0F, 1.0F, 0.0F));
   }

   public Frustum offsetToFullyIncludeCameraCube(int arg0_mb5d406d944ed1291) {
      double local2_1_mb5d406d944ed1291 = Math.floor(this.camX / arg0_mb5d406d944ed1291) * arg0_mb5d406d944ed1291;
      double local4_2_mb5d406d944ed1291 = Math.floor(this.camY / arg0_mb5d406d944ed1291) * arg0_mb5d406d944ed1291;
      double local6_3_mb5d406d944ed1291 = Math.floor(this.camZ / arg0_mb5d406d944ed1291) * arg0_mb5d406d944ed1291;
      double local8_4_mb5d406d944ed1291 = Math.ceil(this.camX / arg0_mb5d406d944ed1291) * arg0_mb5d406d944ed1291;
      double local10_5_mb5d406d944ed1291 = Math.ceil(this.camY / arg0_mb5d406d944ed1291) * arg0_mb5d406d944ed1291;

      for (double local12_6_mb5d406d944ed1291 = Math.ceil(this.camZ / arg0_mb5d406d944ed1291) * arg0_mb5d406d944ed1291;
         this.intersection
               .intersectAab(
                  (float)(local2_1_mb5d406d944ed1291 - this.camX),
                  (float)(local4_2_mb5d406d944ed1291 - this.camY),
                  (float)(local6_3_mb5d406d944ed1291 - this.camZ),
                  (float)(local8_4_mb5d406d944ed1291 - this.camX),
                  (float)(local10_5_mb5d406d944ed1291 - this.camY),
                  (float)(local12_6_mb5d406d944ed1291 - this.camZ)
               )
            != -2;
         this.camZ = this.camZ - this.viewVector.z() * 4.0F
      ) {
         this.camX = this.camX - this.viewVector.x() * 4.0F;
         this.camY = this.camY - this.viewVector.y() * 4.0F;
      }

      return this;
   }

   public double getCamX() {
      return this.camX;
   }

   public void prepare(double arg0_mb93c8c54dee73a76, double arg1_mb93c8c54dee73a76, double arg2_mb93c8c54dee73a76) {
      this.camX = arg0_mb93c8c54dee73a76;
      this.camY = arg1_mb93c8c54dee73a76;
      this.camZ = arg2_mb93c8c54dee73a76;
   }

   public Frustum(Matrix4f arg0_m8bbdaae5ba1f0687, Matrix4f arg1_m8bbdaae5ba1f0687) {
      this.calculateFrustum(arg0_m8bbdaae5ba1f0687, arg1_m8bbdaae5ba1f0687);
   }

   private int cubeInFrustum(
      double arg0_made4b16ad94c945a,
      double arg1_made4b16ad94c945a,
      double arg2_made4b16ad94c945a,
      double arg3_made4b16ad94c945a,
      double arg4_made4b16ad94c945a,
      double arg5_made4b16ad94c945a
   ) {
      float local13_1_made4b16ad94c945a = (float)(arg0_made4b16ad94c945a - this.camX);
      float local14_2_made4b16ad94c945a = (float)(arg1_made4b16ad94c945a - this.camY);
      float local15_3_made4b16ad94c945a = (float)(arg2_made4b16ad94c945a - this.camZ);
      float local16_4_made4b16ad94c945a = (float)(arg3_made4b16ad94c945a - this.camX);
      float local17_5_made4b16ad94c945a = (float)(arg4_made4b16ad94c945a - this.camY);
      float local18_6_made4b16ad94c945a = (float)(arg5_made4b16ad94c945a - this.camZ);
      return this.intersection
         .intersectAab(
            local13_1_made4b16ad94c945a,
            local14_2_made4b16ad94c945a,
            local15_3_made4b16ad94c945a,
            local16_4_made4b16ad94c945a,
            local17_5_made4b16ad94c945a,
            local18_6_made4b16ad94c945a
         );
   }

   public Frustum(Frustum arg0_m4c9bdf372f171762) {
      this.intersection.set(arg0_m4c9bdf372f171762.matrix);
      this.matrix.set(arg0_m4c9bdf372f171762.matrix);
      this.camX = arg0_m4c9bdf372f171762.camX;
      this.camY = arg0_m4c9bdf372f171762.camY;
      this.camZ = arg0_m4c9bdf372f171762.camZ;
      this.viewVector = arg0_m4c9bdf372f171762.viewVector;
   }

   public Vector4f[] getFrustumPoints() {
      Vector4f[] local1_1_m077b1d0cf4f7acf5 = new Vector4f[]{
         new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F),
         new Vector4f(1.0F, -1.0F, -1.0F, 1.0F),
         new Vector4f(1.0F, 1.0F, -1.0F, 1.0F),
         new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F),
         new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F),
         new Vector4f(1.0F, -1.0F, 1.0F, 1.0F),
         new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
         new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F)
      };
      Matrix4f local2_2_m077b1d0cf4f7acf5 = this.matrix.invert(new Matrix4f());

      for (int local3_3_m077b1d0cf4f7acf5 = 0; local3_3_m077b1d0cf4f7acf5 < 8; local3_3_m077b1d0cf4f7acf5++) {
         local2_2_m077b1d0cf4f7acf5.transform(local1_1_m077b1d0cf4f7acf5[local3_3_m077b1d0cf4f7acf5]);
         local1_1_m077b1d0cf4f7acf5[local3_3_m077b1d0cf4f7acf5].div(local1_1_m077b1d0cf4f7acf5[local3_3_m077b1d0cf4f7acf5].w());
      }

      return local1_1_m077b1d0cf4f7acf5;
   }

   public int cubeInFrustum(BoundingBox arg0_mc7a33dbcc1c2065c) {
      return this.cubeInFrustum(
         arg0_mc7a33dbcc1c2065c.minX(),
         arg0_mc7a33dbcc1c2065c.minY(),
         arg0_mc7a33dbcc1c2065c.minZ(),
         arg0_mc7a33dbcc1c2065c.maxX() + 1,
         arg0_mc7a33dbcc1c2065c.maxY() + 1,
         arg0_mc7a33dbcc1c2065c.maxZ() + 1
      );
   }

   public double getCamY() {
      return this.camY;
   }
}

package com.mojang.math;

import org.joml.Math;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

public record GivensParameters(float sinHalf, float cosHalf) {
   public float cos() {
      return this.cosHalf * this.cosHalf - this.sinHalf * this.sinHalf;
   }

   public Matrix3f aroundX(Matrix3f arg0_m9a5fb6e22803680c) {
      arg0_m9a5fb6e22803680c.m01 = 0.0F;
      arg0_m9a5fb6e22803680c.m02 = 0.0F;
      arg0_m9a5fb6e22803680c.m10 = 0.0F;
      arg0_m9a5fb6e22803680c.m20 = 0.0F;
      float local2_1_m9a5fb6e22803680c = this.cos();
      float local3_2_m9a5fb6e22803680c = this.sin();
      arg0_m9a5fb6e22803680c.m11 = local2_1_m9a5fb6e22803680c;
      arg0_m9a5fb6e22803680c.m22 = local2_1_m9a5fb6e22803680c;
      arg0_m9a5fb6e22803680c.m12 = local3_2_m9a5fb6e22803680c;
      arg0_m9a5fb6e22803680c.m21 = -local3_2_m9a5fb6e22803680c;
      arg0_m9a5fb6e22803680c.m00 = 1.0F;
      return arg0_m9a5fb6e22803680c;
   }

   public Quaternionf aroundY(Quaternionf arg0_m9f6971699d1553ce) {
      return arg0_m9f6971699d1553ce.set(0.0F, this.sinHalf, 0.0F, this.cosHalf);
   }

   public Matrix3f aroundY(Matrix3f arg0_m0a0f18994e7c8c49) {
      arg0_m0a0f18994e7c8c49.m01 = 0.0F;
      arg0_m0a0f18994e7c8c49.m10 = 0.0F;
      arg0_m0a0f18994e7c8c49.m12 = 0.0F;
      arg0_m0a0f18994e7c8c49.m21 = 0.0F;
      float local2_1_m0a0f18994e7c8c49 = this.cos();
      float local3_2_m0a0f18994e7c8c49 = this.sin();
      arg0_m0a0f18994e7c8c49.m00 = local2_1_m0a0f18994e7c8c49;
      arg0_m0a0f18994e7c8c49.m22 = local2_1_m0a0f18994e7c8c49;
      arg0_m0a0f18994e7c8c49.m02 = -local3_2_m0a0f18994e7c8c49;
      arg0_m0a0f18994e7c8c49.m20 = local3_2_m0a0f18994e7c8c49;
      arg0_m0a0f18994e7c8c49.m11 = 1.0F;
      return arg0_m0a0f18994e7c8c49;
   }

   public static GivensParameters fromUnnormalized(float arg0_md669c7cede3ad977, float arg1_md669c7cede3ad977) {
      float local2_1_md669c7cede3ad977 = Math.invsqrt(arg0_md669c7cede3ad977 * arg0_md669c7cede3ad977 + arg1_md669c7cede3ad977 * arg1_md669c7cede3ad977);
      return new GivensParameters(local2_1_md669c7cede3ad977 * arg0_md669c7cede3ad977, local2_1_md669c7cede3ad977 * arg1_md669c7cede3ad977);
   }

   public Quaternionf aroundX(Quaternionf arg0_mb1257b99aed9c333) {
      return arg0_mb1257b99aed9c333.set(this.sinHalf, 0.0F, 0.0F, this.cosHalf);
   }

   public Matrix3f aroundZ(Matrix3f arg0_maa1e51ac6492995c) {
      arg0_maa1e51ac6492995c.m02 = 0.0F;
      arg0_maa1e51ac6492995c.m12 = 0.0F;
      arg0_maa1e51ac6492995c.m20 = 0.0F;
      arg0_maa1e51ac6492995c.m21 = 0.0F;
      float local2_1_maa1e51ac6492995c = this.cos();
      float local3_2_maa1e51ac6492995c = this.sin();
      arg0_maa1e51ac6492995c.m00 = local2_1_maa1e51ac6492995c;
      arg0_maa1e51ac6492995c.m11 = local2_1_maa1e51ac6492995c;
      arg0_maa1e51ac6492995c.m01 = local3_2_maa1e51ac6492995c;
      arg0_maa1e51ac6492995c.m10 = -local3_2_maa1e51ac6492995c;
      arg0_maa1e51ac6492995c.m22 = 1.0F;
      return arg0_maa1e51ac6492995c;
   }

   public float sin() {
      return 2.0F * this.sinHalf * this.cosHalf;
   }

   public static GivensParameters fromPositiveAngle(float arg0_maa1994a33d27e452) {
      float local1_1_maa1994a33d27e452 = Math.sin(arg0_maa1994a33d27e452 / 2.0F);
      float local2_2_maa1994a33d27e452 = Math.cosFromSin(local1_1_maa1994a33d27e452, arg0_maa1994a33d27e452 / 2.0F);
      return new GivensParameters(local1_1_maa1994a33d27e452, local2_2_maa1994a33d27e452);
   }

   public Quaternionf aroundZ(Quaternionf arg0_m9637a48e23487f8a) {
      return arg0_m9637a48e23487f8a.set(0.0F, 0.0F, this.sinHalf, this.cosHalf);
   }

   public GivensParameters inverse() {
      return new GivensParameters(-this.sinHalf, this.cosHalf);
   }
}

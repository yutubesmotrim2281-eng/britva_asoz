package com.mojang.math;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.util.ExtraCodecs;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import sg.MatrixUtil;

public final class Transformation {
   private final Matrix4f matrix;
   public static final Codec<Transformation> CODEC = RecordCodecBuilder.create(
      arg0_mdbbd52cbda27c5ca -> arg0_mdbbd52cbda27c5ca.group(
            ExtraCodecs.VECTOR3F.fieldOf("translation").forGetter(arg0_m23587f6a05cf63d6 -> arg0_m23587f6a05cf63d6.translation),
            ExtraCodecs.QUATERNIONF.fieldOf("left_rotation").forGetter(arg0_m39bc420b455a8551 -> arg0_m39bc420b455a8551.leftRotation),
            ExtraCodecs.VECTOR3F.fieldOf("scale").forGetter(arg0_mf8aeb5e27650f0e6 -> arg0_mf8aeb5e27650f0e6.scale),
            ExtraCodecs.QUATERNIONF.fieldOf("right_rotation").forGetter(arg0_me2baddad38680ed5 -> arg0_me2baddad38680ed5.rightRotation)
         )
         .apply(arg0_mdbbd52cbda27c5ca, Transformation::new)
   );
   public static final Codec<Transformation> EXTENDED_CODEC = Codec.withAlternative(
      CODEC, ExtraCodecs.MATRIX4F.xmap(Transformation::new, Transformation::getMatrix)
   );
   private boolean decomposed;
   @Nullable
   private Vector3f translation;
   @Nullable
   private Quaternionf leftRotation;
   @Nullable
   private Vector3f scale;
   @Nullable
   private Quaternionf rightRotation;
   private static final Transformation IDENTITY = Util.make(() -> {
      Transformation local0_0_m11316092a6d78fcb = new Transformation(new Matrix4f());
      local0_0_m11316092a6d78fcb.translation = new Vector3f();
      local0_0_m11316092a6d78fcb.leftRotation = new Quaternionf();
      local0_0_m11316092a6d78fcb.scale = new Vector3f(1.0F, 1.0F, 1.0F);
      local0_0_m11316092a6d78fcb.rightRotation = new Quaternionf();
      local0_0_m11316092a6d78fcb.decomposed = true;
      return local0_0_m11316092a6d78fcb;
   });

   public Quaternionf getRightRotation() {
      this.ensureDecomposed();
      return new Quaternionf(this.rightRotation);
   }

   @Override
   public boolean equals(Object arg0_m7454671ff1fa3c57) {
      if (this == arg0_m7454671ff1fa3c57) {
         return true;
      } else if (arg0_m7454671ff1fa3c57 != null && this.getClass() == arg0_m7454671ff1fa3c57.getClass()) {
         Transformation local2_2_m7454671ff1fa3c57 = (Transformation)arg0_m7454671ff1fa3c57;
         return Objects.equals(this.matrix, local2_2_m7454671ff1fa3c57.matrix);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.matrix);
   }

   public static Transformation identity() {
      return IDENTITY;
   }

   public Matrix4f getMatrix() {
      return new Matrix4f(this.matrix);
   }

   public Vector3f getScale() {
      this.ensureDecomposed();
      return new Vector3f(this.scale);
   }

   public Vector3f getTranslation() {
      this.ensureDecomposed();
      return new Vector3f(this.translation);
   }

   private void ensureDecomposed() {
      if (!this.decomposed) {
         float local1_1_m7a9548e1c70efb5b = 1.0F / this.matrix.m33();
         Triple<Quaternionf, Vector3f, Quaternionf> local2_2_m7a9548e1c70efb5b = sg.MatrixUtil.svdDecompose(new Matrix3f(this.matrix).scale(local1_1_m7a9548e1c70efb5b));
         this.translation = this.matrix.getTranslation(new Vector3f()).mul(local1_1_m7a9548e1c70efb5b);
         this.leftRotation = new Quaternionf(local2_2_m7a9548e1c70efb5b.getLeft());
         this.scale = new Vector3f(local2_2_m7a9548e1c70efb5b.getMiddle());
         this.rightRotation = new Quaternionf(local2_2_m7a9548e1c70efb5b.getRight());
         this.decomposed = true;
      }
   }

   public Transformation compose(Transformation arg0_m448ef2f449219756) {
      Matrix4f local2_1_m448ef2f449219756 = this.getMatrix();
      local2_1_m448ef2f449219756.mul(arg0_m448ef2f449219756.getMatrix());
      return new Transformation(local2_1_m448ef2f449219756);
   }

   public Quaternionf getLeftRotation() {
      this.ensureDecomposed();
      return new Quaternionf(this.leftRotation);
   }

   public Transformation(@Nullable Matrix4f arg0_mc06691271eb54a86) {
      if (arg0_mc06691271eb54a86 == null) {
         this.matrix = new Matrix4f();
      } else {
         this.matrix = arg0_mc06691271eb54a86;
      }
   }

   public Transformation slerp(Transformation arg0_m74b5c707f186ca6e, float arg1_m74b5c707f186ca6e) {
      Vector3f local3_1_m74b5c707f186ca6e = this.getTranslation();
      Quaternionf local4_2_m74b5c707f186ca6e = this.getLeftRotation();
      Vector3f local5_3_m74b5c707f186ca6e = this.getScale();
      Quaternionf local6_4_m74b5c707f186ca6e = this.getRightRotation();
      local3_1_m74b5c707f186ca6e.lerp(arg0_m74b5c707f186ca6e.getTranslation(), arg1_m74b5c707f186ca6e);
      local4_2_m74b5c707f186ca6e.slerp(arg0_m74b5c707f186ca6e.getLeftRotation(), arg1_m74b5c707f186ca6e);
      local5_3_m74b5c707f186ca6e.lerp(arg0_m74b5c707f186ca6e.getScale(), arg1_m74b5c707f186ca6e);
      local6_4_m74b5c707f186ca6e.slerp(arg0_m74b5c707f186ca6e.getRightRotation(), arg1_m74b5c707f186ca6e);
      return new Transformation(local3_1_m74b5c707f186ca6e, local4_2_m74b5c707f186ca6e, local5_3_m74b5c707f186ca6e, local6_4_m74b5c707f186ca6e);
   }

   @Nullable
   public Transformation inverse() {
      if (this == IDENTITY) {
         return this;
      }

      Matrix4f local1_2_m7718218f032616c6 = this.getMatrix().invert();
      return local1_2_m7718218f032616c6.isFinite() ? new Transformation(local1_2_m7718218f032616c6) : null;
   }

   public Transformation(
      @Nullable Vector3f arg0_m53a3b21390859cd6,
      @Nullable Quaternionf arg1_m53a3b21390859cd6,
      @Nullable Vector3f arg2_m53a3b21390859cd6,
      @Nullable Quaternionf arg3_m53a3b21390859cd6
   ) {
      this.matrix = compose(arg0_m53a3b21390859cd6, arg1_m53a3b21390859cd6, arg2_m53a3b21390859cd6, arg3_m53a3b21390859cd6);
      this.translation = arg0_m53a3b21390859cd6 != null ? arg0_m53a3b21390859cd6 : new Vector3f();
      this.leftRotation = arg1_m53a3b21390859cd6 != null ? arg1_m53a3b21390859cd6 : new Quaternionf();
      this.scale = arg2_m53a3b21390859cd6 != null ? arg2_m53a3b21390859cd6 : new Vector3f(1.0F, 1.0F, 1.0F);
      this.rightRotation = arg3_m53a3b21390859cd6 != null ? arg3_m53a3b21390859cd6 : new Quaternionf();
      this.decomposed = true;
   }

   private static Matrix4f compose(
      @Nullable Vector3f arg0_m1f9d86ac746bd277,
      @Nullable Quaternionf arg1_m1f9d86ac746bd277,
      @Nullable Vector3f arg2_m1f9d86ac746bd277,
      @Nullable Quaternionf arg3_m1f9d86ac746bd277
   ) {
      Matrix4f local4_1_m1f9d86ac746bd277 = new Matrix4f();
      if (arg0_m1f9d86ac746bd277 != null) {
         local4_1_m1f9d86ac746bd277.translation(arg0_m1f9d86ac746bd277);
      }

      if (arg1_m1f9d86ac746bd277 != null) {
         local4_1_m1f9d86ac746bd277.rotate(arg1_m1f9d86ac746bd277);
      }

      if (arg2_m1f9d86ac746bd277 != null) {
         local4_1_m1f9d86ac746bd277.scale(arg2_m1f9d86ac746bd277);
      }

      if (arg3_m1f9d86ac746bd277 != null) {
         local4_1_m1f9d86ac746bd277.rotate(arg3_m1f9d86ac746bd277);
      }

      return local4_1_m1f9d86ac746bd277;
   }
}

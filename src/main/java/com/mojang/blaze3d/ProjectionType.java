package com.mojang.blaze3d;

import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public enum ProjectionType {
   PERSPECTIVE(VertexSorting.DISTANCE_TO_ORIGIN, (arg0_m2f9a71c5ba1c02b8, arg1_m2f9a71c5ba1c02b8) -> arg0_m2f9a71c5ba1c02b8.scale(1.0F - arg1_m2f9a71c5ba1c02b8 / 4096.0F)),
   ORTHOGRAPHIC(
      VertexSorting.ORTHOGRAPHIC_Z, (arg0_m699f605773671129, arg1_m699f605773671129) -> arg0_m699f605773671129.translate(0.0F, 0.0F, arg1_m699f605773671129 / 512.0F)
   );

   private final VertexSorting vertexSorting;
   private final ProjectionType.LayeringTransform layeringTransform;

   ProjectionType(VertexSorting arg2_m024b9ba03607ee0c, ProjectionType.LayeringTransform arg3_m024b9ba03607ee0c) {
      this.vertexSorting = arg2_m024b9ba03607ee0c;
      this.layeringTransform = arg3_m024b9ba03607ee0c;
   }

   public VertexSorting vertexSorting() {
      return this.vertexSorting;
   }

   public void applyLayeringTransform(Matrix4f arg0_mdf7932fe58b48745, float arg1_mdf7932fe58b48745) {
      this.layeringTransform.apply(arg0_mdf7932fe58b48745, arg1_mdf7932fe58b48745);
   }

   @OnlyIn(Dist.CLIENT)
   @FunctionalInterface
   interface LayeringTransform {
      void apply(Matrix4f var1, float var2);
   }
}

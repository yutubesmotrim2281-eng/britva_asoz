package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public class SheetedDecalTextureGenerator implements VertexConsumer {
   private final VertexConsumer delegate;
   private final Matrix4f cameraInversePose;
   private final Matrix3f matrix3f;
   private final float textureScale;
   private final Vector3f worldPos = new Vector3f();
   private final Vector3f normal = new Vector3f();
   private float x;
   private float y;
   private float z;

   @Override
   public VertexConsumer setNormal(float arg0_m7e1636f9c63717bf, float arg1_m7e1636f9c63717bf, float arg2_m7e1636f9c63717bf) {
      this.delegate.setNormal(arg0_m7e1636f9c63717bf, arg1_m7e1636f9c63717bf, arg2_m7e1636f9c63717bf);
      Vector3f local4_1_m7e1636f9c63717bf = this.matrix3f.transform(arg0_m7e1636f9c63717bf, arg1_m7e1636f9c63717bf, arg2_m7e1636f9c63717bf, this.normal);
      Direction local5_2_m7e1636f9c63717bf = Direction.getApproximateNearest(
         local4_1_m7e1636f9c63717bf.x(), local4_1_m7e1636f9c63717bf.y(), local4_1_m7e1636f9c63717bf.z()
      );
      Vector3f local6_3_m7e1636f9c63717bf = this.cameraInversePose.transformPosition(this.x, this.y, this.z, this.worldPos);
      local6_3_m7e1636f9c63717bf.rotateY((float) Math.PI);
      local6_3_m7e1636f9c63717bf.rotateX((float) (-Math.PI / 2));
      local6_3_m7e1636f9c63717bf.rotate(local5_2_m7e1636f9c63717bf.getRotation());
      this.delegate.setUv(-local6_3_m7e1636f9c63717bf.x() * this.textureScale, -local6_3_m7e1636f9c63717bf.y() * this.textureScale);
      return this;
   }

   @Override
   public VertexConsumer setUv1(int arg0_m315f5fc44356b970, int arg1_m315f5fc44356b970) {
      this.delegate.setUv1(arg0_m315f5fc44356b970, arg1_m315f5fc44356b970);
      return this;
   }

   public SheetedDecalTextureGenerator(VertexConsumer arg0_md702a4c8d4b5f5f8, PoseStack.Pose arg1_md702a4c8d4b5f5f8, float arg2_md702a4c8d4b5f5f8) {
      this.delegate = arg0_md702a4c8d4b5f5f8;
      this.cameraInversePose = new Matrix4f(arg1_md702a4c8d4b5f5f8.pose()).invert();
      this.matrix3f = new Matrix3f(arg1_md702a4c8d4b5f5f8.normal()).invert();
      this.textureScale = arg2_md702a4c8d4b5f5f8;
   }

   @Override
   public VertexConsumer setUv2(int arg0_m7673b5ee1940df40, int arg1_m7673b5ee1940df40) {
      this.delegate.setUv2(arg0_m7673b5ee1940df40, arg1_m7673b5ee1940df40);
      return this;
   }

   @Override
   public VertexConsumer addVertex(float arg0_meeb5f6b9dccc4623, float arg1_meeb5f6b9dccc4623, float arg2_meeb5f6b9dccc4623) {
      this.x = arg0_meeb5f6b9dccc4623;
      this.y = arg1_meeb5f6b9dccc4623;
      this.z = arg2_meeb5f6b9dccc4623;
      this.delegate.addVertex(arg0_meeb5f6b9dccc4623, arg1_meeb5f6b9dccc4623, arg2_meeb5f6b9dccc4623);
      return this;
   }

   @Override
   public VertexConsumer setColor(int arg0_m5cebc1bd0e8ed7d5, int arg1_m5cebc1bd0e8ed7d5, int arg2_m5cebc1bd0e8ed7d5, int arg3_m5cebc1bd0e8ed7d5) {
      this.delegate.setColor(-1);
      return this;
   }

   @Override
   public VertexConsumer setUv(float arg0_m96261411e7ea7032, float arg1_m96261411e7ea7032) {
      return this;
   }
}

package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import javax.annotation.Nullable;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BufferUploader {
   @Nullable
   private static VertexBuffer lastImmediateBuffer;

   private static void bindImmediateBuffer(VertexBuffer buffer) {
      if (buffer != lastImmediateBuffer) {
         buffer.bind();
         lastImmediateBuffer = buffer;
      }
   }

   public static void reset() {
      if (lastImmediateBuffer != null) {
         invalidate();
         VertexBuffer.unbind();
      }
   }

   public static void invalidate() {
      lastImmediateBuffer = null;
   }

   private static VertexBuffer upload(MeshData mesh) {
      VertexBuffer buffer = bindImmediateBuffer(mesh.drawState().format());
      buffer.upload(mesh);
      return buffer;
   }

   public static void draw(MeshData mesh) {
      RenderSystem.assertOnRenderThread();
      VertexBuffer buffer = upload(mesh);
      buffer.draw();
   }

   public static void drawWithShader(MeshData mesh) {
      RenderSystem.assertOnRenderThread();
      VertexBuffer buffer = upload(mesh);
      buffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
   }

   private static VertexBuffer bindImmediateBuffer(VertexFormat format) {
      VertexBuffer buffer = format.getImmediateDrawVertexBuffer();
      bindImmediateBuffer(buffer);
      return buffer;
   }
}

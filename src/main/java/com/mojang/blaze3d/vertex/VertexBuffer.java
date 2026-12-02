package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
public class VertexBuffer implements AutoCloseable {
   private final BufferUsage usage;
   private final GpuBuffer vertexBuffer;
   @Nullable
   private GpuBuffer indexBuffer = null;
   private int arrayObjectId;
   @Nullable
   private VertexFormat format;
   @Nullable
   private RenderSystem.AutoStorageIndexBuffer sequentialIndices;
   private VertexFormat.IndexType indexType;
   private int indexCount;
   private VertexFormat.Mode mode;

   public void uploadIndexBuffer(ByteBufferBuilder.Result arg0_mba7b358928017e04) {
      ByteBufferBuilder.Result local2_1_mba7b358928017e04 = arg0_mba7b358928017e04;

      label48: {
         try {
            if (this.isInvalid()) {
               break label48;
            }

            RenderSystem.assertOnRenderThread();
            if (this.indexBuffer != null) {
               this.indexBuffer.close();
            }

            this.indexBuffer = new GpuBuffer(BufferType.INDICES, this.usage, arg0_mba7b358928017e04.byteBuffer());
            this.sequentialIndices = null;
         } catch (Throwable local3_7_mba7b358928017e04) {
            if (arg0_mba7b358928017e04 != null) {
               try {
                  local2_1_mba7b358928017e04.close();
               } catch (Throwable local4_11_mba7b358928017e04) {
                  local3_7_mba7b358928017e04.addSuppressed(local4_11_mba7b358928017e04);
               }
            }

            throw local3_7_mba7b358928017e04;
         }

         if (arg0_mba7b358928017e04 != null) {
            arg0_mba7b358928017e04.close();
         }

         return;
      }

      if (arg0_mba7b358928017e04 != null) {
         arg0_mba7b358928017e04.close();
      }
   }

   @Nullable
   private RenderSystem.AutoStorageIndexBuffer uploadIndexBuffer(MeshData.DrawState arg0_mc02ce347312bd8a2, @Nullable ByteBuffer arg1_mc02ce347312bd8a2) {
      if (arg1_mc02ce347312bd8a2 != null) {
         if (this.indexBuffer != null) {
            this.indexBuffer.close();
         }

         this.indexBuffer = new GpuBuffer(BufferType.INDICES, this.usage, arg1_mc02ce347312bd8a2);
         return null;
      } else {
         RenderSystem.AutoStorageIndexBuffer local3_3_mc02ce347312bd8a2 = RenderSystem.getSequentialBuffer(arg0_mc02ce347312bd8a2.mode());
         if (local3_3_mc02ce347312bd8a2 != this.sequentialIndices || !local3_3_mc02ce347312bd8a2.hasStorage(arg0_mc02ce347312bd8a2.indexCount())) {
            local3_3_mc02ce347312bd8a2.bind(arg0_mc02ce347312bd8a2.indexCount());
         }

         return local3_3_mc02ce347312bd8a2;
      }
   }

   private VertexFormat uploadVertexBuffer(MeshData.DrawState arg0_m7495bc72d75805b0, @Nullable ByteBuffer arg1_m7495bc72d75805b0) {
      boolean local3_1_m7495bc72d75805b0 = false;
      if (!arg0_m7495bc72d75805b0.format().equals(this.format)) {
         if (this.format != null) {
            this.format.clearBufferState();
         }

         this.vertexBuffer.bind();
         arg0_m7495bc72d75805b0.format().setupBufferState();
         local3_1_m7495bc72d75805b0 = true;
      }

      if (arg1_m7495bc72d75805b0 != null) {
         if (!local3_1_m7495bc72d75805b0) {
            this.vertexBuffer.bind();
         }

         this.vertexBuffer.resize(arg1_m7495bc72d75805b0.remaining());
         this.vertexBuffer.write(arg1_m7495bc72d75805b0, 0);
      }

      return arg0_m7495bc72d75805b0.format();
   }

   public void bind() {
      com.mojang.blaze3d.vertex.BufferUploader.invalidate();
      GlStateManager._glBindVertexArray(this.arrayObjectId);
   }

   @Override
   public void close() {
      this.vertexBuffer.close();
      if (this.indexBuffer != null) {
         this.indexBuffer.close();
         this.indexBuffer = null;
      }

      if (this.arrayObjectId >= 0) {
         RenderSystem.glDeleteVertexArrays(this.arrayObjectId);
         this.arrayObjectId = -1;
      }
   }

   public void drawWithShader(Matrix4f arg0_mdb165ba66adf832c, Matrix4f arg1_mdb165ba66adf832c, @Nullable CompiledShaderProgram arg2_mdb165ba66adf832c) {
      if (arg2_mdb165ba66adf832c != null) {
         RenderSystem.assertOnRenderThread();
         arg2_mdb165ba66adf832c.setDefaultUniforms(this.mode, arg0_mdb165ba66adf832c, arg1_mdb165ba66adf832c, Minecraft.getInstance().getWindow());
         arg2_mdb165ba66adf832c.apply();
         this.draw();
         arg2_mdb165ba66adf832c.clear();
      }
   }

   public static void unbind() {
      com.mojang.blaze3d.vertex.BufferUploader.invalidate();
      GlStateManager._glBindVertexArray(0);
   }

   private VertexFormat.IndexType getIndexType() {
      RenderSystem.AutoStorageIndexBuffer local1_1_m436026f3905b6674 = this.sequentialIndices;
      return local1_1_m436026f3905b6674 != null ? local1_1_m436026f3905b6674.type() : this.indexType;
   }

   public void upload(MeshData arg0_mfa7e2eb4c1e085d9) {
      MeshData local2_1_mfa7e2eb4c1e085d9 = arg0_mfa7e2eb4c1e085d9;

      label42: {
         try {
            if (this.isInvalid()) {
               break label42;
            }

            RenderSystem.assertOnRenderThread();
            MeshData.DrawState local3_4_mfa7e2eb4c1e085d9 = arg0_mfa7e2eb4c1e085d9.drawState();
            this.format = this.uploadVertexBuffer(local3_4_mfa7e2eb4c1e085d9, arg0_mfa7e2eb4c1e085d9.vertexBuffer());
            this.sequentialIndices = this.uploadIndexBuffer(local3_4_mfa7e2eb4c1e085d9, arg0_mfa7e2eb4c1e085d9.indexBuffer());
            this.indexCount = local3_4_mfa7e2eb4c1e085d9.indexCount();
            this.indexType = local3_4_mfa7e2eb4c1e085d9.indexType();
            this.mode = local3_4_mfa7e2eb4c1e085d9.mode();
         } catch (Throwable local3_7_mfa7e2eb4c1e085d9) {
            if (arg0_mfa7e2eb4c1e085d9 != null) {
               try {
                  local2_1_mfa7e2eb4c1e085d9.close();
               } catch (Throwable local4_11_mfa7e2eb4c1e085d9) {
                  local3_7_mfa7e2eb4c1e085d9.addSuppressed(local4_11_mfa7e2eb4c1e085d9);
               }
            }

            throw local3_7_mfa7e2eb4c1e085d9;
         }

         if (arg0_mfa7e2eb4c1e085d9 != null) {
            arg0_mfa7e2eb4c1e085d9.close();
         }

         return;
      }

      if (arg0_mfa7e2eb4c1e085d9 != null) {
         arg0_mfa7e2eb4c1e085d9.close();
      }
   }

   public void drawWithRenderType(RenderType arg0_m821fa15c39bd786e) {
      arg0_m821fa15c39bd786e.setupRenderState();
      this.bind();
      this.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
      unbind();
      arg0_m821fa15c39bd786e.clearRenderState();
   }

   public VertexFormat getFormat() {
      return this.format;
   }

   public static VertexBuffer uploadStatic(
      VertexFormat.Mode arg0_m1fd3f7b0daa2e426, VertexFormat arg1_m1fd3f7b0daa2e426, Consumer<VertexConsumer> arg2_m1fd3f7b0daa2e426
   ) {
      BufferBuilder local3_1_m1fd3f7b0daa2e426 = Tesselator.getInstance().begin(arg0_m1fd3f7b0daa2e426, arg1_m1fd3f7b0daa2e426);
      arg2_m1fd3f7b0daa2e426.accept(local3_1_m1fd3f7b0daa2e426);
      VertexBuffer local4_2_m1fd3f7b0daa2e426 = new VertexBuffer(BufferUsage.STATIC_WRITE);
      local4_2_m1fd3f7b0daa2e426.bind();
      local4_2_m1fd3f7b0daa2e426.upload(local3_1_m1fd3f7b0daa2e426.buildOrThrow());
      unbind();
      return local4_2_m1fd3f7b0daa2e426;
   }

   public boolean isInvalid() {
      return this.arrayObjectId == -1;
   }

   public void draw() {
      RenderSystem.drawElements(this.mode.asGLMode, this.indexCount, this.getIndexType().asGLType);
   }

   public VertexBuffer(BufferUsage arg0_m8cb5704380fb4f60) {
      this.usage = arg0_m8cb5704380fb4f60;
      RenderSystem.assertOnRenderThread();
      this.vertexBuffer = new GpuBuffer(BufferType.VERTICES, arg0_m8cb5704380fb4f60, 0);
      this.arrayObjectId = GlStateManager._glGenVertexArrays();
   }
}

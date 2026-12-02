package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;

@OnlyIn(Dist.CLIENT)
public class PostPass {
   private final String name;
   private final CompiledShaderProgram shader;
   private final ResourceLocation outputTargetId;
   private final List<PostChainConfig.Uniform> uniforms;
   private final List<PostPass.Input> inputs = new ArrayList<>();

   public PostPass(String var1, CompiledShaderProgram var2, ResourceLocation var3, List<PostChainConfig.Uniform> var4) {
      this.name = var1;
      this.shader = var2;
      this.outputTargetId = var3;
      this.uniforms = var4;
   }

   public void addToFrame(FrameGraphBuilder var1, Map<ResourceLocation, ResourceHandle<RenderTarget>> var2, Matrix4f var3) {
      FramePass var4 = var1.addPass(this.name);

      for (PostPass.Input var6 : this.inputs) {
         var6.addToPass(var4, var2);
      }

      com.mojang.blaze3d.resource.ResourceHandle<com.mojang.blaze3d.pipeline.RenderTarget> var7 = var2.computeIfPresent(this.outputTargetId, (var1x, var2x) -> var4.readsAndWrites(var2x));
      if (var7 == null) {
         throw new IllegalStateException("Missing handle for target " + this.outputTargetId);
      }

      var4.executes(() -> {
         RenderTarget var4x = (RenderTarget)var7.get();
         RenderSystem.viewport(0, 0, var4x.width, var4x.height);

         for (PostPass.Input var6x : this.inputs) {
            var6x.bindTo(this.shader, var2);
         }

         this.shader.safeGetUniform("OutSize").set((float)var4x.width, (float)var4x.height);

         for (PostChainConfig.Uniform var10 : this.uniforms) {
            Uniform var7x = this.shader.getUniform(var10.name());
            if (var7x != null) {
               var7x.setFromConfig(var10.values(), var10.values().size());
            }
         }

         var4x.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         var4x.clear();
         var4x.bindWrite(false);
         RenderSystem.depthFunc(519);
         RenderSystem.setShader(this.shader);
         RenderSystem.backupProjectionMatrix();
         RenderSystem.setProjectionMatrix(var3, ProjectionType.ORTHOGRAPHIC);
         BufferBuilder var9 = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION);
         var9.addVertex(0.0F, 0.0F, 500.0F);
         var9.addVertex(var4x.width, 0.0F, 500.0F);
         var9.addVertex(var4x.width, var4x.height, 500.0F);
         var9.addVertex(0.0F, var4x.height, 500.0F);
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(var9.buildOrThrow());
         RenderSystem.depthFunc(515);
         RenderSystem.restoreProjectionMatrix();
         var4x.unbindWrite();

         for (PostPass.Input var12 : this.inputs) {
            var12.cleanup(var2);
         }

         this.restoreDefaultUniforms();
      });
   }

   public CompiledShaderProgram getShader() {
      return this.shader;
   }

   public void addInput(PostPass.Input var1) {
      this.inputs.add(var1);
   }

   private void restoreDefaultUniforms() {
      for (PostChainConfig.Uniform var2 : this.uniforms) {
         String var3 = var2.name();
         Uniform var4 = this.shader.getUniform(var3);
         ShaderProgramConfig.Uniform var5 = this.shader.getUniformConfig(var3);
         if (var4 != null && var5 != null && !var2.values().equals(var5.values())) {
            var4.setFromConfig(var5);
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public interface Input {
      void bindTo(CompiledShaderProgram var1, Map<ResourceLocation, ResourceHandle<RenderTarget>> var2);

      void addToPass(FramePass var1, Map<ResourceLocation, ResourceHandle<RenderTarget>> var2);

      default void cleanup(Map<ResourceLocation, ResourceHandle<RenderTarget>> var1) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record TargetInput(String samplerName, ResourceLocation targetId, boolean depthBuffer, boolean bilinear) implements PostPass.Input {
      @Override
      public void addToPass(FramePass arg0_m775d44959544c674, Map<ResourceLocation, ResourceHandle<RenderTarget>> arg1_m775d44959544c674) {
         arg0_m775d44959544c674.reads(this.getHandle(arg1_m775d44959544c674));
      }

      private ResourceHandle<RenderTarget> getHandle(Map<ResourceLocation, ResourceHandle<RenderTarget>> arg0_m78bae5363d165083) {
         ResourceHandle<RenderTarget> local2_1_m78bae5363d165083 = arg0_m78bae5363d165083.get(this.targetId);
         if (local2_1_m78bae5363d165083 == null) {
            throw new IllegalStateException("Missing handle for target " + this.targetId);
         } else {
            return local2_1_m78bae5363d165083;
         }
      }

      @Override
      public void cleanup(Map<ResourceLocation, ResourceHandle<RenderTarget>> arg0_m61c8da746e34cdb5) {
         if (this.bilinear) {
            this.getHandle(arg0_m61c8da746e34cdb5).get().setFilterMode(9728);
         }
      }

      @Override
      public void bindTo(CompiledShaderProgram arg0_m9bfbc20e84fdfb1d, Map<ResourceLocation, ResourceHandle<RenderTarget>> arg1_m9bfbc20e84fdfb1d) {
         ResourceHandle<RenderTarget> local3_1_m9bfbc20e84fdfb1d = this.getHandle(arg1_m9bfbc20e84fdfb1d);
         RenderTarget local4_2_m9bfbc20e84fdfb1d = local3_1_m9bfbc20e84fdfb1d.get();
         local4_2_m9bfbc20e84fdfb1d.setFilterMode(this.bilinear ? 9729 : 9728);
         arg0_m9bfbc20e84fdfb1d.bindSampler(
            this.samplerName + "Sampler", this.depthBuffer ? local4_2_m9bfbc20e84fdfb1d.getDepthTextureId() : local4_2_m9bfbc20e84fdfb1d.getColorTextureId()
         );
         arg0_m9bfbc20e84fdfb1d.safeGetUniform(this.samplerName + "Size").set((float)local4_2_m9bfbc20e84fdfb1d.width, (float)local4_2_m9bfbc20e84fdfb1d.height);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public record TextureInput(String samplerName, AbstractTexture texture, int width, int height) implements PostPass.Input {
      @Override
      public void bindTo(CompiledShaderProgram arg0_mcf5b9f8f07f48b13, Map<ResourceLocation, ResourceHandle<RenderTarget>> arg1_mcf5b9f8f07f48b13) {
         arg0_mcf5b9f8f07f48b13.bindSampler(this.samplerName + "Sampler", this.texture.getId());
         arg0_mcf5b9f8f07f48b13.safeGetUniform(this.samplerName + "Size").set((float)this.width, (float)this.height);
      }

      @Override
      public void addToPass(FramePass arg0_m4c5977fcd96c6283, Map<ResourceLocation, ResourceHandle<RenderTarget>> arg1_m4c5977fcd96c6283) {
      }
   }
}

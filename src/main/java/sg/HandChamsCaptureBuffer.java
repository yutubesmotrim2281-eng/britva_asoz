package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class HandChamsCaptureBuffer {
   private static final int 西2 = 5;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget captureTarget;
   private static sg.HandChamsCaptureBuffer.MaterialBufferSource bufferSource;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget halfSizeTarget;
   private static final float MIN_EFFECT_ALPHA = 0.004F;
   private static final float QUAD_LEFT_BOTTOM_X = -1.0F;
   private static final float QUAD_BOTTOM_LEFT_Y = -1.0F;
   private static final float QUAD_LEFT_TOP_X = -1.0F;
   private static final float QUAD_BOTTOM_RIGHT_Y = -1.0F;
   private static final float DOWNSAMPLE_RADIUS_THRESHOLD = 12.0F;
   private static final int GL_READ_FRAMEBUFFER = 36008;
   private static final int GL_DRAW_FRAMEBUFFER = 36009;
   private static final int GL_FRAMEBUFFER = 36160;
   private static final float MIN_BLUR_RADIUS = 0.01F;
   private static final float DOWNSAMPLED_RADIUS_PER_PASS = 34.0F;
   private static final float FULL_SIZE_RADIUS_PER_PASS = 5.0F;

   public static boolean isActive() {
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      return settings.handChamsEnabled && Mth.clamp(settings.handChamsDensity, 0.0F, 1.0F) > MIN_EFFECT_ALPHA;
   }

   public static MultiBufferSource wrapBufferSource(MultiBufferSource delegate) {
      if (bufferSource == null) {
         bufferSource = new sg.HandChamsCaptureBuffer.MaterialBufferSource();
      }

      bufferSource.delegate = delegate;
      return bufferSource;
   }

   private static void downsample(int sourceTexture, com.mojang.blaze3d.pipeline.TextureTarget target) {
      target.bindWrite(true);
      RenderSystem.disableBlend();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.setShaderTexture(0, sourceTexture);
      sg.HandTrailShaders.bindBlit();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(QUAD_LEFT_BOTTOM_X, QUAD_BOTTOM_LEFT_Y, 0.0F).setUv(0.0F, 0.0F).setColor(-1);
      buffer.addVertex(QUAD_LEFT_TOP_X, 1.0F, 0.0F).setUv(0.0F, 1.0F).setColor(-1);
      buffer.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F).setColor(-1);
      buffer.addVertex(1.0F, QUAD_BOTTOM_RIGHT_Y, 0.0F).setUv(1.0F, 0.0F).setColor(-1);
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }

      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
   }

   public static void captureAndConfigure() {
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      int width = mainTarget.width;
      int height = mainTarget.height;
      sg.RenderEffectSettings settings = sg.RenderEffectSettings.get();
      sg.HandChamsMaterial material = settings.handChamsMaterial;
      float alpha = Mth.clamp(settings.handChamsDensity, 0.0F, 1.0F);
      float blurRadius = material.getBlurRadius() * Math.max(0.0F, settings.handChamsBlur);
      int downsampleFactor = blurRadius >= DOWNSAMPLE_RADIUS_THRESHOLD && !sg.HandTrailShaders.hasCompileFailure() ? 4 : 1;
      int captureWidth = Math.max(1, width / downsampleFactor);
      int captureHeight = Math.max(1, height / downsampleFactor);
      if (captureTarget == null || captureTarget.width != captureWidth || captureTarget.height != captureHeight) {
         if (captureTarget != null) {
            captureTarget.destroyBuffers();
         }

         captureTarget = new com.mojang.blaze3d.pipeline.TextureTarget(captureWidth, captureHeight, false);
         captureTarget.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
         captureTarget.setFilterMode(9729);
      }

      if (downsampleFactor > 1) {
         if (halfSizeTarget == null || halfSizeTarget.width != Math.max(1, width / 2) || halfSizeTarget.height != Math.max(1, height / 2)) {
            if (halfSizeTarget != null) {
               halfSizeTarget.destroyBuffers();
            }

            halfSizeTarget = new com.mojang.blaze3d.pipeline.TextureTarget(Math.max(1, width / 2), Math.max(1, height / 2), false);
            halfSizeTarget.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
            halfSizeTarget.setFilterMode(9729);
         }

         downsample(mainTarget.getColorTextureId(), halfSizeTarget);
         downsample(halfSizeTarget.getColorTextureId(), captureTarget);
         mainTarget.bindWrite(true);
      } else {
         if (halfSizeTarget != null) {
            halfSizeTarget.destroyBuffers();
            halfSizeTarget = null;
         }

         GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, mainTarget.frameBufferId);
         GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, captureTarget.frameBufferId);
         GlStateManager._glBlitFrameBuffer(
            0, 0, width, height, 0, 0, captureWidth, captureHeight, 16384, 9728
         );
         GlStateManager._glBindFramebuffer(GL_FRAMEBUFFER, mainTarget.frameBufferId);
      }

      float blurPasses = blurRadius <= MIN_BLUR_RADIUS
         ? 0.0F
         : (
            downsampleFactor > 1
               ? Mth.clamp(Math.round(blurRadius / DOWNSAMPLED_RADIUS_PER_PASS) + 1, 1, 3)
               : Mth.clamp(Math.round(blurRadius / FULL_SIZE_RADIUS_PER_PASS), 1, 5)
         );
      sg.HandChamsShader.configure(
         settings.handChamsColor,
         material.getTextureTintStrength() * alpha,
         material.getBackgroundTintStrength(),
         blurRadius,
         blurPasses,
         material.getRefractionPixels(),
         captureTarget.getColorTextureId()
      );
   }

   private static final class MaterialBufferSource implements MultiBufferSource {
      private MultiBufferSource delegate;

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         ResourceLocation texture = renderType.britvaTexture();
         return this.delegate
            .getBuffer(
               texture != null && renderType.format() == com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY
                  ? RenderType.handChams(texture)
                  : renderType
            );
      }
   }
}

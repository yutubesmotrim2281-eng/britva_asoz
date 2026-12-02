package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class IceHandRenderCoordinator {
   private static final float в1 = 34.0F;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget sceneTexture;
   private static sg.IceHandRenderCoordinator.Source bufferSource;
   private static final float MIN_VISIBLE_ALPHA = 0.004F;
   private static final int READ_FRAMEBUFFER = 36008;
   private static final int DRAW_FRAMEBUFFER = 36009;
   private static final int FRAMEBUFFER = 36160;
   private static final float HAND_TEXTURE_SCALE = 34.0F;
   private static final float MIN_PATTERN_SCALE = 0.1F;
   private static final float MIN_CRYSTAL_SCALE = 0.5F;

   public static void prepare() {
      RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
      int width = mainTarget.width;
      int height = mainTarget.height;
      if (sceneTexture == null || sceneTexture.width != width || sceneTexture.height != height) {
         if (sceneTexture != null) {
            sceneTexture.destroyBuffers();
         }

         sceneTexture = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
         sceneTexture.setClearColor(0.0F, 0.0F, 0.0F, 1.0F);
      }

      GlStateManager._glBindFramebuffer(READ_FRAMEBUFFER, mainTarget.frameBufferId);
      GlStateManager._glBindFramebuffer(DRAW_FRAMEBUFFER, sceneTexture.frameBufferId);
      GlStateManager._glBlitFrameBuffer(
         0, 0, width, height, 0, 0, width, height, 16384, 9728
      );
      GlStateManager._glBindFramebuffer(FRAMEBUFFER, mainTarget.frameBufferId);
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      float opacity = Mth.clamp(settings.iceHandsDensity, 0.0F, 1.0F);
      sg.IceHandShader.setChams(settings.iceHandsColor, opacity, 1.0F, 0.0F, 0.0F, HAND_TEXTURE_SCALE, sceneTexture.getColorTextureId());
      sg.IceHandShader.setIce(
         opacity,
         Mth.clamp(settings.iceHandsDepth, 0.0F, 2.0F),
         Math.max(0.0F, settings.iceHandsDistortion) * Math.max(0.0F, settings.iceHandsDistortionMultiplier),
         Math.max(0.0F, settings.iceHandsRim),
         Mth.clamp(settings.iceHandsTransmission, 0.0F, 1.0F),
         Mth.clamp(settings.iceHandsBlueTint, 0.0F, 1.0F),
         Math.max(0.0F, settings.iceHandsHighlight),
         sg.IceHandSceneTextures.getTextureId(settings.iceHandsImage)
      );
      sg.IceHandShader.setImageFrame(
         sg.IceHandSceneTextures.getAspect(settings.iceHandsImage),
         Math.max(MIN_PATTERN_SCALE, settings.iceHandsImageZoom),
         settings.iceHandsImageOffsetX,
         settings.iceHandsImageOffsetY
      );
      sg.IceHandShader.setLighting(
         Mth.clamp(settings.iceHandsTextureShadow, 0.0F, 1.0F),
         Mth.clamp(settings.iceHandsTopLight, 0.0F, 1.0F),
         Math.max(0.0F, settings.iceHandsEdge)
      );
      sg.IceHandShader.setGlass(
         Math.max(0.0F, settings.iceHandsFacets),
         Math.max(0.0F, settings.iceHandsChromaticity),
         Mth.clamp(settings.iceHandsFrost, 0.0F, 1.0F),
         Math.max(0.0F, settings.iceHandsLightBand)
      );
      sg.IceHandShader.setCrystal(
         Math.max(MIN_CRYSTAL_SCALE, settings.iceHandsCrystalCells), Math.max(0.0F, settings.iceHandsCrystalBend), Math.max(0.0F, settings.iceHandsCrystalThickness)
      );
   }

   public static void release() {
      if (sceneTexture != null) {
         sceneTexture.destroyBuffers();
         sceneTexture = null;
      }
   }

   public static MultiBufferSource wrap(MultiBufferSource delegate) {
      if (bufferSource == null) {
         bufferSource = new sg.IceHandRenderCoordinator.Source();
      }

      bufferSource.delegate = delegate;
      return bufferSource;
   }

   public static boolean isActive() {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      return settings.iceHandsEnabled && Mth.clamp(settings.iceHandsDensity, 0.0F, 1.0F) > MIN_VISIBLE_ALPHA;
   }

   private static final class Source implements MultiBufferSource {
      private MultiBufferSource delegate;

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         ResourceLocation texture = renderType.britvaTexture();
         return this.delegate
            .getBuffer(
               texture != null && renderType.format() == com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY
                  ? RenderType.handIce(texture)
                  : renderType
            );
      }
   }
}

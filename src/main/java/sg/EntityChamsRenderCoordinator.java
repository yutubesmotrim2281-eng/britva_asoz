package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

public final class EntityChamsRenderCoordinator {
   private static sg.EntityChamsRenderCoordinator.Source bufferSource;
   @Nullable
   private static com.mojang.blaze3d.pipeline.TextureTarget sceneTexture;
   private static final int READ_FRAMEBUFFER = 36008;
   private static final int DRAW_FRAMEBUFFER = 36009;
   private static final int FRAMEBUFFER = 36160;
   private static final float MIN_EDGE_INTENSITY = 0.01F;
   private static final float EDGE_SAMPLE_FACTOR = 5.0F;

   public static void release() {
      if (sceneTexture != null) {
         sceneTexture.destroyBuffers();
         sceneTexture = null;
      }
   }

   public static boolean isOtherPlayer(EntityRenderState renderState, int localPlayerId) {
      return renderState instanceof PlayerRenderState && renderState.britvaId != localPlayerId;
   }

   public static boolean isPlayerChamsEnabled() {
      return sg.RenderEffectSettingsSnapshot.get().chamsPlayers;
   }

   public static boolean isStorageChamsEnabled() {
      return sg.RenderEffectSettingsSnapshot.get().chamsChests;
   }

   public static void prepare() {
      sg.RenderEffectSettingsSnapshot settings = sg.RenderEffectSettingsSnapshot.refreshAndGet();
      if (settings.chamsPlayers || settings.chamsChests) {
         sg.EntityChamsMaterial material = settings.chamsMaterial;
         int sceneTextureId = 0;
         if (material.usesCustomShader()) {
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
            sceneTextureId = sceneTexture.getColorTextureId();
         }

         float edgeIntensity = material.getBlurRadius();
         float edgeSamples = edgeIntensity <= MIN_EDGE_INTENSITY ? 0.0F : Mth.clamp(Math.round(edgeIntensity / EDGE_SAMPLE_FACTOR), 1, 5);
         sg.EntityChamsShader.configure(
            settings.chamsColor,
            material.getTextureTintStrength(),
            material.getBackgroundTintStrength(),
            edgeIntensity,
            edgeSamples,
            material.getRefractionPixels(),
            sceneTextureId
         );
      }
   }

   public static boolean isStorageTarget(BlockEntity blockEntity) {
      return blockEntity instanceof ChestBlockEntity
         || blockEntity instanceof EnderChestBlockEntity
         || blockEntity instanceof BarrelBlockEntity
         || blockEntity instanceof ShulkerBoxBlockEntity
         || blockEntity instanceof SpawnerBlockEntity;
   }

   public static MultiBufferSource wrap(MultiBufferSource delegate) {
      if (bufferSource == null) {
         bufferSource = new sg.EntityChamsRenderCoordinator.Source();
      }

      bufferSource.delegate = delegate;
      return bufferSource;
   }

   private static final class Source implements MultiBufferSource {
      private MultiBufferSource delegate;

      @Override
      public VertexConsumer getBuffer(RenderType renderType) {
         ResourceLocation texture = renderType.britvaTexture();
         return texture != null && renderType.format() == com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY
            ? this.delegate.getBuffer(RenderType.britvaChams(texture))
            : this.delegate.getBuffer(renderType);
      }
   }
}

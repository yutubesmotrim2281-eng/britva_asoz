package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

public final class HandSilhouetteCapture {
   public static final int MASK_SIZE = 128;
   private static com.mojang.blaze3d.pipeline.TextureTarget beforeHandsTarget;
   private static com.mojang.blaze3d.pipeline.TextureTarget afterHandsTarget;
   private static com.mojang.blaze3d.pipeline.TextureTarget silhouetteTarget;
   private static int captureWidth;
   private static int captureHeight;
   private static boolean captureStarted;
   private static int pixelPackBuffer;
   private static boolean readbackPending;
   private static long lastActiveNanos;
   private static final long IDLE_RELEASE_NANOS = 2000000000L;
   private static final int READBACK_BIND_TARGET = 35051;
   private static final int READBACK_MAP_TARGET = 35051;
   private static final int READBACK_MAP_ACCESS = 35000;
   private static final int READBACK_UNMAP_TARGET = 35051;
   private static final int READBACK_UNBIND_TARGET = 35051;
   private static final int PIXEL_READ_BIND_TARGET = 35051;
   private static final int PIXEL_READ_STORAGE_TARGET = 35051;
   private static final long READBACK_BYTE_SIZE = 65536L;
   private static final int READBACK_STORAGE_USAGE = 35041;
   private static final int PIXEL_READ_FRAMEBUFFER_TARGET = 36008;
   private static final int PIXEL_READ_UNBIND_TARGET = 35051;
   private static final float QUAD_BOTTOM_LEFT_X = -1.0F;
   private static final float QUAD_BOTTOM_LEFT_Y = -1.0F;
   private static final float QUAD_BOTTOM_RIGHT_Y = -1.0F;
   private static final float QUAD_TOP_LEFT_X = -1.0F;

   public static void beginCapture() {
      Minecraft minecraft = Minecraft.getInstance();
      RenderTarget mainTarget = minecraft.getMainRenderTarget();
      ensureTargets(mainTarget.width, mainTarget.height);
      beginPostProcessState();
      blitTexture(mainTarget.getColorTextureId(), beforeHandsTarget);
      restoreRenderState();
      captureStarted = true;
      mainTarget.bindWrite(true);
   }

   public static boolean isCaptureEnabled() {
      return sg.HandTrailShaders.hasCompileFailure() ? false : sg.HandPoseEditorRenderer.needsSilhouetteCapture();
   }

   private static void blitTexture(int textureId, com.mojang.blaze3d.pipeline.TextureTarget destination) {
      destination.bindWrite(true);
      RenderSystem.disableBlend();
      RenderSystem.setShaderTexture(0, textureId);
      sg.HandTrailShaders.bindBlit();
      drawFullscreenQuad(0.0F, 0.0F, 1.0F, 1.0F);
   }

   public static void release() {
      if (beforeHandsTarget != null) {
         beforeHandsTarget.destroyBuffers();
      }

      if (afterHandsTarget != null) {
         afterHandsTarget.destroyBuffers();
      }

      if (silhouetteTarget != null) {
         silhouetteTarget.destroyBuffers();
      }

      if (pixelPackBuffer != 0) {
         GL15.glDeleteBuffers(pixelPackBuffer);
         pixelPackBuffer = 0;
      }

      readbackPending = false;
      beforeHandsTarget = null;
      afterHandsTarget = null;
      silhouetteTarget = null;
      captureWidth = 0;
      captureHeight = 0;
      captureStarted = false;
   }

   private static void beginPostProcessState() {
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.disableBlend();
   }

   private static com.mojang.blaze3d.pipeline.TextureTarget createTarget(int width, int height, int filterMode) {
      com.mojang.blaze3d.pipeline.TextureTarget target = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
      target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      target.setFilterMode(filterMode);
      return target;
   }

   private static void ensureTargets(int width, int height) {
      if (beforeHandsTarget == null || captureWidth != width || captureHeight != height) {
         release();
         beforeHandsTarget = createTarget(width, height, 9728);
         afterHandsTarget = createTarget(width, height, 9728);
         silhouetteTarget = createTarget(128, 128, 9728);
         captureWidth = width;
         captureHeight = height;
      }
   }

   public static void updateIdleCleanup(boolean enabled, long nowNanos) {
      if (enabled) {
         lastActiveNanos = nowNanos;
      } else if (beforeHandsTarget != null && lastActiveNanos != 0L && nowNanos - lastActiveNanos >= IDLE_RELEASE_NANOS) {
         lastActiveNanos = 0L;
         release();
      }
   }

   private static void restoreRenderState() {
      RenderSystem.enableDepthTest();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
   }

   private HandSilhouetteCapture() {
   }

   private static void drawFullscreenQuad(float minU, float minV, float maxU, float maxV) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(QUAD_BOTTOM_LEFT_X, QUAD_BOTTOM_LEFT_Y, 0.0F).setUv(minU, minV).setColor(-1);
      buffer.addVertex(1.0F, QUAD_BOTTOM_RIGHT_Y, 0.0F).setUv(maxU, minV).setColor(-1);
      buffer.addVertex(1.0F, 1.0F, 0.0F).setUv(maxU, maxV).setColor(-1);
      buffer.addVertex(QUAD_TOP_LEFT_X, 1.0F, 0.0F).setUv(minU, maxV).setColor(-1);
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
   }

   public static long[] readSilhouette(float minX, float minY, float maxX, float maxY) {
      if (silhouetteTarget != null && captureWidth > 0 && captureHeight > 0) {
         if (!(maxX - minX < 1.0F) && !(maxY - minY < 1.0F)) {
            Window window = Minecraft.getInstance().getWindow();
            float pixelScaleX = (float)captureWidth / Math.max(1, window.getScreenWidth());
            float pixelScaleY = (float)captureHeight / Math.max(1, window.getScreenHeight());
            minX *= pixelScaleX;
            maxX *= pixelScaleX;
            minY *= pixelScaleY;
            maxY *= pixelScaleY;
            float minU = minX / captureWidth;
            float maxU = maxX / captureWidth;
            float maxV = 1.0F - minY / captureHeight;
            float minV = 1.0F - maxY / captureHeight;
            silhouetteTarget.bindWrite(true);
            RenderSystem.disableBlend();
            RenderSystem.setShaderTexture(0, beforeHandsTarget.getColorTextureId());
            RenderSystem.setShaderTexture(1, afterHandsTarget.getColorTextureId());
            sg.HandTrailShaders.bindSilhouette();
            drawFullscreenQuad(minU, minV, maxU, maxV);
            if (pixelPackBuffer == 0) {
               pixelPackBuffer = GL15.glGenBuffers();
            }

            long[] previousMask = null;
            if (readbackPending) {
               GL15.glBindBuffer(READBACK_BIND_TARGET, pixelPackBuffer);
               ByteBuffer pixelBytes = GL15.glMapBuffer(READBACK_MAP_TARGET, READBACK_MAP_ACCESS);
               if (pixelBytes != null) {
                  previousMask = new long[256];
                  int setPixelCount = 0;

                  for (int sourceRow = 0; sourceRow < 128; sourceRow++) {
                     int maskRow = 127 - sourceRow;

                     for (int column = 0; column < 128; column++) {
                        if ((pixelBytes.get((sourceRow * 128 + column) * 4) & 255) >= 26) {
                           int bitIndex = maskRow * 128 + column;
                           previousMask[bitIndex >> 6] = previousMask[bitIndex >> 6]
                              | 1L << (bitIndex & 63);
                           setPixelCount++;
                        }
                     }
                  }

                  GL15.glUnmapBuffer(READBACK_UNMAP_TARGET);
                  if (setPixelCount < 8) {
                     previousMask = null;
                  }
               }

               GL15.glBindBuffer(READBACK_UNBIND_TARGET, 0);
            }

            GL15.glBindBuffer(PIXEL_READ_BIND_TARGET, pixelPackBuffer);
            GL15.glBufferData(PIXEL_READ_STORAGE_TARGET, READBACK_BYTE_SIZE, READBACK_STORAGE_USAGE);
            GlStateManager._glBindFramebuffer(PIXEL_READ_FRAMEBUFFER_TARGET, silhouetteTarget.frameBufferId);
            GL11.glReadPixels(0, 0, 128, 128, 6408, 5121, 0L);
            GL15.glBindBuffer(PIXEL_READ_UNBIND_TARGET, 0);
            readbackPending = true;
            return previousMask;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static void finishCapture() {
      if (captureStarted) {
         captureStarted = false;
         Minecraft minecraft = Minecraft.getInstance();
         RenderTarget mainTarget = minecraft.getMainRenderTarget();
         if (mainTarget.width == captureWidth && mainTarget.height == captureHeight) {
            beginPostProcessState();
            blitTexture(mainTarget.getColorTextureId(), afterHandsTarget);
            sg.HandPoseEditorRenderer.updateSilhouettes();
            restoreRenderState();
            mainTarget.bindWrite(true);
         }
      }
   }
}

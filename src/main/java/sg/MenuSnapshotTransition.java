package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.util.Mth;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryUtil;

public final class MenuSnapshotTransition {
   private static final long DURATION_MILLIS = 520L;
   private static final int QUAD_VERTEX_COUNT = 4;
   private static final int QUAD_VERTEX_STRIDE = 24;
   private static final float[] QUAD_POSITIONS = new float[]{
      sg.MenuSnapshotTransition.QUAD_LEFT_BOTTOM_X, sg.MenuSnapshotTransition.QUAD_BOTTOM_LEFT_Y, 1.0F, sg.MenuSnapshotTransition.QUAD_LEFT_TOP_X, sg.MenuSnapshotTransition.QUAD_BOTTOM_RIGHT_Y, 1.0F, 1.0F, 1.0F
   };
   private static sg.UiShaderProgram shader;
   private static ByteBuffer quadBuffer;
   private static int vao;
   private static int vbo;
   private static com.mojang.blaze3d.pipeline.TextureTarget backgroundTarget;
   private static com.mojang.blaze3d.pipeline.TextureTarget previousScreenTarget;
   private static boolean backgroundCaptured;
   private static boolean previousCaptured;
   private static Screen previousScreen;
   private static long startedAtMillis;
   private static boolean active;
   private static boolean renderingPreviousScreen;
   private static float originX = sg.MenuSnapshotTransition.DEFAULT_ORIGIN_X;
   private static float originY = sg.MenuSnapshotTransition.DEFAULT_ORIGIN_Y;
   private static float seed;
   private static final long SEED_TIME_PERIOD = 10000L;
   private static final float SEED_TIME_SCALE = 0.013F;
   private static final float CONTENT_DURATION_MILLIS = 520.0F;
   private static final float CONTENT_REVEAL_START = 0.06F;
   private static final float CONTENT_REVEAL_RANGE = 0.74F;
   private static final float SMOOTHSTEP_FACTOR = 3.0F;
   private static final int GL_READ_FRAMEBUFFER = 36008;
   private static final int GL_DRAW_FRAMEBUFFER = 36009;
   private static final float DISSOLVE_DURATION_MILLIS = 520.0F;
   private static final int GL_RENDER_VERTEX_ARRAY_BINDING = 34229;
   private static final int GL_WORLD_TEXTURE_UNIT = 33985;
   private static final int GL_SCREEN_TEXTURE_UNIT = 33984;
   private static final String SCREEN_TEXTURE_UNIFORM = "uTexture";
   private static final String WORLD_TEXTURE_UNIFORM = "uWorld";
   private static final String PROGRESS_UNIFORM = "uProgress";
   private static final String ASPECT_UNIFORM = "uAspect";
   private static final String ORIGIN_UNIFORM = "uOrigin";
   private static final String SEED_UNIFORM = "uSeed";
   private static final int GL_RESET_WORLD_TEXTURE_UNIT = 33985;
   private static final int GL_RESET_SCREEN_TEXTURE_UNIT = 33984;
   private static final long VERTEX_STRIDE_BYTES = 24L;
   private static final long POSITION_Y_OFFSET = 4L;
   private static final long POSITION_Z_OFFSET = 8L;
   private static final long POSITION_W_OFFSET = 12L;
   private static final long TEXTURE_U_OFFSET = 16L;
   private static final float TEXTURE_U_SCALE = 0.5F;
   private static final long TEXTURE_V_OFFSET = 20L;
   private static final float TEXTURE_V_SCALE = 0.5F;
   private static final int GL_SETUP_VERTEX_ARRAY_BINDING = 34229;
   private static final int GL_SETUP_ARRAY_BUFFER = 34962;
   private static final int GL_UPLOAD_ARRAY_BUFFER = 34962;
   private static final int GL_STATIC_DRAW = 35044;
   private static final long TEXTURE_ATTRIBUTE_OFFSET = 16L;
   private static final int GL_RESET_ARRAY_BUFFER = 34962;
   private static final float QUAD_LEFT_BOTTOM_X = -1.0F;
   private static final float QUAD_BOTTOM_LEFT_Y = -1.0F;
   private static final float QUAD_LEFT_TOP_X = -1.0F;
   private static final float QUAD_BOTTOM_RIGHT_Y = -1.0F;
   private static final float DEFAULT_ORIGIN_X = 0.5F;
   private static final float DEFAULT_ORIGIN_Y = 0.5F;

   private static com.mojang.blaze3d.pipeline.TextureTarget ensureTarget(com.mojang.blaze3d.pipeline.TextureTarget target, int width, int height) {
      if (target == null) {
         com.mojang.blaze3d.pipeline.TextureTarget created = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
         created.setFilterMode(9729);
         return created;
      }

      if (target.width != width || target.height != height) {
         target.resize(width, height);
         target.setFilterMode(9729);
      }

      return target;
   }

   private static void clear() {
      Screen previous = previousScreen;
      active = false;
      previousScreen = null;
      if (previous != null && previous != Minecraft.getInstance().screen) {
         previous.removed();
      }

      previousCaptured = false;
      if (previousScreenTarget != null) {
         previousScreenTarget.destroyBuffers();
         previousScreenTarget = null;
      }
   }

   public static float contentAlpha() {
      if (active && !renderingPreviousScreen) {
         float progress = Mth.clamp((float)(Util.getMillis() - startedAtMillis) / CONTENT_DURATION_MILLIS, 0.0F, 1.0F);
         float reveal = Mth.clamp((progress - CONTENT_REVEAL_START) / CONTENT_REVEAL_RANGE, 0.0F, 1.0F);
         return reveal * reveal * (SMOOTHSTEP_FACTOR - 2.0F * reveal);
      } else {
         return 1.0F;
      }
   }

   private static void initializeQuad() {
      if (quadBuffer == null) {
         quadBuffer = MemoryUtil.memAlloc(96).order(ByteOrder.nativeOrder());
         long bufferAddress = MemoryUtil.memAddress(quadBuffer);

         for (int vertexIndex = 0; vertexIndex < 4; vertexIndex++) {
            long vertexAddress = bufferAddress + vertexIndex * VERTEX_STRIDE_BYTES;
            MemoryUtil.memPutFloat(vertexAddress, QUAD_POSITIONS[vertexIndex * 2]);
            MemoryUtil.memPutFloat(vertexAddress + POSITION_Y_OFFSET, QUAD_POSITIONS[vertexIndex * 2 + 1]);
            MemoryUtil.memPutFloat(vertexAddress + POSITION_Z_OFFSET, 0.0F);
            MemoryUtil.memPutFloat(vertexAddress + POSITION_W_OFFSET, 1.0F);
            MemoryUtil.memPutFloat(vertexAddress + TEXTURE_U_OFFSET, (QUAD_POSITIONS[vertexIndex * 2] + 1.0F) * TEXTURE_U_SCALE);
            MemoryUtil.memPutFloat(vertexAddress + TEXTURE_V_OFFSET, (QUAD_POSITIONS[vertexIndex * 2 + 1] + 1.0F) * TEXTURE_V_SCALE);
         }

         quadBuffer.position(0);
         quadBuffer.limit(96);
         int previousVao = GL11.glGetInteger(GL_SETUP_VERTEX_ARRAY_BINDING);
         vao = GL30.glGenVertexArrays();
         vbo = GL15.glGenBuffers();
         GL30.glBindVertexArray(vao);
         GlStateManager._glBindBuffer(GL_SETUP_ARRAY_BUFFER, vbo);
         GL15.glBufferData(GL_UPLOAD_ARRAY_BUFFER, quadBuffer, GL_STATIC_DRAW);
         GL20.glEnableVertexAttribArray(0);
         GL20.glVertexAttribPointer(0, 4, 5126, false, 24, 0L);
         GL20.glEnableVertexAttribArray(2);
         GL20.glVertexAttribPointer(2, 2, 5126, false, 24, TEXTURE_ATTRIBUTE_OFFSET);
         GL30.glBindVertexArray(previousVao);
         GlStateManager._glBindBuffer(GL_RESET_ARRAY_BUFFER, 0);
      }
   }

   private static boolean supports(Screen screen) {
      return screen instanceof TitleScreen || screen instanceof sg.MenuPageScreen;
   }

   public static void capture() {
      Minecraft minecraft = Minecraft.getInstance();
      if (supports(minecraft.screen) && minecraft.getOverlay() == null) {
         RenderTarget mainTarget = minecraft.getMainRenderTarget();
         if (mainTarget.width > 0 && mainTarget.height > 0) {
            backgroundTarget = ensureTarget(backgroundTarget, Math.max(1, mainTarget.width / 2), Math.max(1, mainTarget.height / 2));
            blit(mainTarget, backgroundTarget);
            if (active) {
               previousScreenTarget = ensureTarget(previousScreenTarget, mainTarget.width, mainTarget.height);
               blit(mainTarget, previousScreenTarget);
               previousCaptured = true;
            }

            mainTarget.bindWrite(false);
            backgroundCaptured = true;
         }
      } else {
         backgroundCaptured = false;
      }
   }

   public static void render(GuiGraphics graphics) {
      if (active) {
         Minecraft minecraft = Minecraft.getInstance();
         float progress = (float)(Util.getMillis() - startedAtMillis) / DISSOLVE_DURATION_MILLIS;
         if (progress >= 1.0F || previousScreen == null || minecraft.screen == previousScreen || !supports(minecraft.screen)) {
            clear();
         } else if (previousCaptured && previousScreenTarget != null && backgroundTarget != null) {
            RenderTarget mainTarget = minecraft.getMainRenderTarget();
            previousScreenTarget.bindWrite(true);
            renderingPreviousScreen = true;

            try {
               sg.VanillaUiSkinRenderer.beginScreen(graphics, previousScreen);
               previousScreen.render(graphics, -1, -1, minecraft.getDeltaTracker().getGameTimeDeltaTicks());
               sg.VanillaUiSkinRenderer.endScreen(graphics);
            } finally {
               renderingPreviousScreen = false;
            }

            graphics.flush();
            mainTarget.bindWrite(true);
            initializeQuad();
            if (shader == null) {
               shader = sg.UiShaderProgram.create(new sg.SnapshotDissolveFragmentSource());
            }

            int previousVao = GL11.glGetInteger(GL_RENDER_VERTEX_ARRAY_BINDING);
            GlStateManager._disableDepthTest();
            GlStateManager._depthMask(false);
            GlStateManager._disableCull();
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate(770, 771, 1, 771);
            GlStateManager._activeTexture(GL_WORLD_TEXTURE_UNIT);
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(backgroundTarget.getColorTextureId());
            GlStateManager._activeTexture(GL_SCREEN_TEXTURE_UNIT);
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(previousScreenTarget.getColorTextureId());
            shader.bind();
            shader.setUniformInt(SCREEN_TEXTURE_UNIFORM, 0);
            shader.setUniformInt(WORLD_TEXTURE_UNIFORM, 1);
            shader.setUniform(PROGRESS_UNIFORM, progress);
            shader.setUniform(ASPECT_UNIFORM, (float)mainTarget.width / Math.max(1, mainTarget.height));
            shader.setUniform(ORIGIN_UNIFORM, originX, originY);
            shader.setUniform(SEED_UNIFORM, seed);
            GL30.glBindVertexArray(vao);
            GL11.glDrawArrays(5, 0, 4);
            GL30.glBindVertexArray(previousVao);
            shader.unbind();
            GlStateManager._activeTexture(GL_RESET_WORLD_TEXTURE_UNIT);
            GlStateManager._bindTexture(0);
            GlStateManager._activeTexture(GL_RESET_SCREEN_TEXTURE_UNIT);
            GlStateManager._bindTexture(0);
            GlStateManager._depthMask(true);
            GlStateManager._enableCull();
            GlStateManager._enableDepthTest();
         }
      }
   }

   private static void blit(RenderTarget source, RenderTarget target) {
      GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, source.frameBufferId);
      GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, target.frameBufferId);
      GlStateManager._glBlitFrameBuffer(
         0, 0, source.width, source.height, 0, 0, target.width, target.height, 16384, 9729
      );
   }

   public static boolean begin(Screen oldScreen, Screen newScreen, boolean forceEligible) {
      Minecraft minecraft = Minecraft.getInstance();
      if (active) {
         clear();
      }

      boolean newScreenEligible = forceEligible || newScreen != null && supports(newScreen);
      if (oldScreen != null
         && oldScreen != newScreen
         && supports(oldScreen)
         && newScreenEligible
         && minecraft.getOverlay() == null
         && sg.MenuWorldManager.isReadyForRendering()
         && backgroundCaptured) {
         double mouseX = minecraft.mouseHandler.xpos() / Math.max(1.0, minecraft.getWindow().getScreenWidth());
         double mouseY = minecraft.mouseHandler.ypos() / Math.max(1.0, minecraft.getWindow().getScreenHeight());
         originX = Mth.clamp((float)mouseX, 0.0F, 1.0F);
         originY = Mth.clamp(1.0F - (float)mouseY, 0.0F, 1.0F);
         seed = (float)(Util.getMillis() % SEED_TIME_PERIOD) * SEED_TIME_SCALE;
         previousScreen = oldScreen;
         startedAtMillis = Util.getMillis();
         previousCaptured = false;
         active = true;
         return true;
      } else {
         return false;
      }
   }

   private MenuSnapshotTransition() {
   }
}

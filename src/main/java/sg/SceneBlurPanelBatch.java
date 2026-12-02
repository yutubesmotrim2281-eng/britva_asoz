package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.TextureUtil;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class SceneBlurPanelBatch {
   private static final int ол = 256;
   private static final float IO = 0.5F;
   private static final float[] rectangles = new float[1024];
   private static final float[] radii = new float[1024];
   private static final float[] tints = new float[1024];
   private static final float[] blurSettings = new float[1024];
   private static final float[] revealAndSweep = new float[512];
   private static final float[] opacities = new float[256];
   private static float nextOpacity = 1.0F;
   private static float nextShade = sg.SceneBlurPanelBatch.INITIAL_NEXT_SHADE;
   private static float globalOpacity = 1.0F;
   private static sg.UiShaderProgram program;
   private static int vertexArray;
   private static int sceneTexture;
   private static int width;
   private static int height;
   private static int count;
   private static boolean sceneCaptured;
   private static boolean initializationFailed;
   private static int captureCount;
   private static final int SCENE_TEXTURE_WRAP_S = 33071;
   private static final int SCENE_TEXTURE_WRAP_T = 33071;
   private static final int SCENE_TEXTURE_MAX_LEVEL = 33085;
   private static final int SCENE_TEXTURE_INTERNAL_FORMAT = 32856;
   private static final float RED_NORMALIZATION = 255.0F;
   private static final float GREEN_NORMALIZATION = 255.0F;
   private static final float BLUE_NORMALIZATION = 255.0F;
   private static final float ALPHA_NORMALIZATION = 255.0F;
   private static final float RESET_NEXT_SHADE = 0.5F;
   private static final int VAO_BINDING_QUERY_FOR_CREATION = 34229;
   private static final int VAO_BINDING_QUERY_FOR_RENDER = 34229;
   private static final int SCENE_TEXTURE_UNIT = 33984;
   private static final String SCENE_UNIFORM = "uScene";
   private static final String SCREEN_SIZE_UNIFORM = "uScreenSize";
   private static final String RECTANGLE_UNIFORM = "uRect";
   private static final String RADII_UNIFORM = "uRadii";
   private static final String TINT_UNIFORM = "uTint";
   private static final String LOD_UNIFORM = "uLod";
   private static final String SPREAD_UNIFORM = "uSpread";
   private static final String FEATHER_UNIFORM = "uFeather";
   private static final String SHADE_UNIFORM = "uShade";
   private static final String REVEAL_UNIFORM = "uReveal";
   private static final String OPACITY_UNIFORM = "uOpacity";
   private static final String SWEEP_UNIFORM = "uSweep";
   private static final float INITIAL_NEXT_SHADE = 0.5F;

   public static void render(float screenWidth, float screenHeight) {
      renderPrefix(screenWidth, screenHeight, count);
   }

   public static void setNextShade(float shade) {
      nextShade = Math.max(0.0F, Math.min(1.0F, shade));
   }

   public static void beginFrame() {
      count = 0;
      sceneCaptured = false;
   }

   static int pendingCount() {
      return count;
   }

   private SceneBlurPanelBatch() {
   }

   public static void enqueue(
      float minX,
      float minY,
      float maxX,
      float maxY,
      sg.CornerRadii radii,
      int tintArgb,
      float lod,
      float spread,
      float feather,
      float reveal,
      float sweep
   ) {
      sg.CornerRadii effectiveRadii = radii == null ? sg.CornerRadii.zero() : radii;
      enqueue(
         minX,
         minY,
         maxX,
         maxY,
         effectiveRadii.bottomLeft,
         effectiveRadii.topLeft,
         effectiveRadii.bottomRight,
         effectiveRadii.topRight,
         tintArgb,
         lod,
         spread,
         feather,
         reveal,
         sweep
      );
   }

   static void renderPrefix(float screenWidth, float screenHeight, int requestedCount) {
      int renderCount = Math.max(0, Math.min(requestedCount, count));
      if (renderCount != 0) {
         if (initializationFailed || !sceneCaptured || sceneTexture == 0) {
            discardPrefix(renderCount);
         } else {
            if (program == null) {
               try {
                  program = sg.UiShaderProgram.create(new sg.SceneBlurPanelFragmentSource());
               } catch (RuntimeException shaderFailure) {
                  initializationFailed = true;
                  discardPrefix(renderCount);
                  return;
               }
            }

            if (vertexArray == 0) {
               int previousVertexArrayForCreation = GL11.glGetInteger(VAO_BINDING_QUERY_FOR_CREATION);
               vertexArray = GL30.glGenVertexArrays();
               GL30.glBindVertexArray(vertexArray);
               GL30.glBindVertexArray(previousVertexArrayForCreation);
            }

            int previousVertexArrayForRender = GL11.glGetInteger(VAO_BINDING_QUERY_FOR_RENDER);
            GlStateManager._activeTexture(SCENE_TEXTURE_UNIT);
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(sceneTexture);
            program.bind();
            program.setUniformInt(SCENE_UNIFORM, 0);
            sg.UiShaderClip.upload(program);
            program.setUniform(SCREEN_SIZE_UNIFORM, screenWidth, screenHeight);
            GL30.glBindVertexArray(vertexArray);

            for (int panelIndex = 0; panelIndex < renderCount; panelIndex++) {
               int offset = panelIndex * 4;
               program.setUniform(
                  RECTANGLE_UNIFORM,
                  rectangles[offset],
                  rectangles[offset + 1],
                  rectangles[offset + 2],
                  rectangles[offset + 3]
               );
               program.setUniform(
                  RADII_UNIFORM,
                  radii[offset],
                  radii[offset + 1],
                  radii[offset + 2],
                  radii[offset + 3]
               );
               program.setUniform(
                  TINT_UNIFORM,
                  tints[offset],
                  tints[offset + 1],
                  tints[offset + 2],
                  tints[offset + 3]
               );
               program.setUniform(LOD_UNIFORM, blurSettings[panelIndex * 4]);
               program.setUniform(SPREAD_UNIFORM, blurSettings[panelIndex * 4 + 1]);
               program.setUniform(FEATHER_UNIFORM, blurSettings[panelIndex * 4 + 2]);
               program.setUniform(SHADE_UNIFORM, blurSettings[panelIndex * 4 + 3]);
               program.setUniform(REVEAL_UNIFORM, revealAndSweep[panelIndex * 2]);
               program.setUniform(OPACITY_UNIFORM, opacities[panelIndex]);
               program.setUniform(SWEEP_UNIFORM, revealAndSweep[panelIndex * 2 + 1]);
               GL11.glDrawArrays(5, 0, 4);
            }

            GL30.glBindVertexArray(previousVertexArrayForRender);
            program.unbind();
            GlStateManager._bindTexture(0);
            discardPrefix(renderCount);
         }
      }
   }

   public static void setGlobalOpacity(float opacity) {
      globalOpacity = opacity;
   }

   public static boolean captureScene() {
      if (initializationFailed) {
         return false;
      }

      Minecraft minecraft = Minecraft.getInstance();
      RenderTarget mainTarget = minecraft.getMainRenderTarget();
      if (mainTarget.width > 0 && mainTarget.height > 0) {
         if (sceneTexture == 0 || width != mainTarget.width || height != mainTarget.height) {
            if (sceneTexture != 0) {
               TextureUtil.releaseTextureId(sceneTexture);
            }

            width = mainTarget.width;
            height = mainTarget.height;
            sceneTexture = TextureUtil.generateTextureId();
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(sceneTexture);
            GlStateManager._texParameter(3553, 10241, 9987);
            GlStateManager._texParameter(3553, 10240, 9729);
            GlStateManager._texParameter(3553, 10242, SCENE_TEXTURE_WRAP_S);
            GlStateManager._texParameter(3553, 10243, SCENE_TEXTURE_WRAP_T);
            GlStateManager._texParameter(3553, SCENE_TEXTURE_MAX_LEVEL, 6);
            GL11.glTexImage2D(3553, 0, SCENE_TEXTURE_INTERNAL_FORMAT, width, height, 0, 6408, 5121, (ByteBuffer)null);
         }

         GlStateManager._bindTexture(0);
         GlStateManager._bindTexture(sceneTexture);
         GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, width, height);
         GL30.glGenerateMipmap(3553);
         GlStateManager._bindTexture(0);
         sceneCaptured = true;
         captureCount++;
         return true;
      } else {
         return false;
      }
   }

   public static void enqueue(
      float minX,
      float minY,
      float maxX,
      float maxY,
      float bottomLeftRadius,
      float topLeftRadius,
      float bottomRightRadius,
      float topRightRadius,
      int tintArgb,
      float lod,
      float spread,
      float feather,
      float reveal,
      float sweep
   ) {
      if (!initializationFailed && count < 256 && !(maxX <= minX) && !(maxY <= minY)) {
         int offset = count * 4;
         rectangles[offset] = minX;
         rectangles[offset + 1] = minY + sg.UiRenderer.yOffset;
         rectangles[offset + 2] = maxX;
         rectangles[offset + 3] = maxY + sg.UiRenderer.yOffset;
         radii[offset] = bottomLeftRadius;
         radii[offset + 1] = topLeftRadius;
         radii[offset + 2] = bottomRightRadius;
         radii[offset + 3] = topRightRadius;
         tints[offset] = (tintArgb >>> 16 & 0xFF) / RED_NORMALIZATION;
         tints[offset + 1] = (tintArgb >>> 8 & 0xFF) / GREEN_NORMALIZATION;
         tints[offset + 2] = (tintArgb & 0xFF) / BLUE_NORMALIZATION;
         tints[offset + 3] = (tintArgb >>> 24 & 0xFF) / ALPHA_NORMALIZATION;
         blurSettings[count * 4] = lod;
         blurSettings[count * 4 + 1] = spread;
         blurSettings[count * 4 + 2] = feather;
         blurSettings[count * 4 + 3] = nextShade;
         nextShade = RESET_NEXT_SHADE;
         opacities[count] = nextOpacity * globalOpacity;
         nextOpacity = 1.0F;
         revealAndSweep[count * 2] = reveal;
         revealAndSweep[count * 2 + 1] = sweep;
         count++;
      }
   }

   public static int captureCount() {
      return captureCount;
   }

   static void discardPrefix(int requestedCount) {
      int discardCount = Math.max(0, Math.min(requestedCount, count));
      if (discardCount != 0) {
         int remainingCount = count - discardCount;
         if (remainingCount > 0) {
            System.arraycopy(rectangles, discardCount * 4, rectangles, 0, remainingCount * 4);
            System.arraycopy(radii, discardCount * 4, radii, 0, remainingCount * 4);
            System.arraycopy(tints, discardCount * 4, tints, 0, remainingCount * 4);
            System.arraycopy(blurSettings, discardCount * 4, blurSettings, 0, remainingCount * 4);
            System.arraycopy(opacities, discardCount, opacities, 0, remainingCount);
            System.arraycopy(revealAndSweep, discardCount * 2, revealAndSweep, 0, remainingCount * 2);
         }

         count = remainingCount;
      }
   }

   public static void beginReuseFrame() {
      count = 0;
      sceneCaptured = sceneTexture != 0;
   }

   public static void releaseResources() {
      if (sceneTexture != 0) {
         TextureUtil.releaseTextureId(sceneTexture);
         sceneTexture = 0;
      }

      if (vertexArray != 0) {
         GL30.glDeleteVertexArrays(vertexArray);
         vertexArray = 0;
      }

      if (program != null) {
         program.close();
         program = null;
      }

      width = 0;
      height = 0;
      count = 0;
      sceneCaptured = false;
   }

   public static boolean hasPending() {
      return count > 0;
   }

   public static void setNextOpacity(float opacity) {
      nextOpacity = Math.max(0.0F, Math.min(1.0F, opacity));
   }

   public static int sceneTextureId() {
      return sceneTexture;
   }
}

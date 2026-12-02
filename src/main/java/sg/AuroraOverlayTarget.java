package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public final class AuroraOverlayTarget {
   private static final int FRAMEBUFFER_TARGET = 36160;
   private static final int COLOR_BUFFER_MASK = 16384;
   private static final int LINEAR_FILTER = 9729;
   private static final float[] FULLSCREEN_TRIANGLE_POSITIONS = new float[]{
      sg.AuroraOverlayTarget.FIRST_VERTEX_X,
      sg.AuroraOverlayTarget.FIRST_VERTEX_Y,
      1.0F,
      sg.AuroraOverlayTarget.SECOND_VERTEX_Y,
      sg.AuroraOverlayTarget.THIRD_VERTEX_X,
      1.0F,
      sg.AuroraOverlayTarget.FOURTH_VERTEX_X,
      1.0F,
      1.0F,
      sg.AuroraOverlayTarget.FIFTH_VERTEX_Y,
      1.0F,
      1.0F
   };
   private static final String VERTEX_SOURCE = "#version 150\n\nin vec2 Position;\n\nout vec2 uv;\n\nvoid main()\n{\n    gl_Position = vec4(Position, 0.0, 1.0);\n    uv = Position * 0.5 + 0.5;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 150\n\nuniform sampler2D Sampler0;\n\nin vec2 uv;\n\nout vec4 fragColor;\n\nvoid main()\n{\n    fragColor = texture(Sampler0, uv);\n}\n";
   private static RenderTarget captureTarget;
   private static int compositeProgram = -1;
   private static int vertexArray = -1;
   private static int vertexBuffer = -1;
   private static int samplerLocation = -1;
   private static boolean initializationFailed;
   private static int savedFramebuffer;
   private static final int[] savedViewport = new int[4];
   private static boolean captureActive;
   private static final int CAPTURE_FRAMEBUFFER_BINDING = 36006;
   private static final int CAPTURE_FRAMEBUFFER_TARGET = 36160;
   private static final int OUTPUT_FRAMEBUFFER_TARGET = 36160;
   private static final int COMPOSITE_FRAMEBUFFER_TARGET = 36160;
   private static final int CURRENT_PROGRAM_QUERY = 35725;
   private static final int COMPOSITE_TEXTURE_UNIT = 33984;
   private static final int RELEASE_FRAMEBUFFER_BINDING = 36006;
   private static final int RELEASE_FRAMEBUFFER_TARGET = 36160;
   private static final int VERTEX_SHADER_TYPE = 35633;
   private static final String COMPILE_VERTEX_SOURCE = "#version 150\n\nin vec2 Position;\n\nout vec2 uv;\n\nvoid main()\n{\n    gl_Position = vec4(Position, 0.0, 1.0);\n    uv = Position * 0.5 + 0.5;\n}\n";
   private static final int FRAGMENT_SHADER_TYPE = 35632;
   private static final String COMPILE_FRAGMENT_SOURCE = "#version 150\n\nuniform sampler2D Sampler0;\n\nin vec2 uv;\n\nout vec4 fragColor;\n\nvoid main()\n{\n    fragColor = texture(Sampler0, uv);\n}\n";
   private static final String POSITION_ATTRIBUTE = "Position";
   private static final int LINK_STATUS_QUERY = 35714;
   private static final String SAMPLER_UNIFORM = "Sampler0";
   private static final int VERTEX_BUFFER_BIND_TARGET = 34962;
   private static final int VERTEX_BUFFER_UPLOAD_TARGET = 34962;
   private static final int VERTEX_BUFFER_STATIC_USAGE = 35044;
   private static final int COMPILE_STATUS_QUERY = 35713;
   private static final float FIRST_VERTEX_X = -1.0F;
   private static final float FIRST_VERTEX_Y = -1.0F;
   private static final float SECOND_VERTEX_Y = -1.0F;
   private static final float THIRD_VERTEX_X = -1.0F;
   private static final float FOURTH_VERTEX_X = -1.0F;
   private static final float FIFTH_VERTEX_Y = -1.0F;

   private static int compileShader(int shaderType, String source) {
      int shaderId = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shaderId, source);
      GL20.glCompileShader(shaderId);
      if (GL20.glGetShaderi(shaderId, COMPILE_STATUS_QUERY) == 0) {
         System.err.println("[Aurora] наложение не скомпилировалось: " + GL20.glGetShaderInfoLog(shaderId));
         GL20.glDeleteShader(shaderId);
         return 0;
      } else {
         return shaderId;
      }
   }

   private static boolean ensureCompositeProgram() {
      if (compositeProgram != -1) {
         return true;
      } else {
         int vertexShader = compileShader(VERTEX_SHADER_TYPE, COMPILE_VERTEX_SOURCE);
         if (vertexShader == 0) {
            return false;
         } else {
            int fragmentShader = compileShader(FRAGMENT_SHADER_TYPE, COMPILE_FRAGMENT_SOURCE);
            if (fragmentShader == 0) {
               GL20.glDeleteShader(vertexShader);
               return false;
            } else {
               int programId = GL20.glCreateProgram();
               GL20.glAttachShader(programId, vertexShader);
               GL20.glAttachShader(programId, fragmentShader);
               GL20.glBindAttribLocation(programId, 0, POSITION_ATTRIBUTE);
               GL20.glLinkProgram(programId);
               GL20.glDeleteShader(vertexShader);
               GL20.glDeleteShader(fragmentShader);
               if (GL20.glGetProgrami(programId, LINK_STATUS_QUERY) == 0) {
                  System.err.println("[Aurora] наложение не слинковалось: " + GL20.glGetProgramInfoLog(programId));
                  GL20.glDeleteProgram(programId);
                  return false;
               } else {
                  compositeProgram = programId;
                  samplerLocation = GL20.glGetUniformLocation(programId, SAMPLER_UNIFORM);
                  return ensureFullscreenGeometry();
               }
            }
         }
      }
   }

   public static void compositeCapture() {
      if (captureActive) {
         captureActive = false;
         GlStateManager._glBindFramebuffer(COMPOSITE_FRAMEBUFFER_TARGET, savedFramebuffer);
         GlStateManager._viewport(savedViewport[0], savedViewport[1], savedViewport[2], savedViewport[3]);
         int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM_QUERY);
         GL20.glUseProgram(compositeProgram);
         GL30.glBindVertexArray(vertexArray);
         GlStateManager._activeTexture(COMPOSITE_TEXTURE_UNIT);
         GlStateManager._bindTexture(captureTarget.getColorTextureId());
         GL20.glUniform1i(samplerLocation, 0);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.depthMask(false);
         RenderSystem.disableDepthTest();
         GL11.glDrawArrays(4, 0, 6);
         GL30.glBindVertexArray(0);
         GL20.glUseProgram(previousProgram);
         RenderSystem.disableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.depthMask(true);
      }
   }

   public static void bindOutputTarget() {
      if (captureActive && captureTarget != null) {
         GlStateManager._glBindFramebuffer(OUTPUT_FRAMEBUFFER_TARGET, captureTarget.frameBufferId);
         GlStateManager._viewport(0, 0, captureTarget.viewWidth, captureTarget.viewHeight);
      } else {
         Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
      }
   }

   public static boolean beginCapture(int resolutionDivisor) {
      if (!initializationFailed && resolutionDivisor >= 2) {
         GL11.glGetIntegerv(2978, savedViewport);
         int captureWidth = Math.max(1, savedViewport[2] / resolutionDivisor);
         int captureHeight = Math.max(1, savedViewport[3] / resolutionDivisor);
         if (captureWidth >= 4 && captureHeight >= 4) {
            savedFramebuffer = GL11.glGetInteger(CAPTURE_FRAMEBUFFER_BINDING);
            if (ensureCompositeProgram() && ensureCaptureTarget(captureWidth, captureHeight)) {
               captureActive = true;
               GlStateManager._glBindFramebuffer(CAPTURE_FRAMEBUFFER_TARGET, captureTarget.frameBufferId);
               GlStateManager._viewport(0, 0, captureWidth, captureHeight);
               GlStateManager._clearColor(0.0F, 0.0F, 0.0F, 0.0F);
               GlStateManager._clear(16384);
               return true;
            } else {
               initializationFailed = true;
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void releaseTarget() {
      if (captureTarget != null && RenderSystem.isOnRenderThreadOrInit()) {
         int previousFramebuffer = GL11.glGetInteger(RELEASE_FRAMEBUFFER_BINDING);
         captureTarget.destroyBuffers();
         captureTarget = null;
         GlStateManager._glBindFramebuffer(RELEASE_FRAMEBUFFER_TARGET, previousFramebuffer);
      }
   }

   private static boolean ensureFullscreenGeometry() {
      if (vertexArray != -1) {
         return true;
      }

      vertexArray = GL30.glGenVertexArrays();
      vertexBuffer = GL15.glGenBuffers();
      GL30.glBindVertexArray(vertexArray);
      GL15.glBindBuffer(VERTEX_BUFFER_BIND_TARGET, vertexBuffer);
      FloatBuffer vertices = BufferUtils.createFloatBuffer(FULLSCREEN_TRIANGLE_POSITIONS.length);
      vertices.put(FULLSCREEN_TRIANGLE_POSITIONS).flip();
      GL15.glBufferData(VERTEX_BUFFER_UPLOAD_TARGET, vertices, VERTEX_BUFFER_STATIC_USAGE);
      GL20.glVertexAttribPointer(0, 2, 5126, false, 8, 0L);
      GL20.glEnableVertexAttribArray(0);
      GL30.glBindVertexArray(0);
      return true;
   }

   private static boolean ensureCaptureTarget(int width, int height) {
      try {
         if (captureTarget == null) {
            captureTarget = new com.mojang.blaze3d.pipeline.TextureTarget(width, height, false);
         } else if (captureTarget.width != width || captureTarget.height != height) {
            captureTarget.resize(width, height);
         }

         captureTarget.setFilterMode(9729);
         return true;
      } catch (Exception targetCreationFailure) {
         System.err.println("[Aurora] не вышло завести свою цель отрисовки: " + targetCreationFailure);
         return false;
      }
   }
}

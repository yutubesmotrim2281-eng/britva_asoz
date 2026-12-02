package sg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.Minecraft;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

final class CloneTrailBloom {
   private static final String string = "#version 150\nin vec2 Position;\nout vec2 uv;\nvoid main()\n{\n    gl_Position = vec4(Position, 0.0, 1.0);\n    uv = Position * 0.5 + 0.5;\n}\n";
   private static final String string2 = "#version 150\nuniform sampler2D Source;\nuniform vec2 Step;\nin vec2 uv;\nout vec4 fragColor;\nvoid main()\n{\n    float w[5] = float[](0.227027, 0.1945946, 0.1216216, 0.054054, 0.016216);\n    vec3 sum = texture(Source, uv).rgb * w[0];\n    for (int i = 1; i < 5; i++)\n    {\n        sum += texture(Source, uv + Step * float(i)).rgb * w[i];\n        sum += texture(Source, uv - Step * float(i)).rgb * w[i];\n    }\n    fragColor = vec4(sum, 1.0);\n}\n";
   private static final String 西ч = "#version 150\nuniform sampler2D Glow;\nuniform sampler2D Core;\nuniform vec3 Tint;\nuniform float Strength;\nin vec2 uv;\nout vec4 fragColor;\nvoid main()\n{\n    float g = texture(Glow, uv).r;\n    float c = texture(Core, uv).r;\n    vec3 color = Tint * (g * 0.95 + c * 0.45) + vec3(0.85, 0.92, 1.0) * c * c * 0.35;\n    fragColor = vec4(color * Strength, 1.0);\n}\n";
   private static final float[] FULLSCREEN_VERTICES = new float[]{
      sg.CloneTrailBloom.FIRST_VERTEX_X,
      sg.CloneTrailBloom.FIRST_VERTEX_Y,
      1.0F,
      sg.CloneTrailBloom.SECOND_VERTEX_Y,
      sg.CloneTrailBloom.THIRD_VERTEX_X,
      1.0F,
      sg.CloneTrailBloom.FOURTH_VERTEX_X,
      1.0F,
      1.0F,
      sg.CloneTrailBloom.FIFTH_VERTEX_Y,
      1.0F,
      1.0F
   };
   private static final float вТ = 0.0044F;
   private static int coreFramebuffer = -1;
   private static int coreTexture = -1;
   private static int width;
   private static int height;
   private static int sharedDepthTexture = -1;
   private static final int[] blurFramebuffers = new int[]{-1, -1};
   private static final int[] blurTextures = new int[]{-1, -1};
   private static int blurProgram = -1;
   private static int compositeProgram = -1;
   private static int vertexArray = -1;
   private static int vertexBuffer = -1;
   private static boolean initializationFailed;
   private static int savedFramebuffer;
   private static final int[] savedViewport = new int[4];
   private static final int CAPTURE_FRAMEBUFFER_BINDING_QUERY = 36006;
   private static final int CAPTURE_FAILURE_FRAMEBUFFER_TARGET = 36160;
   private static final int CAPTURE_FRAMEBUFFER_TARGET = 36160;
   private static final int CURRENT_PROGRAM_QUERY = 35725;
   private static final String BLUR_SOURCE_UNIFORM = "Source";
   private static final String BLUR_STEP_UNIFORM = "Step";
   private static final int BLUR_TEXTURE_UNIT = 33984;
   private static final int BLUR_FRAMEBUFFER_TARGET = 36160;
   private static final float HORIZONTAL_BLUR_STEP = 0.0044F;
   private static final float VERTICAL_BLUR_STEP = 0.0044F;
   private static final int COMPOSITE_FRAMEBUFFER_TARGET = 36160;
   private static final String GLOW_UNIFORM = "Glow";
   private static final String CORE_UNIFORM = "Core";
   private static final String TINT_UNIFORM = "Tint";
   private static final float RED_NORMALIZATION = 255.0F;
   private static final float GREEN_NORMALIZATION = 255.0F;
   private static final float BLUE_NORMALIZATION = 255.0F;
   private static final String STRENGTH_UNIFORM = "Strength";
   private static final int GLOW_TEXTURE_UNIT = 33984;
   private static final int CORE_TEXTURE_UNIT = 33985;
   private static final int RESTORED_TEXTURE_UNIT = 33984;
   private static final int CLEANUP_FRAMEBUFFER_BINDING_QUERY = 36006;
   private static final int CLEANUP_FRAMEBUFFER_TARGET = 36160;
   private static final int CORE_ALLOCATION_FRAMEBUFFER_TARGET = 36160;
   private static final int CORE_COLOR_FRAMEBUFFER_TARGET = 36160;
   private static final int CORE_COLOR_ATTACHMENT = 36064;
   private static final int CORE_DEPTH_FRAMEBUFFER_TARGET = 36160;
   private static final int CORE_DEPTH_ATTACHMENT = 36096;
   private static final int CORE_STATUS_FRAMEBUFFER_TARGET = 36160;
   private static final int FRAMEBUFFER_COMPLETE_STATUS = 36053;
   private static final int ERROR_STATUS_FRAMEBUFFER_TARGET = 36160;
   private static final int BLUR_ALLOCATION_FRAMEBUFFER_TARGET = 36160;
   private static final int BLUR_COLOR_FRAMEBUFFER_TARGET = 36160;
   private static final int BLUR_COLOR_ATTACHMENT = 36064;
   private static final int TEXTURE_WRAP_S_MODE = 33071;
   private static final int TEXTURE_WRAP_T_MODE = 33071;
   private static final int COLOR_TEXTURE_INTERNAL_FORMAT = 32856;
   private static final String BLUR_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Source;\nuniform vec2 Step;\nin vec2 uv;\nout vec4 fragColor;\nvoid main()\n{\n    float w[5] = float[](0.227027, 0.1945946, 0.1216216, 0.054054, 0.016216);\n    vec3 sum = texture(Source, uv).rgb * w[0];\n    for (int i = 1; i < 5; i++)\n    {\n        sum += texture(Source, uv + Step * float(i)).rgb * w[i];\n        sum += texture(Source, uv - Step * float(i)).rgb * w[i];\n    }\n    fragColor = vec4(sum, 1.0);\n}\n";
   private static final String COMPOSITE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Glow;\nuniform sampler2D Core;\nuniform vec3 Tint;\nuniform float Strength;\nin vec2 uv;\nout vec4 fragColor;\nvoid main()\n{\n    float g = texture(Glow, uv).r;\n    float c = texture(Core, uv).r;\n    vec3 color = Tint * (g * 0.95 + c * 0.45) + vec3(0.85, 0.92, 1.0) * c * c * 0.35;\n    fragColor = vec4(color * Strength, 1.0);\n}\n";
   private static final int VERTEX_BUFFER_BIND_TARGET = 34962;
   private static final int VERTEX_BUFFER_UPLOAD_TARGET = 34962;
   private static final int VERTEX_BUFFER_USAGE = 35044;
   private static final int VERTEX_SHADER_TYPE = 35633;
   private static final String VERTEX_SOURCE = "#version 150\nin vec2 Position;\nout vec2 uv;\nvoid main()\n{\n    gl_Position = vec4(Position, 0.0, 1.0);\n    uv = Position * 0.5 + 0.5;\n}\n";
   private static final int FRAGMENT_SHADER_TYPE = 35632;
   private static final String POSITION_ATTRIBUTE = "Position";
   private static final int PROGRAM_LINK_STATUS = 35714;
   private static final int SHADER_COMPILE_STATUS = 35713;
   private static final float FIRST_VERTEX_X = -1.0F;
   private static final float FIRST_VERTEX_Y = -1.0F;
   private static final float SECOND_VERTEX_Y = -1.0F;
   private static final float THIRD_VERTEX_X = -1.0F;
   private static final float FOURTH_VERTEX_X = -1.0F;
   private static final float FIFTH_VERTEX_Y = -1.0F;

   private static int compileShader(int shaderType, String source) {
      int shader = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shader, source);
      GL20.glCompileShader(shader);
      if (GL20.glGetShaderi(shader, SHADER_COMPILE_STATUS) == 0) {
         System.err.println("[CloneTrails] свечение не скомпилировалось: " + GL20.glGetShaderInfoLog(shader));
         GL20.glDeleteShader(shader);
         return 0;
      } else {
         return shader;
      }
   }

   private CloneTrailBloom() {
   }

   static void releaseTargets() {
      if (coreFramebuffer != -1 && RenderSystem.isOnRenderThread()) {
         int previousFramebuffer = GL11.glGetInteger(CLEANUP_FRAMEBUFFER_BINDING_QUERY);
         deleteTargets();
         GlStateManager._glBindFramebuffer(CLEANUP_FRAMEBUFFER_TARGET, previousFramebuffer);
      }
   }

   static void composite(int tintArgb, float strength) {
      int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM_QUERY);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.disableBlend();
      GL30.glBindVertexArray(vertexArray);
      GL20.glUseProgram(blurProgram);
      GL20.glUniform1i(GL20.glGetUniformLocation(blurProgram, BLUR_SOURCE_UNIFORM), 0);
      int stepLocation = GL20.glGetUniformLocation(blurProgram, BLUR_STEP_UNIFORM);
      int blurWidth = Math.max(1, width / 2);
      int blurHeight = Math.max(1, height / 2);
      int sourceTexture = coreTexture;
      GlStateManager._activeTexture(BLUR_TEXTURE_UNIT);

      for (int passIndex = 0; passIndex < 4; passIndex++) {
         int targetIndex = passIndex % 2;
         GlStateManager._glBindFramebuffer(BLUR_FRAMEBUFFER_TARGET, blurFramebuffers[targetIndex]);
         GlStateManager._viewport(0, 0, blurWidth, blurHeight);
         GlStateManager._bindTexture(sourceTexture);
         boolean horizontal = passIndex % 2 == 0;
         GL20.glUniform2f(stepLocation, horizontal ? HORIZONTAL_BLUR_STEP * height / width : 0.0F, horizontal ? 0.0F : VERTICAL_BLUR_STEP);
         GL11.glDrawArrays(4, 0, 6);
         sourceTexture = blurTextures[targetIndex];
      }

      GlStateManager._glBindFramebuffer(COMPOSITE_FRAMEBUFFER_TARGET, savedFramebuffer);
      GlStateManager._viewport(savedViewport[0], savedViewport[1], savedViewport[2], savedViewport[3]);
      GL20.glUseProgram(compositeProgram);
      GL20.glUniform1i(GL20.glGetUniformLocation(compositeProgram, GLOW_UNIFORM), 0);
      GL20.glUniform1i(GL20.glGetUniformLocation(compositeProgram, CORE_UNIFORM), 1);
      GL20.glUniform3f(
         GL20.glGetUniformLocation(compositeProgram, TINT_UNIFORM),
         (tintArgb >> 16 & 0xFF) / RED_NORMALIZATION,
         (tintArgb >> 8 & 0xFF) / GREEN_NORMALIZATION,
         (tintArgb & 0xFF) / BLUE_NORMALIZATION
      );
      GL20.glUniform1f(GL20.glGetUniformLocation(compositeProgram, STRENGTH_UNIFORM), strength);
      GlStateManager._activeTexture(GLOW_TEXTURE_UNIT);
      GlStateManager._bindTexture(blurTextures[1]);
      GlStateManager._activeTexture(CORE_TEXTURE_UNIT);
      GlStateManager._bindTexture(coreTexture);
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
      GL11.glDrawArrays(4, 0, 6);
      GlStateManager._bindTexture(0);
      GlStateManager._activeTexture(RESTORED_TEXTURE_UNIT);
      GlStateManager._bindTexture(0);
      GL30.glBindVertexArray(0);
      GL20.glUseProgram(previousProgram);
      RenderSystem.disableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
   }

   static boolean beginCapture() {
      if (initializationFailed) {
         return false;
      } else {
         RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
         savedFramebuffer = GL11.glGetInteger(CAPTURE_FRAMEBUFFER_BINDING_QUERY);
         GL11.glGetIntegerv(2978, savedViewport);
         if (!ensureTargets(mainTarget)) {
            initializationFailed = true;
            GlStateManager._glBindFramebuffer(CAPTURE_FAILURE_FRAMEBUFFER_TARGET, savedFramebuffer);
            return false;
         } else {
            GlStateManager._glBindFramebuffer(CAPTURE_FRAMEBUFFER_TARGET, coreFramebuffer);
            GlStateManager._viewport(0, 0, width, height);
            GlStateManager._clearColor(0.0F, 0.0F, 0.0F, 0.0F);
            GlStateManager._clear(16384);
            return true;
         }
      }
   }

   private static boolean ensureTargets(RenderTarget mainTarget) {
      if (!ensureProgramsAndGeometry()) {
         return false;
      }

      int targetWidth = mainTarget.width;
      int targetHeight = mainTarget.height;
      int depthTexture = mainTarget.getDepthTextureId();
      if (coreFramebuffer != -1 && targetWidth == width && targetHeight == height && depthTexture == sharedDepthTexture) {
         return true;
      }

      deleteTargets();
      width = targetWidth;
      height = targetHeight;
      sharedDepthTexture = depthTexture;
      coreTexture = createColorTexture(targetWidth, targetHeight);
      coreFramebuffer = GL30.glGenFramebuffers();
      GlStateManager._glBindFramebuffer(CORE_ALLOCATION_FRAMEBUFFER_TARGET, coreFramebuffer);
      GL30.glFramebufferTexture2D(CORE_COLOR_FRAMEBUFFER_TARGET, CORE_COLOR_ATTACHMENT, 3553, coreTexture, 0);
      GL30.glFramebufferTexture2D(CORE_DEPTH_FRAMEBUFFER_TARGET, CORE_DEPTH_ATTACHMENT, 3553, depthTexture, 0);
      if (GL30.glCheckFramebufferStatus(CORE_STATUS_FRAMEBUFFER_TARGET) != FRAMEBUFFER_COMPLETE_STATUS) {
         System.err.println("[CloneTrails] слой света не собрался: " + GL30.glCheckFramebufferStatus(ERROR_STATUS_FRAMEBUFFER_TARGET));
         return false;
      }

      for (int targetIndex = 0; targetIndex < 2; targetIndex++) {
         blurTextures[targetIndex] = createColorTexture(Math.max(1, targetWidth / 2), Math.max(1, targetHeight / 2));
         blurFramebuffers[targetIndex] = GL30.glGenFramebuffers();
         GlStateManager._glBindFramebuffer(BLUR_ALLOCATION_FRAMEBUFFER_TARGET, blurFramebuffers[targetIndex]);
         GL30.glFramebufferTexture2D(BLUR_COLOR_FRAMEBUFFER_TARGET, BLUR_COLOR_ATTACHMENT, 3553, blurTextures[targetIndex], 0);
      }

      return true;
   }

   private static int createColorTexture(int width, int height) {
      int texture = GlStateManager._genTexture();
      GlStateManager._bindTexture(texture);
      GlStateManager._texParameter(3553, 10241, 9729);
      GlStateManager._texParameter(3553, 10240, 9729);
      GlStateManager._texParameter(3553, 10242, TEXTURE_WRAP_S_MODE);
      GlStateManager._texParameter(3553, 10243, TEXTURE_WRAP_T_MODE);
      GlStateManager._texImage2D(3553, 0, COLOR_TEXTURE_INTERNAL_FORMAT, width, height, 0, 6408, 5121, (IntBuffer)null);
      GlStateManager._bindTexture(0);
      return texture;
   }

   private static int createProgram(String fragmentSource) {
      int vertexShader = compileShader(VERTEX_SHADER_TYPE, VERTEX_SOURCE);
      int fragmentShader = compileShader(FRAGMENT_SHADER_TYPE, fragmentSource);
      if (vertexShader != 0 && fragmentShader != 0) {
         int program = GL20.glCreateProgram();
         GL20.glAttachShader(program, vertexShader);
         GL20.glAttachShader(program, fragmentShader);
         GL20.glBindAttribLocation(program, 0, POSITION_ATTRIBUTE);
         GL20.glLinkProgram(program);
         GL20.glDeleteShader(vertexShader);
         GL20.glDeleteShader(fragmentShader);
         if (GL20.glGetProgrami(program, PROGRAM_LINK_STATUS) == 0) {
            System.err.println("[CloneTrails] свечение не слинковалось: " + GL20.glGetProgramInfoLog(program));
            GL20.glDeleteProgram(program);
            return 0;
         } else {
            return program;
         }
      } else {
         return 0;
      }
   }

   private static void deleteTargets() {
      if (coreFramebuffer != -1) {
         GL30.glDeleteFramebuffers(coreFramebuffer);
         GlStateManager._deleteTexture(coreTexture);
         coreFramebuffer = -1;
         coreTexture = -1;
      }

      for (int targetIndex = 0; targetIndex < 2; targetIndex++) {
         if (blurFramebuffers[targetIndex] != -1) {
            GL30.glDeleteFramebuffers(blurFramebuffers[targetIndex]);
            GlStateManager._deleteTexture(blurTextures[targetIndex]);
            blurFramebuffers[targetIndex] = -1;
            blurTextures[targetIndex] = -1;
         }
      }
   }

   private static boolean ensureProgramsAndGeometry() {
      if (vertexArray != -1) {
         return true;
      } else {
         blurProgram = createProgram(BLUR_FRAGMENT_SOURCE);
         compositeProgram = createProgram(COMPOSITE_FRAGMENT_SOURCE);
         if (blurProgram != 0 && compositeProgram != 0) {
            vertexArray = GL30.glGenVertexArrays();
            vertexBuffer = GL15.glGenBuffers();
            GL30.glBindVertexArray(vertexArray);
            GL15.glBindBuffer(VERTEX_BUFFER_BIND_TARGET, vertexBuffer);
            FloatBuffer vertices = BufferUtils.createFloatBuffer(FULLSCREEN_VERTICES.length);
            vertices.put(FULLSCREEN_VERTICES).flip();
            GL15.glBufferData(VERTEX_BUFFER_UPLOAD_TARGET, vertices, VERTEX_BUFFER_USAGE);
            GL20.glVertexAttribPointer(0, 2, 5126, false, 8, 0L);
            GL20.glEnableVertexAttribArray(0);
            GL30.glBindVertexArray(0);
            return true;
         } else {
            return false;
         }
      }
   }
}

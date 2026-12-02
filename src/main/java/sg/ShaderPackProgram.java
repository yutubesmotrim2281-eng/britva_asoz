package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.Map.Entry;
import java.util.function.IntSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.ARBParallelShaderCompile;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL40;
import org.lwjgl.opengl.GL42;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.KHRParallelShaderCompile;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

final class ShaderPackProgram extends CompiledShaderProgram {
   static final String[] FULLSCREEN_LAYOUT = new String[]{sg.ShaderPackProgram.FULLSCREEN_POSITION_ATTRIBUTE_NAME, sg.ShaderPackProgram.FULLSCREEN_UV_ATTRIBUTE_NAME};
   private static final String[] DEFAULT_ATTRIBUTES = new String[]{sg.ShaderPackProgram.DEFAULT_COLOR_ATTRIBUTE_NAME, sg.ShaderPackProgram.DEFAULT_LIGHTMAP_UV_ATTRIBUTE_NAME, sg.ShaderPackProgram.DEFAULT_NORMAL_ATTRIBUTE_NAME};
   private static final String[] PROVIDED_ATTRIBUTES = new String[]{sg.ShaderPackProgram.PROVIDED_COLOR_ATTRIBUTE_NAME, sg.ShaderPackProgram.PROVIDED_LIGHTMAP_UV_ATTRIBUTE_NAME, sg.ShaderPackProgram.PROVIDED_NORMAL_ATTRIBUTE_NAME};
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int яг = 32;
   private static final boolean SHADER_DIAGNOSTICS_ENABLED = Boolean.getBoolean(sg.ShaderPackProgram.SHADER_DIAGNOSTICS_PROPERTY);
   private static final Set<String> reportedDiagnostics = new HashSet<>();
   private final int[] defaultAttributeLocations;
   private final Set<String> shadowComparisonSamplers;
   private final String name;
   private final sg.ShaderProgramDirectives directives;
   private final sg.ShaderUniformStore.BoundUniforms bound;
   private final List<sg.ShaderPackProgram.SamplerBinding> samplerBindings;
   private final List<sg.ShaderPackProgram.ImageBinding> imageBindings;
   private final sg.ShaderRenderKey renderKey;
   private final boolean composite;
   private final boolean finalPass;
   private final float alphaTestReference;
   private final int alphaTestLocation;
   private final int modelViewLocation;
   private final int inverseModelViewLocation;
   private final int projectionLocation;
   private final int inverseProjectionLocation;
   private final int normalMatrixLocation;
   private final int textureMatrixLocation;
   private final int lightmapMatrixLocation;
   private final int colorModulatorLocation;
   private final int glintAlphaLocation;
   private final int screenSizeLocation;
   private final int lineWidthLocation;
   private final Matrix4f scratchMatrix = new Matrix4f();
   private final Matrix4f modelView = new Matrix4f();
   private final Matrix4f projection = new Matrix4f();
   private final Matrix3f normalMatrix = new Matrix3f();
   final String vertexSource;
   final String fragmentSource;
   private sg.ShaderPackPipeline pipeline;
   private int lastUniformFrame = -1;
   private boolean diagnosticsReported;
   private static final Pattern SHADOW_SAMPLER_PATTERN = Pattern.compile(sg.ShaderPackProgram.SHADOW_SAMPLER_DECLARATION_PATTERN);
   private static boolean parallelCompileConfigured;
   private static final float DEFAULT_ALPHA_TEST_REFERENCE = 0.1F;
   private static final String ALPHA_TEST_UNIFORM_NAME = "iris_currentAlphaTest";
   private static final String MODEL_VIEW_UNIFORM_NAME = "iris_ModelViewMat";
   private static final String INVERSE_MODEL_VIEW_UNIFORM_NAME = "iris_ModelViewMatInverse";
   private static final String PROJECTION_UNIFORM_NAME = "iris_ProjMat";
   private static final String INVERSE_PROJECTION_UNIFORM_NAME = "iris_ProjMatInverse";
   private static final String NORMAL_MATRIX_UNIFORM_NAME = "iris_NormalMat";
   private static final String TEXTURE_MATRIX_UNIFORM_NAME = "iris_TextureMat";
   private static final String LIGHTMAP_TEXTURE_MATRIX_UNIFORM_NAME = "iris_LightmapTextureMatrix";
   private static final String COLOR_MODULATOR_UNIFORM_NAME = "iris_ColorModulator";
   private static final String GLINT_ALPHA_UNIFORM_NAME = "iris_GlintAlpha";
   private static final String SCREEN_SIZE_UNIFORM_NAME = "iris_ScreenSize";
   private static final String LINE_WIDTH_UNIFORM_NAME = "iris_LineWidth";
   private static final String MODEL_OFFSET_LOCATION_UNIFORM_NAME = "iris_ModelOffset";
   private static final String MODEL_OFFSET_CREATED_UNIFORM_NAME = "iris_ModelOffset";
   private static final int VERTEX_SHADER_STAGE = 35633;
   private static final int FRAGMENT_SHADER_STAGE = 35632;
   private static final int SHADOW_TEXTURE_COMPARE_MODE_PARAMETER = 34892;
   private static final int SHADOW_TEXTURE_COMPARE_REFERENCE_MODE = 34894;
   private static final int SHADOW_TEXTURE_COMPARE_FUNCTION_PARAMETER = 34893;
   private static final int IMAGE_QUERY_CURRENT_PROGRAM = 35725;
   private static final int IMAGE_READ_WRITE_ACCESS = 35002;
   private static final int SAMPLER_QUERY_CURRENT_PROGRAM = 35725;
   private static final int ACTIVE_UNIFORM_COUNT_PARAMETER = 35718;
   private static final String WATER_SHADOW_UNIFORM_NAME = "watershadow";
   private static final String SAMPLER_ARRAY_FIRST_ELEMENT_SUFFIX = "[0]";
   private static final String WATER_SHADOW_SOURCE_SAMPLER_NAME = "shadow";
   private static final String WATER_SHADOW_REPLACEMENT_SAMPLER_NAME = "shadowtex1";
   private static final int SAMPLER_2D_TYPE = 35678;
   private static final String UNKNOWN_NON_2D_SAMPLER_WARNING = "Шейдерпак: проверка {} — сэмплер {} не 2D и неизвестен, на юните 0 для него пусто";
   private static final String TEXTURE_UNIT_EXHAUSTION_WARNING = "Программе {} не хватило текстурных юнитов для {}";
   private static final String SHADER_ERROR_LINE_PATTERN = "(?:^|\\n)\\s*\\d+\\((\\d+)\\)|ERROR: \\d+:(\\d+)";
   private static final String ERROR_SOURCE_LINE_SPLIT_PATTERN = "\\R";
   private static final String ERROR_SOURCE_LINE_PREFIX = "\n  ";
   private static final String ERROR_LINE_NUMBER_SEPARATOR = ": ";
   private static final int SAMPLER_TEXTURE_UNIT_BASE = 33984;
   private static final float LIGHTMAP_MATRIX_SCALE = 0.00390625F;
   private static final float LIGHTMAP_MATRIX_TRANSLATION_X = 8.0F;
   private static final float LIGHTMAP_MATRIX_TRANSLATION_Y = 8.0F;
   private static final float LIGHTMAP_MATRIX_TRANSLATION_Z = 8.0F;
   private static final String RENDER_STATE_WARNING = "Шейдерпак {}: проверка {} [{}] буферы {} глубина тест={} маска={} функция={} цвет-маска={} отсечение={} область={},{} {}x{} кадр={} статус={} рисуем-в={}";
   private static final String RENDER_STATE_MISSING_RENDER_KEY = "-";
   private static final int FRAMEBUFFER_BINDING_PARAMETER = 36006;
   private static final int GL_FRAMEBUFFER_STATUS_TARGET = 36160;
   private static final int DRAW_BUFFER_ZERO_PARAMETER = 34853;
   private static final int DIAGNOSTIC_TEXTURE_UNIT_BASE = 33984;
   private static final String EMPTY_SAMPLER_TEXTURE_WARNING = "Шейдерпак {}: проверка {} [{}] — сэмплер {} (юнит {}) читает пустую текстуру {}";
   private static final String EMPTY_TEXTURE_WARNING_MISSING_RENDER_KEY = "-";
   private static final String FULLSCREEN_POSITION_ATTRIBUTE_NAME = "Position";
   private static final String FULLSCREEN_UV_ATTRIBUTE_NAME = "UV0";
   private static final String DEFAULT_COLOR_ATTRIBUTE_NAME = "iris_Color";
   private static final String DEFAULT_LIGHTMAP_UV_ATTRIBUTE_NAME = "iris_UV2";
   private static final String DEFAULT_NORMAL_ATTRIBUTE_NAME = "iris_Normal";
   private static final String PROVIDED_COLOR_ATTRIBUTE_NAME = "iris_Color";
   private static final String PROVIDED_LIGHTMAP_UV_ATTRIBUTE_NAME = "iris_UV2";
   private static final String PROVIDED_NORMAL_ATTRIBUTE_NAME = "iris_Normal";
   private static final String SHADER_DIAGNOSTICS_PROPERTY = "britva.shaders.check";
   private static final String SHADOW_SAMPLER_DECLARATION_PATTERN = "uniform\\s+sampler2D(?:Array)?Shadow\\s+([A-Za-z_][A-Za-z0-9_]*)";

   void applyPerTargetBlend(boolean restoreGlobalBlend) {
      int[] drawBuffers = this.directives.drawBuffers;
      if (this.directives.perTargetBlendOverrides != null && drawBuffers != null) {
         for (int drawBufferIndex = 0; drawBufferIndex < drawBuffers.length; drawBufferIndex++) {
            sg.ShaderPackProperties.BlendOverride blendOverride = drawBuffers[drawBufferIndex] < 0
               ? null
               : this.directives.perTargetBlendOverrides.get(drawBuffers[drawBufferIndex]);
            if (blendOverride != null) {
               if (restoreGlobalBlend) {
                  if (GlStateManager.isBlendEnabled()) {
                     GL30.glEnablei(3042, drawBufferIndex);
                  } else {
                     GL30.glDisablei(3042, drawBufferIndex);
                  }
               } else if (blendOverride.disabled) {
                  GL30.glDisablei(3042, drawBufferIndex);
               } else {
                  GL30.glEnablei(3042, drawBufferIndex);
                  if (GL.getCapabilities().glBlendFuncSeparatei != 0L) {
                     GL40.glBlendFuncSeparatei(
                        drawBufferIndex,
                        blendOverride.sourceRgb,
                        blendOverride.destinationRgb,
                        blendOverride.sourceAlpha,
                        blendOverride.destinationAlpha
                     );
                  }
               }
            }
         }
      }
   }

   @Override
   public void apply() {
      RenderSystem.assertOnRenderThread();
      GlStateManager._glUseProgram(this.getProgramId());
      if (this.defaultAttributeLocations[0] >= 0) {
         GL20.glVertexAttrib4f(this.defaultAttributeLocations[0], 1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (this.defaultAttributeLocations[1] >= 0) {
         GL30.glVertexAttribI2i(this.defaultAttributeLocations[1], 240, 240);
      }

      if (this.defaultAttributeLocations[2] >= 0) {
         GL20.glVertexAttrib3f(this.defaultAttributeLocations[2], 0.0F, 1.0F, 0.0F);
      }

      this.pipeline.bindProgramTarget(this);
      int previousActiveTexture = GlStateManager._getActiveTexture();
      boolean shadowPass = this.pipeline.isShadowPass();

      for (sg.ShaderPackProgram.SamplerBinding samplerBinding : this.samplerBindings) {
         if (!shadowPass || !samplerBinding.sampler.shadowTarget()) {
            GlStateManager._activeTexture(SAMPLER_TEXTURE_UNIT_BASE + samplerBinding.unit);
            if (samplerBinding.sampler.target() == 3553) {
               GlStateManager._bindTexture(0);
               GlStateManager._bindTexture(samplerBinding.sampler.texture().getAsInt());
               if (samplerBinding.sampler.shadowTarget()) {
                  this.configureShadowComparison(samplerBinding.name);
               }
            } else {
               GL11.glBindTexture(samplerBinding.sampler.target(), samplerBinding.sampler.texture().getAsInt());
            }
         }
      }

      GlStateManager._activeTexture(previousActiveTexture);
      bindImages(this.imageBindings);
      if (SHADER_DIAGNOSTICS_ENABLED && !this.diagnosticsReported) {
         this.diagnosticsReported = true;
         this.checkSamplerTextures(shadowPass);
         this.logRenderState();
      }

      this.uploadMatrices();
      this.pipeline.updatePerDrawUniforms();
      int uniformFrame = this.pipeline.uniformFrame();
      this.bound.upload(uniformFrame != this.lastUniformFrame);
      this.lastUniformFrame = uniformFrame;
      if (this.alphaTestLocation != -1) {
         GL20.glUniform1f(this.alphaTestLocation, this.alphaTestReference);
      }

      if (this.colorModulatorLocation != -1) {
         float[] shaderColor = RenderSystem.getShaderColor();
         GL20.glUniform4f(
            this.colorModulatorLocation, shaderColor[0], shaderColor[1], shaderColor[2], shaderColor[3]
         );
      }

      if (this.glintAlphaLocation != -1) {
         GL20.glUniform1f(this.glintAlphaLocation, RenderSystem.getShaderGlintAlpha());
      }

      if (this.textureMatrixLocation != -1) {
         this.uploadMatrix4(this.textureMatrixLocation, RenderSystem.getTextureMatrix());
      }

      if (this.lightmapMatrixLocation != -1) {
         this.uploadMatrix4(this.lightmapMatrixLocation, this.scratchMatrix.identity().scale(LIGHTMAP_MATRIX_SCALE).translate(LIGHTMAP_MATRIX_TRANSLATION_X, LIGHTMAP_MATRIX_TRANSLATION_Y, LIGHTMAP_MATRIX_TRANSLATION_Z));
      }

      if (this.screenSizeLocation != -1) {
         Window window = Minecraft.getInstance().getWindow();
         GL20.glUniform2f(this.screenSizeLocation, window.getWidth(), window.getHeight());
      }

      if (this.lineWidthLocation != -1) {
         GL20.glUniform1f(this.lineWidthLocation, RenderSystem.getShaderLineWidth());
      }

      if (this.MODEL_OFFSET != null) {
         this.MODEL_OFFSET.upload();
      }
   }

   void applyBlendOverrides() {
      sg.ShaderPackProperties.BlendOverride blendOverride = this.directives.blendOverride;
      if (blendOverride != null && blendOverride.disabled) {
         GlStateManager._disableBlend();
      } else if (blendOverride != null) {
         GlStateManager._enableBlend();
         GlStateManager._blendFuncSeparate(
            blendOverride.sourceRgb,
            blendOverride.destinationRgb,
            blendOverride.sourceAlpha,
            blendOverride.destinationAlpha
         );
      }

      this.applyPerTargetBlend(false);
   }

   private void uploadMatrix4(int uniformLocation, Matrix4f matrix) {
      try (MemoryStack stack = MemoryStack.stackPush()) {
         GL20.glUniformMatrix4fv(uniformLocation, false, matrix.get(stack.mallocFloat(16)));
      }
   }

   static List<sg.ShaderPackProgram.SamplerBinding> bindSamplers(
      int programId, Map<String, sg.ShaderPackProgram.Sampler> samplers, String primarySamplerName, String programName
   ) {
      List<sg.ShaderPackProgram.SamplerBinding> samplerBindings = new ArrayList<>();
      sg.ShaderPackProgram.Sampler primarySampler = samplers.get(primarySamplerName);
      if (primarySampler != null) {
         samplerBindings.add(new sg.ShaderPackProgram.SamplerBinding(0, primarySamplerName, primarySampler));
      }

      int previousProgramId = GlStateManager._getInteger(SAMPLER_QUERY_CURRENT_PROGRAM);
      GlStateManager._glUseProgram(programId);
      int nextTextureUnit = 1;
      int activeUniformCount = GL20.glGetProgrami(programId, ACTIVE_UNIFORM_COUNT_PARAMETER);
      boolean hasWaterShadow = GL20.glGetUniformLocation(programId, WATER_SHADOW_UNIFORM_NAME) != -1;

      try (MemoryStack stack = MemoryStack.stackPush()) {
         IntBuffer arraySizeBuffer = stack.mallocInt(1);
         IntBuffer uniformTypeBuffer = stack.mallocInt(1);

         for (int uniformIndex = 0; uniformIndex < activeUniformCount; uniformIndex++) {
            String activeUniformName = GL20.glGetActiveUniform(
               programId, uniformIndex, 256, arraySizeBuffer, uniformTypeBuffer
            );
            if (isSamplerType(uniformTypeBuffer.get(0))) {
               String samplerName = activeUniformName.endsWith(SAMPLER_ARRAY_FIRST_ELEMENT_SUFFIX)
                  ? activeUniformName.substring(0, activeUniformName.length() - 3)
                  : activeUniformName;
               sg.ShaderPackProgram.Sampler sampler = samplers.get(
                  hasWaterShadow && samplerName.equals(WATER_SHADOW_SOURCE_SAMPLER_NAME) ? WATER_SHADOW_REPLACEMENT_SAMPLER_NAME : samplerName
               );
               int uniformLocation = GL20.glGetUniformLocation(programId, activeUniformName);
               if (SHADER_DIAGNOSTICS_ENABLED
                  && sampler == null
                  && uniformTypeBuffer.get(0) != SAMPLER_2D_TYPE
                  && reportedDiagnostics.add(programName + "|" + samplerName)) {
                  LOGGER.warn(UNKNOWN_NON_2D_SAMPLER_WARNING, programName, samplerName);
               }

               if (sampler == null
                  || samplerName.equals(primarySamplerName)
                  || sampler == primarySampler) {
                  GL20.glUniform1i(uniformLocation, 0);
               } else if (nextTextureUnit >= 32) {
                  LogUtils.getLogger().warn(TEXTURE_UNIT_EXHAUSTION_WARNING, programName, samplerName);
                  GL20.glUniform1i(uniformLocation, 0);
               } else {
                  GL20.glUniform1i(uniformLocation, nextTextureUnit);
                  samplerBindings.add(
                     new sg.ShaderPackProgram.SamplerBinding(nextTextureUnit, samplerName, sampler)
                  );
                  nextTextureUnit++;
               }
            }
         }
      }

      GlStateManager._glUseProgram(previousProgramId);
      return samplerBindings;
   }

   private void configureShadowComparison(String samplerName) {
      boolean comparisonEnabled = this.shadowComparisonSamplers.contains(samplerName);
      GlStateManager._texParameter(3553, SHADOW_TEXTURE_COMPARE_MODE_PARAMETER, comparisonEnabled ? SHADOW_TEXTURE_COMPARE_REFERENCE_MODE : 0);
      if (comparisonEnabled) {
         GlStateManager._texParameter(3553, SHADOW_TEXTURE_COMPARE_FUNCTION_PARAMETER, 515);
      }
   }

   private static boolean isSamplerType(int uniformType) {
      switch (uniformType) {
         case 35677:
         case 35678:
         case 35679:
         case 35680:
         case 35681:
         case 35682:
         case 35683:
         case 35684:
         case 36288:
         case 36289:
         case 36290:
         case 36291:
         case 36292:
         case 36293:
         case 36297:
         case 36298:
         case 36299:
         case 36300:
         case 36301:
         case 36302:
         case 36303:
         case 36305:
         case 36306:
         case 36307:
         case 36308:
         case 36309:
         case 36310:
         case 36311:
         case 37128:
         case 37131:
            return true;
         default:
            return false;
      }
   }

   private ShaderPackProgram(
      int programId,
      String programName,
      sg.ShaderProgramDirectives programDirectives,
      sg.ShaderUniformStore.BoundUniforms boundUniforms,
      List<sg.ShaderPackProgram.SamplerBinding> samplerBindings,
      sg.ShaderPackPipeline shaderPipeline,
      sg.ShaderRenderKey renderKey,
      boolean composite,
      boolean finalPass,
      String vertexSource,
      String fragmentSource,
      String[] attributeLayout
   ) {
      super(programId);
      this.defaultAttributeLocations = findDefaultAttributes(programId, attributeLayout);
      this.shadowComparisonSamplers = findShadowComparisonSamplers(vertexSource, fragmentSource);
      this.name = programName;
      this.directives = programDirectives;
      this.bound = boundUniforms;
      this.samplerBindings = samplerBindings;
      this.imageBindings = bindImageUniforms(programId, shaderPipeline.imageSources());
      this.pipeline = shaderPipeline;
      this.renderKey = renderKey;
      this.composite = composite;
      this.finalPass = finalPass;
      this.vertexSource = vertexSource;
      this.fragmentSource = fragmentSource;
      this.alphaTestReference = programDirectives.alphaTest != null
         ? programDirectives.alphaTest.reference
         : (renderKey == null ? DEFAULT_ALPHA_TEST_REFERENCE : renderKey.alpha.threshold);
      this.alphaTestLocation = Uniform.glGetUniformLocation(programId, ALPHA_TEST_UNIFORM_NAME);
      this.modelViewLocation = Uniform.glGetUniformLocation(programId, MODEL_VIEW_UNIFORM_NAME);
      this.inverseModelViewLocation = Uniform.glGetUniformLocation(programId, INVERSE_MODEL_VIEW_UNIFORM_NAME);
      this.projectionLocation = Uniform.glGetUniformLocation(programId, PROJECTION_UNIFORM_NAME);
      this.inverseProjectionLocation = Uniform.glGetUniformLocation(programId, INVERSE_PROJECTION_UNIFORM_NAME);
      this.normalMatrixLocation = Uniform.glGetUniformLocation(programId, NORMAL_MATRIX_UNIFORM_NAME);
      this.textureMatrixLocation = Uniform.glGetUniformLocation(programId, TEXTURE_MATRIX_UNIFORM_NAME);
      this.lightmapMatrixLocation = Uniform.glGetUniformLocation(programId, LIGHTMAP_TEXTURE_MATRIX_UNIFORM_NAME);
      this.colorModulatorLocation = Uniform.glGetUniformLocation(programId, COLOR_MODULATOR_UNIFORM_NAME);
      this.glintAlphaLocation = Uniform.glGetUniformLocation(programId, GLINT_ALPHA_UNIFORM_NAME);
      this.screenSizeLocation = Uniform.glGetUniformLocation(programId, SCREEN_SIZE_UNIFORM_NAME);
      this.lineWidthLocation = Uniform.glGetUniformLocation(programId, LINE_WIDTH_UNIFORM_NAME);
      int modelOffsetLocation = Uniform.glGetUniformLocation(programId, MODEL_OFFSET_LOCATION_UNIFORM_NAME);
      if (modelOffsetLocation != -1) {
         Uniform modelOffsetUniform = new Uniform(MODEL_OFFSET_CREATED_UNIFORM_NAME, 6, 3);
         modelOffsetUniform.setLocation(modelOffsetLocation);
         this.registerUniform(modelOffsetUniform);
         this.MODEL_OFFSET = modelOffsetUniform;
      }
   }

   boolean isComposite() {
      return this.composite;
   }

   private void uploadMatrices() {
      Matrix4f modelViewMatrix = this.modelView;
      Matrix4f projectionMatrix = this.projection;
      if (this.modelViewLocation != -1) {
         this.uploadMatrix4(this.modelViewLocation, modelViewMatrix);
      }

      if (this.inverseModelViewLocation != -1) {
         this.uploadMatrix4(this.inverseModelViewLocation, this.scratchMatrix.set(modelViewMatrix).invert());
      }

      if (this.projectionLocation != -1) {
         this.uploadMatrix4(this.projectionLocation, projectionMatrix);
      }

      if (this.inverseProjectionLocation != -1) {
         this.uploadMatrix4(this.inverseProjectionLocation, this.scratchMatrix.set(projectionMatrix).invert());
      }

      if (this.normalMatrixLocation != -1) {
         this.normalMatrix.set(modelViewMatrix).invert().transpose();

         try (MemoryStack stack = MemoryStack.stackPush()) {
            GL20.glUniformMatrix3fv(this.normalMatrixLocation, false, this.normalMatrix.get(stack.mallocFloat(9)));
         }
      }
   }

   private void checkSamplerTextures(boolean shadowPass) {
      int previousActiveTexture = GlStateManager._getActiveTexture();

      for (sg.ShaderPackProgram.SamplerBinding samplerBinding : this.samplerBindings) {
         if (!shadowPass || !samplerBinding.sampler.shadowTarget()) {
            int textureId = samplerBinding.sampler.texture().getAsInt();
            boolean emptyTexture = textureId == 0 || !GL11.glIsTexture(textureId);
            if (!emptyTexture) {
               GlStateManager._activeTexture(DIAGNOSTIC_TEXTURE_UNIT_BASE + samplerBinding.unit);
               emptyTexture = GL11.glGetTexLevelParameteri(samplerBinding.sampler.target(), 0, 4096) == 0;
            }

            if (emptyTexture && reportedDiagnostics.add(this.pipeline.describeIdentity() + "|" + this.name + "|" + this.renderKey + "|" + samplerBinding.name)) {
               LOGGER.warn(
                  EMPTY_SAMPLER_TEXTURE_WARNING,
                  this.pipeline.describeIdentity(),
                  this.name,
                  this.renderKey == null ? EMPTY_TEXTURE_WARNING_MISSING_RENDER_KEY : this.renderKey.name().toLowerCase(Locale.ROOT),
                  samplerBinding.name,
                  samplerBinding.unit,
                  textureId
               );
            }
         }
      }

      GlStateManager._activeTexture(previousActiveTexture);
   }

   sg.ShaderRenderKey getRenderKey() {
      return this.renderKey;
   }

   @Override
   public void setDefaultUniforms(
      VertexFormat.Mode mode, Matrix4f modelViewMatrix, Matrix4f projectionMatrix, Window window
   ) {
      this.modelView.set(modelViewMatrix);
      this.projection.set(projectionMatrix);
   }

   static void configureParallelCompilation() {
      if (!parallelCompileConfigured) {
         parallelCompileConfigured = true;
         GLCapabilities capabilities = GL.getCapabilities();
         if (capabilities.GL_KHR_parallel_shader_compile) {
            KHRParallelShaderCompile.glMaxShaderCompilerThreadsKHR(-1);
         } else if (capabilities.GL_ARB_parallel_shader_compile) {
            ARBParallelShaderCompile.glMaxShaderCompilerThreadsARB(-1);
         }
      }
   }

   static void bindImages(List<sg.ShaderPackProgram.ImageBinding> imageBindings) {
      for (sg.ShaderPackProgram.ImageBinding imageBinding : imageBindings) {
         GL42.glBindImageTexture(
            imageBinding.unit(),
            imageBinding.image().texture().getAsInt(),
            0,
            true,
            0,
            IMAGE_READ_WRITE_ACCESS,
            imageBinding.image().internalFormat()
         );
      }
   }

   static sg.ShaderPackProgram compile(
      String programName,
      String vertexSource,
      String fragmentSource,
      sg.ShaderProgramDirectives programDirectives,
      String[] attributeLayout,
      Map<String, sg.ShaderPackProgram.Sampler> samplers,
      String primarySamplerName,
      sg.ShaderUniformStore uniformStore,
      sg.ShaderPackPipeline shaderPipeline,
      sg.ShaderRenderKey renderKey,
      boolean composite,
      boolean finalPass
   ) {
      return beginCompilation(
            programName,
            vertexSource,
            fragmentSource,
            programDirectives,
            attributeLayout,
            samplers,
            primarySamplerName,
            uniformStore,
            shaderPipeline,
            renderKey,
            composite,
            finalPass
         )
         .finish();
   }

   private static int[] findDefaultAttributes(int programId, String[] attributeLayout) {
      Set<String> providedAttributes = new HashSet<>();
      if (attributeLayout != null) {
         for (String attributeName : attributeLayout) {
            if (attributeName != null) {
               providedAttributes.add(attributeName);
            }
         }
      }

      int[] defaultLocations = new int[3];

      for (int attributeIndex = 0; attributeIndex < DEFAULT_ATTRIBUTES.length; attributeIndex++) {
         defaultLocations[attributeIndex] = providedAttributes.contains(PROVIDED_ATTRIBUTES[attributeIndex])
            ? -1
            : GL20.glGetAttribLocation(programId, DEFAULT_ATTRIBUTES[attributeIndex]);
      }

      return defaultLocations;
   }

   void applyViewport(int targetWidth, int targetHeight) {
      float viewportScale = this.directives.viewportScale;
      GlStateManager._viewport(
         (int)(targetWidth * this.directives.viewportX),
         (int)(targetHeight * this.directives.viewportY),
         Math.max(1, (int)(targetWidth * viewportScale)),
         Math.max(1, (int)(targetHeight * viewportScale))
      );
   }

   private static Set<String> findShadowComparisonSamplers(String vertexSource, String fragmentSource) {
      Set<String> comparisonSamplers = new HashSet<>();
      Matcher samplerMatcher = SHADOW_SAMPLER_PATTERN.matcher(vertexSource + "\n" + fragmentSource);

      while (samplerMatcher.find()) {
         comparisonSamplers.add(samplerMatcher.group(1));
      }

      return comparisonSamplers;
   }

   sg.ShaderProgramDirectives getDirectives() {
      return this.directives;
   }

   @Override
   public void clear() {
      RenderSystem.assertOnRenderThread();
      GlStateManager._glUseProgram(0);
      this.pipeline.afterProgramClear(this);
   }

   String getName() {
      return this.name;
   }

   private void logRenderState() {
      if (reportedDiagnostics.add("state|" + this.pipeline.describeIdentity() + "|" + this.name + "|" + this.renderKey)) {
         int[] viewport = new int[4];
         GL11.glGetIntegerv(2978, viewport);
         ByteBuffer colorWriteMaskBuffer = MemoryUtil.memAlloc(4);
         GL11.glGetBooleanv(3107, colorWriteMaskBuffer);
         boolean depthWriteMask = GL11.glGetBoolean(2930);
         MemoryUtil.memFree(colorWriteMaskBuffer);
         LOGGER.warn(
            RENDER_STATE_WARNING,
            this.pipeline.describeIdentity(),
            this.name,
            this.renderKey == null ? RENDER_STATE_MISSING_RENDER_KEY : this.renderKey.name().toLowerCase(Locale.ROOT),
            Arrays.toString(this.directives.drawBuffers),
            GL11.glIsEnabled(2929),
            depthWriteMask,
            GL11.glGetInteger(2932),
            colorWriteMaskBuffer.get(0) != 0,
            GL11.glIsEnabled(3089),
            viewport[0],
            viewport[1],
            viewport[2],
            viewport[3],
            GL11.glGetInteger(FRAMEBUFFER_BINDING_PARAMETER),
            GL30.glCheckFramebufferStatus(GL_FRAMEBUFFER_STATUS_TARGET),
            GL11.glGetInteger(DRAW_BUFFER_ZERO_PARAMETER)
         );
      }
   }

   private static String formatErrorSourceLines(String shaderSource, String compilerLog) {
      Matcher lineMatcher = Pattern.compile(SHADER_ERROR_LINE_PATTERN).matcher(compilerLog);
      String[] sourceLines = shaderSource.split(ERROR_SOURCE_LINE_SPLIT_PATTERN, -1);
      StringBuilder formattedLines = new StringBuilder();
      Set<Integer> reportedLineNumbers = new TreeSet<>();

      while (lineMatcher.find() && reportedLineNumbers.size() < 3) {
         String lineNumberText = lineMatcher.group(1) != null
            ? lineMatcher.group(1)
            : lineMatcher.group(2);
         int lineNumber = Integer.parseInt(lineNumberText);
         if (reportedLineNumbers.add(lineNumber)
            && lineNumber >= 1
            && lineNumber <= sourceLines.length) {
            formattedLines.append(ERROR_SOURCE_LINE_PREFIX)
               .append(lineNumber)
               .append(ERROR_LINE_NUMBER_SEPARATOR)
               .append(sourceLines[lineNumber - 1].trim());
         }
      }

      return formattedLines.toString();
   }

   static List<sg.ShaderPackProgram.ImageBinding> bindImageUniforms(int programId, Map<String, sg.ShaderPackProgram.ImageSource> imageSources) {
      List<sg.ShaderPackProgram.ImageBinding> imageBindings = new ArrayList<>();
      if (imageSources.isEmpty()) {
         return imageBindings;
      }

      int previousProgramId = GlStateManager._getInteger(IMAGE_QUERY_CURRENT_PROGRAM);
      GlStateManager._glUseProgram(programId);
      int nextImageUnit = 0;

      for (Entry<String, sg.ShaderPackProgram.ImageSource> imageEntry : imageSources.entrySet()) {
         int uniformLocation = GL20.glGetUniformLocation(programId, imageEntry.getKey());
         if (uniformLocation != -1) {
            GL20.glUniform1i(uniformLocation, nextImageUnit);
            imageBindings.add(new sg.ShaderPackProgram.ImageBinding(nextImageUnit, imageEntry.getValue()));
            nextImageUnit++;
         }
      }

      GlStateManager._glUseProgram(previousProgramId);
      return imageBindings;
   }

   static sg.ShaderPackProgram.PendingCompilation beginCompilation(
      String programName,
      String vertexSource,
      String fragmentSource,
      sg.ShaderProgramDirectives programDirectives,
      String[] attributeLayout,
      Map<String, sg.ShaderPackProgram.Sampler> samplers,
      String primarySamplerName,
      sg.ShaderUniformStore uniformStore,
      sg.ShaderPackPipeline shaderPipeline,
      sg.ShaderRenderKey renderKey,
      boolean composite,
      boolean finalPass
   ) {
      int vertexShaderId = GlStateManager.glCreateShader(VERTEX_SHADER_STAGE);
      GlStateManager.glShaderSource(vertexShaderId, vertexSource);
      GlStateManager.glCompileShader(vertexShaderId);
      int fragmentShaderId = GlStateManager.glCreateShader(FRAGMENT_SHADER_STAGE);
      GlStateManager.glShaderSource(fragmentShaderId, fragmentSource);
      GlStateManager.glCompileShader(fragmentShaderId);
      int programId = GlStateManager.glCreateProgram();
      GlStateManager.glAttachShader(programId, vertexShaderId);
      GlStateManager.glAttachShader(programId, fragmentShaderId);

      for (int attributeIndex = 0; attributeIndex < attributeLayout.length; attributeIndex++) {
         if (attributeLayout[attributeIndex] != null) {
            GL20.glBindAttribLocation(programId, attributeIndex, attributeLayout[attributeIndex]);
         }
      }

      GlStateManager.glLinkProgram(programId);
      return new sg.ShaderPackProgram.PendingCompilation(
         programName,
         vertexSource,
         fragmentSource,
         programDirectives,
         samplers,
         primarySamplerName,
         uniformStore,
         shaderPipeline,
         renderKey,
         composite,
         finalPass,
         vertexShaderId,
         fragmentShaderId,
         programId,
         attributeLayout
      );
   }

   boolean isFinalPass() {
      return this.finalPass;
   }

   record SamplerBinding(int unit, String name, sg.ShaderPackProgram.Sampler sampler) {
   }

   record ImageBinding(int unit, sg.ShaderPackProgram.ImageSource image) {
   }

   record ImageSource(IntSupplier texture, int internalFormat, int target) {
   }

   record PendingCompilation(
      String name,
      String vertexSource,
      String fragmentSource,
      sg.ShaderProgramDirectives directives,
      Map<String, sg.ShaderPackProgram.Sampler> samplers,
      String primary,
      sg.ShaderUniformStore store,
      sg.ShaderPackPipeline pipeline,
      sg.ShaderRenderKey key,
      boolean composite,
      boolean finalPass,
      int vertex,
      int fragment,
      int program,
      String[] layout
   ) {
      sg.ShaderPackProgram finish() {
         String compilationError = null;
         if (GlStateManager.glGetShaderi(this.vertex, 35713) == 0) {
            String vertexCompilerLog = GlStateManager.glGetShaderInfoLog(this.vertex, 32768);
            compilationError = "Шейдер "
               + this.name
               + ".vsh не скомпилировался: "
               + vertexCompilerLog
               + sg.ShaderPackProgram.formatErrorSourceLines(this.vertexSource, vertexCompilerLog);
         } else if (GlStateManager.glGetShaderi(this.fragment, 35713) == 0) {
            String fragmentCompilerLog = GlStateManager.glGetShaderInfoLog(this.fragment, 32768);
            compilationError = "Шейдер "
               + this.name
               + ".fsh не скомпилировался: "
               + fragmentCompilerLog
               + sg.ShaderPackProgram.formatErrorSourceLines(this.fragmentSource, fragmentCompilerLog);
         } else if (GlStateManager.glGetProgrami(this.program, 35714) == 0) {
            compilationError = "Программа " + this.name + " не слинковалась: " + GlStateManager.glGetProgramInfoLog(this.program, 32768);
         }

         GlStateManager.glDeleteShader(this.vertex);
         GlStateManager.glDeleteShader(this.fragment);
         if (compilationError != null) {
            GlStateManager.glDeleteProgram(this.program);
            throw new IllegalStateException(compilationError);
         } else {
            List<sg.ShaderPackProgram.SamplerBinding> samplerBindings = sg.ShaderPackProgram.bindSamplers(this.program, this.samplers, this.primary, this.name);
            return new sg.ShaderPackProgram(
               this.program,
               this.name,
               this.directives,
               this.store.bind(this.program),
               samplerBindings,
               this.pipeline,
               this.key,
               this.composite,
               this.finalPass,
               this.vertexSource,
               this.fragmentSource,
               this.layout
            );
         }
      }
   }

   record Sampler(IntSupplier texture, boolean shadowTarget, int target) {
      static sg.ShaderPackProgram.Sampler of(IntSupplier textureSupplier) {
         return new sg.ShaderPackProgram.Sampler(textureSupplier, false, 3553);
      }

      static sg.ShaderPackProgram.Sampler shadow(IntSupplier textureSupplier) {
         return new sg.ShaderPackProgram.Sampler(textureSupplier, true, 3553);
      }
   }
}

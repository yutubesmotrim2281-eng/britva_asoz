package sg;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.logging.LogUtils;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL43;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

final class ShaderPackComputeProgram implements AutoCloseable {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final boolean DIAGNOSTICS_ENABLED = Boolean.getBoolean(sg.ShaderPackComputeProgram.DIAGNOSTICS_PROPERTY);
   private final int programId;
   private final String name;
   private final sg.ShaderUniformStore.BoundUniforms uniforms;
   private final List<sg.ShaderPackProgram.SamplerBinding> samplerBindings;
   private final List<sg.ShaderPackProgram.ImageBinding> imageBindings;
   private final sg.ShaderPackPipeline pipeline;
   private final int[] explicitWorkGroups;
   private final float[] relativeWorkGroups;
   private final int[] localGroupSize = new int[3];
   private boolean diagnosticsReported;
   private static final int DIAGNOSTIC_TEXEL_LIMIT_INT = 4000000;
   private static final int GL_COMPUTE_WORK_GROUP_SIZE = 33383;
   private static final int GL_COMPUTE_SHADER = 37305;
   private static final int GL_COMPILE_STATUS = 35713;
   private static final int SHADER_INFO_LOG_LIMIT = 32768;
   private static final int GL_LINK_STATUS = 35714;
   private static final int PROGRAM_INFO_LOG_LIMIT = 32768;
   private static final int GL_TEXTURE0 = 33984;
   private static final String DISPATCH_DIAGNOSTIC_FORMAT = "Шейдерпак: проверка вычислений {} сетка {}x{}x{} локально {}x{}x{} образов {} сэмплеров {}";
   private static final int GL_TEXTURE_DEPTH = 32881;
   private static final String EMPTY_IMAGE_DIAGNOSTIC_FORMAT = "Шейдерпак: проверка вычислений {} — образ {} пуст";
   private static final long DIAGNOSTIC_TEXEL_LIMIT = 4000000L;
   private static final String OVERSIZED_IMAGE_DIAGNOSTIC_FORMAT = "Шейдерпак: проверка вычислений {} — образ {}x{}x{} слишком велик для разбора";
   private static final int GL_RGBA_INTEGER = 36249;
   private static final int INITIAL_INTEGER_MINIMUM = Integer.MAX_VALUE;
   private static final int INITIAL_INTEGER_MAXIMUM = Integer.MIN_VALUE;
   private static final String INTEGER_IMAGE_DIAGNOSTIC_FORMAT = "Шейдерпак: проверка вычислений {} — целый образ {}x{}x{}: ненулевых {}, от {} до {}";
   private static final float INITIAL_FLOAT_MINIMUM = Float.MAX_VALUE;
   private static final float INITIAL_FLOAT_MAXIMUM = -Float.MAX_VALUE;
   private static final String RIGHT_COLUMN_VALUE_FORMAT = "%.3g";
   private static final String FLOAT_IMAGE_DIAGNOSTIC_FORMAT = "Шейдерпак: проверка вычислений {} — образ {}x{}x{}: NaN/бесконечностей {}, от {} до {}, правый столбец:{}";
   private static final String DIAGNOSTICS_PROPERTY = "britva.shaders.check";

   @Override
   public void close() {
      GlStateManager.glDeleteProgram(this.programId);
   }

   private static int workGroupCount(double size, int localGroupSize) {
      return localGroupSize <= 0 ? 1 : (int)Math.ceil(size / localGroupSize);
   }

   private ShaderPackComputeProgram(
      int programId,
      String name,
      sg.ShaderUniformStore.BoundUniforms uniforms,
      List<sg.ShaderPackProgram.SamplerBinding> samplerBindings,
      List<sg.ShaderPackProgram.ImageBinding> imageBindings,
      sg.ShaderPackPipeline pipeline,
      int[] explicitWorkGroups,
      float[] relativeWorkGroups
   ) {
      this.programId = programId;
      this.name = name;
      this.uniforms = uniforms;
      this.samplerBindings = samplerBindings;
      this.imageBindings = imageBindings;
      this.pipeline = pipeline;
      this.explicitWorkGroups = explicitWorkGroups;
      this.relativeWorkGroups = relativeWorkGroups;
      GL20.glGetProgramiv(programId, GL_COMPUTE_WORK_GROUP_SIZE, this.localGroupSize);
   }

   void dispatch(int width, int height) {
      GlStateManager._glUseProgram(this.programId);
      int previousTextureUnit = GlStateManager._getActiveTexture();

      for (sg.ShaderPackProgram.SamplerBinding samplerBinding : this.samplerBindings) {
         GlStateManager._activeTexture(GL_TEXTURE0 + samplerBinding.unit());
         if (samplerBinding.sampler().target() == 3553) {
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(samplerBinding.sampler().texture().getAsInt());
         } else {
            GL11.glBindTexture(samplerBinding.sampler().target(), samplerBinding.sampler().texture().getAsInt());
         }
      }

      GlStateManager._activeTexture(previousTextureUnit);
      sg.ShaderPackProgram.bindImages(this.imageBindings);
      this.pipeline.updatePerDrawUniforms();
      this.uniforms.upload(true);
      int groupsZ;
      int groupsX;
      int groupsY;
      if (this.explicitWorkGroups != null) {
         groupsX = this.explicitWorkGroups[0];
         groupsY = this.explicitWorkGroups[1];
         groupsZ = this.explicitWorkGroups[2];
      } else if (this.relativeWorkGroups != null) {
         groupsX = workGroupCount(Math.ceil(width * this.relativeWorkGroups[0]), this.localGroupSize[0]);
         groupsY = workGroupCount(Math.ceil(height * this.relativeWorkGroups[1]), this.localGroupSize[1]);
         groupsZ = 1;
      } else {
         groupsX = workGroupCount(width, this.localGroupSize[0]);
         groupsY = workGroupCount(height, this.localGroupSize[1]);
         groupsZ = 1;
      }

      GL43.glDispatchCompute(Math.max(1, groupsX), Math.max(1, groupsY), Math.max(1, groupsZ));
      GlStateManager._glUseProgram(0);
      if (DIAGNOSTICS_ENABLED && !this.diagnosticsReported) {
         this.diagnosticsReported = true;
         this.logDispatch(groupsX, groupsY, groupsZ);
      }
   }

   String getName() {
      return this.name;
   }

   static sg.ShaderPackComputeProgram compile(
      sg.ComputeProgramSource source,
      Map<String, sg.ShaderPackProgram.Sampler> samplers,
      String stageName,
      sg.ShaderUniformStore uniforms,
      sg.ShaderPackPipeline pipeline
   ) {
      int shaderId = GlStateManager.glCreateShader(GL_COMPUTE_SHADER);
      GlStateManager.glShaderSource(shaderId, source.source());
      GlStateManager.glCompileShader(shaderId);
      if (GlStateManager.glGetShaderi(shaderId, GL_COMPILE_STATUS) == 0) {
         String shaderLog = GlStateManager.glGetShaderInfoLog(shaderId, SHADER_INFO_LOG_LIMIT);
         GlStateManager.glDeleteShader(shaderId);
         throw new IllegalStateException("Вычислительный шейдер " + source.name() + " не скомпилировался: " + shaderLog);
      } else {
         int programId = GlStateManager.glCreateProgram();
         GlStateManager.glAttachShader(programId, shaderId);
         GlStateManager.glLinkProgram(programId);
         GlStateManager.glDeleteShader(shaderId);
         if (GlStateManager.glGetProgrami(programId, GL_LINK_STATUS) == 0) {
            String linkLog = GlStateManager.glGetProgramInfoLog(programId, PROGRAM_INFO_LOG_LIMIT);
            GlStateManager.glDeleteProgram(programId);
            throw new IllegalStateException("Вычислительная программа " + source.name() + " не слинковалась: " + linkLog);
         } else {
            List<sg.ShaderPackProgram.SamplerBinding> samplerBindings = sg.ShaderPackProgram.bindSamplers(
               programId, samplers, stageName, source.name()
            );
            List<sg.ShaderPackProgram.ImageBinding> imageBindings = sg.ShaderPackProgram.bindImageUniforms(programId, pipeline.imageSources());
            return new sg.ShaderPackComputeProgram(
               programId,
               source.name(),
               uniforms.bind(programId),
               samplerBindings,
               imageBindings,
               pipeline,
               source.groups(),
               source.relative()
            );
         }
      }
   }

   private void logDispatch(int groupsX, int groupsY, int groupsZ) {
      GL11.glFinish();
      LOGGER.warn(
         DISPATCH_DIAGNOSTIC_FORMAT,
         this.name,
         groupsX,
         groupsY,
         groupsZ,
         this.localGroupSize[0],
         this.localGroupSize[1],
         this.localGroupSize[2],
         this.imageBindings.size(),
         this.samplerBindings.size()
      );

      for (sg.ShaderPackProgram.ImageBinding imageBinding : this.imageBindings) {
         this.logImageContents(imageBinding);
      }
   }

   private void logImageContents(sg.ShaderPackProgram.ImageBinding imageBinding) {
      int textureId = imageBinding.image().texture().getAsInt();
      int target = imageBinding.image().target();
      boolean integerFormat = sg.ShaderTextureFormats.isIntegerFormat(imageBinding.image().internalFormat());
      GL11.glBindTexture(target, textureId);
      int width = GL11.glGetTexLevelParameteri(target, 0, 4096);
      int height = Math.max(1, GL11.glGetTexLevelParameteri(target, 0, 4097));
      int depth = Math.max(1, GL11.glGetTexLevelParameteri(target, 0, GL_TEXTURE_DEPTH));
      if (width <= 0) {
         LOGGER.warn(EMPTY_IMAGE_DIAGNOSTIC_FORMAT, this.name, textureId);
         GL11.glBindTexture(target, 0);
      } else {
         long texelCount = (long)width * height * depth;
         if (texelCount > DIAGNOSTIC_TEXEL_LIMIT) {
            LOGGER.warn(OVERSIZED_IMAGE_DIAGNOSTIC_FORMAT, this.name, width, height, depth);
            GL11.glBindTexture(target, 0);
         } else {
            int componentCount = (int)texelCount * 4;
            if (integerFormat) {
               IntBuffer integerPixels = MemoryUtil.memAllocInt(componentCount);

               try {
                  GL11.glGetTexImage(target, 0, GL_RGBA_INTEGER, 5124, integerPixels);
                  int nonzeroComponents = 0;
                  int integerMinimum = INITIAL_INTEGER_MINIMUM;
                  int integerMaximum = INITIAL_INTEGER_MAXIMUM;

                  for (int integerIndex = 0; integerIndex < componentCount; integerIndex++) {
                     int integerValue = integerPixels.get(integerIndex);
                     nonzeroComponents += integerValue != 0 ? 1 : 0;
                     integerMinimum = Math.min(integerMinimum, integerValue);
                     integerMaximum = Math.max(integerMaximum, integerValue);
                  }

                  LOGGER.warn(
                     INTEGER_IMAGE_DIAGNOSTIC_FORMAT,
                     this.name,
                     width,
                     height,
                     depth,
                     nonzeroComponents,
                     integerMinimum,
                     integerMaximum
                  );
               } finally {
                  MemoryUtil.memFree(integerPixels);
                  GL11.glBindTexture(target, 0);
               }
            } else {
               FloatBuffer floatPixels = MemoryUtil.memAllocFloat(componentCount);

               try {
                  GL11.glGetTexImage(target, 0, 6408, 5126, floatPixels);
                  int nonfiniteComponents = 0;
                  float floatMinimum = INITIAL_FLOAT_MINIMUM;
                  float floatMaximum = INITIAL_FLOAT_MAXIMUM;

                  for (int floatIndex = 0; floatIndex < componentCount; floatIndex++) {
                     float floatValue = floatPixels.get(floatIndex);
                     if (!Float.isNaN(floatValue) && !Float.isInfinite(floatValue)) {
                        floatMinimum = Math.min(floatMinimum, floatValue);
                        floatMaximum = Math.max(floatMaximum, floatValue);
                     } else {
                        nonfiniteComponents++;
                     }
                  }

                  StringBuilder rightColumn = new StringBuilder();

                  for (int row = 2;
                     row < 12 && row < height;
                     row++
                  ) {
                     int rightColumnIndex = (row * width + (width - 1)) * 4;
                     rightColumn.append(' ')
                        .append(String.format(Locale.ROOT, RIGHT_COLUMN_VALUE_FORMAT, floatPixels.get(rightColumnIndex)));
                  }

                  LOGGER.warn(
                     FLOAT_IMAGE_DIAGNOSTIC_FORMAT,
                     this.name,
                     width,
                     height,
                     depth,
                     nonfiniteComponents,
                     floatMinimum,
                     floatMaximum,
                     rightColumn
                  );
               } finally {
                  MemoryUtil.memFree(floatPixels);
                  GL11.glBindTexture(target, 0);
               }
            }
         }
      }
   }
}

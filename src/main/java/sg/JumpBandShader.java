package sg;

import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.ShaderProgramConfig;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class JumpBandShader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation VERTEX_ID = ResourceLocation.withDefaultNamespace(sg.JumpBandShader.VERTEX_RESOURCE_PATH);
   private static final ResourceLocation FRAGMENT_ID = ResourceLocation.withDefaultNamespace(sg.JumpBandShader.FRAGMENT_RESOURCE_PATH);
   private static final List<ShaderProgramConfig.Uniform> UNIFORMS = List.of(
      uniform(sg.JumpBandShader.MODEL_VIEW_UNIFORM_NAME, sg.JumpBandShader.MODEL_VIEW_UNIFORM_TYPE, 16), uniform(sg.JumpBandShader.PROJECTION_UNIFORM_NAME, sg.JumpBandShader.PROJECTION_UNIFORM_TYPE, 16), uniform(sg.JumpBandShader.BAND_SIGMA_UNIFORM_NAME, sg.JumpBandShader.BAND_SIGMA_UNIFORM_TYPE, 1)
   );
   private static final String VERTEX_SOURCE = "        #version 150\n        in vec3 Position;\n        in vec2 UV0;\n        in vec4 Color;\n        uniform mat4 ModelViewMat;\n        uniform mat4 ProjMat;\n        out vec4 tint;\n        out vec2 band;\n        void main()\n        {\n            gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n            tint = Color;\n            band = UV0;\n        }\n";
   private static final String FRAGMENT_SOURCE = "        #version 150\n        uniform float BandSigma;\n        in vec4 tint;\n        in vec2 band;\n        out vec4 fragColor;\n\n        void main()\n        {\n            float u = band.x * BandSigma;\n            float w = exp(-u * u);\n\n            // Побелка сердцевины кубом от веса: узкая раскалённая нитка внутри полосы, а не белое\n            // пятно на всю ширину. Внутренняя половина чуть спокойнее наружной — гребень должен\n            // читаться передним краем волны, а не симметричной лентой.\n            float hot = clamp(w * w * w * band.y * (band.x < 0.0 ? 0.75 : 1.0), 0.0, 1.0);\n            fragColor = vec4(mix(tint.rgb, vec3(1.0), hot), tint.a * w);\n        }\n";
   @Nullable
   private static CompiledShaderProgram shader;
   private static boolean failed;
   private static float bandSigma = sg.JumpBandShader.DEFAULT_BAND_SIGMA;
   private static final float MIN_BAND_SIGMA = 0.1F;
   private static final String BAND_SIGMA_UNIFORM = "BandSigma";
   private static final String ACTIVE_VERTEX_SOURCE = "        #version 150\n        in vec3 Position;\n        in vec2 UV0;\n        in vec4 Color;\n        uniform mat4 ModelViewMat;\n        uniform mat4 ProjMat;\n        out vec4 tint;\n        out vec2 band;\n        void main()\n        {\n            gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n            tint = Color;\n            band = UV0;\n        }\n";
   private static final String ACTIVE_FRAGMENT_SOURCE = "        #version 150\n        uniform float BandSigma;\n        in vec4 tint;\n        in vec2 band;\n        out vec4 fragColor;\n\n        void main()\n        {\n            float u = band.x * BandSigma;\n            float w = exp(-u * u);\n\n            // Побелка сердцевины кубом от веса: узкая раскалённая нитка внутри полосы, а не белое\n            // пятно на всю ширину. Внутренняя половина чуть спокойнее наружной — гребень должен\n            // читаться передним краем волны, а не симметричной лентой.\n            float hot = clamp(w * w * w * band.y * (band.x < 0.0 ? 0.75 : 1.0), 0.0, 1.0);\n            fragColor = vec4(mix(tint.rgb, vec3(1.0), hot), tint.a * w);\n        }\n";
   private static final String COMPILE_FAILURE_MESSAGE = "Не удалось собрать шейдер полосы колец прыжка";
   private static final String VERTEX_RESOURCE_PATH = "britva/fx_jump_band_vertex";
   private static final String FRAGMENT_RESOURCE_PATH = "britva/fx_jump_band_fragment";
   private static final String MODEL_VIEW_UNIFORM_NAME = "ModelViewMat";
   private static final String MODEL_VIEW_UNIFORM_TYPE = "matrix4x4";
   private static final String PROJECTION_UNIFORM_NAME = "ProjMat";
   private static final String PROJECTION_UNIFORM_TYPE = "matrix4x4";
   private static final String BAND_SIGMA_UNIFORM_NAME = "BandSigma";
   private static final String BAND_SIGMA_UNIFORM_TYPE = "float";
   private static final float DEFAULT_BAND_SIGMA = 2.4F;

   public static boolean isAvailable() {
      return loadShader() != null;
   }

   @Nullable
   private static CompiledShaderProgram loadShader() {
      if (shader == null && !failed) {
         RenderSystem.assertOnRenderThread();
         CompiledShader vertexShader = null;
         CompiledShader fragmentShader = null;

         try {
            vertexShader = CompiledShader.compile(VERTEX_ID, CompiledShader.Type.VERTEX, ACTIVE_VERTEX_SOURCE);
            fragmentShader = CompiledShader.compile(FRAGMENT_ID, CompiledShader.Type.FRAGMENT, ACTIVE_FRAGMENT_SOURCE);
            CompiledShaderProgram program = CompiledShaderProgram.link(
               vertexShader, fragmentShader, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR
            );
            program.setupUniforms(UNIFORMS, List.of());
            shader = program;
         } catch (Exception compileFailure) {
            failed = true;
            LOGGER.error(COMPILE_FAILURE_MESSAGE, compileFailure);
         } finally {
            if (vertexShader != null) {
               vertexShader.close();
            }

            if (fragmentShader != null) {
               fragmentShader.close();
            }
         }
      }

      return shader;
   }

   private static ShaderProgramConfig.Uniform uniform(String name, String type, int componentCount) {
      return new ShaderProgramConfig.Uniform(name, type, componentCount, List.of(0.0F));
   }

   @Nullable
   public static CompiledShaderProgram getShader() {
      CompiledShaderProgram program = loadShader();
      if (program != null) {
         program.safeGetUniform(BAND_SIGMA_UNIFORM).set(bandSigma);
      }

      return program;
   }

   public static void setBandSigma(float requestedBandSigma) {
      bandSigma = Math.max(MIN_BAND_SIGMA, requestedBandSigma);
   }

   private JumpBandShader() {
   }
}

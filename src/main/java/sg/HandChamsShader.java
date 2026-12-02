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

public final class HandChamsShader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation VERTEX_ID = ResourceLocation.withDefaultNamespace(sg.HandChamsShader.VERTEX_RESOURCE_PATH);
   private static final ResourceLocation FRAGMENT_ID = ResourceLocation.withDefaultNamespace(sg.HandChamsShader.FRAGMENT_RESOURCE_PATH);
   private static final List<ShaderProgramConfig.Sampler> SAMPLERS = List.of(
      new ShaderProgramConfig.Sampler(sg.HandChamsShader.SKIN_SAMPLER_NAME), new ShaderProgramConfig.Sampler(sg.HandChamsShader.BACKGROUND_SAMPLER_NAME)
   );
   private static final List<ShaderProgramConfig.Uniform> UNIFORMS = List.of(
      uniform(sg.HandChamsShader.MODEL_VIEW_UNIFORM_NAME, sg.HandChamsShader.MODEL_VIEW_UNIFORM_TYPE, 16),
      uniform(sg.HandChamsShader.PROJECTION_UNIFORM_NAME, sg.HandChamsShader.PROJECTION_UNIFORM_TYPE, 16),
      uniform(sg.HandChamsShader.SCREEN_SIZE_UNIFORM_NAME, sg.HandChamsShader.SCREEN_SIZE_UNIFORM_TYPE, 2),
      uniform(sg.HandChamsShader.CHAMS_COLOR_UNIFORM_NAME, sg.HandChamsShader.CHAMS_COLOR_UNIFORM_TYPE, 4),
      uniform(sg.HandChamsShader.CHAMS_SHAPE_UNIFORM_NAME, sg.HandChamsShader.CHAMS_SHAPE_UNIFORM_TYPE, 4)
   );
   private static final String VERTEX_SOURCE = "#version 150\n\nin vec3 Position;\nin vec4 Color;\nin vec2 UV0;\nin vec3 Normal;\n\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\n\nout vec3 surface;\nout vec2 skin;\nout vec4 tint;\n\nvoid main()\n{\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n\n    surface = normalize((ModelViewMat * vec4(Normal, 0.0)).xyz);\n    skin = UV0;\n    tint = Color;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 150\n\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler3;\nuniform vec2 ScreenSize;\nuniform vec4 ChamsColor;\nuniform vec4 ChamsShape;\n\nin vec3 surface;\nin vec2 skin;\nin vec4 tint;\n\nout vec4 fragColor;\n\nvoid main()\n{\n    vec4 own = texture(Sampler0, skin) * tint;\n    if (own.a < 0.1)\n    {\n        discard;\n    }\n\n    vec2 texel = 1.0 / ScreenSize;\n    vec3 paint = mix(own.rgb, ChamsColor.rgb, ChamsColor.a);\n\n    if (ChamsShape.w < 0.999)\n    {\n        vec2 uv = gl_FragCoord.xy * texel + surface.xy * ChamsShape.z * texel;\n        int steps = int(ChamsShape.y);\n        float radius = ChamsShape.x;\n        vec3 behind = vec3(0.0);\n        float weight = 0.0;\n\n        for (int x = -steps; x <= steps; x++)\n        {\n            for (int y = -steps; y <= steps; y++)\n            {\n                vec2 step = vec2(float(x), float(y)) / max(1.0, float(steps));\n                float w = max(0.0, 1.0 - length(step));\n                behind += texture(Sampler3, clamp(uv + step * radius * texel, vec2(0.0), vec2(1.0))).rgb * w;\n                weight += w;\n            }\n        }\n\n        paint = mix(behind / max(0.0001, weight), ChamsColor.rgb, ChamsShape.w);\n    }\n\n    fragColor = vec4(paint, own.a);\n}\n";
   @Nullable
   private static CompiledShaderProgram shader;
   private static boolean failed;
   private static float colorRed;
   private static float colorGreen;
   private static float colorBlue;
   private static float colorMix;
   private static float backgroundColorMix;
   private static float blurRadius;
   private static float blurSteps;
   private static float refractionPixels;
   private static int backgroundTexture;
   private static final float RED_CHANNEL_SCALE = 255.0F;
   private static final float GREEN_CHANNEL_SCALE = 255.0F;
   private static final float BLUE_CHANNEL_SCALE = 255.0F;
   private static final String CHAMS_COLOR_UNIFORM = "ChamsColor";
   private static final String CHAMS_SHAPE_UNIFORM = "ChamsShape";
   private static final String ACTIVE_VERTEX_SOURCE = "#version 150\n\nin vec3 Position;\nin vec4 Color;\nin vec2 UV0;\nin vec3 Normal;\n\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\n\nout vec3 surface;\nout vec2 skin;\nout vec4 tint;\n\nvoid main()\n{\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n\n    surface = normalize((ModelViewMat * vec4(Normal, 0.0)).xyz);\n    skin = UV0;\n    tint = Color;\n}\n";
   private static final String ACTIVE_FRAGMENT_SOURCE = "#version 150\n\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler3;\nuniform vec2 ScreenSize;\nuniform vec4 ChamsColor;\nuniform vec4 ChamsShape;\n\nin vec3 surface;\nin vec2 skin;\nin vec4 tint;\n\nout vec4 fragColor;\n\nvoid main()\n{\n    vec4 own = texture(Sampler0, skin) * tint;\n    if (own.a < 0.1)\n    {\n        discard;\n    }\n\n    vec2 texel = 1.0 / ScreenSize;\n    vec3 paint = mix(own.rgb, ChamsColor.rgb, ChamsColor.a);\n\n    if (ChamsShape.w < 0.999)\n    {\n        vec2 uv = gl_FragCoord.xy * texel + surface.xy * ChamsShape.z * texel;\n        int steps = int(ChamsShape.y);\n        float radius = ChamsShape.x;\n        vec3 behind = vec3(0.0);\n        float weight = 0.0;\n\n        for (int x = -steps; x <= steps; x++)\n        {\n            for (int y = -steps; y <= steps; y++)\n            {\n                vec2 step = vec2(float(x), float(y)) / max(1.0, float(steps));\n                float w = max(0.0, 1.0 - length(step));\n                behind += texture(Sampler3, clamp(uv + step * radius * texel, vec2(0.0), vec2(1.0))).rgb * w;\n                weight += w;\n            }\n        }\n\n        paint = mix(behind / max(0.0001, weight), ChamsColor.rgb, ChamsShape.w);\n    }\n\n    fragColor = vec4(paint, own.a);\n}\n";
   private static final String COMPILE_FAILURE_MESSAGE = "Не удалось собрать шейдер заливки рук, заливка выключена";
   private static final String VERTEX_RESOURCE_PATH = "britva/hand_chams_vertex";
   private static final String FRAGMENT_RESOURCE_PATH = "britva/hand_chams_fragment";
   private static final String SKIN_SAMPLER_NAME = "Sampler0";
   private static final String BACKGROUND_SAMPLER_NAME = "Sampler3";
   private static final String MODEL_VIEW_UNIFORM_NAME = "ModelViewMat";
   private static final String MODEL_VIEW_UNIFORM_TYPE = "matrix4x4";
   private static final String PROJECTION_UNIFORM_NAME = "ProjMat";
   private static final String PROJECTION_UNIFORM_TYPE = "matrix4x4";
   private static final String SCREEN_SIZE_UNIFORM_NAME = "ScreenSize";
   private static final String SCREEN_SIZE_UNIFORM_TYPE = "float";
   private static final String CHAMS_COLOR_UNIFORM_NAME = "ChamsColor";
   private static final String CHAMS_COLOR_UNIFORM_TYPE = "float";
   private static final String CHAMS_SHAPE_UNIFORM_NAME = "ChamsShape";
   private static final String CHAMS_SHAPE_UNIFORM_TYPE = "float";

   private static ShaderProgramConfig.Uniform uniform(String name, String type, int componentCount) {
      return new ShaderProgramConfig.Uniform(name, type, componentCount, List.of(0.0F));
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
               vertexShader, fragmentShader, com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY
            );
            program.setupUniforms(UNIFORMS, SAMPLERS);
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

   @Nullable
   public static CompiledShaderProgram getShader() {
      CompiledShaderProgram program = loadShader();
      if (program != null) {
         program.safeGetUniform(CHAMS_COLOR_UNIFORM).set(colorRed, colorGreen, colorBlue, colorMix);
         program.safeGetUniform(CHAMS_SHAPE_UNIFORM).set(blurRadius, blurSteps, refractionPixels, backgroundColorMix);
         RenderSystem.setShaderTexture(3, backgroundTexture);
      }

      return program;
   }

   public static void configure(
      int color,
      float requestedColorMix,
      float requestedBackgroundColorMix,
      float requestedBlurRadius,
      float requestedBlurSteps,
      float requestedRefractionPixels,
      int requestedBackgroundTexture
   ) {
      colorRed = (color >> 16 & 0xFF) / RED_CHANNEL_SCALE;
      colorGreen = (color >> 8 & 0xFF) / GREEN_CHANNEL_SCALE;
      colorBlue = (color & 0xFF) / BLUE_CHANNEL_SCALE;
      colorMix = requestedColorMix;
      backgroundColorMix = requestedBackgroundColorMix;
      blurRadius = requestedBlurRadius;
      blurSteps = requestedBlurSteps;
      refractionPixels = requestedRefractionPixels;
      backgroundTexture = requestedBackgroundTexture;
   }
}

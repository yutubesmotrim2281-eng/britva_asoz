package sg;

import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.ShaderProgramConfig;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

final class CloneShaders {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String VERTEX_SOURCE = "#version 150\nin vec3 Position;\nin vec2 UV0;\nin vec4 Color;\nin vec3 Normal;\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nout vec2 skinUv;\nout vec4 tint;\nout vec3 viewNormal;\nout vec3 viewPos;\nvoid main()\n{\n    vec4 view = ModelViewMat * vec4(Position, 1.0);\n    gl_Position = ProjMat * view;\n    viewPos = view.xyz;\n    viewNormal = mat3(ModelViewMat) * Normal;\n    skinUv = UV0;\n    tint = Color;\n}\n";
   private static final String GLASS_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nuniform vec2 ScreenSize;\nuniform vec4 GlassColor;\nuniform vec4 GlassShape;\nin vec2 skinUv;\nin vec4 tint;\nin vec3 viewNormal;\nin vec3 viewPos;\nout vec4 fragColor;\n\nvec3 behind(vec2 uv)\n{\n    vec2 px = 1.6 / ScreenSize;\n    vec3 sum = vec3(0.0);\n    for (int x = -1; x <= 1; x++)\n    {\n        for (int y = -1; y <= 1; y++)\n        {\n            sum += texture(Sampler0, clamp(uv + vec2(float(x), float(y)) * px, vec2(0.0), vec2(1.0))).rgb;\n        }\n    }\n    return sum / 9.0;\n}\n\nvoid main()\n{\n    vec4 skin = texture(Sampler1, skinUv);\n    if (skin.a < 0.1 || tint.a < GlassColor.w)\n    {\n        discard;\n    }\n    vec3 n = normalize(viewNormal);\n    vec3 v = normalize(-viewPos);\n    if (dot(n, v) < 0.0)\n    {\n        n = -n;\n    }\n    float fres = pow(1.0 - clamp(dot(n, v), 0.0, 1.0), 3.0);\n    vec2 uv = gl_FragCoord.xy / ScreenSize;\n    vec2 off = n.xy * GlassShape.x;\n    vec3 refr = vec3(behind(uv + off).r, behind(uv + off * 1.1).g, behind(uv + off * 1.2).b);\n    vec3 c = refr * mix(vec3(1.0), GlassColor.rgb * 0.9 + 0.35, 0.35);\n    c = mix(c, skin.rgb, GlassShape.w);\n    c += GlassColor.rgb * fres * GlassShape.y;\n    vec3 light = normalize(vec3(0.35, 0.8, 0.45));\n    float spec = pow(max(dot(reflect(-v, n), light), 0.0), 40.0);\n    c += vec3(0.9, 0.95, 1.0) * spec * GlassShape.z;\n    fragColor = vec4(c, tint.a * mix(0.82, 1.0, fres));\n}\n";
   private static final String GLOW_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler1;\nin vec2 skinUv;\nin vec4 tint;\nin vec3 viewNormal;\nin vec3 viewPos;\nout vec4 fragColor;\n\nvoid main()\n{\n    if (texture(Sampler1, skinUv).a < 0.1)\n    {\n        discard;\n    }\n    vec3 n = normalize(viewNormal);\n    vec3 v = normalize(-viewPos);\n    float fres = pow(1.0 - clamp(abs(dot(n, v)), 0.0, 1.0), 3.0);\n    float w = tint.a * (0.25 + 0.75 * pow(fres, 0.6));\n    fragColor = vec4(w, w, w, 1.0);\n}\n";
   @Nullable
   private static CompiledShaderProgram glassProgram;
   @Nullable
   private static CompiledShaderProgram glowProgram;
   private static boolean glassCompilationFailed;
   private static boolean glowCompilationFailed;
   private static final String GLASS_PROGRAM_NAME = "clone_glass";
   private static final String GLASS_COMPILE_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nuniform vec2 ScreenSize;\nuniform vec4 GlassColor;\nuniform vec4 GlassShape;\nin vec2 skinUv;\nin vec4 tint;\nin vec3 viewNormal;\nin vec3 viewPos;\nout vec4 fragColor;\n\nvec3 behind(vec2 uv)\n{\n    vec2 px = 1.6 / ScreenSize;\n    vec3 sum = vec3(0.0);\n    for (int x = -1; x <= 1; x++)\n    {\n        for (int y = -1; y <= 1; y++)\n        {\n            sum += texture(Sampler0, clamp(uv + vec2(float(x), float(y)) * px, vec2(0.0), vec2(1.0))).rgb;\n        }\n    }\n    return sum / 9.0;\n}\n\nvoid main()\n{\n    vec4 skin = texture(Sampler1, skinUv);\n    if (skin.a < 0.1 || tint.a < GlassColor.w)\n    {\n        discard;\n    }\n    vec3 n = normalize(viewNormal);\n    vec3 v = normalize(-viewPos);\n    if (dot(n, v) < 0.0)\n    {\n        n = -n;\n    }\n    float fres = pow(1.0 - clamp(dot(n, v), 0.0, 1.0), 3.0);\n    vec2 uv = gl_FragCoord.xy / ScreenSize;\n    vec2 off = n.xy * GlassShape.x;\n    vec3 refr = vec3(behind(uv + off).r, behind(uv + off * 1.1).g, behind(uv + off * 1.2).b);\n    vec3 c = refr * mix(vec3(1.0), GlassColor.rgb * 0.9 + 0.35, 0.35);\n    c = mix(c, skin.rgb, GlassShape.w);\n    c += GlassColor.rgb * fres * GlassShape.y;\n    vec3 light = normalize(vec3(0.35, 0.8, 0.45));\n    float spec = pow(max(dot(reflect(-v, n), light), 0.0), 40.0);\n    c += vec3(0.9, 0.95, 1.0) * spec * GlassShape.z;\n    fragColor = vec4(c, tint.a * mix(0.82, 1.0, fres));\n}\n";
   private static final String GLASS_COLOR_UNIFORM = "GlassColor";
   private static final float RED_NORMALIZATION = 255.0F;
   private static final float GREEN_NORMALIZATION = 255.0F;
   private static final float BLUE_NORMALIZATION = 255.0F;
   private static final String GLASS_SHAPE_UNIFORM = "GlassShape";
   private static final float REFRACTION_OFFSET = 0.03F;
   private static final float FRESNEL_INTENSITY = 1.4F;
   private static final float SPECULAR_INTENSITY = 0.55F;
   private static final float SKIN_BLEND = 0.12F;
   private static final String GLOW_PROGRAM_NAME = "clone_glow";
   private static final String GLOW_COMPILE_SOURCE = "#version 150\nuniform sampler2D Sampler1;\nin vec2 skinUv;\nin vec4 tint;\nin vec3 viewNormal;\nin vec3 viewPos;\nout vec4 fragColor;\n\nvoid main()\n{\n    if (texture(Sampler1, skinUv).a < 0.1)\n    {\n        discard;\n    }\n    vec3 n = normalize(viewNormal);\n    vec3 v = normalize(-viewPos);\n    float fres = pow(1.0 - clamp(abs(dot(n, v)), 0.0, 1.0), 3.0);\n    float w = tint.a * (0.25 + 0.75 * pow(fres, 0.6));\n    fragColor = vec4(w, w, w, 1.0);\n}\n";
   private static final String VERTEX_COMPILE_SOURCE = "#version 150\nin vec3 Position;\nin vec2 UV0;\nin vec4 Color;\nin vec3 Normal;\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\nout vec2 skinUv;\nout vec4 tint;\nout vec3 viewNormal;\nout vec3 viewPos;\nvoid main()\n{\n    vec4 view = ModelViewMat * vec4(Position, 1.0);\n    gl_Position = ProjMat * view;\n    viewPos = view.xyz;\n    viewNormal = mat3(ModelViewMat) * Normal;\n    skinUv = UV0;\n    tint = Color;\n}\n";
   private static final String MODEL_VIEW_UNIFORM = "ModelViewMat";
   private static final String MODEL_VIEW_TYPE = "matrix4x4";
   private static final String PROJECTION_UNIFORM = "ProjMat";
   private static final String PROJECTION_TYPE = "matrix4x4";
   private static final String SCREEN_SIZE_UNIFORM = "ScreenSize";
   private static final String SCREEN_SIZE_TYPE = "float";
   private static final String GLASS_COLOR_SETUP_UNIFORM = "GlassColor";
   private static final String GLASS_COLOR_TYPE = "float";
   private static final String GLASS_SHAPE_SETUP_UNIFORM = "GlassShape";
   private static final String GLASS_SHAPE_TYPE = "float";
   private static final String SCENE_SAMPLER = "Sampler0";
   private static final String SKIN_SAMPLER = "Sampler1";
   private static final String COMPILE_ERROR_MESSAGE = "Не удалось собрать шейдер клонов ({}), этот вид выключен";

   private static List<Float> identityMatrixValues() {
      List<Float> matrix = new ArrayList<>();

      for (int index = 0; index < 16; index++) {
         matrix.add(index % 5 == 0 ? 1.0F : 0.0F);
      }

      return matrix;
   }

   @Nullable
   private static CompiledShaderProgram compile(String name, String fragmentSource, boolean glass) {
      RenderSystem.assertOnRenderThread();
      CompiledShader vertexShader = null;
      CompiledShader fragmentShader = null;

      try {
         vertexShader = CompiledShader.compile(
            ResourceLocation.withDefaultNamespace("britva/" + name + "_v"), CompiledShader.Type.VERTEX, VERTEX_COMPILE_SOURCE
         );
         fragmentShader = CompiledShader.compile(
            ResourceLocation.withDefaultNamespace("britva/" + name + "_f"), CompiledShader.Type.FRAGMENT, fragmentSource
         );
         CompiledShaderProgram program = CompiledShaderProgram.link(
            vertexShader, fragmentShader, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL
         );
         List<ShaderProgramConfig.Uniform> uniforms = new ArrayList<>();
         uniforms.add(new ShaderProgramConfig.Uniform(MODEL_VIEW_UNIFORM, MODEL_VIEW_TYPE, 16, identityMatrixValues()));
         uniforms.add(new ShaderProgramConfig.Uniform(PROJECTION_UNIFORM, PROJECTION_TYPE, 16, identityMatrixValues()));
         List<ShaderProgramConfig.Sampler> samplers = new ArrayList<>();
         if (glass) {
            uniforms.add(new ShaderProgramConfig.Uniform(SCREEN_SIZE_UNIFORM, SCREEN_SIZE_TYPE, 2, List.of(1.0F, 1.0F)));
            uniforms.add(new ShaderProgramConfig.Uniform(GLASS_COLOR_SETUP_UNIFORM, GLASS_COLOR_TYPE, 4, List.of(0.0F, 0.0F, 0.0F, 0.0F)));
            uniforms.add(new ShaderProgramConfig.Uniform(GLASS_SHAPE_SETUP_UNIFORM, GLASS_SHAPE_TYPE, 4, List.of(0.0F, 0.0F, 0.0F, 0.0F)));
            samplers.add(new ShaderProgramConfig.Sampler(SCENE_SAMPLER));
         }

         samplers.add(new ShaderProgramConfig.Sampler(SKIN_SAMPLER));
         program.setupUniforms(uniforms, samplers);
         return program;
      } catch (Exception error) {
         LOGGER.error(COMPILE_ERROR_MESSAGE, name, error);
         return null;
      } finally {
         if (vertexShader != null) {
            vertexShader.close();
         }

         if (fragmentShader != null) {
            fragmentShader.close();
         }
      }
   }

   @Nullable
   static CompiledShaderProgram getGlow() {
      if (glowProgram == null && !glowCompilationFailed) {
         glowProgram = compile(GLOW_PROGRAM_NAME, GLOW_COMPILE_SOURCE, false);
         glowCompilationFailed = glowProgram == null;
      }

      return glowProgram;
   }

   @Nullable
   static CompiledShaderProgram getGlass(int rgb, float alphaCutoff) {
      if (glassProgram == null && !glassCompilationFailed) {
         glassProgram = compile(GLASS_PROGRAM_NAME, GLASS_COMPILE_SOURCE, true);
         glassCompilationFailed = glassProgram == null;
      }

      if (glassProgram != null) {
         glassProgram.safeGetUniform(GLASS_COLOR_UNIFORM)
            .set(
               (rgb >> 16 & 0xFF) / RED_NORMALIZATION,
               (rgb >> 8 & 0xFF) / GREEN_NORMALIZATION,
               (rgb & 0xFF) / BLUE_NORMALIZATION,
               alphaCutoff
            );
         glassProgram.safeGetUniform(GLASS_SHAPE_UNIFORM).set(REFRACTION_OFFSET, FRESNEL_INTENSITY, SPECULAR_INTENSITY, SKIN_BLEND);
      }

      return glassProgram;
   }

   private CloneShaders() {
   }
}

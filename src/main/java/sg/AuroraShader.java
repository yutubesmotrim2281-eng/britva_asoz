package sg;

import com.mojang.blaze3d.shaders.CompiledShader;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.ShaderProgramConfig;
import net.minecraft.resources.ResourceLocation;

public final class AuroraShader {
   private static final ResourceLocation VERTEX_ID = ResourceLocation.withDefaultNamespace(sg.AuroraShader.VERTEX_RESOURCE_PATH);
   private static final ResourceLocation FRAGMENT_ID = ResourceLocation.withDefaultNamespace(sg.AuroraShader.FRAGMENT_RESOURCE_PATH);
   private static final List<ShaderProgramConfig.Sampler> SAMPLERS = List.of(new ShaderProgramConfig.Sampler(sg.AuroraShader.NOISE_SAMPLER_NAME));
   private static final List<ShaderProgramConfig.Uniform> UNIFORMS = List.of(
      uniform(sg.AuroraShader.MODEL_VIEW_UNIFORM_NAME, sg.AuroraShader.MODEL_VIEW_UNIFORM_TYPE, 16),
      uniform(sg.AuroraShader.PROJECTION_UNIFORM_NAME, sg.AuroraShader.PROJECTION_UNIFORM_TYPE, 16),
      uniform(sg.AuroraShader.LOW_COLOR_UNIFORM_NAME, sg.AuroraShader.LOW_COLOR_UNIFORM_TYPE, 4),
      uniform(sg.AuroraShader.HIGH_COLOR_UNIFORM_NAME, sg.AuroraShader.HIGH_COLOR_UNIFORM_TYPE, 4),
      uniform(sg.AuroraShader.SHAPE_UNIFORM_NAME, sg.AuroraShader.SHAPE_UNIFORM_TYPE, 4),
      uniform(sg.AuroraShader.SWEEP_UNIFORM_NAME, sg.AuroraShader.SWEEP_UNIFORM_TYPE, 4)
   );
   private static final String VERTEX_SOURCE = "#version 150\n\nin vec3 Position;\n\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\n\nout vec3 skyDir;\n\nvoid main()\n{\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n    skyDir = Position;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 150\n\nuniform sampler2D Sampler0;\n\nuniform vec4 AuroraColorLow;\nuniform vec4 AuroraColorHigh;\nuniform vec4 AuroraShape;\nuniform vec4 AuroraSweep;\n\nin vec3 skyDir;\n\nout vec4 fragColor;\n\nconst int MAX_STEPS = 100;\nconst float PI = 3.14159265;\n\nconst float WIDTH = 0.30;\nconst float WARP = 0.9;\nconst float GAIN = 7.0;\n\nfloat valueNoise(vec2 p)\n{\n    vec2 cell = floor(p);\n    vec2 f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return texture(Sampler0, (cell + f + 0.5) / vec2(textureSize(Sampler0, 0))).r;\n}\n\nfloat field(vec2 p)\n{\n    return valueNoise(p) * 0.70 + valueNoise(p * 2.13 + vec2(7.3, 1.7)) * 0.30;\n}\n\nvec2 density(vec2 p, float alt, float wav, float time, float lod)\n{\n    vec2 q = p + vec2(0.0, time * 0.20);\n\n    float fold = field(q * 0.30 + vec2(time * 0.40, sin(time * 0.09) * 0.5));\n    q += vec2(0.76, 0.65) * ((fold - 0.5) * (2.2 * WARP * wav)) + vec2(0.10, 0.04) * alt * wav;\n\n    const float e = 0.05;\n    float f0 = field(q);\n    vec2 grad = vec2(field(q + vec2(e, 0.0)) - f0, field(q + vec2(0.0, e)) - f0) / e;\n    float ribbon = 1.0 - smoothstep(0.0, WIDTH * (1.0 + 1.8 * lod), abs(f0 - 0.5) / (length(grad) + 0.02));\n    ribbon *= ribbon;\n\n    ribbon *= 1.0 - (1.0 - lod) * 0.70 * (1.0 - valueNoise(q * 6.0 + vec2(time * 2.0, 0.0)));\n\n    float gaps = smoothstep(0.38, 0.56, fold);\n\n    float shift = 0.5\n        + 0.34 * sin(dot(q, vec2(0.31, 0.19)) - time * 0.45)\n        + 0.16 * sin(dot(q, vec2(-0.27, 0.13)) * 2.3 + time * 0.31);\n    shift = smoothstep(0.30, 0.86, shift + smoothstep(0.05, 0.80, alt) * 0.15);\n\n    return vec2(ribbon * mix(gaps, 0.55, lod * 0.7), shift);\n}\n\nfloat profile(float alt, float lod)\n{\n    float fade = 1.0 - alt;\n    return smoothstep(0.0, 0.10 + 0.40 * lod, alt) * fade * fade * sqrt(fade);\n}\n\nvoid main()\n{\n    vec3 dir = normalize(skyDir);\n\n    float bottom = AuroraShape.x;\n    float height = AuroraShape.y;\n    float scale = AuroraShape.z;\n    float maxDist = AuroraShape.w;\n\n    float horizon = smoothstep(0.03, 0.16, dir.y);\n    if (horizon <= 0.0) discard;\n\n    float startDist = bottom / dir.y;\n    if (startDist >= maxDist) discard;\n    float endDist = min(maxDist, (bottom + height) / dir.y);\n\n    float mask = 1.0;\n    if (AuroraSweep.y >= 0.0)\n    {\n        float delta = abs(mod(atan(dir.x, dir.z) - AuroraSweep.x + PI, 2.0 * PI) - PI);\n        mask = 1.0 - smoothstep(AuroraSweep.y * 0.55, AuroraSweep.y, delta);\n        if (mask <= 0.002) discard;\n    }\n\n    float wav = AuroraColorHigh.a;\n    float time = AuroraSweep.z;\n    int steps = int(AuroraSweep.w);\n    float inv = 1.0 / float(steps);\n    float seg = (endDist - startDist) * inv;\n\n    float lod = smoothstep(1.0, 3.5, seg * scale / WIDTH);\n    float dither = fract(sin(dot(gl_FragCoord.xy, vec2(12.9898, 78.233))) * 43758.5453);\n\n    vec3 accum = vec3(0.0);\n    float weight = 0.0;\n\n    for (int i = 0; i < MAX_STEPS; i++)\n    {\n        if (i >= steps) break;\n\n        float dist = startDist + (float(i) + dither) * seg;\n        float alt = (dist * dir.y - bottom) / height;\n\n        vec2 hit = density(dir.xz * dist * scale, alt, wav, time, lod);\n        float dens = hit.x * profile(alt, lod);\n        dens *= 1.0 - smoothstep(maxDist * 0.45, maxDist, dist);\n        if (dens <= 0.0) continue;\n\n        accum += mix(AuroraColorLow.rgb, AuroraColorHigh.rgb, hit.y) * dens;\n        weight += dens;\n    }\n\n    if (weight <= 0.0) discard;\n\n    float path = (endDist - startDist) / height;\n    float alpha = (1.0 - exp(-weight * inv * path * GAIN)) * AuroraColorLow.a * mask * horizon;\n    if (alpha <= 0.002) discard;\n\n    fragColor = vec4(accum / weight, alpha);\n}\n";
   @Nullable
   private static CompiledShaderProgram shader;
   private static boolean failed;
   private static float lowRed;
   private static float lowGreen;
   private static float lowBlue;
   private static float opacity;
   private static float highRed;
   private static float highGreen;
   private static float highBlue;
   private static float waveStrength;
   private static float bottomHeight;
   private static float bandHeight;
   private static float noiseScale;
   private static float maxDistance;
   private static float sweepAngle;
   private static float sweepWidth;
   private static float time;
   private static float raySteps;
   private static final float LOW_RED_CHANNEL_SCALE = 255.0F;
   private static final float LOW_GREEN_CHANNEL_SCALE = 255.0F;
   private static final float LOW_BLUE_CHANNEL_SCALE = 255.0F;
   private static final float HIGH_RED_CHANNEL_SCALE = 255.0F;
   private static final float HIGH_GREEN_CHANNEL_SCALE = 255.0F;
   private static final float HIGH_BLUE_CHANNEL_SCALE = 255.0F;
   private static final String LOW_COLOR_UNIFORM = "AuroraColorLow";
   private static final String HIGH_COLOR_UNIFORM = "AuroraColorHigh";
   private static final String SHAPE_UNIFORM = "AuroraShape";
   private static final String SWEEP_UNIFORM = "AuroraSweep";
   private static final String ACTIVE_VERTEX_SOURCE = "#version 150\n\nin vec3 Position;\n\nuniform mat4 ModelViewMat;\nuniform mat4 ProjMat;\n\nout vec3 skyDir;\n\nvoid main()\n{\n    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);\n    skyDir = Position;\n}\n";
   private static final String ACTIVE_FRAGMENT_SOURCE = "#version 150\n\nuniform sampler2D Sampler0;\n\nuniform vec4 AuroraColorLow;\nuniform vec4 AuroraColorHigh;\nuniform vec4 AuroraShape;\nuniform vec4 AuroraSweep;\n\nin vec3 skyDir;\n\nout vec4 fragColor;\n\nconst int MAX_STEPS = 100;\nconst float PI = 3.14159265;\n\nconst float WIDTH = 0.30;\nconst float WARP = 0.9;\nconst float GAIN = 7.0;\n\nfloat valueNoise(vec2 p)\n{\n    vec2 cell = floor(p);\n    vec2 f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return texture(Sampler0, (cell + f + 0.5) / vec2(textureSize(Sampler0, 0))).r;\n}\n\nfloat field(vec2 p)\n{\n    return valueNoise(p) * 0.70 + valueNoise(p * 2.13 + vec2(7.3, 1.7)) * 0.30;\n}\n\nvec2 density(vec2 p, float alt, float wav, float time, float lod)\n{\n    vec2 q = p + vec2(0.0, time * 0.20);\n\n    float fold = field(q * 0.30 + vec2(time * 0.40, sin(time * 0.09) * 0.5));\n    q += vec2(0.76, 0.65) * ((fold - 0.5) * (2.2 * WARP * wav)) + vec2(0.10, 0.04) * alt * wav;\n\n    const float e = 0.05;\n    float f0 = field(q);\n    vec2 grad = vec2(field(q + vec2(e, 0.0)) - f0, field(q + vec2(0.0, e)) - f0) / e;\n    float ribbon = 1.0 - smoothstep(0.0, WIDTH * (1.0 + 1.8 * lod), abs(f0 - 0.5) / (length(grad) + 0.02));\n    ribbon *= ribbon;\n\n    ribbon *= 1.0 - (1.0 - lod) * 0.70 * (1.0 - valueNoise(q * 6.0 + vec2(time * 2.0, 0.0)));\n\n    float gaps = smoothstep(0.38, 0.56, fold);\n\n    float shift = 0.5\n        + 0.34 * sin(dot(q, vec2(0.31, 0.19)) - time * 0.45)\n        + 0.16 * sin(dot(q, vec2(-0.27, 0.13)) * 2.3 + time * 0.31);\n    shift = smoothstep(0.30, 0.86, shift + smoothstep(0.05, 0.80, alt) * 0.15);\n\n    return vec2(ribbon * mix(gaps, 0.55, lod * 0.7), shift);\n}\n\nfloat profile(float alt, float lod)\n{\n    float fade = 1.0 - alt;\n    return smoothstep(0.0, 0.10 + 0.40 * lod, alt) * fade * fade * sqrt(fade);\n}\n\nvoid main()\n{\n    vec3 dir = normalize(skyDir);\n\n    float bottom = AuroraShape.x;\n    float height = AuroraShape.y;\n    float scale = AuroraShape.z;\n    float maxDist = AuroraShape.w;\n\n    float horizon = smoothstep(0.03, 0.16, dir.y);\n    if (horizon <= 0.0) discard;\n\n    float startDist = bottom / dir.y;\n    if (startDist >= maxDist) discard;\n    float endDist = min(maxDist, (bottom + height) / dir.y);\n\n    float mask = 1.0;\n    if (AuroraSweep.y >= 0.0)\n    {\n        float delta = abs(mod(atan(dir.x, dir.z) - AuroraSweep.x + PI, 2.0 * PI) - PI);\n        mask = 1.0 - smoothstep(AuroraSweep.y * 0.55, AuroraSweep.y, delta);\n        if (mask <= 0.002) discard;\n    }\n\n    float wav = AuroraColorHigh.a;\n    float time = AuroraSweep.z;\n    int steps = int(AuroraSweep.w);\n    float inv = 1.0 / float(steps);\n    float seg = (endDist - startDist) * inv;\n\n    float lod = smoothstep(1.0, 3.5, seg * scale / WIDTH);\n    float dither = fract(sin(dot(gl_FragCoord.xy, vec2(12.9898, 78.233))) * 43758.5453);\n\n    vec3 accum = vec3(0.0);\n    float weight = 0.0;\n\n    for (int i = 0; i < MAX_STEPS; i++)\n    {\n        if (i >= steps) break;\n\n        float dist = startDist + (float(i) + dither) * seg;\n        float alt = (dist * dir.y - bottom) / height;\n\n        vec2 hit = density(dir.xz * dist * scale, alt, wav, time, lod);\n        float dens = hit.x * profile(alt, lod);\n        dens *= 1.0 - smoothstep(maxDist * 0.45, maxDist, dist);\n        if (dens <= 0.0) continue;\n\n        accum += mix(AuroraColorLow.rgb, AuroraColorHigh.rgb, hit.y) * dens;\n        weight += dens;\n    }\n\n    if (weight <= 0.0) discard;\n\n    float path = (endDist - startDist) / height;\n    float alpha = (1.0 - exp(-weight * inv * path * GAIN)) * AuroraColorLow.a * mask * horizon;\n    if (alpha <= 0.002) discard;\n\n    fragColor = vec4(accum / weight, alpha);\n}\n";
   private static final String VERTEX_RESOURCE_PATH = "britva/aurora_vertex";
   private static final String FRAGMENT_RESOURCE_PATH = "britva/aurora_fragment";
   private static final String NOISE_SAMPLER_NAME = "Sampler0";
   private static final String MODEL_VIEW_UNIFORM_NAME = "ModelViewMat";
   private static final String MODEL_VIEW_UNIFORM_TYPE = "matrix4x4";
   private static final String PROJECTION_UNIFORM_NAME = "ProjMat";
   private static final String PROJECTION_UNIFORM_TYPE = "matrix4x4";
   private static final String LOW_COLOR_UNIFORM_NAME = "AuroraColorLow";
   private static final String LOW_COLOR_UNIFORM_TYPE = "float";
   private static final String HIGH_COLOR_UNIFORM_NAME = "AuroraColorHigh";
   private static final String HIGH_COLOR_UNIFORM_TYPE = "float";
   private static final String SHAPE_UNIFORM_NAME = "AuroraShape";
   private static final String SHAPE_UNIFORM_TYPE = "float";
   private static final String SWEEP_UNIFORM_NAME = "AuroraSweep";
   private static final String SWEEP_UNIFORM_TYPE = "float";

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
               vertexShader, fragmentShader, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION
            );
            program.setupUniforms(UNIFORMS, SAMPLERS);
            shader = program;
         } catch (Exception compileFailure) {
            failed = true;
            System.err.println("[Aurora] шейдер не собрался, сияние выключено: " + compileFailure);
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
         program.safeGetUniform(LOW_COLOR_UNIFORM).set(lowRed, lowGreen, lowBlue, opacity);
         program.safeGetUniform(HIGH_COLOR_UNIFORM).set(highRed, highGreen, highBlue, waveStrength);
         program.safeGetUniform(SHAPE_UNIFORM).set(bottomHeight, bandHeight, noiseScale, maxDistance);
         program.safeGetUniform(SWEEP_UNIFORM).set(sweepAngle, sweepWidth, time, raySteps);
      }

      return program;
   }

   public static void configure(
      int lowColor,
      int highColor,
      float requestedOpacity,
      float requestedWaveStrength,
      float requestedBottomHeight,
      float requestedBandHeight,
      float requestedNoiseScale,
      float requestedMaxDistance,
      float requestedSweepAngle,
      float requestedSweepWidth,
      float requestedTime,
      int requestedRaySteps
   ) {
      lowRed = (lowColor >> 16 & 0xFF) / LOW_RED_CHANNEL_SCALE;
      lowGreen = (lowColor >> 8 & 0xFF) / LOW_GREEN_CHANNEL_SCALE;
      lowBlue = (lowColor & 0xFF) / LOW_BLUE_CHANNEL_SCALE;
      highRed = (highColor >> 16 & 0xFF) / HIGH_RED_CHANNEL_SCALE;
      highGreen = (highColor >> 8 & 0xFF) / HIGH_GREEN_CHANNEL_SCALE;
      highBlue = (highColor & 0xFF) / HIGH_BLUE_CHANNEL_SCALE;
      opacity = requestedOpacity;
      waveStrength = requestedWaveStrength;
      bottomHeight = requestedBottomHeight;
      bandHeight = requestedBandHeight;
      noiseScale = requestedNoiseScale;
      maxDistance = requestedMaxDistance;
      sweepAngle = requestedSweepAngle;
      sweepWidth = requestedSweepWidth;
      time = requestedTime;
      raySteps = requestedRaySteps;
   }
}

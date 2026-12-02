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

public final class IceHandShader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final ResourceLocation VERTEX_ID = ResourceLocation.withDefaultNamespace(sg.IceHandShader.VERTEX_RESOURCE_PATH);
   private static final ResourceLocation FRAGMENT_ID = ResourceLocation.withDefaultNamespace(sg.IceHandShader.FRAGMENT_RESOURCE_PATH);
   private static final List<ShaderProgramConfig.Sampler> SAMPLERS = List.of(
      new ShaderProgramConfig.Sampler(sg.IceHandShader.SKIN_SAMPLER_NAME),
      new ShaderProgramConfig.Sampler(sg.IceHandShader.BACKGROUND_SAMPLER_NAME),
      new ShaderProgramConfig.Sampler(sg.IceHandShader.IMAGE_SAMPLER_NAME)
   );
   private static final List<ShaderProgramConfig.Uniform> UNIFORMS = List.of(
      uniform(sg.IceHandShader.MODEL_VIEW_UNIFORM_NAME, sg.IceHandShader.MODEL_VIEW_UNIFORM_TYPE, 16),
      uniform(sg.IceHandShader.PROJECTION_UNIFORM_NAME, sg.IceHandShader.PROJECTION_UNIFORM_TYPE, 16),
      uniform(sg.IceHandShader.SCREEN_SIZE_UNIFORM_NAME, sg.IceHandShader.SCREEN_SIZE_UNIFORM_TYPE, 2),
      uniform(sg.IceHandShader.CHAMS_COLOR_UNIFORM_NAME, sg.IceHandShader.CHAMS_COLOR_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.CHAMS_SHAPE_UNIFORM_NAME, sg.IceHandShader.CHAMS_SHAPE_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.ICE_PARAMS_UNIFORM_NAME, sg.IceHandShader.ICE_PARAMS_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.ICE_EXTRA_UNIFORM_NAME, sg.IceHandShader.ICE_EXTRA_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.ICE_FRAME_UNIFORM_NAME, sg.IceHandShader.ICE_FRAME_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.ICE_LIGHT_UNIFORM_NAME, sg.IceHandShader.ICE_LIGHT_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.ICE_GLASS_UNIFORM_NAME, sg.IceHandShader.ICE_GLASS_UNIFORM_TYPE, 4),
      uniform(sg.IceHandShader.ICE_CRYSTAL_UNIFORM_NAME, sg.IceHandShader.ICE_CRYSTAL_UNIFORM_TYPE, 4)
   );
   private static final String VERTEX_SOURCE = "        #version 150\n\n        in vec3 Position;\n        in vec4 Color;\n        in vec2 UV0;\n        in vec3 Normal;\n\n        uniform mat4 ModelViewMat;\n        uniform mat4 ProjMat;\n\n        out vec3 surface;\n        out vec3 eyePos;\n        out vec3 posed;\n        out vec3 rawNormal;\n        out vec2 skin;\n        out vec4 tint;\n\n        void main()\n        {\n            vec4 view = ModelViewMat * vec4(Position, 1.0);\n            gl_Position = ProjMat * view;\n\n            surface = normalize((ModelViewMat * vec4(Normal, 0.0)).xyz);\n            eyePos = view.xyz;\n            posed = Position;\n            rawNormal = Normal;\n            skin = UV0;\n            tint = Color;\n        }\n";
   private static final String FRAGMENT_SOURCE = "        #version 150\n        uniform sampler2D Sampler0;\n        uniform sampler2D Sampler3;\n        uniform sampler2D Sampler4;\n        uniform vec2 ScreenSize;\n        uniform vec4 ChamsColor;\n        uniform vec4 ChamsShape;\n        uniform vec4 IceParams;\n        uniform vec4 IceExtra;\n        uniform vec4 IceFrame;\n        uniform vec4 IceLight;\n        uniform vec4 IceGlass;\n        uniform vec4 IceCrystal;\n        in vec3 surface;\n        in vec3 eyePos;\n        in vec3 posed;\n        in vec3 rawNormal;\n        in vec2 skin;\n        in vec4 tint;\n        out vec4 fragColor;\n\n        const int ICE_LAYERS = 4;\n\n        float luma(vec3 c)\n        {\n            return dot(c, vec3(0.2126, 0.7152, 0.0722));\n        }\n        vec3 sceneAt(vec2 uv)\n        {\n            return texture(Sampler4, clamp(uv, vec2(0.002), vec2(0.998))).rgb;\n        }\n        vec2 hash2(vec2 p)\n        {\n            p = vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)));\n            return fract(sin(p) * 43758.5453);\n        }\n        float valueNoise(vec2 p)\n        {\n            vec2 cellId = floor(p);\n            vec2 local = fract(p);\n            local = local * local * (3.0 - 2.0 * local);\n            float a = hash2(cellId).x;\n            float b = hash2(cellId + vec2(1.0, 0.0)).x;\n            float c = hash2(cellId + vec2(0.0, 1.0)).x;\n            float d = hash2(cellId + vec2(1.0, 1.0)).x;\n            return mix(mix(a, b, local.x), mix(c, d, local.x), local.y);\n        }\n\n        vec2 lensSlope(vec2 p)\n        {\n            float step = 0.35;\n            float dx = valueNoise(p + vec2(step, 0.0)) - valueNoise(p - vec2(step, 0.0));\n            float dy = valueNoise(p + vec2(0.0, step)) - valueNoise(p - vec2(0.0, step));\n            float dx2 = valueNoise(p * 2.7 + vec2(step, 0.0)) - valueNoise(p * 2.7 - vec2(step, 0.0));\n            float dy2 = valueNoise(p * 2.7 + vec2(0.0, step)) - valueNoise(p * 2.7 - vec2(0.0, step));\n            return vec2(dx, dy) * 2.2 + vec2(dx2, dy2) * 0.7;\n        }\n        vec2 anchoredUv()\n        {\n            float screenAspect = ScreenSize.x / max(1.0, ScreenSize.y);\n            vec2 cover = screenAspect > IceFrame.x\n                ? vec2(1.0, IceFrame.x / screenAspect)\n                : vec2(screenAspect / IceFrame.x, 1.0);\n            vec2 screen = gl_FragCoord.xy / ScreenSize;\n            screen.y = 1.0 - screen.y;\n            return (screen - 0.5) * cover / max(0.05, IceFrame.y) + 0.5 + IceFrame.zw;\n        }\n        vec3 iceInterior(vec3 n, vec3 v, vec2 warp, float depth)\n        {\n            vec2 base = anchoredUv();\n            vec3 sum = vec3(0.0);\n            float weight = 0.0;\n\n            for (int i = 0; i < ICE_LAYERS; i++)\n            {\n                float slice = float(i) / float(ICE_LAYERS - 1);\n                vec3 dir = refract(-v, n, mix(0.62, 0.98, slice));\n                if (dot(dir, dir) < 0.0001)\n                {\n                    dir = reflect(-v, n);\n                }\n                vec2 uv = base + dir.xy * depth * (0.02 + 0.05 * slice) + warp * (0.35 + slice);\n                float w = 1.0 - slice * 0.55;\n                sum += texture(Sampler4, clamp(uv, vec2(0.002), vec2(0.998))).rgb * w;\n                weight += w;\n            }\n            return sum / max(0.0001, weight);\n        }\n        void main()\n        {\n            vec4 own = texture(Sampler0, skin) * tint;\n            if (own.a < 0.1)\n            {\n                discard;\n            }\n            vec2 texel = 1.0 / ScreenSize;\n            vec3 n = normalize(surface);\n            vec3 paint = mix(own.rgb, ChamsColor.rgb, ChamsColor.a);\n            if (IceParams.x > 0.001)\n            {\n                vec3 v = normalize(-eyePos);\n                float ndv = clamp(dot(n, v), 0.0, 1.0);\n                float fresnel = pow(1.0 - ndv, 3.0);\n\n                vec3 bent = n;\n                if (IceCrystal.y > 0.001)\n                {\n                    vec3 axis = abs(normalize(rawNormal));\n                    vec2 lensUv = axis.x > max(axis.y, axis.z)\n                        ? posed.zy\n                        : (axis.y > axis.z ? posed.xz : posed.xy);\n                    bent = normalize(n + vec3(lensSlope(lensUv * max(0.5, IceCrystal.x)) * IceCrystal.y, 0.0));\n                }\n                vec3 bendDir = refract(-v, bent, 0.755);\n                if (dot(bendDir, bendDir) < 0.0001)\n                {\n                    bendDir = reflect(-v, bent);\n                }\n                vec2 facet = vec2(n.x, -n.y) * IceGlass.x * 0.018 + vec2(bendDir.x, -bendDir.y) * IceCrystal.z;\n                vec2 base = anchoredUv() + facet;\n                vec3 ice;\n\n                if (IceGlass.y > 0.001)\n                {\n                    vec2 spread = facet * IceGlass.y * 0.35;\n                    ice = vec3(\n                        sceneAt(base + spread).r,\n                        sceneAt(base).g,\n                        sceneAt(base - spread).b\n                    );\n                }\n                else\n                {\n                    ice = sceneAt(base);\n                }\n\n                float shade = 1.0;\n                if (IceLight.x > 0.001)\n                {\n                    shade *= mix(1.0, 0.42 + 1.10 * luma(own.rgb), IceLight.x);\n                }\n                if (IceLight.y > 0.001)\n                {\n                    float lambert = max(dot(n, normalize(vec3(0.30, 0.90, 0.45))), 0.0);\n                    shade *= mix(1.0, 0.68 + 0.58 * lambert, IceLight.y);\n                }\n                ice *= shade;\n\n                if (IceLight.z > 0.001)\n                {\n                    ice = mix(ice, ice * 1.45 + 0.05, clamp(fresnel * IceLight.z, 0.0, 1.0));\n                }\n                if (IceGlass.z > 0.001)\n                {\n                    ice = mix(ice, vec3(0.82, 0.92, 1.0), clamp(fresnel * IceGlass.z, 0.0, 0.85));\n                }\n                if (IceGlass.w > 0.001)\n                {\n                    float streak = pow(max(dot(reflect(-v, bent), normalize(vec3(0.20, 0.85, 0.50))), 0.0), 90.0);\n                    ice += vec3(0.92, 0.97, 1.0) * streak * IceGlass.w;\n                }\n\n                if (IceParams.y > 0.001 || IceParams.z > 0.001)\n                {\n                    vec2 grain = skin * 42.0;\n                    vec2 warp = vec2(\n                        sin(grain.y) + 0.6 * sin(grain.x * 1.7),\n                        sin(grain.x) + 0.6 * sin(grain.y * 1.9)\n                    ) * IceParams.z * 0.004;\n                    ice = iceInterior(n, v, warp, IceParams.y) * shade;\n                }\n                if (IceExtra.x > 0.001)\n                {\n                    vec2 behindUv = clamp(gl_FragCoord.xy * texel + n.xy * IceExtra.w * texel, vec2(0.0), vec2(1.0));\n                    ice = mix(ice, texture(Sampler3, behindUv).rgb, IceExtra.x * (1.0 - fresnel));\n                }\n                if (IceExtra.y > 0.001)\n                {\n                    ice = mix(ice, ice * vec3(0.74, 0.88, 1.12), IceExtra.y);\n                }\n                if (IceParams.w > 0.001)\n                {\n                    ice += vec3(0.60, 0.80, 1.0) * fresnel * fresnel * IceParams.w;\n                }\n                if (IceExtra.z > 0.001)\n                {\n                    vec3 light = normalize(vec3(0.35, 0.78, 0.52));\n                    ice += vec3(0.86, 0.94, 1.0) * pow(max(dot(reflect(-v, n), light), 0.0), 46.0) * IceExtra.z;\n                }\n                fragColor = vec4(ice, own.a);\n                return;\n            }\n\n            if (ChamsShape.w < 0.999)\n            {\n                vec2 uv = gl_FragCoord.xy * texel + n.xy * ChamsShape.z * texel;\n                int steps = int(ChamsShape.y);\n                float radius = ChamsShape.x;\n                vec3 behind = vec3(0.0);\n                float weight = 0.0;\n                for (int x = -steps; x <= steps; x++)\n                {\n                    for (int y = -steps; y <= steps; y++)\n                    {\n                        vec2 step = vec2(float(x), float(y)) / max(1.0, float(steps));\n                        float w = max(0.0, 1.0 - length(step));\n                        behind += texture(Sampler3, clamp(uv + step * radius * texel, vec2(0.0), vec2(1.0))).rgb * w;\n                        weight += w;\n                    }\n                }\n                paint = mix(behind / max(0.0001, weight), ChamsColor.rgb, ChamsShape.w);\n            }\n            fragColor = vec4(paint, own.a);\n        }\n";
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
   private static float iceStrength;
   private static float interiorDepth;
   private static float turbulence;
   private static float rimGlow;
   private static float backgroundTransparency;
   private static float blueTint;
   private static float specularStrength;
   private static int imageTexture;
   private static float imageAspect = sg.IceHandShader.DEFAULT_IMAGE_ASPECT;
   private static float imageZoom = 1.0F;
   private static float imageOffsetX;
   private static float imageOffsetY;
   private static float skinLighting = 1.0F;
   private static float diffuseLighting = sg.IceHandShader.DEFAULT_DIFFUSE_LIGHTING;
   private static float fresnelBoost = sg.IceHandShader.DEFAULT_FRESNEL_BOOST;
   private static float glassRefraction = sg.IceHandShader.DEFAULT_GLASS_REFRACTION;
   private static float chromaticAberration = sg.IceHandShader.DEFAULT_CHROMATIC_ABERRATION;
   private static float frostStrength = sg.IceHandShader.DEFAULT_FROST_STRENGTH;
   private static float streakStrength = sg.IceHandShader.DEFAULT_STREAK_STRENGTH;
   private static float crystalScale = sg.IceHandShader.DEFAULT_CRYSTAL_SCALE;
   private static float crystalLensStrength = sg.IceHandShader.DEFAULT_CRYSTAL_LENS_STRENGTH;
   private static float crystalOffset = sg.IceHandShader.DEFAULT_CRYSTAL_OFFSET;
   private static final float RED_CHANNEL_SCALE = 255.0F;
   private static final float GREEN_CHANNEL_SCALE = 255.0F;
   private static final float BLUE_CHANNEL_SCALE = 255.0F;
   private static final String CHAMS_COLOR_UNIFORM = "ChamsColor";
   private static final String CHAMS_SHAPE_UNIFORM = "ChamsShape";
   private static final String ICE_PARAMS_UNIFORM = "IceParams";
   private static final String ICE_EXTRA_UNIFORM = "IceExtra";
   private static final String ICE_FRAME_UNIFORM = "IceFrame";
   private static final String ICE_LIGHT_UNIFORM = "IceLight";
   private static final String ICE_GLASS_UNIFORM = "IceGlass";
   private static final String ICE_CRYSTAL_UNIFORM = "IceCrystal";
   private static final String ACTIVE_VERTEX_SOURCE = "        #version 150\n\n        in vec3 Position;\n        in vec4 Color;\n        in vec2 UV0;\n        in vec3 Normal;\n\n        uniform mat4 ModelViewMat;\n        uniform mat4 ProjMat;\n\n        out vec3 surface;\n        out vec3 eyePos;\n        out vec3 posed;\n        out vec3 rawNormal;\n        out vec2 skin;\n        out vec4 tint;\n\n        void main()\n        {\n            vec4 view = ModelViewMat * vec4(Position, 1.0);\n            gl_Position = ProjMat * view;\n\n            surface = normalize((ModelViewMat * vec4(Normal, 0.0)).xyz);\n            eyePos = view.xyz;\n            posed = Position;\n            rawNormal = Normal;\n            skin = UV0;\n            tint = Color;\n        }\n";
   private static final String ACTIVE_FRAGMENT_SOURCE = "        #version 150\n        uniform sampler2D Sampler0;\n        uniform sampler2D Sampler3;\n        uniform sampler2D Sampler4;\n        uniform vec2 ScreenSize;\n        uniform vec4 ChamsColor;\n        uniform vec4 ChamsShape;\n        uniform vec4 IceParams;\n        uniform vec4 IceExtra;\n        uniform vec4 IceFrame;\n        uniform vec4 IceLight;\n        uniform vec4 IceGlass;\n        uniform vec4 IceCrystal;\n        in vec3 surface;\n        in vec3 eyePos;\n        in vec3 posed;\n        in vec3 rawNormal;\n        in vec2 skin;\n        in vec4 tint;\n        out vec4 fragColor;\n\n        const int ICE_LAYERS = 4;\n\n        float luma(vec3 c)\n        {\n            return dot(c, vec3(0.2126, 0.7152, 0.0722));\n        }\n        vec3 sceneAt(vec2 uv)\n        {\n            return texture(Sampler4, clamp(uv, vec2(0.002), vec2(0.998))).rgb;\n        }\n        vec2 hash2(vec2 p)\n        {\n            p = vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)));\n            return fract(sin(p) * 43758.5453);\n        }\n        float valueNoise(vec2 p)\n        {\n            vec2 cellId = floor(p);\n            vec2 local = fract(p);\n            local = local * local * (3.0 - 2.0 * local);\n            float a = hash2(cellId).x;\n            float b = hash2(cellId + vec2(1.0, 0.0)).x;\n            float c = hash2(cellId + vec2(0.0, 1.0)).x;\n            float d = hash2(cellId + vec2(1.0, 1.0)).x;\n            return mix(mix(a, b, local.x), mix(c, d, local.x), local.y);\n        }\n\n        vec2 lensSlope(vec2 p)\n        {\n            float step = 0.35;\n            float dx = valueNoise(p + vec2(step, 0.0)) - valueNoise(p - vec2(step, 0.0));\n            float dy = valueNoise(p + vec2(0.0, step)) - valueNoise(p - vec2(0.0, step));\n            float dx2 = valueNoise(p * 2.7 + vec2(step, 0.0)) - valueNoise(p * 2.7 - vec2(step, 0.0));\n            float dy2 = valueNoise(p * 2.7 + vec2(0.0, step)) - valueNoise(p * 2.7 - vec2(0.0, step));\n            return vec2(dx, dy) * 2.2 + vec2(dx2, dy2) * 0.7;\n        }\n        vec2 anchoredUv()\n        {\n            float screenAspect = ScreenSize.x / max(1.0, ScreenSize.y);\n            vec2 cover = screenAspect > IceFrame.x\n                ? vec2(1.0, IceFrame.x / screenAspect)\n                : vec2(screenAspect / IceFrame.x, 1.0);\n            vec2 screen = gl_FragCoord.xy / ScreenSize;\n            screen.y = 1.0 - screen.y;\n            return (screen - 0.5) * cover / max(0.05, IceFrame.y) + 0.5 + IceFrame.zw;\n        }\n        vec3 iceInterior(vec3 n, vec3 v, vec2 warp, float depth)\n        {\n            vec2 base = anchoredUv();\n            vec3 sum = vec3(0.0);\n            float weight = 0.0;\n\n            for (int i = 0; i < ICE_LAYERS; i++)\n            {\n                float slice = float(i) / float(ICE_LAYERS - 1);\n                vec3 dir = refract(-v, n, mix(0.62, 0.98, slice));\n                if (dot(dir, dir) < 0.0001)\n                {\n                    dir = reflect(-v, n);\n                }\n                vec2 uv = base + dir.xy * depth * (0.02 + 0.05 * slice) + warp * (0.35 + slice);\n                float w = 1.0 - slice * 0.55;\n                sum += texture(Sampler4, clamp(uv, vec2(0.002), vec2(0.998))).rgb * w;\n                weight += w;\n            }\n            return sum / max(0.0001, weight);\n        }\n        void main()\n        {\n            vec4 own = texture(Sampler0, skin) * tint;\n            if (own.a < 0.1)\n            {\n                discard;\n            }\n            vec2 texel = 1.0 / ScreenSize;\n            vec3 n = normalize(surface);\n            vec3 paint = mix(own.rgb, ChamsColor.rgb, ChamsColor.a);\n            if (IceParams.x > 0.001)\n            {\n                vec3 v = normalize(-eyePos);\n                float ndv = clamp(dot(n, v), 0.0, 1.0);\n                float fresnel = pow(1.0 - ndv, 3.0);\n\n                vec3 bent = n;\n                if (IceCrystal.y > 0.001)\n                {\n                    vec3 axis = abs(normalize(rawNormal));\n                    vec2 lensUv = axis.x > max(axis.y, axis.z)\n                        ? posed.zy\n                        : (axis.y > axis.z ? posed.xz : posed.xy);\n                    bent = normalize(n + vec3(lensSlope(lensUv * max(0.5, IceCrystal.x)) * IceCrystal.y, 0.0));\n                }\n                vec3 bendDir = refract(-v, bent, 0.755);\n                if (dot(bendDir, bendDir) < 0.0001)\n                {\n                    bendDir = reflect(-v, bent);\n                }\n                vec2 facet = vec2(n.x, -n.y) * IceGlass.x * 0.018 + vec2(bendDir.x, -bendDir.y) * IceCrystal.z;\n                vec2 base = anchoredUv() + facet;\n                vec3 ice;\n\n                if (IceGlass.y > 0.001)\n                {\n                    vec2 spread = facet * IceGlass.y * 0.35;\n                    ice = vec3(\n                        sceneAt(base + spread).r,\n                        sceneAt(base).g,\n                        sceneAt(base - spread).b\n                    );\n                }\n                else\n                {\n                    ice = sceneAt(base);\n                }\n\n                float shade = 1.0;\n                if (IceLight.x > 0.001)\n                {\n                    shade *= mix(1.0, 0.42 + 1.10 * luma(own.rgb), IceLight.x);\n                }\n                if (IceLight.y > 0.001)\n                {\n                    float lambert = max(dot(n, normalize(vec3(0.30, 0.90, 0.45))), 0.0);\n                    shade *= mix(1.0, 0.68 + 0.58 * lambert, IceLight.y);\n                }\n                ice *= shade;\n\n                if (IceLight.z > 0.001)\n                {\n                    ice = mix(ice, ice * 1.45 + 0.05, clamp(fresnel * IceLight.z, 0.0, 1.0));\n                }\n                if (IceGlass.z > 0.001)\n                {\n                    ice = mix(ice, vec3(0.82, 0.92, 1.0), clamp(fresnel * IceGlass.z, 0.0, 0.85));\n                }\n                if (IceGlass.w > 0.001)\n                {\n                    float streak = pow(max(dot(reflect(-v, bent), normalize(vec3(0.20, 0.85, 0.50))), 0.0), 90.0);\n                    ice += vec3(0.92, 0.97, 1.0) * streak * IceGlass.w;\n                }\n\n                if (IceParams.y > 0.001 || IceParams.z > 0.001)\n                {\n                    vec2 grain = skin * 42.0;\n                    vec2 warp = vec2(\n                        sin(grain.y) + 0.6 * sin(grain.x * 1.7),\n                        sin(grain.x) + 0.6 * sin(grain.y * 1.9)\n                    ) * IceParams.z * 0.004;\n                    ice = iceInterior(n, v, warp, IceParams.y) * shade;\n                }\n                if (IceExtra.x > 0.001)\n                {\n                    vec2 behindUv = clamp(gl_FragCoord.xy * texel + n.xy * IceExtra.w * texel, vec2(0.0), vec2(1.0));\n                    ice = mix(ice, texture(Sampler3, behindUv).rgb, IceExtra.x * (1.0 - fresnel));\n                }\n                if (IceExtra.y > 0.001)\n                {\n                    ice = mix(ice, ice * vec3(0.74, 0.88, 1.12), IceExtra.y);\n                }\n                if (IceParams.w > 0.001)\n                {\n                    ice += vec3(0.60, 0.80, 1.0) * fresnel * fresnel * IceParams.w;\n                }\n                if (IceExtra.z > 0.001)\n                {\n                    vec3 light = normalize(vec3(0.35, 0.78, 0.52));\n                    ice += vec3(0.86, 0.94, 1.0) * pow(max(dot(reflect(-v, n), light), 0.0), 46.0) * IceExtra.z;\n                }\n                fragColor = vec4(ice, own.a);\n                return;\n            }\n\n            if (ChamsShape.w < 0.999)\n            {\n                vec2 uv = gl_FragCoord.xy * texel + n.xy * ChamsShape.z * texel;\n                int steps = int(ChamsShape.y);\n                float radius = ChamsShape.x;\n                vec3 behind = vec3(0.0);\n                float weight = 0.0;\n                for (int x = -steps; x <= steps; x++)\n                {\n                    for (int y = -steps; y <= steps; y++)\n                    {\n                        vec2 step = vec2(float(x), float(y)) / max(1.0, float(steps));\n                        float w = max(0.0, 1.0 - length(step));\n                        behind += texture(Sampler3, clamp(uv + step * radius * texel, vec2(0.0), vec2(1.0))).rgb * w;\n                        weight += w;\n                    }\n                }\n                paint = mix(behind / max(0.0001, weight), ChamsColor.rgb, ChamsShape.w);\n            }\n            fragColor = vec4(paint, own.a);\n        }\n";
   private static final String COMPILE_FAILURE_MESSAGE = "Не удалось собрать шейдер ледяных рук, эффект выключен";
   private static final String VERTEX_RESOURCE_PATH = "britva/fx_hand_ice_vertex";
   private static final String FRAGMENT_RESOURCE_PATH = "britva/fx_hand_ice_fragment";
   private static final String SKIN_SAMPLER_NAME = "Sampler0";
   private static final String BACKGROUND_SAMPLER_NAME = "Sampler3";
   private static final String IMAGE_SAMPLER_NAME = "Sampler4";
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
   private static final String ICE_PARAMS_UNIFORM_NAME = "IceParams";
   private static final String ICE_PARAMS_UNIFORM_TYPE = "float";
   private static final String ICE_EXTRA_UNIFORM_NAME = "IceExtra";
   private static final String ICE_EXTRA_UNIFORM_TYPE = "float";
   private static final String ICE_FRAME_UNIFORM_NAME = "IceFrame";
   private static final String ICE_FRAME_UNIFORM_TYPE = "float";
   private static final String ICE_LIGHT_UNIFORM_NAME = "IceLight";
   private static final String ICE_LIGHT_UNIFORM_TYPE = "float";
   private static final String ICE_GLASS_UNIFORM_NAME = "IceGlass";
   private static final String ICE_GLASS_UNIFORM_TYPE = "float";
   private static final String ICE_CRYSTAL_UNIFORM_NAME = "IceCrystal";
   private static final String ICE_CRYSTAL_UNIFORM_TYPE = "float";
   private static final float DEFAULT_IMAGE_ASPECT = 1.5F;
   private static final float DEFAULT_DIFFUSE_LIGHTING = 0.55F;
   private static final float DEFAULT_FRESNEL_BOOST = 0.35F;
   private static final float DEFAULT_GLASS_REFRACTION = 0.7F;
   private static final float DEFAULT_CHROMATIC_ABERRATION = 0.6F;
   private static final float DEFAULT_FROST_STRENGTH = 0.45F;
   private static final float DEFAULT_STREAK_STRENGTH = 0.5F;
   private static final float DEFAULT_CRYSTAL_SCALE = 26.0F;
   private static final float DEFAULT_CRYSTAL_LENS_STRENGTH = 0.7F;
   private static final float DEFAULT_CRYSTAL_OFFSET = 0.05F;

   public static void setLighting(float requestedSkinLighting, float requestedDiffuseLighting, float requestedFresnelBoost) {
      skinLighting = requestedSkinLighting;
      diffuseLighting = requestedDiffuseLighting;
      fresnelBoost = requestedFresnelBoost;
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

   public static void setCrystal(float requestedCrystalScale, float requestedCrystalLensStrength, float requestedCrystalOffset) {
      crystalScale = requestedCrystalScale;
      crystalLensStrength = requestedCrystalLensStrength;
      crystalOffset = requestedCrystalOffset;
   }

   public static void setGlass(float requestedGlassRefraction, float requestedChromaticAberration, float requestedFrostStrength, float requestedStreakStrength) {
      glassRefraction = requestedGlassRefraction;
      chromaticAberration = requestedChromaticAberration;
      frostStrength = requestedFrostStrength;
      streakStrength = requestedStreakStrength;
   }

   public static void setChams(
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

   private static ShaderProgramConfig.Uniform uniform(String name, String type, int componentCount) {
      return new ShaderProgramConfig.Uniform(name, type, componentCount, List.of(0.0F));
   }

   public static void setIce(
      float requestedIceStrength,
      float requestedInteriorDepth,
      float requestedTurbulence,
      float requestedRimGlow,
      float requestedBackgroundTransparency,
      float requestedBlueTint,
      float requestedSpecularStrength,
      int requestedImageTexture
   ) {
      iceStrength = requestedImageTexture == 0 ? 0.0F : requestedIceStrength;
      interiorDepth = requestedInteriorDepth;
      turbulence = requestedTurbulence;
      rimGlow = requestedRimGlow;
      backgroundTransparency = requestedBackgroundTransparency;
      blueTint = requestedBlueTint;
      specularStrength = requestedSpecularStrength;
      imageTexture = requestedImageTexture;
   }

   public static void setImageFrame(float requestedImageAspect, float requestedImageZoom, float requestedImageOffsetX, float requestedImageOffsetY) {
      imageAspect = requestedImageAspect;
      imageZoom = requestedImageZoom;
      imageOffsetX = requestedImageOffsetX;
      imageOffsetY = requestedImageOffsetY;
   }

   @Nullable
   public static CompiledShaderProgram getShader() {
      CompiledShaderProgram program = loadShader();
      if (program != null) {
         program.safeGetUniform(CHAMS_COLOR_UNIFORM).set(colorRed, colorGreen, colorBlue, colorMix);
         program.safeGetUniform(CHAMS_SHAPE_UNIFORM).set(blurRadius, blurSteps, refractionPixels, backgroundColorMix);
         program.safeGetUniform(ICE_PARAMS_UNIFORM).set(iceStrength, interiorDepth, turbulence, rimGlow);
         program.safeGetUniform(ICE_EXTRA_UNIFORM).set(backgroundTransparency, blueTint, specularStrength, refractionPixels);
         program.safeGetUniform(ICE_FRAME_UNIFORM).set(imageAspect, imageZoom, imageOffsetX, imageOffsetY);
         program.safeGetUniform(ICE_LIGHT_UNIFORM).set(skinLighting, diffuseLighting, fresnelBoost, 0.0F);
         program.safeGetUniform(ICE_GLASS_UNIFORM).set(glassRefraction, chromaticAberration, frostStrength, streakStrength);
         program.safeGetUniform(ICE_CRYSTAL_UNIFORM).set(crystalScale, crystalLensStrength, crystalOffset, 0.0F);
         RenderSystem.setShaderTexture(3, backgroundTexture);
         RenderSystem.setShaderTexture(4, imageTexture);
      }

      return program;
   }
}

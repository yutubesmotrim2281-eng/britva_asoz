package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import sg.AuroraShader;
import sg.LazyValue;
import sg.AuroraNoiseTexture;
import sg.ShaderPackManager;
import sg.SkyDomeMesh;
import sg.AuroraOverlayTarget;

public class SkyShader extends Module {
   public static sg.LazyValue<SkyShader> INSTANCE = sg.LazyValue.of(() -> Module.getModule(SkyShader.class));
   public static final String БЭ = "Северное сияние";
   public ModeSetting effect;
   public SliderSetting speed;
   public SliderSetting brightness;
   public SliderSetting scale;
   public SliderSetting intensity;
   public SliderSetting density;
   public BooleanSetting themeColor;
   public SliderSetting hue;
   public BooleanSetting hideSunAndStars;
   private static final float Й_ = 1.0F;
   private static final int к0 = 100;
   private static final int кс = 4;
   private static final float Йм = 120.0F;
   private static final float ЙШ = 380.0F;
   private static final float Йд = 110.0F;
   private static final float нч = 2600.0F;
   private static final float нЬ = -1.0F;
   private static final long 西Б = 120000L;
   private static final float[] FULLSCREEN_QUAD_VERTICES = new float[]{
      SkyShader.QUAD_FIRST_MIN_X, SkyShader.QUAD_FIRST_MIN_Y, 1.0F, SkyShader.QUAD_SECOND_MIN_Y, SkyShader.QUAD_THIRD_MIN_X, 1.0F, SkyShader.QUAD_FOURTH_MIN_X, 1.0F, 1.0F, SkyShader.QUAD_FIFTH_MIN_Y, 1.0F, 1.0F
   };
   private int vertexArray;
   private int vertexBuffer;
   private boolean renderFailed;
   private final long createdAtMillis;
   private final Map<String, Integer> programsByEffect;
   private final Map<String, int[]> uniformLocationsByEffect;
   private final float[] cameraRotationMatrix;
   private static final String БД = "#version 150\n\nin vec2 Position;\n\nvoid main() {\n    gl_Position = vec4(Position, 1.0, 1.0);\n}\n";
   private static final String Б弟 = "#version 150\n\nout vec4 fragColor;\n\nuniform vec2 uResolution;\nuniform vec3 uColor;\nuniform float uTime;\nuniform float uAlpha;\nuniform float uSpeed;\nuniform float uScale;\nuniform float uIntensity;\n// Раскрытие луча: (tan(fov/2) * aspect, tan(fov/2)) и поворот камеры rotY*rotX.\n// Оба одинаковы для всего кадра, поэтому считаются на процессоре — см. skyRay.\nuniform vec2 uRayScale;\nuniform mat3 uCameraRot;\n\nvec3 skyRay() {\n    vec2 uv = gl_FragCoord.xy / uResolution;\n    vec2 sp = uv * 2.0 - 1.0;\n    vec3 rayV = normalize(vec3(sp.x * uRayScale.x, sp.y * uRayScale.y, 1.0));\n    return uCameraRot * rayV;\n}\n";
   private static final String Бт = "float hash3(vec3 p) {\n    p = fract(p * vec3(443.8975, 397.2973, 491.1871));\n    p += dot(p, p.yxz + 19.19);\n    return fract((p.x + p.y) * p.z);\n}\n\nfloat noise3D(vec3 p) {\n    vec3 i = floor(p);\n    vec3 f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return mix(\n        mix(mix(hash3(i), hash3(i + vec3(1.0, 0.0, 0.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 0.0)), hash3(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),\n        mix(mix(hash3(i + vec3(0.0, 0.0, 1.0)), hash3(i + vec3(1.0, 0.0, 1.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 1.0)), hash3(i + vec3(1.0, 1.0, 1.0)), f.x), f.y),\n        f.z\n    );\n}\n\nfloat fbm(vec3 p) {\n    float v = 0.0;\n    float a = 0.5;\n    vec3 shift = vec3(100.0);\n    for (int i = 0; i < 3; ++i) {\n        v += a * noise3D(p);\n        p = p * 2.0 + shift;\n        a *= 0.5;\n    }\n    return v;\n}\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    float time = uTime * uSpeed * 0.3;\n    vec3 p = rayW * (uScale * 0.3 + 0.5);\n\n    vec3 q = vec3(0.0);\n    q.x = fbm(p + vec3(0.0, time * 0.4, 0.0));\n    q.y = fbm(p + vec3(1.3, 0.8, time * 0.3));\n    q.z = fbm(p + vec3(2.8, time * 0.5, 1.1));\n\n    vec3 r = vec3(0.0);\n    r.x = fbm(p + 1.2 * q + vec3(1.7, 9.2, time * 0.6));\n    r.y = fbm(p + 1.2 * q + vec3(8.3, 2.8, time * 0.4));\n    r.z = fbm(p + 1.2 * q + vec3(3.2, 1.4, time * 0.5));\n\n    float f = fbm(p + r * 1.8);\n    vec3 color1 = uColor;\n    vec3 color2 = vec3(uColor.b, uColor.r, uColor.g);\n    vec3 color3 = vec3(1.0) - uColor * 0.5;\n    vec3 finalColor = mix(color1, color2, clamp(f * f * 4.0, 0.0, 1.0));\n    finalColor = mix(finalColor, color3, clamp(length(q), 0.0, 1.0));\n    finalColor = mix(finalColor, color1 * 1.5, clamp(length(r.xy), 0.0, 1.0));\n    finalColor *= (f * 1.8 + uIntensity * 12.0);\n    finalColor = mix(vec3(0.003, 0.003, 0.008), finalColor, uAlpha);\n\n    fragColor = vec4(finalColor, uAlpha);\n}\n";
   private static final String Б7 = "float hash3(vec3 p) {\n    p = fract(p * vec3(443.8975, 397.2973, 491.1871));\n    p += dot(p, p.yxz + 19.19);\n    return fract((p.x + p.y) * p.z);\n}\n\nfloat noise3D(vec3 p) {\n    vec3 i = floor(p);\n    vec3 f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return mix(\n        mix(mix(hash3(i), hash3(i + vec3(1.0, 0.0, 0.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 0.0)), hash3(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),\n        mix(mix(hash3(i + vec3(0.0, 0.0, 1.0)), hash3(i + vec3(1.0, 0.0, 1.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 1.0)), hash3(i + vec3(1.0, 1.0, 1.0)), f.x), f.y),\n        f.z\n    );\n}\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    vec3 darkBackground = uColor * 0.02;\n    float time = uTime * uSpeed * 0.4;\n    vec3 p = rayW * (uScale * 0.4 + 0.8);\n    vec3 warp = vec3(\n        noise3D(p + vec3(0.0, time * 0.8, 0.0)),\n        noise3D(p + vec3(time * 0.6, 12.4, time * 0.4)),\n        noise3D(p + vec3(27.1, 0.0, time * 0.7))\n    ) * 1.2;\n\n    vec3 distortedRay = normalize(rayW + warp * 0.45);\n\n    float lineBloom = 0.0;\n    float lineCore = 0.0;\n    for (int i = 0; i < 4; i++) {\n        float fi = float(i);\n        float wave = sin(distortedRay.x * 2.5 + time + fi * 1.8) *\n                     cos(distortedRay.z * 2.5 - time * 0.6 + fi * 0.7) * 0.45;\n        float organicBend = (noise3D(distortedRay * 2.0 + vec3(time * 0.3, fi * 4.0, time * 0.2)) - 0.5) * 0.6;\n        float targetY = (fi - 1.5) * 0.3 + wave + organicBend;\n        float dist = abs(rayW.y - targetY);\n        float core = exp(-110.0 * dist);\n        float bloom = exp(-11.0 * dist);\n\n        lineCore += core;\n        lineBloom += bloom;\n    }\n\n    vec3 brightColor = uColor * (2.0 + uIntensity * 20.0);\n    vec3 bloomColor = uColor * (0.6 + uIntensity * 10.0);\n\n    vec3 finalColor = darkBackground;\n    finalColor += bloomColor * lineBloom;\n    finalColor += brightColor * lineCore;\n\n    finalColor = mix(vec3(0.002, 0.002, 0.005), finalColor, uAlpha);\n\n    fragColor = vec4(finalColor, uAlpha);\n}\n";
   private static final String Бщ = "float hash(float n) { return fract(sin(n) * 43758.5453123); }\n\nfloat noise(vec3 x) {\n    vec3 p = floor(x);\n    vec3 f = fract(x);\n    f = f*f*(3.0-2.0*f);\n    float n = p.x + p.y*157.0 + 113.0*p.z;\n    return mix(mix(mix(hash(n+0.0), hash(n+1.0), f.x),\n                   mix(hash(n+157.0), hash(n+158.0), f.x), f.y),\n               mix(mix(hash(n+113.0), hash(n+114.0), f.x),\n                   mix(hash(n+270.0), hash(n+271.0), f.x), f.y), f.z);\n}\n\nfloat fbm(vec3 p) {\n    float v = 0.0;\n    float a = 0.5;\n    vec3 shift = vec3(100.0);\n    for (int i = 0; i < 4; ++i) {\n        v += a * noise(p);\n        p = p * 2.0 + shift;\n        a *= 0.5;\n    }\n    return v;\n}\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    vec2 skyUV = vec2(atan(rayW.z, rayW.x), rayW.y / (length(rayW.xz) + 1e-5));\n\n    vec3 cloudPos = rayW * uScale;\n    cloudPos.y += uTime * uSpeed * 0.12;\n    cloudPos.x += uTime * uSpeed * 0.06;\n    float cloudNoise = fbm(cloudPos);\n\n    vec3 baseBg = uColor * 0.08;\n    vec3 cloudColor = mix(baseBg, uColor * 0.32, cloudNoise);\n\n    float timeScale = uTime * 1.3;\n    float strikeInterval = floor(timeScale);\n    float strikeTime = fract(timeScale);\n\n    float hasStrike = step(0.3, hash(strikeInterval * 19.45));\n    float strikeX = (hash(strikeInterval * 37.89) - 0.5) * 3.14159 * 1.3;\n\n    float flash = 0.0;\n    if (hasStrike > 0.5) {\n        if (strikeTime < 0.08) flash = strikeTime / 0.08;\n        else if (strikeTime < 0.16) flash = 1.0 - (strikeTime - 0.08) / 0.08;\n        else if (strikeTime < 0.22) flash = 0.0;\n        else if (strikeTime < 0.32) flash = (strikeTime - 0.22) / 0.1;\n        else flash = 1.0 - (strikeTime - 0.32) / 0.68;\n    }\n    flash = clamp(flash, 0.0, 1.0) * uIntensity * 14.0;\n\n    vec3 boltColor = vec3(0.0);\n    if (flash > 0.05 && skyUV.y > -0.3) {\n        float boltJagged = (fbm(vec3(skyUV.y * 3.5, strikeInterval, 0.0)) - 0.5) * 0.7;\n        float branch = (fbm(vec3(skyUV * 5.5, strikeInterval + 2.0)) - 0.5) * 0.3;\n        float distToBolt = abs(skyUV.x - strikeX - boltJagged - branch);\n\n        float core = exp(-180.0 * distToBolt);\n        float glow = exp(-18.0 * distToBolt);\n        float verticalFade = smoothstep(-0.4, 0.1, skyUV.y) * smoothstep(3.2, 0.6, skyUV.y);\n\n        boltColor = vec3(0.92, 0.95, 1.0) * (core * 3.5 + glow * 1.3) * flash * verticalFade;\n    }\n\n    vec3 finalColor = cloudColor + (uColor * flash * 0.5 * (1.0 - cloudNoise * 0.6));\n    finalColor += boltColor;\n    finalColor = mix(vec3(0.003, 0.003, 0.01), finalColor, uAlpha);\n\n    fragColor = vec4(finalColor, uAlpha);\n}\n";
   private static final String БЖ = "#define MAX_ITER 4\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    vec3 p = rayW * uScale;\n    vec3 i = p;\n    float c = 1.0;\n    float inten = uIntensity;\n\n    for (int n = 0; n < MAX_ITER; n++) {\n        float t = uTime * uSpeed * (1.0 - (3.0 / float(n + 1)));\n        i = p + vec3(\n            cos(t - i.x) + sin(t + i.y),\n            sin(t - i.y) + cos(t + i.z),\n            cos(t - i.z) + sin(t + i.x)\n        );\n        c += 1.0 / length(vec3(\n            p.x / (sin(i.x + t) / inten),\n            p.y / (cos(i.y + t) / inten),\n            p.z / (sin(i.z + t) / inten)\n        ));\n    }\n\n    c /= float(MAX_ITER);\n    c = 1.5 - sqrt(c);\n    float brightness = c * c * c * c;\n\n    vec3 color = uColor * brightness * 1.5 + uColor * 0.2;\n\n    fragColor = vec4(color, uAlpha);\n}\n";
   private static final String MODULE_NAME = "SkyShader";
   private static final String MODULE_DESCRIPTION = "Шейдерное небо";
   private static final String EFFECT_LABEL = "Эффект";
   private static final String DEFAULT_EFFECT = "Fog";
   private static final String FOG_EFFECT_OPTION = "Fog";
   private static final String LINES_EFFECT_OPTION = "Lines";
   private static final String LIGHTNING_EFFECT_OPTION = "Lightning";
   private static final String SPIDER_EGG_EFFECT_OPTION = "SpiderEgg";
   private static final String AURORA_EFFECT_OPTION = "Северное сияние";
   private static final String SPEED_LABEL = "Скорость";
   private static final float MIN_SPEED = 0.1F;
   private static final float MAX_SPEED = 5.0F;
   private static final float SPEED_STEP = 0.1F;
   private static final String BRIGHTNESS_LABEL = "Яркость";
   private static final float DEFAULT_BRIGHTNESS = 0.55F;
   private static final float MIN_BRIGHTNESS = 0.05F;
   private static final float BRIGHTNESS_STEP = 0.05F;
   private static final String SCALE_LABEL = "Масштаб";
   private static final float DEFAULT_SCALE = 5.0F;
   private static final float MIN_SCALE = 0.5F;
   private static final float MAX_SCALE = 20.0F;
   private static final float SCALE_STEP = 0.5F;
   private static final String INTENSITY_LABEL = "Интенсивность";
   private static final float DEFAULT_INTENSITY = 0.02F;
   private static final float MIN_INTENSITY = 0.005F;
   private static final float MAX_INTENSITY = 0.1F;
   private static final float INTENSITY_STEP = 0.005F;
   private static final String DENSITY_LABEL = "Плотность";
   private static final float MIN_DENSITY = 0.1F;
   private static final float DENSITY_STEP = 0.05F;
   private static final String THEME_COLOR_LABEL = "Цвет темы";
   private static final String HUE_LABEL = "Оттенок";
   private static final float DEFAULT_HUE = 210.0F;
   private static final float MAX_HUE = 360.0F;
   private static final String HIDE_SUN_AND_STARS_LABEL = "Убрать солнце и звёзды";
   private static final String RUSSIAN_SKY_SEARCH_ALIAS = "небо";
   private static final String SKY_SEARCH_ALIAS = "sky";
   private static final String RUSSIAN_SHADER_SEARCH_ALIAS = "шейдер";
   private static final String SHADER_SEARCH_ALIAS = "shader";
   private static final String FOG_SEARCH_ALIAS = "туман";
   private static final String LIGHTNING_SEARCH_ALIAS = "молния";
   private static final String AURORA_SEARCH_ALIAS = "сияние";
   private static final String ENGLISH_AURORA_SEARCH_ALIAS = "aurora";
   private static final String NORTHERN_SEARCH_ALIAS = "северное";
   private static final String FULLSCREEN_EXCLUDED_EFFECT = "Северное сияние";
   private static final String AURORA_RENDER_EFFECT = "Северное сияние";
   private static final float MIN_AURORA_ALPHA = 0.002F;
   private static final float AURORA_MIN_HEIGHT = 120.0F;
   private static final float AURORA_MAX_HEIGHT = 380.0F;
   private static final float AURORA_CURTAIN_FREQUENCY = 0.009090909F;
   private static final float AURORA_VIEW_DISTANCE = 2600.0F;
   private static final float AURORA_DIRECTION = -1.0F;
   private static final long TIME_WRAP_TICKS = 120000L;
   private static final float TICK_SECONDS = 0.05F;
   private static final String AURORA_ACTIVE_EXCLUDED_EFFECT = "Северное сияние";
   private static final int CURRENT_PROGRAM_PARAMETER = 35725;
   private static final int VERTEX_ARRAY_BINDING_PARAMETER = 34229;
   private static final int ARRAY_BUFFER_BINDING_PARAMETER = 34964;
   private static final float MILLIS_PER_SECOND = 1000.0F;
   private static final float RED_NORMALIZER = 255.0F;
   private static final float GREEN_NORMALIZER = 255.0F;
   private static final float BLUE_NORMALIZER = 255.0F;
   private static final double HALF_FOV_SCALE = 0.5;
   private static final int RESTORE_ARRAY_BUFFER_TARGET = 34962;
   private static final float HUE_DEGREES = 360.0F;
   private static final float SATURATION = 0.85F;
   private static final float MIN_PROJECTION_SCALE = 1.0E-4F;
   private static final double FOV_ANGLE_SCALE = 2.0;
   private static final float FALLBACK_FOV_DEGREES = 70.0F;
   private static final int QUAD_VERTEX_ARRAY_BINDING_PARAMETER = 34229;
   private static final int QUAD_ARRAY_BUFFER_BINDING_PARAMETER = 34964;
   private static final int QUAD_ARRAY_BUFFER_TARGET = 34962;
   private static final int QUAD_UPLOAD_TARGET = 34962;
   private static final int QUAD_BUFFER_USAGE = 35044;
   private static final int QUAD_RESTORE_BUFFER_TARGET = 34962;
   private static final String LINES_PROGRAM_EFFECT = "Lines";
   private static final String LIGHTNING_PROGRAM_EFFECT = "Lightning";
   private static final String SPIDER_EGG_PROGRAM_EFFECT = "SpiderEgg";
   private static final String LINES_FRAGMENT_BODY = "float hash3(vec3 p) {\n    p = fract(p * vec3(443.8975, 397.2973, 491.1871));\n    p += dot(p, p.yxz + 19.19);\n    return fract((p.x + p.y) * p.z);\n}\n\nfloat noise3D(vec3 p) {\n    vec3 i = floor(p);\n    vec3 f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return mix(\n        mix(mix(hash3(i), hash3(i + vec3(1.0, 0.0, 0.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 0.0)), hash3(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),\n        mix(mix(hash3(i + vec3(0.0, 0.0, 1.0)), hash3(i + vec3(1.0, 0.0, 1.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 1.0)), hash3(i + vec3(1.0, 1.0, 1.0)), f.x), f.y),\n        f.z\n    );\n}\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    vec3 darkBackground = uColor * 0.02;\n    float time = uTime * uSpeed * 0.4;\n    vec3 p = rayW * (uScale * 0.4 + 0.8);\n    vec3 warp = vec3(\n        noise3D(p + vec3(0.0, time * 0.8, 0.0)),\n        noise3D(p + vec3(time * 0.6, 12.4, time * 0.4)),\n        noise3D(p + vec3(27.1, 0.0, time * 0.7))\n    ) * 1.2;\n\n    vec3 distortedRay = normalize(rayW + warp * 0.45);\n\n    float lineBloom = 0.0;\n    float lineCore = 0.0;\n    for (int i = 0; i < 4; i++) {\n        float fi = float(i);\n        float wave = sin(distortedRay.x * 2.5 + time + fi * 1.8) *\n                     cos(distortedRay.z * 2.5 - time * 0.6 + fi * 0.7) * 0.45;\n        float organicBend = (noise3D(distortedRay * 2.0 + vec3(time * 0.3, fi * 4.0, time * 0.2)) - 0.5) * 0.6;\n        float targetY = (fi - 1.5) * 0.3 + wave + organicBend;\n        float dist = abs(rayW.y - targetY);\n        float core = exp(-110.0 * dist);\n        float bloom = exp(-11.0 * dist);\n\n        lineCore += core;\n        lineBloom += bloom;\n    }\n\n    vec3 brightColor = uColor * (2.0 + uIntensity * 20.0);\n    vec3 bloomColor = uColor * (0.6 + uIntensity * 10.0);\n\n    vec3 finalColor = darkBackground;\n    finalColor += bloomColor * lineBloom;\n    finalColor += brightColor * lineCore;\n\n    finalColor = mix(vec3(0.002, 0.002, 0.005), finalColor, uAlpha);\n\n    fragColor = vec4(finalColor, uAlpha);\n}\n";
   private static final String LIGHTNING_FRAGMENT_BODY = "float hash(float n) { return fract(sin(n) * 43758.5453123); }\n\nfloat noise(vec3 x) {\n    vec3 p = floor(x);\n    vec3 f = fract(x);\n    f = f*f*(3.0-2.0*f);\n    float n = p.x + p.y*157.0 + 113.0*p.z;\n    return mix(mix(mix(hash(n+0.0), hash(n+1.0), f.x),\n                   mix(hash(n+157.0), hash(n+158.0), f.x), f.y),\n               mix(mix(hash(n+113.0), hash(n+114.0), f.x),\n                   mix(hash(n+270.0), hash(n+271.0), f.x), f.y), f.z);\n}\n\nfloat fbm(vec3 p) {\n    float v = 0.0;\n    float a = 0.5;\n    vec3 shift = vec3(100.0);\n    for (int i = 0; i < 4; ++i) {\n        v += a * noise(p);\n        p = p * 2.0 + shift;\n        a *= 0.5;\n    }\n    return v;\n}\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    vec2 skyUV = vec2(atan(rayW.z, rayW.x), rayW.y / (length(rayW.xz) + 1e-5));\n\n    vec3 cloudPos = rayW * uScale;\n    cloudPos.y += uTime * uSpeed * 0.12;\n    cloudPos.x += uTime * uSpeed * 0.06;\n    float cloudNoise = fbm(cloudPos);\n\n    vec3 baseBg = uColor * 0.08;\n    vec3 cloudColor = mix(baseBg, uColor * 0.32, cloudNoise);\n\n    float timeScale = uTime * 1.3;\n    float strikeInterval = floor(timeScale);\n    float strikeTime = fract(timeScale);\n\n    float hasStrike = step(0.3, hash(strikeInterval * 19.45));\n    float strikeX = (hash(strikeInterval * 37.89) - 0.5) * 3.14159 * 1.3;\n\n    float flash = 0.0;\n    if (hasStrike > 0.5) {\n        if (strikeTime < 0.08) flash = strikeTime / 0.08;\n        else if (strikeTime < 0.16) flash = 1.0 - (strikeTime - 0.08) / 0.08;\n        else if (strikeTime < 0.22) flash = 0.0;\n        else if (strikeTime < 0.32) flash = (strikeTime - 0.22) / 0.1;\n        else flash = 1.0 - (strikeTime - 0.32) / 0.68;\n    }\n    flash = clamp(flash, 0.0, 1.0) * uIntensity * 14.0;\n\n    vec3 boltColor = vec3(0.0);\n    if (flash > 0.05 && skyUV.y > -0.3) {\n        float boltJagged = (fbm(vec3(skyUV.y * 3.5, strikeInterval, 0.0)) - 0.5) * 0.7;\n        float branch = (fbm(vec3(skyUV * 5.5, strikeInterval + 2.0)) - 0.5) * 0.3;\n        float distToBolt = abs(skyUV.x - strikeX - boltJagged - branch);\n\n        float core = exp(-180.0 * distToBolt);\n        float glow = exp(-18.0 * distToBolt);\n        float verticalFade = smoothstep(-0.4, 0.1, skyUV.y) * smoothstep(3.2, 0.6, skyUV.y);\n\n        boltColor = vec3(0.92, 0.95, 1.0) * (core * 3.5 + glow * 1.3) * flash * verticalFade;\n    }\n\n    vec3 finalColor = cloudColor + (uColor * flash * 0.5 * (1.0 - cloudNoise * 0.6));\n    finalColor += boltColor;\n    finalColor = mix(vec3(0.003, 0.003, 0.01), finalColor, uAlpha);\n\n    fragColor = vec4(finalColor, uAlpha);\n}\n";
   private static final String SPIDER_EGG_FRAGMENT_BODY = "#define MAX_ITER 4\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    vec3 p = rayW * uScale;\n    vec3 i = p;\n    float c = 1.0;\n    float inten = uIntensity;\n\n    for (int n = 0; n < MAX_ITER; n++) {\n        float t = uTime * uSpeed * (1.0 - (3.0 / float(n + 1)));\n        i = p + vec3(\n            cos(t - i.x) + sin(t + i.y),\n            sin(t - i.y) + cos(t + i.z),\n            cos(t - i.z) + sin(t + i.x)\n        );\n        c += 1.0 / length(vec3(\n            p.x / (sin(i.x + t) / inten),\n            p.y / (cos(i.y + t) / inten),\n            p.z / (sin(i.z + t) / inten)\n        ));\n    }\n\n    c /= float(MAX_ITER);\n    c = 1.5 - sqrt(c);\n    float brightness = c * c * c * c;\n\n    vec3 color = uColor * brightness * 1.5 + uColor * 0.2;\n\n    fragColor = vec4(color, uAlpha);\n}\n";
   private static final String FOG_FRAGMENT_BODY = "float hash3(vec3 p) {\n    p = fract(p * vec3(443.8975, 397.2973, 491.1871));\n    p += dot(p, p.yxz + 19.19);\n    return fract((p.x + p.y) * p.z);\n}\n\nfloat noise3D(vec3 p) {\n    vec3 i = floor(p);\n    vec3 f = fract(p);\n    f = f * f * (3.0 - 2.0 * f);\n    return mix(\n        mix(mix(hash3(i), hash3(i + vec3(1.0, 0.0, 0.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 0.0)), hash3(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),\n        mix(mix(hash3(i + vec3(0.0, 0.0, 1.0)), hash3(i + vec3(1.0, 0.0, 1.0)), f.x),\n            mix(hash3(i + vec3(0.0, 1.0, 1.0)), hash3(i + vec3(1.0, 1.0, 1.0)), f.x), f.y),\n        f.z\n    );\n}\n\nfloat fbm(vec3 p) {\n    float v = 0.0;\n    float a = 0.5;\n    vec3 shift = vec3(100.0);\n    for (int i = 0; i < 3; ++i) {\n        v += a * noise3D(p);\n        p = p * 2.0 + shift;\n        a *= 0.5;\n    }\n    return v;\n}\n\nvoid main() {\n    vec3 rayW = skyRay();\n\n    float time = uTime * uSpeed * 0.3;\n    vec3 p = rayW * (uScale * 0.3 + 0.5);\n\n    vec3 q = vec3(0.0);\n    q.x = fbm(p + vec3(0.0, time * 0.4, 0.0));\n    q.y = fbm(p + vec3(1.3, 0.8, time * 0.3));\n    q.z = fbm(p + vec3(2.8, time * 0.5, 1.1));\n\n    vec3 r = vec3(0.0);\n    r.x = fbm(p + 1.2 * q + vec3(1.7, 9.2, time * 0.6));\n    r.y = fbm(p + 1.2 * q + vec3(8.3, 2.8, time * 0.4));\n    r.z = fbm(p + 1.2 * q + vec3(3.2, 1.4, time * 0.5));\n\n    float f = fbm(p + r * 1.8);\n    vec3 color1 = uColor;\n    vec3 color2 = vec3(uColor.b, uColor.r, uColor.g);\n    vec3 color3 = vec3(1.0) - uColor * 0.5;\n    vec3 finalColor = mix(color1, color2, clamp(f * f * 4.0, 0.0, 1.0));\n    finalColor = mix(finalColor, color3, clamp(length(q), 0.0, 1.0));\n    finalColor = mix(finalColor, color1 * 1.5, clamp(length(r.xy), 0.0, 1.0));\n    finalColor *= (f * 1.8 + uIntensity * 12.0);\n    finalColor = mix(vec3(0.003, 0.003, 0.008), finalColor, uAlpha);\n\n    fragColor = vec4(finalColor, uAlpha);\n}\n";
   private static final String FULLSCREEN_VERTEX_SOURCE = "#version 150\n\nin vec2 Position;\n\nvoid main() {\n    gl_Position = vec4(Position, 1.0, 1.0);\n}\n";
   private static final String RESOLUTION_UNIFORM = "uResolution";
   private static final String COLOR_UNIFORM = "uColor";
   private static final String TIME_UNIFORM = "uTime";
   private static final String ALPHA_UNIFORM = "uAlpha";
   private static final String SPEED_UNIFORM = "uSpeed";
   private static final String SCALE_UNIFORM = "uScale";
   private static final String INTENSITY_UNIFORM = "uIntensity";
   private static final String RAY_SCALE_UNIFORM = "uRayScale";
   private static final String CAMERA_ROTATION_UNIFORM = "uCameraRot";
   private static final int VERTEX_SHADER_TYPE = 35633;
   private static final int FRAGMENT_SHADER_TYPE = 35632;
   private static final String POSITION_ATTRIBUTE = "Position";
   private static final int PROGRAM_LINK_STATUS_PARAMETER = 35714;
   private static final int SHADER_COMPILE_STATUS_PARAMETER = 35713;
   private static final String HIDE_SUN_AURORA_EXCLUSION = "Северное сияние";
   private static final String HUE_AURORA_EXCLUSION = "Северное сияние";
   private static final String THEME_COLOR_AURORA_EXCLUSION = "Северное сияние";
   private static final String DENSITY_AURORA_EXCLUSION = "Северное сияние";
   private static final String INTENSITY_AURORA_EXCLUSION = "Северное сияние";
   private static final String SCALE_AURORA_EXCLUSION = "Северное сияние";
   private static final String BRIGHTNESS_AURORA_INCLUSION = "Северное сияние";
   private static final float QUAD_FIRST_MIN_X = -1.0F;
   private static final float QUAD_FIRST_MIN_Y = -1.0F;
   private static final float QUAD_SECOND_MIN_Y = -1.0F;
   private static final float QUAD_THIRD_MIN_X = -1.0F;
   private static final float QUAD_FOURTH_MIN_X = -1.0F;
   private static final float QUAD_FIFTH_MIN_Y = -1.0F;

   public static boolean drawFullscreenSky() {
      SkyShader module = getActiveInstance();
      return module != null && !module.effect.isSelected(FULLSCREEN_EXCLUDED_EFFECT) && module.renderFullscreenSky();
   }

   public SkyShader() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.effect = new ModeSetting(EFFECT_LABEL, DEFAULT_EFFECT, FOG_EFFECT_OPTION, LINES_EFFECT_OPTION, LIGHTNING_EFFECT_OPTION, SPIDER_EGG_EFFECT_OPTION, AURORA_EFFECT_OPTION);
      this.speed = new SliderSetting(SPEED_LABEL, 1.0F, MIN_SPEED, MAX_SPEED, SPEED_STEP);
      this.brightness = new SliderSetting(BRIGHTNESS_LABEL, DEFAULT_BRIGHTNESS, MIN_BRIGHTNESS, 1.0F, BRIGHTNESS_STEP).visibleWhen(() -> this.effect.isSelected(BRIGHTNESS_AURORA_INCLUSION));
      this.scale = new SliderSetting(SCALE_LABEL, DEFAULT_SCALE, MIN_SCALE, MAX_SCALE, SCALE_STEP).visibleWhen(() -> !this.effect.isSelected(SCALE_AURORA_EXCLUSION));
      this.intensity = new SliderSetting(INTENSITY_LABEL, DEFAULT_INTENSITY, MIN_INTENSITY, MAX_INTENSITY, INTENSITY_STEP).visibleWhen(() -> !this.effect.isSelected(INTENSITY_AURORA_EXCLUSION));
      this.density = new SliderSetting(DENSITY_LABEL, 1.0F, MIN_DENSITY, 1.0F, DENSITY_STEP).visibleWhen(() -> !this.effect.isSelected(DENSITY_AURORA_EXCLUSION));
      this.themeColor = new BooleanSetting(THEME_COLOR_LABEL, true).visibleWhen(() -> !this.effect.isSelected(THEME_COLOR_AURORA_EXCLUSION));
      this.hue = new SliderSetting(HUE_LABEL, DEFAULT_HUE, 0.0F, MAX_HUE, 1.0F).visibleWhen(() -> !this.themeColor.getValue() && !this.effect.isSelected(HUE_AURORA_EXCLUSION));
      this.hideSunAndStars = new BooleanSetting(HIDE_SUN_AND_STARS_LABEL, true).visibleWhen(() -> !this.effect.isSelected(HIDE_SUN_AURORA_EXCLUSION));
      this.vertexArray = -1;
      this.vertexBuffer = -1;
      this.createdAtMillis = System.currentTimeMillis();
      this.programsByEffect = new HashMap<>();
      this.uniformLocationsByEffect = new HashMap<>();
      this.cameraRotationMatrix = new float[9];
      this.addSettings(this.effect, this.speed, this.brightness, this.scale, this.intensity, this.density, this.themeColor, this.hue, this.hideSunAndStars);
      this.addSearchAliases(RUSSIAN_SKY_SEARCH_ALIAS, SKY_SEARCH_ALIAS, RUSSIAN_SHADER_SEARCH_ALIAS, SHADER_SEARCH_ALIAS, FOG_SEARCH_ALIAS, LIGHTNING_SEARCH_ALIAS, AURORA_SEARCH_ALIAS, ENGLISH_AURORA_SEARCH_ALIAS, NORTHERN_SEARCH_ALIAS);
   }

   public static void drawAuroraSky(ClientLevel level, float partialTick, float skyAlpha) {
      SkyShader module = getActiveInstance();
      if (module != null && module.effect.isSelected(AURORA_RENDER_EFFECT)) {
         float alpha = Mth.clamp(module.brightness.getValue(), 0.0F, 1.0F)
            * Mth.clamp(skyAlpha * 2.0F, 0.0F, 1.0F);
         if (!(alpha <= MIN_AURORA_ALPHA)) {
            int color = ColorUtils.getThemeColor();
            sg.AuroraNoiseTexture.registerTexture();
            sg.AuroraShader.configure(
               color,
               color,
               alpha,
               1.0F,
               AURORA_MIN_HEIGHT,
               AURORA_MAX_HEIGHT,
               AURORA_CURTAIN_FREQUENCY,
               AURORA_VIEW_DISTANCE,
               0.0F,
               AURORA_DIRECTION,
               module.auroraTime(level, partialTick),
               100
            );
            VertexBuffer skyMesh = sg.SkyDomeMesh.get();
            boolean overlayStarted = sg.AuroraOverlayTarget.beginCapture(4);

            try {
               skyMesh.drawWithRenderType(RenderType.aurora());
            } finally {
               if (overlayStarted) {
                  sg.AuroraOverlayTarget.compositeCapture();
               }
            }
         }
      } else {
         sg.AuroraOverlayTarget.releaseTarget();
      }
   }

   private boolean renderFullscreenSky() {
      if (this.renderFailed) {
         return false;
      }

      String effectName = this.effect.getValue();
      int program = this.getOrCreateProgram(effectName);
      int[] uniforms = this.uniformLocationsByEffect.get(effectName);
      if (program != -1 && uniforms != null && this.ensureFullscreenQuad()) {
         int[] viewport = new int[4];
         GL11.glGetIntegerv(2978, viewport);
         float width = viewport[2];
         float height = viewport[3];
         if (!(width <= 0.0F) && !(height <= 0.0F)) {
            int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM_PARAMETER);
            int previousVertexArray = GL11.glGetInteger(VERTEX_ARRAY_BINDING_PARAMETER);
            int previousArrayBuffer = GL11.glGetInteger(ARRAY_BUFFER_BINDING_PARAMETER);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.disableDepthTest();
            GL20.glUseProgram(program);
            float yawRadians = 0.0F;
            float pitchRadians = 0.0F;
            Camera camera = mc.gameRenderer == null ? null : mc.gameRenderer.getMainCamera();
            if (camera != null) {
               yawRadians = (float)Math.toRadians(-camera.getYRot());
               pitchRadians = (float)Math.toRadians(camera.getXRot());
            }

            int color = this.getSkyColor();
            float timeSeconds = (float)(System.currentTimeMillis() - this.createdAtMillis) / MILLIS_PER_SECOND;
            GL20.glUniform2f(uniforms[0], width, height);
            GL20.glUniform3f(
               uniforms[1],
               ColorUtils.red(color) / RED_NORMALIZER,
               ColorUtils.green(color) / GREEN_NORMALIZER,
               ColorUtils.blue(color) / BLUE_NORMALIZER
            );
            GL20.glUniform1f(uniforms[2], timeSeconds);
            GL20.glUniform1f(uniforms[3], this.density.getValue());
            GL20.glUniform1f(uniforms[4], this.speed.getValue());
            GL20.glUniform1f(uniforms[5], this.scale.getValue());
            GL20.glUniform1f(uniforms[6], this.intensity.getValue());
            float tanHalfFov = (float)Math.tan(Math.toRadians(getProjectionFovDegrees()) * HALF_FOV_SCALE);
            GL20.glUniform2f(
               uniforms[7],
               tanHalfFov * (width / height),
               tanHalfFov
            );
            GL20.glUniformMatrix3fv(uniforms[8], false, this.getCameraRotation(yawRadians, pitchRadians));
            GL30.glBindVertexArray(this.vertexArray);
            GL11.glDrawArrays(4, 0, 6);
            GL30.glBindVertexArray(previousVertexArray);
            GL15.glBindBuffer(RESTORE_ARRAY_BUFFER_TARGET, previousArrayBuffer);
            GL20.glUseProgram(previousProgram);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            return true;
         } else {
            return false;
         }
      } else {
         this.renderFailed = true;
         return false;
      }
   }

   private int getOrCreateProgram(String effectName) {
      Integer cachedProgram = this.programsByEffect.get(effectName);
      if (cachedProgram != null) {
         return cachedProgram;
      }

      String fragmentSource = "#version 150\n\nout vec4 fragColor;\n\nuniform vec2 uResolution;\nuniform vec3 uColor;\nuniform float uTime;\nuniform float uAlpha;\nuniform float uSpeed;\nuniform float uScale;\nuniform float uIntensity;\n// Раскрытие луча: (tan(fov/2) * aspect, tan(fov/2)) и поворот камеры rotY*rotX.\n// Оба одинаковы для всего кадра, поэтому считаются на процессоре — см. skyRay.\nuniform vec2 uRayScale;\nuniform mat3 uCameraRot;\n\nvec3 skyRay() {\n    vec2 uv = gl_FragCoord.xy / uResolution;\n    vec2 sp = uv * 2.0 - 1.0;\n    vec3 rayV = normalize(vec3(sp.x * uRayScale.x, sp.y * uRayScale.y, 1.0));\n    return uCameraRot * rayV;\n}\n"
         + switch (effectName) {
            case LINES_PROGRAM_EFFECT -> LINES_FRAGMENT_BODY;
            case LIGHTNING_PROGRAM_EFFECT -> LIGHTNING_FRAGMENT_BODY;
            case SPIDER_EGG_PROGRAM_EFFECT -> SPIDER_EGG_FRAGMENT_BODY;
            default -> FOG_FRAGMENT_BODY;
         };
      int program = this.createProgram(FULLSCREEN_VERTEX_SOURCE, fragmentSource);
      this.programsByEffect.put(effectName, program);
      if (program != -1) {
         this.uniformLocationsByEffect
            .put(
               effectName,
               new int[]{
                  GL20.glGetUniformLocation(program, RESOLUTION_UNIFORM),
                  GL20.glGetUniformLocation(program, COLOR_UNIFORM),
                  GL20.glGetUniformLocation(program, TIME_UNIFORM),
                  GL20.glGetUniformLocation(program, ALPHA_UNIFORM),
                  GL20.glGetUniformLocation(program, SPEED_UNIFORM),
                  GL20.glGetUniformLocation(program, SCALE_UNIFORM),
                  GL20.glGetUniformLocation(program, INTENSITY_UNIFORM),
                  GL20.glGetUniformLocation(program, RAY_SCALE_UNIFORM),
                  GL20.glGetUniformLocation(program, CAMERA_ROTATION_UNIFORM)
               }
            );
      }

      return program;
   }

   public void releaseRenderResources() {
      sg.AuroraOverlayTarget.releaseTarget();

      for (Integer program : this.programsByEffect.values()) {
         if (program != null && program != -1) {
            GL20.glDeleteProgram(program);
         }
      }

      this.programsByEffect.clear();
      this.uniformLocationsByEffect.clear();
      if (this.vertexBuffer != -1) {
         GL15.glDeleteBuffers(this.vertexBuffer);
         this.vertexBuffer = -1;
      }

      if (this.vertexArray != -1) {
         GL30.glDeleteVertexArrays(this.vertexArray);
         this.vertexArray = -1;
      }
   }

   private int getSkyColor() {
      return this.themeColor.getValue() ? ColorUtils.getThemeColor() : Color.HSBtoRGB(this.hue.getValue() / HUE_DEGREES, SATURATION, 1.0F);
   }

   private boolean ensureFullscreenQuad() {
      if (this.vertexArray != -1) {
         return true;
      }

      this.vertexArray = GL30.glGenVertexArrays();
      this.vertexBuffer = GL15.glGenBuffers();
      int previousVertexArray = GL11.glGetInteger(QUAD_VERTEX_ARRAY_BINDING_PARAMETER);
      int previousArrayBuffer = GL11.glGetInteger(QUAD_ARRAY_BUFFER_BINDING_PARAMETER);
      GL30.glBindVertexArray(this.vertexArray);
      GL15.glBindBuffer(QUAD_ARRAY_BUFFER_TARGET, this.vertexBuffer);
      FloatBuffer vertexData = BufferUtils.createFloatBuffer(FULLSCREEN_QUAD_VERTICES.length);
      vertexData.put(FULLSCREEN_QUAD_VERTICES).flip();
      GL15.glBufferData(QUAD_UPLOAD_TARGET, vertexData, QUAD_BUFFER_USAGE);
      GL20.glVertexAttribPointer(0, 2, 5126, false, 8, 0L);
      GL20.glEnableVertexAttribArray(0);
      GL30.glBindVertexArray(previousVertexArray);
      GL15.glBindBuffer(QUAD_RESTORE_BUFFER_TARGET, previousArrayBuffer);
      return true;
   }

   private int createProgram(String vertexSource, String fragmentSource) {
      int vertexShader = this.compileShader(VERTEX_SHADER_TYPE, vertexSource);
      if (vertexShader == 0) {
         return -1;
      } else {
         int fragmentShader = this.compileShader(FRAGMENT_SHADER_TYPE, fragmentSource);
         if (fragmentShader == 0) {
            GL20.glDeleteShader(vertexShader);
            return -1;
         } else {
            int program = GL20.glCreateProgram();
            GL20.glAttachShader(program, vertexShader);
            GL20.glAttachShader(program, fragmentShader);
            GL20.glBindAttribLocation(program, 0, POSITION_ATTRIBUTE);
            GL20.glLinkProgram(program);
            GL20.glDeleteShader(vertexShader);
            GL20.glDeleteShader(fragmentShader);
            if (GL20.glGetProgrami(program, PROGRAM_LINK_STATUS_PARAMETER) == 0) {
               System.err.println("[SosoShader] link error: " + GL20.glGetProgramInfoLog(program));
               GL20.glDeleteProgram(program);
               return -1;
            } else {
               return program;
            }
         }
      }
   }

   private float auroraTime(ClientLevel level, float partialTick) {
      return ((float)(level.getGameTime() % TIME_WRAP_TICKS) + partialTick) * TICK_SECONDS * Math.max(0.0F, this.speed.getValue());
   }

   private static float getProjectionFovDegrees() {
      Matrix4f projection = RenderSystem.getProjectionMatrix();
      if (projection != null) {
         float verticalScale = projection.m11();
         if (verticalScale > MIN_PROJECTION_SCALE) {
            return (float)Math.toDegrees(FOV_ANGLE_SCALE * Math.atan(1.0 / verticalScale));
         }
      }

      return FALLBACK_FOV_DEGREES;
   }

   private float[] getCameraRotation(float yawRadians, float pitchRadians) {
      float cosYaw = (float)Math.cos(yawRadians);
      float sinYaw = (float)Math.sin(yawRadians);
      float cosPitch = (float)Math.cos(pitchRadians);
      float sinPitch = (float)Math.sin(pitchRadians);
      this.cameraRotationMatrix[0] = cosYaw;
      this.cameraRotationMatrix[1] = 0.0F;
      this.cameraRotationMatrix[2] = sinYaw;
      this.cameraRotationMatrix[3] = -sinYaw * sinPitch;
      this.cameraRotationMatrix[4] = cosPitch;
      this.cameraRotationMatrix[5] = cosYaw * sinPitch;
      this.cameraRotationMatrix[6] = -sinYaw * cosPitch;
      this.cameraRotationMatrix[7] = -sinPitch;
      this.cameraRotationMatrix[8] = cosYaw * cosPitch;
      return this.cameraRotationMatrix;
   }

   public static boolean isFullscreenSkyActive() {
      SkyShader module = getActiveInstance();
      return module != null && !module.effect.isSelected(AURORA_ACTIVE_EXCLUDED_EFFECT) && !module.renderFailed;
   }

   private static SkyShader getActiveInstance() {
      if (sg.ShaderPackManager.hasActivePipeline()) {
         return null;
      }

      SkyShader module = INSTANCE.get();
      return module != null && module.isActiveForPrimarySession() ? module : null;
   }

   public static boolean shouldHideSunAndStars() {
      return isFullscreenSkyActive() && INSTANCE.get().hideSunAndStars.getValue();
   }

   private int compileShader(int shaderType, String source) {
      int shader = GL20.glCreateShader(shaderType);
      GL20.glShaderSource(shader, source);
      GL20.glCompileShader(shader);
      if (GL20.glGetShaderi(shader, SHADER_COMPILE_STATUS_PARAMETER) == 0) {
         System.err.println("[SosoShader] compile error: " + GL20.glGetShaderInfoLog(shader));
         GL20.glDeleteShader(shader);
         return 0;
      } else {
         return shader;
      }
   }
}

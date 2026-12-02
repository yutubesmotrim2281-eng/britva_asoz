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

public final class HandTrailShaders {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String VERTEX_SOURCE = "#version 150\nin vec3 Position;\nin vec2 UV0;\nin vec4 Color;\nout vec2 TexCoord;\nvoid main()\n{\n    gl_Position = vec4(Position.xy, 0.0, 1.0);\n    TexCoord = UV0;\n}\n";
   private static final String BLIT_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main() { OutColor = texture(Sampler0, TexCoord); }\n";
   private static final String MASK_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec4 before = texture(Sampler0, TexCoord);\n    vec4 after = texture(Sampler1, TexCoord);\n    vec3 d = abs(after.rgb - before.rgb);\n    float m = max(max(d.r, d.g), d.b) > 0.01 ? 1.0 : 0.0;\n    // Гашение у ВЕРХНЕГО края кадра. Было 7.5% высоты — на 4К это полторы сотни пикселей,\n    // и дым обрывался задолго до верха. Оставляем узкую полосу, только чтобы он не бил\n    // из самой кромки.\n    m *= smoothstep(0.002, 0.014, 1.0 - TexCoord.y);\n    OutColor = vec4(m, m, m, m);\n}\n";
   private static final String SILHOUETTE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec4 before = texture(Sampler0, TexCoord);\n    vec4 after = texture(Sampler1, TexCoord);\n    vec3 d = abs(after.rgb - before.rgb);\n    float m = max(max(d.r, d.g), d.b) > 0.01 ? 1.0 : 0.0;\n    OutColor = vec4(m, m, m, m);\n}\n";
   private static final String KAWASE_DOWN_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform vec2 uOffset;\nuniform vec2 uHalfPixel;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec2 h = uHalfPixel * uOffset;\n    vec4 s = texture(Sampler0, TexCoord) * 4.0;\n    s += texture(Sampler0, TexCoord - h);\n    s += texture(Sampler0, TexCoord + h);\n    s += texture(Sampler0, TexCoord + vec2(h.x, -h.y));\n    s += texture(Sampler0, TexCoord - vec2(h.x, -h.y));\n    OutColor = s / 8.0;\n}\n";
   private static final String KAWASE_UP_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform vec2 uOffset;\nuniform vec2 uHalfPixel;\nuniform vec3 color;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec2 h = uHalfPixel * uOffset;\n    vec4 s = texture(Sampler0, TexCoord + vec2(-h.x * 2.0, 0.0));\n    s += texture(Sampler0, TexCoord + vec2(-h.x, h.y)) * 2.0;\n    s += texture(Sampler0, TexCoord + vec2(0.0, h.y * 2.0));\n    s += texture(Sampler0, TexCoord + vec2(h.x, h.y)) * 2.0;\n    s += texture(Sampler0, TexCoord + vec2(h.x * 2.0, 0.0));\n    s += texture(Sampler0, TexCoord + vec2(h.x, -h.y)) * 2.0;\n    s += texture(Sampler0, TexCoord + vec2(0.0, -h.y * 2.0));\n    s += texture(Sampler0, TexCoord + vec2(-h.x, -h.y)) * 2.0;\n    vec4 r = s / 12.0;\n    OutColor = vec4(r.rgb * color, r.a);\n}\n";
   private static final String TRAIL_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nuniform sampler2D Sampler2;\nuniform vec2 texSize;\nuniform float time;\nuniform float speed;\nuniform float trailBlur;\nuniform float activity;\nuniform float trailFade;\nuniform vec2 camShift;\nuniform float trailZoom;\nuniform vec2 actSides;\nuniform vec4 glowColor;\nin vec2 TexCoord;\nout vec4 OutColor;\nvec2 texel = vec2(0.0);\nfloat sampleMask(vec2 uv) { return texture(Sampler2, clamp(uv, vec2(0.0), vec2(1.0))).r; }\nfloat hash12(vec2 p) { vec3 p3 = fract(vec3(p.xyx) * 0.1031); p3 += dot(p3, p3.yzx + 33.33); return fract((p3.x + p3.y) * p3.z); }\nfloat noise(vec2 p) {\n    vec2 i = floor(p); vec2 f = fract(p); f = f * f * (3.0 - 2.0 * f);\n    float a = hash12(i); float b = hash12(i + vec2(1.0, 0.0)); float c = hash12(i + vec2(0.0, 1.0)); float d = hash12(i + vec2(1.0, 1.0));\n    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n}\nfloat fbm(vec2 p) { float v = 0.0; float a = 0.5; for (int i = 0; i < 4; i++) { v += noise(p) * a; p = p * 2.04 + vec2(19.17, 7.31); a *= 0.5; } return v; }\nvec3 vividColor(vec3 c) { float peak = max(max(c.r, c.g), c.b); if (peak < 0.05) return glowColor.rgb; vec3 v = c / max(peak, 0.20); return clamp(mix(c, v, 0.36) * 1.05, 0.0, 1.0); }\nvoid addSource(vec2 uv, float w, inout vec3 col, inout float al) {\n    float m = sampleMask(uv); if (m <= 0.001) return;\n    vec3 sc = texture(Sampler1, clamp(uv, vec2(0.0), vec2(1.0))).rgb;\n    float sw = m * w; col += vividColor(sc) * sw; al += sw;\n}\nvoid main()\n{\n    texel = 1.0 / max(texSize, vec2(1.0));\n    // Гашение у ВЕРХНЕГО края: было 8.5% высоты кадра — на 4К это под две сотни пикселей,\n    // и дым обрывался задолго до верха. Оставляем узкую полосу у самой кромки.\n    float topFade = smoothstep(0.002, 0.014, 1.0 - TexCoord.y);\n    float speedC = clamp(speed, 0.35, 2.4);\n    float blurRadius = clamp(trailBlur, 0.45, 2.5);\n    float activityC = clamp(activity, 0.0, 1.0);\n    // Потолок поднят: коэффициент приходит уже пересчитанным под длину кадра, и на\n    // 240 кадрах он законно близок к единице. Прежние 0.96 срезали его и возвращали ту же\n    // зависимость от частоты кадров, ради устранения которой пересчёт и делался.\n    float fadeSetting = clamp(trailFade, 0.55, 0.998);\n    float n = fbm(TexCoord * vec2(34.0, 29.0) + vec2(time * 0.13 * speedC, -time * 0.10 * speedC));\n    vec2 curl = vec2(fbm(TexCoord * 28.0 + vec2(time * 0.20 * speedC, 3.1)), fbm(TexCoord * 31.0 + vec2(8.4, -time * 0.17 * speedC))) - 0.5;\n    // Снос следа. Сдвиг — это боковое и вертикальное движение вместе с поворотом камеры,\n    // а масштаб — движение вперёд-назад: облако в воздухе при подходе не съезжает вбок, а\n    // растёт и проходит мимо, сдвигом это не выражается.\n    vec2 prevUv = vec2(0.5) + (TexCoord - vec2(0.5)) * trailZoom + camShift;\n    prevUv += curl * texel * (1.9 + blurRadius * 1.35);\n    // Дыхание в простое было размером до 15 текселей НА КАДР и размазывало накопитель\n    // клином над рукой: рука стоит, а облако растёт. Оставлен едва заметный дрейф.\n    float idle = 1.0 - activityC;\n    vec2 sway = vec2(sin(time * 0.85 * speedC), cos(time * 0.55 * speedC) * 0.32);\n    prevUv += sway * texel * idle * (1.2 + blurRadius * 0.8);\n    // ДИФФУЗИЯ НАКОПИТЕЛЯ. Быстрый замах кладёт силуэт руки дискретными снимками — между\n    // соседними фазами зазор в десяток текселей, и след встаёт «гребёнкой» из ступенек.\n    // Читаем прошлый кадр восемью выборками кольцом радиусом с этот зазор: ступеньки\n    // перекрываются и сливаются в сплошной шлейф. Радиус растёт с движением — на\n    // неподвижной руке размывать нечего, и тонкая кайма остаётся резкой.\n    // АКТИВНОСТЬ КАЖДОЙ СТОРОНЫ ПРИХОДИТ ИЗ JAVA ГОТОВОЙ (движение — обеим, замах и юз\n    // — стороне своей руки). Здесь только плавный переход между половинами экрана.\n    float actSide = clamp(mix(actSides.y, actSides.x, smoothstep(0.40, 0.58, TexCoord.x)), 0.0, 1.0);\n    // Радиус мал и веса гауссоподобны: прежнее кольцо радиусом до 16 текселей с равными\n    // весами не размывало след, а РАЗМНОЖАЛО его восемью копиями — на резком замахе дым\n    // выглядел рваной розеткой. При юзе рука почти неподвижна, копий не видно — потому\n    // юзовый дым и казался «собранным». Теперь оба пути дают одинаково мягкий след.\n    float dr = 3.0 + actSide * 4.0;\n    vec2 dx = vec2(texel.x * dr, 0.0);\n    vec2 dy = vec2(0.0, texel.y * dr);\n    vec2 dd = vec2(texel.x, texel.y) * dr * 0.70;\n    vec4 prev = texture(Sampler0, clamp(prevUv, vec2(0.0), vec2(1.0))) * 0.40;\n    prev += texture(Sampler0, clamp(prevUv + dx, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv - dx, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv + dy, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv - dy, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv + dd, vec2(0.0), vec2(1.0))) * 0.04;\n    prev += texture(Sampler0, clamp(prevUv - dd, vec2(0.0), vec2(1.0))) * 0.04;\n    prev += texture(Sampler0, clamp(prevUv + vec2(dd.x, -dd.y), vec2(0.0), vec2(1.0))) * 0.04;\n    prev += texture(Sampler0, clamp(prevUv - vec2(dd.x, -dd.y), vec2(0.0), vec2(1.0))) * 0.04;\n    vec2 edge = step(vec2(0.0), prevUv) * step(prevUv, vec2(1.0));\n    prev *= edge.x * edge.y;\n    // Затухание СИЛЬНЕЕ гасит на активном махе. При спаме каждая фаза замаха кладёт свой\n    // оттиск силуэта, и при высоком удержании они копятся веером-гребёнкой над рукой.\n    // Ускоряя затухание на движении, оставляем за рукой короткий чистый шлейф вместо\n    // стопки всех прошлых фаз. В покое удержание прежнее — тонкая кайма живёт долго.\n    float fade = fadeSetting - actSide * 0.11;\n    prev.rgb *= fade; prev.a *= fade; prev *= topFade;\n    if (prev.a < 0.006) prev = vec4(0.0);\n    vec3 sourceColor = vec3(0.0); float sourceAlpha = 0.0;\n\n    // ИСТОЧНИК — облако у кисти по маске. Дым рождается ОТ ДВИЖЕНИЯ, а не от присутствия\n    // руки: неподвижной остаётся слабая кайма, полный вес даёт активность своей стороны\n    // (замах, ходьба, юз) — след рисует само накопление движущегося силуэта. Направленный\n    // хвост и веер удара выкошены: стенд показал, что след одинаков с ними и без них, а\n    // веер к тому же взрывал площадь втрое ромбом над рукой.\n    // Слагаемое от настройки длины запечено: на прибитом значении кламп давал единицу.\n    float sourceGain = 0.16 + 0.82 * actSide;\n    float halo = 10.5 + blurRadius * 2.8;\n    for (int i = 0; i < 14; i++) {\n        float fi = float(i);\n        float angle = fi * 2.399963 + time * (0.18 + speedC * 0.09) + n * 2.6;\n        vec2 dir = vec2(cos(angle), sin(angle));\n        vec2 uv = TexCoord - dir * texel * (1.1 + fi * halo / 7.0) - curl * texel * (1.6 + fi * 0.24);\n        addSource(uv, sourceGain * (14.0 - fi) / 14.0, sourceColor, sourceAlpha);\n    }\n    float body = sampleMask(TexCoord);\n    float outside = 1.0 - body * 0.97;\n    float wisps = mix(0.45, 1.16, fbm(TexCoord * 104.0 + vec2(-time * 0.34 * speedC, time * 0.23 * speedC)));\n    float newAlpha = smoothstep(0.022, 0.20, sourceAlpha / 3.6);\n    newAlpha *= outside * wisps;\n    // Густота прибита к единице: её клампованный вклад (0.8 * 0.30) запечён в константу.\n    newAlpha *= (0.70 + actSide * 0.14);\n    newAlpha *= topFade;\n    // ЦВЕТ БЕРЁТСЯ ИЗ НАСТРОЙКИ, а не из того, что за рукой.\n    //\n    // Источник красился цветом сцены под собой (vividColor от кадра). Над коричневой\n    // землёй дым выходил розовым, над травой — зелёным, а настройка цвета не значила\n    // почти ничего. Немного сцены оставляем — от неё дым выглядит частью кадра, а не\n    // наклейкой, — но ведёт цвет теперь настройка.\n    // ЦВЕТ ВЕДЁТ ПРЕДМЕТ. sourceColor берётся там, где маска, — то есть с пикселей самого\n    // предмета в руке, не со сцены за ним. Тема (glowColor) осталась лёгкой подкраской\n    // 0.22, чтобы дым был единым по тону, а не пёстрым; в хвосте, где цвета предмета уже\n    // нет (sourceAlpha≈0), цвет держит тема.\n    vec3 newColor = sourceAlpha > 0.001\n        ? mix(sourceColor / sourceAlpha, glowColor.rgb, 0.22)\n        : glowColor.rgb;\n    vec3 outColor = mix(prev.rgb, newColor, clamp(newAlpha * 2.9, 0.0, 0.86));\n    float outAlpha = clamp(prev.a + newAlpha * (1.0 - prev.a), 0.0, 0.82);\n    if (outAlpha < 0.005) { outColor = vec3(0.0); outAlpha = 0.0; }\n    OutColor = vec4(outColor, outAlpha);\n}\n";
   private static final String COMPOSITE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nuniform sampler2D Sampler2;\nuniform vec2 texSize;\nuniform float activity;\nuniform vec4 glowColor;\nin vec2 TexCoord;\nout vec4 OutColor;\nvec2 texel = vec2(0.0);\nfloat sampleMask(vec2 uv) { return texture(Sampler2, clamp(uv, vec2(0.0), vec2(1.0))).r; }\nfloat edgeMask(vec2 uv) {\n    float c = sampleMask(uv); float e = 0.0;\n    e += abs(c - sampleMask(uv + vec2(texel.x, 0.0)));\n    e += abs(c - sampleMask(uv + vec2(-texel.x, 0.0)));\n    e += abs(c - sampleMask(uv + vec2(0.0, texel.y)));\n    e += abs(c - sampleMask(uv + vec2(0.0, -texel.y)));\n    return clamp(e * 0.9, 0.0, 1.0);\n}\nvoid main()\n{\n    texel = 1.0 / max(texSize, vec2(1.0));\n    // Гашение у ВЕРХНЕГО края: было 8.5% высоты кадра — на 4К это под две сотни пикселей,\n    // и дым обрывался задолго до верха. Оставляем узкую полосу у самой кромки.\n    float topFade = smoothstep(0.002, 0.014, 1.0 - TexCoord.y);\n    vec4 scene = texture(Sampler0, TexCoord);\n    vec4 smokeTex = texture(Sampler1, TexCoord);\n    float mask = sampleMask(TexCoord);\n    // ЗАПОЛНЕННАЯ МАСКА для гашения дыма НА предмете. Маска зачарованного предмета дырявая:\n    // мерцающий глинт делает разницу кадров неравномерной, и в центре появляются провалы,\n    // сквозь которые дым просвечивал прямо по лезвию. Берём максимум по кольцу радиусом в\n    // несколько текселей — дыры закрываются силуэтом вокруг них.\n    // Радиус мал (1.5 текселя): он закрывает узкие провалы глинта ВНУТРИ силуэта, но не\n    // расползается наружу — иначе съедалась бы кайма дыма вокруг предмета.\n    float r = 1.5;\n    float solid = mask;\n    solid = max(solid, sampleMask(TexCoord + vec2(texel.x * r, 0.0)));\n    solid = max(solid, sampleMask(TexCoord - vec2(texel.x * r, 0.0)));\n    solid = max(solid, sampleMask(TexCoord + vec2(0.0, texel.y * r)));\n    solid = max(solid, sampleMask(TexCoord - vec2(0.0, texel.y * r)));\n    solid = max(solid, sampleMask(TexCoord + vec2(texel.x, texel.y) * r));\n    solid = max(solid, sampleMask(TexCoord - vec2(texel.x, texel.y) * r));\n    solid = max(solid, sampleMask(TexCoord + vec2(texel.x, -texel.y) * r));\n    solid = max(solid, sampleMask(TexCoord - vec2(texel.x, -texel.y) * r));\n    float edge = edgeMask(TexCoord);\n    float activityC = clamp(activity, 0.0, 1.0);\n    float trail = clamp(smokeTex.a, 0.0, 1.0);\n    // Порог поднят, а множитель больше не превышает единицу: прежние 0.012 и х1.3\n    // делали видимой полупрозрачную кайму после размытия — облако на сотни пикселей\n    // вокруг следа, которого в накопителе на самом деле нет.\n    float bloom = pow(trail, 0.72);\n    float aura = smoothstep(0.055, 0.45, trail);\n    float smokeAlpha = clamp(max(bloom * 0.58, aura * 0.36), 0.0, 0.72);\n    // Густота прибита к единице, её клампованный вклад (0.8 * 0.30) запечён.\n    smokeAlpha *= (0.86 + activityC * 0.12);\n    smokeAlpha = clamp(smokeAlpha, 0.0, 0.80);\n    smokeAlpha = smokeAlpha < 0.005 ? 0.0 : smokeAlpha;\n    // Гасим дым НА предмете почти начисто (по заполненной маске): он должен обнимать\n    // руку, а не лежать поверх лезвия. 0.18 оставляли дым видимым на 82% поверх предмета,\n    // отчего на зачарованном он и лез по центру. Лёгкий остаток (0.12) — свечение края.\n    // Гасим дым НА предмете (по заполненной маске), но не начисто: 0.60 убирает дым с\n    // центра лезвия, включая дыры глинта, и оставляет кайму по краю. Дым обнимает руку.\n    smokeAlpha *= 1.0 - solid * 0.60;\n    smokeAlpha *= topFade;\n    vec3 smokeColor = clamp(smokeTex.rgb * 1.37, 0.0, 1.0);\n    vec3 outColor = scene.rgb;\n    outColor += smokeColor * smokeAlpha;\n    outColor += smokeColor * edge * bloom * 0.21 * topFade;\n    OutColor = vec4(clamp(outColor, 0.0, 1.0), scene.a);\n}\n";
   @Nullable
   private static CompiledShaderProgram blitProgram;
   @Nullable
   private static CompiledShaderProgram maskProgram;
   private static CompiledShaderProgram silhouetteProgram;
   @Nullable
   private static CompiledShaderProgram trailProgram;
   @Nullable
   private static CompiledShaderProgram kawaseDownProgram;
   @Nullable
   private static CompiledShaderProgram kawaseUpProgram;
   @Nullable
   private static CompiledShaderProgram compositeProgram;
   private static boolean compileFailed;
   private static boolean initialized;
   private static final String KAWASE_OFFSET_UNIFORM = "uOffset";
   private static final String KAWASE_HALF_PIXEL_UNIFORM = "uHalfPixel";
   private static final String KAWASE_COLOR_UNIFORM = "color";
   private static final String TRAIL_TEXTURE_SIZE_UNIFORM = "texSize";
   private static final String TRAIL_TIME_UNIFORM = "time";
   private static final String TRAIL_SPEED_UNIFORM = "speed";
   private static final String TRAIL_BLUR_UNIFORM = "trailBlur";
   private static final String TRAIL_ACTIVITY_UNIFORM = "activity";
   private static final String TRAIL_FADE_UNIFORM = "trailFade";
   private static final String TRAIL_CAMERA_SHIFT_UNIFORM = "camShift";
   private static final String TRAIL_ZOOM_UNIFORM = "trailZoom";
   private static final String TRAIL_SIDE_ACTIVITY_UNIFORM = "actSides";
   private static final String TRAIL_GLOW_COLOR_UNIFORM = "glowColor";
   private static final String COMPOSITE_TEXTURE_SIZE_UNIFORM = "texSize";
   private static final String COMPOSITE_ACTIVITY_UNIFORM = "activity";
   private static final String COMPOSITE_GLOW_COLOR_UNIFORM = "glowColor";
   private static final String BLIT_PROGRAM_NAME = "blit";
   private static final String BLIT_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main() { OutColor = texture(Sampler0, TexCoord); }\n";
   private static final String MASK_PROGRAM_NAME = "mask";
   private static final String MASK_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec4 before = texture(Sampler0, TexCoord);\n    vec4 after = texture(Sampler1, TexCoord);\n    vec3 d = abs(after.rgb - before.rgb);\n    float m = max(max(d.r, d.g), d.b) > 0.01 ? 1.0 : 0.0;\n    // Гашение у ВЕРХНЕГО края кадра. Было 7.5% высоты — на 4К это полторы сотни пикселей,\n    // и дым обрывался задолго до верха. Оставляем узкую полосу, только чтобы он не бил\n    // из самой кромки.\n    m *= smoothstep(0.002, 0.014, 1.0 - TexCoord.y);\n    OutColor = vec4(m, m, m, m);\n}\n";
   private static final String SILHOUETTE_PROGRAM_NAME = "silhouette";
   private static final String SILHOUETTE_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec4 before = texture(Sampler0, TexCoord);\n    vec4 after = texture(Sampler1, TexCoord);\n    vec3 d = abs(after.rgb - before.rgb);\n    float m = max(max(d.r, d.g), d.b) > 0.01 ? 1.0 : 0.0;\n    OutColor = vec4(m, m, m, m);\n}\n";
   private static final String KAWASE_DOWN_PROGRAM_NAME = "kawase_down";
   private static final String KAWASE_DOWN_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform vec2 uOffset;\nuniform vec2 uHalfPixel;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec2 h = uHalfPixel * uOffset;\n    vec4 s = texture(Sampler0, TexCoord) * 4.0;\n    s += texture(Sampler0, TexCoord - h);\n    s += texture(Sampler0, TexCoord + h);\n    s += texture(Sampler0, TexCoord + vec2(h.x, -h.y));\n    s += texture(Sampler0, TexCoord - vec2(h.x, -h.y));\n    OutColor = s / 8.0;\n}\n";
   private static final String KAWASE_DOWN_UNIFORM_NAMES = "uOffset,uHalfPixel";
   private static final String KAWASE_UP_PROGRAM_NAME = "kawase_up";
   private static final String KAWASE_UP_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform vec2 uOffset;\nuniform vec2 uHalfPixel;\nuniform vec3 color;\nin vec2 TexCoord;\nout vec4 OutColor;\nvoid main()\n{\n    vec2 h = uHalfPixel * uOffset;\n    vec4 s = texture(Sampler0, TexCoord + vec2(-h.x * 2.0, 0.0));\n    s += texture(Sampler0, TexCoord + vec2(-h.x, h.y)) * 2.0;\n    s += texture(Sampler0, TexCoord + vec2(0.0, h.y * 2.0));\n    s += texture(Sampler0, TexCoord + vec2(h.x, h.y)) * 2.0;\n    s += texture(Sampler0, TexCoord + vec2(h.x * 2.0, 0.0));\n    s += texture(Sampler0, TexCoord + vec2(h.x, -h.y)) * 2.0;\n    s += texture(Sampler0, TexCoord + vec2(0.0, -h.y * 2.0));\n    s += texture(Sampler0, TexCoord + vec2(-h.x, -h.y)) * 2.0;\n    vec4 r = s / 12.0;\n    OutColor = vec4(r.rgb * color, r.a);\n}\n";
   private static final String KAWASE_UP_UNIFORM_NAMES = "uOffset,uHalfPixel,color";
   private static final String TRAIL_PROGRAM_NAME = "trail";
   private static final String TRAIL_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nuniform sampler2D Sampler2;\nuniform vec2 texSize;\nuniform float time;\nuniform float speed;\nuniform float trailBlur;\nuniform float activity;\nuniform float trailFade;\nuniform vec2 camShift;\nuniform float trailZoom;\nuniform vec2 actSides;\nuniform vec4 glowColor;\nin vec2 TexCoord;\nout vec4 OutColor;\nvec2 texel = vec2(0.0);\nfloat sampleMask(vec2 uv) { return texture(Sampler2, clamp(uv, vec2(0.0), vec2(1.0))).r; }\nfloat hash12(vec2 p) { vec3 p3 = fract(vec3(p.xyx) * 0.1031); p3 += dot(p3, p3.yzx + 33.33); return fract((p3.x + p3.y) * p3.z); }\nfloat noise(vec2 p) {\n    vec2 i = floor(p); vec2 f = fract(p); f = f * f * (3.0 - 2.0 * f);\n    float a = hash12(i); float b = hash12(i + vec2(1.0, 0.0)); float c = hash12(i + vec2(0.0, 1.0)); float d = hash12(i + vec2(1.0, 1.0));\n    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);\n}\nfloat fbm(vec2 p) { float v = 0.0; float a = 0.5; for (int i = 0; i < 4; i++) { v += noise(p) * a; p = p * 2.04 + vec2(19.17, 7.31); a *= 0.5; } return v; }\nvec3 vividColor(vec3 c) { float peak = max(max(c.r, c.g), c.b); if (peak < 0.05) return glowColor.rgb; vec3 v = c / max(peak, 0.20); return clamp(mix(c, v, 0.36) * 1.05, 0.0, 1.0); }\nvoid addSource(vec2 uv, float w, inout vec3 col, inout float al) {\n    float m = sampleMask(uv); if (m <= 0.001) return;\n    vec3 sc = texture(Sampler1, clamp(uv, vec2(0.0), vec2(1.0))).rgb;\n    float sw = m * w; col += vividColor(sc) * sw; al += sw;\n}\nvoid main()\n{\n    texel = 1.0 / max(texSize, vec2(1.0));\n    // Гашение у ВЕРХНЕГО края: было 8.5% высоты кадра — на 4К это под две сотни пикселей,\n    // и дым обрывался задолго до верха. Оставляем узкую полосу у самой кромки.\n    float topFade = smoothstep(0.002, 0.014, 1.0 - TexCoord.y);\n    float speedC = clamp(speed, 0.35, 2.4);\n    float blurRadius = clamp(trailBlur, 0.45, 2.5);\n    float activityC = clamp(activity, 0.0, 1.0);\n    // Потолок поднят: коэффициент приходит уже пересчитанным под длину кадра, и на\n    // 240 кадрах он законно близок к единице. Прежние 0.96 срезали его и возвращали ту же\n    // зависимость от частоты кадров, ради устранения которой пересчёт и делался.\n    float fadeSetting = clamp(trailFade, 0.55, 0.998);\n    float n = fbm(TexCoord * vec2(34.0, 29.0) + vec2(time * 0.13 * speedC, -time * 0.10 * speedC));\n    vec2 curl = vec2(fbm(TexCoord * 28.0 + vec2(time * 0.20 * speedC, 3.1)), fbm(TexCoord * 31.0 + vec2(8.4, -time * 0.17 * speedC))) - 0.5;\n    // Снос следа. Сдвиг — это боковое и вертикальное движение вместе с поворотом камеры,\n    // а масштаб — движение вперёд-назад: облако в воздухе при подходе не съезжает вбок, а\n    // растёт и проходит мимо, сдвигом это не выражается.\n    vec2 prevUv = vec2(0.5) + (TexCoord - vec2(0.5)) * trailZoom + camShift;\n    prevUv += curl * texel * (1.9 + blurRadius * 1.35);\n    // Дыхание в простое было размером до 15 текселей НА КАДР и размазывало накопитель\n    // клином над рукой: рука стоит, а облако растёт. Оставлен едва заметный дрейф.\n    float idle = 1.0 - activityC;\n    vec2 sway = vec2(sin(time * 0.85 * speedC), cos(time * 0.55 * speedC) * 0.32);\n    prevUv += sway * texel * idle * (1.2 + blurRadius * 0.8);\n    // ДИФФУЗИЯ НАКОПИТЕЛЯ. Быстрый замах кладёт силуэт руки дискретными снимками — между\n    // соседними фазами зазор в десяток текселей, и след встаёт «гребёнкой» из ступенек.\n    // Читаем прошлый кадр восемью выборками кольцом радиусом с этот зазор: ступеньки\n    // перекрываются и сливаются в сплошной шлейф. Радиус растёт с движением — на\n    // неподвижной руке размывать нечего, и тонкая кайма остаётся резкой.\n    // АКТИВНОСТЬ КАЖДОЙ СТОРОНЫ ПРИХОДИТ ИЗ JAVA ГОТОВОЙ (движение — обеим, замах и юз\n    // — стороне своей руки). Здесь только плавный переход между половинами экрана.\n    float actSide = clamp(mix(actSides.y, actSides.x, smoothstep(0.40, 0.58, TexCoord.x)), 0.0, 1.0);\n    // Радиус мал и веса гауссоподобны: прежнее кольцо радиусом до 16 текселей с равными\n    // весами не размывало след, а РАЗМНОЖАЛО его восемью копиями — на резком замахе дым\n    // выглядел рваной розеткой. При юзе рука почти неподвижна, копий не видно — потому\n    // юзовый дым и казался «собранным». Теперь оба пути дают одинаково мягкий след.\n    float dr = 3.0 + actSide * 4.0;\n    vec2 dx = vec2(texel.x * dr, 0.0);\n    vec2 dy = vec2(0.0, texel.y * dr);\n    vec2 dd = vec2(texel.x, texel.y) * dr * 0.70;\n    vec4 prev = texture(Sampler0, clamp(prevUv, vec2(0.0), vec2(1.0))) * 0.40;\n    prev += texture(Sampler0, clamp(prevUv + dx, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv - dx, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv + dy, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv - dy, vec2(0.0), vec2(1.0))) * 0.11;\n    prev += texture(Sampler0, clamp(prevUv + dd, vec2(0.0), vec2(1.0))) * 0.04;\n    prev += texture(Sampler0, clamp(prevUv - dd, vec2(0.0), vec2(1.0))) * 0.04;\n    prev += texture(Sampler0, clamp(prevUv + vec2(dd.x, -dd.y), vec2(0.0), vec2(1.0))) * 0.04;\n    prev += texture(Sampler0, clamp(prevUv - vec2(dd.x, -dd.y), vec2(0.0), vec2(1.0))) * 0.04;\n    vec2 edge = step(vec2(0.0), prevUv) * step(prevUv, vec2(1.0));\n    prev *= edge.x * edge.y;\n    // Затухание СИЛЬНЕЕ гасит на активном махе. При спаме каждая фаза замаха кладёт свой\n    // оттиск силуэта, и при высоком удержании они копятся веером-гребёнкой над рукой.\n    // Ускоряя затухание на движении, оставляем за рукой короткий чистый шлейф вместо\n    // стопки всех прошлых фаз. В покое удержание прежнее — тонкая кайма живёт долго.\n    float fade = fadeSetting - actSide * 0.11;\n    prev.rgb *= fade; prev.a *= fade; prev *= topFade;\n    if (prev.a < 0.006) prev = vec4(0.0);\n    vec3 sourceColor = vec3(0.0); float sourceAlpha = 0.0;\n\n    // ИСТОЧНИК — облако у кисти по маске. Дым рождается ОТ ДВИЖЕНИЯ, а не от присутствия\n    // руки: неподвижной остаётся слабая кайма, полный вес даёт активность своей стороны\n    // (замах, ходьба, юз) — след рисует само накопление движущегося силуэта. Направленный\n    // хвост и веер удара выкошены: стенд показал, что след одинаков с ними и без них, а\n    // веер к тому же взрывал площадь втрое ромбом над рукой.\n    // Слагаемое от настройки длины запечено: на прибитом значении кламп давал единицу.\n    float sourceGain = 0.16 + 0.82 * actSide;\n    float halo = 10.5 + blurRadius * 2.8;\n    for (int i = 0; i < 14; i++) {\n        float fi = float(i);\n        float angle = fi * 2.399963 + time * (0.18 + speedC * 0.09) + n * 2.6;\n        vec2 dir = vec2(cos(angle), sin(angle));\n        vec2 uv = TexCoord - dir * texel * (1.1 + fi * halo / 7.0) - curl * texel * (1.6 + fi * 0.24);\n        addSource(uv, sourceGain * (14.0 - fi) / 14.0, sourceColor, sourceAlpha);\n    }\n    float body = sampleMask(TexCoord);\n    float outside = 1.0 - body * 0.97;\n    float wisps = mix(0.45, 1.16, fbm(TexCoord * 104.0 + vec2(-time * 0.34 * speedC, time * 0.23 * speedC)));\n    float newAlpha = smoothstep(0.022, 0.20, sourceAlpha / 3.6);\n    newAlpha *= outside * wisps;\n    // Густота прибита к единице: её клампованный вклад (0.8 * 0.30) запечён в константу.\n    newAlpha *= (0.70 + actSide * 0.14);\n    newAlpha *= topFade;\n    // ЦВЕТ БЕРЁТСЯ ИЗ НАСТРОЙКИ, а не из того, что за рукой.\n    //\n    // Источник красился цветом сцены под собой (vividColor от кадра). Над коричневой\n    // землёй дым выходил розовым, над травой — зелёным, а настройка цвета не значила\n    // почти ничего. Немного сцены оставляем — от неё дым выглядит частью кадра, а не\n    // наклейкой, — но ведёт цвет теперь настройка.\n    // ЦВЕТ ВЕДЁТ ПРЕДМЕТ. sourceColor берётся там, где маска, — то есть с пикселей самого\n    // предмета в руке, не со сцены за ним. Тема (glowColor) осталась лёгкой подкраской\n    // 0.22, чтобы дым был единым по тону, а не пёстрым; в хвосте, где цвета предмета уже\n    // нет (sourceAlpha≈0), цвет держит тема.\n    vec3 newColor = sourceAlpha > 0.001\n        ? mix(sourceColor / sourceAlpha, glowColor.rgb, 0.22)\n        : glowColor.rgb;\n    vec3 outColor = mix(prev.rgb, newColor, clamp(newAlpha * 2.9, 0.0, 0.86));\n    float outAlpha = clamp(prev.a + newAlpha * (1.0 - prev.a), 0.0, 0.82);\n    if (outAlpha < 0.005) { outColor = vec3(0.0); outAlpha = 0.0; }\n    OutColor = vec4(outColor, outAlpha);\n}\n";
   private static final String TRAIL_UNIFORM_NAMES = "texSize,time,speed,trailBlur,activity,trailFade,camShift,trailZoom,actSides,glowColor";
   private static final String COMPOSITE_PROGRAM_NAME = "fire";
   private static final String COMPOSITE_COMPILE_FRAGMENT_SOURCE = "#version 150\nuniform sampler2D Sampler0;\nuniform sampler2D Sampler1;\nuniform sampler2D Sampler2;\nuniform vec2 texSize;\nuniform float activity;\nuniform vec4 glowColor;\nin vec2 TexCoord;\nout vec4 OutColor;\nvec2 texel = vec2(0.0);\nfloat sampleMask(vec2 uv) { return texture(Sampler2, clamp(uv, vec2(0.0), vec2(1.0))).r; }\nfloat edgeMask(vec2 uv) {\n    float c = sampleMask(uv); float e = 0.0;\n    e += abs(c - sampleMask(uv + vec2(texel.x, 0.0)));\n    e += abs(c - sampleMask(uv + vec2(-texel.x, 0.0)));\n    e += abs(c - sampleMask(uv + vec2(0.0, texel.y)));\n    e += abs(c - sampleMask(uv + vec2(0.0, -texel.y)));\n    return clamp(e * 0.9, 0.0, 1.0);\n}\nvoid main()\n{\n    texel = 1.0 / max(texSize, vec2(1.0));\n    // Гашение у ВЕРХНЕГО края: было 8.5% высоты кадра — на 4К это под две сотни пикселей,\n    // и дым обрывался задолго до верха. Оставляем узкую полосу у самой кромки.\n    float topFade = smoothstep(0.002, 0.014, 1.0 - TexCoord.y);\n    vec4 scene = texture(Sampler0, TexCoord);\n    vec4 smokeTex = texture(Sampler1, TexCoord);\n    float mask = sampleMask(TexCoord);\n    // ЗАПОЛНЕННАЯ МАСКА для гашения дыма НА предмете. Маска зачарованного предмета дырявая:\n    // мерцающий глинт делает разницу кадров неравномерной, и в центре появляются провалы,\n    // сквозь которые дым просвечивал прямо по лезвию. Берём максимум по кольцу радиусом в\n    // несколько текселей — дыры закрываются силуэтом вокруг них.\n    // Радиус мал (1.5 текселя): он закрывает узкие провалы глинта ВНУТРИ силуэта, но не\n    // расползается наружу — иначе съедалась бы кайма дыма вокруг предмета.\n    float r = 1.5;\n    float solid = mask;\n    solid = max(solid, sampleMask(TexCoord + vec2(texel.x * r, 0.0)));\n    solid = max(solid, sampleMask(TexCoord - vec2(texel.x * r, 0.0)));\n    solid = max(solid, sampleMask(TexCoord + vec2(0.0, texel.y * r)));\n    solid = max(solid, sampleMask(TexCoord - vec2(0.0, texel.y * r)));\n    solid = max(solid, sampleMask(TexCoord + vec2(texel.x, texel.y) * r));\n    solid = max(solid, sampleMask(TexCoord - vec2(texel.x, texel.y) * r));\n    solid = max(solid, sampleMask(TexCoord + vec2(texel.x, -texel.y) * r));\n    solid = max(solid, sampleMask(TexCoord - vec2(texel.x, -texel.y) * r));\n    float edge = edgeMask(TexCoord);\n    float activityC = clamp(activity, 0.0, 1.0);\n    float trail = clamp(smokeTex.a, 0.0, 1.0);\n    // Порог поднят, а множитель больше не превышает единицу: прежние 0.012 и х1.3\n    // делали видимой полупрозрачную кайму после размытия — облако на сотни пикселей\n    // вокруг следа, которого в накопителе на самом деле нет.\n    float bloom = pow(trail, 0.72);\n    float aura = smoothstep(0.055, 0.45, trail);\n    float smokeAlpha = clamp(max(bloom * 0.58, aura * 0.36), 0.0, 0.72);\n    // Густота прибита к единице, её клампованный вклад (0.8 * 0.30) запечён.\n    smokeAlpha *= (0.86 + activityC * 0.12);\n    smokeAlpha = clamp(smokeAlpha, 0.0, 0.80);\n    smokeAlpha = smokeAlpha < 0.005 ? 0.0 : smokeAlpha;\n    // Гасим дым НА предмете почти начисто (по заполненной маске): он должен обнимать\n    // руку, а не лежать поверх лезвия. 0.18 оставляли дым видимым на 82% поверх предмета,\n    // отчего на зачарованном он и лез по центру. Лёгкий остаток (0.12) — свечение края.\n    // Гасим дым НА предмете (по заполненной маске), но не начисто: 0.60 убирает дым с\n    // центра лезвия, включая дыры глинта, и оставляет кайму по краю. Дым обнимает руку.\n    smokeAlpha *= 1.0 - solid * 0.60;\n    smokeAlpha *= topFade;\n    vec3 smokeColor = clamp(smokeTex.rgb * 1.37, 0.0, 1.0);\n    vec3 outColor = scene.rgb;\n    outColor += smokeColor * smokeAlpha;\n    outColor += smokeColor * edge * bloom * 0.21 * topFade;\n    OutColor = vec4(clamp(outColor, 0.0, 1.0), scene.a);\n}\n";
   private static final String COMPOSITE_UNIFORM_NAMES = "texSize,activity,glowColor";
   private static final String COMPILE_VERTEX_SOURCE = "#version 150\nin vec3 Position;\nin vec2 UV0;\nin vec4 Color;\nout vec2 TexCoord;\nvoid main()\n{\n    gl_Position = vec4(Position.xy, 0.0, 1.0);\n    TexCoord = UV0;\n}\n";
   private static final String COMPILE_FAILURE_LOG = "Не удалось собрать шейдер шлейфа рук «{}», эффект выключен";
   private static final String UNIFORM_NAME_DELIMITER = ",";
   private static final String UNIFORM_TYPE = "float";
   private static final String GLOW_COLOR_COMPONENTS_KEY = "glowColor";
   private static final String COLOR_COMPONENTS_KEY = "color";
   private static final String TEXTURE_SIZE_COMPONENTS_KEY = "texSize";
   private static final String OFFSET_COMPONENTS_KEY = "uOffset";
   private static final String HALF_PIXEL_COMPONENTS_KEY = "uHalfPixel";
   private static final String CAMERA_SHIFT_COMPONENTS_KEY = "camShift";
   private static final String SIDE_ACTIVITY_COMPONENTS_KEY = "actSides";

   public static void bindKawase(
      boolean downsample,
      float offset,
      float halfPixelX,
      float halfPixelY,
      float textureWidth,
      float textureHeight,
      @Nullable float[] color
   ) {
      initialize();
      CompiledShaderProgram program = downsample ? kawaseDownProgram : kawaseUpProgram;
      program.safeGetUniform(KAWASE_OFFSET_UNIFORM).set(offset, offset);
      program.safeGetUniform(KAWASE_HALF_PIXEL_UNIFORM).set(halfPixelX, halfPixelY);
      if (color != null) {
         program.safeGetUniform(KAWASE_COLOR_UNIFORM).set(color[0], color[1], color[2]);
      }

      RenderSystem.setShader(program);
   }

   public static void bindComposite(
      float textureWidth,
      float textureHeight,
      float activity,
      float red,
      float green,
      float blue
   ) {
      compositeProgram.safeGetUniform(COMPOSITE_TEXTURE_SIZE_UNIFORM).set(textureWidth, textureHeight);
      compositeProgram.safeGetUniform(COMPOSITE_ACTIVITY_UNIFORM).set(activity);
      compositeProgram.safeGetUniform(COMPOSITE_GLOW_COLOR_UNIFORM).set(red, green, blue, 1.0F);
      RenderSystem.setShader(compositeProgram);
   }

   public static boolean hasCompileFailure() {
      initialize();
      return compileFailed;
   }

   @Nullable
   private static CompiledShaderProgram compileProgram(
      String name, String fragmentSource, int samplerCount, String uniformNames
   ) {
      CompiledShader vertexShader = null;
      CompiledShader fragmentShader = null;

      try {
         vertexShader = CompiledShader.compile(
            ResourceLocation.withDefaultNamespace("britva/hand_trail_" + name + "_v"), CompiledShader.Type.VERTEX, COMPILE_VERTEX_SOURCE
         );
         fragmentShader = CompiledShader.compile(
            ResourceLocation.withDefaultNamespace("britva/hand_trail_" + name + "_f"), CompiledShader.Type.FRAGMENT, fragmentSource
         );
         CompiledShaderProgram program = CompiledShaderProgram.link(
            vertexShader, fragmentShader, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR
         );
         program.setupUniforms(uniformConfigs(uniformNames), samplerConfigs(samplerCount));
         return program;
      } catch (Exception compileFailure) {
         LOGGER.error(COMPILE_FAILURE_LOG, name, compileFailure);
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

   public static void bindSilhouette() {
      initialize();
      RenderSystem.setShader(silhouetteProgram);
   }

   public static void bindTrail(
      float textureWidth,
      float textureHeight,
      float time,
      float speed,
      float blur,
      float activity,
      float fade,
      float cameraShiftX,
      float cameraShiftY,
      float zoom,
      float rightActivity,
      float leftActivity,
      float red,
      float green,
      float blue
   ) {
      trailProgram.safeGetUniform(TRAIL_TEXTURE_SIZE_UNIFORM).set(textureWidth, textureHeight);
      trailProgram.safeGetUniform(TRAIL_TIME_UNIFORM).set(time);
      trailProgram.safeGetUniform(TRAIL_SPEED_UNIFORM).set(speed);
      trailProgram.safeGetUniform(TRAIL_BLUR_UNIFORM).set(blur);
      trailProgram.safeGetUniform(TRAIL_ACTIVITY_UNIFORM).set(activity);
      trailProgram.safeGetUniform(TRAIL_FADE_UNIFORM).set(fade);
      trailProgram.safeGetUniform(TRAIL_CAMERA_SHIFT_UNIFORM).set(cameraShiftX, cameraShiftY);
      trailProgram.safeGetUniform(TRAIL_ZOOM_UNIFORM).set(zoom);
      trailProgram.safeGetUniform(TRAIL_SIDE_ACTIVITY_UNIFORM).set(rightActivity, leftActivity);
      trailProgram.safeGetUniform(TRAIL_GLOW_COLOR_UNIFORM).set(red, green, blue, 1.0F);
      RenderSystem.setShader(trailProgram);
   }

   public static void bindMask() {
      initialize();
      RenderSystem.setShader(maskProgram);
   }

   private static List<Float> zeroUniformValues(int componentCount) {
      List<Float> values = new ArrayList<>();

      for (int componentIndex = 0; componentIndex < componentCount; componentIndex++) {
         values.add(0.0F);
      }

      return values;
   }

   public static void bindBlit() {
      initialize();
      RenderSystem.setShader(blitProgram);
   }

   private static List<ShaderProgramConfig.Uniform> uniformConfigs(String names) {
      List<ShaderProgramConfig.Uniform> uniforms = new ArrayList<>();
      if (!names.isEmpty()) {
         for (String uniformName : names.split(UNIFORM_NAME_DELIMITER)) {
            int componentCount = uniformComponentCount(uniformName);
            uniforms.add(
               new ShaderProgramConfig.Uniform(uniformName, UNIFORM_TYPE, componentCount, zeroUniformValues(componentCount))
            );
         }
      }

      return uniforms;
   }

   private static List<ShaderProgramConfig.Sampler> samplerConfigs(int samplerCount) {
      List<ShaderProgramConfig.Sampler> samplers = new ArrayList<>();

      for (int samplerIndex = 0; samplerIndex < samplerCount; samplerIndex++) {
         samplers.add(new ShaderProgramConfig.Sampler("Sampler" + samplerIndex));
      }

      return samplers;
   }

   private static int uniformComponentCount(String name) {
      return switch (name) {
         case GLOW_COLOR_COMPONENTS_KEY -> 4;
         case COLOR_COMPONENTS_KEY -> 3;
         case TEXTURE_SIZE_COMPONENTS_KEY, OFFSET_COMPONENTS_KEY, HALF_PIXEL_COMPONENTS_KEY, CAMERA_SHIFT_COMPONENTS_KEY, SIDE_ACTIVITY_COMPONENTS_KEY -> 2;
         default -> 1;
      };
   }

   private static void initialize() {
      if (!initialized) {
         initialized = true;
         RenderSystem.assertOnRenderThread();
         blitProgram = compileProgram(BLIT_PROGRAM_NAME, BLIT_COMPILE_FRAGMENT_SOURCE, 1, "");
         maskProgram = compileProgram(MASK_PROGRAM_NAME, MASK_COMPILE_FRAGMENT_SOURCE, 2, "");
         silhouetteProgram = compileProgram(SILHOUETTE_PROGRAM_NAME, SILHOUETTE_COMPILE_FRAGMENT_SOURCE, 2, "");
         kawaseDownProgram = compileProgram(KAWASE_DOWN_PROGRAM_NAME, KAWASE_DOWN_COMPILE_FRAGMENT_SOURCE, 1, KAWASE_DOWN_UNIFORM_NAMES);
         kawaseUpProgram = compileProgram(KAWASE_UP_PROGRAM_NAME, KAWASE_UP_COMPILE_FRAGMENT_SOURCE, 1, KAWASE_UP_UNIFORM_NAMES);
         trailProgram = compileProgram(TRAIL_PROGRAM_NAME, TRAIL_COMPILE_FRAGMENT_SOURCE, 3, TRAIL_UNIFORM_NAMES);
         compositeProgram = compileProgram(COMPOSITE_PROGRAM_NAME, COMPOSITE_COMPILE_FRAGMENT_SOURCE, 3, COMPOSITE_UNIFORM_NAMES);
         compileFailed = blitProgram == null || maskProgram == null || kawaseDownProgram == null || kawaseUpProgram == null || trailProgram == null || compositeProgram == null;
      }
   }
}

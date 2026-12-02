#version 150

#moj_import <minecraft:fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

// Britva: контраст блоков. Дельта: 0 = без изменений (безопасное значение по умолчанию),
// >0 усиливает контраст, <0 ослабляет. Задаётся из Java (LevelRenderer) только для блоков
// и применяется ДО тумана — поэтому туман/небо/сущности не затрагиваются.
uniform float Contrast;

// Britva: плотность атмосферного тумана. 0 = ванильная кривая (безопасное значение по умолчанию).
// Ненулевой она приходит только когда FogRenderer применил наш растянутый диапазон дальностей.
uniform float FogCurve;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

// Экспоненциальное накопление тумана (Бугер-Ламберт) вместо ванильного smoothstep: в жизни
// свет теряется по экспоненте от пройденной толщи, поэтому ближние планы остаются чистыми, а
// дальние уходят в дымку заметно мягче, без ощущения стены.
//
// Результат нормируется на значение у дальней границы: без этого на краю прогрузки туман не
// добирал бы до единицы и было бы видно стык чанков с небом.
vec4 britva_fog(vec4 inColor, float dist, float fogStart, float fogEnd, vec4 fogColor, float curve) {
    if (dist <= fogStart) {
        return inColor;
    }

    // По дистанции идёт линейная рампа, а не smoothstep: у него свой кубический вход, и вместе
    // с t*t в экспоненте получалось два сглаживания подряд — ближняя половина дальности лежала
    // придавленной в ноль, отчего туман и казался начинающимся далеко. Так остаётся ровно exp2.
    float t = clamp((dist - fogStart) / (fogEnd - fogStart), 0.0, 1.0);
    float fogValue = (1.0 - exp(-curve * t * t)) / (1.0 - exp(-curve));
    return vec4(mix(inColor.rgb, fogColor.rgb, fogValue * fogColor.a), inColor.a);
}

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
#ifdef ALPHA_CUTOUT
    if (color.a < ALPHA_CUTOUT) {
        discard;
    }
#endif
    float britvaContrast = 1.0 + Contrast;
    color.rgb = clamp((color.rgb - 0.5) * britvaContrast + 0.5, 0.0, 1.0);
    fragColor = FogCurve > 0.0
        ? britva_fog(color, vertexDistance, FogStart, FogEnd, FogColor, FogCurve)
        : linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}

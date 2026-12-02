package sg;

public final class SceneBlurPanelFragmentSource implements sg.ShaderSourcePart {
   private static final String UNIFORMS = "    uniform sampler2D uScene;\n    uniform vec2 uScreenSize;\n    uniform vec4 uRect;\n    uniform vec4 uRadii;\n    uniform vec4 uTint;\n    uniform float uLod;\n    uniform float uSpread;\n    uniform float uFeather;\n    uniform float uReveal;\n    uniform float uSweep;\n    uniform float uShade;\n    uniform float uOpacity;\n    uniform vec4 uClip;\n    uniform vec2 uClipFeather;\n";
   private static final String VARYINGS = "    varying vec2 vPos;\n";
   private static final String BODY = "    float uiClip(vec2 clipPos) {\n        if (uClip.z <= uClip.x) {\n            return 1.0;\n        }\n\n        float horizontal = step(uClip.x, clipPos.x) * step(clipPos.x, uClip.z);\n        float top = uClipFeather.x > 0.0 ? smoothstep(0.0, 1.0, (clipPos.y - uClip.y) / uClipFeather.x) : step(uClip.y, clipPos.y);\n        float bottom = uClipFeather.y > 0.0 ? smoothstep(0.0, 1.0, (uClip.w - clipPos.y) / uClipFeather.y) : step(clipPos.y, uClip.w);\n        return horizontal * top * bottom;\n    }\n    vec4 normalizeRadii(vec2 halfSize, vec4 radii) {\n        float limit = min(halfSize.x, halfSize.y);\n        return clamp(radii, vec4(0.0), vec4(limit));\n    }\n\n    float cornerRadius(vec2 pos, vec4 radii) {\n        float top = pos.x < 0.0 ? radii.y : radii.w;\n        float bottom = pos.x < 0.0 ? radii.x : radii.z;\n        return pos.y < 0.0 ? top : bottom;\n    }\n\n    float roundedBox(vec2 pos, vec2 halfSize, vec4 radii) {\n        vec4 resolved = normalizeRadii(halfSize, radii);\n        float radius = cornerRadius(pos, resolved);\n        vec2 q = abs(pos) - max(halfSize - vec2(radius), vec2(0.0));\n        return length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - radius;\n    }\n\n    vec3 tap(vec2 uv, vec2 offset) {\n        return textureLod(uScene, clamp(uv + offset, vec2(0.0), vec2(1.0)), uLod).rgb;\n    }\n\n    void main() {\n        vec2 halfSize = (uRect.zw - uRect.xy) * 0.5;\n        vec2 center = (uRect.xy + uRect.zw) * 0.5;\n        float d = roundedBox(vPos - center, halfSize, uRadii);\n        float aa = max(fwidth(d), 1e-4);\n        float coverage = 1.0 - smoothstep(-aa, aa, d);\n\n        if (uFeather > 0.0) {\n            coverage *= clamp((uRect.z - vPos.x) / uFeather, 0.0, 1.0);\n        }\n\n        float wipe = 1.0;\n\n        if (uReveal < 1.0) {\n            vec2 span = max(uRect.zw - uRect.xy, vec2(1.0));\n            float diagonal = (dot(vPos - uRect.xy, normalize(vec2(0.72, 1.0))) ) / (span.x * 0.72 + span.y);\n            wipe = smoothstep(diagonal - 0.22, diagonal + 0.02, uReveal);\n            coverage *= wipe;\n        }\n\n        if (coverage <= 0.0) {\n            discard;\n        }\n\n        vec2 uv = vec2(vPos.x / uScreenSize.x, 1.0 - vPos.y / uScreenSize.y);\n        vec2 spread = vec2(uSpread) / uScreenSize;\n\n        vec3 color = tap(uv, vec2(0.0)) * 0.25;\n        color += tap(uv, vec2(spread.x, 0.0)) * 0.125;\n        color += tap(uv, vec2(-spread.x, 0.0)) * 0.125;\n        color += tap(uv, vec2(0.0, spread.y)) * 0.125;\n        color += tap(uv, vec2(0.0, -spread.y)) * 0.125;\n        color += tap(uv, spread * 1.4) * 0.0625;\n        color += tap(uv, -spread * 1.4) * 0.0625;\n        color += tap(uv, vec2(spread.x, -spread.y) * 1.4) * 0.0625;\n        color += tap(uv, vec2(-spread.x, spread.y) * 1.4) * 0.0625;\n        vec3 tinted = mix(color * uShade, uTint.rgb, uTint.a);\n\n        if (uSweep > 0.0) {\n            vec2 span = max(uRect.zw - uRect.xy, vec2(1.0));\n            float along = dot(vPos - uRect.xy, normalize(vec2(0.72, 1.0))) / (span.x * 0.72 + span.y);\n            float edge = 1.0 - smoothstep(0.0, 0.06, abs(along - uSweep));\n            tinted += vec3(edge * 0.16);\n        }\n\n        gl_FragColor = vec4(tinted, coverage * uOpacity * uiClip(vPos));\n    }\n";

   @Override
   public String varyings() {
      return VARYINGS;
   }

   @Override
   public String uniforms() {
      return UNIFORMS;
   }

   @Override
   public sg.ShaderSourcePart vertexPart() {
      return new sg.PaddedRectVertexSource();
   }

   @Override
   public String body() {
      return BODY;
   }

   @Override
   public int glslVersion() {
      return 330;
   }
}

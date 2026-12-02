package sg;

public final class RoundedImageFragmentSource implements sg.ShaderSourcePart {
   private static final String UNIFORMS = "    uniform sampler2D uImage;\n    uniform vec4 uRect;\n    uniform vec4 uRadii;\n    uniform float uAlpha;\n    uniform float uImageAspect;\n    uniform vec4 uRegion;\n    uniform float uBlur;\n    uniform vec4 uClip;\n    uniform vec2 uClipFeather;\n";
   private static final String VARYINGS = "    varying vec2 vPos;\n";
   private static final String BODY = "    float uiClip(vec2 clipPos) {\n        if (uClip.z <= uClip.x) {\n            return 1.0;\n        }\n\n        float horizontal = step(uClip.x, clipPos.x) * step(clipPos.x, uClip.z);\n        float top = uClipFeather.x > 0.0 ? smoothstep(0.0, 1.0, (clipPos.y - uClip.y) / uClipFeather.x) : step(uClip.y, clipPos.y);\n        float bottom = uClipFeather.y > 0.0 ? smoothstep(0.0, 1.0, (uClip.w - clipPos.y) / uClipFeather.y) : step(clipPos.y, uClip.w);\n        return horizontal * top * bottom;\n    }\n    vec4 normalizeRadii(vec2 halfSize, vec4 radii) {\n        float limit = min(halfSize.x, halfSize.y);\n        return clamp(radii, vec4(0.0), vec4(limit));\n    }\n\n    float cornerRadius(vec2 pos, vec4 radii) {\n        float top = pos.x < 0.0 ? radii.y : radii.w;\n        float bottom = pos.x < 0.0 ? radii.x : radii.z;\n        return pos.y < 0.0 ? top : bottom;\n    }\n\n    float roundedBox(vec2 pos, vec2 halfSize, vec4 radii) {\n        vec4 resolved = normalizeRadii(halfSize, radii);\n        float radius = cornerRadius(pos, resolved);\n        vec2 q = abs(pos) - max(halfSize - vec2(radius), vec2(0.0));\n        return length(max(q, vec2(0.0))) + min(max(q.x, q.y), 0.0) - radius;\n    }\n\n    void main() {\n        vec2 size = max(uRect.zw - uRect.xy, vec2(1.0));\n        vec2 halfSize = size * 0.5;\n        vec2 center = (uRect.xy + uRect.zw) * 0.5;\n        float d = roundedBox(vPos - center, halfSize, uRadii);\n        float aa = max(fwidth(d), 1e-4);\n        float coverage = 1.0 - smoothstep(-aa, aa, d);\n\n        if (uBlur > 0.05) {\n            float sigma = uBlur * 0.5;\n            float x = d / (sigma * 1.41421356);\n            float a = abs(x);\n            float t = 1.0 / (1.0 + 0.278393 * a + 0.230389 * a * a + 0.000972 * a * a * a + 0.078108 * a * a * a * a);\n            t *= t;\n            t *= t;\n            coverage = 0.5 - 0.5 * sign(x) * (1.0 - t);\n        }\n\n        if (coverage <= 0.002) {\n            discard;\n        }\n\n        vec2 base = (vPos - uRect.xy) / size;\n        float aspect = size.x / size.y;\n        vec4 color = vec4(0.0);\n        int taps = uBlur > 0.05 ? 16 : 1;\n\n        for (int tap = 0; tap < taps; tap++) {\n            float ring = taps == 1 ? 0.0 : sqrt((float(tap) + 0.5) / float(taps));\n            float angle = float(tap) * 2.39996323;\n            vec2 uv = base + vec2(cos(angle), sin(angle)) * ring * uBlur * 1.2 / size;\n\n            if (aspect > uImageAspect) {\n                uv.y = 0.5 + (uv.y - 0.5) * uImageAspect / aspect;\n            } else {\n                uv.x = 0.5 + (uv.x - 0.5) * aspect / uImageAspect;\n            }\n\n            uv = mix(uRegion.xy, uRegion.zw, clamp(uv, vec2(0.0), vec2(1.0)));\n            color += texture2D(uImage, uv);\n        }\n\n        color /= float(taps);\n        gl_FragColor = vec4(color.rgb, color.a * coverage * uAlpha * uiClip(vPos));\n    }\n";

   @Override
   public String body() {
      return BODY;
   }

   @Override
   public int glslVersion() {
      return 330;
   }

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
}

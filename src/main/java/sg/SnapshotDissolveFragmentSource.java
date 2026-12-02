package sg;

public final class SnapshotDissolveFragmentSource implements sg.ShaderSourcePart {
   private static final String VARYINGS = "    varying vec2 vUV;\n";
   private static final String UNIFORMS = "    uniform sampler2D uTexture;\n    uniform sampler2D uWorld;\n    uniform float uProgress;\n    uniform float uAspect;\n    uniform float uSeed;\n    uniform vec2 uOrigin;\n";
   private static final String BODY = "    float hash(vec3 p) {\n        p = fract(p * 0.3183099 + 0.1);\n        p *= 17.0;\n        return fract(p.x * p.y * p.z * (p.x + p.y + p.z));\n    }\n\n    float noise(vec3 p) {\n        vec3 i = floor(p);\n        vec3 f = fract(p);\n        f = f * f * (3.0 - 2.0 * f);\n        return mix(\n            mix(mix(hash(i), hash(i + vec3(1.0, 0.0, 0.0)), f.x), mix(hash(i + vec3(0.0, 1.0, 0.0)), hash(i + vec3(1.0, 1.0, 0.0)), f.x), f.y),\n            mix(mix(hash(i + vec3(0.0, 0.0, 1.0)), hash(i + vec3(1.0, 0.0, 1.0)), f.x), mix(hash(i + vec3(0.0, 1.0, 1.0)), hash(i + vec3(1.0, 1.0, 1.0)), f.x), f.y),\n            f.z\n        );\n    }\n\n    float fbm(vec3 p) {\n        float value = 0.0;\n        float amplitude = 0.5;\n\n        for (int octave = 0; octave < 5; octave++) {\n            value += noise(p) * amplitude;\n            p = p * 2.03 + vec3(1.7, 9.2, 4.1);\n            amplitude *= 0.5;\n        }\n\n        return value;\n    }\n\n    void main() {\n        float progress = clamp(uProgress, 0.0, 1.0);\n        float eased = progress * progress * progress * (progress * (progress * 6.0 - 15.0) + 10.0);\n        vec2 aspect = vec2(uAspect, 1.0);\n        vec2 point = vUV * aspect;\n        vec3 field = vec3(point * 2.2, uSeed + progress * 0.25);\n        float cloud = smoothstep(0.28, 0.72, fbm(field) * 0.8 + fbm(field * 3.1) * 0.2);\n        float radial = length((vUV - uOrigin) * aspect) / length(aspect);\n        float order = radial * 0.45 + cloud * 0.55;\n        float band = 0.24;\n        float threshold = mix(-band - 0.02, 1.0 + band, eased);\n        float mask = smoothstep(threshold - band, threshold + band, order);\n\n        if (mask <= 0.0) {\n            discard;\n        }\n\n        vec3 color = texture2D(uTexture, vUV).rgb;\n        vec3 behind = texture2D(uWorld, vUV).rgb;\n        vec2 texel = 2.0 / vec2(textureSize(uWorld, 0));\n        float change = length(color - behind);\n        change = max(change, length(texture2D(uTexture, vUV + vec2(texel.x, 0.0)).rgb - texture2D(uWorld, vUV + vec2(texel.x, 0.0)).rgb));\n        change = max(change, length(texture2D(uTexture, vUV - vec2(texel.x, 0.0)).rgb - texture2D(uWorld, vUV - vec2(texel.x, 0.0)).rgb));\n        change = max(change, length(texture2D(uTexture, vUV + vec2(0.0, texel.y)).rgb - texture2D(uWorld, vUV + vec2(0.0, texel.y)).rgb));\n        change = max(change, length(texture2D(uTexture, vUV - vec2(0.0, texel.y)).rgb - texture2D(uWorld, vUV - vec2(0.0, texel.y)).rgb));\n        float region = smoothstep(0.015, 0.06, change);\n        float tail = 1.0 - smoothstep(0.7, 1.0, progress);\n        float alpha = mask * region * tail;\n\n        if (alpha <= 0.0) {\n            discard;\n        }\n\n        gl_FragColor = vec4(color, alpha);\n    }\n";

   @Override
   public String varyings() {
      return VARYINGS;
   }

   @Override
   public sg.ShaderSourcePart vertexPart() {
      return new sg.PassthroughQuadVertexSource();
   }

   @Override
   public String uniforms() {
      return UNIFORMS;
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

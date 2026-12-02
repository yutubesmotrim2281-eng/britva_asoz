package sg;

public record RoundedGlowMaterial(float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius, float spread, float blur, float cut, float power, float pulse, float time)
   implements sg.ShaderQuadMaterial {
   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 uv;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    uv = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("boxPack", width, height, this.spread, this.power);
      shaderProgram.setFloat4("radPack", this.topLeftRadius, this.bottomLeftRadius, this.topRightRadius, this.bottomRightRadius);
      shaderProgram.setFloat4("fxPack", this.blur, this.cut, this.pulse, this.time);
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 uv;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 boxPack;\nuniform vec4 radPack;\nuniform vec4 fxPack;\n\nfloat pickRad(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nfloat rounded(vec2 p, vec2 size, vec4 r) {\n    vec2 halfSize = size * 0.5;\n    vec2 local = halfSize - p;\n    float rad = pickRad(local, r);\n    vec2 q = abs(local) - halfSize + rad;\n    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - rad;\n}\n\nvoid main() {\n    vec2 full = boxPack.xy;\n    float spread = boxPack.z;\n    vec2 p = uv * full - vec2(spread);\n    vec2 size = max(vec2(1.0), full - vec2(spread * 2.0));\n    float dist = rounded(p, size, radPack);\n    float blur = max(0.001, fxPack.x);\n    float cut = max(0.001, fxPack.y);\n    float d = max(dist, 0.0);\n    float inside = smoothstep(0.0, cut, d);\n    float outside = 1.0 - smoothstep(max(cut, 0.001), max(cut + 0.001, spread), d);\n    float glow = exp(-pow(d / blur, 1.42));\n    float pulse = 1.0 + sin(fxPack.w * 6.28318) * fxPack.z;\n    float alpha = glow * inside * outside * boxPack.w * boxPack.w * pulse;\n    fragColor = vec4(vColor.rgb, vColor.a * alpha);\n    if (fragColor.a <= 0.001) discard;\n}\n";
   }
}

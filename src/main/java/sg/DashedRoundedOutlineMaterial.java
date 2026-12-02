package sg;

public record DashedRoundedOutlineMaterial(float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius, float lineWidth, float dashCount, float dashFill, float time, float direction)
   implements sg.ShaderQuadMaterial {
   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      float minimumAntialiasWidth = 0.18F;
      float maximumAntialiasWidth = 0.42F;
      float antialiasWidth = Math.clamp(this.lineWidth * 0.45F, minimumAntialiasWidth, maximumAntialiasWidth);
      shaderProgram.setFloat4("boxPack", width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4("rPack", this.topRightRadius, this.bottomRightRadius, this.lineWidth, antialiasWidth);
      shaderProgram.setFloat4("dashPack", this.dashCount, this.dashFill, this.time, this.direction);
   }

   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 boxPack;\nuniform vec4 rPack;\nuniform vec4 dashPack;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nfloat path(vec2 uv, vec2 size, float r, float inset) {\n    float pi = 3.14159265;\n    float halfPi = 1.57079633;\n    vec2 box = max(size - inset * 2.0, vec2(1.0));\n    uv = clamp(uv - inset, vec2(0.0), box);\n    float w = box.x;\n    float h = box.y;\n    r = clamp(r - inset, 0.0, min(w, h) * 0.5);\n    float top = max(w - r * 2.0, 0.0);\n    float side = max(h - r * 2.0, 0.0);\n    float arc = halfPi * r;\n    float x = uv.x;\n    float y = uv.y;\n\n    if (y < r && x > w - r) {\n        vec2 c = vec2(w - r, r);\n        float a = atan(y - c.y, x - c.x);\n        return top + (a + halfPi) * r;\n    }\n    if (x > w - r && y >= r && y <= h - r) return top + arc + y - r;\n    if (y > h - r && x > w - r) {\n        vec2 c = vec2(w - r, h - r);\n        float a = atan(y - c.y, x - c.x);\n        return top + arc + side + a * r;\n    }\n    if (y > h - r && x >= r && x <= w - r) return top + arc * 2.0 + side + w - r - x;\n    if (y > h - r && x < r) {\n        vec2 c = vec2(r, h - r);\n        float a = atan(y - c.y, x - c.x);\n        return top * 2.0 + arc * 2.0 + side + (a - halfPi) * r;\n    }\n    if (x < r && y >= r && y <= h - r) return top * 2.0 + arc * 3.0 + side + h - r - y;\n    if (y < r && x < r) {\n        vec2 c = vec2(r, r);\n        float a = atan(y - c.y, x - c.x);\n        if (a < 0.0) a += pi * 2.0;\n        return top * 2.0 + arc * 3.0 + side * 2.0 + (a - pi) * r;\n    }\n    return x - r;\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float lineW = rPack.z;\n    float aa = rPack.w;\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n\n    float rOuter = sdf(p, round);\n    vec2 qOuter = abs(p) - halfSize + rOuter;\n    float outerDist = min(max(qOuter.x, qOuter.y), 0.0) + length(max(qOuter, 0.0)) - rOuter;\n\n    vec4 innerRounds = max(round - vec4(lineW), 0.0);\n    vec2 innerHalfSize = max(halfSize - lineW, 0.0);\n    float rInner = sdf(p, innerRounds);\n    vec2 qInner = abs(p) - innerHalfSize + rInner;\n    float innerDist = min(max(qInner.x, qInner.y), 0.0) + length(max(qInner, 0.0)) - rInner;\n\n    float outerEdge = 1.0 - smoothstep(0.0, aa, outerDist);\n    float innerEdge = smoothstep(-aa, 0.0, innerDist);\n    float r = min(min(min(round.x, round.y), min(round.z, round.w)), min(halfSize.x, halfSize.y));\n    float inset = lineW * 0.5;\n    vec2 lineSize = max(size - inset * 2.0, vec2(1.0));\n    float lineR = clamp(r - inset, 0.0, min(lineSize.x, lineSize.y) * 0.5);\n    float len = max(lineSize.x * 2.0 + lineSize.y * 2.0 - lineR * 8.0 + 6.2831853 * lineR, 1.0);\n    float dashLen = len / dashPack.x;\n    float pos = fract((path(texCoord * size, size, r, inset) + dashPack.z * dashPack.w * len) / dashLen);\n    float dash = 1.0 - smoothstep(dashPack.y, dashPack.y + 0.02, pos);\n    float finalAlpha = outerEdge * innerEdge * dash;\n    fragColor = vec4(vColor.rgb, vColor.a * finalAlpha);\n}\n";
   }
}

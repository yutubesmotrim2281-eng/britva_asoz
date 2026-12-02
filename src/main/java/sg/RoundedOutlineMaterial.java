package sg;

public record RoundedOutlineMaterial(float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius, float lineWidth) implements sg.ShaderQuadMaterial {
   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("boxPack", width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4("rPack", this.topRightRadius, this.bottomRightRadius, this.lineWidth, 1.1F);
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 boxPack;\nuniform vec4 rPack;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float lineW = rPack.z;\n    float aa = rPack.w;\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n\n    float rOuter = sdf(p, round);\n    vec2 qOuter = abs(p) - halfSize + rOuter;\n    float outerDist = min(max(qOuter.x, qOuter.y), 0.0) + length(max(qOuter, 0.0)) - rOuter;\n\n    vec4 innerRounds = max(round - vec4(lineW), 0.0);\n    vec2 innerHalfSize = max(halfSize - lineW, 0.0);\n    float rInner = sdf(p, innerRounds);\n    vec2 qInner = abs(p) - innerHalfSize + rInner;\n    float innerDist = min(max(qInner.x, qInner.y), 0.0) + length(max(qInner, 0.0)) - rInner;\n\n    float outerEdge = 1.0 - smoothstep(-aa, 0.0, outerDist);\n    float innerEdge = smoothstep(-aa, 0.0, innerDist);\n\n    float finalAlpha = outerEdge * innerEdge;\n    fragColor = vec4(vColor.rgb, vColor.a * finalAlpha);\n}\n";
   }
}

package sg;

public record RoundedVerticalGradientMaterial(float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius, int topColor, int bottomColor) implements sg.ShaderQuadMaterial {
   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 boxPack;\nuniform vec4 rPack;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float aa = rPack.z;\n\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n    float r = sdf(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float edge = 1.0 - smoothstep(-aa, 0.0, dist);\n\n    fragColor = vec4(vColor.rgb, vColor.a * edge);\n}\n";
   }

   @Override
   public void fillCornerColors(int vertexColor, int[] cornerColors) {
      cornerColors[0] = this.topColor;
      cornerColors[1] = this.bottomColor;
      cornerColors[2] = this.bottomColor;
      cornerColors[3] = this.topColor;
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("boxPack", width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4("rPack", this.topRightRadius, this.bottomRightRadius, 1.2F, 0.0F);
   }
}

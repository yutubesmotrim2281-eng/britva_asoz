package sg;

public record RoundedTextureRegionMaterial(float u0, float v0, float u1, float v1, float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius) implements sg.ShaderQuadMaterial {
   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nuniform sampler2D Sampler0;\nuniform vec4 boxPack;\nuniform vec4 rPack;\n\nin vec2 texCoord;\nin vec2 pos;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float aa = rPack.z;\n\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - pos * size;\n    float r = sdf(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float edge = 1.0 - smoothstep(-aa, 0.0, dist);\n\n    vec4 texColor = texture(Sampler0, texCoord);\n    fragColor = texColor * vec4(vColor.rgb, vColor.a * edge);\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("uvPack", this.u0, this.v0, this.u1, this.v1);
      shaderProgram.setFloat4("boxPack", width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4("rPack", this.topRightRadius, this.bottomRightRadius, 1.1F, 0.0F);
   }

   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nuniform vec4 uvPack;\n\nout vec2 texCoord;\nout vec2 pos;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = mix(uvPack.xy, uvPack.zw, aTexCoord);\n    pos = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   public RoundedTextureRegionMaterial(
      float u0, float v0, float u1, float v1, float radius
   ) {
      this(
         u0,
         v0,
         u1,
         v1,
         radius,
         radius,
         radius,
         radius
      );
   }
}

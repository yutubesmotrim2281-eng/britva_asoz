package sg;

public final class RoundedTextureTintMaterial implements sg.ShaderQuadMaterial {
   private float topLeftRadius;
   private float bottomLeftRadius;
   private float topRightRadius;
   private float bottomRightRadius;
   private float textureColorPower;
   private static final String VERTEX_SOURCE = "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 fragCoord;\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    vec2 coords[4] = vec2[](vec2(0.0, 0.0), vec2(0.0, 1.0), vec2(1.0, 1.0), vec2(1.0, 0.0));\n    gl_Position = vec4(aPos, 1.0);\n    fragCoord = coords[gl_VertexID % 4];\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 330 core\n\nuniform sampler2D Sampler0;\nuniform vec4 boxPack;\nuniform vec4 rPack;\nuniform float Power;\n\nin vec2 fragCoord;\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nfloat radius(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec2 point = fragCoord * size;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - point;\n    float r = radius(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float alpha = 1.0 - smoothstep(-rPack.z, 0.0, dist);\n    vec4 tex = texture(Sampler0, texCoord);\n    vec3 color = mix(tex.rgb, tex.rgb * vColor.rgb, clamp(1.0 - Power, 0.0, 1.0));\n    fragColor = vec4(color, vColor.a * alpha);\n    if (fragColor.a == 0.0) discard;\n}\n";
   private static final float ANTIALIAS_WIDTH = 1.1F;
   private static final String BOX_UNIFORM = "boxPack";
   private static final String RADII_UNIFORM = "rPack";
   private static final String TEXTURE_POWER_UNIFORM = "Power";

   public sg.RoundedTextureTintMaterial configure(
      float requestedTopLeftRadius, float requestedBottomLeftRadius, float requestedTopRightRadius, float requestedBottomRightRadius, float requestedTextureColorPower
   ) {
      this.topLeftRadius = requestedTopLeftRadius;
      this.bottomLeftRadius = requestedBottomLeftRadius;
      this.topRightRadius = requestedTopRightRadius;
      this.bottomRightRadius = requestedBottomRightRadius;
      this.textureColorPower = requestedTextureColorPower;
      return this;
   }

   @Override
   public String fragmentSource() {
      return FRAGMENT_SOURCE;
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      float antialiasWidth = ANTIALIAS_WIDTH;
      shaderProgram.setFloat4(BOX_UNIFORM, width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4(RADII_UNIFORM, this.topRightRadius, this.bottomRightRadius, antialiasWidth, 0.0F);
      shaderProgram.setFloat1(TEXTURE_POWER_UNIFORM, this.textureColorPower);
   }

   @Override
   public String vertexSource() {
      return VERTEX_SOURCE;
   }
}

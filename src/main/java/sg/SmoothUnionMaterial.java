package sg;

public final class SmoothUnionMaterial implements sg.ShaderQuadMaterial {
   private sg.ShaderGuiDrawing.SmoothShape.Part[] parts = new sg.ShaderGuiDrawing.SmoothShape.Part[0];
   private float defaultJoinRadius;
   private float textureColorPower;
   private static final String VERTEX_SOURCE = "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 fragCoord;\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    vec2 coords[4] = vec2[](vec2(0.0, 0.0), vec2(0.0, 1.0), vec2(1.0, 1.0), vec2(1.0, 0.0));\n    gl_Position = vec4(aPos, 1.0);\n    fragCoord = coords[gl_VertexID % 4];\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 330 core\n\nuniform sampler2D Sampler0;\nuniform vec4 boxPack;\nuniform vec4 rects[8];\nuniform vec4 rads[8];\nuniform vec2 joins[8];\nuniform int partCount;\nuniform float joinPower;\nuniform float Power;\n\nin vec2 fragCoord;\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nfloat radius(vec2 point, vec4 box, vec4 r) {\n    vec2 center = box.xy + box.zw * 0.5;\n    float right = step(center.x, point.x);\n    float bottom = step(center.y, point.y);\n    float top = mix(r.z, r.x, right);\n    float bot = mix(r.w, r.y, right);\n    return mix(top, bot, bottom);\n}\n\nfloat rounded(vec2 point, vec4 box, vec4 rads) {\n    float r = radius(point, box, rads);\n    vec2 halfSize = box.zw * 0.5;\n    vec2 center = box.xy + halfSize;\n    vec2 q = abs(point - center) - halfSize + r;\n    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n}\n\nfloat join(float a, float b, vec2 cfg) {\n    float k = cfg.x;\n    if (k <= 0.0) return min(a, b);\n    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);\n    float soft = mix(b, a, h) - k * h * (1.0 - h);\n    return mix(min(a, b), soft, clamp(cfg.y, 0.0, 1.0));\n}\n\nvoid main() {\n    vec2 point = fragCoord * boxPack.xy;\n    float dist = 100000.0;\n    if (partCount > 0) dist = rounded(point, rects[0], rads[0]);\n    if (partCount > 1) dist = join(dist, rounded(point, rects[1], rads[1]), joins[0]);\n    if (partCount > 2) dist = join(dist, rounded(point, rects[2], rads[2]), joins[1]);\n    if (partCount > 3) dist = join(dist, rounded(point, rects[3], rads[3]), joins[2]);\n    if (partCount > 4) dist = join(dist, rounded(point, rects[4], rads[4]), joins[3]);\n    if (partCount > 5) dist = join(dist, rounded(point, rects[5], rads[5]), joins[4]);\n    if (partCount > 6) dist = join(dist, rounded(point, rects[6], rads[6]), joins[5]);\n    if (partCount > 7) dist = join(dist, rounded(point, rects[7], rads[7]), joins[6]);\n    float edge = 1.0 - smoothstep(-boxPack.z, 0.0, dist);\n    vec3 color = vColor.rgb;\n    if (Power > 0.0) {\n        vec4 tex = texture(Sampler0, texCoord);\n        color = mix(tex.rgb, tex.rgb * vColor.rgb, clamp(1.0 - Power, 0.0, 1.0));\n    }\n    fragColor = vec4(color, vColor.a * edge);\n    if (fragColor.a == 0.0) discard;\n}\n";
   private static final float ANTIALIAS_WIDTH = 1.1F;
   private static final String BOX_UNIFORM = "boxPack";
   private static final String JOIN_POWER_UNIFORM = "joinPower";
   private static final String TEXTURE_POWER_UNIFORM = "Power";
   private static final String PART_COUNT_UNIFORM = "partCount";

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      float antialiasWidth = ANTIALIAS_WIDTH;
      int partCount = Math.min(this.parts.length, 8);
      shaderProgram.setFloat4(BOX_UNIFORM, width, height, antialiasWidth, 0.0F);
      shaderProgram.setFloat1(JOIN_POWER_UNIFORM, this.defaultJoinRadius);
      shaderProgram.setFloat1(TEXTURE_POWER_UNIFORM, this.textureColorPower);
      shaderProgram.setInt(PART_COUNT_UNIFORM, partCount);

      for (int partIndex = 0; partIndex < 8; partIndex++) {
         this.uploadPart(
            shaderProgram,
            partIndex,
            partIndex < partCount ? this.parts[partIndex] : null
         );
      }
   }

   @Override
   public String vertexSource() {
      return VERTEX_SOURCE;
   }

   @Override
   public String fragmentSource() {
      return FRAGMENT_SOURCE;
   }

   public sg.SmoothUnionMaterial configure(float requestedJoinRadius, sg.ShaderGuiDrawing.SmoothShape.Part... requestedParts) {
      return this.configure(requestedJoinRadius, 0.0F, requestedParts);
   }

   private void uploadPart(sg.GlShaderProgram shaderProgram, int partIndex, sg.ShaderGuiDrawing.SmoothShape.Part part) {
      if (part == null) {
         shaderProgram.setFloat4("rects[" + partIndex + "]", 0.0F, 0.0F, 0.0F, 0.0F);
         shaderProgram.setFloat4("rads[" + partIndex + "]", 0.0F, 0.0F, 0.0F, 0.0F);
         shaderProgram.setFloat2("joins[" + partIndex + "]", 0.0F, 0.0F);
      } else {
         float joinRadius = part.joinRadius() <= 0.0F ? this.defaultJoinRadius : part.joinRadius();
         float joinStrength = part.joinStrength() < 0.0F ? 1.0F : part.joinStrength();
         shaderProgram.setFloat4(
            "rects[" + partIndex + "]",
            part.x(),
            part.y(),
            part.width(),
            part.height()
         );
         shaderProgram.setFloat4(
            "rads[" + partIndex + "]",
            part.topRightRadius(),
            part.bottomRightRadius(),
            part.topLeftRadius(),
            part.bottomLeftRadius()
         );
         shaderProgram.setFloat2("joins[" + partIndex + "]", joinRadius, joinStrength);
      }
   }

   public sg.SmoothUnionMaterial configure(float requestedJoinRadius, float requestedTextureColorPower, sg.ShaderGuiDrawing.SmoothShape.Part... requestedParts) {
      this.defaultJoinRadius = requestedJoinRadius;
      this.textureColorPower = requestedTextureColorPower;
      this.parts = requestedParts == null ? new sg.ShaderGuiDrawing.SmoothShape.Part[0] : requestedParts;
      return this;
   }
}

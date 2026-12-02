package sg;

import britva.client.render.ColorUtils;

public record RoundedPaletteGradientMaterial(float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius, float blend, int[] colors) implements sg.ShaderQuadMaterial {
   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 boxPack;\nuniform vec4 rPack;\nuniform vec4 cols[32];\nuniform int count;\nuniform float blend;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvec4 colorAt(int i) {\n    int id = int(mod(float(i + count), float(count)));\n    return cols[id];\n}\n\nfloat soft(float x) {\n    x = clamp(x, 0.0, 1.0);\n    return x * x * x * (x * (x * 6.0 - 15.0) + 10.0);\n}\n\nvec4 wheel(vec2 uv) {\n    float pi = 3.14159265359;\n    vec2 size = boxPack.xy;\n    vec2 p = (uv - 0.5) * size / min(size.x, size.y);\n    float a = atan(p.y, p.x) / (pi * 2.0) + 0.5;\n    float f = fract(a - 0.25) * float(count);\n    float g = f - blend * 0.5;\n    int id = int(floor(g));\n    float t = fract(g);\n    vec4 c = colorAt(id);\n    vec4 next = colorAt(id + 1);\n    if (t > 1.0 - blend) c = mix(c, next, soft((t - 1.0 + blend) / blend));\n    return vec4(c.rgb, 1.0);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float aa = rPack.z;\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n    float r = sdf(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float edge = 1.0 - smoothstep(-aa, 0.0, dist);\n    float t = count <= 2 ? smoothstep(0.5 - blend * 0.5, 0.5 + blend * 0.5, texCoord.y) : texCoord.y;\n    vec4 c = count <= 2 ? mix(cols[0], cols[1], t) : wheel(texCoord);\n    fragColor = vec4(c.rgb, c.a * vColor.a * edge);\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("boxPack", width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4("rPack", this.topRightRadius, this.bottomRightRadius, 1.1F, 0.0F);
      shaderProgram.setFloat1("blend", Math.clamp(this.blend, 0.001F, 1.0F));
      int colorCount = Math.clamp(this.colors.length, 2, 32);
      shaderProgram.setInt("count", colorCount);

      for (int paletteIndex = 0; paletteIndex < 32; paletteIndex++) {
         int paletteColor = this.colors[Math.min(paletteIndex, colorCount - 1)];
         shaderProgram.setFloat4(
            "cols[" + paletteIndex + "]",
            ColorUtils.red(paletteColor) / 255.0F,
            ColorUtils.green(paletteColor) / 255.0F,
            ColorUtils.blue(paletteColor) / 255.0F,
            ColorUtils.alpha(paletteColor) / 255.0F
         );
      }
   }
}

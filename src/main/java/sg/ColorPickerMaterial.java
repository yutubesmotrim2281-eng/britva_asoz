package sg;

import britva.client.render.ColorUtils;

public record ColorPickerMaterial(float topLeftRadius, float bottomLeftRadius, float topRightRadius, float bottomRightRadius, int color, int mode, float hue) implements sg.ShaderQuadMaterial {
   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 boxPack;\nuniform vec4 rPack;\nuniform vec4 pick;\nuniform int mode;\nuniform float hue;\n\nfloat sdf(vec2 p, vec4 r) {\n    vec2 s = step(0.0, p);\n    float top = mix(r.z, r.x, s.x);\n    float bot = mix(r.w, r.y, s.x);\n    return mix(bot, top, s.y);\n}\n\nvec3 rgb(float h) {\n    vec3 p = abs(fract(vec3(h) + vec3(0.0, 0.6666667, 0.3333333)) * 6.0 - 3.0);\n    return clamp(p - 1.0, 0.0, 1.0);\n}\n\nvoid main() {\n    vec2 size = boxPack.xy;\n    vec4 round = vec4(boxPack.zw, rPack.xy);\n    float aa = rPack.z;\n    vec2 halfSize = size * 0.5;\n    vec2 p = halfSize - texCoord * size;\n    float r = sdf(p, round);\n    vec2 q = abs(p) - halfSize + r;\n    float dist = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;\n    float edge = 1.0 - smoothstep(-aa, 0.0, dist);\n    vec4 c;\n    if (mode == 0) {\n        vec3 top = mix(vec3(1.0), rgb(hue), texCoord.x);\n        c = vec4(mix(top, vec3(0.0), texCoord.y), 1.0);\n    } else if (mode == 1) {\n        c = vec4(rgb(texCoord.x), 1.0);\n    } else {\n        c = vec4(vec3(1.0), texCoord.x);\n    }\n    fragColor = vec4(c.rgb, c.a * vColor.a * edge);\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("boxPack", width, height, this.topLeftRadius, this.bottomLeftRadius);
      shaderProgram.setFloat4("rPack", this.topRightRadius, this.bottomRightRadius, 1.1F, 0.0F);
      shaderProgram.setFloat4(
         "pick",
         ColorUtils.red(this.color) / 255.0F,
         ColorUtils.green(this.color) / 255.0F,
         ColorUtils.blue(this.color) / 255.0F,
         ColorUtils.alpha(this.color) / 255.0F
      );
      shaderProgram.setInt("mode", this.mode);
      shaderProgram.setFloat1("hue", this.hue);
   }
}

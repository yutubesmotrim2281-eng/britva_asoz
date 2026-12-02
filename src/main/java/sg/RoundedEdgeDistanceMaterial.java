package sg;

public record RoundedEdgeDistanceMaterial(float radius, float lineWidth, float antialiasWidth, boolean outline) implements sg.ShaderQuadMaterial {
   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("params", this.radius, this.lineWidth, this.antialiasWidth, this.outline ? 1.0F : 0.0F);
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 edgeDist;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 params;\n\nvoid main() {\n    float r = params.x;\n    float lineW = params.y;\n    float aa = params.z;\n    float mode = params.w;\n\n    float dx = edgeDist.x;\n    float dy = edgeDist.y;\n\n    // Глубина внутрь фигуры: у прямых кромок это просто ближняя из двух, в углу —\n    // через дугу радиуса r. Та же величина, что даёт знаковое поле обычного\n    // скруглённого прямоугольника, только со знаком плюс внутри.\n    float depth;\n    if (dx < r && dy < r) {\n        depth = r - length(vec2(r - dx, r - dy));\n    } else {\n        depth = min(dx, dy);\n    }\n\n    float outer = 1.0 - smoothstep(-aa, 0.0, -depth);\n    float a = outer;\n    if (mode > 0.5) {\n        // обводка — кольцо шириной lineW внутрь от края\n        a = outer * smoothstep(-aa, 0.0, lineW - depth);\n    }\n\n    if (a <= 0.0009) discard;\n    fragColor = vec4(vColor.rgb, vColor.a * a);\n}\n";
   }

   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 edgeDist;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    edgeDist = aTexCoord;\n    vColor = aColor;\n}\n";
   }
}

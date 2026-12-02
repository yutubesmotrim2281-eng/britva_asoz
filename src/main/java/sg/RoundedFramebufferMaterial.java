package sg;

public record RoundedFramebufferMaterial(float radius, float antialiasWidth, float screenWidth, float screenHeight) implements sg.ShaderQuadMaterial {
   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 edgeDist;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    edgeDist = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nuniform sampler2D Sampler0;\nuniform vec4 params;\n\nin vec2 edgeDist;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nvoid main() {\n    float r = params.x;\n    float aa = params.y;\n\n    float dx = edgeDist.x;\n    float dy = edgeDist.y;\n    float depth;\n    if (dx < r && dy < r) {\n        depth = r - length(vec2(r - dx, r - dy));\n    } else {\n        depth = min(dx, dy);\n    }\n\n    float alpha = 1.0 - smoothstep(-aa, 0.0, -depth);\n    vec4 tex = texture(Sampler0, gl_FragCoord.xy / params.zw);\n    fragColor = vec4(tex.rgb, vColor.a * alpha);\n    if (fragColor.a == 0.0) discard;\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("params", this.radius, this.antialiasWidth, this.screenWidth, this.screenHeight);
   }
}

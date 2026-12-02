package sg;

public record TextureRegionMaterial(float u0, float v0, float u1, float v1) implements sg.ShaderQuadMaterial {
   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("uvPack", this.u0, this.v0, this.u1, this.v1);
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nuniform sampler2D Sampler0;\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nvoid main() {\n    vec4 texColor = texture(Sampler0, texCoord);\n    fragColor = texColor * vColor;\n}\n";
   }

   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nuniform vec4 uvPack;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = mix(uvPack.xy, uvPack.zw, aTexCoord);\n    vColor = aColor;\n}\n";
   }
}

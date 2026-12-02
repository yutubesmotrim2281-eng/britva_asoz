package sg;

public record TextureAlphaMaterial() implements sg.ShaderQuadMaterial {
   public static final sg.TextureAlphaMaterial INSTANCE = new sg.TextureAlphaMaterial();

   @Override
   public void uploadUniforms(sg.GlShaderProgram shader, int color, float width, float height) {
   }

   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nuniform sampler2D Sampler0;\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nvoid main() {\n    vec4 texColor = texture(Sampler0, texCoord);\n    fragColor = vec4(vColor.rgb, vColor.a * texColor.a);\n}\n";
   }
}

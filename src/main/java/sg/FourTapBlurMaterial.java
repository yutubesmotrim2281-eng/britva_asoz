package sg;

public final class FourTapBlurMaterial implements sg.ShaderQuadMaterial {
   private float texelX;
   private float texelY;
   private float offset;
   private float scale;
   private static final String VERTEX_SOURCE = "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   private static final String FRAGMENT_SOURCE = "#version 330 core\n\nuniform sampler2D Sampler0;\nuniform vec4 blurPack;\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nvoid main() {\n    vec2 texel = blurPack.xy;\n    vec2 d = texel * (blurPack.z + 0.5) * blurPack.w;\n    vec3 color = texture(Sampler0, texCoord + vec2(d.x, d.y)).rgb;\n    color += texture(Sampler0, texCoord + vec2(-d.x, d.y)).rgb;\n    color += texture(Sampler0, texCoord + vec2(d.x, -d.y)).rgb;\n    color += texture(Sampler0, texCoord + vec2(-d.x, -d.y)).rgb;\n    fragColor = vec4(color * 0.25, 1.0) * vColor;\n}\n";
   private static final String BLUR_UNIFORM = "blurPack";

   @Override
   public String fragmentSource() {
      return FRAGMENT_SOURCE;
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4(BLUR_UNIFORM, this.texelX, this.texelY, this.offset, this.scale);
   }

   @Override
   public String vertexSource() {
      return VERTEX_SOURCE;
   }

   public sg.FourTapBlurMaterial configure(float requestedTexelX, float requestedTexelY, float requestedOffset, float requestedScale) {
      this.texelX = requestedTexelX;
      this.texelY = requestedTexelY;
      this.offset = requestedOffset;
      this.scale = requestedScale;
      return this;
   }
}

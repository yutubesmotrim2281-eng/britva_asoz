package sg;

public final class PassthroughQuadVertexSource implements sg.ShaderSourcePart {
   private static final String ATTRIBUTES = "    attribute vec4 Position;\n    attribute vec2 UV0;\n";
   private static final String VARYINGS = "    varying vec2 vUV;\n";
   private static final String BODY = "    void main() {\n        vUV = UV0;\n        gl_Position = Position;\n    }\n";

   @Override
   public String attributes() {
      return ATTRIBUTES;
   }

   @Override
   public String varyings() {
      return VARYINGS;
   }

   @Override
   public String body() {
      return BODY;
   }

   @Override
   public int glslVersion() {
      return 330;
   }
}

package sg;

public final class PaddedRectVertexSource implements sg.ShaderSourcePart {
   private static final String UNIFORMS = "    uniform vec2 uScreenSize;\n    uniform vec4 uRect;\n    uniform float uPad;\n";
   private static final String VARYINGS = "    varying vec2 vPos;\n";
   private static final String BODY = "    void main() {\n        vec2 corner = vec2(float(gl_VertexID & 1), float((gl_VertexID >> 1) & 1));\n        vec2 position = mix(uRect.xy - vec2(uPad), uRect.zw + vec2(uPad), corner);\n        vPos = position;\n        vec2 ndc = vec2(position.x / uScreenSize.x * 2.0 - 1.0, (1.0 - position.y / uScreenSize.y) * 2.0 - 1.0);\n        gl_Position = vec4(ndc, 0.0, 1.0);\n    }\n";

   @Override
   public String body() {
      return BODY;
   }

   @Override
   public int glslVersion() {
      return 330;
   }

   @Override
   public String uniforms() {
      return UNIFORMS;
   }

   @Override
   public String varyings() {
      return VARYINGS;
   }
}

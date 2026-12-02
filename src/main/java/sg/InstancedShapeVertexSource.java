package sg;

public final class InstancedShapeVertexSource implements sg.ShaderSourcePart {
   private static final String ATTRIBUTES = "    attribute vec4 ARect;\n    attribute vec4 ARadii;\n    attribute vec4 AParams;\n    attribute vec4 AColor1;\n    attribute vec4 AColor2;\n    attribute vec4 AColor3;\n    attribute vec4 AColor4;\n";
   private static final String VARYINGS = "    varying vec2 vUV;\n    varying vec2 vScreenPos;\n    flat varying vec4 vRadii;\n    flat varying float vThickness;\n    flat varying float vAlpha;\n    flat varying float vType;\n    flat varying float vBlur;\n    flat varying vec4 vColor1;\n    flat varying vec4 vColor2;\n    flat varying vec4 vColor3;\n    flat varying vec4 vColor4;\n";
   private static final String UNIFORMS = "    uniform vec2 uScreenSize;\n";
   private static final String BODY = "    void main() {\n        vec2 corner = vec2(float(gl_VertexID & 1), float((gl_VertexID >> 1) & 1));\n        vec2 extent = ARect.zw - ARect.xy;\n        vec2 pad = sign(extent) * AParams.w * 1.5;\n        vec2 position = mix(ARect.xy - pad, ARect.zw + pad, corner);\n\n        vUV = (position - ARect.xy) / (abs(extent) + vec2(1e-4)) * sign(extent + vec2(1e-6));\n        vBlur = AParams.w;\n        vScreenPos = position;\n        vRadii = ARadii;\n        vThickness = AParams.x;\n        vAlpha = AParams.y;\n        vType = AParams.z;\n        vColor1 = AColor1;\n        vColor2 = AColor2;\n        vColor3 = AColor3;\n        vColor4 = AColor4;\n\n        vec2 ndc = vec2((position.x / uScreenSize.x) * 2.0 - 1.0, (1.0 - position.y / uScreenSize.y) * 2.0 - 1.0);\n        gl_Position = vec4(ndc, 0.0, 1.0);\n    }\n";

   @Override
   public String uniforms() {
      return UNIFORMS;
   }

   @Override
   public String body() {
      return BODY;
   }

   @Override
   public String varyings() {
      return VARYINGS;
   }

   @Override
   public int glslVersion() {
      return 330;
   }

   @Override
   public String attributes() {
      return ATTRIBUTES;
   }
}

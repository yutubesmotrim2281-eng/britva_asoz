package sg;

public final class MsdfGlyphVertexSource implements sg.ShaderSourcePart {
   private static final String ATTRIBUTES = "    attribute vec4 ARect;\n    attribute vec4 ATexUV;\n    attribute vec4 AParams;\n    attribute vec4 AColor1;\n    attribute float AWeight;\n    attribute vec4 AClip;\n";
   private static final String VARYINGS = "    varying vec2 vTexCoord;\n    varying vec2 vGlyphScreenPos;\n    flat varying vec4 vCharColor;\n    flat varying vec4 vUVBounds;\n    flat varying float vBlur;\n    flat varying float vWeight;\n    flat varying vec4 vClip;\n";
   private static final String UNIFORMS = "    uniform vec2 uScreenSize;\n";
   private static final String BODY = "    vec2 rotateAround(vec2 point, vec2 pivot, float angle) {\n        float s = sin(angle);\n        float c = cos(angle);\n        vec2 p = point - pivot;\n        return vec2(p.x * c - p.y * s, p.x * s + p.y * c) + pivot;\n    }\n\n    void main() {\n        vec2 corner = vec2(float(gl_VertexID & 1), float((gl_VertexID >> 1) & 1));\n\n        float rotation = AParams.x;\n        vec2 pivot = AParams.yz;\n\n        float blur = AParams.w;\n        float pad = blur * 1.5;\n        vec2 local = corner * (ARect.zw + vec2(pad * 2.0)) - vec2(pad);\n        vec2 glyphScreenPos = ARect.xy + local;\n        if (rotation != 0.0) {\n            glyphScreenPos = rotateAround(glyphScreenPos, pivot, rotation);\n        }\n\n        vec2 ndcPos = (glyphScreenPos / uScreenSize) * 2.0 - 1.0;\n        ndcPos.y = -ndcPos.y;\n\n        gl_Position = vec4(ndcPos, 0.0, 1.0);\n        vGlyphScreenPos = glyphScreenPos;\n        vTexCoord = ATexUV.xy + local * (ATexUV.zw - ATexUV.xy) / max(abs(ARect.zw), vec2(1e-4)) * sign(ARect.zw);\n        vUVBounds = ATexUV;\n        vBlur = blur;\n        vCharColor = AColor1;\n        vWeight = AWeight;\n        vClip = AClip;\n    }\n";

   @Override
   public int glslVersion() {
      return 330;
   }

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
   public String attributes() {
      return ATTRIBUTES;
   }
}

package sg;

final class GlowPassShaders {
   private GlowPassShaders() {
   }

   static final class Blur extends sg.GlowPassShaders.Pass {
      private static final String UNIFORMS = "    uniform sampler2D uSource;\n    uniform vec2 uStep;\n";
      private static final String BODY = "    void main() {\n        vec4 color = texture2D(uSource, vUv) * 0.2270270270;\n        color += texture2D(uSource, vUv + uStep * 1.3846153846) * 0.3162162162;\n        color += texture2D(uSource, vUv - uStep * 1.3846153846) * 0.3162162162;\n        color += texture2D(uSource, vUv + uStep * 3.2307692308) * 0.0702702703;\n        color += texture2D(uSource, vUv - uStep * 3.2307692308) * 0.0702702703;\n        gl_FragColor = color;\n    }\n";

      @Override
      public String body() {
         return BODY;
      }

      @Override
      public String uniforms() {
         return UNIFORMS;
      }
   }

   static final class Clear extends sg.GlowPassShaders.Pass {
      private static final String BODY = "    void main() {\n        gl_FragColor = vec4(0.0);\n    }\n";

      @Override
      public String body() {
         return BODY;
      }
   }

   static final class Composite extends sg.GlowPassShaders.Pass {
      private static final String UNIFORMS = "    uniform sampler2D uSmall;\n    uniform sampler2D uWide;\n    uniform float uSmallGain;\n    uniform float uWideGain;\n";
      private static final String BODY = "    void main() {\n        vec4 small = texture2D(uSmall, vUv);\n        vec4 wide = texture2D(uWide, vUv);\n        vec3 light = small.rgb * uSmallGain + wide.rgb * uWideGain;\n        gl_FragColor = vec4(light, 0.0);\n    }\n";

      @Override
      public String uniforms() {
         return UNIFORMS;
      }

      @Override
      public String body() {
         return BODY;
      }
   }

   static final class Copy extends sg.GlowPassShaders.Pass {
      private static final String UNIFORMS = "    uniform sampler2D uSource;\n    uniform vec2 uStep;\n";
      private static final String BODY = "    void main() {\n        gl_FragColor = texture2D(uSource, vUv);\n    }\n";

      @Override
      public String body() {
         return BODY;
      }

      @Override
      public String uniforms() {
         return UNIFORMS;
      }
   }

   private abstract static class Pass implements sg.ShaderSourcePart {
      private static final String VARYINGS = "    varying vec2 vUv;\n";

      @Override
      public sg.ShaderSourcePart vertexPart() {
         return new sg.GlowPassShaders.Quad();
      }

      @Override
      public int glslVersion() {
         return 330;
      }

      @Override
      public String varyings() {
         return VARYINGS;
      }
   }

   static final class Quad implements sg.ShaderSourcePart {
      private static final String UNIFORMS = "uniform vec4 uRegions[24];\nuniform vec2 uGrow;\n";
      private static final String VARYINGS = "    varying vec2 vUv;\n";
      private static final String BODY = "    void main() {\n        vec2 corner = vec2(float(gl_VertexID & 1), float((gl_VertexID >> 1) & 1));\n        vec4 region = uRegions[gl_InstanceID];\n        vec2 position = clamp(mix(region.xy - uGrow, region.zw + uGrow, corner), 0.0, 1.0);\n        vUv = position;\n        gl_Position = vec4(position * 2.0 - 1.0, 0.0, 1.0);\n    }\n";

      @Override
      public String varyings() {
         return VARYINGS;
      }

      @Override
      public String body() {
         return BODY;
      }

      @Override
      public String uniforms() {
         return UNIFORMS;
      }

      @Override
      public int glslVersion() {
         return 330;
      }
   }
}

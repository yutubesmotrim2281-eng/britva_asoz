package sg;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

final class ShaderProgramSource {
   final String name;
   final String vertexSource;
   final String fragmentSource;
   final sg.ShaderProgramDirectives directives;
   final boolean transformInputs;
   private final Map<sg.GlslCompatibilityTransformer.Inputs, String[]> variants = new ConcurrentHashMap<>();

   String[] sourcesForInputs(sg.GlslCompatibilityTransformer.Inputs inputs) {
      return !this.transformInputs ? new String[]{this.vertexSource, this.fragmentSource} : (String[])this.variants.computeIfAbsent(inputs, variantInputs -> {
         String vertexSource = sg.GlslCompatibilityTransformer.transformProgram(this.vertexSource, 0, variantInputs);
         String fragmentSource = sg.GlslCompatibilityTransformer.transformProgram(this.fragmentSource, 1, variantInputs);
         return new String[]{sg.GlslCompatibilityTransformer.addMissingVertexOutputs(vertexSource, fragmentSource), fragmentSource};
      }).clone();
   }

   ShaderProgramSource(
      String name,
      String vertexSource,
      String fragmentSource,
      sg.ShaderProgramDirectives directives,
      boolean transformInputs
   ) {
      this.name = name;
      this.vertexSource = vertexSource;
      this.fragmentSource = fragmentSource;
      this.directives = directives;
      this.transformInputs = transformInputs;
   }
}

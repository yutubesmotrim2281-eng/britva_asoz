package sg;

public interface ShaderSourcePart {
   default int glslVersion() {
      return 120;
   }

   String body();

   default String[] extensions() {
      return null;
   }

   default String uniforms() {
      return "";
   }

   default String attributes() {
      return "";
   }

   default String varyings() {
      return "";
   }

   default sg.ShaderSourcePart vertexPart() {
      return null;
   }
}

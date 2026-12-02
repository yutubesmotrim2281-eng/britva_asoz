package sg;

public interface ShaderQuadMaterial {
   String fragmentSource();

   void uploadUniforms(sg.GlShaderProgram shader, int color, float width, float height);

   String vertexSource();

   default void fillCornerColors(int color, int[] cornerColors) {
      cornerColors[0] = color;
      cornerColors[1] = color;
      cornerColors[2] = color;
      cornerColors[3] = color;
   }
}

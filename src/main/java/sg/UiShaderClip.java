package sg;

public final class UiShaderClip {
   public static final String UNIFORM_DECLARATIONS = "    uniform vec4 uClip;\n    uniform vec2 uClipFeather;\n";
   public static final String CLIP_FUNCTION_GLSL = "    float uiClip(vec2 clipPos) {\n        if (uClip.z <= uClip.x) {\n            return 1.0;\n        }\n\n        float horizontal = step(uClip.x, clipPos.x) * step(clipPos.x, uClip.z);\n        float top = uClipFeather.x > 0.0 ? smoothstep(0.0, 1.0, (clipPos.y - uClip.y) / uClipFeather.x) : step(uClip.y, clipPos.y);\n        float bottom = uClipFeather.y > 0.0 ? smoothstep(0.0, 1.0, (uClip.w - clipPos.y) / uClipFeather.y) : step(clipPos.y, uClip.w);\n        return horizontal * top * bottom;\n    }\n";
   private static final float[] clipBounds = new float[6];
   private static final String CLIP_UNIFORM = "uClip";
   private static final String FEATHER_UNIFORM = "uClipFeather";

   static void upload(sg.UiShaderProgram program) {
      program.setUniform(CLIP_UNIFORM, clipBounds[0], clipBounds[1], clipBounds[2], clipBounds[3]);
      program.setUniform(FEATHER_UNIFORM, clipBounds[4], clipBounds[5]);
   }

   private UiShaderClip() {
   }

   static float bottom() {
      return clipBounds[3];
   }

   static float[] snapshot() {
      return (float[])clipBounds.clone();
   }

   static float left() {
      return clipBounds[0];
   }

   static float right() {
      return clipBounds[2];
   }

   static boolean isEnabled() {
      return clipBounds[2] > clipBounds[0];
   }

   static void restore(float[] snapshot) {
      if (snapshot != null && snapshot.length == clipBounds.length) {
         System.arraycopy(snapshot, 0, clipBounds, 0, clipBounds.length);
      }
   }

   static float top() {
      return clipBounds[1];
   }

   static boolean set(
      float left,
      float top,
      float right,
      float bottom,
      float topFeather,
      float bottomFeather
   ) {
      boolean changed = clipBounds[0] != left
         || clipBounds[1] != top
         || clipBounds[2] != right
         || clipBounds[3] != bottom
         || clipBounds[4] != topFeather
         || clipBounds[5] != bottomFeather;
      clipBounds[0] = left;
      clipBounds[1] = top;
      clipBounds[2] = right;
      clipBounds[3] = bottom;
      clipBounds[4] = topFeather;
      clipBounds[5] = bottomFeather;
      return changed;
   }
}

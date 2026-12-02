package sg;

public enum UiShapeType {
   RECTANGLE(sg.UiShapeType.ShaderVariant.CORE),
   STROKE(sg.UiShapeType.ShaderVariant.CORE),
   NOISE(sg.UiShapeType.ShaderVariant.CORE),
   BLUR(sg.UiShapeType.ShaderVariant.CORE),
   INSET_STROKE(sg.UiShapeType.ShaderVariant.CORE),
   LINEAR_GRADIENT(sg.UiShapeType.ShaderVariant.CORE),
   DROP_SHADOW(sg.UiShapeType.ShaderVariant.CORE),
   DIAGONAL_LINE(sg.UiShapeType.ShaderVariant.CORE),
   ELLIPSE(sg.UiShapeType.ShaderVariant.CORE),
   BLURRED_RING(sg.UiShapeType.ShaderVariant.EXTENDED),
   RAINBOW_WAVE(sg.UiShapeType.ShaderVariant.EXTENDED),
   ARC(sg.UiShapeType.ShaderVariant.CORE),
   SQUIRCLE(sg.UiShapeType.ShaderVariant.CORE),
   SQUIRCLE_STROKE(sg.UiShapeType.ShaderVariant.CORE);

   private final sg.UiShapeType.ShaderVariant shaderVariant;

   UiShapeType(sg.UiShapeType.ShaderVariant shaderVariant) {
      this.shaderVariant = shaderVariant;
   }

   public sg.UiShapeType.ShaderVariant shaderVariant() {
      return this.shaderVariant;
   }

   public enum ShaderVariant {
      CORE,
      EXTENDED;
   }
}

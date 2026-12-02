package sg;

import java.util.function.Consumer;

public final class RoundedRectBatch {
   private static final float floatValue = 1.1F;
   private static final float FILL_ANTIALIAS_WIDTH = 1.1F;
   private static final float OUTLINE_ANTIALIAS_WIDTH = 1.1F;
   private static final float HALF_WIDTH_SCALE = 0.5F;
   private static final float HALF_HEIGHT_SCALE = 0.5F;

   private RoundedRectBatch() {
   }

   private static void drawBatch(sg.RoundedEdgeDistanceMaterial material, Consumer<sg.RoundedRectBatch.Rects> rectConsumer) {
      sg.ShaderRenderers.getInstance()
         .getRoundedEdgeDistanceRenderer()
         .drawBatch(
            material,
            -1,
            0,
            quads -> rectConsumer.accept(
               (x, y, width, height, color) -> emitEdgeDistanceRect(
                  quads,
                  x,
                  y,
                  width,
                  height,
                  color
               )
            )
         );
   }

   public static void drawOutline(float cornerRadius, float thickness, Consumer<sg.RoundedRectBatch.Rects> rectConsumer) {
      drawBatch(new sg.RoundedEdgeDistanceMaterial(cornerRadius, thickness, OUTLINE_ANTIALIAS_WIDTH, true), rectConsumer);
   }

   static void emitEdgeDistanceRect(
      sg.ShaderQuadRenderer.Quads quads,
      float x,
      float y,
      float width,
      float height,
      int color
   ) {
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         float halfWidth = width * HALF_WIDTH_SCALE;
         float halfHeight = height * HALF_HEIGHT_SCALE;
         quads.emitUnsnappedRect(
            x,
            y,
            halfWidth,
            halfHeight,
            0.0F,
            0.0F,
            halfWidth,
            halfHeight,
            color
         );
         quads.emitUnsnappedRect(
            x + halfWidth,
            y,
            halfWidth,
            halfHeight,
            halfWidth,
            0.0F,
            0.0F,
            halfHeight,
            color
         );
         quads.emitUnsnappedRect(
            x,
            y + halfHeight,
            halfWidth,
            halfHeight,
            0.0F,
            halfHeight,
            halfWidth,
            0.0F,
            color
         );
         quads.emitUnsnappedRect(
            x + halfWidth,
            y + halfHeight,
            halfWidth,
            halfHeight,
            halfWidth,
            halfHeight,
            0.0F,
            0.0F,
            color
         );
      }
   }

   public static void drawFill(float cornerRadius, Consumer<sg.RoundedRectBatch.Rects> rectConsumer) {
      drawBatch(new sg.RoundedEdgeDistanceMaterial(cornerRadius, 0.0F, FILL_ANTIALIAS_WIDTH, false), rectConsumer);
   }

   public interface Rects {
      void drawRect(float x, float y, float width, float height, int color);
   }
}

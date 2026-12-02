package sg;

public final class RectangleLayers {
   public static int assignLayers(float[] rectangles, int rectangleCount, int[] layers) {
      int layerCount = 0;

      for (int rectangleIndex = 0; rectangleIndex < rectangleCount; rectangleIndex++) {
         int rectangleOffset = rectangleIndex * 4;
         float left = rectangles[rectangleOffset];
         float top = rectangles[rectangleOffset + 1];
         float width = rectangles[rectangleOffset + 2];
         float height = rectangles[rectangleOffset + 3];
         int layer = 0;

         for (int previousIndex = 0; previousIndex < rectangleIndex; previousIndex++) {
            int previousOffset = previousIndex * 4;
            if (left < rectangles[previousOffset] + rectangles[previousOffset + 2]
               && rectangles[previousOffset] < left + width
               && top
                  < rectangles[previousOffset + 1] + rectangles[previousOffset + 3]
               && rectangles[previousOffset + 1] < top + height
               && layers[previousIndex] >= layer) {
               layer = layers[previousIndex] + 1;
            }
         }

         layers[rectangleIndex] = layer;
         layerCount = Math.max(layerCount, layer + 1);
      }

      return layerCount;
   }

   private RectangleLayers() {
   }
}

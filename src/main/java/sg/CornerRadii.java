package sg;

import java.util.Map;
import java.util.WeakHashMap;

public final class CornerRadii {
   private static final Map<String, sg.CornerRadii> CACHE = new WeakHashMap<>();
   public final float bottomLeft;
   public final float topLeft;
   public final float bottomRight;
   public final float topRight;

   public sg.CornerRadii scale(float factor) {
      return this.scale(factor, factor, factor, factor);
   }

   public sg.CornerRadii add(
      float bottomLeft, float topLeft, float bottomRight, float topRight
   ) {
      return of(
         this.bottomLeft + bottomLeft, this.topLeft + topLeft, this.bottomRight + bottomRight, this.topRight + topRight
      );
   }

   public sg.CornerRadii add(float amount) {
      return this.add(amount, amount, amount, amount);
   }

   private CornerRadii(float bottomLeft, float topLeft, float bottomRight, float topRight) {
      this.bottomLeft = bottomLeft;
      this.topLeft = topLeft;
      this.bottomRight = bottomRight;
      this.topRight = topRight;
   }

   public static sg.CornerRadii zero() {
      return all(0.0F);
   }

   public static sg.CornerRadii all(float radius) {
      return of(radius, radius, radius, radius);
   }

   public sg.CornerRadii scale(float bottomLeftFactor, float topLeftFactor, float bottomRightFactor, float topRightFactor) {
      return of(
         this.bottomLeft * bottomLeftFactor, this.topLeft * topLeftFactor, this.bottomRight * bottomRightFactor, this.topRight * topRightFactor
      );
   }

   public static sg.CornerRadii of(
      float bottomLeft, float topLeft, float bottomRight, float topRight
   ) {
      String cacheKey = bottomLeft + "_" + topLeft + "_" + bottomRight + "_" + topRight;
      synchronized (CACHE) {
         return CACHE.computeIfAbsent(
            cacheKey,
            ignoredKey -> new sg.CornerRadii(bottomLeft, topLeft, bottomRight, topRight)
         );
      }
   }

   public sg.CornerRadii subtract(float amount) {
      return this.subtract(amount, amount, amount, amount);
   }

   public sg.CornerRadii subtract(float bottomLeft, float topLeft, float bottomRight, float topRight) {
      return of(
         this.bottomLeft - bottomLeft, this.topLeft - topLeft, this.bottomRight - bottomRight, this.topRight - topRight
      );
   }
}

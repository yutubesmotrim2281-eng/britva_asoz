package sg;

import net.minecraft.util.Mth;

public enum HitParticleMotion {
   SWIRL("Вихрь"),
   SCATTER("Брызги");

   private static final sg.HitParticleMotion[] VALUES_CACHE = values();
   private static final float DRAG_COEFFICIENT = 3.2F;
   private static final float ORBIT_ANGULAR_SPEED = 5.0F;
   private final String displayName;

   HitParticleMotion(String displayName) {
      this.displayName = displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public sg.HitParticleMotion next() {
      return VALUES_CACHE[(this.ordinal() + 1) % VALUES_CACHE.length];
   }

   public void evaluateOffset(
      float[] output,
      float initialAngle,
      float verticalDirection,
      float speed,
      float elapsedSeconds,
      float gravity
   ) {
      float dragDisplacement = integrateDrag(elapsedSeconds);
      float halfTimeSquared = elapsedSeconds * elapsedSeconds * 0.5F;
      if (this == SCATTER) {
         float horizontalDistance = Mth.sqrt(Math.max(0.0F, 1.0F - verticalDirection * verticalDirection))
            * speed
            * elapsedSeconds;
         output[0] = Mth.cos(initialAngle) * horizontalDistance;
         output[1] = verticalDirection * speed * elapsedSeconds
            - gravity * halfTimeSquared * 0.4F;
         output[2] = Mth.sin(initialAngle) * horizontalDistance;
      } else {
         float orbitAngle = initialAngle + elapsedSeconds * 5.0F * (verticalDirection >= 0.0F ? 1.0F : -1.0F);
         float orbitRadius = speed * dragDisplacement * 0.8F;
         output[0] = Mth.cos(orbitAngle) * orbitRadius;
         output[1] = (0.9F + verticalDirection * 0.3F) * speed * dragDisplacement
            - gravity * halfTimeSquared * 0.3F;
         output[2] = Mth.sin(orbitAngle) * orbitRadius;
      }
   }

   public float getGravityScale() {
      return this == SCATTER ? 0.4F : 0.3F;
   }

   private static float integrateDrag(float elapsedSeconds) {
      return (1.0F - (float)Math.exp(-3.2F * elapsedSeconds)) / 3.2F;
   }
}

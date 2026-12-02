package sg;

public enum EntityChamsMaterial {
   TEXTURE("Текстура", 0.0F, 1.0F, 0.0F, 0.0F),
   FILL("Заливка", 0.55F, 1.0F, 0.0F, 0.0F),
   GLASS("Стекло", 1.0F, 0.25F, 0.0F, 50.0F),
   BLUR("Блюр", 1.0F, 0.12F, 26.0F, 4.0F);

   private static final sg.EntityChamsMaterial[] VALUES_CACHE = values();
   private final String displayName;
   private final float textureTintStrength;
   private final float backgroundTintStrength;
   private final float blurRadius;
   private final float refractionPixels;

   EntityChamsMaterial(
      String displayName, float textureTintStrength, float backgroundTintStrength, float blurRadius, float refractionPixels
   ) {
      this.displayName = displayName;
      this.textureTintStrength = textureTintStrength;
      this.backgroundTintStrength = backgroundTintStrength;
      this.blurRadius = blurRadius;
      this.refractionPixels = refractionPixels;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public float getTextureTintStrength() {
      return this.textureTintStrength;
   }

   public float getBackgroundTintStrength() {
      return this.backgroundTintStrength;
   }

   public float getBlurRadius() {
      return this.blurRadius;
   }

   public float getRefractionPixels() {
      return this.refractionPixels;
   }

   public boolean usesCustomShader() {
      return this != TEXTURE;
   }

   public static sg.EntityChamsMaterial fromDisplayName(String input) {
      for (sg.EntityChamsMaterial candidate : VALUES_CACHE) {
         if (candidate.displayName.equals(input)) {
            return candidate;
         }
      }

      return TEXTURE;
   }
}

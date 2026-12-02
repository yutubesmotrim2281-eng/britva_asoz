package sg;

public enum JumpRingEasing {
   NORMAL("Обычная"),
   ELASTIC("Эластичная"),
   BACK_OUT("Назад");

   private static final sg.JumpRingEasing[] VALUES_CACHE = values();
   private final String displayName;

   JumpRingEasing(String displayName) {
      this.displayName = displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public static sg.JumpRingEasing fromDisplayName(String input) {
      for (sg.JumpRingEasing candidate : VALUES_CACHE) {
         if (candidate.displayName.equals(input)) {
            return candidate;
         }
      }

      return NORMAL;
   }

   public float apply(float progress) {
      float clampedProgress = progress < 0.0F ? 0.0F : Math.min(progress, 1.0F);
      switch (this) {
         case ELASTIC:
            if (clampedProgress != 0.0F && clampedProgress != 1.0F) {
               return (float)(
                  Math.pow(2.0, -10.0 * clampedProgress) * Math.sin((clampedProgress * 10.0 - 0.75) * (Math.PI * 2.0 / 3.0)) + 1.0
               );
            }

            return clampedProgress;
         case BACK_OUT:
            return (float)(1.0 + 2.70158 * Math.pow(clampedProgress - 1.0, 3.0) + 1.70158 * Math.pow(clampedProgress - 1.0, 2.0));
         default:
            return clampedProgress;
      }
   }
}

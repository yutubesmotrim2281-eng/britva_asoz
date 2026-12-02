package sg;

public enum JumpRingColorMode {
   RAINBOW("Радуга"),
   CUSTOM("Свой");

   private final String displayName;

   JumpRingColorMode(String displayName) {
      this.displayName = displayName;
   }

   public String getDisplayName() {
      return this.displayName;
   }
}

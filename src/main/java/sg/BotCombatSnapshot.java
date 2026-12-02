package sg;

public record BotCombatSnapshot(
   double dist,
   boolean close,
   boolean onGround,
   boolean falling,
   float charge,
   float foeLife,
   boolean foeCritTrade,
   boolean foeEscaping,
   boolean foeRush,
   double foePearlAway,
   int foeFlightLeft,
   float foeCharge,
   int foeSwingAge,
   boolean foeSprinting,
   float foeFacing,
   boolean foeEating,
   float foeAbsorb,
   boolean foeBlocked,
   double foeToWall,
   boolean foeHaste,
   float foeSoak,
   float foeHits
) {
   public static final int SWING_OLD = 99;
   public static final double FAR_WALL = 99.0;
   public static final float MANY_HITS = 99.0F;

   public static sg.BotCombatSnapshot basic(
      double distance,
      boolean close,
      boolean onGround,
      boolean falling,
      float foeLife,
      boolean foeCritTrade,
      boolean foeEscaping
   ) {
      return new sg.BotCombatSnapshot(
         distance,
         close,
         onGround,
         falling,
         1.0F,
         foeLife,
         foeCritTrade,
         foeEscaping,
         false,
         0.0,
         0,
         1.0F,
         99,
         false,
         0.0F,
         false,
         0.0F,
         false,
         99.0,
         false,
         0.0F,
         99.0F
      );
   }

   public static sg.BotCombatSnapshot plain(double distance, boolean close, boolean onGround) {
      return basic(distance, close, onGround, false, 1.0F, false, false);
   }
}

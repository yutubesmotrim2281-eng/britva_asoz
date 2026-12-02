package net.minecraft.world.ticks;

public enum TickPriority {
   EXTREMELY_HIGH(-3),
   VERY_HIGH(-2),
   HIGH(-1),
   NORMAL(0),
   LOW(1),
   VERY_LOW(2),
   EXTREMELY_LOW(3);

   private final int value;

   TickPriority(int arg2_me993571ec8e68a62) {
      this.value = arg2_me993571ec8e68a62;
   }

   public static TickPriority byValue(int arg0_m4de7819f0055db95) {
      for (TickPriority local4_2_m4de7819f0055db95 : values()) {
         if (local4_2_m4de7819f0055db95.value == arg0_m4de7819f0055db95) {
            return local4_2_m4de7819f0055db95;
         }
      }

      return arg0_m4de7819f0055db95 < EXTREMELY_HIGH.value ? EXTREMELY_HIGH : EXTREMELY_LOW;
   }

   public int getValue() {
      return this.value;
   }
}

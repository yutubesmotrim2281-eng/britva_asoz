package net.minecraft.world.level.entity;

import net.minecraft.server.level.FullChunkStatus;

public enum Visibility {
   HIDDEN(false, false),
   TRACKED(true, false),
   TICKING(true, true);

   private final boolean accessible;
   private final boolean ticking;

   Visibility(boolean arg2_mf051d923346b24a7, boolean arg3_mf051d923346b24a7) {
      this.accessible = arg2_mf051d923346b24a7;
      this.ticking = arg3_mf051d923346b24a7;
   }

   public boolean isTicking() {
      return this.ticking;
   }

   public boolean isAccessible() {
      return this.accessible;
   }

   public static Visibility fromFullChunkStatus(FullChunkStatus arg0_m2fc4b5fcbb6b2173) {
      if (arg0_m2fc4b5fcbb6b2173.isOrAfter(FullChunkStatus.ENTITY_TICKING)) {
         return TICKING;
      } else {
         return arg0_m2fc4b5fcbb6b2173.isOrAfter(FullChunkStatus.FULL) ? TRACKED : HIDDEN;
      }
   }
}

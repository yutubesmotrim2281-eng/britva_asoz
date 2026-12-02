package net.minecraft.world.level.border;

public enum BorderStatus {
   GROWING(4259712),
   SHRINKING(16724016),
   STATIONARY(2138367);

   private final int color;

   BorderStatus(int arg2_m42af9bb2ab4cc07f) {
      this.color = arg2_m42af9bb2ab4cc07f;
   }

   public int getColor() {
      return this.color;
   }
}

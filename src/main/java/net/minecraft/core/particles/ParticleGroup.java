package net.minecraft.core.particles;

public class ParticleGroup {
   private final int limit;
   public static final ParticleGroup SPORE_BLOSSOM = new ParticleGroup(1000);

   public ParticleGroup(int arg0_m2714d4bee6a823e7) {
      this.limit = arg0_m2714d4bee6a823e7;
   }

   public int getLimit() {
      return this.limit;
   }
}

package net.minecraft.client.model.geom.builders;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class UVPair {
   private final float u;
   private final float v;

   public float u() {
      return this.u;
   }

   @Override
   public String toString() {
      return "(" + this.u + "," + this.v + ")";
   }

   public UVPair(float arg0_mbabad32a372f9443, float arg1_mbabad32a372f9443) {
      this.u = arg0_mbabad32a372f9443;
      this.v = arg1_mbabad32a372f9443;
   }

   public float v() {
      return this.v;
   }
}

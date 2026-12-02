package net.minecraft.world.level.block.entity;

import net.minecraft.util.Mth;

public class ChestLidController {
   private boolean shouldBeOpen;
   private float openness;
   private float oOpenness;

   public float getOpenness(float arg0_m844f16cb1c58b5fe) {
      return Mth.lerp(arg0_m844f16cb1c58b5fe, this.oOpenness, this.openness);
   }

   public void tickLid() {
      this.oOpenness = this.openness;
      float local1_1_m170e673f0d3cbdcc = 0.1F;
      if (!this.shouldBeOpen && this.openness > 0.0F) {
         this.openness = Math.max(this.openness - 0.1F, 0.0F);
      } else if (this.shouldBeOpen && this.openness < 1.0F) {
         this.openness = Math.min(this.openness + 0.1F, 1.0F);
      }
   }

   public void shouldBeOpen(boolean arg0_m616bf0b4ed3eeada) {
      this.shouldBeOpen = arg0_m616bf0b4ed3eeada;
   }
}

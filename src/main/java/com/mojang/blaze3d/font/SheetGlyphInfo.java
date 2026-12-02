package com.mojang.blaze3d.font;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface SheetGlyphInfo {
   default float getBottom() {
      return this.getTop() + this.getPixelHeight() / this.getOversample();
   }

   default float getBearingLeft() {
      return 0.0F;
   }

   boolean isColored();

   int getPixelWidth();

   default float getBearingTop() {
      return 7.0F;
   }

   default float getLeft() {
      return this.getBearingLeft();
   }

   int getPixelHeight();

   default float getRight() {
      return this.getLeft() + this.getPixelWidth() / this.getOversample();
   }

   float getOversample();

   void upload(int var1, int var2);

   default float getTop() {
      return 7.0F - this.getBearingTop();
   }
}

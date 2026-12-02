package com.mojang.blaze3d.font;

import it.unimi.dsi.fastutil.ints.IntSet;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.FontOption;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface GlyphProvider extends AutoCloseable {
   float BASELINE = 7.0F;

   @Nullable
   default GlyphInfo getGlyph(int arg0_m1427c76399e9f1f8) {
      return null;
   }

   @Override
   default void close() {
   }

   IntSet getSupportedGlyphs();

   @OnlyIn(Dist.CLIENT)
   record Conditional(GlyphProvider provider, FontOption.Filter filter) implements AutoCloseable {
      @Override
      public void close() {
         this.provider.close();
      }
   }
}

package com.mojang.blaze3d.font;

import java.util.function.Function;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EmptyGlyph;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public interface GlyphInfo {
   default float getShadowOffset() {
      return 1.0F;
   }

   BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> var1);

   default float getBoldOffset() {
      return 1.0F;
   }

   float getAdvance();

   default float getAdvance(boolean arg0_mf51ac21b10ae2ba2) {
      return this.getAdvance() + (arg0_mf51ac21b10ae2ba2 ? this.getBoldOffset() : 0.0F);
   }

   @OnlyIn(Dist.CLIENT)
   interface SpaceGlyphInfo extends GlyphInfo {
      @Override
      default BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> arg0_ma9b015e6bdb6b9c4) {
         return EmptyGlyph.INSTANCE;
      }
   }
}

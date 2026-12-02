package net.minecraft.client.gui.font.glyphs;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum SpecialGlyphs implements GlyphInfo {
   WHITE(() -> generate(5, 8, (arg0_m97a55067d41580df, arg1_m97a55067d41580df) -> -1)),
   MISSING(
      () -> {
         int local0_0_m9cc656271c6f73b0 = 5;
         int local1_1_m9cc656271c6f73b0 = 8;
         return generate(
            5,
            8,
            (arg0_mc7bd29b77cae1d4d, arg1_mc7bd29b77cae1d4d) -> {
               boolean local2_4_mc7bd29b77cae1d4d = arg0_mc7bd29b77cae1d4d == 0
                  || arg0_mc7bd29b77cae1d4d + 1 == 5
                  || arg1_mc7bd29b77cae1d4d == 0
                  || arg1_mc7bd29b77cae1d4d + 1 == 8;
               return local2_4_mc7bd29b77cae1d4d ? -1 : 0;
            }
         );
      }
   );

   final NativeImage image;

   private static NativeImage generate(int arg0_ma1da43da166e7989, int arg1_ma1da43da166e7989, SpecialGlyphs.PixelProvider arg2_ma1da43da166e7989) {
      NativeImage local3_1_ma1da43da166e7989 = new NativeImage(NativeImage.Format.RGBA, arg0_ma1da43da166e7989, arg1_ma1da43da166e7989, false);

      for (int local4_2_ma1da43da166e7989 = 0; local4_2_ma1da43da166e7989 < arg1_ma1da43da166e7989; local4_2_ma1da43da166e7989++) {
         for (int local5_3_ma1da43da166e7989 = 0; local5_3_ma1da43da166e7989 < arg0_ma1da43da166e7989; local5_3_ma1da43da166e7989++) {
            local3_1_ma1da43da166e7989.setPixel(
               local5_3_ma1da43da166e7989, local4_2_ma1da43da166e7989, arg2_ma1da43da166e7989.getColor(local5_3_ma1da43da166e7989, local4_2_ma1da43da166e7989)
            );
         }
      }

      local3_1_ma1da43da166e7989.untrack();
      return local3_1_ma1da43da166e7989;
   }

   SpecialGlyphs(Supplier<NativeImage> arg2_mfd5658a9515e6cdf) {
      this.image = arg2_mfd5658a9515e6cdf.get();
   }

   @Override
   public float getAdvance() {
      return this.image.getWidth() + 1;
   }

   @Override
   public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> arg0_ma090eaf7d5e429ec) {
      return arg0_ma090eaf7d5e429ec.apply(new SheetGlyphInfo() {
         @Override
         public int getPixelWidth() {
            return SpecialGlyphs.this.image.getWidth();
         }

         @Override
         public boolean isColored() {
            return true;
         }

         @Override
         public float getOversample() {
            return 1.0F;
         }

         @Override
         public void upload(int arg0_m2d1bd0a6b78a90fa, int arg1_m2d1bd0a6b78a90fa) {
            SpecialGlyphs.this.image.upload(0, arg0_m2d1bd0a6b78a90fa, arg1_m2d1bd0a6b78a90fa, false);
         }

         @Override
         public int getPixelHeight() {
            return SpecialGlyphs.this.image.getHeight();
         }
      });
   }

   @FunctionalInterface
   @OnlyIn(Dist.CLIENT)
   interface PixelProvider {
      int getColor(int var1, int var2);
   }
}

package com.mojang.blaze3d.font;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

@OnlyIn(Dist.CLIENT)
public class TrueTypeGlyphProvider implements GlyphProvider {
   @Nullable
   private ByteBuffer fontMemory;
   @Nullable
   private FT_Face face;
   final float oversample;
   private final CodepointMap<TrueTypeGlyphProvider.GlyphEntry> glyphs = new CodepointMap<>(
      TrueTypeGlyphProvider.GlyphEntry[]::new, TrueTypeGlyphProvider.GlyphEntry[][]::new
   );

   @Nullable
   @Override
   public GlyphInfo getGlyph(int arg0_m13561de6d69e493f) {
      TrueTypeGlyphProvider.GlyphEntry local2_1_m13561de6d69e493f = this.glyphs.get(arg0_m13561de6d69e493f);
      return local2_1_m13561de6d69e493f != null ? this.getOrLoadGlyphInfo(arg0_m13561de6d69e493f, local2_1_m13561de6d69e493f) : null;
   }

   FT_Face validateFontOpen() {
      if (this.fontMemory != null && this.face != null) {
         return this.face;
      } else {
         throw new IllegalStateException("Provider already closed");
      }
   }

   @Override
   public void close() {
      if (this.face != null) {
         synchronized (FreeTypeUtil.LIBRARY_LOCK) {
            FreeTypeUtil.checkError(FreeType.FT_Done_Face(this.face), "Deleting face");
         }

         this.face = null;
      }

      MemoryUtil.memFree(this.fontMemory);
      this.fontMemory = null;
   }

   private GlyphInfo loadGlyph(int arg0_m6e5f886692f644ec, FT_Face arg1_m6e5f886692f644ec, int arg2_m6e5f886692f644ec) {
      int local4_1_m6e5f886692f644ec = FreeType.FT_Load_Glyph(arg1_m6e5f886692f644ec, arg2_m6e5f886692f644ec, 4194312);
      if (local4_1_m6e5f886692f644ec != 0) {
         FreeTypeUtil.assertError(local4_1_m6e5f886692f644ec, String.format(Locale.ROOT, "Loading glyph U+%06X", arg0_m6e5f886692f644ec));
      }

      FT_GlyphSlot local5_3_m6e5f886692f644ec = arg1_m6e5f886692f644ec.glyph();
      if (local5_3_m6e5f886692f644ec == null) {
         throw new NullPointerException(String.format(Locale.ROOT, "Glyph U+%06X not initialized", arg0_m6e5f886692f644ec));
      }

      float local6_5_m6e5f886692f644ec = FreeTypeUtil.x(local5_3_m6e5f886692f644ec.advance());
      FT_Bitmap local7_6_m6e5f886692f644ec = local5_3_m6e5f886692f644ec.bitmap();
      int local8_7_m6e5f886692f644ec = local5_3_m6e5f886692f644ec.bitmap_left();
      int local9_8_m6e5f886692f644ec = local5_3_m6e5f886692f644ec.bitmap_top();
      int local10_9_m6e5f886692f644ec = local7_6_m6e5f886692f644ec.width();
      int local11_10_m6e5f886692f644ec = local7_6_m6e5f886692f644ec.rows();
      return local10_9_m6e5f886692f644ec > 0 && local11_10_m6e5f886692f644ec > 0
         ? new TrueTypeGlyphProvider.Glyph(
            local8_7_m6e5f886692f644ec,
            local9_8_m6e5f886692f644ec,
            local10_9_m6e5f886692f644ec,
            local11_10_m6e5f886692f644ec,
            local6_5_m6e5f886692f644ec,
            arg2_m6e5f886692f644ec
         )
         : (GlyphInfo.SpaceGlyphInfo)(() -> local6_5_m6e5f886692f644ec / this.oversample);
   }

   private GlyphInfo getOrLoadGlyphInfo(int arg0_m1e85fdd0f256cef9, TrueTypeGlyphProvider.GlyphEntry arg1_m1e85fdd0f256cef9) {
      GlyphInfo local3_1_m1e85fdd0f256cef9 = arg1_m1e85fdd0f256cef9.glyph;
      if (local3_1_m1e85fdd0f256cef9 == null) {
         FT_Face local4_2_m1e85fdd0f256cef9 = this.validateFontOpen();
         synchronized (local4_2_m1e85fdd0f256cef9) {
            local3_1_m1e85fdd0f256cef9 = arg1_m1e85fdd0f256cef9.glyph;
            if (local3_1_m1e85fdd0f256cef9 == null) {
               local3_1_m1e85fdd0f256cef9 = this.loadGlyph(arg0_m1e85fdd0f256cef9, local4_2_m1e85fdd0f256cef9, arg1_m1e85fdd0f256cef9.index);
               arg1_m1e85fdd0f256cef9.glyph = local3_1_m1e85fdd0f256cef9;
            }
         }
      }

      return local3_1_m1e85fdd0f256cef9;
   }

   public TrueTypeGlyphProvider(
      ByteBuffer arg0_m4cef7de89a4dbd0e,
      FT_Face arg1_m4cef7de89a4dbd0e,
      float arg2_m4cef7de89a4dbd0e,
      float arg3_m4cef7de89a4dbd0e,
      float arg4_m4cef7de89a4dbd0e,
      float arg5_m4cef7de89a4dbd0e,
      String arg6_m4cef7de89a4dbd0e
   ) {
      this.fontMemory = arg0_m4cef7de89a4dbd0e;
      this.face = arg1_m4cef7de89a4dbd0e;
      this.oversample = arg3_m4cef7de89a4dbd0e;
      IntSet local8_1_m4cef7de89a4dbd0e = new IntArraySet();
      arg6_m4cef7de89a4dbd0e.codePoints().forEach(local8_1_m4cef7de89a4dbd0e::add);
      int local9_2_m4cef7de89a4dbd0e = Math.round(arg2_m4cef7de89a4dbd0e * arg3_m4cef7de89a4dbd0e);
      FreeType.FT_Set_Pixel_Sizes(arg1_m4cef7de89a4dbd0e, local9_2_m4cef7de89a4dbd0e, local9_2_m4cef7de89a4dbd0e);
      float local10_3_m4cef7de89a4dbd0e = arg4_m4cef7de89a4dbd0e * arg3_m4cef7de89a4dbd0e;
      float local11_4_m4cef7de89a4dbd0e = -arg5_m4cef7de89a4dbd0e * arg3_m4cef7de89a4dbd0e;

      try (MemoryStack local12_5_m4cef7de89a4dbd0e = MemoryStack.stackPush()) {
         FT_Vector local13_6_m4cef7de89a4dbd0e = FreeTypeUtil.setVector(
            FT_Vector.malloc(local12_5_m4cef7de89a4dbd0e), local10_3_m4cef7de89a4dbd0e, local11_4_m4cef7de89a4dbd0e
         );
         FreeType.FT_Set_Transform(arg1_m4cef7de89a4dbd0e, null, local13_6_m4cef7de89a4dbd0e);
         IntBuffer local14_7_m4cef7de89a4dbd0e = local12_5_m4cef7de89a4dbd0e.mallocInt(1);
         int local15_8_m4cef7de89a4dbd0e = (int)FreeType.FT_Get_First_Char(arg1_m4cef7de89a4dbd0e, local14_7_m4cef7de89a4dbd0e);

         while (true) {
            int local16_9_m4cef7de89a4dbd0e = local14_7_m4cef7de89a4dbd0e.get(0);
            if (local16_9_m4cef7de89a4dbd0e == 0) {
               return;
            }

            if (!local8_1_m4cef7de89a4dbd0e.contains(local15_8_m4cef7de89a4dbd0e)) {
               this.glyphs.put(local15_8_m4cef7de89a4dbd0e, new TrueTypeGlyphProvider.GlyphEntry(local16_9_m4cef7de89a4dbd0e));
            }

            local15_8_m4cef7de89a4dbd0e = (int)FreeType.FT_Get_Next_Char(arg1_m4cef7de89a4dbd0e, local15_8_m4cef7de89a4dbd0e, local14_7_m4cef7de89a4dbd0e);
         }
      }
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return this.glyphs.keySet();
   }

   @OnlyIn(Dist.CLIENT)
   class Glyph implements GlyphInfo {
      final int width;
      final int height;
      final float bearingX;
      final float bearingY;
      private final float advance;
      final int index;

      Glyph(
         float arg1_m1dcf3b42e038da38,
         float arg2_m1dcf3b42e038da38,
         int arg3_m1dcf3b42e038da38,
         int arg4_m1dcf3b42e038da38,
         float arg5_m1dcf3b42e038da38,
         int arg6_m1dcf3b42e038da38
      ) {
         this.width = arg3_m1dcf3b42e038da38;
         this.height = arg4_m1dcf3b42e038da38;
         this.advance = arg5_m1dcf3b42e038da38 / TrueTypeGlyphProvider.this.oversample;
         this.bearingX = arg1_m1dcf3b42e038da38 / TrueTypeGlyphProvider.this.oversample;
         this.bearingY = arg2_m1dcf3b42e038da38 / TrueTypeGlyphProvider.this.oversample;
         this.index = arg6_m1dcf3b42e038da38;
      }

      @Override
      public float getAdvance() {
         return this.advance;
      }

      @Override
      public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> arg0_mcb5dcb70bb4a704e) {
         return arg0_mcb5dcb70bb4a704e.apply(
            new SheetGlyphInfo() {
               @Override
               public int getPixelHeight() {
                  return Glyph.this.height;
               }

               @Override
               public float getBearingLeft() {
                  return Glyph.this.bearingX;
               }

               @Override
               public int getPixelWidth() {
                  return Glyph.this.width;
               }

               @Override
               public float getOversample() {
                  return TrueTypeGlyphProvider.this.oversample;
               }

               @Override
               public float getBearingTop() {
                  return Glyph.this.bearingY;
               }

               @Override
               public boolean isColored() {
                  return false;
               }

               @Override
               public void upload(int arg0_mfe633f73c532d836, int arg1_mfe633f73c532d836) {
                  FT_Face local3_1_mfe633f73c532d836 = TrueTypeGlyphProvider.this.validateFontOpen();
                  NativeImage local4_2_mfe633f73c532d836 = new NativeImage(NativeImage.Format.LUMINANCE, Glyph.this.width, Glyph.this.height, false);
                  if (local4_2_mfe633f73c532d836.copyFromFont(local3_1_mfe633f73c532d836, Glyph.this.index)) {
                     local4_2_mfe633f73c532d836.upload(
                        0, arg0_mfe633f73c532d836, arg1_mfe633f73c532d836, 0, 0, Glyph.this.width, Glyph.this.height, true
                     );
                  } else {
                     local4_2_mfe633f73c532d836.close();
                  }
               }
            }
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   static class GlyphEntry {
      final int index;
      @Nullable
      volatile GlyphInfo glyph;

      GlyphEntry(int arg0_m03c922c4c18ec6af) {
         this.index = arg0_m03c922c4c18ec6af;
      }
   }
}

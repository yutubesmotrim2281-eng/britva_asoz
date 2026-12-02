package net.minecraft.client.gui.font.providers;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class BitmapProvider implements GlyphProvider {
   static final Logger LOGGER = LogUtils.getLogger();
   private final NativeImage image;
   private final CodepointMap<BitmapProvider.Glyph> glyphs;

   @Override
   public void close() {
      this.image.close();
   }

   @Nullable
   @Override
   public GlyphInfo getGlyph(int arg0_mb0de7c3b94ca0491) {
      return this.glyphs.get(arg0_mb0de7c3b94ca0491);
   }

   @Override
   public IntSet getSupportedGlyphs() {
      return IntSets.unmodifiable(this.glyphs.keySet());
   }

   BitmapProvider(NativeImage arg0_m9f23a8789406fb74, CodepointMap<BitmapProvider.Glyph> arg1_m9f23a8789406fb74) {
      this.image = arg0_m9f23a8789406fb74;
      this.glyphs = arg1_m9f23a8789406fb74;
   }

   @OnlyIn(Dist.CLIENT)
   public record Definition(ResourceLocation file, int height, int ascent, int[][] codepointGrid) implements GlyphProviderDefinition {
      private static final Codec<int[][]> CODEPOINT_GRID_CODEC = Codec.STRING.listOf().xmap(arg0_mdd1c6bcb78b5c60a -> {
         int local1_1_mdd1c6bcb78b5c60a = arg0_mdd1c6bcb78b5c60a.size();
         int[][] local2_2_mdd1c6bcb78b5c60a = new int[local1_1_mdd1c6bcb78b5c60a][];

         for (int local3_3_mdd1c6bcb78b5c60a = 0; local3_3_mdd1c6bcb78b5c60a < local1_1_mdd1c6bcb78b5c60a; local3_3_mdd1c6bcb78b5c60a++) {
            local2_2_mdd1c6bcb78b5c60a[local3_3_mdd1c6bcb78b5c60a] = arg0_mdd1c6bcb78b5c60a.get(local3_3_mdd1c6bcb78b5c60a).codePoints().toArray();
         }

         return local2_2_mdd1c6bcb78b5c60a;
      }, arg0_m394ed99f85d16784 -> {
         List<String> local1_1_m394ed99f85d16784 = new ArrayList<>(arg0_m394ed99f85d16784.length);

         for (int[] local5_3_m394ed99f85d16784 : arg0_m394ed99f85d16784) {
            local1_1_m394ed99f85d16784.add(new String(local5_3_m394ed99f85d16784, 0, local5_3_m394ed99f85d16784.length));
         }

         return local1_1_m394ed99f85d16784;
      }).validate(BitmapProvider.Definition::validateDimensions);
      public static final MapCodec<BitmapProvider.Definition> CODEC = RecordCodecBuilder.<BitmapProvider.Definition>mapCodec(
            arg0_m3f4476dbab2e1f7d -> arg0_m3f4476dbab2e1f7d.group(
                  ResourceLocation.CODEC.fieldOf("file").forGetter(BitmapProvider.Definition::file),
                  Codec.INT.optionalFieldOf("height", 8).forGetter(BitmapProvider.Definition::height),
                  Codec.INT.fieldOf("ascent").forGetter(BitmapProvider.Definition::ascent),
                  CODEPOINT_GRID_CODEC.fieldOf("chars").forGetter(BitmapProvider.Definition::codepointGrid)
               )
               .apply(arg0_m3f4476dbab2e1f7d, BitmapProvider.Definition::new)
         )
         .validate(BitmapProvider.Definition::validate);

      @Override
      public Either<GlyphProviderDefinition.Loader, GlyphProviderDefinition.Reference> unpack() {
         return Either.left(this::load);
      }

      @Override
      public GlyphProviderType type() {
         return GlyphProviderType.BITMAP;
      }

      private GlyphProvider load(ResourceManager arg0_mf4cf496f49f0ea78) throws IOException {
         ResourceLocation local2_1_mf4cf496f49f0ea78 = this.file.withPrefix("textures/");

         try (InputStream local4_2_mf4cf496f49f0ea78 = arg0_mf4cf496f49f0ea78.open(local2_1_mf4cf496f49f0ea78)) {
            NativeImage local5_3_mf4cf496f49f0ea78 = NativeImage.read(NativeImage.Format.RGBA, local4_2_mf4cf496f49f0ea78);
            int local6_4_mf4cf496f49f0ea78 = local5_3_mf4cf496f49f0ea78.getWidth();
            int local7_5_mf4cf496f49f0ea78 = local5_3_mf4cf496f49f0ea78.getHeight();
            int local8_6_mf4cf496f49f0ea78 = local6_4_mf4cf496f49f0ea78 / this.codepointGrid[0].length;
            int local9_7_mf4cf496f49f0ea78 = local7_5_mf4cf496f49f0ea78 / this.codepointGrid.length;
            float local10_8_mf4cf496f49f0ea78 = (float)this.height / local9_7_mf4cf496f49f0ea78;
            CodepointMap<BitmapProvider.Glyph> local11_9_mf4cf496f49f0ea78 = new CodepointMap<>(BitmapProvider.Glyph[]::new, BitmapProvider.Glyph[][]::new);

            for (int local12_10_mf4cf496f49f0ea78 = 0; local12_10_mf4cf496f49f0ea78 < this.codepointGrid.length; local12_10_mf4cf496f49f0ea78++) {
               int local13_11_mf4cf496f49f0ea78 = 0;

               for (int local17_13_mf4cf496f49f0ea78 : this.codepointGrid[local12_10_mf4cf496f49f0ea78]) {
                  int local18_14_mf4cf496f49f0ea78 = local13_11_mf4cf496f49f0ea78++;
                  if (local17_13_mf4cf496f49f0ea78 != 0) {
                     int local19_15_mf4cf496f49f0ea78 = this.getActualGlyphWidth(
                        local5_3_mf4cf496f49f0ea78,
                        local8_6_mf4cf496f49f0ea78,
                        local9_7_mf4cf496f49f0ea78,
                        local18_14_mf4cf496f49f0ea78,
                        local12_10_mf4cf496f49f0ea78
                     );
                     BitmapProvider.Glyph local20_16_mf4cf496f49f0ea78 = local11_9_mf4cf496f49f0ea78.put(
                        local17_13_mf4cf496f49f0ea78,
                        new BitmapProvider.Glyph(
                           local10_8_mf4cf496f49f0ea78,
                           local5_3_mf4cf496f49f0ea78,
                           local18_14_mf4cf496f49f0ea78 * local8_6_mf4cf496f49f0ea78,
                           local12_10_mf4cf496f49f0ea78 * local9_7_mf4cf496f49f0ea78,
                           local8_6_mf4cf496f49f0ea78,
                           local9_7_mf4cf496f49f0ea78,
                           (int)(0.5 + local19_15_mf4cf496f49f0ea78 * local10_8_mf4cf496f49f0ea78) + 1,
                           this.ascent
                        )
                     );
                     if (local20_16_mf4cf496f49f0ea78 != null) {
                        BitmapProvider.LOGGER
                           .warn("Codepoint '{}' declared multiple times in {}", Integer.toHexString(local17_13_mf4cf496f49f0ea78), local2_1_mf4cf496f49f0ea78);
                     }
                  }
               }
            }

            return new BitmapProvider(local5_3_mf4cf496f49f0ea78, local11_9_mf4cf496f49f0ea78);
         }
      }

      private int getActualGlyphWidth(
         NativeImage arg0_m915fb769a1e4e69a, int arg1_m915fb769a1e4e69a, int arg2_m915fb769a1e4e69a, int arg3_m915fb769a1e4e69a, int arg4_m915fb769a1e4e69a
      ) {
         int local6_1_m915fb769a1e4e69a;
         for (local6_1_m915fb769a1e4e69a = arg1_m915fb769a1e4e69a - 1; local6_1_m915fb769a1e4e69a >= 0; local6_1_m915fb769a1e4e69a--) {
            int local7_2_m915fb769a1e4e69a = arg3_m915fb769a1e4e69a * arg1_m915fb769a1e4e69a + local6_1_m915fb769a1e4e69a;

            for (int local8_3_m915fb769a1e4e69a = 0; local8_3_m915fb769a1e4e69a < arg2_m915fb769a1e4e69a; local8_3_m915fb769a1e4e69a++) {
               int local9_4_m915fb769a1e4e69a = arg4_m915fb769a1e4e69a * arg2_m915fb769a1e4e69a + local8_3_m915fb769a1e4e69a;
               if (arg0_m915fb769a1e4e69a.getLuminanceOrAlpha(local7_2_m915fb769a1e4e69a, local9_4_m915fb769a1e4e69a) != 0) {
                  return local6_1_m915fb769a1e4e69a + 1;
               }
            }
         }

         return local6_1_m915fb769a1e4e69a + 1;
      }

      private static DataResult<int[][]> validateDimensions(int[][] arg0_m8a627cfd544625f0) {
         int local1_1_m8a627cfd544625f0 = arg0_m8a627cfd544625f0.length;
         if (local1_1_m8a627cfd544625f0 == 0) {
            return DataResult.error(() -> "Expected to find data in codepoint grid");
         }

         int[] local2_3_m8a627cfd544625f0 = arg0_m8a627cfd544625f0[0];
         int local3_4_m8a627cfd544625f0 = local2_3_m8a627cfd544625f0.length;
         if (local3_4_m8a627cfd544625f0 == 0) {
            return DataResult.error(() -> "Expected to find data in codepoint grid");
         }

         for (int local4_6_m8a627cfd544625f0 = 1; local4_6_m8a627cfd544625f0 < local1_1_m8a627cfd544625f0; local4_6_m8a627cfd544625f0++) {
            int[] local5_7_m8a627cfd544625f0 = arg0_m8a627cfd544625f0[local4_6_m8a627cfd544625f0];
            if (local5_7_m8a627cfd544625f0.length != local3_4_m8a627cfd544625f0) {
               return DataResult.error(
                  () -> "Lines in codepoint grid have to be the same length (found: "
                     + local5_7_m8a627cfd544625f0.length
                     + " codepoints, expected: "
                     + local3_4_m8a627cfd544625f0
                     + "), pad with \\u0000"
               );
            }
         }

         return DataResult.success(arg0_m8a627cfd544625f0);
      }

      private static DataResult<BitmapProvider.Definition> validate(BitmapProvider.Definition arg0_m0215befc9fcc700d) {
         return arg0_m0215befc9fcc700d.ascent > arg0_m0215befc9fcc700d.height
            ? DataResult.error(() -> "Ascent " + arg0_m0215befc9fcc700d.ascent + " higher than height " + arg0_m0215befc9fcc700d.height)
            : DataResult.success(arg0_m0215befc9fcc700d);
      }
   }

   @OnlyIn(Dist.CLIENT)
   record Glyph(float scale, NativeImage image, int offsetX, int offsetY, int width, int height, int advance, int ascent) implements GlyphInfo {
      @Override
      public float getAdvance() {
         return this.advance;
      }

      @Override
      public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> arg0_m6d8f44e67e991f0e) {
         return arg0_m6d8f44e67e991f0e.apply(
            new SheetGlyphInfo() {
               @Override
               public int getPixelHeight() {
                  return Glyph.this.height;
               }

               @Override
               public int getPixelWidth() {
                  return Glyph.this.width;
               }

               @Override
               public void upload(int arg0_md94616595634c13d, int arg1_md94616595634c13d) {
                  Glyph.this.image
                     .upload(
                        0, arg0_md94616595634c13d, arg1_md94616595634c13d, Glyph.this.offsetX, Glyph.this.offsetY, Glyph.this.width, Glyph.this.height, false
                     );
               }

               @Override
               public float getBearingTop() {
                  return Glyph.this.ascent;
               }

               @Override
               public float getOversample() {
                  return 1.0F / Glyph.this.scale;
               }

               @Override
               public boolean isColored() {
                  return Glyph.this.image.format().components() > 1;
               }
            }
         );
      }
   }
}

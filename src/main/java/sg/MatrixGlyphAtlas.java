package sg;

import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import net.minecraft.client.renderer.texture.DynamicTexture;

public final class MatrixGlyphAtlas {
   private static final int яI = 65382;
   private static final int яК = 65437;
   private static final int я4 = 56;
   private static final float ет = 30.0F;
   private static final int яц = 6;
   private static final float е7 = 0.55F;
   private static final int яа = 66;
   private static final int яо = 9;
   private static final int яе = 27;
   private static final String[] FONT_CANDIDATES = new String[]{
      sg.MatrixGlyphAtlas.MS_GOTHIC_FONT, sg.MatrixGlyphAtlas.YU_GOTHIC_FONT, sg.MatrixGlyphAtlas.MEIRYO_FONT, sg.MatrixGlyphAtlas.NOTO_SANS_JP_FONT, sg.MatrixGlyphAtlas.MS_MINCHO_FONT, sg.MatrixGlyphAtlas.MONOSPACED_FONT
   };
   private static sg.MatrixGlyphAtlas instance;
   private DynamicTexture texture;
   private int glyphCount;
   private int gridSize;
   private float uvCellSize;
   private float uvInset;
   private int maxGlyphPixels = 56;
   private static final String ATLAS_RESOURCE = "image/matrix_atlas.png";
   private static final float PACKAGED_UV_INSET_PIXELS = 0.5F;
   private static final float GENERATED_UV_INSET_PIXELS = 0.5F;
   private static final float GLOW_ALPHA_FACTOR = 0.55F;
   private static final int WHITE_RGB = 16777215;
   private static final int FONT_TEST_FIRST_KATAKANA = 65382;
   private static final int FONT_TEST_LAST_KATAKANA = 65437;
   private static final String FALLBACK_FONT = "Monospaced";
   private static final int FIRST_KATAKANA = 65382;
   private static final int LAST_KATAKANA = 65437;
   private static final float CELL_SIZE_PIXELS = 56.0F;
   private static final String MS_GOTHIC_FONT = "MS Gothic";
   private static final String YU_GOTHIC_FONT = "Yu Gothic";
   private static final String MEIRYO_FONT = "Meiryo";
   private static final String NOTO_SANS_JP_FONT = "Noto Sans JP";
   private static final String MS_MINCHO_FONT = "MS Mincho";
   private static final String MONOSPACED_FONT = "Monospaced";

   public int getTextureId() {
      return this.texture == null ? -1 : this.texture.getId();
   }

   public float scaleToGlyphSize(float size) {
      return size * CELL_SIZE_PIXELS / this.maxGlyphPixels / 2.0F;
   }

   private static char[] collectGlyphs(Font font) {
      StringBuilder glyphs = new StringBuilder();

      for (int codePoint = FIRST_KATAKANA; codePoint <= LAST_KATAKANA; codePoint++) {
         if (font.canDisplay((char)codePoint)) {
            glyphs.append((char)codePoint);
         }
      }

      for (char digit = '0'; digit <= '9'; digit++) {
         if (font.canDisplay(digit)) {
            glyphs.append(digit);
         }
      }

      if (glyphs.length() < 12) {
         glyphs.setLength(0);

         for (char digit = '0'; digit <= '9'; digit++) {
            glyphs.append(digit);
         }

         for (char letter = 'A'; letter <= 'Z'; letter++) {
            glyphs.append(letter);
         }
      }

      char[] characters = new char[glyphs.length()];
      glyphs.getChars(0, glyphs.length(), characters, 0);
      return characters;
   }

   private static Font selectFont() {
      for (String fontName : FONT_CANDIDATES) {
         Font font = new Font(fontName, 0, 30);
         if (font.canDisplay((char)FONT_TEST_FIRST_KATAKANA) && font.canDisplay((char)FONT_TEST_LAST_KATAKANA)) {
            return font;
         }
      }

      return new Font(FALLBACK_FONT, 0, 30);
   }

   public float getV0(int glyphIndex) {
      return glyphIndex / this.gridSize * this.uvCellSize + this.uvInset;
   }

   public static sg.MatrixGlyphAtlas getExistingInstance() {
      return instance;
   }

   public int getGlyphCount() {
      return this.glyphCount;
   }

   private static byte[] blurCells(byte[] alpha, int atlasSize) {
      int gridSize = atlasSize / 56;
      byte[] horizontalBlur = new byte[alpha.length];
      byte[] verticalBlur = new byte[alpha.length];
      int kernelWidth = 13;

      for (int cellRow = 0; cellRow < gridSize; cellRow++) {
         for (int cellColumn = 0; cellColumn < gridSize; cellColumn++) {
            int cellX = cellColumn * 56;
            int cellY = cellRow * 56;

            for (int pixelY = 0; pixelY < 56; pixelY++) {
               for (int pixelX = 0; pixelX < 56; pixelX++) {
                  int alphaSum = 0;

                  for (int kernelOffset = -6; kernelOffset <= 6; kernelOffset++) {
                     int sampleX = Math.min(55, Math.max(0, pixelX + kernelOffset));
                     alphaSum += alpha[(cellY + pixelY) * atlasSize
                           + cellX
                           + sampleX]
                        & 255;
                  }

                  horizontalBlur[(cellY + pixelY) * atlasSize
                     + cellX
                     + pixelX] = (byte)(alphaSum / kernelWidth);
               }
            }

            for (int pixelY = 0; pixelY < 56; pixelY++) {
               for (int pixelX = 0; pixelX < 56; pixelX++) {
                  int alphaSum = 0;

                  for (int kernelOffset = -6; kernelOffset <= 6; kernelOffset++) {
                     int sampleY = Math.min(55, Math.max(0, pixelY + kernelOffset));
                     alphaSum += horizontalBlur[(cellY + sampleY)
                              * atlasSize
                           + cellX
                           + pixelX]
                        & 255;
                  }

                  verticalBlur[(cellY + pixelY) * atlasSize
                     + cellX
                     + pixelX] = (byte)(alphaSum / kernelWidth);
               }
            }
         }
      }

      return verticalBlur;
   }

   public float getU0(int glyphIndex) {
      return glyphIndex % this.gridSize * this.uvCellSize + this.uvInset;
   }

   private MatrixGlyphAtlas() {
      if (!this.loadPackagedAtlas()) {
         try {
            this.buildAtlas();
         } catch (Throwable failure) {
            System.err.println("MatrixFont: не смог построить атлас -> " + failure);
            this.glyphCount = 0;
         }
      }
   }

   public float getV1(int glyphIndex) {
      return (glyphIndex / this.gridSize + 1) * this.uvCellSize - this.uvInset;
   }

   public static sg.MatrixGlyphAtlas getInstance() {
      if (instance == null) {
         instance = new sg.MatrixGlyphAtlas();
      }

      return instance;
   }

   public float getU1(int glyphIndex) {
      return (glyphIndex % this.gridSize + 1) * this.uvCellSize - this.uvInset;
   }

   private boolean loadPackagedAtlas() {
      DynamicTexture packagedTexture = sg.ClientTextureCache.get(ATLAS_RESOURCE);
      if (packagedTexture == null) {
         return false;
      }

      this.texture = packagedTexture;
      this.glyphCount = 66;
      this.gridSize = 9;
      this.maxGlyphPixels = 27;
      this.uvCellSize = 1.0F / this.gridSize;
      this.uvInset = PACKAGED_UV_INSET_PIXELS / (this.gridSize * 56);
      return true;
   }

   private void buildAtlas() {
      Font font = selectFont();
      char[] characters = collectGlyphs(font);
      this.glyphCount = characters.length;
      if (this.glyphCount != 0) {
         this.gridSize = (int)Math.ceil(Math.sqrt(this.glyphCount));
         int atlasSize = this.gridSize * 56;
         this.uvCellSize = 1.0F / this.gridSize;
         this.uvInset = GENERATED_UV_INSET_PIXELS / atlasSize;
         BufferedImage image = new BufferedImage(atlasSize, atlasSize, 2);
         Graphics2D graphics = image.createGraphics();
         graphics.setFont(font);
         graphics.setColor(Color.WHITE);
         graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
         FontRenderContext fontContext = graphics.getFontRenderContext();
         this.maxGlyphPixels = 1;

         for (int glyphIndex = 0; glyphIndex < this.glyphCount; glyphIndex++) {
            String character = String.valueOf(characters[glyphIndex]);
            GlyphVector glyph = font.createGlyphVector(fontContext, character);
            Rectangle bounds = glyph.getPixelBounds(fontContext, 0.0F, 0.0F);
            this.maxGlyphPixels = Math.max(this.maxGlyphPixels, Math.max(bounds.width, bounds.height));
            int cellX = glyphIndex % this.gridSize * 56;
            int cellY = glyphIndex / this.gridSize * 56;
            float textX = cellX
               + (56 - bounds.width) / 2.0F
               - bounds.x;
            float textY = cellY
               + (56 - bounds.height) / 2.0F
               - bounds.y;
            graphics.drawString(character, textX, textY);
         }

         graphics.dispose();
         byte[] alpha = new byte[atlasSize * atlasSize];

         for (int pixelY = 0; pixelY < atlasSize; pixelY++) {
            for (int pixelX = 0; pixelX < atlasSize; pixelX++) {
               alpha[pixelY * atlasSize + pixelX] = (byte)(
                  image.getRGB(pixelX, pixelY) >>> 24
               );
            }
         }

         byte[] blurredAlpha = blurCells(alpha, atlasSize);
         NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, atlasSize, atlasSize, false);

         for (int pixelY = 0; pixelY < atlasSize; pixelY++) {
            for (int pixelX = 0; pixelX < atlasSize; pixelX++) {
               int glyphAlpha = alpha[pixelY * atlasSize
                     + pixelX]
                  & 255;
               int glowAlpha = blurredAlpha[pixelY * atlasSize
                     + pixelX]
                  & 255;
               int combinedAlpha = Math.min(255, glyphAlpha + Math.round(glowAlpha * GLOW_ALPHA_FACTOR));
               nativeImage.setPixel(pixelX, pixelY, combinedAlpha << 24 | WHITE_RGB);
            }
         }

         this.texture = new DynamicTexture(nativeImage);
         this.texture.setFilter(true, false);
      }
   }

   public boolean isReady() {
      return this.glyphCount > 0 && this.texture != null;
   }
}

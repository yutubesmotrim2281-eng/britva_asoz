package britva.client.render.font;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import sg.ShaderRenderers;
import sg.AwtGlyphAtlas;
import sg.ShaderQuadRenderer;
import britva.client.render.font.FontPrewarmService;
import sg.TextureAlphaMaterial;

public class FontRenderer {
   private final sg.AwtGlyphAtlas glyphAtlas;
   private DynamicTexture texture;
   private final float atlasScale;
   private float capOffsetY;
   private float capHeight;
   private static final float UNINITIALIZED_CAP_OFFSET_Y = -1.0F;
   private static final float UNINITIALIZED_CAP_HEIGHT = -1.0F;
   private static final String LEADING_SPACE = " ";
   private static final float INITIAL_MIN_GLYPH_Y = Float.MAX_VALUE;
   private static final float INITIAL_MIN_GLYPH_Y_SENTINEL = Float.MAX_VALUE;
   private static final int OPAQUE_ALPHA_MASK = -16777216;
   private static final int LEGACY_DARK_GREEN = 43520;
   private static final int LEGACY_DARK_AQUA = 43690;
   private static final int LEGACY_DARK_RED = 11141120;
   private static final int LEGACY_DARK_PURPLE = 11141290;
   private static final int LEGACY_GOLD = 16755200;
   private static final int LEGACY_GRAY = 11184810;
   private static final int LEGACY_DARK_GRAY = 5592405;
   private static final int LEGACY_BLUE = 5592575;
   private static final int LEGACY_GREEN = 5635925;
   private static final int LEGACY_AQUA = 5636095;
   private static final int LEGACY_RED = 16733525;
   private static final int LEGACY_LIGHT_PURPLE = 16733695;
   private static final int LEGACY_YELLOW = 16777045;
   private static final int LEGACY_WHITE = 16777215;
   private static final String LEGACY_FORMAT_CODES = "0123456789abcdefklmnor";

   private void flushRun(StringBuilder textBuffer, Style style, List<FontRenderer.Run> runs) {
      if (textBuffer.length() != 0) {
         runs.add(new FontRenderer.Run(textBuffer.toString(), style));
         textBuffer.setLength(0);
      }
   }

   private void createTexture(NativeImage image) {
      this.texture = new DynamicTexture(image);
      if (RenderSystem.isOnRenderThreadOrInit()) {
         this.texture.setFilter(true, false);
      } else {
         RenderSystem.recordRenderCall(() -> this.texture.setFilter(true, false));
      }
   }

   public float visualHeight(String text) {
      return this.visualBottom(text) - this.visualTop(text);
   }

   private float measureStyledWidth(String text, Style style) {
      if (text != null && !text.isEmpty()) {
         List<FontRenderer.Run> runs = new ArrayList<>();
         this.parseStyledRuns(text, style, runs);
         float width = 0.0F;

         for (FontRenderer.Run run : runs) {
            width += this.stringWidth(run.text());
         }

         return width;
      } else {
         return 0.0F;
      }
   }

   private static float windowScaleY() {
      Window window = Minecraft.getInstance().getWindow();
      int guiHeight = window.getGuiScaledHeight();
      return guiHeight <= 0 ? 1.0F : (float)window.getHeight() / guiHeight;
   }

   static NativeImage createAtlasImage(sg.AwtGlyphAtlas glyphAtlas) {
      int width = glyphAtlas.getWidth();
      int height = glyphAtlas.getHeight();
      NativeImage image = new NativeImage(NativeImage.Format.RGBA, width, height, false);
      int[] argbPixels = glyphAtlas.getPixels();

      for (int y = 0; y < height; y++) {
         int rowOffset = y * width;

         for (int x = 0; x < width; x++) {
            image.setPixel(
               x, y, argbToAbgr(argbPixels[rowOffset + x])
            );
         }
      }

      glyphAtlas.releasePixels();
      return image;
   }

   private static float rasterScaleY() {
      return Math.max(2.0F, windowScaleY());
   }

   private int emitTextRun(
      sg.ShaderQuadRenderer.Quads quads,
      String text,
      int cursorPixelX,
      int baselinePixelY,
      float rasterScaleX,
      float rasterScaleY,
      int color,
      boolean bold
   ) {
      for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
         sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
         if (glyph != null) {
            this.emitGlyph(
               quads,
               glyph,
               cursorPixelX,
               baselinePixelY,
               rasterScaleX,
               rasterScaleY,
               color
            );
            if (bold) {
               this.emitGlyph(
                  quads,
                  glyph,
                  cursorPixelX + 1,
                  baselinePixelY,
                  rasterScaleX,
                  rasterScaleY,
                  color
               );
            }

            cursorPixelX += this.glyphAdvancePixels(glyph, rasterScaleX);
         }
      }

      return cursorPixelX;
   }

   public float componentWidth(Component component) {
      if (component == null) {
         return 0.0F;
      }

      float[] width = new float[]{0.0F};
      component.visit((style, text) -> {
         width[0] += this.measureStyledWidth(text, style);
         return Optional.empty();
      }, Style.EMPTY);
      return width[0];
   }

   private void emitComponent(
      sg.ShaderQuadRenderer.Quads quads,
      Component component,
      float x,
      float y,
      int color
   ) {
      if (component != null) {
         List<FontRenderer.Run> runs = new ArrayList<>();
         component.visit((style, text) -> {
            if (text != null && !text.isEmpty()) {
               this.parseStyledRuns(text, style, runs);
            }

            return Optional.empty();
         }, Style.EMPTY);
         if (!runs.isEmpty()) {
            float rasterScaleX = rasterScaleX();
            float rasterScaleY = rasterScaleY();
            int baselinePixelY = Math.round((y + this.glyphAtlas.getAscent() * this.atlasScale) * rasterScaleY);
            int cursorPixelX = Math.round(x * rasterScaleX);

            for (FontRenderer.Run run : runs) {
               cursorPixelX = this.emitTextRun(
                  quads,
                  run.text(),
                  cursorPixelX,
                  baselinePixelY,
                  rasterScaleX,
                  rasterScaleY,
                  this.resolveStyleColor(run.style(), color),
                  run.style().isBold()
               );
            }
         }
      }
   }

   private float centerTextY(float centerY) {
      this.ensureCapMetrics();
      return centerY - this.capOffsetY - this.capHeight / 2.0F;
   }

   public void drawComponent(Component component, float x, float y) {
      this.drawComponent(component, x, y, -1);
   }

   private float measureAdvanceWidth(String text) {
      if (text != null && !text.isEmpty()) {
         float rasterScaleX = rasterScaleX();
         int advancePixels = 0;

         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
            if (glyph != null) {
               advancePixels += this.glyphAdvancePixels(glyph, rasterScaleX);
            }
         }

         return advancePixels / rasterScaleX;
      } else {
         return 0.0F;
      }
   }

   public void drawStringCenteredBoth(String text, float centerX, float centerY, int color) {
      if (text != null && !text.isEmpty()) {
         float halfWidth = this.stringWidth(text) / 2.0F;
         this.drawString(text, centerX - halfWidth, this.centerTextY(centerY), color);
      }
   }

   public float widthWithLeadingSpace(String text) {
      if (text != null && !text.isEmpty()) {
         String trimmedText = text.trim();
         boolean hasLeadingSpace = text.startsWith(LEADING_SPACE);
         String measuredText = text;
         if (!hasLeadingSpace && !trimmedText.isEmpty()) {
            measuredText = " " + text;
         }

         return this.measureAdvanceWidth(measuredText);
      } else {
         return 0.0F;
      }
   }

   private static int argbToAbgr(int argb) {
      int alpha = argb >> 24 & 0xFF;
      int red = argb >> 16 & 0xFF;
      int green = argb >> 8 & 0xFF;
      int blue = argb & 0xFF;
      return alpha << 24 | blue << 16 | green << 8 | red;
   }

   private int glyphAdvancePixels(sg.AwtGlyphAtlas.Glyph glyph, float rasterScaleX) {
      return Math.max(1, Math.round(glyph.advance() * this.atlasScale * rasterScaleX));
   }

   private int resolveStyleColor(Style style, int color) {
      TextColor styleColor = style.getColor();
      return styleColor == null ? color : color & OPAQUE_ALPHA_MASK | styleColor.getValue();
   }

   public float visualRightEdge(String text) {
      if (text != null && !text.isEmpty()) {
         float advance = 0.0F;
         float rightEdge = 0.0F;

         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
            if (glyph != null) {
               rightEdge = advance + (glyph.offsetX() + glyph.width()) * this.atlasScale;
               advance += glyph.advance() * this.atlasScale;
            }
         }

         return rightEdge;
      } else {
         return 0.0F;
      }
   }

   public float visualTop(String text) {
      if (text != null && !text.isEmpty()) {
         float top = INITIAL_MIN_GLYPH_Y;

         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
            if (glyph != null && glyph.height() > 0) {
               top = Math.min(top, glyph.offsetY() * this.atlasScale);
            }
         }

         return top == INITIAL_MIN_GLYPH_Y_SENTINEL ? 0.0F : top;
      } else {
         return 0.0F;
      }
   }

   private boolean isLegacyFormatCode(char formatCode) {
      return LEGACY_FORMAT_CODES.indexOf(formatCode) >= 0;
   }

   private Integer parseSectionHexColor(String text, int startIndex) {
      if (startIndex + 12 > text.length()) {
         return null;
      }

      StringBuilder hexDigits = new StringBuilder(6);

      for (int digitIndex = 0; digitIndex < 6; digitIndex++) {
         int sectionIndex = startIndex + digitIndex * 2;
         if (text.charAt(sectionIndex) != 167 && text.charAt(sectionIndex) != '&') {
            return null;
         }

         int digit = Character.digit(text.charAt(sectionIndex + 1), 16);
         if (digit < 0) {
            return null;
         }

         hexDigits.append(text.charAt(sectionIndex + 1));
      }

      return Integer.parseInt(hexDigits.toString(), 16);
   }

   public void drawString(String text, float x, float y, int color) {
      if (text != null && !text.isEmpty() && this.texture != null) {
         float rasterScaleX = rasterScaleX();
         float rasterScaleY = rasterScaleY();
         int baselinePixelY = Math.round((y + this.glyphAtlas.getAscent() * this.atlasScale) * rasterScaleY);
         int initialCursorPixelX = Math.round(x * rasterScaleX);
         sg.ShaderRenderers.getInstance()
            .getTextureAlphaRenderer()
            .drawBatch(
               sg.TextureAlphaMaterial.INSTANCE,
               color,
               this.texture.getId(),
               quads -> {
                  int cursorPixelX = initialCursorPixelX;

                  for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
                     sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
                     if (glyph != null) {
                        this.emitGlyph(
                           quads,
                           glyph,
                           cursorPixelX,
                           baselinePixelY,
                           rasterScaleX,
                           rasterScaleY,
                           color
                        );
                        cursorPixelX += this.glyphAdvancePixels(glyph, rasterScaleX);
                     }
                  }
               }
            );
      }
   }

   public FontRenderer(String fontName, float fontSize, float rasterScale) {
      this.capOffsetY = UNINITIALIZED_CAP_OFFSET_Y;
      this.capHeight = UNINITIALIZED_CAP_HEIGHT;
      float effectiveRasterScale = rasterScale <= 0.0F ? 2.0F : rasterScale;
      this.atlasScale = 1.0F / effectiveRasterScale;
      FontPrewarmService.Prepared preparedFont = FontPrewarmService.takePrepared(fontName, fontSize, effectiveRasterScale);
      if (preparedFont != null) {
         this.glyphAtlas = preparedFont.glyph();
         this.createTexture(preparedFont.image());
      } else {
         this.glyphAtlas = createGlyphAtlas(fontName, fontSize, effectiveRasterScale);
         this.createTexture(createAtlasImage(this.glyphAtlas));
      }
   }

   public void drawStringVerticallyCentered(String text, float x, float centerY, int color) {
      if (text != null && !text.isEmpty()) {
         this.drawString(text, x, this.centerTextY(centerY), color);
      }
   }

   public void drawStringHorizontallyCentered(String text, float centerX, float y, int color) {
      if (text != null && !text.isEmpty()) {
         this.drawString(
            text,
            centerX - this.stringWidth(text) / 2.0F,
            y,
            color
         );
      }
   }

   private void ensureCapMetrics() {
      if (!(this.capHeight >= 0.0F)) {
         sg.AwtGlyphAtlas.Glyph capGlyph = this.glyphAtlas.getGlyph('Н');
         if (capGlyph == null || capGlyph.height() <= 0) {
            capGlyph = this.glyphAtlas.getGlyph('H');
         }

         if (capGlyph == null || capGlyph.height() <= 0) {
            capGlyph = this.glyphAtlas.getGlyph('A');
         }

         if (capGlyph != null && capGlyph.height() > 0) {
            this.capOffsetY = capGlyph.offsetY() * this.atlasScale;
            this.capHeight = capGlyph.height() * this.atlasScale;
         } else {
            this.capOffsetY = 0.0F;
            this.capHeight = this.fontHeight();
         }
      }
   }

   public float stringWidth(String text) {
      return this.measureAdvanceWidth(text);
   }

   public FontRenderer(String fontName, float fontSize) {
      this(fontName, fontSize, 2.0F);
   }

   public void drawComponent(Component component, float x, float y, int color) {
      if (component != null && this.texture != null) {
         List<FontRenderer.Run> runs = new ArrayList<>();
         component.visit((style, text) -> {
            if (text != null && !text.isEmpty()) {
               this.parseStyledRuns(text, style, runs);
            }

            return Optional.empty();
         }, Style.EMPTY);
         if (!runs.isEmpty()) {
            float rasterScaleX = rasterScaleX();
            float rasterScaleY = rasterScaleY();
            int baselinePixelY = Math.round((y + this.glyphAtlas.getAscent() * this.atlasScale) * rasterScaleY);
            int initialCursorPixelX = Math.round(x * rasterScaleX);
            sg.ShaderRenderers.getInstance()
               .getTextureAlphaRenderer()
               .drawBatch(
                  sg.TextureAlphaMaterial.INSTANCE,
                  -1,
                  this.texture.getId(),
                  quads -> {
                     int cursorPixelX = initialCursorPixelX;

                     for (FontRenderer.Run run : runs) {
                        int runColor = this.resolveStyleColor(run.style(), color);
                        cursorPixelX = this.emitTextRun(
                           quads,
                           run.text(),
                           cursorPixelX,
                           baselinePixelY,
                           rasterScaleX,
                           rasterScaleY,
                           runColor,
                           run.style().isBold()
                        );
                     }
                  }
               );
         }
      }
   }

   private Integer parseHexDigits(String text, int startIndex, int digitCount) {
      if (startIndex + digitCount > text.length()) {
         return null;
      }

      int value = 0;

      for (int digitIndex = 0; digitIndex < digitCount; digitIndex++) {
         int digit = Character.digit(text.charAt(startIndex + digitIndex), 16);
         if (digit < 0) {
            return null;
         }

         value = value << 4 | digit;
      }

      return value;
   }

   private Style applyLegacyStyle(Style currentStyle, char formatCode, Style baseStyle) {
      return switch (formatCode) {
         case '0' -> currentStyle.withColor(TextColor.fromRgb(0));
         case '1' -> currentStyle.withColor(TextColor.fromRgb(170));
         case '2' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_DARK_GREEN));
         case '3' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_DARK_AQUA));
         case '4' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_DARK_RED));
         case '5' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_DARK_PURPLE));
         case '6' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_GOLD));
         case '7' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_GRAY));
         case '8' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_DARK_GRAY));
         case '9' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_BLUE));
         default -> currentStyle;
         case 'a' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_GREEN));
         case 'b' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_AQUA));
         case 'c' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_RED));
         case 'd' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_LIGHT_PURPLE));
         case 'e' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_YELLOW));
         case 'f' -> currentStyle.withColor(TextColor.fromRgb(LEGACY_WHITE));
         case 'k' -> currentStyle.withObfuscated(true);
         case 'l' -> currentStyle.withBold(true);
         case 'm' -> currentStyle.withStrikethrough(true);
         case 'n' -> currentStyle.withUnderlined(true);
         case 'o' -> currentStyle.withItalic(true);
         case 'r' -> baseStyle == null ? Style.EMPTY : baseStyle;
      };
   }

   public float fontHeight() {
      return (this.glyphAtlas.getAscent() + this.glyphAtlas.getDescent()) * this.atlasScale;
   }

   static sg.AwtGlyphAtlas createGlyphAtlas(String fontName, float fontSize, float rasterScale) {
      return new sg.AwtGlyphAtlas(fontName, fontSize * rasterScale / 2.0F);
   }

   private void emitString(
      sg.ShaderQuadRenderer.Quads quads,
      String text,
      float x,
      float y,
      int color
   ) {
      if (text != null && !text.isEmpty()) {
         float rasterScaleX = rasterScaleX();
         float rasterScaleY = rasterScaleY();
         int baselinePixelY = Math.round((y + this.glyphAtlas.getAscent() * this.atlasScale) * rasterScaleY);
         int cursorPixelX = Math.round(x * rasterScaleX);

         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
            if (glyph != null) {
               this.emitGlyph(
                  quads,
                  glyph,
                  cursorPixelX,
                  baselinePixelY,
                  rasterScaleX,
                  rasterScaleY,
                  color
               );
               cursorPixelX += this.glyphAdvancePixels(glyph, rasterScaleX);
            }
         }
      }
   }

   private static float windowScaleX() {
      Window window = Minecraft.getInstance().getWindow();
      int guiWidth = window.getGuiScaledWidth();
      return guiWidth <= 0 ? 1.0F : (float)window.getWidth() / guiWidth;
   }

   public void drawBatch(Consumer<FontRenderer.Sink> drawCommands) {
      if (this.texture != null && drawCommands != null) {
         sg.ShaderRenderers.getInstance()
            .getTextureAlphaRenderer()
            .drawBatch(
               sg.TextureAlphaMaterial.INSTANCE,
               -1,
               this.texture.getId(),
               quads -> drawCommands.accept(
                  new FontRenderer.Sink() {
                     @Override
                     public void drawComponent(Component component, float x, float y, int color) {
                        FontRenderer.this.emitComponent(
                           quads, component, x, y, color
                        );
                     }

                     @Override
                     public void drawStringVerticallyCentered(String text, float x, float centerY, int color) {
                        FontRenderer.this.emitString(
                           quads,
                           text,
                           x,
                           FontRenderer.this.centerTextY(centerY),
                           color
                        );
                     }

                     @Override
                     public void drawComponentVerticallyCentered(
                        Component component, float x, float centerY, int color
                     ) {
                        FontRenderer.this.emitComponent(
                           quads,
                           component,
                           x,
                           FontRenderer.this.centerTextY(centerY),
                           color
                        );
                     }

                     @Override
                     public void drawString(String text, float x, float y, int color) {
                        FontRenderer.this.emitString(
                           quads, text, x, y, color
                        );
                     }
                  }
               )
            );
      }
   }

   public float fontSize() {
      return this.glyphAtlas.getFontSize() * 2.0F * this.atlasScale;
   }

   public float visualBottom(String text) {
      if (text != null && !text.isEmpty()) {
         float bottom = 0.0F;

         for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(characterIndex));
            if (glyph != null) {
               bottom = Math.max(
                  bottom, (glyph.offsetY() + glyph.height()) * this.atlasScale
               );
            }
         }

         return bottom;
      } else {
         return 0.0F;
      }
   }

   private static float rasterScaleX() {
      return Math.max(2.0F, windowScaleX());
   }

   private void emitGlyph(
      sg.ShaderQuadRenderer.Quads quads,
      sg.AwtGlyphAtlas.Glyph glyph,
      int cursorPixelX,
      int baselinePixelY,
      float rasterScaleX,
      float rasterScaleY,
      int color
   ) {
      if (glyph.width() > 0 && glyph.height() > 0) {
         float minU = (float)glyph.x() / this.glyphAtlas.getWidth();
         float minV = (float)glyph.y() / this.glyphAtlas.getHeight();
         float maxU = (float)(glyph.x() + glyph.width()) / this.glyphAtlas.getWidth();
         float maxV = (float)(glyph.y() + glyph.height()) / this.glyphAtlas.getHeight();
         int glyphPixelX = cursorPixelX + Math.round(glyph.offsetX() * this.atlasScale * rasterScaleX);
         int glyphPixelY = baselinePixelY
            - Math.round((this.glyphAtlas.getAscent() - glyph.offsetY()) * this.atlasScale * rasterScaleY);
         int glyphPixelWidth = Math.max(1, Math.round(glyph.width() * this.atlasScale * rasterScaleX));
         int glyphPixelHeight = Math.max(1, Math.round(glyph.height() * this.atlasScale * rasterScaleY));
         if (rasterScaleX == windowScaleX() && rasterScaleY == windowScaleY()) {
            quads.emitPixelRect(
               glyphPixelX,
               glyphPixelY,
               glyphPixelWidth,
               glyphPixelHeight,
               minU,
               minV,
               maxU,
               maxV,
               color
            );
         } else {
            quads.emitRect(
               glyphPixelX / rasterScaleX,
               glyphPixelY / rasterScaleY,
               glyphPixelWidth / rasterScaleX,
               glyphPixelHeight / rasterScaleY,
               minU,
               minV,
               maxU,
               maxV,
               color
            );
         }
      }
   }

   public float firstGlyphOffsetX(String text) {
      if (text != null && !text.isEmpty()) {
         sg.AwtGlyphAtlas.Glyph glyph = this.glyphAtlas.getGlyph(text.charAt(0));
         return glyph == null ? 0.0F : glyph.offsetX() * this.atlasScale;
      } else {
         return 0.0F;
      }
   }

   public void drawComponentVerticallyCentered(Component component, float x, float centerY, int color) {
      if (component != null) {
         this.drawComponent(component, x, this.centerTextY(centerY), color);
      }
   }

   private void parseStyledRuns(String text, Style baseStyle, List<FontRenderer.Run> runs) {
      Style currentStyle = baseStyle == null ? Style.EMPTY : baseStyle;
      StringBuilder textBuffer = new StringBuilder();

      for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
         char character = text.charAt(characterIndex);
         if ((character == 167 || character == '&') && characterIndex + 1 < text.length()) {
            char formatCode = Character.toLowerCase(text.charAt(++characterIndex));
            if (formatCode == '#' && characterIndex + 6 < text.length()) {
               Integer hexColor = this.parseHexDigits(text, characterIndex + 1, 6);
               if (hexColor != null) {
                  this.flushRun(textBuffer, currentStyle, runs);
                  currentStyle = currentStyle.withColor(TextColor.fromRgb(hexColor));
                  characterIndex += 6;
                  continue;
               }
            }

            if (formatCode == 'x' && characterIndex + 12 < text.length()) {
               Integer sectionHexColor = this.parseSectionHexColor(text, characterIndex + 1);
               if (sectionHexColor != null) {
                  this.flushRun(textBuffer, currentStyle, runs);
                  currentStyle = currentStyle.withColor(TextColor.fromRgb(sectionHexColor));
                  characterIndex += 12;
                  continue;
               }
            }

            if (this.isLegacyFormatCode(formatCode)) {
               this.flushRun(textBuffer, currentStyle, runs);
               currentStyle = this.applyLegacyStyle(currentStyle, formatCode, baseStyle);
            } else {
               textBuffer.append(character).append(formatCode);
            }
         } else {
            textBuffer.append(character);
         }
      }

      this.flushRun(textBuffer, currentStyle, runs);
   }

   private record Run(String text, Style style) {
   }

   public interface Sink {
      void drawStringVerticallyCentered(String text, float x, float centerY, int color);

      void drawComponent(Component component, float x, float y, int color);

      void drawComponentVerticallyCentered(Component component, float x, float centerY, int color);

      void drawString(String text, float x, float y, int color);
   }
}

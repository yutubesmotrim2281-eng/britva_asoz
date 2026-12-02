package sg;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;

public class AwtGlyphAtlas {
   private static final String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫмЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789!?@#$%%^&*()-_=+[]{}|;:'\"<>,./`~ ?_ʙᴄᴅᴇꜰғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛ〰•☠ᴀ〰ᴜᴠᴡʏᴢ⚡⚪●«»‹›◑‿◐ʏ•ᴥ•ʔ«»‹›❤©™® 鯀ⒺⒹⒷⒻⒶⒼⒽⓀⒿⒾ★§ʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢғ";
   private static final char[] CHARACTERS = sg.AwtGlyphAtlas.GLYPH_CHARSET.toCharArray();
   private static final Map<String, Font> FONT_CACHE = new ConcurrentHashMap<>();
   private final Font font;
   private final int width;
   private final int height;
   private final int cellSize;
   private final int ascent;
   private final int descent;
   private final int padding = 6;
   private final Map<Character, sg.AwtGlyphAtlas.Glyph> glyphs = new HashMap<>();
   private BufferedImage image;
   private int[] pixels;
   private sg.AwtGlyphAtlas.Glyph[] glyphLookup;
   private static final String MEASUREMENT_GLYPH_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫмЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789!?@#$%%^&*()-_=+[]{}|;:'\"<>,./`~ ?_ʙᴄᴅᴇꜰғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛ〰•☠ᴀ〰ᴜᴠᴡʏᴢ⚡⚪●«»‹›◑‿◐ʏ•ᴥ•ʔ«»‹›❤©™® 鯀ⒺⒹⒷⒻⒶⒼⒽⓀⒿⒾ★§ʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢғ";
   private static final String MEASUREMENT_GRID_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫмЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789!?@#$%%^&*()-_=+[]{}|;:'\"<>,./`~ ?_ʙᴄᴅᴇꜰғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛ〰•☠ᴀ〰ᴜᴠᴡʏᴢ⚡⚪●«»‹›◑‿◐ʏ•ᴥ•ʔ«»‹›❤©™® 鯀ⒺⒹⒷⒻⒶⒼⒽⓀⒿⒾ★§ʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢғ";
   private static final String RASTER_GRID_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫмЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789!?@#$%%^&*()-_=+[]{}|;:'\"<>,./`~ ?_ʙᴄᴅᴇꜰғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛ〰•☠ᴀ〰ᴜᴠᴡʏᴢ⚡⚪●«»‹›◑‿◐ʏ•ᴥ•ʔ«»‹›❤©™® 鯀ⒺⒹⒷⒻⒶⒼⒽⓀⒿⒾ★§ʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢғ";
   private static final String METRICS_GLYPH_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫмЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789!?@#$%%^&*()-_=+[]{}|;:'\"<>,./`~ ?_ʙᴄᴅᴇꜰғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛ〰•☠ᴀ〰ᴜᴠᴡʏᴢ⚡⚪●«»‹›◑‿◐ʏ•ᴥ•ʔ«»‹›❤©™® 鯀ⒺⒹⒷⒻⒶⒼⒽⓀⒿⒾ★§ʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢғ";
   private static final int INK_MIN_X_INITIAL = Integer.MAX_VALUE;
   private static final int INK_MIN_Y_INITIAL = Integer.MAX_VALUE;
   private static final String GLYPH_CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫмЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789!?@#$%%^&*()-_=+[]{}|;:'\"<>,./`~ ?_ʙᴄᴅᴇꜰғɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛ〰•☠ᴀ〰ᴜᴠᴡʏᴢ⚡⚪●«»‹›◑‿◐ʏ•ᴥ•ʔ«»‹›❤©™® 鯀ⒺⒹⒷⒻⒶⒼⒽⓀⒿⒾ★§ʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢғ";

   private void rasterize() {
      this.image = new BufferedImage(this.width, this.height, 2);
      this.pixels = ((DataBufferInt)this.image.getRaster().getDataBuffer()).getData();
      Graphics2D graphics = this.image.createGraphics();
      graphics.setFont(this.font);
      graphics.setColor(new Color(0, 0, 0, 0));
      graphics.fillRect(0, 0, this.width, this.height);
      graphics.setColor(Color.WHITE);
      graphics.setRenderingHints(
         Map.of(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON,
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON,
            RenderingHints.KEY_FRACTIONALMETRICS,
            RenderingHints.VALUE_FRACTIONALMETRICS_ON,
            RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_QUALITY
         )
      );
      int columns = (int)Math.ceil(Math.sqrt(RASTER_GRID_CHARSET.length()));
      int column = 0;
      int row = 0;

      for (char rasterCharacter : CHARACTERS) {
         int rasterCellX = column * this.cellSize;
         int rasterCellY = row * this.cellSize;
         graphics.setClip(rasterCellX, rasterCellY, this.cellSize, this.cellSize);
         graphics.drawString(
            String.valueOf(rasterCharacter), rasterCellX + 6, rasterCellY + 6 + this.ascent
         );
         if (++column >= columns) {
            column = 0;
            row++;
         }
      }

      graphics.setClip(null);
      graphics.dispose();
      column = 0;
      row = 0;
      Graphics2D metricsGraphics = this.image.createGraphics();
      metricsGraphics.setFont(this.font);
      metricsGraphics.setRenderingHints(Map.of(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON));
      FontRenderContext context = metricsGraphics.getFontRenderContext();
      GlyphVector glyphVector = this.font.createGlyphVector(context, METRICS_GLYPH_CHARSET);
      boolean singleGlyphPerCharacter = glyphVector.getNumGlyphs() == CHARACTERS.length;

      for (int glyphIndex = 0; glyphIndex < CHARACTERS.length; glyphIndex++) {
         char character = CHARACTERS[glyphIndex];
         int cellX = column * this.cellSize;
         int cellY = row * this.cellSize;
         int glyphX = cellX + 6;
         int glyphY = cellY + 6;
         float advance = singleGlyphPerCharacter
            ? glyphVector.getGlyphMetrics(glyphIndex).getAdvance()
            : this.font.createGlyphVector(context, String.valueOf(character)).getGlyphMetrics(0).getAdvance();
         int[] inkBounds = this.findInkBounds(cellX, cellY);
         if (inkBounds == null) {
            this.glyphs
               .put(
                  character,
                  new sg.AwtGlyphAtlas.Glyph(glyphX, glyphY, 0, 0, 0.0F, 0.0F, advance)
               );
         } else {
            this.glyphs
               .put(
                  character,
                  new sg.AwtGlyphAtlas.Glyph(
                     inkBounds[0],
                     inkBounds[1],
                     inkBounds[2],
                     inkBounds[3],
                     inkBounds[0] - glyphX,
                     inkBounds[1] - glyphY,
                     advance
                  )
               );
         }

         if (++column >= columns) {
            column = 0;
            row++;
         }
      }

      metricsGraphics.dispose();
   }

   @Generated
   public int getWidth() {
      return this.width;
   }

   @Generated
   public int getCellSize() {
      return this.cellSize;
   }

   @Generated
   public Map<Character, sg.AwtGlyphAtlas.Glyph> getGlyphs() {
      return this.glyphs;
   }

   @Generated
   public int getDescent() {
      return this.descent;
   }

   public AwtGlyphAtlas(String resourceName, float size) {
      try {
         this.font = loadFont(resourceName).deriveFont(0, size * 2.0F);
         BufferedImage measurementImage = new BufferedImage(1, 1, 2);
         Graphics2D graphics = measurementImage.createGraphics();
         graphics.setFont(this.font);
         graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
         FontMetrics fontMetrics = graphics.getFontMetrics();
         this.ascent = fontMetrics.getAscent();
         this.descent = fontMetrics.getDescent();
         FontRenderContext context = graphics.getFontRenderContext();
         GlyphVector glyphVector = this.font.createGlyphVector(context, MEASUREMENT_GLYPH_CHARSET);
         boolean singleGlyphPerCharacter = glyphVector.getNumGlyphs() == CHARACTERS.length;
         int maximumGlyphWidth = 0;
         int maximumGlyphHeight = 0;

         for (int glyphIndex = 0; glyphIndex < CHARACTERS.length; glyphIndex++) {
            Rectangle bounds = singleGlyphPerCharacter
               ? glyphVector.getGlyphPixelBounds(glyphIndex, context, 0.0F, 0.0F)
               : this.font
                  .createGlyphVector(context, String.valueOf(CHARACTERS[glyphIndex]))
                  .getPixelBounds(context, 0.0F, 0.0F);
            maximumGlyphWidth = Math.max(maximumGlyphWidth, Math.max(1, bounds.width) + 1);
            maximumGlyphHeight = Math.max(maximumGlyphHeight, Math.max(1, bounds.height) + 1);
         }

         graphics.dispose();
         this.cellSize = Math.max(Math.max(maximumGlyphWidth, maximumGlyphHeight), this.ascent + this.descent) + 12;
         int columns = (int)Math.ceil(Math.sqrt(MEASUREMENT_GRID_CHARSET.length()));
         this.width = columns * this.cellSize;
         this.height = columns * this.cellSize;
         this.rasterize();
         this.buildLookup();
      } catch (Exception initializationFailure) {
         throw new RuntimeException("Не смог инициализировать шрифт: " + initializationFailure, initializationFailure);
      }
   }

   private static Font loadFont(String resourceName) {
      return FONT_CACHE.computeIfAbsent(resourceName, fontResourceName -> {
         try (InputStream fontStream = sg.AwtGlyphAtlas.class.getResourceAsStream("/assets/britva/font/" + fontResourceName)) {
            if (fontStream == null) {
               throw new RuntimeException("Шрифт не найден нахуй: " + fontResourceName);
            } else {
               return Font.createFont(0, fontStream);
            }
         } catch (Exception readFailure) {
            throw new RuntimeException("Не смог прочитать шрифт: " + readFailure, readFailure);
         }
      });
   }

   @Generated
   public int getHeight() {
      return this.height;
   }

   @Generated
   public int[] getPixels() {
      return this.pixels;
   }

   private int[] findInkBounds(int cellX, int cellY) {
      int scanWidth = Math.min(this.cellSize, this.width - cellX);
      int scanHeight = Math.min(this.cellSize, this.height - cellY);
      if (scanWidth > 0 && scanHeight > 0) {
         int minimumX = INK_MIN_X_INITIAL;
         int minimumY = INK_MIN_Y_INITIAL;
         int maximumX = -1;
         int maximumY = -1;

         for (int y = 0; y < scanHeight; y++) {
            int rowOffset = (cellY + y) * this.width + cellX;

            for (int x = 0; x < scanWidth; x++) {
               if (this.pixels[rowOffset + x] >>> 24 >= 8) {
                  if (x < minimumX) {
                     minimumX = x;
                  }

                  if (x > maximumX) {
                     maximumX = x;
                  }

                  if (y < minimumY) {
                     minimumY = y;
                  }

                  if (y > maximumY) {
                     maximumY = y;
                  }
               }
            }
         }

         return maximumX < 0
            ? null
            : new int[]{
               cellX + minimumX,
               cellY + minimumY,
               maximumX - minimumX + 1,
               maximumY - minimumY + 1
            };
      } else {
         return null;
      }
   }

   @Generated
   public sg.AwtGlyphAtlas.Glyph[] getGlyphLookup() {
      return this.glyphLookup;
   }

   public float getFontSize() {
      return this.font.getSize2D() / 2.0F;
   }

   @Generated
   public BufferedImage getImage() {
      return this.image;
   }

   @Generated
   public int getAscent() {
      return this.ascent;
   }

   public sg.AwtGlyphAtlas.Glyph getGlyph(char character) {
      return character < this.glyphLookup.length ? this.glyphLookup[character] : null;
   }

   public void releasePixels() {
      this.image = null;
      this.pixels = null;
   }

   @Generated
   public Font getFont() {
      return this.font;
   }

   @Generated
   public int getPadding() {
      java.util.Objects.requireNonNull(this);
      return 6;
   }

   private void buildLookup() {
      char maximumCharacter = 0;

      for (Character character : this.glyphs.keySet()) {
         if (character > maximumCharacter) {
            maximumCharacter = character;
         }
      }

      this.glyphLookup = new sg.AwtGlyphAtlas.Glyph[maximumCharacter + 1];

      for (Entry<Character, sg.AwtGlyphAtlas.Glyph> entry : this.glyphs.entrySet()) {
         this.glyphLookup[entry.getKey()] = entry.getValue();
      }
   }

   public record Glyph(int x, int y, int width, int height, float offsetX, float offsetY, float advance) {
   }
}

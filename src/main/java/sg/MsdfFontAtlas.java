package sg;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;

public final class MsdfFontAtlas {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final float 西О = 0.95F;
   private final String fontName;
   private final Map<Integer, sg.MsdfGlyphMetrics> glyphs = new HashMap<>();
   private static final int GLYPH_CACHE_LIMIT = 12288;
   private final sg.MsdfGlyphMetrics[] glyphCache = new sg.MsdfGlyphMetrics[12288];
   private float atlasWidth;
   private float atlasHeight;
   private float fontSize;
   private float lineHeight;
   private float distanceRange;
   private boolean bottomOrigin;
   private int textureId;
   private boolean loaded;
   private boolean loadAttempted;
   private static final float DEFAULT_ATLAS_WIDTH = 512.0F;
   private static final float DEFAULT_ATLAS_HEIGHT = 512.0F;
   private static final float DEFAULT_FONT_SIZE = 32.0F;
   private static final float DEFAULT_LINE_HEIGHT = 40.0F;
   private static final float DEFAULT_DISTANCE_RANGE = 4.0F;
   private static final String MISSING_METRICS_LOG = "Нет метрик шрифта {}";
   private static final String METRICS_READ_ERROR_LOG = "Шрифт {} не прочитался";
   private static final String FONT_LOADED_LOG = "Шрифт {} загружен, глифов {}";
   private static final String MISSING_ATLAS_LOG = "Нет атласа шрифта {}";
   private static final int WRAP_S_CLAMP_TO_EDGE = 33071;
   private static final int WRAP_T_CLAMP_TO_EDGE = 33071;
   private static final String ATLAS_LOAD_ERROR_LOG = "Атлас шрифта {} не загрузился";
   private static final String ATLAS_CHECK_KEY = "atlas";
   private static final String ATLAS_KEY = "atlas";
   private static final String ATLAS_WIDTH_KEY = "width";
   private static final float ATLAS_WIDTH_FALLBACK = 512.0F;
   private static final String ATLAS_HEIGHT_KEY = "height";
   private static final float ATLAS_HEIGHT_FALLBACK = 512.0F;
   private static final String FONT_SIZE_KEY = "size";
   private static final float FONT_SIZE_FALLBACK = 32.0F;
   private static final String DISTANCE_RANGE_KEY = "distanceRange";
   private static final float DISTANCE_RANGE_FALLBACK = 4.0F;
   private static final String Y_ORIGIN_CHECK_KEY = "yOrigin";
   private static final String Y_ORIGIN_KEY = "yOrigin";
   private static final String BOTTOM_ORIGIN_VALUE = "bottom";
   private static final String METRICS_CHECK_KEY = "metrics";
   private static final String METRICS_KEY = "metrics";
   private static final String LINE_HEIGHT_KEY = "lineHeight";
   private static final float LINE_HEIGHT_FACTOR_FALLBACK = 1.2F;
   private static final String GLYPHS_CHECK_KEY = "glyphs";
   private static final String GLYPHS_KEY = "glyphs";
   private static final String UNICODE_CHECK_KEY = "unicode";
   private static final String UNICODE_KEY = "unicode";
   private static final String CHARACTER_CHECK_KEY = "char";
   private static final String CHARACTER_KEY = "char";
   private static final String ID_CHECK_KEY = "id";
   private static final String ID_KEY = "id";
   private static final String ADVANCE_KEY = "advance";
   private static final String X_ADVANCE_KEY = "xadvance";
   private static final String ATLAS_BOUNDS_CHECK_KEY = "atlasBounds";
   private static final String ATLAS_BOUNDS_KEY = "atlasBounds";
   private static final String ATLAS_LEFT_KEY = "left";
   private static final String ATLAS_BOTTOM_KEY = "bottom";
   private static final String ATLAS_RIGHT_KEY = "right";
   private static final String ATLAS_TOP_KEY = "top";
   private static final String X_CHECK_KEY = "x";
   private static final String Y_CHECK_KEY = "y";
   private static final String WIDTH_CHECK_KEY = "width";
   private static final String HEIGHT_CHECK_KEY = "height";
   private static final String X_KEY = "x";
   private static final String Y_KEY = "y";
   private static final String WIDTH_KEY = "width";
   private static final String HEIGHT_KEY = "height";
   private static final String PLANE_BOUNDS_CHECK_KEY = "planeBounds";
   private static final String PLANE_BOUNDS_KEY = "planeBounds";
   private static final String PLANE_LEFT_KEY = "left";
   private static final float PLANE_BASELINE_RATIO = 0.95F;
   private static final String PLANE_TOP_KEY = "top";
   private static final String X_OFFSET_CHECK_KEY = "xoffset";
   private static final String Y_OFFSET_CHECK_KEY = "yoffset";
   private static final String X_OFFSET_KEY = "xoffset";
   private static final String Y_OFFSET_KEY = "yoffset";

   private static float jsonFloat(JsonObject object, String key, float fallback) {
      return object.has(key) ? object.get(key).getAsFloat() : fallback;
   }

   private int loadTexture() {
      try (InputStream atlasStream = sg.MsdfFontAtlas.class.getResourceAsStream("/britva/fonts/" + this.fontName + ".png")) {
         if (atlasStream == null) {
            LOGGER.warn(MISSING_ATLAS_LOG, this.fontName);
            return 0;
         }

         byte[] bytes = atlasStream.readAllBytes();

         try (NativeImage atlasImage = NativeImage.read(new ByteArrayInputStream(bytes))) {
            int textureId = TextureUtil.generateTextureId();
            GlStateManager._bindTexture(0);
            GlStateManager._bindTexture(textureId);
            GlStateManager._texParameter(3553, 10241, 9729);
            GlStateManager._texParameter(3553, 10240, 9729);
            GlStateManager._texParameter(3553, 10242, WRAP_S_CLAMP_TO_EDGE);
            GlStateManager._texParameter(3553, 10243, WRAP_T_CLAMP_TO_EDGE);
            TextureUtil.prepareImage(textureId, 0, atlasImage.getWidth(), atlasImage.getHeight());
            atlasImage.upload(0, 0, 0, false);
            GlStateManager._bindTexture(0);
            return textureId;
         }
      } catch (IOException textureLoadFailure) {
         LOGGER.warn(ATLAS_LOAD_ERROR_LOG, this.fontName, textureLoadFailure);
         return 0;
      }
   }

   private void loadGlyph(JsonObject glyph) {
      int codePoint = -1;
      if (glyph.has(UNICODE_CHECK_KEY)) {
         codePoint = glyph.get(UNICODE_KEY).getAsInt();
      } else if (glyph.has(CHARACTER_CHECK_KEY)) {
         String character = glyph.get(CHARACTER_KEY).getAsString();
         if (!character.isEmpty()) {
            codePoint = character.codePointAt(0);
         }
      } else if (glyph.has(ID_CHECK_KEY)) {
         codePoint = glyph.get(ID_KEY).getAsInt();
      }

      if (codePoint >= 0) {
         float advance = jsonFloat(glyph, ADVANCE_KEY, 0.0F) * this.fontSize;
         if (advance == 0.0F) {
            advance = jsonFloat(glyph, X_ADVANCE_KEY, 0.0F);
         }

         float atlasX = 0.0F;
         float atlasY = 0.0F;
         float width = 0.0F;
         float height = 0.0F;
         float offsetX = 0.0F;
         float offsetY = 0.0F;
         if (glyph.has(ATLAS_BOUNDS_CHECK_KEY)) {
            JsonObject atlasBounds = glyph.getAsJsonObject(ATLAS_BOUNDS_KEY);
            float left = jsonFloat(atlasBounds, ATLAS_LEFT_KEY, 0.0F);
            float bottom = jsonFloat(atlasBounds, ATLAS_BOTTOM_KEY, 0.0F);
            float right = jsonFloat(atlasBounds, ATLAS_RIGHT_KEY, 0.0F);
            float top = jsonFloat(atlasBounds, ATLAS_TOP_KEY, 0.0F);
            atlasX = left;
            width = right - left;
            height = top - bottom;
            atlasY = this.bottomOrigin ? this.atlasHeight - top : bottom;
         } else if (glyph.has(X_CHECK_KEY) && glyph.has(Y_CHECK_KEY) && glyph.has(WIDTH_CHECK_KEY) && glyph.has(HEIGHT_CHECK_KEY)) {
            atlasX = jsonFloat(glyph, X_KEY, 0.0F);
            atlasY = jsonFloat(glyph, Y_KEY, 0.0F);
            width = jsonFloat(glyph, WIDTH_KEY, 0.0F);
            height = jsonFloat(glyph, HEIGHT_KEY, 0.0F);
         }

         if (glyph.has(PLANE_BOUNDS_CHECK_KEY)) {
            JsonObject planeBounds = glyph.getAsJsonObject(PLANE_BOUNDS_KEY);
            offsetX = jsonFloat(planeBounds, PLANE_LEFT_KEY, 0.0F) * this.fontSize;
            offsetY = (PLANE_BASELINE_RATIO - jsonFloat(planeBounds, PLANE_TOP_KEY, 0.0F)) * this.fontSize;
         } else if (glyph.has(X_OFFSET_CHECK_KEY) && glyph.has(Y_OFFSET_CHECK_KEY)) {
            offsetX = jsonFloat(glyph, X_OFFSET_KEY, 0.0F);
            offsetY = jsonFloat(glyph, Y_OFFSET_KEY, 0.0F);
         }

         sg.MsdfGlyphMetrics metrics = new sg.MsdfGlyphMetrics(
            codePoint,
            atlasX,
            atlasY,
            width,
            height,
            offsetX,
            offsetY,
            advance,
            this.atlasWidth,
            this.atlasHeight
         );
         this.glyphs.put(codePoint, metrics);
         if (codePoint >= 0 && codePoint < 12288) {
            this.glyphCache[codePoint] = metrics;
         }
      }
   }

   public float distanceRange() {
      return this.distanceRange;
   }

   public int textureId() {
      return this.textureId;
   }

   public boolean isLoaded() {
      return this.loaded;
   }

   public float atlasHeight() {
      return this.atlasHeight;
   }

   public float atlasWidth() {
      return this.atlasWidth;
   }

   public sg.MsdfGlyphMetrics glyph(int codePoint) {
      return codePoint >= 0 && codePoint < 12288 ? this.glyphCache[codePoint] : this.glyphs.get(codePoint);
   }

   public MsdfFontAtlas(String fontName) {
      this.atlasWidth = DEFAULT_ATLAS_WIDTH;
      this.atlasHeight = DEFAULT_ATLAS_HEIGHT;
      this.fontSize = DEFAULT_FONT_SIZE;
      this.lineHeight = DEFAULT_LINE_HEIGHT;
      this.distanceRange = DEFAULT_DISTANCE_RANGE;
      this.fontName = fontName;
   }

   public float lineHeight() {
      return this.lineHeight;
   }

   public boolean ensureLoaded() {
      if (this.loaded) {
         return true;
      }

      if (this.loadAttempted) {
         return false;
      }

      this.loadAttempted = true;

      try (InputStream metricsStream = sg.MsdfFontAtlas.class.getResourceAsStream("/britva/fonts/" + this.fontName + ".json")) {
         if (metricsStream == null) {
            LOGGER.warn(MISSING_METRICS_LOG, this.fontName);
            return false;
         }

         try (InputStreamReader metricsReader = new InputStreamReader(metricsStream, StandardCharsets.UTF_8)) {
            this.loadMetrics(JsonParser.parseReader(metricsReader).getAsJsonObject());
         }
      } catch (IOException | RuntimeException metricsLoadFailure) {
         LOGGER.warn(METRICS_READ_ERROR_LOG, this.fontName, metricsLoadFailure);
         return false;
      }

      this.textureId = this.loadTexture();
      if (this.textureId == 0) {
         return false;
      }

      this.loadAttempted = false;
      this.loaded = true;
      LOGGER.info(FONT_LOADED_LOG, this.fontName, this.glyphs.size());
      return true;
   }

   public float fontSize() {
      return this.fontSize;
   }

   private void loadMetrics(JsonObject metrics) {
      if (metrics.has(ATLAS_CHECK_KEY)) {
         JsonObject atlas = metrics.getAsJsonObject(ATLAS_KEY);
         this.atlasWidth = jsonFloat(atlas, ATLAS_WIDTH_KEY, ATLAS_WIDTH_FALLBACK);
         this.atlasHeight = jsonFloat(atlas, ATLAS_HEIGHT_KEY, ATLAS_HEIGHT_FALLBACK);
         this.fontSize = jsonFloat(atlas, FONT_SIZE_KEY, FONT_SIZE_FALLBACK);
         this.distanceRange = jsonFloat(atlas, DISTANCE_RANGE_KEY, DISTANCE_RANGE_FALLBACK);
         if (atlas.has(Y_ORIGIN_CHECK_KEY)) {
            this.bottomOrigin = atlas.get(Y_ORIGIN_KEY).getAsString().equalsIgnoreCase(BOTTOM_ORIGIN_VALUE);
         }
      }

      if (metrics.has(METRICS_CHECK_KEY)) {
         this.lineHeight = jsonFloat(metrics.getAsJsonObject(METRICS_KEY), LINE_HEIGHT_KEY, LINE_HEIGHT_FACTOR_FALLBACK) * this.fontSize;
      }

      if (metrics.has(GLYPHS_CHECK_KEY)) {
         for (JsonElement glyph : metrics.getAsJsonArray(GLYPHS_KEY)) {
            this.loadGlyph(glyph.getAsJsonObject());
         }
      }
   }
}

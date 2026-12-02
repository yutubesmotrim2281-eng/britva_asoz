package sg;

import java.util.Locale;
import net.minecraft.util.Mth;

public final class SeasonTransitionOverlay {
   private static final float 西ц = 0.045F;
   private static final float 西а = 0.22F;
   private static final float 西о = 0.18F;
   private static final float EXIT_FADE_START = 0.74F;
   private static final float SEASON_FONT_SIZE = 46.0F;
   private static final float LETTER_SPACING_FACTOR = 0.18F;
   private static final float HORIZONTAL_CENTER_FACTOR = 0.5F;
   private static final float TITLE_X_OFFSET = 150.0F;
   private static final float TITLE_VERTICAL_POSITION_FACTOR = 0.72F;
   private static final float EXIT_VERTICAL_TRANSLATION = 22.0F;
   private static final float GLYPH_REVEAL_STAGGER = 0.045F;
   private static final float GLYPH_REVEAL_DURATION = 0.22F;
   private static final float GLYPH_HIDDEN_TRANSLATION = 26.0F;
   private static final float MIN_GLYPH_ALPHA = 0.01F;
   private static final int SEASON_TEXT_COLOR = -788742;
   private static final float SUBTITLE_FONT_SIZE = 9.5F;
   private static final float SUBTITLE_REVEAL_DURATION = 0.16F;
   private static final String SUBTITLE_TEXT = "НОВЫЙ СЕЗОН";
   private static final float SUBTITLE_Y_OFFSET = 20.0F;
   private static final int SUBTITLE_COLOR = -8210689;
   private static final float UNDERLINE_REVEAL_DELAY = 0.1F;
   private static final float UNDERLINE_REVEAL_DURATION = 0.4F;
   private static final float UNDERLINE_Y_OFFSET = 8.0F;
   private static final int UNDERLINE_COLOR = -8210689;
   private static final float SMOOTHSTEP_CUBIC_COEFFICIENT = 3.0F;

   private static float smoothstep(float start, float end, float value) {
      float normalizedProgress = Mth.clamp(
         (value - start) / (end - start), 0.0F, 1.0F
      );
      return normalizedProgress * normalizedProgress * (SMOOTHSTEP_CUBIC_COEFFICIENT - 2.0F * normalizedProgress);
   }

   private SeasonTransitionOverlay() {
   }

   public static void render(float screenWidth, float screenHeight) {
      sg.SeasonTransition transition = sg.MenuWorldManager.seasonTransition();
      if (transition != null) {
         float scale = sg.UiRenderer.resolutionScale();
         float progress = transition.progress();
         float exitProgress = smoothstep(EXIT_FADE_START, 1.0F, progress);
         if (!(exitProgress >= 1.0F)) {
            String seasonLabel = transition.season().displayName().toUpperCase(Locale.ROOT);
            float fontSize = SEASON_FONT_SIZE * scale;
            float letterSpacing = fontSize * LETTER_SPACING_FACTOR;
            float textWidth = 0.0F;

            for (int measureIndex = 0; measureIndex < seasonLabel.length(); measureIndex++) {
               textWidth += sg.UiRenderer.textWidth(
                     String.valueOf(seasonLabel.charAt(measureIndex)), fontSize
                  )
                  + (measureIndex < seasonLabel.length() - 1 ? letterSpacing : 0.0F);
            }

            float centerX = screenWidth * HORIZONTAL_CENTER_FACTOR + TITLE_X_OFFSET * scale;
            float baselineY = screenHeight * TITLE_VERTICAL_POSITION_FACTOR - exitProgress * EXIT_VERTICAL_TRANSLATION * scale;
            float penX = centerX - textWidth / 2.0F;
            float visibleAlpha = 1.0F - exitProgress;

            for (int glyphIndex = 0; glyphIndex < seasonLabel.length(); glyphIndex++) {
               String glyph = String.valueOf(seasonLabel.charAt(glyphIndex));
               float glyphWidth = sg.UiRenderer.textWidth(glyph, fontSize);
               float glyphProgress = Mth.clamp((progress - glyphIndex * GLYPH_REVEAL_STAGGER) / GLYPH_REVEAL_DURATION, 0.0F, 1.0F);
               float glyphReveal = sg.UiStyleMath.easeProgress(glyphProgress);
               float offsetY = (1.0F - glyphReveal) * GLYPH_HIDDEN_TRANSLATION * scale;
               float glyphAlpha = glyphReveal * visibleAlpha;
               if (glyphAlpha > MIN_GLYPH_ALPHA) {
                  sg.UiRenderer.drawText(
                     glyph,
                     penX,
                     baselineY + offsetY,
                     fontSize,
                     sg.UiStyleMath.scaleAlpha(SEASON_TEXT_COLOR, glyphAlpha)
                  );
               }

               penX += glyphWidth + letterSpacing;
            }

            float subtitleSize = SUBTITLE_FONT_SIZE * scale;
            float subtitleAlpha = sg.UiStyleMath.easeProgress(Mth.clamp(progress / SUBTITLE_REVEAL_DURATION, 0.0F, 1.0F)) * visibleAlpha;
            sg.UiRenderer.drawCenteredText(
               SUBTITLE_TEXT,
               centerX,
               baselineY - SUBTITLE_Y_OFFSET * scale,
               subtitleSize,
               sg.UiStyleMath.scaleAlpha(SUBTITLE_COLOR, subtitleAlpha)
            );
            float underlineProgress = sg.UiStyleMath.easeProgress(Mth.clamp((progress - UNDERLINE_REVEAL_DELAY) / UNDERLINE_REVEAL_DURATION, 0.0F, 1.0F));
            float underlineWidth = textWidth * underlineProgress;
            sg.UiRenderer.drawRoundedRect(
               centerX - underlineWidth / 2.0F,
               baselineY + sg.UiRenderer.lineHeight(fontSize) + UNDERLINE_Y_OFFSET * scale,
               underlineWidth,
               2.0F * scale,
               sg.CornerRadii.all(1.0F * scale),
               sg.UiStyleMath.scaleAlpha(UNDERLINE_COLOR, visibleAlpha)
            );
         }
      }
   }
}

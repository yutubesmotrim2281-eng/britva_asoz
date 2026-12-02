package sg;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NotificationCardRenderer {
   public static final float йЪ = 176.0F;
   private static final float йЧ = 4.0F;
   private static final float йп = 6.0F;
   private static final float йР = 22.0F;
   private static final float йМ = 7.0F;
   private static final float йб = 0.55F;
   private static final float йГ = 5.5F;
   private static final float йЕ = 8.0F;
   private static final float йю = 7.0F;
   private static final float йТ = 3.5F;
   private static final int шЖ = 2;
   private static final float йН = 5.0F;
   private static final float йИ = 14.0F;
   private static final float йА = 6.6F;
   private static final float йЯ = 4.0F;
   private static final float йO = 2.0F;
   private static final float йф = 5.6F;
   private static final float йы = 16.0F;
   private static final float йь = 9.6F;
   private static final float й必 = 21.0F;
   private static final long ЙЫ = 1300L;
   private static final long ЙУ = 140L;
   public static final int шЩ = 0;
   public static final int шl = 1;
   public static final int шВ = 2;
   public static final int ш9 = 3;
   public static int iconStyle = 2;
   private final Map<String, sg.NotificationCardRenderer.Card> cardsById = new LinkedHashMap<>();
   private final List<sg.NotificationCardRenderer.Card> renderCards = new ArrayList<>();
   private long nextCardOrder;
   private String hoveredCardId;
   private sg.NotificationCardRenderer.Part hoveredPart = sg.NotificationCardRenderer.Part.NONE;
   private float[] outlineRectangles = new float[16];
   private int outlineRectangleCount;
   private long lastRenderedAtMillis;
   private static final long INITIAL_RENDER_TIME = -4611686018427387904L;
   private static final long IDLE_RESET_MILLIS = 1000L;
   private static final float CARD_GAP = 4.0F;
   private static final float RENDER_WIDTH = 176.0F;
   private static final float HIT_VISIBILITY_THRESHOLD = 0.5F;
   private static final float HIT_CARD_WIDTH = 176.0F;
   private static final float OUTLINE_VISIBILITY_THRESHOLD = 0.3F;
   private static final float OUTLINE_LAYOUT_THRESHOLD = 0.5F;
   private static final float HIT_ALPHA_THRESHOLD = 0.5F;
   private static final float HIT_WIDTH = 176.0F;
   private static final float OUTLINE_RADIUS = 4.0F;
   private static final float OUTLINE_CORNER_RADIUS = 8.0F;
   private static final float OUTLINE_WIDTH = 176.0F;
   private static final float VISIBILITY_LAYOUT_THRESHOLD = 0.12F;
   private static final float LAYOUT_REMOVAL_THRESHOLD = 0.004F;
   private static final float SMOOTHSTEP_CUBIC_FACTOR = 3.0F;

   private static float smoothstep(float value) {
      float clamped = Math.max(0.0F, Math.min(1.0F, value));
      return clamped * clamped * (SMOOTHSTEP_CUBIC_FACTOR - 2.0F * clamped);
   }

   public void appendOutlineContour(sg.UiContourGeometry contour, float x, float y, float scale) {
      contour.beginGroup(OUTLINE_RADIUS * scale);

      for (int rectangleIndex = 0; rectangleIndex < this.outlineRectangleCount; rectangleIndex++) {
         int offset = rectangleIndex * 4;
         contour.addRoundedRectangle(
            x + this.outlineRectangles[offset] * scale,
            y + this.outlineRectangles[offset + 1] * scale,
            x + this.outlineRectangles[offset + 2] * scale,
            y + this.outlineRectangles[offset + 3] * scale,
            OUTLINE_CORNER_RADIUS * scale
         );
      }
   }

   public String getHoveredCardId() {
      return this.hoveredCardId;
   }

   private void addOutlineRectangle(float relativeY, float height) {
      if (this.outlineRectangleCount * 4 + 4 > this.outlineRectangles.length) {
         this.outlineRectangles = Arrays.copyOf(this.outlineRectangles, this.outlineRectangles.length * 2);
      }

      int offset = this.outlineRectangleCount * 4;
      this.outlineRectangles[offset] = 0.0F;
      this.outlineRectangles[offset + 1] = relativeY;
      this.outlineRectangles[offset + 2] = OUTLINE_WIDTH;
      this.outlineRectangles[offset + 3] = relativeY + height;
      this.outlineRectangleCount++;
   }

   public NotificationCardRenderer() {
      this.lastRenderedAtMillis = INITIAL_RENDER_TIME;
   }

   private void updateVisibleCards(boolean discardHidden) {
      this.renderCards.clear();
      Iterator<sg.NotificationCardRenderer.Card> iterator = this.cardsById.values().iterator();

      while (iterator.hasNext()) {
         sg.NotificationCardRenderer.Card card = iterator.next();
         if (discardHidden && !card.requestedVisible) {
            iterator.remove();
         } else {
            if (card.requestedVisible && !card.wasRequestedVisible && card.visibilityInitialized) {
               card.reappearing = true;
            }

            card.wasRequestedVisible = card.requestedVisible;
            card.visibilityInitialized = true;
            float visibility = card.visibilityAnimation.update(card.requestedVisible ? 1.0F : 0.0F);
            boolean occupiesLayout = card.requestedVisible || visibility > VISIBILITY_LAYOUT_THRESHOLD;
            card.layoutAnimation.update(occupiesLayout ? 1.0F : 0.0F);
            if (!card.requestedVisible && card.layoutAnimation.value() <= LAYOUT_REMOVAL_THRESHOLD && !card.layoutAnimation.isAnimating()) {
               iterator.remove();
            } else {
               this.renderCards.add(card);
            }
         }
      }

      this.renderCards.sort((leftCard, rightCard) -> Long.compare(leftCard.insertionOrder, rightCard.insertionOrder));
   }

   public sg.NotificationCardRenderer.Hit hitTest(float x, float mouseX, float mouseY) {
      for (sg.NotificationCardRenderer.Card card : this.renderCards) {
         if (!(card.visibility() < HIT_ALPHA_THRESHOLD)
            && card.requestedVisible
            && mouseX >= x
            && mouseX <= x + HIT_WIDTH
            && mouseY >= card.y
            && mouseY <= card.y + card.height) {
            return new sg.NotificationCardRenderer.Hit(
               card.id,
               card.hitTestPart(x, mouseX, mouseY)
            );
         }
      }

      return sg.NotificationCardRenderer.Hit.NONE;
   }

   public void render(
      sg.UiRenderBackend backend,
      float x,
      float y,
      float mouseX,
      float mouseY,
      float[] renderedSize
   ) {
      long nowMillis = sg.UiAnimationClock.millis();
      boolean discardHidden = nowMillis - this.lastRenderedAtMillis > IDLE_RESET_MILLIS;
      this.lastRenderedAtMillis = nowMillis;
      this.updateVisibleCards(discardHidden);
      float currentY = y;
      float layoutWeight = 0.0F;

      for (sg.NotificationCardRenderer.Card layoutCard : this.renderCards) {
         if (!layoutCard.layoutInitialized) {
            layoutCard.initializeLayoutAnimations(backend);
            layoutCard.layoutInitialized = true;
         }

         layoutCard.height = layoutCard.measureAndAnimateHeight(backend);
         float layoutProgress = layoutCard.layoutAnimation.clampedValue();
         currentY += CARD_GAP * layoutProgress * Math.min(1.0F, layoutWeight);
         layoutCard.y = currentY;
         currentY += layoutCard.height * layoutProgress;
         layoutWeight += layoutProgress;
      }

      renderedSize[0] = RENDER_WIDTH;
      renderedSize[1] = Math.max(0.0F, currentY - y);
      this.hoveredCardId = null;
      this.hoveredPart = sg.NotificationCardRenderer.Part.NONE;
      if (!Float.isNaN(mouseX) && !Float.isNaN(mouseY)) {
         for (sg.NotificationCardRenderer.Card hoverCard : this.renderCards) {
            if (!(hoverCard.visibility() < HIT_VISIBILITY_THRESHOLD)
               && mouseX >= x
               && mouseX <= x + HIT_CARD_WIDTH
               && mouseY >= hoverCard.y
               && mouseY <= hoverCard.y + hoverCard.height) {
               this.hoveredCardId = hoverCard.id;
               this.hoveredPart = hoverCard.hitTestPart(x, mouseX, mouseY);
               break;
            }
         }
      }

      this.outlineRectangleCount = 0;

      for (sg.NotificationCardRenderer.Card renderCard : this.renderCards) {
         boolean hovered = renderCard.id.equals(this.hoveredCardId);
         renderCard.renderAnimated(
            backend,
            x,
            renderCard.y,
            nowMillis,
            hovered,
            hovered ? this.hoveredPart : sg.NotificationCardRenderer.Part.NONE
         );
         if (renderCard.visibility() > OUTLINE_VISIBILITY_THRESHOLD && renderCard.layoutAnimation.clampedValue() > OUTLINE_LAYOUT_THRESHOLD) {
            this.addOutlineRectangle(renderCard.y - y, renderCard.height);
         }
      }
   }

   public float[] getPartAnchor(float x, String cardId, sg.NotificationCardRenderer.Part part) {
      sg.NotificationCardRenderer.Card card = this.cardsById.get(cardId);
      return card == null ? null : card.getPartAnchor(x, part);
   }

   public sg.NotificationCardRenderer.Card requestCard(String cardId) {
      sg.NotificationCardRenderer.Card card = this.cardsById.get(cardId);
      if (card == null) {
         card = new sg.NotificationCardRenderer.Card(cardId, this.nextCardOrder++);
         this.cardsById.put(cardId, card);
      }

      card.resetContent();
      card.requestedVisible = true;
      return card;
   }

   public boolean hasCards() {
      return !this.cardsById.isEmpty();
   }

   public void beginFrame() {
      for (sg.NotificationCardRenderer.Card card : this.cardsById.values()) {
         card.requestedVisible = false;
      }
   }

   public static final class Card {
      final String id;
      final long insertionOrder;
      boolean requestedVisible;
      boolean wasRequestedVisible;
      boolean visibilityInitialized;
      boolean layoutInitialized;
      boolean reappearing;
      float y;
      float height;
      private int iconCode;
      private int accentColor;
      private String title;
      private String description;
      private String actionText;
      private int actionIconCode;
      private float progress;
      private int moduleToggleState;
      private boolean closeEnabled;
      private boolean textSelectionEnabled;
      private long copiedAtMillis;
      final sg.SpringFloatAnimation layoutAnimation;
      final sg.SpringFloatAnimation visibilityAnimation;
      private final sg.SpringFloatAnimation hoverAnimation;
      private final sg.SpringFloatAnimation actionHoverAnimation;
      private final sg.SpringFloatAnimation closeHoverAnimation;
      private final sg.SpringFloatAnimation copiedFeedbackAnimation;
      private final sg.SpringFloatAnimation progressAnimation;
      private final sg.SpringFloatAnimation moduleToggleAnimation;
      private final sg.SpringFloatAnimation contentHeightAnimation;
      private final sg.SpringFloatAnimation titleOffsetAnimation;
      private final sg.SpringFloatAnimation actionRevealAnimation;
      private final sg.SpringFloatAnimation progressRevealAnimation;
      private final sg.UiTextTransition[] descriptionTransitions;
      private int lastToggleState;
      private int previousToggleState;
      private long toggleChangedAtMillis;
      private final List<String> wrappedDescriptionLines;
      private final List<String> visibleDescriptionLines;
      private String cachedDescription;
      private float cachedDescriptionWidth;
      private String displayTitle;
      private String cachedTitle;
      private float cachedTitleWidth;
      private float targetContentHeight;
      private static final long INITIAL_COPIED_TIME = -4611686018427387904L;
      private static final long INITIAL_TOGGLE_TIME = -4611686018427387904L;
      private static final float INITIAL_DESCRIPTION_WIDTH = -1.0F;
      private static final float INITIAL_TITLE_WIDTH = -1.0F;
      private static final float INITIAL_CONTENT_HEIGHT = 22.0F;
      private static final float HIDDEN_PROGRESS = -1.0F;
      private static final float REVEAL_LAYOUT_START = 0.2F;
      private static final float REVEAL_LAYOUT_RANGE = 0.8F;
      private static final float TEXT_TRANSITION_HOLD_THRESHOLD = 0.8F;
      private static final float DESCRIPTION_APPEAR_OFFSET = 5.5F;
      private static final float DESCRIPTION_COMMIT_OFFSET = 6.5F;
      private static final float CONTENT_COMMIT_TOLERANCE = 1.5F;
      private static final float VERTICAL_PADDING = 12.0F;
      private static final float ACTION_ROW_HEIGHT = 19.0F;
      private static final float PROGRESS_ROW_HEIGHT = 6.0F;
      private static final float DESCRIPTION_MAX_WIDTH = 135.0F;
      private static final float CLOSE_TITLE_WIDTH_RESERVE = 9.6F;
      private static final float TOGGLE_TITLE_WIDTH_RESERVE = 21.0F;
      private static final float TITLE_FONT_SIZE = 6.2F;
      private static final float EMPTY_TITLE_OFFSET = 11.0F;
      private static final float DESCRIPTION_TITLE_OFFSET = 5.5F;
      private static final float MIN_CONTENT_HEIGHT = 22.0F;
      private static final float EMPTY_CONTENT_HEIGHT = 22.0F;
      private static final float DESCRIPTION_FIRST_LINE_HEIGHT = 13.5F;
      private static final float DESCRIPTION_LINE_HEIGHT = 7.0F;
      private static final float DESCRIPTION_BOTTOM_PADDING = 3.5F;
      private static final String WORD_SEPARATOR = " ";
      private static final float DESCRIPTION_MEASURE_SIZE = 5.3F;
      private static final float DESCRIPTION_ELLIPSIS_SIZE = 5.3F;
      private static final float DESCRIPTION_FINAL_LINE_SIZE = 5.3F;
      private static final String EM_DASH = "—";
      private static final String EN_DASH = "–";
      private static final float CONTENT_LEFT_PADDING = 6.0F;
      private static final float CONTENT_ICON_SIZE = 22.0F;
      private static final float CONTENT_ICON_TEXT_GAP = 7.0F;
      private static final float CONTENT_RIGHT_WIDTH = 176.0F;
      private static final float CONTENT_RIGHT_PADDING = 6.0F;
      private static final float TITLE_TOP_PADDING = 6.0F;
      private static final float ACTION_CONTENT_PADDING = 6.0F;
      private static final float ACTION_ROW_GAP = 5.0F;
      private static final float ACTION_HIT_VISIBILITY_THRESHOLD = 0.5F;
      private static final float ACTION_BUTTON_HEIGHT = 14.0F;
      private static final float ACTION_LEFT_PADDING = 6.0F;
      private static final float CLOSE_CENTER_X_OFFSET = 2.8F;
      private static final float CLOSE_HIT_HALF_WIDTH = 5.8F;
      private static final float CLOSE_HIT_HALF_HEIGHT = 5.8F;
      private static final float DESCRIPTION_BASELINE_OFFSET = 8.0F;
      private static final float DESCRIPTION_HIT_HALF_HEIGHT = 3.5F;
      private static final float DESCRIPTION_HALF_LINE = 0.5F;
      private static final float DESCRIPTION_HIT_LINE_HEIGHT = 7.0F;
      private static final float ACTION_CENTER_X = 88.0F;
      private static final float ACTION_CENTER_Y_OFFSET = 7.0F;
      private static final float CLOSE_ANCHOR_X_OFFSET = 2.8F;
      private static final float TEXT_ANCHOR_Y_OFFSET = 8.0F;
      private static final float CARD_CENTER_X = 88.0F;
      private static final float RENDER_ALPHA_CUTOFF = 0.004F;
      private static final float RENDER_LAYOUT_CUTOFF = 0.004F;
      private static final float REAPPEAR_END_THRESHOLD = 0.999F;
      private static final float SCALE_CENTER_X = 88.0F;
      private static final float ENTRANCE_SCALE_BASE = 0.95F;
      private static final float ENTRANCE_SCALE_RANGE = 0.05F;
      private static final float EXIT_SCALE_BASE = 0.96F;
      private static final float EXIT_SCALE_RANGE = 0.04F;
      private static final float REVEAL_WIDTH = 176.0F;
      private static final float EXIT_BLUR_RANGE = 4.0F;
      private static final float RESTORE_REVEAL_WIDTH = 176.0F;
      private static final float CLEANUP_REVEAL_WIDTH = 176.0F;
      private static final long COPIED_FEEDBACK_DURATION_MILLIS = 1300L;
      private static final float BACKGROUND_WIDTH = 176.0F;
      private static final float TOP_PADDING = 6.0F;
      private static final float ICON_LEFT_PADDING = 6.0F;
      private static final float ICON_SIZE = 22.0F;
      private static final float TITLE_TEXT_SLANT = 0.012F;
      private static final float TITLE_RENDER_FONT_SIZE = 6.2F;
      private static final float DESCRIPTION_Y_OFFSET = 8.0F;
      private static final float DESCRIPTION_ROW_GAP = 7.0F;
      private static final float DESCRIPTION_BASELINE_FONT_SIZE = 5.3F;
      private static final float DESCRIPTION_RENDER_FONT_SIZE = 5.3F;
      private static final int DESCRIPTION_COLOR = -4210752;
      private static final float TOGGLE_RIGHT_OFFSET = 16.0F;
      private static final float CLOSE_HOVER_VISIBILITY_THRESHOLD = 0.01F;
      private static final int CLOSE_COLOR = -7566191;
      private static final float CLOSE_ICON_OFFSET = 5.6F;
      private static final float CLOSE_ICON_SIZE = 5.6F;
      private static final float ACTION_VISIBILITY_CUTOFF = 0.004F;
      private static final float ACTION_CLIP_WIDTH = 176.0F;
      private static final float ACTION_ALPHA_START = 0.3F;
      private static final float ACTION_ALPHA_RANGE = 0.7F;
      private static final float ACTION_RENDER_LEFT_PADDING = 6.0F;
      private static final float ACTION_RENDER_Y_GAP = 5.0F;
      private static final float ACTION_RENDER_WIDTH = 164.0F;
      private static final float ACTION_LAYOUT_HEIGHT = 19.0F;
      private static final float PROGRESS_VISIBILITY_CUTOFF = 0.004F;
      private static final float PROGRESS_LEFT_PADDING = 6.0F;
      private static final float PROGRESS_Y_OFFSET = 4.0F;
      private static final float PROGRESS_WIDTH = 164.0F;
      private static final float PROGRESS_BACKGROUND_ALPHA = 0.35F;
      private static final int COPIED_ICON_COLOR = -11740828;
      private static final float GRADIENT_ICON_RADIUS = 4.5F;
      private static final float GRADIENT_ICON_TINT = 0.22F;
      private static final float GRADIENT_ICON_STROKE_RADIUS = 4.5F;
      private static final int GRADIENT_ICON_STROKE_COLOR = 872415231;
      private static final int WARNING_ICON_FOREGROUND = -15987698;
      private static final float DARK_ICON_RADIUS = 4.5F;
      private static final int DARK_ICON_BACKGROUND = 318767103;
      private static final float DARK_ICON_STROKE_RADIUS = 4.5F;
      private static final int DARK_ICON_STROKE_COLOR = 234881023;
      private static final float TINTED_ICON_RADIUS = 4.5F;
      private static final float WHITE_ICON_RADIUS = 4.5F;
      private static final float TINTED_ICON_TOP_ALPHA = 0.38F;
      private static final float TINTED_ICON_BOTTOM_ALPHA = 0.22F;
      private static final float TINTED_ICON_STROKE_RADIUS = 4.5F;
      private static final float TINTED_ICON_STROKE_ALPHA = 0.55F;
      private static final float TINTED_ICON_FOREGROUND_TINT = 0.3F;
      private static final float ICON_GLYPH_SIZE_FACTOR = 0.55F;
      private static final int COPIED_TINTED_ICON_COLOR = -11740828;
      private static final float COPIED_TINTED_ICON_TINT = 0.3F;
      private static final int COPIED_DARK_ICON_COLOR = -11740828;
      private static final float COPIED_REPLACE_END = 0.99F;
      private static final float COPIED_ORIGINAL_SCALE_SHRINK = 0.45F;
      private static final float COPIED_ORIGINAL_FADE_RANGE = 0.7F;
      private static final float COPIED_ICON_APPEAR_START = 0.01F;
      private static final float COPIED_ICON_SCALE_BASE = 0.55F;
      private static final float COPIED_ICON_SCALE_RANGE = 0.45F;
      private static final float COPIED_ICON_FADE_ORIGIN = 0.3F;
      private static final float COPIED_ICON_FADE_RANGE = 0.7F;
      private static final float ACTION_BUTTON_RENDER_HEIGHT = 14.0F;
      private static final float ACTION_BUTTON_RADIUS = 4.5F;
      private static final int ACTION_BUTTON_BACKGROUND = 218103807;
      private static final float ACTION_BUTTON_ACCENT_ALPHA = 0.26F;
      private static final float ACTION_STROKE_HEIGHT = 14.0F;
      private static final float ACTION_STROKE_RADIUS = 4.5F;
      private static final int ACTION_BUTTON_STROKE = 234881023;
      private static final float ACTION_BUTTON_STROKE_ACCENT_ALPHA = 0.6F;
      private static final float ACTION_TEXT_MEASURE_SIZE = 6.2F;
      private static final float ACTION_ICON_TEXT_GAP = 10.6F;
      private static final float ACTION_TEXT_Y_OFFSET = 7.0F;
      private static final float ACTION_ICON_SIZE = 6.6F;
      private static final float ACTION_ICON_TINT_BASE = 0.2F;
      private static final float ACTION_ICON_HOVER_TINT = 0.2F;
      private static final float ACTION_TEXT_SLANT = 0.012F;
      private static final float ACTION_TEXT_FONT_SIZE = 6.2F;
      private static final long TOGGLE_TRANSITION_DELAY_MILLIS = 140L;
      private static final float TOGGLE_KNOB_SCALE = 0.55F;

      public sg.NotificationCardRenderer.Card withDescription(String description) {
         this.description = description == null ? "" : description;
         return this;
      }

      private void wrapDescription(sg.UiRenderBackend backend, String description, float maxWidth) {
         this.wrappedDescriptionLines.clear();
         if (!description.isEmpty()) {
            String[] words = attachDashesToPreviousWord(description.split(WORD_SEPARATOR));
            StringBuilder lineBuilder = new StringBuilder();
            int wordIndex = 0;

            while (wordIndex < words.length) {
               String candidateLine = lineBuilder.length() == 0
                  ? words[wordIndex]
                  : lineBuilder + " " + words[wordIndex];
               if (!(backend.textWidth(candidateLine, DESCRIPTION_MEASURE_SIZE) <= maxWidth) && lineBuilder.length() != 0) {
                  if (this.wrappedDescriptionLines.size() == 1) {
                     break;
                  }

                  this.wrappedDescriptionLines.add(lineBuilder.toString());
                  lineBuilder.setLength(0);
               } else {
                  lineBuilder.setLength(0);
                  lineBuilder.append(candidateLine);
                  wordIndex++;
               }
            }

            if (wordIndex < words.length) {
               StringBuilder remainingLine = new StringBuilder(lineBuilder);

               while (wordIndex < words.length) {
                  remainingLine.append(' ').append(words[wordIndex]);
                  wordIndex++;
               }

               this.wrappedDescriptionLines.add(sg.UiTextHelpers.ellipsize(backend, remainingLine.toString(), DESCRIPTION_ELLIPSIS_SIZE, maxWidth));
            } else if (lineBuilder.length() > 0) {
               this.wrappedDescriptionLines.add(sg.UiTextHelpers.ellipsize(backend, lineBuilder.toString(), DESCRIPTION_FINAL_LINE_SIZE, maxWidth));
            }
         }
      }

      // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      void renderAnimated(
         sg.UiRenderBackend backend,
         float x,
         float y,
         long nowMillis,
         boolean hovered,
         sg.NotificationCardRenderer.Part hoveredPart
      ) {
         float layoutProgress = this.layoutAnimation.clampedValue();
         float visibility = this.visibility();
         if (!(visibility <= RENDER_ALPHA_CUTOFF) && !(layoutProgress <= RENDER_LAYOUT_CUTOFF)) {
            if (this.reappearing && this.visibilityAnimation.clampedValue() > REAPPEAR_END_THRESHOLD) {
               this.reappearing = false;
            }

            boolean useReveal = this.requestedVisible && !this.reappearing;
            float height = this.height;
            float savedReveal = backend.revealProgress();
            float savedAlpha = backend.alpha();
            float savedBlur = backend.blur();
            backend.pushScale(
               x + SCALE_CENTER_X,
               y + height / 2.0F,
               useReveal ? ENTRANCE_SCALE_BASE + ENTRANCE_SCALE_RANGE * visibility : EXIT_SCALE_BASE + EXIT_SCALE_RANGE * visibility
            );
            if (useReveal) {
               backend.setReveal(
                  Math.min(savedReveal, visibility),
                  x,
                  y,
                  REVEAL_WIDTH,
                  height
               );
            } else {
               backend.setAlpha(savedAlpha * visibility);
               backend.setBlur(
                  savedBlur + (1.0F - visibility) * (1.0F - visibility) * EXIT_BLUR_RANGE
               );
            }

            boolean restoreAfterFailure = false /* VF: Semaphore variable */;

            try {
               restoreAfterFailure = true;
               this.renderContent(
                  backend,
                  x,
                  y,
                  nowMillis,
                  hovered,
                  hoveredPart
               );
               restoreAfterFailure = false;
            } finally {
               if (restoreAfterFailure) {
                  if (useReveal) {
                     backend.setReveal(savedReveal, x, y, CLEANUP_REVEAL_WIDTH, height);
                  } else {
                     backend.setBlur(savedBlur);
                     backend.setAlpha(savedAlpha);
                  }

                  backend.popTransform();
               }
            }

            if (useReveal) {
               backend.setReveal(savedReveal, x, y, RESTORE_REVEAL_WIDTH, height);
            } else {
               backend.setBlur(savedBlur);
               backend.setAlpha(savedAlpha);
            }

            backend.popTransform();
         }
      }

      public sg.NotificationCardRenderer.Card withIconAndColor(int iconCode, int accentColor) {
         this.iconCode = iconCode;
         this.accentColor = accentColor;
         return this;
      }

      void initializeLayoutAnimations(sg.UiRenderBackend backend) {
         this.updateTextLayout(backend);
         this.contentHeightAnimation.snapTo(this.targetContentHeight);
         this.titleOffsetAnimation.snapTo(titleOffsetForLineCount(this.wrappedDescriptionLines.size()));
         this.actionRevealAnimation.snapTo(this.actionText.isEmpty() ? 0.0F : 1.0F);
         this.progressRevealAnimation.snapTo(this.progress >= 0.0F ? 1.0F : 0.0F);
         if (this.progress >= 0.0F) {
            this.progressAnimation.snapTo(Math.max(0.0F, Math.min(1.0F, this.progress)));
         }

         this.visibleDescriptionLines.clear();
         this.visibleDescriptionLines.addAll(this.wrappedDescriptionLines);

         for (int lineIndex = 0; lineIndex < 2; lineIndex++) {
            this.descriptionTransitions[lineIndex].setText(lineIndex < this.wrappedDescriptionLines.size() ? this.wrappedDescriptionLines.get(lineIndex) : "");
         }
      }

      private static float contentHeightForLineCount(int lineCount) {
         return lineCount == 0 ? MIN_CONTENT_HEIGHT : Math.max(EMPTY_CONTENT_HEIGHT, DESCRIPTION_FIRST_LINE_HEIGHT + (lineCount - 1) * DESCRIPTION_LINE_HEIGHT + DESCRIPTION_BOTTOM_PADDING);
      }

      private static float titleOffsetForLineCount(int lineCount) {
         return lineCount == 0 ? EMPTY_TITLE_OFFSET : DESCRIPTION_TITLE_OFFSET;
      }

      Card(String id, long insertionOrder) {
         this.copiedAtMillis = INITIAL_COPIED_TIME;
         this.layoutAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
         this.visibilityAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, 1.0F);
         this.hoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
         this.actionHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
         this.closeHoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F);
         this.copiedFeedbackAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_400MS, 0.0F);
         this.progressAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_260MS);
         this.moduleToggleAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_380MS);
         this.contentHeightAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
         this.titleOffsetAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
         this.actionRevealAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
         this.progressRevealAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS);
         this.descriptionTransitions = new sg.UiTextTransition[]{new sg.UiTextTransition(sg.SpringFloatAnimation.UNDERDAMPED_300MS), new sg.UiTextTransition(sg.SpringFloatAnimation.UNDERDAMPED_300MS)};
         this.lastToggleState = -1;
         this.previousToggleState = -1;
         this.toggleChangedAtMillis = INITIAL_TOGGLE_TIME;
         this.wrappedDescriptionLines = new ArrayList<>(2);
         this.visibleDescriptionLines = new ArrayList<>(2);
         this.cachedDescriptionWidth = INITIAL_DESCRIPTION_WIDTH;
         this.displayTitle = "";
         this.cachedTitleWidth = INITIAL_TITLE_WIDTH;
         this.targetContentHeight = INITIAL_CONTENT_HEIGHT;
         this.id = id;
         this.insertionOrder = insertionOrder;
      }

      float visibility() {
         float layoutReveal = sg.NotificationCardRenderer.smoothstep((this.layoutAnimation.clampedValue() - REVEAL_LAYOUT_START) / REVEAL_LAYOUT_RANGE);
         return this.requestedVisible && !this.reappearing ? layoutReveal : this.visibilityAnimation.clampedValue();
      }

      private float titleCenterY() {
         return this.y + TITLE_TOP_PADDING + this.titleOffsetAnimation.value();
      }

      private float actionTopY() {
         return this.y + ACTION_CONTENT_PADDING + this.contentHeightAnimation.value() + ACTION_ROW_GAP;
      }

      public sg.NotificationCardRenderer.Card disableTextSelection() {
         this.textSelectionEnabled = false;
         return this;
      }

      private static void renderScaledIcon(
         sg.UiRenderBackend backend,
         int iconCode,
         float centerX,
         float centerY,
         float size,
         float scale,
         int color
      ) {
         if (color >>> 24 != 0) {
            backend.pushScale(centerX, centerY, scale);
            sg.HudWidgetPrimitives.renderIcon(
               backend,
               iconCode,
               centerX - size / 2.0F,
               centerY,
               size,
               color
            );
            backend.popTransform();
         }
      }

      private void renderModuleToggle(
         sg.UiRenderBackend backend, float x, float y, long nowMillis
      ) {
         if (this.moduleToggleState != this.lastToggleState) {
            this.previousToggleState = this.lastToggleState < 0 ? 1 - this.moduleToggleState : this.lastToggleState;
            if (this.lastToggleState < 0) {
               this.moduleToggleAnimation.snapTo(this.previousToggleState);
            }

            this.lastToggleState = this.moduleToggleState;
            this.toggleChangedAtMillis = nowMillis;
         }

         int displayState = nowMillis - this.toggleChangedAtMillis < TOGGLE_TRANSITION_DELAY_MILLIS ? this.previousToggleState : this.moduleToggleState;
         sg.WatermarkHudRenderer.drawSwitch(backend, x, y, this.moduleToggleAnimation.update(displayState), 1.0F, TOGGLE_KNOB_SCALE);
      }

      public sg.NotificationCardRenderer.Card disableInteractions() {
         this.closeEnabled = false;
         this.textSelectionEnabled = false;
         return this;
      }

      private void renderContent(
         sg.UiRenderBackend backend,
         float x,
         float y,
         long nowMillis,
         boolean hovered,
         sg.NotificationCardRenderer.Part hoveredPart
      ) {
         float hoverProgress = Math.max(0.0F, Math.min(1.0F, this.hoverAnimation.update(hovered && this.requestedVisible ? 1.0F : 0.0F)));
         float actionHoverProgress = Math.max(0.0F, Math.min(1.0F, this.actionHoverAnimation.update(hoveredPart == sg.NotificationCardRenderer.Part.ACTION ? 1.0F : 0.0F)));
         float closeHoverProgress = Math.max(0.0F, Math.min(1.0F, this.closeHoverAnimation.update(hoveredPart == sg.NotificationCardRenderer.Part.CLOSE ? 1.0F : 0.0F)));
         float copiedProgress = Math.max(0.0F, Math.min(1.0F, this.copiedFeedbackAnimation.update(nowMillis - this.copiedAtMillis < COPIED_FEEDBACK_DURATION_MILLIS ? 1.0F : 0.0F)));
         sg.HudWidgetPrimitives.renderBackground(backend, x, y, BACKGROUND_WIDTH, this.height);
         float topY = y + TOP_PADDING;
         this.renderLeadingIcon(backend, x + ICON_LEFT_PADDING, topY, ICON_SIZE, copiedProgress);
         float textX = contentLeftX(x);
         float rightX = contentRightX(x);
         float titleY = topY + this.titleOffsetAnimation.value();
         float savedTextSlant = backend.textSlant();
         backend.setTextSlant(TITLE_TEXT_SLANT);
         sg.HudWidgetPrimitives.renderText(backend, this.displayTitle, textX, titleY, TITLE_RENDER_FONT_SIZE, -1);
         backend.setTextSlant(savedTextSlant);

         for (int lineIndex = 0; lineIndex < 2; lineIndex++) {
            String line = lineIndex < this.visibleDescriptionLines.size() ? this.visibleDescriptionLines.get(lineIndex) : "";
            if (!line.isEmpty() || !this.descriptionTransitions[lineIndex].text().isEmpty() || this.descriptionTransitions[lineIndex].isTransitioning()) {
               this.descriptionTransitions[lineIndex]
                  .draw(
                     backend,
                     line,
                     textX,
                     sg.UiTextHelpers.centerToBaselineY(titleY + DESCRIPTION_Y_OFFSET + lineIndex * DESCRIPTION_ROW_GAP, DESCRIPTION_BASELINE_FONT_SIZE),
                     DESCRIPTION_RENDER_FONT_SIZE,
                     DESCRIPTION_COLOR,
                     0
                  );
            }
         }

         if (this.moduleToggleState >= 0) {
            this.renderModuleToggle(backend, rightX - TOGGLE_RIGHT_OFFSET, titleY, nowMillis);
         }

         if (this.closeEnabled && hoverProgress > CLOSE_HOVER_VISIBILITY_THRESHOLD) {
            int closeColor = sg.UiTheme.blendArgb(CLOSE_COLOR, -1, closeHoverProgress);
            sg.HudWidgetPrimitives.renderIcon(
               backend,
               90,
               rightX - CLOSE_ICON_OFFSET,
               titleY,
               CLOSE_ICON_SIZE,
               sg.UiTheme.multiplyAlpha(closeColor, hoverProgress)
            );
         }

         float actionProgress = this.actionRevealAnimation.clampedValue();
         float actionBaseY = topY + this.contentHeightAnimation.value();
         if (actionProgress > ACTION_VISIBILITY_CUTOFF && !this.actionText.isEmpty()) {
            boolean clipAction = this.actionRevealAnimation.isAnimating();
            if (clipAction) {
               backend.setClip(x, y, ACTION_CLIP_WIDTH, this.height, 0.0F);
            }

            float savedAlpha = backend.alpha();
            backend.setAlpha(savedAlpha * sg.NotificationCardRenderer.smoothstep((actionProgress - ACTION_ALPHA_START) / ACTION_ALPHA_RANGE));
            this.renderActionButton(backend, x + ACTION_RENDER_LEFT_PADDING, actionBaseY + ACTION_RENDER_Y_GAP, ACTION_RENDER_WIDTH, actionHoverProgress);
            backend.setAlpha(savedAlpha);
            if (clipAction) {
               backend.clearClip();
            }
         }

         actionBaseY += ACTION_LAYOUT_HEIGHT * actionProgress;
         float progressReveal = this.progressRevealAnimation.clampedValue();
         if (this.progress >= 0.0F) {
            this.progressAnimation.update(Math.max(0.0F, Math.min(1.0F, this.progress)));
         }

         if (progressReveal > PROGRESS_VISIBILITY_CUTOFF) {
            sg.HudWidgetPrimitives.renderProgressBar(
               backend,
               x + PROGRESS_LEFT_PADDING,
               actionBaseY + PROGRESS_Y_OFFSET,
               PROGRESS_WIDTH,
               2.0F,
               this.progressAnimation.value(),
               this.accentColor,
               progressReveal,
               PROGRESS_BACKGROUND_ALPHA
            );
         }
      }

      private void renderActionButton(
         sg.UiRenderBackend backend,
         float x,
         float y,
         float width,
         float hoverProgress
      ) {
         backend.drawRoundedRect(
            x,
            y,
            width,
            ACTION_BUTTON_RENDER_HEIGHT,
            ACTION_BUTTON_RADIUS,
            sg.UiTheme.blendArgb(ACTION_BUTTON_BACKGROUND, sg.UiTheme.multiplyAlpha(this.accentColor, ACTION_BUTTON_ACCENT_ALPHA), hoverProgress)
         );
         backend.drawRoundedStroke(
            x,
            y,
            width,
            ACTION_STROKE_HEIGHT,
            ACTION_STROKE_RADIUS,
            1.0F,
            sg.UiTheme.blendArgb(ACTION_BUTTON_STROKE, sg.UiTheme.multiplyAlpha(this.accentColor, ACTION_BUTTON_STROKE_ACCENT_ALPHA), hoverProgress)
         );
         float textWidth = backend.textWidth(this.actionText, ACTION_TEXT_MEASURE_SIZE);
         float iconGap = this.actionIconCode != 0 ? ACTION_ICON_TEXT_GAP : 0.0F;
         float textX = x + (width - iconGap - textWidth) / 2.0F;
         float centerY = y + ACTION_TEXT_Y_OFFSET;
         if (this.actionIconCode != 0) {
            sg.HudWidgetPrimitives.renderIcon(
               backend,
               this.actionIconCode,
               textX,
               centerY,
               ACTION_ICON_SIZE,
               sg.UiTheme.tintTowardWhite(this.accentColor, ACTION_ICON_TINT_BASE + ACTION_ICON_HOVER_TINT * hoverProgress)
            );
            textX += iconGap;
         }

         float savedTextSlant = backend.textSlant();
         backend.setTextSlant(ACTION_TEXT_SLANT);
         sg.HudWidgetPrimitives.renderText(backend, this.actionText, textX, centerY, ACTION_TEXT_FONT_SIZE, -1);
         backend.setTextSlant(savedTextSlant);
      }

      private void renderLeadingIcon(
         sg.UiRenderBackend backend,
         float x,
         float y,
         float size,
         float copiedProgress
      ) {
         int accentColor = sg.UiTheme.blendArgb(this.accentColor, COPIED_ICON_COLOR, copiedProgress);

         int iconColor = switch (sg.NotificationCardRenderer.iconStyle) {
            case 0 -> {
               backend.drawTwoColorRoundedRect(
                  x,
                  y,
                  size,
                  size,
                  GRADIENT_ICON_RADIUS,
                  sg.UiTheme.tintTowardWhite(accentColor, GRADIENT_ICON_TINT),
                  accentColor
               );
               backend.drawRoundedStroke(x, y, size, size, GRADIENT_ICON_STROKE_RADIUS, 1.0F, GRADIENT_ICON_STROKE_COLOR);
               yield this.accentColor == -13312 ? WARNING_ICON_FOREGROUND : -1;
            }
            case 1 -> {
               backend.drawRoundedRect(x, y, size, size, DARK_ICON_RADIUS, DARK_ICON_BACKGROUND);
               backend.drawRoundedStroke(x, y, size, size, DARK_ICON_STROKE_RADIUS, 1.0F, DARK_ICON_STROKE_COLOR);
               yield accentColor;
            }
            default -> {
               backend.drawTwoColorRoundedRect(
                  x,
                  y,
                  size,
                  size,
                  WHITE_ICON_RADIUS,
                  sg.UiTheme.multiplyAlpha(accentColor, TINTED_ICON_TOP_ALPHA),
                  sg.UiTheme.multiplyAlpha(accentColor, TINTED_ICON_BOTTOM_ALPHA)
               );
               backend.drawRoundedStroke(
                  x,
                  y,
                  size,
                  size,
                  TINTED_ICON_STROKE_RADIUS,
                  1.0F,
                  sg.UiTheme.multiplyAlpha(accentColor, TINTED_ICON_STROKE_ALPHA)
               );
               yield sg.UiTheme.tintTowardWhite(accentColor, TINTED_ICON_FOREGROUND_TINT);
            }
            case 3 -> {
               backend.drawRoundedRect(x, y, size, size, TINTED_ICON_RADIUS, -1);
               yield accentColor;
            }
         };
         float glyphSize = size * ICON_GLYPH_SIZE_FACTOR;
         float centerX = x + size / 2.0F;
         float centerY = y + size / 2.0F;
         int copiedIconColor = sg.NotificationCardRenderer.iconStyle == 0 ? -1 : (sg.NotificationCardRenderer.iconStyle == 2 ? sg.UiTheme.tintTowardWhite(COPIED_TINTED_ICON_COLOR, COPIED_TINTED_ICON_TINT) : COPIED_DARK_ICON_COLOR);
         if (copiedProgress < COPIED_REPLACE_END) {
            renderScaledIcon(
               backend,
               this.iconCode,
               centerX,
               centerY,
               glyphSize,
               1.0F - COPIED_ORIGINAL_SCALE_SHRINK * copiedProgress,
               sg.UiTheme.multiplyAlpha(iconColor, 1.0F - sg.NotificationCardRenderer.smoothstep(copiedProgress / COPIED_ORIGINAL_FADE_RANGE))
            );
         }

         if (copiedProgress > COPIED_ICON_APPEAR_START) {
            renderScaledIcon(
               backend,
               88,
               centerX,
               centerY,
               glyphSize,
               COPIED_ICON_SCALE_BASE + COPIED_ICON_SCALE_RANGE * copiedProgress,
               sg.UiTheme.multiplyAlpha(copiedIconColor, sg.NotificationCardRenderer.smoothstep((copiedProgress - COPIED_ICON_FADE_ORIGIN) / COPIED_ICON_FADE_RANGE))
            );
         }
      }

      void resetContent() {
         this.iconCode = 117;
         this.accentColor = sg.UiTheme.accentColor;
         this.title = "";
         this.description = "";
         this.actionText = "";
         this.actionIconCode = 0;
         this.progress = HIDDEN_PROGRESS;
         this.moduleToggleState = -1;
         this.closeEnabled = true;
         this.textSelectionEnabled = true;
      }

      public sg.NotificationCardRenderer.Card withProgress(float progress) {
         this.progress = progress;
         return this;
      }

      private void updateTextLayout(sg.UiRenderBackend backend) {
         float descriptionWidth = DESCRIPTION_MAX_WIDTH;
         if (!this.description.equals(this.cachedDescription) || descriptionWidth != this.cachedDescriptionWidth) {
            this.cachedDescription = this.description;
            this.cachedDescriptionWidth = descriptionWidth;
            this.wrapDescription(backend, this.description, descriptionWidth);
         }

         this.targetContentHeight = contentHeightForLineCount(this.wrappedDescriptionLines.size());
         float titleWidth = descriptionWidth - (this.closeEnabled ? CLOSE_TITLE_WIDTH_RESERVE : 0.0F) - (this.moduleToggleState >= 0 ? TOGGLE_TITLE_WIDTH_RESERVE : 0.0F);
         if (!this.title.equals(this.cachedTitle) || titleWidth != this.cachedTitleWidth) {
            this.cachedTitle = this.title;
            this.cachedTitleWidth = titleWidth;
            this.displayTitle = sg.UiTextHelpers.ellipsize(backend, this.title, TITLE_FONT_SIZE, titleWidth);
         }
      }

      private static float contentLeftX(float x) {
         return x + CONTENT_LEFT_PADDING + CONTENT_ICON_SIZE + CONTENT_ICON_TEXT_GAP;
      }

      public sg.NotificationCardRenderer.Card withModuleToggle(boolean enabled) {
         this.moduleToggleState = enabled ? 1 : 0;
         this.closeEnabled = false;
         return this;
      }

      private static String[] attachDashesToPreviousWord(String[] words) {
         int outputCount = 0;

         for (int wordIndex = 0; wordIndex < words.length; wordIndex++) {
            boolean isDash = words[wordIndex].equals(EM_DASH)
               || words[wordIndex].equals(EN_DASH);
            if (isDash && outputCount > 0) {
               words[outputCount - 1] = words[outputCount - 1]
                  + " "
                  + words[wordIndex];
            } else {
               words[outputCount++] = words[wordIndex];
            }
         }

         return outputCount == words.length
            ? words
            : Arrays.copyOf(words, outputCount);
      }

      private static float contentRightX(float x) {
         return x + CONTENT_RIGHT_WIDTH - CONTENT_RIGHT_PADDING;
      }

      sg.NotificationCardRenderer.Part hitTestPart(float x, float mouseX, float mouseY) {
         if (!this.actionText.isEmpty() && this.actionRevealAnimation.clampedValue() > ACTION_HIT_VISIBILITY_THRESHOLD) {
            float actionY = this.actionTopY();
            if (mouseY >= actionY
               && mouseY <= actionY + ACTION_BUTTON_HEIGHT
               && mouseX >= x + ACTION_LEFT_PADDING
               && mouseX <= contentRightX(x)) {
               return sg.NotificationCardRenderer.Part.ACTION;
            }
         }

         float titleY = this.titleCenterY();
         if (this.closeEnabled) {
            float closeX = contentRightX(x) - CLOSE_CENTER_X_OFFSET;
            if (Math.abs(mouseX - closeX) <= CLOSE_HIT_HALF_WIDTH && Math.abs(mouseY - titleY) <= CLOSE_HIT_HALF_HEIGHT) {
               return sg.NotificationCardRenderer.Part.CLOSE;
            }
         }

         float descriptionY = titleY + DESCRIPTION_BASELINE_OFFSET;
         return this.textSelectionEnabled
               && !this.visibleDescriptionLines.isEmpty()
               && mouseX >= contentLeftX(x)
               && mouseX <= contentRightX(x)
               && mouseY >= descriptionY - DESCRIPTION_HIT_HALF_HEIGHT
               && mouseY <= descriptionY + (this.visibleDescriptionLines.size() - DESCRIPTION_HALF_LINE) * DESCRIPTION_HIT_LINE_HEIGHT
            ? sg.NotificationCardRenderer.Part.TEXT
            : sg.NotificationCardRenderer.Part.CARD;
      }

      public sg.NotificationCardRenderer.Card withAction(String actionText, int actionIconCode) {
         this.actionText = actionText == null ? "" : actionText;
         this.actionIconCode = actionIconCode;
         return this;
      }

      float[] getPartAnchor(float x, sg.NotificationCardRenderer.Part part) {
         float titleY = this.titleCenterY();

         return switch (part) {
            case ACTION -> new float[]{x + ACTION_CENTER_X, this.actionTopY() + ACTION_CENTER_Y_OFFSET};
            case CLOSE -> new float[]{contentRightX(x) - CLOSE_ANCHOR_X_OFFSET, titleY};
            case TEXT -> new float[]{(contentLeftX(x) + contentRightX(x)) / 2.0F, titleY + TEXT_ANCHOR_Y_OFFSET};
            default -> new float[]{x + CARD_CENTER_X, this.y + this.height / 2.0F};
         };
      }

      public sg.NotificationCardRenderer.Card withTitle(String title) {
         this.title = title == null ? "" : title;
         return this;
      }

      float measureAndAnimateHeight(sg.UiRenderBackend backend) {
         this.updateTextLayout(backend);
         float targetHeight = this.targetContentHeight;
         boolean textTransitionHeld = Math.min(this.descriptionTransitions[0].progress(), this.descriptionTransitions[1].progress()) < TEXT_TRANSITION_HOLD_THRESHOLD;
         float targetContentHeight;
         float targetTitleOffset;
         if (!this.wrappedDescriptionLines.equals(this.visibleDescriptionLines)) {
            if (this.visibleDescriptionLines.isEmpty()) {
               targetTitleOffset = DESCRIPTION_APPEAR_OFFSET;
               targetContentHeight = Math.max(targetHeight, this.contentHeightAnimation.target());
               if (this.titleOffsetAnimation.value() <= DESCRIPTION_COMMIT_OFFSET && this.contentHeightAnimation.value() >= targetHeight - CONTENT_COMMIT_TOLERANCE) {
                  this.visibleDescriptionLines.clear();
                  this.visibleDescriptionLines.addAll(this.wrappedDescriptionLines);
               }
            } else {
               this.visibleDescriptionLines.clear();
               this.visibleDescriptionLines.addAll(this.wrappedDescriptionLines);
               targetTitleOffset = this.titleOffsetAnimation.target();
               targetContentHeight = Math.max(targetHeight, this.contentHeightAnimation.target());
            }
         } else if (textTransitionHeld) {
            targetTitleOffset = this.titleOffsetAnimation.target();
            targetContentHeight = Math.max(targetHeight, this.contentHeightAnimation.target());
         } else {
            targetTitleOffset = titleOffsetForLineCount(this.wrappedDescriptionLines.size());
            targetContentHeight = targetHeight;
         }

         float contentHeight = this.contentHeightAnimation.update(targetContentHeight);
         this.titleOffsetAnimation.update(targetTitleOffset);
         float actionProgress = Math.max(0.0F, Math.min(1.0F, this.actionRevealAnimation.update(this.actionText.isEmpty() ? 0.0F : 1.0F)));
         float progressReveal = Math.max(0.0F, Math.min(1.0F, this.progressRevealAnimation.update(this.progress >= 0.0F ? 1.0F : 0.0F)));
         return VERTICAL_PADDING + contentHeight + ACTION_ROW_HEIGHT * actionProgress + PROGRESS_ROW_HEIGHT * progressReveal;
      }

      public sg.NotificationCardRenderer.Card withCopiedAtMillis(long copiedAtMillis) {
         this.copiedAtMillis = copiedAtMillis;
         return this;
      }
   }

   public record Hit(String id, sg.NotificationCardRenderer.Part part) {
      public static final sg.NotificationCardRenderer.Hit NONE = new sg.NotificationCardRenderer.Hit(null, sg.NotificationCardRenderer.Part.NONE);
   }

   public enum Part {
      NONE,
      CARD,
      ACTION,
      CLOSE,
      TEXT;
   }
}

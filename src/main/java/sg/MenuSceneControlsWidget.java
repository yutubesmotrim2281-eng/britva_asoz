package sg;

import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class MenuSceneControlsWidget extends AbstractWidget {
   public static final float DEFAULT_WIDTH = 264.0F;
   public static final float DEFAULT_HEIGHT = 132.0F;
   private static final float floatValue64 = 12.0F;
   private static final float floatValue63 = 12.0F;
   private static final float floatValue67 = 30.0F;
   private static final float floatValue61 = 52.0F;
   private static final float floatValue59 = 32.0F;
   private static final float floatValue66 = 94.0F;
   private static final float floatValue56 = 26.0F;
   private static final float floatValue57 = 16.0F;
   private static final float floatValue68 = 8.0F;
   private static final int[] TIME_GRADIENT_COLORS = new int[]{
      sg.MenuSceneControlsWidget.GRADIENT_MIDNIGHT_START, sg.MenuSceneControlsWidget.GRADIENT_DAWN, sg.MenuSceneControlsWidget.GRADIENT_NOON, sg.MenuSceneControlsWidget.GRADIENT_DUSK, sg.MenuSceneControlsWidget.GRADIENT_MIDNIGHT_END
   };
   private static final int[] TIME_OF_DAY_COLORS = new int[]{
      sg.MenuSceneControlsWidget.MORNING_BUTTON_COLOR, sg.MenuSceneControlsWidget.DAY_BUTTON_COLOR, sg.MenuSceneControlsWidget.EVENING_BUTTON_COLOR, sg.MenuSceneControlsWidget.NIGHT_BUTTON_COLOR
   };
   private static long appearanceStartMillis;
   private final int appearanceIndex;
   private final sg.UiMotion.Spring seasonSpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring timeOfDaySpring = new sg.UiMotion.Spring(sg.UiMotion.BOUNCY_CURVE);
   private final sg.UiMotion.Spring dragSpring = new sg.UiMotion.Spring(sg.UiMotion.ELASTIC_CURVE, 0.0F);
   private final sg.TextWipeTransition timeOfDayLabelTransition = new sg.TextWipeTransition();
   private static final long WRAP_DURATION_MILLIS = 260L;
   private static final float WRAP_DISTANCE = 0.055F;
   private float seasonPosition;
   private float timeOfDayPosition;
   private float dragAmount;
   private boolean draggingTime;
   private float previousTimeFraction;
   private long wrapStartMillis;
   private float wrapDirection;
   private static final String WIDGET_LABEL = "Scene";
   private static final float INITIAL_TIME_FRACTION = -1.0F;
   private static final long INITIAL_WRAP_START = -1L;
   private static final float UNAVAILABLE_ALPHA = 0.55F;
   private static final float PANEL_RADIUS = 22.0F;
   private static final float PANEL_SHADOW_ALPHA = 0.12F;
   private static final int PANEL_COLOR = 738197503;
   private static final float SEASON_LEFT_PADDING = 12.0F;
   private static final float SEASON_TOP = 12.0F;
   private static final float SEASON_HORIZONTAL_PADDING = 24.0F;
   private static final float SEASON_ROW_HEIGHT = 30.0F;
   private static final float TIME_LABEL_TOP = 52.0F;
   private static final float CLOCK_TEXT_SIZE = 22.0F;
   private static final float CLOCK_LEFT_PADDING = 12.0F;
   private static final float CLOCK_ROW_HEIGHT = 32.0F;
   private static final int CLOCK_COLOR = -788742;
   private static final String SCENE_CHANGING_LABEL = "меняется…";
   private static final float TIME_NAME_LEFT_PADDING = 12.0F;
   private static final float TIME_NAME_CLOCK_GAP = 8.0F;
   private static final float TIME_NAME_ROW_HEIGHT = 32.0F;
   private static final float TIME_NAME_VERTICAL_SIZE = 11.0F;
   private static final float TIME_NAME_Y_OFFSET = 3.0F;
   private static final float TIME_NAME_TEXT_SIZE = 11.0F;
   private static final int TIME_NAME_COLOR = -3551014;
   private static final float TIME_BUTTON_RIGHT_PADDING = 12.0F;
   private static final float TIME_BUTTON_ROW_HEIGHT = 32.0F;
   private static final float SLIDER_LEFT_PADDING = 12.0F;
   private static final float SLIDER_TOP = 94.0F;
   private static final float SLIDER_HORIZONTAL_PADDING = 24.0F;
   private static final float SLIDER_HEIGHT = 26.0F;
   private static final float SEASON_SELECTED_PADDING = 3.0F;
   private static final float SEASON_TRACK_RADIUS = 10.0F;
   private static final int SEASON_TRACK_COLOR = 536870911;
   private static final float SEASON_SELECTED_RADIUS = 7.5F;
   private static final int SEASON_SELECTED_COLOR = 1308622847;
   private static final float SEASON_TEXT_SIZE = 11.0F;
   private static final int SEASON_HOVER_TEXT_COLOR = -788742;
   private static final int SEASON_IDLE_TEXT_COLOR = -3551014;
   private static final int SEASON_SELECTED_TEXT_COLOR = -788742;
   private static final float SEASON_SELECTED_THRESHOLD = 0.5F;
   private static final float TIME_BUTTON_DIAMETER = 16.0F;
   private static final float TIME_BUTTON_GAP = 8.0F;
   private static final float TIME_BUTTON_COUNT_WIDTH = 4.0F;
   private static final float TIME_BUTTON_GAP_COUNT = 3.0F;
   private static final float TIME_BUTTON_HOVER_RADIUS_FACTOR = 0.42F;
   private static final float TIME_BUTTON_BASE_SCALE = 0.78F;
   private static final float TIME_BUTTON_ACTIVE_SCALE = 0.22F;
   private static final float TIME_BUTTON_HOVER_AMOUNT = 0.6F;
   private static final float TIME_BUTTON_SELECTED_THRESHOLD = 0.5F;
   private static final float TIME_BUTTON_IDLE_ALPHA = 0.75F;
   private static final float TIME_BUTTON_RING_THRESHOLD = 0.01F;
   private static final float TIME_BUTTON_RING_EXPANSION = 7.0F;
   private static final int TIME_BUTTON_RING_TRANSPARENT_WHITE = 16777215;
   private static final float TIME_GRADIENT_SEGMENTS = 4.0F;
   private static final float TIME_GRADIENT_START_ALPHA = 0.8F;
   private static final float TIME_GRADIENT_END_ALPHA = 0.8F;
   private static final float TIME_GRADIENT_OVERLAP = 0.5F;
   private static final int SLIDER_STROKE_COLOR = 318767103;
   private static final long SLIDER_DAY_OFFSET_TICKS = 6000L;
   private static final long SLIDER_DAY_TICKS = 24000L;
   private static final float SLIDER_DAY_TICKS_FLOAT = 24000.0F;
   private static final float SLIDER_THUMB_INSET = 6.0F;
   private static final float SLIDER_DRAG_GROWTH = 4.0F;
   private static final float WRAP_DURATION_FLOAT = 260.0F;
   private static final long NO_WRAP_START = -1L;
   private static final float OUTGOING_WRAP_DISTANCE = 0.055F;
   private static final float INCOMING_WRAP_DISTANCE = 0.055F;
   private static final float NEGATIVE_WRAP_THRESHOLD = -0.5F;
   private static final float POSITIVE_WRAP_THRESHOLD = 0.5F;
   private static final float NEGATIVE_WRAP_DIRECTION = -1.0F;
   private static final float MIN_THUMB_ALPHA = 0.004F;
   private static final int THUMB_SHADOW_COLOR = 1073741824;
   private static final float THUMB_SHADOW_OFFSET = 1.5F;
   private static final long CLOCK_DAY_OFFSET_TICKS = 6000L;
   private static final long CLOCK_DAY_TICKS = 24000L;
   private static final long CLOCK_MINUTES_PER_DAY = 1440L;
   private static final long CLOCK_TICKS_PER_DAY = 24000L;
   private static final String CLOCK_FORMAT = "%02d:%02d";
   private static final long CLOCK_MINUTES_PER_HOUR = 60L;
   private static final long CLOCK_MINUTE_MODULUS = 60L;
   private static final float HIT_LEFT_PADDING = 12.0F;
   private static final float HIT_RIGHT_PADDING = 12.0F;
   private static final float SLIDER_HIT_TOP = 94.0F;
   private static final float SLIDER_HIT_TOP_PADDING = 3.0F;
   private static final float SLIDER_HIT_BOTTOM = 120.0F;
   private static final float SLIDER_HIT_BOTTOM_PADDING = 3.0F;
   private static final float SEASON_HIT_TOP = 12.0F;
   private static final float SEASON_HIT_BOTTOM = 42.0F;
   private static final float SEASON_HIT_HORIZONTAL_PADDING = 24.0F;
   private static final float SEASON_COUNT = 4.0F;
   private static final float SEASON_HIT_LEFT_PADDING = 12.0F;
   private static final float TIME_BUTTON_HIT_TOP = 52.0F;
   private static final float TIME_BUTTON_HIT_BOTTOM = 84.0F;
   private static final float TIME_BUTTON_HIT_DIAMETER = 16.0F;
   private static final float TIME_BUTTON_HIT_GAP = 8.0F;
   private static final float TIME_BUTTON_HIT_RIGHT_PADDING = 12.0F;
   private static final float TIME_BUTTON_HIT_COUNT = 4.0F;
   private static final float TIME_BUTTON_HIT_GAP_COUNT = 3.0F;
   private static final float TIME_BUTTON_HIT_CENTER_Y = 68.0F;
   private static final float TIME_BUTTON_CLICK_RADIUS_FACTOR = 0.42F;
   private static final float DRAG_THUMB_DIAMETER = 26.0F;
   private static final float DRAG_LEFT_PADDING = 12.0F;
   private static final float DRAG_HORIZONTAL_PADDING = 24.0F;
   private static final long MAX_MINUTE_OF_DAY = 1439L;
   private static final float DRAG_MINUTES_PER_DAY_FLOAT = 1440.0F;
   private static final long DRAG_TICKS_PER_DAY = 24000L;
   private static final long DRAG_MINUTES_PER_DAY = 1440L;
   private static final long DRAG_DAY_OFFSET_TICKS = 6000L;
   private static final long DRAG_DAY_TICK_MODULUS = 24000L;
   private static final int GRADIENT_MIDNIGHT_START = -13351558;
   private static final int GRADIENT_DAWN = -874651;
   private static final int GRADIENT_NOON = -7420417;
   private static final int GRADIENT_DUSK = -1144221;
   private static final int GRADIENT_MIDNIGHT_END = -13351558;
   private static final int MORNING_BUTTON_COLOR = -608390;
   private static final int DAY_BUTTON_COLOR = -7420417;
   private static final int EVENING_BUTTON_COLOR = -1144221;
   private static final int NIGHT_BUTTON_COLOR = -12628346;

   public static void setAppearanceStart(long startMillis) {
      appearanceStartMillis = startMillis;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput output) {
   }

   private void updateTimeWrap(float timeFraction) {
      if (this.previousTimeFraction >= 0.0F && !this.draggingTime) {
         float delta = timeFraction - this.previousTimeFraction;
         if (delta < NEGATIVE_WRAP_THRESHOLD || delta > POSITIVE_WRAP_THRESHOLD) {
            this.wrapStartMillis = Util.getMillis();
            this.wrapDirection = delta < 0.0F ? 1.0F : NEGATIVE_WRAP_DIRECTION;
         }
      }

      this.previousTimeFraction = timeFraction;
   }

   @Override
   protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
      if (this.draggingTime) {
         this.dragTimeTo(mouseX);
      }
   }

   private static String formatClock(long timeTicks) {
      long minutes = Math.floorMod(timeTicks + CLOCK_DAY_OFFSET_TICKS, CLOCK_DAY_TICKS) * CLOCK_MINUTES_PER_DAY / CLOCK_TICKS_PER_DAY;
      return String.format(Locale.ROOT, CLOCK_FORMAT, minutes / CLOCK_MINUTES_PER_HOUR, minutes % CLOCK_MINUTE_MODULUS);
   }

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      long now = Util.getMillis();
      float appearanceAlpha = sg.UiStyleMath.staggeredProgress(now - appearanceStartMillis, this.appearanceIndex);
      if (!(appearanceAlpha <= 0.0F)) {
         float scale = sg.UiRenderer.resolutionScale();
         float x = this.getX();
         float y = this.getY();
         float width = this.width;
         float height = this.height;
         boolean interactive = sg.MenuWorldManager.isSceneInteractive();
         float interactionAlpha = interactive ? 1.0F : UNAVAILABLE_ALPHA;
         sg.UiRenderer.drawFixedShadePanel(
            x,
            y,
            width,
            height,
            sg.CornerRadii.all(PANEL_RADIUS * scale),
            appearanceAlpha,
            PANEL_SHADOW_ALPHA,
            PANEL_COLOR
         );
         sg.MenuWorldSeason season = sg.MenuWorldManager.season();
         this.seasonPosition = this.seasonSpring.update(season.ordinal());
         this.drawSeasonSelector(
            x + SEASON_LEFT_PADDING * scale,
            y + SEASON_TOP * scale,
            width - SEASON_HORIZONTAL_PADDING * scale,
            SEASON_ROW_HEIGHT * scale,
            scale,
            appearanceAlpha,
            interactionAlpha,
            mouseX,
            mouseY
         );
         long timeTicks = sg.MenuWorldManager.timeTicks();
         sg.MenuWorldTimeOfDay timeOfDay = sg.MenuWorldManager.timeOfDay();
         this.timeOfDayPosition = this.timeOfDaySpring.update(timeOfDay.ordinal());
         float timeRowY = y + TIME_LABEL_TOP * scale;
         float clockSize = CLOCK_TEXT_SIZE * scale;
         String clockLabel = formatClock(timeTicks);
         sg.UiRenderer.drawText(
            clockLabel,
            x + CLOCK_LEFT_PADDING * scale + 2.0F * scale,
            timeRowY + (CLOCK_ROW_HEIGHT * scale - clockSize) / 2.0F,
            clockSize,
            sg.UiStyleMath.scaleAlpha(CLOCK_COLOR, appearanceAlpha)
         );
         String timeOfDayLabel = interactive ? timeOfDay.displayName() : SCENE_CHANGING_LABEL;
         this.timeOfDayLabelTransition
            .render(
               timeOfDayLabel,
               x
                  + TIME_NAME_LEFT_PADDING * scale
                  + TIME_NAME_CLOCK_GAP * scale
                  + sg.UiRenderer.textWidth(clockLabel, clockSize),
               timeRowY
                  + (TIME_NAME_ROW_HEIGHT * scale - TIME_NAME_VERTICAL_SIZE * scale) / 2.0F
                  + TIME_NAME_Y_OFFSET * scale,
               TIME_NAME_TEXT_SIZE * scale,
               sg.UiStyleMath.scaleAlpha(TIME_NAME_COLOR, appearanceAlpha),
               0
            );
         this.drawTimeOfDayButtons(
            x + width - TIME_BUTTON_RIGHT_PADDING * scale,
            timeRowY + TIME_BUTTON_ROW_HEIGHT * scale / 2.0F,
            scale,
            appearanceAlpha,
            interactionAlpha,
            mouseX,
            mouseY
         );
         this.dragAmount = this.dragSpring.update(this.draggingTime ? 1.0F : 0.0F);
         this.drawTimeSlider(
            timeTicks,
            x + SLIDER_LEFT_PADDING * scale,
            y + SLIDER_TOP * scale,
            width - SLIDER_HORIZONTAL_PADDING * scale,
            SLIDER_HEIGHT * scale,
            scale,
            appearanceAlpha
         );
      }
   }

   private void dragTimeTo(double mouseX) {
      float scale = sg.UiRenderer.resolutionScale();
      float thumbDiameter = DRAG_THUMB_DIAMETER * scale;
      float startX = this.getX() + DRAG_LEFT_PADDING * scale + thumbDiameter / 2.0F;
      float trackWidth = this.width - DRAG_HORIZONTAL_PADDING * scale - thumbDiameter;
      float fraction = Mth.clamp(((float)mouseX - startX) / trackWidth, 0.0F, 1.0F);
      long minute = Math.min(MAX_MINUTE_OF_DAY, (long)(fraction * DRAG_MINUTES_PER_DAY_FLOAT));
      long timeTicks = Math.floorMod(minute * DRAG_TICKS_PER_DAY / DRAG_MINUTES_PER_DAY - DRAG_DAY_OFFSET_TICKS, DRAG_DAY_TICK_MODULUS);
      sg.MenuWorldManager.setTimeTicks(timeTicks);
   }

   private void drawSeasonSelector(
      float x,
      float y,
      float width,
      float height,
      float scale,
      float alpha,
      float interactionAlpha,
      int mouseX,
      int mouseY
   ) {
      sg.MenuWorldSeason[] seasons = sg.MenuWorldSeason.values();
      float cellWidth = width / seasons.length;
      float padding = SEASON_SELECTED_PADDING * scale;
      sg.UiRenderer.drawRoundedRect(
         x,
         y,
         width,
         height,
         sg.CornerRadii.all(SEASON_TRACK_RADIUS * scale),
         sg.UiStyleMath.scaleAlpha(SEASON_TRACK_COLOR, alpha)
      );
      float selectedX = x + this.seasonPosition * cellWidth + padding;
      sg.UiRenderer.drawRoundedRect(
         selectedX,
         y + padding,
         cellWidth - padding * 2.0F,
         height - padding * 2.0F,
         sg.CornerRadii.all(SEASON_SELECTED_RADIUS * scale),
         sg.UiStyleMath.scaleAlpha(SEASON_SELECTED_COLOR, alpha * interactionAlpha)
      );
      float textSize = SEASON_TEXT_SIZE * scale;

      for (int index = 0; index < seasons.length; index++) {
         float selectedAmount = Mth.clamp(1.0F - Math.abs(this.seasonPosition - index), 0.0F, 1.0F);
         float cellX = x + cellWidth * index;
         boolean hovered = mouseX >= cellX
            && mouseX < cellX + cellWidth
            && mouseY >= y
            && mouseY < y + height;
         int textColor = sg.UiStyleMath.lerpColor(hovered ? SEASON_HOVER_TEXT_COLOR : SEASON_IDLE_TEXT_COLOR, SEASON_SELECTED_TEXT_COLOR, selectedAmount);
         sg.UiRenderer.drawCenteredText(
            seasons[index].displayName(),
            cellX + cellWidth / 2.0F,
            y + (height - textSize) / 2.0F,
            textSize,
            sg.UiStyleMath.scaleAlpha(
               textColor, alpha * (selectedAmount > SEASON_SELECTED_THRESHOLD ? 1.0F : interactionAlpha)
            )
         );
      }
   }

   @Override
   public void onRelease(double mouseX, double mouseY) {
      if (this.draggingTime) {
         sg.MenuWorldManager.saveSettings();
      }

      this.draggingTime = false;
   }

   private void drawTimeThumb(
      float centerX, float centerY, float diameter, float alpha, float scale
   ) {
      if (!(alpha <= MIN_THUMB_ALPHA)) {
         int thumbColor = sg.UiStyleMath.scaleAlpha(-1, alpha);
         int shadowColor = sg.UiStyleMath.scaleAlpha(THUMB_SHADOW_COLOR, alpha);
         sg.UiRenderer.drawEllipse(
            centerX - diameter / 2.0F,
            centerY - diameter / 2.0F + THUMB_SHADOW_OFFSET * scale,
            diameter,
            diameter,
            shadowColor,
            shadowColor,
            0.0F
         );
         sg.UiRenderer.drawEllipse(
            centerX - diameter / 2.0F,
            centerY - diameter / 2.0F,
            diameter,
            diameter,
            thumbColor,
            thumbColor,
            0.0F
         );
      }
   }

   private void drawTimeSlider(
      long timeTicks,
      float x,
      float y,
      float width,
      float height,
      float scale,
      float alpha
   ) {
      float radius = height / 2.0F;
      float segmentWidth = width / TIME_GRADIENT_SEGMENTS;

      for (int segmentIndex = 0; segmentIndex < 4; segmentIndex++) {
         float leftRadius = segmentIndex == 0 ? radius : 0.0F;
         float rightRadius = segmentIndex == 3 ? radius : 0.0F;
         int startColor = sg.UiStyleMath.scaleAlpha(TIME_GRADIENT_COLORS[segmentIndex], alpha * TIME_GRADIENT_START_ALPHA);
         int endColor = sg.UiStyleMath.scaleAlpha(TIME_GRADIENT_COLORS[segmentIndex + 1], alpha * TIME_GRADIENT_END_ALPHA);
         sg.UiRenderer.drawRoundedRect(
            x + segmentWidth * segmentIndex,
            y,
            segmentWidth + (segmentIndex == 3 ? 0.0F : TIME_GRADIENT_OVERLAP),
            height,
            sg.CornerRadii.of(
               leftRadius, leftRadius, rightRadius, rightRadius
            ),
            startColor,
            startColor,
            endColor,
            endColor
         );
      }

      sg.UiRenderer.drawInsetStroke(
         x,
         y,
         width,
         height,
         sg.CornerRadii.all(radius),
         1.0F,
         sg.UiStyleMath.scaleAlpha(SLIDER_STROKE_COLOR, alpha)
      );
      float timeFraction = (float)Math.floorMod(timeTicks + SLIDER_DAY_OFFSET_TICKS, SLIDER_DAY_TICKS) / SLIDER_DAY_TICKS_FLOAT;
      this.updateTimeWrap(timeFraction);
      float thumbDiameter = height
         - SLIDER_THUMB_INSET * scale
         + this.dragAmount * SLIDER_DRAG_GROWTH * scale;
      float trackWidth = width - height;
      float centerY = y + height / 2.0F;
      float wrapProgress = this.wrapStartMillis < 0L ? 1.0F : Mth.clamp((float)(Util.getMillis() - this.wrapStartMillis) / WRAP_DURATION_FLOAT, 0.0F, 1.0F);
      if (wrapProgress >= 1.0F) {
         this.wrapStartMillis = NO_WRAP_START;
      } else {
         float outgoingFraction = (this.wrapDirection > 0.0F ? 1.0F : 0.0F) + this.wrapDirection * wrapProgress * OUTGOING_WRAP_DISTANCE;
         this.drawTimeThumb(
            x + radius + trackWidth * outgoingFraction,
            centerY,
            thumbDiameter,
            alpha * (1.0F - wrapProgress) * (1.0F - wrapProgress),
            scale
         );
      }

      float incomingFraction = timeFraction - this.wrapDirection * (1.0F - wrapProgress) * INCOMING_WRAP_DISTANCE;
      this.drawTimeThumb(
         x + radius + trackWidth * incomingFraction,
         centerY,
         thumbDiameter,
         alpha * wrapProgress,
         scale
      );
   }

   public MenuSceneControlsWidget(
      int x, int y, int width, int height, int appearanceIndex
   ) {
      super(x, y, width, height, Component.literal(WIDGET_LABEL));
      this.previousTimeFraction = INITIAL_TIME_FRACTION;
      this.wrapStartMillis = INITIAL_WRAP_START;
      this.appearanceIndex = appearanceIndex;
      if (appearanceStartMillis == 0L) {
         appearanceStartMillis = Util.getMillis();
      }
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      float scale = sg.UiRenderer.resolutionScale();
      float x = this.getX();
      float y = this.getY();
      float width = this.width;
      float relativeY = (float)mouseY - y;
      float leftX = x + HIT_LEFT_PADDING * scale;
      float rightX = x + width - HIT_RIGHT_PADDING * scale;
      if (relativeY >= SLIDER_HIT_TOP * scale - SLIDER_HIT_TOP_PADDING * scale
         && relativeY <= SLIDER_HIT_BOTTOM * scale + SLIDER_HIT_BOTTOM_PADDING * scale
         && mouseX >= leftX
         && mouseX <= rightX) {
         this.draggingTime = true;
         this.dragTimeTo(mouseX);
      } else if (sg.MenuWorldManager.isSceneInteractive()) {
         if (relativeY >= SEASON_HIT_TOP * scale
            && relativeY <= SEASON_HIT_BOTTOM * scale
            && mouseX >= leftX
            && mouseX <= rightX) {
            float seasonWidth = (width - SEASON_HIT_HORIZONTAL_PADDING * scale) / SEASON_COUNT;
            int seasonIndex = Mth.clamp(
               (int)(((float)mouseX - x - SEASON_HIT_LEFT_PADDING * scale) / seasonWidth),
               0,
               3
            );
            sg.MenuWorldManager.selectSeason(sg.MenuWorldSeason.values()[seasonIndex]);
         } else {
            if (relativeY >= TIME_BUTTON_HIT_TOP * scale
               && relativeY <= TIME_BUTTON_HIT_BOTTOM * scale) {
               float buttonDiameter = TIME_BUTTON_HIT_DIAMETER * scale;
               float buttonGap = TIME_BUTTON_HIT_GAP * scale;
               float buttonStartX = x
                  + width
                  - TIME_BUTTON_HIT_RIGHT_PADDING * scale
                  - (buttonDiameter * TIME_BUTTON_HIT_COUNT + buttonGap * TIME_BUTTON_HIT_GAP_COUNT);

               for (int buttonIndex = 0; buttonIndex < 4; buttonIndex++) {
                  float buttonX = buttonStartX
                     + buttonIndex * (buttonDiameter + buttonGap)
                     + buttonDiameter / 2.0F;
                  float buttonY = y + TIME_BUTTON_HIT_CENTER_Y * scale;
                  float deltaX = (float)mouseX - buttonX;
                  float deltaY = (float)mouseY - buttonY;
                  if (deltaX * deltaX + deltaY * deltaY
                     <= buttonDiameter * buttonDiameter * TIME_BUTTON_CLICK_RADIUS_FACTOR) {
                     sg.MenuWorldManager.selectTimeOfDay(sg.MenuWorldTimeOfDay.values()[buttonIndex]);
                     return;
                  }
               }
            }
         }
      }
   }

   private void drawTimeOfDayButtons(
      float rightX,
      float centerY,
      float scale,
      float alpha,
      float interactionAlpha,
      int mouseX,
      int mouseY
   ) {
      float diameter = TIME_BUTTON_DIAMETER * scale;
      float gap = TIME_BUTTON_GAP * scale;
      float startX = rightX - (diameter * TIME_BUTTON_COUNT_WIDTH + gap * TIME_BUTTON_GAP_COUNT);

      for (int index = 0; index < 4; index++) {
         float centerX = startX
            + index * (diameter + gap)
            + diameter / 2.0F;
         float selectedAmount = Mth.clamp(1.0F - Math.abs(this.timeOfDayPosition - index), 0.0F, 1.0F);
         float deltaX = mouseX - centerX;
         float deltaY = mouseY - centerY;
         boolean hovered = deltaX * deltaX
               + deltaY * deltaY
            <= diameter * diameter * TIME_BUTTON_HOVER_RADIUS_FACTOR;
         float animatedDiameter = diameter
            * (TIME_BUTTON_BASE_SCALE + TIME_BUTTON_ACTIVE_SCALE * Math.max(selectedAmount, hovered ? TIME_BUTTON_HOVER_AMOUNT : 0.0F));
         int color = sg.UiStyleMath.scaleAlpha(
            TIME_OF_DAY_COLORS[index],
            alpha * (selectedAmount > TIME_BUTTON_SELECTED_THRESHOLD ? 1.0F : TIME_BUTTON_IDLE_ALPHA * interactionAlpha)
         );
         sg.UiRenderer.drawEllipse(
            centerX - animatedDiameter / 2.0F,
            centerY - animatedDiameter / 2.0F,
            animatedDiameter,
            animatedDiameter,
            color,
            color,
            0.0F
         );
         if (selectedAmount > TIME_BUTTON_RING_THRESHOLD) {
            float ringDiameter = diameter + TIME_BUTTON_RING_EXPANSION * scale;
            int ringColor = sg.UiStyleMath.scaleAlpha(-1, alpha * selectedAmount);
            sg.UiRenderer.drawEllipse(
               centerX - ringDiameter / 2.0F,
               centerY - ringDiameter / 2.0F,
               ringDiameter,
               ringDiameter,
               TIME_BUTTON_RING_TRANSPARENT_WHITE,
               ringColor,
               2.0F
            );
         }
      }
   }
}

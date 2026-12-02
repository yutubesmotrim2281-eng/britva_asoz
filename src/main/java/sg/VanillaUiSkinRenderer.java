package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class VanillaUiSkinRenderer {
   public static final float 诶н = 8.0F;
   private static final int ДГ = 16777215;
   private static boolean active;
   private static boolean guiFrameAttached;
   private static float fontScale = 1.0F;
   private static Screen lastScreen;
   private static long screenOpenedAt;
   public static final int ДЕ = 1;
   public static final int Дю = 2;
   public static final int ДТ = 4;
   public static final int ДН = 8;
   public static final float 诶р = 14.0F;
   private static final sg.UiMotion.Spring tooltipReveal = new sg.UiMotion.Spring(sg.UiMotion.ELASTIC_CURVE, 0.0F);
   private static int lastTooltipKey;
   private static long tooltipRenderedAt;
   private static float savedTooltipAlpha = 1.0F;
   private static final float MENU_FONT_SIZE = 11.5F;
   private static final float REFERENCE_FONT_SIZE = 8.0F;
   private static final float SCREEN_TRANSITION_MILLIS = 340.0F;
   private static final float ROW_PADDING = 16.0F;
   private static final float CARD_RADIUS = 14.0F;
   private static final float CARD_FILL_ALPHA = 0.12F;
   private static final int CARD_OUTLINE_COLOR = 318767103;
   private static final float ROW_TOP_RADIUS = 14.0F;
   private static final float ROW_BOTTOM_RADIUS = 14.0F;
   private static final float HOVER_DRAW_THRESHOLD = 0.01F;
   private static final int ROW_HOVER_COLOR = 352321535;
   private static final float DIVIDER_MIN_THICKNESS = 0.5F;
   private static final float DIVIDER_THICKNESS_SCALE = 0.5F;
   private static final int ROW_DIVIDER_COLOR = 536870911;
   private static final int DISABLED_ROW_TEXT_COLOR = -6116424;
   private static final float DISABLED_ROW_TEXT_ALPHA = 0.7F;
   private static final float ROW_LABEL_FONT_SIZE = 12.5F;
   private static final int ROW_LABEL_COLOR = -788742;
   private static final float RADIO_ICON_SIZE = 16.0F;
   private static final float RADIO_LABEL_GAP = 8.0F;
   private static final float NAV_ARROW_FONT_SIZE = 15.0F;
   private static final String NAV_ARROW_MEASURE_TEXT = "›";
   private static final String NAV_ARROW_TEXT = "›";
   private static final int NAV_ARROW_COLOR = -6116424;
   private static final float NAV_LABEL_GAP = 8.0F;
   private static final float VALUE_FONT_SIZE = 12.0F;
   private static final float VALUE_ARROW_FONT_SIZE = 15.0F;
   private static final String VALUE_ARROW_MEASURE_TEXT = "›";
   private static final float VALUE_MAX_WIDTH_RATIO = 0.55F;
   private static final String VALUE_ARROW_TEXT = "›";
   private static final int VALUE_ARROW_COLOR = -6116424;
   private static final float VALUE_ARROW_GAP = 8.0F;
   private static final int VALUE_TEXT_COLOR = -3551014;
   private static final float VALUE_LABEL_GAP = 20.0F;
   private static final float DISABLED_SWITCH_ALPHA = 0.45F;
   private static final float SWITCH_WIDTH = 40.0F;
   private static final float SWITCH_HEIGHT = 24.0F;
   private static final int SWITCH_OFF_COLOR = 872415231;
   private static final int SWITCH_ON_COLOR = -8210689;
   private static final float SWITCH_THUMB_SIZE_INSET = 4.0F;
   private static final float SWITCH_THUMB_TRAVEL_INSET = 4.0F;
   private static final float SWITCH_OVERSHOOT_MIN = -0.08F;
   private static final float SWITCH_OVERSHOOT_MAX = 1.08F;
   private static final float SWITCH_LABEL_GAP = 12.0F;
   private static final float DISABLED_SLIDER_ALPHA = 0.45F;
   private static final String SLIDER_LABEL_VALUE_SEPARATOR = ": ";
   private static final float SLIDER_VALUE_FONT_SIZE = 12.0F;
   private static final float SLIDER_LABEL_Y_INSET = 11.0F;
   private static final int SLIDER_VALUE_COLOR = -3551014;
   private static final float SLIDER_LABEL_MEASURE_SIZE = 12.5F;
   private static final float SLIDER_LABEL_GAP = 12.0F;
   private static final float SLIDER_LABEL_FONT_SIZE = 12.5F;
   private static final int SLIDER_LABEL_COLOR = -788742;
   private static final float SLIDER_TRACK_HEIGHT = 4.0F;
   private static final float SLIDER_TRACK_BOTTOM_OFFSET = 17.0F;
   private static final int SLIDER_TRACK_COLOR = 788529151;
   private static final int SLIDER_FILL_COLOR = -8210689;
   private static final float SLIDER_THUMB_SIZE = 18.0F;
   private static final float SLIDER_THUMB_HOVER_GROWTH = 0.12F;
   private static final int SLIDER_THUMB_SHADOW_COLOR = 1073741824;
   private static final float BASE_FONT_SIZE = 8.0F;
   private static final float CONTROL_RADIUS = 9.0F;
   private static final float CONTROL_RADIUS_SCALE = 1.2F;
   private static final float SCREEN_PANEL_SHADE = 0.86F;
   private static final float SCREEN_PANEL_X = -8.0F;
   private static final float SCREEN_PANEL_Y = -8.0F;
   private static final float SCREEN_PANEL_WIDTH_PADDING = 16.0F;
   private static final float SCREEN_PANEL_HEIGHT_PADDING = 16.0F;
   private static final int SCREEN_PANEL_TINT = 1795623439;
   private static final float SCREEN_BLUR_LOD = 2.6F;
   private static final float SCREEN_BLUR_SPREAD = 2.2F;
   private static final float FALLBACK_SCREEN_X = -8.0F;
   private static final float FALLBACK_SCREEN_Y = -8.0F;
   private static final float FALLBACK_SCREEN_WIDTH_PADDING = 16.0F;
   private static final float FALLBACK_SCREEN_HEIGHT_PADDING = 16.0F;
   private static final int FALLBACK_SCREEN_COLOR = -16052717;
   private static final float CONTROL_MIN_FILL_ALPHA = 0.12F;
   private static final float CONTROL_MAX_FILL_ALPHA = 0.2F;
   private static final int CONTROL_NORMAL_OUTLINE_COLOR = 318767103;
   private static final int CONTROL_HOVER_OUTLINE_COLOR = 738197503;
   private static final float FIXED_PANEL_RADIUS = 18.0F;
   private static final float FIXED_PANEL_FILL_ALPHA = 0.06F;
   private static final int FIXED_PANEL_OUTLINE_COLOR = 738197503;
   private static final float DISABLED_CONTROL_ALPHA = 0.55F;
   private static final int ACTIVE_CONTROL_BASE_COLOR = -3551014;
   private static final int ACTIVE_CONTROL_ACCENT_COLOR = -788742;
   private static final float ACTIVE_CONTROL_COLOR_BLEND = 0.6F;
   private static final int HOVER_CONTROL_COLOR = -788742;
   private static final int INACTIVE_CONTROL_COLOR = -6116424;
   private static final float INACTIVE_CONTROL_ALPHA = 0.7F;
   private static final float MIN_COMPONENT_FIT_SCALE = 0.78F;
   private static final float LABEL_PADDING = 8.0F;
   private static final float SECONDARY_LABEL_MAX_WIDTH_RATIO = 0.6F;
   private static final float LABEL_VALUE_GAP = 6.0F;
   private static final float POSE_M10_EPSILON = 0.001F;
   private static final float POSE_M01_EPSILON = 0.001F;
   private static final int UNSUPPORTED_TEXT_TRANSFORM = Integer.MIN_VALUE;
   private static final int TEXT_ALPHA_MASK = -67108864;
   private static final int TEXT_ALPHA_FALLBACK = -16777216;
   private static final float MIN_VANILLA_TEXT_FIT_SCALE = 0.72F;
   private static final float VANILLA_TEXT_CENTER_OFFSET = 3.5F;
   private static final float VANILLA_TEXT_MAX_X = Float.MAX_VALUE;
   private static final float FORMATTED_TEXT_CENTER_OFFSET = 3.5F;
   private static final float FORMATTED_TEXT_MAX_X = Float.MAX_VALUE;
   private static final int STYLE_RGB_MASK = 16777215;
   private static final int STYLE_WHITE_RGB = 16777215;
   private static final int THEME_WHITE_RGB = 15988474;
   private static final float UNDERLINE_Y_OFFSET = 0.5F;
   private static final float UNDERLINE_MIN_THICKNESS = 0.5F;
   private static final float STRIKETHROUGH_POSITION_RATIO = 0.5F;
   private static final float STRIKETHROUGH_MIN_THICKNESS = 0.5F;
   private static final int SLIDER_PROGRESS_COLOR = 1300412159;
   private static final float SLIDER_PROGRESS_BASE_ALPHA = 0.8F;
   private static final float SLIDER_PROGRESS_HOVER_ALPHA = 0.2F;
   private static final float SLIDER_INDICATOR_WIDTH = 3.0F;
   private static final float SLIDER_INDICATOR_HEIGHT_INSET = 8.0F;
   private static final float SLIDER_INDICATOR_LEFT_PADDING = 3.0F;
   private static final float SLIDER_INDICATOR_RIGHT_PADDING = 3.0F;
   private static final float SLIDER_INDICATOR_TOP_PADDING = 4.0F;
   private static final float SLIDER_INDICATOR_BASE_ALPHA = 0.55F;
   private static final float SLIDER_INDICATOR_HOVER_ALPHA = 0.45F;
   private static final int RADIO_ACTIVE_BASE_COLOR = -12619816;
   private static final int RADIO_ACTIVE_ACCENT_COLOR = -8210689;
   private static final float RADIO_BASE_COLOR_BLEND = 0.6F;
   private static final float RADIO_HOVER_COLOR_BLEND = 0.4F;
   private static final float RADIO_INNER_DIAMETER_RATIO = 0.38F;
   private static final int RADIO_INACTIVE_FILL_COLOR = 536870911;
   private static final int RADIO_INACTIVE_OUTLINE_COLOR = 1728053247;
   private static final float RADIO_OUTLINE_BASE_ALPHA = 0.8F;
   private static final float RADIO_OUTLINE_HOVER_ALPHA = 0.2F;
   private static final float RADIO_OUTLINE_THICKNESS = 1.5F;
   private static final float SCROLLBAR_WIDTH = 3.0F;
   private static final float SCROLLBAR_X_INSET = 1.5F;
   private static final int SCROLLBAR_COLOR = 1728053247;
   private static final float TEXT_FIELD_RADIUS = 8.0F;
   private static final int TEXT_FIELD_FILL_COLOR = 536870911;
   private static final int TEXT_FIELD_FOCUSED_OUTLINE_COLOR = -8210689;
   private static final float TEXT_FIELD_FOCUSED_OUTLINE_ALPHA = 0.6F;
   private static final int TEXT_FIELD_OUTLINE_COLOR = 738197503;
   private static final float TOOLTIP_FONT_SIZE = 10.5F;
   private static final float TOOLTIP_LINE_HEIGHT_RATIO = 1.42F;
   private static final float TOOLTIP_PADDING = 8.0F;
   private static final float TOOLTIP_MAX_WIDTH = 300.0F;
   private static final float TOOLTIP_SCREEN_WIDTH_MARGIN = 24.0F;
   private static final float TOOLTIP_MOUSE_X_OFFSET = 12.0F;
   private static final float TOOLTIP_LEFT_MARGIN = 4.0F;
   private static final float TOOLTIP_MIN_X_BOUND = 4.0F;
   private static final float TOOLTIP_RIGHT_MARGIN = 4.0F;
   private static final float TOOLTIP_MOUSE_Y_OFFSET = 10.0F;
   private static final float TOOLTIP_TOP_MARGIN = 4.0F;
   private static final float TOOLTIP_MIN_Y_BOUND = 4.0F;
   private static final float TOOLTIP_BOTTOM_MARGIN = 4.0F;
   private static final int TOOLTIP_TITLE_COLOR = -788742;
   private static final int TOOLTIP_BODY_COLOR = -3551014;
   private static final String WORD_SEPARATOR = " ";
   private static final float TOOLTIP_REVEAL_INSET = 6.0F;
   private static final float TOOLTIP_RADIUS_SCALE = 10.0F;
   private static final float TOOLTIP_RADIUS_OFFSET = 4.0F;
   private static final int TOOLTIP_FILL_COLOR = -434758876;
   private static final int TOOLTIP_OUTLINE_COLOR = 738197503;
   private static final long TOOLTIP_IDLE_RESET_MILLIS = 150L;
   private static final float TOOLTIP_REVEAL_ALPHA_SCALE = 1.6F;
   private static final float TOOLTIP_REVEAL_Y_DISTANCE = 6.0F;
   private static final int HORIZONTAL_DIVIDER_COLOR = 352321535;
   private static final int LOCK_ACTIVE_COLOR = -788742;
   private static final int LOCK_DISABLED_COLOR = -3551014;
   private static final float LOCK_DISABLED_ALPHA = 0.6F;
   private static final float LOCK_BODY_WIDTH_RATIO = 0.42F;
   private static final float LOCK_BODY_HEIGHT_RATIO = 0.3F;
   private static final float LOCK_BODY_Y_RATIO = 0.5F;
   private static final float LOCK_SHACKLE_WIDTH_RATIO = 0.64F;
   private static final float LOCK_SHACKLE_HEIGHT_RATIO = 0.26F;
   private static final float OPEN_LOCK_SHACKLE_X_RATIO = 0.62F;
   private static final float LOCK_BODY_RADIUS = 1.5F;
   private static final float SELECTION_RADIUS = 8.0F;
   private static final float SELECTION_FILL_ALPHA = 0.26F;
   private static final int SELECTION_OUTLINE_COLOR = 738197503;
   private static final float SELECTION_HOVER_THRESHOLD = 0.01F;
   private static final int SELECTION_HOVER_COLOR = 452984831;

   public static float rowPadding() {
      return ROW_PADDING * sg.UiRenderer.resolutionScale();
   }

   private static int styleColor(Style style, int fallbackArgb) {
      int rgb = style.getColor() == null ? fallbackArgb & STYLE_RGB_MASK : style.getColor().getValue();
      int alpha = fallbackArgb >>> 24;
      if (rgb == STYLE_WHITE_RGB) {
         rgb = THEME_WHITE_RGB;
      }

      return alpha << 24 | rgb;
   }

   private static void drawRowLabel(AbstractWidget widget, String text, float maxWidth, float centerY) {
      float fontSize = ROW_LABEL_FONT_SIZE * sg.UiRenderer.resolutionScale();
      sg.UiRenderer.drawText(
         ellipsize(text, fontSize, maxWidth),
         widget.getX() + rowPadding(),
         centerY - fontSize / 2.0F,
         fontSize,
         rowTextColor(widget, ROW_LABEL_COLOR)
      );
   }

   private static boolean sameRunStyle(Style first, Style second) {
      return Objects.equals(first.getColor(), second.getColor())
         && first.isUnderlined() == second.isUnderlined()
         && first.isStrikethrough() == second.isStrikethrough();
   }

   public static void drawControlPanel(
      float x,
      float y,
      float width,
      float height,
      float opacity,
      float hover
   ) {
      sg.UiRenderer.drawPanel(
         x,
         y,
         width,
         height,
         sg.CornerRadii.all(controlRadius(height)),
         opacity,
         Mth.lerp(hover, CONTROL_MIN_FILL_ALPHA, CONTROL_MAX_FILL_ALPHA),
         sg.UiStyleMath.lerpColor(CONTROL_NORMAL_OUTLINE_COLOR, CONTROL_HOVER_OUTLINE_COLOR, hover)
      );
   }

   public static int drawVanillaText(
      GuiGraphics graphics,
      Font font,
      FormattedCharSequence text,
      int x,
      int y,
      int color,
      boolean shadow,
      boolean centered
   ) {
      Matrix4f pose = graphics.pose().last().pose();
      if (!(Math.abs(pose.m10()) > POSE_M10_EPSILON) && !(Math.abs(pose.m01()) > POSE_M01_EPSILON)) {
         int argb = (color & TEXT_ALPHA_MASK) == 0 ? color | TEXT_ALPHA_FALLBACK : color;
         int vanillaWidth = font.width(text);
         List<sg.VanillaUiSkinRenderer.Run> runs = splitStyledRuns(text, argb);
         float fontSize = fontSize();
         float renderedWidth = styledWidth(runs, fontSize);
         if (renderedWidth > vanillaWidth && renderedWidth > 0.0F && vanillaWidth > 0) {
            fontSize = Math.max(fontSize() * MIN_VANILLA_TEXT_FIT_SCALE, fontSize * vanillaWidth / renderedWidth);
            renderedWidth = styledWidth(runs, fontSize);
         }

         float scaleX = pose.m00();
         float scaleY = pose.m11();
         float localX = centered
            ? x + (vanillaWidth - renderedWidth) / 2.0F
            : x;
         float localY = y + VANILLA_TEXT_CENTER_OFFSET - fontSize / 2.0F;
         float screenX = localX * scaleX + pose.m30();
         float screenY = localY * scaleY + pose.m31();
         drawStyledRuns(
            runs,
            screenX,
            screenY,
            fontSize * scaleY,
            VANILLA_TEXT_MAX_X
         );
         return x + vanillaWidth + (shadow ? 1 : 0);
      } else {
         return UNSUPPORTED_TEXT_TRANSFORM;
      }
   }

   public static void drawCard(
      float x, float y, float width, float height, float opacity
   ) {
      sg.UiRenderer.drawPanel(
         x,
         y,
         width,
         height,
         sg.CornerRadii.all(CARD_RADIUS * sg.UiRenderer.resolutionScale()),
         opacity,
         CARD_FILL_ALPHA,
         CARD_OUTLINE_COLOR
      );
   }

   public static float fontSize() {
      return BASE_FONT_SIZE * fontScale;
   }

   private static void drawStyledRuns(
      List<sg.VanillaUiSkinRenderer.Run> runs,
      float x,
      float y,
      float fontSize,
      float maxX
   ) {
      float cursorX = x;

      for (sg.VanillaUiSkinRenderer.Run run : runs) {
         if (cursorX >= maxX) {
            break;
         }

         float runWidth = sg.UiRenderer.textWidth(run.text, fontSize);
         sg.UiRenderer.drawText(
            run.text, cursorX, y, fontSize, run.color
         );
         if (run.underline) {
            sg.UiRenderer.drawRoundedRect(
               cursorX,
               y + fontSize + UNDERLINE_Y_OFFSET,
               runWidth,
               Math.max(UNDERLINE_MIN_THICKNESS, sg.UiRenderer.resolutionScale()),
               sg.CornerRadii.zero(),
               run.color
            );
         }

         if (run.strike) {
            sg.UiRenderer.drawRoundedRect(
               cursorX,
               y + fontSize * STRIKETHROUGH_POSITION_RATIO,
               runWidth,
               Math.max(STRIKETHROUGH_MIN_THICKNESS, sg.UiRenderer.resolutionScale()),
               sg.CornerRadii.zero(),
               run.color
            );
         }

         cursorX += runWidth;
      }
   }

   public static String ellipsizeText(String text, float fontSize, float maxWidth) {
      return ellipsize(text, fontSize, maxWidth);
   }

   public static void drawLockIcon(
      float x,
      float y,
      float width,
      float height,
      boolean locked,
      boolean enabled
   ) {
      int color = sg.UiStyleMath.scaleAlpha(locked ? LOCK_ACTIVE_COLOR : LOCK_DISABLED_COLOR, enabled ? 1.0F : LOCK_DISABLED_ALPHA);
      float bodyWidth = width * LOCK_BODY_WIDTH_RATIO;
      float bodyHeight = height * LOCK_BODY_HEIGHT_RATIO;
      float bodyX = x + (width - bodyWidth) / 2.0F;
      float bodyY = y + height * LOCK_BODY_Y_RATIO;
      float shackleWidth = bodyWidth * LOCK_SHACKLE_WIDTH_RATIO;
      float shackleHeight = height * LOCK_SHACKLE_HEIGHT_RATIO;
      float shackleX = locked
         ? bodyX + (bodyWidth - shackleWidth) / 2.0F
         : bodyX + bodyWidth * OPEN_LOCK_SHACKLE_X_RATIO;
      sg.UiRenderer.drawInsetStroke(
         shackleX,
         bodyY - shackleHeight + 1.0F,
         shackleWidth,
         shackleHeight + 2.0F,
         sg.CornerRadii.of(0.0F, shackleWidth / 2.0F, 0.0F, shackleWidth / 2.0F),
         2.0F,
         color
      );
      sg.UiRenderer.drawRoundedRect(
         bodyX,
         bodyY,
         bodyWidth,
         bodyHeight,
         sg.CornerRadii.all(LOCK_BODY_RADIUS),
         color
      );
   }

   public static float updateHover(AbstractWidget widget, boolean hovered) {
      widget.britvaHover = Mth.clamp(widget.britvaHoverMotion.update(hovered ? 1.0F : 0.0F), 0.0F, 1.0F);
      return widget.britvaHover;
   }

   private static void wrapPlainLine(String text, float fontSize, float maxWidth, List<String> lines) {
      if (!text.isEmpty() && !(sg.UiRenderer.textWidth(text, fontSize) <= maxWidth)) {
         StringBuilder lineBuilder = new StringBuilder();

         for (String word : text.split(WORD_SEPARATOR)) {
            String candidate = lineBuilder.length() == 0
               ? word
               : lineBuilder + " " + word;
            if (lineBuilder.length() > 0 && sg.UiRenderer.textWidth(candidate, fontSize) > maxWidth) {
               lines.add(lineBuilder.toString());
               lineBuilder.setLength(0);
               lineBuilder.append(word);
            } else {
               lineBuilder.setLength(0);
               lineBuilder.append(candidate);
            }
         }

         if (lineBuilder.length() > 0) {
            lines.add(lineBuilder.toString());
         }
      } else {
         lines.add(text);
      }
   }

   private static float styledWidth(List<sg.VanillaUiSkinRenderer.Run> runs, float fontSize) {
      float width = 0.0F;

      for (sg.VanillaUiSkinRenderer.Run run : runs) {
         width += sg.UiRenderer.textWidth(run.text, fontSize);
      }

      return width;
   }

   public static void endScreen(GuiGraphics graphics) {
      if (active) {
         if (guiFrameAttached) {
            sg.UiRenderer.attachGui(null);
            sg.UiRenderer.renderGuiBatches(graphics);
            sg.UiRenderer.setGlobalAlpha(1.0F);
         } else if (sg.UiRenderer.hasPendingDraws()) {
            sg.UiRenderer.flushGui(graphics);
         }

         active = false;
         guiFrameAttached = false;
      }
   }

   public static void drawNavigationRow(AbstractWidget widget) {
      float scale = sg.UiRenderer.resolutionScale();
      float padding = rowPadding();
      float centerY = widget.getY() + widget.getHeight() / 2.0F;
      float rightX = widget.getX() + widget.getWidth() - padding;
      if ((widget.britvaRow & 8) != 0) {
         float iconSize = RADIO_ICON_SIZE * scale;
         drawRadioIcon(
            rightX - iconSize,
            centerY - iconSize / 2.0F,
            iconSize,
            true,
            widget.britvaAlpha(),
            0.0F
         );
         drawRowLabel(
            widget,
            widget.getMessage().getString(),
            widget.getWidth() - padding * 2.0F - iconSize - RADIO_LABEL_GAP * scale,
            centerY
         );
      } else {
         float arrowFontSize = NAV_ARROW_FONT_SIZE * scale;
         float arrowWidth = sg.UiRenderer.textWidth(NAV_ARROW_MEASURE_TEXT, arrowFontSize);
         sg.UiRenderer.drawText(
            NAV_ARROW_TEXT,
            rightX - arrowWidth,
            centerY - arrowFontSize / 2.0F - 1.0F * scale,
            arrowFontSize,
            rowTextColor(widget, NAV_ARROW_COLOR)
         );
         drawRowLabel(
            widget,
            widget.getMessage().getString(),
            widget.getWidth() - padding * 2.0F - arrowWidth - NAV_LABEL_GAP * scale,
            centerY
         );
      }
   }

   public static void drawSliderTrack(
      float x,
      float y,
      float width,
      float height,
      float value,
      float opacity,
      float hover
   ) {
      drawControlPanel(
         x, y, width, height, opacity, hover
      );
      float radius = controlRadius(height);
      float fillWidth = Mth.clamp(value, 0.0F, 1.0F) * width;
      float minFillWidth = radius * 2.0F;
      float fillAlpha = Mth.clamp(fillWidth / minFillWidth, 0.0F, 1.0F);
      sg.UiRenderer.drawRoundedRect(
         x,
         y,
         Math.max(fillWidth, minFillWidth),
         height,
         sg.CornerRadii.all(radius),
         sg.UiStyleMath.scaleAlpha(SLIDER_PROGRESS_COLOR, opacity * fillAlpha * (SLIDER_PROGRESS_BASE_ALPHA + hover * SLIDER_PROGRESS_HOVER_ALPHA))
      );
      float indicatorWidth = SLIDER_INDICATOR_WIDTH;
      float indicatorHeight = height - SLIDER_INDICATOR_HEIGHT_INSET;
      float indicatorX = Mth.clamp(
         x + fillWidth - indicatorWidth / 2.0F,
         x + SLIDER_INDICATOR_LEFT_PADDING,
         x + width - SLIDER_INDICATOR_RIGHT_PADDING - indicatorWidth
      );
      sg.UiRenderer.drawRoundedRect(
         indicatorX,
         y + SLIDER_INDICATOR_TOP_PADDING,
         indicatorWidth,
         indicatorHeight,
         sg.CornerRadii.all(indicatorWidth / 2.0F),
         sg.UiStyleMath.scaleAlpha(-1, opacity * (SLIDER_INDICATOR_BASE_ALPHA + hover * SLIDER_INDICATOR_HOVER_ALPHA))
      );
   }

   public static float drawFormattedText(FormattedCharSequence text, float x, float y, int color) {
      List<sg.VanillaUiSkinRenderer.Run> runs = splitStyledRuns(text, color);
      drawStyledRuns(runs, x, y + FORMATTED_TEXT_CENTER_OFFSET - fontSize() / 2.0F, fontSize(), FORMATTED_TEXT_MAX_X);
      return styledWidth(runs, fontSize());
   }

   public static void drawComponentInBounds(
      Component component,
      float x,
      float y,
      float width,
      float height,
      int color,
      int alignment
   ) {
      List<sg.VanillaUiSkinRenderer.Run> runs = splitStyledRuns(component.getVisualOrderText(), color);
      float fontSize = fontSize();
      float textWidth = styledWidth(runs, fontSize);
      if (textWidth > width && textWidth > 0.0F) {
         fontSize = Math.max(fontSize() * MIN_COMPONENT_FIT_SCALE, fontSize * width / textWidth);
         textWidth = styledWidth(runs, fontSize);
      }

      float textX = alignment < 0
         ? x
         : (
            alignment > 0
               ? x + width - textWidth
               : x + (width - textWidth) / 2.0F
         );
      float textY = y + (height - fontSize) / 2.0F;
      drawStyledRuns(
         runs,
         textX,
         textY,
         fontSize,
         x + width
      );
   }

   public static void drawTooltipPanel(float x, float y, float width, float height) {
      float scale = sg.UiRenderer.resolutionScale();
      float reveal = tooltipReveal.value();
      float inset = (1.0F - Math.max(0.0F, Math.min(1.0F, reveal))) * TOOLTIP_REVEAL_INSET * scale;
      sg.CornerRadii radii = sg.CornerRadii.all(
         Math.min(TOOLTIP_RADIUS_SCALE * scale + TOOLTIP_RADIUS_OFFSET, height / 2.0F)
      );
      sg.UiRenderer.drawRoundedRect(
         x + inset,
         y + inset,
         width - inset * 2.0F,
         height - inset * 2.0F,
         radii,
         TOOLTIP_FILL_COLOR
      );
      sg.UiRenderer.drawInsetStroke(
         x + inset,
         y + inset,
         width - inset * 2.0F,
         height - inset * 2.0F,
         radii,
         1.0F,
         TOOLTIP_OUTLINE_COLOR
      );
   }

   public static void drawWidgetPanel(AbstractWidget widget, float opacity) {
      float hover = updateHover(widget, isHoverHighlighted(widget));
      drawControlPanel(
         widget.getX(),
         widget.getY(),
         widget.getWidth(),
         widget.getHeight(),
         opacity * (widget.active ? 1.0F : DISABLED_CONTROL_ALPHA),
         hover
      );
   }

   public static void drawRowBackground(AbstractWidget widget) {
      float scale = sg.UiRenderer.resolutionScale();
      float alpha = widget.britvaAlpha();
      sg.UiRenderer.setImageBlur(sg.UiMotion.revealBlur(alpha));
      float hover = updateHover(widget, isHoverHighlighted(widget));
      float x = widget.getX();
      float y = widget.getY();
      float width = widget.getWidth();
      float height = widget.getHeight();
      float topRadius = (widget.britvaRow & 2) != 0 ? ROW_TOP_RADIUS * scale : 0.0F;
      float bottomRadius = (widget.britvaRow & 4) != 0 ? ROW_BOTTOM_RADIUS * scale : 0.0F;
      if (hover > HOVER_DRAW_THRESHOLD) {
         sg.UiRenderer.drawRoundedRect(
            x,
            y,
            width,
            height,
            sg.CornerRadii.of(
               bottomRadius, topRadius, bottomRadius, topRadius
            ),
            sg.UiStyleMath.scaleAlpha(ROW_HOVER_COLOR, hover * alpha)
         );
      }

      if ((widget.britvaRow & 4) == 0) {
         float padding = rowPadding();
         float dividerThickness = Math.max(DIVIDER_MIN_THICKNESS, scale * DIVIDER_THICKNESS_SCALE);
         sg.UiRenderer.drawRoundedRect(
            x + padding,
            y + height - dividerThickness,
            width - padding,
            dividerThickness,
            sg.CornerRadii.zero(),
            sg.UiStyleMath.scaleAlpha(ROW_DIVIDER_COLOR, alpha)
         );
      }
   }

   public static void drawDivider(float x, float y, float width) {
      sg.UiRenderer.drawRoundedRect(
         x, y, width, 1.0F, sg.CornerRadii.zero(), HORIZONTAL_DIVIDER_COLOR
      );
   }

   public static void drawTextFieldBackground(
      float x, float y, float width, float height, boolean focused
   ) {
      sg.CornerRadii radii = sg.CornerRadii.all(Math.min(TEXT_FIELD_RADIUS, height / 2.0F));
      sg.UiRenderer.drawRoundedRect(
         x, y, width, height, radii, TEXT_FIELD_FILL_COLOR
      );
      sg.UiRenderer.drawInsetStroke(
         x,
         y,
         width,
         height,
         radii,
         1.0F,
         focused ? sg.UiStyleMath.scaleAlpha(TEXT_FIELD_FOCUSED_OUTLINE_COLOR, TEXT_FIELD_FOCUSED_OUTLINE_ALPHA) : TEXT_FIELD_OUTLINE_COLOR
      );
   }

   public static void drawSelectionBackground(
      float x,
      float y,
      float width,
      float height,
      boolean selected,
      float hover
   ) {
      float inset = 2.0F;
      sg.CornerRadii radii = sg.CornerRadii.all(
         Math.min(SELECTION_RADIUS, (height - inset * 2.0F) / 2.0F)
      );
      if (selected) {
         sg.UiRenderer.drawPanel(
            x + inset,
            y + inset,
            width - inset * 2.0F,
            height - inset * 2.0F,
            radii,
            1.0F,
            SELECTION_FILL_ALPHA,
            SELECTION_OUTLINE_COLOR
         );
      } else if (hover > SELECTION_HOVER_THRESHOLD) {
         sg.UiRenderer.drawRoundedRect(
            x + inset,
            y + inset,
            width - inset * 2.0F,
            height - inset * 2.0F,
            radii,
            sg.UiStyleMath.scaleAlpha(SELECTION_HOVER_COLOR, hover)
         );
      }
   }

   private static String plainText(FormattedCharSequence text) {
      StringBuilder builder = new StringBuilder();
      text.accept((characterIndex, style, codePoint) -> {
         builder.appendCodePoint(codePoint);
         return true;
      });
      return builder.toString();
   }

   public static void drawFixedPanel(float x, float y, float width, float height) {
      sg.UiRenderer.drawFixedShadePanel(
         x,
         y,
         width,
         height,
         sg.CornerRadii.all(FIXED_PANEL_RADIUS * sg.UiRenderer.resolutionScale()),
         1.0F,
         FIXED_PANEL_FILL_ALPHA,
         FIXED_PANEL_OUTLINE_COLOR
      );
   }

   public static int characterIndexAt(String text, float mouseX) {
      float cursorX = 0.0F;
      int characterIndex = 0;

      while (characterIndex < text.length()) {
         int codePoint = text.codePointAt(characterIndex);
         int charCount = Character.charCount(codePoint);
         float characterWidth = sg.UiRenderer.textWidth(
            text.substring(characterIndex, characterIndex + charCount), fontSize()
         );
         if (cursorX + characterWidth / 2.0F > mouseX) {
            return characterIndex;
         }

         cursorX += characterWidth;
         characterIndex += charCount;
      }

      return text.length();
   }

   public static void drawScreenBackground(int width, int height) {
      if (sg.UiRenderer.hasScenePanelTexture()) {
         sg.SceneBlurPanelBatch.setNextShade(SCREEN_PANEL_SHADE);
         sg.SceneBlurPanelBatch.setNextOpacity(1.0F);
         sg.UiRenderer.drawScenePanel(
            SCREEN_PANEL_X, SCREEN_PANEL_Y, width + SCREEN_PANEL_WIDTH_PADDING, height + SCREEN_PANEL_HEIGHT_PADDING, sg.CornerRadii.zero(), SCREEN_PANEL_TINT, SCREEN_BLUR_LOD, SCREEN_BLUR_SPREAD
         );
      } else {
         sg.UiRenderer.drawRoundedRect(FALLBACK_SCREEN_X, FALLBACK_SCREEN_Y, width + FALLBACK_SCREEN_WIDTH_PADDING, height + FALLBACK_SCREEN_HEIGHT_PADDING, sg.CornerRadii.zero(), FALLBACK_SCREEN_COLOR);
      }
   }

   public static float controlRadius(float height) {
      return Math.min(CONTROL_RADIUS * sg.UiRenderer.resolutionScale() * CONTROL_RADIUS_SCALE, height / 2.0F);
   }

   public static boolean isActive() {
      return active;
   }

   public static boolean isHoverHighlighted(AbstractWidget widget) {
      return widget.active
         && (widget.isHovered() || widget.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard());
   }

   public static void restoreTooltipAlpha() {
      sg.UiRenderer.setGlobalAlpha(savedTooltipAlpha);
   }

   public static int beginTooltipReveal(int contentKey, int y) {
      long now = Util.getMillis();
      if (contentKey != lastTooltipKey || now - tooltipRenderedAt > TOOLTIP_IDLE_RESET_MILLIS) {
         lastTooltipKey = contentKey;
         tooltipReveal.reset(0.0F);
      }

      tooltipRenderedAt = now;
      float reveal = tooltipReveal.update(1.0F);
      savedTooltipAlpha = sg.UiRenderer.globalAlpha();
      sg.UiRenderer.setGlobalAlpha(savedTooltipAlpha * Math.max(0.0F, Math.min(1.0F, reveal * TOOLTIP_REVEAL_ALPHA_SCALE)));
      return y + Math.round((1.0F - Math.max(0.0F, Math.min(1.0F, reveal))) * TOOLTIP_REVEAL_Y_DISTANCE);
   }

   public static void drawValueRow(AbstractWidget widget, Component label, Component value) {
      float scale = sg.UiRenderer.resolutionScale();
      float padding = rowPadding();
      float centerY = widget.getY() + widget.getHeight() / 2.0F;
      float rightX = widget.getX() + widget.getWidth() - padding;
      float fontSize = VALUE_FONT_SIZE * scale;
      float contentWidth = widget.getWidth() - padding * 2.0F;
      float arrowFontSize = VALUE_ARROW_FONT_SIZE * scale;
      float arrowWidth = sg.UiRenderer.textWidth(VALUE_ARROW_MEASURE_TEXT, arrowFontSize);
      String valueText = ellipsize(value.getString(), fontSize, contentWidth * VALUE_MAX_WIDTH_RATIO);
      float valueWidth = sg.UiRenderer.textWidth(valueText, fontSize);
      sg.UiRenderer.drawText(
         VALUE_ARROW_TEXT,
         rightX - arrowWidth,
         centerY - arrowFontSize / 2.0F - 1.0F * scale,
         arrowFontSize,
         rowTextColor(widget, VALUE_ARROW_COLOR)
      );
      widget.britvaValueSwap
         .render(
            valueText,
            rightX - arrowWidth - VALUE_ARROW_GAP * scale,
            centerY - fontSize / 2.0F,
            fontSize,
            rowTextColor(widget, VALUE_TEXT_COLOR),
            2
         );
      drawRowLabel(
         widget,
         label.getString(),
         contentWidth - valueWidth - arrowWidth - VALUE_LABEL_GAP * scale,
         centerY
      );
   }

   public static void drawToggleRow(AbstractWidget widget, Component label, boolean enabled) {
      float scale = sg.UiRenderer.resolutionScale();
      float padding = rowPadding();
      widget.britvaSwitch = widget.britvaSwitchMotion.update(enabled ? 1.0F : 0.0F);
      float switchProgress = Mth.clamp(widget.britvaSwitch, 0.0F, 1.0F);
      float alpha = widget.britvaAlpha() * (widget.active ? 1.0F : DISABLED_SWITCH_ALPHA);
      float centerY = widget.getY() + widget.getHeight() / 2.0F;
      float switchWidth = SWITCH_WIDTH * scale;
      float switchHeight = SWITCH_HEIGHT * scale;
      float switchX = widget.getX() + widget.getWidth()
         - padding
         - switchWidth;
      float switchY = centerY - switchHeight / 2.0F;
      sg.UiRenderer.drawRoundedRect(
         switchX,
         switchY,
         switchWidth,
         switchHeight,
         sg.CornerRadii.all(switchHeight / 2.0F),
         sg.UiStyleMath.scaleAlpha(sg.UiStyleMath.lerpColor(SWITCH_OFF_COLOR, SWITCH_ON_COLOR, switchProgress), alpha)
      );
      float thumbSize = switchHeight - SWITCH_THUMB_SIZE_INSET * scale;
      float thumbX = switchX
         + 2.0F * scale
         + (switchWidth - thumbSize - SWITCH_THUMB_TRAVEL_INSET * scale)
            * Mth.clamp(widget.britvaSwitch, SWITCH_OVERSHOOT_MIN, SWITCH_OVERSHOOT_MAX);
      int thumbColor = sg.UiStyleMath.scaleAlpha(-1, alpha);
      sg.UiRenderer.drawEllipse(
         thumbX,
         switchY + 2.0F * scale,
         thumbSize,
         thumbSize,
         thumbColor,
         thumbColor,
         0.0F
      );
      drawRowLabel(
         widget,
         label.getString(),
         widget.getWidth() - padding * 2.0F - switchWidth - SWITCH_LABEL_GAP * scale,
         centerY
      );
   }

   public static int widgetTextColor(AbstractWidget widget, float alpha) {
      float hover = widget.britvaHover;
      int color = widget.active
         ? sg.UiStyleMath.lerpColor(sg.UiStyleMath.lerpColor(ACTIVE_CONTROL_BASE_COLOR, ACTIVE_CONTROL_ACCENT_COLOR, ACTIVE_CONTROL_COLOR_BLEND), HOVER_CONTROL_COLOR, hover)
         : INACTIVE_CONTROL_COLOR;
      return sg.UiStyleMath.scaleAlpha(color, alpha * (widget.active ? 1.0F : INACTIVE_CONTROL_ALPHA));
   }

   private VanillaUiSkinRenderer() {
   }

   public static void drawLabelValue(
      Component label,
      Component value,
      float x,
      float y,
      float width,
      float height,
      int labelColor,
      int valueColor
   ) {
      float padding = LABEL_PADDING * fontScale;
      List<sg.VanillaUiSkinRenderer.Run> valueRuns = splitStyledRuns(value.getVisualOrderText(), valueColor);
      float valueTextWidth = styledWidth(valueRuns, fontSize());
      float contentWidth = width - padding * 2.0F;
      float valueWidth = Math.min(valueTextWidth, contentWidth * SECONDARY_LABEL_MAX_WIDTH_RATIO);
      drawComponentInBounds(
         label,
         x + padding,
         y,
         contentWidth - valueWidth - LABEL_VALUE_GAP,
         height,
         labelColor,
         -1
      );
      drawComponentInBounds(
         value,
         x + width - padding - valueWidth,
         y,
         valueWidth,
         height,
         valueColor,
         1
      );
   }

   private static String ellipsize(String text, float fontSize, float maxWidth) {
      String result = text == null ? "" : text;
      if (sg.UiRenderer.textWidth(result, fontSize) <= maxWidth) {
         return result;
      }

      while (result.length() > 1 && sg.UiRenderer.textWidth(result + "…", fontSize) > maxWidth) {
         result = result.substring(0, result.length() - 1);
      }

      return result + "…";
   }

   private static List<sg.VanillaUiSkinRenderer.Run> splitStyledRuns(FormattedCharSequence text, int fallbackColor) {
      List<sg.VanillaUiSkinRenderer.Run> runs = new ArrayList<>();
      StringBuilder builder = new StringBuilder();
      Style[] currentStyle = new Style[1];
      text.accept(
         (characterIndex, style, codePoint) -> {
            if (currentStyle[0] != null && !sameRunStyle(currentStyle[0], style)) {
               runs.add(
                  new sg.VanillaUiSkinRenderer.Run(
                     builder.toString(),
                     styleColor(currentStyle[0], fallbackColor),
                     currentStyle[0].isUnderlined(),
                     currentStyle[0].isStrikethrough()
                  )
               );
               builder.setLength(0);
            }

            currentStyle[0] = style;
            builder.appendCodePoint(codePoint);
            return true;
         }
      );
      if (currentStyle[0] != null && builder.length() > 0) {
         runs.add(
            new sg.VanillaUiSkinRenderer.Run(
               builder.toString(),
               styleColor(currentStyle[0], fallbackColor),
               currentStyle[0].isUnderlined(),
               currentStyle[0].isStrikethrough()
            )
         );
      }

      return runs;
   }

   public static void drawScrollbar(
      float x, float y, float trackHeight, float thumbY, float thumbHeight
   ) {
      float thumbWidth = SCROLLBAR_WIDTH;
      float thumbX = x + SCROLLBAR_X_INSET;
      sg.UiRenderer.drawRoundedRect(
         thumbX,
         thumbY + 1.0F,
         thumbWidth,
         Math.max(thumbWidth, thumbHeight - 2.0F),
         sg.CornerRadii.all(thumbWidth / 2.0F),
         SCROLLBAR_COLOR
      );
   }

   public static void drawRadioIcon(
      float x,
      float y,
      float diameter,
      boolean selected,
      float alpha,
      float hover
   ) {
      if (selected) {
         int color = sg.UiStyleMath.scaleAlpha(sg.UiStyleMath.lerpColor(RADIO_ACTIVE_BASE_COLOR, RADIO_ACTIVE_ACCENT_COLOR, RADIO_BASE_COLOR_BLEND + hover * RADIO_HOVER_COLOR_BLEND), alpha);
         sg.UiRenderer.drawEllipse(
            x,
            y,
            diameter,
            diameter,
            color,
            color,
            0.0F
         );
         float innerDiameter = diameter * RADIO_INNER_DIAMETER_RATIO;
         int innerColor = sg.UiStyleMath.scaleAlpha(-1, alpha);
         sg.UiRenderer.drawEllipse(
            x + (diameter - innerDiameter) / 2.0F,
            y + (diameter - innerDiameter) / 2.0F,
            innerDiameter,
            innerDiameter,
            innerColor,
            innerColor,
            0.0F
         );
      } else {
         sg.UiRenderer.drawEllipse(
            x,
            y,
            diameter,
            diameter,
            sg.UiStyleMath.scaleAlpha(RADIO_INACTIVE_FILL_COLOR, alpha * (1.0F + hover)),
            sg.UiStyleMath.scaleAlpha(RADIO_INACTIVE_OUTLINE_COLOR, alpha * (RADIO_OUTLINE_BASE_ALPHA + hover * RADIO_OUTLINE_HOVER_ALPHA)),
            RADIO_OUTLINE_THICKNESS
         );
      }
   }

   public static void beginScreen(GuiGraphics graphics, Screen screen) {
      active = false;
      guiFrameAttached = false;
      if (screen != null
         && !(screen instanceof AbstractContainerScreen)
         && !(screen instanceof ChatScreen)
         && !(screen instanceof AbstractSignEditScreen)
         && !(screen instanceof BookEditScreen)
         && !(screen instanceof BookViewScreen)
         && !(screen instanceof AdvancementsScreen)
         && !(screen instanceof WinScreen)
         && sg.UiRenderer.ensureInitialized()) {
         if (screen != lastScreen) {
            lastScreen = screen;
            screenOpenedAt = Util.getMillis();
         }

         active = true;
         fontScale = screen instanceof sg.MenuPageScreen ? MENU_FONT_SIZE * sg.UiRenderer.resolutionScale() / REFERENCE_FONT_SIZE : 1.0F;
         boolean screenOwnsGuiFrame = screen instanceof sg.MenuPageScreen
            || screen instanceof TitleScreen
            || screen instanceof net.minecraft.client.gui.screens.GenericMessageScreen
            || screen instanceof LevelLoadingScreen
            || screen instanceof ProgressScreen
            || screen instanceof ReceivingLevelScreen
            || screen instanceof ConnectScreen
            || screen instanceof DisconnectedScreen;
         if (!screenOwnsGuiFrame) {
            sg.UiRenderer.beginGuiFrame(graphics);
            sg.UiRenderer.attachGui(graphics);
            sg.UiRenderer.setGlobalAlpha(sg.UiStyleMath.easeTransition((float)(Util.getMillis() - screenOpenedAt) / SCREEN_TRANSITION_MILLIS));
            guiFrameAttached = true;
         }
      }
   }

   public static void drawSliderRow(AbstractWidget widget, double value, Component label) {
      drawRowBackground(widget);
      float scale = sg.UiRenderer.resolutionScale();
      float padding = rowPadding();
      float alpha = widget.britvaAlpha() * (widget.active ? 1.0F : DISABLED_SLIDER_ALPHA);
      String labelText = label.getString();
      int separatorIndex = labelText.lastIndexOf(SLIDER_LABEL_VALUE_SEPARATOR);
      String nameText = separatorIndex > 0
         ? labelText.substring(0, separatorIndex)
         : labelText;
      String valueText = separatorIndex > 0 ? labelText.substring(separatorIndex + 2) : "";
      float leftX = widget.getX() + padding;
      float contentWidth = widget.getWidth() - padding * 2.0F;
      float valueFontSize = SLIDER_VALUE_FONT_SIZE * scale;
      float labelY = widget.getY() + SLIDER_LABEL_Y_INSET * scale;
      float valueWidth = sg.UiRenderer.textWidth(valueText, valueFontSize);
      sg.UiRenderer.drawText(
         valueText,
         leftX + contentWidth - valueWidth,
         labelY,
         valueFontSize,
         rowTextColor(widget, SLIDER_VALUE_COLOR)
      );
      sg.UiRenderer.drawText(
         ellipsize(
            nameText,
            SLIDER_LABEL_MEASURE_SIZE * scale,
            contentWidth - valueWidth - SLIDER_LABEL_GAP * scale
         ),
         leftX,
         labelY,
         SLIDER_LABEL_FONT_SIZE * scale,
         rowTextColor(widget, SLIDER_LABEL_COLOR)
      );
      float trackHeight = SLIDER_TRACK_HEIGHT * scale;
      float trackY = widget.getY() + widget.getHeight() - SLIDER_TRACK_BOTTOM_OFFSET * scale;
      float fillWidth = Mth.clamp((float)value, 0.0F, 1.0F) * contentWidth;
      sg.CornerRadii trackRadii = sg.CornerRadii.all(trackHeight / 2.0F);
      sg.UiRenderer.drawRoundedRect(
         leftX,
         trackY,
         contentWidth,
         trackHeight,
         trackRadii,
         sg.UiStyleMath.scaleAlpha(SLIDER_TRACK_COLOR, alpha)
      );
      sg.UiRenderer.drawRoundedRect(
         leftX,
         trackY,
         Math.max(trackHeight, fillWidth),
         trackHeight,
         trackRadii,
         sg.UiStyleMath.scaleAlpha(SLIDER_FILL_COLOR, alpha)
      );
      float hover = widget.britvaHover;
      float thumbSize = SLIDER_THUMB_SIZE * scale * (1.0F + hover * SLIDER_THUMB_HOVER_GROWTH);
      int thumbColor = sg.UiStyleMath.scaleAlpha(-1, alpha);
      sg.UiRenderer.drawEllipse(
         leftX + fillWidth - thumbSize / 2.0F,
         trackY + trackHeight / 2.0F - thumbSize / 2.0F,
         thumbSize,
         thumbSize,
         thumbColor,
         sg.UiStyleMath.scaleAlpha(SLIDER_THUMB_SHADOW_COLOR, alpha),
         1.0F
      );
   }

   private static int rowTextColor(AbstractWidget widget, int color) {
      return sg.UiStyleMath.scaleAlpha(
         widget.active ? color : DISABLED_ROW_TEXT_COLOR, widget.britvaAlpha() * (widget.active ? 1.0F : DISABLED_ROW_TEXT_ALPHA)
      );
   }

   public static boolean drawTooltip(
      GuiGraphics graphics, List<? extends FormattedCharSequence> text, int mouseX, int mouseY
   ) {
      if (!text.isEmpty() && sg.UiRenderer.ensureInitialized()) {
         float scale = sg.UiRenderer.resolutionScale();
         float fontSize = TOOLTIP_FONT_SIZE * scale;
         float lineHeight = fontSize * TOOLTIP_LINE_HEIGHT_RATIO;
         float padding = TOOLTIP_PADDING * scale;
         float screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
         float screenHeight = Minecraft.getInstance().getWindow().getGuiScaledHeight();
         float maxTextWidth = Math.min(TOOLTIP_MAX_WIDTH * scale, screenWidth - TOOLTIP_SCREEN_WIDTH_MARGIN * scale);
         List<String> lines = new ArrayList<>();

         for (FormattedCharSequence sourceLine : text) {
            wrapPlainLine(plainText(sourceLine), fontSize, maxTextWidth, lines);
         }

         if (lines.isEmpty()) {
            return false;
         }

         float textWidth = 0.0F;

         for (String line : lines) {
            textWidth = Math.max(textWidth, sg.UiRenderer.textWidth(line, fontSize));
         }

         float panelWidth = textWidth + padding * 2.0F;
         float panelHeight = lines.size() * lineHeight
            + padding * 2.0F
            - (lineHeight - fontSize);
         float panelX = Mth.clamp(
            mouseX + TOOLTIP_MOUSE_X_OFFSET * scale, TOOLTIP_LEFT_MARGIN, Math.max(TOOLTIP_MIN_X_BOUND, screenWidth - panelWidth - TOOLTIP_RIGHT_MARGIN)
         );
         float panelY = Mth.clamp(
            mouseY - TOOLTIP_MOUSE_Y_OFFSET * scale, TOOLTIP_TOP_MARGIN, Math.max(TOOLTIP_MIN_Y_BOUND, screenHeight - panelHeight - TOOLTIP_BOTTOM_MARGIN)
         );
         int contentKey = 31 * lines.hashCode() + lines.size();
         sg.UiRenderer.flushGui(graphics);
         panelY = beginTooltipReveal(contentKey, Math.round(panelY));
         drawTooltipPanel(panelX, panelY, panelWidth, panelHeight);
         float cursorY = panelY + padding;

         for (int lineIndex = 0; lineIndex < lines.size(); lineIndex++) {
            sg.UiRenderer.drawText(
               lines.get(lineIndex),
               panelX + padding,
               cursorY,
               fontSize,
               lineIndex == 0 ? TOOLTIP_TITLE_COLOR : TOOLTIP_BODY_COLOR
            );
            cursorY += lineHeight;
         }

         restoreTooltipAlpha();
         sg.UiRenderer.renderGuiBatches(graphics);
         return true;
      } else {
         return false;
      }
   }

   public static float textWidth(String text) {
      return sg.UiRenderer.textWidth(text, fontSize());
   }

   private record Run(String text, int color, boolean underline, boolean strike) {
   }
}

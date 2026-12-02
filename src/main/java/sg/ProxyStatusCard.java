package sg;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ProxyStatusCard extends AbstractWidget {
   public static final float PREFERRED_WIDTH = 264.0F;
   public static final float PREFERRED_HEIGHT = 132.0F;
   private static final float CONTENT_PADDING = 14.0F;
   private static final float BUTTON_HEIGHT = 34.0F;
   private static long openedAtMillis;
   private final Screen parentScreen;
   private final int entranceIndex;
   private final sg.UiMotion.Spring hoverSpring = new sg.UiMotion.Spring(sg.UiMotion.STANDARD_CURVE, 0.0F);
   private final sg.TextWipeTransition statusTransition = new sg.TextWipeTransition();
   private static final String NARRATION_LABEL = "Proxy";
   private static final float BUTTON_BOTTOM_OFFSET = 48.0F;
   private static final float BUTTON_LEFT_PADDING = 14.0F;
   private static final float BUTTON_RIGHT_PADDING = 14.0F;
   private static final float BUTTON_HIT_HEIGHT = 34.0F;
   private static final float PANEL_RADIUS = 22.0F;
   private static final float PANEL_SHADE = 0.12F;
   private static final int PANEL_COLOR = 738197503;
   private static final String TITLE = "Прокси";
   private static final float TITLE_LEFT_PADDING = 14.0F;
   private static final float TITLE_TOP_PADDING = 14.0F;
   private static final float TITLE_FONT_SIZE = 11.0F;
   private static final int TITLE_COLOR = -6116424;
   private static final float STATUS_DOT_SIZE = 7.0F;
   private static final float STATUS_TOP_PADDING = 14.0F;
   private static final float STATUS_TOP_OFFSET = 26.0F;
   private static final float STATUS_DOT_LEFT_PADDING = 14.0F;
   private static final int ENABLED_DOT_COLOR = -8210689;
   private static final int DISABLED_DOT_COLOR = -6116424;
   private static final String DISABLED_LABEL = "Выключен";
   private static final String EMPTY_ADDRESS_LABEL = "Не задан";
   private static final float STATUS_TEXT_LEFT_PADDING = 14.0F;
   private static final float STATUS_DOT_TEXT_GAP = 9.0F;
   private static final float STATUS_TEXT_Y_OFFSET = 4.0F;
   private static final float STATUS_FONT_SIZE = 14.0F;
   private static final int ENABLED_STATUS_COLOR = -788742;
   private static final int DISABLED_STATUS_COLOR = -3551014;
   private static final String DIRECT_CONNECTION_LABEL = "Подключение идёт напрямую";
   private static final String MISSING_ADDRESS_LABEL = "Адрес не заполнен";
   private static final String SOCKS5_LABEL = "SOCKS5";
   private static final String SOCKS4_LABEL = "SOCKS4";
   private static final float DESCRIPTION_LEFT_PADDING = 14.0F;
   private static final float DESCRIPTION_TOP_GAP = 22.0F;
   private static final float DESCRIPTION_FONT_SIZE = 10.5F;
   private static final int DESCRIPTION_COLOR = -6116424;
   private static final float BUTTON_TOTAL_PADDING = 28.0F;
   private static final float BUTTON_LEFT_OFFSET = 14.0F;
   private static final float BUTTON_RENDER_HEIGHT = 34.0F;
   private static final float BUTTON_RADIUS = 10.0F;
   private static final int BUTTON_IDLE_COLOR = 788529151;
   private static final int BUTTON_HOVER_COLOR = 1509949439;
   private static final String SETTINGS_LABEL = "Настроить прокси";
   private static final float BUTTON_FONT_SIZE = 11.5F;
   private static final float BUTTON_TEXT_CENTER_HEIGHT = 34.0F;
   private static final int BUTTON_TEXT_COLOR = -788742;

   @Override
   public void onClick(double mouseX, double mouseY) {
      if (this.isSettingsButtonHovered(mouseX, mouseY)) {
         Minecraft.getInstance().setScreen(new sg.ProxySettingsScreen(this.parentScreen));
      }
   }

   public ProxyStatusCard(
      Screen parentScreen,
      int x,
      int y,
      int width,
      int height,
      int entranceIndex
   ) {
      super(x, y, width, height, Component.literal(NARRATION_LABEL));
      this.parentScreen = parentScreen;
      this.entranceIndex = entranceIndex;
      if (openedAtMillis == 0L) {
         openedAtMillis = Util.getMillis();
      }
   }

   public static void setOpenedAtMillis(long newOpenedAtMillis) {
      openedAtMillis = newOpenedAtMillis;
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput output) {
   }

   @Override
   protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      long nowMillis = Util.getMillis();
      float entranceAlpha = sg.UiStyleMath.staggeredProgress(nowMillis - openedAtMillis, this.entranceIndex);
      if (!(entranceAlpha <= 0.0F)) {
         float scale = sg.UiRenderer.resolutionScale();
         float x = this.getX();
         float y = this.getY();
         float width = this.width;
         float height = this.height;
         sg.UiRenderer.drawFixedShadePanel(
            x,
            y,
            width,
            height,
            sg.CornerRadii.all(PANEL_RADIUS * scale),
            entranceAlpha,
            PANEL_SHADE,
            PANEL_COLOR
         );
         boolean proxyEnabled = sg.ProxyState.enabled;
         sg.ProxyConfig proxy = sg.ProxyState.selectedProxy;
         boolean configured = proxyEnabled
            && proxy != null
            && !proxy.address.isEmpty();
         sg.UiRenderer.drawText(
            TITLE,
            x + TITLE_LEFT_PADDING * scale,
            y + TITLE_TOP_PADDING * scale,
            TITLE_FONT_SIZE * scale,
            sg.UiStyleMath.scaleAlpha(TITLE_COLOR, entranceAlpha)
         );
         float dotSize = STATUS_DOT_SIZE * scale;
         float statusY = y + STATUS_TOP_PADDING * scale + STATUS_TOP_OFFSET * scale;
         sg.UiRenderer.drawRoundedRect(
            x + STATUS_DOT_LEFT_PADDING * scale,
            statusY,
            dotSize,
            dotSize,
            sg.CornerRadii.all(dotSize / 2.0F),
            sg.UiStyleMath.scaleAlpha(configured ? ENABLED_DOT_COLOR : DISABLED_DOT_COLOR, entranceAlpha)
         );
         String statusText = !proxyEnabled
            ? DISABLED_LABEL
            : (proxy != null && !proxy.address.isEmpty() ? proxy.address : EMPTY_ADDRESS_LABEL);
         this.statusTransition
            .render(
               statusText,
               x + STATUS_TEXT_LEFT_PADDING * scale + dotSize + STATUS_DOT_TEXT_GAP * scale,
               statusY - STATUS_TEXT_Y_OFFSET * scale,
               STATUS_FONT_SIZE * scale,
               sg.UiStyleMath.scaleAlpha(configured ? ENABLED_STATUS_COLOR : DISABLED_STATUS_COLOR, entranceAlpha),
               0
            );
         String description = !proxyEnabled
            ? DIRECT_CONNECTION_LABEL
            : (
               proxy != null && !proxy.address.isEmpty()
                  ? (proxy.type == sg.ProxyConfig.ProxyType.SOCKS5 ? SOCKS5_LABEL : SOCKS4_LABEL)
                  : MISSING_ADDRESS_LABEL
            );
         sg.UiRenderer.drawText(
            description,
            x + DESCRIPTION_LEFT_PADDING * scale,
            statusY + DESCRIPTION_TOP_GAP * scale,
            DESCRIPTION_FONT_SIZE * scale,
            sg.UiStyleMath.scaleAlpha(DESCRIPTION_COLOR, entranceAlpha)
         );
         boolean hovered = this.isSettingsButtonHovered(mouseX, mouseY);
         float hoverProgress = this.hoverSpring.update(hovered ? 1.0F : 0.0F);
         float buttonY = this.buttonY();
         float buttonWidth = width - BUTTON_TOTAL_PADDING * scale;
         sg.UiRenderer.drawRoundedRect(
            x + BUTTON_LEFT_OFFSET * scale,
            buttonY,
            buttonWidth,
            BUTTON_RENDER_HEIGHT * scale,
            sg.CornerRadii.all(BUTTON_RADIUS * scale),
            sg.UiStyleMath.scaleAlpha(sg.UiStyleMath.lerpColor(BUTTON_IDLE_COLOR, BUTTON_HOVER_COLOR, hoverProgress), entranceAlpha)
         );
         String buttonText = SETTINGS_LABEL;
         float buttonFontSize = BUTTON_FONT_SIZE * scale;
         sg.UiRenderer.drawText(
            buttonText,
            x
               + width / 2.0F
               - sg.UiRenderer.textWidth(buttonText, buttonFontSize) / 2.0F,
            buttonY + (BUTTON_TEXT_CENTER_HEIGHT * scale - buttonFontSize) / 2.0F,
            buttonFontSize,
            sg.UiStyleMath.scaleAlpha(BUTTON_TEXT_COLOR, entranceAlpha)
         );
      }
   }

   private float buttonY() {
      return (float)this.getY() + this.height - BUTTON_BOTTOM_OFFSET * sg.UiRenderer.resolutionScale();
   }

   private boolean isSettingsButtonHovered(double mouseX, double mouseY) {
      float scale = sg.UiRenderer.resolutionScale();
      float buttonY = this.buttonY();
      return mouseX >= this.getX() + BUTTON_LEFT_PADDING * scale
         && mouseX < (float)this.getX() + this.width - BUTTON_RIGHT_PADDING * scale
         && mouseY >= buttonY
         && mouseY < buttonY + BUTTON_HIT_HEIGHT * scale;
   }
}

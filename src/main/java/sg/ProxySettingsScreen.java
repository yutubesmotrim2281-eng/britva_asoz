package sg;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ProxySettingsScreen extends sg.MenuPageScreen {
   private static final float UNUSED_FIELD_START_Y = 214.0F;
   private static final float UNUSED_ROW_HEIGHT = 34.0F;
   private static final float UNUSED_ROW_GAP = 10.0F;
   private final sg.ProxyStatusPinger statusPinger = new sg.ProxyStatusPinger();
   private sg.UiEditBox addressInput;
   private sg.UiEditBox usernameInput;
   private sg.UiEditBox passwordInput;
   private boolean useSocks4;
   private static final String SCREEN_TITLE = "Proxy";
   private static final String SECTION_LABEL = "СЕТЬ";
   private static final String HEADING_LABEL = "Прокси";
   private static final String DESCRIPTION_LABEL = "Через него пойдёт подключение к серверам";
   private static final float ROW_HEIGHT = 34.0F;
   private static final float ROW_GAP = 10.0F;
   private static final float FIELD_START_Y = 214.0F;
   private static final String ADDRESS_LABEL = "Адрес";
   private static final String ADDRESS_PLACEHOLDER = "хост:порт";
   private static final String USERNAME_LABEL = "Логин";
   private static final String USERNAME_PLACEHOLDER = "если нужен";
   private static final String PASSWORD_LABEL = "Пароль";
   private static final String PASSWORD_PLACEHOLDER = "если нужен";
   private static final String SOCKS5_LABEL = "SOCKS5";
   private static final String SOCKS4_LABEL = "SOCKS4";
   private static final String ENABLED_LABEL = "Использовать прокси";
   private static final String SAVE_LABEL = "Сохранить";
   private static final float SAVE_FONT_SIZE = 11.5F;
   private static final String TEST_LABEL = "Проверить";
   private static final float TEST_FONT_SIZE = 11.5F;
   private static final float TEXT_FIELD_HEIGHT = 34.0F;
   private static final float TEXT_FIELD_FONT_SIZE = 12.5F;
   private static final String EMPTY_ADDRESS_MESSAGE = "Адрес не заполнен";
   private static final float STATUS_BOTTOM_INSET = 44.0F;
   private static final float STATUS_FONT_SIZE = 11.0F;
   private static final int STATUS_COLOR = -3551014;
   private static final String ENABLED_DESCRIPTION = "подключение пойдёт через него";
   private static final String DISABLED_DESCRIPTION = "подключение идёт напрямую";

   @Override
   protected void buildContent() {
      sg.ProxyConfig config = sg.ProxyState.selectedProxy == null ? new sg.ProxyConfig() : sg.ProxyState.selectedProxy;
      this.useSocks4 = config.type == sg.ProxyConfig.ProxyType.SOCKS4;
      int rowHeight = this.scaledPixels(ROW_HEIGHT);
      int rowGap = this.scaledPixels(ROW_GAP);
      int rowY = this.scaledPixels(FIELD_START_Y);
      this.addressInput = this.addTextField(rowY, ADDRESS_LABEL, ADDRESS_PLACEHOLDER, config.address);
      rowY += rowHeight + rowGap;
      this.usernameInput = this.addTextField(rowY, USERNAME_LABEL, USERNAME_PLACEHOLDER, config.username);
      rowY += rowHeight + rowGap;
      this.passwordInput = this.addTextField(rowY, PASSWORD_LABEL, PASSWORD_PLACEHOLDER, config.password);
      rowY += rowHeight + rowGap;
      this.addRenderableWidget(
         new sg.SegmentedChoiceWidget(
            this.contentX,
            rowY,
            this.contentWidth,
            rowHeight,
            new String[]{SOCKS5_LABEL, SOCKS4_LABEL},
            () -> this.useSocks4 ? 1 : 0,
            selectedTypeIndex -> {
               this.useSocks4 = selectedTypeIndex == 1;
               this.saveProxy();
            },
            () -> true
         )
      );
      rowY += rowHeight + rowGap;
      this.addRenderableWidget(
         new sg.BooleanOptionWidget(
            this.contentX,
            rowY,
            this.contentWidth,
            rowHeight,
            ENABLED_LABEL,
            () -> sg.ProxyState.enabled ? ENABLED_DESCRIPTION : DISABLED_DESCRIPTION,
            () -> sg.ProxyState.enabled,
            enabled -> {
               sg.ProxyState.enabled = enabled;
               this.saveProxy();
            },
            () -> true
         )
      );
      rowY += rowHeight + rowGap * 2;
      int buttonWidth = (this.contentWidth - rowGap) / 2;
      this.addRenderableWidget(
         new sg.AnimatedIconButton(
               this.contentX, rowY, buttonWidth, rowHeight, Component.literal(SAVE_LABEL), null, 4, this::saveProxy
            )
            .fontSize(SAVE_FONT_SIZE * this.scale)
      );
      this.addRenderableWidget(
         new sg.AnimatedIconButton(
               this.contentX + buttonWidth + rowGap,
               rowY,
               buttonWidth,
               rowHeight,
               Component.literal(TEST_LABEL),
               null,
               0,
               this::testProxy
            )
            .fontSize(TEST_FONT_SIZE * this.scale)
      );
   }

   @Override
   public void onClose() {
      this.saveProxy();
      super.onClose();
   }

   private void testProxy() {
      this.saveProxy();
      sg.ProxyConfig config = sg.ProxyState.selectedProxy;
      if (config.address.isEmpty()) {
         this.statusPinger.statusText = EMPTY_ADDRESS_MESSAGE;
      } else {
         this.statusPinger.pingAsync(config.getHost(), config.getPort(), config);
      }
   }

   @Override
   protected String description() {
      return DESCRIPTION_LABEL;
   }

   private void saveProxy() {
      sg.ProxyState.selectedProxy = new sg.ProxyConfig(this.useSocks4, this.addressInput.getValue().trim(), this.usernameInput.getValue(), this.passwordInput.getValue());
      sg.ProxyConfigStore.setDefaultProxy(sg.ProxyState.selectedProxy);
      sg.ProxyConfigStore.save();
   }

   @Override
   protected void drawContent(int mouseX, int mouseY) {
      String statusText = this.statusPinger.statusText;
      if (statusText != null && !statusText.isEmpty()) {
         sg.UiRenderer.drawText(ChatFormatting.stripFormatting(statusText), this.contentX, this.height - STATUS_BOTTOM_INSET * this.scale, STATUS_FONT_SIZE * this.scale, STATUS_COLOR);
      }
   }

   @Override
   protected boolean showsSidebar() {
      return false;
   }

   @Override
   protected String heading() {
      return HEADING_LABEL;
   }

   public ProxySettingsScreen(Screen parent) {
      super(parent, SCREEN_TITLE);
   }

   @Override
   protected String section() {
      return SECTION_LABEL;
   }

   private sg.UiEditBox addTextField(int y, String label, String placeholder, String value) {
      sg.UiEditBox input = new sg.UiEditBox(
            this.contentX, y, this.contentWidth, this.scaledPixels(TEXT_FIELD_HEIGHT), Component.literal(label), null
         )
         .placeholder(label + " — " + placeholder)
         .textSize(TEXT_FIELD_FONT_SIZE * this.scale);
      input.setMaxLength(128);
      input.setValue(value == null ? "" : value);
      this.addRenderableWidget(input);
      return input;
   }
}

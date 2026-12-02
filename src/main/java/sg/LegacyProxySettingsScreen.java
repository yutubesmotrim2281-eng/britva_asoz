package sg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import org.apache.commons.lang3.StringUtils;

public class LegacyProxySettingsScreen extends Screen {
   private boolean socks4 = false;
   private EditBox addressField;
   private EditBox usernameField;
   private EditBox passwordField;
   private Checkbox enabledCheckbox;
   private final Screen parentScreen;
   private MutableComponent statusMessage = Component.literal("");
   private int[] rowY;
   private int fieldX;
   private sg.ProxyStatusPinger proxyTest = new sg.ProxyStatusPinger();
   private static final String TITLE = "Proxy";
   private static final String INVALID_ADDRESS_MESSAGE = "Invalid IP:PORT";
   private static final String ADDRESS_SEPARATOR = ":";
   private static final int MAX_PORT = 65535;
   private static final String SAVED_MESSAGE = "Settings saved";
   private static final String PROXY_TYPE_LABEL = "Proxy Type:";
   private static final int PROXY_TYPE_COLOR = 2084095;
   private static final String AUTHENTICATION_LABEL = "Proxy Authentication (optional)";
   private static final int AUTHENTICATION_COLOR = 16777215;
   private static final String ADDRESS_LABEL = "IP:PORT: ";
   private static final int ADDRESS_COLOR = 2084095;
   private static final String USER_ID_LABEL = "User ID: ";
   private static final int USER_ID_COLOR = 2084095;
   private static final String USERNAME_LABEL = "Username: ";
   private static final int USERNAME_COLOR = 2084095;
   private static final String PASSWORD_LABEL = "Password: ";
   private static final int PASSWORD_COLOR = 2084095;
   private static final int STATUS_COLOR = 2084095;
   private static final String SOCKS4_LABEL = "Socks 4";
   private static final String SOCKS5_LABEL = "Socks 5";
   private static final String APPLY_LABEL = "Apply";
   private static final String TEST_LABEL = "Test";
   private static final String ENABLED_LABEL = "Proxy Enabled";
   private static final String ENABLED_MEASURE_LABEL = "Proxy Enabled";
   private static final String CANCEL_LABEL = "Cancel";
   private static final String NONE_ADDRESS = "none";
   private static final String MISSING_TEST_PROXY_MESSAGE = "Specify proxy to test";
   private static final String TEST_HOST = "mc.funtime.su";
   private static final int MISSING_PROXY_COLOR = 16733525;
   private static final String TOGGLED_SOCKS4_LABEL = "Socks 4";
   private static final String TOGGLED_SOCKS5_LABEL = "Socks 5";
   private static final int SAVED_MESSAGE_COLOR = 5635925;
   private static final int INVALID_ADDRESS_COLOR = 16733525;

   @Override
   public void tick() {
      if (this.addressField != null && this.addressField.isFocused()) {
         this.addressField.setCursorPosition(this.addressField.getCursorPosition());
      }

      if (this.usernameField != null && this.usernameField.isFocused()) {
         this.usernameField.setCursorPosition(this.usernameField.getCursorPosition());
      }

      if (this.passwordField != null && this.passwordField.isFocused()) {
         this.passwordField.setCursorPosition(this.passwordField.getCursorPosition());
      }
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(graphics, mouseX, mouseY, partialTick);
      super.render(graphics, mouseX, mouseY, partialTick);
      if (this.enabledCheckbox.selected() && invalidAddress(this.addressField.getValue())) {
         this.enabledCheckbox.onPress();
      }

      graphics.drawString(this.font, PROXY_TYPE_LABEL, this.width / 2 - 149, this.rowY[1] + 5, PROXY_TYPE_COLOR);
      graphics.drawCenteredString(this.font, AUTHENTICATION_LABEL, this.width / 2, this.rowY[3] + 8, AUTHENTICATION_COLOR);
      graphics.drawString(this.font, ADDRESS_LABEL, this.width / 2 - 125, this.rowY[2] + 5, ADDRESS_COLOR);
      this.addressField.render(graphics, mouseX, mouseY, partialTick);
      if (this.socks4) {
         graphics.drawString(this.font, USER_ID_LABEL, this.width / 2 - 140, this.rowY[4] + 5, USER_ID_COLOR);
         this.usernameField.render(graphics, mouseX, mouseY, partialTick);
      } else {
         graphics.drawString(this.font, USERNAME_LABEL, this.width / 2 - 140, this.rowY[4] + 5, USERNAME_COLOR);
         graphics.drawString(this.font, PASSWORD_LABEL, this.width / 2 - 140, this.rowY[5] + 5, PASSWORD_COLOR);
         this.usernameField.render(graphics, mouseX, mouseY, partialTick);
         this.passwordField.render(graphics, mouseX, mouseY, partialTick);
      }

      Component status = !this.statusMessage.getString().isEmpty() ? this.statusMessage : Component.literal(this.proxyTest.statusText);
      graphics.drawCenteredString(this.font, status, this.width / 2, this.rowY[6] + 5, STATUS_COLOR);
   }

   @Override
   protected void init() {
      int fieldWidth = 160;
      this.layoutRows(10, fieldWidth, 26);
      this.socks4 = sg.ProxyState.selectedProxy.type == sg.ProxyConfig.ProxyType.SOCKS4;
      Button typeButton = Button.builder(Component.literal(this.socks4 ? SOCKS4_LABEL : SOCKS5_LABEL), button -> {
         this.socks4 = !this.socks4;
         button.setMessage(Component.literal(this.socks4 ? TOGGLED_SOCKS4_LABEL : TOGGLED_SOCKS5_LABEL));
      }).bounds(this.fieldX, this.rowY[1], fieldWidth, 20).build();
      this.addRenderableWidget(typeButton);
      this.addressField = new EditBox(this.font, this.fieldX, this.rowY[2], fieldWidth, 20, Component.literal(""));
      this.addressField.setValue(sg.ProxyState.selectedProxy.address);
      this.addressField.setMaxLength(1024);
      this.addressField.setFocused(true);
      this.addRenderableWidget(this.addressField);
      this.usernameField = new EditBox(this.font, this.fieldX, this.rowY[4], fieldWidth, 20, Component.literal(""));
      this.usernameField.setMaxLength(255);
      this.usernameField.setValue(sg.ProxyState.selectedProxy.username);
      this.addRenderableWidget(this.usernameField);
      this.passwordField = new EditBox(this.font, this.fieldX, this.rowY[5], fieldWidth, 20, Component.literal(""));
      this.passwordField.setMaxLength(255);
      this.passwordField.setValue(sg.ProxyState.selectedProxy.password);
      this.addRenderableWidget(this.passwordField);
      int buttonsX = this.width / 2 - fieldWidth / 2 * 3 / 2;
      Button applyButton = Button.builder(Component.literal(APPLY_LABEL), button -> {
         if (this.validateAddress()) {
            this.saveSettings();
            Minecraft.getInstance().setScreen(new sg.ServerBrowserScreen(new TitleScreen()));
         }
      }).bounds(buttonsX, this.rowY[8], fieldWidth / 2 - 3, 20).build();
      this.addRenderableWidget(applyButton);
      Button testButton = Button.builder(Component.literal(TEST_LABEL), button -> {
         if (!this.addressField.getValue().isEmpty() && !this.addressField.getValue().equalsIgnoreCase(NONE_ADDRESS)) {
            if (this.validateAddress()) {
               this.proxyTest = new sg.ProxyStatusPinger();
               this.proxyTest.pingAsync(TEST_HOST, 25565, new sg.ProxyConfig(this.socks4, this.addressField.getValue(), this.usernameField.getValue(), this.passwordField.getValue()));
            }
         } else {
            this.statusMessage = Component.literal(MISSING_TEST_PROXY_MESSAGE).withStyle(style -> style.withColor(TextColor.fromRgb(MISSING_PROXY_COLOR)));
         }
      }).bounds(buttonsX + fieldWidth / 2 + 3, this.rowY[8], fieldWidth / 2 - 3, 20).build();
      this.addRenderableWidget(testButton);
      this.enabledCheckbox = Checkbox.builder(Component.literal(ENABLED_LABEL), Minecraft.getInstance().font)
         .pos(this.width / 2 - (15 + this.font.width(ENABLED_MEASURE_LABEL)) / 2, this.rowY[7])
         .selected(sg.ProxyState.enabled)
         .build();
      this.addRenderableWidget(this.enabledCheckbox);
      Button cancelButton = Button.builder(Component.literal(CANCEL_LABEL), button -> Minecraft.getInstance().setScreen(this.parentScreen))
         .bounds(buttonsX + (fieldWidth / 2 + 3) * 2, this.rowY[8], fieldWidth / 2 - 3, 20)
         .build();
      this.addRenderableWidget(cancelButton);
   }

   private static boolean invalidAddress(String address) {
      String[] parts = address.split(ADDRESS_SEPARATOR);
      if (parts.length > 1) {
         if (!StringUtils.isNumeric(parts[1])) {
            return true;
         }

         int port = Integer.parseInt(parts[1]);
         return port < 0 || port > MAX_PORT;
      } else {
         return true;
      }
   }

   private boolean validateAddress() {
      if (invalidAddress(this.addressField.getValue())) {
         this.statusMessage = Component.literal(INVALID_ADDRESS_MESSAGE).withStyle(style -> style.withColor(TextColor.fromRgb(INVALID_ADDRESS_COLOR)));
         this.addressField.setFocused(true);
         return false;
      } else {
         return true;
      }
   }

   private void saveSettings() {
      sg.ProxyState.selectedProxy = new sg.ProxyConfig(this.socks4, this.addressField.getValue(), this.usernameField.getValue(), this.passwordField.getValue());
      sg.ProxyState.enabled = this.enabledCheckbox.selected();
      sg.ProxyConfigStore.setDefaultProxy(sg.ProxyState.selectedProxy);
      sg.ProxyConfigStore.save();
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode != 257 && keyCode != 335 || !this.addressField.isFocused() && !this.usernameField.isFocused() && !this.passwordField.isFocused()) {
         super.keyPressed(keyCode, scanCode, modifiers);
         this.statusMessage = Component.literal("");
         this.proxyTest.statusText = "";
         return true;
      } else {
         this.saveSettings();
         this.statusMessage = Component.literal(SAVED_MESSAGE).withStyle(style -> style.withColor(TextColor.fromRgb(SAVED_MESSAGE_COLOR)));
         return true;
      }
   }

   public LegacyProxySettingsScreen(Screen parentScreen) {
      super(Component.literal(TITLE));
      this.parentScreen = parentScreen;
   }

   private void layoutRows(int rows, int fieldWidth, int rowHeight) {
      this.fieldX = this.width / 2 - fieldWidth / 2;
      this.rowY = new int[rows];
      int bottom = (this.height + rows * rowHeight) / 2;
      int top = bottom - rows * rowHeight;

      for (int index = 0; index != rows; index++) {
         this.rowY[index] = top + rowHeight * index;
      }
   }

   @Override
   public void onClose() {
      this.saveSettings();
      this.statusMessage = Component.literal("");
      super.onClose();
   }
}

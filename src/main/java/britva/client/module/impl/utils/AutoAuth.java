package britva.client.module.impl.utils;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.TextSetting;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

public class AutoAuth extends Module {
   public final TextSetting registerPassword;
   public final TextSetting loginPassword;
   private static final long р0 = 4000L;
   private final Map<Object, AutoAuth.State> sessionStates;
   private static final String MODULE_NAME = "AutoAuth";
   private static final String DESCRIPTION = "Автоматически регистрируется и авторизуется на серверах";
   private static final String REGISTER_PASSWORD_LABEL = "Пароль регистрации";
   private static final String DEFAULT_REGISTER_PASSWORD = "Hellorr67";
   private static final String LOGIN_PASSWORD_LABEL = "Пароль авторизации";
   private static final String DEFAULT_LOGIN_PASSWORD = "Hellorr67";
   private static final String IGNORED_GLOBAL_CHAT_MARKER = "Ⓖ";
   private static final String IGNORED_LOCAL_CHAT_MARKER = "Ⓛ";
   private static final String REGISTER_PROMPT = "/register";
   private static final String REGISTER_PROMPT_RUSSIAN = "зарегистрируйтесь";
   private static final String SHORT_REGISTER_PROMPT = "/reg";
   private static final String LOGIN_TOKEN_SEPARATOR = " ";
   private static final String LOGIN_PROMPT = "/login";
   private static final String SHORT_LOGIN_PROMPT = "/l";
   private static final long COMMAND_THROTTLE_MILLIS = 4000L;
   private static final String BLANK_PASSWORD_MESSAGE = "§c[AutoAuth] пароль в настройках пуст — вводить нечем";
   private static final String SHARED_PASSWORD_GUIDANCE = "§e[AutoAuth] укажите пароль в настройках модуля — он общий для всех аккаунтов";

   private void sendAuthCommand(boolean registration) {
      if (mc.player != null && mc.player.connection != null) {
         AutoAuth.State state = this.sessionState();
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - (registration ? state.lastRegisterMillis : state.lastLoginMillis) >= COMMAND_THROTTLE_MILLIS) {
            if (registration) {
               state.lastRegisterMillis = nowMillis;
            } else {
               state.lastLoginMillis = nowMillis;
            }

            String passwordValue = (registration ? this.registerPassword : this.loginPassword).getValue();
            String password = passwordValue == null ? "" : passwordValue;
            if (password.isBlank()) {
               ClientChat.send(BLANK_PASSWORD_MESSAGE);
            } else {
               mc.player
                  .connection
                  .sendCommand(
                     registration ? "reg " + password + " " + password : "login " + password
                  );
            }
         }
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive()) {
         if (event.getPacket() instanceof ClientboundSystemChatPacket packet) {
            Component content = packet.content();
            String message = content.getString();
            if (!message.contains(IGNORED_GLOBAL_CHAT_MARKER) && !message.contains(IGNORED_LOCAL_CHAT_MARKER)) {
               String normalizedMessage = message.toLowerCase(Locale.ROOT).trim();
               boolean registerPrompt = this.isRegisterPrompt(normalizedMessage);
               boolean loginPrompt = this.isLoginPrompt(normalizedMessage);
               if (registerPrompt || loginPrompt) {
                  BotSessionManager.getInstance().executeInCurrentSessionContext(() -> {
                     if (registerPrompt) {
                        this.sendAuthCommand(true);
                     }

                     if (loginPrompt) {
                        this.sendAuthCommand(false);
                     }
                  });
               }
            }
         }
      }
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      if (this.registerPassword.getValue().isBlank() || this.loginPassword.getValue().isBlank()) {
         ClientChat.send(SHARED_PASSWORD_GUIDANCE);
      }
   }

   private AutoAuth.State sessionState() {
      return this.sessionStates.computeIfAbsent(BotSessionManager.getInstance().getCurrentOwnerKey(), sessionKey -> new AutoAuth.State());
   }

   private boolean isRegisterPrompt(String message) {
      return message.contains(REGISTER_PROMPT) || message.contains(REGISTER_PROMPT_RUSSIAN) || message.contains(SHORT_REGISTER_PROMPT);
   }

   public AutoAuth() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.registerPassword = new TextSetting(REGISTER_PASSWORD_LABEL, DEFAULT_REGISTER_PASSWORD).allowPrintableCharacters();
      this.loginPassword = new TextSetting(LOGIN_PASSWORD_LABEL, DEFAULT_LOGIN_PASSWORD).allowPrintableCharacters();
      this.sessionStates = Collections.synchronizedMap(new WeakHashMap<>());
      this.addSettings(this.registerPassword, this.loginPassword);
      this.setGlobalEventListener(true);
   }

   private boolean isLoginPrompt(String message) {
      for (String token : message.split(LOGIN_TOKEN_SEPARATOR)) {
         if (token.equals(LOGIN_PROMPT) || token.equals(SHORT_LOGIN_PROMPT)) {
            return true;
         }
      }

      return false;
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.sessionStates.clear();
   }

   private static final class State {
      long lastRegisterMillis;
      long lastLoginMillis;
   }
}

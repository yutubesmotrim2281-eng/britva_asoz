package britva.client.discord;

import britva.client.BritvaClient;
import britva.client.module.impl.utils.DiscordAll.utils.DiscordEventHandlers;
import java.util.ArrayList;
import java.util.List;
import sg.ClientConsoleLog;
import sg.DiscordConfigStore;
import sg.DiscordRpcNative;
import sg.DiscordPresenceButton;

public class DiscordRichPresence {
   public static final int БЭ = 2;
   public static final int БД = 1;
   public static final int Б弟 = 29;
   private static final String чя = "1514143770524782702";
   private static final DiscordRichPresence.Button REQUIRED_BUTTON = new DiscordRichPresence.Button(DiscordRichPresence.REQUIRED_BUTTON_NAME, DiscordRichPresence.REQUIRED_BUTTON_URL);
   public static final String REQUIRED_BUTTON_LABEL = REQUIRED_BUTTON.name();
   private DiscordRichPresence.DiscordDaemonThread callbackThread = new DiscordRichPresence.DiscordDaemonThread();
   private long startedAtMillis;
   private final List<DiscordRichPresence.Button> customButtons = new ArrayList<>();
   private static final String APPLICATION_ID = "1514143770524782702";
   private static final String BETA_VERSION_LABEL = "Beta";
   private static final String RELEASE_VERSION_LABEL = "1.21.4";
   private static final long ELAPSED_MILLIS_PER_SECOND = 1000L;
   private static final long ELAPSED_SECONDS_PER_HOUR = 3600L;
   private static final long MINUTES_SECONDS_PER_HOUR = 3600L;
   private static final long SECONDS_PER_MINUTE = 60L;
   private static final long SECONDS_MODULO_MINUTE = 60L;
   private static final String HOUR_TIME_FORMAT = "%02d:%02d";
   private static final String MINUTE_TIME_FORMAT = "%02d";
   private static final String APPLY_THREAD_NAME = "Discord-RPC-Apply";
   private static final long TIMESTAMP_MILLIS_PER_SECOND = 1000L;
   private static final String AVATAR_IMAGE_KEY = "avatar";
   private static final String BETA_IMAGE_LABEL = "Beta";
   private static final String RELEASE_IMAGE_LABEL = "1.21.4";
   private static final String INITIALIZED_MESSAGE = "Discord Rich Presence initialized.";
   private static final String REQUIRED_BUTTON_NAME = "ТГК";
   private static final String REQUIRED_BUTTON_URL = "https://t.me/britvamyst";

   public boolean isRequiredButton(DiscordRichPresence.Button button) {
      return button != null && REQUIRED_BUTTON.name().equals(button.name()) && REQUIRED_BUTTON.url().equals(button.url());
   }

   public void setCustomButtons(List<DiscordRichPresence.Button> buttons) {
      this.customButtons.clear();
      if (buttons != null) {
         buttons.stream()
            .filter(
               button -> button != null
                  && button.name() != null
                  && !button.name().isBlank()
                  && button.url() != null
                  && !button.url().isBlank()
            )
            .filter(button -> !this.isRequiredButton(button))
            .limit(1L)
            .forEach(this.customButtons::add);
      }

      sg.DiscordConfigStore.getInstance().setButtons(this.customButtons);
      Thread applyThread = new Thread(this::updatePresence, APPLY_THREAD_NAME);
      applyThread.setDaemon(true);
      applyThread.start();
   }

   public String getElapsedTime() {
      long elapsedSeconds = this.startedAtMillis == 0L ? 0L : Math.max(0L, (System.currentTimeMillis() - this.startedAtMillis) / ELAPSED_MILLIS_PER_SECOND);
      long hours = elapsedSeconds / ELAPSED_SECONDS_PER_HOUR;
      long minutes = elapsedSeconds % MINUTES_SECONDS_PER_HOUR / SECONDS_PER_MINUTE;
      long seconds = elapsedSeconds % SECONDS_MODULO_MINUTE;
      return hours > 0L
         ? hours + ":" + String.format(HOUR_TIME_FORMAT, minutes, seconds)
         : minutes + ":" + String.format(MINUTE_TIME_FORMAT, seconds);
   }

   public String getVersionLabel() {
      return "Britva " + (BritvaClient.betaAccess ? BETA_VERSION_LABEL : RELEASE_VERSION_LABEL);
   }

   private void updatePresence() {
      try {
         britva.client.module.impl.utils.DiscordAll.utils.DiscordRichPresence.Builder builder = new britva.client.module.impl.utils.DiscordAll.utils.DiscordRichPresence.Builder();
         builder.setStartTimestamp(this.startedAtMillis / TIMESTAMP_MILLIS_PER_SECOND);
         builder.setDetails("User: " + this.getUsername());
         builder.setLargeImage(AVATAR_IMAGE_KEY, BritvaClient.betaAccess ? BETA_IMAGE_LABEL : RELEASE_IMAGE_LABEL);
         List<sg.DiscordPresenceButton> buttons = new ArrayList<>();

         for (DiscordRichPresence.Button button : this.getButtons()) {
            if (buttons.size() >= 2) {
               break;
            }

            buttons.add(sg.DiscordPresenceButton.of(button.name(), button.url()));
         }

         builder.setButtons(buttons);
         sg.DiscordRpcNative.INSTANCE.Discord_UpdatePresence(builder.build());
      } catch (Throwable updateFailure) {
         sg.ClientConsoleLog.error("Discord RPC: не смог обновить статус — " + updateFailure.getMessage());
      }
   }

   public String getUsername() {
      return String.valueOf(BritvaClient.username);
   }

   public void shutdown() {
      sg.DiscordRpcNative.INSTANCE.Discord_Shutdown();
      if (this.callbackThread != null && this.callbackThread.isAlive()) {
         this.callbackThread.interrupt();
      }
   }

   public List<DiscordRichPresence.Button> getButtons() {
      List<DiscordRichPresence.Button> buttons = new ArrayList<>();
      buttons.add(REQUIRED_BUTTON);
      buttons.addAll(this.customButtons);
      return List.copyOf(buttons);
   }

   public void initialize() {
      this.callbackThread = new DiscordRichPresence.DiscordDaemonThread();
      DiscordEventHandlers handlers = new DiscordEventHandlers.Builder().setReady((sg.DiscordReadyCallback)(user -> sg.ClientConsoleLog.info(INITIALIZED_MESSAGE))).build();
      sg.DiscordRpcNative.INSTANCE.Discord_Initialize(APPLICATION_ID, handlers, true, "");
      this.startedAtMillis = System.currentTimeMillis();
      this.customButtons.clear();
      sg.DiscordConfigStore.getInstance().getButtons().stream().filter(button -> !this.isRequiredButton(button)).limit(1L).forEach(this.customButtons::add);
      this.updatePresence();
      this.callbackThread.start();
   }

   public record Button(String name, String url) {
   }

   private class DiscordDaemonThread extends Thread {
      private static final String CALLBACK_THREAD_NAME = "Discord-RPC";
      private static final long CALLBACK_DELAY_MILLIS = 15000L;

      @Override
      public void run() {
         this.setName(CALLBACK_THREAD_NAME);

         try {
            while (true) {
               sg.DiscordRpcNative.INSTANCE.Discord_RunCallbacks();
               Thread.sleep(CALLBACK_DELAY_MILLIS);
            }
         } catch (Exception callbackFailure) {
            DiscordRichPresence.this.shutdown();
            super.run();
         }
      }
   }
}

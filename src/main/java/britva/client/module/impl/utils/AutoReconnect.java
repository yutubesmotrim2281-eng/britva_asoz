package britva.client.module.impl.utils;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.TextSetting;
import britva.client.util.time.Stopwatch;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import sg.LazyValue;

public class AutoReconnect extends Module {
   public static sg.LazyValue<AutoReconnect> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AutoReconnect.class));
   TextSetting anarchyCommand;
   private int currentAnarchy;
   Stopwatch reconnectTimer;
   private static final String MODULE_NAME = "AutoReconnect";
   private static final String DESCRIPTION = "Автоматически заходит на анку, если вас кикнуло";
   private static final String ANARCHY_LABEL = "Анархия";
   private static final String DEFAULT_ANARCHY_COMMAND = "/an505";
   private static final String ANARCHY_TITLE_MARKER = "Анархия-";
   private static final String ANARCHY_TITLE_SEPARATOR = "Анархия-";
   private static final String TITLE_DIGITS_PATTERN = "\\D";
   private static final String COMMAND_DIGITS_PATTERN = "\\D";
   private static final double RECONNECT_DELAY_MILLIS = 3500.0;
   private static final String CONNECT_KICK_MARKER = "Вы были кикнуты при подключении к серверу Anarchy";
   private static final String SERVER_FULL_SUFFIX = ": Сервер заполнен!";
   private static final long RETRY_ELAPSED_MILLIS = 2000L;

   private void updateCurrentAnarchy() {
      if (mc.level != null) {
         Scoreboard scoreboard = mc.level.getScoreboard();
         boolean anarchyFound = false;

         for (Objective objective : scoreboard.getObjectives()) {
            String title = objective.getDisplayName().getString();
            if (title.contains(ANARCHY_TITLE_MARKER)) {
               try {
                  String[] parts = title.split(ANARCHY_TITLE_SEPARATOR);
                  if (parts.length > 1) {
                     String digits = parts[1].replaceAll(TITLE_DIGITS_PATTERN, "");
                     if (!digits.isEmpty()) {
                        this.currentAnarchy = Integer.parseInt(digits);
                        anarchyFound = true;
                     }
                  }
               } catch (Exception titleParseFailure) {
               }
               break;
            }
         }

         if (!anarchyFound) {
            this.currentAnarchy = 0;
         }
      }
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive() && event.getPacket() instanceof ClientboundSystemChatPacket packet) {
         String message = packet.content().getString();
         if (message.contains(CONNECT_KICK_MARKER) && message.endsWith(SERVER_FULL_SUFFIX)) {
            BotSessionManager.getInstance().executeInCurrentSessionContext(() -> this.reconnectTimer.setElapsed(RETRY_ELAPSED_MILLIS));
         }
      }
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.updateCurrentAnarchy();
      this.reconnectTimer.reset();
   }

   public AutoReconnect() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
      this.anarchyCommand = new TextSetting(ANARCHY_LABEL, DEFAULT_ANARCHY_COMMAND);
      this.currentAnarchy = 1;
      this.reconnectTimer = new Stopwatch();
      this.addSettings(this.anarchyCommand);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.updateCurrentAnarchy();
      String digits = this.anarchyCommand.getValue().replaceAll(COMMAND_DIGITS_PATTERN, "");
      if (!digits.isEmpty()) {
         int targetAnarchy;
         try {
            targetAnarchy = Integer.parseInt(digits);
         } catch (NumberFormatException commandParseFailure) {
            return;
         }

         if (targetAnarchy != this.currentAnarchy && this.reconnectTimer.hasElapsed(RECONNECT_DELAY_MILLIS, true)) {
            ClientChat.send("Захожу на анархию " + targetAnarchy);
            mc.player.connection.sendCommand("an" + targetAnarchy);
         }

         if (targetAnarchy == this.currentAnarchy) {
            this.reconnectTimer.reset();
         }
      }
   }
}

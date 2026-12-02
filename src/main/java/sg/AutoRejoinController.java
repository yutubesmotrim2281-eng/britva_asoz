package sg;

import britva.client.module.impl.player.AutoLooter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class AutoRejoinController {
   static final long[] RETRY_DELAYS_MS = new long[]{sg.AutoRejoinController.FIRST_DELAY_MS, sg.AutoRejoinController.SECOND_DELAY_MS, sg.AutoRejoinController.THIRD_DELAY_MS, sg.AutoRejoinController.LATER_DELAY_MS};
   public static final int MAX_ATTEMPTS = 12;
   static final long STABLE_CONNECTION_MS = 120000L;
   private static ServerData lastServer;
   private static long connectedSinceMillis;
   private static int attempts;
   private static long nextAttemptMillis;
   private static final long RESET_ATTEMPTS_AFTER_MS = 120000L;
   private static final String SCHEDULE_LOG_CATEGORY = "rejoin";
   private static final long MILLIS_PER_LOG_SECOND = 1000L;
   private static final String CONNECT_LOG_CATEGORY = "rejoin";
   private static final String BAN_RUSSIAN = "забан";
   private static final String BAN_ENGLISH = "banned";
   private static final String KICK_RUSSIAN = "кикнут";
   private static final String KICK_ENGLISH = "kicked";
   private static final String CHECK_RUSSIAN = "проверк";
   private static final String ANOTHER_LOCATION = "another location";
   private static final String CONNECTION_RESET = "connection reset";
   private static final String TIMED_OUT = "timed out";
   private static final String TIMEOUT = "timeout";
   private static final String UNAVAILABLE_RUSSIAN = "недоступен";
   private static final String CONNECTION_REFUSED = "connection refused";
   private static final String SHUTDOWN_RUSSIAN = "выключился";
   private static final String RESTART_RUSSIAN = "перезагруж";
   private static final String SERVER_CLOSED = "server closed";
   private static final String END_OF_STREAM = "end of stream";
   private static final String BROKEN_PIPE = "broken pipe";
   private static final String CONNECTION_LOST = "connection lost";
   private static final String CONNECTION_LOST_RUSSIAN = "соединение потеряно";
   private static final long NO_PENDING_RETRY = -1L;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final long FIRST_DELAY_MS = 20000L;
   private static final long SECOND_DELAY_MS = 60000L;
   private static final long THIRD_DELAY_MS = 120000L;
   private static final long LATER_DELAY_MS = 300000L;

   private static boolean isAutoLooterEnabled() {
      try {
         AutoLooter autoLooter = AutoLooter.INSTANCE.get();
         return autoLooter != null && autoLooter.isEnabled();
      } catch (Throwable error) {
         return false;
      }
   }

   public static void tick() {
      Minecraft minecraft = Minecraft.getInstance();
      long nowMillis = System.currentTimeMillis();
      ServerData server = minecraft.getCurrentServer();
      if (server != null && minecraft.player != null && minecraft.level != null) {
         lastServer = server;
         if (connectedSinceMillis == 0L) {
            connectedSinceMillis = nowMillis;
         }

         if (nowMillis - connectedSinceMillis > RESET_ATTEMPTS_AFTER_MS) {
            attempts = 0;
         }

         nextAttemptMillis = 0L;
      } else {
         connectedSinceMillis = 0L;
         if (minecraft.screen instanceof DisconnectedScreen disconnectedScreen) {
            if (lastServer != null && attempts < 12 && isAutoLooterEnabled()) {
               String reason = disconnectedScreen.britvaReason().getString();
               if (isRetryableDisconnect(reason)) {
                  if (nextAttemptMillis == 0L) {
                     nextAttemptMillis = nowMillis + retryDelayMillis(attempts);
                     sg.ClientTraceLog.log(
                        SCHEDULE_LOG_CATEGORY, "обрыв («" + reason + "») — перезаход через " + retryDelayMillis(attempts) / MILLIS_PER_LOG_SECOND + " с, попытка " + (attempts + 1) + "/12"
                     );
                  } else if (nowMillis >= nextAttemptMillis) {
                     attempts++;
                     nextAttemptMillis = 0L;
                     sg.ClientTraceLog.log(CONNECT_LOG_CATEGORY, "перезахожу на " + lastServer.ip + " (попытка " + attempts + ")");
                     ConnectScreen.startConnecting(
                        new JoinMultiplayerScreen(new TitleScreen()), minecraft, ServerAddress.parseString(lastServer.ip), lastServer, false, null
                     );
                  }
               }
            }
         } else {
            nextAttemptMillis = 0L;
         }
      }
   }

   public static boolean isRetryableDisconnect(String reason) {
      if (reason == null) {
         return false;
      }

      String normalizedReason = reason.toLowerCase(Locale.ROOT);
      return !normalizedReason.contains(BAN_RUSSIAN)
            && !normalizedReason.contains(BAN_ENGLISH)
            && !normalizedReason.contains(KICK_RUSSIAN)
            && !normalizedReason.contains(KICK_ENGLISH)
            && !normalizedReason.contains(CHECK_RUSSIAN)
            && !normalizedReason.contains(ANOTHER_LOCATION)
         ? normalizedReason.contains(CONNECTION_RESET)
            || normalizedReason.contains(TIMED_OUT)
            || normalizedReason.contains(TIMEOUT)
            || normalizedReason.contains(UNAVAILABLE_RUSSIAN)
            || normalizedReason.contains(CONNECTION_REFUSED)
            || normalizedReason.contains(SHUTDOWN_RUSSIAN)
            || normalizedReason.contains(RESTART_RUSSIAN)
            || normalizedReason.contains(SERVER_CLOSED)
            || normalizedReason.contains(END_OF_STREAM)
            || normalizedReason.contains(BROKEN_PIPE)
            || normalizedReason.contains(CONNECTION_LOST)
            || normalizedReason.contains(CONNECTION_LOST_RUSSIAN)
         : false;
   }

   private AutoRejoinController() {
   }

   public static long retryDelayMillis(int attempt) {
      return RETRY_DELAYS_MS[Math.min(Math.max(attempt, 0), RETRY_DELAYS_MS.length - 1)];
   }

   public static int getNextAttemptNumber() {
      return attempts + 1;
   }

   public static long secondsUntilRetry() {
      return nextAttemptMillis == 0L ? NO_PENDING_RETRY : Math.max(0L, (nextAttemptMillis - System.currentTimeMillis()) / MILLIS_PER_SECOND);
   }
}

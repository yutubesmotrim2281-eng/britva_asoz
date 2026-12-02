package sg;

import britva.client.bot.BotSessionManager;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class BotDebugLog {
   private static volatile boolean enabled = false;
   public static final float еД = 55.0F;
   private static final Map<Object, Map<String, String>> lastMessagesByScope = new WeakHashMap<>();
   private static final Map<Object, Map<String, Long>> lastLogTimesByScope = new WeakHashMap<>();
   private static final String DEBUG_TAG = "debug";
   private static final String ENABLED_MESSAGE = "подробная отладка ВКЛЮЧЕНА";
   private static final String DISABLED_MESSAGE = "подробная отладка выключена";

   public static void logChanged(String tag, String key, String message) {
      if (enabled) {
         Object scope = currentScope();
         synchronized (lastMessagesByScope) {
            Map<String, String> lastMessages = lastMessagesByScope.computeIfAbsent(scope, scopeKey -> new HashMap<>());
            if (message.equals(lastMessages.get(key))) {
               return;
            }

            lastMessages.put(key, message);
         }

         sg.ClientTraceLog.log(tag, message);
      }
   }

   public static void log(String tag, String message) {
      if (enabled) {
         sg.ClientTraceLog.log(tag, message);
      }
   }

   public static void setEnabled(boolean newEnabled) {
      enabled = newEnabled;
      sg.ClientTraceLog.log(DEBUG_TAG, newEnabled ? ENABLED_MESSAGE : DISABLED_MESSAGE);
   }

   private BotDebugLog() {
   }

   public static boolean isEnabled() {
      return enabled;
   }

   private static Object currentScope() {
      try {
         return BotSessionManager.getInstance().getCurrentOwnerKey();
      } catch (Throwable scopeLookupFailure) {
         return sg.BotDebugLog.class;
      }
   }

   public static void logThrottled(String tag, String key, long intervalMillis, String message) {
      if (enabled) {
         Object scope = currentScope();
         long nowMillis = System.currentTimeMillis();
         synchronized (lastLogTimesByScope) {
            Map<String, Long> lastLogTimes = lastLogTimesByScope.computeIfAbsent(scope, scopeKey -> new HashMap<>());
            Long previousLogMillis = lastLogTimes.get(key);
            if (previousLogMillis != null && nowMillis - previousLogMillis < intervalMillis) {
               return;
            }

            lastLogTimes.put(key, nowMillis);
         }

         sg.ClientTraceLog.log(tag, message);
      }
   }
}

package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;

public final class FunTimeApiKeyPool {
   private static final String[] BUILT_IN_KEYS = new String[]{
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_1,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_2,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_3,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_4,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_5,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_6,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_7,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_8,
      sg.FunTimeApiKeyPool.BUILT_IN_KEY_9
   };
   private static final long Й_ = 1000L;
   private static final long Йм = 60000L;
   private static final long ЙШ = 21600000L;
   private static final Map<String, sg.FunTimeApiKeyPool.State> cooldowns = new ConcurrentHashMap<>();
   private static int startingOffset = -1;
   private static final long INITIAL_EARLIEST_COOLDOWN = Long.MAX_VALUE;
   private static final long RETRY_AFTER_SECONDS_TO_MILLIS = 1000L;
   private static final long RETRY_AFTER_BACKOFF_MILLIS = 1000L;
   private static final long INITIAL_BACKOFF_MILLIS = 1000L;
   private static final long MAX_BACKOFF_MILLIS = 60000L;
   private static final long BACKOFF_MULTIPLIER = 2L;
   private static final long UNAUTHORIZED_COOLDOWN_MILLIS = 21600000L;
   private static final long UNAUTHORIZED_BACKOFF_MILLIS = 60000L;
   private static final String BUILT_IN_KEY_1 = "9584fa9.18b6c3abe64bf368f0663ab2b73c6897";
   private static final String BUILT_IN_KEY_2 = "de15acc.5a21a837721b34e15abff6b20f612978";
   private static final String BUILT_IN_KEY_3 = "5bdd7c1.84c98029836efb1b73e2dd703e6ba41e";
   private static final String BUILT_IN_KEY_4 = "00368c6.1f106e026ba9048a6c55e0b64cd4fa7c";
   private static final String BUILT_IN_KEY_5 = "db25a1a.075e76b7110cbb3d72114939eab544ef";
   private static final String BUILT_IN_KEY_6 = "02c5524.b1c4e70157ccd57ca88dada930cc40ec";
   private static final String BUILT_IN_KEY_7 = "3e76e97.f4a0f1400206e90dcccf389a1f4eff3c";
   private static final String BUILT_IN_KEY_8 = "66949a1.716f5b043054e2069367fed912ad31d8";
   private static final String BUILT_IN_KEY_9 = "d5107af.fdd94538e64a301b70d8e7f6b1b72142";

   private static String[] builtInKeys() {
      return BUILT_IN_KEYS;
   }

   private static boolean isAvailable(String key, long nowMillis) {
      if (key != null && !key.isBlank()) {
         sg.FunTimeApiKeyPool.State cooldown = cooldowns.get(key);
         return cooldown == null || cooldown.until() <= nowMillis;
      } else {
         return false;
      }
   }

   private static long cooldownUntil(String key) {
      sg.FunTimeApiKeyPool.State cooldown = cooldowns.get(key);
      return cooldown == null ? 0L : cooldown.until();
   }

   private static int startingOffset() {
      if (startingOffset >= 0) {
         return startingOffset;
      }

      int nicknameHash = 0;

      try {
         nicknameHash = Minecraft.getInstance().getUser().getName().hashCode();
      } catch (Throwable var2) {
      }

      startingOffset = BUILT_IN_KEYS.length == 0 ? 0 : Math.floorMod(nicknameHash, BUILT_IN_KEYS.length);
      return startingOffset;
   }

   public static void clearCooldown(String key) {
      if (key != null && !key.isBlank()) {
         cooldowns.remove(key);
      }
   }

   public static String earliestCooldownKey() {
      String earliestKey = null;
      long earliestUntilMillis = INITIAL_EARLIEST_COOLDOWN;
      String configuredKey = sg.FunTimeApiConfigStore.getInstance().getToken();
      if (configuredKey != null && !configuredKey.isBlank()) {
         earliestKey = configuredKey.trim();
         earliestUntilMillis = cooldownUntil(earliestKey);
      }

      for (String builtInKey : builtInKeys()) {
         if (builtInKey != null && !builtInKey.isBlank()) {
            long untilMillis = cooldownUntil(builtInKey);
            if (untilMillis < earliestUntilMillis) {
               earliestKey = builtInKey;
               earliestUntilMillis = untilMillis;
            }
         }
      }

      return earliestKey;
   }

   public static void quarantineUnauthorizedKey(String key) {
      if (key != null && !key.isBlank()) {
         cooldowns.put(key, new sg.FunTimeApiKeyPool.State(System.currentTimeMillis() + UNAUTHORIZED_COOLDOWN_MILLIS, UNAUTHORIZED_BACKOFF_MILLIS));
      }
   }

   public static boolean hasAnyKey() {
      return sg.FunTimeApiConfigStore.getInstance().hasToken() || builtInKeys().length > 0;
   }

   public static boolean hasBuiltInKeys() {
      return builtInKeys().length > 0;
   }

   private FunTimeApiKeyPool() {
   }

   public static List<String> availableKeys() {
      long nowMillis = System.currentTimeMillis();
      List<String> available = new ArrayList<>();
      String configuredKey = sg.FunTimeApiConfigStore.getInstance().getToken();
      if (configuredKey != null && !configuredKey.isBlank() && isAvailable(configuredKey.trim(), nowMillis)) {
         available.add(configuredKey.trim());
      }

      String[] keys = builtInKeys();
      int offset = startingOffset();

      for (int index = 0; index < keys.length; index++) {
         String key = keys[(offset + index)
            % keys.length];
         if (isAvailable(key, nowMillis)) {
            available.add(key);
         }
      }

      return available;
   }

   public static void applyRetryDelay(String key, int retryAfterSeconds) {
      if (key != null && !key.isBlank()) {
         long nowMillis = System.currentTimeMillis();
         if (retryAfterSeconds > 0) {
            cooldowns.put(key, new sg.FunTimeApiKeyPool.State(nowMillis + retryAfterSeconds * RETRY_AFTER_SECONDS_TO_MILLIS, RETRY_AFTER_BACKOFF_MILLIS));
         } else {
            sg.FunTimeApiKeyPool.State previousCooldown = cooldowns.get(key);
            long delayMillis = previousCooldown == null
               ? INITIAL_BACKOFF_MILLIS
               : Math.min(MAX_BACKOFF_MILLIS, previousCooldown.step() * BACKOFF_MULTIPLIER);
            cooldowns.put(key, new sg.FunTimeApiKeyPool.State(nowMillis + delayMillis, delayMillis));
         }
      }
   }

   private record State(long until, long step) {
   }
}

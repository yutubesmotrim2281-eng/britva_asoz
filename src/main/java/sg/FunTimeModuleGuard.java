package sg;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.module.api.Module;
import britva.client.util.world.ClientWorldUtils;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;

public final class FunTimeModuleGuard {
   private static final long ЙП = 3000L;
   private static final int жщ = 2;
   private static final Map<Object, long[]> stateByScope = new WeakHashMap<>();
   private static final long CHECK_INTERVAL_MS = 3000L;
   private static final long FAILURES_BEFORE_DISABLE = 2L;
   private static final String LOG_TAG = "guard";

   private FunTimeModuleGuard() {
   }

   public static boolean check(Module module, String displayName) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         Object scope = BotSessionManager.getInstance().getCurrentOwnerKey();
         long[] state = stateByScope.computeIfAbsent(scope, scopeKey -> new long[2]);
         long nowMillis = System.currentTimeMillis();
         if (nowMillis - state[0] < CHECK_INTERVAL_MS) {
            return true;
         }

         state[0] = nowMillis;
         if (ClientWorldUtils.isFunTimeServer()) {
            state[1] = 0L;
            return true;
         }

         if (++state[1] < FAILURES_BEFORE_DISABLE) {
            return true;
         }

         state[1] = 0L;
         ClientChat.send("§c[" + displayName + "] работает только на FunTime — выключаю");
         sg.ClientTraceLog.log(LOG_TAG, displayName + ": сервер не FunTime, снимаю модуль с аккаунта");
         BotSessionManager.getInstance().setCurrentSessionModuleEnabled(module, false);
         return false;
      } else {
         return true;
      }
   }
}

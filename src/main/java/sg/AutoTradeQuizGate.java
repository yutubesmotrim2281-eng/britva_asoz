package sg;

import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.module.api.Module;
import britva.client.screen.guard.AbNoticeScreen;
import britva.client.screen.guard.AbQuizScreen;
import net.minecraft.client.Minecraft;

public final class AutoTradeQuizGate {
   private static final long н4 = 300000L;
   private static boolean passed;
   private static long blockedUntilMillis;
   private static final long WRONG_ANSWER_COOLDOWN_MS = 300000L;
   private static final long SECOND_ROUNDING_OFFSET_MS = 999L;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final long SECONDS_PER_MINUTE = 60L;
   private static final String SECONDS_FORMAT = "%02d";
   private static final long SECONDS_MODULUS = 60L;

   public static long getCooldownMillis() {
      return Math.max(0L, blockedUntilMillis - System.currentTimeMillis());
   }

   public static boolean checkModuleAccess(Module module) {
      if (passed) {
         return true;
      }

      BotSessionManager.getInstance().revokeCurrentModule(module);
      if (module.isEnabled()) {
         module.setEnabled(false);
      }

      if (isBlocked()) {
         ClientChat.send("§cОтвет был неверный. " + module.getName() + " и остальные функции этой связки закрыты ещё " + formatCooldown());
         return false;
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (!(minecraft.screen instanceof AbNoticeScreen) && !(minecraft.screen instanceof AbQuizScreen)) {
         minecraft.setScreen(new AbNoticeScreen());
      }

      return false;
   }

   public static String formatCooldown() {
      long remainingMillis = getCooldownMillis();
      long remainingSeconds = (remainingMillis + SECOND_ROUNDING_OFFSET_MS) / MILLIS_PER_SECOND;
      return remainingSeconds / SECONDS_PER_MINUTE + ":" + String.format(SECONDS_FORMAT, remainingSeconds % SECONDS_MODULUS);
   }

   public static boolean isBlocked() {
      return System.currentTimeMillis() < blockedUntilMillis;
   }

   public static void onWrongAnswer() {
      passed = false;
      blockedUntilMillis = System.currentTimeMillis() + WRONG_ANSWER_COOLDOWN_MS;
   }

   public static boolean hasPassed() {
      return passed;
   }

   public static void onQuizPassed() {
      passed = true;
      blockedUntilMillis = 0L;
   }

   private AutoTradeQuizGate() {
   }
}

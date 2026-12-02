package baritone.api.utils;

import baritone.api.BaritoneAPI;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import java.util.Arrays;
import java.util.Calendar;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public interface Helper {
   Helper HELPER = new Helper() {};
   @Deprecated
   Minecraft mc = Minecraft.getInstance();
   GuiMessageTag MESSAGE_TAG = new GuiMessageTag(16733695, null, Component.literal("Baritone message."), "Baritone");

   default void logDirect(String arg0_m372e261ee70b3493) {
      this.logDirect(arg0_m372e261ee70b3493, BaritoneAPI.getSettings().logAsToast.value);
   }

   default void logToast(String arg0_m74e415a194b81578, String arg1_m74e415a194b81578) {
      this.logToast(Component.literal(arg0_m74e415a194b81578), Component.literal(arg1_m74e415a194b81578));
   }

   default void logNotification(String arg0_m535f22ad439eade9) {
      this.logNotification(arg0_m535f22ad439eade9, false);
   }

   default void logDirect(String arg0_mc2df32ae4e488d46, ChatFormatting arg1_mc2df32ae4e488d46) {
      this.logDirect(arg0_mc2df32ae4e488d46, arg1_mc2df32ae4e488d46, BaritoneAPI.getSettings().logAsToast.value);
   }

   default void logNotificationDirect(String arg0_m7005a55adc1f5e18) {
      this.logNotificationDirect(arg0_m7005a55adc1f5e18, false);
   }

   default void logDebug(String arg0_mea1d8296a4e6ce9b) {
      if (BaritoneAPI.getSettings().chatDebug.value) {
         this.logDirect(arg0_mea1d8296a4e6ce9b, false);
      }
   }

   default BotSession logOwner() {
      return BotSessionManager.getInstance().getCurrentOwnerKey() instanceof BotSession local2_2_me33b336a9b3e790a ? local2_2_me33b336a9b3e790a : null;
   }

   static Component getPrefix() {
      Calendar local0_0_m23093b1f43186f0b = Calendar.getInstance();
      boolean local1_3_m23093b1f43186f0b = local0_0_m23093b1f43186f0b.get(2) == 3 && local0_0_m23093b1f43186f0b.get(5) <= 3;
      MutableComponent local2_7_m23093b1f43186f0b = Component.literal(
         local1_3_m23093b1f43186f0b ? "Baritoe" : (BaritoneAPI.getSettings().shortBaritonePrefix.value ? "B" : "Baritone")
      );
      local2_7_m23093b1f43186f0b.setStyle(local2_7_m23093b1f43186f0b.getStyle().withColor(ChatFormatting.LIGHT_PURPLE));
      MutableComponent local3_8_m23093b1f43186f0b = Component.literal("");
      local3_8_m23093b1f43186f0b.setStyle(local2_7_m23093b1f43186f0b.getStyle().withColor(ChatFormatting.DARK_PURPLE));
      local3_8_m23093b1f43186f0b.append("[");
      local3_8_m23093b1f43186f0b.append(local2_7_m23093b1f43186f0b);
      local3_8_m23093b1f43186f0b.append("]");
      return local3_8_m23093b1f43186f0b;
   }

   default void logDirect(Component... arg0_m48b7a3450c1b03e3) {
      this.logDirect(BaritoneAPI.getSettings().logAsToast.value, arg0_m48b7a3450c1b03e3);
   }

   default void logToast(String arg0_m23a17a3c3d65db54) {
      this.logToast(getPrefix(), Component.literal(arg0_m23a17a3c3d65db54));
   }

   default void logToast(Component arg0_m21297d2287861bbf, Component arg1_m21297d2287861bbf) {
      Minecraft.getInstance().execute(() -> BaritoneAPI.getSettings().toaster.value.accept(arg0_m21297d2287861bbf, arg1_m21297d2287861bbf));
   }

   default void logNotificationDirect(String arg0_mbced0e0c104d0b70, boolean arg1_mbced0e0c104d0b70) {
      Minecraft.getInstance().execute(() -> BaritoneAPI.getSettings().notifier.value.accept(arg0_mbced0e0c104d0b70, arg1_mbced0e0c104d0b70));
   }

   default void logNotification(String arg0_m3ae240a432990bf7, boolean arg1_m3ae240a432990bf7) {
      if (BaritoneAPI.getSettings().desktopNotifications.value) {
         this.logNotificationDirect(arg0_m3ae240a432990bf7, arg1_m3ae240a432990bf7);
      }
   }

   default void logDirect(boolean arg0_mcd164156dd776416, Component... arg1_mcd164156dd776416) {
      MutableComponent local3_1_mcd164156dd776416 = Component.literal("");
      if (!arg0_mcd164156dd776416 && !BaritoneAPI.getSettings().useMessageTag.value) {
         local3_1_mcd164156dd776416.append(getPrefix());
         local3_1_mcd164156dd776416.append(Component.literal(" "));
      }

      Arrays.asList(arg1_mcd164156dd776416).forEach(local3_1_mcd164156dd776416::append);
      if (arg0_mcd164156dd776416) {
         this.logToast(getPrefix(), local3_1_mcd164156dd776416);
      } else {
         BotSession local4_4_mcd164156dd776416 = this.logOwner();
         Minecraft.getInstance().execute(() -> {
            if (local4_4_mcd164156dd776416 != null) {
               BotSessionManager.getInstance().runInSessionContext(local4_4_mcd164156dd776416, () -> BaritoneAPI.getSettings().logger.value.accept(local3_1_mcd164156dd776416));
            } else {
               BaritoneAPI.getSettings().logger.value.accept(local3_1_mcd164156dd776416);
            }
         });
      }
   }

   default void logDirect(String arg0_mf8a2bd7cd26cf0dd, ChatFormatting arg1_mf8a2bd7cd26cf0dd, boolean arg2_mf8a2bd7cd26cf0dd) {
      Stream.of(arg0_mf8a2bd7cd26cf0dd.split("\n")).forEach(arg2_m341cfc2485d575f3 -> {
         MutableComponent local4_1_m341cfc2485d575f3 = Component.literal(arg2_m341cfc2485d575f3.replace("\t", "    "));
         local4_1_m341cfc2485d575f3.setStyle(local4_1_m341cfc2485d575f3.getStyle().withColor(arg1_mf8a2bd7cd26cf0dd));
         this.logDirect(arg2_mf8a2bd7cd26cf0dd, local4_1_m341cfc2485d575f3);
      });
   }

   default void logDirect(String arg0_mb4e2e7a6bc5aeb33, boolean arg1_mb4e2e7a6bc5aeb33) {
      this.logDirect(arg0_mb4e2e7a6bc5aeb33, ChatFormatting.GRAY, arg1_mb4e2e7a6bc5aeb33);
   }

   default void logUnhandledException(Throwable arg0_me0967e2da0b61bad) {
      HELPER.logDirect(
         "An unhandled exception occurred. The error is in your game's log, please report this at https://github.com/cabaletta/baritone/issues",
         ChatFormatting.RED
      );
      arg0_me0967e2da0b61bad.printStackTrace();
   }
}

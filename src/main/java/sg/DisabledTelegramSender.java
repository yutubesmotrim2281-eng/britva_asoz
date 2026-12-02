package sg;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;

public class DisabledTelegramSender {
   public static sg.TelegramConfig Ь;
   public static String clientId;
   public static String botToken;
   private static final int 诶Д = 5000;
   private static final ExecutorService 西 = null;
   public static final List<String> DECORATION_OPTIONS = null;
   static Random decorationRandom;
   private static final String ЬЮШ = "\\|\\|";
   private static final String ЬЮд = "||";
   private static final String MARKDOWN_ESCAPE_PATTERN = "([_*\\[\\]()~`>#+\\-=|{}.!\\\\])";
   private static final String MARKDOWN_ESCAPE_REPLACEMENT = "\\\\$1";
   private static final String ЬЛБ = "&parse_mode=MarkdownV2";
   private static final String ЬЛ2 = "GET";
   private static final String ЬЛ西 = "[TG] таймаут 5с, обрываю отправку";
   private static final String ЬЛЙ = "POST";
   private static final String ЬЛн = "Content-Type";
   private static final String ЬЛк = "--";
   private static final String ЬЛр = "\r\n";
   private static final String ЬЛй = "Content-Disposition: form-data; name=\"chat_id\"";
   private static final String ЬЛв = "\r\n";
   private static final String ЬЛФ = "\r\n";
   private static final String ЬЛш = "\r\n";
   private static final String ЬЛж = "--";
   private static final String ЬЛI = "\r\n";
   private static final String ЬЛК = "Content-Disposition: form-data; name=\"caption\"";
   private static final String ЬЛ4 = "\r\n";
   private static final String ЬЛц = "\r\n";
   private static final String ЬЛа = " Скриншот из игры";
   private static final String ЬЛо = "\r\n";
   private static final String ЬЛе = "--";
   private static final String ЬЛи = "\r\n";
   private static final String ЬЛ诶 = "Content-Disposition: form-data; name=\"photo\"; filename=\"";
   private static final String ЬЛ6 = "\"";
   private static final String ЬЛг = "\r\n";
   private static final String ЬЛл = "Content-Type: image/png";
   private static final String ЬЛХ = "\r\n";
   private static final String ЬЛЦ = "\r\n";
   private static final String ЬЛъ = "\r\n";
   private static final String ЬЛя = "--";
   private static final String ЬЛЭ = "--";
   private static final String ЬЛД = "\r\n";
   private static final String ЬЛ弟 = "Временный файл скриншота удален";
   private static final String ЬЛт = "/assets/britva/emoj.txt";
   private static final String FALLBACK_DECORATION = "❓";
   private static final String THREAD_NAME = "tg-sender";

   public static void method_c3152476c2(String var0) {
   }

   public static void onInventorySummary(String var0) {
   }

   public static void method_86c70dd314() {
   }

   public static String getRandomDecoration() {
      return DECORATION_OPTIONS.isEmpty() ? FALLBACK_DECORATION : DECORATION_OPTIONS.get(decorationRandom.nextInt(DECORATION_OPTIONS.size()));
   }

   public static void onProfileNotification(String var0, String var1) {
   }

   private static void method_9b4eef67fb(String var0) {
   }

   public static void onFullInventoryNotification(String var0) {
   }

   private static void ш(String var0, boolean var1) throws IOException {
   }

   private static void method_f2de5bccb4(HttpURLConnection var0) {
   }

   private static String escapeMarkdownV2(String markdownText) {
      return markdownText.replaceAll(MARKDOWN_ESCAPE_PATTERN, MARKDOWN_ESCAPE_REPLACEMENT);
   }
}

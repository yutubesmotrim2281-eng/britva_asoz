package sg;

import britva.client.bot.BotSessionManager;
import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class AnarchyServerNames {
   private static final List<String> knownServers = new ArrayList<>();
   private static final String NORMALIZE_SPLIT_SEPARATOR = ",";
   private static final String NORMALIZE_JOIN_SEPARATOR = ",";
   private static final String ALL_INPUT = "all";
   private static final String ALL_NORMALIZED = "all";
   private static final String SERVER_NUMBER_REGEX = "\\d+";
   private static final String RUSSIAN_ANARCHY_REGEX = "анархия\\s*\\d+";
   private static final String STRIP_SERVER_NON_DIGITS_REGEX = "\\D";
   private static final String TRUNCATE_SPLIT_SEPARATOR = ",";
   private static final String TRUNCATE_JOIN_SEPARATOR = ",";
   private static final String ALL_DISPLAY_KEY = "all";
   private static final String ALL_DISPLAY_TEXT = "все серверы";
   private static final String DISPLAY_ANARCHY_CHECK = "anarchy";
   private static final String DISPLAY_ANARCHY_STRIP = "anarchy";
   private static final String EMPTY_ANARCHY_DISPLAY_TEXT = "Анархия";
   private static final String TWO_DIGIT_ANARCHY_CHECK = "anarchy";
   private static final String TWO_DIGIT_ANARCHY_STRIP = "anarchy";
   private static final String STRIP_API_NON_DIGITS_REGEX = "\\D";

   public static String currentServer() {
      try {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level == null) {
            return "";
         }

         String anarchyNumber = BotSessionManager.getInstance().getCachedAnarchy(minecraft.level);
         return anarchyNumber != null && !anarchyNumber.isEmpty() ? "anarchy" + anarchyNumber : "";
      } catch (Throwable error) {
         return "";
      }
   }

   public static void acceptServerList(JsonElement response) {
      if (response != null && response.isJsonArray()) {
         List<String> servers = new ArrayList<>();

         for (JsonElement server : response.getAsJsonArray()) {
            if (server.isJsonPrimitive()) {
               servers.add(server.getAsString());
            }
         }

         if (!servers.isEmpty()) {
            knownServers.clear();
            knownServers.addAll(servers);
         }
      }
   }

   public static List<String> knownServers() {
      return List.copyOf(knownServers);
   }

   public static boolean isTwoDigitAnarchy(String server) {
      if (server == null) {
         return false;
      }

      String normalizedServer = server.toLowerCase(Locale.ROOT);
      if (!normalizedServer.startsWith(TWO_DIGIT_ANARCHY_CHECK)) {
         return false;
      }

      String number = normalizedServer.substring(TWO_DIGIT_ANARCHY_STRIP.length());
      return number.length() == 2 && number.chars().allMatch(Character::isDigit);
   }

   public static String apiShortName(String server) {
      if (server == null) {
         return "";
      }

      String digits = server.toLowerCase(Locale.ROOT).replaceAll(STRIP_API_NON_DIGITS_REGEX, "");
      return digits.isEmpty() ? "" : "an" + digits;
   }

   public static String displayName(String server) {
      if (server != null && !server.isBlank()) {
         String normalizedServer = server.toLowerCase(Locale.ROOT);
         if (normalizedServer.equals(ALL_DISPLAY_KEY)) {
            return ALL_DISPLAY_TEXT;
         }

         if (!normalizedServer.startsWith(DISPLAY_ANARCHY_CHECK)) {
            return server;
         }

         String number = normalizedServer.substring(DISPLAY_ANARCHY_STRIP.length());
         return number.isEmpty() ? EMPTY_ANARCHY_DISPLAY_TEXT : "Анархия " + number;
      } else {
         return "";
      }
   }

   private static String normalizeServer(String server) {
      if (server.isEmpty()) {
         return "";
      } else {
         String normalizedServer = server.toLowerCase(Locale.ROOT);
         if (normalizedServer.equals(ALL_INPUT)) {
            return ALL_NORMALIZED;
         } else if (normalizedServer.matches(SERVER_NUMBER_REGEX)) {
            return "anarchy" + normalizedServer;
         } else {
            return normalizedServer.matches(RUSSIAN_ANARCHY_REGEX) ? "anarchy" + normalizedServer.replaceAll(STRIP_SERVER_NON_DIGITS_REGEX, "") : normalizedServer;
         }
      }
   }

   private AnarchyServerNames() {
   }

   public static String limitServerList(String servers) {
      if (servers != null && !servers.isBlank()) {
         String[] serverNames = servers.split(TRUNCATE_SPLIT_SEPARATOR);
         if (serverNames.length <= 30) {
            return servers;
         }

         StringBuilder limited = new StringBuilder();

         for (int index = 0; index < 30; index++) {
            if (index > 0) {
               limited.append(TRUNCATE_JOIN_SEPARATOR);
            }

            limited.append(serverNames[index]);
         }

         return limited.toString();
      } else {
         return "";
      }
   }

   public static String normalizeServerList(String servers) {
      if (servers != null && !servers.isBlank()) {
         StringBuilder normalized = new StringBuilder();

         for (String server : servers.split(NORMALIZE_SPLIT_SEPARATOR)) {
            String normalizedServer = normalizeServer(server.trim());
            if (!normalizedServer.isEmpty()) {
               if (normalized.length() > 0) {
                  normalized.append(NORMALIZE_JOIN_SEPARATOR);
               }

               normalized.append(normalizedServer);
            }
         }

         return normalized.toString();
      } else {
         return "";
      }
   }
}

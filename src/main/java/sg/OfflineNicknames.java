package sg;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class OfflineNicknames {
   public static boolean addIfAbsent(String nickname) {
      String trimmedNickname = nickname == null ? "" : nickname.trim();
      if (isValid(trimmedNickname)
         && !list().stream().anyMatch(storedNickname -> storedNickname.equalsIgnoreCase(trimmedNickname))) {
         sg.OfflineNicknameStore.getInstance().add(trimmedNickname);
         return true;
      } else {
         return false;
      }
   }

   public static int count() {
      return list().size();
   }

   public static String generateUnused() {
      List<String> existingNicknames = list();
      return sg.NicknameGenerator.generate(
         candidateNickname -> existingNicknames.stream()
            .noneMatch(storedNickname -> storedNickname.equalsIgnoreCase(candidateNickname))
      );
   }

   public static List<String> list() {
      List<String> nicknames = new ArrayList<>();

      for (sg.OfflineNicknameEntry entry : sg.OfflineNicknameStore.getInstance().getEntries()) {
         if (entry != null && entry.nickname != null && !entry.nickname.isBlank()) {
            nicknames.add(entry.nickname);
         }
      }

      return List.copyOf(nicknames);
   }

   public static String normalize(String nickname) {
      return nickname.trim().toLowerCase(Locale.ROOT);
   }

   public static boolean isCurrent(String nickname) {
      return nickname != null && nickname.equals(getCurrent());
   }

   public static boolean isValid(String nickname) {
      if (nickname != null && nickname.length() >= 3 && nickname.length() <= 16) {
         for (int characterIndex = 0; characterIndex < nickname.length(); characterIndex++) {
            char character = nickname.charAt(characterIndex);
            if (!Character.isLetterOrDigit(character) && character != '_') {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void remove(String nickname) {
      if (nickname != null) {
         sg.OfflineNicknameStore.getInstance().remove(nickname);
      }
   }

   public static String getCurrent() {
      Minecraft minecraft = Minecraft.getInstance();
      return minecraft.getUser() == null ? "" : minecraft.getUser().getName();
   }

   private OfflineNicknames() {
   }

   public static void select(String nickname) {
      if (isValid(nickname)) {
         sg.OfflineNicknameStore.getInstance().select(nickname);
      }
   }

   public static void reset() {
      sg.OfflineNicknameStore.getInstance().reset();
   }
}

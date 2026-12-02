package sg;

import britva.client.render.ColorUtils;
import java.util.Locale;

public enum ServerEventKind {
   AIRDROP("Аирдроп", "airdrop.png", ColorUtils.rgb(34, 197, 94), "airdrop", "air_drop"),
   ALTAR("Алтарь нежити", "altar.png", ColorUtils.rgb(132, 204, 22), "altarundead", "altar_undead", "altar"),
   KILLER_BEACON("Маяк-убийца", "myst_beacon.png", ColorUtils.rgb(244, 63, 94), "beacon"),
   GEYSER("Гейзер", "geyser.png", ColorUtils.rgb(56, 189, 248), "geyser"),
   HELL("Адская резня", "hellm.png", ColorUtils.rgb(185, 28, 28), "hellm", "hell"),
   METEOR("Метеоритный дождь", "meteor.png", ColorUtils.rgb(249, 115, 22), "meteor_rain", "meteor"),
   BEACON("Загадочный маяк", "beacon.png", ColorUtils.rgb(139, 92, 246), "myst_beacon", "mystbeacon"),
   VOLCANO("Вулкан", "volcano.png", ColorUtils.rgb(239, 68, 68), "vulkan", "volcano"),
   DEATH_CHEST("Сундук смерти", "deathchest.png", ColorUtils.rgb(148, 163, 184), "deathchest", "death_chest"),
   MYSTIC("Мистический сундук", "myst.png", ColorUtils.rgb(217, 70, 239), "mystic", "myst_chest", "mystchest"),
   VOTE("Голосование", "", ColorUtils.rgb(59, 130, 246), "vote", "voting");

   private final String displayName;
   private final String iconFilename;
   private final int color;
   private final String[] aliases;

   ServerEventKind(String displayName, String iconFilename, int color, String... aliases) {
      this.displayName = displayName;
      this.iconFilename = iconFilename;
      this.color = color;
      this.aliases = aliases;
   }

   public String getPrimaryAlias() {
      return this.aliases[0];
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getIconFilename() {
      return this.iconFilename;
   }

   public int getColor() {
      return this.color;
   }

   public String getVoteGlyph() {
      return this == VOTE ? "w" : "";
   }

   public static sg.ServerEventKind parse(String input) {
      if (input != null && !input.isBlank()) {
         String normalized = normalizeAlias(input);

         for (sg.ServerEventKind candidate : values()) {
            for (String alias : candidate.aliases) {
               if (normalizeAlias(alias).equals(normalized)) {
                  return candidate;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static boolean isKnown(String input) {
      return parse(input) != null;
   }

   private static String normalizeAlias(String input) {
      return input.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "").replace(" ", "");
   }
}

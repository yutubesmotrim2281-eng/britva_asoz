package sg;

import britva.client.render.ColorUtils;
import java.util.Locale;

public enum ServerEventLootTier {
   COMMON("Обычный", 1, ColorUtils.rgb(156, 163, 175), "обычный", "common", "normal", "default"),
   SOLID("Солидный", 2, ColorUtils.rgb(34, 197, 94), "солидный", "solid", "good"),
   RICH("Богатый", 3, ColorUtils.rgb(59, 130, 246), "богатый", "rich"),
   ELITE("Элитный", 4, ColorUtils.rgb(168, 85, 247), "элитный", "elite", "epic"),
   LEGENDARY("Легендарный", 5, ColorUtils.rgb(249, 115, 22), "легендарный", "legendary", "myth", "mythic");

   public static final int MAX_LEVEL = 5;
   private final String displayName;
   private final int level;
   private final int color;
   private final String[] aliases;

   ServerEventLootTier(String displayName, int level, int color, String... aliases) {
      this.displayName = displayName;
      this.level = level;
      this.color = color;
      this.aliases = aliases;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getPrimaryAlias() {
      return this.aliases[0];
   }

   public int getLevel() {
      return this.level;
   }

   public int getColor() {
      return this.color;
   }

   public static sg.ServerEventLootTier parse(String input) {
      if (input != null && !input.isBlank()) {
         String normalized = normalizeAlias(input);

         for (sg.ServerEventLootTier candidate : values()) {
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

   private static String normalizeAlias(String input) {
      return input.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "").replace(" ", "");
   }
}

package net.minecraft.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Locale;

public record ColorRGBA(int rgba) {
   private static final String CUSTOM_COLOR_PREFIX = "#";
   public static final Codec<ColorRGBA> CODEC = Codec.STRING.comapFlatMap(arg0_m9cbe3098acc9ffec -> {
      if (!arg0_m9cbe3098acc9ffec.startsWith("#")) {
         return DataResult.error(() -> "Not a color code: " + arg0_m9cbe3098acc9ffec);
      }

      try {
         int local1_2_m9cbe3098acc9ffec = (int)Long.parseLong(arg0_m9cbe3098acc9ffec.substring(1), 16);
         return DataResult.success(new ColorRGBA(local1_2_m9cbe3098acc9ffec));
      } catch (NumberFormatException local1_5_m9cbe3098acc9ffec) {
         return DataResult.error(() -> "Exception parsing color code: " + local1_5_m9cbe3098acc9ffec.getMessage());
      }
   }, ColorRGBA::formatValue);

   private String formatValue() {
      return String.format(Locale.ROOT, "#%08X", this.rgba);
   }

   @Override
   public String toString() {
      return this.formatValue();
   }
}

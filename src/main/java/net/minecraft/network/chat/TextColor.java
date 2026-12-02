package net.minecraft.network.chat;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;

public final class TextColor {
   private static final String CUSTOM_COLOR_PREFIX = "#";
   public static final Codec<TextColor> CODEC = Codec.STRING.comapFlatMap(TextColor::parseColor, TextColor::serialize);
   private static final Map<ChatFormatting, TextColor> LEGACY_FORMAT_TO_COLOR = Stream.of(ChatFormatting.values())
      .filter(ChatFormatting::isColor)
      .collect(
         ImmutableMap.toImmutableMap(
            Function.identity(), arg0_m974656b6fb6f3183 -> new TextColor(arg0_m974656b6fb6f3183.getColor(), arg0_m974656b6fb6f3183.getName())
         )
      );
   private static final Map<String, TextColor> NAMED_COLORS = LEGACY_FORMAT_TO_COLOR.values()
      .stream()
      .collect(ImmutableMap.toImmutableMap(arg0_md4c2c6bb1a92bb50 -> arg0_md4c2c6bb1a92bb50.name, Function.identity()));
   private final int value;
   @Nullable
   private final String name;

   public static TextColor fromRgb(int arg0_m6ad7d97fcb43d366) {
      return new TextColor(arg0_m6ad7d97fcb43d366);
   }

   public int getValue() {
      return this.value;
   }

   @Override
   public String toString() {
      return this.serialize();
   }

   private TextColor(int arg0_m569970ea547ff155) {
      this.value = arg0_m569970ea547ff155 & 16777215;
      this.name = null;
   }

   public String serialize() {
      return this.name != null ? this.name : this.formatValue();
   }

   public static DataResult<TextColor> parseColor(String arg0_mc3eafd25835ab7f7) {
      if (!arg0_mc3eafd25835ab7f7.startsWith("#")) {
         TextColor local1_8_mc3eafd25835ab7f7 = NAMED_COLORS.get(arg0_mc3eafd25835ab7f7);
         return local1_8_mc3eafd25835ab7f7 == null
            ? DataResult.error(() -> "Invalid color name: " + arg0_mc3eafd25835ab7f7)
            : DataResult.success(local1_8_mc3eafd25835ab7f7, Lifecycle.stable());
      }

      try {
         int local1_2_mc3eafd25835ab7f7 = Integer.parseInt(arg0_mc3eafd25835ab7f7.substring(1), 16);
         return local1_2_mc3eafd25835ab7f7 >= 0 && local1_2_mc3eafd25835ab7f7 <= 16777215
            ? DataResult.success(fromRgb(local1_2_mc3eafd25835ab7f7), Lifecycle.stable())
            : DataResult.error(() -> "Color value out of range: " + arg0_mc3eafd25835ab7f7);
      } catch (NumberFormatException local1_6_mc3eafd25835ab7f7) {
         return DataResult.error(() -> "Invalid color value: " + arg0_mc3eafd25835ab7f7);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.value, this.name);
   }

   @Override
   public boolean equals(Object arg0_mc29090522a35d0ec) {
      if (this == arg0_mc29090522a35d0ec) {
         return true;
      } else if (arg0_mc29090522a35d0ec != null && this.getClass() == arg0_mc29090522a35d0ec.getClass()) {
         TextColor local2_2_mc29090522a35d0ec = (TextColor)arg0_mc29090522a35d0ec;
         return this.value == local2_2_mc29090522a35d0ec.value;
      } else {
         return false;
      }
   }

   @Nullable
   public static TextColor fromLegacyFormat(ChatFormatting arg0_m84789c71b19b004f) {
      return LEGACY_FORMAT_TO_COLOR.get(arg0_m84789c71b19b004f);
   }

   private TextColor(int arg0_m7f5ac32cc62ad05d, String arg1_m7f5ac32cc62ad05d) {
      this.value = arg0_m7f5ac32cc62ad05d & 16777215;
      this.name = arg1_m7f5ac32cc62ad05d;
   }

   private String formatValue() {
      return String.format(Locale.ROOT, "#%06X", this.value);
   }
}

package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Contract;

public enum ChatFormatting implements StringRepresentable {
   BLACK("BLACK", '0', 0, 0),
   DARK_BLUE("DARK_BLUE", '1', 1, 170),
   DARK_GREEN("DARK_GREEN", '2', 2, 43520),
   DARK_AQUA("DARK_AQUA", '3', 3, 43690),
   DARK_RED("DARK_RED", '4', 4, 11141120),
   DARK_PURPLE("DARK_PURPLE", '5', 5, 11141290),
   GOLD("GOLD", '6', 6, 16755200),
   GRAY("GRAY", '7', 7, 11184810),
   DARK_GRAY("DARK_GRAY", '8', 8, 5592405),
   BLUE("BLUE", '9', 9, 5592575),
   GREEN("GREEN", 'a', 10, 5635925),
   AQUA("AQUA", 'b', 11, 5636095),
   RED("RED", 'c', 12, 16733525),
   LIGHT_PURPLE("LIGHT_PURPLE", 'd', 13, 16733695),
   YELLOW("YELLOW", 'e', 14, 16777045),
   WHITE("WHITE", 'f', 15, 16777215),
   OBFUSCATED("OBFUSCATED", 'k', true),
   BOLD("BOLD", 'l', true),
   STRIKETHROUGH("STRIKETHROUGH", 'm', true),
   UNDERLINE("UNDERLINE", 'n', true),
   ITALIC("ITALIC", 'o', true),
   RESET("RESET", 'r', -1, null);

   public static final Codec<ChatFormatting> CODEC = StringRepresentable.fromEnum(ChatFormatting::values);
   public static final char PREFIX_CODE = '§';
   private static final Map<String, ChatFormatting> FORMATTING_BY_NAME = Arrays.stream(values())
      .collect(
         Collectors.toMap(arg0_ma36f26e22a1455ee -> cleanName(arg0_ma36f26e22a1455ee.name), arg0_mf07f1cc2814e367a -> (ChatFormatting)arg0_mf07f1cc2814e367a)
      );
   private static final Pattern STRIP_FORMATTING_PATTERN = Pattern.compile("(?i)§[0-9A-FK-OR]");
   private final String name;
   private final char code;
   private final boolean isFormat;
   private final String toString;
   private final int id;
   @Nullable
   private final Integer color;

   private static String cleanName(String arg0_me3d7e875bbdf350c) {
      return arg0_me3d7e875bbdf350c.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
   }

   ChatFormatting(String arg2_m516bb867aa29ca5b, char arg3_m516bb867aa29ca5b, int arg4_m516bb867aa29ca5b, @Nullable Integer arg5_m516bb867aa29ca5b) {
      this(arg2_m516bb867aa29ca5b, arg3_m516bb867aa29ca5b, false, arg4_m516bb867aa29ca5b, arg5_m516bb867aa29ca5b);
   }

   ChatFormatting(String arg2_mf605f681ebff34be, char arg3_mf605f681ebff34be, boolean arg4_mf605f681ebff34be) {
      this(arg2_mf605f681ebff34be, arg3_mf605f681ebff34be, arg4_mf605f681ebff34be, -1, null);
   }

   ChatFormatting(
      String arg2_m5987954adb875e26,
      char arg3_m5987954adb875e26,
      boolean arg4_m5987954adb875e26,
      int arg5_m5987954adb875e26,
      @Nullable Integer arg6_m5987954adb875e26
   ) {
      this.name = arg2_m5987954adb875e26;
      this.code = arg3_m5987954adb875e26;
      this.isFormat = arg4_m5987954adb875e26;
      this.id = arg5_m5987954adb875e26;
      this.color = arg6_m5987954adb875e26;
      this.toString = "§" + arg3_m5987954adb875e26;
   }

   public char getChar() {
      return this.code;
   }

   public int getId() {
      return this.id;
   }

   public boolean isFormat() {
      return this.isFormat;
   }

   public boolean isColor() {
      return !this.isFormat && this != RESET;
   }

   @Nullable
   public Integer getColor() {
      return this.color;
   }

   public String getName() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   @Override
   public String toString() {
      return this.toString;
   }

   @Nullable
   @Contract("!null->!null;_->_")
   public static String stripFormatting(@Nullable String arg0_m8bafe3cb1b4c6612) {
      return arg0_m8bafe3cb1b4c6612 == null ? null : STRIP_FORMATTING_PATTERN.matcher(arg0_m8bafe3cb1b4c6612).replaceAll("");
   }

   @Nullable
   public static ChatFormatting getByName(@Nullable String arg0_m2e4d157e89acc9c8) {
      return arg0_m2e4d157e89acc9c8 == null ? null : FORMATTING_BY_NAME.get(cleanName(arg0_m2e4d157e89acc9c8));
   }

   @Nullable
   public static ChatFormatting getById(int arg0_m9f5a7a02d889d9dc) {
      if (arg0_m9f5a7a02d889d9dc < 0) {
         return RESET;
      }

      for (ChatFormatting local4_3_m9f5a7a02d889d9dc : values()) {
         if (local4_3_m9f5a7a02d889d9dc.getId() == arg0_m9f5a7a02d889d9dc) {
            return local4_3_m9f5a7a02d889d9dc;
         }
      }

      return null;
   }

   @Nullable
   public static ChatFormatting getByCode(char arg0_mf2e7d187d6abc44e) {
      char local1_1_mf2e7d187d6abc44e = Character.toLowerCase(arg0_mf2e7d187d6abc44e);

      for (ChatFormatting local5_3_mf2e7d187d6abc44e : values()) {
         if (local5_3_mf2e7d187d6abc44e.code == local1_1_mf2e7d187d6abc44e) {
            return local5_3_mf2e7d187d6abc44e;
         }
      }

      return null;
   }

   public static Collection<String> getNames(boolean arg0_m758083d270a7597c, boolean arg1_m758083d270a7597c) {
      List<String> local2_1_m758083d270a7597c = Lists.newArrayList();

      for (ChatFormatting local6_3_m758083d270a7597c : values()) {
         if ((!local6_3_m758083d270a7597c.isColor() || arg0_m758083d270a7597c) && (!local6_3_m758083d270a7597c.isFormat() || arg1_m758083d270a7597c)) {
            local2_1_m758083d270a7597c.add(local6_3_m758083d270a7597c.getName());
         }
      }

      return local2_1_m758083d270a7597c;
   }

   @Override
   public String getSerializedName() {
      return this.getName();
   }
}

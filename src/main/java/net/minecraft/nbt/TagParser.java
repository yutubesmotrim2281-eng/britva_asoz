package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;

public class TagParser {
   public static final SimpleCommandExceptionType ERROR_TRAILING_DATA = new SimpleCommandExceptionType(Component.translatable("argument.nbt.trailing"));
   public static final SimpleCommandExceptionType ERROR_EXPECTED_KEY = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.key"));
   public static final SimpleCommandExceptionType ERROR_EXPECTED_VALUE = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.value"));
   public static final Dynamic2CommandExceptionType ERROR_INSERT_MIXED_LIST = new Dynamic2CommandExceptionType(
      (arg0_m905cb9ac77e6ffc2, arg1_m905cb9ac77e6ffc2) -> Component.translatableEscape(
         "argument.nbt.list.mixed", arg0_m905cb9ac77e6ffc2, arg1_m905cb9ac77e6ffc2
      )
   );
   public static final Dynamic2CommandExceptionType ERROR_INSERT_MIXED_ARRAY = new Dynamic2CommandExceptionType(
      (arg0_m040f90f98ea223bb, arg1_m040f90f98ea223bb) -> Component.translatableEscape(
         "argument.nbt.array.mixed", arg0_m040f90f98ea223bb, arg1_m040f90f98ea223bb
      )
   );
   public static final DynamicCommandExceptionType ERROR_INVALID_ARRAY = new DynamicCommandExceptionType(
      arg0_me4e1c742068dbbfa -> Component.translatableEscape("argument.nbt.array.invalid", arg0_me4e1c742068dbbfa)
   );
   public static final char ELEMENT_SEPARATOR = ',';
   public static final char NAME_VALUE_SEPARATOR = ':';
   private static final char LIST_OPEN = '[';
   private static final char LIST_CLOSE = ']';
   private static final char STRUCT_CLOSE = '}';
   private static final char STRUCT_OPEN = '{';
   private static final Pattern DOUBLE_PATTERN_NOSUFFIX = Pattern.compile("[-+]?(?:[0-9]+[.]|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?", 2);
   private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
   private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?f", 2);
   private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)b", 2);
   private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)l", 2);
   private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)s", 2);
   private static final Pattern INT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)");
   public static final Codec<CompoundTag> AS_CODEC = Codec.STRING.comapFlatMap(arg0_me0724489ef7002c5 -> {
      try {
         return DataResult.success(new TagParser(new StringReader(arg0_me0724489ef7002c5)).readSingleStruct(), Lifecycle.stable());
      } catch (CommandSyntaxException local1_3_me0724489ef7002c5) {
         return DataResult.error(local1_3_me0724489ef7002c5::getMessage);
      }
   }, CompoundTag::toString);
   public static final Codec<CompoundTag> LENIENT_CODEC = Codec.withAlternative(AS_CODEC, CompoundTag.CODEC);
   private final StringReader reader;

   public Tag readValue() throws CommandSyntaxException {
      this.reader.skipWhitespace();
      if (!this.reader.canRead()) {
         throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
      } else {
         char local1_2_m3adc3ca220bf4433 = this.reader.peek();
         if (local1_2_m3adc3ca220bf4433 == '{') {
            return this.readStruct();
         } else {
            return local1_2_m3adc3ca220bf4433 == '[' ? this.readList() : this.readTypedValue();
         }
      }
   }

   protected String readKey() throws CommandSyntaxException {
      this.reader.skipWhitespace();
      if (!this.reader.canRead()) {
         throw ERROR_EXPECTED_KEY.createWithContext(this.reader);
      } else {
         return this.reader.readString();
      }
   }

   private Tag type(String arg0_m71f5a99b7f2ed478) {
      try {
         if (FLOAT_PATTERN.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return FloatTag.valueOf(Float.parseFloat(arg0_m71f5a99b7f2ed478.substring(0, arg0_m71f5a99b7f2ed478.length() - 1)));
         }

         if (BYTE_PATTERN.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return ByteTag.valueOf(Byte.parseByte(arg0_m71f5a99b7f2ed478.substring(0, arg0_m71f5a99b7f2ed478.length() - 1)));
         }

         if (LONG_PATTERN.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return LongTag.valueOf(Long.parseLong(arg0_m71f5a99b7f2ed478.substring(0, arg0_m71f5a99b7f2ed478.length() - 1)));
         }

         if (SHORT_PATTERN.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return ShortTag.valueOf(Short.parseShort(arg0_m71f5a99b7f2ed478.substring(0, arg0_m71f5a99b7f2ed478.length() - 1)));
         }

         if (INT_PATTERN.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return IntTag.valueOf(Integer.parseInt(arg0_m71f5a99b7f2ed478));
         }

         if (DOUBLE_PATTERN.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return DoubleTag.valueOf(Double.parseDouble(arg0_m71f5a99b7f2ed478.substring(0, arg0_m71f5a99b7f2ed478.length() - 1)));
         }

         if (DOUBLE_PATTERN_NOSUFFIX.matcher(arg0_m71f5a99b7f2ed478).matches()) {
            return DoubleTag.valueOf(Double.parseDouble(arg0_m71f5a99b7f2ed478));
         }

         if ("true".equalsIgnoreCase(arg0_m71f5a99b7f2ed478)) {
            return ByteTag.ONE;
         }

         if ("false".equalsIgnoreCase(arg0_m71f5a99b7f2ed478)) {
            return ByteTag.ZERO;
         }
      } catch (NumberFormatException var3) {
      }

      return StringTag.valueOf(arg0_m71f5a99b7f2ed478);
   }

   private void expect(char arg0_m678eb79825a9a0ce) throws CommandSyntaxException {
      this.reader.skipWhitespace();
      this.reader.expect(arg0_m678eb79825a9a0ce);
   }

   private Tag readArrayTag() throws CommandSyntaxException {
      this.expect('[');
      int local1_1_m47c8aa6c7e8b5053 = this.reader.getCursor();
      char local2_2_m47c8aa6c7e8b5053 = this.reader.read();
      this.reader.read();
      this.reader.skipWhitespace();
      if (!this.reader.canRead()) {
         throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
      }

      if (local2_2_m47c8aa6c7e8b5053 == 'B') {
         return new ByteArrayTag(this.readArray(ByteArrayTag.TYPE, ByteTag.TYPE));
      }

      if (local2_2_m47c8aa6c7e8b5053 == 'L') {
         return new LongArrayTag(this.readArray(LongArrayTag.TYPE, LongTag.TYPE));
      }

      if (local2_2_m47c8aa6c7e8b5053 == 'I') {
         return new IntArrayTag(this.readArray(IntArrayTag.TYPE, IntTag.TYPE));
      }

      this.reader.setCursor(local1_1_m47c8aa6c7e8b5053);
      throw ERROR_INVALID_ARRAY.createWithContext(this.reader, String.valueOf(local2_2_m47c8aa6c7e8b5053));
   }

   public static CompoundTag parseTag(String arg0_m82c58c5a0ee39d77) throws CommandSyntaxException {
      return new TagParser(new StringReader(arg0_m82c58c5a0ee39d77)).readSingleStruct();
   }

   private Tag readListTag() throws CommandSyntaxException {
      this.expect('[');
      this.reader.skipWhitespace();
      if (!this.reader.canRead()) {
         throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
      }

      ListTag local1_2_mca06993f411ea2b7 = new ListTag();
      TagType<?> local2_3_mca06993f411ea2b7 = null;

      while (this.reader.peek() != ']') {
         int local3_4_mca06993f411ea2b7 = this.reader.getCursor();
         Tag local4_5_mca06993f411ea2b7 = this.readValue();
         TagType<?> local5_6_mca06993f411ea2b7 = local4_5_mca06993f411ea2b7.getType();
         if (local2_3_mca06993f411ea2b7 == null) {
            local2_3_mca06993f411ea2b7 = local5_6_mca06993f411ea2b7;
         } else if (local5_6_mca06993f411ea2b7 != local2_3_mca06993f411ea2b7) {
            this.reader.setCursor(local3_4_mca06993f411ea2b7);
            throw ERROR_INSERT_MIXED_LIST.createWithContext(this.reader, local5_6_mca06993f411ea2b7.getPrettyName(), local2_3_mca06993f411ea2b7.getPrettyName());
         }

         local1_2_mca06993f411ea2b7.add(local4_5_mca06993f411ea2b7);
         if (!this.hasElementSeparator()) {
            break;
         }

         if (!this.reader.canRead()) {
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
         }
      }

      this.expect(']');
      return local1_2_mca06993f411ea2b7;
   }

   public CompoundTag readStruct() throws CommandSyntaxException {
      this.expect('{');
      CompoundTag local1_1_m85333184a0786d53 = new CompoundTag();
      this.reader.skipWhitespace();

      while (this.reader.canRead() && this.reader.peek() != '}') {
         int local2_3_m85333184a0786d53 = this.reader.getCursor();
         String local3_4_m85333184a0786d53 = this.readKey();
         if (local3_4_m85333184a0786d53.isEmpty()) {
            this.reader.setCursor(local2_3_m85333184a0786d53);
            throw ERROR_EXPECTED_KEY.createWithContext(this.reader);
         }

         this.expect(':');
         local1_1_m85333184a0786d53.put(local3_4_m85333184a0786d53, this.readValue());
         if (!this.hasElementSeparator()) {
            break;
         }

         if (!this.reader.canRead()) {
            throw ERROR_EXPECTED_KEY.createWithContext(this.reader);
         }
      }

      this.expect('}');
      return local1_1_m85333184a0786d53;
   }

   protected Tag readList() throws CommandSyntaxException {
      return this.reader.canRead(3) && !StringReader.isQuotedStringStart(this.reader.peek(1)) && this.reader.peek(2) == ';'
         ? this.readArrayTag()
         : this.readListTag();
   }

   @VisibleForTesting
   CompoundTag readSingleStruct() throws CommandSyntaxException {
      CompoundTag local1_1_m036dd9f1d3d9c5a1 = this.readStruct();
      this.reader.skipWhitespace();
      if (this.reader.canRead()) {
         throw ERROR_TRAILING_DATA.createWithContext(this.reader);
      } else {
         return local1_1_m036dd9f1d3d9c5a1;
      }
   }

   private boolean hasElementSeparator() {
      this.reader.skipWhitespace();
      if (this.reader.canRead() && this.reader.peek() == ',') {
         this.reader.skip();
         this.reader.skipWhitespace();
         return true;
      } else {
         return false;
      }
   }

   public TagParser(StringReader arg0_m265b4417857fe140) {
      this.reader = arg0_m265b4417857fe140;
   }

   private <T extends Number> List<T> readArray(TagType<?> arg0_m1ae0e5e39b3c0cfb, TagType<?> arg1_m1ae0e5e39b3c0cfb) throws CommandSyntaxException {
      List<T> local3_1_m1ae0e5e39b3c0cfb = Lists.newArrayList();

      while (this.reader.peek() != ']') {
         int local4_2_m1ae0e5e39b3c0cfb = this.reader.getCursor();
         Tag local5_3_m1ae0e5e39b3c0cfb = this.readValue();
         TagType<?> local6_4_m1ae0e5e39b3c0cfb = local5_3_m1ae0e5e39b3c0cfb.getType();
         if (local6_4_m1ae0e5e39b3c0cfb != arg1_m1ae0e5e39b3c0cfb) {
            this.reader.setCursor(local4_2_m1ae0e5e39b3c0cfb);
            throw ERROR_INSERT_MIXED_ARRAY.createWithContext(this.reader, local6_4_m1ae0e5e39b3c0cfb.getPrettyName(), arg0_m1ae0e5e39b3c0cfb.getPrettyName());
         }

         if (arg1_m1ae0e5e39b3c0cfb == ByteTag.TYPE) {
            local3_1_m1ae0e5e39b3c0cfb.add((T)Byte.valueOf(((NumericTag)local5_3_m1ae0e5e39b3c0cfb).getAsByte()));
         } else if (arg1_m1ae0e5e39b3c0cfb == LongTag.TYPE) {
            local3_1_m1ae0e5e39b3c0cfb.add((T)Long.valueOf(((NumericTag)local5_3_m1ae0e5e39b3c0cfb).getAsLong()));
         } else {
            local3_1_m1ae0e5e39b3c0cfb.add((T)Integer.valueOf(((NumericTag)local5_3_m1ae0e5e39b3c0cfb).getAsInt()));
         }

         if (!this.hasElementSeparator()) {
            break;
         }

         if (!this.reader.canRead()) {
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
         }
      }

      this.expect(']');
      return local3_1_m1ae0e5e39b3c0cfb;
   }

   protected Tag readTypedValue() throws CommandSyntaxException {
      this.reader.skipWhitespace();
      int local1_1_m5484a22645ab039d = this.reader.getCursor();
      if (StringReader.isQuotedStringStart(this.reader.peek())) {
         return StringTag.valueOf(this.reader.readQuotedString());
      } else {
         String local2_3_m5484a22645ab039d = this.reader.readUnquotedString();
         if (local2_3_m5484a22645ab039d.isEmpty()) {
            this.reader.setCursor(local1_1_m5484a22645ab039d);
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
         } else {
            return this.type(local2_3_m5484a22645ab039d);
         }
      }
   }
}

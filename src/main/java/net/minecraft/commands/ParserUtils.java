package net.minecraft.commands;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.lang.reflect.Field;
import net.minecraft.CharPredicate;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;

public class ParserUtils {
   private static final Field JSON_READER_POS = Util.make(() -> {
      try {
         Field local0_1_mbbd005c5c5c85d1d = JsonReader.class.getDeclaredField("pos");
         local0_1_mbbd005c5c5c85d1d.setAccessible(true);
         return local0_1_mbbd005c5c5c85d1d;
      } catch (NoSuchFieldException local0_4_mbbd005c5c5c85d1d) {
         throw new IllegalStateException("Couldn't get field 'pos' for JsonReader", local0_4_mbbd005c5c5c85d1d);
      }
   });
   private static final Field JSON_READER_LINESTART = Util.make(() -> {
      try {
         Field local0_1_mb3213abf9f705e40 = JsonReader.class.getDeclaredField("lineStart");
         local0_1_mb3213abf9f705e40.setAccessible(true);
         return local0_1_mb3213abf9f705e40;
      } catch (NoSuchFieldException local0_4_mb3213abf9f705e40) {
         throw new IllegalStateException("Couldn't get field 'lineStart' for JsonReader", local0_4_mb3213abf9f705e40);
      }
   });

   public static <T> T parseJson(HolderLookup.Provider arg0_ma57a5e7b68491dd2, StringReader arg1_ma57a5e7b68491dd2, Codec<T> arg2_ma57a5e7b68491dd2) {
      JsonReader local3_1_ma57a5e7b68491dd2 = new JsonReader(new java.io.StringReader(arg1_ma57a5e7b68491dd2.getRemaining()));
      local3_1_ma57a5e7b68491dd2.setLenient(false);

      Object local4_4_ma57a5e7b68491dd2;
      try {
         JsonElement local5_3_ma57a5e7b68491dd2 = Streams.parse(local3_1_ma57a5e7b68491dd2);
         local4_4_ma57a5e7b68491dd2 = arg2_ma57a5e7b68491dd2.parse(
               arg0_ma57a5e7b68491dd2.createSerializationContext(JsonOps.INSTANCE), local5_3_ma57a5e7b68491dd2
            )
            .getOrThrow(JsonParseException::new);
      } catch (StackOverflowError local5_6_ma57a5e7b68491dd2) {
         throw new JsonParseException(local5_6_ma57a5e7b68491dd2);
      } finally {
         arg1_ma57a5e7b68491dd2.setCursor(arg1_ma57a5e7b68491dd2.getCursor() + getPos(local3_1_ma57a5e7b68491dd2));
      }

      return (T)local4_4_ma57a5e7b68491dd2;
   }

   private static int getPos(JsonReader arg0_m080bd2e8e7c3b885) {
      try {
         return JSON_READER_POS.getInt(arg0_m080bd2e8e7c3b885) - JSON_READER_LINESTART.getInt(arg0_m080bd2e8e7c3b885);
      } catch (IllegalAccessException local1_3_m080bd2e8e7c3b885) {
         throw new IllegalStateException("Couldn't read position of JsonReader", local1_3_m080bd2e8e7c3b885);
      }
   }

   public static String readWhile(StringReader arg0_mea58afc9200200a0, CharPredicate arg1_mea58afc9200200a0) {
      int local2_1_mea58afc9200200a0 = arg0_mea58afc9200200a0.getCursor();

      while (arg0_mea58afc9200200a0.canRead() && arg1_mea58afc9200200a0.test(arg0_mea58afc9200200a0.peek())) {
         arg0_mea58afc9200200a0.skip();
      }

      return arg0_mea58afc9200200a0.getString().substring(local2_1_mea58afc9200200a0, arg0_mea58afc9200200a0.getCursor());
   }
}

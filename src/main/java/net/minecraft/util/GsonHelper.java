package net.minecraft.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Contract;

public class GsonHelper {
   private static final Gson GSON = new GsonBuilder().create();

   public static JsonArray convertToJsonArray(JsonElement arg0_m645d63d3d1d3e54a, String arg1_m645d63d3d1d3e54a) {
      if (arg0_m645d63d3d1d3e54a.isJsonArray()) {
         return arg0_m645d63d3d1d3e54a.getAsJsonArray();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m645d63d3d1d3e54a + " to be a JsonArray, was " + getType(arg0_m645d63d3d1d3e54a));
      }
   }

   public static double getAsDouble(JsonObject arg0_mfb7454aa294618ce, String arg1_mfb7454aa294618ce) {
      if (arg0_mfb7454aa294618ce.has(arg1_mfb7454aa294618ce)) {
         return convertToDouble(arg0_mfb7454aa294618ce.get(arg1_mfb7454aa294618ce), arg1_mfb7454aa294618ce);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_mfb7454aa294618ce + ", expected to find a Double");
      }
   }

   public static JsonObject parse(Reader arg0_m972a8f8488fed5de) {
      return parse(arg0_m972a8f8488fed5de, false);
   }

   public static <T> T fromJson(Gson arg0_m5fb8de5b3270a14e, String arg1_m5fb8de5b3270a14e, Class<T> arg2_m5fb8de5b3270a14e) {
      return fromJson(arg0_m5fb8de5b3270a14e, arg1_m5fb8de5b3270a14e, arg2_m5fb8de5b3270a14e, false);
   }

   public static byte getAsByte(JsonObject arg0_mb9134a44f7f48898, String arg1_mb9134a44f7f48898) {
      if (arg0_mb9134a44f7f48898.has(arg1_mb9134a44f7f48898)) {
         return convertToByte(arg0_mb9134a44f7f48898.get(arg1_mb9134a44f7f48898), arg1_mb9134a44f7f48898);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_mb9134a44f7f48898 + ", expected to find a Byte");
      }
   }

   public static int getAsInt(JsonObject arg0_m4dec43d4857723ba, String arg1_m4dec43d4857723ba, int arg2_m4dec43d4857723ba) {
      return arg0_m4dec43d4857723ba.has(arg1_m4dec43d4857723ba)
         ? convertToInt(arg0_m4dec43d4857723ba.get(arg1_m4dec43d4857723ba), arg1_m4dec43d4857723ba)
         : arg2_m4dec43d4857723ba;
   }

   public static JsonObject parse(String arg0_m6bb548d6c6a93b16, boolean arg1_m6bb548d6c6a93b16) {
      return parse(new StringReader(arg0_m6bb548d6c6a93b16), arg1_m6bb548d6c6a93b16);
   }

   public static BigInteger getAsBigInteger(JsonObject arg0_m5dc1bc3c1fd024a6, String arg1_m5dc1bc3c1fd024a6, BigInteger arg2_m5dc1bc3c1fd024a6) {
      return arg0_m5dc1bc3c1fd024a6.has(arg1_m5dc1bc3c1fd024a6)
         ? convertToBigInteger(arg0_m5dc1bc3c1fd024a6.get(arg1_m5dc1bc3c1fd024a6), arg1_m5dc1bc3c1fd024a6)
         : arg2_m5dc1bc3c1fd024a6;
   }

   public static boolean isValidPrimitive(JsonObject arg0_m07291dc23b4b2fea, String arg1_m07291dc23b4b2fea) {
      return !isValidNode(arg0_m07291dc23b4b2fea, arg1_m07291dc23b4b2fea) ? false : arg0_m07291dc23b4b2fea.get(arg1_m07291dc23b4b2fea).isJsonPrimitive();
   }

   public static int convertToInt(JsonElement arg0_m5556a1b310db162b, String arg1_m5556a1b310db162b) {
      if (arg0_m5556a1b310db162b.isJsonPrimitive() && arg0_m5556a1b310db162b.getAsJsonPrimitive().isNumber()) {
         return arg0_m5556a1b310db162b.getAsInt();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m5556a1b310db162b + " to be a Int, was " + getType(arg0_m5556a1b310db162b));
      }
   }

   public static short convertToShort(JsonElement arg0_m8666f8b0a0d6ed8c, String arg1_m8666f8b0a0d6ed8c) {
      if (arg0_m8666f8b0a0d6ed8c.isJsonPrimitive() && arg0_m8666f8b0a0d6ed8c.getAsJsonPrimitive().isNumber()) {
         return arg0_m8666f8b0a0d6ed8c.getAsShort();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m8666f8b0a0d6ed8c + " to be a Short, was " + getType(arg0_m8666f8b0a0d6ed8c));
      }
   }

   public static String convertToString(JsonElement arg0_m9743ce8c144d3fac, String arg1_m9743ce8c144d3fac) {
      if (arg0_m9743ce8c144d3fac.isJsonPrimitive()) {
         return arg0_m9743ce8c144d3fac.getAsString();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m9743ce8c144d3fac + " to be a string, was " + getType(arg0_m9743ce8c144d3fac));
      }
   }

   public static <T> T fromJson(Gson arg0_m10ef8b13c7051253, Reader arg1_m10ef8b13c7051253, Class<T> arg2_m10ef8b13c7051253) {
      return fromJson(arg0_m10ef8b13c7051253, arg1_m10ef8b13c7051253, arg2_m10ef8b13c7051253, false);
   }

   @Nullable
   public static <T> T fromNullableJson(
      Gson arg0_m757e57ea50292659, String arg1_m757e57ea50292659, Class<T> arg2_m757e57ea50292659, boolean arg3_m757e57ea50292659
   ) {
      return fromNullableJson(arg0_m757e57ea50292659, new StringReader(arg1_m757e57ea50292659), arg2_m757e57ea50292659, arg3_m757e57ea50292659);
   }

   public static boolean isBooleanValue(JsonElement arg0_m501c44e2e6b19249) {
      return !arg0_m501c44e2e6b19249.isJsonPrimitive() ? false : arg0_m501c44e2e6b19249.getAsJsonPrimitive().isBoolean();
   }

   @Nullable
   @Contract("_,_,!null->!null;_,_,null->_")
   public static Holder<Item> getAsItem(JsonObject arg0_m4e00eef8465feb94, String arg1_m4e00eef8465feb94, @Nullable Holder<Item> arg2_m4e00eef8465feb94) {
      return arg0_m4e00eef8465feb94.has(arg1_m4e00eef8465feb94)
         ? convertToItem(arg0_m4e00eef8465feb94.get(arg1_m4e00eef8465feb94), arg1_m4e00eef8465feb94)
         : arg2_m4e00eef8465feb94;
   }

   public static JsonObject convertToJsonObject(JsonElement arg0_mea7f24ac4e8fa116, String arg1_mea7f24ac4e8fa116) {
      if (arg0_mea7f24ac4e8fa116.isJsonObject()) {
         return arg0_mea7f24ac4e8fa116.getAsJsonObject();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_mea7f24ac4e8fa116 + " to be a JsonObject, was " + getType(arg0_mea7f24ac4e8fa116));
      }
   }

   public static double getAsDouble(JsonObject arg0_ma17123c976574e3b, String arg1_ma17123c976574e3b, double arg2_ma17123c976574e3b) {
      return arg0_ma17123c976574e3b.has(arg1_ma17123c976574e3b)
         ? convertToDouble(arg0_ma17123c976574e3b.get(arg1_ma17123c976574e3b), arg1_ma17123c976574e3b)
         : arg2_ma17123c976574e3b;
   }

   public static long getAsLong(JsonObject arg0_m505013fc3548f677, String arg1_m505013fc3548f677, long arg2_m505013fc3548f677) {
      return arg0_m505013fc3548f677.has(arg1_m505013fc3548f677)
         ? convertToLong(arg0_m505013fc3548f677.get(arg1_m505013fc3548f677), arg1_m505013fc3548f677)
         : arg2_m505013fc3548f677;
   }

   public static void writeValue(
      JsonWriter arg0_m66780a480e012a4e, @Nullable JsonElement arg1_m66780a480e012a4e, @Nullable Comparator<String> arg2_m66780a480e012a4e
   ) throws IOException {
      if (arg1_m66780a480e012a4e == null || arg1_m66780a480e012a4e.isJsonNull()) {
         arg0_m66780a480e012a4e.nullValue();
      } else if (arg1_m66780a480e012a4e.isJsonPrimitive()) {
         JsonPrimitive local3_3_m66780a480e012a4e = arg1_m66780a480e012a4e.getAsJsonPrimitive();
         if (local3_3_m66780a480e012a4e.isNumber()) {
            arg0_m66780a480e012a4e.value(local3_3_m66780a480e012a4e.getAsNumber());
         } else if (local3_3_m66780a480e012a4e.isBoolean()) {
            arg0_m66780a480e012a4e.value(local3_3_m66780a480e012a4e.getAsBoolean());
         } else {
            arg0_m66780a480e012a4e.value(local3_3_m66780a480e012a4e.getAsString());
         }
      } else if (arg1_m66780a480e012a4e.isJsonArray()) {
         arg0_m66780a480e012a4e.beginArray();

         for (JsonElement local4_9_m66780a480e012a4e : arg1_m66780a480e012a4e.getAsJsonArray()) {
            writeValue(arg0_m66780a480e012a4e, local4_9_m66780a480e012a4e, arg2_m66780a480e012a4e);
         }

         arg0_m66780a480e012a4e.endArray();
      } else {
         if (!arg1_m66780a480e012a4e.isJsonObject()) {
            throw new IllegalArgumentException("Couldn't write " + arg1_m66780a480e012a4e.getClass());
         }

         arg0_m66780a480e012a4e.beginObject();

         for (Entry<String, JsonElement> local4_15_m66780a480e012a4e : sortByKeyIfNeeded(
            arg1_m66780a480e012a4e.getAsJsonObject().entrySet(), arg2_m66780a480e012a4e
         )) {
            arg0_m66780a480e012a4e.name(local4_15_m66780a480e012a4e.getKey());
            writeValue(arg0_m66780a480e012a4e, local4_15_m66780a480e012a4e.getValue(), arg2_m66780a480e012a4e);
         }

         arg0_m66780a480e012a4e.endObject();
      }
   }

   public static BigInteger getAsBigInteger(JsonObject arg0_m96cb689d547f6ad2, String arg1_m96cb689d547f6ad2) {
      if (arg0_m96cb689d547f6ad2.has(arg1_m96cb689d547f6ad2)) {
         return convertToBigInteger(arg0_m96cb689d547f6ad2.get(arg1_m96cb689d547f6ad2), arg1_m96cb689d547f6ad2);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m96cb689d547f6ad2 + ", expected to find a BigInteger");
      }
   }

   public static <T> T getAsObject(
      JsonObject arg0_mae2d9d16a62ff469,
      String arg1_mae2d9d16a62ff469,
      JsonDeserializationContext arg2_mae2d9d16a62ff469,
      Class<? extends T> arg3_mae2d9d16a62ff469
   ) {
      if (arg0_mae2d9d16a62ff469.has(arg1_mae2d9d16a62ff469)) {
         return convertToObject(arg0_mae2d9d16a62ff469.get(arg1_mae2d9d16a62ff469), arg1_mae2d9d16a62ff469, arg2_mae2d9d16a62ff469, arg3_mae2d9d16a62ff469);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_mae2d9d16a62ff469);
      }
   }

   public static byte convertToByte(JsonElement arg0_m22b3abca00403218, String arg1_m22b3abca00403218) {
      if (arg0_m22b3abca00403218.isJsonPrimitive() && arg0_m22b3abca00403218.getAsJsonPrimitive().isNumber()) {
         return arg0_m22b3abca00403218.getAsByte();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m22b3abca00403218 + " to be a Byte, was " + getType(arg0_m22b3abca00403218));
      }
   }

   @Nullable
   @Contract("_,_,!null,_,_->!null;_,_,null,_,_->_")
   public static <T> T getAsObject(
      JsonObject arg0_macd5219cb136dfb4,
      String arg1_macd5219cb136dfb4,
      @Nullable T arg2_macd5219cb136dfb4,
      JsonDeserializationContext arg3_macd5219cb136dfb4,
      Class<? extends T> arg4_macd5219cb136dfb4
   ) {
      return arg0_macd5219cb136dfb4.has(arg1_macd5219cb136dfb4)
         ? convertToObject(arg0_macd5219cb136dfb4.get(arg1_macd5219cb136dfb4), arg1_macd5219cb136dfb4, arg3_macd5219cb136dfb4, arg4_macd5219cb136dfb4)
         : arg2_macd5219cb136dfb4;
   }

   public static boolean getAsBoolean(JsonObject arg0_m55e1bd2a33a10942, String arg1_m55e1bd2a33a10942, boolean arg2_m55e1bd2a33a10942) {
      return arg0_m55e1bd2a33a10942.has(arg1_m55e1bd2a33a10942)
         ? convertToBoolean(arg0_m55e1bd2a33a10942.get(arg1_m55e1bd2a33a10942), arg1_m55e1bd2a33a10942)
         : arg2_m55e1bd2a33a10942;
   }

   public static char convertToCharacter(JsonElement arg0_m5d9b24ec156836c0, String arg1_m5d9b24ec156836c0) {
      if (arg0_m5d9b24ec156836c0.isJsonPrimitive() && arg0_m5d9b24ec156836c0.getAsJsonPrimitive().isNumber()) {
         return arg0_m5d9b24ec156836c0.getAsCharacter();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m5d9b24ec156836c0 + " to be a Character, was " + getType(arg0_m5d9b24ec156836c0));
      }
   }

   public static float convertToFloat(JsonElement arg0_m7af06dc2eeb4696b, String arg1_m7af06dc2eeb4696b) {
      if (arg0_m7af06dc2eeb4696b.isJsonPrimitive() && arg0_m7af06dc2eeb4696b.getAsJsonPrimitive().isNumber()) {
         return arg0_m7af06dc2eeb4696b.getAsFloat();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m7af06dc2eeb4696b + " to be a Float, was " + getType(arg0_m7af06dc2eeb4696b));
      }
   }

   @Nullable
   public static <T> T fromNullableJson(
      Gson arg0_m52557470be440f2e, Reader arg1_m52557470be440f2e, TypeToken<T> arg2_m52557470be440f2e, boolean arg3_m52557470be440f2e
   ) {
      try {
         JsonReader local4_1_m52557470be440f2e = new JsonReader(arg1_m52557470be440f2e);
         local4_1_m52557470be440f2e.setLenient(arg3_m52557470be440f2e);
         return arg0_m52557470be440f2e.getAdapter(arg2_m52557470be440f2e).read(local4_1_m52557470be440f2e);
      } catch (IOException local4_4_m52557470be440f2e) {
         throw new JsonParseException(local4_4_m52557470be440f2e);
      }
   }

   private static Collection<Entry<String, JsonElement>> sortByKeyIfNeeded(
      Collection<Entry<String, JsonElement>> arg0_m8cd38de0306079d9, @Nullable Comparator<String> arg1_m8cd38de0306079d9
   ) {
      if (arg1_m8cd38de0306079d9 == null) {
         return arg0_m8cd38de0306079d9;
      }

      List<Entry<String, JsonElement>> local2_2_m8cd38de0306079d9 = new ArrayList<>(arg0_m8cd38de0306079d9);
      local2_2_m8cd38de0306079d9.sort(Entry.comparingByKey(arg1_m8cd38de0306079d9));
      return local2_2_m8cd38de0306079d9;
   }

   @Nullable
   @Contract("_,_,!null->!null;_,_,null->_")
   public static JsonArray getAsJsonArray(JsonObject arg0_mc03d22091529f6da, String arg1_mc03d22091529f6da, @Nullable JsonArray arg2_mc03d22091529f6da) {
      return arg0_mc03d22091529f6da.has(arg1_mc03d22091529f6da)
         ? convertToJsonArray(arg0_mc03d22091529f6da.get(arg1_mc03d22091529f6da), arg1_mc03d22091529f6da)
         : arg2_mc03d22091529f6da;
   }

   @Nullable
   public static <T> T fromNullableJson(
      Gson arg0_me8e30497bd9a7d09, String arg1_me8e30497bd9a7d09, TypeToken<T> arg2_me8e30497bd9a7d09, boolean arg3_me8e30497bd9a7d09
   ) {
      return fromNullableJson(arg0_me8e30497bd9a7d09, new StringReader(arg1_me8e30497bd9a7d09), arg2_me8e30497bd9a7d09, arg3_me8e30497bd9a7d09);
   }

   public static boolean isStringValue(JsonElement arg0_m322c57261b79f83a) {
      return !arg0_m322c57261b79f83a.isJsonPrimitive() ? false : arg0_m322c57261b79f83a.getAsJsonPrimitive().isString();
   }

   public static <T> T fromJson(Gson arg0_m356b536e5108f0d5, Reader arg1_m356b536e5108f0d5, Class<T> arg2_m356b536e5108f0d5, boolean arg3_m356b536e5108f0d5) {
      T local4_1_m356b536e5108f0d5 = fromNullableJson(arg0_m356b536e5108f0d5, arg1_m356b536e5108f0d5, arg2_m356b536e5108f0d5, arg3_m356b536e5108f0d5);
      if (local4_1_m356b536e5108f0d5 == null) {
         throw new JsonParseException("JSON data was null or empty");
      } else {
         return local4_1_m356b536e5108f0d5;
      }
   }

   public static boolean isValidNode(@Nullable JsonObject arg0_ma89a4535a188461e, String arg1_ma89a4535a188461e) {
      return arg0_ma89a4535a188461e == null ? false : arg0_ma89a4535a188461e.get(arg1_ma89a4535a188461e) != null;
   }

   public static boolean isNumberValue(JsonElement arg0_mfcf7cd0f1004f3c6) {
      return !arg0_mfcf7cd0f1004f3c6.isJsonPrimitive() ? false : arg0_mfcf7cd0f1004f3c6.getAsJsonPrimitive().isNumber();
   }

   public static boolean getAsBoolean(JsonObject arg0_m224510b9e3118e0d, String arg1_m224510b9e3118e0d) {
      if (arg0_m224510b9e3118e0d.has(arg1_m224510b9e3118e0d)) {
         return convertToBoolean(arg0_m224510b9e3118e0d.get(arg1_m224510b9e3118e0d), arg1_m224510b9e3118e0d);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m224510b9e3118e0d + ", expected to find a Boolean");
      }
   }

   public static boolean convertToBoolean(JsonElement arg0_ma1072ec536ab93a2, String arg1_ma1072ec536ab93a2) {
      if (arg0_ma1072ec536ab93a2.isJsonPrimitive()) {
         return arg0_ma1072ec536ab93a2.getAsBoolean();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_ma1072ec536ab93a2 + " to be a Boolean, was " + getType(arg0_ma1072ec536ab93a2));
      }
   }

   public static boolean isBooleanValue(JsonObject arg0_m1128a3f6b05fe6d0, String arg1_m1128a3f6b05fe6d0) {
      return !isValidPrimitive(arg0_m1128a3f6b05fe6d0, arg1_m1128a3f6b05fe6d0)
         ? false
         : arg0_m1128a3f6b05fe6d0.getAsJsonPrimitive(arg1_m1128a3f6b05fe6d0).isBoolean();
   }

   public static float getAsFloat(JsonObject arg0_meaceeb4dbe9edc28, String arg1_meaceeb4dbe9edc28, float arg2_meaceeb4dbe9edc28) {
      return arg0_meaceeb4dbe9edc28.has(arg1_meaceeb4dbe9edc28)
         ? convertToFloat(arg0_meaceeb4dbe9edc28.get(arg1_meaceeb4dbe9edc28), arg1_meaceeb4dbe9edc28)
         : arg2_meaceeb4dbe9edc28;
   }

   public static boolean isArrayNode(JsonObject arg0_m35d8a40077ccfed2, String arg1_m35d8a40077ccfed2) {
      return !isValidNode(arg0_m35d8a40077ccfed2, arg1_m35d8a40077ccfed2) ? false : arg0_m35d8a40077ccfed2.get(arg1_m35d8a40077ccfed2).isJsonArray();
   }

   public static JsonElement getNonNull(JsonObject arg0_m8553e01251960b04, String arg1_m8553e01251960b04) {
      JsonElement local2_1_m8553e01251960b04 = arg0_m8553e01251960b04.get(arg1_m8553e01251960b04);
      if (local2_1_m8553e01251960b04 != null && !local2_1_m8553e01251960b04.isJsonNull()) {
         return local2_1_m8553e01251960b04;
      } else {
         throw new JsonSyntaxException("Missing field " + arg1_m8553e01251960b04);
      }
   }

   public static String toStableString(JsonElement arg0_m1dfe7db509c7c278) {
      StringWriter local1_1_m1dfe7db509c7c278 = new StringWriter();
      JsonWriter local2_2_m1dfe7db509c7c278 = new JsonWriter(local1_1_m1dfe7db509c7c278);

      try {
         writeValue(local2_2_m1dfe7db509c7c278, arg0_m1dfe7db509c7c278, Comparator.naturalOrder());
      } catch (IOException local3_5_m1dfe7db509c7c278) {
         throw new AssertionError(local3_5_m1dfe7db509c7c278);
      }

      return local1_1_m1dfe7db509c7c278.toString();
   }

   public static JsonObject getAsJsonObject(JsonObject arg0_m329db52103fead18, String arg1_m329db52103fead18) {
      if (arg0_m329db52103fead18.has(arg1_m329db52103fead18)) {
         return convertToJsonObject(arg0_m329db52103fead18.get(arg1_m329db52103fead18), arg1_m329db52103fead18);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m329db52103fead18 + ", expected to find a JsonObject");
      }
   }

   public static JsonObject parse(String arg0_mcace4ac8bba90186) {
      return parse(arg0_mcace4ac8bba90186, false);
   }

   public static String getType(@Nullable JsonElement arg0_mdba4870b1c140080) {
      String local1_1_mdba4870b1c140080 = StringUtils.abbreviateMiddle(String.valueOf(arg0_mdba4870b1c140080), "...", 10);
      if (arg0_mdba4870b1c140080 == null) {
         return "null (missing)";
      }

      if (arg0_mdba4870b1c140080.isJsonNull()) {
         return "null (json)";
      }

      if (arg0_mdba4870b1c140080.isJsonArray()) {
         return "an array (" + local1_1_mdba4870b1c140080 + ")";
      }

      if (arg0_mdba4870b1c140080.isJsonObject()) {
         return "an object (" + local1_1_mdba4870b1c140080 + ")";
      }

      if (arg0_mdba4870b1c140080.isJsonPrimitive()) {
         JsonPrimitive local2_6_mdba4870b1c140080 = arg0_mdba4870b1c140080.getAsJsonPrimitive();
         if (local2_6_mdba4870b1c140080.isNumber()) {
            return "a number (" + local1_1_mdba4870b1c140080 + ")";
         }

         if (local2_6_mdba4870b1c140080.isBoolean()) {
            return "a boolean (" + local1_1_mdba4870b1c140080 + ")";
         }
      }

      return local1_1_mdba4870b1c140080;
   }

   @Nullable
   @Contract("_,_,!null->!null;_,_,null->_")
   public static JsonObject getAsJsonObject(JsonObject arg0_m7583b43b4324c663, String arg1_m7583b43b4324c663, @Nullable JsonObject arg2_m7583b43b4324c663) {
      return arg0_m7583b43b4324c663.has(arg1_m7583b43b4324c663)
         ? convertToJsonObject(arg0_m7583b43b4324c663.get(arg1_m7583b43b4324c663), arg1_m7583b43b4324c663)
         : arg2_m7583b43b4324c663;
   }

   public static BigDecimal getAsBigDecimal(JsonObject arg0_me457db569a39ba9d, String arg1_me457db569a39ba9d) {
      if (arg0_me457db569a39ba9d.has(arg1_me457db569a39ba9d)) {
         return convertToBigDecimal(arg0_me457db569a39ba9d.get(arg1_me457db569a39ba9d), arg1_me457db569a39ba9d);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_me457db569a39ba9d + ", expected to find a BigDecimal");
      }
   }

   public static <T> T fromJson(Gson arg0_md568c0cb36a25c8a, Reader arg1_md568c0cb36a25c8a, TypeToken<T> arg2_md568c0cb36a25c8a, boolean arg3_md568c0cb36a25c8a) {
      T local4_1_md568c0cb36a25c8a = fromNullableJson(arg0_md568c0cb36a25c8a, arg1_md568c0cb36a25c8a, arg2_md568c0cb36a25c8a, arg3_md568c0cb36a25c8a);
      if (local4_1_md568c0cb36a25c8a == null) {
         throw new JsonParseException("JSON data was null or empty");
      } else {
         return local4_1_md568c0cb36a25c8a;
      }
   }

   public static JsonArray parseArray(Reader arg0_m0768bb6f16b747e2) {
      return fromJson(GSON, arg0_m0768bb6f16b747e2, JsonArray.class, false);
   }

   public static JsonArray parseArray(String arg0_mc004390908d8ebc5) {
      return parseArray(new StringReader(arg0_mc004390908d8ebc5));
   }

   @Nullable
   public static <T> T fromNullableJson(
      Gson arg0_m59210faea7a9950f, Reader arg1_m59210faea7a9950f, Class<T> arg2_m59210faea7a9950f, boolean arg3_m59210faea7a9950f
   ) {
      try {
         JsonReader local4_1_m59210faea7a9950f = new JsonReader(arg1_m59210faea7a9950f);
         local4_1_m59210faea7a9950f.setLenient(arg3_m59210faea7a9950f);
         return arg0_m59210faea7a9950f.getAdapter(arg2_m59210faea7a9950f).read(local4_1_m59210faea7a9950f);
      } catch (IOException local4_4_m59210faea7a9950f) {
         throw new JsonParseException(local4_4_m59210faea7a9950f);
      }
   }

   public static double convertToDouble(JsonElement arg0_m38c7212567897677, String arg1_m38c7212567897677) {
      if (arg0_m38c7212567897677.isJsonPrimitive() && arg0_m38c7212567897677.getAsJsonPrimitive().isNumber()) {
         return arg0_m38c7212567897677.getAsDouble();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m38c7212567897677 + " to be a Double, was " + getType(arg0_m38c7212567897677));
      }
   }

   public static long getAsLong(JsonObject arg0_m808c3519492829de, String arg1_m808c3519492829de) {
      if (arg0_m808c3519492829de.has(arg1_m808c3519492829de)) {
         return convertToLong(arg0_m808c3519492829de.get(arg1_m808c3519492829de), arg1_m808c3519492829de);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m808c3519492829de + ", expected to find a Long");
      }
   }

   @Nullable
   @Contract("_,_,!null->!null;_,_,null->_")
   public static String getAsString(JsonObject arg0_m1b5524f3727a2673, String arg1_m1b5524f3727a2673, @Nullable String arg2_m1b5524f3727a2673) {
      return arg0_m1b5524f3727a2673.has(arg1_m1b5524f3727a2673)
         ? convertToString(arg0_m1b5524f3727a2673.get(arg1_m1b5524f3727a2673), arg1_m1b5524f3727a2673)
         : arg2_m1b5524f3727a2673;
   }

   public static short getAsShort(JsonObject arg0_mea3f119f8a132406, String arg1_mea3f119f8a132406) {
      if (arg0_mea3f119f8a132406.has(arg1_mea3f119f8a132406)) {
         return convertToShort(arg0_mea3f119f8a132406.get(arg1_mea3f119f8a132406), arg1_mea3f119f8a132406);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_mea3f119f8a132406 + ", expected to find a Short");
      }
   }

   public static char getAsCharacter(JsonObject arg0_md3a055a4041b99ca, String arg1_md3a055a4041b99ca) {
      if (arg0_md3a055a4041b99ca.has(arg1_md3a055a4041b99ca)) {
         return convertToCharacter(arg0_md3a055a4041b99ca.get(arg1_md3a055a4041b99ca), arg1_md3a055a4041b99ca);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_md3a055a4041b99ca + ", expected to find a Character");
      }
   }

   public static Holder<Item> getAsItem(JsonObject arg0_m7ac481c7a9a86506, String arg1_m7ac481c7a9a86506) {
      if (arg0_m7ac481c7a9a86506.has(arg1_m7ac481c7a9a86506)) {
         return convertToItem(arg0_m7ac481c7a9a86506.get(arg1_m7ac481c7a9a86506), arg1_m7ac481c7a9a86506);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m7ac481c7a9a86506 + ", expected to find an item");
      }
   }

   public static JsonArray getAsJsonArray(JsonObject arg0_m29a5db90494f34aa, String arg1_m29a5db90494f34aa) {
      if (arg0_m29a5db90494f34aa.has(arg1_m29a5db90494f34aa)) {
         return convertToJsonArray(arg0_m29a5db90494f34aa.get(arg1_m29a5db90494f34aa), arg1_m29a5db90494f34aa);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m29a5db90494f34aa + ", expected to find a JsonArray");
      }
   }

   public static float getAsFloat(JsonObject arg0_ma7b12f154f503e2d, String arg1_ma7b12f154f503e2d) {
      if (arg0_ma7b12f154f503e2d.has(arg1_ma7b12f154f503e2d)) {
         return convertToFloat(arg0_ma7b12f154f503e2d.get(arg1_ma7b12f154f503e2d), arg1_ma7b12f154f503e2d);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_ma7b12f154f503e2d + ", expected to find a Float");
      }
   }

   public static byte getAsByte(JsonObject arg0_m398fe2ce42bddd80, String arg1_m398fe2ce42bddd80, byte arg2_m398fe2ce42bddd80) {
      return arg0_m398fe2ce42bddd80.has(arg1_m398fe2ce42bddd80)
         ? convertToByte(arg0_m398fe2ce42bddd80.get(arg1_m398fe2ce42bddd80), arg1_m398fe2ce42bddd80)
         : arg2_m398fe2ce42bddd80;
   }

   @Nullable
   public static <T> T fromNullableJson(Gson arg0_m6e75e2cd45994ff4, String arg1_m6e75e2cd45994ff4, TypeToken<T> arg2_m6e75e2cd45994ff4) {
      return fromNullableJson(arg0_m6e75e2cd45994ff4, arg1_m6e75e2cd45994ff4, arg2_m6e75e2cd45994ff4, false);
   }

   public static boolean isObjectNode(JsonObject arg0_m78db66d376d1071d, String arg1_m78db66d376d1071d) {
      return !isValidNode(arg0_m78db66d376d1071d, arg1_m78db66d376d1071d) ? false : arg0_m78db66d376d1071d.get(arg1_m78db66d376d1071d).isJsonObject();
   }

   public static <T> T fromJson(Gson arg0_ma76d67c294e33374, String arg1_ma76d67c294e33374, Class<T> arg2_ma76d67c294e33374, boolean arg3_ma76d67c294e33374) {
      return fromJson(arg0_ma76d67c294e33374, new StringReader(arg1_ma76d67c294e33374), arg2_ma76d67c294e33374, arg3_ma76d67c294e33374);
   }

   public static long convertToLong(JsonElement arg0_mc59465c1c9e097a5, String arg1_mc59465c1c9e097a5) {
      if (arg0_mc59465c1c9e097a5.isJsonPrimitive() && arg0_mc59465c1c9e097a5.getAsJsonPrimitive().isNumber()) {
         return arg0_mc59465c1c9e097a5.getAsLong();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_mc59465c1c9e097a5 + " to be a Long, was " + getType(arg0_mc59465c1c9e097a5));
      }
   }

   public static BigDecimal getAsBigDecimal(JsonObject arg0_mf3c3fed402542bd4, String arg1_mf3c3fed402542bd4, BigDecimal arg2_mf3c3fed402542bd4) {
      return arg0_mf3c3fed402542bd4.has(arg1_mf3c3fed402542bd4)
         ? convertToBigDecimal(arg0_mf3c3fed402542bd4.get(arg1_mf3c3fed402542bd4), arg1_mf3c3fed402542bd4)
         : arg2_mf3c3fed402542bd4;
   }

   public static char getAsCharacter(JsonObject arg0_m9f4512fa475b738a, String arg1_m9f4512fa475b738a, char arg2_m9f4512fa475b738a) {
      return arg0_m9f4512fa475b738a.has(arg1_m9f4512fa475b738a)
         ? convertToCharacter(arg0_m9f4512fa475b738a.get(arg1_m9f4512fa475b738a), arg1_m9f4512fa475b738a)
         : arg2_m9f4512fa475b738a;
   }

   public static <T> T convertToObject(
      @Nullable JsonElement arg0_ma9c8e6cca98fa024,
      String arg1_ma9c8e6cca98fa024,
      JsonDeserializationContext arg2_ma9c8e6cca98fa024,
      Class<? extends T> arg3_ma9c8e6cca98fa024
   ) {
      if (arg0_ma9c8e6cca98fa024 != null) {
         return arg2_ma9c8e6cca98fa024.deserialize(arg0_ma9c8e6cca98fa024, arg3_ma9c8e6cca98fa024);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_ma9c8e6cca98fa024);
      }
   }

   public static boolean isNumberValue(JsonObject arg0_mf7b3cb4a62a06dea, String arg1_mf7b3cb4a62a06dea) {
      return !isValidPrimitive(arg0_mf7b3cb4a62a06dea, arg1_mf7b3cb4a62a06dea)
         ? false
         : arg0_mf7b3cb4a62a06dea.getAsJsonPrimitive(arg1_mf7b3cb4a62a06dea).isNumber();
   }

   public static JsonObject parse(Reader arg0_m8ca7dc021d460a5f, boolean arg1_m8ca7dc021d460a5f) {
      return fromJson(GSON, arg0_m8ca7dc021d460a5f, JsonObject.class, arg1_m8ca7dc021d460a5f);
   }

   public static boolean isStringValue(JsonObject arg0_m179501371e96113f, String arg1_m179501371e96113f) {
      return !isValidPrimitive(arg0_m179501371e96113f, arg1_m179501371e96113f)
         ? false
         : arg0_m179501371e96113f.getAsJsonPrimitive(arg1_m179501371e96113f).isString();
   }

   public static String getAsString(JsonObject arg0_m4e41e1703f8506e5, String arg1_m4e41e1703f8506e5) {
      if (arg0_m4e41e1703f8506e5.has(arg1_m4e41e1703f8506e5)) {
         return convertToString(arg0_m4e41e1703f8506e5.get(arg1_m4e41e1703f8506e5), arg1_m4e41e1703f8506e5);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m4e41e1703f8506e5 + ", expected to find a string");
      }
   }

   public static Holder<Item> convertToItem(JsonElement arg0_mbd4446560dbfbe27, String arg1_mbd4446560dbfbe27) {
      if (arg0_mbd4446560dbfbe27.isJsonPrimitive()) {
         String local2_1_mbd4446560dbfbe27 = arg0_mbd4446560dbfbe27.getAsString();
         return BuiltInRegistries.ITEM
            .get(ResourceLocation.parse(local2_1_mbd4446560dbfbe27))
            .orElseThrow(
               () -> new JsonSyntaxException("Expected " + arg1_mbd4446560dbfbe27 + " to be an item, was unknown string '" + local2_1_mbd4446560dbfbe27 + "'")
            );
      } else {
         throw new JsonSyntaxException("Expected " + arg1_mbd4446560dbfbe27 + " to be an item, was " + getType(arg0_mbd4446560dbfbe27));
      }
   }

   public static BigDecimal convertToBigDecimal(JsonElement arg0_mef43b97814d199e8, String arg1_mef43b97814d199e8) {
      if (arg0_mef43b97814d199e8.isJsonPrimitive() && arg0_mef43b97814d199e8.getAsJsonPrimitive().isNumber()) {
         return arg0_mef43b97814d199e8.getAsBigDecimal();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_mef43b97814d199e8 + " to be a BigDecimal, was " + getType(arg0_mef43b97814d199e8));
      }
   }

   public static short getAsShort(JsonObject arg0_maa0c005990719ef3, String arg1_maa0c005990719ef3, short arg2_maa0c005990719ef3) {
      return arg0_maa0c005990719ef3.has(arg1_maa0c005990719ef3)
         ? convertToShort(arg0_maa0c005990719ef3.get(arg1_maa0c005990719ef3), arg1_maa0c005990719ef3)
         : arg2_maa0c005990719ef3;
   }

   public static BigInteger convertToBigInteger(JsonElement arg0_m19742fe20eb58fa9, String arg1_m19742fe20eb58fa9) {
      if (arg0_m19742fe20eb58fa9.isJsonPrimitive() && arg0_m19742fe20eb58fa9.getAsJsonPrimitive().isNumber()) {
         return arg0_m19742fe20eb58fa9.getAsBigInteger();
      } else {
         throw new JsonSyntaxException("Expected " + arg1_m19742fe20eb58fa9 + " to be a BigInteger, was " + getType(arg0_m19742fe20eb58fa9));
      }
   }

   public static <T> T fromJson(Gson arg0_mfee9039db096d2dc, Reader arg1_mfee9039db096d2dc, TypeToken<T> arg2_mfee9039db096d2dc) {
      return fromJson(arg0_mfee9039db096d2dc, arg1_mfee9039db096d2dc, arg2_mfee9039db096d2dc, false);
   }

   public static int getAsInt(JsonObject arg0_m963abf1e362975cc, String arg1_m963abf1e362975cc) {
      if (arg0_m963abf1e362975cc.has(arg1_m963abf1e362975cc)) {
         return convertToInt(arg0_m963abf1e362975cc.get(arg1_m963abf1e362975cc), arg1_m963abf1e362975cc);
      } else {
         throw new JsonSyntaxException("Missing " + arg1_m963abf1e362975cc + ", expected to find a Int");
      }
   }
}

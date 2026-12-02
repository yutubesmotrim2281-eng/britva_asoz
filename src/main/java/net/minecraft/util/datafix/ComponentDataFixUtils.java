package net.minecraft.util.datafix;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.util.GsonHelper;

public class ComponentDataFixUtils {
   private static final String EMPTY_CONTENTS = createTextComponentJson("");

   public static <T> Dynamic<T> createTranslatableComponent(DynamicOps<T> arg0_mfd43312b2f67b819, String arg1_mfd43312b2f67b819) {
      JsonObject local2_1_mfd43312b2f67b819 = new JsonObject();
      local2_1_mfd43312b2f67b819.addProperty("translate", arg1_mfd43312b2f67b819);
      return new Dynamic<>(arg0_mfd43312b2f67b819, arg0_mfd43312b2f67b819.createString(GsonHelper.toStableString(local2_1_mfd43312b2f67b819)));
   }

   public static <T> Dynamic<T> wrapLiteralStringAsComponent(Dynamic<T> arg0_md1acd75f9fa1caea) {
      return DataFixUtils.orElse(
         arg0_md1acd75f9fa1caea.asString()
            .map(arg1_m8454750cbc470d56 -> createPlainTextComponent(arg0_md1acd75f9fa1caea.getOps(), arg1_m8454750cbc470d56))
            .result(),
         arg0_md1acd75f9fa1caea
      );
   }

   public static <T> Dynamic<T> createPlainTextComponent(DynamicOps<T> arg0_m5f49a980ec40358c, String arg1_m5f49a980ec40358c) {
      String local2_1_m5f49a980ec40358c = createTextComponentJson(arg1_m5f49a980ec40358c);
      return new Dynamic<>(arg0_m5f49a980ec40358c, arg0_m5f49a980ec40358c.createString(local2_1_m5f49a980ec40358c));
   }

   public static Optional<String> extractTranslationString(String arg0_m7893d1fe205de725) {
      try {
         JsonElement local1_1_m7893d1fe205de725 = JsonParser.parseString(arg0_m7893d1fe205de725);
         if (local1_1_m7893d1fe205de725.isJsonObject()) {
            JsonObject local2_2_m7893d1fe205de725 = local1_1_m7893d1fe205de725.getAsJsonObject();
            JsonElement local3_3_m7893d1fe205de725 = local2_2_m7893d1fe205de725.get("translate");
            if (local3_3_m7893d1fe205de725 != null && local3_3_m7893d1fe205de725.isJsonPrimitive()) {
               return Optional.of(local3_3_m7893d1fe205de725.getAsString());
            }
         }
      } catch (JsonParseException var4) {
      }

      return Optional.empty();
   }

   public static <T> Dynamic<T> createEmptyComponent(DynamicOps<T> arg0_m3f37f1de5ae68de7) {
      return new Dynamic<>(arg0_m3f37f1de5ae68de7, arg0_m3f37f1de5ae68de7.createString(EMPTY_CONTENTS));
   }

   public static Dynamic<?> rewriteFromLenient(Dynamic<?> arg0_m9a66f03e69d6dcd1) {
      Optional<String> local1_1_m9a66f03e69d6dcd1 = arg0_m9a66f03e69d6dcd1.asString().result();
      if (local1_1_m9a66f03e69d6dcd1.isEmpty()) {
         return arg0_m9a66f03e69d6dcd1;
      }

      String local2_3_m9a66f03e69d6dcd1 = local1_1_m9a66f03e69d6dcd1.get();
      if (!local2_3_m9a66f03e69d6dcd1.isEmpty() && !local2_3_m9a66f03e69d6dcd1.equals("null")) {
         char local3_4_m9a66f03e69d6dcd1 = local2_3_m9a66f03e69d6dcd1.charAt(0);
         char local4_5_m9a66f03e69d6dcd1 = local2_3_m9a66f03e69d6dcd1.charAt(local2_3_m9a66f03e69d6dcd1.length() - 1);
         if (local3_4_m9a66f03e69d6dcd1 == '"' && local4_5_m9a66f03e69d6dcd1 == '"'
            || local3_4_m9a66f03e69d6dcd1 == '{' && local4_5_m9a66f03e69d6dcd1 == '}'
            || local3_4_m9a66f03e69d6dcd1 == '[' && local4_5_m9a66f03e69d6dcd1 == ']') {
            try {
               JsonElement local5_9_m9a66f03e69d6dcd1 = JsonParser.parseString(local2_3_m9a66f03e69d6dcd1);
               if (local5_9_m9a66f03e69d6dcd1.isJsonPrimitive()) {
                  return createPlainTextComponent(arg0_m9a66f03e69d6dcd1.getOps(), local5_9_m9a66f03e69d6dcd1.getAsString());
               }

               return arg0_m9a66f03e69d6dcd1.createString(GsonHelper.toStableString(local5_9_m9a66f03e69d6dcd1));
            } catch (JsonParseException var6) {
            }
         }

         return createPlainTextComponent(arg0_m9a66f03e69d6dcd1.getOps(), local2_3_m9a66f03e69d6dcd1);
      } else {
         return createEmptyComponent(arg0_m9a66f03e69d6dcd1.getOps());
      }
   }

   private static String createTextComponentJson(String arg0_m131d77f4817e7559) {
      JsonObject local1_1_m131d77f4817e7559 = new JsonObject();
      local1_1_m131d77f4817e7559.addProperty("text", arg0_m131d77f4817e7559);
      return GsonHelper.toStableString(local1_1_m131d77f4817e7559);
   }
}

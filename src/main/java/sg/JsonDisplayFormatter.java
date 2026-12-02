package sg;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

public final class JsonDisplayFormatter {
   private static final String MORE_GROUPS_TEXT = "… и ещё группы";
   private static final String NULL_TEXT = "-";
   private static final String ARRAY_SEPARATOR = ", ";
   private static final String OBJECT_SEPARATOR = " · ";
   private static final String KEY_VALUE_SEPARATOR = ": ";
   private static final String NESTED_OPEN = "(";
   private static final String NESTED_CLOSE = ")";
   private static final String EMPTY_OBJECT_TEXT = "-";

   private JsonDisplayFormatter() {
   }

   public static int countItems(JsonElement element) {
      if (element == null || element.isJsonNull()) {
         return 0;
      }

      if (element.isJsonArray()) {
         return element.getAsJsonArray().size();
      }

      if (!element.isJsonObject()) {
         return 1;
      }

      JsonObject object = element.getAsJsonObject();
      if (!isGroupedObject(object)) {
         return 1;
      }

      int count = 0;

      for (Entry<String, JsonElement> entry : object.entrySet()) {
         count += countItems(entry.getValue());
      }

      return count;
   }

   public static List<String> toLines(JsonElement element, int limit) {
      List<String> lines = new ArrayList<>();
      if (element == null || element.isJsonNull()) {
         return lines;
      }

      if (element.isJsonArray()) {
         JsonArray array = element.getAsJsonArray();

         for (JsonElement arrayElement : array) {
            if (lines.size() >= limit) {
               lines.add("… и ещё " + (array.size() - limit));
               break;
            }

            lines.add(format(arrayElement));
         }

         return lines;
      } else {
         if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (isGroupedObject(object)) {
               for (Entry<String, JsonElement> group : object.entrySet()) {
                  if (lines.size() >= limit) {
                     lines.add(MORE_GROUPS_TEXT);
                     break;
                  }

                  lines.add("[" + group.getKey() + "]");

                  for (String line : toLines(
                     group.getValue(), Math.max(1, limit - lines.size())
                  )) {
                     lines.add("  " + line);
                  }
               }

               return lines;
            }
         }

         lines.add(format(element));
         return lines;
      }
   }

   private static boolean isGroupedObject(JsonObject object) {
      if (object.size() == 0) {
         return false;
      }

      for (Entry<String, JsonElement> entry : object.entrySet()) {
         JsonElement value = entry.getValue();
         if (!value.isJsonArray() && !value.isJsonObject()) {
            return false;
         }
      }

      return true;
   }

   private static String formatPrimitive(JsonPrimitive primitive) {
      if (!primitive.isNumber()) {
         return primitive.getAsString();
      }

      double number = primitive.getAsDouble();
      return number == Math.floor(number) && !Double.isInfinite(number)
         ? String.valueOf((long)number)
         : primitive.getAsString();
   }

   public static String format(JsonElement element) {
      if (element != null && !element.isJsonNull()) {
         if (element.isJsonPrimitive()) {
            return formatPrimitive(element.getAsJsonPrimitive());
         }

         if (element.isJsonArray()) {
            StringBuilder text = new StringBuilder();

            for (JsonElement value : element.getAsJsonArray()) {
               if (text.length() > 0) {
                  text.append(ARRAY_SEPARATOR);
               }

               text.append(format(value));
            }

            return text.toString();
         } else {
            StringBuilder text = new StringBuilder();

            for (Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
               JsonElement value = entry.getValue();
               if (!value.isJsonNull()) {
                  if (text.length() > 0) {
                     text.append(OBJECT_SEPARATOR);
                  }

                  text.append(entry.getKey()).append(KEY_VALUE_SEPARATOR);
                  if (value.isJsonPrimitive()) {
                     text.append(formatPrimitive(value.getAsJsonPrimitive()));
                  } else {
                     text.append(NESTED_OPEN).append(format(value)).append(NESTED_CLOSE);
                  }
               }
            }

            return text.length() == 0 ? EMPTY_OBJECT_TEXT : text.toString();
         }
      } else {
         return NULL_TEXT;
      }
   }
}

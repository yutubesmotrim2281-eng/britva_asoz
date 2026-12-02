package sg;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

final class OrderedPropertiesParser {
   private static final String PROPERTIES_READ_ERROR = "Не читается properties пака";
   private static final String WHITESPACE_PATTERN = "\\s+";

   static List<String> splitWords(String value) {
      List<String> words = new ArrayList<>();

      for (String word : value.trim().split(WHITESPACE_PATTERN)) {
         if (!word.isEmpty()) {
            words.add(word);
         }
      }

      return words;
   }

   static Map<String, String> parseOrdered(String source) {
      final LinkedHashMap<String, String> orderedProperties = new LinkedHashMap<>();
      Properties properties = new Properties() {
         @Override
         public synchronized Object put(Object key, Object value) {
            orderedProperties.put(String.valueOf(key), String.valueOf(value));
            return super.put(key, value);
         }
      };

      try {
         properties.load(new StringReader(source));
         return orderedProperties;
      } catch (IOException readFailure) {
         throw new IllegalStateException(PROPERTIES_READ_ERROR, readFailure);
      }
   }

   private OrderedPropertiesParser() {
   }
}

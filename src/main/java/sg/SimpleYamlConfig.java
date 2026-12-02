package sg;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SimpleYamlConfig {
   private final Map<String, Object> values;
   private static final String LINE_SPLIT_PATTERN = "\r?\n";
   private static final String PATH_SPLIT_PATTERN = "\\.";
   private static final long LONG_PARSE_FAILURE = Long.MIN_VALUE;
   private static final long LONG_FAILURE_SENTINEL = Long.MIN_VALUE;
   private static final String NUMBER_SPACING_PATTERN = "[\\s\\u00A0\\u202F]";
   private static final String TRUE_TOKEN = "true";
   private static final String YES_TOKEN = "yes";
   private static final String ON_TOKEN = "on";
   private static final String RUSSIAN_TRUE_TOKEN = "да";
   private static final String FALSE_TOKEN = "false";
   private static final String NO_TOKEN = "no";
   private static final String OFF_TOKEN = "off";
   private static final String RUSSIAN_FALSE_TOKEN = "нет";

   public static sg.SimpleYamlConfig load(File file) {
      if (file != null && file.isFile()) {
         try {
            return parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
         } catch (Throwable loadFailure) {
            return empty();
         }
      } else {
         return empty();
      }
   }

   public List<String> stringList(String path) {
      Object rawValue = this.lookup(path);
      if (rawValue instanceof List<?> listValue) {
         List<String> strings = new ArrayList<>(listValue.size());

         for (Object listElement : listValue) {
            if (listElement != null) {
               strings.add(String.valueOf(listElement));
            }
         }

         return Collections.unmodifiableList(strings);
      } else {
         return rawValue instanceof String singleValue && !singleValue.isEmpty()
            ? Collections.singletonList(singleValue)
            : Collections.emptyList();
      }
   }

   public static sg.SimpleYamlConfig empty() {
      return new sg.SimpleYamlConfig(new LinkedHashMap<>());
   }

   public long longValue(String path, long defaultValue) {
      if (this.lookup(path) instanceof String textValue) {
         long parsedValue = sg.MagnitudeNumberParser.parseOrDefault(textValue, LONG_PARSE_FAILURE);
         return parsedValue == LONG_FAILURE_SENTINEL ? defaultValue : parsedValue;
      } else {
         return defaultValue;
      }
   }

   public boolean booleanValue(String path, boolean defaultValue) {
      if (this.lookup(path) instanceof String textValue) {
         String booleanToken = textValue.trim().toLowerCase();
         if (booleanToken.equals(TRUE_TOKEN) || booleanToken.equals(YES_TOKEN) || booleanToken.equals(ON_TOKEN) || booleanToken.equals(RUSSIAN_TRUE_TOKEN)) {
            return true;
         } else {
            return !booleanToken.equals(FALSE_TOKEN) && !booleanToken.equals(NO_TOKEN) && !booleanToken.equals(OFF_TOKEN) && !booleanToken.equals(RUSSIAN_FALSE_TOKEN) ? defaultValue : false;
         }
      } else {
         return defaultValue;
      }
   }

   public static sg.SimpleYamlConfig parse(String text) {
      Map<String, Object> rootValues = new LinkedHashMap<>();
      if (text != null && !text.isEmpty()) {
         Deque<sg.SimpleYamlConfig.Frame> frames = new ArrayDeque<>();
         frames.push(new sg.SimpleYamlConfig.Frame(0, rootValues));
         String pendingKey = null;
         int pendingIndent = -1;

         for (String line : text.split(LINE_SPLIT_PATTERN, -1)) {
            int indent = indentWidth(line);
            String content = stripComment(line.trim());
            if (!content.isEmpty()) {
               if (content.charAt(0) != '-' || content.length() != 1 && content.charAt(1) != ' '
                  )
                {
                  while (frames.size() > 1 && frames.peek().indent > indent) {
                     frames.pop();
                  }

                  if (pendingKey != null) {
                     if (indent > pendingIndent) {
                        Map<String, Object> nestedValues = new LinkedHashMap<>();
                        frames.peek().values.put(pendingKey, nestedValues);
                        frames.push(new sg.SimpleYamlConfig.Frame(indent, nestedValues));
                     }

                     pendingKey = null;
                  }

                  int colonIndex = findUnquotedColon(content);
                  if (colonIndex >= 0) {
                     String key = content.substring(0, colonIndex).trim();
                     String value = content.substring(colonIndex + 1).trim();
                     if (!key.isEmpty()) {
                        if (value.isEmpty()) {
                           pendingKey = key;
                           pendingIndent = indent;
                        } else {
                           frames.peek().values.put(key, unquote(value));
                        }
                     }
                  }
               } else if (pendingKey != null) {
                  Map<String, Object> listParent = frames.peek().values;
                  List<String> listValues;
                  if (listParent.get(pendingKey) instanceof List<?> existingList) {
                     List<String> existingStringList = (List<String>)existingList;
                     listValues = existingStringList;
                  } else {
                     listValues = new ArrayList<>();
                     listParent.put(pendingKey, listValues);
                  }

                  listValues.add(unquote(content.substring(1).trim()));
               }
            }
         }

         return new sg.SimpleYamlConfig(rootValues);
      } else {
         return new sg.SimpleYamlConfig(rootValues);
      }
   }

   public double doubleValue(String path, double defaultValue) {
      if (this.lookup(path) instanceof String textValue) {
         try {
            return Double.parseDouble(textValue.replace(',', '.').replaceAll(NUMBER_SPACING_PATTERN, ""));
         } catch (NumberFormatException invalidNumber) {
            return defaultValue;
         }
      } else {
         return defaultValue;
      }
   }

   private static String stripComment(String line) {
      char quote = 0;

      for (int characterIndex = 0; characterIndex < line.length(); characterIndex++) {
         char character = line.charAt(characterIndex);
         if (quote != 0) {
            if (character == quote) {
               quote = 0;
            }
         } else if (character == '"' || character == '\'') {
            quote = character;
         } else if (character == '#'
            && (characterIndex == 0 || line.charAt(characterIndex - 1) == ' ')) {
            return line.substring(0, characterIndex).trim();
         }
      }

      return line;
   }

   private SimpleYamlConfig(Map<String, Object> values) {
      this.values = values;
   }

   private Object lookup(String path) {
      if (path != null && !path.isEmpty()) {
         Object currentValue = this.values;

         for (String pathSegment : path.split(PATH_SPLIT_PATTERN)) {
            if (!(currentValue instanceof Map<?, ?> currentMap)) {
               return null;
            }

            currentValue = currentMap.get(pathSegment);
            if (currentValue == null) {
               return null;
            }
         }

         return currentValue;
      } else {
         return null;
      }
   }

   private static String unquote(String value) {
      if (value.length() >= 2) {
         char firstCharacter = value.charAt(0);
         char lastCharacter = value.charAt(value.length() - 1);
         if (firstCharacter == '"' && lastCharacter == '"' || firstCharacter == '\'' && lastCharacter == '\''
            )
          {
            return value.substring(1, value.length() - 1);
         }
      }

      return value;
   }

   public boolean contains(String path) {
      return this.lookup(path) != null;
   }

   private static int findUnquotedColon(String line) {
      char quote = 0;

      for (int characterIndex = 0; characterIndex < line.length(); characterIndex++) {
         char character = line.charAt(characterIndex);
         if (quote != 0) {
            if (character == quote) {
               quote = 0;
            }
         } else if (character != '"' && character != '\'') {
            if (character == ':') {
               return characterIndex;
            }
         } else {
            quote = character;
         }
      }

      return -1;
   }

   private static int indentWidth(String line) {
      int indent = 0;

      for (int characterIndex = 0; characterIndex < line.length(); characterIndex++) {
         char character = line.charAt(characterIndex);
         if (character == ' ') {
            indent++;
         } else {
            if (character != '\t') {
               break;
            }

            indent += 2;
         }
      }

      return indent;
   }

   public String stringValue(String path, String defaultValue) {
      return this.lookup(path) instanceof String textValue && !textValue.isEmpty()
         ? textValue
         : defaultValue;
   }

   private static final class Frame {
      final int indent;
      final Map<String, Object> values;

      Frame(int indent, Map<String, Object> values) {
         this.indent = indent;
         this.values = values;
      }
   }
}

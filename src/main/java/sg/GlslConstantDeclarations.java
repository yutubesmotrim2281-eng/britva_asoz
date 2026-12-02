package sg;

import java.util.LinkedHashMap;
import java.util.Map;

final class GlslConstantDeclarations {
   private final Map<String, String> values = new LinkedHashMap<>();
   private static final String LINE_SPLIT_PATTERN = "\\R";
   private static final String CONST_PREFIX = "const";
   private static final String CONST_DECLARATION_PREFIX = "const";
   private static final String LOWERCASE_FLOAT_SUFFIX = "f";
   private static final String UPPERCASE_FLOAT_SUFFIX = "F";
   private static final String TRUE_TOKEN = "true";
   private static final String VECTOR_COMPONENT_SEPARATOR = ",";
   private static final String LOWERCASE_VECTOR_FLOAT_SUFFIX = "f";
   private static final String UPPERCASE_VECTOR_FLOAT_SUFFIX = "F";
   private static final String INT_TYPE = "int";
   private static final String FLOAT_TYPE = "float";
   private static final String VECTOR2_TYPE = "vec2";
   private static final String INTEGER_VECTOR3_TYPE = "ivec3";
   private static final String VECTOR4_TYPE = "vec4";
   private static final String BOOLEAN_TYPE = "bool";

   float[] getVector4(String name, float[] fallback) {
      String value = this.values.get(name);
      if (value == null) {
         return fallback;
      }

      int openIndex = value.indexOf(40);
      int closeIndex = value.lastIndexOf(41);
      if (openIndex >= 0 && closeIndex >= openIndex) {
         String[] components = value.substring(openIndex + 1, closeIndex).split(VECTOR_COMPONENT_SEPARATOR);
         float[] vector = new float[4];

         try {
            for (int componentIndex = 0; componentIndex < vector.length; componentIndex++) {
               String component = (componentIndex < components.length
                     ? components[componentIndex]
                     : components[components.length - 1])
                  .trim();
               if (component.endsWith(LOWERCASE_VECTOR_FLOAT_SUFFIX) || component.endsWith(UPPERCASE_VECTOR_FLOAT_SUFFIX)) {
                  component = component.substring(0, component.length() - 1);
               }

               vector[componentIndex] = Float.parseFloat(component);
            }

            return vector;
         } catch (NumberFormatException invalidComponent) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   int getInt(String name, int fallback) {
      String value = this.values.get(name);

      try {
         return value == null ? fallback : Integer.parseInt(value.trim());
      } catch (NumberFormatException invalidValue) {
         return fallback;
      }
   }

   void scan(String source) {
      if (source != null) {
         for (String line : source.split(LINE_SPLIT_PATTERN)) {
            String trimmedLine = line.trim();
            if (trimmedLine.startsWith(CONST_PREFIX) && trimmedLine.indexOf(61) > 0 && trimmedLine.indexOf(59) > 0) {
               String declaration = trimmedLine.substring(CONST_DECLARATION_PREFIX.length());
               if (!declaration.isEmpty() && Character.isWhitespace(declaration.charAt(0))) {
                  declaration = declaration.trim();
                  String type = declarationType(declaration);
                  if (type != null) {
                     declaration = declaration.substring(type.length());
                     if (!declaration.isEmpty() && Character.isWhitespace(declaration.charAt(0))) {
                        int assignmentIndex = declaration.indexOf(61);
                        String name = declaration.substring(0, assignmentIndex).trim();
                        String value = declaration.substring(
                              assignmentIndex + 1, declaration.indexOf(59, assignmentIndex)
                           )
                           .trim();
                        if (isIdentifier(name)) {
                           this.values.put(name, value);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   String getString(String name, String fallback) {
      return this.values.getOrDefault(name, fallback);
   }

   private static String declarationType(String declaration) {
      for (String type : new String[]{INT_TYPE, FLOAT_TYPE, VECTOR2_TYPE, INTEGER_VECTOR3_TYPE, VECTOR4_TYPE, BOOLEAN_TYPE}) {
         if (declaration.startsWith(type)) {
            return type;
         }
      }

      return null;
   }

   float getFloat(String name, float fallback) {
      String value = this.values.get(name);
      if (value == null) {
         return fallback;
      }

      try {
         String number = value.trim();
         if (number.endsWith(LOWERCASE_FLOAT_SUFFIX) || number.endsWith(UPPERCASE_FLOAT_SUFFIX)) {
            number = number.substring(0, number.length() - 1);
         }

         return Float.parseFloat(number);
      } catch (NumberFormatException invalidValue) {
         return fallback;
      }
   }

   boolean getBoolean(String name, boolean fallback) {
      String value = this.values.get(name);
      return value == null ? fallback : value.trim().equalsIgnoreCase(TRUE_TOKEN);
   }

   private static boolean isIdentifier(String name) {
      if (name.isEmpty()) {
         return false;
      }

      for (int characterIndex = 0; characterIndex < name.length(); characterIndex++) {
         char character = name.charAt(characterIndex);
         if (!Character.isLetterOrDigit(character) && character != '_') {
            return false;
         }
      }

      return true;
   }

   boolean contains(String name) {
      return this.values.containsKey(name);
   }
}

package sg;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

record ComputeProgramSource(String name, String source, int[] groups, float[] relative) {
   private static final Pattern GROUPS = Pattern.compile("const\\s+ivec3\\s+workGroups\\s*=\\s*ivec3\\s*\\(([^)]*)\\)");
   private static final Pattern RENDER = Pattern.compile("const\\s+vec2\\s+workGroupsRender\\s*=\\s*vec2\\s*\\(([^)]*)\\)");

   static sg.ComputeProgramSource of(String name, String source) {
      return new sg.ComputeProgramSource(name, source, groups(source), relative(source));
   }

   private static int[] groups(String source) {
      Matcher matcher = GROUPS.matcher(source);
      if (!matcher.find()) {
         return null;
      }

      String[] components = matcher.group(1).split(",");

      try {
         if (components.length == 1) {
            int groupCount = (int)Float.parseFloat(components[0].trim());
            return new int[]{groupCount, groupCount, groupCount};
         } else {
            return components.length < 3
               ? null
               : new int[]{
                  (int)Float.parseFloat(components[0].trim()),
                  (int)Float.parseFloat(components[1].trim()),
                  (int)Float.parseFloat(components[2].trim())
               };
         }
      } catch (NumberFormatException invalidGroups) {
         return null;
      }
   }

   private static float[] relative(String source) {
      Matcher matcher = RENDER.matcher(source);
      if (!matcher.find()) {
         return null;
      }

      String[] components = matcher.group(1).split(",");

      try {
         if (components.length == 1) {
            float relativeScale = Float.parseFloat(components[0].trim());
            return new float[]{relativeScale, relativeScale};
         } else {
            return components.length < 2
               ? null
               : new float[]{Float.parseFloat(components[0].trim()), Float.parseFloat(components[1].trim())};
         }
      } catch (NumberFormatException invalidRelativeGroups) {
         return null;
      }
   }
}

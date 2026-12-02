package sg;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;

public final class ShaderVideoSettings {
   public static final float[] RESOLUTION_MULTIPLIERS = new float[]{
      sg.ShaderVideoSettings.RESOLUTION_SCALE_HALF,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_THREE_FIFTHS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_TWO_THIRDS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_THREE_QUARTERS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_FIVE_SIXTHS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_NINE_TENTHS,
      1.0F,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_SEVEN_SIXTHS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_FOUR_THIRDS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_THREE_HALVES,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_FIVE_THIRDS,
      sg.ShaderVideoSettings.RESOLUTION_SCALE_NINE_FIFTHS,
      2.0F
   };
   private static final String[] RESOLUTION_LABELS = new String[]{
      sg.ShaderVideoSettings.RESOLUTION_LABEL_HALF,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_THREE_FIFTHS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_TWO_THIRDS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_THREE_QUARTERS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_FIVE_SIXTHS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_NINE_TENTHS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_UNIT,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_SEVEN_SIXTHS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_FOUR_THIRDS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_THREE_HALVES,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_FIVE_THIRDS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_NINE_FIFTHS,
      sg.ShaderVideoSettings.RESOLUTION_LABEL_DOUBLE
   };
   public static final float[] HAND_DEPTH_MULTIPLIERS = new float[]{sg.ShaderVideoSettings.HAND_DEPTH_HALF, sg.ShaderVideoSettings.HAND_DEPTH_UNIT, sg.ShaderVideoSettings.HAND_DEPTH_DOUBLE};
   private static final String[] HAND_DEPTH_LABELS = new String[]{sg.ShaderVideoSettings.HAND_DEPTH_LABEL_HALF, sg.ShaderVideoSettings.HAND_DEPTH_LABEL_UNIT, sg.ShaderVideoSettings.HAND_DEPTH_LABEL_DOUBLE};
   private static final String HAND_DEPTH_PROPERTY = "handDepthMul";
   private static final String RENDER_RESOLUTION_PROPERTY = "renderResMul";
   private static final String SHADOW_RESOLUTION_PROPERTY = "shadowResMul";
   private static float renderResolutionMultiplier = 1.0F;
   private static float shadowResolutionMultiplier = 1.0F;
   private static float handDepthMultiplier = sg.ShaderVideoSettings.HAND_DEPTH_INITIAL_DEFAULT;
   private static boolean loaded;
   private static final String MULTIPLIER_FORMAT = "%.7f";
   private static final String CLIENT_DIRECTORY = "britva";
   private static final String SETTINGS_FILENAME = "shaders-video.txt";
   private static final String LINE_SPLIT_PATTERN = "\\R";
   private static final String RENDER_RESOLUTION_LOAD_KEY = "renderResMul";
   private static final String SHADOW_RESOLUTION_LOAD_KEY = "shadowResMul";
   private static final String HAND_DEPTH_LOAD_KEY = "handDepthMul";
   private static final float HAND_DEPTH_PARSE_DEFAULT = 0.125F;
   private static final float HAND_DEPTH_RESET_DEFAULT = 0.125F;
   private static final String RENDER_RESOLUTION_SAVE_KEY = "renderResMul";
   private static final String SHADOW_RESOLUTION_SAVE_KEY = "shadowResMul";
   private static final String HAND_DEPTH_SAVE_KEY = "handDepthMul";
   private static final float RESOLUTION_SCALE_HALF = 0.5F;
   private static final float RESOLUTION_SCALE_THREE_FIFTHS = 0.6F;
   private static final float RESOLUTION_SCALE_TWO_THIRDS = 0.6666667F;
   private static final float RESOLUTION_SCALE_THREE_QUARTERS = 0.75F;
   private static final float RESOLUTION_SCALE_FIVE_SIXTHS = 0.8333333F;
   private static final float RESOLUTION_SCALE_NINE_TENTHS = 0.9F;
   private static final float RESOLUTION_SCALE_SEVEN_SIXTHS = 1.1666666F;
   private static final float RESOLUTION_SCALE_FOUR_THIRDS = 1.3333334F;
   private static final float RESOLUTION_SCALE_THREE_HALVES = 1.5F;
   private static final float RESOLUTION_SCALE_FIVE_THIRDS = 1.6666666F;
   private static final float RESOLUTION_SCALE_NINE_FIFTHS = 1.8F;
   private static final String RESOLUTION_LABEL_HALF = "0.5x";
   private static final String RESOLUTION_LABEL_THREE_FIFTHS = "0.6x";
   private static final String RESOLUTION_LABEL_TWO_THIRDS = "0.66x";
   private static final String RESOLUTION_LABEL_THREE_QUARTERS = "0.75x";
   private static final String RESOLUTION_LABEL_FIVE_SIXTHS = "0.83x";
   private static final String RESOLUTION_LABEL_NINE_TENTHS = "0.9x";
   private static final String RESOLUTION_LABEL_UNIT = "1x";
   private static final String RESOLUTION_LABEL_SEVEN_SIXTHS = "1.16x";
   private static final String RESOLUTION_LABEL_FOUR_THIRDS = "1.33x";
   private static final String RESOLUTION_LABEL_THREE_HALVES = "1.5x";
   private static final String RESOLUTION_LABEL_FIVE_THIRDS = "1.66x";
   private static final String RESOLUTION_LABEL_NINE_FIFTHS = "1.8x";
   private static final String RESOLUTION_LABEL_DOUBLE = "2x";
   private static final float HAND_DEPTH_HALF = 0.0625F;
   private static final float HAND_DEPTH_UNIT = 0.125F;
   private static final float HAND_DEPTH_DOUBLE = 0.25F;
   private static final String HAND_DEPTH_LABEL_HALF = "0.5x";
   private static final String HAND_DEPTH_LABEL_UNIT = "1x";
   private static final String HAND_DEPTH_LABEL_DOUBLE = "2x";
   private static final float HAND_DEPTH_INITIAL_DEFAULT = 0.125F;

   public static float renderResolutionMultiplier() {
      loadOnce();
      return renderResolutionMultiplier;
   }

   public static String resolutionLabel(float multiplier) {
      int index = resolutionIndex(multiplier);
      return RESOLUTION_LABELS[index];
   }

   private static void loadOnce() {
      if (!loaded) {
         loaded = true;

         try {
            Path path = settingsPath();
            if (!Files.isRegularFile(path)) {
               return;
            }

            for (String line : Files.readString(path, StandardCharsets.UTF_8).split(LINE_SPLIT_PATTERN)) {
               int separatorIndex = line.indexOf(61);
               if (separatorIndex > 0) {
                  String key = line.substring(0, separatorIndex).trim();
                  float multiplier = parseResolutionMultiplier(line.substring(separatorIndex + 1).trim());
                  if (key.equals(RENDER_RESOLUTION_LOAD_KEY)) {
                     renderResolutionMultiplier = multiplier;
                  } else if (key.equals(SHADOW_RESOLUTION_LOAD_KEY)) {
                     shadowResolutionMultiplier = multiplier;
                  } else if (key.equals(HAND_DEPTH_LOAD_KEY)) {
                     handDepthMultiplier = HAND_DEPTH_MULTIPLIERS[closestIndex(HAND_DEPTH_MULTIPLIERS, parseFloatOrDefault(line.substring(separatorIndex + 1).trim(), HAND_DEPTH_PARSE_DEFAULT))];
                  }
               }
            }
         } catch (IOException | RuntimeException loadFailure) {
            renderResolutionMultiplier = 1.0F;
            shadowResolutionMultiplier = 1.0F;
            handDepthMultiplier = HAND_DEPTH_RESET_DEFAULT;
         }
      }
   }

   private ShaderVideoSettings() {
   }

   private static void save() {
      Map<String, String> properties = new LinkedHashMap<>();
      properties.put(RENDER_RESOLUTION_SAVE_KEY, formatMultiplier(renderResolutionMultiplier));
      properties.put(SHADOW_RESOLUTION_SAVE_KEY, formatMultiplier(shadowResolutionMultiplier));
      properties.put(HAND_DEPTH_SAVE_KEY, formatMultiplier(handDepthMultiplier));
      StringBuilder contents = new StringBuilder();
      properties.forEach(
         (key, value) -> contents.append(key)
            .append('=')
            .append(value)
            .append('\n')
      );

      try {
         Path path = settingsPath();
         Files.createDirectories(path.getParent());
         Files.writeString(path, contents.toString(), StandardCharsets.UTF_8);
      } catch (IOException writeFailure) {
      }
   }

   public static float shadowResolutionMultiplier() {
      loadOnce();
      return shadowResolutionMultiplier;
   }

   public static List<String> resolutionValues() {
      List<String> values = new ArrayList<>();

      for (float multiplier : RESOLUTION_MULTIPLIERS) {
         values.add(formatMultiplier(multiplier));
      }

      return values;
   }

   public static void setShadowResolutionMultiplier(float multiplier) {
      loadOnce();
      if (shadowResolutionMultiplier != multiplier) {
         shadowResolutionMultiplier = multiplier;
         save();
         reloadShadersAndChunks();
      }
   }

   public static void setRenderResolutionMultiplier(float multiplier) {
      loadOnce();
      if (renderResolutionMultiplier != multiplier) {
         renderResolutionMultiplier = multiplier;
         save();
         reloadShadersAndChunks();
      }
   }

   private static int closestIndex(float[] values, float target) {
      int closestIndex = 0;

      for (int index = 1; index < values.length; index++) {
         if (Math.abs(values[index] - target)
            < Math.abs(values[closestIndex] - target)) {
            closestIndex = index;
         }
      }

      return closestIndex;
   }

   public static void setHandDepthMultiplier(float multiplier) {
      loadOnce();
      if (handDepthMultiplier != multiplier) {
         handDepthMultiplier = multiplier;
         save();
         reloadShadersAndChunks();
      }
   }

   public static String handDepthLabel(float multiplier) {
      return HAND_DEPTH_LABELS[closestIndex(HAND_DEPTH_MULTIPLIERS, multiplier)];
   }

   static int scaledRenderDimension(int pixels) {
      return Math.max(1, Math.round(pixels * renderResolutionMultiplier()));
   }

   private static int resolutionIndex(float multiplier) {
      return closestIndex(RESOLUTION_MULTIPLIERS, multiplier);
   }

   private static void reloadShadersAndChunks() {
      sg.ShaderPackManager.closePack();
      Minecraft.getInstance().levelRenderer.allChanged();
   }

   private static float parseResolutionMultiplier(String value) {
      try {
         float multiplier = Float.parseFloat(value);
         return RESOLUTION_MULTIPLIERS[resolutionIndex(multiplier)];
      } catch (NumberFormatException parseFailure) {
         return 1.0F;
      }
   }

   public static String formatMultiplier(float multiplier) {
      return String.format(Locale.ROOT, MULTIPLIER_FORMAT, multiplier);
   }

   private static float parseFloatOrDefault(String value, float defaultValue) {
      try {
         return Float.parseFloat(value);
      } catch (NumberFormatException parseFailure) {
         return defaultValue;
      }
   }

   public static float handDepthMultiplier() {
      loadOnce();
      return handDepthMultiplier;
   }

   private static Path settingsPath() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(CLIENT_DIRECTORY).resolve(SETTINGS_FILENAME);
   }
}

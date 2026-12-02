package baritone.api.utils;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;

public class SettingsUtil {
   public static final String SETTINGS_DEFAULT_NAME = "settings.txt";
   private static final Pattern SETTING_PATTERN = Pattern.compile("^(?<setting>[^ ]+) +(?<value>.+)");

   public static synchronized void save(Settings arg0_m352738941e157b5b) {
      try (BufferedWriter local1_1_m352738941e157b5b = Files.newBufferedWriter(settingsByName("settings.txt"))) {
         for (Settings.Setting local3_3_m352738941e157b5b : modifiedSettings(arg0_m352738941e157b5b)) {
            local1_1_m352738941e157b5b.write(settingToString(local3_3_m352738941e157b5b) + "\n");
         }
      } catch (Exception local1_13_m352738941e157b5b) {
         Helper.HELPER.logDirect("Exception thrown while saving Baritone settings!");
         local1_13_m352738941e157b5b.printStackTrace();
      }
   }

   public static void parseAndApply(Settings arg0_mb0d360d1f252b18e, String arg1_mb0d360d1f252b18e, String arg2_mb0d360d1f252b18e) throws IllegalStateException, NumberFormatException {
      Settings.Setting local3_1_mb0d360d1f252b18e = arg0_mb0d360d1f252b18e.byLowerName.get(arg1_mb0d360d1f252b18e);
      if (local3_1_mb0d360d1f252b18e == null) {
         throw new IllegalStateException("No setting by that name");
      }

      Class local4_3_mb0d360d1f252b18e = local3_1_mb0d360d1f252b18e.getValueClass();
      SettingsUtil.ISettingParser local5_4_mb0d360d1f252b18e = SettingsUtil.Parser.getParser(local3_1_mb0d360d1f252b18e.getType());
      Object local6_5_mb0d360d1f252b18e = local5_4_mb0d360d1f252b18e.parse(local3_1_mb0d360d1f252b18e.getType(), arg2_mb0d360d1f252b18e);
      if (!local4_3_mb0d360d1f252b18e.isInstance(local6_5_mb0d360d1f252b18e)) {
         throw new IllegalStateException(
            local5_4_mb0d360d1f252b18e
               + " parser returned incorrect type, expected "
               + local4_3_mb0d360d1f252b18e
               + " got "
               + local6_5_mb0d360d1f252b18e
               + " which is "
               + local6_5_mb0d360d1f252b18e.getClass()
         );
      }

      local3_1_mb0d360d1f252b18e.value = local6_5_mb0d360d1f252b18e;
   }

   public static String settingTypeToString(Settings.Setting arg0_me528b8518cc18323) {
      return arg0_me528b8518cc18323.getType().getTypeName().replaceAll("(?:\\w+\\.)+(\\w+)", "$1");
   }

   public static String settingValueToString(Settings.Setting arg0_m1e7515c1d5618b4e) throws IllegalArgumentException {
      return settingValueToString(arg0_m1e7515c1d5618b4e, arg0_m1e7515c1d5618b4e.value);
   }

   private static void forEachLine(Path arg0_mf5870d26cb12163f, Consumer<String> arg1_mf5870d26cb12163f) throws IOException {
      String local3_2_mf5870d26cb12163f;
      try (BufferedReader local2_1_mf5870d26cb12163f = Files.newBufferedReader(arg0_mf5870d26cb12163f)) {
         while ((local3_2_mf5870d26cb12163f = local2_1_mf5870d26cb12163f.readLine()) != null) {
            if (!local3_2_mf5870d26cb12163f.isEmpty() && !isComment(local3_2_mf5870d26cb12163f)) {
               arg1_mf5870d26cb12163f.accept(local3_2_mf5870d26cb12163f);
            }
         }
      }
   }

   public static String settingDefaultToString(Settings.Setting arg0_ma94bf8cc4cbd2291) throws IllegalArgumentException {
      return settingValueToString(arg0_ma94bf8cc4cbd2291, arg0_ma94bf8cc4cbd2291.defaultValue);
   }

   public static void readAndApply(Settings arg0_m2af03bd6ee706963, String arg1_m2af03bd6ee706963) {
      try {
         forEachLine(settingsByName(arg1_m2af03bd6ee706963), arg1_mf19006547988ccef -> {
            Matcher local2_1_mf19006547988ccef = SETTING_PATTERN.matcher(arg1_mf19006547988ccef);
            if (!local2_1_mf19006547988ccef.matches()) {
               Helper.HELPER.logDirect("Invalid syntax in setting file: " + arg1_mf19006547988ccef);
            } else {
               String local3_3_mf19006547988ccef = local2_1_mf19006547988ccef.group("setting").toLowerCase();
               String local4_4_mf19006547988ccef = local2_1_mf19006547988ccef.group("value");
               if ("allowjumpat256".equals(local3_3_mf19006547988ccef)) {
                  local3_3_mf19006547988ccef = "allowjumpatbuildlimit";
               }

               try {
                  parseAndApply(arg0_m2af03bd6ee706963, local3_3_mf19006547988ccef, local4_4_mf19006547988ccef);
               } catch (Exception local5_8_mf19006547988ccef) {
                  Helper.HELPER.logDirect("Unable to parse line " + arg1_mf19006547988ccef);
                  local5_8_mf19006547988ccef.printStackTrace();
               }
            }
         });
      } catch (NoSuchFileException local2_3_m2af03bd6ee706963) {
         Helper.HELPER.logDirect("Baritone settings file not found, resetting.");
      } catch (Exception local2_6_m2af03bd6ee706963) {
         Helper.HELPER.logDirect("Exception while reading Baritone settings, some settings may be reset to default values!");
         local2_6_m2af03bd6ee706963.printStackTrace();
      }
   }

   @Deprecated
   public static boolean javaOnlySetting(Settings.Setting arg0_m6e7b11efe993fc72) {
      return arg0_m6e7b11efe993fc72.isJavaOnly();
   }

   public static List<Settings.Setting> modifiedSettings(Settings arg0_m6d4227bd2a181f42) {
      List<Settings.Setting> local1_1_m6d4227bd2a181f42 = new ArrayList<>();

      for (baritone.api.Settings.Setting<?> local3_3_m6d4227bd2a181f42 : arg0_m6d4227bd2a181f42.allSettings) {
         if (local3_3_m6d4227bd2a181f42.value == null) {
            System.out.println("NULL SETTING?" + local3_3_m6d4227bd2a181f42.getName());
         } else if (!local3_3_m6d4227bd2a181f42.isJavaOnly() && local3_3_m6d4227bd2a181f42.value != local3_3_m6d4227bd2a181f42.defaultValue) {
            local1_1_m6d4227bd2a181f42.add(local3_3_m6d4227bd2a181f42);
         }
      }

      return local1_1_m6d4227bd2a181f42;
   }

   private static Path settingsByName(String arg0_me6c384659012f982) {
      return Minecraft.getInstance().gameDirectory.toPath().resolve("baritone").resolve(arg0_me6c384659012f982);
   }

   private static boolean isComment(String arg0_m42bccb2f9ebaba35) {
      return arg0_m42bccb2f9ebaba35.startsWith("#") || arg0_m42bccb2f9ebaba35.startsWith("//");
   }

   public static <T> String settingValueToString(Settings.Setting<T> arg0_m8ed633f0f8b8b52d, T arg1_m8ed633f0f8b8b52d) throws IllegalArgumentException {
      SettingsUtil.Parser local2_1_m8ed633f0f8b8b52d = SettingsUtil.Parser.getParser(arg0_m8ed633f0f8b8b52d.getType());
      if (local2_1_m8ed633f0f8b8b52d == null) {
         throw new IllegalStateException("Missing " + arg0_m8ed633f0f8b8b52d.getValueClass() + " " + arg0_m8ed633f0f8b8b52d.getName());
      } else {
         return local2_1_m8ed633f0f8b8b52d.toString(arg0_m8ed633f0f8b8b52d.getType(), arg1_m8ed633f0f8b8b52d);
      }
   }

   public static String maybeCensor(int arg0_m4899ab51472d8b0f) {
      return BaritoneAPI.getSettings().censorCoordinates.value ? "<censored>" : Integer.toString(arg0_m4899ab51472d8b0f);
   }

   public static String settingToString(Settings.Setting arg0_m3806db631409bee5) throws IllegalStateException {
      return arg0_m3806db631409bee5.isJavaOnly()
         ? arg0_m3806db631409bee5.getName()
         : arg0_m3806db631409bee5.getName() + " " + settingValueToString(arg0_m3806db631409bee5);
   }

   private interface ISettingParser<T> {
      boolean accepts(Type var1);

      T parse(Type var1, String var2);

      String toString(Type var1, T var2);
   }

   private enum Parser implements SettingsUtil.ISettingParser {
      DOUBLE(Double.class, Double::parseDouble),
      BOOLEAN(Boolean.class, Boolean::parseBoolean),
      INTEGER(Integer.class, Integer::parseInt),
      FLOAT(Float.class, Float::parseFloat),
      LONG(Long.class, Long::parseLong),
      STRING(String.class, String::new),
      MIRROR(Mirror.class, Mirror::valueOf, Enum::name),
      ROTATION(net.minecraft.world.level.block.Rotation.class, net.minecraft.world.level.block.Rotation::valueOf, Enum::name),
      COLOR(
         Color.class,
         arg0_mffd1056b81b1e55e -> new Color(
            Integer.parseInt(arg0_mffd1056b81b1e55e.split(",")[0]),
            Integer.parseInt(arg0_mffd1056b81b1e55e.split(",")[1]),
            Integer.parseInt(arg0_mffd1056b81b1e55e.split(",")[2])
         ),
         arg0_medb4bec2001c5c49 -> arg0_medb4bec2001c5c49.getRed() + "," + arg0_medb4bec2001c5c49.getGreen() + "," + arg0_medb4bec2001c5c49.getBlue()
      ),
      VEC3I(
         Vec3i.class,
         arg0_mfc74a0f5c741b142 -> new Vec3i(
            Integer.parseInt(arg0_mfc74a0f5c741b142.split(",")[0]),
            Integer.parseInt(arg0_mfc74a0f5c741b142.split(",")[1]),
            Integer.parseInt(arg0_mfc74a0f5c741b142.split(",")[2])
         ),
         arg0_m1334a37d9917f216 -> arg0_m1334a37d9917f216.getX() + "," + arg0_m1334a37d9917f216.getY() + "," + arg0_m1334a37d9917f216.getZ()
      ),
      BLOCK(Block.class, arg0_m3363f8c262567859 -> BlockUtils.stringToBlockRequired(arg0_m3363f8c262567859.trim()), BlockUtils::blockToString),
      ITEM(
         Item.class,
         arg0_mb9dca7f1349ba552 -> BuiltInRegistries.ITEM.get(ResourceLocation.parse(arg0_mb9dca7f1349ba552.trim())).map(Holder.Reference::value).orElse(null),
         arg0_md1854a3d2726a3ae -> BuiltInRegistries.ITEM.getKey(arg0_md1854a3d2726a3ae).toString()
      ),
      LIST {
         @Override
         public Object parse(Type arg0_m52e02dd18b8cbd35, String arg1_m52e02dd18b8cbd35) {
            Type local3_1_m52e02dd18b8cbd35 = ((ParameterizedType)arg0_m52e02dd18b8cbd35).getActualTypeArguments()[0];
            SettingsUtil.Parser local4_2_m52e02dd18b8cbd35 = SettingsUtil.Parser.getParser(local3_1_m52e02dd18b8cbd35);
            return Stream.of(arg1_m52e02dd18b8cbd35.split(","))
               .map(arg2_mfa3c713fcb94a56f -> local4_2_m52e02dd18b8cbd35.parse(local3_1_m52e02dd18b8cbd35, arg2_mfa3c713fcb94a56f))
               .collect(Collectors.toList());
         }

         @Override
         public String toString(Type arg0_m6b539d8aa6b17637, Object arg1_m6b539d8aa6b17637) {
            Type local3_1_m6b539d8aa6b17637 = ((ParameterizedType)arg0_m6b539d8aa6b17637).getActualTypeArguments()[0];
            SettingsUtil.Parser local4_2_m6b539d8aa6b17637 = SettingsUtil.Parser.getParser(local3_1_m6b539d8aa6b17637);
            return ((List<?>)arg1_m6b539d8aa6b17637)
               .stream()
               .map(arg2_mcdd3e174384c217f -> local4_2_m6b539d8aa6b17637.toString(local3_1_m6b539d8aa6b17637, arg2_mcdd3e174384c217f))
               .collect(Collectors.joining(","));
         }

         @Override
         public boolean accepts(Type arg0_me6504fd3286c6caa) {
            return List.class.isAssignableFrom(TypeUtils.resolveBaseClass(arg0_me6504fd3286c6caa));
         }
      },
      MAPPING {
         @Override
         public Object parse(Type arg0_m0a363fd14a1f8866, String arg1_m0a363fd14a1f8866) {
            Type local3_1_m0a363fd14a1f8866 = ((ParameterizedType)arg0_m0a363fd14a1f8866).getActualTypeArguments()[0];
            Type local4_2_m0a363fd14a1f8866 = ((ParameterizedType)arg0_m0a363fd14a1f8866).getActualTypeArguments()[1];
            SettingsUtil.Parser local5_3_m0a363fd14a1f8866 = SettingsUtil.Parser.getParser(local3_1_m0a363fd14a1f8866);
            SettingsUtil.Parser local6_4_m0a363fd14a1f8866 = SettingsUtil.Parser.getParser(local4_2_m0a363fd14a1f8866);
            return Stream.of(arg1_m0a363fd14a1f8866.split(",(?=[^,]*->)"))
               .map(arg0_m27c3d83deda8abde -> arg0_m27c3d83deda8abde.split("->"))
               .collect(
                  Collectors.toMap(
                     arg2_m9ea54d4d5f9cc85f -> local5_3_m0a363fd14a1f8866.parse(local3_1_m0a363fd14a1f8866, arg2_m9ea54d4d5f9cc85f[0]),
                     arg2_m83edd471f8b05457 -> local6_4_m0a363fd14a1f8866.parse(local4_2_m0a363fd14a1f8866, arg2_m83edd471f8b05457[1])
                  )
               );
         }

         @Override
         public String toString(Type arg0_mac00e8e209d3be7d, Object arg1_mac00e8e209d3be7d) {
            Type local3_1_mac00e8e209d3be7d = ((ParameterizedType)arg0_mac00e8e209d3be7d).getActualTypeArguments()[0];
            Type local4_2_mac00e8e209d3be7d = ((ParameterizedType)arg0_mac00e8e209d3be7d).getActualTypeArguments()[1];
            SettingsUtil.Parser local5_3_mac00e8e209d3be7d = SettingsUtil.Parser.getParser(local3_1_mac00e8e209d3be7d);
            SettingsUtil.Parser local6_4_mac00e8e209d3be7d = SettingsUtil.Parser.getParser(local4_2_mac00e8e209d3be7d);
            return ((Map<?, ?>)arg1_mac00e8e209d3be7d)
               .entrySet()
               .stream()
               .map(
                  arg4_me53497ad7162bd66 -> local5_3_mac00e8e209d3be7d.toString(local3_1_mac00e8e209d3be7d, arg4_me53497ad7162bd66.getKey())
                     + "->"
                     + local6_4_mac00e8e209d3be7d.toString(local4_2_mac00e8e209d3be7d, arg4_me53497ad7162bd66.getValue())
               )
               .collect(Collectors.joining(","));
         }

         @Override
         public boolean accepts(Type arg0_m2888b8ff301d3a14) {
            return Map.class.isAssignableFrom(TypeUtils.resolveBaseClass(arg0_m2888b8ff301d3a14));
         }
      };

      private final Class<?> cla$$;
      private final Function<String, Object> parser;
      private final Function<Object, String> toString;

      Parser() {
         this.cla$$ = null;
         this.parser = null;
         this.toString = null;
      }

      <T> Parser(Class<T> arg2_mbf5bec1b8c1c10cd, Function<String, T> arg3_mbf5bec1b8c1c10cd) {
         this(arg2_mbf5bec1b8c1c10cd, arg3_mbf5bec1b8c1c10cd, Object::toString);
      }

      <T> Parser(Class<T> arg2_m5ba4f85c83a5a285, Function<String, T> arg3_m5ba4f85c83a5a285, Function<T, String> arg4_m5ba4f85c83a5a285) {
         this.cla$$ = arg2_m5ba4f85c83a5a285;
         this.parser = arg3_m5ba4f85c83a5a285::apply;
         this.toString = arg1_md112b137f8868b22 -> arg4_m5ba4f85c83a5a285.apply((T)arg1_md112b137f8868b22);
      }

      @Override
      public Object parse(Type arg0_m08504b47036fd2bf, String arg1_m08504b47036fd2bf) {
         Object local3_1_m08504b47036fd2bf = this.parser.apply(arg1_m08504b47036fd2bf);
         Objects.requireNonNull(local3_1_m08504b47036fd2bf);
         return local3_1_m08504b47036fd2bf;
      }

      @Override
      public String toString(Type arg0_m22975fae52a9f296, Object arg1_m22975fae52a9f296) {
         return this.toString.apply(arg1_m22975fae52a9f296);
      }

      @Override
      public boolean accepts(Type arg0_m7a061a2c8266b0d6) {
         return arg0_m7a061a2c8266b0d6 instanceof Class && this.cla$$.isAssignableFrom((Class<?>)arg0_m7a061a2c8266b0d6);
      }

      public static SettingsUtil.Parser getParser(Type arg0_m75e3c50ef63489e1) {
         return Stream.of(values()).filter(arg1_m2f99f65ecebbbf1e -> arg1_m2f99f65ecebbbf1e.accepts(arg0_m75e3c50ef63489e1)).findFirst().orElse(null);
      }
   }
}

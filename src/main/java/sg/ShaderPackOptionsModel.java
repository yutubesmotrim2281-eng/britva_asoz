package sg;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

public final class ShaderPackOptionsModel {
   private static final Pattern CONST_OPTION_PATTERN = Pattern.compile(sg.ShaderPackOptionsModel.CONST_OPTION_REGEX);
   private static final Pattern BOOLEAN_DEFINE_PATTERN = Pattern.compile(sg.ShaderPackOptionsModel.BOOLEAN_DEFINE_REGEX);
   private static final Pattern VALUE_DEFINE_PATTERN = Pattern.compile(sg.ShaderPackOptionsModel.VALUE_DEFINE_REGEX);
   private static final Pattern IFDEF_PATTERN = Pattern.compile(sg.ShaderPackOptionsModel.IFDEF_REGEX);
   private static final Pattern INCLUDE_PATTERN = Pattern.compile(sg.ShaderPackOptionsModel.INCLUDE_REGEX);
   public static final String CUSTOM_PROFILE = "<custom>";
   private static final String[] WORLD_PREFIXES = new String[]{"", sg.ShaderPackOptionsModel.OVERWORLD_PREFIX, sg.ShaderPackOptionsModel.NETHER_PREFIX, sg.ShaderPackOptionsModel.END_PREFIX};
   private static final String[] SHADER_SUFFIXES = new String[]{sg.ShaderPackOptionsModel.VERTEX_SUFFIX, sg.ShaderPackOptionsModel.FRAGMENT_SUFFIX, sg.ShaderPackOptionsModel.GEOMETRY_SUFFIX, sg.ShaderPackOptionsModel.COMPUTE_SUFFIX};
   private static final Set<String> CONST_OPTION_NAMES = createConstOptionNames();
   private final String packId;
   private final Map<String, sg.ShaderPackOptionsModel.Option> options = new LinkedHashMap<>();
   private final Map<String, String> overrides = new LinkedHashMap<>();
   private final Map<String, String> translations = new LinkedHashMap<>();
   private final Map<String, String> properties = new LinkedHashMap<>();
   private final Map<String, String> savedOverrides;
   private String selectedProfile;
   private static final String PROPERTIES_PATH = "shaders.properties";
   private static final String SOURCE_LINE_SEPARATOR = "\\R";
   private static final String BOOLEAN_TYPE = "bool";
   private static final String BOOLEAN_CONST_TRUE = "true";
   private static final String BOOLEAN_CONST_FALSE = "false";
   private static final String ENABLED_DEFINE_VALUE = "true";
   private static final String DISABLED_DEFINE_VALUE = "false";
   private static final String BOOLEAN_DEFINE_TRUE = "true";
   private static final String BOOLEAN_DEFINE_FALSE = "false";
   private static final String DEFAULT_LANGUAGE_PATH = "lang/en_us.lang";
   private static final String TRANSLATION_LINE_SEPARATOR = "\\R";
   private static final String TRANSLATION_COMMENT_PREFIX = "#";
   private static final String COMMENT_VALUES_PATTERN = "\\[[^\\]]*\\]";
   private static final String COMPOSITE_PROGRAM_PREFIX = "composite";
   private static final String DEFERRED_PROGRAM_PREFIX = "deferred";
   private static final String PREPARE_PROGRAM_PREFIX = "prepare";
   private static final String BEGIN_PROGRAM_PREFIX = "begin";
   private static final String SHADOW_COMPOSITE_PROGRAM_PREFIX = "shadowcomp";
   private static final String SETUP_PROGRAM_PREFIX = "setup";
   private static final String FINAL_PROGRAM_NAME = "final";
   private static final String COMMENT_FORMATTING_PATTERN = "§.";
   private static final String VALUE_FORMATTING_PATTERN = "§.";
   private static final String ENABLED_VALUE = "true";
   private static final String ENABLED_LABEL = "Вкл";
   private static final String DISABLED_VALUE = "false";
   private static final String DISABLED_LABEL = "Выкл";
   private static final String AFFIX_FORMATTING_PATTERN = "§.";
   private static final String ROOT_SCREEN_KEY = "screen";
   private static final String SLIDERS_KEY = "sliders";
   private static final String CUSTOM_PROFILE_CHECK = "<custom>";
   private static final String CUSTOM_PROFILE_NULL_SENTINEL = "<custom>";
   private static final String CUSTOM_PROFILE_FALLBACK = "<custom>";
   private static final String NESTED_PROFILE_CHECK_PREFIX = "profile.";
   private static final String NESTED_PROFILE_STRIP_PREFIX = "profile.";
   private static final String DISABLED_OPTION_PREFIX = "!";
   private static final String DISABLED_PROFILE_OPTION = "false";
   private static final String ENABLED_PROFILE_OPTION = "true";
   private static final String OVERRIDE_COMMENT_PREFIX = "#";
   private static final String FILE_PACK_CHECK_PREFIX = "file:";
   private static final String FILE_PACK_STRIP_PREFIX = "file:";
   private static final String BUILTIN_PACK_CHECK_PREFIX = "builtin:";
   private static final String BUILTIN_PACK_STRIP_PREFIX = "builtin:";
   private static final String CONFIG_DIRECTORY = "britva";
   private static final String SHADER_OPTIONS_DIRECTORY = "shaderpacks";
   private static final String PATCH_LINE_SEPARATOR = "\\R";
   private static final String DEFINE_DIRECTIVE = "#define";
   private static final String CONST_DIRECTIVE = "const";
   private static final String PATCH_BOOLEAN_TRUE = "true";
   private static final String PATCH_BOOLEAN_FALSE = "false";
   private static final String COMMENT_PREFIX_PATTERN = "//\\s*";
   private static final String PATCH_LINE_JOIN = "\n";
   private static final String CONST_SHADOW_MAP_RESOLUTION = "shadowMapResolution";
   private static final String CONST_SHADOW_DISTANCE = "shadowDistance";
   private static final String CONST_VOXEL_DISTANCE = "voxelDistance";
   private static final String CONST_SHADOW_DISTANCE_RENDER_MUL = "shadowDistanceRenderMul";
   private static final String CONST_ENTITY_SHADOW_DISTANCE_MUL = "entityShadowDistanceMul";
   private static final String CONST_SHADOW_INTERVAL_SIZE = "shadowIntervalSize";
   private static final String CONST_GENERATE_SHADOW_MIPMAP = "generateShadowMipmap";
   private static final String CONST_GENERATE_SHADOW_COLOR_MIPMAP = "generateShadowColorMipmap";
   private static final String CONST_SHADOW_HARDWARE_FILTERING = "shadowHardwareFiltering";
   private static final String CONST_SHADOWTEX0_MIPMAP = "shadowtex0Mipmap";
   private static final String CONST_SHADOWTEX_MIPMAP = "shadowtexMipmap";
   private static final String CONST_SHADOWTEX1_MIPMAP = "shadowtex1Mipmap";
   private static final String CONST_SHADOWTEX0_NEAREST = "shadowtex0Nearest";
   private static final String CONST_SHADOWTEX_NEAREST = "shadowtexNearest";
   private static final String CONST_SHADOW0_MIN_MAG_NEAREST = "shadow0MinMagNearest";
   private static final String CONST_SHADOWTEX1_NEAREST = "shadowtex1Nearest";
   private static final String CONST_SHADOW1_MIN_MAG_NEAREST = "shadow1MinMagNearest";
   private static final String CONST_WETNESS_HALFLIFE = "wetnessHalflife";
   private static final String CONST_DRYNESS_HALFLIFE = "drynessHalflife";
   private static final String CONST_EYE_BRIGHTNESS_HALFLIFE = "eyeBrightnessHalflife";
   private static final String CONST_CENTER_DEPTH_HALFLIFE = "centerDepthHalflife";
   private static final String CONST_SUN_PATH_ROTATION = "sunPathRotation";
   private static final String CONST_AMBIENT_OCCLUSION_LEVEL = "ambientOcclusionLevel";
   private static final String CONST_SUPER_SAMPLING_LEVEL = "superSamplingLevel";
   private static final String CONST_NOISE_TEXTURE_RESOLUTION = "noiseTextureResolution";
   private static final String PROFILE_KEY_CHECK_PREFIX = "profile.";
   private static final String PROFILE_KEY_STRIP_PREFIX = "profile.";
   private static final String ROOT_SCREEN_REFERENCE_KEY = "screen";
   private static final String SCREEN_REFERENCE_PREFIX = "screen.";
   private static final String SCREEN_COLUMN_SUFFIX = ".columns";
   private static final String CONST_OPTION_REGEX = "^\\s*const\\s+(int|float|bool)\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*=\\s*([A-Za-z0-9_.+-]+)\\s*;\\s*(?://(.*))?$";
   private static final String BOOLEAN_DEFINE_REGEX = "^\\s*(//\\s*)?#define\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*(?://(.*))?$";
   private static final String VALUE_DEFINE_REGEX = "^\\s*#define\\s+([A-Za-z_][A-Za-z0-9_]*)\\s+([A-Za-z0-9_.+-]+)\\s*//(.*)$";
   private static final String IFDEF_REGEX = "^\\s*#if(?:n)?def\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*$";
   private static final String INCLUDE_REGEX = "^\\s*#include\\s+[\"<]([^\">]+)[\">]";
   private static final String OVERWORLD_PREFIX = "world0/";
   private static final String NETHER_PREFIX = "world-1/";
   private static final String END_PREFIX = "world1/";
   private static final String VERTEX_SUFFIX = ".vsh";
   private static final String FRAGMENT_SUFFIX = ".fsh";
   private static final String GEOMETRY_SUFFIX = ".gsh";
   private static final String COMPUTE_SUFFIX = ".csh";

   public String matchedProfileOrNull() {
      String profile = this.selectedProfile();
      return profile.equals(CUSTOM_PROFILE_NULL_SENTINEL) ? null : profile;
   }

   public String screenLabel(String screen) {
      return this.translations.getOrDefault("screen." + screen, screen);
   }

   private static List<String> programNames() {
      List<String> names = new ArrayList<>();

      for (sg.ShaderProgramId program : sg.ShaderProgramId.values()) {
         names.add(program.fileName());
      }

      for (String prefix : new String[]{COMPOSITE_PROGRAM_PREFIX, DEFERRED_PROGRAM_PREFIX, PREPARE_PROGRAM_PREFIX, BEGIN_PROGRAM_PREFIX, SHADOW_COMPOSITE_PROGRAM_PREFIX, SETUP_PROGRAM_PREFIX}) {
         names.add(prefix);

         for (int index = 1; index < 100; index++) {
            names.add(prefix + index);
         }
      }

      names.add(FINAL_PROGRAM_NAME);
      return names;
   }

   static String applyOverridesToSource(String source, Map<String, String> values) {
      if (!values.isEmpty() && source != null) {
         String[] lines = source.split(PATCH_LINE_SEPARATOR, -1);
         boolean changed = false;

         for (int lineIndex = 0; lineIndex < lines.length; lineIndex++) {
            String line = lines[lineIndex];
            if (line.contains(DEFINE_DIRECTIVE) || line.contains(CONST_DIRECTIVE)) {
               Matcher constMatcher = CONST_OPTION_PATTERN.matcher(line);
               if (constMatcher.matches()) {
                  String replacement = values.get(constMatcher.group(2));
                  if (replacement != null && CONST_OPTION_NAMES.contains(constMatcher.group(2))) {
                     int equalsIndex = line.indexOf(61);
                     lines[lineIndex] = line.substring(0, equalsIndex)
                        + line.substring(equalsIndex)
                           .replaceFirst(Pattern.quote(constMatcher.group(3)), Matcher.quoteReplacement(replacement));
                     changed = true;
                  }
               } else {
                  Matcher valueMatcher = VALUE_DEFINE_PATTERN.matcher(line);
                  if (valueMatcher.matches()) {
                     String replacement = values.get(valueMatcher.group(1));
                     if (replacement != null && !replacement.equals(PATCH_BOOLEAN_TRUE) && !replacement.equals(PATCH_BOOLEAN_FALSE)) {
                        lines[lineIndex] = "#define "
                           + valueMatcher.group(1)
                           + " "
                           + replacement
                           + " //"
                           + valueMatcher.group(3);
                        changed = true;
                     }
                  } else {
                     Matcher booleanMatcher = BOOLEAN_DEFINE_PATTERN.matcher(line);
                     if (booleanMatcher.matches()) {
                        String replacement = values.get(booleanMatcher.group(2));
                        if (replacement != null) {
                           boolean enabled = Boolean.parseBoolean(replacement);
                           boolean commented = booleanMatcher.group(1) != null;
                           if (enabled && commented) {
                              lines[lineIndex] = line.replaceFirst(COMMENT_PREFIX_PATTERN, "");
                              changed = true;
                           } else if (!enabled && !commented) {
                              lines[lineIndex] = "//" + line;
                              changed = true;
                           }
                        }
                     }
                  }
               }
            }
         }

         return changed ? String.join(PATCH_LINE_JOIN, lines) : source;
      } else {
         return source;
      }
   }

   private static String cleanOptionComment(String comment) {
      return comment == null ? "" : comment.replaceAll(COMMENT_VALUES_PATTERN, "").trim();
   }

   public void resetToDefaults() {
      this.overrides.clear();
   }

   public boolean hasUnsavedChanges() {
      return !this.overrides.equals(this.savedOverrides);
   }

   public String packId() {
      return this.packId;
   }

   public List<sg.ShaderPackOptionsModel.Option> options() {
      return new ArrayList<>(this.options.values());
   }

   public void applyProfile(String profile) {
      Map<String, String> values = new LinkedHashMap<>();
      this.collectProfileValues(profile, values, new HashSet<>());
      values.forEach(this::setValue);
   }

   public sg.ShaderPackOptionsModel.Option option(String name) {
      return this.options.get(name);
   }

   private static List<String> parseAllowedValues(String comment, String defaultValue) {
      if (comment == null) {
         return null;
      }

      int startBracket = comment.indexOf(91);
      int endBracket = startBracket < 0 ? -1 : comment.indexOf(93, startBracket);
      if (startBracket >= 0 && endBracket >= 0) {
         List<String> values = new ArrayList<>(
            sg.OrderedPropertiesParser.splitWords(comment.substring(startBracket + 1, endBracket))
         );
         if (!values.contains(defaultValue)) {
            values.add(defaultValue);
         }

         return values;
      } else {
         return null;
      }
   }

   public static sg.ShaderPackOptionsModel load(String packId) {
      sg.ShaderPackOptionsModel model = new sg.ShaderPackOptionsModel(packId);

      try (sg.ShaderPackResources resources = sg.ShaderPackManager.openResources(packId, false)) {
         model.discoverOptions(resources);
         model.loadTranslations(resources);
         String propertySource = resources.readWithOptions(PROPERTIES_PATH);
         if (propertySource != null) {
            Map<String, String> defines = new LinkedHashMap<>(sg.ShaderPackManager.getEnvironmentDefines());
            model.options.values().forEach(option -> {
               String value = model.value(option.name);
               if (option.kind == sg.ShaderPackOptionsModel.Kind.BOOLEAN) {
                  if (Boolean.parseBoolean(value)) {
                     defines.put(option.name, "");
                  }
               } else {
                  defines.put(option.name, value);
               }
            });
            model.properties.putAll(sg.OrderedPropertiesParser.parseOrdered(sg.GlslPreprocessor.preprocessProperties(propertySource, defines)));
         }
      } catch (RuntimeException ignored) {
         model.properties.clear();
      }

      return model;
   }

   public List<String> profileNames() {
      List<String> profiles = new ArrayList<>();
      this.properties.keySet().forEach(property -> {
         if (property.startsWith(PROFILE_KEY_CHECK_PREFIX)) {
            profiles.add(property.substring(PROFILE_KEY_STRIP_PREFIX.length()));
         }
      });
      return profiles;
   }

   private static String resolveCaseInsensitivePath(sg.ShaderPackResources resources, String path) {
      if (resources.exists(path)) {
         return path;
      }

      for (String file : resources.listFiles()) {
         if (file.equalsIgnoreCase(path)) {
            return file;
         }
      }

      return path;
   }

   static Map<String, String> readSavedOverrides(String packId) {
      Map<String, String> values = new LinkedHashMap<>();
      Path path = overridesPath(packId);
      if (!Files.isRegularFile(path)) {
         return values;
      }

      try {
         for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            int equalsIndex = line.indexOf(61);
            if (equalsIndex > 0 && !line.startsWith(OVERRIDE_COMMENT_PREFIX)) {
               values.put(
                  line.substring(0, equalsIndex).trim(),
                  line.substring(equalsIndex + 1).trim()
               );
            }
         }
      } catch (IOException ignoredReadFailure) {
      }

      return values;
   }

   public List<String> screenEntries(String screen) {
      String entries = this.properties.get(screen == null ? ROOT_SCREEN_KEY : "screen." + screen);
      return entries == null ? null : sg.OrderedPropertiesParser.splitWords(entries);
   }

   private static Set<String> createConstOptionNames() {
      Set<String> names = new HashSet<>(
         List.of(CONST_SHADOW_MAP_RESOLUTION, CONST_SHADOW_DISTANCE, CONST_VOXEL_DISTANCE, CONST_SHADOW_DISTANCE_RENDER_MUL, CONST_ENTITY_SHADOW_DISTANCE_MUL, CONST_SHADOW_INTERVAL_SIZE, CONST_GENERATE_SHADOW_MIPMAP, CONST_GENERATE_SHADOW_COLOR_MIPMAP, CONST_SHADOW_HARDWARE_FILTERING, CONST_SHADOWTEX0_MIPMAP, CONST_SHADOWTEX_MIPMAP, CONST_SHADOWTEX1_MIPMAP, CONST_SHADOWTEX0_NEAREST, CONST_SHADOWTEX_NEAREST, CONST_SHADOW0_MIN_MAG_NEAREST, CONST_SHADOWTEX1_NEAREST, CONST_SHADOW1_MIN_MAG_NEAREST, CONST_WETNESS_HALFLIFE, CONST_DRYNESS_HALFLIFE, CONST_EYE_BRIGHTNESS_HALFLIFE, CONST_CENTER_DEPTH_HALFLIFE, CONST_SUN_PATH_ROTATION, CONST_AMBIENT_OCCLUSION_LEVEL, CONST_SUPER_SAMPLING_LEVEL, CONST_NOISE_TEXTURE_RESOLUTION)
      );

      for (int index = 0; index < 8; index++) {
         names.add("shadowcolor" + index + "Mipmap");
         names.add("shadowColor" + index + "Mipmap");
         names.add("shadowcolor" + index + "Nearest");
         names.add("shadowColor" + index + "Nearest");
         names.add("shadowcolor" + index + "MinMagNearest");
         names.add("shadowColor" + index + "MinMagNearest");
         names.add("shadowHardwareFiltering" + index);
      }

      return names;
   }

   public Set<String> explicitScreenReferences() {
      Set<String> references = new HashSet<>();
      this.properties.forEach((key, value) -> {
         if (key.equals(ROOT_SCREEN_REFERENCE_KEY) || key.startsWith(SCREEN_REFERENCE_PREFIX) && !key.endsWith(SCREEN_COLUMN_SUFFIX)) {
            references.addAll(sg.OrderedPropertiesParser.splitWords(value));
         }
      });
      return references;
   }

   private String findMatchingProfile() {
      for (String profile : this.profileNames()) {
         if (this.matchesProfile(profile)) {
            return profile;
         }
      }

      return CUSTOM_PROFILE_FALLBACK;
   }

   private static Map<String, String> readTranslations(sg.ShaderPackResources resources, String path) {
      Map<String, String> translations = new LinkedHashMap<>();
      byte[] bytes = resources.readBytes(path);
      if (bytes == null) {
         return translations;
      }

      for (String line : new String(bytes, StandardCharsets.UTF_8).split(TRANSLATION_LINE_SEPARATOR)) {
         String trimmed = line.trim();
         int equalsIndex = trimmed.indexOf(61);
         if (!trimmed.startsWith(TRANSLATION_COMMENT_PREFIX) && equalsIndex > 0) {
            translations.put(
               trimmed.substring(0, equalsIndex).trim(),
               trimmed.substring(equalsIndex + 1).trim()
            );
         }
      }

      return translations;
   }

   public String value(String name) {
      sg.ShaderPackOptionsModel.Option option = this.options.get(name);
      String override = this.overrides.get(name);
      return override != null ? override : (option == null ? "" : option.defaultValue);
   }

   private static Path overridesPath(String packId) {
      Path gameDirectory = Minecraft.getInstance().gameDirectory.toPath();
      if (packId.startsWith(FILE_PACK_CHECK_PREFIX)) {
         return sg.ShaderPackManager.shaderpacksDirectory().resolve(packId.substring(FILE_PACK_STRIP_PREFIX.length()) + ".txt");
      }

      String builtinPackId = packId.startsWith(BUILTIN_PACK_CHECK_PREFIX) ? packId.substring(BUILTIN_PACK_STRIP_PREFIX.length()) : packId;
      return gameDirectory.resolve(CONFIG_DIRECTORY).resolve(SHADER_OPTIONS_DIRECTORY).resolve(builtinPackId + ".txt");
   }

   private void loadTranslations(sg.ShaderPackResources resources) {
      this.translations.putAll(readTranslations(resources, resolveCaseInsensitivePath(resources, DEFAULT_LANGUAGE_PATH)));
      String language = Minecraft.getInstance().getLanguageManager().getSelected().toLowerCase(Locale.ROOT);
      this.translations.putAll(readTranslations(resources, resolveCaseInsensitivePath(resources, "lang/" + language + ".lang")));
   }

   public void saveOverrides() {
      Path path = overridesPath(this.packId);

      try {
         Files.createDirectories(path.getParent());
         StringBuilder source = new StringBuilder();
         this.overrides
            .forEach(
               (name, value) -> source.append(name)
                  .append('=')
                  .append(value)
                  .append('\n')
            );
         Files.writeString(path, source.toString(), StandardCharsets.UTF_8);
         this.savedOverrides.clear();
         this.savedOverrides.putAll(this.overrides);
      } catch (IOException ignoredWriteFailure) {
      }
   }

   public void setValue(String name, String value) {
      sg.ShaderPackOptionsModel.Option option = this.options.get(name);
      if (option != null) {
         if (option.defaultValue.equals(value)) {
            this.overrides.remove(name);
         } else {
            this.overrides.put(name, value);
         }
      }
   }

   public String optionLabel(String name) {
      return this.translations.getOrDefault("option." + name, name);
   }

   public void selectProfile(String profile) {
      this.applyProfile(profile);
      this.selectedProfile = profile;
   }

   public String profileLabel(String profile) {
      return this.translations.getOrDefault("profile." + profile, profile);
   }

   private void collectProfileValues(String profile, Map<String, String> values, Set<String> visitedProfiles) {
      String definition = this.properties.get("profile." + profile);
      if (definition != null && visitedProfiles.add(profile)) {
         for (String token : sg.OrderedPropertiesParser.splitWords(definition)) {
            if (token.startsWith(NESTED_PROFILE_CHECK_PREFIX)) {
               this.collectProfileValues(token.substring(NESTED_PROFILE_STRIP_PREFIX.length()), values, visitedProfiles);
            } else if (token.startsWith(DISABLED_OPTION_PREFIX)) {
               values.put(token.substring(1), DISABLED_PROFILE_OPTION);
            } else {
               int separatorIndex = Math.max(token.indexOf(61), token.indexOf(58));
               if (separatorIndex > 0) {
                  values.put(
                     token.substring(0, separatorIndex), token.substring(separatorIndex + 1)
                  );
               } else if (this.options.containsKey(token)) {
                  values.put(token, ENABLED_PROFILE_OPTION);
               }
            }
         }
      }
   }

   public String selectedProfile() {
      if (this.selectedProfile == null || !this.selectedProfile.equals(CUSTOM_PROFILE_CHECK) && !this.matchesProfile(this.selectedProfile)) {
         this.selectedProfile = this.findMatchingProfile();
      }

      return this.selectedProfile;
   }

   private boolean matchesProfile(String profile) {
      Map<String, String> values = new LinkedHashMap<>();
      this.collectProfileValues(profile, values, new HashSet<>());
      if (values.isEmpty()) {
         return false;
      }

      for (Entry<String, String> entry : values.entrySet()) {
         if (this.options.containsKey(entry.getKey())
            && !this.value(entry.getKey()).equals(entry.getValue())) {
            return false;
         }
      }

      return true;
   }

   private void discoverOptions(sg.ShaderPackResources resources) {
      Set<String> visitedFiles = new HashSet<>();
      List<String> pendingFiles = new ArrayList<>();

      for (String worldPrefix : WORLD_PREFIXES) {
         for (String programName : programNames()) {
            for (String suffix : SHADER_SUFFIXES) {
               String path = worldPrefix + programName + suffix;
               if (resources.exists(path)) {
                  pendingFiles.add(path);
               }
            }
         }
      }

      Set<String> ifdefReferences = new HashSet<>();
      Map<String, sg.ShaderPackOptionsModel.Option> booleanCandidates = new LinkedHashMap<>();

      while (!pendingFiles.isEmpty()) {
         String path = sg.ShaderPackResources.normalizePath(pendingFiles.remove(pendingFiles.size() - 1));
         if (visitedFiles.add(path)) {
            String source = resources.readUtf8(path);
            if (source != null) {
               for (String line : source.split(SOURCE_LINE_SEPARATOR)) {
                  Matcher includeMatcher = INCLUDE_PATTERN.matcher(line);
                  if (includeMatcher.find()) {
                     pendingFiles.add(sg.ShaderPackResources.resolveInclude(path, includeMatcher.group(1).trim()));
                  } else {
                     Matcher ifdefMatcher = IFDEF_PATTERN.matcher(line);
                     if (ifdefMatcher.matches()) {
                        ifdefReferences.add(ifdefMatcher.group(1));
                     } else {
                        Matcher constMatcher = CONST_OPTION_PATTERN.matcher(line);
                        if (constMatcher.matches()) {
                           String name = constMatcher.group(2);
                           if (CONST_OPTION_NAMES.contains(name) && !this.options.containsKey(name)) {
                              if (constMatcher.group(1).equals(BOOLEAN_TYPE)) {
                                 this.options
                                    .put(
                                       name,
                                       new sg.ShaderPackOptionsModel.Option(
                                          name,
                                          sg.ShaderPackOptionsModel.Kind.BOOLEAN,
                                          constMatcher.group(3),
                                          List.of(BOOLEAN_CONST_TRUE, BOOLEAN_CONST_FALSE),
                                          cleanOptionComment(constMatcher.group(4))
                                       )
                                    );
                              } else {
                                 List<String> allowedValues = parseAllowedValues(constMatcher.group(4), constMatcher.group(3));
                                 if (allowedValues != null) {
                                    this.options
                                       .put(
                                          name,
                                          new sg.ShaderPackOptionsModel.Option(
                                             name,
                                             sg.ShaderPackOptionsModel.Kind.VALUE,
                                             constMatcher.group(3),
                                             allowedValues,
                                             cleanOptionComment(constMatcher.group(4))
                                          )
                                       );
                                 }
                              }
                           }
                        } else {
                           Matcher valueMatcher = VALUE_DEFINE_PATTERN.matcher(line);
                           if (valueMatcher.matches()) {
                              String name = valueMatcher.group(1);
                              List<String> allowedValues = parseAllowedValues(valueMatcher.group(3), valueMatcher.group(2));
                              if (allowedValues != null && !this.options.containsKey(name)) {
                                 this.options
                                    .put(
                                       name,
                                       new sg.ShaderPackOptionsModel.Option(
                                          name,
                                          sg.ShaderPackOptionsModel.Kind.VALUE,
                                          valueMatcher.group(2),
                                          allowedValues,
                                          cleanOptionComment(valueMatcher.group(3))
                                       )
                                    );
                              }
                           } else {
                              Matcher booleanMatcher = BOOLEAN_DEFINE_PATTERN.matcher(line);
                              if (booleanMatcher.matches()) {
                                 String name = booleanMatcher.group(2);
                                 if (!booleanCandidates.containsKey(name)
                                    && !this.options.containsKey(name)) {
                                    booleanCandidates.put(
                                       name,
                                       new sg.ShaderPackOptionsModel.Option(
                                          name,
                                          sg.ShaderPackOptionsModel.Kind.BOOLEAN,
                                          booleanMatcher.group(1) == null ? ENABLED_DEFINE_VALUE : DISABLED_DEFINE_VALUE,
                                          List.of(BOOLEAN_DEFINE_TRUE, BOOLEAN_DEFINE_FALSE),
                                          cleanOptionComment(booleanMatcher.group(3))
                                       )
                                    );
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      booleanCandidates.forEach((name, option) -> {
         if (ifdefReferences.contains(name) && !this.options.containsKey(name)) {
            this.options.put(name, option);
         }
      });
   }

   public String valueLabel(String name, String value) {
      String translation = this.translations.get("value." + name + "." + value);
      if (translation != null) {
         return translation.replaceAll(VALUE_FORMATTING_PATTERN, "");
      } else if (value.equals(ENABLED_VALUE)) {
         return ENABLED_LABEL;
      } else {
         return value.equals(DISABLED_VALUE)
            ? DISABLED_LABEL
            : (this.translations.getOrDefault("prefix." + name, "")
                  + value
                  + this.translations.getOrDefault("suffix." + name, ""))
               .replaceAll(AFFIX_FORMATTING_PATTERN, "");
      }
   }

   private ShaderPackOptionsModel(String packId) {
      this.packId = packId;
      this.overrides.putAll(readSavedOverrides(packId));
      this.savedOverrides = new LinkedHashMap<>(this.overrides);
   }

   public Set<String> sliderNames() {
      String names = this.properties.get(SLIDERS_KEY);
      return names == null ? Set.of() : new LinkedHashSet<>(sg.OrderedPropertiesParser.splitWords(names));
   }

   public String optionComment(String name) {
      String comment = this.translations.get("option." + name + ".comment");
      if (comment == null) {
         sg.ShaderPackOptionsModel.Option option = this.options.get(name);
         comment = option == null ? "" : option.comment;
      }

      return comment.replaceAll(COMMENT_FORMATTING_PATTERN, "");
   }

   public enum Kind {
      BOOLEAN,
      VALUE;
   }

   public static final class Option {
      public final String name;
      public final sg.ShaderPackOptionsModel.Kind kind;
      public final String defaultValue;
      public final List<String> allowedValues;
      final String comment;

      Option(
         String name,
         sg.ShaderPackOptionsModel.Kind kind,
         String defaultValue,
         List<String> allowedValues,
         String comment
      ) {
         this.name = name;
         this.kind = kind;
         this.defaultValue = defaultValue;
         this.allowedValues = allowedValues;
         this.comment = comment;
      }
   }
}

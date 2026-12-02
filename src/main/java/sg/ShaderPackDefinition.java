package sg;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;

final class ShaderPackDefinition {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String ЬЬ = "lib/settings.glsl";
   private static final String ЬБ = "BRITVA_OPTION_ENABLED";
   private static final int 西ы = 100;
   private static final Pattern BOOLEAN_OPTION_PATTERN = Pattern.compile(sg.ShaderPackDefinition.BOOLEAN_OPTION_REGEX);
   private static final Pattern VALUE_OPTION_PATTERN = Pattern.compile(sg.ShaderPackDefinition.VALUE_OPTION_REGEX);
   final sg.ShaderPackResources resources;
   final sg.ShaderPackProperties properties;
   final sg.ShaderPackDirectives directives = new sg.ShaderPackDirectives();
   final Set<String> definedBooleanOptions;
   final sg.ShaderBlockIdMap blockIds;
   final sg.ShaderItemIdMap itemIds;
   final sg.ShaderEntityIdMap entityIds;
   boolean usesBlockEntityId;
   boolean usesRenderedItemId;
   boolean usesEntityTangents;
   boolean usesCenterDepthSmooth;
   final List<String> errors = new ArrayList<>();
   final String dimensionDirectory;
   private final Map<sg.ShaderProgramId, sg.ShaderProgramSource> gbuffersPrograms = new EnumMap<>(sg.ShaderProgramId.class);
   final List<sg.ShaderProgramSource> preparePrograms = new ArrayList<>();
   final List<sg.ShaderProgramSource> deferredPrograms = new ArrayList<>();
   final List<sg.ShaderProgramSource> compositePrograms = new ArrayList<>();
   final List<sg.ShaderProgramSource> shadowCompositePrograms = new ArrayList<>();
   final Map<String, List<List<sg.ComputeProgramSource>>> computePrograms = new LinkedHashMap<>();
   final List<sg.ComputeProgramSource> setupComputePrograms = new ArrayList<>();
   sg.ShaderProgramSource finalProgram;
   private static final String SHADER_PROPERTIES_FILE = "shaders.properties";
   private static final String UNSUPPORTED_FEATURE_SEPARATOR = ", ";
   private static final String BLOCK_ID_PROPERTIES_FILE = "block.properties";
   private static final String ITEM_ID_PROPERTIES_FILE = "item.properties";
   private static final String ENTITY_ID_PROPERTIES_FILE = "entity.properties";
   private static final String VERTEX_BLOCK_ENTITY_ID_DETECTION_NAME = "blockEntityId";
   private static final String FRAGMENT_BLOCK_ENTITY_ID_DETECTION_NAME = "blockEntityId";
   private static final String ENTITY_TANGENT_DETECTION_ATTRIBUTE = "at_tangent";
   private static final String VERTEX_RENDERED_ITEM_ID_DETECTION_NAME = "currentRenderedItemId";
   private static final String FRAGMENT_RENDERED_ITEM_ID_DETECTION_NAME = "currentRenderedItemId";
   private static final String FINAL_FULLSCREEN_PROGRAM_NAME = "final";
   private static final String PREPARE_FULLSCREEN_SEQUENCE = "prepare";
   private static final String DEFERRED_FULLSCREEN_SEQUENCE = "deferred";
   private static final String COMPOSITE_FULLSCREEN_SEQUENCE = "composite";
   private static final String SHADOW_COMPOSITE_FULLSCREEN_SEQUENCE = "shadowcomp";
   private static final String PREPARE_COMPUTE_SEQUENCE = "prepare";
   private static final String DEFERRED_COMPUTE_SEQUENCE = "deferred";
   private static final String COMPOSITE_COMPUTE_SEQUENCE = "composite";
   private static final String SHADOW_COMPOSITE_COMPUTE_SEQUENCE = "shadowcomp";
   private static final String INITIAL_SETUP_COMPUTE_PROGRAM_NAME = "setup";
   private static final String CENTER_DEPTH_SMOOTH_DETECTION_NAME = "centerDepthSmooth";
   private static final String SKIPPED_PROGRAMS_WARNING = "Шейдерпак {}: пропущено программ {}:\n{}";
   private static final String PROGRAM_ERROR_SEPARATOR = "\n";
   private static final String DIMENSION_PROPERTIES_FILE = "dimension.properties";
   private static final String DIMENSION_KEY_DETECTION_PREFIX = "dimension.";
   private static final String DIMENSION_KEY_REMOVAL_PREFIX = "dimension.";
   private static final String DIMENSION_WILDCARD = "*";
   private static final String DIMENSION_NAMESPACE_SEPARATOR = ":";
   private static final String GBUFFERS_VERTEX_TEXTURE_NAMESPACE = "gbuffers";
   private static final String GBUFFERS_FRAGMENT_TEXTURE_NAMESPACE = "gbuffers";
   private static final String COMPUTE_PREPARE_PROGRAM_PREFIX = "prepare";
   private static final String COMPUTE_PREPARE_TEXTURE_NAMESPACE = "prepare";
   private static final String COMPUTE_DEFERRED_PROGRAM_PREFIX = "deferred";
   private static final String COMPUTE_DEFERRED_TEXTURE_NAMESPACE = "deferred";
   private static final String COMPUTE_SHADOW_COMPOSITE_PROGRAM_PREFIX = "shadowcomp";
   private static final String COMPUTE_SHADOW_COMPOSITE_TEXTURE_NAMESPACE = "shadowcomp";
   private static final String COMPUTE_COMPOSITE_TEXTURE_NAMESPACE = "composite";
   private static final String FULLSCREEN_PREPARE_PROGRAM_PREFIX = "prepare";
   private static final String FULLSCREEN_PREPARE_TEXTURE_NAMESPACE = "prepare";
   private static final String FULLSCREEN_DEFERRED_PROGRAM_PREFIX = "deferred";
   private static final String FULLSCREEN_DEFERRED_TEXTURE_NAMESPACE = "deferred";
   private static final String FULLSCREEN_SHADOW_COMPOSITE_PROGRAM_PREFIX = "shadowcomp";
   private static final String FULLSCREEN_SHADOW_COMPOSITE_TEXTURE_NAMESPACE = "shadowcomp";
   private static final String FULLSCREEN_COMPOSITE_TEXTURE_NAMESPACE = "composite";
   private static final String FULLSCREEN_FALLBACK_VERTEX_SOURCE = "#version 120\nvarying vec2 texcoord;\nvoid main() { gl_Position = ftransform(); texcoord = gl_MultiTexCoord0.xy; }\n";
   private static final String OPTION_SCAN_PREPARE_SEQUENCE = "prepare";
   private static final String OPTION_SCAN_DEFERRED_SEQUENCE = "deferred";
   private static final String OPTION_SCAN_COMPOSITE_SEQUENCE = "composite";
   private static final String OPTION_SCAN_SHADOW_COMPOSITE_SEQUENCE = "shadowcomp";
   private static final String VALUE_OPTION_SOURCE_LINE_SPLIT_PATTERN = "\\R";
   private static final String VALUE_OPTION_DEFINE_MARKER = "#define";
   private static final String BOOLEAN_OPTION_SETTINGS_FILE = "lib/settings.glsl";
   private static final String BOOLEAN_OPTION_SETTINGS_LINE_SPLIT_PATTERN = "\\R";
   private static final String BOOLEAN_OPTION_COMMENT_PREFIX = "//";
   private static final String BOOLEAN_OPTION_DEFINE_DETECTION_PREFIX = "#define";
   private static final String BOOLEAN_OPTION_DEFINE_REMOVAL_PREFIX = "#define";
   private static final String BOOLEAN_OPTION_EXPANDED_SETTINGS_FILE = "lib/settings.glsl";
   private static final String BOOLEAN_OPTION_CONDITIONAL_START = "\n#ifdef ";
   private static final String BOOLEAN_OPTION_EMITTED_ENABLED_MARKER = "BRITVA_OPTION_ENABLED";
   private static final String BOOLEAN_OPTION_CONDITIONAL_END = "\n#endif\n";
   private static final String BOOLEAN_OPTION_EXPANDED_LINE_SPLIT_PATTERN = "\\R";
   private static final String BOOLEAN_OPTION_ENABLED_DETECTION_PREFIX = "BRITVA_OPTION_ENABLED";
   private static final String BOOLEAN_OPTION_ENABLED_REMOVAL_PREFIX = "BRITVA_OPTION_ENABLED";
   private static final String BOOLEAN_OPTION_REGEX = "^\\s*(//)?\\s*#define\\s+([A-Za-z0-9_]+)\\s*(//.*)?$";
   private static final String VALUE_OPTION_REGEX = "^\\s*#define\\s+([A-Za-z0-9_]+)\\s+([^\\s/]+)\\s*(//.*)?$";

   private sg.ShaderProgramSource loadFullscreenProgram(String name, Map<String, String> defines) {
      if (this.resources.exists(this.dimensionDirectory + name + ".fsh") && this.isProgramEnabled(name)) {
         try {
            String stageName = name.startsWith(FULLSCREEN_PREPARE_PROGRAM_PREFIX)
               ? FULLSCREEN_PREPARE_TEXTURE_NAMESPACE
               : (name.startsWith(FULLSCREEN_DEFERRED_PROGRAM_PREFIX) ? FULLSCREEN_DEFERRED_TEXTURE_NAMESPACE : (name.startsWith(FULLSCREEN_SHADOW_COMPOSITE_PROGRAM_PREFIX) ? FULLSCREEN_SHADOW_COMPOSITE_TEXTURE_NAMESPACE : FULLSCREEN_COMPOSITE_TEXTURE_NAMESPACE));
            String vertexSource = this.rewriteCustomTextureDeclarations(
               stageName, this.loadPreprocessedSource(this.dimensionDirectory + name + ".vsh", defines)
            );
            String fragmentSource = this.rewriteCustomTextureDeclarations(
               stageName, this.loadPreprocessedSource(this.dimensionDirectory + name + ".fsh", defines)
            );
            if (vertexSource == null) {
               vertexSource = FULLSCREEN_FALLBACK_VERTEX_SOURCE;
            }

            String transformedVertex = sg.GlslCompatibilityTransformer.transformFullscreen(vertexSource, 0);
            String transformedFragment = sg.GlslCompatibilityTransformer.transformFullscreen(fragmentSource, 1);
            sg.ShaderProgramSource program = this.createProgramSource(name, transformedVertex, transformedFragment, null, false);
            return new sg.ShaderProgramSource(
               name,
               sg.GlslCompatibilityTransformer.addMissingVertexOutputs(transformedVertex, transformedFragment),
               transformedFragment,
               program.directives,
               false
            );
         } catch (RuntimeException loadFailure) {
            this.errors.add(name + ": " + loadFailure.getMessage());
            return null;
         }
      } else {
         return null;
      }
   }

   private sg.ShaderProgramSource createProgramSource(
      String name,
      String vertexSource,
      String fragmentSource,
      sg.ShaderPackProperties.BlendOverride defaultBlend,
      boolean transformInputs
   ) {
      sg.GlslConstantDeclarations constants = new sg.GlslConstantDeclarations();
      constants.scan(vertexSource);
      constants.scan(fragmentSource);
      this.directives.applyConstants(constants);
      sg.ShaderProgramDirectives programDirectives = sg.ShaderProgramDirectives.parse(fragmentSource, constants);
      programDirectives.alphaTest = this.properties.alphaTests.get(name);
      programDirectives.blendOverride = this.properties.blendOverrides.getOrDefault(name, defaultBlend);
      programDirectives.perTargetBlendOverrides = this.properties.perTargetBlendOverrides.get(name);
      sg.ShaderPackProperties.Viewport viewport = this.properties.viewports.get(name);
      if (viewport != null) {
         programDirectives.viewportScale = viewport.scale();
         programDirectives.viewportX = viewport.x();
         programDirectives.viewportY = viewport.y();
      }

      return new sg.ShaderProgramSource(name, vertexSource, fragmentSource, programDirectives, transformInputs);
   }

   static String stageName(sg.ShaderProgramId programId) {
      return programId.fileName().toLowerCase(Locale.ROOT);
   }

   sg.ShaderProgramSource getProgram(sg.ShaderProgramId programId) {
      return this.gbuffersPrograms.get(programId);
   }

   private String loadPreprocessedSource(String path, Map<String, String> defines) {
      String source = this.resources.readExpandedSource(path);
      return source == null ? null : sg.GlslPreprocessor.preprocess(source, defines);
   }

   private void loadProgramSequence(String stageName, List<sg.ShaderProgramSource> programs, Map<String, String> defines) {
      for (int programIndex = 0; programIndex < 100; programIndex++) {
         String name = programIndex == 0 ? stageName : stageName + programIndex;
         programs.add(
            this.resources.exists(this.dimensionDirectory + name + ".fsh")
               ? this.loadFullscreenProgram(name, defines)
               : null
         );
      }

      while (!programs.isEmpty() && programs.get(programs.size() - 1) == null) {
         programs.remove(programs.size() - 1);
      }
   }

   private sg.ShaderProgramSource loadGbuffersProgram(sg.ShaderProgramId programId, Map<String, String> defines) {
      String name = programId.fileName();
      if (this.resources.exists(this.dimensionDirectory + name + ".fsh") && this.isProgramEnabled(name)) {
         try {
            String vertexSource = this.rewriteCustomTextureDeclarations(GBUFFERS_VERTEX_TEXTURE_NAMESPACE, this.loadPreprocessedSource(this.dimensionDirectory + name + ".vsh", defines));
            String fragmentSource = this.rewriteCustomTextureDeclarations(GBUFFERS_FRAGMENT_TEXTURE_NAMESPACE, this.loadPreprocessedSource(this.dimensionDirectory + name + ".fsh", defines));
            if (vertexSource == null) {
               this.errors.add(name + ": нет " + name + ".vsh");
               return null;
            } else {
               return this.createProgramSource(name, vertexSource, fragmentSource, programId.defaultBlend(), true);
            }
         } catch (RuntimeException loadFailure) {
            this.errors.add(name + ": " + loadFailure.getMessage());
            return null;
         }
      } else {
         return null;
      }
   }

   private void prewarmSourceVariants() {
      for (sg.ShaderPackPipeline.PrewarmVariant variant : sg.ShaderPackPipeline.PREWARM_VARIANTS) {
         sg.ShaderProgramSource source = this.findProgramWithFallback(variant.key().programId);
         if (source != null) {
            try {
               source.sourcesForInputs(
                  sg.ShaderPackPipeline.transformInputs(variant.key(), variant.format(), source.directives.alphaTest)
               );
            } catch (RuntimeException prewarmFailure) {
            }
         }
      }
   }

   boolean isProgramEnabled(String name) {
      String condition = this.properties.programConditions.get(this.dimensionDirectory + name);
      if (condition == null) {
         condition = this.properties.programConditions.get(name);
      }

      return condition == null || sg.ShaderOptionBooleanExpression.evaluate(condition, this.definedBooleanOptions::contains);
   }

   private Map<String, String> extractSettingsOptions(Map<String, String> defines, Set<String> settingsOptionNames) {
      Map<String, String> options = new LinkedHashMap<>();
      String settingsSource = this.resources.readWithOptions(BOOLEAN_OPTION_SETTINGS_FILE);
      if (settingsSource == null) {
         return options;
      }

      Set<String> declaredNames = new LinkedHashSet<>();

      for (String line : settingsSource.split(BOOLEAN_OPTION_SETTINGS_LINE_SPLIT_PATTERN)) {
         String trimmedLine = line.trim();
         if (trimmedLine.startsWith(BOOLEAN_OPTION_COMMENT_PREFIX)) {
            trimmedLine = trimmedLine.substring(2).trim();
         }

         if (trimmedLine.startsWith(BOOLEAN_OPTION_DEFINE_DETECTION_PREFIX)) {
            String definition = trimmedLine.substring(BOOLEAN_OPTION_DEFINE_REMOVAL_PREFIX.length()).trim();
            int nameEndIndex = 0;

            while (
               nameEndIndex < definition.length()
                  && (
                     Character.isLetterOrDigit(definition.charAt(nameEndIndex))
                        || definition.charAt(nameEndIndex) == '_'
                  )
            ) {
               nameEndIndex++;
            }

            if (nameEndIndex > 0
               && (
                  nameEndIndex == definition.length()
                     || Character.isWhitespace(definition.charAt(nameEndIndex))
               )) {
               declaredNames.add(definition.substring(0, nameEndIndex));
            }
         }
      }

      List<String> optionNames = new ArrayList<>(declaredNames);
      StringBuilder probeSource = new StringBuilder(this.resources.readExpandedSource(BOOLEAN_OPTION_EXPANDED_SETTINGS_FILE));

      for (int optionIndex = 0; optionIndex < optionNames.size(); optionIndex++) {
         probeSource.append(BOOLEAN_OPTION_CONDITIONAL_START)
            .append(optionNames.get(optionIndex))
            .append('\n')
            .append(BOOLEAN_OPTION_EMITTED_ENABLED_MARKER)
            .append(' ')
            .append(optionIndex)
            .append(' ')
            .append(optionNames.get(optionIndex))
            .append(BOOLEAN_OPTION_CONDITIONAL_END);
      }

      String processedSource;
      try {
         processedSource = sg.GlslPreprocessor.preprocess(probeSource.toString(), defines);
      } catch (RuntimeException preprocessFailure) {
         return options;
      }

      for (String processedLine : processedSource.split(BOOLEAN_OPTION_EXPANDED_LINE_SPLIT_PATTERN)) {
         String markerLine = processedLine.trim();
         if (markerLine.startsWith(BOOLEAN_OPTION_ENABLED_DETECTION_PREFIX)) {
            String marker = markerLine.substring(BOOLEAN_OPTION_ENABLED_REMOVAL_PREFIX.length()).trim();
            int separatorIndex = marker.indexOf(32);
            String indexText = separatorIndex < 0
               ? marker
               : marker.substring(0, separatorIndex);

            try {
               String optionName = optionNames.get(Integer.parseInt(indexText));
               String value = separatorIndex < 0
                  ? ""
                  : marker.substring(separatorIndex + 1).trim();
               options.put(
                  optionName, value.equals(optionName) ? "" : value
               );
            } catch (NumberFormatException | IndexOutOfBoundsException invalidOptionMarker) {
            }
         }
      }

      settingsOptionNames.addAll(declaredNames);
      return options;
   }

   private boolean anyProgramContains(String text) {
      List<sg.ShaderProgramSource> programs = new ArrayList<>(this.gbuffersPrograms.values());
      programs.addAll(this.preparePrograms);
      programs.addAll(this.deferredPrograms);
      programs.addAll(this.compositePrograms);
      programs.addAll(this.shadowCompositePrograms);
      if (this.finalProgram != null) {
         programs.add(this.finalProgram);
      }

      for (sg.ShaderProgramSource program : programs) {
         if (program != null
            && (program.vertexSource.contains(text) || program.fragmentSource.contains(text))) {
            return true;
         }
      }

      return false;
   }

   private String findDimensionDirectory(String dimensionId) {
      String source = this.resources.readUtf8(DIMENSION_PROPERTIES_FILE);
      if (source == null) {
         return null;
      }

      String fallbackDirectory = null;

      for (Entry<String, String> property : sg.OrderedPropertiesParser.parseOrdered(source).entrySet()) {
         if (property.getKey().startsWith(DIMENSION_KEY_DETECTION_PREFIX)) {
            String directory = property.getKey().substring(DIMENSION_KEY_REMOVAL_PREFIX.length());

            for (String selector : sg.OrderedPropertiesParser.splitWords(property.getValue())) {
               if (selector.equals(DIMENSION_WILDCARD)) {
                  fallbackDirectory = directory;
               } else if (selector.equals(dimensionId)
                  || !selector.contains(DIMENSION_NAMESPACE_SEPARATOR) && ("minecraft:" + selector).equals(dimensionId)) {
                  return directory;
               }
            }
         }
      }

      return fallbackDirectory;
   }

   sg.ShaderProgramSource findProgramWithFallback(sg.ShaderProgramId programId) {
      for (sg.ShaderProgramId fallbackId = programId;
         fallbackId != null;
         fallbackId = fallbackId.fallback()
      ) {
         sg.ShaderProgramSource source = this.gbuffersPrograms.get(fallbackId);
         if (source != null) {
            return source;
         }
      }

      return null;
   }

   private void loadComputeSequence(String stageName, Map<String, String> defines) {
      List<List<sg.ComputeProgramSource>> groups = new ArrayList<>();

      for (int programIndex = 0; programIndex < 100; programIndex++) {
         String name = programIndex == 0 ? stageName : stageName + programIndex;
         List<sg.ComputeProgramSource> programs = new ArrayList<>();
         sg.ComputeProgramSource source = this.loadComputeProgram(name, defines);
         if (source != null) {
            programs.add(source);
         }

         for (char suffix = 'a'; suffix <= 'z'; suffix++) {
            sg.ComputeProgramSource suffixedSource = this.loadComputeProgram(
               name + "_" + suffix, defines
            );
            if (suffixedSource == null) {
               break;
            }

            programs.add(suffixedSource);
         }

         groups.add(programs);
      }

      while (!groups.isEmpty() && groups.get(groups.size() - 1).isEmpty()) {
         groups.remove(groups.size() - 1);
      }

      if (!groups.isEmpty()) {
         this.computePrograms.put(stageName, groups);
      }
   }

   private Map<String, String> collectOptionDefaults(Map<String, String> defines) {
      Set<String> settingsNames = new LinkedHashSet<>();
      Map<String, String> defaults = this.extractSettingsOptions(defines, settingsNames);
      Set<String> seenNames = new LinkedHashSet<>(settingsNames);
      seenNames.addAll(defaults.keySet());
      List<String> paths = new ArrayList<>();

      for (sg.ShaderProgramId programId : sg.ShaderProgramId.values()) {
         paths.add(this.dimensionDirectory + programId.fileName() + ".vsh");
         paths.add(this.dimensionDirectory + programId.fileName() + ".fsh");
      }

      for (String stageName : new String[]{OPTION_SCAN_PREPARE_SEQUENCE, OPTION_SCAN_DEFERRED_SEQUENCE, OPTION_SCAN_COMPOSITE_SEQUENCE, OPTION_SCAN_SHADOW_COMPOSITE_SEQUENCE}) {
         for (int programIndex = 0; programIndex < 100; programIndex++) {
            String basePath = this.dimensionDirectory
               + (programIndex == 0 ? stageName : stageName + programIndex);
            if (this.resources.exists(basePath + ".fsh")) {
               paths.add(basePath + ".vsh");
               paths.add(basePath + ".fsh");
            }
         }
      }

      paths.add(this.dimensionDirectory + "final.vsh");
      paths.add(this.dimensionDirectory + "final.fsh");

      for (String path : paths) {
         String source;
         try {
            source = this.resources.readExpandedSource(path);
         } catch (RuntimeException readFailure) {
            continue;
         }

         if (source != null) {
            for (String line : source.split(VALUE_OPTION_SOURCE_LINE_SPLIT_PATTERN)) {
               if (line.indexOf(VALUE_OPTION_DEFINE_MARKER) >= 0) {
                  Matcher valueMatcher = VALUE_OPTION_PATTERN.matcher(line);
                  if (valueMatcher.matches()) {
                     if (seenNames.add(valueMatcher.group(1))) {
                        defaults.put(valueMatcher.group(1), valueMatcher.group(2));
                     }
                  } else {
                     Matcher booleanMatcher = BOOLEAN_OPTION_PATTERN.matcher(line);
                     if (booleanMatcher.matches()
                        && seenNames.add(booleanMatcher.group(2))
                        && booleanMatcher.group(1) == null) {
                        defaults.put(booleanMatcher.group(2), "");
                     }
                  }
               }
            }
         }
      }

      return defaults;
   }

   ShaderPackDefinition(String classpathRoot, String dimensionSelector, Map<String, String> environmentDefines) {
      this(new sg.ShaderPackResources(classpathRoot), dimensionSelector, environmentDefines);
   }

   private String rewriteCustomTextureDeclarations(String stageName, String source) {
      if (source == null) {
         return null;
      }

      String rewrittenSource = source;

      for (sg.ShaderPackProperties.RawTexture texture : this.properties.rawTextures) {
         if (texture.stage().equals(stageName)) {
            rewrittenSource = sg.GlslCompatibilityTransformer.renameSamplerForTarget(
               rewrittenSource, texture.sampler(), texture.type(), texture.name()
            );
         }
      }

      return rewrittenSource;
   }

   private String loadPreprocessedProperties(String path, Map<String, String> defines) {
      try {
         return sg.GlslPreprocessor.preprocessProperties(readTextOrEmpty(this.resources, path), defines);
      } catch (RuntimeException preprocessFailure) {
         this.errors.add(path + ": " + preprocessFailure.getMessage());
         return "";
      }
   }

   private static String readTextOrEmpty(sg.ShaderPackResources resources, String path) {
      String source = resources.readWithOptions(path);
      return source == null ? "" : source;
   }

   private String resolveDimensionDirectory(String selector) {
      String requestedDirectory = selector;
      String dimensionId = null;
      int separatorIndex = selector.indexOf(64);
      if (separatorIndex >= 0) {
         requestedDirectory = selector.substring(0, separatorIndex);
         dimensionId = selector.substring(separatorIndex + 1);
      }

      String mappedDirectory = dimensionId == null ? null : this.findDimensionDirectory(dimensionId);
      String directory = mappedDirectory != null ? mappedDirectory : requestedDirectory;
      Boolean isDirectory = this.resources.isDirectory(directory);
      if (isDirectory != null) {
         return isDirectory ? directory + "/" : "";
      } else {
         return !this.resources.exists(directory + "/gbuffers_basic.fsh")
               && !this.resources.exists(directory + "/final.fsh")
            ? ""
            : directory + "/";
      }
   }

   private sg.ComputeProgramSource loadComputeProgram(String name, Map<String, String> defines) {
      if (this.resources.exists(this.dimensionDirectory + name + ".csh") && this.isProgramEnabled(name)) {
         try {
            String stageName = name.startsWith(COMPUTE_PREPARE_PROGRAM_PREFIX)
               ? COMPUTE_PREPARE_TEXTURE_NAMESPACE
               : (name.startsWith(COMPUTE_DEFERRED_PROGRAM_PREFIX) ? COMPUTE_DEFERRED_TEXTURE_NAMESPACE : (name.startsWith(COMPUTE_SHADOW_COMPOSITE_PROGRAM_PREFIX) ? COMPUTE_SHADOW_COMPOSITE_TEXTURE_NAMESPACE : COMPUTE_COMPOSITE_TEXTURE_NAMESPACE));
            String source = this.rewriteCustomTextureDeclarations(
               stageName, this.loadPreprocessedSource(this.dimensionDirectory + name + ".csh", defines)
            );
            return source == null ? null : sg.ComputeProgramSource.of(name, sg.GlslCompatibilityTransformer.transformCompute(source));
         } catch (RuntimeException loadFailure) {
            this.errors.add(name + ": " + loadFailure.getMessage());
            return null;
         }
      } else {
         return null;
      }
   }

   ShaderPackDefinition(sg.ShaderPackResources resources, String dimensionSelector, Map<String, String> environmentDefines) {
      this.resources = resources;
      Map<String, String> propertyDefines = new LinkedHashMap<>(environmentDefines);
      this.dimensionDirectory = this.resolveDimensionDirectory(dimensionSelector);
      Map<String, String> optionDefaults = this.collectOptionDefaults(propertyDefines);
      Set<String> booleanOptions = new LinkedHashSet<>();
      optionDefaults.forEach((name, value) -> {
         if (value.isEmpty()) {
            booleanOptions.add(name);
         }
      });
      this.definedBooleanOptions = booleanOptions;
      propertyDefines.putAll(optionDefaults);
      this.properties = sg.ShaderPackProperties.parse(sg.OrderedPropertiesParser.parseOrdered(this.loadPreprocessedProperties(SHADER_PROPERTIES_FILE, propertyDefines)));
      List<String> unsupportedFeatures = new ArrayList<>(this.properties.requiredFeatures);
      unsupportedFeatures.removeAll(sg.ShaderEnvironmentDefines.SUPPORTED_FEATURES);
      if (!unsupportedFeatures.isEmpty()) {
         throw new IllegalStateException("пак требует возможностей, которых нет в клиенте: " + String.join(UNSUPPORTED_FEATURE_SEPARATOR, unsupportedFeatures));
      }

      this.blockIds = sg.ShaderBlockIdMap.parse(this.loadPreprocessedProperties(BLOCK_ID_PROPERTIES_FILE, propertyDefines));
      this.itemIds = sg.ShaderItemIdMap.parse(this.loadPreprocessedProperties(ITEM_ID_PROPERTIES_FILE, propertyDefines));
      this.entityIds = sg.ShaderEntityIdMap.parse(this.loadPreprocessedProperties(ENTITY_ID_PROPERTIES_FILE, propertyDefines));

      for (sg.ShaderProgramId programId : sg.ShaderProgramId.values()) {
         if (programId != sg.ShaderProgramId.FINAL) {
            sg.ShaderProgramSource source = this.loadGbuffersProgram(programId, environmentDefines);
            if (source != null) {
               this.gbuffersPrograms.put(programId, source);
               this.usesBlockEntityId = this.usesBlockEntityId || source.vertexSource.contains(VERTEX_BLOCK_ENTITY_ID_DETECTION_NAME) || source.fragmentSource.contains(FRAGMENT_BLOCK_ENTITY_ID_DETECTION_NAME);
               this.usesEntityTangents = this.usesEntityTangents
                  || programId != sg.ShaderProgramId.TERRAIN
                     && programId != sg.ShaderProgramId.WATER
                     && programId != sg.ShaderProgramId.BLOCK
                     && source.vertexSource.contains(ENTITY_TANGENT_DETECTION_ATTRIBUTE);
               this.usesRenderedItemId = this.usesRenderedItemId || source.vertexSource.contains(VERTEX_RENDERED_ITEM_ID_DETECTION_NAME) || source.fragmentSource.contains(FRAGMENT_RENDERED_ITEM_ID_DETECTION_NAME);
            }
         }
      }

      this.finalProgram = this.loadFullscreenProgram(FINAL_FULLSCREEN_PROGRAM_NAME, environmentDefines);
      this.loadProgramSequence(PREPARE_FULLSCREEN_SEQUENCE, this.preparePrograms, environmentDefines);
      this.loadProgramSequence(DEFERRED_FULLSCREEN_SEQUENCE, this.deferredPrograms, environmentDefines);
      this.loadProgramSequence(COMPOSITE_FULLSCREEN_SEQUENCE, this.compositePrograms, environmentDefines);
      this.loadProgramSequence(SHADOW_COMPOSITE_FULLSCREEN_SEQUENCE, this.shadowCompositePrograms, environmentDefines);

      for (String stageName : new String[]{PREPARE_COMPUTE_SEQUENCE, DEFERRED_COMPUTE_SEQUENCE, COMPOSITE_COMPUTE_SEQUENCE, SHADOW_COMPOSITE_COMPUTE_SEQUENCE}) {
         this.loadComputeSequence(stageName, environmentDefines);
      }

      for (int setupIndex = 0; setupIndex < 100; setupIndex++) {
         sg.ComputeProgramSource setupSource = this.loadComputeProgram(
            setupIndex == 0 ? INITIAL_SETUP_COMPUTE_PROGRAM_NAME : "setup" + setupIndex, environmentDefines
         );
         if (setupSource != null) {
            this.setupComputePrograms.add(setupSource);
         }
      }

      this.usesCenterDepthSmooth = this.anyProgramContains(CENTER_DEPTH_SMOOTH_DETECTION_NAME);
      if (!this.errors.isEmpty()) {
         LOGGER.warn(SKIPPED_PROGRAMS_WARNING, dimensionSelector, this.errors.size(), String.join(PROGRAM_ERROR_SEPARATOR, this.errors));
      }

      this.prewarmSourceVariants();
   }
}

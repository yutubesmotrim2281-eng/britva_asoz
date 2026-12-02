package sg;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class ShaderPackProperties {
   static final Set<String> IGNORED_KEYS = Set.of(
      sg.ShaderPackProperties.IGNORED_DISTANT_SHADOW_KEY,
      sg.ShaderPackProperties.IGNORED_DISTANT_CLOUDS_KEY,
      sg.ShaderPackProperties.IGNORED_DISTANT_TERRAIN_KEY,
      sg.ShaderPackProperties.IGNORED_DISTANT_WATER_KEY,
      sg.ShaderPackProperties.IGNORED_ANISOTROPY_KEY,
      sg.ShaderPackProperties.IGNORED_COLOR_CORRECTION_KEY,
      sg.ShaderPackProperties.IGNORED_FRAME_MOD_KEY,
      sg.ShaderPackProperties.IGNORED_VOXELIZE_LIGHT_BLOCKS_KEY,
      sg.ShaderPackProperties.IGNORED_NAME_KEY,
      sg.ShaderPackProperties.IGNORED_DESCRIPTION_KEY,
      sg.ShaderPackProperties.IGNORED_PROFILE_KEY
   );
   final Map<String, sg.ShaderPackProperties.AlphaTest> alphaTests = new LinkedHashMap<>();
   final Map<String, sg.ShaderPackProperties.BlendOverride> blendOverrides = new LinkedHashMap<>();
   final Map<String, Map<Integer, sg.ShaderPackProperties.BlendOverride>> perTargetBlendOverrides = new LinkedHashMap<>();
   final Map<String, Map<Integer, Boolean>> bufferFlips = new LinkedHashMap<>();
   final Map<String, sg.ShaderPackProperties.Viewport> viewports = new LinkedHashMap<>();
   final Map<Integer, sg.ShaderPackProperties.BufferSize> bufferSizes = new LinkedHashMap<>();
   final List<sg.ShaderPackProperties.ImageSpec> images = new ArrayList<>();
   final Map<Integer, Integer> bufferObjects = new LinkedHashMap<>();
   final Map<String, String> programConditions = new LinkedHashMap<>();
   final Map<String, Map<String, String>> stageTextures = new LinkedHashMap<>();
   final List<sg.ShaderPackProperties.RawTexture> rawTextures = new ArrayList<>();
   final Map<String, String> customTextures = new LinkedHashMap<>();
   final List<sg.ShaderPackProperties.CustomUniform> customUniforms = new ArrayList<>();
   String noiseTexture;
   Boolean separateAmbientOcclusion;
   Boolean oldLighting;
   Boolean oldHandLight;
   Boolean dynamicHandLight;
   String shadowCulling;
   boolean separateEntityDraws;
   Boolean shadowTerrain;
   Boolean shadowTranslucent;
   Boolean shadowEntities;
   Boolean shadowPlayer;
   Boolean shadowBlockEntities;
   Boolean shadowEnabled;
   Boolean sun;
   Boolean moon;
   Boolean stars;
   Boolean sky;
   Boolean vignette;
   Boolean underwaterOverlay;
   Boolean frustumCulling;
   Boolean occlusionCulling;
   Boolean rainDepth;
   Boolean beaconBeamDepth;
   Boolean weather;
   String clouds;
   String particleOrdering;
   Boolean prepareBeforeShadow;
   final List<String> requiredFeatures = new ArrayList<>();
   final List<String> optionalFeatures = new ArrayList<>();
   private static final String NOISE_TEXTURE_KEY = "texture.noise";
   private static final String CLOUDS_KEY = "clouds";
   private static final String SEPARATE_ENTITY_DRAWS_KEY = "separateEntityDraws";
   private static final String PARTICLE_ORDERING_KEY = "particles.ordering";
   private static final String PARTICLES_BEFORE_DEFERRED_KEY = "particles.before.deferred";
   private static final String OLD_HAND_LIGHT_KEY = "oldHandLight";
   private static final String DYNAMIC_HAND_LIGHT_KEY = "dynamicHandLight";
   private static final String SHADOW_CULLING_KEY = "shadow.culling";
   private static final String SEPARATE_AMBIENT_OCCLUSION_KEY = "separateAo";
   private static final String OLD_LIGHTING_KEY = "oldLighting";
   private static final String SHADOW_TERRAIN_KEY = "shadowTerrain";
   private static final String SHADOW_TRANSLUCENT_KEY = "shadowTranslucent";
   private static final String SHADOW_ENTITIES_KEY = "shadowEntities";
   private static final String SHADOW_PLAYER_KEY = "shadowPlayer";
   private static final String SHADOW_BLOCK_ENTITIES_KEY = "shadowBlockEntities";
   private static final String SHADOW_ENABLED_KEY = "shadow.enabled";
   private static final String SUN_KEY = "sun";
   private static final String MOON_KEY = "moon";
   private static final String STARS_KEY = "stars";
   private static final String SKY_KEY = "sky";
   private static final String VIGNETTE_KEY = "vignette";
   private static final String UNDERWATER_OVERLAY_KEY = "underwaterOverlay";
   private static final String FRUSTUM_CULLING_KEY = "frustum.culling";
   private static final String OCCLUSION_CULLING_KEY = "occlusion.culling";
   private static final String RAIN_DEPTH_KEY = "rain.depth";
   private static final String BEACON_BEAM_DEPTH_KEY = "beacon.beam.depth";
   private static final String WEATHER_KEY = "weather";
   private static final String PREPARE_BEFORE_SHADOW_KEY = "prepareBeforeShadow";
   private static final String REQUIRED_FEATURES_KEY = "iris.features.required";
   private static final String OPTIONAL_FEATURES_KEY = "iris.features.optional";
   private static final String PARTICLES_BEFORE_VALUE = "BEFORE";
   private static final String PARTICLES_AFTER_VALUE = "AFTER";
   private static final String ALPHA_TEST_PREFIX = "alphaTest.";
   private static final String ALPHA_TEST_NAME_PREFIX = "alphaTest.";
   private static final String BLEND_PREFIX = "blend.";
   private static final String BLEND_TARGET_SEPARATOR_PREFIX = "blend.";
   private static final String BLEND_NAME_PREFIX = "blend.";
   private static final String PER_TARGET_BLEND_PREFIX = "blend.";
   private static final String PER_TARGET_BLEND_NAME_PREFIX = "blend.";
   private static final String VIEWPORT_SCALE_PREFIX = "scale.";
   private static final String VIEWPORT_NAME_PREFIX = "scale.";
   private static final String BUFFER_SIZE_PREFIX = "size.buffer.";
   private static final String BUFFER_SIZE_NAME_PREFIX = "size.buffer.";
   private static final String PROGRAM_CONDITION_PREFIX = "program.";
   private static final String PROGRAM_CONDITION_SUFFIX = ".enabled";
   private static final String PROGRAM_CONDITION_NAME_PREFIX = "program.";
   private static final String PROGRAM_CONDITION_NAME_SUFFIX = ".enabled";
   private static final String BUFFER_FLIP_PREFIX = "flip.";
   private static final String BUFFER_FLIP_NAME_PREFIX = "flip.";
   private static final String IMAGE_PREFIX = "image.";
   private static final String IMAGE_NAME_PREFIX = "image.";
   private static final String BUFFER_OBJECT_PREFIX = "bufferObject.";
   private static final String BUFFER_OBJECT_INDEX_PREFIX = "bufferObject.";
   private static final String CUSTOM_TEXTURE_PREFIX = "customTexture.";
   private static final String CUSTOM_TEXTURE_NAME_PREFIX = "customTexture.";
   private static final String STAGE_TEXTURE_PREFIX = "texture.";
   private static final String STAGE_TEXTURE_NAME_PREFIX = "texture.";
   private static final String VARIABLE_PREFIX = "variable.";
   private static final String UNIFORM_PREFIX = "uniform.";
   private static final String UNIFORM_KIND_PREFIX = "uniform.";
   private static final String UNIFORM_NAME_PREFIX = "uniform.";
   private static final String VARIABLE_NAME_PREFIX = "variable.";
   private static final String COLORTEX_PREFIX = "colortex";
   private static final String COLORTEX_INDEX_PREFIX = "colortex";
   private static final String TRUE_BOOLEAN_TOKEN = "true";
   private static final String TRUE_NUMERIC_TOKEN = "1";
   private static final String FALSE_BOOLEAN_TOKEN = "false";
   private static final String FALSE_NUMERIC_TOKEN = "0";
   private static final String IGNORED_DISTANT_SHADOW_KEY = "dhShadow.enabled";
   private static final String IGNORED_DISTANT_CLOUDS_KEY = "dhClouds";
   private static final String IGNORED_DISTANT_TERRAIN_KEY = "dhTerrain";
   private static final String IGNORED_DISTANT_WATER_KEY = "dhWater";
   private static final String IGNORED_ANISOTROPY_KEY = "breaksAnisotropy";
   private static final String IGNORED_COLOR_CORRECTION_KEY = "supportsColorCorrection";
   private static final String IGNORED_FRAME_MOD_KEY = "frameMod";
   private static final String IGNORED_VOXELIZE_LIGHT_BLOCKS_KEY = "voxelizeLightBlocks";
   private static final String IGNORED_NAME_KEY = "name";
   private static final String IGNORED_DESCRIPTION_KEY = "description";
   private static final String IGNORED_PROFILE_KEY = "profile";

   static boolean booleanOrDefault(Boolean value, boolean fallback) {
      return value == null ? fallback : value;
   }

   private static Boolean parseBoolean(String value) {
      if (value.equals(TRUE_BOOLEAN_TOKEN) || value.equals(TRUE_NUMERIC_TOKEN)) {
         return Boolean.TRUE;
      } else {
         return !value.equals(FALSE_BOOLEAN_TOKEN) && !value.equals(FALSE_NUMERIC_TOKEN) ? null : Boolean.FALSE;
      }
   }

   static sg.ShaderPackProperties parse(Map<String, String> properties) {
      sg.ShaderPackProperties result = new sg.ShaderPackProperties();
      properties.forEach(result::applyProperty);
      return result;
   }

   static int colorBufferIndex(String name) {
      for (int aliasIndex = 0; aliasIndex < sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES.length; aliasIndex++) {
         if (sg.ShaderPackDirectives.COLOR_BUFFER_ALIASES[aliasIndex].equals(name)) {
            return aliasIndex;
         }
      }

      if (name.startsWith(COLORTEX_PREFIX)) {
         try {
            return Integer.parseInt(name.substring(COLORTEX_INDEX_PREFIX.length()));
         } catch (NumberFormatException invalidBufferIndex) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private void applyProperty(String key, String value) {
      String trimmedValue = value.trim();
      switch (key) {
         case NOISE_TEXTURE_KEY:
            this.noiseTexture = trimmedValue;
            return;
         case CLOUDS_KEY:
            this.clouds = trimmedValue;
            return;
         case SEPARATE_ENTITY_DRAWS_KEY:
            this.separateEntityDraws = Boolean.TRUE.equals(parseBoolean(trimmedValue));
            return;
         case PARTICLE_ORDERING_KEY:
            this.particleOrdering = trimmedValue.toUpperCase(Locale.ROOT);
            return;
         case PARTICLES_BEFORE_DEFERRED_KEY:
            this.particleOrdering = Boolean.parseBoolean(trimmedValue) ? PARTICLES_BEFORE_VALUE : PARTICLES_AFTER_VALUE;
            return;
         case OLD_HAND_LIGHT_KEY:
            this.oldHandLight = parseBoolean(trimmedValue);
            return;
         case DYNAMIC_HAND_LIGHT_KEY:
            this.dynamicHandLight = parseBoolean(trimmedValue);
            return;
         case SHADOW_CULLING_KEY:
            this.shadowCulling = trimmedValue.trim().toUpperCase(Locale.ROOT);
            return;
         case SEPARATE_AMBIENT_OCCLUSION_KEY:
            this.separateAmbientOcclusion = parseBoolean(trimmedValue);
            return;
         case OLD_LIGHTING_KEY:
            this.oldLighting = parseBoolean(trimmedValue);
            return;
         case SHADOW_TERRAIN_KEY:
            this.shadowTerrain = parseBoolean(trimmedValue);
            return;
         case SHADOW_TRANSLUCENT_KEY:
            this.shadowTranslucent = parseBoolean(trimmedValue);
            return;
         case SHADOW_ENTITIES_KEY:
            this.shadowEntities = parseBoolean(trimmedValue);
            return;
         case SHADOW_PLAYER_KEY:
            this.shadowPlayer = parseBoolean(trimmedValue);
            return;
         case SHADOW_BLOCK_ENTITIES_KEY:
            this.shadowBlockEntities = parseBoolean(trimmedValue);
            return;
         case SHADOW_ENABLED_KEY:
            this.shadowEnabled = parseBoolean(trimmedValue);
            return;
         case SUN_KEY:
            this.sun = parseBoolean(trimmedValue);
            return;
         case MOON_KEY:
            this.moon = parseBoolean(trimmedValue);
            return;
         case STARS_KEY:
            this.stars = parseBoolean(trimmedValue);
            return;
         case SKY_KEY:
            this.sky = parseBoolean(trimmedValue);
            return;
         case VIGNETTE_KEY:
            this.vignette = parseBoolean(trimmedValue);
            return;
         case UNDERWATER_OVERLAY_KEY:
            this.underwaterOverlay = parseBoolean(trimmedValue);
            return;
         case FRUSTUM_CULLING_KEY:
            this.frustumCulling = parseBoolean(trimmedValue);
            return;
         case OCCLUSION_CULLING_KEY:
            this.occlusionCulling = parseBoolean(trimmedValue);
            return;
         case RAIN_DEPTH_KEY:
            this.rainDepth = parseBoolean(trimmedValue);
            return;
         case BEACON_BEAM_DEPTH_KEY:
            this.beaconBeamDepth = parseBoolean(trimmedValue);
            return;
         case WEATHER_KEY:
            List<String> weatherTokens = sg.OrderedPropertiesParser.splitWords(trimmedValue);
            this.weather = weatherTokens.isEmpty() ? null : parseBoolean(weatherTokens.get(0));
            return;
         case PREPARE_BEFORE_SHADOW_KEY:
            this.prepareBeforeShadow = parseBoolean(trimmedValue);
            return;
         case REQUIRED_FEATURES_KEY:
            this.requiredFeatures.addAll(sg.OrderedPropertiesParser.splitWords(trimmedValue.toUpperCase(Locale.ROOT)));
            return;
         case OPTIONAL_FEATURES_KEY:
            this.optionalFeatures.addAll(sg.OrderedPropertiesParser.splitWords(trimmedValue.toUpperCase(Locale.ROOT)));
            return;
         default:
            if (!IGNORED_KEYS.contains(key)) {
               if (key.startsWith(ALPHA_TEST_PREFIX)) {
                  this.alphaTests.put(key.substring(ALPHA_TEST_NAME_PREFIX.length()), sg.ShaderPackProperties.AlphaTest.parse(trimmedValue));
               } else if (key.startsWith(BLEND_PREFIX) && key.indexOf(46, BLEND_TARGET_SEPARATOR_PREFIX.length()) < 0) {
                  this.blendOverrides.put(key.substring(BLEND_NAME_PREFIX.length()), sg.ShaderPackProperties.BlendOverride.parse(trimmedValue));
               } else if (key.startsWith(PER_TARGET_BLEND_PREFIX)) {
                  String blendTarget = key.substring(PER_TARGET_BLEND_NAME_PREFIX.length());
                  int blendSeparator = blendTarget.lastIndexOf(46);
                  int blendBufferIndex = colorBufferIndex(blendTarget.substring(blendSeparator + 1));
                  if (blendBufferIndex >= 0) {
                     this.perTargetBlendOverrides
                        .computeIfAbsent(blendTarget.substring(0, blendSeparator), programName -> new LinkedHashMap<>())
                        .put(blendBufferIndex, sg.ShaderPackProperties.BlendOverride.parse(trimmedValue));
                  }
               } else if (key.startsWith(VIEWPORT_SCALE_PREFIX)) {
                  List<String> viewportTokens = sg.OrderedPropertiesParser.splitWords(trimmedValue);

                  try {
                     float scale = Float.parseFloat(viewportTokens.get(0));
                     float offsetX = viewportTokens.size() > 1 ? Float.parseFloat(viewportTokens.get(1)) : 0.0F;
                     float offsetY = viewportTokens.size() > 2 ? Float.parseFloat(viewportTokens.get(2)) : 0.0F;
                     this.viewports
                        .put(
                           key.substring(VIEWPORT_NAME_PREFIX.length()),
                           new sg.ShaderPackProperties.Viewport(scale, offsetX, offsetY)
                        );
                  } catch (NumberFormatException invalidViewport) {
                  }
               } else if (key.startsWith(BUFFER_SIZE_PREFIX)) {
                  int sizeBufferIndex = colorBufferIndex(key.substring(BUFFER_SIZE_NAME_PREFIX.length()));
                  List<String> sizeTokens = sg.OrderedPropertiesParser.splitWords(trimmedValue);
                  sg.ShaderPackProperties.BufferSize bufferSize = sizeTokens.size() < 2
                     ? null
                     : sg.ShaderPackProperties.BufferSize.parse(sizeTokens.get(0), sizeTokens.get(1));
                  if (sizeBufferIndex >= 0 && bufferSize != null) {
                     this.bufferSizes.put(sizeBufferIndex, bufferSize);
                  }
               } else if (key.startsWith(PROGRAM_CONDITION_PREFIX) && key.endsWith(PROGRAM_CONDITION_SUFFIX)) {
                  this.programConditions.put(key.substring(PROGRAM_CONDITION_NAME_PREFIX.length(), key.length() - PROGRAM_CONDITION_NAME_SUFFIX.length()), trimmedValue);
               } else if (key.startsWith(BUFFER_FLIP_PREFIX)) {
                  String flipTarget = key.substring(BUFFER_FLIP_NAME_PREFIX.length());
                  int flipSeparator = flipTarget.indexOf(46);
                  if (flipSeparator > 0) {
                     int flipBufferIndex = colorBufferIndex(flipTarget.substring(flipSeparator + 1));
                     if (flipBufferIndex >= 0) {
                        this.bufferFlips
                           .computeIfAbsent(
                              flipTarget.substring(0, flipSeparator), programName -> new LinkedHashMap<>()
                           )
                           .put(flipBufferIndex, Boolean.TRUE.equals(parseBoolean(trimmedValue)));
                     }
                  }
               } else if (key.startsWith(IMAGE_PREFIX)) {
                  sg.ShaderPackProperties.ImageSpec imageSpec = sg.ShaderPackProperties.ImageSpec.parse(
                     key.substring(IMAGE_NAME_PREFIX.length()), sg.OrderedPropertiesParser.splitWords(trimmedValue)
                  );
                  if (imageSpec != null) {
                     this.images.add(imageSpec);
                  }
               } else if (key.startsWith(BUFFER_OBJECT_PREFIX)) {
                  List<String> bufferObjectTokens = sg.OrderedPropertiesParser.splitWords(trimmedValue);

                  try {
                     int bufferObjectIndex = Integer.parseInt(key.substring(BUFFER_OBJECT_INDEX_PREFIX.length()).trim());
                     this.bufferObjects.put(bufferObjectIndex, Integer.parseInt(bufferObjectTokens.get(0)));
                  } catch (NumberFormatException | IndexOutOfBoundsException invalidBufferObject) {
                  }
               } else if (key.startsWith(CUSTOM_TEXTURE_PREFIX)) {
                  this.customTextures.put(key.substring(CUSTOM_TEXTURE_NAME_PREFIX.length()), trimmedValue);
               } else if (key.startsWith(STAGE_TEXTURE_PREFIX)) {
                  String textureTarget = key.substring(STAGE_TEXTURE_NAME_PREFIX.length());
                  int stageSeparator = textureTarget.indexOf(46);
                  if (stageSeparator > 0) {
                     String stageName = textureTarget.substring(0, stageSeparator);
                     String samplerName = textureTarget.substring(stageSeparator + 1);
                     int samplerSuffixSeparator = samplerName.indexOf(46);
                     if (samplerSuffixSeparator > 0) {
                        samplerName = samplerName.substring(0, samplerSuffixSeparator);
                     }

                     List<String> textureTokens = sg.OrderedPropertiesParser.splitWords(trimmedValue);
                     if (textureTokens.size() > 1) {
                        this.rawTextures
                           .add(
                              new sg.ShaderPackProperties.RawTexture(
                                 stageName,
                                 samplerName,
                                 textureTokens.get(1).toUpperCase(Locale.ROOT),
                                 "customtex" + this.rawTextures.size(),
                                 trimmedValue
                              )
                           );
                     } else {
                        this.stageTextures
                           .computeIfAbsent(stageName, newStageName -> new LinkedHashMap<>())
                           .put(samplerName, trimmedValue);
                     }
                  }
               } else if (key.startsWith(VARIABLE_PREFIX) || key.startsWith(UNIFORM_PREFIX)) {
                  boolean uniform = key.startsWith(UNIFORM_KIND_PREFIX);
                  String uniformTarget = key.substring(uniform ? UNIFORM_NAME_PREFIX.length() : VARIABLE_NAME_PREFIX.length());
                  int uniformSeparator = uniformTarget.indexOf(46);
                  if (uniformSeparator > 0) {
                     this.customUniforms
                        .add(
                           new sg.ShaderPackProperties.CustomUniform(
                              uniformTarget.substring(0, uniformSeparator),
                              uniformTarget.substring(uniformSeparator + 1),
                              trimmedValue,
                              uniform
                           )
                        );
                  }
               }
            }
      }
   }

   static final class AlphaTest {
      static final sg.ShaderPackProperties.AlphaTest OFF = new sg.ShaderPackProperties.AlphaTest(null, 0.0F);
      static final sg.ShaderPackProperties.AlphaTest GREATER_POINT_ONE = new sg.ShaderPackProperties.AlphaTest(
         sg.ShaderPackProperties.AlphaTest.POINT_ONE_OPERATOR, sg.ShaderPackProperties.AlphaTest.POINT_ONE_REFERENCE
      );
      static final sg.ShaderPackProperties.AlphaTest GREATER_POINT_FIVE = new sg.ShaderPackProperties.AlphaTest(
         sg.ShaderPackProperties.AlphaTest.POINT_FIVE_OPERATOR, sg.ShaderPackProperties.AlphaTest.POINT_FIVE_REFERENCE
      );
      static final sg.ShaderPackProperties.AlphaTest GREATER_EPSILON = new sg.ShaderPackProperties.AlphaTest(
         sg.ShaderPackProperties.AlphaTest.EPSILON_OPERATOR, sg.ShaderPackProperties.AlphaTest.EPSILON_REFERENCE
      );
      final String operator;
      final float reference;
      private static final String OFF_TOKEN = "off";
      private static final String FALSE_TOKEN = "false";
      private static final String GREATER_FUNCTION = "GREATER";
      private static final String GREATER_OR_EQUAL_FUNCTION = "GEQUAL";
      private static final String LESS_FUNCTION = "LESS";
      private static final String LESS_OR_EQUAL_FUNCTION = "LEQUAL";
      private static final String EQUAL_FUNCTION = "EQUAL";
      private static final String NOT_EQUAL_FUNCTION = "NOTEQUAL";
      private static final String ALWAYS_FUNCTION = "ALWAYS";
      private static final String NEVER_FUNCTION = "NEVER";
      private static final String GREATER_OPERATOR = ">";
      private static final String GREATER_OR_EQUAL_OPERATOR = ">=";
      private static final String LESS_OPERATOR = "<";
      private static final String LESS_OR_EQUAL_OPERATOR = "<=";
      private static final String EQUAL_OPERATOR = "==";
      private static final String NOT_EQUAL_OPERATOR = "!=";
      private static final String POINT_ONE_OPERATOR = ">";
      private static final float POINT_ONE_REFERENCE = 0.1F;
      private static final String POINT_FIVE_OPERATOR = ">";
      private static final float POINT_FIVE_REFERENCE = 0.5F;
      private static final String EPSILON_OPERATOR = ">";
      private static final float EPSILON_REFERENCE = 1.0E-4F;

      private static String comparisonOperator(String function) {
         switch (function.toUpperCase(Locale.ROOT)) {
            case GREATER_FUNCTION:
               return GREATER_OPERATOR;
            case GREATER_OR_EQUAL_FUNCTION:
               return GREATER_OR_EQUAL_OPERATOR;
            case LESS_FUNCTION:
               return LESS_OPERATOR;
            case LESS_OR_EQUAL_FUNCTION:
               return LESS_OR_EQUAL_OPERATOR;
            case EQUAL_FUNCTION:
               return EQUAL_OPERATOR;
            case NOT_EQUAL_FUNCTION:
               return NOT_EQUAL_OPERATOR;
            case ALWAYS_FUNCTION:
            case NEVER_FUNCTION:
            default:
               return null;
         }
      }

      AlphaTest(String operator, float reference) {
         this.operator = operator;
         this.reference = reference;
      }

      static sg.ShaderPackProperties.AlphaTest parse(String value) {
         if (!value.equals(OFF_TOKEN) && !value.equals(FALSE_TOKEN)) {
            List<String> tokens = sg.OrderedPropertiesParser.splitWords(value);
            if (tokens.size() < 2) {
               return OFF;
            }

            String operator = comparisonOperator(tokens.get(0));

            try {
               return operator == null
                  ? OFF
                  : new sg.ShaderPackProperties.AlphaTest(operator, Float.parseFloat(tokens.get(1)));
            } catch (NumberFormatException invalidReference) {
               return OFF;
            }
         } else {
            return OFF;
         }
      }

      boolean isEnabled() {
         return this.operator != null;
      }
   }

   static final class BlendOverride {
      static final sg.ShaderPackProperties.BlendOverride OFF = new sg.ShaderPackProperties.BlendOverride(true, 0, 0, 0, 0);
      final boolean disabled;
      final int sourceRgb;
      final int destinationRgb;
      final int sourceAlpha;
      final int destinationAlpha;
      private static final String OFF_TOKEN = "off";
      private static final String ZERO_FACTOR = "ZERO";
      private static final String ONE_FACTOR = "ONE";
      private static final String SOURCE_COLOR_FACTOR = "SRC_COLOR";
      private static final String ONE_MINUS_SOURCE_COLOR_FACTOR = "ONE_MINUS_SRC_COLOR";
      private static final String SOURCE_ALPHA_FACTOR = "SRC_ALPHA";
      private static final String ONE_MINUS_SOURCE_ALPHA_FACTOR = "ONE_MINUS_SRC_ALPHA";
      private static final String DESTINATION_ALPHA_FACTOR = "DST_ALPHA";
      private static final String ONE_MINUS_DESTINATION_ALPHA_FACTOR = "ONE_MINUS_DST_ALPHA";
      private static final String DESTINATION_COLOR_FACTOR = "DST_COLOR";
      private static final String ONE_MINUS_DESTINATION_COLOR_FACTOR = "ONE_MINUS_DST_COLOR";
      private static final String SOURCE_ALPHA_SATURATE_FACTOR = "SRC_ALPHA_SATURATE";
      private static final String CONSTANT_COLOR_FACTOR = "CONSTANT_COLOR";
      private static final String ONE_MINUS_CONSTANT_COLOR_FACTOR = "ONE_MINUS_CONSTANT_COLOR";
      private static final String CONSTANT_ALPHA_FACTOR = "CONSTANT_ALPHA";
      private static final String ONE_MINUS_CONSTANT_ALPHA_FACTOR = "ONE_MINUS_CONSTANT_ALPHA";
      private static final int GL_CONSTANT_COLOR = 32769;
      private static final int GL_ONE_MINUS_CONSTANT_COLOR = 32770;
      private static final int GL_CONSTANT_ALPHA = 32771;
      private static final int GL_ONE_MINUS_CONSTANT_ALPHA = 32772;

      static sg.ShaderPackProperties.BlendOverride parse(String value) {
         if (value.equals(OFF_TOKEN)) {
            return OFF;
         }

         List<String> factors = sg.OrderedPropertiesParser.splitWords(value);
         return factors.size() < 4
            ? null
            : new sg.ShaderPackProperties.BlendOverride(
               false,
               blendFactor(factors.get(0)),
               blendFactor(factors.get(1)),
               blendFactor(factors.get(2)),
               blendFactor(factors.get(3))
            );
      }

      BlendOverride(
         boolean disabled, int sourceRgb, int destinationRgb, int sourceAlpha, int destinationAlpha
      ) {
         this.disabled = disabled;
         this.sourceRgb = sourceRgb;
         this.destinationRgb = destinationRgb;
         this.sourceAlpha = sourceAlpha;
         this.destinationAlpha = destinationAlpha;
      }

      private static int blendFactor(String name) {
         switch (name.toUpperCase(Locale.ROOT)) {
            case ZERO_FACTOR:
               return 0;
            case ONE_FACTOR:
               return 1;
            case SOURCE_COLOR_FACTOR:
               return 768;
            case ONE_MINUS_SOURCE_COLOR_FACTOR:
               return 769;
            case SOURCE_ALPHA_FACTOR:
               return 770;
            case ONE_MINUS_SOURCE_ALPHA_FACTOR:
               return 771;
            case DESTINATION_ALPHA_FACTOR:
               return 772;
            case ONE_MINUS_DESTINATION_ALPHA_FACTOR:
               return 773;
            case DESTINATION_COLOR_FACTOR:
               return 774;
            case ONE_MINUS_DESTINATION_COLOR_FACTOR:
               return 775;
            case SOURCE_ALPHA_SATURATE_FACTOR:
               return 776;
            case CONSTANT_COLOR_FACTOR:
               return GL_CONSTANT_COLOR;
            case ONE_MINUS_CONSTANT_COLOR_FACTOR:
               return GL_ONE_MINUS_CONSTANT_COLOR;
            case CONSTANT_ALPHA_FACTOR:
               return GL_CONSTANT_ALPHA;
            case ONE_MINUS_CONSTANT_ALPHA_FACTOR:
               return GL_ONE_MINUS_CONSTANT_ALPHA;
            default:
               return 1;
         }
      }

      static sg.ShaderPackProperties.BlendOverride additive() {
         return new sg.ShaderPackProperties.BlendOverride(false, 770, 1, 0, 1);
      }
   }

   record BufferSize(boolean relativeX, float x, boolean relativeY, float y) {
      int height(int framebufferHeight) {
         return Math.max(1, (int)(this.relativeY ? framebufferHeight * this.y : this.y));
      }

      static sg.ShaderPackProperties.BufferSize parse(String widthValue, String heightValue) {
         try {
            return new sg.ShaderPackProperties.BufferSize(
               widthValue.contains("."),
               Float.parseFloat(widthValue),
               heightValue.contains("."),
               Float.parseFloat(heightValue)
            );
         } catch (NumberFormatException invalidSize) {
            return null;
         }
      }

      int width(int framebufferWidth) {
         return Math.max(1, (int)(this.relativeX ? framebufferWidth * this.x : this.x));
      }
   }

   record CustomUniform(String type, String name, String expression, boolean uniform) {
   }

   record ImageSpec(
      String name,
      String sampler,
      int target,
      int internalFormat,
      int pixelFormat,
      int pixelType,
      boolean clear,
      boolean relative,
      float width,
      float height,
      int depth
   ) {
      static sg.ShaderPackProperties.ImageSpec parse(String name, List<String> tokens) {
         if (tokens.size() < 7) {
            return null;
         }

         try {
            int pixelFormat = sg.ShaderTextureFormats.parsePixelFormat(tokens.get(1));
            int internalFormat = sg.ShaderTextureFormats.parseInternalFormat(tokens.get(2));
            int pixelType = sg.ShaderTextureFormats.parsePixelType(tokens.get(3));
            boolean clear = Boolean.parseBoolean(tokens.get(4));
            boolean relative = Boolean.parseBoolean(tokens.get(5));
            if (pixelFormat < 0 || pixelType < 0) {
               return null;
            }

            if (relative) {
               return new sg.ShaderPackProperties.ImageSpec(
                  name,
                  tokens.get(0),
                  3553,
                  internalFormat,
                  pixelFormat,
                  pixelType,
                  clear,
                  true,
                  Float.parseFloat(tokens.get(6)),
                  Float.parseFloat(tokens.get(7)),
                  0
               );
            }

            int target = tokens.size() > 8 ? 32879 : (tokens.size() > 7 ? 3553 : 3552);
            float width = Float.parseFloat(tokens.get(6));
            float height = tokens.size() > 7 ? Float.parseFloat(tokens.get(7)) : 0.0F;
            int depth = tokens.size() > 8 ? (int)Float.parseFloat(tokens.get(8)) : 0;
            return new sg.ShaderPackProperties.ImageSpec(
               name,
               tokens.get(0),
               target,
               internalFormat,
               pixelFormat,
               pixelType,
               clear,
               false,
               width,
               height,
               depth
            );
         } catch (NumberFormatException | IndexOutOfBoundsException invalidImageSpec) {
            return null;
         }
      }
   }

   record RawTexture(String stage, String sampler, String type, String name, String value) {
   }

   record Viewport(float scale, float x, float y) {
   }
}

package sg;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

final class ShaderPackUniformContext implements sg.ShaderExpressionEngine.Scope {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final boolean MISSING_VARIABLE_DIAGNOSTICS_ENABLED = Boolean.getBoolean(sg.ShaderPackUniformContext.MISSING_VARIABLE_DIAGNOSTICS_PROPERTY);
   private static final Set<String> reportedMissingVariables = new HashSet<>();
   private final sg.ShaderFrameState frame;
   private final sg.ShaderPackDirectives directives;
   private final sg.ShaderUniformStore uniforms = new sg.ShaderUniformStore();
   private final Map<String, sg.ShaderExpressionEngine.Value> evaluatedValues = new LinkedHashMap<>();
   private final List<sg.ShaderPackUniformContext.CustomValue> customValues = new ArrayList<>();
   private static final String EXPRESSION_PI_NAME = "pi";
   private static final double EXPRESSION_PI_VALUE = Math.PI;
   private static final String EXPRESSION_E_NAME = "e";
   private static final double EXPRESSION_E_VALUE = Math.E;
   private static final String MISSING_VARIABLE_WARNING = "Шейдерпак: проверка — в выражениях нет значения «{}», считается нулём";
   private static final String COMPONENT_COUNT_VEC2_TYPE = "vec2";
   private static final String COMPONENT_COUNT_IVEC2_TYPE = "ivec2";
   private static final String COMPONENT_COUNT_VEC3_TYPE = "vec3";
   private static final String COMPONENT_COUNT_IVEC3_TYPE = "ivec3";
   private static final String COMPONENT_COUNT_VEC4_TYPE = "vec4";
   private static final String COMPONENT_COUNT_IVEC4_TYPE = "ivec4";
   private static final String UNIFORM_TYPE_INT_TOKEN = "int";
   private static final String UNIFORM_TYPE_BOOL_TOKEN = "bool";
   private static final String UNIFORM_TYPE_VEC2_TOKEN = "vec2";
   private static final String UNIFORM_TYPE_VEC3_TOKEN = "vec3";
   private static final String UNIFORM_TYPE_VEC4_TOKEN = "vec4";
   private static final String UNIFORM_TYPE_IVEC2_TOKEN = "ivec2";
   private static final String UNIFORM_GBUFFER_MODEL_VIEW = "gbufferModelView";
   private static final String UNIFORM_GBUFFER_MODEL_VIEW_INVERSE = "gbufferModelViewInverse";
   private static final String UNIFORM_GBUFFER_PROJECTION = "gbufferProjection";
   private static final String UNIFORM_GBUFFER_PROJECTION_INVERSE = "gbufferProjectionInverse";
   private static final String UNIFORM_GBUFFER_PREVIOUS_MODEL_VIEW = "gbufferPreviousModelView";
   private static final String UNIFORM_GBUFFER_PREVIOUS_PROJECTION = "gbufferPreviousProjection";
   private static final String UNIFORM_SHADOW_MODEL_VIEW = "shadowModelView";
   private static final String UNIFORM_SHADOW_MODEL_VIEW_INVERSE = "shadowModelViewInverse";
   private static final String UNIFORM_SHADOW_PROJECTION = "shadowProjection";
   private static final String UNIFORM_SHADOW_PROJECTION_INVERSE = "shadowProjectionInverse";
   private static final String UNIFORM_CAMERA_POSITION = "cameraPosition";
   private static final String UNIFORM_EYE_POSITION = "eyePosition";
   private static final String UNIFORM_LIGHTNING_BOLT_POSITION = "lightningBoltPosition";
   private static final String UNIFORM_CURRENT_PLAYER_HEALTH = "currentPlayerHealth";
   private static final String UNIFORM_MAX_PLAYER_HEALTH = "maxPlayerHealth";
   private static final String UNIFORM_DH_NEAR_PLANE = "dhNearPlane";
   private static final String UNIFORM_CAMERA_POSITION_FRACT = "cameraPositionFract";
   private static final String UNIFORM_PREVIOUS_CAMERA_POSITION = "previousCameraPosition";
   private static final String UNIFORM_FOG_COLOR = "fogColor";
   private static final String UNIFORM_SKY_COLOR = "skyColor";
   private static final String UNIFORM_SUN_POSITION = "sunPosition";
   private static final String UNIFORM_MOON_POSITION = "moonPosition";
   private static final String UNIFORM_SHADOW_LIGHT_POSITION = "shadowLightPosition";
   private static final String UNIFORM_UP_POSITION = "upPosition";
   private static final String UNIFORM_RELATIVE_EYE_POSITION = "relativeEyePosition";
   private static final String UNIFORM_SUN_ANGLE = "sunAngle";
   private static final String UNIFORM_SHADOW_ANGLE = "shadowAngle";
   private static final String UNIFORM_RAIN_STRENGTH = "rainStrength";
   private static final String UNIFORM_WETNESS = "wetness";
   private static final String UNIFORM_FRAME_TIME = "frameTime";
   private static final String UNIFORM_FRAME_TIME_COUNTER = "frameTimeCounter";
   private static final String UNIFORM_ASPECT_RATIO = "aspectRatio";
   private static final String UNIFORM_VIEW_WIDTH = "viewWidth";
   private static final String UNIFORM_VIEW_HEIGHT = "viewHeight";
   private static final String UNIFORM_NEAR = "near";
   private static final String UNIFORM_FAR = "far";
   private static final String UNIFORM_BLINDNESS = "blindness";
   private static final String UNIFORM_DARKNESS_FACTOR = "darknessFactor";
   private static final String UNIFORM_DARKNESS_LIGHT_FACTOR = "darknessLightFactor";
   private static final String UNIFORM_NIGHT_VISION = "nightVision";
   private static final String UNIFORM_SCREEN_BRIGHTNESS = "screenBrightness";
   private static final String UNIFORM_CENTER_DEPTH_SMOOTH = "centerDepthSmooth";
   private static final String UNIFORM_EYE_ALTITUDE = "eyeAltitude";
   private static final String UNIFORM_PLAYER_MOOD = "playerMood";
   private static final String UNIFORM_FOG_START = "fogStart";
   private static final String UNIFORM_FOG_END = "fogEnd";
   private static final String UNIFORM_FOG_DENSITY = "fogDensity";
   private static final String UNIFORM_IRIS_FOG_COLOR = "iris_FogColor";
   private static final String UNIFORM_IRIS_FOG_START = "iris_FogStart";
   private static final String UNIFORM_IRIS_FOG_END = "iris_FogEnd";
   private static final String UNIFORM_IRIS_FOG_DENSITY = "iris_FogDensity";
   private static final String UNIFORM_FOG_MODE = "fogMode";
   private static final String UNIFORM_FOG_SHAPE = "fogShape";
   private static final String UNIFORM_CLOUD_HEIGHT = "cloudHeight";
   private static final String UNIFORM_ALPHA_TEST_REF = "alphaTestRef";
   private static final String UNIFORM_AMBIENT_OCCLUSION_LEVEL = "ambientOcclusionLevel";
   private static final String UNIFORM_SUN_PATH_ROTATION = "sunPathRotation";
   private static final String UNIFORM_SHADOW_MAP_RESOLUTION = "shadowMapResolution";
   private static final String UNIFORM_SHADOW_DISTANCE = "shadowDistance";
   private static final String UNIFORM_SHADOW_DISTANCE_RENDER_MUL = "shadowDistanceRenderMul";
   private static final String UNIFORM_SHADOW_INTERVAL_SIZE = "shadowIntervalSize";
   private static final String UNIFORM_WORLD_TIME = "worldTime";
   private static final String UNIFORM_WORLD_DAY = "worldDay";
   private static final String UNIFORM_MOON_PHASE = "moonPhase";
   private static final String UNIFORM_FRAME_COUNTER = "frameCounter";
   private static final String UNIFORM_IS_EYE_IN_WATER = "isEyeInWater";
   private static final String UNIFORM_HIDE_GUI = "hideGUI";
   private static final String UNIFORM_ENTITY_ID = "entityId";
   private static final String UNIFORM_BLOCK_ENTITY_ID = "blockEntityId";
   private static final String UNIFORM_CURRENT_RENDERED_ITEM_ID = "currentRenderedItemId";
   private static final String UNIFORM_HELD_ITEM_ID = "heldItemId";
   private static final String UNIFORM_OFFHAND_ITEM_ID = "heldItemId2";
   private static final String UNIFORM_HELD_BLOCK_LIGHT_VALUE = "heldBlockLightValue";
   private static final String UNIFORM_OFFHAND_BLOCK_LIGHT_VALUE = "heldBlockLightValue2";
   private static final String UNIFORM_RENDER_STAGE = "renderStage";
   private static final String UNIFORM_BEDROCK_LEVEL = "bedrockLevel";
   private static final String UNIFORM_HEIGHT_LIMIT = "heightLimit";
   private static final String UNIFORM_DH_RENDER_DISTANCE = "dhRenderDistance";
   private static final String UNIFORM_DH_FAR_PLANE = "dhFarPlane";
   private static final String UNIFORM_VX_RENDER_DISTANCE = "vxRenderDistance";
   private static final String UNIFORM_BIOME = "biome";
   private static final String UNIFORM_BIOME_CATEGORY = "biome_category";
   private static final String UNIFORM_BIOME_PRECIPITATION = "biome_precipitation";
   private static final String UNIFORM_RAINFALL = "rainfall";
   private static final String UNIFORM_TEMPERATURE = "temperature";
   private static final String UNIFORM_EYE_BRIGHTNESS = "eyeBrightness";
   private static final String UNIFORM_EYE_BRIGHTNESS_SMOOTH = "eyeBrightnessSmooth";
   private static final String UNIFORM_ATLAS_SIZE = "atlasSize";
   private static final String UNIFORM_ENTITY_COLOR = "entityColor";
   private static final String UNIFORM_IS_RIGHT_HANDED = "isRightHanded";
   private static final String UNIFORM_THUNDER_STRENGTH = "thunderStrength";
   private static final String UNIFORM_CAMERA_POSITION_INT = "cameraPositionInt";
   private static final String UNIFORM_PREVIOUS_CAMERA_POSITION_INT = "previousCameraPositionInt";
   private static final String UNIFORM_PREVIOUS_CAMERA_POSITION_FRACT = "previousCameraPositionFract";
   private static final String UNIFORM_PLAYER_LOOK_VECTOR = "playerLookVector";
   private static final String UNIFORM_PLAYER_BODY_VECTOR = "playerBodyVector";
   private static final String UNIFORM_IS_SPECTATOR = "isSpectator";
   private static final String UNIFORM_SNAKE_CASE_IS_SNEAKING = "is_sneaking";
   private static final String UNIFORM_CAMEL_CASE_IS_SNEAKING = "isSneaking";
   private static final String UNIFORM_SNAKE_CASE_IS_SPRINTING = "is_sprinting";
   private static final String UNIFORM_CAMEL_CASE_IS_SPRINTING = "isSprinting";
   private static final String UNIFORM_SNAKE_CASE_IS_HURT = "is_hurt";
   private static final String UNIFORM_CAMEL_CASE_IS_HURT = "isHurt";
   private static final String UNIFORM_SNAKE_CASE_IS_INVISIBLE = "is_invisible";
   private static final String UNIFORM_CAMEL_CASE_IS_INVISIBLE = "isInvisible";
   private static final String UNIFORM_SNAKE_CASE_IS_BURNING = "is_burning";
   private static final String UNIFORM_CAMEL_CASE_IS_BURNING = "isBurning";
   private static final String UNIFORM_SNAKE_CASE_IS_ON_GROUND = "is_on_ground";
   private static final String UNIFORM_CAMEL_CASE_IS_ON_GROUND = "isOnGround";
   private static final String UNIFORM_IS_SWIMMING = "isSwimming";
   private static final String UNIFORM_CURRENT_PLAYER_AIR = "currentPlayerAir";
   private static final String UNIFORM_MAX_PLAYER_AIR = "maxPlayerAir";
   private static final String UNIFORM_CURRENT_PLAYER_HUNGER = "currentPlayerHunger";
   private static final String UNIFORM_MAX_PLAYER_HUNGER = "maxPlayerHunger";
   private static final String UNIFORM_CURRENT_PLAYER_ARMOR = "currentPlayerArmor";
   private static final String UNIFORM_MAX_PLAYER_ARMOR = "maxPlayerArmor";
   private static final String UNIFORM_BOSS_BATTLE = "bossBattle";
   private static final String UNIFORM_CURRENT_COLOR_SPACE = "currentColorSpace";
   private static final float DEFAULT_ALPHA_TEST_REFERENCE = 0.1F;
   private static final float DEFAULT_CLOUD_HEIGHT = 192.0F;
   private static final float DEFAULT_DH_NEAR_PLANE = 0.05F;
   private static final float MISSING_PLAYER_MAX_HEALTH = -1.0F;
   private static final float MISSING_PLAYER_HEALTH = -1.0F;
   private static final String MISSING_VARIABLE_DIAGNOSTICS_PROPERTY = "britva.shaders.check";

   sg.ShaderUniformStore getUniformStore() {
      return this.uniforms;
   }

   @Override
   public float frameTime() {
      return this.frame.frameTime;
   }

   private void parseCustomValues(sg.ShaderPackProperties properties) {
      for (sg.ShaderPackProperties.CustomUniform customUniform : properties.customUniforms) {
         sg.ShaderExpressionEngine.Node expressionNode;
         try {
            expressionNode = sg.ShaderExpressionEngine.parse(customUniform.expression());
         } catch (RuntimeException parseFailure) {
            continue;
         }

         int valueComponentCount = componentCount(customUniform.type());
         sg.ShaderUniformStore.Value uniformValue = null;
         if (customUniform.uniform()) {
            uniformValue = this.uniforms.register(customUniform.name(), uniformType(customUniform.type()), null);
         }

         this.customValues
            .add(
               new sg.ShaderPackUniformContext.CustomValue(
                  customUniform.name(), expressionNode, uniformValue, valueComponentCount
               )
            );
      }
   }

   ShaderPackUniformContext(sg.ShaderFrameState frameState, sg.ShaderPackDirectives packDirectives, sg.ShaderPackProperties properties) {
      this.frame = frameState;
      this.directives = packDirectives;
      this.registerBuiltins();
      this.parseCustomValues(properties);
   }

   @Override
   public sg.ShaderExpressionEngine.Value lookup(String variableName) {
      sg.ShaderExpressionEngine.Value evaluatedValue = this.evaluatedValues.get(variableName);
      if (evaluatedValue != null) {
         return evaluatedValue;
      }

      sg.ShaderUniformStore.Value uniformValue = this.uniforms.get(variableName);
      if (uniformValue == null) {
         if (variableName.equals(EXPRESSION_PI_NAME)) {
            return sg.ShaderExpressionEngine.Value.ofFloat(EXPRESSION_PI_VALUE);
         }

         if (variableName.equals(EXPRESSION_E_NAME)) {
            return sg.ShaderExpressionEngine.Value.ofFloat(EXPRESSION_E_VALUE);
         }

         Integer biomeDefine = sg.ShaderBiomeIds.resolveDefine(variableName);
         if (biomeDefine != null) {
            return sg.ShaderExpressionEngine.Value.ofInteger(biomeDefine.intValue());
         }

         if (MISSING_VARIABLE_DIAGNOSTICS_ENABLED && reportedMissingVariables.add(variableName)) {
            LOGGER.warn(MISSING_VARIABLE_WARNING, variableName);
         }

         return sg.ShaderExpressionEngine.Value.ofFloat(0.0);
      } else {
         switch (uniformValue.type) {
            case 1:
            case 5:
               return sg.ShaderExpressionEngine.Value.ofVector(uniformValue.components[0], uniformValue.components[1]);
            case 2:
               return sg.ShaderExpressionEngine.Value.ofVector(uniformValue.components[0], uniformValue.components[1], uniformValue.components[2]);
            case 3:
               return sg.ShaderExpressionEngine.Value.ofVector(
                  uniformValue.components[0], uniformValue.components[1], uniformValue.components[2], uniformValue.components[3]
               );
            case 4:
               return sg.ShaderExpressionEngine.Value.ofInteger((long)uniformValue.components[0]);
            case 6:
               return sg.ShaderExpressionEngine.Value.ofBoolean(uniformValue.components[0] != 0.0F);
            case 7:
            case 8:
               double[] vectorComponents = new double[uniformValue.components.length];

               for (int componentIndex = 0; componentIndex < vectorComponents.length; componentIndex++) {
                  vectorComponents[componentIndex] = uniformValue.components[componentIndex];
               }

               return sg.ShaderExpressionEngine.Value.ofVector(vectorComponents);
            default:
               return sg.ShaderExpressionEngine.Value.ofFloat(uniformValue.components[0]);
         }
      }
   }

   void updatePerDraw() {
      this.uniforms.updatePerDraw();
   }

   void updateFrame() {
      this.uniforms.updateFrame();
      this.evaluatedValues.clear();

      for (sg.ShaderPackUniformContext.CustomValue customValue : this.customValues) {
         sg.ShaderExpressionEngine.Value evaluatedValue;
         try {
            evaluatedValue = customValue.node.evaluate(this);
         } catch (RuntimeException evaluationFailure) {
            evaluatedValue = sg.ShaderExpressionEngine.Value.ofFloat(0.0);
         }

         this.evaluatedValues.put(customValue.name, evaluatedValue);
         if (customValue.uniform != null) {
            float[] floatComponents = evaluatedValue.toFloatArray(Math.max(1, customValue.componentCount));

            for (int componentIndex = 0;
               componentIndex < floatComponents.length && componentIndex < customValue.uniform.components.length;
               componentIndex++
            ) {
               customValue.uniform.components[componentIndex] = floatComponents[componentIndex];
            }
         }
      }
   }

   private static int componentCount(String typeName) {
      switch (typeName) {
         case COMPONENT_COUNT_VEC2_TYPE:
         case COMPONENT_COUNT_IVEC2_TYPE:
            return 2;
         case COMPONENT_COUNT_VEC3_TYPE:
         case COMPONENT_COUNT_IVEC3_TYPE:
            return 3;
         case COMPONENT_COUNT_VEC4_TYPE:
         case COMPONENT_COUNT_IVEC4_TYPE:
            return 4;
         default:
            return 1;
      }
   }

   private static int uniformType(String typeName) {
      switch (typeName) {
         case UNIFORM_TYPE_INT_TOKEN:
            return 4;
         case UNIFORM_TYPE_BOOL_TOKEN:
            return 6;
         case UNIFORM_TYPE_VEC2_TOKEN:
            return 1;
         case UNIFORM_TYPE_VEC3_TOKEN:
            return 2;
         case UNIFORM_TYPE_VEC4_TOKEN:
            return 3;
         case UNIFORM_TYPE_IVEC2_TOKEN:
            return 5;
         default:
            return 0;
      }
   }

   private void registerBuiltins() {
      sg.ShaderFrameState frameState = this.frame;
      this.uniforms.register(UNIFORM_GBUFFER_MODEL_VIEW, 8, modelViewUniform -> modelViewUniform.setMatrix4(frameState.modelView));
      this.uniforms.register(UNIFORM_GBUFFER_MODEL_VIEW_INVERSE, 8, inverseModelViewUniform -> inverseModelViewUniform.setMatrix4(frameState.inverseModelView));
      this.uniforms.register(UNIFORM_GBUFFER_PROJECTION, 8, projectionUniform -> projectionUniform.setMatrix4(frameState.projection));
      this.uniforms.register(UNIFORM_GBUFFER_PROJECTION_INVERSE, 8, inverseProjectionUniform -> inverseProjectionUniform.setMatrix4(frameState.inverseProjection));
      this.uniforms.register(UNIFORM_GBUFFER_PREVIOUS_MODEL_VIEW, 8, previousModelViewUniform -> previousModelViewUniform.setMatrix4(frameState.previousModelView));
      this.uniforms.register(UNIFORM_GBUFFER_PREVIOUS_PROJECTION, 8, previousProjectionUniform -> previousProjectionUniform.setMatrix4(frameState.previousProjection));
      this.uniforms.register(UNIFORM_SHADOW_MODEL_VIEW, 8, shadowModelViewUniform -> shadowModelViewUniform.setMatrix4(frameState.shadowModelView));
      this.uniforms.register(UNIFORM_SHADOW_MODEL_VIEW_INVERSE, 8, inverseShadowModelViewUniform -> inverseShadowModelViewUniform.setMatrix4(frameState.inverseShadowModelView));
      this.uniforms.register(UNIFORM_SHADOW_PROJECTION, 8, shadowProjectionUniform -> shadowProjectionUniform.setMatrix4(frameState.shadowProjection));
      this.uniforms.register(UNIFORM_SHADOW_PROJECTION_INVERSE, 8, inverseShadowProjectionUniform -> inverseShadowProjectionUniform.setMatrix4(frameState.inverseShadowProjection));
      this.uniforms
         .register(
            UNIFORM_CAMERA_POSITION,
            2,
            cameraPositionUniform -> cameraPositionUniform.setFloat3(frameState.cameraPosition.x, frameState.cameraPosition.y, frameState.cameraPosition.z)
         );
      this.uniforms.register(UNIFORM_EYE_POSITION, 2, eyePositionUniform -> {
         Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
         if (cameraEntity == null) {
            eyePositionUniform.setFloat3(frameState.cameraPosition.x, frameState.cameraPosition.y, frameState.cameraPosition.z);
         } else {
            Vec3 eyePosition = cameraEntity.getEyePosition(frameState.partialTick);
            eyePositionUniform.setFloat3((float)eyePosition.x, (float)eyePosition.y, (float)eyePosition.z);
         }
      });
      this.uniforms.register(UNIFORM_LIGHTNING_BOLT_POSITION, 3, lightningPositionUniform -> lightningPositionUniform.setFloat4(0.0F, 0.0F, 0.0F, 0.0F));
      this.uniforms
         .register(
            UNIFORM_CURRENT_PLAYER_HEALTH,
            0,
            currentHealthUniform -> {
               LocalPlayer player = Minecraft.getInstance().player;
               currentHealthUniform.setFloat(
                  player == null ? MISSING_PLAYER_HEALTH : player.getHealth() / Math.max(1.0F, player.getMaxHealth())
               );
            }
         );
      this.uniforms.register(UNIFORM_MAX_PLAYER_HEALTH, 0, maxHealthUniform -> {
         LocalPlayer player = Minecraft.getInstance().player;
         maxHealthUniform.setFloat(player == null ? MISSING_PLAYER_MAX_HEALTH : player.getMaxHealth());
      });
      this.uniforms.register(UNIFORM_DH_NEAR_PLANE, 0, distantNearPlaneUniform -> distantNearPlaneUniform.setFloat(DEFAULT_DH_NEAR_PLANE));
      this.uniforms
         .register(
            UNIFORM_CAMERA_POSITION_FRACT,
            2,
            cameraPositionFractUniform -> cameraPositionFractUniform.setFloat3(frameState.cameraPositionFract.x, frameState.cameraPositionFract.y, frameState.cameraPositionFract.z)
         );
      this.uniforms
         .register(
            UNIFORM_PREVIOUS_CAMERA_POSITION,
            2,
            previousCameraPositionUniform -> previousCameraPositionUniform.setFloat3(frameState.previousCameraPosition.x, frameState.previousCameraPosition.y, frameState.previousCameraPosition.z)
         );
      this.uniforms
         .register(
            UNIFORM_FOG_COLOR,
            2,
            fogColorUniform -> fogColorUniform.setFloat3(
               frameState.fogColor.x, frameState.fogColor.y, frameState.fogColor.z
            )
         );
      this.uniforms
         .register(
            UNIFORM_SKY_COLOR,
            2,
            skyColorUniform -> skyColorUniform.setFloat3(frameState.skyColor.x, frameState.skyColor.y, frameState.skyColor.z)
         );
      this.uniforms
         .register(
            UNIFORM_SUN_POSITION,
            2,
            sunPositionUniform -> sunPositionUniform.setFloat3(frameState.sunPosition.x, frameState.sunPosition.y, frameState.sunPosition.z)
         );
      this.uniforms
         .register(
            UNIFORM_MOON_POSITION,
            2,
            moonPositionUniform -> moonPositionUniform.setFloat3(frameState.moonPosition.x, frameState.moonPosition.y, frameState.moonPosition.z)
         );
      this.uniforms
         .register(
            UNIFORM_SHADOW_LIGHT_POSITION,
            2,
            shadowLightPositionUniform -> shadowLightPositionUniform.setFloat3(
               frameState.shadowLightPosition.x, frameState.shadowLightPosition.y, frameState.shadowLightPosition.z
            )
         );
      this.uniforms
         .register(
            UNIFORM_UP_POSITION,
            2,
            upPositionUniform -> upPositionUniform.setFloat3(
               frameState.upPosition.x, frameState.upPosition.y, frameState.upPosition.z
            )
         );
      this.uniforms
         .register(
            UNIFORM_RELATIVE_EYE_POSITION,
            2,
            relativeEyePositionUniform -> relativeEyePositionUniform.setFloat3(frameState.relativeEyePosition.x, frameState.relativeEyePosition.y, frameState.relativeEyePosition.z)
         );
      this.uniforms.register(UNIFORM_SUN_ANGLE, 0, sunAngleUniform -> sunAngleUniform.setFloat(frameState.sunAngle));
      this.uniforms.register(UNIFORM_SHADOW_ANGLE, 0, shadowAngleUniform -> shadowAngleUniform.setFloat(frameState.shadowAngle));
      this.uniforms.register(UNIFORM_RAIN_STRENGTH, 0, rainStrengthUniform -> rainStrengthUniform.setFloat(frameState.rainStrength));
      this.uniforms.register(UNIFORM_WETNESS, 0, wetnessUniform -> wetnessUniform.setFloat(frameState.wetness));
      this.uniforms.register(UNIFORM_FRAME_TIME, 0, frameTimeUniform -> frameTimeUniform.setFloat(frameState.frameTime));
      this.uniforms.register(UNIFORM_FRAME_TIME_COUNTER, 0, frameTimeCounterUniform -> frameTimeCounterUniform.setFloat(frameState.frameTimeCounter));
      this.uniforms.register(UNIFORM_ASPECT_RATIO, 0, aspectRatioUniform -> aspectRatioUniform.setFloat(frameState.aspectRatio));
      this.uniforms.register(UNIFORM_VIEW_WIDTH, 0, viewWidthUniform -> viewWidthUniform.setFloat(frameState.viewWidth));
      this.uniforms.register(UNIFORM_VIEW_HEIGHT, 0, viewHeightUniform -> viewHeightUniform.setFloat(frameState.viewHeight));
      this.uniforms.register(UNIFORM_NEAR, 0, nearPlaneUniform -> nearPlaneUniform.setFloat(frameState.nearPlane));
      this.uniforms.register(UNIFORM_FAR, 0, farPlaneUniform -> farPlaneUniform.setFloat(frameState.farPlane));
      this.uniforms.register(UNIFORM_BLINDNESS, 0, blindnessUniform -> blindnessUniform.setFloat(frameState.blindness));
      this.uniforms.register(UNIFORM_DARKNESS_FACTOR, 0, darknessFactorUniform -> darknessFactorUniform.setFloat(sg.ShaderFrameState.darknessFactor));
      this.uniforms.register(UNIFORM_DARKNESS_LIGHT_FACTOR, 0, darknessLightFactorUniform -> darknessLightFactorUniform.setFloat(sg.ShaderFrameState.darknessLightFactor));
      this.uniforms.register(UNIFORM_NIGHT_VISION, 0, nightVisionUniform -> nightVisionUniform.setFloat(frameState.nightVision));
      this.uniforms.register(UNIFORM_SCREEN_BRIGHTNESS, 0, screenBrightnessUniform -> screenBrightnessUniform.setFloat(frameState.screenBrightness));
      this.uniforms.register(UNIFORM_CENTER_DEPTH_SMOOTH, 0, centerDepthSmoothUniform -> centerDepthSmoothUniform.setFloat(frameState.centerDepthSmooth));
      this.uniforms.register(UNIFORM_EYE_ALTITUDE, 0, eyeAltitudeUniform -> eyeAltitudeUniform.setFloat(frameState.eyeAltitude));
      this.uniforms.register(UNIFORM_PLAYER_MOOD, 0, playerMoodUniform -> playerMoodUniform.setFloat(0.0F));
      this.uniforms.register(UNIFORM_FOG_START, 0, fogStartUniform -> fogStartUniform.setFloat(frameState.fogStart));
      this.uniforms.register(UNIFORM_FOG_END, 0, fogEndUniform -> fogEndUniform.setFloat(frameState.fogEnd));
      this.uniforms.register(UNIFORM_FOG_DENSITY, 0, fogDensityUniform -> fogDensityUniform.setFloat(frameState.fogDensity));
      this.uniforms
         .register(
            UNIFORM_IRIS_FOG_COLOR,
            3,
            irisFogColorUniform -> irisFogColorUniform.setFloat4(
               frameState.irisFogColor.x, frameState.irisFogColor.y, frameState.irisFogColor.z, frameState.irisFogColor.w
            )
         );
      this.uniforms.register(UNIFORM_IRIS_FOG_START, 0, irisFogStartUniform -> irisFogStartUniform.setFloat(frameState.fogStart));
      this.uniforms.register(UNIFORM_IRIS_FOG_END, 0, irisFogEndUniform -> irisFogEndUniform.setFloat(frameState.fogEnd));
      this.uniforms.register(UNIFORM_IRIS_FOG_DENSITY, 0, irisFogDensityUniform -> irisFogDensityUniform.setFloat(frameState.fogDensity));
      this.uniforms.register(UNIFORM_FOG_MODE, 4, fogModeUniform -> fogModeUniform.setFloat(frameState.fogMode));
      this.uniforms.register(UNIFORM_FOG_SHAPE, 4, fogShapeUniform -> fogShapeUniform.setFloat(frameState.fogShape));
      this.uniforms.register(UNIFORM_CLOUD_HEIGHT, 0, cloudHeightUniform -> cloudHeightUniform.setFloat(DEFAULT_CLOUD_HEIGHT));
      this.uniforms.register(UNIFORM_ALPHA_TEST_REF, 0, alphaTestReferenceUniform -> alphaTestReferenceUniform.setFloat(DEFAULT_ALPHA_TEST_REFERENCE));
      this.uniforms.register(UNIFORM_AMBIENT_OCCLUSION_LEVEL, 0, ambientOcclusionUniform -> ambientOcclusionUniform.setFloat(this.directives.ambientOcclusionLevel));
      this.uniforms.register(UNIFORM_SUN_PATH_ROTATION, 0, sunPathRotationUniform -> sunPathRotationUniform.setFloat(this.directives.sunPathRotation));
      this.uniforms.register(UNIFORM_SHADOW_MAP_RESOLUTION, 4, shadowMapResolutionUniform -> shadowMapResolutionUniform.setFloat(this.directives.shadowMapResolution));
      this.uniforms.register(UNIFORM_SHADOW_DISTANCE, 0, shadowDistanceUniform -> shadowDistanceUniform.setFloat(this.directives.shadowDistance));
      this.uniforms.register(UNIFORM_SHADOW_DISTANCE_RENDER_MUL, 0, shadowDistanceMultiplierUniform -> shadowDistanceMultiplierUniform.setFloat(this.directives.shadowDistanceRenderMultiplier));
      this.uniforms.register(UNIFORM_SHADOW_INTERVAL_SIZE, 0, shadowIntervalSizeUniform -> shadowIntervalSizeUniform.setFloat(this.directives.shadowIntervalSize));
      this.uniforms.register(UNIFORM_WORLD_TIME, 4, worldTimeUniform -> worldTimeUniform.setFloat(frameState.worldTime));
      this.uniforms.register(UNIFORM_WORLD_DAY, 4, worldDayUniform -> worldDayUniform.setFloat(frameState.worldDay));
      this.uniforms.register(UNIFORM_MOON_PHASE, 4, moonPhaseUniform -> moonPhaseUniform.setFloat(frameState.moonPhase));
      this.uniforms.register(UNIFORM_FRAME_COUNTER, 4, frameCounterUniform -> frameCounterUniform.setFloat(frameState.frameCounter));
      this.uniforms.register(UNIFORM_IS_EYE_IN_WATER, 4, eyeInWaterUniform -> eyeInWaterUniform.setFloat(frameState.eyeInWater));
      this.uniforms.register(UNIFORM_HIDE_GUI, 4, hideGuiUniform -> hideGuiUniform.setFloat(frameState.hideGui ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_ENTITY_ID, 4, entityIdUniform -> entityIdUniform.setFloat(frameState.entityId));
      this.uniforms.register(UNIFORM_BLOCK_ENTITY_ID, 4, blockEntityIdUniform -> blockEntityIdUniform.setFloat(frameState.blockEntityId));
      this.uniforms.register(UNIFORM_CURRENT_RENDERED_ITEM_ID, 4, renderedItemIdUniform -> renderedItemIdUniform.setFloat(frameState.renderedItemId));
      this.uniforms.register(UNIFORM_HELD_ITEM_ID, 4, heldItemIdUniform -> heldItemIdUniform.setFloat(frameState.heldItemId));
      this.uniforms.register(UNIFORM_OFFHAND_ITEM_ID, 4, offhandItemIdUniform -> offhandItemIdUniform.setFloat(frameState.offhandItemId));
      this.uniforms.register(UNIFORM_HELD_BLOCK_LIGHT_VALUE, 4, heldBlockLightUniform -> heldBlockLightUniform.setFloat(frameState.heldBlockLight));
      this.uniforms.register(UNIFORM_OFFHAND_BLOCK_LIGHT_VALUE, 4, offhandBlockLightUniform -> offhandBlockLightUniform.setFloat(frameState.offhandBlockLight));
      this.uniforms.registerPerDraw(UNIFORM_RENDER_STAGE, 4, renderStageUniform -> renderStageUniform.setFloat(frameState.renderStage));
      this.uniforms.register(UNIFORM_BEDROCK_LEVEL, 4, bedrockLevelUniform -> bedrockLevelUniform.setFloat(frameState.bedrockLevel));
      this.uniforms.register(UNIFORM_HEIGHT_LIMIT, 4, heightLimitUniform -> heightLimitUniform.setFloat(frameState.heightLimit));
      this.uniforms.register(UNIFORM_DH_RENDER_DISTANCE, 4, distantRenderDistanceUniform -> distantRenderDistanceUniform.setFloat(0.0F));
      this.uniforms.register(UNIFORM_DH_FAR_PLANE, 0, distantFarPlaneUniform -> distantFarPlaneUniform.setFloat(0.0F));
      this.uniforms.register(UNIFORM_VX_RENDER_DISTANCE, 4, voxelRenderDistanceUniform -> voxelRenderDistanceUniform.setFloat(0.0F));
      this.uniforms.register(UNIFORM_BIOME, 4, biomeIdUniform -> biomeIdUniform.setFloat(frameState.biome));
      this.uniforms.register(UNIFORM_BIOME_CATEGORY, 4, biomeCategoryUniform -> biomeCategoryUniform.setFloat(frameState.biomeCategory));
      this.uniforms.register(UNIFORM_BIOME_PRECIPITATION, 4, biomePrecipitationUniform -> biomePrecipitationUniform.setFloat(frameState.biomePrecipitation));
      this.uniforms.register(UNIFORM_RAINFALL, 0, rainfallUniform -> rainfallUniform.setFloat(frameState.rainfall));
      this.uniforms.register(UNIFORM_TEMPERATURE, 0, temperatureUniform -> temperatureUniform.setFloat(frameState.temperature));
      this.uniforms.register(UNIFORM_EYE_BRIGHTNESS, 5, eyeBrightnessUniform -> eyeBrightnessUniform.setFloat2(frameState.eyeBlockBrightness, frameState.eyeSkyBrightness));
      this.uniforms.register(UNIFORM_EYE_BRIGHTNESS_SMOOTH, 5, smoothEyeBrightnessUniform -> smoothEyeBrightnessUniform.setFloat2(frameState.smoothEyeBlockBrightness, frameState.smoothEyeSkyBrightness));
      this.uniforms.registerPerDraw(UNIFORM_ATLAS_SIZE, 5, sg.ShaderPackUniformContext::updateAtlasSize);
      this.uniforms
         .register(
            UNIFORM_ENTITY_COLOR,
            3,
            entityColorUniform -> entityColorUniform.setFloat4(
               frameState.entityColor.x,
               frameState.entityColor.y,
               frameState.entityColor.z,
               frameState.entityColor.w
            )
         );
      this.uniforms.register(UNIFORM_IS_RIGHT_HANDED, 6, rightHandedUniform -> rightHandedUniform.setFloat(frameState.rightHanded ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_THUNDER_STRENGTH, 0, thunderStrengthUniform -> thunderStrengthUniform.setFloat(frameState.thunderStrength));
      this.uniforms
         .register(
            UNIFORM_CAMERA_POSITION_INT,
            5,
            cameraPositionIntUniform -> cameraPositionIntUniform.setFloat3(
               (float)Math.floor(frameState.cameraX),
               (float)Math.floor(frameState.cameraY),
               (float)Math.floor(frameState.cameraZ)
            )
         );
      this.uniforms
         .register(
            UNIFORM_PREVIOUS_CAMERA_POSITION_INT,
            5,
            previousCameraPositionIntUniform -> previousCameraPositionIntUniform.setFloat3(
               (float)Math.floor(frameState.previousCameraX),
               (float)Math.floor(frameState.previousCameraY),
               (float)Math.floor(frameState.previousCameraZ)
            )
         );
      this.uniforms
         .register(
            UNIFORM_PREVIOUS_CAMERA_POSITION_FRACT,
            2,
            previousCameraPositionFractUniform -> previousCameraPositionFractUniform.setFloat3(
               (float)(frameState.previousCameraX - Math.floor(frameState.previousCameraX)),
               (float)(frameState.previousCameraY - Math.floor(frameState.previousCameraY)),
               (float)(frameState.previousCameraZ - Math.floor(frameState.previousCameraZ))
            )
         );
      this.uniforms
         .register(
            UNIFORM_PLAYER_LOOK_VECTOR,
            2,
            playerLookVectorUniform -> playerLookVectorUniform.setFloat3(frameState.playerLookVector.x, frameState.playerLookVector.y, frameState.playerLookVector.z)
         );
      this.uniforms
         .register(
            UNIFORM_PLAYER_BODY_VECTOR,
            2,
            playerBodyVectorUniform -> playerBodyVectorUniform.setFloat3(frameState.playerBodyVector.x, frameState.playerBodyVector.y, frameState.playerBodyVector.z)
         );
      this.uniforms.register(UNIFORM_IS_SPECTATOR, 6, spectatorUniform -> spectatorUniform.setFloat(frameState.spectator ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_SNAKE_CASE_IS_SNEAKING, 6, sneakingUniform -> sneakingUniform.setFloat(frameState.sneaking ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CAMEL_CASE_IS_SNEAKING, 6, sneakingUniform -> sneakingUniform.setFloat(frameState.sneaking ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_SNAKE_CASE_IS_SPRINTING, 6, sprintingUniform -> sprintingUniform.setFloat(frameState.sprinting ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CAMEL_CASE_IS_SPRINTING, 6, sprintingUniform -> sprintingUniform.setFloat(frameState.sprinting ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_SNAKE_CASE_IS_HURT, 6, hurtUniform -> hurtUniform.setFloat(frameState.hurt ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CAMEL_CASE_IS_HURT, 6, hurtUniform -> hurtUniform.setFloat(frameState.hurt ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_SNAKE_CASE_IS_INVISIBLE, 6, invisibleUniform -> invisibleUniform.setFloat(frameState.invisible ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CAMEL_CASE_IS_INVISIBLE, 6, invisibleUniform -> invisibleUniform.setFloat(frameState.invisible ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_SNAKE_CASE_IS_BURNING, 6, burningUniform -> burningUniform.setFloat(frameState.burning ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CAMEL_CASE_IS_BURNING, 6, burningUniform -> burningUniform.setFloat(frameState.burning ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_SNAKE_CASE_IS_ON_GROUND, 6, onGroundUniform -> onGroundUniform.setFloat(frameState.onGround ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CAMEL_CASE_IS_ON_GROUND, 6, onGroundUniform -> onGroundUniform.setFloat(frameState.onGround ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_IS_SWIMMING, 6, swimmingUniform -> swimmingUniform.setFloat(frameState.swimming ? 1.0F : 0.0F));
      this.uniforms.register(UNIFORM_CURRENT_PLAYER_AIR, 0, currentAirUniform -> currentAirUniform.setFloat(frameState.currentPlayerAir));
      this.uniforms.register(UNIFORM_MAX_PLAYER_AIR, 0, maxAirUniform -> maxAirUniform.setFloat(frameState.maxPlayerAir));
      this.uniforms.register(UNIFORM_CURRENT_PLAYER_HUNGER, 0, currentHungerUniform -> currentHungerUniform.setFloat(frameState.currentPlayerHunger));
      this.uniforms.register(UNIFORM_MAX_PLAYER_HUNGER, 0, maxHungerUniform -> maxHungerUniform.setFloat(frameState.maxPlayerHunger));
      this.uniforms.register(UNIFORM_CURRENT_PLAYER_ARMOR, 0, currentArmorUniform -> currentArmorUniform.setFloat(frameState.currentPlayerArmor));
      this.uniforms.register(UNIFORM_MAX_PLAYER_ARMOR, 0, maxArmorUniform -> maxArmorUniform.setFloat(frameState.maxPlayerArmor));
      this.uniforms.register(UNIFORM_BOSS_BATTLE, 4, bossBattleUniform -> bossBattleUniform.setFloat(0.0F));
      this.uniforms.register(UNIFORM_CURRENT_COLOR_SPACE, 4, colorSpaceUniform -> colorSpaceUniform.setFloat(0.0F));
   }

   private static void updateAtlasSize(sg.ShaderUniformStore.Value atlasSizeUniform) {
      if (Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS) instanceof TextureAtlas blockAtlas
         && blockAtlas.getId() == RenderSystem.getShaderTexture(0)) {
         atlasSizeUniform.setFloat2(blockAtlas.britvaWidth(), blockAtlas.britvaHeight());
      } else {
         atlasSizeUniform.setFloat2(0.0F, 0.0F);
      }
   }

   private static final class CustomValue {
      final String name;
      final sg.ShaderExpressionEngine.Node node;
      final sg.ShaderUniformStore.Value uniform;
      final int componentCount;

      CustomValue(
         String valueName,
         sg.ShaderExpressionEngine.Node expressionNode,
         sg.ShaderUniformStore.Value uniformValue,
         int valueComponentCount
      ) {
         this.name = valueName;
         this.node = expressionNode;
         this.uniform = uniformValue;
         this.componentCount = valueComponentCount;
      }
   }
}

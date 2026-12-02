package sg;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

final class ShaderFrameState {
   private final sg.ShaderPackDirectives directives;
   private final sg.ShaderItemIdMap itemIds;
   private final sg.ShaderEntityIdMap entityIds;
   private final sg.ShaderPackProperties properties;
   final Matrix4f modelView = new Matrix4f();
   final Matrix4f projection = new Matrix4f();
   final Matrix4f inverseModelView = new Matrix4f();
   final Matrix4f inverseProjection = new Matrix4f();
   final Matrix4f previousModelView = new Matrix4f();
   final Matrix4f previousProjection = new Matrix4f();
   final Matrix4f shadowModelView = new Matrix4f();
   final Matrix4f shadowProjection = new Matrix4f();
   final Matrix4f inverseShadowModelView = new Matrix4f();
   final Matrix4f inverseShadowProjection = new Matrix4f();
   final Vector3f cameraPosition = new Vector3f();
   final Vector3f cameraPositionFract = new Vector3f();
   final Vector3f previousCameraPosition = new Vector3f();
   final Vector3f fogColor = new Vector3f();
   final Vector4f irisFogColor = new Vector4f(1.0F);
   final Vector3f skyColor = new Vector3f();
   final Vector3f sunPosition = new Vector3f();
   final Vector3f moonPosition = new Vector3f();
   final Vector3f shadowLightPosition = new Vector3f();
   final Vector3f upPosition = new Vector3f();
   final Vector3f relativeEyePosition = new Vector3f();
   double cameraX;
   double cameraY;
   double cameraZ;
   double previousCameraX;
   double previousCameraY;
   double previousCameraZ;
   float partialTick;
   float frameTime;
   float frameTimeCounter;
   int frameCounter;
   float sunAngle;
   float shadowAngle;
   float celestialAngle;
   float rainStrength;
   float wetness;
   float blindness;
   float darkness;
   static float darknessFactor;
   static float darknessLightFactor;
   float nightVision;
   float screenBrightness;
   float centerDepthSmooth;
   float aspectRatio;
   float viewWidth;
   float viewHeight;
   float nearPlane;
   float farPlane;
   private static final float шЧ = 384.0F;
   float eyeAltitude;
   float fogStart;
   float fogEnd;
   float fogDensity;
   int fogMode;
   int fogShape;
   int worldTime;
   int worldDay;
   int moonPhase;
   int eyeInWater;
   int biome = -1;
   int biomeCategory;
   int biomePrecipitation;
   float temperature;
   float rainfall;
   int eyeBlockBrightness;
   int eyeSkyBrightness;
   float smoothEyeBlockBrightness;
   float smoothEyeSkyBrightness;
   private boolean smoothingInitialized;
   int heldItemId = -1;
   int offhandItemId = -1;
   int heldBlockLight;
   int offhandBlockLight;
   int renderStage;
   int entityId = -1;
   int blockEntityId;
   int renderedItemId = -1;
   int bedrockLevel;
   int heightLimit;
   int К8;
   int К5;
   boolean rightHanded = true;
   boolean hideGui = true;
   final Vector4f entityColor = new Vector4f(0.0F, 0.0F, 0.0F, 0.0F);
   private long previousFrameNanos;
   private boolean previousFrameInitialized;
   float thunderStrength;
   float currentPlayerAir;
   float maxPlayerAir;
   float currentPlayerHunger;
   float maxPlayerHunger;
   float currentPlayerArmor;
   float maxPlayerArmor;
   boolean spectator;
   boolean sneaking;
   boolean sprinting;
   boolean hurt;
   boolean invisible;
   boolean burning;
   boolean onGround;
   boolean swimming;
   final Vector3f playerLookVector;
   final Vector3f playerBodyVector;
   private static final long RESET_FRAME_NANOS = -1L;
   private static final long INITIAL_FRAME_NANOS = -1L;
   private static final double NANOS_PER_SECOND = 1.0E9;
   private static final float FRAME_TIME_COUNTER_WRAP_SECONDS = 3600.0F;
   private static final int FRAME_COUNTER_WRAP = 720720;
   private static final float NEAR_PLANE = 0.05F;
   private static final float MENU_WORLD_FAR_PLANE = 384.0F;
   private static final float CHUNK_SIZE_BLOCKS = 16.0F;
   private static final float SUN_ANGLE_WRAP_THRESHOLD = 0.75F;
   private static final float SUN_ANGLE_OFFSET = 0.25F;
   private static final float SUN_ANGLE_WRAP_OFFSET = 0.75F;
   private static final float SHADOW_ANGLE_WRAP_THRESHOLD = 0.5F;
   private static final float SHADOW_ANGLE_WRAP_OFFSET = 0.5F;
   private static final long DAY_TIME_TICKS = 24000L;
   private static final long TICKS_PER_WORLD_DAY = 24000L;
   private static final float RED_CHANNEL_SCALE = 255.0F;
   private static final float GREEN_CHANNEL_SCALE = 255.0F;
   private static final float BLUE_CHANNEL_SCALE = 255.0F;
   private static final float BLINDNESS_FADE_TICKS = 20.0F;
   private static final float HUNGER_NORMALIZATION_SCALE = 20.0F;
   private static final float MAX_PLAYER_HUNGER = 20.0F;
   private static final float ARMOR_NORMALIZATION_SCALE = 20.0F;
   private static final float MAX_PLAYER_ARMOR = 20.0F;
   private static final float DAYLIGHT_HALF_CYCLE = 0.5F;
   private static final float UP_VECTOR_LENGTH = 100.0F;
   private static final double UP_VECTOR_YAW_DEGREES = -90.0;
   private static final float SUN_VECTOR_LENGTH = 100.0F;
   private static final double SUN_VECTOR_YAW_DEGREES = -90.0;
   private static final float DEGREES_PER_CELESTIAL_CYCLE = 360.0F;
   private static final float SHADOW_ROTATION_WRAP_THRESHOLD = 0.25F;
   private static final float SHADOW_ROTATION_FORWARD_OFFSET = 0.75F;
   private static final float SHADOW_ROTATION_BACKWARD_OFFSET = 0.25F;
   private static final double SHADOW_PITCH_DEGREES = 90.0;
   private static final float SHADOW_ROTATION_DEGREES = -360.0F;
   private static final float HALF_LIFE_TIME_SCALE = 0.01F;
   private static final double HALF_LIFE_LOG_BASE = 2.0;

   static float smooth(float current, float target, float halfLife, float frameTime) {
      if (!(halfLife <= 0.0F) && !(frameTime <= 0.0F)) {
         float decayRate = 1.0F / (halfLife * HALF_LIFE_TIME_SCALE / (float)Math.log(HALF_LIFE_LOG_BASE));
         float blendFactor = 1.0F - (float)Math.exp(-decayRate * frameTime);
         return current + (target - current) * blendFactor;
      } else {
         return target;
      }
   }

   Matrix3f normalMatrix(Matrix4f modelView) {
      return new Matrix3f(modelView).invert().transpose();
   }

   private void updateCelestialVectors() {
      this.sunPosition.set(this.sunVector(this.celestialAngle));
      this.moonPosition.set(this.sunPosition).negate();
      this.shadowLightPosition.set(this.sunAngle < DAYLIGHT_HALF_CYCLE ? this.sunPosition : this.moonPosition);
      Vector4f upVector = new Vector4f(0.0F, UP_VECTOR_LENGTH, 0.0F, 0.0F);
      new Matrix4f(this.modelView).rotateY((float)Math.toRadians(UP_VECTOR_YAW_DEGREES)).transform(upVector);
      this.upPosition.set(upVector.x, upVector.y, upVector.z);
   }

   int entityId(EntityType<?> entityType) {
      return this.entityIds.getEntityId(entityType);
   }

   private void updatePlayer(Minecraft minecraft, float partialTick) {
      LocalPlayer player = minecraft.player;
      if (player == null) {
         this.heldItemId = -1;
         this.offhandItemId = -1;
         this.heldBlockLight = 0;
         this.offhandBlockLight = 0;
      } else {
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         this.heldItemId = this.itemIds.getItemId(mainHandItem);
         this.offhandItemId = this.itemIds.getItemId(offhandItem);
         int mainHandLight = heldBlockLight(mainHandItem);
         int offhandLight = heldBlockLight(offhandItem);
         if (!sg.ShaderPackProperties.booleanOrDefault(this.properties.dynamicHandLight, true)) {
            mainHandLight = 0;
            offhandLight = 0;
         }

         boolean oldHandLight = sg.ShaderPackProperties.booleanOrDefault(this.properties.oldHandLight, true);
         if (oldHandLight && offhandLight > mainHandLight) {
            this.heldItemId = this.offhandItemId;
            mainHandLight = offhandLight;
         }

         this.heldBlockLight = mainHandLight;
         this.offhandBlockLight = offhandLight;
         this.spectator = player.isSpectator();
         this.sneaking = player.isCrouching();
         this.sprinting = player.isSprinting();
         this.hurt = player.hurtTime > 0;
         this.invisible = player.isInvisible();
         this.burning = player.isOnFire();
         this.onGround = player.onGround();
         this.swimming = player.isSwimming();
         this.currentPlayerAir = (float)player.getAirSupply() / Math.max(1, player.getMaxAirSupply());
         this.maxPlayerAir = player.getMaxAirSupply();
         this.currentPlayerHunger = player.getFoodData().getFoodLevel() / HUNGER_NORMALIZATION_SCALE;
         this.maxPlayerHunger = MAX_PLAYER_HUNGER;
         this.currentPlayerArmor = player.getArmorValue() / ARMOR_NORMALIZATION_SCALE;
         this.maxPlayerArmor = MAX_PLAYER_ARMOR;
         Vec3 lookVector = player.getViewVector(partialTick);
         this.playerLookVector.set((float)lookVector.x, (float)lookVector.y, (float)lookVector.z);
         float bodyYawRadians = (float)Math.toRadians(-player.getViewYRot(partialTick));
         this.playerBodyVector.set((float)Math.sin(bodyYawRadians), 0.0F, (float)Math.cos(bodyYawRadians));
      }
   }

   int itemId(ItemStack itemStack) {
      return this.itemIds.getItemId(itemStack);
   }

   void resetHistory() {
      this.previousFrameInitialized = false;
      this.smoothingInitialized = false;
      this.previousFrameNanos = RESET_FRAME_NANOS;
   }

   boolean usesEntityIds() {
      return !this.entityIds.isEmpty();
   }

   private void updateShadowMatrices() {
      float shadowDistance = this.directives.shadowDistance;
      this.shadowProjection
         .identity()
         .setOrthoSymmetric(shadowDistance * 2.0F, shadowDistance * 2.0F, this.directives.shadowNearPlane, this.directives.shadowFarPlane);
      float shadowRotation = this.shadowAngle < SHADOW_ROTATION_WRAP_THRESHOLD ? this.shadowAngle + SHADOW_ROTATION_FORWARD_OFFSET : this.shadowAngle - SHADOW_ROTATION_BACKWARD_OFFSET;
      this.shadowModelView.identity();
      this.shadowModelView.rotateX((float)Math.toRadians(SHADOW_PITCH_DEGREES));
      this.shadowModelView.rotateZ((float)Math.toRadians(shadowRotation * SHADOW_ROTATION_DEGREES));
      this.shadowModelView.rotateX((float)Math.toRadians(this.directives.sunPathRotation));
      float snapInterval = this.directives.shadowIntervalSize;
      if (Math.abs(snapInterval) != 0.0F) {
         float snapX = (float)this.cameraX % snapInterval - snapInterval / 2.0F;
         float snapY = (float)this.cameraY % snapInterval - snapInterval / 2.0F;
         float snapZ = (float)this.cameraZ % snapInterval - snapInterval / 2.0F;
         this.shadowModelView.translate(snapX, snapY, snapZ);
      }

      this.shadowModelView.invert(this.inverseShadowModelView);
      this.shadowProjection.invert(this.inverseShadowProjection);
   }

   private static int heldBlockLight(ItemStack itemStack) {
      if (itemStack.getItem() instanceof BlockItem blockItem) {
         return blockItem.getBlock().defaultBlockState().getLightEmission();
      } else {
         return itemStack.is(Items.LAVA_BUCKET) ? 15 : 0;
      }
   }

   void updateFrame(Camera camera, Matrix4f modelView, Matrix4f projection, float partialTick) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      long frameNanos = System.nanoTime();
      this.frameTime = this.previousFrameNanos < 0L ? 0.0F : (float)((frameNanos - this.previousFrameNanos) / NANOS_PER_SECOND);
      this.previousFrameNanos = frameNanos;
      this.frameTimeCounter = (this.frameTimeCounter + this.frameTime) % FRAME_TIME_COUNTER_WRAP_SECONDS;
      this.frameCounter = (this.frameCounter + 1) % FRAME_COUNTER_WRAP;
      this.partialTick = partialTick;
      this.previousModelView.set(this.modelView);
      this.previousProjection.set(this.projection);
      this.modelView.set(modelView);
      this.projection.set(projection);
      this.modelView.invert(this.inverseModelView);
      this.projection.invert(this.inverseProjection);
      if (!this.previousFrameInitialized) {
         this.previousModelView.set(this.modelView);
         this.previousProjection.set(this.projection);
      }

      Vec3 cameraPosition = camera.getPosition();
      this.previousCameraX = this.previousFrameInitialized ? this.cameraX : cameraPosition.x;
      this.previousCameraY = this.previousFrameInitialized ? this.cameraY : cameraPosition.y;
      this.previousCameraZ = this.previousFrameInitialized ? this.cameraZ : cameraPosition.z;
      this.cameraX = cameraPosition.x;
      this.cameraY = cameraPosition.y;
      this.cameraZ = cameraPosition.z;
      this.previousFrameInitialized = true;
      this.cameraPosition.set((float)this.cameraX, (float)this.cameraY, (float)this.cameraZ);
      this.previousCameraPosition.set((float)this.previousCameraX, (float)this.previousCameraY, (float)this.previousCameraZ);
      this.cameraPositionFract
         .set(
            (float)(this.cameraX - Math.floor(this.cameraX)),
            (float)(this.cameraY - Math.floor(this.cameraY)),
            (float)(this.cameraZ - Math.floor(this.cameraZ))
         );
      this.viewWidth = sg.ShaderVideoSettings.scaledRenderDimension(minecraft.getWindow().getWidth());
      this.viewHeight = sg.ShaderVideoSettings.scaledRenderDimension(minecraft.getWindow().getHeight());
      this.aspectRatio = this.viewHeight == 0.0F ? 1.0F : this.viewWidth / this.viewHeight;
      this.nearPlane = NEAR_PLANE;
      this.farPlane = sg.MenuWorldManager.isMenuWorld(minecraft.level) ? MENU_WORLD_FAR_PLANE : minecraft.options.renderDistance().get().intValue() * CHUNK_SIZE_BLOCKS;
      this.screenBrightness = (float)minecraft.options.gamma().get().doubleValue();
      this.eyeAltitude = (float)this.cameraY;
      if (level != null) {
         this.celestialAngle = level.getTimeOfDay(partialTick);
         this.sunAngle = this.celestialAngle < SUN_ANGLE_WRAP_THRESHOLD ? this.celestialAngle + SUN_ANGLE_OFFSET : this.celestialAngle - SUN_ANGLE_WRAP_OFFSET;
         this.shadowAngle = this.sunAngle < SHADOW_ANGLE_WRAP_THRESHOLD ? this.sunAngle : this.sunAngle - SHADOW_ANGLE_WRAP_OFFSET;
         this.worldTime = (int)(level.getDayTime() % DAY_TIME_TICKS);
         this.worldDay = (int)(level.getDayTime() / TICKS_PER_WORLD_DAY);
         this.moonPhase = level.getMoonPhase();
         this.rainStrength = level.getRainLevel(partialTick);
         this.bedrockLevel = level.getMinY();
         this.heightLimit = level.getHeight();
         int skyColorRgb = level.getSkyColor(cameraPosition, partialTick);
         this.skyColor
            .set(
               (skyColorRgb >> 16 & 0xFF) / RED_CHANNEL_SCALE, (skyColorRgb >> 8 & 0xFF) / GREEN_CHANNEL_SCALE, (skyColorRgb & 0xFF) / BLUE_CHANNEL_SCALE
            );
         BlockPos cameraBlockPos = BlockPos.containing(cameraPosition);
         this.biome = sg.ShaderBiomeIds.biomeId(level, cameraBlockPos);
         this.biomeCategory = sg.ShaderBiomeIds.categoryId(level, cameraBlockPos);
         this.biomePrecipitation = sg.ShaderBiomeIds.precipitationId(level, cameraBlockPos);
         this.temperature = sg.ShaderBiomeIds.temperature(level, cameraBlockPos);
         this.rainfall = sg.ShaderBiomeIds.rainfall(level, cameraBlockPos);
         this.eyeBlockBrightness = level.getBrightness(LightLayer.BLOCK, cameraBlockPos) * 16;
         this.eyeSkyBrightness = level.getBrightness(LightLayer.SKY, cameraBlockPos) * 16;
         if (sg.MenuWorldManager.isMenuWorld(level)) {
            this.eyeBlockBrightness = 0;
            this.eyeSkyBrightness = 240;
            this.smoothingInitialized = false;
         }
      }

      if (!this.smoothingInitialized) {
         this.smoothingInitialized = true;
         this.smoothEyeBlockBrightness = this.eyeBlockBrightness;
         this.smoothEyeSkyBrightness = this.eyeSkyBrightness;
         this.wetness = this.rainStrength;
      }

      this.smoothEyeBlockBrightness = smooth(this.smoothEyeBlockBrightness, this.eyeBlockBrightness, this.directives.eyeBrightnessHalflife, this.frameTime);
      this.smoothEyeSkyBrightness = smooth(this.smoothEyeSkyBrightness, this.eyeSkyBrightness, this.directives.eyeBrightnessHalflife, this.frameTime);
      this.wetness = smooth(this.wetness, this.rainStrength, this.wetness < this.rainStrength ? this.directives.drynessHalflife : this.directives.wetnessHalflife, this.frameTime);
      FogParameters fogParameters = sg.ShaderPackManager.fogParameters;
      this.fogColor.set(sg.ShaderPackManager.fogColor);
      this.irisFogColor
         .set(
            fogParameters == FogParameters.NO_FOG ? 1.0F : fogParameters.red(),
            fogParameters == FogParameters.NO_FOG ? 1.0F : fogParameters.green(),
            fogParameters == FogParameters.NO_FOG ? 1.0F : fogParameters.blue(),
            fogParameters == FogParameters.NO_FOG ? 1.0F : fogParameters.alpha()
         );
      this.fogStart = fogParameters.start();
      this.fogEnd = fogParameters.end();
      this.fogShape = fogParameters.shape().getIndex();
      this.fogMode = fogParameters == FogParameters.NO_FOG ? 0 : 9729;
      this.fogDensity = 0.0F;
      FogType cameraFluid = camera.getFluidInCamera();
      this.eyeInWater = cameraFluid == FogType.WATER
         ? 1
         : (cameraFluid == FogType.LAVA ? 2 : (cameraFluid == FogType.POWDER_SNOW ? 3 : 0));
      Entity cameraEntity = camera.getEntity();
      if (cameraEntity instanceof LivingEntity livingCameraEntity) {
         MobEffectInstance blindnessEffect = livingCameraEntity.getEffect(MobEffects.BLINDNESS);
         this.blindness = blindnessEffect == null ? 0.0F : Mth.clamp(blindnessEffect.getDuration() / BLINDNESS_FADE_TICKS, 0.0F, 1.0F);
         this.darkness = livingCameraEntity.hasEffect(MobEffects.DARKNESS) ? 1.0F : 0.0F;
         this.nightVision = livingCameraEntity.hasEffect(MobEffects.NIGHT_VISION)
            ? GameRenderer.getNightVisionScale(livingCameraEntity, partialTick)
            : 0.0F;
      } else {
         this.blindness = 0.0F;
         this.darkness = 0.0F;
         this.nightVision = 0.0F;
      }

      this.relativeEyePosition.set(0.0F, cameraEntity == null ? 0.0F : (float)(cameraEntity.getEyeY() - this.cameraY), 0.0F);
      this.thunderStrength = level == null ? 0.0F : level.getThunderLevel(partialTick);
      this.hideGui = minecraft.options.hideGui;
      this.rightHanded = minecraft.options.mainHand().get() == HumanoidArm.RIGHT;
      this.updatePlayer(minecraft, partialTick);
      this.updateCelestialVectors();
      this.updateShadowMatrices();
   }

   ShaderFrameState(sg.ShaderPackDefinition definition) {
      this.previousFrameNanos = INITIAL_FRAME_NANOS;
      this.playerLookVector = new Vector3f();
      this.playerBodyVector = new Vector3f();
      this.directives = definition.directives;
      this.itemIds = definition.itemIds;
      this.entityIds = definition.entityIds;
      this.properties = definition.properties;
   }

   private Vector3f sunVector(float celestialAngle) {
      Vector4f sunVector = new Vector4f(0.0F, SUN_VECTOR_LENGTH, 0.0F, 0.0F);
      Matrix4f sunTransform = new Matrix4f(this.modelView);
      sunTransform.rotateY((float)Math.toRadians(SUN_VECTOR_YAW_DEGREES));
      sunTransform.rotateZ((float)Math.toRadians(this.directives.sunPathRotation));
      sunTransform.rotateX((float)Math.toRadians(celestialAngle * DEGREES_PER_CELESTIAL_CYCLE));
      sunTransform.transform(sunVector);
      return new Vector3f(sunVector.x, sunVector.y, sunVector.z);
   }
}

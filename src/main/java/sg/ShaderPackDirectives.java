package sg;

final class ShaderPackDirectives {
   static final String[] COLOR_BUFFER_ALIASES = new String[]{
      sg.ShaderPackDirectives.GCOLOR_ALIAS,
      sg.ShaderPackDirectives.GDEPTH_ALIAS,
      sg.ShaderPackDirectives.GNORMAL_ALIAS,
      sg.ShaderPackDirectives.COMPOSITE_ALIAS,
      sg.ShaderPackDirectives.GAUX1_ALIAS,
      sg.ShaderPackDirectives.GAUX2_ALIAS,
      sg.ShaderPackDirectives.GAUX3_ALIAS,
      sg.ShaderPackDirectives.GAUX4_ALIAS
   };
   static final int MAX_COLOR_TARGETS = 16;
   static final int MAX_SHADOW_COLOR_TARGETS = 2;
   final sg.ShaderPackDirectives.RenderTargetDirective[] colorTargets = new sg.ShaderPackDirectives.RenderTargetDirective[16];
   final sg.ShaderPackDirectives.RenderTargetDirective[] shadowColorTargets = new sg.ShaderPackDirectives.RenderTargetDirective[2];
   final boolean[] shadowMipmaps = new boolean[2];
   final boolean[] shadowNearest = new boolean[2];
   final boolean[] shadowHardwareFiltering = new boolean[2];
   int noiseTextureResolution = 256;
   float sunPathRotation;
   float ambientOcclusionLevel = 1.0F;
   float wetnessHalflife;
   float drynessHalflife;
   float eyeBrightnessHalflife;
   float centerDepthHalflife;
   int shadowMapResolution;
   float shadowDistance;
   float shadowNearPlane;
   float shadowFarPlane;
   float shadowIntervalSize;
   float shadowDistanceRenderMultiplier;
   float entityShadowDistanceMultiplier;
   boolean defaultShadowHardwareFiltering;
   private static final float DISABLED_SHADOW_RENDER_DISTANCE = -1.0F;
   private static final float DEFAULT_WETNESS_HALFLIFE = 600.0F;
   private static final float DEFAULT_DRYNESS_HALFLIFE = 200.0F;
   private static final float DEFAULT_EYE_BRIGHTNESS_HALFLIFE = 10.0F;
   private static final float DEFAULT_SHADOW_DISTANCE = 160.0F;
   private static final float DEFAULT_SHADOW_NEAR_PLANE = -100.05F;
   private static final float DEFAULT_SHADOW_FAR_PLANE = 156.0F;
   private static final float DEFAULT_SHADOW_DISTANCE_RENDER_MULTIPLIER = -1.0F;
   private static final String NOISE_TEXTURE_RESOLUTION_KEY = "noiseTextureResolution";
   private static final String SUN_PATH_ROTATION_KEY = "sunPathRotation";
   private static final String AMBIENT_OCCLUSION_LEVEL_KEY = "ambientOcclusionLevel";
   private static final String WETNESS_HALFLIFE_KEY = "wetnessHalflife";
   private static final String DRYNESS_HALFLIFE_KEY = "drynessHalflife";
   private static final String EYE_BRIGHTNESS_HALFLIFE_KEY = "eyeBrightnessHalflife";
   private static final String CENTER_DEPTH_HALFLIFE_KEY = "centerDepthHalflife";
   private static final String SHADOW_MAP_RESOLUTION_KEY = "shadowMapResolution";
   private static final String SHADOW_DISTANCE_KEY = "shadowDistance";
   private static final String SHADOW_NEAR_PLANE_KEY = "shadowNearPlane";
   private static final String SHADOW_FAR_PLANE_KEY = "shadowFarPlane";
   private static final String SHADOW_INTERVAL_SIZE_KEY = "shadowIntervalSize";
   private static final String SHADOW_DISTANCE_RENDER_MULTIPLIER_KEY = "shadowDistanceRenderMul";
   private static final String ENTITY_SHADOW_DISTANCE_MULTIPLIER_KEY = "entityShadowDistanceMul";
   private static final String SHADOW_HARDWARE_FILTERING_KEY = "shadowHardwareFiltering";
   private static final String SHADOW_MIPMAP_KEY = "shadowtexMipmap";
   private static final String SHADOW_NEAREST_KEY = "shadowtexNearest";
   private static final String GCOLOR_ALIAS = "gcolor";
   private static final String GDEPTH_ALIAS = "gdepth";
   private static final String GNORMAL_ALIAS = "gnormal";
   private static final String COMPOSITE_ALIAS = "composite";
   private static final String GAUX1_ALIAS = "gaux1";
   private static final String GAUX2_ALIAS = "gaux2";
   private static final String GAUX3_ALIAS = "gaux3";
   private static final String GAUX4_ALIAS = "gaux4";

   void applyConstants(sg.GlslConstantDeclarations constants) {
      this.noiseTextureResolution = constants.getInt(NOISE_TEXTURE_RESOLUTION_KEY, this.noiseTextureResolution);
      this.sunPathRotation = constants.getFloat(SUN_PATH_ROTATION_KEY, this.sunPathRotation);
      this.ambientOcclusionLevel = Math.max(0.0F, Math.min(1.0F, constants.getFloat(AMBIENT_OCCLUSION_LEVEL_KEY, this.ambientOcclusionLevel)));
      this.wetnessHalflife = constants.getFloat(WETNESS_HALFLIFE_KEY, this.wetnessHalflife);
      this.drynessHalflife = constants.getFloat(DRYNESS_HALFLIFE_KEY, this.drynessHalflife);
      this.eyeBrightnessHalflife = constants.getFloat(EYE_BRIGHTNESS_HALFLIFE_KEY, this.eyeBrightnessHalflife);
      this.centerDepthHalflife = constants.getFloat(CENTER_DEPTH_HALFLIFE_KEY, this.centerDepthHalflife);
      this.shadowMapResolution = constants.getInt(SHADOW_MAP_RESOLUTION_KEY, this.shadowMapResolution);
      this.shadowDistance = constants.getFloat(SHADOW_DISTANCE_KEY, this.shadowDistance);
      this.shadowNearPlane = constants.getFloat(SHADOW_NEAR_PLANE_KEY, this.shadowNearPlane);
      this.shadowFarPlane = constants.getFloat(SHADOW_FAR_PLANE_KEY, this.shadowFarPlane);
      this.shadowIntervalSize = constants.getFloat(SHADOW_INTERVAL_SIZE_KEY, this.shadowIntervalSize);
      this.shadowDistanceRenderMultiplier = constants.getFloat(SHADOW_DISTANCE_RENDER_MULTIPLIER_KEY, this.shadowDistanceRenderMultiplier);
      this.entityShadowDistanceMultiplier = constants.getFloat(ENTITY_SHADOW_DISTANCE_MULTIPLIER_KEY, this.entityShadowDistanceMultiplier);
      this.defaultShadowHardwareFiltering = constants.getBoolean(SHADOW_HARDWARE_FILTERING_KEY, this.defaultShadowHardwareFiltering);

      for (int shadowDepthIndex = 0; shadowDepthIndex < this.shadowMipmaps.length; shadowDepthIndex++) {
         this.shadowMipmaps[shadowDepthIndex] = constants.getBoolean(
            "shadowtex" + shadowDepthIndex + "Mipmap", constants.getBoolean(SHADOW_MIPMAP_KEY, this.shadowMipmaps[shadowDepthIndex])
         );
         this.shadowNearest[shadowDepthIndex] = constants.getBoolean(
            "shadowtex" + shadowDepthIndex + "Nearest", constants.getBoolean(SHADOW_NEAREST_KEY, this.shadowNearest[shadowDepthIndex])
         );
         this.shadowHardwareFiltering[shadowDepthIndex] = constants.getBoolean("shadowHardwareFiltering" + shadowDepthIndex, this.defaultShadowHardwareFiltering);
      }

      for (int colorIndex = 0; colorIndex < this.colorTargets.length; colorIndex++) {
         sg.ShaderPackDirectives.RenderTargetDirective colorTarget = this.colorTargets[colorIndex];
         colorTarget.format = constants.getString(
            "colortex" + colorIndex + "Format", colorTarget.format
         );
         colorTarget.clear = constants.getBoolean("colortex" + colorIndex + "Clear", colorTarget.clear);
         colorTarget.clearColor = constants.getVector4("colortex" + colorIndex + "ClearColor", colorTarget.clearColor);
         if (colorIndex < COLOR_BUFFER_ALIASES.length) {
            colorTarget.format = constants.getString(COLOR_BUFFER_ALIASES[colorIndex] + "Format", colorTarget.format);
            colorTarget.clear = constants.getBoolean(COLOR_BUFFER_ALIASES[colorIndex] + "Clear", colorTarget.clear);
            colorTarget.clearColor = constants.getVector4(COLOR_BUFFER_ALIASES[colorIndex] + "ClearColor", colorTarget.clearColor);
         }
      }

      for (int shadowColorIndex = 0; shadowColorIndex < this.shadowColorTargets.length; shadowColorIndex++) {
         sg.ShaderPackDirectives.RenderTargetDirective shadowColorTarget = this.shadowColorTargets[shadowColorIndex];
         shadowColorTarget.format = constants.getString(
            "shadowcolor" + shadowColorIndex + "Format", shadowColorTarget.format
         );
         shadowColorTarget.clear = constants.getBoolean("shadowcolor" + shadowColorIndex + "Clear", shadowColorTarget.clear);
         shadowColorTarget.clearColor = constants.getVector4("shadowcolor" + shadowColorIndex + "ClearColor", shadowColorTarget.clearColor);
      }
   }

   ShaderPackDirectives() {
      this.wetnessHalflife = DEFAULT_WETNESS_HALFLIFE;
      this.drynessHalflife = DEFAULT_DRYNESS_HALFLIFE;
      this.eyeBrightnessHalflife = DEFAULT_EYE_BRIGHTNESS_HALFLIFE;
      this.centerDepthHalflife = 1.0F;
      this.shadowMapResolution = 1024;
      this.shadowDistance = DEFAULT_SHADOW_DISTANCE;
      this.shadowNearPlane = DEFAULT_SHADOW_NEAR_PLANE;
      this.shadowFarPlane = DEFAULT_SHADOW_FAR_PLANE;
      this.shadowIntervalSize = 2.0F;
      this.shadowDistanceRenderMultiplier = DEFAULT_SHADOW_DISTANCE_RENDER_MULTIPLIER;
      this.entityShadowDistanceMultiplier = 1.0F;

      for (int colorIndex = 0; colorIndex < this.colorTargets.length; colorIndex++) {
         this.colorTargets[colorIndex] = new sg.ShaderPackDirectives.RenderTargetDirective();
      }

      for (int shadowColorIndex = 0; shadowColorIndex < this.shadowColorTargets.length; shadowColorIndex++) {
         this.shadowColorTargets[shadowColorIndex] = new sg.ShaderPackDirectives.RenderTargetDirective();
         this.shadowColorTargets[shadowColorIndex].clearColor = new float[]{1.0F, 1.0F, 1.0F, 1.0F};
      }
   }

   float[] clearColor(int bufferIndex, float[] fallback) {
      sg.ShaderPackDirectives.RenderTargetDirective target = this.colorTargets[bufferIndex];
      if (target.clearColor != null) {
         return target.clearColor;
      } else if (bufferIndex == 0) {
         return fallback;
      } else {
         return bufferIndex == 1 ? new float[]{1.0F, 1.0F, 1.0F, 1.0F} : new float[]{0.0F, 0.0F, 0.0F, 0.0F};
      }
   }

   float shadowRenderDistance() {
      return this.shadowDistanceRenderMultiplier >= 0.0F ? this.shadowDistance * this.shadowDistanceRenderMultiplier : DISABLED_SHADOW_RENDER_DISTANCE;
   }

   static final class RenderTargetDirective {
      String format;
      boolean clear;
      float[] clearColor;
      private static final String DEFAULT_COLOR_FORMAT = "RGBA8";

      RenderTargetDirective() {
         this.format = DEFAULT_COLOR_FORMAT;
         this.clear = true;
      }

      int internalFormat() {
         return sg.ShaderTextureFormats.parseInternalFormat(this.format);
      }
   }
}

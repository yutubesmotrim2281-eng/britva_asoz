package sg;

import britva.client.module.api.Modules;
import britva.client.module.impl.render.AirParticles;
import britva.client.module.impl.render.Chams;
import britva.client.module.impl.render.CloneTrails;
import britva.client.module.impl.render.IceHands;
import britva.client.module.impl.render.JumpRings;
import britva.client.module.impl.render.SparkTrails;

public final class RenderEffectSettingsSnapshot {
   private static final sg.RenderEffectSettingsSnapshot INSTANCE = new sg.RenderEffectSettingsSnapshot();
   public boolean sparkTrailsEnabled;
   public boolean sparkGlow;
   public boolean sparkFirstPerson = true;
   public int sparkPrimaryColor;
   public int sparkTailColor;
   public float sparkLifespanSeconds;
   public int sparkDensity;
   public float sparkSize;
   public float sparkRevealStart;
   public float sparkOpacity;
   public boolean cloneSilhouettesEnabled;
   public boolean cloneGlassEnabled;
   public boolean cloneFirstPerson;
   public float cloneSpacing;
   public float cloneBreakDelaySeconds;
   public float silhouetteSpacing;
   public float silhouetteFadeSeconds;
   public float silhouetteGlowStrength;
   public int silhouetteColor;
   public boolean clonePiecesEnabled;
   public boolean clonePiecesFirstPerson;
   public float clonePieceDensity;
   public float cloneIdlePieceDensity;
   public int clonePieceSize;
   public int cloneSandSubdivision;
   public float clonePieceFallSpeed;
   public float cloneSandLifespanSeconds;
   public float clonePieceSpread;
   public int clonePieceSpawnMask;
   public boolean cloneSandThemeColor;
   public int cloneSandColor;
   public boolean airParticlesEnabled;
   public int airSpawnRate;
   public int airMaxParticles;
   public float airSpawnRadius;
   public float airParticleSize;
   public boolean airGlow;
   public int airPrimaryColor;
   public int airSecondaryColor;
   public float airParticleSpeed;
   public int airLifespanMillis;
   public float airOpacity;
   public boolean airMovementOnly;
   public sg.AirParticleSpawnDirection airSpawnDirection;
   public sg.AirParticleCameraDirection airCameraDirection;
   public boolean jumpRingsEnabled;
   public float jumpRingLifespanMillis;
   public float jumpRingRadius;
   public sg.JumpRingEasing jumpRingEasing;
   public sg.JumpRingColorMode jumpRingColorMode;
   public int jumpRingColor;
   public float jumpRingDarkening;
   public float jumpRingThickness;
   public float jumpRingWallBounce;
   public float jumpRingGlowWidth;
   public float jumpRingGlowStrength;
   public float jumpRingEdgeSoftness;
   public float jumpRingHotEdge;
   public float jumpRingEdgeMotion;
   public float jumpRingWallSplash;
   public boolean jumpRingSparks;
   public boolean jumpRingOnLanding;
   public boolean jumpRingCliffSpill;
   public boolean jumpRingSoftEdges;
   public boolean jumpRingFlash;
   public boolean jumpRingWallEcho;
   public sg.EntityChamsMaterial chamsMaterial;
   public int chamsColor;
   public boolean chamsPlayers;
   public boolean chamsChests;
   public boolean iceHandsEnabled;
   public int iceHandsColor;
   public float iceHandsDensity;
   public float iceHandsDistortionMultiplier;
   public String iceHandsImage;
   public float iceHandsDepth;
   public float iceHandsDistortion;
   public float iceHandsRim;
   public float iceHandsTransmission;
   public float iceHandsBlueTint;
   public float iceHandsHighlight;
   public float iceHandsTextureShadow;
   public float iceHandsTopLight;
   public float iceHandsEdge;
   public float iceHandsFacets;
   public float iceHandsChromaticity;
   public float iceHandsFrost;
   public float iceHandsLightBand;
   public float iceHandsCrystalCells;
   public float iceHandsCrystalBend;
   public float iceHandsCrystalThickness;
   public float iceHandsImageZoom;
   public float iceHandsImageOffsetX;
   public float iceHandsImageOffsetY;
   private static SparkTrails sparkTrails;
   private static CloneTrails cloneTrails;
   private static AirParticles airParticles;
   private static JumpRings jumpRings;
   private static Chams chams;
   private static IceHands iceHands;
   private static boolean modulesBound;
   private static final int DEFAULT_SPARK_PRIMARY_COLOR = 6199030;
   private static final int DEFAULT_SPARK_TAIL_COLOR = 10185983;
   private static final float DEFAULT_SPARK_SIZE = 0.4F;
   private static final float DEFAULT_SPARK_REVEAL_START = 0.25F;
   private static final float DEFAULT_CLONE_SPACING = 1.8F;
   private static final float DEFAULT_CLONE_BREAK_DELAY_SECONDS = 0.26F;
   private static final float DEFAULT_SILHOUETTE_SPACING = 0.5F;
   private static final float DEFAULT_SILHOUETTE_FADE_SECONDS = 0.6F;
   private static final int DEFAULT_SILHOUETTE_COLOR = 6199030;
   private static final float DEFAULT_CLONE_PIECE_DENSITY = 16.0F;
   private static final float DEFAULT_CLONE_IDLE_PIECE_DENSITY = 4.0F;
   private static final float DEFAULT_CLONE_PIECE_FALL_SPEED = 0.45F;
   private static final int DEFAULT_CLONE_SAND_COLOR = 6199030;
   private static final float DEFAULT_AIR_SPAWN_RADIUS = 10.0F;
   private static final float DEFAULT_AIR_PARTICLE_SIZE = 0.35F;
   private static final int DEFAULT_AIR_PRIMARY_COLOR = 6199030;
   private static final int DEFAULT_AIR_SECONDARY_COLOR = 10185983;
   private static final float DEFAULT_AIR_PARTICLE_SPEED = 0.45F;
   private static final float DEFAULT_JUMP_RING_LIFESPAN_MILLIS = 1500.0F;
   private static final float DEFAULT_JUMP_RING_RADIUS = 3.0F;
   private static final int DEFAULT_JUMP_RING_COLOR = 6199030;
   private static final float DEFAULT_JUMP_RING_DARKENING = 0.55F;
   private static final float DEFAULT_JUMP_RING_THICKNESS = 0.22F;
   private static final float DEFAULT_JUMP_RING_WALL_BOUNCE = 0.4F;
   private static final float DEFAULT_JUMP_RING_GLOW_WIDTH = 3.2F;
   private static final float DEFAULT_JUMP_RING_GLOW_STRENGTH = 0.3F;
   private static final float DEFAULT_JUMP_RING_HOT_EDGE = 0.6F;
   private static final float DEFAULT_JUMP_RING_EDGE_MOTION = 0.35F;
   private static final int DEFAULT_CHAMS_COLOR = 6199030;
   private static final int DEFAULT_ICE_HANDS_COLOR = 6199030;
   private static final String DEFAULT_ICE_HANDS_IMAGE = "Долина";
   private static final float DEFAULT_ICE_HANDS_TOP_LIGHT = 0.55F;
   private static final float DEFAULT_ICE_HANDS_EDGE = 0.35F;
   private static final float DEFAULT_ICE_HANDS_FACETS = 0.7F;
   private static final float DEFAULT_ICE_HANDS_CHROMATICITY = 0.35F;
   private static final float DEFAULT_ICE_HANDS_FROST = 0.45F;
   private static final float DEFAULT_ICE_HANDS_LIGHT_BAND = 0.5F;
   private static final float DEFAULT_ICE_HANDS_CRYSTAL_CELLS = 7.0F;
   private static final float DEFAULT_ICE_HANDS_CRYSTAL_BEND = 0.7F;
   private static final float DEFAULT_ICE_HANDS_CRYSTAL_THICKNESS = 0.05F;

   public static sg.RenderEffectSettingsSnapshot get() {
      return INSTANCE;
   }

   public static sg.RenderEffectSettingsSnapshot refreshAndGet() {
      INSTANCE.refresh();
      return INSTANCE;
   }

   private static void bindModules() {
      if (!modulesBound) {
         Modules modules = Modules.getInstance();
         if (modules != null) {
            sparkTrails = modules.get(SparkTrails.class);
            cloneTrails = modules.get(CloneTrails.class);
            airParticles = modules.get(AirParticles.class);
            jumpRings = modules.get(JumpRings.class);
            chams = modules.get(Chams.class);
            modulesBound = sparkTrails != null && airParticles != null && jumpRings != null && chams != null;
         }
      }
   }

   private void refresh() {
      bindModules();
      SparkTrails sparkTrailsModule = sparkTrails;
      this.sparkTrailsEnabled = sparkTrailsModule != null && sparkTrailsModule.isActiveForPrimarySession();
      if (this.sparkTrailsEnabled) {
         this.sparkGlow = sparkTrailsModule.glowEnabled();
         this.sparkFirstPerson = sparkTrailsModule.renderFirstPerson();
         this.sparkPrimaryColor = sparkTrailsModule.headColor();
         this.sparkTailColor = sparkTrailsModule.tailColor();
         this.sparkLifespanSeconds = sparkTrailsModule.lifetime();
         this.sparkDensity = sparkTrailsModule.density();
         this.sparkSize = sparkTrailsModule.size();
         this.sparkRevealStart = sparkTrailsModule.spawnSize();
         this.sparkOpacity = sparkTrailsModule.opacity();
      }

      CloneTrails cloneTrailsModule = cloneTrails;
      boolean clonesActive = cloneTrailsModule != null && cloneTrailsModule.isActiveForPrimarySession();
      this.cloneSilhouettesEnabled = clonesActive && !cloneTrailsModule.isPiecesMode();
      this.clonePiecesEnabled = clonesActive && cloneTrailsModule.isPiecesMode();
      if (this.cloneSilhouettesEnabled) {
         this.cloneGlassEnabled = cloneTrailsModule.isGlassLightMode();
         this.cloneFirstPerson = cloneTrailsModule.isFirstPersonEnabled();
         this.cloneSpacing = cloneTrailsModule.getCloneDistance();
         this.cloneBreakDelaySeconds = cloneTrailsModule.getBreakDelay();
         this.silhouetteSpacing = cloneTrailsModule.getSilhouetteDistance();
         this.silhouetteFadeSeconds = cloneTrailsModule.getSilhouetteFade();
         this.silhouetteGlowStrength = cloneTrailsModule.getBloomStrength();
         this.silhouetteColor = sg.EffectColors.themeRgb();
      }

      if (this.clonePiecesEnabled) {
         this.clonePiecesFirstPerson = cloneTrailsModule.isFirstPersonEnabled();
         this.clonePieceDensity = cloneTrailsModule.getDensity();
         this.cloneIdlePieceDensity = cloneTrailsModule.getIdleEmission();
         this.clonePieceSize = cloneTrailsModule.getPieceSize();
         this.cloneSandSubdivision = cloneTrailsModule.getSandSubdivision();
         this.clonePieceFallSpeed = cloneTrailsModule.getFallSpeed();
         this.cloneSandLifespanSeconds = cloneTrailsModule.getSandLifetime();
         this.clonePieceSpread = cloneTrailsModule.getSpread();
         this.clonePieceSpawnMask = cloneTrailsModule.getSourceRegionMask();
         this.cloneSandThemeColor = cloneTrailsModule.isThemeSandEnabled();
         this.cloneSandColor = sg.EffectColors.themeRgb();
      }

      AirParticles airParticlesModule = airParticles;
      this.airParticlesEnabled = airParticlesModule != null && airParticlesModule.isActiveForPrimarySession();
      if (this.airParticlesEnabled) {
         this.airSpawnRate = airParticlesModule.getSpawnRate();
         this.airMaxParticles = airParticlesModule.getMaxParticles();
         this.airSpawnRadius = airParticlesModule.getRadius();
         this.airParticleSize = airParticlesModule.getSize();
         this.airGlow = airParticlesModule.hasBloom();
         this.airPrimaryColor = airParticlesModule.getColor();
         this.airSecondaryColor = airParticlesModule.getSecondaryColor();
         this.airParticleSpeed = airParticlesModule.getSpeed();
         this.airLifespanMillis = airParticlesModule.getLifetimeMillis();
         this.airOpacity = airParticlesModule.getOpacity();
         this.airMovementOnly = airParticlesModule.isMovementOnly();
         this.airSpawnDirection = airParticlesModule.getSpawnDirection();
         this.airCameraDirection = airParticlesModule.getCameraDirection();
      }

      JumpRings jumpRingsModule = jumpRings;
      this.jumpRingsEnabled = jumpRingsModule != null && jumpRingsModule.isActiveForPrimarySession();
      if (this.jumpRingsEnabled) {
         this.jumpRingLifespanMillis = jumpRingsModule.getLifetimeMillis();
         this.jumpRingRadius = jumpRingsModule.getRadius();
         this.jumpRingEasing = jumpRingsModule.getEasingMode();
         this.jumpRingColorMode = jumpRingsModule.getColorMode();
         this.jumpRingColor = jumpRingsModule.getColor();
         this.jumpRingDarkening = jumpRingsModule.getDarkness();
         this.jumpRingThickness = jumpRingsModule.getThickness();
         this.jumpRingWallBounce = jumpRingsModule.getWallBounce();
         this.jumpRingGlowWidth = jumpRingsModule.getGlowWidth();
         this.jumpRingGlowStrength = jumpRingsModule.getGlowStrength();
         this.jumpRingEdgeSoftness = jumpRingsModule.getEdgeSoftness();
         this.jumpRingHotEdge = jumpRingsModule.getEdgeHeat();
         this.jumpRingEdgeMotion = jumpRingsModule.getEdgeMotion();
         this.jumpRingWallSplash = jumpRingsModule.getWallSplash();
         this.jumpRingSparks = jumpRingsModule.hasSparks();
         this.jumpRingOnLanding = jumpRingsModule.hasLandingRing();
         this.jumpRingCliffSpill = jumpRingsModule.hasCliffSpill();
         this.jumpRingSoftEdges = jumpRingsModule.hasSoftEdges();
         this.jumpRingFlash = jumpRingsModule.hasFlash();
         this.jumpRingWallEcho = jumpRingsModule.hasWallEcho();
      }

      Chams chamsModule = chams;
      boolean chamsPreviouslyEnabled = this.chamsPlayers || this.chamsChests;
      boolean chamsActive = chamsModule != null && chamsModule.isActiveForPrimarySession();
      this.chamsPlayers = chamsActive && chamsModule.shouldRenderPlayers();
      this.chamsChests = chamsActive && chamsModule.shouldRenderChests();
      if (chamsActive) {
         this.chamsMaterial = chamsModule.getMaterial();
         this.chamsColor = chamsModule.getColor();
      }

      if (chamsPreviouslyEnabled && !this.chamsPlayers && !this.chamsChests) {
         sg.EntityChamsRenderCoordinator.release();
      }

      IceHands iceHandsModule = iceHands;
      boolean iceHandsPreviouslyEnabled = this.iceHandsEnabled;
      this.iceHandsEnabled = iceHandsModule != null && iceHandsModule.isActiveForPrimarySession();
      if (iceHandsPreviouslyEnabled && !this.iceHandsEnabled) {
         sg.IceHandRenderCoordinator.release();
      }

      if (this.iceHandsEnabled) {
         this.iceHandsColor = iceHandsModule.getColor();
         this.iceHandsDensity = iceHandsModule.getDensity();
         this.iceHandsDistortionMultiplier = iceHandsModule.getDistortionMultiplier();
         this.iceHandsImage = iceHandsModule.getImage();
         this.iceHandsDepth = iceHandsModule.getDepth();
         this.iceHandsDistortion = iceHandsModule.getDistortion();
         this.iceHandsRim = iceHandsModule.getRim();
         this.iceHandsTransmission = iceHandsModule.getThroughHand();
         this.iceHandsBlueTint = iceHandsModule.getBlueTint();
         this.iceHandsHighlight = iceHandsModule.getHighlight();
         this.iceHandsTextureShadow = iceHandsModule.getTextureShadow();
         this.iceHandsTopLight = iceHandsModule.getTopLight();
         this.iceHandsEdge = iceHandsModule.getEdge();
         this.iceHandsFacets = iceHandsModule.getFacets();
         this.iceHandsChromaticity = iceHandsModule.getChromaticAberration();
         this.iceHandsFrost = iceHandsModule.getFrost();
         this.iceHandsLightBand = iceHandsModule.getLightStripe();
         this.iceHandsCrystalCells = iceHandsModule.getCells();
         this.iceHandsCrystalBend = iceHandsModule.getBend();
         this.iceHandsCrystalThickness = iceHandsModule.getThickness();
         this.iceHandsImageZoom = iceHandsModule.getImageZoom();
         this.iceHandsImageOffsetX = iceHandsModule.getImageOffsetX();
         this.iceHandsImageOffsetY = iceHandsModule.getImageOffsetY();
      }
   }

   private RenderEffectSettingsSnapshot() {
      this.sparkPrimaryColor = DEFAULT_SPARK_PRIMARY_COLOR;
      this.sparkTailColor = DEFAULT_SPARK_TAIL_COLOR;
      this.sparkLifespanSeconds = 1.0F;
      this.sparkDensity = 4;
      this.sparkSize = DEFAULT_SPARK_SIZE;
      this.sparkRevealStart = DEFAULT_SPARK_REVEAL_START;
      this.sparkOpacity = 1.0F;
      this.cloneGlassEnabled = true;
      this.cloneFirstPerson = true;
      this.cloneSpacing = DEFAULT_CLONE_SPACING;
      this.cloneBreakDelaySeconds = DEFAULT_CLONE_BREAK_DELAY_SECONDS;
      this.silhouetteSpacing = DEFAULT_SILHOUETTE_SPACING;
      this.silhouetteFadeSeconds = DEFAULT_SILHOUETTE_FADE_SECONDS;
      this.silhouetteGlowStrength = 1.0F;
      this.silhouetteColor = DEFAULT_SILHOUETTE_COLOR;
      this.clonePiecesFirstPerson = true;
      this.clonePieceDensity = DEFAULT_CLONE_PIECE_DENSITY;
      this.cloneIdlePieceDensity = DEFAULT_CLONE_IDLE_PIECE_DENSITY;
      this.clonePieceSize = 1;
      this.cloneSandSubdivision = 4;
      this.clonePieceFallSpeed = DEFAULT_CLONE_PIECE_FALL_SPEED;
      this.cloneSandLifespanSeconds = 1.0F;
      this.clonePieceSpread = 1.0F;
      this.clonePieceSpawnMask = 2;
      this.cloneSandColor = DEFAULT_CLONE_SAND_COLOR;
      this.airSpawnRate = 5;
      this.airMaxParticles = 120;
      this.airSpawnRadius = DEFAULT_AIR_SPAWN_RADIUS;
      this.airParticleSize = DEFAULT_AIR_PARTICLE_SIZE;
      this.airPrimaryColor = DEFAULT_AIR_PRIMARY_COLOR;
      this.airSecondaryColor = DEFAULT_AIR_SECONDARY_COLOR;
      this.airParticleSpeed = DEFAULT_AIR_PARTICLE_SPEED;
      this.airLifespanMillis = 2200;
      this.airOpacity = 1.0F;
      this.airSpawnDirection = sg.AirParticleSpawnDirection.RANDOM;
      this.airCameraDirection = sg.AirParticleCameraDirection.TOWARD;
      this.jumpRingLifespanMillis = DEFAULT_JUMP_RING_LIFESPAN_MILLIS;
      this.jumpRingRadius = DEFAULT_JUMP_RING_RADIUS;
      this.jumpRingEasing = sg.JumpRingEasing.NORMAL;
      this.jumpRingColorMode = sg.JumpRingColorMode.CUSTOM;
      this.jumpRingColor = DEFAULT_JUMP_RING_COLOR;
      this.jumpRingDarkening = DEFAULT_JUMP_RING_DARKENING;
      this.jumpRingThickness = DEFAULT_JUMP_RING_THICKNESS;
      this.jumpRingWallBounce = DEFAULT_JUMP_RING_WALL_BOUNCE;
      this.jumpRingGlowWidth = DEFAULT_JUMP_RING_GLOW_WIDTH;
      this.jumpRingGlowStrength = DEFAULT_JUMP_RING_GLOW_STRENGTH;
      this.jumpRingEdgeSoftness = 1.0F;
      this.jumpRingHotEdge = DEFAULT_JUMP_RING_HOT_EDGE;
      this.jumpRingEdgeMotion = DEFAULT_JUMP_RING_EDGE_MOTION;
      this.jumpRingWallSplash = 1.0F;
      this.chamsMaterial = sg.EntityChamsMaterial.TEXTURE;
      this.chamsColor = DEFAULT_CHAMS_COLOR;
      this.iceHandsColor = DEFAULT_ICE_HANDS_COLOR;
      this.iceHandsDensity = 1.0F;
      this.iceHandsDistortionMultiplier = 1.0F;
      this.iceHandsImage = DEFAULT_ICE_HANDS_IMAGE;
      this.iceHandsTextureShadow = 1.0F;
      this.iceHandsTopLight = DEFAULT_ICE_HANDS_TOP_LIGHT;
      this.iceHandsEdge = DEFAULT_ICE_HANDS_EDGE;
      this.iceHandsFacets = DEFAULT_ICE_HANDS_FACETS;
      this.iceHandsChromaticity = DEFAULT_ICE_HANDS_CHROMATICITY;
      this.iceHandsFrost = DEFAULT_ICE_HANDS_FROST;
      this.iceHandsLightBand = DEFAULT_ICE_HANDS_LIGHT_BAND;
      this.iceHandsCrystalCells = DEFAULT_ICE_HANDS_CRYSTAL_CELLS;
      this.iceHandsCrystalBend = DEFAULT_ICE_HANDS_CRYSTAL_BEND;
      this.iceHandsCrystalThickness = DEFAULT_ICE_HANDS_CRYSTAL_THICKNESS;
      this.iceHandsImageZoom = 1.0F;
   }
}

package sg;

import britva.client.module.api.Modules;
import britva.client.module.impl.render.AbilityPreview;
import britva.client.module.impl.render.Animations;
import britva.client.module.impl.render.CriticalEffect;
import britva.client.module.impl.render.EntityESP;
import britva.client.module.impl.render.HitParticles;
import britva.client.render.ColorUtils;
import java.awt.Color;

public final class RenderEffectSettings {
   private static final sg.RenderEffectSettings INSTANCE = new sg.RenderEffectSettings();
   public boolean criticalEffectEnabled;
   public int criticalEffectColor;
   public float criticalEffectRadius;
   public int criticalEffectDurationTicks;
   public float criticalEffectBrightness;
   public boolean hitParticlesEnabled;
   public final boolean hitParticleGlow = false;
   public int hitParticleColor;
   public int hitParticleSprite;
   public sg.HitParticleMotion hitParticleMotion;
   public int hitParticleCount;
   public int hitParticleLifetimeTicks;
   public final float hitParticleSize = 0.2F;
   public float hitParticleSpeed;
   public float hitParticleGravity;
   public final float hitParticleOpacity = 1.0F;
   public boolean entityEffectEnabled;
   public int entityEffectColor;
   public float entityEffectOpacity;
   public boolean entityEffectThroughWalls;
   public float entityEffectDashSpeed;
   public static final int intValue20 = 65280;
   public boolean abilityPreviewEnabled;
   public boolean abilityPreviewThroughWalls;
   public float abilityPreviewOpacity;
   public final float abilityPreviewDashSpeed = 0.9F;
   public final float abilityPreviewSmoothingSeconds = 0.15F;
   public int trapPreviewColor;
   public int trapPreviewSize;
   public boolean platePreviewEnabled;
   public int platePreviewColor;
   public final int intValue23 = 7;
   public final int intValue13 = 7;
   public final int platePreviewDistance = 2;
   public boolean disorientPreviewEnabled;
   public int disorientPreviewColor;
   public final float disorientPreviewRadius = 12.0F;
   public final float disorientPreviewHeight = 1.5F;
   public boolean smokeEnabled;
   public int smokeColor;
   public float smokeSpeed;
   public float smokeBlur;
   public boolean handChamsEnabled;
   public sg.HandChamsMaterial handChamsMaterial;
   public int handChamsColor;
   public float handChamsDensity;
   public float handChamsBlur;
   private static CriticalEffect criticalEffectModule;
   private static HitParticles hitParticlesModule;
   private static EntityESP entityEspModule;
   private static AbilityPreview abilityPreviewModule;
   private static Animations animationsModule;
   private static boolean moduleHandlesReady;
   private static final int DEFAULT_CRITICAL_EFFECT_COLOR = 7119103;
   private static final float DEFAULT_CRITICAL_EFFECT_RADIUS = 4.5F;
   private static final float DEFAULT_CRITICAL_EFFECT_BRIGHTNESS = 0.9F;
   private static final int DEFAULT_HIT_PARTICLE_COLOR = 16777215;
   private static final float DEFAULT_HIT_PARTICLE_SIZE = 0.2F;
   private static final float DEFAULT_HIT_PARTICLE_SPEED = 4.0F;
   private static final float DEFAULT_HIT_PARTICLE_GRAVITY = 3.0F;
   private static final int DEFAULT_ENTITY_EFFECT_COLOR = 6734079;
   private static final float DEFAULT_ENTITY_EFFECT_OPACITY = 0.9F;
   private static final float DEFAULT_ABILITY_PREVIEW_OPACITY = 0.85F;
   private static final float DEFAULT_ABILITY_PREVIEW_DASH_SPEED = 0.9F;
   private static final float DEFAULT_ABILITY_PREVIEW_SMOOTHING_SECONDS = 0.15F;
   private static final int DEFAULT_TRAP_PREVIEW_COLOR = 11885567;
   private static final int DEFAULT_PLATE_PREVIEW_COLOR = 6199030;
   private static final int DEFAULT_DISORIENT_PREVIEW_COLOR = 16726862;
   private static final float DEFAULT_DISORIENT_PREVIEW_RADIUS = 12.0F;
   private static final float DEFAULT_DISORIENT_PREVIEW_HEIGHT = 1.5F;
   private static final int DEFAULT_SMOKE_COLOR = 10209535;
   private static final float DEFAULT_SMOKE_BLUR = 1.2F;
   private static final int DEFAULT_HAND_CHAMS_COLOR = 6199030;
   private static final int THEME_RGB_MASK = 16777215;
   private static final float HUE_DEGREES = 360.0F;
   private static final float HUE_SATURATION = 0.85F;
   private static final int HUE_RGB_MASK = 16777215;

   public int getEntityEffectColor(int group) {
      EntityESP entityEsp = entityEspModule;
      return entityEsp == null ? -1 : entityEsp.getPlayerEffectCategory(group);
   }

   private RenderEffectSettings() {
      this.criticalEffectColor = DEFAULT_CRITICAL_EFFECT_COLOR;
      this.criticalEffectRadius = DEFAULT_CRITICAL_EFFECT_RADIUS;
      this.criticalEffectDurationTicks = 16;
      this.criticalEffectBrightness = DEFAULT_CRITICAL_EFFECT_BRIGHTNESS;
      this.hitParticleColor = DEFAULT_HIT_PARTICLE_COLOR;
      this.hitParticleMotion = sg.HitParticleMotion.SWIRL;
      this.hitParticleCount = 10;
      this.hitParticleLifetimeTicks = 14;
      this.hitParticleSpeed = DEFAULT_HIT_PARTICLE_SPEED;
      this.hitParticleGravity = DEFAULT_HIT_PARTICLE_GRAVITY;
      this.entityEffectColor = DEFAULT_ENTITY_EFFECT_COLOR;
      this.entityEffectOpacity = DEFAULT_ENTITY_EFFECT_OPACITY;
      this.entityEffectThroughWalls = true;
      this.abilityPreviewOpacity = DEFAULT_ABILITY_PREVIEW_OPACITY;
      this.trapPreviewColor = DEFAULT_TRAP_PREVIEW_COLOR;
      this.trapPreviewSize = 3;
      this.platePreviewEnabled = true;
      this.platePreviewColor = DEFAULT_PLATE_PREVIEW_COLOR;
      this.disorientPreviewEnabled = true;
      this.disorientPreviewColor = DEFAULT_DISORIENT_PREVIEW_COLOR;
      this.smokeColor = DEFAULT_SMOKE_COLOR;
      this.smokeSpeed = 1.0F;
      this.smokeBlur = DEFAULT_SMOKE_BLUR;
      this.handChamsMaterial = sg.HandChamsMaterial.FILL;
      this.handChamsColor = DEFAULT_HAND_CHAMS_COLOR;
      this.handChamsDensity = 1.0F;
      this.handChamsBlur = 1.0F;
   }

   private static void resolveModules() {
      if (!moduleHandlesReady) {
         Modules modules = Modules.getInstance();
         if (modules != null) {
            criticalEffectModule = modules.get(CriticalEffect.class);
            hitParticlesModule = modules.get(HitParticles.class);
            entityEspModule = modules.get(EntityESP.class);
            abilityPreviewModule = modules.get(AbilityPreview.class);
            animationsModule = modules.get(Animations.class);
            moduleHandlesReady = criticalEffectModule != null && hitParticlesModule != null && entityEspModule != null && abilityPreviewModule != null && animationsModule != null;
         }
      }
   }

   public static int getRgbColor(boolean useTheme, float hueDegrees) {
      return useTheme
         ? ColorUtils.getThemeColor() & THEME_RGB_MASK
         : Color.HSBtoRGB(hueDegrees / HUE_DEGREES, HUE_SATURATION, 1.0F) & HUE_RGB_MASK;
   }

   private void refresh() {
      resolveModules();
      CriticalEffect criticalEffect = criticalEffectModule;
      this.criticalEffectEnabled = criticalEffect != null && criticalEffect.isActiveForPrimarySession();
      if (this.criticalEffectEnabled) {
         this.criticalEffectColor = criticalEffect.getEffectColor();
         this.criticalEffectRadius = criticalEffect.radius.getValue();
         this.criticalEffectDurationTicks = Math.round(criticalEffect.durationTicks.getValue());
         this.criticalEffectBrightness = criticalEffect.brightness.getValue();
      }

      HitParticles hitParticles = hitParticlesModule;
      this.hitParticlesEnabled = hitParticles != null && hitParticles.isActiveForPrimarySession();
      if (this.hitParticlesEnabled) {
         this.hitParticleColor = hitParticles.getEffectColor();
         this.hitParticleSprite = hitParticles.getSpriteIndex();
         this.hitParticleMotion = hitParticles.getMotion();
         this.hitParticleCount = Math.round(hitParticles.count.getValue());
         this.hitParticleLifetimeTicks = Math.round(hitParticles.lifetimeTicks.getValue());
         this.hitParticleSpeed = hitParticles.speed.getValue();
         this.hitParticleGravity = hitParticles.gravity.getValue();
      }

      EntityESP entityEsp = entityEspModule;
      boolean wasEntityEffectEnabled = this.entityEffectEnabled;
      this.entityEffectEnabled = entityEsp != null && entityEsp.isPlayerEffectActive();
      if (wasEntityEffectEnabled && !this.entityEffectEnabled) {
         sg.PlayerPoseEffectRenderer.close();
      }

      if (this.entityEffectEnabled) {
         this.entityEffectColor = entityEsp.getPlayerEffectColor();
         this.entityEffectOpacity = entityEsp.opacity.getValue();
         this.entityEffectThroughWalls = entityEsp.throughWalls.getValue();
         this.entityEffectDashSpeed = entityEsp.dashSpeed.getValue();
      }

      Animations animations = animationsModule;
      boolean wasSmokeEnabled = this.smokeEnabled;
      this.smokeEnabled = animations != null && animations.isSmokeEnabled();
      if (wasSmokeEnabled && !this.smokeEnabled) {
         sg.HandTrailRenderer.disposeTargets();
      }

      if (this.smokeEnabled) {
         this.smokeColor = animations.getSmokeColor();
         this.smokeSpeed = animations.getSmokeSpeed();
         this.smokeBlur = animations.getSmokeBlur();
      }

      this.handChamsEnabled = animations != null && animations.isHandChamsEnabled();
      if (this.handChamsEnabled) {
         this.handChamsMaterial = animations.getHandChamsMaterial();
         this.handChamsColor = animations.getHandChamsColor();
         this.handChamsDensity = animations.getChamsDensity();
         this.handChamsBlur = animations.getChamsBlur();
      }

      AbilityPreview abilityPreview = abilityPreviewModule;
      this.abilityPreviewEnabled = abilityPreview != null && abilityPreview.isActiveForPrimarySession();
      if (this.abilityPreviewEnabled) {
         this.abilityPreviewThroughWalls = abilityPreview.throughWalls.getValue();
         this.abilityPreviewOpacity = abilityPreview.opacity.getValue();
         this.trapPreviewColor = abilityPreview.getEffectColor();
         this.trapPreviewSize = abilityPreview.getTrapSize();
         this.platePreviewEnabled = abilityPreview.platePreview.getValue();
         this.platePreviewColor = abilityPreview.getEffectColor();
         this.disorientPreviewEnabled = abilityPreview.disorientPreview.getValue();
         this.disorientPreviewColor = abilityPreview.getEffectColor();
      }
   }

   public static sg.RenderEffectSettings get() {
      INSTANCE.refresh();
      return INSTANCE;
   }
}

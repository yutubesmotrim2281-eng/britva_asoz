package britva.client.module.impl.render;

import britva.client.bot.BotSessionManager;
import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerJumpEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import sg.JumpRingSystem;
import sg.LazyValue;
import sg.JumpRingColorMode;
import sg.EffectColors;
import sg.JumpRingEasing;

public class JumpRings extends Module {
   public static sg.LazyValue<JumpRings> INSTANCE = sg.LazyValue.of(() -> Module.getModule(JumpRings.class));
   private final SliderSetting lifetimeMillis;
   private final SliderSetting radius;
   private final ModeSetting easingMode;
   private final ModeSetting colorMode;
   private final SliderSetting hue;
   private final SliderSetting darkness;
   private final SliderSetting thickness;
   private final SliderSetting wallBounce;
   private final SliderSetting glowWidth;
   private final SliderSetting glowStrength;
   private final SliderSetting edgeSoftness;
   private final SliderSetting edgeHeat;
   private final SliderSetting edgeMotion;
   private final SliderSetting wallSplash;
   private final MultiSelectSetting extraEffects;
   private static final String MODULE_NAME = "JumpRings";
   private static final String DESCRIPTION = "Кольца прыжка";
   private static final String LIFETIME_LABEL = "Время жизни";
   private static final float DEFAULT_LIFETIME_MILLIS = 1500.0F;
   private static final float MIN_LIFETIME_MILLIS = 300.0F;
   private static final float MAX_LIFETIME_MILLIS = 4000.0F;
   private static final float LIFETIME_STEP_MILLIS = 50.0F;
   private static final String RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_RADIUS = 3.0F;
   private static final float MAX_RADIUS = 12.0F;
   private static final float RADIUS_STEP = 0.5F;
   private static final String EASING_LABEL = "Расхождение";
   private static final String DEFAULT_EASING = "Обычная";
   private static final String NORMAL_EASING_OPTION = "Обычная";
   private static final String ELASTIC_EASING_OPTION = "Эластичная";
   private static final String BACK_EASING_OPTION = "Назад";
   private static final String COLOR_MODE_LABEL = "Цвет";
   private static final String DEFAULT_COLOR_MODE = "Тема";
   private static final String THEME_COLOR_OPTION = "Тема";
   private static final String RAINBOW_COLOR_OPTION = "Радуга";
   private static final String CUSTOM_COLOR_OPTION = "Свой";
   private static final String COLOR_MODE_DESCRIPTION = "Цвет";
   private static final String HUE_LABEL = "Оттенок";
   private static final float DEFAULT_HUE = 195.0F;
   private static final float MAX_HUE = 360.0F;
   private static final String HUE_DESCRIPTION = "Цвет";
   private static final String DARKNESS_LABEL = "Затемнение";
   private static final float DEFAULT_DARKNESS = 0.55F;
   private static final float DARKNESS_STEP = 0.05F;
   private static final String DARKNESS_DESCRIPTION = "Цвет";
   private static final String THICKNESS_LABEL = "Толщина";
   private static final float DEFAULT_THICKNESS = 0.22F;
   private static final float MIN_THICKNESS = 0.02F;
   private static final float THICKNESS_STEP = 0.02F;
   private static final String WALL_BOUNCE_LABEL = "Отскок от стен";
   private static final float DEFAULT_WALL_BOUNCE = 0.4F;
   private static final float WALL_BOUNCE_STEP = 0.05F;
   private static final String GLOW_WIDTH_LABEL = "Ширина свечения";
   private static final float DEFAULT_GLOW_WIDTH = 3.2F;
   private static final float MAX_GLOW_WIDTH = 8.0F;
   private static final float GLOW_WIDTH_STEP = 0.1F;
   private static final String GLOW_WIDTH_DESCRIPTION = "Свечение";
   private static final String GLOW_STRENGTH_LABEL = "Сила свечения";
   private static final float DEFAULT_GLOW_STRENGTH = 0.3F;
   private static final float GLOW_STRENGTH_STEP = 0.05F;
   private static final String GLOW_STRENGTH_DESCRIPTION = "Свечение";
   private static final String EDGE_SOFTNESS_LABEL = "Мягкость края";
   private static final float MAX_EDGE_SOFTNESS = 3.0F;
   private static final float EDGE_SOFTNESS_STEP = 0.1F;
   private static final String EDGE_SOFTNESS_DESCRIPTION = "Свечение";
   private static final String EDGE_HEAT_LABEL = "Раскалённый край";
   private static final float DEFAULT_EDGE_HEAT = 0.6F;
   private static final float EDGE_HEAT_STEP = 0.05F;
   private static final String EDGE_HEAT_DESCRIPTION = "Свечение";
   private static final String EDGE_MOTION_LABEL = "Живой край";
   private static final float DEFAULT_EDGE_MOTION = 0.35F;
   private static final float EDGE_MOTION_STEP = 0.05F;
   private static final String WALL_SPLASH_LABEL = "Всплеск по стенам";
   private static final float WALL_SPLASH_STEP = 0.05F;
   private static final String EXTRA_EFFECTS_LABEL = "Дополнительно";
   private static final String SPARKS_OPTION = "Искры";
   private static final String LANDING_RING_OPTION = "Кольцо при посадке";
   private static final String CLIFF_SPILL_OPTION = "Слив с обрыва";
   private static final String SOFT_EDGES_OPTION = "Мягкие края";
   private static final String FLASH_OPTION = "Вспышка";
   private static final String WALL_ECHO_OPTION = "Эхо от стен";
   private static final String ALIAS_JUMP_RUSSIAN = "прыжок";
   private static final String ALIAS_RING_RUSSIAN = "кольцо";
   private static final String ALIAS_WAVE_RUSSIAN = "волна";
   private static final String ALIAS_JUMP = "jump";
   private static final String ALIAS_CIRCLE_RUSSIAN = "круг";
   private static final String RAINBOW_MODE_KEY = "Радуга";
   private static final String THEME_COLOR_KEY = "Тема";
   private static final String UNIFIED_COLOR_EXCLUSION_KEY = "Радуга";
   private static final String SPARKS_KEY = "Искры";
   private static final String LANDING_RING_KEY = "Кольцо при посадке";
   private static final String CLIFF_SPILL_KEY = "Слив с обрыва";
   private static final String SOFT_EDGES_KEY = "Мягкие края";
   private static final String FLASH_KEY = "Вспышка";
   private static final String WALL_ECHO_KEY = "Эхо от стен";
   private static final String RAINBOW_DARKNESS_EXCLUSION_KEY = "Радуга";
   private static final String CUSTOM_HUE_VISIBILITY_KEY = "Свой";

   public float getWallBounce() {
      return this.wallBounce.getValue();
   }

   public float getGlowWidth() {
      return this.glowWidth.getValue();
   }

   public sg.JumpRingEasing getEasingMode() {
      return sg.JumpRingEasing.fromDisplayName(this.easingMode.getValue());
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      sg.JumpRingSystem.reset();
   }

   public boolean hasWallEcho() {
      return this.extraEffects.isSelected(WALL_ECHO_KEY);
   }

   public boolean hasSoftEdges() {
      return this.extraEffects.isSelected(SOFT_EDGES_KEY);
   }

   public float getEdgeMotion() {
      return this.edgeMotion.getValue();
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (this.isActiveForPrimarySession() && !BotSessionManager.getInstance().isContextSwapped()) {
         sg.JumpRingSystem.tick(mc);
      }
   }

   public float getLifetimeMillis() {
      return this.lifetimeMillis.getValue();
   }

   public float getRadius() {
      return this.radius.getValue();
   }

   private boolean usesUnifiedColor() {
      return sg.EffectColors.useUnifiedColor() && !this.colorMode.isSelected(UNIFIED_COLOR_EXCLUSION_KEY);
   }

   public float getEdgeSoftness() {
      return this.edgeSoftness.getValue();
   }

   public float getDarkness() {
      return this.usesUnifiedColor() ? 0.0F : this.darkness.getValue();
   }

   @Subscribe
   public void onPlayerJump(PlayerJumpEvent event) {
      if (this.isActiveForPrimarySession() && !BotSessionManager.getInstance().isContextSwapped()) {
         sg.JumpRingSystem.onPlayerJump(mc.player);
      }
   }

   public int getColor() {
      return sg.EffectColors.resolveColor(this.colorMode.isSelected(THEME_COLOR_KEY), this.hue.getValue());
   }

   public float getThickness() {
      return this.thickness.getValue();
   }

   public boolean hasLandingRing() {
      return this.extraEffects.isSelected(LANDING_RING_KEY);
   }

   public boolean hasCliffSpill() {
      return this.extraEffects.isSelected(CLIFF_SPILL_KEY);
   }

   public JumpRings() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.lifetimeMillis = new SliderSetting(LIFETIME_LABEL, DEFAULT_LIFETIME_MILLIS, MIN_LIFETIME_MILLIS, MAX_LIFETIME_MILLIS, LIFETIME_STEP_MILLIS);
      this.radius = new SliderSetting(RADIUS_LABEL, DEFAULT_RADIUS, 1.0F, MAX_RADIUS, RADIUS_STEP);
      this.easingMode = new ModeSetting(EASING_LABEL, DEFAULT_EASING, NORMAL_EASING_OPTION, ELASTIC_EASING_OPTION, BACK_EASING_OPTION);
      this.colorMode = new ModeSetting(COLOR_MODE_LABEL, DEFAULT_COLOR_MODE, THEME_COLOR_OPTION, RAINBOW_COLOR_OPTION, CUSTOM_COLOR_OPTION).withDescription(COLOR_MODE_DESCRIPTION);
      this.hue = new SliderSetting(HUE_LABEL, DEFAULT_HUE, 0.0F, MAX_HUE, 1.0F).visibleWhen(() -> this.colorMode.isSelected(CUSTOM_HUE_VISIBILITY_KEY)).withDescription(HUE_DESCRIPTION);
      this.darkness = new SliderSetting(DARKNESS_LABEL, DEFAULT_DARKNESS, 0.0F, 1.0F, DARKNESS_STEP)
         .visibleWhen(() -> !sg.EffectColors.useUnifiedColor() && !this.colorMode.isSelected(RAINBOW_DARKNESS_EXCLUSION_KEY))
         .withDescription(DARKNESS_DESCRIPTION);
      this.thickness = new SliderSetting(THICKNESS_LABEL, DEFAULT_THICKNESS, MIN_THICKNESS, 1.0F, THICKNESS_STEP);
      this.wallBounce = new SliderSetting(WALL_BOUNCE_LABEL, DEFAULT_WALL_BOUNCE, 0.0F, 1.0F, WALL_BOUNCE_STEP);
      this.glowWidth = new SliderSetting(GLOW_WIDTH_LABEL, DEFAULT_GLOW_WIDTH, 1.0F, MAX_GLOW_WIDTH, GLOW_WIDTH_STEP).withDescription(GLOW_WIDTH_DESCRIPTION);
      this.glowStrength = new SliderSetting(GLOW_STRENGTH_LABEL, DEFAULT_GLOW_STRENGTH, 0.0F, 1.0F, GLOW_STRENGTH_STEP).withDescription(GLOW_STRENGTH_DESCRIPTION);
      this.edgeSoftness = new SliderSetting(EDGE_SOFTNESS_LABEL, 1.0F, 0.0F, MAX_EDGE_SOFTNESS, EDGE_SOFTNESS_STEP).withDescription(EDGE_SOFTNESS_DESCRIPTION);
      this.edgeHeat = new SliderSetting(EDGE_HEAT_LABEL, DEFAULT_EDGE_HEAT, 0.0F, 1.0F, EDGE_HEAT_STEP).visibleWhen(() -> !sg.EffectColors.useUnifiedColor()).withDescription(EDGE_HEAT_DESCRIPTION);
      this.edgeMotion = new SliderSetting(EDGE_MOTION_LABEL, DEFAULT_EDGE_MOTION, 0.0F, 1.0F, EDGE_MOTION_STEP);
      this.wallSplash = new SliderSetting(WALL_SPLASH_LABEL, 1.0F, 0.0F, 1.0F, WALL_SPLASH_STEP);
      this.extraEffects = new MultiSelectSetting(EXTRA_EFFECTS_LABEL, SPARKS_OPTION, LANDING_RING_OPTION, CLIFF_SPILL_OPTION, SOFT_EDGES_OPTION, FLASH_OPTION, WALL_ECHO_OPTION);
      this.addSettings(
         this.lifetimeMillis, this.radius, this.easingMode, this.colorMode, this.hue, this.darkness, this.thickness, this.wallBounce, this.glowWidth, this.glowStrength, this.edgeSoftness, this.edgeHeat, this.edgeMotion, this.wallSplash, this.extraEffects
      );
      this.addSearchAliases(ALIAS_JUMP_RUSSIAN, ALIAS_RING_RUSSIAN, ALIAS_WAVE_RUSSIAN, ALIAS_JUMP, ALIAS_CIRCLE_RUSSIAN);
   }

   public float getWallSplash() {
      return this.wallSplash.getValue();
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      sg.JumpRingSystem.reset();
   }

   public boolean hasFlash() {
      return this.extraEffects.isSelected(FLASH_KEY);
   }

   public float getEdgeHeat() {
      return this.usesUnifiedColor() ? 0.0F : this.edgeHeat.getValue();
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      sg.JumpRingSystem.reset();
   }

   public float getGlowStrength() {
      return this.glowStrength.getValue();
   }

   public boolean hasSparks() {
      return this.extraEffects.isSelected(SPARKS_KEY);
   }

   public sg.JumpRingColorMode getColorMode() {
      return this.colorMode.isSelected(RAINBOW_MODE_KEY) ? sg.JumpRingColorMode.RAINBOW : sg.JumpRingColorMode.CUSTOM;
   }
}

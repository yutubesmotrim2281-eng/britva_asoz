package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.AirParticleCameraDirection;
import sg.LazyValue;
import sg.AirParticleEmitter;
import sg.AirParticleSpawnDirection;
import sg.EffectColors;

public class AirParticles extends Module {
   public static sg.LazyValue<AirParticles> INSTANCE = sg.LazyValue.of(() -> Module.getModule(AirParticles.class));
   private final BooleanSetting themeColor;
   private final SliderSetting hue;
   private final SliderSetting secondaryHue;
   private final SliderSetting spawnRate;
   private final SliderSetting maxParticles;
   private final SliderSetting radius;
   private final SliderSetting size;
   private final SliderSetting lifetimeMillis;
   private final SliderSetting speed;
   private final SliderSetting opacity;
   private final BooleanSetting bloom;
   private final BooleanSetting movementOnly;
   private final ModeSetting spawnDirection;
   private final ModeSetting cameraDirection;
   private static final String MODULE_NAME = "AirParticles";
   private static final String DESCRIPTION = "Частицы в воздухе";
   private static final String THEME_COLOR_LABEL = "Цвет темы";
   private static final String THEME_COLOR_DESCRIPTION = "Цвет";
   private static final String HUE_LABEL = "Оттенок";
   private static final float DEFAULT_HUE = 215.0F;
   private static final float MAX_HUE = 360.0F;
   private static final String HUE_DESCRIPTION = "Цвет";
   private static final String SECONDARY_HUE_LABEL = "Второй оттенок";
   private static final float DEFAULT_SECONDARY_HUE = 265.0F;
   private static final float MAX_SECONDARY_HUE = 360.0F;
   private static final String SECONDARY_HUE_DESCRIPTION = "Цвет";
   private static final String SPAWN_RATE_LABEL = "Скорость появления";
   private static final float DEFAULT_SPAWN_RATE = 5.0F;
   private static final float MAX_SPAWN_RATE = 32.0F;
   private static final String MAX_PARTICLES_LABEL = "Максимум в воздухе";
   private static final float DEFAULT_MAX_PARTICLES = 120.0F;
   private static final float MIN_MAX_PARTICLES = 20.0F;
   private static final float MAX_MAX_PARTICLES = 600.0F;
   private static final float MAX_PARTICLES_STEP = 10.0F;
   private static final String RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_RADIUS = 10.0F;
   private static final float MAX_RADIUS = 32.0F;
   private static final String SIZE_LABEL = "Размер";
   private static final float DEFAULT_SIZE = 0.35F;
   private static final float MIN_SIZE = 0.05F;
   private static final float MAX_SIZE = 1.5F;
   private static final float SIZE_STEP = 0.05F;
   private static final String LIFETIME_LABEL = "Время жизни";
   private static final float DEFAULT_LIFETIME_MILLIS = 2200.0F;
   private static final float MIN_LIFETIME_MILLIS = 400.0F;
   private static final float MAX_LIFETIME_MILLIS = 8000.0F;
   private static final float LIFETIME_STEP_MILLIS = 100.0F;
   private static final String SPEED_LABEL = "Скорость";
   private static final float DEFAULT_SPEED = 0.45F;
   private static final float MIN_SPEED = 0.05F;
   private static final float MAX_SPEED = 4.0F;
   private static final float SPEED_STEP = 0.05F;
   private static final String OPACITY_LABEL = "Прозрачность";
   private static final float MIN_OPACITY = 0.05F;
   private static final float OPACITY_STEP = 0.05F;
   private static final String BLOOM_LABEL = "Свечение";
   private static final String MOVEMENT_ONLY_LABEL = "Только в движении";
   private static final String SPAWN_DIRECTION_LABEL = "Откуда";
   private static final String DEFAULT_SPAWN_DIRECTION = "Случайно";
   private static final String UP_DIRECTION = "Вверх";
   private static final String DOWN_DIRECTION = "Вниз";
   private static final String RANDOM_DIRECTION = "Случайно";
   private static final String CAMERA_DIRECTION_OPTION = "По камере";
   private static final String CAMERA_DIRECTION_LABEL = "Куда сносит";
   private static final String DEFAULT_CAMERA_DIRECTION = "К игроку";
   private static final String TOWARD_PLAYER_DIRECTION = "К игроку";
   private static final String AWAY_FROM_PLAYER_DIRECTION = "От игрока";
   private static final String LEFT_DIRECTION = "Влево";
   private static final String RIGHT_DIRECTION = "Вправо";
   private static final String ORBIT_DIRECTION = "По кругу";
   private static final String ALIAS_PARTICLES_RUSSIAN = "частицы";
   private static final String ALIAS_DUST = "пыль";
   private static final String ALIAS_SNOW = "снег";
   private static final String ALIAS_AIR = "воздух";
   private static final String ALIAS_PARTICLES = "particles";
   private static final String CAMERA_VISIBILITY_DIRECTION = "По камере";

   public boolean isMovementOnly() {
      return this.movementOnly.getValue();
   }

   public int getLifetimeMillis() {
      return Math.round(this.lifetimeMillis.getValue());
   }

   public float getSize() {
      return this.size.getValue();
   }

   public sg.AirParticleCameraDirection getCameraDirection() {
      return sg.AirParticleCameraDirection.fromDisplayName(this.cameraDirection.getValue());
   }

   public int getColor() {
      return sg.EffectColors.resolveColor(this.themeColor.getValue(), this.hue.getValue());
   }

   public float getSpeed() {
      return this.speed.getValue();
   }

   public AirParticles() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.themeColor = new BooleanSetting(THEME_COLOR_LABEL, true).withDescription(THEME_COLOR_DESCRIPTION);
      this.hue = new SliderSetting(HUE_LABEL, DEFAULT_HUE, 0.0F, MAX_HUE, 1.0F)
         .visibleWhen(() -> !this.themeColor.getValue())
         .withDescription(HUE_DESCRIPTION);
      this.secondaryHue = new SliderSetting(SECONDARY_HUE_LABEL, DEFAULT_SECONDARY_HUE, 0.0F, MAX_SECONDARY_HUE, 1.0F)
         .visibleWhen(() -> !this.themeColor.getValue())
         .withDescription(SECONDARY_HUE_DESCRIPTION);
      this.spawnRate = new SliderSetting(SPAWN_RATE_LABEL, DEFAULT_SPAWN_RATE, 1.0F, MAX_SPAWN_RATE, 1.0F);
      this.maxParticles = new SliderSetting(MAX_PARTICLES_LABEL, DEFAULT_MAX_PARTICLES, MIN_MAX_PARTICLES, MAX_MAX_PARTICLES, MAX_PARTICLES_STEP);
      this.radius = new SliderSetting(RADIUS_LABEL, DEFAULT_RADIUS, 2.0F, MAX_RADIUS, 1.0F);
      this.size = new SliderSetting(SIZE_LABEL, DEFAULT_SIZE, MIN_SIZE, MAX_SIZE, SIZE_STEP);
      this.lifetimeMillis = new SliderSetting(LIFETIME_LABEL, DEFAULT_LIFETIME_MILLIS, MIN_LIFETIME_MILLIS, MAX_LIFETIME_MILLIS, LIFETIME_STEP_MILLIS);
      this.speed = new SliderSetting(SPEED_LABEL, DEFAULT_SPEED, MIN_SPEED, MAX_SPEED, SPEED_STEP);
      this.opacity = new SliderSetting(OPACITY_LABEL, 1.0F, MIN_OPACITY, 1.0F, OPACITY_STEP);
      this.bloom = new BooleanSetting(BLOOM_LABEL, false);
      this.movementOnly = new BooleanSetting(MOVEMENT_ONLY_LABEL, false);
      this.spawnDirection = new ModeSetting(SPAWN_DIRECTION_LABEL, DEFAULT_SPAWN_DIRECTION, UP_DIRECTION, DOWN_DIRECTION, RANDOM_DIRECTION, CAMERA_DIRECTION_OPTION);
      this.cameraDirection = new ModeSetting(CAMERA_DIRECTION_LABEL, DEFAULT_CAMERA_DIRECTION, TOWARD_PLAYER_DIRECTION, AWAY_FROM_PLAYER_DIRECTION, LEFT_DIRECTION, RIGHT_DIRECTION, ORBIT_DIRECTION).visibleWhen(() -> this.spawnDirection.isSelected(CAMERA_VISIBILITY_DIRECTION));
      this.addSettings(
         this.themeColor, this.hue, this.secondaryHue, this.spawnRate, this.maxParticles, this.radius, this.size, this.lifetimeMillis, this.speed, this.opacity, this.bloom, this.movementOnly, this.spawnDirection, this.cameraDirection
      );
      this.addSearchAliases(ALIAS_PARTICLES_RUSSIAN, ALIAS_DUST, ALIAS_SNOW, ALIAS_AIR, ALIAS_PARTICLES);
   }

   public boolean hasBloom() {
      return this.bloom.getValue();
   }

   public int getMaxParticles() {
      return Math.round(this.maxParticles.getValue());
   }

   public float getRadius() {
      return this.radius.getValue();
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      sg.AirParticleEmitter.clear();
   }

   public sg.AirParticleSpawnDirection getSpawnDirection() {
      return sg.AirParticleSpawnDirection.fromDisplayName(this.spawnDirection.getValue());
   }

   public float getOpacity() {
      return this.opacity.getValue();
   }

   public int getSecondaryColor() {
      return sg.EffectColors.resolveColor(this.themeColor.getValue(), this.secondaryHue.getValue());
   }

   public int getSpawnRate() {
      return Math.round(this.spawnRate.getValue());
   }
}

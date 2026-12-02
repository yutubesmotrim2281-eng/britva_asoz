package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.SliderSetting;
import sg.SparkTrailState;
import sg.LazyValue;
import sg.EffectColors;

public class SparkTrails extends Module {
   public static sg.LazyValue<SparkTrails> INSTANCE = sg.LazyValue.of(() -> Module.getModule(SparkTrails.class));
   private final BooleanSetting themeColor;
   private final SliderSetting headHue;
   private final SliderSetting tailHue;
   private final SliderSetting lifetime;
   private final SliderSetting density;
   private final SliderSetting size;
   private final SliderSetting spawnSize;
   private final SliderSetting opacity;
   private final BooleanSetting glow;
   private final BooleanSetting firstPerson;
   private static final String MODULE_NAME = "SparkTrails";
   private static final String DESCRIPTION = "Искры за спиной";
   private static final String THEME_COLOR_LABEL = "Цвет темы";
   private static final String THEME_COLOR_DESCRIPTION = "Цвет";
   private static final String HEAD_HUE_LABEL = "Оттенок";
   private static final float DEFAULT_HEAD_HUE = 215.0F;
   private static final float MAX_HEAD_HUE = 360.0F;
   private static final String HEAD_HUE_DESCRIPTION = "Цвет";
   private static final String TAIL_HUE_LABEL = "Оттенок хвоста";
   private static final float DEFAULT_TAIL_HUE = 265.0F;
   private static final float MAX_TAIL_HUE = 360.0F;
   private static final String TAIL_HUE_DESCRIPTION = "Цвет";
   private static final String LIFETIME_LABEL = "Время жизни";
   private static final float MIN_LIFETIME = 0.2F;
   private static final float MAX_LIFETIME = 4.0F;
   private static final float LIFETIME_STEP = 0.1F;
   private static final String DENSITY_LABEL = "Плотность";
   private static final float DEFAULT_DENSITY = 4.0F;
   private static final float MAX_DENSITY = 16.0F;
   private static final String SIZE_LABEL = "Размер";
   private static final float DEFAULT_SIZE = 0.4F;
   private static final float MIN_SIZE = 0.05F;
   private static final float MAX_SIZE = 1.5F;
   private static final float SIZE_STEP = 0.05F;
   private static final String SPAWN_SIZE_LABEL = "Размер при появлении";
   private static final float DEFAULT_SPAWN_SIZE = 0.25F;
   private static final float MIN_SPAWN_SIZE = 0.01F;
   private static final float SPAWN_SIZE_STEP = 0.01F;
   private static final String OPACITY_LABEL = "Прозрачность";
   private static final float MIN_OPACITY = 0.05F;
   private static final float OPACITY_STEP = 0.05F;
   private static final String GLOW_LABEL = "Свечение";
   private static final String FIRST_PERSON_LABEL = "От первого лица";
   private static final String ALIAS_TRACE = "след";
   private static final String ALIAS_SPARKS = "искры";
   private static final String ALIAS_TRAIL = "trail";
   private static final String ALIAS_PARTICLES = "частицы";
   private static final String ALIAS_TAIL = "хвост";

   public int headColor() {
      return sg.EffectColors.resolveColor(this.themeColor.getValue(), this.headHue.getValue());
   }

   public float opacity() {
      return this.opacity.getValue();
   }

   public float lifetime() {
      return this.lifetime.getValue();
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      sg.SparkTrailState.clear();
   }

   public SparkTrails() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.themeColor = new BooleanSetting(THEME_COLOR_LABEL, true).withDescription(THEME_COLOR_DESCRIPTION);
      this.headHue = new SliderSetting(HEAD_HUE_LABEL, DEFAULT_HEAD_HUE, 0.0F, MAX_HEAD_HUE, 1.0F).visibleWhen(() -> !this.themeColor.getValue()).withDescription(HEAD_HUE_DESCRIPTION);
      this.tailHue = new SliderSetting(TAIL_HUE_LABEL, DEFAULT_TAIL_HUE, 0.0F, MAX_TAIL_HUE, 1.0F).visibleWhen(() -> !this.themeColor.getValue()).withDescription(TAIL_HUE_DESCRIPTION);
      this.lifetime = new SliderSetting(LIFETIME_LABEL, 1.0F, MIN_LIFETIME, MAX_LIFETIME, LIFETIME_STEP);
      this.density = new SliderSetting(DENSITY_LABEL, DEFAULT_DENSITY, 1.0F, MAX_DENSITY, 1.0F);
      this.size = new SliderSetting(SIZE_LABEL, DEFAULT_SIZE, MIN_SIZE, MAX_SIZE, SIZE_STEP);
      this.spawnSize = new SliderSetting(SPAWN_SIZE_LABEL, DEFAULT_SPAWN_SIZE, MIN_SPAWN_SIZE, 1.0F, SPAWN_SIZE_STEP);
      this.opacity = new SliderSetting(OPACITY_LABEL, 1.0F, MIN_OPACITY, 1.0F, OPACITY_STEP);
      this.glow = new BooleanSetting(GLOW_LABEL, false);
      this.firstPerson = new BooleanSetting(FIRST_PERSON_LABEL, true);
      this.addSettings(this.themeColor, this.headHue, this.tailHue, this.lifetime, this.density, this.size, this.spawnSize, this.opacity, this.glow, this.firstPerson);
      this.addSearchAliases(ALIAS_TRACE, ALIAS_SPARKS, ALIAS_TRAIL, ALIAS_PARTICLES, ALIAS_TAIL);
   }

   public boolean renderFirstPerson() {
      return this.firstPerson.getValue();
   }

   public boolean glowEnabled() {
      return this.glow.getValue();
   }

   public float spawnSize() {
      return this.spawnSize.getValue();
   }

   public int density() {
      return Math.round(this.density.getValue());
   }

   public int tailColor() {
      return sg.EffectColors.resolveColor(this.themeColor.getValue(), this.tailHue.getValue());
   }

   public float size() {
      return this.size.getValue();
   }
}

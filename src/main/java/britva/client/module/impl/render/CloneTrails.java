package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.SkinTrailWorldRenderer;
import sg.LazyValue;
import sg.CloneTrailWorldRenderer;

public class CloneTrails extends Module {
   public static sg.LazyValue<CloneTrails> INSTANCE = sg.LazyValue.of(() -> Module.getModule(CloneTrails.class));
   private static final String GLASS_LIGHT_MODE = "Стекло + свет";
   private static final String LIGHT_MODE = "Свет";
   private static final String PIECES_MODE = "Кусочки";
   private final ModeSetting mode;
   private final SliderSetting cloneDistance;
   private final SliderSetting breakDelay;
   private final SliderSetting silhouetteDistance;
   private final SliderSetting silhouetteFade;
   private final SliderSetting bloomStrength;
   private final ModeSetting sourceRegion;
   private final SliderSetting density;
   private final SliderSetting idleEmission;
   private final SliderSetting pieceSize;
   private final SliderSetting sandSubdivision;
   private final SliderSetting fallSpeed;
   private final SliderSetting sandLifetime;
   private final SliderSetting spread;
   private final BooleanSetting themeSand;
   private final BooleanSetting firstPerson;
   private static final String MODULE_NAME = "CloneTrails";
   private static final String DESCRIPTION = "Клоны за спиной: стекло и свет";
   private static final String MODE_LABEL = "Режим";
   private static final String DEFAULT_MODE = "Стекло + свет";
   private static final String GLASS_LIGHT_OPTION = "Стекло + свет";
   private static final String LIGHT_OPTION = "Свет";
   private static final String PIECES_OPTION = "Кусочки";
   private static final String CLONE_DISTANCE_LABEL = "Клон каждые, блоков";
   private static final float DEFAULT_CLONE_DISTANCE = 1.8F;
   private static final float MIN_CLONE_DISTANCE = 0.5F;
   private static final float MAX_CLONE_DISTANCE = 6.0F;
   private static final float CLONE_DISTANCE_STEP = 0.1F;
   private static final String BREAK_DELAY_LABEL = "Бьётся через, с";
   private static final float DEFAULT_BREAK_DELAY = 0.26F;
   private static final float MIN_BREAK_DELAY = 0.1F;
   private static final float BREAK_DELAY_STEP = 0.02F;
   private static final String SILHOUETTE_DISTANCE_LABEL = "Силуэт каждые, блоков";
   private static final float DEFAULT_SILHOUETTE_DISTANCE = 0.5F;
   private static final float MIN_SILHOUETTE_DISTANCE = 0.2F;
   private static final float SILHOUETTE_DISTANCE_STEP = 0.05F;
   private static final String SILHOUETTE_FADE_LABEL = "Силуэт гаснет за, с";
   private static final float DEFAULT_SILHOUETTE_FADE = 0.6F;
   private static final float MIN_SILHOUETTE_FADE = 0.2F;
   private static final float SILHOUETTE_FADE_STEP = 0.05F;
   private static final String BLOOM_STRENGTH_LABEL = "Сила свечения";
   private static final float MIN_BLOOM_STRENGTH = 0.2F;
   private static final float BLOOM_STRENGTH_STEP = 0.05F;
   private static final String SOURCE_REGION_LABEL = "Откуда";
   private static final String DEFAULT_SOURCE_REGION = "Спина";
   private static final String BACK_OPTION = "Спина";
   private static final String BACK_HEAD_OPTION = "Спина и голова";
   private static final String ENTIRE_BACK_OPTION = "Вся спина";
   private static final String DENSITY_LABEL = "Плотность";
   private static final float DEFAULT_DENSITY = 16.0F;
   private static final float MAX_DENSITY = 40.0F;
   private static final String IDLE_EMISSION_LABEL = "Сыпаться стоя";
   private static final float DEFAULT_IDLE_EMISSION = 4.0F;
   private static final float MAX_IDLE_EMISSION = 30.0F;
   private static final String PIECE_SIZE_LABEL = "Размер кусочков";
   private static final float MAX_PIECE_SIZE = 3.0F;
   private static final String SAND_SUBDIVISION_LABEL = "Мелкость песка";
   private static final float DEFAULT_SAND_SUBDIVISION = 4.0F;
   private static final float MAX_SAND_SUBDIVISION = 6.0F;
   private static final String FALL_SPEED_LABEL = "Падение";
   private static final float DEFAULT_FALL_SPEED = 0.45F;
   private static final float MIN_FALL_SPEED = 0.15F;
   private static final float MAX_FALL_SPEED = 1.5F;
   private static final float FALL_SPEED_STEP = 0.05F;
   private static final String SAND_LIFETIME_LABEL = "Время песка";
   private static final float MIN_SAND_LIFETIME = 0.3F;
   private static final float MAX_SAND_LIFETIME = 3.0F;
   private static final float SAND_LIFETIME_STEP = 0.1F;
   private static final String SPREAD_LABEL = "Разлёт";
   private static final float SPREAD_STEP = 0.1F;
   private static final String THEME_SAND_LABEL = "Песок цветом темы";
   private static final String FIRST_PERSON_LABEL = "От первого лица";
   private static final String ALIAS_TRAIL_RUSSIAN = "след";
   private static final String ALIAS_CLONE_RUSSIAN = "клон";
   private static final String ALIAS_GLASS = "стекло";
   private static final String ALIAS_LIGHT = "свет";
   private static final String ALIAS_SILHOUETTE = "силуэт";
   private static final String ALIAS_PIECES = "кусочки";
   private static final String ALIAS_SAND = "песок";
   private static final String ALIAS_TRAIL = "trail";
   private static final String ALIAS_CLONE = "clone";
   private static final String ALIAS_ECHO = "эхо";
   private static final String PIECES_TEST_MODE = "Кусочки";
   private static final String GLASS_LIGHT_TEST_MODE = "Стекло + свет";
   private static final String ENTIRE_BACK_TEST_MODE = "Вся спина";
   private static final String BACK_HEAD_TEST_MODE = "Спина и голова";
   private static final String THEME_SAND_VISIBLE_MODE = "Кусочки";
   private static final String SPREAD_VISIBLE_MODE = "Кусочки";
   private static final String SAND_LIFETIME_VISIBLE_MODE = "Кусочки";
   private static final String FALL_SPEED_VISIBLE_MODE = "Кусочки";
   private static final String SAND_SUBDIVISION_VISIBLE_MODE = "Кусочки";
   private static final String PIECE_SIZE_VISIBLE_MODE = "Кусочки";
   private static final String IDLE_EMISSION_VISIBLE_MODE = "Кусочки";
   private static final String DENSITY_VISIBLE_MODE = "Кусочки";
   private static final String SOURCE_REGION_VISIBLE_MODE = "Кусочки";
   private static final String BLOOM_HIDDEN_MODE = "Кусочки";
   private static final String SILHOUETTE_FADE_HIDDEN_MODE = "Кусочки";
   private static final String SILHOUETTE_DISTANCE_HIDDEN_MODE = "Кусочки";
   private static final String BREAK_DELAY_VISIBLE_MODE = "Стекло + свет";
   private static final String CLONE_DISTANCE_VISIBLE_MODE = "Стекло + свет";

   public float getBreakDelay() {
      return this.breakDelay.getValue();
   }

   public float getSilhouetteFade() {
      return this.silhouetteFade.getValue();
   }

   public boolean isFirstPersonEnabled() {
      return this.firstPerson.getValue();
   }

   public float getSpread() {
      return this.spread.getValue();
   }

   public boolean isGlassLightMode() {
      return this.mode.isSelected(GLASS_LIGHT_TEST_MODE);
   }

   public float getFallSpeed() {
      return this.fallSpeed.getValue();
   }

   public float getDensity() {
      return this.density.getValue();
   }

   public CloneTrails() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.mode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, GLASS_LIGHT_OPTION, LIGHT_OPTION, PIECES_OPTION);
      this.cloneDistance = new SliderSetting(CLONE_DISTANCE_LABEL, DEFAULT_CLONE_DISTANCE, MIN_CLONE_DISTANCE, MAX_CLONE_DISTANCE, CLONE_DISTANCE_STEP).visibleWhen(() -> this.mode.isSelected(CLONE_DISTANCE_VISIBLE_MODE));
      this.breakDelay = new SliderSetting(BREAK_DELAY_LABEL, DEFAULT_BREAK_DELAY, MIN_BREAK_DELAY, 1.0F, BREAK_DELAY_STEP).visibleWhen(() -> this.mode.isSelected(BREAK_DELAY_VISIBLE_MODE));
      this.silhouetteDistance = new SliderSetting(SILHOUETTE_DISTANCE_LABEL, DEFAULT_SILHOUETTE_DISTANCE, MIN_SILHOUETTE_DISTANCE, 2.0F, SILHOUETTE_DISTANCE_STEP).visibleWhen(() -> !this.mode.isSelected(SILHOUETTE_DISTANCE_HIDDEN_MODE));
      this.silhouetteFade = new SliderSetting(SILHOUETTE_FADE_LABEL, DEFAULT_SILHOUETTE_FADE, MIN_SILHOUETTE_FADE, 2.0F, SILHOUETTE_FADE_STEP).visibleWhen(() -> !this.mode.isSelected(SILHOUETTE_FADE_HIDDEN_MODE));
      this.bloomStrength = new SliderSetting(BLOOM_STRENGTH_LABEL, 1.0F, MIN_BLOOM_STRENGTH, 2.0F, BLOOM_STRENGTH_STEP).visibleWhen(() -> !this.mode.isSelected(BLOOM_HIDDEN_MODE));
      this.sourceRegion = new ModeSetting(SOURCE_REGION_LABEL, DEFAULT_SOURCE_REGION, BACK_OPTION, BACK_HEAD_OPTION, ENTIRE_BACK_OPTION).visibleWhen(() -> this.mode.isSelected(SOURCE_REGION_VISIBLE_MODE));
      this.density = new SliderSetting(DENSITY_LABEL, DEFAULT_DENSITY, 2.0F, MAX_DENSITY, 1.0F).visibleWhen(() -> this.mode.isSelected(DENSITY_VISIBLE_MODE));
      this.idleEmission = new SliderSetting(IDLE_EMISSION_LABEL, DEFAULT_IDLE_EMISSION, 0.0F, MAX_IDLE_EMISSION, 1.0F).visibleWhen(() -> this.mode.isSelected(IDLE_EMISSION_VISIBLE_MODE));
      this.pieceSize = new SliderSetting(PIECE_SIZE_LABEL, 1.0F, 1.0F, MAX_PIECE_SIZE, 1.0F).visibleWhen(() -> this.mode.isSelected(PIECE_SIZE_VISIBLE_MODE));
      this.sandSubdivision = new SliderSetting(SAND_SUBDIVISION_LABEL, DEFAULT_SAND_SUBDIVISION, 2.0F, MAX_SAND_SUBDIVISION, 1.0F).visibleWhen(() -> this.mode.isSelected(SAND_SUBDIVISION_VISIBLE_MODE));
      this.fallSpeed = new SliderSetting(FALL_SPEED_LABEL, DEFAULT_FALL_SPEED, MIN_FALL_SPEED, MAX_FALL_SPEED, FALL_SPEED_STEP).visibleWhen(() -> this.mode.isSelected(FALL_SPEED_VISIBLE_MODE));
      this.sandLifetime = new SliderSetting(SAND_LIFETIME_LABEL, 1.0F, MIN_SAND_LIFETIME, MAX_SAND_LIFETIME, SAND_LIFETIME_STEP).visibleWhen(() -> this.mode.isSelected(SAND_LIFETIME_VISIBLE_MODE));
      this.spread = new SliderSetting(SPREAD_LABEL, 1.0F, 0.0F, 2.0F, SPREAD_STEP).visibleWhen(() -> this.mode.isSelected(SPREAD_VISIBLE_MODE));
      this.themeSand = new BooleanSetting(THEME_SAND_LABEL, false).visibleWhen(() -> this.mode.isSelected(THEME_SAND_VISIBLE_MODE));
      this.firstPerson = new BooleanSetting(FIRST_PERSON_LABEL, true);
      this.addSettings(
         this.mode, this.cloneDistance, this.breakDelay, this.silhouetteDistance, this.silhouetteFade, this.bloomStrength, this.sourceRegion, this.density, this.idleEmission, this.pieceSize, this.sandSubdivision, this.fallSpeed, this.sandLifetime, this.spread, this.themeSand, this.firstPerson
      );
      this.addSearchAliases(ALIAS_TRAIL_RUSSIAN, ALIAS_CLONE_RUSSIAN, ALIAS_GLASS, ALIAS_LIGHT, ALIAS_SILHOUETTE, ALIAS_PIECES, ALIAS_SAND, ALIAS_TRAIL, ALIAS_CLONE, ALIAS_ECHO);
   }

   public int getSourceRegionMask() {
      if (this.sourceRegion.isSelected(ENTIRE_BACK_TEST_MODE)) {
         return 15;
      } else {
         return this.sourceRegion.isSelected(BACK_HEAD_TEST_MODE) ? 3 : 2;
      }
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      sg.SkinTrailWorldRenderer.reset();
      sg.CloneTrailWorldRenderer.reset();
   }

   public int getSandSubdivision() {
      return Math.round(this.sandSubdivision.getValue());
   }

   public float getIdleEmission() {
      return this.idleEmission.getValue();
   }

   public int getPieceSize() {
      return Math.round(this.pieceSize.getValue());
   }

   public float getCloneDistance() {
      return this.cloneDistance.getValue();
   }

   public float getBloomStrength() {
      return this.bloomStrength.getValue();
   }

   public boolean isPiecesMode() {
      return this.mode.isSelected(PIECES_TEST_MODE);
   }

   public float getSandLifetime() {
      return this.sandLifetime.getValue();
   }

   public boolean isThemeSandEnabled() {
      return this.themeSand.getValue();
   }

   public float getSilhouetteDistance() {
      return this.silhouetteDistance.getValue();
   }
}

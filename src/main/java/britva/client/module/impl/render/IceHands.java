package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.IceHandSceneTextures;
import sg.IceHandRenderCoordinator;
import sg.LazyValue;
import sg.EffectColors;

public class IceHands extends Module {
   public static sg.LazyValue<IceHands> INSTANCE = sg.LazyValue.of(() -> Module.getModule(IceHands.class));
   private final ModeSetting image;
   private final SliderSetting imageZoom;
   private final SliderSetting imageOffsetX;
   private final SliderSetting imageOffsetY;
   private final SliderSetting density;
   private final SliderSetting depth;
   private final SliderSetting distortion;
   private final SliderSetting distortionMultiplier;
   private final SliderSetting throughHand;
   private final SliderSetting blueTint;
   private final SliderSetting textureShadow;
   private final SliderSetting topLight;
   private final SliderSetting edge;
   private final SliderSetting rim;
   private final SliderSetting highlight;
   private final SliderSetting facets;
   private final SliderSetting chromaticAberration;
   private final SliderSetting frost;
   private final SliderSetting lightStripe;
   private final SliderSetting cells;
   private final SliderSetting bend;
   private final SliderSetting thickness;
   private final BooleanSetting themeColor;
   private final SliderSetting hue;
   private static final String MODULE_NAME = "IceHands";
   private static final String MODULE_DESCRIPTION = "Ледяные руки";
   private static final String IMAGE_LABEL = "Картинка";
   private static final String DEFAULT_IMAGE = "Долина";
   private static final String IMAGE_DESCRIPTION = "Картинка";
   private static final String IMAGE_ZOOM_LABEL = "Приближение";
   private static final float MIN_IMAGE_ZOOM = 0.2F;
   private static final float MAX_IMAGE_ZOOM = 4.0F;
   private static final float IMAGE_ZOOM_STEP = 0.05F;
   private static final String IMAGE_ZOOM_DESCRIPTION = "Картинка";
   private static final String IMAGE_OFFSET_X_LABEL = "Сдвиг X";
   private static final float MIN_IMAGE_OFFSET_X = -1.0F;
   private static final float IMAGE_OFFSET_X_STEP = 0.02F;
   private static final String IMAGE_OFFSET_X_DESCRIPTION = "Картинка";
   private static final String IMAGE_OFFSET_Y_LABEL = "Сдвиг Y";
   private static final float MIN_IMAGE_OFFSET_Y = -1.0F;
   private static final float IMAGE_OFFSET_Y_STEP = 0.02F;
   private static final String IMAGE_OFFSET_Y_DESCRIPTION = "Картинка";
   private static final String DENSITY_LABEL = "Плотность";
   private static final float MIN_DENSITY = 0.05F;
   private static final float DENSITY_STEP = 0.05F;
   private static final String DENSITY_DESCRIPTION = "Лёд";
   private static final String DEPTH_LABEL = "Глубина";
   private static final float DEPTH_STEP = 0.05F;
   private static final String DEPTH_DESCRIPTION = "Лёд";
   private static final String DISTORTION_LABEL = "Искажение";
   private static final float MAX_DISTORTION = 4.0F;
   private static final float DISTORTION_STEP = 0.1F;
   private static final String DISTORTION_DESCRIPTION = "Лёд";
   private static final String DISTORTION_MULTIPLIER_LABEL = "Множитель искажения";
   private static final float MIN_DISTORTION_MULTIPLIER = 0.1F;
   private static final float MAX_DISTORTION_MULTIPLIER = 4.0F;
   private static final float DISTORTION_MULTIPLIER_STEP = 0.1F;
   private static final String DISTORTION_MULTIPLIER_DESCRIPTION = "Лёд";
   private static final String THROUGH_HAND_LABEL = "Сквозь руку";
   private static final float THROUGH_HAND_STEP = 0.05F;
   private static final String THROUGH_HAND_DESCRIPTION = "Лёд";
   private static final String BLUE_TINT_LABEL = "Синева";
   private static final float BLUE_TINT_STEP = 0.05F;
   private static final String BLUE_TINT_DESCRIPTION = "Лёд";
   private static final String TEXTURE_SHADOW_LABEL = "Тень по текстуре";
   private static final float TEXTURE_SHADOW_STEP = 0.05F;
   private static final String TEXTURE_SHADOW_DESCRIPTION = "Свет";
   private static final String TOP_LIGHT_LABEL = "Свет сверху";
   private static final float DEFAULT_TOP_LIGHT = 0.55F;
   private static final float TOP_LIGHT_STEP = 0.05F;
   private static final String TOP_LIGHT_DESCRIPTION = "Свет";
   private static final String EDGE_LABEL = "Кромка";
   private static final float DEFAULT_EDGE = 0.35F;
   private static final float EDGE_STEP = 0.05F;
   private static final String EDGE_DESCRIPTION = "Свет";
   private static final String RIM_LABEL = "Ободок";
   private static final float RIM_STEP = 0.05F;
   private static final String RIM_DESCRIPTION = "Свет";
   private static final String HIGHLIGHT_LABEL = "Блик";
   private static final float HIGHLIGHT_STEP = 0.05F;
   private static final String HIGHLIGHT_DESCRIPTION = "Свет";
   private static final String FACETS_LABEL = "Грани";
   private static final float DEFAULT_FACETS = 0.7F;
   private static final float MAX_FACETS = 3.0F;
   private static final float FACETS_STEP = 0.05F;
   private static final String FACETS_DESCRIPTION = "Стекло";
   private static final String CHROMATIC_ABERRATION_LABEL = "Хроматика";
   private static final float DEFAULT_CHROMATIC_ABERRATION = 0.35F;
   private static final float CHROMATIC_ABERRATION_STEP = 0.05F;
   private static final String CHROMATIC_ABERRATION_DESCRIPTION = "Стекло";
   private static final String FROST_LABEL = "Иней";
   private static final float DEFAULT_FROST = 0.45F;
   private static final float FROST_STEP = 0.05F;
   private static final String FROST_DESCRIPTION = "Стекло";
   private static final String LIGHT_STRIPE_LABEL = "Полоса света";
   private static final float DEFAULT_LIGHT_STRIPE = 0.5F;
   private static final float LIGHT_STRIPE_STEP = 0.05F;
   private static final String LIGHT_STRIPE_DESCRIPTION = "Стекло";
   private static final String CELLS_LABEL = "Ячейки";
   private static final float DEFAULT_CELLS = 7.0F;
   private static final float MIN_CELLS = 0.5F;
   private static final float MAX_CELLS = 40.0F;
   private static final float CELLS_STEP = 0.5F;
   private static final String CELLS_DESCRIPTION = "Кристалл";
   private static final String BEND_LABEL = "Изгиб";
   private static final float DEFAULT_BEND = 0.7F;
   private static final float BEND_STEP = 0.05F;
   private static final String BEND_DESCRIPTION = "Кристалл";
   private static final String THICKNESS_LABEL = "Толщина";
   private static final float DEFAULT_THICKNESS = 0.05F;
   private static final float MAX_THICKNESS = 0.5F;
   private static final float THICKNESS_STEP = 0.01F;
   private static final String THICKNESS_DESCRIPTION = "Кристалл";
   private static final String THEME_COLOR_LABEL = "Цвет темы";
   private static final String THEME_COLOR_DESCRIPTION = "Цвет";
   private static final String HUE_LABEL = "Оттенок";
   private static final float DEFAULT_HUE = 215.0F;
   private static final float MAX_HUE = 360.0F;
   private static final String HUE_DESCRIPTION = "Цвет";
   private static final String ICE_SEARCH_ALIAS = "лёд";
   private static final String HANDS_SEARCH_ALIAS = "руки";
   private static final String GLASS_SEARCH_ALIAS = "стекло";
   private static final String IMAGE_SEARCH_ALIAS = "картинка";
   private static final String ENGLISH_ICE_SEARCH_ALIAS = "ice";
   private static final float MIN_VISIBLE_DISTORTION = 0.001F;

   public float getThroughHand() {
      return this.throughHand.getValue();
   }

   public float getRim() {
      return this.rim.getValue();
   }

   public float getDistortionMultiplier() {
      return this.distortionMultiplier.getValue();
   }

   public float getTextureShadow() {
      return this.textureShadow.getValue();
   }

   public float getFrost() {
      return this.frost.getValue();
   }

   public float getChromaticAberration() {
      return this.chromaticAberration.getValue();
   }

   public float getFacets() {
      return this.facets.getValue();
   }

   public float getImageOffsetX() {
      return this.imageOffsetX.getValue();
   }

   public float getImageOffsetY() {
      return this.imageOffsetY.getValue();
   }

   public float getTopLight() {
      return this.topLight.getValue();
   }

   public float getDistortion() {
      return this.distortion.getValue();
   }

   public float getBend() {
      return this.bend.getValue();
   }

   public float getDensity() {
      return this.density.getValue();
   }

   public IceHands() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.image = new ModeSetting(IMAGE_LABEL, DEFAULT_IMAGE, sg.IceHandSceneTextures.getSceneNames()).withDescription(IMAGE_DESCRIPTION);
      this.imageZoom = new SliderSetting(IMAGE_ZOOM_LABEL, 1.0F, MIN_IMAGE_ZOOM, MAX_IMAGE_ZOOM, IMAGE_ZOOM_STEP).withDescription(IMAGE_ZOOM_DESCRIPTION);
      this.imageOffsetX = new SliderSetting(IMAGE_OFFSET_X_LABEL, 0.0F, MIN_IMAGE_OFFSET_X, 1.0F, IMAGE_OFFSET_X_STEP).withDescription(IMAGE_OFFSET_X_DESCRIPTION);
      this.imageOffsetY = new SliderSetting(IMAGE_OFFSET_Y_LABEL, 0.0F, MIN_IMAGE_OFFSET_Y, 1.0F, IMAGE_OFFSET_Y_STEP).withDescription(IMAGE_OFFSET_Y_DESCRIPTION);
      this.density = new SliderSetting(DENSITY_LABEL, 1.0F, MIN_DENSITY, 1.0F, DENSITY_STEP).withDescription(DENSITY_DESCRIPTION);
      this.depth = new SliderSetting(DEPTH_LABEL, 0.0F, 0.0F, 2.0F, DEPTH_STEP).withDescription(DEPTH_DESCRIPTION);
      this.distortion = new SliderSetting(DISTORTION_LABEL, 0.0F, 0.0F, MAX_DISTORTION, DISTORTION_STEP).withDescription(DISTORTION_DESCRIPTION);
      this.distortionMultiplier = new SliderSetting(DISTORTION_MULTIPLIER_LABEL, 1.0F, MIN_DISTORTION_MULTIPLIER, MAX_DISTORTION_MULTIPLIER, DISTORTION_MULTIPLIER_STEP).visibleWhen(() -> this.distortion.getValue() > MIN_VISIBLE_DISTORTION).withDescription(DISTORTION_MULTIPLIER_DESCRIPTION);
      this.throughHand = new SliderSetting(THROUGH_HAND_LABEL, 0.0F, 0.0F, 1.0F, THROUGH_HAND_STEP).withDescription(THROUGH_HAND_DESCRIPTION);
      this.blueTint = new SliderSetting(BLUE_TINT_LABEL, 0.0F, 0.0F, 1.0F, BLUE_TINT_STEP).withDescription(BLUE_TINT_DESCRIPTION);
      this.textureShadow = new SliderSetting(TEXTURE_SHADOW_LABEL, 1.0F, 0.0F, 1.0F, TEXTURE_SHADOW_STEP).withDescription(TEXTURE_SHADOW_DESCRIPTION);
      this.topLight = new SliderSetting(TOP_LIGHT_LABEL, DEFAULT_TOP_LIGHT, 0.0F, 1.0F, TOP_LIGHT_STEP).withDescription(TOP_LIGHT_DESCRIPTION);
      this.edge = new SliderSetting(EDGE_LABEL, DEFAULT_EDGE, 0.0F, 2.0F, EDGE_STEP).withDescription(EDGE_DESCRIPTION);
      this.rim = new SliderSetting(RIM_LABEL, 0.0F, 0.0F, 2.0F, RIM_STEP).withDescription(RIM_DESCRIPTION);
      this.highlight = new SliderSetting(HIGHLIGHT_LABEL, 0.0F, 0.0F, 2.0F, HIGHLIGHT_STEP).withDescription(HIGHLIGHT_DESCRIPTION);
      this.facets = new SliderSetting(FACETS_LABEL, DEFAULT_FACETS, 0.0F, MAX_FACETS, FACETS_STEP).withDescription(FACETS_DESCRIPTION);
      this.chromaticAberration = new SliderSetting(CHROMATIC_ABERRATION_LABEL, DEFAULT_CHROMATIC_ABERRATION, 0.0F, 2.0F, CHROMATIC_ABERRATION_STEP).withDescription(CHROMATIC_ABERRATION_DESCRIPTION);
      this.frost = new SliderSetting(FROST_LABEL, DEFAULT_FROST, 0.0F, 1.0F, FROST_STEP).withDescription(FROST_DESCRIPTION);
      this.lightStripe = new SliderSetting(LIGHT_STRIPE_LABEL, DEFAULT_LIGHT_STRIPE, 0.0F, 2.0F, LIGHT_STRIPE_STEP).withDescription(LIGHT_STRIPE_DESCRIPTION);
      this.cells = new SliderSetting(CELLS_LABEL, DEFAULT_CELLS, MIN_CELLS, MAX_CELLS, CELLS_STEP).withDescription(CELLS_DESCRIPTION);
      this.bend = new SliderSetting(BEND_LABEL, DEFAULT_BEND, 0.0F, 2.0F, BEND_STEP).withDescription(BEND_DESCRIPTION);
      this.thickness = new SliderSetting(THICKNESS_LABEL, DEFAULT_THICKNESS, 0.0F, MAX_THICKNESS, THICKNESS_STEP).withDescription(THICKNESS_DESCRIPTION);
      this.themeColor = new BooleanSetting(THEME_COLOR_LABEL, true).withDescription(THEME_COLOR_DESCRIPTION);
      this.hue = new SliderSetting(HUE_LABEL, DEFAULT_HUE, 0.0F, MAX_HUE, 1.0F).visibleWhen(() -> !this.themeColor.getValue()).withDescription(HUE_DESCRIPTION);
      this.addSettings(this.image, this.imageZoom, this.imageOffsetX, this.imageOffsetY);
      this.addSettings(this.density, this.depth, this.distortion, this.distortionMultiplier, this.throughHand, this.blueTint);
      this.addSettings(this.textureShadow, this.topLight, this.edge, this.rim, this.highlight);
      this.addSettings(this.facets, this.chromaticAberration, this.frost, this.lightStripe);
      this.addSettings(this.cells, this.bend, this.thickness);
      this.addSettings(this.themeColor, this.hue);
      this.addSearchAliases(ICE_SEARCH_ALIAS, HANDS_SEARCH_ALIAS, GLASS_SEARCH_ALIAS, IMAGE_SEARCH_ALIAS, ENGLISH_ICE_SEARCH_ALIAS);
   }

   public String getImage() {
      return this.image.getValue();
   }

   public float getLightStripe() {
      return this.lightStripe.getValue();
   }

   public float getImageZoom() {
      return this.imageZoom.getValue();
   }

   public float getCells() {
      return this.cells.getValue();
   }

   public float getEdge() {
      return this.edge.getValue();
   }

   public int getColor() {
      return sg.EffectColors.resolveColor(this.themeColor.getValue(), this.hue.getValue());
   }

   public float getDepth() {
      return this.depth.getValue();
   }

   public float getBlueTint() {
      return this.blueTint.getValue();
   }

   public float getThickness() {
      return this.thickness.getValue();
   }

   public float getHighlight() {
      return this.highlight.getValue();
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      sg.IceHandRenderCoordinator.release();
   }
}

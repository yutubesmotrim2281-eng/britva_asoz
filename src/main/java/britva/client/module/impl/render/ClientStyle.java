package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.SliderSetting;

public final class ClientStyle extends Module {
   private static ClientStyle instance;
   private final BooleanSetting blurGui;
   private final BooleanSetting dimSettings;
   private final BooleanSetting enhancedBlur;
   private final BooleanSetting smoothBlur;
   private final SliderSetting blurStrength;
   private final SliderSetting blurPasses;
   private final BooleanSetting unifiedEffectColor;
   private static final String MODULE_NAME = "ClientStyle";
   private static final String DESCRIPTION = "Настройки клигуи";
   private static final String BLUR_GUI_LABEL = "Blur Gui";
   private static final String DIM_SETTINGS_LABEL = "Dim Settings";
   private static final String ENHANCED_BLUR_LABEL = "Улучшенный блюр";
   private static final String SMOOTH_BLUR_LABEL = "Плавный блюр";
   private static final String BLUR_STRENGTH_LABEL = "Сила блюра";
   private static final float MAX_BLUR_STRENGTH = 5.0F;
   private static final float BLUR_STRENGTH_STEP = 0.5F;
   private static final String BLUR_PASSES_LABEL = "Проходы блюра";
   private static final float DEFAULT_BLUR_PASSES = 3.0F;
   private static final float MAX_BLUR_PASSES = 5.0F;
   private static final String UNIFIED_EFFECT_COLOR_LABEL = "Единый цвет эффектов";
   private static final float ENHANCED_BLUR_RESOLUTION_SCALE = 0.5F;
   private static final float DEFAULT_BLUR_RESOLUTION_SCALE = 0.25F;
   private static final long SMOOTH_BLUR_REFRESH_NANOS = 8000000L;
   private static final long DEFAULT_BLUR_REFRESH_NANOS = 25000000L;

   public static float getBlurStrength() {
      return instance == null ? 2.0F : instance.blurStrength.getValue();
   }

   public static boolean shouldDimSettings() {
      return instance == null || instance.dimSettings.getValue();
   }

   public static long getBlurRefreshNanos() {
      return instance != null && instance.smoothBlur.getValue() ? SMOOTH_BLUR_REFRESH_NANOS : DEFAULT_BLUR_REFRESH_NANOS;
   }

   public static boolean isGuiBlurEnabled() {
      return instance != null && instance.blurGui.getValue();
   }

   public static boolean usesUnifiedEffectColor() {
      return instance == null || instance.unifiedEffectColor.getValue();
   }

   public ClientStyle() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.blurGui = new BooleanSetting(BLUR_GUI_LABEL, true);
      this.dimSettings = new BooleanSetting(DIM_SETTINGS_LABEL, true).visibleWhen(() -> !this.blurGui.getValue());
      this.enhancedBlur = new BooleanSetting(ENHANCED_BLUR_LABEL, false).visibleWhen(() -> this.blurGui.getValue());
      this.smoothBlur = new BooleanSetting(SMOOTH_BLUR_LABEL, false).visibleWhen(() -> this.blurGui.getValue());
      this.blurStrength = new SliderSetting(BLUR_STRENGTH_LABEL, 2.0F, 1.0F, MAX_BLUR_STRENGTH, BLUR_STRENGTH_STEP).visibleWhen(() -> this.blurGui.getValue());
      this.blurPasses = new SliderSetting(BLUR_PASSES_LABEL, DEFAULT_BLUR_PASSES, 2.0F, MAX_BLUR_PASSES, 1.0F).visibleWhen(() -> this.blurGui.getValue());
      this.unifiedEffectColor = new BooleanSetting(UNIFIED_EFFECT_COLOR_LABEL, true);
      instance = this;
      this.addSettings(this.blurGui, this.dimSettings, this.enhancedBlur, this.smoothBlur, this.blurStrength, this.blurPasses, this.unifiedEffectColor);
   }

   public static float getBlurResolutionScale() {
      return instance != null && instance.enhancedBlur.getValue() ? ENHANCED_BLUR_RESOLUTION_SCALE : DEFAULT_BLUR_RESOLUTION_SCALE;
   }

   public static int getBlurPasses() {
      return instance == null ? 3 : Math.max(2, instance.blurPasses.getValue().intValue());
   }
}

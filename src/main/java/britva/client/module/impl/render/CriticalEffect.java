package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.SliderSetting;
import sg.RenderEffectSettings;

public class CriticalEffect extends Module {
   public final SliderSetting radius;
   public final SliderSetting durationTicks;
   public final SliderSetting brightness;
   private static final String MODULE_NAME = "CriticalEffect";
   private static final String MODULE_DESCRIPTION = "Волна по земле от своего крита";
   private static final String RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_RADIUS = 4.5F;
   private static final float MAX_RADIUS = 12.0F;
   private static final float RADIUS_STEP = 0.5F;
   private static final String DURATION_LABEL = "Длительность";
   private static final float DEFAULT_DURATION_TICKS = 16.0F;
   private static final float MIN_DURATION_TICKS = 4.0F;
   private static final float MAX_DURATION_TICKS = 60.0F;
   private static final String BRIGHTNESS_LABEL = "Яркость";
   private static final float DEFAULT_BRIGHTNESS = 0.9F;
   private static final float MIN_BRIGHTNESS = 0.05F;
   private static final float BRIGHTNESS_STEP = 0.05F;
   private static final String CRIT_SEARCH_ALIAS = "крит";
   private static final String CRITICAL_SEARCH_ALIAS = "critical";
   private static final String WAVE_SEARCH_ALIAS = "волна";

   public int getEffectColor() {
      return sg.RenderEffectSettings.getRgbColor(true, 0.0F);
   }

   public CriticalEffect() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.radius = new SliderSetting(RADIUS_LABEL, DEFAULT_RADIUS, 1.0F, MAX_RADIUS, RADIUS_STEP);
      this.durationTicks = new SliderSetting(DURATION_LABEL, DEFAULT_DURATION_TICKS, MIN_DURATION_TICKS, MAX_DURATION_TICKS, 1.0F);
      this.brightness = new SliderSetting(BRIGHTNESS_LABEL, DEFAULT_BRIGHTNESS, MIN_BRIGHTNESS, 1.0F, BRIGHTNESS_STEP);
      this.addSettings(this.radius, this.durationTicks, this.brightness);
      this.addSearchAliases(CRIT_SEARCH_ALIAS, CRITICAL_SEARCH_ALIAS, WAVE_SEARCH_ALIAS);
   }
}

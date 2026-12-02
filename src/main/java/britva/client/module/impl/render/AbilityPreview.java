package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.RenderEffectSettings;

public class AbilityPreview extends Module {
   public final BooleanSetting throughWalls;
   public final SliderSetting opacity;
   public final ModeSetting trapStyle;
   public final BooleanSetting platePreview;
   public final BooleanSetting disorientPreview;
   private static final String MODULE_NAME = "AbilityPreview";
   private static final String MODULE_DESCRIPTION = "Разметка трапки, пласта и оглушения";
   private static final String THROUGH_WALLS_LABEL = "Сквозь стены";
   private static final String OPACITY_LABEL = "Прозрачность";
   private static final float DEFAULT_OPACITY = 0.85F;
   private static final float MIN_OPACITY = 0.3F;
   private static final float OPACITY_STEP = 0.05F;
   private static final String TRAP_STYLE_LABEL = "Трапка";
   private static final String DEFAULT_TRAP_STYLE = "Обычная";
   private static final String NORMAL_TRAP_STYLE_OPTION = "Обычная";
   private static final String DRAGON_TRAP_STYLE_OPTION = "Драконья";
   private static final String PLATE_PREVIEW_LABEL = "Пласт";
   private static final String DISORIENT_PREVIEW_LABEL = "Дезориентация";
   private static final String TRAP_SEARCH_ALIAS = "трапка";
   private static final String TRAP_SYNONYM_SEARCH_ALIAS = "ловушка";
   private static final String PLATE_SEARCH_ALIAS = "пласт";
   private static final String PLATE_SYNONYM_SEARCH_ALIAS = "плита";
   private static final String ABILITY_SEARCH_ALIAS = "способности";
   private static final String DRAGON_STYLE_MATCH_VALUE = "Драконья";

   public int getTrapSize() {
      return this.trapStyle.isSelected(DRAGON_STYLE_MATCH_VALUE) ? 5 : 3;
   }

   public int getEffectColor() {
      return sg.RenderEffectSettings.getRgbColor(true, 0.0F);
   }

   public AbilityPreview() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.throughWalls = new BooleanSetting(THROUGH_WALLS_LABEL, false);
      this.opacity = new SliderSetting(OPACITY_LABEL, DEFAULT_OPACITY, MIN_OPACITY, 1.0F, OPACITY_STEP);
      this.trapStyle = new ModeSetting(TRAP_STYLE_LABEL, DEFAULT_TRAP_STYLE, NORMAL_TRAP_STYLE_OPTION, DRAGON_TRAP_STYLE_OPTION);
      this.platePreview = new BooleanSetting(PLATE_PREVIEW_LABEL, true);
      this.disorientPreview = new BooleanSetting(DISORIENT_PREVIEW_LABEL, true);
      this.addSettings(this.throughWalls, this.opacity, this.trapStyle, this.platePreview, this.disorientPreview);
      this.addSearchAliases(TRAP_SEARCH_ALIAS, TRAP_SYNONYM_SEARCH_ALIAS, PLATE_SEARCH_ALIAS, PLATE_SYNONYM_SEARCH_ALIAS, ABILITY_SEARCH_ALIAS);
   }
}

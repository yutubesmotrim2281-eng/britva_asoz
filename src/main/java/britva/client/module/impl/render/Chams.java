package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.EntityChamsRenderCoordinator;
import sg.LazyValue;
import sg.EntityChamsMaterial;
import sg.EffectColors;

public class Chams extends Module {
   public static sg.LazyValue<Chams> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Chams.class));
   private final BooleanSetting players;
   private final BooleanSetting chests;
   private final ModeSetting material;
   private final BooleanSetting themeColor;
   private final SliderSetting hue;
   private static final String MODULE_NAME = "Chams";
   private static final String DESCRIPTION = "Чамсы";
   private static final String PLAYERS_LABEL = "Игроки";
   private static final String CHESTS_LABEL = "Сундуки";
   private static final String MATERIAL_LABEL = "Вид";
   private static final String DEFAULT_MATERIAL = "Текстура";
   private static final String TEXTURE_OPTION = "Текстура";
   private static final String FILL_OPTION = "Заливка";
   private static final String GLASS_OPTION = "Стекло";
   private static final String BLUR_OPTION = "Блюр";
   private static final String THEME_COLOR_LABEL = "Цвет темы";
   private static final String THEME_COLOR_DESCRIPTION = "Цвет";
   private static final String HUE_LABEL = "Оттенок";
   private static final float DEFAULT_HUE = 215.0F;
   private static final float MAX_HUE = 360.0F;
   private static final String HUE_DESCRIPTION = "Цвет";
   private static final String ALIAS_CHAMS_RUSSIAN = "чамсы";
   private static final String ALIAS_CHAMS = "chams";
   private static final String ALIAS_THROUGH_WALLS = "сквозь стены";
   private static final String ALIAS_CHESTS = "сундуки";
   private static final String ALIAS_WALLHACK = "wallhack";
   private static final String HUE_HIDDEN_MATERIAL = "Текстура";
   private static final String THEME_COLOR_HIDDEN_MATERIAL = "Текстура";

   @Override
   public void onDisabled() {
      super.onDisabled();
      sg.EntityChamsRenderCoordinator.release();
   }

   public Chams() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.players = new BooleanSetting(PLAYERS_LABEL, true);
      this.chests = new BooleanSetting(CHESTS_LABEL, false);
      this.material = new ModeSetting(MATERIAL_LABEL, DEFAULT_MATERIAL, TEXTURE_OPTION, FILL_OPTION, GLASS_OPTION, BLUR_OPTION);
      this.themeColor = new BooleanSetting(THEME_COLOR_LABEL, true).withDescription(THEME_COLOR_DESCRIPTION).visibleWhen(() -> !this.material.isSelected(THEME_COLOR_HIDDEN_MATERIAL));
      this.hue = new SliderSetting(HUE_LABEL, DEFAULT_HUE, 0.0F, MAX_HUE, 1.0F).withDescription(HUE_DESCRIPTION).visibleWhen(() -> !this.material.isSelected(HUE_HIDDEN_MATERIAL) && !this.themeColor.getValue());
      this.addSettings(this.players, this.chests, this.material, this.themeColor, this.hue);
      this.addSearchAliases(ALIAS_CHAMS_RUSSIAN, ALIAS_CHAMS, ALIAS_THROUGH_WALLS, ALIAS_CHESTS, ALIAS_WALLHACK);
   }

   public sg.EntityChamsMaterial getMaterial() {
      return sg.EntityChamsMaterial.fromDisplayName(this.material.getValue());
   }

   public boolean shouldRenderChests() {
      return this.chests.getValue();
   }

   public boolean shouldRenderPlayers() {
      return this.players.getValue();
   }

   public int getColor() {
      return sg.EffectColors.resolveColor(this.themeColor.getValue(), this.hue.getValue());
   }
}

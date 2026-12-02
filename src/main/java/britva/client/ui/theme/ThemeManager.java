package britva.client.ui.theme;

import britva.client.api.MinecraftAccess;
import britva.client.config.ThemeConfigSerializer;
import britva.client.render.ColorUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.Generated;

public final class ThemeManager implements MinecraftAccess {
   private static final ThemeManager INSTANCE = new ThemeManager();
   private final List<ThemeManager.Palette> presets = new ArrayList<>();
   private final ThemeManager.Palette customPalette;
   private String selectedName;
   private static final String CUSTOM_PALETTE_NAME = "Custom";
   private static final String INITIAL_SELECTED_NAME = "Default";
   private static final String DEFAULT_PALETTE_NAME = "Default";
   private static final String FUNTIME_PALETTE_NAME = "FunTime";
   private static final String WINTER_PALETTE_NAME = "Зима";
   private static final String SUNSET_PALETTE_NAME = "Закат";
   private static final String OCEAN_PALETTE_NAME = "Океан";
   private static final String AURORA_PALETTE_NAME = "Сияние";
   private static final String LAVENDER_PALETTE_NAME = "Лаванда";
   private static final String CRIMSON_PALETTE_NAME = "Багрянец";
   private static final String MINT_PALETTE_NAME = "Мята";
   private static final String AMBER_PALETTE_NAME = "Янтарь";
   private static final String SAKURA_PALETTE_NAME = "Сакура";
   private static final String EMERALD_PALETTE_NAME = "Изумруд";
   private static final String SAPPHIRE_PALETTE_NAME = "Сапфир";
   private static final String ROSE_GOLD_PALETTE_NAME = "Розовое золото";
   private static final String STEEL_PALETTE_NAME = "Сталь";
   private static final String ACID_PALETTE_NAME = "Кислота";
   private static final String CHERRY_PALETTE_NAME = "Вишня";
   private static final String GLACIER_PALETTE_NAME = "Ледник";
   private static final String VELVET_PALETTE_NAME = "Бархат";
   private static final String HONEY_PALETTE_NAME = "Мёд";
   private static final String GRAPHITE_PALETTE_NAME = "Графит";
   private static final String AMETHYST_PALETTE_NAME = "Аметист";
   private static final String CORAL_PALETTE_NAME = "Коралл";
   private static final String TURQUOISE_PALETTE_NAME = "Бирюза";
   private static final String GARNET_PALETTE_NAME = "Гранат";
   private static final String LIME_PALETTE_NAME = "Лайм";
   private static final String INDIGO_PALETTE_NAME = "Индиго";
   private static final String PEACH_PALETTE_NAME = "Персик";
   private static final String MALACHITE_PALETTE_NAME = "Малахит";
   private static final String FUCHSIA_PALETTE_NAME = "Фуксия";
   private static final String AZURE_PALETTE_NAME = "Лазурь";
   private static final String SAFFRON_PALETTE_NAME = "Шафран";
   private static final String LILAC_PALETTE_NAME = "Сирень";
   private static final String RUBY_PALETTE_NAME = "Рубин";
   private static final String PINE_PALETTE_NAME = "Хвоя";
   private static final String SUNSET_SKY_PALETTE_NAME = "Закатное небо";
   private static final String SEA_WAVE_PALETTE_NAME = "Морская волна";
   private static final String GRAPE_PALETTE_NAME = "Виноград";
   private static final String FLAME_PALETTE_NAME = "Пламя";
   private static final String PEARL_PALETTE_NAME = "Жемчуг";
   private static final String WORMWOOD_PALETTE_NAME = "Полынь";
   private static final String ORCHID_PALETTE_NAME = "Орхидея";
   private static final String COBALT_PALETTE_NAME = "Кобальт";
   private static final String TERRACOTTA_PALETTE_NAME = "Терракота";
   private static final String NEON_PALETTE_NAME = "Неон";
   private static final String CARAMEL_PALETTE_NAME = "Карамель";

   public int[] getColors() {
      return this.getSelected().colors();
   }

   public void selectByName(String name) {
      ThemeManager.Palette palette = this.find(name);
      if (palette != null) {
         this.select(palette);
      }
   }

   public ThemeManager.Palette getSelected() {
      ThemeManager.Palette palette = this.find(this.selectedName);
      return palette == null ? this.presets.getFirst() : palette;
   }

   public String getSelectedName() {
      return this.getSelected().name();
   }

   public void select(ThemeManager.Palette palette) {
      if (palette != null) {
         this.selectedName = palette.name();
         this.save();
      }
   }

   public boolean isCustomSelected() {
      return this.selectedName.equals(this.customPalette.name());
   }

   @Generated
   public static ThemeManager getInstance() {
      return INSTANCE;
   }

   public int getColor(int index) {
      int[] colors = this.getColors();
      return colors.length == 0
         ? ColorUtils.rgb(255, 255, 255)
         : colors[Math.max(0, Math.min(index, colors.length - 1))];
   }

   public void restoreSelectedName(String name) {
      this.selectedName = name;
   }

   private ThemeManager() {
      this.customPalette = new ThemeManager.Palette(CUSTOM_PALETTE_NAME, ColorUtils.rgb(255, 255, 255), ColorUtils.rgb(255, 255, 255));
      this.selectedName = INITIAL_SELECTED_NAME;
      this.addPreset(DEFAULT_PALETTE_NAME, ColorUtils.rgb(255, 255, 255), ColorUtils.rgb(255, 255, 255));
      this.addPreset(FUNTIME_PALETTE_NAME, ColorUtils.rgb(255, 26, 26), ColorUtils.rgb(156, 0, 0));
      this.addPreset(WINTER_PALETTE_NAME, ColorUtils.rgb(105, 218, 255), ColorUtils.rgb(248, 255, 255));
      this.addPreset(SUNSET_PALETTE_NAME, ColorUtils.rgb(255, 94, 77), ColorUtils.rgb(255, 195, 113));
      this.addPreset(OCEAN_PALETTE_NAME, ColorUtils.rgb(0, 119, 190), ColorUtils.rgb(102, 217, 232));
      this.addPreset(AURORA_PALETTE_NAME, ColorUtils.rgb(67, 198, 172), ColorUtils.rgb(150, 201, 61));
      this.addPreset(LAVENDER_PALETTE_NAME, ColorUtils.rgb(150, 123, 220), ColorUtils.rgb(225, 190, 255));
      this.addPreset(CRIMSON_PALETTE_NAME, ColorUtils.rgb(220, 20, 60), ColorUtils.rgb(120, 0, 30));
      this.addPreset(MINT_PALETTE_NAME, ColorUtils.rgb(80, 220, 180), ColorUtils.rgb(200, 255, 230));
      this.addPreset(AMBER_PALETTE_NAME, ColorUtils.rgb(255, 176, 0), ColorUtils.rgb(255, 230, 150));
      this.addPreset(SAKURA_PALETTE_NAME, ColorUtils.rgb(255, 145, 175), ColorUtils.rgb(255, 215, 230));
      this.addPreset(EMERALD_PALETTE_NAME, ColorUtils.rgb(0, 168, 107), ColorUtils.rgb(120, 230, 170));
      this.addPreset(SAPPHIRE_PALETTE_NAME, ColorUtils.rgb(38, 97, 217), ColorUtils.rgb(120, 180, 255));
      this.addPreset(ROSE_GOLD_PALETTE_NAME, ColorUtils.rgb(232, 150, 140), ColorUtils.rgb(255, 215, 200));
      this.addPreset(STEEL_PALETTE_NAME, ColorUtils.rgb(90, 110, 140), ColorUtils.rgb(180, 200, 225));
      this.addPreset(ACID_PALETTE_NAME, ColorUtils.rgb(140, 255, 0), ColorUtils.rgb(60, 180, 40));
      this.addPreset(CHERRY_PALETTE_NAME, ColorUtils.rgb(255, 80, 120), ColorUtils.rgb(180, 30, 70));
      this.addPreset(GLACIER_PALETTE_NAME, ColorUtils.rgb(150, 230, 255), ColorUtils.rgb(235, 250, 255));
      this.addPreset(VELVET_PALETTE_NAME, ColorUtils.rgb(120, 40, 90), ColorUtils.rgb(220, 110, 170));
      this.addPreset(HONEY_PALETTE_NAME, ColorUtils.rgb(255, 200, 60), ColorUtils.rgb(255, 240, 170));
      this.addPreset(GRAPHITE_PALETTE_NAME, ColorUtils.rgb(60, 70, 90), ColorUtils.rgb(140, 160, 190));
      this.addPreset(AMETHYST_PALETTE_NAME, ColorUtils.rgb(120, 60, 200), ColorUtils.rgb(200, 150, 255));
      this.addPreset(CORAL_PALETTE_NAME, ColorUtils.rgb(255, 110, 95), ColorUtils.rgb(255, 180, 150));
      this.addPreset(TURQUOISE_PALETTE_NAME, ColorUtils.rgb(0, 200, 200), ColorUtils.rgb(160, 245, 245));
      this.addPreset(GARNET_PALETTE_NAME, ColorUtils.rgb(150, 20, 50), ColorUtils.rgb(230, 70, 90));
      this.addPreset(LIME_PALETTE_NAME, ColorUtils.rgb(160, 240, 60), ColorUtils.rgb(220, 255, 150));
      this.addPreset(INDIGO_PALETTE_NAME, ColorUtils.rgb(40, 50, 160), ColorUtils.rgb(110, 130, 240));
      this.addPreset(PEACH_PALETTE_NAME, ColorUtils.rgb(255, 160, 120), ColorUtils.rgb(255, 220, 190));
      this.addPreset(MALACHITE_PALETTE_NAME, ColorUtils.rgb(20, 140, 90), ColorUtils.rgb(100, 220, 160));
      this.addPreset(FUCHSIA_PALETTE_NAME, ColorUtils.rgb(230, 40, 160), ColorUtils.rgb(255, 130, 210));
      this.addPreset(AZURE_PALETTE_NAME, ColorUtils.rgb(50, 150, 230), ColorUtils.rgb(160, 220, 255));
      this.addPreset(SAFFRON_PALETTE_NAME, ColorUtils.rgb(245, 150, 30), ColorUtils.rgb(255, 210, 110));
      this.addPreset(LILAC_PALETTE_NAME, ColorUtils.rgb(180, 130, 230), ColorUtils.rgb(235, 200, 255));
      this.addPreset(RUBY_PALETTE_NAME, ColorUtils.rgb(200, 30, 60), ColorUtils.rgb(255, 90, 120));
      this.addPreset(PINE_PALETTE_NAME, ColorUtils.rgb(30, 110, 70), ColorUtils.rgb(90, 180, 120));
      this.addPreset(SUNSET_SKY_PALETTE_NAME, ColorUtils.rgb(255, 100, 140), ColorUtils.rgb(255, 200, 130));
      this.addPreset(SEA_WAVE_PALETTE_NAME, ColorUtils.rgb(20, 170, 180), ColorUtils.rgb(120, 230, 220));
      this.addPreset(GRAPE_PALETTE_NAME, ColorUtils.rgb(100, 40, 130), ColorUtils.rgb(180, 110, 210));
      this.addPreset(FLAME_PALETTE_NAME, ColorUtils.rgb(230, 50, 20), ColorUtils.rgb(255, 160, 50));
      this.addPreset(PEARL_PALETTE_NAME, ColorUtils.rgb(220, 225, 240), ColorUtils.rgb(255, 255, 255));
      this.addPreset(WORMWOOD_PALETTE_NAME, ColorUtils.rgb(130, 160, 90), ColorUtils.rgb(200, 220, 150));
      this.addPreset(ORCHID_PALETTE_NAME, ColorUtils.rgb(210, 90, 200), ColorUtils.rgb(255, 170, 240));
      this.addPreset(COBALT_PALETTE_NAME, ColorUtils.rgb(30, 70, 200), ColorUtils.rgb(90, 150, 255));
      this.addPreset(TERRACOTTA_PALETTE_NAME, ColorUtils.rgb(200, 90, 60), ColorUtils.rgb(240, 160, 120));
      this.addPreset(NEON_PALETTE_NAME, ColorUtils.rgb(0, 255, 200), ColorUtils.rgb(120, 100, 255));
      this.addPreset(CARAMEL_PALETTE_NAME, ColorUtils.rgb(210, 140, 70), ColorUtils.rgb(255, 210, 150));
      Runtime.getRuntime().addShutdownHook(new Thread(this::save));
   }

   public int getSelectedIndex() {
      if (this.customPalette.name().equals(this.selectedName)) {
         return -1;
      }

      for (int index = 0; index < this.presets.size(); index++) {
         if (this.presets.get(index).name().equals(this.selectedName)) {
            return index;
         }
      }

      return -2;
   }

   public boolean isSelected(ThemeManager.Palette palette) {
      return this.selectedName.equals(palette.name());
   }

   public List<ThemeManager.Palette> getAllPalettes() {
      List<ThemeManager.Palette> palettes = new ArrayList<>(this.presets);
      palettes.add(this.customPalette);
      return palettes;
   }

   public ThemeManager.Palette getCustomPalette() {
      return this.customPalette;
   }

   public int getPrimaryColor() {
      return this.getColor(0);
   }

   public ThemeManager.Palette find(String name) {
      if (this.customPalette.name().equals(name)) {
         return this.customPalette;
      }

      for (ThemeManager.Palette palette : this.presets) {
         if (palette.name().equals(name)) {
            return palette;
         }
      }

      return null;
   }

   public int getCustomColor(int index) {
      return this.customPalette.colors()[Math.max(0, Math.min(index, this.customPalette.colors().length - 1))];
   }

   public void save() {
      ThemeConfigSerializer.getInstance().save(this);
   }

   public void validateSelection() {
      if (this.find(this.selectedName) == null) {
         this.selectedName = this.presets.getFirst().name();
      }
   }

   public ThemeManager.Palette addPreset(String name, int... colors) {
      ThemeManager.Palette palette = new ThemeManager.Palette(name, colors);
      this.presets.add(palette);
      return palette;
   }

   public void reset() {
      this.customPalette.colors()[0] = ColorUtils.rgb(255, 255, 255);
      this.customPalette.colors()[1] = ColorUtils.rgb(255, 255, 255);
      this.selectedName = this.presets.getFirst().name();
      this.save();
   }

   public List<ThemeManager.Palette> getPresets() {
      return this.presets;
   }

   public boolean restoreSelectedIndex(int index) {
      if (index == -1) {
         this.selectedName = this.customPalette.name();
         return true;
      } else if (index >= 0 && index < this.presets.size()) {
         this.selectedName = this.presets.get(index).name();
         return true;
      } else {
         return false;
      }
   }

   public void setCustomColor(int index, int color) {
      int[] colors = this.customPalette.colors();
      if (index >= 0 && index < colors.length) {
         colors[index] = color;
         this.save();
      }
   }

   public void load() {
      ThemeConfigSerializer.getInstance().load(this);
   }

   public int[] getColors(ThemeManager.Palette palette) {
      return palette.colors();
   }

   public record Palette(String name, int... colors) {
   }
}

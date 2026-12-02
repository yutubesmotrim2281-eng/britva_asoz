package sg;

import britva.client.config.LootSelectionConfig;
import java.util.List;
import java.util.function.Supplier;

public interface LootSelectionModel {
   void reset();

   void toggle(String var1);

   String getTitle();

   private static sg.LootSelectionModel create(
      final LootSelectionConfig config,
      final Supplier<List<sg.LootItemCatalog.Entry>> entries,
      final String title,
      final String hint,
      final String hintSuffix,
      final float preferredWidth
   ) {
      return new sg.LootSelectionModel() {
         @Override
         public String getHintSuffix() {
            return hintSuffix;
         }

         @Override
         public void reset() {
            config.reset();
         }

         @Override
         public boolean isDefault() {
            return config.isDefault();
         }

         @Override
         public String getHint() {
            return hint;
         }

         @Override
         public boolean isEnabled(String itemId) {
            return config.isEnabled(itemId);
         }

         @Override
         public float getPreferredWidth() {
            return preferredWidth;
         }

         @Override
         public void setAllEnabled(boolean enabled) {
            config.setAllEnabled(enabled);
         }

         @Override
         public void toggle(String itemId) {
            config.toggle(itemId);
         }

         @Override
         public String getTitle() {
            return title;
         }

         @Override
         public int countEnabled() {
            return config.countEnabled();
         }

         @Override
         public List<sg.LootItemCatalog.Entry> getEntries() {
            return entries.get();
         }
      };
   }

   String getHintSuffix();

   String getHint();

   void setAllEnabled(boolean var1);

   boolean isEnabled(String var1);

   List<sg.LootItemCatalog.Entry> getEntries();

   boolean isDefault();

   static sg.LootSelectionModel forVolcanoLoot() {
      return create(
         LootSelectionConfig.getVbLootConfig(),
         sg.VolcanoLootCatalog::entries,
         "Что лутать на вулкане",
         "Ивент лутает всегда, выключенное выкинет",
         " (только своё поднятое)",
         300.0F
      );
   }

   int countEnabled();

   static sg.LootSelectionModel forStandardLoot() {
      return create(
         LootSelectionConfig.getLootConfig(), sg.LootItemCatalog::entries, "Что лутать", "Сферы, талики, отмычки и топовые зелья", " лутать будет по дефолту", 250.0F
      );
   }

   default float getPreferredWidth() {
      return 250.0F;
   }
}

package britva.client.autobuy;

import britva.client.autobuy.AutoBuyItem;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;

public final class AutoBuyItemRegistry {
   private static final Map<String, AutoBuyItem> items = new LinkedHashMap<>();

   public static AutoBuyItem getByIndex(int index) {
      if (index >= 0 && index < items.size()) {
         int currentIndex = 0;

         for (AutoBuyItem item : items.values()) {
            if (currentIndex++ == index) {
               return item;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static Collection<AutoBuyItem> getItems() {
      return List.copyOf(items.values());
   }

   static void register(AutoBuyItem item) {
      if (item != null) {
         if (items.containsKey(item.getName())) {
            throw new IllegalStateException("ЕЕБАНУЦА '" + item.getName() + "' уже зареган");
         }

         items.put(item.getName(), item);
      }
   }

   public static List<AutoBuyItem> getEnabledItems() {
      return items.values().stream().filter(AutoBuyItem::isEnabled).toList();
   }

   @Generated
   private AutoBuyItemRegistry() {
   }

   public static AutoBuyItem getByName(String name) {
      return name != null && !name.isEmpty() ? items.get(name) : null;
   }

   public static List<AutoBuyItem> getUnitPricedItems() {
      return items.values().stream().filter(AutoBuyItem::isUnitPriced).toList();
   }

   public static List<AutoBuyItem> getTexturedItems() {
      return items.values().stream().filter(AutoBuyItem::hasTexture).toList();
   }
}

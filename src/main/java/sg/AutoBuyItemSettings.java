package sg;

import britva.client.autobuy.AutoBuyItemRegistry;

import britva.client.autobuy.AutoBuyItem;
import lombok.Generated;

public final class AutoBuyItemSettings {
   private static final sg.AutoBuyItemSettings INSTANCE = new sg.AutoBuyItemSettings();

   public boolean isEnabled(int itemId) {
      AutoBuyItem item = AutoBuyItemRegistry.getByIndex(itemId);
      return item != null && item.isEnabled();
   }

   public static sg.AutoBuyItemSettings get() {
      return INSTANCE;
   }

   public boolean isEnabled(String itemName) {
      AutoBuyItem item = AutoBuyItemRegistry.getByName(itemName);
      return item != null && item.isEnabled();
   }

   public void setPrice(int itemId, int price) {
      AutoBuyItem item = AutoBuyItemRegistry.getByIndex(itemId);
      if (item != null) {
         item.setPrice(price);
      }
   }

   public static int getPrice(String itemName) {
      AutoBuyItem item = AutoBuyItemRegistry.getByName(itemName);
      return item != null ? item.getPrice() : 0;
   }

   public static void setPrice(String itemName, int price) {
      AutoBuyItem item = AutoBuyItemRegistry.getByName(itemName);
      if (item != null) {
         item.setPrice(price);
      }
   }

   public int getPrice(int itemId) {
      AutoBuyItem item = AutoBuyItemRegistry.getByIndex(itemId);
      return item != null ? item.getPrice() : 0;
   }

   public boolean hasPrice(int itemId) {
      AutoBuyItem item = AutoBuyItemRegistry.getByIndex(itemId);
      return item != null && item.getPrice() > 0;
   }

   public void setEnabled(int itemId, boolean enabled) {
      AutoBuyItem item = AutoBuyItemRegistry.getByIndex(itemId);
      if (item != null) {
         item.setEnabled(enabled);
      }
   }

   @Generated
   private AutoBuyItemSettings() {
   }

   public static boolean hasPrice(String itemName) {
      AutoBuyItem item = AutoBuyItemRegistry.getByName(itemName);
      return item != null && item.getPrice() > 0;
   }

   public void setEnabled(String itemName, boolean enabled) {
      AutoBuyItem item = AutoBuyItemRegistry.getByName(itemName);
      if (item != null) {
         item.setEnabled(enabled);
      }
   }
}

package britva.client.setting;

import britva.client.module.api.Setting;
import britva.client.util.input.KeyNames;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.function.Supplier;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class KeybindSetting extends Setting<Integer> {
   private String buttonLabel;
   private Supplier<Screen> screenSupplier;
   private boolean listening;
   private ItemStack icon = ItemStack.EMPTY;
   private static final String UNBOUND_LABEL = "NONE";
   private static final String KEY_JSON_PROPERTY = "key";
   private static final String LABEL_JSON_PROPERTY = "buttonLabel";
   private static final String READ_KEY_PROPERTY = "key";
   private static final String READ_KEY_VALUE_PROPERTY = "key";
   private static final String READ_LABEL_PROPERTY = "buttonLabel";
   private static final String READ_LABEL_VALUE_PROPERTY = "buttonLabel";

   @Generated
   public void setButtonLabel(String buttonLabel) {
      this.buttonLabel = buttonLabel;
   }

   public void setKey(int key) {
      if (this.isAllowedKey(key)) {
         this.setValue(key);
      }
   }

   public KeybindSetting(String name, String buttonLabel, int key) {
      this(name, buttonLabel, key, (Supplier<Screen>)null);
   }

   @Generated
   public void setListening(boolean listening) {
      this.listening = listening;
   }

   public KeybindSetting(String name, String buttonLabel) {
      this(name, buttonLabel, -1, (Supplier<Screen>)null);
   }

   @Override
   public void deserialize(JsonElement json) {
      if (json != null) {
         if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            if (object.has(READ_KEY_PROPERTY)) {
               this.setKey(object.get(READ_KEY_VALUE_PROPERTY).getAsInt());
            }

            if (object.has(READ_LABEL_PROPERTY)) {
               this.buttonLabel = object.get(READ_LABEL_VALUE_PROPERTY).getAsString();
            }
         } else {
            if (json.isJsonPrimitive()) {
               this.setKey(json.getAsInt());
            }
         }
      }
   }

   @Generated
   public void setScreenSupplier(Supplier<Screen> screenSupplier) {
      this.screenSupplier = screenSupplier;
   }

   public boolean isBound() {
      return this.getValue() != -1;
   }

   public void handleKey(int key, Minecraft game) {
      if (this.listening) {
         if (key != 256) {
            this.setKey(key);
         }

         this.listening = false;
      } else if (this.isBound() && key == this.getValue() && this.screenSupplier != null) {
         Screen screen = this.screenSupplier.get();
         if (screen != null) {
            game.setScreen(screen);
         }
      }
   }

   @Generated
   public void setIcon(ItemStack icon) {
      this.icon = icon;
   }

   public int getKey() {
      return this.getValue();
   }

   public KeybindSetting(String name, String buttonLabel, int key, Item icon) {
      this(name, buttonLabel, key, (Supplier<Screen>)null);
      this.withIcon(icon);
   }

   public KeybindSetting(String name, String buttonLabel, int key, Supplier<Screen> screenSupplier) {
      super(name, key);
      this.buttonLabel = buttonLabel;
      this.screenSupplier = screenSupplier;
   }

   public boolean isAllowedKey(int key) {
      return key != -100 && key != -99;
   }

   @Generated
   public Supplier<Screen> getScreenSupplier() {
      return this.screenSupplier;
   }

   @Generated
   public String getButtonLabel() {
      return this.buttonLabel;
   }

   @Override
   public JsonElement serialize() {
      JsonObject json = new JsonObject();
      json.addProperty(KEY_JSON_PROPERTY, this.getValue());
      json.addProperty(LABEL_JSON_PROPERTY, this.buttonLabel);
      return json;
   }

   public String getKeyName() {
      if (!this.isBound()) {
         return UNBOUND_LABEL;
      }

      String keyName = KeyNames.getInstance().getDisplayName(this.getValue());
      return keyName != null && !keyName.isEmpty() ? keyName : "KEY_" + this.getValue();
   }

   public KeybindSetting(String name, String buttonLabel, Item icon) {
      this(name, buttonLabel, -1, icon);
   }

   @Generated
   public ItemStack getIcon() {
      return this.icon;
   }

   public KeybindSetting withIcon(Item icon) {
      this.icon = icon == null ? ItemStack.EMPTY : new ItemStack(icon);
      return this;
   }

   @Generated
   public boolean isListening() {
      return this.listening;
   }
}

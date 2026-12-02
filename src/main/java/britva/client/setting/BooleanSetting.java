package britva.client.setting;

import britva.client.module.api.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BooleanSetting extends Setting<Boolean> {
   @Override
   public JsonElement serialize() {
      return new JsonPrimitive(this.value);
   }

   public BooleanSetting(String name, Boolean defaultValue) {
      super(name, defaultValue);
   }

   @Override
   public void deserialize(JsonElement json) {
      if (json != null && json.isJsonPrimitive()) {
         this.setValue(json.getAsBoolean());
      }
   }
}

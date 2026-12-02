package britva.client.setting;

import britva.client.module.api.Setting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Generated;

public class MultiSelectSetting extends Setting<List<String>> {
   private final List<String> options;

   public MultiSelectSetting(String name, String... options) {
      super(name, new CopyOnWriteArrayList<>());
      this.options = List.of(options);
   }

   public boolean isSelected(String option) {
      return this.getValue().contains(option);
   }

   @Generated
   public List<String> getOptions() {
      return this.options;
   }

   @Override
   public void deserialize(JsonElement json) {
      if (json != null && json.isJsonArray()) {
         this.getValue().clear();
         JsonArray selectedOptions = json.getAsJsonArray();
         selectedOptions.forEach(element -> {
            String option = element.getAsString();
            if (this.options.contains(option)) {
               this.getValue().add(option);
            }
         });
      }
   }

   public void toggle(String option) {
      if (this.isSelected(option)) {
         this.getValue().remove(option);
      } else if (this.options.contains(option)) {
         this.getValue().add(option);
      }
   }

   @Override
   public JsonElement serialize() {
      JsonArray json = new JsonArray();
      this.getValue().forEach(json::add);
      return json;
   }
}

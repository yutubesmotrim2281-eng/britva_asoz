package britva.client.setting;

import britva.client.module.api.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Arrays;
import java.util.List;
import lombok.Generated;

public class ModeSetting extends Setting<String> {
   private final List<String> options;
   private boolean inlineOptions;

   @Override
   public JsonElement serialize() {
      return new JsonPrimitive(this.value);
   }

   public boolean isSelected(String option) {
      return this.value.equals(option);
   }

   @Generated
   public List<String> getOptions() {
      return this.options;
   }

   @Generated
   public boolean isInlineOptions() {
      return this.inlineOptions;
   }

   public ModeSetting withInlineOptions() {
      this.inlineOptions = true;
      return this;
   }

   @Override
   public void deserialize(JsonElement json) {
      if (json != null && json.isJsonPrimitive()) {
         this.setValue(json.getAsString());
      }
   }

   public ModeSetting(String name, String defaultValue, String... options) {
      super(name, defaultValue);
      this.options = Arrays.asList(options);
   }

   public void setValue(String value) {
      if (this.options.contains(value)) {
         super.setValue(value);
      }
   }
}

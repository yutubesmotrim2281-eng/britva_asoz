package britva.client.setting;

import britva.client.module.api.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import lombok.Generated;

public class TextSetting extends Setting<String> {
   private boolean numericOnly;
   private boolean allowAllPrintable;
   private static final String NON_DIGIT_PATTERN = "[^0-9]";

   @Override
   public JsonElement serialize() {
      return new JsonPrimitive(this.value);
   }

   @Generated
   public boolean isAllowAllPrintable() {
      return this.allowAllPrintable;
   }

   @Override
   public void deserialize(JsonElement json) {
      if (json != null && json.isJsonPrimitive()) {
         this.setValue(json.getAsString());
      }
   }

   @Generated
   public boolean isNumericOnly() {
      return this.numericOnly;
   }

   public TextSetting allowPrintableCharacters() {
      this.allowAllPrintable = true;
      this.setValue(this.value);
      return this;
   }

   public TextSetting allowPrintableCharacters(boolean allowAllPrintable) {
      this.allowAllPrintable = allowAllPrintable;
      this.setValue(this.value);
      return this;
   }

   public TextSetting(String name, String defaultValue) {
      super(name, defaultValue);
   }

   public TextSetting numbersOnly() {
      this.numericOnly = true;
      this.setValue(this.value);
      return this;
   }

   public void setValue(String value) {
      String filteredValue = value == null ? "" : value;
      if (this.numericOnly) {
         filteredValue = filteredValue.replaceAll(NON_DIGIT_PATTERN, "");
      }

      super.setValue(filteredValue);
   }

   public TextSetting numbersOnly(boolean numericOnly) {
      this.numericOnly = numericOnly;
      this.setValue(this.value);
      return this;
   }
}

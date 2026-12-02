package sg;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import lombok.Generated;

public final class TextOption extends sg.BindableOption<String> {
   private final boolean numbersOnly;
   private static final String NON_DIGIT_PATTERN = "[^0-9]";
   private static final String NUMERIC_ACCESS_ERROR = "getAsInt() доступен только при numbersOnly=true";

   public TextOption(String name, String value, boolean numbersOnly) {
      super(name, value);
      this.numbersOnly = numbersOnly;
   }

   public int getAsInt() {
      if (!this.numbersOnly) {
         throw new UnsupportedOperationException(NUMERIC_ACCESS_ERROR);
      }

      try {
         return Integer.parseInt(this.value);
      } catch (NumberFormatException invalidNumber) {
         return 0;
      }
   }

   public void setValue(String value) {
      if (this.numbersOnly) {
         if (value == null || value.isEmpty()) {
            super.setValue(value);
            return;
         }

         String digitsOnly = value.replaceAll(NON_DIGIT_PATTERN, "");
         super.setValue(digitsOnly);
      } else {
         super.setValue(value);
      }
   }

   public TextOption(String name, String value) {
      this(name, value, false);
   }

   @Override
   public sg.OptionRenderer<sg.TextOption> createRenderer() {
      return new sg.TextOptionRenderer();
   }

   @Generated
   public boolean isNumbersOnly() {
      return this.numbersOnly;
   }

   @Override
   public JsonElement toJson() {
      return this.wrapValueAndBind(new JsonPrimitive(this.value));
   }

   @Override
   public void fromJson(JsonElement element) {
      JsonElement jsonValue = this.unwrapValueAndBind(element);
      if (jsonValue != null && jsonValue.isJsonPrimitive()) {
         this.setValue(jsonValue.getAsString());
      }
   }
}

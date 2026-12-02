package sg;

import britva.client.util.input.KeyNames;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.Locale;
import lombok.Generated;

public abstract class BindableOption<Value> {
   private final String name;
   protected Value value;
   private int bind = -1;
   private static final String UNBOUND_LABEL = "NONE";
   private static final String MOUSE_FOUR_LABEL = "MB4";
   private static final String MOUSE_FIVE_LABEL = "MB5";
   private static final String MOUSE_SIX_LABEL = "MB6";
   private static final String MOUSE_SEVEN_LABEL = "MB7";
   private static final String MOUSE_EIGHT_LABEL = "MB8";
   private static final String MOUSE_NINE_LABEL = "MB9";
   private static final String MOUSE_TEN_LABEL = "MB10";
   private static final String MOUSE_LABEL_PREFIX = "MB";
   private static final String WRAPPED_VALUE_KEY = "value";
   private static final String WRAPPED_BIND_KEY = "bind";
   private static final String BIND_PRESENT_KEY = "bind";
   private static final String BIND_TYPE_KEY = "bind";
   private static final String BIND_READ_KEY = "bind";
   private static final String VALUE_PRESENT_KEY = "value";
   private static final String VALUE_READ_KEY = "value";

   protected JsonElement wrapValueAndBind(JsonElement jsonValue) {
      if (!this.hasBind()) {
         return jsonValue == null ? JsonNull.INSTANCE : jsonValue;
      }

      JsonObject wrapper = new JsonObject();
      wrapper.add(WRAPPED_VALUE_KEY, jsonValue == null ? JsonNull.INSTANCE : jsonValue);
      wrapper.addProperty(WRAPPED_BIND_KEY, this.bind);
      return wrapper;
   }

   protected JsonElement unwrapValueAndBind(JsonElement element) {
      if (element == null || element.isJsonNull()) {
         this.bind = -1;
         return element;
      }

      if (!element.isJsonObject()) {
         this.bind = -1;
         return element;
      }

      JsonObject wrapper = element.getAsJsonObject();
      if (wrapper.has(BIND_PRESENT_KEY) && wrapper.get(BIND_TYPE_KEY).isJsonPrimitive()) {
         this.bind = wrapper.get(BIND_READ_KEY).getAsInt();
      } else {
         this.bind = -1;
      }

      return wrapper.has(VALUE_PRESENT_KEY) ? wrapper.get(VALUE_READ_KEY) : JsonNull.INSTANCE;
   }

   public int getBind() {
      return this.bind;
   }

   public abstract void fromJson(JsonElement var1);

   @Generated
   public Value getStoredValue() {
      return this.value;
   }

   public String getBindName() {
      if (!this.hasBind()) {
         return UNBOUND_LABEL;
      }

      String bindName = KeyNames.getInstance().getName(this.bind);
      if (this.bind == -97) {
         bindName = MOUSE_FOUR_LABEL;
      }

      if (this.bind == -96) {
         bindName = MOUSE_FIVE_LABEL;
      }

      if (this.bind == -95) {
         bindName = MOUSE_SIX_LABEL;
      }

      if (this.bind == -94) {
         bindName = MOUSE_SEVEN_LABEL;
      }

      if (this.bind == -93) {
         bindName = MOUSE_EIGHT_LABEL;
      }

      if (this.bind == -92) {
         bindName = MOUSE_NINE_LABEL;
      }

      if (this.bind == -91) {
         bindName = MOUSE_TEN_LABEL;
      }

      return bindName != null && !bindName.isEmpty() ? bindName : "KEY_" + this.bind;
   }

   public BindableOption(String name, Value value) {
      this.name = name;
      this.value = value;
   }

   public void setBind(int bind) {
      this.bind = bind;
   }

   public void onBindTriggered() {
   }

   public abstract JsonElement toJson();

   public Value getValue() {
      return this.value;
   }

   public String getShortBindName() {
      if (!this.hasBind()) {
         return "";
      }

      String bindName = this.getBindName();
      if (bindName != null && !bindName.isEmpty()) {
         String upperName = bindName.toUpperCase(Locale.ROOT);
         if (upperName.startsWith(MOUSE_LABEL_PREFIX) && upperName.length() <= 3) {
            return upperName;
         } else {
            return upperName.length() <= 2 ? upperName : upperName.substring(0, 1);
         }
      } else {
         return "";
      }
   }

   public abstract sg.OptionRenderer<? extends sg.BindableOption<Value>> createRenderer();

   @Generated
   public String getName() {
      return this.name;
   }

   public boolean hasBind() {
      return this.bind != -1;
   }

   public void setValue(Value value) {
      this.value = value;
   }

   public void clearBind() {
      this.bind = -1;
   }
}

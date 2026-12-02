package britva.client.setting;

import britva.client.module.api.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import lombok.Generated;

public class SliderSetting extends Setting<Float> {
   private final float minimum;
   private final float maximum;
   private final float step;
   private final boolean integerMode;

   @Override
   public JsonElement serialize() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void deserialize(JsonElement json) {
      if (json != null && json.isJsonPrimitive()) {
         this.setValue(json.getAsFloat());
      }
   }

   @Generated
   public float getMinimum() {
      return this.minimum;
   }

   @Generated
   public float getMaximum() {
      return this.maximum;
   }

   public SliderSetting(
      String name, float defaultValue, float minimum, float maximum, float step
   ) {
      this(name, defaultValue, minimum, maximum, step, false);
   }

   public void setValue(Float value) {
      super.setValue(Math.max(this.minimum, Math.min(this.maximum, value)));
   }

   @Generated
   public boolean isIntegerMode() {
      return this.integerMode;
   }

   public SliderSetting(
      String name,
      float defaultValue,
      float minimum,
      float maximum,
      float step,
      boolean integerMode
   ) {
      super(name, defaultValue);
      this.minimum = minimum;
      this.maximum = maximum;
      this.step = step;
      this.integerMode = integerMode;
   }

   @Generated
   public float getStep() {
      return this.step;
   }
}

package britva.client.module.api;

import com.google.gson.JsonElement;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import lombok.Generated;

public abstract class Setting<Value> {
   private final String name;
   private String description = "";
   private BooleanSupplier visibility = () -> true;
   protected Value value;
   private final Value defaultValue;
   private Module owner;
   private boolean allowChangeWhileEnabled;

   public <T extends Setting<Value>> T visibleWhen(boolean visible) {
      this.visibility = () -> visible;
      return (T)this;
   }

   public boolean isVisible() {
      try {
         return this.visibility.getAsBoolean();
      } catch (Throwable visibilityFailure) {
         return false;
      }
   }

   public abstract void deserialize(JsonElement json);

   public <T extends Setting<Value>> T visibleWhen(Setting<?> setting, Object expectedValue) {
      this.visibility = setting == null ? () -> true : () -> Objects.equals(setting.getValue(), expectedValue);
      return (T)this;
   }

   public void reset() {
      this.setValue(this.defaultValue);
   }

   void setOwner(Module owner) {
      this.owner = owner;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   public <T extends Setting<Value>> T visibleWhen(BooleanSupplier visibility) {
      this.visibility = visibility == null ? () -> true : visibility;
      return (T)this;
   }

   public boolean isDefault() {
      return Objects.equals(this.value, this.defaultValue);
   }

   protected Setting(String name, Value defaultValue) {
      this.name = name;
      this.value = defaultValue;
      this.defaultValue = defaultValue;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   public <T extends Setting<Value>> T allowLiveChanges() {
      this.allowChangeWhileEnabled = true;
      return (T)this;
   }

   public void setValue(Value value) {
      boolean changed = !Objects.equals(this.value, value);
      this.value = value;
      if (changed && this.owner != null) {
         this.owner.onSettingChanged(this);
      }
   }

   @Generated
   public boolean isAllowChangeWhileEnabled() {
      return this.allowChangeWhileEnabled;
   }

   public <T extends Setting<Value>> T withDescription(String description) {
      this.description = description == null ? "" : description;
      return (T)this;
   }

   public abstract JsonElement serialize();

   public Value getDefaultValue() {
      return this.defaultValue;
   }

   public <T extends Setting<Value>> T visibleWhen(Setting<Boolean> setting) {
      this.visibility = setting == null ? () -> true : setting::getValue;
      return (T)this;
   }

   public Value getValue() {
      return this.value;
   }
}

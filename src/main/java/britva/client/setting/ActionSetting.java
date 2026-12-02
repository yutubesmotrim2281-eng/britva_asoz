package britva.client.setting;

import britva.client.module.api.Setting;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import lombok.Generated;

public class ActionSetting extends Setting<Boolean> {
   private String buttonLabel;
   private String iconGlyph = "";
   private final Runnable action;

   public void execute() {
      if (this.action != null) {
         this.action.run();
      }
   }

   public ActionSetting(String name, String buttonLabel, Runnable action) {
      super(name, false);
      this.buttonLabel = buttonLabel == null ? "" : buttonLabel;
      this.action = action;
   }

   @Generated
   public String getIconGlyph() {
      return this.iconGlyph;
   }

   @Override
   public void deserialize(JsonElement json) {
   }

   @Generated
   public Runnable getAction() {
      return this.action;
   }

   @Generated
   public String getButtonLabel() {
      return this.buttonLabel;
   }

   @Generated
   public void setButtonLabel(String buttonLabel) {
      this.buttonLabel = buttonLabel;
   }

   @Generated
   public void setIconGlyph(String iconGlyph) {
      this.iconGlyph = iconGlyph;
   }

   @Override
   public JsonElement serialize() {
      return JsonNull.INSTANCE;
   }

   public ActionSetting withIcon(String iconGlyph) {
      this.iconGlyph = iconGlyph == null ? "" : iconGlyph;
      return this;
   }
}

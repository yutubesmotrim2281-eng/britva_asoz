package sg;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;

public final class ActionOption extends sg.BindableOption<String> {
   private final Runnable action;

   public ActionOption(String name, Runnable action) {
      super(name, name);
      this.action = action;
   }

   @Override
   public sg.OptionRenderer<sg.ActionOption> createRenderer() {
      return new sg.ActionOptionRenderer();
   }

   @Override
   public void fromJson(JsonElement element) {
      this.unwrapValueAndBind(element);
   }

   public void runAction() {
      this.action.run();
   }

   @Override
   public void onBindTriggered() {
      this.runAction();
   }

   @Override
   public JsonElement toJson() {
      return this.wrapValueAndBind(JsonNull.INSTANCE);
   }
}

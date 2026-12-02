package sg;

import britva.client.module.api.Setting;
import britva.client.setting.ActionSetting;
import britva.client.setting.BooleanSetting;
import britva.client.setting.KeybindSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.setting.TextSetting;
import britva.client.ui.setting.ActionSettingComponent;
import britva.client.ui.setting.BooleanSettingComponent;
import britva.client.ui.setting.KeybindSettingComponent;
import britva.client.ui.setting.ModeSettingComponent;
import britva.client.ui.setting.MultiSelectSettingComponent;
import britva.client.ui.setting.SettingComponent;
import britva.client.ui.setting.SliderSettingComponent;
import britva.client.ui.setting.TextSettingComponent;

public final class SettingComponentFactory {
   public static SettingComponent<?> create(Setting<?> setting) {
      if (setting instanceof ActionSetting action) {
         return new ActionSettingComponent(action);
      } else if (setting instanceof BooleanSetting toggle) {
         return new BooleanSettingComponent(toggle);
      } else if (setting instanceof SliderSetting slider) {
         return new SliderSettingComponent(slider);
      } else if (setting instanceof ModeSetting mode) {
         return new ModeSettingComponent(mode);
      } else if (setting instanceof MultiSelectSetting multiSelect) {
         return new MultiSelectSettingComponent(multiSelect);
      } else if (setting instanceof KeybindSetting keybind) {
         return new KeybindSettingComponent(keybind);
      } else {
         return setting instanceof TextSetting text ? new TextSettingComponent(text) : null;
      }
   }
}

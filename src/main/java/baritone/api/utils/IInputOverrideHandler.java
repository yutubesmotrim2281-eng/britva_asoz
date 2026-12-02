package baritone.api.utils;

import baritone.api.behavior.IBehavior;
import baritone.api.utils.input.Input;

public interface IInputOverrideHandler extends IBehavior {
   void clearAllKeys();

   void setInputForceState(Input var1, boolean var2);

   boolean isInputForcedDown(Input var1);
}

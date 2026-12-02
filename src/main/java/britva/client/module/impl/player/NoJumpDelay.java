package britva.client.module.impl.player;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import sg.LazyValue;

public class NoJumpDelay extends Module {
   public static sg.LazyValue<NoJumpDelay> INSTANCE = sg.LazyValue.of(() -> Module.getModule(NoJumpDelay.class));
   private static final String MODULE_NAME = "NoJumpDelay";
   private static final String DESCRIPTION = "Отключает задержку на прыжки";

   public NoJumpDelay() {
      super(MODULE_NAME, Category.Player, -1, DESCRIPTION);
   }
}

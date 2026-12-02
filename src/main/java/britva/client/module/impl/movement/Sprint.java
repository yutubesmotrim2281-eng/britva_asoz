package britva.client.module.impl.movement;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import sg.LazyValue;

public class Sprint extends Module {
   public static sg.LazyValue<Sprint> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Sprint.class));
   private static final String MODULE_NAME = "Sprint";
   private static final String DESCRIPTION = "Автоматически нажимает Sprint";

   public Sprint() {
      super(MODULE_NAME, Category.Movement, -1, DESCRIPTION);
   }
}

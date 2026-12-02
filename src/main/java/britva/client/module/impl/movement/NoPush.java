package britva.client.module.impl.movement;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import sg.LazyValue;

public class NoPush extends Module {
   public static sg.LazyValue<NoPush> INSTANCE = sg.LazyValue.of(() -> Module.getModule(NoPush.class));
   private static final String MODULE_NAME = "NoPush";
   private static final String DESCRIPTION = "Отключает коллизию у игрока";

   public NoPush() {
      super(MODULE_NAME, Category.Movement, -1, DESCRIPTION);
   }
}

package britva.client.module.impl.utils;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import sg.LazyValue;

public class Optimization extends Module {
   public static sg.LazyValue<Optimization> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Optimization.class));
   private static final String MODULE_NAME = "Optimization";
   private static final String DESCRIPTION = "Оптимизация маинкрафта";

   public Optimization() {
      super(MODULE_NAME, Category.Utils, -1, DESCRIPTION);
   }
}

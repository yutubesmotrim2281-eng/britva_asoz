package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import sg.LazyValue;

public class SeeInvisible extends Module {
   public static sg.LazyValue<SeeInvisible> INSTANCE = sg.LazyValue.of(() -> Module.getModule(SeeInvisible.class));
   private static final String MODULE_NAME = "SeeInvisible";
   private static final String ALIAS_INVIS_RUSSIAN = "инвиз";
   private static final String ALIAS_INVISIBILITY_RUSSIAN = "невидимость";
   private static final String ALIAS_INVIZ = "inviz";
   private static final String ALIAS_DISPLAY_RUSSIAN = "отображать";

   public SeeInvisible() {
      super(MODULE_NAME, Category.Render, -1);
      this.addSearchAliases(ALIAS_INVIS_RUSSIAN, ALIAS_INVISIBILITY_RUSSIAN, ALIAS_INVIZ, ALIAS_DISPLAY_RUSSIAN);
   }
}

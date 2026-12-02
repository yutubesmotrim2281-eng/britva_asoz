package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class SphereLockpickEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Отмычка к сферам";

   public SphereLockpickEntry() {
      super(Items.TRIPWIRE_HOOK, DISPLAY_NAME, null, true, true);
   }
}

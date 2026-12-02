package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class ResourceLockpickEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Отмычка к ресурсам";

   public ResourceLockpickEntry() {
      super(Items.TRIPWIRE_HOOK, DISPLAY_NAME, null, true, true);
   }
}

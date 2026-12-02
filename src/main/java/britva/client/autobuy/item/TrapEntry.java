package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class TrapEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Трапка";

   public TrapEntry() {
      super(Items.NETHERITE_SCRAP, DISPLAY_NAME, null, true, false);
   }
}

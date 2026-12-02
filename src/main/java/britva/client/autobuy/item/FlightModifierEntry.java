package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class FlightModifierEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Модификатор полёта";

   public FlightModifierEntry() {
      super(Items.FEATHER, DISPLAY_NAME, null, false, false);
   }
}

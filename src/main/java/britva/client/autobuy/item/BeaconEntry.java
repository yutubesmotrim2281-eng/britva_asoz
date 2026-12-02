package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class BeaconEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Маяк";

   public BeaconEntry() {
      super(Items.BEACON, DISPLAY_NAME, null, true, false);
   }
}

package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class AirDropEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "АирДроп";

   public AirDropEntry() {
      super(Items.REDSTONE_TORCH, DISPLAY_NAME, null, false, false);
   }
}

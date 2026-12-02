package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class SilverEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Серебро";

   public SilverEntry() {
      super(Items.IRON_NUGGET, DISPLAY_NAME, null, true, false);
   }
}

package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class RichMystEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Богатый мист";

   public RichMystEntry() {
      super(Items.CAMPFIRE, DISPLAY_NAME, null, false, false);
   }
}

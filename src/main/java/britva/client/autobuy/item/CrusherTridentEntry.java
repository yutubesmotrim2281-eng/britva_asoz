package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherTridentEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Трезубец Крушителя";

   public CrusherTridentEntry() {
      super(Items.TRIDENT, DISPLAY_NAME, null, false, true);
   }
}

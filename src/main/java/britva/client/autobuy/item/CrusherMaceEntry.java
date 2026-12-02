package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherMaceEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Булава Крушителя";

   public CrusherMaceEntry() {
      super(Items.MACE, DISPLAY_NAME, null, false, true);
   }
}

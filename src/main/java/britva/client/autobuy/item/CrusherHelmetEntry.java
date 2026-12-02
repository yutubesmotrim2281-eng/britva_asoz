package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherHelmetEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Шлем Крушителя";

   public CrusherHelmetEntry() {
      super(Items.NETHERITE_HELMET, DISPLAY_NAME, null, false, true);
   }
}

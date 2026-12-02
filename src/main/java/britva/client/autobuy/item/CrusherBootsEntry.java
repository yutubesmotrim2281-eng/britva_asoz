package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherBootsEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Ботинки Крушителя";

   public CrusherBootsEntry() {
      super(Items.NETHERITE_BOOTS, DISPLAY_NAME, null, false, true);
   }
}

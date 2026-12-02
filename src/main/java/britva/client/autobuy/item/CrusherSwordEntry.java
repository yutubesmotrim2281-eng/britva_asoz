package britva.client.autobuy.item;

import britva.client.autobuy.AutoBuyItem;
import net.minecraft.world.item.Items;

public class CrusherSwordEntry extends AutoBuyItem {
   private static final String DISPLAY_NAME = "Меч Крушителя";

   public CrusherSwordEntry() {
      super(Items.NETHERITE_SWORD, DISPLAY_NAME, null, false, true);
   }
}
